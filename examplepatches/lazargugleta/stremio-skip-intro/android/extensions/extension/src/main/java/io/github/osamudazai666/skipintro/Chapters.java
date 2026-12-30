package io.github.osamudazai666.skipintro;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.regex.Pattern;

/** Named Matroska chapters and the boundaries used to align TheIntroDB. */
final class Chapters {
    private static final int HEAD_BYTES = 512 * 1024;
    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final Pattern INTRO = Pattern.compile(
        "intro|op[0-9]*|opening(?: credits| theme| titles| sequence)?|title sequence|main titles|" +
        "vorspann|générique(?: de début)?|cabecera|créditos iniciales|sigla(?: iniziale)?|titoli di testa|abertura|créditos de abertura|" +
        "uvodna [šs]pica|уводна шпица|czołówka|заставка|начальные титры|" +
        "オープニング(?:テーマ)?|片[头頭]曲?|오프닝", FLAGS);
    private static final Pattern OUTRO = Pattern.compile(
        "outro|ed[0-9]*|ending(?: credits| theme)?|(?:end |closing )?credits|(?:end|closing) titles|" +
        "abspann|générique de fin|créditos finales|sigla finale|titoli di coda|créditos finais|encerramento|" +
        "odjavna [šs]pica|одјавна шпица|napisy końcowe|финальные титры|конечные титры|" +
        "エンディング(?:テーマ)?|片尾曲?|엔딩", FLAGS);
    private static final Pattern RECAP = Pattern.compile(
        "recap|previously|(?:previously on|last time on|bisher bei|précédemment dans|anteriormente en|anteriormente em)(?: .+)?|" +
        "was bisher geschah|précédemment|en el episodio anterior|en capítulos anteriores|nelle puntate precedenti|no episódio anterior|" +
        "u prethodnoj epizodi|у претходној епизоди|prethodno|претходно|w poprzednim odcinku|в предыдущих сериях|" +
        "前回のあらすじ|前情提要|지난 이야기", FLAGS);
    private static final Pattern PREVIEW = Pattern.compile(
        "preview|next (?:episode|time)(?: preview)?|next time on .+|" +
        "vorschau|in der nächsten folge|dans le prochain épisode|au prochain épisode|en el próximo episodio|nel prossimo episodio|no próximo episódio|" +
        "u sl(?:e|je)de[ćc]oj epizodi|у следећој епизоди|w następnym odcinku|в следующей серии|" +
        "次回予告|下集[预預]告|다음 이야기", FLAGS);
    private final TreeMap<Double, Chapter> chapters = new TreeMap<>();

    private static final class Chapter {
        double start = -1, end = -1;
        String title = "";
    }

    static Chapters fetch(String url) {
        if (url != null && (url.startsWith("https://") || url.startsWith("http://"))) {
            try {
                byte[] head = Http.head(url, HEAD_BYTES, 4000);
                if (head != null) return parse(head);
            } catch (Exception ignored) {
                // Some hosts reject ranges. Never log the private stream URL.
            }
        }
        return new Chapters();
    }

    static Chapters parse(byte[] b) {
        Chapters parsed = new Chapters();
        if (b.length > 4 && number(b, 0, 4) == 0x1a45dfa3L) parsed.walk(b, 0, b.length, null, 0);
        return parsed;
    }

    List<Double> starts() {
        return new ArrayList<>(chapters.keySet());
    }

    static String typeOf(String title) {
        String name = Normalizer.normalize(title, Normalizer.Form.NFKC).trim()
            .replaceAll("[\\s.…!:]+$", "").replaceAll("\\s+", " ");
        if (INTRO.matcher(name).matches()) return "intro";
        if (OUTRO.matcher(name).matches()) return "outro";
        if (RECAP.matcher(name).matches()) return "recap";
        if (PREVIEW.matcher(name).matches()) return "preview";
        return null;
    }

    List<Lookup.Segment> named(double duration) {
        List<Lookup.Segment> out = new ArrayList<>();
        for (Chapter c : chapters.values()) {
            String type = typeOf(c.title);
            if (type == null) continue;
            boolean credits = type.equals("outro");
            Double next = chapters.higherKey(c.start);
            double end = c.end >= 0 ? c.end : next != null ? next : (credits || type.equals("preview")) ? duration : -1;
            if (end > duration + 1 || end - c.start < 3 || end - c.start > (credits ? 900 : 180)) continue;
            out.add(new Lookup.Segment(type, c.start, Math.min(end, duration), "Chapter", 1));
        }
        return out;
    }

    private void walk(byte[] b, int pos, int end, Chapter chapter, int depth) {
        if (depth > 12) return;
        while (pos < end && chapters.size() < 2048) {
            int idLen = Integer.numberOfLeadingZeros(b[pos] & 0xff) - 23;
            if (idLen > 4 || pos + idLen >= end) return;
            long id = number(b, pos, idLen);
            pos += idLen;
            int sizeLen = Integer.numberOfLeadingZeros(b[pos] & 0xff) - 23;
            if (sizeLen > 8 || pos + sizeLen > end) return;
            long size = number(b, pos, sizeLen) & ((1L << (7 * sizeLen)) - 1);
            pos += sizeLen;
            if (id == 0x1f43b675L) return; // Cluster. Video data starts here.
            int next = (int) Math.min(end, pos + size);
            if (id == 0xb6L) { // ChapterAtom
                Chapter atom = new Chapter();
                walk(b, pos, next, atom, depth + 1);
                if (atom.start >= 0) chapters.putIfAbsent(atom.start, atom);
            } else if (id == 0x18538067L || id == 0x1043a770L || id == 0x45b9L || id == 0x80L) {
                walk(b, pos, next, chapter, depth + 1);
            } else if (chapter != null && size > 0 && pos + size <= end) {
                if (id == 0x91L && size <= 8) chapter.start = number(b, pos, (int) size) / 1e9;
                if (id == 0x92L && size <= 8) chapter.end = number(b, pos, (int) size) / 1e9;
                if (id == 0x85L && size <= 512 && chapter.title.isEmpty())
                    chapter.title = new String(b, pos, (int) size, StandardCharsets.UTF_8).trim();
            }
            pos = next;
        }
    }

    private static long number(byte[] b, int pos, int len) {
        long n = 0;
        for (int i = 0; i < len; i++) n = n << 8 | b[pos + i] & 0xff;
        return n;
    }

    /**
     * TheIntroDB times often describe the streaming release. Disc releases can open with a
     * "previously on" recap that the streaming release lacks, so everything after it is late.
     * The file's chapters reveal that: the first one is the recap, and the credits chapter comes
     * later than the listed credits by about the same amount. Nothing moves unless both agree.
     */
    static List<Lookup.Segment> align(List<Lookup.Segment> list, List<Double> chapters, double duration) {
        if (chapters.size() < 2) return list;
        List<Lookup.Segment> out = new ArrayList<>(list);

        double recap = chapters.get(1);
        Lookup.Segment credits = best(list, "outro", duration);
        if (recap >= 20 && recap <= 75 && credits != null && near(chapters, credits.start, 5) == null) {
            Double outroStart = near(chapters, credits.start + recap - 5, 6);
            if (outroStart != null) {
                for (int i = 0; i < out.size(); i++) {
                    Lookup.Segment s = out.get(i);
                    if (!s.isPlausible(duration)) continue;
                    double shift = 0;
                    if (s.isLate()) {
                        shift = outroStart - credits.start;
                    } else if (s.type.equals("intro") && near(chapters, s.end, 5) == null) {
                        Double end = near(chapters, s.end + recap - 5, 6);
                        if (end != null) shift = end - s.end;
                    }
                    double end = s.end >= duration - 3 ? s.end : s.end + shift;
                    out.set(i, new Lookup.Segment(s.type, s.start + shift, end, s.source, s.votes));
                }
            }
        }

        // An intro at the very start is sometimes filed as "credits". Use it when a chapter has the same length.
        // It also replaces a listed intro that no chapter confirms and that has no more votes: those times are for another release.
        Lookup.Segment intro = best(out, "intro", duration);
        if (intro == null || near(chapters, intro.end, 5) == null) {
            for (Lookup.Segment s : list) {
                if (!s.type.equals("outro") || s.start >= 1 || s.end < 30 || s.end > 150) continue;
                if (intro != null && intro.votes > s.votes) break;
                for (int i = 0; i < 2 && i + 1 < chapters.size(); i++) {
                    double from = chapters.get(i), to = chapters.get(i + 1);
                    if (Math.abs(to - from - s.end) > 6) continue;
                    out.removeIf((o) -> o.type.equals("intro"));
                    out.add(new Lookup.Segment("intro", from, to, s.source, s.votes));
                    break;
                }
                break;
            }
        }
        return out;
    }

    private static Lookup.Segment best(List<Lookup.Segment> list, String type, double duration) {
        Lookup.Segment best = null;
        for (Lookup.Segment s : list) {
            if (s.type.equals(type) && s.isPlausible(duration) && (best == null || s.votes > best.votes)) best = s;
        }
        return best;
    }

    private static Double near(List<Double> chapters, double t, double tolerance) {
        for (double c : chapters) if (Math.abs(c - t) <= tolerance) return c;
        return null;
    }
}
