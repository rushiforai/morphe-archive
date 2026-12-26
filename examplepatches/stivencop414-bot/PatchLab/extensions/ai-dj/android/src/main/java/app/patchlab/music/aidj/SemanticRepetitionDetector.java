package app.patchlab.music.aidj;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Local, zero-cost semantic and lexical repetition detector.
 * Blocks repeated catchphrases, recycled openings/closings, high bigram overlap,
 * and high TF-IDF cosine similarity against recent DJ scripts.
 */
public final class SemanticRepetitionDetector {

    public static final double DEFAULT_COSINE_THRESHOLD = 0.52;
    public static final double DEFAULT_BIGRAM_THRESHOLD = 0.45;

    private static final String[] CLICHE_PHRASES = new String[] {
            "ey que mas",
            "uy este que viene",
            "tengo algo especial para ti",
            "sube el volumen",
            "dejate sorprender",
            "preparate porque viene",
            "no te muevas de ahi",
            "aqui en tu estacion",
            "que tal parceros",
            "deja que corra la musica",
            "dejala correr",
            "pura buena vibra",
            "ya estamos al aire",
            "estamos al aire",
            "en cabina",
            "cabina encendida",
            "dj en cabina",
            "manteniendo el buen ambiente",
            "que buen ambiente",
            "que bien suena",
            "esto apenas arranca",
            "sin afan",
            "en su punto",
            "sigue firme",
            "seguimos fluyendo",
            "buena energia por aqui",
            "disfruta la vibra",
            "hey what is up",
            "turn up the volume",
            "i have something special for you",
            "feel the vibe",
            "let the music roll",
            "keeping the vibe alive",
            "pure good vibes",
            "booth is open",
            "live in the booth",
            "dj on air"
    };

    private static final String[] OVERUSED_OPENERS = new String[] {
            "ey", "hey", "hola", "que mas", "uy", "bueno", "oye", "seguimos", "ahora", "mira", "atento"
    };

    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
            "el", "la", "los", "las", "un", "una", "unos", "unas", "de", "del", "al",
            "a", "en", "y", "o", "que", "con", "por", "para", "es", "son", "se", "su",
            "te", "tu", "mi", "me", "lo", "le", "si", "no", "mas", "muy", "este", "esta",
            "esto", "ese", "esa", "aqui", "ahi", "the", "and", "for", "with", "this",
            "that", "you", "your", "from", "into", "just", "now", "are", "was", "have"
    ));

    public static final class Evaluation {
        public final boolean accepted;
        public final double maxCosine;
        public final double maxBigramJaccard;
        public final String reason;

        public Evaluation(boolean accepted, double maxCosine, double maxBigramJaccard, String reason) {
            this.accepted = accepted;
            this.maxCosine = maxCosine;
            this.maxBigramJaccard = maxBigramJaccard;
            this.reason = reason;
        }
    }

    public static final String[] BANNED_CLICHES_FOR_PROMPT = new String[] {
            "deja que corra la música", "pura buena vibra", "ya estamos al aire",
            "en cabina", "manteniendo el buen ambiente", "esto apenas arranca",
            "déjala correr", "sube el volumen", "en su punto", "feel the vibe",
            "let the music roll", "pure good vibes", "booth is open"
    };

    private SemanticRepetitionDetector() {}

    public static Evaluation evaluate(String candidateScript, List<String> recentScripts) {
        return evaluate(candidateScript, recentScripts, DEFAULT_COSINE_THRESHOLD, DEFAULT_BIGRAM_THRESHOLD);
    }

    public static Evaluation evaluate(
            String candidateScript,
            List<String> recentScripts,
            double cosineThreshold,
            double bigramThreshold
    ) {
        if (candidateScript == null || candidateScript.trim().isEmpty()) {
            return new Evaluation(false, 1.0, 1.0, "empty_script");
        }
        String normCand = normalize(candidateScript);
        List<String> candTokens = tokenize(normCand);
        if (candTokens.size() < 3) {
            return new Evaluation(false, 0.0, 0.0, "script_too_short");
        }

        // 1. Block exact banned clichés unconditionally
        for (String cliche : CLICHE_PHRASES) {
            if (normCand.contains(cliche)) {
                return new Evaluation(false, 0.90, 0.85, "cliche_detected:" + cliche);
            }
        }

        if (recentScripts == null || recentScripts.isEmpty()) {
            return new Evaluation(true, 0.0, 0.0, "ok");
        }

        String candOpening2 = firstNWords(candTokens, 2);
        String candOpening1 = candTokens.get(0);
        String candClosing2 = lastNWords(candTokens, 2);
        Set<String> candBigrams = bigrams(candTokens);

        List<List<String>> corpus = new ArrayList<>();
        corpus.add(candTokens);
        List<String> normRecents = new ArrayList<>();
        for (String r : recentScripts) {
            if (r == null || r.trim().isEmpty()) continue;
            String nr = normalize(r);
            normRecents.add(nr);
            corpus.add(tokenize(nr));
        }

        Map<String, Double> idf = computeIdf(corpus);
        Map<String, Double> candVec = tfidfVector(candTokens, idf);

        int openerRepeats = 0;
        double maxCos = 0.0;
        double maxBigram = 0.0;

        for (int i = 0; i < normRecents.size(); i++) {
            String nr = normRecents.get(i);
            List<String> rTokens = corpus.get(i + 1);
            if (rTokens.isEmpty()) continue;

            if (nr.equals(normCand)) {
                return new Evaluation(false, 1.0, 1.0, "exact_duplicate");
            }

            // Check opening repetition against last 5 scripts
            boolean isVeryRecent = i >= Math.max(0, normRecents.size() - 5);
            String rOpening2 = firstNWords(rTokens, 2);
            String rOpening1 = rTokens.get(0);
            String rClosing2 = lastNWords(rTokens, 2);

            if (isVeryRecent && !candOpening2.isEmpty() && candOpening2.equals(rOpening2)) {
                return new Evaluation(false, 0.80, 0.70, "repeated_opening:" + candOpening2);
            }
            if (isVeryRecent && isOverusedOpener(candOpening1) && candOpening1.equals(rOpening1)) {
                openerRepeats++;
            }
            if (isVeryRecent && !candClosing2.isEmpty() && candClosing2.equals(rClosing2) && candTokens.size() <= 24) {
                return new Evaluation(false, 0.75, 0.65, "repeated_closing:" + candClosing2);
            }

            double bg = jaccard(candBigrams, bigrams(rTokens));
            if (bg > maxBigram) maxBigram = bg;

            double cos = cosineSimilarity(candVec, tfidfVector(rTokens, idf));
            if (cos > maxCos) maxCos = cos;
        }

        if (openerRepeats >= 1) {
            return new Evaluation(false, maxCos, maxBigram, "repeated_single_opener:" + candOpening1);
        }
        if (maxBigram >= bigramThreshold) {
            return new Evaluation(false, maxCos, maxBigram, "high_bigram_overlap:" + round2(maxBigram));
        }
        if (maxCos >= cosineThreshold) {
            return new Evaluation(false, maxCos, maxBigram, "high_semantic_cosine:" + round2(maxCos));
        }
        return new Evaluation(true, maxCos, maxBigram, "ok");
    }

    public static String normalize(String s) {
        if (s == null) return "";
        // Strip vocal expression tags like <short pause> or [laughs] before similarity check
        String noTags = s.replaceAll("<[^>]{1,32}>", " ").replaceAll("\\[[^\\]]{1,32}\\]", " ");
        String nfd = Normalizer.normalize(noTags.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        String ascii = nfd.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String cleaned = ascii.replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
        return cleaned;
    }

    private static List<String> tokenize(String norm) {
        if (norm.isEmpty()) return new ArrayList<>();
        String[] parts = norm.split("\\s+");
        List<String> out = new ArrayList<>(parts.length);
        for (String p : parts) {
            if (!p.isEmpty()) out.add(p);
        }
        return out;
    }

    private static boolean isOverusedOpener(String word) {
        for (String o : OVERUSED_OPENERS) {
            if (o.equals(word)) return true;
        }
        return false;
    }

    private static String firstNWords(List<String> tokens, int n) {
        if (tokens.size() < n) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(' ');
            sb.append(tokens.get(i));
        }
        return sb.toString();
    }

    private static String lastNWords(List<String> tokens, int n) {
        if (tokens.size() < n) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = tokens.size() - n; i < tokens.size(); i++) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(tokens.get(i));
        }
        return sb.toString();
    }

    private static Set<String> bigrams(List<String> tokens) {
        Set<String> set = new HashSet<>();
        for (int i = 0; i < tokens.size() - 1; i++) {
            set.add(tokens.get(i) + "_" + tokens.get(i + 1));
        }
        return set;
    }

    private static double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        int inter = 0;
        for (String x : a) {
            if (b.contains(x)) inter++;
        }
        int union = a.size() + b.size() - inter;
        return union == 0 ? 0.0 : (double) inter / (double) union;
    }

    private static Map<String, Double> computeIdf(List<List<String>> corpus) {
        Map<String, Integer> df = new HashMap<>();
        int docs = corpus.size();
        for (List<String> doc : corpus) {
            Set<String> seen = new HashSet<>();
            for (String t : doc) {
                if (t.length() <= 2 || STOPWORDS.contains(t)) continue;
                if (seen.add(t)) df.put(t, df.getOrDefault(t, 0) + 1);
            }
        }
        Map<String, Double> idf = new HashMap<>();
        for (Map.Entry<String, Integer> e : df.entrySet()) {
            idf.put(e.getKey(), Math.log((docs + 1.0) / (e.getValue() + 1.0)) + 1.0);
        }
        return idf;
    }

    private static Map<String, Double> tfidfVector(List<String> tokens, Map<String, Double> idf) {
        Map<String, Integer> tf = new HashMap<>();
        int total = 0;
        for (String t : tokens) {
            if (t.length() <= 2 || STOPWORDS.contains(t)) continue;
            tf.put(t, tf.getOrDefault(t, 0) + 1);
            total++;
        }
        Map<String, Double> vec = new HashMap<>();
        if (total == 0) return vec;
        for (Map.Entry<String, Integer> e : tf.entrySet()) {
            double w = ((double) e.getValue() / (double) total) * idf.getOrDefault(e.getKey(), 1.0);
            vec.put(e.getKey(), w);
        }
        return vec;
    }

    private static double cosineSimilarity(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        double dot = 0.0, normA = 0.0, normB = 0.0;
        for (Map.Entry<String, Double> e : a.entrySet()) {
            normA += e.getValue() * e.getValue();
            Double bv = b.get(e.getKey());
            if (bv != null) dot += e.getValue() * bv;
        }
        for (Double v : b.values()) normB += v * v;
        if (normA == 0.0 || normB == 0.0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private static String round2(double v) {
        return String.format(Locale.US, "%.2f", v);
    }
}