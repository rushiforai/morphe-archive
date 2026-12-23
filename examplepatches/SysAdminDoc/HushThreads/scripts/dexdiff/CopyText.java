package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Contracts.*;
import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Copy post text. */
final class CopyText {
    /**
     * A post row lambda's long press override as Threads shipped it: [stock] reads it at [read] into
     * [register] and checks it for null at [guard], and [action] is the override's own long press.
     */
    record CopyTextSite(Method stock, int read, int guard, int register, FieldReference action) {}

    /** PostText [stock], and its boolean [parameter], held in [flag], that its selection check reads as it came in. */
    record CopyTextSelection(Method stock, int parameter, int flag) {}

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
    static void featureCopyText(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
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
                int locals = stock.getImplementation().getRegisterCount() - stock.getParameterTypes().stream().mapToInt(Registers::slots).sum()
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
    static int featureCopyTextHook(List<Instruction> body, Layout now, int at, CopyTextSite site, FeatureFlow old, int locals) {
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
    static List<CopyTextSite> featureCopyTextSites(Map<String, List<Method>> clean) {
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
    static FieldReference featureCopyTextAction(FeatureFlow flow, int guard) {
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
    static boolean featureOwnsFieldOf(Method m, String type) {
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) if (featureReadsOwnAs(m, body, at, type)) return true;
        return false;
    }

    /**
     * Whether [at] of [m]'s [body] reads a field of [m]'s own class as [type]: a field of that type,
     * or, as 455's merged lambdas keep their captures, an Object field cast to it right away.
     */
    static boolean featureReadsOwnAs(Method m, List<Instruction> body, int at, String type) {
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
    static CopyTextSelection featureCopyTextSelection(Map<String, List<Method>> clean) {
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
        int parameter = -1, register = stock.getImplementation().getRegisterCount() - params.stream().mapToInt(Registers::slots).sum();
        for (int p = 0; p < params.size(); p++) {
            if (sources.size() == 1 && register == sources.iterator().next()) parameter = p;
            register += slots(params.get(p));
        }
        requireFeature(parameter >= 0 && params.get(parameter).toString().equals("Z") && flow.booleanOnEveryPath(check, read, sources.iterator().next()),
                "the selection check at " + check + " in " + featureSig(stock) + " doesn't read one boolean parameter as it came in on every path");
        return new CopyTextSelection(stock, parameter, sources.iterator().next());
    }

    /** Left out with the settings patch, Copy text makes no call and leaves the post row lambdas and PostText as Threads wrote them. */
    static void featureOmittedCopyText(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        try {
            featureHostCalls(patched, COPY_LONG_PRESS, Map.of());
            featureHostCalls(patched, COPY_SELECTION, Map.of());
            featurePreserveTargets(clean, patched, m -> !m.getDefiningClass().startsWith(OWN)
                    && (holdsNote(m, POST_ROW_NOTE) || holdsNote(m, SELECTION_NOTE)));
        } catch (IllegalArgumentException | ClassCastException | IndexOutOfBoundsException ex) {
            throw new IllegalArgumentException("Copy text: " + ex.getMessage(), ex);
        }
    }
}
