package app.yydarlinker.aicaptions;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Plain text at translation ingress only. Source quotes and subtitle styling stay untouched. */
public final class CaptionTranslationText {
    private CaptionTranslationText() {}

    public enum Origin {
        API, API_CACHE, AUX_ONLINE;

        private final AtomicLong changed = new AtomicLong();
        private final AtomicLong tags = new AtomicLong();
        private final AtomicLong entities = new AtomicLong();
        private final AtomicLong nested = new AtomicLong();
    }

    private static final Pattern TAG = Pattern.compile(
            "<(/?)(b|strong|i|em|u|s|strike|font|span|br)(?=\\s|/?>)"
                    + "(?:[^<>\"']|\"[^\"]*\"|'[^']*')*+>", Pattern.CASE_INSENSITIVE);
    private static final Pattern ENTITY = Pattern.compile(
            "&(lt|gt|amp|quot|apos|nbsp|#[0-9]{1,7}|#[xX][0-9a-fA-F]{1,6});");

    public static String normalize(String source, String text, Origin origin) {
        if (text.indexOf('<') < 0 && text.indexOf('&') < 0) return text;
        String decoded = decode(text, origin);
        String result = decoded;
        if (decoded.indexOf('<') >= 0) {
            Set<String> protectedNames = new HashSet<>();
            Matcher original = TAG.matcher(decode(source, null));
            while (original.find()) protectedNames.add(name(original));
            result = strip(decoded, protectedNames, paired(decoded), origin);
        }
        if (!result.equals(text)) origin.changed.incrementAndGet();
        return result;
    }

    private static String name(Matcher tag) {
        return tag.group(2).toLowerCase(Locale.ROOT);
    }

    // A model may be discussing HTML. Only discard balanced emphasis in its output.
    private static Set<Integer> paired(String text) {
        var open = new HashMap<String, ArrayDeque<Integer>>();
        Set<Integer> positions = new HashSet<>();
        Matcher tag = TAG.matcher(text);
        while (tag.find()) {
            var stack = open.computeIfAbsent(name(tag), ignored -> new ArrayDeque<>());
            if (tag.group(1).isEmpty()) stack.push(tag.start());
            else if (!stack.isEmpty()) {
                positions.add(stack.pop());
                positions.add(tag.start());
            }
        }
        return positions;
    }

    private static String strip(String text, Set<String> keep, Set<Integer> pairs, Origin origin) {
        Matcher tag = TAG.matcher(text);
        StringBuilder out = new StringBuilder();
        int end = 0, removed = 0;
        boolean boundary = false, closed = false;
        while (tag.find()) {
            String name = name(tag);
            boolean br = name.equals("br");
            if (keep.contains(name) || !br && !pairs.contains(tag.start())) continue;
            if (tag.start() > end) {
                append(out, text, end, tag.start(), boundary);
                boundary = closed = false;
            }
            boolean closing = !tag.group(1).isEmpty();
            boundary |= br || closed && !closing;
            closed |= closing;
            end = tag.end();
            removed++;
        }
        if (removed == 0) return text;
        append(out, text, end, text.length(), boundary);
        origin.tags.addAndGet(removed);
        return out.toString().trim();
    }

    private static void append(StringBuilder out, String text, int start, int end, boolean boundary) {
        if (start >= end) return;
        if (boundary && out.length() > 0 && word(out.codePointBefore(out.length()))
                && word(text.codePointAt(start))) out.append(' ');
        out.append(text, start, end);
    }

    private static boolean word(int cp) {
        return Character.isLetterOrDigit(cp) && !Character.isIdeographic(cp)
                && !(cp >= 0x3040 && cp <= 0x30ff);
    }

    private static String decode(String text, Origin origin) {
        if (text.indexOf('&') < 0) return text;
        // Cap work on pathological nesting. Never persist a partially decoded entity.
        String current = text;
        int[] counts = new int[2];
        for (int pass = 0; pass <= 4; pass++) {
            String next = decodeOnce(current, counts, pass);
            if (next == current) break;
            if (pass == 4) return text;
            current = next;
            if (current.indexOf('&') < 0) break;
        }
        if (origin != null && counts[0] > 0) {
            origin.entities.addAndGet(counts[0]);
            origin.nested.addAndGet(counts[1]);
        }
        return current;
    }

    private static String decodeOnce(String text, int[] counts, int pass) {
        Matcher entity = ENTITY.matcher(text);
        StringBuilder out = new StringBuilder();
        int end = 0;
        while (entity.find()) {
            String value = entity.group(1);
            int cp = switch (value) {
                case "lt" -> '<';
                case "gt" -> '>';
                case "amp" -> '&';
                case "quot" -> '"';
                case "apos" -> '\'';
                case "nbsp" -> ' ';
                default -> value.charAt(1) == 'x' || value.charAt(1) == 'X'
                        ? Integer.parseInt(value.substring(2), 16) : Integer.parseInt(value.substring(1));
            };
            if (!Character.isValidCodePoint(cp) || Character.isISOControl(cp)
                    || cp >= 0xd800 && cp <= 0xdfff) continue;
            out.append(text, end, entity.start()).appendCodePoint(cp == 160 ? ' ' : cp);
            counts[0]++;
            if (pass > 0) counts[1]++;
            end = entity.end();
        }
        return end == 0 ? text : out.append(text, end, text.length()).toString();
    }

    public static String diagnostics() {
        StringBuilder report = new StringBuilder();
        for (Origin origin : Origin.values()) {
            long changed = origin.changed.get();
            if (changed > 0) report.append("TRANSLATION_TEXT origin=").append(origin)
                    .append(" changed=").append(changed).append(" tags=").append(origin.tags.get())
                    .append(" entities=").append(origin.entities.get()).append(" nested=")
                    .append(origin.nested.get()).append('\n');
        }
        return report.toString();
    }

    public static void clearDiagnostics() {
        for (Origin origin : Origin.values()) {
            origin.changed.set(0);
            origin.tags.set(0);
            origin.entities.set(0);
            origin.nested.set(0);
        }
    }
}
