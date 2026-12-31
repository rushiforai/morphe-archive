package e.e.a;

import com.google.re2j.Pattern;
import java.util.*;

/** Immutable, device-only match plan. Match during comment ingestion/refresh, never drawing. */
final class LocalNgRules268 {
    enum Kind { WORD, USER, COMMAND }
    enum Mode { CONTAINS, EXACT, REGEX }

    static final class Rule {
        final String id, source, video;
        final Kind kind;
        final Mode mode;
        final boolean enabled;
        final long expiresAt;
        final Pattern regex;

        Rule(String id, Kind kind, Mode mode, String source, String video,
             boolean enabled, long expiresAt) {
            this.id = Objects.requireNonNull(id);
            this.kind = Objects.requireNonNull(kind);
            this.mode = Objects.requireNonNull(mode);
            this.source = Objects.requireNonNull(source);
            this.video = video == null ? "" : video;
            if (id.isEmpty() || source.trim().isEmpty() || expiresAt < 0 ||
                    (kind != Kind.WORD && mode != Mode.EXACT) ||
                    (kind == Kind.COMMAND && containsSpace(source))) {
                throw new IllegalArgumentException("invalid NG rule");
            }
            // Limit expression complexity, not the number of registered rules. RE2/J
            // excludes back-references/lookaround and does not backtrack exponentially.
            if (mode == Mode.REGEX && source.length() > 512) {
                throw new IllegalArgumentException("regular expression too long");
            }
            try {
                this.regex = mode == Mode.REGEX ? Pattern.compile(source) : null;
            } catch (com.google.re2j.PatternSyntaxException e) {
                throw new IllegalArgumentException("unsupported or invalid regular expression", e);
            }
            this.enabled = enabled;
            this.expiresAt = expiresAt;
        }

        private static boolean containsSpace(String s) {
            for (int i = 0; i < s.length(); i++) {
                if (Character.isWhitespace(s.charAt(i))) return true;
            }
            return false;
        }
        boolean active(long now) { return enabled && (expiresAt == 0 || now < expiresAt); }
        List<Object> identity() { return Arrays.<Object>asList(kind, mode, source, video); }
    }

    private static final class Index {
        final Map<String, List<Rule>> words = new HashMap<>(), users = new HashMap<>(), commands = new HashMap<>();
        final List<Rule> text = new ArrayList<>();
        void add(Rule r) {
            if (r.kind == Kind.WORD && r.mode != Mode.EXACT) {
                text.add(r);
                return;
            }
            Map<String, List<Rule>> map = r.kind == Kind.WORD ? words : r.kind == Kind.USER ? users : commands;
            List<Rule> list = map.get(r.source);
            if (list == null) { list = new ArrayList<>(); map.put(r.source, list); }
            list.add(r);
        }
        void collect(long now, String body, String user, String[] mail, Set<String> out) {
            exact(words.get(body), now, out);
            exact(users.get(user), now, out);
            for (String cmd : mail) exact(commands.get(cmd), now, out);
            if (body == null) return;
            for (Rule r : text) {
                if (r.active(now) && (r.mode == Mode.CONTAINS ? body.contains(r.source) : r.regex.matcher(body).find())) {
                    out.add(r.id);
                }
            }
        }
        private static void exact(List<Rule> rules, long now, Set<String> out) {
            if (rules != null) for (Rule r : rules) if (r.active(now)) out.add(r.id);
        }
    }

    private static final java.util.regex.Pattern MAIL_SEPARATOR = java.util.regex.Pattern.compile("\\s+");
    private static final String[] NO_MAIL = new String[0];
    private final Index global = new Index();
    private final Map<String, Index> byVideo = new HashMap<>();
    private final boolean enabled;
    private final List<Rule> rules;

    LocalNgRules268(boolean enabled, Collection<Rule> source) {
        this.enabled = enabled;
        Set<String> ids = new HashSet<>();
        Set<List<Object>> keys = new HashSet<>();
        ArrayList<Rule> copy = new ArrayList<>();
        for (Rule r : source) {
            if (!ids.add(r.id) || !keys.add(r.identity())) throw new IllegalArgumentException("duplicate NG rule");
            copy.add(r);
            if (!r.enabled) continue;
            Index index = global;
            if (!r.video.isEmpty()) {
                index = byVideo.get(r.video);
                if (index == null) { index = new Index(); byVideo.put(r.video, index); }
            }
            index.add(r);
        }
        rules = Collections.unmodifiableList(copy);
    }

    List<Rule> rules() { return rules; }

    /** Unique rule IDs; counting/deduplication belongs to the batch owner, not the renderer. */
    Set<String> matches(String video, String body, String user, String commands, long now) {
        if (!enabled) return Collections.emptySet();
        Index local = byVideo.get(video);
        if (global.words.isEmpty() && global.users.isEmpty() && global.commands.isEmpty() && global.text.isEmpty() && local == null) return Collections.emptySet();
        boolean commandRules = !global.commands.isEmpty() || (local != null && !local.commands.isEmpty());
        String[] tokens = !commandRules || commands == null || commands.isEmpty() ? NO_MAIL : MAIL_SEPARATOR.split(commands.trim());
        LinkedHashSet<String> found = new LinkedHashSet<>();
        global.collect(now, body, user, tokens, found);
        if (local != null) local.collect(now, body, user, tokens, found);
        return found;
    }
}
