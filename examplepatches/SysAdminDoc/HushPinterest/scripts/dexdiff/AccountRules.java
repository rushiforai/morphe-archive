package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

import static dexdiff.Dex.*;

/** Provider authorities, the reported package, the block store and sign-in. */
abstract class AccountRules extends FeedRules {
    AccountRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /** The authority a literal names: a content:// address's host, or the literal itself; null unless it's under Pinterest's package. */
    static String ownAuthority(String literal) {
        String authority = literal;
        if (literal.startsWith("content://")) {
            authority = literal.substring("content://".length());
            for (char end : new char[] {'/', '?', '#'}) if (authority.indexOf(end) >= 0) authority = authority.substring(0, authority.indexOf(end));
        }
        return authority.startsWith("com.pinterest.") ? authority : null;
    }

    /**
     * Change package name's own providers: Pinterest's code spells their authorities out, and the
     * patch hands each load of one to the hook, a range call on the register the load wrote, with
     * the answer moved back into it. An authority routed once is routed at every load in
     * Pinterest's code, and the methods are otherwise untouched. The patch itself refuses a
     * build that routes none, since only the manifest knows which literals are providers.
     */
    void ownAuthorities(Contract c) {
        String hook = c.strings.get(0);
        Set<String> routed = new HashSet<>();
        for (FeatureSite site : patched.ownCalls.getOrDefault(hook, List.of())) {
            List<Instruction> body = instructions(site.method);
            String literal = site.at > 0 ? loadedString(body.get(site.at - 1)) : null;
            String authority = literal == null ? null : ownAuthority(literal);
            if (authority == null) fail(hook + " doesn't take a literal naming one of Pinterest's own providers in " + site.method);
            else routed.add(authority);
        }
        for (Method original : clean.methods.values()) {
            if (original.getDefiningClass().startsWith(OWN) || original.getImplementation() == null) continue;
            List<Instruction> was = instructions(original);
            List<Integer> loads = new ArrayList<>();
            for (int at = 0; at < was.size(); at++) {
                String literal = loadedString(was.get(at));
                if (literal != null && routed.contains(ownAuthority(literal))) loads.add(at);
            }
            if (loads.isEmpty()) continue;
            Method m = actual(original);
            List<Integer> sites = calls(m, hook, loads.size());
            if (m == null || sites.size() != loads.size()) continue;
            List<Instruction> body = instructions(m);
            for (int k = 0; k < loads.size(); k++) {
                int at = sites.get(k);
                int register = firstRegister(was.get(loads.get(k)));
                boolean shaped = at == loads.get(k) + 2 * k + 1 && body.get(at).getOpcode() == Opcode.INVOKE_STATIC_RANGE
                        && arguments(body.get(at)).equals(List.of(register)) && at + 1 < body.size()
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == register
                        && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 1, at);
                if (!shaped) fail(hook + " doesn't take the authority straight from its load, into the same register, in " + m);
                else remove(m, at, at + 2);
            }
        }
    }

    static final String RECAPTCHA_SDK = "Lcom/google/android/recaptcha/";
    static final Set<String> PACKAGE_OWNERS = Set.of("Landroid/content/Context;", "Landroid/content/ContextWrapper;", "Landroid/app/Application;");

    /**
     * Whether body[at] sends the app's package to reCAPTCHA: getPackageName and its move-result,
     * with the result reaching, within ten instructions and before a write over it or a jump,
     * a two-argument put inside the SDK (the token's signals) or a one-String setter of an SDK
     * class (request fields, the init request's among them; R8 moves those builders anywhere).
     * Whether a class is the SDK's is the patch's rule, which recaptchaClasses gives.
     */
    static boolean reportsPackage(List<Instruction> body, int at, String owner, Predicate<String> sdk) {
        if (at + 2 >= body.size()) return false;
        Instruction call = body.get(at);
        if (call.getOpcode() != Opcode.INVOKE_VIRTUAL || !(reference(call) instanceof MethodReference asked)
                || !asked.getName().equals("getPackageName") || !asked.getParameterTypes().isEmpty()
                || !PACKAGE_OWNERS.contains(asked.getDefiningClass())) return false;
        Instruction kept = body.get(at + 1);
        if (kept.getOpcode() != Opcode.MOVE_RESULT_OBJECT) return false;
        int value = firstRegister(kept);
        for (int j = at + 2; j < Math.min(body.size(), at + 10); j++) {
            Instruction next = body.get(j);
            if (reference(next) instanceof MethodReference to && next instanceof FiveRegisterInstruction) {
                List<Integer> args = arguments(next);
                boolean put = (next.getOpcode() == Opcode.INVOKE_VIRTUAL || next.getOpcode() == Opcode.INVOKE_INTERFACE)
                        && to.getName().equals("put") && to.getParameterTypes().size() == 2 && args.size() == 3
                        && args.get(2) == value && sdk.test(owner);
                boolean setter = next.getOpcode() == Opcode.INVOKE_VIRTUAL
                        && args.size() == 2 && args.get(1) == value && to.getParameterTypes().size() == 1
                        && to.getParameterTypes().get(0).toString().equals("Ljava/lang/String;") && to.getReturnType().equals("V")
                        && sdk.test(to.getDefiningClass());
                if (put || setter) return true;
            }
            Opcode op = next.getOpcode();
            if (!op.canContinue() || next instanceof OffsetInstruction) return false;
            if (op.setsRegister() && next instanceof OneRegisterInstruction w
                    && (w.getRegisterA() == value || (op.setsWideRegister() && w.getRegisterA() + 1 == value))) return false;
        }
        return false;
    }

    /**
     * Whether a class is reCAPTCHA's, the patch's rule: in RECAPTCHA_SDK, naming anything in it, or
     * extending a class that is. 14.46.0 moved the request classes and the signals holder out of the
     * SDK's package; the requests extend a class naming it, and the holder names it. Remembered per
     * class.
     */
    Predicate<String> recaptchaClasses() {
        Map<String, Boolean> known = new HashMap<>();
        return new Predicate<>() {
            @Override
            public boolean test(String type) {
                Boolean was = known.get(type);
                if (was != null) return was;
                known.put(type, false);
                boolean answer = type.startsWith(RECAPTCHA_SDK);
                if (!answer) {
                    ClassDef owner = clean.classes.get(type);
                    answer = owner != null && (namesSdk(owner) || owner.getSuperclass() != null && test(owner.getSuperclass()));
                }
                known.put(type, answer);
                return answer;
            }
        };
    }

    static boolean namesSdk(ClassDef owner) {
        for (Method m : owner.getMethods()) if (m.getImplementation() != null)
            for (Instruction i : m.getImplementation().getInstructions())
                if (reference(i) != null && reference(i).toString().contains(RECAPTCHA_SDK)) return true;
        return false;
    }

    /**
     * Change package name's reCAPTCHA report: wherever the SDK sends the app's package (its init
     * request's field, the token's signals), the hook takes the getPackageName call's place,
     * static, on the same register, and nothing else in the method moves. The patch refuses a
     * build with none.
     */
    void reportedPackage(Contract c) {
        String hook = c.strings.get(0);
        int sites = 0;
        Predicate<String> sdk = recaptchaClasses();
        for (Method original : clean.methods.values()) {
            if (original.getImplementation() == null) continue;
            List<Instruction> was = instructions(original);
            List<Integer> at = new ArrayList<>();
            for (int k = 0; k < was.size(); k++) if (reportsPackage(was, k, original.getDefiningClass(), sdk)) at.add(k);
            if (at.isEmpty()) continue;
            Method m = actual(original);
            List<Integer> found = calls(m, hook, at.size());
            if (m == null || found.size() != at.size()) continue;
            List<Instruction> body = instructions(m);
            for (int n = 0; n < at.size(); n++) {
                int k = at.get(n);
                Instruction old = was.get(k);
                boolean shaped = found.get(n) == k && body.size() == was.size() && arguments(body.get(k)).equals(arguments(old));
                if (!shaped) fail(hook + " doesn't take the place of reCAPTCHA's getPackageName, on its register, in " + m);
                else edits.computeIfAbsent(m.toString(), e -> new FeatureEdits()).replacements.put(k, old);
                sites++;
            }
        }
        if (sites == 0) fail("reCAPTCHA reports the app's package nowhere Change package name looks");
    }

    static final String BLOCK_STORE = "Lcom/google/android/gms/auth/blockstore/";

    /**
     * A Block Store wrapper's instance read, save and delete of a keyed record, the same shape the
     * patch looks for, or null unless the class has exactly one of each on one continuation type.
     */
    static Method[] blockStore(ClassDef cd) {
        Method read = null, save = null, delete = null;
        int reads = 0, saves = 0, deletes = 0;
        Set<String> continuations = new HashSet<>();
        for (Method m : cd.getMethods()) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null) continue;
            if (storeCall(m, List.of("Ljava/lang/String;"), "Ljava/io/Serializable;", BLOCK_STORE + "RetrieveBytesRequest;")) { read = m; reads++; }
            else if (storeCall(m, List.of("Ljava/lang/String;", "[B"), "Ljava/lang/Object;", BLOCK_STORE + "StoreBytesData;")) { save = m; saves++; }
            else if (storeCall(m, List.of("Ljava/util/List;"), "Ljava/lang/Object;", BLOCK_STORE + "DeleteBytesRequest;")) { delete = m; deletes++; }
            else continue;
            continuations.add(m.getParameterTypes().get(m.getParameterTypes().size() - 1).toString());
        }
        return reads == 1 && saves == 1 && deletes == 1 && continuations.size() == 1 ? new Method[]{read, save, delete} : null;
    }

    static boolean storeCall(Method m, List<String> leading, String returns, String request) {
        List<String> types = new ArrayList<>();
        for (CharSequence p : m.getParameterTypes()) types.add(p.toString());
        if (!m.getReturnType().equals(returns) || types.size() != leading.size() + 1
                || !types.subList(0, leading.size()).equals(leading) || !types.get(leading.size()).startsWith("L")) return false;
        for (Instruction i : instructions(m)) {
            Reference r = reference(i);
            if (r instanceof TypeReference && ((TypeReference) r).getType().equals(request)) return true;
            if (r instanceof MethodReference && (((MethodReference) r).getDefiningClass().equals(request)
                    || ((MethodReference) r).getReturnType().equals(request)
                    || ((MethodReference) r).getParameterTypes().stream().anyMatch(p -> p.toString().equals(request)))) return true;
            if (r instanceof FieldReference && (((FieldReference) r).getDefiningClass().equals(request)
                    || ((FieldReference) r).getType().equals(request))) return true;
        }
        return false;
    }

    /**
     * androidx's failure listener for the Sign in with Google request: the extension gets the
     * exception ahead of the listener's own first instruction. A build with no listener has nothing to claim.
     */
    void signInFailure(Contract c) {
        String hook = c.strings.get(0);
        List<Method> listeners = new ArrayList<>();
        for (Method m : clean.holding("During get sign-in intent, failure response from one tap: "))
            if (m.getDefiningClass().equals("Landroidx/credentials/playservices/HiddenActivity;") && m.getReturnType().equals("V")
                    && AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getParameterTypes().size() == 2
                    && m.getParameterTypes().get(0).toString().equals(m.getDefiningClass())
                    && m.getParameterTypes().get(1).toString().equals("Ljava/lang/Exception;")) listeners.add(m);
        if (listeners.isEmpty()) { capability(c.callee, false); return; }
        Method m = actual(unique(listeners, "Google sign-in failure listener"));
        List<Integer> sites = calls(m, hook, 1);
        boolean found = false;
        if (m != null && sites.size() == 1) {
            found = sites.get(0) == 0 && arguments(instructions(m).get(0)).equals(List.of(parameter(m, 1)));
            if (found) remove(m, 0, 1);
            else fail(hook + " doesn't get the exception ahead of " + m);
        }
        if (found) found = frameworkProvider(c.strings.get(1)) && providerChoice(c.strings.get(2));
        capability(c.callee, found);
    }

    /**
     * Credential Manager's framework provider, the one instance isAvailableOnDevice()Z on a class
     * holding an android.credentials.CredentialManager: the extension's answer comes first, true
     * returns unavailable from a local register, and false branches to the untouched original body.
     */
    boolean frameworkProvider(String hook) {
        List<Method> providers = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            boolean holds = false;
            for (Field f : cd.getInstanceFields()) holds |= f.getType().equals("Landroid/credentials/CredentialManager;");
            if (holds) for (Method m : cd.getMethods())
                if (m.getName().equals("isAvailableOnDevice") && m.getReturnType().equals("Z") && m.getParameterTypes().isEmpty()
                        && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null) providers.add(m);
        }
        Method m = actual(unique(providers, "Credential Manager framework provider"));
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return false;
        List<Instruction> body = instructions(m);
        Layout layout = new Layout(m.getImplementation());
        int answer = body.size() > 4 ? firstRegister(body.get(1)) : -1;
        boolean shaped = sites.get(0) == 0 && arguments(body.get(0)).isEmpty() && body.size() > 5
                && body.get(1).getOpcode() == Opcode.MOVE_RESULT && body.get(2).getOpcode() == Opcode.IF_EQZ
                && body.get(3).getOpcode() == Opcode.CONST_4 && body.get(4).getOpcode() == Opcode.RETURN
                && answer >= 0 && answer < parameter(m, -1) && firstRegister(body.get(2)) == answer
                && firstRegister(body.get(3)) == answer && firstRegister(body.get(4)) == answer
                && body.get(3) instanceof NarrowLiteralInstruction && ((NarrowLiteralInstruction) body.get(3)).getNarrowLiteral() == 0
                && body.get(2) instanceof OffsetInstruction
                && layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() == layout.addresses.get(5);
        for (int at = 1; shaped && at < 5; at++) shaped = onlyFrom(m, at, at - 1);
        FeatureFlow graph = flow(m);
        for (int k = 0; shaped && k < graph.normal.size(); k++) shaped = !graph.normal.get(k).contains(0) && !graph.handlers.get(k).contains(0);
        if (!shaped) { fail(hook + " doesn't answer unavailable ahead of the untouched body of " + m); return false; }
        remove(m, 0, 5);
        return true;
    }

    /**
     * Credential Manager's provider choice, the one static method taking its own class and the request
     * that builds the framework provider and asks it isAvailableOnDevice()Z. A request whose options are
     * all Sign in with Google goes to the class's own Play services lookup, and anything else (another
     * option, an empty list, another request type) branches to the untouched original body. The prefix
     * writes only the two locals below the parameters and reads the request's own list field and the
     * option's one String field, both named by the clean body.
     */
    boolean providerChoice(String hook) {
        List<Method> choices = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null || !m.getReturnType().startsWith("L")
                        || m.getParameterTypes().size() != 2 || !m.getParameterTypes().get(0).toString().equals(cd.getType())
                        || !m.getParameterTypes().get(1).toString().equals("Ljava/lang/Object;")) continue;
                boolean builds = false, asks = false;
                for (Instruction i : instructions(m)) {
                    Reference r = reference(i);
                    if (i.getOpcode() == Opcode.NEW_INSTANCE && holdsCredentialManager(r.toString())) builds = true;
                    if (r instanceof MethodReference called && called.getName().equals("isAvailableOnDevice")
                            && called.getReturnType().equals("Z") && called.getParameterTypes().isEmpty()) asks = true;
                }
                if (builds && asks) choices.add(m);
            }
        }
        Method original = unique(choices, "Credential Manager provider choice");
        Method m = actual(original);
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return false;
        int self = parameter(m, 0), request = parameter(m, 1);
        Set<String> requests = new TreeSet<>(), lists = new TreeSet<>(), casts = new TreeSet<>(), lookups = new TreeSet<>();
        for (Instruction i : instructions(original)) {
            Reference r = reference(i);
            if (i.getOpcode() == Opcode.INSTANCE_OF && ((TwoRegisterInstruction) i).getRegisterB() == request) requests.add(r.toString());
            if (i.getOpcode() == Opcode.IGET_OBJECT && ((FieldReference) r).getType().equals("Ljava/util/List;")) lists.add(r.toString());
            if (i.getOpcode() == Opcode.CHECK_CAST) casts.add(r.toString());
            if ((i.getOpcode() == Opcode.INVOKE_VIRTUAL || i.getOpcode() == Opcode.INVOKE_DIRECT) && r instanceof MethodReference called
                    && called.getDefiningClass().equals(m.getDefiningClass()) && called.getParameterTypes().isEmpty()
                    && called.getReturnType().equals(m.getReturnType())) lookups.add(i.getOpcode().name + " " + r);
        }
        casts.removeAll(requests);
        String typeField = null;
        ClassDef option = casts.size() == 1 ? clean.classes.get(casts.iterator().next()) : null;
        if (option != null) {
            List<Field> types = new ArrayList<>();
            for (Field f : option.getInstanceFields()) if (f.getType().equals("Ljava/lang/String;")) types.add(f);
            if (types.size() == 1 && AccessFlags.PUBLIC.isSet(types.get(0).getAccessFlags()))
                typeField = option.getType() + "->" + types.get(0).getName() + ":Ljava/lang/String;";
        }
        List<Instruction> body = instructions(m);
        boolean shaped = requests.size() == 1 && lists.size() == 1 && typeField != null && lookups.size() == 1
                && sites.get(0) == 17 && body.size() > 24;
        int a = shaped ? firstRegister(body.get(0)) : -1, b = shaped ? firstRegister(body.get(6)) : -1;
        shaped &= a >= 0 && b >= 0 && a != b && a < parameter(m, -1) && b < parameter(m, -1);
        if (shaped) {
            String requestType = requests.iterator().next(), lookup = lookups.iterator().next();
            String[] opcodes = {"instance-of", "if-eqz", "move-object", "check-cast", "iget-object", "invoke-interface", "move-result",
                    "if-nez", "invoke-interface", "move-result-object", "invoke-interface", "move-result", "if-eqz", "invoke-interface",
                    "move-result-object", "check-cast", "iget-object", "invoke-static", "move-result", "if-eqz", "goto",
                    lookup.substring(0, lookup.indexOf(' ')), "move-result-object", "return-object"};
            // a and b are the two locals, r the request and s the class's own instance; "(x)" is an invoke's only argument.
            String[] registers = {"a r", "a", "a r", "a", "a a", "(a)", "b", "b", "(a)", "a", "(a)", "b", "b", "(a)",
                    "b", "b", "b b", "(b)", "b", "b", "", "(s)", "a", "a"};
            Map<Integer, String> references = Map.ofEntries(Map.entry(0, requestType), Map.entry(3, requestType),
                    Map.entry(4, lists.iterator().next()), Map.entry(5, "Ljava/util/List;->isEmpty()Z"),
                    Map.entry(8, "Ljava/util/List;->iterator()Ljava/util/Iterator;"), Map.entry(10, "Ljava/util/Iterator;->hasNext()Z"),
                    Map.entry(13, "Ljava/util/Iterator;->next()Ljava/lang/Object;"), Map.entry(15, option.getType()),
                    Map.entry(16, typeField), Map.entry(21, lookup.substring(lookup.indexOf(' ') + 1)));
            int[][] next = {{1}, {2, 24}, {3}, {4}, {5}, {6}, {7}, {8, 24}, {9}, {10}, {11}, {12}, {13, 21}, {14}, {15}, {16},
                    {17}, {18}, {19}, {20, 24}, {10}, {22}, {23}, {}};
            Map<Character, Integer> named = Map.of('a', a, 'b', b, 'r', request, 's', self);
            FeatureFlow graph = flow(m);
            for (int at = 0; shaped && at < 24; at++) {
                Instruction i = body.get(at);
                String op = i.getOpcode().name, want = registers[at];
                shaped = op.equals(opcodes[at]) || op.startsWith(opcodes[at] + "/") && !opcodes[at].startsWith("invoke");
                if (shaped && references.containsKey(at)) shaped = references.get(at).equals(String.valueOf(reference(i)));
                if (shaped && want.startsWith("(")) shaped = arguments(i).equals(List.of(named.get(want.charAt(1))));
                else if (shaped && !want.isEmpty()) {
                    shaped = firstRegister(i) == named.get(want.charAt(0));
                    if (shaped && want.length() > 1) shaped = i instanceof TwoRegisterInstruction
                            && ((TwoRegisterInstruction) i).getRegisterB() == named.get(want.charAt(2));
                }
                Set<Integer> edges = new TreeSet<>();
                for (int target : next[at]) edges.add(target);
                if (shaped) shaped = new TreeSet<>(graph.normal.get(at)).equals(edges) && graph.handlers.get(at).isEmpty();
            }
            for (int k = 24; shaped && k < graph.normal.size(); k++) {
                for (int target : graph.normal.get(k)) shaped &= target >= 24;
                for (int target : graph.handlers.get(k)) shaped &= target >= 24;
            }
        }
        if (!shaped) { fail(hook + " doesn't send only Google-only requests to the Play services lookup ahead of the untouched body of " + m); return false; }
        remove(m, 0, 24);
        return true;
    }

    boolean holdsCredentialManager(String type) {
        ClassDef cd = clean.classes.get(type);
        if (cd == null || cd.getType().startsWith(OWN)) return false;
        for (Field f : cd.getInstanceFields()) if (f.getType().equals("Landroid/credentials/CredentialManager;")) return true;
        return false;
    }

    /**
     * Save pins you download and Download pins you save: the extension gets the pin ahead of the
     * method every save goes through and each new quick-save helper in front of its constructor's
     * return, and two stubs make the quick save and read the pin's saved state. The closeup
     * presenter names those classes, so a build without it has nothing to claim.
     */
    void saveAndDownload(Contract c) {
        ClassDef presenter = clean.classes.get(c.strings.get(2));
        if (presenter == null) { capability(c.callee, false); return; }
        homeFields();
        String helperType = null, actionType = null, pin = null;
        for (Field f : presenter.getFields()) {
            if (f.getName().equals("repinUtils")) helperType = f.getType();
            if (f.getName().equals("pinAction")) actionType = f.getType();
        }
        ClassDef menu = clean.classes.get(PIN_MENU);
        if (menu != null) for (Field f : menu.getFields()) if (f.getName().equals("pin")) pin = f.getType();
        ClassDef helper = helperType == null ? null : clean.classes.get(helperType);
        ClassDef action = actionType == null ? null : clean.classes.get(actionType);
        if (helper == null || action == null || pin == null) { fail("the save route's classes aren't in the clean APK"); return; }

        List<Method> saves = new ArrayList<>();
        for (Method m : presenter.getMethods()) if (m.getName().equals("repinToBoard"))
            for (Instruction i : instructions(m)) if (reference(i) instanceof MethodReference called && called.getDefiningClass().equals(actionType)
                    && !called.getParameterTypes().isEmpty() && called.getParameterTypes().get(0).toString().equals(pin))
                for (Method candidate : action.getMethods()) if (candidate.toString().equals(called.toString()) && !saves.contains(candidate)) saves.add(candidate);
        Method save = actual(unique(saves, "method every save goes through"));
        List<Integer> sites = calls(save, c.strings.get(0), 1);
        boolean saving = false;
        if (save != null && sites.size() == 1) {
            saving = sites.get(0) == 0 && arguments(instructions(save).get(0)).equals(List.of(parameter(save, 0)));
            if (saving) remove(save, 0, 1);
            else fail(c.strings.get(0) + " doesn't get the pin ahead of " + save);
        }

        List<Method> constructors = new ArrayList<>();
        for (Method m : helper.getMethods()) if (m.getName().equals("<init>") && m.getImplementation() != null) constructors.add(m);
        Method built = unique(constructors, "quick save constructor");
        Method init = actual(built);
        boolean kept = false;
        if (built != null && init != null) {
            int returns = 0;
            for (Instruction i : instructions(built)) if (i.getOpcode() == Opcode.RETURN_VOID) returns++;
            List<Instruction> body = instructions(init);
            List<Integer> hands = calls(init, c.strings.get(1), returns);
            kept = returns > 0 && hands.size() == returns;
            for (int at : hands) {
                if (at + 1 >= body.size() || body.get(at + 1).getOpcode() != Opcode.RETURN_VOID || !arguments(body.get(at)).equals(List.of(parameter(init, -1)))) {
                    fail(c.strings.get(1) + " at " + at + " is not the helper itself in front of a return");
                    kept = false;
                }
                remove(init, at, at + 1);
            }
        }

        List<String> shape = List.of(pin, "Z", "Ljava/lang/String;", "Z", "Z", "Lkotlin/jvm/functions/Function1;", "Ljava/lang/String;");
        List<Method> quickSaves = new ArrayList<>();
        for (Method m : helper.getMethods()) if (m.getReturnType().equals("V") && m.getParameterTypes().size() == 8 && AccessFlags.PUBLIC.isSet(m.getAccessFlags())
                && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getParameterTypes().subList(0, 7).stream().map(Object::toString).toList().equals(shape)) quickSaves.add(m);
        Method quickSave = unique(quickSaves, "quick save");
        List<Method> writers = new ArrayList<>();
        for (Method m : clean.holding("pinned_to_profile")) if (m.getReturnType().equals("V") && m.getParameterTypes().size() > 1
                && m.getParameterTypes().get(1).toString().equals(pin)) writers.add(m);
        Method writer = unique(writers, "pin writer");
        String board = pinAccessor(writer, "pinned_to_board", pin);
        String profile = pinAccessor(writer, "pinned_to_profile", pin);
        if (quickSave == null || board == null || profile == null) return;
        String reason = quickSave.getParameterTypes().get(7).toString();
        Method saved = stub(BASE + "actions/SaveAndDownload;->savePin(Ljava/lang/Object;Ljava/lang/Object;)V",
                List.of(Opcode.CHECK_CAST, Opcode.CHECK_CAST, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT, Opcode.CONST_4, Opcode.CONST_4, Opcode.CONST_4,
                        Opcode.CONST_4, Opcode.CONST_4, Opcode.CONST_4, Opcode.SGET_OBJECT, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.RETURN_VOID),
                Arrays.asList(helperType, pin, null, null, null, null, null, null, null, null, reason + "->UNKNOWN:" + reason, quickSave.toString(), null));
        Method read = stub(BASE + "actions/SaveAndDownload;->alreadySaved(Ljava/lang/Object;)Z",
                List.of(Opcode.CHECK_CAST, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_NEZ, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ,
                        Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN),
                Arrays.asList(pin, board, null, null, profile, null, null, "Ljava/lang/Boolean;->booleanValue()Z", null, null, null, null, null, null));
        capability(c.callee, saving && kept && saved != null && read != null);
    }
}
