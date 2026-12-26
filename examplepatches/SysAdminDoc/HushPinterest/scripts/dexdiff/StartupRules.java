package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static dexdiff.Dex.*;

/** The Firebase certificate, fonts, the holiday launch and the window watch. */
abstract class StartupRules extends SurveyRules {
    StartupRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    /**
     * Firebase's request header builder, found by its texts: the certificate header's value goes
     * through the hook, with the connection, between the header's name and its write, and the
     * method is otherwise untouched.
     */
    void firebaseCertificate(Contract c) {
        String hook = c.strings.get(0);
        List<Method> builders = new ArrayList<>();
        for (Method m : clean.holding("X-Android-Cert")) if (m.getReturnType().equals("Ljava/net/HttpURLConnection;")
                && clean.texts.get(m.toString()).containsAll(List.of("X-Android-Package", "x-goog-api-key", "SHA1",
                "Could not get fingerprint hash for package: "))) builders.add(m);
        Method builder = unique(builders, "Firebase request header builder");
        boolean found = false;
        if (builder != null) {
            List<Instruction> was = instructions(builder);
            List<Integer> names = new ArrayList<>();
            for (int at = 0; at < was.size(); at++)
                if (reference(was.get(at)) instanceof StringReference s && s.getString().equals("X-Android-Cert")) names.add(at);
            Method m = actual(builder);
            List<Integer> sites = calls(m, hook, 1);
            if (m != null && sites.size() == 1 && names.size() == 1 && names.get(0) + 1 < was.size()) {
                int at = sites.get(0);
                List<Integer> write = arguments(was.get(names.get(0) + 1));
                List<Instruction> body = instructions(m);
                boolean shaped = at == names.get(0) + 1 && write.size() == 3 && body.size() == was.size() + 2
                        && arguments(body.get(at)).equals(List.of(write.get(0), write.get(2)))
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == write.get(2)
                        && arguments(body.get(at + 2)).equals(write)
                        && onlyFrom(m, at, at - 1) && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
                if (!shaped) fail(hook + " doesn't take the certificate header's value between its name and its write in " + m);
                else { remove(m, at, at + 2); found = true; }
            }
        }
        capability(c.callee, found);
    }

    static final String TYPEFACE = "Landroid/graphics/Typeface;";
    static final String CUSTOM_FONT = "Lapp/hushpinterest/extension/pinterest/ui/CustomFont;";
    /** Android's default fonts and the extension's stand-in each read of one goes to. */
    static final Map<String, String> TYPEFACE_DEFAULTS = Map.of(
            TYPEFACE + "->DEFAULT:" + TYPEFACE, CUSTOM_FONT + "->androidDefault:" + TYPEFACE,
            TYPEFACE + "->SANS_SERIF:" + TYPEFACE, CUSTOM_FONT + "->androidSansSerif:" + TYPEFACE,
            TYPEFACE + "->DEFAULT_BOLD:" + TYPEFACE, CUSTOM_FONT + "->androidDefaultBold:" + TYPEFACE);

    /** True for ResourcesCompat's static font loader shape: context, id, value, style, a callback and two flags. */
    static boolean isFontLoader(Method m) {
        List<String> shape = new ArrayList<>();
        for (CharSequence p : m.getParameterTypes()) shape.add(p.toString());
        return AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals(TYPEFACE) && shape.size() == 7
                && shape.get(0).equals("Landroid/content/Context;") && shape.get(1).equals("I")
                && shape.get(2).equals("Landroid/util/TypedValue;") && shape.get(3).equals("I")
                && shape.get(4).startsWith("L") && shape.get(5).equals("Z") && shape.get(6).equals("Z");
    }

    /**
     * Custom font (#51), a whole family: ResourcesCompat's font loader, found by its message for a
     * font it can't load and its shape, hands what it returns to the hook with the font's id, back
     * into the same register, right at its only return. Every read of Android's default fonts in
     * Pinterest's code reads the extension's stand-in into the same register instead, and the
     * methods are otherwise untouched.
     */
    void fontResource(Contract c) {
        String hook = c.strings.get(0);
        List<Method> loaders = new ArrayList<>();
        for (Method m : clean.holding("Font resource ID #0x")) if (isFontLoader(m)) loaders.add(m);
        Method loader = unique(loaders, "ResourcesCompat font loader");
        int exit = -1;
        if (loader != null) {
            List<Instruction> was = instructions(loader);
            List<Integer> returns = new ArrayList<>();
            for (int at = 0; at < was.size(); at++) if (was.get(at).getOpcode() == Opcode.RETURN_OBJECT) returns.add(at);
            Method m = actual(loader);
            List<Integer> sites = calls(m, hook, 1);
            if (returns.size() != 1) fail("ResourcesCompat font loader returns from " + returns.size() + " places, expected 1");
            else if (m != null && sites.size() == 1) {
                int at = sites.get(0);
                exit = returns.get(0);
                int result = firstRegister(was.get(exit));
                List<Instruction> body = instructions(m);
                boolean shaped = at == exit && at + 2 < body.size() && body.size() == was.size() + 2
                        && arguments(body.get(at)).equals(List.of(result, parameter(m, 1)))
                        && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT && firstRegister(body.get(at + 1)) == result
                        && body.get(at + 2).getOpcode() == Opcode.RETURN_OBJECT && firstRegister(body.get(at + 2)) == result
                        && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
                if (!shaped) fail(hook + " doesn't take the font loader's typeface and font id right at its return in " + m);
                else remove(m, at, at + 2);
            }
        }
        int reads = 0;
        for (Method original : clean.methods.values()) {
            if (original.getDefiningClass().startsWith(OWN) || original.getImplementation() == null) continue;
            List<Instruction> was = instructions(original);
            List<Integer> at = new ArrayList<>();
            for (int k = 0; k < was.size(); k++)
                if (was.get(k).getOpcode() == Opcode.SGET_OBJECT && TYPEFACE_DEFAULTS.containsKey(String.valueOf(reference(was.get(k))))) at.add(k);
            if (at.isEmpty()) continue;
            Method m = actual(original);
            if (m == null) continue;
            List<Instruction> body = instructions(m);
            // Only the loader gains instructions, the hook's two at its return.
            int shift = original.equals(loader) ? 2 : 0;
            for (int k : at) {
                Instruction old = was.get(k);
                int now = k + (k >= exit && shift > 0 ? shift : 0);
                Instruction read = now < body.size() ? body.get(now) : null;
                if (read == null || read.getOpcode() != Opcode.SGET_OBJECT || firstRegister(read) != firstRegister(old)
                        || !TYPEFACE_DEFAULTS.get(String.valueOf(reference(old))).equals(String.valueOf(reference(read))))
                    fail("Custom font left a read of Android's default font, or moved it, in " + m);
                else edits.computeIfAbsent(m.toString(), e -> new FeatureEdits()).replacements.put(now, old);
                reads++;
            }
        }
        if (reads == 0) fail("Pinterest's code reads none of Android's default fonts for Custom font to stand in for");
    }

    /** The experiment Pinterest's holiday launch animation is read from. */
    static final String HOLIDAY_EXPERIMENT = "android_holiday_launch_screen_animation";

    /**
     * Custom splash logo (#66) and its Hide holiday animation switch (#75): the one static boolean
     * method loading the holiday launch experiment asks the extension at each of its returns, the
     * answer in and a new one out into the same register, and nothing reaches a return but through
     * its ask. A build without that method, or with two, leaves the holiday switch out.
     */
    void holidayLaunch(Contract c) {
        String hook = c.strings.get(0);
        List<Method> gates = new ArrayList<>();
        for (Method m : clean.holding(HOLIDAY_EXPERIMENT))
            if (AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("Z") && m.getImplementation() != null) gates.add(m);
        if (gates.size() != 1) { capability(c.callee, false); return; }
        Method gate = gates.get(0);
        long was = instructions(gate).stream().filter(i -> i.getOpcode() == Opcode.RETURN).count();
        Method m = actual(gate);
        List<Integer> sites = calls(m, hook, (int) was);
        if (m == null || was == 0 || sites.size() != was) {
            if (was == 0) fail("holiday launch gate " + gate + " never returns");
            capability(c.callee, false);
            return;
        }
        List<Instruction> body = instructions(m);
        boolean asked = body.stream().filter(i -> i.getOpcode() == Opcode.RETURN).count() == was;
        for (int n = 0; n < sites.size() && asked; n++) {
            int at = sites.get(n);
            int answer = at + 2 < body.size() ? firstRegister(body.get(at + 2)) : -1;
            asked = answer >= 0 && body.get(at).getOpcode() == Opcode.INVOKE_STATIC_RANGE && arguments(body.get(at)).equals(List.of(answer))
                    && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == answer
                    && body.get(at + 2).getOpcode() == Opcode.RETURN
                    && onlyFrom(m, at + 1, at) && onlyFrom(m, at + 2, at + 1);
        }
        if (!asked) fail(hook + " doesn't take each answer of the holiday launch gate right at its return in " + m);
        else for (int at : sites) remove(m, at, at + 2);
        capability(c.callee, asked);
    }

    /**
     * Transparent status bar (#56): AMOLED black's extension clears the bar as each activity
     * starts, from the start-up its settings entry already runs, and each pin page hands its
     * view over first thing in its own onViewCreated, before Pinterest pads it for the status
     * bar. While the capability is on, the patched extension must carry that start-up, public
     * and static, and each pin page class named here that the clean build has must start its
     * one onViewCreated with the hand-over, on the view. A build without a page lets it go: the
     * patch leaves both pages as they are then. The second capability the rule names is the
     * pin pages' own, on only for a clean build that has every page.
     */
    void windowWatch(Contract c) {
        String[] caps = c.callee.split(",");
        boolean every = true;
        for (String page : c.strings.subList(2, c.strings.size())) {
            every &= clean.methods.get(page + "->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V") != null;
        }
        if (caps.length > 1) capability(caps[1], every);
        boolean on = false;
        for (String cap : caps) on |= flag(cap);
        if (!on) return;
        Method watch = actual(c.strings.get(0));
        if (watch != null && (!AccessFlags.PUBLIC.isSet(watch.getAccessFlags()) || !AccessFlags.STATIC.isSet(watch.getAccessFlags())))
            fail(c.strings.get(0) + " is not a public static start-up");
        String hook = c.strings.get(1);
        List<Method> pages = new ArrayList<>();
        for (String page : c.strings.subList(2, c.strings.size())) {
            Method created = clean.methods.get(page + "->onViewCreated(Landroid/view/View;Landroid/os/Bundle;)V");
            if (created == null) return;
            pages.add(created);
        }
        for (Method created : pages) {
            Method m = actual(created);
            if (m != null) prefix(m, hook, List.of(parameter(m, 0)), false);
        }
    }
}
