package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static dexdiff.Dex.*;

/** Related pins and the creator's name under a pin. */
abstract class RelatedRules extends BoardRules {
    RelatedRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /**
     * Hide related pins (#41): every pin page presenter's addDataSources asks the hook right in
     * front of each call that adds a related pins list (the grid, its filtered form, or the
     * refinement delegate's list), and a yes jumps right past that one call. The answer's local
     * is one nothing in the clean presenter reads from that call on.
     */
    void relatedPins(Contract c) {
        String hook = c.strings.get(0);
        List<Method> presenters = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            boolean related = false;
            for (Method m : cd.getMethods()) if (RELATED_PIN_GETTERS.contains(m.getName()) && m.getImplementation() != null) related = true;
            if (related) for (Method m : cd.getMethods()) if (m.getName().equals("addDataSources") && m.getReturnType().equals("V")
                    && m.getParameterTypes().size() == 1 && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null)
                presenters.add(m);
        }
        boolean found = !presenters.isEmpty();
        if (!found) fail("no pin page presenter adds its sections");
        for (Method presenter : presenters) {
            List<Instruction> was = instructions(presenter);
            List<Integer> adds = new ArrayList<>();
            for (int at = 2; at < was.size(); at++) if (relatedAdd(was, at)) adds.add(at);
            if (adds.isEmpty()) { fail(presenter + " adds no related pins list"); found = false; continue; }
            Method m = actual(presenter);
            List<Integer> sites = calls(m, hook, adds.size());
            if (m == null || sites.size() != adds.size()) { found = false; continue; }
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            FeatureFlow graph = new FeatureFlow(presenter);
            // Fold related pins hands the presenter over first, ahead of everything here.
            int lead = String.valueOf(reference(body.get(0))).startsWith(OWN + "pinterest/ui/RelatedPinsFold;->bind(") ? 1 : 0;
            for (int n = 0; n < sites.size(); n++) {
                int at = sites.get(n), add = adds.get(n);
                boolean skips = at == add + lead + 3 * n && at + 4 < body.size() && arguments(body.get(at)).isEmpty()
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 2).getOpcode() == Opcode.IF_NEZ
                        && firstRegister(body.get(at + 1)) == firstRegister(body.get(at + 2))
                        && String.valueOf(reference(body.get(at + 3))).equals(String.valueOf(reference(was.get(add))))
                        && arguments(body.get(at + 3)).equals(arguments(was.get(add)))
                        && layout.addresses.get(at + 2) + ((OffsetInstruction) body.get(at + 2)).getCodeOffset() == layout.addresses.get(at + 4)
                        && onlyFrom(m, at, at - 1);
                if (!skips) { fail(hook + " does not skip only a call that adds related pins in " + m); found = false; continue; }
                if (!unread(graph, was, add, firstRegister(body.get(at + 1)))) {
                    fail(hook + " borrows v" + firstRegister(body.get(at + 1)) + " in " + m + ", which the presenter still reads");
                    found = false;
                }
                remove(m, at, at + 3);
            }
        }
        if (!relatedLoading(c.strings.get(1), c.strings.get(2))) found = false;
        capability(c.callee, found);
    }

    /**
     * The pin page's loading indicator, found by the check its start logs: a yes from the hook
     * ends both wait states (its fields whose type has a COMPLETE of its own) the way the page's
     * own module event does, redraws the loading section through the indicator's one other
     * view-taking method when the section list the start checks is set, and returns. A no lands
     * on the clean start's first instruction.
     */
    boolean relatedLoading(String hook, String check) {
        Method watch = null;
        ClassDef indicator = null;
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method mm : cd.getMethods()) {
                if (mm.getImplementation() == null || AccessFlags.STATIC.isSet(mm.getAccessFlags())
                        || !mm.getReturnType().equals("V") || mm.getParameterTypes().isEmpty()) continue;
                boolean logs = false;
                for (Instruction i : instructions(mm)) if (reference(i) instanceof StringReference s && s.getString().equals(check)) logs = true;
                if (!logs) continue;
                if (watch != null) { fail("more than one pin page loading indicator start"); return false; }
                watch = mm;
                indicator = cd;
            }
        }
        if (watch == null) { fail("no pin page loading indicator"); return false; }
        Method m = actual(watch);
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return false;
        List<Instruction> was = instructions(watch), body = instructions(m);
        Set<String> states = new HashSet<>();
        for (Field f : indicator.getFields()) {
            ClassDef type = clean.classes.get(f.getType());
            if (AccessFlags.STATIC.isSet(f.getAccessFlags()) || type == null) continue;
            for (Field constant : type.getFields()) if (constant.getName().equals("COMPLETE") && constant.getType().equals(f.getType())
                    && AccessFlags.STATIC.isSet(constant.getAccessFlags())) states.add(f.getName());
        }
        String sections = null;
        for (Instruction i : was) {
            if (reference(i) instanceof StringReference) break;
            if (i.getOpcode() == Opcode.IGET_OBJECT && reference(i) instanceof FieldReference f && f.getDefiningClass().equals(indicator.getType())) {
                sections = f.toString();
                break;
            }
        }
        int self = parameter(m, -1), view = parameter(m, 0);
        boolean ok = sites.get(0) == 0 && states.size() == 2 && sections != null && body.size() == was.size() + 11
                && body.get(1).getOpcode() == Opcode.MOVE_RESULT && body.get(2).getOpcode() == Opcode.IF_EQZ
                && firstRegister(body.get(1)) == firstRegister(body.get(2)) && firstRegister(body.get(1)) < self;
        Layout layout = new Layout(m.getImplementation());
        int scratch = ok ? firstRegister(body.get(1)) : -1;
        Set<String> ended = new HashSet<>();
        for (int k = 0; ok && k < 2; k++) {
            Instruction read = body.get(3 + 2 * k), write = body.get(4 + 2 * k);
            ok = read.getOpcode() == Opcode.SGET_OBJECT && reference(read) instanceof FieldReference constant
                    && constant.getName().equals("COMPLETE") && write.getOpcode() == Opcode.IPUT_OBJECT
                    && reference(write) instanceof FieldReference state && state.getDefiningClass().equals(indicator.getType())
                    && state.getType().equals(constant.getType()) && constant.getDefiningClass().equals(constant.getType())
                    && firstRegister(read) == scratch && firstRegister(write) == scratch
                    && ((TwoRegisterInstruction) write).getRegisterB() == self && ended.add(state.getName());
        }
        ok = ok && ended.equals(states)
                && body.get(7).getOpcode() == Opcode.IGET_OBJECT && String.valueOf(reference(body.get(7))).equals(sections)
                && firstRegister(body.get(7)) == scratch && ((TwoRegisterInstruction) body.get(7)).getRegisterB() == self
                && body.get(8).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(8)) == scratch
                && layout.addresses.get(8) + ((OffsetInstruction) body.get(8)).getCodeOffset() == layout.addresses.get(10)
                && body.get(9).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(body.get(9)) instanceof MethodReference redraw
                && redraw.getDefiningClass().equals(indicator.getType()) && !redraw.getName().equals(watch.getName())
                && redraw.getReturnType().equals("V")
                && redraw.getParameterTypes().size() == 1 && redraw.getParameterTypes().get(0).toString().equals(watch.getParameterTypes().get(0).toString())
                && arguments(body.get(9)).equals(List.of(self, view))
                && body.get(10).getOpcode() == Opcode.RETURN_VOID
                && layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() == layout.addresses.get(11);
        if (!ok) { fail(hook + " does not end only the loading indicator's related pins wait in " + m); return false; }
        remove(m, 0, 11);
        return true;
    }

    /**
     * True when [at] adds a related pins list: a one-argument void call whose argument is what the
     * call right before it returned, from a related grid getter or from the refinement delegate's
     * one getter.
     */
    static boolean relatedAdd(List<Instruction> body, int at) {
        Instruction add = body.get(at), result = body.get(at - 1), source = body.get(at - 2);
        if (add.getOpcode() != Opcode.INVOKE_VIRTUAL || !(reference(add) instanceof MethodReference call)
                || !call.getReturnType().equals("V") || call.getParameterTypes().size() != 1 || arguments(add).size() != 2) return false;
        if (result.getOpcode() != Opcode.MOVE_RESULT_OBJECT || firstRegister(result) != arguments(add).get(1)) return false;
        if (!(reference(source) instanceof MethodReference getter)) return false;
        if (RELATED_PIN_GETTERS.contains(getter.getName())) return true;
        if (at < 4 || source.getOpcode() != Opcode.INVOKE_VIRTUAL || arguments(source).size() != 1) return false;
        Instruction delegate = body.get(at - 3);
        return delegate.getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(delegate) == arguments(source).get(0)
                && reference(body.get(at - 4)) instanceof MethodReference owner && owner.getName().equals(RELATED_REFINEMENT_GETTER);
    }

    /**
     * Hide creator name on pins (#41): the collector that draws the pin page's creator row hands
     * the row's avatar to the hook where every branch of that drawing meets, right in front of the
     * row's padding, so the padding is reached only through the hook. The avatar's local is one
     * nothing in the clean collector reads from there on.
     */
    void creatorName(Contract c) {
        String hook = c.strings.get(0);
        ClassDef row = clean.classes.get(CREATOR_ATTRIBUTION);
        if (row == null) { capability(c.callee, false); return; }
        List<Field> avatars = new ArrayList<>();
        for (Field f : row.getFields()) if (f.getType().equals(GESTALT_AVATAR)) avatars.add(f);
        List<Method> collectors = new ArrayList<>();
        List<Integer> pads = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) for (Method m : cd.getMethods()) {
            if (m.getImplementation() == null) continue;
            List<Instruction> body = instructions(m);
            if (body.stream().noneMatch(i -> reference(i) instanceof FieldReference f && f.getDefiningClass().equals(CREATOR_ATTRIBUTION))) continue;
            for (int at = 0; at < body.size(); at++) if (padsCreatorRow(body, at)) { collectors.add(m); pads.add(at); }
        }
        if (avatars.size() != 1 || collectors.size() != 1) { capability(c.callee, false); return; }
        String avatar = CREATOR_ATTRIBUTION + "->" + avatars.get(0).getName() + ":" + GESTALT_AVATAR;
        Method collector = collectors.get(0);
        int pad = pads.get(0);
        List<Instruction> was = instructions(collector);
        int view = ((TwoRegisterInstruction) was.get(pad)).getRegisterB();
        Method m = actual(collector);
        List<Integer> sites = calls(m, hook, 1);
        boolean handed = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = sites.get(0);
            int scratch = at >= 1 ? firstRegister(body.get(at - 1)) : -1;
            handed = at == pad + 1 && at + 1 < body.size()
                    && body.get(at - 1).getOpcode() == Opcode.IGET_OBJECT
                    && String.valueOf(reference(body.get(at - 1))).equals(avatar)
                    && ((TwoRegisterInstruction) body.get(at - 1)).getRegisterB() == view
                    && scratch != view && scratch >= 0 && scratch <= 15 && scratch < parameter(m, -1)
                    && arguments(body.get(at)).equals(List.of(scratch))
                    && at + 1 < body.size() && body.get(at + 1).getOpcode() == Opcode.IGET_OBJECT
                    && String.valueOf(reference(body.get(at + 1))).equals(String.valueOf(reference(was.get(pad))))
                    && firstRegister(body.get(at + 1)) == firstRegister(was.get(pad))
                    && ((TwoRegisterInstruction) body.get(at + 1)).getRegisterB() == view
                    && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 1, at);
            if (!handed) fail(hook + " doesn't take the creator row's avatar where every branch meets before its padding in " + m);
            else if (!unread(new FeatureFlow(collector), was, pad, scratch)) {
                fail(hook + " borrows v" + scratch + " in " + m + ", which the collector still reads after the padding");
                handed = false;
            }
            remove(m, at - 1, at + 1);
        }
        capability(c.callee, handed);
    }

    /**
     * True when [at] is the layout read that starts the creator row's padding: its outer layout and
     * top padding read from the same register, a zero, then setPaddingRelative on the layout with
     * that top and the zero as its bottom. The start and end sizes are worked out earlier. 14.45.0
     * reads the layout, then the top; 14.46.0 reads the top first, into another register, with a
     * branch for a zero top jumping straight to the layout read, so the layout read is where both
     * meet.
     */
    static boolean padsCreatorRow(List<Instruction> body, int at) {
        if (at < 0 || at >= body.size()) return false;
        Instruction layout = body.get(at);
        if (layout.getOpcode() != Opcode.IGET_OBJECT || !(reference(layout) instanceof FieldReference outer)
                || !outer.getDefiningClass().equals(CREATOR_ATTRIBUTION) || !outer.getType().equals("Landroid/widget/LinearLayout;")) return false;
        int row = ((TwoRegisterInstruction) layout).getRegisterB();
        java.util.function.IntPredicate readsTop = k -> k >= 0 && k < body.size() && body.get(k).getOpcode() == Opcode.IGET
                && ((TwoRegisterInstruction) body.get(k)).getRegisterB() == row
                && reference(body.get(k)) instanceof FieldReference size && size.getDefiningClass().equals(CREATOR_ATTRIBUTION) && size.getType().equals("I");
        int topAt;
        if (readsTop.test(at + 1)) topAt = at + 1;
        else if (readsTop.test(at - 1) && firstRegister(body.get(at - 1)) != firstRegister(layout)) topAt = at - 1;
        else return false;
        int last = Math.max(at, topAt);
        if (last + 2 >= body.size()) return false;
        Instruction top = body.get(topAt), zero = body.get(last + 1), pad = body.get(last + 2);
        if (zero.getOpcode() != Opcode.CONST_4 || ((NarrowLiteralInstruction) zero).getNarrowLiteral() != 0) return false;
        if (pad.getOpcode() != Opcode.INVOKE_VIRTUAL || !String.valueOf(reference(pad)).equals("Landroid/view/View;->setPaddingRelative(IIII)V")) return false;
        List<Integer> padding = arguments(pad);
        return padding.size() == 5 && padding.get(0) == firstRegister(layout) && padding.get(2) == firstRegister(top)
                && padding.get(4) == firstRegister(zero);
    }
}
