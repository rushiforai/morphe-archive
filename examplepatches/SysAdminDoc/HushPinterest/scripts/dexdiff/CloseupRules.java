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
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** The pin page: its rows, buttons, comments, links, colors and gates. */
abstract class CloseupRules extends SettingsRules {
    CloseupRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    void comments(Contract c) {
        String[][] resources = {{"pin_closeup_unified_comments_module", "unified_comments_module_container"},
                {"pin_closeup_new_comments_module", "new_comments_module_container"}};
        // The unified module folds through the comments hooks. The new module shows only one quoted
        // comment, so it folds through the preview hooks, which Hide comments turns on as well.
        String[][] hooks = {{c.strings.get(0), c.strings.get(1)}, {c.strings.get(4), c.strings.get(5)}};
        for (int p = 0; p < resources.length; p++) {
            String[] pair = resources[p];
            List<ClassDef> modules = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                boolean component = false;
                Set<String> fields = new HashSet<>();
                for (Method method : cd.getMethods()) {
                    if (method.getName().equals("getComponentType") && fieldNames(method).contains("PIN_CLOSEUP_COMMENTS")) component = true;
                    fields.addAll(fieldNames(method));
                }
                if (component && fields.containsAll(Arrays.asList(pair))) modules.add(cd);
            }
            ClassDef module = uniqueClass(modules, "comments " + pair[0]);
            if (module == null) continue;
            boolean inherits = false;
            Set<String> visited = new HashSet<>();
            for (String type = module.getSuperclass(); type != null && visited.add(type); ) {
                if (type.equals(c.strings.get(3))) { inherits = true; break; }
                ClassDef parent = clean.classes.get(type); type = parent == null ? null : parent.getSuperclass();
            }
            if (!inherits) fail("comments target does not inherit its dedicated module");
            view(module.getType(), hooks[p][0], hooks[p][1], null);
            // The photo strip folds with the previews only where the unified module holds one, the
            // same test the patch makes before it hooks the strip, so a build without one passes.
            if (p == 0) for (Field field : module.getFields()) if (field.getType().equals(c.strings.get(6))) {
                view(c.strings.get(6), hooks[1][0], hooks[1][1], null);
                break;
            }
        }
        // The preview text inside the unified module is commentPreviews' own views rule, since
        // either switch folds it.
        List<Method> descriptions = new ArrayList<>();
        for (Method method : clean.holding("CommentsZone(isVisible=")) if (method.getName().equals("toString")) descriptions.add(method);
        if (!descriptions.isEmpty()) {
            Method description = unique(descriptions, "comments zone");
            List<Method> constructors = new ArrayList<>();
            if (description != null) for (Method method : clean.classes.get(description.getDefiningClass()).getMethods())
                if (method.getName().equals("<init>") && !method.getParameterTypes().isEmpty() && method.getParameterTypes().get(0).toString().equals("Z")) constructors.add(method);
            Method zone = actual(unique(constructors, "comments zone constructor"));
            if (zone != null) prefix(zone, c.strings.get(2), List.of(parameter(zone, 0)), true);
        }
        capability(c.callee, true);
    }

    /**
     * A closeup module picked by the component type its getComponentType returns, folded through
     * a visibility and measure pair. The patch leaves the module alone, with a warning, when a
     * build has no single module of that type or it doesn't build on the closeup base module, and
     * the flag stays off then.
     */
    void closeupModule(Contract c) {
        List<ClassDef> modules = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            for (Method method : cd.getMethods()) {
                if (method.getName().equals("getComponentType") && method.getParameterTypes().isEmpty()
                        && fieldNames(method).contains(c.strings.get(2))) { modules.add(cd); break; }
            }
        }
        ClassDef module = modules.size() == 1 ? modules.get(0) : null;
        if (module != null && clean.duplicates.contains(module.getType())) { fail(c.strings.get(2) + " module has duplicate clean classes"); return; }
        boolean inherits = false;
        Set<String> visited = new HashSet<>();
        if (module != null) for (String type = module.getSuperclass(); type != null && visited.add(type); ) {
            if (type.equals(c.strings.get(3))) { inherits = true; break; }
            ClassDef parent = clean.classes.get(type); type = parent == null ? null : parent.getSuperclass();
        }
        if (inherits) view(module.getType(), c.strings.get(0), c.strings.get(1), null);
        capability(c.callee, inherits);
    }

    void links(Contract c) {
        int intents = replacement(c.strings.get(0), c.strings.get(1), null, true)
                + replacement(c.strings.get(2), c.strings.get(3), null, true);
        int clipboard = replacement(c.strings.get(4), c.strings.get(5), null, true);
        if (intents + clipboard == 0) fail("link tracking has no outgoing clean text boundary");
        capability(c.callee, intents > 0 && clipboard > 0);
    }

    void analytics(Contract c) {
        Set<String> paths = Set.of("v3/callback/event/", "v3/callback/ping/", "v3/callback/post_install/", "v3/callback/track_funnel/{event}/",
                "v3/register/track_action/{event}/", "v4/log/mobile_perf/", "callback/client_network_error/", "log/", "track/");
        Set<String> covered = new HashSet<>();
        Set<String> wrappers = new HashSet<>();
        for (ClassDef cd : clean.classes.values()) if (AccessFlags.INTERFACE.isSet(cd.getAccessFlags())) for (Method endpoint : cd.getMethods()) {
            String path = null;
            for (var annotation : endpoint.getAnnotations()) for (var element : annotation.getElements())
                if (element.getValue() instanceof StringEncodedValue && paths.contains(((StringEncodedValue) element.getValue()).getValue()))
                    path = ((StringEncodedValue) element.getValue()).getValue();
            if (path == null) continue;
            List<Method> candidates = new ArrayList<>();
            ClassDef analytics = patched.classes.get(BASE + "privacy/Analytics;");
            if (analytics != null) for (Method method : analytics.getMethods()) if (method.getName().startsWith("hushUpload")
                    && callSites(instructions(method), endpoint.toString()).size() == 1) candidates.add(method);
            if (candidates.size() != 1) { fail(endpoint + " has " + candidates.size() + " generated wrappers, expected 1"); continue; }
            Method wrapper = candidates.get(0);
            wrappers.add(wrapper.toString());
            List<CharSequence> parameters = new ArrayList<>(); parameters.add(endpoint.getDefiningClass()); parameters.addAll(endpoint.getParameterTypes());
            if (!wrapper.getParameterTypes().equals(parameters) || !wrapper.getReturnType().equals(endpoint.getReturnType())) fail(wrapper + " does not preserve its endpoint signature");
            int count = replacement(endpoint.toString(), wrapper.toString(), null, false);
            if (count > 0) covered.add(path);
            wrapperFallback(wrapper, endpoint, c.strings.get(3));
        }
        if (!covered.equals(paths)) { Set<String> missing = new TreeSet<>(paths); missing.removeAll(covered); fail("analytics has uncovered endpoint paths " + missing); }
        ClassDef analytics = patched.classes.get(BASE + "privacy/Analytics;");
        if (analytics != null) for (Method method : analytics.getMethods()) if (method.getName().startsWith("hushUpload") && !wrappers.contains(method.toString())) fail("analytics has an unrelated or duplicated wrapper " + method);
        int sdk = replacement(c.strings.get(1), c.strings.get(2), "Lcom/appsflyer/", true);
        if (sdk == 0) fail("analytics has no clean AppsFlyer transport");
        int crashes = replacement(c.strings.get(1), c.strings.get(2), "Lcom/bugsnag/", false);
        if (crashes == 0) fail("analytics has no clean Bugsnag transport");
        boolean engage = engageGateway(c.strings.get(4));
        List<ClassDef> tags = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            Set<String> fields = new HashSet<>(); for (Field f : cd.getFields()) fields.add(f.getName());
            if ("Ljava/lang/Enum;".equals(cd.getSuperclass()) && fields.containsAll(Set.of("TAG_APPSFLYER_INIT", "TAG_FIREBASE_ANALYTICS_INIT"))) tags.add(cd);
        }
        ClassDef tag = uniqueClass(tags, "analytics task tags");
        List<Method> tasks = new ArrayList<>();
        Field tagField = null;
        if (tag != null) for (ClassDef cd : clean.classes.values()) {
            boolean runnable = false; Field identity = null;
            for (Field field : cd.getFields()) {
                if (field.getType().equals("Ljava/lang/Runnable;")) runnable = true;
                if (field.getType().equals(tag.getType()) && !AccessFlags.STATIC.isSet(field.getAccessFlags())) identity = field;
            }
            if (!runnable || identity == null) continue;
            for (Method method : cd.getMethods()) if (!method.getName().equals("<init>") && !AccessFlags.STATIC.isSet(method.getAccessFlags())
                    && descriptor(method).equals("()V") && namedCalls(method, "put", "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;").size() > 0) {
                tasks.add(method); tagField = identity;
            }
        }
        Method task = actual(unique(tasks, "analytics task dispatch"));
        if (task != null) {
            List<Instruction> body = instructions(task);
            if (body.isEmpty() || body.get(0).getOpcode() != Opcode.IGET_OBJECT || !String.valueOf(tagField).equals(String.valueOf(reference(body.get(0))))
                    || ((TwoRegisterInstruction) body.get(0)).getRegisterB() != parameter(task, -1)) fail("analytics task guard reads the wrong task identity");
            else guard(task, c.strings.get(0), 0, List.of(firstRegister(body.get(0))), 1, false, false);
        }
        capability(c.callee, covered.equals(paths) && sdk > 0 && crashes > 0 && engage && task != null);
    }

    static final String CLOSEUP_BACK_ID = "closeup_back_button", CLOSEUP_LENS_ID = "flashlight_search_button",
            CLOSEUP_CAROUSEL_LENS_ID = "carousel_flashlight_button";

    /**
     * The closeup's back arrow and visual search (lens) buttons. Every clean method reading the R
     * field named for a button's id hands the button over where the patch finds it. Found: the id,
     * findViewById with it and move-result-object, then the hook with that register, reached only
     * from the move-result, and the check-cast after it, past a getClass null check, on the button
     * or a move-object copy of it, names the button's class. The picture carousel's lens is found
     * the same way when the build has one. Built: a method answering one of the APK's own framework views through a
     * single return-object, with the hook on the answered register as the only way into the
     * return. Constructed: see constructedButtons. Each button class then gains, or starts its own, setVisibility with the visibility
     * hook taking the view and the request and answering into the request.
     */
    void closeupButtons(Contract c) {
        String backHook = c.strings.get(0), lensHook = c.strings.get(1), visibilityHook = c.strings.get(2);
        List<ButtonSite> sites = new ArrayList<>();
        boolean back = buttonSites(CLOSEUP_BACK_ID, backHook, sites), lens = buttonSites(CLOSEUP_LENS_ID, lensHook, sites);
        if (!back) fail("nothing finds the closeup's back arrow");
        if (!lens) fail("nothing builds the closeup's visual search button");
        buttonSites(CLOSEUP_CAROUSEL_LENS_ID, lensHook, sites);
        Map<Method, List<ButtonSite>> byMethod = new LinkedHashMap<>();
        for (ButtonSite site : sites) byMethod.computeIfAbsent(site.method(), k -> new ArrayList<>()).add(site);
        boolean handed = back && lens;
        for (Map.Entry<Method, List<ButtonSite>> entry : byMethod.entrySet()) {
            Method m = actual(entry.getKey());
            List<ButtonSite> here = entry.getValue();
            here.sort((a, b) -> Integer.compare(a.at(), b.at()));
            for (String hook : List.of(backHook, lensHook)) {
                long expected = here.stream().filter(s -> s.hook().equals(hook)).count();
                if (expected > 0) calls(m, hook, (int) expected);
            }
            if (m == null) { handed = false; continue; }
            List<Instruction> body = instructions(m), was = instructions(entry.getKey());
            // Pin under the status bar hands a pin page's view over first thing in its onViewCreated
            // (windowWatch checks that call), one instruction ahead of every button there.
            int shift = !body.isEmpty() && PIN_PAGE_HOOK.equals(String.valueOf(reference(body.get(0)))) ? 1 : 0;
            for (int n = 0; n < here.size(); n++) {
                ButtonSite site = here.get(n);
                int at = site.at() + n + shift;
                boolean placed = at + 1 < body.size() && site.hook().equals(String.valueOf(reference(body.get(at))))
                        && arguments(body.get(at)).equals(List.of(site.register()))
                        && body.get(at + 1).getOpcode() == was.get(site.at()).getOpcode()
                        && onlyFrom(m, at + 1, at) && (!site.found() || onlyFrom(m, at, at - 1));
                if (!placed) { fail(site.hook() + " doesn't hand over the button in front of instruction " + site.at() + " of " + m); handed = false; }
                else remove(m, at, at + 1);
            }
        }
        Set<String> views = new TreeSet<>();
        for (ButtonSite site : sites) views.add(site.view());
        boolean held = !sites.isEmpty() && holdsVisibility(views, visibilityHook);
        capability(c.callee, handed && held);
    }

    /** Each closeup button class already checked, and whether it held, so a class several switches share is checked once. */
    final Map<String, Boolean> heldViews = new HashMap<>();

    /**
     * Each of [types] gains, or starts its own, setVisibility with the visibility hook taking the
     * view and the request and answering into the request.
     */
    boolean holdsVisibility(Collection<String> types, String hook) {
        boolean held = true;
        for (String type : types) {
            if (!heldViews.containsKey(type)) heldViews.put(type, holdsVisibility(type, hook));
            held &= heldViews.get(type);
        }
        return held;
    }

    boolean holdsVisibility(String type, String hook) {
        ClassDef cd = clean.classes.get(type);
        if (cd == null || !frameworkView(type) || !canOverride(type, "setVisibility", "(I)V")) {
            fail("the button class " + type + " isn't a view whose setVisibility can be overridden"); return false;
        }
        Method m = actual(type + "->setVisibility(I)V");
        List<Integer> calls = calls(m, hook, 1);
        if (m == null || calls.size() != 1) return false;
        List<Instruction> body = instructions(m);
        boolean prefix = calls.get(0) == 0 && body.size() > 2
                && arguments(body.get(0)).equals(List.of(parameter(m, -1), parameter(m, 0)))
                && isMoveResult(body.get(1).getOpcode()) && firstRegister(body.get(1)) == parameter(m, 0);
        if (!prefix) { fail(hook + " does not pass the button and its request, in place, first in " + m); return false; }
        remove(m, 0, 2);
        inherited(cd, m, "setVisibility", "(I)V");
        return true;
    }

    static final String PIN_PAGE_HOOK = BASE + "ui/AmoledBlack;->pinPage(Landroid/view/View;)V";
    static final String CLOSEUP_REMIX_ID = "collages_remix_closeup_button", CLOSEUP_COMMENTS_ID = "action_module_comments_icon",
            CLOSEUP_VISIT_SITE_ID = "clickthrough_button", BUTTON_GROUP = "/GestaltButtonGroup;";
    static final String CLOSEUP_SHUFFLES_LABEL = "shuffles_closeup_made_with_shuffles",
            CLOSEUP_REMIXED_FROM_ID = "collages_remix_attribution_button";

    /**
     * The Made with Shuffles chip: every step reading its label asks a static ()Z-returning
     * check about the pin and adds the chip on a yes. The last such move-result before the label
     * hands its register to the hook, which answers into the same register right after.
     */
    void closeupShuffles(Contract c) {
        String hook = c.strings.get(0);
        boolean placed = false, all = true;
        for (Method old : clean.methods.values()) {
            if (old.getDefiningClass().startsWith(OWN) || old.getImplementation() == null) continue;
            List<Instruction> was = instructions(old);
            int label = -1;
            for (int k = 0; k < was.size() && label < 0; k++) if (readsId(was.get(k), CLOSEUP_SHUFFLES_LABEL)) label = k;
            if (label < 0) continue;
            int answer = -1;
            for (int k = label - 1; k >= 1 && answer < 0; k--) {
                Opcode call = was.get(k - 1).getOpcode();
                if (was.get(k).getOpcode() == Opcode.MOVE_RESULT && (call == Opcode.INVOKE_STATIC || call == Opcode.INVOKE_STATIC_RANGE)
                        && reference(was.get(k - 1)) instanceof MethodReference r && r.getReturnType().equals("Z")) answer = k;
            }
            if (answer < 0) continue;
            Method m = actual(old);
            calls(m, hook, 1);
            List<Instruction> body = m == null ? List.of() : instructions(m);
            int at = m == null ? -1 : sameCall(was, answer - 1, body);
            int register = firstRegister(was.get(answer));
            boolean ok = at >= 0 && at + 3 < body.size() && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                    && firstRegister(body.get(at + 1)) == register
                    && hook.equals(String.valueOf(reference(body.get(at + 2)))) && arguments(body.get(at + 2)).equals(List.of(register))
                    && body.get(at + 3).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 3)) == register
                    && onlyFrom(m, at + 2, at + 1) && onlyFrom(m, at + 3, at + 2);
            if (!ok) { fail(hook + " doesn't take the pin's Made with Shuffles answer right after it's read in " + m); all = false; }
            else { remove(m, at + 2, at + 4); placed = true; }
        }
        capability(c.callee, placed && all);
    }

    /**
     * The Remixed from row under a remixed pin's picture: every step reading its id puts a
     * literal yes or no in a register first, and the first if-eqz above the id that jumps past it
     * tests that. The hook sits on the test's label, so every path that reached the test goes
     * through it, and answers into the tested register.
     */
    void closeupRemixedFrom(Contract c) {
        String hook = c.strings.get(0);
        boolean placed = false, all = true;
        for (Method old : clean.methods.values()) {
            if (old.getDefiningClass().startsWith(OWN) || old.getImplementation() == null) continue;
            List<Instruction> was = instructions(old);
            int id = -1;
            for (int k = 0; k < was.size() && id < 0; k++) if (readsId(was.get(k), CLOSEUP_REMIXED_FROM_ID)) id = k;
            if (id < 0) continue;
            Layout layout = new Layout(old.getImplementation());
            int test = -1;
            for (int k = 0; k < id && test < 0; k++)
                if (was.get(k).getOpcode() == Opcode.IF_EQZ
                        && layout.addresses.get(k) + ((OffsetInstruction) was.get(k)).getCodeOffset() > layout.addresses.get(id)) test = k;
            if (test < 0) continue;
            int register = firstRegister(was.get(test)), answer = -1;
            for (int k = test - 1; k >= 0 && answer < 0; k--)
                if (was.get(k).getOpcode().setsRegister() && was.get(k) instanceof OneRegisterInstruction w && w.getRegisterA() == register) answer = k;
            if (answer < 0 || was.get(answer).getOpcode() != Opcode.CONST_4) continue;
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            List<Instruction> body = m == null ? List.of() : instructions(m);
            int at = sites.size() == 1 ? sites.get(0) : -1;
            boolean ok = at >= 0 && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(register))
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == register
                    && body.get(at + 2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(at + 2)) == register
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
            if (!ok) { fail(hook + " doesn't answer for the Remixed from test, on its label, in " + m); all = false; }
            else { remove(m, at, at + 2); placed = true; }
        }
        capability(c.callee, placed && all);
    }

    /**
     * The Remix button, made by a call (see madeButtons). Right after the call's move-result-object
     * comes the hook with that register, reached only from it, then the clean next instruction.
     * Its class holds its visibility like the other buttons. A build that makes no Remix button, or
     * branches into the spot after it, has no Remix switch.
     */
    void closeupRemix(Contract c) {
        String hook = c.strings.get(0), visibilityHook = c.strings.get(1);
        List<ButtonSite> sites = madeButtons(CLOSEUP_REMIX_ID, hook);
        sites.removeIf(site -> !onlyFrom(site.method(), site.at(), site.at() - 1));
        Map<Method, List<ButtonSite>> byMethod = new LinkedHashMap<>();
        for (ButtonSite site : sites) byMethod.computeIfAbsent(site.method(), k -> new ArrayList<>()).add(site);
        boolean placed = !sites.isEmpty();
        for (Map.Entry<Method, List<ButtonSite>> entry : byMethod.entrySet()) {
            Method old = entry.getKey(), m = actual(old);
            calls(m, hook, entry.getValue().size());
            if (m == null) { placed = false; continue; }
            List<Instruction> was = instructions(old), body = instructions(m);
            for (ButtonSite site : entry.getValue()) {
                // The same call in the built method, wherever other switches' hooks moved it.
                int at = sameCall(was, site.at() - 2, body);
                boolean ok = at >= 0 && at + 3 < body.size() && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && firstRegister(body.get(at + 1)) == site.register()
                        && hook.equals(String.valueOf(reference(body.get(at + 2)))) && arguments(body.get(at + 2)).equals(List.of(site.register()))
                        && body.get(at + 3).getOpcode() == was.get(site.at()).getOpcode()
                        && onlyFrom(m, at + 2, at + 1) && onlyFrom(m, at + 3, at + 2);
                if (!ok) { fail(hook + " doesn't hand over the button made at instruction " + (site.at() - 2) + " of " + m); placed = false; }
                else remove(m, at + 2, at + 3);
            }
        }
        Set<String> views = new TreeSet<>();
        for (ButtonSite site : sites) views.add(site.view());
        capability(c.callee, placed && holdsVisibility(views, visibilityHook));
    }

    /**
     * Every place [id]'s button is made by a call: a clean method other than a constructor, passed
     * the id while its register still holds it, answering one of the APK's own framework views into
     * the move-result-object right after. The hook goes in after that.
     */
    List<ButtonSite> madeButtons(String id, String hook) {
        List<ButtonSite> sites = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            List<Instruction> body = instructions(m);
            for (int k = 0; k < body.size(); k++) {
                if (!readsId(body.get(k), id)) continue;
                int register = firstRegister(body.get(k));
                for (int j = k + 1; j < body.size() - 1; j++) {
                    Instruction call = body.get(j);
                    if ((call instanceof FiveRegisterInstruction || call instanceof RegisterRangeInstruction)
                            && reference(call) instanceof MethodReference target && !target.getName().equals("<init>")
                            && callRegisters(call).contains(register)) {
                        String type = target.getReturnType();
                        if (body.get(j + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && clean.classes.containsKey(type) && frameworkView(type)) {
                            sites.add(new ButtonSite(m, j + 2, firstRegister(body.get(j + 1)), type, true, hook));
                            break;
                        }
                    }
                    if (writes(call, register)) break;
                }
            }
        }
        return sites;
    }

    /** Where [body] has the call clean [was] has at [at]: the same call with the same registers, counted in order. */
    static int sameCall(List<Instruction> was, int at, List<Instruction> body) {
        String key = callKey(was.get(at));
        if (key == null) return -1;
        int ordinal = 0;
        for (int k = 0; k < at; k++) if (key.equals(callKey(was.get(k)))) ordinal++;
        for (int k = 0; k < body.size(); k++)
            if (key.equals(callKey(body.get(k))) && ordinal-- == 0) return k;
        return -1;
    }

    /** An invoke's opcode, target and registers, null for anything else. */
    static String callKey(Instruction i) {
        if (!(i instanceof FiveRegisterInstruction || i instanceof RegisterRangeInstruction) || !(reference(i) instanceof MethodReference)) return null;
        return i.getOpcode() + " " + reference(i) + " " + callRegisters(i);
    }

    /**
     * Rows handed over whole from their constructors. The row under a pin's picture is an APK
     * framework view whose constructor builds the comment button, an APK view whose own
     * constructor reads the comment id and calls setId. For [visit], every APK framework view whose
     * constructor builds a GestaltButtonGroup and a class reading the Visit site id. A row whose
     * constructors have no parentCall is left alone. Right after each row constructor's parent
     * call comes the hook with this, once, reached only from that call. The views the action row's
     * constructors build, or each Visit site row itself, hold their visibility like the buttons,
     * and a row group with a view that can't is left alone.
     */
    void closeupRows(Contract c, boolean visit) {
        String hook = c.strings.get(0), visibilityHook = c.strings.get(1);
        Set<String> marks = new HashSet<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                List<Instruction> body = instructions(m);
                boolean mark = visit ? body.stream().anyMatch(i -> readsId(i, CLOSEUP_VISIT_SITE_ID))
                        : m.getName().equals("<init>") && body.stream().anyMatch(i -> readsId(i, CLOSEUP_COMMENTS_ID))
                                && body.stream().anyMatch(i -> reference(i) instanceof MethodReference r && r.getName().equals("setId")
                                        && r.getParameterTypes().size() == 1 && r.getParameterTypes().get(0).toString().equals("I"));
                if (mark) marks.add(cd.getType());
            }
        }
        if (!visit) marks.removeIf(type -> !frameworkView(type));
        Map<String, List<Method>> rows = new TreeMap<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN) || !frameworkView(cd.getType())) continue;
            for (Method m : cd.getMethods()) {
                if (!m.getName().equals("<init>")) continue;
                List<String> built = newTypes(m);
                if (built.stream().anyMatch(marks::contains) && (!visit || built.stream().anyMatch(t -> t.endsWith(BUTTON_GROUP))))
                    rows.computeIfAbsent(cd.getType(), k -> new ArrayList<>()).add(m);
            }
        }
        rows.values().removeIf(constructors -> !constructors.stream().allMatch(m -> parentCall(m) >= 0));
        Set<String> views = new TreeSet<>();
        if (visit) views.addAll(rows.keySet());
        else for (List<Method> constructors : rows.values()) for (Method m : constructors)
            for (String type : newTypes(m)) if (clean.classes.containsKey(type) && frameworkView(type)) views.add(type);
        if (!views.stream().allMatch(type -> heldViews.containsKey(type) || canOverride(type, "setVisibility", "(I)V"))) {
            rows.clear();
            views.clear();
        }
        boolean placed = !rows.isEmpty();
        for (List<Method> constructors : rows.values()) for (Method old : constructors) {
            Method m = actual(old);
            List<Integer> sites = calls(m, hook, 1);
            if (m == null) { placed = false; continue; }
            Instruction parent = instructions(old).get(parentCall(old));
            int at = sites.size() == 1 ? sites.get(0) : -1;
            boolean ok = at > 0 && parentCall(m) == at - 1
                    && String.valueOf(reference(instructions(m).get(at - 1))).equals(String.valueOf(reference(parent)))
                    && arguments(instructions(m).get(at)).equals(List.of(parameter(m, -1))) && onlyFrom(m, at, at - 1);
            if (!ok) { fail(hook + " doesn't hand over the row right after its parent's constructor in " + m); placed = false; }
            else remove(m, at, at + 1);
        }
        capability(c.callee, placed && holdsVisibility(views, visibilityHook));
    }

    static final String GESTALT_BUTTON = "Lcom/pinterest/gestalt/button/view/GestaltButton;",
            COMPOUND_PADDING = "Landroid/widget/TextView;->setCompoundDrawablePadding(I)V";

    /** The hooks that take a GestaltButton right after it pads its icon, one a patch. */
    static final Set<String> STYLE_HOOKS = Set.of(
            "Lapp/hushpinterest/extension/pinterest/ui/CloseupButtons;->saveButton(Landroid/view/View;)V",
            "Lapp/hushpinterest/extension/pinterest/ui/AmoledBlack;->gestaltButton(Landroid/view/View;)V");

    /** The Save button's size and color, Hide closeup buttons' hook on the button styling. */
    void closeupSaveButton(Contract c) {
        styleHook(c);
    }

    /** Black buttons, AMOLED black's hook on the same styling. */
    void blackButtons(Contract c) {
        styleHook(c);
    }

    static final String SEARCH_GUIDE = "Lcom/pinterest/gestalt/searchGuide/GestaltSearchGuide;";

    /**
     * Black buttons on the chips over search results. The search guide's one instance method
     * taking two of the same look and returning nothing hands the guide, its this, to the hook
     * right before each of its returns, and each return is reached only from its hook.
     */
    void blackSearchGuides(Contract c) {
        String hook = c.strings.get(0);
        ClassDef guide = clean.classes.get(SEARCH_GUIDE);
        List<Method> looks = new ArrayList<>();
        if (guide != null) for (Method m : guide.getMethods()) {
            List<? extends CharSequence> params = m.getParameterTypes();
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null && m.getReturnType().equals("V")
                    && params.size() == 2 && params.get(0).toString().equals(params.get(1).toString())
                    && params.get(0).toString().startsWith("L")) looks.add(m);
        }
        Method look = uniqueIfAny(looks, "The search guide's look method");
        int ends = 0;
        if (look != null) for (Instruction i : instructions(look)) if (i.getOpcode() == Opcode.RETURN_VOID) ends++;
        Method m = actual(look);
        List<Integer> sites = calls(m, hook, ends);
        boolean placed = false;
        if (m != null && ends > 0 && sites.size() == ends) {
            List<Instruction> body = instructions(m);
            int self = parameter(m, -1);
            placed = true;
            for (int at : sites) placed &= at + 1 < body.size() && body.get(at + 1).getOpcode() == Opcode.RETURN_VOID
                    && arguments(body.get(at)).equals(List.of(self)) && onlyFrom(m, at + 1, at);
            if (!placed) fail(hook + " doesn't hand the guide over right before each return of " + m);
            else for (int at : sites) remove(m, at, at + 1);
        }
        capability(c.callee, placed);
    }

    static final String SETTINGS_PROFILE_PREVIEW = "Lcom/pinterest/feature/settings/menu/view/SettingsProfilePreview;",
            CARD_VIEW = "Landroidx/cardview/widget/CardView;",
            SEARCH_BUBBLE_FILL = "rounded_rect_medium_radius_opaque_background",
            SET_BACKGROUND = "Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V";

    /**
     * Black buttons on the account card at the top of Pinterest's settings. The one store of a
     * CardView, cast just before, into the settings profile preview's field is followed by the
     * hook with the stored register, once, reached only from the store, and the instruction after
     * the hook is reached only from it.
     */
    void blackSettingsCard(Contract c) {
        List<Method> stores = new ArrayList<>();
        Map<Method, Integer> storeAt = new HashMap<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                List<Instruction> body = instructions(m);
                for (int k = 1; k < body.size(); k++) {
                    Instruction store = body.get(k), cast = body.get(k - 1);
                    if (store.getOpcode() != Opcode.IPUT_OBJECT || !(reference(store) instanceof FieldReference field)
                            || !field.getDefiningClass().equals(SETTINGS_PROFILE_PREVIEW) || !field.getType().equals(CARD_VIEW)) continue;
                    if (cast.getOpcode() != Opcode.CHECK_CAST || !String.valueOf(reference(cast)).equals(CARD_VIEW)
                            || ((OneRegisterInstruction) cast).getRegisterA() != ((TwoRegisterInstruction) store).getRegisterA()) continue;
                    stores.add(m);
                    storeAt.put(m, k);
                }
            }
        }
        Method old = uniqueIfAny(stores, "The account card store");
        hookAfter(c, old, old == null ? -1 : storeAt.get(old), "store the account card");
    }

    /**
     * Black buttons on the rows of a "Refine your search" list. The one method that reads the
     * rows' rounded shape puts it on the row with setBackground, the first such call after the
     * read, and right after that call comes the hook with the row, once, reached only from the
     * call, and the instruction after the hook is reached only from it.
     */
    void blackSearchBubbles(Contract c) {
        List<Method> builders = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) if (instructions(m).stream().anyMatch(i -> reference(i) instanceof FieldReference f
                    && f.getName().equals(SEARCH_BUBBLE_FILL) && f.getType().equals("I"))) builders.add(m);
        }
        Method old = uniqueIfAny(builders, "The Refine your search row builder");
        int at = -1;
        if (old != null) {
            List<Instruction> body = instructions(old);
            int read = -1;
            for (int k = 0; k < body.size() && read < 0; k++)
                if (reference(body.get(k)) instanceof FieldReference f && f.getName().equals(SEARCH_BUBBLE_FILL)) read = k;
            for (int k = read; k < body.size() && at < 0; k++)
                if (body.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && SET_BACKGROUND.equals(String.valueOf(reference(body.get(k))))) at = k;
        }
        hookAfter(c, old, at, "put the shape on the Refine your search row");
    }

    /**
     * The hook right after [old]'s instruction at [index], with the view that instruction stored
     * or called on: once, reached only from it, the instruction after the hook reached only from
     * the hook. Fails and leaves the capability off when it isn't so.
     */
    void hookAfter(Contract c, Method old, int index, String what) {
        String hook = c.strings.get(0);
        Method m = actual(old);
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && index >= 0 && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            Instruction site = instructions(old).get(index);
            int at = sites.get(0);
            int view = site.getOpcode() == Opcode.IPUT_OBJECT ? ((TwoRegisterInstruction) site).getRegisterA() : callRegisters(site).get(0);
            placed = at > 0 && at + 1 < body.size() && body.get(at - 1).getOpcode() == site.getOpcode()
                    && String.valueOf(reference(body.get(at - 1))).equals(String.valueOf(reference(site)))
                    && arguments(body.get(at)).equals(List.of(view)) && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 1, at);
            if (!placed) fail(hook + " doesn't take the view right after the code that " + what + " in " + m);
            else remove(m, at, at + 1);
        }
        capability(c.callee, placed);
    }

    /**
     * A hook on every GestaltButton's styling. GestaltButton's one instance method taking two of
     * the same style object and returning nothing calls setCompoundDrawablePadding on its this
     * register exactly once, with nothing writing that register before it, no backward branch and
     * no try block. Right after the padding come the styling hooks with that register, in the
     * order their patches left them, each reached only from the one before. The instruction that
     * followed the padding is reached only from the last, so the branch that skips the padding
     * lands on the first hook and runs them all.
     */
    void styleHook(Contract c) {
        String hook = c.strings.get(0);
        ClassDef button = clean.classes.get(GESTALT_BUTTON);
        List<Method> styles = new ArrayList<>();
        Map<Method, Integer> padAt = new HashMap<>();
        if (button != null) for (Method m : button.getMethods()) {
            List<? extends CharSequence> params = m.getParameterTypes();
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null || !m.getReturnType().equals("V")
                    || params.size() != 2 || !params.get(0).toString().equals(params.get(1).toString()) || params.get(0).length() == 1) continue;
            int self = parameter(m, -1);
            List<Instruction> body = instructions(m);
            List<Integer> pads = new ArrayList<>();
            for (int k = 0; k < body.size(); k++) if (COMPOUND_PADDING.equals(String.valueOf(reference(body.get(k))))
                    && callRegisters(body.get(k)).get(0) == self) pads.add(k);
            if (pads.size() != 1) continue;
            boolean kept = m.getImplementation().getTryBlocks().isEmpty();
            for (int k = 0; kept && k < pads.get(0); k++) kept = !writes(body.get(k), self);
            for (Instruction i : body) kept &= !branchesBack(i);
            if (kept) { styles.add(m); padAt.put(m, pads.get(0)); }
        }
        Method style = uniqueIfAny(styles, "the GestaltButton style method that pads its icon on itself");
        Method m = actual(style);
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (style != null && m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m), was = instructions(style);
            int at = sites.get(0), self = parameter(style, -1), pad = padAt.get(style);
            int end = pad + 1;
            boolean run = true;
            while (end < body.size() && STYLE_HOOKS.contains(String.valueOf(reference(body.get(end))))) {
                run &= arguments(body.get(end)).equals(List.of(self)) && (end == pad + 1 || onlyFrom(m, end, end - 1));
                end++;
            }
            placed = run && at > pad && at < end && end < body.size() && COMPOUND_PADDING.equals(String.valueOf(reference(body.get(pad))))
                    && callRegisters(body.get(pad)).get(0) == self
                    && body.get(end).getOpcode() == was.get(pad + 1).getOpcode() && onlyFrom(m, end, end - 1);
            if (!placed) fail(hook + " doesn't hand over the button right after " + style + " pads its icon");
            else remove(m, at, at + 1);
        }
        capability(c.callee, placed);
    }

    static boolean branchesBack(Instruction i) {
        if (i instanceof SwitchPayload payload) return payload.getSwitchElements().stream().anyMatch(e -> e.getOffset() < 0);
        return i instanceof OffsetInstruction branch && branch.getCodeOffset() < 0;
    }

    static List<String> newTypes(Method m) {
        List<String> types = new ArrayList<>();
        for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.NEW_INSTANCE) types.add(String.valueOf(reference(i)));
        return types;
    }

    /**
     * Where the constructor calls its parent's constructor (or another of its own) on its this
     * register, or -1 when it doesn't or something else goes in that register first. D8 may reuse
     * the register once this is dead, so a row is handed over right after that call.
     */
    int parentCall(Method m) {
        if (m.getImplementation() == null) return -1;
        int self = parameter(m, -1);
        ClassDef owner = clean.classes.get(m.getDefiningClass());
        String parent = owner == null ? null : owner.getSuperclass();
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) {
            Instruction i = body.get(at);
            if ((i.getOpcode() == Opcode.INVOKE_DIRECT || i.getOpcode() == Opcode.INVOKE_DIRECT_RANGE) && reference(i) instanceof MethodReference r
                    && r.getName().equals("<init>") && (r.getDefiningClass().equals(parent) || r.getDefiningClass().equals(m.getDefiningClass()))
                    && !callRegisters(i).isEmpty() && callRegisters(i).get(0) == self) return at;
            if (writes(i, self)) return -1;
        }
        return -1;
    }

    static final String SEARCH_LABEL_FLAG = ", isVisualActionAnimated=", SEARCH_GLOW_FLAG = "isGlowAnimationEnabled=",
            SEARCH_IMAGE_TEXT = "search_image";

    /**
     * The lens's Search image label and glow. In the one clean class that reads the lens id,
     * search_image and the closeup state's label flag (see stateFlag), every read of the label or
     * glow flag gains the hook on the read's register, answered back into it, reached only from the
     * read and followed by the original next instruction. A build without that state, its glow flag,
     * a glow read in the builder or a single builder has no label switch, and its flag stays off.
     */
    void closeupSearchLabel(Contract c) {
        String hook = c.strings.get(0);
        Method state = closeupState();
        String flag = state == null ? null : stateFlag(state, SEARCH_LABEL_FLAG, false, ""),
                glow = flag == null ? null : stateFlag(state, SEARCH_GLOW_FLAG, true, flag);
        List<ClassDef> builders = new ArrayList<>();
        if (glow != null) for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            boolean lens = false, text = false, flagged = false;
            for (Method m : cd.getMethods()) for (Instruction i : instructions(m)) {
                lens |= readsId(i, CLOSEUP_LENS_ID);
                text |= readsId(i, SEARCH_IMAGE_TEXT);
                flagged |= readsFlag(i, flag);
            }
            if (lens && text && flagged) builders.add(cd);
        }
        boolean labeled = builders.size() == 1;
        if (labeled) {
            boolean glows = false;
            for (Method m : builders.get(0).getMethods()) for (Instruction i : instructions(m)) glows |= readsFlag(i, glow);
            labeled = glows;
        }
        if (labeled) for (Method old : builders.get(0).getMethods()) {
            List<Instruction> was = instructions(old);
            List<Integer> reads = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (readsFlag(was.get(k), flag) || readsFlag(was.get(k), glow)) reads.add(k);
            if (reads.isEmpty()) continue;
            Method m = actual(old);
            calls(m, hook, reads.size());
            if (m == null) { labeled = false; continue; }
            List<Instruction> body = instructions(m);
            // The n-th read in the built method, wherever another switch's hooks moved it.
            List<Integer> built = new ArrayList<>();
            for (int k = 0; k < body.size(); k++) if (readsFlag(body.get(k), flag) || readsFlag(body.get(k), glow)) built.add(k);
            if (built.size() != reads.size()) { fail(m + " reads the label and glow flags " + built.size() + " times, not " + reads.size()); labeled = false; continue; }
            for (int n = 0; n < reads.size(); n++) {
                int read = reads.get(n), at = built.get(n), register = ((TwoRegisterInstruction) was.get(read)).getRegisterA();
                boolean placed = at + 3 < body.size() && read + 1 < was.size()
                        && ((TwoRegisterInstruction) body.get(at)).getRegisterA() == register
                        && hook.equals(String.valueOf(reference(body.get(at + 1)))) && arguments(body.get(at + 1)).equals(List.of(register))
                        && isMoveResult(body.get(at + 2).getOpcode()) && firstRegister(body.get(at + 2)) == register
                        && body.get(at + 3).getOpcode() == was.get(read + 1).getOpcode()
                        && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
                if (!placed) { fail(hook + " doesn't answer the label or glow flag read at instruction " + read + " of " + m); labeled = false; }
                else remove(m, at + 1, at + 3);
            }
        }
        capability(c.callee, labeled);
    }

    /** The closeup state's toString, the single one naming isVisualActionAnimated, or null. */
    Method closeupState() {
        List<Method> described = new ArrayList<>();
        for (Method m : clean.holding(SEARCH_LABEL_FLAG)) if (m.getName().equals("toString") && m.getParameterTypes().isEmpty()) described.add(m);
        return described.size() == 1 ? described.get(0) : null;
    }

    /**
     * The first boolean other than [not] that [state] reads after the first string equal to [name]
     * (ending in it, with [suffix]), as a field descriptor, or null when there's no such string or
     * the read isn't the state's own.
     */
    String stateFlag(Method state, String name, boolean suffix, String not) {
        List<Instruction> body = instructions(state);
        int named = -1;
        for (int k = 0; k < body.size() && named < 0; k++)
            if (reference(body.get(k)) instanceof StringReference s && (suffix ? s.getString().endsWith(name) : s.getString().equals(name))) named = k;
        if (named < 0) return null;
        for (int k = named + 1; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.IGET_BOOLEAN) {
            FieldReference f = (FieldReference) reference(body.get(k));
            if (f.toString().equals(not)) continue;
            return f.getDefiningClass().equals(state.getDefiningClass()) && f.getType().equals("Z") ? f.toString() : null;
        }
        return null;
    }

    /**
     * The closeup title module taking its pin: the one clean instance updatePin(pin) of a closeup
     * module that checks the holistic metadata experiment, in a class whose constructor builds the
     * title row (a view whose own constructor reads the chevron's id) and adds a view. The hook
     * opens the method, a range call on the module and the pin, the frame's last two registers, with
     * only the other hook writing the same line allowed ahead of it.
     */
    void postedDate(Contract c) {
        String hook = c.strings.get(0);
        List<Method> updates = new ArrayList<>();
        for (Method m : clean.holding(HOLISTIC_METADATA)) {
            if (!m.getName().equals("updatePin") || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getReturnType().equals("V")
                    || m.getParameterTypes().size() != 1) continue;
            ClassDef owner = clean.classes.get(m.getDefiningClass());
            if (owner != null && CLOSEUP_MODULE.equals(owner.getSuperclass()) && buildsTitleRow(owner)) updates.add(m);
        }
        Method m = actual(unique(updates, "closeup title module"));
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int registers = m.getImplementation().getRegisterCount();
            placed = true;
            for (int at = 0; at <= sites.get(0); at++) {
                Instruction i = body.get(at);
                placed &= i.getOpcode() == Opcode.INVOKE_STATIC_RANGE && arguments(i).equals(List.of(registers - 2, registers - 1))
                        && String.valueOf(reference(i)).startsWith(OWN + "pinterest/ui/PostedDate;->");
            }
            if (!placed) fail(hook + " isn't among the first calls, on the module and its pin, in " + m);
            else remove(m, sites.get(0), sites.get(0) + 1);
        }
        capability(c.callee, placed);
    }

    /** One of the hooks that get the last word on whether a closeup module shows for its pin. */
    static boolean closeupGateCall(Instruction i) {
        String target = String.valueOf(reference(i));
        return target.startsWith(OWN) && target.endsWith("(Landroid/view/View;I)I");
    }

    /**
     * A closeup module asks itself whether it shows for its pin in the base class's updatePin, and
     * the hook rewrites that answer in place, on the module and the answer's own register. Other
     * hooks of the same shape may sit between it and Pinterest's call.
     */
    boolean closeupGatePlaced(String hook) {
        List<Method> updates = new ArrayList<>();
        ClassDef base = clean.classes.get(CLOSEUP_MODULE);
        if (base != null) for (Method m : base.getMethods()) if (m.getName().equals("updatePin") && m.getReturnType().equals("V")
                && m.getParameterTypes().size() == 1 && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null)
            updates.add(m);
        Method m = actual(unique(updates, "closeup module's updatePin"));
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return false;
        List<Instruction> body = instructions(m);
        int at = sites.get(0), back = at - 1;
        while (back >= 2 && closeupGateCall(body.get(back - 1))) back -= 2;
        boolean placed = back >= 1 && at + 1 < body.size() && body.get(back).getOpcode() == Opcode.MOVE_RESULT
                && reference(body.get(back - 1)) instanceof MethodReference ask && ask.getName().equals("shouldShowForPin")
                && ask.getReturnType().equals("Z") && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                && firstRegister(body.get(at + 1)) == firstRegister(body.get(back))
                && arguments(body.get(at)).equals(List.of(parameter(m, -1), firstRegister(body.get(back))));
        if (!placed) { fail(hook + " doesn't rewrite the module's own answer in " + m); return false; }
        remove(m, at, at + 2);
        return true;
    }

    void closeupGate(Contract c) {
        capability(c.callee, closeupGatePlaced(c.strings.get(0)));
    }

    /**
     * Let the screen sleep (#47): every View.setKeepScreenOn, Window.addFlags and Window.setFlags
     * call in Pinterest goes to its hook on the same registers and in the same spot. A pin page
     * with a video holds its whole window on through addFlags. Each hook makes Pinterest's call
     * itself, with Pinterest's value whenever its switch is off.
     */
    void screenSleep(Contract c) {
        int total = 0;
        for (int pair = 0; pair < SCREEN_HOLDS.size(); pair++) {
            String original = SCREEN_HOLDS.get(pair), hook = c.strings.get(pair);
            int found = 0;
            for (ClassDef cd : clean.classes.values()) for (Method method : cd.getMethods()) {
                if (method.getImplementation() == null || cd.getType().startsWith("Lapp/hushpinterest/extension/")) continue;
                List<Instruction> was = instructions(method);
                List<Integer> holds = callSites(was, original);
                if (holds.isEmpty()) continue;
                found += holds.size();
                Method m = actual(method);
                List<Integer> hooked = calls(m, hook, holds.size());
                if (m == null) continue;
                List<Instruction> body = instructions(m);
                if (!callSites(body, original).isEmpty()) fail(hook + " left a screen hold in " + m);
                for (int n = 0; n < Math.min(hooked.size(), holds.size()); n++) {
                    Instruction old = was.get(holds.get(n));
                    if (!hooked.get(n).equals(holds.get(n))) fail(hook + " moved a screen hold in " + m);
                    if (!arguments(body.get(hooked.get(n))).equals(arguments(old))) fail(hook + " changed its argument registers in " + m);
                    edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(hooked.get(n), old);
                }
            }
            if (found > 0) {
                Method stand = actual(hook);
                if (stand != null) fallback(stand, original);
            }
            total += found;
        }
        capability(c.callee, total > 0);
    }

    /** The ring's one method taking a size and a screen position asks the hook first and stops on yes. */
    void highlightRing(Contract c) {
        List<Method> places = new ArrayList<>();
        ClassDef ring = clean.classes.get("Lcom/pinterest/education/view/EducationPulsarView;");
        if (ring != null) for (Method m : ring.getMethods()) if (descriptor(m).equals("(II[I)V")
                && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null) places.add(m);
        Method m = actual(unique(places, "the highlight ring's placement"));
        guard(m, c.strings.get(0), 0, List.of(), 0, false, false);
        capability(c.callee, m != null);
    }

    /**
     * The lens button is the one class building the one subclass of ImageStack. Each of the two pin
     * pages hands it the pin and reads the pin's crops through one static call, and the hook takes
     * every such result right where it lands and puts its answer back in the same register.
     */
    void visualSearchThumbnails(Contract c) {
        String hook = c.strings.get(0);
        List<ClassDef> stacks = new ArrayList<>();
        for (ClassDef cd : clean.classes.values())
            if ("Lcom/pinterest/design/components/images/ImageStack;".equals(cd.getSuperclass())) stacks.add(cd);
        ClassDef stack = uniqueClass(stacks, "the lens button's stack");
        ClassDef button = null;
        if (stack != null) {
            List<ClassDef> buttons = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                boolean builds = false;
                for (Method m : cd.getMethods()) {
                    if (m.getImplementation() == null) continue;
                    for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.NEW_INSTANCE
                            && reference(i) instanceof TypeReference t && t.getType().equals(stack.getType())) builds = true;
                }
                if (builds) buttons.add(cd);
            }
            button = uniqueClass(buttons, "the lens button");
        }
        boolean placed = button != null;
        int pages = 0;
        if (button != null) for (ClassDef cd : clean.classes.values()) for (Method page : cd.getMethods()) {
            if (!page.getReturnType().equals("V") || page.getParameterTypes().size() != 1 || page.getImplementation() == null
                    || AccessFlags.STATIC.isSet(page.getAccessFlags())) continue;
            String pin = page.getParameterTypes().get(0).toString();
            List<Instruction> was = instructions(page);
            boolean hands = false;
            List<Integer> reads = new ArrayList<>();
            for (int at = 0; at < was.size(); at++) {
                if (!(reference(was.get(at)) instanceof MethodReference r) || r.getParameterTypes().size() != 1
                        || !r.getParameterTypes().get(0).toString().equals(pin)) continue;
                if (r.getDefiningClass().equals(button.getType()) && r.getReturnType().equals("V")) hands = true;
                if (isStaticInvoke(was.get(at).getOpcode()) && r.getReturnType().equals("Ljava/util/ArrayList;")
                        && at + 1 < was.size() && was.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT) reads.add(at);
            }
            if (!hands || reads.isEmpty()) continue;
            pages++;
            Method m = actual(page);
            List<Integer> sites = calls(m, hook, reads.size());
            if (m == null || sites.size() != reads.size()) { placed = false; continue; }
            List<Instruction> body = instructions(m);
            for (int n = 0; n < sites.size(); n++) {
                int at = sites.get(n);
                boolean right = at == reads.get(n) + 2 + 2 * n && at + 1 < body.size()
                        && body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && body.get(at).getOpcode() == Opcode.INVOKE_STATIC_RANGE
                        && arguments(body.get(at)).equals(List.of(firstRegister(body.get(at - 1))))
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && firstRegister(body.get(at + 1)) == firstRegister(body.get(at - 1));
                if (!right) { fail(hook + " doesn't take the crops where they land in " + m); placed = false; continue; }
                remove(m, at, at + 2);
            }
        }
        if (button != null && pages != 2) { fail("the lens button is set up by " + pages + " pin pages, expected 2"); placed = false; }
        capability(c.callee, placed);
    }

    /** The related pins list's own answer to the question its loadData opens with, or null. */
    Method relatedListGate(String list) {
        Method load = null;
        for (String type = list; type != null && load == null; ) {
            ClassDef cd = clean.classes.get(type);
            if (cd == null) break;
            for (Method m : cd.getMethods()) if (m.getName().equals("loadData") && descriptor(m).equals("()V")
                    && m.getImplementation() != null) load = m;
            type = cd.getSuperclass();
        }
        if (load == null) { fail(list + " has no loadData"); return null; }
        if (!(reference(instructions(load).get(0)) instanceof MethodReference ask) || !ask.getReturnType().equals("Z")
                || !ask.getParameterTypes().isEmpty()) { fail(load + " doesn't open by asking whether there's more"); return null; }
        List<Method> gates = new ArrayList<>();
        ClassDef owner = clean.classes.get(list);
        if (owner != null) for (Method m : owner.getMethods()) if (m.getName().equals(ask.getName()) && descriptor(m).equals("()Z")
                && m.getImplementation() != null && !AccessFlags.STATIC.isSet(m.getAccessFlags())) gates.add(m);
        return unique(gates, "the related pins list's answer");
    }

    /**
     * Fold related pins (#46): the list only the pin page presenters build answers "nothing more to
     * load" while folded, ahead of its own answer. Each presenter hands itself over first thing in
     * addDataSources, and the closeup module's answer passes through the hook that places the arrow.
     */
    void relatedPinsFold(Contract c) {
        String folded = c.strings.get(0), bind = c.strings.get(1);
        List<Method> presenters = new ArrayList<>();
        Set<String> lists = new HashSet<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            String list = null;
            for (Method m : cd.getMethods()) if (m.getName().equals("getRelatedPinsPagedList") && m.getParameterTypes().isEmpty()
                    && m.getImplementation() != null && !AccessFlags.SYNTHETIC.isSet(m.getAccessFlags())
                    && !AccessFlags.BRIDGE.isSet(m.getAccessFlags())) list = m.getReturnType();
            if (list == null) continue;
            boolean adds = false;
            for (Method m : cd.getMethods()) if (m.getName().equals("addDataSources") && m.getReturnType().equals("V")
                    && m.getParameterTypes().size() == 1 && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null) {
                presenters.add(m);
                adds = true;
            }
            if (adds) lists.add(list);
        }
        boolean placed = !presenters.isEmpty() && lists.size() == 1;
        if (!placed) fail("the pin page presenters don't share one related pins list");
        Method gate = placed ? actual(relatedListGate(lists.iterator().next())) : null;
        List<Integer> sites = calls(gate, folded, 1);
        if (gate == null || sites.size() != 1) placed = false;
        else {
            List<Instruction> body = instructions(gate);
            Layout layout = new Layout(gate.getImplementation());
            boolean right = sites.get(0) == 0 && body.size() > 5 && arguments(body.get(0)).isEmpty()
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT && body.get(2).getOpcode() == Opcode.IF_EQZ
                    && body.get(3).getOpcode() == Opcode.CONST_4 && body.get(4).getOpcode() == Opcode.RETURN
                    && firstRegister(body.get(2)) == firstRegister(body.get(1))
                    && firstRegister(body.get(3)) == firstRegister(body.get(1))
                    && firstRegister(body.get(4)) == firstRegister(body.get(1))
                    && ((WideLiteralInstruction) body.get(3)).getWideLiteral() == 0
                    && layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() == layout.addresses.get(5);
            if (right) remove(gate, 0, 5);
            else { fail(folded + " doesn't answer no ahead of the list's own answer in " + gate); placed = false; }
        }
        for (Method presenter : presenters) {
            Method m = actual(presenter);
            List<Integer> binds = calls(m, bind, 1);
            if (m == null || binds.size() != 1) { placed = false; continue; }
            if (binds.get(0) != 0 || !arguments(instructions(m).get(0)).equals(List.of(parameter(m, -1)))) {
                fail(bind + " isn't the first call, on the presenter, in " + m);
                placed = false;
                continue;
            }
            remove(m, 0, 1);
        }
        if (!closeupGatePlaced(c.strings.get(2))) placed = false;
        capability(c.callee, placed);
    }

    boolean buildsTitleRow(ClassDef owner) {
        for (Method init : owner.getMethods()) {
            if (!init.getName().equals("<init>")) continue;
            boolean adds = false, row = false;
            for (Instruction i : instructions(init)) {
                if (reference(i) instanceof MethodReference r && r.getName().equals("addView")) adds = true;
                if (i.getOpcode() == Opcode.NEW_INSTANCE && reference(i) instanceof TypeReference t && readsChevronWhenBuilt(t.getType())) row = true;
            }
            if (adds && row) return true;
        }
        return false;
    }

    boolean readsChevronWhenBuilt(String type) {
        ClassDef built = clean.classes.get(type);
        if (built == null) return false;
        for (Method init : built.getMethods()) {
            if (!init.getName().equals("<init>")) continue;
            for (Instruction i : instructions(init)) if (readsId(i, TITLE_CHEVRON_ID)) return true;
        }
        return false;
    }
}
