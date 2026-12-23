package dexdiff;

import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static dexdiff.DexDiff.*;
import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Block refresh on return. */
final class ReturnRefresh {
    /** Where one of Threads' return checks makes its boolean answer: the stock method, the instruction the hook goes in front of, and the answer's register. */
    static final class ReturnSite {
        final Method stock;
        final int at;
        final int register;

        ReturnSite(Method stock, int at, int register) {
            this.stock = stock;
            this.at = at;
            this.register = register;
        }
    }

    /**
     * Block background-return feed refresh: each of Threads' four return checks asks the extension
     * once, where its answer is made. The hot-start helper asks right before it stores its decision
     * and stores null instead when the feed is held. The reset to main feed, the warm-start check and
     * For you's swap hand their own answer to the extension right before it's returned, stored or
     * joined, so every path to that answer goes through the hook.
     */
    static void featureReturnRefresh(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        for (Map.Entry<String, ReturnSite> e : featureReturnSites(clean).entrySet()) {
            ReturnSite site = e.getValue();
            featureBody(site.stock, featureMethod(patched, featureSig(site.stock)), 0, Map.of(site.at, site.register), e.getKey());
            featureHostCalls(patched, e.getKey(), Map.of(featureSig(site.stock), 1));
        }
        HotStartStore site = featureHotStartStore(clean);
        Method actual = featureMethod(patched, featureSig(site.method()));
        FeatureInsert hook = (body, at) -> {
            requireFeature(at + 4 < body.size() && isStaticInvoke(body.get(at).getOpcode())
                    && reference(body.get(at)).equals(HOLD_HOT_START) && invokeRegisters(body.get(at)).length == 0
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && body.get(at + 2).getOpcode() == Opcode.IF_EQZ
                    && (featureLiteral(body.get(at + 3), 0) || body.get(at + 3).getOpcode() == Opcode.CONST_16
                            && ((WideLiteralInstruction) body.get(at + 3)).getWideLiteral() == 0),
                    "hot-start decision hook is missing at instruction " + at);
            int held = ((OneRegisterInstruction) body.get(at + 1)).getRegisterA();
            requireFeature(held != site.register() && held != site.holder()
                    && ((OneRegisterInstruction) body.get(at + 2)).getRegisterA() == held
                    && ((OneRegisterInstruction) body.get(at + 3)).getRegisterA() == site.register(),
                    "hot-start decision hook uses the wrong register");
            requireFeature(((OffsetInstruction) body.get(at + 2)).getCodeOffset() == body.get(at + 2).getCodeUnits() + body.get(at + 3).getCodeUnits(),
                    "a return the extension doesn't hold doesn't go on to the hot-start decision's store");
            return 4;
        };
        featureBody(site.method(), actual, 0, Map.of(), HOLD_HOT_START, null, Map.of(site.store(), hook));
        featureHostCalls(patched, HOLD_HOT_START, Map.of(featureSig(site.method()), 1));
    }

    /** The hot-start helper's store of its decision: the [store] in [method] writing [register] into the wrapper part in [holder]. */
    record HotStartStore(Method method, int store, int register, int holder) {}

    /** The three return checks that hand the extension their own answer, by the call each one makes. */
    static Map<String, ReturnSite> featureReturnSites(Map<String, List<Method>> clean) {
        Map<String, ReturnSite> sites = new LinkedHashMap<>();
        Method warm = featureTarget(clean, m -> !m.getParameterTypes().isEmpty()
                && m.getParameterTypes().get(m.getParameterTypes().size() - 1).toString().equals("Z")
                && holds(m, TOO_SHORT, WALL_CLOCK), "warm-start check");
        sites.put(WARM_START, featureWarmStore(warm));
        Method reset = featureTarget(clean, m -> m.getDefiningClass().equals(BARCELONA_ACTIVITY) && m.getReturnType().equals("Z")
                && holds(m, RESET_TO_MAIN_FEED, RESET_TO_HOME_FEED), "reset to main feed");
        List<Instruction> body = instructions(reset);
        int answer = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> body.get(k).getOpcode() == Opcode.RETURN).toList(), "reset to main feed's return");
        sites.put(RESET_TO_FEED, new ReturnSite(reset, answer, ((OneRegisterInstruction) body.get(answer)).getRegisterA()));
        // For you's swap compares the time away once more, in the warm-start check's class.
        List<ReturnSite> swaps = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getDefiningClass().equals(warm.getDefiningClass())) swaps.addAll(featureSwaps(m));
        }
        sites.put(CACHED_POSTS, featureOne(swaps, "For you's swap to posts fetched in the background"));
        return sites;
    }

    /**
     * The warm-start check's store of its refresh answer. A cmp-long of the time away with the
     * threshold, then an if-ltz that sends a short time to the TOO_SHORT log, which runs straight
     * from the branch's target. The const/4 1 right after the if-ltz is the answer, and the first
     * store of its register after that puts it in the decision Threads hands back: an iput-boolean up
     * to 454, and from 455 the decision's constructor, which takes it as a boolean argument.
     */
    static ReturnSite featureWarmStore(Method warm) {
        Layout layout = new Layout(warm.getImplementation());
        List<Instruction> body = layout.instructions;
        int logged = featureOne(java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> reference(body.get(k)).equals(TOO_SHORT)).toList(), "warm-start check's short log");
        int branch = featureOne(java.util.stream.IntStream.range(1, body.size()).boxed().filter(k -> {
            if (body.get(k).getOpcode() != Opcode.IF_LTZ || body.get(k - 1).getOpcode() != Opcode.CMP_LONG
                    || ((OneRegisterInstruction) body.get(k)).getRegisterA() != ((OneRegisterInstruction) body.get(k - 1)).getRegisterA()) return false;
            int target = layout.addresses.indexOf(layout.addresses.get(k) + ((OffsetInstruction) body.get(k)).getCodeOffset());
            if (target < 0 || target > logged) return false;
            for (int n = target; n < logged; n++) if (body.get(n) instanceof OffsetInstruction || !body.get(n).getOpcode().canContinue()) return false;
            return true;
        }).toList(), "warm-start threshold comparison");
        requireFeature(featureLiteral(body.get(branch + 1), 1), "warm-start check sets no true answer past its threshold");
        int register = ((OneRegisterInstruction) body.get(branch + 1)).getRegisterA();
        for (int k = branch + 2; k < body.size(); k++) {
            if (featureStoresWarmStart(body.get(k), register)) return new ReturnSite(warm, k, register);
        }
        throw new IllegalArgumentException("warm-start answer v" + register + " is never stored");
    }

    /** Whether [i] stores the warm-start answer in [register]: an iput-boolean of it, or a narrow constructor taking it as a boolean. */
    static boolean featureStoresWarmStart(Instruction i, int register) {
        if (i.getOpcode() == Opcode.IPUT_BOOLEAN) return ((TwoRegisterInstruction) i).getRegisterA() == register;
        if (i.getOpcode() != Opcode.INVOKE_DIRECT || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) return false;
        MethodReference constructor = (MethodReference) ((ReferenceInstruction) i).getReference();
        List<String> types = constructor.getParameterTypes().stream().map(CharSequence::toString).toList();
        int[] arguments = invokeRegisters(i);
        if (!constructor.getName().equals("<init>") || types.contains("J") || types.contains("D") || types.size() != arguments.length - 1) return false;
        for (int n = 0; n < types.size(); n++) if (arguments[n + 1] == register && types.get(n).equals("Z")) return true;
        return false;
    }

    /**
     * For you's swaps to the posts it fetched in the background in [m]: a cmp-long, a const/4 true,
     * an if-gez on the comparison over a const/4 false into the join, and an if-eqz on that answer
     * within six instructions of the join, which guards the swap. The hook goes in at the join.
     */
    static List<ReturnSite> featureSwaps(Method m) {
        List<ReturnSite> sites = new ArrayList<>();
        if (m.getImplementation() == null) return sites;
        Layout layout = new Layout(m.getImplementation());
        List<Instruction> body = layout.instructions;
        for (int zero = 3; zero + 1 < body.size(); zero++) {
            int branch = zero - 1, compare = zero - 3, join = zero + 1;
            if (!featureLiteral(body.get(zero), 0) || !featureLiteral(body.get(zero - 2), 1)
                    || body.get(branch).getOpcode() != Opcode.IF_GEZ || body.get(compare).getOpcode() != Opcode.CMP_LONG) continue;
            int answer = ((OneRegisterInstruction) body.get(zero)).getRegisterA();
            if (((OneRegisterInstruction) body.get(zero - 2)).getRegisterA() != answer
                    || ((OneRegisterInstruction) body.get(branch)).getRegisterA() != ((OneRegisterInstruction) body.get(compare)).getRegisterA()
                    || layout.addresses.get(branch) + ((OffsetInstruction) body.get(branch)).getCodeOffset() != layout.addresses.get(join)) continue;
            for (int k = join; k < Math.min(body.size(), join + 6); k++) {
                if (body.get(k).getOpcode() == Opcode.IF_EQZ && ((OneRegisterInstruction) body.get(k)).getRegisterA() == answer) {
                    sites.add(new ReturnSite(m, join, answer));
                    break;
                }
            }
        }
        return sites;
    }

    /**
     * The hot-start decision's store. The decision has no string of its own: BarcelonaActivity's
     * handler of it is the one method there holding badge_decision, and its one parameter is the
     * decision. Since 458 onStart reads it back from a wrapper one call answers; that call's method
     * makes the decision and stores it into the wrapper with its one write of the decision's type.
     */
    static HotStartStore featureHotStartStore(Map<String, List<Method>> clean) {
        Method handler = featureTarget(clean, m -> m.getDefiningClass().equals(BARCELONA_ACTIVITY) && m.getReturnType().equals("V")
                && m.getParameterTypes().size() == 1 && holds(m, BADGE_DECISION), "hot-start handler");
        String decision = handler.getParameterTypes().get(0).toString();
        Method onStart = featureTarget(clean, m -> m.getDefiningClass().equals(BARCELONA_ACTIVITY) && m.getName().equals("onStart")
                && m.getParameterTypes().isEmpty(), "BarcelonaActivity.onStart");
        List<String> calls = instructions(onStart).stream()
                .filter(i -> i instanceof ReferenceInstruction && ((ReferenceInstruction) i).getReference() instanceof MethodReference)
                .map(i -> featureSig((MethodReference) ((ReferenceInstruction) i).getReference())).distinct().toList();
        List<HotStartStore> stores = new ArrayList<>();
        for (String call : calls) for (Method m : clean.getOrDefault(call, List.of())) {
            List<Instruction> body = instructions(m);
            for (int k = 0; k < body.size(); k++) {
                if (body.get(k).getOpcode() != Opcode.IPUT_OBJECT
                        || !((FieldReference) ((ReferenceInstruction) body.get(k)).getReference()).getType().equals(decision)) continue;
                TwoRegisterInstruction store = (TwoRegisterInstruction) body.get(k);
                stores.add(new HotStartStore(m, k, store.getRegisterA(), store.getRegisterB()));
            }
        }
        return featureOne(stores, "hot-start helper's store of its decision");
    }
}
