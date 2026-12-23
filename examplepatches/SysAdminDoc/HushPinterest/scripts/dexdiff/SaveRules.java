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
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;
import com.android.tools.smali.dexlib2.iface.reference.TypeReference;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static dexdiff.Dex.*;

/** Save sounds, silent saves, the board order and the quick save. */
abstract class SaveRules extends RelatedRules {
    SaveRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /**
     * Custom save sound (#41): every MediaPlayer.create on a raw resource whose id the instruction
     * right before it reads from the save chime's R field goes to the hook, on the same registers
     * and in the same spot, so the move-result after it still takes the player. A sound played as
     * Save is tapped (the tap sound, or the chime a pin page's EventBus save event plays) goes to
     * the tap hook instead (#63). Every other sound stays Pinterest's call, and both hooks fall
     * back to that call when the switch is off.
     */
    void saveSound(Contract c) {
        String hook = c.strings.get(0), tapHook = c.strings.get(1);
        int total = 0;
        for (ClassDef cd : clean.classes.values()) for (Method method : cd.getMethods()) {
            if (method.getImplementation() == null) continue;
            List<Instruction> was = instructions(method);
            List<Integer> raw = callSites(was, MEDIA_PLAYER_CREATE);
            List<Integer> landings = new ArrayList<>(), taps = new ArrayList<>();
            for (int at : raw) {
                String sound = saveSoundAt(was, at);
                if (sound == null) continue;
                if (sound.equals("button_click_5") || method.getName().equals("onEventMainThread")) taps.add(at);
                else landings.add(at);
            }
            if (landings.isEmpty() && taps.isEmpty()) continue;
            total += landings.size() + taps.size();
            Method m = actual(method);
            List<Integer> hooked = landings.isEmpty() ? List.of() : calls(m, hook, landings.size());
            List<Integer> tapped = taps.isEmpty() ? List.of() : calls(m, tapHook, taps.size());
            if (m == null) continue;
            List<Instruction> body = instructions(m);
            if (callSites(body, MEDIA_PLAYER_CREATE).size() != raw.size() - landings.size() - taps.size())
                fail(hook + " left a save sound's player, or took another sound's, in " + m);
            standsIn(m, hook, was, landings, body, hooked);
            standsIn(m, tapHook, was, taps, body, tapped);
        }
        if (total > 0) for (String h : List.of(hook, tapHook)) {
            Method stand = actual(h);
            if (stand != null) fallback(stand, MEDIA_PLAYER_CREATE);
        }
        capability(c.callee, total > 0);
    }

    /** Each of [hooked] took the player call at the same place in [sites], on the same registers. */
    void standsIn(Method m, String hook, List<Instruction> was, List<Integer> sites, List<Instruction> body, List<Integer> hooked) {
        for (int n = 0; n < Math.min(hooked.size(), sites.size()); n++) {
            Instruction old = was.get(sites.get(n));
            if (!arguments(body.get(hooked.get(n))).equals(arguments(old))) fail(hook + " changed its argument registers in " + m);
            edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(hooked.get(n), old);
        }
    }

    /** True when the call at [at] makes a player on two registers from the save chime's R field read just before it. */
    static boolean makesSaveChime(List<Instruction> body, int at) {
        return "success_2".equals(saveSoundAt(body, at));
    }

    /**
     * The save chime's or the tap sound's resource name when the call at [at] makes a player on
     * two registers from that R field read just before it, or null.
     */
    static String saveSoundAt(List<Instruction> body, int at) {
        if (at < 1 || body.get(at).getOpcode() != Opcode.INVOKE_STATIC || arguments(body.get(at)).size() != 2) return null;
        Instruction read = body.get(at - 1);
        if (read.getOpcode() != Opcode.SGET || !(reference(read) instanceof FieldReference f) || !f.getType().equals("I")
                || firstRegister(read) != arguments(body.get(at)).get(1)) return null;
        return f.getName().equals("success_2") || f.getName().equals("button_click_5") ? f.getName() : null;
    }

    static final String REPIN_ANIMATION = "Lcom/pinterest/feature/pin/animation/RepinAnimationData;";

    /** Pinterest's helper for the sound on a save into a board, with where in it that sound's check is asked. */
    record BoardSound(Method helper, int gate) {}

    /** The clean build's [BoardSound] as boardSaveSound describes it, or null in a build that has none. */
    BoardSound boardSound() {
        Set<String> runnables = new TreeSet<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) if (m.getName().equals("run") && descriptor(m).equals("()V")) {
                List<Instruction> body = instructions(m);
                for (int at : callSites(body, MEDIA_PLAYER_CREATE)) if (makesSaveChime(body, at)) runnables.add(cd.getType());
            }
        }
        if (runnables.size() != 1) return null;
        String runnable = runnables.iterator().next();
        List<Method> helpers = new ArrayList<>();
        for (Method m : clean.methods.values()) if (!m.getDefiningClass().startsWith(OWN) && AccessFlags.STATIC.isSet(m.getAccessFlags())
                && descriptor(m).equals("(ZLandroid/view/View;Landroid/content/Context;)V") && instructions(m).stream().anyMatch(i ->
                i.getOpcode() == Opcode.NEW_INSTANCE && reference(i) instanceof TypeReference t && t.getType().equals(runnable))) helpers.add(m);
        if (helpers.size() != 1) return null;
        Method helper = helpers.get(0);
        List<Instruction> was = instructions(helper);
        int made = -1, gate = -1;
        for (int k = 0; k < was.size() && made < 0; k++)
            if (was.get(k).getOpcode() == Opcode.NEW_INSTANCE && reference(was.get(k)) instanceof TypeReference t && t.getType().equals(runnable)) made = k;
        for (int k = made - 1; k >= 0 && gate < 0; k--) {
            Instruction i = was.get(k);
            if (i.getOpcode() == Opcode.INVOKE_STATIC && arguments(i).size() == 1 && reference(i) instanceof MethodReference r
                    && descriptor(r).equals("(Landroid/content/Context;)Z")) gate = k;
        }
        if (gate < 0 || gate + 2 >= was.size() || was.get(gate + 1).getOpcode() != Opcode.MOVE_RESULT || was.get(gate + 2).getOpcode() != Opcode.IF_EQZ
                || firstRegister(was.get(gate + 2)) != firstRegister(was.get(gate + 1))) return null;
        return new BoardSound(helper, gate);
    }

    /** Pinterest's own sound setting: the first static call in the check [sound] asks, or null. */
    MethodReference soundSetting(BoardSound sound) {
        Method asked = clean.methods.get(reference(instructions(sound.helper).get(sound.gate)).toString());
        if (asked != null) for (Instruction i : instructions(asked))
            if (i.getOpcode() == Opcode.INVOKE_STATIC && reference(i) instanceof MethodReference r) return r;
        return null;
    }

    /** True when the clean build's [type] is one of Android's views or is built on one. */
    boolean isView(String type) {
        Set<String> seen = new HashSet<>();
        for (String at = type; at != null && seen.add(at); ) {
            if (at.startsWith("Landroid/view/") || at.startsWith("Landroid/widget/")) return true;
            ClassDef cd = clean.classes.get(at);
            at = cd == null ? null : cd.getSuperclass();
        }
        return false;
    }

    static final String SAVE_BUTTON_LISTENER = "setOneTapButtonClickListener", BOARD_TAB_TOGGLE = "is_undo";

    /**
     * No tap sound when saving (#67). Every call that gives a board tab pin's Save button its tap (a
     * virtual call answering nothing that takes a click listener alone, on a view, in a method named
     * [SAVE_BUTTON_LISTENER]) has the button handed over right in front of it. The one method logging
     * [BOARD_TAB_TOGGLE] branches on the answer it logs, and where that branch lands on a no it asks
     * Pinterest's own sound setting, hands it over and zeroes the register again. The list Save to
     * sheet and the section picker hand their view over first in onViewCreated, and so does the grid
     * sheet where a build has it. A build without the board sound's check, a button, the branch or
     * either list sheet leaves the switch out.
     */
    void silentSaveTaps(Contract c) {
        String buttonHook = c.strings.get(0), saveHook = c.strings.get(1), sheetHook = c.strings.get(2);
        BoardSound sound = boardSound();
        MethodReference setting = sound == null ? null : soundSetting(sound);
        Map<Method, List<Integer>> buttons = new LinkedHashMap<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            for (Method m : cd.getMethods()) {
                if (!m.getName().equals(SAVE_BUTTON_LISTENER) || !m.getReturnType().equals("V") || m.getImplementation() == null) continue;
                List<Instruction> body = instructions(m);
                for (int at = 0; at < body.size(); at++)
                    if (body.get(at).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(body.get(at)) instanceof MethodReference r
                            && descriptor(r).equals("(Landroid/view/View$OnClickListener;)V") && isView(r.getDefiningClass()))
                        buttons.computeIfAbsent(m, k -> new ArrayList<>()).add(at);
            }
        }
        List<Method> toggles = new ArrayList<>(), sheets = listSheetViews();
        for (Method m : clean.holding(BOARD_TAB_TOGGLE)) if (!m.getDefiningClass().startsWith(OWN)) toggles.add(m);
        int[] save = toggles.size() == 1 ? boardTabSave(toggles.get(0)) : null;
        if (setting == null || buttons.isEmpty() || save == null || sheets.size() != 2) { capability(c.callee, false); return; }
        for (Map.Entry<Method, List<Integer>> taps : buttons.entrySet()) {
            Method m = actual(taps.getKey());
            List<Integer> sites = calls(m, buttonHook, taps.getValue().size());
            if (m == null || sites.size() != taps.getValue().size()) continue;
            List<Instruction> body = instructions(m), was = instructions(taps.getKey());
            for (int n = 0; n < sites.size(); n++) {
                int at = sites.get(n), stock = taps.getValue().get(n);
                if (at != stock + n || at + 1 >= body.size() || !arguments(body.get(at)).equals(List.of(arguments(was.get(stock)).get(0)))
                        || !onlyFrom(m, at + 1, at)) fail(buttonHook + " doesn't take the Save button right before its listener in " + m);
                else remove(m, at, at + 1);
            }
        }
        Method m = actual(toggles.get(0));
        List<Integer> sites = calls(m, saveHook, 1);
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int start = save[0], saved = save[1];
            boolean ok = sites.get(0) == start + 2 && start + 4 < body.size() && body.get(start).getOpcode() == Opcode.INVOKE_STATIC
                    && String.valueOf(reference(body.get(start))).equals(setting.toString()) && arguments(body.get(start)).isEmpty()
                    && body.get(start + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(start + 1)) == saved
                    && arguments(body.get(start + 2)).equals(List.of(saved))
                    && body.get(start + 3).getOpcode() == Opcode.CONST_4 && firstRegister(body.get(start + 3)) == saved
                    && ((WideLiteralInstruction) body.get(start + 3)).getWideLiteral() == 0;
            for (int k = 1; ok && k <= 4; k++) ok = onlyFrom(m, start + k, start + k - 1);
            if (!ok) fail(saveHook + " doesn't start the save on a board tab with Pinterest's sound setting in " + m);
            else remove(m, start, start + 4);
        }
        ClassDef grid = boardPicker();
        for (Method view : sheets) answersHandedOver(view, sheetHook);
        if (grid != null) {
            Method created = actual(viewCreated(grid));
            List<Integer> at = calls(created, sheetHook, 1);
            if (created != null && at.size() == 1) {
                if (!leadsWithView(created, at.get(0))) fail(sheetHook + " doesn't take the sheet's view first in " + created);
                else remove(created, at.get(0), at.get(0) + 1);
            }
        }
        capability(c.callee, true);
    }

    /**
     * Where the clean [m] starts saving a pin into a board tab's board, with the register that holds
     * whether it's saved, or null: the if-eqz on the answer it logs under [BOARD_TAB_TOGGLE] lands
     * there, nothing else does, and nothing writes the answer in between.
     */
    int[] boardTabSave(Method m) {
        List<Instruction> body = instructions(m);
        int named = -1, text = -1, test = -1;
        for (int k = 0; k < body.size() && test < 0; k++) {
            Instruction i = body.get(k);
            if (named < 0) { if (reference(i) instanceof StringReference s && s.getString().equals(BOARD_TAB_TOGGLE)) named = k; }
            else if (text < 0) {
                if (k > named + 3) return null;
                if (i.getOpcode() == Opcode.INVOKE_STATIC && String.valueOf(reference(i)).equals("Ljava/lang/String;->valueOf(Z)Ljava/lang/String;")) text = k;
            } else {
                int saved = arguments(body.get(text)).get(0);
                if (i.getOpcode() == Opcode.IF_EQZ && firstRegister(i) == saved) test = k;
                else if (writes(i, saved)) return null;
            }
        }
        if (test < 0) return null;
        Layout layout = new Layout(m.getImplementation());
        int saved = arguments(body.get(text)).get(0);
        int start = layout.addresses.indexOf(layout.addresses.get(test) + ((OffsetInstruction) body.get(test)).getCodeOffset());
        return start > 0 && saved <= 15 && onlyFrom(new FeatureFlow(m), start, test) ? new int[] {start, saved} : null;
    }

    /**
     * The sound for a save into a board (#48). The runnable whose run() makes the save chime's
     * player is posted by one static helper taking (Z, View, Context). Its last static call
     * before it makes the runnable, taking the context alone and answering a boolean, goes
     * straight to an if-eqz that skips the sound; the hook goes in front of that if-eqz on the
     * answer and the context and answers it back. With it, the one-tap save (the one instance
     * method answering nothing whose middle parameter is the repin animation, between two
     * objects) starts by reading Pinterest's own sound setting, the first static call in that
     * check, into v0 and handing it to the one-tap hook. A build without the helper leaves both out.
     */
    void boardSaveSound(Contract c) {
        String hook = c.strings.get(0), quickHook = c.strings.get(1), pickHook = c.strings.get(2), pickerHook = c.strings.get(3);
        BoardSound sound = boardSound();
        if (sound == null) { capability(c.callee, false); return; }
        Method helper = sound.helper;
        int gate = sound.gate;
        List<Instruction> was = instructions(helper);
        int allowed = firstRegister(was.get(gate + 1)), context = arguments(was.get(gate)).get(0);
        Method m = actual(helper);
        List<Integer> sites = calls(m, hook, 1);
        boolean ok = false;
        if (m != null && sites.size() == 1) {
            List<Instruction> body = instructions(m);
            int at = sites.get(0);
            // The board pick's three instructions at the helper's start move the check along.
            int shift = callSites(body, pickHook).isEmpty() ? 0 : 3;
            ok = at == gate + 2 + shift && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(allowed, context))
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == allowed
                    && body.get(at + 2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(at + 2)) == allowed
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
            if (!ok) fail(hook + " doesn't answer the board save sound's check right in front of its test in " + m);
            else remove(m, at, at + 2);
        }
        capability(c.callee, ok);
        if (ok) {
            quickSaveSound(quickHook, (MethodReference) reference(was.get(gate)));
            boardPickSound(pickHook, pickerHook, helper, m, (MethodReference) reference(was.get(gate)));
        }
    }

    /**
     * The sound at the board pick (#63): the chime helper starts by reading Pinterest's sound
     * setting, the first static call in its sound [check], into v0 and handing it with the
     * context, the helper's last register, to the pick hook. Every Save to sheet (a fragment
     * that reads the pin page's Save button extra into a boolean field of its own) starts its
     * onCreate(Bundle) with the picker hook. A build where the patch can't place these leaves
     * all of them out.
     */
    void boardPickSound(String hook, String pickerHook, Method helper, Method m, MethodReference check) {
        Method asked = clean.methods.get(check.toString());
        MethodReference setting = null;
        if (asked != null) for (Instruction i : instructions(asked))
            if (i.getOpcode() == Opcode.INVOKE_STATIC && reference(i) instanceof MethodReference r) { setting = r; break; }
        int registers = helper.getImplementation().getRegisterCount(), context = registers - 1;
        List<Method> starts = new ArrayList<>();
        for (ClassDef cd : clean.classes.values()) {
            if (cd.getType().startsWith(OWN)) continue;
            boolean reads = false;
            for (Method x : cd.getMethods()) if (readsCloseupSourceInto(x, cd.getType())) { reads = true; break; }
            if (!reads) continue;
            List<Method> creates = new ArrayList<>();
            for (Method x : cd.getMethods()) if (x.getName().equals("onCreate") && descriptor(x).equals("(Landroid/os/Bundle;)V")
                    && !AccessFlags.STATIC.isSet(x.getAccessFlags()) && x.getImplementation() != null) creates.add(x);
            if (creates.size() == 1) starts.add(creates.get(0));
        }
        if (setting == null || registers <= 3 || context > 15 || starts.isEmpty()) return;
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return;
        List<Instruction> body = instructions(m);
        boolean ok = sites.get(0) == 2 && body.get(0).getOpcode() == Opcode.INVOKE_STATIC
                && String.valueOf(reference(body.get(0))).equals(setting.toString()) && arguments(body.get(0)).isEmpty()
                && body.get(1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(1)) == 0
                && arguments(body.get(2)).equals(List.of(0, context)) && onlyFrom(m, 1, 0) && onlyFrom(m, 2, 1);
        if (!ok) fail(hook + " doesn't start " + m + " with Pinterest's sound setting and the context");
        else remove(m, 0, 3);
        for (Method start : starts) {
            Method p = actual(start);
            List<Integer> at = calls(p, pickerHook, 1);
            if (p == null || at.size() != 1) continue;
            if (at.get(0) != 0 || !arguments(instructions(p).get(0)).isEmpty()) fail(pickerHook + " doesn't start " + p);
            else remove(p, 0, 1);
        }
    }

    /** True when [m] loads the pin page Save button extra and, a few instructions on, writes a boolean field of [owner]. */
    static boolean readsCloseupSourceInto(Method m, String owner) {
        if (m.getImplementation() == null) return false;
        List<Instruction> body = instructions(m);
        for (int k = 0; k < body.size(); k++) {
            if (!(reference(body.get(k)) instanceof StringReference s) || !s.getString().equals("com.pinterest.EXTRA_CLOSEUP_TOPLEVEL_SOURCE")) continue;
            for (int n = k + 1; n < Math.min(body.size(), k + 12); n++)
                if (body.get(n).getOpcode() == Opcode.IPUT_BOOLEAN && reference(body.get(n)) instanceof FieldReference f
                        && f.getDefiningClass().equals(owner)) return true;
        }
        return false;
    }

    /** The one-tap save's start, as boardSaveSound describes it, for the sound check [check] the board save asks. */
    void quickSaveSound(String hook, MethodReference check) {
        Method asked = clean.methods.get(check.toString());
        List<Instruction> checkBody = asked == null ? List.of() : instructions(asked);
        MethodReference setting = null;
        for (Instruction i : checkBody) if (i.getOpcode() == Opcode.INVOKE_STATIC && reference(i) instanceof MethodReference r) { setting = r; break; }
        List<Method> saves = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || AccessFlags.STATIC.isSet(m.getAccessFlags()) || AccessFlags.ABSTRACT.isSet(m.getAccessFlags())
                    || m.getImplementation() == null || !m.getReturnType().equals("V") || m.getParameterTypes().size() != 3) continue;
            List<? extends CharSequence> p = m.getParameterTypes();
            if (p.get(1).toString().equals(REPIN_ANIMATION) && p.get(0).toString().startsWith("L") && p.get(2).toString().startsWith("L")) saves.add(m);
        }
        if (setting == null || saves.size() != 1 || parameter(saves.get(0), -1) < 1) return;
        Method m = actual(saves.get(0));
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return;
        List<Instruction> body = instructions(m);
        boolean ok = sites.get(0) == 2 && body.size() > 3 && body.get(0).getOpcode() == Opcode.INVOKE_STATIC
                && String.valueOf(reference(body.get(0))).equals(setting.toString()) && arguments(body.get(0)).isEmpty()
                && body.get(1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(1)) == 0
                && arguments(body.get(2)).equals(List.of(0)) && onlyFrom(m, 1, 0) && onlyFrom(m, 2, 1);
        if (!ok) fail(hook + " doesn't start " + m + " with Pinterest's sound setting");
        else remove(m, 0, 3);
    }

    /**
     * Expand board list (#33): the Save to sheet's height, the one class it builds whose toString
     * starts with the height's state text, asks the hook for its percentage right in front of the
     * getter's only return, and the answer goes back where the percentage was.
     */
    static final String DEFAULT_BOARD_SORT = "alphabetical", BOARD_PICKER_FIELDS = "BOARD_PICKER_FRAGMENT",
            BOARD_SORT_UTILS = "BoardSortUtils: myUser is null, Fail to update board sort option",
            BOARD_SORT_BY_KEY = "getOptionByApiKey";

    /**
     * The board picker's request for all your boards in [m]: the first call after the picker's
     * fields are named that takes four strings, its sort (filter, sort, fields, page size) in the
     * register DEFAULT_BOARD_SORT went into. -1 when [m] has none, like the board section picker,
     * which sets its sort as a query value.
     */
    static boolean loadsDefaultSort(Instruction load, int register) {
        return load.getOpcode() == Opcode.CONST_STRING && firstRegister(load) == register
                && reference(load) instanceof StringReference s && s.getString().equals(DEFAULT_BOARD_SORT);
    }

    static int boardRequestCall(Method m) {
        List<Instruction> body = instructions(m);
        int fields = -1;
        for (int at = 0; at < body.size() && fields < 0; at++)
            if (reference(body.get(at)) instanceof FieldReference f && f.getName().equals(BOARD_PICKER_FIELDS)) fields = at;
        if (fields < 0) return -1;
        for (int at = fields; at < body.size(); at++) {
            Instruction i = body.get(at);
            if (!i.getOpcode().name().startsWith("INVOKE") || !(reference(i) instanceof MethodReference called)
                    || !descriptor(called).startsWith("(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)")) continue;
            List<Integer> passed = arguments(i);
            int sort = passed.size() > (i.getOpcode().name().startsWith("INVOKE_STATIC") ? 1 : 2)
                    ? passed.get(i.getOpcode().name().startsWith("INVOKE_STATIC") ? 1 : 2) : -1;
            // 14.45.0 loaded the default into the sort's register. 14.46.0 loads it into another and
            // moves it over the sort when the caller gave none, so that move counts too.
            for (int k = 0; k < at; k++) {
                Instruction load = body.get(k);
                if (loadsDefaultSort(load, sort)) return at;
                if ((load.getOpcode() == Opcode.MOVE_OBJECT || load.getOpcode() == Opcode.MOVE_OBJECT_FROM16 || load.getOpcode() == Opcode.MOVE_OBJECT_16)
                        && firstRegister(load) == sort) {
                    int from = ((TwoRegisterInstruction) load).getRegisterB();
                    for (int j = 0; j < k; j++) if (loadsDefaultSort(body.get(j), from)) return at;
                }
            }
            return -1;
        }
        return -1;
    }

    /**
     * Board order when saving (#48). The board picker's request for all your boards hands its
     * sort to the extension right in front of the call and gets the answer back in the same
     * register. The signed-in user's getter hands the extension the user's board order key in
     * front of each return, and skips that when there's no user.
     */
    void boardOrder(Contract c) {
        String pickerHook = c.strings.get(0), profileHook = c.strings.get(1);
        List<Method> requests = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            if (clean.texts.getOrDefault(m.toString(), Set.of()).contains(DEFAULT_BOARD_SORT)
                    && fieldNames(m).contains(BOARD_PICKER_FIELDS) && boardRequestCall(m) >= 0) requests.add(m);
        }
        Method request = unique(requests, "Board picker request for your boards");
        Method m = actual(request);
        List<Integer> sites = calls(m, pickerHook, 1);
        boolean asked = false;
        if (request != null && m != null && sites.size() == 1) {
            List<Instruction> before = instructions(request), body = instructions(m);
            Instruction stock = before.get(boardRequestCall(request));
            int at = sites.get(0);
            List<Integer> passed = arguments(body.get(at));
            int sort = passed.size() == 1 ? passed.get(0) : -1;
            Instruction call = at + 2 < body.size() ? body.get(at + 2) : null;
            asked = sort >= 0 && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == sort
                    && call != null && call.getOpcode() == stock.getOpcode()
                    && String.valueOf(reference(call)).equals(String.valueOf(reference(stock)))
                    && arguments(call).equals(arguments(stock)) && arguments(stock).contains(sort)
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
            if (asked) remove(m, at, at + 2);
            else fail(pickerHook + " doesn't take the board picker's sort right in front of its request in " + m);
        }

        List<Method> readers = new ArrayList<>();
        Set<String> owners = new TreeSet<>();
        for (Method r : clean.methods.values())
            if (!r.getDefiningClass().startsWith(OWN) && clean.texts.getOrDefault(r.toString(), Set.of()).contains(BOARD_SORT_UTILS))
                owners.add(r.getDefiningClass());
        for (Method r : clean.methods.values()) {
            if (!owners.contains(r.getDefiningClass()) || r.getImplementation() == null) continue;
            for (Instruction i : instructions(r))
                if (reference(i) instanceof MethodReference called && called.getName().equals(BOARD_SORT_BY_KEY)) { readers.add(r); break; }
        }
        Method reader = unique(readers, "Profile board order reader");
        MethodReference sortKey = null, user = null;
        if (reader != null) {
            List<Instruction> body = instructions(reader);
            int byKey = -1;
            for (int at = 0; at < body.size() && byKey < 0; at++)
                if (reference(body.get(at)) instanceof MethodReference called && called.getName().equals(BOARD_SORT_BY_KEY)) byKey = at;
            if (byKey >= 2 && reference(body.get(byKey - 2)) instanceof MethodReference key && key.getParameterTypes().isEmpty()
                    && key.getReturnType().equals("Ljava/lang/String;")) sortKey = key;
            for (int at = 0; sortKey != null && user == null && at < byKey; at++)
                if (reference(body.get(at)) instanceof MethodReference got && got.getParameterTypes().isEmpty()
                        && got.getReturnType().equals(sortKey.getDefiningClass())) user = got;
        }
        Method getter = user == null ? null : clean.methods.get(user.toString());
        if (reader != null && getter == null) fail("the signed-in user's getter the profile's board order reads isn't in the clean APK");
        Method g = actual(getter);
        int returns = 0;
        if (getter != null) for (Instruction i : instructions(getter)) if (i.getOpcode() == Opcode.RETURN_OBJECT) returns++;
        List<Integer> tells = calls(g, profileHook, returns);
        boolean told = g != null && returns > 0 && tells.size() == returns;
        if (told) {
            List<Instruction> body = instructions(g);
            Layout layout = new Layout(g.getImplementation());
            for (int site : tells) {
                int at = site - 3;
                boolean placed = at >= 0 && site + 1 < body.size() && body.get(at).getOpcode() == Opcode.IF_EQZ
                        && body.get(site + 1).getOpcode() == Opcode.RETURN_OBJECT;
                if (placed) {
                    int answer = firstRegister(body.get(site + 1));
                    placed = firstRegister(body.get(at)) == answer
                            && layout.addresses.get(at) + ((OffsetInstruction) body.get(at)).getCodeOffset() == layout.addresses.get(site + 1)
                            && String.valueOf(reference(body.get(at + 1))).equals(String.valueOf(sortKey))
                            && arguments(body.get(at + 1)).equals(List.of(answer))
                            && body.get(at + 2).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                            && arguments(body.get(site)).equals(List.of(firstRegister(body.get(at + 2))))
                            && firstRegister(body.get(at + 2)) != answer;
                }
                if (placed) remove(g, at, site + 1);
                else { told = false; fail(profileHook + " isn't told the user's board order key in front of a return in " + g); }
            }
        }
        capability(c.callee, asked && told);
    }

    static final String BOARD_RESTRICT = "pinner_actionability_board_restrict",
            QUICK_SAVE_SWITCH = "ap_android_new_user_disable_quick_save",
            PICKER_EXTRA = "com.pinterest.EXTRA_BOARD_CREATE_OR_PICKER_NAVIGATION_OBJECT",
            QUICKSAVE_EXPERIENCE = "ANDROID_QUICKSAVE",
            FUNCTION0_INVOKE = "Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;";

    /** True when [owner] declares a field named [name] of its own type, an enum entry. */
    private static boolean entry(ClassDef owner, String name) {
        if (owner == null) return false;
        for (Field f : owner.getFields()) if (f.getName().equals(name) && f.getType().equals(owner.getType())) return true;
        return false;
    }

    private static boolean invokes(Method m, String target) {
        for (Instruction i : instructions(m)) if (reference(i) instanceof MethodReference r && r.toString().equals(target)) return true;
        return false;
    }

    /**
     * Always ask for a board, Board order when saving's second switch. Three spots send a Save to
     * your profile with no Save to sheet. The save router, the static method logging the quick
     * save switch that asks the board-restrict test, jumps to its profile save with two if-nez
     * right in front of the sheet opener's Function0.invoke and return-void: the opener goes to
     * the hook in front of the two, and a yes jumps to the opener. The grid's save, in the class
     * holding the picker's extra, compares the test's answer with FULL by an if-ne: the hook asks
     * in front of it, and a yes lands where that branch does. The static check whether an
     * experience runs at a spot, taking a String and the experience enum holding ANDROID_QUICKSAVE,
     * hands the experience to the hook at its start and answers false on a yes. The patch finds
     * all three before it changes anything, so a build missing any of them gets none of the hooks
     * and the switch stays out. Where the router loads feed_holiday_finds, compares it by a static
     * call answering a boolean and branches with if-eqz into code reading PIN_ICON, the fourth hook
     * asks in front of that if-eqz and a yes lands where it does. A router naming the feed in some
     * other shape keeps the switch out too.
     */
    void alwaysAsk(Contract c) {
        String opens = c.strings.get(0), asks = c.strings.get(1), declines = c.strings.get(2), skips = c.strings.get(3);
        List<Method> restricts = new ArrayList<>();
        for (Method m : clean.holding(BOARD_RESTRICT))
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getParameterTypes().isEmpty()
                    && entry(clean.classes.get(m.getReturnType()), "FULL")) restricts.add(m);
        Method restrict = uniqueIfAny(restricts, "The board-restrict test");

        // The router.
        List<Method> routers = new ArrayList<>();
        List<Integer> routerSpots = new ArrayList<>();
        for (Method m : restrict == null ? List.<Method>of() : clean.holding(QUICK_SAVE_SWITCH)) {
            if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getDefiningClass().startsWith(OWN) || !invokes(m, restrict.toString())) continue;
            List<Instruction> body = instructions(m);
            Layout layout = new Layout(m.getImplementation());
            for (int k = 2; k + 1 < body.size(); k++) {
                Instruction call = body.get(k);
                if ((call.getOpcode() != Opcode.INVOKE_INTERFACE && call.getOpcode() != Opcode.INVOKE_INTERFACE_RANGE)
                        || !String.valueOf(reference(call)).equals(FUNCTION0_INVOKE) || body.get(k + 1).getOpcode() != Opcode.RETURN_VOID
                        || body.get(k - 1).getOpcode() != Opcode.IF_NEZ || body.get(k - 2).getOpcode() != Opcode.IF_NEZ
                        || branchTarget(layout, k - 1) != branchTarget(layout, k - 2)) continue;
                routers.add(m);
                routerSpots.add(k - 2);
            }
        }
        Method router = uniqueIfAny(routers, "The save router's sheet opener");

        // The grid's save.
        String full = restrict == null ? null : restrict.getReturnType() + "->FULL:" + restrict.getReturnType();
        Set<String> pickers = new TreeSet<>();
        for (Method m : clean.holding(PICKER_EXTRA)) if (!m.getDefiningClass().startsWith(OWN)) pickers.add(m.getDefiningClass());
        List<Method> grids = new ArrayList<>();
        List<Integer> gridSpots = new ArrayList<>();
        for (Method m : restrict == null ? List.<Method>of() : clean.methods.values()) {
            if (!pickers.contains(m.getDefiningClass()) || m.getImplementation() == null) continue;
            List<Instruction> body = instructions(m);
            for (int k = 3; k < body.size(); k++) {
                if (body.get(k).getOpcode() != Opcode.IF_NE || body.get(k - 2).getOpcode() != Opcode.MOVE_RESULT_OBJECT
                        || body.get(k - 1).getOpcode() != Opcode.SGET_OBJECT || !String.valueOf(reference(body.get(k - 1))).equals(full)
                        || !String.valueOf(reference(body.get(k - 3))).equals(restrict.toString())) continue;
                TwoRegisterInstruction compare = (TwoRegisterInstruction) body.get(k);
                if (!new HashSet<>(List.of(compare.getRegisterA(), compare.getRegisterB()))
                        .equals(new HashSet<>(List.of(firstRegister(body.get(k - 2)), firstRegister(body.get(k - 1)))))) continue;
                grids.add(m);
                gridSpots.add(k);
            }
        }
        Method grid = uniqueIfAny(grids, "The grid save's board-restrict test");

        // The quick save check.
        List<Method> checks = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null || !AccessFlags.STATIC.isSet(m.getAccessFlags())
                    || !m.getReturnType().equals("Z") || m.getParameterTypes().size() != 2
                    || !m.getParameterTypes().get(0).toString().equals("Ljava/lang/String;")) continue;
            String experience = m.getParameterTypes().get(1).toString();
            if (!entry(clean.classes.get(experience), QUICKSAVE_EXPERIENCE)) continue;
            boolean parses = false, values = false;
            for (Instruction i : instructions(m)) if (reference(i) instanceof MethodReference r) {
                if (r.getDefiningClass().equals("Ljava/lang/Integer;") && r.getName().equals("parseInt")) parses = true;
                if (r.getDefiningClass().equals(experience) && r.getName().equals("value") && r.getReturnType().equals("I")) values = true;
            }
            if (parses && values) checks.add(m);
        }
        Method check = uniqueIfAny(checks, "The check whether an experience runs at a spot");

        // The router's Holiday finds save: -1 when it never names the feed, -2 in a shape the patch refuses.
        int holiday = router == null ? -1 : holidaySave(router);
        boolean all = router != null && grid != null && check != null && holiday != -2;
        int expected = all ? 1 : 0;
        Method rm = router == null ? null : actual(router), gm = grid == null ? null : actual(grid), cm = check == null ? null : actual(check);
        List<Integer> opened = calls(rm, opens, expected), asked = calls(gm, asks, expected), declined = calls(cm, declines, expected);
        List<Integer> skipped = calls(rm, skips, all && holiday >= 0 ? 1 : 0);
        if (!all) { capability(c.callee, false); return; }

        boolean holidayed = holiday < 0;
        if (rm != null && holiday >= 0 && skipped.size() == 1) {
            List<Instruction> was = instructions(router), body = instructions(rm);
            Layout layout = new Layout(rm.getImplementation());
            int at = skipped.get(0);
            int answer = at + 3 < body.size() ? firstRegister(body.get(at + 1)) : -1;
            holidayed = answer >= 0 && arguments(body.get(at)).isEmpty()
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(at + 2).getOpcode() == Opcode.IF_NEZ && firstRegister(body.get(at + 2)) == answer
                    && body.get(at + 3).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(at + 3)) == firstRegister(was.get(holiday))
                    && branchTarget(layout, at + 2) >= 0 && branchTarget(layout, at + 2) == branchTarget(layout, at + 3)
                    && onlyFrom(rm, at + 1, at) && onlyFrom(rm, at + 2, at + 1) && onlyFrom(rm, at + 3, at + 2)
                    && unread(new FeatureFlow(router), was, holiday, answer);
            if (holidayed) remove(rm, at, at + 3);
            else fail(skips + " doesn't ask in front of the router's Holiday finds check in " + rm);
        }

        boolean routed = false;
        if (rm != null && opened.size() == 1) {
            List<Instruction> was = instructions(router), body = instructions(rm);
            Layout layout = new Layout(rm.getImplementation());
            int at = opened.get(0), spot = routerSpots.get(0);
            List<Integer> opener = arguments(was.get(spot + 2));
            int answer = at + 6 < body.size() ? firstRegister(body.get(at + 1)) : -1;
            routed = answer >= 0 && opener.size() == 1 && arguments(body.get(at)).equals(opener) && !opener.contains(answer)
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(at + 2).getOpcode() == Opcode.IF_NEZ && firstRegister(body.get(at + 2)) == answer
                    && branchTarget(layout, at + 2) == at + 5
                    && body.get(at + 3).getOpcode() == Opcode.IF_NEZ && body.get(at + 4).getOpcode() == Opcode.IF_NEZ
                    && String.valueOf(reference(body.get(at + 5))).equals(FUNCTION0_INVOKE) && arguments(body.get(at + 5)).equals(opener)
                    && body.get(at + 6).getOpcode() == Opcode.RETURN_VOID
                    && onlyFrom(rm, at + 1, at) && onlyFrom(rm, at + 2, at + 1) && onlyFrom(rm, at + 3, at + 2)
                    && unread(new FeatureFlow(router), was, spot, answer);
            if (routed) remove(rm, at, at + 3);
            else fail(opens + " doesn't take the Save to sheet's opener in front of the router's two flags in " + rm);
        }

        boolean gridded = false;
        if (gm != null && asked.size() == 1) {
            List<Instruction> was = instructions(grid), body = instructions(gm);
            Layout layout = new Layout(gm.getImplementation());
            int at = asked.get(0), spot = gridSpots.get(0);
            TwoRegisterInstruction stock = (TwoRegisterInstruction) was.get(spot);
            int answer = at + 3 < body.size() ? firstRegister(body.get(at + 1)) : -1;
            gridded = answer >= 0 && arguments(body.get(at)).isEmpty()
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(at + 2).getOpcode() == Opcode.IF_NEZ && firstRegister(body.get(at + 2)) == answer
                    && body.get(at + 3).getOpcode() == Opcode.IF_NE
                    && ((TwoRegisterInstruction) body.get(at + 3)).getRegisterA() == stock.getRegisterA()
                    && ((TwoRegisterInstruction) body.get(at + 3)).getRegisterB() == stock.getRegisterB()
                    && branchTarget(layout, at + 2) >= 0 && branchTarget(layout, at + 2) == branchTarget(layout, at + 3)
                    && onlyFrom(gm, at + 1, at) && onlyFrom(gm, at + 2, at + 1) && onlyFrom(gm, at + 3, at + 2)
                    && unread(new FeatureFlow(grid), was, spot, answer);
            if (gridded) remove(gm, at, at + 3);
            else fail(asks + " doesn't ask in front of the grid save's board-restrict test in " + gm);
        }

        boolean turned = false;
        if (cm != null && declined.size() == 1) {
            List<Instruction> was = instructions(check), body = instructions(cm);
            Layout layout = new Layout(cm.getImplementation());
            int answer = body.size() > 5 ? firstRegister(body.get(1)) : -1;
            turned = answer >= 0 && declined.get(0) == 0 && arguments(body.get(0)).equals(List.of(parameter(cm, 1)))
                    && answer < parameter(cm, -1)
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == answer && branchTarget(layout, 2) == 5
                    && body.get(3).getOpcode() == Opcode.CONST_4 && firstRegister(body.get(3)) == answer
                    && ((NarrowLiteralInstruction) body.get(3)).getNarrowLiteral() == 0
                    && body.get(4).getOpcode() == Opcode.RETURN && firstRegister(body.get(4)) == answer
                    && unread(new FeatureFlow(check), was, 0, answer);
            if (turned) remove(cm, 0, 5);
            else fail(declines + " doesn't turn down the quick save experience at the start of " + cm);
        }
        capability(c.callee, routed && gridded && turned && holidayed);
    }

    /**
     * The router's if-eqz on whether a pin came from feed_holiday_finds, the code it falls into
     * reading PIN_ICON: its index, -1 when the router never loads the feed's name, -2 when it
     * loads it in any other shape.
     */
    static int holidaySave(Method router) {
        List<Instruction> body = instructions(router);
        List<Integer> spots = new ArrayList<>();
        boolean named = false;
        // Its own graph: the cache keys by signature, which the patched router shares.
        FeatureFlow graph = new FeatureFlow(router);
        for (int k = 0; k < body.size(); k++) {
            if (!"feed_holiday_finds".equals(loadedString(body.get(k)))) continue;
            named = true;
            if (k + 4 >= body.size()) continue;
            Instruction compare = body.get(k + 1);
            if ((compare.getOpcode() != Opcode.INVOKE_STATIC && compare.getOpcode() != Opcode.INVOKE_STATIC_RANGE)
                    || !(reference(compare) instanceof MethodReference r) || !r.getReturnType().equals("Z")
                    || r.getParameterTypes().size() != 2 || !arguments(compare).contains(firstRegister(body.get(k)))
                    || body.get(k + 2).getOpcode() != Opcode.MOVE_RESULT || body.get(k + 3).getOpcode() != Opcode.IF_EQZ
                    || firstRegister(body.get(k + 3)) != firstRegister(body.get(k + 2))
                    || !onlyFrom(graph, k + 2, k + 1) || !onlyFrom(graph, k + 3, k + 2)) continue;
            boolean pinIcon = false;
            for (int j = k + 4; j < Math.min(body.size(), k + 24); j++) {
                if (body.get(j).getOpcode() == Opcode.SGET_OBJECT && reference(body.get(j)) instanceof FieldReference f
                        && f.getName().equals("PIN_ICON")) pinIcon = true;
            }
            if (pinIcon) spots.add(k + 3);
        }
        return !named ? -1 : spots.size() == 1 ? spots.get(0) : -2;
    }

    /**
     * Open boards on All saves, a Filter feed capability. The board's tab select is the instance
     * method taking one other argument and a tab of the enum whose entries include Ideas and
     * Saves, answering nothing, that asks whether the board's tab list holds the tab
     * (List.contains) and reads the tab's place from a (tab)I call. It hands the tab to the
     * hook at its start and returns on a yes, before Pinterest moves the board.
     */
    void savesFirst(Contract c) {
        String hook = c.strings.get(0);
        List<Method> selects = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null || AccessFlags.STATIC.isSet(m.getAccessFlags())
                    || m.getName().equals("<init>") || !m.getReturnType().equals("V") || m.getParameterTypes().size() != 2) continue;
            String tab = m.getParameterTypes().get(1).toString();
            ClassDef tabs = clean.classes.get(tab);
            if (tabs == null || !"Ljava/lang/Enum;".equals(tabs.getSuperclass()) || !entry(tabs, "Ideas") || !entry(tabs, "Saves")) continue;
            boolean contains = false, place = false;
            for (Instruction i : instructions(m)) if (reference(i) instanceof MethodReference r) {
                if (r.toString().equals("Ljava/util/List;->contains(Ljava/lang/Object;)Z")) contains = true;
                if (r.getReturnType().equals("I") && r.getParameterTypes().size() == 1
                        && r.getParameterTypes().get(0).toString().equals(tab)) place = true;
            }
            if (contains && place) selects.add(m);
        }
        Method select = uniqueIfAny(selects, "The board's tab select");
        Method sm = select == null ? null : actual(select);
        List<Integer> asked = calls(sm, hook, select == null ? 0 : 1);
        if (select == null) { capability(c.callee, false); return; }

        boolean kept = false;
        if (sm != null && asked.size() == 1) {
            List<Instruction> was = instructions(select), body = instructions(sm);
            Layout layout = new Layout(sm.getImplementation());
            int answer = body.size() > 4 ? firstRegister(body.get(1)) : -1;
            kept = answer >= 0 && asked.get(0) == 0 && arguments(body.get(0)).equals(List.of(parameter(sm, 1)))
                    && answer < parameter(sm, -1)
                    && body.get(1).getOpcode() == Opcode.MOVE_RESULT
                    && body.get(2).getOpcode() == Opcode.IF_EQZ && firstRegister(body.get(2)) == answer && branchTarget(layout, 2) == 4
                    && body.get(3).getOpcode() == Opcode.RETURN_VOID
                    && unread(new FeatureFlow(select), was, 0, answer);
            if (kept) remove(sm, 0, 4);
            else fail(hook + " doesn't hand the tab over at the start of " + sm);
        }
        capability(c.callee, kept);
    }
}
