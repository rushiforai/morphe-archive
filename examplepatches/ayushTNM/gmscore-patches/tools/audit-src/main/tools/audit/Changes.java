package tools.audit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * The differences between the official APK and a patched one, as text a person can review: archive entries, XML
 * events, and each class, field and method token. It knows nothing about the patches. The reviewed text is
 * {@code inventory/changes.txt}; an edit, wanted or not, changes it.
 *
 * <p>Not listed: XML line numbers and string pool order, and whether a string load is const-string or its jumbo form,
 * extra bytes in the ZIP container, and the encoding details named in {@link DexModel}.
 * The resource table has its own exact check ({@link ResourceAudit#compareTables}).
 */
final class Changes {
    private static final String GONE = "?";
    private static final Pattern TARGET = Pattern.compile("->([0-9]+)\\b");
    private static final Pattern TRY = Pattern.compile("^try ([0-9]+)\\.\\.([0-9]+)");
    private static final Pattern DEBUG = Pattern.compile("@([0-9]+)\\b");

    private final List<String> lines = new ArrayList<>();

    private Changes() {
    }

    static List<String> of(ZipArchive in, ZipArchive out, Map<String, DexModel> before, Map<String, DexModel> after) {
        Changes c = new Changes();
        var names = new TreeSet<>(in.order);
        names.addAll(out.order);
        for (String name : names) {
            // ArchiveAudit checks the signature files and the native libraries a Manager may leave out.
            if (ArchiveAudit.DEX.matcher(name).matches() || name.startsWith("lib/") || name.startsWith("META-INF/") && !in.entries.containsKey(name)
                    || ArchiveAudit.V1_INPUT.contains(name)) continue;
            var a = in.entries.get(name);
            var b = out.entries.get(name);
            if (a == null || b == null) {
                c.lines.add("entry " + name + (a == null ? " added" : " removed"));
            } else if (!a.sha256().equals(b.sha256())) {
                c.lines.add("entry " + name + " changed");
                if (name.equals(ResourceAudit.MANIFEST) || name.endsWith(".xml")) {
                    c.plain(events(BinaryXml.read(name, a.data())), events(BinaryXml.read(name, b.data())));
                }
            }
            if (a != null && b != null && a.method() != b.method()) c.lines.add("entry " + name + " compression " + a.method() + " -> " + b.method());
        }
        for (String name : after.keySet()) {
            var a = before.get(name);
            String version = after.get(name).version;
            if (a == null || !a.version.equals(version)) c.lines.add("dex " + name + " version " + (a == null ? "none" : a.version) + " -> " + version);
        }
        c.classes(before, after);
        return c.lines;
    }

    private void classes(Map<String, DexModel> before, Map<String, DexModel> after) {
        Map<String, String> source = DexAudit.classes(before);
        Map<String, String> place = DexAudit.classes(after);
        var names = new TreeSet<>(source.keySet());
        names.addAll(place.keySet());
        names.stream().toList().parallelStream().map(cls -> {
            Changes c = new Changes();
            String from = source.get(cls);
            String to = place.get(cls);
            c.members(from == null ? Map.of() : before.get(from).normalize(cls).members(),
                    to == null ? Map.of() : after.get(to).normalize(cls).members());
            if (!c.lines.isEmpty() || !java.util.Objects.equals(from, to)) c.lines.add(0, "class " + cls + " " + from + " -> " + to);
            return c.lines;
        }).forEachOrdered(lines::addAll);
    }

    private void members(Map<String, Map<String, String>> before, Map<String, Map<String, String>> after) {
        var names = new TreeSet<>(before.keySet());
        names.addAll(after.keySet());
        for (String name : names) {
            var a = before.getOrDefault(name, Map.of());
            var b = after.getOrDefault(name, Map.of());
            if (a.equals(b)) continue;
            lines.add("  " + name + (a.isEmpty() ? " added" : b.isEmpty() ? " removed" : ""));
            member(a, b);
        }
    }

    /** Instructions are aligned first, so an insertion does not list every later jump, handler and debug position. */
    private void member(Map<String, String> before, Map<String, String> after) {
        List<String> a = code(before);
        List<String> b = code(after);
        int[] at = align(a.stream().map(Changes::shape).toList(), b.stream().map(Changes::shape).toList());
        int[] position = replaced(at);
        int next = 0;
        for (int i = 0; i <= a.size(); i++) {
            int end = i == a.size() ? b.size() : at[i];
            if (end < 0) {
                lines.add("    - " + i + ": " + a.get(i));
                continue;
            }
            for (; next < end; next++) lines.add("    + " + next + ": " + b.get(next));
            if (i == a.size()) break;
            next++;
            if (!moved(TARGET, a.get(i), position).equals(b.get(end))) {
                lines.add("    - " + i + ": " + a.get(i));
                lines.add("    + " + end + ": " + b.get(end));
            }
        }
        Map<String, String> x = rest(before, position);
        Map<String, String> y = rest(after, null);
        var debugBefore = new ArrayList<String>();
        var debugAfter = new ArrayList<String>();
        var keys = new TreeSet<>(x.keySet());
        keys.addAll(y.keySet());
        for (String key : keys) {
            String p = x.get(key);
            String q = y.get(key);
            if (key.startsWith("debug/") || java.util.Objects.equals(p, q)) continue;
            if (key.equals("members") && p != null && q != null) {
                plain(List.of(p.substring(1, p.length() - 1).split(", ")), List.of(q.substring(1, q.length() - 1).split(", ")));
                continue;
            }
            if (p != null) lines.add("    - " + key + " " + p);
            if (q != null) lines.add("    + " + key + " " + q);
        }
        for (int i = 0; x.containsKey("debug/" + i); i++) debugBefore.add(x.get("debug/" + i));
        for (int i = 0; y.containsKey("debug/" + i); i++) debugAfter.add(y.get("debug/" + i));
        plain(debugBefore, debugAfter);
    }

    private static List<String> code(Map<String, String> member) {
        var list = new ArrayList<String>();
        for (int i = 0; member.containsKey("insn/" + i); i++) list.add(member.get("insn/" + i));
        return list;
    }

    /** All other tokens, with positions of the input moved to the output ({@code at} is null for the output itself). */
    private static Map<String, String> rest(Map<String, String> member, int[] at) {
        var tokens = new TreeMap<String, String>();
        member.forEach((key, token) -> {
            if (key.startsWith("insn/") && key.indexOf('/', 5) < 0) return;
            String value = token;
            if (at != null && key.startsWith("try/")) value = moved(TARGET, tryRange(value, at), at);
            if (at != null && key.startsWith("debug/")) value = moved(DEBUG, value, at);
            tokens.put(key, value);
        });
        return tokens;
    }

    /** Where quoted text starts. It can look like a position, but it is not one. */
    private static int quote(String token) {
        int at = token.indexOf('"');
        return at < 0 ? token.length() : at;
    }

    private static String shape(String token) {
        int text = quote(token);
        return TARGET.matcher(token.substring(0, text)).replaceAll("->") + token.substring(text);
    }

    private static String tryRange(String token, int[] at) {
        var m = TRY.matcher(token);
        AuditFailure.require(m.find(), "changes/try", token);
        return "try " + position(m.group(1), at) + ".." + position(m.group(2), at) + token.substring(m.end());
    }

    private static String moved(Pattern pattern, String token, int[] at) {
        int text = quote(token);
        return pattern.matcher(token.substring(0, text)).replaceAll(m -> (m.group().charAt(0) == '@' ? "@" : "->") + position(m.group(1), at))
                + token.substring(text);
    }

    /** The output position of an input position. The last entry of {@code at} is the end of the method. */
    private static String position(String index, int[] at) {
        int i = Integer.parseInt(index);
        return i >= at.length || at[i] < 0 ? GONE : String.valueOf(at[i]);
    }

    private void plain(List<String> a, List<String> b) {
        int[] at = align(a, b);
        int next = 0;
        for (int i = 0; i <= a.size(); i++) {
            int end = at[i];
            if (end < 0) {
                lines.add("    - " + a.get(i));
                continue;
            }
            for (; next < end; next++) lines.add("    + " + b.get(next));
            next++;
        }
    }

    private static List<String> events(BinaryXml xml) {
        var list = new ArrayList<String>();
        for (var entry : xml.resourceMap) list.add("map " + entry.name() + " " + Long.toHexString(entry.id()));
        var spaces = new ArrayList<String>();
        for (var node : xml.nodes) {
            var s = new StringBuilder(node.describe());
            if (node.kind() == BinaryXml.END_NAMESPACE) {
                // The writer closes a run of namespaces in another order.
                spaces.add(s.toString());
                continue;
            }
            spaces.stream().sorted().forEach(list::add);
            spaces.clear();
            if (node.comment() != null) s.append(" comment ").append(DexModel.quote(node.comment()));
            if (node.text() != null) s.append(" text ").append(DexModel.quote(node.text()));
            if (node.attrs() != null) {
                s.append(" ").append(node.idIndex()).append("/").append(node.classIndex()).append("/").append(node.styleIndex());
                for (var a : node.attrs()) {
                    s.append(" ").append(a.key().replace("http://schemas.android.com/apk/res/android:", "android:")).append("=").append(a.value());
                    if (a.raw() != null && !a.raw().equals(a.string())) s.append(" raw ").append(DexModel.quote(a.raw()));
                    if (a.raw() == null && a.string() != null) s.append(" (typed only)");
                }
            }
            list.add(s.toString());
        }
        spaces.stream().sorted().forEach(list::add);
        return list;
    }

    /** A run of instructions replaced by one of the same length keeps its positions, for jumps, handlers and debug lines. */
    private static int[] replaced(int[] at) {
        int[] position = at.clone();
        for (int i = 0; i < at.length; i++) {
            if (at[i] >= 0) continue;
            int end = i;
            while (at[end] < 0) end++;
            int start = i == 0 ? 0 : at[i - 1] + 1;
            if (at[end] - start == end - i) for (int j = i; j < end; j++) position[j] = start + j - i;
            i = end;
        }
        return position;
    }

    /** For each item of {@code a} its partner in a longest common subsequence, or -1; then the length of {@code b}. */
    static int[] align(List<String> a, List<String> b) {
        int[] at = new int[a.size() + 1];
        Arrays.fill(at, -1);
        at[a.size()] = b.size();
        int head = 0;
        while (head < a.size() && head < b.size() && a.get(head).equals(b.get(head))) at[head] = head++;
        int x = a.size();
        int y = b.size();
        while (x > head && y > head && a.get(x - 1).equals(b.get(y - 1))) at[--x] = --y;
        int[][] best = new int[x - head + 1][y - head + 1];
        for (int i = x - head - 1; i >= 0; i--) {
            for (int j = y - head - 1; j >= 0; j--) {
                best[i][j] = a.get(head + i).equals(b.get(head + j)) ? best[i + 1][j + 1] + 1 : Math.max(best[i + 1][j], best[i][j + 1]);
            }
        }
        for (int i = 0, j = 0; i < x - head && j < y - head; ) {
            if (a.get(head + i).equals(b.get(head + j))) at[head + i++] = head + j++;
            else if (best[i + 1][j] >= best[i][j + 1]) i++;
            else j++;
        }
        return at;
    }

    /** The one difference without the accounts patch: the added method answers null at once. */
    static List<String> withoutAccounts(List<String> full) {
        String header = "  accountClient(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String; added";
        int at = full.indexOf(header);
        AuditFailure.require(at >= 0 && at == full.lastIndexOf(header), "changes/accounts", "no single " + header.strip());
        var trusted = "invoke-static {v1,v2} Lorg/microg/gms/auth/AuthManager;->trustedClient(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;";
        AuditFailure.require(full.subList(at + 1, at + 4).equals(List.of("    + 0: " + trusted, "    + 1: move-result-object v0", "    + 2: return-object v0")),
                "changes/accounts", "unexpected body " + full.subList(at + 1, at + 4));
        var base = new ArrayList<>(full.subList(0, at + 1));
        base.addAll(List.of("    + 0: const/4 v0 #0", "    + 1: return-object v0"));
        base.addAll(full.subList(at + 4, full.size()));
        int frame = at + 1;
        while (!base.get(frame).equals("    + frame ins=2 outs=2")) {
            frame++;
            AuditFailure.require(frame < base.size() && base.get(frame).startsWith("    "), "changes/accounts", "no frame");
        }
        base.set(frame, "    + frame ins=2 outs=0");
        return base;
    }

    /** The one difference with Huawei sign-in: two booleans at the end of the application in the manifest. */
    static List<String> withHuawei(List<String> full) {
        AuditFailure.require(full.get(0).equals("entry " + ResourceAudit.MANIFEST + " changed"), "changes/huawei", "the manifest is not first");
        int end = 1;
        while (full.get(end).startsWith("    ")) end++;
        String start = "    + start manifest/application/meta-data 0/0/0 android:name#1010003=s:org.microg.gms.settings.";
        String close = "    + end manifest/application/meta-data";
        var huawei = new ArrayList<>(full);
        huawei.addAll(end, List.of(
                start + "auth_include_android_id android:value#1010024=t12:00000000", close,
                start + "auth_strip_device_name android:value#1010024=t12:ffffffff", close));
        return huawei;
    }

    static void check(List<String> reviewed, List<String> actual) {
        if (reviewed.equals(actual)) return;
        int at = 0;
        while (at < reviewed.size() && at < actual.size() && reviewed.get(at).equals(actual.get(at))) at++;
        throw new AuditFailure("changes", "line " + (at + 1) + " is " + (at < actual.size() ? actual.get(at) : "missing")
                + ", reviewed " + (at < reviewed.size() ? reviewed.get(at) : "nothing"));
    }
}
