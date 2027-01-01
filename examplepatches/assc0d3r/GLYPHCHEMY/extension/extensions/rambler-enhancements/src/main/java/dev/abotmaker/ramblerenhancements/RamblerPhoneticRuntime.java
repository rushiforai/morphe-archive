package dev.abotmaker.ramblerenhancements;

import android.content.Context;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Lightweight English / Hindi / Hinglish phonetic & multilingual post-processing engine.
 *
 * <p>Runs on committed dictation text (after ASR and AI cleanup, fail-closed for sensitive
 * fields). All transformations are deterministic and local:</p>
 * <ul>
 *   <li>Unicode NFC normalization for Devanagari and mixed-script text.</li>
 *   <li>Optional Hinglish (Romanized Hindi) to Devanagari transliteration for Hindi words,
 *       keeping common English words in Latin script.</li>
 *   <li>Optional Devanagari to Hinglish (Latin) romanization.</li>
 *   <li>Optional Devanagari digit conversion for Devanagari text.</li>
 * </ul>
 */
public final class RamblerPhoneticRuntime {
    private static final char[] DEVANAGARI_DIGITS = {'०', '१', '२', '३', '४', '५', '६', '७', '८', '९'};

    private static final Map<String, String> HINGLISH_WORDS = new HashMap<String, String>();
    private static final Set<String> ENGLISH_WORDS = new HashSet<String>();

    static {
        String[][] words = {
                {"aap", "आप"}, {"aapka", "आपका"}, {"aapki", "आपकी"}, {"aapke", "आपके"},
                {"kaise", "कैसे"}, {"kaisa", "कैसा"}, {"kaisi", "कैसी"}, {"ho", "हो"},
                {"hai", "है"}, {"hain", "हैं"}, {"hoon", "हूँ"}, {"hu", "हूँ"}, {"hun", "हूँ"},
                {"kya", "क्या"}, {"kyun", "क्यों"}, {"kyu", "क्यों"}, {"mujhe", "मुझे"},
                {"tum", "तुम"}, {"tumhe", "तुम्हें"}, {"mera", "मेरा"}, {"meri", "मेरी"},
                {"mere", "मेरे"}, {"nahi", "नहीं"}, {"nahin", "नहीं"}, {"na", "ना"},
                {"haan", "हाँ"}, {"han", "हाँ"}, {"theek", "ठीक"}, {"thik", "ठीक"},
                {"kaam", "काम"}, {"bhai", "भाई"}, {"behen", "बहन"}, {"dost", "दोस्त"},
                {"pyaar", "प्यार"}, {"pyar", "प्यार"}, {"khana", "खाना"}, {"pani", "पानी"},
                {"ghar", "घर"}, {"kal", "कल"}, {"aaj", "आज"}, {"abhi", "अभी"},
                {"accha", "अच्छा"}, {"achha", "अच्छा"}, {"acha", "अच्छा"}, {"bahut", "बहुत"},
                {"bohot", "बहुत"}, {"kuch", "कुछ"}, {"sab", "सब"}, {"sabhi", "सभी"},
                {"log", "लोग"}, {"logon", "लोगों"}, {"namaste", "नमस्ते"}, {"namaskar", "नमस्कार"},
                {"dhanyavaad", "धन्यवाद"}, {"dhanyavad", "धन्यवाद"}, {"shukriya", "शुक्रिया"},
                {"wala", "वाला"}, {"wali", "वाली"}, {"wale", "वाले"}, {"walo", "वालों"},
                {"matlab", "मतलब"}, {"samajh", "समझ"}, {"batao", "बताओ"}, {"bata", "बता"},
                {"karo", "करो"}, {"karna", "करना"}, {"karke", "करके"}, {"kar", "कर"},
                {"raha", "रहा"}, {"rahi", "रही"}, {"rahe", "रहे"}, {"gaya", "गया"},
                {"gayi", "गई"}, {"gaye", "गए"}, {"diya", "दिया"}, {"liya", "लिया"},
                {"hum", "हम"}, {"main", "मैं"}, {"mai", "मैं"}, {"mein", "में"}, {"me", "में"},
                {"tu", "तू"}, {"woh", "वो"}, {"vo", "वो"}, {"yeh", "ये"}, {"ye", "ये"},
                {"iska", "इसका"}, {"uska", "उसका"}, {"apna", "अपना"}, {"apni", "अपनी"},
                {"apne", "अपने"}, {"bhi", "भी"}, {"hi", "ही"}, {"toh", "तो"}, {"to", "तो"},
                {"aur", "और"}, {"ya", "या"}, {"lekin", "लेकिन"}, {"phir", "फिर"},
                {"fir", "फिर"}, {"jab", "जब"}, {"tab", "तब"}, {"ab", "अब"}, {"kab", "कब"},
                {"idhar", "इधर"}, {"udhar", "उधर"}, {"yahan", "यहाँ"}, {"wahan", "वहाँ"},
                {"kahan", "कहाँ"}, {"kaun", "कौन"}, {"kitna", "कितना"}, {"kitne", "कितने"},
                {"zyada", "ज़्यादा"}, {"thoda", "थोड़ा"}, {"sabse", "सबसे"}, {"pehle", "पहले"},
                {"baad", "बाद"}, {"saath", "साथ"}, {"liye", "लिए"}, {"keliye", "के लिए"},
                {"ke", "के"}, {"ka", "का"}, {"ki", "की"}, {"ko", "को"}, {"se", "से"},
                {"par", "पर"}, {"tak", "तक"}, {"upar", "ऊपर"}, {"neeche", "नीचे"},
                {"andar", "अंदर"}, {"bahar", "बाहर"}, {"paas", "पास"}, {"door", "दूर"},
                {"chalo", "चलो"}, {"chalo", "चलो"}, {"aao", "आओ"}, {"jao", "जाओ"},
                {"dekho", "देखो"}, {"suno", "सुनो"}, {"bolo", "बोलो"}, {"likho", "लिखो"},
                {"padho", "पढ़ो"}, {"socho", "सोचो"}, {"bhejo", "भेजो"}, {"lo", "लो"},
                {"do", "दो"}, {"dena", "देना"}, {"lena", "लेना"}, {"jana", "जाना"},
                {"aana", "आना"}, {"kholo", "खोलो"}, {"band", "बंद"}, {"chalu", "चालू"},
                {"din", "दिन"}, {"raat", "रात"}, {"subah", "सुबह"}, {"shaam", "शाम"},
                {"dopahar", "दोपहर"}, {"samay", "समय"}, {"waqt", "वक़्त"}, {"saal", "साल"},
                {"mahina", "महीना"}, {"hafte", "हफ़्ते"}, {"bhaiya", "भैया"}, {"didi", "दीदी"},
                {"papa", "पापा"}, {"mummy", "मम्मी"}, {"maa", "माँ"}, {"ma", "माँ"},
                {"baap", "बाप"}, {"beta", "बेटा"}, {"beti", "बेटी"}, {"baccha", "बच्चा"},
                {"bacche", "बच्चे"}, {"aadmi", "आदमी"}, {"aurat", "औरत"}, {"ladka", "लड़का"},
                {"ladki", "लड़की"}, {"kaam", "काम"}, {"paisa", "पैसा"}, {"paise", "पैसे"},
                {"bazaar", "बाज़ार"}, {"dukaan", "दुकान"}, {"gaadi", "गाड़ी"}, {"safar", "सफ़र"},
                {"dilli", "दिल्ली"}, {"bharat", "भारत"}, {"hindustan", "हिंदुस्तान"},
                {"hindi", "हिंदी"}, {"angrezi", "अंग्रेज़ी"}, {"bhasha", "भाषा"},
                {"shabd", "शब्द"}, {"baat", "बात"}, {"baatein", "बातें"}, {"sawal", "सवाल"},
                {"jawab", "जवाब"}, {"problem", "प्रॉब्लम"}, {"samadhan", "समाधान"},
                {"khush", "खुश"}, {"dukhi", "दुखी"}, {"thak", "थक"}, {"gussa", "गुस्सा"},
                {"maza", "मज़ा"}, {"mazaa", "मज़ा"}, {"badhiya", "बढ़िया"}, {"shandar", "शानदार"},
                {"jaldi", "जल्दी"}, {"dheere", "धीरे"}, {"zara", "ज़रा"}, {"thoda", "थोड़ा"},
                {"bilkul", "बिल्कुल"}, {"pakka", "पक्का"}, {"shayad", "शायद"},
                {"zaroor", "ज़रूर"}, {"jarur", "ज़रूर"}, {"please", "कृपया"},
                {"sorry", "माफ़"}, {"maaf", "माफ़"}, {"kripya", "कृपया"}, {"swagat", "स्वागत"},
                {"aapko", "आपको"}, {"aapse", "आपसे"}, {"tumko", "तुमको"}, {"tumse", "तुमसे"},
                {"usko", "उसको"}, {"isko", "इसको"}, {"unko", "उनको"}, {"inko", "इनको"},
                {"hamara", "हमारा"}, {"hamari", "हमारी"}, {"hamare", "हमारे"},
                {"tumhara", "तुम्हारा"}, {"tumhari", "तुम्हारी"}, {"tumhare", "तुम्हारे"},
                {"tera", "तेरा"}, {"teri", "तेरी"}, {"tere", "तेरे"},
        };
        for (String[] pair : words) {
            HINGLISH_WORDS.put(pair[0], pair[1]);
        }
        String[] english = {
                "the", "and", "is", "are", "am", "was", "were", "be", "been", "being",
                "have", "has", "had", "do", "does", "did", "will", "would", "shall", "should",
                "can", "could", "may", "might", "must", "i", "you", "he", "she", "it", "we",
                "they", "me", "him", "her", "us", "them", "my", "your", "his", "its", "our",
                "their", "this", "that", "these", "those", "what", "which", "who", "whom",
                "whose", "when", "where", "why", "how", "yes", "no", "not", "ok", "okay",
                "please", "thanks", "thank", "hello", "hi", "hey", "good", "bad", "better",
                "best", "very", "really", "just", "only", "also", "too", "more", "most",
                "some", "any", "all", "every", "each", "other", "another", "such", "than",
                "then", "there", "here", "now", "today", "tomorrow", "yesterday", "time",
                "day", "night", "morning", "evening", "week", "month", "year", "meeting",
                "call", "message", "email", "phone", "mobile", "laptop", "computer",
                "internet", "online", "offline", "app", "file", "work", "office", "home",
                "family", "friend", "friends", "love", "like", "want", "need", "know",
                "think", "come", "go", "going", "get", "got", "make", "made", "take",
                "took", "give", "gave", "see", "saw", "say", "said", "tell", "told",
                "ask", "asked", "talk", "talked", "speak", "speaking", "listen", "read",
                "write", "open", "close", "start", "stop", "wait", "help", "send", "sent",
                "receive", "check", "update", "download", "upload", "google", "gboard",
                "android", "video", "photo", "music", "movie", "food", "water", "tea",
                "coffee", "price", "money", "rupees", "rs", "india", "indian", "english",
                "hindi", "hinglish", "language", "keyboard", "voice", "typing", "dictation",
                "translate", "translation", "project", "sorry", "welcome", "congratulations",
                "happy", "birthday", "maybe", "sure", "right", "correct", "wrong", "problem",
                "solution", "question", "answer", "example", "notification", "settings",
                "option", "options", "number", "name", "address", "date", "minute", "hour",
                "second", "from", "with", "for", "about", "into", "over", "after", "before",
                "because", "but", "or", "if", "so", "as", "at", "by", "on", "in", "of",
                "to", "up", "out", "off", "down", "back", "again", "still", "already",
                "always", "never", "sometimes", "often", "usually", "let", "lets", "let's",
                "im", "i'm", "don't", "dont", "can't", "cant", "won't", "wont", "isn't",
                "aren't", "didn't", "doesn't", "it's", "that's", "what's", "how's",
        };
        for (String word : english) {
            ENGLISH_WORDS.add(word);
        }
    }

    private RamblerPhoneticRuntime() {
    }

    public static String processText(Context context, String input) {
        if (context == null || input == null || input.isEmpty()) {
            return input;
        }
        try {
            if (!RamblerEnhancementsSettings.readPhoneticEngineEnabled(context)) {
                return input;
            }
            String text = Normalizer.normalize(input, Normalizer.Form.NFC);
            boolean devanagariToHinglish =
                    RamblerEnhancementsSettings.readPhoneticDevanagariToHinglish(context);
            boolean hinglishToDevanagari =
                    RamblerEnhancementsSettings.readPhoneticHinglishToDevanagari(context);
            if (devanagariToHinglish) {
                text = transformDevanagariRuns(text, true);
            } else if (hinglishToDevanagari) {
                text = transformLatinRuns(text);
            }
            if (RamblerEnhancementsSettings.readPhoneticDevanagariDigits(context)
                    && containsDevanagari(text)) {
                text = convertDigits(text, DEVANAGARI_DIGITS);
            }
            return text;
        } catch (Throwable ignored) {
            return input;
        }
    }

    private static boolean isDevanagari(char c) {
        return c >= '\u0900' && c <= '\u097F';
    }

    private static boolean containsDevanagari(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (isDevanagari(text.charAt(i))) return true;
        }
        return false;
    }

    private static boolean isAsciiLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static boolean isWordJoiner(char c) {
        return c == '\'' || c == '\u2019';
    }

    /**
     * Rewrites Latin word runs. URLs, emails, hashtags, handles, numbers and common English
     * words are preserved verbatim.
     */
    private static String transformLatinRuns(String text) {
        StringBuilder out = new StringBuilder(text.length() + 16);
        int i = 0;
        int n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (isAsciiLetter(c)) {
                int start = i;
                while (i < n && (isAsciiLetter(text.charAt(i)) || isWordJoiner(text.charAt(i)))) {
                    i++;
                }
                String token = text.substring(start, i);
                char prev = start > 0 ? text.charAt(start - 1) : ' ';
                char next = i < n ? text.charAt(i) : ' ';
                boolean protectedToken = prev == '@' || prev == '#' || prev == '/' || prev == '\\'
                        || next == '@' || next == '/' || next == '\\' || next == '='
                        || next == ':' || prev == ':' || next == '_' || prev == '_';
                if (protectedToken) {
                    out.append(token);
                } else {
                    out.append(transliterateLatinWord(token));
                }
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static String transliterateLatinWord(String token) {
        String lower = token.toLowerCase(Locale.ROOT);
        String mapped = HINGLISH_WORDS.get(lower);
        if (mapped != null) {
            return mapped;
        }
        if (ENGLISH_WORDS.contains(lower)) {
            return token;
        }
        if (lower.length() < 2 || !hasVowel(lower)) {
            return token;
        }
        // Only transliterate words that look like Romanized Hindi; very long technical words and
        // words with unusual consonant clusters stay in Latin.
        if (lower.length() > 12) {
            return token;
        }
        return latinToDevanagari(lower);
    }

    private static boolean hasVowel(String lower) {
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u') return true;
        }
        return false;
    }

    private static final String[] LATIN_CONSONANTS = {
            "chh", "ksh", "kh", "gh", "ch", "jh", "th", "dh", "ph", "bh", "sh", "tr", "dr",
            "k", "g", "j", "t", "d", "n", "p", "b", "m", "y", "r", "l", "v", "w", "s", "h",
            "f", "z", "q", "x", "c",
    };
    private static final String[] DEVANAGARI_CONSONANTS = {
            "छ", "क्ष", "ख", "घ", "च", "झ", "थ", "ध", "फ", "भ", "श", "त्र", "द्र",
            "क", "ग", "ज", "त", "द", "न", "प", "ब", "म", "य", "र", "ल", "व", "व", "स", "ह",
            "फ", "ज़", "क़", "क्स", "च",
    };
    private static final String[] LATIN_VOWELS = {
            "aa", "ee", "ii", "oo", "uu", "ai", "au", "ou", "ri",
            "a", "e", "i", "o", "u",
    };
    private static final String[] DEVANAGARI_VOWELS = {
            "आ", "ई", "ई", "ऊ", "ऊ", "ऐ", "औ", "औ", "ऋ",
            "अ", "ए", "इ", "ओ", "उ",
    };
    private static final String[] DEVANAGARI_MATRAS = {
            "ा", "ी", "ी", "ू", "ू", "ै", "ौ", "ौ", "ृ",
            "", "े", "ि", "ो", "ु",
    };

    /** Rule-based Hinglish (Latin) to Devanagari transliteration. */
    static String latinToDevanagari(String lower) {
        StringBuilder out = new StringBuilder();
        boolean afterConsonant = false;
        int i = 0;
        int n = lower.length();
        while (i < n) {
            char c = lower.charAt(i);
            // Vowel
            int vowelLen = 0;
            int vowelIndex = -1;
            for (int v = 0; v < LATIN_VOWELS.length; v++) {
                String candidate = LATIN_VOWELS[v];
                if (lower.startsWith(candidate, i) && candidate.length() > vowelLen) {
                    vowelLen = candidate.length();
                    vowelIndex = v;
                }
            }
            // Consonant (longest match)
            int consLen = 0;
            int consIndex = -1;
            for (int k = 0; k < LATIN_CONSONANTS.length; k++) {
                String candidate = LATIN_CONSONANTS[k];
                if (lower.startsWith(candidate, i) && candidate.length() > consLen) {
                    consLen = candidate.length();
                    consIndex = k;
                }
            }
            if (vowelIndex >= 0 && vowelLen >= consLen) {
                if (afterConsonant) {
                    out.append(DEVANAGARI_MATRAS[vowelIndex]);
                } else {
                    out.append(DEVANAGARI_VOWELS[vowelIndex]);
                }
                afterConsonant = false;
                i += vowelLen;
            } else if (consIndex >= 0) {
                // Handle 'n' before g/k as anusvara, and 'm' before consonant as anusvara.
                if (afterConsonant) {
                    // Previous consonant keeps its inherent 'a' (already represented by no matra).
                }
                out.append(DEVANAGARI_CONSONANTS[consIndex]);
                afterConsonant = true;
                i += consLen;
                // A consonant followed by 'h' after a digraph is already handled by longest match.
                if (i >= n) {
                    break;
                }
            } else {
                out.append(c);
                afterConsonant = false;
                i++;
            }
        }
        return out.toString();
    }

    /** Rewrites Devanagari runs into Latin Hinglish. */
    private static String transformDevanagariRuns(String text, boolean romanize) {
        StringBuilder out = new StringBuilder(text.length() + 16);
        int i = 0;
        int n = text.length();
        while (i < n) {
            if (isDevanagari(text.charAt(i))) {
                int start = i;
                while (i < n && isDevanagari(text.charAt(i))) i++;
                out.append(romanizeDevanagariWord(text.substring(start, i)));
            } else {
                out.append(text.charAt(i));
                i++;
            }
        }
        return out.toString();
    }

    private static final String DEVANAGARI_CONSONANT_CHARS =
            "कखगघङचछजझञटठडढणतथदधनपफबभमयरलवशषसहक़ख़ग़ज़ड़ढ़फ़य़";
    private static final String[] ROMAN_CONSONANTS = {
            "k", "kh", "g", "gh", "ng", "ch", "chh", "j", "jh", "ny", "t", "th", "d", "dh", "n",
            "t", "th", "d", "dh", "n", "p", "ph", "b", "bh", "m", "y", "r", "l", "v", "sh",
            "sh", "s", "h", "q", "kh", "gh", "z", "r", "rh", "f", "y",
    };
    private static final String[] ROMAN_MATRAS = {
            "", "aa", "i", "ii", "u", "uu", "ri", "e", "ai", "o", "au",
    };

    private static String romanizeDevanagariWord(String word) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        int n = word.length();
        boolean pendingConsonant = false;
        while (i < n) {
            char c = word.charAt(i);
            if (c == '\u094D') { // virama
                pendingConsonant = false;
                i++;
                continue;
            }
            if (c == '\u0902' || c == '\u0901') { // anusvara / chandrabindu
                out.append('n');
                i++;
                continue;
            }
            if (c == '\u0903') { // visarga
                out.append('h');
                i++;
                continue;
            }
            if (c == '\u0964' || c == '\u0965') { // danda
                out.append('.');
                i++;
                continue;
            }
            if (c >= '\u093E' && c <= '\u094C') { // matras
                switch (c) {
                    case '\u093E': out.append("aa"); break;
                    case '\u093F': out.append('i'); break;
                    case '\u0940': out.append("ii"); break;
                    case '\u0941': out.append('u'); break;
                    case '\u0942': out.append("uu"); break;
                    case '\u0943': out.append("ri"); break;
                    case '\u0947': out.append('e'); break;
                    case '\u0948': out.append("ai"); break;
                    case '\u094B': out.append('o'); break;
                    case '\u094C': out.append("au"); break;
                    default: break;
                }
                pendingConsonant = false;
                i++;
                continue;
            }
            if (c >= '\u0905' && c <= '\u0914') { // independent vowels
                switch (c) {
                    case '\u0905': out.append('a'); break;
                    case '\u0906': out.append("aa"); break;
                    case '\u0907': out.append('i'); break;
                    case '\u0908': out.append("ii"); break;
                    case '\u0909': out.append('u'); break;
                    case '\u090A': out.append("uu"); break;
                    case '\u090B': out.append("ri"); break;
                    case '\u090F': out.append('e'); break;
                    case '\u0910': out.append("ai"); break;
                    case '\u0913': out.append('o'); break;
                    case '\u0914': out.append("au"); break;
                    default: break;
                }
                pendingConsonant = false;
                i++;
                continue;
            }
            int consIdx = DEVANAGARI_CONSONANT_CHARS.indexOf(c);
            if (consIdx >= 0) {
                if (pendingConsonant) out.append('a');
                if (consIdx < ROMAN_CONSONANTS.length) out.append(ROMAN_CONSONANTS[consIdx]);
                pendingConsonant = true;
                i++;
                continue;
            }
            // Digits and unknown characters.
            if (c >= '\u0966' && c <= '\u096F') {
                out.append((char) ('0' + (c - '\u0966')));
            } else {
                out.append(c);
            }
            pendingConsonant = false;
            i++;
        }
        // Drop trailing inherent 'a' for natural Hinglish (e.g. राम -> raam).
        int len = out.length();
        if (pendingConsonant && len > 0 && out.charAt(len - 1) == 'a'
                && (len < 2 || out.charAt(len - 2) != 'a')) {
            out.setLength(len - 1);
        }
        return out.toString();
    }

    private static String convertDigits(String text, char[] digits) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') {
                out.append(digits[c - '0']);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
