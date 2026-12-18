package app.tikkamasalla.stremio.subs;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java subtitle conversion for "Load subtitles from device" (no Android API, host-testable).
 * Decodes the bytes (BOM, strict UTF-8, UTF-16 without BOM, CP949, windows-1252), detects the format
 * and returns UTF-8 text tracks: SRT and VTT stay as they are, ASS/SSA stay ASS, SAMI (.smi) becomes
 * one SRT per language class.
 */
public final class SubConvert {
    private SubConvert() {}

    public static final String MIME_SRT = "application/x-subrip";
    public static final String MIME_ASS = "text/x-ssa";
    public static final String MIME_VTT = "text/vtt";

    /** One converted subtitle track. */
    public static final class Out {
        public final String text;
        public final String ext;
        public final String mime;
        /** SAMI language class (KRCC, ENCC...) when the file had several, else null. */
        public final String variant;

        Out(String text, String ext, String mime, String variant) {
            this.text = text;
            this.ext = ext;
            this.mime = mime;
            this.variant = variant;
        }
    }

    // ---------------------------------------------------------------- decoding

    /** Decodes subtitle bytes to text; never throws. The second element is the charset name used. */
    public static String[] decode(byte[] b) {
        int n = b.length;
        if (n >= 3 && (b[0] & 0xff) == 0xEF && (b[1] & 0xff) == 0xBB && (b[2] & 0xff) == 0xBF) {
            return new String[] {new String(b, 3, n - 3, Charset.forName("UTF-8")), "UTF-8"};
        }
        if (n >= 2 && (b[0] & 0xff) == 0xFF && (b[1] & 0xff) == 0xFE) {
            return new String[] {new String(b, 2, n - 2, Charset.forName("UTF-16LE")), "UTF-16LE"};
        }
        if (n >= 2 && (b[0] & 0xff) == 0xFE && (b[1] & 0xff) == 0xFF) {
            return new String[] {new String(b, 2, n - 2, Charset.forName("UTF-16BE")), "UTF-16BE"};
        }
        // UTF-16 without BOM: many zero bytes at odd (LE) or even (BE) positions.
        int sample = Math.min(n, 4000), zOdd = 0, zEven = 0;
        for (int i = 0; i < sample; i++) {
            if (b[i] == 0) {
                if ((i & 1) == 1) zOdd++; else zEven++;
            }
        }
        if (sample >= 8 && zOdd > sample / 4 && zEven < sample / 40) {
            return new String[] {new String(b, Charset.forName("UTF-16LE")), "UTF-16LE"};
        }
        if (sample >= 8 && zEven > sample / 4 && zOdd < sample / 40) {
            return new String[] {new String(b, Charset.forName("UTF-16BE")), "UTF-16BE"};
        }
        String s = strict(b, "UTF-8");
        if (s != null) return new String[] {s, "UTF-8"};
        for (String cs : new String[] {"MS949", "windows-949", "x-windows-949", "cp949", "ks_c_5601-1987", "EUC-KR"}) {
            s = strict(b, cs);
            if (s != null) return new String[] {s, cs};
        }
        try {
            return new String[] {new String(b, Charset.forName("windows-1252")), "windows-1252"};
        } catch (RuntimeException e) {
            return new String[] {new String(b, Charset.forName("ISO-8859-1")), "ISO-8859-1"};
        }
    }

    private static String strict(byte[] b, String charset) {
        try {
            CharsetDecoder d = Charset.forName(charset).newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
            return d.decode(ByteBuffer.wrap(b)).toString();
        } catch (CharacterCodingException | RuntimeException e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- detection

    public static final String SRT = "srt", ASS = "ass", VTT = "vtt", SMI = "smi";

    /** Format from the file name, falling back to the content. Null when unsupported. */
    public static String detect(String fileName, String text) {
        String name = fileName == null ? "" : fileName.toLowerCase(Locale.ROOT);
        String head = text.length() > 4000 ? text.substring(0, 4000) : text;
        String lower = head.toLowerCase(Locale.ROOT);
        if (name.endsWith(".smi") || name.endsWith(".sami")) return SMI;
        if (name.endsWith(".ass") || name.endsWith(".ssa")) return ASS;
        if (name.endsWith(".vtt")) return VTT;
        if (name.endsWith(".srt")) return SRT;
        if (lower.contains("<sami") || lower.contains("<sync")) return SMI;
        if (lower.contains("[script info]") || lower.contains("[events]")) return ASS;
        if (lower.trim().startsWith("webvtt")) return VTT;
        if (head.contains("-->")) return SRT;
        return null;
    }

    /** Converts decoded text; returns an empty list when nothing usable was found. */
    public static List<Out> convert(String fileName, String text) {
        List<Out> out = new ArrayList<>();
        if (text.length() > 0 && text.charAt(0) == '\uFEFF') text = text.substring(1);
        String fmt = detect(fileName, text);
        if (fmt == null) return out;
        String norm = text.replace("\r\n", "\n").replace('\r', '\n');
        switch (fmt) {
            case SRT:
                if (norm.contains("-->")) out.add(new Out(norm, "srt", MIME_SRT, null));
                break;
            case VTT:
                out.add(new Out(norm, "vtt", MIME_VTT, null));
                break;
            case ASS:
                if (norm.toLowerCase(Locale.ROOT).contains("dialogue:")) out.add(new Out(norm, "ass", MIME_ASS, null));
                break;
            case SMI:
                Map<String, String> tracks = smiToSrt(norm);
                boolean several = tracks.size() > 1;
                for (Map.Entry<String, String> e : tracks.entrySet()) {
                    out.add(new Out(e.getValue(), "srt", MIME_SRT, several ? e.getKey() : null));
                }
                break;
            default:
                break;
        }
        return out;
    }

    // ---------------------------------------------------------------- SAMI

    private static final Pattern SYNC = Pattern.compile("<sync\\b[^>]*?\\bstart\\s*=\\s*[\"']?\\s*(-?\\d+)[^>]*>",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern P_TAG = Pattern.compile("<p\\b([^>]*)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern CLASS_ATTR = Pattern.compile("class\\s*=\\s*[\"']?([A-Za-z0-9_-]+)",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern BR = Pattern.compile("<br\\s*/?>", Pattern.CASE_INSENSITIVE);
    private static final Pattern ANY_TAG = Pattern.compile("<(/?)([a-zA-Z]+)([^>]*)>");
    private static final Pattern COLOR = Pattern.compile("color\\s*=\\s*[\"']?(#?[0-9A-Za-z]+)",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern END_BODY = Pattern.compile("</body\\s*>|</sami\\s*>", Pattern.CASE_INSENSITIVE);

    private static final class Cue {
        final long start;
        final String text;

        Cue(long start, String text) {
            this.start = start;
            this.text = text;
        }
    }

    /** SAMI to SRT, one entry per &lt;P Class&gt; (insertion order = first appearance). */
    public static Map<String, String> smiToSrt(String smi) {
        Map<String, List<Cue>> byClass = new LinkedHashMap<>();
        Matcher m = SYNC.matcher(smi);
        List<int[]> spans = new ArrayList<>();
        List<Long> starts = new ArrayList<>();
        while (m.find()) {
            spans.add(new int[] {m.start(), m.end()});
            starts.add(Long.parseLong(m.group(1)));
        }
        Matcher endBody = END_BODY.matcher(smi);
        int bodyEnd = smi.length();
        if (!spans.isEmpty() && endBody.find(spans.get(spans.size() - 1)[1])) bodyEnd = endBody.start();
        for (int i = 0; i < spans.size(); i++) {
            int from = spans.get(i)[1];
            int to = i + 1 < spans.size() ? spans.get(i + 1)[0] : bodyEnd;
            String block = smi.substring(from, Math.max(from, to));
            long start = starts.get(i);
            Matcher p = P_TAG.matcher(block);
            List<int[]> ps = new ArrayList<>();
            List<String> cls = new ArrayList<>();
            while (p.find()) {
                ps.add(new int[] {p.start(), p.end()});
                Matcher c = CLASS_ATTR.matcher(p.group(1));
                cls.add(c.find() ? c.group(1).toUpperCase(Locale.ROOT) : "DEFAULT");
            }
            if (ps.isEmpty()) {
                add(byClass, "DEFAULT", new Cue(start, cleanText(block)));
                continue;
            }
            for (int j = 0; j < ps.size(); j++) {
                int a = ps.get(j)[1];
                int b = j + 1 < ps.size() ? ps.get(j + 1)[0] : block.length();
                add(byClass, cls.get(j), new Cue(start, cleanText(block.substring(a, b))));
            }
        }
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, List<Cue>> e : byClass.entrySet()) {
            String srt = cuesToSrt(e.getValue());
            if (!srt.isEmpty()) out.put(e.getKey(), srt);
        }
        return out;
    }

    private static void add(Map<String, List<Cue>> map, String cls, Cue cue) {
        List<Cue> list = map.get(cls);
        if (list == null) {
            list = new ArrayList<>();
            map.put(cls, list);
        }
        list.add(cue);
    }

    private static String cuesToSrt(List<Cue> cues) {
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (int i = 0; i < cues.size(); i++) {
            Cue c = cues.get(i);
            if (c.text.isEmpty()) continue;
            long end = -1;
            for (int k = i + 1; k < cues.size(); k++) {
                if (cues.get(k).start > c.start) {
                    end = cues.get(k).start;
                    break;
                }
            }
            if (end < 0) end = c.start + 4000;
            if (end - c.start > 15000 && i + 1 >= cues.size()) end = c.start + 4000;
            n++;
            sb.append(n).append('\n').append(ts(Math.max(0, c.start))).append(" --> ").append(ts(Math.max(0, end)))
                .append('\n').append(c.text).append("\n\n");
        }
        return sb.toString();
    }

    static String ts(long ms) {
        long h = ms / 3600000, mi = (ms / 60000) % 60, s = (ms / 1000) % 60, f = ms % 1000;
        return String.format(Locale.ROOT, "%02d:%02d:%02d,%03d", h, mi, s, f);
    }

    /** SAMI cue body to SRT text: br -> newline, keeps i/b/u/font color, drops other tags, decodes entities. */
    static String cleanText(String html) {
        String s = html.replace("\n", " ").replace("\t", " ");
        s = BR.matcher(s).replaceAll("\n");
        StringBuffer sb = new StringBuffer();
        Matcher t = ANY_TAG.matcher(s);
        int openFont = 0;
        while (t.find()) {
            String close = t.group(1), name = t.group(2).toLowerCase(Locale.ROOT), attrs = t.group(3);
            String rep = "";
            if (name.equals("i") || name.equals("b") || name.equals("u")) {
                rep = "<" + close + name + ">";
            } else if (name.equals("font")) {
                if (close.isEmpty()) {
                    Matcher c = COLOR.matcher(attrs);
                    if (c.find()) {
                        String col = c.group(1);
                        if (col.matches("[0-9A-Fa-f]{6}")) col = "#" + col;
                        rep = "<font color=\"" + col + "\">";
                        openFont++;
                    }
                } else if (openFont > 0) {
                    rep = "</font>";
                    openFont--;
                }
            }
            t.appendReplacement(sb, Matcher.quoteReplacement(rep));
        }
        t.appendTail(sb);
        for (; openFont > 0; openFont--) sb.append("</font>");
        s = entities(sb.toString());
        StringBuilder lines = new StringBuilder();
        for (String line : s.split("\n", -1)) {
            String l = line.replace('\u00A0', ' ').replaceAll(" {2,}", " ").trim();
            if (l.isEmpty() || l.replaceAll("</?(i|b|u|font)[^>]*>", "").trim().isEmpty()) continue;
            if (lines.length() > 0) lines.append('\n');
            lines.append(l);
        }
        return lines.toString();
    }

    private static final Pattern NUM_ENTITY = Pattern.compile("&#(x?)([0-9A-Fa-f]+);");

    static String entities(String s) {
        Matcher m = NUM_ENTITY.matcher(s);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            String rep;
            try {
                int cp = Integer.parseInt(m.group(2), m.group(1).isEmpty() ? 10 : 16);
                rep = new String(Character.toChars(cp));
            } catch (RuntimeException e) {
                rep = m.group();
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(rep));
        }
        m.appendTail(sb);
        return sb.toString().replaceAll("(?i)&nbsp;?", "\u00A0").replace("&lt;", "<").replace("&gt;", ">")
            .replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&");
    }

    /** Human label for a SAMI class name. */
    public static String classLabel(String cls) {
        if (cls == null) return null;
        String c = cls.toUpperCase(Locale.ROOT);
        if (c.startsWith("KR") || c.startsWith("KO")) return "Korean";
        if (c.startsWith("EN") || c.startsWith("US")) return "English";
        if (c.startsWith("JP") || c.startsWith("JA")) return "Japanese";
        if (c.startsWith("CN") || c.startsWith("ZH")) return "Chinese";
        return cls;
    }
}
