package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Hold to repost. */
final class HoldToRepost {
    /** Hold to repost's extension class, its hook and the stubs the patch writes, and the strings Threads logs around the repost button. */
    static final String HOLD_TO_REPOST = "Lapp/morphe/extension/hushthreads/feed/HoldToRepost;->";
    static final String REPOST_HOLD = HOLD_TO_REPOST + "hold(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;ZZ)Z";
    static final String REPOST_MENU_MODEL = HOLD_TO_REPOST + "repostMenuModel(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;";
    static final String REPOST_POST = HOLD_TO_REPOST + "post(Ljava/lang/Object;)Ljava/lang/Object;";
    static final String REPOST_ASKS_FIRST = HOLD_TO_REPOST + "asksFirst(Ljava/lang/Object;)Z";
    static final String REPOST_OFFERED = HOLD_TO_REPOST + "offeredRow(Ljava/lang/Object;)Ljava/lang/Object;";
    static final String REPOST_WITH = HOLD_TO_REPOST + "repostWith(Ljava/lang/Object;)V";
    static final String REPOST_OPEN_MENU = HOLD_TO_REPOST + "openMenu(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Z)V";
    static final List<String> REPOST_STUBS = List.of(REPOST_MENU_MODEL, REPOST_POST, REPOST_ASKS_FIRST, REPOST_OFFERED,
            REPOST_WITH, REPOST_OPEN_MENU);
    static final String REPOST_BUTTON_TAP = "barcelona_organic_repost_button_tap", REPOST_QUOTE = "quote",
            REPOST_MENU_TAP = "barcelona_organic_repost_tap", REPOST_MENU_ROW = "repost_menu_repost_button";
    static final String POST_REPOSITORY = "Lcom/instagram/barcelona/feed/post/data/PostRepository;";

    /**
     * What Hold to repost reads, found as the patch finds it: the repost button's handler [tap], the
     * one method logging the button's tap; its [hold] beside it, taking the tap's kind, three
     * Strings and two flags and logging a quote; the repost menu's [model], the class logging a tap
     * on its Repost row; the model's [repost], its one static taking the model alone that calls the
     * post repository; and the menu's [factory], the class the menu's function builds whose one
     * no-argument method, [create], makes a model, with [factoryInit], the constructor the menu
     * builds it with (Redex can drop a trivial one, leaving Object's; 459's takes the factory's
     * fields).
     */
    record RepostSites(Method tap, Method hold, String model, Method repost, String factory, String factoryInit,
            Method create) {}

    static RepostSites featureRepostSites(Map<String, List<Method>> clean) {
        Method tap = featureOne(featureHolders(clean, REPOST_BUTTON_TAP), "the repost button's handler logging \"" + REPOST_BUTTON_TAP + "\",");
        List<String> types = featureParams(tap);
        requireFeature(!AccessFlags.STATIC.isSet(tap.getAccessFlags()) && tap.getReturnType().equals("V") && types.size() == 10
                && types.subList(0, 2).stream().allMatch(t -> t.startsWith("L") && !t.equals(FEATURE_STRING))
                && types.subList(2, 7).stream().allMatch(FEATURE_STRING::equals) && types.subList(7, 10).stream().allMatch("Z"::equals),
                featureSig(tap) + " isn't the tap's (kind, repost snapshot, five Strings, three booleans) void method");
        List<String> holdTypes = List.of(types.get(0), FEATURE_STRING, FEATURE_STRING, FEATURE_STRING, "Z", "Z");
        Method hold = featureTarget(clean, m -> m.getDefiningClass().equals(tap.getDefiningClass()) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(holdTypes) && holds(m, REPOST_QUOTE), "the repost button's hold");
        Set<String> models = new TreeSet<>();
        for (Method m : featureHolders(clean, REPOST_MENU_TAP)) models.add(m.getDefiningClass());
        String model = featureOne(new ArrayList<>(models), "the repost menu's model, the class logging \"" + REPOST_MENU_TAP + "\",");
        Method repost = featureTarget(clean, m -> m.getDefiningClass().equals(model) && AccessFlags.STATIC.isSet(m.getAccessFlags())
                && m.getReturnType().equals("V") && featureParams(m).equals(List.of(model))
                && instructions(m).stream().anyMatch(i -> reference(i).startsWith(POST_REPOSITORY + "->")), "the repost model's repost");
        // Keyed by the built class and the constructor the sheet calls on it, as the patch tells them apart.
        Map<List<String>, Method> factories = new HashMap<>();
        for (Method sheet : featureHolders(clean, REPOST_MENU_ROW)) {
            List<Instruction> code = instructions(sheet);
            for (int at = 0; at < code.size(); at++) {
                Instruction i = code.get(at);
                if (i.getOpcode() != Opcode.NEW_INSTANCE) continue;
                List<Method> creators = new ArrayList<>();
                for (ClassDef cd : CLEAN_CLASSES.getOrDefault(reference(i), List.of())) for (Method m : cd.getMethods()) {
                    if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getParameterTypes().isEmpty() && m.getReturnType().startsWith("L") && instructions(m).stream()
                            .anyMatch(x -> x.getOpcode() == Opcode.NEW_INSTANCE && reference(x).equals(model))) creators.add(m);
                }
                if (creators.size() != 1) continue;
                // The first constructor called on the new object or a copy still holding it: 459's
                // sheet copies it into a range first.
                Set<Integer> holders = new HashSet<>(List.of(registerA(i)));
                String init = null;
                for (int next = at + 1; next < code.size() && init == null; next++) {
                    Instruction call = code.get(next);
                    if ((call.getOpcode() == Opcode.INVOKE_DIRECT || call.getOpcode() == Opcode.INVOKE_DIRECT_RANGE)
                            && !callRegisters(call).isEmpty() && holders.contains(callRegisters(call).get(0))
                            && reference(call).contains("-><init>(")) {
                        init = reference(call);
                    } else if (call instanceof OneRegisterInstruction one && call.getOpcode().setsRegister()) {
                        boolean copied = (call.getOpcode() == Opcode.MOVE_OBJECT || call.getOpcode() == Opcode.MOVE_OBJECT_FROM16
                                || call.getOpcode() == Opcode.MOVE_OBJECT_16) && holders.contains(((TwoRegisterInstruction) call).getRegisterB());
                        if (copied) holders.add(one.getRegisterA()); else holders.remove(one.getRegisterA());
                    }
                }
                if (init == null) continue;
                factories.put(List.of(reference(i), init), creators.get(0));
            }
        }
        List<String> factory = featureOne(new ArrayList<>(factories.keySet()), "the factory the repost menu builds its model with,");
        return new RepostSites(tap, hold, model, repost, factory.get(0), factory.get(1), factories.get(factory));
    }

    /**
     * Whether the model stub builds the factory the way the patch writes it: the handler's two reads
     * and the factory made, then through 458 the constructor taking nothing and three stores into the
     * factory, one of them the id, and on 459 one load per constructor argument into the registers
     * after the factory's (the id and the two reads once each, everything else null, zero or false)
     * and the constructor over that range; then the factory's create, answered.
     */
    static boolean featureRepostModelBuilt(List<Instruction> model, Method stub, String handler, RepostSites sites) {
        if (model.size() < 8 || model.get(0).getOpcode() != Opcode.CHECK_CAST || !reference(model.get(0)).equals(handler)) return false;
        for (int n = 1; n <= 2; n++) {
            if (model.get(n).getOpcode() != Opcode.IGET_OBJECT || !reference(model.get(n)).startsWith(handler + "->")) return false;
        }
        if (model.get(3).getOpcode() != Opcode.NEW_INSTANCE || !reference(model.get(3)).equals(sites.factory())) return false;
        int built = registerA(model.get(3)), id = featureParameterRegister(stub, 1);
        String init = sites.factoryInit();
        List<String> takes = new ArrayList<>();
        String inside = init.substring(init.indexOf('(') + 1, init.indexOf(')'));
        for (int at = 0; at < inside.length(); ) {
            int end = at;
            while (inside.charAt(end) == '[') end++;
            end = inside.charAt(end) == 'L' ? inside.indexOf(';', end) + 1 : end + 1;
            takes.add(inside.substring(at, end));
            at = end;
        }
        int call;
        if (takes.isEmpty()) {
            if (model.size() != 11 || model.get(4).getOpcode() != Opcode.INVOKE_DIRECT || !reference(model.get(4)).equals(init)
                    || !callRegisters(model.get(4)).equals(List.of(built))) return false;
            List<Integer> stored = new ArrayList<>();
            for (int n = 5; n < 8; n++) {
                if (model.get(n).getOpcode() != Opcode.IPUT_OBJECT || !reference(model.get(n)).startsWith(sites.factory() + "->")) return false;
                stored.add(registerA(model.get(n)));
            }
            if (!stored.contains(id)) return false;
            call = 8;
        } else {
            Map<Integer, Integer> sources = new HashMap<>();
            int register = built + 1;
            for (int p = 0; p < takes.size(); p++) {
                Instruction load = model.get(4 + p);
                if (registerA(load) != register) return false;
                if (load.getOpcode() == Opcode.MOVE_OBJECT_FROM16) {
                    sources.merge(((TwoRegisterInstruction) load).getRegisterB(), 1, Integer::sum);
                } else if (!(load.getOpcode() == Opcode.CONST_16 || load.getOpcode() == Opcode.CONST_4 || load.getOpcode() == Opcode.CONST_WIDE_16)
                        || ((WideLiteralInstruction) load).getWideLiteral() != 0) {
                    return false;
                }
                register += slots(takes.get(p));
            }
            if (!sources.equals(Map.of(id, 1, registerA(model.get(1)), 1, registerA(model.get(2)), 1))) return false;
            Instruction construct = model.get(4 + takes.size());
            List<Integer> range = new ArrayList<>();
            for (int r = built; r < register; r++) range.add(r);
            if (construct.getOpcode() != Opcode.INVOKE_DIRECT_RANGE || !reference(construct).equals(init) || !callRegisters(construct).equals(range)) {
                return false;
            }
            call = 5 + takes.size();
            if (model.size() != call + 3) return false;
        }
        return model.get(call).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(model.get(call)).equals(featureSig(sites.create()))
                && callRegisters(model.get(call)).equals(List.of(built))
                && model.get(call + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && model.get(call + 2).getOpcode() == Opcode.RETURN_OBJECT;
    }

    /**
     * Hold to repost asks first thing in the repost button's hold, with the handler, the kind, the
     * post's id and the two flags copied into v0 to v4, and returns when the extension takes the
     * hold; nothing else in the host asks. The stubs it writes call what it found: the factory's
     * model, the model's own post and ask-first flag, the model's repost, and the handler's tap.
     */
    static void featureHoldToRepost(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        RepostSites sites = featureRepostSites(clean);
        Method hold = sites.hold();
        String signature = featureSig(hold);
        System.out.println("[diff] threads-feature holdToRepost: the hold is " + signature + ", the model " + sites.model());
        // this, the kind, the post's id, whether Threads quotes, and the permalink flag.
        int[] copied = {-1, 0, 1, 4, 5};
        FeatureInsert ask = (now, at) -> {
            requireFeature(at + 9 <= now.size(), signature + " is too short for the hold's question");
            for (int n = 0; n < copied.length; n++) {
                Instruction move = now.get(at + n);
                requireFeature((n < 3 ? FEATURE_OBJECT_MOVES : FEATURE_NARROW_MOVES).contains(move.getOpcode()) && registerA(move) == n
                        && ((TwoRegisterInstruction) move).getRegisterB() == featureParameterRegister(hold, copied[n]),
                        signature + " doesn't copy its parameter " + copied[n] + " into v" + n + " for the hold's question");
            }
            Instruction call = now.get(at + 5);
            requireFeature(isStaticInvoke(call.getOpcode()) && reference(call).equals(REPOST_HOLD)
                    && callRegisters(call).equals(List.of(0, 1, 2, 3, 4)) && now.get(at + 6).getOpcode() == Opcode.MOVE_RESULT
                    && registerA(now.get(at + 6)) == 0, signature + " doesn't ask " + REPOST_HOLD + " on v0 to v4 into v0");
            requireFeature(featureBranch(now.get(at + 7), Opcode.IF_EQZ, 0, featureUnits(now, at + 7, at + 9))
                    && now.get(at + 8).getOpcode() == Opcode.RETURN_VOID, signature + " doesn't return on a yes and quote on a no");
            return 9;
        };
        featureBody(hold, featureMethod(patched, signature), 0, Map.of(), "", null, Map.of(0, ask));
        featureHostCalls(patched, REPOST_HOLD, Map.of(signature, 1));
        featureRepostStubs(patched, sites);
    }

    /**
     * The stubs Hold to repost writes, each as the patch writes it and calling or reading what it
     * found: the model built by the menu's factory for the handler, the model's post and ask-first
     * flag, the factory's own choice of the menu's repost row made again from the post, the
     * model's repost, and the handler's tap with the arguments every layout passes it.
     */
    static void featureRepostStubs(Map<String, List<Method>> patched, RepostSites sites) {
        String handler = sites.tap().getDefiningClass();
        Method withStub = featureMethod(patched, REPOST_WITH);
        List<Instruction> with = instructions(withStub);
        int model0 = featureParameterRegister(withStub, 0);
        requireFeature(featureRuns(with, List.of(Opcode.CHECK_CAST, Opcode.INVOKE_STATIC, Opcode.RETURN_VOID))
                && reference(with.get(0)).equals(sites.model()) && registerA(with.get(0)) == model0
                && reference(with.get(1)).equals(featureSig(sites.repost())) && callRegisters(with.get(1)).equals(List.of(model0)),
                REPOST_WITH + " doesn't run " + featureSig(sites.repost()) + " on the model it's handed");

        Method menuStub = featureMethod(patched, REPOST_OPEN_MENU);
        List<Instruction> menu = instructions(menuStub);
        // The kind, no repost snapshot (the tap only logs its event from one), the id, four nulls,
        // two yeses and the permalink flag.
        List<Opcode> opening = new ArrayList<>(List.of(Opcode.MOVE_OBJECT, Opcode.CHECK_CAST, Opcode.MOVE_OBJECT, Opcode.CHECK_CAST,
                Opcode.CONST_4, Opcode.MOVE_OBJECT));
        for (int n = 0; n < 6; n++) opening.add(Opcode.CONST_4);
        opening.addAll(List.of(Opcode.MOVE, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.RETURN_VOID));
        requireFeature(featureRuns(menu, opening) && reference(menu.get(1)).equals(handler)
                && reference(menu.get(3)).equals(sites.tap().getParameterTypes().get(0).toString())
                && registerA(menu.get(4)) == 2 && ((WideLiteralInstruction) menu.get(4)).getWideLiteral() == 0
                && registerA(menu.get(5)) == 3 && ((TwoRegisterInstruction) menu.get(5)).getRegisterB() == featureParameterRegister(menuStub, 2)
                && reference(menu.get(13)).equals(featureSig(sites.tap()))
                && callRegisters(menu.get(13)).equals(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10))
                && ((TwoRegisterInstruction) menu.get(12)).getRegisterB() == featureParameterRegister(menuStub, 3)
                && java.util.stream.IntStream.range(6, 12).allMatch(n -> registerA(menu.get(n)) == n - 2
                        && ((WideLiteralInstruction) menu.get(n)).getWideLiteral() == (n < 10 ? 0 : 1)),
                REPOST_OPEN_MENU + " doesn't call the handler's tap " + featureSig(sites.tap())
                        + " with the kind, no snapshot, the id, four nulls, two yeses and the permalink flag");

        Method modelStub = featureMethod(patched, REPOST_MENU_MODEL);
        List<Instruction> model = instructions(modelStub);
        requireFeature(featureRepostModelBuilt(model, modelStub, handler, sites),
                REPOST_MENU_MODEL + " doesn't build " + sites.factory() + " with " + sites.factoryInit() + " for the handler and the id, and answer its "
                        + featureSig(sites.create()));

        for (String read : List.of(REPOST_POST, REPOST_ASKS_FIRST)) {
            List<Instruction> body = instructions(featureMethod(patched, read));
            boolean post = read.equals(REPOST_POST);
            requireFeature(featureRuns(body, List.of(Opcode.CHECK_CAST, post ? Opcode.IGET_OBJECT : Opcode.IGET_BOOLEAN,
                    post ? Opcode.RETURN_OBJECT : Opcode.RETURN)) && reference(body.get(0)).equals(sites.model())
                    && reference(body.get(1)).startsWith(sites.model() + "->")
                    && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == registerA(body.get(0))
                    && registerA(body.get(2)) == registerA(body.get(1)), read + " doesn't read a field of the repost model off what it's handed");
        }

        featureOfferedRow(patched, sites);
    }

    /**
     * The row stub picks the menu's repost row from the post as the factory does: it reads the
     * Boolean the factory adds Remove on, by calls, constants and strings the factory uses, answers
     * null when any of them is null, Remove on a yes, and on a no asks the factory's own static
     * between the greyed Repost and Repost.
     */
    static void featureOfferedRow(Map<String, List<Method>> patched, RepostSites sites) {
        List<Instruction> row = instructions(featureMethod(patched, REPOST_OFFERED)), create = instructions(sites.create());
        String create0 = featureSig(sites.create());
        Set<ClassDef> enums = new HashSet<>();
        for (Instruction i : create) {
            if (i.getOpcode() != Opcode.SGET_OBJECT) continue;
            String field = reference(i), type = field.substring(0, field.indexOf("->"));
            if (field.endsWith(":" + type)) enums.addAll(CLEAN_CLASSES.getOrDefault(type, List.of()));
        }
        String remove = featureOne(enumConstants(enums, "REMOVE"), "the REMOVE row " + create0 + " adds");
        String repost = featureOne(enumConstants(enums, "REPOST"), "the REPOST row " + create0 + " adds");
        String off = featureOne(enumConstants(enums, "REPOST_DISABLED"), "the REPOST_DISABLED row " + create0 + " adds");
        // The Boolean the factory reads last before it adds Remove, with the constant it's named by.
        int removeAt = 0;
        while (removeAt < create.size() && !reference(create.get(removeAt)).equals(remove)) removeAt++;
        int read = Math.min(removeAt, create.size() - 1);
        while (read > 0 && !reference(create.get(read)).endsWith(")Ljava/lang/Boolean;")) read--;
        requireFeature(removeAt < create.size() && read > 0 && featureConstant(create.get(read - 1)), create0 + " doesn't read a Boolean before it adds Remove");

        int n = row.size(), unbox = 0;
        while (unbox < n && !reference(row.get(unbox)).equals("Ljava/lang/Boolean;->booleanValue()Z")) unbox++;
        // The three rows and the null the stub ends on, each loaded and answered.
        boolean ends = n >= 16 && unbox >= 4 && unbox + 5 < n - 8;
        String[] answered = {repost, off, remove};
        for (int k = 0; ends && k < 4; k++) {
            Instruction load = row.get(n - 8 + 2 * k), back = row.get(n - 7 + 2 * k);
            ends = back.getOpcode() == Opcode.RETURN_OBJECT && registerA(back) == registerA(load)
                    && (k < 3 ? load.getOpcode() == Opcode.SGET_OBJECT && reference(load).equals(answered[k])
                    : featureConstant(load) && ((WideLiteralInstruction) load).getWideLiteral() == 0);
        }
        requireFeature(ends, REPOST_OFFERED + " doesn't end on Repost, the greyed Repost, Remove and null");
        Instruction asked = row.get(unbox - 3), ask = row.get(n - 11);
        requireFeature(reference(asked).equals(reference(create.get(read))) && featureConstant(row.get(unbox - 4))
                && ((WideLiteralInstruction) row.get(unbox - 4)).getWideLiteral() == ((WideLiteralInstruction) create.get(read - 1)).getWideLiteral()
                && callRegisters(row.get(unbox)).equals(List.of(registerA(row.get(unbox - 2))))
                && row.get(unbox + 1).getOpcode() == Opcode.MOVE_RESULT
                && featureBranch(row.get(unbox + 2), Opcode.IF_NEZ, registerA(row.get(unbox + 1)), featureUnits(row, unbox + 2, n - 4)),
                REPOST_OFFERED + " doesn't answer Remove on a yes from " + reference(create.get(read)));
        requireFeature(isStaticInvoke(ask.getOpcode()) && reference(ask).endsWith(")Z") && row.get(n - 10).getOpcode() == Opcode.MOVE_RESULT
                && featureBranch(row.get(n - 9), Opcode.IF_NEZ, registerA(row.get(n - 10)), featureUnits(row, n - 9, n - 6)),
                REPOST_OFFERED + " doesn't ask one static between the greyed Repost and Repost");
        Set<String> used = new HashSet<>();
        Set<Long> constants = new HashSet<>();
        for (Instruction i : create) {
            if (featureConstant(i)) constants.add(((WideLiteralInstruction) i).getWideLiteral());
            else used.add(reference(i));
        }
        requireFeature(row.get(0).getOpcode() == Opcode.CHECK_CAST && used.contains(reference(ask)), REPOST_OFFERED + " doesn't start from the post or asks what the factory doesn't");
        for (int k = 1; k < n - 11; k++) {
            if (k >= unbox && k <= unbox + 2) continue;
            Instruction i = row.get(k);
            String what = REPOST_OFFERED + " does something the factory doesn't at " + k + ": " + i.getOpcode() + " " + reference(i);
            if (featureConstant(i)) {
                requireFeature(constants.contains(((WideLiteralInstruction) i).getWideLiteral()), what);
            } else if (i.getOpcode() == Opcode.CONST_STRING || i.getOpcode() == Opcode.CONST_STRING_JUMBO) {
                requireFeature(used.contains(reference(i)), what);
            } else {
                requireFeature(used.contains(reference(i)) && !callRegisters(i).isEmpty() && row.get(k + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                        && featureBranch(row.get(k + 2), Opcode.IF_EQZ, registerA(row.get(k + 1)), featureUnits(row, k + 2, n - 2)), what);
                k += 2;
            }
        }
    }

    /** Left out, the hold is as Threads shipped it, nothing in the host asks the extension, and every stub is as it ships. */
    static void featureOmittedHoldToRepost(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, REPOST_HOLD, Map.of());
        featureShipped(patched, featureRepostSites(clean).hold());
        for (String stub : REPOST_STUBS) featureStubShipped(patched, stub);
    }
}
