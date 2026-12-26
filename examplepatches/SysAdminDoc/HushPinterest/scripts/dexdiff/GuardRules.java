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
import com.android.tools.smali.dexlib2.iface.reference.Reference;
import com.android.tools.smali.dexlib2.iface.reference.StringReference;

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

import static dexdiff.Dex.*;

/** The guard shapes most hooks share, and the stubs, toasts and draws they stand in front of. */
abstract class GuardRules extends RuleSupport {
    GuardRules(FeatureIndex clean, FeatureIndex patched, Set<String> selected) {
        super(clean, patched, selected);
    }

    List<Method> saveReaders;

    void guard(Method m, String hook, int before, List<Integer> arguments, int preparations, boolean dismiss, boolean unit) {
        guard(m, hook, before, arguments, preparations, dismiss, unit, 0);
    }

    /**
     * [extra] counts the instructions the enabled branch runs before its return, which the caller
     * has already matched one by one (the pinch hook's hand-back of the pin pager's swipe).
     */
    void guard(Method m, String hook, int before, List<Integer> arguments, int preparations, boolean dismiss, boolean unit, int extra) {
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return;
        List<Instruction> body = instructions(m);
        Layout layout = new Layout(m.getImplementation());
        int at = sites.get(0);
        int returnAt = at + (dismiss || unit ? 4 : 3) + extra;
        int resume = returnAt + 1;
        if (at != before + preparations || !arguments(body.get(at)).equals(arguments)
                || resume > body.size() || at + 2 >= body.size()) {
            fail(hook + " has the wrong guarded placement or arguments in " + m); return;
        }
        Instruction answer = body.get(at + 1);
        Instruction branch = body.get(at + 2);
        if (answer.getOpcode() != Opcode.MOVE_RESULT || branch.getOpcode() != Opcode.IF_EQZ
                || firstRegister(answer) != firstRegister(branch) || !(branch instanceof OffsetInstruction)
                || layout.addresses.get(at + 2) + ((OffsetInstruction) branch).getCodeOffset()
                != (resume == body.size() ? layout.size : layout.addresses.get(resume)))
            fail(hook + " has no false branch to its original body in " + m);
        if (body.get(returnAt).getOpcode() != (unit ? Opcode.RETURN_OBJECT : Opcode.RETURN_VOID))
            fail(hook + " does not finish only its enabled branch in " + m);
        if (dismiss) {
            Reference r = reference(body.get(at + 3));
            if (!(r instanceof MethodReference) || !((MethodReference) r).getParameterTypes().isEmpty()
                    || !((MethodReference) r).getReturnType().equals("V")
                    || !arguments(body.get(at + 3)).equals(List.of(parameter(m, -1))))
                fail(hook + " no longer invokes the host dismissal in " + m);
            Method original = clean.methods.get(m.toString());
            Map<String, Integer> counts = new HashMap<>();
            if (original != null) for (Instruction instruction : instructions(original)) if (reference(instruction) instanceof MethodReference) {
                MethodReference call = (MethodReference) reference(instruction);
                if (descriptor(call).equals("()V")) counts.merge(call.toString(), 1, Integer::sum);
            }
            List<String> repeated = counts.entrySet().stream().filter(entry -> entry.getValue() >= 2).map(Map.Entry::getKey).toList();
            if (repeated.size() != 1 || !repeated.get(0).equals(String.valueOf(r)) || original == null
                    || instructions(original).isEmpty() || !instructions(original).get(0).getOpcode().name.startsWith("invoke-super"))
                fail(hook + " is routed to a different native dismissal or runs before the superclass");
        }
        if (unit) {
            Reference r = reference(body.get(at + 3));
            if (body.get(at + 3).getOpcode() != Opcode.SGET_OBJECT || !(r instanceof FieldReference)
                    || !((FieldReference) r).getType().equals("Lkotlin/Unit;")
                    || firstRegister(body.get(at + 3)) != firstRegister(body.get(returnAt)))
                fail(hook + " does not return Kotlin Unit in " + m);
        }
        remove(m, before, resume);
    }

    boolean canOverride(String type, String name, String shape) {
        // The view's own method is edited in place (requireOverride), so its final flag doesn't stop it.
        ClassDef own = clean.classes.get(type);
        if (own != null) for (Method m : own.getMethods()) if (m.getName().equals(name) && descriptor(m).equals(shape))
            return m.getImplementation() != null && !AccessFlags.STATIC.isSet(m.getAccessFlags());
        for (ClassDef cd = own == null ? null : clean.classes.get(own.getSuperclass()); cd != null; cd = clean.classes.get(cd.getSuperclass())) {
            for (Method m : cd.getMethods()) if (m.getName().equals(name) && descriptor(m).equals(shape))
                return !AccessFlags.FINAL.isSet(m.getAccessFlags()) && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                        && !AccessFlags.PRIVATE.isSet(m.getAccessFlags()) && !AccessFlags.ABSTRACT.isSet(m.getAccessFlags())
                        && m.getImplementation() != null;
        }
        // android.view.View's platform methods are deliberately absent from the vendor DEX.
        return clean.classes.containsKey(type);
    }

    void view(String type, String visibility, String measure, String refresh) {
        ClassDef cd = clean.classes.get(type);
        if (cd == null) { fail("missing view " + type); return; }
        String[] names = refresh == null ? new String[]{"setVisibility", "onMeasure"} : new String[]{"onMeasure"};
        for (String name : names) {
            String shape = name.equals("setVisibility") ? "(I)V" : "(II)V";
            if (!canOverride(type, name, shape)) continue;
            Method m = actual(type + "->" + name + shape);
            if (m == null) continue;
            if (refresh != null) prefix(m, refresh, List.of(parameter(m, -1)), false);
            else if (name.equals("setVisibility")) prefix(m, visibility, List.of(parameter(m, 0)), true);
            else prefix(m, measure, List.of(parameter(m, 0), parameter(m, 1)), true);
            inherited(cd, m, name, shape);
        }
    }

    /**
     * A view whose dispatchDraw starts with the hook on the view itself and then draws as before.
     * It has a method of its own, so it can't collide with an onMeasure refresh on the same class.
     * A drawWash rule names a second hook and view as well, checked by [wash].
     */
    void draw(Contract c) {
        String type = c.strings.get(1);
        String shape = "(Landroid/graphics/Canvas;)V";
        ClassDef cd = clean.classes.get(type);
        // A build without the view, or without the one a drawWash rule washes, doesn't have this
        // surface. The patch changes neither there and keeps its others, so only the flag is held to it.
        boolean glass = c.strings.size() < 4 || clean.methods.containsKey(c.strings.get(3) + "->draw" + shape);
        if (cd == null || !glass) { capability(c.callee, false); return; }
        boolean overridable = canOverride(type, "dispatchDraw", shape);
        Method m = overridable ? actual(type + "->dispatchDraw" + shape) : null;
        if (m != null) {
            prefix(m, c.strings.get(0), List.of(parameter(m, -1)), false);
            inherited(cd, m, "dispatchDraw", shape);
        }
        boolean washed = c.strings.size() < 4 || wash(c.strings.get(2), c.strings.get(3));
        capability(c.callee, overridable && washed);
    }

    /**
     * A view whose draw() washes its canvas with one color, once. The hook goes right in front of
     * that wash: it takes the view and the color about to be used, and its answer goes back in
     * the color's register for the wash to read.
     */
    boolean wash(String hook, String type) {
        String canvas = "Landroid/graphics/Canvas;->drawColor(I)V";
        Method draw = clean.methods.get(type + "->draw(Landroid/graphics/Canvas;)V");
        if (draw == null) return false;
        if (draw.getImplementation() == null || AccessFlags.STATIC.isSet(draw.getAccessFlags())) {
            fail(type + " has a draw method with no body of its own to wash in"); return false;
        }
        List<Instruction> was = instructions(draw);
        List<Integer> washes = callSites(was, canvas);
        if (washes.size() != 1 || arguments(was.get(washes.get(0))).size() != 2) {
            fail(type + " washes its canvas " + washes.size() + " times, expected one plain call"); return false;
        }
        int wash = washes.get(0), view = parameter(draw, -1), color = arguments(was.get(wash)).get(1);
        for (int at = 0; at < wash; at++) if (writes(was.get(at), view)) {
            fail(type + " writes over itself before it washes its canvas"); return false;
        }
        Method m = actual(draw);
        List<Integer> sites = calls(m, hook, 1);
        if (m == null || sites.size() != 1) return false;
        List<Instruction> body = instructions(m);
        int at = sites.get(0);
        boolean inPlace = at == wash && at + 2 < body.size() && arguments(body.get(at)).equals(List.of(view, color))
                && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && firstRegister(body.get(at + 1)) == color
                && callSites(body, canvas).equals(List.of(at + 2)) && arguments(body.get(at + 2)).equals(arguments(was.get(wash)));
        if (!inPlace) { fail(hook + " does not answer the wash color in place in " + m); return false; }
        remove(m, at, at + 2);
        return true;
    }

    /**
     * A view handed over as it leaves the one method that builds it. The rule names the hook, the
     * method's name and what picks the method out: its class, or the id whose R field it reads.
     * The method answers a view through a single return-object, and the hook sits right in front
     * of that return with the answered register, as the only way into it.
     */
    /**
     * Each hook, builder name ("*" for any) and anchor triple is one view handed over by the method
     * that builds it. The triples of one rule are one surface: the patch finds every builder before
     * it changes any, so a missing one leaves the whole surface, and its capability, off.
     */
    void builtView(Contract c) {
        List<List<Method>> found = new ArrayList<>();
        for (int t = 0; t < c.strings.size(); t += 3) {
            String name = c.strings.get(t + 1), anchor = c.strings.get(t + 2);
            List<Method> builders = new ArrayList<>();
            for (Method m : clean.methods.values()) {
                if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null
                        || !(name.equals("*") || m.getName().equals(name))) continue;
                if (anchor.startsWith("L") ? m.getDefiningClass().equals(anchor)
                        : instructions(m).stream().anyMatch(i -> readsId(i, anchor))) builders.add(m);
            }
            // No builder at all is a surface this build doesn't have: the patch warns, keeps its
            // others and leaves the capability off. Two builders are a build to look at.
            if (builders.isEmpty()) { capability(c.callee, false); return; }
            found.add(builders);
        }
        boolean handed = true;
        for (int t = 0; t < found.size(); t++) {
            String hook = c.strings.get(t * 3);
            Method builder = unique(found.get(t), "builder of the view for " + hook);
            boolean shaped = false;
            if (builder != null) {
                String type = builder.getReturnType();
                shaped = instructions(builder).stream().filter(i -> i.getOpcode() == Opcode.RETURN_OBJECT).count() == 1
                        && (type.startsWith("Landroid/view/") || type.startsWith("Landroid/widget/") || frameworkView(type));
                if (!shaped) fail(builder + " doesn't answer a view through a single return");
            }
            Method m = shaped ? actual(builder) : null;
            List<Integer> sites = calls(m, hook, 1);
            boolean one = false;
            if (m != null && sites.size() == 1) {
                List<Instruction> body = instructions(m);
                int at = sites.get(0);
                one = at + 1 < body.size() && body.get(at + 1).getOpcode() == Opcode.RETURN_OBJECT
                        && body.stream().filter(i -> i.getOpcode() == Opcode.RETURN_OBJECT).count() == 1
                        && arguments(body.get(at)).equals(List.of(firstRegister(body.get(at + 1)))) && onlyFrom(m, at + 1, at);
                if (!one) fail(hook + " doesn't take the view " + m + " answers, right in front of its only return");
                else remove(m, at, at + 1);
            }
            handed &= one;
        }
        capability(c.callee, handed);
    }

    void feed(Contract c) {
        int count = 0;
        String hook = null;
        for (String anchor : c.strings) {
            // A hook goes for the anchors after it, up to the next one.
            if (anchor.contains(";->")) { hook = anchor; continue; }
            count += listHolder(hook, anchor);
        }
        if (count == 0) fail("feed filter has no usable clean constructor");
        capability(c.callee, count > 0);
    }

    /** The class whose toString writes [anchor] hands each constructor's one list to [hook] first thing. How many it has. */
    private int listHolder(String hook, String anchor) {
        List<Method> holders = new ArrayList<>();
        for (Method m : clean.holding(anchor)) if (m.getName().equals("toString") && descriptor(m).equals("()Ljava/lang/String;")) holders.add(m);
        if (holders.isEmpty()) return 0;
        Method description = unique(holders, "feed " + anchor);
        if (description == null) return 0;
        int count = 0;
        for (Method ctor : clean.classes.get(description.getDefiningClass()).getMethods()) {
            if (!ctor.getName().equals("<init>") || ctor.getImplementation() == null) continue;
            int parameter = -1;
            for (int p = 0; p < ctor.getParameterTypes().size(); p++) if (ctor.getParameterTypes().get(p).toString().equals("Ljava/util/List;")) {
                if (parameter != -1) { parameter = -2; break; }
                parameter = p;
            }
            if (parameter < 0) continue;
            Method m = actual(ctor);
            if (m != null) prefix(m, hook, List.of(parameter(m, parameter)), true);
            count++;
        }
        return count;
    }

    /** Hide shopping's Deal Board: Pinterest's answer with Home's extra tabs goes through the hook as it's built. */
    void dealBoardTab(Contract c) {
        capability(c.callee, listHolder(c.strings.get(0), c.strings.get(1)) == 1);
    }

    void views(Contract c) {
        int count = 0;
        for (String type : c.strings.get(2).split(",")) {
            if (!clean.classes.containsKey(type)) {
                if (!c.callee.equals("adViews")) fail("required view target is absent: " + type);
                continue;
            }
            if (canOverride(type, "setVisibility", "(I)V") || canOverride(type, "onMeasure", "(II)V")) count++;
            view(type, c.strings.get(0), c.strings.get(1), null);
        }
        capability(c.callee, count > 0);
    }

    void simpleGuard(Contract c) {
        boolean available = true;
        for (int i = 0; i < c.strings.size(); i += 2) if (!simpleGuard(c, c.strings.get(i), c.strings.get(i + 1))) available = false;
        capability(c.callee, available);
    }

    boolean simpleGuard(Contract c, String hook, String selector) {
        if (selector.equals("androidToast")) return androidToast(hook);
        if (selector.equals("profileWebsite")) {
            List<Method> headers = new ArrayList<>();
            for (Method m : clean.holding("website_link")) if (m.getName().equals("onClick")
                    && descriptor(m).equals("(Landroid/view/View;)V") && fieldNames(m).contains("BUSINESS_PROFILE_WEBSITE_LINK")) headers.add(m);
            Method header = unique(headers, "profile website header");
            if (header == null) return false;
            Set<String> navigation = new HashSet<>(), getters = new HashSet<>();
            for (Instruction i : instructions(header)) if (reference(i) instanceof MethodReference) {
                MethodReference r = (MethodReference) reference(i);
                if (r.getDefiningClass().equals("Lcom/pinterest/navigation/Navigation;") && descriptor(r).equals(
                        "(Lcom/pinterest/framework/screens/ScreenLocation;Ljava/lang/String;)Lcom/pinterest/navigation/NavigationImpl;")) navigation.add(r.toString());
                if (appClass(r.getDefiningClass()) && descriptor(r).equals("()Ljava/lang/String;")) getters.add(r.toString());
            }
            if (navigation.size() != 1 || getters.size() != 1) { fail("profile website anchors changed"); return false; }
            String nav = navigation.iterator().next(), getter = getters.iterator().next();
            List<Method> websites = new ArrayList<>();
            for (Method m : clean.methods.values()) if (m.getName().equals("onClick") && descriptor(m).equals("(Landroid/view/View;)V")
                    && instructions(m).stream().anyMatch(i -> nav.equals(String.valueOf(reference(i))))
                    && instructions(m).stream().anyMatch(i -> getter.equals(String.valueOf(reference(i))))) websites.add(m);
            if (websites.size() != 2 || !websites.contains(header)) { fail("profile website handlers are missing or ambiguous"); return false; }
            for (Method original : websites) {
                List<Instruction> body = instructions(original);
                List<Integer> sites = new ArrayList<>();
                for (int at = 0; at < body.size(); at++) if (nav.equals(String.valueOf(reference(body.get(at))))) sites.add(at);
                if (sites.size() != 1) { fail("profile navigation call is ambiguous in " + original); continue; }
                int at = sites.get(0);
                List<Integer> args = arguments(body.get(at));
                Method patchedMethod = actual(original);
                if (args.size() != 2) fail("profile navigation arguments changed");
                else if (patchedMethod != null) guard(patchedMethod, hook, at, List.of(args.get(1)), 0, false, false);
            }
            return true;
        }
        if (selector.equals("screenshotCallback")) {
            // Every screen capture callback in Pinterest's code returns at once while the switch is on.
            List<Method> callbacks = new ArrayList<>();
            for (ClassDef cd : clean.classes.values()) if (!cd.getType().startsWith(OWN)
                    && cd.getInterfaces().contains("Landroid/app/Activity$ScreenCaptureCallback;"))
                for (Method m : cd.getMethods()) if (m.getName().equals("onScreenCaptured") && descriptor(m).equals("()V")
                        && m.getImplementation() != null) callbacks.add(m);
            if (callbacks.isEmpty()) { fail("no screen capture callback in this build"); return false; }
            for (Method original : callbacks) guard(actual(original), hook, 0, List.of(), 0, false, false);
            return true;
        }
        if (selector.equals("screenshotReceiver")) {
            // The photos watchers post one event for a new screenshot file; every method taking only
            // that event returns at once while the switch is on, and the watchers stay untouched.
            Set<String> events = new TreeSet<>();
            for (Method m : clean.holding("date_added")) if (m.getName().equals("onChange") && descriptor(m).equals("(ZLandroid/net/Uri;)V")
                    && clean.texts.get(m.toString()).contains("_data") && clean.classes.containsKey(m.getDefiningClass())
                    && "Landroid/database/ContentObserver;".equals(clean.classes.get(m.getDefiningClass()).getSuperclass()))
                for (Instruction i : instructions(m)) if (i.getOpcode() == Opcode.NEW_INSTANCE) {
                    String type = String.valueOf(reference(i));
                    if (clean.classes.containsKey(type) && List.of("Ljava/", "Ljavax/", "Lkotlin/", "Landroid/", "Landroidx/")
                            .stream().noneMatch(type::startsWith)) events.add(type);
                }
            if (events.size() != 1) { fail("the photos watchers post " + events.size() + " event types, expected one"); return false; }
            String event = events.iterator().next();
            List<Method> receivers = new ArrayList<>();
            for (Method m : clean.methods.values()) if (!m.getDefiningClass().startsWith(OWN) && m.getImplementation() != null
                    && !m.getName().startsWith("<") && m.getReturnType().equals("V") && m.getParameterTypes().size() == 1
                    && m.getParameterTypes().get(0).toString().equals(event)) receivers.add(m);
            if (receivers.isEmpty()) { fail("nothing receives the screenshot event " + event); return false; }
            for (Method original : receivers) guard(actual(original), hook, 0, List.of(), 0, false, false);
            return true;
        }
        List<Method> targets = new ArrayList<>();
        int before = 0;
        boolean whole = true;
        if (selector.equals("share")) {
            for (Method m : clean.methods.values()) {
                if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null || !m.getReturnType().equals("V")
                        || m.getParameterTypes().size() != 5
                        || !m.getParameterTypes().get(1).toString().equals("I") || !m.getParameterTypes().get(3).toString().equals("Z")) continue;
                Set<String> fields = fieldNames(m);
                if (fields.containsAll(Set.of("APP_LIST_AND_CONTACT_SUGGESTIONS_FOR_UPSELL", "SCREENSHOT", "DOWNLOAD"))) targets.add(m);
            }
        } else if (selector.equals("shareCloseup")) {
            for (Method m : clean.holding("context")) if (m.getName().equals("onCreate")
                    && descriptor(m).equals("(Landroid/os/Bundle;)V") && hasSendableShareSource(m)) targets.add(m);
        } else if (selector.equals("visit")) {
            String pin = "";
            ClassDef menu = clean.classes.get(PIN_MENU);
            List<String> pins = new ArrayList<>();
            if (menu != null) for (Field field : menu.getFields()) if (field.getName().equals("pin") && appClass(field.getType())) pins.add(field.getType());
            if (pins.size() != 1) fail("Visit has no unique native pin model field"); else pin = pins.get(0);
            for (Method m : clean.holding("com.pinterest.EXTRA_URL")) if (clean.texts.get(m.toString()).contains("_url")
                    && m.getReturnType().equals("V") && m.getParameterTypes().size() >= 2
                    && m.getParameterTypes().get(0).toString().equals("Ljava/lang/String;") && m.getParameterTypes().get(1).toString().equals(pin)) targets.add(m);
        } else if (selector.equals("screenshot")) {
            for (Method m : clean.holding("sg_android_new_screenshot_api_14")) if (!AccessFlags.STATIC.isSet(m.getAccessFlags())
                    && m.getReturnType().equals("V") && m.getParameterTypes().size() == 2
                    && m.getParameterTypes().get(1).toString().equals("Landroidx/fragment/app/FragmentActivity;")) targets.add(m);
        } else if (selector.equals("assistant")) {
            for (Method m : clean.holding("ai_fwd_android_assistant_ask_mode")) if (!AccessFlags.STATIC.isSet(m.getAccessFlags())
                    && m.getReturnType().equals("Z") && m.getParameterTypes().isEmpty()) targets.add(m);
        } else if (selector.equals("update")) {
            targets.addAll(updateTargets());
            if (targets.isEmpty()) {
                if (playCoreUpdates() || flag(owners.get(c.callee))) fail("update prompt is absent but its family is installed or Play Core remains");
                return false;
            }
        } else if (selector.equals("email")) {
            Set<String> types = new HashSet<>();
            for (ClassDef binding : clean.classesHolding("confirmEmailButton")) for (Field field : binding.getFields()) {
                ClassDef fragment = clean.classes.get(field.getType());
                if (fragment == null) continue;
                for (Method m : fragment.getMethods()) if (m.getName().equals("onViewCreated")
                        && fieldNames(m).contains("email_verification_reminder_title")) types.add(fragment.getType());
            }
            for (String type : types) for (Method m : clean.classes.get(type).getMethods())
                if (m.getName().equals("onCreate") && descriptor(m).equals("(Landroid/os/Bundle;)V")) targets.add(m);
            before = 1;
        } else if (selector.equals("googleAds")) {
            for (Method m : clean.methods.values()) {
                if (m.getDefiningClass().startsWith(OWN) || AccessFlags.STATIC.isSet(m.getAccessFlags()) || !descriptor(m).equals("()V")) continue;
                if (instructions(m).stream().anyMatch(i -> i.getOpcode() == Opcode.SGET_OBJECT && reference(i) instanceof FieldReference
                        && ((FieldReference) reference(i)).getName().equals("GOOGLE_MOBILE_ADS")
                        && ((FieldReference) reference(i)).getType().equals(((FieldReference) reference(i)).getDefiningClass()))) targets.add(m);
            }
            // A build without the launch step keeps the capability off, and the patch only warns.
            if (targets.isEmpty()) return false;
        } else if (selector.equals("metaAds")) {
            // The third-party consent check: an instance (vendor)Z whose vendor enum has a
            // META_AUDIENCE_NETWORK constant of its own type. Ad model enums of that name are never asked.
            Set<String> vendors = new HashSet<>();
            for (ClassDef cd : clean.classes.values()) for (Field f : cd.getFields())
                if (f.getName().equals("META_AUDIENCE_NETWORK") && f.getType().equals(cd.getType())
                        && AccessFlags.STATIC.isSet(f.getAccessFlags())) vendors.add(cd.getType());
            for (Method m : clean.methods.values()) {
                if (m.getDefiningClass().startsWith(OWN) || AccessFlags.STATIC.isSet(m.getAccessFlags()) || m.getImplementation() == null
                        || !m.getReturnType().equals("Z") || m.getParameterTypes().size() != 1) continue;
                if (vendors.contains(m.getParameterTypes().get(0).toString())) targets.add(m);
            }
            // A build without Meta's ad SDK keeps the capability off, and the patch only warns.
            if (targets.isEmpty()) return false;
        } else if (selector.equals("interstitialKillswitch") || selector.equals("interstitialExperiment")) {
            // The killswitch read: an instance ()Z naming the server experiment that turns interstitials off.
            List<Method> reads = new ArrayList<>();
            for (Method m : clean.holding("android_ad_interstitial_killswitch")) if (!m.getDefiningClass().startsWith(OWN)
                    && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && descriptor(m).equals("()Z")) reads.add(m);
            // The experiment check: an instance (kind, Z)Z naming the house interstitial. Through 14.45.0
            // it named the Google one too; 14.46.0's answers yes for the Google kinds without asking.
            List<Method> checks = new ArrayList<>();
            for (Method m : clean.holding("android_ad_house_interstitial")) if (!m.getDefiningClass().startsWith(OWN)
                    && !AccessFlags.STATIC.isSet(m.getAccessFlags()) && m.getReturnType().equals("Z")
                    && m.getParameterTypes().size() == 2 && m.getParameterTypes().get(1).toString().equals("Z")) checks.add(m);
            // The patch answers both questions or neither. Without exactly one of each in one class it
            // only warns, so the capability stays off and none of these methods carries either hook.
            if (reads.size() != 1 || checks.size() != 1 || !reads.get(0).getDefiningClass().equals(checks.get(0).getDefiningClass())) {
                for (Method m : reads) calls(actual(m), hook, 0);
                for (Method m : checks) calls(actual(m), hook, 0);
                return false;
            }
            targets.addAll(selector.equals("interstitialKillswitch") ? reads : checks);
        } else if (selector.equals("saveToast")) {
            ClassDef container = clean.classes.get(TOAST_CONTAINER);
            if (container != null) for (Method m : container.getMethods()) {
                if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !m.getReturnType().equals("V") || m.getParameterTypes().size() != 1) continue;
                String model = m.getParameterTypes().get(0).toString();
                if (instructions(m).stream().anyMatch(i -> reference(i) instanceof MethodReference
                        && ((MethodReference) reference(i)).getDefiningClass().equals(model)
                        && descriptor((MethodReference) reference(i)).equals("(" + TOAST_CONTAINER + ")" + TOAST_VIEW))) targets.add(m);
            }
            if (targets.size() == 1) whole = saveToastStub(targets.get(0).getParameterTypes().get(0).toString());
        } else if (selector.equals("homeResume") || selector.equals("homeRefresh")) {
            // The Home return check: the fragment's (J)V that hands the time away to the
            // presenter's (JZ)V, which compares it with five minutes and calls the static
            // refresh with a map and a default-argument mask. 14.44.0 inlines that check into
            // the fragment's (J)V. Its refresh is the second guarded method.
            List<Method> resumes = new ArrayList<>();
            Set<Method> checks = new HashSet<>();
            ClassDef home = clean.classes.get(HOME_FEED_FRAGMENT);
            if (home != null) for (Method m : home.getMethods()) {
                if (AccessFlags.STATIC.isSet(m.getAccessFlags()) || !descriptor(m).equals("(J)V")) continue;
                if (instructions(m).stream().anyMatch(a -> a instanceof WideLiteralInstruction
                        && ((WideLiteralInstruction) a).getWideLiteral() == HOME_AWAY_MS) && !homeRefreshCalls(m).isEmpty()) {
                    resumes.add(m);
                    checks.add(m);
                    continue;
                }
                for (Instruction i : instructions(m)) if (reference(i) instanceof MethodReference r && descriptor(r).equals("(JZ)V")
                        && i.getOpcode().name.startsWith("invoke-virtual") && clean.methods.get(r.toString()) != null) {
                    Method check = clean.methods.get(r.toString());
                    if (instructions(check).stream().anyMatch(a -> a instanceof WideLiteralInstruction
                            && ((WideLiteralInstruction) a).getWideLiteral() == HOME_AWAY_MS) && !homeRefreshCalls(check).isEmpty()) {
                        resumes.add(m);
                        checks.add(check);
                    }
                }
            }
            if (selector.equals("homeResume")) targets.addAll(resumes);
            else if (resumes.size() == 1 && checks.size() == 1) {
                Set<String> calls = homeRefreshCalls(checks.iterator().next());
                Method refresh = calls.size() == 1 ? clean.methods.get(calls.iterator().next()) : null;
                if (refresh == null) fail("Home return check no longer calls one refresh in this build");
                else targets.add(refresh);
            }
        } else { fail("unknown guard selector " + selector); return false; }
        Method original = unique(targets, c.callee);
        Method m = actual(original);
        if (m != null) {
            List<Integer> args = List.of();
            int prep = 0;
            if (selector.equals("visit")) args = List.of(parameter(m, 0), parameter(m, 1));
            if (selector.equals("saveToast")) args = List.of(parameter(m, 0));
            if (selector.equals("homeResume")) args = List.of(parameter(m, 0), parameter(m, 0) + 1);
            if (selector.equals("homeRefresh")) args = List.of(parameter(m, 1), parameter(m, 2));
            if (selector.equals("share")) {
                args = List.of(0, 1); prep = 2;
                List<Instruction> body = instructions(m);
                if (body.size() < 2 || !moveFrom(body.get(0), 0, parameter(m, 0)) || !moveFrom(body.get(1), 1, parameter(m, 2)))
                    fail(c.callee + " no longer supplies the model and source parameters");
            }
            if (selector.equals("shareCloseup")) {
                closeupShareGuard(m, hook);
                sendableStubs();
                return original != null;
            }
            if (selector.equals("assistant") || selector.equals("metaAds") || selector.equals("interstitialExperiment")) {
                // The consent check hands its vendor to the hook; the other checks hand nothing.
                falseGuard(m, hook, selector.equals("metaAds") ? List.of(parameter(m, 0)) : List.of());
                return original != null;
            }
            if (selector.equals("interstitialKillswitch")) {
                answerGuard(m, hook, List.of(), 1);
                return original != null;
            }
            if (selector.equals("update")) {
                before = -1;
                List<Instruction> body = instructions(m);
                for (int i = 0; i < body.size(); i++) if (reference(body.get(i)) instanceof StringReference
                        && ((StringReference) reference(body.get(i))).getString().equals("inAppUpdateManager")) before = i - 5;
            }
            guard(m, hook, before, args, prep, selector.equals("email"), selector.equals("update"));
        }
        return original != null && whole;
    }

    /** A guard on a host method that answers a question: when the hook says so it answers false, and nothing else runs. */
    void falseGuard(Method m, String hook, List<Integer> arguments) {
        answerGuard(m, hook, arguments, 0);
    }

    /** The same guard answering [answer] (0 or 1) instead. */
    void answerGuard(Method m, String hook, List<Integer> arguments, int answer) {
        List<Integer> sites = calls(m, hook, 1);
        if (sites.size() != 1) return;
        List<Instruction> body = instructions(m);
        Layout layout = new Layout(m.getImplementation());
        if (sites.get(0) != 0 || body.size() < 6 || !arguments(body.get(0)).equals(arguments)) {
            fail(hook + " has the wrong guarded placement or arguments in " + m);
            return;
        }
        Instruction result = body.get(1), branch = body.get(2), constant = body.get(3), done = body.get(4);
        if (result.getOpcode() != Opcode.MOVE_RESULT || branch.getOpcode() != Opcode.IF_EQZ || firstRegister(result) != firstRegister(branch)
                || !(branch instanceof OffsetInstruction)
                || layout.addresses.get(2) + ((OffsetInstruction) branch).getCodeOffset() != layout.addresses.get(5))
            fail(hook + " has no false branch to its original body in " + m);
        if (constant.getOpcode() != Opcode.CONST_4 || done.getOpcode() != Opcode.RETURN || firstRegister(constant) != firstRegister(done)
                || ((NarrowLiteralInstruction) constant).getNarrowLiteral() != answer)
            fail(hook + " does not answer " + (answer == 0 ? "false" : "true") + " only in its enabled branch in " + m);
        remove(m, 0, 5);
    }

    /** The static Home refresh calls in [m]: the fragment's owner, a pin map and a default-argument mask. */
    Set<String> homeRefreshCalls(Method m) {
        Set<String> out = new TreeSet<>();
        for (Instruction i : instructions(m)) if ((i.getOpcode() == Opcode.INVOKE_STATIC || i.getOpcode() == Opcode.INVOKE_STATIC_RANGE)
                && reference(i) instanceof MethodReference) {
            MethodReference r = (MethodReference) reference(i);
            if (descriptor(r).equals("(" + r.getDefiningClass() + "Ljava/util/HashMap;I)V")) out.add(r.toString());
        }
        return out;
    }

    /**
     * The save toast stub: one instance check per concrete toast model that reads a save
     * confirmation's text or names the follow suggestion or the "more ideas" confirmation, then
     * false, then the shared true. The message stub is the same for the toast models that show
     * a text they were handed, and [textStub] checks the one for models that ask a field for
     * their text. Answers whether this build has a toast of every kind: a save confirmation, the
     * follow suggestion, one that asks for its text and one that's handed it. The patch sets
     * the capability only then.
     */
    boolean saveToastStub(String model) {
        Set<String> expected = new TreeSet<>();
        boolean saved = false, follow = false;
        for (ClassDef owner : clean.classes.values()) {
            if (AccessFlags.ABSTRACT.isSet(owner.getAccessFlags()) || AccessFlags.INTERFACE.isSet(owner.getAccessFlags())
                    || owner.getType().equals(model)) continue;
            Set<String> seen = new HashSet<>();
            boolean toast = false;
            for (ClassDef cd = clean.classes.get(owner.getSuperclass()); cd != null && seen.add(cd.getType()); cd = clean.classes.get(cd.getSuperclass()))
                if (cd.getType().equals(model)) { toast = true; break; }
            if (!toast) continue;
            for (Method m : owner.getMethods()) for (Instruction i : instructions(m)) if (reference(i) instanceof FieldReference) {
                FieldReference f = (FieldReference) reference(i);
                boolean kind = f.getType().equals(f.getDefiningClass());
                boolean save = f.getType().equals("I") && SAVE_TOAST_STRINGS.contains(f.getName())
                        || kind && f.getName().equals("BOARD_MORE_IDEAS_UPSELL_TOAST");
                boolean suggestion = kind && f.getName().equals("FollowUpsellToast");
                if (save || suggestion) expected.add(owner.getType());
                saved |= save;
                follow |= suggestion;
            }
        }
        instanceStub("isSaveToast", expected, "save toast");
        Map<String, List<String>> texts = textToasts(model);
        textStub(texts);
        Set<String> told = new HashSet<>(expected);
        for (String field : texts.keySet()) told.add(field.substring(0, field.indexOf("->")));
        Set<String> messages = messageToasts(model, told);
        instanceStub("isMessageToast", messages, "message toast");
        return saved && follow && !texts.isEmpty() && !messages.isEmpty();
    }

    /**
     * The stub for the toast models that ask a field for their text. For each of [texts] in turn:
     * is the toast that model, and if it is, does its field hold one of the classes that read a
     * save text. Then false, then the shared true. A model whose field holds anything else falls
     * through to the next, so a removal shown by the same model is never called a save. With no
     * such model the stub must still be the extension's own body, which answers false.
     */
    void textStub(Map<String, List<String>> texts) {
        Method stub = actual(BASE + "ui/UiHooks;->isSaveTextToast(Ljava/lang/Object;)Z");
        if (stub == null) return;
        List<Instruction> body = instructions(stub);
        if (texts.isEmpty()) {
            if (body.size() != 2 || body.get(0).getOpcode() != Opcode.CONST_4 || ((NarrowLiteralInstruction) body.get(0)).getNarrowLiteral() != 0
                    || body.get(1).getOpcode() != Opcode.RETURN || firstRegister(body.get(1)) != firstRegister(body.get(0)))
                fail("text toast stub names toasts this build doesn't have");
            return;
        }
        int size = 4, input = parameter(stub, 0), at = 0;
        for (List<String> sources : texts.values()) size += 4 + 2 * sources.size();
        boolean shaped = body.size() == size;
        Layout code = new Layout(stub.getImplementation());
        for (Map.Entry<String, List<String>> text : texts.entrySet()) {
            if (!shaped) break;
            String model = text.getKey().substring(0, text.getKey().indexOf("->"));
            List<String> sources = text.getValue();
            int next = at + 4 + 2 * sources.size();
            Instruction is = body.get(at), skip = body.get(at + 1), cast = body.get(at + 2), read = body.get(at + 3);
            shaped = is.getOpcode() == Opcode.INSTANCE_OF && ((TwoRegisterInstruction) is).getRegisterB() == input
                    && firstRegister(is) != input && model.equals(String.valueOf(reference(is)))
                    && skip.getOpcode() == Opcode.IF_EQZ && firstRegister(skip) == firstRegister(is)
                    && code.addresses.get(at + 1) + ((OffsetInstruction) skip).getCodeOffset() == code.addresses.get(next)
                    && cast.getOpcode() == Opcode.CHECK_CAST && firstRegister(cast) == input && model.equals(String.valueOf(reference(cast)))
                    && read.getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) read).getRegisterB() == input
                    && firstRegister(read) != input && text.getKey().equals(String.valueOf(reference(read)));
            for (int k = 0; shaped && k < sources.size(); k++) {
                Instruction check = body.get(at + 4 + 2 * k), branch = body.get(at + 5 + 2 * k);
                shaped = check.getOpcode() == Opcode.INSTANCE_OF && ((TwoRegisterInstruction) check).getRegisterB() == firstRegister(read)
                        && firstRegister(check) != firstRegister(read) && sources.get(k).equals(String.valueOf(reference(check)))
                        && branch.getOpcode() == Opcode.IF_NEZ && firstRegister(branch) == firstRegister(check)
                        && code.addresses.get(at + 5 + 2 * k) + ((OffsetInstruction) branch).getCodeOffset() == code.addresses.get(size - 2);
            }
            at = next;
        }
        if (shaped) for (int k = 0; k < 2; k++) {
            Instruction literal = body.get(size - 4 + 2 * k), exit = body.get(size - 3 + 2 * k);
            shaped &= literal.getOpcode() == Opcode.CONST_4 && ((NarrowLiteralInstruction) literal).getNarrowLiteral() == k
                    && exit.getOpcode() == Opcode.RETURN && firstRegister(exit) == firstRegister(literal);
        }
        if (!shaped) fail("text toast stub doesn't ask each of " + texts + " in turn");
    }

    /** Pinterest's methods that read a save confirmation's text, found once. */
    List<Method> saveReaders() {
        if (saveReaders != null) return saveReaders;
        saveReaders = new ArrayList<>();
        for (Method m : clean.methods.values()) {
            if (m.getDefiningClass().startsWith(OWN) || m.getImplementation() == null) continue;
            for (Instruction i : m.getImplementation().getInstructions()) if (i.getOpcode() == Opcode.SGET
                    && reference(i) instanceof FieldReference f && f.getType().equals("I") && SAVE_TOAST_STRINGS.contains(f.getName())) {
                saveReaders.add(m); break;
            }
        }
        return saveReaders;
    }

    /** Whether [type] is [target] or extends it, as far as the clean build's own classes say. */
    boolean inherits(String type, String target) {
        Set<String> seen = new HashSet<>();
        for (String at = type; at != null && seen.add(at); ) {
            if (at.equals(target)) return true;
            ClassDef cd = clean.classes.get(at);
            at = cd == null ? null : cd.getSuperclass();
        }
        return false;
    }

    /**
     * The toast models that ask an interface they hold in a public field for their text, where a
     * class behind that interface reads a save text: each such field as smali names it, with
     * those classes.
     */
    Map<String, List<String>> textToasts(String model) {
        Map<String, Set<String>> sources = new HashMap<>();
        for (Method reader : saveReaders()) {
            ClassDef owner = clean.classes.get(reader.getDefiningClass());
            if (owner == null || !AccessFlags.PUBLIC.isSet(owner.getAccessFlags()) || AccessFlags.ABSTRACT.isSet(owner.getAccessFlags())
                    || AccessFlags.INTERFACE.isSet(owner.getAccessFlags()) || inherits(owner.getType(), model)) continue;
            for (String type : owner.getInterfaces()) sources.computeIfAbsent(type, k -> new TreeSet<>()).add(owner.getType());
        }
        Map<String, List<String>> texts = new TreeMap<>();
        String builder = "(" + TOAST_CONTAINER + ")" + TOAST_VIEW;
        for (ClassDef owner : clean.classes.values()) {
            if (!AccessFlags.PUBLIC.isSet(owner.getAccessFlags()) || AccessFlags.ABSTRACT.isSet(owner.getAccessFlags())
                    || AccessFlags.INTERFACE.isSet(owner.getAccessFlags()) || owner.getType().equals(model)
                    || owner.getType().startsWith(OWN) || !inherits(owner.getType(), model)) continue;
            Set<String> asked = new HashSet<>();
            for (Method m : owner.getMethods()) if (descriptor(m).equals(builder)) for (Instruction i : instructions(m))
                if (reference(i) instanceof MethodReference call && call.getReturnType().equals("Ljava/lang/CharSequence;")) asked.add(call.getDefiningClass());
            for (Field f : owner.getFields()) if (asked.contains(f.getType()) && sources.containsKey(f.getType())
                    && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) && !AccessFlags.STATIC.isSet(f.getAccessFlags()))
                texts.put(owner.getType() + "->" + f.getName() + ":" + f.getType(), new ArrayList<>(sources.get(f.getType())));
        }
        return texts;
    }

    /**
     * The public toast models a method that reads a save text builds, other than the ones
     * [told] apart already, that keep a text in a field of their own or of a class they extend.
     * The model HushPinterest's own messages are built with is never one.
     */
    Set<String> messageToasts(String model, Set<String> told) {
        String own = null;
        Method post = patched.methods.get(BASE + "ui/PinterestToasts;->post(Landroid/app/Activity;Ljava/lang/String;I)Z");
        if (post != null) for (Instruction i : instructions(post)) if (i.getOpcode() == Opcode.NEW_INSTANCE) own = String.valueOf(reference(i));
        Set<String> messages = new TreeSet<>();
        for (Method reader : saveReaders()) for (Instruction i : instructions(reader)) {
            if (i.getOpcode() != Opcode.NEW_INSTANCE) continue;
            String type = String.valueOf(reference(i));
            ClassDef owner = clean.classes.get(type);
            if (owner == null || type.equals(model) || told.contains(type) || !inherits(type, model)
                    || !AccessFlags.PUBLIC.isSet(owner.getAccessFlags()) || AccessFlags.ABSTRACT.isSet(owner.getAccessFlags())
                    || own != null && inherits(own, type)) continue;
            boolean text = false;
            Set<String> seen = new HashSet<>();
            for (ClassDef at = owner; at != null && !at.getType().equals(model) && seen.add(at.getType()); at = clean.classes.get(at.getSuperclass()))
                for (Field f : at.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags())
                        && (f.getType().equals("Ljava/lang/String;") || f.getType().equals("Ljava/lang/CharSequence;"))) text = true;
            if (text) messages.add(type);
        }
        return messages;
    }

    /** True when the toast made at [at] goes into a register that the very next instruction shows. */
    static boolean shownAtOnce(List<Instruction> body, int at) {
        return at + 2 < body.size() && body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT_OBJECT
                && body.get(at + 2).getOpcode() == Opcode.INVOKE_VIRTUAL
                && "Landroid/widget/Toast;->show()V".equals(String.valueOf(reference(body.get(at + 2))))
                && arguments(body.get(at + 2)).equals(List.of(firstRegister(body.get(at + 1))));
    }

    /**
     * The Android toasts the screens that save a pin show. Each Toast.makeText call in a method
     * that reads a save text, and in a static helper one of them hands a text to, goes to the
     * stand-in of the same shape on the same registers when its toast is shown at once. Any
     * other stays as it was. The rule runs once per shape and checks that shape's calls. Its
     * answer is for both: some call was taken over and none was left because it couldn't be.
     */
    boolean androidToast(String hook) {
        String original = TOAST_MAKE + hook.substring(hook.indexOf('('));
        Map<String, Method> makers = new LinkedHashMap<>();
        for (Method reader : saveReaders()) {
            makers.put(reader.toString(), reader);
            for (Instruction i : instructions(reader)) {
                if (!i.getOpcode().name().startsWith("INVOKE_STATIC") || !(reference(i) instanceof MethodReference)) continue;
                MethodReference call = (MethodReference) reference(i);
                if (call.getDefiningClass().startsWith(OWN) || !descriptor(call).equals("(Landroid/content/Context;Ljava/lang/CharSequence;I)V")) continue;
                Method helper = clean.methods.get(call.toString());
                if (helper != null && helper.getImplementation() != null && AccessFlags.STATIC.isSet(helper.getAccessFlags()))
                    makers.put(helper.toString(), helper);
            }
        }
        int sites = 0, unsure = 0, taken = 0;
        for (Method maker : makers.values()) {
            List<Instruction> was = instructions(maker);
            List<Integer> originals = new ArrayList<>();
            int left = 0;
            for (int at = 0; at < was.size(); at++) {
                if (!was.get(at).getOpcode().name().startsWith("INVOKE_STATIC") || !(reference(was.get(at)) instanceof MethodReference)) continue;
                MethodReference call = (MethodReference) reference(was.get(at));
                if (!call.toString().startsWith(TOAST_MAKE + "(") || !TOAST_SHAPES.contains(descriptor(call))) continue;
                boolean shown = shownAtOnce(was, at);
                if (shown) sites++; else unsure++;
                if (!call.toString().equals(original)) continue;
                if (shown) originals.add(at); else left++;
            }
            if (originals.isEmpty()) continue;
            taken += originals.size();
            Method m = actual(maker);
            List<Integer> hooked = calls(m, hook, originals.size());
            if (m == null) continue;
            List<Instruction> body = instructions(m);
            if (callSites(body, original).size() != left) fail(original + " remains beside its stand-in in " + m);
            for (int n = 0; n < Math.min(hooked.size(), originals.size()); n++) {
                Instruction old = was.get(originals.get(n));
                if (!arguments(body.get(hooked.get(n))).equals(arguments(old))) fail(hook + " changed its argument registers in " + m);
                edits.computeIfAbsent(m.toString(), k -> new FeatureEdits()).replacements.put(hooked.get(n), old);
            }
        }
        if (taken > 0) {
            Method stand = actual(hook);
            if (stand != null) fallback(stand, original);
        }
        return sites > 0 && unsure == 0;
    }

    /**
     * A stub that answers true for an instance of one of the [expected] classes: a check apiece,
     * then false, then the shared true. With none expected it must still be the extension's own
     * body, which answers false.
     */
    void instanceStub(String name, Set<String> expected, String what) {
        Method stub = actual(BASE + "ui/UiHooks;->" + name + "(Ljava/lang/Object;)Z");
        if (stub == null) return;
        List<Instruction> body = instructions(stub);
        if (expected.isEmpty()) {
            if (body.size() != 2 || body.get(0).getOpcode() != Opcode.CONST_4 || ((NarrowLiteralInstruction) body.get(0)).getNarrowLiteral() != 0
                    || body.get(1).getOpcode() != Opcode.RETURN || firstRegister(body.get(1)) != firstRegister(body.get(0)))
                fail(what + " stub names toasts this build doesn't have");
            return;
        }
        int n = (body.size() - 4) / 2, input = parameter(stub, 0);
        List<String> named = new ArrayList<>();
        boolean shaped = body.size() == 2 * expected.size() + 4;
        Layout code = new Layout(stub.getImplementation());
        for (int k = 0; shaped && k < n; k++) {
            Instruction check = body.get(2 * k), branch = body.get(2 * k + 1);
            shaped = check.getOpcode() == Opcode.INSTANCE_OF && ((TwoRegisterInstruction) check).getRegisterB() == input
                    && branch.getOpcode() == Opcode.IF_NEZ && firstRegister(branch) == firstRegister(check)
                    && code.addresses.get(2 * k + 1) + ((OffsetInstruction) branch).getCodeOffset() == code.addresses.get(2 * n + 2);
            named.add(String.valueOf(reference(check)));
        }
        if (shaped) for (int k = 0; k < 2; k++) {
            Instruction literal = body.get(2 * n + 2 * k), exit = body.get(2 * n + 2 * k + 1);
            shaped &= literal.getOpcode() == Opcode.CONST_4 && ((NarrowLiteralInstruction) literal).getNarrowLiteral() == k
                    && exit.getOpcode() == Opcode.RETURN && firstRegister(exit) == firstRegister(literal);
        }
        if (!shaped || !new TreeSet<>(named).equals(expected) || named.size() != expected.size())
            fail(what + " stub names " + named + " instead of the " + what + " models " + expected);
    }

    /**
     * The closeup share's sendable stubs: each casts its input and returns one field, the id and
     * the kind the sendable's (String, int) constructor stores from those parameters. Its
     * accessors change meaning between builds, so nothing else names the pin reliably.
     */
    void sendableStubs() {
        String sendable = "Lcom/pinterest/sendshare/model/SendableObject;";
        ClassDef owner = clean.classes.get(sendable);
        List<Method> inits = new ArrayList<>();
        if (owner != null) for (Method m : owner.getMethods())
            if (m.getName().equals("<init>") && descriptor(m).equals("(Ljava/lang/String;I)V") && m.getImplementation() != null) inits.add(m);
        if (inits.size() != 1) { fail("share sendable has no single (String, int) constructor"); return; }
        Method init = inits.get(0);
        int registers = init.getImplementation().getRegisterCount(), self = parameter(init, -1);
        List<String> ids = new ArrayList<>(), kinds = new ArrayList<>();
        // Stores into the sendable's own field of the parameter's type, through this, the same
        // three things the patch requires, so a parameter forwarded elsewhere isn't counted.
        for (Instruction i : instructions(init)) {
            if (!(reference(i) instanceof FieldReference field) || !(i instanceof TwoRegisterInstruction two)
                    || two.getRegisterB() != self || !field.getDefiningClass().equals(sendable)) continue;
            if (i.getOpcode() == Opcode.IPUT_OBJECT && firstRegister(i) == registers - 2 && field.getType().equals("Ljava/lang/String;"))
                ids.add(String.valueOf(field));
            if (i.getOpcode() == Opcode.IPUT && firstRegister(i) == registers - 1 && field.getType().equals("I")) kinds.add(String.valueOf(field));
        }
        if (ids.size() != 1 || kinds.size() != 1) { fail("share sendable constructor doesn't store one id and one kind"); return; }
        String own = BASE + "actions/SystemShare;->";
        Method id = stub(own + "sendableId(Ljava/lang/Object;)Ljava/lang/String;", List.of(Opcode.CHECK_CAST, Opcode.IGET_OBJECT,
                Opcode.RETURN_OBJECT), Arrays.asList(sendable, ids.get(0), null));
        Method kind = stub(own + "sendableType(Ljava/lang/Object;)I", List.of(Opcode.CHECK_CAST, Opcode.IGET, Opcode.RETURN),
                Arrays.asList(sendable, kinds.get(0), null));
        for (Method m : new Method[]{id, kind}) {
            if (m == null) continue;
            List<Instruction> body = instructions(m);
            if (((TwoRegisterInstruction) body.get(1)).getRegisterB() != parameter(m, 0) || firstRegister(body.get(2)) != firstRegister(body.get(1)))
                fail(m + " doesn't return the field it reads from its own sendable");
        }
    }

    boolean hasSendableShareSource(Method m) {
        boolean sendable = false, source = false, superCreate = false;
        for (Instruction i : instructions(m)) {
            Reference r = reference(i);
            if (i.getOpcode() == Opcode.CHECK_CAST && "Lcom/pinterest/sendshare/model/SendableObject;".equals(String.valueOf(r))) sendable = true;
            if (i.getOpcode() == Opcode.CHECK_CAST && sourceEnum(String.valueOf(r))) source = true;
            if (i.getOpcode().name.startsWith("invoke-super") && methodNamed(i, "onCreate", "(Landroid/os/Bundle;)V")) superCreate = true;
        }
        return sendable && source && superCreate;
    }

    boolean sourceEnum(String type) {
        ClassDef cd = clean.classes.get(type);
        if (cd == null || !"Ljava/lang/Enum;".equals(cd.getSuperclass())) return false;
        Set<String> names = new HashSet<>();
        for (Field field : cd.getFields()) names.add(field.getName());
        return names.containsAll(Set.of("SHARE", "DOWNLOAD", "SCREENSHOT"));
    }

    void closeupShareGuard(Method m, String hook) {
        Method original = clean.methods.get(m.toString());
        List<Instruction> cleanBody = instructions(original);
        int sendable = -1, source = -1, superAt = -1;
        for (int at = 0; at < cleanBody.size(); at++) {
            Instruction i = cleanBody.get(at);
            Reference r = reference(i);
            if (i.getOpcode() == Opcode.CHECK_CAST && "Lcom/pinterest/sendshare/model/SendableObject;".equals(String.valueOf(r))) sendable = uniqueRegister(sendable, firstRegister(i), hook + " sendable");
            if (i.getOpcode() == Opcode.CHECK_CAST && sourceEnum(String.valueOf(r))) source = uniqueRegister(source, firstRegister(i), hook + " source");
            if (i.getOpcode().name.startsWith("invoke-super") && methodNamed(i, "onCreate", "(Landroid/os/Bundle;)V")) superAt = uniqueRegister(superAt, at, hook + " superclass call");
        }
        List<Integer> sites = calls(m, hook, 1);
        if (sites.size() != 1) return;
        int at = sites.get(0);
        List<Instruction> body = instructions(m);
        Layout layout = new Layout(m.getImplementation());
        int returnAt = at + 4;
        int resume = returnAt + 1;
        if (sendable < 0 || source < 0 || superAt < 0 || at != superAt + 1
                || !arguments(body.get(at)).equals(List.of(sendable, source)) || resume > body.size() || at + 2 >= body.size()) {
            fail(hook + " has the wrong closeup placement or arguments in " + m); return;
        }
        Instruction answer = body.get(at + 1);
        Instruction branch = body.get(at + 2);
        if (answer.getOpcode() != Opcode.MOVE_RESULT || branch.getOpcode() != Opcode.IF_EQZ
                || firstRegister(answer) != firstRegister(branch) || !(branch instanceof OffsetInstruction)
                || layout.addresses.get(at + 2) + ((OffsetInstruction) branch).getCodeOffset()
                != (resume == body.size() ? layout.size : layout.addresses.get(resume)))
            fail(hook + " has no false branch to the closeup original body in " + m);
        Reference dismissed = reference(body.get(at + 3));
        if (!(dismissed instanceof MethodReference) || !((MethodReference) dismissed).getParameterTypes().isEmpty()
                || !((MethodReference) dismissed).getReturnType().equals("V")
                || !arguments(body.get(at + 3)).equals(List.of(parameter(m, -1))))
            fail(hook + " no longer dismisses the native closeup sheet in " + m);
        if (body.get(returnAt).getOpcode() != Opcode.RETURN_VOID)
            fail(hook + " does not finish only its enabled closeup branch in " + m);
        remove(m, at, resume);
    }

    int uniqueRegister(int current, int next, String label) {
        if (current >= 0 && current != next) fail(label + " is not unique");
        return next;
    }

    static boolean moveFrom(Instruction i, int to, int from) {
        return i.getOpcode().name.startsWith("move-object") && i instanceof TwoRegisterInstruction
                && ((TwoRegisterInstruction) i).getRegisterA() == to && ((TwoRegisterInstruction) i).getRegisterB() == from;
    }

    List<Method> updateTargets() {
        List<Method> out = new ArrayList<>();
        for (Method m : clean.holding("inAppUpdateManager")) if (m.getName().equals("invokeSuspend")
                && descriptor(m).equals("(Ljava/lang/Object;)Ljava/lang/Object;")) out.add(m);
        return out;
    }

    /**
     * Whether Play Core's in-app update client is in the build. 14.46.0 flattened its classes out of
     * com/google/android/play/core/appupdate, so it's told by the call it logs, as the patch does.
     */
    boolean playCoreUpdates() {
        return !clean.classesHolding("requestUpdateInfo(%s)").isEmpty();
    }

    static Set<String> fieldNames(Method m) {
        Set<String> names = new HashSet<>();
        for (Instruction i : instructions(m)) if (reference(i) instanceof FieldReference) names.add(((FieldReference) reference(i)).getName());
        return names;
    }
}
