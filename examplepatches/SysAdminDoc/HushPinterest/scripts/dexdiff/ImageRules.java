package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Dex.*;

/** Which picture sizes the grid, the pin page and the closeup ask for. */
abstract class ImageRules extends LongPressRules {
    ImageRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /**
     * The image model's rendition chooser: behind the hook it answers the original rendition the
     * model's description names, when there is one, and otherwise runs its own order unchanged.
     */
    void imageOrder(Contract c) {
        String hook = c.strings.get(0);
        List<Method> descriptions = new ArrayList<>();
        for (Method m : clean.holding("Image(largeInternal=")) if (m.getName().equals("toString")) descriptions.add(m);
        Method description = descriptions.isEmpty() ? null : unique(descriptions, "image model description");
        boolean found = false;
        if (description != null) {
            Map<String, FieldReference> labels = new LinkedHashMap<>();
            String label = null;
            for (Instruction i : instructions(description)) {
                Reference r = reference(i);
                if (r instanceof StringReference) label = ((StringReference) r).getString();
                if (i.getOpcode() == Opcode.IGET_OBJECT && r instanceof FieldReference && label != null) { labels.put(label, (FieldReference) r); label = null; }
            }
            FieldReference large = labels.get("Image(largeInternal="), original = labels.get(", original=");
            List<Method> choosers = new ArrayList<>();
            if (large != null && original != null) for (Method m : clean.classes.get(description.getDefiningClass()).getMethods()) {
                if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals(large.getType())) continue;
                Set<String> read = new HashSet<>();
                for (Instruction i : instructions(m)) if (reference(i) instanceof FieldReference) read.add(String.valueOf(reference(i)));
                if (labels.values().stream().allMatch(f -> read.contains(String.valueOf(f)))) choosers.add(m);
            }
            Method m = actual(unique(choosers, "image rendition chooser"));
            List<Integer> sites = calls(m, hook, 1);
            if (m != null && sites.size() == 1) {
                List<Instruction> body = instructions(m);
                Layout code = new Layout(m.getImplementation());
                boolean shaped = sites.get(0) == 0 && body.size() > 6 && arguments(body.get(0)).isEmpty()
                        && body.get(1).getOpcode() == Opcode.MOVE_RESULT && body.get(2).getOpcode() == Opcode.IF_EQZ
                        && body.get(3).getOpcode() == Opcode.IGET_OBJECT && String.valueOf(original).equals(String.valueOf(reference(body.get(3))))
                        && ((TwoRegisterInstruction) body.get(3)).getRegisterB() == parameter(m, -1)
                        && body.get(4).getOpcode() == Opcode.IF_EQZ && body.get(5).getOpcode() == Opcode.RETURN_OBJECT;
                for (int at = 2; shaped && at <= 5; at++) shaped = firstRegister(body.get(at)) == firstRegister(body.get(1));
                for (int at : List.of(2, 4)) shaped = shaped && code.addresses.get(at) + ((OffsetInstruction) body.get(at)).getCodeOffset() == code.addresses.get(6);
                if (!shaped) fail(hook + " does not answer the original rendition first, behind its switch, in " + m);
                else { remove(m, 0, 6); found = true; }
            }
        }
        capability(c.callee, found);
    }

    /**
     * Idea pin pages: the two static lookups that answer a page's picture address, each reading the
     * page's image map by the size it was asked for. The hook sits right in front of every such read
     * and may answer the method. When it has nothing, the read runs as before.
     */
    void pageImage(Contract c) {
        String hook = c.strings.get(0);
        Map<Method, List<Integer>> reads = new LinkedHashMap<>();
        for (Method m : clean.holding("1200x")) {
            List<? extends CharSequence> types = m.getParameterTypes();
            if (m.getDefiningClass().startsWith(OWN) || !AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null
                    || !m.getReturnType().equals("Ljava/lang/String;") || types.size() != 3 || !types.get(0).toString().startsWith("L")
                    || !types.get(1).toString().equals("Ljava/lang/String;") || !types.get(2).toString().equals("Ljava/lang/String;")) continue;
            int size = parameter(m, 1);
            List<Instruction> body = instructions(m);
            List<Integer> sites = new ArrayList<>();
            for (int at = 0; at < body.size() && !writes(body.get(at), size); at++) {
                Instruction i = body.get(at);
                if (i.getOpcode() == Opcode.INVOKE_INTERFACE && arguments(i).size() == 2 && arguments(i).get(1) == size
                        && "Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;".equals(String.valueOf(reference(i)))) sites.add(at);
            }
            if (!sites.isEmpty()) reads.put(m, sites);
        }
        boolean found = reads.size() == 2;
        if (!found) fail("found " + reads.size() + " idea pin page image lookups, expected 2");
        for (Map.Entry<Method, List<Integer>> read : reads.entrySet()) {
            Method m = actual(read.getKey());
            List<Integer> wanted = read.getValue(), sites = calls(m, hook, wanted.size());
            if (m == null || sites.size() != wanted.size()) { found = false; continue; }
            List<Instruction> was = instructions(read.getKey()), body = instructions(m);
            Layout code = new Layout(m.getImplementation());
            // Later sites shift by the four instructions put in front of each earlier one.
            for (int k = sites.size() - 1; k >= 0; k--) {
                int at = sites.get(k), get = wanted.get(k);
                boolean shaped = at == get + 4 * k && at > 0 && at + 4 < body.size()
                        && arguments(body.get(at)).equals(arguments(was.get(get)))
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && body.get(at + 2).getOpcode() == Opcode.IF_EQZ && body.get(at + 3).getOpcode() == Opcode.RETURN_OBJECT
                        && firstRegister(body.get(at + 2)) == firstRegister(body.get(at + 1))
                        && firstRegister(body.get(at + 3)) == firstRegister(body.get(at + 1))
                        && body.get(at + 4).getOpcode() == Opcode.INVOKE_INTERFACE
                        && code.addresses.get(at + 2) + ((OffsetInstruction) body.get(at + 2)).getCodeOffset() == code.addresses.get(at + 4)
                        && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 4, at + 2);
                if (!shaped) { fail(hook + " does not sit in front of the page image read in " + m); found = false; }
                else remove(m, at, at + 4);
            }
        }
        capability(c.callee, found);
    }

    private static final List<Opcode> ORIGINAL_RETRY = List.of(Opcode.IGET, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC,
            Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL,
            Opcode.MOVE_RESULT_OBJECT, Opcode.IPUT_OBJECT, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT);

    /** True when the retry block starts at [at], asks about [response], and gives up at [at] + 15. */
    private boolean retryBlock(Method m, int at, int response) {
        List<Instruction> body = instructions(m);
        if (at < 0 || at + 15 >= body.size()) return false;
        for (int k = 0; k < ORIGINAL_RETRY.size(); k++) if (body.get(at + k).getOpcode() != ORIGINAL_RETRY.get(k)) return false;
        Layout code = new Layout(m.getImplementation());
        return ((TwoRegisterInstruction) body.get(at)).getRegisterB() == response
                && ((TwoRegisterInstruction) body.get(at + 1)).getRegisterB() == response
                && arguments(body.get(at + 3)).equals(List.of(firstRegister(body.get(at)), firstRegister(body.get(at + 2))))
                && branchTarget(code, at + 5) == at + 15 && branchTarget(code, at + 8) == at + 15;
    }

    /**
     * A refused original: the network library's follow-up method opens with the hook, and the loop
     * Pinterest's Cronet client runs asks it on the path where it found no next request. Each makes
     * a request for the address the hook names. Both are found in the clean target, by the error
     * text each holds with the Location header, never from the hook.
     */
    void originalRetry(Contract c) {
        String hook = c.strings.get(0);
        List<Method> location = clean.holding("Location");
        List<Method> stocks = new ArrayList<>(clean.holding("Received HTTP_PROXY_AUTH (407) code while not using proxy"));
        stocks.retainAll(location);
        Method stock = unique(stocks, "the follow-up method");
        boolean found = stock != null && stock.getImplementation() != null && stock.getParameterTypes().size() == 2;
        if (stock != null && !found) fail("the follow-up method no longer takes the response and one other object");
        Method loop = null;
        int exit = -1, next = -1, answer = -1;
        if (found) {
            String response = stock.getParameterTypes().get(0).toString(), request = stock.getReturnType();
            List<Method> loops = new ArrayList<>();
            for (Method m : clean.holding("Too many follow-up requests: ")) if (location.contains(m) && m.getReturnType().equals(response)) loops.add(m);
            loop = unique(loops, "the follow-up loop");
            found = loop != null;
            if (found) {
                Layout code = new Layout(loop.getImplementation());
                List<Instruction> was = code.instructions;
                int exits = 0;
                for (int at = 0; at + 2 < was.size(); at++) {
                    Instruction test = was.get(at), jump = was.get(at + 1), read = was.get(at + 2);
                    if (test.getOpcode() != Opcode.IF_NEZ || !jump.getOpcode().name.startsWith("goto") || read.getOpcode() != Opcode.IGET_OBJECT
                            || branchTarget(code, at) != at + 2 || ((TwoRegisterInstruction) read).getRegisterB() != firstRegister(test)
                            || !(reference(read) instanceof FieldReference field) || !field.getDefiningClass().equals(request)) continue;
                    int end = branchTarget(code, at + 1);
                    if (end < 0 || was.get(end).getOpcode() != Opcode.RETURN_OBJECT) continue;
                    exits++;
                    exit = at + 1;
                    next = firstRegister(test);
                    answer = firstRegister(was.get(end));
                }
                found = exits == 1;
                if (!found) fail("the follow-up loop has " + exits + " exits with no next request, expected 1");
            }
        }
        if (found) {
            Method m = actual(stock);
            List<Integer> sites = calls(m, hook, 1);
            List<Instruction> body = m == null ? List.of() : instructions(m);
            boolean shaped = sites.size() == 1 && sites.get(0) == 3 && retryBlock(m, 0, parameter(stock, 0))
                    && firstRegister(body.get(12)) == firstRegister(body.get(14)) && body.get(14).getOpcode() == Opcode.RETURN_OBJECT;
            if (!shaped) { fail(hook + " does not open the follow-up method " + stock); found = false; }
            else remove(m, 0, 15);
            m = actual(loop);
            sites = calls(m, hook, 1);
            body = m == null ? List.of() : instructions(m);
            int first = exit;
            shaped = sites.size() == 1 && sites.get(0) == first + 3 && retryBlock(m, first, answer) && firstRegister(body.get(first + 12)) == next
                    && body.get(first + 14).getOpcode().name.startsWith("goto") && onlyFrom(m, first, first - 1)
                    && branchTarget(new Layout(m.getImplementation()), first + 14) == first + 16;
            if (!shaped) { fail(hook + " does not sit on the follow-up loop's exit in " + loop); found = false; }
            else remove(m, first, first + 15);
        }
        capability(c.callee, found);
    }

    /**
     * The pin closeup's original image: the size set Pinterest requests with pins goes through the
     * sizes hook just before it's returned, and the closeup builder's large image goes through the
     * closeup hook, with the pin, right after the helper answers it. Both are found in the clean
     * target, never from the hooks.
     */
    void closeupImage(Contract c) {
        String sizesHook = c.strings.get(0), imageHook = c.strings.get(1), fieldsHook = c.strings.get(2);
        List<Method> builders = new ArrayList<>();
        Map<Method, int[]> helperAt = new HashMap<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || !AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null
                    || m.getParameterTypes().size() != 1 || !m.getReturnType().equals("Ljava/util/List;")) continue;
            String pin = m.getParameterTypes().get(0).toString();
            if (!pin.startsWith("L")) continue;
            List<Instruction> body = instructions(m);
            List<Integer> helpers = new ArrayList<>();
            Set<String> buckets = new HashSet<>();
            for (int at = 0; at < body.size(); at++) {
                Instruction i = body.get(at);
                if (i.getOpcode() != Opcode.INVOKE_STATIC || !(reference(i) instanceof MethodReference r)) continue;
                if (r.getParameterTypes().isEmpty() && r.getReturnType().equals(r.getDefiningClass())) buckets.add(r.getDefiningClass());
                if (r.getParameterTypes().size() == 2 && r.getParameterTypes().get(0).toString().equals(pin)) helpers.add(at);
            }
            if (helpers.size() != 2) continue;
            MethodReference first = (MethodReference) reference(body.get(helpers.get(0))), second = (MethodReference) reference(body.get(helpers.get(1)));
            String bucket = first.getParameterTypes().get(1).toString();
            if (!buckets.contains(bucket) || !second.getParameterTypes().get(1).toString().equals(bucket)
                    || !first.getReturnType().equals(second.getReturnType()) || !first.getReturnType().startsWith("L")
                    || first.getReturnType().equals(pin)) continue;
            builders.add(m);
            helperAt.put(m, new int[]{helpers.get(0)});
        }
        Method builder = unique(builders, "pin closeup image builder");
        boolean found = false;
        if (builder != null) {
            List<Instruction> was = instructions(builder);
            int helper = helperAt.get(builder)[0];
            MethodReference large = (MethodReference) reference(was.get(helper));
            String bucket = large.getParameterTypes().get(1).toString();
            int pin = parameter(builder, 0);
            boolean ready = helper + 1 < was.size() && was.get(helper + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                    && firstRegister(was.get(helper + 1)) != pin && arguments(was.get(helper)).get(0) == pin;
            for (int at = 0; ready && at <= helper + 1; at++) ready = !writes(was.get(at), pin);
            if (!ready) fail("the pin closeup image builder " + builder + " no longer answers its large image beside an untouched pin");
            Method m = actual(builder);
            List<Integer> sites = calls(m, imageHook, 1);
            boolean closeup = false;
            if (ready && m != null && sites.size() == 1) {
                List<Instruction> body = instructions(m);
                int image = firstRegister(was.get(helper + 1)), at = sites.get(0);
                closeup = at == helper + 2 && at + 3 < body.size() && arguments(body.get(at)).equals(List.of(pin, image))
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == image
                        && body.get(at + 2).getOpcode() == Opcode.CHECK_CAST && firstRegister(body.get(at + 2)) == image
                        && large.getReturnType().equals(String.valueOf(reference(body.get(at + 2))))
                        && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 3, at + 2);
                if (!closeup) fail(imageHook + " does not take the pin and its large image, in place, in " + m);
                else remove(m, at, at + 3);
            }
            // Pinterest's size set: the bucket's one instance method answering a HashSet from a single return.
            List<Method> sizeSets = new ArrayList<>();
            ClassDef owner = clean.classes.get(bucket);
            if (owner != null) for (Method s : owner.getMethods()) {
                if (AccessFlags.STATIC.isSet(s.getAccessFlags()) || !s.getParameterTypes().isEmpty() || s.getImplementation() == null
                        || !s.getReturnType().equals("Ljava/util/HashSet;")) continue;
                sizeSets.add(s);
            }
            Method sizeSet = unique(sizeSets, "pin image size set");
            boolean sizes = false;
            if (sizeSet != null) {
                List<Instruction> set = instructions(sizeSet);
                List<Integer> returns = new ArrayList<>();
                for (int at = 0; at < set.size(); at++) if (set.get(at).getOpcode() == Opcode.RETURN_OBJECT) returns.add(at);
                Method s = actual(sizeSet);
                List<Integer> hooked = calls(s, sizesHook, 1);
                // The hook adds to the set it's handed, so it must be one the method made this call.
                boolean fresh = !set.isEmpty() && returns.size() == 1 && set.get(0).getOpcode() == Opcode.NEW_INSTANCE
                        && "Ljava/util/HashSet;".equals(String.valueOf(reference(set.get(0))))
                        && firstRegister(set.get(0)) == firstRegister(set.get(returns.get(0)));
                for (int at = 1; fresh && at < set.size(); at++) fresh = !writes(set.get(at), firstRegister(set.get(returns.get(0))));
                if (returns.size() != 1) fail("the pin image size set " + sizeSet + " has " + returns.size() + " returns, expected 1");
                else if (!fresh) fail("the pin image size set " + sizeSet + " doesn't answer a new set each call");
                else if (s != null && hooked.size() == 1) {
                    int exit = returns.get(0), register = firstRegister(set.get(exit)), at = hooked.get(0);
                    List<Instruction> body = instructions(s);
                    sizes = at == exit && at + 1 < body.size() && arguments(body.get(at)).equals(List.of(register))
                            && body.get(at + 1).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(at + 1)) == register
                            && onlyFrom(s, at + 1, at);
                    if (!sizes) fail(sizesHook + " does not take the size set just before its return in " + s);
                    else remove(s, at, at + 1);
                }
            }
            // Pinterest's API field builder, the one static method naming an unsupported field list type.
            // The fields hook takes the type and the list right after the list is made, before the
            // builder keeps a copy or answers it (#61).
            List<Method> fieldBuilders = new ArrayList<>();
            for (Method f : clean.methods.values()) {
                if (f.getDefiningClass().startsWith(OWN) || !AccessFlags.STATIC.isSet(f.getAccessFlags()) || f.getImplementation() == null
                        || f.getParameterTypes().size() != 1 || !f.getReturnType().equals("Ljava/lang/String;")) continue;
                for (Instruction i : instructions(f)) {
                    if (reference(i) instanceof StringReference text && text.getString().equals(UNSUPPORTED_FIELDS)) { fieldBuilders.add(f); break; }
                }
            }
            Method fieldBuilder = unique(fieldBuilders, "API field builder");
            boolean fields = false;
            if (fieldBuilder != null) {
                List<Instruction> stock = instructions(fieldBuilder);
                int made = fieldsMade(fieldBuilder, stock);
                Method f = actual(fieldBuilder);
                List<Integer> hooked = calls(f, fieldsHook, 1);
                if (made < 0) fail("the API field builder " + fieldBuilder + " no longer answers the list it makes last, with its type untouched on the way");
                else if (f != null && hooked.size() == 1) {
                    List<Instruction> body = instructions(f);
                    int at = hooked.get(0), text = firstRegister(stock.get(made)), type = parameter(fieldBuilder, 0);
                    fields = at == made + 1 && at + 1 < body.size() && arguments(body.get(at)).equals(List.of(type, text))
                            && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == text
                            && onlyFrom(f, at, at - 1) && onlyFrom(f, at + 2, at + 1);
                    if (!fields) fail(fieldsHook + " does not take the type and the list right after the list is made in " + f);
                    else remove(f, at, at + 2);
                }
            }
            found = closeup && sizes && fields;
        }
        capability(c.callee, found);
    }
}
