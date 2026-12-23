package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Dex.*;
import static dexdiff.RegisterFlow.*;

/** What every rule stands on: the two indexes, the findings, the validated edits and the family controls. */
abstract class RuleSupport {
    static final String BASE = "Lapp/hushpinterest/extension/pinterest/";
    static final String STATUS = BASE + "settings/SettingsStatus;";
    static final String PIN_MENU = "Lcom/pinterest/feature/gridactions/modal/view/PinOverflowMenuModalImpl;";
    static final String TOAST_CONTAINER = "Lcom/pinterest/gestalt/toast/PinterestToastContainer;";
    static final String TOAST_VIEW = "Lcom/pinterest/gestalt/toast/BaseGestaltToast;";
    static final String HOME_FEED_FRAGMENT = "Lcom/pinterest/feature/home/mainfeed/HomeFeedFragment;";
    static final String EDUCATION_CONTAINER = "Lcom/pinterest/education/view/EducationNewContainerView;";
    static final String BANNER_OVERLAY = "Lcom/pinterest/gestalt/bannerOverlay/GestaltBannerOverlay;";
    static final Set<String> RELATED_PIN_GETTERS = Set.of("getRelatedPinsPagedList", "getFilteredRelatedPinsPagedList");
    static final String RELATED_REFINEMENT_GETTER = "getCloseupRefinementPresenterDelegate";
    static final String CREATOR_ATTRIBUTION = "Lcom/pinterest/activity/pin/view/PinCloseupCreatorAttributionView;";
    static final String GESTALT_AVATAR = "Lcom/pinterest/gestalt/avatar/GestaltAvatar;";
    static final String GESTALT_INDICATOR = "Lcom/pinterest/gestalt/indicator/GestaltIndicator;";
    static final long HOME_AWAY_MS = 300_000L;
    static final Set<String> SAVE_TOAST_STRINGS = Set.of("saved_to", "saved_onto_board_bold", "pinned", "pinned_multiple", "pinned_multiple_to_board",
            "multi_board_save_saved_to_profile", "saved_onto_board", "saved_to_board_section", "saved_multiple_to_board_section", "pin_saved");
    static final String TOAST_MAKE = "Landroid/widget/Toast;->makeText";
    static final String MEDIA_PLAYER_CREATE = "Landroid/media/MediaPlayer;->create(Landroid/content/Context;I)Landroid/media/MediaPlayer;";
    static final String KEEP_SCREEN_ON = "Landroid/view/View;->setKeepScreenOn(Z)V";
    /** The view's screen hold, then a window's flags added and set under a mask, in the screenSleep rule's hook order. */
    static final List<String> SCREEN_HOLDS = List.of(KEEP_SCREEN_ON, "Landroid/view/Window;->addFlags(I)V",
            "Landroid/view/Window;->setFlags(II)V");
    static final Set<String> TOAST_SHAPES = Set.of("(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;",
            "(Landroid/content/Context;II)Landroid/widget/Toast;");
    final FeatureIndex clean;
    final FeatureIndex patched;
    final List<String> findings = new ArrayList<>();
    final Map<String, Boolean> flags = new LinkedHashMap<>();
    final Map<String, String> owners = new LinkedHashMap<>();
    /** Installed flags of the families with no capability, applied whole or not at all. */
    final Set<String> wholeFamilies = new HashSet<>();
    final Map<String, FeatureEdits> edits = new LinkedHashMap<>();
    final Set<String> claimed = new HashSet<>();
    final Set<String> selected;
    final Map<String, FeatureFlow> flows = new HashMap<>();
    final Map<String, Set<String>> controlCallers = new HashMap<>();
    final Map<String, List<Method>> callbacks = new HashMap<>();
    final Set<String> controlMethods = new HashSet<>();
    final Set<String> checkedControls = new HashSet<>();
    boolean featureControls;
    /** The round long-press menu's icon class, button model, button factory and styler, once [longPress] resolved them. */
    String[] longPressButton;

    static int firstRegister(Instruction i) {
        return i instanceof OneRegisterInstruction ? ((OneRegisterInstruction) i).getRegisterA() : Dex.firstRegister(i);
    }

    RuleSupport(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        this.clean = clean;
        this.patched = patched;
        this.selected = selected;
        indexControls();
    }

    void fail(String reason) { findings.add("contract: feature " + reason); }
    boolean flag(String name) { return flags.getOrDefault(name, false); }

    FeatureFlow flow(Method m) { return flows.computeIfAbsent(m.toString(), key -> new FeatureFlow(m)); }

    static boolean controlReference(Reference r) {
        if (r instanceof FieldReference) {
            String owner = ((FieldReference) r).getDefiningClass();
            return owner.equals(BASE + "settings/Settings;") || owner.equals(BASE + "settings/PatchFamily;")
                    || owner.equals(BASE + "settings/PatchFamily$Capability;");
        }
        if (!(r instanceof MethodReference)) return false;
        MethodReference m = (MethodReference) r;
        String owner = m.getDefiningClass();
        return owner.equals(STATUS) || r.toString().equals("Lapp/hushpinterest/extension/shared/Utils;->settingsReady()Z")
                || owner.equals(BASE + "settings/PatchFamily;") && m.getName().equals("inBuild")
                || owner.equals(BASE + "settings/PatchFamily$Capability;") && m.getName().equals("installed")
                || owner.equals("Lapp/hushpinterest/extension/shared/settings/BooleanSetting;") && m.getName().equals("get");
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

    /**
     * The one clean target of a piece its patch leaves out when the build doesn't have it (each
     * AMOLED surface, the closeup Save button's styling): none is no finding, since the piece's
     * capability then has to be off, and more than one still fails as in unique.
     */
    Method uniqueIfAny(List<Method> targets, String what) {
        return targets.isEmpty() ? null : unique(targets, what);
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

    boolean active(Contract rule) {
        for (String cap : rule.callee.split(",")) if (flag(wholeFamilies.contains(cap) ? cap : owners.get(cap))) return true;
        return rule.target.equals("settings");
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
            claimed.add(m + "@" + at);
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
        List<String> shape = new ArrayList<>();
        for (CharSequence p : ((MethodReference) reference(hook)).getParameterTypes()) shape.add(p.toString());
        // A stand-in for an instance call takes the receiver first, so Window.setFlags(x, x) carried
        // into setWindowFlags(window, x, x) passes x twice because Pinterest did.
        for (Instruction i : instructions(before)) {
            if (!i.getOpcode().name().startsWith("INVOKE") || !(reference(i) instanceof MethodReference host)
                    || !arguments(i).equals(arguments(hook))) continue;
            List<String> passed = new ArrayList<>();
            if (!i.getOpcode().name().startsWith("INVOKE_STATIC")) passed.add(host.getDefiningClass());
            for (CharSequence p : host.getParameterTypes()) passed.add(p.toString());
            if (passed.equals(shape)) return true;
        }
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

    /** An override the patch added does nothing but its claimed hooks and the superclass's own call. */
    void inherited(ClassDef cd, Method m, String name, String shape) {
        if (clean.methods.containsKey(m.toString())) return;
        List<Instruction> retained = retained(m, edits.get(m.toString()));
        if (retained.size() != 2 || !retained.get(0).getOpcode().name.startsWith("invoke-super")
                || retained.get(1).getOpcode() != Opcode.RETURN_VOID
                || !(reference(retained.get(0)) instanceof MethodReference)) {
            fail(m + " lost its inherited original behavior"); return;
        }
        MethodReference call = (MethodReference) reference(retained.get(0));
        List<Integer> args = new ArrayList<>();
        for (int p = parameter(m, -1); p < m.getImplementation().getRegisterCount(); p++) args.add(p);
        if (!call.getDefiningClass().equals(cd.getSuperclass()) || !call.getName().equals(name)
                || !descriptor(call).equals(shape) || !arguments(retained.get(0)).equals(args))
            fail(m + " invokes the wrong inherited implementation");
    }

    static List<Instruction> retained(Method m, FeatureEdits e) {
        List<Instruction> out = new ArrayList<>();
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) if (e == null || !e.removed.contains(at)) out.add(e == null ? body.get(at) : e.replacements.getOrDefault(at, body.get(at)));
        return out;
    }

    static boolean methodNamed(Instruction i, String name, String shape) {
        Reference r = reference(i);
        return r instanceof MethodReference && ((MethodReference) r).getName().equals(name) && descriptor((MethodReference) r).equals(shape);
    }

    static List<Integer> namedCalls(Method m, String name, String shape) {
        List<Integer> out = new ArrayList<>();
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) if (methodNamed(body.get(at), name, shape)) out.add(at);
        return out;
    }

    Method stub(String key, List<Opcode> opcodes, List<String> references) {
        Method m = actual(key);
        if (m == null) return null;
        List<Instruction> body = instructions(m);
        if (!body.stream().map(Instruction::getOpcode).toList().equals(opcodes)) { fail(key + " is not the stub the patch writes"); return null; }
        for (int at = 0; at < body.size(); at++) if (references.get(at) != null && !references.get(at).equals(String.valueOf(reference(body.get(at)))))
            fail(key + " names " + reference(body.get(at)) + " where the clean APK has " + references.get(at));
        int cast = body.get(0).getOpcode() == Opcode.CHECK_CAST ? 0 : body.get(1).getOpcode() == Opcode.CHECK_CAST ? 1 : -1;
        if (cast >= 0 && !AccessFlags.STATIC.isSet(m.getAccessFlags())) fail(key + " is no static stub");
        if (cast >= 0 && firstRegister(body.get(cast)) != parameter(m, 0)) fail(key + " casts something other than its input");
        return m;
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
                edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(at, was);
            }
        }
        if (fallback && total > 0) {
            Method method = actual(hook);
            if (method != null) fallback(method, original);
        }
        return total;
    }

    /** The instruction a branch at [at] lands on, or -1 when it lands between instructions. */
    static int branchTarget(Layout code, int at) {
        return code.addresses.indexOf(code.addresses.get(at) + ((OffsetInstruction) code.instructions.get(at)).getCodeOffset());
    }

    /** What Pinterest's API field builder logs for a field list type it has no fields for. */
    static final String UNSUPPORTED_FIELDS = "Provided ApiFieldType is not supported";
    static final String BUILDER_TEXT = "Ljava/lang/StringBuilder;->toString()Ljava/lang/String;";
    static final Set<Opcode> ENDS = Set.of(Opcode.RETURN_OBJECT, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_VOID, Opcode.THROW);

    /**
     * Where the API field builder makes the list its last return answers, the result of its last
     * StringBuilder toString, or -1 when a write of the type it was handed could reach that point:
     * each such write has to run straight on to a return of its own, with no try block around.
     */
    int fieldsMade(Method m, List<Instruction> body) {
        if (m.getImplementation().getTryBlocks().iterator().hasNext()) return -1;
        int type = parameter(m, 0), exit = -1, made = -1;
        for (int at = 0; at < body.size(); at++) if (body.get(at).getOpcode() == Opcode.RETURN_OBJECT) exit = at;
        if (exit < 1) return -1;
        int text = firstRegister(body.get(exit));
        for (int at = exit - 1; at >= 1 && made < 0; at--) {
            if (body.get(at).getOpcode() == Opcode.MOVE_RESULT_OBJECT && body.get(at - 1).getOpcode() == Opcode.INVOKE_VIRTUAL
                    && BUILDER_TEXT.equals(String.valueOf(reference(body.get(at - 1))))) made = at;
        }
        if (made < 0 || text == type || firstRegister(body.get(made)) != text) return -1;
        for (int at = made + 1; at < exit; at++) if (writes(body.get(at), text)) return -1;
        for (int write = 0; write < body.size(); write++) {
            if (!writes(body.get(write), type)) continue;
            int end = write;
            while (end < body.size() && !ENDS.contains(body.get(end).getOpcode())) {
                if (body.get(end) instanceof OffsetInstruction) return -1;
                end++;
            }
            if (end == body.size() || made >= write && made <= end) return -1;
        }
        return made;
    }

    /** True when the instruction writes [register], alone or as the high half of a wide pair. */
    static boolean writes(Instruction i, int register) {
        if (!i.getOpcode().setsRegister() || !(i instanceof OneRegisterInstruction)) return false;
        int target = ((OneRegisterInstruction) i).getRegisterA();
        return target == register || i.getOpcode().setsWideRegister() && target + 1 == register;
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

    /** True when [i] reads [register] as a value or as a call or array argument. */
    static boolean readsRegister(Instruction i, int register) {
        for (int[] read : valueReads(i)) if (read[0] == register || read[1] == 'W' && read[0] + 1 == register) return true;
        if (i instanceof FiveRegisterInstruction || i instanceof RegisterRangeInstruction)
            for (int argument : invokeRegisters(i)) if (argument == register) return true;
        return false;
    }

    /** True when no path from [from], a handler included, reads [register] before writing it. */
    static boolean unread(FeatureFlow graph, List<Instruction> body, int from, int register) {
        BitSet seen = new BitSet();
        Deque<Integer> work = new ArrayDeque<>(List.of(from));
        if (from > 0) work.addAll(graph.handlers.get(from - 1));
        while (!work.isEmpty()) {
            int k = work.poll();
            if (seen.get(k)) continue;
            seen.set(k);
            if (readsRegister(body.get(k), register)) return false;
            work.addAll(graph.handlers.get(k));
            if (!writes(body.get(k), register)) work.addAll(graph.normal.get(k));
        }
        return true;
    }

    /** True when [target] can run after some write to [register], along a branch, a loop or a handler. */
    static boolean reachedAfterWrite(FeatureFlow graph, List<Instruction> body, int register, int target) {
        BitSet seen = new BitSet();
        Deque<Integer> work = new ArrayDeque<>();
        for (int k = 0; k < body.size(); k++) if (writes(body.get(k), register)) work.addAll(graph.normal.get(k));
        while (!work.isEmpty()) {
            int k = work.poll();
            if (k == target) return true;
            if (seen.get(k)) continue;
            seen.set(k);
            work.addAll(graph.normal.get(k));
            work.addAll(graph.handlers.get(k));
        }
        return false;
    }

    /** True when one of [f]'s annotations names it [json], the way Pinterest's models name their JSON. */
    static boolean jsonNamed(Field f, String json) {
        for (var annotation : f.getAnnotations()) for (var element : annotation.getElements())
            if (element.getName().equals("value") && element.getValue() instanceof StringEncodedValue value && value.getValue().equals(json)) return true;
        return false;
    }

    static final String FIND_VIEW = "Landroid/view/View;->findViewById(I)Landroid/view/View;";
    static final String GET_CLASS = "Ljava/lang/Object;->getClass()Ljava/lang/Class;";
    static final Set<Opcode> MOVE_OBJECTS = Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);

    /** Where a closeup button is handed over: in front of clean instruction [at] of [method], with [register]. */
    record ButtonSite(Method method, int at, int register, String view, boolean found, String hook) {}

    static final String CLOSEUP_MODULE = "Lcom/pinterest/activity/pin/view/modules/PinCloseupBaseModule;",
            TITLE_CHEVRON_ID = "closeup_metadata_expand_chevron", HOLISTIC_METADATA = "android_closeup_holistic_metadata";

    static boolean readsFlag(Instruction i, String flag) {
        return i.getOpcode() == Opcode.IGET_BOOLEAN && String.valueOf(reference(i)).equals(flag);
    }

    /** Adds each site where [id]'s button is found or built to [sites]. True when there's at least one. */
    boolean buttonSites(String id, String hook, List<ButtonSite> sites) {
        int before = sites.size();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            List<Instruction> body = instructions(m);
            List<Integer> reads = new ArrayList<>();
            for (int k = 0; k < body.size(); k++) if (readsId(body.get(k), id)) reads.add(k);
            if (reads.isEmpty()) continue;
            List<ButtonSite> found = new ArrayList<>();
            for (int k : reads) {
                ButtonSite site = foundButton(m, body, k, hook);
                if (site != null) found.add(site);
            }
            if (!found.isEmpty()) { sites.addAll(found); continue; }
            List<Integer> returns = new ArrayList<>();
            for (int k = 0; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.RETURN_OBJECT) returns.add(k);
            String type = m.getReturnType();
            if (returns.size() == 1 && clean.classes.containsKey(type) && frameworkView(type)) {
                int at = returns.get(0), button = firstRegister(body.get(at));
                if (tiedToId(body, reads, button)) { sites.add(new ButtonSite(m, at, button, type, false, hook)); continue; }
            }
            constructedButtons(m, body, reads, hook, sites);
        }
        return sites.size() > before;
    }

    /**
     * Built in place: one of the APK's own framework views constructed from an argument whose own
     * constructor took the id (the second closeup's lens in 14.40.0). The hook goes right after the
     * view's constructor and, like a found button's, is reached only from there.
     */
    void constructedButtons(Method m, List<Instruction> body, List<Integer> reads, String hook, List<ButtonSite> sites) {
        Set<Integer> ids = new HashSet<>(), holders = new HashSet<>();
        for (int k : reads) ids.add(firstRegister(body.get(k)));
        for (int k = reads.get(0) + 1; k < body.size(); k++) {
            Instruction call = body.get(k);
            if (!(call instanceof FiveRegisterInstruction || call instanceof RegisterRangeInstruction)
                    || !(reference(call) instanceof MethodReference method) || !method.getName().equals("<init>")) continue;
            List<Integer> registers = callRegisters(call);
            if (registers.isEmpty()) continue;
            List<Integer> passed = registers.subList(1, registers.size());
            if (passed.stream().anyMatch(ids::contains)) { holders.add(registers.get(0)); continue; }
            if (passed.stream().noneMatch(holders::contains)) continue;
            String type = method.getDefiningClass();
            if (clean.classes.containsKey(type) && frameworkView(type)) sites.add(new ButtonSite(m, k + 1, registers.get(0), type, true, hook));
        }
    }

    /** The view in [button] takes the id: setId with it, or a constructor argument whose own constructor took it. */
    static boolean tiedToId(List<Instruction> body, List<Integer> reads, int button) {
        Set<Integer> ids = new HashSet<>(), holders = new HashSet<>();
        for (int k : reads) ids.add(firstRegister(body.get(k)));
        // [reads] come in body order, so the first is the earliest.
        for (int k = reads.get(0) + 1; k < body.size(); k++) {
            Instruction call = body.get(k);
            if (!(call instanceof FiveRegisterInstruction || call instanceof RegisterRangeInstruction)
                    || !(reference(call) instanceof MethodReference method)) continue;
            List<Integer> registers = callRegisters(call);
            if (registers.isEmpty()) continue;
            List<Integer> passed = registers.subList(1, registers.size());
            boolean takesId = passed.stream().anyMatch(ids::contains);
            if (method.getName().equals("setId") && method.getParameterTypes().size() == 1
                    && method.getParameterTypes().get(0).toString().equals("I") && registers.get(0) == button && takesId) return true;
            if (!method.getName().equals("<init>")) continue;
            if (takesId) holders.add(registers.get(0));
            if (registers.get(0) == button && passed.stream().anyMatch(holders::contains)) return true;
        }
        return false;
    }

    static boolean readsId(Instruction i, String id) {
        return i.getOpcode() == Opcode.SGET && reference(i) instanceof FieldReference f && f.getName().equals(id) && f.getType().equals("I");
    }

    ButtonSite foundButton(Method m, List<Instruction> body, int read, String hook) {
        if (read + 2 >= body.size() || !(body.get(read + 1) instanceof FiveRegisterInstruction find)
                || find.getOpcode() != Opcode.INVOKE_VIRTUAL || !FIND_VIEW.equals(String.valueOf(reference(find)))
                || find.getRegisterCount() != 2 || find.getRegisterD() != firstRegister(body.get(read))
                || body.get(read + 2).getOpcode() != Opcode.MOVE_RESULT_OBJECT) return null;
        int button = firstRegister(body.get(read + 2)), next = read + 3;
        if (next < body.size() && body.get(next) instanceof FiveRegisterInstruction check && check.getOpcode() == Opcode.INVOKE_VIRTUAL
                && check.getRegisterCount() == 1 && check.getRegisterC() == button && GET_CLASS.equals(String.valueOf(reference(check)))) next++;
        int copy = button;
        if (next < body.size() && MOVE_OBJECTS.contains(body.get(next).getOpcode())
                && ((TwoRegisterInstruction) body.get(next)).getRegisterB() == button) copy = firstRegister(body.get(next++));
        if (next >= body.size() || body.get(next).getOpcode() != Opcode.CHECK_CAST || firstRegister(body.get(next)) != copy) {
            fail(m + " finds the button without casting it to its class");
            return null;
        }
        return new ButtonSite(m, read + 3, button, String.valueOf(reference(body.get(next))), true, hook);
    }

    /** True when the first ancestor of [type] outside the clean target is one of Android's view classes. */
    boolean frameworkView(String type) {
        Set<String> seen = new HashSet<>();
        String at = type;
        while (clean.classes.containsKey(at) && seen.add(at)) at = clean.classes.get(at).getSuperclass();
        return at != null && !at.equals(type) && (at.startsWith("Landroid/view/") || at.startsWith("Landroid/widget/"));
    }

    static String loadedString(Instruction i) {
        return (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO)
                && reference(i) instanceof StringReference s ? s.getString() : null;
    }

    Method inherited(String type, String name, String shape) {
        Set<String> seen = new HashSet<>();
        for (ClassDef cd = clean.classes.get(type); cd != null && seen.add(cd.getType()); cd = clean.classes.get(cd.getSuperclass()))
            for (Method m : cd.getMethods()) if (m.getName().equals(name) && descriptor(m).equals(shape) && m.getImplementation() != null) return m;
        fail("settings lifecycle target is absent: " + type + "->" + name + shape); return null;
    }
}
