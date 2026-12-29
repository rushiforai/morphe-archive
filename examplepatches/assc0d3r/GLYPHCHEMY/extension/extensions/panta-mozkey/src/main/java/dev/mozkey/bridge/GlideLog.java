package dev.mozkey.bridge;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Glide records for measuring accuracy offline (test builds only: MozkeyBridge.TRACE).
 *
 * Every glide is written to glide_eval.jsonl next to trace.log: its path as Sumire got it, the
 * key layout, the engine's best readings and the sentence's reading before it. In everyday use the
 * sentence it went into is written too when that sentence closes, so the reading the user ended up
 * with labels the glide (a weak label: edits elsewhere in the sentence blur it). In prompt mode
 * (Settings.GLIDE_EVAL) the strip shows a reading to glide and that reading is the label.
 * tools/glide_eval.py pulls the file and scores it.
 */
final class GlideLog {
    private GlideLog() {}

    static boolean on() {
        return MozkeyBridge.tracing();
    }

    private static int nextId = 1;
    /** Glides of the open sentence, by id; written with the sentence when it closes. */
    private static final List<Integer> sentenceGlides = new ArrayList<>();

    /** Writes one glide; returns its id (0 when off). */
    static int glide(String mode, String label, String context, float[] coords, byte[] mask,
                     float[] packed, String[] rows, String typed, int parts) {
        if (!on()) return 0;
        int id = nextId++;
        try {
            JSONObject o = new JSONObject();
            o.put("type", "glide");
            o.put("id", id);
            o.put("time", System.currentTimeMillis());
            o.put("mode", mode);
            if (label != null) o.put("label", label);
            o.put("context", context == null ? "" : context);
            o.put("parts", parts);
            o.put("typed", typed);
            JSONArray c = new JSONArray();
            for (float v : coords) c.put(Math.round(v * 10000) / 10000.0);
            o.put("coords", c);
            JSONArray m = new JSONArray();
            for (byte b : mask) m.put(b);
            o.put("mask", m);
            JSONArray p = new JSONArray();
            for (float v : packed) p.put(Math.round(v * 10000) / 10000.0);
            o.put("points", p);
            JSONArray top = new JSONArray();
            for (String r : rows) {
                if (r.startsWith("#")) {
                    o.put("greedy", r.substring(1));
                    continue;
                }
                top.put(r);
            }
            o.put("top", top);
            write(o);
        } catch (Exception ignored) {
        }
        if ("natural".equals(mode)) sentenceGlides.add(id);
        return id;
    }

    /** The open sentence closed with this reading (and text): labels its glides. */
    static void sentence(String reading, String value) {
        if (!on() || sentenceGlides.isEmpty()) return;
        try {
            JSONObject o = new JSONObject();
            o.put("type", "sentence");
            o.put("time", System.currentTimeMillis());
            o.put("reading", reading);
            o.put("value", value);
            JSONArray ids = new JSONArray();
            for (int id : sentenceGlides) ids.put(id);
            o.put("glides", ids);
            write(o);
        } catch (Exception ignored) {
        }
        sentenceGlides.clear();
    }

    private static void write(JSONObject o) {
        write(o, "glide_eval.jsonl");
    }

    private static void write(JSONObject o, String name) {
        File dir = MozkeyBridge.traceDir();
        if (dir == null) return;
        try (FileOutputStream out = new FileOutputStream(new File(dir, name), true)) {
            out.write((o.toString() + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (java.io.IOException ignored) {
        }
    }

    /** The glide [nextId] read with the one before ([prevId]): what each became. */
    static void joint(int prevId, int nextId, String ctx, String prevBefore, String prevAfter,
                      String nextBefore, String nextAfter) {
        if (!on()) return;
        try {
            JSONObject o = new JSONObject();
            o.put("type", "joint");
            o.put("prev", prevId);
            o.put("next", nextId);
            o.put("context", ctx);
            o.put("prev_before", prevBefore);
            o.put("prev_after", prevAfter);
            o.put("next_before", nextBefore);
            o.put("next_after", nextAfter);
            write(o);
        } catch (Exception ignored) {
        }
    }

    // ------------------------------------------------------------------ Mozc rescoring

    private static volatile boolean rescoring;

    /**
     * Adds Mozc's conversion cost to every recorded glide's readings, in glide_costs.jsonl
     * (rewritten): {id, context, costs:[context line, one line per top row]}. Runs off the main
     * thread; switches Settings.GLIDE_RESCORE back off when done.
     */
    static void rescore(Context ctx) {
        if (rescoring || MozkeyBridge.traceDir() == null) return;
        rescoring = true;
        new Thread(() -> {
            int n = 0;
            try {
                File dir = MozkeyBridge.traceDir();
                new File(dir, "glide_costs.jsonl").delete();
                new File(dir, "glide_pairs.jsonl").delete();
                java.util.Map<Integer, List<String>> readingsById = new java.util.HashMap<>();
                java.io.BufferedReader in = new java.io.BufferedReader(new java.io.InputStreamReader(
                    new java.io.FileInputStream(new File(dir, "glide_eval.jsonl")),
                    java.nio.charset.StandardCharsets.UTF_8));
                String line;
                while ((line = in.readLine()) != null) {
                    JSONObject g;
                    try {
                        g = new JSONObject(line);
                    } catch (Exception e) {
                        continue;
                    }
                    if ("joint".equals(g.optString("type"))) {
                        rescorePair(g, readingsById);
                        continue;
                    }
                    if (!"glide".equals(g.optString("type"))) continue;
                    String context = g.optString("context", "");
                    JSONArray top = g.optJSONArray("top");
                    List<String> readings = new ArrayList<>();
                    for (int i = 0; top != null && i < top.length(); i++) {
                        String r = top.getString(i);
                        int tab = r.indexOf('\t');
                        readings.add(tab < 0 ? r : r.substring(0, tab));
                    }
                    readingsById.put(g.getInt("id"), readings);
                    long t0 = System.nanoTime();
                    String costs = MozkeyBridge.readingCosts(context, readings);
                    JSONObject o = new JSONObject();
                    o.put("id", g.getInt("id"));
                    o.put("context", context);
                    o.put("ms", (System.nanoTime() - t0) / 1000000);
                    JSONArray c = new JSONArray();
                    for (String l : costs.split("\n", -1)) if (!l.isEmpty()) c.put(l);
                    o.put("costs", c);
                    write(o, "glide_costs.jsonl");
                    n++;
                }
                in.close();
            } catch (Exception e) {
                MozkeyBridge.trace("rescore failed: " + e);
            }
            MozkeyBridge.trace("rescore done: " + n);
            rescoring = false;
            Settings.prefs(ctx).edit().putBoolean(Settings.GLIDE_RESCORE, false).apply();
        }, "glide-rescore").start();
    }

    /**
     * A joint record: Mozc's cost of every pairing of the previous glide's readings (and the small
     * tsu variants of what it typed) with the next glide's, in glide_pairs.jsonl: rows
     * "prev TAB next TAB variant(0/1) TAB cost line".
     */
    private static void rescorePair(JSONObject j, java.util.Map<Integer, List<String>> readingsById)
            throws org.json.JSONException {
        List<String> prev = readingsById.get(j.getInt("prev"));
        List<String> next = readingsById.get(j.getInt("next"));
        if (prev == null || next == null) return;
        List<String> ps = new ArrayList<>(prev);
        List<Boolean> variant = new ArrayList<>();
        for (int i = 0; i < ps.size(); i++) variant.add(false);
        for (String v : Glide.sokuonVariants(j.getString("prev_before"))) {
            if (!ps.contains(v)) {
                ps.add(v);
                variant.add(true);
            }
        }
        List<String> combos = new ArrayList<>();
        for (String p : ps) for (String n : next) combos.add(p + n);
        String[] lines = MozkeyBridge.readingCosts(j.getString("context"), combos).split("\n");
        JSONObject o = new JSONObject();
        o.put("prev", j.getInt("prev"));
        o.put("next", j.getInt("next"));
        o.put("context", j.getString("context"));
        JSONArray rows = new JSONArray();
        int k = 0;
        for (int a = 0; a < ps.size(); a++) {
            for (String n : next) {
                k++;
                rows.put(ps.get(a) + "\t" + n + "\t" + (variant.get(a) ? 1 : 0) + "\t"
                    + (k < lines.length ? lines[k] : "-1"));
            }
        }
        o.put("rows", rows);
        write(o, "glide_pairs.jsonl");
    }

    // ------------------------------------------------------------------ prompt mode

    static boolean promptMode(Context ctx) {
        return on() && Settings.bool(ctx, Settings.GLIDE_EVAL, false);
    }

    /** The prompt to glide now, as "category:reading". */
    static String prompt(Context ctx) {
        if (pairMode(ctx)) {
            int j = Settings.integer(ctx, Settings.GLIDE_EVAL_PAIR_INDEX, 0);
            return PAIRS[Math.floorMod(j * 7, PAIRS.length)];
        }
        int i = Settings.integer(ctx, Settings.GLIDE_EVAL_INDEX, 0);
        return PROMPTS[Math.floorMod(i * 37, PROMPTS.length)];  // a fixed shuffle (37 is prime to the count)
    }

    static int promptNumber(Context ctx) {
        if (pairMode(ctx)) return Settings.integer(ctx, Settings.GLIDE_EVAL_PAIR_INDEX, 0) % PAIRS.length + 1;
        return Settings.integer(ctx, Settings.GLIDE_EVAL_INDEX, 0) % PROMPTS.length + 1;
    }

    static int promptCount(Context ctx) {
        return pairMode(ctx) ? PAIRS.length : PROMPTS.length;
    }

    /** Two-part prompts ("pair:first|second"; Settings.GLIDE_EVAL_PAIRS). */
    static boolean pairMode(Context ctx) {
        return promptMode(ctx) && Settings.bool(ctx, Settings.GLIDE_EVAL_PAIRS, false);
    }

    static String[] pairParts(String prompt) {
        String p = prompt.substring(prompt.indexOf(':') + 1);
        int bar = p.indexOf('|');
        return bar < 0 ? new String[] {p, ""} : new String[] {p.substring(0, bar), p.substring(bar + 1)};
    }

    static void nextPrompt(Context ctx) {
        if (pairMode(ctx)) {
            int j = Settings.integer(ctx, Settings.GLIDE_EVAL_PAIR_INDEX, 0);
            Settings.prefs(ctx).edit().putString(Settings.GLIDE_EVAL_PAIR_INDEX, Integer.toString(j + 1)).apply();
            return;
        }
        int i = Settings.integer(ctx, Settings.GLIDE_EVAL_INDEX, 0);
        Settings.prefs(ctx).edit().putString(Settings.GLIDE_EVAL_INDEX, Integer.toString(i + 1)).apply();
    }

    /**
     * Readings to glide, by what tends to go wrong: small tsu, the close u/i/o keys, long vowels,
     * ん, contracted sounds, doubled vowels, particles, phrases and longer phrases.
     */
    /**
     * Two glides in a row: the second can show what the first meant (small tsu dropped or added,
     * words that read alike); the last ten check that the pairing does not break good readings.
     */
    static final String[] PAIRS = {
        "pair:さっき|きがついた", "pair:きって|をはる", "pair:いった|ことがある", "pair:みっつ|ください",
        "pair:せっけん|であらう", "pair:まって|いてね", "pair:かった|ばかり", "pair:もっと|たべたい",
        "pair:ずっと|まってた", "pair:やっぱり|やめる", "pair:はっきり|いって", "pair:にっき|をかく",
        "pair:きっぷ|をかう", "pair:ちょっと|まって", "pair:がっこう|にいく", "pair:いっしょ|にいく",
        "pair:ほっと|した", "pair:ざっし|をよむ", "pair:よっつ|ある", "pair:しゅっぱつ|のじかん",
        "pair:ゆうき|をだす", "pair:こおり|がとける", "pair:きょう|はさむい", "pair:ねこ|がすき",
        "pair:おおきい|いえ", "pair:すし|をたべる", "pair:はし|をわたる", "pair:あめ|がふる",
        "pair:とおい|ところ", "pair:さき|にいく", "pair:きて|ください",
    };

    static final String[] PROMPTS = {
        // sokuon
        "sokuon:きって", "sokuon:まって", "sokuon:ちょっと", "sokuon:がっこう", "sokuon:いっしょ",
        "sokuon:ざっし", "sokuon:きっぷ", "sokuon:もっと", "sokuon:やっぱり", "sokuon:けっこう",
        "sokuon:はっきり", "sokuon:さっき", "sokuon:ずっと", "sokuon:ほっと", "sokuon:せっけん",
        "sokuon:にっき", "sokuon:みっつ", "sokuon:よっつ", "sokuon:ろっぽん", "sokuon:はっぴょう",
        "sokuon:しゅっぱつ", "sokuon:けっせき", "sokuon:いったい", "sokuon:かった", "sokuon:いった",
        // u / i / o
        "uio:きょう", "uio:こう", "uio:きゅう", "uio:こい", "uio:しゅうい", "uio:おもい",
        "uio:いう", "uio:おおい", "uio:ゆうき", "uio:ひこうき", "uio:きおく", "uio:こおり",
        "uio:よう", "uio:よい", "uio:ゆい", "uio:いおう", "uio:とおい", "uio:うおう",
        "uio:りょこう", "uio:じゅぎょう",
        // long vowel mark
        "choon:らーめん", "choon:こーひー", "choon:けーき", "choon:ぱーてぃー", "choon:すーぱー",
        "choon:めーる", "choon:かーど", "choon:びーる", "choon:たくしー", "choon:えれべーたー",
        "choon:さーびす", "choon:ゆーざー", "choon:きーぼーど", "choon:こんぴゅーたー", "choon:にゅーす",
        // hatsuon
        "hatsuon:ほん", "hatsuon:にほん", "hatsuon:せんせい", "hatsuon:げんき", "hatsuon:てんき",
        "hatsuon:しんぶん", "hatsuon:きんようび", "hatsuon:かんたん", "hatsuon:れんしゅう", "hatsuon:ほんや",
        "hatsuon:きんえん", "hatsuon:げんいん", "hatsuon:たんい", "hatsuon:こんや", "hatsuon:ぜんいん",
        // contracted sounds
        "youon:きゃく", "youon:しゃしん", "youon:ちゃわん", "youon:にゅうがく", "youon:ひゃく",
        "youon:みょうじ", "youon:りょうり", "youon:ぎゅうにゅう", "youon:じゃま", "youon:びょういん",
        "youon:しょうらい", "youon:ちゅうい", "youon:きょうしつ", "youon:しゅくだい", "youon:じょうず",
        // doubled vowels
        "vowels:ゆううつ", "vowels:おおきい", "vowels:おかあさん", "vowels:おにいさん", "vowels:おばあさん",
        "vowels:ええ", "vowels:いいえ", "vowels:すうじ", "vowels:くうき", "vowels:ふうけい",
        "vowels:せいかつ", "vowels:えいが", "vowels:とうきょう", "vowels:おおさか", "vowels:こおろぎ",
        // common words
        "word:わたし", "word:あなた", "word:ともだち", "word:しごと", "word:かいしゃ",
        "word:でんしゃ", "word:じかん", "word:あした", "word:きのう", "word:いま",
        "word:たべもの", "word:のみもの", "word:やすみ", "word:ありがとう", "word:おねがい",
        "word:すみません", "word:だいじょうぶ", "word:たのしい", "word:むずかしい", "word:うれしい",
        "word:かわいい", "word:おいしい", "word:あたらしい", "word:ちいさい", "word:はやく",
        // particles with a word
        "particle:わたしは", "particle:ほんを", "particle:がっこうに", "particle:えきで", "particle:ともだちと",
        "particle:いえから", "particle:あしたまで", "particle:ねこが", "particle:これも", "particle:きょうは",
        "particle:でんしゃで", "particle:かいしゃに", "particle:みずを", "particle:それは", "particle:あめが",
        // phrases
        "phrase:ちょっとまって", "phrase:おはようございます", "phrase:よろしくおねがいします", "phrase:おつかれさまです",
        "phrase:いまからいく", "phrase:あとでれんらくする", "phrase:きょうはいいてんき", "phrase:なにしてるの",
        "phrase:どこにいるの", "phrase:もうすぐつく", "phrase:わかりました", "phrase:しょうしょうおまちください",
        "phrase:ありがとうございました", "phrase:たのしみにしてる", "phrase:ごはんたべた",
        "phrase:でんわしてもいい", "phrase:じかんがない", "phrase:きをつけてね", "phrase:おやすみなさい",
        "phrase:またあした",
        // longer phrases
        "long:わたしのなまえはたかはしです", "long:あしたのかいぎはじゅうじからです", "long:えきのまえでまっています",
        "long:しゅくだいがおわらない", "long:らいしゅうのよていをおしえて", "long:きょうはさむいのでこーとをきる",
        "long:でんしゃがおくれています", "long:ひるごはんはなにがいい", "long:しょるいをおくりました",
        "long:ごごからあめがふるらしい",
    };
}
