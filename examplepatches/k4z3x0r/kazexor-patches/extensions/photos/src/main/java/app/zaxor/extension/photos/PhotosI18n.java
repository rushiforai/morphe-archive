/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosI18n.java
// Java / Android API 26+ / Multilingual Aurora X0R v5.0 resolver and diacritic-free search helper

package app.zaxor.extension.photos;

import java.util.Locale;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class PhotosI18n {

    private PhotosI18n() {
    }

    public static boolean isVietnamese() {
        String lang = PhotosSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isVietnamese(lang);
    }

    public static boolean isTurkish() {
        String lang = PhotosSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.isTurkish(lang);
    }

    public static String effectiveLang() {
        String lang = PhotosSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.resolveEffective(lang);
    }

    private static String baseLang() {
        String eff = effectiveLang().toLowerCase(Locale.ROOT);
        if (eff.startsWith("zh-tw") || eff.startsWith("zh-hk") || eff.startsWith("zh-hant")) return "zh-tw";
        if (eff.startsWith("zh")) return "zh-cn";
        int dash = eff.indexOf('-');
        return dash > 0 ? eff.substring(0, dash) : eff;
    }

    public static String t(String en, String vi) {
        String lang = PhotosSettings.getLanguage();
        AuroraI18n.syncActiveLanguageMode(lang);
        return AuroraI18n.selectEnViOrTr(lang, en, vi);
    }

    public static String normalizeSearch(String input) {
        return AuroraI18n.foldForSearch(input);
    }

    /** Localized search bar placeholder with BiDi-isolated feature count across major languages. */
    public static String searchHint(int count) {
        String n = "\u2066\u200E" + count + "\u200E\u2069";
        switch (baseLang()) {
            case "vi": return "T\u00ecm " + count + " t\u00ednh n\u0103ng\u2026";
            case "de": return n + " Funktionen suchen\u2026";
            case "ja": return n + "\u500b\u306e\u6a5f\u80fd\u3092\u691c\u7d22\u2026";
            case "ko": return n + "\uac1c \uae30\ub2a5 \uac80\uc0c9\u2026";
            case "zh-cn": return "\u641c\u7d22 " + n + " \u9879\u529f\u80fd\u2026";
            case "zh-tw": return "\u641c\u5c0b " + n + " \u9805\u529f\u80fd\u2026";
            case "ar": return "\u0627\u0644\u0628\u062d\u062b \u0641\u064a " + n + " \u0645\u064a\u0632\u0629\u2026";
            case "fr": return "Rechercher " + n + " fonctions\u2026";
            case "es": return "Buscar " + n + " funciones\u2026";
            case "ru": return "\u041f\u043e\u0438\u0441\u043a \u0441\u0440\u0435\u0434\u0438 " + n + " \u0444\u0443\u043d\u043a\u0446\u0438\u0439\u2026";
            case "tr": return n + " \u00f6zellik ara\u2026";
            default: return "Search " + count + " features\u2026";
        }
    }

    /**
     * Native idiomatic Cockpit & Command Studios strings across VI, EN, DE, JA, KO, ZH, AR (RTL),
     * FR, ES, RU, and TR so switching global Aurora language transforms the entire homepage cleanly.
     */
    public static String hub(String key) {
        String b = baseLang();
        switch (key) {
            case "master_pause_title":
                switch (b) {
                    case "vi": return "T\u1ea1m d\u1eebng to\u00e0n b\u1ed9 (Tr\u1eeb kh\u00f3a b\u1ea3o m\u1eadt)";
                    case "de": return "Master-Pause (ohne App-Sperre)";
                    case "ja": return "\u4e00\u62ec\u4e00\u6642\u505c\u6b62 (\u30ed\u30c3\u30af\u9664\u304f)";
                    case "ko": return "\uc804\uccb4 \uc77c\uc2dc\uc911\uc9c0 (\uc7a0\uae08 \uc81c\uc678)";
                    case "zh-cn": return "\u5168\u5c40\u6682\u505c\uff08\u4fdd\u7559\u5e94\u7528\u9501\uff09";
                    case "zh-tw": return "\u5168\u57df\u66ab\u505c\uff08\u4fdd\u7559\u61c9\u7528\u9396\uff09";
                    case "ar": return "\u0625\u064a\u0642\u0627\u0641 \u0645\u0624\u0642\u062a \u0634\u0627\u0645\u0644 (\u064a\u0628\u0642\u064a \u0642\u0641\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642)";
                    case "fr": return "Pause globale (hors verrouillage)";
                    case "es": return "Pausa global (sin bloqueo)";
                    case "ru": return "\u041e\u0431\u0449\u0430\u044f \u043f\u0430\u0443\u0437\u0430 (\u0431\u0435\u0437 \u0431\u043b\u043e\u043a\u0438\u0440\u043e\u0432\u043a\u0438)";
                    case "tr": return "T\u00fcm\u00fcn\u00fc Duraklat (Kilit hari\u00e7)";
                    default: return "Master Pause (Bypass non-security hooks)";
                }
            case "master_pause_desc":
                switch (b) {
                    case "vi": return "T\u1ea1m tr\u1ea3 v\u1ec1 h\u00e0nh vi Google Photos g\u1ed1c m\u00e0 kh\u00f4ng m\u1ea5t c\u00e0i\u00A0\u0111\u1eb7t. Kh\u00f3a \u1ee9ng d\u1ee5ng v\u1eabn \u0111\u01b0\u1ee3c gi\u1eef.";
                    case "de": return "Stellt vor\u00fcbergehend das Standardverhalten wieder her, ohne Einstellungen zu verlieren. App-Sperre bleibt aktiv.";
                    case "ja": return "\u8a2d\u5b9a\u3092\u4fdd\u3063\u305f\u307e\u307e\u6a19\u6e96\u52d5\u4f5c\u3078\u4e00\u6642\u5fa9\u5e30\u3057\u307e\u3059\u3002\u30ed\u30c3\u30af\u306f\u7dad\u6301\u3055\u308c\u307e\u3059\u3002";
                    case "ko": return "\uc124\uc815\uc744 \uc720\uc9c0\ud55c \ucc44 \uae30\ubcf8 \ub3d9\uc791\uc73c\ub85c \uc77c\uc2dc \ubcf5\uc6d0\ud569\ub2c8\ub2e4. \uc571 \uc7a0\uae08\uc740 \uacc4\uc18d \uc720\uc9c0\ub429\ub2c8\ub2e4.";
                    case "zh-cn": return "\u4e34\u65f6\u6062\u590d\u539f\u7248\u884c\u4e3a\u4e14\u4e0d\u4e22\u5931\u8bbe\u7f6e\uff0c\u5e94\u7528\u9501\u4ecd\u4fdd\u6301\u5f00\u542f\u3002";
                    case "zh-tw": return "\u66ab\u6642\u6062\u5fa9\u539f\u7248\u884c\u70ba\u4e14\u4e0d\u907a\u5931\u8a2d\u5b9a\uff0c\u61c9\u7528\u9396\u4ecd\u4fdd\u6301\u958b\u555f\u3002";
                    case "ar": return "\u064a\u0633\u062a\u0639\u064a\u062f \u0627\u0644\u0633\u0644\u0648\u0643 \u0627\u0644\u0623\u0635\u0644\u064a \u0645\u0624\u0642\u062a\u064b\u0627 \u062f\u0648\u0646 \u0641\u0642\u062f\u0627\u0646 \u0625\u0639\u062f\u0627\u062f\u0627\u062a\u0643. \u064a\u0628\u0642\u0649 \u0642\u0641\u0644 \u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0646\u0634\u0637\u064b\u0627.";
                    case "fr": return "Restaure temporairement le comportement d\u2019origine sans perdre vos r\u00e9glages. Le verrouillage reste actif.";
                    case "es": return "Restaura temporalmente el comportamiento original sin perder ajustes. El bloqueo sigue activo.";
                    case "ru": return "\u0412\u0440\u0435\u043c\u0435\u043d\u043d\u043e \u0432\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442 \u0441\u0442\u0430\u043d\u0434\u0430\u0440\u0442\u043d\u043e\u0435 \u043f\u043e\u0432\u0435\u0434\u0435\u043d\u0438\u0435 \u0431\u0435\u0437 \u043f\u043e\u0442\u0435\u0440\u0438 \u043d\u0430\u0441\u0442\u0440\u043e\u0435\u043a. \u0411\u043b\u043e\u043a\u0438\u0440\u043e\u0432\u043a\u0430 \u0441\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442\u0441\u044f.";
                    case "tr": return "Ayarlar\u0131n\u0131z\u0131 kaybetmeden ge\u00e7ici olarak orijinal davran\u0131\u015fa d\u00f6ner. Uygulama kilidi etkin kal\u0131r.";
                    default: return "Temporarily restore stock Photos behavior without losing toggles. App Lock stays active.";
                }
            case "command_studios":
                switch (b) {
                    case "vi": return "Trung t\u00e2m \u0111i\u1ec1u khi\u1ec3n & Studio";
                    case "de": return "Kommando-Studios";
                    case "ja": return "\u30b3\u30de\u30f3\u30c9\u30b9\u30bf\u30b8\u30aa";
                    case "ko": return "\ucee4\ub9e8\ub4dc \uc2a4\ud29c\ub514\uc624";
                    case "zh-cn": return "\u63a7\u5236\u5de5\u4f5c\u5ba4";
                    case "zh-tw": return "\u63a7\u5236\u5de5\u4f5c\u5ba4";
                    case "ar": return "\u0645\u0631\u0643\u0632 \u0627\u0644\u0623\u062f\u0648\u0627\u062a \u0648\u0627\u0644\u0627\u0633\u062a\u0648\u062f\u064a\u0648";
                    case "fr": return "Studios de commande";
                    case "es": return "Estudios de control";
                    case "ru": return "\u041f\u0430\u043d\u0435\u043b\u044c \u0441\u0442\u0443\u0434\u0438\u0439";
                    case "tr": return "Komut St\u00fcdyolar\u0131";
                    default: return "Command Studios";
                }
            case "tab_featured":
                switch (b) {
                    case "vi": return "N\u1ed5i b\u1eadt";
                    case "de": return "Empfohlen";
                    case "ja": return "\u6ce8\u76ee";
                    case "ko": return "\ucd94\ucc9c";
                    case "zh-cn": return "\u7cbe\u9009";
                    case "zh-tw": return "\u7cbe\u9078";
                    case "ar": return "\u0645\u0645\u064a\u0632";
                    case "fr": return "\u00c0 la une";
                    case "es": return "Destacados";
                    case "ru": return "\u0413\u043b\u0430\u0432\u043d\u043e\u0435";
                    case "tr": return "\u00d6ne \u00e7\u0131kan";
                    default: return "Featured";
                }
            case "tab_pixel_cloud":
                switch (b) {
                    case "vi": return "Pixel & Cloud";
                    case "de": return "Pixel & Cloud";
                    case "ja": return "Pixel & \u30af\u30e9\u30a6\u30c9";
                    case "ko": return "Pixel & \ud074\ub77c\uc6b0\ub4dc";
                    case "zh-cn": return "Pixel \u4e0e\u4e91\u7aef";
                    case "zh-tw": return "Pixel \u8207\u96f2\u7aef";
                    case "ar": return "\u0628\u0643\u0633\u0644 \u0648\u0627\u0644\u0633\u062d\u0627\u0628\u0629";
                    case "fr": return "Pixel & Cloud";
                    case "es": return "Pixel y Nube";
                    case "ru": return "Pixel \u0438 \u041e\u0431\u043b\u0430\u043a\u043e";
                    case "tr": return "Pixel & Bulut";
                    default: return "Pixel & Cloud";
                }
            case "tab_privacy":
                switch (b) {
                    case "vi": return "Ri\u00eang t\u01b0 & K\u00e9t";
                    case "de": return "Datenschutz";
                    case "ja": return "\u30d7\u30e9\u30a4\u30d0\u30b7\u30fc";
                    case "ko": return "\ubcf4\uc548 & \uae08\uace0";
                    case "zh-cn": return "\u9690\u79c1\u4e0e\u4fdd\u9669\u7bb1";
                    case "zh-tw": return "\u96b1\u79c1\u8207\u4fdd\u96aa\u7bb1";
                    case "ar": return "\u0627\u0644\u062e\u0635\u0648\u0635\u064a\u0629 \u0648\u0627\u0644\u062e\u0632\u0646\u0629";
                    case "fr": return "Vie priv\u00e9e";
                    case "es": return "Privacidad";
                    case "ru": return "\u041f\u0440\u0438\u0432\u0430\u0442\u043d\u043e\u0441\u0442\u044c";
                    case "tr": return "Gizlilik & Kasa";
                    default: return "Privacy & Vault";
                }
            case "tab_media":
                switch (b) {
                    case "vi": return "\u1ea2nh & Video";
                    case "de": return "Foto & Video";
                    case "ja": return "\u5199\u771f\u30fb\u52d5\u753b";
                    case "ko": return "\uc0ac\uc9c4 & \ub3d9\uc601\uc0c1";
                    case "zh-cn": return "\u7167\u7247\u4e0e\u89c6\u9891";
                    case "zh-tw": return "\u76f8\u7247\u8207\u5f71\u7247";
                    case "ar": return "\u0627\u0644\u0635\u0648\u0631 \u0648\u0627\u0644\u0641\u064a\u062f\u064a\u0648";
                    case "fr": return "Photo & Vid\u00e9o";
                    case "es": return "Foto y Video";
                    case "ru": return "\u0424\u043e\u0442\u043e \u0438 \u0432\u0438\u0434\u0435\u043e";
                    case "tr": return "Foto & Video";
                    default: return "Photo & Video";
                }
            case "tab_tools":
                switch (b) {
                    case "vi": return "C\u00f4ng c\u1ee5";
                    case "de": return "Werkzeuge";
                    case "ja": return "\u30c4\u30fc\u30eb";
                    case "ko": return "\ub3c4\uad6c";
                    case "zh-cn": return "\u5de5\u5177\u4e0e\u7cfb\u7edf";
                    case "zh-tw": return "\u5de5\u5177\u8207\u7cfb\u7d71";
                    case "ar": return "\u0627\u0644\u0623\u062f\u0648\u0627\u062a";
                    case "fr": return "Outils";
                    case "es": return "Herramientas";
                    case "ru": return "\u0418\u043d\u0441\u0442\u0440\u0443\u043c\u0435\u043d\u0442\u044b";
                    case "tr": return "Ara\u00e7lar";
                    default: return "Tools";
                }
            case "studio_device_profile":
                switch (b) {
                    case "vi": return "H\u1ed3 s\u01a1 thi\u1ebft b\u1ecb Pixel";
                    case "de": return "Pixel-Ger\u00e4teprofil";
                    case "ja": return "Pixel \u7aef\u672b\u30d7\u30ed\u30d5\u30a1\u30a4\u30eb";
                    case "ko": return "Pixel \uae30\uae30 \ud504\ub85c\ud544";
                    case "zh-cn": return "Pixel \u8bbe\u5907\u914d\u7f6e";
                    case "zh-tw": return "Pixel \u88dd\u7f6e\u8a2d\u5b9a";
                    case "ar": return "\u0645\u0644\u0641 \u062c\u0647\u0627\u0632 Pixel";
                    case "fr": return "Profil Pixel";
                    case "es": return "Perfil de Pixel";
                    case "ru": return "\u041f\u0440\u043e\u0444\u0438\u043b\u044c Pixel";
                    case "tr": return "Pixel Cihaz Profili";
                    default: return "Pixel Device Profile";
                }
            case "studio_backup_health":
                switch (b) {
                    case "vi": return "Sao l\u01b0u & D\u1ef1 to\u00e1n";
                    case "de": return "Backup & Prognose";
                    case "ja": return "\u30d0\u30c3\u30af\u30a2\u30c3\u30d7\u8a3a\u65ad";
                    case "ko": return "\ubc31\uc5c5 \ubc0f \uc608\uce21";
                    case "zh-cn": return "\u5907\u4efd\u4e0e\u9884\u4f30";
                    case "zh-tw": return "\u5099\u4efd\u8207\u9810\u4f30";
                    case "ar": return "\u0635\u062d\u0629 \u0627\u0644\u0646\u0633\u062e \u0627\u0644\u0627\u062d\u062a\u064a\u0627\u0637\u064a";
                    case "fr": return "Sauvegarde & Sant\u00e9";
                    case "es": return "Copia y Salud";
                    case "ru": return "\u0421\u0442\u0430\u0442\u0443\u0441 \u0431\u044d\u043a\u0430\u043f\u0430";
                    case "tr": return "Yedek & Tahmin";
                    default: return "Backup & Forecast";
                }
            case "studio_exif":
                switch (b) {
                    case "vi": return "Chia s\u1ebb s\u1ea1ch & EXIF";
                    case "de": return "EXIF & Sicher teilen";
                    case "ja": return "EXIF\u524a\u9664 & \u5171\u6709";
                    case "ko": return "EXIF \uc81c\uac70 \uacf5\uc720";
                    case "zh-cn": return "\u6e05\u7406 EXIF \u4e0e\u5206\u4eab";
                    case "zh-tw": return "\u6e05\u7406 EXIF \u8207\u5206\u4eab";
                    case "ar": return "\u0645\u0634\u0627\u0631\u0643\u0629 \u0622\u0645\u0646\u0629 \u0648EXIF";
                    case "fr": return "Partage propre EXIF";
                    case "es": return "Compartir sin EXIF";
                    case "ru": return "\u0427\u0438\u0441\u0442\u044b\u0439 EXIF";
                    case "tr": return "Temiz Payla\u015f\u0131m EXIF";
                    default: return "Clean Share & EXIF";
                }
            case "studio_local_vault":
                switch (b) {
                    case "vi": return "K\u00e9t s\u1eaft AES-256";
                    case "de": return "AES-256 Tresor";
                    case "ja": return "\u6697\u53f7\u5316\u91d1\u5eab AES-256";
                    case "ko": return "AES-256 \uc554\ud638 \uae08\uace0";
                    case "zh-cn": return "AES-256 \u52a0\u5bc6\u4fdd\u9669\u7bb1";
                    case "zh-tw": return "AES-256 \u52a0\u5bc6\u4fdd\u96aa\u7bb1";
                    case "ar": return "\u062e\u0632\u0646\u0629 AES-256 \u0645\u0634\u0641\u0631\u0629";
                    case "fr": return "Coffre AES-256";
                    case "es": return "B\u00f3veda AES-256";
                    case "ru": return "\u0421\u0435\u0439\u0444 AES-256";
                    case "tr": return "\u015eifreli Kasa AES-256";
                    default: return "Encrypted Vault";
                }
            case "studio_hygiene":
                switch (b) {
                    case "vi": return "D\u1ecdn tr\u00f9ng & \u1ea2nh m\u1edd";
                    case "de": return "Speicher-Hygiene";
                    case "ja": return "\u91cd\u8907\u30fb\u30d6\u30ec\u6574\u7406";
                    case "ko": return "\uc911\ubcf5 \uc0ac\uc9c4 \uc815\ub9ac";
                    case "zh-cn": return "\u5b58\u50a8\u6e05\u7406\u4e0e\u53bb\u91cd";
                    case "zh-tw": return "\u5132\u5b58\u6e05\u7406\u8207\u53bb\u91cd";
                    case "ar": return "\u062a\u0646\u0638\u064a\u0641 \u0627\u0644\u0645\u0643\u0631\u0631\u0627\u062a";
                    case "fr": return "Nettoyage doublons";
                    case "es": return "Limpieza y duplicados";
                    case "ru": return "\u041e\u0447\u0438\u0441\u0442\u043a\u0430 \u0434\u0443\u0431\u043b\u0435\u0439";
                    case "tr": return "Depolama Temizli\u011fi";
                    default: return "Storage Hygiene";
                }
            case "studio_viewer":
                switch (b) {
                    case "vi": return "Tr\u00ecnh xem & Video";
                    case "de": return "Viewer & Video";
                    case "ja": return "\u30d3\u30e5\u30fc\u30a2\u30fc & \u52d5\u753b";
                    case "ko": return "\ubdf0\uc5b4 & \ub3d9\uc601\uc0c1";
                    case "zh-cn": return "\u67e5\u770b\u5668\u4e0e\u89c6\u9891";
                    case "zh-tw": return "\u6aa2\u8996\u5668\u8207\u5f71\u7247";
                    case "ar": return "\u0627\u0644\u0639\u0627\u0631\u0636 \u0648\u0627\u0644\u0641\u064a\u062f\u064a\u0648";
                    case "fr": return "Lecteur & Vid\u00e9o";
                    case "es": return "Visor y Video";
                    case "ru": return "\u041f\u0440\u043e\u0441\u043c\u043e\u0442\u0440 \u0438 \u0432\u0438\u0434\u0435\u043e";
                    case "tr": return "G\u00f6r\u00fcnt\u00fcleyici & Video";
                    default: return "Viewer & Video";
                }
            case "sub_auto_scrub_on":
                switch (b) {
                    case "vi": return "T\u1ef1 x\u00f3a GPS: B\u1eacT";
                    case "de": return "Auto-EXIF: EIN";
                    case "ja": return "\u81ea\u52d5GPS\u524a\u9664: \u30aa\u30f3";
                    case "ko": return "\uc790\ub3d9 GPS \uc81c\uac70: \ucf1c\uc9d0";
                    case "zh-cn": return "\u81ea\u52a8\u6e05GPS: \u5f00";
                    case "zh-tw": return "\u81ea\u52d5\u6e05GPS: \u958b";
                    case "ar": return "\u062d\u0630\u0641 GPS \u062a\u0644\u0642\u0627\u0626\u064a: \u062a\u0634\u063a\u064a\u0644";
                    case "fr": return "Nettoyage GPS : ACTIF";
                    case "es": return "Limpieza GPS: ON";
                    case "ru": return "\u0410\u0432\u0442\u043e-GPS: \u0412\u041a\u041b";
                    case "tr": return "Oto-GPS silme: A\u00c7IK";
                    default: return "Auto-scrub: ON";
                }
            case "sub_manual_saf":
                switch (b) {
                    case "vi": return "X\u00f3a th\u1ee7 c\u00f4ng \u2022 Soi EXIF";
                    case "de": return "Manuell SAF \u2022 EXIF";
                    case "ja": return "\u624b\u52d5SAF \u2022 EXIF\u691c\u67fb";
                    case "ko": return "\uc218\ub3d9 SAF \u2022 EXIF \uac80\uc0ac";
                    case "zh-cn": return "\u624b\u52a8 SAF \u2022 EXIF \u68c0\u67e5";
                    case "zh-tw": return "\u624b\u52d5 SAF \u2022 EXIF \u6aa2\u67e5";
                    case "ar": return "\u0641\u062d\u0635 EXIF \u064a\u062f\u0648\u064a SAF";
                    case "fr": return "SAF manuel \u2022 Audit";
                    case "es": return "SAF manual \u2022 EXIF";
                    case "ru": return "\u0420\u0443\u0447\u043d\u043e\u0439 SAF \u2022 EXIF";
                    case "tr": return "Manuel SAF \u2022 EXIF";
                    default: return "Manual SAF \u2022 Audit";
                }
            case "sub_locked_decoy":
                switch (b) {
                    case "vi": return " t\u1ec7p \u2022 PIN chim m\u1ed3i";
                    case "de": return " gesperrt \u2022 Tarn-PIN";
                    case "ja": return " \u4ef6 \u2022 \u30c0\u30df\u30fcPIN";
                    case "ko": return " \uc7a0\uae40 \u2022 \ubbf8\ub07c PIN";
                    case "zh-cn": return " \u5df2\u9501 \u2022 \u4f2a\u88c5 PIN";
                    case "zh-tw": return " \u5df2\u9396 \u2022 \u507d\u88dd PIN";
                    case "ar": return " \u0645\u0644\u0641 \u2022 PIN \u0648\u0647\u0645\u064a";
                    case "fr": return " verrouill\u00e9s \u2022 PIN leurre";
                    case "es": return " ocultos \u2022 PIN se\u00f1uelo";
                    case "ru": return " \u0441\u043a\u0440\u044b\u0442\u043e \u2022 \u041b\u043e\u0436\u043d\u044b\u0439 PIN";
                    case "tr": return " kilitli \u2022 Sahte PIN";
                    default: return " locked \u2022 Decoy PIN";
                }
            case "sub_hygiene":
                switch (b) {
                    case "vi": return "Tr\u00f9ng \u2022 M\u1edd \u2022 Video n\u1eb7ng";
                    case "de": return "Duplikate \u2022 Unsch\u00e4rfe";
                    case "ja": return "\u91cd\u8907 \u2022 \u30d6\u30ec \u2022 \u5927\u5bb9\u91cf";
                    case "ko": return "\uc911\ubcf5 \u2022 \ud750\ub9bc \u2022 \ub300\uc6a9\ub7c9";
                    case "zh-cn": return "\u91cd\u590d \u2022 \u6a21\u7cca \u2022 \u5927\u89c6\u9891";
                    case "zh-tw": return "\u91cd\u8907 \u2022 \u6a21\u7cca \u2022 \u5927\u5f71\u7247";
                    case "ar": return "\u0645\u0643\u0631\u0631 \u2022 \u0636\u0628\u0627\u0628\u064a \u2022 \u0643\u0628\u064a\u0631";
                    case "fr": return "Doublons \u2022 Flou \u2022 0B";
                    case "es": return "Duplicados \u2022 Borrosas";
                    case "ru": return "\u0414\u0443\u0431\u043b\u0438 \u2022 \u0420\u0430\u0437\u043c\u044b\u0442\u044b\u0435";
                    case "tr": return "Kopya \u2022 Bulan\u0131k \u2022 B\u00fcy\u00fck";
                    default: return "SHA-256 \u2022 Blur \u2022 0B";
                }
            case "studio_offline_search":
                switch (b) {
                    case "vi": return "T\u00ecm \u1ea3nh & Dung l\u01b0\u1ee3ng";
                    case "de": return "Offline-Suche & Gr\u00f6\u00dfe";
                    case "ja": return "\u30aa\u30d5\u30e9\u30a4\u30f3\u691c\u7d22\u30fb\u5bb9\u91cf";
                    case "ko": return "\uc624\ud504\ub77c\uc778 \uac80\uc0c9 \u00b7 \uc6a9\ub7c9";
                    case "zh-cn": return "\u79bb\u7ebf\u641c\u7d22\u4e0e\u5360\u7528";
                    case "zh-tw": return "\u96e2\u7dda\u641c\u5c0b\u8207\u5bb9\u91cf";
                    case "ar": return "\u0628\u062d\u062b \u0645\u062d\u0644\u064a \u0648\u0627\u0644\u0645\u0633\u0627\u062d\u0629";
                    case "fr": return "Recherche & Taille";
                    case "es": return "B\u00fasqueda y Tama\u00f1o";
                    case "ru": return "\u041f\u043e\u0438\u0441\u043a \u0438 \u0440\u0430\u0437\u043c\u0435\u0440";
                    case "tr": return "\u00c7evrimd\u0131\u015f\u0131 Arama";
                    default: return "Offline Search & Size";
                }
            case "sub_offline_search":
                switch (b) {
                    case "vi": return "EXIF \u2022 N\u1eb7ng nh\u1ea5t \u2022 So\u00e1t l\u1ed7i";
                    case "de": return "EXIF \u2022 Gr\u00f6\u00dfte \u2022 Pr\u00fcfung";
                    case "ja": return "EXIF \u2022 \u5927\u5bb9\u91cf \u2022 \u8a3a\u65ad";
                    case "ko": return "EXIF \u2022 \ub300\uc6a9\ub7c9 \u2022 \uc810\uac80";
                    case "zh-cn": return "EXIF \u2022 \u5927\u6587\u4ef6 \u2022 \u6392\u67e5";
                    case "zh-tw": return "EXIF \u2022 \u5927\u6a94\u6848 \u2022 \u6aa2\u67e5";
                    case "ar": return "\u2066EXIF\u2069 \u2022 \u0627\u0644\u0623\u0643\u0628\u0631 \u2022 \u0641\u062d\u0635";
                    case "fr": return "EXIF \u2022 Volumineux \u2022 Audit";
                    case "es": return "EXIF \u2022 Mayores \u2022 Auditor\u00eda";
                    case "ru": return "EXIF \u2022 \u041a\u0440\u0443\u043f\u043d\u044b\u0435 \u2022 \u0410\u0443\u0434\u0438\u0442";
                    case "tr": return "EXIF \u2022 En b\u00fcy\u00fck \u2022 Denetim";
                    default: return "EXIF \u2022 Largest \u2022 Audit";
                }
            case "studio_swipe_cleaner":
                switch (b) {
                    case "vi": return "Qu\u1eb9t d\u1ecdn r\u00e1c \u1ea3nh";
                    case "de": return "Wisch-Bereinigung";
                    case "ja": return "\u30b9\u30ef\u30a4\u30d7\u5199\u771f\u6574\u7406";
                    case "ko": return "\uc2a4\uc640\uc774\ud504 \uc0ac\uc9c4 \uc815\ub9ac";
                    case "zh-cn": return "\u6ed1\u52a8\u6e05\u7406\u7167\u7247";
                    case "zh-tw": return "\u6ed1\u52d5\u6e05\u7406\u76f8\u7247";
                    case "ar": return "\u062a\u0646\u0638\u064a\u0641 \u0627\u0644\u0635\u0648\u0631 \u0628\u0627\u0644\u0633\u062d\u0628";
                    case "fr": return "Tri par glissement";
                    case "es": return "Limpieza al deslizar";
                    case "ru": return "\u0421\u0432\u0430\u0439\u043f-\u043e\u0447\u0438\u0441\u0442\u043a\u0430 \u0444\u043e\u0442\u043e";
                    case "tr": return "Kayd\u0131rarak Temizle";
                    default: return "Swipe Photo Cleaner";
                }
            case "sub_swipe_cleaner":
                switch (b) {
                    case "vi": return "Gi\u1eef / Th\u00f9ng r\u00e1c / K\u00e9t";
                    case "de": return "Behalten / Papierkorb";
                    case "ja": return "\u6b8b\u3059 / \u30b4\u30df\u7bb1 / \u91d1\u5eab";
                    case "ko": return "\ubcf4\uad00 / \ud734\uc9c0\ud1b5 / \uae08\uace0";
                    case "zh-cn": return "\u4fdd\u7559 / \u56de\u6536\u7ad9 / \u4fdd\u9669\u7bb1";
                    case "zh-tw": return "\u4fdd\u7559 / \u5783\u573e\u6876 / \u4fdd\u96aa\u7bb1";
                    case "ar": return "\u062d\u0641\u0638 / \u0633\u0644\u0629 / \u062e\u0632\u0646\u0629";
                    case "fr": return "Garder / Corbeille / Coffre";
                    case "es": return "Guardar / Papelera";
                    case "ru": return "\u041e\u0441\u0442\u0430\u0432\u0438\u0442\u044c / \u041a\u043e\u0440\u0437\u0438\u043d\u0430";
                    case "tr": return "Sakla / \u00c7\u00f6p / Kasa";
                    default: return "Keep / Trash / Vault";
                }
            default:
                return key;
        }
    }

    /** Localized Pixel Profile short badge so DE/JA/AR/FR/ES never show English "Auto". */
    public static String formatProfileBadgeLocalized(String rawEn, String rawVi) {
        String b = baseLang();
        if ("vi".equals(b)) return rawVi;
        if (rawEn != null && rawEn.startsWith("Auto \u2022 ")) {
            String suffix = rawEn.substring(7);
            switch (b) {
                case "de": return "Auto \u2022 " + suffix;
                case "ja": return "\u81ea\u52d5 \u2022 " + suffix;
                case "ko": return "\uc790\ub3d9 \u2022 " + suffix;
                case "zh-cn": return "\u81ea\u52a8 \u2022 " + suffix;
                case "zh-tw": return "\u81ea\u52d5 \u2022 " + suffix;
                case "ar": return "\u062a\u0644\u0642\u0627\u0626\u064a \u2022 \u2066" + suffix + "\u2069";
                case "ru": return "\u0410\u0432\u0442\u043e \u2022 " + suffix;
                case "tr": return "Otomatik \u2022 " + suffix;
                default: return rawEn;
            }
        }
        return rawEn != null ? rawEn : rawVi;
    }
}
