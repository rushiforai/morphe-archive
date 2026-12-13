/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.settings;

import android.content.Context;

import java.util.Locale;

import app.zaxor.aurora.AuroraI18n;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Native idiomatic Aurora X0R v5.0 multilingual resolver for Zalo X0R Cockpit & Command Studios
 * across 12 major languages (VI, EN, DE, JA, KO, ZH-CN, ZH-TW, AR RTL, FR, ES, RU, TR) with full
 * 222+ language / 248 locale fallback via {@link AuroraI18n}.
 */
public final class ZaloI18n {
    private ZaloI18n() { }

    public static String effectiveLang(Context ctx) {
        boolean vi = ZaloEnv.isVietnamese(Patch.CORE, ctx);
        return AuroraI18n.resolveForAurora(ctx, vi);
    }

    private static String baseLang(Context ctx) {
        String eff = effectiveLang(ctx).toLowerCase(Locale.ROOT);
        if (eff.startsWith("zh-tw") || eff.startsWith("zh-hk") || eff.startsWith("zh-hant")) return "zh-tw";
        if (eff.startsWith("zh")) return "zh-cn";
        int dash = eff.indexOf('-');
        return dash > 0 ? eff.substring(0, dash) : eff;
    }

    public static String hub(Context ctx, String key) {
        String b = baseLang(ctx);
        switch (key) {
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
            case "tab_security":
                switch (b) {
                    case "vi": return "B\u1ea3o m\u1eadt VN";
                    case "de": return "Sicherheit";
                    case "ja": return "\u30bb\u30ad\u30e5\u30ea\u30c6\u30a3";
                    case "ko": return "\ubcf4\uc548";
                    case "zh-cn": return "\u5b89\u5168\u9632\u62a4";
                    case "zh-tw": return "\u5b89\u5168\u9632\u8b77";
                    case "ar": return "\u0627\u0644\u0623\u0645\u0627\u0646 \u0648\u0627\u0644\u062e\u0635\u0648\u0635\u064a\u0629";
                    case "fr": return "S\u00e9curit\u00e9";
                    case "es": return "Seguridad";
                    case "ru": return "\u0417\u0430\u0449\u0438\u0442\u0430";
                    case "tr": return "G\u00fcvenlik";
                    default: return "Security";
                }
            case "tab_work":
                switch (b) {
                    case "vi": return "C\u00f4ng vi\u1ec7c & QR";
                    case "de": return "Arbeit & QR";
                    case "ja": return "\u4ed5\u4e8b\u30fbQR";
                    case "ko": return "\uc5c5\ubb34 & QR";
                    case "zh-cn": return "\u529e\u516c\u4e0eQR";
                    case "zh-tw": return "\u8fa6\u516c\u8207QR";
                    case "ar": return "\u0627\u0644\u0639\u0645\u0644 \u0648QR";
                    case "fr": return "Travail & QR";
                    case "es": return "Trabajo y QR";
                    case "ru": return "\u0420\u0430\u0431\u043e\u0442\u0430 \u0438 QR";
                    case "tr": return "\u0130\u015f & QR";
                    default: return "Work & QR";
                }
            case "tab_visual":
                switch (b) {
                    case "vi": return "Giao di\u1ec7n & K\u00ednh";
                    case "de": return "Optik & Glas";
                    case "ja": return "\u5916\u89b3\u30fb\u30ac\u30e9\u30b9";
                    case "ko": return "\ud14c\ub9c8 & \uae00\ub798\uc2a4";
                    case "zh-cn": return "\u5916\u89c2\u4e0e\u73bb\u7483";
                    case "zh-tw": return "\u5916\u89c0\u8207\u73bb\u7483";
                    case "ar": return "\u0627\u0644\u0645\u0638\u0647\u0631 \u0648\u0627\u0644\u0632\u062c\u0627\u062c";
                    case "fr": return "Verre & Th\u00e8me";
                    case "es": return "Estilo y Vidrio";
                    case "ru": return "\u0421\u0442\u0438\u043b\u044c \u0438 \u0441\u0442\u0435\u043a\u043b\u043e";
                    case "tr": return "Cam & Tema";
                    default: return "Glass & Theme";
                }
            case "tab_media":
                switch (b) {
                    case "vi": return "Media & Cu\u1ed9c g\u1ecdi";
                    case "de": return "Medien & Anrufe";
                    case "ja": return "\u30e1\u30c7\u30a3\u30a2\u30fb\u901a\u8a71";
                    case "ko": return "\ubbf8\ub514\uc5b4 & \ud1b5\ud654";
                    case "zh-cn": return "\u5a92\u4f53\u4e0e\u901a\u8bdd";
                    case "zh-tw": return "\u5a92\u9ad4\u8207\u901a\u8a71";
                    case "ar": return "\u0627\u0644\u0648\u0633\u0627\u0626\u0637 \u0648\u0627\u0644\u0645\u0643\u0627\u0644\u0645\u0627\u062a";
                    case "fr": return "M\u00e9dia & Appels";
                    case "es": return "Media y Llamadas";
                    case "ru": return "\u041c\u0435\u0434\u0438\u0430 \u0438 \u0437\u0432\u043e\u043d\u043a\u0438";
                    case "tr": return "Medya & Arama";
                    default: return "Media & Calls";
                }
            case "st_ghost":
                switch (b) {
                    case "vi": return "\u1ea8n danh 1 ch\u1ea1m";
                    case "de": return "Ghost-Modus";
                    case "ja": return "\u30b4\u30fc\u30b9\u30c8\u30e2\u30fc\u30c9";
                    case "ko": return "\uace0\uc2a4\ud2b8 \ubaa8\ub4dc";
                    case "zh-cn": return "\u4e00\u952e\u9690\u8eab\u6a21\u5f0f";
                    case "zh-tw": return "\u4e00\u9375\u96b1\u8eab\u6a21\u5f0f";
                    case "ar": return "\u0627\u0644\u0648\u0636\u0639 \u0627\u0644\u0634\u0628\u062d\u064a";
                    case "fr": return "Mode Fant\u00f4me";
                    case "es": return "Modo Fantasma";
                    case "ru": return "\u0420\u0435\u0436\u0438\u043c \u043f\u0440\u0438\u0437\u0440\u0430\u043a\u0430";
                    case "tr": return "Hayalet Modu";
                    default: return "1-Tap Ghost Mode";
                }
            case "st_vietqr":
                switch (b) {
                    case "vi": return "VietQR & STK VN";
                    case "de": return "VietQR & Bank-Check";
                    case "ja": return "VietQR\u30fb\u9280\u884c\u691c\u8a3c";
                    case "ko": return "VietQR \uc740\ud589 \uac80\uc99d";
                    case "zh-cn": return "VietQR \u94f6\u884c\u6821\u9a8c";
                    case "zh-tw": return "VietQR \u9280\u884c\u6821\u9a57";
                    case "ar": return "VietQR \u0648\u0627\u0644\u0628\u0646\u0648\u0643";
                    case "fr": return "VietQR & Banques";
                    case "es": return "VietQR y Bancos";
                    case "ru": return "VietQR \u0438 \u0431\u0430\u043d\u043a\u0438";
                    case "tr": return "VietQR & Banka";
                    default: return "VietQR & Bank Guard";
                }
            case "st_mosaic":
                switch (b) {
                    case "vi": return "Che m\u1edd & D\u1ea5u CCCD";
                    case "de": return "Mosaik & Ausweis";
                    case "ja": return "\u30e2\u30b6\u30a4\u30af\u30fb\u900f\u304b\u3057";
                    case "ko": return "\ubaa8\uc790\uc774\ud06c & \uc2e0\ubd84\uc99d";
                    case "zh-cn": return "\u9a6c\u8d5b\u514b\u4e0e\u8bc1\u4ef6\u6c34\u5370";
                    case "zh-tw": return "\u99ac\u8cfd\u514b\u8207\u8b49\u4ef6\u6d6e\u6c34\u5370";
                    case "ar": return "\u062a\u0645\u0648\u064a\u0647 \u0648\u0639\u0644\u0627\u0645\u0629 \u0627\u0644\u0647\u0648\u064a\u0629";
                    case "fr": return "Mosa\u00efque & Filigrane";
                    case "es": return "Mosaico y Sello ID";
                    case "ru": return "\u041c\u043e\u0437\u0430\u0438\u043a\u0430 \u0438 \u0448\u0442\u0430\u043c\u043f";
                    case "tr": return "Mozaik & Kimlik";
                    default: return "Mosaic & ID Stamp";
                }
            case "st_kxv":
                switch (b) {
                    case "vi": return "K\u00e9t AES-256 (.kxv)";
                    case "de": return "AES-256 Tresor";
                    case "ja": return "\u6697\u53f7\u5316\u91d1\u5eab AES-256";
                    case "ko": return "AES-256 \uc554\ud638 \uae08\uace0";
                    case "zh-cn": return "AES-256 \u672c\u5730\u4fdd\u9669\u7bb1";
                    case "zh-tw": return "AES-256 \u672c\u5730\u4fdd\u96aa\u7bb1";
                    case "ar": return "\u062e\u0632\u0646\u0629 AES-256";
                    case "fr": return "Coffre AES-256";
                    case "es": return "B\u00f3veda AES-256";
                    case "ru": return "\u0421\u0435\u0439\u0444 AES-256";
                    case "tr": return "AES-256 Kasa";
                    default: return "AES-256 Vault";
                }
            case "st_quiet":
                switch (b) {
                    case "vi": return "L\u1ecbch im l\u1eb7ng & VIP";
                    case "de": return "Ruhezeit & VIP";
                    case "ja": return "\u4f11\u61a9\u30b9\u30b1\u30b8\u30e5\u30fc\u30eb";
                    case "ko": return "\ud734\uc2dd \uc2dc\uac04 & VIP";
                    case "zh-cn": return "\u514d\u6253\u6270\u4e0e VIP";
                    case "zh-tw": return "\u514d\u6253\u64fe\u8207 VIP";
                    case "ar": return "\u062c\u062f\u0648\u0644 \u0627\u0644\u0647\u062f\u0648\u0621 \u0648VIP";
                    case "fr": return "Heures calmes & VIP";
                    case "es": return "Silencio y VIP";
                    case "ru": return "\u0422\u0438\u0445\u0438\u0435 \u0447\u0430\u0441\u044b \u0438 VIP";
                    case "tr": return "Sessiz Saat & VIP";
                    default: return "Quiet Hours & VIP";
                }
            case "st_glass":
                switch (b) {
                    case "vi": return "K\u00ednh PrismGlass AGSL";
                    case "de": return "PrismGlass AGSL";
                    case "ja": return "PrismGlass \u30ac\u30e9\u30b9";
                    case "ko": return "PrismGlass \uae00\ub798\uc2a4";
                    case "zh-cn": return "PrismGlass \u6db2\u6001\u73bb\u7483";
                    case "zh-tw": return "PrismGlass \u6db2\u614b\u73bb\u7483";
                    case "ar": return "\u0632\u062c\u0627\u062c PrismGlass";
                    case "fr": return "Verre PrismGlass";
                    case "es": return "Cristal PrismGlass";
                    case "ru": return "\u0421\u0442\u0435\u043a\u043b\u043e PrismGlass";
                    case "tr": return "PrismGlass Cam";
                    default: return "PrismGlass AGSL";
                }
            case "st_recalled":
                switch (b) {
                    case "vi": return "Kho tin \u0111\u00e3 thu h\u1ed3i";
                    case "de": return "Zur\u00fcckgerufene Nachr.";
                    case "ja": return "\u53d6\u6d88\u6e08\u307f\u30e1\u30c3\u30bb\u30fc\u30b8";
                    case "ko": return "\ucde8\uc18c\ub41c \uba54\uc2dc\uc9c0 \ubcf4\uad00\ud568";
                    case "zh-cn": return "\u5df2\u64a4\u56de\u6d88\u606f\u4fdd\u9669\u7bb1";
                    case "zh-tw": return "\u5df2\u6536\u56de\u8a0a\u606f\u4fdd\u96aa\u7bb1";
                    case "ar": return "\u062e\u0632\u0646\u0629 \u0627\u0644\u0631\u0633\u0627\u0626\u0644 \u0627\u0644\u0645\u0633\u062a\u0631\u062f\u0629";
                    case "fr": return "Messages retir\u00e9s";
                    case "es": return "Mensajes retirados";
                    case "ru": return "\u0423\u0434\u0430\u043b\u0451\u043d\u043d\u044b\u0435 \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u044f";
                    case "tr": return "Geri Al\u0131nan Mesajlar";
                    default: return "Recalled Msg Vault";
                }
            case "sub_vietqr":
                switch (b) {
                    case "vi": return "45+ ng\u00e2n h\u00e0ng \u2022 CRC-16";
                    case "de": return "45+ Banken \u2022 CRC-16";
                    case "ja": return "45+\u9280\u884c \u2022 CRC-16";
                    case "ar": return "\u206645+\u2069 \u0628\u0646\u0643 \u2022 \u2066CRC-16\u2069";
                    default: return "45+ VN Banks \u2022 CRC-16";
                }
            case "sub_mosaic":
                switch (b) {
                    case "vi": return "Che m\u1edd \u2022 T\u00f4 \u0111en \u2022 EXIF";
                    case "de": return "Mosaik \u2022 Schwarz \u2022 EXIF";
                    case "ja": return "\u30e2\u30b6\u30a4\u30af \u2022 \u9ed2\u5857\u308a \u2022 EXIF";
                    case "ar": return "\u062a\u0645\u0648\u064a\u0647 \u2022 \u062a\u0639\u062a\u064a\u0645 \u2022 \u2066EXIF\u2069";
                    default: return "Blur \u2022 Blackout \u2022 EXIF";
                }
            case "sub_glass":
                switch (b) {
                    case "vi": return "M\u1edd k\u00ednh \u2022 T\u00e1n s\u1eafc 120Hz";
                    case "de": return "Unsch\u00e4rfe \u2022 Optik 120Hz";
                    case "ja": return "\u307c\u304b\u3057 \u2022 \u5149\u5b66 120Hz";
                    case "ar": return "\u0636\u0628\u0627\u0628\u064a\u0629 \u2022 \u062a\u0634\u062a\u062a \u2066120Hz\u2069";
                    default: return "Blur \u2022 Dispersion 120Hz";
                }
            default:
                return key;
        }
    }

    /** Produces a clear, context-aware "When OFF" description for any Zalo toggle across all languages. */
    public static String whenOffFor(String uiLang, String title, String whenOn) {
        String lang = uiLang == null ? "en" : uiLang.toLowerCase(Locale.ROOT);
        String t = title == null ? "" : title.toLowerCase(Locale.ROOT);
        boolean vi = lang.startsWith("vi");
        if (t.contains("ghost") || t.contains("\u1ea9n danh")) {
            return vi ? "Kh\u00f4i ph\u1ee5c tr\u1ea1ng th\u00e1i c\u00e1c c\u00f4ng t\u1eafc ri\u00eang t\u01b0 nh\u01b0 tr\u01b0\u1edbc khi b\u1eadt Ghost Mode."
                : "Restores your individual privacy switches to their state before Ghost Mode was turned on.";
        }
        if (t.contains("pause") || t.contains("t\u1ea1m d\u1eebng")) {
            return vi ? "M\u1ecdi t\u00ednh n\u0103ng Zalo Aurora b\u1ea1n \u0111\u00e3 b\u1eadt ho\u1ea1t \u0111\u1ed9ng b\u00ecnh th\u01b0\u1eddng."
                : "All enabled Zalo Aurora features run normally.";
        }
        if (t.contains("qu\u1ea3ng c\u00e1o") || t.contains("ad")) {
            return vi ? "Zalo hi\u1ec3n th\u1ecb c\u00e1c th\u1ebb qu\u1ea3ng c\u00e1o v\u00e0 n\u1ed9i dung t\u00e0i tr\u1ee3 m\u1eb7c \u0111\u1ecbnh."
                : "Zalo displays its default sponsored cards and ad rows.";
        }
        if (t.contains("l\u1eeba \u0111\u1ea3o") || t.contains("phishing")) {
            return vi ? "M\u1edf tr\u1ef1c ti\u1ebfp li\u00ean k\u1ebft m\u00e0 kh\u00f4ng c\u00f3 l\u1edbp c\u1ea3nh b\u00e1o t\u00ean mi\u1ec1n gi\u1ea3 m\u1ea1o/Punycode."
                : "Links open directly without client-side Punycode or bank lookalike warnings.";
        }
        if (t.contains("exif") || t.contains("gps")) {
            return vi ? "\u1ea2nh g\u1eedi \u0111i gi\u1eef nguy\u00ean si\u00eau d\u1eef li\u1ec7u EXIF/GPS g\u1ed1c theo m\u1eb7c \u0111\u1ecbnh c\u1ee7a Zalo."
                : "Outgoing photos keep their original EXIF/GPS metadata as handled by stock Zalo.";
        }
        if (t.contains("biometric") || t.contains("v\u00e2n tay") || t.contains("kh\u00f3a")) {
            return vi ? "M\u1edf th\u1eb3ng Zalo kh\u00f4ng y\u00eau c\u1ea7u x\u00e1c th\u1ef1c v\u00e2n tay/khu\u00f4n m\u1eb7t/PIN."
                : "Zalo opens directly without requesting biometric or PIN verification.";
        }
        if (t.contains("\u0111\u00e3 xem") || t.contains("read receipt")) {
            return vi ? "G\u1eedi l\u1ea1i tr\u1ea1ng th\u00e1i \"\u0110\u00e3 xem\" b\u00ecnh th\u01b0\u1eddng khi b\u1ea1n m\u1edf \u0111\u1ecdc tin nh\u1eafn."
                : "Sends standard 'Seen' read receipts normally when you open messages.";
        }
        if (t.contains("\u0111ang nh\u1eadp") || t.contains("typing")) {
            return vi ? "\u0110\u1ed1i ph\u01b0\u01a1ng th\u1ea5y tr\u1ea1ng th\u00e1i \"\u0110ang so\u1ea1n tin...\" nh\u01b0 m\u1eb7c \u0111\u1ecbnh."
                : "Contacts see the standard 'Typing...' indicator while you compose.";
        }
        if (t.contains("thu h\u1ed3i") || t.contains("recall")) {
            return vi ? "Zalo x\u00f3a/thu h\u1ed3i tin nh\u1eafn \u0111\u1ebfn b\u00ecnh th\u01b0\u1eddng theo m\u1eb7c \u0111\u1ecbnh, kh\u00f4ng l\u01b0u b\u1ea3n sao m\u1edbi."
                : "Zalo removes incoming recalled messages normally without retaining new snapshots.";
        }
        if (t.contains("glass") || t.contains("k\u00ednh")) {
            return vi ? "S\u1eed d\u1ee5ng thanh \u0111i\u1ec1u h\u01b0\u1edbng v\u00e0 n\u1ec1n giao di\u1ec7n ph\u1eb3ng m\u1eb7c \u0111\u1ecbnh c\u1ee7a Zalo."
                : "Uses Zalo's standard flat bars and native solid surfaces.";
        }
        return AuroraI18n.defaultWhenOffFallback(uiLang, "Zalo");
    }
}
