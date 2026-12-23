package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** The pin long-press menu: its added buttons, their order and what each one opens. */
abstract class LongPressRules extends HomeRules {
    LongPressRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /**
     * The long-press menu's Download button: one call at the head of the menu's show method with
     * the menu and its event, nothing borrowed, and seven stubs bound to the members the clean APK
     * has for them: the event's pin, the menu's shown id, the pin's id getter, the menu's button
     * list and layout method, a button's detached mark and spring driver, and Pinterest's own
     * button model, icon, string, factory and styler. The newer menu is claimed with them.
     */
    void longPress(Contract c) {
        String menuType = c.strings.get(1);
        String item = "Lcom/pinterest/ui/menu/ContextMenuItemView;";
        String arrayList = "Ljava/util/ArrayList;";
        ClassDef menu = clean.classes.get(menuType);
        List<Method> shows = new ArrayList<>(), lists = new ArrayList<>();
        if (menu != null) for (Method method : menu.getMethods()) {
            if (method.getImplementation() == null || AccessFlags.STATIC.isSet(method.getAccessFlags())) continue;
            List<String> parameters = method.getParameterTypes().stream().map(Object::toString).toList();
            if (parameters.size() == 2 && parameters.stream().allMatch(p -> p.startsWith("L") && !p.startsWith("Ljava/") && !p.startsWith("Landroid/")))
                shows.add(method);
            if (method.getReturnType().equals("V") && parameters.equals(List.of("Ljava/util/List;"))
                    && AccessFlags.PUBLIC.isSet(method.getAccessFlags()) && AccessFlags.FINAL.isSet(method.getAccessFlags())) lists.add(method);
        }
        Method show = unique(shows, "long-press menu show method");
        Method list = unique(lists, "long-press menu item list method");
        Method m = actual(show);
        List<Integer> sites = calls(m, c.strings.get(0), 1);
        if (m != null && sites.size() == 1) {
            if (sites.get(0) != 0 || !arguments(instructions(m).get(0)).equals(List.of(parameter(m, -1), parameter(m, 0))))
                fail("long-press hook is not the show method's first instruction with the menu and its event");
            remove(m, sites.get(0), sites.get(0) + 1);
        }

        // The clean members each stub has to name, found the way the patch finds them.
        String event = show == null ? null : show.getParameterTypes().get(0).toString();
        ClassDef eventClass = event == null ? null : clean.classes.get(event);
        ClassDef pinMenu = clean.classes.get(PIN_MENU);
        String pin = null;
        if (pinMenu != null) for (Field field : pinMenu.getFields()) if (field.getName().equals("pin")) pin = field.getType();
        ClassDef pinClass = pin == null ? null : clean.classes.get(pin);
        List<Field> models = new ArrayList<>();
        if (eventClass != null && pinClass != null) for (Field field : eventClass.getFields())
            if (!AccessFlags.STATIC.isSet(field.getAccessFlags()) && pinClass.getInterfaces().contains(field.getType())) models.add(field);
        if (models.size() != 1) fail("long-press event has " + models.size() + " pin interface fields, expected 1");
        Field model = models.size() == 1 ? models.get(0) : null;
        ClassDef face = model == null ? null : clean.classes.get(model.getType());
        List<Method> getters = new ArrayList<>();
        if (face != null) for (Method method : face.getMethods()) if (AccessFlags.ABSTRACT.isSet(method.getAccessFlags())
                && method.getParameterTypes().isEmpty() && method.getReturnType().equals("Ljava/lang/String;")) getters.add(method);
        Method getter = unique(getters, "long-press pin id getter");
        List<Field> shownFields = new ArrayList<>();
        if (menu != null) for (Field field : menu.getFields())
            if (!AccessFlags.STATIC.isSet(field.getAccessFlags()) && field.getType().equals("Ljava/lang/String;")) shownFields.add(field);
        if (shownFields.size() != 1) fail("long-press menu has " + shownFields.size() + " shown id fields, expected 1");
        // The button list is the ArrayList field whose value the list method hands to add().
        Set<String> added = new TreeSet<>();
        if (list != null) {
            List<Instruction> body = instructions(list);
            for (int at = 0; at < body.size(); at++) {
                if (body.get(at).getOpcode() != Opcode.IGET_OBJECT || !(reference(body.get(at)) instanceof FieldReference field)
                        || !field.getDefiningClass().equals(menuType) || !field.getType().equals(arrayList)) continue;
                int held = firstRegister(body.get(at));
                for (int next = at + 1; next < body.size(); next++) {
                    Instruction i = body.get(next);
                    if (String.valueOf(reference(i)).equals(arrayList + "->add(Ljava/lang/Object;)Z") && !arguments(i).isEmpty()
                            && arguments(i).get(0) == held) { added.add(field.toString()); break; }
                    if (i.getOpcode().setsRegister() && firstRegister(i) == held) break;
                }
            }
        }
        if (added.size() != 1) fail("long-press menu list method adds to " + added.size() + " button lists, expected 1");
        List<ClassDef> buttonModels = new ArrayList<>(), strings = new ArrayList<>();
        for (Method method : clean.holding("ContextMenuItemIcon(iconResId=")) if (method.getName().equals("toString")
                && clean.classes.get(method.getDefiningClass()) != null && !buttonModels.contains(clean.classes.get(method.getDefiningClass())))
            buttonModels.add(clean.classes.get(method.getDefiningClass()));
        ClassDef buttonModel = uniqueClass(buttonModels, "long-press menu button model");
        String icon = null;
        if (buttonModel != null) for (Method method : buttonModel.getMethods()) if (method.getName().equals("<init>")
                && method.getParameterTypes().size() == 4 && method.getParameterTypes().subList(1, 4).stream().map(Object::toString).toList()
                .equals(List.of("I", "I", "Lkotlin/jvm/functions/Function0;"))) icon = method.getParameterTypes().get(0).toString();
        List<Method> factories = new ArrayList<>(), stylers = new ArrayList<>();
        for (ClassDef owner : clean.classes.values()) {
            if (owner.getType().startsWith(OWN)) continue;
            Set<String> statics = new HashSet<>();
            for (Field field : owner.getStaticFields()) if (field.getType().equals("I")) statics.add(field.getName());
            if (statics.contains("download") && statics.contains("contextmenu_share")) strings.add(owner);
            for (Method method : owner.getMethods()) {
                if (!AccessFlags.STATIC.isSet(method.getAccessFlags()) || method.getImplementation() == null) continue;
                List<String> parameters = method.getParameterTypes().stream().map(Object::toString).toList();
                if (buttonModel != null && method.getReturnType().equals(item) && parameters.equals(List.of("Landroid/content/Context;", buttonModel.getType())))
                    factories.add(method);
                if (method.getReturnType().equals("V") && parameters.equals(List.of(item)) && instructions(method).stream().anyMatch(i ->
                        reference(i) instanceof FieldReference field && field.getName().equals("themed_sema_color_icon_inverse"))) stylers.add(method);
            }
        }
        Method factory = unique(factories, "long-press menu button factory");
        Method styler = unique(stylers, "long-press menu button styler");
        ClassDef stringsClass = uniqueClass(strings, "long-press Download string class");
        boolean resolved = m != null && list != null && model != null && getter != null && shownFields.size() == 1 && added.size() == 1
                && icon != null && factory != null && styler != null && stringsClass != null;

        if (resolved) {
            String own = BASE + "actions/LongPressDownload;->";
            String faceType = model.getType(), shown = shownFields.get(0).getName(), modelType = buttonModel.getType();
            stub(own + "eventPin(Ljava/lang/Object;)Ljava/lang/Object;", List.of(Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_OBJECT,
                    Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT),
                    Arrays.asList(null, event, event + "->" + model.getName() + ":" + faceType, pin, null, null, null, null));
            stub(own + "menuModel(Ljava/lang/Object;)Ljava/lang/String;", List.of(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT),
                    Arrays.asList(menuType, menuType + "->" + shown + ":Ljava/lang/String;", null));
            stub(own + "modelId(Ljava/lang/Object;)Ljava/lang/String;", List.of(Opcode.CHECK_CAST, Opcode.INVOKE_INTERFACE,
                    Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), Arrays.asList(faceType, getter.toString(), null, null));
            stub(own + "menuItems(Ljava/lang/Object;)Ljava/util/ArrayList;", List.of(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT),
                    Arrays.asList(menuType, added.iterator().next(), null));
            stub(own + "layoutItems(Ljava/lang/Object;Ljava/util/List;)V", List.of(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID),
                    Arrays.asList(menuType, list.toString(), null));
            Method button = stub(own + "downloadItem(Landroid/content/Context;)Landroid/view/View;", List.of(Opcode.NEW_INSTANCE,
                    Opcode.SGET_OBJECT, Opcode.SGET, Opcode.CONST_4, Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
                    Opcode.INVOKE_STATIC, Opcode.RETURN_OBJECT), Arrays.asList(modelType, icon + "->DOWNLOAD:" + icon,
                    stringsClass.getType() + "->download:I", null, modelType + "-><init>(" + icon + "IILkotlin/jvm/functions/Function0;)V",
                    factory.toString(), null, styler.toString(), null));
            if (button != null) {
                List<Instruction> body = instructions(button);
                int made = firstRegister(body.get(0)), shaped = firstRegister(body.get(6));
                if (!arguments(body.get(4)).equals(List.of(made, firstRegister(body.get(1)), firstRegister(body.get(2)), firstRegister(body.get(2)),
                        firstRegister(body.get(3)))) || ((NarrowLiteralInstruction) body.get(3)).getNarrowLiteral() != 0
                        || !arguments(body.get(5)).equals(List.of(parameter(button, 0), made))
                        || !arguments(body.get(7)).equals(List.of(shaped)) || firstRegister(body.get(8)) != shaped)
                    fail("long-press download button stub builds the button from the wrong registers");
            }
            // A button the hook put back gets its springs back: the boolean its detach handler
            // sets and the job that handler cancels, both cleared from one zero.
            String[] springs = springReset(item);
            if (springs == null) {
                fail("long-press menu button has no single detached mark and spring driver to clear");
                resolved = false;
            } else {
                Method reset = stub(own + "springsReattached(Ljava/lang/Object;)V", List.of(Opcode.CHECK_CAST, Opcode.CONST_4,
                        Opcode.IPUT_BOOLEAN, Opcode.IPUT_OBJECT, Opcode.RETURN_VOID), Arrays.asList(item, null, springs[0], springs[1], null));
                if (reset != null) {
                    List<Instruction> body = instructions(reset);
                    int held = parameter(reset, 0), zero = firstRegister(body.get(1));
                    if (firstRegister(body.get(0)) != held || zero == held || ((NarrowLiteralInstruction) body.get(1)).getNarrowLiteral() != 0
                            || firstRegister(body.get(2)) != zero || ((TwoRegisterInstruction) body.get(2)).getRegisterB() != held
                            || firstRegister(body.get(3)) != zero || ((TwoRegisterInstruction) body.get(3)).getRegisterB() != held)
                        fail("long-press springs reset doesn't clear the button's own mark and driver from a zero");
                }
            }
            if (!longPressCompose(c.strings.get(2), c.strings.get(3), event, faceType, pin, icon, stringsClass.getType())) resolved = false;
        }
        if (resolved) longPressButton = new String[] {icon, buttonModel.getType(), factory.toString(), styler.toString()};
        capability(c.callee, resolved);
    }

    /**
     * Long-press View (#37) and Copy (#72): the round menu's button built the way Download's is, with
     * another of Pinterest's icons and the label the extension hands it, and the newer list's icon
     * and label pair. A build whose icon set has no public [iconName] keeps both stubs answering
     * null, and the button stays out of both menus.
     */
    void longPressAdded(Contract c, String iconName, String named) {
        capability(c.callee, longPressButtons(c, iconName, named, longPressIcon(iconName)));
    }

    /** Whether the clean menu's icon set has a public [name]. */
    boolean longPressIcon(String name) {
        String[] button = longPressButton;
        ClassDef icons = button == null ? null : clean.classes.get(button[0]);
        boolean present = false;
        if (icons != null) for (Field f : icons.getStaticFields()) present |= f.getName().equals(name) && f.getType().equals(button[0])
                && AccessFlags.PUBLIC.isSet(f.getAccessFlags());
        return present;
    }

    /** Both of one added button's stubs: built when [wanted], and answering null when it isn't. */
    boolean longPressButtons(Contract c, String iconName, String named, boolean wanted) {
        String item = c.strings.get(0), compose = c.strings.get(1), pair = "Lkotlin/Pair;";
        String[] button = longPressButton;
        if (!wanted) {
            for (String key : List.of(item, compose)) stub(key, List.of(Opcode.CONST_4, Opcode.RETURN_OBJECT), Arrays.asList(null, null));
            return false;
        }
        String icon = button[0], model = button[1];
        Method view = stub(item, List.of(Opcode.NEW_INSTANCE, Opcode.SGET_OBJECT, Opcode.CONST_4, Opcode.INVOKE_DIRECT, Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.RETURN_OBJECT), Arrays.asList(model, icon + "->" + iconName + ":" + icon, null,
                model + "-><init>(" + icon + "IILkotlin/jvm/functions/Function0;)V", button[2], null, button[3], null));
        boolean built = view != null;
        if (view != null) {
            List<Instruction> body = instructions(view);
            int made = firstRegister(body.get(0)), label = parameter(view, 1), shaped = firstRegister(body.get(5));
            if (!arguments(body.get(3)).equals(List.of(made, firstRegister(body.get(1)), label, label, firstRegister(body.get(2))))
                    || ((NarrowLiteralInstruction) body.get(2)).getNarrowLiteral() != 0
                    || !arguments(body.get(4)).equals(List.of(parameter(view, 0), made))
                    || !arguments(body.get(6)).equals(List.of(shaped)) || firstRegister(body.get(7)) != shaped) {
                fail("long-press " + named + " button stub builds the button from the wrong registers"); built = false;
            }
        }
        Method label = stub(compose, List.of(Opcode.NEW_INSTANCE, Opcode.SGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
                Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT), Arrays.asList(pair, icon + "->" + iconName + ":" + icon,
                "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;", null, pair + "-><init>(Ljava/lang/Object;Ljava/lang/Object;)V", null));
        boolean paired = label != null;
        if (label != null) {
            List<Instruction> body = instructions(label);
            int made = firstRegister(body.get(0)), boxed = firstRegister(body.get(3));
            if (!arguments(body.get(2)).equals(List.of(parameter(label, 0)))
                    || !arguments(body.get(4)).equals(List.of(made, firstRegister(body.get(1)), boxed)) || firstRegister(body.get(5)) != made) {
                fail("newer long-press menu " + named + " stub pairs the wrong registers"); paired = false;
            }
        }
        return built && paired;
    }

    /**
     * Long-press Delete: the two buttons built the way View's are, Pinterest's own check of whose pin it
     * is, and the alert its edit screen's Delete shows. That alert is read from the clean APK by walking
     * the one click that names its title and builds it, once for a pin and once for an idea pin (the other
     * edit screen hands the same words to its own presenter), and the stub has to build the same delete,
     * words, callbacks and post from the same parts of Pinterest's component.
     * A build without that click or the trash can keeps all four stubs as the extension wrote them.
     */
    void longPressDelete(Contract c) {
        String ownKey = c.strings.get(2), confirmKey = c.strings.get(3), what = "long-press Delete";
        List<Method> clicks = new ArrayList<>();
        for (ClassDef owner : clean.classes.values()) if (!owner.getType().startsWith(OWN)) for (Method method : owner.getMethods())
            if (method.getName().equals("onClick") && readsField(method, "delete_pin_confirm_title") && instructions(method).stream().anyMatch(i ->
                    i.getOpcode() == Opcode.IPUT_OBJECT && ((FieldReference) reference(i)).getType().equals("Lkotlin/jvm/functions/Function1;"))) clicks.add(method);
        boolean wanted = clicks.size() == 1 && longPressIcon("TRASH_CAN");
        boolean drawn = longPressButtons(c, "TRASH_CAN", "Delete", wanted);
        if (!wanted) {
            stub(ownKey, List.of(Opcode.CONST_4, Opcode.RETURN), Arrays.asList(null, null));
            Method kept = actual(confirmKey);
            if (kept != null && !instructions(kept).stream().map(Instruction::getOpcode).toList().equals(List.of(Opcode.RETURN_VOID)))
                fail(confirmKey + " asks on a build with no Delete to copy");
            capability(c.callee, false);
            return;
        }
        Method click = clicks.get(0), edits = null;
        String idea = null;
        for (Instruction i : instructions(click)) {
            if (i.getOpcode() != Opcode.INVOKE_STATIC || !(reference(i) instanceof MethodReference call) || !call.getReturnType().equals("Z")
                    || call.getParameterTypes().size() != 1) continue;
            Method asks = clean.methods.get(call.toString());
            if (asks != null && readsField(asks, "EDIT_PINS")) edits = asks;
            else if (edits != null && idea == null && descriptor(call).equals(descriptor(edits))) idea = call.toString();
        }
        // Being able to edit a pin starts with whose it is, and that check starts with the signed-in account.
        String owns = null;
        if (edits != null) for (Instruction i : instructions(edits))
            if (owns == null && reference(i) instanceof MethodReference call && descriptor(call).equals(descriptor(edits))) owns = call.toString();
        Method owner = owns == null ? null : clean.methods.get(owns);
        if (idea == null || owner == null || owner.getImplementation() == null) {
            fail(what + " finds no owner check or idea pin check in " + click);
            capability(c.callee, false);
            return;
        }
        String pin = edits.getParameterTypes().get(0).toString();
        boolean gated = stub(ownKey, List.of(Opcode.CHECK_CAST, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN),
                Arrays.asList(pin, owns, null, null)) != null;
        Method confirm = actual(confirmKey);
        boolean asks = confirm != null;
        if (confirm != null) {
            Set<String> reached = new TreeSet<>();
            for (Instruction i : instructions(confirm)) if (i.getOpcode() == Opcode.CONST_CLASS || i.getOpcode() == Opcode.INVOKE_STATIC
                    && reference(i) instanceof MethodReference call && List.of("()Landroid/content/Context;",
                    "(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;").contains(descriptor(call))) reached.add(String.valueOf(reference(i)));
            boolean known = false;
            for (Instruction i : instructions(owner)) if (reference(i) instanceof MethodReference call && call.getParameterTypes().isEmpty()
                    && clean.methods.get(call.toString()) instanceof Method account && account.getImplementation() != null)
                known |= instructions(account).stream().map(n -> String.valueOf(reference(n))).toList().containsAll(reached);
            if (reached.size() != 3 || !known) { fail(what + " reaches Pinterest's component another way than its owner check does: " + reached); asks = false; }
            for (boolean ideaPin : new boolean[] {false, true}) {
                Asked stock = asked(click, idea, ideaPin), ours = asked(confirm, idea, ideaPin);
                String title = ideaPin ? "->delete_idea_pin_confirm_title:I" : "->delete_pin_confirm_title:I";
                if (stock == null || stock.made().size() != 8 || !stock.made().get(1).contains(title)) {
                    fail(what + " can't follow " + click + " to its alert"); asks = false; continue;
                }
                // The pin is the one value the component doesn't hand over. Everything else has to come from it.
                List<String> parts = stock.from().stream().map(field -> componentPart(field)).toList();
                if (parts.stream().filter(part -> part == null).count() != 1) { fail(what + " can't tell where the edit screen gets " + stock.from()); asks = false; }
                if (ours == null || !ours.made().equals(stock.made())) {
                    fail(what + " asks with " + (ours == null ? "nothing" : ours.made()) + " where Pinterest asks with " + stock.made()); asks = false;
                } else if (!ours.from().equals(parts)) {
                    fail(what + " hands its delete " + ours.from() + " where the edit screen has " + parts); asks = false;
                }
            }
        }
        capability(c.callee, drawn && gated && asks);
    }

    private static boolean readsField(Method m, String name) {
        return m.getImplementation() != null && instructions(m).stream().anyMatch(i -> reference(i) instanceof FieldReference field && field.getName().equals(name));
    }

    /**
     * What one run of a delete builds on its way to the alert it posts: each constructor, each callback
     * kept on the alert and the post, with what every argument is, and [from], the members the delete's
     * own arguments and the event bus were read from.
     */
    private record Asked(List<String> made, List<String> from) {}

    /** Runs [m] for a pin or an idea pin, by what [check] would answer, or null when it posts nothing that way. */
    private Asked asked(Method m, String check, boolean ideaPin) {
        List<Instruction> body = instructions(m);
        FeatureFlow graph = flow(m);
        boolean ours = m.getDefiningClass().startsWith(OWN), checked = false;
        Map<Integer, String> held = new HashMap<>(), from = new HashMap<>();
        for (int n = 0; n < m.getParameterTypes().size(); n++) held.put(parameter(m, n), m.getParameterTypes().get(n).toString());
        // The click serves the screen's other rows too, and one of those asks the same thing. Ours leads to the title.
        int checkAt = -1;
        for (int at = 0; at < body.size() && checkAt < 0; at++) if (String.valueOf(reference(body.get(at))).equals(check)
                && graph.reachable(at, false).stream().anyMatch(n -> reference(body.get(n)) instanceof FieldReference title
                && title.getName().equals("delete_pin_confirm_title"))) checkAt = at;
        if (checkAt < 0) return null;
        List<String> made = new ArrayList<>(), read = new ArrayList<>();
        int at = 0;
        for (int steps = 0; steps <= body.size(); steps++) {
            Instruction i = body.get(at);
            Reference ref = reference(i);
            Opcode op = i.getOpcode();
            int into = op.setsRegister() && i instanceof OneRegisterInstruction ? firstRegister(i) : -1;
            String value = null, origin = null;
            if (i instanceof NarrowLiteralInstruction && into >= 0) value = String.valueOf(((NarrowLiteralInstruction) i).getNarrowLiteral());
            else if (op == Opcode.SGET || op == Opcode.NEW_INSTANCE) value = String.valueOf(ref);
            else if (op == Opcode.CHECK_CAST) { value = String.valueOf(ref); origin = from.get(into); }
            else if (op == Opcode.NEW_ARRAY) value = ref + " of " + held.get(((TwoRegisterInstruction) i).getRegisterB());
            else if (op == Opcode.IGET_OBJECT) { value = ((FieldReference) ref).getType(); origin = ref.toString(); }
            else if (op.name.startsWith("move") && i instanceof TwoRegisterInstruction) {
                value = held.get(((TwoRegisterInstruction) i).getRegisterB()); origin = from.get(((TwoRegisterInstruction) i).getRegisterB());
            } else if (isMoveResult(op)) {
                MethodReference call = (MethodReference) reference(body.get(at - 1));
                boolean words = descriptor(call).startsWith("([Ljava/lang/String;I)");
                value = words ? call + " " + arguments(body.get(at - 1)).stream().map(held::get).toList() : op == Opcode.MOVE_RESULT ? call.toString() : call.getReturnType();
                origin = ours ? handedOver(body.get(at - 1), from) : onlyField(call);
            } else if (op == Opcode.IPUT_OBJECT) made.add(ref + " = " + held.get(firstRegister(i)));
            else if (op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE) {
                if (made.isEmpty()) for (int passed : arguments(i).subList(1, arguments(i).size())) read.add(from.get(passed));
                made.add(ref + " " + arguments(i).stream().map(held::get).toList());
            } else if (op == Opcode.INVOKE_STATIC && ((MethodReference) ref).getReturnType().equals("V")) {
                made.add(ref + " " + arguments(i).stream().map(held::get).toList());
                // The bus is one of the delete's own parts, so it's compared by where it was read from too.
                read.add(from.get(arguments(i).get(arguments(i).size() - 1)));
                return checked ? new Asked(made, read) : null;
            }
            if (into >= 0) { held.put(into, value); from.put(into, origin); }
            List<Integer> next = graph.normal.get(at);
            if (next.isEmpty()) return null;
            if (next.size() == 1) { at = next.get(0); continue; }
            if ((op == Opcode.IF_EQZ || op == Opcode.IF_NEZ) && check.equals(held.get(firstRegister(i)))) {
                checked = true;
                int elsewhere = branchTarget(graph.layout, at);
                at = (op == Opcode.IF_EQZ) == ideaPin ? at + 1 : elsewhere;
            } else if (ours) return null; // The stub asks nothing else.
            else if (checked) at++; // Pinterest's own null checks throw where they branch.
            else {
                int goal = checkAt;
                Integer way = next.stream().filter(n -> graph.reachable(n, false).get(goal)).findFirst().orElse(null);
                if (way == null) return null;
                at = way;
            }
        }
        return null;
    }

    /** The one field a getter of the edit screen's answers from, or null when it isn't one. */
    private String onlyField(MethodReference getter) {
        Method m = clean.methods.get(getter.toString());
        if (m == null || m.getImplementation() == null || !getter.getParameterTypes().isEmpty()) return null;
        List<String> read = instructions(m).stream().filter(i -> i.getOpcode() == Opcode.IGET_OBJECT).map(i -> reference(i).toString()).toList();
        return read.size() == 1 ? read.get(0) : null;
    }

    /** Where a value of Pinterest's component came from: the provider that held it and how it was asked, or the component's own getter. */
    private static String handedOver(Instruction call, Map<Integer, String> from) {
        MethodReference getter = (MethodReference) reference(call);
        if (!getter.getParameterTypes().isEmpty() || arguments(call).isEmpty()) return null;
        return getter.getReturnType().equals("Ljava/lang/Object;") ? from.get(arguments(call).get(0)) + " " + getter : getter.toString();
    }

    /** The part of the component a field of the edit screen is filled with when the screen is made, or null for one filled later. */
    private String componentPart(String field) {
        Set<String> parts = new TreeSet<>();
        String screen = field == null ? null : field.substring(0, field.indexOf("->"));
        for (ClassDef owner = clean.classes.get(screen); owner != null; owner = owner.getSuperclass() == null ? null : clean.classes.get(owner.getSuperclass()))
            for (Method method : owner.getMethods()) {
                if (!method.getName().equals("<init>") || method.getImplementation() == null) continue;
                List<Instruction> body = instructions(method);
                Map<Integer, String> from = new HashMap<>();
                for (int at = 0; at < body.size(); at++) {
                    Instruction i = body.get(at);
                    if (i.getOpcode() == Opcode.IPUT_OBJECT && reference(i).toString().equals(field) && from.get(firstRegister(i)) != null)
                        parts.add(from.get(firstRegister(i)));
                    if (!i.getOpcode().setsRegister() || !(i instanceof OneRegisterInstruction) || i.getOpcode() == Opcode.CHECK_CAST) continue;
                    from.put(firstRegister(i), i.getOpcode() == Opcode.IGET_OBJECT ? reference(i).toString()
                            : i.getOpcode() == Opcode.MOVE_RESULT_OBJECT && reference(body.get(at - 1)) instanceof MethodReference
                            ? handedOver(body.get(at - 1), from) : null);
                }
            }
        return parts.size() == 1 ? parts.iterator().next() : null;
    }

    /**
     * Keep the long-press menu open (#48): right after the onTouch listener the round menu hands every
     * touch to casts to the menu, a copy of the event into a free local and one call that makes the
     * listener answer true when the extension took the touch, plus two stubs naming the menu's own
     * pick of a button and its close. A menu without that touch shape leaves both stubs as the
     * extension wrote them, no call (the unclaimed call check), and the switch out.
     */
    void longPressStays(Contract c) {
        String hook = c.strings.get(0), menuType = c.strings.get(1), item = "Lcom/pinterest/ui/menu/ContextMenuItemView;";
        String own = BASE + "actions/LongPressDownload;->", onTouch = "(Landroid/view/View;Landroid/view/MotionEvent;)Z";
        String choiceKey = own + "menuChoice(Ljava/lang/Object;II)Ljava/lang/Object;", closeKey = own + "closeMenu(Ljava/lang/Object;Z)V";
        ClassDef menu = clean.classes.get(menuType);
        List<Method> closes = new ArrayList<>(), chooses = new ArrayList<>();
        Method detach = null, intercept = null;
        if (menu != null) for (Method method : menu.getMethods()) {
            List<String> parameters = method.getParameterTypes().stream().map(Object::toString).toList();
            boolean instance = !AccessFlags.STATIC.isSet(method.getAccessFlags()) && AccessFlags.PUBLIC.isSet(method.getAccessFlags())
                    && method.getImplementation() != null;
            if (instance && method.getReturnType().equals("V") && parameters.equals(List.of("Z"))) closes.add(method);
            if (instance && method.getReturnType().equals(item) && parameters.equals(List.of("I", "I"))) chooses.add(method);
            if (method.getName().equals("onDetachedFromWindow") && parameters.isEmpty() && method.getImplementation() != null) detach = method;
            if (method.getName().equals("onInterceptTouchEvent") && parameters.equals(List.of("Landroid/view/MotionEvent;"))
                    && method.getImplementation() != null) intercept = method;
        }
        String closeSig = closes.size() == 1 ? closes.get(0).toString() : null, chooseSig = chooses.size() == 1 ? chooses.get(0).toString() : null;
        boolean closesOnDetach = detach != null && closeSig != null
                && instructions(detach).stream().anyMatch(i -> String.valueOf(reference(i)).equals(closeSig));
        Set<String> listeners = new TreeSet<>();
        if (intercept != null) for (Instruction i : instructions(intercept))
            if (reference(i) instanceof MethodReference call && call.getName().equals("onTouch") && descriptor(call).equals(onTouch))
                listeners.add(call.getDefiningClass());
        ClassDef listener = listeners.size() == 1 ? clean.classes.get(listeners.iterator().next()) : null;
        List<Method> touches = new ArrayList<>();
        if (listener != null) for (Method method : listener.getMethods())
            if (method.getName().equals("onTouch") && descriptor(method).equals(onTouch) && method.getImplementation() != null) touches.add(method);
        Method touch = touches.size() == 1 ? touches.get(0) : null;
        int castAt = -1, menuRegister = -1;
        if (touch != null && closesOnDetach && chooseSig != null) {
            List<Instruction> body = instructions(touch);
            List<Integer> casts = new ArrayList<>();
            for (int at = 0; at < body.size(); at++)
                if (body.get(at).getOpcode() == Opcode.CHECK_CAST && String.valueOf(reference(body.get(at))).equals(menuType)) casts.add(at);
            boolean both = body.stream().anyMatch(i -> String.valueOf(reference(i)).equals(chooseSig))
                    && body.stream().anyMatch(i -> String.valueOf(reference(i)).equals(closeSig));
            if (casts.size() == 1 && both && firstRegister(body.get(casts.get(0))) <= 15 && casts.get(0) + 1 < body.size()) {
                int cast = casts.get(0);
                // Only the cast leads on to the instruction after it, so the call runs for the menu's case alone.
                FeatureFlow into = new FeatureFlow(touch);
                boolean alone = true;
                for (int at = 0; at < into.normal.size(); at++)
                    if (at != cast && (into.normal.get(at).contains(cast + 1) || into.handlers.get(at).contains(cast + 1))) alone = false;
                if (alone) { castAt = cast; menuRegister = firstRegister(body.get(cast)); }
            }
        }
        if (castAt < 0) {
            stub(choiceKey, List.of(Opcode.CONST_4, Opcode.RETURN_OBJECT), Arrays.asList(null, null));
            // stub() looks for a cast in a stub's second instruction, and the extension's close has one instruction.
            Method closing = actual(closeKey);
            if (closing != null && !instructions(closing).stream().map(Instruction::getOpcode).toList().equals(List.of(Opcode.RETURN_VOID)))
                fail(closeKey + " is not the stub the patch writes");
            capability(c.callee, false);
            return;
        }
        Method m = actual(touch);
        List<Integer> sites = calls(m, hook, 1);
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            int at = sites.get(0);
            Instruction copy = at > 0 ? body.get(at - 1) : null;
            int scratch = copy == null ? -1 : firstRegister(copy);
            boolean placed = at == castAt + 2 && at + 5 < body.size() && body.get(castAt).getOpcode() == Opcode.CHECK_CAST
                    && String.valueOf(reference(body.get(castAt))).equals(menuType) && firstRegister(body.get(castAt)) == menuRegister
                    && copy.getOpcode() == Opcode.MOVE_OBJECT_FROM16 && ((TwoRegisterInstruction) copy).getRegisterB() == parameter(m, 1)
                    && scratch != menuRegister && arguments(body.get(at)).equals(List.of(menuRegister, scratch));
            if (!placed) fail(hook + " is not the menu touch's first act after its cast, with the menu and the event, in " + m);
            else {
                Instruction result = body.get(at + 1), branch = body.get(at + 2), constant = body.get(at + 3), done = body.get(at + 4);
                if (result.getOpcode() != Opcode.MOVE_RESULT || firstRegister(result) != scratch || branch.getOpcode() != Opcode.IF_EQZ
                        || firstRegister(branch) != scratch || !(branch instanceof OffsetInstruction)
                        || layout.addresses.get(at + 2) + ((OffsetInstruction) branch).getCodeOffset() != layout.addresses.get(at + 5))
                    fail(hook + " has no false branch to the menu's own touch handling in " + m);
                if (constant.getOpcode() != Opcode.CONST_4 || firstRegister(constant) != scratch
                        || ((NarrowLiteralInstruction) constant).getNarrowLiteral() != 1
                        || done.getOpcode() != Opcode.RETURN || firstRegister(done) != scratch)
                    fail(hook + " does not answer true only when the extension took the touch in " + m);
                remove(m, castAt + 1, castAt + 7);
            }
        }
        Method choice = stub(choiceKey, List.of(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
                Arrays.asList(menuType, chooseSig, null, null));
        if (choice != null) {
            List<Instruction> body = instructions(choice);
            if (!arguments(body.get(1)).equals(List.of(parameter(choice, 0), parameter(choice, 1), parameter(choice, 2)))
                    || firstRegister(body.get(2)) != firstRegister(body.get(3)))
                fail("long-press menu choice stub asks the menu with the wrong registers");
        }
        Method closing = stub(closeKey, List.of(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), Arrays.asList(menuType, closeSig, null));
        if (closing != null && !arguments(instructions(closing).get(1)).equals(List.of(parameter(closing, 0), parameter(closing, 1))))
            fail("long-press menu close stub closes with the wrong registers");
        capability(c.callee, true);
    }

    /**
     * The newer long-press menu accounts in android_longpress_menu_v2 get in place of the round
     * one (#16, #18): one call replacing the option list the dispatcher builds, a pin read and one
     * call ahead of the tap effect's first action that skips them all when it answers true, and
     * three stubs naming the option interface, Pinterest's Download icon and label, and the enum.
     */
    /** The indices of [m]'s parameters whose class extends [event]. */
    List<Integer> eventParameters(Method m, String event) {
        List<Integer> out = new ArrayList<>();
        List<? extends CharSequence> types = m.getParameterTypes();
        for (int p = 0; p < types.size(); p++) {
            ClassDef parameter = clean.classes.get(types.get(p).toString());
            if (parameter != null && event.equals(parameter.getSuperclass())) out.add(p);
        }
        return out;
    }

    boolean longPressCompose(String itemsHook, String clickHook, String event, String model, String pin, String icon, String strings) {
        String own = BASE + "actions/LongPressDownload;->", pair = "Lkotlin/Pair;";
        List<ClassDef> faces = new ArrayList<>();
        for (ClassDef owner : clean.classes.values()) {
            if (owner.getType().startsWith(OWN) || !AccessFlags.INTERFACE.isSet(owner.getAccessFlags())
                    || !AccessFlags.PUBLIC.isSet(owner.getAccessFlags())) continue;
            Set<String> shapes = new TreeSet<>();
            int count = 0;
            for (Method method : owner.getMethods()) {
                count++;
                if (AccessFlags.ABSTRACT.isSet(method.getAccessFlags())) shapes.add(method.getName() + descriptor(method));
            }
            if (count == 2 && shapes.equals(Set.of("iconAndLabel()Lkotlin/Pair;", "getAnalyticsName()Ljava/lang/String;"))) faces.add(owner);
        }
        ClassDef face = uniqueClass(faces, "newer long-press menu option interface");
        List<ClassDef> enums = new ArrayList<>();
        if (face != null) for (ClassDef owner : clean.classes.values()) {
            if (!owner.getInterfaces().contains(face.getType()) || !AccessFlags.ENUM.isSet(owner.getAccessFlags())) continue;
            Set<String> names = new HashSet<>();
            for (Field field : owner.getStaticFields()) if (field.getType().equals(owner.getType())) names.add(field.getName());
            if (names.containsAll(List.of("REPIN", "SEND", "VISUAL_SEARCH"))) enums.add(owner);
        }
        ClassDef kinds = uniqueClass(enums, "newer long-press menu options");
        if (kinds == null) return false;
        String type = kinds.getType();
        String repin = type + "->REPIN:" + type, send = type + "->SEND:" + type, search = type + "->VISUAL_SEARCH:" + type;

        List<Method> dispatchers = new ArrayList<>();
        for (Method method : clean.holding("android_longpress_menu_v2")) {
            // Up to 14.43.0 the event bus handler itself, from 14.44.0 a helper it hands the
            // activity, the event and the fragment to: one parameter is the pin long-press event.
            if (AccessFlags.STATIC.isSet(method.getAccessFlags()) || !method.getReturnType().equals("V")
                    || eventParameters(method, event).size() != 1) continue;
            List<Instruction> body = instructions(method);
            // The event's pin through its getter, or (14.43.0 on, the getter inlined) straight from its field.
            if (body.stream().anyMatch(i -> reference(i) instanceof MethodReference call && call.getDefiningClass().equals(event)
                            && call.getReturnType().equals(model) && call.getParameterTypes().isEmpty()
                            || i.getOpcode() == Opcode.IGET_OBJECT && reference(i) instanceof FieldReference field
                            && field.getDefiningClass().equals(event) && field.getType().equals(model))
                    && body.stream().anyMatch(i -> i.getOpcode() == Opcode.CHECK_CAST && String.valueOf(reference(i)).equals(pin))
                    && body.stream().anyMatch(i -> String.valueOf(reference(i)).startsWith("Landroidx/compose/ui/platform/ComposeView;"))) dispatchers.add(method);
        }
        Method dispatcher = unique(dispatchers, "newer long-press menu dispatcher");
        Method shown = actual(dispatcher);
        List<Integer> sites = calls(shown, itemsHook, 1);
        if (shown != null && sites.size() == 1) {
            List<Instruction> body = instructions(shown);
            int at = sites.get(0);
            // A list past v15 takes a range call, with a copy of the event in the register after the list.
            boolean ranged = at >= 1 && body.get(at).getOpcode() == Opcode.INVOKE_STATIC_RANGE
                    && body.get(at - 1).getOpcode() == Opcode.MOVE_OBJECT_FROM16;
            int listed = ranged ? at - 1 : at;
            Instruction built = listed < 2 ? null : body.get(listed - 1), builder = listed < 2 ? null : body.get(listed - 2);
            Method building = builder == null ? null : clean.methods.get(String.valueOf(reference(builder)));
            // The dispatcher copies its parameters into low registers first; one of those copies is the event's.
            int eventRegister = parameter(shown, eventParameters(shown, event).get(0)), alias = -1, aliases = 0;
            for (int k = 0; k < body.size() && body.get(k).getOpcode() == Opcode.MOVE_OBJECT_FROM16; k++)
                if (((TwoRegisterInstruction) body.get(k)).getRegisterB() == eventRegister) { alias = firstRegister(body.get(k)); aliases++; }
            int list = built == null ? -1 : firstRegister(built);
            boolean handed = ranged
                    ? firstRegister(body.get(at - 1)) == list + 1 && ((TwoRegisterInstruction) body.get(at - 1)).getRegisterB() == alias
                        && arguments(body.get(at)).equals(List.of(list, list + 1))
                    : arguments(body.get(at)).equals(List.of(list, alias));
            // 14.43.0 folded the older view menu into this dispatcher, and it builds a list of its
            // own after the newer menu's ComposeView. The newer menu's is the one built before it.
            int compose = -1;
            for (int k = 0; k < body.size() && compose < 0; k++) if (body.get(k).getOpcode() == Opcode.NEW_INSTANCE
                    && String.valueOf(reference(body.get(k))).equals("Landroidx/compose/ui/platform/ComposeView;")) compose = k;
            final int composeAt = compose;
            if (building == null || instructions(building).stream().noneMatch(i -> i.getOpcode() == Opcode.CHECK_CAST && String.valueOf(reference(i)).equals(type))
                    || composeAt < at || !callSites(body, String.valueOf(reference(builder))).stream().filter(k -> k < composeAt).toList().equals(List.of(listed - 2)))
                fail(itemsHook + " doesn't follow the dispatcher's one option list");
            else if (aliases != 1 || !isMoveResult(built.getOpcode()) || !handed
                    || !isMoveResult(body.get(at + 1).getOpcode()) || firstRegister(body.get(at + 1)) != list)
                fail(itemsHook + " doesn't replace the option list from the list and the event in " + shown);
            remove(shown, listed, at + 2);
        }

        List<Method> effects = new ArrayList<>();
        for (Method method : clean.methods.values()) {
            if (!method.getName().equals("invokeSuspend") || method.getImplementation() == null
                    || !descriptor(method).equals("(Ljava/lang/Object;)Ljava/lang/Object;") || method.getDefiningClass().startsWith(OWN)) continue;
            List<Instruction> body = instructions(method);
            if (body.stream().anyMatch(i -> String.valueOf(reference(i)).equals(repin))
                    && body.stream().anyMatch(i -> reference(i) instanceof FieldReference field && field.getType().equals(pin))) effects.add(method);
        }
        Method effect = unique(effects, "newer long-press menu tap effect");
        Method tap = actual(effect);
        List<Integer> clicks = calls(tap, clickHook, 1);
        if (tap != null && clicks.size() == 1) {
            List<Instruction> body = instructions(tap);
            Layout layout = new Layout(tap.getImplementation());
            int at = clicks.get(0), option = -1, holder = -1;
            String pinHolder = null;
            for (Instruction instruction : body) if (reference(instruction) instanceof FieldReference field && field.getType().equals(pin)) pinHolder = field.getDefiningClass();
            for (int k = 0; k < at - 1; k++) if (body.get(k).getOpcode() == Opcode.IGET_OBJECT && reference(body.get(k)) instanceof FieldReference field) {
                if (field.getType().equals(face.getType())) option = firstRegister(body.get(k));
                if (field.getType().equals(pinHolder)) holder = firstRegister(body.get(k));
            }
            Instruction held = body.get(at - 1), answer = body.get(at + 1), branch = body.get(at + 2), next = body.get(at + 3);
            if (held.getOpcode() != Opcode.IGET_OBJECT || !(reference(held) instanceof FieldReference pinField) || !pinField.getType().equals(pin)
                    || !pinField.getDefiningClass().equals(pinHolder) || ((TwoRegisterInstruction) held).getRegisterB() != holder
                    || !arguments(body.get(at)).equals(List.of(option, firstRegister(held)))) fail(clickHook + " doesn't get the tapped option and its pin in " + tap);
            if (answer.getOpcode() != Opcode.MOVE_RESULT || firstRegister(held) != firstRegister(answer) || branch.getOpcode() != Opcode.IF_NEZ || firstRegister(answer) != firstRegister(branch)
                    || !String.valueOf(reference(next)).equals(repin) || firstRegister(next) != firstRegister(answer)) {
                fail(clickHook + " doesn't borrow only the first action's own register in " + tap);
            } else {
                Instruction target = layout.byAddress.get(layout.addresses.get(at + 2) + ((OffsetInstruction) branch).getCodeOffset());
                if (target == null || target.getOpcode() != Opcode.SGET_OBJECT || !(reference(target) instanceof FieldReference unit)
                        || !unit.getDefiningClass().equals("Lkotlin/Unit;")) fail(clickHook + " doesn't finish on Kotlin Unit in " + tap);
            }
            remove(tap, at - 1, at + 3);
        }

        stub(own + "composeOptionType()Ljava/lang/Class;", List.of(Opcode.CONST_CLASS, Opcode.RETURN_OBJECT), Arrays.asList(face.getType(), null));
        Method label = stub(own + "composeIconAndLabel()Ljava/lang/Object;", List.of(Opcode.NEW_INSTANCE, Opcode.SGET_OBJECT, Opcode.SGET, Opcode.INVOKE_STATIC,
                Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_DIRECT, Opcode.RETURN_OBJECT), Arrays.asList(pair, icon + "->DOWNLOAD:" + icon, strings + "->download:I",
                "Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;", null, pair + "-><init>(Ljava/lang/Object;Ljava/lang/Object;)V", null));
        if (label != null) {
            List<Instruction> body = instructions(label);
            int made = firstRegister(body.get(0)), boxed = firstRegister(body.get(4));
            if (!arguments(body.get(3)).equals(List.of(firstRegister(body.get(2))))
                    || !arguments(body.get(5)).equals(List.of(made, firstRegister(body.get(1)), boxed)) || firstRegister(body.get(6)) != made)
                fail("newer long-press menu label stub pairs the wrong registers");
        }
        Method kind = stub(own + "composeKind(Ljava/lang/Object;)I", List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.SGET_OBJECT, Opcode.IF_EQ, Opcode.SGET_OBJECT,
                Opcode.IF_EQ, Opcode.SGET_OBJECT, Opcode.IF_EQ, Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN,
                Opcode.CONST_4, Opcode.RETURN), Arrays.asList(type, null, repin, null, send, null, search, null, null, null, null, null, null, null, null, null));
        if (kind != null) {
            List<Instruction> body = instructions(kind);
            Layout layout = new Layout(kind.getImplementation());
            // Each branch lands on its own answer: other 0, Save 1, Send 2, Search image 3.
            int[][] branches = {{1, 8}, {3, 10}, {5, 12}, {7, 14}};
            for (int[] pairing : branches) {
                if (layout.addresses.get(pairing[0]) + ((OffsetInstruction) body.get(pairing[0])).getCodeOffset() != layout.addresses.get(pairing[1]))
                    fail("newer long-press menu kind stub sends a branch to the wrong answer");
            }
            for (int answer = 0; answer < 4; answer++) {
                if (((NarrowLiteralInstruction) body.get(8 + answer * 2)).getNarrowLiteral() != answer
                        || firstRegister(body.get(9 + answer * 2)) != firstRegister(body.get(8 + answer * 2)))
                    fail("newer long-press menu kind stub answers the wrong kind");
            }
            if (((TwoRegisterInstruction) body.get(0)).getRegisterB() != parameter(kind, 0))
                fail("newer long-press menu kind stub checks something other than its input");
        }
        return dispatcher != null && effect != null && label != null && kind != null;
    }

    /**
     * A long-press menu button's detached mark and spring driver, found the way the patch finds
     * them on the button's class chain: the one boolean its detach handler writes, and the one
     * non-array object field that the method reading that boolean both reads and writes.
     */
    String[] springReset(String item) {
        List<ClassDef> chain = new ArrayList<>();
        for (ClassDef owner = clean.classes.get(item); owner != null;
                owner = owner.getSuperclass() == null ? null : clean.classes.get(owner.getSuperclass())) chain.add(owner);
        Set<String> types = new HashSet<>();
        List<Method> methods = new ArrayList<>();
        for (ClassDef owner : chain) {
            types.add(owner.getType());
            for (Method method : owner.getMethods())
                if (method.getImplementation() != null && !AccessFlags.STATIC.isSet(method.getAccessFlags())) methods.add(method);
        }
        List<Method> detaches = new ArrayList<>();
        for (Method method : methods) if (method.getName().equals("onDetachedFromWindow") && method.getParameterTypes().isEmpty()
                && method.getReturnType().equals("V")) detaches.add(method);
        if (detaches.size() != 1) return null;
        Set<String> flags = chainFields(detaches.get(0), Opcode.IPUT_BOOLEAN, types);
        if (flags.size() != 1) return null;
        String flag = flags.iterator().next();
        List<Method> starters = new ArrayList<>();
        for (Method method : methods) if (chainFields(method, Opcode.IGET_BOOLEAN, types).contains(flag)) starters.add(method);
        if (starters.size() != 1) return null;
        Set<String> drivers = chainFields(starters.get(0), Opcode.IGET_OBJECT, types);
        drivers.retainAll(chainFields(starters.get(0), Opcode.IPUT_OBJECT, types));
        drivers.removeIf(field -> field.substring(field.lastIndexOf(':') + 1).startsWith("["));
        if (drivers.size() != 1) return null;
        String driver = drivers.iterator().next();
        // Clearing the driver is only safe because the detach handler cancels it, which the
        // patch requires too: a method the handler calls reads it and cancels that value.
        Set<String> calls = new HashSet<>();
        for (Instruction i : instructions(detaches.get(0)))
            if (reference(i) instanceof MethodReference call && types.contains(call.getDefiningClass())
                    && call.getParameterTypes().isEmpty() && call.getReturnType().equals("V")) calls.add(call.getName());
        for (Method method : methods)
            if (calls.contains(method.getName()) && method.getParameterTypes().isEmpty() && cancels(method, driver))
                return new String[]{flag, driver};
        return null;
    }

    /** Whether [m] reads [driver] and then calls a (CancellationException)V method, a Job's cancel, on the value it read. */
    boolean cancels(Method m, String driver) {
        List<Instruction> body = instructions(m);
        for (int at = 0; at < body.size(); at++) {
            if (body.get(at).getOpcode() != Opcode.IGET_OBJECT || !driver.equals(String.valueOf(reference(body.get(at))))) continue;
            int held = firstRegister(body.get(at));
            for (Instruction next : body.subList(at + 1, body.size())) {
                if (reference(next) instanceof MethodReference call && call.getReturnType().equals("V")
                        && descriptor(call).equals("(Ljava/util/concurrent/CancellationException;)V")
                        && arguments(next).size() == 2 && arguments(next).get(0) == held) return true;
                if (!next.getOpcode().canContinue() || next.getOpcode().setsRegister() && firstRegister(next) == held) break;
            }
        }
        return false;
    }

    /** The fields of [types] that [m] touches with [opcode]. */
    Set<String> chainFields(Method m, Opcode opcode, Set<String> types) {
        Set<String> found = new TreeSet<>();
        for (Instruction i : instructions(m))
            if (i.getOpcode() == opcode && reference(i) instanceof FieldReference field && types.contains(field.getDefiningClass()))
                found.add(field.toString());
        return found;
    }

    /** An extension stub the patch filled: these opcodes, naming these references, its input cast first. */
    static final String LONG_PRESS_MENU = "Lcom/pinterest/ui/menu/ContextMenuView;", LONG_PRESS_ITEM = "Lcom/pinterest/ui/menu/ContextMenuItemView;",
            LONG_PRESS_SAVE = "context_save", LONG_PRESS_SEND = "context_share", LONG_PRESS_SEARCH = "context_visual_search",
            LONG_PRESS_CLOSEUP_SEARCH = "context_closeup_visual_search", LONG_PRESS_SEND_APP = "context_share_recent";

    /**
     * The long-press hide switches (#11, #35): buttonKind tells Save, Send, Search image and Send with an app apart by the
     * id a button's builder writes into it, compared with the ids the menu's hover test reads. Found
     * the way the patch finds them. A build without a public hover test keeps the stub's plain
     * "other" answer and the switches stay out.
     */
    void longPressChoices(Contract c) {
        String key = c.strings.get(0);
        ClassDef menu = clean.classes.get(LONG_PRESS_MENU), item = clean.classes.get(LONG_PRESS_ITEM);
        Set<String> idClasses = new TreeSet<>(), fields = new TreeSet<>();
        if (menu != null) for (Method m : menu.getMethods()) {
            List<Instruction> body = instructions(m);
            if (body.stream().noneMatch(i -> readsSearchId(i))) continue;
            for (Instruction i : body) if (reference(i) instanceof FieldReference f) {
                if (readsSearchId(i)) idClasses.add(f.getDefiningClass());
                if (i.getOpcode() == Opcode.IGET && f.getDefiningClass().equals(LONG_PRESS_ITEM) && f.getType().equals("I")) fields.add(f.getName());
            }
        }
        String owner = idClasses.size() == 1 ? idClasses.iterator().next() : null, field = fields.size() == 1 ? fields.iterator().next() : null;
        ClassDef ids = owner == null ? null : clean.classes.get(owner);
        boolean resolved = field != null && ids != null && item != null && AccessFlags.PUBLIC.isSet(item.getAccessFlags())
                && AccessFlags.PUBLIC.isSet(ids.getAccessFlags()) && publicId(ids, LONG_PRESS_SAVE) && publicId(ids, LONG_PRESS_SEND)
                && publicId(ids, LONG_PRESS_SEARCH);
        if (resolved) {
            boolean held = false;
            for (Field f : item.getFields()) held |= f.getName().equals(field) && f.getType().equals("I")
                    && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) && !AccessFlags.STATIC.isSet(f.getAccessFlags());
            resolved = held;
        }
        if (!resolved) {
            Method plain = stub(key, List.of(Opcode.CONST_4, Opcode.RETURN), Arrays.asList(null, null));
            if (plain != null && ((NarrowLiteralInstruction) instructions(plain).get(0)).getNarrowLiteral() != 0)
                fail(key + " answers something other than \"other\" with no hover test to bind it to");
            capability(c.callee, false);
            return;
        }

        // Each id and the kind it answers: Save 1, Send 2, Search image 3 for both search ids, and
        // Send with an app 4 (#35). The answers come after the ids, "other" first.
        List<String> checked = new ArrayList<>(List.of(LONG_PRESS_SAVE, LONG_PRESS_SEND, LONG_PRESS_SEARCH));
        List<Integer> kinds = new ArrayList<>(List.of(1, 2, 3));
        if (publicId(ids, LONG_PRESS_CLOSEUP_SEARCH)) { checked.add(LONG_PRESS_CLOSEUP_SEARCH); kinds.add(3); }
        if (publicId(ids, LONG_PRESS_SEND_APP)) { checked.add(LONG_PRESS_SEND_APP); kinds.add(4); }
        int answers = 5;
        List<Opcode> opcodes = new ArrayList<>(List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET));
        List<String> references = new ArrayList<>(Arrays.asList(LONG_PRESS_ITEM, null, LONG_PRESS_ITEM, LONG_PRESS_ITEM + "->" + field + ":I"));
        for (String id : checked) {
            opcodes.addAll(List.of(Opcode.SGET, Opcode.IF_EQ));
            references.addAll(Arrays.asList(owner + "->" + id + ":I", null));
        }
        for (int kind = 0; kind < answers; kind++) {
            opcodes.addAll(List.of(Opcode.CONST_4, Opcode.RETURN));
            references.addAll(Arrays.asList(null, null));
        }
        Method m = stub(key, opcodes, references);
        if (m != null) {
            List<Instruction> body = instructions(m);
            Layout code = new Layout(m.getImplementation());
            int input = parameter(m, 0), kept = firstRegister(body.get(3)), other = 4 + 2 * checked.size();
            // The button itself is tested, cast and read, and a non-button lands on "other".
            boolean bound = AccessFlags.STATIC.isSet(m.getAccessFlags()) && ((TwoRegisterInstruction) body.get(0)).getRegisterB() == input
                    && firstRegister(body.get(1)) == firstRegister(body.get(0)) && firstRegister(body.get(2)) == input
                    && ((TwoRegisterInstruction) body.get(3)).getRegisterB() == input
                    && code.addresses.get(1) + ((OffsetInstruction) body.get(1)).getCodeOffset() == code.addresses.get(other);
            // Each id is compared with the button's own and jumps to its own kind's answer.
            for (int n = 0; n < checked.size(); n++) {
                int at = 4 + 2 * n, answer = other + 2 * kinds.get(n);
                TwoRegisterInstruction test = (TwoRegisterInstruction) body.get(at + 1);
                bound &= firstRegister(body.get(at)) != kept && test.getRegisterA() == kept && test.getRegisterB() == firstRegister(body.get(at))
                        && code.addresses.get(at + 1) + ((OffsetInstruction) body.get(at + 1)).getCodeOffset() == code.addresses.get(answer);
            }
            for (int kind = 0; kind < answers; kind++) {
                int at = other + 2 * kind;
                bound &= ((NarrowLiteralInstruction) body.get(at)).getNarrowLiteral() == kind && firstRegister(body.get(at + 1)) == firstRegister(body.get(at));
            }
            if (!bound) { fail(key + " doesn't answer Save, Send, Search image and Send with an app from the button's own id"); resolved = false; }
        } else resolved = false;
        capability(c.callee, resolved);
    }

    static boolean readsSearchId(Instruction i) {
        return i.getOpcode() == Opcode.SGET && reference(i) instanceof FieldReference f && f.getName().equals(LONG_PRESS_SEARCH) && f.getType().equals("I");
    }

    static boolean publicId(ClassDef ids, String name) {
        for (Field f : ids.getFields()) if (f.getName().equals(name) && f.getType().equals("I") && AccessFlags.PUBLIC.isSet(f.getAccessFlags())
                && AccessFlags.STATIC.isSet(f.getAccessFlags())) return true;
        return false;
    }
}
