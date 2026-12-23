package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.iface.Method;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Prints.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** The removal allowlist and the mutation contracts the run is given. */
final class Contracts {
    /** Anything under here is the bundle's own code rather than the host's. */
    static final String OWN = "Lapp/morphe/";

    static final class RemovalAllowlist {
        final Set<String> methods = new TreeSet<>();
        final Set<String> dexEntries = new TreeSet<>();
    }

    static RemovalAllowlist readRemovalAllowlist(File file) throws Exception {
        if (!file.isFile()) throw new IllegalArgumentException("Removal allowlist not found: " + file);
        RemovalAllowlist allowlist = new RemovalAllowlist();
        int lineNumber = 0;
        for (String raw : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
            lineNumber++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            Set<String> target;
            String value;
            if (line.startsWith("method ")) {
                target = allowlist.methods;
                value = line.substring("method ".length()).trim();
            } else if (line.startsWith("dex ")) {
                target = allowlist.dexEntries;
                value = line.substring("dex ".length()).trim();
            } else {
                throw new IllegalArgumentException("Invalid removal allowlist line " + lineNumber
                        + ": expected method or dex");
            }
            if (value.isEmpty() || !target.add(value)) {
                throw new IllegalArgumentException("Invalid removal allowlist line " + lineNumber
                        + ": value is empty or duplicated");
            }
        }
        return allowlist;
    }

    /**
     * One rule about the whole APK.
     *
     * <ul>
     *   <li>"single-call &lt;method reference&gt; in &lt;caller method name&gt;": exactly one call
     *       site, there.
     *   <li>"first-call &lt;method reference&gt; on &lt;class&gt;": the method calls a method of
     *       &lt;class&gt; that takes no arguments before its first return or throw. A stub the
     *       patch filled does; one still answering its marker doesn't.
     *   <li>"first-call &lt;method reference&gt; on-type-named &lt;GraphQL type&gt;": the same, where
     *       the class is the one whose {@code getTypeName()} answers &lt;GraphQL type&gt; as a
     *       literal. For an accessor on a class Redex renames, which no contract can name, and
     *       exactly one class may answer the type.
     *   <li>"first-call &lt;method reference&gt; outside &lt;class prefix&gt;": the method calls a
     *       method of a class whose type doesn't start with &lt;class prefix&gt;, whatever it takes,
     *       before its first return or throw. For a stub the patch fills with a call to a method it
     *       found by what the method does, whose class is a Redex name and no model answering a type
     *       name. A stub still answering its marker makes no call, and one whose only call stays in
     *       the extension doesn't leave it.
     *   <li>"start-call &lt;method reference&gt; [in [static|instance] &lt;shape&gt;] holding
     *       &lt;string&gt; [&lt;string&gt; ...]": exactly one method outside the bundle's own code
     *       loads every one of the strings and has the shape, a descriptor such as
     *       {@code (Landroid/content/Context;*)Z} where * stands for any run of
     *       characters. That method calls the method reference, with nothing before the call but
     *       plain instructions (no other call, branch, switch, return or throw), and no other
     *       method loading the strings calls it.
     *   <li>"no-call &lt;method reference&gt; outside &lt;class prefix&gt;": no class but those whose
     *       type starts with &lt;class prefix&gt; calls it. For a call the patch sends to the
     *       extension everywhere, where the extension makes the real one and a call left anywhere
     *       else would undo what the patch is for.
     *   <li>"next-call &lt;method reference&gt; after &lt;method reference&gt; [in [static|instance]
     *       &lt;shape&gt;] holding &lt;string&gt; [&lt;string&gt; ...]": exactly one method outside the
     *       bundle's own code loads every one of the strings and has the shape, as for start-call.
     *       That method calls the first method once, no other host method calls it, and the
     *       instruction just before the call calls the second method, on the same first register.
     *       For a hook sent in place of one call of a known pair, so it can't drift onto another
     *       view, another call or another method holding the same strings.
     *   <li>"sole-call &lt;method reference&gt; replacing &lt;method reference&gt; [in [static|instance]
     *       &lt;shape&gt;] holding &lt;string&gt; [&lt;string&gt; ...]": exactly one method outside the
     *       bundle's own code loads every one of the strings and has the shape. It calls the first
     *       method once and the second not at all, no other host method calls the first, and that
     *       call reads the registers, in their order, that the clean build's one call to the
     *       second method there read. For a hook that takes one call's place: left out or left
     *       beside the call it stands in for, the call it replaces still happens, and on other
     *       registers the hook gets the wrong values. "tapping &lt;enum constant&gt;" after the shape
     *       also lets a method of the shape answer that hands either call, as its Function0, a new
     *       lambda whose invoke() reads the one enum constant built from that name, for a method
     *       whose strings a build strips; by strings or tap, exactly one method may answer.
     *   <li>"once-call &lt;method reference&gt; [in [static|instance] &lt;shape&gt;] holding &lt;string&gt;
     *       [&lt;string&gt; ...]": exactly one method outside the bundle's own code loads every one of
     *       the strings and has the shape, as for start-call. That method calls the method reference
     *       once, anywhere in its body, and no other host method calls it. For a hook that has to
     *       read what the method made first, so it can't come first, and follows no one call.
     *   <li>"with &lt;threads feature&gt; &lt;rule&gt;": a start-call, next-call, sole-call, once-call or
     *       first-call outside rule that holds only for a build with that feature in it. A patch a
     *       build may leave out writes its hook only when it's selected, so the rule is asked once
     *       the feature's own check has found it selected (or switched on, without a selection),
     *       and a build that leaves it out is held to the host as shipped by that check instead.
     * </ul>
     */
    /** The kind a first-call rule that names its class by GraphQL type is read into. */
    static final String TYPED_FIRST_CALL = "first-call-typed";
    /** The kind a first-call rule that asks only for a call leaving a class prefix is read into. */
    static final String OUTSIDE_FIRST_CALL = "first-call-outside";
    static final Set<String> THREADS_FEATURES = Set.of(
            "hideAds", "hideSuggestedUsers", "hideLiveChats", "sanitizeSharingLinks", "openLinksExternally", "skipBatchAlarm", "disableAnalytics", "restoreTrust",
            "returnRefresh", "disableVideoAutoplay", "pureBlack", "saveMedia", "filterComments", "settingsRow",
            "disableVideoLooping", "fixPushRegistration", "dontSaveRecentSearches", "hideTyping", "hideSeen", "stripPhotoMetadata", "holdToRepost",
            "hideNotificationPrompts", "filterFeedPosts", "hideReposts", "hideAiLabeledPosts", "hideMetaAi", "hideTrends", "hideActivitySuggestions", "hideShareSuggestions");
    /** The rules the contract file scopes to a feature with "with &lt;feature&gt;", by feature, read beside the others. */
    static final Map<String, List<Contract>> SCOPED_RULES = new TreeMap<>();

    static final class Contract {
        final String kind;
        final String callee;
        final String target;
        /** For a next-call rule, the call that has to come just before; null for the others. */
        final String after;
        /** For a sole-call rule, the call the callee stands in for; null for the others. */
        final String replaced;
        /** start-call, next-call, sole-call and once-call: the strings its method loads, every one of them. */
        final List<String> strings;
        /** The same rules: whether its method is static, or null when the rule doesn't say. */
        final Boolean isStatic;
        /** The same rules: its method's descriptor, "*" for any run of characters, or null. */
        final String shape;
        /**
         * A sole-call rule: the name of the enum constant the tap lambda its method builds reads, the
         * other way the rule may pick its method, or null.
         */
        final String tapping;

        Contract(String kind, String callee, String target) {
            this(kind, callee, target, null, null, List.of(), null, null, null);
        }

        Contract(String kind, String callee, String target, String after, String replaced, List<String> strings,
                Boolean isStatic, String shape, String tapping) {
            this.kind = kind;
            this.callee = callee;
            this.target = target;
            this.after = after;
            this.replaced = replaced;
            this.strings = strings;
            this.isStatic = isStatic;
            this.shape = shape;
            this.tapping = tapping;
        }

        /** Whether this rule picks its method by strings and a shape: start-call, next-call, sole-call and once-call. */
        boolean picks() {
            return kind.equals("start-call") || kind.equals("next-call") || kind.equals("sole-call")
                    || kind.equals("once-call");
        }

        /** How a rule that picks its method reads in the contract file, from its kind on. */
        String rule() {
            StringBuilder b = new StringBuilder(kind).append(' ').append(callee);
            if (after != null) b.append(" after ").append(after);
            if (replaced != null) b.append(" replacing ").append(replaced);
            if (shape != null) {
                b.append(" in ");
                if (isStatic != null) b.append(isStatic ? "static " : "instance ");
                b.append(shape);
            }
            if (tapping != null) b.append(" tapping ").append(tapping);
            return b.append(" holding ").append(String.join(" ", strings)).toString();
        }

        /** Whether [m] has this rule's shape: its static flag and its descriptor. */
        boolean hasShape(Method m) {
            if (isStatic != null && AccessFlags.STATIC.isSet(m.getAccessFlags()) != isStatic) return false;
            if (shape == null) return true;
            StringBuilder descriptor = new StringBuilder("(");
            for (CharSequence p : m.getParameterTypes()) descriptor.append(p);
            descriptor.append(')').append(m.getReturnType());
            String[] pieces = shape.split("\\*", -1);
            StringBuilder pattern = new StringBuilder();
            for (int k = 0; k < pieces.length; k++) {
                if (k > 0) pattern.append(".*");
                pattern.append(java.util.regex.Pattern.quote(pieces[k]));
            }
            return descriptor.toString().matches(pattern.toString());
        }
    }

    /** How each rule that picks its method by strings and a shape is written, for the message a bad line gets. */
    static final Map<String, String> PICKED_FORMS = Map.of(
            "start-call", "start-call <method reference>",
            "next-call", "next-call <method reference> after <method reference>",
            "sole-call", "sole-call <method reference> replacing <method reference>",
            "once-call", "once-call <method reference>");

    /**
     * A start-call, next-call, sole-call or once-call line: its method reference, the next-call's
     * "after &lt;method reference&gt;" or the sole-call's "replacing &lt;method reference&gt;", then "[in
     * [static|instance] &lt;shape&gt;] holding &lt;string&gt; [&lt;string&gt; ...]". Null when it isn't one.
     */
    static Contract readPicked(String[] parts) {
        String kind = parts[0];
        if (parts.length < 2 || !parts[1].contains("->")) return null;
        int at = 2;
        String after = null;
        String replaced = null;
        if (kind.equals("next-call") || kind.equals("sole-call")) {
            String word = kind.equals("next-call") ? "after" : "replacing";
            if (parts.length < 4 || !parts[2].equals(word) || !parts[3].contains("->")) return null;
            if (kind.equals("next-call")) after = parts[3];
            else replaced = parts[3];
            at = 4;
        }
        Boolean isStatic = null;
        String shape = null;
        if (at < parts.length && parts[at].equals("in")) {
            at++;
            if (at < parts.length && (parts[at].equals("static") || parts[at].equals("instance"))) {
                isStatic = parts[at].equals("static");
                at++;
            }
            if (at >= parts.length || !parts[at].startsWith("(") || parts[at].indexOf(')') < 1) return null;
            shape = parts[at++];
        }
        String tapping = null;
        if (kind.equals("sole-call") && at < parts.length && parts[at].equals("tapping")) {
            if (shape == null || at + 1 >= parts.length || !parts[at + 1].matches("[A-Za-z_][A-Za-z0-9_]*")) return null;
            tapping = parts[at + 1];
            at += 2;
        }
        if (at >= parts.length || !parts[at].equals("holding")) return null;
        // Quoted notes keep Compose's source-file suffix in one exact string.
        String remaining = String.join(" ", Arrays.asList(parts).subList(at + 1, parts.length));
        var tokens = java.util.regex.Pattern.compile("\"([^\"]+)\"|(\\S+)").matcher(remaining);
        List<String> strings = new ArrayList<>();
        int end = 0;
        while (tokens.find()) {
            if ((end > 0 && tokens.start() == end) || !remaining.substring(end, tokens.start()).isBlank()) return null;
            String value = tokens.group(1) == null ? tokens.group(2) : tokens.group(1);
            if (value.indexOf('"') >= 0) return null;
            strings.add(value);
            end = tokens.end();
        }
        if (end != remaining.length()) return null;
        if (strings.isEmpty() || new TreeSet<>(strings).size() != strings.size()) return null;
        return new Contract(kind, parts[1], String.join(" ", strings), after, replaced, strings, isStatic, shape, tapping);
    }

    static List<Contract> readContracts(File file) throws Exception {
        List<Contract> contracts = new ArrayList<>();
        SCOPED_RULES.clear();
        if (file == null) return contracts;
        if (!file.isFile()) throw new IllegalArgumentException("Contract file not found: " + file);
        int lineNumber = 0;
        for (String raw : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
            lineNumber++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split("\\s+");
            // A rule scoped to a feature is held apart from the others, and only asked of a build with the feature.
            String scope = null;
            if (parts[0].equals("with")) {
                if (parts.length < 4 || !THREADS_FEATURES.contains(parts[1]) || parts[1].equals("settingsRow")) {
                    throw new IllegalArgumentException("Invalid contract line " + lineNumber
                            + ": expected with <threads feature other than settingsRow> <rule>");
                }
                scope = parts[1];
                parts = Arrays.copyOfRange(parts, 2, parts.length);
            }
            if (scope == null && parts.length == 2 && parts[0].equals("threads-feature") && THREADS_FEATURES.contains(parts[1])) {
                contracts.add(new Contract(parts[0], parts[1], ""));
                continue;
            }
            String form = PICKED_FORMS.get(parts[0]);
            if (form != null) {
                Contract picked = readPicked(parts);
                if (picked == null || (scope != null && picked.tapping != null)) {
                    throw new IllegalArgumentException("Invalid contract line " + lineNumber + ": expected " + form
                            + " [in [static|instance] <(parameters)return>]"
                            + (parts[0].equals("sole-call") && scope == null ? " [tapping <enum constant>]" : "")
                            + " holding <string> [<string> ...]");
                }
                if (scope != null) SCOPED_RULES.computeIfAbsent(scope, k -> new ArrayList<>()).add(picked);
                else contracts.add(picked);
                continue;
            }
            if (scope != null) {
                if (parts.length != 4 || !parts[0].equals("first-call") || !parts[1].contains("->") || !parts[2].equals("outside")
                        || !parts[3].startsWith("L") || !parts[3].endsWith("/")) {
                    throw new IllegalArgumentException("Invalid contract line " + lineNumber + ": a with rule is a start-call,"
                            + " next-call, sole-call, once-call or first-call <method reference> outside <package prefix ending in />");
                }
                SCOPED_RULES.computeIfAbsent(scope, k -> new ArrayList<>()).add(new Contract(OUTSIDE_FIRST_CALL, parts[1], parts[3]));
                continue;
            }
            boolean singleCall = parts.length == 4 && parts[0].equals("single-call") && parts[2].equals("in");
            boolean firstCall = parts.length == 4 && parts[0].equals("first-call") && parts[2].equals("on")
                    && parts[3].startsWith("L") && parts[3].endsWith(";");
            boolean firstCallTyped = parts.length == 4 && parts[0].equals("first-call")
                    && parts[2].equals("on-type-named") && parts[3].matches("[A-Za-z][A-Za-z0-9_]*");
            boolean firstCallOutside = parts.length == 4 && parts[0].equals("first-call") && parts[2].equals("outside")
                    && parts[3].startsWith("L") && parts[3].endsWith("/");
            boolean noCall = parts.length == 4 && parts[0].equals("no-call") && parts[2].equals("outside")
                    && parts[3].startsWith("L") && parts[3].endsWith("/");
            if ((!singleCall && !firstCall && !firstCallTyped && !firstCallOutside && !noCall)
                    || !parts[1].contains("->")) {
                throw new IllegalArgumentException("Invalid contract line " + lineNumber
                        + ": expected single-call <method reference> in <caller method name>,"
                        + " first-call <method reference> on <class>,"
                        + " first-call <method reference> on-type-named <GraphQL type>,"
                        + " first-call <method reference> outside <package prefix ending in />,"
                        + " no-call <method reference> outside <package prefix ending in />,"
                        + " or start-call <method reference>, next-call <method reference> after <method reference>,"
                        + " sole-call <method reference> replacing <method reference>"
                        + " or once-call <method reference>, each then"
                        + " [in [static|instance] <(parameters)return>] holding <string> [<string> ...]");
            }
            String kind = firstCallTyped ? TYPED_FIRST_CALL : firstCallOutside ? OUTSIDE_FIRST_CALL : parts[0];
            contracts.add(new Contract(kind, parts[1], parts[3]));
        }
        // A scoped rule is asked only by its feature's check, so a feature without one would never ask it.
        for (String feature : SCOPED_RULES.keySet()) {
            if (contracts.stream().noneMatch(c -> c.kind.equals("threads-feature") && c.callee.equals(feature))) {
                throw new IllegalArgumentException("Contract file: with " + feature + " rules, but no threads-feature " + feature + " line to ask them");
            }
        }
        return contracts;
    }
}
