package dev.electroundead.gboardvoice.tts;

import app.morphe.extension.swiftkey.mods.tts.SileroNative;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Russian text normalizer, neural n-gram stress / ё accentor, and 47-symbol tokenizer
 * matching Silero TTS v5 Russian ({@code v5_ru} / RuVoice).
 */
public final class SileroRuTextProcessor {
    public static final int UNK_NGRAM_ID = 126521;
    private static final String VOWELS = "аоуыэиеяёю";
    private static final char STRESS = '+';

    // Exact 47-symbol vocabulary from silero_onnx/data/symbols.json
    private static final String SYMBOLS =
            "_~|!+,-.:;?абвгдежзийклмнопрстуфхцчшщъыьэюяё–… ";
    private static final int SOS_ID = 2; // '|'
    private static final int EOS_ID = 1; // '~'

    private static final Map<Character, Integer> SYMBOL_TO_ID = new HashMap<>();
    static {
        for (int i = 0; i < SYMBOLS.length(); i++) {
            SYMBOL_TO_ID.put(SYMBOLS.charAt(i), i);
        }
    }

    private static final Pattern SPLIT_DELIM = Pattern.compile("([\\s.,!?;:<>=()/\\\\]+)");
    private static final Pattern NON_CYRILLIC = Pattern.compile("[^А-Яа-яёЁ]");
    private static final Pattern NUMBER_PATTERN = Pattern.compile(
            "(?<![\\p{L}\\d])([+-])?(\\d{1,9})(?:[.,](\\d{1,4}))?(%|₽|\\$|€)?(?![\\p{L}\\d])");
    private static final Pattern LATIN_WORD = Pattern.compile("[A-Za-z]+");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");
    private static final Pattern ABBREV_ENDING = Pattern.compile(
            "(?iu)(?:^|[\\s(])(?:т\\.\\s*д|т\\.\\s*п|т\\.\\s*е|др|пр|напр|см|руб|тыс|млн|млрд|мин|сек|г|гг|стр|рис|гл|п|ст|ул|д|кв|им)\\.$");

    public interface NgramPredictor {
        int[] predict(long[] ind, long[] offsets);
    }

    private final Map<String, Integer> ngramDict;
    private final Map<String, int[]> exceptions;

    public SileroRuTextProcessor(Map<String, Integer> ngramDict, Map<String, int[]> exceptions) {
        this.ngramDict = ngramDict != null ? ngramDict : new HashMap<>();
        this.exceptions = exceptions != null ? exceptions : new HashMap<>();
    }

    public static SileroRuTextProcessor loadFromDir(File dir) throws IOException {
        Map<String, Integer> ngrams = new HashMap<>();
        Map<String, int[]> exc = new HashMap<>();
        if (dir != null) {
            try {
                File ngramsFile = new File(dir, "ngrams.json");
                if (ngramsFile.isFile()) {
                    JSONObject obj = new JSONObject(readUtf8(ngramsFile));
                    Iterator<String> keys = obj.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        ngrams.put(k, obj.optInt(k, UNK_NGRAM_ID));
                    }
                }
                File excFile = new File(dir, "exceptions.json");
                if (excFile.isFile()) {
                    JSONObject obj = new JSONObject(readUtf8(excFile));
                    Iterator<String> keys = obj.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        JSONArray arr = obj.optJSONArray(k);
                        if (arr != null && arr.length() >= 2) {
                            exc.put(k, new int[]{arr.optInt(0, 0), arr.optInt(1, -1)});
                        }
                    }
                }
            } catch (org.json.JSONException e) {
                throw new IOException("Failed to parse Silero dictionary JSON", e);
            }
        }
        return new SileroRuTextProcessor(ngrams, exc);
    }

    private static String readUtf8(File f) throws IOException {
        StringBuilder sb = new StringBuilder((int) Math.min(f.length(), 4 * 1024 * 1024));
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8), 16384)) {
            char[] buf = new char[8192];
            int n;
            while ((n = br.read(buf)) >= 0) {
                sb.append(buf, 0, n);
            }
        }
        return sb.toString();
    }

    /**
     * Normalizes Russian text for Silero v5: expands common abbreviations, numbers, currencies,
     * percentages, and transliterates stray Latin words so they are spoken instead of dropped.
     */
    public static String normalizeRussian(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.isEmpty()) return "";

        // Normalize dashes, quotes, and brackets/separators missing from Silero's 47-symbol vocab
        // so words inside parentheses or separated by slashes never glue together.
        s = s.replace('—', '–')
                .replace("...", "…")
                .replace(" - ", " – ")
                .replace('«', ' ')
                .replace('»', ' ')
                .replace('„', ' ')
                .replace('“', ' ')
                .replace('”', ' ')
                .replace('"', ' ')
                .replace("(", ", ")
                .replace(")", ", ")
                .replace("[", ", ")
                .replace("]", ", ")
                .replace('/', ' ')
                .replace('\\', ' ')
                .replace('|', ' ')
                .replaceAll("(?<=[A-Za-z])['’](?=[A-Za-z])", "")
                .replace('\'', ' ')
                .replace('’', ' ');

        // Separate digits glued to letters (e.g. "v5" -> "v 5", "4PDA" -> "4 PDA", "MP3" -> "MP 3")
        // so embedded digits are expanded to words instead of silently dropped by the 47-symbol vocab.
        s = s.replaceAll("(?<=\\p{L})(?=\\d)", " ")
                .replaceAll("(?<=\\d)(?=\\p{L})", " ");

        // Common Russian abbreviations and technical units (explicit Unicode lookbehind works on JVM & Android ICU)
        s = s.replaceAll("(?iu)(?<![\\p{L}])и\\s+т\\.\\s*д\\.", "и так далее")
                .replaceAll("(?iu)(?<![\\p{L}])и\\s+т\\.\\s*п\\.", "и тому подобное")
                .replaceAll("(?iu)(?<![\\p{L}])т\\.\\s*е\\.", "то есть")
                .replaceAll("(?iu)(?<![\\p{L}])и\\s+др\\.", "и другие")
                .replaceAll("(?iu)(?<![\\p{L}])и\\s+пр\\.", "и прочее")
                .replaceAll("(?iu)(?<![\\p{L}])напр\\.", "например")
                .replaceAll("(?iu)(?<![\\p{L}])см\\.", "смотрите")
                .replaceAll("(?iu)(?<![\\p{L}])руб\\.", "рублей")
                .replaceAll("(?iu)(?<![\\p{L}])тыс\\.", "тысяч")
                .replaceAll("(?iu)(?<![\\p{L}])млн\\.", "миллионов")
                .replaceAll("(?iu)(?<![\\p{L}])млрд\\.", "миллиардов")
                .replaceAll("(?iu)(?<![\\p{L}])мин\\.", "минут")
                .replaceAll("(?iu)(?<![\\p{L}])сек\\.", "секунд")
                .replaceAll("(?iu)(?<![\\p{L}])кГц(?![\\p{L}])", "килогерц")
                .replaceAll("(?iu)(?<![\\p{L}])МГц(?![\\p{L}])", "мегагерц")
                .replaceAll("(?iu)(?<![\\p{L}])ГГц(?![\\p{L}])", "гигагерц")
                .replaceAll("(?iu)(?<![\\p{L}])Гц(?![\\p{L}])", "герц")
                .replaceAll("(?iu)(?<![\\p{L}])(?:ТБ|TB)(?![\\p{L}])", "терабайт")
                .replaceAll("(?iu)(?<![\\p{L}])(?:ГБ|GB)(?![\\p{L}])", "гигабайт")
                .replaceAll("(?iu)(?<![\\p{L}])(?:МБ|MB)(?![\\p{L}])", "мегабайт")
                .replaceAll("(?iu)(?<![\\p{L}])(?:КБ|KB)(?![\\p{L}])", "килобайт")
                .replaceAll("(?iu)(?<![\\p{L}])(?:мс|ms)(?![\\p{L}])", "миллисекунд")
                .replaceAll("(?iu)(?<=\\d\\s)км(?![\\p{L}])", "километров")
                .replaceAll("(?iu)(?<=\\d\\s)кг(?![\\p{L}])", "килограмм")
                .replaceAll("(?iu)(?<=\\d\\s)мм(?![\\p{L}])", "миллиметров")
                .replaceAll("(?iu)(?<=\\d\\s)см(?![\\p{L}])", "сантиметров");

        // Expand numbers + optional decimal/percent/currency
        Matcher nm = NUMBER_PATTERN.matcher(s);
        StringBuffer nb = new StringBuffer();
        while (nm.find()) {
            String sign = nm.group(1);
            String intPart = nm.group(2);
            String fracPart = nm.group(3);
            String unit = nm.group(4);
            String expanded = expandNumberToken(sign, intPart, fracPart, unit);
            nm.appendReplacement(nb, Matcher.quoteReplacement(expanded));
        }
        nm.appendTail(nb);
        s = nb.toString();

        // Transliterate stray Latin words (e.g., Telegram, Android, WiFi) into Cyrillic phonetics
        Matcher lm = LATIN_WORD.matcher(s);
        StringBuffer lb = new StringBuffer();
        while (lm.find()) {
            lm.appendReplacement(lb, Matcher.quoteReplacement(transliterateLatinToRu(lm.group())));
        }
        lm.appendTail(lb);
        s = lb.toString();

        // Clean up duplicate punctuation and stray spaces before commas produced by bracket expansion
        s = MULTI_SPACE.matcher(s).replaceAll(" ").trim();
        s = s.replaceAll("\\s+([,!?;:…])", "$1")
                .replaceAll(",\\s*,+", ",")
                .replaceAll(",\\s*([.!?;:…–])", "$1")
                .replaceAll("^[,;:\\s]+", "")
                .trim();
        return s;
    }

    /**
     * Ensures a chunk ends with terminal punctuation so Silero v5 finishes the final syllable
     * cleanly instead of truncating or slurring the last word.
     */
    public static String ensureTerminalPunctuation(String text) {
        if (text == null) return "";
        String t = text.trim();
        if (t.isEmpty()) return "";
        char last = t.charAt(t.length() - 1);
        if (last == '.' || last == '!' || last == '?' || last == '…' || last == ',' || last == ';' || last == ':') {
            return t;
        }
        return t + ".";
    }

    /**
     * Sentence unit returned by {@link #splitIntoSentences(String, int)} with a flag indicating
     * whether a paragraph break follows (used to insert a slightly longer natural pause).
     */
    public static final class SentenceUnit {
        public final String text;
        public final boolean paragraphEnd;

        public SentenceUnit(String text, boolean paragraphEnd) {
            this.text = text;
            this.paragraphEnd = paragraphEnd;
        }
    }

    /**
     * Splits text into natural Silero v5 sentence chunks ({@code <= maxChars}) respecting
     * paragraph newlines, sentence punctuation (without breaking common Russian abbreviations),
     * and clause boundaries (comma/semicolon/colon/dash) for very long sentences.
     */
    public static List<SentenceUnit> splitIntoSentences(String raw, int maxChars) {
        List<SentenceUnit> out = new ArrayList<>();
        if (raw == null) return out;
        int limit = Math.max(80, maxChars);
        String normalizedNewlines = raw.replace("\r\n", "\n").replace('\r', '\n');
        String[] paragraphs = normalizedNewlines.split("\\n+");

        for (String para : paragraphs) {
            String p = para.trim();
            if (p.isEmpty()) continue;

            List<String> rawSentences = splitParagraphToSentences(p);
            List<String> sized = new ArrayList<>();
            for (String sent : rawSentences) {
                if (sent.length() <= limit) {
                    sized.add(sent);
                } else {
                    sized.addAll(splitLongSentenceByClause(sent, limit));
                }
            }

            // Merge tiny adjacent fragments within the same paragraph (e.g. "Да." + next sentence)
            // to avoid choppy micro-utterances, while keeping chunks comfortably under limit.
            List<String> merged = new ArrayList<>();
            for (String piece : sized) {
                if (!merged.isEmpty()) {
                    String prev = merged.get(merged.size() - 1);
                    if (prev.length() < 32 && prev.length() + 1 + piece.length() <= limit) {
                        merged.set(merged.size() - 1, ensureTerminalPunctuation(prev) + " " + piece);
                        continue;
                    }
                }
                merged.add(piece);
            }

            for (int i = 0; i < merged.size(); i++) {
                boolean isLastInPara = (i == merged.size() - 1);
                out.add(new SentenceUnit(merged.get(i), isLastInPara));
            }
        }
        return out;
    }

    private static List<String> splitParagraphToSentences(String p) {
        List<String> result = new ArrayList<>();
        int start = 0;
        int len = p.length();
        for (int i = 0; i < len; i++) {
            char c = p.charAt(i);
            if (c != '.' && c != '!' && c != '?' && c != '…') continue;

            // Skip ellipsis runs ("...") until the final dot
            if (c == '.' && i + 1 < len && p.charAt(i + 1) == '.') continue;
            // Skip decimal numbers (e.g. "3.5")
            if (c == '.' && i > 0 && i + 1 < len
                    && Character.isDigit(p.charAt(i - 1)) && Character.isDigit(p.charAt(i + 1))) {
                continue;
            }
            // Must be followed by whitespace, closing quote/bracket, or end of paragraph
            int endIdx = i + 1;
            while (endIdx < len && "»\"”’)]".indexOf(p.charAt(endIdx)) >= 0) {
                endIdx++;
            }
            if (endIdx < len && !Character.isWhitespace(p.charAt(endIdx))) {
                continue;
            }
            // Don't split after common Russian abbreviations like "т.д.", "руб.", "г."
            if (c == '.') {
                String prefix = p.substring(start, i + 1);
                if (ABBREV_ENDING.matcher(prefix).find()) {
                    continue;
                }
            }

            String sent = p.substring(start, endIdx).trim();
            if (!sent.isEmpty()) result.add(sent);
            start = endIdx;
            while (start < len && Character.isWhitespace(p.charAt(start))) start++;
            i = start - 1;
        }
        if (start < len) {
            String tail = p.substring(start).trim();
            if (!tail.isEmpty()) result.add(tail);
        }
        return result;
    }

    private static List<String> splitLongSentenceByClause(String s, int limit) {
        List<String> out = new ArrayList<>();
        int pos = 0;
        int len = s.length();
        while (pos < len) {
            while (pos < len && Character.isWhitespace(s.charAt(pos))) pos++;
            if (pos >= len) break;
            if (len - pos <= limit) {
                out.add(s.substring(pos).trim());
                break;
            }
            int end = pos + limit;
            int minSplit = pos + Math.max(40, limit / 3);
            int splitAt = -1;
            // Prefer clause punctuation (comma, semicolon, colon, dash)
            for (int i = end - 1; i >= minSplit; i--) {
                char c = s.charAt(i);
                if (c == ',' || c == ';' || c == ':' || c == '–' || c == '—') {
                    splitAt = i + 1;
                    break;
                }
            }
            // Fall back to word space
            if (splitAt < 0) {
                for (int i = end - 1; i >= minSplit; i--) {
                    if (Character.isWhitespace(s.charAt(i))) {
                        splitAt = i;
                        break;
                    }
                }
            }
            if (splitAt <= pos) splitAt = end;
            String part = s.substring(pos, splitAt).trim();
            if (!part.isEmpty()) out.add(part);
            pos = splitAt;
        }
        return out;
    }

    /**
     * Applies Silero's n-gram stress (+) and ё restoration rules, preserving user-entered '+' marks.
     */
    public String applyStress(String sentence, NgramPredictor predictor) {
        if (sentence == null || sentence.isEmpty()) return "";
        if (ngramDict.isEmpty() && exceptions.isEmpty()) return sentence;

        List<String> rawTokens = new ArrayList<>();
        List<String> cleanTokens = new ArrayList<>();
        List<Boolean> predMask = new ArrayList<>();
        tokenizeForAccentor(sentence, rawTokens, cleanTokens, predMask);
        if (rawTokens.isEmpty()) return sentence;

        int[] preds = null;
        if (predictor != null && !ngramDict.isEmpty()) {
            Featurized feat = featurize(cleanTokens);
            if (feat.ind.length > 0 && feat.offsets.length == cleanTokens.size()) {
                preds = predictor.predict(feat.ind, feat.offsets);
            }
        }

        StringBuilder out = new StringBuilder(sentence.length() + 32);
        for (int wi = 0; wi < rawTokens.size(); wi++) {
            String rawWord = rawTokens.get(wi);
            String cleanWord = cleanTokens.get(wi);
            boolean need = predMask.get(wi);
            if (!need) {
                out.append(rawWord);
                continue;
            }
            String rawLower = rawWord.toLowerCase(Locale.ROOT);
            boolean haveStress = rawLower.indexOf(STRESS) >= 0;
            boolean haveYo = rawLower.indexOf('ё') >= 0;
            if (haveStress && haveYo) {
                out.append(rawWord);
                continue;
            }
            if (!haveStress && haveYo) {
                out.append(insertStressBeforeAll(rawWord, rawLower, 'ё'));
                continue;
            }
            int[] exc = exceptions.get(cleanWord);
            if (exc != null) {
                out.append(accentuateException(rawWord, exc[0], exc[1], haveStress));
                continue;
            }

            int stressIdx = -1;
            int stressProbMilli = 0;
            int yoIdx = -10;
            int yoProbMilli = 0;
            if (preds != null && (wi * 4 + 3) < preds.length) {
                stressIdx = preds[wi * 4];
                stressProbMilli = preds[wi * 4 + 1];
                yoIdx = preds[wi * 4 + 2];
                yoProbMilli = preds[wi * 4 + 3];
            }

            boolean setStress = stressProbMilli > 500 && !haveStress;
            boolean setYo = yoProbMilli > 500;

            List<Integer> vowelIds = new ArrayList<>();
            List<Integer> yeIds = new ArrayList<>();
            for (int i = 0; i < rawLower.length(); i++) {
                char c = rawLower.charAt(i);
                if (VOWELS.indexOf(c) >= 0) vowelIds.add(i);
                if (c == 'е') yeIds.add(i);
            }
            int nVow = vowelIds.size();
            if (nVow == 0) {
                out.append(rawWord);
                continue;
            }

            List<Integer> sPos = new ArrayList<>();
            if (haveStress) {
                String[] parts = rawLower.split("\\+", -1);
                for (int p = 0; p < parts.length - 1; p++) {
                    int vc = countVowels(parts[p]);
                    if (vc < vowelIds.size()) sPos.add(vowelIds.get(vc));
                }
            } else if (stressIdx >= 0 && stressIdx < vowelIds.size()) {
                sPos.add(vowelIds.get(stressIdx));
            }

            int yoCharPos = (yoIdx > 0 && (yoIdx - 1) < yeIds.size()) ? yeIds.get(yoIdx - 1) : -1;
            String word = rawWord;
            if (yoCharPos >= 0 && setYo && sPos.contains(yoCharPos) && rawLower.charAt(yoCharPos) == 'е') {
                char repl = Character.isLowerCase(word.charAt(yoCharPos)) ? 'ё' : 'Ё';
                word = word.substring(0, yoCharPos) + repl + word.substring(yoCharPos + 1);
            }

            if (nVow == 1) {
                sPos.clear();
                sPos.add(vowelIds.get(0));
                setStress = true;
            }
            if (!haveStress && setStress && !sPos.isEmpty()) {
                int shift = 0;
                for (int p : sPos) {
                    int pos = p + shift;
                    if (pos >= 0 && pos <= word.length()) {
                        word = word.substring(0, pos) + STRESS + word.substring(pos);
                        shift++;
                    }
                }
            }
            out.append(word);
        }
        return out.toString();
    }

    /**
     * Converts normalized + stressed Russian text into Silero v5 symbol IDs wrapped with SOS/EOS.
     */
    public static long[] tokenizeToIds(String text) {
        if (text == null) return new long[0];
        String seq = text.toLowerCase(Locale.ROOT).replace('—', '–');
        List<Integer> ids = new ArrayList<>(seq.length() + 2);
        ids.add(SOS_ID);
        for (int i = 0; i < seq.length(); i++) {
            Integer id = SYMBOL_TO_ID.get(seq.charAt(i));
            if (id != null) {
                ids.add(id);
            }
        }
        if (ids.size() <= 1) return new long[0];
        ids.add(EOS_ID);
        long[] out = new long[ids.size()];
        for (int i = 0; i < ids.size(); i++) {
            out[i] = ids.get(i);
        }
        return out;
    }

    private static final class Featurized {
        final long[] ind;
        final long[] offsets;
        Featurized(long[] ind, long[] offsets) {
            this.ind = ind;
            this.offsets = offsets;
        }
    }

    private Featurized featurize(List<String> words) {
        List<Long> ids = new ArrayList<>(words.size() * 16);
        long[] offsets = new long[words.size()];
        long total = 0;
        for (int wi = 0; wi < words.size(); wi++) {
            offsets[wi] = total;
            String s = "<" + words.get(wi) + ">";
            int before = ids.size();
            for (int n = 1; n <= 4; n++) {
                int maxI = s.length() - n;
                for (int i = 0; i <= maxI; i++) {
                    Integer id = ngramDict.get(s.substring(i, i + n));
                    if (id != null) {
                        ids.add(id.longValue());
                    }
                }
            }
            if (ids.size() == before) {
                ids.add((long) UNK_NGRAM_ID);
            }
            total = ids.size();
        }
        long[] indArr = new long[ids.size()];
        for (int i = 0; i < ids.size(); i++) indArr[i] = ids.get(i);
        return new Featurized(indArr, offsets);
    }

    private static void tokenizeForAccentor(
            String sentence,
            List<String> tokens,
            List<String> modelInputs,
            List<Boolean> predictionMask) {
        List<String> chunks = splitKeepingDelimiters(sentence);
        for (String word : chunks) {
            if (word.isEmpty()) continue;
            String[] parts = word.split("-", -1);
            if (parts.length == 1) {
                String clean = NON_CYRILLIC.matcher(word.toLowerCase(Locale.ROOT)).replaceAll("");
                tokens.add(word);
                modelInputs.add(clean);
                predictionMask.add(!clean.isEmpty());
            } else {
                for (int i = 0; i < parts.length; i++) {
                    String tok = (i < parts.length - 1) ? (parts[i] + "-") : parts[i];
                    String clean = NON_CYRILLIC.matcher(tok.toLowerCase(Locale.ROOT)).replaceAll("");
                    boolean allow = (i < parts.length - 1) || !"то".equals(parts[i]);
                    tokens.add(tok);
                    modelInputs.add(clean);
                    predictionMask.add(!clean.isEmpty() && allow);
                }
            }
        }
    }

    private static List<String> splitKeepingDelimiters(String s) {
        List<String> out = new ArrayList<>();
        Matcher m = SPLIT_DELIM.matcher(s);
        int last = 0;
        while (m.find()) {
            if (m.start() > last) out.add(s.substring(last, m.start()));
            out.add(m.group());
            last = m.end();
        }
        if (last < s.length()) out.add(s.substring(last));
        return out;
    }

    private static int countVowels(String s) {
        int c = 0;
        for (int i = 0; i < s.length(); i++) {
            if (VOWELS.indexOf(s.charAt(i)) >= 0) c++;
        }
        return c;
    }

    private static String insertStressBeforeAll(String rawWord, String rawLower, char target) {
        StringBuilder sb = new StringBuilder(rawWord.length() + 2);
        for (int i = 0; i < rawWord.length(); i++) {
            if (rawLower.charAt(i) == target) sb.append(STRESS);
            sb.append(rawWord.charAt(i));
        }
        return sb.toString();
    }

    private static String accentuateException(String rawWord, int excStress, int excYo, boolean haveStress) {
        if (haveStress) {
            List<Integer> userPos = new ArrayList<>();
            for (int i = 0; i < rawWord.length(); i++) {
                if (rawWord.charAt(i) == STRESS) userPos.add(i);
            }
            String out = rawWord.replace("+", "");
            if (excYo >= 0 && excYo < out.length() && userPos.contains(excYo + 1)) {
                char repl = Character.isLowerCase(out.charAt(excYo)) ? 'ё' : 'Ё';
                out = out.substring(0, excYo) + repl + out.substring(excYo + 1);
            }
            for (int p : userPos) {
                if (p >= 0 && p <= out.length()) {
                    out = out.substring(0, p) + STRESS + out.substring(p);
                }
            }
            return out;
        }
        String out = rawWord;
        if (excYo >= 0 && excYo < out.length()) {
            char repl = Character.isLowerCase(out.charAt(excYo)) ? 'ё' : 'Ё';
            out = out.substring(0, excYo) + repl + out.substring(excYo + 1);
        }
        if (excStress >= 0 && excStress <= out.length()) {
            out = out.substring(0, excStress) + STRESS + out.substring(excStress);
        }
        return out;
    }

    // ---- Russian number-to-words & Latin phonetic fallback ----

    private static final String[] UNITS_M = {
            "", "один", "два", "три", "четыре", "пять", "шесть", "семь", "восемь", "девять"
    };
    private static final String[] UNITS_F = {
            "", "одна", "две", "три", "четыре", "пять", "шесть", "семь", "восемь", "девять"
    };
    private static final String[] TEENS = {
            "десять", "одиннадцать", "двенадцать", "тринадцать", "четырнадцать",
            "пятнадцать", "шестнадцать", "семнадцать", "восемнадцать", "девятнадцать"
    };
    private static final String[] TENS = {
            "", "", "двадцать", "тридцать", "сорок", "пятьдесят",
            "шестьдесят", "семьдесят", "восемьдесят", "девяносто"
    };
    private static final String[] HUNDREDS = {
            "", "сто", "двести", "триста", "четыреста", "пятьсот",
            "шестьсот", "семьсот", "восемьсот", "девятьсот"
    };

    private static String expandNumberToken(String sign, String intPart, String fracPart, String unit) {
        StringBuilder sb = new StringBuilder();
        if ("-".equals(sign)) sb.append("минус ");
        else if ("+".equals(sign)) sb.append("плюс ");

        long n;
        try {
            n = Long.parseLong(intPart);
        } catch (NumberFormatException e) {
            return intPart;
        }

        if (fracPart != null && !fracPart.isEmpty()) {
            sb.append(numberToRussianWords(n, true));
            sb.append(' ').append(pluralForm(n, "целая", "целых", "целых")).append(' ');
            long fVal = Long.parseLong(fracPart);
            sb.append(numberToRussianWords(fVal, true));
            if (fracPart.length() == 1) {
                sb.append(' ').append(pluralForm(fVal, "десятая", "десятых", "десятых"));
            } else if (fracPart.length() == 2) {
                sb.append(' ').append(pluralForm(fVal, "сотая", "сотых", "сотых"));
            } else if (fracPart.length() == 3) {
                sb.append(' ').append(pluralForm(fVal, "тысячная", "тысячных", "тысячных"));
            }
        } else {
            sb.append(numberToRussianWords(n, false));
        }

        if ("%".equals(unit)) {
            sb.append(' ').append(pluralForm(n, "процент", "процента", "процентов"));
        } else if ("₽".equals(unit)) {
            sb.append(' ').append(pluralForm(n, "рубль", "рубля", "рублей"));
        } else if ("$".equals(unit)) {
            sb.append(' ').append(pluralForm(n, "доллар", "доллара", "долларов"));
        } else if ("€".equals(unit)) {
            sb.append(" евро");
        }
        return sb.toString().trim();
    }

    public static String numberToRussianWords(long n, boolean feminine) {
        if (n == 0) return "ноль";
        if (n < 0) return "минус " + numberToRussianWords(-n, feminine);
        StringBuilder sb = new StringBuilder();
        long millions = (n / 1_000_000L) % 1000L;
        long thousands = (n / 1_000L) % 1000L;
        long rest = n % 1000L;
        if (millions > 0) {
            appendTriplet(sb, (int) millions, false);
            sb.append(' ').append(pluralForm(millions, "миллион", "миллиона", "миллионов"));
        }
        if (thousands > 0) {
            if (sb.length() > 0) sb.append(' ');
            appendTriplet(sb, (int) thousands, true);
            sb.append(' ').append(pluralForm(thousands, "тысяча", "тысячи", "тысяч"));
        }
        if (rest > 0) {
            if (sb.length() > 0) sb.append(' ');
            appendTriplet(sb, (int) rest, feminine);
        }
        return sb.toString();
    }

    private static void appendTriplet(StringBuilder sb, int v, boolean feminine) {
        int h = v / 100;
        int t = (v / 10) % 10;
        int u = v % 10;
        if (h > 0) sb.append(HUNDREDS[h]);
        if (t == 1) {
            if (h > 0) sb.append(' ');
            sb.append(TEENS[u]);
        } else {
            if (t > 1) {
                if (h > 0) sb.append(' ');
                sb.append(TENS[t]);
            }
            if (u > 0) {
                if (h > 0 || t > 1) sb.append(' ');
                sb.append(feminine ? UNITS_F[u] : UNITS_M[u]);
            }
        }
    }

    private static String pluralForm(long n, String one, String few, String many) {
        long mod100 = Math.abs(n) % 100;
        long mod10 = mod100 % 10;
        if (mod100 >= 11 && mod100 <= 19) return many;
        if (mod10 == 1) return one;
        if (mod10 >= 2 && mod10 <= 4) return few;
        return many;
    }

    public static String transliterateLatinToRu(String word) {
        if (word == null || word.isEmpty()) return "";
        String w = word.toLowerCase(Locale.ROOT);
        // Drop silent trailing 'e' in common English words like voice, brave, chrome, apple, mobile
        if (w.length() >= 4 && w.endsWith("e") && !w.endsWith("ee") && !w.endsWith("ie") && !w.endsWith("le")) {
            char before = w.charAt(w.length() - 2);
            if ("aeiouy".indexOf(before) < 0) {
                w = w.substring(0, w.length() - 1);
            }
        }
        // Common English phonetic clusters first
        w = w.replace("tion", "шн")
                .replace("shch", "щ")
                .replace("sch", "щ")
                .replace("igh", "ай")
                .replace("ch", "ч")
                .replace("sh", "ш")
                .replace("zh", "ж")
                .replace("th", "з")
                .replace("ph", "ф")
                .replace("wh", "в")
                .replace("ck", "к")
                .replace("oo", "у")
                .replace("ee", "и")
                .replace("ea", "и")
                .replace("oi", "ой")
                .replace("oy", "ой")
                .replace("ou", "ау")
                .replace("ai", "ай")
                .replace("ay", "эй")
                .replace("ey", "ей")
                .replace("qu", "кв");
        StringBuilder sb = new StringBuilder(w.length() + 4);
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            switch (c) {
                case 'a': sb.append('а'); break;
                case 'b': sb.append('б'); break;
                case 'c': {
                    boolean soft = (i + 1 < w.length() && "eiy".indexOf(w.charAt(i + 1)) >= 0)
                            || (i == w.length() - 1 && word.toLowerCase(Locale.ROOT).endsWith("ce"));
                    sb.append(soft ? 'с' : 'к');
                    break;
                }
                case 'd': sb.append('д'); break;
                case 'e': sb.append('е'); break;
                case 'f': sb.append('ф'); break;
                case 'g': sb.append('г'); break;
                case 'h': sb.append('х'); break;
                case 'i': sb.append('и'); break;
                case 'j': sb.append("дж"); break;
                case 'k': sb.append('к'); break;
                case 'l': sb.append('л'); break;
                case 'm': sb.append('м'); break;
                case 'n': sb.append('н'); break;
                case 'o': sb.append('о'); break;
                case 'p': sb.append('п'); break;
                case 'q': sb.append('к'); break;
                case 'r': sb.append('р'); break;
                case 's': sb.append('с'); break;
                case 't': sb.append('т'); break;
                case 'u': sb.append('у'); break;
                case 'v': sb.append('в'); break;
                case 'w': sb.append('в'); break;
                case 'x': sb.append("кс"); break;
                case 'y': sb.append('и'); break;
                case 'z': sb.append('з'); break;
                default: sb.append(c); break;
            }
        }
        return sb.toString();
    }
}
