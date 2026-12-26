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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Dex.*;

/** The board menu, sharing a pin and the inbox's updates. */
abstract class ShareRules extends ImageRules {
    ShareRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /** The extra a board screen puts its board id under. */
    static final String BOARD_ID_EXTRA = "com.pinterest.EXTRA_BOARD_ID";
    static final Set<String> BOARD_OPTIONS = Set.of("Edit", "Merge", "Archive", "Unarchive", "PreviewBoard");

    /**
     * The board menu. The board screen's presenter is the one class holding the board id extra that
     * builds the menu in an instance method taking nothing, with one static call answering the option
     * group (the class whose toString writes "OptionGroup(label="), into a class whose own builder
     * reads the board options enum. The menu hook goes right after that answer is moved into its
     * register, reached only from there, with the menu and an untouched this, and its answer replaces
     * the menu, cast back to the option group. Found in the clean target, never from the hook.
     */
    void boardMenu(Contract c) {
        String hook = c.strings.get(0);
        List<Method> groups = new ArrayList<>();
        for (Method m : clean.holding("OptionGroup(label=")) if (m.getName().equals("toString")) groups.add(m);
        Method described = unique(groups, "option group");
        boolean found = false;
        if (described != null) {
            String group = described.getDefiningClass();
            List<ClassDef> presenters = new ArrayList<>();
            List<Method> builders = new ArrayList<>();
            Map<Method, Integer> callAt = new HashMap<>();
            for (ClassDef cd : clean.classesHolding(BOARD_ID_EXTRA)) {
                if (AccessFlags.INTERFACE.isSet(cd.getAccessFlags())) continue;
                List<Method> own = menuBuilds(cd, group, callAt);
                if (!own.isEmpty()) {
                    presenters.add(cd);
                    builders.addAll(own);
                }
            }
            ClassDef presenter = uniqueClass(presenters, "board screen presenter");
            Method builder = presenter == null ? null : unique(builders, "board menu builder call");
            if (builder != null) {
                List<Instruction> was = instructions(builder);
                int call = callAt.get(builder), self = parameter(builder, -1);
                int menu = call + 2 < was.size() && was.get(call + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT ? firstRegister(was.get(call + 1)) : -1;
                boolean ready = menu >= 0 && menu != self;
                for (int at = 0; ready && at <= call + 1; at++) ready = !writes(was.get(at), self);
                if (!ready) fail("the board screen presenter " + builder + " no longer keeps its built menu beside an untouched this");
                Method m = actual(builder);
                List<Integer> sites = calls(m, hook, 1);
                if (ready && m != null && sites.size() == 1) {
                    List<Instruction> body = instructions(m);
                    int at = sites.get(0);
                    found = at == call + 2 && at + 3 < body.size() && arguments(body.get(at)).equals(List.of(menu, self))
                            && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == menu
                            && body.get(at + 2).getOpcode() == Opcode.CHECK_CAST && firstRegister(body.get(at + 2)) == menu
                            && group.equals(String.valueOf(reference(body.get(at + 2))))
                            && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 3, at + 2);
                    if (!found) fail(hook + " does not take the built board menu and this, in place, in " + m);
                    else remove(m, at, at + 3);
                }
            }
            found = boardPages(c, group) && found;
        }
        capability(c.callee, found);
    }

    static final String SHOW_BOARD_OPTIONS = "ShowBoardOptions(board=";

    /**
     * The board page's own menu, which no presenter builds. Each handler of the show-board-options
     * event (found by its toString, taken by its interface) that reads the event's board and builds
     * the board menu from it gets the board hook right after that read, on the board's register by
     * a range call, and the page menu hook right after the built menu is moved into its register,
     * with the menu and the handler's event bus, read from a field of its own and untouched since,
     * its answer cast back to the option group. False when any handler isn't hooked so.
     */
    boolean boardPages(Contract c, String group) {
        String boardHook = c.strings.get(1), menuHook = c.strings.get(2);
        List<Method> shown = new ArrayList<>();
        for (Method m : clean.holding(SHOW_BOARD_OPTIONS)) if (m.getName().equals("toString")) shown.add(m);
        Method described = unique(shown, "board page menu event");
        ClassDef event = described == null ? null : clean.classes.get(described.getDefiningClass());
        if (event == null) return false;
        List<Field> carried = new ArrayList<>();
        for (Field f : event.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags())) carried.add(f);
        if (carried.size() != 1) { fail("the board page menu event holds " + carried.size() + " fields, expected its board alone"); return false; }
        Field board = carried.get(0);
        Set<String> taken = new HashSet<>(event.getInterfaces());
        taken.add(event.getType());
        int pages = 0;
        boolean all = true;
        for (ClassDef owner : clean.classes.values()) for (Method h : owner.getMethods()) {
            if (h.getImplementation() == null || AccessFlags.STATIC.isSet(h.getAccessFlags()) || !h.getReturnType().equals("V")) continue;
            boolean takes = false;
            for (CharSequence p : h.getParameterTypes()) takes |= taken.contains(p.toString());
            if (!takes) continue;
            List<Instruction> was = instructions(h);
            int read = -1, reads = 0, call = -1, calls = 0;
            for (int at = 0; at < was.size(); at++) {
                Instruction i = was.get(at);
                if (i.getOpcode() == Opcode.IGET_OBJECT && reference(i) instanceof FieldReference f && f.getDefiningClass().equals(board.getDefiningClass())
                        && f.getName().equals(board.getName()) && f.getType().equals(board.getType())) { read = at; reads++; }
                if ((i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE) && reference(i) instanceof MethodReference r
                        && r.getReturnType().equals(group) && takesOptions(r) && boardBuilder(r.getDefiningClass(), group)) { call = at; calls++; }
            }
            if (reads == 0 || calls == 0) continue;
            pages++;
            if (reads != 1 || calls != 1 || read > call || call + 2 >= was.size() || was.get(call + 1).getOpcode() != Opcode.MOVE_RESULT_OBJECT) {
                fail("the board page menu handler " + h + " no longer reads its board once and keeps the menu built from it");
                all = false;
                continue;
            }
            int held = firstRegister(was.get(read)), menu = firstRegister(was.get(call + 1));
            // The event bus: registers the handler's own fields were read into before the build and kept until the hook.
            Set<Integer> buses = new HashSet<>();
            for (int at = 0; at < call; at++) {
                Instruction i = was.get(at);
                if (i.getOpcode() == Opcode.IGET_OBJECT && reference(i) instanceof FieldReference f && f.getDefiningClass().equals(h.getDefiningClass())) {
                    int into = firstRegister(i);
                    boolean kept = true;
                    for (int later = at + 1; later <= call + 1; later++) kept &= !writes(was.get(later), into);
                    if (kept) buses.add(into);
                }
            }
            Method m = actual(h);
            List<Integer> boards = calls(m, boardHook, 1), menus = calls(m, menuHook, 1);
            boolean hooked = false;
            if (m != null && boards.size() == 1 && menus.size() == 1) {
                List<Instruction> body = instructions(m);
                int b = boards.get(0), at = menus.get(0);
                List<Integer> passed = at < body.size() ? arguments(body.get(at)) : List.of();
                hooked = b == read + 1 && body.get(b).getOpcode() == Opcode.INVOKE_STATIC_RANGE && arguments(body.get(b)).equals(List.of(held))
                        && at == call + 3 && at + 3 < body.size() && passed.size() == 2 && passed.get(0) == menu && buses.contains(passed.get(1))
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == menu
                        && body.get(at + 2).getOpcode() == Opcode.CHECK_CAST && firstRegister(body.get(at + 2)) == menu
                        && group.equals(String.valueOf(reference(body.get(at + 2))))
                        && onlyFrom(m, b, b - 1) && onlyFrom(m, b + 1, b) && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 3, at + 2);
                if (hooked) {
                    remove(m, b, b + 1);
                    remove(m, at, at + 3);
                }
            }
            if (!hooked) fail(boardHook + " and " + menuHook + " do not take the board, the built menu and the event bus, in place, in " + m);
            all &= hooked;
        }
        if (pages == 0) fail("nothing builds the board page's menu from its event's board");
        return pages > 0 && all;
    }

    /**
     * Each instance method of [owner] taking nothing that makes a static call into a board menu
     * builder answering [group], once per call, with the call's index put in [callAt].
     */
    List<Method> menuBuilds(ClassDef owner, String group, Map<Method, Integer> callAt) {
        List<Method> out = new ArrayList<>();
        for (Method m : owner.getMethods()) {
            if (m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !descriptor(m).equals("()V")) continue;
            List<Instruction> body = instructions(m);
            for (int at = 0; at < body.size(); at++) {
                Instruction i = body.get(at);
                if ((i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE) && reference(i) instanceof MethodReference r
                        && r.getReturnType().equals(group) && takesOptions(r) && boardBuilder(r.getDefiningClass(), group)) {
                    out.add(m);
                    callAt.put(m, at);
                }
            }
        }
        return out;
    }

    /** True for a method taking a list of options and a Function1 handler first, as the option group builders do. */
    static boolean takesOptions(MethodReference r) {
        List<? extends CharSequence> p = r.getParameterTypes();
        return p.size() >= 2 && p.get(0).toString().equals("Ljava/util/List;") && p.get(1).toString().equals("Lkotlin/jvm/functions/Function1;");
    }

    /** True when [type] has a static method answering [group] from options that reads the board options enum. */
    boolean boardBuilder(String type, String group) {
        ClassDef owner = clean.classes.get(type);
        if (owner == null) return false;
        for (Method m : owner.getMethods()) {
            if (m.getImplementation() == null || !AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getReturnType().equals(group) || !takesOptions(m)) continue;
            for (Instruction i : instructions(m))
                if (i.getOpcode() == Opcode.SGET_OBJECT && reference(i) instanceof FieldReference f && f.getType().equals(f.getDefiningClass())
                        && boardOptions(f.getDefiningClass())) return true;
        }
        return false;
    }

    /** True for an enum with a constant for each of [BOARD_OPTIONS]. */
    boolean boardOptions(String type) {
        ClassDef options = clean.classes.get(type);
        if (options == null || !"Ljava/lang/Enum;".equals(options.getSuperclass())) return false;
        Set<String> names = new HashSet<>();
        for (Field f : options.getFields()) if (AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals(type)) names.add(f.getName());
        return names.containsAll(BOARD_OPTIONS);
    }

    static final String SENDABLE = "Lcom/pinterest/sendshare/model/SendableObject;";

    /** Pinterest's invite logger, as the patch finds it: (SendableObject, A, B, int, String, String)V on an instance. */
    static boolean inviteLogger(Method m) {
        if (m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getReturnType().equals("V")) return false;
        List<String> types = m.getParameterTypes().stream().map(Object::toString).toList();
        return types.size() == 6 && types.get(0).equals(SENDABLE) && types.get(3).equals("I")
                && types.get(4).equals("Ljava/lang/String;") && types.get(5).equals("Ljava/lang/String;")
                && types.subList(1, 3).stream().allMatch(t -> t.startsWith("L") && !t.startsWith("Ljava/") && !t.startsWith("Landroid/"));
    }

    static final String START_ACTIVITY = "Landroid/content/Context;->startActivity(Landroid/content/Intent;)V";

    /** A share straight to one app, as the patch finds it in the clean target: where it starts the app, and with what. */
    record DirectShare(Method method, int at, int shared, int url, int intent) {}

    /** An instance call to a method of the invite logger's shape, in any class. */
    static boolean inviteLoggerCall(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_VIRTUAL && i.getOpcode() != Opcode.INVOKE_VIRTUAL_RANGE || !(reference(i) instanceof MethodReference call)
                || !call.getReturnType().equals("V")) return false;
        List<String> types = call.getParameterTypes().stream().map(Object::toString).toList();
        return types.size() == 6 && types.get(0).equals(SENDABLE) && types.get(3).equals("I")
                && types.get(4).equals("Ljava/lang/String;") && types.get(5).equals("Ljava/lang/String;")
                && types.subList(1, 3).stream().allMatch(t -> t.startsWith("L") && !t.startsWith("Ljava/") && !t.startsWith("Landroid/"));
    }

    /** True when nothing reaches the instructions after [from], up to and including [to], but [from] and they themselves. */
    static boolean enteredOnlyFrom(FeatureFlow graph, int from, int to) {
        for (int k = 0; k < graph.normal.size(); k++) {
            for (int next : graph.normal.get(k)) if (next > from && next <= to && (k < from || k >= to)) return false;
            for (int next : graph.handlers.get(k)) if (next > from && next <= to) return false;
        }
        return true;
    }

    /**
     * The shares straight to one app in the clean target. Each is a method holding "invite_url"
     * that starts the app with an intent a static builder made, then passes the shared object and
     * the invite link to an instance call of the invite logger's shape. Nothing between the start
     * and that call is entered from elsewhere or writes either value, nothing between the builder
     * and the start writes the intent, and the start itself is reached only by falling through.
     * The three registers are distinct, and the intent's is at most v15.
     */
    List<DirectShare> directShares() {
        List<DirectShare> out = new ArrayList<>();
        for (Method m : clean.holding("invite_url")) {
            List<Instruction> body = instructions(m);
            FeatureFlow graph = new FeatureFlow(m);
            for (int start = 0; start < body.size(); start++) {
                Instruction call = body.get(start);
                if (call.getOpcode() != Opcode.INVOKE_VIRTUAL || !START_ACTIVITY.equals(String.valueOf(reference(call)))) continue;
                List<Integer> started = arguments(call);
                int log = -1;
                for (int k = start + 1; k < body.size() && log < 0; k++) if (inviteLoggerCall(body.get(k))) log = k;
                if (log < 0 || started.size() != 2) continue;
                List<Integer> logged = arguments(body.get(log));
                if (logged.size() != 7) continue;
                int shared = logged.get(1), url = logged.get(6), intent = started.get(1);
                // The intent is an app start's argument, so within v0 to v15. The shared object and
                // the link may sit higher (14.46.0's hx3.invoke keeps the link in v17); the patch
                // copies those into free locals first.
                if (intent > 15 || new HashSet<>(List.of(shared, url, intent)).size() != 3) continue;
                if (!enteredOnlyFrom(graph, start - 1, start) || !enteredOnlyFrom(graph, start, log)) continue;
                boolean written = false;
                for (int k = start + 1; k < log; k++) if (writes(body.get(k), shared) || writes(body.get(k), url)) written = true;
                if (written) continue;
                int made = -1;
                for (int k = start - 1; k >= 0 && made < 0; k--) if (writes(body.get(k), intent)) made = k;
                if (made < 1 || body.get(made).getOpcode() != Opcode.MOVE_RESULT_OBJECT || !enteredOnlyFrom(graph, made, start)) continue;
                Instruction builder = body.get(made - 1);
                if (builder.getOpcode() != Opcode.INVOKE_STATIC && builder.getOpcode() != Opcode.INVOKE_STATIC_RANGE
                        || !(reference(builder) instanceof MethodReference built) || !built.getReturnType().equals("Landroid/content/Intent;")) continue;
                out.add(new DirectShare(m, start, shared, url, intent));
            }
        }
        return out;
    }

    /**
     * Plain pin links. The invite logger is an instance method of a class holding "invite_url",
     * shaped (SendableObject, A, B, int, String, String)V, that a method of its own class holding
     * the string calls. Exactly one call in it builds the log event from (A, kind, B, id String,
     * int, String, String, ...), its kind and id each the result of a no-argument getter of the
     * untouched shared object right above it. The hook goes just in front of that call: the
     * logger's invite link parameter moved into a scratch local, then the hook with the call's
     * kind and id registers and the scratch. The scratch must be a local nothing in the clean
     * logger reads before writing, from the event call on, and the link parameter must still be
     * its argument there. The share straight to one app (see [directShares]) gets the second hook
     * right in front of its app start, with the shared object, link and intent registers, and
     * the two stubs it reads the shared object through call the log event's own getters. The
     * patch puts in both hooks or neither. Found in the clean target, never from the hooks.
     */
    void pinInvites(Contract c) {
        String hook = c.strings.get(0);
        List<Method> loggers = new ArrayList<>();
        for (Method caller : clean.holding("invite_url")) {
            ClassDef owner = clean.classes.get(caller.getDefiningClass());
            if (owner == null) continue;
            for (Instruction i : instructions(caller)) {
                if (!(reference(i) instanceof MethodReference call) || !call.getDefiningClass().equals(owner.getType())) continue;
                for (Method own : owner.getMethods())
                    if (inviteLogger(own) && own.toString().equals(call.toString()) && !loggers.contains(own)) loggers.add(own);
            }
        }
        // The patch leaves Plain pin links out of a build without exactly this shape, and so
        // expects nothing here: no flag and, through the unclaimed call check, no hook call.
        Method logger = loggers.size() == 1 ? loggers.get(0) : null;
        if (logger == null || clean.duplicates.contains(logger.toString()) || clean.duplicates.contains(logger.getDefiningClass())) {
            capability(c.callee, false);
            return;
        }
        List<Instruction> was = instructions(logger);
        List<String> types = logger.getParameterTypes().stream().map(Object::toString).toList();
        List<Integer> builds = new ArrayList<>();
        for (int at = 0; at < was.size(); at++) {
            if (!was.get(at).getOpcode().name().startsWith("INVOKE_") || !(reference(was.get(at)) instanceof MethodReference call)
                    || call.getReturnType().equals("V")) continue;
            List<String> p = call.getParameterTypes().stream().map(Object::toString).toList();
            if (p.size() >= 7 && p.get(0).equals(types.get(1)) && p.get(1).startsWith("L") && p.get(2).equals(types.get(2))
                    && p.subList(3, 7).equals(List.of("Ljava/lang/String;", "I", "Ljava/lang/String;", "Ljava/lang/String;"))) builds.add(at);
        }
        if (builds.size() != 1) { capability(c.callee, false); return; }
        int event = builds.get(0);
        Instruction call = was.get(event);
        int offset = call.getOpcode() == Opcode.INVOKE_STATIC || call.getOpcode() == Opcode.INVOKE_STATIC_RANGE ? 0 : 1;
        List<Integer> original = arguments(call);
        if (original.size() < offset + 7) { capability(c.callee, false); return; }
        int kind = original.get(offset + 1), id = original.get(offset + 3), url = parameter(logger, 5), sendable = parameter(logger, 0);
        String kindType = ((MethodReference) reference(call)).getParameterTypes().get(1).toString();
        FeatureFlow graph = new FeatureFlow(logger);
        java.util.function.IntPredicate entered = at -> {
            for (int k = 0; k < graph.normal.size(); k++)
                if (k != at - 1 && graph.normal.get(k).contains(at) || graph.handlers.get(k).contains(at)) return true;
            return false;
        };
        boolean shaped = kind <= 15 && id <= 15 && kind != id && !entered.test(event);
        String[] getters = new String[2];
        for (int register : new int[]{kind, id}) {
            int write = -1;
            for (int k = event - 1; k >= 0 && write < 0; k--) if (writes(was.get(k), register)) write = k;
            Instruction getter = write > 0 ? was.get(write - 1) : null;
            boolean ok = getter != null && was.get(write).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                    && getter.getOpcode() == Opcode.INVOKE_VIRTUAL && arguments(getter).equals(List.of(sendable))
                    && reference(getter) instanceof MethodReference read && read.getDefiningClass().equals(SENDABLE)
                    && read.getParameterTypes().isEmpty() && read.getReturnType().equals(register == kind ? kindType : "Ljava/lang/String;");
            for (int k = write; ok && k <= event; k++) if (entered.test(k)) ok = false;
            if (ok && reachedAfterWrite(graph, was, sendable, write - 1)) ok = false;
            if (ok) getters[register == kind ? 0 : 1] = String.valueOf(reference(getter));
            shaped &= ok;
        }
        // The link must still be the argument at the event call, along every path there.
        if (reachedAfterWrite(graph, was, url, event)) shaped = false;
        // And some local the hook's call can name must be free from the event call on.
        boolean free = false;
        for (int scratch = 0; scratch < Math.min(16, parameter(logger, -1)) && !free; scratch++)
            free = scratch != kind && scratch != id && unread(graph, was, event, scratch);
        if (!shaped || !free) { capability(c.callee, false); return; }
        List<DirectShare> shares = directShares();
        DirectShare share = shares.size() == 1 ? shares.get(0) : null;
        if (share == null || share.method().toString().equals(logger.toString()) || clean.duplicates.contains(share.method().toString())
                || clean.duplicates.contains(share.method().getDefiningClass())) {
            capability(c.callee, false);
            return;
        }

        Method m = actual(logger);
        List<Integer> sites = calls(m, hook, 1);
        boolean placed = false;
        if (m != null && sites.size() == 1) {
            int at = sites.get(0);
            List<Instruction> body = instructions(m);
            List<Integer> passed = arguments(body.get(at));
            int scratch = passed.size() == 3 ? passed.get(2) : -1;
            Instruction move = at > 0 ? body.get(at - 1) : null;
            placed = at == event + 1 && at + 1 < body.size() && move != null && move.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                    && ((TwoRegisterInstruction) move).getRegisterA() == scratch && ((TwoRegisterInstruction) move).getRegisterB() == url
                    && passed.equals(List.of(kind, id, scratch)) && scratch >= 0 && scratch < parameter(m, -1) && scratch <= 15
                    && String.valueOf(reference(body.get(at + 1))).equals(String.valueOf(reference(call)))
                    && arguments(body.get(at + 1)).equals(original)
                    && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 1, at) && (at - 1 == 0 || onlyFrom(m, at - 1, at - 2));
            if (!placed) fail(hook + " is not the invite link, kind and id passed right in front of the log event in " + m);
            else if (!unread(graph, was, event, scratch)) {
                fail(hook + " borrows v" + scratch + " in " + m + ", which the logger still reads after its log event");
                placed = false;
            }
            remove(m, at - 1, at + 1);
        }

        String direct = c.strings.get(1);
        Method sharer = actual(share.method());
        List<Integer> shareSites = calls(sharer, direct, 1);
        boolean shared = false;
        if (sharer != null && shareSites.size() == 1) {
            int at = shareSites.get(0), first = share.at();
            List<Instruction> body = instructions(sharer);
            List<Instruction> stock = instructions(share.method());
            Instruction start = stock.get(share.at());
            // A shared object or link above v15 is first copied into a local nothing reads from the
            // app start on, one move-object/from16 each, in that order; the hook names the copies.
            List<Integer> named = new ArrayList<>();
            boolean copied = true;
            int k = first;
            FeatureFlow shareGraph = new FeatureFlow(share.method());
            for (int from : new int[]{share.shared(), share.url()}) {
                if (from <= 15) { named.add(from); continue; }
                Instruction move = k < body.size() ? body.get(k) : null;
                int to = move != null && move.getOpcode() == Opcode.MOVE_OBJECT_FROM16 ? firstRegister(move) : -1;
                copied &= to >= 0 && ((TwoRegisterInstruction) move).getRegisterB() == from && to <= 15 && to < parameter(sharer, -1)
                        && to != share.intent() && to != share.shared() && to != share.url() && !named.contains(to)
                        && unread(shareGraph, stock, first, to);
                named.add(to);
                k++;
            }
            named.add(share.intent());
            shared = copied && at == k && at + 1 < body.size()
                    && arguments(body.get(at)).equals(named)
                    && START_ACTIVITY.equals(String.valueOf(reference(body.get(at + 1))))
                    && arguments(body.get(at + 1)).equals(arguments(start))
                    && onlyFrom(sharer, at + 1, at) && (first == 0 || onlyFrom(sharer, first, first - 1));
            for (int n = first + 1; shared && n <= at; n++) shared = onlyFrom(sharer, n, n - 1);
            if (!shared) fail(direct + " is not the shared object, invite link and intent passed right in front of the app start in " + sharer);
            remove(sharer, first, at + 1);
        }

        boolean stubs = false;
        if (placed && shared) {
            String own = BASE + "privacy/PlainPinLinks;->";
            List<Opcode> shape = List.of(Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT_OBJECT,
                    Opcode.RETURN_OBJECT, Opcode.CONST_4, Opcode.RETURN_OBJECT);
            Method kindStub = stub(own + "sharedKind(Ljava/lang/Object;)Ljava/lang/Object;", shape,
                    Arrays.asList(null, SENDABLE, getters[0], null, null, null, null));
            Method idStub = stub(own + "sharedId(Ljava/lang/Object;)Ljava/lang/String;", shape,
                    Arrays.asList(null, SENDABLE, getters[1], null, null, null, null));
            stubs = kindStub != null && idStub != null;
            for (Method read : Arrays.asList(kindStub, idStub)) {
                if (read == null) continue;
                List<Instruction> body = instructions(read);
                int input = parameter(read, 0);
                if (firstRegister(body.get(0)) != input || !flow(read).normal.get(0).contains(5) || !arguments(body.get(2)).equals(List.of(input))
                        || firstRegister(body.get(3)) != firstRegister(body.get(4)) || firstRegister(body.get(5)) != firstRegister(body.get(6))
                        || ((NarrowLiteralInstruction) body.get(5)).getNarrowLiteral() != 0) {
                    fail(read + " doesn't answer its input's getter, or null for none");
                    stubs = false;
                }
            }
        }
        capability(c.callee, placed && shared && stubs);
    }

    /**
     * The Inbox's Updates section. The feed is the class whose constructor holds the Updates
     * endpoint, and the presenter the one class with an instance field of that type and a void
     * one-argument method of the adder's name. In that method one read of the feed field is handed,
     * alone, to a void call right after it. The hook goes right before that call, reached only from
     * the read, and a yes jumps to the instruction after the call. Found in the clean target, never
     * from the hook.
     */
    void inboxUpdates(Contract c) {
        String hook = c.strings.get(0), endpoint = c.strings.get(1), adder = c.strings.get(2);
        List<Method> constructors = new ArrayList<>();
        for (Method m : clean.holding(endpoint)) if (m.getName().equals("<init>")) constructors.add(m);
        Method constructor = unique(constructors, "Inbox Updates feed");
        boolean found = false;
        if (constructor != null) {
            String feed = constructor.getDefiningClass();
            List<Method> adders = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) {
                if (cd.getType().startsWith(OWN)) continue;
                boolean holds = false;
                for (Field f : cd.getFields()) if (f.getType().equals(feed) && !AccessFlags.STATIC.isSet(f.getAccessFlags())) holds = true;
                if (holds) for (Method m : cd.getMethods()) if (m.getName().equals(adder) && m.getReturnType().equals("V")
                        && m.getParameterTypes().size() == 1 && m.getImplementation() != null) adders.add(m);
            }
            Method presenter = unique(adders, "Inbox presenter " + adder);
            List<Integer> adds = new ArrayList<>();
            List<Instruction> was = presenter == null ? List.of() : instructions(presenter);
            for (int at = 0; at + 1 < was.size(); at++) {
                Instruction read = was.get(at), add = was.get(at + 1);
                if (read.getOpcode() != Opcode.IGET_OBJECT || !(reference(read) instanceof FieldReference field) || !field.getType().equals(feed)) continue;
                if (add.getOpcode() != Opcode.INVOKE_VIRTUAL || !(reference(add) instanceof MethodReference call)
                        || !call.getReturnType().equals("V") || call.getParameterTypes().size() != 1) continue;
                if (arguments(add).size() == 2 && arguments(add).get(1) == firstRegister(read)) adds.add(at + 1);
            }
            if (presenter != null && adds.size() != 1) fail(presenter + " has " + adds.size() + " calls that add the Updates feed, expected 1");
            Method m = adds.size() == 1 ? actual(presenter) : null;
            List<Integer> sites = calls(m, hook, 1);
            if (m != null && sites.size() == 1) {
                int add = adds.get(0), at = sites.get(0);
                List<Instruction> body = instructions(m);
                Layout layout = new Layout(m.getImplementation());
                found = at == add && at + 4 < body.size() && arguments(body.get(at)).isEmpty()
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 2).getOpcode() == Opcode.IF_NEZ
                        && firstRegister(body.get(at + 1)) == firstRegister(body.get(at + 2))
                        && String.valueOf(reference(body.get(at + 3))).equals(String.valueOf(reference(was.get(add))))
                        && arguments(body.get(at + 3)).equals(arguments(was.get(add)))
                        && layout.addresses.get(at + 2) + ((OffsetInstruction) body.get(at + 2)).getCodeOffset() == layout.addresses.get(at + 4)
                        && onlyFrom(m, at, at - 1);
                if (!found) fail(hook + " does not skip only the call that adds Updates in " + m);
                else remove(m, at, at + 3);
            }
        }
        capability(c.callee, found);
    }
}
