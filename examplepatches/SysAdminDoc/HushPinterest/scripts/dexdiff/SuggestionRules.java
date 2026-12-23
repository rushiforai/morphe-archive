package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** The feedback flyout, topic suggestions and recent searches. */
abstract class SuggestionRules extends ShareRules {
    SuggestionRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /**
     * The pin's "See more like this?" answer. The pin model is the outer class of the classes that
     * load the JSON name, the one holding a Boolean field annotated with it, and the getter is its
     * one instance method taking nothing and answering a Boolean that reads the field. The hook takes
     * the register each of the getter's returns hands back, right before that return, and its answer
     * replaces it, and the return is reached only through the hook. Found in the clean target, never
     * from the hook.
     */
    void feedbackFlyout(Contract c) {
        String hook = c.strings.get(0), json = c.strings.get(1);
        Set<String> owners = new TreeSet<>();
        for (Method m : clean.holding(json)) {
            String type = m.getDefiningClass();
            owners.add(type.contains("$") ? type.substring(0, type.indexOf('$')) + ";" : type);
        }
        // Like the patch, a build where nothing reads the name has no bubble to hide, and the flag stays off.
        if (owners.isEmpty()) { capability(c.callee, false); return; }
        List<Field> fields = new ArrayList<>();
        for (String owner : owners) {
            ClassDef cd = clean.classes.get(owner);
            if (cd != null) for (Field f : cd.getFields()) if (f.getType().equals("Ljava/lang/Boolean;") && jsonNamed(f, json)) fields.add(f);
        }
        boolean found = false;
        if (fields.size() != 1) fail("the pin's " + json + " field has " + fields.size() + " clean fields, expected 1");
        else {
            Field field = fields.get(0);
            List<Method> getters = new ArrayList<>();
            for (Method m : clean.classes.get(field.getDefiningClass()).getMethods()) {
                if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getParameterTypes().isEmpty()
                        || !m.getReturnType().equals("Ljava/lang/Boolean;") || m.getImplementation() == null) continue;
                for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.IGET_OBJECT && reference(i) instanceof FieldReference read
                        && read.getDefiningClass().equals(field.getDefiningClass()) && read.getName().equals(field.getName())
                        && read.getType().equals(field.getType())) { getters.add(m); break; }
            }
            Method getter = unique(getters, "the pin's " + json + " getter");
            List<Integer> returns = new ArrayList<>();
            List<Instruction> was = getter == null ? List.of() : instructions(getter);
            for (int at = 0; at < was.size(); at++) if (was.get(at).getOpcode() == Opcode.RETURN_OBJECT) returns.add(at);
            // 14.45.0's getter had one return; 14.46.0's answers FALSE early when the field is
            // unset, so every return carries the answer out through the hook.
            if (getter != null && returns.isEmpty()) fail(getter + " never returns");
            Method m = returns.isEmpty() ? null : actual(getter);
            List<Integer> sites = calls(m, hook, returns.size());
            if (m != null && sites.size() == returns.size()) {
                List<Instruction> body = instructions(m);
                found = true;
                for (int n = 0; n < returns.size(); n++) {
                    int handed = firstRegister(was.get(returns.get(n))), at = sites.get(n);
                    boolean here = at == returns.get(n) + 2 * n && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(handed))
                            && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == handed
                            && body.get(at + 2).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(at + 2)) == handed
                            && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
                    if (here) remove(m, at, at + 2);
                    found &= here;
                }
                if (!found) fail(hook + " does not stand between every path and each return in " + m);
            }
        }
        capability(c.callee, found);
    }

    static final String TOPIC_BINDER = "Presenter bound to BubblesListView must be of type BubblesListPresenter";

    /**
     * Pinterest's topic suggestion row. The binder that logs the row's presenter error reads an
     * int field (a byte tag on 14.46.0) of its own class from this and packed-switches on it. Every arm the switch starts,
     * the fall-through or a case, begins by casting the binder's view parameter to an interface, and
     * the row's arm is the one whose code reaches that log line (the fall-through in 14.39.0 and
     * 14.43.0, a case in 14.40.0). The row hook goes right after that arm's cast with the view
     * parameter, reached only from the cast. The row's view, the one class implementing the cast's
     * interface, gains an onMeasure passing itself and each spec through the measure hook before
     * its superclass measures. Both are found in the clean target, never from the hooks.
     */
    void topicSuggestions(Contract c) {
        String rowHook = c.strings.get(0), measureHook = c.strings.get(1);
        List<Method> binders = new ArrayList<>();
        for (Method m : clean.holding(TOPIC_BINDER)) if (topicBinder(m)) binders.add(m);
        Method binder = unique(binders, "topic row binder");
        boolean row = false, measured = false;
        if (binder != null) {
            List<Instruction> was = instructions(binder);
            int view = parameter(binder, 0);
            List<Integer> arms = new ArrayList<>();
            for (int start : topicArmsReachingLog(binder)) {
                Instruction cast = was.get(start);
                if (cast.getOpcode() == Opcode.CHECK_CAST && firstRegister(cast) == view) arms.add(start);
            }
            String face = null;
            int arm = -1;
            boolean viewWritten = false;
            for (int k = 0; k <= topicSwitchAt(was); k++) viewWritten |= writes(was.get(k), view);
            if (arms.size() != 1 || viewWritten) {
                fail("the topic row binder " + binder + " has no one arm reaching its log line that casts its untouched view parameter");
            } else {
                arm = arms.get(0);
                face = String.valueOf(reference(was.get(arm)));
            }
            Method m = actual(binder);
            List<Integer> sites = calls(m, rowHook, 1);
            if (face != null && m != null && sites.size() == 1) {
                List<Instruction> body = instructions(m);
                int at = sites.get(0);
                row = at == arm + 1 && arguments(body.get(at)).equals(List.of(view))
                        && body.get(arm).getOpcode() == Opcode.CHECK_CAST && firstRegister(body.get(arm)) == view
                        && face.equals(String.valueOf(reference(body.get(arm)))) && onlyFrom(m, at, arm);
                if (!row) fail(rowHook + " does not take the view right after the topic row arm's cast in " + m);
                else remove(m, at, at + 1);
            }
            List<ClassDef> implementers = new ArrayList<>();
            if (face != null) for (ClassDef cd : clean.classes.values())
                if (!cd.getType().startsWith(OWN) && cd.getInterfaces().contains(face)) implementers.add(cd);
            ClassDef rowView = face == null ? null : uniqueClass(implementers, "topic row view");
            if (rowView != null) measured = rowMeasure(rowView, measureHook, "topic row");
        }
        capability(c.callee, row && measured);
    }

    /** Where the binder's switch starts an arm: right after the switch, then at each of its cases. */
    List<Integer> topicArms(Method m) {
        Layout layout = new Layout(m.getImplementation());
        int at = topicSwitchAt(layout.instructions);
        List<Integer> starts = new ArrayList<>(List.of(at + 1));
        int switchAt = layout.addresses.get(at);
        Instruction payload = layout.byAddress.get(switchAt + ((OffsetInstruction) layout.instructions.get(at)).getCodeOffset());
        if (payload instanceof SwitchPayload) for (SwitchElement element : ((SwitchPayload) payload).getSwitchElements()) {
            int index = layout.addresses.indexOf(switchAt + element.getOffset());
            if (index >= 0 && !starts.contains(index)) starts.add(index);
        }
        return starts;
    }

    /**
     * The arm starts whose code reaches the binder's TOPIC_BINDER log line, along branches, cases
     * and handlers, stopping at a return, a throw or another arm's start.
     */
    List<Integer> topicArmsReachingLog(Method m) {
        List<Instruction> body = instructions(m);
        List<Integer> starts = topicArms(m);
        FeatureFlow graph = new FeatureFlow(m);
        List<Integer> reaching = new ArrayList<>();
        for (int start : starts) {
            BitSet seen = new BitSet();
            Deque<Integer> work = new ArrayDeque<>(List.of(start));
            while (!work.isEmpty()) {
                int k = work.poll();
                if (seen.get(k)) continue;
                seen.set(k);
                if (reference(body.get(k)) instanceof StringReference s && s.getString().equals(TOPIC_BINDER)) {
                    reaching.add(start);
                    break;
                }
                for (int next : graph.normal.get(k)) if (!starts.contains(next)) work.add(next);
                for (int next : graph.handlers.get(k)) if (!starts.contains(next)) work.add(next);
            }
        }
        return reaching;
    }

    /**
     * The presenter's dismissal: a new event built from one or two constants (14.40.0 added its
     * slide-out flag), then posted to the presenter's event bus.
     */
    boolean dismissal(List<Opcode> opcodes) {
        int size = opcodes.size();
        if (size < 6 || size > 7 || opcodes.get(0) != Opcode.NEW_INSTANCE) return false;
        for (int at = 1; at < size - 4; at++) if (opcodes.get(at) != Opcode.CONST_4) return false;
        return opcodes.subList(size - 4, size).equals(List.of(Opcode.INVOKE_DIRECT, Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID));
    }

    /**
     * The topic row binder's shape, as the patch finds it: its discriminator read from this first,
     * an int field through 14.45.0 or R8's byte tag on 14.46.0, then the switch topicSwitchAt finds.
     */
    boolean topicBinder(Method m) {
        if (m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getReturnType().equals("V")
                || m.getParameterTypes().isEmpty() || !m.getParameterTypes().get(0).toString().startsWith("L")) return false;
        List<Instruction> body = instructions(m);
        if (body.isEmpty() || !(reference(body.get(0)) instanceof FieldReference f)
                || !(body.get(0).getOpcode() == Opcode.IGET && f.getType().equals("I") || body.get(0).getOpcode() == Opcode.IGET_BYTE && f.getType().equals("B"))
                || !f.getDefiningClass().equals(m.getDefiningClass())
                || ((TwoRegisterInstruction) body.get(0)).getRegisterB() != parameter(m, -1)) return false;
        int switchAt = topicSwitchAt(body);
        return switchAt > 0 && switchAt + 1 < body.size();
    }

    /**
     * Where the binder's packed-switch sits: the first one after the discriminator's read at 0, on
     * the register that read wrote, with only constant loads into other registers between (none
     * through 14.45.0, a const/4 on 14.46.0). -1 when there's none.
     */
    static int topicSwitchAt(List<Instruction> body) {
        if (body.isEmpty() || !(body.get(0) instanceof TwoRegisterInstruction read)) return -1;
        for (int at = 1; at < body.size(); at++) {
            Instruction i = body.get(at);
            if (i.getOpcode() == Opcode.PACKED_SWITCH) return firstRegister(i) == read.getRegisterA() ? at : -1;
            if (!List.of(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16).contains(i.getOpcode())
                    || firstRegister(i) == read.getRegisterA()) return -1;
        }
        return -1;
    }

    /**
     * The row view's added onMeasure: the measure hook with the view and its width spec, then with
     * the view and its height spec, each answer back in its own register, then the superclass's
     * onMeasure with both, and nothing else. [what] names the row in failures. A view that measured
     * itself in the clean target would need another hook.
     */
    boolean rowMeasure(ClassDef rowView, String measureHook, String what) {
        String type = rowView.getType(), key = type + "->onMeasure(II)V";
        if (clean.methods.containsKey(key) || !canOverride(type, "onMeasure", "(II)V")) {
            fail("the " + what + " view " + type + " has an onMeasure of its own or one it can't override");
            return false;
        }
        Method m = actual(key);
        List<Integer> sites = calls(m, measureHook, 2);
        if (m == null || sites.size() != 2) return false;
        List<Instruction> body = instructions(m);
        int self = parameter(m, -1), width = parameter(m, 0), height = parameter(m, 1);
        boolean prefix = sites.equals(List.of(0, 2)) && body.size() > 4
                && arguments(body.get(0)).equals(List.of(self, width)) && arguments(body.get(2)).equals(List.of(self, height))
                && isMoveResult(body.get(1).getOpcode()) && firstRegister(body.get(1)) == width
                && isMoveResult(body.get(3).getOpcode()) && firstRegister(body.get(3)) == height;
        if (!prefix) { fail(measureHook + " does not pass the " + what + " and each spec, in place, first in " + m); return false; }
        remove(m, 0, 4);
        List<Instruction> retained = retained(m, edits.get(m.toString()));
        List<Integer> args = List.of(self, width, height);
        boolean inherited = retained.size() == 2 && retained.get(0).getOpcode().name.startsWith("invoke-super")
                && retained.get(1).getOpcode() == Opcode.RETURN_VOID && reference(retained.get(0)) instanceof MethodReference call
                && call.getDefiningClass().equals(rowView.getSuperclass()) && call.getName().equals("onMeasure")
                && descriptor(call).equals("(II)V") && arguments(retained.get(0)).equals(args);
        if (!inherited) fail(m + " lost its inherited original behavior");
        return inherited;
    }

    static final String TYPEAHEAD_ROW = "Lcom/pinterest/feature/search/typeahead/view/SearchTypeaheadTextCell;";
    static final String RECENT_SEARCH_PILL = "Lcom/pinterest/feature/search/typeahead/view/SearchTypeaheadRecentSearchPillView;";
    static final String RECENT_ROW_BIND = "(Ljava/lang/String;Z)V";

    /**
     * The row of the screen tapping the search bar opens, which shows recent searches and
     * suggestions for typed text alike. Its (String, boolean) bind, the one abstract method of
     * that shape on the interfaces it shares with the recent-search pill, starts with the row
     * hook taking the row and that boolean, true for a row given the clear button only recent
     * searches get. The row gains an onMeasure through the measure hook like the topic row's.
     * Both are found in the clean target, never from the hooks.
     */
    void recentSearchRows(Contract c) {
        String rowHook = c.strings.get(0), measureHook = c.strings.get(1);
        ClassDef row = clean.classes.get(TYPEAHEAD_ROW), pill = clean.classes.get(RECENT_SEARCH_PILL);
        if (row == null || pill == null) {
            fail("the typing-screen row " + TYPEAHEAD_ROW + " or the recent-search pill " + RECENT_SEARCH_PILL + " is missing");
            capability(c.callee, false);
            return;
        }
        List<Method> declared = new ArrayList<>();
        for (String face : row.getInterfaces()) {
            ClassDef owner = clean.classes.get(face);
            if (owner == null || !pill.getInterfaces().contains(face) || !AccessFlags.INTERFACE.isSet(owner.getAccessFlags())) continue;
            for (Method m : owner.getMethods())
                if (AccessFlags.ABSTRACT.isSet(m.getAccessFlags()) && descriptor(m).equals(RECENT_ROW_BIND)) declared.add(m);
        }
        Method shape = unique(declared, "recent search bind on the typing-screen row's interface");
        boolean bound = false;
        if (shape != null) {
            Method bind = clean.methods.get(TYPEAHEAD_ROW + "->" + shape.getName() + RECENT_ROW_BIND);
            if (bind == null || bind.getImplementation() == null || AccessFlags.STATIC.isSet(bind.getAccessFlags())) {
                fail("the typing-screen row has no recent search bind " + shape.getName() + RECENT_ROW_BIND);
            } else {
                Method m = actual(bind);
                List<Integer> sites = calls(m, rowHook, 1);
                if (m != null && sites.size() == 1) {
                    bound = sites.get(0) == 0 && arguments(instructions(m).get(0)).equals(List.of(parameter(m, -1), parameter(m, 1)));
                    if (!bound) fail(rowHook + " does not take the row and its clear-button flag first in " + m);
                    else remove(m, 0, 1);
                }
            }
        }
        boolean measured = rowMeasure(row, measureHook, "typing-screen row");
        capability(c.callee, bound && measured);
    }

    static final String RECENT_SEARCH_CELL = "Lcom/pinterest/feature/search/landing/view/SlpRecentSearchCell;";
    static final String GESTALT_TEXT = "Lcom/pinterest/gestalt/text/GestaltText;";

    /**
     * The search page's Recent searches block, which holds the heading and the recent-search
     * cells. The one method building those cells keeps them in an ArrayList on the block, so the
     * block is the Android view whose ArrayList that method reads, and it holds the heading text. It folds through the cells'
     * own visibility and measure hooks, as overrides of a block with no onMeasure of its own.
     */
    void recentSearchHeading(Contract c) {
        List<Method> builders = new ArrayList<>();
        for (Method m : clean.methods.values()) if (!m.getDefiningClass().equals(RECENT_SEARCH_CELL)
                && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.NEW_INSTANCE && RECENT_SEARCH_CELL.equals(String.valueOf(reference(i)))))
            builders.add(m);
        Method builder = unique(builders, "the method that builds recent-search cells");
        String block = null;
        if (builder != null) {
            Set<String> owners = new TreeSet<>();
            for (Instruction i : instructions(builder)) if (reference(i) instanceof FieldReference f
                    && f.getType().equals("Ljava/util/ArrayList;") && frameworkView(f.getDefiningClass())) owners.add(f.getDefiningClass());
            if (owners.size() == 1) block = owners.iterator().next();
            else fail("the recent-search cell builder reads " + owners.size() + " view lists, expected 1: " + owners);
        }
        if (block != null) {
            boolean heading = false;
            for (Field f : clean.classes.get(block).getFields())
                if (f.getType().equals(GESTALT_TEXT) && !AccessFlags.STATIC.isSet(f.getAccessFlags())) heading = true;
            if (!heading) {
                fail("the recent searches block " + block + " holds no heading text, so it may be a wider view");
                block = null;
            }
        }
        boolean folded = block != null && !clean.methods.containsKey(block + "->onMeasure(II)V")
                && canOverride(block, "setVisibility", "(I)V") && canOverride(block, "onMeasure", "(II)V");
        if (block != null && !folded) fail("the recent searches block " + block + " measures itself or can't be overridden");
        if (folded) view(block, c.strings.get(0), c.strings.get(1), null);
        capability(c.callee, folded);
    }
}
