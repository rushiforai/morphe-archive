package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** Pin video autoplay, sound and pinch zoom. */
abstract class VideoRules extends SaveRules {
    VideoRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    static final String ORGANIC_CLOSEUP = "Lcom/pinterest/feature/pin/closeup/presenter/OrganicPinCloseupPresenter;",
            PROMOTED_CLOSEUP = "Lcom/pinterest/feature/pin/closeup/presenter/PromotedPinCloseupPresenter;",
            UNBIND_RESET = "onUnbind$lambda$0",
            VIDEO_MODULE = "Lcom/pinterest/activity/pin/view/modules/PinCloseupVideoModule;",
            LOAD_SAVED_MUTE_STATE = "loadSavedMuteState",
            ROUNDED_CORNERS_LAYOUT = "Lcom/pinterest/design/widget/RoundedCornersLayout;",
            PINCH_CONTEXT = "Lcom/pinterest/feature/search/visual/PinchToZoomTransitionContext;",
            PINCH_HANDLER = "onHandleTransitionFromPinchToZoom", PINCH_SOURCE = "p2z";

    /** The saved video state getter the organic pin page's unbind reads its pin's state with, right before its one reset. */
    MethodReference videoStateGetter() {
        Method unbind = clean.methods.get(ORGANIC_CLOSEUP + "->onUnbind()V");
        if (unbind == null || unbind.getImplementation() == null) return null;
        List<Instruction> body = instructions(unbind);
        MethodReference found = null;
        int resets = 0;
        for (int at = 2; at < body.size(); at++) {
            if (body.get(at).getOpcode() != Opcode.INVOKE_STATIC || !(reference(body.get(at)) instanceof MethodReference reset)
                    || !reset.getDefiningClass().equals(ORGANIC_CLOSEUP) || !reset.getName().equals(UNBIND_RESET)) continue;
            resets++;
            if (body.get(at - 2).getOpcode() == Opcode.INVOKE_STATIC && reference(body.get(at - 2)) instanceof MethodReference got
                    && descriptor(got).startsWith("(Ljava/lang/String;)") && descriptor(reset).equals("(" + got.getReturnType() + ")Lkotlin/Unit;"))
                found = got;
        }
        return resets == 1 ? found : null;
    }

    /** The return of the fresh state [m] builds when the saved one it cast to [state] is null, in one straight run. -1 when there's none. */
    int freshReturn(Method m, String state) {
        List<Instruction> body = instructions(m);
        Layout layout = new Layout(m.getImplementation());
        int cast = -1, casts = 0;
        for (int at = 0; at < body.size(); at++)
            if (body.get(at).getOpcode() == Opcode.CHECK_CAST && reference(body.get(at)) instanceof TypeReference t && t.getType().equals(state)) {
                cast = at;
                casts++;
            }
        if (casts != 1 || cast + 1 >= body.size() || body.get(cast + 1).getOpcode() != Opcode.IF_EQZ
                || firstRegister(body.get(cast + 1)) != firstRegister(body.get(cast))) return -1;
        int start = branchTarget(layout, cast + 1);
        if (start < 0) return -1;
        FeatureFlow graph = new FeatureFlow(m);
        for (int at = start; at < body.size(); at++) {
            if (at > start && !onlyFrom(graph, at, at - 1)) return -1;
            if (body.get(at).getOpcode() == Opcode.RETURN_OBJECT) return at;
            if (body.get(at) instanceof OffsetInstruction || body.get(at).getOpcode() == Opcode.THROW) return -1;
        }
        return -1;
    }

    /**
     * The index of the play in [m] when [m] is the idea pin page's start of its video: no
     * parameters, it reads and clears another class's pending flag, seeks the video to a time
     * and plays it. -1 otherwise.
     */
    int ideaPinPlay(Method m) {
        if (m.getImplementation() == null || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals("V")) return -1;
        List<Instruction> body = instructions(m);
        int play = -1, plays = 0;
        for (int at = 0; at < body.size(); at++)
            if (body.get(at).getOpcode() == Opcode.INVOKE_INTERFACE && reference(body.get(at)) instanceof MethodReference r
                    && r.getName().equals("play") && descriptor(r).equals("()V")) {
                play = at;
                plays++;
            }
        if (plays != 1 || play < 1 || play + 1 >= body.size()) return -1;
        MethodReference played = (MethodReference) reference(body.get(play));
        if (body.get(play - 1).getOpcode() != Opcode.INVOKE_INTERFACE || !(reference(body.get(play - 1)) instanceof MethodReference seek)
                || !seek.getDefiningClass().equals(played.getDefiningClass()) || !descriptor(seek).equals("(JZ)V")
                || arguments(body.get(play)).size() != 1 || arguments(body.get(play - 1)).isEmpty()
                || !arguments(body.get(play - 1)).get(0).equals(arguments(body.get(play)).get(0))) return -1;
        Set<String> read = new HashSet<>(), cleared = new HashSet<>();
        for (int at = 0; at < play; at++) {
            if (!(reference(body.get(at)) instanceof FieldReference f) || f.getDefiningClass().equals(m.getDefiningClass())) continue;
            if (body.get(at).getOpcode() == Opcode.IGET_BOOLEAN) read.add(f.toString());
            if (body.get(at).getOpcode() == Opcode.IPUT_BOOLEAN) cleared.add(f.toString());
        }
        read.retainAll(cleared);
        return read.isEmpty() ? -1 : play;
    }

    /**
     * Pin video playback (#48), Don't autoplay pin videos. The saved video state getter asks the
     * hook right in front of returning the fresh state it builds for a video with nothing saved,
     * and stores the answer in that state's paused flag. Each pin page's unbind reset stores the
     * hook's answer in place of its false. The idea pin page's start asks right in front of its
     * play and skips only the play on yes.
     */
    void pinVideoAutoplay(Contract c) {
        String hook = c.strings.get(0);
        MethodReference getter = videoStateGetter();
        if (getter == null) fail("the organic pin page's unbind no longer reads its video's saved state right before its reset");
        String state = getter == null ? null : getter.getReturnType();
        boolean ok = getter != null;
        String paused = null;
        for (String type : List.of(ORGANIC_CLOSEUP, PROMOTED_CLOSEUP)) {
            Method reset = state == null ? null : clean.methods.get(type + "->" + UNBIND_RESET + "(" + state + ")Lkotlin/Unit;");
            if (reset == null || reset.getImplementation() == null) {
                if (state != null) fail(type + " has no reset of its video's saved state");
                ok = false;
                continue;
            }
            List<Instruction> before = instructions(reset);
            int store = -1, stores = 0;
            for (int at = 0; at < before.size(); at++) if (before.get(at).getOpcode() == Opcode.IPUT_BOOLEAN) { store = at; stores++; }
            if (stores != 1 || store < 1 || before.get(store - 1).getOpcode() != Opcode.CONST_4
                    || ((NarrowLiteralInstruction) before.get(store - 1)).getNarrowLiteral() != 0
                    || firstRegister(before.get(store - 1)) != firstRegister(before.get(store))) {
                fail(type + "'s reset no longer stores a false in its video's saved state");
                ok = false;
                continue;
            }
            String flag = String.valueOf(reference(before.get(store)));
            if (paused == null) paused = flag;
            else if (!paused.equals(flag)) { fail("the two pin pages reset different flags"); ok = false; }
            Method m = actual(reset);
            List<Integer> sites = calls(m, hook, 1);
            if (m == null || sites.size() != 1) { ok = false; continue; }
            List<Instruction> body = instructions(m);
            int at = sites.get(0), register = firstRegister(before.get(store - 1));
            boolean placed = at == store && at + 2 < body.size() && arguments(body.get(at)).isEmpty()
                    && body.get(at - 1).getOpcode() == Opcode.CONST_4
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == register
                    && body.get(at + 2).getOpcode() == Opcode.IPUT_BOOLEAN && firstRegister(body.get(at + 2)) == register
                    && String.valueOf(reference(body.get(at + 2))).equals(flag)
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
            if (placed) remove(m, at, at + 2);
            else { fail(hook + " doesn't hand its answer to the flag " + m + " clears"); ok = false; }
        }

        Method stock = getter == null ? null : clean.methods.get(getter.toString());
        if (getter != null && (stock == null || stock.getImplementation() == null)) { fail("the video state getter " + getter + " isn't in the clean APK"); ok = false; }
        int fresh = stock == null || stock.getImplementation() == null ? -1 : freshReturn(stock, state);
        if (stock != null && stock.getImplementation() != null && fresh < 0) {
            fail("the video state getter's fresh state isn't built and returned in one straight run");
            ok = false;
        }
        Method g = fresh < 0 ? null : actual(stock);
        List<Integer> asked = calls(g, hook, 1);
        if (g != null && asked.size() == 1 && paused != null) {
            List<Instruction> body = instructions(g);
            int at = asked.get(0), returned = firstRegister(instructions(stock).get(fresh));
            boolean placed = at == fresh && at + 3 < body.size() && arguments(body.get(at)).isEmpty()
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) != returned
                    && body.get(at + 2).getOpcode() == Opcode.IPUT_BOOLEAN && firstRegister(body.get(at + 2)) == firstRegister(body.get(at + 1))
                    && ((TwoRegisterInstruction) body.get(at + 2)).getRegisterB() == returned
                    && String.valueOf(reference(body.get(at + 2))).equals(paused)
                    && body.get(at + 3).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(at + 3)) == returned
                    && onlyFrom(g, at + 1, at) && onlyFrom(g, at + 2, at + 1) && onlyFrom(g, at + 3, at + 2);
            if (placed) remove(g, at, at + 3);
            else { fail(hook + " doesn't set the paused flag of the fresh state " + g + " returns"); ok = false; }
        } else ok = false;

        List<Method> starts = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (!ROUNDED_CORNERS_LAYOUT.equals(cd.getSuperclass())) continue;
            for (Method m : cd.getMethods()) if (ideaPinPlay(m) >= 0) starts.add(m);
        }
        Method start = unique(starts, "The idea pin page's start of its video");
        Method s = actual(start);
        List<Integer> skipped = calls(s, hook, 1);
        if (start != null && s != null && skipped.size() == 1) {
            int play = ideaPinPlay(start);
            List<Instruction> before = instructions(start), body = instructions(s);
            Layout layout = new Layout(s.getImplementation());
            int at = skipped.get(0);
            boolean placed = at == play && at + 4 < body.size() && arguments(body.get(at)).isEmpty()
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(at + 2).getOpcode() == Opcode.IF_NEZ && firstRegister(body.get(at + 2)) == firstRegister(body.get(at + 1))
                    && branchTarget(layout, at + 2) == at + 4
                    && body.get(at + 3).getOpcode() == before.get(play).getOpcode()
                    && String.valueOf(reference(body.get(at + 3))).equals(String.valueOf(reference(before.get(play))))
                    && arguments(body.get(at + 3)).equals(arguments(before.get(play)))
                    && !arguments(before.get(play)).contains(firstRegister(body.get(at + 1)))
                    && onlyFrom(s, at + 1, at) && onlyFrom(s, at + 2, at + 1) && onlyFrom(s, at + 3, at + 2);
            if (placed) remove(s, at, at + 3);
            else { fail(hook + " doesn't guard only the play in " + s); ok = false; }
        } else ok = false;
        capability(c.callee, ok);
    }

    /** A method with no parameters that starts by reading [flag] and stores it twice or more: the idea pin page's sound setter. */
    boolean setsSound(Method m, String flag) {
        if (m.getImplementation() == null || !m.getParameterTypes().isEmpty() || !m.getReturnType().equals("V")) return false;
        List<Instruction> body = instructions(m);
        if (body.isEmpty() || body.get(0).getOpcode() != Opcode.SGET_BOOLEAN || !String.valueOf(reference(body.get(0))).equals(flag)) return false;
        int stores = 0;
        for (Instruction i : body) if (i.getOpcode() == Opcode.SPUT_BOOLEAN && String.valueOf(reference(i)).equals(flag)) stores++;
        return stores >= 2;
    }

    /**
     * Pin video playback (#48), Start pin videos muted. Each pin page asks the hook first thing
     * where it takes its sound from Pinterest's app-wide sound flag, and on yes stores the answer
     * in the flag: the regular video pin page's loadSavedMuteState, which starts by reading the
     * flag, and the idea pin presenter's start, the one method with no parameters outside the
     * idea pin page that calls the page's sound setter. Pinterest's first instruction follows.
     */
    void pinVideoSound(Contract c) {
        String hook = c.strings.get(0);
        MethodReference getter = videoStateGetter();
        Method video = clean.methods.get(VIDEO_MODULE + "->" + LOAD_SAVED_MUTE_STATE + "()V");
        List<Instruction> start = video == null || video.getImplementation() == null ? List.of() : instructions(video);
        String flag = null;
        if (getter != null && !start.isEmpty() && start.get(0).getOpcode() == Opcode.SGET_BOOLEAN
                && reference(start.get(0)) instanceof FieldReference f && f.getType().equals("Z")
                && f.getDefiningClass().equals(getter.getDefiningClass())) flag = f.toString();
        if (flag == null) {
            fail("the video pin page's " + LOAD_SAVED_MUTE_STATE + " no longer starts by reading Pinterest's sound flag");
            capability(c.callee, false);
            return;
        }
        List<Method> setters = new ArrayList<>();
        for (Method m : clean.methods.values()) if (!m.getDefiningClass().startsWith(OWN) && setsSound(m, flag)) setters.add(m);
        Method setter = unique(setters, "The idea pin page's sound setter");
        List<Method> starts = new ArrayList<>();
        if (setter != null)
            for (Method m : clean.methods.values())
                if (!m.getDefiningClass().startsWith(OWN) && !m.getDefiningClass().equals(setter.getDefiningClass())
                        && m.getImplementation() != null && m.getParameterTypes().isEmpty() && m.getReturnType().equals("V")
                        && !callSites(instructions(m), setter.toString()).isEmpty()) starts.add(m);
        Method idea = setter == null ? null : unique(starts, "The idea pin presenter's start");
        boolean placed = setter != null && idea != null;
        for (Method page : Arrays.asList(video, idea)) {
            if (page == null) continue;
            Method m = actual(page);
            List<Integer> sites = calls(m, hook, 1);
            boolean here = false;
            if (m != null && sites.size() == 1) {
                List<Instruction> before = instructions(page), body = instructions(m);
                Layout layout = new Layout(m.getImplementation());
                int answer = body.size() > 1 ? firstRegister(body.get(1)) : -1;
                here = sites.get(0) == 0 && body.size() > 4 && arguments(body.get(0)).isEmpty()
                        && body.get(1).getOpcode() == Opcode.MOVE_RESULT
                        && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == answer && branchTarget(layout, 2) == 4
                        && body.get(3).getOpcode() == Opcode.SPUT_BOOLEAN && firstRegister(body.get(3)) == answer
                        && String.valueOf(reference(body.get(3))).equals(flag)
                        && body.get(4).getOpcode() == before.get(0).getOpcode()
                        && firstRegister(body.get(4)) == firstRegister(before.get(0))
                        && String.valueOf(reference(body.get(4))).equals(String.valueOf(reference(before.get(0))))
                        && onlyFrom(m, 1, 0) && onlyFrom(m, 2, 1) && onlyFrom(m, 3, 2);
                if (here) remove(m, 0, 4);
            }
            if (m != null && !here) fail(hook + " doesn't set Pinterest's sound flag first thing in " + m);
            placed &= here;
        }
        capability(c.callee, placed);
    }

    /**
     * Pinch to zoom only (#48). The organic pin page's pinch handler starts by reading its
     * context's source and comparing it with the pinch's, then hands the hook its pin and returns
     * on yes. Anything but a pinch, and no, go on to Pinterest's own handler.
     */
    void pinchZoom(Contract c) {
        String hook = c.strings.get(0);
        Method handler = clean.methods.get(ORGANIC_CLOSEUP + "->" + PINCH_HANDLER + "(" + PINCH_CONTEXT + ")V");
        if (handler == null || handler.getImplementation() == null) {
            fail("the pin page's pinch handler isn't in the clean APK");
            capability(c.callee, false);
            return;
        }
        Set<String> sources = new TreeSet<>();
        for (Instruction i : instructions(handler)) {
            if (!(reference(i) instanceof FieldReference f) || !f.getDefiningClass().equals(PINCH_CONTEXT)) continue;
            ClassDef type = clean.classes.get(f.getType());
            if (type != null) for (Field field : type.getFields())
                if (field.getName().equals(PINCH_SOURCE) && field.getType().equals(f.getType()) && AccessFlags.STATIC.isSet(field.getAccessFlags()))
                    sources.add(f.toString());
        }
        if (sources.size() != 1) {
            fail("the pinch handler reads " + sources.size() + " pinch sources, expected 1");
            capability(c.callee, false);
            return;
        }
        String source = sources.iterator().next();
        String sourceType = source.substring(source.lastIndexOf(':') + 1);
        Method m = actual(handler);
        List<Instruction> body = m == null ? List.of() : instructions(m);
        List<Integer> sites = callSites(body, hook);
        boolean placed = false, handsBack = false;
        int value = body.isEmpty() ? -1 : firstRegister(body.get(0));
        if (m != null && sites.size() == 1 && sites.get(0) == 6 && body.size() > 13) {
            Layout layout = new Layout(m.getImplementation());
            int self = parameter(m, -1), context = parameter(m, 0), pinch = firstRegister(body.get(2));
            placed = body.get(0).getOpcode() == Opcode.MOVE_OBJECT_FROM16 && ((TwoRegisterInstruction) body.get(0)).getRegisterB() == context
                    && body.get(1).getOpcode() == Opcode.IGET_OBJECT && firstRegister(body.get(1)) == value
                    && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == value && String.valueOf(reference(body.get(1))).equals(source)
                    && body.get(2).getOpcode() == Opcode.SGET_OBJECT && pinch != value
                    && String.valueOf(reference(body.get(2))).equals(sourceType + "->" + PINCH_SOURCE + ":" + sourceType)
                    && body.get(3).getOpcode() == Opcode.IF_NE && firstRegister(body.get(3)) == value
                    && ((TwoRegisterInstruction) body.get(3)).getRegisterB() == pinch && branchTarget(layout, 3) == 13
                    && body.get(4).getOpcode() == Opcode.MOVE_OBJECT_FROM16 && firstRegister(body.get(4)) == value
                    && ((TwoRegisterInstruction) body.get(4)).getRegisterB() == self
                    && body.get(5).getOpcode() == Opcode.IGET_OBJECT && firstRegister(body.get(5)) == value
                    && ((TwoRegisterInstruction) body.get(5)).getRegisterB() == value
                    && reference(body.get(5)) instanceof FieldReference pin && pin.getDefiningClass().equals(ORGANIC_CLOSEUP) && pin.getName().equals("pin");
            // #48: yes hands the presenter true, as a pinch that springs back does, so the pin
            // pager the pinch's start locked swipes again, then returns.
            handsBack = placed && body.get(8).getOpcode() == Opcode.IF_EQZ && branchTarget(layout, 8) == 13
                    && body.get(9).getOpcode() == Opcode.MOVE_OBJECT_FROM16 && firstRegister(body.get(9)) == value
                    && ((TwoRegisterInstruction) body.get(9)).getRegisterB() == self
                    && body.get(10).getOpcode() == Opcode.CONST_4 && firstRegister(body.get(10)) == pinch
                    && ((NarrowLiteralInstruction) body.get(10)).getNarrowLiteral() == 1
                    && body.get(11).getOpcode() == Opcode.INVOKE_VIRTUAL
                    && String.valueOf(reference(body.get(11))).equals(ORGANIC_CLOSEUP + "->updatePinCloseupViewsFromZoom(Z)V")
                    && ((FiveRegisterInstruction) body.get(11)).getRegisterCount() == 2
                    && ((FiveRegisterInstruction) body.get(11)).getRegisterC() == value
                    && ((FiveRegisterInstruction) body.get(11)).getRegisterD() == pinch
                    && body.get(12).getOpcode() == Opcode.RETURN_VOID;
        }
        if (m != null && !placed) fail(hook + " isn't handed the pin after a check for a pinch at the start of " + m);
        if (m != null && placed && !handsBack) fail("a pinch " + hook + " handles doesn't hand " + m + " back its swipe before it returns");
        guard(m, hook, 0, List.of(value), 6, false, false, handsBack ? 3 : 0);
        capability(c.callee, placed);
    }
}
