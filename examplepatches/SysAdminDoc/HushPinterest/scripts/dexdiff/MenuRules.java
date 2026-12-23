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
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** The pin's three-dot menu, its downloads and the download sheet. */
abstract class MenuRules extends SuggestionRules {
    MenuRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    ClassDef menuLayout() {
        ClassDef menu = clean.classes.get(PIN_MENU);
        if (menu == null) { fail("pin menu class is absent"); return null; }
        List<ClassDef> types = new ArrayList<>();
        for (Field field : menu.getFields()) if (field.getName().equals("modalView") && clean.classes.containsKey(field.getType()))
            types.add(clean.classes.get(field.getType()));
        return uniqueClass(types, "pin menu layout");
    }

    void menu(Contract c) {
        ClassDef layout = menuLayout();
        if (layout == null) { capability(c.callee, false); return; }
        List<Method> constructors = new ArrayList<>();
        for (Method m : layout.getMethods()) if (m.getName().equals("<init>") && m.getImplementation() != null) constructors.add(m);
        Method m = actual(unique(constructors, "pin menu constructor"));
        String[] keys = c.strings.get(1).split(",");
        List<Integer> sites = calls(m, c.strings.get(0), keys.length);
        Set<String> found = new HashSet<>();
        if (m != null) for (int at : sites) {
            List<Instruction> body = instructions(m);
            if (at < 3 || !(reference(body.get(at - 1)) instanceof StringReference)
                    || body.get(at - 2).getOpcode() != Opcode.MOVE_RESULT_OBJECT
                    || !(reference(body.get(at - 3)) instanceof MethodReference)
                    || !((MethodReference) reference(body.get(at - 3))).getReturnType().equals("Landroid/widget/RelativeLayout;")) {
                fail("pin menu hook is not attached to a native row result"); continue;
            }
            String key = ((StringReference) reference(body.get(at - 1))).getString();
            if (!Arrays.asList(keys).contains(key) || !found.add(key)
                    || !arguments(body.get(at)).equals(List.of(firstRegister(body.get(at - 2)), firstRegister(body.get(at - 1)))))
                fail("pin menu hook has a duplicated key or the wrong row registers");
            boolean resource = false;
            for (int i = Math.max(0, at - 23); i < at - 2; i++) if (reference(body.get(i)) instanceof FieldReference
                    && ((FieldReference) reference(body.get(i))).getName().equals(key)) resource = true;
            if (!resource) fail("pin menu key " + key + " is routed to a different resource row");
            remove(m, at - 1, at + 1);
        }
        if (found.size() != keys.length) fail("pin menu does not cover all dedicated rows");
        capability(c.callee, m != null);
    }

    void downloads(Contract c) {
        ClassDef menu = clean.classes.get(c.strings.get(1));
        List<Method> creators = new ArrayList<>();
        if (menu != null) for (Method m : menu.getMethods()) if (m.getName().equals("createModalView") && m.getImplementation() != null) creators.add(m);
        Method m = actual(unique(creators, "download menu creation"));
        List<Integer> sites = calls(m, c.strings.get(0), 1);
        if (m != null && sites.size() == 1) {
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            if (at < 1 || body.get(at - 1).getOpcode() != Opcode.IPUT_OBJECT
                    || !(reference(body.get(at - 1)) instanceof FieldReference)
                    || !((FieldReference) reference(body.get(at - 1))).getName().equals("modalView")
                    || !((FieldReference) reference(body.get(at - 1))).getDefiningClass().equals(PIN_MENU)
                    || !arguments(body.get(at)).equals(List.of(parameter(m, -1)))) fail("download hook is not after its own menu view assignment");
            remove(m, at, at + 1);
        }
        String downloads = BASE + "actions/PinDownloads;";
        // Pinterest's own Download image row is marked once, straight off its row factory's result.
        ClassDef layout = menuLayout();
        if (layout != null) {
            List<Method> inits = new ArrayList<>();
            for (Method candidate : layout.getMethods()) if (candidate.getName().equals("<init>") && candidate.getImplementation() != null) inits.add(candidate);
            Method init = actual(unique(inits, "download menu constructor"));
            List<Integer> marks = calls(init, downloads + "->nativeRow(Landroid/view/View;)V", 1);
            if (init != null && marks.size() == 1) {
                int at = marks.get(0);
                List<Instruction> body = instructions(init);
                boolean titled = false;
                for (int i = Math.max(0, at - 9); i < at - 2; i++) if (reference(body.get(i)) instanceof FieldReference title
                        && title.getName().equals("save_to_device")) titled = true;
                if (at < 2 || body.get(at - 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT
                        || !(reference(body.get(at - 2)) instanceof MethodReference factory)
                        || !factory.getReturnType().equals("Landroid/widget/RelativeLayout;")
                        || !arguments(body.get(at)).equals(List.of(firstRegister(body.get(at - 1)))) || !titled)
                    fail("download row mark is not on Pinterest's own Download image row");
                remove(init, at, at + 1);
            }
        }
        downloadSheet(downloads, menu);
        bridge(downloads + "->menuPin(Ljava/lang/Object;)Ljava/lang/Object;", PIN_MENU, "hushDownloadPin", "()Ljava/lang/Object;");
        bridge(downloads + "->menuView(Ljava/lang/Object;)Landroid/view/ViewGroup;", PIN_MENU, "hushDownloadMenu", "()Landroid/view/ViewGroup;");
        bridge(downloads + "->menuOrigin(Ljava/lang/Object;)Landroid/view/View;", PIN_MENU, "hushDownloadOrigin", "()Landroid/view/View;");
        bridge(downloads + "->menuCloseup(Ljava/lang/Object;)Z", PIN_MENU, "hushDownloadCloseup", "()Z");
        bridge(downloads + "->dismissMenu(Ljava/lang/Object;)V", PIN_MENU, "hushDismissDownload", "()V");
        Method cellPin = actual(downloads + "->cellPin(Landroid/view/View;)Ljava/lang/Object;");
        if (cellPin != null && menu != null) {
            String pinType = "";
            for (Field field : menu.getFields()) if (field.getName().equals("pin")) pinType = field.getType();
            List<Method> cells = new ArrayList<>();
            for (ClassDef owner : clean.classes.values()) if (AccessFlags.INTERFACE.isSet(owner.getAccessFlags())) {
                boolean pinSetter = false;
                for (Method method : owner.getMethods()) if (method.getName().equals("setPin") && descriptor(method).equals("(" + pinType + "I)V")) pinSetter = true;
                if (pinSetter) for (Method method : owner.getMethods()) if (method.getName().equals("getInternalCell") && method.getParameterTypes().isEmpty()) cells.add(method);
            }
            Method cell = unique(cells, "typed pin grid cell interface");
            List<Instruction> body = instructions(cellPin);
            List<Opcode> expected = List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_INTERFACE,
                    Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT,
                    Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT);
            if (cell == null || !body.stream().map(Instruction::getOpcode).toList().equals(expected)) fail("download grid getter has no typed bounded cell contract");
            else {
                int input = parameter(cellPin, 0), result = firstRegister(body.get(0));
                Layout code = new Layout(cellPin.getImplementation());
                if (!cell.getDefiningClass().equals(String.valueOf(reference(body.get(0))))
                        || !cell.getDefiningClass().equals(String.valueOf(reference(body.get(2))))
                        || ((TwoRegisterInstruction) body.get(0)).getRegisterB() != input || firstRegister(body.get(2)) != input
                        || !cell.toString().equals(String.valueOf(reference(body.get(3)))) || !arguments(body.get(3)).equals(List.of(input))
                        || !(cell.getReturnType() + "->getPin()" + pinType).equals(String.valueOf(reference(body.get(6))))
                        || !arguments(body.get(6)).equals(List.of(result)) || ((NarrowLiteralInstruction) body.get(9)).getNarrowLiteral() != 0)
                    fail("download grid getter reads an unrelated model or cell");
                for (int at : List.of(1, 4, 5, 7, 8, 9, 10)) if (firstRegister(body.get(at)) != result) fail("download grid getter loses its pin register");
                for (int at : List.of(1, 5)) if (code.addresses.get(at) + ((OffsetInstruction) body.get(at)).getCodeOffset() != code.addresses.get(9))
                    fail("download grid getter lost its absent-cell fallback");
            }
        }
        Method row = actual(downloads + "->menuRow(Landroid/view/ViewGroup;Ljava/lang/String;)Landroid/view/View;");
        if (row != null && layout != null) {
            List<Instruction> body = instructions(row);
            List<Method> factories = new ArrayList<>();
            for (Method candidate : layout.getMethods()) if (candidate.getReturnType().equals("Landroid/widget/RelativeLayout;")
                    && candidate.getParameterTypes().size() == 2 && AccessFlags.PUBLIC.isSet(candidate.getAccessFlags())
                    && !AccessFlags.STATIC.isSet(candidate.getAccessFlags())
                    && candidate.getParameterTypes().stream().filter(p -> p.toString().equals("Ljava/lang/String;")).count() == 1) {
                String icon = candidate.getParameterTypes().stream().map(Object::toString).filter(p -> !p.equals("Ljava/lang/String;")).findFirst().orElse("");
                ClassDef iconType = clean.classes.get(icon);
                int downloadsFound = 0;
                if (iconType != null) for (Field field : iconType.getFields()) if (field.getName().equals("DOWNLOAD") && field.getType().equals(icon)
                        && AccessFlags.STATIC.isSet(field.getAccessFlags())) downloadsFound++;
                if (downloadsFound == 1) factories.add(candidate);
            }
            Method factory = unique(factories, "native download row factory");
            if (body.size() != 5 || body.get(0).getOpcode() != Opcode.CHECK_CAST || !layout.getType().equals(String.valueOf(reference(body.get(0))))
                    || firstRegister(body.get(0)) != parameter(row, 0) || body.get(1).getOpcode() != Opcode.SGET_OBJECT
                    || !(reference(body.get(1)) instanceof FieldReference) || !((FieldReference) reference(body.get(1))).getName().equals("DOWNLOAD")
                    || factory == null || !factory.toString().equals(String.valueOf(reference(body.get(2))))
                    || body.get(3).getOpcode() != Opcode.MOVE_RESULT_OBJECT || body.get(4).getOpcode() != Opcode.RETURN_OBJECT
                    || firstRegister(body.get(3)) != firstRegister(body.get(4))) fail("download row stub has no native themed row contract");
            else {
                int stringAt = factory.getParameterTypes().get(0).toString().equals("Ljava/lang/String;") ? 0 : 1;
                List<Integer> args = stringAt == 0 ? List.of(parameter(row, 0), parameter(row, 1), firstRegister(body.get(1)))
                        : List.of(parameter(row, 0), firstRegister(body.get(1)), parameter(row, 1));
                if (!arguments(body.get(2)).equals(args)) fail("download row factory receives the wrong icon or title");
            }
        }
        for (String name : List.of("hushDownloadPin", "hushDownloadMenu", "hushDownloadOrigin", "hushDownloadCloseup", "hushDismissDownload")) {
            List<Method> bridges = new ArrayList<>();
            ClassDef owner = patched.classes.get(PIN_MENU);
            if (owner != null) for (Method method : owner.getMethods()) if (method.getName().equals(name)) bridges.add(method);
            if (bridges.size() != 1 || !AccessFlags.PUBLIC.isSet(bridges.get(0).getAccessFlags())
                    || AccessFlags.STATIC.isSet(bridges.get(0).getAccessFlags())) fail("download native bridge " + name + " is missing or inaccessible");
            else {
                List<Instruction> body = instructions(bridges.get(0));
                if (body.isEmpty()) { fail("download native bridge " + name + " has no instructions"); continue; }
                if (body.get(0).getOpcode() != (name.equals("hushDownloadCloseup") ? Opcode.IGET_BOOLEAN : Opcode.IGET_OBJECT) || !(reference(body.get(0)) instanceof FieldReference)
                        || !((FieldReference) reference(body.get(0))).getDefiningClass().equals(PIN_MENU)) fail("download native bridge " + name + " reads no menu field");
                else {
                    String expectedField = name.equals("hushDownloadPin") ? "pin" : name.equals("hushDownloadMenu") ? "modalView"
                            : name.equals("hushDownloadOrigin") ? "originView" : name.equals("hushDownloadCloseup") ? "isPinCloseup" : "presenter";
                    if (!((FieldReference) reference(body.get(0))).getName().equals(expectedField)
                            || ((TwoRegisterInstruction) body.get(0)).getRegisterB() != parameter(bridges.get(0), -1))
                        fail("download native bridge " + name + " reads the wrong receiver or field");
                }
                if (!name.equals("hushDismissDownload") && (body.size() != 2 || body.get(1).getOpcode() != (name.equals("hushDownloadCloseup") ? Opcode.RETURN : Opcode.RETURN_OBJECT)
                        || firstRegister(body.get(0)) != firstRegister(body.get(1)))) fail("download native getter " + name + " is not a field read and return");
                if (name.equals("hushDismissDownload")) {
                    FieldReference presenter = reference(body.get(0)) instanceof FieldReference ? (FieldReference) reference(body.get(0)) : null;
                    List<Method> dismissals = new ArrayList<>();
                    ClassDef presenterType = presenter == null ? null : clean.classes.get(presenter.getType());
                    if (presenterType != null) for (Method method : presenterType.getMethods()) if (descriptor(method).equals("()V")
                            && AccessFlags.PUBLIC.isSet(method.getAccessFlags()) && dismissal(instructions(method).stream().map(Instruction::getOpcode).toList())) dismissals.add(method);
                    if (dismissals.size() != 1 || body.size() != 4 || body.get(1).getOpcode() != Opcode.IF_EQZ
                            || !dismissals.get(0).toString().equals(String.valueOf(reference(body.get(2))))
                            || !arguments(body.get(2)).equals(List.of(firstRegister(body.get(0)))) || body.get(3).getOpcode() != Opcode.RETURN_VOID)
                        fail("download dismissal bridge no longer dispatches its native presenter event");
                    else {
                        Layout nativeLayout = new Layout(bridges.get(0).getImplementation());
                        if (firstRegister(body.get(1)) != firstRegister(body.get(0)) || nativeLayout.addresses.get(1)
                                + ((OffsetInstruction) body.get(1)).getCodeOffset() != nativeLayout.addresses.get(3)) fail("download dismissal bridge lost its absent-presenter fallback");
                    }
                }
            }
        }
        carouselSlides(BASE + "actions/CarouselSlides;->shown(Landroid/view/View;Ljava/lang/Object;I)V");
        capability(c.callee, m != null && layout != null);
    }

    static final String CLOSEUP_CAROUSEL_VIEW = "Lcom/pinterest/ads/onetap/view/CloseupCarouselView;",
            CAROUSEL_INDEX_VIEW = "Lcom/pinterest/feature/pincarouselads/view/CarouselIndexView;";

    /**
     * A carousel pin's closeup tells Download pins which slide it moves to: at the head of the
     * closeup carousel module's slide change (the one closeup module holding both the carousel's
     * pager and its dots), the module's pin read through the closeup module's own getter into a
     * local, then the hook with the module, that pin and the slide asked for. A build without that
     * one method has no call, and downloads save the carousel's cover.
     */
    void carouselSlides(String hook) {
        List<Method> changes = new ArrayList<>();
        for (ClassDef owner : clean.classes.values()) {
            Set<String> types = new HashSet<>();
            for (Field field : owner.getFields()) types.add(field.getType());
            if (!types.contains(CLOSEUP_CAROUSEL_VIEW) || !types.contains(CAROUSEL_INDEX_VIEW)) continue;
            boolean closeup = false;
            for (String type = owner.getSuperclass(); type != null && !closeup; ) {
                closeup = type.equals(CLOSEUP_MODULE);
                ClassDef parent = clean.classes.get(type);
                type = parent == null ? null : parent.getSuperclass();
            }
            if (!closeup) continue;
            for (Method method : owner.getMethods()) {
                if (!descriptor(method).equals("(I)V") || AccessFlags.STATIC.isSet(method.getAccessFlags())) continue;
                List<Instruction> body = instructions(method);
                if (body.stream().map(Instruction::getOpcode).toList().equals(List.of(Opcode.IGET, Opcode.IF_NE,
                        Opcode.RETURN_VOID, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID))
                        && reference(body.get(3)) instanceof MethodReference to && to.getDefiningClass().equals(owner.getType())
                        && descriptor(to).equals("(I)V")) changes.add(method);
            }
        }
        Method m = actual(uniqueIfAny(changes, "closeup carousel slide change"));
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return;
        String pinType = "";
        ClassDef menu = clean.classes.get(PIN_MENU);
        if (menu != null) for (Field field : menu.getFields()) if (field.getName().equals("pin")) pinType = field.getType();
        List<Instruction> body = instructions(m);
        int self = parameter(m, -1);
        if (sites.get(0) != 2 || body.get(0).getOpcode() != Opcode.INVOKE_VIRTUAL
                || !(CLOSEUP_MODULE + "->getPin()" + pinType).equals(String.valueOf(reference(body.get(0))))
                || !arguments(body.get(0)).equals(List.of(self)) || body.get(1).getOpcode() != Opcode.MOVE_RESULT_OBJECT
                || firstRegister(body.get(1)) >= self
                || !arguments(body.get(2)).equals(List.of(self, firstRegister(body.get(1)), parameter(m, 0)))) {
            fail("closeup carousel hook doesn't pass the module, its own pin and the slide asked for before the slide change's check");
            return;
        }
        remove(m, 0, 3);
    }

    /**
     * The full-screen overflow sheet a pin closeup opens under android_overflow_gestalt_sheet (#2):
     * one hand-over in front of each return of the method that builds its rows, one mark on its own
     * Download image row, and six stubs bound to the sheet's menu data, row list, row factory and
     * the presenter method that closes it. A build without the sheet expects none of it.
     */
    /** Whether [m] reads Pinterest's Download image title id, the row the sheet's mark goes on. */
    boolean readsDownloadTitle(Method m) {
        return instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET && reference(i) instanceof FieldReference title
                && title.getName().equals("save_to_device") && title.getType().equals("I"));
    }

    void downloadSheet(String downloads, ClassDef menu) {
        ClassDef location = clean.classes.get("Lcom/pinterest/feature/GridActionsLocation$PIN_OVERFLOW_MENU_MODAL_FRAGMENT;");
        if (location == null) return;
        Set<String> named = new TreeSet<>();
        for (Method init : location.getMethods()) if (init.getName().equals("<init>"))
            for (Instruction i : instructions(init)) if (i.getOpcode() == Opcode.CONST_CLASS) named.add(String.valueOf(reference(i)));
        ClassDef fragment = named.size() == 1 ? clean.classes.get(named.iterator().next()) : null;
        if (fragment == null) { fail("download sheet location names no single fragment"); return; }
        List<Method> builders = new ArrayList<>();
        for (Method candidate : fragment.getMethods()) if (candidate.getName().equals("onViewCreated") && candidate.getImplementation() != null
                && descriptor(candidate).equals("(Landroid/view/View;Landroid/os/Bundle;)V")) builders.add(candidate);
        Method builder = unique(builders, "download sheet row builder");
        Method m = actual(builder);
        if (builder == null || m == null) return;
        int returns = 0;
        for (Instruction i : instructions(builder)) if (i.getOpcode() == Opcode.RETURN_VOID) returns++;
        List<Instruction> body = instructions(m);
        for (int at : calls(m, downloads + "->attachSheet(Ljava/lang/Object;)V", returns)) {
            if (at + 1 >= body.size() || body.get(at + 1).getOpcode() != Opcode.RETURN_VOID || !arguments(body.get(at)).equals(List.of(parameter(m, -1))))
                fail("download sheet hand-over at " + at + " is not the sheet itself in front of a return");
            remove(m, at, at + 1);
        }
        // Up to 14.43.0 onViewCreated builds the rows itself; from 14.44.0 it calls a method of the
        // sheet's own that does, and the row mark goes there.
        Method rows = builder;
        if (!readsDownloadTitle(builder)) {
            List<Method> rowBuilders = new ArrayList<>();
            for (Method candidate : fragment.getMethods()) if (candidate.getImplementation() != null && readsDownloadTitle(candidate)) rowBuilders.add(candidate);
            rows = unique(rowBuilders, "download sheet row list");
            if (rows == null) return;
            String called = rows.toString();
            if (instructions(builder).stream().noneMatch(i -> reference(i) instanceof MethodReference r && r.toString().equals(called)))
                fail("download sheet builds its rows in " + rows.getName() + ", which onViewCreated never calls");
        }
        Method marked = rows == builder ? m : actual(rows);
        List<Instruction> rowBody = marked == null ? List.of() : instructions(marked);
        List<Integer> marks = marked == null ? List.of() : calls(marked, downloads + "->nativeRow(Landroid/view/View;)V", 1);
        if (marks.size() == 1) {
            int at = marks.get(0);
            boolean titled = false;
            for (int i = Math.max(0, at - 9); i < at - 2; i++) if (reference(rowBody.get(i)) instanceof FieldReference title
                    && title.getName().equals("save_to_device")) titled = true;
            if (at < 2 || rowBody.get(at - 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT
                    || !(reference(rowBody.get(at - 2)) instanceof MethodReference factory)
                    || !factory.getDefiningClass().equals(fragment.getType()) || !factory.getReturnType().equals("Landroid/widget/RelativeLayout;")
                    || !arguments(rowBody.get(at)).equals(List.of(firstRegister(rowBody.get(at - 1)))) || !titled)
                fail("download sheet mark is not on the sheet's own Download image row");
            remove(marked, at, at + 1);
        }
        String type = fragment.getType();
        String pinType = "";
        if (menu != null) for (Field field : menu.getFields()) if (field.getName().equals("pin")) pinType = field.getType();
        Map<String, String> reads = new LinkedHashMap<>();
        reads.put("sheetPin(Ljava/lang/Object;)Ljava/lang/Object;", pinType);
        reads.put("sheetOrigin(Ljava/lang/Object;)Landroid/view/View;", "Landroid/view/View;");
        reads.put("sheetCloseup(Ljava/lang/Object;)Z", "Z");
        for (Map.Entry<String, String> read : reads.entrySet()) {
            Method stub = actual(downloads + "->" + read.getKey());
            if (stub == null) continue;
            List<Instruction> code = instructions(stub);
            MethodReference getter = code.size() == 5 && reference(code.get(1)) instanceof MethodReference g ? g : null;
            ClassDef data = getter == null ? null : clean.classes.get(getter.getReturnType());
            boolean described = false;
            if (data != null) for (Method method : data.getMethods()) if (method.getName().equals("toString"))
                for (Instruction i : instructions(method)) if (reference(i) instanceof StringReference text
                        && text.getString().equals("PinOverflowMenuModalData(pin=")) described = true;
            if (getter == null || !described) { fail("download sheet stub " + read.getKey() + " reads no menu data"); continue; }
            bridge(downloads + "->" + read.getKey(), type, getter.getName(), "()" + getter.getReturnType());
            FieldReference field = reference(code.get(3)) instanceof FieldReference f ? f : null;
            boolean flag = read.getValue().equals("Z");
            if (code.get(2).getOpcode() != Opcode.MOVE_RESULT_OBJECT || field == null || !field.getDefiningClass().equals(data.getType())
                    || !field.getType().equals(read.getValue()) || code.get(3).getOpcode() != (flag ? Opcode.IGET_BOOLEAN : Opcode.IGET_OBJECT)
                    || ((TwoRegisterInstruction) code.get(3)).getRegisterB() != firstRegister(code.get(2))
                    || code.get(4).getOpcode() != (flag ? Opcode.RETURN : Opcode.RETURN_OBJECT) || firstRegister(code.get(4)) != firstRegister(code.get(3)))
                fail("download sheet stub " + read.getKey() + " reads the wrong menu data field");
        }
        Method list = actual(downloads + "->sheetView(Ljava/lang/Object;)Landroid/view/ViewGroup;");
        if (list != null) {
            List<Instruction> code = instructions(list);
            if (code.size() != 4 || !(reference(code.get(1)) instanceof MethodReference getter)
                    || !getter.getReturnType().equals("Landroid/widget/LinearLayout;") || !getter.getParameterTypes().isEmpty()
                    || code.get(2).getOpcode() != Opcode.MOVE_RESULT_OBJECT || code.get(3).getOpcode() != Opcode.RETURN_OBJECT)
                fail("download sheet list stub returns no row list");
            else bridge(downloads + "->sheetView(Ljava/lang/Object;)Landroid/view/ViewGroup;", type, getter.getName(), "()Landroid/widget/LinearLayout;");
        }
        Method row = actual(downloads + "->sheetRow(Ljava/lang/Object;Ljava/lang/String;)Landroid/view/View;");
        if (row != null) {
            List<Instruction> code = instructions(row);
            MethodReference factory = code.size() == 5 && reference(code.get(2)) instanceof MethodReference f ? f : null;
            List<String> types = factory == null ? List.of() : factory.getParameterTypes().stream().map(Object::toString).toList();
            if (factory == null || code.get(0).getOpcode() != Opcode.CHECK_CAST || !type.equals(String.valueOf(reference(code.get(0))))
                    || firstRegister(code.get(0)) != parameter(row, 0) || code.get(1).getOpcode() != Opcode.SGET_OBJECT
                    || !(reference(code.get(1)) instanceof FieldReference icon) || !icon.getName().equals("DOWNLOAD")
                    || !factory.getDefiningClass().equals(type) || !factory.getReturnType().equals("Landroid/widget/RelativeLayout;")
                    || types.size() != 2 || !types.contains("Ljava/lang/String;") || !types.contains(icon.getType())
                    || code.get(3).getOpcode() != Opcode.MOVE_RESULT_OBJECT || code.get(4).getOpcode() != Opcode.RETURN_OBJECT
                    || firstRegister(code.get(3)) != firstRegister(code.get(4))) fail("download sheet row stub has no native row contract");
            else {
                List<Integer> args = types.get(0).equals("Ljava/lang/String;") ? List.of(parameter(row, 0), parameter(row, 1), firstRegister(code.get(1)))
                        : List.of(parameter(row, 0), firstRegister(code.get(1)), parameter(row, 1));
                if (!arguments(code.get(2)).equals(args)) fail("download sheet row factory receives the wrong icon or title");
                actual(factory.toString());
            }
        }
        Method dismiss = actual(downloads + "->dismissSheet(Ljava/lang/Object;)V");
        if (dismiss != null) {
            List<Instruction> code = instructions(dismiss);
            FieldReference held = code.size() == 5 && reference(code.get(1)) instanceof FieldReference f ? f : null;
            MethodReference closer = held != null && reference(code.get(3)) instanceof MethodReference c ? c : null;
            ClassDef presenter = held == null ? null : clean.classes.get(held.getType());
            boolean closes = false;
            if (presenter != null && closer != null) for (Method method : presenter.getMethods())
                if (method.getName().equals(closer.getName()) && descriptor(method).equals("()V") && AccessFlags.PUBLIC.isSet(method.getAccessFlags()))
                    for (Instruction i : instructions(method)) if (i.getOpcode() == Opcode.CHECK_CAST && type.equals(String.valueOf(reference(i)))) closes = true;
            if (closer == null || code.get(0).getOpcode() != Opcode.CHECK_CAST || !type.equals(String.valueOf(reference(code.get(0))))
                    || firstRegister(code.get(0)) != parameter(dismiss, 0) || code.get(1).getOpcode() != Opcode.IGET_OBJECT
                    || !held.getDefiningClass().equals(type) || ((TwoRegisterInstruction) code.get(1)).getRegisterB() != parameter(dismiss, 0)
                    || code.get(2).getOpcode() != Opcode.IF_EQZ || firstRegister(code.get(2)) != firstRegister(code.get(1))
                    || !closer.getDefiningClass().equals(held.getType()) || !arguments(code.get(3)).equals(List.of(firstRegister(code.get(1))))
                    || code.get(4).getOpcode() != Opcode.RETURN_VOID || !closes) fail("download sheet dismissal no longer reaches the presenter method that closes it");
            else {
                Layout layout = new Layout(dismiss.getImplementation());
                if (layout.addresses.get(2) + ((OffsetInstruction) code.get(2)).getCodeOffset() != layout.addresses.get(4))
                    fail("download sheet dismissal lost its absent-presenter fallback");
            }
        }
    }

    void bridge(String key, String type, String name, String shape) {
        Method m = actual(key);
        if (m == null) return;
        List<Instruction> body = instructions(m);
        String nativeKey = type + "->" + name + shape;
        if (body.size() < 3 || body.get(0).getOpcode() != Opcode.CHECK_CAST || !type.equals(String.valueOf(reference(body.get(0))))
                || firstRegister(body.get(0)) != parameter(m, 0) || !nativeKey.equals(String.valueOf(reference(body.get(1))))
                || !arguments(body.get(1)).equals(List.of(parameter(m, 0)))) fail(key + " has no typed native bridge dispatch");
        actual(nativeKey);
    }
}
