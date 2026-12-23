package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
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

import static dexdiff.Dex.*;

/** The browser ID, analytics gateways and the ways into the settings. */
abstract class SettingsRules extends AccountRules {
    SettingsRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /**
     * Pinterest's browser ID in Block Store: the read answers no record when its hook says so and
     * the save returns what its hook hands back unless that's null, both ahead of the method's own
     * first instruction, and the extension's delete stub calls the wrapper's own delete.
     */
    void browserId(Contract c) {
        List<ClassDef> stores = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) if (!cd.getType().startsWith(OWN) && blockStore(cd) != null) stores.add(cd);
        ClassDef owner = uniqueClass(stores, "Block Store wrapper");
        if (owner == null) { capability(c.callee, false); return; }
        Method[] store = blockStore(owner);
        boolean read = browserIdPrefix(actual(store[0]), c.strings.get(0), true);
        boolean save = browserIdPrefix(actual(store[1]), c.strings.get(1), false);
        String continuation = store[0].getParameterTypes().get(1).toString();
        Method stub = stub(BASE + "privacy/AdvertisingId;->deleteBrowserId(Ljava/lang/Object;Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Object;",
                List.of(Opcode.CHECK_CAST, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
                Arrays.asList(owner.getType(), continuation, store[2].toString(), null, null));
        boolean deletes = stub != null;
        if (stub != null) {
            List<Instruction> body = instructions(stub);
            if (firstRegister(body.get(1)) != parameter(stub, 2)
                    || !arguments(body.get(2)).equals(List.of(parameter(stub, 0), parameter(stub, 1), parameter(stub, 2)))
                    || firstRegister(body.get(3)) != firstRegister(body.get(4))) {
                fail(stub + " doesn't hand its store, keys and continuation to " + store[2]); deletes = false;
            }
        }
        capability(c.callee, read && save && deletes);
    }

    /**
     * The hook call at index 0, then a move-result and an if-eqz on one local that lands on the
     * original first instruction. The read hook takes the key and its enabled arm answers null;
     * the save hook takes this, key, bytes and continuation and its enabled arm returns its answer.
     */
    boolean browserIdPrefix(Method m, String hook, boolean read) {
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return false;
        List<Instruction> body = instructions(m);
        Layout layout = new Layout(m.getImplementation());
        int resume = read ? 5 : 4;
        List<Integer> expected = read ? List.of(parameter(m, 0))
                : List.of(parameter(m, -1), parameter(m, 0), parameter(m, 1), parameter(m, 2));
        int register = body.size() > 1 ? firstRegister(body.get(1)) : -1;
        Instruction branch = body.size() > 2 ? body.get(2) : null;
        boolean placed = sites.get(0) == 0 && body.size() > resume && arguments(body.get(0)).equals(expected)
                && body.get(1).getOpcode() == (read ? Opcode.MOVE_RESULT : Opcode.MOVE_RESULT_OBJECT)
                && branch.getOpcode() == Opcode.IF_EQZ && firstRegister(branch) == register
                && layout.addresses.get(2) + ((OffsetInstruction) branch).getCodeOffset() == layout.addresses.get(resume)
                && register >= 0 && register < parameter(m, -1);
        if (placed && read) placed = body.get(3).getOpcode() == Opcode.CONST_4 && firstRegister(body.get(3)) == register
                && ((NarrowLiteralInstruction) body.get(3)).getNarrowLiteral() == 0
                && body.get(4).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(4)) == register;
        if (placed && !read) placed = body.get(3).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(3)) == register;
        // Nothing else may jump into the prefix.
        for (int at = 1; placed && at < resume; at++) placed = onlyFrom(m, at, at - 1);
        if (!placed) { fail(hook + " isn't a guarded prefix with " + (read ? "a null" : "its own") + " answer ahead of " + m); return false; }
        remove(m, 0, resume);
        return true;
    }

    /** Engage's one client gateway: the service read, the pass-through hook, then the SDK's own null test. */
    boolean engageGateway(String hook) {
        List<Method> gateways = new ArrayList<>();
        for (ClassDef cd : clean.classesHolding("com.google.android.engage.BIND_APP_ENGAGE_SERVICE")) {
            boolean client = false;
            for (Method m : cd.getMethods()) if (m.getName().equals("<clinit>")
                    && clean.holding("com.google.android.engage.BIND_APP_ENGAGE_SERVICE").contains(m)) client = true;
            if (client) for (Method m : cd.getMethods()) if (engageTest(m) >= 0) gateways.add(m);
        }
        Method gateway = unique(gateways, "Google Engage service gateway");
        Method m = actual(gateway);
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return false;
        int test = engageTest(gateway);
        Instruction read = instructions(gateway).get(test - 1);
        int register = firstRegister(read);
        String type = ((FieldReference) reference(read)).getType();
        List<Instruction> body = instructions(m);
        int at = sites.get(0);
        if (at != test || at + 3 >= body.size() || !arguments(body.get(at)).equals(List.of(register))
                || body.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT || firstRegister(body.get(at + 1)) != register
                || body.get(at + 2).getOpcode() != Opcode.CHECK_CAST || firstRegister(body.get(at + 2)) != register
                || !type.equals(String.valueOf(reference(body.get(at + 2))))
                || body.get(at + 3).getOpcode() != Opcode.IF_NEZ || firstRegister(body.get(at + 3)) != register) {
            fail(hook + " is not a service pass-through before Engage's null test in " + m); return false;
        }
        remove(m, at, at + 3);
        return true;
    }

    /** The index of the null test that follows an instance read and precedes Engage's unavailable exception, or -1. */
    int engageTest(Method m) {
        // A Play services Task: the class itself through 14.45.0, R8's direct subclass on 14.46.0.
        String task = "Lcom/google/android/gms/tasks/Task;";
        ClassDef answer = clean.classes.get(m.getReturnType());
        if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null
                || !m.getReturnType().equals(task) && (answer == null || !task.equals(answer.getSuperclass()))) return -1;
        List<Instruction> body = instructions(m);
        int found = -1;
        for (int at = 1; at + 1 < body.size(); at++) {
            Instruction read = body.get(at - 1), test = body.get(at), refusal = body.get(at + 1);
            if (read.getOpcode() != Opcode.IGET_OBJECT || ((TwoRegisterInstruction) read).getRegisterB() != parameter(m, -1)
                    || test.getOpcode() != Opcode.IF_NEZ || firstRegister(test) != firstRegister(read)
                    || refusal.getOpcode() != Opcode.NEW_INSTANCE
                    || !"Lcom/google/android/engage/service/AppEngageException;".equals(String.valueOf(reference(refusal)))) continue;
            if (found >= 0) return -1;
            found = at;
        }
        return found;
    }

    void wrapperFallback(Method wrapper, Method endpoint, String hook) {
        List<Instruction> body = instructions(wrapper);
        Layout layout = new Layout(wrapper.getImplementation());
        List<Integer> calls = callSites(body, endpoint.toString());
        if (body.size() < 6 || calls.size() != 1 || !hook.equals(String.valueOf(reference(body.get(0))))
                || body.get(1).getOpcode() != Opcode.MOVE_RESULT || body.get(2).getOpcode() != Opcode.IF_EQZ
                || firstRegister(body.get(1)) != firstRegister(body.get(2))) { fail(wrapper + " lost its upload switch guard"); return; }
        int at = calls.get(0);
        if (layout.addresses.get(2) + ((OffsetInstruction) body.get(2)).getCodeOffset() != layout.addresses.get(at)
                || at < 4 || body.get(at - 1).getOpcode() != Opcode.RETURN_OBJECT
                || body.get(at).getOpcode() != Opcode.INVOKE_INTERFACE_RANGE || at + 3 != body.size()
                || body.get(at + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT || body.get(at + 2).getOpcode() != Opcode.RETURN_OBJECT
                || firstRegister(body.get(at + 1)) != firstRegister(body.get(at + 2))) fail(wrapper + " has no guarded original endpoint fallback");
        List<Integer> args = new ArrayList<>();
        for (int p = parameter(wrapper, 0); p < wrapper.getImplementation().getRegisterCount(); p++) args.add(p);
        if (!arguments(body.get(at)).equals(args)) fail(wrapper + " changes original endpoint arguments");
        controls(actual(hook), true);
    }

    void settings(Contract c) {
        String entry = c.strings.get(2);
        Method app = actual(inherited(c.strings.get(0), "onCreate", "()V"));
        if (app != null) {
            prefix(app, "Lapp/hushpinterest/extension/shared/Utils;->setContext(Landroid/content/Context;)V", List.of(parameter(app, -1)), false);
            int count = 0;
            Method old = clean.methods.get(app.toString());
            for (Instruction i : instructions(old)) if (i.getOpcode() == Opcode.RETURN_VOID) count++;
            if (count == 0) fail("settings application lifecycle has no original return");
            for (int at : calls(app, entry + "->onApplicationCreate(Landroid/content/Context;)V", count)) {
                List<Instruction> body = instructions(app);
                if (at + 1 >= body.size() || body.get(at + 1).getOpcode() != Opcode.RETURN_VOID
                        || !arguments(body.get(at)).equals(List.of(parameter(app, -1)))) fail("settings application hook is not before its original return");
                remove(app, at, at + 1);
            }
        }
        Method create = actual(inherited(c.strings.get(1), "onCreate", "(Landroid/os/Bundle;)V"));
        if (create != null) prefix(create, entry + "->onActivityCreate(Landroid/app/Activity;)V", List.of(parameter(create, -1)), false);
        Set<String> intentMethods = new HashSet<>();
        for (String activity : List.of(c.strings.get(1), c.strings.get(3))) {
            Method intent = actual(inherited(activity, "onNewIntent", "(Landroid/content/Intent;)V"));
            if (intent == null || !intentMethods.add(intent.toString())) continue;
            String hook = entry + "->onNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V";
            List<Integer> sites = calls(intent, hook, 1);
            if (sites.size() == 1) {
                int at = sites.get(0);
                if (at != 0 || !arguments(instructions(intent).get(at)).equals(List.of(parameter(intent, -1), parameter(intent, 0)))) fail("settings intent hook is not a parameter-preserving prefix");
                remove(intent, at, at + 1);
            }
        }
        String manager = "Landroid/content/pm/ShortcutManager;";
        String[] names = {"pushDynamicShortcut", "addDynamicShortcuts", "setDynamicShortcuts", "updateShortcuts", "removeAllDynamicShortcuts"};
        for (String name : names) {
            String parameters = name.equals("pushDynamicShortcut") ? "Landroid/content/pm/ShortcutInfo;" : name.equals("removeAllDynamicShortcuts") ? "" : "Ljava/util/List;";
            String answer = name.equals("pushDynamicShortcut") || name.equals("removeAllDynamicShortcuts") ? "V" : "Z";
            replacement(manager + "->" + name + "(" + parameters + ")" + answer, entry + "->" + name + "(" + manager + parameters + ")" + answer, null, true);
        }
        greetingHeader(entry + "->onGreetingHeader(Landroid/view/View;)V");
        tabLongPress(entry + "->onTabLongPress(Landroid/view/View$OnLongClickListener;)Landroid/view/View$OnLongClickListener;");
        nativeSettings(entry);
    }

    /** The owned row and click are anchored in the clean native list, never a shared URL or safety label. */
    void nativeSettings(String entry) {
        List<Method> builders = clean.methods.values().stream().filter(m -> instructions(m).stream().anyMatch(i ->
                readsId(i, "settings_main_header_settings")) && instructions(m).stream().anyMatch(i ->
                readsId(i, "settings_main_header_account"))).toList();
        if (builders.isEmpty()) return; // Framework-only verifier fixtures have no native settings model.
        Method originalBuilder = unique(builders, "native settings list");
        if (originalBuilder == null) return;
        List<ClassDef> external = clean.classes.values().stream().filter(cd -> {
            for (Method m : cd.getMethods()) if (m.getName().equals("<init>") && instructions(m).stream().anyMatch(i ->
                    readsId(i, "settings_menu_teen_safety_resources"))) return true;
            return false;
        }).toList();
        ClassDef externalClass = uniqueClass(external, "native external settings row");
        if (externalClass == null) return;
        String parent = externalClass.getSuperclass(), owned = BASE + "settings/NativeSettingsItem;";
        ClassDef row = patched.classes.get(owned);
        Method constructor = actual(owned + "-><init>()V"), viewType = actual(owned + "->getViewType()I");
        if (row == null || !parent.equals(row.getSuperclass()) || !AccessFlags.PUBLIC.isSet(row.getAccessFlags())
                || !row.getInterfaces().containsAll(externalClass.getInterfaces())) {
            fail("native settings row has no owned public identity with its native superclass"); return;
        }
        List<Instruction> viewBody = instructions(viewType);
        if (viewBody.size() != 2 || !(viewBody.get(0) instanceof NarrowLiteralInstruction literal) || literal.getNarrowLiteral() != 13
                || viewBody.get(1).getOpcode() != Opcode.RETURN || firstRegister(viewBody.get(0)) != firstRegister(viewBody.get(1))) {
            fail("owned settings row does not use native external-row view type 13");
        }
        calls(constructor, entry + "->nativeTitleId()I", 1);
        List<Instruction> ctorBody = instructions(constructor);
        if (ctorBody.size() != 9 || !ctorBody.get(5).getOpcode().name.startsWith("invoke-static")
                || !String.valueOf(reference(ctorBody.get(5))).equals(entry + "->nativeTitleId()I")
                || ctorBody.get(6).getOpcode() != Opcode.MOVE_RESULT || ctorBody.get(7).getOpcode() != Opcode.INVOKE_DIRECT
                || !(reference(ctorBody.get(7)) instanceof MethodReference baseInit) || !baseInit.getDefiningClass().equals(parent)
                || !baseInit.getName().equals("<init>") || baseInit.getParameterTypes().size() != 2
                || !baseInit.getParameterTypes().get(0).equals("I")
                || !arguments(ctorBody.get(7)).equals(List.of(parameter(constructor, -1), firstRegister(ctorBody.get(6)), firstRegister(ctorBody.get(3))))
                || ctorBody.get(8).getOpcode() != Opcode.RETURN_VOID) {
            fail("native settings constructor doesn't supply its owned title to the native superclass");
        }
        Method builder = actual(originalBuilder);
        List<Instruction> body = instructions(builder);
        int header = -1;
        for (int at = 0; at < body.size(); at++) if (readsId(body.get(at), "settings_main_header_account")) header = at;
        int at = header + 4;
        String init = owned + "-><init>()V";
        List<Integer> constructors = callSites(body, init);
        for (int site : constructors) claimed.add(builder + "@" + site);
        if (header < 0 || at + 2 >= body.size() || constructors.size() != 1 || constructors.get(0) != at + 1
                || body.get(at).getOpcode() != Opcode.NEW_INSTANCE || !owned.equals(String.valueOf(reference(body.get(at))))
                || body.get(at + 1).getOpcode() != Opcode.INVOKE_DIRECT
                || !arguments(body.get(at + 1)).equals(List.of(firstRegister(body.get(at))))
                || body.get(at + 2).getOpcode() != Opcode.INVOKE_VIRTUAL
                || !"Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z".equals(String.valueOf(reference(body.get(at + 2))))
                || !arguments(body.get(at + 2)).equals(List.of(arguments(body.get(header + 3)).get(0), firstRegister(body.get(at))))) {
            fail("native settings row is missing, duplicated or detached from the guaranteed header");
        } else remove(builder, at, at + 3);

        List<Method> clickers = clean.methods.values().stream().filter(m -> instructions(m).stream().anyMatch(i ->
                reference(i) instanceof FieldReference field && field.getName().equals("TEEN_SAFETY_RESOURCES_LINK"))
                && instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.INSTANCE_OF && parent.equals(String.valueOf(reference(i))))).toList();
        Method oldClick = unique(clickers, "native external settings click");
        if (oldClick == null) return;
        Method click = actual(oldClick);
        List<Integer> sites = calls(click, entry + "->open(Landroid/app/Activity;)Z", 1);
        body = instructions(click);
        int checkAt = -1;
        for (int k = 0; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.INSTANCE_OF
                && parent.equals(String.valueOf(reference(body.get(k))))) checkAt = k;
        at = checkAt + 2;
        if (checkAt < 0 || at + 8 >= body.size() || sites.size() != 1 || sites.get(0) != at + 4) {
            fail("owned settings click is not confined to the native external-row branch"); return;
        }
        int scratch = firstRegister(body.get(at));
        Layout layout = new Layout(click.getImplementation());
        Instruction guard = body.get(at + 1);
        if (body.get(at).getOpcode() != Opcode.INSTANCE_OF || !owned.equals(String.valueOf(reference(body.get(at))))
                || ((TwoRegisterInstruction) body.get(at)).getRegisterB() != ((TwoRegisterInstruction) body.get(checkAt)).getRegisterB()
                || guard.getOpcode() != Opcode.IF_EQZ || firstRegister(guard) != scratch
                || layout.addresses.get(at + 1) + ((OffsetInstruction) guard).getCodeOffset() != layout.addresses.get(at + 7)
                || !"Landroidx/fragment/app/Fragment;->requireActivity()Landroidx/fragment/app/FragmentActivity;".equals(String.valueOf(reference(body.get(at + 2))))
                || !arguments(body.get(at + 2)).equals(arguments(instructions(oldClick).get(checkAt + 5)))
                || body.get(at + 3).getOpcode() != Opcode.MOVE_RESULT_OBJECT || firstRegister(body.get(at + 3)) != scratch
                || !arguments(body.get(at + 4)).equals(List.of(scratch))
                || body.get(at + 5).getOpcode() != Opcode.SGET_OBJECT || firstRegister(body.get(at + 5)) != scratch
                || !(reference(body.get(at + 5)) instanceof FieldReference unit) || !unit.getType().equals("Lkotlin/Unit;")
                || body.get(at + 6).getOpcode() != Opcode.RETURN_OBJECT || firstRegister(body.get(at + 6)) != scratch
                || body.get(at + 7).getOpcode() != Opcode.NOP) {
            fail("owned settings click lost its identity guard, Activity argument or native fallback"); return;
        }
        remove(click, at, at + 8);
    }

    static final String GREETING_HEADER_ID = "home_feed_greeting_header_view";
    static final String BOTTOM_BAR = "Lcom/pinterest/navigation/view/FloatingBottomNavBar;";

    /**
     * Every bottom bar tab's long press goes through the settings entry, which opens the screen
     * for the Home tab alone (#48): in each bottom bar method that gives a tab its id
     * (View.setId) and then a two-register setOnLongClickListener, the listener register goes
     * into the hook and its answer back into that register right in front of the call, wherever
     * other features' hooks earlier in the method moved that call. A build
     * whose bar has no such call is left as it was. Found in the clean target, never from the hook.
     */
    void tabLongPress(String hook) {
        ClassDef bar = clean.classes.get(BOTTOM_BAR);
        if (bar == null) return;
        for (Method original : bar.getMethods()) {
            if (original.getImplementation() == null) continue;
            List<Instruction> was = instructions(original);
            int id = -1;
            for (int k = 0; k < was.size() && id < 0; k++) if ("Landroid/view/View;->setId(I)V".equals(String.valueOf(reference(was.get(k))))) id = k;
            if (id < 0) continue;
            List<Integer> sites = new ArrayList<>();
            for (int k = id + 1; k < was.size(); k++) if (was.get(k) instanceof FiveRegisterInstruction set
                    && (set.getOpcode() == Opcode.INVOKE_VIRTUAL || set.getOpcode() == Opcode.INVOKE_INTERFACE) && set.getRegisterCount() == 2
                    && reference(set) instanceof MethodReference r && r.getName().equals("setOnLongClickListener")
                    && descriptor(r).equals("(Landroid/view/View$OnLongClickListener;)V")) sites.add(k);
            if (sites.isEmpty()) continue;
            Method m = actual(original);
            List<Integer> at = calls(m, hook, sites.size());
            if (m == null || at.size() != sites.size()) continue;
            List<Instruction> body = instructions(m);
            for (int n = 0; n < sites.size(); n++) {
                int site = sites.get(n), k = at.get(n), listener = ((FiveRegisterInstruction) was.get(site)).getRegisterD();
                // Other features' hooks earlier in the same method (the navigation binding after
                // setId, for one) move this one down, so the stock call is matched by what it is.
                if (k < site + 2 * n || !arguments(body.get(k)).equals(List.of(listener)) || k + 2 >= body.size()
                        || body.get(k + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT || firstRegister(body.get(k + 1)) != listener
                        || !String.valueOf(reference(body.get(k + 2))).equals(String.valueOf(reference(was.get(site))))
                        || !arguments(body.get(k + 2)).equals(arguments(was.get(site)))
                        || !onlyFrom(m, k + 1, k) || !onlyFrom(m, k + 2, k + 1)) {
                    fail(hook + " doesn't hand over the tab's long press in front of instruction " + site + " of " + m);
                    continue;
                }
                remove(m, k, k + 2);
            }
        }
    }

    record HeaderSite(Method method, int at, int register) {}

    /**
     * The home feed header goes to the settings entry right after Pinterest finds it (its R field
     * read, findViewById with it, move-result-object), so the Pinterest logo's long press opens the
     * screen. The patch hooks only a single such site that nothing else branches into, and leaves
     * a build without one as it was. Found in the clean target, never from the hook.
     */
    void greetingHeader(String hook) {
        List<HeaderSite> sites = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            List<Instruction> body = instructions(m);
            for (int k = 0; k + 2 < body.size(); k++) {
                if (!readsId(body.get(k), GREETING_HEADER_ID) || !(body.get(k + 1) instanceof FiveRegisterInstruction find)
                        || find.getOpcode() != Opcode.INVOKE_VIRTUAL || !FIND_VIEW.equals(String.valueOf(reference(find)))
                        || find.getRegisterCount() != 2 || find.getRegisterD() != firstRegister(body.get(k))
                        || body.get(k + 2).getOpcode() != Opcode.MOVE_RESULT_OBJECT) continue;
                sites.add(new HeaderSite(m, k + 3, firstRegister(body.get(k + 2))));
            }
        }
        if (sites.size() != 1 || !onlyFrom(new FeatureFlow(sites.get(0).method()), sites.get(0).at(), sites.get(0).at() - 1)) return;
        HeaderSite site = sites.get(0);
        Method m = actual(site.method());
        List<Integer> at = calls(m, hook, 1);
        if (m == null || at.size() != 1) return;
        int k = at.get(0);
        List<Instruction> body = instructions(m), was = instructions(site.method());
        // Another feature's hook at the top of the same method moves this one down (Home under the
        // status bar), so Pinterest's find in front of it is matched by what it is.
        boolean found = k >= site.at() && k + 1 < body.size();
        for (int back = 1; back <= 3 && found; back++) {
            Instruction now = body.get(k - back), then = was.get(site.at() - back);
            found = now.getOpcode() == then.getOpcode() && String.valueOf(reference(now)).equals(String.valueOf(reference(then)))
                    && (back == 2 ? arguments(now).equals(arguments(then)) : firstRegister(now) == firstRegister(then));
        }
        if (!found || !arguments(body.get(k)).equals(List.of(site.register()))
                || body.get(k + 1).getOpcode() != was.get(site.at()).getOpcode() || !onlyFrom(m, k + 1, k) || !onlyFrom(m, k, k - 1)) {
            fail(hook + " doesn't hand over the home feed header in front of instruction " + site.at() + " of " + m);
            return;
        }
        remove(m, k, k + 1);
    }
}
