package santodan.patches;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.builder.BuilderInstruction;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.immutable.*;
import com.android.tools.smali.dexlib2.immutable.instruction.*;
import com.android.tools.smali.dexlib2.immutable.reference.*;
import java.util.*;
import santodan.patches.MonetBytecode.*;

import static santodan.patches.MonetBytecode.*;

/**
 * Structural match for the media row pipeline (Monet 1.1.1 and later shape). Anchors are Monet's own data class
 * labels, enum constants, framework signatures and the calls between them; every obfuscated name found here is
 * handed to the runtime through NativeLayout.bindings.
 */
final class MonetCatalogChannelsAny {
    private static final String EXTENSION = MonetCatalogChannelsPatch.EXTENSION, REFRESH = MonetCatalogChannels1110.REFRESH;
    private static final String ACTIVITY = "Lcom/klevico/monet/MainActivity;", CONTEXT = "Landroid/content/Context;", UNION = "Ljava/util/LinkedHashSet;";
    static final String LAYOUT = MonetCatalogChannels112.LAYOUT, PICKER_ENTRY = "contentPickerAny";
    private final Dex dex; private final Plan plan = new Plan();
    private String row, mode, channel, item, actions, composer; private FieldReference packages, hidden, modeField, channelField, itemOwner;
    private Method owner;
    private MonetCatalogChannelsAny(Dex dex) { this.dex = dex; }

    static Plan resolve(List<? extends ClassDef> classes) {
        var match = new MonetCatalogChannelsAny(new Dex(classes, "Lsoftware/santodan/extension/monetchannels/"));
        match.models(); match.state(); match.filter(); match.reader(); match.owner(); match.flow(); match.picker(); match.header(); match.activity();
        return match.plan;
    }
    private void bind(String key, String value) { require(!value.matches(".*[;=].*") && plan.bindings.put(key, value) == null, "binding " + key); }

    /** Shared with the cards patch: the media row filter (items, hidden ids, hidden keys, disabled apps, apps, order, limit). */
    static Method filter(Dex dex) {
        return unique(dex.select(m -> isStatic(m) && parameters(m).size() >= 7 && parameters(m).subList(0, 7).equals(List.of(LIST, SET, SET, SET, LINKED_MAP, LIST, "I"))
            && MonetPremiumPatch.instructions(m).stream().anyMatch(i -> method(i) != null && method(i).toString().equals("Ljava/util/Set;->contains(Ljava/lang/Object;)Z"))), "media row filter");
    }

    private void models() {
        Method text = dex.labelled("CustomRow(id=", "packageNames=", "mediaSource="); row = text.getDefiningClass();
        packages = dex.labelledField(text, "packageNames", LIST); hidden = dex.labelledField(text, "mediaHiddenKeys", LIST);
        modeField = dex.labelledField(text, "mediaSource", null); mode = modeField.getType();
        channelField = dex.labelledField(text, "mediaChannel", null); channel = channelField.getType();
        for (String constant : List.of("RECOMMENDATIONS", "BOTH", "CONTINUE_WATCHING"))
            dex.bind(new ImmutableFieldReference(mode, constant, mode));
        Method labels = dex.labelled(", onSetCustomRowPackages="); actions = labels.getDefiningClass();
        FieldReference setPackages = dex.labelledField(labels, "onSetCustomRowPackages", null), setChannel = dex.labelledField(labels, "onSetCustomRowMediaChannel", null);
        bind("rowPackages", dex.bind(packages)); bind("actionPackages", dex.bind(setPackages)); bind("actionChannel", dex.bind(setChannel));
        bind("a.vv0", dex.bind(mode)); bind("a.ip4", dex.bind(channel)); bind("channelId", dex.bind(dex.uniqueField(channel, "J", "native channel id")));
        // Both actions implement the same (id, value) function interface.
        Set<String> functions = new TreeSet<>();
        for (ClassDef c : dex.classes.values()) if ((c.getAccessFlags() & 0x200) != 0 && dex.assignable(setPackages.getType(), c.getType()) && dex.assignable(setChannel.getType(), c.getType()))
            for (Method m : c.getMethods()) if (signature(m, OBJECT, OBJECT, OBJECT)) functions.add(m.toString());
        String function = unique(functions, "row action function");
        for (ClassDef c : dex.classes.values()) for (Method m : c.getMethods()) if (m.toString().equals(function)) { bind("a.kv1", dex.bind(c.getType())); bind("functionInvoke", dex.bind(m)); }
    }

    /** Custom row reducer: selected app, membership test, hidden items and app sources. */
    private void state() {
        List<Object[]> found = new ArrayList<>();
        for (Method m : dex.select(x -> true)) {
            boolean candidate = false;
            boolean builds = false;
            for (Instruction i : MonetPremiumPatch.instructions(m)) { MethodReference r = method(i); if (r == null) continue; candidate |= nativeFilter(r); builds |= signature(r, LIST, LIST, LINKED_MAP, SET, "Ljava/util/Locale;"); }
            // An artwork preloader tests the same filter; only the reducer also builds the app source lists.
            if (!candidate || !builds) continue;
            Code code = dex.code(m);
            for (int at : code.calls(this::nativeFilter)) {
                int selected = code.call(at, Code.arguments(code.ins.get(at)).get(1));
                if (selected < 0) continue; MethodReference r = method(code.ins.get(selected));
                if (r.getDefiningClass().equals(row) && signature(r, STRING)) found.add(new Object[]{m, at, selected});
            }
        }
        Object[] match = unique(found, "custom media row reducer"); Method m = (Method) match[0]; int at = (int) match[1], selected = (int) match[2];
        Code code = dex.code(m); MethodReference nativeFilter = method(code.ins.get(at)); owner = dex.method(method(code.ins.get(selected)));
        require(owner != null, "row app getter"); plan.roles.put("state", m); item = parameters(nativeFilter).get(0);
        var args = Code.arguments(code.ins.get(at)); int object = args.get(0), id = args.get(1), wanted = args.get(2), rowRegister = Code.arguments(code.ins.get(selected)).get(0);
        int filterOrigin = code.origin(at, wanted);
        require(filterOrigin >= 0 && channelField.toString().equals(String.valueOf(field(code.ins.get(filterOrigin)))), "row channel passed to the native channel filter");
        bind("nativeFilter", dex.bind(nativeFilter)); bind("a.vs0", dex.bind(item)); bind("rowSelection", dex.bind(owner));

        // Without a native channel, Monet compares the item's app with the row's app.
        int root = code.origin(at, object); List<Integer> loads = new ArrayList<>(), compares = new ArrayList<>(), profiles = new ArrayList<>(); int sel = code.origin(at, id);
        for (int n = 0; n < code.ins.size(); n++) {
            Instruction i = code.ins.get(n); boolean uses = false; for (int r : code.reads(n)) uses |= code.origins(n, r).contains(sel); if (!uses) continue;
            String op = i.getOpcode().name; MethodReference r = method(i); if (op.startsWith("move") || op.equals("if-eqz") || op.equals("if-nez") || n == at) continue;
            if (r != null && r.toString().equals("Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z")) { profiles.add(n); continue; }
            var a = Code.arguments(i);
            boolean equality = r != null && r.getReturnType().equals("Z") && a.size() == 2 && (op.equals("invoke-static") && signature(r, "Z", OBJECT, OBJECT) || op.equals("invoke-virtual") && r.getName().equals("equals"));
            // A new use of the saved id would not understand catalog ids: refuse instead of half supporting it.
            require(equality, "known use of the row app at instruction " + n);
            int other = code.origins(n, a.get(0)).contains(sel) ? a.get(1) : a.get(0), load = code.origin(n, other); FieldReference f = load < 0 ? null : field(code.ins.get(load));
            require(f != null && f.getDefiningClass().equals(item) && f.getType().equals(STRING) && code.origin(load, Code.b(code.ins.get(load))) == root, "item app comparison");
            require(code.definitions(n, other).equals(Set.of(load)), "item app comparison operand");
            itemOwner = f; loads.add(load); compares.add(n);
        }
        int compare = unique(compares, "item app comparison"), load = unique(loads, "item app read"); require(profiles.size() <= 1, "restricted profile test");
        require(ownerInFilter(nativeFilter), "native channel filter compares the same app field"); bind("itemOwner", dex.bind(itemOwner));
        plan.replace(m, selected, call(EXTENSION, "selection", List.of(OBJECT), STRING, rowRegister));
        for (int n : profiles) { var a = Code.arguments(code.ins.get(n)); plan.replace(m, n, call(EXTENSION, "allowed", List.of(MAP, OBJECT), "Z", a.get(0), a.get(1))); }
        int loaded = Code.a(code.ins.get(load)); var pair = Code.arguments(code.ins.get(compare)); int saved = pair.get(0) == loaded ? pair.get(1) : pair.get(0);
        plan.replace(m, load, move(true, loaded, Code.b(code.ins.get(load))));
        plan.replace(m, compare, call(EXTENSION, "matches", List.of(OBJECT, OBJECT), "Z", loaded, saved));
        plan.replace(m, at, call(EXTENSION, "matches110", List.of(OBJECT, STRING, OBJECT), "Z", object, id, wanted));

        rowItems(m, code, root, id, sel);
        // Shared hidden items merged with the row's own hidden list.
        List<Integer> unions = new ArrayList<>();
        for (int n : code.calls(r -> signature(r, UNION, SET, ITERABLE))) {
            var origins = code.origins(n, Code.arguments(code.ins.get(n)).get(1)); boolean own = !origins.isEmpty();
            for (int d : origins) own &= d >= 0 && hidden.toString().equals(String.valueOf(field(code.ins.get(d))));
            if (own) unions.add(n);
        }
        int union = unique(unions, "row hidden items merge"); var sets = Code.arguments(code.ins.get(union));
        code.sameValue(selected, union, rowRegister, "row object at the hidden items merge");
        plan.replace(m, union, call(EXTENSION, "hidden1110", List.of(SET, ITERABLE, OBJECT), UNION, sets.get(0), sets.get(1), rowRegister));

        Method sources = unique(dex.select(x -> isStatic(x) && signature(x, LIST, LIST, LINKED_MAP, SET, "Ljava/util/Locale;")), "app source builder");
        List<Integer> sites = code.calls(r -> r.toString().equals(sources.toString())); require(sites.size() == 2, "two app source lists in the reducer");
        for (int n : sites) plan.replace(m, n, call(EXTENSION, "sources", parameters(sources), LIST, Code.arguments(code.ins.get(n)).stream().mapToInt(x -> x).toArray()));
        bind("sources", dex.bind(sources)); option(sources);
    }
    private boolean nativeFilter(MethodReference r) {
        var p = parameters(r); return r.getReturnType().equals("Z") && p.size() == 3 && app(p.get(0)) && p.get(1).equals(STRING) && p.get(2).equals(channel);
    }
    private boolean ownerInFilter(MethodReference r) {
        Method m = dex.method(r); if (m == null || !isStatic(m)) return false; Code code = dex.code(m);
        for (int n : code.calls(x -> x.getReturnType().equals("Z"))) { var a = Code.arguments(code.ins.get(n)); if (a.size() != 2) continue;
            for (int k = 0; k < 2; k++) { int load = code.origin(n, a.get(k));
                if (load >= 0 && itemOwner.toString().equals(String.valueOf(field(code.ins.get(load)))) && code.fromParameter(load, Code.b(code.ins.get(load)), 0) && code.fromParameter(n, a.get(1 - k), 1)) return true; } }
        return false;
    }
    /** Items come from an Iterator or an indexed ArrayList; give the loop the catalog's own items instead. */
    private void rowItems(Method m, Code code, int root, int id, int sel) {
        require(root > 0 && code.ins.get(root).getOpcode() == Opcode.MOVE_RESULT_OBJECT && method(code.ins.get(root - 1)) != null, "row item loop");
        MethodReference next = method(code.ins.get(root - 1)); int receiver = Code.arguments(code.ins.get(root - 1)).get(0);
        if (next.getName().equals("next") && next.getDefiningClass().equals("Ljava/util/Iterator;")) {
            int iterator = code.call(root - 1, receiver);
            require(iterator > 0 && method(code.ins.get(iterator)).getName().equals("iterator"), "row item iterator");
            int list = Code.arguments(code.ins.get(iterator)).get(0);
            require(method(code.ins.get(iterator)).getDefiningClass().equals(ITERABLE) || method(code.ins.get(iterator)).getDefiningClass().equals(LIST), "row item list type");
            require(code.writes(iterator + 1, list) || !code.liveAfter(iterator, list), "row item list used after its loop started");
            require(code.origins(iterator, id).equals(Set.of(sel)), "row app at the item loop");
            plan.insert(m, iterator, call(EXTENSION, "rowItems1110", List.of(ITERABLE, OBJECT), ITERABLE, list, id), result(true, list));
            return;
        }
        String array = "Ljava/util/ArrayList;"; require(next.getName().equals("get") && next.getDefiningClass().equals(array), "row item loop shape");
        var lists = code.origins(root - 1, receiver); List<Integer> sizes = new ArrayList<>();
        for (int n : code.calls(r -> r.toString().equals(array + "->size()I"))) if (code.origins(n, Code.arguments(code.ins.get(n)).get(0)).equals(lists)) sizes.add(n);
        int size = unique(sizes, "row item count"), list = Code.arguments(code.ins.get(size)).get(0);
        require(code.origins(size, id).equals(Set.of(sel)), "row app at the item loop");
        // Everything that still sees this list must be the loop itself.
        for (int n = 0; n < code.ins.size(); n++) for (int r : code.reads(n)) if (n != size && n != root - 1 && !code.ins.get(n).getOpcode().name.startsWith("move") && !Collections.disjoint(code.origins(n, r), lists))
            require(method(code.ins.get(n)) != null && (method(code.ins.get(n)).getName().equals("add") || method(code.ins.get(n)).getName().equals("<init>")), "row item list used outside its loop");
        plan.insert(m, size, call(EXTENSION, "rowItems", List.of(array, OBJECT), array, list, id), result(true, list));
    }
    private void option(Method sources) {
        Code code = dex.code(sources); List<Integer> made = code.calls(r -> r.getName().equals("<init>") && signature(r, "V", "I", STRING, STRING, "Z"));
        int at = unique(made, "app source option constructor"); MethodReference init = method(code.ins.get(at)); int key = code.call(at, Code.arguments(code.ins.get(at)).get(2));
        require(key >= 0 && method(code.ins.get(key)).getName().equals("getKey"), "app source option id");
        Method body = dex.method(init); require(body != null, "app source option constructor body"); Code b = dex.code(body); List<FieldReference> ids = new ArrayList<>();
        for (int n = 0; n < b.ins.size(); n++) if (b.ins.get(n).getOpcode() == Opcode.IPUT_OBJECT && b.fromParameter(n, Code.a(b.ins.get(n)), 1)) ids.add(field(b.ins.get(n)));
        dex.bind(init); bind("a.gt4", dex.bind(init.getDefiningClass())); bind("optionId", dex.bind(unique(ids, "app source option id field")));
    }

    private void filter() {
        Method m = filter(dex); Code code = dex.code(m); plan.roles.put("filter", m); List<Integer> found = new ArrayList<>(), keys = new ArrayList<>();
        for (int n : code.calls(r -> r.toString().equals("Ljava/util/Set;->contains(Ljava/lang/Object;)Z"))) {
            int load = code.origin(n, Code.arguments(code.ins.get(n)).get(1));
            if (load >= 0 && itemOwner.toString().equals(String.valueOf(field(code.ins.get(load))))) found.add(n);
        }
        int at = unique(found, "disabled app test in the media row filter"); var a = Code.arguments(code.ins.get(at)); int load = code.origin(at, a.get(1)), object = Code.b(code.ins.get(load));
        require(code.fromParameter(at, a.get(0), 3), "disabled apps parameter"); code.sameValue(load, at, object, "item at the disabled app test");
        plan.replace(m, at, call(EXTENSION, "disabled", List.of(SET, OBJECT), "Z", a.get(0), object));
        for (int n : code.calls(r -> r.toString().equals("Ljava/util/HashSet;->add(Ljava/lang/Object;)Z"))) {
            int key = code.origin(n, Code.arguments(code.ins.get(n)).get(1)); FieldReference f = key < 0 ? null : field(code.ins.get(key));
            if (f != null && f.getDefiningClass().equals(item) && f.getType().equals(STRING)) keys.add(key);
        }
        bind("itemKey", dex.bind(field(code.ins.get(unique(keys, "item identity key")))));
    }

    private void reader() {
        Method m = unique(dex.select(x -> isStatic(x) && parameters(x).equals(List.of(CONTEXT, "Landroid/net/Uri;", "I", "Ljava/lang/Long;"))
            && MonetPremiumPatch.instructions(x).stream().anyMatch(i -> "last_playback_position_millis".equals(string(i)))), "preview program reader");
        plan.roles.put("reader", m); bind("reader", dex.bind(m)); bind("readerItems", dex.bind(dex.uniqueField(m.getReturnType(), "Ljava/util/ArrayList;", "preview program list")));
        plan.insert(m, 0, entry(EXTENSION, "reader", List.of(CONTEXT, OBJECT, "I", OBJECT), dex.code(m).parameter(0)));
        Method convert = unique(dex.select(x -> isStatic(x) && x.getReturnType().equals(item) && parameters(x).size() == 5 && parameters(x).subList(2, 5).equals(List.of(LIST, "J", MAP))), "preview program converter");
        String program = parameters(convert).get(0), labels = parameters(convert).get(1);
        bind("converter", dex.bind(convert)); bind("a.pt5", dex.bind(program)); bind("a.do4", dex.bind(labels)); dex.bind(new ImmutableMethodReference(labels, "<init>", List.of(CONTEXT), "V"));
        bind("programArtwork", dex.bind(dex.uniqueField(program, LIST, "preview program artwork")));
        Method group = unique(dex.select(x -> isStatic(x) && signature(x, LIST, LIST) && MonetPremiumPatch.instructions(x).stream().anyMatch(i -> "__unknown__".equals(string(i)))
            && MonetPremiumPatch.instructions(x).stream().anyMatch(i -> field(i) != null && field(i).getDefiningClass().equals(program))), "preview program grouping");
        plan.roles.put("programs", group); Set<String> owners = new TreeSet<>(), ids = new TreeSet<>(); Map<String,FieldReference> fields = new HashMap<>();
        for (Instruction i : MonetPremiumPatch.instructions(group)) { FieldReference f = field(i); if (f == null || !f.getDefiningClass().equals(program)) continue;
            fields.put(f.toString(), f); if (i.getOpcode() == Opcode.IGET_OBJECT && f.getType().equals(STRING)) owners.add(f.toString()); if (i.getOpcode() == Opcode.IGET_WIDE) ids.add(f.toString()); }
        bind("programOwner", dex.bind(fields.get(unique(owners, "preview program app")))); bind("programChannel", dex.bind(fields.get(unique(ids, "preview program channel id"))));
        plan.insert(group, 0, entry(EXTENSION, "programs", List.of(LIST), dex.code(group).parameter(0)));
    }
    private static BuilderInstruction entry(String owner, String name, List<String> args, int start) {
        return new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, start, args.size(), new ImmutableMethodReference(owner, name, args, "V"));
    }

    /** The getter returns packages.first() for app rows and null otherwise; only the app id is translated. */
    private void owner() {
        Code code = dex.code(owner); List<Integer> returns = new ArrayList<>(); plan.roles.put("owner", owner);
        for (int n = 0; n < code.ins.size(); n++) if (code.ins.get(n).getOpcode() == Opcode.RETURN_OBJECT && !Integer.valueOf(0).equals(code.constant(n, Code.a(code.ins.get(n))))) returns.add(n);
        int at = unique(returns, "row app result"), register = Code.a(code.ins.get(at)), first = code.call(at, register);
        require(first >= 0, "first package of the row"); int list = code.origin(first, Code.arguments(code.ins.get(first)).get(0));
        require(list >= 0 && packages.toString().equals(String.valueOf(field(code.ins.get(list)))), "row app read from its package list");
        plan.insert(owner, at, call(EXTENSION, "owner", List.of(STRING), STRING, register), result(true, register));
    }

    /** MediaPreviewState(recommendations=...) -> constructor parameter -> transform field -> combined flow slot. */
    private void flow() {
        Method text = dex.labelled("MediaPreviewState(continueWatching="); String state = text.getDefiningClass();
        FieldReference target = dex.labelledField(text, "recommendations", LIST); List<Object[]> found = new ArrayList<>();
        for (Method m : dex.select(x -> !isStatic(x) && !x.getDefiningClass().equals(state) && MonetPremiumPatch.instructions(x).stream().anyMatch(i -> i.getOpcode() == Opcode.NEW_INSTANCE && state.equals(type(i))))) {
            Code code = dex.code(m);
            for (int at : code.calls(r -> r.getName().equals("<init>") && r.getDefiningClass().equals(state))) {
                Method init = dex.method(method(code.ins.get(at))); if (init == null) continue; Code body = dex.code(init); int position = -1;
                for (int n = 0; n < body.ins.size(); n++) if (target.toString().equals(String.valueOf(field(body.ins.get(n))))) for (int p = 0; p < parameters(init).size(); p++) if (body.fromParameter(n, Code.a(body.ins.get(n)), p)) position = p;
                if (position < 0) continue; int load = code.origin(at, Code.declared(code.ins.get(at)).get(position)); FieldReference own = load < 0 ? null : field(code.ins.get(load));
                if (own != null && own.getDefiningClass().equals(m.getDefiningClass()) && own.getType().equals(LIST)) found.add(new Object[]{m.getDefiningClass(), own});
            }
        }
        Object[] transform = unique(found, "media preview combine transform"); String type = (String) transform[0]; FieldReference input = (FieldReference) transform[1];
        Set<Integer> slots = new TreeSet<>();
        for (Method m : dex.select(x -> x.getDefiningClass().equals(type) && !isStatic(x))) { Code code = dex.code(m);
            for (int n = 0; n < code.ins.size(); n++) if (code.ins.get(n).getOpcode() == Opcode.IPUT_OBJECT && input.toString().equals(field(code.ins.get(n)).toString()))
                for (int p = 0; p < parameters(m).size(); p++) if (code.fromParameter(n, Code.a(code.ins.get(n)), p)) slots.add(p); }
        int slot = unique(slots, "recommendations slot of the combine transform");
        List<Object[]> stores = new ArrayList<>();
        for (Method m : dex.select(x -> !x.getDefiningClass().equals(type) && MonetPremiumPatch.instructions(x).stream().anyMatch(i -> i.getOpcode() == Opcode.NEW_INSTANCE && type.equals(MonetBytecode.type(i))))) {
            Code code = dex.code(m);
            for (int at : code.calls(r -> r.getName().equals("<init>") && !r.getDefiningClass().equals(type))) {
                var args = Code.arguments(code.ins.get(at)); boolean uses = false; int array = -1;
                for (int k = 1; k < args.size(); k++) { uses |= type.equals(code.created(at, args.get(k))); int d = code.origin(at, args.get(k)); if (d >= 0 && code.ins.get(d).getOpcode() == Opcode.NEW_ARRAY) array = d; }
                if (!uses || array < 0) continue;
                for (int n = 0; n < code.ins.size(); n++) if (code.ins.get(n).getOpcode() == Opcode.APUT_OBJECT && code.origin(n, Code.b(code.ins.get(n))) == array
                    && Integer.valueOf(slot).equals(code.constant(n, ((ThreeRegisterInstruction) code.ins.get(n)).getRegisterC()))) stores.add(new Object[]{m, n, MonetBytecode.type(code.ins.get(array)).substring(1)});
            }
        }
        Object[] store = unique(stores, "recommendations flow in the media preview combine"); Method m = (Method) store[0]; int at = (int) store[1]; String flow = (String) store[2]; Code code = dex.code(m);
        plan.roles.put("model", m); bind("a.in1", dex.bind(flow));
        var aput = (ThreeRegisterInstruction) code.ins.get(at); int source = aput.getRegisterA(), array = aput.getRegisterB(), position = aput.getRegisterC();
        if (!code.liveAfter(at, source) && source != array && source != position)
            plan.insert(m, at, call(EXTENSION, "wrap", List.of(OBJECT), OBJECT, source), result(true, source), cast(source, flow));
        else {
            int scratch = code.scratch(at, 1, 256, Set.of(source, array, position), -1);
            plan.replace(m, at, call(EXTENSION, "wrap", List.of(OBJECT), OBJECT, source), result(true, scratch), cast(scratch, flow), new BuilderInstruction23x(Opcode.APUT_OBJECT, scratch, array, position));
        }
        // Monet's own combine(flow, flow, flow, transform) and MutableStateFlow(value), both used by this constructor.
        Set<String> combines = new TreeSet<>(), factories = new TreeSet<>(); Map<String,MethodReference> references = new HashMap<>();
        for (Instruction i : code.ins) { MethodReference r = method(i); if (r == null || !i.getOpcode().name.startsWith("invoke-static")) continue; var p = parameters(r); references.put(r.toString(), r);
            if (p.size() == 4 && p.subList(0, 3).equals(List.of(flow, flow, flow)) && dex.assignable(r.getReturnType(), flow) && fourArguments(p.get(3)) != null) combines.add(r.toString());
            if (p.equals(List.of(OBJECT)) && dex.assignable(r.getReturnType(), flow) && setter(r.getReturnType()).size() == 1) factories.add(r.toString()); }
        MethodReference combine = references.get(unique(combines, "three flow combine")), factory = references.get(unique(factories, "state flow factory"));
        bind("combine", dex.bind(combine)); bind("a.mv1", dex.bind(parameters(combine).get(3))); bind("stateFlow", dex.bind(factory)); bind("stateFlowSet", dex.bind(setter(factory.getReturnType()).get(0)));
    }
    private Method fourArguments(String type) {
        ClassDef c = dex.classes.get(type); if (c == null || (c.getAccessFlags() & 0x200) == 0) return null;
        for (Method m : c.getMethods()) if (signature(m, OBJECT, OBJECT, OBJECT, OBJECT, OBJECT)) return m;
        return null;
    }
    /** MutableStateFlow.value setter: hands its argument to the class's own compare-and-set update. */
    private List<Method> setter(String type) {
        return dex.select(m -> {
            if (!m.getDefiningClass().equals(type) || isStatic(m) || !signature(m, "V", OBJECT)) return false; Code code = dex.code(m);
            for (int n : code.calls(r -> r.getDefiningClass().equals(type) && signature(r, "Z", OBJECT, OBJECT))) {
                var a = Code.arguments(code.ins.get(n)); if (Integer.valueOf(0).equals(code.constant(n, a.get(1))) && code.origins(n, a.get(2)).contains(-2 - code.parameter(0))) return true; }
            return false;
        });
    }

    /** Content picker: the generic single choice list whose callback stores the row's mode or channel. */
    private void picker() {
        List<Object[]> found = new ArrayList<>();
        for (Method m : dex.select(x -> parameters(x).contains(row) && parameters(x).contains(actions))) {
            Code code = dex.code(m);
            for (int at : code.calls(r -> r.getReturnType().equals("V") && Collections.frequency(parameters(r), LIST) == 1 && Collections.frequency(parameters(r), OBJECT) == 1 && Collections.frequency(parameters(r), SET) == 2)) {
                var args = Code.declared(code.ins.get(at));
                for (int p = 0; p < args.size(); p++) { String made = parameters(method(code.ins.get(at))).get(p).startsWith("L") ? code.remembered(at, args.get(p)) : null; if (made != null && contentAction(made)) found.add(new Object[]{m, at, p, made}); }
            }
        }
        Object[] match = unique(found, "content picker"); Method m = (Method) match[0]; int at = (int) match[1], select = (int) match[2]; String callback = (String) match[3];
        Code code = dex.code(m); MethodReference generic = method(code.ins.get(at)); var types = parameters(generic); var args = Code.declared(code.ins.get(at)); plan.roles.put("picker", m);
        require(code.ins.get(at).getOpcode() == Opcode.INVOKE_STATIC_RANGE, "content picker call"); bind("generic", dex.bind(generic));
        bind("callbackActions", dex.bind(dex.uniqueField(callback, actions, "content action target"))); bind("callbackRow", dex.bind(dex.uniqueField(callback, STRING, "content action row id")));
        String action = types.get(select); int options = types.indexOf(LIST), selected = options + 1; require(types.get(selected).equals(OBJECT), "selected content option");
        String label = types.get(selected + 1); List<Integer> labels = new ArrayList<>(), others = new ArrayList<>(), numbers = new ArrayList<>(), clicks = new ArrayList<>();
        for (int p = 0; p < types.size(); p++) {
            String t = types.get(p); if (t.equals(label)) labels.add(p); else if (t.equals(action) && p != select) others.add(p); else if (t.equals("I")) numbers.add(p); else if (!t.equals("Z") && !t.startsWith("L")) throw new Unsupported("content picker argument " + t);
        }
        require(labels.size() == 2 && labels.get(0) == selected + 1, "content labels"); require(!numbers.isEmpty() && numbers.get(numbers.size() - 1) == types.size() - 1, "content picker flags");
        // Of the remaining callbacks only the list key extractor is present; it must return catalog ids unchanged.
        List<Integer> present = new ArrayList<>(); for (int p : others) if (!Integer.valueOf(0).equals(code.constant(at, args.get(p)))) present.add(p);
        int key = unique(present, "content list key function");
        bind("a.lv1", dex.bind(label)); bind("a.wu1", dex.bind(action));
        bind("pickerRoles", options + "," + selected + "," + labels.get(0) + "," + labels.get(1) + "," + key + "," + select);
        StringBuilder names = new StringBuilder(); for (String t : types) names.append(names.length() == 0 ? "" : ",").append(t.equals("I") ? "int" : t.equals("Z") ? "boolean" : name(t)); bind("genericTypes", names.toString());
        // Everything else must be absent or handed over unchanged from the enclosing screen (dismiss, composer).
        for (int p = 0; p < types.size(); p++) if (app(types.get(p)) && !types.get(p).equals(label) && !types.get(p).equals(action))
            require(Integer.valueOf(0).equals(code.constant(at, args.get(p))) || parameters(m).contains(types.get(p)), "content picker argument " + types.get(p));
        StringBuilder flags = new StringBuilder(); for (int p : numbers.subList(0, numbers.size() - 1)) flags.append(flags.length() == 0 ? "" : ",").append(p); bind("pickerFlags", flags.toString());
        wrappers(code);
        int position = parameters(m).indexOf(row), register = code.parameter(position); require(code.definitions(at, register).equals(Set.of(Code.ENTRY)), "row parameter at the content picker");
        plan.replace(m, at, entry(EXTENSION, "preparePicker", List.of(OBJECT), register), new BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE,
            ((RegisterRangeInstruction) code.ins.get(at)).getStartRegister(), ((RegisterRangeInstruction) code.ins.get(at)).getRegisterCount(), adapter(types)));
    }
    /** The callback class holds the row actions and row id and updates both the mode and the channel. */
    private boolean contentAction(String type) {
        ClassDef c = dex.classes.get(type); if (c == null) return false; boolean target = false, id = false, modes = false, channels = false;
        for (Field f : c.getFields()) { target |= f.getType().equals(actions); id |= f.getType().equals(STRING); }
        if (target && id) for (Method m : c.getMethods()) for (Instruction i : MonetPremiumPatch.instructions(m)) { FieldReference f = field(i); if (f == null) continue; modes |= f.getType().equals(mode); channels |= f.getType().equals(channel); }
        return modes && channels;
    }
    private void wrappers(Code code) {
        Set<String> modes = new TreeSet<>(), channels = new TreeSet<>();
        for (int n : code.calls(r -> r.getName().equals("<init>"))) { MethodReference r = method(code.ins.get(n)); if (signature(r, "V", mode)) { modes.add(r.getDefiningClass()); dex.bind(r); } if (signature(r, "V", channel, STRING)) channels.add(r.getDefiningClass()); }
        String wrapped = unique(modes, "content mode option"), channelOption = unique(channels, "native channel option");
        bind("a.wr4", dex.bind(wrapped)); bind("a.vr4", dex.bind(channelOption)); bind("optionChannel", dex.bind(dex.uniqueField(channelOption, channel, "native channel of its option")));
    }
    /** One runtime entry with exactly the native picker's shape; it only boxes the arguments into an array. */
    private MethodReference adapter(List<String> types) {
        List<String> shape = new ArrayList<>(); for (String t : types) shape.add(t.equals("Z") || t.equals("I") ? t : OBJECT);
        List<ImmutableInstruction> code = new ArrayList<>(); int locals = 3, words = types.size();
        code.add(new ImmutableInstruction21s(Opcode.CONST_16, 0, words)); code.add(new ImmutableInstruction22c(Opcode.NEW_ARRAY, 1, 0, new ImmutableTypeReference("[" + OBJECT)));
        for (int p = 0; p < words; p++) {
            String t = shape.get(p); int from = locals + p; code.add(new ImmutableInstruction21s(Opcode.CONST_16, 0, p));
            if (t.equals(OBJECT)) code.add(new ImmutableInstruction22x(Opcode.MOVE_OBJECT_FROM16, 2, from));
            else {
                String box = t.equals("Z") ? "Ljava/lang/Boolean;" : "Ljava/lang/Integer;";
                code.add(new ImmutableInstruction3rc(Opcode.INVOKE_STATIC_RANGE, from, 1, new ImmutableMethodReference(box, "valueOf", List.of(t), box))); code.add(new ImmutableInstruction11x(Opcode.MOVE_RESULT_OBJECT, 2));
            }
            code.add(new ImmutableInstruction23x(Opcode.APUT_OBJECT, 2, 1, 0));
        }
        code.add(new ImmutableInstruction35c(Opcode.INVOKE_STATIC, 1, 1, 0, 0, 0, 0, new ImmutableMethodReference(EXTENSION, PICKER_ENTRY, List.of("[" + OBJECT), "V"))); code.add(new ImmutableInstruction10x(Opcode.RETURN_VOID));
        List<ImmutableMethodParameter> parameters = new ArrayList<>(); for (String t : shape) parameters.add(new ImmutableMethodParameter(t, Set.of(), null));
        Method m = new ImmutableMethod(EXTENSION, "contentPickerNative", parameters, "V", 9, Set.of(), Set.of(), new ImmutableMethodImplementation(locals + words, code, List.of(), List.of()));
        plan.added.add(m); return ImmutableMethodReference.of(m);
    }

    /** Row summary: without a channel name, the text resource chosen from the row's mode. */
    private void header() {
        List<Object[]> found = new ArrayList<>();
        for (Method m : dex.select(x -> true)) {
            boolean modes = false, channels = false; for (Instruction i : MonetPremiumPatch.instructions(m)) { String f = String.valueOf(field(i)); modes |= f.equals(modeField.toString()); channels |= f.equals(channelField.toString()); }
            if (!modes || !channels) continue; Code code = dex.code(m);
            for (int n = 0; n < code.ins.size(); n++) {
                if (code.ins.get(n).getOpcode() != Opcode.IGET_OBJECT || !modeField.toString().equals(field(code.ins.get(n)).toString())) continue;
                int branch = n - 1; while (branch >= 0 && !(code.ins.get(branch) instanceof OffsetInstruction) && !code.target(branch + 1)) branch--;
                if (branch < 0 || code.ins.get(branch).getOpcode() != Opcode.IF_NEZ) continue; int label = Code.a(code.ins.get(branch));
                for (int k = n + 1; k + 1 < code.ins.size(); k++) { MethodReference r = method(code.ins.get(k)); var p = r == null ? List.<String>of() : parameters(r);
                    if (r == null || !r.getReturnType().equals(STRING) || p.size() != 2 || !p.get(0).equals("I") || !app(p.get(1))) continue;
                    if (code.ins.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && Code.a(code.ins.get(k + 1)) == label && namedChannel(code, branch, label)) found.add(new Object[]{m, k + 2, label, n});
                    break; }
            }
        }
        Object[] match = unique(found, "content label of a media row"); Method m = (Method) match[0]; int at = (int) match[1], label = (int) match[2], load = (int) match[3]; Code code = dex.code(m);
        int register = Code.b(code.ins.get(load)); code.sameValue(load, at, register, "row object at its content label"); plan.roles.put("header", m);
        plan.insert(m, at, call(EXTENSION, "contentLabel", List.of(STRING, OBJECT), STRING, label, register), result(true, label));
    }
    /** The tested label is null or comes from the row's native channel. */
    private boolean namedChannel(Code code, int branch, int label) {
        for (int d : code.origins(branch, label)) if (d >= 0) { FieldReference f = field(code.ins.get(d)); if (f != null && f.getDefiningClass().equals(channel) && f.getType().equals(STRING)) return true; }
        return false;
    }

    private void activity() {
        for (String name : List.of("onResume", "onPause")) {
            Method m = unique(dex.select(x -> x.getDefiningClass().equals(ACTIVITY) && x.getName().equals(name) && signature(x, "V")), "MainActivity." + name);
            plan.roles.put(name, m); plan.insert(m, 0, entry(REFRESH, name.equals("onResume") ? "resume" : "pause", List.of(OBJECT), dex.code(m).firstParameter));
        }
    }
}
