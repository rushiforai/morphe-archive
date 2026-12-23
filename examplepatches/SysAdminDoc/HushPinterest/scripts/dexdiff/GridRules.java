package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** The AI label, grid titles and the grid's menu button. */
abstract class GridRules extends HistoryRules {
    GridRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    static final String AI_LABEL = "digital_media_source_type_label";

    /**
     * The AI label choice (#48): every reader of the label's JSON name sits in the pin model or
     * one of its inner classes, the model holds the one String field of that name, and its
     * getter (the instance method taking nothing that reads it) hands its one answer to the hook
     * right in front of its return, on the return's register. A build without that shape leaves
     * the choice out, as the patch does.
     */
    void aiLabel(Contract c) {
        String hook = c.strings.get(0);
        Method getter = aiLabelGetter();
        if (getter == null) { capability(c.callee, false); return; }
        List<Instruction> was = instructions(getter);
        List<Integer> returns = new ArrayList<>();
        for (int at = 0; at < was.size(); at++) if (was.get(at).getOpcode() == Opcode.RETURN_OBJECT) returns.add(at);
        if (returns.size() != 1) { capability(c.callee, false); return; }
        Method m = actual(getter);
        List<Integer> sites = calls(m, hook, 1);
        boolean ok = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int handed = firstRegister(was.get(returns.get(0))), at = sites.get(0);
            ok = at == returns.get(0) && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(handed))
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == handed
                    && body.get(at + 2).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(at + 2)) == handed
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
            if (!ok) fail(hook + " doesn't take the AI label right in front of its getter's return in " + m);
            else remove(m, at, at + 2);
        }
        capability(c.callee, ok);
    }

    /**
     * The clean pin model's getter for its AI label: every reader of the label's JSON name sits in
     * the model or one of its inner classes, the model holds the one String field of that name, and
     * the getter is the instance method taking nothing that reads it. Null without that shape.
     */
    Method aiLabelGetter() {
        Set<String> models = new TreeSet<>();
        for (Method m : clean.holding(AI_LABEL)) {
            String type = m.getDefiningClass();
            models.add(type.contains("$") ? type.substring(0, type.indexOf('$')) + ";" : type);
        }
        List<Field> fields = new ArrayList<>();
        for (String model : models) {
            ClassDef cd = clean.classes.get(model);
            if (cd != null) for (Field f : cd.getFields()) if (f.getType().equals("Ljava/lang/String;") && jsonNamed(f, AI_LABEL)) fields.add(f);
        }
        if (fields.size() != 1) return null;
        Field field = fields.get(0);
        List<Method> getters = new ArrayList<>();
        for (Method m : clean.classes.get(field.getDefiningClass()).getMethods()) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getParameterTypes().isEmpty()
                    || !m.getReturnType().equals("Ljava/lang/String;") || m.getImplementation() == null) continue;
            for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.IGET_OBJECT && reference(i) instanceof FieldReference read
                    && read.getDefiningClass().equals(field.getDefiningClass()) && read.getName().equals(field.getName())
                    && read.getType().equals(field.getType())) { getters.add(m); break; }
        }
        return getters.size() == 1 ? getters.get(0) : null;
    }

    static final String AI_TYPE_FIELD = "pin.digital_media_source_type", AI_LABEL_FIELD = "pin." + AI_LABEL;

    /**
     * The AI label with the pin (#48), two places on one hook, both or neither.
     *
     * <p>The pin field list every pin list shares (of the static methods taking one object and
     * answering nothing that load the AI kind's request field, the one calling none of the others,
     * holding no try block and not yet naming the label's field) asks the hook right in front of its
     * one return-void, and on yes adds the label's request field to the list it was handed, with the
     * call it adds the kind's field with, through a register of its own.
     *
     * <p>The pin page's image module (the one updatePin taking the pin that reads the label before
     * handing the pin on to the closeup base module's updatePin) asks the hook right in front of that
     * read, and on yes, when the field the label code reads the view from is still empty, keeps the
     * pin, asks whether it shows for the pin and, if so, makes its view, all through the base module,
     * every no branching to the read. Its scratch register is one nothing reads after the read.
     */
    void aiLabelFirst(Contract c) {
        String hook = c.strings.get(0);
        Method getter = aiLabelGetter();
        if (getter == null) { capability(c.callee, false); return; }
        // The shared pin field list.
        List<Method> adders = new ArrayList<>();
        for (Method m : clean.holding(AI_TYPE_FIELD)) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("V") && m.getParameterTypes().size() == 1
                    && m.getParameterTypes().get(0).toString().startsWith("L")) adders.add(m);
        }
        List<Method> shared = new ArrayList<>();
        for (Method m : adders) {
            boolean callsAnother = false;
            for (Method other : adders) if (!callSites(instructions(m), other.toString()).isEmpty()) callsAnother = true;
            if (!callsAnother) shared.add(m);
        }
        if (shared.size() != 1 || clean.holding(AI_LABEL_FIELD).contains(shared.get(0))
                || !shared.get(0).getImplementation().getTryBlocks().isEmpty()) { capability(c.callee, false); return; }
        Method fieldList = shared.get(0);
        List<Instruction> list = instructions(fieldList);
        int listRegister = fieldList.getImplementation().getRegisterCount() - 1, named = -1, returned = -1;
        for (int k = 0; k < list.size(); k++) {
            if (reference(list.get(k)) instanceof StringReference s && s.getString().equals(AI_TYPE_FIELD)) named = named == -1 ? k : -2;
            if (list.get(k).getOpcode() == Opcode.RETURN_VOID) returned = returned == -1 ? k : -2;
        }
        if (named < 0 || returned < 0 || named + 1 >= list.size() || list.get(named + 1).getOpcode() != Opcode.INVOKE_VIRTUAL
                || !arguments(list.get(named + 1)).equals(List.of(listRegister, firstRegister(list.get(named))))) {
            capability(c.callee, false); return;
        }
        String add = String.valueOf(reference(list.get(named + 1)));
        // The image module.
        String pin = getter.getDefiningClass(), read = getter.toString();
        String handOn = CLOSEUP_MODULE + "->updatePin(" + pin + ")V";
        List<Method> modules = new ArrayList<>();
        List<Integer> reads = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || !m.getName().equals("updatePin") || AccessFlags.STATIC.isSet(m.getAccessFlags())
                    || !m.getReturnType().equals("V") || m.getParameterTypes().size() != 1 || !m.getParameterTypes().get(0).toString().equals(pin)) continue;
            List<Instruction> body = instructions(m);
            List<Integer> label = callSites(body, read), handed = callSites(body, handOn);
            if (!label.isEmpty() && !handed.isEmpty() && body.get(handed.get(0)).getOpcode() == Opcode.INVOKE_SUPER && handed.get(0) > label.get(0)) {
                modules.add(m);
                reads.add(label.get(0));
            }
        }
        if (modules.size() != 1) { capability(c.callee, false); return; }
        Method module = modules.get(0);
        List<Instruction> was = instructions(module);
        int labelAt = reads.get(0), self = module.getImplementation().getRegisterCount() - 2;
        String view = null;
        for (int k = labelAt + 1; k < was.size() && view == null; k++) {
            if (was.get(k).getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) was.get(k)).getRegisterB() == self)
                view = String.valueOf(reference(was.get(k)));
        }
        if (view == null) { capability(c.callee, false); return; }
        boolean ok = true;
        // The field list's two-way add.
        Method listed = actual(fieldList);
        List<Integer> listSites = calls(listed, hook, 1);
        if (listed != null && listSites.size() == 1) {
            List<Instruction> body = instructions(listed);
            Layout code = new Layout(listed.getImplementation());
            int at = listSites.get(0), scratch = at + 1 < body.size() ? firstRegister(body.get(at + 1)) : -1;
            boolean shaped = at == returned && at + 5 < body.size() && arguments(body.get(at)).isEmpty()
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && scratch != listRegister
                    && body.get(at + 2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(at + 2)) == scratch && branchTarget(code, at + 2) == at + 5
                    && body.get(at + 3).getOpcode() == Opcode.CONST_STRING && firstRegister(body.get(at + 3)) == scratch
                    && reference(body.get(at + 3)) instanceof StringReference s && s.getString().equals(AI_LABEL_FIELD)
                    && body.get(at + 4).getOpcode() == Opcode.INVOKE_VIRTUAL && String.valueOf(reference(body.get(at + 4))).equals(add)
                    && arguments(body.get(at + 4)).equals(List.of(listRegister, scratch))
                    && body.get(at + 5).getOpcode() == Opcode.RETURN_VOID
                    && onlyFrom(listed, at + 1, at) && onlyFrom(listed, at + 3, at + 2) && onlyFrom(listed, at + 4, at + 3);
            if (!shaped) { fail(hook + " doesn't add " + AI_LABEL_FIELD + " right in front of the shared pin field list's return in " + listed); ok = false; }
            else remove(listed, at, at + 5);
        } else ok = false;
        // The image module's early view.
        Method bound = actual(module);
        List<Integer> moduleSites = calls(bound, hook, 1);
        if (bound != null && moduleSites.size() == 1) {
            List<Instruction> body = instructions(bound);
            Layout code = new Layout(bound.getImplementation());
            int at = moduleSites.get(0), scratch = at + 1 < body.size() ? firstRegister(body.get(at + 1)) : -1;
            List<Opcode> shape = List.of(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.IF_NEZ,
                    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL);
            boolean shaped = at == labelAt && at + shape.size() < body.size() && scratch != self && scratch != self + 1
                    && unread(new FeatureFlow(module), was, labelAt, scratch);
            for (int k = 0; shaped && k < shape.size(); k++) shaped = body.get(at + k).getOpcode() == shape.get(k);
            shaped = shaped && arguments(body.get(at)).isEmpty()
                    && firstRegister(body.get(at + 2)) == scratch && branchTarget(code, at + 2) == at + 10
                    && firstRegister(body.get(at + 3)) == scratch && ((TwoRegisterInstruction) body.get(at + 3)).getRegisterB() == self
                    && String.valueOf(reference(body.get(at + 3))).equals(view)
                    && firstRegister(body.get(at + 4)) == scratch && branchTarget(code, at + 4) == at + 10
                    && String.valueOf(reference(body.get(at + 5))).equals(CLOSEUP_MODULE + "->setPin(" + pin + ")V")
                    && arguments(body.get(at + 5)).equals(List.of(self, self + 1))
                    && String.valueOf(reference(body.get(at + 6))).equals(CLOSEUP_MODULE + "->shouldShowForPin()Z")
                    && arguments(body.get(at + 6)).equals(List.of(self))
                    && firstRegister(body.get(at + 7)) == scratch
                    && firstRegister(body.get(at + 8)) == scratch && branchTarget(code, at + 8) == at + 10
                    && String.valueOf(reference(body.get(at + 9))).equals(CLOSEUP_MODULE + "->createViewIfNecessary()V")
                    && arguments(body.get(at + 9)).equals(List.of(self))
                    && String.valueOf(reference(body.get(at + 10))).equals(read);
            for (int k : List.of(1, 3, 5, 6, 7, 9)) shaped = shaped && onlyFrom(bound, at + k, at + k - 1);
            if (!shaped) { fail(hook + " doesn't make the image module's view before its AI label read in " + bound); ok = false; }
            else remove(bound, at, at + 10);
        } else ok = false;
        capability(c.callee, ok);
    }

    static final String SHORT_TITLES = "enabled_suppress_short_titles", OVERFLOW_PADDING = "overflow_top_padding";

    /**
     * Grid titles: the grid cell (the one method answering nothing, with parameters, that loads
     * the short titles experiment) asks a static step for the pin's title with its own
     * parameters, the last such call before that load. The step starts with the hook: on yes it
     * answers a blank title from a local register, and on no it branches to its original first
     * instruction. A build without that shape leaves the switch out.
     */
    void gridTitles(Contract c) {
        String hook = c.strings.get(0);
        List<Method> cells = new ArrayList<>();
        for (Method m : clean.holding(SHORT_TITLES)) if (m.getReturnType().equals("V") && !m.getParameterTypes().isEmpty()) cells.add(m);
        if (cells.size() != 1) { capability(c.callee, false); return; }
        Method cell = cells.get(0);
        List<Instruction> cellBody = instructions(cell);
        int flag = -1;
        for (int k = 0; k < cellBody.size() && flag < 0; k++)
            if (reference(cellBody.get(k)) instanceof StringReference s && s.getString().equals(SHORT_TITLES)) flag = k;
        String own = descriptor(cell).substring(0, descriptor(cell).indexOf(')') + 1);
        MethodReference call = null;
        for (int k = 0; k < flag; k++) {
            Instruction i = cellBody.get(k);
            if ((i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE) && reference(i) instanceof MethodReference r
                    && descriptor(r).equals(own + "Ljava/lang/String;")) call = r;
        }
        if (call == null) { capability(c.callee, false); return; }
        MethodReference asked = call;
        List<Method> sources = new ArrayList<>();
        ClassDef owner = clean.classes.get(asked.getDefiningClass());
        if (owner != null) for (Method m : owner.getMethods()) if (m.getName().equals(asked.getName()) && descriptor(m).equals(descriptor(asked))
                && AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null) sources.add(m);
        if (sources.size() != 1) { capability(c.callee, false); return; }
        Method m = actual(sources.get(0));
        List<Integer> sites = calls(m, hook, 1);
        boolean ok = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            int answer = body.size() > 1 ? firstRegister(body.get(1)) : -1;
            ok = sites.get(0) == 0 && body.size() > 5 && arguments(body.get(0)).isEmpty()
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT && answer >= 0 && answer < parameter(m, -1)
                    && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == answer && body.get(2) instanceof OffsetInstruction branch
                    && layout.addresses.get(2) + branch.getCodeOffset() == layout.addresses.get(5)
                    && body.get(3).getOpcode() == Opcode.CONST_STRING && firstRegister(body.get(3)) == answer
                    && reference(body.get(3)) instanceof StringReference blank && blank.getString().isEmpty()
                    && body.get(4).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(4)) == answer
                    && onlyFrom(m, 1, 0) && onlyFrom(m, 2, 1) && onlyFrom(m, 3, 2) && onlyFrom(m, 4, 3);
            if (!ok) fail(hook + " doesn't answer a blank title ahead of the original body of " + m);
            else remove(m, 0, 5);
        }
        capability(c.callee, ok);
    }

    /**
     * Grid menu button: the grid footer's actions step (the one method loading both the "..."
     * button's top padding and the short titles experiment) picks "..." on the if-eqz right in
     * front of its first read of the Overflow constant. The hook goes in front of that if-eqz on
     * its register and answers it back. A build without that shape leaves the switch out.
     */
    void gridMenuButton(Contract c) {
        String hook = c.strings.get(0);
        List<Method> steps = new ArrayList<>();
        for (Method m : clean.holding(OVERFLOW_PADDING)) if (clean.texts.get(m.toString()).contains(SHORT_TITLES)) steps.add(m);
        if (steps.size() != 1) { capability(c.callee, false); return; }
        Method step = steps.get(0);
        List<Instruction> was = instructions(step);
        int overflow = -1;
        for (int k = 0; k < was.size() && overflow < 0; k++)
            if (was.get(k).getOpcode() == Opcode.SGET_OBJECT && reference(was.get(k)) instanceof FieldReference f && f.getName().equals("Overflow")) overflow = k;
        if (overflow < 1 || was.get(overflow - 1).getOpcode() != Opcode.IF_EQZ) { capability(c.callee, false); return; }
        int index = overflow - 1, register = firstRegister(was.get(index));
        Method m = actual(step);
        List<Integer> sites = calls(m, hook, 1);
        boolean ok = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = sites.get(0);
            ok = at == index && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(register))
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == register
                    && body.get(at + 2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(at + 2)) == register
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
            if (!ok) fail(hook + " doesn't answer the \"...\" button's check right in front of it in " + m);
            else remove(m, at, at + 2);
        }
        capability(c.callee, ok);
    }
}
