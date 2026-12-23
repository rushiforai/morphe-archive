package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import static dexdiff.Contracts.*;
import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Prints.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Disable video autoplay. */
final class VideoAutoplay {
    /**
     * Where Disable video autoplay hooks: PostVideo, its playback effect, its play flag, each feed
     * post, Instagram post, trend preview and ad card method's calls to PostVideo with their play
     * flag's register, and the viewer's methods that call PostVideo.
     */
    record VideoSites(Method postVideo, Method effect, PlayFlag flag, List<Method> forwarders, Map<Method, Map<Integer, VideoCall>> calls, List<Method> viewers) {}

    /** A direct or forwarded call's actual play and mask registers, with PostVideo's default; play is -1 behind a pinned flag. */
    record VideoCall(int play, int mask, PlayDefault fallback) {}

    /**
     * PostVideo or a checked shortened overload and the parameters it passes through; play is -1
     * where it pins the flag to false. One that pins the mask too is hooked [inside], on its own
     * call at [insideCall], and its callers stay as they were.
     */
    record VideoTarget(Method method, int play, PlayDefault fallback, int insideCall, VideoCall inside) {
        VideoTarget(Method method, int play, PlayDefault fallback) { this(method, play, fallback, -1, null); }
    }

    /**
     * PostVideo's play flag: the [parameter] it plays by, which PostVideo reads from [register] at
     * [read]. Since 455 the flag is tested in a [lambda] PostVideo builds, before its call to the
     * video [player]; both are null before that.
     */
    record PlayFlag(int parameter, int read, int register, Method lambda, Method player) {}

    /** PostVideo's default for its play flag: a caller that sets [bit] of its [mask] parameter gets [value] instead of the flag it hands over. */
    record PlayDefault(int mask, long bit, long value) {}

    /**
     * Disable video autoplay: every call a feed post, an Instagram post shown in a thread, a trend
     * preview or an ad card makes to PostVideo asks the extension first about the flag it hands
     * PostVideo as whether to play, on that flag's own register, with every branch to the call
     * landing on the hook. A call whose default mask, one constant, leaves the flag to PostVideo's
     * default, as the trend preview and the ad card do on 450, would have PostVideo ignore that
     * register, so it first gets the mask without the flag's bit and the default's value in the
     * flag's register, and nothing may read either after the call. Behind 454's forwarder, which
     * pins the flag to false, a mask with the default's bit asks about the default's 1 and hands
     * PostVideo the mask with or without that bit by the answer, and a mask without it stays as it
     * is. A forwarder that pins the mask too gets that hook in front of its own call, and its callers
     * keep their stock bodies. PostVideo, its playback effect and the full-screen viewer keep theirs,
     * so the viewer plays as it always has.
     */
    static void featureVideoAutoplay(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        VideoSites sites = featureVideoSites(clean);
        List<Method> stock = new ArrayList<>(List.of(sites.postVideo(), sites.effect()));
        if (sites.flag().lambda() != null) stock.addAll(List.of(sites.flag().lambda(), sites.flag().player()));
        stock.addAll(sites.forwarders());
        stock.addAll(sites.viewers());
        for (Method m : stock) featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), HOLD_VIDEO);
        Map<String, Integer> calls = new TreeMap<>();
        for (Map.Entry<Method, Map<Integer, VideoCall>> e : sites.calls().entrySet()) {
            Method caller = e.getKey();
            List<Instruction> body = instructions(caller);
            FeatureFlow flow = new FeatureFlow(caller);
            Map<Integer, Integer> asked = new TreeMap<>();
            Map<Integer, FeatureBlock> defaulted = new HashMap<>();
            for (Map.Entry<Integer, VideoCall> call : e.getValue().entrySet()) {
                int k = call.getKey(), play = call.getValue().play();
                PlayDefault fallback = call.getValue().fallback();
                if (fallback == null) { asked.put(k, play); continue; }
                int mask = call.getValue().mask();
                int[] origin = flow.origin(k, mask);
                requireFeature(origin != null && origin[0] >= 0 && featureConstant(body.get(origin[0])),
                        featureSig(caller) + " hands PostVideo a default mask in v" + mask + " at instruction " + k + " that isn't one constant");
                long value = ((WideLiteralInstruction) body.get(origin[0])).getWideLiteral();
                if (play < 0) {
                    // Behind the pinned false, a mask without the default's bit already keeps the video still.
                    if ((value & fallback.bit()) == 0) continue;
                    List<Integer> reads = flow.readsAfter(k, mask);
                    requireFeature(reads.isEmpty(), "the chosen mask's hook at instruction " + k + " writes v" + mask + ", which "
                            + featureSig(caller) + " reads after PostVideo, at " + reads);
                    defaulted.put(k, featureChosenMask(mask, value, value & ~fallback.bit()));
                    continue;
                }
                if ((value & fallback.bit()) == 0) { asked.put(k, play); continue; }
                for (int written : new int[]{mask, play}) {
                    List<Integer> reads = flow.readsAfter(k, written);
                    requireFeature(reads.isEmpty(), "the default flag's hook at instruction " + k + " writes v" + written + ", which "
                            + featureSig(caller) + " reads after PostVideo, at " + reads);
                }
                defaulted.put(k, featureDefaultedFlag(mask, value & ~fallback.bit(), play, fallback.value()));
            }
            featureBody(caller, featureMethod(patched, featureSig(caller)), 0, asked, HOLD_VIDEO, null, defaulted);
            if (asked.size() + defaulted.size() > 0) calls.put(featureSig(caller), asked.size() + defaulted.size());
        }
        featureHostCalls(patched, HOLD_VIDEO, calls);
        featureVideoPrefetch(clean, patched);
    }

    /**
     * Where the video prefetcher asks whether to skip: the [dispatcher] holding
     * "VideoPrefetchDispatcher.queue", the static boolean [skip] test it calls that asks a [savers]
     * data saver check (a boolean method holding "data_saver_mode_on"), the dispatcher's call at
     * [call] followed by its move-result and an if-nez reading it, the skip test's [returns] with the
     * register each answers in, and the skip test's [others] callers. Up to 458 the skip test also
     * asked Instagram's autoplay-off check, which 459 took out.
     */
    record PrefetchSites(List<Method> savers, Method dispatcher, Method skip, int call,
            Map<Integer, Integer> returns, List<Method> others) {}

    static PrefetchSites featurePrefetchSites(Map<String, List<Method>> clean) {
        List<Method> savers = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getReturnType().equals("Z") && holds(m, DATA_SAVER)) savers.add(m);
        }
        requireFeature(!savers.isEmpty(), "no data saver check, a boolean method holding " + DATA_SAVER);
        Set<String> saverSigs = new TreeSet<>();
        for (Method m : savers) saverSigs.add(featureSig(m));
        Method dispatcher = featureTarget(clean, m -> holds(m, PREFETCH_DISPATCHER), "video prefetch dispatcher");
        List<Instruction> dispatched = instructions(dispatcher);
        List<Integer> calls = new ArrayList<>();
        Set<String> callees = new TreeSet<>();
        for (int at = 0; at < dispatched.size(); at++) {
            Instruction i = dispatched.get(at);
            if (!isStaticInvoke(i.getOpcode()) || !(((ReferenceInstruction) i).getReference() instanceof MethodReference)) continue;
            MethodReference callee = (MethodReference) ((ReferenceInstruction) i).getReference();
            List<Method> found = clean.get(featureSig(callee));
            if (!callee.getReturnType().equals("Z") || found == null || found.size() != 1) continue;
            boolean asksSaver = false;
            for (String saver : saverSigs) asksSaver |= !callSites(found.get(0), saver).isEmpty();
            if (asksSaver) {
                calls.add(at);
                callees.add(featureSig(callee));
            }
        }
        int call = featureOne(calls, "the dispatcher's call to the prefetch skip test");
        Method skip = featureMethod(clean, featureOne(new ArrayList<>(callees), "the prefetch skip test"));
        requireFeature(call + 2 < dispatched.size() && dispatched.get(call + 1).getOpcode() == Opcode.MOVE_RESULT
                && dispatched.get(call + 2).getOpcode() == Opcode.IF_NEZ && registerA(dispatched.get(call + 2)) == registerA(dispatched.get(call + 1)),
                featureSig(dispatcher) + " doesn't test the prefetch skip test's answer straight away");
        List<Instruction> body = instructions(skip);
        Map<Integer, Integer> returns = new TreeMap<>();
        for (int at = 0; at < body.size(); at++) {
            if (body.get(at).getOpcode() == Opcode.RETURN) returns.put(at, registerA(body.get(at)));
        }
        requireFeature(!returns.isEmpty(), "the prefetch skip test " + featureSig(skip) + " never returns its answer");
        String skipSig = featureSig(skip);
        List<Method> others = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m != dispatcher && !callSites(m, skipSig).isEmpty()) others.add(m);
        }
        return new PrefetchSites(savers, dispatcher, skip, call, returns, others);
    }

    /**
     * Disable video autoplay also holds the video prefetcher: the skip test hands its answer to the
     * extension right before each return, in the register that return reads and the answer comes
     * back in, with every branch to the return landing on the call. The data saver checks, the
     * dispatcher and the skip test's other callers stay as Threads wrote them, and nothing but the
     * skip test calls skipPrefetch, once per return.
     */
    static void featureVideoPrefetch(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        PrefetchSites sites = featurePrefetchSites(clean);
        String skipSig = featureSig(sites.skip());
        Map<String, Integer> found = new TreeMap<>();
        for (List<Method> definitions : patched.values()) for (Method m : definitions) {
            if (m.getDefiningClass().startsWith(OWN)) continue;
            int count = callSites(m, SKIP_PREFETCH).size();
            if (count > 0) found.merge(featureSig(m), count, Integer::sum);
        }
        for (String caller : found.keySet()) requireFeature(caller.equals(skipSig), "skipPrefetch is called from " + caller + ", not only from the prefetch skip test " + skipSig);
        int calls = found.getOrDefault(skipSig, 0);
        requireFeature(calls == sites.returns().size(), "the prefetch skip test " + skipSig + " calls skipPrefetch " + calls
                + " times, not once before each of its " + sites.returns().size() + " returns");
        Method actual = featureMethod(patched, skipSig);
        List<Instruction> now = instructions(actual);
        for (int at : callSites(now, SKIP_PREFETCH)) {
            requireFeature(at + 2 < now.size() && now.get(at + 2).getOpcode() == Opcode.RETURN,
                    "skipPrefetch isn't right before a return in " + skipSig);
            int register = registerA(now.get(at + 2));
            requireFeature(isStaticInvoke(now.get(at).getOpcode()) && Arrays.equals(invokeRegisters(now.get(at)), new int[]{register}),
                    "skipPrefetch is passed " + Arrays.toString(invokeRegisters(now.get(at))) + ", not the answer in v" + register);
            requireFeature(now.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && registerA(now.get(at + 1)) == register,
                    "skipPrefetch's answer doesn't go back into v" + register);
        }
        featureBody(sites.skip(), actual, 0, sites.returns(), SKIP_PREFETCH);
        featurePrefetchKept(clean, patched, sites);
    }

    /** The data saver checks, the dispatcher and the skip test's other callers, as Threads wrote them. */
    static void featurePrefetchKept(Map<String, List<Method>> clean, Map<String, List<Method>> patched, PrefetchSites sites) {
        List<Method> kept = new ArrayList<>(sites.savers());
        kept.add(sites.dispatcher());
        kept.addAll(sites.others());
        for (Method m : kept) featureBody(m, featureMethod(patched, featureSig(m)), 0, Map.of(), SKIP_PREFETCH);
    }

    /** A defaulted call's hook: [mask] in its mask's register, [value] in the flag's, then the question on the flag. */
    static FeatureBlock featureDefaultedFlag(int maskRegister, long mask, int play, long value) {
        return (body, at) -> {
            requireFeature(at + 1 < body.size() && featureConstant(body.get(at)) && registerA(body.get(at)) == maskRegister
                    && ((WideLiteralInstruction) body.get(at)).getWideLiteral() == mask,
                    "missing or miswired default mask " + mask + " in v" + maskRegister + " at instruction " + at);
            requireFeature(featureConstant(body.get(at + 1)) && registerA(body.get(at + 1)) == play
                    && ((WideLiteralInstruction) body.get(at + 1)).getWideLiteral() == value,
                    "missing or miswired default flag " + value + " in v" + play + " at instruction " + (at + 1));
            featureCall(body, at + 2, HOLD_VIDEO, play, play);
            return 4;
        };
    }

    /**
     * A pinned forwarder's call's hook: the default's 1 in the mask's register, the question on it,
     * then the mask [with] the default's bit when the answer is yes and [without] it when no.
     */
    static FeatureBlock featureChosenMask(int register, long with, long without) {
        return (body, at) -> {
            requireFeature(at + 7 < body.size() && featureConstant(body.get(at)) && registerA(body.get(at)) == register
                    && ((WideLiteralInstruction) body.get(at)).getWideLiteral() == 1,
                    "missing or miswired default flag 1 in v" + register + " at instruction " + at);
            featureCall(body, at + 1, HOLD_VIDEO, register, register);
            Instruction test = body.get(at + 3), skip = body.get(at + 5);
            requireFeature(test.getOpcode() == Opcode.IF_NEZ && registerA(test) == register
                    && ((OffsetInstruction) test).getCodeOffset() == test.getCodeUnits() + body.get(at + 4).getCodeUnits() + skip.getCodeUnits(),
                    "the chosen mask's test at instruction " + (at + 3) + " doesn't jump on v" + register + "'s answer to the mask with the default's bit");
            requireFeature(skip.getOpcode().name.startsWith("goto")
                    && ((OffsetInstruction) skip).getCodeOffset() == skip.getCodeUnits() + body.get(at + 6).getCodeUnits(),
                    "the chosen mask's goto at instruction " + (at + 5) + " doesn't skip the mask with the default's bit");
            long[] masks = {without, with};
            for (int n = 0; n < 2; n++) {
                Instruction chosen = body.get(at + 4 + 2 * n);
                requireFeature(featureConstant(chosen) && registerA(chosen) == register && ((WideLiteralInstruction) chosen).getWideLiteral() == masks[n],
                        "missing or miswired mask " + masks[n] + " in v" + register + " at instruction " + (at + 4 + 2 * n));
            }
            requireFeature(body.get(at + 7).getOpcode() == Opcode.NOP, "the chosen mask's hook doesn't end on its label's nop at instruction " + (at + 7));
            return 8;
        };
    }

    /**
     * PostVideo and its playback effect, each the one method holding its note, every call to
     * PostVideo from a method holding a feed post's, an Instagram post's, a trend preview's or an
     * ad card's note, by the register its play flag goes in, and the viewer's methods that call
     * PostVideo. Each of the five notes and the viewer's has to hold at least one.
     */
    static VideoSites featureVideoSites(Map<String, List<Method>> clean) {
        Method effect = featureTarget(clean, m -> holdsNote(m, PLAYBACK_EFFECT_NOTE), "video playback effect");
        Method postVideo = featureTarget(clean, m -> holdsNote(m, POST_VIDEO_NOTE), "PostVideo");
        requireFeature(AccessFlags.STATIC.isSet(postVideo.getAccessFlags()) && AccessFlags.STATIC.isSet(effect.getAccessFlags()),
                "PostVideo or its playback effect isn't static");
        PlayFlag flag = featurePlayFlag(clean, postVideo, effect);
        Map<String, VideoTarget> targets = featureVideoTargets(clean, postVideo, flag);
        Map<Method, Map<Integer, VideoCall>> calls = new LinkedHashMap<>();
        List<String> notes = new ArrayList<>(FEED_POST_NOTES);
        notes.addAll(EMBED_NOTES);
        for (String note : notes) {
            int found = 0;
            for (List<Method> definitions : clean.values()) for (Method m : definitions) {
                if (!holdsNote(m, note)) continue;
                List<Instruction> body = instructions(m);
                for (int k = 0; k < body.size(); k++) {
                    if (!isStaticInvoke(body.get(k).getOpcode())) continue;
                    VideoTarget target = targets.get(reference(body.get(k)));
                    if (target == null) continue;
                    if (target.inside() != null) {
                        // Asked inside the forwarder, once for every caller, so the caller keeps its stock body.
                        calls.computeIfAbsent(m, unused -> new TreeMap<>());
                        calls.computeIfAbsent(target.method(), unused -> new TreeMap<>()).put(target.insideCall(), target.inside());
                        found++;
                        continue;
                    }
                    int[] arguments = invokeRegisters(body.get(k));
                    int play = target.play() < 0 ? -1 : arguments[featureVideoOffset(target.method(), target.play())];
                    int mask = target.fallback() == null ? -1 : arguments[featureVideoOffset(target.method(), target.fallback().mask())];
                    calls.computeIfAbsent(m, unused -> new TreeMap<>()).put(k, new VideoCall(play, mask, target.fallback()));
                    found++;
                }
            }
            requireFeature(found > 0, "no call to PostVideo holds \"" + note + "\"");
        }
        List<Method> viewers = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (holdsNote(m, MEDIA_VIEWER_NOTE) && instructions(m).stream().anyMatch(i -> isStaticInvoke(i.getOpcode()) && targets.containsKey(reference(i)))) viewers.add(m);
        }
        requireFeature(!viewers.isEmpty(), "no call to PostVideo holds \"" + MEDIA_VIEWER_NOTE + "\"");
        List<Method> forwarders = targets.values().stream().filter(t -> t.inside() == null).map(VideoTarget::method).filter(m -> m != postVideo).toList();
        return new VideoSites(postVideo, effect, flag, forwarders, calls, viewers);
    }

    /**
     * 451's embeds call a shortened overload that only fills omitted arguments and forwards. 454's
     * has no play flag of its own: it pins PostVideo's to false, and its target's play is -1. 458's
     * trend preview goes through one that pins the mask as well, to a constant with the default's
     * bit, so that forwarder's own call is the one hooked.
     */
    static Map<String, VideoTarget> featureVideoTargets(Map<String, List<Method>> clean, Method postVideo, PlayFlag flag) {
        String post = featureSig(postVideo);
        PlayDefault fallback = featurePlayDefault(postVideo, flag);
        Map<String, VideoTarget> targets = new LinkedHashMap<>();
        targets.put(post, new VideoTarget(postVideo, flag.parameter(), fallback));
        Set<Opcode> copies = Set.of(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().equals(postVideo.getDefiningClass()) || featureSig(m).equals(post)) continue;
            List<Instruction> body = instructions(m);
            List<Integer> into = callSites(body, post);
            if (into.isEmpty()) continue;
            requireFeature(into.size() == 1 && AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals(postVideo.getReturnType()),
                    featureSig(m) + " isn't a straight PostVideo forwarder");
            int call = into.get(0);
            requireFeature(call == body.size() - 2 && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_VOID &&
                    body.subList(0, call).stream().allMatch(i -> copies.contains(i.getOpcode()) || featureConstant(i)),
                    featureSig(m) + " isn't a straight PostVideo forwarder");
            int[] flagged = new FeatureFlow(m).origin(call, invokeRegisters(body.get(call))[featureVideoOffset(postVideo, flag.parameter())]);
            Long pinned = flagged != null && flagged[0] >= 0 && featureConstant(body.get(flagged[0]))
                    ? ((WideLiteralInstruction) body.get(flagged[0])).getWideLiteral() : null;
            // 454's overload pins the flag to false, which leaves playing to the default whenever the caller's mask has its bit.
            requireFeature(pinned == null || (fallback != null && fallback.value() == 1 && pinned == 0),
                    featureSig(m) + " pins PostVideo's play flag to " + pinned);
            if (pinned != null) {
                int maskRegister = invokeRegisters(body.get(call))[featureVideoOffset(postVideo, fallback.mask())];
                int[] masked = new FeatureFlow(m).origin(call, maskRegister);
                if (masked != null && masked[0] >= 0 && featureConstant(body.get(masked[0]))) {
                    long mask = ((WideLiteralInstruction) body.get(masked[0])).getWideLiteral();
                    requireFeature((mask & fallback.bit()) != 0, featureSig(m) + " pins PostVideo's mask to " + mask + ", which never plays");
                    requireFeature(targets.put(featureSig(m), new VideoTarget(m, -1, null, call, new VideoCall(-1, maskRegister, fallback))) == null,
                            "duplicate PostVideo forwarder " + featureSig(m));
                    continue;
                }
            }
            int play = pinned != null ? -1 : featureVideoForwarded(m, call, postVideo, flag.parameter(), "Z");
            PlayDefault passed = fallback == null ? null : new PlayDefault(featureVideoForwarded(m, call, postVideo, fallback.mask(), "I"), fallback.bit(), fallback.value());
            requireFeature(targets.put(featureSig(m), new VideoTarget(m, play, passed)) == null, "duplicate PostVideo forwarder " + featureSig(m));
        }
        return targets;
    }

    /** The unmodified incoming parameter a forwarder hands PostVideo for this argument. */
    static int featureVideoForwarded(Method forwarder, int call, Method postVideo, int parameter, String type) {
        int register = invokeRegisters(instructions(forwarder).get(call))[featureVideoOffset(postVideo, parameter)];
        int[] origin = new FeatureFlow(forwarder).origin(call, register);
        int first = forwarder.getImplementation().getRegisterCount();
        for (CharSequence p : forwarder.getParameterTypes()) first -= slots(p);
        for (int p = 0, at = first; p < forwarder.getParameterTypes().size(); at += slots(forwarder.getParameterTypes().get(p++))) {
            if (origin != null && origin[0] < 0 && origin[1] == at && forwarder.getParameterTypes().get(p).toString().equals(type)) return p;
        }
        throw new IllegalArgumentException(featureSig(forwarder) + " doesn't forward PostVideo's " + type + " parameter unchanged");
    }

    static int featureVideoOffset(Method method, int parameter) {
        int offset = 0;
        for (int p = 0; p < parameter; p++) offset += slots(method.getParameterTypes().get(p));
        return offset;
    }

    /**
     * PostVideo's default for its play flag: the 0 or 1 it writes into the register it reads the
     * flag from, right behind an if-eqz that jumps over it unless one bit of an int parameter, the
     * caller's default mask, is set. Null when PostVideo has no default for the flag, so every
     * caller hands its own.
     */
    static PlayDefault featurePlayDefault(Method postVideo, PlayFlag flag) {
        List<Instruction> body = instructions(postVideo);
        FeatureFlow flow = new FeatureFlow(postVideo);
        List<Integer> literals = flow.reaching(flag.read(), flag.register()).stream()
                .filter(k -> k >= 0 && body.get(k) instanceof NarrowLiteralInstruction).toList();
        if (literals.isEmpty()) return null;
        int write = featureOne(literals, "PostVideo's default for its play flag");
        requireFeature(write > 0 && body.get(write - 1).getOpcode() == Opcode.IF_EQZ && lands(body, write - 1) == write + 1,
                "PostVideo's default for its play flag isn't behind a test of its default mask");
        int[] tests = flow.origin(write - 1, registerA(body.get(write - 1)));
        Instruction and = tests == null || tests[0] < 0 ? null : body.get(tests[0]);
        long bit = 0;
        int masked = -1;
        if (and != null && (and.getOpcode() == Opcode.AND_INT_LIT16 || and.getOpcode() == Opcode.AND_INT_LIT8)) {
            bit = ((WideLiteralInstruction) and).getWideLiteral();
            masked = ((TwoRegisterInstruction) and).getRegisterB();
        } else if (and != null && and.getOpcode() == Opcode.AND_INT) {
            // 454's bit, 0x8000, is too wide for and-int/lit16, so it's a constant in the and's other register.
            ThreeRegisterInstruction three = (ThreeRegisterInstruction) and;
            for (int[] pair : new int[][]{{three.getRegisterB(), three.getRegisterC()}, {three.getRegisterC(), three.getRegisterB()}}) {
                int[] constant = flow.origin(tests[0], pair[0]);
                if (constant == null || constant[0] < 0 || !featureConstant(body.get(constant[0]))) continue;
                bit = ((WideLiteralInstruction) body.get(constant[0])).getWideLiteral();
                masked = pair[1];
                break;
            }
        }
        requireFeature(Long.bitCount(bit) == 1, "PostVideo's default for its play flag isn't behind one bit of its default mask");
        int[] mask = flow.origin(tests[0], masked);
        int parameter = -1;
        if (mask != null && mask[0] < 0) {
            int at = postVideo.getImplementation().getRegisterCount() - postVideo.getParameterTypes().stream().mapToInt(Registers::slots).sum();
            for (int p = 0; p < postVideo.getParameterTypes().size(); p++) {
                if (at == mask[1] && postVideo.getParameterTypes().get(p).toString().equals("I")) parameter = p;
                at += slots(postVideo.getParameterTypes().get(p));
            }
        }
        requireFeature(parameter >= 0, "PostVideo's default mask isn't one of its int parameters");
        return new PlayDefault(parameter, bit, ((WideLiteralInstruction) body.get(write)).getWideLiteral());
    }

    /**
     * Which of PostVideo's parameters says whether its video plays: the boolean it tests last before
     * its one call to the playback effect, on a branch whose false side writes a 0 as the effect's
     * play argument, the effect's first boolean. The tested register has to hold that one boolean on
     * every path. It's the fourth boolean on 450 and the fifth since 454. 455 makes the test in a
     * lambda instead ([featureLambdaPlayFlag]).
     */
    static PlayFlag featurePlayFlag(Map<String, List<Method>> clean, Method postVideo, Method effect) {
        List<Instruction> body = instructions(postVideo);
        String effectSig = featureSig(effect);
        List<Integer> calls = java.util.stream.IntStream.range(0, body.size()).boxed()
                .filter(k -> isStaticInvoke(body.get(k).getOpcode()) && reference(body.get(k)).equals(effectSig)).toList();
        if (calls.isEmpty()) return featureLambdaPlayFlag(clean, postVideo, effect);
        int call = featureOne(calls, "PostVideo's call to the playback effect");
        int argument = invokeRegisters(body.get(call))[featureEffectPlay(effect)];
        FeatureFlow flow = new FeatureFlow(postVideo);
        for (int k = call - 1; k >= 0; k--) {
            Opcode opcode = body.get(k).getOpcode();
            if (opcode != Opcode.IF_EQZ && opcode != Opcode.IF_NEZ) continue;
            int side = opcode == Opcode.IF_NEZ ? k + 1 : lands(body, k);
            if (side <= k || side >= call || !(body.get(side) instanceof WideLiteralInstruction) || !body.get(side).getOpcode().setsRegister()
                    || registerA(body.get(side)) != argument || ((WideLiteralInstruction) body.get(side)).getWideLiteral() != 0) continue;
            List<Integer> held = featureBooleans(postVideo, flow, k, registerA(body.get(k)));
            if (held.size() == 1) return new PlayFlag(held.get(0), k, registerA(body.get(k)), null, null);
        }
        throw new IllegalArgumentException("PostVideo never tests one of its booleans before the playback effect");
    }

    /** Where the playback effect's play argument, its first boolean, sits among its argument registers. */
    static int featureEffectPlay(Method effect) {
        int first = effect.getParameterTypes().stream().map(CharSequence::toString).toList().indexOf("Z");
        requireFeature(first >= 0, "the video playback effect takes no boolean");
        return featureVideoOffset(effect, first);
    }

    /**
     * The boolean parameter of [flow]'s method it hands on in [register] at [at], the same one on
     * every path, through moves and Compose's default merges, -1 otherwise. 455's player sets each
     * boolean to merge(mask & bit, flag), and 457's writes the default in place behind a test of
     * the bit; each default followed goes into [defaults] as its mask parameter and bit. [following] holds the copies on the current path only, since the merge and
     * the path skipping it start from one move.
     */
    static int featureHandedBoolean(Map<String, List<Method>> clean, FeatureFlow flow, int at, int register,
            List<int[]> defaults, Set<List<Integer>> following) {
        if (!following.add(List.of(at, register))) return -1;
        try {
            List<Instruction> body = flow.layout.instructions;
            Set<Integer> sources = new HashSet<>();
            for (int write : flow.reaching(at, register)) {
                // 457 writes the default in place, behind a test of its bit: the path skipping the
                // write carries the flag, and that path is the other write reaching here.
                int[] inline = write < 0 ? null : featureInlineDefault(flow, write);
                if (inline != null) {
                    defaults.add(inline);
                    continue;
                }
                int source = -1;
                Opcode opcode = write < 0 ? null : body.get(write).getOpcode();
                if (write < 0) {
                    source = featureParameter(flow.method, register, "Z");
                } else if (opcode == Opcode.MOVE || opcode == Opcode.MOVE_FROM16 || opcode == Opcode.MOVE_16) {
                    source = featureHandedBoolean(clean, flow, write, ((TwoRegisterInstruction) body.get(write)).getRegisterB(), defaults, following);
                } else if (opcode == Opcode.MOVE_RESULT && write > 0 && featureDefaultMerge(clean, body.get(write - 1)) >= 0) {
                    int[] arguments = invokeRegisters(body.get(write - 1));
                    int[] tested = flow.origin(write - 1, arguments[0]);
                    Instruction and = tested == null || tested[0] < 0 ? null : body.get(tested[0]);
                    if (and == null || (and.getOpcode() != Opcode.AND_INT_LIT8 && and.getOpcode() != Opcode.AND_INT_LIT16)) return -1;
                    long bit = ((WideLiteralInstruction) and).getWideLiteral();
                    int[] masked = flow.origin(tested[0], ((TwoRegisterInstruction) and).getRegisterB());
                    int mask = masked == null || masked[0] >= 0 ? -1 : featureParameter(flow.method, masked[1], "I");
                    if (Long.bitCount(bit) != 1 || mask < 0) return -1;
                    defaults.add(new int[]{mask, (int) bit});
                    source = featureHandedBoolean(clean, flow, write - 1, arguments[1], defaults, following);
                }
                if (source < 0) return -1;
                sources.add(source);
            }
            return sources.size() == 1 ? sources.iterator().next() : -1;
        } finally {
            following.remove(List.of(at, register));
        }
    }

    /**
     * Compose's default for a boolean written in place, as 457's player does it: [write] is a 0 or 1
     * into the boolean's register, reached only by falling through an if-eqz right before it on one
     * bit of an int parameter, the default mask, so it runs only while the caller leaves that boolean
     * out. Answers {the mask parameter, the bit}, or null.
     */
    static int[] featureInlineDefault(FeatureFlow flow, int write) {
        List<Instruction> body = flow.layout.instructions;
        if (write < 1 || !featureConstant(body.get(write))) return null;
        long value = ((WideLiteralInstruction) body.get(write)).getWideLiteral();
        Instruction test = body.get(write - 1);
        if ((value != 0 && value != 1) || test.getOpcode() != Opcode.IF_EQZ) return null;
        for (int n = 0; n < body.size(); n++) {
            if (n != write - 1 && (flow.normal.get(n).contains(write) || flow.exceptional.get(n).contains(write))) return null;
        }
        int[] tested = flow.origin(write - 1, registerA(test));
        if (tested == null || tested[0] < 0) return null;
        int[] masked = featureMaskedBit(flow, tested[0]);
        if (masked == null || Integer.bitCount(masked[0]) != 1) return null;
        int[] from = flow.origin(tested[0], masked[1]);
        int mask = from == null || from[0] >= 0 ? -1 : featureParameter(flow.method, from[1], "I");
        return mask < 0 ? null : new int[]{mask, masked[0]};
    }

    /** The bit the and-int at [at] keeps and the register it keeps it from, as {bit, register}, or null. */
    static int[] featureMaskedBit(FeatureFlow flow, int at) {
        Instruction and = flow.layout.instructions.get(at);
        if (and.getOpcode() == Opcode.AND_INT_LIT8 || and.getOpcode() == Opcode.AND_INT_LIT16) {
            return new int[]{((NarrowLiteralInstruction) and).getNarrowLiteral(), ((TwoRegisterInstruction) and).getRegisterB()};
        }
        if (and.getOpcode() != Opcode.AND_INT) return null;
        ThreeRegisterInstruction three = (ThreeRegisterInstruction) and;
        for (int[] pair : new int[][]{{three.getRegisterB(), three.getRegisterC()}, {three.getRegisterC(), three.getRegisterB()}}) {
            int[] constant = flow.origin(at, pair[0]);
            if (constant != null && constant[0] >= 0 && featureConstant(flow.layout.instructions.get(constant[0]))) {
                return new int[]{((NarrowLiteralInstruction) flow.layout.instructions.get(constant[0])).getNarrowLiteral(), pair[1]};
            }
        }
        return null;
    }

    /**
     * The 0 or 1 [call] answers in place of its boolean when it's Compose's default merge, a static
     * (IZ)Z returning the boolean while the int is 0 and its own constant otherwise, else -1.
     */
    static int featureDefaultMerge(Map<String, List<Method>> clean, Instruction call) {
        if (call.getOpcode() != Opcode.INVOKE_STATIC || !(((ReferenceInstruction) call).getReference() instanceof MethodReference)) return -1;
        MethodReference called = (MethodReference) ((ReferenceInstruction) call).getReference();
        if (!called.getReturnType().equals("Z")
                || !called.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("I", "Z"))) return -1;
        List<Method> found = clean.getOrDefault(featureSig(called), List.of());
        if (found.size() != 1 || found.get(0).getImplementation() == null) return -1;
        List<Instruction> b = instructions(found.get(0));
        if (found.get(0).getImplementation().getRegisterCount() != 2 || b.size() != 3) return -1;
        Instruction test = b.get(0), value = b.get(1), answer = b.get(2);
        boolean returnsFlag = test.getOpcode() == Opcode.IF_EQZ && ((OneRegisterInstruction) test).getRegisterA() == 0
                && ((OffsetInstruction) test).getCodeOffset() == test.getCodeUnits() + value.getCodeUnits()
                && value.getOpcode() == Opcode.CONST_4 && ((OneRegisterInstruction) value).getRegisterA() == 1
                && answer.getOpcode() == Opcode.RETURN && ((OneRegisterInstruction) answer).getRegisterA() == 1;
        long literal = returnsFlag ? ((WideLiteralInstruction) value).getWideLiteral() : -1;
        return literal == 0 || literal == 1 ? (int) literal : -1;
    }

    /**
     * 455's PostVideo builds a lambda, handing it the flag, and the lambda keeps it in a field it
     * tests before composing Instagram's video player: the player plays by a 1 only on the field's
     * true side, and hands its boolean to the effect unchanged, or through Compose's default merge
     * while the lambda's mask leaves the bit clear. So the flag is followed from that test to the
     * field, to the constructor's boolean stored there, and to what PostVideo passes.
     */
    static PlayFlag featureLambdaPlayFlag(Map<String, List<Method>> clean, Method postVideo, Method effect) {
        Method player = featureTarget(clean, m -> holdsNote(m, VIDEO_PLAYER_NOTE), "video player");
        requireFeature(AccessFlags.STATIC.isSet(player.getAccessFlags()), "the video player isn't static");
        List<Instruction> playerBody = instructions(player);
        int effectCall = featureOne(callSites(playerBody, featureSig(effect)), "the video player's call to the playback effect");
        List<int[]> defaults = new ArrayList<>();
        int playerPlay = featureHandedBoolean(clean, new FeatureFlow(player), effectCall,
                invokeRegisters(playerBody.get(effectCall))[featureEffectPlay(effect)], defaults, new HashSet<>());
        requireFeature(playerPlay >= 0, "the video player doesn't hand the playback effect one of its booleans unchanged");

        String playerSig = featureSig(player);
        List<Instruction> postBody = instructions(postVideo);
        Set<String> built = new HashSet<>();
        for (Instruction i : postBody) if (i.getOpcode() == Opcode.NEW_INSTANCE) built.add(reference(i));
        List<Method> hosts = new ArrayList<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (built.contains(m.getDefiningClass()) && !callSites(m, playerSig).isEmpty()) hosts.add(m);
        }
        Method host = featureOne(hosts, "the lambda PostVideo composes the video player through");
        String lambda = host.getDefiningClass();
        List<Instruction> body = instructions(host);
        FeatureFlow hostFlow = new FeatureFlow(host);
        int call = featureOne(callSites(body, playerSig), "the lambda's call to the video player");
        int argument = invokeRegisters(body.get(call))[featureVideoOffset(player, playerPlay)];
        // A default mask with the flag's bit set would have the player drop the lambda's flag for its default.
        for (int[] d : defaults) {
            int[] mask = hostFlow.origin(call, invokeRegisters(body.get(call))[featureVideoOffset(player, d[0])]);
            requireFeature(mask != null && mask[0] >= 0 && featureConstant(body.get(mask[0])),
                    "the lambda's default mask for the video player isn't one constant");
            requireFeature((((WideLiteralInstruction) body.get(mask[0])).getWideLiteral() & d[1]) == 0,
                    "the lambda leaves the video player's play flag to its default");
        }
        Set<Integer> arrived = hostFlow.reaching(call, argument);
        requireFeature(arrived.stream().allMatch(k -> k >= 0 && featureConstant(body.get(k))
                        && (((WideLiteralInstruction) body.get(k)).getWideLiteral() & ~1L) == 0)
                        && arrived.stream().anyMatch(k -> ((WideLiteralInstruction) body.get(k)).getWideLiteral() == 1),
                "the lambda's play argument to the video player isn't a 0 or a 1, with a 1 among them");
        String flag = null;
        for (int k = call - 1; k >= 0 && flag == null; k--) {
            Opcode opcode = body.get(k).getOpcode();
            if (opcode != Opcode.IF_EQZ && opcode != Opcode.IF_NEZ) continue;
            // The false side can be past the call, which a goto comes back to.
            int side = opcode == Opcode.IF_NEZ ? k + 1 : lands(body, k);
            if (side <= k || !(body.get(side) instanceof WideLiteralInstruction) || !body.get(side).getOpcode().setsRegister()
                    || registerA(body.get(side)) != argument || ((WideLiteralInstruction) body.get(side)).getWideLiteral() != 0) continue;
            flag = featureOwnBoolean(hostFlow, k, registerA(body.get(k)), lambda);
        }
        requireFeature(flag != null, "the video player's lambda never tests one of its booleans before the player");

        // The constructor PostVideo calls stores one of its booleans in the field, and nothing else writes it.
        List<Method> stores = new ArrayList<>();
        int store = -1;
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!m.getDefiningClass().equals(lambda)) continue;
            List<Instruction> b = instructions(m);
            for (int k = 0; k < b.size(); k++) {
                if (b.get(k).getOpcode() == Opcode.IPUT_BOOLEAN && reference(b.get(k)).equals(flag)) { stores.add(m); store = k; }
            }
        }
        Method init = featureOne(stores, "the lambda's store of its play flag");
        FeatureFlow initFlow = new FeatureFlow(init);
        TwoRegisterInstruction put = (TwoRegisterInstruction) instructions(init).get(store);
        int[] value = initFlow.origin(store, put.getRegisterA());
        int[] self = featureObjectOrigin(initFlow, store, put.getRegisterB());
        int index = value == null || value[0] >= 0 ? -1 : featureParameter(init, value[1], "Z");
        requireFeature(init.getName().equals("<init>") && index >= 0 && self != null && self[0] < 0 && featureIsThis(init, self[1]),
                "the lambda's constructor doesn't keep one of its booleans as the play flag");
        int construct = featureOne(callSites(postBody, featureSig(init)).stream().filter(k ->
                postBody.get(k).getOpcode() == Opcode.INVOKE_DIRECT || postBody.get(k).getOpcode() == Opcode.INVOKE_DIRECT_RANGE).toList(),
                "PostVideo's construction of the video player's lambda");

        // Back through PostVideo's copies of the flag to where it reads it.
        FeatureFlow flow = new FeatureFlow(postVideo);
        int read = construct, register = invokeRegisters(postBody.get(construct))[1 + featureVideoOffset(init, index)];
        while (true) {
            Set<Integer> writes = flow.reaching(read, register);
            if (writes.size() != 1 || writes.contains(-1)) break;
            int write = writes.iterator().next();
            Opcode opcode = postBody.get(write).getOpcode();
            if (opcode != Opcode.MOVE && opcode != Opcode.MOVE_FROM16 && opcode != Opcode.MOVE_16) break;
            read = write;
            register = ((TwoRegisterInstruction) postBody.get(write)).getRegisterB();
        }
        List<Integer> held = featureBooleans(postVideo, flow, read, register);
        requireFeature(held.size() == 1, "PostVideo doesn't hand the video player's lambda one of its booleans");
        return new PlayFlag(held.get(0), read, register, host, player);
    }

    /** The field of [owner] that [register] holds at [use], read by iget-boolean from `this` on every path, or null. */
    static String featureOwnBoolean(FeatureFlow flow, int use, int register, String owner) {
        int[] read = flow.origin(use, register);
        if (read == null || read[0] < 0) return null;
        Instruction get = flow.layout.instructions.get(read[0]);
        if (get.getOpcode() != Opcode.IGET_BOOLEAN) return null;
        int[] self = featureObjectOrigin(flow, read[0], ((TwoRegisterInstruction) get).getRegisterB());
        FieldReference field = (FieldReference) ((ReferenceInstruction) get).getReference();
        return self != null && self[0] < 0 && featureIsThis(flow.method, self[1]) && field.getDefiningClass().equals(owner) ? field.toString() : null;
    }
}
