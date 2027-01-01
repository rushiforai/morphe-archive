/*
 * Deterministic Bengali Unicode -> natural Bangladeshi Banglish (phonetic Latin) transliterator.
 * Used when Bangla speech is detected on the English keyboard in Offline Auto mode.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import java.text.Normalizer;
import java.util.Map;

/** Converts Bengali Unicode words into readable phonetic Latin (Banglish), preserving Latin tokens and punctuation. */
public final class GboardRamblerBanglaToLatin {
    private static final char HASANTA = '\u09CD';
    private static final char NUKTA = '\u09BC';
    private static final char ZWJ = '\u200D';
    private static final char ZWNJ = '\u200C';
    private static final char DARI = '\u0964';

    /** High-frequency Banglish spellings where natural Latin differs from raw rule-based schwa output. */
    private static final Map<String, String> COMMON_WORDS = Map.ofEntries(
            Map.entry("আমি", "ami"), Map.entry("আমার", "amar"), Map.entry("আমরা", "amra"),
            Map.entry("আমাদের", "amader"), Map.entry("আমাকে", "amake"),
            Map.entry("তুমি", "tumi"), Map.entry("তোমার", "tomar"), Map.entry("তোমরা", "tomra"),
            Map.entry("তোমাকে", "tomake"), Map.entry("তোমাদের", "tomader"),
            Map.entry("আপনি", "apni"), Map.entry("আপনার", "apnar"), Map.entry("আপনারা", "apnara"),
            Map.entry("আপনাকে", "apnake"), Map.entry("আপনাদের", "apnader"),
            Map.entry("সে", "se"), Map.entry("তার", "tar"), Map.entry("তারা", "tara"),
            Map.entry("তাকে", "take"), Map.entry("তাদের", "tader"),
            Map.entry("এটা", "eta"), Map.entry("ওটা", "ota"), Map.entry("সেটা", "seta"),
            Map.entry("এই", "ei"), Map.entry("ওই", "oi"), Map.entry("সেই", "sei"),
            Map.entry("কি", "ki"), Map.entry("কী", "ki"), Map.entry("কে", "ke"),
            Map.entry("কেন", "keno"), Map.entry("কিভাবে", "kivabe"), Map.entry("কীভাবে", "kivabe"),
            Map.entry("কখন", "kokhon"), Map.entry("কোথায়", "kothay"), Map.entry("কেমন", "kemon"),
            Map.entry("কত", "koto"), Map.entry("কোন", "kon"), Map.entry("কোনো", "kono"),
            Map.entry("যখন", "jokhon"), Map.entry("তখন", "tokhon"), Map.entry("এখন", "ekhon"),
            Map.entry("যদি", "jodi"), Map.entry("তাহলে", "tahole"), Map.entry("কিন্তু", "kintu"),
            Map.entry("এবং", "ebong"), Map.entry("আর", "ar"), Map.entry("বা", "ba"),
            Map.entry("না", "na"), Map.entry("হ্যাঁ", "hya"), Map.entry("তো", "to"),
            Map.entry("ও", "o"), Map.entry("যে", "je"), Map.entry("যেন", "jeno"),
            Map.entry("ভালো", "bhalo"), Map.entry("ভাল", "bhalo"), Map.entry("খারাপ", "kharap"),
            Map.entry("কথা", "kotha"), Map.entry("বলি", "boli"), Map.entry("বলে", "bole"),
            Map.entry("বলছি", "bolchi"), Map.entry("বলছে", "bolche"), Map.entry("বলছেন", "bolchen"),
            Map.entry("বলতে", "bolte"), Map.entry("বলতেছি", "boltesi"), Map.entry("বলা", "bola"),
            Map.entry("করি", "kori"), Map.entry("করে", "kore"), Map.entry("করছি", "korchi"),
            Map.entry("করছে", "korche"), Map.entry("করব", "korbo"), Map.entry("করবো", "korbo"),
            Map.entry("করতে", "korte"), Map.entry("করা", "kora"), Map.entry("কাজ", "kaj"),
            Map.entry("আছে", "ache"), Map.entry("আছি", "achi"), Map.entry("আছো", "acho"),
            Map.entry("আছেন", "achen"), Map.entry("ছিল", "chilo"), Map.entry("ছিলাম", "chilam"),
            Map.entry("হবে", "hobe"), Map.entry("হয়", "hoy"), Map.entry("হয়ে", "hoye"),
            Map.entry("হয়েছে", "hoyeche"), Map.entry("হচ্ছে", "hocche"), Map.entry("হলো", "holo"),
            Map.entry("থেকে", "theke"), Map.entry("নিয়ে", "niye"), Map.entry("দিয়ে", "diye"),
            Map.entry("সাথে", "sathe"), Map.entry("জন্য", "jonno"), Map.entry("কারণ", "karon"),
            Map.entry("অনেক", "onek"), Map.entry("সব", "shob"), Map.entry("সবাই", "shobai"),
            Map.entry("সবকিছু", "shobkichu"), Map.entry("সবসময়", "shobshomoy"),
            Map.entry("বাংলা", "bangla"), Map.entry("বাংলায়", "banglay"),
            Map.entry("বাংলাতে", "banglate"), Map.entry("বাংলাদেশ", "bangladesh"),
            Map.entry("ইংলিশ", "english"), Map.entry("ইংরেজি", "ingreji"),
            Map.entry("আজ", "aj"), Map.entry("আজকে", "ajke"), Map.entry("কাল", "kal"),
            Map.entry("কালকে", "kalke"), Map.entry("দিন", "din"), Map.entry("রাত", "rat"),
            Map.entry("সময়", "shomoy"), Map.entry("সুন্দর", "shundor"), Map.entry("ধন্যবাদ", "dhonnobad"),
            Map.entry("ঠিক", "thik"), Map.entry("আচ্ছা", "accha"), Map.entry("বুঝতে", "bujhte"),
            Map.entry("বুঝি", "bujhi"), Map.entry("বুঝেছি", "bujhechi"), Map.entry("জানি", "jani"),
            Map.entry("আসা", "asha"), Map.entry("আসার", "ashar"), Map.entry("আসে", "ashe"),
            Map.entry("আসবে", "ashbe"), Map.entry("আসছি", "ashchi"), Map.entry("আসছে", "ashche"),
            Map.entry("যাই", "jai"), Map.entry("যায়", "jay"), Map.entry("যাব", "jabo"),
            Map.entry("যাবো", "jabo"), Map.entry("যাচ্ছি", "jacchi"), Map.entry("গিয়ে", "giye"),
            Map.entry("দেখা", "dekha"), Map.entry("দেখি", "dekhi"), Map.entry("দেখছি", "dekhchi"),
            Map.entry("দেখতে", "dekhte"), Map.entry("পারি", "pari"), Map.entry("পারে", "pare"),
            Map.entry("পারব", "parbo"), Map.entry("পারবো", "parbo"), Map.entry("পারছি", "parchi"),
            Map.entry("চাই", "chai"), Map.entry("লাগে", "lage"), Map.entry("লাগছে", "lagche"),
            Map.entry("মনে", "mone"), Map.entry("নতুন", "notun"), Map.entry("পুরো", "puro"),
            Map.entry("পুরোটাই", "purotai"), Map.entry("লেখা", "lekha"), Map.entry("লিখি", "likhi"),
            Map.entry("লিখছি", "likhchi"), Map.entry("শুনি", "shuni"), Map.entry("শুনছি", "shunchi"),
            Map.entry("পাই", "pai"), Map.entry("পায়", "pay"), Map.entry("দাও", "dao"),
            Map.entry("দিও", "dio"), Map.entry("নাও", "nao"), Map.entry("একটু", "ektu"),
            Map.entry("একটা", "ekta"), Map.entry("একটি", "ekti"), Map.entry("মানুষ", "manush"),
            Map.entry("বাড়ি", "bari"), Map.entry("বাসা", "basha"), Map.entry("বাসায়", "bashay"),
            Map.entry("ঢাকা", "dhaka"), Map.entry("নাম", "nam"), Map.entry("খাবার", "khabar"),
            Map.entry("পানি", "pani"), Map.entry("ভাত", "bhat"), Map.entry("টাকা", "taka"),
            Map.entry("ভাই", "bhai"), Map.entry("বন্ধু", "bondhu"), Map.entry("সকাল", "shokal"),
            Map.entry("সকালে", "shokale"), Map.entry("বিকেলে", "bikele"), Map.entry("রাতে", "rate"));

    private GboardRamblerBanglaToLatin() {}

    /** Transliterates Bengali Unicode spans inside {@code input} to phonetic Latin while leaving Latin/punctuation untouched. */
    public static String transliterate(String input) {
        if (input == null || input.isEmpty()) return "";
        String norm = Normalizer.normalize(input, Normalizer.Form.NFC);
        boolean hasBn = false;
        for (int i = 0; i < norm.length(); i++) {
            char c = norm.charAt(i);
            if (isBengaliChar(c) || c == DARI) { hasBn = true; break; }
        }
        if (!hasBn) return norm;
        StringBuilder out = new StringBuilder(norm.length() + 16);
        int len = norm.length();
        int i = 0;
        while (i < len) {
            char c = norm.charAt(i);
            if (c == DARI) {
                out.append('.');
                i++;
                continue;
            }
            if (c >= '\u09E6' && c <= '\u09EF') {
                out.append((char) ('0' + (c - '\u09E6')));
                i++;
                continue;
            }
            if (isBengaliWordChar(c)) {
                int start = i;
                while (i < len && isBengaliWordChar(norm.charAt(i))) i++;
                String word = norm.substring(start, i);
                out.append(transliterateWord(word));
                continue;
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    static String transliterateWord(String rawWord) {
        if (rawWord == null || rawWord.isEmpty()) return "";
        String word = Normalizer.normalize(rawWord, Normalizer.Form.NFC);
        String hit = COMMON_WORDS.get(word);
        if (hit != null) return hit;

        int n = word.length();
        StringBuilder sb = new StringBuilder(n * 2);
        int i = 0;
        while (i < n) {
            char c = word.charAt(i);
            if (c == ZWJ || c == ZWNJ || c == '\u0981') { i++; continue; }

            // Handle precomposed or decomposed nukta consonants (ড়, ঢ়, য়).
            if (i + 1 < n && word.charAt(i + 1) == NUKTA) {
                String nuk = mapNukta(c);
                if (nuk != null) {
                    boolean endYo = "y".equals(nuk) && i + 2 == n && i > 0 && isFrontVowelKar(word.charAt(i - 1));
                    sb.append(endYo ? "yo" : nuk);
                    i += 2;
                    i = appendPostConsonantVowel(word, i, n, sb, true);
                    continue;
                }
            }
            if (c == '\u09DC' || c == '\u09DD') {
                sb.append('r');
                i++;
                i = appendPostConsonantVowel(word, i, n, sb, true);
                continue;
            }
            if (c == '\u09DF') {
                boolean endYo = i + 1 == n && i > 0 && isFrontVowelKar(word.charAt(i - 1));
                sb.append(endYo ? "yo" : "y");
                i++;
                i = appendPostConsonantVowel(word, i, n, sb, true);
                continue;
            }

            // Common ligatures: ক্ষ, জ্ঞ
            if (c == 'ক' && i + 2 < n && word.charAt(i + 1) == HASANTA && word.charAt(i + 2) == 'ষ') {
                sb.append(i == 0 ? "kh" : "kkh");
                i += 3;
                i = appendPostConsonantVowel(word, i, n, sb, true);
                continue;
            }
            if (c == 'জ' && i + 2 < n && word.charAt(i + 1) == HASANTA && word.charAt(i + 2) == 'ঞ') {
                sb.append(i == 0 ? "g" : "gg");
                i += 3;
                i = appendPostConsonantVowel(word, i, n, sb, true);
                continue;
            }

            String indep = mapIndependentVowel(c);
            if (indep != null) {
                sb.append(indep);
                i++;
                continue;
            }

            String cons = mapConsonant(c);
            if (cons != null) {
                boolean afterHasanta = i > 0 && word.charAt(i - 1) == HASANTA;
                // Handle য-ফলা (্য) after consonant.
                if (i + 2 < n && word.charAt(i + 1) == HASANTA && word.charAt(i + 2) == 'য') {
                    boolean wordInitial = i == 0;
                    sb.append(cons);
                    i += 3;
                    if (i < n && word.charAt(i) == 'া') {
                        sb.append(wordInitial ? "ya" : ((cons.length() == 1 ? cons : "") + "a"));
                        i++;
                    } else if (wordInitial) {
                        sb.append('e');
                        i = appendPostConsonantVowel(word, i, n, sb, false);
                    } else {
                        sb.append(cons.length() == 1 ? cons : "");
                        i = appendPostConsonantVowel(word, i, n, sb, false);
                    }
                    continue;
                }
                // Handle ব-ফলা (্ব) after initial vs internal consonant.
                if (i + 2 < n && word.charAt(i + 1) == HASANTA && word.charAt(i + 2) == 'ব') {
                    sb.append(i == 0 ? cons : (cons + (cons.length() == 1 ? cons : "")));
                    i += 3;
                    i = appendPostConsonantVowel(word, i, n, sb, true);
                    continue;
                }
                sb.append(cons);
                i++;
                // After C+্+র (র-ফলা), pronounce inherent 'o' before another consonant or at word end (প্রভাত -> probhat, অভ্র -> obhro).
                if (c == 'র' && afterHasanta) {
                    if (i == n) {
                        sb.append('o');
                    } else if (mapKar(word.charAt(i)) == null && word.charAt(i) != HASANTA && isConsonantLike(word.charAt(i))) {
                        sb.append('o');
                    } else {
                        i = appendPostConsonantVowel(word, i, n, sb, true);
                    }
                    continue;
                }
                i = appendPostConsonantVowel(word, i, n, sb, true);
                continue;
            }

            String sign = mapMiscSign(c);
            if (sign != null) {
                sb.append(sign);
                i++;
                continue;
            }
            if (c == HASANTA) { i++; continue; }
            String kar = mapKar(c);
            if (kar != null) {
                sb.append(kar);
                i++;
                continue;
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    private static int appendPostConsonantVowel(String word, int pos, int n, StringBuilder sb, boolean allowInherent) {
        if (pos >= n) return pos;
        char next = word.charAt(pos);
        if (next == HASANTA) return pos + 1;
        String kar = mapKar(next);
        if (kar != null) {
            sb.append(kar);
            return pos + 1;
        }
        if (allowInherent && isConsonantLike(next) && next != 'ং' && next != 'ঁ' && next != 'ঃ') {
            // Add inherent 'o' only before another consonant inside a word (e.g. কমল -> komol, বাংলা -> bangla).
            boolean followedByVowelOrEnd = (pos + 1 == n) || mapKar(word.charAt(pos + 1)) == null;
            if (followedByVowelOrEnd || next == 'র' || next == 'ন' || next == 'ল') {
                sb.append('o');
            }
        }
        return pos;
    }

    private static String mapNukta(char base) {
        return switch (base) {
            case 'ড', 'ঢ' -> "r";
            case 'য' -> "y";
            default -> null;
        };
    }

    private static String mapIndependentVowel(char c) {
        return switch (c) {
            case 'অ' -> "o";
            case 'আ' -> "a";
            case 'ই', 'ঈ' -> "i";
            case 'উ', 'ঊ' -> "u";
            case 'ঋ' -> "ri";
            case 'এ' -> "e";
            case 'ঐ' -> "oi";
            case 'ও' -> "o";
            case 'ঔ' -> "ou";
            default -> null;
        };
    }

    private static String mapKar(char c) {
        return switch (c) {
            case 'া' -> "a";
            case 'ি', 'ী' -> "i";
            case 'ু', 'ূ' -> "u";
            case 'ৃ' -> "ri";
            case 'ে' -> "e";
            case 'ৈ' -> "oi";
            case 'ো' -> "o";
            case 'ৌ' -> "ou";
            default -> null;
        };
    }

    private static String mapConsonant(char c) {
        return switch (c) {
            case 'ক' -> "k";
            case 'খ' -> "kh";
            case 'গ' -> "g";
            case 'ঘ' -> "gh";
            case 'ঙ' -> "ng";
            case 'চ' -> "ch";
            case 'ছ' -> "chh";
            case 'জ', 'য' -> "j";
            case 'ঝ' -> "jh";
            case 'ঞ' -> "n";
            case 'ট', 'ত' -> "t";
            case 'ঠ', 'থ' -> "th";
            case 'ড', 'দ' -> "d";
            case 'ঢ', 'ধ' -> "dh";
            case 'ণ', 'ন' -> "n";
            case 'প' -> "p";
            case 'ফ' -> "f";
            case 'ব' -> "b";
            case 'ভ' -> "bh";
            case 'ম' -> "m";
            case 'র' -> "r";
            case 'ল' -> "l";
            case 'শ' -> "sh";
            case 'ষ' -> "sh";
            case 'স' -> "s";
            case 'হ' -> "h";
            default -> null;
        };
    }

    private static String mapMiscSign(char c) {
        return switch (c) {
            case 'ং' -> "ng";
            case 'ঃ' -> "h";
            case 'ৎ' -> "t";
            default -> null;
        };
    }

    private static boolean isFrontVowelKar(char c) {
        return c == 'ি' || c == 'ী';
    }

    private static boolean isConsonantLike(char c) {
        return (c >= '\u0995' && c <= '\u09B9') || c == '\u09DC' || c == '\u09DD' || c == '\u09DF';
    }

    private static boolean isBengaliChar(char c) {
        return c >= '\u0980' && c <= '\u09FF' && !(c >= '\u09E6' && c <= '\u09EF') && c != DARI;
    }

    private static boolean isBengaliWordChar(char c) {
        return isBengaliChar(c) || c == ZWJ || c == ZWNJ;
    }
}
