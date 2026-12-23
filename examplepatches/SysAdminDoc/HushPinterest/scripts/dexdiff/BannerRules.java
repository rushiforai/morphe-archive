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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** Toast colors, the Creator Hub, banners, popups, badges, tips and the refresh pill. */
abstract class BannerRules extends GuardRules {
    BannerRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /** The container's method that has a toast model build its view, as the patches pick it. */
    Method toastShow() {
        List<Method> targets = new ArrayList<>();
        ClassDef container = clean.classes.get(TOAST_CONTAINER);
        if (container != null) for (Method m : container.getMethods()) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getReturnType().equals("V") || m.getParameterTypes().size() != 1) continue;
            String model = m.getParameterTypes().get(0).toString();
            if (instructions(m).stream().anyMatch(i -> reference(i) instanceof MethodReference
                    && ((MethodReference) reference(i)).getDefiningClass().equals(model)
                    && descriptor((MethodReference) reference(i)).equals("(" + TOAST_CONTAINER + ")" + TOAST_VIEW))) targets.add(m);
        }
        return uniqueIfAny(targets, "toast container show method");
    }

    /** True when a method of the clean app reads the text shown after a picture or video finishes downloading. */
    boolean downloadTextRead() {
        for (ClassDef owner : clean.classes.values()) for (Method m : owner.getMethods()) for (Instruction i : instructions(m)) {
            if (i.getOpcode() != Opcode.SGET || !(reference(i) instanceof FieldReference)) continue;
            FieldReference f = (FieldReference) reference(i);
            if (f.getType().equals("I") && (f.getName().equals("pin_image_download_success") || f.getName().equals("pin_video_download_success"))) return true;
        }
        return false;
    }

    /**
     * The stub names exactly the concrete toast models that read the camera roll text. The switch
     * stands on those or on a screen reading a finished download's text, which the extension
     * tells at the container. Pinterest's code doesn't change.
     */
    void downloadToasts(Contract c) {
        Method show = toastShow();
        Set<String> expected = new TreeSet<>();
        if (show != null) {
            String model = show.getParameterTypes().get(0).toString();
            for (ClassDef owner : clean.classes.values()) {
                if (AccessFlags.ABSTRACT.isSet(owner.getAccessFlags()) || AccessFlags.INTERFACE.isSet(owner.getAccessFlags())
                        || owner.getType().equals(model)) continue;
                Set<String> seen = new HashSet<>();
                boolean toast = false;
                for (ClassDef cd = clean.classes.get(owner.getSuperclass()); cd != null && seen.add(cd.getType()); cd = clean.classes.get(cd.getSuperclass()))
                    if (cd.getType().equals(model)) { toast = true; break; }
                if (!toast) continue;
                for (Method m : owner.getMethods()) for (Instruction i : instructions(m)) if (reference(i) instanceof FieldReference) {
                    FieldReference f = (FieldReference) reference(i);
                    if (f.getType().equals("I") && f.getName().equals("downloaded_to_camera_roll")) expected.add(owner.getType());
                }
            }
        }
        if (actual(c.strings.get(0)) != null) instanceStub("isDownloadToast", expected, "download toast");
        capability(c.callee, !expected.isEmpty() || downloadTextRead());
    }

    /** The hook takes the toast right after the container's model built it, and nothing else moves. */
    void blackToasts(Contract c) {
        String hook = c.strings.get(0);
        Method m = actual(toastShow());
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = sites.get(0);
            placed = at >= 2 && reference(body.get(at - 2)) instanceof MethodReference
                    && descriptor((MethodReference) reference(body.get(at - 2))).equals("(" + TOAST_CONTAINER + ")" + TOAST_VIEW)
                    && isMoveResult(body.get(at - 1).getOpcode())
                    && arguments(body.get(at)).equals(List.of(firstRegister(body.get(at - 1))));
            if (!placed) fail(hook + " doesn't take the toast the container just built in " + m);
            else remove(m, at, at + 1);
        }
        capability(c.callee, placed);
    }

    static final String CREATOR_HUB_TEXT = "creator_hub_entry_point_button_text", BOARD_SUGGESTIONS_LAYOUT = "pin_cluster_carousel_layout";

    /**
     * Hide Creator Hub and board suggestions (#62): the add(Object) right after the Creator Hub
     * button is built from its label becomes the hook on the same list and button, and the board
     * suggestions card's view (the one class whose constructor reads the card's layout) folds to
     * zero. A build with neither target leaves both out and keeps the rest of Hide header buttons.
     */
    void creatorHub(Contract c) {
        String hook = c.strings.get(0);
        List<Method> builders = new ArrayList<>();
        List<ClassDef> cards = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            boolean card = false;
            for (Method m : cd.getMethods()) {
                List<Instruction> body = instructions(m);
                if (body.stream().anyMatch(i -> readsId(i, CREATOR_HUB_TEXT))) builders.add(m);
                if (m.getName().equals("<init>") && body.stream().anyMatch(i -> readsId(i, BOARD_SUGGESTIONS_LAYOUT))) card = true;
            }
            if (card) cards.add(cd);
        }
        if (builders.isEmpty() || cards.isEmpty()) { capability(c.callee, false); return; }
        Method old = unique(builders, "Creator Hub button builder");
        ClassDef card = uniqueClass(cards, "board suggestions card");
        int at = old == null ? -1 : creatorHubAdd(old);
        if (old != null && at < 0) fail("the Creator Hub button in " + old + " no longer goes straight into a list");
        boolean folds = card != null && canOverride(card.getType(), "setVisibility", "(I)V") && canOverride(card.getType(), "onMeasure", "(II)V");
        if (card != null && !folds) fail("the board suggestions card " + card.getType() + " can't be overridden");
        if (at < 0 || !folds) { capability(c.callee, false); return; }
        Method m = actual(old);
        List<Integer> sites = calls(m, hook, 1);
        boolean swapped = false;
        if (m != null && sites.size() == 1) {
            Instruction was = instructions(old).get(at);
            swapped = sites.get(0) == at && instructions(m).get(at).getOpcode() == Opcode.INVOKE_STATIC
                    && arguments(instructions(m).get(at)).equals(arguments(was));
            if (!swapped) fail(hook + " doesn't take the Creator Hub button's add, on the same list and button, in " + m);
            else edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(at, was);
        }
        view(card.getType(), c.strings.get(1), c.strings.get(2), null);
        capability(c.callee, swapped);
    }

    /** The index of the add(Object) that puts the button built from the Creator Hub label into a list, or -1 when that isn't the shape. */
    static int creatorHubAdd(Method m) {
        List<Instruction> body = instructions(m);
        int text = -1;
        for (int k = 0; k < body.size() && text < 0; k++) if (readsId(body.get(k), CREATOR_HUB_TEXT)) text = k;
        // The label is an sget, which only FeatureCheck's firstRegister reads (DexDiff's answers -1 for it).
        int label = firstRegister(body.get(text)), init = -1;
        for (int k = text + 1; k < body.size() && init < 0; k++)
            if (reference(body.get(k)) instanceof MethodReference r && r.getName().equals("<init>") && arguments(body.get(k)).contains(label)) init = k;
        if (init < 0 || init + 1 >= body.size()) return -1;
        int button = arguments(body.get(init)).get(0);
        Instruction add = body.get(init + 1);
        if ((add.getOpcode() != Opcode.INVOKE_VIRTUAL && add.getOpcode() != Opcode.INVOKE_INTERFACE)
                || !(reference(add) instanceof MethodReference r) || !r.getName().equals("add")
                || !Set.of("Ljava/util/ArrayList;", "Ljava/util/List;", "Ljava/util/Collection;").contains(r.getDefiningClass())
                || !descriptor(r).equals("(Ljava/lang/Object;)Z") || arguments(add).size() != 2 || arguments(add).get(1) != button) return -1;
        if (init + 2 < body.size() && isMoveResult(body.get(init + 2).getOpcode())) return -1;
        return init + 1;
    }

    /** The index of the add(Object) that puts the cell built at [built] into a list, or -1 when that isn't the shape. */
    static int suggestedAdd(Method m, int built, String model) {
        List<Instruction> body = instructions(m);
        int cell = firstRegister(body.get(built)), init = -1;
        for (int k = built + 1; k < body.size() && init < 0; k++)
            if (reference(body.get(k)) instanceof MethodReference r && r.getDefiningClass().equals(model) && r.getName().equals("<init>")) init = k;
        if (init < 0 || init + 1 >= body.size() || Dex.firstRegister(body.get(init)) != cell) return -1;
        Instruction add = body.get(init + 1);
        if ((add.getOpcode() != Opcode.INVOKE_VIRTUAL && add.getOpcode() != Opcode.INVOKE_INTERFACE)
                || !(reference(add) instanceof MethodReference r) || !r.getName().equals("add")
                || !descriptor(r).equals("(Ljava/lang/Object;)Z") || arguments(add).size() != 2 || arguments(add).get(1) != cell) return -1;
        if (init + 2 < body.size() && isMoveResult(body.get(init + 2).getOpcode())) return -1;
        return init + 1;
    }

    static final String MAIN_ACTIVITY = "Lcom/pinterest/activityLibrary/activity/task/activity/MainActivity;";

    /**
     * Hide offline banner (#48): the main activity's one (Z)V connection handler, the one that
     * calls two or more ()V methods on its offline bar (the activity field whose class is a
     * FrameLayout built from the activity and a view), asks first with whether you're online and
     * returns when the answer is yes, ahead of everything Pinterest's handler does.
     */
    void offlineBanner(Contract c) {
        ClassDef activity = clean.classes.get(MAIN_ACTIVITY);
        if (activity == null) { capability(c.callee, false); return; }
        Set<String> bars = new HashSet<>();
        for (Field f : activity.getFields()) {
            ClassDef type = clean.classes.get(f.getType());
            if (type == null || !"Landroid/widget/FrameLayout;".equals(type.getSuperclass())) continue;
            for (Method m : type.getMethods()) if (m.getName().equals("<init>")
                    && descriptor(m).equals("(" + MAIN_ACTIVITY + "Landroid/view/View;)V")) bars.add(type.getType());
        }
        if (bars.size() != 1) { capability(c.callee, false); return; }
        String bar = bars.iterator().next();
        List<Method> handlers = new ArrayList<>();
        for (Method m : activity.getMethods()) if (m.getImplementation() != null && descriptor(m).equals("(Z)V")
                && instructions(m).stream().filter(i -> reference(i) instanceof MethodReference r && r.getDefiningClass().equals(bar)
                && descriptor(r).equals("()V")).count() >= 2) handlers.add(m);
        if (handlers.size() != 1 || handlers.get(0).getImplementation().getRegisterCount() - 2 < 1) { capability(c.callee, false); return; }
        Method m = actual(handlers.get(0));
        guard(m, c.strings.get(0), 0, m == null ? List.of() : List.of(parameter(m, 0)), 0, false, false);
        capability(c.callee, m != null);
    }

    static final String REFRESH_PROMPT_STUB = "stub_refresh_prompt";

    /**
     * Hide the refresh pill (#48): Home's one onEventMainThread that reads the pill's stub hands
     * its event to the presenter (a (Object)V call) before it reads the stub, and the hook asks
     * right after that call, returning before the pill or its timer when the answer is yes. The
     * answer borrows a register nothing reads after the hook.
     */
    void refreshPill(Contract c) {
        List<Method> handlers = clean.methods.values().stream().filter(m -> !m.getDefiningClass().startsWith(OWN)
                && m.getName().equals("onEventMainThread") && m.getImplementation() != null
                && instructions(m).stream().anyMatch(i -> readsId(i, REFRESH_PROMPT_STUB))).toList();
        if (handlers.size() != 1) { capability(c.callee, false); return; }
        Method original = handlers.get(0);
        List<Instruction> was = instructions(original);
        int taken = -1;
        for (int k = 0; k < was.size() && taken < 0; k++) if (was.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL
                && reference(was.get(k)) instanceof MethodReference r && descriptor(r).equals("(Ljava/lang/Object;)V")) taken = k;
        final int from = taken + 1;
        if (taken < 0 || was.subList(from, was.size()).stream().noneMatch(i -> readsId(i, REFRESH_PROMPT_STUB))) {
            capability(c.callee, false); return;
        }
        Method m = actual(original);
        List<Integer> sites = calls(m, c.strings.get(0), 1);
        if (m != null && sites.size() == 1) {
            int answer = from + 1 < instructions(m).size() ? firstRegister(instructions(m).get(from + 1)) : -1;
            if (answer < 0 || !unread(new FeatureFlow(original), was, from, answer))
                fail(c.strings.get(0) + " borrows a register Home's pill handler still reads in " + m);
        }
        guard(m, c.strings.get(0), from, List.of(), 0, false, false);
        capability(c.callee, m != null && sites.size() == 1);
    }

    /**
     * Hide pop-up banners: the education container's one show method, the one that wires the
     * banner's four click listeners, loads the container, reads the banner field and hands it to
     * the hook right in front of its only return, which nothing else reaches. Through 14.45.0 it
     * was static and took the container first; 14.46.0 made it an instance method, so the
     * container comes from this.
     */
    void popupBanners(Contract c) {
        String hook = c.strings.get(0);
        ClassDef container = clean.classes.get(EDUCATION_CONTAINER);
        if (container == null) { capability(c.callee, false); return; }
        List<Field> fields = new ArrayList<>();
        for (Field f : container.getFields()) if (f.getType().equals(BANNER_OVERLAY)) fields.add(f);
        List<Method> shows = new ArrayList<>();
        for (Method m : container.getMethods()) if (m.getImplementation() != null && m.getReturnType().equals("V")
                && (!AccessFlags.STATIC.isSet(m.getAccessFlags())
                    || !m.getParameterTypes().isEmpty() && m.getParameterTypes().get(0).toString().equals(EDUCATION_CONTAINER))
                && instructions(m).stream().anyMatch(i -> reference(i) instanceof MethodReference r && r.getDefiningClass().equals(BANNER_OVERLAY)
                && r.getReturnType().equals("V") && r.getParameterTypes().size() == 4
                && r.getParameterTypes().stream().allMatch(p -> p.toString().equals("Landroid/view/View$OnClickListener;")))) shows.add(m);
        if (fields.size() != 1 || shows.size() != 1) { capability(c.callee, false); return; }
        String banner = EDUCATION_CONTAINER + "->" + fields.get(0).getName() + ":" + BANNER_OVERLAY;
        Method m = actual(shows.get(0));
        List<Integer> sites = calls(m, hook, 1);
        boolean handed = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = sites.get(0);
            int view = at >= 2 ? firstRegister(body.get(at - 2)) : -1;
            handed = at >= 2 && at + 1 < body.size()
                    && body.get(at - 2).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                    && ((TwoRegisterInstruction) body.get(at - 2)).getRegisterB() == parameter(m, AccessFlags.STATIC.isSet(m.getAccessFlags()) ? 0 : -1)
                    && body.get(at - 1).getOpcode() == Opcode.IGET_OBJECT && firstRegister(body.get(at - 1)) == view
                    && ((TwoRegisterInstruction) body.get(at - 1)).getRegisterB() == view
                    && String.valueOf(reference(body.get(at - 1))).equals(banner)
                    && arguments(body.get(at)).equals(List.of(view))
                    && body.get(at + 1).getOpcode() == Opcode.RETURN_VOID
                    && body.stream().filter(i -> i.getOpcode() == Opcode.RETURN_VOID).count() == 1
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at, at - 1) && onlyFrom(m, at - 1, at - 2);
            if (!handed) fail(hook + " doesn't take the banner " + m + " shows, from its container, right in front of its only return");
            else remove(m, at - 2, at + 1);
        }
        capability(c.callee, handed);
    }

    /**
     * Hide Notifications dot (#48): GestaltIndicator's one state update, an instance method that
     * takes two of the same state and calls setVisibility(I), reads its state through its getter,
     * that state's visibility through the field and getVisibility() the update reads itself, and
     * hands this and that int to the hook right in front of its only return, which nothing else
     * reaches. The scratch is a local, never this.
     */
    void navBadge(Contract c) {
        String hook = c.strings.get(0);
        ClassDef indicator = clean.classes.get(GESTALT_INDICATOR);
        if (indicator == null) { capability(c.callee, false); return; }
        List<Method> updates = new ArrayList<>();
        for (Method m : indicator.getMethods()) if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getImplementation() != null
                && m.getReturnType().equals("V") && m.getParameterTypes().size() == 2
                && m.getParameterTypes().get(0).toString().equals(m.getParameterTypes().get(1).toString())
                && m.getParameterTypes().get(0).toString().startsWith("L")
                && instructions(m).stream().anyMatch(i -> reference(i) instanceof MethodReference r
                && r.getName().equals("setVisibility") && descriptor(r).equals("(I)V"))) updates.add(m);
        if (updates.size() != 1) { capability(c.callee, false); return; }
        Method update = updates.get(0);
        String state = update.getParameterTypes().get(0).toString();
        List<Method> getters = new ArrayList<>();
        for (Method m : indicator.getMethods()) if (!AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getParameterTypes().isEmpty() && m.getReturnType().equals(state)) getters.add(m);
        Set<List<String>> reads = new HashSet<>();
        List<Instruction> was = instructions(update);
        for (int k = 1; k < was.size(); k++) if (was.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL
                && reference(was.get(k)) instanceof MethodReference r && r.getName().equals("getVisibility") && descriptor(r).equals("()I")
                && was.get(k - 1).getOpcode() == Opcode.IGET_OBJECT && reference(was.get(k - 1)) instanceof FieldReference f
                && f.getDefiningClass().equals(state) && f.getType().equals(r.getDefiningClass())) reads.add(List.of(f.toString(), r.toString()));
        if (getters.size() != 1 || reads.size() != 1 || was.stream().filter(i -> i.getOpcode() == Opcode.RETURN_VOID).count() != 1) {
            capability(c.callee, false); return;
        }
        List<String> read = reads.iterator().next();
        Method m = actual(update);
        List<Integer> sites = calls(m, hook, 1);
        boolean handed = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = sites.get(0), start = at - 5, self = parameter(m, -1);
            int scratch = start >= 0 ? firstRegister(body.get(start + 1)) : -1;
            handed = start >= 0 && at + 1 < body.size() && scratch != self && scratch < parameter(m, -1)
                    && body.get(start).getOpcode() == Opcode.INVOKE_VIRTUAL
                    && String.valueOf(reference(body.get(start))).equals(getters.get(0).toString())
                    && arguments(body.get(start)).equals(List.of(self))
                    && body.get(start + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                    && body.get(start + 2).getOpcode() == Opcode.IGET_OBJECT && firstRegister(body.get(start + 2)) == scratch
                    && ((TwoRegisterInstruction) body.get(start + 2)).getRegisterB() == scratch
                    && String.valueOf(reference(body.get(start + 2))).equals(read.get(0))
                    && body.get(start + 3).getOpcode() == Opcode.INVOKE_VIRTUAL
                    && String.valueOf(reference(body.get(start + 3))).equals(read.get(1))
                    && arguments(body.get(start + 3)).equals(List.of(scratch))
                    && body.get(start + 4).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(start + 4)) == scratch
                    && arguments(body.get(at)).equals(List.of(self, scratch))
                    && body.get(at + 1).getOpcode() == Opcode.RETURN_VOID
                    && body.stream().filter(i -> i.getOpcode() == Opcode.RETURN_VOID).count() == 1
                    && onlyFrom(m, at + 1, at);
            for (int k = start + 1; handed && k <= at; k++) handed = onlyFrom(m, k, k - 1);
            if (!handed) fail(hook + " doesn't take the indicator and the visibility its state asks for right in front of the only return of " + m);
            else remove(m, start, at + 1);
        }
        capability(c.callee, handed);
    }

    /**
     * Hide tips and tooltips (#48). The code that shows an experience is the one host method that
     * calls inflateEducationContainer() and takes a String, the model and the spot first; it
     * compares two int fields of the model with two enums, one of which names TOOLTIP, GUIDE and
     * NUX. The store's lookup and take are the only methods from the spot to the model whose one
     * HashMap call is get, or remove. Each of those hands what it returns to the first hook and
     * casts the answer back, right in front of its only return; the code that shows one asks the
     * second hook first, about the model, and returns null on a yes. The two name stubs read the
     * model's fields through the enums' findByValue. Hide Save button hint rides the same hooks, so
     * its flag is expected only when the experience enum names ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP.
     */
    void tips(Contract c) {
        String kept = c.strings.get(0), decline = c.strings.get(1);
        List<Method> routers = new ArrayList<>();
        for (Method m : clean.methods.values()) if (!m.getDefiningClass().startsWith(OWN) && m.getImplementation() != null
                && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().startsWith("L")
                && m.getParameterTypes().size() >= 3 && m.getParameterTypes().get(0).toString().equals("Ljava/lang/String;")
                && instructions(m).stream().anyMatch(i -> reference(i) instanceof MethodReference r
                && r.getName().equals("inflateEducationContainer") && descriptor(r).equals("()V"))) routers.add(m);
        if (routers.size() != 1) { capability(c.callee, false); return; }
        Method router = routers.get(0);
        String model = router.getParameterTypes().get(1).toString(), placement = router.getParameterTypes().get(2).toString();
        Set<List<String>> reads = new HashSet<>();
        List<Instruction> was = instructions(router);
        for (int k = 0; k + 1 < was.size(); k++) if (was.get(k).getOpcode() == Opcode.IGET && reference(was.get(k)) instanceof FieldReference f
                && f.getDefiningClass().equals(model) && f.getType().equals("I") && was.get(k + 1).getOpcode() == Opcode.SGET_OBJECT
                && reference(was.get(k + 1)) instanceof FieldReference e && e.getType().equals(e.getDefiningClass()))
            reads.add(List.of(f.toString(), e.getType()));
        List<List<String>> shown = new ArrayList<>(), named = new ArrayList<>();
        for (List<String> read : reads) {
            ClassDef type = clean.classes.get(read.get(1));
            Set<String> names = new HashSet<>();
            if (type != null) for (Field f : type.getFields()) names.add(f.getName());
            (names.containsAll(List.of("TOOLTIP", "GUIDE", "NUX")) ? shown : named).add(read);
        }
        List<Method> getters = new ArrayList<>(), removers = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags())
                    || !m.getReturnType().equals(model) || m.getParameterTypes().size() != 1
                    || !m.getParameterTypes().get(0).toString().equals(placement)) continue;
            List<String> maps = instructions(m).stream().filter(i -> reference(i) instanceof MethodReference r
                    && r.getDefiningClass().equals("Ljava/util/HashMap;")).map(i -> ((MethodReference) reference(i)).getName()).toList();
            if (maps.equals(List.of("get"))) getters.add(m);
            if (maps.equals(List.of("remove"))) removers.add(m);
        }
        if (reads.size() != 2 || shown.size() != 1 || named.size() != 1 || getters.size() != 1 || removers.size() != 1) {
            capability(c.callee, false); return;
        }
        boolean ok = true;
        for (Method store : List.of(getters.get(0), removers.get(0))) {
            Method m = actual(store);
            List<Integer> sites = calls(m, kept, 1);
            if (m == null || sites.size() != 1) { ok = false; continue; }
            List<Instruction> body = instructions(m);
            int at = sites.get(0), answer = arguments(body.get(at)).size() == 1 ? arguments(body.get(at)).get(0) : -1;
            boolean handed = at + 3 < body.size() && answer >= 0
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == answer
                    && body.get(at + 2).getOpcode() == Opcode.CHECK_CAST && firstRegister(body.get(at + 2)) == answer
                    && String.valueOf(reference(body.get(at + 2))).equals(model)
                    && body.get(at + 3).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(at + 3)) == answer
                    && body.stream().filter(i -> i.getOpcode() == Opcode.RETURN_OBJECT).count() == 1
                    && m.getImplementation().getTryBlocks().isEmpty()
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1) && onlyFrom(m, at + 3, at + 2);
            if (!handed) { fail(kept + " doesn't take what " + m + " returns, right in front of its only return"); ok = false; }
            else remove(m, at, at + 3);
        }
        Method m = actual(router);
        List<Integer> sites = calls(m, decline, 1);
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            int answer = body.size() > 4 ? firstRegister(body.get(1)) : -1;
            boolean asked = sites.get(0) == 0 && body.size() > 5 && arguments(body.get(0)).equals(List.of(parameter(m, 1)))
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT && body.get(2).getOpcode() == Opcode.IF_EQZ
                    && firstRegister(body.get(2)) == answer
                    && layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() == layout.addresses.get(5)
                    && body.get(3).getOpcode() == Opcode.CONST_4 && ((NarrowLiteralInstruction) body.get(3)).getNarrowLiteral() == 0
                    && body.get(4).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(4)) == firstRegister(body.get(3));
            if (!asked) { fail(decline + " doesn't turn the model down first thing in " + m); ok = false; }
            else remove(m, 0, 5);
        } else ok = false;
        String names = BASE + "ui/EducationTips;->";
        for (List<String> read : List.of(named.get(0), shown.get(0))) {
            String enumType = read.get(1);
            Method stub = stub(names + (read == named.get(0) ? "experienceName" : "displayName") + "(Ljava/lang/Object;)Ljava/lang/String;",
                    List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT,
                            Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT),
                    Arrays.asList(model, null, model, read.get(0), enumType + "->findByValue(I)" + enumType, null, null,
                            "Ljava/lang/Enum;->name()Ljava/lang/String;", null, null, null, null));
            if (stub == null) ok = false;
        }
        boolean hint = false;
        ClassDef experiences = clean.classes.get(named.get(0).get(1));
        if (experiences != null) for (Field f : experiences.getFields())
            if (f.getName().equals("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP")) hint = true;
        for (String cap : c.callee.split(",")) capability(cap, ok && (hint || !cap.equals("saveButtonHint")));
    }
}
