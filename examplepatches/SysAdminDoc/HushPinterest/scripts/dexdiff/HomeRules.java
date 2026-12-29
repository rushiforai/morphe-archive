package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** The home tabs, search landing, navigation, paging between pins and the way back from a history pin. */
abstract class HomeRules extends BannerRules {
    HomeRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /** Every TabLayout asks for its height first, handing over itself and both measure specs. */
    void homeTabs(Contract c) {
        String hook = c.strings.get(0);
        Method stock = clean.methods.get("Lcom/google/android/material/tabs/TabLayout;->onMeasure(II)V");
        if (stock == null) { fail("TabLayout has no onMeasure to take " + hook); capability(c.callee, false); return; }
        Method m = actual(stock);
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            placed = sites.get(0) == 0 && body.get(0).getOpcode() == Opcode.INVOKE_STATIC_RANGE
                    && arguments(body.get(0)).equals(List.of(parameter(m, -1), parameter(m, 0), parameter(m, 1)))
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(1)) == parameter(m, 1);
            if (!placed) fail(hook + " doesn't replace the height spec first thing in " + m);
            else remove(m, 0, 2);
        }
        capability(c.callee, placed);
    }

    /** The feature Pinterest asks about before it puts names under the bottom bar's icons; enum names survive. */
    static final String BAR_NAMES_FEATURE = "NAV_BAR_LABEL";

    /**
     * Hide bottom bar names (#67): every place Pinterest loads the bar names feature, hands only
     * it to a boolean check and moves the answer into a register then hands that answer to the
     * hook right after, taking the hook's answer back into the same register, with nothing
     * landing inside the hand-over. A build that never asks leaves the switch out.
     */
    void barNames(Contract c) {
        String hook = c.strings.get(0);
        List<Method> askers = new ArrayList<>();
        List<List<Integer>> asks = new ArrayList<>();
        for (Method stock : clean.methods.values()) {
            if (stock.getDefiningClass().startsWith(OWN) || stock.getImplementation() == null) continue;
            List<Instruction> body = instructions(stock);
            List<Integer> found = new ArrayList<>();
            for (int k = 0; k + 2 < body.size(); k++) {
                if (body.get(k).getOpcode() != Opcode.SGET_OBJECT || !(reference(body.get(k)) instanceof FieldReference f)
                        || !f.getName().equals(BAR_NAMES_FEATURE) || !f.getType().equals(f.getDefiningClass())) continue;
                if (!(reference(body.get(k + 1)) instanceof MethodReference check) || !check.getReturnType().equals("Z")
                        || check.getParameterTypes().size() != 1 || !check.getParameterTypes().get(0).toString().equals(f.getType())) continue;
                List<Integer> passed = arguments(body.get(k + 1));
                if (passed.size() == 2 && passed.get(1) == firstRegister(body.get(k))
                        && body.get(k + 2).getOpcode() == Opcode.MOVE_RESULT) found.add(k + 2);
            }
            if (!found.isEmpty()) { askers.add(stock); asks.add(found); }
        }
        if (askers.isEmpty()) { capability(c.callee, false); return; }
        boolean placed = true;
        for (int n = 0; n < askers.size(); n++) {
            Method stock = askers.get(n);
            List<Instruction> was = instructions(stock);
            Method m = actual(stock);
            List<Integer> sites = calls(m, hook, asks.get(n).size());
            if (m == null || sites.size() != asks.get(n).size()) { placed = false; continue; }
            List<Instruction> body = instructions(m);
            boolean asked = true;
            for (int s = 0; s < sites.size() && asked; s++) {
                int at = sites.get(s);
                int answer = firstRegister(was.get(asks.get(n).get(s)));
                asked = at > 0 && at + 1 < body.size() && body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT
                        && firstRegister(body.get(at - 1)) == answer
                        && body.get(at).getOpcode() == Opcode.INVOKE_STATIC_RANGE && arguments(body.get(at)).equals(List.of(answer))
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == answer
                        && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 1, at);
            }
            if (!asked) { fail(hook + " doesn't take each bar names answer right after Pinterest moves it in " + m); placed = false; }
            else for (int at : sites) remove(m, at, at + 2);
        }
        capability(c.callee, placed);
    }

    /**
     * Opening tab: the main screen's one pending tab reader, an instance (Intent)V method naming
     * the pending tab extra and the extra that keeps it, hands this and the intent to the hook
     * before anything else runs.
     */
    void landingTab(Contract c) {
        String hook = c.strings.get(0);
        List<Method> readers = new ArrayList<>();
        for (Method m : clean.holding("com.pinterest.EXTRA_PENDING_TAB")) if (!AccessFlags.STATIC.isSet(m.getAccessFlags())
                && descriptor(m).equals("(Landroid/content/Intent;)V")
                && clean.texts.get(m.toString()).contains("com.pinterest.EXTRA_DO_NOT_RESET_PENDING_TAB")) readers.add(m);
        if (readers.size() != 1) { capability(c.callee, false); return; }
        Method m = actual(readers.get(0));
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            Instruction first = instructions(m).get(0);
            placed = sites.get(0) == 0 && first.getOpcode() == Opcode.INVOKE_STATIC_RANGE
                    && arguments(first).equals(List.of(parameter(m, -1), parameter(m, 0)));
            if (!placed) fail(hook + " doesn't take the screen and its intent first thing in " + m);
            else remove(m, 0, 1);
        }
        capability(c.callee, placed);
    }

    /** The one fragment reading the landing list's id gets its root view before anything else runs. */
    static final String ONE_BAR_MODULES = "one_bar_modules";

    /**
     * Hide suggested searches (#48): every reader of the row under the search bar calls one
     * static (X)ArrayList parser right after naming its key. The hook takes each module right
     * after the parser casts it, and a yes goes back to the loop's hasNext. The answer borrows a
     * register nothing reads after the hook.
     */
    void searchSuggestions(Contract c) {
        String hook = c.strings.get(0);
        Set<String> parsers = new HashSet<>();
        for (Method reader : clean.methods.values()) {
            if (reader.getDefiningClass().startsWith(OWN) || reader.getImplementation() == null
                    || !clean.texts.getOrDefault(reader.toString(), Set.of()).contains(ONE_BAR_MODULES)) continue;
            List<Instruction> body = instructions(reader);
            for (int k = 0; k < body.size(); k++) {
                if (!(reference(body.get(k)) instanceof StringReference s) || !s.getString().equals(ONE_BAR_MODULES)) continue;
                for (int j = k + 1; j < body.size(); j++) {
                    Instruction i = body.get(j);
                    if ((i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE)
                            && reference(i) instanceof MethodReference r && r.getReturnType().equals("Ljava/util/ArrayList;")
                            && r.getParameterTypes().size() == 1) { parsers.add(r.toString()); break; }
                }
            }
        }
        Method original = parsers.size() == 1 ? clean.methods.get(parsers.iterator().next()) : null;
        if (original == null || original.getImplementation() == null) { capability(c.callee, false); return; }
        List<Instruction> was = instructions(original);
        int next = -1, hasNext = -1, nexts = 0, hasNexts = 0;
        for (int k = 0; k < was.size(); k++) {
            if (was.get(k).getOpcode() != Opcode.INVOKE_INTERFACE) continue;
            String called = String.valueOf(reference(was.get(k)));
            if (called.equals("Ljava/util/Iterator;->next()Ljava/lang/Object;")) { next = k; nexts++; }
            if (called.equals("Ljava/util/Iterator;->hasNext()Z")) { hasNext = k; hasNexts++; }
        }
        boolean shaped = nexts == 1 && hasNexts == 1 && hasNext < next && next + 2 < was.size()
                && was.get(next + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && was.get(next + 2).getOpcode() == Opcode.CHECK_CAST
                && firstRegister(was.get(next + 1)) == firstRegister(was.get(next + 2));
        if (!shaped) { capability(c.callee, false); return; }
        int module = firstRegister(was.get(next + 1)), at = next + 3;
        Method m = actual(original);
        List<Integer> sites = calls(m, hook, 1);
        boolean hooked = m != null && sites.size() == 1;
        if (hooked) {
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            int answer = at + 2 < body.size() ? firstRegister(body.get(at + 1)) : -1;
            hooked = sites.get(0) == at && arguments(body.get(at)).equals(List.of(module)) && answer >= 0
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 2).getOpcode() == Opcode.IF_NEZ
                    && firstRegister(body.get(at + 2)) == answer
                    && layout.addresses.get(at + 2) + ((OffsetInstruction) body.get(at + 2)).getCodeOffset() == layout.addresses.get(hasNext)
                    && unread(new FeatureFlow(original), was, at, answer);
            if (hooked) remove(m, at, at + 3);
            else fail(hook + " doesn't take each module right after the row parser casts it in " + m);
        }
        capability(c.callee, hooked);
    }

    static final String EXPERIMENT_ACTIVATED = "_activated";

    /**
     * Swipe down to close pins, Full-size profile photos, Best video quality (#48) and Transparent
     * gesture bar (#56): Pinterest's one experiment
     * group lookup, the only method naming "_activated", asks the extension first with the
     * experiment's name. A group it answers is returned; null runs the lookup as it was.
     */
    void experimentGroup(Contract c) {
        String hook = c.strings.get(0);
        List<Method> lookups = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            if (clean.texts.getOrDefault(m.toString(), Set.of()).contains(EXPERIMENT_ACTIVATED)) lookups.add(m);
        }
        Method original = lookups.size() == 1 ? lookups.get(0) : null;
        // (String, mode, Z)String through 14.45.0; 14.46.0 dropped the flag, (String, mode)String.
        int arity = original == null ? 0 : original.getParameterTypes().size();
        if (original == null || AccessFlags.STATIC.isSet(original.getAccessFlags()) || !original.getReturnType().equals("Ljava/lang/String;")
                || arity < 2 || arity > 3 || !original.getParameterTypes().get(0).toString().equals("Ljava/lang/String;")
                || arity == 3 && !original.getParameterTypes().get(2).toString().equals("Z")) { capability(c.callee, false); return; }
        Method m = actual(original);
        List<Integer> sites = calls(m, hook, 1);
        boolean hooked = m != null && sites.size() == 1;
        if (hooked) {
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            int answer = body.size() > 4 ? firstRegister(body.get(1)) : -1;
            hooked = sites.get(0) == 0 && arguments(body.get(0)).equals(List.of(parameter(m, 0))) && answer >= 0
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                    && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == answer
                    && layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() == layout.addresses.get(4)
                    && body.get(3).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(3)) == answer;
            if (hooked) remove(m, 0, 4);
            else fail(hook + " doesn't answer first in the experiment group lookup " + m);
        }
        capability(c.callee, hooked);
    }

    /**
     * Arrows on pin pages (#48): every screen class the pin pager location's constructor names
     * hands its view to the hook first thing in its own onViewCreated. A location that names no
     * screen, or a screen without exactly one onViewCreated of its own, leaves the switch out.
     */
    void pinPageArrows(Contract c) {
        String hook = c.strings.get(0);
        List<Method> created = pinScreens(c.strings.get(1));
        if (created == null) { capability(c.callee, false); return; }
        for (Method original : created) {
            Method m = actual(original);
            if (m != null) prefix(m, hook, List.of(parameter(m, 0)), false);
        }
        capability(c.callee, true);
    }

    /**
     * The clean onViewCreated of every screen class the pin pager [location]'s constructor names,
     * where the arrows' hook goes, or null when it names none or a screen hasn't exactly one.
     */
    List<Method> pinScreens(String location) {
        ClassDef owner = clean.classes.get(location);
        Set<String> screens = new TreeSet<>();
        if (owner != null) for (Method m : owner.getMethods()) if (m.getName().equals("<init>"))
            for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.CONST_CLASS) screens.add(String.valueOf(reference(i)));
        List<Method> created = new ArrayList<>();
        for (String screen : screens) {
            ClassDef holder = clean.classes.get(screen);
            List<Method> found = new ArrayList<>();
            if (holder != null) for (Method m : holder.getMethods())
                if (m.getName().equals("onViewCreated") && descriptor(m).equals("(Landroid/view/View;Landroid/os/Bundle;)V")
                        && m.getImplementation() != null && !AccessFlags.STATIC.isSet(m.getAccessFlags())) found.add(m);
            if (found.size() != 1) return null;
            created.add(found.get(0));
        }
        return screens.isEmpty() ? null : created;
    }

    /**
     * Volume buttons change pins (#48): the onKeyDown and onKeyUp the main activity runs, each the
     * nearest with a body at or above it, ask their hook first with this, the key code and the
     * event, keep its answer as the key code, go on to their own first instruction for an answer
     * of zero or more, and return true otherwise. A main activity with neither leaves the switch out.
     */
    void volumeKeys(Contract c) {
        List<Method> stock = new ArrayList<>();
        for (String name : List.of("onKeyDown", "onKeyUp")) {
            Method found = null;
            for (ClassDef cd = clean.classes.get(c.strings.get(2)); cd != null && found == null; cd = clean.classes.get(cd.getSuperclass()))
                for (Method m : cd.getMethods())
                    if (m.getName().equals(name) && descriptor(m).equals("(ILandroid/view/KeyEvent;)Z")
                            && !AccessFlags.STATIC.isSet(m.getAccessFlags())) found = m;
            if (found == null || found.getImplementation() == null) { capability(c.callee, false); return; }
            stock.add(found);
        }
        for (int k = 0; k < stock.size(); k++) {
            String hook = c.strings.get(k);
            Method m = actual(stock.get(k));
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) continue;
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            int self = parameter(m, -1), code = parameter(m, 0);
            boolean placed = sites.get(0) == 0 && body.size() > 5
                    && arguments(body.get(0)).equals(List.of(self, code, parameter(m, 1)))
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(1)) == code
                    && body.get(2).getOpcode() == Opcode.IF_GEZ && firstRegister(body.get(2)) == code
                    && layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() == layout.addresses.get(5)
                    && body.get(3) instanceof WideLiteralInstruction && ((WideLiteralInstruction) body.get(3)).getWideLiteral() == 1
                    && firstRegister(body.get(3)) == code
                    && body.get(4).getOpcode() == Opcode.RETURN && firstRegister(body.get(4)) == code;
            if (placed) remove(m, 0, 5);
            else fail(hook + " doesn't ask first and go on to the original key handling in " + m);
        }
        capability(c.callee, true);
    }

    /** What the library pager's offscreen page limit setter logs for a limit below one. */
    static final String OFFSCREEN_LIMIT_LOG = "Requested offscreen page limit ";

    /**
     * Load pins ahead (#67): the library pager's offscreen page limit setter, its one instance
     * (I)V that logs a limit below one, asks its hook first with this and the limit, and keeps
     * the answer as the limit. A pager without that setter, or a pin pager location the arrows'
     * hook can't use, leaves the switch out, since the hook knows a pin page by the arrows.
     */
    void loadAhead(Contract c) {
        String hook = c.strings.get(0);
        ClassDef pager = clean.classes.get(c.strings.get(1));
        List<Method> setters = new ArrayList<>();
        if (pager != null) for (Method m : pager.getMethods()) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null || !descriptor(m).equals("(I)V")) continue;
            for (Instruction i : instructions(m))
                if (reference(i) instanceof StringReference s && s.getString().equals(OFFSCREEN_LIMIT_LOG)) { setters.add(m); break; }
        }
        if (setters.size() != 1 || pinScreens(c.strings.get(2)) == null) { capability(c.callee, false); return; }
        Method m = actual(setters.get(0));
        List<Integer> sites = calls(m, hook, 1);
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int limit = parameter(m, 0);
            boolean placed = sites.get(0) == 0 && body.size() > 2
                    && arguments(body.get(0)).equals(List.of(parameter(m, -1), limit))
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(1)) == limit;
            if (placed) remove(m, 0, 2);
            else fail(hook + " doesn't ask first and keep its answer as the limit in " + m);
        }
        capability(c.callee, true);
    }

    /**
     * Full screen button on pin pages (#48): it goes in with the arrows and adds no hook of its
     * own, so only the names the extension asks for are checked. Every pin pager screen answers
     * getActiveFragment and the pin's page getPin, both public. A build without them leaves the
     * switch out.
     */
    void pinPageFullScreen(Contract c) {
        List<Method> created = pinScreens(c.strings.get(0));
        boolean named = created != null && namedGetter(c.strings.get(1), "getPin");
        if (named) for (Method m : created) named &= namedGetter(m.getDefiningClass(), "getActiveFragment");
        capability(c.callee, named);
    }

    /** True when a clean [type], or a class above it in the app, has a public [name]() that answers an object. */
    boolean namedGetter(String type, String name) {
        for (ClassDef cd = clean.classes.get(type); cd != null; cd = clean.classes.get(cd.getSuperclass()))
            for (Method m : cd.getMethods())
                if (m.getName().equals(name) && m.getParameterTypes().isEmpty() && m.getReturnType().startsWith("L")
                        && AccessFlags.PUBLIC.isSet(m.getAccessFlags()) && !AccessFlags.STATIC.isSet(m.getAccessFlags())) return true;
        return false;
    }

    /**
     * Swipe between pins (#67): Pinterest's check for opening a pin alone, the one instance check
     * on a pin that names the swipe test and its no-swipe groups, asks its hook twice right before
     * the branch that says yes for a new account: with that branch's register, then with the one it
     * answers for a pin that's no ad. Each keeps its answer. A build whose check reads another way
     * leaves the switch out.
     */
    void swipeBetweenPins(Contract c) {
        String hook = c.strings.get(0);
        List<Method> swipeTest = clean.holding(c.strings.get(1)), checks = new ArrayList<>();
        for (Method m : clean.holding(c.strings.get(2)))
            if (m.getReturnType().equals("Z") && m.getParameterTypes().size() == 1 && m.getImplementation() != null
                    && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && swipeTest.contains(m)) checks.add(m);
        int[] reasons = checks.size() == 1 ? aloneReasons(checks.get(0)) : null;
        if (reasons == null) { capability(c.callee, false); return; }
        Method m = actual(checks.get(0));
        List<Integer> sites = calls(m, hook, 2);
        if (m != null && sites.size() == 2) {
            List<Instruction> body = instructions(m);
            int first = sites.get(0);
            boolean placed = first == reasons[0] && sites.get(1) == first + 2 && body.size() > first + 4;
            for (int k = 0; placed && k < 2; k++) {
                Instruction kept = body.get(first + 2 * k + 1);
                placed = arguments(body.get(first + 2 * k)).equals(List.of(reasons[k + 1]))
                        && kept.getOpcode() == Opcode.MOVE_RESULT && firstRegister(kept) == reasons[k + 1];
            }
            if (placed) remove(m, first, first + 4);
            else fail(hook + " doesn't ask about both reasons right before the account's branch in " + m);
        }
        capability(c.callee, true);
    }

    /** Pinterest's two ways to close the screen on top of a tab, each with its call that takes it off, and the list it's in. */
    record ScreenClosers(Method back, int popped, Method close, int taken, Method screens) {}

    /**
     * Back from a pin to the list that opened it (#48): Pinterest's one class that keeps the open
     * screens hands itself to the hook right before its Back button and its close by place take
     * the last one off. One stub reads the list that close removes from, the other the id in each
     * Bundle a screen answers. Like and comment history and Download pins share all of it, so
     * it's there once with either.
     */
    void historyReturn(Contract c) {
        String hook = c.strings.get(0), screen = c.strings.get(2), navigation = c.strings.get(3);
        Set<String> managers = new TreeSet<>();
        for (Method m : clean.holding(c.strings.get(1))) if (!m.getDefiningClass().startsWith(OWN)) managers.add(m.getDefiningClass());
        ScreenClosers closers = managers.size() == 1 ? screenClosers(clean.classes.get(managers.iterator().next()), screen) : null;
        List<String> bundles = new ArrayList<>();
        ClassDef opened = clean.classes.get(screen), named = clean.classes.get(navigation);
        if (opened != null) for (Method m : opened.getMethods()) if (descriptor(m).equals("()Landroid/os/Bundle;")) bundles.add(m.toString());
        bundles.sort(null);
        boolean id = false;
        if (named != null) for (Method m : named.getMethods()) id |= m.getName().equals("getId") && descriptor(m).equals("()Ljava/lang/String;");
        if (closers == null || bundles.isEmpty() || !id) { capability(c.callee, false); return; }
        handsManagerOver(closers.back(), closers.popped(), hook);
        handsManagerOver(closers.close(), closers.taken(), hook);

        String own = hook.substring(0, hook.indexOf("->") + 2), manager = closers.back().getDefiningClass();
        stub(own + "screens(Ljava/lang/Object;)Ljava/util/List;", List.of(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL,
                Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), Arrays.asList(manager, closers.screens().toString(), null, null));
        String reader = own + "pinOf(Ljava/lang/Object;)Ljava/lang/String;";
        // The key loads through the long form when it lands past the short one's reach in its dex.
        Opcode key = actual(reader) != null && instructions(actual(reader)).stream().anyMatch(i -> i.getOpcode() == Opcode.CONST_STRING_JUMBO)
                ? Opcode.CONST_STRING_JUMBO : Opcode.CONST_STRING;
        List<Opcode> code = new ArrayList<>(List.of(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST));
        List<String> names = new ArrayList<>(Arrays.asList(screen, null, screen));
        for (String bundle : bundles) {
            code.addAll(List.of(Opcode.INVOKE_INTERFACE, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, key, Opcode.INVOKE_VIRTUAL,
                    Opcode.MOVE_RESULT_OBJECT, Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_INTERFACE,
                    Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ, Opcode.RETURN_OBJECT));
            names.addAll(Arrays.asList(bundle, null, null, "NAVIGATION_MODEL_BUNDLE_KEY",
                    "Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;", null, navigation, null, navigation,
                    navigation + "->getId()Ljava/lang/String;", null, null, null));
        }
        code.addAll(List.of(Opcode.CONST_4, Opcode.RETURN_OBJECT));
        names.addAll(Arrays.asList(null, null));
        stub(reader, code, names);
        capability(c.callee, true);
    }

    /** The patched [clean] method hands its own object to [hook] right before the stock call at [at], and nothing jumps past it. */
    void handsManagerOver(Method clean, int at, String hook) {
        Method m = actual(clean);
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return;
        List<Instruction> body = instructions(m);
        if (sites.get(0) != at || at + 1 >= body.size() || !arguments(body.get(at)).equals(List.of(parameter(m, -1)))
                || !String.valueOf(reference(body.get(at + 1))).equals(String.valueOf(reference(instructions(clean).get(at))))
                || !onlyFrom(m, at + 1, at)) fail(hook + " doesn't take the open screens right before one is taken off in " + m);
        else remove(m, at, at + 1);
    }

    /** Reads both ways off the clean [manager], or null when it's built another way. */
    ScreenClosers screenClosers(ClassDef manager, String screen) {
        if (manager == null || !AccessFlags.PUBLIC.isSet(manager.getAccessFlags())) return null;
        Set<String> tops = new HashSet<>(), lists = new HashSet<>();
        List<Method> backs = new ArrayList<>(), places = new ArrayList<>(), screens = new ArrayList<>();
        for (Method m : manager.getMethods()) {
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null) continue;
            switch (descriptor(m)) {
                case "()Z" -> { if (instructions(m).stream().anyMatch(i -> reference(i) instanceof MethodReference r
                        && r.getName().equals("onBackPressed") && r.getParameterTypes().isEmpty())) backs.add(m); }
                case "()Ljava/util/List;" -> lists.add(m.toString());
                default -> {
                    if (descriptor(m).equals("()" + screen)) tops.add(m.toString());
                    else if (descriptor(m).equals("(I)" + screen)) places.add(m);
                }
            }
        }
        if (backs.size() != 1) return null;
        List<Instruction> back = instructions(backs.get(0));
        List<Integer> popped = new ArrayList<>();
        for (int at = 0; at < back.size(); at++) if (tops.contains(String.valueOf(reference(back.get(at))))
                && (at + 1 == back.size() || back.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT)) popped.add(at);
        if (popped.size() != 1) return null;
        String pop = String.valueOf(reference(back.get(popped.get(0))));
        places.removeIf(m -> callSites(instructions(m), pop).isEmpty());
        if (places.size() != 1) return null;
        List<Integer> taken = callSites(instructions(places.get(0)), pop);
        for (Method m : manager.getMethods()) if (lists.contains(m.toString()) && !callSites(instructions(places.get(0)), m.toString()).isEmpty()) screens.add(m);
        if (taken.size() != 1 || screens.size() != 1 || !AccessFlags.PUBLIC.isSet(screens.get(0).getAccessFlags())) return null;
        return new ScreenClosers(backs.get(0), popped.get(0), places.get(0), taken.get(0), screens.get(0));
    }

    /** Where a clean check for opening a pin alone branches on the account, with that register and its group's, or null. */
    int[] aloneReasons(Method check) {
        List<Instruction> body = instructions(check);
        Layout layout = new Layout(check.getImplementation());
        String pin = check.getParameterTypes().get(0).toString();
        int ad = -1;
        for (int k = 0; k < body.size(); k++)
            if (reference(body.get(k)) instanceof MethodReference r && r.getReturnType().equals("Z")
                    && r.getParameterTypes().size() == 1 && r.getParameterTypes().get(0).toString().equals(pin)) ad = k;
        if (ad < 0 || ad + 2 >= body.size() || body.get(ad + 1).getOpcode() != Opcode.MOVE_RESULT
                || body.get(ad + 2).getOpcode() != Opcode.IF_EQZ
                || firstRegister(body.get(ad + 1)) != firstRegister(body.get(ad + 2))) return null;
        int group = answerAt(layout, ad + 2);
        for (int k = ad - 1; k >= 0; k--) {
            if (body.get(k).getOpcode() != Opcode.IF_NEZ || answerAt(layout, k) < 0) continue;
            int account = firstRegister(body.get(k));
            return group < 0 || group == account || group == answerAt(layout, k) ? null : new int[] {k, account, group};
        }
        return null;
    }

    /** The register returned where the branch at [at] lands, or -1 when that isn't a return. */
    int answerAt(Layout layout, int at) {
        Instruction landed = layout.byAddress.get(layout.addresses.get(at)
                + ((OffsetInstruction) layout.instructions.get(at)).getCodeOffset());
        return landed != null && landed.getOpcode() == Opcode.RETURN ? firstRegister(landed) : -1;
    }

    void searchLanding(Contract c) {
        String hook = c.strings.get(0);
        Set<String> pages = new TreeSet<>();
        for (ClassDef owner : clean.classes.values()) for (Method m : owner.getMethods())
            if (fieldNames(m).contains("search_landing_recycler_container")) pages.add(owner.getType());
        Method stock = pages.size() != 1 ? null
                : clean.methods.get(pages.iterator().next() + "->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V");
        if (stock == null) { fail("no single Search page onViewCreated, pages " + pages); capability(c.callee, false); return; }
        Method m = actual(stock);
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            placed = handedFirst(m, sites.get(0));
            if (!placed) fail(hook + " isn't the first call, on the root view, in " + m);
            else remove(m, sites.get(0), sites.get(0) + 1);
        }
        capability(c.callee, placed && searchBarKept(pages.iterator().next(), c.strings.get(1)));
    }

    /**
     * The call at [at] and every one before it in [m] take the page's view, its first parameter,
     * in calls of the extension's own that answer nothing. Blank Search page and Transparent
     * status bar both hand the Search page over first thing, whichever patch went in last on top.
     */
    boolean handedFirst(Method m, int at) {
        List<Instruction> body = instructions(m);
        for (int k = 0; k <= at; k++) {
            if (body.get(k).getOpcode() != Opcode.INVOKE_STATIC_RANGE || !arguments(body.get(k)).equals(List.of(parameter(m, 0)))
                    || !(reference(body.get(k)) instanceof MethodReference r) || !r.getDefiningClass().startsWith(OWN)
                    || !r.getReturnType().equals("V")) return false;
        }
        return true;
    }

    static final String HEADER_BAR = "Lcom/pinterest/gestalt/headerBar/GestaltHeaderBar;";

    /**
     * The Search page's one (GestaltHeaderBar)V setup hands its ()Z answer, whether the search
     * bar sits in the bottom bar, to the extension right after reading it, and tests what comes
     * back. Blank Search page and Hide Search button turn it to no, which keeps Pinterest's own
     * search bar at the top of the page (#43).
     */
    boolean searchBarKept(String page, String hook) {
        List<Method> setups = new ArrayList<>();
        ClassDef owner = clean.classes.get(page);
        if (owner != null) for (Method s : owner.getMethods())
            if (s.getReturnType().equals("V") && s.getParameterTypes().size() == 1
                    && s.getParameterTypes().get(0).toString().equals(HEADER_BAR)) setups.add(s);
        Method m = setups.size() == 1 ? actual(setups.get(0)) : null;
        if (m == null) { fail("the Search page has no single header setup to take " + hook); return false; }
        List<Integer> sites = calls(m, hook, 1);
        if (sites.size() != 1) return false;
        List<Instruction> body = instructions(m);
        int at = sites.get(0);
        int answer = at + 1 < body.size() ? firstRegister(body.get(at + 1)) : -1;
        boolean placed = at >= 2 && answer >= 0
                && body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at - 1)) == answer
                && reference(body.get(at - 2)) instanceof MethodReference q && q.getReturnType().equals("Z")
                && q.getParameterTypes().isEmpty()
                && arguments(body.get(at)).equals(List.of(answer))
                && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT;
        if (!placed) fail(hook + " doesn't take the page's bottom search bar answer right after it's read in " + m);
        else remove(m, at, at + 2);
        return placed;
    }

    /** The bottom bar's click handler lets the extension take a press before it reads anything. */
    void searchKeyboard(Contract c) {
        ClassDef bar = uniqueClass(clean.classesHolding("BottomNavBar tab insertion out of range"), "navigation view");
        Method stock = bar == null ? null : clean.methods.get(bar.getType() + "->onClick(Landroid/view/View;)V");
        if (stock == null) { fail("the bottom bar has no onClick to guard"); capability(c.callee, false); return; }
        Method m = actual(stock);
        if (m != null) guard(m, c.strings.get(0), 0, List.of(parameter(m, -1), parameter(m, 0)), 0, false, false);
        capability(c.callee, m != null);
    }

    void refresh(Contract c) {
        String type = c.strings.get(1);
        if (c.callee.equals("headerButtons")) {
            Set<String> fields = new HashSet<>();
            ClassDef header = clean.classes.get(type);
            if (header != null) for (Method m : header.getMethods()) fields.addAll(fieldNames(m));
            if (!fields.containsAll(Set.of("start_container_icon_bt", "end_container_icon_bt", "end_container_icon_buttons")))
                fail("header target does not own all supported icon containers");
        }
        view(type, null, null, c.strings.get(0));
        capability(c.callee, clean.classes.containsKey(type) && canOverride(type, "onMeasure", "(II)V"));
    }

    void navigation(Contract c) {
        ClassDef model = uniqueClass(clean.classesHolding("BottomNavTabModel(type="), "navigation model");
        ClassDef navigation = uniqueClass(clean.classesHolding("BottomNavBar tab insertion out of range"), "navigation view");
        if (model == null || navigation == null) { capability(c.callee, false); return; }
        List<Field> identities = new ArrayList<>();
        for (Field field : model.getFields()) {
            ClassDef type = clean.classes.get(field.getType());
            if (type == null || !"Ljava/lang/Enum;".equals(type.getSuperclass())) continue;
            Set<String> names = new HashSet<>();
            for (Field value : type.getFields()) names.add(value.getName());
            if (names.containsAll(Set.of("HOME", "PROFILE", "CREATE", "NOTIFICATIONS"))) identities.add(field);
        }
        if (identities.size() != 1) fail("navigation model has no unique tab identity");
        List<Method> targets = new ArrayList<>();
        for (Method method : navigation.getMethods()) if (method.getImplementation() != null && method.getReturnType().equals("V")
                && method.getParameterTypes().size() >= 2 && method.getParameterTypes().get(0).toString().equals(model.getType())
                && method.getParameterTypes().get(1).toString().equals("I") && namedCalls(method, "setId", "(I)V").size() > 0) targets.add(method);
        Method m = actual(unique(targets, "navigation binding"));
        List<Integer> sites = calls(m, c.strings.get(0), 1);
        if (m != null && sites.size() == 1) {
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            if (at < 2 || body.get(at - 1).getOpcode() != Opcode.IGET_OBJECT || identities.size() != 1
                    || !identities.get(0).toString().equals(String.valueOf(reference(body.get(at - 1))))
                    || !methodNamed(body.get(at - 2), "setId", "(I)V")) fail("navigation hook is not immediately after its ID and tab read");
            else {
                TwoRegisterInstruction identity = (TwoRegisterInstruction) body.get(at - 1);
                List<Integer> nativeArgs = arguments(body.get(at - 2));
                if (identity.getRegisterB() != parameter(m, 0) || nativeArgs.isEmpty() || identity.getRegisterA() == nativeArgs.get(0)
                        || !arguments(body.get(at)).equals(List.of(nativeArgs.get(0), identity.getRegisterA())))
                    fail("navigation hook reads a different view or model");
            }
            remove(m, at - 1, at + 1);
        }
        // A swapped-in tab view gets its ID in the replacement method and is bound there too.
        List<Method> swaps = new ArrayList<>();
        for (Method method : navigation.getMethods()) if (method.getImplementation() != null && method.getReturnType().equals("V")
                && method.getParameterTypes().size() == 2 && method.getParameterTypes().get(1).toString().equals("I")
                && !method.getParameterTypes().get(0).toString().equals(model.getType())
                && !namedCalls(method, "setId", "(I)V").isEmpty() && !namedCalls(method, "removeViewAt", "(I)V").isEmpty()) swaps.add(method);
        Method r = actual(unique(swaps, "navigation tab replacement"));
        List<Integer> swapSites = calls(r, c.strings.get(0), 1);
        if (r != null && swapSites.size() == 1) {
            int at = swapSites.get(0);
            List<Instruction> body = instructions(r);
            Reference getter = at < 3 ? null : reference(body.get(at - 2));
            boolean shaped = at >= 3 && body.get(at - 2).getOpcode() == Opcode.INVOKE_INTERFACE
                    && body.get(at - 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && methodNamed(body.get(at - 3), "setId", "(I)V")
                    && getter instanceof MethodReference && ((MethodReference) getter).getParameterTypes().isEmpty()
                    && ((MethodReference) getter).getDefiningClass().equals(r.getParameterTypes().get(0).toString())
                    && identities.size() == 1 && ((MethodReference) getter).getReturnType().equals(identities.get(0).getType());
            if (!shaped) fail("navigation replacement hook is not immediately after its ID and the replaced tab's identity");
            else {
                List<Integer> nativeArgs = arguments(body.get(at - 3));
                int tab = ((OneRegisterInstruction) body.get(at - 1)).getRegisterA();
                if (!arguments(body.get(at - 2)).equals(List.of(parameter(r, 0))) || nativeArgs.isEmpty() || tab == nativeArgs.get(0)
                        || !arguments(body.get(at)).equals(List.of(nativeArgs.get(0), tab)))
                    fail("navigation replacement hook reads a different view or tab");
            }
            remove(r, at - 2, at + 1);
        }
        view(navigation.getType(), null, null, c.strings.get(1));
        String controls = c.strings.get(0).substring(0, c.strings.get(0).indexOf("->"));
        greetingRow(controls + "->greetingHeader(Landroid/view/View;)V");
        capability(c.callee, m != null && r != null && identities.size() == 1);
    }

    static final String GREETING_ROW_ID = "home_feed_greeting_header_icon_container";
    static final String GREETING_BELL_ID = "home_feed_greeting_header_newshub_icon";

    /**
     * Hide navigation buttons hands Home's greeting header row, where 14.43.0 keeps Create and the
     * bell on accounts whose bottom bar has neither, to [hook] right after the row's last addView
     * (the bell frame's). The builder is the one void method reading both ids, found in the clean
     * target. Nothing may branch to the hook: the branch for a missing row lands on the
     * instruction after it. A target without the builder has nothing to check here.
     */
    void greetingRow(String hook) {
        List<Method> builders = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null || !"V".equals(m.getReturnType())) continue;
            boolean row = false, bell = false;
            for (Instruction i : instructions(m)) { row |= readsId(i, GREETING_ROW_ID); bell |= readsId(i, GREETING_BELL_ID); }
            if (row && bell) builders.add(m);
        }
        if (builders.isEmpty()) return;
        Method was = unique(builders, "greeting header builder");
        Method m = actual(was);
        List<Integer> at = calls(m, hook, 1);
        if (m == null || at.size() != 1) return;
        int k = at.get(0);
        List<Instruction> body = instructions(m), before = instructions(was);
        int row = greetingRowRegister(body), cleanLast = lastRowAdd(before, greetingRowRegister(before));
        if (row < 0 || row != greetingRowRegister(before) || cleanLast < 0 || k != lastRowAdd(body, row) + 1
                || k + 1 >= body.size() || cleanLast + 1 >= before.size() || !arguments(body.get(k)).equals(List.of(row))
                || !onlyFrom(m, k, k - 1) || body.get(k + 1).getOpcode() != before.get(cleanLast + 1).getOpcode()) {
            fail(hook + " doesn't hand over the greeting header row right after its last button in " + m);
            return;
        }
        remove(m, k, k + 1);
    }

    /** The register the row lookup is cast into: the row's id, findViewById, move-result-object, check-cast. */
    static int greetingRowRegister(List<Instruction> body) {
        int found = -1;
        for (int k = 0; k + 3 < body.size(); k++) {
            if (!readsId(body.get(k), GREETING_ROW_ID) || !methodNamed(body.get(k + 1), "findViewById", "(I)Landroid/view/View;")
                    || body.get(k + 2).getOpcode() != Opcode.MOVE_RESULT_OBJECT || body.get(k + 3).getOpcode() != Opcode.CHECK_CAST
                    || firstRegister(body.get(k + 2)) != firstRegister(body.get(k + 3))) continue;
            if (found >= 0) return -1;
            found = firstRegister(body.get(k + 3));
        }
        return found;
    }

    /** The last ViewGroup.addView(View) call on [row], or -1. */
    static int lastRowAdd(List<Instruction> body, int row) {
        int last = -1;
        for (int k = 0; k < body.size(); k++) {
            if (methodNamed(body.get(k), "addView", "(Landroid/view/View;)V")
                    && "Landroid/view/ViewGroup;".equals(((MethodReference) reference(body.get(k))).getDefiningClass())
                    && !arguments(body.get(k)).isEmpty() && arguments(body.get(k)).get(0) == row) last = k;
        }
        return last;
    }

    /**
     * Messages tab: the bar hands itself over first thing in the one method that passes its counts
     * on to the words for unread messages. Its touch dispatch asks first with the touch, and a yes
     * goes straight to the plain dispatch the method falls back on, with both arguments as they came.
     */
    void messagesTab(Contract c) {
        String counted = c.strings.get(0), touched = c.strings.get(1);
        ClassDef bar = uniqueClass(clean.classesHolding("BottomNavBar tab insertion out of range"), "navigation view");
        ClassDef screens = clean.classes.get("Lcom/pinterest/feature/conversation/screen/ConversationFeatureLocation;");
        boolean listed = false;
        if (screens != null) for (Field f : screens.getStaticFields()) listed |= f.getName().equals("INBOX_MESSAGES_AND_CONTACTS");
        if (bar == null || !listed) { capability(c.callee, false); return; }
        Set<String> words = new TreeSet<>();
        for (Method m : bar.getMethods()) if (descriptor(m).equals("(II)V")) for (Instruction i : instructions(m))
            if (reference(i) instanceof FieldReference f && f.getName().equals("messages_tooltip_count")) words.add(m.getName());
        List<Method> changes = new ArrayList<>();
        for (Method m : bar.getMethods()) if (descriptor(m).equals("()V")) for (Instruction i : instructions(m))
            if (reference(i) instanceof MethodReference r && r.getDefiningClass().equals(bar.getType())
                    && words.contains(r.getName()) && descriptor(r).equals("(II)V")) { changes.add(m); break; }
        Method dispatch = clean.methods.get(bar.getType() + "->dispatchTouchEvent(Landroid/view/MotionEvent;)Z");
        if (words.size() != 1 || changes.size() != 1 || dispatch == null) { capability(c.callee, false); return; }

        Method change = actual(changes.get(0));
        List<Integer> sites = calls(change, counted, 1);
        boolean placed = false;
        if (change != null && sites.size() == 1) {
            Instruction first = instructions(change).get(0);
            placed = sites.get(0) == 0 && first.getOpcode() == Opcode.INVOKE_STATIC_RANGE
                    && arguments(first).equals(List.of(parameter(change, -1)));
            if (!placed) fail(counted + " doesn't take the bar first thing in " + change);
            else remove(change, 0, 1);
        }
        Method touch = actual(dispatch);
        sites = calls(touch, touched, 1);
        boolean kept = false;
        if (touch != null && sites.size() == 1) {
            List<Instruction> body = instructions(touch);
            List<Integer> plain = new ArrayList<>();
            for (int k = 0; k < body.size(); k++)
                if (body.get(k).getOpcode() == Opcode.INVOKE_SUPER || body.get(k).getOpcode() == Opcode.INVOKE_SUPER_RANGE) plain.add(k);
            List<Integer> came = List.of(parameter(touch, -1), parameter(touch, 0));
            Layout layout = new Layout(touch.getImplementation());
            kept = sites.get(0) == 0 && plain.size() == 1 && body.get(0).getOpcode() == Opcode.INVOKE_STATIC_RANGE
                    && arguments(body.get(0)).equals(came) && arguments(body.get(plain.get(0))).equals(came)
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT && body.get(2).getOpcode() == Opcode.IF_NEZ
                    && firstRegister(body.get(1)) == firstRegister(body.get(2)) && firstRegister(body.get(1)) < came.get(0)
                    && ((OffsetInstruction) body.get(2)).getCodeOffset() + layout.addresses.get(2) == layout.addresses.get(plain.get(0));
            if (!kept) fail(touched + " doesn't send a kept touch straight to the plain dispatch in " + touch);
            else remove(touch, 0, 3);
        }
        capability(c.callee, placed && kept);
    }

    /**
     * Transparent status bar on Home, the Search page and both kinds of search results (#56): each
     * hands its view over first thing in its own onViewCreated. Home is the one page whose
     * onViewCreated looks up its row of tabs, the Search page the one class reading the landing
     * list's id, and the results are named here. A build without one of them has none handed over.
     */
    void listPages(Contract c) {
        String hook = c.strings.get(0);
        List<Method> homes = new ArrayList<>();
        Set<String> pages = new TreeSet<>(c.strings.subList(2, c.strings.size()));
        for (ClassDef owner : clean.classes.values()) for (Method m : owner.getMethods()) {
            Set<String> names = fieldNames(m);
            if (names.contains("search_landing_recycler_container")) pages.add(owner.getType());
            if (names.contains(c.strings.get(1)) && m.getName().equals("onViewCreated")) homes.add(m);
        }
        for (Method home : homes) pages.add(home.getDefiningClass());
        List<Method> stock = new ArrayList<>();
        for (String page : pages) {
            Method created = clean.methods.get(page + "->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V");
            if (created != null) stock.add(created);
        }
        int named = c.strings.size() - 2;
        // The results named in the contract, Home and the Search page.
        boolean every = homes.size() == 1 && pages.size() == named + 2 && stock.size() == pages.size();
        boolean placed = every;
        if (every) for (Method created : stock) {
            Method m = actual(created);
            List<Integer> sites = calls(m, hook, 1);
            boolean first = m != null && sites.size() == 1 && handedFirst(m, sites.get(0));
            if (first) remove(m, sites.get(0), sites.get(0) + 1);
            else if (m != null) fail(hook + " isn't handed the page's view first thing in " + m);
            placed &= first;
        }
        capability(c.callee, placed);
    }
}
