import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.Annotation;
import com.android.tools.smali.dexlib2.iface.AnnotationElement;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.DexFile;
import com.android.tools.smali.dexlib2.iface.ExceptionHandler;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.MethodImplementation;
import com.android.tools.smali.dexlib2.iface.MethodParameter;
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
import com.android.tools.smali.dexlib2.iface.value.AnnotationEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.BooleanEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ByteEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.CharEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.DoubleEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.EncodedValue;
import com.android.tools.smali.dexlib2.iface.value.EnumEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.FieldEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.FloatEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.LongEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.MethodEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.NullEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.ShortEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;
import com.android.tools.smali.dexlib2.iface.value.TypeEncodedValue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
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
 * these catch the known shapes without a phone.
 *
 * <p>Given the bundle and the dex delta allowlist, every changed and added method is also held to
 * what accounts for it (DexDelta): a contract that validated it, the bundle's extension classes, or
 * a reviewed line listing the SHA-256 of what a selected patch writes there.
 *
 *   java -cp &lt;cli jar&gt; DexDiff.java &lt;cleanApk&gt; &lt;patchedApk&gt; &lt;reportFile&gt;
 *       &lt;removalAllowlist&gt; [&lt;contracts&gt; [&lt;signedBase&gt; [&lt;selectedPatches&gt;
 *       [&lt;bundle&gt; &lt;dexDeltaAllowlist&gt;]]]]
 */
public class DexDiff {

    /** Anything under here is the bundle's own code rather than the host's. */
    private static final String OWN = "Lapp/hushtumblr/extension/";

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
     *       registers the hook gets the wrong values.
     *   <li>"once-call &lt;method reference&gt; [in [static|instance] &lt;shape&gt;] holding &lt;string&gt;
     *       [&lt;string&gt; ...]": exactly one method outside the bundle's own code loads every one of
     *       the strings and has the shape, as for start-call. That method calls the method reference
     *       once, anywhere in its body, and no other host method calls it. For a hook that has to
     *       read what the method made first, so it can't come first, and follows no one call.
     * </ul>
     */
    /** The kind a first-call rule that names its class by GraphQL type is read into. */
    private static final String TYPED_FIRST_CALL = "first-call-typed";
    /** The kind a first-call rule that asks only for a call leaving a class prefix is read into. */
    private static final String OUTSIDE_FIRST_CALL = "first-call-outside";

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

        Contract(String kind, String callee, String target) {
            this(kind, callee, target, null, null, List.of(), null, null);
        }

        Contract(String kind, String callee, String target, String after, String replaced, List<String> strings,
                Boolean isStatic, String shape) {
            this.kind = kind;
            this.callee = callee;
            this.target = target;
            this.after = after;
            this.replaced = replaced;
            this.strings = strings;
            this.isStatic = isStatic;
            this.shape = shape;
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

    private static final Map<String, Integer> MUTATION_COLUMNS = Map.ofEntries(
            Map.entry("answers", 4), Map.entry("settings", 3), Map.entry("firebaseCertificate", 1), Map.entry("activityNotifications", 7), Map.entry("mutualActivity", 4), Map.entry("activityPaging", 3),
            Map.entry("settingsRow", 3), Map.entry("featureSwitch", 4), Map.entry("timelineList", 7), Map.entry("timelinePaging", 5),
            Map.entry("timelineCarousel", 3), Map.entry("paidPostBridge", 7), Map.entry("postJsonPresence", 3), Map.entry("imageDescriptions", 10), Map.entry("reviewPrompt", 3),
            Map.entry("crashReports", 3), Map.entry("krakenEvents", 6), Map.entry("blogNotificationReminder", 2), Map.entry("giftMessagePopup", 3), Map.entry("postLine", 6), Map.entry("videoLinkPress", 6), Map.entry("feedVideoTap", 4), Map.entry("fullScreenVideoFit", 2), Map.entry("imageSizes", 4), Map.entry("longPostRows", 6), Map.entry("exploreHeaderAd", 4), Map.entry("shareLinkTag", 5), Map.entry("longTrailRows", 4), Map.entry("longPostExpand", 17), Map.entry("fontChoice", 6),
            Map.entry("followButton", 7), Map.entry("tagBlogLinks", 8), Map.entry("footerButton", 3), Map.entry("postTags", 6),
            Map.entry("noteCounts", 9), Map.entry("notesTotal", 7), Map.entry("unreadDots", 8), Map.entry("nativeTimestamps", 6), Map.entry("bottomBarTabs", 3), Map.entry("startTab", 3), Map.entry("tagPress", 3), Map.entry("photoMenu", 10), Map.entry("seenPostRows", 3), Map.entry("rebloggedPosts", 6), Map.entry("exactReblog", 4),
            Map.entry("darkBackground", 9), Map.entry("storeButtons", 5), Map.entry("blazeButtons", 8), Map.entry("accountIdentity", 10),
            Map.entry("matureContent", 12), Map.entry("rootPostMutes", 9), Map.entry("dashboardPage", 9), Map.entry("mutualMarkers", 13),
            Map.entry("reblogSources", 5), Map.entry("imageLimit", 4), Map.entry("blogViewer", 5), Map.entry("photoUploads", 1), Map.entry("textScale", 4),
            Map.entry("readableText", 6), Map.entry("readableCounts", 7), Map.entry("darkControls", 5), Map.entry("longText", 12), Map.entry("sideMenuRows", 11),
            Map.entry("blogHeaderImages", 1), Map.entry("forYouTab", 3), Map.entry("dashboardTabRow", 4), Map.entry("replyKeyboard", 2),
            Map.entry("readerName", 2),
            Map.entry("readableTabs", 2), Map.entry("plainPostText", 3), Map.entry("quickTags", 3), Map.entry("postTextSelection", 3),
            Map.entry("nameBadges", 3), Map.entry("filteredCoverTags", 4), Map.entry("footerLayout", 4),
            Map.entry("avatarShapes", 4));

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
        if (at >= parts.length || !parts[at].equals("holding")) return null;
        List<String> strings = new ArrayList<>(Arrays.asList(parts).subList(at + 1, parts.length));
        if (strings.isEmpty() || new TreeSet<>(strings).size() != strings.size()) return null;
        return new Contract(kind, parts[1], String.join(" ", strings), after, replaced, strings, isStatic, shape);
    }

    private static List<Contract> readContracts(File file) throws Exception {
        List<Contract> contracts = new ArrayList<>();
        if (file == null) return contracts;
        if (!file.isFile()) throw new IllegalArgumentException("Contract file not found: " + file);
        int lineNumber = 0;
        for (String raw : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
            lineNumber++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            if (line.startsWith("family|") || line.startsWith("mutation|")) {
                String[] columns = line.split("\\|", -1);
                boolean family = columns[0].equals("family");
                int mutationValues = columns.length - 3;
                // A post bridge rule names one bridge or several, a guard and an SDK launch rule pairs of values.
                boolean validMutation = family || (columns[2].equals("guard") || columns[2].equals("sdkStartup")
                        ? mutationValues >= 2 && mutationValues % 2 == 0
                        : columns[2].equals("postBridge") ? mutationValues >= 1
                        : MUTATION_COLUMNS.getOrDefault(columns[2], -1) == mutationValues);
                // A family's capability column may be empty: a manifest-only patch changes no bytecode.
                if ((family && columns.length != 4) || (!family && columns.length < 4)
                        || Arrays.stream(columns).limit(family ? 3 : columns.length).anyMatch(String::isBlank)
                        || !columns[1].matches("[A-Za-z][A-Za-z0-9]*(,[A-Za-z][A-Za-z0-9]*)*")
                        || (family && !columns[3].matches("([A-Za-z][A-Za-z0-9]*(,[A-Za-z][A-Za-z0-9]*)*)?"))
                        || !validMutation) {
                    throw new IllegalArgumentException("Invalid contract line " + lineNumber + ": invalid feature columns");
                }
                contracts.add(new Contract(columns[0], columns[1], columns[2], null, null,
                        Arrays.asList(columns).subList(3, columns.length), null, null));
                continue;
            }
            String[] parts = line.split("\\s+");
            String form = PICKED_FORMS.get(parts[0]);
            if (form != null) {
                Contract picked = readPicked(parts);
                if (picked == null) {
                    throw new IllegalArgumentException("Invalid contract line " + lineNumber + ": expected " + form
                            + " [in [static|instance] <(parameters)return>] holding <string> [<string> ...]");
                }
                contracts.add(picked);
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
        // no-call: the package prefix whose classes may call the method, and the methods of every
        // other class that do.
        Map<String, String> noCallInside = new HashMap<>();
        Map<String, List<String>> noCallSites = new LinkedHashMap<>();
        for (Contract contract : contracts) {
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
            } else if (contract.picks()) {
                pickRules.add(contract);
                holders.put(contract, new ArrayList<>());
                pickStrings.addAll(contract.strings);
                hookCallers.put(contract.callee, new ArrayList<>());
            }
        }
        MultiDexContainer<? extends DexFile> container =
                DexFileFactory.loadDexContainer(apk, null);
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
                for (Method m : cd.getMethods()) {
                    String s = sig(cd, m);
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
        List<String> contractFindings = new ArrayList<>();
        for (Contract contract : contracts) {
            if (contract.kind.equals("family") || contract.kind.equals("mutation")) continue;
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
        } else if (!callSites(body, contract.replaced).isEmpty()) {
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

    /** The registers an invoke passes, in order, as a list. */
    private static List<Integer> callRegisters(Instruction i) {
        List<Integer> registers = new ArrayList<>();
        for (int register : invokeRegisters(i)) registers.add(register);
        return registers;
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
        MultiDexContainer<? extends DexFile> container = DexFileFactory.loadDexContainer(clean, null);
        for (String entry : container.getDexEntryNames()) {
            for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
                if (!cd.getType().equals(type)) continue;
                for (Method m : cd.getMethods()) {
                    if (!sig(cd, m).equals(method)) continue;
                    List<Instruction> body = instructions(m);
                    for (int at : callSites(body, callee)) calls.add(callRegisters(body.get(at)));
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
                DexFileFactory.loadDexContainer(apk, null);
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
                DexFileFactory.loadDexContainer(apk, null);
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
     * <p>The comparison reads a bundle's merge, which carries no signature, while Tumblr's signer is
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
                DexFileFactory.loadDexContainer(apk, null);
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

    /** Compiled contracts use the clean target, never a hook's own presence, to locate callers. */
    private static final class FeatureIndex {
        final Map<String, ClassDef> classes = new LinkedHashMap<>();
        final Map<String, Method> methods = new LinkedHashMap<>();
        final Set<String> duplicates = new HashSet<>();
        /** Every definition of a class defined more than once, in dex entry order. */
        final Map<String, List<ClassDef>> copies = new HashMap<>();
        final Map<String, Set<String>> texts = new HashMap<>();
        final Map<String, Set<String>> classTexts = new HashMap<>();
        final Map<String, List<FeatureSite>> ownCalls = new LinkedHashMap<>();

        FeatureIndex(File apk) throws Exception {
            MultiDexContainer<? extends DexFile> container = DexFileFactory.loadDexContainer(apk, null);
            for (String entry : container.getDexEntryNames()) for (ClassDef cd : container.getEntry(entry).getDexFile().getClasses()) {
                ClassDef first = classes.putIfAbsent(cd.getType(), cd);
                if (first != null) {
                    duplicates.add(cd.getType());
                    copies.computeIfAbsent(cd.getType(), k -> new ArrayList<>(List.of(first))).add(cd);
                }
                for (Method m : cd.getMethods()) {
                    String key = m.toString();
                    if (methods.putIfAbsent(key, m) != null) duplicates.add(key);
                    Set<String> strings = new HashSet<>();
                    if (m.getImplementation() != null) {
                        int at = 0;
                        for (Instruction i : m.getImplementation().getInstructions()) {
                            Reference r = reference(i);
                            if (r instanceof StringReference) strings.add(((StringReference) r).getString());
                            if (!cd.getType().startsWith(OWN) && r instanceof MethodReference && r.toString().startsWith(OWN)) {
                                ownCalls.computeIfAbsent(r.toString(), k -> new ArrayList<>()).add(new FeatureSite(m, at));
                            }
                            at++;
                        }
                    }
                    texts.put(key, strings);
                    classTexts.computeIfAbsent(cd.getType(), k -> new HashSet<>()).addAll(strings);
                }
            }
        }

        List<Method> holding(String text) {
            List<Method> out = new ArrayList<>();
            for (Method m : methods.values()) if (!m.getDefiningClass().startsWith(OWN)
                    && texts.get(m.toString()).contains(text)) out.add(m);
            return out;
        }

        List<ClassDef> classesHolding(String text) {
            List<ClassDef> out = new ArrayList<>();
            for (ClassDef cd : classes.values()) if (!cd.getType().startsWith(OWN)
                    && classTexts.getOrDefault(cd.getType(), Set.of()).contains(text)) out.add(cd);
            return out;
        }
    }

    private static final class FeatureSite {
        final Method method;
        final int at;
        FeatureSite(Method method, int at) { this.method = method; this.at = at; }
        String key() { return method + "@" + at; }
    }

    private static final class FeatureEdits {
        final Set<Integer> removed = new HashSet<>();
        final Map<Integer, Instruction> replacements = new HashMap<>();
        final Set<Integer> validatedTryBlocks = new HashSet<>();
    }

    /**
     * A body as FeatureCheck compares it: each instruction rendered with branch, switch and handler
     * targets as instruction positions, const-string/jumbo as const-string, a goto of any width as
     * goto, and no nops, so a body the rebuild only re-encoded reads as the same body. [e] leaves
     * out what a validated edit removed and reads the call a hook replaced in its place, and
     * [badRoute] hears of an original branch or handler routed into the middle of an edit.
     */
    private static List<String> normalizedBody(Method m, FeatureEdits e, java.util.function.Consumer<String> badRoute) {
        List<String> out = new ArrayList<>();
        if (m == null || m.getImplementation() == null) return out;
        Layout layout = new Layout(m.getImplementation());
        Map<Integer, Integer> positions = new HashMap<>();
        int position = 0;
        for (int at = 0; at < layout.instructions.size(); at++) {
            positions.put(layout.addresses.get(at), position);
            if ((e == null || !e.removed.contains(at)) && layout.instructions.get(at).getOpcode() != Opcode.NOP) position++;
        }
        positions.put(layout.size, position);
        Map<Integer, Integer> switches = new HashMap<>();
        for (int at = 0; at < layout.instructions.size(); at++) {
            Instruction i = layout.instructions.get(at);
            if ((i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) && i instanceof OffsetInstruction)
                switches.put(layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset(), layout.addresses.get(at));
        }
        for (int at = 0; at < layout.instructions.size(); at++) {
            if (e != null && e.removed.contains(at)) continue;
            Instruction i = e == null ? layout.instructions.get(at) : e.replacements.getOrDefault(at, layout.instructions.get(at));
            if (i.getOpcode() == Opcode.NOP) continue;
            String text = render(i).replace("const-string/jumbo", "const-string");
            if (i instanceof OffsetInstruction) {
                String raw = String.format("%+d", ((OffsetInstruction) i).getCodeOffset());
                int target = layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset();
                text = text.replace(", " + raw + " |maxreg=", ", target=" + originalTarget(m, layout, e, positions, target, badRoute) + " |maxreg=");
                if (i.getOpcode().name.startsWith("goto")) text = text.replaceFirst("goto(?:/16|/32)?", "goto");
            }
            if (i instanceof SwitchPayload) {
                text = i.getOpcode().name;
                Integer owner = switches.get(layout.addresses.get(at));
                for (SwitchElement element : ((SwitchPayload) i).getSwitchElements()) text += " " + element.getKey() + "->" + (owner == null ? "missing" : originalTarget(m, layout, e, positions, owner + element.getOffset(), badRoute));
            }
            out.add(text);
        }
        int tryIndex = 0;
        for (TryBlock<? extends ExceptionHandler> block : m.getImplementation().getTryBlocks()) {
            if (e != null && e.validatedTryBlocks.contains(tryIndex++)) continue;
            String text = "try " + positions.get(block.getStartCodeAddress()) + ":" + positions.get(block.getStartCodeAddress() + block.getCodeUnitCount());
            for (ExceptionHandler handler : block.getExceptionHandlers()) text += " " + handler.getExceptionType() + "->" + originalTarget(m, layout, e, positions, handler.getHandlerCodeAddress(), badRoute);
            out.add(text);
        }
        return out;
    }

    private static Integer originalTarget(Method m, Layout layout, FeatureEdits e, Map<Integer, Integer> positions, int target,
            java.util.function.Consumer<String> badRoute) {
        if (e != null) {
            int index = layout.addresses.indexOf(target);
            if (index > 0 && e.removed.contains(index) && e.removed.contains(index - 1))
                badRoute.accept(m + " routes an original branch or handler into the middle of an injected block");
        }
        return positions.get(target);
    }

    /** Executable successors, including switch cases and only the handlers an instruction can reach. */
    private static final class FeatureFlow {
        final Layout layout;
        final int registers;
        final Map<Integer, Object> parameters = new HashMap<>();
        final List<List<Integer>> normal = new ArrayList<>();
        final List<List<Integer>> handlers = new ArrayList<>();
        final Map<Integer, Integer> indexAt = new HashMap<>();
        final BitSet loopEntries = new BitSet();

        FeatureFlow(Method m) {
            layout = new Layout(m.getImplementation());
            registers = m.getImplementation().getRegisterCount();
            int parameter = registers;
            List<? extends CharSequence> types = m.getParameterTypes();
            for (int n = types.size() - 1; n >= 0; n--) {
                String type = types.get(n).toString();
                boolean wide = type.equals("J") || type.equals("D");
                parameter -= wide ? 2 : 1;
                if (parameter < 0) break; // Structural validation reports malformed parameter layouts.
                if (wide) {
                    parameters.put(parameter, new WideValue(null, parameter));
                    parameters.put(parameter + 1, new HighHalf(parameter));
                } else if (type.startsWith("L") || type.startsWith("[")) parameters.put(parameter, new ObjectValue(parameter, false));
            }
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && parameter > 0) parameters.put(parameter - 1, new ObjectValue(parameter - 1, true));
            for (int at = 0; at < layout.instructions.size(); at++) indexAt.put(layout.addresses.get(at), at);
            for (int at = 0; at < layout.instructions.size(); at++) {
                Instruction i = layout.instructions.get(at);
                int address = layout.addresses.get(at);
                List<Integer> next = new ArrayList<>();
                List<Integer> caught = new ArrayList<>();
                if (i.getOpcode().canContinue()) add(next, address + i.getCodeUnits());
                if (i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA) {
                    int target = address + ((OffsetInstruction) i).getCodeOffset();
                    if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                        Instruction payload = layout.byAddress.get(target);
                        if (payload instanceof SwitchPayload) for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements())
                            add(next, address + element.getOffset());
                    } else add(next, target);
                }
                if (i.getOpcode().canThrow()) for (TryBlock<? extends ExceptionHandler> block : m.getImplementation().getTryBlocks()) {
                    if (address < block.getStartCodeAddress() || address >= block.getStartCodeAddress() + block.getCodeUnitCount()) continue;
                    for (ExceptionHandler handler : block.getExceptionHandlers()) add(caught, handler.getHandlerCodeAddress());
                }
                normal.add(next);
                handlers.add(caught);
                for (int target : next) if (target <= at) loopEntries.set(target);
            }
        }

        void add(List<Integer> into, int address) {
            Integer index = indexAt.get(address);
            if (index != null && !isPayload(layout.instructions.get(index))) into.add(index);
        }

        BitSet reachable(int start, boolean exceptions) {
            BitSet reached = new BitSet();
            Deque<Integer> work = new ArrayDeque<>();
            if (start >= 0 && start < normal.size()) work.add(start);
            while (!work.isEmpty()) {
                int at = work.poll();
                if (reached.get(at)) continue;
                reached.set(at);
                work.addAll(normal.get(at));
                if (exceptions) work.addAll(handlers.get(at));
            }
            return reached;
        }

        private record ObjectValue(int alias, boolean nonNull) {}
        private record WideValue(Long bits, int alias) {}
        private record HighHalf(int low) {}
        private record ControlState(int at, Map<Integer, Object> values, boolean controlled) {}
        private record ControlPoint(int at, boolean controlled) {}

        static int valueRegister(Instruction i) { return ((OneRegisterInstruction) i).getRegisterA(); }

        /** Normal paths after this control answers false. Unknown inputs explore both arms, not a proof of all paths. */
        BitSet afterControl(int call) {
            List<Instruction> body = layout.instructions;
            Reference ref = reference(body.get(call));
            if (!(ref instanceof MethodReference) || !((MethodReference) ref).getReturnType().equals("Z")
                    || call + 1 >= body.size() || body.get(call + 1).getOpcode() != Opcode.MOVE_RESULT)
                return reachable(call + 1, false);
            BitSet reached = new BitSet();
            Set<ControlState> seen = new HashSet<>();
            Map<ControlPoint, Map<Integer, Object>> loops = new HashMap<>();
            Deque<ControlState> work = new ArrayDeque<>();
            work.add(new ControlState(0, Map.copyOf(parameters), false));
            while (!work.isEmpty()) {
                ControlState state = work.poll();
                if (loopEntries.get(state.at)) {
                    ControlPoint point = new ControlPoint(state.at, state.controlled);
                    Map<Integer, Object> previous = loops.get(point);
                    // A changing loop value becomes unknown once and stays unknown. Stable booleans survive.
                    Map<Integer, Object> joined = new HashMap<>(previous == null ? state.values : previous);
                    Map<Integer, Object> incoming = state.values;
                    joined.entrySet().removeIf(entry -> {
                        Object before = entry.getValue(), after = incoming.get(entry.getKey());
                        if (before.equals(after)) return false;
                        if ((before instanceof ObjectValue || Integer.valueOf(0).equals(before))
                                && (after instanceof ObjectValue || Integer.valueOf(0).equals(after))) {
                            entry.setValue(new ObjectValue(-1, before instanceof ObjectValue a && a.nonNull
                                    && after instanceof ObjectValue b && b.nonNull));
                            return false;
                        }
                        if (before instanceof WideValue && after instanceof WideValue) {
                            entry.setValue(new WideValue(null, -1));
                            return false;
                        }
                        return true;
                    });
                    Map<Integer, Object> values = Map.copyOf(joined);
                    loops.put(point, values);
                    state = new ControlState(state.at, values, state.controlled);
                }
                if (!seen.add(state)) continue;
                int at = state.at;
                Instruction i = body.get(at);
                boolean controlled = state.controlled || at == call + 1;
                if (controlled) reached.set(at);
                Map<Integer, Object> values = state.values;
                if (i.getOpcode().setsRegister()) {
                    // A widened value is initialized but has no stable identity. Give a copied
                    // source a fresh identity before clobbering overlapping destinations.
                    if (i instanceof TwoRegisterInstruction copy) {
                        int source = copy.getRegisterB();
                        Object value = values.get(source), replacement = null;
                        if (i.getOpcode().name.startsWith("move-object") && value instanceof ObjectValue object && object.alias < 0)
                            replacement = new ObjectValue(nextAlias(values), object.nonNull);
                        if (i.getOpcode().name.startsWith("move-wide") && wide(values, source) instanceof WideValue wide
                                && wide.bits == null && wide.alias < 0)
                            replacement = new WideValue(null, nextAlias(values));
                        if (replacement != null) {
                            values = new HashMap<>(values);
                            values.put(source, replacement);
                        }
                    }
                    int destination = valueRegister(i);
                    Map<Integer, Object> written = new HashMap<>(values);
                    forget(written, destination);
                    if (i.getOpcode().setsWideRegister()) {
                        forget(written, destination + 1);
                        WideValue value = wideValue(i, values);
                        if (value == null && !i.getOpcode().name.startsWith("move-wide")) value = new WideValue(null, nextAlias(values));
                        if (value != null && destination >= 0 && destination + 1 < registers) {
                            written.put(destination, value);
                            written.put(destination + 1, new HighHalf(destination));
                        }
                    } else if (at == call + 1) written.put(destination, 0);
                    else if (copiesConflict(i.getOpcode())) {
                        int sourceRegister = ((TwoRegisterInstruction) i).getRegisterB();
                        Object source = values.get(sourceRegister);
                        boolean objectMove = i.getOpcode().name.startsWith("move-object");
                        if (objectMove ? source instanceof ObjectValue || Integer.valueOf(0).equals(source)
                                : source instanceof Integer) written.put(destination, source);
                    } else if (i instanceof NarrowLiteralInstruction && i.getOpcode().name.startsWith("const"))
                        written.put(destination, ((NarrowLiteralInstruction) i).getNarrowLiteral());
                    else if (i.getOpcode() == Opcode.CHECK_CAST) {
                        if (values.containsKey(destination)) written.put(destination, values.get(destination));
                    } else if (i.getOpcode().name.contains("object") || i.getOpcode() == Opcode.NEW_INSTANCE
                            || i.getOpcode() == Opcode.NEW_ARRAY || i.getOpcode() == Opcode.CONST_STRING
                            || i.getOpcode() == Opcode.CONST_STRING_JUMBO || i.getOpcode() == Opcode.CONST_CLASS)
                        written.put(destination, new ObjectValue(nextAlias(values), i.getOpcode().name.startsWith("new-") || i.getOpcode().name.startsWith("const-")));
                    else {
                        Integer value = integerValue(i, values);
                        if (value != null) written.put(destination, value);
                    }
                    values = Map.copyOf(written);
                }
                if ((i.getOpcode().name.startsWith("div-int") || i.getOpcode().name.startsWith("rem-int"))
                        && Integer.valueOf(0).equals(integerRight(i, state.values))) continue;
                Integer chosen = null;
                Boolean taken = branchTaken(i, values);
                if (taken != null) chosen = taken
                        ? indexAt.getOrDefault(layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset(), -1) : at + 1;
                else if ((i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) && integer(values.get(valueRegister(i))) != null) {
                    chosen = at + 1;
                    Instruction payload = layout.byAddress.get(layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset());
                    if (payload instanceof SwitchPayload) for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements())
                        if (element.getKey() == integer(values.get(valueRegister(i)))) chosen = indexAt.getOrDefault(layout.addresses.get(at) + element.getOffset(), -1);
                }
                for (int next : normal.get(at)) if (chosen == null || chosen == next)
                    work.add(new ControlState(next, values, controlled));
            }
            return reached;
        }

        /** Alias numbers name equal values within one state, never object allocation sites across iterations. */
        static int nextAlias(Map<Integer, Object> values) {
            Set<Integer> used = new HashSet<>();
            for (Object value : values.values()) {
                if (value instanceof ObjectValue object) used.add(object.alias);
                if (value instanceof WideValue wide && wide.bits == null) used.add(wide.alias);
            }
            int next = 0;
            while (used.contains(next)) next++;
            return next;
        }

        static void forget(Map<Integer, Object> values, int register) {
            Object old = values.remove(register);
            if (old instanceof WideValue) values.remove(register + 1);
            if (old instanceof HighHalf high) values.remove(high.low);
        }

        static WideValue wide(Map<Integer, Object> values, int register) {
            return values.get(register) instanceof WideValue value && new HighHalf(register).equals(values.get(register + 1)) ? value : null;
        }

        static WideValue wideValue(Instruction i, Map<Integer, Object> values) {
            if (i.getOpcode().name.startsWith("const-wide")) return new WideValue(((WideLiteralInstruction) i).getWideLiteral(), -1);
            if (i instanceof TwoRegisterInstruction pair) {
                if (i.getOpcode().name.startsWith("move-wide")) return wide(values, pair.getRegisterB());
                Integer source = integer(values.get(pair.getRegisterB()));
                if (source != null && i.getOpcode() == Opcode.INT_TO_LONG) return new WideValue(source.longValue(), -1);
                if (source != null && i.getOpcode() == Opcode.INT_TO_DOUBLE) return new WideValue(Double.doubleToRawLongBits(source.doubleValue()), -1);
            }
            return null;
        }

        static Integer integer(Object value) { return value instanceof Integer scalar ? scalar : null; }

        static Integer integerRight(Instruction i, Map<Integer, Object> values) {
            if (i instanceof NarrowLiteralInstruction) return ((NarrowLiteralInstruction) i).getNarrowLiteral();
            if (i instanceof ThreeRegisterInstruction) return integer(values.get(((ThreeRegisterInstruction) i).getRegisterC()));
            return i instanceof TwoRegisterInstruction ? integer(values.get(((TwoRegisterInstruction) i).getRegisterB())) : null;
        }

        /** Exact 32-bit scalar operations. Unsupported writes and unknown operands discard the destination. */
        static Integer integerValue(Instruction i, Map<Integer, Object> values) {
            if (i.getOpcode() == Opcode.CMP_LONG || i.getOpcode() == Opcode.CMPL_DOUBLE || i.getOpcode() == Opcode.CMPG_DOUBLE) {
                ThreeRegisterInstruction comparison = (ThreeRegisterInstruction) i;
                WideValue first = wide(values, comparison.getRegisterB()), second = wide(values, comparison.getRegisterC());
                if (first == null || second == null) return null;
                if (i.getOpcode() == Opcode.CMP_LONG && (comparison.getRegisterB() == comparison.getRegisterC()
                        || first.equals(second) && (first.bits != null || first.alias >= 0))) return 0;
                if (first.bits == null || second.bits == null) return null;
                if (i.getOpcode() == Opcode.CMP_LONG) return Long.compare(first.bits, second.bits);
                double a = Double.longBitsToDouble(first.bits), b = Double.longBitsToDouble(second.bits);
                if (Double.isNaN(a) || Double.isNaN(b)) return i.getOpcode() == Opcode.CMPL_DOUBLE ? -1 : 1;
                return a == b ? 0 : a < b ? -1 : 1;
            }
            if (i instanceof TwoRegisterInstruction) {
                Integer source = integer(values.get(((TwoRegisterInstruction) i).getRegisterB()));
                if (source != null) switch (i.getOpcode()) {
                    case NEG_INT: return -source;
                    case NOT_INT: return ~source;
                    case INT_TO_BYTE: return (int) (byte) source.intValue();
                    case INT_TO_CHAR: return (int) (char) source.intValue();
                    case INT_TO_SHORT: return (int) (short) source.intValue();
                    default: break;
                }
            }
            int leftRegister;
            if (i instanceof ThreeRegisterInstruction) leftRegister = ((ThreeRegisterInstruction) i).getRegisterB();
            else if (i instanceof TwoRegisterInstruction && i.getOpcode().name.endsWith("/2addr")) leftRegister = valueRegister(i);
            else if (i instanceof TwoRegisterInstruction && i instanceof NarrowLiteralInstruction)
                leftRegister = ((TwoRegisterInstruction) i).getRegisterB();
            else return null;
            Integer first = integer(values.get(leftRegister));
            Integer second = integerRight(i, values);
            String operation = i.getOpcode().name.split("/", 2)[0];
            if (operation.equals("and-int") && (Integer.valueOf(0).equals(first) || Integer.valueOf(0).equals(second))) return 0;
            if (operation.equals("or-int") && (Integer.valueOf(-1).equals(first) || Integer.valueOf(-1).equals(second))) return -1;
            if ((operation.equals("xor-int") || operation.equals("sub-int")) && !(i instanceof NarrowLiteralInstruction)) {
                int rightRegister = i instanceof ThreeRegisterInstruction ? ((ThreeRegisterInstruction) i).getRegisterC()
                        : ((TwoRegisterInstruction) i).getRegisterB();
                if (leftRegister == rightRegister) return 0;
            }
            if (first == null || second == null) return null;
            return switch (operation) {
                case "add-int" -> first + second;
                case "sub-int" -> first - second;
                case "rsub-int" -> second - first;
                case "mul-int" -> first * second;
                case "div-int" -> second == 0 ? null : first / second;
                case "rem-int" -> second == 0 ? null : first % second;
                case "and-int" -> first & second;
                case "or-int" -> first | second;
                case "xor-int" -> first ^ second;
                case "shl-int" -> first << second;
                case "shr-int" -> first >> second;
                case "ushr-int" -> first >>> second;
                default -> null;
            };
        }

        static Boolean branchTaken(Instruction i, Map<Integer, Object> values) {
            if (!i.getOpcode().name.startsWith("if-")) return null;
            Object firstValue = values.get(valueRegister(i));
            Object secondValue = i instanceof TwoRegisterInstruction ? values.get(((TwoRegisterInstruction) i).getRegisterB()) : Integer.valueOf(0);
            if (i.getOpcode() == Opcode.IF_EQ || i.getOpcode() == Opcode.IF_EQZ || i.getOpcode() == Opcode.IF_NE || i.getOpcode() == Opcode.IF_NEZ) {
                Boolean equal = null;
                if (firstValue instanceof ObjectValue first && secondValue instanceof ObjectValue second
                        && (first.alias >= 0 && first.alias == second.alias || i instanceof TwoRegisterInstruction pair
                        && pair.getRegisterA() == pair.getRegisterB())) equal = true;
                else if (firstValue instanceof ObjectValue first && first.nonNull && Integer.valueOf(0).equals(secondValue)
                        || secondValue instanceof ObjectValue second && second.nonNull && Integer.valueOf(0).equals(firstValue)) equal = false;
                if (equal != null) return (i.getOpcode() == Opcode.IF_EQ || i.getOpcode() == Opcode.IF_EQZ) == equal;
            }
            Integer first = integer(firstValue), second = integer(secondValue);
            if (first == null || second == null) return null;
            int compared = Integer.compare(first, second);
            return switch (i.getOpcode()) {
                case IF_EQ, IF_EQZ -> compared == 0;
                case IF_NE, IF_NEZ -> compared != 0;
                case IF_LT, IF_LTZ -> compared < 0;
                case IF_LE, IF_LEZ -> compared <= 0;
                case IF_GT, IF_GTZ -> compared > 0;
                case IF_GE, IF_GEZ -> compared >= 0;
                default -> null;
            };
        }
    }

    private static Reference reference(Instruction i) {
        return i instanceof ReferenceInstruction ? ((ReferenceInstruction) i).getReference() : null;
    }

    private static List<Integer> arguments(Instruction i) {
        List<Integer> out = new ArrayList<>();
        for (int register : invokeRegisters(i)) out.add(register);
        return out;
    }

    /** Whether [i] reads or writes [register]. */
    private static boolean usesRegister(Instruction i, int register) {
        if (reference(i) instanceof MethodReference) return arguments(i).contains(register);
        return i instanceof OneRegisterInstruction one && one.getRegisterA() == register
                || i instanceof TwoRegisterInstruction two && two.getRegisterB() == register
                || i instanceof ThreeRegisterInstruction three && three.getRegisterC() == register;
    }

    private static String descriptor(MethodReference m) {
        StringBuilder b = new StringBuilder("(");
        for (CharSequence p : m.getParameterTypes()) b.append(p);
        return b.append(')').append(m.getReturnType()).toString();
    }

    private static final class FeatureCheck {
        static final String BASE = "Lapp/hushtumblr/extension/tumblr/";
        static final String STATUS = BASE + "settings/SettingsStatus;";
        final FeatureIndex clean;
        final FeatureIndex patched;
        final List<String> findings = new ArrayList<>();
        final Map<String, Boolean> flags = new LinkedHashMap<>();
        final Map<String, String> owners = new LinkedHashMap<>();
        final Map<String, FeatureEdits> edits = new LinkedHashMap<>();
        final Set<String> claimed = new HashSet<>();
        final Set<String> selected;
        final Map<Method, FeatureFlow> flows = new java.util.IdentityHashMap<>();
        final Map<String, Set<String>> controlCallers = new HashMap<>();
        final Map<String, List<Method>> callbacks = new HashMap<>();
        final Set<String> controlMethods = new HashSet<>();
        final Set<String> checkedControls = new HashSet<>();
        boolean featureControls;

        static int firstRegister(Instruction i) {
            return i instanceof OneRegisterInstruction ? ((OneRegisterInstruction) i).getRegisterA() : DexDiff.firstRegister(i);
        }

        FeatureCheck(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
            this.clean = clean;
            this.patched = patched;
            this.selected = selected;
            indexControls();
        }

        void fail(String reason) { findings.add("contract: feature " + reason); }
        boolean flag(String name) { return flags.getOrDefault(name, false); }

        FeatureFlow flow(Method m) { return flows.computeIfAbsent(m, FeatureFlow::new); }

        static boolean controlReference(Reference r) {
            if (r instanceof FieldReference) {
                String owner = ((FieldReference) r).getDefiningClass();
                return owner.equals(BASE + "settings/Settings;") || owner.equals(BASE + "settings/PatchFamily;")
                        || owner.equals(BASE + "settings/PatchFamily$Capability;");
            }
            if (!(r instanceof MethodReference)) return false;
            MethodReference m = (MethodReference) r;
            String owner = m.getDefiningClass();
            return owner.equals(STATUS) || r.toString().equals("Lapp/hushtumblr/extension/shared/Utils;->settingsReady()Z")
                    || owner.equals(BASE + "settings/PatchFamily;") && m.getName().equals("inBuild")
                    || owner.equals(BASE + "settings/PatchFamily$Capability;") && m.getName().equals("installed")
                    || owner.equals("Lapp/hushtumblr/extension/shared/settings/BooleanSetting;") && m.getName().equals("get");
        }

        void indexControls() {
            for (ClassDef cd : patched.classes.values()) {
                // Compiled lambdas run through their interface after their constructor has returned.
                if (!cd.getType().startsWith(OWN) || !AccessFlags.SYNTHETIC.isSet(cd.getAccessFlags()) || cd.getInterfaces().isEmpty()) continue;
                List<Method> implementations = new ArrayList<>();
                for (Method m : cd.getMethods()) if (m.getImplementation() != null && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                        && !m.getName().startsWith("<")) implementations.add(m);
                for (Method m : cd.getMethods()) if (m.getName().equals("<init>")) {
                    callbacks.put(m.toString(), implementations);
                    for (Method callback : implementations) controlCallers.computeIfAbsent(callback.toString(), key -> new HashSet<>()).add(m.toString());
                }
            }
            for (Method m : patched.methods.values()) {
                if (!m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
                for (Instruction i : instructions(m)) {
                    Reference r = reference(i);
                    if (controlReference(r)) controlMethods.add(m.toString());
                    else if (r instanceof MethodReference && patched.methods.containsKey(r.toString()))
                        controlCallers.computeIfAbsent(r.toString(), key -> new HashSet<>()).add(m.toString());
                }
            }
            Deque<String> work = new ArrayDeque<>(controlMethods);
            while (!work.isEmpty()) for (String caller : controlCallers.getOrDefault(work.poll(), Set.of()))
                if (controlMethods.add(caller)) work.add(caller);
        }

        boolean leadsToControl(Reference r) {
            return controlReference(r) || r instanceof MethodReference && controlMethods.contains(r.toString());
        }

        void controls(Method m, boolean required) {
            if (m == null) return;
            if (!controlMethods.contains(m.toString())) {
                if (required) fail(m + " has no compiled family control");
                return;
            }
            if (!checkedControls.add(m.toString())) return;
            BitSet reached = flow(m).reachable(0, true);
            List<Instruction> body = instructions(m);
            for (int at = 0; at < body.size(); at++) {
                Reference r = reference(body.get(at));
                if (!leadsToControl(r)) continue;
                if (!reached.get(at)) fail(m + " has an unreachable required family control " + r);
                if (!controlReference(r) && r instanceof MethodReference) controls(patched.methods.get(r.toString()), false);
            }
            for (Method callback : callbacks.getOrDefault(m.toString(), List.of())) controls(callback, false);
        }

        void fallback(Method m, String original) {
            List<Integer> sites = callSites(instructions(m), original);
            FeatureFlow graph = flow(m);
            BitSet reached = graph.reachable(0, false);
            if (sites.stream().noneMatch(reached::get)) fail(m + " has no reachable original framework call fallback");
            // Settings wrappers restore their shortcut after the framework call; they have no disabled family arm.
            if (!featureControls) return;
            List<Instruction> body = instructions(m);
            for (int at = 0; at < body.size(); at++) {
                if (!reached.get(at) || !leadsToControl(reference(body.get(at)))) continue;
                BitSet disabled = graph.afterControl(at);
                if (sites.stream().noneMatch(disabled::get)) fail(m + " has no original framework call fallback after its disabled family control " + reference(body.get(at)));
            }
        }

        Method unique(List<Method> targets, String what) {
            if (targets.size() != 1) { fail(what + " has " + targets.size() + " clean targets, expected 1"); return null; }
            Method m = targets.get(0);
            if (clean.duplicates.contains(m.toString()) || clean.duplicates.contains(m.getDefiningClass())) {
                fail(what + " has duplicate clean definitions"); return null;
            }
            return m;
        }

        ClassDef uniqueClass(List<ClassDef> targets, String what) {
            if (targets.size() != 1) { fail(what + " has " + targets.size() + " clean classes, expected 1"); return null; }
            ClassDef cd = targets.get(0);
            if (clean.duplicates.contains(cd.getType())) { fail(what + " has duplicate clean classes"); return null; }
            return cd;
        }

        Method actual(Method original) {
            if (original == null) return null;
            Method m = actual(original.toString());
            if (m != null && (AccessFlags.STATIC.isSet(original.getAccessFlags()) != AccessFlags.STATIC.isSet(m.getAccessFlags())
                    || original.getImplementation() != null && original.getImplementation().getRegisterCount() != m.getImplementation().getRegisterCount()))
                fail(original + " changed its original static flag or parameter frame");
            return m;
        }

        Method actual(String key) {
            Method m = patched.methods.get(key);
            if (m == null || m.getImplementation() == null || patched.duplicates.contains(key)
                    || patched.duplicates.contains(m.getDefiningClass())) {
                fail("missing or duplicated compiled method " + key); return null;
            }
            return m;
        }

        void readFlag(String name) {
            Method m = actual(STATUS + "->" + name + "()Z");
            if (m == null) { flags.put(name, false); return; }
            List<Instruction> body = instructions(m);
            if (!AccessFlags.PUBLIC.isSet(m.getAccessFlags()) || !AccessFlags.STATIC.isSet(m.getAccessFlags())
                    || body.size() < 2 || !body.get(0).getOpcode().name.startsWith("const")
                    || !(body.get(0) instanceof WideLiteralInstruction) || body.get(1).getOpcode() != Opcode.RETURN
                    || firstRegister(body.get(0)) != firstRegister(body.get(1))) {
                fail(name + " is not a public static literal flag"); flags.put(name, false); return;
            }
            long value = ((WideLiteralInstruction) body.get(0)).getWideLiteral();
            if (value != 0 && value != 1) fail(name + " has a non-boolean literal");
            flags.put(name, value == 1);
        }

        /** The settings patch is in every build, and a shared hook is wanted by any family that uses it. */
        boolean active(Contract rule) {
            if (rule.callee.equals("settings")) return true;
            for (String cap : rule.callee.split(",")) if (flag(owners.get(cap))) return true;
            for (String user : users(rule)) if (flag(user)) return true;
            return false;
        }

        /**
         * Families that need a shared hook without owning one of its capabilities, the rule's last
         * column: Hide ads asks the feature switch hook too, and the card and post families the
         * timeline list hook, each owning only the capability of its own bridge. Hide your own reblogs
         * and Hide reblogs of your posts read the paid-post bridge's can_edit getter. The dashboard
         * page hook serves blog rules, Hide liked posts, Hide your own reblogs and Hide reblogs of
         * your posts, the last of which also reads the fresh account the account identity hook keeps.
         */
        static List<String> users(Contract rule) {
            return rule.target.equals("featureSwitch") || rule.target.equals("timelineList") || rule.target.equals("timelinePaging")
                    || rule.target.equals("accountIdentity") || rule.target.equals("postJsonPresence")
                    || rule.target.equals("paidPostBridge") || rule.target.equals("dashboardPage")
                    ? List.of(rule.strings.get(rule.strings.size() - 1).split(",")) : List.of();
        }

        void capability(String names, boolean available) {
            for (String cap : names.split(",")) {
                boolean expected = flag(owners.get(cap)) && available;
                if (flag(cap) != expected) fail(cap + " flag is " + flag(cap) + ", clean target requires " + expected);
            }
        }

        List<Integer> calls(Method m, String hook, int count) {
            if (m == null) return List.of();
            List<Integer> sites = callSites(instructions(m), hook);
            if (sites.size() != count) fail(hook + " has " + sites.size() + " calls in " + m + ", expected " + count);
            BitSet reached = flow(m).reachable(0, true);
            for (int at : sites) {
                if (claimed.add(m + "@" + at)) hookSites.add(new FeatureSite(m, at));
                if (!reached.get(at)) fail(hook + " is unreachable in " + m);
                Instruction i = instructions(m).get(at);
                if (i.getOpcode() != Opcode.INVOKE_STATIC && i.getOpcode() != Opcode.INVOKE_STATIC_RANGE)
                    fail(hook + " is not invoked statically in " + m);
                // One register passed twice means a scratch write replaced a value the hook still wanted,
                // unless the hook took over a host call that already passed it twice.
                if (new HashSet<>(arguments(i)).size() != arguments(i).size() && !carried(m, i))
                    fail(hook + " passes one register twice in " + m);
            }
            Method callee = actual(hook);
            if (callee != null && (!AccessFlags.PUBLIC.isSet(callee.getAccessFlags())
                    || !AccessFlags.STATIC.isSet(callee.getAccessFlags())
                    || !AccessFlags.PUBLIC.isSet(patched.classes.get(callee.getDefiningClass()).getAccessFlags()))) fail(hook + " is not a public static hook");
            if (featureControls) controls(callee, true);
            return sites;
        }

        boolean carried(Method m, Instruction hook) {
            Method before = clean.methods.get(m.toString());
            if (before == null || before.getImplementation() == null) return false;
            List<? extends CharSequence> shape = ((MethodReference) reference(hook)).getParameterTypes();
            for (Instruction i : instructions(before))
                if (i.getOpcode().name().startsWith("INVOKE_STATIC") && reference(i) instanceof MethodReference host
                        && host.getParameterTypes().equals(shape) && arguments(i).equals(arguments(hook))) return true;
            return false;
        }

        void remove(Method m, int first, int end) {
            if (m == null) return;
            FeatureEdits e = edits.computeIfAbsent(m.toString(), k -> new FeatureEdits());
            for (int at = Math.max(0, first); at < Math.min(end, instructions(m).size()); at++) e.removed.add(at);
        }

        int parameter(Method m, int index) {
            int start = m.getImplementation().getRegisterCount();
            for (CharSequence p : m.getParameterTypes()) start -= slots(p);
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags())) start--;
            if (index < 0) return start;
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags())) start++;
            for (int k = 0; k < index; k++) start += slots(m.getParameterTypes().get(k));
            return start;
        }

        void prefix(Method m, String hook, List<Integer> parameters, boolean result) {
            List<Integer> sites = calls(m, hook, parameters.size());
            if (m == null || sites.size() != parameters.size()) return;
            List<Instruction> body = instructions(m);
            for (int n = 0; n < sites.size(); n++) {
                int at = sites.get(n);
                int expectedAt = n * (result ? 2 : 1);
                if (at != expectedAt || !arguments(body.get(at)).equals(List.of(parameters.get(n))))
                    fail(hook + " is not a parameter-preserving prefix in " + m);
                if (result && (at + 1 >= body.size() || !isMoveResult(body.get(at + 1).getOpcode())
                        || firstRegister(body.get(at + 1)) != parameters.get(n)))
                    fail(hook + " does not replace its input register in " + m);
                remove(m, at, at + (result ? 2 : 1));
            }
        }

        int replacement(String original, String hook, String prefix, boolean fallback) {
            int total = 0;
            for (Method old : clean.methods.values()) {
                if (old.getDefiningClass().startsWith(OWN) || prefix != null && !old.getDefiningClass().startsWith(prefix)) continue;
                List<Integer> originals = callSites(instructions(old), original);
                if (originals.isEmpty()) continue;
                total += originals.size();
                Method m = actual(old);
                List<Integer> sites = calls(m, hook, originals.size());
                if (m == null) continue;
                List<Instruction> body = instructions(m);
                if (!callSites(body, original).isEmpty()) fail(original + " remains beside its replacement in " + m);
                for (int i = 0; i < Math.min(sites.size(), originals.size()); i++) {
                    int at = sites.get(i);
                    Instruction was = instructions(old).get(originals.get(i));
                    if (!arguments(body.get(at)).equals(arguments(was))) fail(hook + " changed receiver or argument registers in " + m);
                    else vouch(m, at, arguments(was));
                    edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(at, was);
                }
            }
            if (fallback && total > 0) {
                Method method = actual(hook);
                if (method != null) fallback(method, original);
            }
            return total;
        }

        /** True when the instruction at [at] can be reached only by falling through from [from]. */
        boolean onlyFrom(Method m, int at, int from) {
            return onlyFrom(flow(m), at, from);
        }

        /** [onlyFrom] on a graph built outside the cache, which keys by signature and so can't hold a clean method too. */
        static boolean onlyFrom(FeatureFlow graph, int at, int from) {
            for (int k = 0; k < graph.normal.size(); k++) {
                if (k != from && graph.normal.get(k).contains(at)) return false;
                if (graph.handlers.get(k).contains(at)) return false;
            }
            return from >= 0 && graph.normal.get(from).contains(at);
        }

        /** Getter and hook pairs: each value a getter returns goes through its hook first, in the same register. */
        void answers(Contract c) {
            Set<Opcode> exits = Set.of(Opcode.RETURN, Opcode.RETURN_OBJECT, Opcode.RETURN_WIDE, Opcode.RETURN_VOID);
            boolean all = true;
            for (int n = 0; n + 1 < c.strings.size(); n += 2) {
                String getter = c.strings.get(n), hook = c.strings.get(n + 1);
                Method old = clean.methods.get(getter);
                if (old == null || old.getImplementation() == null) { fail(getter + " is absent from the clean target"); all = false; continue; }
                List<Instruction> was = instructions(old);
                List<Integer> returns = new ArrayList<>();
                for (int at = 0; at < was.size(); at++) if (exits.contains(was.get(at).getOpcode())) returns.add(at);
                Method m = actual(old);
                List<Integer> sites = calls(m, hook, returns.size());
                if (m == null || returns.isEmpty() || sites.size() != returns.size()) { all = false; continue; }
                List<Instruction> body = instructions(m);
                for (int k = 0; k < sites.size(); k++) {
                    int at = sites.get(k);
                    Instruction exit = was.get(returns.get(k));
                    int register = firstRegister(exit);
                    if (exit.getOpcode() == Opcode.RETURN_VOID || exit.getOpcode() == Opcode.RETURN_WIDE || at != returns.get(k) + 2 * k
                            || at + 2 >= body.size() || !arguments(body.get(at)).equals(List.of(register))
                            || !isMoveResult(body.get(at + 1).getOpcode()) || firstRegister(body.get(at + 1)) != register
                            || body.get(at + 2).getOpcode() != exit.getOpcode() || firstRegister(body.get(at + 2)) != register) {
                        fail(hook + " does not filter the answer before every return in " + m); all = false; continue;
                    }
                    remove(m, at, at + 2);
                    vouch(m, at, List.of(register));
                }
            }
            capability(c.callee, all);
        }

        /**
         * Firebase's request header builder, found by its texts. Tumblr's Firebase writes the
         * certificate header as its name, a call to the builder's own fingerprint method (the one
         * method of that class answering a String from nothing that holds the fingerprint error), that
         * call's answer, and the write. The hook goes between the answer and the write and takes the
         * connection and the value, and the method is otherwise untouched.
         */
        void firebaseCertificate(Contract c) {
            String hook = c.strings.get(0);
            List<Method> builders = new ArrayList<>();
            for (Method m : clean.holding("X-Android-Cert")) if (m.getReturnType().equals("Ljava/net/HttpURLConnection;")
                    && clean.texts.get(m.toString()).containsAll(List.of("X-Android-Package", "x-goog-api-key"))) builders.add(m);
            Method builder = unique(builders, "Firebase request header builder");
            Method fingerprint = null;
            if (builder != null) {
                List<Method> fingerprints = new ArrayList<>();
                for (Method m : clean.holding("Could not get fingerprint hash for package: "))
                    if (m.getDefiningClass().equals(builder.getDefiningClass()) && descriptor(m).equals("()Ljava/lang/String;")) fingerprints.add(m);
                fingerprint = unique(fingerprints, "Firebase certificate fingerprint method");
            }
            boolean found = false;
            if (fingerprint != null) {
                List<Instruction> was = instructions(builder);
                List<Integer> names = new ArrayList<>();
                for (int at = 0; at < was.size(); at++)
                    if (reference(was.get(at)) instanceof StringReference s && s.getString().equals("X-Android-Cert")) names.add(at);
                Method m = actual(builder);
                List<Integer> sites = calls(m, hook, 1);
                if (m != null && sites.size() == 1 && names.size() == 1 && names.get(0) + 3 < was.size()) {
                    int name = names.get(0), sink = name + 3, at = sites.get(0);
                    List<Integer> write = arguments(was.get(sink));
                    List<Instruction> body = instructions(m);
                    boolean shaped = fingerprint.toString().equals(String.valueOf(reference(was.get(name + 1))))
                            && was.get(name + 2).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                            && write.size() == 3 && firstRegister(was.get(name + 2)) == write.get(2)
                            && at == sink && body.size() == was.size() + 2
                            && arguments(body.get(at)).equals(List.of(write.get(0), write.get(2)))
                            && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == write.get(2)
                            && arguments(body.get(at + 2)).equals(write)
                            && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
                    if (!shaped) fail(hook + " doesn't take the certificate header's fingerprint between its answer and its write in " + m);
                    else { remove(m, at, at + 2); vouch(m, at, List.of(write.get(0), write.get(2))); found = true; }
                }
            }
            capability(c.callee, found);
        }

        Method inherited(String type, String name, String shape) {
            Set<String> seen = new HashSet<>();
            for (ClassDef cd = clean.classes.get(type); cd != null && seen.add(cd.getType()); cd = clean.classes.get(cd.getSuperclass()))
                for (Method m : cd.getMethods()) if (m.getName().equals(name) && descriptor(m).equals(shape) && m.getImplementation() != null) return m;
            fail("settings lifecycle target is absent: " + type + "->" + name + shape); return null;
        }

        void settings(Contract c) {
            String entry = c.strings.get(2);
            Method app = actual(inherited(c.strings.get(0), "onCreate", "()V"));
            if (app != null) {
                prefix(app, "Lapp/hushtumblr/extension/shared/Utils;->setContext(Landroid/content/Context;)V", List.of(parameter(app, -1)), false);
                Method old = clean.methods.get(app.toString());
                List<Integer> returns = new ArrayList<>();
                List<Instruction> was = instructions(old);
                for (int at = 0; at < was.size(); at++) if (was.get(at).getOpcode() == Opcode.RETURN_VOID) returns.add(at);
                if (returns.isEmpty()) fail("settings application lifecycle has no original return");
                // It names no register: by its returns R8 has reused p0 (a String in 46.5.0.109), and
                // ART refused the whole application class when it handed that on as the Context.
                String hook = entry + "->onApplicationCreate()V";
                List<Integer> sites = calls(app, hook, returns.size());
                for (int k = 0; k < sites.size(); k++) {
                    int at = sites.get(k);
                    List<Instruction> body = instructions(app);
                    if (at + 1 >= body.size() || body.get(at + 1).getOpcode() != Opcode.RETURN_VOID
                            || !arguments(body.get(at)).isEmpty()) fail("settings application hook is not before its original return");
                    remove(app, at, at + 1);
                    if (k < returns.size()) anchor(app, at, returns.get(k), hook);
                }
            }
            Method create = actual(inherited(c.strings.get(1), "onCreate", "(Landroid/os/Bundle;)V"));
            if (create != null) prefix(create, entry + "->onActivityCreate(Landroid/app/Activity;)V", List.of(parameter(create, -1)), false);
            Method intent = actual(inherited(c.strings.get(1), "onNewIntent", "(Landroid/content/Intent;)V"));
            if (intent != null) {
                String hook = entry + "->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V";
                List<Integer> sites = calls(intent, hook, 1);
                if (sites.size() == 1) {
                    int at = sites.get(0);
                    if (at != 0 || !arguments(instructions(intent).get(at)).equals(List.of(parameter(intent, -1), parameter(intent, 0)))) fail("settings intent hook is not a parameter-preserving prefix");
                    remove(intent, at, at + 1);
                }
            }
            String manager = "Landroid/content/pm/ShortcutManager;";
            String[] names = {"pushDynamicShortcut", "addDynamicShortcuts", "setDynamicShortcuts", "updateShortcuts", "removeAllDynamicShortcuts"};
            for (String name : names) {
                String parameters = name.equals("pushDynamicShortcut") ? "Landroid/content/pm/ShortcutInfo;" : name.equals("removeAllDynamicShortcuts") ? "" : "Ljava/util/List;";
                String answer = name.equals("pushDynamicShortcut") || name.equals("removeAllDynamicShortcuts") ? "V" : "Z";
                replacement(manager + "->" + name + "(" + parameters + ")" + answer, entry + "->" + name + "(" + manager + parameters + ")" + answer, null, true);
            }
            dashboardLogo(entry + "->onDashboardLogo(Landroid/view/View;)V");
            homeTab(entry + "->onTabLongPress(Landroid/view/View;)Z");
        }

        static final String EXPLORE_LONG_PRESS = "explore_tab_long_press";
        static final String LONG_CLICK_LISTENER = "Landroid/view/View$OnLongClickListener;";

        /**
         * The bottom bar's long press asks the settings entry first thing, with the pressed tab, and
         * returns the entry's true answer; on false Tumblr's own code runs. That long press is the one
         * onLongClick(View)Z of a View$OnLongClickListener that names Explore's search source
         * (47.4.1.100 `z5i$i`). The patch hooks only a single such method with a local for the
         * answer, no exception ranges and nothing branching onto its start, and leaves a build
         * without one as it was. Found in the clean target, never from the hook.
         */
        void homeTab(String hook) {
            List<Method> presses = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                if (cd.getType().startsWith(OWN) || !cd.getInterfaces().contains(LONG_CLICK_LISTENER)) continue;
                for (Method m : cd.getMethods()) {
                    if (isStatic(m) || !m.getName().equals("onLongClick") || !descriptor(m).equals("(Landroid/view/View;)Z")
                            || m.getImplementation() == null) continue;
                    if (instructions(m).stream().anyMatch(i -> reference(i) instanceof StringReference s && s.getString().equals(EXPLORE_LONG_PRESS))) presses.add(m);
                }
            }
            if (presses.size() != 1) return;
            Method old = presses.get(0);
            if (old.getImplementation().getRegisterCount() < 3 || old.getImplementation().getTryBlocks().iterator().hasNext()) return;
            FeatureFlow graph = new FeatureFlow(old);
            for (int k = 0; k < graph.normal.size(); k++) if (graph.normal.get(k).contains(0) || graph.handlers.get(k).contains(0)) return;
            Tail answered = (body, from) -> movesTo(get(body, from), firstRegister(get(body, from - 2)), Opcode.RETURN);
            guardFirst(old, hook, List.of(parameter(old, 0)), 1, answered);
        }

        static final String LOGO_VIEW = "Lcom/tumblr/ui/widget/TLogoView;";
        static final String LOGO_TAP = LOGO_VIEW + "->setOnClickListener(Landroid/view/View$OnClickListener;)V";

        record LogoSite(Method method, int at, int register) {}

        /**
         * The dashboard's Tumblr logo goes to the settings entry right after Tumblr gives it its tap
         * (TLogoView.setOnClickListener from outside the logo's own class), so a long press on it opens
         * the screen. The patch hooks only a single such site, in a method without exception ranges,
         * that nothing else branches into, and leaves a build without one as it was. Found in the clean
         * target, never from the hook. The same method also takes the TumblrMart button's hook, earlier
         * on, so the hook's place is checked by anchor against the original instructions, not by its
         * patched index. It reads the tap's receiver, which the clean call shows is the logo.
         */
        void dashboardLogo(String hook) {
            List<LogoSite> sites = new ArrayList<>();
            for (Method m : clean.methods.values()) {
                if (m.getDefiningClass().startsWith(OWN) || m.getDefiningClass().equals(LOGO_VIEW) || m.getImplementation() == null) continue;
                List<Instruction> body = instructions(m);
                for (int k = 0; k + 1 < body.size(); k++) {
                    if (!(body.get(k) instanceof FiveRegisterInstruction tap) || tap.getOpcode() != Opcode.INVOKE_VIRTUAL
                            || tap.getRegisterCount() != 2 || !LOGO_TAP.equals(String.valueOf(reference(tap)))) continue;
                    sites.add(new LogoSite(m, k + 1, tap.getRegisterC()));
                }
            }
            if (sites.size() != 1) return;
            LogoSite site = sites.get(0);
            if (site.method().getImplementation().getTryBlocks().iterator().hasNext()
                    || !onlyFrom(new FeatureFlow(site.method()), site.at(), site.at() - 1)) return;
            Method m = actual(site.method());
            List<Integer> at = calls(m, hook, 1);
            if (m == null || at.size() != 1) return;
            int k = at.get(0);
            List<Instruction> body = instructions(m), was = instructions(site.method());
            Instruction tap = get(body, k - 1), next = get(body, k + 1);
            if (!arguments(body.get(k)).equals(List.of(site.register())) || tap == null || !LOGO_TAP.equals(String.valueOf(reference(tap)))
                    || !arguments(tap).equals(arguments(was.get(site.at() - 1))) || next == null || next.getOpcode() != was.get(site.at()).getOpcode()
                    || !onlyFrom(m, k + 1, k) || !onlyFrom(m, k, k - 1)) {
                fail(hook + " doesn't hand over the dashboard logo right after its tap, in front of original instruction " + site.at() + " of " + m);
                return;
            }
            remove(m, k, k + 1);
            anchor(m, k, site.at(), hook);
            labelAnchors.add(new Anchor(m, k, site.at(), hook));
            vouch(m, k, List.of(site.register()));
        }

        // Each family selector below finds its clean targets the way its patch does, checks the
        // injected code at the place the patch puts it, and vouches for the registers a hook reads
        // there when the clean code shows what they hold. The run checks the places and registers
        // once every rule has marked its own instructions.

        record Anchor(Method method, int at, int clean, String what) {}
        final List<Anchor> anchors = new ArrayList<>();
        final List<Anchor> labelAnchors = new ArrayList<>();
        final List<FeatureSite> hookSites = new ArrayList<>();
        final Map<String, Set<Integer>> vouched = new HashMap<>();

        /** What follows a question's `if-eqz`, from [from], before the original instruction it skips to. */
        interface Tail { boolean matches(List<Instruction> body, int from); }
        static final Tail RETURN_NOTHING = (body, from) -> body.get(from).getOpcode() == Opcode.RETURN_VOID;
        static final Set<String> OBJECT_METHODS = Set.of("hashCode", "equals", "toString", "getClass");
        static final String VIEW_IDS = "Lcom/tumblr/R$id;";
        static final String TAB_LAYOUT = "Lcom/google/android/material/tabs/TabLayout;";
        static final String FOOTER_CONTROLS = "com.tumblr.ui.widget.splitnotescount.composable.";
        static final String PARSE_INT = "Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I";
        static final String COMMUNITY_FOOTER = "Lcom/tumblr/ui/widget/CommunityPostCardFooter;";
        static final String COMMENTS_NOTE = "com.tumblr.ui.widget.postcontrol.rememberFormattedComments (";
        static final String REACTION_CONTROL = "Lcom/tumblr/ui/widget/postcontrol/CommunitiesReactionControl;";
        static final Set<String> TUMBLRMART_IDS = Set.of("tumblrmart_button_top_bar", "tumblr_mart_icon");
        static final String ROW_ICONS = "Lcom/tumblr/compose/ds/icons/outline/";
        static final String STRING_TYPE = "Ljava/lang/String;";

        static boolean isStatic(Method m) { return AccessFlags.STATIC.isSet(m.getAccessFlags()); }

        static Instruction get(List<Instruction> body, int at) { return at >= 0 && at < body.size() ? body.get(at) : null; }

        static MethodReference called(Instruction i) {
            return i != null && i.getOpcode().name.startsWith("invoke") && reference(i) instanceof MethodReference r ? r : null;
        }

        static FieldReference field(Instruction i) { return i != null && reference(i) instanceof FieldReference f ? f : null; }

        /** Whether [f] is `Lclass;->name`, as a rule names a field. */
        static boolean names(FieldReference f, String field) { return f != null && field.equals(f.getDefiningClass() + "->" + f.getName()); }

        static boolean isCall(Instruction i, String owner, String name, String shape) {
            MethodReference r = called(i);
            return r != null && r.getDefiningClass().equals(owner) && r.getName().equals(name) && descriptor(r).equals(shape);
        }

        static boolean movesTo(Instruction i, int register, Opcode opcode) {
            return i != null && i.getOpcode() == opcode && firstRegister(i) == register;
        }

        static boolean writes(Instruction i, int register) {
            if (!i.getOpcode().setsRegister() || !(i instanceof OneRegisterInstruction)) return false;
            int destination = ((OneRegisterInstruction) i).getRegisterA();
            return destination == register || i.getOpcode().setsWideRegister() && destination + 1 == register;
        }

        static boolean writtenBetween(List<Instruction> body, int from, int end, int register) {
            for (int k = Math.max(0, from); k < Math.min(end, body.size()); k++) if (writes(body.get(k), register)) return true;
            return false;
        }

        /** Whether [i] names [register] at all, as a source or a destination. */
        static boolean namesRegister(Instruction i, int register) {
            if (i instanceof FiveRegisterInstruction || i instanceof RegisterRangeInstruction) return arguments(i).contains(register);
            if (i instanceof ThreeRegisterInstruction t && (t.getRegisterB() == register || t.getRegisterC() == register)) return true;
            if (i instanceof TwoRegisterInstruction t && t.getRegisterB() == register) return true;
            return i instanceof OneRegisterInstruction o && o.getRegisterA() == register;
        }

        static int firstIndex(List<Instruction> body, int from, java.util.function.Predicate<Instruction> test) {
            if (from < 0) return -1;
            for (int k = from; k < body.size(); k++) if (test.test(body.get(k))) return k;
            return -1;
        }

        static boolean plural(Instruction i, String name) {
            FieldReference f = field(i);
            return i.getOpcode() == Opcode.SGET && f != null && f.getName().equals(name) && f.getDefiningClass().endsWith("R$plurals;");
        }

        /** The index a branch at [at] lands on, or -1. */
        /** Whether [i] is an if-test, which goes on to the next instruction when it doesn't jump. */
        static boolean conditionalBranch(Instruction i) {
            if (i == null) return false;
            switch (i.getOpcode()) {
                case IF_EQ: case IF_NE: case IF_LT: case IF_GE: case IF_GT: case IF_LE:
                case IF_EQZ: case IF_NEZ: case IF_LTZ: case IF_GEZ: case IF_GTZ: case IF_LEZ: return true;
                default: return false;
            }
        }

        static int target(Method m, int at) {
            Layout layout = new Layout(m.getImplementation());
            Instruction i = get(layout.instructions, at);
            if (!(i instanceof OffsetInstruction)) return -1;
            return layout.addresses.indexOf(layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset());
        }

        void anchor(Method m, int at, int cleanAt, String what) { if (m != null) anchors.add(new Anchor(m, at, cleanAt, what)); }

        void vouch(Method m, int at, List<Integer> registers) {
            if (m != null) vouched.computeIfAbsent(m + "@" + at, k -> new HashSet<>()).addAll(registers);
        }

        /**
         * Fails unless the clean instruction [at] is reached only by falling through from the one
         * before. dexlib2 keeps a label on the instruction it was on, so a hook put in front of a
         * jump target is skipped on every path that jumps there.
         */
        void fallthroughOnly(Method old, int at, String what) {
            FeatureFlow graph = new FeatureFlow(old);
            boolean only = at > 0 && at < graph.normal.size() && graph.normal.get(at - 1).contains(at);
            for (int k = 0; only && k < graph.normal.size(); k++)
                if (k != at - 1 && graph.normal.get(k).contains(at) || graph.handlers.get(k).contains(at)) only = false;
            if (!only) fail(what + " sits where Tumblr's own code can jump past it in " + old);
        }

        /** All of Tumblr's methods with a body. */
        List<Method> tumblrMethods() {
            List<Method> out = new ArrayList<>();
            for (Method m : clean.methods.values()) if (!m.getDefiningClass().startsWith(OWN) && m.getImplementation() != null) out.add(m);
            return out;
        }

        /** The classes with a method whose instructions match [test]. */
        List<ClassDef> classesWith(java.util.function.Predicate<Instruction> test) {
            List<ClassDef> out = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                if (cd.getType().startsWith(OWN)) continue;
                boolean found = false;
                for (Method m : cd.getMethods()) if (!found && m.getImplementation() != null)
                    for (Instruction i : m.getImplementation().getInstructions()) if (test.test(i)) { found = true; break; }
                if (found) out.add(cd);
            }
            return out;
        }

        /**
         * [hook] called once in [m], on [args], in front of what was instruction [cleanAt] of [old],
         * with its answer moved back into [result] unless that's -1. Marks it injected, checks its
         * place after every rule has run, and vouches for [checked], the arguments the clean code
         * shows hold what the hook takes there. True when it's there and shaped so.
         */
        boolean hookAt(Method old, Method m, int cleanAt, String hook, List<Integer> args, int result, List<Integer> checked) {
            return hookAt(old, m, cleanAt, hook, args, result, checked, false);
        }

        boolean hookAtLabel(Method old, Method m, int cleanAt, String hook, List<Integer> args, int result, List<Integer> checked) {
            return hookAt(old, m, cleanAt, hook, args, result, checked, true);
        }

        boolean hookAt(Method old, Method m, int cleanAt, String hook, List<Integer> args, int result, List<Integer> checked, boolean label) {
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return false;
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            String answer = ((MethodReference) reference(body.get(at))).getReturnType();
            Opcode move = answer.startsWith("L") || answer.startsWith("[") ? Opcode.MOVE_RESULT_OBJECT : Opcode.MOVE_RESULT;
            if (!arguments(body.get(at)).equals(args) || result >= 0 && !movesTo(get(body, at + 1), result, move)) {
                fail(hook + " doesn't take what its rule hands it in " + m);
                return false;
            }
            remove(m, at, at + (result < 0 ? 1 : 2));
            anchor(m, at, cleanAt, hook);
            if (label) labelAnchors.add(new Anchor(m, at, cleanAt, hook));
            else if (cleanAt > 0) fallthroughOnly(old, cleanAt, hook);
            vouch(m, at, checked);
            return true;
        }

        /**
         * A question at [at]: `invoke-static {args} hook`, its answer moved into a local, `if-eqz` on
         * it to the original instruction past [size] more that [tail] accepts. That original
         * instruction's index, or -1.
         */
        int guard(Method m, int at, String hook, List<Integer> args, int size, Tail tail) {
            List<Instruction> body = instructions(m);
            Instruction answer = get(body, at + 1), test = get(body, at + 2);
            int keep = at + 3 + size;
            if (!String.valueOf(reference(get(body, at))).equals(hook) || !arguments(body.get(at)).equals(args)
                    || answer == null || answer.getOpcode() != Opcode.MOVE_RESULT || firstRegister(answer) >= parameter(m, -1)
                    || test == null || test.getOpcode() != Opcode.IF_EQZ || firstRegister(test) != firstRegister(answer)
                    || target(m, at + 2) != keep || keep >= body.size() || !tail.matches(body, at + 3)) return -1;
            return keep;
        }

        /** [hook] asked first thing in [old]'s patched copy, the method's own code run when it answers false. */
        boolean guardFirst(Method old, String hook, List<Integer> args, int size, Tail tail) {
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return false;
            int keep = sites.get(0) == 0 ? guard(m, 0, hook, args, size, tail) : -1;
            if (keep < 0) {
                fail(hook + " isn't asked first thing in " + m + ", with Tumblr's own code run when it answers false");
                return false;
            }
            remove(m, 0, keep);
            return true;
        }

        /**
         * Every register a hook reads holds what the hook takes: one its rule vouched for, or a
         * parameter nothing has written over by then, of a type the hook takes. R8 reuses a
         * parameter's register once the method is done with it, so a hook naming pN further down
         * can be handed whatever went there instead: Tumblr's application start hook got a String
         * for its Context, and ART refused the whole class at launch.
         */
        void hookRegisters(FeatureSite site) {
            Method m = site.method;
            Instruction call = instructions(m).get(site.at);
            MethodReference hook = (MethodReference) reference(call);
            Set<Integer> checked = vouched.getOrDefault(site.key(), Set.of());
            List<Integer> args = arguments(call);
            int first = parameter(m, -1);
            Map<Integer, String> declared = new HashMap<>();
            int register = first;
            if (!isStatic(m)) declared.put(register++, m.getDefiningClass());
            for (CharSequence p : m.getParameterTypes()) { declared.put(register, p.toString()); register += slots(p); }
            int slot = 0;
            for (CharSequence type : hook.getParameterTypes()) {
                if (slot >= args.size()) break;
                int read = args.get(slot);
                slot += slots(type);
                if (checked.contains(read)) continue;
                String held = declared.get(read);
                if (held == null) fail(hook + " reads v" + read + " in " + m + ", a local no rule shows holds what it takes");
                else if (overwritten(m, read, site.at)) fail(hook + " reads p" + (read - first) + " in " + m
                        + " where an instruction that writes over that parameter can run first");
                else if (!assignable(held, type.toString())) fail(hook + " takes " + type + " but reads p" + (read - first)
                        + ", a " + held + ", in " + m);
            }
        }

        /** Whether a write to [register] can run before instruction [at], along any branch or handler. */
        boolean overwritten(Method m, int register, int at) {
            FeatureFlow graph = flow(m);
            List<Instruction> body = instructions(m);
            BitSet reached = new BitSet();
            Deque<Integer> work = new ArrayDeque<>();
            for (int k = 0; k < body.size(); k++) if (writes(body.get(k), register)) work.addAll(graph.normal.get(k));
            while (!work.isEmpty()) {
                int k = work.poll();
                if (reached.get(k)) continue;
                reached.set(k);
                work.addAll(graph.normal.get(k));
                work.addAll(graph.handlers.get(k));
            }
            return reached.get(at);
        }

        /**
         * Whether a value of type [held] fits a parameter of type [wanted]. Classes outside the APK
         * can't be followed, so a chain that leaves it doesn't refute; java.lang's final value types
         * are known.
         */
        boolean assignable(String held, String wanted) {
            if (held.equals(wanted)) return true;
            boolean heldObject = held.startsWith("L") || held.startsWith("["), wantedObject = wanted.startsWith("L") || wanted.startsWith("[");
            if (heldObject != wantedObject) return false;
            if (!heldObject) return "ZBSCI".contains(held) && "ZBSCI".contains(wanted);
            if (wanted.equals("Ljava/lang/Object;")) return true;
            Map<String, Set<String>> finals = Map.of(STRING_TYPE, Set.of("Ljava/lang/CharSequence;", "Ljava/io/Serializable;", "Ljava/lang/Comparable;"),
                    "Ljava/lang/Integer;", Set.of("Ljava/lang/Number;", "Ljava/io/Serializable;", "Ljava/lang/Comparable;"),
                    "Ljava/lang/Boolean;", Set.of("Ljava/io/Serializable;", "Ljava/lang/Comparable;"));
            Deque<String> work = new ArrayDeque<>(List.of(held));
            Set<String> seen = new HashSet<>();
            boolean unknown = false;
            while (!work.isEmpty()) {
                String type = work.poll();
                if (!seen.add(type) || type.equals("Ljava/lang/Object;")) continue;
                if (type.equals(wanted)) return true;
                if (finals.containsKey(type)) { if (finals.get(type).contains(wanted)) return true; continue; }
                ClassDef cd = patched.classes.get(type);
                if (cd == null) { unknown = true; continue; }
                if (cd.getSuperclass() != null) work.add(cd.getSuperclass());
                work.addAll(cd.getInterfaces());
            }
            return unknown;
        }

        /**
         * The HushTumblr row at the end of Tumblr's Settings screen: the rows' builder, the key the
         * screen's list holds a row by, the tap on a row, and the title stub. The settings patch
         * leaves the row out with a warning when Tumblr's screen changed shape, so a clean target
         * that doesn't resolve asks for nothing here, and any of the row's calls left in fails as
         * unclaimed.
         */
        void settingsRow(Contract c) {
            String hub = c.strings.get(0), title = c.strings.get(1), owner = c.strings.get(2);
            List<Method> methods = new ArrayList<>();
            for (Method m : clean.methods.values()) if (m.getDefiningClass().startsWith(hub) && m.getImplementation() != null) methods.add(m);
            List<Method> builders = new ArrayList<>();
            for (Method m : methods) if (!isStatic(m) && descriptor(m).equals("()Ljava/util/List;")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), title))) builders.add(m);
            if (builders.size() != 1) return;
            Method builder = builders.get(0);
            List<Instruction> was = instructions(builder);
            int size = was.size();
            String rowType = null;
            for (Instruction i : was) if (i.getOpcode() == Opcode.NEW_INSTANCE) { rowType = String.valueOf(reference(i)); break; }
            ClassDef rowClass = rowType == null ? null : clean.classes.get(rowType);
            if (rowClass == null || size < 3) return;
            List<Method> constructors = new ArrayList<>(), titles = new ArrayList<>(), kinds = new ArrayList<>();
            for (Method m : rowClass.getMethods()) if (m.getName().equals("<init>") && m.getParameterTypes().size() == 4
                    && m.getParameterTypes().get(1).toString().equals("I") && m.getParameterTypes().get(3).toString().equals("Ljava/lang/Integer;")) constructors.add(m);
            if (constructors.size() != 1) return;
            Method constructor = constructors.get(0);
            String kindType = constructor.getParameterTypes().get(0).toString(), iconType = constructor.getParameterTypes().get(2).toString();
            for (Method m : rowClass.getMethods()) if (!isStatic(m)) {
                if (!m.getName().equals("hashCode") && descriptor(m).equals("()I")) titles.add(m);
                if (descriptor(m).equals("()" + kindType)) kinds.add(m);
            }
            Instruction handBack = was.get(size - 3);
            if (titles.size() != 1 || kinds.size() != 1 || handBack.getOpcode() != Opcode.INVOKE_STATIC || called(handBack) == null
                    || !descriptor(called(handBack)).equals("(Ljava/util/List;)Ljava/util/List;") || arguments(handBack).size() != 1
                    || was.get(size - 2).getOpcode() != Opcode.MOVE_RESULT_OBJECT || was.get(size - 1).getOpcode() != Opcode.RETURN_OBJECT) return;
            String kindGetter = kinds.get(0).toString();
            List<Method> keys = new ArrayList<>(), clicks = new ArrayList<>();
            for (Method m : methods) if (instructions(m).stream().anyMatch(i -> String.valueOf(reference(i)).equals(kindGetter))) {
                if (isStatic(m) && descriptor(m).equals("(" + rowType + ")Ljava/lang/Object;")) keys.add(m);
                if (!isStatic(m) && descriptor(m).equals("()V")) clicks.add(m);
            }
            if (keys.size() != 1 || clicks.size() != 1) return;
            String keyFunction = keys.get(0).toString();
            List<Method> keyCallers = new ArrayList<>();
            for (Method m : methods) if (instructions(m).stream().anyMatch(i -> String.valueOf(reference(i)).equals(keyFunction))) keyCallers.add(m);
            if (keyCallers.size() != 1) return;
            // 46.8.1.100 makes the key private behind a one-register synthetic accessor, so the hook
            // goes in the accessor's one caller, a lambda outside the screen's package.
            List<Instruction> forward = instructions(keyCallers.get(0));
            String keyTarget = isStatic(keyCallers.get(0)) && AccessFlags.SYNTHETIC.isSet(keyCallers.get(0).getAccessFlags()) && forward.size() == 3
                    && forward.get(0).getOpcode() == Opcode.INVOKE_STATIC && String.valueOf(reference(forward.get(0))).equals(keyFunction)
                    && arguments(forward.get(0)).size() == 1 && forward.get(1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                    && forward.get(2).getOpcode() == Opcode.RETURN_OBJECT ? keyCallers.get(0).toString() : keyFunction;
            if (!keyTarget.equals(keyFunction)) {
                keyCallers.clear();
                for (Method m : clean.methods.values()) if (m.getImplementation() != null
                        && instructions(m).stream().anyMatch(i -> String.valueOf(reference(i)).equals(keyTarget))) keyCallers.add(m);
                if (keyCallers.size() != 1) return;
            }
            Method keyCaller = keyCallers.get(0), click = clicks.get(0);
            List<Instruction> keyBody = instructions(keyCaller);
            int keyCall = firstIndex(keyBody, 0, i -> String.valueOf(reference(i)).equals(keyTarget));
            Instruction keyResult = get(keyBody, keyCall + 1), keyReturn = get(keyBody, keyCall + 2);
            if (keyResult == null || keyResult.getOpcode() != Opcode.MOVE_RESULT_OBJECT || keyReturn == null
                    || keyReturn.getOpcode() != Opcode.RETURN_OBJECT || firstRegister(keyReturn) != firstRegister(keyResult)) return;
            List<String> rowFields = new ArrayList<>();
            ClassDef clicker = clean.classes.get(click.getDefiningClass());
            if (clicker != null) for (Field f : clicker.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals(rowType))
                rowFields.add(f.getDefiningClass() + "->" + f.getName() + ":" + f.getType());
            if (rowFields.size() != 1) return;

            // The row, added in front of the rows' hand-back when titleRes answers a title.
            String titleRes = owner + "->titleRes()I";
            Method m = actual(builder);
            List<Integer> sites = calls(m, titleRes, 1);
            if (m != null && sites.size() == 1) {
                List<Instruction> body = instructions(m);
                int at = sites.get(0), list = arguments(handBack).get(0), locals = parameter(m, -1);
                Set<String> read = new HashSet<>();
                for (Instruction i : was) if (i.getOpcode() == Opcode.SGET_OBJECT) read.add(String.valueOf(reference(i)));
                boolean shaped = at + 11 < body.size() && arguments(body.get(at)).isEmpty();
                int vt = shaped ? firstRegister(body.get(at + 1)) : -1, vk = -1, vi = -1, vn = -1, vr = -1;
                if (shaped) {
                    Instruction kind = body.get(at + 3), receiver = body.get(at + 4), icon = body.get(at + 5), none = body.get(at + 7), made = body.get(at + 8);
                    vk = firstRegister(kind); vi = firstRegister(receiver); vn = firstRegister(none); vr = firstRegister(made);
                    MethodReference getter = called(icon);
                    shaped = body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 2).getOpcode() == Opcode.IF_EQZ
                            && firstRegister(body.get(at + 2)) == vt && target(m, at + 2) == at + 11
                            && kind.getOpcode() == Opcode.SGET_OBJECT && field(kind).getType().equals(kindType) && read.contains(String.valueOf(reference(kind)))
                            && receiver.getOpcode() == Opcode.SGET_OBJECT && read.contains(String.valueOf(reference(receiver)))
                            && icon.getOpcode() == Opcode.INVOKE_STATIC && getter != null && getter.getDefiningClass().startsWith(ROW_ICONS)
                            && descriptor(getter).equals("(" + field(receiver).getType() + ")" + iconType) && arguments(icon).equals(List.of(vi))
                            && movesTo(body.get(at + 6), vi, Opcode.MOVE_RESULT_OBJECT)
                            && none.getOpcode() == Opcode.CONST_4 && ((NarrowLiteralInstruction) none).getNarrowLiteral() == 0
                            && made.getOpcode() == Opcode.NEW_INSTANCE && String.valueOf(reference(made)).equals(rowType)
                            && body.get(at + 9).getOpcode() == Opcode.INVOKE_DIRECT && String.valueOf(reference(body.get(at + 9))).equals(constructor.toString())
                            && arguments(body.get(at + 9)).equals(List.of(vr, vk, vt, vi, vn))
                            && body.get(at + 10).getOpcode() == Opcode.INVOKE_INTERFACE
                            && String.valueOf(reference(body.get(at + 10))).equals("Ljava/util/List;->add(Ljava/lang/Object;)Z")
                            && arguments(body.get(at + 10)).equals(List.of(list, vr))
                            && new HashSet<>(List.of(vt, vk, vi, vn, vr, list)).size() == 6
                            && List.of(vt, vk, vi, vn, vr).stream().allMatch(r -> r < locals);
                }
                if (!shaped) fail("the HushTumblr row isn't added to Tumblr's Settings rows in front of their hand-back in " + m);
                else {
                    remove(m, at, at + 11);
                    anchor(m, at, size - 3, titleRes);
                    fallthroughOnly(builder, size - 3, titleRes);
                }
            }
            // Its key, through rowKey right after Tumblr works one out.
            int keyRow = arguments(keyBody.get(keyCall)).get(0), keyAnswer = firstRegister(keyResult);
            hookAt(keyCaller, actual(keyCaller), keyCall + 2, owner + "->rowKey(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;",
                    List.of(keyRow, keyAnswer), keyAnswer, List.of(keyRow, keyAnswer));
            // The tap, asking onClick with the tapped row first thing.
            String onClick = owner + "->onClick(Ljava/lang/Object;)Z";
            Method tap = actual(click);
            List<Integer> taps = calls(tap, onClick, 1);
            if (tap != null && taps.size() == 1) {
                List<Instruction> body = instructions(tap);
                Instruction row = body.get(0);
                int held = row.getOpcode() == Opcode.IGET_OBJECT ? firstRegister(row) : -1;
                int keep = taps.get(0) == 1 && held >= 0 && held < parameter(tap, -1) && ((TwoRegisterInstruction) row).getRegisterB() == parameter(tap, -1)
                        && String.valueOf(reference(row)).equals(rowFields.get(0)) ? guard(tap, 1, onClick, List.of(held), 1, RETURN_NOTHING) : -1;
                if (keep < 0) fail(onClick + " isn't asked first thing in " + tap + " with the tapped row");
                else { remove(tap, 0, keep); vouch(tap, 1, List.of(held)); }
            }
            // The title stub, reading a row's title through its getter.
            Method stub = null;
            ClassDef rowHooks = patched.classes.get(owner);
            if (rowHooks != null) for (Method s : rowHooks.getMethods()) if (s.getName().equals("titleOf") && isStatic(s)) stub = s;
            List<Instruction> body = stub == null || stub.getImplementation() == null ? List.of() : instructions(stub);
            int item = stub == null || stub.getParameterTypes().size() != 1 ? -1 : parameter(stub, 0);
            if (body.size() != 4 || body.get(0).getOpcode() != Opcode.CHECK_CAST || firstRegister(body.get(0)) != item
                    || !String.valueOf(reference(body.get(0))).equals(rowType) || body.get(1).getOpcode() != Opcode.INVOKE_VIRTUAL
                    || !String.valueOf(reference(body.get(1))).equals(titles.get(0).toString()) || !arguments(body.get(1)).equals(List.of(item))
                    || body.get(2).getOpcode() != Opcode.MOVE_RESULT || body.get(3).getOpcode() != Opcode.RETURN
                    || firstRegister(body.get(3)) != firstRegister(body.get(2))) fail(owner + "->titleOf doesn't read a row's title through " + titles.get(0));
        }

        /**
         * Tumblr's feature check: the one instance method of the feature enum's companion that takes
         * a feature and its server value. Its one static (String, String, boolean) comparison's
         * answer goes through the hook, with the feature, right after it's moved into its register.
         */
        void featureSwitch(Contract c) {
            String hook = c.strings.get(0), enumText = c.strings.get(1);
            List<ClassDef> enums = new ArrayList<>();
            for (ClassDef cd : clean.classesHolding(enumText)) if ("Ljava/lang/Enum;".equals(cd.getSuperclass()))
                for (Method m : cd.getMethods()) if (m.getName().equals("<clinit>") && clean.texts.get(m.toString()).contains(enumText)) { enums.add(cd); break; }
            ClassDef feature = uniqueClass(enums, "Tumblr's feature enum");
            ClassDef companion = uniqueClass(clean.classesHolding(c.strings.get(2)), "Tumblr's feature check");
            boolean found = false;
            if (feature != null && companion != null) {
                List<Method> checks = new ArrayList<>();
                for (Method m : companion.getMethods()) if (!isStatic(m) && m.getImplementation() != null
                        && descriptor(m).equals("(" + feature.getType() + STRING_TYPE + ")Z")) checks.add(m);
                Method old = unique(checks, "the feature check comparing a flag's server value");
                if (old != null) {
                    List<Instruction> was = instructions(old);
                    List<Integer> compares = new ArrayList<>();
                    for (int at = 0; at < was.size(); at++) if (was.get(at).getOpcode() == Opcode.INVOKE_STATIC && called(was.get(at)) != null
                            && descriptor(called(was.get(at))).equals("(Ljava/lang/String;Ljava/lang/String;Z)Z")) compares.add(at);
                    Instruction moved = compares.size() == 1 ? get(was, compares.get(0) + 1) : null;
                    if (moved == null || moved.getOpcode() != Opcode.MOVE_RESULT) fail("the feature check has no one comparison taken into a register");
                    else {
                        int answer = firstRegister(moved);
                        found = hookAt(old, actual(old), compares.get(0) + 2, hook, List.of(parameter(old, 0), answer), answer, List.of(answer));
                    }
                }
            }
            capability(c.callee, found);
        }

        /**
         * Each timeline page constructor hands its items, its first parameter, through the hook first
         * thing, and each subclass keeping its own copy of them filters that copy, see [timelineCopies].
         */
        void timelineList(Contract c) {
            boolean found = true;
            for (String key : c.strings.subList(1, 3)) {
                Method old = clean.methods.get(key);
                if (old == null || old.getImplementation() == null) { fail(key + " is absent from the clean target"); found = false; continue; }
                int items = parameter(old, 0);
                found &= hookAt(old, actual(old), 0, c.strings.get(0), List.of(items), items, List.of());
            }
            boolean copies = timelineCopies(c.strings.get(3), c.strings.get(2));
            boolean direct = directPost(c.strings.get(4), c.strings.get(5));
            capability(c.callee, found && copies && direct);
        }

        /**
         * The one query that opens a post by itself, which takes Tumblr's service and answers a call,
         * tells [hook] the id it's asking for right before its [ask]. The id is that call's last
         * argument, and a clean call shows the register holds one. True when it's so.
         */
        boolean directPost(String hook, String ask) {
            String service = ask.substring(0, ask.indexOf("->"));
            List<Method> queries = new ArrayList<>();
            for (Method old : tumblrMethods()) {
                if (old.getParameterTypes().size() == 1 && old.getParameterTypes().get(0).toString().equals(service)
                        && old.getReturnType().equals("Lretrofit2/Call;")
                        && firstIndex(instructions(old), 0, i -> ask.equals(String.valueOf(reference(i)))) >= 0) queries.add(old);
            }
            if (queries.size() != 1) { fail(queries.size() + " queries ask " + ask + ", not one"); return false; }
            Method old = queries.get(0);
            List<Instruction> before = instructions(old);
            int at = firstIndex(before, 0, i -> ask.equals(String.valueOf(reference(i))));
            int id = arguments(before.get(at)).get(2);
            return hookAt(old, actual(old), at, hook, List.of(id), -1, List.of(id));
        }

        /**
         * Each constructor of a subclass of the base page class whose first instruction hands one of
         * its own list parameters to the base page constructor puts that list through the hook just
         * before, since the subclass keeps its own copy of it. A subclass answering its own items
         * with no such constructor is one the filter can't reach. True when every one is so.
         */
        boolean timelineCopies(String hook, String base) {
            String owner = base.substring(0, base.indexOf("->"));
            boolean found = true;
            int seen = 0;
            for (ClassDef cd : clean.classes.values()) {
                if (!owner.equals(cd.getSuperclass())) continue;
                boolean hands = false, answers = false;
                for (Method old : cd.getMethods()) {
                    answers |= old.getName().equals("getTimelineObjects") && old.getParameterTypes().isEmpty()
                            && old.getReturnType().equals("Ljava/util/List;");
                    Instruction first = old.getName().equals("<init>") && old.getImplementation() != null ? get(instructions(old), 0) : null;
                    if (first == null || first.getOpcode() != Opcode.INVOKE_DIRECT && first.getOpcode() != Opcode.INVOKE_DIRECT_RANGE
                            || !base.equals(String.valueOf(reference(first)))) continue;
                    int items = arguments(first).get(1);
                    boolean list = false;
                    for (int k = 0; k < old.getParameterTypes().size(); k++)
                        list |= old.getParameterTypes().get(k).toString().equals("Ljava/util/List;") && parameter(old, k) == items;
                    if (!list) continue;
                    hands = true;
                    seen++;
                    found &= hookAt(old, actual(old), 0, hook, List.of(items), items, List.of());
                }
                if (answers && !hands) { fail(cd.getType() + " keeps its own timeline items and no constructor hands them to " + base); found = false; }
            }
            if (seen == 0) { fail("no subclass of " + owner + " hands its items to " + base); found = false; }
            return found;
        }

        /**
         * The question a timeline fragment asks about each loaded page. Tumblr hands every page to one
         * method of the fragment, which takes an empty one for the end of the feed. Right after its
         * own items.isEmpty() the hook gets the fragment, the load type, the page's next link and
         * that answer: 0 runs Tumblr's code, 1 takes the page's links and loads the next page the
         * way the fragment's own scroll does, 2 runs a copy of Tumblr's empty first page branch.
         * Each member is read from the clean method, so the injected block is held to Tumblr's own.
         */
        void timelinePaging(Contract c) {
            if (users(c).stream().noneMatch(this::flag)) return;
            String hook = c.strings.get(0), fragment = c.strings.get(1), links = c.strings.get(2), link = c.strings.get(3);
            String reason = hook + " doesn't go on from an emptied page the way its rule says";
            ClassDef owner = clean.classes.get(fragment);
            List<Method> deliveries = new ArrayList<>();
            if (owner != null) for (Method candidate : owner.getMethods()) {
                List<? extends CharSequence> p = candidate.getParameterTypes();
                if (!isStatic(candidate) && candidate.getImplementation() != null && candidate.getReturnType().equals("V") && p.size() == 5
                        && p.get(1).toString().equals("Ljava/util/List;") && p.get(2).toString().equals(links)
                        && p.get(3).toString().equals("Ljava/util/Map;") && p.get(4).toString().equals("Z")) deliveries.add(candidate);
            }
            Method old = unique(deliveries, "timeline page delivery");
            if (old == null) return;
            List<Instruction> b = instructions(old);
            String mode = old.getParameterTypes().get(0).toString(), paging = mode + "->PAGINATION:" + mode;
            int self = parameter(old, -1), type = parameter(old, 0), items = parameter(old, 1), page = parameter(old, 2);
            int asked = firstIndex(b, 0, i -> callIs(i, Opcode.INVOKE_INTERFACE, "Ljava/util/List;->isEmpty()Z", items)), place = asked + 2;
            Instruction kept = get(b, asked + 1), one = get(b, place), constant = get(b, place + 2);
            boolean shape = asked >= 0 && kept != null && kept.getOpcode() == Opcode.MOVE_RESULT && one != null && one.getOpcode() == Opcode.CONST_4
                    && constant != null && old.getImplementation().getRegisterCount() <= 16 && !old.getImplementation().getTryBlocks().iterator().hasNext();
            int answer = shape ? firstRegister(kept) : -1, scratch = shape ? firstRegister(one) : -1;
            shape = shape && literalIs(one, Opcode.CONST_4, scratch, 1) && movesTo(get(b, place + 1), answer, Opcode.IF_EQZ)
                    && constant.getOpcode() == Opcode.SGET_OBJECT && paging.equals(String.valueOf(reference(constant)))
                    && (movePair(get(b, place + 3), Opcode.IF_NE, type, firstRegister(constant)) || movePair(get(b, place + 3), Opcode.IF_NE, firstRegister(constant), type))
                    && scratch < self && scratch != answer && answer != self && answer != type && answer != page;
            // Nothing branches past the hook or writes what it reads, so it's asked once a page. A test
            // that jumps forward no further than the emptiness check (47.0's map refresh, skipped for
            // a cached page) still reaches it.
            for (int k = 0; shape && k < place; k++) {
                Instruction i = b.get(k);
                int to = i instanceof OffsetInstruction ? target(old, k) : -1;
                shape = (!(i instanceof OffsetInstruction) || conditionalBranch(i) && to > k && to <= asked)
                        && i.getOpcode().canContinue() && !writes(i, self) && !writes(i, type) && !writes(i, page);
            }
            // Tumblr's own branch for an empty first page: the last-page flag, the empty view, return.
            int first = shape ? target(old, place + 3) : -1;
            FieldReference end = field(get(b, first));
            MethodReference view = called(get(b, first + 1));
            shape = shape && first > place + 3 && end != null && end.getType().equals("Z") && fieldIs(get(b, first), Opcode.IPUT_BOOLEAN, end.toString(), scratch, self)
                    && view != null && view.getDefiningClass().equals(fragment) && descriptor(view).equals("()V")
                    && callIs(get(b, first + 1), Opcode.INVOKE_VIRTUAL, view.toString(), self) && get(b, first + 2) != null && get(b, first + 2).getOpcode() == Opcode.RETURN_VOID;
            Set<String> getters = new TreeSet<>();
            List<Integer> stores = new ArrayList<>(), drops = new ArrayList<>();
            for (int k = 0; k < b.size(); k++) {
                Instruction i = b.get(k);
                MethodReference getter = called(i);
                if (getter != null && i.getOpcode() == Opcode.INVOKE_VIRTUAL && getter.getDefiningClass().equals(links)
                        && descriptor(getter).equals("()" + link) && arguments(i).equals(List.of(page))) getters.add(getter.toString());
                FieldReference f = field(i);
                if (f == null || i.getOpcode() != Opcode.IPUT_OBJECT || ((TwoRegisterInstruction) i).getRegisterB() != self) continue;
                if (f.getType().equals("Landroid/os/Parcelable;") && firstRegister(i) == page) stores.add(k);
                if (f.getType().equals("Lretrofit2/Call;") && f.getDefiningClass().equals(fragment)) drops.add(k);
            }
            shape = shape && getters.size() == 1 && stores.size() == 1 && drops.size() == 1 && stores.get(0) > place && drops.get(0) > place;
            FieldReference linkField = shape ? field(b.get(stores.get(0))) : null;
            MethodReference settle = shape ? called(get(b, drops.get(0) + 1)) : null;
            shape = shape && fieldIs(get(b, stores.get(0) + 1), Opcode.IPUT_BOOLEAN, end.toString(), firstRegister(get(b, stores.get(0) + 1)), self)
                    && settle != null && settle.getDefiningClass().equals(fragment) && descriptor(settle).equals("(" + mode + ")V")
                    && callIs(get(b, drops.get(0) + 1), Opcode.INVOKE_VIRTUAL, settle.toString(), self, type);
            List<Method> loads = new ArrayList<>();
            for (Method candidate : owner.getMethods()) if (!isStatic(candidate) && !AccessFlags.PRIVATE.isSet(candidate.getAccessFlags())
                    && candidate.getImplementation() != null && descriptor(candidate).equals("(" + mode + "Z)V")) loads.add(candidate);
            Method load = unique(loads, "timeline page load");
            if (load == null) return;
            // Tumblr's own next-page call, made when a scroll nears the end: the constant, true, the load.
            boolean own = false;
            for (Method candidate : owner.getMethods()) {
                List<Instruction> body = instructions(candidate);
                for (int k = 2; k < body.size(); k++) own |= called(body.get(k)) != null && body.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL
                        && load.toString().equals(called(body.get(k)).toString()) && arguments(body.get(k)).size() == 3
                        && movesTo(body.get(k - 2), arguments(body.get(k)).get(1), Opcode.SGET_OBJECT) && paging.equals(String.valueOf(reference(body.get(k - 2))))
                        && literalIs(body.get(k - 1), Opcode.CONST_4, arguments(body.get(k)).get(2), 1);
            }
            if (!shape || !own) { fail("timeline page delivery changed, so " + hook + " has no proven place in " + old); return; }

            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return;
            int at = sites.get(0), start = at - 4, stock = at + 14;
            List<Instruction> body = instructions(m);
            boolean injected = start >= 0 && stock < body.size()
                    && literalIs(get(body, start), Opcode.CONST_4, scratch, 0)
                    && movesTo(get(body, start + 1), page, Opcode.IF_EQZ) && target(m, start + 1) == at
                    && callIs(get(body, start + 2), Opcode.INVOKE_VIRTUAL, getters.iterator().next(), page)
                    && movesTo(get(body, start + 3), scratch, Opcode.MOVE_RESULT_OBJECT)
                    && callIs(body.get(at), Opcode.INVOKE_STATIC, hook, self, type, scratch, answer)
                    && movesTo(get(body, at + 1), scratch, Opcode.MOVE_RESULT)
                    && movesTo(get(body, at + 2), scratch, Opcode.IF_EQZ) && target(m, at + 2) == stock
                    && literalIs(get(body, at + 3), Opcode.CONST_4, answer, 1)
                    && movePair(get(body, at + 4), Opcode.IF_EQ, scratch, answer) && target(m, at + 4) == at + 8
                    && fieldIs(get(body, at + 5), Opcode.IPUT_BOOLEAN, end.toString(), answer, self)
                    && callIs(get(body, at + 6), Opcode.INVOKE_VIRTUAL, view.toString(), self)
                    && get(body, at + 7).getOpcode() == Opcode.RETURN_VOID
                    && fieldIs(get(body, at + 8), Opcode.IPUT_OBJECT, linkField.toString(), page, self)
                    && movesTo(get(body, at + 9), scratch, Opcode.SGET_OBJECT) && paging.equals(String.valueOf(reference(get(body, at + 9))))
                    && movePair(get(body, at + 10), Opcode.IF_EQ, type, scratch) && target(m, at + 10) == at + 12
                    && callIs(get(body, at + 11), Opcode.INVOKE_VIRTUAL, settle.toString(), self, type)
                    && callIs(get(body, at + 12), Opcode.INVOKE_VIRTUAL, load.toString(), self, scratch, answer)
                    && get(body, at + 13).getOpcode() == Opcode.RETURN_VOID;
            if (!injected) { fail(reason + " in " + m); return; }
            remove(m, start, stock);
            anchor(m, start, place, hook);
            fallthroughOnly(old, place, hook);
            // The scratch local and the register Tumblr kept its own answer in, which was a parameter's.
            vouch(m, at, List.of(scratch, answer));
            // A shared hook's rule sits in the settings column, which asks for no family control. This one reads switches.
            controls(patched.methods.get(hook), true);
        }

        static boolean callIs(Instruction i, Opcode op, String ref, Integer... args) {
            return i != null && i.getOpcode() == op && ref.equals(String.valueOf(reference(i))) && arguments(i).equals(List.of(args));
        }

        static boolean fieldIs(Instruction i, Opcode op, String ref, int value, int receiver) {
            return i != null && i.getOpcode() == op && ref.equals(String.valueOf(reference(i))) && firstRegister(i) == value
                    && (receiver < 0 || i instanceof TwoRegisterInstruction t && t.getRegisterB() == receiver);
        }

        static boolean literalIs(Instruction i, Opcode op, int register, int value) {
            return i != null && i.getOpcode() == op && firstRegister(i) == register
                    && i instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == value;
        }

        Method nativeMethod(String ref, String reason) {
            Method m = clean.methods.get(ref);
            if (m == null || m.getImplementation() == null || clean.duplicates.contains(ref)
                    || clean.duplicates.contains(m.getDefiningClass())) { fail(reason + ": missing clean " + ref); return null; }
            return m;
        }

        /** Watch every native method in a fenced class; other selected rules can still mark their own edits. */
        void preserveClass(String type) {
            ClassDef cd = clean.classes.get(type);
            if (cd == null) return;
            for (Method m : cd.getMethods()) if (m.getImplementation() != null) {
                actual(m);
                edits.computeIfAbsent(m.toString(), k -> new FeatureEdits());
            }
        }

        boolean deadAt(Method m, int at, int register) {
            FeatureFlow graph = flow(m);
            BitSet seen = new BitSet();
            Deque<Integer> work = new ArrayDeque<>(List.of(at));
            List<Instruction> body = instructions(m);
            while (!work.isEmpty()) {
                int k = work.poll();
                if (k < 0 || k >= body.size() || seen.get(k)) continue;
                seen.set(k);
                Instruction i = body.get(k);
                if (valueReads(i).stream().anyMatch(read -> read[0] == register || read[1] == 'W' && read[0] + 1 == register)) return false;
                // valueReads leaves a call's arguments to the signature checks, so they're read here.
                if ((i instanceof FiveRegisterInstruction || i instanceof RegisterRangeInstruction)
                        && Arrays.stream(invokeRegisters(i)).anyMatch(read -> read == register)) return false;
                work.addAll(graph.handlers.get(k));
                if (!writes(body.get(k), register)) work.addAll(graph.normal.get(k));
            }
            return true;
        }

        boolean hasField(FeatureIndex index, String type, String name, String value, int required, int forbidden) {
            ClassDef cd = index.classes.get(type);
            int found = 0;
            if (cd != null) for (Field f : cd.getFields()) if (f.getName().equals(name) && f.getType().equals(value)
                    && (f.getAccessFlags() & required) == required && (f.getAccessFlags() & forbidden) == 0) found++;
            return found == 1;
        }

        boolean implementsBridge(String type, String face) {
            ClassDef old = clean.classes.get(type), host = patched.classes.get(type), bridge = patched.classes.get(face);
            return old != null && host != null && bridge != null && !old.getInterfaces().contains(face)
                    && host.getInterfaces().contains(face) && AccessFlags.PUBLIC.isSet(bridge.getAccessFlags())
                    && AccessFlags.INTERFACE.isSet(bridge.getAccessFlags());
        }

        boolean immutableBridge(String type, String face, String method, String value, String name, Opcode load) {
            return immutableBridge(type, face, method, value, name, value, load);
        }

        boolean immutableBridge(String type, String face, String method, String value, String name, String fieldValue, Opcode load) {
            int required = AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue();
            Method bridge = actual(type + "->" + method + "()" + value);
            List<Instruction> b = bridge == null ? List.of() : instructions(bridge);
            boolean object = value.startsWith("L") || value.startsWith("[");
            return implementsBridge(type, face) && hasField(clean, type, name, fieldValue, required, AccessFlags.STATIC.getValue())
                    && hasField(patched, type, name, fieldValue, required, AccessFlags.STATIC.getValue())
                    && !clean.methods.containsKey(type + "->" + method + "()" + value) && bridge != null && !isStatic(bridge)
                    && AccessFlags.PUBLIC.isSet(bridge.getAccessFlags()) && b.size() == 2
                    && fieldIs(b.get(0), load, type + "->" + name + ":" + fieldValue, 0, parameter(bridge, -1))
                    && movesTo(b.get(1), 0, object ? Opcode.RETURN_OBJECT : Opcode.RETURN);
        }

        boolean covariantBridge(String type, String face, String name, String result, MethodReference getter) {
            if (getter == null || !publicGetter(getter, getter.getReturnType()) || !assignable(getter.getReturnType(), result)) return false;
            Method m = actual(type + "->" + name + "()" + result);
            Method declaration = patched.methods.get(face + "->" + name + "()" + result);
            List<Instruction> b = m == null ? List.of() : instructions(m);
            boolean object = result.startsWith("L") || result.startsWith("[");
            return implementsBridge(type, face) && declaration != null && AccessFlags.PUBLIC.isSet(declaration.getAccessFlags())
                    && AccessFlags.ABSTRACT.isSet(declaration.getAccessFlags()) && m != null && !isStatic(m) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                    && !clean.methods.containsKey(m.toString()) && b.size() == 3
                    && callIs(b.get(0), Opcode.INVOKE_VIRTUAL, getter.toString(), parameter(m, -1))
                    && movesTo(b.get(1), 0, object ? Opcode.MOVE_RESULT_OBJECT : Opcode.MOVE_RESULT)
                    && movesTo(b.get(2), 0, object ? Opcode.RETURN_OBJECT : Opcode.RETURN);
        }

        /** Fresh native UUID provenance and balanced request/credential epochs are shared by account features. */
        void accountIdentity(Contract c) {
            if (users(c).stream().noneMatch(this::flag)) return;
            String hooks = c.strings.get(0), user = c.strings.get(1), request = c.strings.get(2), service = c.strings.get(3),
                    credentials = c.strings.get(4), logout = c.strings.get(5), response = c.strings.get(6), face = c.strings.get(7), uuid = c.strings.get(8);
            String lifecycle = "account lifecycle cleanup changed", fresh = "fresh account UUID bridge changed";
            for (String type : List.of(user, request, service, credentials, logout)) preserveClass(type);
            String uuidName = uuid.substring(uuid.indexOf("->") + 2, uuid.lastIndexOf(':'));
            if (!immutableBridge(user, face, "hushAccountId", STRING_TYPE, uuidName, Opcode.IGET_OBJECT)) fail(fresh + ": immutable fresh field");
            Method persist = nativeMethod(user + "->N()V", lifecycle);
            if (persist != null) {
                List<Instruction> b = instructions(persist);
                int read = firstIndex(b, 0, i -> fieldIs(i, Opcode.IGET_OBJECT, uuid, 0, parameter(persist, -1)));
                boolean shape = !isStatic(persist) && AccessFlags.PUBLIC.isSet(persist.getAccessFlags()) && persist.getImplementation().getRegisterCount() == 2
                        && !b.isEmpty() && b.get(b.size() - 1).getOpcode() == Opcode.RETURN_VOID
                        && b.stream().filter(i -> i.getOpcode() == Opcode.RETURN_VOID).count() == 1
                        && b.stream().noneMatch(i -> i instanceof OffsetInstruction) && persist.getImplementation().getTryBlocks().isEmpty()
                        && read >= 0 && callIs(get(b, read + 1), Opcode.INVOKE_STATIC, user + "->A0(" + STRING_TYPE + ")V", 0);
                if (!shape) fail(fresh + ": native UUID persistence");
                hookAt(persist, actual(persist), 0, hooks + "->beginAccountChange(Ljava/lang/Object;)V", List.of(parameter(persist, -1)), -1, List.of());
                hookAtLabel(persist, actual(persist), b.size() - 1, hooks + "->commitAccount()V", List.of(), -1, List.of());
            }
            Method constructor = nativeMethod(user + "-><init>(" + response + ")V", fresh);
            if (constructor != null) {
                List<Instruction> b = instructions(constructor);
                int bindings = 0;
                for (int k = 0; k + 2 < b.size(); k++) if (isCall(b.get(k), "Lcom/tumblr/rumblr/model/UserInfo;", "getUserUuid", "()" + STRING_TYPE)
                        && b.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && b.get(k + 2).getOpcode() == Opcode.IPUT_OBJECT
                        && uuid.equals(String.valueOf(reference(b.get(k + 2)))) && firstRegister(b.get(k + 1)) == firstRegister(b.get(k + 2))) bindings++;
                if (bindings != 1) fail(fresh + ": native constructor UUID binding");
            }
            Method writer = nativeMethod(user + "->A0(" + STRING_TYPE + ")V", fresh);
            if (writer != null && (!isStatic(writer) || !clean.texts.get(writer.toString()).contains("user_uuid")
                    || callSites(instructions(writer), "Lcom/tumblr/Remember;->o(" + STRING_TYPE + STRING_TYPE + ")Lcom/tumblr/Remember;").size() != 1)) fail(fresh + ": UUID writer");

            Method made = nativeMethod(request + "-><init>(" + service + ")V", lifecycle);
            if (made != null) {
                List<Instruction> b = instructions(made);
                if (made.getImplementation().getRegisterCount() != 2 || b.size() != 3 || !made.getImplementation().getTryBlocks().isEmpty()
                        || !callIs(b.get(0), Opcode.INVOKE_DIRECT, "Ljava/lang/Object;-><init>()V", 0)
                        || !fieldIs(b.get(1), Opcode.IPUT_OBJECT, request + "->a:" + service, 1, 0) || b.get(2).getOpcode() != Opcode.RETURN_VOID) fail(lifecycle + ": request constructor");
                hookAt(made, actual(made), 2, hooks + "->requestCreated(Ljava/lang/Object;)V", List.of(0), -1, List.of());
            }
            Method accept = nativeMethod(request + "->accept(Ljava/lang/Object;)V", lifecycle);
            if (accept != null) {
                List<Instruction> before = instructions(accept);
                if (accept.getImplementation().getRegisterCount() != 2 || before.size() != 4 || !accept.getImplementation().getTryBlocks().isEmpty()
                        || !fieldIs(before.get(0), Opcode.IGET_OBJECT, request + "->a:" + service, 0, 0)
                        || before.get(1).getOpcode() != Opcode.CHECK_CAST || firstRegister(before.get(1)) != 1 || !response.equals(String.valueOf(reference(before.get(1))))
                        || !callIs(before.get(2), Opcode.INVOKE_STATIC, service + "->v(" + service + response + ")V", 0, 1)
                        || before.get(3).getOpcode() != Opcode.RETURN_VOID) fail(lifecycle + ": authenticated callback");
                Method m = actual(accept);
                calls(m, hooks + "->requestEntered(Ljava/lang/Object;)V", 1);
                calls(m, hooks + "->requestExited()V", 2);
                List<Instruction> b = m == null ? List.of() : instructions(m);
                boolean shape = b.size() == 9 && callIs(b.get(0), Opcode.INVOKE_STATIC_RANGE, hooks + "->requestEntered(Ljava/lang/Object;)V", 0)
                        && callIs(b.get(4), Opcode.INVOKE_STATIC, hooks + "->requestExited()V") && b.get(5).getOpcode() == Opcode.RETURN_VOID
                        && movesTo(b.get(6), 1, Opcode.MOVE_EXCEPTION) && callIs(b.get(7), Opcode.INVOKE_STATIC, hooks + "->requestExited()V")
                        && movesTo(b.get(8), 1, Opcode.THROW) && m.getImplementation().getTryBlocks().size() == 1;
                if (shape) {
                    Layout layout = new Layout(m.getImplementation());
                    TryBlock<? extends ExceptionHandler> block = m.getImplementation().getTryBlocks().get(0);
                    shape = block.getStartCodeAddress() == layout.addresses.get(1)
                            && block.getStartCodeAddress() + block.getCodeUnitCount() == layout.addresses.get(4)
                            && block.getExceptionHandlers().size() == 1 && block.getExceptionHandlers().get(0).getExceptionType() == null
                            && block.getExceptionHandlers().get(0).getHandlerCodeAddress() == layout.addresses.get(6);
                }
                if (!shape) fail(lifecycle + ": request cleanup must cover only native work and rethrow the same exception");
                else {
                    remove(m, 0, 1); remove(m, 4, 5); remove(m, 6, 9);
                    edits.get(m.toString()).validatedTryBlocks.add(0);
                    anchor(m, 0, 0, lifecycle); anchor(m, 4, 3, lifecycle);
                }
            }
            Method forward = nativeMethod(service + "->v(" + service + response + ")V", lifecycle);
            if (forward != null && (!isStatic(forward) || callSites(instructions(forward), service + "->D(" + response + ")V").size() != 1)) fail(lifecycle + ": authenticated forwarding");
            Method parse = nativeMethod(service + "->D(" + response + ")V", lifecycle);
            if (parse != null) {
                List<Instruction> b = instructions(parse);
                boolean binds = false;
                for (int k = 0; k + 2 < b.size(); k++) if (b.get(k).getOpcode() == Opcode.NEW_INSTANCE && user.equals(String.valueOf(reference(b.get(k))))
                        && isCall(b.get(k + 1), user, "<init>", "(" + response + ")V") && isCall(b.get(k + 2), user, "N", "()V")
                        && arguments(b.get(k + 1)).get(0).equals(arguments(b.get(k + 2)).get(0))) binds = true;
                if (!binds) fail(lifecycle + ": fresh account parser");
            }
            Method fetch = nativeMethod(service + "->f()Lf05;", lifecycle);
            if (fetch != null) {
                List<Instruction> b = instructions(fetch);
                int at = firstIndex(b, 0, i -> isCall(i, request, "<init>", "(" + service + ")V"));
                if (at < 0 || firstIndex(b, at + 1, i -> isCall(i, "Lu0l;", "t", "()Lf05;")) < 0) fail(lifecycle + ": callback constructed after subscription");
            }
            Method replace = nativeMethod(credentials + "->r(" + STRING_TYPE + STRING_TYPE + ")V", lifecycle);
            if (replace != null) {
                List<Instruction> b = instructions(replace);
                List<Integer> ends = new ArrayList<>();
                for (int k = 0; k < b.size(); k++) if (b.get(k).getOpcode() == Opcode.RETURN_VOID) ends.add(k);
                boolean shape = !isStatic(replace) && !b.isEmpty() && b.get(0).getOpcode() == Opcode.MONITOR_ENTER && ends.size() == 1
                        && ends.get(0) > 1 && b.get(ends.get(0) - 1).getOpcode() == Opcode.MONITOR_EXIT
                        && clean.texts.get(replace.toString()).containsAll(List.of("AuthToken2", "AuthTokenSecret2"))
                        && callSites(b, "Lcom/tumblr/Remember;->o(" + STRING_TYPE + STRING_TYPE + ")Lcom/tumblr/Remember;").size() == 2;
                if (!shape) fail(lifecycle + ": credential replacement transaction");
                else {
                    hookAtLabel(replace, actual(replace), 1, hooks + "->credentialsChanging()V", List.of(), -1, List.of());
                    hookAtLabel(replace, actual(replace), ends.get(0) - 1, hooks + "->credentialsChanged()V", List.of(), -1, List.of());
                }
            }
            Method reset = nativeMethod(credentials + "->p(Lbco;)V", lifecycle);
            if (reset != null) {
                List<Instruction> b = instructions(reset);
                if (b.isEmpty() || b.get(0).getOpcode() != Opcode.MONITOR_ENTER || callSites(b, credentials + "->a()V").isEmpty()) fail(lifecycle + ": credential reset monitor");
                hookAtLabel(reset, actual(reset), 1, hooks + "->logout()V", List.of(), -1, List.of());
            }
            Method out = nativeMethod(logout + "->m(Landroid/content/Context;ZLhd6;)Ljava/lang/Object;", lifecycle);
            if (out != null) {
                if (callSites(instructions(out), "Lcom/tumblr/Remember;->b()V").size() != 1) fail(lifecycle + ": native logout Remember clear");
                hookAt(out, actual(out), 0, hooks + "->logout()V", List.of(), -1, List.of());
            }
        }

        /** Native content labels keep their own decision until four answer hooks consult verified permission evidence. */
        void matureContent(Contract c) {
            String hooks = c.strings.get(0), gate = c.strings.get(1), age = c.strings.get(2), permission = c.strings.get(3),
                    response = c.strings.get(4), metadata = c.strings.get(5), repository = c.strings.get(6), service = c.strings.get(7),
                    requester = c.strings.get(8), continuation = c.strings.get(9), user = c.strings.get(10), nsfwKey = c.strings.get(11);
            String object = "Ljava/lang/Object;", booleanObject = "Ljava/lang/Boolean;", coverHook = hooks + "->cover(Z)Z";
            String coverReason = "mature cover answer hook changed", ageReason = "age verification presence hook changed", accountReason = "mature account bridge changed",
                    requestReason = "mature permission requester changed", continuationReason = "mature continuation bridge changed";
            for (String type : List.of(gate, age, permission, response, metadata, repository, user, "Lcom/tumblr/rumblr/model/UserInfo;")) preserveClass(type);
            boolean found = true;
            Method old = nativeMethod(gate + "->k(Lv0h;)Z", coverReason);
            if (old == null) found = false;
            else {
                List<Instruction> b = instructions(old);
                List<Opcode> shape = List.of(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.CONST_4, Opcode.IF_EQZ,
                        Opcode.INVOKE_DIRECT, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_DIRECT, Opcode.MOVE_RESULT, Opcode.IF_NEZ,
                        Opcode.CONST_4, Opcode.RETURN, Opcode.RETURN, Opcode.INVOKE_DIRECT, Opcode.MOVE_RESULT, Opcode.RETURN, Opcode.RETURN);
                List<Integer> places = List.of(12, 13, 16, 17), registers = List.of(2, 1, 2, 1);
                boolean good = old.getImplementation().getRegisterCount() == 4 && old.getImplementation().getTryBlocks().isEmpty()
                        && b.stream().map(Instruction::getOpcode).toList().equals(shape)
                        && isCall(get(b, 1), gate, "l", "(Lv0h;)Z") && isCall(get(b, 5), gate, "f", "(Lv0h;)Z")
                        && isCall(get(b, 8), gate, "j", "(Lv0h;)Z") && isCall(get(b, 14), gate, "j", "(Lv0h;)Z");
                for (int k = 0; good && k < places.size(); k++) good &= firstRegister(b.get(places.get(k))) == registers.get(k);
                Method m = actual(old);
                List<Integer> sites = calls(m, coverHook, 4);
                good &= sites.size() == 4;
                if (m != null && sites.size() == 4) for (int k = 0; k < sites.size(); k++) {
                    int at = sites.get(k), answer = registers.get(k);
                    List<Instruction> body = instructions(m);
                    if (!callIs(body.get(at), Opcode.INVOKE_STATIC_RANGE, coverHook, answer) || !movesTo(get(body, at + 1), answer, Opcode.MOVE_RESULT)) good = false;
                    else {
                        remove(m, at, at + 2); anchor(m, at, places.get(k), coverReason);
                        labelAnchors.add(new Anchor(m, at, places.get(k), coverReason)); vouch(m, at, List.of(answer));
                    }
                }
                if (!good) { fail(coverReason); found = false; }
            }
            Method nsfw = nativeMethod(nsfwKey, "native NSFW restriction changed");
            if (nsfw == null) found = false;
            else {
                List<Instruction> b = instructions(nsfw);
                int at = firstIndex(b, 0, i -> isCall(i, "Lhj1;", "Y0", "()Z"));
                Method after = actual(nsfw);
                if (at < 0 || at > 8 || !isCall(get(b, 10), gate, "k", "(Lv0h;)Z") || after == null
                        || !normalized(nsfw, null).equals(normalized(after, null))) { fail("native NSFW restriction changed"); found = false; }
            }
            String accountFace = BASE + "mature/HushMatureAccount;";
            boolean account = immutableBridge(user, accountFace, "hushAge", "I", "D", Opcode.IGET)
                    & immutableBridge(user, accountFace, "hushCanModifySafeMode", "Z", "m", Opcode.IGET_BOOLEAN)
                    & immutableBridge(user, accountFace, "hushAgeVerification", object, "K", age, Opcode.IGET_OBJECT);
            Method fresh = nativeMethod(user + "-><init>(Lcom/tumblr/rumblr/response/UserInfoResponse;)V", accountReason);
            List<Instruction> freshBody = fresh == null ? List.of() : instructions(fresh);
            account &= freshBody.size() == 130 && isCall(get(freshBody, 45), "Lcom/tumblr/rumblr/model/UserInfo;", "getCanModifySafeMode", "()Z")
                    && isCall(get(freshBody, 90), "Lcom/tumblr/rumblr/model/UserInfo;", "getAge", "()Ljava/lang/Integer;")
                    && isCall(get(freshBody, 126), "Lcom/tumblr/rumblr/model/UserInfo;", "getAgeVerification", "()" + age)
                    && (user + "->m:Z").equals(String.valueOf(reference(get(freshBody, 47))))
                    && (user + "->D:I").equals(String.valueOf(reference(get(freshBody, 99))))
                    && (user + "->K:" + age).equals(String.valueOf(reference(get(freshBody, 128))));
            ClassDef raw = clean.classes.get("Lcom/tumblr/rumblr/model/UserInfo;");
            List<Method> defaults = new ArrayList<>();
            if (raw != null) for (Method m : raw.getMethods()) if (m.getName().equals("<init>") && AccessFlags.SYNTHETIC.isSet(m.getAccessFlags())) defaults.add(m);
            List<Instruction> fallback = defaults.size() == 1 ? instructions(defaults.get(0)) : List.of();
            account &= fallback.size() == 229 && literalIs(get(fallback, 3), Opcode.CONST_4, 3, 0)
                    && get(fallback, 23) instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == 0x400
                    && get(fallback, 25) instanceof TwoRegisterInstruction t && t.getOpcode() == Opcode.MOVE && t.getRegisterA() == 15 && t.getRegisterB() == 3
                    && get(fallback, 227) instanceof RegisterRangeInstruction r && r.getOpcode() == Opcode.INVOKE_DIRECT_RANGE && r.getStartRegister() == 4;
            if (!account) fail(accountReason);
            found &= account;

            boolean models = bridge(age + ">" + BASE + "mature/HushAgeVerification;>hushBlockApp:block_app")
                    & bridge(permission + ">" + BASE + "mature/HushMaturePermission;>hushShowMatureContent:show_mature_content,hushCanEditMatureContent:can_edit");
            MethodReference rawBlock = adapterGetter(age, "block_app");
            models &= rawBlock != null && rawBlock.toString().equals(age + "->getBlockApp()Z");
            String responseFace = BASE + "mature/HushMatureResponse;";
            Method responseDecl = patched.methods.get(responseFace + "->hushResponse()" + object);
            Method nativeResponse = nativeMethod(response + "->getResponse()" + object, accountReason);
            models &= implementsBridge(response, responseFace) && responseDecl != null && nativeResponse != null
                    && directBridge(response, responseDecl, nativeResponse);
            Method status = actual(response + "->hushStatus()I");
            List<Instruction> sb = status == null ? List.of() : instructions(status);
            models &= status != null && !isStatic(status) && AccessFlags.PUBLIC.isSet(status.getAccessFlags()) && sb.size() == 8
                    && callIs(sb.get(0), Opcode.INVOKE_VIRTUAL, response + "->getMetaData()" + metadata, parameter(status, -1))
                    && movesTo(sb.get(1), 0, Opcode.MOVE_RESULT_OBJECT) && movesTo(sb.get(2), 0, Opcode.IF_EQZ) && target(status, 2) == 6
                    && callIs(sb.get(3), Opcode.INVOKE_VIRTUAL, metadata + "->getStatus()I", 0)
                    && movesTo(sb.get(4), 0, Opcode.MOVE_RESULT) && movesTo(sb.get(5), 0, Opcode.RETURN)
                    && literalIs(sb.get(6), Opcode.CONST_4, 0, 0) && movesTo(sb.get(7), 0, Opcode.RETURN);
            models &= publicGetter(clean.methods.get(response + "->getMetaData()" + metadata), metadata)
                    & publicGetter(clean.methods.get(metadata + "->getStatus()I"), "I");
            if (!models) fail(accountReason + ": nullable raw permission/response model");
            found &= models;

            String parserType = age.substring(0, age.length() - 1) + "JsonAdapter;", parsedHook = hooks + "->ageGateParsed(" + object + "I)V";
            preserveClass(parserType);
            Method parser = nativeMethod(parserType + "->fromJson(Lkyb;)" + object, ageReason);
            if (parser == null) found = false;
            else {
                List<Instruction> b = instructions(parser);
                boolean good = b.size() == 97 && parser.getImplementation().getRegisterCount() == 16 && parser.getImplementation().getTryBlocks().isEmpty()
                        && literalIs(get(b, 6), Opcode.CONST_4, 3, -1)
                        && get(b, 11) instanceof TwoRegisterInstruction t && t.getOpcode() == Opcode.MOVE && t.getRegisterA() == 9 && t.getRegisterB() == 3
                        && literalIs(get(b, 65), Opcode.AND_INT_LIT8, 9, -2) && ((TwoRegisterInstruction) b.get(65)).getRegisterB() == 9
                        && isCall(get(b, 77), age, "<init>", "(ZLjava/lang/String;Ljava/lang/String;Lcom/tumblr/rumblr/model/AgeGroup;)V")
                        && isCall(get(b, 81), age, "<init>", "(ZLjava/lang/String;Ljava/lang/String;Lcom/tumblr/rumblr/model/AgeGroup;ILhi7;)V")
                        && b.get(81) instanceof RegisterRangeInstruction r && r.getStartRegister() == 4 && r.getRegisterCount() == 7
                        && movesTo(get(b, 78), 14, Opcode.RETURN_OBJECT) && movesTo(get(b, 82), 4, Opcode.RETURN_OBJECT) && movesTo(get(b, 96), 2, Opcode.RETURN_OBJECT);
                Method m = actual(parser);
                featureControls = false; // Presence is captured before the feature is enabled; no request or reveal happens here.
                List<Integer> sites = calls(m, parsedHook, 2);
                featureControls = true;
                good &= sites.size() == 2;
                if (m != null && sites.size() == 2) for (int k = 0; k < 2; k++) {
                    int at = sites.get(k), result = k == 0 ? 14 : 4, place = k == 0 ? 78 : 82;
                    if (!callIs(instructions(m).get(at), Opcode.INVOKE_STATIC, parsedHook, result, 9)) good = false;
                    else { remove(m, at, at + 1); anchor(m, at, place, ageReason); labelAnchors.add(new Anchor(m, at, place, ageReason)); vouch(m, at, List.of(result, 9)); }
                }
                if (!good) fail(ageReason);
                found &= good;
            }
            String permissionParserType = permission.substring(0, permission.length() - 1) + "JsonAdapter;",
                    permissionHook = hooks + "->permissionParsed(" + object + "I)V", permissionReason = "mature permission presence hook changed";
            preserveClass(permissionParserType);
            Method permissionParser = nativeMethod(permissionParserType + "->fromJson(Lkyb;)" + object, permissionReason);
            if (permissionParser == null) found = false;
            else {
                List<Instruction> p = instructions(permissionParser);
                boolean good = p.size() == 110 && permissionParser.getImplementation().getRegisterCount() == 15 && permissionParser.getImplementation().getTryBlocks().isEmpty()
                        && get(p, 5) instanceof NarrowLiteralInstruction initial && initial.getNarrowLiteral() == -1 && p.get(5).getOpcode() == Opcode.CONST_4
                        && get(p, 13) instanceof TwoRegisterInstruction move && move.getOpcode() == Opcode.MOVE && move.getRegisterA() == 11 && move.getRegisterB() == 2
                        && literalIs(get(p, 34), Opcode.AND_INT_LIT8, 11, -33) && ((TwoRegisterInstruction) p.get(34)).getRegisterB() == 11
                        && literalIs(get(p, 41), Opcode.AND_INT_LIT8, 11, -17) && ((TwoRegisterInstruction) p.get(41)).getRegisterB() == 11
                        && called(get(p, 81)) != null && called(p.get(81)).getDefiningClass().equals(permission) && called(p.get(81)).getName().equals("<init>")
                        && get(p, 81) instanceof RegisterRangeInstruction first && first.getStartRegister() == 2 && first.getRegisterCount() == 8
                        && called(get(p, 93)) != null && called(p.get(93)).getDefiningClass().equals(permission) && called(p.get(93)).getName().equals("<init>")
                        && get(p, 93) instanceof RegisterRangeInstruction second && second.getStartRegister() == 3 && second.getRegisterCount() == 10
                        && movesTo(get(p, 82), 2, Opcode.RETURN_OBJECT) && movesTo(get(p, 94), 3, Opcode.RETURN_OBJECT) && movesTo(get(p, 108), 1, Opcode.RETURN_OBJECT);
                Method m = actual(permissionParser);
                featureControls = false; // Default-true can_edit is not affirmative permission without both JSON keys.
                List<Integer> sites = calls(m, permissionHook, 2);
                featureControls = true;
                good &= sites.size() == 2;
                if (m != null && sites.size() == 2) for (int k = 0; k < 2; k++) {
                    int at = sites.get(k), result = k == 0 ? 2 : 3, place = k == 0 ? 82 : 94;
                    if (!callIs(instructions(m).get(at), Opcode.INVOKE_STATIC, permissionHook, result, 11)) good = false;
                    else { remove(m, at, at + 1); anchor(m, at, place, permissionReason); labelAnchors.add(new Anchor(m, at, place, permissionReason)); vouch(m, at, List.of(result, 11)); }
                }
                if (!good) fail(permissionReason);
                found &= good;
            }
            String serviceHook = hooks + "->service(" + object + ")V";
            Method ctor = nativeMethod(repository + "-><init>(Lxy7;" + service + ")V", requestReason);
            if (ctor == null) found = false;
            else {
                List<Instruction> b = instructions(ctor);
                boolean good = b.size() == 14 && ctor.getImplementation().getRegisterCount() == 9 && ctor.getImplementation().getTryBlocks().isEmpty()
                        && fieldIs(get(b, 4), Opcode.IPUT_OBJECT, repository + "->b:" + service, 8, 6) && b.get(13).getOpcode() == Opcode.RETURN_VOID;
                Method m = actual(ctor);
                featureControls = false; // Captures the existing service only. The cover hook controls the GET.
                List<Integer> sites = calls(m, serviceHook, 1);
                featureControls = true;
                good &= sites.size() == 1;
                if (m != null && sites.size() == 1) {
                    int at = sites.get(0); List<Instruction> body = instructions(m);
                    good &= at >= 2 && movesTo(get(body, at - 2), 0, Opcode.NEW_INSTANCE) && requester.equals(String.valueOf(reference(get(body, at - 2))))
                            && callIs(get(body, at - 1), Opcode.INVOKE_DIRECT, requester + "-><init>(" + object + ")V", 0, 8)
                            && callIs(body.get(at), Opcode.INVOKE_STATIC, serviceHook, 0);
                    if (good) {
                        claimed.add(m + "@" + (at - 1)); remove(m, at - 2, at + 1); anchor(m, at - 2, 13, requestReason);
                        labelAnchors.add(new Anchor(m, at - 2, 13, requestReason)); vouch(m, at, List.of(0));
                    }
                }
                if (!good) fail(requestReason + ": existing service capture");
                found &= good;
            }
            Method getPermission = patched.methods.get(service + "->getCommunityLabelUserConfig(Lhd6;)" + object);
            ClassDef nativeService = patched.classes.get(service);
            boolean get = nativeService != null && AccessFlags.INTERFACE.isSet(nativeService.getAccessFlags()) && getPermission != null
                    && AccessFlags.PUBLIC.isSet(getPermission.getAccessFlags()) && AccessFlags.ABSTRACT.isSet(getPermission.getAccessFlags())
                    && getPermission.getAnnotations().stream().anyMatch(a -> a.getType().equals("Lretrofit2/http/GET;"))
                    && getPermission.getAnnotations().stream().noneMatch(a -> Set.of("Lretrofit2/http/POST;", "Lretrofit2/http/PUT;", "Lretrofit2/http/PATCH;", "Lretrofit2/http/DELETE;").contains(a.getType()));
            Method fetch = actual(requester + "->hushFetchMaturePermission(" + object + ")V");
            List<Instruction> fb = fetch == null ? List.of() : instructions(fetch);
            boolean request = get && hasField(patched, requester, "service", object, AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && fetch != null && !isStatic(fetch) && AccessFlags.PUBLIC.isSet(fetch.getAccessFlags()) && fetch.getImplementation().getRegisterCount() == 6 && fb.size() == 11
                    && fieldIs(fb.get(0), Opcode.IGET_OBJECT, requester + "->service:" + object, 0, 4)
                    && movesTo(fb.get(1), 0, Opcode.CHECK_CAST) && service.equals(String.valueOf(reference(fb.get(1))))
                    && movesTo(fb.get(2), 1, Opcode.NEW_INSTANCE) && continuation.equals(String.valueOf(reference(fb.get(2))))
                    && callIs(fb.get(3), Opcode.INVOKE_DIRECT, continuation + "-><init>(" + object + ")V", 1, 5)
                    && callIs(fb.get(4), Opcode.INVOKE_INTERFACE, getPermission.toString(), 0, 1) && movesTo(fb.get(5), 2, Opcode.MOVE_RESULT_OBJECT)
                    && callIs(fb.get(6), Opcode.INVOKE_STATIC, "Lbtb;->g()" + object) && movesTo(fb.get(7), 3, Opcode.MOVE_RESULT_OBJECT)
                    && fb.get(8).getOpcode() == Opcode.IF_EQ && ((TwoRegisterInstruction) fb.get(8)).getRegisterA() == 2 && ((TwoRegisterInstruction) fb.get(8)).getRegisterB() == 3 && target(fetch, 8) == 10
                    && callIs(fb.get(9), Opcode.INVOKE_STATIC, hooks + "->received(" + object + object + ")V", 5, 2) && fb.get(10).getOpcode() == Opcode.RETURN_VOID;
            if (!request) fail(requestReason);
            found &= request;
            ClassDef nativeContinuation = clean.classes.get("Lhd6;"), context = clean.classes.get("Lzo8;"), suspended = clean.classes.get("Lbtb;"), afterContinuation = patched.classes.get(continuation);
            Method getContext = actual(continuation + "->getContext()Lio6;");
            List<Instruction> cb = getContext == null ? List.of() : instructions(getContext);
            Method contextName = nativeMethod("Lzo8;->toString()" + STRING_TYPE, continuationReason), marker = nativeMethod("Ldtb;->g()" + object, continuationReason);
            Method resume = actual(continuation + "->resumeWith(" + object + ")V");
            boolean resumes = false;
            if (resume != null) for (Instruction i : instructions(resume)) if (isCall(i, hooks, "received", "(" + object + object + ")V")) resumes = true;
            boolean continuationGood = nativeContinuation != null && AccessFlags.INTERFACE.isSet(nativeContinuation.getAccessFlags())
                    && clean.methods.containsKey("Lhd6;->getContext()Lio6;") && clean.methods.containsKey("Lhd6;->resumeWith(" + object + ")V")
                    && context != null && context.getInterfaces().contains("Lio6;") && hasField(clean, "Lzo8;", "a", "Lzo8;", AccessFlags.PUBLIC.getValue() | AccessFlags.STATIC.getValue() | AccessFlags.FINAL.getValue(), 0)
                    && contextName != null && reference(get(instructions(contextName), 0)) instanceof StringReference s && s.getString().equals("EmptyCoroutineContext")
                    && suspended != null && "Ldtb;".equals(suspended.getSuperclass()) && marker != null && "Lzo6;->COROUTINE_SUSPENDED:Lzo6;".equals(String.valueOf(reference(get(instructions(marker), 0))))
                    && afterContinuation != null && afterContinuation.getInterfaces().contains("Lhd6;") && getContext != null && !isStatic(getContext) && AccessFlags.PUBLIC.isSet(getContext.getAccessFlags())
                    && cb.size() == 2 && fieldIs(cb.get(0), Opcode.SGET_OBJECT, "Lzo8;->a:Lzo8;", 0, -1) && movesTo(cb.get(1), 0, Opcode.RETURN_OBJECT) && resumes;
            if (!continuationGood) fail(continuationReason);
            found &= continuationGood;
            controls(actual(hooks + "->received(" + object + object + ")V"), true);
            capability(c.callee, found);
        }

        MethodReference canonicalGetter(String type, String key, String result) {
            MethodReference getter = adapterGetter(type, key);
            if (getter == null || !publicGetter(getter, result)) return null;
            Method m = clean.methods.get(getter.toString());
            List<Instruction> b = instructions(m);
            FieldReference f = field(get(b, 0));
            int immutable = AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue();
            if (b.size() != 2 || f == null || !f.getDefiningClass().equals(type) || !f.getType().equals(result)
                    || !fieldIs(b.get(0), Opcode.IGET_OBJECT, f.toString(), 0, parameter(m, -1)) || !movesTo(b.get(1), 0, Opcode.RETURN_OBJECT)
                    || !hasField(clean, type, f.getName(), result, immutable, AccessFlags.STATIC.getValue())
                    || !hasField(patched, type, f.getName(), result, immutable, AccessFlags.STATIC.getValue())) {
                fail("root canonical bridge changed: mutable or indirect " + key + " getter"); return null;
            }
            return getter;
        }

        /** Explicit first/last default masks, captured once after the only successful Post constructor. */
        void postJsonPresence(Contract c) {
            String post = c.strings.get(0), adapter = c.strings.get(1), reason = "Post JSON presence proof changed";
            String setterKey = post + "->hushSetJsonPresence(II)V", paidField = post + "->hushPaidContextKnown:Z", trailField = post + "->hushRootTrailPresent:Z";
            if (users(c).stream().noneMatch(this::flag)) {
                if (!clean.methods.containsKey(setterKey) && patched.methods.containsKey(setterKey)) fail("unselected Post JSON presence hook");
                return;
            }
            preserveClass(post); preserveClass(adapter);
            Method setter = actual(setterKey);
            List<Instruction> set = setter == null ? List.of() : instructions(setter);
            boolean good = !clean.methods.containsKey(setterKey) && setter != null && !isStatic(setter)
                    && AccessFlags.PUBLIC.isSet(setter.getAccessFlags()) && AccessFlags.SYNTHETIC.isSet(setter.getAccessFlags())
                    && setter.getImplementation().getRegisterCount() == 4 && set.size() == 12;
            for (String name : List.of("hushPaidContextKnown", "hushRootTrailPresent")) good &=
                    hasField(patched, post, name, "Z", AccessFlags.PRIVATE.getValue(), AccessFlags.STATIC.getValue()) && !hasField(clean, post, name, "Z", 0, 0);
            if (good) good = literalIs(set.get(0), Opcode.CONST, 0, 0x4080000)
                    && set.get(1) instanceof TwoRegisterInstruction a && a.getOpcode() == Opcode.AND_INT_2ADDR && a.getRegisterA() == 2 && a.getRegisterB() == 0
                    && movesTo(set.get(2), 2, Opcode.IF_NEZ) && target(setter, 2) == 5
                    && literalIs(set.get(3), Opcode.CONST_4, 0, 1) && set.get(4).getOpcode() == Opcode.GOTO && target(setter, 4) == 6
                    && literalIs(set.get(5), Opcode.CONST_4, 0, 0) && fieldIs(set.get(6), Opcode.IPUT_BOOLEAN, paidField, 0, 1)
                    && literalIs(set.get(7), Opcode.SHR_INT_LIT8, 0, 2) && ((TwoRegisterInstruction) set.get(7)).getRegisterB() == 3
                    && literalIs(set.get(8), Opcode.AND_INT_LIT8, 0, 1) && ((TwoRegisterInstruction) set.get(8)).getRegisterB() == 0
                    && literalIs(set.get(9), Opcode.XOR_INT_LIT8, 0, 1) && ((TwoRegisterInstruction) set.get(9)).getRegisterB() == 0
                    && fieldIs(set.get(10), Opcode.IPUT_BOOLEAN, trailField, 0, 1) && set.get(11).getOpcode() == Opcode.RETURN_VOID;
            Method reader = nativeMethod(adapter + "->fromJson(Lkyb;)Ljava/lang/Object;", reason);
            if (reader == null) good = false;
            else {
                List<Instruction> before = instructions(reader);
                List<Integer> allocations = new ArrayList<>(), constructors = new ArrayList<>(), returns = new ArrayList<>();
                for (int k = 0; k < before.size(); k++) {
                    Instruction i = before.get(k); MethodReference r = called(i);
                    if (i.getOpcode() == Opcode.NEW_INSTANCE && post.equals(String.valueOf(reference(i)))) allocations.add(k);
                    if (r != null && r.getDefiningClass().equals(post) && r.getName().equals("<init>")) constructors.add(k);
                    if (i.getOpcode() == Opcode.RETURN_OBJECT) returns.add(k);
                }
                MethodReference ctor = called(get(before, 2205));
                boolean nativeProof = reader.getImplementation().getRegisterCount() == 182 && before.size() == 2223
                        && literalIs(get(before, 10), Opcode.CONST_4, 10, -1) && movePair(get(before, 66), Opcode.MOVE, 4, 10)
                        && movePair(get(before, 67), Opcode.MOVE, 5, 4) && movePair(get(before, 68), Opcode.MOVE, 6, 5) && movePair(get(before, 69), Opcode.MOVE, 7, 6)
                        && literalIs(get(before, 185), Opcode.CONST, 178, ~0x80000) && literalIs(get(before, 175), Opcode.CONST, 168, ~0x4000000)
                        && threeRegisters(get(before, 1766), Opcode.AND_INT, 3, 10, 168) && threeRegisters(get(before, 1899), Opcode.AND_INT, 3, 10, 178)
                        && movePair(get(before, 1747), Opcode.MOVE, 10, 3)
                        && literalIs(get(before, 412), Opcode.AND_INT_LIT8, 3, -5) && ((TwoRegisterInstruction) before.get(412)).getRegisterB() == 7
                        && movePair(get(before, 229), Opcode.MOVE, 7, 3)
                        && movePair(get(before, 2147), Opcode.MOVE_FROM16, 158, 10) && movePair(get(before, 2133), Opcode.MOVE_FROM16, 162, 7)
                        && !writtenBetween(before, 2148, 2206, 158) && !writtenBetween(before, 2134, 2206, 162)
                        && allocations.equals(List.of(2132)) && movesTo(get(before, 2132), 4, Opcode.NEW_INSTANCE) && constructors.equals(List.of(2205))
                        && get(before, 2205) instanceof RegisterRangeInstruction r && r.getOpcode() == Opcode.INVOKE_DIRECT_RANGE && r.getStartRegister() == 4 && r.getRegisterCount() == 160
                        && ctor != null && ctor.getParameterTypes().size() >= 6 && ctor.getParameterTypes().subList(ctor.getParameterTypes().size() - 6, ctor.getParameterTypes().size())
                            .stream().map(Object::toString).toList().equals(List.of("I", "I", "I", "I", "I", "Lhi7;"))
                        && returns.equals(List.of(2206, 2220)) && movesTo(get(before, 2206), 4, Opcode.RETURN_OBJECT)
                        && literalIs(get(before, 2099), Opcode.CONST_16, 161, 0) && movesTo(get(before, 2103), 0, Opcode.IF_NEZ)
                        && movesTo(get(before, 2220), 161, Opcode.RETURN_OBJECT)
                        && !writtenBetween(before, 2100, 2104, 161) && !writtenBetween(before, 2207, 2221, 161)
                        && callIs(get(before, 2219), Opcode.INVOKE_STATIC, "Llwb;->a(Ljava/lang/String;)V", 0);
                if (nativeProof) {
                    FeatureFlow graph = flow(reader);
                    nativeProof = predecessors(graph, 2206).equals(List.of(2205)) && graph.normal.get(2103).contains(2207);
                    for (int k = 2207; k <= 2220; k++) nativeProof &= predecessors(graph, k).equals(List.of(k == 2207 ? 2103 : k - 1));
                }
                Method m = actual(reader); List<Instruction> body = m == null ? List.of() : instructions(m);
                List<Integer> sites = callSites(body, setterKey); boolean injected = sites.size() == 1;
                if (injected) {
                    int at = sites.get(0), first = at - 3;
                    int vp = firstRegister(get(body, first)), vf = firstRegister(get(body, first + 1)), vt = firstRegister(get(body, first + 2));
                    injected = first >= 0 && movePair(get(body, first), Opcode.MOVE_OBJECT_FROM16, vp, 4)
                            && movePair(get(body, first + 1), Opcode.MOVE_FROM16, vf, 158) && movePair(get(body, first + 2), Opcode.MOVE_FROM16, vt, 162)
                            && vp >= 0 && vp < 16 && vf >= 0 && vf < 16 && vt >= 0 && vt < 16 && new HashSet<>(List.of(vp, vf, vt, 4)).size() == 4
                            && callIs(body.get(at), Opcode.INVOKE_VIRTUAL, setterKey, vp, vf, vt)
                            && deadAt(reader, 2206, vp) && deadAt(reader, 2206, vf) && deadAt(reader, 2206, vt);
                    if (injected) { remove(m, first, at + 1); anchor(m, first, 2206, reason); labelAnchors.add(new Anchor(m, first, 2206, reason)); }
                }
                good &= nativeProof && injected;
                if (m != null && injected) good &= normalized(reader, null).equals(normalized(m, edits.get(m.toString())));
            }
            ClassDef model = patched.classes.get(post);
            if (model != null) for (Method m : model.getMethods()) for (Instruction i : instructions(m))
                if (i.getOpcode() == Opcode.IPUT_BOOLEAN && Set.of(paidField, trailField).contains(String.valueOf(reference(i))) && !m.toString().equals(setterKey)) good = false;
            if (!good) fail(reason);
        }

        boolean movePair(Instruction i, Opcode opcode, int destination, int source) {
            return i instanceof TwoRegisterInstruction r && i.getOpcode() == opcode && r.getRegisterA() == destination && r.getRegisterB() == source;
        }

        boolean threeRegisters(Instruction i, Opcode opcode, int a, int b, int c) {
            return i instanceof ThreeRegisterInstruction r && i.getOpcode() == opcode && r.getRegisterA() == a && r.getRegisterB() == b && r.getRegisterC() == c;
        }

        List<Integer> predecessors(FeatureFlow graph, int target) {
            List<Integer> result = new ArrayList<>();
            for (int k = 0; k < graph.normal.size(); k++) if (graph.normal.get(k).contains(target) || graph.handlers.get(k).contains(target)) result.add(k);
            return result;
        }

        /** Native displayed-blog provenance, primary-account follower reads, and recycled marker cleanup. */
        void mutualMarkers(Contract c) {
            String hooks = c.strings.get(0), header = c.strings.get(1), user = c.strings.get(2), primary = c.strings.get(3),
                    shortBlog = c.strings.get(4), blog = c.strings.get(5), follower = c.strings.get(6), page = c.strings.get(7),
                    pagination = c.strings.get(8), link = c.strings.get(9), response = c.strings.get(10), source = c.strings.get(11), service = c.strings.get(12);
            String object = "Ljava/lang/Object;", list = "Ljava/util/List;", text = "Landroid/widget/TextView;", call = "Lretrofit2/Call;",
                    result = "Lretrofit2/Response;", time = "Ljava/util/concurrent/TimeUnit;", metadata = "Lcom/tumblr/rumblr/response/Metadata;", base = BASE + "mutual/";
            String headerReason = "mutual header hook changed", accountReason = "mutual account bridge changed", blogReason = "mutual blog bridge changed",
                    pageReason = "mutual follower page bridge changed", requestReason = "mutual native requester changed", responseReason = "mutual response bridge changed";
            for (String type : List.of(header, user, primary, shortBlog, blog, follower, page, pagination, link, response, service, metadata)) preserveClass(type);
            Method bind = nativeMethod(header + "->t2(Lv0h;Lacp;Z" + blog + "Z)V", headerReason);
            boolean shown = bind != null;
            if (bind != null) {
                List<Instruction> b = instructions(bind);
                shown = bind.getImplementation().getRegisterCount() == 21 && b.size() == 128 && bind.getImplementation().getTryBlocks().isEmpty()
                        && movePair(get(b, 1), Opcode.MOVE_OBJECT_FROM16, 5, 19)
                        && callIs(get(b, 14), Opcode.INVOKE_DIRECT, header + "->Z0(Lv0h;" + blog + ")" + STRING_TYPE, 15, 2, 5)
                        && movesTo(get(b, 15), 13, Opcode.MOVE_RESULT_OBJECT) && !writtenBetween(b, 2, 106, 5) && !writtenBetween(b, 16, 106, 13)
                        && fieldIs(get(b, 104), Opcode.IGET_OBJECT, header + "->K:" + text, 0, 15)
                        && callIs(get(b, 105), Opcode.INVOKE_VIRTUAL, text + "->setText(Ljava/lang/CharSequence;)V", 0, 8)
                        && hookAtLabel(bind, actual(bind), 106, hooks + "->bind(" + object + object + STRING_TYPE + ")V", List.of(0, 5, 13), -1, List.of(0, 5, 13));
                if (shown) labelAnchors.add(new Anchor(actual(bind), 106, 106, headerReason));
            }
            Method name = nativeMethod(header + "->Z0(Lv0h;" + blog + ")" + STRING_TYPE, headerReason);
            shown &= name != null && instructions(name).size() == 17 && isCall(get(instructions(name), 4), blog, "Q", "()" + STRING_TYPE);
            List<Method> fulls = new ArrayList<>(); ClassDef oldHeader = clean.classes.get(header);
            if (oldHeader != null) for (Method m : oldHeader.getMethods()) if (m.getName().equals("S0") && m.getReturnType().equals("V")) fulls.add(m);
            Method full = fulls.size() == 1 ? fulls.get(0) : null, detach = nativeMethod(header + "->onDetachedFromWindow()V", headerReason);
            featureControls = false; // Clearing a recycled view must run while paused or switched off too.
            shown &= full != null && full.getImplementation().getRegisterCount() == 35 && full.getParameterTypes().size() == 18
                    && full.getParameterTypes().get(0).equals("Lv0h;") && instructions(full).size() == 293
                    && isCall(get(instructions(full), 7), header, "X1", "()V")
                    && hookAtLabel(full, actual(full), 0, hooks + "->clear(" + object + ")V", List.of(16), -1, List.of(16));
            shown &= detach != null && detach.getImplementation().getRegisterCount() == 1 && instructions(detach).size() == 4
                    && instructions(detach).get(0).getOpcode() == Opcode.INVOKE_SUPER
                    && hookAtLabel(detach, actual(detach), 0, hooks + "->clear(" + object + ")V", List.of(0), -1, List.of(0));
            featureControls = true;
            Method view = actual(header + "->hushMutualNameView()" + object); List<Instruction> vb = view == null ? List.of() : instructions(view);
            shown &= implementsBridge(header, base + "HushMutualHeader;") && hasField(clean, header, "K", text, AccessFlags.PRIVATE.getValue(), AccessFlags.STATIC.getValue())
                    && view != null && !isStatic(view) && AccessFlags.PUBLIC.isSet(view.getAccessFlags()) && vb.size() == 2
                    && fieldIs(vb.get(0), Opcode.IGET_OBJECT, header + "->K:" + text, 0, parameter(view, -1)) && movesTo(vb.get(1), 0, Opcode.RETURN_OBJECT);
            if (!shown) fail(headerReason);

            boolean account = immutableBridge(user, base + "HushMutualAccount;", "hushMutualBlogs", list, "l", Opcode.IGET_OBJECT);
            Method fresh = nativeMethod(user + "-><init>(Lcom/tumblr/rumblr/response/UserInfoResponse;)V", accountReason);
            if (fresh == null) account = false;
            else {
                List<Instruction> b = instructions(fresh);
                account &= b.size() == 130 && isCall(get(b, 42), "Lcom/tumblr/rumblr/model/UserInfo;", "getBlogs", "()" + list)
                        && get(b, 43) != null && b.get(43).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && fieldIs(get(b, 44), Opcode.IPUT_OBJECT, user + "->l:" + list, firstRegister(b.get(43)), parameter(fresh, -1));
            }
            if (!account) fail(accountReason);

            MethodReference primaryGetter = adapterGetter(primary, "primary"), shortName = adapterGetter(shortBlog, "name"), shortUuid = adapterGetter(shortBlog, "uuid");
            boolean blogs = nativeFieldGetter(primaryGetter, "Y", "Z", true) && nativeFieldGetter(shortName, "a", STRING_TYPE, true)
                    && nativeFieldGetter(shortUuid, "g", STRING_TYPE, true)
                    && nativeFieldGetter(clean.methods.get(blog + "->Q()" + STRING_TYPE), "a", STRING_TYPE, false)
                    && nativeFieldGetter(clean.methods.get(blog + "->t0()" + STRING_TYPE), "F", STRING_TYPE, false)
                    && covariantBridge(primary, base + "HushPrimaryBlog;", "hushMutualPrimary", "Z", primaryGetter)
                    && covariantBridge(shortBlog, base + "HushMutualBlog;", "hushMutualName", STRING_TYPE, shortName)
                    && covariantBridge(shortBlog, base + "HushMutualBlog;", "hushMutualUuid", STRING_TYPE, shortUuid)
                    && covariantBridge(blog, base + "HushMutualBlog;", "hushMutualName", STRING_TYPE, clean.methods.get(blog + "->Q()" + STRING_TYPE))
                    && covariantBridge(blog, base + "HushMutualBlog;", "hushMutualUuid", STRING_TYPE, clean.methods.get(blog + "->t0()" + STRING_TYPE));
            ClassDef pcd = clean.classes.get(primary), bcd = clean.classes.get("Lcom/tumblr/rumblr/model/blog/BlogInfo;");
            blogs &= pcd != null && pcd.getSuperclass().equals("Lcom/tumblr/rumblr/model/blog/BlogInfo;") && bcd != null && bcd.getSuperclass().equals(shortBlog)
                    && mutualPrimaryDefaults(primary) && nativeClassUnchanged(primary) && nativeClassUnchanged(shortBlog) && nativeClassUnchanged(blog);
            Method copied = nativeMethod(blog + "->W0(" + shortBlog + ")" + blog, blogReason);
            blogs &= copied != null && instructions(copied).size() == 119 && shortUuid != null
                    && String.valueOf(reference(get(instructions(copied), 39))).equals(shortUuid.toString())
                    && reference(get(instructions(copied), 41)) != null && reference(instructions(copied).get(41)).toString().equals(blog + "->F:" + STRING_TYPE);
            if (!blogs) fail(blogReason);

            MethodReference following = adapterGetter(follower, "following"), followerBlog = adapterGetter(follower, "blog"), users = adapterGetter(page, "users"), pages = adapterGetter(page, "_links"), next = adapterGetter(pagination, "next");
            boolean followers = nativeFieldGetter(following, "isFollowing", "Z", false) && nativeFieldGetter(followerBlog, "blog", shortBlog, false)
                    && mutualFollowingDefaults(follower, shortBlog) && nativeClassUnchanged(follower) && nativeClassUnchanged(page)
                    && nativeClassUnchanged(pagination) && nativeClassUnchanged(link)
                    && covariantBridge(follower, base + "HushMutualFollower;", "hushMutualFollowing", "Z", following)
                    && covariantBridge(follower, base + "HushMutualFollower;", "hushMutualFollowerBlog", object, followerBlog)
                    && covariantBridge(page, base + "HushMutualPage;", "hushMutualUsers", list, users)
                    && covariantBridge(page, base + "HushMutualPage;", "hushMutualPagination", object, pages)
                    && covariantBridge(page, base + "HushMutualPage;", "hushMutualLinks", object, clean.methods.get(page + "->getLinks()" + pagination))
                    && covariantBridge(pagination, base + "HushMutualPagination;", "hushMutualNext", object, next)
                    && covariantBridge(link, base + "HushMutualLink;", "hushMutualLink", STRING_TYPE, clean.methods.get(link + "->getLink()" + STRING_TYPE));
            Method pageCtor = nativeMethod(page + "-><init>(I" + list + pagination + ")V", pageReason);
            if (pageCtor == null) followers = false;
            else {
                List<Instruction> b = instructions(pageCtor); Instruction a = get(b, 3), d = get(b, 4);
                followers &= b.size() == 6 && a instanceof TwoRegisterInstruction first && d instanceof TwoRegisterInstruction second
                        && fieldIs(a, Opcode.IPUT_OBJECT, page + "->paginationLinks:" + pagination, first.getRegisterA(), first.getRegisterB())
                        && fieldIs(d, Opcode.IPUT_OBJECT, page + "->links:" + pagination, first.getRegisterA(), first.getRegisterB());
            }
            if (!followers) fail(pageReason);

            boolean responses = covariantBridge(response, base + "HushMutualResponse;", "hushMutualResponse", object, clean.methods.get(response + "->getResponse()" + object));
            Method status = actual(response + "->hushMutualStatus()I"); List<Instruction> sb = status == null ? List.of() : instructions(status);
            responses &= status != null && !isStatic(status) && AccessFlags.PUBLIC.isSet(status.getAccessFlags()) && sb.size() == 8
                    && callIs(sb.get(0), Opcode.INVOKE_VIRTUAL, response + "->getMetaData()" + metadata, parameter(status, -1))
                    && movesTo(sb.get(1), 0, Opcode.MOVE_RESULT_OBJECT) && movesTo(sb.get(2), 0, Opcode.IF_EQZ) && target(status, 2) == 6
                    && callIs(sb.get(3), Opcode.INVOKE_VIRTUAL, metadata + "->getStatus()I", 0) && movesTo(sb.get(4), 0, Opcode.MOVE_RESULT)
                    && movesTo(sb.get(5), 0, Opcode.RETURN) && literalIs(sb.get(6), Opcode.CONST_4, 0, 0) && movesTo(sb.get(7), 0, Opcode.RETURN)
                    && publicGetter(clean.methods.get(response + "->getMetaData()" + metadata), metadata) && publicGetter(clean.methods.get(metadata + "->getStatus()I"), "I");
            if (!responses) fail(responseReason);
            boolean requests = mutualRequester(source, service, call, result, time, object, requestReason);
            capability(c.callee, shown && account && blogs && followers && responses && requests);
        }

        boolean nativeFieldGetter(MethodReference reference, String name, String type, boolean immutable) {
            if (reference == null || !publicGetter(reference, type)) return false;
            Method m = clean.methods.get(reference.toString()); List<Instruction> b = instructions(m);
            return hasField(clean, reference.getDefiningClass(), name, type, AccessFlags.PRIVATE.getValue() | (immutable ? AccessFlags.FINAL.getValue() : 0), AccessFlags.STATIC.getValue())
                    && b.size() == 2 && fieldIs(b.get(0), type.equals("Z") ? Opcode.IGET_BOOLEAN : Opcode.IGET_OBJECT,
                    reference.getDefiningClass() + "->" + name + ":" + type, 0, parameter(m, -1)) && movesTo(b.get(1), 0, type.equals("Z") ? Opcode.RETURN : Opcode.RETURN_OBJECT);
        }

        boolean nativeClassUnchanged(String type) {
            ClassDef owner = clean.classes.get(type); if (owner == null) return false;
            for (Method old : owner.getMethods()) {
                Method current = patched.methods.get(old.toString());
                if (current == null || !old.getAnnotations().equals(current.getAnnotations()) || !normalized(old, null).equals(normalized(current, edits.get(old.toString())))) return false;
            }
            return true;
        }

        Method syntheticConstructor(String type) {
            List<Method> constructors = new ArrayList<>(); ClassDef owner = clean.classes.get(type);
            if (owner != null) for (Method m : owner.getMethods()) if (m.getName().equals("<init>") && AccessFlags.SYNTHETIC.isSet(m.getAccessFlags())) constructors.add(m);
            return constructors.size() == 1 ? constructors.get(0) : null;
        }

        boolean mutualPrimaryDefaults(String type) {
            Method defaults = syntheticConstructor(type); if (defaults == null) return false;
            List<? extends CharSequence> parameters = defaults.getParameterTypes(); if (parameters.size() < 3) return false;
            String args = String.join("", parameters.subList(0, parameters.size() - 3));
            Method constructor = clean.methods.get(type + "-><init>(" + args + ")V"); if (constructor == null) return false;
            List<Instruction> b = instructions(defaults), p = instructions(constructor);
            return defaults.getImplementation().getRegisterCount() == 129 && b.size() == 283 && constructor.getImplementation().getRegisterCount() == 111 && p.size() == 84
                    && constructor.getParameterTypes().stream().mapToInt(v -> v.equals("J") || v.equals("D") ? 2 : 1).sum() == 60
                    && parameters.subList(parameters.size() - 3, parameters.size()).stream().map(Object::toString).toList().equals(List.of("I", "I", "Lhi7;"))
                    && movePair(get(p, 12), Opcode.MOVE_OBJECT_FROM16, 0, 50) && !writtenBetween(p, 13, 61, 0)
                    && movePair(get(p, 59), Opcode.MOVE_FROM16, 1, 95) && fieldIs(get(p, 60), Opcode.IPUT_BOOLEAN, type + "->Y:Z", 1, 0)
                    && movePair(get(b, 1), Opcode.MOVE_FROM16, 1, 127) && literalIs(get(b, 19), Opcode.CONST_4, 3, 0) && !writtenBetween(b, 20, 202, 3)
                    && literalIs(get(b, 199), Opcode.AND_INT_LIT16, 0, 0x1000) && ((TwoRegisterInstruction) b.get(199)).getRegisterB() == 1
                    && movesTo(get(b, 200), 0, Opcode.IF_EQZ) && target(defaults, 200) == 203 && movePair(get(b, 201), Opcode.MOVE_FROM16, 49, 3)
                    && b.get(202).getOpcode() == Opcode.GOTO && target(defaults, 202) == 204 && movePair(get(b, 203), Opcode.MOVE_FROM16, 49, 110)
                    && !writtenBetween(b, 204, 281, 49) && callIs(get(b, 281), Opcode.INVOKE_DIRECT_RANGE, constructor.toString(), java.util.stream.IntStream.range(4, 65).boxed().toArray(Integer[]::new));
        }

        boolean mutualFollowingDefaults(String type, String shortBlog) {
            Method defaults = syntheticConstructor(type), constructor = clean.methods.get(type + "-><init>(" + STRING_TYPE + STRING_TYPE + "JZ" + shortBlog + ")V");
            if (defaults == null || constructor == null) return false;
            List<Instruction> b = instructions(defaults), p = instructions(constructor);
            return defaults.getImplementation().getRegisterCount() == 10 && b.size() == 18 && constructor.getImplementation().getRegisterCount() == 7 && p.size() == 7
                    && descriptor(defaults).equals("(" + String.join("", constructor.getParameterTypes()) + "ILhi7;)V")
                    && fieldIs(get(p, 4), Opcode.IPUT_BOOLEAN, type + "->isFollowing:Z", 5, 0)
                    && literalIs(get(b, 10), Opcode.AND_INT_LIT8, 9, 8) && ((TwoRegisterInstruction) b.get(10)).getRegisterB() == 8
                    && movesTo(get(b, 11), 9, Opcode.IF_EQZ) && target(defaults, 11) == 13 && literalIs(get(b, 12), Opcode.CONST_4, 6, 0)
                    && !writtenBetween(b, 13, 16, 6) && callIs(get(b, 16), Opcode.INVOKE_DIRECT_RANGE, constructor.toString(), 1, 2, 3, 4, 5, 6, 7);
        }

        boolean annotationString(Set<? extends com.android.tools.smali.dexlib2.iface.Annotation> annotations, String type, String value) {
            for (var annotation : annotations) if (annotation.getType().equals(type)) {
                for (var element : annotation.getElements()) if (element.getName().equals("value")) return element.getValue() instanceof StringEncodedValue text && text.getValue().equals(value);
                return value.isEmpty();
            }
            return false;
        }

        String literal(Instruction instruction) {
            return reference(instruction) instanceof StringReference text ? text.getString() : null;
        }

        boolean mutualRequester(String source, String service, String call, String response, String time, String object, String reason) {
            String signature = "(" + STRING_TYPE + STRING_TYPE + ")" + call;
            Method first = patched.methods.get(service + "->followers" + signature), next = patched.methods.get(service + "->followersPagination" + signature);
            ClassDef sc = clean.classes.get(service), cc = clean.classes.get(call);
            boolean good = sc != null && AccessFlags.INTERFACE.isSet(sc.getAccessFlags()) && cc != null && AccessFlags.INTERFACE.isSet(cc.getAccessFlags()) && first != null && next != null;
            if (good) good = annotationString(first.getAnnotations(), "Lretrofit2/http/GET;", "blog/{hostname}/followers?limit=100")
                    && annotationString(next.getAnnotations(), "Lretrofit2/http/GET;", "")
                    && annotationString(first.getParameters().get(0).getAnnotations(), "Lretrofit2/http/Path;", "hostname")
                    && annotationString(first.getParameters().get(1).getAnnotations(), "Lretrofit2/http/Query;", "fields[blogs]")
                    && next.getParameters().get(0).getAnnotations().stream().anyMatch(a -> a.getType().equals("Lretrofit2/http/Url;"))
                    && annotationString(next.getParameters().get(1).getAnnotations(), "Lretrofit2/http/Query;", "fields[blogs]");
            for (Method m : Arrays.asList(first, next)) good &= m != null && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && AccessFlags.ABSTRACT.isSet(m.getAccessFlags())
                    && m.getAnnotations().stream().noneMatch(a -> Set.of("Lretrofit2/http/POST;", "Lretrofit2/http/PUT;", "Lretrofit2/http/PATCH;", "Lretrofit2/http/DELETE;").contains(a.getType()));
            Method nativeRead = nativeMethod("Lcom/tumblr/ui/fragment/FollowerFragment;->V4()" + call, reason), core = nativeMethod("Lcom/tumblr/CoreApp;->Y()" + service, reason);
            String fields = nativeRead == null ? null : literal(get(instructions(nativeRead), 13));
            good &= nativeRead != null && instructions(nativeRead).size() == 18 && ".tumblr.com".equals(literal(get(instructions(nativeRead), 9)))
                    && first != null && String.valueOf(reference(get(instructions(nativeRead), 14))).equals(first.toString())
                    && fields != null && Arrays.asList(fields.split(",")).contains("uuid") && core != null && isStatic(core);
            for (String key : List.of(call + "->execute()" + response, call + "->timeout()Lkbn;", call + "->cancel()V")) {
                Method method = clean.methods.get(key); good &= method != null && !isStatic(method) && AccessFlags.PUBLIC.isSet(method.getAccessFlags()) && AccessFlags.ABSTRACT.isSet(method.getAccessFlags());
            }
            good &= clean.methods.containsKey("Lkbn;->timeout(J" + time + ")Lkbn;") && publicGetter(clean.methods.get(response + "->isSuccessful()Z"), "Z")
                    && publicGetter(clean.methods.get(response + "->body()" + object), object);
            for (String name : List.of("first", "next")) {
                Method m = actual(source + "->" + name + "(" + STRING_TYPE + ")" + object); List<Instruction> b = m == null ? List.of() : instructions(m);
                good &= m != null && !isStatic(m) && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && m.getImplementation().getRegisterCount() == 4 && b.size() == 6
                        && callIs(b.get(0), Opcode.INVOKE_STATIC, "Lcom/tumblr/CoreApp;->Y()" + service)
                        && movesTo(b.get(1), 0, Opcode.MOVE_RESULT_OBJECT) && fields != null && fields.equals(literal(b.get(2))) && firstRegister(b.get(2)) == 1
                        && callIs(b.get(3), Opcode.INVOKE_INTERFACE, service + "->" + (name.equals("first") ? "followers" : "followersPagination") + signature, 0, 3, 1)
                        && movesTo(b.get(4), 0, Opcode.MOVE_RESULT_OBJECT) && movesTo(b.get(5), 0, Opcode.RETURN_OBJECT);
            }
            Method execute = actual(source + "->execute(" + object + "J)" + object), cancel = actual(source + "->cancel(" + object + ")V");
            List<Instruction> b = execute == null ? List.of() : instructions(execute), cb = cancel == null ? List.of() : instructions(cancel);
            good &= execute != null && !isStatic(execute) && AccessFlags.PUBLIC.isSet(execute.getAccessFlags()) && execute.getImplementation().getRegisterCount() == 8 && b.size() == 16
                    && movePair(b.get(0), Opcode.MOVE_OBJECT, 0, 5) && fieldIsType(b.get(1), Opcode.CHECK_CAST, call, 0, -1)
                    && callIs(b.get(2), Opcode.INVOKE_INTERFACE, call + "->timeout()Lkbn;", 0) && movesTo(b.get(3), 1, Opcode.MOVE_RESULT_OBJECT)
                    && fieldIs(b.get(4), Opcode.SGET_OBJECT, time + "->MILLISECONDS:" + time, 2, -1)
                    && callIs(b.get(5), Opcode.INVOKE_VIRTUAL, "Lkbn;->timeout(J" + time + ")Lkbn;", 1, 6, 7, 2)
                    && callIs(b.get(6), Opcode.INVOKE_INTERFACE, call + "->execute()" + response, 0) && movesTo(b.get(7), 1, Opcode.MOVE_RESULT_OBJECT)
                    && callIs(b.get(8), Opcode.INVOKE_VIRTUAL, response + "->isSuccessful()Z", 1) && movesTo(b.get(9), 2, Opcode.MOVE_RESULT)
                    && movesTo(b.get(10), 2, Opcode.IF_EQZ) && target(execute, 10) == 14
                    && callIs(b.get(11), Opcode.INVOKE_VIRTUAL, response + "->body()" + object, 1) && movesTo(b.get(12), 0, Opcode.MOVE_RESULT_OBJECT)
                    && movesTo(b.get(13), 0, Opcode.RETURN_OBJECT) && literalIs(b.get(14), Opcode.CONST_4, 0, 0) && movesTo(b.get(15), 0, Opcode.RETURN_OBJECT)
                    && cancel != null && !isStatic(cancel) && AccessFlags.PUBLIC.isSet(cancel.getAccessFlags()) && cancel.getImplementation().getRegisterCount() == 2 && cb.size() == 3
                    && fieldIsType(cb.get(0), Opcode.CHECK_CAST, call, 1, -1) && callIs(cb.get(1), Opcode.INVOKE_INTERFACE, call + "->cancel()V", 1) && cb.get(2).getOpcode() == Opcode.RETURN_VOID;
            if (!good) fail(reason);
            return good;
        }

        /** Canonical IDs, explicit JSON presence, local-only rebinds and the native menu action. */
        void rootPostMutes(Contract c) {
            String root = c.strings.get(0), menu = c.strings.get(1), post = c.strings.get(2), wrapper = c.strings.get(3), menuKey = c.strings.get(4),
                    timeline = c.strings.get(5), face = c.strings.get(6), local = c.strings.get(7), action = c.strings.get(8);
            String object = "Ljava/lang/Object;", list = "Ljava/util/List;", mode = "Lman;", callback = "Lb1a;", unit = "Ls6o;",
                    builder = "Lcom/tumblr/components/bottomsheet/b$b;", concrete = "Lcom/tumblr/components/bottomsheet/b$a;";
            String canonical = root + "->canonicalRoot(" + STRING_TYPE + STRING_TYPE + STRING_TYPE + list + "Z)" + STRING_TYPE;
            String presenceField = post + "->hushRootTrailPresent:Z", captureField = wrapper + "->hushCanonicalRoot:" + STRING_TYPE;
            String rootReason = "root canonical bridge changed", captureReason = "root wrapper capture changed",
                    menuReason = "root menu hook changed", localReason = "root local timeline bridge changed", callbackReason = "root callback bridge changed";
            for (String type : List.of(post, wrapper, timeline, mode)) preserveClass(type);
            List<MethodReference> getters = new ArrayList<>();
            for (String key : List.of("reblogged_root_id", "reblogged_from_id", "id", "trail")) getters.add(canonicalGetter(post, key, key.equals("trail") ? list : STRING_TYPE));
            Method bridge = actual(post + "->hushRootId()" + STRING_TYPE);
            List<Instruction> b = bridge == null ? List.of() : instructions(bridge);
            boolean canonicalGood = implementsBridge(post, face) && bridge != null && !isStatic(bridge) && AccessFlags.PUBLIC.isSet(bridge.getAccessFlags())
                    && bridge.getImplementation().getRegisterCount() == 6 && b.size() == 12 && getters.stream().noneMatch(java.util.Objects::isNull);
            for (int k = 0; canonicalGood && k < 4; k++) canonicalGood &= callIs(b.get(2 * k), Opcode.INVOKE_VIRTUAL, getters.get(k).toString(), 5)
                    && movesTo(b.get(2 * k + 1), k, Opcode.MOVE_RESULT_OBJECT);
            canonicalGood &= b.size() == 12 && fieldIs(b.get(8), Opcode.IGET_BOOLEAN, presenceField, 4, 5)
                    && callIs(b.get(9), Opcode.INVOKE_STATIC, canonical, 0, 1, 2, 3, 4) && movesTo(b.get(10), 0, Opcode.MOVE_RESULT_OBJECT) && movesTo(b.get(11), 0, Opcode.RETURN_OBJECT);
            featureControls = false; // The canonicalizer reads only arguments; account controls belong to the hide/menu decisions.
            List<Integer> canonicalSites = calls(bridge, canonical, 1);
            featureControls = true;
            if (canonicalGood && canonicalSites.size() == 1) vouch(bridge, canonicalSites.get(0), List.of(0, 1, 2, 3, 4));
            if (!canonicalGood) fail(rootReason);
            boolean found = canonicalGood;

            // The posting blog and the same proofs, for a rule that hides one half of a blog.
            String blogFace = root.substring(0, root.lastIndexOf('/') + 1) + "HushBlogRulePost;", blogField = wrapper + "->hushBlogRule:" + STRING_TYPE;
            String blogHook = root + "->blogRule(" + STRING_TYPE + STRING_TYPE + STRING_TYPE + list + "Z)" + STRING_TYPE, blogReason = "root blog rule bridge changed";
            MethodReference blogName = canonicalGetter(post, "blog_name", STRING_TYPE);
            List<MethodReference> blogReads = java.util.Arrays.asList(blogName, getters.get(0), getters.get(1), getters.get(3));
            Method blogBridge = actual(post + "->hushBlogRule()" + STRING_TYPE);
            List<Instruction> bb = blogBridge == null ? List.of() : instructions(blogBridge);
            boolean blogGood = implementsBridge(post, blogFace) && blogBridge != null && !isStatic(blogBridge) && AccessFlags.PUBLIC.isSet(blogBridge.getAccessFlags())
                    && blogBridge.getImplementation().getRegisterCount() == 6 && bb.size() == 12 && blogReads.stream().noneMatch(java.util.Objects::isNull);
            for (int k = 0; blogGood && k < 4; k++) blogGood &= callIs(bb.get(2 * k), Opcode.INVOKE_VIRTUAL, blogReads.get(k).toString(), 5)
                    && movesTo(bb.get(2 * k + 1), k, Opcode.MOVE_RESULT_OBJECT);
            blogGood &= bb.size() == 12 && fieldIs(bb.get(8), Opcode.IGET_BOOLEAN, presenceField, 4, 5)
                    && callIs(bb.get(9), Opcode.INVOKE_STATIC, blogHook, 0, 1, 2, 3, 4) && movesTo(bb.get(10), 0, Opcode.MOVE_RESULT_OBJECT) && movesTo(bb.get(11), 0, Opcode.RETURN_OBJECT);
            featureControls = false; // Like the canonicalizer, the rule reads only its arguments.
            List<Integer> blogSites = calls(blogBridge, blogHook, 1);
            featureControls = true;
            if (blogGood && blogSites.size() == 1) vouch(blogBridge, blogSites.get(0), List.of(0, 1, 2, 3, 4));
            Method wrappedBlog = actual(wrapper + "->hushBlogRule()" + STRING_TYPE);
            List<Instruction> wbb = wrappedBlog == null ? List.of() : instructions(wrappedBlog);
            blogGood &= implementsBridge(wrapper, blogFace) && hasField(patched, wrapper, "hushBlogRule", STRING_TYPE, AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && !hasField(clean, wrapper, "hushBlogRule", STRING_TYPE, 0, 0) && wrappedBlog != null && !isStatic(wrappedBlog) && AccessFlags.PUBLIC.isSet(wrappedBlog.getAccessFlags())
                    && wbb.size() == 2 && fieldIs(wbb.get(0), Opcode.IGET_OBJECT, blogField, 0, parameter(wrappedBlog, -1)) && movesTo(wbb.get(1), 0, Opcode.RETURN_OBJECT);
            if (!blogGood) fail(blogReason);
            found &= blogGood;

            if (!hasField(patched, post, "hushRootTrailPresent", "Z", AccessFlags.PRIVATE.getValue(), AccessFlags.STATIC.getValue()) || actual(post + "->hushSetJsonPresence(II)V") == null) { fail(rootReason); found = false; }

            Method wrapped = actual(wrapper + "->hushRootId()" + STRING_TYPE);
            List<Instruction> wb = wrapped == null ? List.of() : instructions(wrapped);
            boolean capture = implementsBridge(wrapper, face) && hasField(patched, wrapper, "hushCanonicalRoot", STRING_TYPE, AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && !hasField(clean, wrapper, "hushCanonicalRoot", STRING_TYPE, 0, 0) && wrapped != null && !isStatic(wrapped) && AccessFlags.PUBLIC.isSet(wrapped.getAccessFlags())
                    && wb.size() == 2 && fieldIs(wb.get(0), Opcode.IGET_OBJECT, captureField, 0, parameter(wrapped, -1)) && movesTo(wb.get(1), 0, Opcode.RETURN_OBJECT);
            Method constructor = nativeMethod(wrapper + "-><init>(" + post + ")V", captureReason);
            if (constructor == null) capture = false;
            else {
                List<Instruction> before = instructions(constructor);
                Method m = actual(constructor);
                List<Instruction> body = m == null ? List.of() : instructions(m);
                int scratch = firstRegister(get(body, 2));
                boolean injected = !isStatic(constructor) && constructor.getImplementation().getRegisterCount() == 9
                        && callIs(get(before, 0), Opcode.INVOKE_DIRECT, "Ljava/lang/Object;-><init>()V", 7)
                        && callIs(get(body, 1), Opcode.INVOKE_INTERFACE_RANGE, face + "->hushRootId()" + STRING_TYPE, 8)
                        && movesTo(get(body, 2), scratch, Opcode.MOVE_RESULT_OBJECT) && scratch >= 0 && scratch < 7 && deadAt(constructor, 1, scratch)
                        && fieldIs(get(body, 3), Opcode.IPUT_OBJECT, captureField, scratch, 7)
                        && callIs(get(body, 4), Opcode.INVOKE_INTERFACE_RANGE, blogFace + "->hushBlogRule()" + STRING_TYPE, 8)
                        && movesTo(get(body, 5), scratch, Opcode.MOVE_RESULT_OBJECT) && fieldIs(get(body, 6), Opcode.IPUT_OBJECT, blogField, scratch, 7);
                if (injected) { claimed.add(m + "@1"); claimed.add(m + "@4"); remove(m, 1, 7); anchor(m, 1, 1, captureReason); fallthroughOnly(constructor, 1, captureReason); }
                capture &= injected;
            }
            ClassDef wrapperClass = patched.classes.get(wrapper);
            if (wrapperClass != null) for (Method m : wrapperClass.getMethods()) for (Instruction i : instructions(m))
                if (i.getOpcode() == Opcode.IPUT_OBJECT && List.of(captureField, blogField).contains(String.valueOf(reference(i)))
                        && (constructor == null || !m.toString().equals(constructor.toString()))) capture = false;
            if (!capture) fail(captureReason);
            found &= capture;

            String menuHook = menu + "->add(" + object + object + "Landroid/content/Context;" + object + ")V";
            Method oldMenu = nativeMethod(menuKey, menuReason);
            boolean menuGood = oldMenu != null;
            if (oldMenu != null) {
                List<Instruction> before = instructions(oldMenu);
                menuGood = isStatic(oldMenu) && AccessFlags.PUBLIC.isSet(oldMenu.getAccessFlags()) && oldMenu.getImplementation().getRegisterCount() == 28 && before.size() > 232
                        && callIs(get(before, 232), Opcode.INVOKE_VIRTUAL, builder + "->h()Lcom/tumblr/components/bottomsheet/b;", 11)
                        && isCall(get(before, 12), "Landroidx/fragment/app/Fragment;", "requireContext", "()Landroid/content/Context;")
                        && movesTo(get(before, 13), 10, Opcode.MOVE_RESULT_OBJECT) && movesTo(get(before, 14), 11, Opcode.NEW_INSTANCE) && concrete.equals(String.valueOf(reference(before.get(14))))
                        && callIs(get(before, 15), Opcode.INVOKE_DIRECT, concrete + "-><init>(Landroid/content/Context;)V", 11, 10)
                        && !writtenBetween(before, 0, 232, 17) && !writtenBetween(before, 0, 232, 24);
                for (int register : List.of(10, 11)) {
                    List<Integer> writes = new ArrayList<>();
                    for (int k = 0; k < Math.min(232, before.size()); k++) if (writes(before.get(k), register)) writes.add(k);
                    menuGood &= writes.equals(List.of(register == 10 ? 13 : 14));
                }
                Method m = actual(oldMenu);
                List<Integer> sites = calls(m, menuHook, 1);
                menuGood &= sites.size() == 1;
                if (m != null && sites.size() == 1) {
                    int at = sites.get(0); List<Instruction> body = instructions(m);
                    Instruction card = get(body, at - 2), host = get(body, at - 1);
                    int vc = firstRegister(card), vh = firstRegister(host);
                    boolean injected = card instanceof TwoRegisterInstruction cardMove && cardMove.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && cardMove.getRegisterB() == 24
                            && host instanceof TwoRegisterInstruction hostMove && hostMove.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && hostMove.getRegisterB() == 17
                            && vc >= 0 && vc < 16 && vh >= 0 && vh < 16 && new HashSet<>(List.of(vc, vh, 10, 11)).size() == 4
                            && callIs(body.get(at), Opcode.INVOKE_STATIC, menuHook, 11, vc, 10, vh) && deadAt(oldMenu, 232, vc) && deadAt(oldMenu, 232, vh);
                    if (injected) { remove(m, at - 2, at + 1); anchor(m, at - 2, 232, menuReason); labelAnchors.add(new Anchor(m, at - 2, 232, menuReason)); vouch(m, at, List.of(11, vc, 10, vh)); }
                    menuGood &= injected;
                }
            }
            if (!menuGood) fail(menuReason);
            found &= menuGood;
            String menuOwner = timeline.substring(0, timeline.length() - 1) + "$a;", header = "Lcom/tumblr/ui/widget/PostCardHeader;",
                    menuHost = root.substring(0, root.lastIndexOf('/') + 1) + "HushRootMenuHost;";
            preserveClass(menuOwner); preserveClass(header);
            boolean hostGood = rootMenuHost(menuOwner, menuHost, timeline, local);
            if (!hostGood) fail("root menu owner bridge changed");
            found &= hostGood;
            boolean headerGood = rootHeaderMenu(header, menuHook, builder, concrete);
            if (!headerGood) fail("root redesigned menu hook changed");
            found &= headerGood;
            boolean ownedGood = rootOwnedMenu(menuOwner, timeline, menuHook, builder, concrete);
            if (!ownedGood) fail("root owned menu hook changed");
            found &= ownedGood;
            boolean localGood = localTimeline(timeline, local, mode, list);
            if (!localGood) fail(localReason);
            found &= localGood;

            ClassDef callbackClass = clean.classes.get(callback), actionClass = patched.classes.get(action);
            List<Method> declarations = new ArrayList<>();
            if (callbackClass != null) for (Method m : callbackClass.getMethods()) declarations.add(m);
            Method actionInvoke = actual(action + "->invoke()" + object);
            boolean callbackGood = callbackClass != null && AccessFlags.PUBLIC.isSet(callbackClass.getAccessFlags()) && AccessFlags.INTERFACE.isSet(callbackClass.getAccessFlags())
                    && callbackClass.getInterfaces().equals(List.of("Ld1a;")) && declarations.size() == 1 && declarations.get(0).getName().equals("invoke")
                    && descriptor(declarations.get(0)).equals("()" + object) && AccessFlags.PUBLIC.isSet(declarations.get(0).getAccessFlags()) && AccessFlags.ABSTRACT.isSet(declarations.get(0).getAccessFlags())
                    && actionClass != null && actionClass.getInterfaces().contains(callback) && actionInvoke != null && !isStatic(actionInvoke) && AccessFlags.PUBLIC.isSet(actionInvoke.getAccessFlags())
                    && callSites(instructions(actionInvoke), action + "->run()V").size() == 1 && callSites(instructions(actionInvoke), menu + "->unit()" + object).size() == 1
                    && hasField(clean, unit, "a", unit, AccessFlags.PUBLIC.getValue() | AccessFlags.STATIC.getValue() | AccessFlags.FINAL.getValue(), 0);
            for (String key : List.of(builder + "->c(" + STRING_TYPE + callback + ")" + builder, builder + "->h()Lcom/tumblr/components/bottomsheet/b;")) {
                Method method = nativeMethod(key, callbackReason);
                callbackGood &= method != null && !isStatic(method) && AccessFlags.PUBLIC.isSet(method.getAccessFlags());
            }
            Method add = actual(menu + "->addNative(" + object + STRING_TYPE + action + ")V"), nativeUnit = actual(menu + "->unit()" + object);
            List<Instruction> ab = add == null ? List.of() : instructions(add), ub = nativeUnit == null ? List.of() : instructions(nativeUnit);
            callbackGood &= add != null && isStatic(add) && ab.size() == 3 && movesTo(ab.get(0), parameter(add, 0), Opcode.CHECK_CAST) && builder.equals(String.valueOf(reference(ab.get(0))))
                    && callIs(ab.get(1), Opcode.INVOKE_VIRTUAL, builder + "->c(" + STRING_TYPE + callback + ")" + builder, parameter(add, 0), parameter(add, 1), parameter(add, 2)) && ab.get(2).getOpcode() == Opcode.RETURN_VOID
                    && nativeUnit != null && isStatic(nativeUnit) && ub.size() == 2 && fieldIs(ub.get(0), Opcode.SGET_OBJECT, unit + "->a:" + unit, 0, -1) && movesTo(ub.get(1), 0, Opcode.RETURN_OBJECT);
            if (!callbackGood) fail(callbackReason);
            found &= callbackGood;
            capability(c.callee, found);
        }

        /**
         * The dashboard's page filter, shared by blog rules, Hide liked posts and Hide your own
         * reblogs: the dashboard fragments say they're the dashboard, the page delivery hands each
         * page to the extension, a card hands back its payload, and the card wrapper notes what the
         * filter needs from its post while it's built.
         */
        void dashboardPages(Contract c) {
            if (users(c).stream().noneMatch(this::flag)) return;
            String root = c.strings.get(0), menu = c.strings.get(1), post = c.strings.get(2), wrapper = c.strings.get(3),
                    timeline = c.strings.get(4), timelineObject = c.strings.get(5), factsHook = c.strings.get(6), factsFace = c.strings.get(7),
                    note = factsHook.substring(factsHook.indexOf(')') + 1);
            String list = "Ljava/util/List;", payload = "Lcom/tumblr/rumblr/model/Timelineable;";
            String pageReason = "root dashboard page hook changed", cardReason = "root callback bridge changed", factsReason = "dashboard post facts changed";
            for (String type : List.of(post, wrapper, timeline, timelineObject, "Ldal;")) preserveClass(type);
            // A shared rule runs without feature controls, but the page hook decides per switch, so it must read them.
            featureControls = true;
            if (!dashboardPage(timeline, root, list)) fail(pageReason);
            if (!rootCardStub(menu, timelineObject, payload)) fail(cardReason);

            String factsField = wrapper + "->hushPostFacts:" + note;
            Method getter = actual(wrapper + "->hushPostFacts()" + note);
            List<Instruction> gb = getter == null ? List.of() : instructions(getter);
            boolean facts = implementsBridge(wrapper, factsFace)
                    && hasField(patched, wrapper, "hushPostFacts", note, AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && !hasField(clean, wrapper, "hushPostFacts", note, 0, 0) && getter != null && !isStatic(getter) && AccessFlags.PUBLIC.isSet(getter.getAccessFlags())
                    && gb.size() == 2 && fieldIs(gb.get(0), Opcode.IGET_OBJECT, factsField, 0, parameter(getter, -1)) && movesTo(gb.get(1), 0, Opcode.RETURN_OBJECT);
            Method constructor = nativeMethod(wrapper + "-><init>(" + post + ")V", factsReason);
            if (constructor == null) facts = false;
            else {
                Method m = actual(constructor);
                // The note reads only the post they're handed. The switches are read where the page is filtered.
                featureControls = false;
                List<Integer> sites = calls(m, factsHook, 1);
                featureControls = true;
                List<Instruction> body = m == null ? List.of() : instructions(m);
                int at = sites.size() == 1 ? sites.get(0) : -1, scratch = firstRegister(get(body, at + 1));
                boolean injected = at >= 1 && !isStatic(constructor) && constructor.getImplementation().getRegisterCount() == 9
                        && callIs(get(instructions(constructor), 0), Opcode.INVOKE_DIRECT, "Ljava/lang/Object;-><init>()V", 7)
                        && callIs(get(body, at), Opcode.INVOKE_STATIC, factsHook, 8)
                        && movesTo(get(body, at + 1), scratch, Opcode.MOVE_RESULT_OBJECT) && scratch >= 0 && scratch < 7 && deadAt(constructor, 1, scratch)
                        && fieldIs(get(body, at + 2), Opcode.IPUT_OBJECT, factsField, scratch, 7);
                if (injected) { remove(m, at, at + 3); anchor(m, at, 1, factsReason); fallthroughOnly(constructor, 1, factsReason); }
                facts &= injected;
            }
            ClassDef wrapperClass = patched.classes.get(wrapper);
            if (wrapperClass != null) for (Method m : wrapperClass.getMethods()) for (Instruction i : instructions(m))
                if (i.getOpcode() == Opcode.IPUT_OBJECT && factsField.equals(String.valueOf(reference(i)))
                        && (constructor == null || !m.toString().equals(constructor.toString()))) facts = false;
            if (!facts) fail(factsReason);
        }

        /**
         * Blog rules hide posts on the dashboard only, and parsing can't tell which screen a page is
         * for. So the page delivery hands each page, its load type and its fragment to the extension first thing and
         * goes on with the list it gets back. Nothing of Tumblr's runs before it, and no branch of
         * Tumblr's lands past it.
         */
        boolean dashboardPage(String timeline, String root, String list) {
            String hook = root + "->dashboardPage(Ljava/lang/Object;Ljava/lang/Object;" + list + ")" + list, reason = "root dashboard page hook";
            ClassDef owner = clean.classes.get(timeline);
            List<Method> deliveries = new ArrayList<>();
            if (owner != null) for (Method candidate : owner.getMethods()) {
                List<? extends CharSequence> p = candidate.getParameterTypes();
                if (!isStatic(candidate) && candidate.getImplementation() != null && candidate.getReturnType().equals("V") && p.size() == 5
                        && p.get(1).toString().equals(list) && p.get(2).toString().equals("Lcom/tumblr/timeline/model/link/TimelinePaginationLink;")
                        && p.get(3).toString().equals("Ljava/util/Map;") && p.get(4).toString().equals("Z")) deliveries.add(candidate);
            }
            Method old = unique(deliveries, "timeline page delivery");
            if (old == null) return false;
            int self = parameter(old, -1), load = parameter(old, 0), items = parameter(old, 1);
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return false;
            List<Instruction> body = instructions(m);
            boolean injected = sites.get(0) == 0 && callIs(get(body, 0), Opcode.INVOKE_STATIC, hook, self, load, items)
                    && movesTo(get(body, 1), items, Opcode.MOVE_RESULT_OBJECT);
            if (!injected) return false;
            remove(m, 0, 2);
            anchor(m, 0, 0, reason);
            labelAnchors.add(new Anchor(m, 0, 0, reason));
            return true;
        }

        /** The native callback exposes only the final owner assigned from its constructor argument. */
        boolean rootMenuHost(String owner, String face, String timeline, String local) {
            String field = owner + "->a:" + timeline, key = owner + "->hushTimelineOwner()" + local;
            ClassDef nativeOwner = clean.classes.get(owner), bridge = patched.classes.get(face);
            Method declaration = patched.methods.get(face + "->hushTimelineOwner()" + local), getter = actual(key);
            List<Instruction> b = getter == null ? List.of() : instructions(getter);
            List<Method> declarations = new ArrayList<>();
            if (bridge != null) bridge.getMethods().forEach(declarations::add);
            boolean good = nativeOwner != null && nativeOwner.getInterfaces().contains("Lggf;") && implementsBridge(owner, face)
                    && hasField(clean, owner, "a", timeline, AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && hasField(patched, owner, "a", timeline, AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && bridge != null && declarations.size() == 1 && declaration != null && AccessFlags.PUBLIC.isSet(declaration.getAccessFlags())
                    && AccessFlags.ABSTRACT.isSet(declaration.getAccessFlags()) && !clean.methods.containsKey(key)
                    && getter != null && !isStatic(getter) && AccessFlags.PUBLIC.isSet(getter.getAccessFlags())
                    && getter.getImplementation().getRegisterCount() == 2 && b.size() == 2
                    && fieldIs(b.get(0), Opcode.IGET_OBJECT, field, 0, 1) && movesTo(b.get(1), 0, Opcode.RETURN_OBJECT);
            for (FeatureIndex index : List.of(clean, patched)) {
                Method ctor = index.methods.get(owner + "-><init>(" + timeline + ")V");
                List<Instruction> cb = ctor == null ? List.of() : instructions(ctor);
                good &= ctor != null && !isStatic(ctor) && ctor.getImplementation().getRegisterCount() == 2 && cb.size() == 3
                        && fieldIs(cb.get(0), Opcode.IPUT_OBJECT, field, 1, 0)
                        && callIs(cb.get(1), Opcode.INVOKE_DIRECT, "Ljava/lang/Object;-><init>()V", 0) && cb.get(2).getOpcode() == Opcode.RETURN_VOID;
                ClassDef host = index.classes.get(owner); int writes = 0;
                if (host != null) for (Method m : host.getMethods()) for (Instruction i : instructions(m))
                    if (i.getOpcode() == Opcode.IPUT_OBJECT && field.equals(String.valueOf(reference(i)))) {
                        writes++; good &= ctor != null && m.toString().equals(ctor.toString());
                    }
                good &= writes == 1;
            }
            return good;
        }

        /** Both redesigned post menu inputs and the scratch callback retain their native provenance. */
        boolean rootHeaderMenu(String owner, String hook, String builder, String concrete) {
            String reason = "root redesigned menu hook changed";
            Method old = nativeMethod(owner + "->H2(Lbco;Lv0h;Lr5n;Lggf;Li13;Luan;Lhpc;Lg72;)V", reason);
            if (old == null) return false;
            List<Instruction> before = instructions(old);
            boolean good = !isStatic(old) && AccessFlags.PRIVATE.isSet(old.getAccessFlags()) && old.getImplementation().getRegisterCount() == 29 && before.size() == 222
                    && moveIs(get(before, 0), Opcode.MOVE_OBJECT_FROM16, 1, 20) && moveIs(get(before, 1), Opcode.MOVE_OBJECT_FROM16, 3, 22)
                    && callIs(get(before, 5), Opcode.INVOKE_VIRTUAL, "Landroid/view/View;->getContext()Landroid/content/Context;", 1)
                    && movesTo(get(before, 6), 5, Opcode.MOVE_RESULT_OBJECT) && fieldIsType(get(before, 24), Opcode.NEW_INSTANCE, concrete, 11, -1)
                    && callIs(get(before, 25), Opcode.INVOKE_DIRECT, concrete + "-><init>(Landroid/content/Context;)V", 11, 5)
                    && moveIs(get(before, 171), Opcode.MOVE_OBJECT, 2, 5)
                    && callIs(get(before, 176), Opcode.INVOKE_VIRTUAL, builder + "->h()Lcom/tumblr/components/bottomsheet/b;", 11)
                    && !writtenBetween(before, 2, 176, 3) && !writtenBetween(before, 7, 171, 5) && !writtenBetween(before, 25, 176, 11)
                    && !writtenBetween(before, 172, 176, 2) && !overwritten(old, 24, 176)
                    && rootMenuSources(old, 176, 0, 1, 5, 6, 24, 25, 171);
            Method m = actual(old); List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return false;
            int at = sites.get(0); List<Instruction> body = instructions(m);
            int scratch = firstRegister(get(body, at - 1));
            boolean injected = moveIs(get(body, at - 1), Opcode.MOVE_OBJECT_FROM16, scratch, 24)
                    && scratch >= 0 && scratch < 16 && !List.of(2, 3, 11).contains(scratch) && deadAt(old, 176, scratch)
                    && callIs(get(body, at), Opcode.INVOKE_STATIC, hook, 11, 3, 2, scratch);
            if (injected) {
                remove(m, at - 1, at + 1); anchor(m, at - 1, 176, reason);
                labelAnchors.add(new Anchor(m, at - 1, 176, reason)); vouch(m, at, List.of(11, 3, 2, scratch));
            }
            return good && injected;
        }

        /** One hook precedes the two native owned-blog finalizers, using that same callback's context. */
        boolean rootOwnedMenu(String owner, String timeline, String hook, String builder, String concrete) {
            String reason = "root owned menu hook changed", field = owner + "->a:" + timeline;
            Method old = nativeMethod(owner + "->a(Lv0h;ZZZLjava/lang/String;)V", reason);
            if (old == null) return false;
            List<Instruction> before = instructions(old);
            boolean good = !isStatic(old) && AccessFlags.PUBLIC.isSet(old.getAccessFlags()) && old.getImplementation().getRegisterCount() == 26 && before.size() == 321
                    && moveIs(get(before, 0), Opcode.MOVE_OBJECT_FROM16, 0, 20) && moveIs(get(before, 1), Opcode.MOVE_OBJECT_FROM16, 2, 21)
                    && fieldIsType(get(before, 68), Opcode.NEW_INSTANCE, concrete, 10, -1) && fieldIs(get(before, 69), Opcode.IGET_OBJECT, field, 12, 0)
                    && callIs(get(before, 70), Opcode.INVOKE_VIRTUAL, "Landroidx/fragment/app/Fragment;->requireContext()Landroid/content/Context;", 12)
                    && movesTo(get(before, 71), 12, Opcode.MOVE_RESULT_OBJECT)
                    && callIs(get(before, 72), Opcode.INVOKE_DIRECT, concrete + "-><init>(Landroid/content/Context;)V", 10, 12)
                    && movesTo(get(before, 233), 1, Opcode.CONST_STRING) && reference(before.get(233)) instanceof StringReference title && title.getString().equals("timelineBottomSheet")
                    && movesTo(get(before, 234), 8, Opcode.IF_EQZ) && target(old, 234) == 269
                    && callIs(get(before, 235), Opcode.INVOKE_VIRTUAL, builder + "->h()Lcom/tumblr/components/bottomsheet/b;", 10)
                    && callIs(get(before, 269), Opcode.INVOKE_VIRTUAL, builder + "->h()Lcom/tumblr/components/bottomsheet/b;", 10)
                    && !writtenBetween(before, 2, 233, 0) && !writtenBetween(before, 2, 233, 2) && !writtenBetween(before, 69, 233, 10)
                    && rootMenuSources(old, 233, 0, 1, 68, 69, 70, 71, 72) && rootMenuSources(old, 235, 233) && rootMenuSources(old, 269, 233);
            Method m = actual(old); List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return false;
            int at = sites.get(0); List<Instruction> body = instructions(m);
            int scratch = firstRegister(get(body, at - 3));
            boolean injected = scratch >= 0 && scratch < 16 && !List.of(0, 2, 10).contains(scratch) && deadAt(old, 233, scratch)
                    && fieldIs(get(body, at - 3), Opcode.IGET_OBJECT, field, scratch, 0)
                    && callIs(get(body, at - 2), Opcode.INVOKE_VIRTUAL, "Landroidx/fragment/app/Fragment;->requireContext()Landroid/content/Context;", scratch)
                    && movesTo(get(body, at - 1), scratch, Opcode.MOVE_RESULT_OBJECT) && callIs(get(body, at), Opcode.INVOKE_STATIC, hook, 10, 2, scratch, 0);
            List<Integer> finalizers = callSites(body, builder + "->h()Lcom/tumblr/components/bottomsheet/b;");
            injected &= finalizers.size() == 2;
            for (int finalizer : finalizers) injected &= rootMenuSources(m, finalizer, at - 3);
            if (injected) {
                remove(m, at - 3, at + 1); anchor(m, at - 3, 233, reason);
                labelAnchors.add(new Anchor(m, at - 3, 233, reason)); vouch(m, at, List.of(10, 2, scratch, 0));
            }
            return good && injected;
        }

        static boolean moveIs(Instruction i, Opcode op, int to, int from) {
            return i instanceof TwoRegisterInstruction t && i.getOpcode() == op && t.getRegisterA() == to && t.getRegisterB() == from;
        }

        /** No branch or handler may reach a menu hook before any required native input is established. */
        boolean rootMenuSources(Method method, int at, int... sources) {
            FeatureFlow graph = flow(method);
            for (int source : sources) {
                BitSet seen = new BitSet(); Deque<Integer> work = new ArrayDeque<>(List.of(0));
                while (!work.isEmpty()) {
                    int next = work.poll();
                    if (next == source || seen.get(next)) continue;
                    if (next == at) return false;
                    seen.set(next); work.addAll(graph.normal.get(next)); work.addAll(graph.handlers.get(next));
                }
            }
            return true;
        }

        /** A card or timeline object hands back its payload. The extension reads the bridges from it. */
        boolean rootCardStub(String menu, String timelineObject, String payload) {
            Method cardGetter = clean.methods.get("Ldal;->l()" + payload), timelineGetter = clean.methods.get(timelineObject + "->getData()" + payload);
            Method m = actual(menu + "->cardPayload(Ljava/lang/Object;)Ljava/lang/Object;");
            List<Instruction> b = m == null ? List.of() : instructions(m);
            return publicGetter(cardGetter, payload) & publicGetter(timelineGetter, payload) && m != null && isStatic(m) && b.size() == 14 && m.getImplementation().getRegisterCount() == 2
                    && fieldIsType(b.get(0), Opcode.INSTANCE_OF, "Lv0h;", 0, 1) && movesTo(b.get(1), 0, Opcode.IF_EQZ) && target(m, 1) == 6
                    && movesTo(b.get(2), 1, Opcode.CHECK_CAST) && "Lv0h;".equals(String.valueOf(reference(b.get(2))))
                    && callIs(b.get(3), Opcode.INVOKE_VIRTUAL, cardGetter.toString(), 1) && movesTo(b.get(4), 0, Opcode.MOVE_RESULT_OBJECT) && movesTo(b.get(5), 0, Opcode.RETURN_OBJECT)
                    && fieldIsType(b.get(6), Opcode.INSTANCE_OF, timelineObject, 0, 1) && movesTo(b.get(7), 0, Opcode.IF_EQZ) && target(m, 7) == 12
                    && movesTo(b.get(8), 1, Opcode.CHECK_CAST) && timelineObject.equals(String.valueOf(reference(b.get(8))))
                    && callIs(b.get(9), Opcode.INVOKE_VIRTUAL, timelineGetter.toString(), 1) && movesTo(b.get(10), 0, Opcode.MOVE_RESULT_OBJECT)
                    && movesTo(b.get(11), 0, Opcode.RETURN_OBJECT) && literalIs(b.get(12), Opcode.CONST_4, 0, 0) && movesTo(b.get(13), 0, Opcode.RETURN_OBJECT);
        }

        static boolean fieldIsType(Instruction i, Opcode op, String type, int value, int receiver) {
            return i != null && i.getOpcode() == op && type.equals(String.valueOf(reference(i))) && i instanceof OneRegisterInstruction a
                    && a.getRegisterA() == value && (receiver < 0 || i instanceof TwoRegisterInstruction t && t.getRegisterB() == receiver);
        }

        boolean localTimeline(String timeline, String local, String mode, String list) {
            Method items = actual(timeline + "->hushTimelineItems()" + list), apply = actual(timeline + "->hushApplyTimelineItems(" + list + ")V");
            List<Instruction> ib = items == null ? List.of() : instructions(items), ab = apply == null ? List.of() : instructions(apply);
            boolean good = implementsBridge(timeline, local) && hasField(clean, timeline, "z", list, AccessFlags.PROTECTED.getValue(), AccessFlags.STATIC.getValue())
                    && items != null && !isStatic(items) && AccessFlags.PUBLIC.isSet(items.getAccessFlags()) && ib.size() == 4 && items.getImplementation().getRegisterCount() == 3
                    && movesTo(ib.get(0), 0, Opcode.NEW_INSTANCE) && "Ljava/util/ArrayList;".equals(String.valueOf(reference(ib.get(0))))
                    && fieldIs(ib.get(1), Opcode.IGET_OBJECT, timeline + "->z:" + list, 1, 2) && callIs(ib.get(2), Opcode.INVOKE_DIRECT, "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V", 0, 1)
                    && movesTo(ib.get(3), 0, Opcode.RETURN_OBJECT) && apply != null && !isStatic(apply) && AccessFlags.PUBLIC.isSet(apply.getAccessFlags())
                    && ab.size() == 3 && apply.getImplementation().getRegisterCount() == 3 && fieldIs(ab.get(0), Opcode.SGET_OBJECT, mode + "->FROM_CACHE:" + mode, 0, -1)
                    && callIs(ab.get(1), Opcode.INVOKE_VIRTUAL, timeline + "->j6(" + mode + list + ")V", 1, 0, 2) && ab.get(2).getOpcode() == Opcode.RETURN_VOID;
            Method rebind = nativeMethod(timeline + "->j6(" + mode + list + ")V", "root local timeline bridge changed"), predicate = nativeMethod(mode + "->j()Z", "root local timeline bridge changed"),
                    render = nativeMethod(timeline + "->Z6(" + mode + list + ")V", "root local timeline bridge changed"), init = nativeMethod(mode + "-><clinit>()V", "root local timeline bridge changed");
            List<Instruction> rb = rebind == null ? List.of() : instructions(rebind), pb = predicate == null ? List.of() : instructions(predicate), xb = render == null ? List.of() : instructions(render);
            good &= rebind != null && !isStatic(rebind) && AccessFlags.PROTECTED.isSet(rebind.getAccessFlags()) && rebind.getImplementation().getRegisterCount() == 6 && rb.size() == 60
                    && callIs(rb.get(51), Opcode.INVOKE_VIRTUAL, mode + "->j()Z", 4) && movesTo(rb.get(52), 0, Opcode.MOVE_RESULT) && movesTo(rb.get(53), 0, Opcode.IF_NEZ) && ((OffsetInstruction) rb.get(53)).getCodeOffset() == 7
                    && fieldIs(rb.get(54), Opcode.IGET_OBJECT, timeline + "->z:" + list, 0, 3) && callIs(rb.get(55), Opcode.INVOKE_INTERFACE, list + "->clear()V", 0)
                    && fieldIs(rb.get(56), Opcode.IGET_OBJECT, timeline + "->z:" + list, 0, 3) && callIs(rb.get(57), Opcode.INVOKE_INTERFACE, list + "->addAll(Ljava/util/Collection;)Z", 0, 5)
                    && callIs(rb.get(58), Opcode.INVOKE_DIRECT, timeline + "->Z6(" + mode + list + ")V", 3, 4, 5) && rb.get(59).getOpcode() == Opcode.RETURN_VOID;
            good &= predicate != null && predicate.getImplementation().getRegisterCount() == 2 && pb.size() == 6
                    && fieldIs(pb.get(0), Opcode.SGET_OBJECT, mode + "->PAGINATION:" + mode, 0, -1) && pb.get(1) instanceof TwoRegisterInstruction t && t.getOpcode() == Opcode.IF_NE && t.getRegisterA() == 1 && t.getRegisterB() == 0
                    && ((OffsetInstruction) pb.get(1)).getCodeOffset() == 4 && literalIs(pb.get(2), Opcode.CONST_4, 1, 1) && movesTo(pb.get(3), 1, Opcode.RETURN)
                    && literalIs(pb.get(4), Opcode.CONST_4, 1, 0) && movesTo(pb.get(5), 1, Opcode.RETURN);
            good &= xb.size() == 46 && callSites(xb, timeline + "->a7(" + list + mode + list + list + "II)V").size() == 1 && callSites(xb, timeline + "->e6()V").size() == 1;
            for (Instruction i : xb) if (called(i) != null && !Set.of(timeline, "Ljava/util/Collection;", "Ljava/util/Queue;", "Ljava/lang/Integer;", "Lcom/google/common/collect/ImmutableList;").contains(called(i).getDefiningClass())) good = false;
            List<Instruction> eb = init == null ? List.of() : instructions(init);
            for (String name : List.of("FROM_CACHE", "PAGINATION")) {
                int count = 0;
                for (int k = 0; k + 4 < eb.size(); k++) if (eb.get(k).getOpcode() == Opcode.NEW_INSTANCE && reference(eb.get(k + 1)) instanceof StringReference s && s.getString().equals(name)
                        && isCall(eb.get(k + 3), mode, "<init>", "(" + STRING_TYPE + "I)V") && eb.get(k + 4).getOpcode() == Opcode.SPUT_OBJECT && (mode + "->" + name + ":" + mode).equals(String.valueOf(reference(eb.get(k + 4))))) count++;
                good &= count == 1;
            }
            return good;
        }

        /** The native timestamp preference keeps its answer until the optional display hook filters it. */
        void nativeTimestamps(Contract c) {
            ClassDef user = clean.classes.get(c.strings.get(1)), header = clean.classes.get(c.strings.get(4));
            List<Method> getters = new ArrayList<>();
            if (user != null) for (Method m : user.getMethods()) {
                List<Instruction> body = instructions(m);
                if (!AccessFlags.PUBLIC.isSet(m.getAccessFlags()) || !isStatic(m) || !descriptor(m).equals("()Z") || body.size() != 5) continue;
                if (!(reference(body.get(0)) instanceof StringReference s) || !s.getString().equals(c.strings.get(3))
                        || body.get(1).getOpcode() != Opcode.CONST_4 || ((NarrowLiteralInstruction) body.get(1)).getNarrowLiteral() != 0
                        || firstRegister(body.get(0)) == firstRegister(body.get(1))
                        || body.get(2).getOpcode() != Opcode.INVOKE_STATIC || !String.valueOf(reference(body.get(2))).equals(c.strings.get(2))
                        || !arguments(body.get(2)).equals(List.of(firstRegister(body.get(0)), firstRegister(body.get(1))))
                        || body.get(3).getOpcode() != Opcode.MOVE_RESULT || body.get(4).getOpcode() != Opcode.RETURN
                        || firstRegister(body.get(3)) != firstRegister(body.get(4))) continue;
                getters.add(m);
            }
            Method old = unique(getters, "the native timestamp preference getter");
            Method reader = clean.methods.get(c.strings.get(2));
            boolean readable = reader != null && reader.getImplementation() != null && isStatic(reader) && AccessFlags.PUBLIC.isSet(reader.getAccessFlags());
            if (!readable) fail("the native timestamp preference reader is absent or changed");
            boolean consumed = false;
            if (old != null && header != null) for (Method m : header.getMethods())
                if (descriptor(m).equals("()Z") && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.INVOKE_STATIC
                        && old.toString().equals(String.valueOf(reference(i))))) consumed = true;
            if (!consumed) fail("the post header has no native timestamp preference consumer");
            boolean found = false;
            if (old != null && readable && consumed) {
                int answer = firstRegister(instructions(old).get(4));
                found = hookAt(old, actual(old), 4, c.strings.get(0), List.of(answer), answer, List.of(answer));
            }
            Method setter = clean.methods.get(c.strings.get(5)), after = patched.methods.get(c.strings.get(5));
            if (setter == null || after == null || !normalized(setter, null).equals(normalized(after, null))) {
                fail("the native timestamp setter changed"); found = false;
            }
            capability(c.callee, found);
        }

        /** The getter of model [type] that its Moshi adapter's toJson calls right after writing [key], or null. */
        MethodReference adapterGetter(String type, String key) {
            ClassDef adapter = clean.classes.get(type.substring(0, type.length() - 1) + "JsonAdapter;");
            List<Method> writers = new ArrayList<>();
            if (adapter != null) for (Method m : adapter.getMethods()) if (m.getName().equals("toJson") && m.getParameterTypes().size() == 2
                    && m.getReturnType().equals("V") && m.getImplementation() != null) writers.add(m);
            if (writers.size() != 1) { fail(type + " has no single Moshi adapter toJson"); return null; }
            List<Instruction> body = instructions(writers.get(0));
            int at = firstIndex(body, 0, i -> reference(i) instanceof StringReference s && s.getString().equals(key));
            int call = firstIndex(body, at < 0 ? -1 : at + 1, i -> i.getOpcode() == Opcode.INVOKE_VIRTUAL && called(i).getDefiningClass().equals(type));
            int nextKey = firstIndex(body, at < 0 ? -1 : at + 1, i -> reference(i) instanceof StringReference);
            if (call < 0 || nextKey >= 0 && call >= nextKey) { fail(type + "'s adapter calls no getter after \"" + key + "\""); return null; }
            return called(body.get(call));
        }

        /** TimelineFilter.carouselItems, written to answer a carousel's items through the getter its adapter writes under the key. */
        void timelineCarousel(Contract c) {
            String carousel = c.strings.get(1);
            MethodReference getter = adapterGetter(carousel, c.strings.get(2));
            boolean found = false;
            if (getter != null && !descriptor(getter).equals("()Ljava/util/List;")) fail(getter + " isn't a getter of a List");
            else if (getter != null) {
                Method stub = actual(c.strings.get(0));
                if (stub != null) {
                    List<Instruction> body = instructions(stub);
                    int item = stub.getParameterTypes().size() == 1 ? parameter(stub, 0) : -1;
                    found = isStatic(stub) && body.size() == 4 && body.get(0).getOpcode() == Opcode.CHECK_CAST && firstRegister(body.get(0)) == item
                            && String.valueOf(reference(body.get(0))).equals(carousel) && body.get(1).getOpcode() == Opcode.INVOKE_VIRTUAL
                            && String.valueOf(reference(body.get(1))).equals(getter.toString()) && arguments(body.get(1)).equals(List.of(item))
                            && body.get(2).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(3).getOpcode() == Opcode.RETURN_OBJECT
                            && firstRegister(body.get(3)) == firstRegister(body.get(2));
                    if (!found) fail(stub + " doesn't answer a carousel's items through " + getter);
                }
            }
            capability(c.callee, found);
        }

        /** Each model implements its extension interface, every method of it handing back the getter its adapter writes under its key. */
        void postBridge(Contract c) {
            boolean found = true;
            for (String spec : c.strings) found &= bridge(spec);
            capability(c.callee, found);
        }

        /**
         * Hide reblogs of your posts: the post and blog bridges, as {@link #bridge} reads them, and
         * UserInfo handing back the private final blog list its fresh user/info constructor fills
         * straight from getBlogs(), the only write to it.
         */
        void reblogSources(Contract c) {
            String user = c.strings.get(2), face = c.strings.get(3), field = c.strings.get(4);
            String reason = "account blog list bridge changed", list = field.substring(field.lastIndexOf(':') + 1);
            String name = field.substring(field.indexOf("->") + 2, field.lastIndexOf(':'));
            preserveClass(user);
            preserveClass(c.strings.get(1).substring(0, c.strings.get(1).indexOf('>')));
            boolean found = bridge(c.strings.get(0)) & bridge(c.strings.get(1));
            boolean account = field.startsWith(user + "->") && immutableBridge(user, face, "hushAccountBlogs", list, name, Opcode.IGET_OBJECT);
            Method fresh = nativeMethod(user + "-><init>(Lcom/tumblr/rumblr/response/UserInfoResponse;)V", reason);
            if (fresh == null) account = false;
            else {
                List<Instruction> b = instructions(fresh);
                int read = firstIndex(b, 0, i -> isCall(i, "Lcom/tumblr/rumblr/model/UserInfo;", "getBlogs", "()" + list));
                int writes = 0;
                for (Method m : clean.classes.get(user).getMethods()) for (Instruction i : instructions(m))
                    if (i.getOpcode() == Opcode.IPUT_OBJECT && String.valueOf(reference(i)).equals(field)) writes++;
                account &= read >= 0 && writes == 1 && get(b, read + 1) != null && b.get(read + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && fieldIs(get(b, read + 2), Opcode.IPUT_OBJECT, field, firstRegister(b.get(read + 1)), parameter(fresh, -1));
            }
            if (!account) fail(reason);
            capability(c.callee, found && account);
        }

        /** One `model>interface>method:key,method:key` bridge. */
        boolean bridge(String spec) {
            String[] parts = spec.split(">", -1);
            if (parts.length != 3) { fail("malformed bridge " + spec); return false; }
            String type = parts[0], face = parts[1];
            ClassDef model = patched.classes.get(type), bridge = patched.classes.get(face);
            if (model == null || clean.classes.get(type) == null || bridge == null || !AccessFlags.INTERFACE.isSet(bridge.getAccessFlags())
                    || !model.getInterfaces().contains(face)) { fail(type + " doesn't implement " + face); return false; }
            Map<String, String> keys = new LinkedHashMap<>();
            for (String pair : parts[2].split(",")) { String[] named = pair.split(":", 2); keys.put(named[0], named.length == 2 ? named[1] : ""); }
            boolean ok = true;
            int declared = 0;
            for (Method m : bridge.getMethods()) {
                if (!AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) continue;
                declared++;
                String key = keys.get(m.getName());
                if (key == null || !m.getParameterTypes().isEmpty()) { fail(face + " declares " + m.getName() + ", which its rule gives no key"); ok = false; continue; }
                MethodReference getter = adapterGetter(type, key);
                if (getter == null) { ok = false; continue; }
                ok &= directBridge(type, m, getter);
            }
            if (declared != keys.size()) { fail(face + " declares " + declared + " methods, its rule names " + keys.size()); ok = false; }
            return ok;
        }

        boolean publicGetter(MethodReference getter, String result) {
            Method own = getter == null ? null : clean.methods.get(getter.toString());
            if (own == null || isStatic(own) || !AccessFlags.PUBLIC.isSet(own.getAccessFlags()) || OBJECT_METHODS.contains(getter.getName())
                    || !descriptor(getter).equals("()" + result)) { fail(getter + " isn't a public getter of " + result); return false; }
            return true;
        }

        /** The getter may return a Tumblr model the interface hands back as a supertype, an object. */
        boolean directBridge(String type, Method face, MethodReference getter) {
            if (!publicGetter(getter, getter == null ? face.getReturnType() : getter.getReturnType())) return false;
            if (!assignable(getter.getReturnType(), face.getReturnType())) { fail(getter + " isn't a getter of " + face.getReturnType()); return false; }
            String added = type + "->" + face.getName() + "()" + face.getReturnType();
            Method call = clean.methods.containsKey(added) ? null : actual(added);
            List<Instruction> body = call == null ? List.of() : instructions(call);
            boolean object = face.getReturnType().startsWith("L") || face.getReturnType().startsWith("[");
            if (call == null || isStatic(call) || !AccessFlags.PUBLIC.isSet(call.getAccessFlags()) || body.size() != 3
                    || body.get(0).getOpcode() != Opcode.INVOKE_VIRTUAL
                    || !String.valueOf(reference(body.get(0))).equals(getter.toString()) || !arguments(body.get(0)).equals(List.of(parameter(call, -1)))
                    || body.get(1).getOpcode() != (object ? Opcode.MOVE_RESULT_OBJECT : Opcode.MOVE_RESULT)
                    || body.get(2).getOpcode() != (object ? Opcode.RETURN_OBJECT : Opcode.RETURN)
                    || firstRegister(body.get(2)) != firstRegister(body.get(1))) { fail(added + " doesn't hand back " + getter); return false; }
            return true;
        }

        /** A kept native interface gets one default bridge to its covariant object getter. */
        boolean defaultObjectBridge(String spec) {
            String[] parts = spec.split(">", 4);
            if (parts.length != 4) { fail("malformed default bridge " + spec); return false; }
            String owner = parts[0], extension = parts[1], name = parts[2];
            ClassDef old = clean.classes.get(owner), host = patched.classes.get(owner), face = patched.classes.get(extension);
            Method getter = clean.methods.get(parts[3]);
            if (old == null || host == null || face == null || !AccessFlags.INTERFACE.isSet(old.getAccessFlags())
                    || !AccessFlags.INTERFACE.isSet(host.getAccessFlags()) || !AccessFlags.INTERFACE.isSet(face.getAccessFlags())
                    || !host.getInterfaces().contains(extension) || getter == null || !getter.getDefiningClass().equals(owner)
                    || !publicGetter(getter, getter.getReturnType())) { fail(owner + " doesn't extend its image-description bridge"); return false; }
            List<Method> declarations = new ArrayList<>();
            for (Method m : face.getMethods()) if (AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) declarations.add(m);
            if (declarations.size() != 1 || !declarations.get(0).getName().equals(name) || !declarations.get(0).getParameterTypes().isEmpty()
                    || !assignable(getter.getReturnType(), declarations.get(0).getReturnType())) { fail(extension + " has no single covariant image-description method"); return false; }
            Method declaration = declarations.get(0);
            String added = owner + "->" + name + "()" + declaration.getReturnType();
            Method m = clean.methods.containsKey(added) ? null : actual(added);
            List<Instruction> body = m == null ? List.of() : instructions(m);
            boolean found = m != null && !isStatic(m) && !AccessFlags.ABSTRACT.isSet(m.getAccessFlags()) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                    && body.size() == 3 && body.get(0).getOpcode() == Opcode.INVOKE_INTERFACE
                    && String.valueOf(reference(body.get(0))).equals(getter.toString()) && arguments(body.get(0)).equals(List.of(parameter(m, -1)))
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(2).getOpcode() == Opcode.RETURN_OBJECT
                    && firstRegister(body.get(1)) == firstRegister(body.get(2));
            if (!found) fail(added + " doesn't hand back its native image container getter");
            return found;
        }

        boolean captionCleanupTry(Method m, int index, int start, int end, int handler) {
            if (m == null || m.getImplementation().getTryBlocks().size() <= index) return false;
            Layout layout = new Layout(m.getImplementation());
            TryBlock<? extends ExceptionHandler> block = m.getImplementation().getTryBlocks().get(index);
            return block.getStartCodeAddress() == layout.addresses.get(start)
                    && block.getCodeUnitCount() == layout.addresses.get(end) - layout.addresses.get(start)
                    && block.getExceptionHandlers().size() == 1 && block.getExceptionHandlers().get(0).getExceptionType() == null
                    && block.getExceptionHandlers().get(0).getHandlerCodeAddress() == layout.addresses.get(handler);
        }

        /** A captured map and every copy may only serve the known put and balanced monitor cleanup. */
        boolean captionMapDoesNotEscape(Method bind, int capture, int mapRegister) {
            record State(int at, BitSet aliases) {}
            FeatureFlow graph = flow(bind); List<Instruction> body = instructions(bind);
            BitSet captured = new BitSet(); captured.set(mapRegister);
            Deque<State> work = new ArrayDeque<>(); Set<State> visited = new HashSet<>();
            work.add(new State(capture + 1, captured));
            while (!work.isEmpty()) {
                State state = work.poll(); if (!visited.add(state) || state.aliases().isEmpty()) continue;
                int at = state.at(); Instruction instruction = body.get(at); BitSet after = (BitSet) state.aliases().clone();
                boolean copy = instruction instanceof TwoRegisterInstruction
                        && Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16).contains(instruction.getOpcode());
                boolean uses = valueReads(instruction).stream().anyMatch(read -> state.aliases().get(read[0]))
                        || instruction.getOpcode().name.startsWith("invoke") && arguments(instruction).stream().anyMatch(state.aliases()::get);
                if (copy) {
                    TwoRegisterInstruction move = (TwoRegisterInstruction) instruction;
                    after.set(move.getRegisterA(), state.aliases().get(move.getRegisterB()));
                } else {
                    boolean allowed = at == capture + 1 && instruction.getOpcode() == Opcode.MONITOR_ENTER
                            || at == capture + 4 && instruction.getOpcode() == Opcode.INVOKE_INTERFACE
                            || instruction.getOpcode() == Opcode.MONITOR_EXIT;
                    if (uses && !allowed) return false;
                    if (instruction.getOpcode().setsRegister()) {
                        int destination = firstRegister(instruction); after.clear(destination);
                        if (instruction.getOpcode().setsWideRegister()) after.clear(destination + 1);
                    }
                }
                for (int next : graph.normal.get(at)) work.add(new State(next, after));
                // A throwing write has not produced its answer on its handler edge.
                for (int next : graph.handlers.get(at)) work.add(new State(next, state.aliases()));
            }
            return true;
        }

        /** Only the recorded, freshly created caption may be removed while its family is off. */
        boolean imageCaptionCleanup(Contract c) {
            String hook = c.strings.get(5), owner = hook.substring(0, hook.indexOf("->"));
            String view = "Landroid/view/View;", group = "Landroid/view/ViewGroup;", text = "Landroid/widget/TextView;",
                    map = "Ljava/util/Map;", weak = "Ljava/lang/ref/WeakReference;", object = "Ljava/lang/Object;";
            String captions = owner + "->CAPTIONS:" + map, clearKey = owner + "->clear(" + view + ")V";
            String[] row = c.strings.get(9).split(">", 4), container = c.strings.get(8).split(">", 4);
            if (row.length != 4 || container.length != 4) return false;
            Method gallery = actual(hook), clear = actual(clearKey), init = actual(owner + "-><clinit>()V"),
                    bind = actual(owner + "->bind(" + object + object + "Z)V");
            List<Instruction> g = gallery == null ? List.of() : instructions(gallery), b = clear == null ? List.of() : instructions(clear),
                    in = init == null ? List.of() : instructions(init), registration = bind == null ? List.of() : instructions(bind);
            int fields = AccessFlags.PRIVATE.getValue() | AccessFlags.STATIC.getValue() | AccessFlags.FINAL.getValue();
            boolean good = hasField(patched, owner, "CAPTIONS", map, fields, AccessFlags.PUBLIC.getValue() | AccessFlags.PROTECTED.getValue())
                    // The layout D8 writes under Morphe plugin 2.2.0: each null or type check is one if-eqz to the
                    // return (the older D8 wrote if-nez plus a goto), and a throw in the loop reaches HookStatus.
                    && gallery != null && isStatic(gallery) && gallery.getImplementation().getRegisterCount() == 5 && g.size() == 24
                    && fieldIs(g.get(0), Opcode.INSTANCE_OF, row[1], 0, 4) && movesTo(g.get(1), 0, Opcode.IF_EQZ) && target(gallery, 1) == 18
                    && fieldIs(g.get(2), Opcode.CHECK_CAST, row[1], 4, -1)
                    && callIs(g.get(3), Opcode.INVOKE_INTERFACE, row[1] + "->" + row[2] + "()[" + object, 4)
                    && movesTo(g.get(4), 4, Opcode.MOVE_RESULT_OBJECT) && movesTo(g.get(5), 4, Opcode.IF_EQZ) && target(gallery, 5) == 18
                    && movePair(g.get(6), Opcode.ARRAY_LENGTH, 0, 4)
                    && literalIs(g.get(7), Opcode.CONST_4, 1, 0) && movePair(g.get(8), Opcode.IF_GE, 1, 0) && target(gallery, 8) == 18
                    && threeRegisters(g.get(9), Opcode.AGET_OBJECT, 2, 4, 1) && fieldIs(g.get(10), Opcode.INSTANCE_OF, container[1], 3, 2)
                    && movesTo(g.get(11), 3, Opcode.IF_EQZ) && target(gallery, 11) == 16 && fieldIs(g.get(12), Opcode.CHECK_CAST, container[1], 2, -1)
                    && callIs(g.get(13), Opcode.INVOKE_INTERFACE, container[1] + "->" + container[2] + "()" + view, 2)
                    && movesTo(g.get(14), 2, Opcode.MOVE_RESULT_OBJECT) && callIs(g.get(15), Opcode.INVOKE_STATIC, clearKey, 2)
                    && movePair(g.get(16), Opcode.ADD_INT_LIT8, 1, 1) && ((NarrowLiteralInstruction) g.get(16)).getNarrowLiteral() == 1
                    && g.get(17).getOpcode() == Opcode.GOTO && target(gallery, 17) == 8 && g.get(18).getOpcode() == Opcode.RETURN_VOID
                    && movesTo(g.get(19), 4, Opcode.MOVE_EXCEPTION) && "Visible image descriptions".equals(literal(g.get(20))) && firstRegister(g.get(20)) == 0
                    && "gallery caption cleanup".equals(literal(g.get(21))) && firstRegister(g.get(21)) == 1
                    && callIs(g.get(22), Opcode.INVOKE_STATIC, "Lapp/hushtumblr/extension/shared/diagnostics/HookStatus;->threw(" + STRING_TYPE + STRING_TYPE + "Ljava/lang/Throwable;)V", 0, 1, 4)
                    && g.get(23).getOpcode() == Opcode.RETURN_VOID && gallery.getImplementation().getTryBlocks().size() == 1
                    && captionCleanupTry(gallery, 0, 0, 16, 19);
            // D8's synchronized-block layout: the handler (move-exception, goto) jumps back to one shared
            // monitor-exit and rethrow, and that tail sits inside its own catch-all as javac requires.
            good &= clear != null && isStatic(clear) && AccessFlags.PRIVATE.isSet(clear.getAccessFlags())
                    && clear.getImplementation().getRegisterCount() == 2 && b.size() == 27
                    && movesTo(b.get(0), 1, Opcode.IF_EQZ) && target(clear, 0) == 22
                    && fieldIs(b.get(1), Opcode.SGET_OBJECT, captions, 0, -1) && movesTo(b.get(2), 0, Opcode.MONITOR_ENTER)
                    && callIs(b.get(3), Opcode.INVOKE_INTERFACE, map + "->remove(" + object + ")" + object, 0, 1)
                    && movesTo(b.get(4), 1, Opcode.MOVE_RESULT_OBJECT) && fieldIs(b.get(5), Opcode.CHECK_CAST, weak, 1, -1)
                    && movesTo(b.get(6), 0, Opcode.MONITOR_EXIT) && movesTo(b.get(7), 1, Opcode.IF_NEZ) && target(clear, 7) == 10
                    && literalIs(b.get(8), Opcode.CONST_4, 1, 0) && b.get(9).getOpcode() == Opcode.GOTO && target(clear, 9) == 13
                    && callIs(b.get(10), Opcode.INVOKE_VIRTUAL, "Ljava/lang/ref/Reference;->get()" + object, 1)
                    && movesTo(b.get(11), 1, Opcode.MOVE_RESULT_OBJECT) && fieldIs(b.get(12), Opcode.CHECK_CAST, text, 1, -1)
                    && movesTo(b.get(13), 1, Opcode.IF_EQZ) && target(clear, 13) == 22
                    && callIs(b.get(14), Opcode.INVOKE_VIRTUAL, view + "->getParent()Landroid/view/ViewParent;", 1) && movesTo(b.get(15), 0, Opcode.MOVE_RESULT_OBJECT)
                    && fieldIs(b.get(16), Opcode.INSTANCE_OF, group, 0, 0) && movesTo(b.get(17), 0, Opcode.IF_EQZ) && target(clear, 17) == 22
                    && callIs(b.get(18), Opcode.INVOKE_VIRTUAL, view + "->getParent()Landroid/view/ViewParent;", 1) && movesTo(b.get(19), 0, Opcode.MOVE_RESULT_OBJECT)
                    && fieldIs(b.get(20), Opcode.CHECK_CAST, group, 0, -1) && callIs(b.get(21), Opcode.INVOKE_VIRTUAL, group + "->removeView(" + view + ")V", 0, 1)
                    && b.get(22).getOpcode() == Opcode.RETURN_VOID && movesTo(b.get(23), 0, Opcode.MONITOR_EXIT) && movesTo(b.get(24), 1, Opcode.THROW)
                    && movesTo(b.get(25), 1, Opcode.MOVE_EXCEPTION) && b.get(26).getOpcode() == Opcode.GOTO && target(clear, 26) == 23
                    && clear.getImplementation().getTryBlocks().size() == 2 && captionCleanupTry(clear, 0, 3, 7, 25) && captionCleanupTry(clear, 1, 23, 24, 25);
            good &= init != null && isStatic(init) && in.size() == 4 && fieldIs(in.get(0), Opcode.NEW_INSTANCE, "Ljava/util/WeakHashMap;", 0, -1)
                    && callIs(in.get(1), Opcode.INVOKE_DIRECT, "Ljava/util/WeakHashMap;-><init>()V", 0)
                    && fieldIs(in.get(2), Opcode.SPUT_OBJECT, captions, 0, -1) && in.get(3).getOpcode() == Opcode.RETURN_VOID && init.getImplementation().getTryBlocks().isEmpty();

            // The map cannot escape or accept another writer. Its only value is a weak reference
            // to the TextView this binder just created, never the native image frame passed in.
            List<Integer> mapReads = new ArrayList<>(), constructors = new ArrayList<>();
            for (int k = 0; k < registration.size(); k++) {
                if (captions.equals(String.valueOf(reference(registration.get(k))))) mapReads.add(k);
                if (isCall(registration.get(k), text, "<init>", "(Landroid/content/Context;)V")) constructors.add(k);
            }
            boolean recorded = bind != null && isStatic(bind) && AccessFlags.PRIVATE.isSet(bind.getAccessFlags()) && mapReads.size() == 1 && constructors.size() == 1;
            int capture = mapReads.isEmpty() ? -1 : mapReads.get(0), constructor = constructors.isEmpty() ? -1 : constructors.get(0);
            if (recorded && capture + 5 < registration.size() && constructor >= 3 && constructor < capture) {
                Instruction create = registration.get(constructor - 3), reference = registration.get(capture + 2);
                int caption = firstRegister(create), mapRegister = firstRegister(registration.get(capture)), weakRegister = firstRegister(reference);
                int frame = parameter(bind, 0);
                recorded = new HashSet<>(List.of(mapRegister, weakRegister, frame, caption)).size() == 4
                        && fieldIs(create, Opcode.NEW_INSTANCE, text, caption, -1)
                        && callIs(registration.get(constructor - 2), Opcode.INVOKE_VIRTUAL, view + "->getContext()Landroid/content/Context;", frame)
                        && registration.get(constructor - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && callIs(registration.get(constructor), Opcode.INVOKE_DIRECT, text + "-><init>(Landroid/content/Context;)V", caption, firstRegister(registration.get(constructor - 1)))
                        && !writtenBetween(registration, constructor - 2, capture + 5, caption)
                        && registration.get(capture).getOpcode() == Opcode.SGET_OBJECT && movesTo(registration.get(capture + 1), mapRegister, Opcode.MONITOR_ENTER)
                        && fieldIs(reference, Opcode.NEW_INSTANCE, weak, weakRegister, -1)
                        && callIs(registration.get(capture + 3), Opcode.INVOKE_DIRECT, weak + "-><init>(" + object + ")V", weakRegister, caption)
                        && callIs(registration.get(capture + 4), Opcode.INVOKE_INTERFACE, map + "->put(" + object + object + ")" + object, mapRegister, frame, weakRegister)
                        && movesTo(registration.get(capture + 5), mapRegister, Opcode.MONITOR_EXIT)
                        && captionMapDoesNotEscape(bind, capture, mapRegister);
                // Every route to the map capture, including handlers, must construct this caption first.
                FeatureFlow graph = flow(bind); BitSet visited = new BitSet(); Deque<Integer> work = new ArrayDeque<>(); work.add(0);
                while (!work.isEmpty()) {
                    int at = work.poll(); if (at == constructor || visited.get(at)) continue;
                    visited.set(at); if (at == capture) recorded = false;
                    work.addAll(graph.normal.get(at)); work.addAll(graph.handlers.get(at));
                }
                recorded &= graph.reachable(0, true).get(capture + 4);
            } else recorded = false;
            int fieldUses = 0;
            for (Method method : patched.methods.values()) for (Instruction instruction : instructions(method))
                if (captions.equals(String.valueOf(reference(instruction)))) {
                    fieldUses++;
                    if (method != gallery && method != clear && method != init && method != bind) good = false;
                }
            return good && recorded && fieldUses == 3;
        }

        /** Captions follow native photo binds and the gallery's clear-before-bind lifecycle. */
        void imageDescriptions(Contract c) {
            Method single = clean.methods.get(c.strings.get(1));
            boolean photo = false;
            if (single == null || single.getImplementation() == null) fail("the native photo binder is absent");
            else {
                boolean imageField = false;
                for (Field f : clean.classes.get(single.getDefiningClass()).getFields())
                    if (f.toString().equals(c.strings.get(2)) && !AccessFlags.STATIC.isSet(f.getAccessFlags())) imageField = true;
                Method m = actual(single);
                List<Integer> sites = calls(m, c.strings.get(0), 1);
                List<Instruction> body = m == null ? List.of() : instructions(m);
                photo = imageField && m != null && !isStatic(single) && parameter(single, -1) == 1 && sites.equals(List.of(1)) && body.size() >= 2
                        && body.get(0).getOpcode() == Opcode.IGET_OBJECT && body.get(0) instanceof TwoRegisterInstruction read
                        && read.getRegisterA() == 0 && read.getRegisterB() == parameter(single, -1)
                        && String.valueOf(reference(body.get(0))).equals(c.strings.get(2))
                        && arguments(body.get(1)).equals(List.of(parameter(single, 0), 0));
                if (photo) { remove(m, 0, 2); vouch(m, 1, List.of(0)); }
                else fail("the photo caption hook doesn't take the current image from its native binder field");
            }
            Method gallery = clean.methods.get(c.strings.get(4)), clear = clean.methods.get(c.strings.get(6));
            boolean galleryBound = false;
            if (gallery == null || clear == null) fail("the native gallery bind lifecycle is absent");
            else {
                galleryBound = hookAt(gallery, actual(gallery), 0, c.strings.get(3),
                        List.of(parameter(gallery, 1), parameter(gallery, 2)), -1, List.of());
                boolean cleanup = imageCaptionCleanup(c);
                if (!cleanup) fail("gallery caption cleanup ownership changed");
                boolean controlled = featureControls;
                featureControls = controlled && !cleanup;
                galleryBound &= hookAt(clear, actual(clear), 0, c.strings.get(5), List.of(parameter(clear, 5)), -1, List.of());
                featureControls = controlled;
                galleryBound &= cleanup;
            }
            boolean model = bridge(c.strings.get(7));
            boolean container = defaultObjectBridge(c.strings.get(8)), row = defaultObjectBridge(c.strings.get(9));
            capability("photoAltTextCaptions", photo && model && container);
            capability("galleryAltTextCaptions", galleryBound && model && container && row);
        }

        /** A nullable two-getter header icon path, and the current account's followed/editable getters. */
        void paidPostBridge(Contract c) {
            String type = c.strings.get(0), face = c.strings.get(1);
            ClassDef model = patched.classes.get(type), bridge = patched.classes.get(face);
            if (model == null || clean.classes.get(type) == null || bridge == null || !AccessFlags.INTERFACE.isSet(bridge.getAccessFlags())
                    || !model.getInterfaces().contains(face)) { fail(type + " doesn't implement " + face); capability(c.callee, false); return; }
            Map<String, Method> methods = new LinkedHashMap<>();
            for (Method m : bridge.getMethods()) if (AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) methods.put(m.getName(), m);
            String[] path = c.strings.get(2).split(":", -1);
            boolean ok = methods.size() == 4 && path.length == 3;
            if (!ok) { fail(face + " doesn't declare the four paid-post bridge methods"); capability(c.callee, false); return; }
            Set<String> named = new HashSet<>(List.of(path[0]));
            for (String spec : c.strings.subList(3, 5)) {
                String[] pair = spec.split(":", -1);
                Method m = pair.length == 2 ? methods.get(pair[0]) : null;
                if (m == null || !named.add(pair[0]) || !descriptor(m).equals("()Z")) { fail("invalid paid-post account getter " + spec); ok = false; continue; }
                ok &= directBridge(type, m, adapterGetter(type, pair[1]));
            }
            String knownName = c.strings.get(5);
            Method knownDeclaration = methods.get(knownName), known = actual(type + "->" + knownName + "()Z");
            List<Instruction> knownBody = known == null ? List.of() : instructions(known);
            boolean presence = knownDeclaration != null && descriptor(knownDeclaration).equals("()Z") && known != null && !isStatic(known)
                    && AccessFlags.PUBLIC.isSet(known.getAccessFlags()) && knownBody.size() == 2
                    && fieldIs(knownBody.get(0), Opcode.IGET_BOOLEAN, type + "->hushPaidContextKnown:Z", 0, parameter(known, -1))
                    && movesTo(knownBody.get(1), 0, Opcode.RETURN)
                    && hasField(patched, type, "hushPaidContextKnown", "Z", AccessFlags.PRIVATE.getValue(), AccessFlags.STATIC.getValue())
                    && actual(type + "->hushSetJsonPresence(II)V") != null;
            if (!presence) { fail("paid-post ownership presence bridge changed"); ok = false; }
            Method m = methods.get(path[0]);
            if (m == null || !descriptor(m).equals("()" + STRING_TYPE)) { fail("invalid paid-post icon method " + path[0]); ok = false; }
            MethodReference header = adapterGetter(type, path[1]);
            MethodReference icon = header == null ? null : adapterGetter(header.getReturnType(), path[2]);
            if (header == null || !publicGetter(header, header.getReturnType()) || !publicGetter(icon, STRING_TYPE)) ok = false;
            String added = type + "->" + path[0] + "()" + STRING_TYPE;
            Method call = clean.methods.containsKey(added) ? null : actual(added);
            List<Instruction> body = call == null ? List.of() : instructions(call);
            boolean shaped = header != null && icon != null && call != null && !isStatic(call)
                    && AccessFlags.PUBLIC.isSet(call.getAccessFlags()) && body.size() == 8;
            if (shaped) {
                int held = firstRegister(body.get(1));
                shaped = body.get(0).getOpcode() == Opcode.INVOKE_VIRTUAL && String.valueOf(reference(body.get(0))).equals(header.toString())
                        && arguments(body.get(0)).equals(List.of(parameter(call, -1))) && body.get(1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == held && target(call, 2) == 6
                        && body.get(3).getOpcode() == Opcode.INVOKE_VIRTUAL && String.valueOf(reference(body.get(3))).equals(icon.toString())
                        && arguments(body.get(3)).equals(List.of(held)) && movesTo(body.get(4), held, Opcode.MOVE_RESULT_OBJECT)
                        && movesTo(body.get(5), held, Opcode.RETURN_OBJECT) && movesTo(body.get(6), held, Opcode.CONST_4)
                        && ((NarrowLiteralInstruction) body.get(6)).getNarrowLiteral() == 0 && movesTo(body.get(7), held, Opcode.RETURN_OBJECT);
            }
            if (!shaped) { fail(added + " doesn't return its structured header icon with a null fallback"); ok = false; }
            capability(c.callee, ok);
        }

        /** The in-app activity page only, with a default type-name bridge on its model interface. */
        void activityNotifications(Contract c) {
            Method old = clean.methods.get(c.strings.get(1));
            boolean found = old != null && hookAt(old, actual(old), 0, c.strings.get(0), List.of(parameter(old, 0)),
                    parameter(old, 0), List.of());
            if (old == null) fail(c.strings.get(1) + " is absent from the clean target");
            String type = c.strings.get(2), face = c.strings.get(3), name = c.strings.get(4);
            ClassDef model = patched.classes.get(type), bridge = patched.classes.get(face), original = clean.classes.get(type);
            Method getter = clean.methods.get(c.strings.get(5));
            ClassDef enumType = getter == null ? null : clean.classes.get(getter.getReturnType());
            boolean declares = model != null && original != null && AccessFlags.INTERFACE.isSet(original.getAccessFlags())
                    && model.getInterfaces().contains(face) && bridge != null && AccessFlags.INTERFACE.isSet(bridge.getAccessFlags());
            int abstractCount = 0;
            if (bridge != null) for (Method m : bridge.getMethods()) if (AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) {
                abstractCount++;
                declares &= m.getName().equals(name) && descriptor(m).equals("()" + STRING_TYPE);
            }
            declares &= abstractCount == 1 && getter != null && getter.getDefiningClass().equals(type)
                    && getter.getName().equals("getType") && getter.getParameterTypes().isEmpty()
                    && AccessFlags.PUBLIC.isSet(getter.getAccessFlags()) && !isStatic(getter)
                    && enumType != null && "Ljava/lang/Enum;".equals(enumType.getSuperclass());
            if (!declares) { fail(type + " doesn't extend the activity-notification type bridge"); found = false; }
            String added = type + "->" + name + "()" + STRING_TYPE;
            Method call = clean.methods.containsKey(added) ? null : actual(added);
            List<Instruction> body = call == null ? List.of() : instructions(call);
            boolean shaped = getter != null && call != null && !isStatic(call) && AccessFlags.PUBLIC.isSet(call.getAccessFlags())
                    && !AccessFlags.ABSTRACT.isSet(call.getAccessFlags()) && body.size() == 8;
            if (shaped) {
                int held = firstRegister(body.get(1));
                shaped = body.get(0).getOpcode() == Opcode.INVOKE_INTERFACE && String.valueOf(reference(body.get(0))).equals(getter.toString())
                        && arguments(body.get(0)).equals(List.of(parameter(call, -1))) && body.get(1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == held && target(call, 2) == 6
                        && body.get(3).getOpcode() == Opcode.INVOKE_VIRTUAL
                        && String.valueOf(reference(body.get(3))).equals("Ljava/lang/Enum;->name()Ljava/lang/String;")
                        && arguments(body.get(3)).equals(List.of(held)) && movesTo(body.get(4), held, Opcode.MOVE_RESULT_OBJECT)
                        && movesTo(body.get(5), held, Opcode.RETURN_OBJECT) && movesTo(body.get(6), held, Opcode.CONST_4)
                        && ((NarrowLiteralInstruction) body.get(6)).getNarrowLiteral() == 0 && movesTo(body.get(7), held, Opcode.RETURN_OBJECT);
            }
            if (!shaped) { fail(added + " doesn't return its activity type name with a null fallback"); found = false; }
            ClassDef push = clean.classes.get(c.strings.get(6));
            if (push == null) { fail("the excluded push response is absent: " + c.strings.get(6)); found = false; }
            else for (Method before : push.getMethods()) {
                Method after = patched.methods.get(before.toString());
                if (after == null || !normalized(before, null).equals(normalized(after, null))) {
                    fail(before + " changed on the excluded push-notification path"); found = false;
                }
            }
            capability(c.callee, found && declares);
        }

        /**
         * The activity screen's state asking about its empty list, then about the link to the next
         * page, right after its one isEmpty() lands. By then the link is stored, and all that's left
         * to read of it is whether it's there and how long it is.
         */
        void activityPaging(Contract c) {
            Method text = unique(clean.holding(c.strings.get(2)), "the activity screen's state");
            Method state = null;
            if (text != null) {
                List<Method> made = new ArrayList<>();
                for (Method m : clean.classes.get(text.getDefiningClass()).getMethods())
                    if (m.getName().equals("<init>") && !AccessFlags.SYNTHETIC.isSet(m.getAccessFlags())) made.add(m);
                state = unique(made, "the activity state's constructor");
            }
            boolean found = false;
            if (state != null) {
                List<Instruction> was = instructions(state);
                List<Integer> links = new ArrayList<>(), asks = new ArrayList<>();
                for (int k = 0; k < state.getParameterTypes().size(); k++) if (state.getParameterTypes().get(k).toString().equals(STRING_TYPE)) links.add(parameter(state, k));
                for (int at = 0; at < was.size(); at++) {
                    MethodReference to = called(was.get(at));
                    if (to != null && to.getName().equals("isEmpty") && descriptor(to).equals("()Z")) asks.add(at);
                }
                int next = links.size() == 1 ? links.get(0) : -1, at = asks.size() == 1 ? asks.get(0) + 2 : -1;
                Instruction answer = at < 0 ? null : get(was, at - 1);
                boolean shaped = next >= 0 && answer != null && answer.getOpcode() == Opcode.MOVE_RESULT && firstRegister(answer) != next;
                for (int k = Math.max(at, 0); shaped && k < was.size(); k++) {
                    MethodReference to = called(was.get(k));
                    shaped = !usesRegister(was.get(k), next) || was.get(k).getOpcode() == Opcode.IF_EQZ || to != null && to.getName().equals("length");
                }
                if (!shaped) fail("the activity state doesn't check its list once and then only that it has a next link in " + state);
                else {
                    int empty = firstRegister(answer);
                    Method now = actual(state);
                    // The later call comes out first, so the earlier one's place still counts from the clean code.
                    boolean linked = hookAt(state, now, at, c.strings.get(1), List.of(next), next, List.of(next));
                    found = hookAt(state, now, at, c.strings.get(0), List.of(empty, next), empty, List.of(empty, next)) && linked;
                }
            }
            capability(c.callee, found);
        }

        /**
         * The one call that asks for the activity list's first page taking its options from the hook,
         * and the filter button above the list handing over its text right after reading it.
         */
        void mutualActivity(Contract c) {
            List<Method> asking = new ArrayList<>();
            for (Method m : tumblrMethods()) if (!sends(m, c.strings.get(2)).isEmpty()) asking.add(m);
            Method asks = unique(asking, "the method that asks for the activity list");
            boolean asked = false;
            if (asks != null) {
                List<Instruction> was = instructions(asks);
                List<Integer> sends = sends(asks, c.strings.get(2));
                int send = sends.get(0), options = arguments(was.get(send)).get(2);
                boolean spent = sends.size() == 1;
                for (int at = send + 1; at < was.size(); at++) spent &= !usesRegister(was.get(at), options);
                if (!spent) fail("the activity request is sent more than once or still needs its options in " + asks);
                else asked = hookAt(asks, actual(asks), send, c.strings.get(0), List.of(options), options, List.of(options));
            }
            List<Method> drawn = new ArrayList<>();
            for (Method m : tumblrMethods()) if (clean.texts.get(m.toString()).stream().anyMatch(t -> t.startsWith(c.strings.get(3)))) drawn.add(m);
            Method button = unique(drawn, "the activity list's filter button");
            boolean labeled = false;
            if (button != null) {
                List<Instruction> was = instructions(button);
                List<Integer> reads = new ArrayList<>();
                for (int at = 0; at < was.size(); at++) {
                    MethodReference to = was.get(at).getOpcode() == Opcode.INVOKE_STATIC ? called(was.get(at)) : null;
                    if (to != null && to.getReturnType().equals(STRING_TYPE) && to.getParameterTypes().size() == 3
                            && to.getParameterTypes().get(0).toString().equals("I") && to.getParameterTypes().get(2).toString().equals("I")) reads.add(at);
                }
                Instruction kept = reads.size() == 1 ? get(was, reads.get(0) + 1) : null;
                if (kept == null || kept.getOpcode() != Opcode.MOVE_RESULT_OBJECT) fail("the filter button doesn't read its text once and keep it in " + button);
                else labeled = hookAt(button, actual(button), reads.get(0) + 2, c.strings.get(1), List.of(firstRegister(kept)), firstRegister(kept), List.of(firstRegister(kept)));
            }
            capability(c.callee, asked && labeled);
        }

        /** Where [m] calls a method whose whole reference starts with [start]. */
        private List<Integer> sends(Method m, String start) {
            List<Integer> sites = new ArrayList<>();
            List<Instruction> body = instructions(m);
            for (int at = 0; at < body.size(); at++) {
                MethodReference to = called(body.get(at));
                if (to != null && to.getName().length() < start.length() && start.contains(to.getName()) && to.toString().startsWith(start)) sites.add(at);
            }
            return sites;
        }

        /** The one instance method taking a Context that names the rating prompt and saves when it was shown, asking the hook first. */
        void reviewPrompt(Contract c) {
            String activity = c.strings.get(2);
            List<Method> launchers = new ArrayList<>();
            for (Method m : clean.holding(c.strings.get(1))) if (!isStatic(m) && descriptor(m).equals("(Landroid/content/Context;)V")
                    && instructions(m).stream().anyMatch(i -> reference(i) instanceof TypeReference t && t.getType().equals(activity))) launchers.add(m);
            Method old = unique(launchers, "the method that opens the rating prompt");
            capability(c.callee, old != null && guardFirst(old, c.strings.get(0), List.of(), 1, RETURN_NOTHING));
        }

        /**
         * Each SDK launch entry the build has, target and hook in pairs, asks its hook first thing.
         * A boolean hook takes the provider and the entry returns that true at once; a context hook
         * takes the context parameter back and the entry returns at once on null. A provider entry
         * is an instance method; a context entry may also be one of the SDK's own static start
         * methods. A context hook written {@code hook>fallback} makes the entry return the
         * fallback's result on null instead. A build without the SDK's class has nothing to start.
         */
        void sdkStartup(Contract c) {
            boolean ok = true;
            boolean any = false;
            for (int k = 0; k + 1 < c.strings.size(); k += 2) {
                String target = c.strings.get(k), hook = c.strings.get(k + 1), fallback = null;
                // The fallback follows the first ">" after the hook's parameters, past its own "->".
                int cut = hook.indexOf('>', hook.indexOf(')'));
                if (hook.indexOf(')') >= 0 && cut >= 0) {
                    fallback = hook.substring(cut + 1);
                    hook = hook.substring(0, cut);
                }
                if (!clean.classes.containsKey(target.substring(0, target.indexOf("->")))) continue;
                any = true;
                Method old = clean.methods.get(target);
                boolean context = !hook.endsWith(")Z");
                if (old == null || old.getImplementation() == null || !context && isStatic(old) || context
                        && (old.getParameterTypes().isEmpty() || !old.getParameterTypes().get(0).toString().equals("Landroid/content/Context;"))) {
                    fail("the SDK launch entry " + target + " is missing or isn't a method of that shape");
                    ok = false;
                    continue;
                }
                Tail answered = (body, from) -> movesTo(get(body, from), firstRegister(get(body, from - 2)), Opcode.RETURN);
                ok &= context ? contextGuardFirst(old, hook, fallback) : guardFirst(old, hook, List.of(parameter(old, -1)), 1, answered);
            }
            capability(c.callee, any && ok);
        }

        /**
         * Tumblr's launch setup, the one static method taking the application that holds the setup
         * key and turns Crashlytics collection on once, hands the hook the application and the value
         * right before that call, and the answer goes back into the value's register, which nothing
         * after the call may read again. A build without Crashlytics has nothing to keep off.
         */
        void crashReports(Contract c) {
            String hook = c.strings.get(0), setter = c.strings.get(1);
            if (!clean.classes.containsKey(setter.substring(0, setter.indexOf("->")))) {
                capability(c.callee, false);
                return;
            }
            List<Method> setups = new ArrayList<>();
            for (Method m : clean.holding(c.strings.get(2))) if (isStatic(m) && descriptor(m).equals("(Landroid/app/Application;)V")
                    && callSites(instructions(m), setter).size() == 1) setups.add(m);
            Method old = unique(setups, "Tumblr's Crashlytics launch setup");
            boolean found = false;
            if (old != null) {
                int set = callSites(instructions(old), setter).get(0);
                List<Integer> passed = arguments(instructions(old).get(set));
                if (passed.size() != 2) fail("Tumblr's Crashlytics launch setup doesn't pass one value to " + setter);
                else if (!deadAt(old, set + 1, passed.get(1))
                        || !flow(old).handlers.get(set).stream().allMatch(handler -> deadAt(old, handler, passed.get(1))))
                    fail("Tumblr's Crashlytics launch setup reads the value it hands " + setter + " again after the call");
                else found = hookAt(old, actual(old), set, hook, List.of(parameter(old, 0), passed.get(1)), passed.get(1), List.of(passed.get(1)));
            }
            capability(c.callee, found);
        }

        /**
         * Tumblr's own event log: the one instance method taking its tracker type in the class that
         * names the event queue, where every event is queued, and the one run() that logs an empty
         * flush and calls the upload, where a batch is posted. Each asks its hook first thing and
         * returns at once on true.
         */
        void krakenEvents(Contract c) {
            String drop = c.strings.get(0), hold = c.strings.get(1), queue = c.strings.get(2), tracker = c.strings.get(3),
                    log = c.strings.get(4), send = c.strings.get(5);
            List<Method> records = new ArrayList<>();
            for (ClassDef owner : clean.classesHolding(queue)) for (Method m : owner.getMethods())
                if (!isStatic(m) && descriptor(m).equals("(" + tracker + ")V")) records.add(m);
            List<Method> uploads = new ArrayList<>();
            for (Method m : clean.holding(log)) if (!isStatic(m) && m.getName().equals("run") && descriptor(m).equals("()V")
                    && callSites(instructions(m), send).size() == 1) uploads.add(m);
            Method record = unique(records, "the place Tumblr's event log queues an event");
            Method upload = unique(uploads, "the place Tumblr's event log posts a batch");
            boolean ok = record != null && upload != null;
            ok = ok && guardFirst(record, drop, List.of(), 1, RETURN_NOTHING);
            ok = ok && guardFirst(upload, hold, List.of(), 1, RETURN_NOTHING);
            capability(c.callee, ok);
        }

        /**
         * [hook] asked first thing in [old]'s patched copy for its context parameter, which goes back
         * into that parameter: on null the method returns at once (null for an object result, or
         * what [fallback] makes when there is one), and otherwise Tumblr's own code runs on the
         * context the hook handed back.
         */
        boolean contextGuardFirst(Method old, String hook, String fallback) {
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return false;
            List<Instruction> body = instructions(m);
            int context = parameter(m, 0), added = fallback == null ? 4 : 6;
            Instruction test = get(body, 2), exit = get(body, 3);
            boolean exits = fallback == null
                    ? old.getReturnType().equals("V") ? exit != null && exit.getOpcode() == Opcode.RETURN_VOID
                            : movesTo(exit, context, Opcode.RETURN_OBJECT)
                    : exit != null && exit.getOpcode() == Opcode.INVOKE_STATIC && arguments(exit).isEmpty()
                            && reference(exit) != null && reference(exit).toString().equals(fallback)
                            && movesTo(get(body, 4), context, Opcode.MOVE_RESULT_OBJECT)
                            && movesTo(get(body, 5), context, Opcode.RETURN_OBJECT);
            boolean shaped = sites.get(0) == 0 && arguments(body.get(0)).equals(List.of(context))
                    && movesTo(get(body, 1), context, Opcode.MOVE_RESULT_OBJECT)
                    && test != null && test.getOpcode() == Opcode.IF_NEZ && firstRegister(test) == context
                    && target(m, 2) == added && body.size() > added && exits;
            if (!shaped) {
                fail(hook + " isn't asked first thing in " + m + ", with Tumblr's own code run on the context it hands back"
                        + (fallback == null ? "" : ", and " + fallback + " returned in its place on null"));
                return false;
            }
            remove(m, 0, added);
            return true;
        }

        /** The reminder preference decision may answer false first, without changing its native read or writer. */
        void blogNotificationReminder(Contract c) {
            List<Method> found = new ArrayList<>();
            for (Method m : clean.holding(c.strings.get(1))) if (isStatic(m) && descriptor(m).equals("()Z")
                    && instructions(m).stream().anyMatch(i -> isCall(i, "Lcom/tumblr/Remember;", "c", "(Ljava/lang/String;Z)Z"))) found.add(m);
            Method old = unique(found, "the blog notification reminder decision");
            Tail no = (body, from) -> body.get(from).getOpcode() == Opcode.CONST_4
                    && ((NarrowLiteralInstruction) body.get(from)).getNarrowLiteral() == 0
                    && body.get(from + 1).getOpcode() == Opcode.RETURN
                    && firstRegister(body.get(from + 1)) == firstRegister(body.get(from));
            capability(c.callee, old != null && guardFirst(old, c.strings.get(0), List.of(), 2, no));
        }

        /** The shared renderer passes its native instance key, not a hard-coded gift key, to the hook. */
        void giftMessagePopup(Contract c) {
            List<ClassDef> owners = new ArrayList<>();
            for (Method key : clean.holding(c.strings.get(1))) if (isStatic(key)
                    && descriptor(key).equals("(" + key.getDefiningClass() + ")Ljava/lang/String;")
                    && clean.texts.get(key.toString()).contains(c.strings.get(2))) owners.add(clean.classes.get(key.getDefiningClass()));
            ClassDef owner = owners.size() == 1 ? owners.get(0) : null;
            if (owner == null) { fail("the gift and crab popup class has " + owners.size() + " matches"); capability(c.callee, false); return; }
            List<Method> renderers = new ArrayList<>();
            for (Method m : owner.getMethods()) if (!isStatic(m)
                    && descriptor(m).equals("(Landroid/app/Activity;Landroid/view/View;FLandroid/view/View$OnClickListener;)V")
                    && clean.texts.get(m.toString()).contains("textMessage")
                    && instructions(m).stream().anyMatch(i -> names(field(i), "Lcom/tumblr/R$layout;->popup_gift_message"))
                    && instructions(m).stream().anyMatch(i -> names(field(i), "Lcom/tumblr/R$layout;->popup_gift_message_right"))
                    && instructions(m).stream().anyMatch(i -> names(field(i), "Lcom/tumblr/R$id;->popup_text_message"))) renderers.add(m);
            Method old = unique(renderers, "the shared gift and crab popup renderer");
            if (old == null) { capability(c.callee, false); return; }
            Set<String> getters = new TreeSet<>();
            for (Instruction i : instructions(old)) if (called(i) != null && called(i).getDefiningClass().equals(owner.getType())
                    && descriptor(called(i)).equals("()Ljava/lang/String;")) getters.add(called(i).toString());
            Method getter = getters.size() == 1 ? clean.methods.get(getters.iterator().next()) : null;
            Method m = actual(old);
            List<Integer> sites = calls(m, c.strings.get(0), 1);
            List<Instruction> body = m == null ? List.of() : instructions(m);
            int held = firstRegister(get(body, 1));
            boolean shaped = getter != null && !isStatic(getter) && m != null && sites.equals(List.of(2))
                    && callIs(get(body, 0), Opcode.INVOKE_VIRTUAL_RANGE, getter.toString(), parameter(m, -1))
                    && movesTo(get(body, 1), held, Opcode.MOVE_RESULT_OBJECT) && held >= 0 && held < parameter(m, -1)
                    && guard(m, 2, c.strings.get(0), List.of(held), 1, RETURN_NOTHING) == 6;
            if (!shaped) fail("the gift popup hook doesn't receive the native instance key before rendering");
            else { remove(m, 0, 6); vouch(m, 2, List.of(held)); }
            capability(c.callee, shaped);
        }

        /** AndroidX's font loader asks for a stand-in first and hands one to its callback, the font picker's two Roboto answers go through a hook, and so does a row inflated ahead of time. */
        void fontChoice(Contract c) {
            String typeface = "Landroid/graphics/Typeface;";
            List<Method> loaders = new ArrayList<>(), pickers = new ArrayList<>();
            for (Method held : clean.holding(c.strings.get(2))) {
                if (isStatic(held) && held.getParameterTypes().size() == 8 && held.getReturnType().equals(typeface)
                        && descriptor(held).startsWith("(Landroid/content/Context;ILandroid/util/TypedValue;I")) loaders.add(held);
            }
            for (Method held : clean.holding(c.strings.get(3))) {
                if (isStatic(held) && held.getParameterTypes().size() == 2 && held.getReturnType().equals(typeface)
                        && descriptor(held).startsWith("(Landroid/content/Context;Lcom/tumblr/font/")) pickers.add(held);
            }
            List<Method> providers = new ArrayList<>();
            for (Method held : clean.holding(c.strings.get(4))) {
                if (!isStatic(held) && descriptor(held).equals("(ILandroid/view/ViewGroup;)Landroid/view/View;")) providers.add(held);
            }
            Method oldLoad = unique(loaders, "the font loader"), oldPick = unique(pickers, "the font picker"),
                    oldProvider = unique(providers, "the view provider's handover");
            if (oldLoad == null || oldPick == null || oldProvider == null) { capability(c.callee, false); return; }
            Method load = actual(oldLoad), pick = actual(oldPick), provider = actual(oldProvider);
            List<Integer> asks = calls(load, c.strings.get(0), 1);
            List<Integer> answers = calls(pick, c.strings.get(1), 2);
            boolean loads = load != null && asks.equals(List.of(0));
            if (loads) {
                List<Instruction> body = instructions(load);
                int context = parameter(load, 0), id = parameter(load, 1), waiting = parameter(load, 4), handler = parameter(load, 5);
                int held = firstRegister(get(body, 1));
                MethodReference delivery = called(get(body, 4));
                loads = arguments(body.get(0)).equals(List.of(context, id))
                        && movesTo(get(body, 1), held, Opcode.MOVE_RESULT_OBJECT) && held < context
                        && movesTo(get(body, 2), held, Opcode.IF_EQZ) && target(load, 2) == 6
                        && movesTo(get(body, 3), waiting, Opcode.IF_EQZ) && target(load, 3) == 5
                        && delivery != null && get(body, 4).getOpcode() == Opcode.INVOKE_VIRTUAL
                        && delivery.getDefiningClass().equals(oldLoad.getParameterTypes().get(4).toString())
                        && descriptor(delivery).equals("(" + typeface + "Landroid/os/Handler;)V")
                        && arguments(get(body, 4)).equals(List.of(waiting, held, handler))
                        && movesTo(get(body, 5), held, Opcode.RETURN_OBJECT);
                if (loads) {
                    remove(load, 0, 6);
                    vouch(load, 0, List.of(context, id));
                    vouch(load, 2, List.of(held));
                    vouch(load, 3, List.of(waiting));
                    vouch(load, 4, List.of(waiting, held, handler));
                    vouch(load, 5, List.of(held));
                }
            }
            if (!loads) fail("the font loader doesn't answer with the chosen font first in " + oldLoad);
            boolean picks = pick != null && answers.size() == 2;
            if (picks) {
                List<Instruction> before = instructions(oldPick), body = instructions(pick);
                for (int nth = 0; picks && nth < 2; nth++) {
                    int at = answers.get(nth), cleanAt = at - 2 * nth;
                    Instruction chosen = get(before, cleanAt - 1);
                    int answer = firstRegister(get(before, cleanAt));
                    picks = movesTo(get(before, cleanAt), answer, Opcode.RETURN_OBJECT)
                            && (movesTo(chosen, answer, Opcode.SGET_OBJECT) && names(field(chosen), typeface + "->SANS_SERIF")
                                || movesTo(chosen, answer, Opcode.MOVE_RESULT_OBJECT)
                                    && String.valueOf(called(get(before, cleanAt - 2))).equals(typeface + "->create(Ljava/lang/String;I)" + typeface))
                            && arguments(body.get(at)).equals(List.of(answer))
                            && movesTo(get(body, at + 1), answer, Opcode.MOVE_RESULT_OBJECT)
                            && movesTo(get(body, at + 2), answer, Opcode.RETURN_OBJECT);
                    if (picks) {
                        remove(pick, at, at + 2);
                        vouch(pick, at, List.of(answer));
                    }
                }
            }
            if (!picks) fail("the font hooks don't take the Roboto answers of " + oldPick);
            List<Integer> rows = calls(provider, c.strings.get(5), 1);
            boolean hands = provider != null && rows.size() == 1;
            if (hands) {
                List<Instruction> before = instructions(oldProvider), body = instructions(provider);
                int at = rows.get(0), row = firstRegister(get(body, at + 1));
                hands = movesTo(get(before, at), row, Opcode.RETURN_OBJECT) && arguments(body.get(at)).equals(List.of(row))
                        && before.subList(0, at).stream().noneMatch(step -> step.getOpcode() == Opcode.RETURN_OBJECT);
                if (hands) {
                    remove(provider, at, at + 1);
                    vouch(provider, at, List.of(row));
                }
            }
            if (!hands) fail("the view provider's inflated row doesn't go through the font hook in " + oldProvider);
            capability(c.callee, loads && picks && hands);
        }

        /** The timeline spacing's draw: the debug answer goes through a hook, and the gap it paints goes through another. */
        void postLine(Contract c) {
            List<ClassDef> owners = new ArrayList<>();
            for (Method held : clean.holding(c.strings.get(2))) {
                ClassDef holder = clean.classes.get(held.getDefiningClass());
                if (holder.getSuperclass() != null && holder.getSuperclass().startsWith("Landroidx/recyclerview/widget/RecyclerView$")
                        && !owners.contains(holder)) owners.add(holder);
            }
            ClassDef owner = owners.size() == 1 ? owners.get(0) : null;
            if (owner == null) { fail("the timeline spacing class has " + owners.size() + " matches"); capability(c.callee, false); return; }
            List<Method> checks = new ArrayList<>(), draws = new ArrayList<>();
            for (Method m : owner.getMethods()) {
                if (m.getImplementation() == null || isStatic(m)) continue;
                if (descriptor(m).equals("()Z") && clean.texts.get(m.toString()).contains(c.strings.get(2))) checks.add(m);
                if (m.getParameterTypes().size() == 3 && m.getReturnType().equals("V")
                        && m.getParameterTypes().get(0).toString().equals("Landroid/graphics/Canvas;")
                        && m.getParameterTypes().get(1).toString().equals("Landroidx/recyclerview/widget/RecyclerView;")) draws.add(m);
            }
            Method check = unique(checks, "the timeline spacing's debug check");
            Method old = null;
            if (check != null) {
                List<Method> reading = new ArrayList<>();
                for (Method m : draws) if (!callSites(instructions(m), check.toString()).isEmpty()) reading.add(m);
                old = unique(reading, "the timeline spacing's draw");
            }
            if (old == null) { capability(c.callee, false); return; }
            Method m = actual(old);
            List<Integer> asks = calls(m, c.strings.get(0), 1);
            List<Integer> paints = calls(m, c.strings.get(1), 1);
            List<Integer> drawn = calls(m, c.strings.get(5), 1);
            String rect = "Landroid/graphics/Canvas;->drawRect(FFFFLandroid/graphics/Paint;)V";
            List<Integer> cleanChecks = callSites(instructions(old), check.toString());
            List<Integer> cleanPaints = callSites(instructions(old), rect);
            List<Integer> cleanChildren = callSites(instructions(old), "Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;");
            boolean shaped = m != null && asks.size() == 1 && paints.size() == 1 && drawn.size() == 1 && cleanChecks.size() == 1
                    && cleanPaints.size() == 1 && cleanChildren.size() == 1;
            if (shaped) {
                List<Instruction> body = instructions(m);
                int at = asks.get(0), paint = paints.get(0), read = cleanChecks.get(0), rowAt = drawn.get(0), children = cleanChildren.get(0);
                int kept = firstRegister(get(instructions(old), read + 1)), child = firstRegister(get(instructions(old), children + 1));
                Instruction was = instructions(old).get(cleanPaints.get(0));
                // The row hook goes right after the loop takes the row, behind the debug answer's two steps.
                shaped = movesTo(get(instructions(old), read + 1), kept, Opcode.MOVE_RESULT) && at == read + 2
                        && callIs(get(body, read), get(instructions(old), read).getOpcode(), check.toString(), arguments(get(instructions(old), read)).get(0))
                        && movesTo(get(body, read + 1), kept, Opcode.MOVE_RESULT)
                        && arguments(body.get(at)).equals(List.of(kept)) && movesTo(get(body, at + 1), kept, Opcode.MOVE_RESULT)
                        && movesTo(get(instructions(old), children + 1), child, Opcode.MOVE_RESULT_OBJECT) && read + 1 < children
                        && children + 2 < cleanPaints.get(0) && rowAt == children + 4
                        && movesTo(get(body, rowAt - 1), child, Opcode.MOVE_RESULT_OBJECT) && arguments(body.get(rowAt)).equals(List.of(child))
                        && callSites(body, rect).isEmpty()
                        && arguments(body.get(paint)).equals(arguments(was)) && paint == cleanPaints.get(0) + 3;
                if (shaped) {
                    remove(m, at, at + 2);
                    remove(m, rowAt, rowAt + 1);
                    fallthroughOnly(old, children + 2, c.strings.get(5));
                    vouch(m, at, List.of(kept));
                    vouch(m, rowAt, List.of(child));
                    vouch(m, paint, arguments(was));
                    edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(paint, was);
                }
            }
            if (!shaped) fail("the post line hooks don't take the debug answer, each drawn row and the painted gap of " + old);
            boolean neighbors = postNeighbors(c, owner);
            capability(c.callee, shaped && neighbors);
        }

        /**
         * #15: the spacing's getItemOffsets hands its row over first, then the payloads of the
         * timeline items its gap size picker takes, the one above the row and the row's own, read
         * into two free locals right after the second item is.
         */
        boolean postNeighbors(Contract c, ClassDef owner) {
            List<String> shape = List.of("Landroid/graphics/Rect;", "Landroid/view/View;", "Landroidx/recyclerview/widget/RecyclerView;",
                    "Landroidx/recyclerview/widget/RecyclerView$a0;");
            List<Method> found = new ArrayList<>();
            for (Method k : owner.getMethods()) if (k.getImplementation() != null && !isStatic(k) && k.getReturnType().equals("V")
                    && k.getParameterTypes().stream().map(Object::toString).toList().equals(shape)) found.add(k);
            Method old = unique(found, "the timeline spacing's offsets");
            if (old == null) return false;
            Method m = actual(old);
            List<Integer> rows = calls(m, c.strings.get(3), 1);
            List<Integer> handed = calls(m, c.strings.get(4), 1);
            List<Instruction> was = instructions(old);
            List<Integer> pickers = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) {
                MethodReference r = called(was.get(k));
                if (r == null || !r.getReturnType().equals("I") || r.getParameterTypes().size() != 2) continue;
                String card = r.getParameterTypes().get(0).toString();
                if (card.equals(r.getParameterTypes().get(1).toString()) && card.startsWith("L") && !card.startsWith("Landroid") && !card.startsWith("Ljava")) pickers.add(k);
            }
            int picker = pickers.size() == 1 ? pickers.get(0) : -1;
            String card = picker < 0 ? null : called(was.get(picker)).getParameterTypes().get(0).toString();
            List<Integer> reads = new ArrayList<>();
            for (int k = 0; k < picker; k++) {
                MethodReference r = called(was.get(k));
                if (was.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && r != null && r.getReturnType().equals(card)
                        && r.getParameterTypes().size() == 1 && r.getParameterTypes().get(0).toString().equals("I")
                        && get(was, k + 1) != null && was.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT) reads.add(k);
            }
            boolean shaped = m != null && rows.size() == 1 && handed.size() == 1 && reads.size() == 2;
            if (shaped) {
                List<Instruction> body = instructions(m);
                int cleanAt = reads.get(1) + 2, at = cleanAt + 1, row = parameter(old, 1);
                int above = firstRegister(was.get(reads.get(0) + 1)), here = firstRegister(was.get(reads.get(1) + 1));
                int aboveKind = firstRegister(get(body, at)), hereKind = firstRegister(get(body, at + 4));
                MethodReference payload = called(get(body, at + 2));
                ClassDef item = clean.classes.get(card);
                boolean read = payload != null && payload.getDefiningClass().equals(card) && payload.getParameterTypes().isEmpty()
                        && payload.getReturnType().equals("Lcom/tumblr/rumblr/model/Timelineable;") && item != null
                        && !AccessFlags.INTERFACE.isSet(item.getAccessFlags());
                if (read) {
                    int defined = 0;
                    for (Method k : item.getMethods()) if (!isStatic(k) && k.getName().equals(payload.getName()) && descriptor(k).equals(descriptor(payload))) defined++;
                    read = defined == 1;
                }
                String ref = read ? String.valueOf(payload) : "";
                shaped = read && above != here && arguments(was.get(picker)).subList(1, 3).equals(List.of(above, here))
                        && !writtenBetween(was, cleanAt, picker, above) && !writtenBetween(was, cleanAt, picker, here)
                        && rows.get(0) == 0 && arguments(body.get(0)).equals(List.of(row))
                        && literalIs(get(body, at), Opcode.CONST_4, aboveKind, 0)
                        && movesTo(get(body, at + 1), above, Opcode.IF_EQZ) && target(m, at + 1) == at + 4
                        && callIs(get(body, at + 2), Opcode.INVOKE_VIRTUAL, ref, above)
                        && movesTo(get(body, at + 3), aboveKind, Opcode.MOVE_RESULT_OBJECT)
                        && literalIs(get(body, at + 4), Opcode.CONST_4, hereKind, 0)
                        && movesTo(get(body, at + 5), here, Opcode.IF_EQZ) && target(m, at + 5) == at + 8
                        && callIs(get(body, at + 6), Opcode.INVOKE_VIRTUAL, ref, here)
                        && movesTo(get(body, at + 7), hereKind, Opcode.MOVE_RESULT_OBJECT)
                        && handed.get(0) == at + 8 && callIs(get(body, at + 8), Opcode.INVOKE_STATIC, c.strings.get(4), aboveKind, hereKind)
                        && aboveKind != hereKind && List.of(aboveKind, hereKind).stream().allMatch(r -> r >= 0 && r < 16 && r < parameter(old, -1)
                                && r != above && r != here && deadAt(old, cleanAt, r));
                if (shaped) {
                    remove(m, 0, 1);
                    remove(m, at, at + 9);
                    anchor(m, at, cleanAt, c.strings.get(4));
                    fallthroughOnly(old, cleanAt, c.strings.get(4));
                    vouch(m, 0, List.of(row));
                    vouch(m, at + 2, List.of(above));
                    vouch(m, at + 6, List.of(here));
                    vouch(m, at + 8, List.of(aboveKind, hereKind));
                }
            }
            if (!shaped) fail("the post line hooks don't take the row and the items around its gap in " + old);
            return shaped;
        }

        /** Where [body] takes a tall video's answer into its flag, the move after `const/4 tall, 1`, or -1. */
        static int tallVideoAnswer(List<Instruction> body) {
            for (int k = 0; k + 7 < body.size(); k++) {
                Instruction ratio = body.get(k);
                if (ratio.getOpcode() != Opcode.CONST_WIDE || ((WideLiteralInstruction) ratio).getWideLiteral() != 0x3fe999999999999aL) continue;
                if (body.get(k + 1).getOpcode() == Opcode.CMPG_DOUBLE && body.get(k + 2).getOpcode() == Opcode.IF_GEZ
                        && body.get(k + 3).getOpcode() == Opcode.CONST_4 && body.get(k + 4).getOpcode() == Opcode.MOVE
                        && body.get(k + 5).getOpcode() == Opcode.GOTO && body.get(k + 6).getOpcode() == Opcode.MOVE
                        && body.get(k + 7).getOpcode() == Opcode.IF_NEZ) return k + 4;
            }
            return -1;
        }

        /** The full-screen video page's answer for a tall video passes through the extension before its flag takes it. */
        void fullScreenVideoFit(Contract c) {
            List<Method> found = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                if (!m.getName().equals("<init>")) continue;
                List<Instruction> body = instructions(m);
                if (tallVideoAnswer(body) >= 0 && body.stream().anyMatch(i -> names(field(i), c.strings.get(1)))) found.add(m);
            }
            Method old = unique(found, "the full-screen video page's constructor");
            if (old == null) { capability(c.callee, false); return; }
            List<Instruction> was = instructions(old);
            int at = tallVideoAnswer(was);
            int tall = firstRegister(was.get(at - 1));
            Method m = actual(old);
            List<Integer> sites = calls(m, c.strings.get(0), 1);
            List<Instruction> body = instructions(m);
            boolean hooked = sites.size() == 1 && sites.get(0) == at && arguments(body.get(at)).equals(List.of(tall))
                    && movesTo(get(body, at + 1), tall, Opcode.MOVE_RESULT);
            if (hooked) {
                fallthroughOnly(old, at, "the tall video hook");
                remove(m, at, at + 2);
                vouch(m, at, List.of(tall));
            } else fail("the tall video hook doesn't take the answer right before its flag in " + old);
            capability(c.callee, hooked);
        }

        static boolean anyConst(Instruction i, int register, int value) {
            return i != null && Set.of(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST).contains(i.getOpcode()) && firstRegister(i) == register
                    && i instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == value;
        }

        /**
         * The post editor's block limits, built once in the one static initializer that reads the image
         * limit's message: the limit's number goes through the extension right before the limit is
         * built from it and its message, and the register gets the stock number back right after the
         * limit is stored, for the limits built after it. The share screen's cap, set to the same
         * number, goes through the extension right before it reads the images it was handed. OkHttp's
         * client builder hands itself to the upload split first thing in build().
         */
        void imageLimit(Contract c) {
            String hook = c.strings.get(0), message = c.strings.get(1), share = c.strings.get(2), reason = "image limit hook changed";
            boolean found = true;
            List<Method> inits = new ArrayList<>();
            for (Method m : tumblrMethods()) if (m.getName().equals("<clinit>")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), message))) inits.add(m);
            Method limits = unique(inits, "the post editor's block limits");
            int stock = -1;
            if (limits == null) found = false;
            else {
                List<Instruction> was = instructions(limits);
                List<Integer> said = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) if (was.get(k).getOpcode() == Opcode.SGET && names(field(was.get(k)), message)) said.add(k);
                int at = said.size() == 1 ? said.get(0) : -1;
                Instruction number = get(was, at + 1), build = get(was, at + 2), store = get(was, at + 3);
                MethodReference made = called(build);
                int limit = number == null ? -1 : firstRegister(number);
                stock = number instanceof NarrowLiteralInstruction n ? n.getNarrowLiteral() : -1;
                boolean shaped = at >= 0 && anyConst(number, limit, stock) && stock > 0 && limit >= 0 && limit < 16
                        && was.stream().noneMatch(i -> i instanceof OffsetInstruction)
                        && build instanceof FiveRegisterInstruction f && build.getOpcode() == Opcode.INVOKE_DIRECT && made != null
                        && made.getName().equals("<init>") && made.getParameterTypes().size() == 3
                        && f.getRegisterCount() == 4 && f.getRegisterE() == limit && f.getRegisterF() == firstRegister(was.get(at))
                        && store != null && store.getOpcode() == Opcode.SPUT_OBJECT && firstRegister(store) == f.getRegisterC();
                Method m = actual(limits);
                if (!shaped) { fail(reason + ": the image limit isn't built from its number and message in " + limits); found = false; }
                else if (!hookAt(limits, m, at + 2, hook, List.of(limit), limit, List.of(limit))) found = false;
                else {
                    int site = callSites(instructions(m), hook).get(0);
                    if (!anyConst(get(instructions(m), site + 4), limit, stock)) {
                        fail(reason + ": the limit's register doesn't get " + stock + " back after the limit is stored in " + m);
                        found = false;
                    } else { remove(m, site + 4, site + 5); anchor(m, site + 4, at + 4, reason); }
                }
            }
            ClassDef screen = clean.classes.get(share);
            List<Method> caps = new ArrayList<>();
            if (screen != null) for (Method m : screen.getMethods()) if (m.getImplementation() != null
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), message))) caps.add(m);
            Method capped = unique(caps, "the share screen's image cap");
            if (capped == null) found = false;
            else {
                List<Instruction> was = instructions(capped);
                int said = firstIndex(was, 0, i -> i.getOpcode() == Opcode.SGET && names(field(i), message));
                Instruction boxed = get(was, said + 1);
                int cap = boxed instanceof FiveRegisterInstruction f ? f.getRegisterC() : -1;
                int read = -1, set = -1;
                for (int k = said; k >= 0 && read < 0; k--) { MethodReference r = called(was.get(k)); if (r != null && r.getName().equals("getParcelableArrayListExtra")) read = k; }
                for (int k = read; k >= 0 && set < 0; k--) if (was.get(k) instanceof NarrowLiteralInstruction && firstRegister(was.get(k)) == cap) set = k;
                boolean shaped = isCall(boxed, "Ljava/lang/Integer;", "valueOf", "(I)Ljava/lang/Integer;") && cap >= 0 && cap < 16 && read > 0
                        && set >= 0 && anyConst(was.get(set), cap, stock) && !writtenBetween(was, set + 1, read, cap);
                if (!shaped) { fail(reason + ": the share screen's cap isn't the editor's " + stock + " set before it reads its images in " + capped); found = false; }
                else found &= hookAt(capped, actual(capped), read, hook, List.of(cap), cap, List.of(cap));
            }
            // #21: the upload split goes in front of every OkHttp client's interceptors, first thing in
            // the builder's build(), handed the builder.
            String split = c.strings.get(3);
            String builder = split.substring(split.indexOf('(') + 1, split.indexOf(')'));
            Method client = nativeMethod(builder + "->build()Lokhttp3/OkHttpClient;", reason);
            if (client == null || isStatic(client)) found = false;
            else found &= hookAt(client, actual(client), 0, split, List.of(parameter(client, -1)), -1, List.of());
            capability(c.callee, found);
        }

        /** Strip photo location: OkHttp's client builder hands itself to the photo interceptor first thing in build(). */
        void photoUploads(Contract c) {
            String hook = c.strings.get(0), reason = "photo upload hook changed";
            String builder = hook.substring(hook.indexOf('(') + 1, hook.indexOf(')'));
            Method client = nativeMethod(builder + "->build()Lokhttp3/OkHttpClient;", reason);
            boolean found = client != null && !isStatic(client)
                    && hookAt(client, actual(client), 0, hook, List.of(parameter(client, -1)), -1, List.of());
            capability(c.callee, found);
        }

        /**
         * #28: the full-screen viewer's two openers, one per params class, each an instance method
         * taking a Context, the post and the screen's name and answering an Intent. Each hands the
         * screen's name to the opening hook first thing, and the address of the viewer's first page,
         * the params' last text, goes through the content hook with the blog and the post (the
         * params' first two texts) right before the params are built. OkHttp's client builder hands
         * itself to the blog pages first thing in build().
         */
        void blogViewer(Contract c) {
            String opening = c.strings.get(0), content = c.strings.get(1), pages = c.strings.get(2), reason = "blog viewer hook changed";
            String text = "Ljava/lang/String;";
            boolean found = true;
            for (String params : List.of(c.strings.get(3), c.strings.get(4))) {
                java.util.function.Predicate<Instruction> builds = i -> i.getOpcode() == Opcode.INVOKE_DIRECT_RANGE
                        && called(i) != null && called(i).getDefiningClass().equals(params) && called(i).getName().equals("<init>");
                List<Method> openers = new ArrayList<>();
                for (Method m : tumblrMethods()) {
                    List<? extends CharSequence> types = m.getParameterTypes();
                    if (isStatic(m) || !m.getReturnType().equals("Landroid/content/Intent;") || types.size() != 3
                            || !types.get(0).toString().equals("Landroid/content/Context;") || !types.get(2).toString().equals(text)) continue;
                    if (instructions(m).stream().anyMatch(builds)) openers.add(m);
                }
                Method old = unique(openers, "the full-screen viewer's opener for " + params);
                if (old == null) { found = false; continue; }
                List<Instruction> was = instructions(old);
                int build = firstIndex(was, 0, builds);
                List<String> shape = new ArrayList<>();
                for (CharSequence p : called(was.get(build)).getParameterTypes()) shape.add(p.toString());
                int more = shape.lastIndexOf(text), start = ((RegisterRangeInstruction) was.get(build)).getStartRegister();
                int address = start + 1;
                for (int k = 0; k < more; k++) address += slots(shape.get(k));
                int blog = start + 1, post = start + 2, screen = parameter(old, 2);
                boolean shaped = shape.size() > 3 && shape.get(0).equals(text) && shape.get(1).equals(text) && more > 1
                        && address < 16 && screen < 16 && firstIndex(was, build + 1, builds) < 0;
                if (!shaped) { fail(reason + ": the viewer's params don't take the blog, the post and an address in " + old); found = false; continue; }
                Method m = actual(old);
                found &= hookAt(old, m, 0, opening, List.of(screen), -1, List.of(screen));
                found &= hookAt(old, m, build, content, List.of(blog, post, address), address, List.of(blog, post, address));
            }
            String builder = pages.substring(pages.indexOf('(') + 1, pages.indexOf(')'));
            Method client = nativeMethod(builder + "->build()Lokhttp3/OkHttpClient;", reason);
            if (client == null || isStatic(client)) found = false;
            else found &= hookAt(client, actual(client), 0, pages, List.of(parameter(client, -1)), -1, List.of());
            capability(c.callee, found);
        }

        /**
         * The one read of the id [id] in [old], looked up through [owner]'s [name] and kept in a
         * field, with only a null check and a cast of the same register between. The hook takes
         * what was found right after it's kept.
         */
        boolean keptLookupHook(Method old, String id, String owner, String name, String shape, String hook) {
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            List<Integer> reads = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (was.get(k).getOpcode() == Opcode.SGET && names(field(was.get(k)), id)) reads.add(k);
            int load = reads.size() == 1 ? reads.get(0) : -1;
            Instruction result = load < 0 ? null : get(was, load + 2);
            int found = result != null && result.getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(result) : -1;
            int kept = -1;
            if (found >= 0 && isCall(get(was, load + 1), owner, name, shape)) {
                for (int k = load + 3; k < Math.min(load + 6, was.size()); k++) {
                    Instruction step = was.get(k);
                    if (step.getOpcode() == Opcode.IPUT_OBJECT) { if (firstRegister(step) == found) kept = k; break; }
                    if (step.getOpcode() == Opcode.CHECK_CAST ? firstRegister(step) != found
                            : !isCall(step, "Ljava/lang/Object;", "getClass", "()Ljava/lang/Class;")) break;
                }
            }
            if (kept < 0 || found >= 16 || kept + 1 >= was.size()) {
                fail(hook + ": " + id + " isn't looked up and kept in a field in " + old);
                return false;
            }
            return hookAt(old, actual(old), kept + 1, hook, List.of(found), -1, List.of(found));
        }

        /**
         * Explore's search bar, found by the one method in the app that reads its id, and a blog's
         * Follow item, found by the blog header's menu builder: each is handed to the extension right
         * after Tumblr's own code keeps it.
         */
        void darkControls(Contract c) {
            String barHook = c.strings.get(0), followHook = c.strings.get(1), barId = c.strings.get(2), followId = c.strings.get(3);
            List<Method> finders = new ArrayList<>();
            for (Method m : tumblrMethods())
                if (instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), barId))) finders.add(m);
            boolean found = keptLookupHook(unique(finders, "the code that finds Explore's search bar"), barId,
                    "Landroid/view/View;", "findViewById", "(I)Landroid/view/View;", barHook);
            ClassDef header = clean.classes.get(c.strings.get(4));
            List<Method> builders = new ArrayList<>();
            if (header != null) for (Method m : header.getMethods()) if (m.getImplementation() != null && !isStatic(m)
                    && descriptor(m).equals("(Landroid/view/Menu;Landroid/view/MenuInflater;)V")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), followId))) builders.add(m);
            found &= keptLookupHook(unique(builders, "the blog top bar's menu builder"), followId,
                    "Landroid/view/Menu;", "findItem", "(I)Landroid/view/MenuItem;", followHook);
            capability(c.callee, found);
        }

        /**
         * A related tag's fixed height goes through the extension, with the tag, on its way into the
         * tag's layout params, and on both blog search screens the box's tint goes through it, with
         * the box's drawable and the text color, on its way into setTint.
         */
        void readableText(Contract c) {
            String tagHook = c.strings.get(0), boxHook = c.strings.get(1), dimen = c.strings.get(2);
            boolean found = true;
            ClassDef row = clean.classes.get(c.strings.get(3));
            List<Method> builders = new ArrayList<>();
            if (row != null) for (Method m : row.getMethods()) if (m.getImplementation() != null
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), dimen))) builders.add(m);
            Method builder = unique(builders, "the related tags row's tag builder");
            if (builder == null) found = false;
            else {
                List<Instruction> was = instructions(builder);
                List<Integer> reads = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) if (was.get(k).getOpcode() == Opcode.SGET && names(field(was.get(k)), dimen)) reads.add(k);
                int load = reads.size() == 1 ? reads.get(0) : -1;
                Instruction pixels = load < 0 ? null : get(was, load + 1), answer = load < 0 ? null : get(was, load + 2);
                Instruction store = load < 0 ? null : get(was, load + 3);
                MethodReference toPixels = called(pixels);
                FieldReference into = field(store);
                int height = answer != null && answer.getOpcode() == Opcode.MOVE_RESULT ? firstRegister(answer) : -1;
                int params = store instanceof TwoRegisterInstruction t ? t.getRegisterB() : -1;
                int handed = firstIndex(was, load < 0 ? -1 : load + 4,
                        i -> isCall(i, "Landroid/view/View;", "setLayoutParams", "(Landroid/view/ViewGroup$LayoutParams;)V"));
                List<Integer> hand = handed < 0 ? List.of() : arguments(was.get(handed));
                int tag = hand.size() == 2 && hand.get(1) == params ? hand.get(0) : -1;
                boolean shaped = pixels != null && pixels.getOpcode() == Opcode.INVOKE_STATIC && toPixels != null
                        && toPixels.getReturnType().equals("I") && height >= 0 && store != null && store.getOpcode() == Opcode.IPUT
                        && firstRegister(store) == height && into != null && into.getName().equals("height") && into.getType().equals("I")
                        && tag >= 0 && tag != height && tag != params && tag < 16 && height < 16 && !writtenBetween(was, load, handed, tag);
                if (!shaped) { fail(tagHook + ": the related tag height doesn't go straight into the tag's layout params in " + builder); found = false; }
                else found &= hookAt(builder, actual(builder), load + 3, tagHook, List.of(tag, height), height, List.of(tag, height));
            }
            found &= searchBoxHook(c.strings.get(4), boxHook, "the blog search results screen");
            found &= searchBoxHook(c.strings.get(5), boxHook, "the blog search typing screen");
            capability(c.callee, found);
        }

        /**
         * The tab host's one method that takes its row of tabs and keeps it in a field hands that
         * row to the hook before anything else.
         */
        void readableTabs(Contract c) {
            ClassDef host = clean.classes.get(c.strings.get(1));
            List<Method> setters = new ArrayList<>();
            if (host != null) for (Method m : host.getMethods())
                if (!isStatic(m) && m.getImplementation() != null && descriptor(m).equals("(" + TAB_LAYOUT + ")V")
                        && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.IPUT_OBJECT && firstRegister(i) == parameter(m, 0)
                                && TAB_LAYOUT.equals(field(i).getType()))) setters.add(m);
            Method old = unique(setters, "the tab host's setter for its row of tabs");
            boolean found = false;
            if (old != null) {
                List<Integer> row = List.of(parameter(old, 0));
                found = hookAt(old, actual(old), 0, c.strings.get(0), row, -1, row);
            }
            capability(c.callee, found);
        }

        /**
         * Quick tags. One method takes the tag screen's views and reads the gap between its
         * suggestions, and it hands the first three views to the hook before anything else. The
         * one method of its class that takes the post being tagged hands itself and the post to
         * the post hook first thing.
         */
        void quickTags(Contract c) {
            String views = "(Landroid/widget/EditText;Landroidx/recyclerview/widget/RecyclerView;Landroid/view/ViewGroup;Landroid/widget/TextView;Landroid/view/ViewGroup;";
            List<Method> setups = new ArrayList<>();
            for (Method m : tumblrMethods())
                if (!isStatic(m) && m.getImplementation() != null && descriptor(m).startsWith(views) && m.getReturnType().equals("V")
                        && instructions(m).stream().anyMatch(i -> field(i) != null && field(i).getName().equals(c.strings.get(1)))) setups.add(m);
            Method old = unique(setups, "the method that sets up the tag screen");
            boolean found = false;
            if (old != null) {
                List<Integer> shown = List.of(parameter(old, 0), parameter(old, 1), parameter(old, 2));
                found = hookAt(old, actual(old), 0, c.strings.get(0), shown, -1, shown);
                List<Method> posts = new ArrayList<>();
                for (Method m : tumblrMethods())
                    if (!isStatic(m) && m.getDefiningClass().equals(old.getDefiningClass()) && descriptor(m).equals("(Lcom/tumblr/model/PostData;)V")) posts.add(m);
                Method post = unique(posts, "the tag screen's method that takes its post");
                List<Integer> handed = post == null ? List.of() : List.of(parameter(post, -1), parameter(post, 0));
                found = post != null && hookAt(post, actual(post), 0, c.strings.get(2), handed, -1, handed) && found;
            }
            capability(c.callee, found);
        }

        /**
         * Plain post text. The rule's text is in one method, the one that puts a paragraph's formats
         * on its text, and that method's one list goes through the formats hook first thing. The
         * class it's in makes a typeface in two methods, each right after a paragraph's style
         * answers its font, and both hand the style and the font to the font hook in between, its
         * answer cast back to the font.
         */
        void plainPostText(Contract c) {
            String fontHook = c.strings.get(0), formatsHook = c.strings.get(1), failure = c.strings.get(2), list = "Ljava/util/List;";
            List<Method> formatters = new ArrayList<>();
            for (Method m : tumblrMethods()) if (clean.texts.getOrDefault(m.toString(), Set.of()).stream().anyMatch(t -> t.startsWith(failure))) formatters.add(m);
            Method formatter = unique(formatters, "the method that puts formats on post text");
            if (formatter == null) { capability(c.callee, false); return; }
            List<Integer> lists = new ArrayList<>();
            for (int k = 0; k < formatter.getParameterTypes().size(); k++) if (list.contentEquals(formatter.getParameterTypes().get(k))) lists.add(parameter(formatter, k));
            boolean found = lists.size() == 1;
            if (!found) fail("the post text formatter " + formatter + " takes " + lists.size() + " lists, expected 1");
            else found = hookAt(formatter, actual(formatter), 0, formatsHook, lists, lists.get(0), lists);

            Set<String> drawers = new HashSet<>();
            int typefaces = 0;
            for (Method m : clean.classes.get(formatter.getDefiningClass()).getMethods()) {
                if (m.getImplementation() == null) continue;
                List<Instruction> was = instructions(m);
                for (int k = 0; k < was.size(); k++) {
                    MethodReference made = called(was.get(k));
                    if (was.get(k).getOpcode() != Opcode.INVOKE_STATIC || made == null || !made.getReturnType().equals("Landroid/graphics/Typeface;")
                            || made.getParameterTypes().size() != 2 || !"Landroid/content/Context;".contentEquals(made.getParameterTypes().get(0))
                            || !made.getParameterTypes().get(1).toString().startsWith("Lcom/tumblr/font/")) continue;
                    typefaces++;
                    drawers.add(m.toString());
                    found &= paragraphFont(m, k, made.getParameterTypes().get(1).toString(), fontHook);
                }
            }
            if (typefaces != 2 || drawers.size() != 2) {
                fail("post text makes " + typefaces + " typefaces in " + drawers.size() + " methods, expected 2 in 2");
                found = false;
            }
            capability(c.callee, found);
        }

        /**
         * Fill in Y/N. The class with [plainPostText]'s formatter makes a paragraph's text in its one
         * instance method that takes a TextBlock and answers a Spannable: it gets the platform's
         * Spannable factory once and has it make the text. The factory goes through the hook with
         * the block right after it's got, the answer back in the factory's register.
         */
        void readerName(Contract c) {
            String hook = c.strings.get(0), failure = c.strings.get(1), factory = "Landroid/text/Spannable$Factory;";
            List<Method> formatters = new ArrayList<>();
            for (Method m : tumblrMethods()) if (clean.texts.getOrDefault(m.toString(), Set.of()).stream().anyMatch(t -> t.startsWith(failure))) formatters.add(m);
            Method formatter = unique(formatters, "the method that puts formats on post text");
            if (formatter == null) { capability(c.callee, false); return; }
            List<Method> makers = new ArrayList<>();
            for (Method m : clean.classes.get(formatter.getDefiningClass()).getMethods()) if (m.getImplementation() != null && !isStatic(m)
                    && descriptor(m).equals("(Lcom/tumblr/rumblr/model/post/blocks/TextBlock;)Landroid/text/Spannable;")) makers.add(m);
            Method maker = unique(makers, "the method that makes a paragraph's text");
            if (maker == null) { capability(c.callee, false); return; }
            List<Instruction> was = instructions(maker);
            List<Integer> gets = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (isCall(was.get(k), factory, "getInstance", "()" + factory)) gets.add(k);
            Instruction landed = gets.size() == 1 ? get(was, gets.get(0) + 1) : null;
            int held = landed != null && landed.getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(landed) : -1;
            int block = parameter(maker, 0);
            if (held < 0 || held == block || held > 15 || block > 15) {
                fail(hook + ": a paragraph's text doesn't keep the one factory it gets in " + maker);
                capability(c.callee, false);
                return;
            }
            capability(c.callee, hookAt(maker, actual(maker), gets.get(0) + 2, hook, List.of(held, block), held, List.of(held)));
        }

        /** One of [plainPostText]'s fonts: the typeface call [make] of [old] takes a font of [type] its paragraph's style just answered, through [hook]. */
        boolean paragraphFont(Method old, int make, String type, String hook) {
            List<Instruction> was = instructions(old);
            Instruction asked = get(was, make - 2), landed = get(was, make - 1);
            MethodReference answers = called(asked);
            int font = landed != null && landed.getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(landed) : -1;
            int style = answers != null && asked.getOpcode() == Opcode.INVOKE_VIRTUAL && descriptor(answers).equals("()" + type)
                    ? arguments(asked).get(0) : -1;
            if (font < 0 || style < 0 || style == font || font > 15 || style > 15 || arguments(was.get(make)).get(1) != font) {
                fail(hook + ": a paragraph's typeface isn't made of the font its style answers in " + old);
                return false;
            }
            Method m = actual(old);
            if (!hookAt(old, m, make, hook, List.of(style, font), font, List.of(style, font))) return false;
            int at = callSites(instructions(m), hook).get(0);
            Instruction cast = get(instructions(m), at + 2);
            if (!movesTo(cast, font, Opcode.CHECK_CAST) || !type.equals(String.valueOf(reference(cast)))) {
                fail(hook + "'s answer isn't cast back to " + type + " in " + m);
                return false;
            }
            remove(m, at + 2, at + 3);
            return true;
        }

        /**
         * One blog search screen's color method, the one in its class that sets the hint color and
         * tints a drawable: the tint is the text color at 20%, and it goes through the hook with the
         * box's drawable and the text color on its way into setTint.
         */
        boolean searchBoxHook(String type, String boxHook, String what) {
            ClassDef screen = clean.classes.get(type);
            List<Method> colors = new ArrayList<>();
            if (screen != null) for (Method m : screen.getMethods()) if (m.getImplementation() != null && !isStatic(m) && descriptor(m).equals("(I)V")
                    && instructions(m).stream().anyMatch(i -> isCall(i, "Landroid/graphics/drawable/Drawable;", "setTint", "(I)V"))
                    && instructions(m).stream().anyMatch(i -> isCall(i, "Landroid/widget/TextView;", "setHintTextColor", "(I)V"))) colors.add(m);
            Method color = unique(colors, what + "'s color method");
            if (color == null) return false;
            List<Instruction> was = instructions(color);
            List<Integer> tints = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (isCall(was.get(k), "Landroid/graphics/drawable/Drawable;", "setTint", "(I)V")) tints.add(k);
            int set = tints.size() == 1 ? tints.get(0) : -1;
            Instruction mutated = get(was, set - 4), strength = get(was, set - 3), fade = get(was, set - 2), faded = get(was, set - 1);
            MethodReference fader = called(fade);
            int box = mutated != null && mutated.getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(mutated) : -1;
            int tint = faded != null && faded.getOpcode() == Opcode.MOVE_RESULT ? firstRegister(faded) : -1;
            List<Integer> fadeArgs = fader == null ? List.of() : arguments(fade);
            int text = fadeArgs.size() == 2 ? fadeArgs.get(0) : -1;
            boolean shaped = set >= 5 && box >= 0 && tint >= 0 && text >= 0
                    && isCall(get(was, set - 5), "Landroid/graphics/drawable/Drawable;", "mutate", "()Landroid/graphics/drawable/Drawable;")
                    && strength.getOpcode() == Opcode.CONST && strength instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == 0x3e4ccccd
                    && fade.getOpcode() == Opcode.INVOKE_STATIC && descriptor(fader).equals("(IF)I") && fadeArgs.get(1) == firstRegister(strength)
                    && arguments(was.get(set)).equals(List.of(box, tint)) && box != tint && box != text && tint != text
                    && box < 16 && tint < 16 && text < 16;
            if (!shaped) { fail(boxHook + ": " + what + "'s box tint isn't the text color at 20% in " + color); return false; }
            return hookAt(color, actual(color), set, boxHook, List.of(box, text, tint), tint, List.of(box, text, tint));
        }

        /**
         * The one call in [old] to the post's [name] answer, its move-result and then [test] on it:
         * the hook takes that answer right after it lands and gives its own back in the same register.
         */
        boolean answerHook(Method old, String post, String name, Opcode test, String hook) {
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            List<Integer> reads = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (isCall(was.get(k), post, name, "()Z")) reads.add(k);
            int read = reads.size() == 1 ? reads.get(0) : -1;
            Instruction moved = read < 0 ? null : get(was, read + 1), branch = read < 0 ? null : get(was, read + 2);
            int answer = moved != null && moved.getOpcode() == Opcode.MOVE_RESULT ? firstRegister(moved) : -1;
            if (answer < 0 || answer >= 16 || branch == null || branch.getOpcode() != test || firstRegister(branch) != answer) {
                fail(hook + ": " + post + "->" + name + " no longer decides the branch right after it in " + old);
                return false;
            }
            return hookAt(old, actual(old), read + 2, hook, List.of(answer), answer, List.of(answer));
        }

        /**
         * Unfold long text. The post row composer's read of the author's cut and the post card
         * binder's read of whether a post was opened each go through their hook right after Tumblr
         * reads them. The blog description hands itself to its hook right after its text is set,
         * when its one flag is the one its height runnable returns on. The Tumblr TV card's tap method
         * and the reply preview's setText hand theirs over first thing. The patch refuses a build
         * where any of these changed, so the shape here is every check it makes.
         */
        void longText(Contract c) {
            List<String> s = c.strings;
            String post = s.get(6), item = s.get(8), expandable = s.get(9), text = "Landroid/widget/TextView;";
            String setText = "(Ljava/lang/CharSequence;Landroid/widget/TextView$BufferType;)V";
            List<Method> builders = new ArrayList<>(), checks = new ArrayList<>();
            ClassDef composer = clean.classes.get(s.get(5)), binder = clean.classes.get(s.get(7));
            if (composer != null) for (Method m : composer.getMethods()) if (m.getImplementation() != null && !isStatic(m)
                    && instructions(m).stream().anyMatch(i -> isCall(i, post, "f2", "()Z"))) builders.add(m);
            if (binder != null) for (Method m : binder.getMethods()) if (m.getImplementation() != null && !isStatic(m)
                    && descriptor(m).equals("(" + item + ")Z") && instructions(m).stream().anyMatch(i -> isCall(i, post, "k2", "()Z"))) checks.add(m);
            boolean found = answerHook(unique(builders, "the post row composer's read of the author's cut"), post, "f2", Opcode.IF_EQZ, s.get(0));
            found &= answerHook(unique(checks, "the post card binder's height cut check"), post, "k2", Opcode.IF_NEZ, s.get(1));

            ClassDef view = clean.classes.get(expandable);
            List<Method> described = new ArrayList<>();
            List<String> flags = new ArrayList<>();
            if (view != null) {
                for (Field f : view.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals("Z")) flags.add(f.getName());
                for (Method m : view.getMethods()) if (m.getImplementation() != null && !isStatic(m) && m.getName().equals("setText")
                        && descriptor(m).equals(setText)) described.add(m);
            }
            Method description = unique(described, "the blog description's setText");
            boolean shaped = false;
            if (description != null && flags.size() == 1) {
                List<Instruction> was = instructions(description);
                int self = parameter(description, -1);
                Instruction made = get(was, 1);
                ClassDef runnable = made != null && made.getOpcode() == Opcode.NEW_INSTANCE ? clean.classes.get(String.valueOf(reference(made))) : null;
                Method run = null;
                if (runnable != null) for (Method m : runnable.getMethods()) if (m.getName().equals("run") && descriptor(m).equals("()V") && m.getImplementation() != null) run = m;
                MethodReference asked = run == null ? null : instructions(run).stream().filter(i -> i.getOpcode() == Opcode.INVOKE_STATIC)
                        .findFirst().map(FeatureCheck::called).orElse(null);
                Method accessor = null;
                if (asked != null && asked.getDefiningClass().equals(expandable) && descriptor(asked).equals("(" + expandable + ")Z"))
                    for (Method m : view.getMethods()) if (m.getName().equals(asked.getName()) && descriptor(m).equals(descriptor(asked)) && isStatic(m)) accessor = m;
                List<Instruction> reads = accessor == null || accessor.getImplementation() == null ? List.of() : instructions(accessor);
                shaped = isCall(get(was, 0), text, "setText", setText) && get(was, 0).getOpcode() == Opcode.INVOKE_SUPER
                        && arguments(get(was, 0)).get(0) == self
                        && reads.size() == 2 && reads.get(0).getOpcode() == Opcode.IGET_BOOLEAN && field(reads.get(0)) != null
                        && field(reads.get(0)).getName().equals(flags.get(0)) && reads.get(1).getOpcode() == Opcode.RETURN
                        && firstRegister(reads.get(1)) == firstRegister(reads.get(0));
                if (shaped) found &= hookAt(description, actual(description), 1, s.get(2), List.of(self), -1, List.of(self));
            }
            if (!shaped) { fail(s.get(2) + ": the blog description no longer sets its text and then a height its one flag skips"); found = false; }

            ClassDef card = clean.classes.get(s.get(10));
            Set<String> texts = new HashSet<>();
            List<Method> taps = new ArrayList<>();
            if (card != null) {
                for (Field f : card.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals(text)) texts.add(f.getName());
                for (Method m : card.getMethods()) {
                    if (m.getImplementation() == null || isStatic(m) || !m.getReturnType().equals("V") || m.getParameterTypes().size() != 1) continue;
                    List<Instruction> was = instructions(m);
                    Set<String> read = new HashSet<>();
                    for (Instruction i : was) { FieldReference f = field(i); if (f != null && f.getDefiningClass().equals(s.get(10)) && f.getType().equals(text)) read.add(f.getName()); }
                    if (texts.size() == 2 && read.equals(texts) && was.stream().filter(i -> isCall(i, "Landroid/view/View;", "setOnClickListener",
                            "(Landroid/view/View$OnClickListener;)V")).count() == 2) taps.add(m);
                }
            }
            Method tap = unique(taps, "the Tumblr TV card's taps on its caption and more link");
            found &= tap != null && hookAt(tap, actual(tap), 0, s.get(3), List.of(parameter(tap, -1)), -1, List.of(parameter(tap, -1)));

            ClassDef preview = clean.classes.get(s.get(11));
            List<Method> previews = new ArrayList<>();
            if (preview != null) for (Method m : preview.getMethods()) if (m.getImplementation() != null && !isStatic(m)
                    && m.getName().equals("setText") && descriptor(m).equals(setText)
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.INVOKE_SUPER && isCall(i, text, "setText", setText))) previews.add(m);
            Method note = unique(previews, "the reply preview's setText");
            found &= note != null && hookAt(note, actual(note), 0, s.get(4), List.of(parameter(note, -1)), -1, List.of(parameter(note, -1)));
            capability(c.callee, found);
        }

        /**
         * Hide the side menu's row hooks. The side menu's builder is the one no-argument instance
         * method returning a List that reads Home's label (s5). Explore, Communities, Activity and
         * TumblrMart (s6 to s9) each read their label and add the row made from it with the next
         * List.add; Go Premium is the last add, of the row a maker of the builder's own class hands
         * back, and that maker reads s10. Each of those five adds becomes its hook (s0 to s4) in
         * place, on the same list and row, and every other add stays Tumblr's.
         */
        void sideMenuRows(Contract c) {
            List<String> s = c.strings;
            String add = "Ljava/util/List;->add(Ljava/lang/Object;)Z";
            List<Method> builders = new ArrayList<>();
            for (ClassDef owner : clean.classes.values()) {
                if (owner.getType().startsWith(OWN)) continue;
                for (Method m : owner.getMethods()) if (m.getImplementation() != null && !isStatic(m) && descriptor(m).equals("()Ljava/util/List;")
                        && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), s.get(5)))) builders.add(m);
            }
            Method old = unique(builders, "the side menu's builder");
            if (old == null) { capability(c.callee, false); return; }
            List<Instruction> was = instructions(old);
            List<Integer> adds = callSites(was, add);
            List<Integer> sites = new ArrayList<>();
            for (int n = 0; n < 4; n++) {
                String label = s.get(6 + n);
                int read = firstIndex(was, 0, i -> i.getOpcode() == Opcode.SGET && names(field(i), label));
                int at = read < 0 ? -1 : adds.stream().filter(a -> a > read).findFirst().orElse(-1);
                if (at < 0) fail("the side menu's builder " + old + " no longer adds a row made from " + label);
                sites.add(at);
            }
            int last = adds.isEmpty() ? -1 : adds.get(adds.size() - 1);
            // 47.4.1.100 hands the maker its arguments as a range.
            Opcode makerCall = last >= 2 ? was.get(last - 2).getOpcode() : null;
            MethodReference maker = makerCall == Opcode.INVOKE_DIRECT || makerCall == Opcode.INVOKE_DIRECT_RANGE ? called(was.get(last - 2)) : null;
            Method made = maker != null && maker.getDefiningClass().equals(old.getDefiningClass()) ? clean.methods.get(maker.toString()) : null;
            boolean premium = made != null && made.getImplementation() != null
                    && instructions(made).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), s.get(10)));
            if (!premium) fail("the side menu's builder " + old + " no longer adds its Go Premium row last");
            sites.add(premium ? last : -1);
            Method m = actual(old);
            boolean found = m != null && !sites.contains(-1);
            for (int n = 0; n < 5 && found; n++) {
                List<Integer> hooked = calls(m, s.get(n), 1);
                int at = sites.get(n);
                Instruction before = was.get(at);
                List<Integer> registers = arguments(before);
                boolean shaped = hooked.size() == 1 && hooked.get(0) == at && registers.size() == 2
                        && movesTo(get(was, at - 1), registers.get(1), Opcode.MOVE_RESULT_OBJECT)
                        && arguments(instructions(m).get(at)).equals(registers);
                if (!shaped) { fail(s.get(n) + " doesn't take over the add of its own row, on the same list and row, in " + m); found = false; break; }
                vouch(m, at, registers);
                edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(at, before);
            }
            if (found && callSites(instructions(m), add).size() != adds.size() - 5) {
                fail("the side menu's builder " + m + " lost a row Hide the side menu doesn't hook");
                found = false;
            }
            capability(c.callee, found);
        }

        /**
         * Text size changes none of Tumblr's code. The settings entry's activity callbacks, which the
         * settings rule holds to Tumblr's application, hand the application and each screen to the
         * extension. Each hook is in the patched APK, static and void, and the entry calls it.
         */
        void textScale(Contract c) {
            String entry = c.strings.get(c.strings.size() - 1);
            ClassDef owner = patched.classes.get(entry);
            boolean found = owner != null;
            if (owner == null) fail("text size: " + entry + " is absent");
            for (String hook : c.strings.subList(0, c.strings.size() - 1)) {
                Method m = patched.methods.get(hook);
                // The entry or a class nested in it, like the activity callbacks it registers.
                boolean called = false;
                String nested = entry.substring(0, entry.length() - 1) + "$";
                for (ClassDef from : patched.classes.values()) if (from.getType().equals(entry) || from.getType().startsWith(nested))
                    for (Method m2 : from.getMethods())
                        if (m2.getImplementation() != null && !callSites(instructions(m2), hook).isEmpty()) called = true;
                if (m == null || !isStatic(m) || !m.getReturnType().equals("V") || !called) {
                    fail("text size hook missing, reshaped or never called from " + entry + ": " + hook);
                    found = false;
                }
            }
            capability(c.callee, found);
        }

        /**
         * A video in a post hands its container and address over right after the binder builds the
         * video's details, and the timeline controls' long-press listener, set up from the controls'
         * inflater, goes through the extension before the controls take it.
         */
        void videoLinkPress(Contract c) {
            String details = c.strings.get(3), container = c.strings.get(4), block = c.strings.get(5);
            List<Method> binders = new ArrayList<>(), inflaters = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                if (isStatic(m)) continue;
                List<Instruction> body = instructions(m);
                if (m.getReturnType().equals("V") && m.getParameterTypes().stream().anyMatch(p -> p.toString().equals(block))
                        && !callSites(body, details).isEmpty() && body.stream().anyMatch(i -> readsContainer(i, container))) binders.add(m);
                if (descriptor(m).equals("(Landroid/content/Context;)Landroid/view/View;")
                        && body.stream().anyMatch(i -> names(field(i), c.strings.get(2)))) inflaters.add(m);
            }
            Method oldBinder = unique(binders, "the post video binder");
            Method inflater = unique(inflaters, "the timeline video controls' inflater");
            Method oldControls = null;
            if (inflater != null) {
                Set<String> setups = new TreeSet<>();
                for (Instruction i : instructions(inflater)) {
                    MethodReference r = called(i);
                    if (r != null && r.getDefiningClass().equals(inflater.getDefiningClass()) && descriptor(r).equals("(Landroid/view/View;)V"))
                        setups.add(r.toString());
                }
                List<Method> found = new ArrayList<>();
                for (String key : setups) if (clean.methods.get(key) != null) found.add(clean.methods.get(key));
                oldControls = setups.size() == 1 ? unique(found, "the controls' setup") : unique(List.of(), "the controls' setup");
            }
            if (oldBinder == null || oldControls == null) { capability(c.callee, false); return; }

            List<Instruction> was = instructions(oldBinder);
            List<Integer> built = callSites(was, details);
            List<Integer> made = built.size() == 1 ? arguments(was.get(built.get(0))) : List.of();
            int address = made.size() == 4 ? made.get(1) : -1;
            int read = address < 0 ? -1 : firstIndex(was, built.get(0) + 1, i -> readsContainer(i, container));
            int holder = read < 0 ? -1 : firstRegister(was.get(read));
            Method binder = actual(oldBinder);
            List<Integer> binds = calls(binder, c.strings.get(0), 1);
            boolean bound = read > 0 && holder != address && !writtenBetween(was, built.get(0) + 1, read, address)
                    && binds.size() == 1 && binds.get(0) == read + 1
                    && arguments(instructions(binder).get(read + 1)).equals(List.of(holder, address));
            if (bound) {
                fallthroughOnly(oldBinder, read + 1, "the video address hook");
                remove(binder, read + 1, read + 2);
                vouch(binder, read + 1, List.of(holder, address));
            } else fail("the video address hook doesn't follow the container read with the container and the address in " + oldBinder);

            List<Instruction> setup = instructions(oldControls);
            List<Integer> sets = new ArrayList<>();
            for (int k = 0; k < setup.size(); k++) {
                MethodReference r = called(setup.get(k));
                if (r != null && r.getName().equals("setOnLongClickListener") && descriptor(r).equals("(Landroid/view/View$OnLongClickListener;)V")) sets.add(k);
            }
            Method controls = actual(oldControls);
            List<Integer> presses = calls(controls, c.strings.get(1), 1);
            List<Integer> passed = sets.size() == 1 ? arguments(setup.get(sets.get(0))) : List.of();
            int listener = passed.size() == 2 ? passed.get(1) : -1;
            boolean pressed = listener >= 0 && presses.size() == 1 && presses.get(0).equals(sets.get(0));
            if (pressed) {
                int at = presses.get(0);
                List<Instruction> body = instructions(controls);
                Instruction set = setup.get(at);
                pressed = arguments(body.get(at)).equals(List.of(listener)) && movesTo(get(body, at + 1), listener, Opcode.MOVE_RESULT_OBJECT)
                        && callIs(get(body, at + 2), set.getOpcode(), String.valueOf(reference(set)), passed.toArray(new Integer[0]));
                if (pressed) {
                    fallthroughOnly(oldControls, at, "the long-press hook");
                    remove(controls, at, at + 2);
                    vouch(controls, at, List.of(listener));
                }
            }
            if (!pressed) fail("the long-press hook doesn't hand the controls' listener through in " + oldControls);
            capability(c.callee, bound && pressed);
        }

        /**
         * Each return of the image size chooser hands the image's sizes, its pick and the width
         * asked for through the hook, whose answer is cast back to Tumblr's image size and
         * returned, and Tumblr's image size answers the extension's bridge with its own getters.
         */
        /** The overlay's tap handler: read the callback, skip when it's null, call it, return. */
        static boolean feedVideoTapShape(Method m) {
            List<Opcode> steps = new ArrayList<>();
            for (Instruction i : instructions(m)) steps.add(i.getOpcode());
            return steps.equals(List.of(Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_INTERFACE, Opcode.RETURN_VOID));
        }

        /**
         * A tap on a feed video's overlay asks the extension before Tumblr's callback runs, leaves
         * the answer in the view parameter Tumblr never reads, and jumps to the handler's return
         * when the video started. The overlay answers every method of the extension's bridge.
         */
        void feedVideoTap(Contract c) {
            String hook = c.strings.get(0), face = c.strings.get(3);
            List<Method> setups = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                List<Instruction> body = instructions(m);
                if (body.stream().anyMatch(i -> names(field(i), c.strings.get(1)))
                        && body.stream().anyMatch(i -> names(field(i), c.strings.get(2)))) setups.add(m);
            }
            Method setup = unique(setups, "the feed video overlay's setup");
            if (setup == null) { capability(c.callee, false); return; }
            String overlay = setup.getDefiningClass();
            List<Method> taps = new ArrayList<>();
            for (Method m : clean.classes.get(overlay).getMethods())
                if (isStatic(m) && m.getImplementation() != null && descriptor(m).equals("(" + overlay + "Landroid/view/View;)V")
                        && feedVideoTapShape(m)) taps.add(m);
            Method old = unique(taps, "the feed video overlay's tap handler");
            if (old == null) { capability(c.callee, false); return; }
            int self = parameter(old, 0), spare = parameter(old, 1);
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            List<Instruction> body = m == null ? List.of() : instructions(m);
            boolean hooked = sites.size() == 1 && sites.get(0) == 0 && arguments(body.get(0)).equals(List.of(self))
                    && movesTo(get(body, 1), spare, Opcode.MOVE_RESULT) && movesTo(get(body, 2), spare, Opcode.IF_NEZ)
                    && target(m, 2) == 6;
            if (hooked) {
                remove(m, 0, 3);
                vouch(m, 0, List.of(self));
            } else fail("the feed video tap hook doesn't lead the overlay's tap handler in " + old);
            ClassDef bridge = patched.classes.get(face);
            boolean answers = implementsBridge(overlay, face) && bridge.getMethods().iterator().hasNext();
            if (answers) for (Method declared : bridge.getMethods()) {
                Method own = patched.methods.get(overlay + "->" + declared.getName() + descriptor(declared));
                answers &= AccessFlags.ABSTRACT.isSet(declared.getAccessFlags()) && own != null && own.getImplementation() != null
                        && AccessFlags.PUBLIC.isSet(own.getAccessFlags()) && !isStatic(own);
            }
            if (!answers) fail(overlay + " doesn't answer every method of " + face);
            capability(c.callee, hooked && answers);
        }

        void imageSizes(Contract c) {
            String size = c.strings.get(1), info = c.strings.get(2), face = c.strings.get(3);
            List<Method> choosers = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                List<? extends CharSequence> p = m.getParameterTypes();
                if (isStatic(m) && m.getReturnType().equals(size) && p.size() == 5 && p.get(1).toString().equals("I")
                        && p.get(2).toString().equals("I") && p.get(3).toString().equals(info) && p.get(4).toString().equals("Z")) choosers.add(m);
            }
            Method old = unique(choosers, "the image size chooser");
            if (old == null) { capability(c.callee, false); return; }
            List<Instruction> was = instructions(old);
            MethodReference listed = called(get(was, 0));
            Instruction stored = get(was, 1);
            int sizes = listed != null && listed.getDefiningClass().equals(info) && descriptor(listed).equals("()Ljava/util/List;")
                    && stored != null && stored.getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(stored) : -1;
            int width = parameter(old, 1);
            List<Integer> returns = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (was.get(k).getOpcode() == Opcode.RETURN_OBJECT) returns.add(k);
            Method m = actual(old);
            List<Integer> hooks = calls(m, c.strings.get(0), returns.size());
            boolean picks = m != null && sizes >= 0 && !returns.isEmpty() && hooks.size() == returns.size()
                    && !writtenBetween(was, 2, was.size(), sizes) && !writtenBetween(was, 0, was.size(), width);
            List<Instruction> body = picks ? instructions(m) : List.of();
            for (int k = 0; picks && k < returns.size(); k++) {
                int r = returns.get(k), at = r + 3 * k, pick = firstRegister(was.get(r));
                Instruction cast = get(body, at + 2);
                picks = hooks.get(k) == at && pick != sizes && pick != width
                        && arguments(body.get(at)).equals(List.of(sizes, pick, width))
                        && movesTo(get(body, at + 1), pick, Opcode.MOVE_RESULT_OBJECT)
                        && movesTo(cast, pick, Opcode.CHECK_CAST) && reference(cast) instanceof TypeReference t && t.getType().equals(size)
                        && movesTo(get(body, at + 3), pick, Opcode.RETURN_OBJECT);
                if (picks) {
                    fallthroughOnly(old, r, "the image size hook");
                    remove(m, at, at + 3);
                    vouch(m, at, List.of(sizes, pick, width));
                }
            }
            if (!picks) fail("the image size hooks don't hand the sizes, the pick and the width through at every return of " + old);
            ClassDef bridge = patched.classes.get(face);
            boolean answers = implementsBridge(size, face) && bridge.getMethods().iterator().hasNext();
            if (answers) for (Method declared : bridge.getMethods()) {
                Method own = patched.methods.get(size + "->" + declared.getName() + descriptor(declared));
                answers &= AccessFlags.ABSTRACT.isSet(declared.getAccessFlags()) && own != null && own.getImplementation() != null
                        && AccessFlags.PUBLIC.isSet(own.getAccessFlags()) && !isStatic(own);
            }
            if (!answers) fail(size + " doesn't answer every getter of " + face + " with its own public getter");
            capability(c.callee, picks && answers);
        }

        /**
         * Tumblr's post row composer hands a post it didn't cut and the post's own rows to the
         * extension, and draws a shorter answer as its own cut with its Read more row under it. Its
         * block row answers the extension's bridge with its blocks.
         */
        void longPostRows(Contract c) {
            String composer = c.strings.get(1), screen = c.strings.get(4), row = c.strings.get(3), face = c.strings.get(5);
            boolean rows = postRows(c.strings.get(0), composer, c.strings.get(2), screen);
            boolean bridge = immutableBridge(row, face, "hushBlocks", "Ljava/util/List;", "a", "Lcom/google/common/collect/ImmutableList;", Opcode.IGET_OBJECT);
            if (!bridge) fail(row + " doesn't answer " + face + " with its own list of blocks");
            capability(c.callee, rows && bridge);
        }

        /**
         * Read more under a post the post hook cut opens the post in place. The Read more binder's row
         * bind hands its button and timeline item to the first hook right before it makes the
         * button's listener, and the binder's tap asks the second first thing, returning on yes. The
         * binder answers the extension's bridge with the screen it hands taps to while it has no
         * trail entry id, the timeline item's base class answers its bridge with its post, and the
         * timeline screen answers its bridge by marking the item's post opened for Tumblr's own cut,
         * taking the item out of its adapter and back in, then redrawing. The patch skips a binder,
         * card, timeline or post that changed shape, so such a clean APK only requires the
         * capability off. The shape here is every check the patch makes.
         */
        void longPostExpand(Contract c) {
            List<String> s = c.strings;
            String binder = s.get(2), screen = s.get(3), holder = s.get(4), item = s.get(5), card = s.get(6), timeline = s.get(7),
                    adapter = s.get(8), graywater = s.get(9), recycler = s.get(10), binderFace = s.get(11), itemFace = s.get(12),
                    timelineFace = s.get(13), post = s.get(14), postBase = s.get(15), capped = s.get(16);
            String view = "Landroid/view/View;", list = "Ljava/util/List;", object = "Ljava/lang/Object;", string = STRING_TYPE,
                    timelineable = "Lcom/tumblr/rumblr/model/Timelineable;";
            ClassDef cd = clean.classes.get(binder), host = clean.classes.get(timeline), base = clean.classes.get(card), items = clean.classes.get(item);
            boolean classes = cd != null && host != null && base != null && items != null && !AccessFlags.INTERFACE.isSet(cd.getAccessFlags())
                    && !AccessFlags.INTERFACE.isSet(host.getAccessFlags()) && !AccessFlags.INTERFACE.isSet(base.getAccessFlags())
                    && card.equals(items.getSuperclass()) && host.getInterfaces().contains(screen)
                    && !cd.getInterfaces().contains(binderFace) && !base.getInterfaces().contains(itemFace) && !host.getInterfaces().contains(timelineFace)
                    && hasField(clean, binder, "b", screen, AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && hasField(clean, binder, "d", string, 0, AccessFlags.STATIC.getValue())
                    && !declares(cd, "hushReadMoreScreen") && !declares(base, "hushPost") && !declares(host, "hushExpandPost")
                    && hasPublic(base, "l", "()" + timelineable);
            Method tap = classes ? single(cd, m -> !isStatic(m) && descriptor(m).equals("(" + view + ")V") && m.getImplementation() != null
                    && instructions(m).stream().filter(i -> i.getOpcode() == Opcode.INVOKE_INTERFACE
                            && isCall(i, screen, "r3", "(" + view + string + ")V")).count() == 1) : null;
            Method entry = classes ? single(cd, m -> isStatic(m) && descriptor(m).equals("(" + binder + view + ")V")) : null;
            Method bind = classes ? single(cd, m -> !isStatic(m) && descriptor(m).equals("(" + item + holder + list + "I)V")) : null;
            if (tap == null || entry == null || bind == null) { capability(c.callee, false); return; }

            // The tap: reads the binder's screen first and its entry id somewhere, with a free local for the answer.
            List<Instruction> tapped = instructions(tap);
            int self = parameter(tap, -1), clicked = parameter(tap, 0);
            boolean scratch = false;
            for (int r = 0; r < self && !scratch; r++) scratch = deadAt(tap, 0, r);
            Instruction first = get(tapped, 0);
            boolean tapShaped = first != null && fieldIs(first, Opcode.IGET_OBJECT, binder + "->b:" + screen, firstRegister(first), self)
                    && tapped.stream().anyMatch(i -> i.getOpcode() == Opcode.IGET_OBJECT && (binder + "->d:" + string).equals(String.valueOf(reference(i))))
                    && self < 16 && clicked < 16 && scratch;

            // The tap's entry: the static step the button's listener calls, which only calls the tap.
            List<Instruction> entered = instructions(entry);
            boolean entryShaped = entered.size() == 2 && entered.get(1).getOpcode() == Opcode.RETURN_VOID
                    && callIs(entered.get(0), Opcode.INVOKE_DIRECT, tap.toString(), parameter(entry, 0), parameter(entry, 1));

            // The row bind: takes the row's button and, straight on with the button and the item untouched, makes its listener.
            List<Instruction> bound = instructions(bind);
            int shownItem = parameter(bind, 0);
            List<Integer> takes = new ArrayList<>();
            for (int k = 0; k < bound.size(); k++)
                if (bound.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && isCall(bound.get(k), holder, "f1", "()Landroid/widget/Button;")) takes.add(k);
            int take = takes.size() == 1 ? takes.get(0) : -1;
            Instruction moved = take >= 0 ? get(bound, take + 1) : null;
            int held = moved != null && moved.getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(moved) : -1;
            int made = held >= 0 ? listenerAt(bound, held, entry.toString()) : -1;
            boolean bindShaped = made > take + 1 && endsOnce(bound) && straight(bind, take + 1, made) && !writtenBetween(bound, take + 2, made, held)
                    && !overwritten(bind, shownItem, made) && held < 16 && shownItem < 16 && held != shownItem;

            // The timeline hands out its list's adapter, a Graywater adapter that takes an item out and back in quietly.
            ClassDef subclass = clean.classes.get(adapter), above = clean.classes.get(graywater), recycled = clean.classes.get(recycler);
            boolean adapterShaped = single(host, m -> m.getName().equals("t5") && descriptor(m).equals("()" + adapter) && !isStatic(m)
                            && !AccessFlags.PRIVATE.isSet(m.getAccessFlags()) && !AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) != null
                    && subclass != null && graywater.equals(subclass.getSuperclass()) && above != null && recycler.equals(above.getSuperclass())
                    && hasPublic(above, "f0", "()" + list) && hasPublic(above, "y0", "(IZ)" + object)
                    && hasPublic(above, "V", "(I" + object + "Z)V") && recycled != null && hasPublic(recycled, "x", "()V");

            // The item's post drops Tumblr's own cut through a plain setter of the flag its cut check reads, the base reads the server's cut, and the capped card is an item.
            ClassDef posted = clean.classes.get(post), based = clean.classes.get(postBase), cappedItem = clean.classes.get(capped);
            FieldReference lifted = posted == null ? null : movedFlag(posted, "p2", "(Z)V", Opcode.IPUT_BOOLEAN, Opcode.RETURN_VOID);
            boolean cutShaped = based != null && cappedItem != null && lifted != null && postBase.equals(posted.getSuperclass())
                    && item.equals(cappedItem.getSuperclass())
                    && lifted.equals(movedFlag(posted, "k2", "()Z", Opcode.IGET_BOOLEAN, Opcode.RETURN))
                    && movedFlag(based, "G1", "()Z", Opcode.IGET_BOOLEAN, Opcode.RETURN) != null;
            if (!tapShaped || !entryShaped || !bindShaped || !adapterShaped || !cutShaped) { capability(c.callee, false); return; }

            boolean shown = hookAt(bind, actual(bind), made, s.get(0), List.of(held, shownItem), -1, List.of(held));
            if (!shown) fail("the Read more row's bind doesn't hand its button and item to " + s.get(0) + " right before the button's listener");
            boolean asked = guardFirst(tap, s.get(1), List.of(self, clicked), 1, RETURN_NOTHING);
            boolean screens = answersScreen(binder, binderFace, screen);
            if (!screens) fail(binder + " doesn't answer " + binderFace + " with the screen it hands a tap to, and null for a trail entry");
            boolean posts = covariantBridge(card, itemFace, "hushPost", object, clean.methods.get(card + "->l()" + timelineable));
            if (!posts) fail(card + " doesn't answer " + itemFace + " with its post");
            boolean expands = implementsBridge(timeline, timelineFace) && expandsInPlace(timeline, adapter, graywater, recycler, card, post, postBase, capped);
            if (!expands) fail(timeline + " doesn't answer " + timelineFace + " by building the item again where it is in its adapter");
            capability(c.callee, shown && asked && screens && posts && expands);
        }

        /**
         * The binder's bridge: its entry id, and when that's null its screen, else null. Both fields
         * are the binder's own, as the clean binder declares them.
         */
        boolean answersScreen(String binder, String face, String screen) {
            String key = binder + "->hushReadMoreScreen()Ljava/lang/Object;";
            Method m = clean.methods.containsKey(key) ? null : actual(key);
            List<Instruction> b = m == null ? List.of() : instructions(m);
            int self = m == null ? -1 : parameter(m, -1);
            return implementsBridge(binder, face) && m != null && !isStatic(m) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                    && m.getImplementation().getTryBlocks().isEmpty() && b.size() == 6
                    && hasField(patched, binder, "b", screen, AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue(), AccessFlags.STATIC.getValue())
                    && hasField(patched, binder, "d", STRING_TYPE, 0, AccessFlags.STATIC.getValue())
                    && fieldIs(b.get(0), Opcode.IGET_OBJECT, binder + "->d:" + STRING_TYPE, 0, self)
                    && movesTo(b.get(1), 0, Opcode.IF_NEZ) && target(m, 1) == 4
                    && fieldIs(b.get(2), Opcode.IGET_OBJECT, binder + "->b:" + screen, 0, self) && movesTo(b.get(3), 0, Opcode.RETURN_OBJECT)
                    && literalIs(b.get(4), Opcode.CONST_4, 0, 0) && movesTo(b.get(5), 0, Opcode.RETURN_OBJECT);
        }

        /**
         * The timeline's bridge: its adapter's items and the item's place in them, then, for a card
         * item that isn't capped whose post the server didn't cut, the post marked opened so Tumblr's
         * own cut drops, the item taken out and put back at that place without telling the list, and
         * the list redrawn. False when there's no adapter, the item isn't in it, or it's refused.
         */
        boolean expandsInPlace(String timeline, String adapter, String graywater, String recycler, String card, String post, String postBase,
                String capped) {
            String key = timeline + "->hushExpandPost(Ljava/lang/Object;)Z";
            Method m = clean.methods.containsKey(key) ? null : actual(key);
            List<Instruction> b = m == null ? List.of() : instructions(m);
            return m != null && !isStatic(m) && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && m.getImplementation().getRegisterCount() == 6
                    && m.getImplementation().getTryBlocks().isEmpty() && b.size() == 32 && parameter(m, -1) == 4
                    && callIs(b.get(0), Opcode.INVOKE_VIRTUAL, timeline + "->t5()" + adapter, 4)
                    && movesTo(b.get(1), 0, Opcode.MOVE_RESULT_OBJECT) && movesTo(b.get(2), 0, Opcode.IF_EQZ) && target(m, 2) == 30
                    && callIs(b.get(3), Opcode.INVOKE_VIRTUAL, graywater + "->f0()Ljava/util/List;", 0)
                    && movesTo(b.get(4), 1, Opcode.MOVE_RESULT_OBJECT)
                    && callIs(b.get(5), Opcode.INVOKE_INTERFACE, "Ljava/util/List;->indexOf(Ljava/lang/Object;)I", 1, 5)
                    && movesTo(b.get(6), 1, Opcode.MOVE_RESULT) && movesTo(b.get(7), 1, Opcode.IF_LTZ) && target(m, 7) == 30
                    && fieldIsType(b.get(8), Opcode.INSTANCE_OF, capped, 2, 5) && movesTo(b.get(9), 2, Opcode.IF_NEZ) && target(m, 9) == 30
                    && fieldIsType(b.get(10), Opcode.INSTANCE_OF, card, 2, 5) && movesTo(b.get(11), 2, Opcode.IF_EQZ) && target(m, 11) == 30
                    && moveIs(b.get(12), Opcode.MOVE_OBJECT, 2, 5) && fieldIsType(b.get(13), Opcode.CHECK_CAST, card, 2, -1)
                    && callIs(b.get(14), Opcode.INVOKE_VIRTUAL, card + "->l()Lcom/tumblr/rumblr/model/Timelineable;", 2)
                    && movesTo(b.get(15), 2, Opcode.MOVE_RESULT_OBJECT)
                    && fieldIsType(b.get(16), Opcode.INSTANCE_OF, post, 3, 2) && movesTo(b.get(17), 3, Opcode.IF_EQZ) && target(m, 17) == 30
                    && fieldIsType(b.get(18), Opcode.CHECK_CAST, post, 2, -1)
                    && callIs(b.get(19), Opcode.INVOKE_VIRTUAL, postBase + "->G1()Z", 2)
                    && movesTo(b.get(20), 3, Opcode.MOVE_RESULT) && movesTo(b.get(21), 3, Opcode.IF_NEZ) && target(m, 21) == 30
                    && literalIs(b.get(22), Opcode.CONST_4, 3, 1) && callIs(b.get(23), Opcode.INVOKE_VIRTUAL, post + "->p2(Z)V", 2, 3)
                    && literalIs(b.get(24), Opcode.CONST_4, 2, 0)
                    && callIs(b.get(25), Opcode.INVOKE_VIRTUAL, graywater + "->y0(IZ)Ljava/lang/Object;", 0, 1, 2)
                    && callIs(b.get(26), Opcode.INVOKE_VIRTUAL, graywater + "->V(ILjava/lang/Object;Z)V", 0, 1, 5, 2)
                    && callIs(b.get(27), Opcode.INVOKE_VIRTUAL, recycler + "->x()V", 0)
                    && literalIs(b.get(28), Opcode.CONST_4, 0, 1) && movesTo(b.get(29), 0, Opcode.RETURN)
                    && literalIs(b.get(30), Opcode.CONST_4, 0, 0) && movesTo(b.get(31), 0, Opcode.RETURN);
        }

        /** The one boolean of [cd] that its public [name] of [shape] only moves with [moves], then [exits], or null. */
        static FieldReference movedFlag(ClassDef cd, String name, String shape, Opcode moves, Opcode exits) {
            Method m = hasPublic(cd, name, shape) ? single(cd, x -> x.getName().equals(name) && descriptor(x).equals(shape)) : null;
            List<Instruction> b = m == null ? List.of() : instructions(m);
            return b.size() == 2 && b.get(0).getOpcode() == moves && b.get(1).getOpcode() == exits
                    && reference(b.get(0)) instanceof FieldReference f && f.getDefiningClass().equals(cd.getType()) && f.getType().equals("Z")
                    ? f : null;
        }

        /** The one method of [cd] with code that passes [test], or null. */
        static Method single(ClassDef cd, java.util.function.Predicate<Method> test) {
            Method found = null;
            int count = 0;
            for (Method m : cd.getMethods()) if (test.test(m)) { found = m; count++; }
            return count == 1 && found.getImplementation() != null ? found : null;
        }

        /** Whether [cd] declares any method named [name]. */
        static boolean declares(ClassDef cd, String name) {
            for (Method m : cd.getMethods()) if (m.getName().equals(name)) return true;
            return false;
        }

        /** Whether [cd] declares a public instance [name] with code, of [shape]. */
        static boolean hasPublic(ClassDef cd, String name, String shape) {
            for (Method m : cd.getMethods())
                if (m.getName().equals(name) && descriptor(m).equals(shape) && !isStatic(m) && AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                        && !AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) return true;
            return false;
        }

        /** Whether [body] leaves only through the return-void at its end. */
        static boolean endsOnce(List<Instruction> body) {
            Set<Opcode> exits = Set.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW);
            return body.size() > 1 && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_VOID
                    && body.stream().filter(i -> exits.contains(i.getOpcode())).count() == 1;
        }

        /** Whether each instruction of [m] after [from] up to [to] is reached only by stepping from the one before it. */
        boolean straight(Method m, int from, int to) {
            if (from < 0) return false;
            for (int k = from + 1; k <= to; k++) if (!onlyFrom(m, k, k - 1)) return false;
            return true;
        }

        /**
         * Where [body] makes the listener it sets as [button]'s tap, once, when that listener's
         * onClick calls [tap] once, or -1. Mirrors the patch, which doesn't care whose
         * setOnClickListener it is.
         */
        int listenerAt(List<Instruction> body, int button, String tap) {
            List<Integer> sets = new ArrayList<>();
            for (int k = 0; k < body.size(); k++) {
                MethodReference r = body.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL ? called(body.get(k)) : null;
                if (r != null && r.getName().equals("setOnClickListener") && descriptor(r).equals("(Landroid/view/View$OnClickListener;)V")) sets.add(k);
            }
            if (sets.size() != 1) return -1;
            int set = sets.get(0);
            List<Integer> args = arguments(body.get(set));
            if (args.size() != 2 || args.get(0) != button) return -1;
            int made = -1;
            for (int k = 0; k < set; k++) if (writes(body.get(k), args.get(1))) made = k;
            if (made < 0 || body.get(made).getOpcode() != Opcode.NEW_INSTANCE || !(reference(body.get(made)) instanceof TypeReference type)) return -1;
            ClassDef listener = clean.classes.get(type.getType());
            Method click = listener == null ? null : single(listener, m -> m.getName().equals("onClick") && descriptor(m).equals("(Landroid/view/View;)V"));
            return click != null && instructions(click).stream().filter(i -> i.getOpcode() == Opcode.INVOKE_STATIC
                    && tap.equals(String.valueOf(reference(i)))).count() == 1 ? made : -1;
        }

        /**
         * Explore's header presenter asks the hook about the radar header it fetched, right before the
         * one static call that builds the header's model, and on yes jumps to the constant return its
         * drawn and failed-load paths share, past the drawing, the impression and the takeover ad.
         * The patch skips a presenter it can't find, finds twice or that changed shape, so such a
         * clean APK only requires the capability off. The shape here is every check the patch makes.
         */
        void exploreHeaderAd(Contract c) {
            String hook = c.strings.get(0), response = c.strings.get(1), failText = c.strings.get(3);
            List<Method> found = new ArrayList<>();
            for (Method held : clean.holding(failText)) if (clean.texts.get(held.toString()).contains(c.strings.get(2))
                    && instructions(held).stream().anyMatch(i -> i.getOpcode() == Opcode.CHECK_CAST && response.equals(String.valueOf(reference(i)))))
                found.add(held);
            if (found.size() != 1) { capability(c.callee, false); return; }
            Method old = found.get(0);
            List<Instruction> was = instructions(old);
            Set<Opcode> ends = Set.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW);
            List<Integer> casts = new ArrayList<>(), fails = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) {
                if (was.get(k).getOpcode() == Opcode.CHECK_CAST && response.equals(String.valueOf(reference(was.get(k))))) casts.add(k);
                if (failText.equals(literal(was.get(k)))) fails.add(k);
            }
            int cast = casts.size() == 1 ? casts.get(0) : -1;
            int held = cast >= 0 ? firstRegister(was.get(cast)) : -1;
            Instruction build = get(was, cast + 1);
            MethodReference built = cast >= 0 ? called(build) : null;
            int exit = cast >= 0 ? firstIndex(was, cast + 2, i -> i instanceof OffsetInstruction || ends.contains(i.getOpcode())) : -1;
            Instruction jump = get(was, exit);
            int done = jump != null && (jump.getOpcode() == Opcode.GOTO || jump.getOpcode() == Opcode.GOTO_16 || jump.getOpcode() == Opcode.GOTO_32) ? target(old, exit) : -1;
            int fail = fails.size() == 1 ? fails.get(0) : -1;
            int failEnd = fail > exit ? firstIndex(was, fail + 1, i -> i instanceof OffsetInstruction || ends.contains(i.getOpcode())) : -1;
            boolean scratchFree = false;
            for (int r = 0; r < parameter(old, -1) && !scratchFree && done > 0; r++) scratchFree = r != held && deadAt(old, cast + 1, r) && deadAt(old, done, r);
            boolean shaped = built != null && build.getOpcode() == Opcode.INVOKE_STATIC && arguments(build).equals(List.of(held))
                    && built.getParameterTypes().size() == 1 && response.equals(built.getParameterTypes().get(0).toString()) && held < 16
                    && done > exit && get(was, done).getOpcode() == Opcode.SGET_OBJECT && movesTo(get(was, done + 1), firstRegister(was.get(done)), Opcode.RETURN_OBJECT)
                    && fail > exit && fail < done && (failEnd < 0 || failEnd >= done) && scratchFree;
            if (!shaped) { capability(c.callee, false); return; }
            Method m = actual(old);
            List<Integer> sites = m == null ? List.of() : callSites(instructions(m), hook);
            if (sites.isEmpty()) { capability(c.callee, false); return; }
            sites = calls(m, hook, 1);
            if (sites.size() != 1) { capability(c.callee, false); return; }
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            Instruction answer = get(body, at + 1);
            int scratch = answer == null ? -1 : firstRegister(answer);
            boolean injected = at == cast + 1 && callIs(get(body, at), Opcode.INVOKE_STATIC, hook, held)
                    && movesTo(answer, scratch, Opcode.MOVE_RESULT) && scratch >= 0 && scratch < parameter(m, -1) && scratch != held
                    && movesTo(get(body, at + 2), scratch, Opcode.IF_NEZ) && target(m, at + 2) == done + 3
                    && deadAt(old, cast + 1, scratch) && deadAt(old, done, scratch);
            if (!injected) fail("the Explore header hook doesn't ask about the radar header before its model call and jump to the presenter's end on yes in " + m);
            else {
                remove(m, at, at + 3);
                anchor(m, at, cast + 1, hook);
                fallthroughOnly(old, cast + 1, hook);
                vouch(m, at, List.of(held));
            }
            capability(c.callee, injected);
        }

        /**
         * Tumblr's share link builder, the one static void method of two parameters holding "source"
         * and "share" that appends them in one call, asks the hook right before the tag's name and on
         * yes jumps to its MalformedURLException handler, which reads the link again without the tag
         * and meets the tagged path at one step. The patch refuses a builder it can't find or that
         * changed shape, so each check it makes is a failure here.
         */
        void shareLinkTag(Contract c) {
            String hook = c.strings.get(0), name = c.strings.get(1), value = c.strings.get(2), append = c.strings.get(3), guard = c.strings.get(4);
            List<Method> builders = new ArrayList<>();
            for (Method held : clean.holding(name)) if (isStatic(held) && held.getReturnType().equals("V") && held.getParameterTypes().size() == 2
                    && clean.texts.get(held.toString()).contains(value) && !callSites(instructions(held), append).isEmpty()) builders.add(held);
            Method old = unique(builders, "Tumblr's share link builder");
            if (old == null) { capability(c.callee, false); return; }
            List<Instruction> was = instructions(old);
            List<Integer> names = new ArrayList<>(), parses = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) {
                if (name.equals(literal(was.get(k)))) names.add(k);
                if (isCall(was.get(k), "Landroid/net/Uri;", "parse", "(Ljava/lang/String;)Landroid/net/Uri;")) parses.add(k);
            }
            int at = names.size() == 1 ? names.get(0) : -1, owner = parameter(old, 0);
            Instruction tagValue = get(was, at + 1), add = get(was, at + 2);
            boolean shaped = at >= 0 && value.equals(literal(tagValue)) && callIs(add, Opcode.INVOKE_VIRTUAL, append,
                    add == null ? -1 : firstRegister(add), firstRegister(was.get(at)), firstRegister(tagValue));
            int parse = parses.size() == 1 && parses.get(0) < at ? parses.get(0) : -1, read = parse - 2;
            MethodReference linkRead = called(get(was, read));
            shaped &= linkRead != null && was.get(read).getOpcode() == Opcode.INVOKE_VIRTUAL && linkRead.getParameterTypes().isEmpty()
                    && linkRead.getReturnType().equals(STRING_TYPE) && arguments(was.get(read)).equals(List.of(owner))
                    && movesTo(get(was, read + 1), arguments(was.get(parse)).get(0), Opcode.MOVE_RESULT_OBJECT);
            Layout layout = new Layout(old.getImplementation());
            List<? extends TryBlock<? extends ExceptionHandler>> tries = old.getImplementation().getTryBlocks();
            int untagged = -1;
            if (shaped && tries.size() == 1 && tries.get(0).getExceptionHandlers().size() == 1
                    && guard.equals(tries.get(0).getExceptionHandlers().get(0).getExceptionType())) {
                int start = tries.get(0).getStartCodeAddress(), end = start + tries.get(0).getCodeUnitCount();
                if (layout.addresses.get(read) >= start && layout.addresses.get(at + 2) < end)
                    untagged = layout.addresses.indexOf(tries.get(0).getExceptionHandlers().get(0).getHandlerCodeAddress());
            }
            Instruction again = get(was, untagged), link = get(was, untagged + 1), tagged = get(was, untagged - 2), jump = get(was, untagged - 1);
            Set<Opcode> ends = Set.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW);
            shaped &= untagged > at + 2 && callIs(again, Opcode.INVOKE_VIRTUAL, String.valueOf(linkRead), owner)
                    && link != null && link.getOpcode() == Opcode.MOVE_RESULT_OBJECT && untagged - 2 > at + 2
                    && movesTo(tagged, firstRegister(link), Opcode.MOVE_RESULT_OBJECT)
                    && jump.getOpcode() == Opcode.GOTO && target(old, untagged - 1) == untagged + 2
                    && firstIndex(was, at + 3, i -> i instanceof OffsetInstruction || ends.contains(i.getOpcode())) == untagged - 1;
            if (!shaped) { fail("Tumblr's share link builder " + old + " no longer reads, tags and hands on its link the way the hook expects"); return; }
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) return;
            int hookAt = sites.get(0);
            List<Instruction> body = instructions(m);
            Instruction answer = get(body, hookAt + 1);
            int scratch = answer == null ? -1 : firstRegister(answer);
            boolean injected = hookAt == at && callIs(get(body, hookAt), Opcode.INVOKE_STATIC, hook)
                    && movesTo(answer, scratch, Opcode.MOVE_RESULT) && scratch >= 0 && scratch < parameter(m, -1)
                    && movesTo(get(body, hookAt + 2), scratch, Opcode.IF_NEZ) && target(m, hookAt + 2) == untagged + 3
                    && deadAt(old, at, scratch) && deadAt(old, untagged, scratch);
            if (!injected) fail("the share link hook doesn't ask before the tag's name and jump to the untagged link on yes in " + m);
            else {
                remove(m, hookAt, hookAt + 3);
                anchor(m, hookAt, at, hook);
                fallthroughOnly(old, at, hook);
            }
            capability(c.callee, injected);
        }

        /**
         * The reblog trail entry's constructor, right after building its rows and before reading its
         * author's cut, hands the cut, the ask layout, the rows and the blocks to the hook in four free
         * locals and stores the answer as the cut. The patch skips an entry that changed shape, so such
         * a clean APK only requires the capability off. The shape here is every check the patch makes.
         */
        void longTrailRows(Contract c) {
            String hook = c.strings.get(0), entry = c.strings.get(1), trail = c.strings.get(2), ask = c.strings.get(3);
            String list = "Ljava/util/List;", integer = "Ljava/lang/Integer;", cutField = entry + "->j:" + integer;
            ClassDef cd = clean.classes.get(entry);
            Set<String> held = new HashSet<>();
            if (cd != null) for (Field f : cd.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags())) held.add(f.getName() + ":" + f.getType());
            List<Method> built = new ArrayList<>();
            if (cd != null && !AccessFlags.INTERFACE.isSet(cd.getAccessFlags())) for (Method m : cd.getMethods())
                if (m.getName().equals("<init>") && descriptor(m).equals("(" + trail + ")V") && m.getImplementation() != null) built.add(m);
            boolean fields = held.containsAll(List.of("h:" + list, "j:" + integer, "l:" + list, "o:" + ask));
            Method old = fields && built.size() == 1 ? built.get(0) : null;
            List<Instruction> was = old == null ? List.of() : instructions(old);
            int read = firstIndex(was, 0, i -> i.getOpcode() == Opcode.IGET_OBJECT && cutField.equals(String.valueOf(reference(i))));
            int self = read > 0 && was.get(read) instanceof TwoRegisterInstruction t ? t.getRegisterB() : -1;
            Instruction rows = get(was, read - 1), tested = get(was, read + 1);
            MethodReference made = read > 0 ? called(rows) : null;
            boolean shaped = self >= 0 && self < 16 && rows.getOpcode() == Opcode.INVOKE_DIRECT && made != null
                    && made.getDefiningClass().equals(entry) && !made.getName().equals("<init>") && descriptor(made).equals("()V")
                    && arguments(rows).equals(List.of(self))
                    && tested != null && tested.getOpcode() == Opcode.IF_EQZ && firstRegister(tested) == firstRegister(was.get(read));
            boolean indexed = false;
            for (int k = read + 2; shaped && k < was.size() && !indexed; k++)
                indexed = was.get(k).getOpcode() == Opcode.INVOKE_INTERFACE && "Ljava/util/List;->indexOf(Ljava/lang/Object;)I".equals(String.valueOf(reference(was.get(k))))
                        && fieldIs(was.get(k - 1), Opcode.IGET_OBJECT, entry + "->h:" + list, arguments(was.get(k)).get(0), -1);
            for (int k = read; indexed && k < was.size(); k++)
                if (was.get(k).getOpcode() == Opcode.IPUT_OBJECT && cutField.equals(String.valueOf(reference(was.get(k))))) indexed = false;
            boolean fallsThrough = false;
            if (indexed) {
                FeatureFlow graph = new FeatureFlow(old);
                fallsThrough = graph.normal.get(read - 1).contains(read);
                for (int k = 0; fallsThrough && k < graph.normal.size(); k++)
                    if (k != read - 1 && graph.normal.get(k).contains(read) || graph.handlers.get(k).contains(read)) fallsThrough = false;
            }
            int free = 0;
            for (int r = 0; fallsThrough && r < Math.min(16, parameter(old, -1)); r++) if (r != self && deadAt(old, read, r)) free++;
            if (free < 4) { capability(c.callee, false); return; }
            Method m = actual(old);
            List<Integer> sites = m == null ? List.of() : callSites(instructions(m), hook);
            if (sites.isEmpty()) { capability(c.callee, false); return; }
            sites = calls(m, hook, 1);
            if (sites.size() != 1) { capability(c.callee, false); return; }
            int call = sites.get(0), at = call - 4;
            List<Instruction> body = instructions(m);
            List<Integer> locals = new ArrayList<>();
            for (int k = at; k < call; k++) locals.add(get(body, k) == null ? -1 : firstRegister(get(body, k)));
            boolean injected = at == read && locals.size() == 4 && new HashSet<>(locals).size() == 4 && !locals.contains(self)
                    && fieldIs(get(body, at), Opcode.IGET_OBJECT, cutField, locals.get(0), self)
                    && fieldIs(get(body, at + 1), Opcode.IGET_OBJECT, entry + "->o:" + ask, locals.get(1), self)
                    && fieldIs(get(body, at + 2), Opcode.IGET_OBJECT, entry + "->l:" + list, locals.get(2), self)
                    && fieldIs(get(body, at + 3), Opcode.IGET_OBJECT, entry + "->h:" + list, locals.get(3), self)
                    && callIs(get(body, call), Opcode.INVOKE_STATIC, hook, locals.toArray(new Integer[0]))
                    && movesTo(get(body, call + 1), locals.get(0), Opcode.MOVE_RESULT_OBJECT)
                    && fieldIs(get(body, call + 2), Opcode.IPUT_OBJECT, cutField, locals.get(0), self)
                    && locals.stream().allMatch(r -> r >= 0 && r < 16 && r < parameter(m, -1) && deadAt(old, read, r));
            if (!injected) fail("the trail hook doesn't hand the entry's cut, ask, rows and blocks through four free locals and keep its answer as the cut in " + m);
            else {
                remove(m, at, at + 7);
                anchor(m, at, read, hook);
                fallthroughOnly(old, read, hook);
                vouch(m, call, locals);
            }
            capability(c.callee, injected);
        }

        /**
         * Eight steps in front of [cleanAt] of [old], at [start] of [m]: whether the screen draws a
         * Read more cut into a scratch local, [hook] on it and [args], and on a list, 1 into [cut] and the
         * list into [list]. On null they jump to Tumblr's own step. The scratch local, or -1.
         */
        int rowHook(Method old, Method m, int start, int cleanAt, String hook, String composer, String screen, int self, int cut, int list, int... args) {
            List<Instruction> body = instructions(m);
            int scratch = get(body, start) instanceof OneRegisterInstruction o ? o.getRegisterA() : -1;
            List<Integer> asked = new ArrayList<>();
            for (int arg : args) asked.add(arg < 0 ? scratch : arg);
            boolean shaped = scratch >= 0 && scratch < 16 && scratch != self && scratch != cut && scratch != list
                    && Arrays.stream(args).noneMatch(arg -> arg == scratch) && deadAt(old, cleanAt, scratch)
                    && fieldIs(get(body, start), Opcode.IGET_OBJECT, composer + "->m:" + screen, scratch, self)
                    && callIs(get(body, start + 1), Opcode.INVOKE_VIRTUAL, screen + "->n()Z", scratch)
                    && movesTo(get(body, start + 2), scratch, Opcode.MOVE_RESULT)
                    && callIs(get(body, start + 3), Opcode.INVOKE_STATIC, hook, asked.toArray(new Integer[0]))
                    && movesTo(get(body, start + 4), scratch, Opcode.MOVE_RESULT_OBJECT)
                    && movesTo(get(body, start + 5), scratch, Opcode.IF_EQZ) && target(m, start + 5) == start + 8
                    && literalIs(get(body, start + 6), Opcode.CONST_4, cut, 1)
                    && moveIs(get(body, start + 7), Opcode.MOVE_OBJECT, list, scratch);
            if (!shaped) return -1;
            remove(m, start, start + 8);
            anchor(m, start, cleanAt, hook);
            vouch(m, start + 3, asked);
            return scratch;
        }

        /**
         * The post hook in front of the call appending every row of a post Tumblr didn't cut, handed
         * the post the rows were read from. The one way into the read of every row tests the cut
         * flag, which the next test of it after the append puts Tumblr's Read more row under the rows
         * on. The author's own cut jumps straight to the append, so it must land past the hook.
         */
        boolean postRows(String hook, String composer, String post, String screen) {
            String list = "Ljava/util/List;";
            Method old = nativeMethod(composer + "->h(Lv0h;I)" + list, "the post row composer");
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            List<Integer> reads = callSites(was, post + "->f()" + list);
            int all = reads.size() == 1 ? reads.get(0) : -1;
            Instruction append = get(was, all + 2);
            MethodReference appended = called(append);
            List<Integer> args = append == null ? List.of() : arguments(append);
            int rows = all >= 0 && get(was, all + 1) != null && was.get(all + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(was.get(all + 1)) : -1;
            boolean shaped = rows >= 0 && append != null && append.getOpcode() == Opcode.INVOKE_DIRECT && appended != null && appended.getDefiningClass().equals(composer)
                    && descriptor(appended).equals("(" + list + list + ")Z") && args.size() == 3 && args.get(2) == rows;
            int self = shaped ? args.get(0) : -1;
            FeatureFlow graph = flow(old);
            List<Integer> into = new ArrayList<>();
            for (int k = 0; all >= 0 && k < graph.normal.size(); k++) if (graph.normal.get(k).contains(all) || graph.handlers.get(k).contains(all)) into.add(k);
            int branch = into.size() == 1 ? into.get(0) : -1;
            int cut = branch >= 0 && branch != all - 1 && was.get(branch).getOpcode() == Opcode.IF_EQZ ? firstRegister(was.get(branch)) : -1;
            int test = shaped && cut >= 0 ? firstIndex(was, all + 3, i -> namesRegister(i, cut)) : -1;
            Instruction readMore = get(was, test + 1);
            // The post the rows came from: the read is on it, and only the rows' move lies between it and the append.
            List<Integer> source = all >= 0 ? arguments(was.get(all)) : List.of();
            int held = source.size() == 1 ? source.get(0) : -1;
            shaped &= test >= 0 && movesTo(was.get(test), cut, Opcode.IF_EQZ) && readMore != null && readMore.getOpcode() == Opcode.IGET_OBJECT
                    && names(field(readMore), composer + "->d") && readMore instanceof TwoRegisterInstruction t && t.getRegisterB() == self
                    && rows < 16 && self < 16 && cut < 16 && cut != rows && cut != self
                    && held >= 0 && held < 16 && held != rows && held != self && cut != held
                    && deadAt(old, all + 3, rows) && deadAt(old, test + 1, cut) && deadAt(old, target(old, test), cut);
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            if (!shaped) fail("the post row composer " + old + " no longer appends every row of a post it didn't cut where the post hook goes");
            if (m == null || sites.size() != 1 || !shaped) return false;
            int start = sites.get(0) - 3;
            boolean injected = rowHook(old, m, start, all + 2, hook, composer, screen, self, cut, rows, held, -1, rows) >= 0 && onlyFrom(m, start, start - 1);
            if (!injected) fail("the post hook doesn't hand the post and every row of it Tumblr didn't cut through in front of their append, past the author's own cut, in " + m);
            return injected;
        }

        static boolean readsContainer(Instruction i, String container) {
            return i.getOpcode() == Opcode.IGET_OBJECT && field(i) != null && field(i).getType().equals(container);
        }

        /**
         * The post header's Follow button check, which the header's Follow action test calls, answering
         * yes first when asked, and the reblog trail's Follow button handed its entry through the trail hook.
         */
        void followButton(Contract c) {
            String header = c.strings.get(1);
            ClassDef view = clean.classes.get(header);
            Method old = null;
            if (view == null) fail("Tumblr's " + header + " is absent");
            else {
                List<Method> tests = new ArrayList<>();
                for (Method m : view.getMethods()) if (!isStatic(m) && m.getReturnType().equals("Z") && m.getImplementation() != null
                        && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET_OBJECT && names(field(i), c.strings.get(2)))) tests.add(m);
                Method test = unique(tests, "the header's Follow action test");
                if (test != null) {
                    Set<String> checks = new TreeSet<>();
                    for (Instruction i : instructions(test)) if (i.getOpcode() == Opcode.INVOKE_DIRECT && called(i).getDefiningClass().equals(header)
                            && called(i).getReturnType().equals("Z") && called(i).getParameterTypes().size() == 2) checks.add(called(i).toString());
                    List<Method> found = new ArrayList<>();
                    for (String key : checks) found.add(clean.methods.get(key));
                    found.removeIf(m -> m == null);
                    old = checks.size() == 1 ? unique(found, "the header's Follow button check") : unique(List.of(), "the header's Follow button check");
                }
            }
            Tail yes = (body, from) -> body.get(from).getOpcode() == Opcode.CONST_4 && ((NarrowLiteralInstruction) body.get(from)).getNarrowLiteral() == 1
                    && body.get(from + 1).getOpcode() == Opcode.RETURN && firstRegister(body.get(from + 1)) == firstRegister(body.get(from));
            boolean found = old != null && guardFirst(old, c.strings.get(0), List.of(), 2, yes);
            found &= trailFollow(c.strings.get(3), c.strings.get(4));
            found &= joinButton(view, c.strings.get(5), c.strings.get(6));
            capability(c.callee, found);
        }

        /**
         * The header's Join action test: the one instance method of [view] answering a boolean that
         * reads [join] and asks twice whether a community name is joined or pending. [hook] handed
         * the joined answer, moved back over it, right before the test that branches on it.
         */
        boolean joinButton(ClassDef view, String join, String hook) {
            if (view == null) return false;
            List<Method> tests = new ArrayList<>();
            for (Method m : view.getMethods()) if (!isStatic(m) && m.getReturnType().equals("Z") && m.getImplementation() != null
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET_OBJECT && names(field(i), join))) tests.add(m);
            Method old = unique(tests, "the header's Join action test");
            if (old == null) return false;
            List<Instruction> body = instructions(old);
            List<Integer> asks = new ArrayList<>();
            for (int k = 0; k < body.size(); k++) {
                MethodReference r = body.get(k).getOpcode() == Opcode.INVOKE_INTERFACE ? called(body.get(k)) : null;
                if (r != null && r.getReturnType().equals("Z") && r.getParameterTypes().size() == 1
                        && r.getParameterTypes().get(0).toString().equals("Ljava/lang/String;")) asks.add(k);
            }
            if (asks.size() != 2) { fail("the header's Join action test asks " + asks.size() + " times whether a community is joined, expected 2"); return false; }
            int ask = asks.get(0);
            Instruction move = get(body, ask + 1), test = get(body, ask + 2);
            if (move == null || move.getOpcode() != Opcode.MOVE_RESULT || test == null || test.getOpcode() != Opcode.IF_NEZ
                    || firstRegister(test) != firstRegister(move)) {
                fail("the header's Join action test doesn't branch on its joined answer in " + old); return false;
            }
            int answer = firstRegister(move);
            return hookAt(old, actual(old), ask + 2, hook, List.of(answer), answer, List.of(answer));
        }

        /**
         * The method that shows a reblog trail entry's Follow button: it takes [header], asks it for
         * the view its constructors keep from header_cta, sets a view's visibility more than once and
         * tests one object parameter, the entry. [hook] handed that entry first thing, its answer
         * moved back over the entry and cast to the entry's type.
         */
        boolean trailFollow(String hook, String header) {
            ClassDef view = clean.classes.get(header);
            if (view == null) { fail("Tumblr's " + header + " is absent"); return false; }
            Set<String> kept = new TreeSet<>();
            for (Method m : view.getMethods()) if (m.getName().equals("<init>") && m.getImplementation() != null) {
                List<Instruction> body = instructions(m);
                int id = firstIndex(body, 0, i -> i.getOpcode() == Opcode.SGET && names(field(i), VIEW_IDS + "->header_cta"));
                FieldReference put = field(get(body, firstIndex(body, id, i -> i.getOpcode() == Opcode.IPUT_OBJECT)));
                if (put != null && put.getDefiningClass().equals(header)) kept.add(put.getName() + ":" + put.getType());
            }
            if (kept.size() != 1) { fail("the reblog header's Follow button field has " + kept.size() + " clean targets, expected 1"); return false; }
            String button = kept.iterator().next();
            List<Method> getters = new ArrayList<>();
            for (Method m : view.getMethods()) if (!isStatic(m) && m.getParameterTypes().isEmpty() && m.getImplementation() != null) {
                List<Instruction> body = instructions(m);
                FieldReference read = field(get(body, 0));
                if (body.size() == 2 && body.get(0).getOpcode() == Opcode.IGET_OBJECT && read != null
                        && button.equals(read.getName() + ":" + read.getType()) && body.get(1).getOpcode() == Opcode.RETURN_OBJECT) getters.add(m);
            }
            Method getter = unique(getters, "the reblog header's Follow button getter");
            if (getter == null) return false;
            List<Method> showers = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                if (m.getParameterTypes().stream().noneMatch(p -> p.toString().equals(header))) continue;
                List<Instruction> body = instructions(m);
                if (body.stream().anyMatch(i -> isCall(i, header, getter.getName(), "()" + getter.getReturnType()))
                        && body.stream().filter(i -> isCall(i, "Landroid/view/View;", "setVisibility", "(I)V")).count() > 1) showers.add(m);
            }
            Method old = unique(showers, "the method that shows a reblog trail entry's Follow button");
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            List<Integer> entries = new ArrayList<>();
            for (int k = 0; k < old.getParameterTypes().size(); k++) {
                String type = old.getParameterTypes().get(k).toString();
                int register = parameter(old, k);
                if (type.startsWith("L") && !type.equals(header) && was.stream().anyMatch(i ->
                        (i.getOpcode() == Opcode.IF_EQZ || i.getOpcode() == Opcode.IF_NEZ) && firstRegister(i) == register)) entries.add(k);
            }
            if (entries.size() != 1) { fail("the trail entry the Follow button is shown for has " + entries.size() + " clean targets, expected 1"); return false; }
            int entry = parameter(old, entries.get(0));
            String type = old.getParameterTypes().get(entries.get(0)).toString();
            Method m = actual(old);
            if (!hookAt(old, m, 0, hook, List.of(entry), entry, List.of())) return false;
            int at = callSites(instructions(m), hook).get(0);
            Instruction cast = get(instructions(m), at + 2);
            if (!movesTo(cast, entry, Opcode.CHECK_CAST) || !type.equals(String.valueOf(reference(cast)))) {
                fail(hook + "'s answer isn't cast back to " + type + " in " + m);
                return false;
            }
            remove(m, at + 2, at + 3);
            return true;
        }

        /**
         * The click listener the tags row builds from a screen and a blog: [hook] handed the answer
         * of its question whether the screen belongs to a blog, and the listener, right after that
         * answer lands, its own answer moved back over it. The listener answers the bridge's name
         * with its blog's name, or null when the emptiness test Tumblr makes of that blog before its
         * own blog search says it's empty.
         */
        void tagBlogLinks(Contract c) {
            String hook = c.strings.get(0), drawer = c.strings.get(1), navigation = c.strings.get(2), blog = c.strings.get(3),
                    screen = c.strings.get(4), search = c.strings.get(5), face = c.strings.get(6), name = c.strings.get(7);
            ClassDef tags = clean.classes.get(drawer);
            List<Method> clicks = new ArrayList<>();
            if (tags == null) fail("Tumblr's " + drawer + " is absent");
            else {
                Set<String> built = new TreeSet<>();
                for (Method m : tags.getMethods()) for (Instruction i : instructions(m))
                    if (i.getOpcode() == Opcode.NEW_INSTANCE && reference(i) instanceof TypeReference t) built.add(t.getType());
                for (String type : built) {
                    ClassDef cd = clean.classes.get(type);
                    if (cd == null || !cd.getInterfaces().contains("Landroid/view/View$OnClickListener;")) continue;
                    boolean shaped = false;
                    for (Method m : cd.getMethods()) if (m.getName().equals("<init>") && descriptor(m).equals("(" + navigation + blog + ")V")) shaped = true;
                    if (shaped) for (Method m : cd.getMethods()) if (!isStatic(m) && m.getName().equals("onClick")
                            && descriptor(m).equals("(Landroid/view/View;)V") && m.getImplementation() != null) clicks.add(m);
                }
            }
            Method old = unique(clicks, "the click listener a post's tags are built with");
            boolean found = false;
            if (old != null) {
                List<Instruction> body = instructions(old);
                boolean opens = body.stream().anyMatch(i -> i.getOpcode() == Opcode.INVOKE_STATIC && called(i) != null
                        && called(i).getDefiningClass().equals(search)
                        && descriptor(called(i)).equals("(Landroid/content/Context;Ljava/lang/String;" + blog + "Z)V"));
                List<Integer> asks = new ArrayList<>();
                for (int k = 0; k + 1 < body.size(); k++) if (body.get(k).getOpcode() == Opcode.INVOKE_STATIC && called(body.get(k)) != null
                        && descriptor(called(body.get(k))).equals("(" + screen + ")Z") && body.get(k + 1).getOpcode() == Opcode.MOVE_RESULT) asks.add(k);
                if (!opens) fail("the tag listener " + old + " doesn't open " + search);
                else if (asks.size() != 1) fail("the tag listener's screen question has " + asks.size() + " clean targets, expected 1");
                else {
                    int answer = firstRegister(body.get(asks.get(0) + 1));
                    found = hookAt(old, actual(old), asks.get(0) + 2, hook, List.of(answer, parameter(old, -1)), answer, List.of(answer));
                }
            }
            String listener = old == null ? null : old.getDefiningClass();
            String added = listener + "->" + name + "()" + STRING_TYPE;
            ClassDef bridge = patched.classes.get(face);
            int abstractCount = 0;
            boolean bridged = listener != null && implementsBridge(listener, face) && bridge != null;
            if (bridge != null) for (Method m : bridge.getMethods()) if (AccessFlags.ABSTRACT.isSet(m.getAccessFlags())) {
                abstractCount++;
                bridged &= m.getName().equals(name) && descriptor(m).equals("()" + STRING_TYPE);
            }
            Method call = listener == null || clean.methods.containsKey(added) ? null : actual(added);
            List<Instruction> b = call == null ? List.of() : instructions(call);
            bridged &= abstractCount == 1 && call != null && !isStatic(call) && AccessFlags.PUBLIC.isSet(call.getAccessFlags()) && b.size() == 9;
            if (bridged) {
                FieldReference kept = field(b.get(0));
                MethodReference empty = called(b.get(1)), named = called(b.get(4));
                int held = firstRegister(b.get(0)), required = AccessFlags.PRIVATE.getValue() | AccessFlags.FINAL.getValue();
                bridged = kept != null && kept.getDefiningClass().equals(listener) && kept.getType().equals(blog)
                        && hasField(clean, listener, kept.getName(), blog, required, AccessFlags.STATIC.getValue())
                        && hasField(patched, listener, kept.getName(), blog, required, AccessFlags.STATIC.getValue())
                        && fieldIs(b.get(0), Opcode.IGET_OBJECT, kept.toString(), held, parameter(call, -1))
                        && b.get(1).getOpcode() == Opcode.INVOKE_STATIC && empty != null && empty.getDefiningClass().equals(blog)
                        && descriptor(empty).equals("(" + blog + ")Z") && arguments(b.get(1)).equals(List.of(held))
                        && b.get(2).getOpcode() == Opcode.MOVE_RESULT && b.get(3).getOpcode() == Opcode.IF_NEZ
                        && firstRegister(b.get(3)) == firstRegister(b.get(2)) && target(call, 3) == 7
                        && b.get(4).getOpcode() == Opcode.INVOKE_VIRTUAL && named != null && named.getDefiningClass().equals(blog)
                        && descriptor(named).equals("()" + STRING_TYPE) && arguments(b.get(4)).equals(List.of(held))
                        && movesTo(b.get(5), held, Opcode.MOVE_RESULT_OBJECT) && movesTo(b.get(6), held, Opcode.RETURN_OBJECT)
                        && literalIs(b.get(7), Opcode.CONST_4, held, 0) && movesTo(b.get(8), held, Opcode.RETURN_OBJECT);
                // The emptiness test is the one Tumblr's onClick makes before its own blog search, and it reads that name.
                Method test = bridged ? clean.methods.get(empty.toString()) : null;
                bridged &= test != null && isStatic(test) && instructions(old).stream().anyMatch(i -> i.getOpcode() == Opcode.INVOKE_STATIC
                        && String.valueOf(reference(i)).equals(empty.toString()))
                        && instructions(test).stream().anyMatch(i -> i.getOpcode() == Opcode.INVOKE_VIRTUAL
                        && String.valueOf(reference(i)).equals(named.toString()));
            }
            if (!bridged) fail(added + " doesn't answer the tag listener's blog name with a null fallback");
            capability(c.callee, found && bridged);
        }

        /** The footer function Compose names [control], found by its source note. */
        Method footerControl(String control) {
            String note = control + " (";
            List<Method> found = new ArrayList<>();
            for (Method m : tumblrMethods()) if (clean.texts.get(m.toString()).stream().anyMatch(t -> t.startsWith(note))) found.add(m);
            return unique(found, "the footer's " + control);
        }

        /** The clean method a call names, or null when it's not in the app. */
        Method cleanCalled(Instruction i) {
            return called(i) == null ? null : clean.methods.get(called(i).toString());
        }

        static boolean staticCall(Instruction i) {
            return i != null && (i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE);
        }

        /** Whether the clean method [m] loads a text starting with [note]. */
        boolean carries(Method m, String note) {
            if (m == null || m.getImplementation() == null) return false;
            Set<String> texts = clean.texts.get(m.toString());
            return texts != null && texts.stream().anyMatch(t -> t.startsWith(note));
        }

        static List<String> types(MethodReference m) {
            List<String> out = new ArrayList<>();
            if (m != null) for (CharSequence p : m.getParameterTypes()) out.add(p.toString());
            return out;
        }

        /**
         * Keep counts on one line, the soft part of Fix hard-to-read text. The footer's count function
         * hands its text to the first hook right before Material's Text draws it. That Text asks the
         * second hook, in front of its one call to the BasicText taking a String, with the text, the
         * auto size companion and the style's font size: on an answer it casts it to the auto size,
         * puts it in the call's auto size register and clears soft wrap. On null it goes straight to
         * Tumblr's call. The call's defaults mask has to leave all four of those alone. Every shape the
         * patch checks is checked here; where one doesn't hold, the patch leaves both alone and the
         * capability is off.
         */
        void readableCounts(Contract c) {
            List<String> s = c.strings;
            String armHook = s.get(0), askHook = s.get(1), countNote = s.get(2) + " (", materialNote = s.get(3) + " (";
            String basicNote = s.get(4) + " (", stepNote = s.get(5), fontNote = s.get(6);
            List<Method> counters = new ArrayList<>();
            for (Method m : tumblrMethods()) if (carries(m, countNote)) counters.add(m);
            Method counter = counters.size() == 1 && isStatic(counters.get(0)) && counters.get(0).getReturnType().equals("V") ? counters.get(0) : null;
            List<Instruction> was = counter == null ? List.of() : instructions(counter);
            List<Integer> draws = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (staticCall(was.get(k)) && carries(cleanCalled(was.get(k)), materialNote)) draws.add(k);
            int drawn = draws.size() == 1 ? draws.get(0) : -1;
            Method material = drawn < 0 ? null : cleanCalled(was.get(drawn));
            int count = material != null && !types(material).isEmpty() && types(material).get(0).equals(STRING_TYPE) ? arguments(was.get(drawn)).get(0) : -1;
            boolean shaped = drawn > 0 && count >= 0 && count < 16;

            List<Instruction> body = shaped ? instructions(material) : List.of();
            List<Integer> asks = new ArrayList<>();
            for (int k = 0; k < body.size(); k++) {
                Method t = staticCall(body.get(k)) ? cleanCalled(body.get(k)) : null;
                if (carries(t, basicNote) && !types(t).isEmpty() && types(t).get(0).equals(STRING_TYPE)) asks.add(k);
            }
            int at = asks.size() == 1 ? asks.get(0) : -1;
            Method sized = at < 0 ? null : cleanCalled(body.get(at));
            List<String> sizedTypes = types(sized);
            List<ClassDef> stepBased = new ArrayList<>();
            if (sized != null) for (ClassDef cd : clean.classes.values()) if (!cd.getType().startsWith(OWN) && cd.getInterfaces().stream().anyMatch(sizedTypes::contains)) {
                boolean noted = false;
                for (Method m : cd.getMethods()) noted |= carries(m, stepNote);
                if (noted) stepBased.add(cd);
            }
            List<Integer> slots = new ArrayList<>();
            if (stepBased.size() == 1) for (int k = 0; k < sizedTypes.size(); k++) if (stepBased.get(0).getInterfaces().contains(sizedTypes.get(k))) slots.add(k);
            int slot = slots.size() == 1 ? slots.get(0) : -1;
            shaped &= slot >= 0 && body.get(at).getOpcode() == Opcode.INVOKE_STATIC_RANGE && slot < 31
                    && sizedTypes.stream().noneMatch(t -> t.equals("J") || t.equals("D")) && sizedTypes.get(sizedTypes.size() - 1).equals("I");
            int start = shaped ? arguments(body.get(at)).get(0) : -1;

            Set<String> fontReads = new TreeSet<>();
            if (shaped) for (Method m : tumblrMethods()) if (carries(m, fontNote)) for (Instruction i : instructions(m)) {
                MethodReference r = called(i);
                if (i.getOpcode() == Opcode.INVOKE_VIRTUAL && r != null && descriptor(r).equals("()J") && sizedTypes.contains(r.getDefiningClass()))
                    fontReads.add(r.toString());
            }
            String fontSize = fontReads.size() == 1 ? fontReads.iterator().next() : null;
            String styleType = fontSize == null ? null : fontSize.substring(0, fontSize.indexOf("->"));
            List<Integer> styles = new ArrayList<>(), wraps = new ArrayList<>();
            for (int k = 0; k < sizedTypes.size(); k++) {
                if (sizedTypes.get(k).equals(styleType)) styles.add(k);
                if (sizedTypes.get(k).equals("Z")) wraps.add(k);
            }
            shaped &= styles.size() == 1 && wraps.size() == 1;
            int text = start, style = shaped ? start + styles.get(0) : -1, softWrap = shaped ? start + wraps.get(0) : -1;
            int autoSize = start + slot, defaults = start + sizedTypes.size() - 1;
            shaped &= text >= 0 && defaults <= 255;
            FeatureFlow graph = material == null ? null : new FeatureFlow(material);
            if (shaped) {
                int mask = at - 1;
                while (mask >= 0 && !writes(body.get(mask), defaults)) mask--;
                Instruction w = get(body, mask);
                if (w instanceof TwoRegisterInstruction t && Set.of(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16).contains(w.getOpcode())) {
                    mask--;
                    while (mask >= 0 && !writes(body.get(mask), t.getRegisterB())) mask--;
                    w = get(body, mask);
                }
                int handed = 1 | 1 << slot | 1 << styles.get(0) | 1 << wraps.get(0);
                shaped = w != null && Set.of(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST).contains(w.getOpcode())
                        && w instanceof NarrowLiteralInstruction n && (n.getNarrowLiteral() & handed) == 0;
                for (int k = mask + 1; shaped && k <= at; k++) shaped = onlyFrom(graph, k, k - 1);
            }

            String autoSizeType = shaped ? sizedTypes.get(slot) : null;
            ClassDef sizes = autoSizeType == null ? null : clean.classes.get(autoSizeType);
            List<FieldReference> companions = new ArrayList<>();
            if (sizes != null) for (Method m : sizes.getMethods()) if (m.getName().equals("<clinit>") && m.getImplementation() != null)
                for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.SGET_OBJECT && field(i) != null) companions.add(field(i));
            FieldReference companion = companions.size() == 1 && companions.get(0).getDefiningClass().equals(companions.get(0).getType()) ? companions.get(0) : null;
            ClassDef companionClass = companion == null ? null : clean.classes.get(companion.getType());
            List<Method> makers = new ArrayList<>();
            if (companionClass != null) for (Method m : companionClass.getMethods())
                if (!isStatic(m) && types(m).equals(List.of("J", "J", "J")) && !m.getReturnType().matches("[ZBSCIJFDV]")) makers.add(m);
            Method maker = makers.size() == 1 && makers.get(0).getReturnType().equals(autoSizeType) && makers.get(0).getImplementation() != null ? makers.get(0) : null;
            shaped &= maker != null && instructions(maker).stream().anyMatch(i -> i.getOpcode() == Opcode.NEW_INSTANCE
                    && String.valueOf(reference(i)).equals(stepBased.get(0).getType()));

            Method arm = shaped ? actual(counter) : null, ask = shaped ? actual(material) : null;
            boolean present = arm != null && !callSites(instructions(arm), armHook).isEmpty() || ask != null && !callSites(instructions(ask), askHook).isEmpty();
            if (!shaped || !present) { capability(c.callee, false); return; }

            boolean found = hookAt(counter, arm, drawn, armHook, List.of(count), -1, List.of(count));
            List<Integer> sites = calls(ask, askHook, 1);
            if (sites.size() != 1) { capability(c.callee, false); return; }
            List<Instruction> now = instructions(ask);
            int from = sites.get(0) - 4, scratch = get(now, from) == null ? -1 : firstRegister(get(now, from));
            int size = get(now, from + 2) == null ? -1 : firstRegister(get(now, from + 2));
            int words = get(now, from + 3) == null ? -1 : firstRegister(get(now, from + 3));
            Instruction cast = get(now, from + 7);
            Set<Integer> locals = new HashSet<>(Arrays.asList(scratch, size, size + 1, words));
            boolean injected = from >= 0 && locals.size() == 4 && !locals.contains(text) && !locals.contains(style)
                    && locals.stream().allMatch(r -> r >= 0 && r < 16 && r < parameter(ask, -1) && deadAt(material, at, r))
                    && fieldIs(get(now, from), Opcode.SGET_OBJECT, companion.toString(), scratch, -1)
                    && callIs(get(now, from + 1), Opcode.INVOKE_VIRTUAL_RANGE, fontSize, style)
                    && movesTo(get(now, from + 2), size, Opcode.MOVE_RESULT_WIDE)
                    && moveIs(get(now, from + 3), Opcode.MOVE_OBJECT_FROM16, words, text)
                    && callIs(get(now, from + 4), Opcode.INVOKE_STATIC, askHook, words, scratch, size, size + 1)
                    && movesTo(get(now, from + 5), scratch, Opcode.MOVE_RESULT_OBJECT)
                    && movesTo(get(now, from + 6), scratch, Opcode.IF_EQZ) && target(ask, from + 6) == from + 10
                    && cast != null && cast.getOpcode() == Opcode.CHECK_CAST && firstRegister(cast) == scratch
                    && autoSizeType.equals(String.valueOf(reference(cast)))
                    && moveIs(get(now, from + 8), Opcode.MOVE_OBJECT_FROM16, autoSize, scratch)
                    && literalIs(get(now, from + 9), Opcode.CONST_16, softWrap, 0)
                    && get(now, from + 10) != null && String.valueOf(reference(now.get(from + 10))).equals(sized.toString())
                    && arguments(now.get(from + 10)).equals(arguments(body.get(at)));
            if (!injected) fail(askHook + " doesn't ask for the count's auto size with the text, the companion and the style's font size,"
                    + " and on an answer hand it to Tumblr's call with soft wrap cleared, in " + ask);
            else {
                remove(ask, from, from + 10);
                anchor(ask, from, at, askHook);
                fallthroughOnly(material, at, askHook);
                vouch(ask, from + 4, List.of(words, scratch, size, size + 1));
            }
            capability(c.callee, found && injected);
        }

        /** A footer button asking its hook first, and on a community post the footer's bind handing it the footer before its return. */
        void footerButton(Contract c) {
            Method old = footerControl(c.strings.get(1));
            boolean found = false;
            if (old != null && (!isStatic(old) || !old.getReturnType().equals("V"))) fail("the footer's " + c.strings.get(1) + " isn't a static function returning nothing");
            else if (old != null) found = guardFirst(old, c.strings.get(0), List.of(), 1, RETURN_NOTHING);
            if (!c.strings.get(2).equals("none")) found &= communityFooter(c.strings.get(2));
            capability(c.callee, found);
        }

        /** [hook] handed the community footer, `this`, in front of the one return of its bind. */
        boolean communityFooter(String hook) {
            ClassDef footer = clean.classes.get(COMMUNITY_FOOTER);
            List<Method> binds = new ArrayList<>();
            if (footer != null) for (Method m : footer.getMethods()) if (!isStatic(m) && m.getReturnType().equals("V") && m.getImplementation() != null
                    && clean.texts.get(m.toString()).contains("footer_") && instructions(m).stream().anyMatch(i -> called(i) != null && called(i).getName().equals("setTag"))) binds.add(m);
            Method old = unique(binds, "the method that binds a community post's footer");
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            int end = was.size() - 1;
            if (end <= 0 || was.get(end).getOpcode() != Opcode.RETURN_VOID || was.stream().filter(i -> i.getOpcode() == Opcode.RETURN_VOID).count() != 1) {
                fail("the community footer's bind doesn't end in its one return");
                return false;
            }
            return hookAt(old, actual(old), end, hook, List.of(parameter(old, -1)), -1, List.of());
        }

        /** The tags row's drawer handed no tags when asked, and Tumblr TV's tags through the hook right before they're split. */
        void postTags(Contract c) {
            String view = c.strings.get(2), tagModel = c.strings.get(4);
            ClassDef tags = clean.classes.get(view);
            boolean found = false;
            if (tags == null) fail("Tumblr's " + view + " is absent");
            else {
                List<Method> drawers = new ArrayList<>();
                for (Method m : tags.getMethods()) {
                    List<String> types = m.getParameterTypes().stream().map(Object::toString).toList();
                    if (!isStatic(m) && m.getReturnType().equals("V") && m.getImplementation() != null
                            && types.stream().filter(STRING_TYPE::equals).count() == 1 && types.stream().filter("Ljava/util/List;"::equals).count() == 1
                            && instructions(m).stream().anyMatch(i -> called(i) != null && called(i).getDefiningClass().equals(tagModel))) drawers.add(m);
                }
                Method old = unique(drawers, "the method that draws a post's tags");
                if (old != null) {
                    List<String> types = old.getParameterTypes().stream().map(Object::toString).toList();
                    int text = parameter(old, types.indexOf(STRING_TYPE)), list = parameter(old, types.indexOf("Ljava/util/List;"));
                    Tail none = (body, from) -> (body.get(from).getOpcode() == Opcode.CONST_STRING || body.get(from).getOpcode() == Opcode.CONST_STRING_JUMBO)
                            && firstRegister(body.get(from)) == text && reference(body.get(from)) instanceof StringReference s && s.getString().isEmpty()
                            && body.get(from + 1).getOpcode() == Opcode.SGET_OBJECT && firstRegister(body.get(from + 1)) == list
                            && String.valueOf(reference(body.get(from + 1))).equals("Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;");
                    found = guardFirst(old, c.strings.get(0), List.of(), 2, none);
                }
            }
            found &= tvTags(c.strings.get(3), c.strings.get(1), c.strings.get(5));
            capability(c.callee, found);
        }

        /**
         * The one static (String, String, boolean)List split in Tumblr TV's post text whose separator
         * is ", ", and the line's "more" label handed to [moreHook] right after the line is written.
         */
        boolean tvTags(String type, String hook, String moreHook) {
            ClassDef view = clean.classes.get(type);
            List<Method> owners = new ArrayList<>();
            List<Integer> splits = new ArrayList<>();
            if (view != null) for (Method m : view.getMethods()) {
                if (isStatic(m) || !m.getReturnType().equals("V") || m.getImplementation() == null) continue;
                List<Instruction> body = instructions(m);
                for (int at = 0; at < body.size(); at++) if (splitsTags(body, at)) { owners.add(m); splits.add(at); }
            }
            if (splits.size() != 1) { fail("Tumblr TV's tag split has " + splits.size() + " clean targets, expected 1"); return false; }
            Method old = owners.get(0);
            int split = splits.get(0), tags = arguments(instructions(old).get(split)).get(0);
            boolean found = hookAt(old, actual(old), split, hook, List.of(tags), tags, List.of(tags));
            return tvMore(view, old, split, moreHook) && found;
        }

        static final String TEXT_VIEW_TYPE = "Landroid/widget/TextView;";

        /**
         * The one setText after [split] on a text view the post text keeps in a field, read just
         * before it. The view keeps two, the line and its "more" label, so right after that setText
         * the other one is read from the same view into a local nothing reads from there on, and
         * [hook] is handed it and the line that was written.
         */
        boolean tvMore(ClassDef view, Method old, int split, String hook) {
            List<Instruction> was = instructions(old);
            List<Integer> writes = new ArrayList<>();
            for (int at = split + 1; at < was.size(); at++) if (writesLine(was, at, view.getType())) writes.add(at);
            if (writes.size() != 1) { fail("Tumblr TV's line has " + writes.size() + " writes after its tag split, expected 1"); return false; }
            int write = writes.get(0);
            String line = field(was.get(write - 1)).getName();
            List<String> labels = new ArrayList<>();
            for (Field f : view.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals(TEXT_VIEW_TYPE)) labels.add(f.getName());
            if (labels.size() != 2 || labels.stream().filter(line::equals).count() != 1) {
                fail("Tumblr TV's post text keeps " + labels.size() + " text views, not just its line and its more label");
                return false;
            }
            String more = view.getType() + "->" + (labels.get(0).equals(line) ? labels.get(1) : labels.get(0)) + ":" + TEXT_VIEW_TYPE;
            int self = ((TwoRegisterInstruction) was.get(write - 1)).getRegisterB(), written = arguments(was.get(write)).get(1);
            Method m = actual(old);
            boolean controlled = featureControls;
            featureControls = false; // The label comes back while paused or switched off too; tvTags made the call.
            List<Integer> sites = calls(m, hook, 1);
            featureControls = controlled;
            if (m == null || sites.size() != 1) return false;
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            Instruction read = get(body, at - 1);
            int scratch = read == null ? -1 : firstRegister(read);
            boolean caughtDead = flow(old).handlers.get(write).stream().allMatch(handler -> deadAt(old, handler, scratch));
            if (!fieldIs(read, Opcode.IGET_OBJECT, more, scratch, self) || scratch < 0 || scratch >= parameter(old, -1) || scratch == written
                    || !deadAt(old, write + 1, scratch) || !caughtDead || !callIs(get(body, at), Opcode.INVOKE_STATIC, hook, scratch, written)) {
                fail(hook + " doesn't take what its rule hands it in " + m);
                return false;
            }
            remove(m, at - 1, at + 1);
            anchor(m, at - 1, write + 1, hook);
            fallthroughOnly(old, write + 1, hook);
            vouch(m, at, List.of(scratch, written));
            return true;
        }

        /** A TextView setText(CharSequence) at [at] on a text view read from a [type] field just before it. */
        static boolean writesLine(List<Instruction> body, int at, String type) {
            Instruction call = body.get(at), read = get(body, at - 1);
            FieldReference f = field(read);
            return isCall(call, TEXT_VIEW_TYPE, "setText", "(Ljava/lang/CharSequence;)V") && call.getOpcode() == Opcode.INVOKE_VIRTUAL
                    && read != null && read.getOpcode() == Opcode.IGET_OBJECT && f != null && f.getDefiningClass().equals(type) && f.getType().equals(TEXT_VIEW_TYPE)
                    && firstRegister(read) == arguments(call).get(0);
        }

        static boolean splitsTags(List<Instruction> body, int at) {
            Instruction call = body.get(at);
            if (call.getOpcode() != Opcode.INVOKE_STATIC || called(call) == null
                    || !descriptor(called(call)).equals("(Ljava/lang/String;Ljava/lang/String;Z)Ljava/util/List;")) return false;
            List<Integer> registers = arguments(call);
            if (registers.size() < 2 || registers.get(0).equals(registers.get(1))) return false;
            for (int k = at - 1; k >= 0; k--) if (writes(body.get(k), registers.get(1)))
                return reference(body.get(k)) instanceof StringReference s && s.getString().equals(", ");
            return false;
        }

        /** The footer's count formatter, a community post's comment count text, the notes title, a community reaction's text and the notes tabs' count. */
        void noteCounts(Contract c) {
            boolean found = countFormatter(c.strings.get(0));
            found &= communityComments(c.strings.get(1), c.strings.get(2));
            found &= notesTitle(c.strings.get(3));
            found &= reactionText(c.strings.get(4));
            found &= notesTabs(c.strings.get(5));
            found &= commentCounts(c.strings.get(6), c.strings.get(7), c.strings.get(8));
            capability(c.callee, found);
        }

        /** The Views of a comment on a post's notes that write its reply and like counts, with the plural each reads. */
        static final List<Map.Entry<String, String>> COMMENT_COUNT_VIEWS = List.of(
                Map.entry("Lcom/tumblr/ui/widget/RepliesCountView;", "comments_count"),
                Map.entry("Lcom/tumblr/ui/widget/ReplyLikeButtonView;", "like_count_show"));

        /**
         * Each comment's reply and like count, handed to [hook] first thing in the one (I)V of its View
         * that reads its plural. The reply button then goes to [repliesHook] right after, and the like
         * count's spoken description to [likesHook] in front of the one setContentDescription on the
         * button that sets it.
         */
        boolean commentCounts(String hook, String repliesHook, String likesHook) {
            boolean found = true;
            for (int n = 0; n < COMMENT_COUNT_VIEWS.size(); n++) {
                Map.Entry<String, String> view = COMMENT_COUNT_VIEWS.get(n);
                ClassDef cd = clean.classes.get(view.getKey());
                List<Method> renderers = new ArrayList<>();
                if (cd != null) for (Method m : cd.getMethods()) if (!isStatic(m) && m.getImplementation() != null
                        && descriptor(m).equals("(I)V") && instructions(m).stream().anyMatch(i -> plural(i, view.getValue()))) renderers.add(m);
                Method old = unique(renderers, "the method that writes " + view.getKey() + "'s count");
                if (old == null) { found = false; continue; }
                int count = parameter(old, 0), self = parameter(old, -1);
                Method m = actual(old);
                // The label check also catches a branch to the method's first instruction that skips the hook.
                found &= hookAtLabel(old, m, 0, hook, List.of(count), count, List.of());
                List<Instruction> was = instructions(old);
                List<Integer> described = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) if (setsDescription(was.get(k))) described.add(k);
                if (n == 0) {
                    if (described.isEmpty()) { fail("the " + view.getKey() + " count doesn't set the button's spoken description"); found = false; continue; }
                    found &= hookAtLabel(old, m, 0, repliesHook, List.of(self), -1, List.of());
                    continue;
                }
                List<Integer> args = described.size() == 1 ? arguments(was.get(described.get(0))) : List.of();
                if (args.size() != 2 || args.get(0) != self || was.get(described.get(0)).getOpcode() != Opcode.INVOKE_VIRTUAL
                        || overwritten(old, self, described.get(0))) {
                    fail("the " + view.getKey() + " count doesn't set the button's spoken description once, on the button itself");
                    found = false;
                    continue;
                }
                int text = args.get(1);
                found &= hookAt(old, m, described.get(0), likesHook, List.of(text), text, List.of(text));
            }
            return found;
        }

        static boolean setsDescription(Instruction i) {
            MethodReference r = called(i);
            return r != null && r.getName().equals("setContentDescription") && descriptor(r).equals("(Ljava/lang/CharSequence;)V");
        }

        /** The three fragments a post's notes tabs are made of, kept by name. */
        static final List<String> NOTES_TAB_FRAGMENTS = List.of("Lcom/tumblr/notes/view/replies/PostNotesRepliesFragment;",
                "Lcom/tumblr/notes/view/reblogs/PostNotesReblogsFragment;", "Lcom/tumblr/notes/view/likes/PostNotesLikesFragment;");

        /** A method answering the Fragment for a position that makes each notes tab's fragment. */
        static boolean makesNotesTabs(Method m) {
            if (m.getImplementation() == null || !descriptor(m).equals("(I)Landroidx/fragment/app/Fragment;")) return false;
            Set<String> made = new HashSet<>();
            for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.NEW_INSTANCE) made.add(String.valueOf(reference(i)));
            return made.containsAll(NOTES_TAB_FRAGMENTS);
        }

        /** A notes tab's count, asked first thing in the one (I)CharSequence of the tabs' adapter and answered "" on true. */
        boolean notesTabs(String hook) {
            List<ClassDef> adapters = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                if (cd.getType().startsWith(OWN)) continue;
                for (Method m : cd.getMethods()) if (makesNotesTabs(m)) { adapters.add(cd); break; }
            }
            ClassDef adapter = uniqueClass(adapters, "the adapter behind a post's notes tabs");
            if (adapter == null) return false;
            List<Method> counts = new ArrayList<>();
            for (Method m : adapter.getMethods()) if (!isStatic(m) && m.getImplementation() != null
                    && descriptor(m).equals("(I)Ljava/lang/CharSequence;")) counts.add(m);
            Method old = unique(counts, "the method that writes a notes tab's count");
            if (old == null) return false;
            if (!clean.texts.get(old.toString()).contains("") || instructions(old).stream().noneMatch(i ->
                    isCall(i, "Ljava/text/NumberFormat;", "getIntegerInstance", "()Ljava/text/NumberFormat;"))) {
                fail("the notes tab count isn't written as a number, blank when it's unknown");
                return false;
            }
            Tail blank = (body, from) -> (body.get(from).getOpcode() == Opcode.CONST_STRING || body.get(from).getOpcode() == Opcode.CONST_STRING_JUMBO)
                    && reference(body.get(from)) instanceof StringReference s && s.getString().isEmpty()
                    && body.get(from + 1).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(from + 1)) == firstRegister(body.get(from));
            return guardFirst(old, hook, List.of(), 2, blank);
        }

        /** The one static (int)String of the class building the comment, like and reblog buttons' states, given the count first. */
        boolean countFormatter(String hook) {
            Method old = footerFormatter();
            if (old == null) return false;
            int count = parameter(old, 0);
            return hookAt(old, actual(old), 0, hook, List.of(count), count, List.of());
        }

        /** The state each of the footer's comment, reblog and like buttons takes first, in that order, or null. */
        List<String> footerStates() {
            List<String> states = new ArrayList<>();
            for (String control : List.of("CommentEngagement", "ReblogEngagement", "LikeEngagement")) {
                Method button = footerControl(FOOTER_CONTROLS + control);
                if (button == null) return null;
                if (button.getParameterTypes().isEmpty()) { fail("the footer's " + control + " takes no state"); return null; }
                states.add(button.getParameterTypes().get(0).toString());
            }
            return states;
        }

        /** The clean count formatter of the class building the footer's button states, or null. */
        Method footerFormatter() {
            List<String> states = footerStates();
            if (states == null) return null;
            List<ClassDef> builders = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                Set<String> built = new HashSet<>();
                for (Method m : cd.getMethods()) if (isStatic(m)) built.add(m.getReturnType());
                if (!cd.getType().startsWith(OWN) && built.containsAll(states)) builders.add(cd);
            }
            ClassDef builder = uniqueClass(builders, "the class that builds the footer's button states");
            if (builder == null) return null;
            List<Method> formatters = new ArrayList<>();
            for (Method m : builder.getMethods()) if (isStatic(m) && m.getImplementation() != null && descriptor(m).equals("(I)Ljava/lang/String;")) formatters.add(m);
            Method old = unique(formatters, "the footer's count formatter");
            if (old == null) return null;
            if (!clean.texts.get(old.toString()).contains("") || instructions(old).stream().noneMatch(i -> called(i) != null
                    && called(i).getDefiningClass().equals(STRING_TYPE) && called(i).getName().equals("valueOf"))) {
                fail("the footer's count formatter doesn't leave zero blank and write the rest as digits");
                return null;
            }
            return old;
        }

        /**
         * One notes count: each of the comment, reblog and like states' builders, the one static
         * method of the formatter's class returning that state, hands [hooks 0] its post and reblog
         * trail entry first thing and its count's text to [hooks 1..3] right after the formatter
         * writes it. The note count stub [hooks 4] reads the trail entry's note count, else the post
         * model's: the int getters DefaultPostActionData [hooks 5] reads besides the three counts the
         * builders read, each a public getter the extension can call. The function that draws each
         * count, Compose's EngagementCount, reads the text back with Integer.parseInt and shortens
         * the number with the next static call answering a String; [hooks 6] gets the short number
         * and the text right after, its answer back in the short number's register.
         */
        void notesTotal(Contract c) {
            List<String> hooks = c.strings;
            Method formatter = footerFormatter();
            List<String> states = formatter == null ? null : footerStates();
            boolean found = states != null;
            String formats = formatter == null ? "" : formatter.toString();
            ClassDef owner = formatter == null ? null : clean.classes.get(formatter.getDefiningClass());
            List<Method> builders = new ArrayList<>();
            if (found) for (String state : states) {
                List<Method> made = new ArrayList<>();
                for (Method m : owner.getMethods()) if (isStatic(m) && m.getImplementation() != null && m.getReturnType().equals(state)) made.add(m);
                Method old = unique(made, "the method that builds the footer's " + state + " state");
                if (old == null) found = false; else builders.add(old);
            }
            String post = null, trail = null;
            if (found) {
                Set<String> posts = new HashSet<>();
                Set<String> shared = null;
                for (Method m : builders) {
                    List<String> types = new ArrayList<>();
                    for (CharSequence p : m.getParameterTypes()) types.add(p.toString());
                    posts.add(types.isEmpty() ? "" : types.get(0));
                    Set<String> rest = new HashSet<>(types.isEmpty() ? List.of() : types.subList(1, types.size()));
                    if (shared == null) shared = rest; else shared.retainAll(rest);
                }
                post = posts.size() == 1 ? posts.iterator().next() : null;
                trail = shared != null && shared.size() == 1 ? shared.iterator().next() : null;
                if (post == null || !post.startsWith("L") || trail == null || trail.equals(post)) {
                    fail("the footer's button states aren't each built from the post and one shared reblog trail entry");
                    found = false;
                }
            }
            Set<String> accessors = new HashSet<>(), trailCounts = new HashSet<>(), modelCounts = new HashSet<>();
            List<List<Instruction>> read = new ArrayList<>();
            // A misplaced hook in one builder still lets the others and the stub be checked.
            boolean hooked = true;
            for (int n = 0; found && n < builders.size(); n++) {
                Method old = builders.get(n);
                List<String> types = new ArrayList<>();
                for (CharSequence p : old.getParameterTypes()) types.add(p.toString());
                if (types.indexOf(trail) != types.lastIndexOf(trail)) { fail(old + " takes more than one trail entry"); found = false; break; }
                int postRegister = parameter(old, 0), trailRegister = parameter(old, types.indexOf(trail));
                List<Instruction> was = instructions(old);
                List<Integer> formatted = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) if (was.get(k).getOpcode() == Opcode.INVOKE_STATIC && formats.equals(String.valueOf(reference(was.get(k))))) formatted.add(k);
                Instruction moved = formatted.size() == 1 ? get(was, formatted.get(0) + 1) : null;
                if (moved == null || moved.getOpcode() != Opcode.MOVE_RESULT_OBJECT) {
                    fail(old + " doesn't format its one count into a register"); found = false; break;
                }
                int call = formatted.get(0), text = firstRegister(moved);
                Method m = actual(old);
                // The label check also catches a branch to the method's first instruction that skips the hook.
                hooked &= hookAtLabel(old, m, 0, hooks.get(0), List.of(postRegister, trailRegister), -1, List.of());
                hooked &= hookAt(old, m, call + 2, hooks.get(1 + n), List.of(text), text, List.of(text));
                List<Instruction> counted = was.subList(0, call);
                for (int k = 0; k < counted.size(); k++) {
                    Instruction i = counted.get(k), result = get(was, k + 1), cast = get(was, k + 2);
                    if (i.getOpcode() == Opcode.INVOKE_VIRTUAL && arguments(i).equals(List.of(postRegister)) && result != null
                            && result.getOpcode() == Opcode.MOVE_RESULT_OBJECT && cast != null && cast.getOpcode() == Opcode.CHECK_CAST
                            && firstRegister(cast) == firstRegister(result))
                        accessors.add(reference(i) + " " + reference(cast));
                }
                List<String> onTrail = countsOf(counted, trail);
                if (onTrail.size() != 1) { fail(old + " doesn't read one count from the trail entry"); found = false; }
                trailCounts.addAll(onTrail);
                read.add(counted);
            }
            String accessor = null, model = null;
            if (found && accessors.size() == 1) {
                String[] way = accessors.iterator().next().split(" ");
                accessor = way[0]; model = way[1];
            } else if (found) { fail("the footer's button states don't reach the post's model one way"); found = false; }
            for (int n = 0; found && n < read.size(); n++) {
                List<String> onModel = countsOf(read.get(n), model);
                if (onModel.size() != 1) { fail(builders.get(n) + " doesn't read one count from the post's model"); found = false; }
                modelCounts.addAll(onModel);
            }
            if (found && (trailCounts.size() != 3 || modelCounts.size() != 3)) { fail("the footer's three counts aren't three different getters"); found = false; }
            String trailTotal = null, modelTotal = null;
            ClassDef data = clean.classes.get(hooks.get(5));
            if (found && data == null) { fail(hooks.get(5) + " is gone, so the note count can't be told from the others"); found = false; }
            if (found) {
                Set<String> trailRead = new HashSet<>(), modelRead = new HashSet<>();
                for (Method m : data.getMethods()) if (m.getName().equals("<init>") && m.getImplementation() != null) {
                    trailRead.addAll(countsOf(instructions(m), trail));
                    modelRead.addAll(countsOf(instructions(m), model));
                }
                trailRead.removeAll(trailCounts);
                modelRead.removeAll(modelCounts);
                if (trailRead.size() != 1 || modelRead.size() != 1) {
                    fail(hooks.get(5) + " doesn't read one note count besides the footer's three"); found = false;
                } else {
                    trailTotal = trailRead.iterator().next();
                    modelTotal = modelRead.iterator().next();
                }
            }
            if (found) {
                ClassDef trailClass = clean.classes.get(trail), modelClass = clean.classes.get(model), accessorClass = clean.classes.get(accessor.substring(0, accessor.indexOf("->")));
                found &= publicGetter(clean.methods.get(trailTotal), "I") & publicGetter(clean.methods.get(modelTotal), "I")
                        & publicGetter(clean.methods.get(accessor), accessor.substring(accessor.indexOf(')') + 1));
                if (trailClass == null || modelClass == null || accessorClass == null || !AccessFlags.PUBLIC.isSet(trailClass.getAccessFlags())
                        || !AccessFlags.PUBLIC.isSet(modelClass.getAccessFlags()) || !AccessFlags.PUBLIC.isSet(accessorClass.getAccessFlags())) {
                    fail("the note count getters' classes aren't public to the extension"); found = false;
                }
            }
            if (found) found &= noteTotalStub(hooks.get(4), trail, trailTotal, accessor, model, modelTotal);
            // Checked whatever the getters came to, so a wrong stub doesn't leave this hook unclaimed.
            Method counter = states != null ? footerControl(FOOTER_CONTROLS + "EngagementCount") : null;
            int[] shortened = counter == null ? null : shortenedCount(counter);
            if (shortened == null) found = false;
            else hooked &= hookAt(counter, actual(counter), shortened[0], hooks.get(6), List.of(shortened[1], shortened[2]),
                    shortened[1], List.of(shortened[1], shortened[2]));
            capability(c.callee, found && hooked);
        }

        /**
         * Where the clean [old], the function that draws a footer button's count, has its short
         * number: {the index right after it's moved into a register, that register, the register the
         * count's text is in}. The text is read back with Integer.parseInt, the number moved into a
         * register, and the next static call naming it and answering a String shortens it. Null, with
         * a failure, when it's drawn another way.
         */
        int[] shortenedCount(Method old) {
            List<Instruction> was = instructions(old);
            List<Integer> parses = new ArrayList<>();
            for (int k = 0; k < was.size(); k++)
                if (was.get(k).getOpcode() == Opcode.INVOKE_STATIC && PARSE_INT.equals(String.valueOf(reference(was.get(k))))) parses.add(k);
            int parse = parses.size() == 1 ? parses.get(0) : -1;
            Instruction number = parse < 0 ? null : get(was, parse + 1);
            int text = parse < 0 ? -1 : arguments(was.get(parse)).get(0);
            int read = number != null && number.getOpcode() == Opcode.MOVE_RESULT ? firstRegister(number) : -1;
            int shortens = read < 0 ? -1 : firstIndex(was, parse + 2, i -> i.getOpcode() == Opcode.INVOKE_STATIC && called(i) != null
                    && called(i).getReturnType().equals(STRING_TYPE) && arguments(i).contains(read));
            Instruction moved = shortens < 0 ? null : get(was, shortens + 1);
            int shown = moved != null && moved.getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(moved) : -1;
            if (shown < 0 || shown == text || shown > 15 || text > 15 || writtenBetween(was, parse + 1, shortens + 2, text)) {
                fail(old + " doesn't read its count's text as one number and shorten it into a register with the text kept");
                return null;
            }
            return new int[]{shortens + 2, shown, text};
        }

        /** The int getters of [type] taking nothing that [body] calls as plain virtual calls, in order. */
        static List<String> countsOf(List<Instruction> body, String type) {
            List<String> out = new ArrayList<>();
            for (Instruction i : body) {
                MethodReference r = (i.getOpcode() == Opcode.INVOKE_VIRTUAL || i.getOpcode() == Opcode.INVOKE_VIRTUAL_RANGE) ? called(i) : null;
                if (r != null && r.getDefiningClass().equals(type) && r.getParameterTypes().isEmpty() && r.getReturnType().equals("I")) out.add(r.toString());
            }
            return out;
        }

        /**
         * PostFooter.noteTotal(Object post, Object trail), written to answer the trail entry's note
         * count when there's one and the post model's otherwise, instruction by instruction.
         */
        boolean noteTotalStub(String ref, String trail, String trailTotal, String accessor, String model, String modelTotal) {
            Method m = actual(ref);
            List<Instruction> b = m == null ? List.of() : instructions(m);
            int postP = m == null ? -1 : parameter(m, 0), trailP = m == null ? -1 : parameter(m, 1);
            boolean good = m != null && isStatic(m) && m.getImplementation().getRegisterCount() == 3 && b.size() == 12
                    && movesTo(b.get(0), trailP, Opcode.IF_EQZ) && target(m, 0) == 5
                    && movesTo(b.get(1), trailP, Opcode.CHECK_CAST) && trail.equals(String.valueOf(reference(b.get(1))))
                    && callIs(b.get(2), Opcode.INVOKE_VIRTUAL, trailTotal, trailP) && movesTo(b.get(3), 0, Opcode.MOVE_RESULT) && movesTo(b.get(4), 0, Opcode.RETURN)
                    && movesTo(b.get(5), postP, Opcode.CHECK_CAST) && accessor.substring(0, accessor.indexOf("->")).equals(String.valueOf(reference(b.get(5))))
                    && callIs(b.get(6), Opcode.INVOKE_VIRTUAL, accessor, postP) && movesTo(b.get(7), 0, Opcode.MOVE_RESULT_OBJECT)
                    && movesTo(b.get(8), 0, Opcode.CHECK_CAST) && model.equals(String.valueOf(reference(b.get(8))))
                    && callIs(b.get(9), Opcode.INVOKE_VIRTUAL, modelTotal, 0) && movesTo(b.get(10), 0, Opcode.MOVE_RESULT) && movesTo(b.get(11), 0, Opcode.RETURN);
            if (!good) fail(ref + " doesn't answer the note count of the trail entry, else of the post, through " + trailTotal + " and " + modelTotal);
            return good;
        }

        /** "3 comments" on a community post, and the count Tumblr bolds inside it, right after the text is written. */
        boolean communityComments(String hook, String countHook) {
            List<Method> writers = new ArrayList<>();
            for (Method m : tumblrMethods()) if (clean.texts.get(m.toString()).stream().anyMatch(t -> t.startsWith(COMMENTS_NOTE))) writers.add(m);
            Method old = unique(writers, "the function that writes a community post's comment count");
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            int plural = firstIndex(was, 0, i -> plural(i, "community_post_comments"));
            int written = firstIndex(was, plural < 0 ? -1 : plural + 1, i -> called(i) != null && called(i).getReturnType().equals(STRING_TYPE));
            Instruction moved = written < 0 ? null : get(was, written + 1);
            if (moved == null || moved.getOpcode() != Opcode.MOVE_RESULT_OBJECT) { fail("the community comment count isn't a String moved into a register"); return false; }
            int text = firstRegister(moved), at = written + 2;
            List<Integer> packs = new ArrayList<>();
            for (int k = plural + 1; k < at; k++) if (was.get(k).getOpcode() == Opcode.FILLED_NEW_ARRAY || was.get(k).getOpcode() == Opcode.FILLED_NEW_ARRAY_RANGE) packs.add(k);
            List<Integer> packed = packs.size() == 1 ? arguments(was.get(packs.get(0))) : List.of();
            int count = packed.size() == 1 ? packed.get(0) : -1;
            int measured = count < 0 ? -1 : firstIndex(was, at, i -> namesRegister(i, count));
            if (measured < 0 || !isCall(was.get(measured), STRING_TYPE, "length", "()I") || writtenBetween(was, packs.get(0) + 1, measured, count)) {
                fail("the community comment count isn't the plural's one argument, measured for its bold right after the text");
                return false;
            }
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            // The bolded count's hook reads no switch: it blanks the count when the comment text
            // hook right before it just swapped the text for a word, so that hook's control is its.
            // The shape below holds it to that place.
            boolean controlled = featureControls;
            featureControls = false;
            List<Integer> counts = calls(m, countHook, 1);
            featureControls = controlled;
            if (m == null || sites.size() != 1 || counts.size() != 1) return false;
            List<Instruction> body = instructions(m);
            int site = sites.get(0);
            if (!arguments(body.get(site)).equals(List.of(text)) || !movesTo(get(body, site + 1), text, Opcode.MOVE_RESULT_OBJECT)
                    || counts.get(0) != site + 2 || !arguments(body.get(site + 2)).equals(List.of(count))
                    || !movesTo(get(body, site + 3), count, Opcode.MOVE_RESULT_OBJECT)) {
                fail(hook + " doesn't take the community comment text, then its count, right after the text is written in " + m);
                return false;
            }
            remove(m, site, site + 4);
            anchor(m, site, at, hook);
            fallthroughOnly(old, at, hook);
            vouch(m, site, List.of(text));
            vouch(m, site + 2, List.of(count));
            return true;
        }

        static boolean setsTitle(Instruction i) {
            MethodReference r = called(i);
            return r != null && r.getName().equals("setTitle") && descriptor(r).equals("(Ljava/lang/CharSequence;)V");
        }

        /** The notes screen's "12 notes" title, right after getQuantityString answers it, when it reaches setTitle unchanged. */
        boolean notesTitle(String hook) {
            List<Method> titles = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                List<Instruction> body = instructions(m);
                if (body.stream().anyMatch(i -> plural(i, "note_count_show")) && body.stream().anyMatch(FeatureCheck::setsTitle)) titles.add(m);
            }
            Method old = unique(titles, "the method that titles a post's notes with its count");
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            int plural = firstIndex(was, 0, i -> plural(i, "note_count_show"));
            int written = firstIndex(was, plural + 1, i -> called(i) != null && called(i).getName().equals("getQuantityString"));
            Instruction moved = written < 0 ? null : get(was, written + 1);
            if (moved == null || moved.getOpcode() != Opcode.MOVE_RESULT_OBJECT || !called(was.get(written)).getReturnType().equals(STRING_TYPE)) {
                fail("the notes title isn't a String moved into a register");
                return false;
            }
            int text = firstRegister(moved), at = written + 2;
            int shown = firstIndex(was, at, FeatureCheck::setsTitle);
            if (shown < 0 || arguments(was.get(shown)).size() != 2 || arguments(was.get(shown)).get(1) != text || writtenBetween(was, at, shown, text)) {
                fail("the notes title isn't set from the count text unchanged");
                return false;
            }
            return hookAt(old, actual(old), at, hook, List.of(text), text, List.of(text));
        }

        /** A community reaction button's text and the reactions' total, right before setText shows the text. */
        boolean reactionText(String hook) {
            ClassDef control = clean.classes.get(REACTION_CONTROL);
            List<Method> writers = new ArrayList<>();
            if (control != null) for (Method m : control.getMethods()) if (!isStatic(m) && m.getImplementation() != null
                    && descriptor(m).equals("(Ljava/util/List;)V")) writers.add(m);
            Method old = unique(writers, "the method that writes a community reaction's count");
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            String builder = "Ljava/lang/StringBuilder;";
            int appended = firstIndex(was, 0, i -> isCall(i, builder, "append", "(I)" + builder));
            int built = firstIndex(was, appended < 0 ? -1 : appended + 1, i -> isCall(i, builder, "toString", "()" + STRING_TYPE));
            Instruction moved = built < 0 ? null : get(was, built + 1);
            int at = moved == null ? -1 : firstIndex(was, built + 2, i -> isCall(i, "Landroid/widget/TextView;", "setText", "(Ljava/lang/CharSequence;)V"));
            if (at < 0 || moved.getOpcode() != Opcode.MOVE_RESULT_OBJECT) { fail("the community reaction text isn't a String moved into a register and shown"); return false; }
            int count = arguments(was.get(appended)).get(1), text = firstRegister(moved);
            if (arguments(was.get(at)).get(1) != text || writtenBetween(was, built + 2, at, text) || writtenBetween(was, appended + 1, at, count)) {
                fail("the community reaction text and its count don't reach setText unchanged");
                return false;
            }
            return hookAt(old, actual(old), at, hook, List.of(text, count), text, List.of(text, count));
        }

        /** The one class that looks up [badge], the bottom bar. */
        ClassDef badgeBar(String badge) {
            return uniqueClass(classesWith(i -> i.getOpcode() == Opcode.SGET && names(field(i), badge)), "the bottom bar that looks up " + badge);
        }

        /**
         * The bar's badge pop-in, which starts an animation only on a hidden view, handed its badge
         * through the hook first thing (s0, by the badge s1), and the side menu's counts for Home,
         * Communities and Activity (s2 to s4, by their labels s5 to s7).
         */
        void unreadDots(Contract c) {
            ClassDef bar = badgeBar(c.strings.get(1));
            Method old = null;
            if (bar != null) {
                List<Method> pops = new ArrayList<>();
                for (Method m : bar.getMethods()) if (!isStatic(m) && m.getImplementation() != null
                        && descriptor(m).equals("(Landroid/widget/TextView;Landroid/view/animation/Animation;)V") && popsInHidden(instructions(m))) pops.add(m);
                old = unique(pops, "the bottom bar's badge pop-in");
            }
            boolean found = false;
            if (old != null) {
                Instruction first = instructions(old).get(0);
                int badge = parameter(old, 0);
                if (first.getOpcode() != Opcode.IF_EQZ || firstRegister(first) != badge) fail("the bottom bar's badge pop-in doesn't start by checking it has a badge");
                else found = hookAt(old, actual(old), 0, c.strings.get(0), List.of(badge), badge, List.of());
            }
            found &= menuCounts(c.strings.subList(2, 5), c.strings.subList(5, 8));
            capability(c.callee, found);
        }

        /**
         * Each of the side menu's rows built with [labels] has its count go through its hook right
         * after Tumblr answers it. The menu's builder reads a row's place right before its label, and
         * the one method of its class that takes a place compares it with each place in turn and asks
         * that place's count before it reads the next.
         */
        boolean menuCounts(List<String> hooks, List<String> labels) {
            List<Method> builders = new ArrayList<>();
            for (Method m : tumblrMethods()) if (!isStatic(m) && descriptor(m).equals("()Ljava/util/List;")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), labels.get(0)))) builders.add(m);
            Method builder = unique(builders, "the side menu's builder");
            if (builder == null) return false;
            List<Instruction> rows = instructions(builder);
            List<String> places = new ArrayList<>();
            for (String label : labels) {
                int read = firstIndex(rows, 0, i -> i.getOpcode() == Opcode.SGET && names(field(i), label));
                Instruction before = read < 1 ? null : rows.get(read - 1);
                if (before == null || before.getOpcode() != Opcode.SGET_OBJECT) {
                    fail("the side menu's builder " + builder + " doesn't read a place right before " + label);
                    return false;
                }
                places.add(field(before).toString());
            }
            List<Method> counters = new ArrayList<>();
            for (Method m : clean.classes.get(builder.getDefiningClass()).getMethods()) {
                if (isStatic(m) || m.getImplementation() == null || m.getParameterTypes().size() != 1) continue;
                Set<String> read = new HashSet<>();
                for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.SGET_OBJECT) read.add(field(i).toString());
                if (read.containsAll(places)) counters.add(m);
            }
            Method old = unique(counters, "the method that answers the side menu's counts");
            if (old == null) return false;
            List<Instruction> was = instructions(old);
            boolean found = true;
            for (int n = 0; n < hooks.size(); n++) {
                String place = places.get(n);
                int read = firstIndex(was, 0, i -> i.getOpcode() == Opcode.SGET_OBJECT && field(i).toString().equals(place));
                int next = firstIndex(was, read + 1, i -> i.getOpcode() == Opcode.SGET_OBJECT);
                int asked = firstIndex(was, read + 1, i -> i.getOpcode() == Opcode.INVOKE_INTERFACE && descriptor(called(i)).equals("()I"));
                Instruction answer = asked < 0 || next >= 0 && asked > next ? null : get(was, asked + 1);
                if (answer == null || answer.getOpcode() != Opcode.MOVE_RESULT) {
                    fail("the side menu's counts " + old + " no longer ask one for " + labels.get(n));
                    found = false;
                    continue;
                }
                int count = firstRegister(answer);
                found &= hookAt(old, actual(old), asked + 2, hooks.get(n), List.of(count), count, List.of(count));
            }
            return found;
        }

        static boolean popsInHidden(List<Instruction> body) {
            int asked = firstIndex(body, 0, i -> called(i) != null && called(i).getName().equals("getVisibility"));
            Instruction answer = asked < 0 ? null : get(body, asked + 1), test = asked < 0 ? null : get(body, asked + 2);
            return answer != null && test != null && answer.getOpcode() == Opcode.MOVE_RESULT && test.getOpcode() == Opcode.IF_EQZ
                    && firstRegister(answer) == firstRegister(test) && body.stream().anyMatch(i -> called(i) != null && called(i).getName().equals("startAnimation"));
        }

        /** Tumblr's tab list handed over before it's frozen, and the bottom bar's view right after its controller is built. */
        void bottomBarTabs(Contract c) {
            List<Method> builders = new ArrayList<>();
            for (Method m : tumblrMethods()) if (isStatic(m) && descriptor(m).equals("()Ljava/util/List;") && buildsTabList(instructions(m))) builders.add(m);
            Method old = unique(builders, "Tumblr's tab list builder");
            boolean found = false;
            if (old != null) {
                List<Instruction> was = instructions(old);
                List<Integer> list = arguments(was.get(was.size() - 3));
                found = hookAt(old, actual(old), was.size() - 3, c.strings.get(0), list, -1, list);
            }
            ClassDef bar = badgeBar(c.strings.get(2));
            List<Method> makers = new ArrayList<>();
            List<Integer> made = new ArrayList<>();
            if (bar != null) for (Method m : tumblrMethods()) {
                if (m.getDefiningClass().equals(bar.getType())) continue;
                List<Instruction> body = instructions(m);
                for (int at = 0; at < body.size(); at++) {
                    MethodReference r = called(body.get(at));
                    if ((body.get(at).getOpcode() == Opcode.INVOKE_DIRECT || body.get(at).getOpcode() == Opcode.INVOKE_DIRECT_RANGE) && r.getDefiningClass().equals(bar.getType())
                            && r.getName().equals("<init>") && !r.getParameterTypes().isEmpty() && r.getParameterTypes().get(0).toString().equals("Landroid/view/ViewGroup;")) {
                        makers.add(m); made.add(at);
                    }
                }
            }
            boolean barred = false;
            if (makers.size() != 1) fail("the bottom bar's controller is built in " + makers.size() + " places, expected 1");
            else {
                Method maker = makers.get(0);
                List<Integer> view = List.of(arguments(instructions(maker).get(made.get(0))).get(1));
                barred = hookAt(maker, actual(maker), made.get(0) + 1, c.strings.get(1), view, -1, view);
            }
            capability(c.callee, found && barred);
        }

        /**
         * The main screen's method that logs a start tab missing from its list hands the screen and
         * the dashboard's place over as soon as it knows that place, and keeps the answer in its register.
         */
        void startTab(Contract c) {
            List<Method> starts = new ArrayList<>();
            for (Method m : tumblrMethods())
                if (m.getDefiningClass().equals(c.strings.get(1)) && !isStatic(m) && descriptor(m).equals("(Landroid/os/Bundle;)I")
                        && instructions(m).stream().anyMatch(i -> reference(i) instanceof StringReference s && s.getString().startsWith(c.strings.get(2)))) starts.add(m);
            Method old = unique(starts, "the main screen's start tab");
            boolean found = false;
            if (old != null) {
                List<Instruction> was = instructions(old);
                FieldReference tab = field(get(was, 0));
                MethodReference place = called(get(was, 1));
                Instruction kept = get(was, 2);
                if (tab == null || !tab.getName().equals("Dashboard") || place == null || !place.getReturnType().equals("I")
                        || kept == null || kept.getOpcode() != Opcode.MOVE_RESULT)
                    fail("the main screen's start tab doesn't begin with the dashboard's place in " + old);
                else {
                    int register = firstRegister(kept);
                    found = hookAt(old, actual(old), 3, c.strings.get(0), List.of(parameter(old, -1), register), register, List.of(parameter(old, -1), register));
                }
            }
            capability(c.callee, found);
        }

        /**
         * The tags row's method that builds a tag's chip hands the chip and the tag over right after
         * the chip's one (String, int) call wrote the tag on it.
         */
        void tagPress(Contract c) {
            List<Method> builders = new ArrayList<>();
            List<Integer> writes = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                if (!m.getDefiningClass().equals(c.strings.get(1)) || isStatic(m) || !extendsClass(m.getReturnType(), "Landroidx/appcompat/widget/AppCompatTextView;")
                        || m.getParameterTypes().stream().noneMatch(t -> t.toString().equals(c.strings.get(2)))) continue;
                List<Instruction> body = instructions(m);
                List<Integer> at = new ArrayList<>();
                for (int i = 0; i < body.size(); i++) if (body.get(i).getOpcode() == Opcode.INVOKE_VIRTUAL && called(body.get(i)) != null
                        && called(body.get(i)).getDefiningClass().equals(m.getReturnType())
                        && called(body.get(i)).getParameterTypes().stream().map(Object::toString).toList().equals(List.of(STRING_TYPE, "I"))) at.add(i);
                if (at.size() == 1) { builders.add(m); writes.add(at.get(0)); }
            }
            Method old = unique(builders, "the method that builds a tag's chip");
            boolean found = false;
            if (old != null) {
                List<Integer> chip = arguments(instructions(old).get(writes.get(0)));
                List<Integer> written = chip.subList(0, 2);
                found = hookAt(old, actual(old), writes.get(0) + 1, c.strings.get(0), written, -1, written);
            }
            capability(c.callee, found);
        }

        /**
         * The timeline's photo long press reads its card's post and hands the photo and the post over
         * before anything else. The two menus it can open each hand their list of choices and the
         * menu's arguments over right after reading the list, keep the list that comes back, and ask
         * about a tapped choice first. The block post hands back the post it was made from.
         */
        void photoMenu(Contract c) {
            String pressed = c.strings.get(0), fragment = c.strings.get(4), card = c.strings.get(5), composed = c.strings.get(7);
            Method press = unique(tumblrMethods().stream().filter(m -> m.getDefiningClass().equals(fragment) && !isStatic(m)
                    && descriptor(m).equals("(Landroid/view/View;" + card + ")Z") && instructions(m).stream().anyMatch(i ->
                            reference(i) instanceof StringReference s && s.getString().equals(c.strings.get(6)))).toList(), "the timeline's photo long press");
            Method payload = publicGetterOf(card, "Lcom/tumblr/rumblr/model/Timelineable;"), post = publicGetterOf(composed, c.strings.get(8));
            boolean found = press != null && payload != null && post != null;
            if (found) {
                Method m = actual(press);
                List<Integer> sites = calls(m, pressed, 1);
                List<Instruction> body = m == null ? List.of() : instructions(m);
                int scratch = sites.size() == 1 ? firstRegister(get(body, 1)) : -1;
                boolean first = scratch >= 0 && sites.get(0) == 2 && scratch < parameter(m, -1) && deadAt(press, 0, scratch)
                        && callIs(body.get(0), Opcode.INVOKE_VIRTUAL, payload.toString(), parameter(m, 1))
                        && movesTo(body.get(1), scratch, Opcode.MOVE_RESULT_OBJECT)
                        && callIs(body.get(2), Opcode.INVOKE_STATIC, pressed, parameter(m, 0), scratch);
                if (first) { remove(m, 0, 3); vouch(m, 2, List.of(scratch)); }
                else if (sites.size() == 1) fail("the photo long press doesn't hand over the photo and its card's post first in " + m);
                found = first;
                if (!covariantBridge(composed, c.strings.get(3), "hushBlockPost", "Ljava/lang/Object;", post)) {
                    fail(composed + " doesn't hand back " + post);
                    found = false;
                }
                List<String> menus = photoMenus(press);
                String[] lists = c.strings.get(9).split(",");
                if (menus.size() != lists.length) { fail("the photo long press doesn't open two photo menus in " + press); found = false; }
                else for (int k = 0; k < lists.length; k++) found &= photoMenu(menus.get(k), lists[k], c.strings.get(1), c.strings.get(2));
            }
            capability(c.callee, found);
        }

        /**
         * The post lists' adapter fills a row in its parent class, then reads the row's card once.
         * Right after that the row and its card go over, the row read from the view its holder keeps
         * into a free local.
         */
        void seenPostRows(Contract c) {
            String row = c.strings.get(0), holder = c.strings.get(1), card = c.strings.get(2), list = "Ljava/util/List;", view = "Landroid/view/View;";
            String base = holder;
            for (ClassDef cd; (cd = clean.classes.get(base)) != null && clean.classes.containsKey(cd.getSuperclass()); ) base = cd.getSuperclass();
            String parent = "(" + base + "I" + list + ")V";
            List<Method> fills = tumblrMethods().stream().filter(m -> !isStatic(m) && descriptor(m).equals("(" + holder + "I" + list + ")V")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.INVOKE_SUPER && called(i) != null && descriptor(called(i)).equals(parent))).toList();
            Method old = unique(fills, "the method that fills a post list's row");
            String kept = null;
            if (clean.classes.get(base) != null) for (Field f : clean.classes.get(base).getFields())
                if (f.getType().equals(view) && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) && AccessFlags.FINAL.isSet(f.getAccessFlags()))
                    kept = kept == null ? f.getDefiningClass() + "->" + f.getName() + ":" + view : "";
            boolean found = false;
            if (old != null && kept != null && !kept.isEmpty()) {
                List<Instruction> was = instructions(old);
                List<Integer> reads = new ArrayList<>();
                int filled = firstIndex(was, 0, i -> i.getOpcode() == Opcode.INVOKE_SUPER);
                for (int i = 0; i < was.size(); i++) if (called(was.get(i)) != null && descriptor(called(was.get(i))).equals("(I)" + card)) reads.add(i);
                Instruction read = reads.size() == 1 ? get(was, reads.get(0) + 1) : null;
                if (read == null || read.getOpcode() != Opcode.MOVE_RESULT_OBJECT || filled > reads.get(0)) fail("a filled row's card isn't read once and kept in " + old);
                else {
                    Method m = actual(old);
                    int cleanAt = reads.get(0) + 2, shown = parameter(old, 0);
                    List<Integer> sites = calls(m, row, 1);
                    if (sites.size() == 1) {
                        List<Instruction> body = instructions(m);
                        int at = sites.get(0), scratch = at > 0 ? firstRegister(body.get(at - 1)) : -1;
                        found = scratch >= 0 && scratch < parameter(m, -1) && scratch != firstRegister(read) && deadAt(old, cleanAt, scratch)
                                && !writtenBetween(was, 0, cleanAt, shown)
                                && fieldIs(body.get(at - 1), Opcode.IGET_OBJECT, kept, scratch, shown)
                                && callIs(body.get(at), Opcode.INVOKE_STATIC, row, scratch, firstRegister(read));
                        if (!found) fail("a filled row doesn't hand over its own view and card in " + m);
                        else {
                            remove(m, at - 1, at + 1);
                            anchor(m, at - 1, cleanAt, row);
                            fallthroughOnly(old, cleanAt, row);
                            vouch(m, at - 1, List.of(shown));
                            vouch(m, at, List.of(scratch, firstRegister(read)));
                        }
                    }
                }
            } else if (old != null) fail("a row's holder doesn't keep one view of its own in " + base);
            capability(c.callee, found);
        }

        /**
         * Mark posts you already reblogged. The class holding [strings 4] keeps Tumblr's reblogged ids:
         * its (String)V that adds to the set hands the id to [strings 0] first thing, the one that
         * removes from it to [strings 1]. The one static method returning the footer's reblog state
         * that asks the set's (String)Z hands the answer, the post (its card or, on the way, its model:
         * nothing else is ever written there) and the id asked about to [strings 2] right after,
         * the answer moved back. The reblog button, right after it reads [strings 5] as text, moves
         * its state into a free local, reads the state's lit flag (the getter of the field its
         * constructor keeps its first boolean in) and hands it and the label to [strings 3], the
         * label moved back.
         */
        void rebloggedPosts(Contract c) {
            List<String> hooks = c.strings;
            String key = hooks.get(4), labelName = hooks.get(5), string = "Ljava/lang/String;", set = "Ljava/util/HashSet;";
            // Signing out clears the key too, from a class that keeps no set of its own.
            Set<String> owners = new HashSet<>();
            for (Method m : clean.holding(key)) for (Method k : clean.classes.get(m.getDefiningClass()).getMethods())
                if (!isStatic(k) && k.getImplementation() != null && k.getReturnType().equals("Z")
                        && instructions(k).stream().anyMatch(i -> isCall(i, set, "contains", "(Ljava/lang/Object;)Z"))) owners.add(m.getDefiningClass());
            boolean found = owners.size() == 1;
            if (!found) fail("Tumblr's reblogged post ids aren't kept in one class");
            Method noted = null, undone = null, asked = null;
            if (found) {
                List<Method> adds = new ArrayList<>(), removes = new ArrayList<>(), asks = new ArrayList<>();
                for (Method m : clean.classes.get(owners.iterator().next()).getMethods()) {
                    if (isStatic(m) || m.getImplementation() == null) continue;
                    String shape = descriptor(m);
                    for (Instruction i : instructions(m)) {
                        if (shape.equals("(" + string + ")V") && isCall(i, set, "add", "(Ljava/lang/Object;)Z")) adds.add(m);
                        if (shape.equals("(" + string + ")V") && isCall(i, set, "remove", "(Ljava/lang/Object;)Z")) removes.add(m);
                        if (shape.equals("(" + string + ")Z") && isCall(i, set, "contains", "(Ljava/lang/Object;)Z")) asks.add(m);
                    }
                }
                noted = unique(adds, "the method that adds a reblogged post id");
                undone = unique(removes, "the method that removes a reblogged post id");
                asked = unique(asks, "the method that asks for a reblogged post id");
                found = noted != null && undone != null && asked != null;
            }
            if (found) {
                found &= hookAt(noted, actual(noted), 0, hooks.get(0), List.of(parameter(noted, 0)), -1, List.of(parameter(noted, 0)));
                found &= hookAt(undone, actual(undone), 0, hooks.get(1), List.of(parameter(undone, 0)), -1, List.of(parameter(undone, 0)));
            }
            Method button = found ? footerControl(FOOTER_CONTROLS + "ReblogEngagement") : null;
            String state = button == null || button.getParameterTypes().isEmpty() ? null : button.getParameterTypes().get(0).toString();
            String getter = state == null ? null : litGetter(state);
            if (getter == null) found = false;
            if (found) {
                String asks = asked.toString();
                List<Method> builders = new ArrayList<>();
                for (Method m : tumblrMethods()) if (isStatic(m) && m.getReturnType().equals(state)
                        && instructions(m).stream().anyMatch(i -> asks.equals(String.valueOf(reference(i))))) builders.add(m);
                Method old = unique(builders, "the method that builds the reblog button's state");
                List<Instruction> was = old == null ? List.of() : instructions(old);
                List<Integer> calls = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) if (asks.equals(String.valueOf(reference(was.get(k))))) calls.add(k);
                Instruction moved = calls.size() == 1 ? get(was, calls.get(0) + 1) : null;
                if (moved == null || moved.getOpcode() != Opcode.MOVE_RESULT) { fail("the reblog state doesn't keep its one answer in " + old); found = false; }
                else {
                    int call = calls.get(0), result = firstRegister(moved), id = arguments(was.get(call)).get(1), post = parameter(old, 0);
                    for (int k = 0; k < call; k++) if (writes(was.get(k), post) && was.get(k).getOpcode() != Opcode.MOVE_RESULT_OBJECT
                            && was.get(k).getOpcode() != Opcode.CHECK_CAST) { fail("the reblog state's post can be something else in " + old); found = false; }
                    if (found) found = hookAt(old, actual(old), call + 2, hooks.get(2), List.of(result, post, id), result, List.of(result, post, id));
                }
            }
            if (found) {
                List<Instruction> was = instructions(button);
                List<Integer> reads = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) if (was.get(k).getOpcode() == Opcode.SGET && reference(was.get(k)) instanceof FieldReference f
                        && f.getName().equals(labelName)) reads.add(k);
                int text = reads.size() == 1 ? firstIndex(was, reads.get(0) + 1, i -> i.getOpcode() == Opcode.MOVE_RESULT_OBJECT) : -1;
                MethodReference reader = text > 0 ? called(was.get(text - 1)) : null;
                if (reader == null || !reader.getReturnType().equals(string)) { fail("the reblog button doesn't read its label as text in " + button); found = false; }
                else {
                    Method m = actual(button);
                    int cleanAt = text + 1, label = firstRegister(was.get(text)), shown = parameter(button, 0);
                    List<Integer> sites = calls(m, hooks.get(3), 1);
                    List<Instruction> body = instructions(m);
                    int at = sites.size() == 1 ? sites.get(0) : -1;
                    Instruction copy = get(body, at - 3);
                    int scratch = copy instanceof TwoRegisterInstruction t ? t.getRegisterA() : -1;
                    found = at >= 3 && copy.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && ((TwoRegisterInstruction) copy).getRegisterB() == shown
                            && scratch >= 0 && scratch < parameter(m, -1) && scratch != label && deadAt(button, cleanAt, scratch)
                            && !writtenBetween(was, 0, cleanAt, shown)
                            && callIs(body.get(at - 2), Opcode.INVOKE_VIRTUAL, getter, scratch)
                            && movesTo(body.get(at - 1), scratch, Opcode.MOVE_RESULT)
                            && callIs(body.get(at), Opcode.INVOKE_STATIC, hooks.get(3), label, scratch)
                            && movesTo(get(body, at + 1), label, Opcode.MOVE_RESULT_OBJECT);
                    if (!found) fail("the reblog button doesn't hand over its label and lit flag in " + m);
                    else {
                        remove(m, at - 3, at + 2);
                        anchor(m, at - 3, cleanAt, hooks.get(3));
                        fallthroughOnly(button, cleanAt, hooks.get(3));
                        vouch(m, at - 3, List.of(shown));
                        vouch(m, at - 2, List.of(scratch));
                        vouch(m, at, List.of(label, scratch));
                    }
                }
            }
            capability(c.callee, found);
        }

        /**
         * Open the exact reblog. The one class with a (holder, String)V method loading [strings 2],
         * the holder being [strings 3], is the post header's binder. That method asks [strings 1]
         * first thing with the holder and the name, returning at once on true; the binder's own
         * (post, holder, List, int)V hands [strings 0] the post and the holder first thing.
         */
        void exactReblog(Contract c) {
            String header = c.strings.get(0), open = c.strings.get(1), source = c.strings.get(2), holder = c.strings.get(3);
            String opens = "(" + holder + "Ljava/lang/String;)V";
            Set<String> owners = new HashSet<>();
            for (Method m : clean.holding(source)) if (!isStatic(m) && descriptor(m).equals(opens)) owners.add(m.getDefiningClass());
            boolean found = owners.size() == 1;
            if (!found) fail("the post header's blog name tap isn't in one class");
            if (found) {
                List<Method> openers = new ArrayList<>(), binders = new ArrayList<>();
                for (Method m : clean.classes.get(owners.iterator().next()).getMethods()) {
                    if (isStatic(m) || m.getImplementation() == null) continue;
                    if (descriptor(m).equals(opens) && clean.texts.get(m.toString()).contains(source)) openers.add(m);
                    List<? extends CharSequence> p = m.getParameterTypes();
                    if (p.size() == 4 && m.getReturnType().equals("V") && !p.get(0).toString().equals("Ljava/lang/Object;")
                            && p.get(1).toString().equals(holder) && p.get(2).toString().equals("Ljava/util/List;") && p.get(3).toString().equals("I")) binders.add(m);
                }
                Method opener = unique(openers, "the header's blog name tap"), binder = unique(binders, "the post header's bind");
                found = opener != null && binder != null;
                if (found) {
                    Tail back = (body, from) -> body.get(from).getOpcode() == Opcode.RETURN_VOID;
                    found = guardFirst(opener, open, List.of(parameter(opener, 0), parameter(opener, 1)), 1, back);
                    List<Integer> shown = List.of(parameter(binder, 0), parameter(binder, 1));
                    found &= hookAt(binder, actual(binder), 0, header, shown, -1, shown);
                }
            }
            capability(c.callee, found);
        }

        /** The getter of the clean class [state] answering the first boolean its constructor keeps, or null. */
        String litGetter(String state) {
            ClassDef type = clean.classes.get(state);
            List<Method> inits = new ArrayList<>();
            if (type != null) for (Method m : type.getMethods()) if (m.getName().equals("<init>") && m.getImplementation() != null) inits.add(m);
            Method init = unique(inits, "the reblog button state's constructor");
            int flag = -1;
            if (init != null) for (int k = 0; k < init.getParameterTypes().size() && flag < 0; k++) if (init.getParameterTypes().get(k).toString().equals("Z")) flag = k;
            if (flag < 0) { fail("the reblog button's state takes no boolean"); return null; }
            int register = parameter(init, flag);
            Set<String> kept = new HashSet<>();
            for (Instruction i : instructions(init)) if (i.getOpcode() == Opcode.IPUT_BOOLEAN && firstRegister(i) == register) kept.add(String.valueOf(reference(i)));
            if (kept.size() != 1) { fail("the reblog button's state doesn't keep its first boolean in one field"); return null; }
            String field = kept.iterator().next();
            List<Method> getters = new ArrayList<>();
            for (Method m : type.getMethods()) if (!isStatic(m) && m.getImplementation() != null && descriptor(m).equals("()Z")
                    && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.IGET_BOOLEAN && field.equals(String.valueOf(reference(i))))) getters.add(m);
            Method getter = unique(getters, "the reblog button state's lit getter");
            return getter == null ? null : getter.toString();
        }

        /** The menu the press calls, then the one it makes on top of it. Empty unless there's one of each. */
        List<String> photoMenus(Method press) {
            Set<String> called = new HashSet<>(), made = new HashSet<>();
            for (Instruction i : instructions(press)) {
                MethodReference to = called(i);
                if (to != null && to.getName().equals("onLongClick") && descriptor(to).equals("(Landroid/view/View;)Z")) called.add(to.getDefiningClass());
            }
            for (Instruction i : instructions(press)) if (i.getOpcode() == Opcode.NEW_INSTANCE) {
                ClassDef type = clean.classes.get(String.valueOf(reference(i)));
                if (type != null && called.contains(type.getSuperclass())) made.add(type.getType());
            }
            return called.size() == 1 && made.size() == 1 ? List.of(called.iterator().next(), made.iterator().next()) : List.of();
        }

        boolean photoMenu(String menu, String list, String choices, String picked) {
            String bundle = "Landroid/os/Bundle;", field = "Lcom/tumblr/R$array;->" + list + ":I", read = "Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;";
            List<Method> own = tumblrMethods().stream().filter(m -> m.getDefiningClass().equals(menu) && !isStatic(m)).toList();
            Method builder = unique(own.stream().filter(m -> m.getParameterTypes().size() == 3 && m.getParameterTypes().get(2).toString().equals(bundle)
                    && instructions(m).stream().anyMatch(i -> field.equals(String.valueOf(reference(i))))).toList(), "the photo menu's " + list);
            Method tapped = unique(own.stream().filter(m -> AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                    && descriptor(m).equals("(ILjava/lang/String;" + bundle + ")V")).toList(), "the method a tapped choice in " + list + " reaches");
            if (builder == null || tapped == null) return false;
            List<Integer> reads = callSites(instructions(builder), read);
            Instruction kept = reads.size() == 1 ? get(instructions(builder), reads.get(0) + 1) : null;
            if (kept == null || kept.getOpcode() != Opcode.MOVE_RESULT_OBJECT) { fail(list + " isn't read once and kept in " + builder); return false; }
            int register = firstRegister(kept);
            boolean offered = hookAt(builder, actual(builder), reads.get(0) + 2, choices, List.of(register, parameter(builder, 2)), register, List.of(register));
            return guardFirst(tapped, picked, List.of(parameter(tapped, 0), parameter(tapped, 2)), 1, RETURN_NOTHING) && offered;
        }

        /** [type]'s only public method that takes nothing and answers [result]. */
        Method publicGetterOf(String type, String result) {
            return unique(tumblrMethods().stream().filter(m -> m.getDefiningClass().equals(type) && !isStatic(m)
                    && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && descriptor(m).equals("()" + result)).toList(), type + "'s getter for " + result);
        }

        /** A static ()List adding the Dashboard and Account tabs to a new ArrayList and returning a static (Collection) copy. */
        static boolean buildsTabList(List<Instruction> body) {
            if (body.size() < 4) return false;
            int made = firstIndex(body, 0, i -> i.getOpcode() == Opcode.NEW_INSTANCE);
            if (made < 0 || !String.valueOf(reference(body.get(made))).equals("Ljava/util/ArrayList;")) return false;
            FieldReference first = null;
            boolean last = false;
            for (Instruction i : body) if (i.getOpcode() == Opcode.SGET_OBJECT && field(i) != null) {
                FieldReference f = field(i);
                if (first == null && f.getName().equals("Dashboard")) first = f;
                if (f.getName().equals("Account")) last = first == null || f.getType().equals(first.getType()) || last;
            }
            Instruction copy = body.get(body.size() - 3);
            return first != null && first.getType().equals(first.getDefiningClass()) && last
                    && copy.getOpcode() == Opcode.INVOKE_STATIC && called(copy) != null
                    && called(copy).getParameterTypes().stream().map(Object::toString).toList().equals(List.of("Ljava/util/Collection;"))
                    && body.get(body.size() - 2).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_OBJECT;
        }

        boolean extendsClass(String type, String ancestor) {
            Set<String> seen = new HashSet<>();
            for (String at = type; at != null && seen.add(at); ) {
                if (at.equals(ancestor)) return true;
                ClassDef cd = clean.classes.get(at);
                at = cd == null ? null : cd.getSuperclass();
            }
            return false;
        }

        /**
         * Right after Tumblr sets an activity's theme, right after its Compose colors take their theme
         * wrapper's theme, and where the Dark palette's design colors read their two surface grays.
         */
        void darkBackground(Contract c) {
            List<Method> setters = new ArrayList<>(), composers = new ArrayList<>();
            List<Integer> sets = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                List<Instruction> body = instructions(m);
                List<? extends CharSequence> types = m.getParameterTypes();
                if (!isStatic(m) && m.getReturnType().equals("V") && types.size() == 2 && types.get(1).toString().equals("I") && types.get(0).toString().startsWith("L")) {
                    String activity = types.get(0).toString();
                    int set = firstIndex(body, 0, i -> i.getOpcode() == Opcode.INVOKE_VIRTUAL && isCall(i, activity, "setTheme", "(I)V"));
                    Instruction next = set < 0 ? null : get(body, set + 1);
                    if (next != null && arguments(body.get(set)).get(0) == parameter(m, 0) && next.getOpcode() == Opcode.SGET_OBJECT
                            && field(next).getType().equals(m.getDefiningClass())) { setters.add(m); sets.add(set); }
                }
                if (m.getName().equals("<init>") && descriptor(m).equals("(Landroid/content/Context;I)V")
                        && body.stream().anyMatch(i -> i.getOpcode() == Opcode.NEW_INSTANCE && String.valueOf(reference(i)).equals("Landroid/view/ContextThemeWrapper;"))
                        && body.stream().anyMatch(FeatureCheck::themeOfWrapper)
                        && body.stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), c.strings.get(2)))) composers.add(m);
            }
            boolean found = false;
            Method setter = unique(setters, "the method that sets an activity's theme from its palette");
            if (setter != null && !extendsClass(setter.getParameterTypes().get(0).toString(), "Landroid/app/Activity;"))
                fail(setter.getParameterTypes().get(0) + ", whose theme Tumblr sets, isn't an activity");
            else if (setter != null) {
                int set = sets.get(0);
                List<Integer> activity = List.of(arguments(instructions(setter).get(set)).get(0));
                found = hookAt(setter, actual(setter), set + 1, c.strings.get(0), activity, -1, List.of());
            }
            Method composer = unique(composers, "the constructor that makes the theme Tumblr's Compose colors read");
            boolean themed = false;
            if (composer != null) {
                List<Instruction> was = instructions(composer);
                List<Integer> asked = new ArrayList<>();
                for (int at = 0; at < was.size(); at++) if (themeOfWrapper(was.get(at))) asked.add(at);
                Instruction answer = asked.size() == 1 ? get(was, asked.get(0) + 1) : null;
                if (answer == null || answer.getOpcode() != Opcode.MOVE_RESULT_OBJECT) fail("the Compose colors' theme isn't asked for once and kept in a register");
                else themed = hookAt(composer, actual(composer), asked.get(0) + 2, c.strings.get(1), List.of(firstRegister(answer)), -1, List.of(firstRegister(answer)));
            }
            designColors(c.strings.get(3), c.strings.get(4), c.strings.get(5));
            blogColors(c.strings.get(6), c.strings.get(8));
            tagPageColors(c.strings.get(7));
            capability(c.callee, found && themed);
        }

        static final String BLOG_THEME = "Lcom/tumblr/bloginfo/BlogTheme;";
        static final String BLOG_BACKGROUND_KEY = "background_color";
        static final String BLOG_TITLE_KEY = "title_color";
        static final String BLOG_LINK_KEY = "link_color";
        static final String HUB_HEADER = "Lcom/tumblr/rumblr/response/CommunityHubHeaderResponse$CommunityHubHeader;";

        /**
         * The functions that answer a blog's page, title and link colors each handing their answer to
         * its hook right before they return it. A build without all three keeps blogs' colors, as the
         * patch does, since a painted page needs its text colors hooked, so there the hooks go uncalled.
         */
        void blogColors(String pageHook, String textHook) {
            Method page = blogColorReader(BLOG_BACKGROUND_KEY), title = blogColorReader(BLOG_TITLE_KEY), link = blogColorReader(BLOG_LINK_KEY);
            if (page == null || title == null || link == null) return;
            blogColorHook(page, pageHook);
            blogColorHook(title, textHook);
            blogColorHook(link, textHook);
        }

        /**
         * The clean target's function that answers the blog color saved under [saved], found the way the
         * patch finds it: the comparison of two blog themes names the getter right after the key, and the
         * one static (BlogTheme)int beside it that calls that getter and ends by returning a call's answer
         * is the reader. Null without that shape.
         */
        Method blogColorReader(String saved) {
            List<Method> comparisons = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                if (isStatic(m) && descriptor(m).startsWith("(" + BLOG_THEME + BLOG_THEME + ")")
                        && clean.texts.get(m.toString()).contains(saved)) comparisons.add(m);
            }
            if (comparisons.size() != 1) return null;
            List<Instruction> steps = instructions(comparisons.get(0));
            int key = firstIndex(steps, 0, i -> reference(i) instanceof StringReference text && text.getString().equals(saved));
            Instruction read = key < 0 ? null : get(steps, key + 1);
            MethodReference getter = read == null ? null : called(read);
            if (getter == null || !getter.getDefiningClass().equals(BLOG_THEME)) return null;
            List<Method> readers = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                if (isStatic(m) && m.getDefiningClass().equals(comparisons.get(0).getDefiningClass()) && descriptor(m).equals("(" + BLOG_THEME + ")I")
                        && instructions(m).stream().anyMatch(i -> isCall(i, BLOG_THEME, getter.getName(), "()Ljava/lang/String;"))) readers.add(m);
            }
            if (readers.size() != 1) return null;
            List<Instruction> was = instructions(readers.get(0));
            int last = was.size() - 1;
            Instruction kept = get(was, last - 1);
            if (kept == null || kept.getOpcode() != Opcode.MOVE_RESULT || was.get(last).getOpcode() != Opcode.RETURN
                    || firstRegister(kept) != firstRegister(was.get(last))) return null;
            return readers.get(0);
        }

        /** [reader], which ends by returning a call's answer, handing that answer to [hook] right before it returns it. */
        void blogColorHook(Method reader, String hook) {
            List<Instruction> was = instructions(reader);
            int last = was.size() - 1;
            Instruction kept = get(was, last - 1);
            Method m = actual(reader);
            List<Integer> sites = calls(m, hook, 1);
            if (sites.size() != 1) return;
            int at = sites.get(0), register = firstRegister(kept);
            List<Instruction> body = instructions(m);
            if (!arguments(body.get(at)).equals(List.of(register)) || !movesTo(get(body, at + 1), register, Opcode.MOVE_RESULT)) {
                fail(hook + " doesn't take the blog's color and put its answer back where it was in " + m);
                return;
            }
            remove(m, at, at + 2);
            anchor(m, at, last, hook);
            vouch(m, at, List.of(register));
        }

        /**
         * Every read of a tag page header's color handing it to [hook] once it's kept, the answer moved
         * back over it. The JSON adapter's read stays Tumblr's, and any other call of the hook is
         * refused as misrouted.
         */
        void tagPageColors(String hook) {
            for (Method old : tumblrMethods()) {
                if (old.getDefiningClass().endsWith("JsonAdapter;")) continue;
                List<Instruction> was = instructions(old);
                List<Integer> places = new ArrayList<>(), registers = new ArrayList<>();
                for (int at = 0; at + 1 < was.size(); at++) {
                    if (!isCall(was.get(at), HUB_HEADER, "getBackgroundColor", "()Ljava/lang/String;") || was.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
                    places.add(at + 2);
                    registers.add(firstRegister(was.get(at + 1)));
                }
                if (places.isEmpty()) continue;
                Method m = actual(old);
                List<Integer> sites = calls(m, hook, places.size());
                if (sites.size() != places.size()) continue;
                List<Instruction> body = instructions(m);
                for (int k = 0; k < sites.size(); k++) {
                    int at = sites.get(k), register = registers.get(k);
                    if (!arguments(body.get(at)).equals(List.of(register)) || !movesTo(get(body, at + 1), register, Opcode.MOVE_RESULT_OBJECT)) {
                        fail(hook + " doesn't take the tag page's color and put its answer back where it was in " + m);
                        continue;
                    }
                    remove(m, at, at + 2);
                    anchor(m, at, places.get(k), hook);
                    vouch(m, at, List.of(register));
                }
            }
        }

        static final String SHOW_HEADER_KEY = "show_header_image";
        static final String BLOG_PAGES_ACTIVITY = "Lcom/tumblr/ui/activity/BlogPagesActivity;";
        static final String OWN_BLOG_TAB = "Lcom/tumblr/ui/fragment/UserBlogPagesDashboardFragment;";
        static final String BLOG_LAYOUTS = "Lcom/tumblr/R$layout;";
        static final String BLOG_DETAILS_LAYOUT = "widget_blog_details";

        record HeaderPlace(Method method, int at, int register) {}

        /**
         * Hide blog header images: every place a blog's page asks its theme whether to show the header
         * picture hands the kept answer to [hook], whose answer is moved back over it. The places come
         * from the clean target the way the patch finds them, never from the hook. A build where the
         * patch finds none, or one it can't hook, keeps every header: the hook goes uncalled and its
         * capability stays off. Any other call of the hook is refused as misrouted.
         */
        void blogHeaderImages(Contract c) {
            String hook = c.strings.get(0);
            List<HeaderPlace> places = headerPlaces();
            capability(c.callee, places != null);
            if (places == null) return;
            Map<Method, List<HeaderPlace>> byMethod = new LinkedHashMap<>();
            for (HeaderPlace place : places) byMethod.computeIfAbsent(place.method(), k -> new ArrayList<>()).add(place);
            for (Map.Entry<Method, List<HeaderPlace>> entry : byMethod.entrySet()) {
                Method m = actual(entry.getKey());
                if (m == null) { fail(hook + " has no patched copy of " + entry.getKey()); continue; }
                List<HeaderPlace> wanted = entry.getValue();
                List<Integer> sites = calls(m, hook, wanted.size());
                if (sites.size() != wanted.size()) continue;
                List<Instruction> body = instructions(m);
                for (int k = 0; k < sites.size(); k++) {
                    int at = sites.get(k), register = wanted.get(k).register();
                    if (!arguments(body.get(at)).equals(List.of(register)) || !movesTo(get(body, at + 1), register, Opcode.MOVE_RESULT)) {
                        fail(hook + " doesn't take the blog's header answer and put its own back where it was in " + m);
                        continue;
                    }
                    remove(m, at, at + 2);
                    anchor(m, at, wanted.get(k).at(), hook);
                    vouch(m, at, List.of(register));
                }
            }
        }

        /**
         * Where the patch hooks a blog page's header question in the clean target, or null where it
         * leaves the headers. The question is BlogTheme's ()Z getter of the boolean its JSON
         * constructor stores right after reading [SHOW_HEADER_KEY]. The askers are the one class that
         * reads [BLOG_DETAILS_LAYOUT], [BLOG_PAGES_ACTIVITY], [OWN_BLOG_TAB] and the class of the one
         * static comparison of two themes that names the key, in their methods that don't name the key
         * themselves (those compare or save a theme). Each answer kept by a move-result is a place,
         * right after it; a branch landing there, or no place in the header class, gives null. In
         * 47.4.1.100 the getter is q0, asked by ui/widget/c, BlogPagesActivity,
         * UserBlogPagesDashboardFragment and uz2.
         */
        List<HeaderPlace> headerPlaces() {
            ClassDef theme = clean.classes.get(BLOG_THEME);
            if (theme == null) return null;
            Set<String> fields = new HashSet<>();
            for (Method m : theme.getMethods()) {
                List<? extends CharSequence> types = m.getParameterTypes();
                if (!m.getName().equals("<init>") || types.isEmpty() || !types.get(0).toString().equals("Lorg/json/JSONObject;")) continue;
                List<Instruction> body = instructions(m);
                int key = firstIndex(body, 0, i -> reference(i) instanceof StringReference text && text.getString().equals(SHOW_HEADER_KEY));
                if (key < 0) continue;
                int store = firstIndex(body, key + 1, i -> i.getOpcode() == Opcode.IPUT_BOOLEAN);
                FieldReference kept = store < 0 ? null : field(body.get(store));
                if (kept != null && kept.getDefiningClass().equals(BLOG_THEME)) fields.add(kept.getName());
            }
            if (fields.size() != 1) return null;
            String field = fields.iterator().next();
            List<String> getters = new ArrayList<>();
            for (Method m : theme.getMethods()) {
                List<Instruction> body = instructions(m);
                if (!isStatic(m) && descriptor(m).equals("()Z") && body.size() == 2 && body.get(0).getOpcode() == Opcode.IGET_BOOLEAN
                        && field(body.get(0)).getName().equals(field) && body.get(1).getOpcode() == Opcode.RETURN) getters.add(m.getName());
            }
            if (getters.size() != 1) return null;
            String getter = getters.get(0);
            Set<String> headerViews = new HashSet<>(), helpers = new HashSet<>();
            Map<String, List<Method>> asked = new HashMap<>();
            for (ClassDef cd : clean.classes.values()) {
                if (cd.getType().startsWith(OWN)) continue;
                for (Method m : cd.getMethods()) {
                    List<Instruction> body = instructions(m);
                    if (body.stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && field(i).getDefiningClass().equals(BLOG_LAYOUTS)
                            && field(i).getName().equals(BLOG_DETAILS_LAYOUT))) headerViews.add(cd.getType());
                    if (isStatic(m) && descriptor(m).startsWith("(" + BLOG_THEME + BLOG_THEME + ")")
                            && clean.texts.get(m.toString()).contains(SHOW_HEADER_KEY)) helpers.add(cd.getType());
                    if (body.stream().anyMatch(i -> asksHeader(i, getter))) asked.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(m);
                }
            }
            if (headerViews.size() != 1 || helpers.size() != 1) return null;
            String headerView = headerViews.iterator().next();
            List<HeaderPlace> places = new ArrayList<>();
            for (String owner : new java.util.LinkedHashSet<>(List.of(headerView, BLOG_PAGES_ACTIVITY, OWN_BLOG_TAB, helpers.iterator().next()))) {
                for (Method m : asked.getOrDefault(owner, List.of())) {
                    if (clean.texts.get(m.toString()).contains(SHOW_HEADER_KEY)) continue;
                    List<Instruction> body = instructions(m);
                    for (int at = 0; at < body.size(); at++) {
                        if (!asksHeader(body.get(at), getter) || get(body, at + 1) == null || body.get(at + 1).getOpcode() != Opcode.MOVE_RESULT) continue;
                        if (at + 2 >= body.size() || branchesOnto(m, at + 2)) return null;
                        places.add(new HeaderPlace(m, at + 2, firstRegister(body.get(at + 1))));
                    }
                }
            }
            return places.stream().anyMatch(place -> place.method().getDefiningClass().equals(headerView)) ? places : null;
        }

        static boolean asksHeader(Instruction i, String getter) {
            return i.getOpcode() == Opcode.INVOKE_VIRTUAL && isCall(i, BLOG_THEME, getter, "()Z");
        }

        /** Whether a branch or a switch case in [m] lands on instruction [index]; a fall-through doesn't count. */
        boolean branchesOnto(Method m, int index) {
            FeatureFlow graph = flow(m);
            for (int from = 0; from < graph.normal.size(); from++) {
                if (graph.layout.instructions.get(from) instanceof OffsetInstruction && from + 1 != index && graph.normal.get(from).contains(index)) return true;
            }
            return false;
        }

        /**
         * Hide the For you tab. The dashboard's row of tabs is built by the one place that asks a
         * tab whether it's hidden, branches on the answer right after and adds the tab to a
         * collection. [hook] is asked there once, in front of that branch, with the tab that's
         * added and Tumblr's answer, and its own answer is moved back over Tumblr's. The tab asked
         * has to be the tab added: the same register, or a cast copy of it. The hidden answer is the
         * tab's ()Z getter of the boolean its description prints after the rule's label. A clean
         * target with no such place has nothing to hook and its capability stays off.
         */
        void forYouTab(Contract c) {
            String hook = c.strings.get(0), tab = c.strings.get(1);
            ClassDef owner = clean.classes.get(tab);
            String getter = owner == null ? null : printedGetter(owner, c.strings.get(2));
            List<Method> keepers = new ArrayList<>();
            List<Integer> asks = new ArrayList<>();
            if (getter != null) for (Method m : tumblrMethods()) {
                List<Instruction> body = instructions(m);
                for (int k = 0; k + 3 < body.size(); k++) {
                    Instruction kept = body.get(k + 1), test = body.get(k + 2), add = body.get(k + 3);
                    if (body.get(k).getOpcode() != Opcode.INVOKE_VIRTUAL || !isCall(body.get(k), tab, getter, "()Z")) continue;
                    if (kept.getOpcode() != Opcode.MOVE_RESULT || test.getOpcode() != Opcode.IF_NEZ || firstRegister(test) != firstRegister(kept)) continue;
                    if (add.getOpcode() != Opcode.INVOKE_INTERFACE || !isCall(add, "Ljava/util/Collection;", "add", "(Ljava/lang/Object;)Z")) continue;
                    keepers.add(m);
                    asks.add(k);
                }
            }
            boolean found = false;
            if (keepers.size() > 1) fail(hook + ": " + keepers.size() + " places keep the tabs that aren't hidden, expected 1");
            else if (keepers.size() == 1) {
                Method old = keepers.get(0);
                List<Instruction> body = instructions(old);
                int at = asks.get(0), asked = arguments(body.get(at)).get(0), hidden = firstRegister(body.get(at + 1));
                int kept = arguments(body.get(at + 3)).get(1), back = at - 1;
                while (back >= 0 && body.get(back).getOpcode() == Opcode.CHECK_CAST && firstRegister(body.get(back)) == asked) back--;
                Instruction copy = get(body, back);
                boolean same = asked == kept || copy instanceof TwoRegisterInstruction t && t.getRegisterA() == asked && t.getRegisterB() == kept
                        && Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16).contains(copy.getOpcode());
                if (!same || kept == hidden || kept >= 16 || hidden >= 16) fail(hook + ": the tab that's kept isn't the tab that's asked in " + old);
                else found = hookAt(old, actual(old), at + 2, hook, List.of(kept, hidden), hidden, List.of(kept, hidden));
            }
            capability(c.callee, found);
        }

        /**
         * The name of [owner]'s ()Z getter of the boolean its toString prints right after [label],
         * or null. R8 reads every field up front and appends them afterwards, so the printed
         * register is followed back to the read that filled it.
         */
        static String printedGetter(ClassDef owner, String label) {
            Method described = null;
            for (Method m : owner.getMethods()) if (m.getName().equals("toString") && descriptor(m).equals("()" + STRING_TYPE)) described = m;
            if (described == null) return null;
            List<Instruction> body = instructions(described);
            int named = firstIndex(body, 0, i -> reference(i) instanceof StringReference text && text.getString().equals(label));
            if (named < 0) return null;
            int shown = firstIndex(body, named + 1, i -> reference(i) instanceof StringReference
                    || isCall(i, "Ljava/lang/StringBuilder;", "append", "(Z)Ljava/lang/StringBuilder;"));
            if (shown < 0 || reference(body.get(shown)) instanceof StringReference) return null;
            int printed = arguments(body.get(shown)).get(1), read = shown - 1;
            while (read >= 0 && !writes(body.get(read), printed)) read--;
            FieldReference kept = read < 0 || body.get(read).getOpcode() != Opcode.IGET_BOOLEAN ? null : field(body.get(read));
            if (kept == null || !kept.getDefiningClass().equals(owner.getType())) return null;
            List<String> getters = new ArrayList<>();
            for (Method m : owner.getMethods()) {
                List<Instruction> steps = instructions(m);
                if (!isStatic(m) && descriptor(m).equals("()Z") && steps.size() == 2 && steps.get(0).getOpcode() == Opcode.IGET_BOOLEAN
                        && field(steps.get(0)).getName().equals(kept.getName()) && steps.get(1).getOpcode() == Opcode.RETURN) getters.add(m.getName());
            }
            return getters.size() == 1 ? getters.get(0) : null;
        }

        /**
         * Hide the dashboard tab row. The rule's class, the dashboard's host, asks once in its
         * onViewCreated for its row of tabs, a call that takes nothing and answers a TabLayout, and
         * [hook] gets the row from the register it lands in, right after. The host also keeps its
         * edit tabs button there, the view the rule's id names, in a field of its own, and the one
         * other method reading that field, an instance ()V, asks [question] first thing and returns
         * at once on true. A clean target without both places has nothing to hook and its
         * capability stays off.
         */
        void dashboardTabRow(Contract c) {
            String hook = c.strings.get(0), question = c.strings.get(1), owner = c.strings.get(2), id = c.strings.get(3);
            ClassDef host = clean.classes.get(owner);
            List<Method> views = new ArrayList<>();
            if (host != null) for (Method m : host.getMethods())
                if (!isStatic(m) && m.getName().equals("onViewCreated") && m.getImplementation() != null
                        && descriptor(m).equals("(Landroid/view/View;Landroid/os/Bundle;)V")) views.add(m);
            Method made = views.size() == 1 ? views.get(0) : null;
            int asked = -1, tabs = -1;
            FieldReference button = null;
            if (made != null) {
                List<Instruction> body = instructions(made);
                List<Integer> asks = new ArrayList<>();
                for (int k = 0; k < body.size(); k++) {
                    Instruction i = body.get(k);
                    MethodReference r = called(i);
                    if ((i.getOpcode() == Opcode.INVOKE_VIRTUAL || i.getOpcode() == Opcode.INVOKE_VIRTUAL_RANGE) && r != null
                            && r.getParameterTypes().isEmpty() && r.getReturnType().equals(TAB_LAYOUT)) asks.add(k);
                }
                Instruction landed = asks.size() == 1 ? get(body, asks.get(0) + 1) : null;
                if (landed != null && landed.getOpcode() == Opcode.MOVE_RESULT_OBJECT) {
                    asked = asks.get(0);
                    tabs = firstRegister(landed);
                }
                button = keptView(owner, body, id);
            }
            List<Method> showers = new ArrayList<>();
            if (button != null) for (Method m : host.getMethods()) {
                if (m.equals(made) || m.getImplementation() == null) continue;
                for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.IGET_OBJECT && button.equals(field(i))) { showers.add(m); break; }
            }
            Method shower = showers.size() == 1 && !isStatic(showers.get(0)) && descriptor(showers.get(0)).equals("()V") ? showers.get(0) : null;
            boolean found = false;
            if (asked >= 0 && shower != null) {
                found = hookAt(made, actual(made), asked + 2, hook, List.of(tabs), -1, List.of(tabs));
                found &= guardFirst(shower, question, List.of(), 1, RETURN_NOTHING);
            }
            capability(c.callee, found);
        }

        /**
         * Select post text. The gesture listener behind a post's text is the one subclass of the
         * rule's [base] keeping a ClickableSpan and a view. Its static touch handling, taking the
         * listener, the detector, the view and the event, asks [touch] first thing with the last
         * three and returns the answer on true; its onLongPress asks [longPress] first thing with
         * the touch down and returns at once on true. A clean target without that one listener has
         * nothing to hook and its capability stays off.
         */
        void postTextSelection(Contract c) {
            String touch = c.strings.get(0), longPress = c.strings.get(1), base = c.strings.get(2);
            List<ClassDef> listeners = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                if (cd.getType().startsWith(OWN) || !base.equals(cd.getSuperclass())) continue;
                boolean span = false, view = false;
                for (Field f : cd.getFields()) {
                    span |= f.getType().equals("Landroid/text/style/ClickableSpan;");
                    view |= f.getType().equals("Landroid/view/View;");
                }
                if (span && view) listeners.add(cd);
            }
            if (listeners.size() != 1) { capability(c.callee, false); return; }
            String listener = listeners.get(0).getType();
            List<Method> presses = new ArrayList<>(), touches = new ArrayList<>();
            String touchShape = "(" + listener + "Landroid/view/GestureDetector;Landroid/view/View;Landroid/view/MotionEvent;)Z";
            for (Method m : tumblrMethods()) {
                if (!isStatic(m) && m.getDefiningClass().equals(listener) && m.getName().equals("onLongPress")
                        && descriptor(m).equals("(Landroid/view/MotionEvent;)V")) presses.add(m);
                if (isStatic(m) && descriptor(m).equals(touchShape)) touches.add(m);
            }
            Method pressed = unique(presses, "the long press of a post's text");
            Method touched = unique(touches, "the touch handling of a post's text");
            boolean found = pressed != null && touched != null;
            if (found) {
                Tail answered = (body, from) -> movesTo(get(body, from), firstRegister(get(body, from - 2)), Opcode.RETURN);
                found = guardFirst(touched, touch, List.of(parameter(touched, 1), parameter(touched, 2), parameter(touched, 3)), 1, answered);
                found &= guardFirst(pressed, longPress, List.of(parameter(pressed, 0)), 1, RETURN_NOTHING);
            }
            capability(c.callee, found);
        }

        /**
         * Hide badges beside names. Tumblr's badge helper is the class of the one static
         * (accessories, limit) List: that list of badge pictures asks [hook] first thing and returns
         * an empty list on true, and the class's one static (accessories) Z that doesn't read the
         * list, the header check, asks it first thing and answers false on true. A clean target
         * without the helper has nothing to hook and its capability stays off.
         */
        void nameBadges(Contract c) {
            String hook = c.strings.get(0), accessories = c.strings.get(1), limit = c.strings.get(2);
            String listShape = "(" + accessories + limit + ")Ljava/util/List;", checkShape = "(" + accessories + ")Z";
            List<Method> lists = new ArrayList<>();
            for (Method m : tumblrMethods()) if (isStatic(m) && descriptor(m).equals(listShape)) lists.add(m);
            Method icons = unique(lists, "the list of badge pictures after a name");
            ClassDef helper = icons == null ? null : clean.classes.get(icons.getDefiningClass());
            List<Method> checks = new ArrayList<>();
            if (helper != null) for (Method m : helper.getMethods()) {
                if (!isStatic(m) || m.getImplementation() == null || !descriptor(m).equals(checkShape)) continue;
                boolean reads = false;
                for (Instruction i : instructions(m)) reads |= String.valueOf(called(i)).equals(String.valueOf(icons));
                if (!reads) checks.add(m);
            }
            Method header = helper == null ? null : unique(checks, "the check whether a post's header shows badges");
            boolean found = icons != null && header != null;
            if (found) {
                Tail empty = (body, from) -> {
                    Instruction moved = get(body, from + 1);
                    return body.get(from).getOpcode() == Opcode.INVOKE_STATIC
                            && String.valueOf(reference(body.get(from))).equals("Ljava/util/Collections;->emptyList()Ljava/util/List;")
                            && moved != null && moved.getOpcode() == Opcode.MOVE_RESULT_OBJECT
                            && movesTo(get(body, from + 2), firstRegister(moved), Opcode.RETURN_OBJECT);
                };
                Tail no = (body, from) -> body.get(from).getOpcode() == Opcode.CONST_4
                        && ((NarrowLiteralInstruction) body.get(from)).getNarrowLiteral() == 0
                        && movesTo(get(body, from + 1), firstRegister(body.get(from)), Opcode.RETURN);
                found = guardFirst(icons, hook, List.of(), 3, empty);
                found &= guardFirst(header, hook, List.of(), 2, no);
            }
            capability(c.callee, found);
        }

        /**
         * Footer buttons on the right. The footer under posts (its note names
         * PostFooterSplitNotesCountContent) asks Compose's Arrangement holder once for Start, the
         * getter whose static field the holder's initializer fills with the one class answering
         * [start]'s text, and keeps it. Right after, End is read from the same holder into a free
         * local, both go to [arrange], and its answer is cast back to the arrangement type. Each of
         * the footer's three weight$default calls (static, (scope, modifier, F, Z, I, Object) to
         * modifier, the modifier being the footer's second parameter) keeps its answer in a low
         * register. Right after, the plain modifier it was made from is copied into a free local,
         * both go to [width], and its answer is cast back to the modifier.
         */
        void footerLayout(Contract c) {
            String arrange = c.strings.get(0), width = c.strings.get(1);
            Method footer = footerControl(FOOTER_CONTROLS + "PostFooterSplitNotesCountContent");
            String startType = arrangementClass(c.strings.get(2)), endType = arrangementClass(c.strings.get(3));
            boolean found = footer != null && startType != null && endType != null;
            List<Instruction> was = found ? instructions(footer) : List.of();
            int call = -1;
            String endGetter = null, horizontal = null;
            if (found) {
                List<Integer> starts = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) {
                    MethodReference r = called(was.get(k));
                    if (was.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && r != null && r.getParameterTypes().isEmpty()
                            && startType.equals(arrangementMade(r.getDefiningClass(), r.getName(), r.getReturnType()))) starts.add(k);
                }
                call = starts.size() == 1 ? starts.get(0) : -1;
                if (call < 0) { fail("the footer asks for Arrangement.Start " + starts.size() + " times in " + footer); found = false; }
                else {
                    MethodReference start = called(was.get(call));
                    ClassDef holder = clean.classes.get(start.getDefiningClass());
                    List<String> ends = new ArrayList<>();
                    for (Method m : holder.getMethods()) if (!isStatic(m) && m.getParameterTypes().isEmpty()
                            && m.getReturnType().equals(start.getReturnType())
                            && endType.equals(arrangementMade(holder.getType(), m.getName(), m.getReturnType()))) ends.add(m.toString());
                    endGetter = ends.size() == 1 ? ends.get(0) : null;
                    horizontal = start.getReturnType();
                    if (endGetter == null) { fail("Arrangement.End has " + ends.size() + " getters beside Start in " + holder.getType()); found = false; }
                }
            }
            Method m = found ? actual(footer) : null;
            if (found) {
                Instruction moved = get(was, call + 1);
                int cleanAt = call + 2, holder = arguments(was.get(call)).get(0), start = moved == null ? -1 : firstRegister(moved);
                List<Integer> sites = calls(m, arrange, 1);
                List<Instruction> body = instructions(m);
                int at = sites.size() == 1 ? sites.get(0) : -1;
                Instruction read = get(body, at - 2), kept = get(body, at - 1), cast = get(body, at + 2);
                int scratch = kept instanceof OneRegisterInstruction ? firstRegister(kept) : -1;
                found = moved != null && moved.getOpcode() == Opcode.MOVE_RESULT_OBJECT && at >= 2
                        && callIs(read, Opcode.INVOKE_VIRTUAL, endGetter, holder) && movesTo(kept, scratch, Opcode.MOVE_RESULT_OBJECT)
                        && scratch >= 0 && scratch < parameter(m, -1) && scratch != start && scratch != holder && deadAt(footer, cleanAt, scratch)
                        && callIs(body.get(at), Opcode.INVOKE_STATIC, arrange, start, scratch)
                        && movesTo(get(body, at + 1), start, Opcode.MOVE_RESULT_OBJECT)
                        && movesTo(cast, start, Opcode.CHECK_CAST) && horizontal.equals(String.valueOf(reference(cast)));
                if (!found) fail("the footer doesn't hand its arrangement and End to " + arrange + " in " + m);
                else {
                    remove(m, at - 2, at + 3);
                    anchor(m, at - 2, cleanAt, arrange);
                    fallthroughOnly(footer, cleanAt, arrange);
                    vouch(m, at - 2, List.of(holder));
                    vouch(m, at, List.of(start, scratch));
                }
            }
            if (found) {
                String modifier = footer.getParameterTypes().size() < 2 ? "" : footer.getParameterTypes().get(1).toString();
                List<String> shape = List.of(modifier, "F", "Z", "I", "Ljava/lang/Object;");
                List<Integer> weights = new ArrayList<>();
                for (int k = 0; k < was.size(); k++) {
                    MethodReference r = called(was.get(k));
                    if (was.get(k).getOpcode() != Opcode.INVOKE_STATIC_RANGE || r == null || !r.getReturnType().equals(modifier)
                            || r.getParameterTypes().size() != 6) continue;
                    List<String> rest = new ArrayList<>();
                    for (CharSequence p : r.getParameterTypes().subList(1, 6)) rest.add(p.toString());
                    if (rest.equals(shape)) weights.add(k);
                }
                List<Integer> sites = calls(m, width, 3);
                List<Instruction> body = instructions(m);
                if (weights.size() != 3 || sites.size() != 3) {
                    fail("the footer gives " + weights.size() + " buttons a share of the row instead of 3 in " + footer);
                    found = false;
                }
                for (int n = 0; found && n < 3; n++) {
                    int weight = weights.get(n), cleanAt = weight + 2, at = sites.get(n);
                    Instruction kept = get(was, weight + 1), copy = get(body, at - 1), cast = get(body, at + 2);
                    int result = kept == null ? -1 : firstRegister(kept), plain = arguments(was.get(weight)).get(1);
                    int scratch = copy instanceof TwoRegisterInstruction t ? t.getRegisterA() : -1;
                    boolean shaped = movesTo(kept, result, Opcode.MOVE_RESULT_OBJECT) && result != plain
                            && copy != null && copy.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && ((TwoRegisterInstruction) copy).getRegisterB() == plain
                            && scratch >= 0 && scratch < parameter(m, -1) && scratch != result && deadAt(footer, cleanAt, scratch)
                            && callIs(body.get(at), Opcode.INVOKE_STATIC, width, result, scratch)
                            && movesTo(get(body, at + 1), result, Opcode.MOVE_RESULT_OBJECT)
                            && movesTo(cast, result, Opcode.CHECK_CAST) && modifier.equals(String.valueOf(reference(cast)));
                    if (!shaped) { fail("a footer button's share doesn't go to " + width + " with its plain modifier in " + m); found = false; }
                    else {
                        remove(m, at - 1, at + 3);
                        anchor(m, at - 1, cleanAt, width);
                        fallthroughOnly(footer, cleanAt, width);
                        vouch(m, at - 1, List.of(plain));
                        vouch(m, at, List.of(result, scratch));
                    }
                }
            }
            capability(c.callee, found);
        }

        /** The one class with a method holding [label], Compose's toString of an arrangement, or null after a failure. */
        String arrangementClass(String label) {
            Set<String> owners = new HashSet<>();
            for (Method m : clean.holding(label)) owners.add(m.getDefiningClass());
            if (owners.size() != 1) { fail(label + " is answered by " + owners.size() + " classes instead of one"); return null; }
            return owners.iterator().next();
        }

        /**
         * The class [holder]'s getter [name] answers an instance of: the getter reads one static field
         * and returns it, and the holder's static initializer puts a new instance of that class there.
         * Null for any other getter.
         */
        String arrangementMade(String holder, String name, String returnType) {
            ClassDef cd = clean.classes.get(holder);
            if (cd == null) return null;
            Method getter = null, init = null;
            for (Method k : cd.getMethods()) {
                if (k.getImplementation() == null) continue;
                if (k.getName().equals(name) && k.getParameterTypes().isEmpty() && k.getReturnType().equals(returnType)) getter = k;
                if (k.getName().equals("<clinit>")) init = k;
            }
            if (getter == null || init == null) return null;
            List<Instruction> steps = instructions(getter);
            if (steps.size() != 2 || steps.get(0).getOpcode() != Opcode.SGET_OBJECT || steps.get(1).getOpcode() != Opcode.RETURN_OBJECT) return null;
            String kept = String.valueOf(reference(steps.get(0)));
            Map<Integer, String> made = new HashMap<>();
            String answer = null;
            for (Instruction i : instructions(init)) {
                if (i.getOpcode() == Opcode.NEW_INSTANCE) made.put(firstRegister(i), String.valueOf(reference(i)));
                else if (i.getOpcode() == Opcode.SPUT_OBJECT && kept.equals(String.valueOf(reference(i)))) answer = made.get(firstRegister(i));
            }
            return answer;
        }

        /** The names Tumblr's avatar shape enum gives its constants, which SquareAvatars reads. */
        static final Set<String> AVATAR_SHAPE_NAMES = Set.of("UNKNOWN", "CIRCLE", "SQUARE");

        /**
         * Square avatars. Tumblr's avatar shape is the enum the rule's [backing] frame takes in its
         * one instance (shape, I)V, the enum whose initializer names exactly UNKNOWN, CIRCLE and
         * SQUARE. Two setters take a shape alone and store it in their own class's field of it right
         * before returning themselves: the avatar builder's, which answers an interface its class
         * implements, in a class one of whose methods reads that field beside the [corner] radius,
         * and the accessory layer's, which answers its own class, a class keeping a [drawee] view.
         * Each of the three hands its shape to [hook] first thing and casts the answer back into the
         * same parameter, so a circle can come back square.
         */
        void avatarShapes(Contract c) {
            String hook = c.strings.get(0), backing = c.strings.get(1), drawee = c.strings.get(2), corner = c.strings.get(3);
            ClassDef frame = clean.classes.get(backing);
            List<Method> backs = new ArrayList<>();
            if (frame != null) for (Method m : frame.getMethods()) {
                if (m.getImplementation() == null || isStatic(m) || m.getParameterTypes().size() != 2 || !m.getReturnType().equals("V")
                        || !m.getParameterTypes().get(1).toString().equals("I")) continue;
                if (avatarShape(m.getParameterTypes().get(0).toString())) backs.add(m);
            }
            Method back = unique(backs, "the avatar backing's shape method");
            String shape = back == null ? null : back.getParameterTypes().get(0).toString();
            List<Method> builders = new ArrayList<>(), layers = new ArrayList<>();
            if (shape != null) for (Method m : tumblrMethods()) {
                if (isStatic(m) || m.getParameterTypes().size() != 1 || !m.getParameterTypes().get(0).toString().equals(shape)) continue;
                ClassDef owner = clean.classes.get(m.getDefiningClass());
                String field = owner == null ? null : storedShape(owner, m, shape);
                if (field == null) continue;
                boolean keepsView = false;
                for (Field f : owner.getFields()) keepsView |= f.getType().equals(drawee);
                if (owner.getInterfaces().contains(m.getReturnType()) && readsBeside(owner, field, corner)) builders.add(m);
                else if (m.getReturnType().equals(owner.getType()) && keepsView) layers.add(m);
            }
            Method builder = shape == null ? null : unique(builders, "the avatar builder's shape setter");
            Method layer = shape == null ? null : unique(layers, "the avatar accessory layer's shape setter");
            boolean found = builder != null && layer != null;
            if (found) for (Method old : List.of(builder, layer, back)) found &= shapeFirst(old, hook, shape);
            capability(c.callee, found);
        }

        /** Whether [type] is an enum whose initializer names exactly {@link #AVATAR_SHAPE_NAMES}. */
        boolean avatarShape(String type) {
            ClassDef cd = clean.classes.get(type);
            if (cd == null || !"Ljava/lang/Enum;".equals(cd.getSuperclass())) return false;
            for (Method m : cd.getMethods()) {
                if (m.getName().equals("<clinit>")) return AVATAR_SHAPE_NAMES.equals(clean.texts.get(m.toString()));
            }
            return false;
        }

        /**
         * The name of [owner]'s own field of [shape] that [m], at most four steps long, stores its
         * one parameter in right before it returns itself, or null.
         */
        String storedShape(ClassDef owner, Method m, String shape) {
            List<Instruction> body = instructions(m);
            int n = body.size(), self = parameter(m, -1), value = parameter(m, 0);
            if (n < 2 || n > 4) return null;
            Instruction store = body.get(n - 2);
            FieldReference kept = field(store);
            if (store.getOpcode() != Opcode.IPUT_OBJECT || kept == null || !kept.getDefiningClass().equals(owner.getType())
                    || !kept.getType().equals(shape) || ((TwoRegisterInstruction) store).getRegisterA() != value
                    || ((TwoRegisterInstruction) store).getRegisterB() != self || !movesTo(body.get(n - 1), self, Opcode.RETURN_OBJECT)) return null;
            return kept.getName();
        }

        /** Whether a method of [owner] reads its own field [name] and an R$dimen field named [corner]. */
        boolean readsBeside(ClassDef owner, String name, String corner) {
            for (Method m : owner.getMethods()) {
                boolean reads = false, radius = false;
                for (Instruction i : instructions(m)) {
                    FieldReference f = field(i);
                    if (f == null) continue;
                    reads |= i.getOpcode() == Opcode.IGET_OBJECT && f.getDefiningClass().equals(owner.getType()) && f.getName().equals(name);
                    radius |= i.getOpcode() == Opcode.SGET && f.getName().equals(corner) && f.getDefiningClass().endsWith("R$dimen;");
                }
                if (reads && radius) return true;
            }
            return false;
        }

        /** [hook] handed [old]'s first parameter, a [shape], first thing, its answer cast back into that parameter. */
        boolean shapeFirst(Method old, String hook, String shape) {
            int given = parameter(old, 0);
            if (given > 15) { fail(hook + " can't take the shape in v" + given + " of " + old); return false; }
            Method m = actual(old);
            if (!hookAt(old, m, 0, hook, List.of(given), given, List.of())) return false;
            int at = callSites(instructions(m), hook).get(0);
            Instruction cast = get(instructions(m), at + 2);
            if (at != 0 || !movesTo(cast, given, Opcode.CHECK_CAST) || !shape.equals(String.valueOf(reference(cast)))) {
                fail(hook + "'s answer isn't cast back to " + shape + " first thing in " + m);
                return false;
            }
            remove(m, at + 2, at + 3);
            return true;
        }

        /**
         * Show tags on filtered posts. The binder of a filtered post's cover is the one Tumblr method
         * taking (item, [holder], List, I) that fills a [card] with (List, Z). First thing, it reads
         * the item's post (p1's no-argument Timelineable getter, cast), that post's matched tags and
         * its tags line (no-argument List and String getters of the cast type, the String one built
         * from " #") into two locals, hands both to [line], and hands its answer with the holder's
         * card (p2's no-argument getter of a [card]) to [show]. A clean target without that binder
         * has nothing to hook and its capability stays off.
         */
        void filteredCoverTags(Contract c) {
            String line = c.strings.get(0), show = c.strings.get(1), holder = c.strings.get(2), card = c.strings.get(3);
            List<Method> binds = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                if (isStatic(m) || !m.getReturnType().equals("V") || m.getParameterTypes().size() != 4
                        || !holder.equals(m.getParameterTypes().get(1).toString())) continue;
                boolean fills = false;
                for (Instruction i : instructions(m)) {
                    MethodReference r = called(i);
                    fills |= r != null && r.getDefiningClass().equals(card) && descriptor(r).equals("(Ljava/util/List;Z)V");
                }
                if (fills) binds.add(m);
            }
            Method bind = unique(binds, "the binder that fills a filtered post's cover");
            if (bind == null) { capability(c.callee, false); return; }
            Method m = actual(bind);
            List<Integer> lines = calls(m, line, 1), shows = calls(m, show, 1);
            boolean found = false;
            if (m != null && lines.size() == 1 && shows.size() == 1 && lines.get(0) == 7 && shows.get(0) == 11) {
                List<Instruction> body = instructions(m);
                int item = parameter(bind, 0), held = parameter(bind, 1), locals = parameter(bind, -1);
                Instruction read = body.get(0), cast = body.get(2), listed = body.get(3), joined = body.get(5), took = body.get(9);
                MethodReference post = called(read), tags = called(listed), all = called(joined), cardOf = called(took);
                int a = firstRegister(body.get(4)), b = firstRegister(body.get(1));
                String type = String.valueOf(reference(cast));
                Method allMethod = all == null ? null : clean.methods.get(all.toString());
                boolean joinsTags = false;
                if (allMethod != null && allMethod.getImplementation() != null)
                    for (Instruction i : instructions(allMethod)) joinsTags |= i.getOpcode() == Opcode.CONST_STRING && " #".equals(String.valueOf(reference(i)));
                found = a != b && a >= 0 && b >= 0 && a < locals && b < locals && a < 16 && b < 16
                        && read.getOpcode() == Opcode.INVOKE_VIRTUAL && post != null && arguments(read).equals(List.of(item))
                        && post.getParameterTypes().isEmpty() && post.getReturnType().equals("Lcom/tumblr/rumblr/model/Timelineable;")
                        && movesTo(body.get(1), b, Opcode.MOVE_RESULT_OBJECT) && movesTo(cast, b, Opcode.CHECK_CAST)
                        && listed.getOpcode() == Opcode.INVOKE_VIRTUAL && tags != null && arguments(listed).equals(List.of(b))
                        && tags.getDefiningClass().equals(type) && descriptor(tags).equals("()Ljava/util/List;")
                        && movesTo(body.get(4), a, Opcode.MOVE_RESULT_OBJECT)
                        && joined.getOpcode() == Opcode.INVOKE_VIRTUAL && all != null && arguments(joined).equals(List.of(b))
                        && all.getDefiningClass().equals(type) && descriptor(all).equals("()Ljava/lang/String;") && joinsTags
                        && movesTo(body.get(6), b, Opcode.MOVE_RESULT_OBJECT)
                        && callIs(body.get(7), Opcode.INVOKE_STATIC, line, a, b)
                        && movesTo(body.get(8), a, Opcode.MOVE_RESULT_OBJECT)
                        && took.getOpcode() == Opcode.INVOKE_VIRTUAL && cardOf != null && arguments(took).equals(List.of(held))
                        && cardOf.getDefiningClass().equals(holder) && descriptor(cardOf).equals("()" + card)
                        && movesTo(body.get(10), b, Opcode.MOVE_RESULT_OBJECT)
                        && callIs(body.get(11), Opcode.INVOKE_STATIC, show, b, a);
                if (!found) fail("the cover hook doesn't read the post's matched tags and tags line into two locals and hand the list"
                        + " and the card over first thing in " + m);
                else {
                    remove(m, 0, 12);
                    vouch(m, 7, List.of(a, b));
                    vouch(m, 11, List.of(b, a));
                }
            } else if (m != null) {
                fail("the cover hook isn't put in first thing in " + m);
            }
            capability(c.callee, found);
        }

        /**
         * The field of [owner] that [body] keeps the view [id] names in: looked up with findViewById
         * right after the id is read, cast or not, and stored before its register holds anything
         * else. Null when the body reads the id other than once or doesn't keep the view so.
         */
        static FieldReference keptView(String owner, List<Instruction> body, String id) {
            int read = -1, reads = 0;
            for (int k = 0; k < body.size(); k++) {
                if (body.get(k).getOpcode() == Opcode.SGET && names(field(body.get(k)), VIEW_IDS + "->" + id)) {
                    read = k;
                    reads++;
                }
            }
            if (reads != 1) return null;
            MethodReference find = called(get(body, read + 1));
            Instruction found = get(body, read + 2);
            if (find == null || !find.getName().equals("findViewById") || found == null || found.getOpcode() != Opcode.MOVE_RESULT_OBJECT) return null;
            int view = firstRegister(found);
            for (int k = read + 3; k < body.size(); k++) {
                Instruction i = body.get(k);
                if (i.getOpcode() == Opcode.IPUT_OBJECT && firstRegister(i) == view) {
                    FieldReference kept = field(i);
                    return kept != null && kept.getDefiningClass().equals(owner) ? kept : null;
                }
                if (i.getOpcode() != Opcode.CHECK_CAST && writes(i, view)) return null;
            }
            return null;
        }

        /**
         * Open replies without the keyboard. The one class whose static initializer makes the name
         * ending in the rule's text keeps it in a field of its own, and the one place in that class
         * that reads the field, then one of the class's own booleans, and passes the two together
         * is where a notes screen is told to start in its reply box. [hook] is asked there once,
         * right before the two are passed, with that boolean, and its answer is moved back over it.
         * A clean target with no such class has nothing to hook and its capability stays off.
         */
        void replyKeyboard(Contract c) {
            String hook = c.strings.get(0), ending = c.strings.get(1);
            List<Method> makers = new ArrayList<>();
            for (Method m : tumblrMethods()) if (m.getName().equals("<clinit>") && clean.texts.getOrDefault(m.toString(), Set.of()).contains(ending)) makers.add(m);
            boolean found = false;
            if (makers.size() > 1) fail(hook + ": " + makers.size() + " classes make the reply box's argument name, expected 1");
            else if (makers.size() == 1) {
                List<Instruction> start = instructions(makers.get(0));
                String owner = makers.get(0).getDefiningClass();
                int named = firstIndex(start, 0, i -> reference(i) instanceof StringReference text && text.getString().equals(ending));
                int stored = firstIndex(start, named + 1, i -> reference(i) instanceof StringReference || i.getOpcode() == Opcode.SPUT_OBJECT);
                FieldReference key = stored < 0 || start.get(stored).getOpcode() != Opcode.SPUT_OBJECT ? null : field(start.get(stored));
                List<Method> builders = new ArrayList<>();
                List<Integer> reads = new ArrayList<>();
                if (key != null && key.getDefiningClass().equals(owner) && key.getType().equals(STRING_TYPE)) for (Method m : clean.classes.get(owner).getMethods()) {
                    List<Instruction> body = instructions(m);
                    for (int k = 0; k + 2 < body.size(); k++) {
                        Instruction name = body.get(k), flag = body.get(k + 1), put = body.get(k + 2);
                        if (name.getOpcode() != Opcode.SGET_OBJECT || !names(field(name), owner + "->" + key.getName())) continue;
                        if (flag.getOpcode() != Opcode.IGET_BOOLEAN || !field(flag).getDefiningClass().equals(owner)) continue;
                        MethodReference call = called(put);
                        List<Integer> passed = call == null ? List.of() : arguments(put);
                        if (call == null || !types(call).equals(List.of(STRING_TYPE, "Z")) || passed.size() != 3
                                || passed.get(1) != firstRegister(name) || passed.get(2) != firstRegister(flag)) continue;
                        builders.add(m);
                        reads.add(k);
                    }
                }
                if (builders.size() != 1) fail(hook + ": " + builders.size() + " places pass the reply box flag to a notes screen, expected 1");
                else {
                    Method old = builders.get(0);
                    int flag = firstRegister(instructions(old).get(reads.get(0) + 1));
                    found = hookAt(old, actual(old), reads.get(0) + 2, hook, List.of(flag), flag, List.of(flag));
                }
            }
            capability(c.callee, found);
        }

        static boolean themeOfWrapper(Instruction i) {
            return i.getOpcode() == Opcode.INVOKE_VIRTUAL && isCall(i, "Landroid/view/ContextThemeWrapper;", "getTheme", "()Landroid/content/res/Resources$Theme;");
        }

        static final String DESIGN_THEME_NOTE = "com.tumblr.compose.ds.DsTheme (";
        static final long DARK_PAGE_GRAY = 0xFF0D0D0DL, DARK_PANEL_GRAY = 0xFF1A1A1AL;

        /**
         * The Dark palette's design colors handing each of their two surface grays to its hook right
         * after reading it, the answer moved back over the gray: [pageHook] for the gray behind a
         * screen, [panelHook] for the lighter one. The places are found in the clean target the way
         * the patch finds them, never from the hooks. The patch leaves a build that keeps its design
         * colors some other way as it was, so there both hooks go uncalled, and a call to either
         * anywhere else is refused as misrouted.
         */
        void designColors(String pageHook, String panelHook, String footerHook) {
            List<Method> themes = new ArrayList<>();
            for (Method m : tumblrMethods()) if (clean.texts.get(m.toString()).stream().anyMatch(t -> t.startsWith(DESIGN_THEME_NOTE))) themes.add(m);
            MethodReference holder = themes.size() == 1 ? nightColors(themes.get(0)) : null;
            Method old = holder == null ? null : clean.methods.get(holder.getDefiningClass() + "-><clinit>()V");
            if (old == null || old.getImplementation() == null || clean.duplicates.contains(old.getDefiningClass())
                    || old.getImplementation().getTryBlocks().iterator().hasNext()) return;
            List<Instruction> was = instructions(old);
            if (was.stream().anyMatch(i -> i instanceof OffsetInstruction)) return;
            Map<String, Long> grays = new HashMap<>();
            List<Integer> places = new ArrayList<>(), registers = new ArrayList<>();
            List<String> hooks = new ArrayList<>();
            for (int at = 0; at + 1 < was.size(); at++) {
                MethodReference getter = colorGetter(was.get(at));
                if (getter == null || was.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_WIDE) continue;
                Long gray = grays.computeIfAbsent(getter.toString(), key -> fixedColor(getter));
                String hook = gray == null ? null : gray == DARK_PAGE_GRAY ? pageHook : gray == DARK_PANEL_GRAY ? panelHook : null;
                if (hook == null) continue;
                places.add(at + 2);
                registers.add(firstRegister(was.get(at + 1)));
                hooks.add(hook);
            }
            if (!hooks.contains(pageHook) || !hooks.contains(panelHook)) return;
            Method m = actual(old);
            if (m == null) return;
            List<Instruction> body = instructions(m);
            for (String hook : List.of(pageHook, panelHook)) {
                List<Integer> wanted = new ArrayList<>();
                for (int k = 0; k < hooks.size(); k++) if (hooks.get(k).equals(hook)) wanted.add(k);
                List<Integer> sites = calls(m, hook, wanted.size());
                if (sites.size() != wanted.size()) continue;
                for (int k = 0; k < sites.size(); k++) {
                    int at = sites.get(k), register = registers.get(wanted.get(k));
                    // A long takes its register and the next, and its answer goes back into the same two.
                    if (!arguments(body.get(at)).equals(List.of(register, register + 1)) || !movesTo(get(body, at + 1), register, Opcode.MOVE_RESULT_WIDE)) {
                        fail(hook + " doesn't take a design gray and put its answer back where the gray was in " + m);
                        continue;
                    }
                    remove(m, at, at + 2);
                    anchor(m, at, places.get(wanted.get(k)), hook);
                    vouch(m, at, List.of(register, register + 1));
                }
            }
            panelBackground(POST_FOOTER_NOTE, footerHook, "the post footer");
            panelBackground(AUTHOR_ACTIONS_NOTE, footerHook, "the author actions row");
        }

        static final String POST_FOOTER_NOTE = "com.tumblr.ui.widget.splitnotescount.composable.PostFooterSplitNotesCountContent (";
        static final String AUTHOR_ACTIONS_NOTE = "com.tumblr.ui.widget.authoractions.composable.AuthorActionsBarContent (";

        /**
         * The function carrying [note] (the footer under a post, or the row under your own posts)
         * handing the color it paints itself with to [hook] right after reading it, the answer moved
         * back over the color before the background modifier takes it. The place is found in the clean
         * target the way the patch finds it: the one color read kept and handed to a static (modifier,
         * long, shape) call or its defaults variant, with only constants that leave the color alone
         * between them. Only checked once the design colors are, as the patch only adds it then, and a
         * build without that one read keeps the function as it was.
         */
        void panelBackground(String note, String hook, String what) {
            List<Method> panels = new ArrayList<>();
            for (Method m : tumblrMethods()) if (clean.texts.get(m.toString()).stream().anyMatch(t -> t.startsWith(note))) panels.add(m);
            if (panels.size() != 1 || clean.duplicates.contains(panels.get(0).getDefiningClass())) return;
            List<Instruction> was = instructions(panels.get(0));
            List<Integer> places = new ArrayList<>(), registers = new ArrayList<>();
            for (int at = 0; at + 2 < was.size(); at++) {
                if (colorGetter(was.get(at)) == null || was.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_WIDE) continue;
                int register = firstRegister(was.get(at + 1));
                int call = at + 2;
                while (call < was.size() && (was.get(call).getOpcode() == Opcode.CONST_4 || was.get(call).getOpcode() == Opcode.CONST_16)) {
                    int set = firstRegister(was.get(call));
                    if (set == register || set == register + 1) break;
                    call++;
                }
                if (call >= was.size() || !paintsBackground(was.get(call), register)) continue;
                places.add(at + 2);
                registers.add(register);
            }
            if (places.size() != 1) return;
            Method m = actual(panels.get(0));
            List<Integer> sites = calls(m, hook, 1);
            if (sites.size() != 1) return;
            int at = sites.get(0), register = registers.get(0);
            List<Instruction> body = instructions(m);
            if (!arguments(body.get(at)).equals(List.of(register, register + 1)) || !movesTo(get(body, at + 1), register, Opcode.MOVE_RESULT_WIDE)) {
                fail(hook + " doesn't take " + what + "'s color and put its answer back where it was in " + m);
                return;
            }
            remove(m, at, at + 2);
            anchor(m, at, places.get(0), hook);
            vouch(m, at, List.of(register, register + 1));
        }

        /**
         * A static (modifier, long, shape) call answering the modifier's type, or its defaults variant
         * (modifier, long, shape, int, Object), taking the long in [register] and the next.
         */
        static boolean paintsBackground(Instruction i, int register) {
            MethodReference call = i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE ? called(i) : null;
            if (call == null) return false;
            List<String> types = call.getParameterTypes().stream().map(Object::toString).toList();
            if (types.size() < 3 || !types.get(1).equals("J") || !types.get(0).startsWith("L") || !types.get(2).startsWith("L")
                    || !call.getReturnType().equals(types.get(0))) return false;
            if (types.size() != 3 && !types.subList(3, types.size()).equals(List.of("I", "Ljava/lang/Object;"))) return false;
            List<Integer> handed = arguments(i);
            return handed.size() == types.size() + 1 && handed.get(1) == register && handed.get(2) == register + 1;
        }

        /**
         * The holder the design system's theme takes its colors from in night mode: the one static call
         * without arguments that follows a night mode question and its `if-eqz`, answering a type the
         * theme function also takes as a parameter. Null unless there's exactly one.
         */
        static MethodReference nightColors(Method theme) {
            List<Instruction> body = instructions(theme);
            Set<String> taken = new HashSet<>();
            for (CharSequence type : theme.getParameterTypes()) if (type.toString().startsWith("L")) taken.add(type.toString());
            List<MethodReference> found = new ArrayList<>();
            for (int at = 0; at + 4 < body.size(); at++) {
                MethodReference asked = body.get(at).getOpcode() == Opcode.INVOKE_STATIC ? called(body.get(at)) : null;
                if (asked == null || !descriptor(asked).equals("(Landroid/content/res/Configuration;)Z")) continue;
                Instruction answer = body.get(at + 1), test = body.get(at + 2);
                MethodReference night = body.get(at + 3).getOpcode() == Opcode.INVOKE_STATIC ? called(body.get(at + 3)) : null;
                if (answer.getOpcode() == Opcode.MOVE_RESULT && test.getOpcode() == Opcode.IF_EQZ && firstRegister(answer) == firstRegister(test)
                        && night != null && night.getParameterTypes().isEmpty() && taken.contains(night.getReturnType())
                        && body.get(at + 4).getOpcode() == Opcode.MOVE_RESULT_OBJECT) found.add(night);
            }
            return found.size() == 1 ? found.get(0) : null;
        }

        /** The getter of a long, without arguments, that [i] calls on an object, or null for anything else. */
        static MethodReference colorGetter(Instruction i) {
            if (i.getOpcode() != Opcode.INVOKE_VIRTUAL && i.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE) return null;
            MethodReference getter = called(i);
            return getter != null && arguments(i).size() == 1 && getter.getParameterTypes().isEmpty() && getter.getReturnType().equals("J") ? getter : null;
        }

        /**
         * The fixed color [getter] hands out, as its class wrote it: the getter only returns a static
         * long of its class, which the class's initializer fills once from a `const-wide` passed
         * through a static `(J)J` call. Null for a getter of any other shape.
         */
        Long fixedColor(MethodReference getter) {
            String owner = getter.getDefiningClass();
            Method reader = clean.methods.get(getter.toString()), start = clean.methods.get(owner + "-><clinit>()V");
            if (reader == null || start == null || reader.getImplementation() == null || start.getImplementation() == null
                    || clean.duplicates.contains(owner)) return null;
            List<Instruction> read = instructions(reader), filled = instructions(start);
            FieldReference kept = read.size() == 2 && read.get(0).getOpcode() == Opcode.SGET_WIDE && read.get(1).getOpcode() == Opcode.RETURN_WIDE
                    ? field(read.get(0)) : null;
            if (kept == null || !kept.getDefiningClass().equals(owner)) return null;
            List<Integer> stored = new ArrayList<>();
            for (int at = 0; at < filled.size(); at++) {
                FieldReference f = field(filled.get(at));
                if (filled.get(at).getOpcode() == Opcode.SPUT_WIDE && f != null && f.getDefiningClass().equals(owner) && f.getName().equals(kept.getName())) stored.add(at);
            }
            if (stored.size() != 1 || stored.get(0) < 3) return null;
            int at = stored.get(0);
            MethodReference made = filled.get(at - 2).getOpcode() == Opcode.INVOKE_STATIC ? called(filled.get(at - 2)) : null;
            if (!(filled.get(at - 3) instanceof WideLiteralInstruction written) || !written.getOpcode().name.startsWith("const-wide")
                    || made == null || !descriptor(made).equals("(J)J") || filled.get(at - 1).getOpcode() != Opcode.MOVE_RESULT_WIDE) return null;
            return written.getWideLiteral();
        }

        /**
         * The Premium diamond's drawer asking first with its two views, every TumblrMart button handed
         * over right after its visibility is set, and the two rooms by Explore's search bar right
         * after they're stored.
         */
        void storeButtons(Contract c) {
            List<Method> drawers = new ArrayList<>();
            for (Method m : clean.holding(c.strings.get(4))) {
                List<String> types = m.getParameterTypes().stream().map(Object::toString).toList();
                if (!isStatic(m) && m.getReturnType().equals("V") && types.size() >= 2 && types.get(0).equals("Landroid/widget/ImageView;")
                        && types.get(1).equals("Landroid/widget/ImageView;")) drawers.add(m);
            }
            Method old = unique(drawers, "the method that draws the Premium diamond");
            boolean found = old != null && guardFirst(old, c.strings.get(0), List.of(parameter(old, 0), parameter(old, 1)), 1, RETURN_NOTHING);
            String hook = c.strings.get(1);
            int buttons = 0;
            for (Method was : tumblrMethods()) {
                List<Instruction> body = instructions(was);
                List<Integer> places = new ArrayList<>(), registers = new ArrayList<>();
                for (int id = 0; id < body.size(); id++) {
                    FieldReference f = field(body.get(id));
                    if (body.get(id).getOpcode() != Opcode.SGET || f == null || !f.getDefiningClass().equals(VIEW_IDS) || !TUMBLRMART_IDS.contains(f.getName())) continue;
                    Instruction result = get(body, id + 2);
                    MethodReference find = called(get(body, id + 1));
                    int button = result == null ? -1 : firstRegister(result);
                    int shown = find == null || !find.getName().equals("findViewById") || result == null || result.getOpcode() != Opcode.MOVE_RESULT_OBJECT ? -1
                            : firstIndex(body, id + 3, i -> (i.getOpcode() == Opcode.INVOKE_VIRTUAL || i.getOpcode() == Opcode.INVOKE_VIRTUAL_RANGE)
                                    && called(i).getName().equals("setVisibility") && descriptor(called(i)).equals("(I)V") && arguments(i).get(0) == button);
                    if (shown < 0 || writtenBetween(body, id + 3, shown, button)) { fail(was + " doesn't look a TumblrMart button up and set its visibility"); found = false; continue; }
                    places.add(shown + 1);
                    registers.add(button);
                }
                if (places.isEmpty()) continue;
                buttons += places.size();
                Method m = actual(was);
                List<Integer> sites = calls(m, hook, places.size());
                if (m == null || sites.size() != places.size()) { found = false; continue; }
                List<Instruction> patchedBody = instructions(m);
                for (int k = 0; k < places.size(); k++) {
                    int at = sites.get(k);
                    if (!arguments(patchedBody.get(at)).equals(List.of(registers.get(k)))) { fail(hook + " isn't handed the TumblrMart button in " + m); found = false; continue; }
                    remove(m, at, at + 1);
                    anchor(m, at, places.get(k), hook);
                    fallthroughOnly(was, places.get(k), hook);
                    vouch(m, at, List.of(registers.get(k)));
                }
            }
            if (buttons == 0) { fail("nothing in Tumblr looks up a TumblrMart button"); found = false; }
            List<Method> headers = new ArrayList<>();
            for (Method m : tumblrMethods()) if (instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && names(field(i), VIEW_IDS + "->search_bar"))) headers.add(m);
            Method header = unique(headers, "Explore's header, which looks its search bar up");
            if (header == null) found = false;
            else for (int k = 0; k < 2; k++) found &= searchBarRoom(header, k == 0 ? "APP_TOP_NAVIGATION_UPDATE" : "ENABLE_TUMBLR_PREMIUM", c.strings.get(2 + k));
            capability(c.callee, found);
        }

        /** The room [flag] gives by Explore's search bar, through [hook] right after it's stored, before it's added into the bar's margin. */
        boolean searchBarRoom(Method old, String flag, String hook) {
            List<Instruction> was = instructions(old);
            List<Integer> reads = new ArrayList<>();
            for (int at = 0; at < was.size(); at++) {
                FieldReference f = field(was.get(at));
                if (was.get(at).getOpcode() == Opcode.SGET_OBJECT && f.getName().equals(flag) && f.getType().equals(f.getDefiningClass())) reads.add(at);
            }
            int stored = reads.size() != 1 ? -1 : firstIndex(was, reads.get(0) + 1, i -> i.getOpcode() == Opcode.IPUT && field(i).getDefiningClass().equals(old.getDefiningClass()));
            boolean sized = stored >= 0 && was.subList(reads.get(0) + 1, stored).stream().anyMatch(i -> field(i) != null && field(i).getName().equals("top_navigation_icon_size"));
            int room = stored < 0 ? -1 : firstRegister(was.get(stored)), at = stored + 1;
            int used = room < 0 ? -1 : firstIndex(was, at, i -> namesRegister(i, room));
            boolean adds = used >= 0 && (was.get(used).getOpcode() == Opcode.ADD_INT_2ADDR || was.get(used).getOpcode() == Opcode.ADD_INT);
            // 47.5.0.107 parks the diamond's room in a high register (move/from16) before it adds it in.
            Opcode copy = used < 0 ? null : was.get(used).getOpcode();
            if (!adds && (copy == Opcode.MOVE || copy == Opcode.MOVE_FROM16 || copy == Opcode.MOVE_16)
                    && ((TwoRegisterInstruction) was.get(used)).getRegisterB() == room) {
                int parked = ((TwoRegisterInstruction) was.get(used)).getRegisterA();
                adds = firstIndex(was, used + 1, i -> (i.getOpcode() == Opcode.ADD_INT_2ADDR || i.getOpcode() == Opcode.ADD_INT)
                        && namesRegister(i, parked)) >= 0;
            }
            if (!sized || !adds) {
                fail(old + " doesn't size, store and add up the room " + flag + " gives");
                return false;
            }
            return hookAt(old, actual(old), at, hook, List.of(room), room, List.of(room));
        }

        /** Where one Blaze answer is checked in the clean [old]: in front of instruction [at], on [register]. */
        record BlazeSite(Method old, int at, int register) {}

        /**
         * Hide Blaze prompts' Blaze buttons on posts, all four or none: the own-post row's show-Blaze
         * getter, the can-Blaze getter every post menu asks before its Blaze item, the share sheet's
         * can_blaze test and the list of a community post's menu items. Like the patch, a clean
         * target missing any of the four leaves them all alone, with the capability off.
         */
        void blazeButtons(Contract c) {
            List<BlazeSite> sites = new ArrayList<>();
            sites.add(ownPostFlame(c.strings.get(4)));
            sites.add(postMenuBlaze(c.strings.get(5)));
            sites.add(shareSheetBlaze(c.strings.get(6)));
            sites.add(communityPromote(c.strings.get(7)));
            if (sites.contains(null)) { capability(c.callee, false); return; }
            boolean found = true;
            for (int k = 0; k < sites.size(); k++) {
                BlazeSite site = sites.get(k);
                List<Integer> held = List.of(site.register());
                found &= hookAt(site.old(), actual(site.old()), site.at(), c.strings.get(k), held, site.register(), held);
            }
            capability(c.callee, found);
        }

        /**
         * The getter of the flag the row state's printout shows after ", showBlaze=", in front of its
         * return. The printout is the one method loading ", showBlaze=" and a string that starts with
         * [printout], the data class's name, whatever field Tumblr prints first.
         */
        BlazeSite ownPostFlame(String printout) {
            List<Method> printers = new ArrayList<>();
            for (Method m : clean.holding(", showBlaze=")) {
                if (clean.texts.get(m.toString()).stream().anyMatch(s -> s.startsWith(printout))) printers.add(m);
            }
            if (printers.size() != 1) return null;
            Method printer = printers.get(0);
            List<Instruction> body = instructions(printer);
            int label = firstIndex(body, 0, i -> i.getOpcode() == Opcode.CONST_STRING
                    && reference(i) instanceof StringReference s && s.getString().equals(", showBlaze="));
            Instruction append = get(body, label + 2);
            MethodReference appended = called(append);
            int flag = label >= 0 && appended != null && appended.getDefiningClass().equals("Ljava/lang/StringBuilder;")
                    && appended.getName().equals("append") && descriptor(appended).equals("(Z)Ljava/lang/StringBuilder;") ? arguments(append).get(1) : -1;
            int read = -1;
            for (int k = label - 1; flag >= 0 && k >= 0 && read < 0; k--) if (writes(body.get(k), flag)) read = k;
            FieldReference f = read < 0 ? null : field(body.get(read));
            if (f == null || body.get(read).getOpcode() != Opcode.IGET_BOOLEAN || !f.getDefiningClass().equals(printer.getDefiningClass())
                    || writtenBetween(body, label, label + 2, flag)) return null;
            List<Method> getters = new ArrayList<>();
            for (Method m : clean.classes.get(printer.getDefiningClass()).getMethods()) if (readsAndReturns(m, f)) getters.add(m);
            return getters.size() == 1 ? getterSite(getters.get(0)) : null;
        }

        /** The one getter every post menu asks right before it reads the Blaze item's label [label], in front of its return. */
        BlazeSite postMenuBlaze(String label) {
            Set<String> asked = new TreeSet<>();
            for (Method m : tumblrMethods()) {
                List<Instruction> body = instructions(m);
                for (int at = 3; at < body.size(); at++) {
                    if (body.get(at).getOpcode() != Opcode.SGET || !names(field(body.get(at)), label)) continue;
                    Instruction ask = body.get(at - 3), answer = body.get(at - 2), test = body.get(at - 1);
                    MethodReference getter = called(ask);
                    if (getter != null && ask.getOpcode() == Opcode.INVOKE_VIRTUAL && descriptor(getter).equals("()Z")
                            && answer.getOpcode() == Opcode.MOVE_RESULT && test.getOpcode() == Opcode.IF_EQZ
                            && firstRegister(answer) == firstRegister(test)) asked.add(getter.toString());
                }
            }
            Method old = asked.size() == 1 ? clean.methods.get(asked.iterator().next()) : null;
            return old != null && readsAndReturns(old, null) ? getterSite(old) : null;
        }

        /** The share sheet's test of its [key] argument, right before it. */
        BlazeSite shareSheetBlaze(String key) {
            List<BlazeSite> sites = new ArrayList<>();
            for (Method m : clean.holding(key)) {
                List<Instruction> body = instructions(m);
                for (int k = 0; k < body.size(); k++) {
                    if (body.get(k).getOpcode() != Opcode.CONST_STRING || !(reference(body.get(k)) instanceof StringReference s) || !s.getString().equals(key)) continue;
                    int read = firstIndex(body, k + 1, i -> called(i) != null && called(i).getName().equals("getBoolean"));
                    Instruction answer = get(body, read + 1), test = get(body, read + 2);
                    if (read < 0 || read > k + 2 || !descriptor(called(body.get(read))).equals("(Ljava/lang/String;Z)Z")
                            || arguments(body.get(read)).get(1) != firstRegister(body.get(k)) || answer == null || answer.getOpcode() != Opcode.MOVE_RESULT
                            || test == null || test.getOpcode() != Opcode.IF_EQZ || firstRegister(answer) != firstRegister(test)) continue;
                    sites.add(new BlazeSite(m, read + 2, firstRegister(test)));
                }
            }
            return sites.size() == 1 ? sites.get(0) : null;
        }

        /** The list of a community post's menu items, right after the menu's model hands it over. */
        BlazeSite communityPromote(String promote) {
            String item = "Lcom/tumblr/rumblr/communities/PostOverflowMenuItem;";
            ClassDef promoteItem = clean.classes.get(promote);
            if (promoteItem == null || !item.equals(promoteItem.getSuperclass())) return null;
            List<BlazeSite> sites = new ArrayList<>();
            for (Method m : tumblrMethods()) {
                List<Instruction> body = instructions(m);
                if (body.stream().noneMatch(i -> i.getOpcode() == Opcode.CHECK_CAST && reference(i) instanceof TypeReference t && t.getType().equals(item))) continue;
                for (int k = 0; k + 1 < body.size(); k++) {
                    MethodReference r = called(body.get(k));
                    if (r != null && body.get(k).getOpcode() == Opcode.INVOKE_INTERFACE
                            && descriptor(r).equals("(Lcom/tumblr/rumblr/communities/CommunityPostInfo;)Ljava/util/List;")
                            && body.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT) sites.add(new BlazeSite(m, k + 2, firstRegister(body.get(k + 1))));
                }
            }
            return sites.size() == 1 ? sites.get(0) : null;
        }

        /** In front of [old]'s return, on the flag it read. */
        BlazeSite getterSite(Method old) {
            return new BlazeSite(old, 1, firstRegister(instructions(old).get(0)));
        }

        /**
         * Whether [m] is an instance getter with no arguments that reads a boolean field of its own
         * class ([f]'s, or any when null) from `this` and returns it, and nothing else.
         */
        static boolean readsAndReturns(Method m, FieldReference f) {
            if (isStatic(m) || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals("Z") || m.getImplementation() == null) return false;
            List<Instruction> body = instructions(m);
            if (body.size() != 2 || body.get(0).getOpcode() != Opcode.IGET_BOOLEAN || body.get(1).getOpcode() != Opcode.RETURN) return false;
            FieldReference read = field(body.get(0));
            return read != null && read.getDefiningClass().equals(m.getDefiningClass()) && read.getType().equals("Z")
                    && (f == null || read.getName().equals(f.getName()))
                    && ((TwoRegisterInstruction) body.get(0)).getRegisterB() == m.getImplementation().getRegisterCount() - 1
                    && firstRegister(body.get(0)) == firstRegister(body.get(1));
        }

        List<String> normalized(Method m, FeatureEdits e) {
            return normalizedBody(m, e, this::fail);
        }

        void run(List<Contract> rules) {
            ClassDef status = patched.classes.get(STATUS);
            if (status == null || !AccessFlags.PUBLIC.isSet(status.getAccessFlags())) fail("compiled SettingsStatus class is absent or inaccessible");
            Set<String> names = new HashSet<>();
            names.add("HushTumblr settings");
            // The patcher reports unnamed dependencies using their two concrete patch kinds.
            names.add("BytecodePatch");
            names.add("ResourcePatch");
            Set<String> families = new HashSet<>();
            for (Contract c : rules) if (c.kind.equals("family")) {
                if (!names.add(c.target) || flags.containsKey(c.callee)) { fail("duplicate family " + c.target); continue; }
                families.add(c.callee);
                readFlag(c.callee);
                for (String cap : c.strings.get(0).split(",")) {
                    if (cap.isEmpty()) continue;
                    if (owners.putIfAbsent(cap, c.callee) != null) fail("duplicate capability " + cap);
                    readFlag(cap);
                    if (!flag(c.callee) && flag(cap)) fail(cap + " is installed without " + c.callee);
                }
                if (selected != null && flag(c.callee) != selected.contains(c.target))
                    fail(c.target + " installed flag disagrees with selected patches");
            }
            if (selected != null) for (String name : selected) if (!names.contains(name)) fail("unknown selected patch " + name);
            if (status != null) for (Method m : status.getMethods()) if (descriptor(m).equals("()Z") && !flags.containsKey(m.getName()))
                fail("compiled status flag has no family contract: " + m.getName());
            Set<String> coveredCapabilities = new HashSet<>();
            for (Contract c : rules) if (c.kind.equals("mutation")) {
                for (String cap : c.callee.split(",")) {
                    coveredCapabilities.add(cap);
                    if (!owners.containsKey(cap) && !cap.equals("settings")) fail("unowned mutation capability " + cap);
                }
                for (String user : users(c)) if (!families.contains(user)) fail("mutation " + c.target + " names an unknown family " + user);
                if (!active(c)) continue;
                featureControls = !c.callee.equals("settings");
                switch (c.target) {
                    case "answers": answers(c); break;
                    case "firebaseCertificate": firebaseCertificate(c); break;
                    case "settings": settings(c); break;
                    case "settingsRow": settingsRow(c); break;
                    case "featureSwitch": featureSwitch(c); break;
                    case "timelineList": timelineList(c); break;
                    case "timelinePaging": timelinePaging(c); break;
                    case "nativeTimestamps": nativeTimestamps(c); break;
                    case "timelineCarousel": timelineCarousel(c); break;
                    case "postBridge": postBridge(c); break;
                    case "reblogSources": reblogSources(c); break;
                    case "paidPostBridge": paidPostBridge(c); break;
                    case "imageDescriptions": imageDescriptions(c); break;
                    case "activityNotifications": activityNotifications(c); break;
                    case "mutualActivity": mutualActivity(c); break;
                    case "activityPaging": activityPaging(c); break;
                    case "accountIdentity": accountIdentity(c); break;
                    case "postJsonPresence": postJsonPresence(c); break;
                    case "matureContent": matureContent(c); break;
                    case "rootPostMutes": rootPostMutes(c); break;
                    case "dashboardPage": dashboardPages(c); break;
                    case "mutualMarkers": mutualMarkers(c); break;
                    case "reviewPrompt": reviewPrompt(c); break;
                    case "sdkStartup": sdkStartup(c); break;
                    case "crashReports": crashReports(c); break;
                    case "krakenEvents": krakenEvents(c); break;
                    case "blogNotificationReminder": blogNotificationReminder(c); break;
                    case "giftMessagePopup": giftMessagePopup(c); break;
                    case "postLine": postLine(c); break;
                    case "videoLinkPress": videoLinkPress(c); break;
                    case "fullScreenVideoFit": fullScreenVideoFit(c); break;
                    case "imageLimit": imageLimit(c); break;
                    case "blogViewer": blogViewer(c); break;
                    case "photoUploads": photoUploads(c); break;
                    case "readableText": readableText(c); break;
                    case "readableCounts": readableCounts(c); break;
                    case "readableTabs": readableTabs(c); break;
                    case "plainPostText": plainPostText(c); break;
                    case "readerName": readerName(c); break;
                    case "quickTags": quickTags(c); break;
                    case "darkControls": darkControls(c); break;
                    case "longText": longText(c); break;
                    case "sideMenuRows": sideMenuRows(c); break;
                    case "textScale": textScale(c); break;
                    case "feedVideoTap": feedVideoTap(c); break;
                    case "imageSizes": imageSizes(c); break;
                    case "longPostRows": longPostRows(c); break;
                    case "exploreHeaderAd": exploreHeaderAd(c); break;
                    case "shareLinkTag": shareLinkTag(c); break;
                    case "longTrailRows": longTrailRows(c); break;
                    case "longPostExpand": longPostExpand(c); break;
                    case "fontChoice": fontChoice(c); break;
                    case "followButton": followButton(c); break;
                    case "tagBlogLinks": tagBlogLinks(c); break;
                    case "footerButton": footerButton(c); break;
                    case "postTags": postTags(c); break;
                    case "noteCounts": noteCounts(c); break;
                    case "notesTotal": notesTotal(c); break;
                    case "unreadDots": unreadDots(c); break;
                    case "bottomBarTabs": bottomBarTabs(c); break;
                    case "startTab": startTab(c); break;
                    case "tagPress": tagPress(c); break;
                    case "photoMenu": photoMenu(c); break;
                    case "seenPostRows": seenPostRows(c); break;
                    case "rebloggedPosts": rebloggedPosts(c); break;
                    case "exactReblog": exactReblog(c); break;
                    case "darkBackground": darkBackground(c); break;
                    case "blogHeaderImages": blogHeaderImages(c); break;
                    case "forYouTab": forYouTab(c); break;
                    case "dashboardTabRow": dashboardTabRow(c); break;
                    case "postTextSelection": postTextSelection(c); break;
                    case "nameBadges": nameBadges(c); break;
                    case "footerLayout": footerLayout(c); break;
                    case "avatarShapes": avatarShapes(c); break;
                    case "filteredCoverTags": filteredCoverTags(c); break;
                    case "replyKeyboard": replyKeyboard(c); break;
                    case "storeButtons": storeButtons(c); break;
                    case "blazeButtons": blazeButtons(c); break;
                    default: fail("unknown mutation kind " + c.target);
                }
            }
            for (Anchor a : anchors) {
                FeatureEdits e = edits.get(a.method().toString());
                int kept = 0;
                for (int k = 0; k < a.at(); k++) if (e == null || !e.removed.contains(k)) kept++;
                if (kept != a.clean()) fail(a.what() + " is not where its rule puts it in " + a.method()
                        + " (after original instruction " + kept + ", expected " + a.clean() + ")");
            }
            for (Anchor a : labelAnchors) {
                FeatureEdits e = edits.get(a.method().toString());
                FeatureFlow graph = flow(a.method());
                for (int from = 0; from < graph.normal.size(); from++) {
                    if (e != null && e.removed.contains(from)) continue;
                    Set<Integer> jumps = new HashSet<>(graph.handlers.get(from));
                    if (get(instructions(a.method()), from) instanceof OffsetInstruction) jumps.addAll(graph.normal.get(from));
                    for (int to : jumps) {
                        int kept = 0;
                        for (int k = 0; k < to; k++) if (e == null || !e.removed.contains(k)) kept++;
                        if (kept == a.clean() && to != a.at()) fail(a.what() + " skips its hook at an original branch or handler target " + from + "->" + to + " in " + a.method());
                    }
                }
            }
            for (FeatureSite site : hookSites) hookRegisters(site);
            for (String cap : owners.keySet()) if (!coveredCapabilities.contains(cap)) fail("capability has no compiled mutation contract: " + cap);
            for (Map.Entry<String, List<FeatureSite>> entry : patched.ownCalls.entrySet()) for (FeatureSite site : entry.getValue())
                if (!claimed.contains(site.key())) fail("unselected, duplicated or misrouted call " + entry.getKey() + " in " + site.method);
            for (Map.Entry<String, FeatureEdits> entry : edits.entrySet()) {
                Method original = clean.methods.get(entry.getKey());
                Method changed = patched.methods.get(entry.getKey());
                if (original != null && !normalized(original, null).equals(normalized(changed, entry.getValue())))
                    fail(entry.getKey() + " changed original instructions, branches or exception ranges beyond its validated mutations");
            }
        }
    }

    /**
     * Holds the patched APK's code to what the bundle and the reviewed patches account for.
     * FeatureCheck holds each method a mutation contract claims to its validated edits, and every
     * call into the extension to a contract, but nothing said which other Tumblr methods may change
     * at all, or that the classes the patch adds are the bundle's. A same-user process that edited
     * a Tumblr method in the CLI's working copy, or an extension class, passed as long as the code
     * was well formed and made no call into the extension.
     *
     * <p>Each changed Tumblr method has to be one FeatureCheck validated, or one the rebuild only
     * re-encoded (the same register count and normalized body), with the flags and annotations it
     * had, or be listed in the dex delta allowlist with the SHA-256 of its patched form under a
     * patch the run selected. Each method a patch added to a Tumblr class is listed the same way,
     * and so is each interface or field one added to a Tumblr class, while any other change to a
     * class's shape lists the whole class. Each class the patched APK has and
     * Tumblr's build doesn't has to be one of the bundle's extensions/*.mpe classes, held to it
     * member for member: flags, superclass, interfaces, annotations and fields, and per method its
     * flags, annotations, register count and normalized body. The patcher writes into some of them,
     * and those are held to what it writes. A SettingsStatus flag answers a 0 or 1 literal ahead of
     * the bundle's own body (FeatureCheck reads which), getPatchesReleaseVersion answers the bundle's
     * Version ahead of its own, and anything else, a bridge a patch fills or an interface a patch
     * adds, is listed by its SHA-256 the way a Tumblr method is.
     */
    private static final class DexDelta {
        static final String UTILS_VERSION = "Lapp/hushtumblr/extension/shared/Utils;->getPatchesReleaseVersion()Ljava/lang/String;";
        static final java.util.regex.Pattern LINE = java.util.regex.Pattern.compile(
                "(method|field) \\S+->\\S+ [0-9a-f]{64}|class \\S+ [0-9a-f]{64}|implements \\S+ L\\S+;");
        final List<String> findings = new ArrayList<>();
        /** Each allowlist line the run needed, and the selected section that lists it, or null. */
        final Map<String, String> needed = new TreeMap<>();
        /**
         * What the run already refused, whose lines can't be judged: each method and each class
         * refused for being defined more than once. And each class that needed a whole-class line,
         * which its interface and field lines are for another selection's shape of.
         */
        final Set<String> refusedMembers = new HashSet<>(), reshaped = new HashSet<>(), refused = new HashSet<>();
        final List<String> unseen = new ArrayList<>();
        final List<String> sectionsUsed = new ArrayList<>();
        /**
         * The bundle's classes the patched APK lacks or holds otherwise than the bundle has them,
         * whether or not the allowlist names the difference (a method answering ahead of the bundle's
         * body aside), and the classes under the extension's package the bundle lacks.
         */
        int validated, reencoded, answered, matchedClasses, differingClasses;

        /**
         * Sections named in brackets for patches, each holding the lines the report prints for what
         * a run needed: "method signature sha256", "field reference sha256", "implements type
         * interface" and "class type sha256". Blank lines and lines starting with # are left out. A
         * header names a patch, or several: " | " between alternatives, " + " between patches an
         * alternative needs together. A section only applies when the run selects every patch of one
         * alternative, or a patch that depends on each, and each one applies when the run names no
         * selection.
         */
        static Map<String, Set<String>> read(File file) throws Exception {
            if (!file.isFile()) throw new IllegalArgumentException("Dex delta allowlist not found: " + file);
            Map<String, Set<String>> sections = new LinkedHashMap<>();
            Set<String> current = null;
            int number = 0;
            for (String raw : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                number++;
                String line = (number == 1 && raw.startsWith("\uFEFF") ? raw.substring(1) : raw).stripTrailing();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (line.startsWith("[") && line.endsWith("]")) {
                    String name = line.substring(1, line.length() - 1);
                    boolean named = true;
                    for (String alternative : name.split(" \\| ", -1)) {
                        Set<String> together = new HashSet<>();
                        for (String patch : alternative.split(" \\+ ", -1))
                            if (patch.isBlank() || !patch.equals(patch.strip()) || !together.add(patch)) named = false;
                    }
                    if (!named || sections.containsKey(name))
                        throw new IllegalArgumentException(file.getName() + " line " + number
                                + ": a section with no name, a patch missing on either side of \" | \" or \" + \" or joined to itself, or one named twice: " + line);
                    current = new java.util.LinkedHashSet<>();
                    sections.put(name, current);
                    continue;
                }
                if (current == null || !LINE.matcher(line).matches() || !current.add(line))
                    throw new IllegalArgumentException(file.getName() + " line " + number
                            + ": not a method, field, class or implements line, as the report prints it, under a section, or one listed twice: " + line);
            }
            return sections;
        }

        /** The bundle's Version and every class of its extensions, the patcher's extendWith inputs. */
        static Map<String, ClassDef> extensions(File bundle, String[] version, List<String> findings) throws Exception {
            Map<String, ClassDef> out = new TreeMap<>();
            try (java.util.jar.JarFile jar = new java.util.jar.JarFile(bundle)) {
                version[0] = jar.getManifest() == null ? null : jar.getManifest().getMainAttributes().getValue("Version");
                List<String> names = new ArrayList<>();
                for (java.util.jar.JarEntry entry : java.util.Collections.list(jar.entries()))
                    if (entry.getName().matches("extensions/[^/]+\\.mpe")) names.add(entry.getName());
                java.util.Collections.sort(names);
                if (names.isEmpty()) findings.add("dex delta: the bundle " + bundle.getName() + " carries no extensions/*.mpe");
                for (String name : names) {
                    byte[] bytes;
                    try (java.io.InputStream in = jar.getInputStream(jar.getJarEntry(name))) { bytes = in.readAllBytes(); }
                    DexFile dex = DexBackedDexFile.fromInputStream(Opcodes.getDefault(),
                            new java.io.BufferedInputStream(new java.io.ByteArrayInputStream(bytes)));
                    for (ClassDef cd : dex.getClasses()) {
                        ClassDef other = out.putIfAbsent(cd.getType(), cd);
                        if (other != null && !(classPrint(other).equals(classPrint(cd)) && methodPrints(other).equals(methodPrints(cd))))
                            findings.add("dex delta: the bundle's extensions define " + cd.getType() + " twice, differently");
                    }
                }
            }
            if (version[0] == null || version[0].isBlank()) findings.add("dex delta: the bundle " + bundle.getName() + " names no Version");
            return out;
        }

        static Map<String, String> methodPrints(ClassDef cd) {
            Map<String, String> out = new TreeMap<>();
            for (Method m : cd.getMethods()) out.put(m.toString(), methodPrint(m));
            return out;
        }

        void need(String kind, String key, String value, Map<String, String> allowed) {
            String line = kind + " " + key + " " + value;
            needed.put(line, allowed.get(line));
            if (kind.equals("class")) reshaped.add(key);
        }

        /** What a line holds apart from its hash: an implements line whole, any other its kind and key. */
        static String member(String line) {
            String[] part = line.split(" ", 3);
            return part[0].equals("implements") ? line : part[0] + " " + part[1];
        }

        /**
         * A line in effect is stale when this run didn't need it, a hash that's out of date included.
         * A method two patches write, or a class one reshapes while another adds to it, hashes
         * differently for each selection, and each variant goes under a header that names that
         * selection, which stands in for the variants of the sections it takes in (covers). Variants
         * under sections that only overlap are all in effect, and the ones the run didn't need are
         * stale. A class that needed a whole-class line takes its
         * implements and field lines with it, and a method or class refused for being defined more
         * than once takes all of its lines.
         */
        boolean stale(String line) {
            String[] part = line.split(" ", 3);
            String kind = part[0], key = part[1];
            String type = kind.equals("method") || kind.equals("field") ? key.substring(0, key.indexOf("->")) : key;
            if (refusedMembers.contains(member(line)) || refused.contains(type)) return false;
            return kind.equals("method") || kind.equals("class") || !reshaped.contains(type);
        }

        /**
         * The alternatives of [header] the run satisfies, each the set of patches it names: none when
         * the section doesn't apply. A run that names no selection satisfies every alternative.
         */
        static List<Set<String>> applies(String header, Set<String> selected) {
            List<Set<String>> out = new ArrayList<>();
            for (String alternative : header.split(" \\| ", -1)) {
                Set<String> patches = new HashSet<>(Arrays.asList(alternative.split(" \\+ ", -1)));
                if (selected == null || selected.containsAll(patches)) out.add(patches);
            }
            return out;
        }

        /**
         * Whether a section the run satisfies with the alternatives [wider] stands in for one it
         * satisfies with [narrower]: each of [narrower] has one of [wider] that names every patch of
         * it, and more. So [A + C | B + C] stands in for [A | B] when A, B and C run, while [B + C]
         * doesn't stand in for [A].
         */
        static boolean covers(List<Set<String>> wider, List<Set<String>> narrower) {
            for (Set<String> part : narrower) {
                boolean held = false;
                for (Set<String> patches : wider) if (patches.containsAll(part) && patches.size() > part.size()) held = true;
                if (!held) return false;
            }
            return true;
        }

        /**
         * Every definition of [type], its class print and each method's print, sorted, so copies
         * compare in any dex entry order. The method diff and the flags check read one copy of a
         * method, so the methods of a copy are held here.
         */
        static List<String> classPrints(FeatureIndex index, String type) {
            List<String> out = new ArrayList<>();
            for (ClassDef cd : index.copies.getOrDefault(type, List.of(index.classes.get(type)))) out.add(classPrint(cd) + methodPrints(cd));
            java.util.Collections.sort(out);
            return out;
        }

        void run(Set<String> changed, Set<String> added, FeatureIndex clean, FeatureIndex patched, FeatureCheck check,
                Map<String, ClassDef> extension, String version, Map<String, Set<String>> allowlist, Set<String> selected) {
            // A member listed in several sections the run applies takes the lines of each section no
            // other one stands in for: a variant listed for patches the run selected together stands
            // in for the line a part of them has alone. Sections that only overlap both stay in
            // effect, so the line this run didn't need is stale. A run that names no selection
            // applies every line, since it can't tell which variant to expect.
            Map<String, List<Set<String>>> fits = new LinkedHashMap<>();
            Map<String, List<String>> listedUnder = new HashMap<>();
            for (Map.Entry<String, Set<String>> section : allowlist.entrySet()) {
                List<Set<String>> fit = applies(section.getKey(), selected);
                if (fit.isEmpty()) continue;
                fits.put(section.getKey(), fit);
                for (String line : section.getValue()) listedUnder.computeIfAbsent(member(line), k -> new ArrayList<>()).add(section.getKey());
            }
            Map<String, String> allowed = new LinkedHashMap<>();
            for (Map.Entry<String, List<Set<String>>> section : fits.entrySet()) {
                sectionsUsed.add(section.getKey());
                for (String line : allowlist.get(section.getKey())) {
                    boolean covered = false;
                    if (selected != null) for (String other : listedUnder.get(member(line)))
                        if (!other.equals(section.getKey()) && covers(fits.get(other), section.getValue())) covered = true;
                    if (!covered) allowed.putIfAbsent(line, section.getKey());
                }
            }
            // The classes the patch added: each one of the bundle's, or listed with all it has.
            Set<String> addedClasses = new TreeSet<>(patched.classes.keySet());
            addedClasses.removeAll(clean.classes.keySet());
            for (String type : addedClasses) {
                ClassDef mine = patched.classes.get(type);
                if (patched.duplicates.contains(type)) {
                    findings.add("dex delta: " + type + " is defined more than once in the patched APK");
                    refused.add(type);
                    continue;
                }
                ClassDef theirs = extension.get(type);
                if (theirs == null && type.startsWith(OWN)) {
                    // The extension's package is the bundle's to fill: a class there it doesn't carry
                    // came from somewhere else, so no section can take it.
                    findings.add("dex delta: " + type + " is under " + OWN + " but none of the bundle's extensions carry it");
                    differingClasses++;
                    continue;
                }
                if (theirs == null) {
                    need("class", type, sha256(classPrint(mine)), allowed);
                    for (Method m : mine.getMethods()) need("method", m.toString(), methodPrint(m), allowed);
                    continue;
                }
                int neededBefore = needed.size();
                boolean same = shape(theirs, mine, allowed);
                Map<String, Method> bundled = new TreeMap<>();
                for (Method m : theirs.getMethods()) bundled.put(m.toString(), m);
                for (Method m : mine.getMethods()) {
                    Method was = bundled.remove(m.toString());
                    if (was != null && methodPrint(was).equals(methodPrint(m))) continue;
                    same = false;
                    if (was != null && answersAhead(was, m, version)) { answered++; continue; }
                    need("method", m.toString(), methodPrint(m), allowed);
                }
                for (String gone : bundled.keySet()) findings.add("dex delta: the bundle's " + gone + " is missing from the patched APK");
                if (same && bundled.isEmpty()) matchedClasses++;
                if (needed.size() > neededBefore || !bundled.isEmpty()) differingClasses++;
            }
            for (String type : extension.keySet()) if (!patched.classes.containsKey(type)) {
                findings.add("dex delta: the bundle's class " + type + " is missing from the patched APK");
                differingClasses++;
            }
            // Tumblr's own classes: the same shape, or what the patches added to it listed one by one.
            // A class with copies in other dex entries is held to all of them unchanged, since the
            // first one found can be any copy.
            for (Map.Entry<String, ClassDef> e : patched.classes.entrySet()) {
                ClassDef was = clean.classes.get(e.getKey());
                if (was == null) continue;
                if (clean.copies.containsKey(e.getKey()) || patched.copies.containsKey(e.getKey())) {
                    if (!classPrints(clean, e.getKey()).equals(classPrints(patched, e.getKey()))) {
                        findings.add("dex delta: " + e.getKey() + " is defined more than once, so it can't be held one definition at a time");
                        refused.add(e.getKey());
                    }
                    continue;
                }
                if (!classPrint(was).equals(classPrint(e.getValue()))) shape(was, e.getValue(), allowed);
            }
            // Each changed method validated by its contract or only re-encoded, with the flags and
            // annotations it had, or else listed. Each added one listed, and each one whose flags or
            // annotations alone changed.
            Set<String> host = new TreeSet<>(changed);
            for (String s : added) if (!addedClasses.contains(s.substring(0, s.indexOf("->")))) host.add(s);
            for (Map.Entry<String, Method> e : patched.methods.entrySet()) {
                Method before = clean.methods.get(e.getKey());
                if (before != null && !sameFace(before, e.getValue())) host.add(e.getKey());
            }
            for (String s : host) {
                Method after = patched.methods.get(s), before = clean.methods.get(s);
                if (after == null || patched.duplicates.contains(s) || before != null && clean.duplicates.contains(s)) {
                    findings.add("dex delta: " + s + " is defined more than once, so it can't be held one definition at a time");
                    refusedMembers.add("method " + s);
                    continue;
                }
                if (before != null && sameFace(before, after)) {
                    if (check != null && check.edits.containsKey(s)) { validated++; continue; }
                    if (registers(before) == registers(after)
                            && normalizedBody(before, null, reason -> {}).equals(normalizedBody(after, null, reason -> {}))) { reencoded++; continue; }
                }
                need("method", s, methodPrint(after), allowed);
            }
            // A run that names its selection has to change what each line of the sections it applied
            // holds, or the allowlist carries an exception for code that isn't there any more. A run
            // over an installed build only reports them, since it applies every section.
            for (String line : allowed.keySet()) if (!needed.containsKey(line) && stale(line)) {
                unseen.add("[" + allowed.get(line) + "] " + line);
                if (selected != null) findings.add("dex delta: the selected section [" + allowed.get(line) + "] lists what this run didn't change: " + line);
            }
            for (Map.Entry<String, String> e : needed.entrySet()) if (e.getValue() == null)
                findings.add("dex delta: no compiled contract validates this and no selected section of the dex delta allowlist lists it: " + e.getKey());
        }

        /**
         * Holds [now] to the shape of the class it came from, [was]. What a patch added to it, an
         * interface after the ones it had or a field it didn't have, needs a line of its own, so the
         * lines of two patches that wrote into one class add up for any selection of them. Any
         * other change (flags, superclass, annotations, the interfaces it had in another order, a
         * field gone or changed) needs a line for the whole class. True when nothing changed.
         */
        boolean shape(ClassDef was, ClassDef now, Map<String, String> allowed) {
            String type = now.getType();
            List<String> before = new ArrayList<>(was.getInterfaces()), after = new ArrayList<>(now.getInterfaces());
            List<String> kept = new ArrayList<>(after);
            kept.retainAll(before);
            Map<String, String> wasFields = fieldPrints(was), nowFields = fieldPrints(now);
            boolean whole = was.getAccessFlags() != now.getAccessFlags() || !java.util.Objects.equals(was.getSuperclass(), now.getSuperclass())
                    || !annotations(was.getAnnotations()).equals(annotations(now.getAnnotations())) || !kept.equals(before)
                    || new HashSet<>(after).size() != after.size();
            for (Map.Entry<String, String> field : wasFields.entrySet()) whole |= !field.getValue().equals(nowFields.get(field.getKey()));
            if (whole) {
                need("class", type, sha256(classPrint(now)), allowed);
                return false;
            }
            boolean same = true;
            for (String face : after) if (!before.contains(face)) { need("implements", type, face, allowed); same = false; }
            for (Map.Entry<String, String> field : nowFields.entrySet())
                if (!wasFields.containsKey(field.getKey())) { need("field", field.getKey(), field.getValue(), allowed); same = false; }
            return same;
        }

        /** Each field of a class, "type->name:fieldType", and the SHA-256 of its flags, initial value and annotations. */
        static Map<String, String> fieldPrints(ClassDef cd) {
            Map<String, String> out = new TreeMap<>();
            for (Field f : cd.getFields()) out.put(cd.getType() + "->" + f.getName() + ":" + f.getType(), sha256("flags " + f.getAccessFlags()
                    + " value " + value(f.getInitialValue()) + " annotations " + annotations(f.getAnnotations())));
            return out;
        }

        /** The same flags, annotations and parameter annotations. */
        static boolean sameFace(Method a, Method b) {
            if (a.getAccessFlags() != b.getAccessFlags() || !a.getAnnotations().equals(b.getAnnotations())) return false;
            List<? extends MethodParameter> x = a.getParameters(), y = b.getParameters();
            if (x.size() != y.size()) return false;
            for (int k = 0; k < x.size(); k++) if (!x.get(k).getAnnotations().equals(y.get(k).getAnnotations())) return false;
            return true;
        }

        static int registers(Method m) { return m.getImplementation() == null ? -1 : m.getImplementation().getRegisterCount(); }

        /**
         * A method the patcher made answer first, with the bundle's own body kept after it: a
         * SettingsStatus flag answering a 0 or 1 literal, or getPatchesReleaseVersion answering the
         * bundle's Version.
         */
        static boolean answersAhead(Method was, Method m, String version) {
            String key = m.toString();
            boolean flag = m.getDefiningClass().equals(FeatureCheck.STATUS) && descriptor(m).equals("()Z");
            if (!flag && !key.equals(UTILS_VERSION) || m.getAccessFlags() != was.getAccessFlags() || registers(m) != registers(was)
                    || !m.getAnnotations().equals(was.getAnnotations()) || m.getImplementation() == null) return false;
            List<Instruction> body = instructions(m);
            if (body.size() < 2) return false;
            Instruction answer = body.get(0), exit = body.get(1);
            if (flag) {
                if (!(answer instanceof NarrowLiteralInstruction) || !answer.getOpcode().name.startsWith("const")
                        || answer.getOpcode().setsWideRegister() || exit.getOpcode() != Opcode.RETURN) return false;
                int value = ((NarrowLiteralInstruction) answer).getNarrowLiteral();
                if (value != 0 && value != 1) return false;
            } else if (!(reference(answer) instanceof StringReference) || !((StringReference) reference(answer)).getString().equals(version)
                    || exit.getOpcode() != Opcode.RETURN_OBJECT) return false;
            if (((OneRegisterInstruction) answer).getRegisterA() != ((OneRegisterInstruction) exit).getRegisterA()) return false;
            FeatureEdits ahead = new FeatureEdits();
            ahead.removed.add(0);
            ahead.removed.add(1);
            List<String> routed = new ArrayList<>();
            return normalizedBody(m, ahead, routed::add).equals(normalizedBody(was, null, reason -> {})) && routed.isEmpty();
        }

        /** What an allowlist line gives a method the SHA-256 of: its flags, annotations, register count and normalized body. */
        static String methodPrint(Method m) {
            StringBuilder b = new StringBuilder("flags ").append(m.getAccessFlags()).append('\n');
            b.append("annotations ").append(annotations(m.getAnnotations())).append('\n');
            for (MethodParameter parameter : m.getParameters()) b.append("parameter ").append(annotations(parameter.getAnnotations())).append('\n');
            b.append("registers ").append(registers(m)).append('\n');
            for (String line : normalizedBody(m, null, reason -> {})) b.append(line).append('\n');
            return sha256(b.toString());
        }

        /** A class without its methods: flags, superclass, interfaces, annotations and each field with its flags, value and annotations. */
        static String classPrint(ClassDef cd) {
            StringBuilder b = new StringBuilder("class ").append(cd.getType()).append(" flags ").append(cd.getAccessFlags())
                    .append(" extends ").append(cd.getSuperclass()).append(" implements ").append(cd.getInterfaces()).append('\n');
            b.append("annotations ").append(annotations(cd.getAnnotations())).append('\n');
            List<String> fields = new ArrayList<>();
            for (Field f : cd.getFields()) fields.add("field " + f.getName() + ":" + f.getType() + " flags " + f.getAccessFlags()
                    + " value " + value(f.getInitialValue()) + " annotations " + annotations(f.getAnnotations()));
            java.util.Collections.sort(fields);
            for (String f : fields) b.append(f).append('\n');
            return b.toString();
        }

        static String annotations(Set<? extends Annotation> set) {
            List<String> out = new ArrayList<>();
            for (Annotation a : set) {
                List<String> elements = new ArrayList<>();
                for (AnnotationElement e : a.getElements()) elements.add(e.getName() + "=" + value(e.getValue()));
                java.util.Collections.sort(elements);
                out.add(a.getVisibility() + " " + a.getType() + " " + elements);
            }
            java.util.Collections.sort(out);
            return out.toString();
        }

        static String value(EncodedValue v) {
            if (v == null) return "none";
            if (v instanceof StringEncodedValue x) return "string \"" + x.getValue().replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
            if (v instanceof ArrayEncodedValue x) {
                List<String> items = new ArrayList<>();
                for (EncodedValue item : x.getValue()) items.add(value(item));
                return "array " + items;
            }
            if (v instanceof AnnotationEncodedValue x) {
                List<String> elements = new ArrayList<>();
                for (AnnotationElement e : x.getElements()) elements.add(e.getName() + "=" + value(e.getValue()));
                java.util.Collections.sort(elements);
                return "annotation " + x.getType() + " " + elements;
            }
            if (v instanceof FloatEncodedValue x) return "float " + Float.floatToRawIntBits(x.getValue());
            if (v instanceof DoubleEncodedValue x) return "double " + Double.doubleToRawLongBits(x.getValue());
            if (v instanceof CharEncodedValue x) return "char " + (int) x.getValue();
            if (v instanceof IntEncodedValue x) return "int " + x.getValue();
            if (v instanceof LongEncodedValue x) return "long " + x.getValue();
            if (v instanceof ShortEncodedValue x) return "short " + x.getValue();
            if (v instanceof ByteEncodedValue x) return "byte " + x.getValue();
            if (v instanceof BooleanEncodedValue x) return "boolean " + x.getValue();
            if (v instanceof TypeEncodedValue x) return "type " + x.getValue();
            if (v instanceof FieldEncodedValue x) return "field " + x.getValue();
            if (v instanceof EnumEncodedValue x) return "enum " + x.getValue();
            if (v instanceof MethodEncodedValue x) return "method " + x.getValue();
            if (v instanceof NullEncodedValue) return "null";
            // An unrendered kind gets no stable text, so a line listing it can't match and the run fails.
            return "unrendered " + v.getValueType() + " " + System.identityHashCode(v);
        }

        static String sha256(String text) {
            try {
                return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
            } catch (java.security.NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static final class BatchCache {
        final Map<String, Map<String, String>> fingerprints = new HashMap<>();
        final Map<String, Set<String>> dexEntries = new HashMap<>();
        final Map<String, FeatureIndex> featureIndices = new HashMap<>();
        final Map<String, List<Contract>> contracts = new HashMap<>();
        final Map<String, RemovalAllowlist> allowlists = new HashMap<>();
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--batch")) {
            runBatch(new File(args[1]));
            return;
        }
        System.exit(runOne(args, null));
    }

    private static void runBatch(File manifest) throws Exception {
        if (!manifest.isFile()) throw new IllegalArgumentException("Batch manifest not found: " + manifest);
        BatchCache cache = new BatchCache();
        PrintStream origOut = System.out;
        PrintStream origErr = System.err;
        for (String raw : Files.readAllLines(manifest.toPath(), StandardCharsets.UTF_8)) {
            if (raw.isEmpty() || raw.startsWith("#")) continue;
            String[] parts = raw.split("\t", -1);
            if (parts.length < 5) throw new IllegalArgumentException("Malformed batch line: " + raw);
            File outFile = new File(parts[0]);
            String[] caseArgs = Arrays.copyOfRange(parts, 1, parts.length);
            ByteArrayOutputStream captured = new ByteArrayOutputStream();
            int exit;
            try (PrintStream sink = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
                System.setOut(sink);
                System.setErr(sink);
                try {
                    exit = runOne(caseArgs, cache);
                } catch (Throwable failure) {
                    failure.printStackTrace(sink);
                    exit = 1;
                } finally {
                    System.setOut(origOut);
                    System.setErr(origErr);
                }
            }
            String text = "EXIT=" + exit + "\n" + captured.toString(StandardCharsets.UTF_8);
            Files.writeString(outFile.toPath(), text, StandardCharsets.UTF_8);
        }
    }

    private static int runOne(String[] args, BatchCache cache) throws Exception {
        if (args.length < 4 || args.length > 9 || args.length == 8) {
            System.err.println("usage: DexDiff <cleanApk> <patchedApk> <reportFile> <removalAllowlist> [<contracts> [<signedBase> [<selectedPatches> [<bundle> <dexDeltaAllowlist>]]]]");
            return 2;
        }
        // The bundle the patched APK was patched with, whose extensions the classes it added have to
        // be, and what its patches may change beyond what the contracts validate (DexDelta).
        File bundle = args.length > 7 ? new File(args[7]) : null;
        Map<String, Set<String>> deltaAllowlist = args.length > 8 ? DexDelta.read(new File(args[8])) : null;
        if (bundle != null && !bundle.isFile()) throw new IllegalArgumentException("Bundle not found: " + bundle);
        File clean = new File(args[0]);
        File patched = new File(args[1]);
        File allowlistFile = new File(args[3]);
        RemovalAllowlist allowlist;
        if (cache != null) {
            String key = allowlistFile.getAbsolutePath();
            allowlist = cache.allowlists.get(key);
            if (allowlist == null) {
                allowlist = readRemovalAllowlist(allowlistFile);
                cache.allowlists.put(key, allowlist);
            }
        } else {
            allowlist = readRemovalAllowlist(allowlistFile);
        }
        File contractFile = args.length > 4 ? new File(args[4]) : null;
        List<Contract> contracts;
        if (cache != null && contractFile != null) {
            String key = contractFile.getAbsolutePath();
            contracts = cache.contracts.get(key);
            if (contracts == null) {
                contracts = readContracts(contractFile);
                cache.contracts.put(key, contracts);
            }
        } else {
            contracts = readContracts(contractFile);
        }
        // The base.apk whose signer was checked, when the clean side is the bundle's merge.
        File signedBase = args.length > 5 && !args[5].equals("-") ? new File(args[5]) : null;
        Set<String> selected = null;
        if (args.length > 6 && !args[6].equals("-")) {
            File file = new File(args[6]);
            if (!file.isFile()) throw new IllegalArgumentException("Selected patch file not found: " + file);
            selected = new TreeSet<>();
            for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                String name = line.trim();
                if (name.isEmpty() || name.startsWith("#")) continue;
                if (!selected.add(name)) throw new IllegalArgumentException("Duplicated selected patch: " + name);
            }
        }
        List<String> baseMismatch = signedBase == null ? List.of() : rootDexMismatch(signedBase, clean);

        System.out.println("[diff] fingerprinting clean " + clean.getName());
        Map<String, String> before;
        Set<String> beforeDexEntries;
        if (cache != null) {
            String key = clean.getAbsolutePath();
            before = cache.fingerprints.get(key);
            if (before == null) {
                before = fingerprintAll(clean);
                cache.fingerprints.put(key, before);
            }
            beforeDexEntries = cache.dexEntries.get(key);
            if (beforeDexEntries == null) {
                beforeDexEntries = dexEntries(clean);
                cache.dexEntries.put(key, beforeDexEntries);
            }
        } else {
            before = fingerprintAll(clean);
            beforeDexEntries = dexEntries(clean);
        }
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
        // The clean side is Tumblr's own build, which carries none of the bundle's code. A merged bundle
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
                    + "'s code as it is: it " + String.join("; ", baseMismatch) + ". Tumblr's signer was checked on "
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
        FeatureIndex featureClean = null, featurePatched = null;
        FeatureCheck check = null;
        if (contracts.stream().anyMatch(c -> c.kind.equals("family"))) {
            featurePatched = new FeatureIndex(patched);
            if (cache != null) {
                String key = clean.getAbsolutePath();
                featureClean = cache.featureIndices.get(key);
                if (featureClean == null) {
                    featureClean = new FeatureIndex(clean);
                    cache.featureIndices.put(key, featureClean);
                }
            } else {
                featureClean = new FeatureIndex(clean);
            }
            System.out.println("[diff] checking compiled family flags, capabilities and original fallbacks"
                    + (selected == null ? " (selection file not supplied)" : " against " + selected.size() + " selected patches"));
            check = new FeatureCheck(featureClean, featurePatched, selected);
            check.run(contracts);
            structural.computeIfAbsent("contract", k -> new ArrayList<>()).addAll(check.findings);
        } else if (selected != null) {
            structural.computeIfAbsent("contract", k -> new ArrayList<>()).add("contract: selected patches supplied without family contracts");
        }
        DexDelta delta = null;
        if (bundle != null) {
            if (featureClean == null) featureClean = new FeatureIndex(clean);
            if (featurePatched == null) featurePatched = new FeatureIndex(patched);
            delta = new DexDelta();
            String[] version = new String[1];
            Map<String, ClassDef> extension = DexDelta.extensions(bundle, version, delta.findings);
            // A run over an installed build doesn't know which patches it was built with, so every
            // section applies to it. Every script that patches hands its selection over.
            System.out.println("[diff] holding the changed and added code to the contracts, " + bundle.getName() + "'s "
                    + extension.size() + " extension classes and " + args[8].replaceAll(".*[\\\\/]", "")
                    + (selected == null ? " (every section: selection file not supplied)" : ""));
            delta.run(changed, added, featureClean, featurePatched, check, extension, version[0], deltaAllowlist, selected);
            System.out.println("[diff] dex delta: " + delta.validated + " Tumblr methods validated by their contracts, "
                    + delta.reencoded + " only re-encoded, " + delta.needed.size() + " changes the allowlist has to name, "
                    + delta.matchedClasses + " extension classes as the bundle has them, " + delta.answered + " answering ahead of the bundle's body");
            // A build patched from another build of the bundle, one main has moved past since,
            // differs in most of its extension classes. Not a finding of its own: each is named.
            if (!extension.isEmpty() && delta.differingClasses * 2 > extension.size())
                System.out.println("[diff] dex delta: " + delta.differingClasses + " of the bundle's " + extension.size()
                        + " extension classes differ between it and the patched APK, so the APK may have been patched from another build"
                        + " of the bundle than " + bundle.getName() + ". Hand that one over with -Bundle.");
            structural.computeIfAbsent("contract", k -> new ArrayList<>()).addAll(delta.findings);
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

            if (delta != null) {
                // Each line as the allowlist takes it, so a reviewed change is copied under its patch.
                report.println("Dex delta: changed and added code no contract validates, against " + args[8]);
                report.println("  sections " + String.join(", ", delta.sectionsUsed));
                report.println("  validated " + delta.validated + ", re-encoded " + delta.reencoded + ", extension classes as bundled "
                        + delta.matchedClasses + ", answering ahead " + delta.answered);
                for (Map.Entry<String, String> e : delta.needed.entrySet())
                    report.println((e.getValue() == null ? "  FAIL    " : "  allowed [" + e.getValue() + "] ") + e.getKey());
                report.println("Listed in the sections this run applied, for code it didn't change:");
                for (String line : delta.unseen) report.println("  " + line);
                report.println();
            }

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
        return problems == 0 ? 0 : 1;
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
