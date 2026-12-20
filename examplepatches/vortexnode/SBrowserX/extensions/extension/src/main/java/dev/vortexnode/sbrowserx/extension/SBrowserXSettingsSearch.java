package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dev.vortexnode.sbrowserx.extension.settings.SBrowserXBackupActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXBrowsingAssistActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXCompactButtonDialogActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXExtensionsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXExternalDownloaderDialogActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXSettingsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXStartPageSettingsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXTranslateSettingsActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXTransparencyDialogActivity;
import dev.vortexnode.sbrowserx.extension.settings.SBrowserXWebRtcDialogActivity;

/**
 * Injects all SBrowserX settings into Samsung Internet's native settings search
 * (SettingSearchData) across all 20 supported locales + English keywords, and
 * provides an in-place One UI 8 search overlay for the SBrowserX Hub without
 * kicking the user back to root SettingsActivity.
 */
public final class SBrowserXSettingsSearch {
    private static final String TAG = "SBrowserXSearch";
    public static final String KEY_PREFIX = "sbx_srch_";
    public static final String EXTRA_SCROLL_TO_KEY = "sbx_scroll_to_key";
    private static final String PREF_RECENT_SEARCHES = "sbx_hub_recent_searches";
    private static final String RECENT_SEP = "\n";
    private static final int MAX_RECENT = 8;
    private static final String PARENT_KEY = "sbrowserx_hub";

    private static volatile boolean sPendingOpenNativeSearch = false;

    public static boolean consumePendingOpenNativeSearch() {
        if (sPendingOpenNativeSearch) {
            sPendingOpenNativeSearch = false;
            return true;
        }
        return false;
    }

    private static final class Entry {
        final String key;
        final String titleKey;
        final String engKeywords;
        final String categoryKey;
        final Class<?> targetActivity;

        Entry(String key, String titleKey, String engKeywords, String categoryKey, Class<?> targetActivity) {
            this.key = key;
            this.titleKey = titleKey;
            this.engKeywords = engKeywords;
            this.categoryKey = categoryKey;
            this.targetActivity = targetActivity;
        }
    }

    private static final Entry[] ENTRIES = new Entry[] {
            // Hub & General
            new Entry("sbx_srch_hub", SBrowserXStrings.TITLE_HUB,
                    "SBrowserX settings hub tweaks customization", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_highlight_days", SBrowserXStrings.HIGHLIGHT_DAYS_TITLE,
                    "Highlight new features badge days", SBrowserXStrings.CAT_HIGHLIGHT,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_restart", SBrowserXStrings.RESTART_TITLE,
                    "Restart browser apply changes reload", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),

            // Assistant & Translate
            new Entry("sbx_srch_assist", SBrowserXStrings.ASSIST_TITLE,
                    "Browsing Assist AI Gemini summary translate", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXBrowsingAssistActivity.class),
            new Entry("sbx_srch_assist_summary", SBrowserXStrings.ASSIST_SUMMARY_TITLE,
                    "AI Summary summarize page Gemini", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXBrowsingAssistActivity.class),
            new Entry("sbx_srch_assist_translate", SBrowserXStrings.ASSIST_TRANSLATE_TITLE,
                    "AI Translate webpage Gemini", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXBrowsingAssistActivity.class),
            new Entry("sbx_srch_gtrans", SBrowserXStrings.GTRANS_SETTINGS_TITLE,
                    "Translator Google Translate DeepL Yandex Microsoft", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXTranslateSettingsActivity.class),
            new Entry("sbx_srch_gtrans_auto", SBrowserXStrings.GTRANS_AUTO_TITLE,
                    "Auto translate pages language", SBrowserXStrings.CAT_ASSIST_TRANSLATE,
                    SBrowserXTranslateSettingsActivity.class),

            // Downloads & Tabs
            new Entry("sbx_srch_ext_dl", SBrowserXStrings.EXT_DL_TITLE,
                    "External download manager 1DM ADM AB DM", SBrowserXStrings.CAT_DOWNLOADS_TABS,
                    SBrowserXExternalDownloaderDialogActivity.class),
            new Entry("sbx_srch_ext_dl_min_size", "__EXT_DL_MIN_SIZE__",
                    "Minimum file size download manager threshold KB MB GB images", SBrowserXStrings.CAT_DOWNLOADS_TABS,
                    SBrowserXExternalDownloaderDialogActivity.class),
            new Entry("sbx_srch_unlimited_tabs", SBrowserXStrings.UNLIMITED_TABS_TITLE,
                    "Unlimited tabs remove 99 tab limit 9999", "__TABS_READING__",
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_text_reflow", SBrowserXStrings.TEXT_REFLOW_TITLE,
                    "Text reflow wrap on zoom Opera", "__TABS_READING__",
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_force_reader", SBrowserXStrings.FORCE_READER_TITLE,
                    "Force Reader Mode every website article", "__TABS_READING__",
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_close_last_tab", SBrowserXStrings.CLOSE_LAST_TAB_SP_TITLE,
                    "Close last tab open Start Page instead of exit", "__TABS_READING__",
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_per_site_zoom", SBrowserXStrings.PER_SITE_ZOOM_TITLE,
                    "Per-site zoom remember scale domain", "__TABS_READING__",
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_autoclose_1d", SBrowserXStrings.AUTOCLOSE_1D_TITLE,
                    "Auto-close unused tabs 1 day", "__TABS_READING__",
                    SBrowserXSettingsActivity.class),

            // Backup & Sync
            new Entry("sbx_srch_sync_backup", SBrowserXStrings.SYNC_BACKUP_TITLE,
                    "Sync and Backup restore export import", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_local", SBrowserXStrings.BACKUP_FOLDER_TITLE,
                    "Local backup folder path", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_auto", SBrowserXStrings.BACKUP_AUTO_TITLE,
                    "Automatic scheduled local backup", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_drive", SBrowserXStrings.BACKUP_DRIVE_FOLDER_TITLE,
                    "Google Drive cloud backup folder", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_drive_auto", SBrowserXStrings.BACKUP_AUTO_DRIVE_TITLE,
                    "Automatic Google Drive cloud backup", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),
            new Entry("sbx_srch_backup_bm", SBrowserXStrings.BACKUP_BM_AUTO_TITLE,
                    "Bookmarks auto backup", SBrowserXStrings.CAT_BACKUP_SECTION,
                    SBrowserXBackupActivity.class),

            // Start Page
            new Entry("sbx_srch_start_page", SBrowserXStrings.SP_TITLE,
                    "SBrowserX Start Page home shortcuts wallpaper weather", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_enable", SBrowserXStrings.SP_ENABLE_TITLE,
                    "Enable SBrowserX Start Page", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp", SBrowserXStrings.SP_CAT_WALLPAPER,
                    "Start Page wallpaper background dimming", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_samsung", SBrowserXStrings.SP_WP_SAMSUNG_TITLE,
                    "Samsung wallpapers gallery colors", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_wp_daily", SBrowserXStrings.SP_WP_DAILY_TITLE,
                    "Daily wallpaper auto change Bing", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_weather", SBrowserXStrings.SP_CAT_WEATHER,
                    "Weather widget Open-Meteo city forecast", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_shortcuts", SBrowserXStrings.SP_CAT_SHORTCUTS,
                    "Start Page shortcuts grid icons folders", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),
            new Entry("sbx_srch_sp_addr_shortcuts", SBrowserXStrings.SP_ADDR_SHORTCUTS_TITLE,
                    "Address bar shortcuts suggestions", SBrowserXStrings.SP_TITLE,
                    SBrowserXStartPageSettingsActivity.class),

            // Appearance & Blur & Dark Mode
            new Entry("sbx_srch_material_you", SBrowserXStrings.MATERIAL_YOU_TITLE,
                    "Material You accent colors wallpaper palette theme dynamic", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_amoled", SBrowserXStrings.AMOLED_TITLE,
                    "AMOLED pure black theme dark mode #000000", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_bottom_blur", SBrowserXStrings.BOTTOM_BLUR_TITLE,
                    "Translucent bottom bar blur glass", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_url_blur", SBrowserXStrings.URL_BAR_BLUR_TITLE,
                    "Address bar URL bar blur glass", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_compact_blur", SBrowserXStrings.COMPACT_BAR_BLUR_TITLE,
                    "Compact mode bar blur transparency", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_more_menu_blur", SBrowserXStrings.MORE_MENU_BLUR_TITLE,
                    "More menu popup blur glass", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_ext_popup_blur", SBrowserXStrings.EXT_POPUP_BLUR_TITLE,
                    "Extension popup blur transparency", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_transparency", SBrowserXStrings.LAYOUT_TRANSPARENCY_TITLE,
                    "Toolbar panel transparency opacity slider", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXTransparencyDialogActivity.class),
            new Entry("sbx_srch_force_dark", SBrowserXStrings.FORCE_DARK_TITLE,
                    "Force adaptive dark mode websites", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_dark_bright", SBrowserXStrings.DARK_BRIGHT_IMG_TITLE,
                    "Dark mode bright images contrast", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_dark_force_light", SBrowserXStrings.DARK_FORCE_LIGHT_TITLE,
                    "Dark mode force light sites", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_auto_hc", SBrowserXStrings.AUTO_HIGH_CONTRAST_TITLE,
                    "Auto high contrast dark mode text", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_compact_btn", SBrowserXStrings.COMPACT_AI_BTN_TITLE,
                    "Compact layout toolbar button shortcut", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXCompactButtonDialogActivity.class),
            new Entry("sbx_srch_home_lp", SBrowserXStrings.HOME_LONG_PRESS_TITLE,
                    "Home button long press action", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_tabs_lp", SBrowserXStrings.TABS_LONG_PRESS_TITLE,
                    "Tabs button long press action", SBrowserXStrings.CAT_APPEARANCE,
                    SBrowserXSettingsActivity.class),

            // Extensions
            new Entry("sbx_srch_ext_manage", SBrowserXStrings.EXT_MANAGE_TITLE,
                    "Manage extensions Chrome Web Store CRX ZIP", SBrowserXStrings.CAT_EXTENSIONS,
                    SBrowserXExtensionsActivity.class),
            new Entry("sbx_srch_ext_pack", SBrowserXStrings.EXT_PACK_TITLE,
                    "Recommended extensions pack uBlock SponsorBlock Bitwarden", SBrowserXStrings.CAT_EXTENSIONS,
                    SBrowserXExtensionsActivity.class),

            // Privacy & Security
            new Entry("sbx_srch_webrtc", SBrowserXStrings.WEBRTC_TITLE,
                    "WebRTC IP leak protection policy", SBrowserXStrings.CAT_PRIVACY,
                    SBrowserXWebRtcDialogActivity.class),
            new Entry("sbx_srch_fingerprint", SBrowserXStrings.FINGERPRINT_TITLE,
                    "Anti-fingerprint canvas protection", SBrowserXStrings.CAT_PRIVACY,
                    SBrowserXSettingsActivity.class),
            new Entry("sbx_srch_hide_adblock", SBrowserXStrings.HIDE_ADBLOCKERS_TITLE,
                    "Hide ad blockers menu Samsung store", SBrowserXStrings.CAT_PRIVACY,
                    SBrowserXSettingsActivity.class),

            // Debug & Logs
            new Entry("sbx_srch_logs", "__LOGS__",
                    "Debug logs logcat crash report clear logs save", SBrowserXStrings.TITLE_HUB,
                    SBrowserXSettingsActivity.class),
    };

    private SBrowserXSettingsSearch() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void augmentSearchData(ArrayList list) {
        if (list == null) return;
        try {
            Class<?> itemCls = Class.forName("com.sec.android.app.sbrowser.settings.search.SettingSearchItem");
            Constructor<?> ctor = itemCls.getConstructor(
                    String.class, String.class, String.class, String.class, String.class);
            Method getKey = itemCls.getMethod("getMPrefKey");

            Set<String> existingKeys = new HashSet<>();
            for (Object o : list) {
                if (o == null) continue;
                try {
                    Object k = getKey.invoke(o);
                    if (k instanceof String) existingKeys.add((String) k);
                } catch (Throwable ignored) {}
            }

            for (Entry e : ENTRIES) {
                if (existingKeys.contains(e.key)) continue;
                String localizedTitle = resolveTitle(e.titleKey);
                String parentTitle = resolveTitle(e.categoryKey);
                if (localizedTitle == null || localizedTitle.isEmpty()) {
                    localizedTitle = e.engKeywords;
                }
                if (parentTitle == null || parentTitle.isEmpty()) {
                    parentTitle = "SBrowserX";
                }
                Object item = ctor.newInstance(e.key, localizedTitle, e.engKeywords, parentTitle, PARENT_KEY);
                list.add(item);
                existingKeys.add(e.key);
            }
        } catch (Throwable t) {
            Log.w(TAG, "augmentSearchData failed", t);
        }
    }

    private static String resolveTitle(String titleKey) {
        if ("__EXT_DL_MIN_SIZE__".equals(titleKey)) {
            return SBrowserXHooks.getExternalDownloaderMinSizeTitle();
        }
        if ("__TABS_READING__".equals(titleKey)) {
            String lang = SBrowserXStrings.getAppLang();
            if (lang == null) lang = "en";
            switch (lang.toLowerCase(Locale.ROOT)) {
                case "ru": return "Вкладки и чтение";
                case "uk": return "Вкладки і читання";
                case "de": return "Tabs & Lesen";
                case "fr": return "Onglets et lecture";
                case "es": return "Pestañas y lectura";
                case "it": return "Schede e lettura";
                case "pt": return "Abas e leitura";
                case "pl": return "Karty i czytanie";
                case "tr": return "Sekmeler ve okuma";
                case "nl": return "Tabbladen en lezen";
                case "ar": return "علامات التبويب والقراءة";
                case "hi": return "टैब और पठन";
                case "ja": return "タブと読書";
                case "ko": return "탭 및 읽기";
                case "zh": return "标签页与阅读";
                case "vi": return "Thẻ và đọc";
                case "th": return "แท็บและการอ่าน";
                case "id": return "Tab & membaca";
                case "fa": return "زبانه‌ها و مطالعه";
                default: return "Tabs & Reading";
            }
        }
        if ("__LOGS__".equals(titleKey)) {
            String lang = SBrowserXStrings.getAppLang();
            if (lang == null) lang = "en";
            switch (lang.toLowerCase(Locale.ROOT)) {
                case "ru": return "Отладка и логи (сохранить / очистить)";
                case "uk": return "Налагодження і логи (зберегти / очистити)";
                case "de": return "Debug und Protokolle (speichern / löschen)";
                case "fr": return "Débogage et journaux (enregistrer / effacer)";
                case "es": return "Depuración y registros (guardar / borrar)";
                case "it": return "Debug e log (salva / cancella)";
                case "pt": return "Depuração e registros (salvar / limpar)";
                case "pl": return "Debugowanie i logi (zapisz / wyczyść)";
                case "tr": return "Hata ayıklama ve günlükler (kaydet / temizle)";
                case "nl": return "Foutopsporing en logboeken (opslaan / wissen)";
                case "ar": return "التصحيح والسجلات (حفظ / مسح)";
                case "hi": return "डीबग और लॉग (सहेजें / साफ़ करें)";
                case "ja": return "デバッグとログ（保存 / 消去）";
                case "ko": return "디버그 및 로그 (저장 / 지우기)";
                case "zh": return "调试与日志（保存 / 清除）";
                case "vi": return "Gỡ lỗi và nhật ký (lưu / xóa)";
                case "th": return "ดีบักและบันทึก (บันทึก / ล้าง)";
                case "id": return "Debug dan log (simpan / hapus)";
                case "fa": return "اشکال‌زدایی و گزارش‌ها (ذخیره / پاک کردن)";
                default: return "Debug and logs (save / clear)";
            }
        }
        try {
            return SBrowserXStrings.get(titleKey);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean handleSearchItemClick(Activity activity, Object item) {
        if (activity == null || item == null) return false;
        try {
            Method getKey = item.getClass().getMethod("getMPrefKey");
            Object keyObj = getKey.invoke(item);
            if (!(keyObj instanceof String)) return false;
            String key = (String) keyObj;
            if (!key.startsWith(KEY_PREFIX)) return false;

            Class<?> target = SBrowserXSettingsActivity.class;
            for (Entry e : ENTRIES) {
                if (e.key.equals(key)) {
                    target = e.targetActivity;
                    break;
                }
            }
            Intent intent = new Intent(activity, target);
            intent.putExtra(EXTRA_SCROLL_TO_KEY, key);
            if (target == SBrowserXSettingsActivity.class) {
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            }
            activity.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "handleSearchItemClick failed", t);
            return false;
        }
    }

    private static List<String> loadRecentSearches(Context ctx) {
        List<String> out = new ArrayList<>();
        try {
            SharedPreferences sp = ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE);
            String raw = sp.getString(PREF_RECENT_SEARCHES, "");
            if (raw != null && !raw.isEmpty()) {
                for (String s : raw.split(RECENT_SEP)) {
                    String trimmed = s.trim();
                    if (!trimmed.isEmpty() && !out.contains(trimmed)) {
                        out.add(trimmed);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static void saveRecentSearch(Context ctx, String query) {
        if (query == null) return;
        String q = query.trim();
        if (q.length() < 2) return;
        try {
            List<String> list = loadRecentSearches(ctx);
            list.remove(q);
            list.add(0, q);
            while (list.size() > MAX_RECENT) {
                list.remove(list.size() - 1);
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(RECENT_SEP);
                sb.append(list.get(i));
            }
            ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putString(PREF_RECENT_SEARCHES, sb.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private static void removeRecentSearch(Context ctx, String query) {
        try {
            List<String> list = loadRecentSearches(ctx);
            list.remove(query);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(RECENT_SEP);
                sb.append(list.get(i));
            }
            ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().putString(PREF_RECENT_SEARCHES, sb.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private static void clearRecentSearches(Context ctx) {
        try {
            ctx.getSharedPreferences(SBrowserXPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().remove(PREF_RECENT_SEARCHES).apply();
        } catch (Throwable ignored) {}
    }

    private static int dp(Context ctx, float v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }

    private static CharSequence highlightQuery(String text, String query, int accentColor) {
        if (text == null || query == null || query.isEmpty()) return text;
        String lowerText = text.toLowerCase(Locale.ROOT);
        String lowerQ = query.toLowerCase(Locale.ROOT);
        int idx = lowerText.indexOf(lowerQ);
        if (idx < 0) return text;
        SpannableString span = new SpannableString(text);
        while (idx >= 0) {
            span.setSpan(new ForegroundColorSpan(accentColor), idx, idx + lowerQ.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            idx = lowerText.indexOf(lowerQ, idx + lowerQ.length());
        }
        return span;
    }

    /**
     * Opens an in-place full-screen One UI 8 search overlay directly inside the Hub,
     * matching Samsung's native settings search layout (bottom rounded search bar,
     * recent searches card, blue substring highlights) without redirecting back to
     * root SettingsActivity.
     */
    public static void showHubSearchDialog(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        try {
            final boolean night = SBrowserXHooks.isBrowserNightMode(act);
            final boolean amoled = night && SBrowserXPrefs.isAmoledBlackEnabled(act);
            final int bgColor = amoled ? 0xFF000000 : (night ? 0xFF0D0D10 : 0xFFF2F2F7);
            final int cardColor = amoled ? 0xFF121216 : (night ? 0xFF1C1C22 : 0xFFFFFFFF);
            final int barColor = amoled ? 0xFF18181D : (night ? 0xFF25252D : 0xFFFFFFFF);
            final int textPrimary = night ? 0xFFF3F4F6 : 0xFF111827;
            final int textSecondary = night ? 0xFF9CA3AF : 0xFF6B7280;
            final int dividerColor = night ? 0xFF2D2D36 : 0xFFE5E7EB;
            final int chipColor = night ? 0xFF2A2A33 : 0xFFE5E7EB;
            final int accentBlue = 0xFF387AFF;

            final String lang = SBrowserXStrings.getAppLang();
            final boolean ru = "ru".equalsIgnoreCase(lang);
            final boolean uk = "uk".equalsIgnoreCase(lang);
            final String searchTitle = ru ? "Поиск" : (uk ? "Пошук" : "Search");
            final String recentTitle = ru ? "Последние запросы" : (uk ? "Останні запити" : "Recent searches");
            final String clearAllText = ru ? "Очистить все" : (uk ? "Очистити все" : "Clear all");
            final String noResultsText = ru ? "Ничего не найдено" : (uk ? "Нічого не знайдено" : "No results found");

            final Dialog dialog = new Dialog(act, android.R.style.Theme_DeviceDefault_NoActionBar);
            final Window win = dialog.getWindow();
            if (win != null) {
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                win.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(bgColor));
                win.setStatusBarColor(bgColor);
                win.setNavigationBarColor(bgColor);
                win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                        | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
                win.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                win.setWindowAnimations(android.R.style.Animation_Dialog);
            }

            // Root container with vertical layout: header, scroll content, bottom search bar
            final LinearLayout root = new LinearLayout(act);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(bgColor);

            int statusPad = 0;
            int resId = act.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resId > 0) statusPad = act.getResources().getDimensionPixelSize(resId);
            if (statusPad <= 0) statusPad = dp(act, 28);

            // Top bar: '<' back button + title
            LinearLayout topBar = new LinearLayout(act);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setBackgroundColor(bgColor);
            topBar.setPadding(dp(act, 12), statusPad + dp(act, 10), dp(act, 16), dp(act, 12));

            ImageView backBtn = new ImageView(act);
            backBtn.setImageDrawable(SBrowserXSettingsActivity.createOneUiBackChevron(
                    act.getResources().getDisplayMetrics().density, textPrimary));
            backBtn.setScaleType(ImageView.ScaleType.FIT_XY);
            TypedValue bRipple = new TypedValue();
            act.getTheme().resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, bRipple, true);
            if (bRipple.resourceId != 0) backBtn.setBackgroundResource(bRipple.resourceId);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(dp(act, 36), dp(act, 36));
            blp.rightMargin = dp(act, 8);
            backBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            topBar.addView(backBtn, blp);

            // Match native One UI 8 search (90238.mp4): only the thin '<' chevron in top bar
            root.addView(topBar);

            // Scrollable middle area
            final ScrollView scroll = new ScrollView(act);
            scroll.setFillViewport(true);
            final LinearLayout content = new LinearLayout(act);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(act, 16), dp(act, 6), dp(act, 16), dp(act, 16));
            scroll.addView(content);
            root.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // Bottom floating rounded search bar (One UI 8 style)
            int navPad = 0;
            int navResId = act.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
            if (navResId > 0) navPad = act.getResources().getDimensionPixelSize(navResId);
            if (navPad <= 0) navPad = dp(act, 16);

            LinearLayout barOuter = new LinearLayout(act);
            barOuter.setOrientation(LinearLayout.HORIZONTAL);
            barOuter.setGravity(Gravity.CENTER_VERTICAL);
            barOuter.setBackgroundColor(bgColor);
            barOuter.setPadding(dp(act, 16), dp(act, 10), dp(act, 16), navPad + dp(act, 10));

            LinearLayout barBox = new LinearLayout(act);
            barBox.setOrientation(LinearLayout.HORIZONTAL);
            barBox.setGravity(Gravity.CENTER_VERTICAL);
            GradientDrawable barBg = new GradientDrawable();
            barBg.setColor(barColor);
            barBg.setCornerRadius(dp(act, 28));
            barBg.setStroke(Math.max(1, dp(act, 0.8f)), night ? 0x33FFFFFF : 0x1A000000);
            barBox.setBackground(barBg);
            barBox.setElevation(dp(act, 4));
            barBox.setPadding(dp(act, 18), dp(act, 4), dp(act, 10), dp(act, 4));

            final EditText input = new EditText(act);
            input.setHint(searchTitle);
            input.setHintTextColor(textSecondary);
            input.setTextColor(textPrimary);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
            input.setBackground(null);
            input.setSingleLine(true);
            input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            barBox.addView(input, new LinearLayout.LayoutParams(
                    0, dp(act, 44), 1f));

            final TextView clearBtn = new TextView(act);
            clearBtn.setText("\u00D7");
            clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            clearBtn.setTextColor(textSecondary);
            clearBtn.setGravity(Gravity.CENTER);
            clearBtn.setVisibility(View.GONE);
            clearBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    input.setText("");
                }
            });
            barBox.addView(clearBtn, new LinearLayout.LayoutParams(dp(act, 36), dp(act, 36)));

            barOuter.addView(barBox, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            root.addView(barOuter);

            // Render helper
            final Runnable[] renderRef = new Runnable[1];
            renderRef[0] = new Runnable() {
                @Override
                public void run() {
                    content.removeAllViews();
                    final String q = input.getText() != null ? input.getText().toString().trim() : "";
                    final String qLower = q.toLowerCase(Locale.ROOT);
                    clearBtn.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);

                    // Recent searches card when query is empty
                    if (q.isEmpty()) {
                        List<String> recent = loadRecentSearches(act);
                        if (!recent.isEmpty()) {
                            LinearLayout recentCard = new LinearLayout(act);
                            recentCard.setOrientation(LinearLayout.VERTICAL);
                            GradientDrawable rbg = new GradientDrawable();
                            rbg.setColor(cardColor);
                            rbg.setCornerRadius(dp(act, 26));
                            recentCard.setBackground(rbg);
                            recentCard.setPadding(dp(act, 18), dp(act, 14), dp(act, 18), dp(act, 14));

                            LinearLayout rHeader = new LinearLayout(act);
                            rHeader.setOrientation(LinearLayout.HORIZONTAL);
                            rHeader.setGravity(Gravity.CENTER_VERTICAL);
                            TextView rTitle = new TextView(act);
                            rTitle.setText(recentTitle);
                            rTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                            rTitle.setTextColor(textSecondary);
                            rHeader.addView(rTitle, new LinearLayout.LayoutParams(
                                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                            TextView clearAll = new TextView(act);
                            clearAll.setText(clearAllText);
                            clearAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                            clearAll.setTypeface(null, Typeface.BOLD);
                            clearAll.setTextColor(accentBlue);
                            clearAll.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    clearRecentSearches(act);
                                    renderRef[0].run();
                                }
                            });
                            rHeader.addView(clearAll);
                            recentCard.addView(rHeader);

                            HorizontalScrollView hsv = new HorizontalScrollView(act);
                            hsv.setHorizontalScrollBarEnabled(false);
                            LinearLayout chipRow = new LinearLayout(act);
                            chipRow.setOrientation(LinearLayout.HORIZONTAL);
                            chipRow.setPadding(0, dp(act, 10), 0, 0);

                            for (final String term : recent) {
                                LinearLayout chip = new LinearLayout(act);
                                chip.setOrientation(LinearLayout.HORIZONTAL);
                                chip.setGravity(Gravity.CENTER_VERTICAL);
                                GradientDrawable cbg = new GradientDrawable();
                                cbg.setColor(chipColor);
                                cbg.setCornerRadius(dp(act, 18));
                                chip.setBackground(cbg);
                                chip.setPadding(dp(act, 12), dp(act, 6), dp(act, 8), dp(act, 6));

                                TextView ct = new TextView(act);
                                ct.setText(term);
                                ct.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                                ct.setTextColor(textPrimary);
                                ct.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        input.setText(term);
                                        input.setSelection(term.length());
                                    }
                                });
                                chip.addView(ct);

                                TextView cx = new TextView(act);
                                cx.setText(" \u00D7");
                                cx.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
                                cx.setTextColor(textSecondary);
                                cx.setPadding(dp(act, 4), 0, dp(act, 2), 0);
                                cx.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        removeRecentSearch(act, term);
                                        renderRef[0].run();
                                    }
                                });
                                chip.addView(cx);

                                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                                clp.rightMargin = dp(act, 8);
                                chipRow.addView(chip, clp);
                            }
                            hsv.addView(chipRow);
                            recentCard.addView(hsv);

                            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            rlp.bottomMargin = dp(act, 14);
                            content.addView(recentCard, rlp);
                        }
                    }

                    // Match native One UI 8 search: do NOT dump all settings on empty query
                    if (q.isEmpty()) {
                        return;
                    }

                    // Filter entries
                    List<Entry> matches = new ArrayList<>();
                    for (Entry e : ENTRIES) {
                        String t = resolveTitle(e.titleKey);
                        String c = resolveTitle(e.categoryKey);
                        if (t == null) t = "";
                        if (c == null) c = "";
                        if (qLower.isEmpty()
                                || t.toLowerCase(Locale.ROOT).contains(qLower)
                                || c.toLowerCase(Locale.ROOT).contains(qLower)
                                || e.engKeywords.toLowerCase(Locale.ROOT).contains(qLower)) {
                            matches.add(e);
                        }
                    }

                    if (matches.isEmpty()) {
                        FrameLayout emptyWrap = new FrameLayout(act);
                        TextView emptyTv = new TextView(act);
                        emptyTv.setText(noResultsText);
                        emptyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                        emptyTv.setTextColor(textSecondary);
                        emptyTv.setGravity(Gravity.CENTER);
                        FrameLayout.LayoutParams elp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                                Gravity.CENTER);
                        elp.topMargin = dp(act, 64);
                        emptyWrap.addView(emptyTv, elp);
                        content.addView(emptyWrap);
                        return;
                    }

                    LinearLayout resultsCard = new LinearLayout(act);
                    resultsCard.setOrientation(LinearLayout.VERTICAL);
                    GradientDrawable resBg = new GradientDrawable();
                    resBg.setColor(cardColor);
                    resBg.setCornerRadius(dp(act, 26));
                    resultsCard.setBackground(resBg);

                    for (int i = 0; i < matches.size(); i++) {
                        final Entry e = matches.get(i);
                        if (i > 0) {
                            View div = new View(act);
                            div.setBackgroundColor(dividerColor);
                            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(act, 0.5f)));
                            dlp.leftMargin = dp(act, 20);
                            dlp.rightMargin = dp(act, 20);
                            resultsCard.addView(div, dlp);
                        }
                        LinearLayout row = new LinearLayout(act);
                        row.setOrientation(LinearLayout.VERTICAL);
                        row.setPadding(dp(act, 20), dp(act, 14), dp(act, 20), dp(act, 14));
                        TypedValue out = new TypedValue();
                        act.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
                        if (out.resourceId != 0) row.setBackgroundResource(out.resourceId);

                        String t = resolveTitle(e.titleKey);
                        String c = resolveTitle(e.categoryKey);
                        if (t == null || t.isEmpty()) t = e.engKeywords;
                        if (c == null || c.isEmpty()) c = "SBrowserX";

                        TextView tView = new TextView(act);
                        tView.setText(highlightQuery(t, q, accentBlue));
                        tView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                        tView.setTextColor(textPrimary);
                        row.addView(tView);

                        TextView cView = new TextView(act);
                        cView.setText(highlightQuery(c, q, accentBlue));
                        cView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                        cView.setTextColor(textSecondary);
                        cView.setPadding(0, dp(act, 2), 0, 0);
                        row.addView(cView);

                        row.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (!q.isEmpty()) {
                                    saveRecentSearch(act, q);
                                }
                                hideKeyboard(act, input);
                                dialog.dismiss();
                                if (e.targetActivity == SBrowserXSettingsActivity.class
                                        && act instanceof SBrowserXSettingsActivity) {
                                    ((SBrowserXSettingsActivity) act).scrollToAndHighlight(e.key);
                                } else {
                                    Intent intent = new Intent(act, e.targetActivity);
                                    intent.putExtra(EXTRA_SCROLL_TO_KEY, e.key);
                                    act.startActivity(intent);
                                }
                            }
                        });
                        resultsCard.addView(row);
                    }
                    content.addView(resultsCard);
                }
            };

            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    renderRef[0].run();
                }
            });

            input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                        String q = input.getText() != null ? input.getText().toString().trim() : "";
                        if (!q.isEmpty()) {
                            saveRecentSearch(act, q);
                        }
                        hideKeyboard(act, input);
                        return true;
                    }
                    return false;
                }
            });

            dialog.setContentView(root);
            renderRef[0].run();
            dialog.show();
            input.requestFocus();
        } catch (Throwable t) {
            Log.w(TAG, "showHubSearchDialog failed", t);
        }
    }

    private static void hideKeyboard(Context ctx, View v) {
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && v != null) {
                imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {}
    }
}
