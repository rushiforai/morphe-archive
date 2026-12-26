package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** Board tabs and covers, the save sheet, suggested boards and the board sheets. */
abstract class BoardRules extends MenuRules {
    BoardRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /** The menu folds picked rows as it measures, and the overflow sheet hands its view over first. */
    void pinMenuRows(Contract c) {
        ClassDef layout = menuLayout();
        if (layout == null) { capability(c.callee, false); return; }
        view(layout.getType(), null, null, c.strings.get(0));
        boolean placed = true;
        ClassDef location = clean.classes.get("Lcom/pinterest/feature/GridActionsLocation$PIN_OVERFLOW_MENU_MODAL_FRAGMENT;");
        if (location != null) {
            Set<String> named = new TreeSet<>();
            for (Method init : location.getMethods()) if (init.getName().equals("<init>"))
                for (Instruction i : instructions(init)) if (i.getOpcode() == Opcode.CONST_CLASS) named.add(String.valueOf(reference(i)));
            ClassDef fragment = named.size() == 1 ? clean.classes.get(named.iterator().next()) : null;
            Method m = fragment == null ? null : actual(viewCreated(fragment));
            placed = false;
            if (m == null) fail("pin menu sheet has no onViewCreated to hook");
            else {
                List<Integer> sites = calls(m, c.strings.get(1), 1);
                if (sites.size() == 1) {
                    Instruction first = instructions(m).get(0);
                    placed = sites.get(0) == 0 && first.getOpcode() == Opcode.INVOKE_STATIC_RANGE
                            && arguments(first).equals(List.of(parameter(m, 0)));
                    if (!placed) fail(c.strings.get(1) + " isn't the first call, on the sheet's view, in " + m);
                    else remove(m, 0, 1);
                }
            }
        }
        capability(c.callee, placed && canOverride(layout.getType(), "onMeasure", "(II)V"));
    }

    /** The one call in a method that passes the method's own argument to one of the header types. */
    int boardTabCall(Method m, Set<String> headers) {
        int at = -1;
        List<Instruction> body = instructions(m);
        for (int i = 0; i < body.size(); i++) {
            if (body.get(i).getOpcode() != Opcode.INVOKE_VIRTUAL || !(reference(body.get(i)) instanceof MethodReference)) continue;
            MethodReference called = (MethodReference) reference(body.get(i));
            if (!headers.contains(called.getDefiningClass()) || !called.getReturnType().equals("V")
                    || called.getParameterTypes().size() != 1
                    || !called.getParameterTypes().get(0).toString().equals(m.getParameterTypes().get(0).toString())) continue;
            if (at >= 0) return -1;
            at = i;
        }
        return at;
    }

    Method boardTabBinding() {
        List<Method> found = new ArrayList<>();
        for (Method style : clean.holding("com.pinterest.STRUCTURED_FEED_LANDING_PAGE_HEADER_STYLE")) {
            if (!style.getParameterTypes().isEmpty() || !style.getReturnType().equals("Z")) continue;
            ClassDef owner = clean.classes.get(style.getDefiningClass());
            Set<String> headers = new TreeSet<>();
            for (Field field : owner.getInstanceFields()) {
                ClassDef type = clean.classes.get(field.getType());
                if (type != null && "Landroid/widget/LinearLayout;".equals(type.getSuperclass())) headers.add(field.getType());
            }
            for (Method m : owner.getMethods())
                if (m.getImplementation() != null && m.getReturnType().equals("V") && m.getParameterTypes().size() == 1
                        && boardTabCall(m, headers) >= 0) found.add(m);
        }
        return unique(found, "board tab screen binding");
    }

    /** The screen hands over its header and itself right before binding the header. */
    void boardTabHeader(Contract c) {
        String hook = c.strings.get(0);
        Method m = actual(boardTabBinding());
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            Instruction next = at + 1 < body.size() ? body.get(at + 1) : null;
            placed = next != null && next.getOpcode() == Opcode.INVOKE_VIRTUAL && !arguments(next).isEmpty()
                    && arguments(body.get(at)).equals(List.of(arguments(next).get(0), parameter(m, -1)));
            if (!placed) fail(hook + " isn't right before the header call, with the header and the screen, in " + m);
            else remove(m, at, at + 1);
        }
        capability(c.callee, placed);
    }

    /** The one call in a method loading into a web image the String read just before it. */
    int boardTabCoverLoad(Method m) {
        int at = -1;
        List<Instruction> body = instructions(m);
        for (int i = 1; i < body.size(); i++) {
            Instruction call = body.get(i);
            if (call.getOpcode() != Opcode.INVOKE_VIRTUAL || !(reference(call) instanceof MethodReference)) continue;
            MethodReference called = (MethodReference) reference(call);
            if (!called.getDefiningClass().equals("Lcom/pinterest/ui/imageview/GenericWebImageView;")
                    || !called.getReturnType().equals("V") || called.getParameterTypes().size() != 1
                    || !called.getParameterTypes().get(0).toString().equals("Ljava/lang/String;")) continue;
            Instruction read = body.get(i - 1);
            if (read.getOpcode() != Opcode.IGET_OBJECT || !(reference(read) instanceof FieldReference)
                    || !((FieldReference) reference(read)).getType().equals("Ljava/lang/String;")
                    || arguments(call).size() != 2 || firstRegister(read) != arguments(call).get(1)) continue;
            if (at >= 0) return -1;
            at = i;
        }
        return at;
    }

    Method boardTabCoverBinding() {
        Method binding = boardTabBinding();
        if (binding == null) return null;
        String data = binding.getParameterTypes().get(0).toString();
        Set<String> inner = new TreeSet<>();
        for (Field header : clean.classes.get(binding.getDefiningClass()).getInstanceFields()) {
            ClassDef outer = clean.classes.get(header.getType());
            if (outer == null || !"Landroid/widget/LinearLayout;".equals(outer.getSuperclass())) continue;
            for (Field part : outer.getInstanceFields()) {
                ClassDef type = clean.classes.get(part.getType());
                if (type != null && "Landroidx/constraintlayout/widget/ConstraintLayout;".equals(type.getSuperclass()))
                    inner.add(part.getType());
            }
        }
        List<Method> found = new ArrayList<>();
        for (String type : inner) for (Method m : clean.classes.get(type).getMethods())
            if (m.getImplementation() != null && m.getReturnType().equals("V") && m.getParameterTypes().size() == 1
                    && m.getParameterTypes().get(0).toString().equals(data) && boardTabCoverLoad(m) >= 0) found.add(m);
        return unique(found, "board tab cover binding");
    }

    boolean boardTabCoverSkip(List<Instruction> body, Layout layout, int at, int target, int register) {
        Instruction branch = body.get(at);
        return branch.getOpcode() == Opcode.IF_EQZ && firstRegister(branch) == register && branch instanceof OffsetInstruction
                && layout.addresses.get(at) + ((OffsetInstruction) branch).getCodeOffset() == layout.addresses.get(target);
    }

    /** A null picture goes straight to the load, and a null answer skips the load. */
    void boardTabCovers(Contract c) {
        String hook = c.strings.get(0);
        Method m = actual(boardTabCoverBinding());
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            List<Integer> args = arguments(body.get(at));
            placed = at > 0 && at + 4 < body.size() && args.size() == 2
                    && boardTabCoverSkip(body, layout, at - 1, at + 3, args.get(1))
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == args.get(1)
                    && boardTabCoverSkip(body, layout, at + 2, at + 4, args.get(1))
                    && body.get(at + 3).getOpcode() == Opcode.INVOKE_VIRTUAL && arguments(body.get(at + 3)).equals(args);
            if (!placed) fail(hook + " doesn't guard the picture load in " + m);
            else remove(m, at - 1, at + 3);
        }
        capability(c.callee, placed);
    }

    static final String SUGGESTED_BOARD_STATE = "SuggestedBoardItemVMState(itemId=", SHEET_HEIGHT_STATE = "Custom(percentage=";

    /** The suggested board cell's model: the one clean class whose toString holds its state text. Null when the build has none. */
    String suggestedBoardModel() {
        List<Method> found = new ArrayList<>();
        for (Method m : clean.holding(SUGGESTED_BOARD_STATE)) if (m.getName().equals("toString")) found.add(m);
        if (found.isEmpty()) return null;
        Method m = unique(found, "suggested board model");
        return m == null ? null : m.getDefiningClass();
    }

    /** Each clean method outside the extension that builds a [type], with the index of each new-instance. The class itself is left out. */
    List<Map.Entry<Method, Integer>> builders(String type) {
        List<Map.Entry<Method, Integer>> sites = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getDefiningClass().equals(type) || m.getImplementation() == null) continue;
            List<Instruction> body = instructions(m);
            for (int k = 0; k < body.size(); k++)
                if (body.get(k).getOpcode() == Opcode.NEW_INSTANCE && reference(body.get(k)) instanceof TypeReference t && t.getType().equals(type))
                    sites.add(Map.entry(m, k));
        }
        return sites;
    }

    /** The Save to sheet: the one class that builds a suggested board's cell and has an onViewCreated(View, Bundle). Null when there's none. */
    ClassDef boardPicker() {
        String model = suggestedBoardModel();
        if (model == null) return null;
        Set<String> owners = new TreeSet<>();
        for (Map.Entry<Method, Integer> site : builders(model)) owners.add(site.getKey().getDefiningClass());
        List<ClassDef> pickers = new ArrayList<>();
        for (String type : owners) if (clean.classes.containsKey(type) && viewCreated(clean.classes.get(type)) != null) pickers.add(clean.classes.get(type));
        if (pickers.isEmpty()) return null;
        return uniqueClass(pickers, "Save to sheet");
    }

    static Method viewCreated(ClassDef owner) {
        Method found = null;
        for (Method m : owner.getMethods()) {
            if (!m.getName().equals("onViewCreated") || AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null
                    || !descriptor(m).equals("(Landroid/view/View;Landroid/os/Bundle;)V")) continue;
            if (found != null) return null;
            found = m;
        }
        return found;
    }

    /** The extra the sheet for picking a board's section reads its open state from, in its onCreateView only (14.46.0). */
    static final String SECTION_PICKER_STATE = "com.pinterest.EXTRA_SECTION_PICKER_BOTTOM_SHEET_STATE";

    /**
     * Black Save to sheet (#31): the Save to sheet's onViewCreated(View, Bundle) hands the sheet's
     * view over first, a range call on its first parameter after the fragment. The list Save to
     * sheet and the sheet for picking a board's section (#48) hand the view their onCreateView
     * answers over in front of each of its returns. A build without one of the three keeps the
     * others; each one it has must be handed over.
     */
    void saveSheet(Contract c) {
        String hook = c.strings.get(0);
        ClassDef picker = boardPicker();
        List<Method> lists = listSheetViews();
        if (picker == null && lists.isEmpty()) { capability(c.callee, false); return; }
        boolean placed = true;
        if (picker != null) {
            Method m = actual(viewCreated(picker));
            List<Integer> sites = calls(m, hook, 1);
            placed = false;
            if (m != null && sites.size() == 1) {
                placed = leadsWithView(m, sites.get(0));
                if (!placed) fail(hook + " isn't the first call, on the sheet's view, in " + m);
                else remove(m, sites.get(0), sites.get(0) + 1);
            }
        }
        boolean listed = true;
        for (Method view : lists) listed &= answersHandedOver(view, c.strings.get(1));
        capability(c.callee, placed && listed);
    }

    /**
     * True when the call at [at] and every instruction in front of it is a range call into the
     * extension with the view an onViewCreated gets: more than one patch hands a sheet over at
     * its start, in whichever order they went in.
     */
    boolean leadsWithView(Method m, int at) {
        List<Instruction> body = instructions(m);
        for (int k = 0; k <= at; k++) {
            Instruction i = body.get(k);
            if (i.getOpcode() != Opcode.INVOKE_STATIC_RANGE || !arguments(i).equals(List.of(parameter(m, 0)))
                    || !(reference(i) instanceof MethodReference r) || !r.getDefiningClass().startsWith(OWN) || !r.getReturnType().equals("V")
                    || k > 0 && !onlyFrom(m, k, k - 1)) return false;
        }
        return true;
    }

    /**
     * The list Save to sheet's onCreateView (the one loading the full screen extra and making a
     * bottom sheet from a view) and the section picker's (the one loading its state extra and
     * answering a view), each a build has.
     */
    List<Method> listSheetViews() {
        List<Method> list = new ArrayList<>(), sections = new ArrayList<>();
        for (Method m : clean.holding(FULL_SCREEN_EXTRA)) if (m.getName().equals("onCreateView")
                && m.getReturnType().equals("Landroid/view/View;") && instructions(m).stream().anyMatch(i ->
                reference(i) instanceof MethodReference r && r.getDefiningClass().equals(BOTTOM_SHEET)
                && descriptor(r).equals("(Landroid/view/View;)" + BOTTOM_SHEET))) list.add(m);
        for (Method m : clean.holding(SECTION_PICKER_STATE))
            if (m.getName().equals("onCreateView") && m.getReturnType().equals("Landroid/view/View;")) sections.add(m);
        List<Method> views = new ArrayList<>();
        if (!list.isEmpty()) { Method one = unique(list, "list Save to sheet"); if (one != null) views.add(one); }
        if (!sections.isEmpty()) { Method one = unique(sections, "board section picker"); if (one != null) views.add(one); }
        return views;
    }

    /**
     * True when every return-object of the view's onCreateView is reached only through a range
     * call of [hook] in front of it, on the register it returns, and the method returns from as
     * many places as it did clean. More than one patch hands these views over, so only other such
     * calls may stand between the two.
     */
    boolean answersHandedOver(Method view, String hook) {
        long was = instructions(view).stream().filter(i -> i.getOpcode() == Opcode.RETURN_OBJECT).count();
        Method m = actual(view);
        List<Integer> sites = calls(m, hook, (int) was);
        if (m == null || was == 0 || sites.size() != was) return false;
        List<Instruction> body = instructions(m);
        List<Integer> returns = new ArrayList<>();
        for (int at = 0; at < body.size(); at++) if (body.get(at).getOpcode() == Opcode.RETURN_OBJECT) returns.add(at);
        boolean handed = returns.size() == was;
        for (int n = 0; n < sites.size() && handed; n++) {
            int end = sites.get(n);
            while (end < body.size() && ownVoidRange(body.get(end))) end++;
            handed = returns.contains(end) && end > sites.get(n);
            for (int at = sites.get(n); at < end && handed; at++)
                handed = arguments(body.get(at)).equals(List.of(firstRegister(body.get(end)))) && onlyFrom(m, at + 1, at);
        }
        if (!handed) fail(hook + " doesn't take the view " + m + " answers, right in front of each of its returns");
        else for (int at : sites) remove(m, at, at + 1);
        return handed;
    }

    /** True for a range call into the extension that answers nothing. */
    boolean ownVoidRange(Instruction i) {
        return i.getOpcode() == Opcode.INVOKE_STATIC_RANGE && reference(i) instanceof MethodReference r
                && r.getDefiningClass().startsWith(OWN) && r.getReturnType().equals("V");
    }

    static final String GESTALT_SHEET_HEADER = "gestalt_sheet_header", GESTALT_SHEET_COORDINATOR = "draggable_sheet_coordinator",
            LEGO_MODAL_CONTAINER = "lego_modal_container", LEGO_CLOSE_STICKY = "lego_close_container_sticky",
            PIN_DETAILS_SHEET = "metadata_drawer_bottom_sheet", PIN_DETAILS_FOOTER = "metadata_drawer_footer";

    /** The clean methods outside the extension that read both ids. */
    List<Method> readingBoth(String one, String other) {
        List<Method> found = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                List<Instruction> body = instructions(m);
                if (body.stream().anyMatch(i -> readsId(i, one)) && body.stream().anyMatch(i -> readsId(i, other))) found.add(m);
            }
        }
        return found;
    }

    boolean viewType(String type) {
        return type.startsWith("Landroid/view/") || type.startsWith("Landroid/widget/") || frameworkView(type);
    }

    /**
     * Black menus and sheets (#39). The one method reading both a Gestalt sheet's header id and its
     * coordinator's, an instance method taking just a view, hands that view over first, a range
     * call on its first parameter. The one constructor reading both a lego menu's list id and its
     * Close row's has its class's views handed over the way handedOverBuilt checks. The onCreateView
     * reading both ids of a pin's details drawer (#21) hands over the view it inherits, right after
     * receiving it. Any one turns the switch on.
     */
    void blackSheets(Contract c) {
        String sheetHook = c.strings.get(0), menuHook = c.strings.get(1), drawerHook = c.strings.get(2);
        boolean placed = false;
        List<Method> setups = readingBoth(GESTALT_SHEET_HEADER, GESTALT_SHEET_COORDINATOR);
        Method setup = setups.isEmpty() ? null : unique(setups, "Gestalt sheet setup");
        if (setup != null && !AccessFlags.STATIC.isSet(setup.getAccessFlags()) && setup.getParameterTypes().size() == 1
                && viewType(setup.getParameterTypes().get(0).toString())) {
            Method m = actual(setup);
            List<Integer> sites = calls(m, sheetHook, 1);
            if (m != null && sites.size() == 1) {
                Instruction first = instructions(m).get(0);
                placed = sites.get(0) == 0 && first.getOpcode() == Opcode.INVOKE_STATIC_RANGE && arguments(first).equals(List.of(parameter(m, 0)));
                if (!placed) fail(sheetHook + " isn't the first call, on the sheet's view, in " + m);
                else remove(m, 0, 1);
            }
        }
        List<Method> menus = readingBoth(LEGO_MODAL_CONTAINER, LEGO_CLOSE_STICKY);
        Method menu = menus.isEmpty() ? null : unique(menus, "lego menu builder");
        if (menu != null && menu.getName().equals("<init>")) placed |= handedOverBuilt(List.of(menu.getDefiningClass()), menuHook);
        List<Method> drawers = readingBoth(PIN_DETAILS_SHEET, PIN_DETAILS_FOOTER);
        Method drawer = drawers.isEmpty() ? null : unique(drawers, "pin details drawer builder");
        if (drawer != null && drawer.getName().equals("onCreateView")) {
            Method m = actual(drawer);
            List<Integer> sites = calls(m, drawerHook, 1);
            if (m != null && sites.size() == 1) {
                List<Instruction> body = instructions(m);
                int at = sites.get(0);
                boolean handed = at >= 2 && body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && (body.get(at - 2).getOpcode() == Opcode.INVOKE_SUPER || body.get(at - 2).getOpcode() == Opcode.INVOKE_SUPER_RANGE)
                        && ((ReferenceInstruction) body.get(at - 2)).getReference().toString().contains("->onCreateView(")
                        && arguments(body.get(at)).equals(List.of(firstRegister(body.get(at - 1))));
                if (!handed) fail(drawerHook + " doesn't take the view " + m + " inherits, right after receiving it");
                else {
                    remove(m, at, at + 1);
                    placed = true;
                }
            }
        }
        capability(c.callee, placed);
    }

    /**
     * Black board and profile buttons (#39): the bar over a board, a profile's two kinds of filter
     * buttons and a board's header image, each handed over the way handedOverBuilt checks. Any one
     * of the three turns the switch on.
     */
    void blackBoards(Contract c) {
        List<String> s = c.strings;
        boolean placed = handedOverBuilt(List.of(s.get(1)), s.get(0));
        placed |= handedOverBuilt(List.of(s.get(3), s.get(4)), s.get(2));
        placed |= handedOverBuilt(List.of(s.get(6)), s.get(5));
        capability(c.callee, placed);
    }

    /**
     * Each constructor of [types] that calls the constructor of a class its type is built on hands
     * the view over right after that call, on its this register, reached only from that call. One
     * that calls another of its own class's first has no hook. When a type isn't a view, or none of
     * its constructors calls one it's built on, nothing is handed over and the answer is false.
     */
    boolean handedOverBuilt(List<String> types, String hook) {
        Map<Method, Integer> sites = new LinkedHashMap<>();
        List<Method> delegating = new ArrayList<>();
        for (String type : types) {
            ClassDef owner = clean.classes.get(type);
            if (owner == null || !frameworkView(type)) return false;
            int before = sites.size();
            for (Method m : owner.getMethods()) {
                if (!m.getName().equals("<init>") || m.getImplementation() == null) continue;
                int call = builtOnCall(m);
                if (call == -2) return false;
                if (call == -1) delegating.add(m);
                else sites.put(m, call);
            }
            if (sites.size() == before) return false;
        }
        for (Method old : delegating) calls(actual(old), hook, 0);
        boolean placed = true;
        for (Map.Entry<Method, Integer> site : sites.entrySet()) {
            Method old = site.getKey(), m = actual(old);
            List<Integer> found = calls(m, hook, 1);
            if (m == null) { placed = false; continue; }
            int call = site.getValue(), at = found.size() == 1 ? found.get(0) : -1;
            boolean ok = at == call + 1 && builtOnCall(m) == call
                    && String.valueOf(reference(instructions(m).get(call))).equals(String.valueOf(reference(instructions(old).get(call))))
                    && arguments(instructions(m).get(at)).equals(List.of(parameter(m, -1))) && onlyFrom(m, at, call);
            if (!ok) { fail(hook + " doesn't hand over the view right after the constructor it's built on in " + m); placed = false; }
            else remove(m, at, at + 1);
        }
        return placed;
    }

    /**
     * Where the constructor calls the constructor of a class it's built on, its parent's or one
     * further up when R8 dropped the one between, on its this register before anything writes it.
     * -1 when it calls another of its own class's first, -2 when it does neither.
     */
    int builtOnCall(Method m) {
        if (m.getImplementation() == null) return -2;
        int self = parameter(m, -1);
        Set<String> ancestors = new HashSet<>();
        ClassDef owner = clean.classes.get(m.getDefiningClass());
        String up = owner == null ? null : owner.getSuperclass();
        while (up != null && ancestors.add(up)) {
            ClassDef parent = clean.classes.get(up);
            up = parent == null ? null : parent.getSuperclass();
        }
        // A constructor passing its arguments on as a register range calls another of its own
        // from a copy of this (14.44.0's PillView(Context): move-object v0, v6), so copies count.
        Set<Integer> copies = new HashSet<>(Set.of(self));
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) {
            Instruction i = body.get(at);
            if ((i.getOpcode() == Opcode.INVOKE_DIRECT || i.getOpcode() == Opcode.INVOKE_DIRECT_RANGE) && reference(i) instanceof MethodReference r
                    && r.getName().equals("<init>") && !callRegisters(i).isEmpty() && copies.contains(callRegisters(i).get(0))) {
                if (r.getDefiningClass().equals(m.getDefiningClass())) return -1;
                if (ancestors.contains(r.getDefiningClass()) && callRegisters(i).get(0) == self) return at;
            }
            if (writes(i, self)) return -2;
            boolean fromThis = (i.getOpcode() == Opcode.MOVE_OBJECT || i.getOpcode() == Opcode.MOVE_OBJECT_FROM16 || i.getOpcode() == Opcode.MOVE_OBJECT_16)
                    && copies.contains(((TwoRegisterInstruction) i).getRegisterB());
            copies.removeIf(register -> writes(i, register));
            if (fromThis) copies.add(((TwoRegisterInstruction) i).getRegisterA());
        }
        return -2;
    }

    /**
     * Hide suggested boards (#32): the one add(Object) right after the suggested board's cell is
     * built, on a list and that cell with nothing reading its answer, becomes the hook on the same
     * two registers.
     */
    void suggestedBoard(Contract c) {
        String hook = c.strings.get(0);
        String model = suggestedBoardModel();
        if (model == null) { capability(c.callee, false); return; }
        List<Method> adds = new ArrayList<>();
        Map<String, Integer> addAt = new HashMap<>();
        for (Map.Entry<Method, Integer> site : builders(model)) {
            int at = suggestedAdd(site.getKey(), site.getValue(), model);
            if (at < 0) continue;
            adds.add(site.getKey());
            addAt.put(site.getKey().toString(), at);
        }
        Method old = unique(adds, "suggested board add");
        Method m = actual(old);
        List<Integer> sites = calls(m, hook, 1);
        boolean swapped = false;
        if (m != null && sites.size() == 1) {
            int at = addAt.get(old.toString());
            Instruction was = instructions(old).get(at);
            swapped = sites.get(0) == at && instructions(m).get(at).getOpcode() == Opcode.INVOKE_STATIC
                    && arguments(instructions(m).get(at)).equals(arguments(was));
            if (!swapped) fail(hook + " doesn't take the suggested board's add, on the same list and cell, in " + m);
            else edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(at, was);
        }
        boolean listed = suggestedBoardNames(c.strings.get(1), c.strings.get(2));
        capability(c.callee, swapped && listed);
    }

    static final String PROFILE_ROW = "PROFILE_PINS", COLLAGE_ROW = "COLLAGE_DRAFTS";

    /**
     * The list Save to sheet's suggested names (#32): the list's row types (the one
     * getItemViewType(I)I loading both row ids) gate the names' row on a count of the
     * presenter's own, read and tested with if-lez. That count is written in one place, and the
     * nearest call before it on the same presenter taking a List and answering nothing adds the
     * names. The names hook goes in front of that add on its list, and the count hook in front of
     * the write on the count, which answers it back.
     */
    boolean suggestedBoardNames(String namesHook, String countHook) {
        List<Method> rowTypes = new ArrayList<>();
        for (Method m : clean.holding(COLLAGE_ROW)) if (m.getName().equals("getItemViewType") && descriptor(m).equals("(I)I")
                && clean.texts.get(m.toString()).contains(PROFILE_ROW)) rowTypes.add(m);
        Method rows = unique(rowTypes, "board list row types");
        if (rows == null) return false;
        List<Instruction> rowBody = instructions(rows);
        Set<String> counts = new TreeSet<>();
        for (int k = 0; k + 1 < rowBody.size(); k++) {
            Instruction read = rowBody.get(k), test = rowBody.get(k + 1);
            if (read.getOpcode() == Opcode.IGET && reference(read) instanceof FieldReference f && f.getDefiningClass().equals(rows.getDefiningClass())
                    && f.getType().equals("I") && test.getOpcode() == Opcode.IF_LEZ && firstRegister(test) == firstRegister(read)) counts.add(f.toString());
        }
        if (counts.size() != 1) { fail("suggested board name count has " + counts.size() + " clean fields, expected 1"); return false; }
        String count = counts.iterator().next();
        List<Method> writers = new ArrayList<>();
        int store = -1;
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN)) continue;
            List<Instruction> body = instructions(m);
            for (int k = 0; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.IPUT && count.equals(String.valueOf(reference(body.get(k))))) {
                writers.add(m);
                store = k;
            }
        }
        Method loader = unique(writers, "suggested board name count write");
        if (loader == null) return false;
        List<Instruction> was = instructions(loader);
        TwoRegisterInstruction written = (TwoRegisterInstruction) was.get(store);
        int append = -1;
        for (int k = store - 1; k >= 0 && append < 0; k--) {
            Instruction call = was.get(k);
            if (Set.of(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE).contains(call.getOpcode())
                    && reference(call) instanceof MethodReference r && descriptor(r).equals("(Ljava/util/List;)V")
                    && arguments(call).get(0) == written.getRegisterB()) append = k;
        }
        if (append < 0) { fail("no list of suggested board names goes into the list before its count in " + loader); return false; }
        int list = arguments(was.get(append)).get(1), value = written.getRegisterA();
        Method m = actual(loader);
        List<Integer> names = calls(m, namesHook, 1), counted = calls(m, countHook, 1);
        if (m == null || names.size() != 1 || counted.size() != 1) return false;
        List<Instruction> body = instructions(m);
        int at = names.get(0), sum = counted.get(0);
        boolean ok = at == append && arguments(body.get(at)).equals(List.of(list)) && at + 1 < body.size()
                && String.valueOf(reference(body.get(at + 1))).equals(String.valueOf(reference(was.get(append))))
                && arguments(body.get(at + 1)).equals(arguments(was.get(append))) && onlyFrom(m, at + 1, at);
        if (!ok) fail(namesHook + " doesn't take the suggested names right in front of their add in " + m);
        boolean answered = sum == store + 1 && sum + 2 < body.size() && arguments(body.get(sum)).equals(List.of(value))
                && body.get(sum + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(sum + 1)) == value
                && body.get(sum + 2).getOpcode() == Opcode.IPUT && count.equals(String.valueOf(reference(body.get(sum + 2))))
                && onlyFrom(m, sum + 1, sum) && onlyFrom(m, sum + 2, sum + 1);
        if (!answered) fail(countHook + " doesn't answer the suggested names' count right in front of its write in " + m);
        if (ok) remove(m, at, at + 1);
        if (answered) remove(m, sum, sum + 2);
        return ok && answered;
    }

    void boardListHeight(Contract c) {
        String hook = c.strings.get(0);
        ClassDef picker = boardPicker();
        if (picker == null) { capability(c.callee, false); return; }
        Set<String> built = new TreeSet<>();
        for (Method m : picker.getMethods()) for (Instruction i : instructions(m))
            if (i.getOpcode() == Opcode.NEW_INSTANCE && reference(i) instanceof TypeReference t) built.add(t.getType());
        List<ClassDef> heights = new ArrayList<>();
        for (String type : built) {
            ClassDef cd = clean.classes.get(type);
            if (cd == null) continue;
            boolean height = false;
            for (Method m : cd.getMethods()) if (m.getName().equals("toString"))
                for (String text : clean.texts.getOrDefault(m.toString(), Set.of())) height |= text.startsWith(SHEET_HEIGHT_STATE);
            if (height) heights.add(cd);
        }
        ClassDef height = uniqueClass(heights, "Save to sheet height");
        List<Method> getters = new ArrayList<>();
        if (height != null) for (Method m : height.getMethods())
            if (!m.getName().equals("hashCode") && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null
                    && descriptor(m).equals("()I")) getters.add(m);
        Method m = actual(height == null ? null : unique(getters, "Save to sheet height percentage"));
        List<Integer> sites = calls(m, hook, 1);
        boolean asked = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = sites.get(0);
            asked = at + 2 < body.size() && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 2).getOpcode() == Opcode.RETURN
                    && body.stream().filter(i -> i.getOpcode() == Opcode.RETURN).count() == 1
                    && arguments(body.get(at)).equals(List.of(firstRegister(body.get(at + 2))))
                    && firstRegister(body.get(at + 1)) == firstRegister(body.get(at + 2)) && onlyFrom(m, at + 2, at + 1);
            if (!asked) fail(hook + " doesn't take the percentage " + m + " answers, right in front of its only return");
            else remove(m, at, at + 2);
        }
        boolean opened = boardSheetState(c.strings.get(1));
        // The grid sheet's view goes over first thing in its onViewCreated, among the other patches' hand-overs.
        String viewHook = c.strings.get(2);
        Method created = actual(viewCreated(picker));
        List<Integer> handed = calls(created, viewHook, 1);
        boolean viewed = false;
        if (created != null && handed.size() == 1) {
            viewed = leadsWithView(created, handed.get(0));
            if (!viewed) fail(viewHook + " isn't among the first calls, on the sheet's view, in " + created);
            else remove(created, handed.get(0), handed.get(0) + 1);
        }
        capability(c.callee, asked && opened && viewed);
    }

    static final String BOTTOM_SHEET = "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;",
            FULL_SCREEN_EXTRA = "com.pinterest.EXTRA_FULL_SCREEN", OPEN_EXPANDED_EXTRA = "com.pinterest.EXTRA_OPEN_EXPANDED";

    /**
     * The list Save to sheet's open state (#33). Its fragment is the one class whose
     * onCreateView loads the full screen extra and makes a bottom sheet from a view, and keeps
     * that sheet in one field of its own. After the open-expanded extra loads, the one call of a
     * sheet method taking an int on that field, read from the fragment right before with only
     * a null check between, gets its state from the hook, which takes the fragment and the state
     * and answers the state.
     */
    boolean boardSheetState(String hook) {
        List<Method> created = new ArrayList<>();
        for (Method m : clean.holding(FULL_SCREEN_EXTRA)) if (m.getName().equals("onCreateView") && instructions(m).stream().anyMatch(i ->
                reference(i) instanceof MethodReference r && r.getDefiningClass().equals(BOTTOM_SHEET) && r.getReturnType().equals(BOTTOM_SHEET)
                && descriptor(r).equals("(Landroid/view/View;)" + BOTTOM_SHEET))) created.add(m);
        Method fragment = unique(created, "board list fragment");
        if (fragment == null) return false;
        Set<String> kept = new TreeSet<>();
        for (Instruction i : instructions(fragment)) if (reference(i) instanceof FieldReference f
                && f.getDefiningClass().equals(fragment.getDefiningClass()) && f.getType().equals(BOTTOM_SHEET)) kept.add(f.toString());
        if (kept.size() != 1) { fail("board list sheet has " + kept.size() + " clean fields, expected 1"); return false; }
        String sheet = kept.iterator().next();
        List<Method> owners = new ArrayList<>();
        List<int[]> sites = new ArrayList<>();
        for (Method m : clean.holding(OPEN_EXPANDED_EXTRA)) {
            List<Instruction> body = instructions(m);
            int after = -1;
            for (int k = 0; k < body.size() && after < 0; k++)
                if (reference(body.get(k)) instanceof StringReference s && s.getString().equals(OPEN_EXPANDED_EXTRA)) after = k;
            for (int k = after + 1; k < body.size(); k++) {
                Instruction call = body.get(k);
                if (call.getOpcode() != Opcode.INVOKE_VIRTUAL || !(reference(call) instanceof MethodReference r)
                        || !r.getDefiningClass().equals(BOTTOM_SHEET) || !descriptor(r).equals("(I)V")) continue;
                int behavior = arguments(call).get(0), read = -1;
                for (int j = k - 1; j >= Math.max(0, k - 3) && read < 0; j--) if (sheet.equals(String.valueOf(reference(body.get(j))))) read = j;
                if (read < 0 || body.get(read).getOpcode() != Opcode.IGET_OBJECT || firstRegister(body.get(read)) != behavior) continue;
                boolean nullCheck = true;
                for (int j = read + 1; j < k; j++) nullCheck &= Set.of(Opcode.IF_EQZ, Opcode.IF_NEZ).contains(body.get(j).getOpcode())
                        && firstRegister(body.get(j)) == behavior;
                if (!nullCheck) continue;
                owners.add(m);
                sites.add(new int[] { k, ((TwoRegisterInstruction) body.get(read)).getRegisterB(), arguments(call).get(1) });
            }
        }
        if (sites.size() != 1) { fail("board list sheet state has " + sites.size() + " clean calls, expected 1"); return false; }
        Method old = owners.get(0), m = actual(old);
        int index = sites.get(0)[0], from = sites.get(0)[1], state = sites.get(0)[2];
        List<Integer> hooked = calls(m, hook, 1);
        if (m == null || hooked.size() != 1) return false;
        List<Instruction> body = instructions(m);
        int at = hooked.get(0);
        boolean ok = at == index && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(from, state))
                && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == state
                && String.valueOf(reference(body.get(at + 2))).equals(String.valueOf(reference(instructions(old).get(index))))
                && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
        if (!ok) fail(hook + " doesn't hand the board list sheet its state, with the fragment, right in front of the call in " + m);
        else remove(m, at, at + 2);
        return ok;
    }

    /**
     * Save right away (#48): in the one method loading both "is_profile_save" and
     * "is_already_saved" that has one, the long loaded right before a static call taking it with
     * a TimeUnit (a timer) goes through the hook, which answers the pause back in the same pair.
     * A build with no such timer leaves the switch out.
     */
    void boardSavePause(Contract c) {
        String hook = c.strings.get(0);
        List<Method> owners = new ArrayList<>();
        List<int[]> sites = new ArrayList<>();
        for (Method m : clean.holding("is_already_saved")) {
            if (!clean.texts.get(m.toString()).contains("is_profile_save")) continue;
            List<Instruction> body = instructions(m);
            for (int k = 0; k + 1 < body.size(); k++) {
                Instruction load = body.get(k), call = body.get(k + 1);
                if (!Set.of(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE).contains(load.getOpcode())) continue;
                if (!Set.of(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE).contains(call.getOpcode()) || !(reference(call) instanceof MethodReference r)
                        || r.getParameterTypes().size() < 2 || !r.getParameterTypes().get(0).toString().equals("J")
                        || !r.getParameterTypes().get(1).toString().equals("Ljava/util/concurrent/TimeUnit;")) continue;
                int low = firstRegister(load);
                if (arguments(call).size() < 2 || arguments(call).get(0) != low || arguments(call).get(1) != low + 1) continue;
                owners.add(m);
                sites.add(new int[] { k, low });
            }
        }
        if (sites.size() != 1) { capability(c.callee, false); return; }
        Method old = owners.get(0), m = actual(old);
        int index = sites.get(0)[0], low = sites.get(0)[1];
        List<Integer> hooked = calls(m, hook, 1);
        boolean ok = false;
        if (m != null && hooked.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = hooked.get(0);
            ok = at == index + 1 && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(low, low + 1))
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_WIDE && firstRegister(body.get(at + 1)) == low
                    && String.valueOf(reference(body.get(at + 2))).equals(String.valueOf(reference(instructions(old).get(index + 1))))
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
            if (!ok) fail(hook + " doesn't take the pause between its load and the timer in " + m);
            else remove(m, at, at + 2);
        }
        capability(c.callee, ok);
    }
}
