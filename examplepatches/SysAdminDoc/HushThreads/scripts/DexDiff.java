import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.MultiDexContainer;
import com.android.tools.smali.dexlib2.iface.TryBlock;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Names every method a patched APK does not share with the clean one it was built from, and prints
 * the register evidence for each: how many registers the method declares, and every instruction the
 * two bodies do not have in common.
 *
 * <p>The point of it is the last line of the report. A patch that writes into a register the method
 * never declared assembles happily and only fails when a device verifies the class, so every
 * instruction that was not in the clean body is checked against the register count of the method it
 * landed in. Methods the patch adds outright, which is where a hand-written bridge lives and where
 * the registers are chosen rather than inherited, are checked the same way: every one of them, the
 * helpers a patch adds to one of the host app's own classes as well as the extension's. Every
 * instruction of every changed and added method is also held to its method's count in the structural
 * pass, the upper half of each wide value it reads or writes included, and one out of range is a
 * finding there rather than a register the later checks step over.
 *
 * <p>Three things this deliberately does not leave to chance:
 *
 * <ul>
 *   <li>A wide instruction names one register and occupies two, so a destination that sets a wide
 *       register counts as reaching one higher than it names. Missing that would let a
 *       {@code const-wide} one short of the ceiling read as safe.
 *   <li>The highest register travels with the rendered line rather than being read back out of the
 *       text, because a host app can hold string constants that look like register names (the
 *       Facebook sibling's held {@code v4190} and {@code v20200906}, and parsing the text flagged
 *       five of them).
 *   <li>Absence of evidence is a failure, not a pass. A run that finds no changed methods, or no
 *       added methods of the extension's own, is comparing the wrong pair of files and says so
 *       instead of reporting nothing wrong.
 * </ul>
 *
 * <p>Branch targets and try-block ranges are part of a body's identity here, so a change that only
 * moves a jump or widens an exception range still shows up as a changed method.
 *
 * <p>Every changed and added method is also held to the structural rules the Facebook sibling's
 * crash reports came from (FroggoMorphePatches issues 3, 16 and 21): a branch or switch case that
 * lands inside an instruction ("target dex pc is not at instruction start"), an invoke whose
 * registers don't match what the callee takes, a parameter register read as the wrong kind (the
 * static and wide off-by-one), a register the body wrote at the wrong width (a narrow const left
 * where a const-wide was, which the Facebook sibling's AMOLED sweep did on its 580), a move-result
 * cut off from its invoke, and a try range or handler off an instruction boundary. A contract file
 * adds rules about the whole APK, in the grammar below: a call with exactly one call site, a stub
 * that has to call out before it returns, a hook that has to come first in a method, right after
 * one call, in place of one call or once in it, and a call nobody outside the extension may make.
 * Each kind came from one of the Facebook sibling's patches: its feed guard had to have one call
 * site, in addNewEdgeToCollection, because two guards stacked on that method is what broke Froggo's
 * builds. A start-call, next-call, sole-call or once-call rule names its method by the strings it
 * loads, and a shape where strings alone don't tell it apart, and exactly one of the host app's
 * methods may answer that: five held "FeedRefreshTriggerController" on the Facebook sibling's 580,
 * so a rule naming that string alone passed a hook in any of them, and its logo rule named one
 * string and counted calls in any method holding it. The device verifier stays the authority;
 * these catch the known shapes without a phone. A threads-feature rule also checks the selected
 * patch's exact host mutations and generated helpers against the stock APK.
 *
 *   java -cp &lt;cli jar&gt; DexDiff.java &lt;cleanApk&gt; &lt;patchedApk&gt; &lt;reportFile&gt;
 *       &lt;removalAllowlist&gt; [&lt;contracts&gt;]
 */
public class DexDiff {

    /** Anything under here is the bundle's own code rather than the host's. */
    private static final String OWN = "Lapp/morphe/";

    private static final class RemovalAllowlist {
        final Set<String> methods = new TreeSet<>();
        final Set<String> dexEntries = new TreeSet<>();
    }

    private static RemovalAllowlist readRemovalAllowlist(File file) throws Exception {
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
    private static final String TYPED_FIRST_CALL = "first-call-typed";
    /** The kind a first-call rule that asks only for a call leaving a class prefix is read into. */
    private static final String OUTSIDE_FIRST_CALL = "first-call-outside";
    private static final Set<String> THREADS_FEATURES = Set.of(
            "hideAds", "hideSuggestedUsers", "hideLiveChats", "sanitizeSharingLinks", "openLinksExternally", "skipBatchAlarm", "disableAnalytics", "restoreTrust",
            "returnRefresh", "disableVideoAutoplay", "pureBlack", "saveMedia", "filterComments", "settingsRow",
            "disableVideoLooping", "fixPushRegistration", "dontSaveRecentSearches", "stripPhotoMetadata", "holdToRepost",
            "hideNotificationPrompts");
    /** The rules the contract file scopes to a feature with "with &lt;feature&gt;", by feature, read beside the others. */
    private static final Map<String, List<Contract>> SCOPED_RULES = new TreeMap<>();

    private static final class Contract {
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
    private static final Map<String, String> PICKED_FORMS = Map.of(
            "start-call", "start-call <method reference>",
            "next-call", "next-call <method reference> after <method reference>",
            "sole-call", "sole-call <method reference> replacing <method reference>",
            "once-call", "once-call <method reference>");

    /**
     * A start-call, next-call, sole-call or once-call line: its method reference, the next-call's
     * "after &lt;method reference&gt;" or the sole-call's "replacing &lt;method reference&gt;", then "[in
     * [static|instance] &lt;shape&gt;] holding &lt;string&gt; [&lt;string&gt; ...]". Null when it isn't one.
     */
    private static Contract readPicked(String[] parts) {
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

    private static List<Contract> readContracts(File file) throws Exception {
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

    /** Every instruction of a body with its code-unit address, and where the body ends. */
    private static final class Layout {
        final List<Instruction> instructions = new ArrayList<>();
        final List<Integer> addresses = new ArrayList<>();
        final Map<Integer, Instruction> byAddress = new HashMap<>();
        int size;

        Layout(MethodImplementation impl) {
            int address = 0;
            for (Instruction i : impl.getInstructions()) {
                instructions.add(i);
                addresses.add(address);
                byAddress.put(address, i);
                address += i.getCodeUnits();
            }
            size = address;
        }

        boolean isStart(int address) {
            return byAddress.containsKey(address);
        }
    }

    /** Registers a parameter of this type takes: two for long and double, one for anything else. */
    private static int slots(CharSequence type) {
        char c = type.charAt(0);
        return c == 'J' || c == 'D' ? 2 : 1;
    }

    /** The kind a value of this type has in a register: L object, W wide (low half), I narrow. */
    private static char kindOf(CharSequence type) {
        char c = type.charAt(0);
        if (c == 'J' || c == 'D') return 'W';
        if (c == 'L' || c == '[') return 'L';
        return 'I';
    }

    private static boolean isStaticInvoke(Opcode opcode) {
        return opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE;
    }

    /** The invoke kinds whose registers are the callee's receiver and parameters, in order. */
    private static boolean isPlainInvoke(Opcode opcode) {
        switch (opcode) {
            case INVOKE_VIRTUAL: case INVOKE_SUPER: case INVOKE_DIRECT: case INVOKE_STATIC:
            case INVOKE_INTERFACE: case INVOKE_VIRTUAL_RANGE: case INVOKE_SUPER_RANGE:
            case INVOKE_DIRECT_RANGE: case INVOKE_STATIC_RANGE: case INVOKE_INTERFACE_RANGE:
                return true;
            default:
                return false;
        }
    }

    /** The registers an invoke passes, in argument order. */
    private static int[] invokeRegisters(Instruction i) {
        if (i instanceof RegisterRangeInstruction) {
            RegisterRangeInstruction r = (RegisterRangeInstruction) i;
            int[] regs = new int[r.getRegisterCount()];
            for (int k = 0; k < regs.length; k++) regs[k] = r.getStartRegister() + k;
            return regs;
        }
        FiveRegisterInstruction r = (FiveRegisterInstruction) i;
        int[] all = { r.getRegisterC(), r.getRegisterD(), r.getRegisterE(), r.getRegisterF(), r.getRegisterG() };
        int[] regs = new int[r.getRegisterCount()];
        System.arraycopy(all, 0, regs, 0, regs.length);
        return regs;
    }

    /**
     * For each instruction, the parameter registers some path from the entry may have written
     * before it runs, as bits counted from the first parameter register, or null where no path
     * reaches it. A register no path has written still holds its argument, so its kind is known.
     * An exception edge carries the state after the throwing instruction, which only adds writes,
     * so wherever a path is in doubt the check that reads this stays quiet.
     */
    private static BitSet[] parameterWrites(MethodImplementation impl, Layout layout, int firstParameter) {
        int count = layout.instructions.size();
        BitSet[] before = new BitSet[count];
        if (count == 0) return before;
        Map<Integer, Integer> indexAt = new HashMap<>();
        for (int k = 0; k < count; k++) indexAt.put(layout.addresses.get(k), k);
        Deque<Integer> work = new ArrayDeque<>();
        before[0] = new BitSet();
        work.add(0);
        while (!work.isEmpty()) {
            int k = work.poll();
            Instruction i = layout.instructions.get(k);
            Opcode opcode = i.getOpcode();
            int at = layout.addresses.get(k);
            BitSet after = (BitSet) before[k].clone();
            if (opcode.setsRegister() && i instanceof OneRegisterInstruction) {
                int destination = ((OneRegisterInstruction) i).getRegisterA();
                int last = destination + (opcode.setsWideRegister() ? 1 : 0);
                for (int r = Math.max(destination, firstParameter); r <= last; r++) after.set(r - firstParameter);
            }
            List<Integer> next = new ArrayList<>();
            if (opcode.canContinue()) next.add(at + i.getCodeUnits());
            if (i instanceof OffsetInstruction && opcode != Opcode.FILL_ARRAY_DATA) {
                int target = at + ((OffsetInstruction) i).getCodeOffset();
                if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) {
                    Instruction payload = layout.byAddress.get(target);
                    if (payload instanceof SwitchPayload) {
                        for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements()) {
                            next.add(at + element.getOffset());
                        }
                    }
                } else {
                    next.add(target);
                }
            }
            if (opcode.canThrow()) {
                for (TryBlock<? extends ExceptionHandler> block : impl.getTryBlocks()) {
                    int start = block.getStartCodeAddress();
                    if (at < start || at >= start + block.getCodeUnitCount()) continue;
                    for (ExceptionHandler handler : block.getExceptionHandlers()) {
                        next.add(handler.getHandlerCodeAddress());
                    }
                }
            }
            for (int address : next) {
                Integer successor = indexAt.get(address);
                if (successor == null) continue;
                if (before[successor] == null) {
                    before[successor] = (BitSet) after.clone();
                    work.add(successor);
                    continue;
                }
                BitSet merged = (BitSet) before[successor].clone();
                merged.or(after);
                if (!merged.equals(before[successor])) {
                    before[successor] = merged;
                    work.add(successor);
                }
            }
        }
        return before;
    }

    private static boolean isMoveResult(Opcode opcode) {
        return opcode == Opcode.MOVE_RESULT || opcode == Opcode.MOVE_RESULT_WIDE
                || opcode == Opcode.MOVE_RESULT_OBJECT;
    }

    /**
     * The kind each register holds before each instruction, along every path from the entry, or
     * null where no path reaches it: L an object, I a narrow value, Z a zero constant (narrow or
     * null), W and w the halves of a wide value, B and b the halves of one whose other half was
     * overwritten, C a register the paths that meet there disagree about, T unknown. The
     * parameters start with their declared kinds; constants, moves, move-results and the plain
     * object producers set theirs; a wide result sets a pair; anything else leaves T, which no
     * check reads. Where paths meet, the kinds join the way ART merges them (see join), so a pair
     * broken or a width changed on one arm of a branch is still a finding after the arms rejoin.
     * An exception edge carries the kinds from before the throwing instruction, as ART's does: the
     * exception leaves before the instruction writes anything.
     */
    private static char[][] registerKinds(MethodImplementation impl, Layout layout,
            Map<Integer, Character> parameterKind) {
        int count = layout.instructions.size();
        int registers = impl.getRegisterCount();
        char[][] before = new char[count][];
        if (count == 0) return before;
        Map<Integer, Integer> indexAt = new HashMap<>();
        for (int k = 0; k < count; k++) indexAt.put(layout.addresses.get(k), k);
        char[] entry = new char[registers];
        java.util.Arrays.fill(entry, 'T');
        for (Map.Entry<Integer, Character> p : parameterKind.entrySet()) {
            if (p.getKey() < registers) entry[p.getKey()] = p.getValue();
        }
        Deque<Integer> work = new ArrayDeque<>();
        before[0] = entry;
        work.add(0);
        while (!work.isEmpty()) {
            int k = work.poll();
            Instruction i = layout.instructions.get(k);
            Opcode opcode = i.getOpcode();
            int at = layout.addresses.get(k);
            char[] after = transfer(i, before[k]);
            List<Integer> next = new ArrayList<>();
            if (opcode.canContinue()) next.add(at + i.getCodeUnits());
            if (i instanceof OffsetInstruction && opcode != Opcode.FILL_ARRAY_DATA) {
                int target = at + ((OffsetInstruction) i).getCodeOffset();
                if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) {
                    Instruction payload = layout.byAddress.get(target);
                    if (payload instanceof SwitchPayload) {
                        for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements()) {
                            next.add(at + element.getOffset());
                        }
                    }
                } else {
                    next.add(target);
                }
            }
            List<Integer> handlers = new ArrayList<>();
            if (opcode.canThrow()) {
                for (TryBlock<? extends ExceptionHandler> block : impl.getTryBlocks()) {
                    int start = block.getStartCodeAddress();
                    if (at < start || at >= start + block.getCodeUnitCount()) continue;
                    for (ExceptionHandler handler : block.getExceptionHandlers()) {
                        handlers.add(handler.getHandlerCodeAddress());
                    }
                }
            }
            for (int address : next) flow(before, indexAt, work, address, after);
            for (int address : handlers) flow(before, indexAt, work, address, before[k]);
        }
        return before;
    }

    private static void flow(char[][] before, Map<Integer, Integer> indexAt, Deque<Integer> work,
            int address, char[] state) {
        Integer successor = indexAt.get(address);
        if (successor == null) return;
        if (before[successor] == null) {
            before[successor] = state.clone();
            work.add(successor);
            return;
        }
        boolean changed = false;
        char[] into = before[successor];
        for (int r = 0; r < into.length; r++) {
            char joined = join(into[r], state[r]);
            if (joined != into[r]) {
                into[r] = joined;
                changed = true;
            }
        }
        if (changed) work.add(successor);
    }

    /**
     * One register's kind where two paths meet, as ART merges it. A zero is a null or a zero, so it
     * takes the other side's object or narrow kind, and a pair broken on one path is broken. Any
     * other two known kinds make C, a conflict: ART lets a move copy one, and fails every other
     * read of it. T stays T, since a register this doesn't know is never judged.
     */
    private static char join(char a, char b) {
        if (a == b) return a;
        if (a == 'T' || b == 'T') return 'T';
        if (a == 'Z' && (b == 'L' || b == 'I')) return b;
        if (b == 'Z' && (a == 'L' || a == 'I')) return a;
        if ((a == 'W' && b == 'B') || (a == 'B' && b == 'W')) return 'B';
        if ((a == 'w' && b == 'b') || (a == 'b' && b == 'w')) return 'b';
        return 'C';
    }

    /** A narrow or object move: ART lets one copy a conflict, which fails only where it's used. */
    private static boolean copiesConflict(Opcode opcode) {
        switch (opcode) {
            case MOVE: case MOVE_FROM16: case MOVE_16:
            case MOVE_OBJECT: case MOVE_OBJECT_FROM16: case MOVE_OBJECT_16:
                return true;
            default:
                return false;
        }
    }

    /** The kinds after one instruction. */
    private static char[] transfer(Instruction i, char[] in) {
        Opcode opcode = i.getOpcode();
        if (!opcode.setsRegister() || !(i instanceof OneRegisterInstruction)) return in;
        char[] out = in.clone();
        int a = ((OneRegisterInstruction) i).getRegisterA();
        // A move copies its source's kind, a conflict included, unless the read is already a
        // finding: then what it wrote is unknown, and the one mistake is reported once rather
        // than at every later use.
        if (opcode.setsWideRegister()) {
            char low = 'W', high = 'w';
            if (opcode == Opcode.MOVE_WIDE || opcode == Opcode.MOVE_WIDE_FROM16 || opcode == Opcode.MOVE_WIDE_16) {
                int b = ((TwoRegisterInstruction) i).getRegisterB();
                boolean wide = b + 1 < in.length && in[b] == 'W' && in[b + 1] == 'w';
                low = wide ? 'W' : 'T';
                high = wide ? 'w' : 'T';
            }
            write(out, a, low);
            write(out, a + 1, high);
            return out;
        }
        char kind;
        switch (opcode) {
            case CONST_4: case CONST_16: case CONST: case CONST_HIGH16:
                kind = ((com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction) i)
                        .getNarrowLiteral() == 0 ? 'Z' : 'I';
                break;
            case MOVE: case MOVE_FROM16: case MOVE_16: {
                int b = ((TwoRegisterInstruction) i).getRegisterB();
                char source = b < in.length ? in[b] : 'T';
                kind = source == 'C' || (source != 'T' && readableAs(source, 'I')) ? source : 'T';
                break;
            }
            case MOVE_OBJECT: case MOVE_OBJECT_FROM16: case MOVE_OBJECT_16: {
                int b = ((TwoRegisterInstruction) i).getRegisterB();
                char source = b < in.length ? in[b] : 'T';
                kind = source == 'C' || (source != 'T' && readableAs(source, 'L')) ? source : 'T';
                break;
            }
            case MOVE_RESULT: case INSTANCE_OF: case ARRAY_LENGTH:
            case IGET: case IGET_BOOLEAN: case IGET_BYTE: case IGET_CHAR: case IGET_SHORT:
            case SGET: case SGET_BOOLEAN: case SGET_BYTE: case SGET_CHAR: case SGET_SHORT:
            case AGET: case AGET_BOOLEAN: case AGET_BYTE: case AGET_CHAR: case AGET_SHORT:
                kind = 'I';
                break;
            case MOVE_RESULT_OBJECT: case MOVE_EXCEPTION: case CONST_STRING: case CONST_STRING_JUMBO:
            case CONST_CLASS: case NEW_INSTANCE: case NEW_ARRAY: case CHECK_CAST:
            case IGET_OBJECT: case SGET_OBJECT: case AGET_OBJECT:
                kind = 'L';
                break;
            default:
                // Arithmetic, compares and conversions that don't set a pair set a narrow value.
                kind = arithmeticOperands(opcode) != null ? 'I' : 'T';
        }
        write(out, a, kind);
        return out;
    }

    /**
     * One register's new kind, and the wide pair it breaks if it was half of one. ART keeps the
     * half that wasn't written as it was and checks the pair where it's read, so the half left
     * behind can't be read as anything: writing over the upper half leaves the lower half as B,
     * and writing over the lower half leaves the upper half as b. A patch that borrows either half
     * of a live long as a free local does this, and so does a wide write that lands one register
     * below a live pair.
     */
    private static void write(char[] out, int register, char kind) {
        // Out of range has no kind to hold; the register check in structuralFindings reports it.
        if (register >= out.length) return;
        if (out[register] == 'W' && register + 1 < out.length && out[register + 1] == 'w' && kind != 'W') {
            out[register + 1] = 'b';
        }
        if (out[register] == 'w' && register > 0 && out[register - 1] == 'W' && kind != 'w') {
            out[register - 1] = 'B';
        }
        out[register] = kind;
    }

    /**
     * Whether a register of this kind can be read as that kind. T is never in doubt here; B, b, w
     * and C can't be read as anything, and W only as the pair it starts. E is what a test against
     * zero or an equality test takes: a narrow value or an object.
     */
    private static boolean readableAs(char have, char want) {
        if (have == 'T') return true;
        if (have == 'B') return false;
        switch (want) {
            case 'W': return have == 'W';
            case 'I': return have == 'I' || have == 'Z';
            case 'L': return have == 'L' || have == 'Z';
            case 'E': return have == 'I' || have == 'Z' || have == 'L';
            default: return true;
        }
    }

    private static final java.util.regex.Pattern WIDE_PAIR = java.util.regex.Pattern.compile(
            "(add|sub|mul|div|rem|and|or|xor)-(long|double)(/2addr)?|cmp-long|cmp[lg]-double");
    private static final java.util.regex.Pattern WIDE_SHIFT = java.util.regex.Pattern.compile(
            "(shl|shr|ushr)-long(/2addr)?");
    private static final java.util.regex.Pattern NARROW_PAIR = java.util.regex.Pattern.compile(
            "(add|sub|mul|div|rem|and|or|xor|shl|shr|ushr)-(int|float)(/2addr)?|cmp[lg]-float");
    private static final java.util.regex.Pattern NARROW_LITERAL = java.util.regex.Pattern.compile(
            "(add|rsub|mul|div|rem|and|or|xor|shl|shr|ushr)-int/lit(8|16)|rsub-int");
    private static final java.util.regex.Pattern WIDE_SINGLE = java.util.regex.Pattern.compile(
            "(neg|not)-(long|double)|(long|double)-to-(int|long|float|double)");
    private static final java.util.regex.Pattern NARROW_SINGLE = java.util.regex.Pattern.compile(
            "(neg|not)-(int|float)|(int|float)-to-(int|long|float|double|byte|char|short)");

    /** The kinds an arithmetic, compare or conversion instruction reads its operands as, or null. */
    private static char[] arithmeticOperands(Opcode opcode) {
        String name = opcode.name;
        if (WIDE_PAIR.matcher(name).matches()) return new char[]{'W', 'W'};
        if (WIDE_SHIFT.matcher(name).matches()) return new char[]{'W', 'I'};
        if (NARROW_PAIR.matcher(name).matches()) return new char[]{'I', 'I'};
        if (NARROW_LITERAL.matcher(name).matches() || NARROW_SINGLE.matcher(name).matches()) return new char[]{'I'};
        if (WIDE_SINGLE.matcher(name).matches()) return new char[]{'W'};
        return null;
    }

    private static void read(List<int[]> reads, int register, char kind) {
        reads.add(new int[]{register, kind});
    }

    /** Every register an instruction reads as a value, with the kind it reads it as. */
    private static List<int[]> valueReads(Instruction i) {
        List<int[]> reads = new ArrayList<>();
        Opcode opcode = i.getOpcode();
        switch (opcode) {
            case MOVE: case MOVE_FROM16: case MOVE_16:
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'I');
                return reads;
            case MOVE_WIDE: case MOVE_WIDE_FROM16: case MOVE_WIDE_16:
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'W');
                return reads;
            case MOVE_OBJECT: case MOVE_OBJECT_FROM16: case MOVE_OBJECT_16:
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'L');
                return reads;
            case RETURN:
            case SPUT: case SPUT_BOOLEAN: case SPUT_BYTE: case SPUT_CHAR: case SPUT_SHORT:
                read(reads, ((OneRegisterInstruction) i).getRegisterA(), 'I');
                return reads;
            case RETURN_WIDE: case SPUT_WIDE:
                read(reads, ((OneRegisterInstruction) i).getRegisterA(), 'W');
                return reads;
            case RETURN_OBJECT: case SPUT_OBJECT:
                read(reads, ((OneRegisterInstruction) i).getRegisterA(), 'L');
                return reads;
            case IPUT: case IPUT_BOOLEAN: case IPUT_BYTE: case IPUT_CHAR: case IPUT_SHORT:
                read(reads, ((TwoRegisterInstruction) i).getRegisterA(), 'I');
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'L');
                return reads;
            case IPUT_WIDE:
                read(reads, ((TwoRegisterInstruction) i).getRegisterA(), 'W');
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'L');
                return reads;
            case IPUT_OBJECT:
                read(reads, ((TwoRegisterInstruction) i).getRegisterA(), 'L');
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'L');
                return reads;
            case IGET: case IGET_BOOLEAN: case IGET_BYTE: case IGET_CHAR: case IGET_SHORT:
            case IGET_WIDE: case IGET_OBJECT:
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'L');
                return reads;
            case APUT: case APUT_BOOLEAN: case APUT_BYTE: case APUT_CHAR: case APUT_SHORT:
            case APUT_WIDE: case APUT_OBJECT: {
                ThreeRegisterInstruction t = (ThreeRegisterInstruction) i;
                char value = opcode == Opcode.APUT_WIDE ? 'W' : opcode == Opcode.APUT_OBJECT ? 'L' : 'I';
                read(reads, t.getRegisterA(), value);
                read(reads, t.getRegisterB(), 'L');
                read(reads, t.getRegisterC(), 'I');
                return reads;
            }
            case AGET: case AGET_BOOLEAN: case AGET_BYTE: case AGET_CHAR: case AGET_SHORT:
            case AGET_WIDE: case AGET_OBJECT: {
                ThreeRegisterInstruction t = (ThreeRegisterInstruction) i;
                read(reads, t.getRegisterB(), 'L');
                read(reads, t.getRegisterC(), 'I');
                return reads;
            }
            // Each register as ART's verifier checks it. A test against zero or for equality takes
            // a narrow value or an object, an ordering, a switch or a new array's size takes a
            // narrow value, and a lock, a throw, a cast, a type test, or an array to measure or
            // fill takes an object. An equality test's two registers also have to agree, which
            // structuralFindings checks as a pair.
            case IF_EQZ: case IF_NEZ:
                read(reads, ((OneRegisterInstruction) i).getRegisterA(), 'E');
                return reads;
            case IF_EQ: case IF_NE:
                read(reads, ((TwoRegisterInstruction) i).getRegisterA(), 'E');
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'E');
                return reads;
            case IF_LTZ: case IF_GEZ: case IF_GTZ: case IF_LEZ:
            case PACKED_SWITCH: case SPARSE_SWITCH:
                read(reads, ((OneRegisterInstruction) i).getRegisterA(), 'I');
                return reads;
            case IF_LT: case IF_GE: case IF_GT: case IF_LE:
                read(reads, ((TwoRegisterInstruction) i).getRegisterA(), 'I');
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'I');
                return reads;
            case MONITOR_ENTER: case MONITOR_EXIT: case THROW: case CHECK_CAST: case FILL_ARRAY_DATA:
                read(reads, ((OneRegisterInstruction) i).getRegisterA(), 'L');
                return reads;
            case INSTANCE_OF: case ARRAY_LENGTH:
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'L');
                return reads;
            case NEW_ARRAY:
                read(reads, ((TwoRegisterInstruction) i).getRegisterB(), 'I');
                return reads;
            case FILLED_NEW_ARRAY: case FILLED_NEW_ARRAY_RANGE: {
                // Each element as the array holds it: an object, or a narrow value.
                Reference type = ((ReferenceInstruction) i).getReference();
                if (!(type instanceof TypeReference)) return reads;
                char element = kindOf(((TypeReference) type).getType().substring(1));
                for (int register : invokeRegisters(i)) read(reads, register, element);
                return reads;
            }
            default:
                break;
        }
        char[] operands = arithmeticOperands(opcode);
        if (operands == null) return reads;
        int[] registers;
        if (i instanceof ThreeRegisterInstruction) {
            registers = new int[]{((ThreeRegisterInstruction) i).getRegisterB(), ((ThreeRegisterInstruction) i).getRegisterC()};
        } else if (i instanceof TwoRegisterInstruction && opcode.name.endsWith("/2addr")) {
            registers = new int[]{((TwoRegisterInstruction) i).getRegisterA(), ((TwoRegisterInstruction) i).getRegisterB()};
        } else if (i instanceof TwoRegisterInstruction) {
            registers = new int[]{((TwoRegisterInstruction) i).getRegisterB()};
        } else {
            return reads;
        }
        for (int k = 0; k < Math.min(operands.length, registers.length); k++) read(reads, registers[k], operands[k]);
        return reads;
    }

    /**
     * The structural findings for one method, each as "category: detail". The parameter check
     * reads a register only where no path from the entry has written it, where the value can
     * only be the argument the method was called with.
     */
    private static List<String> structuralFindings(ClassDef cd, Method m) {
        List<String> findings = new ArrayList<>();
        MethodImplementation impl = m.getImplementation();
        if (impl == null) return findings;
        Layout layout = new Layout(impl);

        // Registers: every one an instruction names, and the upper half of each wide value it
        // writes or reads, has to be below the count the method declares. ART checks that for each
        // instruction before it follows any path, so one out of range fails the class wherever it
        // sits, reachable or not. The kind checks further down have no kind to give such a
        // register and step over it, which is why it's a finding here, once for each instruction.
        int registerCount = impl.getRegisterCount();
        for (int k = 0; k < layout.instructions.size(); k++) {
            Instruction i = layout.instructions.get(k);
            int reach = reach(i);
            if (reach >= registerCount) {
                findings.add("register: " + i.getOpcode().name + " at " + layout.addresses.get(k) + " reaches v" + reach
                        + ", and the method declares " + registerCount + (registerCount == 1 ? " register" : " registers"));
            }
        }

        // A move-result takes the result of the instruction right before it, so an instruction
        // injected between an invoke and its move-result leaves nothing to take.
        for (int k = 0; k < layout.instructions.size(); k++) {
            if (!isMoveResult(layout.instructions.get(k).getOpcode())) continue;
            if (k == 0 || !layout.instructions.get(k - 1).getOpcode().setsResult()) {
                findings.add("result: " + layout.instructions.get(k).getOpcode().name + " at "
                        + layout.addresses.get(k) + " does not follow an invoke");
            }
        }

        // Branches and switch cases.
        for (int k = 0; k < layout.instructions.size(); k++) {
            Instruction i = layout.instructions.get(k);
            if (!(i instanceof OffsetInstruction)) continue;
            int at = layout.addresses.get(k);
            int target = at + ((OffsetInstruction) i).getCodeOffset();
            Opcode opcode = i.getOpcode();
            if (target == at && opcode != Opcode.GOTO_32) {
                findings.add("branch: " + opcode.name + " at " + at + " branches to itself");
                continue;
            }
            if (!layout.isStart(target)) {
                findings.add("branch: " + opcode.name + " at " + at + " targets " + target
                        + ", which is not the start of an instruction");
                continue;
            }
            Instruction payload = layout.byAddress.get(target);
            if (opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) {
                if (!(payload instanceof SwitchPayload)) {
                    findings.add("branch: " + opcode.name + " at " + at + " points at " + target
                            + ", which is not a switch payload");
                    continue;
                }
                // Each switch reads its own kind of table, and ART checks the table's signature
                // against the switch ("wrong signature for switch table").
                Opcode wanted = opcode == Opcode.PACKED_SWITCH ? Opcode.PACKED_SWITCH_PAYLOAD : Opcode.SPARSE_SWITCH_PAYLOAD;
                if (payload.getOpcode() != wanted) {
                    findings.add("branch: " + opcode.name + " at " + at + " points at " + target + ", a "
                            + payload.getOpcode().name + " rather than the " + wanted.name + " it reads");
                    continue;
                }
                for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements()) {
                    int caseTarget = at + element.getOffset();
                    if (!layout.isStart(caseTarget)) {
                        findings.add("branch: " + opcode.name + " at " + at + " sends case "
                                + element.getKey() + " to " + caseTarget
                                + ", which is not the start of an instruction");
                        continue;
                    }
                    String bad = badLanding(layout.byAddress.get(caseTarget));
                    if (bad != null) {
                        findings.add("branch: " + opcode.name + " at " + at + " sends case " + element.getKey()
                                + " to " + caseTarget + ", " + bad + ", which a branch may not land on");
                    }
                }
            } else if (opcode == Opcode.FILL_ARRAY_DATA) {
                if (!(payload instanceof ArrayPayload)) {
                    findings.add("branch: fill-array-data at " + at + " points at " + target
                            + ", which is not an array payload");
                }
            } else {
                String bad = badLanding(payload);
                if (bad != null) {
                    findings.add("branch: " + opcode.name + " at " + at + " targets " + target + ", " + bad
                            + ", which a branch may not land on");
                }
            }
        }

        // Try ranges and handlers.
        for (TryBlock<? extends ExceptionHandler> block : impl.getTryBlocks()) {
            int start = block.getStartCodeAddress();
            int end = start + block.getCodeUnitCount();
            if (block.getCodeUnitCount() <= 0) {
                findings.add("try: a try range at " + start + " covers nothing");
            }
            if (!layout.isStart(start)) {
                findings.add("try: a try range starts at " + start + ", which is not the start of an instruction");
            }
            if (end > layout.size || (end != layout.size && !layout.isStart(end))) {
                findings.add("try: a try range ends at " + end + ", which is not an instruction boundary");
            }
            for (ExceptionHandler handler : block.getExceptionHandlers()) {
                int address = handler.getHandlerCodeAddress();
                if (!layout.isStart(address)) {
                    findings.add("try: a handler for " + handler.getExceptionType() + " is at "
                            + address + ", which is not the start of an instruction");
                } else if (isMoveResult(layout.byAddress.get(address).getOpcode())) {
                    findings.add("try: a handler for " + handler.getExceptionType() + " starts with a move-result at "
                            + address);
                } else if (isPayload(layout.byAddress.get(address))) {
                    findings.add("try: a handler for " + handler.getExceptionType() + " starts at a payload at "
                            + address);
                }
            }
        }

        // Invokes: as many registers as the callee takes, and each wide argument in a pair.
        for (int k = 0; k < layout.instructions.size(); k++) {
            Instruction i = layout.instructions.get(k);
            Opcode opcode = i.getOpcode();
            if (!isPlainInvoke(opcode) || !(i instanceof ReferenceInstruction)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
            MethodReference callee = (MethodReference) ((ReferenceInstruction) i).getReference();
            List<Character> expected = expectedArguments(opcode, callee);
            int[] regs = invokeRegisters(i);
            int at = layout.addresses.get(k);
            if (regs.length != expected.size()) {
                findings.add("invoke: " + opcode.name + " at " + at + " passes " + regs.length
                        + (regs.length == 1 ? " register" : " registers") + " to " + callee
                        + ", which takes " + expected.size());
                continue;
            }
            for (int a = 0; a < regs.length; a++) {
                if (expected.get(a) == 'w' && regs[a] != regs[a - 1] + 1) {
                    findings.add("invoke: " + opcode.name + " at " + at + " splits a wide argument of "
                            + callee + " across v" + regs[a - 1] + " and v" + regs[a]);
                }
            }
        }

        // Parameters: registerCount minus the ins, then this, then each parameter in order.
        boolean isStatic = AccessFlags.STATIC.isSet(m.getAccessFlags());
        int ins = isStatic ? 0 : 1;
        for (CharSequence p : m.getParameterTypes()) ins += slots(p);
        int firstParameter = impl.getRegisterCount() - ins;
        if (firstParameter < 0) {
            findings.add("parameter: declares " + impl.getRegisterCount() + " registers but its parameters need " + ins);
            return findings;
        }
        Map<Integer, Character> parameterKind = new HashMap<>();
        int register = firstParameter;
        if (!isStatic) parameterKind.put(register++, 'L');
        for (CharSequence p : m.getParameterTypes()) {
            char kind = kindOf(p);
            parameterKind.put(register, kind);
            if (kind == 'W') parameterKind.put(register + 1, 'w');
            register += slots(p);
        }

        // Kinds: a read of a register that every path gives the wrong kind. Where no path has
        // written the register it still holds its argument, and the finding is the parameter
        // layout's (the static and wide off-by-one); otherwise the body wrote the wrong width,
        // such as a narrow const left where a const-wide was.
        BitSet[] writes = parameterWrites(impl, layout, firstParameter);
        char[][] kinds = registerKinds(impl, layout, parameterKind);
        for (int k = 0; k < layout.instructions.size(); k++) {
            if (kinds[k] == null || writes[k] == null) continue;
            Instruction i = layout.instructions.get(k);
            Opcode opcode = i.getOpcode();
            int at = layout.addresses.get(k);

            for (int[] read : valueReads(i)) {
                // A register out of range is already a register finding for this instruction.
                if (read[0] >= kinds[k].length) continue;
                char have = kinds[k][read[0]];
                if (readableAs(have, (char) read[1]) || (have == 'C' && copiesConflict(opcode))) continue;
                findings.add(origin(read[0], firstParameter, writes[k], have) + opcode.name + " at " + at
                        + " reads v" + read[0] + ", which holds " + describe(have)
                        + ", as " + describe((char) read[1]));
            }

            // An equality test compares two objects or two narrow values, and a zero may stand
            // for either. Each register passes the read above on its own, so an int tested
            // against an object is only caught as a pair; ART refuses it ("args to if-eq/if-ne
            // must both be references or integral").
            if (opcode == Opcode.IF_EQ || opcode == Opcode.IF_NE) {
                int first = ((TwoRegisterInstruction) i).getRegisterA();
                int second = ((TwoRegisterInstruction) i).getRegisterB();
                if (first < kinds[k].length && second < kinds[k].length) {
                    char a = kinds[k][first];
                    char b = kinds[k][second];
                    if ((a == 'I' && b == 'L') || (a == 'L' && b == 'I')) {
                        findings.add("width: " + opcode.name + " at " + at + " compares v" + first + ", which holds "
                                + describe(a) + ", with v" + second + ", which holds " + describe(b));
                    }
                }
            }

            if (!isPlainInvoke(opcode) || !(i instanceof ReferenceInstruction)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
            MethodReference callee = (MethodReference) ((ReferenceInstruction) i).getReference();
            List<Character> expected = expectedArguments(opcode, callee);
            int[] regs = invokeRegisters(i);
            if (regs.length != expected.size()) continue;
            for (int a = 0; a < regs.length; a++) {
                char want = expected.get(a);
                // The upper half of a wide argument is checked with its pair, and a register out
                // of range is already a register finding for this instruction.
                if (want == 'w' || regs[a] >= kinds[k].length) continue;
                char have = kinds[k][regs[a]];
                if (!readableAs(have, want)) {
                    findings.add(origin(regs[a], firstParameter, writes[k], have) + opcode.name + " at " + at
                            + " passes v" + regs[a] + ", which holds " + describe(have) + ", where "
                            + callee + " takes " + describe(want));
                }
            }
        }

        // A move-exception takes the exception a handler caught, so only a throw may reach it.
        // Falling into one from the instruction above is what ART calls flowing through to it,
        // and the method's entry reaches one at the very start the same way.
        if (!layout.instructions.isEmpty() && layout.instructions.get(0).getOpcode() == Opcode.MOVE_EXCEPTION) {
            findings.add("try: move-exception at 0 is reached from the method's entry");
        }
        for (int k = 1; k < layout.instructions.size(); k++) {
            if (layout.instructions.get(k).getOpcode() != Opcode.MOVE_EXCEPTION) continue;
            Instruction above = layout.instructions.get(k - 1);
            if (kinds[k - 1] != null && above.getOpcode().canContinue()) {
                findings.add("try: move-exception at " + layout.addresses.get(k) + " is reached by falling through from "
                        + above.getOpcode().name + " at " + layout.addresses.get(k - 1));
            }
        }

        // A payload is data, and ART fails the class wherever flow reaches one. A branch, a case
        // or a handler sent to one is reported above; falling into one from the instruction above
        // it, which a return or goto removed from before a switch table leaves, and a payload at
        // the very start are the other ways in.
        if (!layout.instructions.isEmpty() && isPayload(layout.instructions.get(0))) {
            findings.add("branch: the payload at 0 is reached from the method's entry");
        }
        for (int k = 1; k < layout.instructions.size(); k++) {
            if (!isPayload(layout.instructions.get(k))) continue;
            Instruction above = layout.instructions.get(k - 1);
            if (kinds[k - 1] != null && above.getOpcode().canContinue()) {
                findings.add("branch: the payload at " + layout.addresses.get(k) + " is reached by falling through from "
                        + above.getOpcode().name + " at " + layout.addresses.get(k - 1));
            }
        }

        // Flow may not run off the end of the code either. A method whose last return was removed
        // or nopped leaves its last instruction able to continue into nothing, and ART refuses the
        // class ("Execution can walk off end of code area").
        if (!layout.instructions.isEmpty()) {
            int last = layout.instructions.size() - 1;
            Instruction end = layout.instructions.get(last);
            if (kinds[last] != null && !isPayload(end) && end.getOpcode().canContinue()) {
                findings.add("branch: " + end.getOpcode().name + " at " + layout.addresses.get(last)
                        + " runs off the end of the code");
            }
        }
        return findings;
    }

    /**
     * The highest register an instruction touches: every register it names, the upper half of a
     * wide value it writes, and the upper half of each wide value it reads (valueReads knows which
     * operands those are, opcode by opcode). -1 for an instruction with no register.
     */
    private static int reach(Instruction i) {
        int high = -1;
        if (i instanceof RegisterRangeInstruction) {
            RegisterRangeInstruction r = (RegisterRangeInstruction) i;
            high = r.getStartRegister() + r.getRegisterCount() - 1;
        } else if (i instanceof FiveRegisterInstruction) {
            for (int register : invokeRegisters(i)) high = Math.max(high, register);
        } else if (i instanceof ThreeRegisterInstruction) {
            ThreeRegisterInstruction r = (ThreeRegisterInstruction) i;
            high = Math.max(r.getRegisterA(), Math.max(r.getRegisterB(), r.getRegisterC()));
        } else if (i instanceof TwoRegisterInstruction) {
            TwoRegisterInstruction r = (TwoRegisterInstruction) i;
            high = Math.max(r.getRegisterA(), r.getRegisterB());
        } else if (i instanceof OneRegisterInstruction) {
            high = ((OneRegisterInstruction) i).getRegisterA();
        }
        if (i.getOpcode().setsWideRegister() && i instanceof OneRegisterInstruction) {
            high = Math.max(high, ((OneRegisterInstruction) i).getRegisterA() + 1);
        }
        for (int[] read : valueReads(i)) {
            if (read[1] == 'W') high = Math.max(high, read[0] + 1);
        }
        return high;
    }

    /**
     * "parameter" for a register that still holds its argument on every path, else "width". A
     * broken pair or a conflict is always the body's doing, even on an argument's register.
     */
    private static String origin(int register, int firstParameter, BitSet written, char have) {
        if (have == 'B' || have == 'b' || have == 'C') return "width: ";
        boolean argument = register >= firstParameter && !written.get(register - firstParameter);
        return argument ? "parameter: " : "width: ";
    }

    /** A switch or array payload: data inside the code, which ART fails the moment flow reaches it. */
    private static boolean isPayload(Instruction i) {
        return i instanceof SwitchPayload || i instanceof ArrayPayload;
    }

    /**
     * What a branch or switch case may not land on, or null: ART refuses a move-result or
     * move-exception there, and a payload is data ("encountered data table in instruction stream").
     */
    private static String badLanding(Instruction landing) {
        if (landing == null) return null;
        if (isPayload(landing)) return "a payload";
        Opcode opcode = landing.getOpcode();
        if (isMoveResult(opcode)) return "a move-result";
        if (opcode == Opcode.MOVE_EXCEPTION) return "a move-exception";
        return null;
    }

    /** The kind of each register an invoke passes: the receiver, then each parameter's slots. */
    private static List<Character> expectedArguments(Opcode opcode, MethodReference callee) {
        List<Character> expected = new ArrayList<>();
        if (!isStaticInvoke(opcode)) expected.add('L');
        for (CharSequence p : callee.getParameterTypes()) {
            expected.add(kindOf(p));
            if (slots(p) == 2) expected.add('w');
        }
        return expected;
    }

    private static String describe(char kind) {
        switch (kind) {
            case 'L': return "an object";
            case 'W': return "a wide value";
            case 'w': return "the upper half of a wide value";
            case 'B': return "the lower half of a wide value whose upper half was overwritten";
            case 'b': return "the upper half of a wide value whose lower half was overwritten";
            case 'C': return "a different kind depending on the path taken";
            case 'Z': return "a zero constant";
            case 'E': return "a narrow value or an object";
            default: return "a narrow value";
        }
    }

    /**
     * Holds every changed and added method of the patched APK to the structural rules, and counts
     * each contract's call sites across the whole APK. Returns method signature to findings, with
     * contract results under the pseudo-method "contract". [clean] is the build the patched one
     * came from, which a sole-call rule reads the call its hook replaced out of. [fresh] holds the
     * prints of each wanted method's definitions that the clean build doesn't have; a definition
     * the clean build has body for body, a copy in another dex entry the patch left alone, isn't
     * checked again.
     */
    private static Map<String, List<String>> structuralPass(File apk, File clean, Set<String> wanted,
            Map<String, List<String>> fresh, List<Contract> contracts) throws Exception {
        Map<String, List<String>> out = new TreeMap<>();
        Map<String, List<String>> unchecked = new HashMap<>();
        for (Map.Entry<String, List<String>> e : fresh.entrySet()) unchecked.put(e.getKey(), new ArrayList<>(e.getValue()));
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        Map<String, List<String>> callSites = new LinkedHashMap<>();
        // first-call: the method, and the first call it makes on the class before it returns, or
        // an empty string when it makes none there.
        Map<String, String> firstCalls = new HashMap<>();
        Map<String, String> firstCallTargets = new HashMap<>();
        // first-call on-type-named: the method, and the first call it makes on any class, whose
        // class is held afterwards to the classes whose getTypeName() answers the type.
        Map<String, String> typedFirstCallTargets = new HashMap<>();
        Map<String, Set<String>> typeNamedClasses = new HashMap<>();
        // first-call outside: the method, and the class prefix its first call has to leave.
        Map<String, String> outsideFirstCallTargets = new HashMap<>();
        // start-call, next-call, sole-call and once-call: for each rule, every method outside the
        // bundle's own code that loads all of its strings, with whether that method has the rule's shape. The
        // rules' own strings are the only ones collected, so a method is read once.
        List<Contract> pickRules = new ArrayList<>();
        Map<Contract, List<Holder>> holders = new LinkedHashMap<>();
        Set<String> pickStrings = new HashSet<>();
        // And every method outside the bundle's own code that calls such a rule's method, to say
        // where a hook went when it isn't in the method its rule picks, or went there as well.
        Map<String, List<String>> hookCallers = new HashMap<>();
        // A sole-call rule that also picks by tap: every class by type, the enum constants named by
        // such a rule, and every host method of a tapping rule's shape that calls its method or the
        // one it replaces, all read once the pass has seen every class.
        boolean tapRules = contracts.stream().anyMatch(c -> c.tapping != null);
        Map<String, ClassDef> byType = tapRules ? new HashMap<>() : Map.of();
        Map<String, Method> tapCandidates = new LinkedHashMap<>();
        // no-call: the package prefix whose classes may call the method, and the methods of every
        // other class that do.
        Map<String, String> noCallInside = new HashMap<>();
        Map<String, List<String>> noCallSites = new LinkedHashMap<>();
        for (Contract contract : contracts) {
            if (contract.kind.equals("threads-feature")) continue;
            if (contract.kind.equals("single-call")) callSites.put(contract.callee, new ArrayList<>());
            else if (contract.kind.equals("first-call")) firstCallTargets.put(contract.callee, contract.target);
            else if (contract.kind.equals(TYPED_FIRST_CALL)) {
                typedFirstCallTargets.put(contract.callee, contract.target);
                typeNamedClasses.put(contract.target, new TreeSet<>());
            } else if (contract.kind.equals(OUTSIDE_FIRST_CALL)) {
                outsideFirstCallTargets.put(contract.callee, contract.target);
            } else if (contract.kind.equals("no-call")) {
                noCallInside.put(contract.callee, contract.target);
                noCallSites.put(contract.callee, new ArrayList<>());
            } else {
                pickRules.add(contract);
                holders.put(contract, new ArrayList<>());
                pickStrings.addAll(contract.strings);
                hookCallers.put(contract.callee, new ArrayList<>());
            }
        }
        MultiDexContainer<? extends DexFile> container =
                DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
                if (tapRules) byType.putIfAbsent(cd.getType(), cd);
                for (Method m : cd.getMethods()) {
                    String s = sig(cd, m);
                    if (tapRules && !cd.getType().startsWith(OWN)) {
                        for (Contract rule : pickRules) if (rule.tapping != null && rule.hasShape(m) && !tapCalls(instructions(m), rule).isEmpty()) {
                            tapCandidates.putIfAbsent(s, m);
                            break;
                        }
                    }
                    List<String> left = wanted.contains(s) ? unchecked.get(s) : null;
                    if (left != null && left.remove(print(m, digest))) {
                        List<String> findings = structuralFindings(cd, m);
                        if (!findings.isEmpty()) out.computeIfAbsent(s, k -> new ArrayList<>()).addAll(findings);
                    }
                    String firstCallOn = firstCallTargets.get(s);
                    if (firstCallOn != null) firstCalls.put(s, firstCallBeforeReturn(m, firstCallOn));
                    if (typedFirstCallTargets.containsKey(s)) firstCalls.put(s, firstCallBeforeReturn(m, null));
                    String leaving = outsideFirstCallTargets.get(s);
                    if (leaving != null) firstCalls.put(s, firstCallOutside(m, leaving));
                    if (!typeNamedClasses.isEmpty()) recordTypeNamed(cd, m, typeNamedClasses);
                    if (!pickRules.isEmpty() && !cd.getType().startsWith(OWN)) {
                        recordHolders(s, m, pickRules, pickStrings, holders);
                    }
                    if ((callSites.isEmpty() && noCallSites.isEmpty() && hookCallers.isEmpty())
                            || m.getImplementation() == null) continue;
                    for (Instruction i : m.getImplementation().getInstructions()) {
                        if (!(i instanceof ReferenceInstruction)) continue;
                        Reference r = ((ReferenceInstruction) i).getReference();
                        if (!(r instanceof MethodReference)) continue;
                        List<String> sites = callSites.get(r.toString());
                        if (sites != null) sites.add(s);
                        String inside = noCallInside.get(r.toString());
                        if (inside != null && !cd.getType().startsWith(inside)) noCallSites.get(r.toString()).add(s);
                        List<String> callers = hookCallers.get(r.toString());
                        if (callers != null && !cd.getType().startsWith(OWN) && !callers.contains(s)) callers.add(s);
                    }
                }
            }
        }
        for (Contract rule : pickRules) {
            if (rule.tapping == null) continue;
            List<String> constants = enumConstants(byType.values(), rule.tapping);
            if (constants.size() != 1) {
                System.out.println("[diff] contract " + rule.rule() + ": " + constants.size() + " enum constants are named "
                        + rule.tapping + ", so it picks by its strings alone" + named(constants));
                continue;
            }
            Set<String> picked = new HashSet<>();
            for (Holder holder : holders.get(rule)) picked.add(holder.method);
            for (Map.Entry<String, Method> e : tapCandidates.entrySet()) {
                if (picked.contains(e.getKey()) || !rule.hasShape(e.getValue())) continue;
                if (tapsWith(e.getValue(), rule, constants.get(0), byType)) holders.get(rule).add(new Holder(e.getKey(), true, e.getValue()));
            }
        }
        List<String> contractFindings = new ArrayList<>();
        for (Contract contract : contracts) {
            if (contract.kind.equals("threads-feature")) continue;
            if (contract.picks()) {
                checkPicked(contract, holders.get(contract), hookCallers.get(contract.callee), clean, contractFindings);
                continue;
            }
            if (contract.kind.equals("no-call")) {
                List<String> left = noCallSites.get(contract.callee);
                System.out.println("[diff] contract no-call " + contract.callee + " outside " + contract.target + ": "
                        + left.size() + " call site" + (left.size() == 1 ? "" : "s")
                        + (left.isEmpty() ? "" : ", in " + String.join(", ", left)));
                if (!left.isEmpty()) {
                    contractFindings.add("contract: " + contract.callee + " is still called outside "
                            + contract.target + ", in " + String.join(", ", left));
                }
                continue;
            }
            if (contract.kind.equals("first-call")) {
                String call = firstCalls.get(contract.callee);
                String rule = "contract first-call " + contract.callee;
                if (call == null) {
                    System.out.println("[diff] " + rule + ": not in the APK");
                    contractFindings.add("contract: " + contract.callee + " is not in the APK, so nothing calls "
                            + contract.target + " from it");
                } else if (call.isEmpty()) {
                    System.out.println("[diff] " + rule + ": no call on " + contract.target + " before its first return");
                    contractFindings.add("contract: " + contract.callee + " returns before it calls a method of "
                            + contract.target + " that takes no arguments, so the patch didn't fill it");
                } else {
                    System.out.println("[diff] " + rule + ": calls " + call + " before its first return");
                }
                continue;
            }
            if (contract.kind.equals(OUTSIDE_FIRST_CALL)) {
                String call = firstCalls.get(contract.callee);
                String rule = "contract first-call " + contract.callee + " outside " + contract.target;
                if (call == null) {
                    System.out.println("[diff] " + rule + ": not in the APK");
                    contractFindings.add("contract: " + contract.callee + " is not in the APK, so nothing outside "
                            + contract.target + " is called from it");
                } else if (call.isEmpty()) {
                    System.out.println("[diff] " + rule + ": no call outside it before its first return");
                    contractFindings.add("contract: " + contract.callee + " returns before it calls a method outside "
                            + contract.target + ", so the patch didn't fill it");
                } else {
                    System.out.println("[diff] " + rule + ": calls " + call + " before its first return");
                }
                continue;
            }
            if (contract.kind.equals(TYPED_FIRST_CALL)) {
                String call = firstCalls.get(contract.callee);
                Set<String> named = typeNamedClasses.get(contract.target);
                String rule = "contract first-call " + contract.callee + " on-type-named " + contract.target;
                String owner = call == null || call.isEmpty() ? null : call.substring(0, call.indexOf("->"));
                if (named.size() != 1) {
                    System.out.println("[diff] " + rule + ": " + named.size() + " classes answer it");
                    contractFindings.add("contract: " + named.size() + " classes answer getTypeName() with \""
                            + contract.target + "\", and exactly one must" + (named.isEmpty() ? "" : ": " + String.join(", ", named)));
                } else if (call == null) {
                    System.out.println("[diff] " + rule + ": not in the APK");
                    contractFindings.add("contract: " + contract.callee + " is not in the APK, so nothing calls "
                            + named.iterator().next() + " from it");
                } else if (owner == null) {
                    System.out.println("[diff] " + rule + ": no call before its first return");
                    contractFindings.add("contract: " + contract.callee + " returns before it calls a method of "
                            + named.iterator().next() + " that takes no arguments, so the patch didn't fill it");
                } else if (!named.contains(owner)) {
                    System.out.println("[diff] " + rule + ": calls " + call + ", not a method of " + named.iterator().next());
                    contractFindings.add("contract: " + contract.callee + " calls " + call + " first, not a method of "
                            + named.iterator().next() + ", the class answering \"" + contract.target + "\"");
                } else {
                    System.out.println("[diff] " + rule + ": calls " + call + " before its first return");
                }
                continue;
            }
            List<String> sites = callSites.get(contract.callee);
            System.out.println("[diff] contract " + contract.callee + ": " + sites.size() + " call site"
                    + (sites.size() == 1 ? "" : "s") + (sites.isEmpty() ? "" : ", in " + String.join(", ", sites)));
            if (sites.size() != 1) {
                contractFindings.add("contract: " + contract.callee + " has " + sites.size()
                        + " call sites, and must have exactly one, in " + contract.target
                        + (sites.isEmpty() ? "" : ": " + String.join(", ", sites)));
            } else if (!sites.get(0).contains("->" + contract.target + "(")) {
                contractFindings.add("contract: " + contract.callee + " is called from " + sites.get(0)
                        + ", not from " + contract.target);
            }
        }
        if (!contractFindings.isEmpty()) out.put("contract", contractFindings);
        return out;
    }

    /** Where a method calls a start-call rule's method: not at all, first thing, or later. */
    private static final int NOT_CALLED = 0;
    private static final int LATER = 1;
    private static final int FIRST = 2;

    /**
     * A method outside the bundle's own code that loads every string of a start-call, next-call,
     * sole-call or once-call rule: its signature, whether it has the rule's shape, and the method
     * itself, which the rule reads again once it knows which one it picked.
     */
    private static final class Holder {
        final String method;
        final boolean shaped;
        final Method m;

        Holder(String method, boolean shaped, Method m) {
            this.method = method;
            this.shaped = shaped;
            this.m = m;
        }
    }

    /** Adds [m] to each rule whose strings it loads, every one of them. */
    private static void recordHolders(String s, Method m, List<Contract> rules, Set<String> wanted,
            Map<Contract, List<Holder>> holders) {
        if (m.getImplementation() == null) return;
        Set<String> held = null;
        for (Instruction i : m.getImplementation().getInstructions()) {
            if (!(i instanceof ReferenceInstruction)) continue;
            Reference r = ((ReferenceInstruction) i).getReference();
            if (!(r instanceof StringReference) || !wanted.contains(((StringReference) r).getString())) continue;
            if (held == null) held = new HashSet<>();
            held.add(((StringReference) r).getString());
        }
        if (held == null) return;
        for (Contract rule : rules) {
            if (held.containsAll(rule.strings)) holders.get(rule).add(new Holder(s, rule.hasShape(m), m));
        }
    }

    /**
     * Holds a start-call, next-call, sole-call or once-call rule to the patched APK. Exactly one of
     * [holders] has the rule's shape, and it calls the rule's method; [callers] are the host methods
     * that call that method anywhere. Then each kind asks its own questions: start-call that no other
     * holder calls it and that the call comes first; once-call that no other host method calls it and
     * that it's the method's one call there; next-call that as well, right after the call it pairs
     * with and on the same register; sole-call that it's the method's one call, that the call it
     * stands in for is gone, and that it reads what that call read in [clean].
     */
    private static void checkPicked(Contract contract, List<Holder> holders, List<String> callers, File clean,
            List<String> findings) throws Exception {
        String rule = "contract " + contract.rule();
        String held = describePicked(contract);
        List<String> shaped = new ArrayList<>();
        Holder only = null;
        for (Holder holder : holders) {
            if (!holder.shaped) continue;
            shaped.add(holder.method);
            only = holder;
        }
        if (shaped.size() != 1) {
            // None, and the method moved or lost a string; several, and the rule can't tell the
            // right one from the others, so a hook in any of them would pass.
            System.out.println("[diff] " + rule + ": " + shaped.size() + " methods answer it" + named(shaped));
            findings.add("contract: " + shaped.size() + " methods hold " + held + ", and exactly one"
                    + " must, so the rule can't say which one calls " + contract.callee + named(shaped));
            return;
        }
        List<Instruction> body = instructions(only.m);
        List<Integer> sites = callSites(body, contract.callee);
        // Where else the hook went. A start-call rule looks among the methods holding its strings,
        // since the two tray rules send the same call to two adapters. A next-call, sole-call or
        // once-call hook belongs to one method, so a second call anywhere is one too many.
        List<String> elsewhere = new ArrayList<>();
        if (contract.kind.equals("start-call")) {
            for (Holder holder : holders) {
                if (holder != only && !elsewhere.contains(holder.method)
                        && !callSites(instructions(holder.m), contract.callee).isEmpty()) elsewhere.add(holder.method);
            }
        } else {
            for (String caller : callers) if (!caller.equals(only.method)) elsewhere.add(caller);
        }
        if (sites.isEmpty()) {
            System.out.println("[diff] " + rule + ": not called in " + only.method
                    + (callers.isEmpty() ? "" : "; called in " + String.join(", ", callers)));
            findings.add("contract: " + contract.callee + " is not called in " + only.method
                    + ", the one method holding " + held
                    + (callers.isEmpty() ? "" : "; the host methods that call it: " + String.join(", ", callers)));
        } else if (!elsewhere.isEmpty()) {
            System.out.println("[diff] " + rule + ": called in " + only.method + " and in " + String.join(", ", elsewhere));
            findings.add("contract: " + contract.callee + " is called in " + String.join(", ", elsewhere)
                    + " as well as in " + only.method + ", the one method holding " + held);
        } else if (contract.kind.equals("start-call")) {
            if (callOf(only.m, contract.callee) != FIRST) {
                System.out.println("[diff] " + rule + ": not first in " + only.method);
                findings.add("contract: " + contract.callee + " is called in " + only.method
                        + ", but after a call, branch, switch, return or throw, not first");
            } else {
                System.out.println("[diff] " + rule + ": first in " + only.method);
            }
        } else if (sites.size() > 1) {
            System.out.println("[diff] " + rule + ": " + sites.size() + " call sites in " + only.method);
            findings.add("contract: " + contract.callee + " has " + sites.size() + " call sites in " + only.method
                    + ", and must have exactly one");
        } else if (contract.kind.equals("once-call")) {
            System.out.println("[diff] " + rule + ": once in " + only.method);
        } else if (contract.kind.equals("next-call")) {
            int at = sites.get(0);
            Instruction before = at == 0 ? null : body.get(at - 1);
            String previous = before != null && before.getOpcode().name.startsWith("invoke")
                    && before instanceof ReferenceInstruction ? ((ReferenceInstruction) before).getReference().toString() : null;
            int register = firstRegister(body.get(at));
            int previousRegister = before == null ? -1 : firstRegister(before);
            if (!contract.after.equals(previous)) {
                System.out.println("[diff] " + rule + ": after " + (previous == null ? "no call" : previous) + " in " + only.method);
                findings.add("contract: " + contract.callee + " is called in " + only.method
                        + ", but not right after " + contract.after);
            } else if (previousRegister != register) {
                System.out.println("[diff] " + rule + ": on v" + register + ", after a call on v" + previousRegister
                        + " in " + only.method);
                findings.add("contract: " + contract.callee + " is called in " + only.method + " on v" + register
                        + ", not on v" + previousRegister + ", the register " + contract.after + " is made on");
            } else {
                System.out.println("[diff] " + rule + ": right after it on v" + register + " in " + only.method);
            }
        } else if (!callSitesMatching(body, contract.replaced).isEmpty()) {
            System.out.println("[diff] " + rule + ": " + only.method + " still calls " + contract.replaced);
            findings.add("contract: " + only.method + " still calls " + contract.replaced + ", which "
                    + contract.callee + " stands in for");
        } else {
            // What the hook reads, against what the call it took the place of read in the clean
            // build: the one such call there, on the same registers in the same order.
            List<Integer> hook = callRegisters(body.get(sites.get(0)));
            List<List<Integer>> was = cleanCallRegisters(clean, only.method, contract.replaced);
            if (was.size() == 1 && was.get(0).equals(hook)) {
                System.out.println("[diff] " + rule + ": in place of it on " + registerList(hook) + " in " + only.method);
            } else {
                String there = was.size() == 1 ? "on " + registerList(was.get(0)) : was.size() + " times, not once";
                System.out.println("[diff] " + rule + ": on " + registerList(hook) + " in " + only.method
                        + ", where the clean build calls it " + there);
                findings.add("contract: " + contract.callee + " is called in " + only.method + " on "
                        + registerList(hook) + ", but the clean build calls " + contract.replaced + " there " + there);
            }
        }
    }

    /** [m]'s instructions, in order. */
    private static List<Instruction> instructions(Method m) {
        List<Instruction> body = new ArrayList<>();
        if (m.getImplementation() != null) for (Instruction i : m.getImplementation().getInstructions()) body.add(i);
        return body;
    }

    /** The index in [body] of each invoke of [callee]. */
    private static List<Integer> callSites(List<Instruction> body, String callee) {
        List<Integer> sites = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            if (i.getOpcode().name.startsWith("invoke") && i instanceof ReferenceInstruction
                    && ((ReferenceInstruction) i).getReference().toString().equals(callee)) sites.add(k);
        }
        return sites;
    }

    /** The index in [body] of each invoke whose reference [pattern] matches, a * standing for any run. */
    private static List<Integer> callSitesMatching(List<Instruction> body, String pattern) {
        if (pattern.indexOf('*') < 0) return callSites(body, pattern);
        StringBuilder regex = new StringBuilder();
        String[] literals = pattern.split("\\*", -1);
        for (int n = 0; n < literals.length; n++) regex.append(n == 0 ? "" : ".*").append(java.util.regex.Pattern.quote(literals[n]));
        java.util.regex.Pattern shape = java.util.regex.Pattern.compile(regex.toString());
        List<Integer> sites = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            if (i.getOpcode().name.startsWith("invoke") && i instanceof ReferenceInstruction
                    && shape.matcher(((ReferenceInstruction) i).getReference().toString()).matches()) sites.add(k);
        }
        return sites;
    }

    private static final Map<String, java.util.regex.Pattern> CALL_PATTERNS = new HashMap<>();

    /**
     * The static calls in [body] to a tapping sole-call rule's method or to the one it replaces: the
     * calls that may be handed the tap lambda as their Function0, the argument before the last.
     */
    private static List<Integer> tapCalls(List<Instruction> body, Contract rule) {
        java.util.regex.Pattern replaced = CALL_PATTERNS.computeIfAbsent(rule.replaced, pattern -> {
            StringBuilder regex = new StringBuilder();
            String[] literals = pattern.split("\\*", -1);
            for (int n = 0; n < literals.length; n++) regex.append(n == 0 ? "" : ".*").append(java.util.regex.Pattern.quote(literals[n]));
            return java.util.regex.Pattern.compile(regex.toString());
        });
        List<Integer> sites = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            if (!isStaticInvoke(i.getOpcode()) || invokeRegisters(i).length < 2) continue;
            String called = ((ReferenceInstruction) i).getReference().toString();
            if (called.equals(rule.callee) || replaced.matcher(called).matches()) sites.add(k);
        }
        return sites;
    }

    /**
     * The static fields the enum constants named [name] are kept in: an enum's static initializer
     * loads the name, hands it to its own constructor as the first argument with nothing writing it
     * in between, and stores the new constant straight after, in a field of its own type.
     */
    private static List<String> enumConstants(java.util.Collection<ClassDef> classes, String name) {
        List<String> fields = new ArrayList<>();
        for (ClassDef cd : classes) {
            if (!"Ljava/lang/Enum;".equals(cd.getSuperclass()) || cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                if (!m.getName().equals("<clinit>")) continue;
                List<Instruction> body = instructions(m);
                int named = -1;
                for (int k = 0; k < body.size() && named < 0; k++) {
                    if (body.get(k) instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s && s.getString().equals(name)) named = k;
                }
                if (named < 0) continue;
                int register = registerA(body.get(named));
                int build = -1;
                for (int k = named + 1; k < body.size() && build < 0; k++) {
                    if (body.get(k) instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference called
                            && called.getName().equals("<init>") && called.getDefiningClass().equals(cd.getType())) build = k;
                }
                if (build < 0 || build + 1 >= body.size()) continue;
                int[] arguments = invokeRegisters(body.get(build));
                if (arguments.length < 2 || arguments[1] != register) continue;
                boolean overwritten = false;
                for (int k = named + 1; k < build; k++) overwritten |= featureWrites(body.get(k), register);
                Instruction store = body.get(build + 1);
                if (overwritten || store.getOpcode() != Opcode.SPUT_OBJECT || registerA(store) != arguments[0]) continue;
                FieldReference field = (FieldReference) ((ReferenceInstruction) store).getReference();
                if (field.getDefiningClass().equals(cd.getType()) && field.getType().equals(cd.getType())) fields.add(reference(store));
            }
        }
        return fields;
    }

    /**
     * Whether one of [m]'s tap calls is handed, through copies and casts read back in order, a new
     * lambda whose invoke() reads [constant]: the tap the patch finds Threads' logo by.
     */
    private static boolean tapsWith(Method m, Contract rule, String constant, Map<String, ClassDef> byType) {
        List<Instruction> body = instructions(m);
        for (int call : tapCalls(body, rule)) {
            int[] arguments = invokeRegisters(body.get(call));
            int holding = arguments[arguments.length - 2];
            String made = null;
            for (int at = call - 1; at >= 0; at--) {
                Instruction writer = body.get(at);
                if (!featureWrites(writer, holding)) continue;
                if (writer.getOpcode() == Opcode.NEW_INSTANCE) made = reference(writer);
                else if (writer.getOpcode() == Opcode.CHECK_CAST) continue;
                else if (SAVE_OBJECT_MOVES.contains(writer.getOpcode())) { holding = ((TwoRegisterInstruction) writer).getRegisterB(); continue; }
                break;
            }
            ClassDef tap = made == null ? null : byType.get(made);
            if (tap == null) continue;
            for (Method invoke : tap.getMethods()) {
                if (invoke.getName().equals("invoke") && invoke.getParameterTypes().isEmpty() && invoke.getReturnType().equals("Ljava/lang/Object;")
                        && instructions(invoke).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET_OBJECT && reference(i).equals(constant))) return true;
            }
        }
        return false;
    }

    /** The registers an invoke passes, in order, as a list. */
    private static List<Integer> callRegisters(Instruction i) {
        List<Integer> registers = new ArrayList<>();
        for (int register : invokeRegisters(i)) registers.add(register);
        return registers;
    }

    /** Every register [i] names, in operand order: a range's or a call's, or A, B and C as it has them. */
    private static List<Integer> namedRegisters(Instruction i) {
        if (i instanceof RegisterRangeInstruction || i instanceof FiveRegisterInstruction) return callRegisters(i);
        List<Integer> named = new ArrayList<>();
        if (i instanceof OneRegisterInstruction) named.add(((OneRegisterInstruction) i).getRegisterA());
        if (i instanceof TwoRegisterInstruction) named.add(((TwoRegisterInstruction) i).getRegisterB());
        if (i instanceof ThreeRegisterInstruction) named.add(((ThreeRegisterInstruction) i).getRegisterC());
        return named;
    }

    /** "v2, v1" for [registers]. */
    private static String registerList(List<Integer> registers) {
        List<String> named = new ArrayList<>();
        for (int register : registers) named.add("v" + register);
        return String.join(", ", named);
    }

    /**
     * The registers of each call to [callee] that [method] makes in [clean], in every dex entry
     * defining it. Only its own class's methods are read.
     */
    private static List<List<Integer>> cleanCallRegisters(File clean, String method, String callee) throws Exception {
        String type = method.substring(0, method.indexOf("->"));
        List<List<Integer>> calls = new ArrayList<>();
        MultiDexContainer<? extends DexFile> container = DexFileFactory.loadDexContainer(clean, Opcodes.getDefault());
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
                if (!cd.getType().equals(type)) continue;
                for (Method m : cd.getMethods()) {
                    if (!sig(cd, m).equals(method)) continue;
                    List<Instruction> body = instructions(m);
                    for (int at : callSitesMatching(body, callee)) calls.add(callRegisters(body.get(at)));
                }
            }
        }
        return calls;
    }

    /**
     * FIRST when [m]'s first call to [callee] has only plain instructions before it (no other
     * call, branch, switch, return or throw), LATER when it calls it after one, NOT_CALLED when it
     * doesn't call it at all.
     */
    private static int callOf(Method m, String callee) {
        boolean plainSoFar = true;
        boolean called = false;
        for (Instruction i : m.getImplementation().getInstructions()) {
            String name = i.getOpcode().name;
            if (name.startsWith("invoke") && i instanceof ReferenceInstruction
                    && ((ReferenceInstruction) i).getReference().toString().equals(callee)) {
                if (plainSoFar) return FIRST;
                called = true;
            }
            if (name.startsWith("invoke") || name.startsWith("return") || name.startsWith("goto")
                    || name.startsWith("if-") || name.endsWith("-switch") || name.equals("throw")) {
                plainSoFar = false;
            }
        }
        return called ? LATER : NOT_CALLED;
    }

    /** A picking rule's strings as a finding names them, and its shape when it has one. */
    private static String describePicked(Contract rule) {
        List<String> quoted = new ArrayList<>();
        for (String s : rule.strings) quoted.add("\"" + s + "\"");
        String strings = quoted.size() == 1 ? quoted.get(0)
                : String.join(", ", quoted.subList(0, quoted.size() - 1)) + " and " + quoted.get(quoted.size() - 1);
        if (rule.tapping != null) strings += " or hand the call a new lambda that reads the enum constant " + rule.tapping;
        if (rule.shape == null) return strings;
        return strings + " with the shape " + (rule.isStatic == null ? "" : rule.isStatic ? "static " : "instance ") + rule.shape;
    }

    /** ": " and the first eight of [methods], or nothing for none. */
    private static String named(List<String> methods) {
        if (methods.isEmpty()) return "";
        List<String> shown = methods.subList(0, Math.min(8, methods.size()));
        return ": " + String.join(", ", shown) + (methods.size() > shown.size() ? " and " + (methods.size() - shown.size()) + " more" : "");
    }

    /** The first register an invoke names, or -1 for an instruction that isn't one. */
    private static int firstRegister(Instruction i) {
        if (i instanceof RegisterRangeInstruction) return ((RegisterRangeInstruction) i).getStartRegister();
        if (i instanceof FiveRegisterInstruction && ((FiveRegisterInstruction) i).getRegisterCount() > 0) {
            return ((FiveRegisterInstruction) i).getRegisterC();
        }
        return -1;
    }

    /**
     * Adds [cd] to the classes of each type name its {@code getTypeName()} loads as a literal, for
     * the type names a contract asks about.
     */
    private static void recordTypeNamed(ClassDef cd, Method m, Map<String, Set<String>> typeNamedClasses) {
        if (!m.getName().equals("getTypeName") || !m.getReturnType().equals("Ljava/lang/String;")
                || !m.getParameterTypes().isEmpty() || m.getImplementation() == null) {
            return;
        }
        for (Instruction i : m.getImplementation().getInstructions()) {
            if (!(i instanceof ReferenceInstruction)) continue;
            Reference r = ((ReferenceInstruction) i).getReference();
            if (!(r instanceof StringReference)) continue;
            Set<String> classes = typeNamedClasses.get(((StringReference) r).getString());
            if (classes != null) classes.add(cd.getType());
        }
    }

    /**
     * The first call [m] makes, before any return or throw in its instruction order, to a method of
     * [owner], or of any class when [owner] is null, that takes no arguments, or an empty string
     * when there is none. A filled stub makes that call first thing; the stub's own body, left after
     * it, only answers a marker.
     */
    private static String firstCallBeforeReturn(Method m, String owner) {
        if (m.getImplementation() == null) return "";
        for (Instruction i : m.getImplementation().getInstructions()) {
            String name = i.getOpcode().name;
            if (name.startsWith("return") || name.equals("throw")) return "";
            if (!(i instanceof ReferenceInstruction) || !name.startsWith("invoke")) continue;
            Reference r = ((ReferenceInstruction) i).getReference();
            if (r instanceof MethodReference
                    && (owner == null || ((MethodReference) r).getDefiningClass().equals(owner))
                    && ((MethodReference) r).getParameterTypes().isEmpty()) {
                return r.toString();
            }
        }
        return "";
    }

    /**
     * The first call [m] makes, before any return or throw in its instruction order, to a method of
     * a class whose type doesn't start with [prefix], whatever it takes, or an empty string when
     * there is none. A call into the extension on the way there doesn't count, and doesn't stop the
     * search.
     */
    private static String firstCallOutside(Method m, String prefix) {
        if (m.getImplementation() == null) return "";
        for (Instruction i : m.getImplementation().getInstructions()) {
            String name = i.getOpcode().name;
            if (name.startsWith("return") || name.equals("throw")) return "";
            if (!(i instanceof ReferenceInstruction) || !name.startsWith("invoke")) continue;
            Reference r = ((ReferenceInstruction) i).getReference();
            if (r instanceof MethodReference && !((MethodReference) r).getDefiningClass().startsWith(prefix)) {
                return r.toString();
            }
        }
        return "";
    }

    private static Set<String> dexEntries(File apk) throws Exception {
        MultiDexContainer<? extends DexFile> container =
                DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        return new TreeSet<>(container.getDexEntryNames());
    }

    /**
     * Signature -> the print of each of its definitions ("registerCount:bodyHash"), sorted and
     * joined with a space, for every method of an APK.
     *
     * <p>A signature can be defined in more than one dex entry. The Facebook sibling's 580 split
     * bundle, merged, carries the in-app browser's standalone dex twice (lib/arm64-v8a/libhelium_standalone.dex.so
     * and assets/heliumcore/helium_standalone.dex.force-store), and 480 of its methods are in
     * classes*.dex too, 212 of them with other bodies. dexlib2 reads the entries in name order, and
     * keyed one body to a signature, the last copy stood for every one: the browser's copy in lib/
     * hid whatever a patch did to the classes*.dex one, and read against base.apk, which has no
     * such copy, those 212 came out changed. So every definition counts, and a signature is changed
     * when the multiset of its definitions' prints is.
     */
    private static Map<String, String> fingerprintAll(File apk) throws Exception {
        Map<String, String> out = new HashMap<>(1 << 20);
        MultiDexContainer<? extends DexFile> container =
                DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
                for (Method m : cd.getMethods()) out.merge(sig(cd, m), print(m, digest), DexDiff::joinPrints);
            }
        }
        return out;
    }

    /**
     * What keeps [merged] from carrying every classes*.dex at [base]'s root byte for byte, and no
     * other classes*.dex there: "lacks", "changes" and "adds" with the entry names, or nothing.
     *
     * <p>The comparison reads a bundle's merge, which carries no signature, while Meta's signer is
     * checked on base.apk and the device half runs base.apk. The CLI's merger copies base.apk's
     * classes*.dex as they are; other dex a merge carries (the Facebook sibling's 580 in-app
     * browser's, from split_heliumcore.apk, twice) came from the splits under other names.
     */
    private static List<String> rootDexMismatch(File base, File merged) throws Exception {
        Map<String, String> baseDex = rootDexDigests(base);
        Map<String, String> mergedDex = rootDexDigests(merged);
        if (baseDex.isEmpty()) return List.of("was handed a " + base.getName() + " with no classes*.dex to hold it to");
        List<String> lacks = new ArrayList<>(), changes = new ArrayList<>(), adds = new ArrayList<>();
        for (Map.Entry<String, String> e : baseDex.entrySet()) {
            String other = mergedDex.get(e.getKey());
            if (other == null) lacks.add(e.getKey());
            else if (!other.equals(e.getValue())) changes.add(e.getKey());
        }
        for (String name : mergedDex.keySet()) if (!baseDex.containsKey(name)) adds.add(name);
        List<String> said = new ArrayList<>();
        if (!lacks.isEmpty()) said.add("lacks " + String.join(", ", lacks));
        if (!changes.isEmpty()) said.add("changes " + String.join(", ", changes));
        if (!adds.isEmpty()) said.add("adds " + String.join(", ", adds));
        return said;
    }

    /** classes*.dex entry name at an APK's root -> the SHA-256 of its bytes. */
    private static Map<String, String> rootDexDigests(File apk) throws Exception {
        Map<String, String> out = new TreeMap<>();
        try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(apk)) {
            for (java.util.zip.ZipEntry entry : java.util.Collections.list(zip.entries())) {
                if (!entry.getName().matches("classes\\d*\\.dex")) continue;
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                try (java.io.InputStream in = zip.getInputStream(entry)) {
                    byte[] buffer = new byte[1 << 16];
                    for (int n; (n = in.read(buffer)) > 0; ) digest.update(buffer, 0, n);
                }
                out.put(entry.getName(), java.util.HexFormat.of().formatHex(digest.digest()));
            }
        }
        return out;
    }

    /** One definition's "registerCount:bodyHash": its register count and its rendered body's hash. */
    private static String print(Method m, MessageDigest digest) throws Exception {
        MethodImplementation impl = m.getImplementation();
        StringBuilder body = new StringBuilder();
        int registers = 0;
        if (impl != null) {
            registers = impl.getRegisterCount();
            for (Instruction i : impl.getInstructions()) body.append(render(i)).append('\n');
            for (String t : tryBlocks(impl)) body.append(t).append('\n');
        }
        digest.reset();
        byte[] hash = digest.digest(body.toString().getBytes("UTF-8"));
        StringBuilder hex = new StringBuilder();
        for (int k = 0; k < 8; k++) hex.append(String.format("%02x", hash[k]));
        return registers + ":" + hex;
    }

    /** Two joined print lists as one, sorted, so the same definitions compare equal in any order. */
    private static String joinPrints(String a, String b) {
        List<String> all = new ArrayList<>(prints(a));
        all.addAll(prints(b));
        java.util.Collections.sort(all);
        return String.join(" ", all);
    }

    /** The prints fingerprintAll joined for one signature, one per definition; none for null. */
    private static List<String> prints(String joined) {
        return joined == null ? List.of() : Arrays.asList(joined.split(" "));
    }

    /** How many of fingerprintAll's signatures have more than one definition. */
    private static int multiplyDefined(Map<String, String> prints) {
        int count = 0;
        for (String joined : prints.values()) if (joined.indexOf(' ') >= 0) count++;
        return count;
    }

    /** The items of [a] that [b] doesn't hold, counting duplicates. */
    private static <T> List<T> without(List<T> a, List<T> b) {
        List<T> left = new ArrayList<>(b);
        List<T> out = new ArrayList<>();
        for (T item : a) if (!left.remove(item)) out.add(item);
        return out;
    }

    /** Signature -> the rendered body of each of its definitions, in dex entry order, for the named methods only. */
    private static Map<String, List<List<String>>> bodiesOf(File apk, Set<String> wanted) throws Exception {
        Map<String, List<List<String>>> out = new LinkedHashMap<>();
        MultiDexContainer<? extends DexFile> container =
                DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
                for (Method m : cd.getMethods()) {
                    String s = sig(cd, m);
                    if (!wanted.contains(s)) continue;
                    List<String> body = new ArrayList<>();
                    MethodImplementation impl = m.getImplementation();
                    if (impl != null) {
                        body.add("# registers=" + impl.getRegisterCount());
                        for (Instruction i : impl.getInstructions()) body.add(render(i));
                        body.addAll(tryBlocks(impl));
                    }
                    out.computeIfAbsent(s, k -> new ArrayList<>()).add(body);
                }
            }
        }
        return out;
    }

    /** Each try block as a line, so an exception range that moved is a body that changed. */
    private static List<String> tryBlocks(MethodImplementation impl) {
        List<String> out = new ArrayList<>();
        for (TryBlock<? extends ExceptionHandler> block : impl.getTryBlocks()) {
            StringBuilder b = new StringBuilder("# try start=").append(block.getStartCodeAddress())
                    .append(" units=").append(block.getCodeUnitCount());
            for (ExceptionHandler handler : block.getExceptionHandlers()) {
                b.append(" catch(").append(handler.getExceptionType())
                        .append(")->").append(handler.getHandlerCodeAddress());
            }
            out.add(b.toString());
        }
        return out;
    }

    private static String sig(ClassDef cd, Method m) {
        StringBuilder b = new StringBuilder(cd.getType()).append("->").append(m.getName()).append('(');
        for (CharSequence p : m.getParameterTypes()) b.append(p);
        return b.append(')').append(m.getReturnType()).toString();
    }

    /** One instruction as text: opcode, registers, branch offset, literal, reference, max register. */
    private static String render(Instruction i) {
        StringBuilder b = new StringBuilder(i.getOpcode().name);
        List<String> regs = new ArrayList<>();
        int maxReg = -1;
        if (i instanceof RegisterRangeInstruction) {
            RegisterRangeInstruction r = (RegisterRangeInstruction) i;
            regs.add("v" + r.getStartRegister() + "..v" + (r.getStartRegister() + r.getRegisterCount() - 1));
            maxReg = r.getStartRegister() + r.getRegisterCount() - 1;
        } else if (i instanceof FiveRegisterInstruction) {
            FiveRegisterInstruction r = (FiveRegisterInstruction) i;
            int n = r.getRegisterCount();
            int[] all = { r.getRegisterC(), r.getRegisterD(), r.getRegisterE(), r.getRegisterF(), r.getRegisterG() };
            for (int k = 0; k < n; k++) { regs.add("v" + all[k]); maxReg = Math.max(maxReg, all[k]); }
        } else if (i instanceof ThreeRegisterInstruction) {
            ThreeRegisterInstruction r = (ThreeRegisterInstruction) i;
            regs.add("v" + r.getRegisterA());
            regs.add("v" + r.getRegisterB());
            regs.add("v" + r.getRegisterC());
            maxReg = Math.max(r.getRegisterA(), Math.max(r.getRegisterB(), r.getRegisterC()));
        } else if (i instanceof TwoRegisterInstruction) {
            TwoRegisterInstruction r = (TwoRegisterInstruction) i;
            regs.add("v" + r.getRegisterA());
            regs.add("v" + r.getRegisterB());
            maxReg = Math.max(r.getRegisterA(), r.getRegisterB());
        } else if (i instanceof OneRegisterInstruction) {
            regs.add("v" + ((OneRegisterInstruction) i).getRegisterA());
            maxReg = ((OneRegisterInstruction) i).getRegisterA();
        }
        // A wide destination names its low half and occupies the pair, so it reaches one higher
        // than it says. Only the destination: dexlib2 does not describe which sources are wide,
        // and guessing there would fail a valid narrow destination sitting above a wide source.
        if (i.getOpcode().setsWideRegister() && i instanceof OneRegisterInstruction) {
            maxReg = Math.max(maxReg, ((OneRegisterInstruction) i).getRegisterA() + 1);
        }
        if (!regs.isEmpty()) b.append(' ').append(String.join(", ", regs));
        if (i instanceof OffsetInstruction) {
            b.append(", ").append(String.format("%+d", ((OffsetInstruction) i).getCodeOffset()));
        }
        if (i instanceof WideLiteralInstruction) {
            b.append(", #").append(((WideLiteralInstruction) i).getWideLiteral());
        }
        if (i instanceof ReferenceInstruction) {
            Reference r = ((ReferenceInstruction) i).getReference();
            if (r != null) b.append(", ").append(r);
        }
        // A payload's cases and values are part of the body: a case moved to another target
        // changed nothing else, and left out of the text, the method read as untouched.
        if (i instanceof SwitchPayload) {
            for (SwitchElement e : ((SwitchPayload) i).getSwitchElements()) {
                b.append(' ').append(e.getKey()).append("->").append(String.format("%+d", e.getOffset()));
            }
        }
        if (i instanceof ArrayPayload) {
            b.append(" width=").append(((ArrayPayload) i).getElementWidth());
            for (Number n : ((ArrayPayload) i).getArrayElements()) b.append(' ').append(n);
        }
        return b.append(" |maxreg=").append(maxReg).toString();
    }

    private static final String STATUS = "Lapp/morphe/extension/hushthreads/settings/SettingsStatus;->";
    private static final String FEED = "Lcom/instagram/barcelona/feed/data/cache/BarcelonaFeedCache;";
    /**
     * The type names the live tree models of a post and of a user answer. 458 renamed both model
     * classes, so the contracts find them by these and by their constructor, as the patches do.
     */
    private static final String POST_TYPE_NAME = "XDTMediaDict", USER_TYPE_NAME = "XDTUserDict";
    /** What every live tree model's constructor takes first, ahead of the object holding its data. */
    private static final List<String> TREE_MODEL_PARAMETERS = List.of("Lcom/facebook/pando/NodeViewScope;",
            "Lcom/facebook/pando/TreeJNI;", "Lcom/instagram/common/session/UserSession;");
    private static final String ADS = "Lapp/morphe/extension/hushthreads/ads/FeedAds;->";
    /** Filter comments: its own class, the opened post's reply parser, and the schema interfaces it reads. */
    private static final String COMMENTS = "Lapp/morphe/extension/hushthreads/comments/CommentFilter;->";
    private static final String CAPTURE_REPLIES = COMMENTS + "captureResponse(Ljava/lang/Object;Ljava/lang/Object;)V";
    // Older bundles passed only the response. Keep verifying them against their own contract file.
    private static final String LEGACY_CAPTURE_REPLIES = COMMENTS + "captureResponse(Ljava/lang/Object;)V";
    /** The kept class whose parse of an opened post's answer reads its replies. 459 renamed PermalinkScreenCoordinator to RepliesListLoader. */
    private static final String PERMALINK_SCREEN = "Lcom/instagram/barcelona/permalink/data/repository/RepliesListLoader;";
    private static final String REPLIES_RESPONSE = "Lcom/instagram/api/schemas/TextAppRepliesResponseIntf;";
    private static final String THREAD = "Lcom/instagram/api/schemas/ThreadIntf;";
    private static final String THREAD_ITEM = "Lcom/instagram/api/schemas/ThreadItemIntf;";
    /** A post's own text with its entities, the schema interface its data keeps it as. */
    private static final String TEXT_WITH_ENTITIES = "Lcom/instagram/api/schemas/TextWithEntitiesIntf;";
    /** The link preview a post carries, a kept schema interface whose getUrl() keeps its name. */
    private static final String LINK_PREVIEW = "Lcom/instagram/api/schemas/LinkPreviewAttachmentIntf;";
    private static final String FILTER_PAGE = ADS + "filter(Ljava/util/List;)Ljava/util/List;";
    private static final String PERMALINK_ADS = ADS + "permalinkAds(Ljava/util/List;)Ljava/util/List;";
    private static final String PERMALINK_ADS_SOURCE = "Lcom/instagram/barcelona/sponsored/permalink/data/remote/RestPermalinkAdsRemoteDataSource;";
    private static final String CLEAN_LINK = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->sanitizeShared(Ljava/lang/String;)Ljava/lang/String;";
    private static final String POST_LINK = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->postLink(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;";
    private static final String REMEMBER_POST = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->rememberPost(Ljava/lang/Object;Ljava/lang/Object;)V";
    private static final String REMEMBERED_POST = "Lapp/morphe/extension/hushthreads/misc/LinkCleaner;->rememberedPost(Ljava/lang/Object;)Ljava/lang/Object;";
    private static final String OPEN_LINK = "Lapp/morphe/extension/hushthreads/misc/ExternalBrowser;->open(Landroid/content/Context;Ljava/lang/String;)Z";
    /** What only Threads' browser launcher logs, the string Open links in browser finds it by. */
    private static final String LAUNCHER_MESSAGE = "ThreadsBrowserLauncher: cookie injection failed; system WebView unavailable";
    /** The repository whose fetch reads a post's link. 458 renamed it from PermalinkRepository. */
    private static final String PERMALINK_REPOSITORY = "Lcom/instagram/barcelona/share/permalink/data/PermalinkUrlRepository;";
    /** Each class's interfaces, filled in with the superclasses when featureMethods is asked for them. */
    private static final Map<String, List<String>> INTERFACES = new HashMap<>();
    /** The clean build's classes by type, duplicates kept, filled in beside INTERFACES. */
    private static final Map<String, List<ClassDef>> CLEAN_CLASSES = new HashMap<>();
    private static final String ENDPOINT = "Lapp/morphe/extension/hushthreads/misc/Analytics;->endpoint(Ljava/lang/String;)Ljava/lang/String;";
    private static final String SKIP_BATCH_ALARM = "Lapp/morphe/extension/hushthreads/misc/Analytics;->skipBatchAlarm(Z)Z";
    private static final String SIGNERS = "Lapp/morphe/extension/hushthreads/misc/ThreadsSignature;->originalSigners(Landroid/content/pm/PackageInfo;)Ljava/util/List;";
    private static final String OPEN_REFUSED_TILE = "Lapp/morphe/extension/hushthreads/coexist/ShareTiles;->openRefused(ZLandroid/content/Context;Landroid/content/Intent;)Z";
    /** The share actions and the link the tiles for Instagram, Facebook and WhatsApp start their apps with. */
    private static final List<String> SHARE_TILE_ACTIONS = List.of("com.instagram.share.ADD_TO_FEED",
            "com.instagram.share.ADD_TO_REEL_THREAD", "com.facebook.reels.SHARE_TO_REEL", "https://wa.me/status");
    private static final String MESSENGER = "com.facebook.orca";
    /** Facebook's share entry, which names Messenger's tile where Redex outlined Messenger's package name. */
    private static final String FACEBOOK_SHARE_ALIAS = "com.facebook.composer.shareintent.ImplicitShareIntentHandlerDefaultAlias";
    private static final String LOGGING_URL = "https://graph.facebook.com/logging_client_events";
    private static final String RETURN_REFRESH = "Lapp/morphe/extension/hushthreads/feed/ReturnRefresh;->";
    private static final String HOLD_HOT_START = RETURN_REFRESH + "holdHotStart()Z";
    private static final String RESET_TO_FEED = RETURN_REFRESH + "resetToFeed(Z)Z";
    private static final String WARM_START = RETURN_REFRESH + "warmStart(Z)Z";
    private static final String CACHED_POSTS = RETURN_REFRESH + "cachedPosts(Z)Z";
    /** The activity every Threads screen lives in, a kept name, and the strings its return checks log. */
    private static final String BARCELONA_ACTIVITY = "Lcom/instagram/barcelona/mainactivity/BarcelonaActivity;";
    private static final String TOO_SHORT = "background_time_too_short_for_hot_start_feed_refresh";
    private static final String WALL_CLOCK = "hot_start_wall_clock_bg_elapsed_ms";
    private static final String RESET_TO_MAIN_FEED = "RESET_TO_MAIN_FEED";
    private static final String RESET_TO_HOME_FEED = "reset_to_home_feed";
    private static final String BADGE_DECISION = "badge_decision";
    private static final String HOLD_VIDEO = "Lapp/morphe/extension/hushthreads/feed/VideoAutoplay;->play(Z)Z";
    private static final String SKIP_PREFETCH = "Lapp/morphe/extension/hushthreads/feed/VideoAutoplay;->skipPrefetch(Z)Z";
    /** The key Instagram's data saver setting is stored under, and the string the video prefetch dispatcher queues under. */
    private static final String DATA_SAVER = "data_saver_mode_on";
    private static final String PREFETCH_DISPATCHER = "VideoPrefetchDispatcher.queue";
    /** Compose's notes naming Threads' video in a post and the effect that starts its player. They name the source file, so they survive Redex. */
    private static final String POST_VIDEO_NOTE = "com.instagram.barcelona.feed.post.video.PostVideo (PostVideo.kt:";
    private static final String PLAYBACK_EFFECT_NOTE = "com.instagram.video.player.compose.VideoPlaybackEffect (VideoPlaybackEffect.kt:";
    /** And Instagram's video player composable, which runs that effect. Since 455 PostVideo reaches it through a lambda. */
    private static final String VIDEO_PLAYER_NOTE = "com.instagram.video.player.compose.IgComposeVideoPlayer (IgComposeVideoPlayer.kt:";
    /** The notes of the feed post composables that put a video in a post: one on its own, and one in a carousel. */
    private static final List<String> FEED_POST_NOTES = List.of("com.instagram.barcelona.feed.post.ui.PostSingleMedia",
            "com.instagram.barcelona.feed.post.ui.PostCarousel");
    /** The notes of the composables that show a video inside a post: an Instagram post shown in a thread, a trend's preview and an ad card. */
    private static final List<String> EMBED_NOTES = List.of("com.instagram.barcelona.igmedia.InlineIgVideo",
            "com.instagram.barcelona.common.ui.mediahighlights.AutoplayingMediaHighlightVideo (TrendMediaHighlightsPreview.kt:",
            "com.instagram.barcelona.sponsored.ui.AdCard (AdCard.kt:");
    /** The note of the full-screen viewer's video composable, which plays by PostVideo's default and has to stay as Threads wrote it. */
    private static final String MEDIA_VIEWER_NOTE = "com.instagram.barcelona.feed.mediaviewer.ui.MediaViewerVideo";
    private static final String PURE_BLACK = "Lapp/morphe/extension/hushthreads/theme/PureBlack;->";
    private static final String PURE_ARGB = PURE_BLACK + "argb(J)J";
    private static final String PURE_COLOR = PURE_BLACK + "color(J)J";
    /** Compose's note in Threads' theme, the lambda that builds its colors for dark or light mode. It names the source file, so it survives Redex. */
    private static final String BDS_THEME_NOTE = "com.instagram.barcelona.bds.theme.BdsTheme.<anonymous> (BdsTheme.kt:";
    private static final String IG_PALETTE_NOTE = "com.instagram.compose.core.theme.IgTheme.<get-colors> (IgTheme.kt:";
    /** Threads' dark mode background, #101010, and white, as the ARGB literals its theme and color schemes load. */
    private static final long THREADS_DARK = 0xff101010L, THREADS_WHITE = 0xffffffffL;
    /** A color scheme's constructor takes at least this many colors and nothing else. Threads' takes 39. */
    private static final int SCHEME_COLORS = 20;
    private static final String SETTINGS_ROW = "Lapp/morphe/extension/hushthreads/settings/ThreadsSettingsRow;";
    private static final String ADD_ROW = SETTINGS_ROW + "->add(Ljava/lang/Object;)V";
    private static final String SHOW_ROW = SETTINGS_ROW + "->showRow(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;I)V";
    private static final String ROW_CLICK = "Lapp/morphe/extension/hushthreads/settings/ThreadsSettingsRow$Click;";
    private static final String FUNCTION0 = "Lkotlin/jvm/functions/Function0;";
    /**
     * Compose's notes in Threads' settings row, in the row it draws Accounts Center with, and in the
     * lambda that draws each entry of its settings list. They name the source file, so they survive Redex.
     */
    private static final String SETTINGS_ROW_NOTE = "com.instagram.barcelona.settings.SettingsRow (SettingsScreen.kt:";
    private static final String ACCOUNTS_ROW_NOTE = "com.instagram.barcelona.settings.AccountsCenterRow (SettingsScreen.kt:";
    private static final String SETTINGS_LIST_NOTE = "com.instagram.barcelona.settings.SettingsScreen.<anonymous>";
    /** The settings entry the HushThreads row goes above. Redex keeps an enum constant's name. */
    private static final String MORE_ENTRY = "MORE";
    /** Copy text on long press, which the settings patch depends on and brings into every build it's in. */
    private static final String COPY_TEXT = "Lapp/morphe/extension/hushthreads/feed/CopyText;";
    private static final String COPY_LONG_PRESS = COPY_TEXT + "->longPress(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;";
    private static final String COPY_SELECTION = COPY_TEXT + "->selection(Z)Z";
    /**
     * Compose's notes on the post row's lambdas that lay out a post's text and its link preview, and
     * on PostText remembering its text selection, inlined into PostText. They name the source file.
     */
    private static final String POST_ROW_NOTE = "com.instagram.barcelona.feed.post.ui.FeedPostRow.<anonymous>.<anonymous> (FeedPostRow.kt:";
    private static final String SELECTION_NOTE = "com.instagram.barcelona.feed.post.ui.rememberPostTextSelectionState (PostTextSelectionMode.kt:";
    /** Save photos and videos' extension: the row it puts below Copy link, its click, and the bridges to Instagram's post model. */
    private static final String SAVE_ROW = "Lapp/morphe/extension/hushthreads/download/SaveMediaRow;";
    private static final String ADD_SAVE_ROW = SAVE_ROW + "->add(Ljava/lang/Object;Ljava/lang/Object;)V";
    private static final String SAVE_SHOW_ROW = SAVE_ROW + "->showRow(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;I)V";
    private static final String SAVE_MEDIA_OF = SAVE_ROW + "->media(Ljava/lang/Object;)Ljava/lang/Object;";
    private static final String SAVE_ACTIVITY_OF = SAVE_ROW + "->activity(Ljava/lang/Object;)Landroid/app/Activity;";
    private static final String SAVE_DISMISS = SAVE_ROW + "->dismiss(Ljava/lang/Object;)V";
    private static final String SAVE_CLICK = "Lapp/morphe/extension/hushthreads/download/SaveMediaRow$Click;";
    /** The bridges to Instagram's post model: every static method it has, shipped as an empty stub only the Save patch writes. */
    private static final String INSTAGRAM_MEDIA = "Lapp/morphe/extension/hushthreads/download/InstagramMedia;";
    /** Compose's note in the lambda that draws the rows of a post's menu. It names the source file, so it survives Redex. */
    private static final String MENU_NOTE = "com.instagram.barcelona.feed.post.actionmenu.PostActionMenuSheet.<anonymous> (PostActionMenuSheet.kt:";
    /** What the menu's Copy link item says it is. A Kotlin data object's toString keeps its source name. */
    private static final String COPY_LINK = "CopyLinkAction";
    private static final String FEATURE_OBJECT = "Ljava/lang/Object;";
    private static final String ANDROID_ACTIVITY = "Landroid/app/Activity;";
    /** The models the bridges read past Media and User, which keep their names: a video's versions, a picture's sizes and one size. */
    private static final String VIDEO_VERSION = "Lcom/instagram/api/schemas/VideoVersionIntf;";
    private static final String PANDO_VIDEO_VERSION = "Lcom/instagram/api/schemas/ImmutablePandoVideoVersion;";
    private static final String IMAGE_INFO = "Lcom/instagram/model/mediasize/ImageInfo;";
    private static final String PANDO_IMAGE_INFO = "Lcom/instagram/model/mediasize/ImmutablePandoImageInfo;";
    private static final String IMAGE_URL = "Lcom/instagram/common/typedurl/ImageUrl;";

    /** Keep duplicate definitions visible: choosing whichever dex was visited last hides corruption. */
    private static Map<String, List<Method>> featureMethods(File apk, Map<String, String> parents) throws Exception {
        Map<String, List<Method>> methods = new HashMap<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (parents != null) {
                parents.put(cd.getType(), cd.getSuperclass());
                INTERFACES.put(cd.getType(), new ArrayList<>(cd.getInterfaces()));
                CLEAN_CLASSES.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(cd);
            }
            for (Method m : cd.getMethods()) methods.computeIfAbsent(sig(cd, m), k -> new ArrayList<>()).add(m);
        }
        return methods;
    }

    /**
     * A live tree model: the class [type], and its field [data] holding the object every field the
     * server sent is kept on. 458 drops the model's getters, so the patches read that object's
     * fields themselves, two reads, as the model's own field-by-hash readers do.
     */
    private record TreeModel(String type, FieldReference data) {
        String holder() {
            return data.getType();
        }

        /** The two reads that leave [field], one of the data's, in a register: the data off the model, then the field off the data. */
        List<String> reads(FieldReference field) {
            return List.of(data.toString(), field.toString());
        }
    }

    private static TreeModel postModel, userModel;

    /** The post's live tree model in the clean build, see featureTreeModel. */
    private static TreeModel featurePost() {
        if (postModel == null) postModel = featureTreeModel(POST_TYPE_NAME);
        return postModel;
    }

    /** The user's live tree model in the clean build, see featureTreeModel. */
    private static TreeModel featureUser() {
        if (userModel == null) userModel = featureTreeModel(USER_TYPE_NAME);
        return userModel;
    }

    /**
     * The live tree model answering [typeName] in the clean build, found as the patches find it: the
     * one class whose getTypeName() answers it and whose constructor takes the scope, the tree and the
     * session, then the model's data, and the one instance field holding that data, whose class
     * answers the same name. The model, its data's class and that field have to be public, since the
     * extension and hooks in other packages read them.
     */
    private static TreeModel featureTreeModel(String typeName) {
        List<ClassDef> models = new ArrayList<>();
        for (List<ClassDef> found : CLEAN_CLASSES.values()) for (ClassDef cd : found) {
            if (featureAnswersTypeName(cd, typeName) && !featureTreeConstructors(cd).isEmpty()) models.add(cd);
        }
        ClassDef model = featureOne(models, "the live tree model named " + typeName + ",");
        Set<String> holders = new TreeSet<>();
        for (Method constructor : featureTreeConstructors(model)) holders.add(constructor.getParameterTypes().get(TREE_MODEL_PARAMETERS.size()).toString());
        String holder = featureOne(new ArrayList<>(holders), model.getType() + "'s data class, which its constructors take after the session,");
        List<Field> fields = new ArrayList<>();
        for (Field f : model.getInstanceFields()) if (f.getType().equals(holder)) fields.add(f);
        Field data = featureOne(fields, model.getType() + "'s field holding its " + holder + ",");
        ClassDef holderClass = featureSaveClass(CLEAN_CLASSES, holder);
        requireFeature(featureAnswersTypeName(holderClass, typeName), holder + ", " + model.getType() + "'s data, doesn't answer " + typeName);
        requireFeature(AccessFlags.PUBLIC.isSet(model.getAccessFlags()) && AccessFlags.PUBLIC.isSet(holderClass.getAccessFlags())
                && AccessFlags.PUBLIC.isSet(data.getAccessFlags()), model.getType() + ", its " + holder + " or the field holding it isn't public");
        return new TreeModel(model.getType(), data);
    }

    /** Whether [cd]'s getTypeName() answers [typeName] and nothing else. */
    private static boolean featureAnswersTypeName(ClassDef cd, String typeName) {
        for (Method m : cd.getMethods()) {
            if (!m.getName().equals("getTypeName") || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals("Ljava/lang/String;")) continue;
            List<Instruction> body = instructions(m);
            if (body.size() == 2 && body.get(1).getOpcode() == Opcode.RETURN_OBJECT && featureIsString(body.get(0), typeName)) return true;
        }
        return false;
    }

    /** [cd]'s live tree model constructors: the scope, the tree and the session, then the model's data. */
    private static List<Method> featureTreeConstructors(ClassDef cd) {
        List<Method> found = new ArrayList<>();
        for (Method m : cd.getDirectMethods()) {
            if (!m.getName().equals("<init>") || m.getParameterTypes().size() <= TREE_MODEL_PARAMETERS.size()) continue;
            if (featureParams(m).subList(0, TREE_MODEL_PARAMETERS.size()).equals(TREE_MODEL_PARAMETERS)) found.add(m);
        }
        return found;
    }

    /**
     * The field of [model]'s data holding the server's field [name], answering [type] unless that's
     * null, found as the patches find it. The model hands a field to whoever asks by the Java hash of
     * its name, through methods taking that hash (and the model, when static) and switching on it;
     * the case for [name] reads the data off the model and the field off the data first thing. Every
     * such case has to read the same field, a public instance field of the data's own class.
     */
    private static FieldReference featureModelField(TreeModel model, String name, String type) {
        int key = name.hashCode();
        Map<String, FieldReference> fields = new TreeMap<>();
        for (Method m : featureSaveClass(CLEAN_CLASSES, model.type()).getMethods()) {
            List<String> wanted = AccessFlags.STATIC.isSet(m.getAccessFlags()) ? List.of(model.type(), "I") : List.of("I");
            if (!m.getReturnType().equals("Ljava/lang/Object;") || m.getImplementation() == null || !featureParams(m).equals(wanted)) continue;
            Layout layout = new Layout(m.getImplementation());
            List<Instruction> code = layout.instructions;
            for (int n = 0; n < code.size(); n++) {
                if (code.get(n).getOpcode() != Opcode.PACKED_SWITCH && code.get(n).getOpcode() != Opcode.SPARSE_SWITCH) continue;
                Instruction payload = layout.byAddress.get(layout.addresses.get(n) + ((OffsetInstruction) code.get(n)).getCodeOffset());
                if (!(payload instanceof SwitchPayload)) continue;
                for (SwitchElement e : ((SwitchPayload) payload).getSwitchElements()) {
                    int at = e.getKey() == key ? layout.addresses.indexOf(layout.addresses.get(n) + e.getOffset()) : -1;
                    if (at < 0 || at + 1 >= code.size()) continue;
                    Instruction data = code.get(at), read = code.get(at + 1);
                    if (data.getOpcode() != Opcode.IGET_OBJECT || read.getOpcode() != Opcode.IGET_OBJECT || !reference(data).equals(model.data().toString())
                            || ((TwoRegisterInstruction) read).getRegisterB() != registerA(data)) continue;
                    FieldReference field = (FieldReference) ((ReferenceInstruction) read).getReference();
                    if (field.getDefiningClass().equals(model.holder())) fields.put(field.toString(), field);
                }
            }
        }
        FieldReference field = featureOne(new ArrayList<>(fields.values()), "the field " + model.type() + " answers " + name + " with");
        requireFeature(type == null || field.getType().equals(type), model.type() + " answers " + name + " with " + field.getType() + ", not " + type);
        boolean open = false;
        for (Field f : featureSaveClass(CLEAN_CLASSES, model.holder()).getInstanceFields()) {
            open |= f.getName().equals(field.getName()) && f.getType().equals(field.getType()) && AccessFlags.PUBLIC.isSet(f.getAccessFlags());
        }
        requireFeature(open, field + ", which " + model.type() + " answers " + name + " with, isn't a public field of its own");
        return field;
    }

    private static void requireFeature(boolean condition, String detail) {
        if (!condition) throw new IllegalArgumentException(detail);
    }

    private static Method featureMethod(Map<String, List<Method>> methods, String signature) {
        List<Method> found = methods.getOrDefault(signature, List.of());
        requireFeature(found.size() == 1, "expected one definition of " + signature + ", found " + found.size());
        return found.get(0);
    }

    private static Method featureTarget(Map<String, List<Method>> methods,
            java.util.function.Predicate<Method> predicate, String label) {
        Method target = null;
        int count = 0;
        for (List<Method> definitions : methods.values()) for (Method m : definitions) {
            if (predicate.test(m)) { target = m; count++; }
        }
        requireFeature(count == 1, label + " has " + count + " stock candidates");
        return target;
    }

    private static String featureSig(MethodReference m) {
        return m.getDefiningClass() + "->" + m.getName() + "("
                + String.join("", m.getParameterTypes()) + ")" + m.getReturnType();
    }

    private static String reference(Instruction i) {
        return i instanceof ReferenceInstruction ? ((ReferenceInstruction) i).getReference().toString() : "";
    }

    private static boolean holds(Method m, String... strings) {
        Set<String> wanted = new HashSet<>(Arrays.asList(strings));
        for (Instruction i : instructions(m)) if (i instanceof ReferenceInstruction
                && ((ReferenceInstruction) i).getReference() instanceof StringReference) {
            wanted.remove(((StringReference) ((ReferenceInstruction) i).getReference()).getString());
        }
        return wanted.isEmpty();
    }

    private static int featureConstant(Map<String, List<Method>> methods, String name, String returns) {
        Method m = featureMethod(methods, STATUS + name + "()" + returns);
        List<Instruction> body = instructions(m);
        requireFeature(AccessFlags.STATIC.isSet(m.getAccessFlags()) && body.size() >= 2
                && (returns.equals("Z") || body.size() == 2)
                && body.get(0) instanceof WideLiteralInstruction && body.get(0) instanceof OneRegisterInstruction
                && body.get(0).getOpcode().name.startsWith("const")
                && body.get(1).getOpcode() == Opcode.RETURN
                && ((OneRegisterInstruction) body.get(0)).getRegisterA() == ((OneRegisterInstruction) body.get(1)).getRegisterA(),
                name + " is not a constant status stub");
        return Math.toIntExact(((WideLiteralInstruction) body.get(0)).getWideLiteral());
    }

    private static void featureCall(List<Instruction> body, int at, String callee, int input, int output) {
        // A hook answering a boolean hands it back with move-result, and one answering a long with
        // move-result-wide, taking the pair from [input]; the others answer an object.
        boolean wide = callee.endsWith(")J");
        Opcode result = callee.endsWith(")Z") ? Opcode.MOVE_RESULT : wide ? Opcode.MOVE_RESULT_WIDE : Opcode.MOVE_RESULT_OBJECT;
        requireFeature(at >= 0 && at + 1 < body.size() && isStaticInvoke(body.get(at).getOpcode())
                && reference(body.get(at)).equals(callee)
                && Arrays.equals(invokeRegisters(body.get(at)), wide ? new int[]{input, input + 1} : new int[]{input})
                && body.get(at + 1).getOpcode() == result
                && ((OneRegisterInstruction) body.get(at + 1)).getRegisterA() == output,
                "missing or miswired " + callee + " at instruction " + at);
    }

    /** Compare original operations separately from offsets, then check the relocated branch graph. */
    private static String featureInstruction(Instruction i) {
        if (i instanceof SwitchPayload) {
            StringBuilder keys = new StringBuilder(i.getOpcode().name);
            for (SwitchElement e : ((SwitchPayload) i).getSwitchElements()) keys.append(' ').append(e.getKey());
            return keys.toString();
        }
        String key = render(i);
        if (i instanceof OffsetInstruction) key = key.replaceFirst(java.util.regex.Pattern.quote(
                ", " + String.format("%+d", ((OffsetInstruction) i).getCodeOffset())), "");
        return key.replace("const-string/jumbo ", "const-string ").replaceFirst("^goto(?:/16|/32)?", "goto");
    }

    /**
     * The original body must survive with exactly the declared call/result insertions. Branches
     * aimed at a wrapped instruction must reach the hook first, including switch cases.
     */
    private static void featureBody(Method stock, Method patched, int prefix,
            Map<Integer, Integer> insertions, String callee) {
        featureBody(stock, patched, prefix, insertions, callee, null);
    }

    private static void featureBody(Method stock, Method patched, int prefix,
            Map<Integer, Integer> insertions, String callee, FieldReference recordedRaw) {
        featureBody(stock, patched, prefix, insertions, callee, recordedRaw, Map.of());
    }

    /** A hook longer than a call and its result: checks the one at [at] and answers its length. */
    private interface FeatureBlock {
        int check(List<Instruction> body, int at);
    }

    /**
     * A hook put in front of an original instruction whose branches skip the hook. Code inserted
     * with labels leaves a branch, case or handler aimed at that instruction landing on the
     * original, past the hook, so only the path that falls into it runs the hook.
     */
    private interface FeatureInsert extends FeatureBlock {}

    /** A hook that stands in for the original instruction it is declared at, that instruction included. */
    private interface FeatureSwap extends FeatureBlock {}

    /**
     * Where a body that should match its stock one, with nothing declared added, first changed, given
     * that the two agree up to original instruction [k]. Code added in front of instructions it
     * repeats matches them, so the change can start before [k]: as early as the first instruction
     * of the tail the two bodies still share.
     */
    private static int featureChangedAt(Layout old, Layout now, int k) {
        int shared = 0;
        while (shared < old.instructions.size() && shared < now.instructions.size()
                && featureInstruction(old.instructions.get(old.instructions.size() - 1 - shared))
                        .equals(featureInstruction(now.instructions.get(now.instructions.size() - 1 - shared)))) shared++;
        return Math.min(k, old.instructions.size() - shared);
    }

    private static void featureBody(Method stock, Method patched, int prefix,
            Map<Integer, Integer> insertions, String callee, FieldReference recordedRaw, Map<Integer, FeatureBlock> blocks) {
        featureDeclaration(stock, patched);
        requireFeature(stock.getImplementation() != null && patched.getImplementation() != null,
                featureSig(stock) + " lost its executable implementation");
        Layout old = new Layout(stock.getImplementation()), now = new Layout(patched.getImplementation());
        requireFeature(stock.getImplementation().getRegisterCount() == patched.getImplementation().getRegisterCount(),
                featureSig(stock) + " changed its register allocation");
        int[] operations = new int[old.instructions.size()];
        Map<Integer, Integer> relocated = new HashMap<>();
        int at = prefix;
        for (int k = 0; k < old.instructions.size(); k++) {
            requireFeature(at < now.instructions.size(), featureSig(stock) + " lost original instruction " + k);
            // The nop that aligns a payload comes and goes with the length of the code inserted above it.
            boolean oldPad = alignsPayload(old.instructions, k);
            if (oldPad && !alignsPayload(now.instructions, at)) {
                relocated.put(old.addresses.get(k), now.addresses.get(at));
                operations[k] = at;
                continue;
            }
            if (!oldPad && alignsPayload(now.instructions, at)) at++;
            relocated.put(old.addresses.get(k), now.addresses.get(at));
            Integer register = insertions.get(k);
            if (register != null) {
                featureCall(now.instructions, at, callee, register, register);
                at += 2;
            }
            FeatureBlock block = blocks.get(k);
            if (block instanceof FeatureSwap) {
                operations[k] = at;
                at += block.check(now.instructions, at);
                continue;
            }
            if (block != null) at += block.check(now.instructions, at);
            if (block instanceof FeatureInsert && at < now.addresses.size()) relocated.put(old.addresses.get(k), now.addresses.get(at));
            if (recordedRaw != null && old.instructions.get(k).getOpcode() == Opcode.RETURN_VOID) {
                requireFeature(at + 2 < now.instructions.size(), "raw wrapper lost its constructor recorder");
                Instruction receiver = now.instructions.get(at), value = now.instructions.get(at + 1), store = now.instructions.get(at + 2);
                int input = stock.getImplementation().getRegisterCount() - 1;
                requireFeature(receiver.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && value.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                        && store.getOpcode() == Opcode.IPUT_OBJECT
                        && ((TwoRegisterInstruction) receiver).getRegisterA() == 0 && ((TwoRegisterInstruction) receiver).getRegisterB() == input - 1
                        && ((TwoRegisterInstruction) value).getRegisterA() == 1 && ((TwoRegisterInstruction) value).getRegisterB() == input
                        && ((TwoRegisterInstruction) store).getRegisterA() == 1 && ((TwoRegisterInstruction) store).getRegisterB() == 0
                        && reference(store).equals(recordedRaw.toString()), "raw wrapper has a different constructor recorder");
                at += 3;
            }
            if (at >= now.instructions.size() || !featureInstruction(old.instructions.get(k)).equals(featureInstruction(now.instructions.get(at)))) {
                boolean declared = prefix != 0 || !insertions.isEmpty() || !blocks.isEmpty() || recordedRaw != null;
                requireFeature(false, featureSig(stock) + " changed original instruction " + (declared ? k : featureChangedAt(old, now, k)));
            }
            operations[k] = at++;
        }
        relocated.put(old.size, now.size);
        requireFeature(at == now.instructions.size(), featureSig(stock) + " contains undeclared operations");
        for (int k = 0; k < old.instructions.size(); k++) {
            Instruction before = old.instructions.get(k), after = now.instructions.get(operations[k]);
            if (!(before instanceof OffsetInstruction)) continue;
            int oldTarget = old.addresses.get(k) + ((OffsetInstruction) before).getCodeOffset();
            int newTarget = now.addresses.get(operations[k]) + ((OffsetInstruction) after).getCodeOffset();
            requireFeature(java.util.Objects.equals(relocated.get(oldTarget), newTarget),
                    featureSig(stock) + " bypasses a hook or changes a branch target");
            if (old.byAddress.get(oldTarget) instanceof SwitchPayload) {
                List<? extends SwitchElement> oldCases = ((SwitchPayload) old.byAddress.get(oldTarget)).getSwitchElements();
                List<? extends SwitchElement> newCases = ((SwitchPayload) now.byAddress.get(newTarget)).getSwitchElements();
                for (int n = 0; n < oldCases.size(); n++) {
                    int oldCase = old.addresses.get(k) + oldCases.get(n).getOffset();
                    int newCase = now.addresses.get(operations[k]) + newCases.get(n).getOffset();
                    requireFeature(java.util.Objects.equals(relocated.get(oldCase), newCase),
                            featureSig(stock) + " bypasses a hook or changes a switch target");
                }
            }
        }
        List<? extends TryBlock<? extends ExceptionHandler>> oldTries = stock.getImplementation().getTryBlocks();
        List<? extends TryBlock<? extends ExceptionHandler>> newTries = patched.getImplementation().getTryBlocks();
        List<List<String>> protectedRanges = new ArrayList<>();
        for (int side = 0; side < 2; side++) {
            List<String> ranges = new ArrayList<>(), previousHandlers = null;
            int start = -1, end = -1;
            for (TryBlock<? extends ExceptionHandler> block : side == 0 ? oldTries : newTries) {
                Integer from = block.getStartCodeAddress(), to = from + block.getCodeUnitCount();
                if (side == 0) { from = relocated.get(from); to = relocated.get(to); }
                requireFeature(from != null && to != null, featureSig(stock) + " lost an exception boundary");
                List<String> handlers = new ArrayList<>();
                for (ExceptionHandler handler : block.getExceptionHandlers()) {
                    Integer target = handler.getHandlerCodeAddress();
                    if (side == 0) target = relocated.get(target);
                    requireFeature(target != null, featureSig(stock) + " lost an exception target");
                    handlers.add(handler.getExceptionType() + "@" + target);
                }
                // A relocated protected span can exceed DEX's unsigned-short try-item limit.
                // Adjacent pieces are equivalent only when their ordered handlers are identical.
                if (from == end && handlers.equals(previousHandlers)) {
                    end = to;
                } else {
                    if (previousHandlers != null) ranges.add(start + ":" + end + ":" + previousHandlers);
                    start = from; end = to; previousHandlers = handlers;
                }
            }
            if (previousHandlers != null) ranges.add(start + ":" + end + ":" + previousHandlers);
            protectedRanges.add(ranges);
        }
        requireFeature(protectedRanges.get(0).equals(protectedRanges.get(1)),
                featureSig(stock) + " changed a protected range or ordered exception handlers");
    }

    /** Whether [body] at [index] is the nop dex puts before a payload to align it. */
    private static boolean alignsPayload(List<Instruction> body, int index) {
        if (index + 1 >= body.size() || body.get(index).getOpcode() != Opcode.NOP) return false;
        Opcode next = body.get(index + 1).getOpcode();
        return next == Opcode.PACKED_SWITCH_PAYLOAD || next == Opcode.SPARSE_SWITCH_PAYLOAD || next == Opcode.ARRAY_PAYLOAD;
    }

    private static void featureHostCalls(Map<String, List<Method>> methods, String callee, Map<String, Integer> expected) {
        Map<String, Integer> found = new TreeMap<>();
        for (List<Method> definitions : methods.values()) for (Method m : definitions) {
            if (m.getDefiningClass().startsWith(OWN)) continue;
            int count = callSites(instructions(m), callee).size();
            if (count > 0) found.merge(featureSig(m), count, Integer::sum);
        }
        requireFeature(found.equals(expected), callee + " host calls differ: expected " + expected + ", found " + found);
    }

    /**
     * The merge's parameters, each a type or the start of one, as the patch's fingerprint names them.
     * 455 added the Set after the page, which renamed its lambda $2$2, and 458 a second Function0
     * after the first.
     */
    private static final List<String> MERGE_PARAMETERS = List.of("L", "Ljava/lang/Integer;", "Ljava/lang/String;", "Ljava/lang/String;",
            "Ljava/util/List;", "Ljava/util/Set;", "L", FUNCTION0, FUNCTION0, "Lkotlin/jvm/functions/Function3;", "Z");

    private static Method featureMerge(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> m.getDefiningClass().equals(FEED)
                && m.getReturnType().equals("Ljava/lang/Object;") && m.getParameterTypes().size() == MERGE_PARAMETERS.size()
                && java.util.stream.IntStream.range(0, MERGE_PARAMETERS.size())
                        .allMatch(n -> m.getParameterTypes().get(n).toString().startsWith(MERGE_PARAMETERS.get(n)))
                && instructions(m).stream().anyMatch(i -> reference(i).startsWith(FEED.substring(0, FEED.length() - 1)
                        + "$addAndSaveItemsFromFeedFetchSuccess$2$2;-><init>(")), "feed merge");
    }

    /**
     * The feed item's own getter for its post, read off the merge as the patches read it: a
     * no-argument invoke-virtual answering the post's model, on a receiver the merge last wrote by a
     * cast to the getter's own class.
     */
    private static MethodReference featureStockMedia(Map<String, List<Method>> clean) {
        String post = featurePost().type();
        List<Instruction> body = instructions(featureMerge(clean));
        Map<String, MethodReference> getters = new TreeMap<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            if ((i.getOpcode() != Opcode.INVOKE_VIRTUAL && i.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference m)
                    || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals(post) || m.getDefiningClass().equals(post)) continue;
            int receiver = invokeRegisters(i)[0];
            Instruction last = null;
            for (int n = k - 1; n >= 0 && last == null; n--) {
                Instruction w = body.get(n);
                if (w.getOpcode().setsRegister() && (registerA(w) == receiver || w.getOpcode().setsWideRegister() && registerA(w) == receiver - 1)) last = w;
            }
            if (last != null && last.getOpcode() == Opcode.CHECK_CAST && reference(last).equals(m.getDefiningClass())) getters.put(featureSig(m), m);
        }
        return featureOne(new ArrayList<>(getters.values()), "stock feed-item post getter");
    }

    private static MethodReference featureFeedPage(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method merge = featureMerge(clean);
        int parameter = merge.getImplementation().getRegisterCount() - merge.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        for (int n = 0; n < 4; n++) parameter += slots(merge.getParameterTypes().get(n).toString());
        Method actual = featureMethod(patched, featureSig(merge));
        featureCall(instructions(actual), 0, FILTER_PAGE, parameter, parameter);
        featureBody(merge, actual, 2, Map.of(), FILTER_PAGE);
        featureHostCalls(patched, FILTER_PAGE, Map.of(featureSig(merge), 1));

        Method getter = featureMethod(patched, ADS + "itemMedia(Ljava/lang/Object;)Ljava/lang/Object;");
        List<Instruction> g = instructions(getter);
        requireFeature(g.size() == 8 && g.get(0).getOpcode() == Opcode.INSTANCE_OF
                && g.get(1).getOpcode() == Opcode.IF_EQZ && g.get(2).getOpcode() == Opcode.CHECK_CAST
                && g.get(3).getOpcode() == Opcode.INVOKE_VIRTUAL
                && g.get(4).getOpcode() == Opcode.MOVE_RESULT_OBJECT && g.get(5).getOpcode() == Opcode.RETURN_OBJECT
                && g.get(6).getOpcode() == Opcode.CONST_4 && g.get(7).getOpcode() == Opcode.RETURN_OBJECT,
                "itemMedia is still a stub or has a different typed-accessor shape");
        MethodReference mediaGetter = (MethodReference) ((ReferenceInstruction) g.get(3)).getReference();
        String owner = mediaGetter.getDefiningClass(), post = featurePost().type();
        requireFeature(mediaGetter.getParameterTypes().isEmpty() && mediaGetter.getReturnType().equals(post)
                && !owner.equals(post) && reference(g.get(0)).equals(owner) && reference(g.get(2)).equals(owner)
                && callSites(instructions(merge), featureSig(mediaGetter)).size() > 0,
                "itemMedia does not call the feed item's stock post getter");
        Method declared = featureMethod(clean, featureSig(mediaGetter));
        requireFeature(!AccessFlags.STATIC.isSet(declared.getAccessFlags()), "itemMedia's getter is not an instance method");
        featureBody(declared, featureMethod(patched, featureSig(declared)), 0, Map.of(), "");
        int input = getter.getImplementation().getRegisterCount() - 1;
        requireFeature(((TwoRegisterInstruction) g.get(0)).getRegisterA() == 0
                && ((TwoRegisterInstruction) g.get(0)).getRegisterB() == input
                && ((OneRegisterInstruction) g.get(1)).getRegisterA() == 0
                && ((OneRegisterInstruction) g.get(2)).getRegisterA() == input
                && Arrays.equals(invokeRegisters(g.get(3)), new int[]{input})
                && ((OneRegisterInstruction) g.get(4)).getRegisterA() == 0
                && ((OneRegisterInstruction) g.get(5)).getRegisterA() == 0
                && ((WideLiteralInstruction) g.get(6)).getWideLiteral() == 0
                && ((OneRegisterInstruction) g.get(6)).getRegisterA() == 0
                && ((OneRegisterInstruction) g.get(7)).getRegisterA() == 0, "itemMedia uses the wrong registers");
        Layout getterLayout = new Layout(getter.getImplementation());
        requireFeature(getterLayout.addresses.get(1) + ((OffsetInstruction) g.get(1)).getCodeOffset()
                == getterLayout.addresses.get(6), "itemMedia's non-item branch does not return null");
        requireFeature(AccessFlags.STATIC.isSet(getter.getAccessFlags())
                && getter.getImplementation().getTryBlocks().isEmpty(), "itemMedia is not an unprotected static accessor");
        return mediaGetter;
    }

    private static void featureFeed(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureFeedPage(clean, patched);
        String post = featurePost().type();
        Method ad = featureMethod(patched, ADS + "isAd(Ljava/lang/Object;)Z");
        List<Instruction> a = instructions(ad);
        requireFeature(a.size() == 4 && a.get(0).getOpcode() == Opcode.CHECK_CAST && reference(a.get(0)).equals(post)
                && a.get(1).getOpcode() == Opcode.INVOKE_VIRTUAL && a.get(2).getOpcode() == Opcode.MOVE_RESULT
                && a.get(3).getOpcode() == Opcode.RETURN, "isAd is still a stub or lacks the post check");
        MethodReference adCall = (MethodReference) ((ReferenceInstruction) a.get(1)).getReference();
        Method adMethod = featureMethod(clean, featureSig(adCall));
        requireFeature(adCall.getDefiningClass().equals(post) && adCall.getParameterTypes().isEmpty()
                && adCall.getReturnType().equals("Z") && !AccessFlags.STATIC.isSet(adMethod.getAccessFlags()),
                "isAd calls a different post method");
        Method injected = featureTarget(clean, m -> AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("Z") && m.getParameterTypes().size() == 1
                && instructions(m).stream().anyMatch(i -> i instanceof WideLiteralInstruction
                        && (int) ((WideLiteralInstruction) i).getWideLiteral() == 0x8669a9b0)
                && instructions(m).stream().anyMatch(i -> i instanceof WideLiteralInstruction
                        && (int) ((WideLiteralInstruction) i).getWideLiteral() == "injected".hashCode()), "injected ad check");
        List<Instruction> predicate = instructions(adMethod);
        List<Integer> checks = callSites(predicate, featureSig(injected));
        requireFeature(checks.size() == 1 && checks.get(0) == predicate.size() - 3
                && isStaticInvoke(predicate.get(predicate.size() - 3).getOpcode())
                && predicate.get(predicate.size() - 2).getOpcode() == Opcode.MOVE_RESULT
                && predicate.get(predicate.size() - 1).getOpcode() == Opcode.RETURN
                && ((OneRegisterInstruction) predicate.get(predicate.size() - 2)).getRegisterA()
                        == ((OneRegisterInstruction) predicate.get(predicate.size() - 1)).getRegisterA()
                && adMethod.getImplementation().getTryBlocks().isEmpty()
                && predicate.subList(0, predicate.size() - 1).stream().allMatch(i -> i.getOpcode().canContinue()
                        && !(i instanceof OffsetInstruction)), "isAd does not directly return the injected ad result");
        featureBody(adMethod, featureMethod(patched, featureSig(adMethod)), 0, Map.of(), "");
        featureBody(injected, featureMethod(patched, featureSig(injected)), 0, Map.of(), "");
        int adInput = ad.getImplementation().getRegisterCount() - 1;
        requireFeature(((OneRegisterInstruction) a.get(0)).getRegisterA() == adInput
                && Arrays.equals(invokeRegisters(a.get(1)), new int[]{adInput})
                && ((OneRegisterInstruction) a.get(2)).getRegisterA() == ((OneRegisterInstruction) a.get(3)).getRegisterA(),
                "isAd uses the wrong receiver or result");
        // A build whose extension can't take an opened post's ads out predates that hook.
        if (patched.containsKey(PERMALINK_ADS)) featurePermalinkAds(clean, patched);
    }

    private static void featureLiveChats(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        MethodReference mediaGetter = featureFeedPage(clean, patched);
        String owner = mediaGetter.getDefiningClass();
        Method unitType = featureMethod(patched, ADS + "itemUnitType(Ljava/lang/Object;)Ljava/lang/Object;");
        List<Instruction> u = instructions(unitType);
        requireFeature(u.size() == 7 && u.get(0).getOpcode() == Opcode.INSTANCE_OF
                && u.get(1).getOpcode() == Opcode.IF_EQZ && u.get(2).getOpcode() == Opcode.CHECK_CAST
                && u.get(3).getOpcode() == Opcode.IGET_OBJECT && u.get(4).getOpcode() == Opcode.RETURN_OBJECT
                && u.get(5).getOpcode() == Opcode.CONST_4 && u.get(6).getOpcode() == Opcode.RETURN_OBJECT,
                "itemUnitType is still a stub or has a different typed-accessor shape");
        FieldReference field = (FieldReference) ((ReferenceInstruction) u.get(3)).getReference();
        requireFeature(reference(u.get(0)).equals(owner) && reference(u.get(2)).equals(owner)
                && field.getDefiningClass().equals(owner),
                "itemUnitType does not read the feed item's unit type field");
        int input = unitType.getImplementation().getRegisterCount() - 1;
        requireFeature(((TwoRegisterInstruction) u.get(0)).getRegisterA() == 0
                && ((TwoRegisterInstruction) u.get(0)).getRegisterB() == input
                && ((OneRegisterInstruction) u.get(1)).getRegisterA() == 0
                && ((OneRegisterInstruction) u.get(2)).getRegisterA() == input
                && ((TwoRegisterInstruction) u.get(3)).getRegisterA() == 0
                && ((TwoRegisterInstruction) u.get(3)).getRegisterB() == input
                && ((OneRegisterInstruction) u.get(4)).getRegisterA() == 0
                && ((WideLiteralInstruction) u.get(5)).getWideLiteral() == 0
                && ((OneRegisterInstruction) u.get(5)).getRegisterA() == 0
                && ((OneRegisterInstruction) u.get(6)).getRegisterA() == 0,
                "itemUnitType uses the wrong registers");
        Layout unitLayout = new Layout(unitType.getImplementation());
        requireFeature(unitLayout.addresses.get(1) + ((OffsetInstruction) u.get(1)).getCodeOffset()
                == unitLayout.addresses.get(5), "itemUnitType's non-item branch does not return null");
        requireFeature(AccessFlags.STATIC.isSet(unitType.getAccessFlags())
                && unitType.getImplementation().getTryBlocks().isEmpty(),
                "itemUnitType is not an unprotected static accessor");
        Method enumInit = featureTarget(clean, m -> m.getDefiningClass().equals(field.getType())
                && m.getName().equals("<clinit>"), "feed unit type enum initializer");
        requireFeature(holds(enumInit, "LIVE_CHAT_IN_FEED_UNIT", "text_app_live_chat_in_feed_unit"),
                "feed unit type enum " + field.getType() + " lacks LIVE_CHAT_IN_FEED_UNIT");
    }

    /**
     * An opened post's ads: the fetcher builds its one result from the list it read the ads into,
     * and that list goes through the extension right before the result is made. A branch into the
     * new-instance would skip the hook, so featureBody wants every way in to land on the hook.
     */
    private static void featurePermalinkAds(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method fetch = featureTarget(clean, m -> m.getDefiningClass().equals(PERMALINK_ADS_SOURCE)
                && holds(m, "text_feed/threads_permalink_ads/"), "opened post ad fetcher");
        List<Instruction> body = instructions(fetch);
        List<Integer> sites = new ArrayList<>();
        for (int k = 1; k + 1 < body.size(); k++) {
            Instruction made = body.get(k - 1), init = body.get(k), back = body.get(k + 1);
            if (init.getOpcode() != Opcode.INVOKE_DIRECT || !(((ReferenceInstruction) init).getReference() instanceof MethodReference)) continue;
            MethodReference ctor = (MethodReference) ((ReferenceInstruction) init).getReference();
            int[] args = invokeRegisters(init);
            if (ctor.getName().equals("<init>") && String.join("", ctor.getParameterTypes()).equals("Ljava/util/List;I")
                    && made.getOpcode() == Opcode.NEW_INSTANCE && reference(made).equals(ctor.getDefiningClass())
                    && ((OneRegisterInstruction) made).getRegisterA() == args[0]
                    && back.getOpcode() == Opcode.RETURN_OBJECT && ((OneRegisterInstruction) back).getRegisterA() == args[0]) sites.add(k - 1);
        }
        requireFeature(sites.size() == 1, "opened post ad fetcher builds " + sites.size() + " results from a List");
        int made = sites.get(0);
        int[] args = invokeRegisters(body.get(made + 1));
        requireFeature(args[1] != args[0], "opened post ad fetcher builds its result from itself");
        featureBody(fetch, featureMethod(patched, featureSig(fetch)), 0, Map.of(made, args[1]), PERMALINK_ADS);
        featureHostCalls(patched, PERMALINK_ADS, Map.of(featureSig(fetch), 1));
    }

    private static final String FEATURE_STRING = "Ljava/lang/String;";
    private static final String SUGGESTED_WIRE = "suggested_users";
    private static final String KICKSTART_WIRE = "text_app_suggested_users_kickstart_unit";
    private static final String STRING_EQUALS = "Ljava/lang/String;->equals(Ljava/lang/Object;)Z";
    private static final String CHAINING_WIRE = "suggested_users_chaining_";
    private static final String STRING_STARTS_WITH = "Ljava/lang/String;->startsWith(Ljava/lang/String;)Z";
    private static final String RECORDED_RAW = "hushthreadsSuggestedUsersRaw";

    private record FeatureUse(int index, int register) {}
    private record ParsedFeatureValue(int result, String parser) {}

    /** Stock value provenance follows copies and both branch arms; a write kills the old value.
     * Catch edges carry the value before the throwing instruction writes its result. */
    private static final class FeatureFlow {
        final Method method;
        final Layout layout;
        final List<List<Integer>> normal = new ArrayList<>(), exceptional = new ArrayList<>();
        /** The handlers of every try each instruction sits in, whether or not it can throw: code a hook puts in front of it can. */
        final List<List<Integer>> guarded = new ArrayList<>();

        FeatureFlow(Method method) {
            this.method = method;
            requireFeature(method.getImplementation() != null, featureSig(method) + " has no body");
            layout = new Layout(method.getImplementation());
            Map<Integer, Integer> indices = new HashMap<>();
            for (int n = 0; n < layout.instructions.size(); n++) indices.put(layout.addresses.get(n), n);
            for (int n = 0; n < layout.instructions.size(); n++) {
                Instruction i = layout.instructions.get(n);
                int address = layout.addresses.get(n);
                List<Integer> targets = new ArrayList<>(), handlers = new ArrayList<>();
                if (i.getOpcode().canContinue()) targets.add(address + i.getCodeUnits());
                if (i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA) {
                    int target = address + ((OffsetInstruction) i).getCodeOffset();
                    if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                        Instruction payload = layout.byAddress.get(target);
                        requireFeature(payload instanceof SwitchPayload, "stock parser has no switch payload");
                        for (SwitchElement e : ((SwitchPayload) payload).getSwitchElements()) targets.add(address + e.getOffset());
                    } else targets.add(target);
                }
                for (TryBlock<? extends ExceptionHandler> t : method.getImplementation().getTryBlocks()) {
                    if (address < t.getStartCodeAddress() || address >= t.getStartCodeAddress() + t.getCodeUnitCount()) continue;
                    for (ExceptionHandler h : t.getExceptionHandlers()) handlers.add(h.getHandlerCodeAddress());
                }
                List<Integer> caught = handlers.stream().map(indices::get).filter(java.util.Objects::nonNull).distinct().toList();
                normal.add(targets.stream().map(indices::get).filter(java.util.Objects::nonNull).distinct().toList());
                exceptional.add(i.getOpcode().canThrow() ? caught : List.of());
                guarded.add(caught);
            }
        }

        Set<FeatureUse> uses(int definition, int register) {
            if (definition >= 0) register = ((OneRegisterInstruction) layout.instructions.get(definition)).getRegisterA();
            Deque<FeatureUse> work = new ArrayDeque<>();
            if (definition < 0) work.add(new FeatureUse(0, register));
            else for (int next : normal.get(definition)) work.add(new FeatureUse(next, register));
            Set<FeatureUse> visited = new HashSet<>(), used = new HashSet<>();
            while (!work.isEmpty()) {
                FeatureUse use = work.removeFirst();
                if (!visited.add(use)) continue;
                Instruction i = layout.instructions.get(use.index());
                for (int[] read : valueReads(i)) if (read[0] == use.register()) used.add(use);
                if (isPlainInvoke(i.getOpcode())) for (int argument : invokeRegisters(i)) if (argument == use.register()) used.add(use);
                boolean copy = (i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                        || i.getOpcode() == Opcode.MOVE_OBJECT_16) && ((TwoRegisterInstruction) i).getRegisterB() == use.register();
                int destination = i.getOpcode().setsRegister() ? ((OneRegisterInstruction) i).getRegisterA() : -1;
                boolean killed = i.getOpcode() != Opcode.CHECK_CAST && (destination == use.register()
                        || i.getOpcode().setsWideRegister() && destination + 1 == use.register());
                for (int next : normal.get(use.index())) {
                    if (!killed) work.add(new FeatureUse(next, use.register()));
                    if (copy) work.add(new FeatureUse(next, ((OneRegisterInstruction) i).getRegisterA()));
                }
                for (int next : exceptional.get(use.index())) work.add(new FeatureUse(next, use.register()));
            }
            return used;
        }

        /** A must-analysis: intersect provenance at joins instead of accepting one alias path. */
        boolean parameterOnEveryPath(int use, int register, int parameter) {
            return sourceOnEveryPath(-1, parameter, use, register, false);
        }

        boolean parsedOnEveryPath(int definition, int use, int register) {
            return sourceOnEveryPath(definition, -1, use, register, true);
        }

        /**
         * Whether [register] holds the boolean [parameter] arrived in at [use] on every path: as it
         * arrived, through narrow moves, or as the 0 or 1 Compose writes when a caller leaves it out.
         */
        boolean booleanOnEveryPath(int use, int register, int parameter) {
            BitSet[] before = new BitSet[layout.instructions.size()];
            before[0] = new BitSet(method.getImplementation().getRegisterCount());
            before[0].set(parameter);
            Deque<Integer> work = new ArrayDeque<>(List.of(0));
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                Instruction i = layout.instructions.get(n);
                BitSet input = before[n], output = (BitSet) input.clone();
                if (i.getOpcode().setsRegister()) {
                    int destination = ((OneRegisterInstruction) i).getRegisterA();
                    boolean copy = i.getOpcode() == Opcode.MOVE || i.getOpcode() == Opcode.MOVE_FROM16 || i.getOpcode() == Opcode.MOVE_16;
                    boolean literal = (i.getOpcode() == Opcode.CONST_4 || i.getOpcode() == Opcode.CONST_16 || i.getOpcode() == Opcode.CONST)
                            && (((WideLiteralInstruction) i).getWideLiteral() == 0 || ((WideLiteralInstruction) i).getWideLiteral() == 1);
                    output.set(destination, literal || copy && input.get(((TwoRegisterInstruction) i).getRegisterB()));
                    if (i.getOpcode().setsWideRegister()) output.clear(destination + 1);
                }
                for (int next : normal.get(n)) if (mergeSource(before, next, output)) work.add(next);
                // A throwing instruction's destination is written only along its normal edge.
                for (int next : exceptional.get(n)) if (mergeSource(before, next, input)) work.add(next);
            }
            return before[use] != null && before[use].get(register);
        }

        private List<List<Integer>> into, thrownInto;

        /**
         * The writes of [register] that reach the instruction at [use], -1 standing for a path from
         * the entry that writes none. A throwing instruction writes nothing along its handler edge.
         * It's the patches' ReachingWrites.reaching.
         */
        Set<Integer> reaching(int use, int register) {
            if (into == null) {
                into = new ArrayList<>();
                thrownInto = new ArrayList<>();
                for (int n = 0; n < layout.instructions.size(); n++) { into.add(new ArrayList<>()); thrownInto.add(new ArrayList<>()); }
                for (int n = 0; n < layout.instructions.size(); n++) {
                    for (int next : normal.get(n)) into.get(next).add(n);
                    for (int next : exceptional.get(n)) thrownInto.get(next).add(n);
                }
            }
            Set<Integer> writes = new TreeSet<>();
            Set<List<Integer>> seen = new HashSet<>();
            Deque<List<Integer>> work = new ArrayDeque<>();
            java.util.function.IntConsumer before = at -> {
                if (at == 0) writes.add(-1);
                for (int from : into.get(at)) if (seen.add(List.of(from, 0))) work.add(List.of(from, 0));
                for (int from : thrownInto.get(at)) if (seen.add(List.of(from, 1))) work.add(List.of(from, 1));
            };
            before.accept(use);
            while (!work.isEmpty()) {
                List<Integer> step = work.removeFirst();
                Instruction i = layout.instructions.get(step.get(0));
                boolean writesIt = i.getOpcode().setsRegister() && i instanceof OneRegisterInstruction
                        && (registerA(i) == register || i.getOpcode().setsWideRegister() && registerA(i) + 1 == register);
                if (step.get(1) == 0 && writesIt) writes.add(step.get(0)); else before.accept(step.get(0));
            }
            return writes;
        }

        /**
         * The one instruction whose value [register] holds at [use] on every path, followed back
         * through narrow moves, as {its index, the register it wrote}, or {-1, the register} for the
         * value the method got. Null when paths disagree.
         */
        int[] origin(int use, int register) {
            while (true) {
                Set<Integer> writes = reaching(use, register);
                if (writes.size() != 1) return null;
                int write = writes.iterator().next();
                if (write < 0) return new int[]{-1, register};
                Instruction i = layout.instructions.get(write);
                if (i.getOpcode() != Opcode.MOVE && i.getOpcode() != Opcode.MOVE_FROM16 && i.getOpcode() != Opcode.MOVE_16) return new int[]{write, register};
                use = write;
                register = ((TwoRegisterInstruction) i).getRegisterB();
            }
        }

        /**
         * The instructions that can read [register] once the one at [index] has run, before
         * something writes it again, on every path. Reads are over-counted as Pure black dark
         * mode's patch counts them: a named register is read unless it's the plain destination,
         * and a wide instruction's registers count with the one above. A throwing instruction
         * writes nothing, so its handlers see the value.
         */
        List<Integer> readsAfter(int index, int register) {
            List<Integer> starts = new ArrayList<>(normal.get(index));
            starts.addAll(exceptional.get(index));
            return reads(starts, register, exceptional);
        }

        /**
         * The instructions that can read [register] on a path from the one at [index], that one
         * included, before something writes it again: empty when code put in front of it may
         * write the register for itself. It's the patches' RegisterLiveness.liveInto, which the
         * fixture tests hold each hook's scratch registers to: reads count as [readsAfter] counts
         * them, and inside a try a handler's reads count before an instruction's own write even
         * where it can't throw, since the code put in front of it can.
         */
        List<Integer> readsFrom(int index, int register) {
            return reads(List.of(index), register, guarded);
        }

        /** The reads of [register] on a path from [starts] before a write, a handler in [handlers] seeing the value from before it. */
        private List<Integer> reads(List<Integer> starts, int register, List<List<Integer>> handlers) {
            Set<Integer> reads = new TreeSet<>();
            BitSet seen = new BitSet();
            Deque<Integer> work = new ArrayDeque<>();
            for (int next : starts) if (!seen.get(next)) { seen.set(next); work.add(next); }
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                Instruction i = layout.instructions.get(n);
                String name = i.getOpcode().name;
                boolean wide = name.contains("wide") || name.contains("long") || name.contains("double");
                boolean plainWrite = i.getOpcode().setsRegister() && !name.endsWith("/2addr") && i.getOpcode() != Opcode.CHECK_CAST;
                List<Integer> named = namedRegisters(i);
                for (int k = plainWrite ? 1 : 0; k < named.size(); k++) {
                    if (named.get(k) == register || wide && named.get(k) + 1 == register) reads.add(n);
                }
                List<Integer> next = new ArrayList<>(handlers.get(n));
                boolean writes = i.getOpcode().setsRegister() && i instanceof OneRegisterInstruction
                        && (registerA(i) == register || i.getOpcode().setsWideRegister() && registerA(i) + 1 == register);
                if (!writes) next.addAll(normal.get(n));
                for (int k : next) if (!seen.get(k)) { seen.set(k); work.add(k); }
            }
            return new ArrayList<>(reads);
        }

        boolean sourceOnEveryPath(int definition, int parameter, int use, int register, boolean allowNull) {
            BitSet[] before = new BitSet[layout.instructions.size()];
            before[0] = new BitSet(method.getImplementation().getRegisterCount());
            if (parameter >= 0) before[0].set(parameter);
            Deque<Integer> work = new ArrayDeque<>(List.of(0));
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                Instruction i = layout.instructions.get(n);
                BitSet input = before[n], output = (BitSet) input.clone();
                if (i.getOpcode().setsRegister() && i.getOpcode() != Opcode.CHECK_CAST) {
                    int destination = ((OneRegisterInstruction) i).getRegisterA();
                    boolean copy = i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                            || i.getOpcode() == Opcode.MOVE_OBJECT_16;
                    boolean explicitNull = allowNull && (i.getOpcode() == Opcode.CONST_4 || i.getOpcode() == Opcode.CONST_16
                            || i.getOpcode() == Opcode.CONST || i.getOpcode() == Opcode.CONST_HIGH16)
                            && ((WideLiteralInstruction) i).getWideLiteral() == 0;
                    output.set(destination, n == definition || explicitNull || copy && input.get(((TwoRegisterInstruction) i).getRegisterB()));
                    if (i.getOpcode().setsWideRegister()) output.clear(destination + 1);
                }
                for (int next : normal.get(n)) if (mergeSource(before, next, output)) work.add(next);
                // A throwing instruction's destination is written only along its normal edge.
                for (int next : exceptional.get(n)) if (mergeSource(before, next, input)) work.add(next);
            }
            return before[use] != null && before[use].get(register);
        }

        /** A missing Raw model supplies a null lookup key; a present model must supply its field. */
        boolean lookupOnEveryPath(int definition, int use, int register, int parameter) {
            BitSet[][] values = new BitSet[layout.instructions.size()][3], nulls = new BitSet[layout.instructions.size()][3];
            values[0][0] = new BitSet();
            nulls[0][0] = new BitSet();
            Deque<int[]> work = new ArrayDeque<>(List.of(new int[]{0, 0}));
            while (!work.isEmpty()) {
                int[] state = work.removeFirst();
                int at = state[0], rawState = state[1]; // 0 unknown, 1 absent, 2 present.
                Instruction instruction = layout.instructions.get(at);
                BitSet input = values[at][rawState], zeroInput = nulls[at][rawState];
                BitSet output = (BitSet) input.clone(), zeroOutput = (BitSet) zeroInput.clone();
                if (instruction.getOpcode().setsRegister() && instruction.getOpcode() != Opcode.CHECK_CAST) {
                    int destination = ((OneRegisterInstruction) instruction).getRegisterA();
                    boolean copy = instruction.getOpcode() == Opcode.MOVE_OBJECT || instruction.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                            || instruction.getOpcode() == Opcode.MOVE_OBJECT_16;
                    boolean zero = (instruction.getOpcode() == Opcode.CONST_4 || instruction.getOpcode() == Opcode.CONST_16
                            || instruction.getOpcode() == Opcode.CONST || instruction.getOpcode() == Opcode.CONST_HIGH16)
                            && ((WideLiteralInstruction) instruction).getWideLiteral() == 0;
                    int source = copy ? ((TwoRegisterInstruction) instruction).getRegisterB() : -1;
                    output.set(destination, at == definition || copy && input.get(source));
                    zeroOutput.set(destination, zero || copy && zeroInput.get(source));
                    if (instruction.getOpcode().setsWideRegister()) {
                        output.clear(destination + 1);
                        zeroOutput.clear(destination + 1);
                    }
                }
                boolean test = (instruction.getOpcode() == Opcode.IF_EQZ || instruction.getOpcode() == Opcode.IF_NEZ)
                        && parameterOnEveryPath(at, ((OneRegisterInstruction) instruction).getRegisterA(), parameter);
                int target = test ? layout.addresses.get(at) + ((OffsetInstruction) instruction).getCodeOffset() : -1;
                for (int next : normal.get(at)) {
                    for (int nextState : test ? new int[]{1, 2} : new int[]{rawState}) {
                        if (test) {
                            if (rawState != 0 && rawState != nextState) continue;
                            boolean jump = (nextState == 1) == (instruction.getOpcode() == Opcode.IF_EQZ);
                            int destination = jump ? target : layout.addresses.get(at) + instruction.getCodeUnits();
                            if (layout.addresses.get(next) != destination) continue;
                        }
                        if (mergeLookup(values, nulls, next, nextState, output, zeroOutput)) work.add(new int[]{next, nextState});
                    }
                }
                for (int next : exceptional.get(at)) {
                    if (mergeLookup(values, nulls, next, rawState, input, zeroInput)) work.add(new int[]{next, rawState});
                }
            }
            boolean reaches = false;
            for (int state = 0; state < 3; state++) if (values[use][state] != null) {
                reaches = true;
                if (!values[use][state].get(register) && !(state == 1 && nulls[use][state].get(register))) return false;
            }
            return reaches;
        }

        private static boolean mergeLookup(BitSet[][] values, BitSet[][] nulls, int at, int state, BitSet value, BitSet zero) {
            if (values[at][state] == null) {
                values[at][state] = (BitSet) value.clone();
                nulls[at][state] = (BitSet) zero.clone();
                return true;
            }
            BitSet merged = (BitSet) values[at][state].clone(), zeroMerged = (BitSet) nulls[at][state].clone();
            merged.and(value);
            zeroMerged.and(zero);
            if (merged.equals(values[at][state]) && zeroMerged.equals(nulls[at][state])) return false;
            values[at][state] = merged;
            nulls[at][state] = zeroMerged;
            return true;
        }

        private static boolean mergeSource(BitSet[] before, int at, BitSet incoming) {
            if (before[at] == null) {
                before[at] = (BitSet) incoming.clone();
                return true;
            }
            BitSet joined = (BitSet) before[at].clone();
            joined.and(incoming);
            if (joined.equals(before[at])) return false;
            before[at] = joined;
            return true;
        }

        int string(String value) {
            List<Integer> matches = new ArrayList<>();
            for (int n = 0; n < layout.instructions.size(); n++) {
                Instruction i = layout.instructions.get(n);
                if (i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof StringReference
                        && reference(i).equals(value)) matches.add(n);
            }
            return featureOne(matches, "stock string " + value);
        }

        boolean reachableWithoutEdge(int target, int edgeFrom, int edgeTo) {
            Deque<Integer> work = new ArrayDeque<>(List.of(0));
            Set<Integer> visited = new HashSet<>();
            while (!work.isEmpty()) {
                int at = work.removeFirst();
                if (!visited.add(at)) continue;
                if (at == target) return true;
                for (int next : normal.get(at)) if (at != edgeFrom || next != edgeTo) work.add(next);
                work.addAll(exceptional.get(at));
            }
            return false;
        }

        ParsedFeatureValue parsed(String key, String type) {
            List<Instruction> body = layout.instructions;
            int literal = string(key);
            Set<FeatureUse> keyUses = uses(literal, -1);
            int comparison = featureOne(keyUses.stream().map(FeatureUse::index).distinct()
                    .filter(n -> reference(body.get(n)).equals(STRING_EQUALS)).toList(), key + " comparison");
            int[] arguments = invokeRegisters(body.get(comparison));
            int keyRegister = featureOne(keyUses.stream().filter(use -> use.index() == comparison
                    && Arrays.stream(arguments).anyMatch(register -> register == use.register()))
                    .map(FeatureUse::register).distinct().toList(), key + " comparison key register");
            requireFeature(arguments.length == 2 && sourceOnEveryPath(literal, -1, comparison, keyRegister, false),
                    "JSON key " + key + " does not preserve its exact literal on every comparison path");
            requireFeature(comparison + 3 < body.size() && body.get(comparison + 1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(comparison + 2).getOpcode() == Opcode.IF_EQZ
                    && ((OneRegisterInstruction) body.get(comparison + 1)).getRegisterA()
                    == ((OneRegisterInstruction) body.get(comparison + 2)).getRegisterA(), key + " has no direct key branch");
            int join = featureOne(normal.get(comparison + 2).stream().filter(n -> n != comparison + 3).toList(), key + " branch join");
            Set<Integer> branch = new HashSet<>();
            Deque<Integer> work = new ArrayDeque<>(List.of(comparison + 3));
            while (!work.isEmpty()) {
                int n = work.removeFirst();
                if (n != join && branch.add(n)) work.addAll(normal.get(n));
            }
            List<ParsedFeatureValue> values = new ArrayList<>();
            for (int n : branch) {
                Instruction i = body.get(n);
                if (!(i instanceof ReferenceInstruction) || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)
                        || !isPlainInvoke(i.getOpcode()) || n + 1 >= body.size() || body.get(n + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
                MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
                if (!call.getParameterTypes().equals(method.getParameterTypes())) continue;
                if (type.equals(FEATURE_STRING)) {
                    if (call.getReturnType().equals(type)) values.add(new ParsedFeatureValue(n + 1, null));
                } else if (n > 0 && n + 2 < body.size() && !isStaticInvoke(i.getOpcode())
                        && call.getName().equals("parseFromJsonParser") && call.getReturnType().equals("Ljava/lang/Object;")
                        && body.get(n + 2).getOpcode() == Opcode.CHECK_CAST && reference(body.get(n + 2)).equals(type)
                        && ((OneRegisterInstruction) body.get(n + 2)).getRegisterA() == ((OneRegisterInstruction) body.get(n + 1)).getRegisterA()
                        && body.get(n - 1).getOpcode() == Opcode.SGET_OBJECT
                        && ((OneRegisterInstruction) body.get(n - 1)).getRegisterA() == invokeRegisters(i)[0]) {
                    FieldReference loader = (FieldReference) ((ReferenceInstruction) body.get(n - 1)).getReference();
                    values.add(new ParsedFeatureValue(n + 1, loader.getType()));
                }
            }
            ParsedFeatureValue value = featureOne(values, "typed JSON value for " + key);
            int reader = value.result() - 1;
            requireFeature(!reachableWithoutEdge(reader, comparison + 2, comparison + 3),
                    "JSON key " + key + " true edge does not control its typed reader");
            requireFeature(method.getParameterTypes().size() == 1 && slots(method.getParameterTypes().get(0)) == 1,
                    key + " has no single JSON input parameter");
            int parameter = method.getImplementation().getRegisterCount() - 1;
            int[] readerArguments = invokeRegisters(body.get(reader));
            int input = isStaticInvoke(body.get(reader).getOpcode()) ? 0 : 1;
            requireFeature(readerArguments.length == input + 1 && parameterOnEveryPath(reader, readerArguments[input], parameter),
                    "JSON key " + key + " typed reader does not preserve the original JSON input on every path");
            return value;
        }
    }

    private static void featureDeclaration(Method stock, Method patched) {
        requireFeature(featureSig(stock).equals(featureSig(patched)) && stock.getAccessFlags() == patched.getAccessFlags()
                && stock.getAnnotations().equals(patched.getAnnotations())
                && stock.getHiddenApiRestrictions().equals(patched.getHiddenApiRestrictions()),
                featureSig(stock) + " changed its method declaration");
        requireFeature(stock.getParameters().size() == patched.getParameters().size(), featureSig(stock) + " changed its parameters");
        for (int n = 0; n < stock.getParameters().size(); n++) {
            var before = stock.getParameters().get(n);
            var after = patched.getParameters().get(n);
            requireFeature(before.getType().equals(after.getType())
                    && java.util.Objects.equals(before.getName(), after.getName())
                    && java.util.Objects.equals(before.getSignature(), after.getSignature())
                    && before.getAnnotations().equals(after.getAnnotations()), featureSig(stock) + " changed parameter " + n);
        }
    }

    private static void featureFieldDeclaration(Field stock, Field patched) {
        requireFeature(stock.toString().equals(patched.toString()) && stock.getAccessFlags() == patched.getAccessFlags()
                && java.util.Objects.equals(stock.getInitialValue(), patched.getInitialValue())
                && stock.getAnnotations().equals(patched.getAnnotations())
                && stock.getHiddenApiRestrictions().equals(patched.getHiddenApiRestrictions()),
                "stock card field declaration changed: " + stock);
    }

    private static <T> T featureOne(List<T> values, String label) {
        requireFeature(values.size() == 1, label + " has " + values.size() + " candidates");
        return values.get(0);
    }

    private static Map<String, ClassDef> featureClasses(File apk, Set<String> wanted) throws Exception {
        Map<String, ClassDef> classes = new HashMap<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (wanted.contains(cd.getType())) requireFeature(classes.put(cd.getType(), cd) == null, "duplicate stock class " + cd.getType());
        }
        requireFeature(classes.keySet().equals(wanted), "missing stock card classes " + wanted);
        return classes;
    }

    private static Field featureField(ClassDef owner, FieldReference reference, boolean enumConstant) {
        List<Field> fields = new ArrayList<>();
        for (Field field : owner.getFields()) if (field.getName().equals(reference.getName()) && field.getType().equals(reference.getType())) fields.add(field);
        Field field = featureOne(fields, "stock field " + reference);
        requireFeature(AccessFlags.PUBLIC.isSet(field.getAccessFlags())
                && AccessFlags.STATIC.isSet(field.getAccessFlags()) == enumConstant
                && (!enumConstant || AccessFlags.FINAL.isSet(field.getAccessFlags()) && AccessFlags.ENUM.isSet(field.getAccessFlags())),
                "inaccessible stock card field " + reference);
        return field;
    }

    private static FieldReference featureEnum(Method initializer, String wire, String name, String enumType) {
        FeatureFlow flow = new FeatureFlow(initializer);
        List<Instruction> body = flow.layout.instructions;
        Set<FeatureUse> names = flow.uses(flow.string(name), -1);
        List<Integer> constructors = flow.uses(flow.string(wire), -1).stream().filter(use -> {
            Instruction i = body.get(use.index());
            if (!isPlainInvoke(i.getOpcode()) || !(i instanceof ReferenceInstruction)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) return false;
            MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
            int[] registers = invokeRegisters(i);
            return call.getDefiningClass().equals(enumType) && call.getName().equals("<init>") && call.getReturnType().equals("V")
                    && call.getParameterTypes().equals(List.of(FEATURE_STRING, "I", FEATURE_STRING)) && registers.length == 4
                    && registers[3] == use.register() && names.contains(new FeatureUse(use.index(), registers[1]));
        }).map(FeatureUse::index).distinct().toList();
        int constructor = featureOne(constructors, "enum construction for " + wire);
        int receiver = invokeRegisters(body.get(constructor))[0], allocation = -1;
        for (int n = 0; n < constructor; n++) if (body.get(n).getOpcode().setsRegister()
                && ((OneRegisterInstruction) body.get(n)).getRegisterA() == receiver) allocation = n;
        requireFeature(allocation >= 0 && body.get(allocation).getOpcode() == Opcode.NEW_INSTANCE
                && reference(body.get(allocation)).equals(enumType), "enum construction receiver is not allocated for " + wire);
        return featureOne(flow.uses(allocation, -1).stream().filter(use -> body.get(use.index()).getOpcode() == Opcode.SPUT_OBJECT
                && ((OneRegisterInstruction) body.get(use.index())).getRegisterA() == use.register())
                .map(use -> (FieldReference) ((ReferenceInstruction) body.get(use.index())).getReference())
                .filter(field -> field.getDefiningClass().equals(enumType) && field.getType().equals(enumType)).distinct().toList(), "enum field for " + wire);
    }

    /** Code that holds the parsed feed item: the parser itself, or a static helper it hands the item to, with the item's uses there. */
    private record ItemScope(FeatureFlow flow, Set<FeatureUse> items) {}

    /**
     * The static method [call] makes, with the register each argument arrives in, or null when it
     * isn't one in the app that takes exactly the words the call hands it.
     */
    private static Map.Entry<Method, int[]> featureStaticHelper(Map<String, List<Method>> clean, Instruction call) {
        if (!isStaticInvoke(call.getOpcode()) || !(((ReferenceInstruction) call).getReference() instanceof MethodReference reference)) return null;
        List<Method> found = clean.getOrDefault(featureSig(reference), List.of());
        if (found.size() != 1 || !AccessFlags.STATIC.isSet(found.get(0).getAccessFlags()) || found.get(0).getImplementation() == null) return null;
        Method helper = found.get(0);
        int words = helper.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        int[] registers = invokeRegisters(call);
        if (words != registers.length) return null;
        int[] arrivals = new int[words];
        for (int k = 0; k < words; k++) arrivals[k] = helper.getImplementation().getRegisterCount() - words + k;
        return Map.entry(helper, arrivals);
    }

    /**
     * The parser's scope and one for each static helper it hands the item to. 457's Redex moved the
     * parser's last stores into such helpers, and one of them builds the wrapper from the slots it
     * reads back off the item.
     */
    private static List<ItemScope> featureItemScopes(Map<String, List<Method>> clean, FeatureFlow root, Set<FeatureUse> receivers) {
        List<ItemScope> scopes = new ArrayList<>(List.of(new ItemScope(root, receivers)));
        Set<String> seen = new HashSet<>();
        List<Instruction> body = root.layout.instructions;
        for (int call = 0; call < body.size(); call++) {
            if (!isStaticInvoke(body.get(call).getOpcode())) continue;
            int[] registers = invokeRegisters(body.get(call));
            List<Integer> itemAt = new ArrayList<>();
            for (int k = 0; k < registers.length; k++) if (receivers.contains(new FeatureUse(call, registers[k]))) itemAt.add(k);
            if (itemAt.isEmpty()) continue;
            Map.Entry<Method, int[]> helper = featureStaticHelper(clean, body.get(call));
            if (helper == null || !seen.add(featureSig(helper.getKey()))) continue;
            FeatureFlow flow = new FeatureFlow(helper.getKey());
            Set<FeatureUse> items = new HashSet<>();
            for (int k : itemAt) items.addAll(flow.uses(-1, helper.getValue()[k]));
            scopes.add(new ItemScope(flow, items));
        }
        return scopes;
    }

    private static FieldReference featureSlot(Map<String, List<Method>> clean, FeatureFlow flow, ParsedFeatureValue value, String owner,
            String model, Set<FeatureUse> receivers, int allocation) {
        Set<FeatureUse> uses = flow.uses(value.result(), -1);
        List<FieldReference> direct = uses.stream().filter(use -> {
            Instruction i = flow.layout.instructions.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && receivers.contains(new FeatureUse(use.index(), ((TwoRegisterInstruction) i).getRegisterB()));
        }).map(use -> (FieldReference) ((ReferenceInstruction) flow.layout.instructions.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(owner) && f.getType().equals(model)).distinct().toList();
        FieldReference slot = direct.isEmpty() ? featureOutlinedSlot(clean, flow, value, owner, model, receivers, uses) : featureOne(direct, "item-owned JSON slot");
        for (int n = 0; n < flow.layout.instructions.size(); n++) {
            Instruction i = flow.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IPUT_OBJECT || !reference(i).equals(slot.toString())) continue;
            TwoRegisterInstruction store = (TwoRegisterInstruction) i;
            requireFeature(flow.parsedOnEveryPath(value.result(), n, store.getRegisterA())
                    && flow.sourceOnEveryPath(allocation, -1, n, store.getRegisterB(), false),
                    "JSON slot does not preserve its exact parsed result or explicit null on every path: " + slot);
        }
        return slot;
    }

    /**
     * The item field a static helper stores the parsed value in, when the parser hands the helper
     * the value and the item instead of storing it itself, as 457's does with the kickstart unit's.
     * The parser hands over the parsed value itself, or null, on every path, and the helper stores
     * only that parameter, into only the item it was handed.
     */
    private static FieldReference featureOutlinedSlot(Map<String, List<Method>> clean, FeatureFlow flow, ParsedFeatureValue value, String owner,
            String model, Set<FeatureUse> receivers, Set<FeatureUse> uses) {
        List<Instruction> body = flow.layout.instructions;
        FeatureUse handOff = featureOne(uses.stream().filter(use -> isStaticInvoke(body.get(use.index()).getOpcode())
                && Arrays.stream(invokeRegisters(body.get(use.index()))).anyMatch(r -> receivers.contains(new FeatureUse(use.index(), r)))).toList(),
                "item-owned JSON slot");
        int[] registers = invokeRegisters(body.get(handOff.index()));
        int valueAt = featureOne(java.util.stream.IntStream.range(0, registers.length).boxed().filter(k -> registers[k] == handOff.register()).toList(),
                "parsed value handed to its item helper");
        int itemAt = featureOne(java.util.stream.IntStream.range(0, registers.length).boxed()
                .filter(k -> receivers.contains(new FeatureUse(handOff.index(), registers[k]))).toList(), "item handed to the slot's helper");
        Map.Entry<Method, int[]> helper = featureStaticHelper(clean, body.get(handOff.index()));
        requireFeature(helper != null, reference(body.get(handOff.index())) + " isn't one static method taking what the parser hands it");
        int valueIn = helper.getValue()[valueAt], itemIn = helper.getValue()[itemAt];
        FeatureFlow helperFlow = new FeatureFlow(helper.getKey());
        List<Instruction> code = helperFlow.layout.instructions;
        Set<FeatureUse> items = helperFlow.uses(-1, itemIn);
        FieldReference slot = featureOne(helperFlow.uses(-1, valueIn).stream().filter(use -> {
            Instruction i = code.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && items.contains(new FeatureUse(use.index(), ((TwoRegisterInstruction) i).getRegisterB()));
        }).map(use -> (FieldReference) ((ReferenceInstruction) code.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(owner) && f.getType().equals(model)).distinct().toList(),
                "item-owned JSON slot in " + featureSig(helper.getKey()));
        requireFeature(flow.parsedOnEveryPath(value.result(), handOff.index(), handOff.register()),
                "the parser doesn't hand its item helper the exact parsed result or explicit null on every path: " + slot);
        for (int n = 0; n < code.size(); n++) {
            Instruction i = code.get(n);
            if (i.getOpcode() != Opcode.IPUT_OBJECT || !reference(i).equals(slot.toString())) continue;
            TwoRegisterInstruction store = (TwoRegisterInstruction) i;
            requireFeature(helperFlow.sourceOnEveryPath(-1, valueIn, n, store.getRegisterA(), true)
                    && helperFlow.parameterOnEveryPath(n, store.getRegisterB(), itemIn),
                    "the item helper's JSON slot doesn't hold the value and item it was handed on every path: " + slot);
        }
        return slot;
    }

    private static MethodReference featureWrapper(List<ItemScope> scopes, FieldReference slot, String model) {
        List<MethodReference> wrappers = new ArrayList<>();
        for (ItemScope scope : scopes) {
            FeatureFlow flow = scope.flow();
            for (int n = 0; n < flow.layout.instructions.size(); n++) {
                Instruction i = flow.layout.instructions.get(n);
                if (i.getOpcode() != Opcode.IGET_OBJECT || !reference(i).equals(slot.toString())) continue;
                for (FeatureUse use : flow.uses(n, -1)) {
                    Instruction call = flow.layout.instructions.get(use.index());
                    if (!isPlainInvoke(call.getOpcode()) || !(call instanceof ReferenceInstruction)
                            || !(((ReferenceInstruction) call).getReference() instanceof MethodReference)) continue;
                    MethodReference target = (MethodReference) ((ReferenceInstruction) call).getReference();
                    int[] args = invokeRegisters(call);
                    if (target.getName().equals("<init>") && target.getParameterTypes().equals(List.of(model))
                            && args.length == 2 && args[1] == use.register()) wrappers.add(target);
                }
            }
        }
        return featureOne(wrappers.stream().distinct().toList(), "wrapper consuming " + slot);
    }

    /** Resolve the selected content from the allocation that consumes each target raw slot.
     * A populated raw slot alone does not prove the vendor selected it as the active card. */
    private static FieldReference featureActiveContent(List<ItemScope> scopes, FieldReference slot, MethodReference wrapper, String item) {
        Set<FieldReference> stores = new HashSet<>();
        for (ItemScope scope : scopes) {
            FeatureFlow flow = scope.flow();
            Set<Integer> constructors = new HashSet<>();
            List<Instruction> body = flow.layout.instructions;
            for (int n = 0; n < body.size(); n++) {
                if (body.get(n).getOpcode() != Opcode.IGET_OBJECT || !reference(body.get(n)).equals(slot.toString())) continue;
                for (FeatureUse use : flow.uses(n, -1)) {
                    Instruction call = body.get(use.index());
                    if (isPlainInvoke(call.getOpcode()) && reference(call).equals(featureSig(wrapper))
                            && invokeRegisters(call).length == 2 && invokeRegisters(call)[1] == use.register()) constructors.add(use.index());
                }
            }
            for (int n = 0; n < body.size(); n++) {
                if (body.get(n).getOpcode() != Opcode.NEW_INSTANCE || !reference(body.get(n)).equals(wrapper.getDefiningClass())) continue;
                Set<FeatureUse> allocations = flow.uses(n, -1);
                boolean constructs = allocations.stream().anyMatch(use -> constructors.contains(use.index())
                        && invokeRegisters(body.get(use.index()))[0] == use.register());
                if (!constructs) continue;
                for (FeatureUse use : allocations) {
                    Instruction i = body.get(use.index());
                    if (i.getOpcode() != Opcode.IPUT_OBJECT || ((TwoRegisterInstruction) i).getRegisterA() != use.register()
                            || !scope.items().contains(new FeatureUse(use.index(), ((TwoRegisterInstruction) i).getRegisterB()))) continue;
                    FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
                    if (field.getDefiningClass().equals(item) && field.getType().startsWith("L")) stores.add(field);
                }
            }
        }
        return featureOne(new ArrayList<>(stores), "active content field consuming " + slot);
    }

    private static void featureRecordableWrapper(Method wrapper, String model) {
        requireFeature(wrapper.getParameterTypes().equals(List.of(model)) && !AccessFlags.STATIC.isSet(wrapper.getAccessFlags())
                && wrapper.getReturnType().equals("V") && wrapper.getImplementation() != null, "raw wrapper constructor signature changed");
        int input = wrapper.getImplementation().getRegisterCount() - 1;
        requireFeature(input - 1 >= 2 && wrapper.getImplementation().getTryBlocks().isEmpty(), "raw wrapper has no safe unprotected recorder registers");
        boolean returns = false;
        for (Instruction i : wrapper.getImplementation().getInstructions()) {
            if (i.getOpcode() == Opcode.RETURN_VOID) returns = true;
            if (!i.getOpcode().setsRegister()) continue;
            int destination = ((OneRegisterInstruction) i).getRegisterA();
            int last = destination + (i.getOpcode().setsWideRegister() ? 1 : 0);
            requireFeature(last < input - 1 || destination > input, "raw wrapper overwrites its original receiver or parameter");
        }
        requireFeature(returns, "raw wrapper has no constructor return to record");
    }

    private static void featurePreserveCards(Map<String, ClassDef> before, Map<String, ClassDef> after,
            Map<String, List<Method>> patched, Method wrapper, Field recordedRaw) {
        for (String owner : before.keySet()) {
            ClassDef stock = before.get(owner), actual = after.get(owner);
            requireFeature(stock.getAccessFlags() == actual.getAccessFlags() && java.util.Objects.equals(stock.getSuperclass(), actual.getSuperclass())
                    && stock.getInterfaces().equals(actual.getInterfaces()) && java.util.Objects.equals(stock.getSourceFile(), actual.getSourceFile())
                    && stock.getAnnotations().equals(actual.getAnnotations()), "stock card class declaration changed: " + owner);
            Map<String, Field> fields = new HashMap<>(), actualFields = new HashMap<>();
            for (Field field : stock.getFields()) requireFeature(fields.put(field.toString(), field) == null, "duplicate stock card field: " + field);
            if (recordedRaw != null && owner.equals(wrapper.getDefiningClass())) fields.put(recordedRaw.toString(), recordedRaw);
            for (Field field : actual.getFields()) requireFeature(actualFields.put(field.toString(), field) == null, "duplicate patched card field: " + field);
            requireFeature(fields.keySet().equals(actualFields.keySet()), "stock card fields changed: " + owner);
            for (String field : fields.keySet()) featureFieldDeclaration(fields.get(field), actualFields.get(field));
            Set<String> methods = new HashSet<>(), actualMethods = new HashSet<>();
            for (Method m : actual.getMethods()) actualMethods.add(featureSig(m));
            for (Method m : stock.getMethods()) {
                methods.add(featureSig(m));
                Method p = featureMethod(patched, featureSig(m));
                if (m.getImplementation() == null) {
                    featureDeclaration(m, p);
                    requireFeature(p.getImplementation() == null, "stock card declaration changed: " + featureSig(m));
                } else featureBody(m, p, 0, Map.of(), "", recordedRaw != null && featureSig(m).equals(featureSig(wrapper)) ? recordedRaw : null);
            }
            requireFeature(methods.equals(actualMethods), "stock card methods added or removed: " + owner);
        }
    }

    /**
     * The id field of the row Threads builds on the phone after a follow. Stock methods that load
     * [CHAINING_WIRE] hand the SUGGESTED_USERS kind, on every path, to one item constructor taking
     * one kind and one String, and that constructor stores its String parameter in this field.
     */
    private static FieldReference featureChainingId(Map<String, List<Method>> clean, String item, String enumType, FieldReference suggestedKind) {
        Set<String> constructors = new TreeSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getImplementation() == null || !holds(m, CHAINING_WIRE)) continue;
            FeatureFlow flow = new FeatureFlow(m);
            List<Instruction> code = flow.layout.instructions;
            for (int at = 0; at < code.size(); at++) {
                Instruction call = code.get(at);
                if (call.getOpcode() != Opcode.INVOKE_DIRECT && call.getOpcode() != Opcode.INVOKE_DIRECT_RANGE) continue;
                MethodReference callee = (MethodReference) ((ReferenceInstruction) call).getReference();
                if (!callee.getDefiningClass().equals(item) || !callee.getName().equals("<init>")) continue;
                List<String> types = callee.getParameterTypes().stream().map(CharSequence::toString).toList();
                if (java.util.Collections.frequency(types, enumType) != 1 || java.util.Collections.frequency(types, FEATURE_STRING) != 1) continue;
                int word = 1;
                for (int k = 0; k < types.indexOf(enumType); k++) word += slots(types.get(k));
                int register = invokeRegisters(call)[word], site = at;
                List<Integer> loads = new ArrayList<>();
                for (int n = 0; n < code.size(); n++) if (code.get(n).getOpcode() == Opcode.SGET_OBJECT
                        && reference(code.get(n)).equals(suggestedKind.toString()) && flow.uses(n, -1).contains(new FeatureUse(site, register))) loads.add(n);
                if (loads.isEmpty()) continue;
                int load = featureOne(loads, "SUGGESTED_USERS load for the chaining row in " + featureSig(m));
                requireFeature(flow.sourceOnEveryPath(load, -1, at, register, false), "chaining row kind is not SUGGESTED_USERS on every path in " + featureSig(m));
                constructors.add(featureSig(callee));
            }
        }
        Method constructor = featureMethod(clean, featureOne(new ArrayList<>(constructors), "chaining row constructor"));
        List<String> types = constructor.getParameterTypes().stream().map(CharSequence::toString).toList();
        int thisRegister = constructor.getImplementation().getRegisterCount() - 1 - types.stream().mapToInt(DexDiff::slots).sum();
        int parameterRegister = thisRegister + 1;
        for (int n = 0; n < types.indexOf(FEATURE_STRING); n++) parameterRegister += slots(types.get(n));
        FeatureFlow flow = new FeatureFlow(constructor);
        int parameter = parameterRegister;
        FieldReference field = featureOne(flow.uses(-1, parameter).stream().filter(use -> {
            Instruction i = flow.layout.instructions.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && ((TwoRegisterInstruction) i).getRegisterB() == thisRegister;
        }).map(use -> (FieldReference) ((ReferenceInstruction) flow.layout.instructions.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(item) && f.getType().equals(FEATURE_STRING)).distinct().toList(), "chaining row id field");
        for (int n = 0; n < flow.layout.instructions.size(); n++) {
            Instruction i = flow.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IPUT_OBJECT || !reference(i).equals(field.toString())) continue;
            requireFeature(flow.parameterOnEveryPath(n, ((TwoRegisterInstruction) i).getRegisterA(), parameter)
                    && flow.parameterOnEveryPath(n, ((TwoRegisterInstruction) i).getRegisterB(), thisRegister),
                    "chaining row id writer does not store the constructor's String on every path");
        }
        return field;
    }

    /** Card fields are resolved from stock JSON keys, constructor arguments and enum allocation.
     * The generated predicate must then match every guard, receiver, branch and result register. */
    private static void featureSuggested(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        MethodReference media = featureFeedPage(clean, patched);
        String item = media.getDefiningClass();
        Method kind = featureTarget(clean, m -> m.getDefiningClass().equals(item) && m.getParameterTypes().isEmpty()
                && m.getReturnType().startsWith("L") && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && holds(m, "feedItemType"), "feedItemType getter");
        String enumType = kind.getReturnType();
        Method initializer = featureMethod(clean, enumType + "-><clinit>()V");
        FieldReference suggestedKind = featureEnum(initializer, SUGGESTED_WIRE, "SUGGESTED_USERS", enumType);
        FieldReference kickstartKind = featureEnum(initializer, KICKSTART_WIRE, "KICKSTART_FEED_UNIT", enumType);
        Method constructor = featureTarget(clean, m -> m.getName().equals("<init>") && m.getReturnType().equals("V")
                && holds(m, "XDTSuggestedUsers"), "raw suggestion constructor");
        String model = constructor.getDefiningClass();
        Method parser = featureTarget(clean, m -> m.getName().equals("unsafeParseFromJson") && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().size() == 1 && holds(m, SUGGESTED_WIRE, KICKSTART_WIRE), "suggestion response parser");
        FeatureFlow root = new FeatureFlow(parser);
        int allocation = featureOne(java.util.stream.IntStream.range(0, root.layout.instructions.size()).boxed()
                .filter(n -> root.layout.instructions.get(n).getOpcode() == Opcode.NEW_INSTANCE
                        && reference(root.layout.instructions.get(n)).equals(item)).toList(), "parsed feed-item allocation");
        Set<FeatureUse> receivers = root.uses(allocation, -1);
        ParsedFeatureValue suggested = root.parsed(SUGGESTED_WIRE, model), kickstart = root.parsed(KICKSTART_WIRE, model);
        FieldReference suggestedSlot = featureSlot(clean, root, suggested, item, model, receivers, allocation);
        FieldReference kickstartSlot = featureSlot(clean, root, kickstart, item, model, receivers, allocation);
        List<ItemScope> scopes = featureItemScopes(clean, root, receivers);
        requireFeature(!suggestedSlot.equals(kickstartSlot) && suggested.parser().equals(kickstart.parser()), "card slots are not distinct with one raw parser");
        Method rawParser = featureTarget(clean, m -> m.getDefiningClass().equals(suggested.parser()) && m.getName().equals("unsafeParseFromJson")
                && m.getReturnType().equals("Ljava/lang/Object;") && m.getParameterTypes().equals(parser.getParameterTypes()) && holds(m, "netego_type"), "raw netego_type parser");
        FeatureFlow raw = new FeatureFlow(rawParser);
        ParsedFeatureValue rawValue = raw.parsed("netego_type", FEATURE_STRING);
        Set<Integer> arguments = new HashSet<>();
        for (FeatureUse use : raw.uses(rawValue.result(), -1)) {
            Instruction call = raw.layout.instructions.get(use.index());
            if (!isPlainInvoke(call.getOpcode()) || !reference(call).equals(featureSig(constructor))) continue;
            int[] args = invokeRegisters(call);
            int word = 1;
            for (int n = 0; n < constructor.getParameterTypes().size(); n++) {
                CharSequence parameter = constructor.getParameterTypes().get(n);
                if (word < args.length && args[word] == use.register() && parameter.equals(FEATURE_STRING)) arguments.add(n);
                word += slots(parameter);
            }
        }
        int argument = featureOne(new ArrayList<>(arguments), "netego_type constructor argument");
        int argumentWord = 1;
        for (int n = 0; n < argument; n++) argumentWord += slots(constructor.getParameterTypes().get(n));
        for (int n = 0; n < raw.layout.instructions.size(); n++) {
            Instruction i = raw.layout.instructions.get(n);
            if (!isPlainInvoke(i.getOpcode()) || !reference(i).equals(featureSig(constructor))) continue;
            int[] args = invokeRegisters(i);
            requireFeature(argumentWord < args.length && raw.parsedOnEveryPath(rawValue.result(), n, args[argumentWord]),
                    "netego_type constructor argument does not preserve its exact parsed result or explicit null on every path");
        }
        int thisRegister = constructor.getImplementation().getRegisterCount() - 1 - constructor.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        int parameterRegister = thisRegister + 1;
        for (int n = 0; n < argument; n++) parameterRegister += slots(constructor.getParameterTypes().get(n));
        FeatureFlow modelFlow = new FeatureFlow(constructor);
        FieldReference rawType = featureOne(modelFlow.uses(-1, parameterRegister).stream().filter(use -> {
            Instruction i = modelFlow.layout.instructions.get(use.index());
            return i.getOpcode() == Opcode.IPUT_OBJECT && ((TwoRegisterInstruction) i).getRegisterA() == use.register()
                    && ((TwoRegisterInstruction) i).getRegisterB() == thisRegister;
        }).map(use -> (FieldReference) ((ReferenceInstruction) modelFlow.layout.instructions.get(use.index())).getReference())
                .filter(f -> f.getDefiningClass().equals(model) && f.getType().equals(FEATURE_STRING)).distinct().toList(), "constructor-owned netego_type field");
        List<Integer> rawStores = new ArrayList<>();
        for (int n = 0; n < modelFlow.layout.instructions.size(); n++) {
            Instruction i = modelFlow.layout.instructions.get(n);
            if (i.getOpcode() == Opcode.IPUT_OBJECT && reference(i).equals(rawType.toString())) rawStores.add(n);
        }
        int rawStore = featureOne(rawStores, "single netego_type constructor writer");
        TwoRegisterInstruction rawWrite = (TwoRegisterInstruction) modelFlow.layout.instructions.get(rawStore);
        requireFeature(modelFlow.parameterOnEveryPath(rawStore, rawWrite.getRegisterB(), thisRegister)
                && modelFlow.parameterOnEveryPath(rawStore, rawWrite.getRegisterA(), parameterRegister),
                "netego_type writer does not preserve the parsed constructor parameter on every path");
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().equals(model) || featureSig(m).equals(featureSig(constructor))) continue;
            requireFeature(instructions(m).stream().noneMatch(i -> i.getOpcode() == Opcode.IPUT_OBJECT && reference(i).equals(rawType.toString())),
                    "netego_type has another model writer: " + featureSig(m));
        }
        MethodReference wrapperCall = featureWrapper(scopes, suggestedSlot, model);
        requireFeature(featureSig(wrapperCall).equals(featureSig(featureWrapper(scopes, kickstartSlot, model))), "card slots use different wrappers");
        Method wrapper = featureMethod(clean, featureSig(wrapperCall));
        FieldReference activeContent = featureActiveContent(scopes, suggestedSlot, wrapperCall, item);
        requireFeature(activeContent.equals(featureActiveContent(scopes, kickstartSlot, wrapperCall, item)), "card slots do not select one active content field");
        featureRecordableWrapper(wrapper, model);
        FeatureFlow wrapperFlow = new FeatureFlow(wrapper);
        Set<Integer> mapReads = new HashSet<>();
        for (int n = 0; n < wrapperFlow.layout.instructions.size(); n++) {
            Instruction i = wrapperFlow.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IGET_OBJECT || !reference(i).equals(rawType.toString())) continue;
            for (FeatureUse use : wrapperFlow.uses(n, -1)) {
                int at = use.index();
                Instruction call = wrapperFlow.layout.instructions.get(at);
                if (reference(call).equals("Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;") && invokeRegisters(call)[1] == use.register()
                        && at + 2 < wrapperFlow.layout.instructions.size() && wrapperFlow.layout.instructions.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && wrapperFlow.layout.instructions.get(at + 2).getOpcode() == Opcode.CHECK_CAST
                        && reference(wrapperFlow.layout.instructions.get(at + 2)).equals(enumType)
                        && ((OneRegisterInstruction) wrapperFlow.layout.instructions.get(at + 1)).getRegisterA()
                        == ((OneRegisterInstruction) wrapperFlow.layout.instructions.get(at + 2)).getRegisterA()) {
                    int input = wrapper.getImplementation().getRegisterCount() - 1;
                    requireFeature(wrapperFlow.parameterOnEveryPath(n, ((TwoRegisterInstruction) i).getRegisterB(), input)
                            && wrapperFlow.lookupOnEveryPath(n, at, invokeRegisters(call)[1], input),
                            "raw netego_type lookup does not preserve its original raw tag on every path");
                    mapReads.add(at);
                }
            }
        }
        requireFeature(mapReads.size() == 1, "raw netego_type does not select the wrapper's feed enum");
        Set<String> owners = Set.of(item, enumType, model, parser.getDefiningClass(), rawParser.getDefiningClass(), wrapper.getDefiningClass());
        Map<String, ClassDef> before = featureClasses(cleanApk, owners), after = featureClasses(patchedApk, owners);
        String wrapperType = wrapper.getDefiningClass();
        List<Field> captureFields = new ArrayList<>();
        for (Field field : before.get(wrapperType).getFields()) requireFeature(!field.getName().equals(RECORDED_RAW), "stock wrapper already has a recording field");
        for (Field field : after.get(wrapperType).getFields()) if (field.getName().equals(RECORDED_RAW)) captureFields.add(field);
        Field recordedRaw = featureOne(captureFields, "owned raw-wrapper recording field");
        requireFeature(recordedRaw.getType().equals(model) && recordedRaw.getAccessFlags() == (AccessFlags.PUBLIC.getValue() | AccessFlags.FINAL.getValue())
                && recordedRaw.getInitialValue() == null && recordedRaw.getAnnotations().isEmpty()
                && recordedRaw.getHiddenApiRestrictions().isEmpty(), "raw-wrapper recording field has a different declaration");
        requireFeature(before.get(enumType).getSuperclass().equals("Ljava/lang/Enum;") && AccessFlags.PUBLIC.isSet(before.get(enumType).getAccessFlags())
                && AccessFlags.PUBLIC.isSet(before.get(model).getAccessFlags()), "card enum/model is inaccessible");
        featureField(before.get(enumType), suggestedKind, true);
        featureField(before.get(enumType), kickstartKind, true);
        featureField(before.get(item), suggestedSlot, false);
        featureField(before.get(item), kickstartSlot, false);
        featureField(before.get(item), activeContent, false);
        requireFeature(AccessFlags.FINAL.isSet(featureField(before.get(model), rawType, false).getAccessFlags()), "raw netego_type field is mutable");
        featurePreserveCards(before, after, patched, wrapper, recordedRaw);
        FieldReference chainingId = featureChainingId(clean, item, enumType, suggestedKind);
        featureField(before.get(item), chainingId, false);
        Method stub = featureMethod(patched, ADS + "isSuggestedUserItem(Ljava/lang/Object;)Z");
        List<Instruction> body = instructions(stub);
        // A SUGGESTED_USERS item whose id starts with CHAINING_WIRE is the row built on the phone
        // after a follow and returns true at 36; every other card keeps the server-slot proof.
        Opcode[] expected = { Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                Opcode.IF_NEZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.SGET_OBJECT, Opcode.IF_EQ, Opcode.SGET_OBJECT,
                Opcode.IF_NE, Opcode.IGET_OBJECT, Opcode.CONST_STRING, Opcode.GOTO,
                Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.CONST_STRING, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_NEZ,
                Opcode.IGET_OBJECT, Opcode.CONST_STRING,
                Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT,
                Opcode.IF_NE, Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN,
                Opcode.CONST_4, Opcode.RETURN };
        int[][] registers = { {0, 4}, {0}, {4}, {4}, {0}, {0}, {4}, {0}, {1}, {0, 1}, {1}, {0, 1}, {0, 4}, {1}, {},
                {0, 4}, {0}, {1}, {0, 1}, {0}, {0},
                {0, 4}, {1}, {0}, {2, 4}, {3, 2}, {3}, {2}, {2, 2}, {0, 2}, {0, 0}, {1, 0}, {0}, {0}, {0}, {0}, {0}, {0} };
        requireFeature(body.size() == expected.length && AccessFlags.STATIC.isSet(stub.getAccessFlags())
                && stub.getImplementation().getRegisterCount() == 5 && stub.getImplementation().getTryBlocks().isEmpty(), "suggestion predicate is a stub or has a different declaration");
        Map<Integer, String> references = Map.ofEntries(Map.entry(0, item), Map.entry(2, item), Map.entry(3, featureSig(media)), Map.entry(6, featureSig(kind)),
                Map.entry(8, suggestedKind.toString()), Map.entry(10, kickstartKind.toString()), Map.entry(12, kickstartSlot.toString()), Map.entry(13, KICKSTART_WIRE),
                Map.entry(15, chainingId.toString()), Map.entry(17, CHAINING_WIRE), Map.entry(18, STRING_STARTS_WITH),
                Map.entry(21, suggestedSlot.toString()), Map.entry(22, SUGGESTED_WIRE), Map.entry(24, activeContent.toString()), Map.entry(25, wrapperType),
                Map.entry(27, wrapperType), Map.entry(28, recordedRaw.toString()), Map.entry(30, rawType.toString()), Map.entry(31, STRING_EQUALS));
        Layout layout = new Layout(stub.getImplementation());
        Map<Integer, Integer> branches = Map.of(1, 34, 5, 34, 9, 15, 11, 34, 14, 23, 16, 21, 20, 36, 23, 34, 26, 34, 29, 34);
        for (int n = 0; n < body.size(); n++) {
            Instruction i = body.get(n);
            requireFeature(i.getOpcode() == expected[n] || expected[n] == Opcode.CONST_STRING && i.getOpcode() == Opcode.CONST_STRING_JUMBO,
                    "suggestion predicate instruction " + n + " changed");
            int[] actualRegisters = isPlainInvoke(i.getOpcode()) ? invokeRegisters(i)
                    : i instanceof TwoRegisterInstruction ? new int[]{ ((TwoRegisterInstruction) i).getRegisterA(), ((TwoRegisterInstruction) i).getRegisterB() }
                    : i instanceof OneRegisterInstruction ? new int[]{ ((OneRegisterInstruction) i).getRegisterA() } : new int[0];
            requireFeature(Arrays.equals(actualRegisters, registers[n]), "suggestion predicate registers changed at " + n);
            if (references.containsKey(n)) requireFeature(reference(i).equals(references.get(n)), "suggestion predicate target changed at " + n);
            if (branches.containsKey(n)) requireFeature(layout.addresses.get(n) + ((OffsetInstruction) i).getCodeOffset()
                    == layout.addresses.get(branches.get(n)), "suggestion predicate guard changed at " + n);
        }
        requireFeature(((WideLiteralInstruction) body.get(34)).getWideLiteral() == 0, "unknown suggestion cards do not return false");
        requireFeature(((WideLiteralInstruction) body.get(36)).getWideLiteral() == 1, "chaining suggestion rows do not return true");
        featureHostCalls(patched, featureSig(stub), Map.of());
        featureSearchCarousel(clean, patched);
        featureProfileSuggestions(clean, patched);
        featureRelatedThreads(clean, patched, cleanApk);
    }

    /** The key Search's list builder adds its Follow suggestions carousel under, which Threads keeps from build to build. */
    private static final String SEARCH_CAROUSEL_KEY = "standalone_suggested_users";
    private static final String SHOW_SEARCH_CAROUSEL = "Lapp/morphe/extension/hushthreads/search/SearchSuggestions;->showCarousel()Z";

    /**
     * Search's list builder [stock] as Threads shipped it: the check at [guard] that its suggestions
     * list isn't empty is the one way into the carousel's path from [start], and [away] is where that
     * check sends an empty list.
     */
    private record SearchCarouselSite(Method stock, int guard, int start, int away) {}

    /**
     * Finds the builder in the clean APK on its own: the one method holding the carousel's key, the
     * stretch above the key that only falls from the instruction before it, and the conditional that
     * is that stretch's single way in. The conditional has to test the answer of the list's own
     * isEmpty(), read out of a field, and enter the stretch only for a list that isn't empty.
     */
    private static SearchCarouselSite featureSearchCarouselSite(Map<String, List<Method>> clean) {
        Method stock = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && holds(m, SEARCH_CAROUSEL_KEY)
                && java.util.stream.IntStream.range(0, instructions(m).size()).anyMatch(n -> addsCarouselKeyAt(instructions(m), n)), "Search carousel builder");
        FeatureFlow flow = new FeatureFlow(stock);
        List<Instruction> body = flow.layout.instructions;
        int key = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed().filter(n -> addsCarouselKeyAt(body, n)).toList(), "Search carousel key");
        List<List<Integer>> into = new ArrayList<>();
        for (int n = 0; n < body.size(); n++) into.add(new ArrayList<>());
        for (int n = 0; n < body.size(); n++) {
            for (int next : flow.normal.get(n)) into.get(next).add(n);
            for (int next : flow.exceptional.get(n)) into.get(next).add(n);
        }
        int start = key;
        while (start > 0 && into.get(start).equals(List.of(start - 1)) && !body.get(start - 1).getOpcode().name.startsWith("if-")) start--;
        requireFeature(into.get(start).size() == 1 && body.get(into.get(start).get(0)).getOpcode().name.startsWith("if-"),
                "Search carousel is not reached through one check");
        int guard = into.get(start).get(0), entry = start;
        int away = featureOne(flow.normal.get(guard).stream().filter(n -> n != entry).toList(), "Search carousel check's empty side");
        Instruction check = body.get(guard);
        boolean nonEmpty = check.getOpcode() == Opcode.IF_NEZ ? start == guard + 1 : check.getOpcode() == Opcode.IF_EQZ && start != guard + 1;
        Set<Integer> answers = nonEmpty ? flow.reaching(guard, registerA(check)) : Set.of();
        int answer = answers.size() == 1 ? answers.iterator().next() : -1;
        boolean asked = answer > 0 && body.get(answer).getOpcode() == Opcode.MOVE_RESULT
                && isPlainInvoke(body.get(answer - 1).getOpcode()) && !isStaticInvoke(body.get(answer - 1).getOpcode())
                && ((ReferenceInstruction) body.get(answer - 1)).getReference() instanceof MethodReference call
                && call.getName().equals("isEmpty") && call.getReturnType().equals("Z") && call.getParameterTypes().isEmpty();
        Set<Integer> lists = asked ? flow.reaching(answer - 1, invokeRegisters(body.get(answer - 1))[0]) : Set.of();
        requireFeature(lists.size() == 1 && lists.iterator().next() >= 0 && body.get(lists.iterator().next()).getOpcode() == Opcode.IGET_OBJECT,
                "Search carousel check is not whether the list it reads is empty");
        return new SearchCarouselSite(stock, guard, start, away);
    }

    /**
     * Whether [at] loads the carousel's key and hands it straight to a call that adds an item under it.
     * From 452 Search also compares each item's key with it, through equals, when it logs how far the
     * list was scrolled, and that method adds nothing.
     */
    private static boolean addsCarouselKeyAt(List<Instruction> body, int at) {
        if (!(body.get(at) instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s
                && s.getString().equals(SEARCH_CAROUSEL_KEY)) || at + 1 >= body.size()) return false;
        Instruction next = body.get(at + 1);
        if (!isPlainInvoke(next.getOpcode()) || next.getOpcode() == Opcode.INVOKE_SUPER || next.getOpcode() == Opcode.INVOKE_SUPER_RANGE
                || !(((ReferenceInstruction) next).getReference() instanceof MethodReference call)) return false;
        return !(call.getName().equals("equals") && call.getReturnType().equals("Z") && call.getParameterTypes().size() == 1);
    }

    /**
     * Hide suggested users in Search: the builder asks showCarousel() once, first thing on the
     * carousel's path, and only a false answer leaves, by the check's own empty side, so a switch
     * that's off or paused shows the carousel. The answer's register is a local nothing reads on
     * either edge, and every other instruction is Threads' own.
     */
    private static void featureSearchCarousel(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        SearchCarouselSite site = featureSearchCarouselSite(clean);
        Method stock = site.stock();
        Method changed = featureMethod(patched, featureSig(stock));
        List<Instruction> body = instructions(changed);
        int at = site.start();
        requireFeature(body.size() > at + 2 && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(SHOW_SEARCH_CAROUSEL)
                && invokeRegisters(body.get(at)).length == 0 && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT,
                "Search carousel hook is missing or doesn't take the switch's answer");
        int scratch = registerA(body.get(at + 1));
        requireFeature(body.get(at + 2).getOpcode() == Opcode.IF_EQZ && registerA(body.get(at + 2)) == scratch,
                "Search carousel hook leaves on something other than a false answer");
        featureHostCalls(patched, SHOW_SEARCH_CAROUSEL, Map.of(featureSig(stock), 1));
        Layout layout = new Layout(changed.getImplementation());
        int target = layout.addresses.indexOf(layout.addresses.get(at + 2) + ((OffsetInstruction) body.get(at + 2)).getCodeOffset());
        requireFeature(target == site.away() + (site.away() >= at ? 3 : 0), "Search carousel hook doesn't leave by the check's own empty side");
        FeatureFlow old = new FeatureFlow(stock);
        int locals = stock.getImplementation().getRegisterCount() - stock.getParameterTypes().stream().mapToInt(DexDiff::slots).sum()
                - (AccessFlags.STATIC.isSet(stock.getAccessFlags()) ? 0 : 1);
        requireFeature(scratch < locals && old.readsFrom(at, scratch).isEmpty() && old.readsFrom(site.away(), scratch).isEmpty(),
                "Search carousel hook clobbers a live local");
        featureBody(stock, changed, 0, Map.of(), SHOW_SEARCH_CAROUSEL, null, Map.of(at, (b, n) -> 3));
    }

    /** Left out, Search's carousel is asked nowhere and every method holding its key is Threads' own. */
    private static void featureOmittedSearchCarousel(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, SHOW_SEARCH_CAROUSEL, Map.of());
        featurePreserveTargets(clean, patched, m -> !m.getDefiningClass().startsWith(OWN) && holds(m, SEARCH_CAROUSEL_KEY));
    }

    private static final String RELATED_THREADS = "Lapp/morphe/extension/hushthreads/comments/SuggestedThreads;->relatedThreads(Ljava/util/List;)Ljava/util/List;";

    /** What the query fetching an opened post's suggested threads logs when it fails. */
    private static final String RELATED_THREADS_QUERY_FAILED = "Permalink chaining query failed";

    /**
     * Hide suggested users on an opened post: the reply parser hands relatedThreads() the list it
     * just read off the answer, once, right after that read's move-result-object, and walks what
     * comes back in the same register. Since 455 the suggested threads also come from a query of
     * their own: its emit, the one logging its failure, builds an answer and hands it on, and the one
     * collector whose emit first casts to that answer hands relatedThreads() the answer's List right
     * after its iget-object, keeping what comes back in the same register. Checked where this build's
     * extension carries the call; an older one has none, and a build without that query has the
     * parser's call alone.
     */
    private static void featureRelatedThreads(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk) throws Exception {
        if (!patched.containsKey(RELATED_THREADS)) return;
        Method parser = featureRepliesParser(clean);
        List<Method> emits = new ArrayList<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(cleanApk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                if (m.getName().equals("emit") && m.getReturnType().equals("Ljava/lang/Object;") && m.getParameterTypes().size() == 2) emits.add(m);
            }
        }
        List<Method> queries = emits.stream().filter(m -> holds(m, RELATED_THREADS_QUERY_FAILED)).toList();
        requireFeature(queries.size() <= 1, "fetched suggested threads have " + queries.size() + " queries");
        Set<String> answers = new TreeSet<>();
        for (Method query : queries) {
            List<Instruction> body = instructions(query);
            for (int n = 0; n < body.size(); n++) {
                Instruction i = body.get(n);
                if (i.getOpcode() != Opcode.INVOKE_INTERFACE && i.getOpcode() != Opcode.INVOKE_INTERFACE_RANGE) continue;
                if (!(((ReferenceInstruction) i).getReference() instanceof MethodReference call) || !call.getName().equals("emit")
                        || call.getParameterTypes().size() != 2 || !call.getReturnType().equals("Ljava/lang/Object;")) continue;
                int[] passed = invokeRegisters(i);
                if (passed.length < 2) continue;
                for (int back = n - 1; back >= 0; back--) {
                    Instruction w = body.get(back);
                    if (!w.getOpcode().setsRegister() || !(w instanceof OneRegisterInstruction) || registerA(w) != passed[1]) continue;
                    if (w.getOpcode() == Opcode.NEW_INSTANCE) answers.add(reference(w));
                    break;
                }
            }
        }
        requireFeature(queries.isEmpty() || answers.size() == 1, "fetched suggested threads' query hands on " + answers);
        List<String> collectors = new ArrayList<>();
        for (Method m : emits) {
            String cast = instructions(m).stream().filter(i -> i.getOpcode() == Opcode.CHECK_CAST).map(DexDiff::reference).findFirst().orElse("");
            if (answers.contains(cast)) collectors.add(featureSig(m));
        }
        requireFeature(collectors.size() <= 1, "fetched suggested threads have " + collectors.size() + " collectors: " + collectors);
        Map<String, Integer> hosts = new TreeMap<>(Map.of(featureSig(parser), 1));
        for (String collector : collectors) hosts.put(collector, 1);
        featureHostCalls(patched, RELATED_THREADS, hosts);
        for (String collector : collectors) {
            String answer = instructions(featureMethod(clean, collector)).stream()
                    .filter(i -> i.getOpcode() == Opcode.CHECK_CAST).map(DexDiff::reference).findFirst().orElse("");
            List<Instruction> fetch = instructions(featureMethod(patched, collector));
            int call = featureOne(java.util.stream.IntStream.range(0, fetch.size()).boxed()
                    .filter(n -> reference(fetch.get(n)).equals(RELATED_THREADS)).toList(), "fetched suggested threads hook");
            requireFeature(call >= 1 && isStaticInvoke(fetch.get(call).getOpcode()) && invokeRegisters(fetch.get(call)).length == 1
                    && call + 1 < fetch.size() && fetch.get(call + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                    "fetched suggested threads hook doesn't take the list and hand one back");
            int threads = invokeRegisters(fetch.get(call))[0];
            Instruction read = fetch.get(call - 1);
            requireFeature(!answer.isEmpty() && read.getOpcode() == Opcode.IGET_OBJECT && registerA(read) == threads
                    && registerA(fetch.get(call + 1)) == threads && reference(read).startsWith(answer + "->")
                    && reference(read).endsWith(":Ljava/util/List;"),
                    "fetched suggested threads hook isn't on the List " + collector + " just read off its answer");
        }
        List<Instruction> body = instructions(featureMethod(patched, featureSig(parser)));
        int at = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(n -> reference(body.get(n)).equals(RELATED_THREADS)).toList(), "suggested threads hook");
        requireFeature(at >= 2 && isStaticInvoke(body.get(at).getOpcode()) && invokeRegisters(body.get(at)).length == 1
                && at + 1 < body.size() && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                "suggested threads hook doesn't take the list and hand one back");
        int list = invokeRegisters(body.get(at))[0];
        requireFeature(body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && registerA(body.get(at - 1)) == list
                && registerA(body.get(at + 1)) == list && reference(body.get(at - 2)).startsWith(REPLIES_RESPONSE + "->")
                && reference(body.get(at - 2)).endsWith("()Ljava/util/List;"),
                "suggested threads hook isn't on the list the answer's read just handed back");
    }

    /** The Compose note of Threads' suggested accounts row, the one Search, Activity and profiles share. */
    private static final String SUGGESTED_ROW_NOTE = "com.instagram.barcelona.suggestedusers.ui.SuggestedUsersRow (SuggestedUsersRow.kt:";
    /** How every Compose note of the profile's own screens begins. */
    private static final String PROFILE_UI = "com.instagram.barcelona.profile.ui.";
    /** Threads keeps this class's name. It builds the list of rows above a profile's tabs. */
    private static final String PROFILE_VIEW_MODEL = "Lcom/instagram/barcelona/profile/viewmodel/ProfileViewModel;";
    private static final String PROFILE_CAROUSEL = "Lapp/morphe/extension/hushthreads/profile/ProfileSuggestions;->carousel(Ljava/lang/Object;)Ljava/lang/Object;";
    private static final String SHOW_PROFILE_ROW = "Lapp/morphe/extension/hushthreads/profile/ProfileSuggestions;->showRow()Z";
    /** A Compose source note, `<function> (<File>.kt:<line>)`, which Threads keeps from build to build. */
    private static final java.util.regex.Pattern COMPOSE_NOTE = java.util.regex.Pattern.compile("^[^ ()]+ \\(([A-Za-z0-9_]+\\.kt):\\d+\\)$");

    /**
     * The profile's two places as Threads shipped them: in [screen], the read at [read] that puts the
     * carousel's list, a [type], in [list], with the null check right after it the only way to the
     * carousel; in [builder], [start], the row's path past the view model's one check, and [away],
     * where that check goes otherwise.
     */
    private record ProfileSites(Method screen, int read, int list, String type, Method builder, int start, int away) {}

    /** One call to the suggested accounts row, at [at] of [method], and the Compose note governing it, if any. */
    private record ProfileRowCall(Method method, int at, MethodReference callee, String note) {}

    /** The Compose note instruction [at] of [body] stands for (noteAt), or null. */
    private static String featureNote(List<Instruction> body, int at) {
        String s = noteAt(body, at);
        return s != null && COMPOSE_NOTE.matcher(s).matches() ? s : null;
    }

    /** Whether [note] is a note of the profile's own screens from [file]. */
    private static boolean profileNote(String note, String file) {
        if (note == null || !note.startsWith(PROFILE_UI)) return false;
        java.util.regex.Matcher matcher = COMPOSE_NOTE.matcher(note);
        return matcher.matches() && matcher.group(1).equals(file);
    }

    /** Whether [to] can run after [from], along branches, switches and the handlers of every try an instruction sits in. */
    private static boolean featureReaches(FeatureFlow flow, int from, int to) {
        BitSet seen = new BitSet();
        Deque<Integer> work = new ArrayDeque<>(List.of(from));
        seen.set(from);
        while (!work.isEmpty()) {
            int at = work.removeFirst();
            if (at == to) return true;
            List<Integer> next = new ArrayList<>(flow.normal.get(at));
            next.addAll(flow.guarded.get(at));
            for (int n : next) if (!seen.get(n)) { seen.set(n); work.add(n); }
        }
        return false;
    }

    /**
     * The Compose note nearest above [at], when it can reach [at]. A note further up, or one that can't
     * reach it, belongs to another lambda Redex merged into the same method.
     */
    private static String featureGoverningNote(FeatureFlow flow, int at) {
        for (int index = at - 1; index >= 0; index--) {
            String note = featureNote(flow.layout.instructions, index);
            if (note != null) return featureReaches(flow, index, at) ? note : null;
        }
        return null;
    }

    /**
     * Where the value [register] holds at [at] was made, followed back through object moves and casts:
     * {the write, the register it wrote}, or {-1, the register} for the value the method got. Null
     * when more than one write can reach it, or a write and the method's entry.
     */
    private static int[] featureSource(FeatureFlow flow, int at, int register) {
        List<Instruction> body = flow.layout.instructions;
        int index = at, held = register;
        for (int step = 0; step < body.size(); step++) {
            Set<Integer> writes = flow.reaching(index, held);
            if (writes.size() != 1) return null;
            int write = writes.iterator().next();
            if (write < 0) return new int[]{-1, held};
            Opcode op = body.get(write).getOpcode();
            if (op == Opcode.CHECK_CAST) index = write;
            else if (op == Opcode.MOVE_OBJECT || op == Opcode.MOVE_OBJECT_FROM16 || op == Opcode.MOVE_OBJECT_16) {
                index = write;
                held = ((TwoRegisterInstruction) body.get(write)).getRegisterB();
            } else return new int[]{write, held};
        }
        return null;
    }

    /** The register [m] keeps this in, past its locals and parameters' words. */
    private static int featureThis(Method m) {
        requireFeature(!AccessFlags.STATIC.isSet(m.getAccessFlags()), featureSig(m) + " is static, so it has no this");
        return m.getImplementation().getRegisterCount() - m.getParameterTypes().stream().mapToInt(DexDiff::slots).sum() - 1;
    }

    /** How many words come before parameter [index] in a call to [callee], this aside. */
    private static int featureWord(MethodReference callee, int index) {
        int words = 0;
        for (int p = 0; p < index; p++) words += slots(callee.getParameterTypes().get(p));
        return words;
    }

    /**
     * {guard, start, away, before}: walks back from [target] while each instruction is reached only by
     * falling from the one above, and answers the conditional that is then the single way in, where
     * it goes otherwise, and the check's one way in, or -1 when it has more than one. Refuses a jump,
     * a switch or a handler into the stretch, or more than one way in.
     */
    private static int[] featureSoleEntry(FeatureFlow flow, int target, String what) {
        List<Instruction> body = flow.layout.instructions;
        List<List<Integer>> into = new ArrayList<>();
        for (int n = 0; n < body.size(); n++) into.add(new ArrayList<>());
        for (int n = 0; n < body.size(); n++) {
            for (int next : flow.normal.get(n)) into.get(next).add(n);
            for (int next : flow.guarded.get(n)) into.get(next).add(n);
        }
        int start = target;
        while (start > 0 && into.get(start).equals(List.of(start - 1)) && !body.get(start - 1).getOpcode().name.startsWith("if-")) start--;
        requireFeature(into.get(start).size() == 1 && body.get(into.get(start).get(0)).getOpcode().name.startsWith("if-"),
                what + " in " + featureSig(flow.method) + " is reached from " + into.get(start) + " at instruction " + start + ", not through one check");
        int guard = into.get(start).get(0), entry = start;
        List<Integer> away = flow.normal.get(guard).stream().filter(n -> n != entry).toList();
        requireFeature(away.size() == 1, "the check at " + guard + " in " + featureSig(flow.method) + " has no way past " + what);
        return new int[]{guard, start, away.get(0), into.get(guard).size() == 1 ? into.get(guard).get(0) : -1};
    }

    /** Whether [i] makes a new [type]. */
    private static boolean featureAllocates(Instruction i, String type) {
        return i.getOpcode() == Opcode.NEW_INSTANCE && reference(i).equals(type);
    }

    /**
     * Finds both profile places in the clean APK on its own, the way the patch does. Threads' one
     * static suggested accounts row and the static overloads its class keeps are the entries; every
     * call to one in the classes holding a profile note belongs to the nearest note above it that can
     * reach it, and exactly one sits under a ProfileScreen.kt note and one under a ProfileInfoRows.kt
     * note. The info rows' call reads its list from its own captured row, which names the list's type
     * and the row's. The screen's call hands the row a list its lambda was built with, one constructor
     * parameter fills that field, and the screen builds the lambda once, from a list it reads out of a
     * field and checks for null right after. The view model makes the row once, past one check whose
     * other side never reads everything the check compared on.
     */
    private static ProfileSites featureProfileSites(Map<String, List<Method>> clean) {
        Map<String, List<Method>> byClass = new TreeMap<>();
        for (List<Method> definitions : clean.values()) byClass.computeIfAbsent(definitions.get(0).getDefiningClass(), k -> new ArrayList<>()).add(definitions.get(0));
        Method row = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN)
                && java.util.stream.IntStream.range(0, instructions(m).size()).anyMatch(n -> {
                    String note = featureNote(instructions(m), n);
                    return note != null && note.startsWith(SUGGESTED_ROW_NOTE);
                }),
                "Threads' suggested accounts row, the method holding \"" + SUGGESTED_ROW_NOTE + "\",");
        String rowSig = featureSig(row);
        requireFeature(AccessFlags.STATIC.isSet(row.getAccessFlags()), "the suggested accounts row " + rowSig + " isn't static");
        Set<String> entries = new TreeSet<>(List.of(rowSig));
        for (Method m : byClass.get(row.getDefiningClass())) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && !featureSig(m).equals(rowSig) && instructions(m).stream().anyMatch(i -> i instanceof ReferenceInstruction r
                    && r.getReference() instanceof MethodReference called && featureSig(called).equals(rowSig))) entries.add(featureSig(m));
        }
        List<Method> profile = new ArrayList<>();
        for (Map.Entry<String, List<Method>> e : byClass.entrySet()) {
            if (e.getKey().startsWith(OWN) || e.getKey().equals(row.getDefiningClass())) continue;
            if (e.getValue().stream().anyMatch(m -> holdsNote(m, PROFILE_UI))) profile.addAll(e.getValue());
        }
        List<ProfileRowCall> calls = new ArrayList<>();
        for (Method m : profile) {
            List<Instruction> body = instructions(m);
            FeatureFlow flow = null;
            for (int at = 0; at < body.size(); at++) {
                if (!isStaticInvoke(body.get(at).getOpcode()) || !entries.contains(featureSig((MethodReference) ((ReferenceInstruction) body.get(at)).getReference()))) continue;
                if (flow == null) flow = new FeatureFlow(m);
                calls.add(new ProfileRowCall(m, at, (MethodReference) ((ReferenceInstruction) body.get(at)).getReference(), featureGoverningNote(flow, at)));
            }
        }
        ProfileRowCall screen = featureOne(calls.stream().filter(c -> profileNote(c.note(), "ProfileScreen.kt")).toList(), "the suggested accounts row under a ProfileScreen.kt note");
        ProfileRowCall infoRows = featureOne(calls.stream().filter(c -> profileNote(c.note(), "ProfileInfoRows.kt")).toList(), "the suggested accounts row under a ProfileInfoRows.kt note");

        // The info rows' call hands the row ((Row) this.row).list: that names the list's type and the row's.
        Method info = infoRows.method();
        FeatureFlow infoFlow = new FeatureFlow(info);
        List<Instruction> infoBody = infoFlow.layout.instructions;
        int self = featureThis(info);
        List<String[]> found = new ArrayList<>();
        List<Integer> foundAt = new ArrayList<>();
        int[] infoArguments = invokeRegisters(infoBody.get(infoRows.at()));
        for (int index = 0; index < infoRows.callee().getParameterTypes().size(); index++) {
            int word = featureWord(infoRows.callee(), index);
            if (!infoRows.callee().getParameterTypes().get(index).toString().startsWith("L") || word >= infoArguments.length) continue;
            int[] source = featureSource(infoFlow, infoRows.at(), infoArguments[word]);
            if (source == null || source[0] < 0 || infoBody.get(source[0]).getOpcode() != Opcode.IGET_OBJECT) continue;
            FieldReference field = (FieldReference) ((ReferenceInstruction) infoBody.get(source[0])).getReference();
            if (field.getDefiningClass().equals(info.getDefiningClass())) continue;
            int holder = ((TwoRegisterInstruction) infoBody.get(source[0])).getRegisterB();
            Set<Integer> casts = infoFlow.reaching(source[0], holder);
            int cast = casts.size() == 1 ? casts.iterator().next() : -1;
            if (cast < 0 || infoBody.get(cast).getOpcode() != Opcode.CHECK_CAST || !reference(infoBody.get(cast)).equals(field.getDefiningClass())) continue;
            int[] captured = featureSource(infoFlow, cast, holder);
            if (captured == null || captured[0] < 0 || infoBody.get(captured[0]).getOpcode() != Opcode.IGET_OBJECT
                    || !((FieldReference) ((ReferenceInstruction) infoBody.get(captured[0])).getReference()).getDefiningClass().equals(info.getDefiningClass())
                    || !Arrays.equals(featureSource(infoFlow, captured[0], ((TwoRegisterInstruction) infoBody.get(captured[0])).getRegisterB()), new int[]{-1, self})) continue;
            found.add(new String[]{field.getType(), field.getDefiningClass()});
            foundAt.add(index);
        }
        String[] data = featureOne(found, "the list " + featureSig(info) + " reads from its own row for the suggested accounts row");
        String list = data[0], rowType = data[1];
        requireFeature(infoRows.callee().getParameterTypes().get(foundAt.get(0)).toString().equals(list),
                featureSig(infoRows.callee()) + " takes a " + infoRows.callee().getParameterTypes().get(foundAt.get(0)) + " where the profile's row hands it a " + list);

        // The screen's lambda hands the row a list it was built with.
        Method lambda = screen.method();
        String owner = lambda.getDefiningClass();
        FeatureFlow lambdaFlow = new FeatureFlow(lambda);
        List<Instruction> lambdaBody = lambdaFlow.layout.instructions;
        List<Integer> listIndices = new ArrayList<>();
        for (int p = 0; p < screen.callee().getParameterTypes().size(); p++) if (screen.callee().getParameterTypes().get(p).toString().equals(list)) listIndices.add(p);
        int listIndex = featureOne(listIndices, "the list among " + featureSig(screen.callee()) + "'s parameters");
        int[] screenArguments = invokeRegisters(lambdaBody.get(screen.at()));
        requireFeature(featureWord(screen.callee(), listIndex) < screenArguments.length, featureSig(lambda) + " hands the row no list");
        int[] handedRow = featureSource(lambdaFlow, screen.at(), screenArguments[featureWord(screen.callee(), listIndex)]);
        requireFeature(handedRow != null && handedRow[0] >= 0, featureSig(lambda) + " sets the list it hands the row on more than one path");
        Instruction capture = lambdaBody.get(handedRow[0]);
        requireFeature(capture.getOpcode() == Opcode.IGET_OBJECT && ((FieldReference) ((ReferenceInstruction) capture).getReference()).getDefiningClass().equals(owner),
                featureSig(lambda) + " doesn't hand the row a list it was built with");
        String captured = reference(capture);
        requireFeature(Arrays.equals(featureSource(lambdaFlow, handedRow[0], ((TwoRegisterInstruction) capture).getRegisterB()), new int[]{-1, featureThis(lambda)}),
                featureSig(lambda) + " reads the row's list from something other than itself");

        // One constructor parameter goes into that field, and nothing else writes it.
        List<Method> storing = new ArrayList<>();
        List<Integer> stores = new ArrayList<>();
        for (Method m : byClass.getOrDefault(owner, List.of())) {
            List<Instruction> body = instructions(m);
            for (int at = 0; at < body.size(); at++) if (body.get(at).getOpcode() == Opcode.IPUT_OBJECT && reference(body.get(at)).equals(captured)) { storing.add(m); stores.add(at); }
        }
        Method constructor = featureOne(storing, "the one write of " + captured);
        int store = stores.get(0);
        FeatureFlow constructorFlow = new FeatureFlow(constructor);
        TwoRegisterInstruction stored = (TwoRegisterInstruction) constructorFlow.layout.instructions.get(store);
        int[] storedFrom = featureSource(constructorFlow, store, stored.getRegisterA());
        List<Integer> parameters = new ArrayList<>();
        int word = featureThis(constructor) + 1;
        for (int p = 0; p < constructor.getParameterTypes().size(); p++) {
            if (storedFrom != null && storedFrom[0] == -1 && storedFrom[1] == word) parameters.add(p);
            word += slots(constructor.getParameterTypes().get(p));
        }
        requireFeature(constructor.getName().equals("<init>") && parameters.size() == 1
                && Arrays.equals(featureSource(constructorFlow, store, stored.getRegisterB()), new int[]{-1, featureThis(constructor)}),
                featureSig(constructor) + " doesn't fill " + captured + " from one of its own parameters");
        int parameter = parameters.get(0);

        // The screen builds that lambda once, under a profile screen note, from a list it reads and checks for null right away.
        List<Method> builders = new ArrayList<>();
        for (Method m : profile) {
            List<Instruction> body = instructions(m);
            if (body.stream().noneMatch(i -> featureAllocates(i, owner))) continue;
            FeatureFlow flow = new FeatureFlow(m);
            for (int at = 0; at < body.size(); at++) if (featureAllocates(body.get(at), owner) && profileNote(featureGoverningNote(flow, at), "ProfileScreen.kt")) { builders.add(m); break; }
        }
        Method built = featureOne(builders, "the ProfileScreen.kt method that builds the suggested accounts carousel");
        FeatureFlow flow = new FeatureFlow(built);
        List<Instruction> body = flow.layout.instructions;
        List<Integer> allocations = new ArrayList<>();
        for (int at = 0; at < body.size(); at++) if (featureAllocates(body.get(at), owner) && profileNote(featureGoverningNote(flow, at), "ProfileScreen.kt")) allocations.add(at);
        int allocation = featureOne(allocations, "the carousel built in " + featureSig(built));
        int init = -1;
        for (int at = allocation + 1; at < body.size() && init < 0; at++) {
            Instruction i = body.get(at);
            if ((i.getOpcode() == Opcode.INVOKE_DIRECT || i.getOpcode() == Opcode.INVOKE_DIRECT_RANGE) && reference(i).equals(featureSig(constructor))) {
                int[] made = featureSource(flow, at, invokeRegisters(i)[0]);
                if (made != null && made[0] == allocation) init = at;
            }
        }
        requireFeature(init >= 0, featureSig(built) + " never constructs the carousel it allocates at " + allocation);
        int[] initArguments = invokeRegisters(body.get(init));
        requireFeature(1 + featureWord(constructor, parameter) < initArguments.length, featureSig(built) + " hands the carousel no list");
        int[] handed = featureSource(flow, init, initArguments[1 + featureWord(constructor, parameter)]);
        requireFeature(handed != null && handed[0] >= 0, featureSig(built) + " sets the carousel's list on more than one path");
        int read = handed[0];
        requireFeature(body.get(read).getOpcode() == Opcode.IGET_OBJECT && ((FieldReference) ((ReferenceInstruction) body.get(read)).getReference()).getType().equals(list),
                featureSig(built) + " doesn't hand the carousel a list it reads from a field");
        int register = registerA(body.get(read));
        int[] entry = featureSoleEntry(flow, allocation, "the suggested accounts carousel");
        Instruction check = body.get(entry[0]);
        boolean past = check.getOpcode() == Opcode.IF_NEZ ? entry[1] != entry[0] + 1 : check.getOpcode() == Opcode.IF_EQZ && entry[1] == entry[0] + 1;
        requireFeature(past && registerA(check) == register && entry[0] == read + 1 && entry[3] == read,
                featureSig(built) + " doesn't build its carousel only past a null check of the list it reads at " + read);
        requireFeature(register <= 255, featureSig(built) + " keeps the carousel's list in v" + register + ", past move-result's reach");

        // The view model makes the row once, past one check, and nothing past the check's other side
        // reads everything it compared. 458 compares the suggestions' state with a constant it reads
        // again further down; with the state itself gone there, the constant alone can't tell which
        // way the check went.
        requireFeature(byClass.containsKey(PROFILE_VIEW_MODEL), "Threads carries no profile view model " + PROFILE_VIEW_MODEL);
        List<Method> makers = byClass.get(PROFILE_VIEW_MODEL).stream()
                .filter(m -> instructions(m).stream().anyMatch(i -> featureAllocates(i, rowType))).toList();
        Method maker = featureOne(makers, "the profile view model's method that adds the suggested accounts row");
        FeatureFlow makerFlow = new FeatureFlow(maker);
        List<Instruction> makerBody = makerFlow.layout.instructions;
        List<Integer> made = new ArrayList<>();
        for (int at = 0; at < makerBody.size(); at++) if (featureAllocates(makerBody.get(at), rowType)) made.add(at);
        int[] rowEntry = featureSoleEntry(makerFlow, featureOne(made, "the suggested accounts row made in " + featureSig(maker)), "the suggested accounts row");
        List<String> compared = new ArrayList<>();
        List<Integer> checked = namedRegisters(makerBody.get(rowEntry[0]));
        for (int r : checked) if (!makerFlow.readsFrom(rowEntry[2], r).isEmpty()) compared.add("v" + r);
        requireFeature(compared.size() < checked.size(), featureSig(maker) + " reads " + String.join(", ", compared) + " again past its check at " + rowEntry[0]
                + ", so leaving the row's path there wouldn't match Threads' own");
        return new ProfileSites(built, read, register, list, maker, rowEntry[1], rowEntry[2]);
    }

    /**
     * Hide suggested users on profiles. The screen hands the carousel's list to carousel() right
     * after reading it, takes the answer back into the same register and casts it to the list's own
     * type, so the null check Threads already makes drops the carousel. The view model asks showRow()
     * first thing on the row's path, branches into it included, and only a false answer leaves, by the
     * check's own other side, in a local nothing reads from there or from that side. Each is called
     * once, from its own method, and every other instruction is Threads' own.
     */
    private static void featureProfileSuggestions(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        try {
            ProfileSites sites = featureProfileSites(clean);
            String screenSig = featureSig(sites.screen()), builderSig = featureSig(sites.builder());
            featureHostCalls(patched, PROFILE_CAROUSEL, Map.of(screenSig, 1));
            featureHostCalls(patched, SHOW_PROFILE_ROW, Map.of(builderSig, 1));
            int guard = sites.read() + 1, list = sites.list();
            String atCheck = " at the carousel's null check at " + guard + " in " + screenSig;
            featureBody(sites.screen(), featureMethod(patched, screenSig), 0, Map.of(), PROFILE_CAROUSEL, null, Map.of(guard, (body, at) -> {
                requireFeature(at + 3 <= body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(PROFILE_CAROUSEL)
                        && Arrays.equals(invokeRegisters(body.get(at)), new int[]{list}), "no hook" + atCheck + " that hands carousel() the list in v" + list);
                requireFeature(body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && registerA(body.get(at + 1)) == list,
                        "the hook" + atCheck + " doesn't take carousel()'s answer back into the list's register, v" + list);
                requireFeature(body.get(at + 2).getOpcode() == Opcode.CHECK_CAST && registerA(body.get(at + 2)) == list && reference(body.get(at + 2)).equals(sites.type()),
                        "the hook" + atCheck + " doesn't cast carousel()'s answer back to the list's type, " + sites.type());
                return 3;
            }));
            Method builder = featureMethod(patched, builderSig);
            Layout now = new Layout(builder.getImplementation());
            FeatureFlow old = new FeatureFlow(sites.builder());
            int locals = sites.builder().getImplementation().getRegisterCount() - sites.builder().getParameterTypes().stream().mapToInt(DexDiff::slots).sum()
                    - (AccessFlags.STATIC.isSet(sites.builder().getAccessFlags()) ? 0 : 1);
            String atRow = " at the start of the row's path at " + sites.start() + " in " + builderSig;
            featureBody(sites.builder(), builder, 0, Map.of(), SHOW_PROFILE_ROW, null, Map.of(sites.start(), (body, at) -> {
                requireFeature(at + 3 <= body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(SHOW_PROFILE_ROW)
                        && invokeRegisters(body.get(at)).length == 0 && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT,
                        "no hook" + atRow + " that takes showRow()'s answer");
                int scratch = registerA(body.get(at + 1));
                requireFeature(body.get(at + 2).getOpcode() == Opcode.IF_EQZ && registerA(body.get(at + 2)) == scratch,
                        "the hook" + atRow + " leaves on something other than a false answer");
                int target = now.addresses.indexOf(now.addresses.get(at + 2) + ((OffsetInstruction) body.get(at + 2)).getCodeOffset());
                int away = sites.away() + (sites.away() >= sites.start() ? 3 : 0);
                requireFeature(target == away, "the hook" + atRow + " sends a false answer to instruction " + target + ", not the check's own other side at " + away);
                requireFeature(scratch < locals && old.readsFrom(sites.start(), scratch).isEmpty() && old.readsFrom(sites.away(), scratch).isEmpty(),
                        "the hook" + atRow + " clobbers v" + scratch + ", which isn't a local nothing reads from there or from the check's other side");
                return 3;
            }));
            System.out.println("[diff] threads-feature hideSuggestedUsers: Profile suggestions hook the carousel at " + guard + " of " + screenSig
                    + " and the row at " + sites.start() + " of " + builderSig);
        } catch (IllegalArgumentException | ClassCastException | IndexOutOfBoundsException ex) {
            throw new IllegalArgumentException("Profile suggestions: " + ex.getMessage(), ex);
        }
    }

    /**
     * Left out, profiles ask neither question, and the screen and view model methods the hooks go
     * into are Threads' own. Only those two: Hide ghost post bubbles changes other profile code.
     * A build with no suggested accounts row has nothing to keep.
     */
    private static void featureOmittedProfileSuggestions(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        try {
            featureHostCalls(patched, PROFILE_CAROUSEL, Map.of());
            featureHostCalls(patched, SHOW_PROFILE_ROW, Map.of());
            boolean rowed = false;
            for (List<Method> definitions : clean.values()) if (!definitions.get(0).getDefiningClass().startsWith(OWN) && holdsNote(definitions.get(0), SUGGESTED_ROW_NOTE)) rowed = true;
            if (!rowed) return;
            ProfileSites sites = featureProfileSites(clean);
            for (Method stock : List.of(sites.screen(), sites.builder())) featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(), "");
        } catch (IllegalArgumentException | ClassCastException | IndexOutOfBoundsException ex) {
            throw new IllegalArgumentException("Profile suggestions: " + ex.getMessage(), ex);
        }
    }

    private static int ownedPermalinkStore(Method parser, Map<String, String> parents) {
        List<Instruction> body = instructions(parser);
        Set<Integer> stores = new HashSet<>();
        for (int t = 0; t < body.size(); t++) {
            if (!reference(body.get(t)).equals("XDTPermalinkResponse")) continue;
            int nameRegister = ((OneRegisterInstruction) body.get(t)).getRegisterA();
            for (int n = t + 1; n < body.size(); n++) {
                if (body.get(n).getOpcode() != Opcode.NEW_INSTANCE) continue;
                String owner = reference(body.get(n));
                Set<String> constructorOwners = new HashSet<>();
                String ancestor = owner;
                while (ancestor != null && constructorOwners.size() < 20 && constructorOwners.add(ancestor)) ancestor = parents.get(ancestor);
                Set<Integer> aliases = new HashSet<>(Set.of(((OneRegisterInstruction) body.get(n)).getRegisterA()));
                boolean named = false, nameAlive = true;
                for (int k = t + 1; k <= n; k++) if (body.get(k).getOpcode().setsRegister()
                        && (((OneRegisterInstruction) body.get(k)).getRegisterA() == nameRegister
                        || body.get(k).getOpcode().setsWideRegister() && ((OneRegisterInstruction) body.get(k)).getRegisterA() == nameRegister - 1)) nameAlive = false;
                for (int k = n + 1; k < body.size() && !aliases.isEmpty(); k++) {
                    Instruction i = body.get(k);
                    if (i instanceof OffsetInstruction || !i.getOpcode().canContinue()) break;
                    if ((i.getOpcode() == Opcode.INVOKE_DIRECT || i.getOpcode() == Opcode.INVOKE_DIRECT_RANGE)
                            && ((ReferenceInstruction) i).getReference() instanceof MethodReference) {
                        MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
                        int[] registers = invokeRegisters(i);
                        int word = 1;
                        for (CharSequence p : call.getParameterTypes()) {
                            if (call.getName().equals("<init>") && constructorOwners.contains(call.getDefiningClass())
                                    && call.getReturnType().equals("V") && aliases.contains(registers[0]) && nameAlive
                                    && p.toString().equals("Ljava/lang/String;") && registers[word] == nameRegister) named = true;
                            word += slots(p.toString());
                        }
                    }
                    if (named && i.getOpcode() == Opcode.IPUT_OBJECT) {
                        FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
                        if (field.getDefiningClass().equals(owner) && field.getType().equals("Ljava/lang/String;")
                                && aliases.contains(((TwoRegisterInstruction) i).getRegisterB())) stores.add(k);
                    }
                    if (i.getOpcode().setsRegister()) {
                        int dest = ((OneRegisterInstruction) i).getRegisterA();
                        boolean carries = (i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                                || i.getOpcode() == Opcode.MOVE_OBJECT_16) && aliases.contains(((TwoRegisterInstruction) i).getRegisterB());
                        if (i.getOpcode() == Opcode.CHECK_CAST) carries = aliases.contains(dest);
                        aliases.remove(dest);
                        if (i.getOpcode().setsWideRegister()) aliases.remove(dest + 1);
                        if (carries) aliases.add(dest);
                        if (dest == nameRegister || i.getOpcode().setsWideRegister() && dest + 1 == nameRegister) nameAlive = false;
                    }
                }
            }
        }
        requireFeature(stores.size() == 1, "permalink has " + stores.size() + " owned String stores");
        return stores.iterator().next();
    }

    private static void featureLinks(Map<String, List<Method>> clean, Map<String, List<Method>> patched, Map<String, String> parents) {
        Method parser = featureTarget(clean, m -> m.getName().equals("unsafeParseFromJson")
                && m.getReturnType().equals("Ljava/lang/Object;") && holds(m, "permalink", "XDTPermalinkResponse"), "permalink parser");
        int store = ownedPermalinkStore(parser, parents);
        int link = ((TwoRegisterInstruction) instructions(parser).get(store)).getRegisterA();
        featureBody(parser, featureMethod(patched, featureSig(parser)), 0, Map.of(store, link), CLEAN_LINK);
        featureHostCalls(patched, CLEAN_LINK, Map.of(featureSig(parser), 1));

        // The share sheet's fetch reads that link through the response's getter of the same field,
        // and each read is followed by the post's code and author's name going to the extension.
        FieldReference field = (FieldReference) ((ReferenceInstruction) instructions(parser).get(store)).getReference();
        Set<String> chain = new HashSet<>();
        for (String type = field.getDefiningClass(); type != null && chain.add(type); type = parents.get(type)) { }
        Set<String> owners = new HashSet<>(chain);
        for (String type : chain) owners.addAll(INTERFACES.getOrDefault(type, List.of()));
        Set<String> getters = new HashSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (chain.contains(m.getDefiningClass()) && m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.IGET_OBJECT && reference(i).equals(field.toString()))) {
                getters.add(m.getName());
            }
        }
        // The network-only fetch also names itas-android on 451. Its caller owns the resume state.
        // Old synthetic fixtures have one labelled fetch and no coroutine prologue.
        FeaturePostReads postReads = featurePostReads();
        String media = postReads.post().type();
        List<Method> labelledFetches = clean.values().stream().flatMap(List::stream).filter(m ->
                m.getDefiningClass().equals(PERMALINK_REPOSITORY) && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().size() == 4 && m.getParameterTypes().get(1).toString().equals(media)
                && holds(m, "itas-android")).toList();
        List<Method> resumedFetches = labelledFetches.stream()
                .filter(m -> holds(m, "call to 'resume' before 'invoke' with coroutine")).toList();
        Method fetch = featureOne(resumedFetches.isEmpty() ? labelledFetches : resumedFetches, "post link fetch");
        List<Instruction> body = instructions(fetch);
        List<Integer> reads = linkReads(body, owners, getters);
        requireFeature(!reads.isEmpty(), "post link fetch never reads the permalink");
        List<Integer> posts = new ArrayList<>();
        for (int k = reads.get(reads.size() - 1); k < body.size(); k++) {
            if (body.get(k).getOpcode() == Opcode.IPUT_OBJECT && ((FieldReference) ((ReferenceInstruction) body.get(k)).getReference()).getType().equals(media)) posts.add(k);
        }
        requireFeature(posts.size() == 1, "post link fetch stores " + posts.size() + " posts with the link");
        int post = ((TwoRegisterInstruction) body.get(posts.get(0))).getRegisterA();
        FeatureFlow fetchFlow = new FeatureFlow(fetch);
        Map<Integer, FeatureBlock> blocks = new HashMap<>();
        for (int read : reads) {
            int value = ((OneRegisterInstruction) body.get(read + 1)).getRegisterA();
            blocks.put(read + 2, (now, at) -> featureLowLink(now, at, value, fetchFlow, read + 2, "post link hook",
                    (from, low) -> featureFetchLink(postReads, now, from, low, post, fetchFlow, read + 2)));
        }
        featureBody(fetch, featureMethod(patched, featureSig(fetch)), 0, Map.of(), POST_LINK, null, blocks);

        // Copy link and the other rows read the link themselves, in an object that holds its post
        // in one post field. Each read is followed by the post out of that field, then the same hook.
        Map<String, List<String>> postFields = new HashMap<>();
        for (List<ClassDef> found : CLEAN_CLASSES.values()) for (ClassDef cd : found) {
            for (Field f : cd.getInstanceFields()) if (f.getType().equals(media)) postFields.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(f.getName());
        }
        Map<String, Integer> calls = new HashMap<>(Map.of(featureSig(fetch), reads.size()));
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            String type = m.getDefiningClass();
            List<String> heldPosts = postFields.getOrDefault(type, List.of());
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null || heldPosts.size() != 1
                    || type.equals(PERMALINK_REPOSITORY) || type.startsWith("Lapp/morphe/extension/")) continue;
            List<Instruction> holder = instructions(m);
            List<Integer> holderReads = linkReads(holder, owners, getters);
            if (holderReads.isEmpty()) continue;
            int self = m.getImplementation().getRegisterCount() - m.getParameterTypes().size() - 1
                    - (int) m.getParameterTypes().stream().filter(p -> p.toString().equals("J") || p.toString().equals("D")).count();
            String held = type + "->" + heldPosts.get(0) + ":" + media;
            FeatureFlow holderFlow = new FeatureFlow(m);
            Map<Integer, FeatureBlock> holderBlocks = new HashMap<>();
            for (int read : holderReads) {
                int value = ((OneRegisterInstruction) holder.get(read + 1)).getRegisterA();
                holderBlocks.put(read + 2, (now, at) -> featureLowLink(now, at, value, holderFlow, read + 2, "holder link hook",
                        (from, low) -> featureHolderLink(postReads, now, from, low, self, held, holderFlow, read + 2)));
            }
            featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), POST_LINK, null, holderBlocks);
            calls.put(featureSig(m), holderReads.size());
        }
        requireFeature(calls.size() > 1, "nothing that holds a post reads the permalink");

        // Send, WhatsApp status or Instagram story, and WhatsApp quick sends read the link in a
        // coroutine that has let go of its post. The post goes to the extension against the
        // coroutine before the wait, and comes back out for the same hook after each read.
        Map<String, Integer> remembers = new TreeMap<>(), recalls = new TreeMap<>();
        boolean fetcher = false;
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            String type = m.getDefiningClass();
            if (m.getImplementation() == null || calls.containsKey(featureSig(m)) || type.equals(PERMALINK_REPOSITORY)
                    || type.startsWith("Lapp/morphe/extension/")) continue;
            List<Instruction> stock = instructions(m);
            List<Integer> stockReads = linkReads(stock, owners, getters);
            if (stockReads.isEmpty()) continue;
            List<Integer> fetches = new ArrayList<>();
            for (int k = 0; k < stock.size(); k++) if (plainFetch(stock.get(k), fetch)) fetches.add(k);
            int self = m.getImplementation().getRegisterCount() - 2;
            FeatureFlow resumedFlow = new FeatureFlow(m);
            Map<Integer, FeatureBlock> resumed = new HashMap<>();
            List<Integer> recalled = stockReads;
            final int key, recall;
            if (!fetches.isEmpty()) {
                // The receiver, then the four arguments: the post is the second and the continuation the last.
                key = invokeRegisters(stock.get(fetches.get(0)))[4];
                recall = key;
                for (int call : fetches) {
                    int[] arguments = invokeRegisters(stock.get(call));
                    requireFeature(arguments[4] == key, featureSig(m) + " hands the plain fetch more than one continuation");
                    resumed.put(call, (now, at) -> featureObjectPair(REMEMBER_POST, now, at, key, arguments[2], resumedFlow, call));
                }
                fetcher = true;
            } else if (m.getName().equals("invokeSuspend") && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                    && m.getParameterTypes().size() == 1 && m.getParameterTypes().get(0).toString().equals("Ljava/lang/Object;")
                    && m.getReturnType().equals("Ljava/lang/Object;") && !featureHandsLinkStraightBack(stock, stockReads, type)) {
                List<Integer> ownCasts = java.util.stream.IntStream.range(1, stock.size()).boxed()
                        .filter(cast -> ownPostCast(resumedFlow, cast, self, type)).toList();
                Set<Integer> postCasts = new TreeSet<>();
                Map<Integer, Integer> castAfter = new TreeMap<>();
                for (int read : stockReads) {
                    List<Integer> casts = ownCasts.stream()
                            .filter(cast -> cast < read && !resumedFlow.reachableWithoutEdge(read, cast, cast + 1)).toList();
                    if (casts.isEmpty()) {
                        castAfter.put(read, featureCastAfterRead(resumedFlow, ownCasts, read, featureSig(m)));
                    } else {
                        postCasts.add(featureOne(casts, featureSig(m) + " own post cast completed on every path to link read " + read));
                    }
                }
                recalled = stockReads.stream().filter(read -> !castAfter.containsKey(read)).toList();
                key = postCasts.isEmpty() ? -1 : featureOne(postCasts.stream().map(cast -> ((TwoRegisterInstruction) stock.get(cast - 1)).getRegisterB())
                        .distinct().toList(), featureSig(m) + " coroutine field receiver");
                for (int cast : postCasts) {
                    requireFeature(resumedFlow.parameterOnEveryPath(cast + 1, key, self),
                            featureSig(m) + " loses its coroutine alias before remembering the post");
                    int kept = registerA(stock.get(cast));
                    resumed.put(cast + 1, (now, at) -> featureObjectPair(REMEMBER_POST, now, at, key, kept, resumedFlow, cast + 1));
                }
                // 459's Share to Instagram reads the link a few instructions before it casts its post.
                // There the hook waits for the cast and takes the post the cast just made, and a branch
                // to the instruction after the cast skips it, since that one came with no link.
                for (Map.Entry<Integer, Integer> later : castAfter.entrySet()) {
                    int read = later.getKey(), cast = later.getValue();
                    requireFeature(!resumed.containsKey(cast + 1), featureSig(m) + " hooks the cast at " + cast + " twice");
                    int value = registerA(stock.get(read + 1)), made = registerA(stock.get(cast));
                    resumed.put(cast + 1, (FeatureInsert) (now, at) -> featureLowLink(now, at, value, resumedFlow, cast + 1, "after-cast link hook",
                            (from, low) -> featureFetchLink(postReads, now, from, low, made, resumedFlow, cast + 1)));
                }
                // The recall goes through this itself: 452 reuses the alias for an instance-of
                // between the cast and the read.
                recall = self;
                for (int read : stockReads) requireFeature(resumedFlow.parameterOnEveryPath(read + 2, self, self),
                        featureSig(m) + " lets go of this before recalling the post");
            } else {
                continue;
            }
            int remembered = (int) resumed.values().stream().filter(block -> !(block instanceof FeatureInsert)).count();
            if (remembered > 0) remembers.put(featureSig(m), remembered);
            for (int read : recalled) {
                int value = registerA(stock.get(read + 1));
                requireFeature(!resumed.containsKey(read + 2), featureSig(m) + " hooks instruction " + (read + 2) + " twice");
                resumed.put(read + 2, (now, at) -> featureLowLink(now, at, value, resumedFlow, read + 2, "resumed link hook",
                        (from, low) -> featureResumeLink(postReads, now, from, low, recall, resumedFlow, read + 2)));
            }
            featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), POST_LINK, null, resumed);
            if (!recalled.isEmpty()) recalls.put(featureSig(m), recalled.size());
            calls.put(featureSig(m), stockReads.size());
        }
        requireFeature(fetcher, "nothing outside a holder hands the plain fetch a post and reads the permalink");
        featureHostCalls(patched, POST_LINK, calls);
        featureHostCalls(patched, REMEMBER_POST, remembers);
        featureHostCalls(patched, REMEMBERED_POST, recalls);
    }

    /**
     * A body that never holds a post and answers each link it reads as its own result. 456's route
     * for opening a post in an Instagram story is one: it has only the post's server tree, and its
     * link already lost its tracking where the parser stored it, so there's no post to rebuild a link
     * from. Quick send's body looks the same once its cast to a post is gone, so every Object field of
     * its own [owner] that such a body reads in the run up to a read has to be cast on the spot.
     */
    private static boolean featureHandsLinkStraightBack(List<Instruction> body, List<Integer> reads, String owner) {
        String post = featurePost().type();
        if (body.stream().anyMatch(i -> i.getOpcode() == Opcode.CHECK_CAST && reference(i).equals(post))) return false;
        for (int read : reads) {
            if (read + 2 >= body.size() || body.get(read + 2).getOpcode() != Opcode.RETURN_OBJECT
                    || registerA(body.get(read + 2)) != registerA(body.get(read + 1))) return false;
            int start = 0;
            for (int at = read - 1; at >= 0; at--) {
                Opcode opcode = body.get(at).getOpcode();
                if (!opcode.canContinue() || opcode == Opcode.PACKED_SWITCH || opcode == Opcode.SPARSE_SWITCH) { start = at + 1; break; }
            }
            List<Integer> held = new ArrayList<>();
            for (int at = start; at < read; at++) {
                if (body.get(at).getOpcode() == Opcode.IGET_OBJECT
                        && ((ReferenceInstruction) body.get(at)).getReference() instanceof FieldReference f
                        && f.getDefiningClass().equals(owner) && f.getType().equals("Ljava/lang/Object;")) held.add(at);
            }
            if (held.isEmpty()) return false;
            for (int at : held) {
                Instruction cast = body.get(at + 1);
                if (cast.getOpcode() != Opcode.CHECK_CAST || registerA(cast) != registerA(body.get(at))) return false;
            }
        }
        return true;
    }

    /** A call to the repository's plain fetch: a post in, the answer out, and not [own], the fetch hooked inside. */
    private static boolean plainFetch(Instruction i, Method own) {
        if ((i.getOpcode() != Opcode.INVOKE_VIRTUAL && i.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE)
                || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) return false;
        MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
        return call.getDefiningClass().equals(PERMALINK_REPOSITORY) && call.getReturnType().equals("Ljava/lang/Object;")
                && call.getParameterTypes().size() == 4 && call.getParameterTypes().get(1).toString().equals(featurePost().type())
                && !featureSig(call).equals(featureSig(own));
    }

    /** A post field read through the coroutine's entry this, including proven low-register copies. */
    private static boolean ownPostCast(FeatureFlow flow, int k, int self, String owner) {
        List<Instruction> body = flow.layout.instructions;
        if (body.get(k).getOpcode() != Opcode.CHECK_CAST || !reference(body.get(k)).equals(featurePost().type())
                || body.get(k - 1).getOpcode() != Opcode.IGET_OBJECT) return false;
        TwoRegisterInstruction load = (TwoRegisterInstruction) body.get(k - 1);
        if (load.getRegisterA() != registerA(body.get(k))
                || !((FieldReference) ((ReferenceInstruction) load).getReference()).getDefiningClass().equals(owner)
                || !flow.parameterOnEveryPath(k - 1, load.getRegisterB(), self)) return false;
        for (int from = 0; from < body.size(); from++) {
            if (from != k - 1 && flow.normal.get(from).contains(k) || flow.guarded.get(from).contains(k)) return false;
        }
        return true;
    }

    /**
     * The cast of the coroutine's own post in [casts] that the run from the link read at [read] gets
     * to straight, with the link still in its register: each instruction leads only to the next,
     * nothing else leads into the next and nothing on the way can throw to a handler.
     */
    private static int featureCastAfterRead(FeatureFlow flow, List<Integer> casts, int read, String where) {
        List<Instruction> body = flow.layout.instructions;
        int link = registerA(body.get(read + 1));
        int[] into = new int[body.size()];
        for (int from = 0; from < body.size(); from++) {
            for (int to : flow.normal.get(from)) into[to]++;
            for (int to : flow.exceptional.get(from)) into[to]++;
        }
        for (int at = read + 1; at < body.size() - 1; at++) {
            if (!flow.normal.get(at).equals(List.of(at + 1)) || !flow.exceptional.get(at).isEmpty() || into[at + 1] != 1) break;
            if (casts.contains(at + 1)) return at + 1;
            Instruction next = body.get(at + 1);
            if (next.getOpcode().setsRegister() && (registerA(next) == link || next.getOpcode().setsWideRegister() && registerA(next) + 1 == link)) break;
        }
        requireFeature(false, where + " reads the link at " + read + " without one cast of its own post field on every path there or straight after");
        return -1;
    }

    /**
     * An extension call on two objects, just before [stock]'s instruction [site]. Each argument
     * above v15 is first copied, in order, into a local nothing reads from the site on (#20).
     */
    private static int featureObjectPair(String hook, List<Instruction> body, int at, int first, int second, FeatureFlow stock, int site) {
        List<Integer> high = java.util.stream.IntStream.of(first, second).filter(r -> r > 15).distinct().boxed().toList();
        int locals = featureParameterRegister(stock.method, 0) - (AccessFlags.STATIC.isSet(stock.method.getAccessFlags()) ? 0 : 1);
        Map<Integer, Integer> low = new HashMap<>();
        for (int n = 0; n < high.size(); n++) {
            int from = high.get(n), k = at + n;
            requireFeature(k < body.size() && body.get(k).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                    && ((TwoRegisterInstruction) body.get(k)).getRegisterB() == from, hook + " doesn't copy v" + from + " down at instruction " + k);
            int copy = registerA(body.get(k));
            requireFeature(copy < 16 && copy < locals && copy != first && copy != second && !low.containsValue(copy),
                    hook + " copies v" + from + " into v" + copy + " at instruction " + k);
            featureScratch(stock, site, hook + " copy at instruction " + k, copy);
            low.put(from, copy);
        }
        int call = at + high.size();
        requireFeature(call < body.size() && isStaticInvoke(body.get(call).getOpcode()) && reference(body.get(call)).equals(hook)
                && Arrays.equals(invokeRegisters(body.get(call)), new int[]{low.getOrDefault(first, first), low.getOrDefault(second, second)}),
                "missing or miswired " + hook + " at instruction " + call);
        return high.size() + 1;
    }

    /**
     * [hook] on the link [stock] read into [value], in front of its instruction [site], answering the
     * hook's length from where it starts and the register it gets the link in. The hook's calls take
     * 4-bit registers, so a link above v15, and only such a link, goes down into a free local first
     * and back up after (454's ARMv7 and x86 Share to Instagram).
     */
    private static int featureLowLink(List<Instruction> body, int at, int value, FeatureFlow stock, int site, String what,
            java.util.function.IntBinaryOperator hook) {
        if (value <= 15) return hook.applyAsInt(at, value);
        requireFeature(at < body.size() && body.get(at).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && ((TwoRegisterInstruction) body.get(at)).getRegisterB() == value, what + " doesn't copy the link in v" + value + " down at " + at);
        int link = registerA(body.get(at));
        requireFeature(link < 16, what + " copies the link into v" + link + ", above v15, at " + at);
        featureScratch(stock, site, what + " at instruction " + at, link);
        int back = at + 1 + hook.applyAsInt(at + 1, link);
        requireFeature(back < body.size() && body.get(back).getOpcode() == Opcode.MOVE_OBJECT_FROM16 && registerA(body.get(back)) == value
                && ((TwoRegisterInstruction) body.get(back)).getRegisterB() == link, what + " doesn't copy the link back into v" + value + " at " + back);
        return back + 1 - at;
    }

    /**
     * The fetch's hook on the link in [link]: the post the fetch stores, in [post], and copied into
     * a free local first when it sits above v15, since the hook's getters name 4-bit registers.
     */
    private static int featureFetchLink(FeaturePostReads reads, List<Instruction> body, int at, int link, int post,
            FeatureFlow stock, int site) {
        if (post <= 15) return featurePostLink(reads, body, at, link, post, stock, site);
        requireFeature(at < body.size() && body.get(at).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && ((TwoRegisterInstruction) body.get(at)).getRegisterB() == post, "post link hook doesn't copy the post in v" + post + " down at " + at);
        int held = registerA(body.get(at));
        requireFeature(held < 16 && held != link, "post link hook copies the post into v" + held + " at " + at);
        featureScratch(stock, site, "post link hook at instruction " + at, held);
        return 1 + featurePostLink(reads, body, at + 1, link, held, stock, site);
    }

    /**
     * A resumed share's hook in front of [stock]'s instruction [site]: the post kept against [key]
     * back out of the extension into a free local, cast to a post, then the fetch's hook with it.
     */
    private static int featureResumeLink(FeaturePostReads reads, List<Instruction> body, int at, int link, int key,
            FeatureFlow stock, int site) {
        requireFeature(at + 3 <= body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(REMEMBERED_POST)
                && Arrays.equals(invokeRegisters(body.get(at)), new int[]{key}) && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                "missing or miswired " + REMEMBERED_POST + " at instruction " + at);
        int post = registerA(body.get(at + 1));
        requireFeature(post != key && post != link && body.get(at + 2).getOpcode() == Opcode.CHECK_CAST
                && registerA(body.get(at + 2)) == post && reference(body.get(at + 2)).equals(reads.post().type()),
                "resumed link hook doesn't cast the post it got back at " + (at + 2));
        featureScratch(stock, site, "resumed link hook at instruction " + at, post);
        return 3 + featurePostLink(reads, body, at + 3, link, post, stock, site);
    }

    /**
     * Throws naming [hook] unless each of [scratch], registers a hook in front of [stock]'s
     * instruction [site] writes for itself, is one nothing reads from there on before writing it,
     * a handler of a try the site sits in included. Every path out of the hook goes to the site or
     * those handlers: featureBody holds branches to the site to the hook's first instruction and
     * relocates each try range around it. A register still read there would be swapped for the
     * hook's own value without a word; the method verifies all the same when the kinds agree.
     */
    private static void featureScratch(FeatureFlow stock, int site, String hook, int... scratch) {
        for (int register : scratch) {
            List<Integer> reads = stock.readsFrom(site, register);
            requireFeature(reads.isEmpty(), hook + " writes v" + register + ", which " + featureSig(stock.method)
                    + " reads from its instruction " + site + " on, at " + reads);
        }
    }

    /** The reads of the permalink in [body]: a call to one of [getters] on [owners], and its result. */
    private static List<Integer> linkReads(List<Instruction> body, Set<String> owners, Set<String> getters) {
        List<Integer> reads = new ArrayList<>();
        for (int k = 0; k + 1 < body.size(); k++) {
            Instruction i = body.get(k);
            if ((i.getOpcode() != Opcode.INVOKE_INTERFACE && i.getOpcode() != Opcode.INVOKE_VIRTUAL)
                    || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
            MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
            if (owners.contains(call.getDefiningClass()) && getters.contains(call.getName()) && call.getParameterTypes().isEmpty()
                    && call.getReturnType().equals("Ljava/lang/String;") && body.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT) reads.add(k);
        }
        return reads;
    }

    /**
     * A holder's hook in front of [stock]'s instruction [site]: this into a free local, the post out
     * of the holder's post field, then the fetch's hook with that post.
     */
    private static int featureHolderLink(FeaturePostReads reads, List<Instruction> body, int at, int link, int self, String post,
            FeatureFlow stock, int site) {
        requireFeature(at + 2 <= body.size() && body.get(at).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && body.get(at + 1).getOpcode() == Opcode.IGET_OBJECT, "holder link hook doesn't load its post at " + at);
        TwoRegisterInstruction copy = (TwoRegisterInstruction) body.get(at), load = (TwoRegisterInstruction) body.get(at + 1);
        int media = copy.getRegisterA();
        requireFeature(copy.getRegisterB() == self && media < self, "holder link hook reads its post through another register than this");
        requireFeature(load.getRegisterA() == media && load.getRegisterB() == media && reference(body.get(at + 1)).equals(post),
                "holder link hook reads another field than " + post);
        featureScratch(stock, site, "holder link hook at instruction " + at, media);
        return 2 + featurePostLink(reads, body, at + 2, link, media, stock, site);
    }

    /**
     * What the post link hook reads, found as Sanitize sharing links finds it: the post's and the
     * user's live tree models, and the fields of their data the post answers "code" and "user" with
     * and the user "username".
     */
    private record FeaturePostReads(TreeModel post, FieldReference code, FieldReference author, TreeModel user, FieldReference username) {}

    private static FeaturePostReads featurePostReads() {
        TreeModel post = featurePost(), user = featureUser();
        return new FeaturePostReads(post, featureModelField(post, "code", "Ljava/lang/String;"), featureModelField(post, "user", user.type()),
                user, featureModelField(user, "username", "Ljava/lang/String;"));
    }

    /**
     * The hook after one link read, in front of [stock]'s instruction [site]: null code and name,
     * the post's code and its author's username when there is a post and an author, then the
     * extension with the link, the name and the code, its answer replacing the link. Since 458 each
     * value is two reads into its own register, the model's data then the field on it, and only the
     * post and the author are checked for null. The code and the name go in registers nothing reads
     * from the site on.
     */
    private static int featurePostLink(FeaturePostReads reads, List<Instruction> body, int at, int link, int post,
            FeatureFlow stock, int site) {
        Opcode[] shape = {Opcode.CONST_4, Opcode.CONST_4, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT,
                Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT,
                Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT};
        requireFeature(at + shape.length <= body.size(), "post link hook cut short at " + at);
        for (int n = 0; n < shape.length; n++) requireFeature(body.get(at + n).getOpcode() == shape[n], "post link hook differs at " + (at + n));
        int code = registerA(body.get(at)), name = registerA(body.get(at + 1));
        requireFeature(((WideLiteralInstruction) body.get(at)).getWideLiteral() == 0 && ((WideLiteralInstruction) body.get(at + 1)).getWideLiteral() == 0,
                "post link hook doesn't start from null");
        requireFeature(new HashSet<>(List.of(code, name, link, post)).size() == 4, "post link hook shares a register");
        requireFeature(registerA(body.get(at + 2)) == post && lands(body, at + 2) == at + 10, "post link hook's post check skips the wrong way");
        requireFeature(featureReadsInto(body, at + 3, post, code, reads.post().reads(reads.code())),
                "post link hook doesn't read " + reads.post().reads(reads.code()) + " off the post into v" + code);
        requireFeature(featureReadsInto(body, at + 5, post, name, reads.post().reads(reads.author())),
                "post link hook doesn't read " + reads.post().reads(reads.author()) + " off the post into v" + name);
        requireFeature(registerA(body.get(at + 7)) == name && lands(body, at + 7) == at + 10, "post link hook's author check skips the wrong way");
        requireFeature(featureReadsInto(body, at + 8, name, name, reads.user().reads(reads.username())),
                "post link hook doesn't read " + reads.user().reads(reads.username()) + " off the author into v" + name);
        requireFeature(reference(body.get(at + 10)).equals(POST_LINK) && Arrays.equals(invokeRegisters(body.get(at + 10)), new int[]{link, name, code})
                && registerA(body.get(at + 11)) == link, "missing or miswired " + POST_LINK + " at instruction " + (at + 10));
        featureScratch(stock, site, "post link hook at instruction " + at, code, name);
        return shape.length;
    }

    /** Whether [body] from [at] reads each of [reads] into [into] with iget-object, the first off [from] and each next off the one before. */
    private static boolean featureReadsInto(List<Instruction> body, int at, int from, int into, List<String> reads) {
        for (int n = 0; n < reads.size(); n++) {
            Instruction read = body.get(at + n);
            if (read.getOpcode() != Opcode.IGET_OBJECT || registerA(read) != into || !reference(read).equals(reads.get(n))
                    || ((TwoRegisterInstruction) read).getRegisterB() != (n == 0 ? from : into)) return false;
        }
        return true;
    }

    private static int registerA(Instruction i) {
        return ((OneRegisterInstruction) i).getRegisterA();
    }

    /** The index a forward branch at [index] lands on, or -1 when it lands between instructions or behind. */
    private static int lands(List<Instruction> body, int index) {
        int offset = ((OffsetInstruction) body.get(index)).getCodeOffset(), units = 0, k = index;
        while (units < offset && k < body.size()) units += body.get(k++).getCodeUnits();
        return offset > 0 && units == offset ? k : -1;
    }

    private static void featureAnalytics(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        int mask = featureConstant(patched, "analyticsAddressMask", "I");
        requireFeature(mask > 0 && (mask & ~7) == 0, "analytics has no valid recorded address coverage");
        Map<Method, Map<Integer, Integer>> wraps = new LinkedHashMap<>();
        if ((mask & 1) != 0) {
            Method pigeon = featureTarget(clean, m -> AccessFlags.STATIC.isSet(m.getAccessFlags())
                    && m.getReturnType().equals("Ljava/lang/String;") && m.getParameterTypes().equals(List.of("Ljava/lang/String;", "Z"))
                    && holds(m, "/pigeon_nest", "/logging_client_events"), "PIGEON");
            Map<Integer, Integer> returns = new TreeMap<>();
            List<Instruction> body = instructions(pigeon);
            for (int k = 0; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.RETURN_OBJECT)
                returns.put(k, ((OneRegisterInstruction) body.get(k)).getRegisterA());
            requireFeature(!returns.isEmpty(), "PIGEON has no address returns");
            wraps.put(pigeon, returns);
        }
        // A literal answer's hook goes in without labels: a branch onto its return carries some other
        // answer (454's notifications provider jumps there with its database) and must skip the hook.
        Map<Method, Map<Integer, FeatureBlock>> literals = new LinkedHashMap<>();
        if ((mask & 2) != 0) {
            int sites = 0;
            for (List<Method> definitions : clean.values()) for (Method m : definitions) {
                List<Instruction> body = instructions(m);
                for (int k = 1; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.RETURN_OBJECT
                        && reference(body.get(k - 1)).equals(LOGGING_URL)
                        && (body.get(k - 1).getOpcode() == Opcode.CONST_STRING || body.get(k - 1).getOpcode() == Opcode.CONST_STRING_JUMBO)
                        && ((OneRegisterInstruction) body.get(k - 1)).getRegisterA() == ((OneRegisterInstruction) body.get(k)).getRegisterA()) {
                    int register = ((OneRegisterInstruction) body.get(k)).getRegisterA();
                    FeatureInsert hook = (now, at) -> {
                        featureCall(now, at, ENDPOINT, register, register);
                        return 2;
                    };
                    literals.computeIfAbsent(m, key -> new TreeMap<>()).put(k, hook);
                    wraps.computeIfAbsent(m, key -> new TreeMap<>());
                    sites++;
                }
            }
            requireFeature(sites > 0, "DEFAULT has no literal address answers");
        }
        if ((mask & 4) != 0) {
            Method mqtt = featureTarget(clean, m -> m.getName().equals("<init>")
                    && m.getParameterTypes().equals(List.of("Lorg/json/JSONObject;"))
                    && holds(m, "analytics_endpoint", LOGGING_URL), "MQTT");
            List<Instruction> body = instructions(mqtt);
            int key = -1, read = -1;
            for (int k = 0; k < body.size(); k++) {
                if (reference(body.get(k)).equals("analytics_endpoint") && key < 0) key = k;
                if (key >= 0 && body.get(k).getOpcode() == Opcode.MOVE_RESULT_OBJECT) { read = k; break; }
            }
            requireFeature(read >= 0 && read + 1 < body.size(), "MQTT never reads its analytics address");
            wraps.computeIfAbsent(mqtt, unused -> new TreeMap<>()).put(read + 1, ((OneRegisterInstruction) body.get(read)).getRegisterA());
        }
        Map<String, Integer> calls = new TreeMap<>();
        for (Map.Entry<Method, Map<Integer, Integer>> e : wraps.entrySet()) {
            Map<Integer, FeatureBlock> inserted = literals.getOrDefault(e.getKey(), Map.of());
            featureBody(e.getKey(), featureMethod(patched, featureSig(e.getKey())), 0, e.getValue(), ENDPOINT, null, inserted);
            calls.put(featureSig(e.getKey()), e.getValue().size() + inserted.size());
        }
        featureHostCalls(patched, ENDPOINT, calls);
    }

    private static void featureTrust(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featureTarget(clean, m -> m.getParameterTypes().isEmpty() && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && !callSites(instructions(m), "Landroid/content/pm/SigningInfo;->getApkContentsSigners()[Landroid/content/pm/Signature;").isEmpty()
                && !callSites(instructions(m), "Landroid/content/pm/SigningInfo;->getSigningCertificateHistory()[Landroid/content/pm/Signature;").isEmpty()
                && instructions(m).stream().anyMatch(i -> reference(i).equals("Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;")),
                "signature wrapper");
        Method actual = featureMethod(patched, featureSig(stock));
        List<Instruction> body = instructions(actual);
        requireFeature(body.size() >= 9 && body.get(0).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && body.get(1).getOpcode() == Opcode.IGET_OBJECT && body.get(4).getOpcode() == Opcode.IF_EQZ
                && body.get(5).getOpcode() == Opcode.NEW_INSTANCE && body.get(6).getOpcode() == Opcode.CONST_4
                && body.get(7).getOpcode() == Opcode.INVOKE_DIRECT && body.get(8).getOpcode() == Opcode.RETURN_OBJECT,
                "signature wrapper prefix is missing");
        FieldReference info = (FieldReference) ((ReferenceInstruction) body.get(1)).getReference();
        requireFeature(info.getDefiningClass().equals(stock.getDefiningClass()) && info.getType().equals("Landroid/content/pm/PackageInfo;")
                && instructions(stock).stream().anyMatch(i -> reference(i).equals(info.toString())), "signature wrapper reads the wrong PackageInfo");
        int self = actual.getImplementation().getRegisterCount() - 1;
        requireFeature(((TwoRegisterInstruction) body.get(0)).getRegisterA() == 0
                && ((TwoRegisterInstruction) body.get(0)).getRegisterB() == self
                && ((TwoRegisterInstruction) body.get(1)).getRegisterA() == 0 && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == 0,
                "signature wrapper uses the wrong PackageInfo receiver");
        // The prefix writes v0 (the receiver copy, the PackageInfo, the result), v1 (the signers) and v2 (the false flag)
        // before the stock body runs. Each has to be a local, below the register `this` and the parameters start at.
        int locals = actual.getImplementation().getRegisterCount() - 1 - actual.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        for (int k : new int[]{0, 1, 3, 5, 6}) {
            int written = ((OneRegisterInstruction) body.get(k)).getRegisterA();
            requireFeature(written < locals, "signature wrapper writes v" + written + ", which is " + (written == locals ? "this" : "a parameter")
                    + " and not one of the method's " + locals + (locals == 1 ? " local" : " locals"));
        }
        featureCall(body, 2, SIGNERS, 0, 1);
        requireFeature(((OneRegisterInstruction) body.get(4)).getRegisterA() == 1
                && ((OneRegisterInstruction) body.get(5)).getRegisterA() == 0 && reference(body.get(5)).equals(stock.getReturnType())
                && ((OneRegisterInstruction) body.get(6)).getRegisterA() == 2 && ((WideLiteralInstruction) body.get(6)).getWideLiteral() == 0
                && reference(body.get(7)).equals(stock.getReturnType() + "-><init>(Ljava/util/List;ZZ)V")
                && Arrays.equals(invokeRegisters(body.get(7)), new int[]{0, 1, 2, 2})
                && ((OneRegisterInstruction) body.get(8)).getRegisterA() == 0, "signature wrapper changes result flags or constructor");
        Layout layout = new Layout(actual.getImplementation());
        requireFeature(layout.addresses.get(4) + ((OffsetInstruction) body.get(4)).getCodeOffset() == layout.addresses.get(9),
                "null signers do not fall back to the original body");
        featureBody(stock, actual, 9, Map.of(), SIGNERS);
        featureHostCalls(patched, SIGNERS, Map.of(featureSig(stock), 1));
        featureShareTiles(clean, patched);
    }

    /** The strings a method holds, as {@link #holds} reads them. */
    private static Set<String> featureStrings(Method m) {
        Set<String> strings = new HashSet<>();
        for (Instruction i : instructions(m)) if (i instanceof ReferenceInstruction r && r.getReference() instanceof StringReference s) {
            strings.add(s.getString());
        }
        return strings;
    }

    /**
     * The strings a share tile names: its own, and those of the static methods of its own class it
     * calls. 456 on, WhatsApp's tile builds its status intent in one beside the lambda.
     */
    private static Set<String> featureTileStrings(Map<String, List<Method>> clean, Method m) {
        Set<String> strings = featureStrings(m);
        for (Instruction i : instructions(m)) {
            if (i.getOpcode() != Opcode.INVOKE_STATIC && i.getOpcode() != Opcode.INVOKE_STATIC_RANGE) continue;
            MethodReference called = (MethodReference) ((ReferenceInstruction) i).getReference();
            if (!called.getDefiningClass().equals(m.getDefiningClass())) continue;
            for (Method helper : clean.getOrDefault(featureSig(called), List.of())) {
                if (AccessFlags.STATIC.isSet(helper.getAccessFlags())) strings.addAll(featureStrings(helper));
            }
        }
        return strings;
    }

    /** A Kotlin lambda's body: invoke or invokeSuspend, taking and answering an Object. */
    private static boolean featureIsLambdaBody(Method m) {
        return (m.getName().equals("invoke") || m.getName().equals("invokeSuspend")) && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("Ljava/lang/Object;"));
    }

    /** A launcher call: an instance method taking a context and an intent and answering whether it started anything. */
    private static boolean featureIsTileLaunch(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_VIRTUAL) return false;
        MethodReference called = (MethodReference) ((ReferenceInstruction) i).getReference();
        return called.getReturnType().equals("Z")
                && called.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("Landroid/content/Context;", "Landroid/content/Intent;"));
    }

    /** A call to a static helper taking a context and an intent and answering nothing, which may be an outlined launch. */
    private static boolean featureIsOutlinedLaunch(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_STATIC) return false;
        MethodReference called = (MethodReference) ((ReferenceInstruction) i).getReference();
        return called.getReturnType().equals("V")
                && called.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("Landroid/content/Context;", "Landroid/content/Intent;"));
    }

    /**
     * The launcher [helper] calls, when it is one Redex outlined from the tiles: static, it hands its
     * context and intent to the launcher as its last act and drops the answer, launching nothing else.
     */
    private static String featureOutlinedLauncher(Map<String, List<Method>> clean, String helper) {
        List<Method> found = clean.getOrDefault(helper, List.of());
        if (found.size() != 1 || found.get(0).getImplementation() == null) return null;
        Method m = found.get(0);
        List<Instruction> body = instructions(m);
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || body.size() < 2 || body.get(body.size() - 1).getOpcode() != Opcode.RETURN_VOID
                || !featureIsTileLaunch(body.get(body.size() - 2)) || body.stream().filter(DexDiff::featureIsTileLaunch).count() != 1) return null;
        int context = m.getImplementation().getRegisterCount() - 2;
        int[] launch = invokeRegisters(body.get(body.size() - 2));
        return launch.length == 3 && launch[1] == context && launch[2] == context + 1 && launch[0] < context
                ? reference(body.get(body.size() - 2)) : null;
    }

    /**
     * The share sheet's tiles: the lambdas that start the apps, the launcher every one of them goes
     * through, and the answering twin the patch adds beside each helper Redex outlined a launch into.
     */
    private record FeatureTiles(String launcher, List<Method> lambdas, Map<String, String> twins) {}

    /**
     * The share sheet's tiles, found the way the patch finds them. 453 kept them in one lambda; 454
     * spreads them over three. The tiles for Instagram, Facebook and WhatsApp name their share actions
     * and give the launcher, directly or through a static helper Redex outlined (455's ARMv7 builds and
     * its first x86 one). Messenger's is the one lambda naming Messenger, or Facebook's share entry
     * where Messenger's name is outlined, that hands that launcher an intent and drops the answer.
     * On 456 WhatsApp's link sits in a static method of the tile's own class.
     */
    private static FeatureTiles featureShareTileLambdas(Map<String, List<Method>> clean) {
        List<Method> named = new ArrayList<>();
        Map<Method, Set<String>> tileStrings = new HashMap<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!featureIsLambdaBody(m)) continue;
            Set<String> strings = featureTileStrings(clean, m);
            if (holds(m, MESSENGER) || holds(m, FACEBOOK_SHARE_ALIAS) || SHARE_TILE_ACTIONS.stream().anyMatch(strings::contains)) {
                named.add(m);
                tileStrings.put(m, strings);
            }
        }
        List<Method> apps = named.stream().filter(m -> SHARE_TILE_ACTIONS.stream().anyMatch(tileStrings.get(m)::contains)).toList();
        for (String action : SHARE_TILE_ACTIONS) requireFeature(apps.stream().anyMatch(m -> tileStrings.get(m).contains(action)), "no share tile starts " + action);
        List<Instruction> calls = apps.stream().flatMap(m -> instructions(m).stream()).toList();
        Map<String, String> twins = new TreeMap<>();
        List<String> launchers = new ArrayList<>(calls.stream().filter(DexDiff::featureIsTileLaunch).map(DexDiff::reference).toList());
        for (String helper : calls.stream().filter(DexDiff::featureIsOutlinedLaunch).map(DexDiff::reference).distinct().toList()) {
            String outlined = featureOutlinedLauncher(clean, helper);
            if (outlined == null) continue;
            launchers.add(outlined);
            int open = helper.indexOf('(');
            twins.put(helper, helper.substring(0, open) + "Answer" + helper.substring(open, helper.lastIndexOf(')') + 1) + "Z");
        }
        launchers = launchers.stream().distinct().toList();
        requireFeature(launchers.size() == 1, "the tiles for Instagram, Facebook and WhatsApp use " + launchers.size() + " launchers");
        String launcher = launchers.get(0);
        List<Method> messenger = named.stream().filter(m -> {
            List<Instruction> body = instructions(m);
            if (!holds(m, MESSENGER) && !holds(m, FACEBOOK_SHARE_ALIAS)) return false;
            for (int k = 0; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(body.get(k)).equals(launcher)
                    && (k + 1 >= body.size() || body.get(k + 1).getOpcode() != Opcode.MOVE_RESULT)) return true;
            return false;
        }).toList();
        requireFeature(messenger.size() == 1, messenger.size() + " lambdas look like Messenger's tile");
        Map<String, Method> tiles = new LinkedHashMap<>();
        for (Method m : apps) tiles.put(featureSig(m), m);
        tiles.put(featureSig(messenger.get(0)), messenger.get(0));
        return new FeatureTiles(launcher, new ArrayList<>(tiles.values()), twins);
    }

    /**
     * Share tiles on a re-signed build: each launch in each tile hands the launcher's answer and the
     * same context and intent to the extension, the answer in a register nothing reads after it, and
     * nothing else in the tile changes. A launch whose answer Threads reads hands over that register
     * and takes the extension's answer back in it. A launch through an outlined helper calls the
     * helper's twin instead, which is the helper with the launcher's answer handed back; the helper
     * stays as it was. Nothing else in Threads calls the extension.
     */
    private static void featureShareTiles(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        FeatureTiles tiles = featureShareTileLambdas(clean);
        for (Map.Entry<String, String> e : tiles.twins().entrySet()) {
            Method helper = featureMethod(clean, e.getKey()), twin = featureMethod(patched, e.getValue());
            featureBody(helper, featureMethod(patched, e.getKey()), 0, Map.of(), OPEN_REFUSED_TILE);
            List<Instruction> stock = instructions(helper), copy = instructions(twin);
            int end = stock.size() - 1, launcher = invokeRegisters(stock.get(end - 1))[0];
            requireFeature(twin.getAccessFlags() == helper.getAccessFlags()
                    && twin.getImplementation().getRegisterCount() == helper.getImplementation().getRegisterCount()
                    && copy.size() == stock.size() + 1
                    && copy.subList(0, end).stream().map(DexDiff::featureInstruction).toList()
                            .equals(stock.subList(0, end).stream().map(DexDiff::featureInstruction).toList())
                    && copy.get(end).getOpcode() == Opcode.MOVE_RESULT && registerA(copy.get(end)) == launcher
                    && copy.get(end + 1).getOpcode() == Opcode.RETURN && registerA(copy.get(end + 1)) == launcher,
                    e.getValue() + " isn't " + e.getKey() + " handing back its launch's answer");
        }
        Map<String, Integer> calls = new TreeMap<>();
        for (Method stock : tiles.lambdas()) {
            FeatureFlow flow = new FeatureFlow(stock);
            List<Instruction> code = instructions(stock);
            Map<Integer, FeatureBlock> hooks = new HashMap<>();
            for (int k = 0; k < code.size(); k++) {
                boolean direct = code.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(code.get(k)).equals(tiles.launcher());
                String twin = code.get(k).getOpcode() == Opcode.INVOKE_STATIC ? tiles.twins().get(reference(code.get(k))) : null;
                if (!direct && twin == null) continue;
                int[] launch = invokeRegisters(code.get(k));
                // The launcher takes the context and intent after itself, an outlined helper's twin takes them alone.
                int context = direct ? launch[1] : launch[0], intent = direct ? launch[2] : launch[1];
                int index = k, next = k + 1;
                if (direct && next < code.size() && code.get(next).getOpcode() == Opcode.MOVE_RESULT) {
                    int answer = registerA(code.get(next));
                    // Put in front of what follows the answer, so a branch landing there, from a
                    // path that made no launch (457 joins its two Instagram launches there), skips it.
                    hooks.put(next + 1, (FeatureInsert) (body, at) -> {
                        requireFeature(at + 1 < body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(OPEN_REFUSED_TILE)
                                && Arrays.equals(invokeRegisters(body.get(at)), new int[]{answer, context, intent}),
                                "the share tile launch before original instruction " + next + " doesn't hand its answer, context and intent to " + OPEN_REFUSED_TILE);
                        requireFeature(body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && registerA(body.get(at + 1)) == answer,
                                "the share tile launch before original instruction " + next + " drops what the extension answered");
                        return 2;
                    });
                    continue;
                }
                FeatureBlock answered = (body, at) -> {
                    requireFeature(at + 1 < body.size() && body.get(at).getOpcode() == Opcode.MOVE_RESULT,
                            "the share tile launch before original instruction " + next + " drops its answer");
                    int answer = registerA(body.get(at));
                    requireFeature(isStaticInvoke(body.get(at + 1).getOpcode()) && reference(body.get(at + 1)).equals(OPEN_REFUSED_TILE)
                            && Arrays.equals(invokeRegisters(body.get(at + 1)), new int[]{answer, context, intent}),
                            "the share tile launch before original instruction " + next + " doesn't hand its answer, context and intent to " + OPEN_REFUSED_TILE);
                    requireFeature(flow.readsFrom(next, answer).isEmpty(), "the share tile hook clobbers v" + answer + ", which is read after it");
                    return 2;
                };
                if (direct) hooks.put(next, answered);
                else hooks.put(index, (FeatureSwap) (body, at) -> {
                    requireFeature(isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(twin)
                            && Arrays.equals(invokeRegisters(body.get(at)), launch),
                            "the share tile launch at original instruction " + index + " doesn't call " + twin + " with its context and intent");
                    return 1 + answered.check(body, at + 1);
                });
            }
            requireFeature(!hooks.isEmpty(), featureSig(stock) + " has no share tile launch");
            featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(), OPEN_REFUSED_TILE, null, hooks);
            calls.put(featureSig(stock), hooks.size());
        }
        featureHostCalls(patched, OPEN_REFUSED_TILE, calls);
    }

    /**
     * Open links in browser: Threads' browser launcher asks the extension first. Its first seven
     * instructions copy this into a local, read the context and the link from the launcher's fields,
     * call the extension, and return when the link went out. A kept link falls through to the stock
     * launcher, unchanged. 458 moves the launcher's work into a static method that takes the
     * launcher first, and the hook goes in the one instance method of its class that runs it; the
     * fields are still read off the work.
     */
    private static void featureBrowser(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        // 456 on, the launcher takes a boolean, so this sits below the parameters' words.
        Method work = featureTarget(clean, m -> m.getReturnType().equals("V") && holds(m, LAUNCHER_MESSAGE)
                && (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || browserTakesItself(m)), "browser launcher");
        Method stock = browserEntry(clean, work);
        int locals = featureThis(stock);
        String linkField = featureLauncherLink(work);
        String contextField = featureOne(instructions(work).stream().filter(i -> i instanceof ReferenceInstruction r
                && r.getReference() instanceof FieldReference f && f.getType().equals("Landroid/content/Context;")).map(DexDiff::reference).distinct().toList(),
                "browser launcher's context field");
        Method actual = featureMethod(patched, featureSig(stock));
        List<Instruction> body = instructions(actual);
        requireFeature(body.size() >= 7 && body.subList(0, 7).stream().map(Instruction::getOpcode).toList().equals(List.of(
                Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID))
                && reference(body.get(3)).equals(OPEN_LINK), "browser launcher hook is missing");
        TwoRegisterInstruction self = (TwoRegisterInstruction) body.get(0), context = (TwoRegisterInstruction) body.get(1), url = (TwoRegisterInstruction) body.get(2);
        int result = registerA(body.get(4));
        requireFeature(self.getRegisterB() == locals && self.getRegisterA() < locals
                && context.getRegisterB() == self.getRegisterA() && url.getRegisterB() == self.getRegisterA()
                && reference(body.get(1)).equals(contextField) && reference(body.get(2)).equals(linkField)
                && Arrays.equals(invokeRegisters(body.get(3)), new int[]{context.getRegisterA(), url.getRegisterA()})
                && context.getRegisterA() != url.getRegisterA() && context.getRegisterA() < locals && url.getRegisterA() < locals
                && result < locals && registerA(body.get(5)) == result,
                "browser launcher hook passes the wrong context or link");
        Layout layout = new Layout(actual.getImplementation());
        requireFeature(browserDestination(layout, 5) == 7, "a link that stays doesn't fall through to the launcher");
        featureBody(stock, actual, 7, Map.of(), OPEN_LINK);
        if (work != stock) featureBody(work, featureMethod(patched, featureSig(work)), 0, Map.of(), "");
        Map<String, Integer> expected = new HashMap<>(Map.of(featureSig(stock), 1));
        BrowserSites direct = featureBrowserSites(clean, work);
        for (BrowserSite site : direct.hooks()) {
            Method changed = featureMethod(patched, featureSig(site.stock()));
            int size = featureBrowserGuard(site, changed, instructions(changed));
            if (site.at() == 0) featureBody(site.stock(), changed, size, Map.of(), OPEN_LINK);
            else featureBody(site.stock(), changed, 0, Map.of(), OPEN_LINK, null, Map.of(site.at(), (b, n) -> size));
            expected.put(featureSig(site.stock()), 1);
        }
        for (Method kept : direct.kept()) featureBody(kept, featureMethod(patched, featureSig(kept)), 0, Map.of(), "");
        featureHostCalls(patched, OPEN_LINK, expected);
    }

    /** 458's launcher work: a static method that takes its own class first. */
    private static boolean browserTakesItself(Method m) {
        return AccessFlags.STATIC.isSet(m.getAccessFlags()) && !m.getParameterTypes().isEmpty()
                && m.getParameterTypes().get(0).toString().equals(m.getDefiningClass());
    }

    /** Where the launcher's callers go in: the launcher, or for 458's static work, the one instance method of its class that runs it. */
    private static Method browserEntry(Map<String, List<Method>> clean, Method work) {
        if (!browserTakesItself(work)) return work;
        String sig = featureSig(work);
        return featureOne(clean.values().stream().flatMap(List::stream).filter(m -> m.getDefiningClass().equals(work.getDefiningClass())
                && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("V")
                && !callSites(instructions(m), sig).isEmpty()).toList(), "browser launcher's own method that runs its work");
    }

    /**
     * A place that makes the browser's Intent without the launcher asking first. [field] names the
     * String field a site reads its link from, at the start of a method that answers true when the
     * link went out; such a site has no [url] or [done], -1 for both. Any other site has its link in
     * [url] and goes on to [done], its own ending for an opened browser.
     */
    private record BrowserSite(Method stock, int at, int done, int context, int url, String field) {}
    private record BrowserSites(List<BrowserSite> hooks, List<Method> kept) {}
    private static final String BROWSER_FACTORY_NOTE = "BrowserLiteIntent.OPEN_WITH_URL";
    private static final String BROWSER_AD_NOTE = "AdClickHandler.openWebLink missing webUri for AD_DESTINATION_WEB";
    private static final String BROWSER_IMMERSIVE_NOTE = "com.instagram.barcelona.inappbrowser.compose.ImmersiveBrowserScreen (";
    /** How the immersive browser screen names its browser's fragment, which 456 on finds it by. */
    private static final String BROWSER_IMMERSIVE_FRAGMENT = "immersive_browser_fragment_";
    /** The card view mode the browser an ad embeds in a card reads. A kept name. */
    private static final String BROWSER_CARD_MODE = "Lcom/facebook/browser/common/viewmode/IABViewModeLaunchConfig$Card;";
    private static final String BROWSER_STATE = "Landroidx/compose/runtime/MutableState;";

    /** Independently identify the current direct callers and their success exits from the clean APK. */
    private static BrowserSites featureBrowserSites(Map<String, List<Method>> clean, Method launcher) {
        Method factory = featureTarget(clean, m -> AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("Landroid/content/Intent;")
                && m.getParameterTypes().size() == 10 && holds(m, "TrackingInfo.ARG_MODULE_NAME", BROWSER_FACTORY_NOTE), "browser Intent factory");
        String target = featureSig(factory);
        FeatureFlow factoryFlow = new FeatureFlow(factory);
        List<Instruction> made = instructions(factory);
        int parser = featureOne(java.util.stream.IntStream.range(0, made.size()).boxed().filter(n -> {
            if (!isStaticInvoke(made.get(n).getOpcode()) || !(((ReferenceInstruction) made.get(n)).getReference() instanceof MethodReference p)) return false;
            return p.getReturnType().equals("Landroid/net/Uri;") && p.getParameterTypes().equals(List.of("Ljava/lang/String;"));
        }).toList(), "browser factory URI parser");
        requireFeature(factoryFlow.parameterOnEveryPath(parser, invokeRegisters(made.get(parser))[0], browserParameter(factory, 5)), "browser factory parses the wrong URL parameter");
        List<Method> everything = clean.values().stream().flatMap(List::stream).toList();
        List<Method> callers = everything.stream().filter(m -> !callSites(instructions(m), target).isEmpty()).toList();
        String launcherClass = launcher.getDefiningClass();
        Method helper = featureOne(callers.stream().filter(m -> m.getDefiningClass().equals(launcherClass)).toList(), "launcher's browser Intent helper");
        Method builder = featureOne(callers.stream().filter(m -> m != helper && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("Landroid/content/Intent;")).toList(), "ad browser Intent builder");
        Method media = featureOne(callers.stream().filter(m -> m.getName().equals("invokeSuspend") && m.getReturnType().equals("Ljava/lang/Object;")
                && holds(m, "AD_DESTINATION_WEB")).toList(), "media ad browser");
        // Up to 455 the immersive screen held its Compose note; from 456 it's the one naming its browser's fragment.
        Method immersive = featureOne(callers.stream().filter(m -> holdsNote(m, BROWSER_IMMERSIVE_NOTE)
                || holds(m, BROWSER_IMMERSIVE_FRAGMENT)).toList(), "immersive browser");
        // 456 adds a fifth: the browser an ad embeds in a card, which reads the card view mode and starts no Activity.
        List<Method> cards = callers.stream().filter(m -> m != helper && m != builder && m != media && m != immersive
                && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET_OBJECT
                        && ((ReferenceInstruction) i).getReference() instanceof FieldReference f && f.getDefiningClass().equals(BROWSER_CARD_MODE))).toList();
        requireFeature(cards.size() <= 1, "browser factory has " + cards.size() + " card browser callers");
        Set<Method> known = new HashSet<>(List.of(helper, builder, media, immersive));
        known.addAll(cards);
        // 454 sends the lead form's link helper through the launcher, so four places call the factory, five from 456.
        requireFeature(new HashSet<>(callers).equals(known), "unexpected direct browser caller");
        requireFeature(callers.size() == known.size() && callers.stream().mapToInt(m -> callSites(instructions(m), target).size()).sum() == known.size(),
                "browser factory caller census changed");

        // The web link an ad request gives the launcher, by the constructor argument the link field gets.
        Method request = featureTarget(clean, m -> holds(m, BROWSER_AD_NOTE), "ad web request");
        List<Instruction> requested = instructions(request);
        Method constructor = featureOne(everything.stream().filter(m -> m.getDefiningClass().equals(launcherClass) && m.getName().equals("<init>")).toList(),
                "browser launcher's constructor");
        featureOne(callSites(requested, featureSig(browserEntry(clean, launcher))), "ad web launcher request");
        int requestAt = featureOne(callSites(requested, featureSig(constructor)), "ad web launcher construction");
        List<Instruction> building = instructions(constructor);
        String linkField = featureLauncherLink(launcher);
        int stored = featureOne(java.util.stream.IntStream.range(0, building.size()).boxed().filter(n -> building.get(n).getOpcode() == Opcode.IPUT_OBJECT
                && reference(building.get(n)).equals(linkField)).toList(), "browser launcher's link store");
        int requestUrl = invokeRegisters(requested.get(requestAt))[registerA(building.get(stored)) - browserParameter(constructor, 0) + 1];
        int webRead = browserOrigin(new FeatureFlow(request), requestAt, requestUrl);
        requireFeature(webRead >= 0 && requested.get(webRead).getOpcode() == Opcode.IGET_OBJECT, "ad web request no longer reads a CTA field");
        String webField = reference(requested.get(webRead));

        List<BrowserSite> hooks = new ArrayList<>();
        hooks.add(featureBrowserAd(everything, builder, target));
        hooks.add(featureBrowserMedia(media, target, webField));
        List<Method> kept = new ArrayList<>(List.of(factory, immersive, request, helper, builder));
        kept.addAll(cards);
        return new BrowserSites(hooks, kept);
    }

    /**
     * The ad browser: [builder] makes the Intent from its class's own String field, and the method
     * of that class taking the Activity and calling the builder opens it, so the hook goes first
     * thing in there.
     */
    private static BrowserSite featureBrowserAd(List<Method> everything, Method builder, String target) {
        List<Instruction> body = instructions(builder);
        int at = featureOne(callSites(body, target), "ad browser factory call");
        int url = browserOrigin(new FeatureFlow(builder), at, invokeRegisters(body.get(at))[5]);
        requireFeature(url >= 0 && body.get(url).getOpcode() == Opcode.IGET_OBJECT, "ad browser gets a link other than a field");
        FieldReference field = (FieldReference) ((ReferenceInstruction) body.get(url)).getReference();
        requireFeature(field.getType().equals("Ljava/lang/String;") && field.getDefiningClass().equals(builder.getDefiningClass()), "ad browser gets a link other than its own String field");
        Method opener = featureOne(everything.stream().filter(m -> m != builder && m.getDefiningClass().equals(builder.getDefiningClass()) && m.getReturnType().equals("Z")
                && !m.getParameterTypes().isEmpty() && m.getParameterTypes().get(0).equals(ANDROID_ACTIVITY)
                && !callSites(instructions(m), featureSig(builder)).isEmpty()).toList(), "ad browser's opener");
        requireFeature(opener.getImplementation().getTryBlocks().stream().noneMatch(t -> t.getStartCodeAddress() == 0), "ad browser's opener starts inside a try block");
        return new BrowserSite(opener, 0, -1, browserParameter(opener, 0), -1, reference(body.get(url)));
    }

    /**
     * The media viewer's swipe up on an ad, a coroutine reading its context and state from its own
     * fields. It opens the web link of a call to action past the check that its destination is the
     * web, then loads true with a const/4 right before its state setter (458 loads the state between
     * the two). An ad with no web link jumps past the const, so the setter runs with the flag the
     * viewer computed earlier.
     */
    private static BrowserSite featureBrowserMedia(Method media, String target, String webField) {
        List<Instruction> body = instructions(media);
        FeatureFlow flow = new FeatureFlow(media);
        int at = featureOne(callSites(body, target), "CTA factory call");
        int[] args = invokeRegisters(body.get(at));
        int url = browserOrigin(flow, at, args[5]);
        requireFeature(url >= 0 && body.get(url).getOpcode() == Opcode.IGET_OBJECT && reference(body.get(url)).equals(webField), "browser CTA uses the wrong web field");
        FieldReference field = (FieldReference) ((ReferenceInstruction) body.get(url)).getReference();
        requireFeature(field.getType().equals("Ljava/lang/String;"), "browser CTA URL is not a string");
        // The destination check reads the same call to action the link comes from.
        int cta = browserOrigin(flow, url, ((TwoRegisterInstruction) body.get(url)).getRegisterB());
        int guard = featureOne(java.util.stream.IntStream.range(3, at).boxed().filter(n -> body.get(n).getOpcode() == Opcode.IF_NE
                && body.get(n - 1).getOpcode() == Opcode.SGET_OBJECT && body.get(n - 2).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                && body.get(n - 3) instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference getter
                && getter.getDefiningClass().equals(field.getDefiningClass()) && getter.getParameterTypes().isEmpty()
                && ((FieldReference) ((ReferenceInstruction) body.get(n - 1)).getReference()).getType().equals(getter.getReturnType())
                && browserOrigin(flow, n - 3, invokeRegisters(body.get(n - 3))[0]) == cta).toList(), "browser web CTA guard");
        requireFeature(browserDominates(flow, guard, at), "browser skips the web CTA guard");
        int failed = browserDestination(flow.layout, guard);
        int self = browserParameter(media, 0) - 1;
        int context = browserOrigin(flow, at, args[0]);
        requireFeature(context >= 0 && body.get(context).getOpcode() == Opcode.IGET_OBJECT
                && ((FieldReference) ((ReferenceInstruction) body.get(context)).getReference()).getType().equals("Landroid/content/Context;")
                && flow.parameterOnEveryPath(context, ((TwoRegisterInstruction) body.get(context)).getRegisterB(), self), "media browser uses the wrong Context");
        // 458 loads the state into the setter's register between the const and the setter.
        int setter = featureOne(java.util.stream.IntStream.range(2, body.size() - 2).boxed().filter(n -> body.get(n) instanceof ReferenceInstruction r
                && r.getReference() instanceof MethodReference set
                && set.getParameterTypes().equals(List.of(BROWSER_STATE, "Z"))
                && body.get(n + 1).getOpcode() == Opcode.SGET_OBJECT && body.get(n + 2).getOpcode() == Opcode.RETURN_OBJECT
                && (body.get(n - 1).getOpcode() == Opcode.CONST_4 || browserStateLoad(body, n) && body.get(n - 2).getOpcode() == Opcode.CONST_4)).toList(),
                "media opened state completion");
        int done = body.get(setter - 1).getOpcode() == Opcode.CONST_4 ? setter - 1 : setter - 2;
        int[] set = invokeRegisters(body.get(setter));
        int held = done == setter - 1 ? set[0] : ((TwoRegisterInstruction) body.get(setter - 1)).getRegisterB();
        requireFeature(((WideLiteralInstruction) body.get(done)).getWideLiteral() == 1 && registerA(body.get(done)) == set[1] && held != set[1],
                "media opened state completion doesn't set true");
        int state = browserOrigin(flow, at, held);
        requireFeature(state >= 0 && state == browserOrigin(flow, done, held)
                && body.get(state).getOpcode() == Opcode.IGET_OBJECT
                && ((FieldReference) ((ReferenceInstruction) body.get(state)).getReference()).getType().equals(BROWSER_STATE)
                && flow.parameterOnEveryPath(state, ((TwoRegisterInstruction) body.get(state)).getRegisterB(), self), "media completion state is not initialized before the handoff");
        requireFeature(failed == done + 1, "media no-open tail changed");
        return new BrowserSite(media, at, done, args[0], args[5], null);
    }

    /** Whether the instruction before the setter at [setter] moves an object into the setter's state register. */
    private static boolean browserStateLoad(List<Instruction> body, int setter) {
        Opcode opcode = body.get(setter - 1).getOpcode();
        return (opcode == Opcode.MOVE_OBJECT || opcode == Opcode.MOVE_OBJECT_FROM16 || opcode == Opcode.MOVE_OBJECT_16)
                && registerA(body.get(setter - 1)) == invokeRegisters(body.get(setter))[0];
    }

    /** Checks the hook in front of [site]'s stock instruction and answers how many instructions it takes. */
    private static int featureBrowserGuard(BrowserSite site, Method changed, List<Instruction> body) {
        int at = site.at();
        boolean reads = site.field() != null;
        List<Opcode> shape = reads
                ? List.of(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN)
                : List.of(Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.GOTO_16);
        int size = shape.size(), load = reads ? 2 : 1;
        requireFeature(body.size() > at + size && body.subList(at, at + size).stream().map(Instruction::getOpcode).toList().equals(shape), "direct browser hook is missing");
        TwoRegisterInstruction link = (TwoRegisterInstruction) body.get(at), context = (TwoRegisterInstruction) body.get(at + load);
        Instruction call = body.get(at + load + 1);
        int result = registerA(body.get(at + load + 2));
        requireFeature(context.getRegisterB() == site.context() && context.getRegisterA() != link.getRegisterA() && result == context.getRegisterA()
                && registerA(body.get(at + load + 3)) == result && reference(call).equals(OPEN_LINK)
                && Arrays.equals(invokeRegisters(call), new int[]{context.getRegisterA(), link.getRegisterA()}), "direct browser arguments or answer are wrong");
        if (reads) {
            TwoRegisterInstruction read = (TwoRegisterInstruction) body.get(at + 1);
            requireFeature(link.getRegisterB() == browserParameter(site.stock(), 0) - 1 && read.getRegisterA() == link.getRegisterA()
                    && read.getRegisterB() == link.getRegisterA() && reference(body.get(at + 1)).equals(site.field()), "direct browser arguments or answer are wrong");
            requireFeature(((WideLiteralInstruction) body.get(at + 6)).getWideLiteral() == 1 && registerA(body.get(at + 6)) == result
                    && registerA(body.get(at + 7)) == result, "direct browser hook doesn't answer true for a link that went out");
        } else {
            requireFeature(link.getRegisterB() == site.url(), "direct browser arguments or answer are wrong");
        }
        FeatureFlow old = new FeatureFlow(site.stock());
        int locals = browserParameter(site.stock(), 0) - (AccessFlags.STATIC.isSet(site.stock().getAccessFlags()) ? 0 : 1);
        String clobbers = "direct browser hook clobbers a live local";
        for (int scratch : new int[]{context.getRegisterA(), link.getRegisterA()}) {
            requireFeature(scratch < locals, clobbers + ": past the method's locals");
            requireFeature(old.readsFrom(at, scratch).isEmpty(), clobbers + ": read at the hook site");
            if (site.done() >= 0) requireFeature(old.readsFrom(site.done(), scratch).isEmpty(), clobbers + ": read where it succeeds");
        }
        Layout layout = new Layout(changed.getImplementation());
        requireFeature(browserDestination(layout, at + load + 3) == at + size, "declined browser handoff bypasses stock code");
        if (site.done() >= 0) requireFeature(browserDestination(layout, at + load + 4) == (site.done() < at ? site.done() : site.done() + size),
                "successful browser handoff opens twice or uses the wrong completion");
        return size;
    }

    private static int browserParameter(Method method, int parameter) {
        int first = method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        return first + method.getParameterTypes().subList(0, parameter).stream().mapToInt(DexDiff::slots).sum();
    }

    private static int browserDestination(Layout layout, int at) {
        Instruction instruction = layout.instructions.get(at);
        requireFeature(instruction instanceof OffsetInstruction, "browser completion is not a branch");
        int target = layout.addresses.indexOf(layout.addresses.get(at) + ((OffsetInstruction) instruction).getCodeOffset());
        requireFeature(target >= 0, "browser branch misses an instruction");
        return target;
    }

    private static int browserOrigin(FeatureFlow flow, int at, int register) {
        Set<Integer> sources = browserOrigins(flow, at, register, new HashSet<>());
        requireFeature(sources.size() == 1, "browser value has disagreeing origins");
        return sources.iterator().next();
    }

    private static Set<Integer> browserOrigins(FeatureFlow flow, int at, int register, Set<List<Integer>> seen) {
        requireFeature(seen.add(List.of(at, register)), "cyclic browser value");
        Set<Integer> result = new HashSet<>();
        for (int n : flow.reaching(at, register)) {
            if (n < 0) { result.add(-1); continue; }
            Instruction i = flow.layout.instructions.get(n);
            requireFeature(registerA(i) == register, "browser value has a wide-half clobber");
            if (i.getOpcode() == Opcode.CHECK_CAST || i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16 || i.getOpcode() == Opcode.MOVE_OBJECT_16)
                result.addAll(browserOrigins(flow, n, i instanceof TwoRegisterInstruction move ? move.getRegisterB() : register, new HashSet<>(seen)));
            else result.add(n);
        }
        return result;
    }

    private static boolean browserDominates(FeatureFlow flow, int guard, int target) {
        Set<Integer> seen = new HashSet<>();
        Deque<Integer> work = new ArrayDeque<>(List.of(0));
        while (!work.isEmpty()) {
            int at = work.removeFirst();
            if (at == guard || !seen.add(at)) continue;
            if (at == target) return false;
            work.addAll(flow.normal.get(at)); work.addAll(flow.exceptional.get(at));
        }
        return true;
    }

    /**
     * The String field of its own class the launcher parses with java.net.URI, followed back along
     * every path to the parse through the moves on it. 456 runs an offer of Meta's browser between
     * the entry and the parse and jumps over it, so the instructions right in front of the parse
     * aren't the ones that ran before it.
     */
    private static String featureLauncherLink(Method stock) {
        List<Instruction> body = instructions(stock);
        int parse = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.INVOKE_DIRECT
                        && reference(body.get(k)).equals("Ljava/net/URI;-><init>(Ljava/lang/String;)V")).toList(), "launcher URI parse");
        FeatureFlow flow = new FeatureFlow(stock);
        Set<String> fields = new TreeSet<>();
        Set<Integer> seen = new HashSet<>();
        Deque<int[]> work = new ArrayDeque<>(List.<int[]>of(new int[]{parse, invokeRegisters(body.get(parse))[1]}));
        while (!work.isEmpty()) {
            int[] read = work.removeFirst();
            for (int write : flow.reaching(read[0], read[1])) {
                requireFeature(write >= 0, "browser launcher parses a String that isn't one of its fields");
                if (!seen.add(write)) continue;
                Instruction i = body.get(write);
                if (i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16 || i.getOpcode() == Opcode.MOVE_OBJECT_16) {
                    work.add(new int[]{write, ((TwoRegisterInstruction) i).getRegisterB()});
                } else {
                    requireFeature(i.getOpcode() == Opcode.IGET_OBJECT, "browser launcher runs " + i.getOpcode().name + " at " + write + " before it parses the link");
                    FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
                    requireFeature(field.getType().equals("Ljava/lang/String;") && field.getDefiningClass().equals(stock.getDefiningClass()),
                            "browser launcher parses a field other than its own String");
                    fields.add(reference(i));
                }
            }
        }
        return featureOne(new ArrayList<>(fields), "field the browser launcher parses as its link");
    }

    /** Where one of Threads' return checks makes its boolean answer: the stock method, the instruction the hook goes in front of, and the answer's register. */
    private static final class ReturnSite {
        final Method stock;
        final int at;
        final int register;

        ReturnSite(Method stock, int at, int register) {
            this.stock = stock;
            this.at = at;
            this.register = register;
        }
    }

    /**
     * Block background-return feed refresh: each of Threads' four return checks asks the extension
     * once, where its answer is made. The hot-start helper asks right before it stores its decision
     * and stores null instead when the feed is held. The reset to main feed, the warm-start check and
     * For you's swap hand their own answer to the extension right before it's returned, stored or
     * joined, so every path to that answer goes through the hook.
     */
    private static void featureReturnRefresh(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        for (Map.Entry<String, ReturnSite> e : featureReturnSites(clean).entrySet()) {
            ReturnSite site = e.getValue();
            featureBody(site.stock, featureMethod(patched, featureSig(site.stock)), 0, Map.of(site.at, site.register), e.getKey());
            featureHostCalls(patched, e.getKey(), Map.of(featureSig(site.stock), 1));
        }
        HotStartStore site = featureHotStartStore(clean);
        Method actual = featureMethod(patched, featureSig(site.method()));
        FeatureInsert hook = (body, at) -> {
            requireFeature(at + 4 < body.size() && isStaticInvoke(body.get(at).getOpcode())
                    && reference(body.get(at)).equals(HOLD_HOT_START) && invokeRegisters(body.get(at)).length == 0
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 2).getOpcode() == Opcode.IF_EQZ
                    && (featureLiteral(body.get(at + 3), 0) || body.get(at + 3).getOpcode() == Opcode.CONST_16
                            && ((WideLiteralInstruction) body.get(at + 3)).getWideLiteral() == 0),
                    "hot-start decision hook is missing at instruction " + at);
            int held = ((OneRegisterInstruction) body.get(at + 1)).getRegisterA();
            requireFeature(held != site.register() && held != site.holder()
                    && ((OneRegisterInstruction) body.get(at + 2)).getRegisterA() == held
                    && ((OneRegisterInstruction) body.get(at + 3)).getRegisterA() == site.register(),
                    "hot-start decision hook uses the wrong register");
            requireFeature(((OffsetInstruction) body.get(at + 2)).getCodeOffset() == body.get(at + 2).getCodeUnits() + body.get(at + 3).getCodeUnits(),
                    "a return the extension doesn't hold doesn't go on to the hot-start decision's store");
            return 4;
        };
        featureBody(site.method(), actual, 0, Map.of(), HOLD_HOT_START, null, Map.of(site.store(), hook));
        featureHostCalls(patched, HOLD_HOT_START, Map.of(featureSig(site.method()), 1));
    }

    /** The hot-start helper's store of its decision: the [store] in [method] writing [register] into the wrapper part in [holder]. */
    private record HotStartStore(Method method, int store, int register, int holder) {}

    /** The three return checks that hand the extension their own answer, by the call each one makes. */
    private static Map<String, ReturnSite> featureReturnSites(Map<String, List<Method>> clean) {
        Map<String, ReturnSite> sites = new LinkedHashMap<>();
        Method warm = featureTarget(clean, m -> !m.getParameterTypes().isEmpty()
                && m.getParameterTypes().get(m.getParameterTypes().size() - 1).toString().equals("Z")
                && holds(m, TOO_SHORT, WALL_CLOCK), "warm-start check");
        sites.put(WARM_START, featureWarmStore(warm));
        Method reset = featureTarget(clean, m -> m.getDefiningClass().equals(BARCELONA_ACTIVITY) && m.getReturnType().equals("Z")
                && holds(m, RESET_TO_MAIN_FEED, RESET_TO_HOME_FEED), "reset to main feed");
        List<Instruction> body = instructions(reset);
        int answer = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.RETURN).toList(), "reset to main feed's return");
        sites.put(RESET_TO_FEED, new ReturnSite(reset, answer, ((OneRegisterInstruction) body.get(answer)).getRegisterA()));
        // For you's swap compares the time away once more, in the warm-start check's class.
        List<ReturnSite> swaps = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getDefiningClass().equals(warm.getDefiningClass())) swaps.addAll(featureSwaps(m));
        }
        sites.put(CACHED_POSTS, featureOne(swaps, "For you's swap to posts fetched in the background"));
        return sites;
    }

    /**
     * The warm-start check's store of its refresh answer. A cmp-long of the time away with the
     * threshold, then an if-ltz that sends a short time to the TOO_SHORT log, which runs straight
     * from the branch's target. The const/4 1 right after the if-ltz is the answer, and the first
     * store of its register after that puts it in the decision Threads hands back: an iput-boolean up
     * to 454, and from 455 the decision's constructor, which takes it as a boolean argument.
     */
    private static ReturnSite featureWarmStore(Method warm) {
        Layout layout = new Layout(warm.getImplementation());
        List<Instruction> body = layout.instructions;
        int logged = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> reference(body.get(k)).equals(TOO_SHORT)).toList(), "warm-start check's short log");
        int branch = featureOne(java.util.stream.IntStream.range(1, body.size()).boxed().filter(k -> {
            if (body.get(k).getOpcode() != Opcode.IF_LTZ || body.get(k - 1).getOpcode() != Opcode.CMP_LONG
                    || ((OneRegisterInstruction) body.get(k)).getRegisterA() != ((OneRegisterInstruction) body.get(k - 1)).getRegisterA()) return false;
            int target = layout.addresses.indexOf(layout.addresses.get(k) + ((OffsetInstruction) body.get(k)).getCodeOffset());
            if (target < 0 || target > logged) return false;
            for (int n = target; n < logged; n++) if (body.get(n) instanceof OffsetInstruction || !body.get(n).getOpcode().canContinue()) return false;
            return true;
        }).toList(), "warm-start threshold comparison");
        requireFeature(featureLiteral(body.get(branch + 1), 1), "warm-start check sets no true answer past its threshold");
        int register = ((OneRegisterInstruction) body.get(branch + 1)).getRegisterA();
        for (int k = branch + 2; k < body.size(); k++) {
            if (featureStoresWarmStart(body.get(k), register)) return new ReturnSite(warm, k, register);
        }
        throw new IllegalArgumentException("warm-start answer v" + register + " is never stored");
    }

    /** Whether [i] stores the warm-start answer in [register]: an iput-boolean of it, or a narrow constructor taking it as a boolean. */
    private static boolean featureStoresWarmStart(Instruction i, int register) {
        if (i.getOpcode() == Opcode.IPUT_BOOLEAN) return ((TwoRegisterInstruction) i).getRegisterA() == register;
        if (i.getOpcode() != Opcode.INVOKE_DIRECT || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) return false;
        MethodReference constructor = (MethodReference) ((ReferenceInstruction) i).getReference();
        List<String> types = constructor.getParameterTypes().stream().map(CharSequence::toString).toList();
        int[] arguments = invokeRegisters(i);
        if (!constructor.getName().equals("<init>") || types.contains("J") || types.contains("D") || types.size() != arguments.length - 1) return false;
        for (int n = 0; n < types.size(); n++) if (arguments[n + 1] == register && types.get(n).equals("Z")) return true;
        return false;
    }

    /**
     * For you's swaps to the posts it fetched in the background in [m]: a cmp-long, a const/4 true,
     * an if-gez on the comparison over a const/4 false into the join, and an if-eqz on that answer
     * within six instructions of the join, which guards the swap. The hook goes in at the join.
     */
    private static List<ReturnSite> featureSwaps(Method m) {
        List<ReturnSite> sites = new ArrayList<>();
        if (m.getImplementation() == null) return sites;
        Layout layout = new Layout(m.getImplementation());
        List<Instruction> body = layout.instructions;
        for (int zero = 3; zero + 1 < body.size(); zero++) {
            int branch = zero - 1, compare = zero - 3, join = zero + 1;
            if (!featureLiteral(body.get(zero), 0) || !featureLiteral(body.get(zero - 2), 1)
                    || body.get(branch).getOpcode() != Opcode.IF_GEZ || body.get(compare).getOpcode() != Opcode.CMP_LONG) continue;
            int answer = ((OneRegisterInstruction) body.get(zero)).getRegisterA();
            if (((OneRegisterInstruction) body.get(zero - 2)).getRegisterA() != answer
                    || ((OneRegisterInstruction) body.get(branch)).getRegisterA() != ((OneRegisterInstruction) body.get(compare)).getRegisterA()
                    || layout.addresses.get(branch) + ((OffsetInstruction) body.get(branch)).getCodeOffset() != layout.addresses.get(join)) continue;
            for (int k = join; k < Math.min(body.size(), join + 6); k++) {
                if (body.get(k).getOpcode() == Opcode.IF_EQZ && ((OneRegisterInstruction) body.get(k)).getRegisterA() == answer) {
                    sites.add(new ReturnSite(m, join, answer));
                    break;
                }
            }
        }
        return sites;
    }

    /**
     * The hot-start decision's store. The decision has no string of its own: BarcelonaActivity's
     * handler of it is the one method there holding badge_decision, and its one parameter is the
     * decision. Since 458 onStart reads it back from a wrapper one call answers; that call's method
     * makes the decision and stores it into the wrapper with its one write of the decision's type.
     */
    private static HotStartStore featureHotStartStore(Map<String, List<Method>> clean) {
        Method handler = featureTarget(clean, m -> m.getDefiningClass().equals(BARCELONA_ACTIVITY) && m.getReturnType().equals("V")
                && m.getParameterTypes().size() == 1 && holds(m, BADGE_DECISION), "hot-start handler");
        String decision = handler.getParameterTypes().get(0).toString();
        Method onStart = featureTarget(clean, m -> m.getDefiningClass().equals(BARCELONA_ACTIVITY) && m.getName().equals("onStart")
                && m.getParameterTypes().isEmpty(), "BarcelonaActivity.onStart");
        List<String> calls = instructions(onStart).stream()
                .filter(i -> i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof MethodReference)
                .map(i -> featureSig((MethodReference) ((ReferenceInstruction) i).getReference())).distinct().toList();
        List<HotStartStore> stores = new ArrayList<>();
        for (String call : calls) for (Method m : clean.getOrDefault(call, List.of())) {
            List<Instruction> body = instructions(m);
            for (int k = 0; k < body.size(); k++) {
                if (body.get(k).getOpcode() != Opcode.IPUT_OBJECT
                        || !((FieldReference) ((ReferenceInstruction) body.get(k)).getReference()).getType().equals(decision)) continue;
                TwoRegisterInstruction store = (TwoRegisterInstruction) body.get(k);
                stores.add(new HotStartStore(m, k, store.getRegisterA(), store.getRegisterB()));
            }
        }
        return featureOne(stores, "hot-start helper's store of its decision");
    }

    private static boolean featureLiteral(Instruction i, long value) {
        return i.getOpcode() == Opcode.CONST_4 && ((WideLiteralInstruction) i).getWideLiteral() == value;
    }

    /**
     * Where Disable video autoplay hooks: PostVideo, its playback effect, its play flag, each feed
     * post, Instagram post, trend preview and ad card method's calls to PostVideo with their play
     * flag's register, and the viewer's methods that call PostVideo.
     */
    private record VideoSites(Method postVideo, Method effect, PlayFlag flag, List<Method> forwarders, Map<Method, Map<Integer, VideoCall>> calls, List<Method> viewers) {}

    /** A direct or forwarded call's actual play and mask registers, with PostVideo's default; play is -1 behind a pinned flag. */
    private record VideoCall(int play, int mask, PlayDefault fallback) {}

    /**
     * PostVideo or a checked shortened overload and the parameters it passes through; play is -1
     * where it pins the flag to false. One that pins the mask too is hooked [inside], on its own
     * call at [insideCall], and its callers stay as they were.
     */
    private record VideoTarget(Method method, int play, PlayDefault fallback, int insideCall, VideoCall inside) {
        VideoTarget(Method method, int play, PlayDefault fallback) { this(method, play, fallback, -1, null); }
    }

    /**
     * PostVideo's play flag: the [parameter] it plays by, which PostVideo reads from [register] at
     * [read]. Since 455 the flag is tested in a [lambda] PostVideo builds, before its call to the
     * video [player]; both are null before that.
     */
    private record PlayFlag(int parameter, int read, int register, Method lambda, Method player) {}

    /** PostVideo's default for its play flag: a caller that sets [bit] of its [mask] parameter gets [value] instead of the flag it hands over. */
    private record PlayDefault(int mask, long bit, long value) {}

    /**
     * Disable video autoplay: every call a feed post, an Instagram post shown in a thread, a trend
     * preview or an ad card makes to PostVideo asks the extension first about the flag it hands
     * PostVideo as whether to play, on that flag's own register, with every branch to the call
     * landing on the hook. A call whose default mask, one constant, leaves the flag to PostVideo's
     * default, as the trend preview and the ad card do on 450, would have PostVideo ignore that
     * register, so it first gets the mask without the flag's bit and the default's value in the
     * flag's register, and nothing may read either after the call. Behind 454's forwarder, which
     * pins the flag to false, a mask with the default's bit asks about the default's 1 and hands
     * PostVideo the mask with or without that bit by the answer, and a mask without it stays as it
     * is. A forwarder that pins the mask too gets that hook in front of its own call, and its callers
     * keep their stock bodies. PostVideo, its playback effect and the full-screen viewer keep theirs,
     * so the viewer plays as it always has.
     */
    private static void featureVideoAutoplay(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        VideoSites sites = featureVideoSites(clean);
        List<Method> stock = new ArrayList<>(List.of(sites.postVideo(), sites.effect()));
        if (sites.flag().lambda() != null) stock.addAll(List.of(sites.flag().lambda(), sites.flag().player()));
        stock.addAll(sites.forwarders());
        stock.addAll(sites.viewers());
        for (Method m : stock) featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), HOLD_VIDEO);
        Map<String, Integer> calls = new TreeMap<>();
        for (Map.Entry<Method, Map<Integer, VideoCall>> e : sites.calls().entrySet()) {
            Method caller = e.getKey();
            List<Instruction> body = instructions(caller);
            FeatureFlow flow = new FeatureFlow(caller);
            Map<Integer, Integer> asked = new TreeMap<>();
            Map<Integer, FeatureBlock> defaulted = new HashMap<>();
            for (Map.Entry<Integer, VideoCall> call : e.getValue().entrySet()) {
                int k = call.getKey(), play = call.getValue().play();
                PlayDefault fallback = call.getValue().fallback();
                if (fallback == null) { asked.put(k, play); continue; }
                int mask = call.getValue().mask();
                int[] origin = flow.origin(k, mask);
                requireFeature(origin != null && origin[0] >= 0 && featureConstant(body.get(origin[0])),
                        featureSig(caller) + " hands PostVideo a default mask in v" + mask + " at instruction " + k + " that isn't one constant");
                long value = ((WideLiteralInstruction) body.get(origin[0])).getWideLiteral();
                if (play < 0) {
                    // Behind the pinned false, a mask without the default's bit already keeps the video still.
                    if ((value & fallback.bit()) == 0) continue;
                    List<Integer> reads = flow.readsAfter(k, mask);
                    requireFeature(reads.isEmpty(), "the chosen mask's hook at instruction " + k + " writes v" + mask + ", which "
                            + featureSig(caller) + " reads after PostVideo, at " + reads);
                    defaulted.put(k, featureChosenMask(mask, value, value & ~fallback.bit()));
                    continue;
                }
                if ((value & fallback.bit()) == 0) { asked.put(k, play); continue; }
                for (int written : new int[]{mask, play}) {
                    List<Integer> reads = flow.readsAfter(k, written);
                    requireFeature(reads.isEmpty(), "the default flag's hook at instruction " + k + " writes v" + written + ", which "
                            + featureSig(caller) + " reads after PostVideo, at " + reads);
                }
                defaulted.put(k, featureDefaultedFlag(mask, value & ~fallback.bit(), play, fallback.value()));
            }
            featureBody(caller, featureMethod(patched, featureSig(caller)), 0, asked, HOLD_VIDEO, null, defaulted);
            if (asked.size() + defaulted.size() > 0) calls.put(featureSig(caller), asked.size() + defaulted.size());
        }
        featureHostCalls(patched, HOLD_VIDEO, calls);
        featureVideoPrefetch(clean, patched);
    }

    /**
     * Where the video prefetcher asks whether to skip: the [dispatcher] holding
     * "VideoPrefetchDispatcher.queue", the static boolean [skip] test it calls that asks a [savers]
     * data saver check (a boolean method holding "data_saver_mode_on"), the dispatcher's call at
     * [call] followed by its move-result and an if-nez reading it, the skip test's [returns] with the
     * register each answers in, and the skip test's [others] callers. Up to 458 the skip test also
     * asked Instagram's autoplay-off check, which 459 took out.
     */
    private record PrefetchSites(List<Method> savers, Method dispatcher, Method skip, int call,
            Map<Integer, Integer> returns, List<Method> others) {}

    private static PrefetchSites featurePrefetchSites(Map<String, List<Method>> clean) {
        List<Method> savers = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getReturnType().equals("Z") && holds(m, DATA_SAVER)) savers.add(m);
        }
        requireFeature(!savers.isEmpty(), "no data saver check, a boolean method holding " + DATA_SAVER);
        Set<String> saverSigs = new TreeSet<>();
        for (Method m : savers) saverSigs.add(featureSig(m));
        Method dispatcher = featureTarget(clean, m -> holds(m, PREFETCH_DISPATCHER), "video prefetch dispatcher");
        List<Instruction> dispatched = instructions(dispatcher);
        List<Integer> calls = new ArrayList<>();
        Set<String> callees = new TreeSet<>();
        for (int at = 0; at < dispatched.size(); at++) {
            Instruction i = dispatched.get(at);
            if (!isStaticInvoke(i.getOpcode()) || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
            MethodReference callee = (MethodReference) ((ReferenceInstruction) i).getReference();
            List<Method> found = clean.get(featureSig(callee));
            if (!callee.getReturnType().equals("Z") || found == null || found.size() != 1) continue;
            boolean asksSaver = false;
            for (String saver : saverSigs) asksSaver |= !callSites(instructions(found.get(0)), saver).isEmpty();
            if (asksSaver) {
                calls.add(at);
                callees.add(featureSig(callee));
            }
        }
        int call = featureOne(calls, "the dispatcher's call to the prefetch skip test");
        Method skip = featureMethod(clean, featureOne(new ArrayList<>(callees), "the prefetch skip test"));
        requireFeature(call + 2 < dispatched.size() && dispatched.get(call + 1).getOpcode() == Opcode.MOVE_RESULT
                && dispatched.get(call + 2).getOpcode() == Opcode.IF_NEZ && registerA(dispatched.get(call + 2)) == registerA(dispatched.get(call + 1)),
                featureSig(dispatcher) + " doesn't test the prefetch skip test's answer straight away");
        List<Instruction> body = instructions(skip);
        Map<Integer, Integer> returns = new TreeMap<>();
        for (int at = 0; at < body.size(); at++) {
            if (body.get(at).getOpcode() == Opcode.RETURN) returns.put(at, registerA(body.get(at)));
        }
        requireFeature(!returns.isEmpty(), "the prefetch skip test " + featureSig(skip) + " never returns its answer");
        String skipSig = featureSig(skip);
        List<Method> others = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m != dispatcher && !callSites(instructions(m), skipSig).isEmpty()) others.add(m);
        }
        return new PrefetchSites(savers, dispatcher, skip, call, returns, others);
    }

    /**
     * Disable video autoplay also holds the video prefetcher: the skip test hands its answer to the
     * extension right before each return, in the register that return reads and the answer comes
     * back in, with every branch to the return landing on the call. The data saver checks, the
     * dispatcher and the skip test's other callers stay as Threads wrote them, and nothing but the
     * skip test calls skipPrefetch, once per return.
     */
    private static void featureVideoPrefetch(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PrefetchSites sites = featurePrefetchSites(clean);
        String skipSig = featureSig(sites.skip());
        Map<String, Integer> found = new TreeMap<>();
        for (List<Method> definitions : patched.values()) for (Method m : definitions) {
            if (m.getDefiningClass().startsWith(OWN)) continue;
            int count = callSites(instructions(m), SKIP_PREFETCH).size();
            if (count > 0) found.merge(featureSig(m), count, Integer::sum);
        }
        for (String caller : found.keySet()) requireFeature(caller.equals(skipSig), "skipPrefetch is called from " + caller + ", not only from the prefetch skip test " + skipSig);
        int calls = found.getOrDefault(skipSig, 0);
        requireFeature(calls == sites.returns().size(), "the prefetch skip test " + skipSig + " calls skipPrefetch " + calls
                + " times, not once before each of its " + sites.returns().size() + " returns");
        Method actual = featureMethod(patched, skipSig);
        List<Instruction> now = instructions(actual);
        for (int at : callSites(now, SKIP_PREFETCH)) {
            requireFeature(at + 2 < now.size() && now.get(at + 2).getOpcode() == Opcode.RETURN,
                    "skipPrefetch isn't right before a return in " + skipSig);
            int register = registerA(now.get(at + 2));
            requireFeature(isStaticInvoke(now.get(at).getOpcode()) && Arrays.equals(invokeRegisters(now.get(at)), new int[]{register}),
                    "skipPrefetch is passed " + Arrays.toString(invokeRegisters(now.get(at))) + ", not the answer in v" + register);
            requireFeature(now.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && registerA(now.get(at + 1)) == register,
                    "skipPrefetch's answer doesn't go back into v" + register);
        }
        featureBody(sites.skip(), actual, 0, sites.returns(), SKIP_PREFETCH);
        featurePrefetchKept(clean, patched, sites);
    }

    /** The data saver checks, the dispatcher and the skip test's other callers, as Threads wrote them. */
    private static void featurePrefetchKept(Map<String, List<Method>> clean, Map<String, List<Method>> patched, PrefetchSites sites) {
        List<Method> kept = new ArrayList<>(sites.savers());
        kept.add(sites.dispatcher());
        kept.addAll(sites.others());
        for (Method m : kept) featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), SKIP_PREFETCH);
    }

    /** A defaulted call's hook: [mask] in its mask's register, [value] in the flag's, then the question on the flag. */
    private static FeatureBlock featureDefaultedFlag(int maskRegister, long mask, int play, long value) {
        return (body, at) -> {
            requireFeature(at + 1 < body.size() && featureConstant(body.get(at)) && registerA(body.get(at)) == maskRegister
                    && ((WideLiteralInstruction) body.get(at)).getWideLiteral() == mask,
                    "missing or miswired default mask " + mask + " in v" + maskRegister + " at instruction " + at);
            requireFeature(featureConstant(body.get(at + 1)) && registerA(body.get(at + 1)) == play
                    && ((WideLiteralInstruction) body.get(at + 1)).getWideLiteral() == value,
                    "missing or miswired default flag " + value + " in v" + play + " at instruction " + (at + 1));
            featureCall(body, at + 2, HOLD_VIDEO, play, play);
            return 4;
        };
    }

    /**
     * A pinned forwarder's call's hook: the default's 1 in the mask's register, the question on it,
     * then the mask [with] the default's bit when the answer is yes and [without] it when no.
     */
    private static FeatureBlock featureChosenMask(int register, long with, long without) {
        return (body, at) -> {
            requireFeature(at + 7 < body.size() && featureConstant(body.get(at)) && registerA(body.get(at)) == register
                    && ((WideLiteralInstruction) body.get(at)).getWideLiteral() == 1,
                    "missing or miswired default flag 1 in v" + register + " at instruction " + at);
            featureCall(body, at + 1, HOLD_VIDEO, register, register);
            Instruction test = body.get(at + 3), skip = body.get(at + 5);
            requireFeature(test.getOpcode() == Opcode.IF_NEZ && registerA(test) == register
                    && ((OffsetInstruction) test).getCodeOffset() == test.getCodeUnits() + body.get(at + 4).getCodeUnits() + skip.getCodeUnits(),
                    "the chosen mask's test at instruction " + (at + 3) + " doesn't jump on v" + register + "'s answer to the mask with the default's bit");
            requireFeature(skip.getOpcode().name.startsWith("goto")
                    && ((OffsetInstruction) skip).getCodeOffset() == skip.getCodeUnits() + body.get(at + 6).getCodeUnits(),
                    "the chosen mask's goto at instruction " + (at + 5) + " doesn't skip the mask with the default's bit");
            long[] masks = {without, with};
            for (int n = 0; n < 2; n++) {
                Instruction chosen = body.get(at + 4 + 2 * n);
                requireFeature(featureConstant(chosen) && registerA(chosen) == register && ((WideLiteralInstruction) chosen).getWideLiteral() == masks[n],
                        "missing or miswired mask " + masks[n] + " in v" + register + " at instruction " + (at + 4 + 2 * n));
            }
            requireFeature(body.get(at + 7).getOpcode() == Opcode.NOP, "the chosen mask's hook doesn't end on its label's nop at instruction " + (at + 7));
            return 8;
        };
    }

    /** Whether [i] loads an int constant. */
    private static boolean featureConstant(Instruction i) {
        Opcode opcode = i.getOpcode();
        return opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST || opcode == Opcode.CONST_HIGH16;
    }

    /**
     * PostVideo and its playback effect, each the one method holding its note, every call to
     * PostVideo from a method holding a feed post's, an Instagram post's, a trend preview's or an
     * ad card's note, by the register its play flag goes in, and the viewer's methods that call
     * PostVideo. Each of the five notes and the viewer's has to hold at least one.
     */
    private static VideoSites featureVideoSites(Map<String, List<Method>> clean) {
        Method effect = featureTarget(clean, m -> holdsNote(m, PLAYBACK_EFFECT_NOTE), "video playback effect");
        Method postVideo = featureTarget(clean, m -> holdsNote(m, POST_VIDEO_NOTE), "PostVideo");
        requireFeature(AccessFlags.STATIC.isSet(postVideo.getAccessFlags()) && AccessFlags.STATIC.isSet(effect.getAccessFlags()),
                "PostVideo or its playback effect isn't static");
        PlayFlag flag = featurePlayFlag(clean, postVideo, effect);
        Map<String, VideoTarget> targets = featureVideoTargets(clean, postVideo, flag);
        Map<Method, Map<Integer, VideoCall>> calls = new LinkedHashMap<>();
        List<String> notes = new ArrayList<>(FEED_POST_NOTES);
        notes.addAll(EMBED_NOTES);
        for (String note : notes) {
            int found = 0;
            for (List<Method> definitions : clean.values()) for (Method m : definitions) {
                if (!holdsNote(m, note)) continue;
                List<Instruction> body = instructions(m);
                for (int k = 0; k < body.size(); k++) {
                    if (!isStaticInvoke(body.get(k).getOpcode())) continue;
                    VideoTarget target = targets.get(reference(body.get(k)));
                    if (target == null) continue;
                    if (target.inside() != null) {
                        // Asked inside the forwarder, once for every caller, so the caller keeps its stock body.
                        calls.computeIfAbsent(m, unused -> new TreeMap<>());
                        calls.computeIfAbsent(target.method(), unused -> new TreeMap<>()).put(target.insideCall(), target.inside());
                        found++;
                        continue;
                    }
                    int[] arguments = invokeRegisters(body.get(k));
                    int play = target.play() < 0 ? -1 : arguments[featureVideoOffset(target.method(), target.play())];
                    int mask = target.fallback() == null ? -1 : arguments[featureVideoOffset(target.method(), target.fallback().mask())];
                    calls.computeIfAbsent(m, unused -> new TreeMap<>()).put(k, new VideoCall(play, mask, target.fallback()));
                    found++;
                }
            }
            requireFeature(found > 0, "no call to PostVideo holds \"" + note + "\"");
        }
        List<Method> viewers = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (holdsNote(m, MEDIA_VIEWER_NOTE) && instructions(m).stream().anyMatch(i -> isStaticInvoke(i.getOpcode()) && targets.containsKey(reference(i)))) viewers.add(m);
        }
        requireFeature(!viewers.isEmpty(), "no call to PostVideo holds \"" + MEDIA_VIEWER_NOTE + "\"");
        List<Method> forwarders = targets.values().stream().filter(t -> t.inside() == null).map(VideoTarget::method).filter(m -> m != postVideo).toList();
        return new VideoSites(postVideo, effect, flag, forwarders, calls, viewers);
    }

    /**
     * 451's embeds call a shortened overload that only fills omitted arguments and forwards. 454's
     * has no play flag of its own: it pins PostVideo's to false, and its target's play is -1. 458's
     * trend preview goes through one that pins the mask as well, to a constant with the default's
     * bit, so that forwarder's own call is the one hooked.
     */
    private static Map<String, VideoTarget> featureVideoTargets(Map<String, List<Method>> clean, Method postVideo, PlayFlag flag) {
        String post = featureSig(postVideo);
        PlayDefault fallback = featurePlayDefault(postVideo, flag);
        Map<String, VideoTarget> targets = new LinkedHashMap<>();
        targets.put(post, new VideoTarget(postVideo, flag.parameter(), fallback));
        Set<Opcode> copies = Set.of(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().equals(postVideo.getDefiningClass()) || featureSig(m).equals(post)) continue;
            List<Instruction> body = instructions(m);
            List<Integer> into = callSites(body, post);
            if (into.isEmpty()) continue;
            requireFeature(into.size() == 1 && AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals(postVideo.getReturnType()),
                    featureSig(m) + " isn't a straight PostVideo forwarder");
            int call = into.get(0);
            requireFeature(call == body.size() - 2 && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_VOID &&
                    body.subList(0, call).stream().allMatch(i -> copies.contains(i.getOpcode()) || featureConstant(i)),
                    featureSig(m) + " isn't a straight PostVideo forwarder");
            int[] flagged = new FeatureFlow(m).origin(call, invokeRegisters(body.get(call))[featureVideoOffset(postVideo, flag.parameter())]);
            Long pinned = flagged != null && flagged[0] >= 0 && featureConstant(body.get(flagged[0]))
                    ? ((WideLiteralInstruction) body.get(flagged[0])).getWideLiteral() : null;
            // 454's overload pins the flag to false, which leaves playing to the default whenever the caller's mask has its bit.
            requireFeature(pinned == null || (fallback != null && fallback.value() == 1 && pinned == 0),
                    featureSig(m) + " pins PostVideo's play flag to " + pinned);
            if (pinned != null) {
                int maskRegister = invokeRegisters(body.get(call))[featureVideoOffset(postVideo, fallback.mask())];
                int[] masked = new FeatureFlow(m).origin(call, maskRegister);
                if (masked != null && masked[0] >= 0 && featureConstant(body.get(masked[0]))) {
                    long mask = ((WideLiteralInstruction) body.get(masked[0])).getWideLiteral();
                    requireFeature((mask & fallback.bit()) != 0, featureSig(m) + " pins PostVideo's mask to " + mask + ", which never plays");
                    requireFeature(targets.put(featureSig(m), new VideoTarget(m, -1, null, call, new VideoCall(-1, maskRegister, fallback))) == null,
                            "duplicate PostVideo forwarder " + featureSig(m));
                    continue;
                }
            }
            int play = pinned != null ? -1 : featureVideoForwarded(m, call, postVideo, flag.parameter(), "Z");
            PlayDefault passed = fallback == null ? null : new PlayDefault(featureVideoForwarded(m, call, postVideo, fallback.mask(), "I"), fallback.bit(), fallback.value());
            requireFeature(targets.put(featureSig(m), new VideoTarget(m, play, passed)) == null, "duplicate PostVideo forwarder " + featureSig(m));
        }
        return targets;
    }

    /** The unmodified incoming parameter a forwarder hands PostVideo for this argument. */
    private static int featureVideoForwarded(Method forwarder, int call, Method postVideo, int parameter, String type) {
        int register = invokeRegisters(instructions(forwarder).get(call))[featureVideoOffset(postVideo, parameter)];
        int[] origin = new FeatureFlow(forwarder).origin(call, register);
        int first = forwarder.getImplementation().getRegisterCount();
        for (CharSequence p : forwarder.getParameterTypes()) first -= slots(p);
        for (int p = 0, at = first; p < forwarder.getParameterTypes().size(); at += slots(forwarder.getParameterTypes().get(p++))) {
            if (origin != null && origin[0] < 0 && origin[1] == at && forwarder.getParameterTypes().get(p).toString().equals(type)) return p;
        }
        throw new IllegalArgumentException(featureSig(forwarder) + " doesn't forward PostVideo's " + type + " parameter unchanged");
    }

    private static int featureVideoOffset(Method method, int parameter) {
        int offset = 0;
        for (int p = 0; p < parameter; p++) offset += slots(method.getParameterTypes().get(p));
        return offset;
    }

    /**
     * PostVideo's default for its play flag: the 0 or 1 it writes into the register it reads the
     * flag from, right behind an if-eqz that jumps over it unless one bit of an int parameter, the
     * caller's default mask, is set. Null when PostVideo has no default for the flag, so every
     * caller hands its own.
     */
    private static PlayDefault featurePlayDefault(Method postVideo, PlayFlag flag) {
        List<Instruction> body = instructions(postVideo);
        FeatureFlow flow = new FeatureFlow(postVideo);
        List<Integer> literals = flow.reaching(flag.read(), flag.register()).stream()
                .filter(k -> k >= 0 && body.get(k) instanceof NarrowLiteralInstruction).toList();
        if (literals.isEmpty()) return null;
        int write = featureOne(literals, "PostVideo's default for its play flag");
        requireFeature(write > 0 && body.get(write - 1).getOpcode() == Opcode.IF_EQZ && lands(body, write - 1) == write + 1,
                "PostVideo's default for its play flag isn't behind a test of its default mask");
        int[] tests = flow.origin(write - 1, registerA(body.get(write - 1)));
        Instruction and = tests == null || tests[0] < 0 ? null : body.get(tests[0]);
        long bit = 0;
        int masked = -1;
        if (and != null && (and.getOpcode() == Opcode.AND_INT_LIT16 || and.getOpcode() == Opcode.AND_INT_LIT8)) {
            bit = ((WideLiteralInstruction) and).getWideLiteral();
            masked = ((TwoRegisterInstruction) and).getRegisterB();
        } else if (and != null && and.getOpcode() == Opcode.AND_INT) {
            // 454's bit, 0x8000, is too wide for and-int/lit16, so it's a constant in the and's other register.
            ThreeRegisterInstruction three = (ThreeRegisterInstruction) and;
            for (int[] pair : new int[][]{{three.getRegisterB(), three.getRegisterC()}, {three.getRegisterC(), three.getRegisterB()}}) {
                int[] constant = flow.origin(tests[0], pair[0]);
                if (constant == null || constant[0] < 0 || !featureConstant(body.get(constant[0]))) continue;
                bit = ((WideLiteralInstruction) body.get(constant[0])).getWideLiteral();
                masked = pair[1];
                break;
            }
        }
        requireFeature(Long.bitCount(bit) == 1, "PostVideo's default for its play flag isn't behind one bit of its default mask");
        int[] mask = flow.origin(tests[0], masked);
        int parameter = -1;
        if (mask != null && mask[0] < 0) {
            int at = postVideo.getImplementation().getRegisterCount() - postVideo.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
            for (int p = 0; p < postVideo.getParameterTypes().size(); p++) {
                if (at == mask[1] && postVideo.getParameterTypes().get(p).toString().equals("I")) parameter = p;
                at += slots(postVideo.getParameterTypes().get(p));
            }
        }
        requireFeature(parameter >= 0, "PostVideo's default mask isn't one of its int parameters");
        return new PlayDefault(parameter, bit, ((WideLiteralInstruction) body.get(write)).getWideLiteral());
    }

    /**
     * Which of PostVideo's parameters says whether its video plays: the boolean it tests last before
     * its one call to the playback effect, on a branch whose false side writes a 0 as the effect's
     * play argument, the effect's first boolean. The tested register has to hold that one boolean on
     * every path. It's the fourth boolean on 450 and the fifth since 454. 455 makes the test in a
     * lambda instead ([featureLambdaPlayFlag]).
     */
    private static PlayFlag featurePlayFlag(Map<String, List<Method>> clean, Method postVideo, Method effect) {
        List<Instruction> body = instructions(postVideo);
        String effectSig = featureSig(effect);
        List<Integer> calls = java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> isStaticInvoke(body.get(k).getOpcode()) && reference(body.get(k)).equals(effectSig)).toList();
        if (calls.isEmpty()) return featureLambdaPlayFlag(clean, postVideo, effect);
        int call = featureOne(calls, "PostVideo's call to the playback effect");
        int argument = invokeRegisters(body.get(call))[featureEffectPlay(effect)];
        FeatureFlow flow = new FeatureFlow(postVideo);
        for (int k = call - 1; k >= 0; k--) {
            Opcode opcode = body.get(k).getOpcode();
            if (opcode != Opcode.IF_EQZ && opcode != Opcode.IF_NEZ) continue;
            int side = opcode == Opcode.IF_NEZ ? k + 1 : lands(body, k);
            if (side <= k || side >= call || !(body.get(side) instanceof WideLiteralInstruction) || !body.get(side).getOpcode().setsRegister()
                    || registerA(body.get(side)) != argument || ((WideLiteralInstruction) body.get(side)).getWideLiteral() != 0) continue;
            List<Integer> held = featureBooleans(postVideo, flow, k, registerA(body.get(k)));
            if (held.size() == 1) return new PlayFlag(held.get(0), k, registerA(body.get(k)), null, null);
        }
        throw new IllegalArgumentException("PostVideo never tests one of its booleans before the playback effect");
    }

    /** Where the playback effect's play argument, its first boolean, sits among its argument registers. */
    private static int featureEffectPlay(Method effect) {
        int first = effect.getParameterTypes().stream().map(CharSequence::toString).toList().indexOf("Z");
        requireFeature(first >= 0, "the video playback effect takes no boolean");
        return featureVideoOffset(effect, first);
    }

    /**
     * The boolean parameter of [flow]'s method it hands on in [register] at [at], the same one on
     * every path, through moves and Compose's default merges, -1 otherwise. 455's player sets each
     * boolean to merge(mask & bit, flag), and 457's writes the default in place behind a test of
     * the bit; each default followed goes into [defaults] as its mask parameter and bit. [following] holds the copies on the current path only, since the merge and
     * the path skipping it start from one move.
     */
    private static int featureHandedBoolean(Map<String, List<Method>> clean, FeatureFlow flow, int at, int register,
            List<int[]> defaults, Set<List<Integer>> following) {
        if (!following.add(List.of(at, register))) return -1;
        try {
            List<Instruction> body = flow.layout.instructions;
            Set<Integer> sources = new HashSet<>();
            for (int write : flow.reaching(at, register)) {
                // 457 writes the default in place, behind a test of its bit: the path skipping the
                // write carries the flag, and that path is the other write reaching here.
                int[] inline = write < 0 ? null : featureInlineDefault(flow, write);
                if (inline != null) {
                    defaults.add(inline);
                    continue;
                }
                int source = -1;
                Opcode opcode = write < 0 ? null : body.get(write).getOpcode();
                if (write < 0) {
                    source = featureParameter(flow.method, register, "Z");
                } else if (opcode == Opcode.MOVE || opcode == Opcode.MOVE_FROM16 || opcode == Opcode.MOVE_16) {
                    source = featureHandedBoolean(clean, flow, write, ((TwoRegisterInstruction) body.get(write)).getRegisterB(), defaults, following);
                } else if (opcode == Opcode.MOVE_RESULT && write > 0 && featureDefaultMerge(clean, body.get(write - 1)) >= 0) {
                    int[] arguments = invokeRegisters(body.get(write - 1));
                    int[] tested = flow.origin(write - 1, arguments[0]);
                    Instruction and = tested == null || tested[0] < 0 ? null : body.get(tested[0]);
                    if (and == null || (and.getOpcode() != Opcode.AND_INT_LIT8 && and.getOpcode() != Opcode.AND_INT_LIT16)) return -1;
                    long bit = ((WideLiteralInstruction) and).getWideLiteral();
                    int[] masked = flow.origin(tested[0], ((TwoRegisterInstruction) and).getRegisterB());
                    int mask = masked == null || masked[0] >= 0 ? -1 : featureParameter(flow.method, masked[1], "I");
                    if (Long.bitCount(bit) != 1 || mask < 0) return -1;
                    defaults.add(new int[]{mask, (int) bit});
                    source = featureHandedBoolean(clean, flow, write - 1, arguments[1], defaults, following);
                }
                if (source < 0) return -1;
                sources.add(source);
            }
            return sources.size() == 1 ? sources.iterator().next() : -1;
        } finally {
            following.remove(List.of(at, register));
        }
    }

    /**
     * Compose's default for a boolean written in place, as 457's player does it: [write] is a 0 or 1
     * into the boolean's register, reached only by falling through an if-eqz right before it on one
     * bit of an int parameter, the default mask, so it runs only while the caller leaves that boolean
     * out. Answers {the mask parameter, the bit}, or null.
     */
    private static int[] featureInlineDefault(FeatureFlow flow, int write) {
        List<Instruction> body = flow.layout.instructions;
        if (write < 1 || !featureConstant(body.get(write))) return null;
        long value = ((WideLiteralInstruction) body.get(write)).getWideLiteral();
        Instruction test = body.get(write - 1);
        if ((value != 0 && value != 1) || test.getOpcode() != Opcode.IF_EQZ) return null;
        for (int n = 0; n < body.size(); n++) {
            if (n != write - 1 && (flow.normal.get(n).contains(write) || flow.exceptional.get(n).contains(write))) return null;
        }
        int[] tested = flow.origin(write - 1, registerA(test));
        if (tested == null || tested[0] < 0) return null;
        int[] masked = featureMaskedBit(flow, tested[0]);
        if (masked == null || Integer.bitCount(masked[0]) != 1) return null;
        int[] from = flow.origin(tested[0], masked[1]);
        int mask = from == null || from[0] >= 0 ? -1 : featureParameter(flow.method, from[1], "I");
        return mask < 0 ? null : new int[]{mask, masked[0]};
    }

    /** The bit the and-int at [at] keeps and the register it keeps it from, as {bit, register}, or null. */
    private static int[] featureMaskedBit(FeatureFlow flow, int at) {
        Instruction and = flow.layout.instructions.get(at);
        if (and.getOpcode() == Opcode.AND_INT_LIT8 || and.getOpcode() == Opcode.AND_INT_LIT16) {
            return new int[]{((NarrowLiteralInstruction) and).getNarrowLiteral(), ((TwoRegisterInstruction) and).getRegisterB()};
        }
        if (and.getOpcode() != Opcode.AND_INT) return null;
        ThreeRegisterInstruction three = (ThreeRegisterInstruction) and;
        for (int[] pair : new int[][]{{three.getRegisterB(), three.getRegisterC()}, {three.getRegisterC(), three.getRegisterB()}}) {
            int[] constant = flow.origin(at, pair[0]);
            if (constant != null && constant[0] >= 0 && featureConstant(flow.layout.instructions.get(constant[0]))) {
                return new int[]{((NarrowLiteralInstruction) flow.layout.instructions.get(constant[0])).getNarrowLiteral(), pair[1]};
            }
        }
        return null;
    }

    /**
     * The 0 or 1 [call] answers in place of its boolean when it's Compose's default merge, a static
     * (IZ)Z returning the boolean while the int is 0 and its own constant otherwise, else -1.
     */
    private static int featureDefaultMerge(Map<String, List<Method>> clean, Instruction call) {
        if (call.getOpcode() != Opcode.INVOKE_STATIC || !(((ReferenceInstruction) call).getReference() instanceof MethodReference)) return -1;
        MethodReference called = (MethodReference) ((ReferenceInstruction) call).getReference();
        if (!called.getReturnType().equals("Z")
                || !called.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("I", "Z"))) return -1;
        List<Method> found = clean.getOrDefault(featureSig(called), List.of());
        if (found.size() != 1 || found.get(0).getImplementation() == null) return -1;
        List<Instruction> b = instructions(found.get(0));
        if (found.get(0).getImplementation().getRegisterCount() != 2 || b.size() != 3) return -1;
        Instruction test = b.get(0), value = b.get(1), answer = b.get(2);
        boolean returnsFlag = test.getOpcode() == Opcode.IF_EQZ && ((OneRegisterInstruction) test).getRegisterA() == 0
                && ((OffsetInstruction) test).getCodeOffset() == test.getCodeUnits() + value.getCodeUnits()
                && value.getOpcode() == Opcode.CONST_4 && ((OneRegisterInstruction) value).getRegisterA() == 1
                && answer.getOpcode() == Opcode.RETURN && ((OneRegisterInstruction) answer).getRegisterA() == 1;
        long literal = returnsFlag ? ((WideLiteralInstruction) value).getWideLiteral() : -1;
        return literal == 0 || literal == 1 ? (int) literal : -1;
    }

    /**
     * 455's PostVideo builds a lambda, handing it the flag, and the lambda keeps it in a field it
     * tests before composing Instagram's video player: the player plays by a 1 only on the field's
     * true side, and hands its boolean to the effect unchanged, or through Compose's default merge
     * while the lambda's mask leaves the bit clear. So the flag is followed from that test to the
     * field, to the constructor's boolean stored there, and to what PostVideo passes.
     */
    private static PlayFlag featureLambdaPlayFlag(Map<String, List<Method>> clean, Method postVideo, Method effect) {
        Method player = featureTarget(clean, m -> holdsNote(m, VIDEO_PLAYER_NOTE), "video player");
        requireFeature(AccessFlags.STATIC.isSet(player.getAccessFlags()), "the video player isn't static");
        List<Instruction> playerBody = instructions(player);
        int effectCall = featureOne(callSites(playerBody, featureSig(effect)), "the video player's call to the playback effect");
        List<int[]> defaults = new ArrayList<>();
        int playerPlay = featureHandedBoolean(clean, new FeatureFlow(player), effectCall,
                invokeRegisters(playerBody.get(effectCall))[featureEffectPlay(effect)], defaults, new HashSet<>());
        requireFeature(playerPlay >= 0, "the video player doesn't hand the playback effect one of its booleans unchanged");

        String playerSig = featureSig(player);
        List<Instruction> postBody = instructions(postVideo);
        Set<String> built = new HashSet<>();
        for (Instruction i : postBody) if (i.getOpcode() == Opcode.NEW_INSTANCE) built.add(reference(i));
        List<Method> hosts = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (built.contains(m.getDefiningClass()) && !callSites(instructions(m), playerSig).isEmpty()) hosts.add(m);
        }
        Method host = featureOne(hosts, "the lambda PostVideo composes the video player through");
        String lambda = host.getDefiningClass();
        List<Instruction> body = instructions(host);
        FeatureFlow hostFlow = new FeatureFlow(host);
        int call = featureOne(callSites(body, playerSig), "the lambda's call to the video player");
        int argument = invokeRegisters(body.get(call))[featureVideoOffset(player, playerPlay)];
        // A default mask with the flag's bit set would have the player drop the lambda's flag for its default.
        for (int[] d : defaults) {
            int[] mask = hostFlow.origin(call, invokeRegisters(body.get(call))[featureVideoOffset(player, d[0])]);
            requireFeature(mask != null && mask[0] >= 0 && featureConstant(body.get(mask[0])),
                    "the lambda's default mask for the video player isn't one constant");
            requireFeature((((WideLiteralInstruction) body.get(mask[0])).getWideLiteral() & d[1]) == 0,
                    "the lambda leaves the video player's play flag to its default");
        }
        Set<Integer> arrived = hostFlow.reaching(call, argument);
        requireFeature(arrived.stream().allMatch(k -> k >= 0 && featureConstant(body.get(k))
                        && (((WideLiteralInstruction) body.get(k)).getWideLiteral() & ~1L) == 0)
                        && arrived.stream().anyMatch(k -> ((WideLiteralInstruction) body.get(k)).getWideLiteral() == 1),
                "the lambda's play argument to the video player isn't a 0 or a 1, with a 1 among them");
        String flag = null;
        for (int k = call - 1; k >= 0 && flag == null; k--) {
            Opcode opcode = body.get(k).getOpcode();
            if (opcode != Opcode.IF_EQZ && opcode != Opcode.IF_NEZ) continue;
            // The false side can be past the call, which a goto comes back to.
            int side = opcode == Opcode.IF_NEZ ? k + 1 : lands(body, k);
            if (side <= k || !(body.get(side) instanceof WideLiteralInstruction) || !body.get(side).getOpcode().setsRegister()
                    || registerA(body.get(side)) != argument || ((WideLiteralInstruction) body.get(side)).getWideLiteral() != 0) continue;
            flag = featureOwnBoolean(hostFlow, k, registerA(body.get(k)), lambda);
        }
        requireFeature(flag != null, "the video player's lambda never tests one of its booleans before the player");

        // The constructor PostVideo calls stores one of its booleans in the field, and nothing else writes it.
        List<Method> stores = new ArrayList<>();
        int store = -1;
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().equals(lambda)) continue;
            List<Instruction> b = instructions(m);
            for (int k = 0; k < b.size(); k++) {
                if (b.get(k).getOpcode() == Opcode.IPUT_BOOLEAN && reference(b.get(k)).equals(flag)) { stores.add(m); store = k; }
            }
        }
        Method init = featureOne(stores, "the lambda's store of its play flag");
        FeatureFlow initFlow = new FeatureFlow(init);
        TwoRegisterInstruction put = (TwoRegisterInstruction) instructions(init).get(store);
        int[] value = initFlow.origin(store, put.getRegisterA());
        int[] self = featureObjectOrigin(initFlow, store, put.getRegisterB());
        int index = value == null || value[0] >= 0 ? -1 : featureParameter(init, value[1], "Z");
        requireFeature(init.getName().equals("<init>") && index >= 0 && self != null && self[0] < 0 && featureIsThis(init, self[1]),
                "the lambda's constructor doesn't keep one of its booleans as the play flag");
        int construct = featureOne(callSites(postBody, featureSig(init)).stream().filter(k ->
                postBody.get(k).getOpcode() == Opcode.INVOKE_DIRECT || postBody.get(k).getOpcode() == Opcode.INVOKE_DIRECT_RANGE).toList(),
                "PostVideo's construction of the video player's lambda");

        // Back through PostVideo's copies of the flag to where it reads it.
        FeatureFlow flow = new FeatureFlow(postVideo);
        int read = construct, register = invokeRegisters(postBody.get(construct))[1 + featureVideoOffset(init, index)];
        while (true) {
            Set<Integer> writes = flow.reaching(read, register);
            if (writes.size() != 1 || writes.contains(-1)) break;
            int write = writes.iterator().next();
            Opcode opcode = postBody.get(write).getOpcode();
            if (opcode != Opcode.MOVE && opcode != Opcode.MOVE_FROM16 && opcode != Opcode.MOVE_16) break;
            read = write;
            register = ((TwoRegisterInstruction) postBody.get(write)).getRegisterB();
        }
        List<Integer> held = featureBooleans(postVideo, flow, read, register);
        requireFeature(held.size() == 1, "PostVideo doesn't hand the video player's lambda one of its booleans");
        return new PlayFlag(held.get(0), read, register, host, player);
    }

    /** The field of [owner] that [register] holds at [use], read by iget-boolean from `this` on every path, or null. */
    private static String featureOwnBoolean(FeatureFlow flow, int use, int register, String owner) {
        int[] read = flow.origin(use, register);
        if (read == null || read[0] < 0) return null;
        Instruction get = flow.layout.instructions.get(read[0]);
        if (get.getOpcode() != Opcode.IGET_BOOLEAN) return null;
        int[] self = featureObjectOrigin(flow, read[0], ((TwoRegisterInstruction) get).getRegisterB());
        FieldReference field = (FieldReference) ((ReferenceInstruction) get).getReference();
        return self != null && self[0] < 0 && featureIsThis(flow.method, self[1]) && field.getDefiningClass().equals(owner) ? field.toString() : null;
    }

    /** As FeatureFlow.origin, but through object moves. */
    private static int[] featureObjectOrigin(FeatureFlow flow, int use, int register) {
        while (true) {
            Set<Integer> writes = flow.reaching(use, register);
            if (writes.size() != 1) return null;
            int write = writes.iterator().next();
            if (write < 0) return new int[]{-1, register};
            Opcode opcode = flow.layout.instructions.get(write).getOpcode();
            if (opcode != Opcode.MOVE_OBJECT && opcode != Opcode.MOVE_OBJECT_FROM16 && opcode != Opcode.MOVE_OBJECT_16) return new int[]{write, register};
            use = write;
            register = ((TwoRegisterInstruction) flow.layout.instructions.get(write)).getRegisterB();
        }
    }

    /** The parameter of [method] that arrives in [register], if it's a [type], or -1. */
    private static int featureParameter(Method method, int register, String type) {
        int at = method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        for (int p = 0; p < method.getParameterTypes().size(); at += slots(method.getParameterTypes().get(p++))) {
            if (at == register && method.getParameterTypes().get(p).toString().equals(type)) return p;
        }
        return -1;
    }

    /** Whether [register] is the one `this` arrives in. */
    private static boolean featureIsThis(Method method, int register) {
        return !AccessFlags.STATIC.isSet(method.getAccessFlags()) && register
                == method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(DexDiff::slots).sum() - 1;
    }

    /** The boolean parameters of static [method] that [register] holds at [use] on every path. */
    private static List<Integer> featureBooleans(Method method, FeatureFlow flow, int use, int register) {
        List<Integer> held = new ArrayList<>();
        int at = method.getImplementation().getRegisterCount() - method.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        for (int p = 0; p < method.getParameterTypes().size(); p++) {
            if (method.getParameterTypes().get(p).toString().equals("Z") && flow.booleanOnEveryPath(use, register, at)) held.add(p);
            at += slots(method.getParameterTypes().get(p));
        }
        return held;
    }

    /** Whether [m] carries a Compose note starting with [note], as Compose's source notes, which end in a line number, are matched. */
    private static boolean holdsNote(Method m, String note) {
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) {
            String held = noteAt(body, at);
            if (held != null && held.startsWith(note)) return true;
        }
        return false;
    }

    /**
     * Where the patches keep the Compose notes Threads stopped shipping, relative to the repository:
     * each line a group key in hex, a tab and the note the group carried.
     */
    private static final String NOTE_TABLE = "patches/src/main/resources/app/morphe/patches/threads/misc/extension/compose-notes.tsv";
    /** Each Compose group key compose-notes.tsv knows, and its note. Empty until readNoteTable finds the table. */
    private static Map<Integer, String> noteTable = Map.of();

    /**
     * Reads compose-notes.tsv from the repository this script is in, or the one whose scripts folder
     * holds [contracts]. Up to 455 every composable loaded its source note as a string; from 456 on it
     * hands the trace call its group key alone, and the table is how the patches, and this check,
     * still know a group by its note. Without the table only the strings count.
     */
    private static void readNoteTable(File contracts) throws Exception {
        List<File> roots = new ArrayList<>();
        String source = System.getProperty("jdk.launcher.sourcefile");
        if (source != null) roots.add(new File(source).getAbsoluteFile().getParentFile().getParentFile());
        if (contracts != null) roots.add(contracts.getAbsoluteFile().getParentFile().getParentFile());
        for (File root : roots) {
            if (root == null) continue;
            File table = new File(root, NOTE_TABLE);
            if (!table.isFile()) continue;
            Map<Integer, String> notes = new HashMap<>();
            for (String line : Files.readAllLines(table.toPath(), StandardCharsets.UTF_8)) {
                if (line.isEmpty()) continue;
                int tab = line.indexOf('\t');
                requireFeature(tab > 0, "Compose note table line without a key: " + line);
                String old = notes.put((int) Long.parseLong(line.substring(0, tab), 16), line.substring(tab + 1));
                requireFeature(old == null, "Compose note table names one key twice: " + line);
            }
            noteTable = notes;
            System.out.println("[diff] Compose note table: " + notes.size() + " keys from " + table);
            return;
        }
        System.out.println("[diff] no Compose note table found; Compose notes are read as strings only");
    }

    /**
     * The Compose note instruction [at] of [body] stands for: the note string it loads (up to 455), or
     * the note compose-notes.tsv has for the group key it loads into the one-int static void call
     * right after it, Compose's trace call (456 on). Null for anything else.
     */
    private static String noteAt(List<Instruction> body, int at) {
        Instruction i = body.get(at);
        if (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) {
            return ((StringReference) ((ReferenceInstruction) i).getReference()).getString();
        }
        if ((i.getOpcode() != Opcode.CONST && i.getOpcode() != Opcode.CONST_HIGH16) || at + 1 >= body.size()) return null;
        Instruction call = body.get(at + 1);
        if ((call.getOpcode() != Opcode.INVOKE_STATIC && call.getOpcode() != Opcode.INVOKE_STATIC_RANGE)
                || !(((ReferenceInstruction) call).getReference() instanceof MethodReference trace)) return null;
        int[] registers = invokeRegisters(call);
        if (registers.length != 1 || registers[0] != registerA(i) || !trace.getReturnType().equals("V")
                || trace.getParameterTypes().size() != 1 || !trace.getParameterTypes().get(0).toString().equals("I")) return null;
        return noteTable.get(((NarrowLiteralInstruction) i).getNarrowLiteral());
    }

    /**
     * Where Pure black dark mode hooks: the #101010 loads of Threads' theme and of each helper it
     * builds its colors in, by method, and the dark color scheme's constructor call in its holder's
     * static initializer, with the registers of the scheme's #101010 backgrounds.
     */
    private record PureBlackSites(Map<Method, List<Integer>> builders, Method initializer, int call, List<Integer> backgrounds) {}

    /** One build of a color scheme: its constructor call, the field it's stored in, and each color it passes, as far as literals tell, with its register. */
    private record SchemeBuild(int call, String field, List<Long> colors, List<Integer> registers) {
        /** How light its opaque colors are on average: a dark scheme's are darker. */
        double lightness() {
            return colors.stream().filter(java.util.Objects::nonNull).map(c -> c >>> 32).filter(c -> c >>> 24 == 0xffL)
                    .mapToDouble(c -> 0.2126 * (c >> 16 & 0xff) + 0.7152 * (c >> 8 & 0xff) + 0.0722 * (c & 0xff)).average().orElse(Double.NaN);
        }
    }

    /**
     * Pure black dark mode: every place Threads' theme, or a helper it builds its colors in, loads
     * #101010 hands it to PureBlack.argb right after, on that register, and the dark color scheme's
     * #101010 backgrounds each go through PureBlack.color right before its constructor call. The
     * rest of those methods, the light scheme's build among them, stays as Threads wrote it, and
     * those are the only host calls.
     */
    private static void featurePureBlack(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PureBlackSites sites = featurePureBlackSites(clean);
        Map<String, Integer> loads = new TreeMap<>();
        for (Map.Entry<Method, List<Integer>> e : sites.builders().entrySet()) {
            List<Instruction> body = instructions(e.getKey());
            Map<Integer, Integer> hooks = new TreeMap<>();
            for (int load : e.getValue()) hooks.put(load + 1, registerA(body.get(load)));
            featureBody(e.getKey(), featureMethod(patched, featureSig(e.getKey())), 0, hooks, PURE_ARGB);
            if (!hooks.isEmpty()) loads.put(featureSig(e.getKey()), hooks.size());
        }
        featureHostCalls(patched, PURE_ARGB, loads);
        // Each background asked once, in any order, with nothing between the questions and the call.
        FeatureBlock backgrounds = (body, at) -> {
            Set<Integer> left = new TreeSet<>(sites.backgrounds());
            for (int n = 0; n < sites.backgrounds().size(); n++) {
                int hook = at + 2 * n;
                int[] registers = hook < body.size() && isStaticInvoke(body.get(hook).getOpcode()) ? invokeRegisters(body.get(hook)) : new int[0];
                requireFeature(registers.length > 0 && left.remove(registers[0]), "the dark scheme's backgrounds " + left
                        + " don't each ask " + PURE_COLOR + " right before its constructor, at instruction " + hook);
                featureCall(body, hook, PURE_COLOR, registers[0], registers[0]);
            }
            return 2 * sites.backgrounds().size();
        };
        featureBody(sites.initializer(), featureMethod(patched, featureSig(sites.initializer())), 0, Map.of(), PURE_COLOR, null,
                Map.of(sites.call(), backgrounds));
        featureHostCalls(patched, PURE_COLOR, Map.of(featureSig(sites.initializer()), sites.backgrounds().size()));
    }

    /**
     * Threads' theme, the one method holding its note, and the static calls it makes answering a
     * type it builds itself, with each one's #101010 loads; 450 loads it in one of those helpers,
     * not in the theme. Then the dark scheme: the theme reads a dark and a light one from two static
     * fields of one class, whose static initializer builds each once, straight through. The darker
     * is the dark one, and its backgrounds are the colors it passes as #101010 where the light one
     * passes white. None of them may be read again once the dark scheme is built, or the light one
     * would get the black too.
     */
    private static PureBlackSites featurePureBlackSites(Map<String, List<Method>> clean) {
        Method theme = featureTarget(clean, m -> holdsNote(m, BDS_THEME_NOTE), "Threads' theme");
        List<Instruction> body = instructions(theme);
        Set<String> built = new HashSet<>();
        for (Instruction i : body) if (i.getOpcode() == Opcode.NEW_INSTANCE) built.add(reference(i));
        Map<Method, List<Integer>> builders = new LinkedHashMap<>();
        builders.put(theme, featureDarkLoads(theme));
        for (Instruction i : body) {
            if (!isStaticInvoke(i.getOpcode())) continue;
            MethodReference helper = (MethodReference) ((ReferenceInstruction) i).getReference();
            if (!built.contains(helper.getReturnType()) || !clean.containsKey(featureSig(helper))) continue;
            Method m = featureMethod(clean, featureSig(helper));
            if (!builders.containsKey(m)) builders.put(m, featureDarkLoads(m));
        }
        Set<String> schemes = new HashSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getName().equals("<init>") && m.getParameterTypes().size() >= SCHEME_COLORS
                    && m.getParameterTypes().stream().allMatch(p -> p.toString().equals("J"))) schemes.add(m.getDefiningClass());
        }
        Map<String, Set<String>> read = new LinkedHashMap<>();
        for (Instruction i : body) if (i.getOpcode() == Opcode.SGET_OBJECT) {
            FieldReference f = (FieldReference) ((ReferenceInstruction) i).getReference();
            if (schemes.contains(f.getType())) read.computeIfAbsent(f.getDefiningClass() + " " + f.getType(), k -> new TreeSet<>()).add(f.getName());
        }
        String pair = featureOne(read.entrySet().stream().filter(e -> e.getValue().size() == 2).map(Map.Entry::getKey).toList(),
                "the class holding Threads' dark and light color schemes");
        String holder = pair.substring(0, pair.indexOf(' ')), type = pair.substring(pair.indexOf(' ') + 1);
        Method initializer = featureMethod(clean, holder + "-><clinit>()V");
        List<Instruction> init = instructions(initializer);
        requireFeature(init.stream().noneMatch(i -> i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA),
                holder + " branches while it builds its color schemes");
        List<SchemeBuild> builds = featureSchemeBuilds(init, type).stream().filter(b -> read.get(pair).contains(b.field())).toList();
        requireFeature(builds.size() == 2, holder + " builds " + builds.size() + " of the color schemes Threads' theme reads, not a dark and a light one");
        boolean firstDark = Double.compare(builds.get(0).lightness(), builds.get(1).lightness()) <= 0;
        SchemeBuild dark = builds.get(firstDark ? 0 : 1), light = builds.get(firstDark ? 1 : 0);
        List<Integer> backgrounds = new ArrayList<>(), backgroundParameters = new ArrayList<>();
        for (int p = 0; p < dark.colors().size(); p++) {
            if (Long.valueOf(THREADS_DARK << 32).equals(dark.colors().get(p)) && Long.valueOf(THREADS_WHITE << 32).equals(light.colors().get(p))) {
                backgrounds.add(dark.registers().get(p));
                backgroundParameters.add(p);
            }
        }
        requireFeature(!backgrounds.isEmpty(), "Threads' dark color scheme has no #101010 where its light one has white");
        if (builders.values().stream().allMatch(List::isEmpty)) {
            Method constructor = featureSchemeOnlyTheme(clean, theme, builders.keySet(), type, backgroundParameters);
            // This constructor supplies the field-copy proof and must remain unchanged too.
            builders.put(constructor, List.of());
        }
        FeatureFlow flow = new FeatureFlow(initializer);
        for (int register : backgrounds) {
            List<Integer> later = new ArrayList<>(flow.readsAfter(dark.call(), register));
            later.addAll(flow.readsAfter(dark.call(), register + 1));
            requireFeature(later.isEmpty(), holder + " reads v" + register + " again after building its dark scheme, at " + later);
        }
        return new PureBlackSites(builders, initializer, dark.call(), backgrounds);
    }

    /**
     * 451 copies the Bds background into an inherited Instagram palette. Prove the constructor's
     * parameter-to-field mapping, then follow both halves of the copied color through the CFG.
     * This follows each wide half through the verifier's independent control-flow analysis.
     */
    private static Method featureSchemeOnlyTheme(Map<String, List<Method>> clean, Method theme, Set<Method> builders,
            String type, List<Integer> backgroundParameters) {
        List<Method> getters = builders.stream().filter(m -> m != theme).toList();
        requireFeature(getters.size() == 1 && holdsNote(getters.get(0), IG_PALETTE_NOTE),
                "Threads' theme no longer loads #101010 or reads its inherited Instagram palette");
        Method constructor = featureTarget(clean, m -> m.getDefiningClass().equals(type) && m.getName().equals("<init>")
                && m.getParameterTypes().size() >= SCHEME_COLORS && m.getParameterTypes().stream().allMatch(p -> p.toString().equals("J")),
                "the Bds color scheme constructor");
        FeatureFlow stored = new FeatureFlow(constructor);
        int self = constructor.getImplementation().getRegisterCount() - 1 - 2 * constructor.getParameterTypes().size();
        Map<String, Integer> fields = new LinkedHashMap<>();
        Set<String> written = new HashSet<>();
        for (int n = 0; n < stored.layout.instructions.size(); n++) {
            Instruction i = stored.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.IPUT_WIDE) continue;
            FieldReference field = (FieldReference) ((ReferenceInstruction) i).getReference();
            TwoRegisterInstruction store = (TwoRegisterInstruction) i;
            if (!field.getDefiningClass().equals(type) || !field.getType().equals("J") || store.getRegisterB() != self) continue;
            requireFeature(written.add(field.toString()), "the Bds constructor writes " + field + " more than once");
            int[] origin = featureWideOrigin(stored, n, store.getRegisterA());
            if (origin != null && origin[0] == -1 && origin[1] > self && (origin[1] - self - 1) % 2 == 0) {
                fields.put(field.toString(), (origin[1] - self - 1) / 2);
            }
        }
        Set<String> backgrounds = new HashSet<>();
        for (int parameter : backgroundParameters) backgrounds.add(featureOne(fields.entrySet().stream()
                .filter(e -> e.getValue() == parameter).map(Map.Entry::getKey).toList(), "the field storing dark background argument " + parameter));
        requireFeature(backgrounds.size() == backgroundParameters.size(), "dark backgrounds share a Bds field");
        FeatureFlow copied = new FeatureFlow(theme);
        Set<String> built = new HashSet<>();
        for (Instruction i : copied.layout.instructions) if (i.getOpcode() == Opcode.NEW_INSTANCE) built.add(reference(i));
        boolean complete = false;
        for (int n = 0; n < copied.layout.instructions.size(); n++) {
            Instruction i = copied.layout.instructions.get(n);
            if (i.getOpcode() != Opcode.INVOKE_DIRECT_RANGE) continue;
            MethodReference call = (MethodReference) ((ReferenceInstruction) i).getReference();
            // 453 hands the colors to a palette constructor that takes an object first, so a color's
            // register is its word offset rather than twice its index.
            if (!call.getName().equals("<init>") || !built.contains(call.getDefiningClass())
                    || call.getParameterTypes().stream().filter(p -> p.toString().equals("J")).count() < SCHEME_COLORS) continue;
            Set<String> forwarded = new HashSet<>();
            for (int p = 0; p < call.getParameterTypes().size(); p++) {
                if (!call.getParameterTypes().get(p).toString().equals("J")) continue;
                int[] origin = featureWideOrigin(copied, n, ((RegisterRangeInstruction) i).getStartRegister() + 1 + featureWord(call, p));
                if (origin == null || origin[0] < 0) continue;
                Instruction load = copied.layout.instructions.get(origin[0]);
                if (load.getOpcode() == Opcode.IGET_WIDE && backgrounds.contains(reference(load))) forwarded.add(reference(load));
            }
            if (forwarded.containsAll(backgrounds)) complete = true;
        }
        requireFeature(complete, "Threads' theme no longer copies every known dark background into the same inherited palette");
        return constructor;
    }

    /** The wide definition on every path, following wide copies and refusing a clobbered half. */
    private static int[] featureWideOrigin(FeatureFlow flow, int use, int register) {
        Set<List<Integer>> visited = new HashSet<>();
        while (visited.add(List.of(use, register))) {
            Set<Integer> low = flow.reaching(use, register), high = flow.reaching(use, register + 1);
            if (low.size() != 1 || !low.equals(high)) return null;
            int write = low.iterator().next();
            if (write == -1) return new int[]{-1, register};
            Instruction i = flow.layout.instructions.get(write);
            if (!i.getOpcode().setsWideRegister() || registerA(i) != register) return null;
            if (i.getOpcode() != Opcode.MOVE_WIDE && i.getOpcode() != Opcode.MOVE_WIDE_FROM16 && i.getOpcode() != Opcode.MOVE_WIDE_16) {
                return new int[]{write, register};
            }
            use = write;
            register = ((TwoRegisterInstruction) i).getRegisterB();
        }
        return null;
    }

    /** Every place [m] loads #101010 as a wide literal. */
    private static List<Integer> featureDarkLoads(Method m) {
        List<Instruction> body = instructions(m);
        List<Integer> loads = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Opcode opcode = body.get(k).getOpcode();
            if ((opcode == Opcode.CONST_WIDE || opcode == Opcode.CONST_WIDE_32 || opcode == Opcode.CONST_WIDE_16 || opcode == Opcode.CONST_WIDE_HIGH16)
                    && ((WideLiteralInstruction) body.get(k)).getWideLiteral() == THREADS_DARK) loads.add(k);
        }
        return loads;
    }

    /**
     * Each construction of a [type] in straight-line [body], with the colors it passes as far as
     * literals, shifts and copies tell them, as Pure black dark mode's patch reads them. A color the
     * code computes some other way is null.
     */
    private static List<SchemeBuild> featureSchemeBuilds(List<Instruction> body, String type) {
        Map<Integer, Long> wide = new HashMap<>();
        Map<Integer, Integer> narrow = new HashMap<>();
        List<SchemeBuild> builds = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            switch (i.getOpcode()) {
                case CONST_WIDE: case CONST_WIDE_32: case CONST_WIDE_16: case CONST_WIDE_HIGH16:
                    featureClobber(wide, narrow, registerA(i), true);
                    wide.put(registerA(i), ((WideLiteralInstruction) i).getWideLiteral());
                    break;
                case CONST_4: case CONST_16: case CONST: case CONST_HIGH16:
                    featureClobber(wide, narrow, registerA(i), false);
                    narrow.put(registerA(i), (int) ((WideLiteralInstruction) i).getWideLiteral());
                    break;
                case MOVE_WIDE: case MOVE_WIDE_FROM16: case MOVE_WIDE_16: {
                    Long value = wide.get(((TwoRegisterInstruction) i).getRegisterB());
                    featureClobber(wide, narrow, registerA(i), true);
                    if (value != null) wide.put(registerA(i), value);
                    break;
                }
                case SHL_LONG: case SHL_LONG_2ADDR: {
                    boolean three = i instanceof ThreeRegisterInstruction;
                    int target = registerA(i), source = three ? ((ThreeRegisterInstruction) i).getRegisterB() : target;
                    int amount = three ? ((ThreeRegisterInstruction) i).getRegisterC() : ((TwoRegisterInstruction) i).getRegisterB();
                    Long value = wide.get(source);
                    Integer shift = narrow.get(amount);
                    featureClobber(wide, narrow, target, true);
                    if (value != null && shift != null) wide.put(target, value << (shift & 63));
                    break;
                }
                case INVOKE_DIRECT_RANGE: {
                    MethodReference m = (MethodReference) ((ReferenceInstruction) i).getReference();
                    if (!m.getDefiningClass().equals(type) || !m.getName().equals("<init>")) break;
                    int start = ((RegisterRangeInstruction) i).getStartRegister();
                    List<Long> colors = new ArrayList<>();
                    List<Integer> registers = new ArrayList<>();
                    for (int p = 0; p < m.getParameterTypes().size(); p++) {
                        registers.add(start + 1 + 2 * p);
                        colors.add(wide.get(start + 1 + 2 * p));
                    }
                    String field = "";
                    for (int n = k + 1; n < body.size(); n++) if (body.get(n).getOpcode() == Opcode.SPUT_OBJECT && registerA(body.get(n)) == start) {
                        field = ((FieldReference) ((ReferenceInstruction) body.get(n)).getReference()).getName();
                        break;
                    }
                    builds.add(new SchemeBuild(k, field, colors, registers));
                    break;
                }
                default:
                    if (i.getOpcode().setsRegister()) featureClobber(wide, narrow, registerA(i), i.getOpcode().setsWideRegister());
            }
        }
        return builds;
    }

    /** Forget what [register], and the one above when [pair], held, and any wide value that covered either. */
    private static void featureClobber(Map<Integer, Long> wide, Map<Integer, Integer> narrow, int register, boolean pair) {
        for (int r = register; r <= (pair ? register + 1 : register); r++) {
            narrow.remove(r);
            wide.remove(r);
            wide.remove(r - 1);
        }
    }

    /**
     * Where the HushThreads settings row hooks: Threads' settings list and the goto that ends its
     * More settings case, the composer's register there, Threads' settings row and its Accounts
     * Center row, and the modifier field the run the case goes to passes the settings row.
     */
    private record SettingsRowSites(Method list, int hook, int composer, Method row, Method accounts, String modifier) {}

    /**
     * The HushThreads row in Threads' settings. The settings list asks ThreadsSettingsRow.add once,
     * right before the goto that ends its More settings case (or the case's own call of a shortened
     * row, where it makes one), on the composer that case starts its group on, with the list
     * otherwise stock and every branch to that instruction landing on the call.
     * showRow calls Threads' Accounts Center row with that composer, the modifier the case's run
     * passes Threads' own row, the title, subtitle, click and icon, and three zeros, and nothing else.
     * The click is a kotlin Function0, which Threads' row takes. Both of Threads' rows stay stock,
     * and the list is the only host method that calls add. Copy text on long press, which the
     * settings patch depends on, comes with the row and is held to its own contract.
     */
    private static void featureSettingsRow(Map<String, List<Method>> clean, Map<String, List<Method>> patched, File patchedApk) throws Exception {
        SettingsRowSites sites = featureSettingsRowSites(clean);
        FeatureBlock hook = (body, at) -> {
            requireFeature(at < body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(ADD_ROW)
                    && Arrays.equals(invokeRegisters(body.get(at)), new int[]{sites.composer()}),
                    "missing or miswired " + ADD_ROW + " at instruction " + at + ", which has to pass the More settings case's composer, v" + sites.composer());
            return 1;
        };
        featureBody(sites.list(), featureMethod(patched, featureSig(sites.list())), 0, Map.of(), ADD_ROW, null, Map.of(sites.hook(), hook));
        featureHostCalls(patched, ADD_ROW, Map.of(featureSig(sites.list()), 1));
        for (Method row : List.of(sites.row(), sites.accounts())) featureBody(row, featureMethod(patched, featureSig(row)), 0, Map.of(), "");
        featureShowRow(featureMethod(patched, SHOW_ROW), sites);
        List<ClassDef> clicks = new ArrayList<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(patchedApk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses()) {
            if (cd.getType().equals(ROW_CLICK)) clicks.add(cd);
        }
        ClassDef click = featureOne(clicks, ROW_CLICK);
        requireFeature(click.getInterfaces().equals(List.of(FUNCTION0)),
                ROW_CLICK + " implements " + click.getInterfaces() + ", not " + FUNCTION0 + ", so Threads' row can't take it");
        Method invoke = featureMethod(patched, ROW_CLICK + "->invoke()Ljava/lang/Object;");
        requireFeature(AccessFlags.PUBLIC.isSet(invoke.getAccessFlags()) && !AccessFlags.STATIC.isSet(invoke.getAccessFlags()),
                ROW_CLICK + "'s invoke() isn't a public instance method");
        featureCopyText(clean, patched);
    }

    /**
     * A post row lambda's long press override as Threads shipped it: [stock] reads it at [read] into
     * [register] and checks it for null at [guard], and [action] is the override's own long press.
     */
    private record CopyTextSite(Method stock, int read, int guard, int register, FieldReference action) {}

    /** PostText [stock], and its boolean [parameter], held in [flag], that its selection check reads as it came in. */
    private record CopyTextSelection(Method stock, int parameter, int flag) {}

    /**
     * Copy text on long press. Every override check the clean post row lambdas make gets the patch's
     * five instructions in front of it (six where it copies the override down to a low local), and
     * nothing else in those lambdas changes: a null override
     * goes straight to Threads' own check, and any other is read for its own action, handed to
     * longPress as (override, action) in a local nothing reads from the check on, and taken back
     * into the override's register cast to its type. Each lambda calls longPress once per check and
     * no other host method calls it. PostText asks selection() about the boolean parameter its
     * selection check reads, first thing and into that same register, and is the one host method
     * that asks. Every refusal names Copy text.
     */
    private static void featureCopyText(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        try {
            Map<String, List<CopyTextSite>> lambdas = new TreeMap<>();
            for (CopyTextSite site : featureCopyTextSites(clean)) lambdas.computeIfAbsent(featureSig(site.stock()), k -> new ArrayList<>()).add(site);
            Map<String, Integer> calls = new TreeMap<>();
            for (Map.Entry<String, List<CopyTextSite>> lambda : lambdas.entrySet()) calls.put(lambda.getKey(), lambda.getValue().size());
            featureHostCalls(patched, COPY_LONG_PRESS, calls);
            for (Map.Entry<String, List<CopyTextSite>> lambda : lambdas.entrySet()) {
                Method stock = lambda.getValue().get(0).stock();
                Method changed = featureMethod(patched, lambda.getKey());
                Layout now = new Layout(changed.getImplementation());
                FeatureFlow old = new FeatureFlow(stock);
                int locals = stock.getImplementation().getRegisterCount() - stock.getParameterTypes().stream().mapToInt(DexDiff::slots).sum()
                        - (AccessFlags.STATIC.isSet(stock.getAccessFlags()) ? 0 : 1);
                Map<Integer, FeatureBlock> blocks = new HashMap<>();
                for (CopyTextSite site : lambda.getValue()) blocks.put(site.guard(), (body, at) -> featureCopyTextHook(body, now, at, site, old, locals));
                featureBody(stock, changed, 0, Map.of(), COPY_LONG_PRESS, null, blocks);
            }
            CopyTextSelection selection = featureCopyTextSelection(clean);
            featureHostCalls(patched, COPY_SELECTION, Map.of(featureSig(selection.stock()), 1));
            Method changed = featureMethod(patched, featureSig(selection.stock()));
            // move-result names v0 to v255 only, so a flag above that comes back through v0, a local nothing holds yet.
            int flag = selection.flag();
            List<Instruction> hooked = instructions(changed);
            featureCall(hooked, 0, COPY_SELECTION, flag, flag > 255 ? 0 : flag);
            if (flag > 255) requireFeature(hooked.size() > 2 && hooked.get(2).getOpcode() == Opcode.MOVE_16
                    && registerA(hooked.get(2)) == flag && ((TwoRegisterInstruction) hooked.get(2)).getRegisterB() == 0,
                    "selection()'s answer in v0 doesn't go back into the flag's register, v" + flag);
            featureBody(selection.stock(), changed, flag > 255 ? 3 : 2, Map.of(), COPY_SELECTION);
            System.out.println("[diff] threads-feature settingsRow: Copy text hooks " + calls + " and parameter " + selection.parameter()
                    + " of " + featureSig(selection.stock()));
        } catch (IllegalArgumentException | ClassCastException | IndexOutOfBoundsException ex) {
            throw new IllegalArgumentException("Copy text: " + ex.getMessage(), ex);
        }
    }

    /**
     * The hook the patch puts in front of [site]'s override check, at [at] of the patched lambda
     * [body], laid out as [now]. An override above v15 is first copied into a low local, since the
     * hook's read and call name 4-bit registers. Answers its length.
     */
    private static int featureCopyTextHook(List<Instruction> body, Layout now, int at, CopyTextSite site, FeatureFlow old, int locals) {
        int guard = site.guard(), held = site.register(), copy = held > 15 ? 1 : 0;
        String where = " in front of the override check at " + guard + " in " + featureSig(site.stock());
        requireFeature(at + 5 + copy <= body.size() && body.get(at).getOpcode() == Opcode.IF_EQZ && registerA(body.get(at)) == held,
                "no hook" + where + " that tests the override in v" + held + " for null first");
        int skip = now.addresses.indexOf(now.addresses.get(at) + ((OffsetInstruction) body.get(at)).getCodeOffset());
        requireFeature(skip == at + 5 + copy, "the hook" + where + " sends a null override to instruction " + skip + ", not straight to Threads' own check");
        int low = held;
        if (copy == 1) {
            Instruction move = body.get(at + 1);
            requireFeature(move.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && ((TwoRegisterInstruction) move).getRegisterB() == held,
                    "the hook" + where + " doesn't copy the override in v" + held + " into a register its call can name");
            low = registerA(move);
            requireFeature(low != held && low < locals && low <= 15 && old.readsFrom(guard, low).isEmpty(),
                    "the hook" + where + " copies the override into v" + low + ", which isn't a low local nothing reads from the check on");
        }
        Instruction get = body.get(at + 1 + copy), call = body.get(at + 2 + copy), result = body.get(at + 3 + copy), cast = body.get(at + 4 + copy);
        requireFeature(get.getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) get).getRegisterB() == low
                && reference(get).equals(site.action().toString()), "the hook" + where + " doesn't read the override's own action, " + site.action());
        int free = registerA(get);
        requireFeature(free != held && free != low && free < locals && free <= 15 && old.readsFrom(guard, free).isEmpty(),
                "the hook" + where + " clobbers v" + free + ", which isn't a local nothing reads from the check on");
        requireFeature(isStaticInvoke(call.getOpcode()) && reference(call).equals(COPY_LONG_PRESS) && Arrays.equals(invokeRegisters(call), new int[]{low, free}),
                "the hook" + where + " doesn't pass " + COPY_LONG_PRESS + " the override and then its action, v" + low + " and v" + free);
        requireFeature(result.getOpcode() == Opcode.MOVE_RESULT_OBJECT && registerA(result) == held,
                "the hook" + where + " doesn't take longPress's answer back into the override's register, v" + held);
        requireFeature(cast.getOpcode() == Opcode.CHECK_CAST && registerA(cast) == held && reference(cast).equals(site.action().getDefiningClass()),
                "the hook" + where + " doesn't cast longPress's answer back to the override's type, " + site.action().getDefiningClass());
        return 5 + copy;
    }

    /**
     * Every long press override check in the clean post row lambdas, found the way the patch finds
     * them: an if-nez or if-eqz on a register, and on its not-null side, within four instructions, a
     * read of that register's Function0 field, of a type the lambda keeps a field of, tested at most
     * one other test later. 451 reads the override just before the check and its action where the
     * check jumps. 452 reads the override earlier, falls into the action and tests a boolean of the
     * override's first. 458 copies the action before its test, and an override held above v15 goes
     * through the hook's copy in a low local. There has to be at least one, they all read the same
     * action, each check is reached only by falling into it, and what it tests can only be the
     * lambda's own override, of the action's type.
     */
    private static List<CopyTextSite> featureCopyTextSites(Map<String, List<Method>> clean) {
        List<CopyTextSite> sites = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null || !holdsNote(m, POST_ROW_NOTE)) continue;
            FeatureFlow flow = new FeatureFlow(m);
            List<Instruction> body = flow.layout.instructions;
            for (int guard = 0; guard < body.size(); guard++) {
                FieldReference action = featureCopyTextAction(flow, guard);
                if (action == null) continue;
                List<Integer> into = new ArrayList<>();
                for (int n = 0; n < body.size(); n++) if (flow.normal.get(n).contains(guard) || flow.exceptional.get(n).contains(guard)) into.add(n);
                requireFeature(into.equals(List.of(guard - 1)), featureSig(m) + " reaches its override check at " + guard + " from " + into
                        + ", not only by falling in from " + (guard - 1));
                int register = registerA(body.get(guard));
                int[] source = featureSource(flow, guard, register);
                int read = source == null ? -1 : source[0];
                requireFeature(read >= 0 && body.get(read).getOpcode() == Opcode.IGET_OBJECT
                        && ((FieldReference) ((ReferenceInstruction) body.get(read)).getReference()).getDefiningClass().equals(m.getDefiningClass()),
                        "the override check at " + guard + " in " + featureSig(m) + " doesn't read only the lambda's own override");
                requireFeature(featureReadsOwnAs(m, body, read, action.getDefiningClass()), "the override check at " + guard + " in " + featureSig(m)
                        + " reads " + action + " from another type than the override it read at " + read);
                sites.add(new CopyTextSite(m, read, guard, register, action));
            }
        }
        requireFeature(!sites.isEmpty(), "no post row lambda reads and checks a long press override");
        Set<String> actions = new TreeSet<>();
        for (CopyTextSite site : sites) actions.add(site.action().toString());
        requireFeature(actions.size() == 1, "the post row's override checks read different actions, " + actions);
        return sites;
    }

    /**
     * The override's own long press when [guard] in [flow]'s lambda is the row's null check of an
     * override of its own: an if-nez or if-eqz on a register, and on its not-null side, within four
     * instructions, a read of that register's Function0 field, of a type the lambda keeps a field
     * of, tested within three instructions, past nothing but other tests and copies of it (458
     * copies it before its test), and read again past that test. Null for anything else.
     */
    private static FieldReference featureCopyTextAction(FeatureFlow flow, int guard) {
        List<Instruction> body = flow.layout.instructions;
        Instruction check = body.get(guard);
        if (check.getOpcode() != Opcode.IF_NEZ && check.getOpcode() != Opcode.IF_EQZ) return null;
        int register = registerA(check), held;
        if (check.getOpcode() == Opcode.IF_NEZ) {
            List<Integer> jumps = flow.normal.get(guard).stream().filter(n -> n != guard + 1).toList();
            if (jumps.size() != 1) return null;
            held = jumps.get(0);
        } else {
            held = guard + 1;
        }
        for (int at = held; at < Math.min(held + 4, body.size()); at++) {
            Instruction i = body.get(at);
            if (i.getOpcode() != Opcode.IGET_OBJECT) continue;
            FieldReference action = (FieldReference) ((ReferenceInstruction) i).getReference();
            int got = ((TwoRegisterInstruction) i).getRegisterA();
            if (((TwoRegisterInstruction) i).getRegisterB() != register || !action.getType().equals(FUNCTION0)) continue;
            if (!featureOwnsFieldOf(flow.method, action.getDefiningClass())) return null;
            int tested = -1;
            for (int n = at + 1; n < Math.min(at + 4, body.size()) && tested < 0; n++) {
                if (body.get(n) instanceof OneRegisterInstruction one && one.getRegisterA() == got) tested = n;
            }
            if (tested < 0) return null;
            // 458 copies the long press into another register first, ahead of a test of the override's flag.
            for (int n = at + 1; n < tested; n++) {
                Opcode between = body.get(n).getOpcode();
                boolean copies = (between == Opcode.MOVE_OBJECT || between == Opcode.MOVE_OBJECT_FROM16 || between == Opcode.MOVE_OBJECT_16)
                        && ((TwoRegisterInstruction) body.get(n)).getRegisterB() == got;
                if (between != Opcode.IF_NEZ && between != Opcode.IF_EQZ && !copies) return null;
            }
            Opcode test = body.get(tested).getOpcode();
            if (test != Opcode.IF_NEZ && test != Opcode.IF_EQZ) return null;
            // The long press is used past its test. 457's text lambda also null-tests the
            // override's other action, to decide whether to show the post, and drops it right after.
            int value = got;
            return flow.normal.get(tested).stream().anyMatch(n -> !flow.readsFrom(n, value).isEmpty()) ? action : null;
        }
        return null;
    }

    /** Whether [m] reads a field of its own class as [type] anywhere. */
    private static boolean featureOwnsFieldOf(Method m, String type) {
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) if (featureReadsOwnAs(m, body, at, type)) return true;
        return false;
    }

    /**
     * Whether [at] of [m]'s [body] reads a field of [m]'s own class as [type]: a field of that type,
     * or, as 455's merged lambdas keep their captures, an Object field cast to it right away.
     */
    private static boolean featureReadsOwnAs(Method m, List<Instruction> body, int at, String type) {
        Instruction read = body.get(at);
        if (read.getOpcode() != Opcode.IGET_OBJECT || !(((ReferenceInstruction) read).getReference() instanceof FieldReference f)
                || !f.getDefiningClass().equals(m.getDefiningClass())) return false;
        if (f.getType().equals(type)) return true;
        return f.getType().equals("Ljava/lang/Object;") && at + 1 < body.size() && body.get(at + 1).getOpcode() == Opcode.CHECK_CAST
                && registerA(body.get(at + 1)) == registerA(read) && reference(body.get(at + 1)).equals(type);
    }

    /**
     * PostText, the one host method holding the selection note, and the parameter its selection
     * check reads: the first if-eqz after the note has to test one boolean parameter as it came in,
     * directly or through narrow copies, on every path but those where Compose writes the 0 or 1 a
     * caller that leaves it out gets, so a hook first thing decides what it reads. 451 copies the
     * parameter into a local and fills that local with 0 in code at the end that jumps back.
     */
    private static CopyTextSelection featureCopyTextSelection(Map<String, List<Method>> clean) {
        Method stock = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && m.getImplementation() != null && holdsNote(m, SELECTION_NOTE),
                "PostText, the method holding the selection note,");
        FeatureFlow flow = new FeatureFlow(stock);
        List<Instruction> body = flow.layout.instructions;
        int note = 0;
        while (noteAt(body, note) == null || !noteAt(body, note).startsWith(SELECTION_NOTE)) note++;
        int check = note + 1;
        while (check < body.size() && body.get(check).getOpcode() != Opcode.IF_EQZ) check++;
        requireFeature(check < body.size(), featureSig(stock) + " checks nothing after its selection note");
        // The registers that arrive at the check as they came in, read directly or through narrow copies.
        int read = registerA(body.get(check));
        Set<Integer> sources = new TreeSet<>();
        for (int write : flow.reaching(check, read)) {
            Opcode op = write < 0 ? null : body.get(write).getOpcode();
            int[] origin = write < 0 ? new int[]{-1, read} : op == Opcode.MOVE || op == Opcode.MOVE_FROM16 || op == Opcode.MOVE_16
                    ? flow.origin(write, ((TwoRegisterInstruction) body.get(write)).getRegisterB()) : null;
            if (origin != null && origin[0] == -1) sources.add(origin[1]);
        }
        List<? extends CharSequence> params = stock.getParameterTypes();
        int parameter = -1, register = stock.getImplementation().getRegisterCount() - params.stream().mapToInt(DexDiff::slots).sum();
        for (int p = 0; p < params.size(); p++) {
            if (sources.size() == 1 && register == sources.iterator().next()) parameter = p;
            register += slots(params.get(p));
        }
        requireFeature(parameter >= 0 && params.get(parameter).toString().equals("Z") && flow.booleanOnEveryPath(check, read, sources.iterator().next()),
                "the selection check at " + check + " in " + featureSig(stock) + " doesn't read one boolean parameter as it came in on every path");
        return new CopyTextSelection(stock, parameter, sources.iterator().next());
    }

    /** Left out with the settings patch, Copy text makes no call and leaves the post row lambdas and PostText as Threads wrote them. */
    private static void featureOmittedCopyText(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        try {
            featureHostCalls(patched, COPY_LONG_PRESS, Map.of());
            featureHostCalls(patched, COPY_SELECTION, Map.of());
            featurePreserveTargets(clean, patched, m -> !m.getDefiningClass().startsWith(OWN)
                    && (holdsNote(m, POST_ROW_NOTE) || holdsNote(m, SELECTION_NOTE)));
        } catch (IllegalArgumentException | ClassCastException | IndexOutOfBoundsException ex) {
            throw new IllegalArgumentException("Copy text: " + ex.getMessage(), ex);
        }
    }

    /**
     * showRow as the settings patch writes it: straight-line copies, casts, the modifier's static
     * read and zeros into one call to Threads' Accounts Center row, then return-void. Each argument
     * is read back to what it holds: the composer cast to the row's composer type, the modifier, the
     * title, the subtitle, the click cast to Function0, the icon, and zero for the changed and
     * defaults words and the badge.
     */
    private static void featureShowRow(Method stub, SettingsRowSites sites) {
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty(), SHOW_ROW + " isn't a static method with an unprotected body");
        List<Instruction> body = instructions(stub);
        // The arguments sit at the top of the frame: the composer, the click, the title, the subtitle and the icon.
        int first = stub.getImplementation().getRegisterCount() - 5;
        Map<Integer, String> held = new HashMap<>();
        for (int p = 0; p < 5; p++) held.put(first + p, "p" + p);
        List<String> passed = null;
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            switch (i.getOpcode()) {
                case MOVE: case MOVE_FROM16: case MOVE_16: case MOVE_OBJECT: case MOVE_OBJECT_FROM16: case MOVE_OBJECT_16:
                    held.put(registerA(i), held.get(((TwoRegisterInstruction) i).getRegisterB()));
                    break;
                case CHECK_CAST:
                    held.put(registerA(i), held.get(registerA(i)) + " as " + reference(i));
                    break;
                case SGET_OBJECT:
                    held.put(registerA(i), reference(i));
                    break;
                case CONST_4: case CONST_16:
                    held.put(registerA(i), String.valueOf(((WideLiteralInstruction) i).getWideLiteral()));
                    break;
                case INVOKE_STATIC: case INVOKE_STATIC_RANGE:
                    requireFeature(passed == null && reference(i).equals(featureSig(sites.accounts())),
                            SHOW_ROW + " calls " + reference(i) + ", not Threads' Accounts Center row once");
                    passed = new ArrayList<>();
                    for (int register : invokeRegisters(i)) passed.add(held.get(register));
                    break;
                case RETURN_VOID:
                    requireFeature(passed != null && k == body.size() - 1, SHOW_ROW + " returns before it calls Threads' Accounts Center row");
                    break;
                default:
                    throw new IllegalArgumentException(SHOW_ROW + " runs " + i.getOpcode().name + ", which the settings patch doesn't write");
            }
        }
        requireFeature(passed != null && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_VOID,
                SHOW_ROW + " doesn't return right after its call");
        List<String> expected = List.of("p0 as " + sites.accounts().getParameterTypes().get(0), sites.modifier(), "p2", "p3",
                "p1 as " + FUNCTION0, "p4", "0", "0", "0");
        requireFeature(expected.equals(passed), SHOW_ROW + " passes Threads' Accounts Center row " + passed + ", not " + expected);
    }

    /**
     * Where the row goes, read the way the settings patch reads it and never by obfuscated name.
     * Threads' settings row and its Accounts Center row are the one method holding each one's note,
     * taking (composer, modifier, Integer, Function0, four ints, boolean) and (composer, modifier,
     * two Strings, Function0, three ints, boolean). The list is the one method holding the list note
     * that switches and calls the settings row. It switches on the ordinal of an entry enum whose
     * static initializer names MORE, and that case starts its group on the composer once and runs
     * straight to a goto, reached by no branch, onto a run that calls the settings row with that
     * composer copied in and a modifier read from a static field. 458's ARMv7 build has the case read
     * the modifier and call a shortened overload of the row itself, and the hook goes before that call.
     */
    private static SettingsRowSites featureSettingsRowSites(Map<String, List<Method>> clean) {
        Method row = featureTarget(clean, m -> holdsNote(m, SETTINGS_ROW_NOTE), "Threads' settings row");
        Method accounts = featureTarget(clean, m -> holdsNote(m, ACCOUNTS_ROW_NOTE), "Threads' Accounts Center row");
        List<String> params = row.getParameterTypes().stream().map(CharSequence::toString).toList();
        requireFeature(AccessFlags.STATIC.isSet(row.getAccessFlags()) && row.getReturnType().equals("V") && params.size() == 9
                && params.get(2).equals("Ljava/lang/Integer;") && params.get(3).equals(FUNCTION0)
                && params.subList(4, 8).stream().allMatch("I"::equals) && params.get(8).equals("Z"),
                "Threads' settings row has changed shape: " + featureSig(row));
        requireFeature(AccessFlags.STATIC.isSet(accounts.getAccessFlags()) && accounts.getReturnType().equals("V")
                && accounts.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of(params.get(0), params.get(1),
                        "Ljava/lang/String;", "Ljava/lang/String;", FUNCTION0, "I", "I", "I", "Z")),
                "Threads' Accounts Center row has changed shape: " + featureSig(accounts));
        String rowSig = featureSig(row);
        Method list = featureTarget(clean, m -> holdsNote(m, SETTINGS_LIST_NOTE) && !callSites(instructions(m), rowSig).isEmpty()
                && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.PACKED_SWITCH), "Threads' settings list");
        FeatureFlow flow = new FeatureFlow(list);
        List<Instruction> body = flow.layout.instructions;
        int switchAt = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.PACKED_SWITCH).toList(), "Threads' settings list's packed switch");

        // The switch reads an enum's ordinal straight from ordinal(), called on a value cast to the entry enum.
        int ordinalAt = featureLastWrite(body, switchAt, registerA(body.get(switchAt)));
        requireFeature(ordinalAt >= 1 && body.get(ordinalAt).getOpcode() == Opcode.MOVE_RESULT
                && body.get(ordinalAt - 1) instanceof FiveRegisterInstruction && reference(body.get(ordinalAt - 1)).endsWith("->ordinal()I"),
                "Threads' settings list doesn't switch on an enum's ordinal");
        int castAt = featureLastWrite(body, ordinalAt - 1, invokeRegisters(body.get(ordinalAt - 1))[0]);
        requireFeature(castAt >= 0 && body.get(castAt).getOpcode() == Opcode.CHECK_CAST, "Threads' settings list switches on an ordinal of no known type");
        String entries = reference(body.get(castAt));
        int ordinal = featureEnumOrdinal(clean, entries, MORE_ENTRY);

        int switchAddress = flow.layout.addresses.get(switchAt);
        Instruction payload = flow.layout.byAddress.get(switchAddress + ((OffsetInstruction) body.get(switchAt)).getCodeOffset());
        requireFeature(payload instanceof SwitchPayload, "Threads' settings list's switch has no payload");
        SwitchElement more = featureOne(((SwitchPayload) payload).getSwitchElements().stream().filter(e -> e.getKey() == ordinal).map(e -> (SwitchElement) e).toList(),
                "Threads' settings list's case for " + MORE_ENTRY);
        int caseAt = flow.layout.addresses.indexOf(switchAddress + more.getOffset());
        requireFeature(caseAt >= 0, "Threads' settings list's " + MORE_ENTRY + " case lands between instructions");
        int gotoAt = caseAt;
        while (gotoAt < body.size() && !(body.get(gotoAt) instanceof OffsetInstruction) && body.get(gotoAt).getOpcode().canContinue()) gotoAt++;
        requireFeature(gotoAt < body.size() && body.get(gotoAt).getOpcode().name.startsWith("goto"),
                "Threads' " + MORE_ENTRY + " case doesn't end in a goto to the settings row");
        for (int n = 0; n < body.size(); n++) {
            if (n >= caseAt && n < gotoAt) continue;
            List<Integer> next = new ArrayList<>(flow.normal.get(n));
            next.addAll(flow.exceptional.get(n));
            for (int target : next) requireFeature(target <= caseAt || target > gotoAt,
                    "Threads' settings list branches into its " + MORE_ENTRY + " case, from instruction " + n);
        }
        // 458's ARMv7 build draws the case's row with a shortened overload of the row, called from the
        // case itself, which copies its five parameters into the row's call beside literals. The hook
        // goes in front of that call there.
        List<Integer> shortened = new ArrayList<>();
        for (int k = caseAt; k < gotoAt; k++) {
            if (isStaticInvoke(body.get(k).getOpcode()) && reference(body.get(k)).startsWith(row.getDefiningClass() + "->")
                    && !reference(body.get(k)).equals(rowSig)) shortened.add(k);
        }
        requireFeature(shortened.size() <= 1, "Threads' " + MORE_ENTRY + " case calls " + shortened.size() + " other methods of the settings row's class");
        int shortAt = shortened.isEmpty() ? -1 : shortened.get(0);
        int hookAt = shortAt < 0 ? gotoAt : shortAt;
        List<Integer> path = new ArrayList<>();
        int[] arguments;
        if (shortAt < 0) {
            int tailAt = flow.layout.addresses.indexOf(flow.layout.addresses.get(gotoAt) + ((OffsetInstruction) body.get(gotoAt)).getCodeOffset());
            requireFeature(tailAt >= 0, "Threads' " + MORE_ENTRY + " case's goto lands between instructions");
            int callAt = tailAt;
            while (callAt < body.size() && !(body.get(callAt) instanceof OffsetInstruction) && body.get(callAt).getOpcode().canContinue()
                    && !reference(body.get(callAt)).equals(rowSig)) callAt++;
            requireFeature(callAt < body.size() && isStaticInvoke(body.get(callAt).getOpcode()) && reference(body.get(callAt)).equals(rowSig),
                    "Threads' " + MORE_ENTRY + " case reaches something other than the settings row first");
            for (int k = caseAt; k < gotoAt; k++) path.add(k);
            for (int k = tailAt; k < callAt; k++) path.add(k);
            arguments = invokeRegisters(body.get(callAt));
        } else {
            featureShortenedRow(clean, row, reference(body.get(shortAt)));
            for (int k = caseAt; k < shortAt; k++) path.add(k);
            // Only the composer and the modifier are read below, and the overload takes both first.
            arguments = invokeRegisters(body.get(shortAt));
        }

        // The composer: the one call the case makes on the composer's type, starting its group, and
        // nothing writes it again before the hook reads it.
        String composerType = params.get(0);
        int startAt = featureOne(java.util.stream.IntStream.range(caseAt, gotoAt).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.INVOKE_INTERFACE && reference(body.get(k)).startsWith(composerType + "->")).toList(),
                "the " + MORE_ENTRY + " case's call on its composer");
        requireFeature(startAt < hookAt, "Threads' " + MORE_ENTRY + " case draws its row before it starts its group");
        int composer = invokeRegisters(body.get(startAt))[0];
        requireFeature(featureLastWrite(body, hookAt, composer) < startAt, "Threads' " + MORE_ENTRY + " case overwrites its composer, v" + composer);

        // The row's composer is copied from that register, and its modifier comes, through copies,
        // from a static field the shared run reads (or the case itself, where it calls the overload).
        if (arguments[0] == composer) {
            // Up to 455 the shared run copies the composer into the call's first register; 456 keeps it there the whole way.
            requireFeature(featureLastWrite(body, path, path.size(), composer) < startAt - caseAt,
                    "Threads' " + MORE_ENTRY + " case overwrites its composer, v" + composer + ", before the settings row");
        } else {
            int copy = featureLastWrite(body, path, path.size(), arguments[0]);
            requireFeature(copy >= 0 && body.get(path.get(copy)).getOpcode().name.startsWith("move-object")
                    && ((TwoRegisterInstruction) body.get(path.get(copy))).getRegisterB() == composer,
                    "Threads' settings row isn't passed the composer the " + MORE_ENTRY + " case starts its group on");
        }
        int at = path.size(), register = arguments[1];
        Instruction modifier;
        while (true) {
            at = featureLastWrite(body, path, at, register);
            requireFeature(at >= 0, "Threads' " + MORE_ENTRY + " case doesn't set the settings row's modifier");
            modifier = body.get(path.get(at));
            if (!ROW_ARGUMENT_MOVES.contains(modifier.getOpcode())) break;
            register = ((TwoRegisterInstruction) modifier).getRegisterB();
        }
        requireFeature(modifier.getOpcode() == Opcode.SGET_OBJECT && (shortAt >= 0 || at >= gotoAt - caseAt),
                "Threads' settings row isn't passed a modifier from a static field the shared run reads");
        return new SettingsRowSites(list, hookAt, composer, row, accounts, reference(modifier));
    }

    /**
     * Refuses [signature] unless it is a shortened overload of the settings row [row]: a static void
     * method of the row's class taking the composer, the modifier, the click, the label and the icon,
     * whose body copies them into one range call of the row as its arguments 0, 1, 3, 4 and 5, with
     * literals for the Integer, the changed and defaults words and the badge, then returns.
     */
    private static void featureShortenedRow(Map<String, List<Method>> clean, Method row, String signature) {
        Method overload = featureMethod(clean, signature);
        List<String> params = row.getParameterTypes().stream().map(CharSequence::toString).toList();
        requireFeature(AccessFlags.STATIC.isSet(overload.getAccessFlags()) && overload.getReturnType().equals("V")
                && overload.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of(params.get(0), params.get(1), FUNCTION0, "I", "I")),
                "Threads' " + MORE_ENTRY + " case calls " + signature + ", which isn't a shortened settings row");
        List<Instruction> body = instructions(overload).stream().filter(i -> i.getOpcode() != Opcode.NOP).toList();
        int callAt = body.size() - 2;
        requireFeature(callAt >= 0 && body.get(callAt + 1).getOpcode() == Opcode.RETURN_VOID
                && body.get(callAt).getOpcode() == Opcode.INVOKE_STATIC_RANGE && reference(body.get(callAt)).equals(featureSig(row))
                && body.subList(0, callAt).stream().allMatch(i -> !(i instanceof OffsetInstruction) && i.getOpcode().canContinue()
                        && !(i instanceof ReferenceInstruction r && r.getReference() instanceof MethodReference)),
                signature + " doesn't just call the settings row");
        int[] passed = invokeRegisters(body.get(callAt));
        int first = overload.getImplementation().getRegisterCount() - 5;
        int[] fromParameter = {0, 1, -1, 2, 3, 4, -1, -1, -1};
        for (int argument = 0; argument < passed.length; argument++) {
            int register = passed[argument], before = callAt, at;
            while ((at = featureLastWrite(body, before, register)) >= 0 && ROW_ARGUMENT_MOVES.contains(body.get(at).getOpcode())) {
                register = ((TwoRegisterInstruction) body.get(at)).getRegisterB();
                before = at;
            }
            if (fromParameter[argument] >= 0) {
                requireFeature(at < 0 && register == first + fromParameter[argument],
                        signature + " doesn't hand the settings row its parameter " + fromParameter[argument] + " as argument " + argument);
            } else {
                requireFeature(at >= 0 && body.get(at) instanceof NarrowLiteralInstruction && body.get(at).getOpcode().name.startsWith("const"),
                        signature + " passes the settings row's argument " + argument + " from no literal");
            }
        }
    }

    /** The narrow and object copies the settings row's arguments are followed back through. */
    private static final Set<Opcode> ROW_ARGUMENT_MOVES = Set.of(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    /** The index of the last instruction before [before] in [body] that writes [register], or -1. */
    private static int featureLastWrite(List<Instruction> body, int before, int register) {
        for (int k = before - 1; k >= 0; k--) if (featureWrites(body.get(k), register)) return k;
        return -1;
    }

    /** The last position before [end] in [path], a run of [body]'s indices, whose instruction writes [register], or -1. */
    private static int featureLastWrite(List<Instruction> body, List<Integer> path, int end, int register) {
        for (int n = end - 1; n >= 0; n--) if (featureWrites(body.get(path.get(n)), register)) return n;
        return -1;
    }

    /** Whether [i] writes [register], as its destination or the upper half of a wide one. */
    private static boolean featureWrites(Instruction i, int register) {
        return i.getOpcode().setsRegister() && i instanceof OneRegisterInstruction
                && (registerA(i) == register || i.getOpcode().setsWideRegister() && registerA(i) + 1 == register);
    }

    /** The ordinal [type]'s static initializer hands its constructor beside [name], as a string and an int literal. */
    private static int featureEnumOrdinal(Map<String, List<Method>> clean, String type, String name) {
        Map<Integer, String> strings = new HashMap<>();
        Map<Integer, Long> literals = new HashMap<>();
        List<Long> ordinals = new ArrayList<>();
        for (Instruction i : instructions(featureMethod(clean, type + "-><clinit>()V"))) {
            if (isPlainInvoke(i.getOpcode()) && reference(i).startsWith(type + "-><init>(Ljava/lang/String;I")) {
                List<Integer> registers = callRegisters(i);
                if (name.equals(strings.get(registers.get(1))) && literals.containsKey(registers.get(2))) ordinals.add(literals.get(registers.get(2)));
                continue;
            }
            if (!i.getOpcode().setsRegister() || !(i instanceof OneRegisterInstruction)) continue;
            strings.remove(registerA(i));
            literals.remove(registerA(i));
            Opcode opcode = i.getOpcode();
            if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
                strings.put(registerA(i), ((StringReference) ((ReferenceInstruction) i).getReference()).getString());
            } else if (opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST || opcode == Opcode.CONST_HIGH16) {
                literals.put(registerA(i), ((WideLiteralInstruction) i).getWideLiteral());
            }
        }
        return Math.toIntExact(featureOne(ordinals, type + "'s " + name + " constant"));
    }

    private static void featureFalseStub(Map<String, List<Method>> patched, String signature, boolean optional) {
        if (optional && !patched.containsKey(signature)) return;
        Method stub = featureMethod(patched, signature);
        List<Instruction> body = instructions(stub);
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && body.size() == 2 && body.get(0).getOpcode() == Opcode.CONST_4
                && ((WideLiteralInstruction) body.get(0)).getWideLiteral() == 0
                && body.get(1).getOpcode() == (stub.getReturnType().equals("Z") ? Opcode.RETURN : Opcode.RETURN_OBJECT)
                && ((OneRegisterInstruction) body.get(0)).getRegisterA() == ((OneRegisterInstruction) body.get(1)).getRegisterA()
                && stub.getImplementation().getTryBlocks().isEmpty(), "omitted feature has an active accessor: " + signature);
    }

    private static void featurePreserveTargets(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            java.util.function.Predicate<Method> predicate) {
        for (List<Method> definitions : clean.values()) for (Method stock : definitions) if (predicate.test(stock)) {
            Method actual = featureMethod(patched, featureSig(stock));
            if (stock.getImplementation() != null) featureBody(stock, actual, 0, Map.of(), "");
            else {
                featureDeclaration(stock, actual);
                requireFeature(actual.getImplementation() == null, "omitted feature altered " + featureSig(stock));
            }
        }
    }

    private static void featureOmittedSuggested(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        featureFalseStub(patched, ADS + "isSuggestedUserItem(Ljava/lang/Object;)Z", true);
        featureHostCalls(patched, ADS + "isSuggestedUserItem(Ljava/lang/Object;)Z", Map.of());
        featureOmittedSearchCarousel(clean, patched);
        featureOmittedProfileSuggestions(clean, patched);
        featureHostCalls(patched, RELATED_THREADS, Map.of());
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(patchedApk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses())
            for (Field field : cd.getFields()) requireFeature(!field.getName().equals(RECORDED_RAW), "omitted suggestion feature added a raw recording field: " + field);
        // Old targets without these kept anchors still get predicate/capture absence checks.
        boolean hasModel = clean.values().stream().flatMap(List::stream).anyMatch(m -> m.getName().equals("<init>") && holds(m, "XDTSuggestedUsers"));
        boolean hasParser = clean.values().stream().flatMap(List::stream).anyMatch(m -> m.getName().equals("unsafeParseFromJson") && holds(m, SUGGESTED_WIRE, KICKSTART_WIRE));
        if (!hasModel || !hasParser) return;
        String item = featureStockMedia(clean).getDefiningClass();
        Method kind = featureTarget(clean, m -> m.getDefiningClass().equals(item) && m.getParameterTypes().isEmpty()
                && m.getReturnType().startsWith("L") && holds(m, "feedItemType"), "omitted feedItemType getter");
        Method constructor = featureTarget(clean, m -> m.getName().equals("<init>") && holds(m, "XDTSuggestedUsers"), "omitted raw suggestion constructor");
        String model = constructor.getDefiningClass();
        Method parser = featureTarget(clean, m -> m.getName().equals("unsafeParseFromJson") && m.getReturnType().equals("Ljava/lang/Object;")
                && m.getParameterTypes().size() == 1 && holds(m, SUGGESTED_WIRE, KICKSTART_WIRE), "omitted suggestion response parser");
        FeatureFlow root = new FeatureFlow(parser);
        int allocation = featureOne(java.util.stream.IntStream.range(0, root.layout.instructions.size()).boxed()
                .filter(n -> root.layout.instructions.get(n).getOpcode() == Opcode.NEW_INSTANCE && reference(root.layout.instructions.get(n)).equals(item)).toList(), "omitted feed-item allocation");
        ParsedFeatureValue value = root.parsed(SUGGESTED_WIRE, model);
        Set<FeatureUse> receivers = root.uses(allocation, -1);
        FieldReference slot = featureSlot(clean, root, value, item, model, receivers, allocation);
        MethodReference wrapper = featureWrapper(featureItemScopes(clean, root, receivers), slot, model);
        Set<String> owners = Set.of(item, kind.getReturnType(), model, parser.getDefiningClass(), value.parser(), wrapper.getDefiningClass());
        featurePreserveCards(featureClasses(cleanApk, owners), featureClasses(patchedApk, owners), patched, null, null);
    }

    /** Left out, Block background-return feed refresh makes no call and leaves the four methods it hooks as Threads wrote them. */
    private static void featureOmittedReturnRefresh(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        for (String callee : List.of(HOLD_HOT_START, RESET_TO_FEED, WARM_START, CACHED_POSTS)) featureHostCalls(patched, callee, Map.of());
        Set<String> hooked = new HashSet<>();
        for (ReturnSite site : featureReturnSites(clean).values()) hooked.add(featureSig(site.stock));
        hooked.add(featureSig(featureHotStartStore(clean).method()));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
    }

    /**
     * Left out, Disable video autoplay makes no call and leaves PostVideo, its effect, the viewer
     * and the feed posts, Instagram posts, trend previews and ad cards that call it, and the
     * prefetch skip test with the data saver check and the methods around it, as Threads wrote them.
     */
    private static void featureOmittedVideoAutoplay(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, HOLD_VIDEO, Map.of());
        featureHostCalls(patched, SKIP_PREFETCH, Map.of());
        VideoSites sites = featureVideoSites(clean);
        PrefetchSites prefetch = featurePrefetchSites(clean);
        Set<String> hooked = new HashSet<>(List.of(featureSig(sites.postVideo()), featureSig(sites.effect()), featureSig(prefetch.skip())));
        hooked.add(featureSig(prefetch.dispatcher()));
        for (Method kept : prefetch.savers()) hooked.add(featureSig(kept));
        for (Method kept : prefetch.others()) hooked.add(featureSig(kept));
        for (Method forwarder : sites.forwarders()) hooked.add(featureSig(forwarder));
        for (Method caller : sites.calls().keySet()) hooked.add(featureSig(caller));
        for (Method viewer : sites.viewers()) hooked.add(featureSig(viewer));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
    }

    /** Left out, Pure black dark mode makes no call and leaves the theme, its color helpers and the schemes' initializer as Threads wrote them. */
    private static void featureOmittedPureBlack(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, PURE_ARGB, Map.of());
        featureHostCalls(patched, PURE_COLOR, Map.of());
        PureBlackSites sites = featurePureBlackSites(clean);
        Set<String> hooked = new HashSet<>(List.of(featureSig(sites.initializer())));
        for (Method builder : sites.builders().keySet()) hooked.add(featureSig(builder));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
    }

    /**
     * Left out, the settings row makes no call, leaves Threads' settings list and both its rows as
     * Threads wrote them, and leaves showRow, when the extension has it, the empty stub it ships as.
     * Copy text, which comes only with the settings patch, is left out along with it.
     */
    private static void featureOmittedSettingsRow(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, ADD_ROW, Map.of());
        SettingsRowSites sites = featureSettingsRowSites(clean);
        Set<String> hooked = new HashSet<>(List.of(featureSig(sites.list()), featureSig(sites.row()), featureSig(sites.accounts())));
        featurePreserveTargets(clean, patched, m -> hooked.contains(featureSig(m)));
        if (patched.containsKey(SHOW_ROW)) requireFeature(instructions(featureMethod(patched, SHOW_ROW)).stream().map(Instruction::getOpcode)
                .toList().equals(List.of(Opcode.RETURN_VOID)), "omitted settings row wrote " + SHOW_ROW);
        featureOmittedCopyText(clean, patched);
    }

    /**
     * Where Save photos and videos hooks, read off the post menu's Copy link row in the clean build:
     * the menu lambda, the index of its Copy link row call and the lambda's own register, the
     * composer's type, the row and the calls and literals that build its arguments, the menu's post,
     * activity and controller fields, and the call Copy link's click closes the menu with.
     */
    private record SaveMediaSites(Method menu, int rowAt, int self, String composerType, MethodReference row, FieldReference base,
            MethodReference role, int roleArgument, MethodReference clickModifier, int enabled, MethodReference style,
            MethodReference icon, List<Integer> iconArguments, FieldReference media, FieldReference activity,
            FieldReference controller, MethodReference dismiss) {}

    /**
     * One InstagramMedia bridge: its name, the type it casts its argument to, and the getter it
     * calls, by invoke-virtual or invoke-interface, or null; or [reads], the field reads that leave
     * its answer in its argument's register, in order, when it may answer that way instead.
     */
    private record SaveBridge(String name, String receiver, Opcode call, String getter, List<String> reads) {
        SaveBridge(String name, String receiver, Opcode call, String getter) {
            this(name, receiver, call, getter, List.of());
        }
    }

    private static final Set<Opcode> SAVE_OBJECT_MOVES = Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);
    private static final Set<Opcode> SAVE_EXITS = Set.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW);

    /**
     * Save photos and videos. Copy link's own path in the post menu gets a copy of its row call,
     * then SaveMediaRow.add with the lambda and its composer, then a goto past the original call,
     * which every branch to it still reaches; nothing else in the menu changes, and it's the one
     * host method that calls add. showRow draws Threads' row the way Copy link's is drawn, each
     * argument read back to the calls and literals the patch found; media, activity and dismiss read
     * the menu's post, activity and controller fields and close it with Copy link's call; the click
     * is a kotlin Function0; and every static method on InstagramMedia is a bridge the patch
     * wrote, casting its argument to the model and returning what the getter the patch found answers.
     */
    private static void featureSaveMedia(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        Map<String, List<ClassDef>> classes = featureClassIndex(cleanApk);
        SaveMediaSites sites = featureSaveMediaSites(clean, classes);
        List<SaveBridge> bridges = featureSaveBridges(classes);
        Instruction rowCall = instructions(sites.menu()).get(sites.rowAt());
        FeatureInsert hook = (body, at) -> {
            requireFeature(at < body.size() && featureInstruction(body.get(at)).equals(featureInstruction(rowCall)),
                    "Copy link's own path doesn't draw a copy of its row call, " + featureInstruction(rowCall) + ", at instruction " + at);
            requireFeature(at + 1 < body.size() && isStaticInvoke(body.get(at + 1).getOpcode()) && reference(body.get(at + 1)).equals(ADD_SAVE_ROW),
                    "missing " + ADD_SAVE_ROW + " at instruction " + (at + 1) + ", after the copy of Copy link's row call");
            int[] passed = invokeRegisters(body.get(at + 1));
            requireFeature(Arrays.equals(passed, new int[]{sites.self(), sites.self() + 1}),
                    ADD_SAVE_ROW + " at instruction " + (at + 1) + " passes " + Arrays.toString(passed)
                            + ", not the menu and its composer, v" + sites.self() + " and v" + (sites.self() + 1));
            // The goto lands right past the original call, where Copy link's row call goes on to.
            requireFeature(at + 3 < body.size() && body.get(at + 2).getOpcode().name.startsWith("goto")
                    && ((OffsetInstruction) body.get(at + 2)).getCodeOffset() == body.get(at + 2).getCodeUnits() + body.get(at + 3).getCodeUnits(),
                    "the Save hook doesn't go from instruction " + (at + 2) + " to where Copy link's row call goes, past the original call");
            return 3;
        };
        featureBody(sites.menu(), featureMethod(patched, featureSig(sites.menu())), 0, Map.of(), ADD_SAVE_ROW, null, Map.of(sites.rowAt(), hook));
        featureHostCalls(patched, ADD_SAVE_ROW, Map.of(featureSig(sites.menu()), 1));
        featureSaveShowRow(featureMethod(patched, SAVE_SHOW_ROW), sites);
        String menuType = sites.menu().getDefiningClass();
        featureSaveReader(featureMethod(patched, SAVE_MEDIA_OF), menuType, sites.media(), "the menu's post");
        featureSaveReader(featureMethod(patched, SAVE_ACTIVITY_OF), menuType, sites.activity(), "the menu's activity");
        featureSaveDismiss(featureMethod(patched, SAVE_DISMISS), sites);
        List<ClassDef> clicks = featureClassIndex(patchedApk).getOrDefault(SAVE_CLICK, List.of());
        ClassDef click = featureOne(clicks, SAVE_CLICK);
        requireFeature(click.getInterfaces().equals(List.of(FUNCTION0)),
                SAVE_CLICK + " implements " + click.getInterfaces() + ", not " + FUNCTION0 + ", so Threads' row can't take it");
        Method invoke = featureMethod(patched, SAVE_CLICK + "->invoke()Ljava/lang/Object;");
        requireFeature(AccessFlags.PUBLIC.isSet(invoke.getAccessFlags()) && !AccessFlags.STATIC.isSet(invoke.getAccessFlags()),
                SAVE_CLICK + "'s invoke() isn't a public instance method");
        Set<String> written = new TreeSet<>();
        for (SaveBridge bridge : bridges) written.add(featureSaveBridge(patched, bridge));
        for (String stub : featureSaveBridgeSigs(patched)) requireFeature(written.contains(stub),
                stub + " isn't one of the bridges the Save patch writes, so it would still answer as its stub does");
        System.out.println("[diff] threads-feature saveMedia: Copy link's row at " + sites.rowAt() + " of " + featureSig(sites.menu())
                + ", closed by " + featureSig(sites.dismiss()));
    }

    /** Every class in [apk] by type, keeping duplicates so a lookup can refuse them. */
    private static Map<String, List<ClassDef>> featureClassIndex(File apk) throws Exception {
        Map<String, List<ClassDef>> classes = new HashMap<>();
        MultiDexContainer<? extends DexFile> dex = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        for (String entry : dex.getDexEntryNames()) for (ClassDef cd : dex.getEntry(entry).getDexFile().getClasses())
            classes.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(cd);
        return classes;
    }

    private static ClassDef featureSaveClass(Map<String, List<ClassDef>> classes, String type) {
        List<ClassDef> found = classes.getOrDefault(type, List.of());
        requireFeature(found.size() == 1, "expected one definition of " + type + ", found " + found.size());
        return found.get(0);
    }

    private static MethodReference callee(Instruction i) {
        return (MethodReference) ((ReferenceInstruction) i).getReference();
    }

    private static List<String> featureParams(MethodReference m) {
        List<String> params = new ArrayList<>();
        for (CharSequence type : m.getParameterTypes()) params.add(type.toString());
        return params;
    }

    /** The index of the instruction at [address] in [layout], refusing an address between two. */
    private static int featureSaveIndex(Layout layout, int address) {
        int index = layout.addresses.indexOf(address);
        requireFeature(index >= 0, "a branch lands between instructions");
        return index;
    }

    /** The post menu's Copy link item: the one class whose toString() says "CopyLinkAction". */
    private static String featureSaveCopyLink(Map<String, List<Method>> clean) {
        Set<String> owners = new TreeSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getName().equals("toString") && m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")
                    && holds(m, COPY_LINK)) owners.add(m.getDefiningClass());
        }
        return featureOne(new ArrayList<>(owners), "the post menu's Copy link item, the class whose toString says \"" + COPY_LINK + "\",");
    }

    /** The indices of [m]'s instance-of checks for [type]. */
    private static List<Integer> featureSaveChecks(Method m, String type) {
        List<Integer> checks = new ArrayList<>();
        List<Instruction> body = instructions(m);
        for (int n = 0; n < body.size(); n++) if (body.get(n).getOpcode() == Opcode.INSTANCE_OF && reference(body.get(n)).equals(type)) checks.add(n);
        return checks;
    }

    /**
     * Where the Save row goes, read the way the Save patch reads it and never by obfuscated name.
     * The menu is the one lambda holding the menu's note that checks for the Copy link item, which
     * it does once, skipping a case nothing outside branches into. That case makes one row call
     * taking (composer, modifier, style, icon, String), which Copy link's own path falls into and
     * nothing else in the case branches to. Its
     * composer is the lambda's composer parameter, cast; its modifier a click call on a static base,
     * a role built from a literal, a new click and literals, perhaps under up to three more
     * modifiers; its style built from the composer alone; and its icon from the composer, one of
     * Threads' drawables and literals. The click is a merged lambda over one object, whose case for
     * Copy link casts that object to the controller and closes the menu with one no-argument call
     * before a goto. The menu has one field each for the post, the activity and the controller, and
     * everything showRow and the readers use is public.
     */
    private static SaveMediaSites featureSaveMediaSites(Map<String, List<Method>> clean, Map<String, List<ClassDef>> classes) {
        String copyLink = featureSaveCopyLink(clean);
        Map<String, Method> menus = new TreeMap<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getImplementation() != null && holdsNote(m, MENU_NOTE) && !featureSaveChecks(m, copyLink).isEmpty()) menus.putIfAbsent(featureSig(m), m);
        }
        Method menu = featureOne(new ArrayList<>(menus.values()), "the post menu, the lambda holding \"" + MENU_NOTE + "\" that checks for Copy link,");
        FeatureFlow flow = new FeatureFlow(menu);
        List<Instruction> body = flow.layout.instructions;

        List<Integer> checks = featureSaveChecks(menu, copyLink);
        requireFeature(checks.size() == 1, "the post menu checks for Copy link " + checks.size() + " times, not once");
        int checkAt = checks.get(0);
        requireFeature(checkAt + 1 < body.size() && body.get(checkAt + 1).getOpcode() == Opcode.IF_EQZ
                && registerA(body.get(checkAt + 1)) == registerA(body.get(checkAt)),
                "the post menu doesn't skip its Copy link case when the item isn't Copy link");
        int skipAt = featureSaveIndex(flow.layout, flow.layout.addresses.get(checkAt + 1) + ((OffsetInstruction) body.get(checkAt + 1)).getCodeOffset());
        requireFeature(skipAt > checkAt + 2, "the post menu's Copy link case is empty");

        List<Integer> rows = new ArrayList<>();
        for (int at = checkAt + 2; at < skipAt; at++) {
            if (!isStaticInvoke(body.get(at).getOpcode())) continue;
            MethodReference call = callee(body.get(at));
            if (call.getReturnType().equals("V") && call.getParameterTypes().size() == 5
                    && call.getParameterTypes().get(4).toString().equals("Ljava/lang/String;")) rows.add(at);
        }
        requireFeature(rows.size() == 1, "the post menu's Copy link case makes " + rows.size() + " row calls, not one");
        int rowAt = rows.get(0);
        MethodReference row = callee(body.get(rowAt));
        List<String> rowParams = featureParams(row);
        String composerType = rowParams.get(0);
        int[] rowArgs = invokeRegisters(body.get(rowAt));

        // The copy goes in just before the call, where only Copy link's own path runs: that path
        // falls into the call from the instruction before it, and nothing outside the case branches
        // or throws into the case. Other items may still branch to the call itself, but nothing in
        // the case may: code inserted with labels leaves a branch, case or handler aimed at the call
        // landing on the original, past the copy, so only falling into it runs the Save row.
        requireFeature(rowAt - 1 >= checkAt + 2, "the post menu's Copy link case starts with its row call");
        requireFeature(rowAt + 1 < body.size(), "the post menu ends on Copy link's row call");
        requireFeature(flow.normal.get(rowAt - 1).contains(rowAt), "Copy link's own path doesn't fall into its row call");
        boolean entered = false;
        for (int from = 0; from < body.size() && !entered; from++) {
            boolean outside = from < checkAt + 1 || from >= rowAt;
            for (int to : flow.normal.get(from)) if (outside && to >= checkAt + 2 && to < rowAt) entered = true;
            for (int to : flow.guarded.get(from)) if (to >= checkAt + 2 && to < rowAt) entered = true;
        }
        requireFeature(!entered, "the post menu branches into its Copy link case");
        for (int from = checkAt + 1; from < rowAt; from++) {
            List<Integer> aimed = new ArrayList<>(flow.guarded.get(from));
            Instruction i = body.get(from);
            if (i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA) {
                int target = flow.layout.addresses.get(from) + ((OffsetInstruction) i).getCodeOffset();
                if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                    for (SwitchElement e : ((SwitchPayload) flow.layout.byAddress.get(target)).getSwitchElements())
                        aimed.add(featureSaveIndex(flow.layout, flow.layout.addresses.get(from) + e.getOffset()));
                } else aimed.add(featureSaveIndex(flow.layout, target));
            }
            requireFeature(!aimed.contains(rowAt), "the post menu's Copy link case branches from instruction " + from
                    + " straight to its row call at instruction " + rowAt + ", past where the Save row goes");
        }

        // The hook passes the lambda and its composer parameter, so neither may change, and the row's
        // composer has to be that parameter, cast.
        requireFeature(!AccessFlags.STATIC.isSet(menu.getAccessFlags()) && !menu.getParameterTypes().isEmpty()
                && kindOf(menu.getParameterTypes().get(0)) == 'L', "the post menu isn't a lambda taking its composer first");
        int self = featureThis(menu);
        for (Instruction i : body) requireFeature(!featureWrites(i, self) && !featureWrites(i, self + 1), "the post menu overwrites its own parameters");
        int composer = rowArgs[0];
        requireFeature(featureSaveComposer(flow, self, composerType, composer, featureSaveOnPath(flow, rowAt, composer), new HashSet<>()),
                "the post menu's Copy link row isn't passed the menu's composer parameter");

        // The modifier: Copy link's click call, perhaps under more modifiers of the same type.
        int clickAt = featureSaveProducer(body, featureSaveOnPath(flow, rowAt, rowArgs[1]), "Copy link's modifier");
        int hops = 0;
        while (!featureSaveIsClick(callee(body.get(clickAt)), rowParams.get(1))) {
            MethodReference hop = callee(body.get(clickAt));
            List<String> params = featureParams(hop);
            requireFeature(++hops <= 3 && !params.isEmpty() && params.get(0).equals(rowParams.get(1)) && hop.getReturnType().equals(rowParams.get(1)),
                    "Copy link's modifier isn't built by a click call: " + featureSig(hop));
            clickAt = featureSaveProducer(body, flow.reaching(clickAt, invokeRegisters(body.get(clickAt))[0]), "Copy link's modifier");
        }
        MethodReference clickModifier = callee(body.get(clickAt));
        int[] clickArgs = invokeRegisters(body.get(clickAt));
        Set<Integer> baseWrites = flow.reaching(clickAt, clickArgs[0]);
        requireFeature(baseWrites.size() == 1 && !baseWrites.contains(-1) && body.get(baseWrites.iterator().next()).getOpcode() == Opcode.SGET_OBJECT,
                "Copy link's modifier isn't built on a static base modifier");
        FieldReference base = (FieldReference) ((ReferenceInstruction) body.get(baseWrites.iterator().next())).getReference();
        int roleAt = featureSaveProducer(body, flow.reaching(clickAt, clickArgs[1]), "Copy link's role");
        MethodReference role = callee(body.get(roleAt));
        requireFeature(featureParams(role).equals(List.of("I")) && role.getReturnType().equals(clickModifier.getParameterTypes().get(1).toString()),
                "Copy link's role isn't built from an int: " + featureSig(role));
        int roleArgument = featureSaveLiteral(flow, roleAt, invokeRegisters(body.get(roleAt))[0], "role");
        if (clickArgs.length == 5) requireFeature(featureSaveLiteral(flow, clickAt, clickArgs[3], "click label") == 0, "Copy link's click has a label");
        int enabled = featureSaveLiteral(flow, clickAt, clickArgs[clickArgs.length - 1], "enabled flag");

        int styleAt = featureSaveProducer(body, featureSaveOnPath(flow, rowAt, rowArgs[2]), "Copy link's style");
        MethodReference style = callee(body.get(styleAt));
        requireFeature(featureParams(style).equals(List.of(composerType)) && style.getReturnType().equals(rowParams.get(2)),
                "Copy link's style isn't built from the composer alone: " + featureSig(style));
        requireFeature(invokeRegisters(body.get(styleAt))[0] == composer, "Copy link's style isn't built from the row's composer");
        int iconAt = featureSaveProducer(body, featureSaveOnPath(flow, rowAt, rowArgs[3]), "Copy link's icon");
        MethodReference icon = callee(body.get(iconAt));
        List<String> iconParams = featureParams(icon);
        requireFeature(iconParams.size() >= 2 && iconParams.get(0).equals(composerType) && iconParams.get(1).equals("I")
                && iconParams.subList(2, iconParams.size()).stream().allMatch(p -> p.equals("I") || p.equals("Z")),
                "Copy link's icon isn't built from the composer, a drawable and literals: " + featureSig(icon));
        int[] iconArgs = invokeRegisters(body.get(iconAt));
        requireFeature(iconArgs[0] == composer, "Copy link's icon isn't built from the row's composer");
        requireFeature(featureSaveLiteral(flow, iconAt, iconArgs[1], "icon") >>> 24 == 0x7f, "Copy link's icon isn't one of Threads' resources");
        List<Integer> iconArguments = new ArrayList<>();
        for (int n = 2; n < iconArgs.length; n++) iconArguments.add(featureSaveLiteral(flow, iconAt, iconArgs[n], "icon flag"));

        // Copy link's click, which names the controller and how the menu closes.
        // Most builds construct it in the menu. Some 455 builds call a static factory of the click's
        // own, which constructs it from its parameters, remembers it and hands it back.
        List<Integer> news = new ArrayList<>(), factories = new ArrayList<>();
        for (int write : flow.reaching(clickAt, clickArgs[2])) {
            if (write >= 0 && body.get(write).getOpcode() == Opcode.NEW_INSTANCE) news.add(write);
            if (write > 0 && body.get(write).getOpcode() == Opcode.MOVE_RESULT_OBJECT && isStaticInvoke(body.get(write - 1).getOpcode())) factories.add(write - 1);
        }
        requireFeature(news.size() == 1 || news.isEmpty() && factories.size() == 1, "Copy link's click isn't one new object");
        String click;
        MethodReference constructor;
        int caseAt;
        int[] caseArgs;
        if (news.size() == 1) {
            int newAt = news.get(0);
            click = reference(body.get(newAt));
            int constructAt = -1;
            for (int at = newAt + 1; at < skipAt && constructAt < 0; at++) {
                Opcode op = body.get(at).getOpcode();
                if ((op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE) && callee(body.get(at)).getDefiningClass().equals(click)
                        && callee(body.get(at)).getName().equals("<init>")) constructAt = at;
            }
            requireFeature(constructAt >= 0, "Copy link's click is never constructed");
            constructor = callee(body.get(constructAt));
            caseAt = constructAt;
            caseArgs = Arrays.copyOfRange(invokeRegisters(body.get(constructAt)), 1, invokeRegisters(body.get(constructAt)).length);
        } else {
            caseAt = factories.get(0);
            MethodReference made = callee(body.get(caseAt));
            click = made.getReturnType();
            Method factory = null;
            for (ClassDef c : classes.getOrDefault(click, List.of())) for (Method m : c.getMethods()) {
                if (m.getName().equals(made.getName()) && featureParams(m).equals(featureParams(made)) && m.getReturnType().equals(click)) factory = m;
            }
            requireFeature(made.getDefiningClass().equals(click) && factory != null && factory.getImplementation() != null,
                    "Copy link's click comes from " + featureSig(made) + ", not a factory of its own");
            // new-instance, <init> from the parameters, perhaps the composer remembering it, return-object.
            List<Instruction> code = new ArrayList<>();
            for (Instruction i : instructions(factory)) if (i.getOpcode() != Opcode.NOP) code.add(i);
            boolean shaped = (code.size() == 3 || code.size() == 4) && code.get(0).getOpcode() == Opcode.NEW_INSTANCE && reference(code.get(0)).equals(click)
                    && (code.get(1).getOpcode() == Opcode.INVOKE_DIRECT || code.get(1).getOpcode() == Opcode.INVOKE_DIRECT_RANGE)
                    && callee(code.get(1)).getDefiningClass().equals(click) && callee(code.get(1)).getName().equals("<init>")
                    && invokeRegisters(code.get(1))[0] == registerA(code.get(0))
                    && code.get(code.size() - 1).getOpcode() == Opcode.RETURN_OBJECT && registerA(code.get(code.size() - 1)) == registerA(code.get(0));
            if (shaped && code.size() == 4) {
                int[] remembered = invokeRegisters(code.get(2));
                shaped = (code.get(2).getOpcode() == Opcode.INVOKE_INTERFACE || code.get(2).getOpcode() == Opcode.INVOKE_VIRTUAL)
                        && remembered.length == 2 && remembered[1] == registerA(code.get(0));
            }
            requireFeature(shaped, "Copy link's click factory " + featureSig(factory) + " doesn't just make the click and hand it back");
            constructor = callee(code.get(1));
            int first = factory.getImplementation().getRegisterCount() - factory.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
            int[] passed = invokeRegisters(body.get(caseAt)), init = invokeRegisters(code.get(1));
            caseArgs = new int[init.length - 1];
            for (int n = 1; n < init.length; n++) {
                int word = init[n] - first;
                caseArgs[n - 1] = word >= 0 && word < passed.length ? passed[word] : -1;
            }
        }
        List<String> constructorParams = featureParams(constructor);
        List<ClassDef> clickClasses = classes.getOrDefault(click, List.of());
        requireFeature(!clickClasses.isEmpty(), "Threads carries no " + click);
        List<Field> intFields = new ArrayList<>(), objectFields = new ArrayList<>();
        for (Field f : clickClasses.get(0).getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags())) {
            if (f.getType().equals("I")) intFields.add(f);
            if (f.getType().equals(FEATURE_OBJECT)) objectFields.add(f);
        }
        // 451 captures the two strings passed to Copy link before the case id and controller. The
        // controller remains its only Object field, whose cast and closing call are checked below.
        boolean controllerCapture = !constructorParams.isEmpty() && constructorParams.get(0).equals(FEATURE_OBJECT)
                || constructorParams.equals(List.of("Ljava/lang/String;", "Ljava/lang/String;", "I", FEATURE_OBJECT));
        requireFeature(constructorParams.stream().filter("I"::equals).count() == 1 && intFields.size() == 1 && objectFields.size() == 1 && controllerCapture,
                "Copy link's click isn't a merged lambda over one object: " + featureSig(constructor));
        int caseRegister = caseArgs[constructorParams.indexOf("I")];
        requireFeature(caseRegister >= 0, "Copy link's click factory doesn't take its case from the menu");
        int which = featureSaveLiteral(flow, caseAt, caseRegister, "click case");
        MethodReference dismiss = featureSaveClickCase(clickClasses.get(0), intFields.get(0).getName(), objectFields.get(0).getName(), which);
        String controller = dismiss.getDefiningClass();

        ClassDef menuClass = featureSaveClass(classes, menu.getDefiningClass());
        SaveMediaSites sites = new SaveMediaSites(menu, rowAt, self, composerType, row, base, role, roleArgument, clickModifier, enabled,
                style, icon, iconArguments, featureSaveField(menuClass, featurePost().type(), "post"), featureSaveField(menuClass, ANDROID_ACTIVITY, "activity"),
                featureSaveField(menuClass, controller, "controller"), dismiss);
        for (MethodReference m : List.of(row, role, clickModifier, style, icon, dismiss)) featureSavePublic(classes, m);
        for (FieldReference f : List.of(base, sites.media(), sites.activity(), sites.controller())) featureSavePublic(classes, f);
        return sites;
    }

    /** What [register] holds as the row call runs on Copy link's own path, which comes from the instruction before it. */
    private static Set<Integer> featureSaveOnPath(FeatureFlow flow, int rowAt, int register) {
        return featureWrites(flow.layout.instructions.get(rowAt - 1), register) ? Set.of(rowAt - 1) : flow.reaching(rowAt - 1, register);
    }

    /**
     * Whether every write in [reaching] hands [register] the menu's composer parameter, the register
     * above [self], through object copies and casts to [composerType]. Writes that never reach the
     * row don't count, since 450 reuses the register once the menu is drawn.
     */
    private static boolean featureSaveComposer(FeatureFlow flow, int self, String composerType, int register, Set<Integer> reaching, Set<Integer> followed) {
        if (register == self + 1) return true;
        if (reaching.isEmpty() || reaching.contains(-1)) return false;
        for (int write : reaching) {
            if (!followed.add(write)) continue;
            Instruction i = flow.layout.instructions.get(write);
            boolean passed;
            if (SAVE_OBJECT_MOVES.contains(i.getOpcode())) {
                int from = ((TwoRegisterInstruction) i).getRegisterB();
                passed = featureSaveComposer(flow, self, composerType, from, flow.reaching(write, from), followed);
            } else if (i.getOpcode() == Opcode.CHECK_CAST && reference(i).equals(composerType)) {
                passed = featureSaveComposer(flow, self, composerType, register, flow.reaching(write, register), followed);
            } else passed = false;
            if (!passed) return false;
        }
        return true;
    }

    /** The static call whose answer is the one write in [reaching], by index. */
    private static int featureSaveProducer(List<Instruction> body, Set<Integer> reaching, String what) {
        int write = reaching.size() == 1 ? reaching.iterator().next() : -1;
        requireFeature(write > 0 && body.get(write).getOpcode() == Opcode.MOVE_RESULT_OBJECT && isStaticInvoke(body.get(write - 1).getOpcode()),
                what + " isn't the answer of one static call");
        return write - 1;
    }

    /** The one literal [register] holds at [at] on every path there. */
    private static int featureSaveLiteral(FeatureFlow flow, int at, int register, String what) {
        Set<Integer> reaching = flow.reaching(at, register);
        Set<Integer> values = new HashSet<>();
        boolean other = reaching.isEmpty() || reaching.contains(-1);
        for (int write : reaching) {
            if (write < 0) continue;
            Integer value = featureSaveConstant(flow.layout.instructions.get(write));
            if (value == null) other = true; else values.add(value);
        }
        requireFeature(!other && values.size() == 1, "Copy link's " + what + " isn't one literal");
        return values.iterator().next();
    }

    /** The narrow literal a const of one register loads, or null for anything else. */
    private static Integer featureSaveConstant(Instruction i) {
        switch (i.getOpcode()) {
            case CONST_4: case CONST_16: case CONST: case CONST_HIGH16: return ((NarrowLiteralInstruction) i).getNarrowLiteral();
            default: return null;
        }
    }

    /** Whether [m] is a click call on [modifier]: (modifier, role, Object, [String,] boolean), answering the modifier. */
    private static boolean featureSaveIsClick(MethodReference m, String modifier) {
        List<String> params = featureParams(m);
        return m.getReturnType().equals(modifier) && params.size() >= 4 && params.size() <= 5 && params.get(0).equals(modifier)
                && params.get(2).equals(FEATURE_OBJECT) && params.get(params.size() - 1).equals("Z")
                && (params.size() == 4 || params.get(3).equals("Ljava/lang/String;"));
    }

    /**
     * The call Copy link's click closes the menu with: in [click]'s invoke(), the case [which] that
     * the int field [intField] picks, by comparison with literals or a switch, casts the Object field
     * [objectField] to the controller and makes one no-argument call on it right before a goto.
     */
    private static MethodReference featureSaveClickCase(ClassDef click, String intField, String objectField, int which) {
        List<Method> invokes = new ArrayList<>();
        for (Method m : click.getMethods()) if (m.getName().equals("invoke") && m.getParameterTypes().isEmpty()
                && m.getReturnType().equals(FEATURE_OBJECT) && m.getImplementation() != null) invokes.add(m);
        requireFeature(invokes.size() == 1, "Copy link's click " + click.getType() + " has " + invokes.size() + " invoke() methods, not one");
        Layout layout = new Layout(invokes.get(0).getImplementation());
        List<Instruction> code = layout.instructions;
        int readAt = -1;
        for (int n = 0; n < code.size() && readAt < 0; n++) if (code.get(n).getOpcode() == Opcode.IGET
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getDefiningClass().equals(click.getType())
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getName().equals(intField)) readAt = n;
        requireFeature(readAt >= 0, "Copy link's click never reads its case");
        int selector = registerA(code.get(readAt));
        Map<Integer, Integer> literals = new HashMap<>(), cases = new LinkedHashMap<>();
        dispatch:
        for (int at = readAt + 1; at < code.size(); at++) {
            Instruction i = code.get(at);
            Opcode op = i.getOpcode();
            if (op == Opcode.IF_EQZ && registerA(i) == selector) {
                cases.putIfAbsent(0, featureSaveIndex(layout, layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset()));
            } else if (op == Opcode.IF_EQ && (registerA(i) == selector || ((TwoRegisterInstruction) i).getRegisterB() == selector)) {
                Integer value = literals.get(registerA(i) == selector ? ((TwoRegisterInstruction) i).getRegisterB() : registerA(i));
                if (value == null) break;
                cases.putIfAbsent(value, featureSaveIndex(layout, layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset()));
            } else if ((op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) && registerA(i) == selector) {
                Instruction payload = code.get(featureSaveIndex(layout, layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset()));
                for (SwitchElement e : ((SwitchPayload) payload).getSwitchElements())
                    cases.putIfAbsent(e.getKey(), featureSaveIndex(layout, layout.addresses.get(at) + e.getOffset()));
                break;
            } else if (i instanceof OffsetInstruction || SAVE_EXITS.contains(op) || featureWrites(i, selector)) {
                break;
            } else if (op.setsRegister()) {
                if (!(i instanceof OneRegisterInstruction)) break dispatch;
                literals.remove(registerA(i));
                Integer value = featureSaveConstant(i);
                if (value != null) literals.put(registerA(i), value);
            }
        }
        Integer start = cases.get(which);
        requireFeature(start != null, "Copy link's click has no case " + which);
        int end = code.size();
        for (int other : cases.values()) if (other > start && other < end) end = other;
        int loadAt = -1;
        for (int n = start; n < end && loadAt < 0; n++) if (code.get(n).getOpcode() == Opcode.IGET_OBJECT
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getDefiningClass().equals(click.getType())
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getName().equals(objectField)) loadAt = n;
        requireFeature(loadAt >= 0 && loadAt + 1 < code.size() && code.get(loadAt + 1).getOpcode() == Opcode.CHECK_CAST
                && registerA(code.get(loadAt + 1)) == registerA(code.get(loadAt)), "Copy link's click doesn't cast its object to a controller");
        String controller = reference(code.get(loadAt + 1));
        Map<String, MethodReference> dismisses = new LinkedHashMap<>();
        for (int n = start; n < end; n++) {
            Opcode op = code.get(n).getOpcode();
            if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE || n + 1 >= code.size()) continue;
            Opcode next = code.get(n + 1).getOpcode();
            MethodReference call = callee(code.get(n));
            if (call.getDefiningClass().equals(controller) && call.getParameterTypes().isEmpty() && call.getReturnType().equals("V")
                    && (next == Opcode.GOTO || next == Opcode.GOTO_16 || next == Opcode.GOTO_32)) dismisses.putIfAbsent(featureSig(call), call);
        }
        return featureOne(new ArrayList<>(dismisses.values()),
                "the call Copy link's click closes the menu with, a no-argument call on " + controller + " before a goto,");
    }

    /** The menu's one instance field of [type]. */
    private static FieldReference featureSaveField(ClassDef menu, String type, String what) {
        List<Field> fields = new ArrayList<>();
        for (Field f : menu.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals(type)) fields.add(f);
        return featureOne(fields, "the post menu's " + what + ", its field of type " + type + ",");
    }

    /** Refuses unless [method] is declared public on a public class, since the extension calls it from outside. */
    private static void featureSavePublic(Map<String, List<ClassDef>> classes, MethodReference method) {
        List<ClassDef> owners = classes.getOrDefault(method.getDefiningClass(), List.of());
        List<Method> declared = new ArrayList<>();
        if (!owners.isEmpty()) for (Method m : owners.get(0).getMethods()) if (featureSig(m).equals(featureSig(method))) declared.add(m);
        requireFeature(declared.size() == 1 && AccessFlags.PUBLIC.isSet(owners.get(0).getAccessFlags()) && AccessFlags.PUBLIC.isSet(declared.get(0).getAccessFlags()),
                featureSig(method) + " isn't public");
    }

    /** The same for [field]. */
    private static void featureSavePublic(Map<String, List<ClassDef>> classes, FieldReference field) {
        List<ClassDef> owners = classes.getOrDefault(field.getDefiningClass(), List.of());
        List<Field> declared = new ArrayList<>();
        if (!owners.isEmpty()) for (Field f : owners.get(0).getFields()) if (f.toString().equals(field.toString())) declared.add(f);
        requireFeature(declared.size() == 1 && AccessFlags.PUBLIC.isSet(owners.get(0).getAccessFlags()) && AccessFlags.PUBLIC.isSet(declared.get(0).getAccessFlags()),
                field + " isn't public");
    }

    /**
     * The getter on [type] for the model field [field]: the one instance method taking nothing and
     * answering [returns] that loads the Java hash of the field's name, which the models read the
     * server's tree by however the release shortened the getter's own name.
     */
    private static Method featurePandoGetter(Map<String, List<ClassDef>> classes, String type, String field, String returns) {
        int key = field.hashCode();
        List<Method> getters = new ArrayList<>();
        for (Method m : featureSaveClass(classes, type).getMethods()) {
            if (!m.getParameterTypes().isEmpty() || AccessFlags.STATIC.isSet(m.getAccessFlags())) continue;
            if (returns == null ? !m.getReturnType().startsWith("L") : !m.getReturnType().equals(returns)) continue;
            if (instructions(m).stream().anyMatch(i -> java.util.Objects.equals(featureSaveConstant(i), key))) getters.add(m);
        }
        requireFeature(getters.size() == 1, "expected one getter on " + type + " answering " + returns + " for " + field + ", found "
                + (getters.isEmpty() ? "none" : String.join(", ", getters.stream().map(Method::getName).toList())));
        return getters.get(0);
    }

    /** [type], which the bridges call through invoke-interface, so it has to be an interface. */
    private static ClassDef featureSaveInterface(Map<String, List<ClassDef>> classes, String type) {
        ClassDef found = featureSaveClass(classes, type);
        requireFeature(AccessFlags.INTERFACE.isSet(found.getAccessFlags()), type + " is no longer an interface");
        return found;
    }

    /** The getter for [field] through the interface [type], by the name [pando], the tree-backed class implementing it, gives it. */
    private static String featureSaveThrough(Map<String, List<ClassDef>> classes, String type, String pando, String field, String returns) {
        Method getter = featurePandoGetter(classes, pando, field, returns);
        requireFeature(featureDeclares(featureSaveInterface(classes, type), getter.getName(), returns),
                type + " doesn't declare " + getter.getName() + ", the getter for " + field);
        return type + "->" + getter.getName() + "()" + returns;
    }

    /** Whether [owner] declares [name], taking nothing and answering [returns]. */
    private static boolean featureDeclares(ClassDef owner, String name, String returns) {
        for (Method m : owner.getMethods()) if (m.getName().equals(name) && m.getParameterTypes().isEmpty() && m.getReturnType().equals(returns)) return true;
        return false;
    }

    /**
     * What each InstagramMedia bridge reads or calls, found as the Save patch finds it: the post's
     * and the user's fields by name through their tree models' data, a version's and a picture's
     * through the interfaces their Pando classes name, and an address and size by kept name on
     * ImageUrl.
     */
    private static List<SaveBridge> featureSaveBridges(Map<String, List<ClassDef>> classes) {
        TreeModel post = featurePost(), user = featureUser();
        java.util.function.BiFunction<String, String, List<String>> media = (field, type) -> post.reads(featureModelField(post, field, type));
        java.util.function.BiFunction<String, String, String> kept = (name, returns) -> {
            requireFeature(featureDeclares(featureSaveInterface(classes, IMAGE_URL), name, returns), IMAGE_URL + " has no " + name + "()" + returns);
            return IMAGE_URL + "->" + name + "()" + returns;
        };
        List<SaveBridge> bridges = new ArrayList<>(featureLinkedPostBridges(classes));
        // A saved video's text file: the post's text and caption, read the way Filter comments reads them.
        PostTextRead text = featurePostTextRead(classes);
        CaptionTextRead caption = featureCaptionTextRead(classes);
        bridges.addAll(List.of(
                new SaveBridge("postText", post.type(), null, null, post.reads(text.field())),
                new SaveBridge("textBody", TEXT_WITH_ENTITIES, Opcode.INVOKE_INTERFACE, featureSig(text.body())),
                new SaveBridge("postCaption", post.type(), null, null, post.reads(caption.field())),
                new SaveBridge("captionText", caption.field().getType(), Opcode.INVOKE_INTERFACE, caption.getter())));
        bridges.addAll(List.of(
                new SaveBridge("videoVersions", post.type(), null, null, media.apply("video_versions", "Ljava/util/List;")),
                new SaveBridge("dashManifest", post.type(), null, null, media.apply("video_dash_manifest", "Ljava/lang/String;")),
                new SaveBridge("mediaId", post.type(), null, null, featureMediaIdReads(classes)),
                new SaveBridge("owner", post.type(), null, null, media.apply("user", user.type())),
                new SaveBridge("takenAt", post.type(), null, null, media.apply("taken_at", "Ljava/lang/Long;")),
                new SaveBridge("carouselMedia", post.type(), null, null, media.apply("carousel_media", "Ljava/util/List;")),
                new SaveBridge("username", user.type(), null, null, user.reads(featureModelField(user, "username", "Ljava/lang/String;"))),
                new SaveBridge("versionUrl", VIDEO_VERSION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, VIDEO_VERSION, PANDO_VIDEO_VERSION, "url", "Ljava/lang/String;")),
                new SaveBridge("versionWidth", VIDEO_VERSION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, VIDEO_VERSION, PANDO_VIDEO_VERSION, "width", "Ljava/lang/Integer;")),
                new SaveBridge("versionHeight", VIDEO_VERSION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, VIDEO_VERSION, PANDO_VIDEO_VERSION, "height", "Ljava/lang/Integer;")),
                new SaveBridge("imageVersions", post.type(), null, null, media.apply("image_versions2", IMAGE_INFO)),
                new SaveBridge("imageCandidates", IMAGE_INFO, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, IMAGE_INFO, PANDO_IMAGE_INFO, "candidates", "Ljava/util/List;")),
                new SaveBridge("candidateUrl", IMAGE_URL, Opcode.INVOKE_INTERFACE, kept.apply("getUrl", "Ljava/lang/String;")),
                new SaveBridge("candidateWidth", IMAGE_URL, Opcode.INVOKE_INTERFACE, kept.apply("getWidth", "I")),
                new SaveBridge("candidateHeight", IMAGE_URL, Opcode.INVOKE_INTERFACE, kept.apply("getHeight", "I"))));
        return bridges;
    }

    /**
     * The reads that answer a post's id, as the Save patch finds them: its model's own hashCode()
     * reads the model's data, then a String field of the data, and hashes the String. 456 kept a
     * getId() making them; 457 copies them into every caller and drops it. Both fields and their
     * classes have to be public, since the bridge reads them from another package.
     */
    private static List<String> featureMediaIdReads(Map<String, List<ClassDef>> classes) {
        TreeModel post = featurePost();
        List<Method> hashes = new ArrayList<>();
        for (Method m : featureSaveClass(classes, post.type()).getMethods()) if (m.getName().equals("hashCode")
                && m.getParameterTypes().isEmpty() && m.getReturnType().equals("I")) hashes.add(m);
        List<Instruction> body = hashes.size() == 1 ? instructions(hashes.get(0)) : List.of();
        boolean hashed = body.size() >= 3 && body.get(0).getOpcode() == Opcode.IGET_OBJECT && body.get(1).getOpcode() == Opcode.IGET_OBJECT
                && body.get(2).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(body.get(2)).equals("Ljava/lang/String;->hashCode()I")
                && ((TwoRegisterInstruction) body.get(0)).getRegisterA() == ((TwoRegisterInstruction) body.get(1)).getRegisterB()
                && Arrays.equals(invokeRegisters(body.get(2)), new int[]{registerA(body.get(1))});
        FieldReference data = hashed ? (FieldReference) ((ReferenceInstruction) body.get(0)).getReference() : null;
        FieldReference id = hashed ? (FieldReference) ((ReferenceInstruction) body.get(1)).getReference() : null;
        requireFeature(hashed && data.toString().equals(post.data().toString()) && id.getDefiningClass().equals(data.getType())
                && id.getType().equals("Ljava/lang/String;"), post.type() + "'s hashCode() no longer hashes a String it reads off its data");
        for (FieldReference field : List.of(data, id)) {
            ClassDef holder = featureSaveClass(classes, field.getDefiningClass());
            boolean open = AccessFlags.PUBLIC.isSet(holder.getAccessFlags()) && java.util.stream.StreamSupport.stream(holder.getFields().spliterator(), false)
                    .anyMatch(f -> f.getName().equals(field.getName()) && f.getType().equals(field.getType())
                            && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) && !AccessFlags.STATIC.isSet(f.getAccessFlags()));
            requireFeature(open, post.type() + "'s id, " + data + " then " + id + ", isn't public");
        }
        return List.of(data.toString(), id.toString());
    }

    private static final List<String> LINKED_POST_KEYS = List.of("linked_inline_media", "share_info", "quoted_attachment_post", "reposted_post", "quoted_post");

    /**
     * What reads a post with no media of its own through to the post it shows, found as the Save
     * patch finds it: the text post info as the field of the post's data the post answers
     * "text_post_app_info" with, and the rest by the one method writing all their keys, the fields
     * it reads for them and the interface getters answering those fields.
     */
    private static List<SaveBridge> featureLinkedPostBridges(Map<String, List<ClassDef>> classes) {
        List<Method> writers = new ArrayList<>();
        for (List<ClassDef> found : classes.values()) for (ClassDef def : found) for (Method m : def.getMethods()) {
            List<Instruction> body = instructions(m);
            if (LINKED_POST_KEYS.stream().allMatch(key -> body.stream().filter(i -> featureIsString(i, key)).count() == 1)) writers.add(m);
        }
        requireFeature(writers.size() == 1, "expected one method writing " + LINKED_POST_KEYS + ", found " + writers.size());
        Method writer = writers.get(0);
        TreeModel model = featurePost();
        FieldReference infoField = featureModelField(model, "text_post_app_info", null);
        String info = featureSaveInterface(classes, infoField.getType()).getType();
        Method share = featureLinkedGetter(classes, writer, "share_info", info);
        java.util.function.BiFunction<String, String, SaveBridge> post = (name, key) -> {
            String owner = key.equals("linked_inline_media") ? info : share.getReturnType();
            Method getter = featureLinkedGetter(classes, writer, key, owner);
            requireFeature(getter.getReturnType().equals(model.type()), "the getter for " + key + " answers " + getter.getReturnType() + ", not " + model.type());
            return new SaveBridge(name, owner, Opcode.INVOKE_INTERFACE, owner + "->" + getter.getName() + "()" + model.type());
        };
        return List.of(
                new SaveBridge("textPostInfo", model.type(), null, null, model.reads(infoField)),
                post.apply("linkedInlineMedia", "linked_inline_media"),
                new SaveBridge("shareInfo", info, Opcode.INVOKE_INTERFACE, info + "->" + share.getName() + "()" + share.getReturnType()),
                post.apply("quotedAttachmentPost", "quoted_attachment_post"),
                post.apply("repostedPost", "reposted_post"),
                post.apply("quotedPost", "quoted_post"));
    }

    private static boolean featureIsString(Instruction i, String value) {
        return (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) && reference(i).equals(value);
    }

    /**
     * The getter [owner] declares for [key]: on 457 the interface getter [writer] calls and tests
     * just before naming it, which has to be [owner]'s; before, the field it loads and tests there,
     * read back through that field's class.
     */
    private static Method featureLinkedGetter(Map<String, List<ClassDef>> classes, Method writer, String key, String owner) {
        List<Instruction> code = instructions(writer);
        int named = 0;
        while (named < code.size() && !featureIsString(code.get(named), key)) named++;
        if (named >= 3 && named < code.size() && code.get(named - 3).getOpcode() == Opcode.INVOKE_INTERFACE
                && code.get(named - 2).getOpcode() == Opcode.MOVE_RESULT_OBJECT && code.get(named - 1).getOpcode() == Opcode.IF_EQZ
                && registerA(code.get(named - 2)) == registerA(code.get(named - 1))
                && ((ReferenceInstruction) code.get(named - 3)).getReference() instanceof MethodReference called
                && called.getParameterTypes().isEmpty() && called.getReturnType().startsWith("L")) {
            requireFeature(called.getDefiningClass().equals(owner), "the getter for " + key + " is on " + called.getDefiningClass() + ", not " + owner);
            List<Method> declared = new ArrayList<>();
            for (Method m : featureSaveInterface(classes, owner).getMethods()) if (m.getName().equals(called.getName())
                    && m.getParameterTypes().isEmpty() && m.getReturnType().equals(called.getReturnType())) declared.add(m);
            return featureOne(declared, owner + "'s " + called.getName() + "(), the getter for " + key);
        }
        requireFeature(named >= 2 && named < code.size() && code.get(named - 2).getOpcode() == Opcode.IGET_OBJECT && code.get(named - 1).getOpcode() == Opcode.IF_EQZ,
                featureSig(writer) + " doesn't read a field and test it just before writing " + key);
        FieldReference field = (FieldReference) ((ReferenceInstruction) code.get(named - 2)).getReference();
        List<Method> getters = new ArrayList<>();
        for (Method m : featureSaveClass(classes, field.getDefiningClass()).getMethods()) {
            List<Instruction> body = instructions(m);
            if (m.getParameterTypes().isEmpty() && body.size() == 2 && body.get(0).getOpcode() == Opcode.IGET_OBJECT && body.get(1).getOpcode() == Opcode.RETURN_OBJECT
                    && ((FieldReference) ((ReferenceInstruction) body.get(0)).getReference()).getName().equals(field.getName())) getters.add(m);
        }
        requireFeature(getters.size() == 1, "expected one getter on " + field.getDefiningClass() + " for " + key + ", found " + getters.size());
        Method getter = getters.get(0);
        requireFeature(featureDeclares(featureSaveInterface(classes, owner), getter.getName(), getter.getReturnType()),
                owner + " doesn't declare " + getter.getName() + ", the getter for " + key);
        return getter;
    }

    /** The extension's stub for the bridge [name], whatever it answers. */
    private static List<String> featureSaveBridgeStubs(Map<String, List<Method>> patched, String name) {
        String prefix = INSTAGRAM_MEDIA + "->" + name + "(Ljava/lang/Object;)";
        return patched.keySet().stream().filter(s -> s.startsWith(prefix)).sorted().toList();
    }

    /** Every static method InstagramMedia has, each a bridge, whether written or still its stub. */
    private static List<String> featureSaveBridgeSigs(Map<String, List<Method>> patched) {
        return patched.entrySet().stream().filter(e -> e.getKey().startsWith(INSTAGRAM_MEDIA + "->")
                && e.getValue().stream().anyMatch(m -> AccessFlags.STATIC.isSet(m.getAccessFlags()) && !m.getName().startsWith("<")))
                .map(Map.Entry::getKey).sorted().toList();
    }

    /**
     * One bridge as the Save patch writes it, in front of the stub's own return: the argument cast
     * to the model, the getter called on it, and its answer returned, an int's as an int. A post's
     * or user's field is read instead, since 458, as the model's data and then the field off it,
     * both into the argument's register. Answers the stub's signature.
     */
    private static String featureSaveBridge(Map<String, List<Method>> patched, SaveBridge bridge) {
        String signature = featureOne(featureSaveBridgeStubs(patched, bridge.name()), INSTAGRAM_MEDIA + "->" + bridge.name() + "(Object)");
        Method stub = featureMethod(patched, signature);
        List<Instruction> body = instructions(stub);
        requireFeature(!featureSaveIsShipped(stub), signature + " is still the empty stub it ships as, so the Save patch didn't write it");
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty() && body.size() >= 4, signature + " isn't a static bridge with an unprotected body");
        int p = stub.getImplementation().getRegisterCount() - 1;
        requireFeature(body.get(0).getOpcode() == Opcode.CHECK_CAST && registerA(body.get(0)) == p && reference(body.get(0)).equals(bridge.receiver()),
                signature + " casts its argument to " + reference(body.get(0)) + ", not " + bridge.receiver());
        if (!bridge.reads().isEmpty() && (bridge.getter() == null || body.get(1).getOpcode() == Opcode.IGET_OBJECT)) {
            int end = bridge.reads().size() + 1;
            requireFeature(body.size() > end, signature + " is too short to read " + bridge.reads());
            for (int k = 1; k < end; k++) {
                Instruction read = body.get(k);
                requireFeature(read.getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) read).getRegisterA() == p
                        && ((TwoRegisterInstruction) read).getRegisterB() == p && reference(read).equals(bridge.reads().get(k - 1)),
                        signature + " reads " + read.getOpcode().name + " " + reference(read) + " at " + k + ", not " + bridge.reads().get(k - 1) + " into its argument");
            }
            requireFeature(body.get(end).getOpcode() == Opcode.RETURN_OBJECT && registerA(body.get(end)) == p,
                    signature + " doesn't return what " + bridge.reads() + " read");
            return signature;
        }
        requireFeature(bridge.getter() != null, signature + " doesn't read " + bridge.reads() + " into its argument");
        boolean primitive = bridge.getter().endsWith(")I");
        Instruction call = body.get(1);
        requireFeature(call.getOpcode() == bridge.call() && Arrays.equals(invokeRegisters(call), new int[]{p}) && reference(call).equals(bridge.getter()),
                signature + " calls " + call.getOpcode().name + " " + reference(call) + ", not " + bridge.call().name + " " + bridge.getter());
        requireFeature(body.get(2).getOpcode() == (primitive ? Opcode.MOVE_RESULT : Opcode.MOVE_RESULT_OBJECT) && registerA(body.get(2)) == p
                && body.get(3).getOpcode() == (primitive ? Opcode.RETURN : Opcode.RETURN_OBJECT) && registerA(body.get(3)) == p,
                signature + " doesn't return what " + bridge.getter() + " answers");
        return signature;
    }

    /**
     * showRow as the Save patch writes it: straight-line copies, casts, the base modifier's static
     * read and literals into the role, click, style and icon calls Copy link's row is built with,
     * then Threads' row, then return-void. Each of the row's arguments is read back to what it holds:
     * the composer cast to the row's composer type, the click modifier on the base, Copy link's role
     * and the extension's click, the style and the icon built from that composer, the icon with the
     * extension's drawable and Copy link's literals, and the extension's label.
     */
    private static void featureSaveShowRow(Method stub, SaveMediaSites sites) {
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty(), SAVE_SHOW_ROW + " isn't a static method with an unprotected body");
        List<Instruction> body = instructions(stub);
        // The arguments sit at the top of the frame: the composer, the click, the label and the icon.
        int first = stub.getImplementation().getRegisterCount() - 4;
        Map<Integer, String> held = new HashMap<>();
        for (int p = 0; p < 4; p++) held.put(first + p, "p" + p);
        List<String> labels = List.of("role", "click", "style", "icon", "row");
        List<String> calls = new ArrayList<>();
        List<List<String>> passed = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            switch (i.getOpcode()) {
                case MOVE: case MOVE_FROM16: case MOVE_16: case MOVE_OBJECT: case MOVE_OBJECT_FROM16: case MOVE_OBJECT_16:
                    held.put(registerA(i), held.get(((TwoRegisterInstruction) i).getRegisterB()));
                    break;
                case CHECK_CAST:
                    held.put(registerA(i), held.get(registerA(i)) + " as " + reference(i));
                    break;
                case SGET_OBJECT:
                    held.put(registerA(i), reference(i));
                    break;
                case CONST_4: case CONST_16: case CONST: case CONST_HIGH16:
                    held.put(registerA(i), String.valueOf(featureSaveConstant(i)));
                    break;
                case INVOKE_STATIC: case INVOKE_STATIC_RANGE:
                    List<String> arguments = new ArrayList<>();
                    for (int register : invokeRegisters(i)) arguments.add(held.get(register));
                    calls.add(reference(i));
                    passed.add(arguments);
                    break;
                case MOVE_RESULT_OBJECT:
                    requireFeature(k > 0 && isStaticInvoke(body.get(k - 1).getOpcode()), SAVE_SHOW_ROW + " takes an answer at instruction " + k + " that no call gave");
                    int call = calls.size() - 1;
                    held.put(registerA(i), (call < labels.size() ? labels.get(call) : calls.get(call)) + "(" + String.join(", ", passed.get(call)) + ")");
                    break;
                case RETURN_VOID:
                    requireFeature(k == body.size() - 1, SAVE_SHOW_ROW + " returns before its last instruction");
                    break;
                default:
                    throw new IllegalArgumentException(SAVE_SHOW_ROW + " runs " + i.getOpcode().name + ", which the Save patch doesn't write");
            }
        }
        requireFeature(!body.isEmpty() && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_VOID, SAVE_SHOW_ROW + " doesn't end in return-void");
        List<String> expectedCalls = List.of(featureSig(sites.role()), featureSig(sites.clickModifier()), featureSig(sites.style()),
                featureSig(sites.icon()), featureSig(sites.row()));
        requireFeature(calls.equals(expectedCalls), SAVE_SHOW_ROW + " calls " + calls + ", not " + expectedCalls);
        String composer = "p0 as " + sites.composerType();
        List<String> click = new ArrayList<>(List.of(sites.base().toString(), "role(" + sites.roleArgument() + ")", "p1"));
        if (sites.clickModifier().getParameterTypes().size() == 5) click.add("0");
        click.add(String.valueOf(sites.enabled()));
        List<String> icon = new ArrayList<>(List.of(composer, "p3"));
        for (int literal : sites.iconArguments()) icon.add(String.valueOf(literal));
        List<String> expected = List.of(composer, "click(" + String.join(", ", click) + ")", "style(" + composer + ")",
                "icon(" + String.join(", ", icon) + ")", "p2");
        List<String> roles = List.of("composer", "modifier", "style", "icon", "label");
        List<String> row = passed.get(4);
        for (int n = 0; n < roles.size(); n++) requireFeature(expected.get(n).equals(row.get(n)),
                SAVE_SHOW_ROW + " passes Copy link's row " + row.get(n) + " as its " + roles.get(n) + ", not " + expected.get(n));
    }

    /** media or activity as the Save patch writes it: the argument cast to the post menu, [field] read off it, and returned. */
    private static void featureSaveReader(Method stub, String menu, FieldReference field, String what) {
        String signature = featureSig(stub);
        List<Instruction> body = instructions(stub);
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty() && body.size() == 3, signature + " isn't the Save patch's three-instruction reader");
        int p = stub.getImplementation().getRegisterCount() - 1;
        requireFeature(body.get(0).getOpcode() == Opcode.CHECK_CAST && registerA(body.get(0)) == p && reference(body.get(0)).equals(menu),
                signature + " casts its argument to " + reference(body.get(0)) + ", not the post menu, " + menu);
        requireFeature(body.get(1).getOpcode() == Opcode.IGET_OBJECT && registerA(body.get(1)) == p && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == p
                && reference(body.get(1)).equals(field.toString()), signature + " reads " + reference(body.get(1)) + ", not " + what + ", " + field);
        requireFeature(body.get(2).getOpcode() == Opcode.RETURN_OBJECT && registerA(body.get(2)) == p, signature + " doesn't return the field it reads");
    }

    /** dismiss as the Save patch writes it: the argument cast to the post menu, its controller read off it, and closed with Copy link's call. */
    private static void featureSaveDismiss(Method stub, SaveMediaSites sites) {
        List<Instruction> body = instructions(stub);
        String menu = sites.menu().getDefiningClass();
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty() && body.size() == 4, SAVE_DISMISS + " isn't the Save patch's four-instruction close");
        int p = stub.getImplementation().getRegisterCount() - 1;
        requireFeature(body.get(0).getOpcode() == Opcode.CHECK_CAST && registerA(body.get(0)) == p && reference(body.get(0)).equals(menu),
                SAVE_DISMISS + " casts its argument to " + reference(body.get(0)) + ", not the post menu, " + menu);
        requireFeature(body.get(1).getOpcode() == Opcode.IGET_OBJECT && registerA(body.get(1)) == p && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == p
                && reference(body.get(1)).equals(sites.controller().toString()),
                SAVE_DISMISS + " reads " + reference(body.get(1)) + ", not the menu's controller, " + sites.controller());
        requireFeature(body.get(2).getOpcode() == Opcode.INVOKE_VIRTUAL && Arrays.equals(invokeRegisters(body.get(2)), new int[]{p})
                && reference(body.get(2)).equals(featureSig(sites.dismiss())),
                SAVE_DISMISS + " calls " + reference(body.get(2)) + ", not Copy link's close, " + featureSig(sites.dismiss()));
        requireFeature(body.get(3).getOpcode() == Opcode.RETURN_VOID, SAVE_DISMISS + " doesn't return right after closing the menu");
    }

    /** Whether [stub] is still the empty stub it ships as: return-void, or a zero returned. */
    private static boolean featureSaveIsShipped(Method stub) {
        if (stub.getImplementation() == null) return false;
        List<Instruction> body = instructions(stub);
        return stub.getReturnType().equals("V")
                ? body.size() == 1 && body.get(0).getOpcode() == Opcode.RETURN_VOID
                : body.size() == 2 && java.util.Objects.equals(featureSaveConstant(body.get(0)), 0) && body.get(0).getOpcode() == Opcode.CONST_4
                        && body.get(1).getOpcode() == (kindOf(stub.getReturnType()) == 'L' ? Opcode.RETURN_OBJECT : Opcode.RETURN)
                        && registerA(body.get(0)) == registerA(body.get(1));
    }

    /** [signature], when the extension has it, still the empty stub it ships as. */
    private static void featureSaveShipped(Map<String, List<Method>> patched, String signature) {
        if (!patched.containsKey(signature)) return;
        requireFeature(featureSaveIsShipped(featureMethod(patched, signature)), "omitted Save wrote " + signature);
    }

    /**
     * Left out, Save photos and videos makes no call to add, leaves the post menu lambdas that check
     * for Copy link as Threads wrote them, and leaves showRow, media, activity, dismiss and every
     * static method on InstagramMedia, its bridges, when the extension has them, the empty stubs
     * they ship as.
     */
    private static void featureOmittedSaveMedia(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, ADD_SAVE_ROW, Map.of());
        String copyLink = featureSaveCopyLink(clean);
        featurePreserveTargets(clean, patched, m -> !m.getDefiningClass().startsWith(OWN) && m.getImplementation() != null
                && holdsNote(m, MENU_NOTE) && !featureSaveChecks(m, copyLink).isEmpty());
        for (String stub : List.of(SAVE_SHOW_ROW, SAVE_MEDIA_OF, SAVE_ACTIVITY_OF, SAVE_DISMISS)) featureSaveShipped(patched, stub);
        for (String stub : featureSaveBridgeSigs(patched)) featureSaveShipped(patched, stub);
    }

    private static void featureOmitted(String feature, Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        switch (feature) {
            case "hideSuggestedUsers": featureOmittedSuggested(clean, patched, cleanApk, patchedApk); break;
            case "hideLiveChats": break;
            case "hideAds":
                featureFalseStub(patched, ADS + "isAd(Ljava/lang/Object;)Z", true);
                String post = featurePost().type();
                featurePreserveTargets(clean, patched, m -> m.getDefiningClass().equals(post)
                        || m.getReturnType().equals("Z") && instructions(m).stream().anyMatch(i -> i instanceof WideLiteralInstruction
                                && (int) ((WideLiteralInstruction) i).getWideLiteral() == 0x8669a9b0)
                        || m.getDefiningClass().equals(PERMALINK_ADS_SOURCE));
                featureHostCalls(patched, PERMALINK_ADS, Map.of());
                break;
            case "sanitizeSharingLinks":
                featureHostCalls(patched, CLEAN_LINK, Map.of());
                featureHostCalls(patched, POST_LINK, Map.of());
                featureHostCalls(patched, REMEMBER_POST, Map.of());
                featureHostCalls(patched, REMEMBERED_POST, Map.of());
                featurePreserveTargets(clean, patched, m -> holds(m, "permalink", "XDTPermalinkResponse")
                        || m.getDefiningClass().equals(PERMALINK_REPOSITORY));
                break;
            case "openLinksExternally":
                featureHostCalls(patched, OPEN_LINK, Map.of());
                Method browserLauncher = featureTarget(clean, m -> holds(m, LAUNCHER_MESSAGE), "omitted browser launcher");
                BrowserSites browsers = featureBrowserSites(clean, browserLauncher);
                Set<String> browserMethods = new HashSet<>(List.of(featureSig(browserLauncher), featureSig(browserEntry(clean, browserLauncher))));
                for (BrowserSite site : browsers.hooks()) browserMethods.add(featureSig(site.stock()));
                for (Method kept : browsers.kept()) browserMethods.add(featureSig(kept));
                featurePreserveTargets(clean, patched, m -> browserMethods.contains(featureSig(m)));
                break;
            case "skipBatchAlarm": featureOmittedSkipBatchAlarm(clean, patched); break;
            case "disableAnalytics":
                featureHostCalls(patched, ENDPOINT, Map.of());
                if (patched.containsKey(STATUS + "analyticsAddressMask()I")) requireFeature(featureConstant(patched, "analyticsAddressMask", "I") == 0,
                        "omitted analytics feature has nonzero address coverage");
                featurePreserveTargets(clean, patched, m -> holds(m, "/pigeon_nest", "/logging_client_events") || holds(m, LOGGING_URL)
                        || m.getName().equals("<init>") && holds(m, "analytics_endpoint"));
                break;
            case "disableVideoLooping": featureOmittedVideoLooping(clean, patched); break;
            case "fixPushRegistration": featureOmittedPushRegistration(clean, patched); break;
            case "holdToRepost": featureOmittedHoldToRepost(clean, patched); break;
            case "stripPhotoMetadata": featureOmittedPhotoMetadata(clean, patched); break;
            case "dontSaveRecentSearches": featureOmittedRecentSearches(clean, patched); break;
            case "hideNotificationPrompts": featureOmittedNotificationPrompts(clean, patched); break;
            case "restoreTrust":
                featureHostCalls(patched, SIGNERS, Map.of());
                featureHostCalls(patched, OPEN_REFUSED_TILE, Map.of());
                featurePreserveTargets(clean, patched, m -> !callSites(instructions(m), "Landroid/content/pm/SigningInfo;->getApkContentsSigners()[Landroid/content/pm/Signature;").isEmpty()
                        && !callSites(instructions(m), "Landroid/content/pm/SigningInfo;->getSigningCertificateHistory()[Landroid/content/pm/Signature;").isEmpty());
                Set<String> tiles = new HashSet<>();
                for (Method tile : featureShareTileLambdas(clean).lambdas()) tiles.add(featureSig(tile));
                featurePreserveTargets(clean, patched, m -> tiles.contains(featureSig(m)));
                break;
            case "returnRefresh": featureOmittedReturnRefresh(clean, patched); break;
            case "disableVideoAutoplay": featureOmittedVideoAutoplay(clean, patched); break;
            case "pureBlack": featureOmittedPureBlack(clean, patched); break;
            case "saveMedia": featureOmittedSaveMedia(clean, patched); break;
            case "filterComments": featureOmittedComments(patched); break;
            case "settingsRow": featureOmittedSettingsRow(clean, patched); break;
            default: throw new IllegalArgumentException("Unknown omitted feature " + feature);
        }
        if (feature.equals("hideAds") || feature.equals("hideSuggestedUsers") || feature.equals("hideLiveChats")) {
            boolean feed = false;
            for (String flag : List.of("hideAds", "hideSuggestedUsers", "hideLiveChats")) if (patched.containsKey(STATUS + flag + "()Z")) feed |= featureConstant(patched, flag, "Z") == 1;
            if (!feed) {
                featureHostCalls(patched, FILTER_PAGE, Map.of());
                featureFalseStub(patched, ADS + "itemMedia(Ljava/lang/Object;)Ljava/lang/Object;", true);
                featurePreserveTargets(clean, patched, m -> m.getDefiningClass().equals(FEED));
            }
            boolean unit = false;
            for (String flag : List.of("hideAds", "hideLiveChats")) if (patched.containsKey(STATUS + flag + "()Z")) unit |= featureConstant(patched, flag, "Z") == 1;
            if (!unit) {
                featureFalseStub(patched, ADS + "itemUnitType(Ljava/lang/Object;)Ljava/lang/Object;", true);
            }
        }
    }

    /**
     * Left out, Filter comments leaves the opened post's reply parser as Threads wrote it: the
     * host calls nothing of the extension.
     */
    private static void featureOmittedComments(Map<String, List<Method>> patched) {
        featureHostCalls(patched, COMMENTS + "filter(Ljava/util/List;)Ljava/util/List;", Map.of());
        featureHostCalls(patched, CAPTURE_REPLIES, Map.of());
        featureHostCalls(patched, LEGACY_CAPTURE_REPLIES, Map.of());
    }

    /**
     * The opened post's reply parser: the one method of the permalink screen's coordinator taking
     * the answer, the coordinator, two other objects and two flags, in any order (458's Redex puts
     * the coordinator after them), and answering an object.
     */
    private static Method featureRepliesParser(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> {
            if (!m.getDefiningClass().equals(PERMALINK_SCREEN) || !m.getReturnType().startsWith("L")) return false;
            List<String> types = m.getParameterTypes().stream().map(Object::toString).toList();
            return types.size() == 6 && Collections.frequency(types, REPLIES_RESPONSE) == 1
                    && Collections.frequency(types, PERMALINK_SCREEN) == 1 && Collections.frequency(types, "Z") == 2
                    && types.stream().filter(t -> t.startsWith("L")).count() == 4;
        }, "opened post's reply parser");
    }

    /**
     * Filter comments hands the reply list the opened post's parser reads to its own filter, once,
     * and the reads it writes into the extension answer Threads' own: the reply's posts, a post
     * inside a reply, the post's text, its caption and, where the extension carries it, the address
     * of its link preview. 458 drops the post's getters, so the last three read the post's data.
     */
    private static void featureComments(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        requireFeature(featureConstant(patched, "filterComments", "Z") == 1, "filter comments switch isn't on");
        Method parser = featureRepliesParser(clean);
        featureHostCalls(patched, COMMENTS + "filter(Ljava/util/List;)Ljava/util/List;", Map.of(featureSig(parser), 1));
        // The reads are checked where this build's extension carries them; an older one has none.
        if (patched.containsKey(COMMENTS + "threadItems(Ljava/lang/Object;)Ljava/util/List;")) {
            featureStubCalls(patched, COMMENTS + "threadItems(Ljava/lang/Object;)Ljava/util/List;", THREAD);
            featureStubCalls(patched, COMMENTS + "itemMedia(Ljava/lang/Object;)Ljava/lang/Object;", THREAD_ITEM);
            featureTextStub(patched);
            featureCaptionStub(patched);
            if (patched.containsKey(COMMENTS + "mediaLink(Ljava/lang/Object;)Ljava/lang/String;")) featureLinkStub(patched);
        }
        if (patched.containsKey(CAPTURE_REPLIES)) {
            featureRepliesCapture(patched, parser, CAPTURE_REPLIES);
            featureHostCalls(patched, LEGACY_CAPTURE_REPLIES, Map.of());
        } else if (patched.containsKey(LEGACY_CAPTURE_REPLIES)) {
            featureRepliesCapture(patched, parser, LEGACY_CAPTURE_REPLIES);
        }
    }

    /**
     * The answer and owning screen arrive at parser entry; nothing branches back into their
     * capture. The two reads return a thread's kept getId(), and the answer's thread then getId().
     */
    private static void featureRepliesCapture(Map<String, List<Method>> patched, Method parser, String capture) {
        featureHostCalls(patched, capture, Map.of(featureSig(parser), 1));
        Method hooked = featureMethod(patched, featureSig(parser));
        FeatureFlow flow = new FeatureFlow(hooked);
        List<Instruction> body = flow.layout.instructions;
        List<String> types = featureParams(hooked);
        int answer = featureParameterRegister(hooked, types.indexOf(REPLIES_RESPONSE));
        int prefix;
        if (capture.equals(CAPTURE_REPLIES)) {
            requireFeature(hooked.getImplementation().getRegisterCount() == parser.getImplementation().getRegisterCount(),
                    "the reply parser's register count changed");
            int screen = featureParameterRegister(hooked, types.indexOf(PERMALINK_SCREEN));
            prefix = featureObjectPair(capture, body, 0, answer, screen, new FeatureFlow(parser), 0);
        } else {
            requireFeature(!body.isEmpty() && body.get(0).getOpcode() == Opcode.INVOKE_STATIC_RANGE && reference(body.get(0)).equals(capture)
                    && Arrays.equals(invokeRegisters(body.get(0)), new int[]{answer}),
                    capture + " isn't the parser's first instruction on the answer's register v" + answer);
            prefix = 1;
        }
        for (int from = 0; from < body.size(); from++) {
            for (int to : flow.normal.get(from)) requireFeature(to >= prefix || to == from + 1,
                    "a branch in " + featureSig(parser) + " lands inside the reply capture");
            for (int to : flow.guarded.get(from)) requireFeature(to >= prefix,
                    "a handler in " + featureSig(parser) + " lands inside the reply capture");
        }
        String threadId = THREAD + "->getId()Ljava/lang/String;";
        boolean hasId = false;
        for (Method m : featureSaveClass(CLEAN_CLASSES, THREAD).getMethods()) {
            if (featureSig(m).equals(threadId)) hasId = true;
        }
        requireFeature(hasId, THREAD + " has no getId()");
        List<String> answerThreads = new ArrayList<>();
        for (Method m : featureSaveClass(CLEAN_CLASSES, REPLIES_RESPONSE).getMethods()) {
            if (m.getParameterTypes().isEmpty() && m.getReturnType().equals(THREAD)) answerThreads.add(featureSig(m));
        }
        requireFeature(answerThreads.size() == 1, "expected one thread getter on " + REPLIES_RESPONSE + ", found " + answerThreads);
        featureStubReads(patched, COMMENTS + "threadId(Ljava/lang/Object;)Ljava/lang/String;", THREAD, List.of(threadId));
        featureStubReads(patched, COMMENTS + "repliesRootId(Ljava/lang/Object;)Ljava/lang/String;", REPLIES_RESPONSE,
                List.of(answerThreads.get(0), threadId));
    }

    /** Whether the stub [signature] checks its argument is a [type] first, then calls exactly [calls], in order. */
    private static void featureStubReads(Map<String, List<Method>> patched, String signature, String type, List<String> calls) {
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        requireFeature(!stub.isEmpty() && stub.get(0).getOpcode() == Opcode.INSTANCE_OF && reference(stub.get(0)).equals(type),
                signature + " doesn't check its argument is a " + type + " first");
        List<String> called = new ArrayList<>();
        for (Instruction i : stub) {
            String r = reference(i);
            if (r.contains("->") && r.contains("(")) called.add(r);
        }
        requireFeature(called.equals(calls), signature + " calls " + called + ", expected " + calls);
    }

    /** A post's text: the field of the post's data holding it, and the text's String getter. */
    private record PostTextRead(Field field, Method body) {}

    /**
     * The post's text as Filter comments and Save read it: the one public field of the post's data
     * holding a [TEXT_WITH_ENTITIES], then that interface's one no-argument String getter.
     */
    private static PostTextRead featurePostTextRead(Map<String, List<ClassDef>> classes) {
        TreeModel post = featurePost();
        List<Field> fields = new ArrayList<>();
        for (Field f : featureSaveClass(classes, post.holder()).getInstanceFields()) {
            if (f.getType().equals(TEXT_WITH_ENTITIES) && AccessFlags.PUBLIC.isSet(f.getAccessFlags())) fields.add(f);
        }
        Field text = featureOne(fields, "the post's text field in " + post.holder() + ",");
        List<Method> bodies = new ArrayList<>();
        for (Method m : featureSaveClass(classes, TEXT_WITH_ENTITIES).getMethods()) {
            if (m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")) bodies.add(m);
        }
        return new PostTextRead(text, featureOne(bodies, "the text's no-argument String getter in " + TEXT_WITH_ENTITIES + ","));
    }

    /** A post's caption: the field of the post's data holding it, and the caption's text getter as a signature. */
    private record CaptionTextRead(FieldReference field, String getter) {}

    /**
     * The post's caption as Filter comments and Save read it. 456 had a helper in MediaExtKt doing
     * it, 457 copied it into every caller, and 458 drops the post's getters: the field of the
     * post's data the post answers "caption" with, an interface, then the String getter its Pando
     * models all answer by reading "text".
     */
    private static CaptionTextRead featureCaptionTextRead(Map<String, List<ClassDef>> classes) {
        FieldReference field = featureModelField(featurePost(), "caption", null);
        ClassDef caption = featureSaveClass(classes, field.getType());
        requireFeature(AccessFlags.INTERFACE.isSet(caption.getAccessFlags()), "the post holds its caption as " + field.getType() + ", not a caption interface");
        Set<String> getters = new HashSet<>();
        for (Method m : caption.getMethods()) if (m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")) getters.add(m.getName());
        Set<String> texts = new TreeSet<>();
        for (List<ClassDef> found : classes.values()) for (ClassDef cd : found) {
            if (!cd.getInterfaces().contains(caption.getType())) continue;
            for (Method m : cd.getMethods()) if (getters.contains(m.getName()) && featureReadsPandoString(m, "text")) texts.add(m.getName());
        }
        requireFeature(texts.size() == 1, "expected one \"text\" getter on " + caption.getType() + "'s Pando models, found " + texts);
        return new CaptionTextRead(field, caption.getType() + "->" + texts.iterator().next() + "()Ljava/lang/String;");
    }

    /** The post's text read the patch writes in, as [featurePostTextRead] finds it. */
    private static void featureTextStub(Map<String, List<Method>> patched) {
        String signature = COMMENTS + "mediaText(Ljava/lang/Object;)Ljava/lang/String;";
        PostTextRead text = featurePostTextRead(CLEAN_CLASSES);
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        int at = featureCommentsRead(stub, signature, featurePost(), text.field());
        featureCommentsCall(stub, at, signature, Opcode.INVOKE_INTERFACE, featureSig(text.body()));
    }

    /** The caption read the patch writes in, as [featureCaptionTextRead] finds it. */
    private static void featureCaptionStub(Map<String, List<Method>> patched) {
        String signature = COMMENTS + "mediaCaption(Ljava/lang/Object;)Ljava/lang/String;";
        CaptionTextRead caption = featureCaptionTextRead(CLEAN_CLASSES);
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        int at = featureCommentsRead(stub, signature, featurePost(), caption.field());
        featureCommentsCall(stub, at, signature, Opcode.INVOKE_INTERFACE, caption.getter());
    }

    /**
     * The link preview read the patch writes in: the field of the post's data the post answers
     * "text_post_app_info" with, its one no-argument link preview getter, then the preview's kept
     * getUrl().
     */
    private static void featureLinkStub(Map<String, List<Method>> patched) {
        String signature = COMMENTS + "mediaLink(Ljava/lang/Object;)Ljava/lang/String;";
        TreeModel post = featurePost();
        FieldReference info = featureModelField(post, "text_post_app_info", null);
        ClassDef infoClass = featureSaveClass(CLEAN_CLASSES, info.getType());
        List<Method> previews = new ArrayList<>();
        for (Method m : infoClass.getMethods()) if (m.getParameterTypes().isEmpty() && m.getReturnType().equals(LINK_PREVIEW)
                && !AccessFlags.STATIC.isSet(m.getAccessFlags())) previews.add(m);
        Method preview = featureOne(previews, "the info's no-argument link preview getter in " + info.getType() + ",");
        Opcode invoke = AccessFlags.INTERFACE.isSet(infoClass.getAccessFlags()) ? Opcode.INVOKE_INTERFACE : Opcode.INVOKE_VIRTUAL;
        List<Instruction> stub = instructions(featureMethod(patched, signature));
        int at = featureCommentsRead(stub, signature, post, info);
        featureCommentsCall(stub, at, signature, invoke, featureSig(preview));
        requireFeature(at + 3 < stub.size() && stub.get(at + 2).getOpcode() == Opcode.IF_EQZ
                && registerA(stub.get(at + 2)) == registerA(stub.get(at + 1)), signature + " doesn't check the link preview it read");
        featureCommentsCall(stub, at + 3, signature, Opcode.INVOKE_INTERFACE, LINK_PREVIEW + "->getUrl()Ljava/lang/String;");
    }

    /**
     * Where [stub] has read [field] off a post, as the patch writes it: the argument cast to the
     * post's model, the model's data off it, then [field] off the data into the same register, which
     * a null check guards. Answers the index after that check.
     */
    private static int featureCommentsRead(List<Instruction> stub, String signature, TreeModel post, FieldReference field) {
        for (int n = 0; n + 3 < stub.size(); n++) {
            Instruction cast = stub.get(n), data = stub.get(n + 1), read = stub.get(n + 2), check = stub.get(n + 3);
            if (cast.getOpcode() != Opcode.CHECK_CAST || !reference(cast).equals(post.type())) continue;
            if (data.getOpcode() != Opcode.IGET_OBJECT || !reference(data).equals(post.data().toString())
                    || ((TwoRegisterInstruction) data).getRegisterB() != registerA(cast)) continue;
            if (read.getOpcode() != Opcode.IGET_OBJECT || !reference(read).equals(field.toString())
                    || ((TwoRegisterInstruction) read).getRegisterB() != registerA(data)) continue;
            if (check.getOpcode() == Opcode.IF_EQZ && registerA(check) == registerA(read)) return n + 4;
        }
        throw new IllegalArgumentException(signature + " doesn't read " + post.data() + " then " + field + " off its post");
    }

    /** Whether [stub] calls [called] with [opcode] at [at], on the register the read before it left, and keeps the answer. */
    private static void featureCommentsCall(List<Instruction> stub, int at, String signature, Opcode opcode, String called) {
        int held = at >= 2 ? registerA(stub.get(at - 1)) : -1;
        requireFeature(at + 1 < stub.size() && stub.get(at).getOpcode() == opcode && reference(stub.get(at)).equals(called)
                && Arrays.equals(invokeRegisters(stub.get(at)), new int[]{held}) && stub.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                signature + " doesn't call " + called + " on what it read");
    }

    /** Whether [m] answers Pando's String field [field] and nothing else: the hash of its name, then the read. */
    private static boolean featureReadsPandoString(Method m, String field) {
        List<Instruction> body = instructions(m);
        if (body.size() != 4 || body.get(0).getOpcode() != Opcode.CONST
                || ((NarrowLiteralInstruction) body.get(0)).getNarrowLiteral() != field.hashCode()) return false;
        if (!(body.get(1) instanceof ReferenceInstruction) || !(((ReferenceInstruction) body.get(1)).getReference() instanceof MethodReference)) return false;
        MethodReference read = (MethodReference) ((ReferenceInstruction) body.get(1)).getReference();
        return read.getName().equals("getStringValueByHashCode") && featureParams(read).equals(List.of("I"))
                && read.getReturnType().equals("Ljava/lang/String;")
                && body.get(2).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(3).getOpcode() == Opcode.RETURN_OBJECT;
    }

    /** Whether the extension's stub [signature] still calls something on [definingClass], as the patch wrote it. */
    private static void featureStubCalls(Map<String, List<Method>> patched, String signature, String definingClass) {
        Method stub = featureMethod(patched, signature);
        boolean calls = instructions(stub).stream().map(DexDiff::reference)
                .anyMatch(r -> r.startsWith(definingClass + "->"));
        requireFeature(calls, signature + " doesn't call " + definingClass);
    }

    private static List<String> checkThreadsFeatures(File cleanApk, File patchedApk, Set<String> rules,
            Set<String> selected) throws Exception {
        Map<String, List<Method>> patched = featureMethods(patchedApk, null);
        Map<String, List<Method>> clean = null;
        Map<String, String> parents = new HashMap<>();
        boolean hasPayload = patched.keySet().stream().anyMatch(s -> s.startsWith(ADS)
                || s.startsWith(ENDPOINT.substring(0, ENDPOINT.indexOf("->") + 2))
                || s.startsWith(CLEAN_LINK.substring(0, CLEAN_LINK.indexOf("->") + 2))
                || s.startsWith(SIGNERS.substring(0, SIGNERS.indexOf("->") + 2)));
        List<String> findings = new ArrayList<>();
        if (selected != null) for (String feature : selected) if (!rules.contains(feature))
            findings.add("contract: selected feature has no contract: " + feature);
        for (String feature : rules) {
            try {
                // The settings row has no status: HushThreads settings adds it, and every other patch
                // depends on that one (verify-injected-registers.ps1 counts a selected patch's
                // dependencies as selected). Without a selection, the row belongs to every bundle
                // whose extension carries it, and a bundle whose extension has none came before the
                // row and is read as leaving it out, the way bundles from before Open links in browser are.
                if (feature.equals("settingsRow")) {
                    if (selected == null && !hasPayload) {
                        System.out.println("[diff] threads-feature " + feature + ": no feature payload");
                        continue;
                    }
                    boolean on = selected != null ? selected.contains(feature) : patched.containsKey(ADD_ROW);
                    if (on || hasPayload) {
                        if (clean == null) clean = featureMethods(cleanApk, parents);
                        if (on) featureSettingsRow(clean, patched, patchedApk);
                        else featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    }
                    System.out.println("[diff] threads-feature " + feature + ": " + (on ? "verified" : "omitted"));
                    continue;
                }
                boolean hasStatus = patched.containsKey(STATUS + feature + "()Z");
                if (!hasStatus && selected != null && !selected.contains(feature)) {
                    if (hasPayload) {
                        if (clean == null) clean = featureMethods(cleanApk, parents);
                        featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    }
                    System.out.println("[diff] threads-feature " + feature + ": omitted");
                    continue;
                }
                // Historical bundles predate these independently selectable families. Existing
                // families still require their statuses whenever an extension payload exists.
                if (!hasStatus && selected == null && (feature.equals("hideSuggestedUsers") || feature.equals("openLinksExternally")
                        || feature.equals("returnRefresh") || feature.equals("disableVideoAutoplay") || feature.equals("pureBlack")
                        || feature.equals("saveMedia") || LATER_FEATURES.contains(feature))) {
                    if (hasPayload) {
                        if (clean == null) clean = featureMethods(cleanApk, parents);
                        featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    }
                    System.out.println("[diff] threads-feature " + feature + ": omitted");
                    continue;
                }
                if (!hasStatus && selected == null && !hasPayload) {
                    System.out.println("[diff] threads-feature " + feature + ": no feature payload");
                    continue;
                }
                int flag = featureConstant(patched, feature, "Z");
                requireFeature(flag == 0 || flag == 1, feature + " status is not boolean");
                if (selected != null) requireFeature((flag == 1) == selected.contains(feature), feature + " status disagrees with the selected patches");
                if (flag == 0) {
                    if (clean == null) clean = featureMethods(cleanApk, parents);
                    featureOmitted(feature, clean, patched, cleanApk, patchedApk);
                    System.out.println("[diff] threads-feature " + feature + ": omitted");
                    continue;
                }
                if (clean == null) clean = featureMethods(cleanApk, parents);
                switch (feature) {
                    case "hideAds": featureFeed(clean, patched); break;
                    case "hideSuggestedUsers": featureSuggested(clean, patched, cleanApk, patchedApk); break;
                    case "hideLiveChats": featureLiveChats(clean, patched); break;
                    case "sanitizeSharingLinks": featureLinks(clean, patched, parents); break;
                    case "openLinksExternally": featureBrowser(clean, patched); break;
                    case "skipBatchAlarm": featureSkipBatchAlarm(clean, patched); break;
                    case "disableAnalytics": featureAnalytics(clean, patched); break;
                    case "restoreTrust": featureTrust(clean, patched); break;
                    case "disableVideoLooping": featureVideoLooping(clean, patched); break;
                    case "fixPushRegistration": featurePushRegistration(clean, patched); break;
                    case "holdToRepost": featureHoldToRepost(clean, patched); break;
                    case "stripPhotoMetadata": featurePhotoMetadata(clean, patched); break;
                    case "dontSaveRecentSearches": featureRecentSearches(clean, patched); break;
                    case "hideNotificationPrompts": featureNotificationPrompts(clean, patched); break;
                    case "returnRefresh": featureReturnRefresh(clean, patched); break;
                    case "disableVideoAutoplay": featureVideoAutoplay(clean, patched); break;
                    case "pureBlack": featurePureBlack(clean, patched); break;
                    case "saveMedia": featureSaveMedia(clean, patched, cleanApk, patchedApk); break;
                    case "filterComments": featureComments(clean, patched); break;
                    default: throw new IllegalArgumentException("Unknown feature " + feature);
                }
                featureScopedRules(feature, patched, cleanApk);
                System.out.println("[diff] threads-feature " + feature + ": verified");
            } catch (IllegalArgumentException | ClassCastException | IndexOutOfBoundsException ex) {
                findings.add("contract: " + feature + ": " + ex.getMessage());
            }
        }
        return findings;
    }

    /**
     * The features added after v0.0.19, whose status a bundle from before them doesn't have: without
     * a selection, such a bundle is read as leaving them out.
     */
    private static final Set<String> LATER_FEATURES = Set.of("hideLiveChats", "skipBatchAlarm", "disableVideoLooping", "fixPushRegistration", "dontSaveRecentSearches",
            "stripPhotoMetadata", "holdToRepost", "hideNotificationPrompts");

    /**
     * Holds the rules the contract file scopes to [feature] to a build its check found the feature
     * in, read off the patched build's methods the way structuralPass reads the others: a start-call,
     * next-call, sole-call or once-call rule picks its method among the host's by its strings and
     * shape, and a first-call outside rule reads the first call its method makes.
     */
    private static void featureScopedRules(String feature, Map<String, List<Method>> patched, File cleanApk) throws Exception {
        List<Contract> rules = SCOPED_RULES.getOrDefault(feature, List.of());
        if (rules.isEmpty()) return;
        List<Contract> picking = new ArrayList<>();
        Map<Contract, List<Holder>> holders = new LinkedHashMap<>();
        Set<String> strings = new HashSet<>();
        Map<String, List<String>> callers = new HashMap<>();
        for (Contract rule : rules) {
            if (!rule.picks()) continue;
            picking.add(rule);
            holders.put(rule, new ArrayList<>());
            strings.addAll(rule.strings);
            callers.put(rule.callee, new ArrayList<>());
        }
        if (!picking.isEmpty()) for (Map.Entry<String, List<Method>> e : patched.entrySet()) for (Method m : e.getValue()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            recordHolders(e.getKey(), m, picking, strings, holders);
            for (Instruction i : m.getImplementation().getInstructions()) {
                if (!(i instanceof ReferenceInstruction) || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
                List<String> calling = callers.get(((ReferenceInstruction) i).getReference().toString());
                if (calling != null && !calling.contains(e.getKey())) calling.add(e.getKey());
            }
        }
        List<String> findings = new ArrayList<>();
        for (Contract rule : rules) {
            if (rule.picks()) {
                checkPicked(rule, holders.get(rule), callers.get(rule.callee), cleanApk, findings);
                continue;
            }
            List<Method> stub = patched.getOrDefault(rule.callee, List.of());
            String call = stub.size() == 1 ? firstCallOutside(stub.get(0), rule.target) : null;
            String described = "contract first-call " + rule.callee + " outside " + rule.target;
            if (call == null) {
                System.out.println("[diff] " + described + ": " + stub.size() + " definitions");
                findings.add("contract: " + rule.callee + " has " + stub.size() + " definitions in the APK, not one");
            } else if (call.isEmpty()) {
                System.out.println("[diff] " + described + ": no call outside it before its first return");
                findings.add("contract: " + rule.callee + " returns before it calls a method outside " + rule.target
                        + ", so the patch didn't fill it");
            } else {
                System.out.println("[diff] " + described + ": calls " + call + " before its first return");
            }
        }
        requireFeature(findings.isEmpty(), String.join("; ", findings));
    }

    /** The register [m]'s parameter [index] arrives in, and `this` for -1, a long or a double taking two. */
    private static int featureParameterRegister(Method m, int index) {
        int at = m.getImplementation().getRegisterCount() - m.getParameterTypes().stream().mapToInt(DexDiff::slots).sum();
        if (index < 0) return at - 1;
        for (int p = 0; p < index; p++) at += slots(m.getParameterTypes().get(p));
        return at;
    }

    /** [stock] in the patched build as Threads shipped it: the same declaration, body, branches and handlers. */
    private static void featureShipped(Map<String, List<Method>> patched, Method stock) {
        featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(), "");
    }

    /** Disable video looping's extension call, and the two strings the video player's setLooping holds. */
    private static final String VIDEO_LOOP = "Lapp/morphe/extension/hushthreads/feed/VideoLooping;->loop(Z)Z";
    private static final String SET_LOOPING_TRACE = "HeroServicePlayer.setLooping", SET_LOOPING_NOTE = "Set Looping";

    /** The video player's setLooping, found as the patch finds it: the one instance (Z)V method holding both strings. */
    private static Method featureLoopingSite(Map<String, List<Method>> clean) {
        return featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && m.getParameterTypes().size() == 1 && m.getParameterTypes().get(0).toString().equals("Z")
                && holds(m, SET_LOOPING_TRACE, SET_LOOPING_NOTE), "the video player's setLooping");
    }

    /**
     * Disable video looping asks first thing in the video player's setLooping about the flag it was
     * handed, and puts the answer back in the flag's own register. Nothing else in the host asks.
     */
    private static void featureVideoLooping(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featureLoopingSite(clean);
        System.out.println("[diff] threads-feature disableVideoLooping: setLooping is " + featureSig(stock));
        featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(0, featureParameterRegister(stock, 0)), VIDEO_LOOP);
        featureHostCalls(patched, VIDEO_LOOP, Map.of(featureSig(stock), 1));
    }

    /** Left out, setLooping is as Threads shipped it and nothing in the host asks the extension. */
    private static void featureOmittedVideoLooping(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, VIDEO_LOOP, Map.of());
        featureShipped(patched, featureLoopingSite(clean));
    }

    /** Fix notification setup crash: the stand-in, the call it takes the place of, and the package only that sign-up names. */
    private static final String IMMUTABLE_BROADCAST = "Lapp/morphe/extension/hushthreads/misc/PushRegistration;->immutableBroadcast("
            + "Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;";
    private static final String GET_BROADCAST = "Landroid/app/PendingIntent;->getBroadcast("
            + "Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;";
    private static final String INVALID_PACKAGE = "com.google.example.invalidpackage";

    /** Firebase's legacy push sign-up, found as the patch finds it: the one host method holding [INVALID_PACKAGE], calling getBroadcast once. */
    private static Method featurePushSite(Map<String, List<Method>> clean) {
        Method signUp = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && holds(m, INVALID_PACKAGE),
                "the push sign-up holding \"" + INVALID_PACKAGE + "\"");
        requireFeature(callSites(instructions(signUp), GET_BROADCAST).size() == 1, featureSig(signUp) + " doesn't call getBroadcast once");
        return signUp;
    }

    /**
     * Fix notification setup crash sends the push sign-up's one getBroadcast to the extension, in
     * its place and on its registers, and changes nothing else there. Nothing else in the host calls
     * the stand-in.
     */
    private static void featurePushRegistration(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featurePushSite(clean);
        List<Instruction> body = instructions(stock);
        int call = callSites(body, GET_BROADCAST).get(0);
        Instruction original = body.get(call);
        System.out.println("[diff] threads-feature fixPushRegistration: the sign-up is " + featureSig(stock) + ", getBroadcast at " + call);
        FeatureSwap standIn = (now, at) -> {
            Instruction hook = now.get(at);
            requireFeature(hook.getOpcode() == (original instanceof RegisterRangeInstruction ? Opcode.INVOKE_STATIC_RANGE : Opcode.INVOKE_STATIC)
                    && reference(hook).equals(IMMUTABLE_BROADCAST) && callRegisters(hook).equals(callRegisters(original)),
                    featureSig(stock) + " doesn't hand getBroadcast's own registers to " + IMMUTABLE_BROADCAST + " in its place");
            return 1;
        };
        featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(), "", null, Map.of(call, standIn));
        featureHostCalls(patched, IMMUTABLE_BROADCAST, Map.of(featureSig(stock), 1));
    }

    /** Left out, the sign-up is as Threads shipped it and nothing in the host calls the stand-in. */
    private static void featureOmittedPushRegistration(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, IMMUTABLE_BROADCAST, Map.of());
        featureShipped(patched, featurePushSite(clean));
    }

    /** The code units [body] holds from [from] up to [to], not counting [to]. */
    private static int featureUnits(List<Instruction> body, int from, int to) {
        int units = 0;
        for (int n = from; n < to; n++) units += body.get(n).getCodeUnits();
        return units;
    }

    /** Whether [i] is an [opcode] test of [register] whose jump lands [units] code units on. */
    private static boolean featureBranch(Instruction i, Opcode opcode, int register, int units) {
        return i.getOpcode() == opcode && registerA(i) == register && ((OffsetInstruction) i).getCodeOffset() == units;
    }

    /** The host's methods loading [value]. */
    private static List<Method> featureHolders(Map<String, List<Method>> clean, String value) {
        List<Method> found = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().startsWith(OWN) && holds(m, value)) found.add(m);
        }
        return found;
    }

    /**
     * A question put first in a method, as the patches that let the extension stop one write it: the
     * extension's static boolean [asked], taking nothing, answered into v0, then a test of v0 by
     * [test] that jumps past [leave] to the method's own first instruction. Answers the hook's length.
     */
    private static FeatureInsert featureAskFirst(String signature, String asked, Opcode test, List<Opcode> leave) {
        return (now, at) -> {
            int end = at + 3 + leave.size();
            requireFeature(end <= now.size() && isStaticInvoke(now.get(at).getOpcode()) && reference(now.get(at)).equals(asked)
                    && invokeRegisters(now.get(at)).length == 0 && now.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                    && registerA(now.get(at + 1)) == 0, signature + " doesn't ask " + asked + " into v0 first thing");
            requireFeature(featureBranch(now.get(at + 2), test, 0, featureUnits(now, at + 2, end)),
                    signature + " doesn't go on to its own first instruction on " + asked + "'s " + (test == Opcode.IF_NEZ ? "yes" : "no"));
            for (int n = 0; n < leave.size(); n++) {
                requireFeature(now.get(at + 3 + n).getOpcode() == leave.get(n), signature + " leaves another way than "
                        + leave.stream().map(o -> o.name).toList() + " past " + asked);
            }
            return end - at;
        };
    }

    /** Don't save recent searches: the extension's question, and the strings, kept class and list calls its three sites are found by. */
    private static final String KEEP_SEARCH = "Lapp/morphe/extension/hushthreads/search/RecentSearches;->keep()Z";
    private static final String REGISTER_RECENT = "fbsearch/register_recent_search_click/";
    private static final List<String> REGISTER_PARAMETERS = List.of("Lcom/instagram/common/session/UserSession;", FEATURE_STRING, FEATURE_STRING, "I");
    private static final String RECENT_CACHE = "RecentSearchCache", RECENT_CACHE_FAILED = "Error saving recent searches. Clearing results.";
    private static final String MESSAGES_SEARCH = "Lcom/instagram/barcelona/messaging/search/data/BcnSlideSearchRepository;";
    private static final String LIST_ADD_AT = "Ljava/util/List;->add(ILjava/lang/Object;)V";
    private static final String ABSTRACT_LIST_ADD_AT = "Ljava/util/AbstractList;->add(ILjava/lang/Object;)V";

    /**
     * The three writes Don't save recent searches stops, found as the patch finds them: the method
     * sending [REGISTER_RECENT]; the recent searches cache's add, in the one class holding both
     * [RECENT_CACHE] and [RECENT_CACHE_FAILED], the instance (Object)V method putting the entry at
     * the top of its list; and the messages search's add in [MESSAGES_SEARCH], its one instance void
     * method doing the same.
     */
    private static List<Method> featureSearchSites(Map<String, List<Method>> clean) {
        Method register = featureOne(featureHolders(clean, REGISTER_RECENT), "the method sending \"" + REGISTER_RECENT + "\",");
        List<String> types = featureParams(register);
        requireFeature(register.getReturnType().equals("V") && types.size() >= REGISTER_PARAMETERS.size()
                && types.subList(0, REGISTER_PARAMETERS.size()).equals(REGISTER_PARAMETERS), featureSig(register) + " has another shape");
        Set<String> caches = new TreeSet<>();
        for (Method m : featureHolders(clean, RECENT_CACHE_FAILED)) caches.add(m.getDefiningClass());
        Set<String> named = new TreeSet<>();
        for (Method m : featureHolders(clean, RECENT_CACHE)) named.add(m.getDefiningClass());
        caches.retainAll(named);
        String cache = featureOne(new ArrayList<>(caches), "the recent searches cache holding \"" + RECENT_CACHE + "\" and \"" + RECENT_CACHE_FAILED + "\",");
        Method cacheAdd = featureTarget(clean, m -> m.getDefiningClass().equals(cache) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(List.of("Ljava/lang/Object;"))
                && !callSites(instructions(m), LIST_ADD_AT).isEmpty(), "the recent searches cache's add");
        Method messagesAdd = featureTarget(clean, m -> m.getDefiningClass().equals(MESSAGES_SEARCH) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && !callSites(instructions(m), ABSTRACT_LIST_ADD_AT).isEmpty(), "the messages search's add");
        return List.of(register, cacheAdd, messagesAdd);
    }

    /**
     * Don't save recent searches asks first thing in each of the three, into v0, and returns on a no
     * before anything is sent or saved. Nothing else in the host asks.
     */
    private static void featureRecentSearches(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        List<Method> sites = featureSearchSites(clean);
        Map<String, Integer> asked = new TreeMap<>();
        for (Method stock : sites) {
            String signature = featureSig(stock);
            asked.put(signature, 1);
            FeatureInsert ask = featureAskFirst(signature, KEEP_SEARCH, Opcode.IF_NEZ, List.of(Opcode.RETURN_VOID));
            featureBody(stock, featureMethod(patched, signature), 0, Map.of(), "", null, Map.of(0, ask));
        }
        System.out.println("[diff] threads-feature dontSaveRecentSearches: asked in " + asked.keySet());
        featureHostCalls(patched, KEEP_SEARCH, asked);
    }

    /** Left out, the three are as Threads shipped them and nothing in the host asks the extension. */
    private static void featureOmittedRecentSearches(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, KEEP_SEARCH, Map.of());
        for (Method stock : featureSearchSites(clean)) featureShipped(patched, stock);
    }

    private static final Set<Opcode> FEATURE_OBJECT_MOVES = Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    /** Strip photo location and camera data: the extension's calls, and the strings and kept class its sites are found by. */
    private static final String PHOTO_METADATA = "Lapp/morphe/extension/hushthreads/misc/PhotoMetadata;->";
    private static final String UPLOAD_PATH = PHOTO_METADATA + "uploadPath(Ljava/lang/String;)Ljava/lang/String;";
    private static final String PHOTO_LOCATION = PHOTO_METADATA + "photoLocation(Ljava/lang/Double;)Ljava/lang/Double;";
    private static final String SKIPS_CAMERA_DATA = PHOTO_METADATA + "skipsCameraData()Z";
    private static final String NO_FILE_PATH = "media file path null", PROVENANCE_FAILURE = "image_upload_provenance_serialization_failed",
            CAMERA_DATA_FAILURE = "Failed to read exif for shared photo", GPS_LATITUDE = "GPSLatitude";
    private static final String EXIF_IMAGE_DATA = "Lcom/instagram/creation/photo/util/shared/ExifImageData;";

    /**
     * Where Strip photo location and camera data hooks, found as the patch finds it: the file
     * uploader throwing [NO_FILE_PATH] and the register of its first String; the image uploader
     * logging [PROVENANCE_FAILURE] and the register of the String it makes a file of; the camera
     * details reader logging [CAMERA_DATA_FAILURE]; and the Exif reader asking for [GPS_LATITUDE],
     * with its two stores of a coordinate into an [EXIF_IMAGE_DATA], by index, and the register each stores.
     */
    private record PhotoSites(Method fileUploader, int filePath, Method imageUploader, int imagePath, Method cameraData,
            Method exifReader, Map<Integer, Integer> coordinates) {}

    private static PhotoSites featurePhotoSites(Map<String, List<Method>> clean) {
        Method file = featureOne(featureHolders(clean, NO_FILE_PATH), "the file uploader throwing \"" + NO_FILE_PATH + "\",");
        int fileString = featureParams(file).indexOf(FEATURE_STRING);
        requireFeature(fileString >= 0, featureSig(file) + " takes no String");
        Method image = featureOne(featureHolders(clean, PROVENANCE_FAILURE), "the image uploader logging \"" + PROVENANCE_FAILURE + "\",");
        Method camera = featureOne(featureHolders(clean, CAMERA_DATA_FAILURE), "the camera details reader logging \"" + CAMERA_DATA_FAILURE + "\",");
        requireFeature(AccessFlags.STATIC.isSet(camera.getAccessFlags()) && camera.getReturnType().equals("Ljava/util/HashMap;")
                && !camera.getParameterTypes().isEmpty() && camera.getParameterTypes().get(0).toString().equals(FEATURE_STRING),
                featureSig(camera) + " isn't a static reader taking the photo's path first and answering a HashMap");
        Method exif = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).contains(EXIF_IMAGE_DATA) && featureParams(m).contains(FEATURE_STRING)
                && holds(m, GPS_LATITUDE), "the photo Exif reader asking for " + GPS_LATITUDE);
        Map<Integer, Integer> stores = new TreeMap<>();
        List<Instruction> body = instructions(exif);
        for (int k = 0; k < body.size(); k++) {
            if (body.get(k).getOpcode() != Opcode.IPUT_OBJECT) continue;
            FieldReference field = (FieldReference) ((ReferenceInstruction) body.get(k)).getReference();
            if (field.getDefiningClass().equals(EXIF_IMAGE_DATA) && field.getType().equals("Ljava/lang/Double;")) stores.put(k, registerA(body.get(k)));
        }
        requireFeature(stores.size() == 2, featureSig(exif) + " stores " + stores.size() + " coordinates, not 2");
        return new PhotoSites(file, featureParameterRegister(file, fileString), image, featureImagePath(image), camera, exif, stores);
    }

    /**
     * The register of the String parameter the image uploader makes a file of: the one a static
     * String-to-File call is handed, as it is or through an object move made of it before the call.
     */
    private static int featureImagePath(Method image) {
        Map<Integer, Integer> strings = new HashMap<>();
        for (int p = 0; p < image.getParameterTypes().size(); p++) {
            if (image.getParameterTypes().get(p).toString().equals(FEATURE_STRING)) strings.put(featureParameterRegister(image, p), p);
        }
        List<Instruction> body = instructions(image);
        Set<Integer> made = new TreeSet<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            if (!isStaticInvoke(i.getOpcode())) continue;
            MethodReference called = callee(i);
            if (!featureParams(called).equals(List.of(FEATURE_STRING)) || !called.getReturnType().equals("Ljava/io/File;")) continue;
            int register = invokeRegisters(i)[0];
            Integer parameter = strings.get(register);
            for (int back = k - 1; parameter == null && back >= 0; back--) {
                Instruction writer = body.get(back);
                if (!featureWrites(writer, register)) continue;
                if (FEATURE_OBJECT_MOVES.contains(writer.getOpcode())) parameter = strings.get(((TwoRegisterInstruction) writer).getRegisterB());
                break;
            }
            if (parameter != null) made.add(parameter);
        }
        return featureParameterRegister(image, featureOne(new ArrayList<>(made), "the String " + featureSig(image) + " makes a file of"));
    }

    /**
     * Strip photo location and camera data asks for the path to upload first thing in both
     * uploaders, on the path's own register; asks first thing in the camera details reader and
     * answers an empty HashMap on a yes; and hands each coordinate the Exif reader stores to the
     * extension right before the store. Nothing else in the host calls any of the three.
     */
    private static void featurePhotoMetadata(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PhotoSites sites = featurePhotoSites(clean);
        String file = featureSig(sites.fileUploader()), image = featureSig(sites.imageUploader());
        String camera = featureSig(sites.cameraData()), exif = featureSig(sites.exifReader());
        System.out.println("[diff] threads-feature stripPhotoMetadata: uploaders " + file + " (v" + sites.filePath() + ") and " + image
                + " (v" + sites.imagePath() + "), camera details " + camera + ", coordinates " + sites.coordinates() + " of " + exif);
        featureBody(sites.fileUploader(), featureMethod(patched, file), 0, Map.of(0, sites.filePath()), UPLOAD_PATH);
        featureBody(sites.imageUploader(), featureMethod(patched, image), 0, Map.of(0, sites.imagePath()), UPLOAD_PATH);
        featureBody(sites.exifReader(), featureMethod(patched, exif), 0, sites.coordinates(), PHOTO_LOCATION);
        FeatureInsert empty = featureAskFirst(camera, SKIPS_CAMERA_DATA, Opcode.IF_EQZ,
                List.of(Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT));
        FeatureInsert emptyMap = (now, at) -> {
            int length = empty.check(now, at);
            requireFeature(reference(now.get(at + 3)).equals("Ljava/util/HashMap;") && registerA(now.get(at + 3)) == 0
                    && reference(now.get(at + 4)).equals("Ljava/util/HashMap;-><init>()V") && callRegisters(now.get(at + 4)).equals(List.of(0))
                    && registerA(now.get(at + 5)) == 0, camera + " doesn't answer a new empty HashMap in v0 on a yes");
            return length;
        };
        featureBody(sites.cameraData(), featureMethod(patched, camera), 0, Map.of(), "", null, Map.of(0, emptyMap));
        featureHostCalls(patched, UPLOAD_PATH, Map.of(file, 1, image, 1));
        featureHostCalls(patched, SKIPS_CAMERA_DATA, Map.of(camera, 1));
        featureHostCalls(patched, PHOTO_LOCATION, Map.of(exif, 2));
    }

    /** Left out, the four methods are as Threads shipped them and nothing in the host calls the extension's three. */
    private static void featureOmittedPhotoMetadata(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        for (String call : List.of(UPLOAD_PATH, SKIPS_CAMERA_DATA, PHOTO_LOCATION)) featureHostCalls(patched, call, Map.of());
        PhotoSites sites = featurePhotoSites(clean);
        for (Method stock : List.of(sites.fileUploader(), sites.imageUploader(), sites.cameraData(), sites.exifReader())) featureShipped(patched, stock);
    }

    private static final Set<Opcode> FEATURE_NARROW_MOVES = Set.of(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16);

    /** [signature], when the extension has it, still the empty stub it ships as: return-void, or a zero or null returned. */
    private static void featureStubShipped(Map<String, List<Method>> patched, String signature) {
        if (!patched.containsKey(signature)) return;
        List<Instruction> body = instructions(featureMethod(patched, signature));
        boolean shipped = body.size() == 1 ? body.get(0).getOpcode() == Opcode.RETURN_VOID
                : body.size() == 2 && body.get(0).getOpcode() == Opcode.CONST_4 && ((WideLiteralInstruction) body.get(0)).getWideLiteral() == 0
                        && (body.get(1).getOpcode() == Opcode.RETURN || body.get(1).getOpcode() == Opcode.RETURN_OBJECT)
                        && registerA(body.get(0)) == registerA(body.get(1));
        requireFeature(shipped, "omitted feature wrote " + signature);
    }

    /** Whether [body] runs exactly [opcodes], in order. */
    private static boolean featureRuns(List<Instruction> body, List<Opcode> opcodes) {
        return body.stream().map(Instruction::getOpcode).toList().equals(opcodes);
    }

    /** Hold to repost's extension class, its hook and the stubs the patch writes, and the strings Threads logs around the repost button. */
    private static final String HOLD_TO_REPOST = "Lapp/morphe/extension/hushthreads/feed/HoldToRepost;->";
    private static final String REPOST_HOLD = HOLD_TO_REPOST + "hold(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;ZZ)Z";
    private static final String REPOST_MENU_MODEL = HOLD_TO_REPOST + "repostMenuModel(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;";
    private static final String REPOST_POST = HOLD_TO_REPOST + "post(Ljava/lang/Object;)Ljava/lang/Object;";
    private static final String REPOST_ASKS_FIRST = HOLD_TO_REPOST + "asksFirst(Ljava/lang/Object;)Z";
    private static final String REPOST_ROWS = HOLD_TO_REPOST + "repostRows(Ljava/lang/Object;)Ljava/util/List;";
    private static final String REPOST_WITH = HOLD_TO_REPOST + "repostWith(Ljava/lang/Object;)V";
    private static final String REPOST_OPEN_MENU = HOLD_TO_REPOST + "openMenu(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Z)V";
    private static final List<String> REPOST_STUBS = List.of(REPOST_MENU_MODEL, REPOST_POST, REPOST_ASKS_FIRST, REPOST_ROWS,
            REPOST_WITH, REPOST_OPEN_MENU);
    private static final String REPOST_BUTTON_TAP = "barcelona_organic_repost_button_tap", REPOST_QUOTE = "quote",
            REPOST_MENU_TAP = "barcelona_organic_repost_tap", REPOST_MENU_ROW = "repost_menu_repost_button";
    private static final String POST_REPOSITORY = "Lcom/instagram/barcelona/feed/post/data/PostRepository;";

    /**
     * What Hold to repost reads, found as the patch finds it: the repost button's handler [tap], the
     * one method logging the button's tap; its [hold] beside it, taking the tap's kind, three
     * Strings and two flags and logging a quote; the repost menu's [model], the class logging a tap
     * on its Repost row; the model's [repost], its one static taking the model alone that calls the
     * post repository; and the menu's [factory], the class the menu's function builds whose one
     * no-argument method, [create], makes a model, with [factoryInit], the constructor the menu
     * builds it with (Redex can drop a trivial one, leaving Object's; 459's takes the factory's
     * fields).
     */
    private record RepostSites(Method tap, Method hold, String model, Method repost, String factory, String factoryInit,
            Method create) {}

    private static RepostSites featureRepostSites(Map<String, List<Method>> clean) {
        Method tap = featureOne(featureHolders(clean, REPOST_BUTTON_TAP), "the repost button's handler logging \"" + REPOST_BUTTON_TAP + "\",");
        List<String> types = featureParams(tap);
        requireFeature(!AccessFlags.STATIC.isSet(tap.getAccessFlags()) && tap.getReturnType().equals("V") && types.size() == 10
                && types.subList(0, 2).stream().allMatch(t -> t.startsWith("L") && !t.equals(FEATURE_STRING))
                && types.subList(2, 7).stream().allMatch(FEATURE_STRING::equals) && types.subList(7, 10).stream().allMatch("Z"::equals),
                featureSig(tap) + " isn't the tap's (kind, repost snapshot, five Strings, three booleans) void method");
        List<String> holdTypes = List.of(types.get(0), FEATURE_STRING, FEATURE_STRING, FEATURE_STRING, "Z", "Z");
        Method hold = featureTarget(clean, m -> m.getDefiningClass().equals(tap.getDefiningClass()) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(holdTypes) && holds(m, REPOST_QUOTE), "the repost button's hold");
        Set<String> models = new TreeSet<>();
        for (Method m : featureHolders(clean, REPOST_MENU_TAP)) models.add(m.getDefiningClass());
        String model = featureOne(new ArrayList<>(models), "the repost menu's model, the class logging \"" + REPOST_MENU_TAP + "\",");
        Method repost = featureTarget(clean, m -> m.getDefiningClass().equals(model) && AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(List.of(model))
                && instructions(m).stream().anyMatch(i -> reference(i).startsWith(POST_REPOSITORY + "->")), "the repost model's repost");
        // Keyed by the built class and the constructor the sheet calls on it, as the patch tells them apart.
        Map<List<String>, Method> factories = new HashMap<>();
        for (Method sheet : featureHolders(clean, REPOST_MENU_ROW)) {
            List<Instruction> code = instructions(sheet);
            for (int at = 0; at < code.size(); at++) {
                Instruction i = code.get(at);
                if (i.getOpcode() != Opcode.NEW_INSTANCE) continue;
                List<Method> creators = new ArrayList<>();
                for (ClassDef cd : CLEAN_CLASSES.getOrDefault(reference(i), List.of())) for (Method m : cd.getMethods()) {
                    if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getParameterTypes().isEmpty() && m.getReturnType().startsWith("L") && instructions(m).stream()
                            .anyMatch(x -> x.getOpcode() == Opcode.NEW_INSTANCE && reference(x).equals(model))) creators.add(m);
                }
                if (creators.size() != 1) continue;
                // The first constructor called on the new object or a copy still holding it: 459's
                // sheet copies it into a range first.
                Set<Integer> holders = new HashSet<>(List.of(registerA(i)));
                String init = null;
                for (int next = at + 1; next < code.size() && init == null; next++) {
                    Instruction call = code.get(next);
                    if ((call.getOpcode() == Opcode.INVOKE_DIRECT || call.getOpcode() == Opcode.INVOKE_DIRECT_RANGE)
                            && !callRegisters(call).isEmpty() && holders.contains(callRegisters(call).get(0))
                            && reference(call).contains("-><init>(")) {
                        init = reference(call);
                    } else if (call instanceof OneRegisterInstruction one && call.getOpcode().setsRegister()) {
                        boolean copied = (call.getOpcode() == Opcode.MOVE_OBJECT || call.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                                || call.getOpcode() == Opcode.MOVE_OBJECT_16) && holders.contains(((TwoRegisterInstruction) call).getRegisterB());
                        if (copied) holders.add(one.getRegisterA()); else holders.remove(one.getRegisterA());
                    }
                }
                if (init == null) continue;
                factories.put(List.of(reference(i), init), creators.get(0));
            }
        }
        List<String> factory = featureOne(new ArrayList<>(factories.keySet()), "the factory the repost menu builds its model with,");
        return new RepostSites(tap, hold, model, repost, factory.get(0), factory.get(1), factories.get(factory));
    }

    /**
     * Whether the model stub builds the factory the way the patch writes it: the handler's two reads
     * and the factory made, then through 458 the constructor taking nothing and three stores into the
     * factory, one of them the id, and on 459 one load per constructor argument into the registers
     * after the factory's (the id and the two reads once each, everything else null, zero or false)
     * and the constructor over that range; then the factory's create, answered.
     */
    private static boolean featureRepostModelBuilt(List<Instruction> model, Method stub, String handler, RepostSites sites) {
        if (model.size() < 8 || model.get(0).getOpcode() != Opcode.CHECK_CAST || !reference(model.get(0)).equals(handler)) return false;
        for (int n = 1; n <= 2; n++) {
            if (model.get(n).getOpcode() != Opcode.IGET_OBJECT || !reference(model.get(n)).startsWith(handler + "->")) return false;
        }
        if (model.get(3).getOpcode() != Opcode.NEW_INSTANCE || !reference(model.get(3)).equals(sites.factory())) return false;
        int built = registerA(model.get(3)), id = featureParameterRegister(stub, 1);
        String init = sites.factoryInit();
        List<String> takes = new ArrayList<>();
        String inside = init.substring(init.indexOf('(') + 1, init.indexOf(')'));
        for (int at = 0; at < inside.length(); ) {
            int end = at;
            while (inside.charAt(end) == '[') end++;
            end = inside.charAt(end) == 'L' ? inside.indexOf(';', end) + 1 : end + 1;
            takes.add(inside.substring(at, end));
            at = end;
        }
        int call;
        if (takes.isEmpty()) {
            if (model.size() != 11 || model.get(4).getOpcode() != Opcode.INVOKE_DIRECT || !reference(model.get(4)).equals(init)
                    || !callRegisters(model.get(4)).equals(List.of(built))) return false;
            List<Integer> stored = new ArrayList<>();
            for (int n = 5; n < 8; n++) {
                if (model.get(n).getOpcode() != Opcode.IPUT_OBJECT || !reference(model.get(n)).startsWith(sites.factory() + "->")) return false;
                stored.add(registerA(model.get(n)));
            }
            if (!stored.contains(id)) return false;
            call = 8;
        } else {
            Map<Integer, Integer> sources = new HashMap<>();
            int register = built + 1;
            for (int p = 0; p < takes.size(); p++) {
                Instruction load = model.get(4 + p);
                if (registerA(load) != register) return false;
                if (load.getOpcode() == Opcode.MOVE_OBJECT_FROM16) {
                    sources.merge(((TwoRegisterInstruction) load).getRegisterB(), 1, Integer::sum);
                } else if (!(load.getOpcode() == Opcode.CONST_16 || load.getOpcode() == Opcode.CONST_4 || load.getOpcode() == Opcode.CONST_WIDE_16)
                        || ((WideLiteralInstruction) load).getWideLiteral() != 0) {
                    return false;
                }
                register += slots(takes.get(p));
            }
            if (!sources.equals(Map.of(id, 1, registerA(model.get(1)), 1, registerA(model.get(2)), 1))) return false;
            Instruction construct = model.get(4 + takes.size());
            List<Integer> range = new ArrayList<>();
            for (int r = built; r < register; r++) range.add(r);
            if (construct.getOpcode() != Opcode.INVOKE_DIRECT_RANGE || !reference(construct).equals(init) || !callRegisters(construct).equals(range)) {
                return false;
            }
            call = 5 + takes.size();
            if (model.size() != call + 3) return false;
        }
        return model.get(call).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(model.get(call)).equals(featureSig(sites.create()))
                && callRegisters(model.get(call)).equals(List.of(built))
                && model.get(call + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && model.get(call + 2).getOpcode() == Opcode.RETURN_OBJECT;
    }

    /**
     * Hold to repost asks first thing in the repost button's hold, with the handler, the kind, the
     * post's id and the two flags copied into v0 to v4, and returns when the extension takes the
     * hold; nothing else in the host asks. The stubs it writes call what it found: the factory's
     * model, the model's own post and ask-first flag, the model's repost, and the handler's tap.
     */
    private static void featureHoldToRepost(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        RepostSites sites = featureRepostSites(clean);
        Method hold = sites.hold();
        String signature = featureSig(hold);
        System.out.println("[diff] threads-feature holdToRepost: the hold is " + signature + ", the model " + sites.model());
        // this, the kind, the post's id, whether Threads quotes, and the permalink flag.
        int[] copied = {-1, 0, 1, 4, 5};
        FeatureInsert ask = (now, at) -> {
            requireFeature(at + 9 <= now.size(), signature + " is too short for the hold's question");
            for (int n = 0; n < copied.length; n++) {
                Instruction move = now.get(at + n);
                requireFeature((n < 3 ? FEATURE_OBJECT_MOVES : FEATURE_NARROW_MOVES).contains(move.getOpcode()) && registerA(move) == n
                        && ((TwoRegisterInstruction) move).getRegisterB() == featureParameterRegister(hold, copied[n]),
                        signature + " doesn't copy its parameter " + copied[n] + " into v" + n + " for the hold's question");
            }
            Instruction call = now.get(at + 5);
            requireFeature(isStaticInvoke(call.getOpcode()) && reference(call).equals(REPOST_HOLD)
                    && callRegisters(call).equals(List.of(0, 1, 2, 3, 4)) && now.get(at + 6).getOpcode() == Opcode.MOVE_RESULT
                    && registerA(now.get(at + 6)) == 0, signature + " doesn't ask " + REPOST_HOLD + " on v0 to v4 into v0");
            requireFeature(featureBranch(now.get(at + 7), Opcode.IF_EQZ, 0, featureUnits(now, at + 7, at + 9))
                    && now.get(at + 8).getOpcode() == Opcode.RETURN_VOID, signature + " doesn't return on a yes and quote on a no");
            return 9;
        };
        featureBody(hold, featureMethod(patched, signature), 0, Map.of(), "", null, Map.of(0, ask));
        featureHostCalls(patched, REPOST_HOLD, Map.of(signature, 1));
        featureRepostStubs(patched, sites);
    }

    /**
     * The stubs Hold to repost writes, each as the patch writes it and calling or reading what it
     * found: the model built by the menu's factory for the handler, the model's post and ask-first
     * flag, the factory's own choice of the menu's repost row run on the post into a new list, the
     * model's repost, and the handler's tap with the arguments every layout passes it.
     */
    private static void featureRepostStubs(Map<String, List<Method>> patched, RepostSites sites) {
        String handler = sites.tap().getDefiningClass();
        Method withStub = featureMethod(patched, REPOST_WITH);
        List<Instruction> with = instructions(withStub);
        int model0 = featureParameterRegister(withStub, 0);
        requireFeature(featureRuns(with, List.of(Opcode.CHECK_CAST, Opcode.INVOKE_STATIC, Opcode.RETURN_VOID))
                && reference(with.get(0)).equals(sites.model()) && registerA(with.get(0)) == model0
                && reference(with.get(1)).equals(featureSig(sites.repost())) && callRegisters(with.get(1)).equals(List.of(model0)),
                REPOST_WITH + " doesn't run " + featureSig(sites.repost()) + " on the model it's handed");

        Method menuStub = featureMethod(patched, REPOST_OPEN_MENU);
        List<Instruction> menu = instructions(menuStub);
        // The kind, no repost snapshot (the tap only logs its event from one), the id, four nulls,
        // two yeses and the permalink flag.
        List<Opcode> opening = new ArrayList<>(List.of(Opcode.MOVE_OBJECT, Opcode.CHECK_CAST, Opcode.MOVE_OBJECT, Opcode.CHECK_CAST,
                Opcode.CONST_4, Opcode.MOVE_OBJECT));
        for (int n = 0; n < 6; n++) opening.add(Opcode.CONST_4);
        opening.addAll(List.of(Opcode.MOVE, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.RETURN_VOID));
        requireFeature(featureRuns(menu, opening) && reference(menu.get(1)).equals(handler)
                && reference(menu.get(3)).equals(sites.tap().getParameterTypes().get(0).toString())
                && registerA(menu.get(4)) == 2 && ((WideLiteralInstruction) menu.get(4)).getWideLiteral() == 0
                && registerA(menu.get(5)) == 3 && ((TwoRegisterInstruction) menu.get(5)).getRegisterB() == featureParameterRegister(menuStub, 2)
                && reference(menu.get(13)).equals(featureSig(sites.tap()))
                && callRegisters(menu.get(13)).equals(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10))
                && ((TwoRegisterInstruction) menu.get(12)).getRegisterB() == featureParameterRegister(menuStub, 3)
                && java.util.stream.IntStream.range(6, 12).allMatch(n -> registerA(menu.get(n)) == n - 2
                        && ((WideLiteralInstruction) menu.get(n)).getWideLiteral() == (n < 10 ? 0 : 1)),
                REPOST_OPEN_MENU + " doesn't call the handler's tap " + featureSig(sites.tap())
                        + " with the kind, no snapshot, the id, four nulls, two yeses and the permalink flag");

        Method modelStub = featureMethod(patched, REPOST_MENU_MODEL);
        List<Instruction> model = instructions(modelStub);
        requireFeature(featureRepostModelBuilt(model, modelStub, handler, sites),
                REPOST_MENU_MODEL + " doesn't build " + sites.factory() + " with " + sites.factoryInit() + " for the handler and the id, and answer its "
                        + featureSig(sites.create()));

        for (String read : List.of(REPOST_POST, REPOST_ASKS_FIRST)) {
            List<Instruction> body = instructions(featureMethod(patched, read));
            boolean post = read.equals(REPOST_POST);
            requireFeature(featureRuns(body, List.of(Opcode.CHECK_CAST, post ? Opcode.IGET_OBJECT : Opcode.IGET_BOOLEAN,
                    post ? Opcode.RETURN_OBJECT : Opcode.RETURN)) && reference(body.get(0)).equals(sites.model())
                    && reference(body.get(1)).startsWith(sites.model() + "->")
                    && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == registerA(body.get(0))
                    && registerA(body.get(2)) == registerA(body.get(1)), read + " doesn't read a field of the repost model off what it's handed");
        }

        // The post, the value the factory hands its row choice built again from it, then a new list,
        // the model's static adding the rows to it, and the list answered.
        List<Instruction> rows = instructions(featureMethod(patched, REPOST_ROWS));
        int n = rows.size();
        requireFeature(n >= 6 && rows.get(0).getOpcode() == Opcode.CHECK_CAST
                && rows.get(n - 4).getOpcode() == Opcode.NEW_INSTANCE && reference(rows.get(n - 4)).equals("Ljava/util/ArrayList;")
                && rows.get(n - 3).getOpcode() == Opcode.INVOKE_DIRECT && reference(rows.get(n - 3)).equals("Ljava/util/ArrayList;-><init>()V")
                && isStaticInvoke(rows.get(n - 2).getOpcode()) && reference(rows.get(n - 2)).startsWith(sites.model() + "->")
                && reference(rows.get(n - 2)).endsWith("Ljava/util/List;)V")
                && callRegisters(rows.get(n - 2)).size() == 2 && callRegisters(rows.get(n - 2)).get(1) == registerA(rows.get(n - 4))
                && rows.get(n - 1).getOpcode() == Opcode.RETURN_OBJECT && registerA(rows.get(n - 1)) == registerA(rows.get(n - 4))
                && rows.stream().noneMatch(i -> reference(i).endsWith(")Ljava/lang/Boolean;")),
                REPOST_ROWS + " doesn't run the repost model's row choice on the post into a new list it answers");
    }

    /** Left out, the hold is as Threads shipped it, nothing in the host asks the extension, and every stub is as it ships. */
    private static void featureOmittedHoldToRepost(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, REPOST_HOLD, Map.of());
        featureShipped(patched, featureRepostSites(clean).hold());
        for (String stub : REPOST_STUBS) featureStubShipped(patched, stub);
    }

    /** Hide notification prompts' two questions, and the strings the patch finds Threads' prompt checks by. */
    private static final String PROMPT_ACTIVITY = "Lapp/morphe/extension/hushthreads/notifications/NotificationPrompts;->activity(I)Z";
    private static final String PROMPT_PROMOTION = "Lapp/morphe/extension/hushthreads/notifications/NotificationPrompts;->promotion(I)Z";
    private static final String PACING_FILTER = "ThreadsReachabilityGlobalPacingFilter";
    private static final String PACING_LAST_DISMISS = "THREADS_REACHABILITY_LAST_DISMISS_TIMESTAMP";
    private static final String NOTIFICATION_PERMISSION = "android.permission.POST_NOTIFICATIONS";
    private static final Set<Opcode> FEATURE_INSTANCE_CALLS = Set.of(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE,
            Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE);

    /**
     * Where Threads decides on a "Turn on notifications" prompt: the promotions' pacing [filter],
     * whose one return at [filterReturn] hands back the pacer's answer in [filterAnswer], and
     * Activity's check [activity], whose branch at [activityCheck] reads the answer in [activityAnswer].
     */
    private record PromptSites(Method filter, int filterReturn, int filterAnswer, Method activity, int activityCheck, int activityAnswer) {}

    /** Whether [i] is a call on an object that takes nothing and answers a boolean, as a question to the pacer is. */
    private static boolean featureAsks(Instruction i) {
        return FEATURE_INSTANCE_CALLS.contains(i.getOpcode()) && ((ReferenceInstruction) i).getReference() instanceof MethodReference called
                && called.getParameterTypes().isEmpty() && called.getReturnType().equals("Z");
    }

    /** The register the move-result right after the call at [ask] in [body] takes the answer into, or -1 without one. */
    private static int featureAnswer(List<Instruction> body, int ask) {
        return ask + 1 < body.size() && body.get(ask + 1).getOpcode() == Opcode.MOVE_RESULT ? registerA(body.get(ask + 1)) : -1;
    }

    /**
     * Both checks, found as the patch finds them: the pacing filter is the one boolean method naming
     * [PACING_FILTER], with one question to a pacer that reads [PACING_LAST_DISMISS] and one return
     * of its answer; Activity's check is the one method reading [NOTIFICATION_PERMISSION] that asks
     * the same pacer, once, and branches on the answer right after.
     */
    private static PromptSites featurePromptSites(Map<String, List<Method>> clean) {
        Method filter = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && m.getReturnType().equals("Z")
                && holds(m, PACING_FILTER), "the reachability pacing filter naming \"" + PACING_FILTER + "\"");
        List<Instruction> filterBody = instructions(filter);
        List<Integer> asks = new ArrayList<>(), returns = new ArrayList<>();
        for (int k = 0; k < filterBody.size(); k++) {
            if (featureAsks(filterBody.get(k))) asks.add(k);
            if (filterBody.get(k).getOpcode() == Opcode.RETURN) returns.add(k);
        }
        requireFeature(asks.size() == 1 && returns.size() == 1, featureSig(filter) + " doesn't ask its pacer once and return once");
        MethodReference pacer = (MethodReference) ((ReferenceInstruction) filterBody.get(asks.get(0))).getReference();
        Method pacerBody = featureMethod(clean, featureSig(pacer));
        requireFeature(pacerBody.getImplementation() != null && !AccessFlags.STATIC.isSet(pacerBody.getAccessFlags())
                && holds(pacerBody, PACING_LAST_DISMISS), pacer + ", which the pacing filter asks, doesn't read \"" + PACING_LAST_DISMISS + "\"");
        int filterAnswer = featureAnswer(filterBody, asks.get(0));
        requireFeature(filterAnswer >= 0 && filterAnswer == registerA(filterBody.get(returns.get(0))),
                featureSig(filter) + " doesn't return the pacer's answer");

        java.util.function.Predicate<Instruction> asksPacer = i -> featureAsks(i)
                && ((ReferenceInstruction) i).getReference() instanceof MethodReference called
                && called.getDefiningClass().equals(pacer.getDefiningClass()) && called.getName().equals(pacer.getName());
        Method activity = featureTarget(clean, m -> !m.getDefiningClass().startsWith(OWN) && holds(m, NOTIFICATION_PERMISSION)
                && instructions(m).stream().anyMatch(asksPacer),
                "Activity's notification prompt check, reading \"" + NOTIFICATION_PERMISSION + "\" and asking the pacer");
        List<Instruction> activityBody = instructions(activity);
        List<Integer> activityAsks = new ArrayList<>();
        for (int k = 0; k < activityBody.size(); k++) if (asksPacer.test(activityBody.get(k))) activityAsks.add(k);
        requireFeature(activityAsks.size() == 1, featureSig(activity) + " asks the pacer " + activityAsks.size() + " times, not once");
        int ask = activityAsks.get(0), activityAnswer = featureAnswer(activityBody, ask);
        Instruction branch = ask + 2 < activityBody.size() ? activityBody.get(ask + 2) : null;
        requireFeature(activityAnswer >= 0 && branch != null && (branch.getOpcode() == Opcode.IF_EQZ || branch.getOpcode() == Opcode.IF_NEZ)
                && registerA(branch) == activityAnswer, featureSig(activity) + " doesn't branch on the pacer's answer right after asking");
        return new PromptSites(filter, returns.get(0), filterAnswer, activity, ask + 2, activityAnswer);
    }

    /**
     * Hide notification prompts hands each answer to the extension right where Threads acts on it:
     * at Activity's branch on the pacer's answer, which every path into that branch reaches first,
     * and at the pacing filter's one return. Each puts the extension's answer back in the answer's
     * own register. Nothing else in the host asks.
     */
    private static void featureNotificationPrompts(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PromptSites sites = featurePromptSites(clean);
        System.out.println("[diff] threads-feature hideNotificationPrompts: the pacing filter is " + featureSig(sites.filter())
                + ", Activity's check " + featureSig(sites.activity()));
        featureBody(sites.filter(), featureMethod(patched, featureSig(sites.filter())), 0,
                Map.of(sites.filterReturn(), sites.filterAnswer()), PROMPT_PROMOTION);
        featureBody(sites.activity(), featureMethod(patched, featureSig(sites.activity())), 0,
                Map.of(sites.activityCheck(), sites.activityAnswer()), PROMPT_ACTIVITY);
        featureHostCalls(patched, PROMPT_PROMOTION, Map.of(featureSig(sites.filter()), 1));
        featureHostCalls(patched, PROMPT_ACTIVITY, Map.of(featureSig(sites.activity()), 1));
    }

    /** Left out, both checks are as Threads shipped them and nothing in the host asks the extension. */
    private static void featureOmittedNotificationPrompts(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, PROMPT_PROMOTION, Map.of());
        featureHostCalls(patched, PROMPT_ACTIVITY, Map.of());
        PromptSites sites = featurePromptSites(clean);
        featureShipped(patched, sites.filter());
        featureShipped(patched, sites.activity());
    }

    private record BatchAlarmTarget(Method method, int insert, int register) {}

    private static BatchAlarmTarget featureBatchAlarmTarget(Map<String, List<Method>> clean) {
        Method stock = featureTarget(clean, m -> m.getReturnType().equals("V")
                && m.getParameterTypes().size() == 3 && m.getParameterTypes().get(2).toString().equals("I")
                && holds(m, "AnalyticsUploadAlarm", "action_batch_upload")
                && !holds(m, "action_upload_retry") && !holds(m, "WarmHeartbeat"), "analytics batch alarm");
        List<Instruction> body = instructions(stock);
        int label = -1;
        for (int k = 0; k < body.size(); k++) {
            if (reference(body.get(k)).equals("AnalyticsUploadAlarm")) {
                requireFeature(label < 0, "analytics batch alarm mentions AnalyticsUploadAlarm twice");
                label = k;
            }
        }
        int gate = label + 2;
        requireFeature(label >= 0 && gate + 3 < body.size()
                && body.get(gate - 1).getOpcode() == Opcode.IGET_BOOLEAN
                && body.get(gate).getOpcode() == Opcode.IF_NEZ
                && body.get(gate + 3).getOpcode() == Opcode.CONST_CLASS
                && reference(body.get(gate + 3)).equals("Lcom/instagram/analytics/uploadscheduler/AnalyticsUploadAlarmReceiver;"),
                "analytics batch alarm guard shape changed");
        int register = ((TwoRegisterInstruction) body.get(gate - 1)).getRegisterA();
        requireFeature(((OneRegisterInstruction) body.get(gate)).getRegisterA() == register,
                "analytics batch alarm guard reads another register");
        return new BatchAlarmTarget(stock, gate, register);
    }

    private static void featureSkipBatchAlarm(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        BatchAlarmTarget target = featureBatchAlarmTarget(clean);
        System.out.println("[diff] threads-feature skipBatchAlarm: " + featureSig(target.method())
                + " at " + target.insert() + " v" + target.register());
        featureBody(target.method(), featureMethod(patched, featureSig(target.method())), 0,
                Map.of(target.insert(), target.register()), SKIP_BATCH_ALARM);
        featureHostCalls(patched, SKIP_BATCH_ALARM, Map.of(featureSig(target.method()), 1));
    }

    private static void featureOmittedSkipBatchAlarm(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, SKIP_BATCH_ALARM, Map.of());
        featureShipped(patched, featureBatchAlarmTarget(clean).method());
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 4 || args.length > 7) {
            System.err.println("usage: DexDiff <cleanApk> <patchedApk> <reportFile> <removalAllowlist> [<contracts> [<signedBase|-> [<selectedFeatures|none>]]]");
            System.exit(2);
        }
        File clean = new File(args[0]);
        File patched = new File(args[1]);
        File allowlistFile = new File(args[3]);
        RemovalAllowlist allowlist = readRemovalAllowlist(allowlistFile);
        File contractFile = args.length > 4 ? new File(args[4]) : null;
        List<Contract> contracts = readContracts(contractFile);
        readNoteTable(contractFile);
        // The base.apk whose signer was checked, when the clean side is the bundle's merge.
        File signedBase = args.length > 5 && !args[5].equals("-") ? new File(args[5]) : null;
        Set<String> selectedFeatures = null;
        if (args.length > 6) {
            selectedFeatures = args[6].equals("none") ? Set.of() : new HashSet<>(Arrays.asList(args[6].split(",", -1)));
            if (!THREADS_FEATURES.containsAll(selectedFeatures)) throw new IllegalArgumentException("Unknown selected feature: " + args[6]);
        }
        List<String> baseMismatch = signedBase == null ? List.of() : rootDexMismatch(signedBase, clean);

        System.out.println("[diff] fingerprinting clean " + clean.getName());
        Map<String, String> before = fingerprintAll(clean);
        Set<String> beforeDexEntries = dexEntries(clean);
        System.out.println("[diff] " + before.size() + " methods");
        System.out.println("[diff] fingerprinting patched " + patched.getName());
        Map<String, String> after = fingerprintAll(patched);
        Set<String> afterDexEntries = dexEntries(patched);
        System.out.println("[diff] " + after.size() + " methods");
        System.out.println("[diff] signatures defined in more than one dex entry: clean " + multiplyDefined(before)
                + ", patched " + multiplyDefined(after));

        Set<String> changed = new TreeSet<>();
        Set<String> added = new TreeSet<>();
        for (Map.Entry<String, String> e : after.entrySet()) {
            String was = before.get(e.getKey());
            if (was == null) added.add(e.getKey());
            else if (!was.equals(e.getValue())) changed.add(e.getKey());
        }
        // A method gone from the patched APK, or one of its definitions gone while a copy in another
        // dex entry stays: a definition the clean build has more of than the patched one.
        Set<String> removed = new TreeSet<>();
        for (Map.Entry<String, String> e : before.entrySet()) {
            if (prints(after.get(e.getKey())).size() < prints(e.getValue()).size()) removed.add(e.getKey());
        }
        // The clean side is Meta's build, which carries none of the bundle's code. A merged bundle
        // carries no signature to prove that the way base.apk does, and a patched build on the clean
        // side would hide everything the bundle added.
        Set<String> cleanOwn = new TreeSet<>();
        for (String s : before.keySet()) if (s.startsWith(OWN)) cleanOwn.add(s);
        Set<String> removedDexEntries = new TreeSet<>(beforeDexEntries);
        removedDexEntries.removeAll(afterDexEntries);

        Set<String> rejectedRemoved = new TreeSet<>(removed);
        rejectedRemoved.removeAll(allowlist.methods);
        Set<String> rejectedDexEntries = new TreeSet<>(removedDexEntries);
        rejectedDexEntries.removeAll(allowlist.dexEntries);
        Set<String> staleAllowedMethods = new TreeSet<>(allowlist.methods);
        staleAllowedMethods.removeAll(removed);
        Set<String> staleAllowedDexEntries = new TreeSet<>(allowlist.dexEntries);
        staleAllowedDexEntries.removeAll(removedDexEntries);

        Set<String> ownAdded = new TreeSet<>();
        for (String s : added) if (s.startsWith(OWN)) ownAdded.add(s);

        System.out.println("[diff] host methods changed: " + changed.size());
        System.out.println("[diff] methods added: " + added.size()
                + " (" + ownAdded.size() + " under " + OWN + ")");
        System.out.println("[diff] methods removed: " + removed.size()
                + " (rejected " + rejectedRemoved.size() + ")");
        System.out.println("[diff] DEX entries removed: " + removedDexEntries.size()
                + " (rejected " + rejectedDexEntries.size() + ")");

        // A pair of files with nothing between them is not a clean bill of health, it is the wrong
        // pair of files. Both of these were reachable by pointing the run at one APK twice.
        int problems = 0;
        if (!baseMismatch.isEmpty()) {
            System.out.println("[diff] FAIL: the clean APK " + clean.getName() + " doesn't carry " + signedBase.getName()
                    + "'s code as it is: it " + String.join("; ", baseMismatch) + ". Meta's signer was checked on "
                    + signedBase.getName() + ", so this would compare against code nobody checked.");
            problems++;
        } else if (signedBase != null) {
            System.out.println("[diff] the clean APK carries " + signedBase.getName() + "'s classes*.dex byte for byte");
        }
        if (!cleanOwn.isEmpty()) {
            System.out.println("[diff] FAIL: the clean APK carries " + cleanOwn.size() + " method"
                    + (cleanOwn.size() == 1 ? "" : "s") + " under " + OWN + " (" + cleanOwn.iterator().next()
                    + (cleanOwn.size() == 1 ? "" : " first") + "), so it is a patched build, not the one the patch started from.");
            problems++;
        }
        if (changed.isEmpty()) {
            System.out.println("[diff] FAIL: no host method differs, so these two APKs are not a "
                    + "clean build and a patched build of it.");
            problems++;
        }
        if (ownAdded.isEmpty()) {
            System.out.println("[diff] FAIL: the patched APK carries no method under " + OWN
                    + ", so no extension code was added to it.");
            problems++;
        }
        if (!rejectedRemoved.isEmpty()) {
            System.out.println("[diff] FAIL: removed host methods are not allowed:");
            for (String method : rejectedRemoved) System.out.println("[diff]   " + method);
            problems += rejectedRemoved.size();
        }
        if (!rejectedDexEntries.isEmpty()) {
            System.out.println("[diff] FAIL: removed DEX entries are not allowed:");
            for (String entry : rejectedDexEntries) System.out.println("[diff]   " + entry);
            problems += rejectedDexEntries.size();
        }
        if (!staleAllowedMethods.isEmpty() || !staleAllowedDexEntries.isEmpty()) {
            System.out.println("[diff] FAIL: the removal allowlist contains entries this pair did not remove:");
            for (String method : staleAllowedMethods) System.out.println("[diff]   method " + method);
            for (String entry : staleAllowedDexEntries) System.out.println("[diff]   dex " + entry);
            problems += staleAllowedMethods.size() + staleAllowedDexEntries.size();
        }

        System.out.println("[diff] reading both bodies for the changed and added methods");
        Set<String> wanted = new TreeSet<>(changed);
        wanted.addAll(added);
        Map<String, List<List<String>>> beforeBodies = bodiesOf(clean, changed);
        Map<String, List<List<String>>> afterBodies = bodiesOf(patched, wanted);

        // Every method the patch wrote or touched, the host's and the bundle's alike: each
        // definition of it the clean build doesn't have.
        System.out.println("[diff] checking branches, invokes, parameters and try ranges of "
                + (changed.size() + added.size()) + " methods");
        Set<String> structuralWanted = new TreeSet<>(changed);
        structuralWanted.addAll(added);
        Map<String, List<String>> fresh = new HashMap<>();
        for (String s : structuralWanted) fresh.put(s, without(prints(after.get(s)), prints(before.get(s))));
        Map<String, List<String>> structural = structuralPass(patched, clean, structuralWanted, fresh, contracts);
        Set<String> featureRules = new TreeSet<>();
        for (Contract contract : contracts) if (contract.kind.equals("threads-feature")) featureRules.add(contract.callee);
        if (!featureRules.isEmpty() || selectedFeatures != null) {
            List<String> featureFindings = checkThreadsFeatures(clean, patched, featureRules, selectedFeatures);
            if (!featureFindings.isEmpty()) structural.computeIfAbsent("contract", k -> new ArrayList<>()).addAll(featureFindings);
        }
        int structuralCount = 0;
        for (Map.Entry<String, List<String>> e : structural.entrySet()) {
            for (String finding : e.getValue()) {
                structuralCount++;
                System.out.println("[diff] FAIL: " + finding
                        + (e.getKey().equals("contract") ? "" : "  in " + e.getKey()));
            }
        }
        System.out.println("[diff] structural findings: " + structuralCount);
        problems += structuralCount;

        PrintWriter report = new PrintWriter(args[2], "UTF-8");
        try {
            report.println("Methods a patched APK does not share with the clean build it came from.");
            report.println("clean:   " + clean.getAbsolutePath());
            report.println("patched: " + patched.getAbsolutePath());
            report.println("removal allowlist: " + allowlistFile.getAbsolutePath());
            report.println("contracts: " + (contractFile == null ? "none" : contractFile.getAbsolutePath()));
            report.println("changed=" + changed.size() + " added=" + added.size()
                    + " (own=" + ownAdded.size() + ") removed=" + removed.size()
                    + " removedDex=" + removedDexEntries.size());
            report.println();

            report.println("Structural findings: " + structuralCount);
            for (Map.Entry<String, List<String>> e : structural.entrySet()) {
                report.println("  " + e.getKey());
                for (String finding : e.getValue()) report.println("    FAIL  " + finding);
            }
            report.println();

            report.println("Removed methods:");
            for (String method : removed) {
                report.println((allowlist.methods.contains(method) ? "  allowed " : "  FAIL    ") + method);
            }
            report.println("Removed DEX entries:");
            for (String entry : removedDexEntries) {
                report.println((allowlist.dexEntries.contains(entry) ? "  allowed " : "  FAIL    ") + entry);
            }
            report.println("Stale removal allowlist entries:");
            for (String method : staleAllowedMethods) report.println("  FAIL    method " + method);
            for (String entry : staleAllowedDexEntries) report.println("  FAIL    dex " + entry);
            report.println();

            int overRegister = 0;
            int unreadable = 0;

            for (String s : changed) {
                // The definitions both builds have, body for body, are copies in other dex entries
                // the patch left alone. What's left on each side is paired in dex entry order.
                List<List<String>> cleanBodies = beforeBodies.getOrDefault(s, List.of());
                List<List<String>> patchedBodies = afterBodies.getOrDefault(s, List.of());
                List<List<String>> befores = without(cleanBodies, patchedBodies);
                List<List<String>> afters = without(patchedBodies, cleanBodies);
                int pairs = Math.max(befores.size(), afters.size());
                for (int k = 0; k < pairs; k++) {
                    List<String> b = k < befores.size() ? befores.get(k) : List.of();
                    List<String> a = k < afters.size() ? afters.get(k) : List.of();
                    int regsBefore = registersOf(b), regsAfter = registersOf(a);
                    report.println("==== " + s + (pairs == 1 ? "" : "  (definition " + (k + 1) + " of " + pairs + " that differ)"));
                    report.println("     registers " + regsBefore + " -> " + regsAfter
                            + ", instructions " + Math.max(0, b.size() - 1) + " -> " + Math.max(0, a.size() - 1));
                    if (regsAfter < 0 && !a.isEmpty()) {
                        // Nothing to hold the injected lines to. Silently skipping this was a hole:
                        // any method the second pass failed to render passed the check by default.
                        report.println("  !  no register count could be read for this method");
                        unreadable++;
                    }
                    List<String> onlyAfter = minus(a, b);
                    for (String line : minus(b, a)) report.println("  -  " + line);
                    for (String line : onlyAfter) {
                        int high = highestRegister(line);
                        boolean bad = high >= 0 && regsAfter >= 0 && high >= regsAfter;
                        if (bad) overRegister++;
                        report.println("  +  " + line + (bad ? "   <<< REGISTER >= registerCount" : ""));
                    }
                    report.println();
                }
            }

            // Added methods are where registers are chosen by hand rather than reused from the
            // host, which is exactly where an out-of-range one would come from: the extension's,
            // and the helpers a patch adds to one of the host app's own classes (the Facebook
            // sibling's story, reel and video downloads each added one). Only the extension's were
            // read here until 2026-09-26.
            // Each definition of one is read, in whichever dex entry it landed.
            for (String s : added) {
                for (List<String> a : afterBodies.getOrDefault(s, List.of())) {
                    int regsAfter = registersOf(a);
                    if (a.isEmpty()) continue;
                    List<String> offending = new ArrayList<>();
                    for (String line : a) {
                        if (line.startsWith("#")) continue;
                        int high = highestRegister(line);
                        if (high >= 0 && regsAfter >= 0 && high >= regsAfter) offending.add(line);
                    }
                    if (regsAfter < 0) {
                        report.println("==== added " + s);
                        report.println("  !  no register count could be read for this method");
                        unreadable++;
                    }
                    if (offending.isEmpty()) continue;
                    overRegister += offending.size();
                    report.println("==== added " + s);
                    report.println("     registers " + regsAfter);
                    for (String line : offending) {
                        report.println("  +  " + line + "   <<< REGISTER >= registerCount");
                    }
                    report.println();
                }
            }

            report.println("Lines naming a register at or above the method's register count: " + overRegister);
            report.println("Methods whose register count could not be read: " + unreadable);
            System.out.println("[diff] methods whose register count could not be read: " + unreadable);
            System.out.println("[diff] injected lines naming an out-of-range register: " + overRegister);
            if (unreadable != 0) problems++;
            if (overRegister != 0) problems++;
        } finally {
            report.close();
        }
        System.out.println("[diff] report written to " + args[2]);
        System.exit(problems == 0 ? 0 : 1);
    }

    /**
     * The register count the body declares, or -1 when the body was not read at all.
     *
     * <p>Zero is a real answer: a static method with no arguments and no locals declares no
     * registers, and R8's synthetic lambda bridges are full of them. Treating zero as "unknown"
     * flagged twenty-one of the bundle's own methods as unreadable when nothing was wrong.
     */
    private static int registersOf(List<String> body) {
        if (body.isEmpty() || !body.get(0).startsWith("# registers=")) return -1;
        return Integer.parseInt(body.get(0).substring("# registers=".length()));
    }

    /** Lines of a that are not in b, counting duplicates. */
    private static List<String> minus(List<String> a, List<String> b) {
        Map<String, Integer> pool = new HashMap<>();
        for (String s : b) pool.merge(s, 1, Integer::sum);
        List<String> out = new ArrayList<>();
        for (String s : a) {
            Integer left = pool.get(s);
            if (left != null && left > 0) pool.put(s, left - 1);
            else if (!s.startsWith("# registers=")) out.add(s);
        }
        return out;
    }

    /** The highest register the instruction touched, read back from the marker render() wrote. */
    private static int highestRegister(String line) {
        int at = line.lastIndexOf("|maxreg=");
        if (at < 0) return -1;
        return Integer.parseInt(line.substring(at + "|maxreg=".length()).trim());
    }
}
