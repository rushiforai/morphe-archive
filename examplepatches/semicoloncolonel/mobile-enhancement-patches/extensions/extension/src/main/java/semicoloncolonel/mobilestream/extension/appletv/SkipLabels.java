package semicoloncolonel.mobilestream.extension.appletv;

import java.util.Locale;

/**
 * Tells what an Apple TV skip button skips, from its label.
 *
 * Apple's servers send the label in the viewer's language, with nothing else
 * that separates a recap from an intro, so the words have to be read. A label
 * that is only the word for "Skip" is a promo. A label with a word for skipping
 * and a word for a recap or an intro is that kind. Anything else, such as
 * "Skip Credits" or "Watch Recap", is left alone. French, Romanian, and
 * Turkish use one word for opening and closing credits, so a label that also
 * says it is the closing ones is not an intro.
 *
 * The promo and intro words come from Apple's own translations: the app's
 * ATVE.Player.SkipIntro, and TV.Button.Skip and SKIP_INTRO in the Apple TV app
 * for macOS. Apple ships no translation of "Skip Recap" to read. The German one
 * is from an issue in the TV patches repository; the other recap words are the app's
 * translations of "Recap" and common words for one.
 */
final class SkipLabels {
    static final int NONE = 0;
    static final int PROMO = 1;
    static final int RECAP = 2;
    static final int INTRO = 3;

    /** Whole labels that mean only "Skip". */
    private static final String[] SKIP = {
            "skip", "überspringen", "ignorer", "passer", "omitir", "saltar", "omet", "salta", "ignorar", "pular",
            "sla over", "overslaan", "hoppa över", "hopp over", "spring over", "ohita", "pomiń", "přeskočit",
            "preskočiť", "vynechať", "preskoči", "kihagyás", "átugrás", "omiteți", "atla", "geç", "пропустить",
            "пропустити", "παράλειψη", "דילוג", "تخط", "تخطي", "lewati", "langkau", "bỏ qua", "ข้าม",
            "स्किप करें", "スキップ", "건너뛰기", "跳过", "跳過", "略過",
    };

    /** Parts of a label that mean skipping. */
    private static final String[] SKIPPING = {
            "skip", "überspring", "ignorer", "passer", "omitir", "ometre", "saltar", "salta", "ignorar", "pular",
            "sla ", "overslaan", "hoppa över", "hopp over", "spring ", "ohita", "pomiń", "přeskočit", "preskočiť",
            "vynechať", "preskoči", "kihagyás", "átugrás", "omiteți", "atla", "geç", "пропустить", "пропустити",
            "παράλειψη", "דילוג", "تخط", "lewati", "langkau", "bỏ qua", "ข้าม", "स्किप", "スキップ", "건너뛰기",
            "跳过", "跳過", "略過", "এড়িয়ে", "સ્કિપ", "ಸ್ಕಿಪ್", "ഒഴിവാക്കൂ", "ବାଦ୍", "ਛੱਡੋ", "தவிர்",
            "దాటవేయండి", "اسکپ",
    };

    private static final String[] RECAPS = {
            "recap", "rückblick", "zusammenfassung", "rückschau", "récap", "résumé", "resumen", "resumo", "resum",
            "riepilogo", "riassunto", "samenvatting", "terugblik", "sammanfattning", "återblick", "oppsummering",
            "tilbakeblikk", "opsummering", "tilbageblik", "resumé", "kertau", "podsumowani", "skrót", "streszczeni",
            "rekapitula", "shrnutí", "zhrnuti", "zostrih", "sažet", "povzet", "összefoglal", "özet", "краткое содержание",
            "сводк", "основные моменты", "пересказ", "підсум", "σύνοψη", "ανακεφαλαίωση", "סיכום", "תקציר", "ملخص",
            "rangkuman", "rekap", "ringkasan", "tóm tắt", "สรุป", "रीकैप", "रीकेप", "रिकॅप", "रीकॅप", "まとめ",
            "ダイジェスト", "あらすじ", "요약", "줄거리", "回顾", "回顧", "前情", "精彩回放", "রিক্যাপ", "રીકૅપ", "રીકેપ",
            "ರೀಕ್ಯಾಪ್", "ರಿಕ್ಯಾಪ್", "റീക്യാപ്", "ରୀକାପ୍", "ਰੀਕੈਪ", "சுருக்கம்", "ரீகேப்", "రీక్యాప్", "خلاصہ", "ری کیپ",
    };

    private static final String[] INTROS = {
            "intro", "intró", "vorspann", "générique", "alkutunnus", "εισαγωγ", "заставк", "вступ", "úvod", "uvod",
            "bevezető", "czołówk", "generic", "jeneri", "açılış", "פתיח", "المقدمة", "pengenalan", "giới thiệu",
            "แนะนำ", "บทนำ", "परिचय", "इंट्रो", "イントロ", "오프닝", "도입부", "片头", "片頭", "介绍", "介紹", "简介",
            "ইন্ট্রো", "પરિચય", "ಪರಿಚಯ", "ഇൻട്രോ", "ଇଣ୍ଟ୍ରୋ", "ਜਾਣ-ਪਛਾਣ", "அறிமுக", "పరిచయ", "تعارف",
    };

    /** Parts of a label that mean closing credits, which are not an intro. */
    private static final String[] CLOSING = {
            "de fin", "fin du", "finaux", "clôture", "credit", "crédit", "outro", "final", "sfârșit", "sfârşit",
            "încheiere", "închidere", "kapanış", "bitiş", "son jeneri",
    };

    private SkipLabels() {
    }

    static int kind(String label) {
        if (label == null) return NONE;
        String text = label.replace('\u00a0', ' ').replace("\u00ad", "").trim().toLowerCase(Locale.ROOT);
        if (text.isEmpty()) return NONE;
        for (String skip : SKIP) {
            if (text.equals(skip)) return PROMO;
        }
        if (!containsAny(text, SKIPPING)) return NONE;
        if (containsAny(text, RECAPS)) return RECAP;
        if (containsAny(text, CLOSING)) return NONE;
        return containsAny(text, INTROS) ? INTRO : NONE;
    }

    private static boolean containsAny(String text, String[] parts) {
        for (String part : parts) {
            if (text.contains(part)) return true;
        }
        return false;
    }
}
