package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
import com.android.tools.smali.dexlib2.iface.Method;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement;
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload;
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction;
import com.android.tools.smali.dexlib2.iface.reference.MethodReference;
import com.android.tools.smali.dexlib2.iface.reference.FieldReference;

import java.io.File;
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

import static dexdiff.Comments.*;
import static dexdiff.Contracts.*;
import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Save media and the saved posts it reads. */
final class SaveMedia {
    /**
     * Where Save photos and videos hooks, read off the post menu's Copy link row in the clean build:
     * the menu lambda, the index of its Copy link row call and the lambda's own register, the
     * composer's type, the row and the calls and literals that build its arguments, the menu's post,
     * activity and controller fields, and the call Copy link's click closes the menu with.
     */
    record SaveMediaSites(Method menu, int rowAt, int self, String composerType, MethodReference row, FieldReference base,
            MethodReference role, int roleArgument, MethodReference clickModifier, int enabled, MethodReference style,
            MethodReference icon, List<Integer> iconArguments, FieldReference media, FieldReference activity,
            FieldReference controller, MethodReference dismiss) {}

    /**
     * One InstagramMedia bridge: its name, the type it casts its argument to, and the getter it
     * calls, by invoke-virtual or invoke-interface, or null; or [reads], the field reads that leave
     * its answer in its argument's register, in order, when it may answer that way instead.
     */
    record SaveBridge(String name, String receiver, Opcode call, String getter, List<String> reads) {
        SaveBridge(String name, String receiver, Opcode call, String getter) {
            this(name, receiver, call, getter, List.of());
        }
    }

    static final Set<Opcode> SAVE_OBJECT_MOVES = Set.of(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16);
    static final Set<Opcode> SAVE_EXITS = Set.of(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW);

    /**
     * Save photos and videos. Copy link's own path in the post menu gets a copy of its row call,
     * then SaveMediaRow.add with the lambda and its composer, then a goto past the original call,
     * which every branch to it still reaches; nothing else in the menu changes, and it's the one
     * host method that calls add. showRow draws Threads' row the way Copy link's is drawn, each
     * argument read back to the calls and literals the patch found; media, activity and dismiss read
     * the menu's post, activity and controller fields and close it with Copy link's call; the click
     * is a kotlin Function0; and each InstagramMedia bridge casts its argument to the model and
     * returns the field or getter the patch found.
     */
    static void featureSaveMedia(Map<String, List<Method>> clean, Map<String, List<Method>> patched,
            File cleanApk, File patchedApk) throws Exception {
        Map<String, List<ClassDef>> classes = featureClassIndex(cleanApk);
        SaveMediaSites sites = featureSaveMediaSites(clean, classes);
        List<SaveBridge> bridges = featureSaveBridges(classes);
        Instruction rowCall = instructions(sites.menu()).get(sites.rowAt());
        FeatureInsert hook = (body, at) -> {
            requireFeature(at < body.size() && featureInstruction(body.get(at)).equals(featureInstruction(rowCall)),
                    "Copy link's own path doesn't draw a copy of its row call, " + featureInstruction(rowCall) + ", at instruction " + at);
            requireFeature(at + 1 < body.size() && isStaticInvoke(body.get(at + 1).getOpcode()) && reference(body.get(at + 1)).equals(ADD_SAVE_ROW),
                    "missing " + ADD_SAVE_ROW + " at instruction " + (at + 1) + ", after the copy of Copy link's row call");
            int[] passed = invokeRegisters(body.get(at + 1));
            requireFeature(Arrays.equals(passed, new int[]{sites.self(), sites.self() + 1}),
                    ADD_SAVE_ROW + " at instruction " + (at + 1) + " passes " + Arrays.toString(passed)
                            + ", not the menu and its composer, v" + sites.self() + " and v" + (sites.self() + 1));
            // The goto lands right past the original call, where Copy link's row call goes on to.
            requireFeature(at + 3 < body.size() && body.get(at + 2).getOpcode().name.startsWith("goto")
                    && ((OffsetInstruction) body.get(at + 2)).getCodeOffset() == body.get(at + 2).getCodeUnits() + body.get(at + 3).getCodeUnits(),
                    "the Save hook doesn't go from instruction " + (at + 2) + " to where Copy link's row call goes, past the original call");
            return 3;
        };
        featureBody(sites.menu(), featureMethod(patched, featureSig(sites.menu())), 0, Map.of(), ADD_SAVE_ROW, null, Map.of(sites.rowAt(), hook));
        featureHostCalls(patched, ADD_SAVE_ROW, Map.of(featureSig(sites.menu()), 1));
        featureSaveShowRow(featureMethod(patched, SAVE_SHOW_ROW), sites);
        String menuType = sites.menu().getDefiningClass();
        featureSaveReader(featureMethod(patched, SAVE_MEDIA_OF), menuType, sites.media(), "the menu's post");
        featureSaveReader(featureMethod(patched, SAVE_ACTIVITY_OF), menuType, sites.activity(), "the menu's activity");
        featureSaveDismiss(featureMethod(patched, SAVE_DISMISS), sites);
        List<ClassDef> clicks = featureClassIndex(patchedApk).getOrDefault(SAVE_CLICK, List.of());
        ClassDef click = featureOne(clicks, SAVE_CLICK);
        requireFeature(click.getInterfaces().equals(List.of(FUNCTION0)),
                SAVE_CLICK + " implements " + click.getInterfaces() + ", not " + FUNCTION0 + ", so Threads' row can't take it");
        Method invoke = featureMethod(patched, SAVE_CLICK + "->invoke()Ljava/lang/Object;");
        requireFeature(AccessFlags.PUBLIC.isSet(invoke.getAccessFlags()) && !AccessFlags.STATIC.isSet(invoke.getAccessFlags()),
                SAVE_CLICK + "'s invoke() isn't a public instance method");
        Set<String> written = new TreeSet<>();
        for (SaveBridge bridge : bridges) written.add(featureSaveBridge(patched, bridge));
        for (String stub : featureSaveBridgeSigs(patched)) requireFeature(written.contains(stub),
                stub + " isn't one of the bridges the Save patch writes, so it would still answer as its stub does");
        System.out.println("[diff] threads-feature saveMedia: Copy link's row at " + sites.rowAt() + " of " + featureSig(sites.menu())
                + ", closed by " + featureSig(sites.dismiss()));
    }

    static ClassDef featureSaveClass(Map<String, List<ClassDef>> classes, String type) {
        List<ClassDef> found = classes.getOrDefault(type, List.of());
        requireFeature(found.size() == 1, "expected one definition of " + type + ", found " + found.size());
        return found.get(0);
    }

    /** The index of the instruction at [address] in [layout], refusing an address between two. */
    static int featureSaveIndex(Layout layout, int address) {
        int index = layout.addresses.indexOf(address);
        requireFeature(index >= 0, "a branch lands between instructions");
        return index;
    }

    /** The post menu's Copy link item: the one class whose toString() says "CopyLinkAction". */
    static String featureSaveCopyLink(Map<String, List<Method>> clean) {
        Set<String> owners = new TreeSet<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getName().equals("toString") && m.getParameterTypes().isEmpty() && m.getReturnType().equals("Ljava/lang/String;")
                    && holds(m, COPY_LINK)) owners.add(m.getDefiningClass());
        }
        return featureOne(new ArrayList<>(owners), "the post menu's Copy link item, the class whose toString says \"" + COPY_LINK + "\",");
    }

    /** The indices of [m]'s instance-of checks for [type]. */
    static List<Integer> featureSaveChecks(Method m, String type) {
        List<Integer> checks = new ArrayList<>();
        List<Instruction> body = instructions(m);
        for (int n = 0; n < body.size(); n++) if (body.get(n).getOpcode() == Opcode.INSTANCE_OF && reference(body.get(n)).equals(type)) checks.add(n);
        return checks;
    }

    /**
     * Where the Save row goes, read the way the Save patch reads it and never by obfuscated name.
     * The menu is the one lambda holding the menu's note that checks for the Copy link item, which
     * it does once, skipping a case nothing outside branches into. That case makes one row call
     * taking (composer, modifier, style, icon, String), which Copy link's own path falls into and
     * nothing else in the case branches to. Its
     * composer is the lambda's composer parameter, cast; its modifier a click call on a static base,
     * a role built from a literal, a new click and literals, perhaps under up to three more
     * modifiers; its style built from the composer alone; and its icon from the composer, one of
     * Threads' drawables and literals. The click is a merged lambda over one object, whose case for
     * Copy link casts that object to the controller and closes the menu with one no-argument call
     * before a goto. The menu has one field each for the post, the activity and the controller, and
     * everything showRow and the readers use is public.
     */
    static SaveMediaSites featureSaveMediaSites(Map<String, List<Method>> clean, Map<String, List<ClassDef>> classes) {
        String copyLink = featureSaveCopyLink(clean);
        Map<String, Method> menus = new TreeMap<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (m.getImplementation() != null && holdsNote(m, MENU_NOTE) && !featureSaveChecks(m, copyLink).isEmpty()) menus.putIfAbsent(featureSig(m), m);
        }
        Method menu = featureOne(new ArrayList<>(menus.values()), "the post menu, the lambda holding \"" + MENU_NOTE + "\" that checks for Copy link,");
        FeatureFlow flow = new FeatureFlow(menu);
        List<Instruction> body = flow.layout.instructions;

        List<Integer> checks = featureSaveChecks(menu, copyLink);
        requireFeature(checks.size() == 1, "the post menu checks for Copy link " + checks.size() + " times, not once");
        int checkAt = checks.get(0);
        requireFeature(checkAt + 1 < body.size() && body.get(checkAt + 1).getOpcode() == Opcode.IF_EQZ
                && registerA(body.get(checkAt + 1)) == registerA(body.get(checkAt)),
                "the post menu doesn't skip its Copy link case when the item isn't Copy link");
        int skipAt = featureSaveIndex(flow.layout, flow.layout.addresses.get(checkAt + 1) + ((OffsetInstruction) body.get(checkAt + 1)).getCodeOffset());
        requireFeature(skipAt > checkAt + 2, "the post menu's Copy link case is empty");

        List<Integer> rows = new ArrayList<>();
        for (int at = checkAt + 2; at < skipAt; at++) {
            if (!isStaticInvoke(body.get(at).getOpcode())) continue;
            MethodReference call = callee(body.get(at));
            if (call.getReturnType().equals("V") && call.getParameterTypes().size() == 5
                    && call.getParameterTypes().get(4).toString().equals("Ljava/lang/String;")) rows.add(at);
        }
        requireFeature(rows.size() == 1, "the post menu's Copy link case makes " + rows.size() + " row calls, not one");
        int rowAt = rows.get(0);
        MethodReference row = callee(body.get(rowAt));
        List<String> rowParams = featureParams(row);
        String composerType = rowParams.get(0);
        int[] rowArgs = invokeRegisters(body.get(rowAt));

        // The copy goes in just before the call, where only Copy link's own path runs: that path
        // falls into the call from the instruction before it, and nothing outside the case branches
        // or throws into the case. Other items may still branch to the call itself, but nothing in
        // the case may: code inserted with labels leaves a branch, case or handler aimed at the call
        // landing on the original, past the copy, so only falling into it runs the Save row.
        requireFeature(rowAt - 1 >= checkAt + 2, "the post menu's Copy link case starts with its row call");
        requireFeature(rowAt + 1 < body.size(), "the post menu ends on Copy link's row call");
        requireFeature(flow.normal.get(rowAt - 1).contains(rowAt), "Copy link's own path doesn't fall into its row call");
        boolean entered = false;
        for (int from = 0; from < body.size() && !entered; from++) {
            boolean outside = from < checkAt + 1 || from >= rowAt;
            for (int to : flow.normal.get(from)) if (outside && to >= checkAt + 2 && to < rowAt) entered = true;
            for (int to : flow.guarded.get(from)) if (to >= checkAt + 2 && to < rowAt) entered = true;
        }
        requireFeature(!entered, "the post menu branches into its Copy link case");
        for (int from = checkAt + 1; from < rowAt; from++) {
            List<Integer> aimed = new ArrayList<>(flow.guarded.get(from));
            Instruction i = body.get(from);
            if (i instanceof OffsetInstruction && i.getOpcode() != Opcode.FILL_ARRAY_DATA) {
                int target = flow.layout.addresses.get(from) + ((OffsetInstruction) i).getCodeOffset();
                if (i.getOpcode() == Opcode.PACKED_SWITCH || i.getOpcode() == Opcode.SPARSE_SWITCH) {
                    for (SwitchElement e : ((SwitchPayload) flow.layout.byAddress.get(target)).getSwitchElements())
                        aimed.add(featureSaveIndex(flow.layout, flow.layout.addresses.get(from) + e.getOffset()));
                } else aimed.add(featureSaveIndex(flow.layout, target));
            }
            requireFeature(!aimed.contains(rowAt), "the post menu's Copy link case branches from instruction " + from
                    + " straight to its row call at instruction " + rowAt + ", past where the Save row goes");
        }

        // The hook passes the lambda and its composer parameter, so neither may change, and the row's
        // composer has to be that parameter, cast.
        requireFeature(!AccessFlags.STATIC.isSet(menu.getAccessFlags()) && !menu.getParameterTypes().isEmpty()
                && kindOf(menu.getParameterTypes().get(0)) == 'L', "the post menu isn't a lambda taking its composer first");
        int self = featureThis(menu);
        for (Instruction i : body) requireFeature(!featureWrites(i, self) && !featureWrites(i, self + 1), "the post menu overwrites its own parameters");
        int composer = rowArgs[0];
        requireFeature(featureSaveComposer(flow, self, composerType, composer, featureSaveOnPath(flow, rowAt, composer), new HashSet<>()),
                "the post menu's Copy link row isn't passed the menu's composer parameter");

        // The modifier: Copy link's click call, perhaps under more modifiers of the same type.
        int clickAt = featureSaveProducer(body, featureSaveOnPath(flow, rowAt, rowArgs[1]), "Copy link's modifier");
        int hops = 0;
        while (!featureSaveIsClick(callee(body.get(clickAt)), rowParams.get(1))) {
            MethodReference hop = callee(body.get(clickAt));
            List<String> params = featureParams(hop);
            requireFeature(++hops <= 3 && !params.isEmpty() && params.get(0).equals(rowParams.get(1)) && hop.getReturnType().equals(rowParams.get(1)),
                    "Copy link's modifier isn't built by a click call: " + featureSig(hop));
            clickAt = featureSaveProducer(body, flow.reaching(clickAt, invokeRegisters(body.get(clickAt))[0]), "Copy link's modifier");
        }
        MethodReference clickModifier = callee(body.get(clickAt));
        int[] clickArgs = invokeRegisters(body.get(clickAt));
        Set<Integer> baseWrites = flow.reaching(clickAt, clickArgs[0]);
        requireFeature(baseWrites.size() == 1 && !baseWrites.contains(-1) && body.get(baseWrites.iterator().next()).getOpcode() == Opcode.SGET_OBJECT,
                "Copy link's modifier isn't built on a static base modifier");
        FieldReference base = (FieldReference) ((ReferenceInstruction) body.get(baseWrites.iterator().next())).getReference();
        int roleAt = featureSaveProducer(body, flow.reaching(clickAt, clickArgs[1]), "Copy link's role");
        MethodReference role = callee(body.get(roleAt));
        requireFeature(featureParams(role).equals(List.of("I")) && role.getReturnType().equals(clickModifier.getParameterTypes().get(1).toString()),
                "Copy link's role isn't built from an int: " + featureSig(role));
        int roleArgument = featureSaveLiteral(flow, roleAt, invokeRegisters(body.get(roleAt))[0], "role");
        if (clickArgs.length == 5) requireFeature(featureSaveLiteral(flow, clickAt, clickArgs[3], "click label") == 0, "Copy link's click has a label");
        int enabled = featureSaveLiteral(flow, clickAt, clickArgs[clickArgs.length - 1], "enabled flag");

        int styleAt = featureSaveProducer(body, featureSaveOnPath(flow, rowAt, rowArgs[2]), "Copy link's style");
        MethodReference style = callee(body.get(styleAt));
        requireFeature(featureParams(style).equals(List.of(composerType)) && style.getReturnType().equals(rowParams.get(2)),
                "Copy link's style isn't built from the composer alone: " + featureSig(style));
        requireFeature(invokeRegisters(body.get(styleAt))[0] == composer, "Copy link's style isn't built from the row's composer");
        int iconAt = featureSaveProducer(body, featureSaveOnPath(flow, rowAt, rowArgs[3]), "Copy link's icon");
        MethodReference icon = callee(body.get(iconAt));
        List<String> iconParams = featureParams(icon);
        requireFeature(iconParams.size() >= 2 && iconParams.get(0).equals(composerType) && iconParams.get(1).equals("I")
                && iconParams.subList(2, iconParams.size()).stream().allMatch(p -> p.equals("I") || p.equals("Z")),
                "Copy link's icon isn't built from the composer, a drawable and literals: " + featureSig(icon));
        int[] iconArgs = invokeRegisters(body.get(iconAt));
        requireFeature(iconArgs[0] == composer, "Copy link's icon isn't built from the row's composer");
        requireFeature(featureSaveLiteral(flow, iconAt, iconArgs[1], "icon") >>> 24 == 0x7f, "Copy link's icon isn't one of Threads' resources");
        List<Integer> iconArguments = new ArrayList<>();
        for (int n = 2; n < iconArgs.length; n++) iconArguments.add(featureSaveLiteral(flow, iconAt, iconArgs[n], "icon flag"));

        // Copy link's click, which names the controller and how the menu closes.
        // Most builds construct it in the menu. Some 455 builds call a static factory of the click's
        // own, which constructs it from its parameters, remembers it and hands it back.
        List<Integer> news = new ArrayList<>(), factories = new ArrayList<>();
        for (int write : flow.reaching(clickAt, clickArgs[2])) {
            if (write >= 0 && body.get(write).getOpcode() == Opcode.NEW_INSTANCE) news.add(write);
            if (write > 0 && body.get(write).getOpcode() == Opcode.MOVE_RESULT_OBJECT && isStaticInvoke(body.get(write - 1).getOpcode())) factories.add(write - 1);
        }
        requireFeature(news.size() == 1 || news.isEmpty() && factories.size() == 1, "Copy link's click isn't one new object");
        String click;
        MethodReference constructor;
        int caseAt;
        int[] caseArgs;
        if (news.size() == 1) {
            int newAt = news.get(0);
            click = reference(body.get(newAt));
            int constructAt = -1;
            for (int at = newAt + 1; at < skipAt && constructAt < 0; at++) {
                Opcode op = body.get(at).getOpcode();
                if ((op == Opcode.INVOKE_DIRECT || op == Opcode.INVOKE_DIRECT_RANGE) && callee(body.get(at)).getDefiningClass().equals(click)
                        && callee(body.get(at)).getName().equals("<init>")) constructAt = at;
            }
            requireFeature(constructAt >= 0, "Copy link's click is never constructed");
            constructor = callee(body.get(constructAt));
            caseAt = constructAt;
            caseArgs = Arrays.copyOfRange(invokeRegisters(body.get(constructAt)), 1, invokeRegisters(body.get(constructAt)).length);
        } else {
            caseAt = factories.get(0);
            MethodReference made = callee(body.get(caseAt));
            click = made.getReturnType();
            Method factory = null;
            for (ClassDef c : classes.getOrDefault(click, List.of())) for (Method m : c.getMethods()) {
                if (m.getName().equals(made.getName()) && featureParams(m).equals(featureParams(made)) && m.getReturnType().equals(click)) factory = m;
            }
            requireFeature(made.getDefiningClass().equals(click) && factory != null && factory.getImplementation() != null,
                    "Copy link's click comes from " + featureSig(made) + ", not a factory of its own");
            // new-instance, <init> from the parameters, perhaps the composer remembering it, return-object.
            List<Instruction> code = new ArrayList<>();
            for (Instruction i : instructions(factory)) if (i.getOpcode() != Opcode.NOP) code.add(i);
            boolean shaped = (code.size() == 3 || code.size() == 4) && code.get(0).getOpcode() == Opcode.NEW_INSTANCE && reference(code.get(0)).equals(click)
                    && (code.get(1).getOpcode() == Opcode.INVOKE_DIRECT || code.get(1).getOpcode() == Opcode.INVOKE_DIRECT_RANGE)
                    && callee(code.get(1)).getDefiningClass().equals(click) && callee(code.get(1)).getName().equals("<init>")
                    && invokeRegisters(code.get(1))[0] == registerA(code.get(0))
                    && code.get(code.size() - 1).getOpcode() == Opcode.RETURN_OBJECT && registerA(code.get(code.size() - 1)) == registerA(code.get(0));
            if (shaped && code.size() == 4) {
                int[] remembered = invokeRegisters(code.get(2));
                shaped = (code.get(2).getOpcode() == Opcode.INVOKE_INTERFACE || code.get(2).getOpcode() == Opcode.INVOKE_VIRTUAL)
                        && remembered.length == 2 && remembered[1] == registerA(code.get(0));
            }
            requireFeature(shaped, "Copy link's click factory " + featureSig(factory) + " doesn't just make the click and hand it back");
            constructor = callee(code.get(1));
            int first = factory.getImplementation().getRegisterCount() - factory.getParameterTypes().stream().mapToInt(Registers::slots).sum();
            int[] passed = invokeRegisters(body.get(caseAt)), init = invokeRegisters(code.get(1));
            caseArgs = new int[init.length - 1];
            for (int n = 1; n < init.length; n++) {
                int word = init[n] - first;
                caseArgs[n - 1] = word >= 0 && word < passed.length ? passed[word] : -1;
            }
        }
        List<String> constructorParams = featureParams(constructor);
        List<ClassDef> clickClasses = classes.getOrDefault(click, List.of());
        requireFeature(!clickClasses.isEmpty(), "Threads carries no " + click);
        List<Field> intFields = new ArrayList<>(), objectFields = new ArrayList<>();
        for (Field f : clickClasses.get(0).getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags())) {
            if (f.getType().equals("I")) intFields.add(f);
            if (f.getType().equals(FEATURE_OBJECT)) objectFields.add(f);
        }
        // 451 captures the two strings passed to Copy link before the case id and controller. The
        // controller remains its only Object field, whose cast and closing call are checked below.
        boolean controllerCapture = !constructorParams.isEmpty() && constructorParams.get(0).equals(FEATURE_OBJECT)
                || constructorParams.equals(List.of("Ljava/lang/String;", "Ljava/lang/String;", "I", FEATURE_OBJECT));
        requireFeature(constructorParams.stream().filter("I"::equals).count() == 1 && intFields.size() == 1 && objectFields.size() == 1 && controllerCapture,
                "Copy link's click isn't a merged lambda over one object: " + featureSig(constructor));
        int caseRegister = caseArgs[constructorParams.indexOf("I")];
        requireFeature(caseRegister >= 0, "Copy link's click factory doesn't take its case from the menu");
        int which = featureSaveLiteral(flow, caseAt, caseRegister, "click case");
        MethodReference dismiss = featureSaveClickCase(clickClasses.get(0), intFields.get(0).getName(), objectFields.get(0).getName(), which);
        String controller = dismiss.getDefiningClass();

        ClassDef menuClass = featureSaveClass(classes, menu.getDefiningClass());
        SaveMediaSites sites = new SaveMediaSites(menu, rowAt, self, composerType, row, base, role, roleArgument, clickModifier, enabled,
                style, icon, iconArguments, featureSaveField(menuClass, featurePost().type(), "post"), featureSaveField(menuClass, ANDROID_ACTIVITY, "activity"),
                featureSaveField(menuClass, controller, "controller"), dismiss);
        for (MethodReference m : List.of(row, role, clickModifier, style, icon, dismiss)) featureSavePublic(classes, m);
        for (FieldReference f : List.of(base, sites.media(), sites.activity(), sites.controller())) featureSavePublic(classes, f);
        return sites;
    }

    /** What [register] holds as the row call runs on Copy link's own path, which comes from the instruction before it. */
    static Set<Integer> featureSaveOnPath(FeatureFlow flow, int rowAt, int register) {
        return featureWrites(flow.layout.instructions.get(rowAt - 1), register) ? Set.of(rowAt - 1) : flow.reaching(rowAt - 1, register);
    }

    /**
     * Whether every write in [reaching] hands [register] the menu's composer parameter, the register
     * above [self], through object copies and casts to [composerType]. Writes that never reach the
     * row don't count, since 450 reuses the register once the menu is drawn.
     */
    static boolean featureSaveComposer(FeatureFlow flow, int self, String composerType, int register, Set<Integer> reaching, Set<Integer> followed) {
        if (register == self + 1) return true;
        if (reaching.isEmpty() || reaching.contains(-1)) return false;
        for (int write : reaching) {
            if (!followed.add(write)) continue;
            Instruction i = flow.layout.instructions.get(write);
            boolean passed;
            if (SAVE_OBJECT_MOVES.contains(i.getOpcode())) {
                int from = ((TwoRegisterInstruction) i).getRegisterB();
                passed = featureSaveComposer(flow, self, composerType, from, flow.reaching(write, from), followed);
            } else if (i.getOpcode() == Opcode.CHECK_CAST && reference(i).equals(composerType)) {
                passed = featureSaveComposer(flow, self, composerType, register, flow.reaching(write, register), followed);
            } else passed = false;
            if (!passed) return false;
        }
        return true;
    }

    /** The static call whose answer is the one write in [reaching], by index. */
    static int featureSaveProducer(List<Instruction> body, Set<Integer> reaching, String what) {
        int write = reaching.size() == 1 ? reaching.iterator().next() : -1;
        requireFeature(write > 0 && body.get(write).getOpcode() == Opcode.MOVE_RESULT_OBJECT && isStaticInvoke(body.get(write - 1).getOpcode()),
                what + " isn't the answer of one static call");
        return write - 1;
    }

    /** The one literal [register] holds at [at] on every path there. */
    static int featureSaveLiteral(FeatureFlow flow, int at, int register, String what) {
        Set<Integer> reaching = flow.reaching(at, register);
        Set<Integer> values = new HashSet<>();
        boolean other = reaching.isEmpty() || reaching.contains(-1);
        for (int write : reaching) {
            if (write < 0) continue;
            Integer value = featureSaveConstant(flow.layout.instructions.get(write));
            if (value == null) other = true; else values.add(value);
        }
        requireFeature(!other && values.size() == 1, "Copy link's " + what + " isn't one literal");
        return values.iterator().next();
    }

    /** The narrow literal a const of one register loads, or null for anything else. */
    static Integer featureSaveConstant(Instruction i) {
        switch (i.getOpcode()) {
            case CONST_4: case CONST_16: case CONST: case CONST_HIGH16: return ((NarrowLiteralInstruction) i).getNarrowLiteral();
            default: return null;
        }
    }

    /** Whether [m] is a click call on [modifier]: (modifier, role, Object, [String,] boolean), answering the modifier. */
    static boolean featureSaveIsClick(MethodReference m, String modifier) {
        List<String> params = featureParams(m);
        return m.getReturnType().equals(modifier) && params.size() >= 4 && params.size() <= 5 && params.get(0).equals(modifier)
                && params.get(2).equals(FEATURE_OBJECT) && params.get(params.size() - 1).equals("Z")
                && (params.size() == 4 || params.get(3).equals("Ljava/lang/String;"));
    }

    /**
     * The call Copy link's click closes the menu with: in [click]'s invoke(), the case [which] that
     * the int field [intField] picks, by comparison with literals or a switch, casts the Object field
     * [objectField] to the controller and makes one no-argument call on it right before a goto.
     */
    static MethodReference featureSaveClickCase(ClassDef click, String intField, String objectField, int which) {
        List<Method> invokes = new ArrayList<>();
        for (Method m : click.getMethods()) if (m.getName().equals("invoke") && m.getParameterTypes().isEmpty()
                && m.getReturnType().equals(FEATURE_OBJECT) && m.getImplementation() != null) invokes.add(m);
        requireFeature(invokes.size() == 1, "Copy link's click " + click.getType() + " has " + invokes.size() + " invoke() methods, not one");
        Layout layout = new Layout(invokes.get(0).getImplementation());
        List<Instruction> code = layout.instructions;
        int readAt = -1;
        for (int n = 0; n < code.size() && readAt < 0; n++) if (code.get(n).getOpcode() == Opcode.IGET
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getDefiningClass().equals(click.getType())
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getName().equals(intField)) readAt = n;
        requireFeature(readAt >= 0, "Copy link's click never reads its case");
        int selector = registerA(code.get(readAt));
        Map<Integer, Integer> literals = new HashMap<>(), cases = new LinkedHashMap<>();
        dispatch:
        for (int at = readAt + 1; at < code.size(); at++) {
            Instruction i = code.get(at);
            Opcode op = i.getOpcode();
            if (op == Opcode.IF_EQZ && registerA(i) == selector) {
                cases.putIfAbsent(0, featureSaveIndex(layout, layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset()));
            } else if (op == Opcode.IF_EQ && (registerA(i) == selector || ((TwoRegisterInstruction) i).getRegisterB() == selector)) {
                Integer value = literals.get(registerA(i) == selector ? ((TwoRegisterInstruction) i).getRegisterB() : registerA(i));
                if (value == null) break;
                cases.putIfAbsent(value, featureSaveIndex(layout, layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset()));
            } else if ((op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) && registerA(i) == selector) {
                Instruction payload = code.get(featureSaveIndex(layout, layout.addresses.get(at) + ((OffsetInstruction) i).getCodeOffset()));
                for (SwitchElement e : ((SwitchPayload) payload).getSwitchElements())
                    cases.putIfAbsent(e.getKey(), featureSaveIndex(layout, layout.addresses.get(at) + e.getOffset()));
                break;
            } else if (i instanceof OffsetInstruction || SAVE_EXITS.contains(op) || featureWrites(i, selector)) {
                break;
            } else if (op.setsRegister()) {
                if (!(i instanceof OneRegisterInstruction)) break dispatch;
                literals.remove(registerA(i));
                Integer value = featureSaveConstant(i);
                if (value != null) literals.put(registerA(i), value);
            }
        }
        Integer start = cases.get(which);
        requireFeature(start != null, "Copy link's click has no case " + which);
        int end = code.size();
        for (int other : cases.values()) if (other > start && other < end) end = other;
        int loadAt = -1;
        for (int n = start; n < end && loadAt < 0; n++) if (code.get(n).getOpcode() == Opcode.IGET_OBJECT
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getDefiningClass().equals(click.getType())
                && ((FieldReference) ((ReferenceInstruction) code.get(n)).getReference()).getName().equals(objectField)) loadAt = n;
        requireFeature(loadAt >= 0 && loadAt + 1 < code.size() && code.get(loadAt + 1).getOpcode() == Opcode.CHECK_CAST
                && registerA(code.get(loadAt + 1)) == registerA(code.get(loadAt)), "Copy link's click doesn't cast its object to a controller");
        String controller = reference(code.get(loadAt + 1));
        Map<String, MethodReference> dismisses = new LinkedHashMap<>();
        for (int n = start; n < end; n++) {
            Opcode op = code.get(n).getOpcode();
            if (op != Opcode.INVOKE_VIRTUAL && op != Opcode.INVOKE_VIRTUAL_RANGE || n + 1 >= code.size()) continue;
            Opcode next = code.get(n + 1).getOpcode();
            MethodReference call = callee(code.get(n));
            if (call.getDefiningClass().equals(controller) && call.getParameterTypes().isEmpty() && call.getReturnType().equals("V")
                    && (next == Opcode.GOTO || next == Opcode.GOTO_16 || next == Opcode.GOTO_32)) dismisses.putIfAbsent(featureSig(call), call);
        }
        return featureOne(new ArrayList<>(dismisses.values()),
                "the call Copy link's click closes the menu with, a no-argument call on " + controller + " before a goto,");
    }

    /** The menu's one instance field of [type]. */
    static FieldReference featureSaveField(ClassDef menu, String type, String what) {
        List<Field> fields = new ArrayList<>();
        for (Field f : menu.getFields()) if (!AccessFlags.STATIC.isSet(f.getAccessFlags()) && f.getType().equals(type)) fields.add(f);
        return featureOne(fields, "the post menu's " + what + ", its field of type " + type + ",");
    }

    /** Refuses unless [method] is declared public on a public class, since the extension calls it from outside. */
    static void featureSavePublic(Map<String, List<ClassDef>> classes, MethodReference method) {
        List<ClassDef> owners = classes.getOrDefault(method.getDefiningClass(), List.of());
        List<Method> declared = new ArrayList<>();
        if (!owners.isEmpty()) for (Method m : owners.get(0).getMethods()) if (featureSig(m).equals(featureSig(method))) declared.add(m);
        requireFeature(declared.size() == 1 && AccessFlags.PUBLIC.isSet(owners.get(0).getAccessFlags()) && AccessFlags.PUBLIC.isSet(declared.get(0).getAccessFlags()),
                featureSig(method) + " isn't public");
    }

    /** The same for [field]. */
    static void featureSavePublic(Map<String, List<ClassDef>> classes, FieldReference field) {
        List<ClassDef> owners = classes.getOrDefault(field.getDefiningClass(), List.of());
        List<Field> declared = new ArrayList<>();
        if (!owners.isEmpty()) for (Field f : owners.get(0).getFields()) if (f.toString().equals(field.toString())) declared.add(f);
        requireFeature(declared.size() == 1 && AccessFlags.PUBLIC.isSet(owners.get(0).getAccessFlags()) && AccessFlags.PUBLIC.isSet(declared.get(0).getAccessFlags()),
                field + " isn't public");
    }

    /** [type], which the bridges call through invoke-interface, so it has to be an interface. */
    static ClassDef featureSaveInterface(Map<String, List<ClassDef>> classes, String type) {
        ClassDef found = featureSaveClass(classes, type);
        requireFeature(AccessFlags.INTERFACE.isSet(found.getAccessFlags()), type + " is no longer an interface");
        return found;
    }

    /** The getter for [field] through the interface [type], by the name [pando], the tree-backed class implementing it, gives it. */
    static String featureSaveThrough(Map<String, List<ClassDef>> classes, String type, String pando, String field, String returns) {
        Method getter = featurePandoGetter(classes, pando, field, returns);
        requireFeature(featureDeclares(featureSaveInterface(classes, type), getter.getName(), returns),
                type + " doesn't declare " + getter.getName() + ", the getter for " + field);
        return type + "->" + getter.getName() + "()" + returns;
    }

    /**
     * What each InstagramMedia bridge reads or calls, found as the Save patch finds it: the post's
     * and the user's fields by name through their tree models' data, a version's and a picture's
     * through the interfaces their Pando classes name, and an address and size by kept name on
     * ImageUrl.
     */
    static List<SaveBridge> featureSaveBridges(Map<String, List<ClassDef>> classes) {
        TreeModel post = featurePost(), user = featureUser();
        java.util.function.BiFunction<String, String, List<String>> media = (field, type) -> post.reads(featureModelField(post, field, type));
        java.util.function.BiFunction<String, String, String> kept = (name, returns) -> {
            requireFeature(featureDeclares(featureSaveInterface(classes, IMAGE_URL), name, returns), IMAGE_URL + " has no " + name + "()" + returns);
            return IMAGE_URL + "->" + name + "()" + returns;
        };
        List<SaveBridge> bridges = new ArrayList<>(featureLinkedPostBridges(classes));
        // A saved video's text file: the post's text and caption, read the way Filter comments reads them.
        PostTextRead text = featurePostTextRead(classes);
        CaptionTextRead caption = featureCaptionTextRead(classes);
        bridges.addAll(List.of(
                new SaveBridge("postText", post.type(), null, null, post.reads(text.field())),
                new SaveBridge("textBody", TEXT_WITH_ENTITIES, Opcode.INVOKE_INTERFACE, featureSig(text.body())),
                new SaveBridge("postCaption", post.type(), null, null, post.reads(caption.field())),
                new SaveBridge("captionText", caption.field().getType(), Opcode.INVOKE_INTERFACE, caption.getter())));
        bridges.addAll(List.of(
                new SaveBridge("videoVersions", post.type(), null, null, media.apply("video_versions", "Ljava/util/List;")),
                new SaveBridge("dashManifest", post.type(), null, null, media.apply("video_dash_manifest", "Ljava/lang/String;")),
                new SaveBridge("mediaId", post.type(), null, null, featureMediaIdReads(classes)),
                new SaveBridge("owner", post.type(), null, null, media.apply("user", user.type())),
                new SaveBridge("storedLikeCount", post.type(), null, null, media.apply("like_count", "Ljava/lang/Integer;")),
                new SaveBridge("likeCountsDisabled", post.type(), null, null, media.apply("like_and_view_counts_disabled", "Ljava/lang/Boolean;")),
                new SaveBridge("shareCountDisabled", post.type(), null, null, media.apply("share_count_disabled", "Ljava/lang/Boolean;")),
                new SaveBridge("takenAt", post.type(), null, null, media.apply("taken_at", "Ljava/lang/Long;")),
                new SaveBridge("carouselMedia", post.type(), null, null, media.apply("carousel_media", "Ljava/util/List;")),
                new SaveBridge("username", user.type(), null, null, user.reads(featureModelField(user, "username", "Ljava/lang/String;"))),
                new SaveBridge("versionUrl", VIDEO_VERSION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, VIDEO_VERSION, PANDO_VIDEO_VERSION, "url", "Ljava/lang/String;")),
                new SaveBridge("versionWidth", VIDEO_VERSION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, VIDEO_VERSION, PANDO_VIDEO_VERSION, "width", "Ljava/lang/Integer;")),
                new SaveBridge("versionHeight", VIDEO_VERSION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, VIDEO_VERSION, PANDO_VIDEO_VERSION, "height", "Ljava/lang/Integer;")),
                new SaveBridge("giphyInfo", post.type(), null, null, media.apply("giphy_media_info", GIPHY_INFO)),
                new SaveBridge("giphyImages", GIPHY_INFO, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, GIPHY_INFO, PANDO_GIPHY_INFO, "images", GIPHY_IMAGES)),
                new SaveBridge("proxiedGiphyImages", GIPHY_INFO, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, GIPHY_INFO, PANDO_GIPHY_INFO, "first_party_cdn_proxied_images", GIPHY_IMAGES)),
                new SaveBridge("giphyFixedHeight", GIPHY_IMAGES, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, GIPHY_IMAGES, PANDO_GIPHY_IMAGES, "fixed_height", GIPHY_RENDITION)),
                new SaveBridge("giphyUrl", GIPHY_RENDITION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, GIPHY_RENDITION, PANDO_GIPHY_RENDITION, "url", "Ljava/lang/String;")),
                new SaveBridge("giphyWebp", GIPHY_RENDITION, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, GIPHY_RENDITION, PANDO_GIPHY_RENDITION, "webp", "Ljava/lang/String;")),
                new SaveBridge("imageVersions", post.type(), null, null, media.apply("image_versions2", IMAGE_INFO)),
                new SaveBridge("imageCandidates", IMAGE_INFO, Opcode.INVOKE_INTERFACE, featureSaveThrough(classes, IMAGE_INFO, PANDO_IMAGE_INFO, "candidates", "Ljava/util/List;")),
                new SaveBridge("candidateUrl", IMAGE_URL, Opcode.INVOKE_INTERFACE, kept.apply("getUrl", "Ljava/lang/String;")),
                new SaveBridge("candidateWidth", IMAGE_URL, Opcode.INVOKE_INTERFACE, kept.apply("getWidth", "I")),
                new SaveBridge("candidateHeight", IMAGE_URL, Opcode.INVOKE_INTERFACE, kept.apply("getHeight", "I"))));
        return bridges;
    }

    /**
     * The reads that answer a post's id, as the Save patch finds them: its model's own hashCode()
     * reads the model's data, then a String field of the data, and hashes the String. 456 kept a
     * getId() making them; 457 copies them into every caller and drops it. Both fields and their
     * classes have to be public, since the bridge reads them from another package.
     */
    static List<String> featureMediaIdReads(Map<String, List<ClassDef>> classes) {
        TreeModel post = featurePost();
        List<Method> hashes = new ArrayList<>();
        for (Method m : featureSaveClass(classes, post.type()).getMethods()) if (m.getName().equals("hashCode")
                && m.getParameterTypes().isEmpty() && m.getReturnType().equals("I")) hashes.add(m);
        List<Instruction> body = hashes.size() == 1 ? instructions(hashes.get(0)) : List.of();
        boolean hashed = body.size() >= 3 && body.get(0).getOpcode() == Opcode.IGET_OBJECT && body.get(1).getOpcode() == Opcode.IGET_OBJECT
                && body.get(2).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(body.get(2)).equals("Ljava/lang/String;->hashCode()I")
                && ((TwoRegisterInstruction) body.get(0)).getRegisterA() == ((TwoRegisterInstruction) body.get(1)).getRegisterB()
                && Arrays.equals(invokeRegisters(body.get(2)), new int[]{registerA(body.get(1))});
        FieldReference data = hashed ? (FieldReference) ((ReferenceInstruction) body.get(0)).getReference() : null;
        FieldReference id = hashed ? (FieldReference) ((ReferenceInstruction) body.get(1)).getReference() : null;
        requireFeature(hashed && data.toString().equals(post.data().toString()) && id.getDefiningClass().equals(data.getType())
                && id.getType().equals("Ljava/lang/String;"), post.type() + "'s hashCode() no longer hashes a String it reads off its data");
        for (FieldReference field : List.of(data, id)) {
            ClassDef holder = featureSaveClass(classes, field.getDefiningClass());
            boolean open = AccessFlags.PUBLIC.isSet(holder.getAccessFlags()) && java.util.stream.StreamSupport.stream(holder.getFields().spliterator(), false)
                    .anyMatch(f -> f.getName().equals(field.getName()) && f.getType().equals(field.getType())
                            && AccessFlags.PUBLIC.isSet(f.getAccessFlags()) && !AccessFlags.STATIC.isSet(f.getAccessFlags()));
            requireFeature(open, post.type() + "'s id, " + data + " then " + id + ", isn't public");
        }
        return List.of(data.toString(), id.toString());
    }

    static final List<String> LINKED_POST_KEYS = List.of("linked_inline_media", "share_info", "quoted_attachment_post", "reposted_post", "quoted_post");

    /**
     * What reads a post with no media of its own through to the post it shows, found as the Save
     * patch finds it: the text post info as the field of the post's data the post answers
     * "text_post_app_info" with, and the rest by the one method writing all their keys, the fields
     * it reads for them and the interface getters answering those fields.
     */
    static List<SaveBridge> featureLinkedPostBridges(Map<String, List<ClassDef>> classes) {
        List<Method> writers = new ArrayList<>();
        for (List<ClassDef> found : classes.values()) for (ClassDef def : found) for (Method m : def.getMethods()) {
            List<Instruction> body = instructions(m);
            if (LINKED_POST_KEYS.stream().allMatch(key -> body.stream().filter(i -> featureIsString(i, key)).count() == 1)) writers.add(m);
        }
        requireFeature(writers.size() == 1, "expected one method writing " + LINKED_POST_KEYS + ", found " + writers.size());
        Method writer = writers.get(0);
        TreeModel model = featurePost();
        FieldReference infoField = featureModelField(model, "text_post_app_info", null);
        String info = featureSaveInterface(classes, infoField.getType()).getType();
        Method share = featureLinkedGetter(classes, writer, "share_info", info);
        java.util.function.BiFunction<String, String, SaveBridge> post = (name, key) -> {
            String owner = key.equals("linked_inline_media") ? info : share.getReturnType();
            Method getter = featureLinkedGetter(classes, writer, key, owner);
            requireFeature(getter.getReturnType().equals(model.type()), "the getter for " + key + " answers " + getter.getReturnType() + ", not " + model.type());
            return new SaveBridge(name, owner, Opcode.INVOKE_INTERFACE, owner + "->" + getter.getName() + "()" + model.type());
        };
        List<Instruction> code = instructions(writer);
        java.util.function.BiFunction<String, String, SaveBridge> count = (name, key) -> new SaveBridge(name, info,
                Opcode.INVOKE_INTERFACE, featureCountGetter(classes, writer, code, info, key));
        return List.of(
                new SaveBridge("textPostInfo", model.type(), null, null, model.reads(infoField)),
                count.apply("storedForwardCount", "reshare_count"),
                count.apply("storedRepostCount", "repost_count"),
                count.apply("storedQuoteCount", "quote_count"),
                post.apply("linkedInlineMedia", "linked_inline_media"),
                new SaveBridge("shareInfo", info, Opcode.INVOKE_INTERFACE, info + "->" + share.getName() + "()" + share.getReturnType()),
                post.apply("quotedAttachmentPost", "quoted_attachment_post"),
                post.apply("repostedPost", "reposted_post"),
                post.apply("quotedPost", "quoted_post"));
    }

    /**
     * The getter [owner] declares for [key]: on 457 the interface getter [writer] calls and tests
     * just before naming it, which has to be [owner]'s; before, the field it loads and tests there,
     * read back through that field's class.
     */
    static Method featureLinkedGetter(Map<String, List<ClassDef>> classes, Method writer, String key, String owner) {
        List<Instruction> code = instructions(writer);
        int named = 0;
        while (named < code.size() && !featureIsString(code.get(named), key)) named++;
        if (named >= 3 && named < code.size() && code.get(named - 3).getOpcode() == Opcode.INVOKE_INTERFACE
                && code.get(named - 2).getOpcode() == Opcode.MOVE_RESULT_OBJECT && code.get(named - 1).getOpcode() == Opcode.IF_EQZ
                && registerA(code.get(named - 2)) == registerA(code.get(named - 1))
                && ((ReferenceInstruction) code.get(named - 3)).getReference() instanceof MethodReference called
                && called.getParameterTypes().isEmpty() && called.getReturnType().startsWith("L")) {
            requireFeature(called.getDefiningClass().equals(owner), "the getter for " + key + " is on " + called.getDefiningClass() + ", not " + owner);
            List<Method> declared = new ArrayList<>();
            for (Method m : featureSaveInterface(classes, owner).getMethods()) if (m.getName().equals(called.getName())
                    && m.getParameterTypes().isEmpty() && m.getReturnType().equals(called.getReturnType())) declared.add(m);
            return featureOne(declared, owner + "'s " + called.getName() + "(), the getter for " + key);
        }
        requireFeature(named >= 2 && named < code.size() && code.get(named - 2).getOpcode() == Opcode.IGET_OBJECT && code.get(named - 1).getOpcode() == Opcode.IF_EQZ,
                featureSig(writer) + " doesn't read a field and test it just before writing " + key);
        FieldReference field = (FieldReference) ((ReferenceInstruction) code.get(named - 2)).getReference();
        List<Method> getters = new ArrayList<>();
        for (Method m : featureSaveClass(classes, field.getDefiningClass()).getMethods()) {
            List<Instruction> body = instructions(m);
            if (m.getParameterTypes().isEmpty() && body.size() == 2 && body.get(0).getOpcode() == Opcode.IGET_OBJECT && body.get(1).getOpcode() == Opcode.RETURN_OBJECT
                    && ((FieldReference) ((ReferenceInstruction) body.get(0)).getReference()).getName().equals(field.getName())) getters.add(m);
        }
        requireFeature(getters.size() == 1, "expected one getter on " + field.getDefiningClass() + " for " + key + ", found " + getters.size());
        Method getter = getters.get(0);
        requireFeature(featureDeclares(featureSaveInterface(classes, owner), getter.getName(), getter.getReturnType()),
                owner + " doesn't declare " + getter.getName() + ", the getter for " + key);
        return getter;
    }

    /** The extension's stub for the bridge [name], whatever it answers. */
    static List<String> featureSaveBridgeStubs(Map<String, List<Method>> patched, String name) {
        String prefix = INSTAGRAM_MEDIA + "->" + name + "(Ljava/lang/Object;)";
        return patched.keySet().stream().filter(s -> s.startsWith(prefix)).sorted().toList();
    }

    /** All the static stubs, excluding the Java readers that combine the underlying model reads. */
    static List<String> featureSaveBridgeSigs(Map<String, List<Method>> patched) {
        return patched.entrySet().stream().filter(e -> e.getKey().startsWith(INSTAGRAM_MEDIA + "->")
                && !e.getKey().equals(INSTAGRAM_MEDIA + "->likeCount(Ljava/lang/Object;)J")
                && !e.getKey().equals(INSTAGRAM_MEDIA + "->forwardCount(Ljava/lang/Object;)J")
                && !e.getKey().equals(INSTAGRAM_MEDIA + "->repostCount(Ljava/lang/Object;)J")
                && !e.getKey().equals(INSTAGRAM_MEDIA + "->replyGifUrl(Ljava/lang/Object;)Ljava/lang/String;")
                && e.getValue().stream().anyMatch(m -> AccessFlags.STATIC.isSet(m.getAccessFlags()) && !m.getName().startsWith("<")))
                .map(Map.Entry::getKey).sorted().toList();
    }

    /**
     * One bridge as the Save patch writes it, in front of the stub's own return: the argument cast
     * to the model, the getter called on it, and its answer returned, an int's as an int. A post's
     * or user's field is read instead, since 458, as the model's data and then the field off it,
     * both into the argument's register. Answers the stub's signature.
     */
    static String featureSaveBridge(Map<String, List<Method>> patched, SaveBridge bridge) {
        String signature = featureOne(featureSaveBridgeStubs(patched, bridge.name()), INSTAGRAM_MEDIA + "->" + bridge.name() + "(Object)");
        Method stub = featureMethod(patched, signature);
        List<Instruction> body = instructions(stub);
        requireFeature(!featureSaveIsShipped(stub), signature + " is still the empty stub it ships as, so the Save patch didn't write it");
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty() && body.size() >= 4, signature + " isn't a static bridge with an unprotected body");
        int p = stub.getImplementation().getRegisterCount() - 1;
        requireFeature(body.get(0).getOpcode() == Opcode.CHECK_CAST && registerA(body.get(0)) == p && reference(body.get(0)).equals(bridge.receiver()),
                signature + " casts its argument to " + reference(body.get(0)) + ", not " + bridge.receiver());
        if (!bridge.reads().isEmpty() && (bridge.getter() == null || body.get(1).getOpcode() == Opcode.IGET_OBJECT)) {
            int end = bridge.reads().size() + 1;
            requireFeature(body.size() > end, signature + " is too short to read " + bridge.reads());
            for (int k = 1; k < end; k++) {
                Instruction read = body.get(k);
                requireFeature(read.getOpcode() == Opcode.IGET_OBJECT && ((TwoRegisterInstruction) read).getRegisterA() == p
                        && ((TwoRegisterInstruction) read).getRegisterB() == p && reference(read).equals(bridge.reads().get(k - 1)),
                        signature + " reads " + read.getOpcode().name + " " + reference(read) + " at " + k + ", not " + bridge.reads().get(k - 1) + " into its argument");
            }
            requireFeature(body.get(end).getOpcode() == Opcode.RETURN_OBJECT && registerA(body.get(end)) == p,
                    signature + " doesn't return what " + bridge.reads() + " read");
            return signature;
        }
        requireFeature(bridge.getter() != null, signature + " doesn't read " + bridge.reads() + " into its argument");
        boolean primitive = bridge.getter().endsWith(")I");
        Instruction call = body.get(1);
        requireFeature(call.getOpcode() == bridge.call() && Arrays.equals(invokeRegisters(call), new int[]{p}) && reference(call).equals(bridge.getter()),
                signature + " calls " + call.getOpcode().name + " " + reference(call) + ", not " + bridge.call().name + " " + bridge.getter());
        requireFeature(body.get(2).getOpcode() == (primitive ? Opcode.MOVE_RESULT : Opcode.MOVE_RESULT_OBJECT) && registerA(body.get(2)) == p
                && body.get(3).getOpcode() == (primitive ? Opcode.RETURN : Opcode.RETURN_OBJECT) && registerA(body.get(3)) == p,
                signature + " doesn't return what " + bridge.getter() + " answers");
        return signature;
    }

    /**
     * showRow as the Save patch writes it: straight-line copies, casts, the base modifier's static
     * read and literals into the role, click, style and icon calls Copy link's row is built with,
     * then Threads' row, then return-void. Each of the row's arguments is read back to what it holds:
     * the composer cast to the row's composer type, the click modifier on the base, Copy link's role
     * and the extension's click, the style and the icon built from that composer, the icon with the
     * extension's drawable and Copy link's literals, and the extension's label.
     */
    static void featureSaveShowRow(Method stub, SaveMediaSites sites) {
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty(), SAVE_SHOW_ROW + " isn't a static method with an unprotected body");
        List<Instruction> body = instructions(stub);
        // The arguments sit at the top of the frame: the composer, the click, the label and the icon.
        int first = stub.getImplementation().getRegisterCount() - 4;
        Map<Integer, String> held = new HashMap<>();
        for (int p = 0; p < 4; p++) held.put(first + p, "p" + p);
        List<String> labels = List.of("role", "click", "style", "icon", "row");
        List<String> calls = new ArrayList<>();
        List<List<String>> passed = new ArrayList<>();
        for (int k = 0; k < body.size(); k++) {
            Instruction i = body.get(k);
            switch (i.getOpcode()) {
                case MOVE: case MOVE_FROM16: case MOVE_16: case MOVE_OBJECT: case MOVE_OBJECT_FROM16: case MOVE_OBJECT_16:
                    held.put(registerA(i), held.get(((TwoRegisterInstruction) i).getRegisterB()));
                    break;
                case CHECK_CAST:
                    held.put(registerA(i), held.get(registerA(i)) + " as " + reference(i));
                    break;
                case SGET_OBJECT:
                    held.put(registerA(i), reference(i));
                    break;
                case CONST_4: case CONST_16: case CONST: case CONST_HIGH16:
                    held.put(registerA(i), String.valueOf(featureSaveConstant(i)));
                    break;
                case INVOKE_STATIC: case INVOKE_STATIC_RANGE:
                    List<String> arguments = new ArrayList<>();
                    for (int register : invokeRegisters(i)) arguments.add(held.get(register));
                    calls.add(reference(i));
                    passed.add(arguments);
                    break;
                case MOVE_RESULT_OBJECT:
                    requireFeature(k > 0 && isStaticInvoke(body.get(k - 1).getOpcode()), SAVE_SHOW_ROW + " takes an answer at instruction " + k + " that no call gave");
                    int call = calls.size() - 1;
                    held.put(registerA(i), (call < labels.size() ? labels.get(call) : calls.get(call)) + "(" + String.join(", ", passed.get(call)) + ")");
                    break;
                case RETURN_VOID:
                    requireFeature(k == body.size() - 1, SAVE_SHOW_ROW + " returns before its last instruction");
                    break;
                default:
                    throw new IllegalArgumentException(SAVE_SHOW_ROW + " runs " + i.getOpcode().name + ", which the Save patch doesn't write");
            }
        }
        requireFeature(!body.isEmpty() && body.get(body.size() - 1).getOpcode() == Opcode.RETURN_VOID, SAVE_SHOW_ROW + " doesn't end in return-void");
        List<String> expectedCalls = List.of(featureSig(sites.role()), featureSig(sites.clickModifier()), featureSig(sites.style()),
                featureSig(sites.icon()), featureSig(sites.row()));
        requireFeature(calls.equals(expectedCalls), SAVE_SHOW_ROW + " calls " + calls + ", not " + expectedCalls);
        String composer = "p0 as " + sites.composerType();
        List<String> click = new ArrayList<>(List.of(sites.base().toString(), "role(" + sites.roleArgument() + ")", "p1"));
        if (sites.clickModifier().getParameterTypes().size() == 5) click.add("0");
        click.add(String.valueOf(sites.enabled()));
        List<String> icon = new ArrayList<>(List.of(composer, "p3"));
        for (int literal : sites.iconArguments()) icon.add(String.valueOf(literal));
        List<String> expected = List.of(composer, "click(" + String.join(", ", click) + ")", "style(" + composer + ")",
                "icon(" + String.join(", ", icon) + ")", "p2");
        List<String> roles = List.of("composer", "modifier", "style", "icon", "label");
        List<String> row = passed.get(4);
        for (int n = 0; n < roles.size(); n++) requireFeature(expected.get(n).equals(row.get(n)),
                SAVE_SHOW_ROW + " passes Copy link's row " + row.get(n) + " as its " + roles.get(n) + ", not " + expected.get(n));
    }

    /** media or activity as the Save patch writes it: the argument cast to the post menu, [field] read off it, and returned. */
    static void featureSaveReader(Method stub, String menu, FieldReference field, String what) {
        String signature = featureSig(stub);
        List<Instruction> body = instructions(stub);
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty() && body.size() == 3, signature + " isn't the Save patch's three-instruction reader");
        int p = stub.getImplementation().getRegisterCount() - 1;
        requireFeature(body.get(0).getOpcode() == Opcode.CHECK_CAST && registerA(body.get(0)) == p && reference(body.get(0)).equals(menu),
                signature + " casts its argument to " + reference(body.get(0)) + ", not the post menu, " + menu);
        requireFeature(body.get(1).getOpcode() == Opcode.IGET_OBJECT && registerA(body.get(1)) == p && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == p
                && reference(body.get(1)).equals(field.toString()), signature + " reads " + reference(body.get(1)) + ", not " + what + ", " + field);
        requireFeature(body.get(2).getOpcode() == Opcode.RETURN_OBJECT && registerA(body.get(2)) == p, signature + " doesn't return the field it reads");
    }

    /** dismiss as the Save patch writes it: the argument cast to the post menu, its controller read off it, and closed with Copy link's call. */
    static void featureSaveDismiss(Method stub, SaveMediaSites sites) {
        List<Instruction> body = instructions(stub);
        String menu = sites.menu().getDefiningClass();
        requireFeature(AccessFlags.STATIC.isSet(stub.getAccessFlags()) && stub.getImplementation() != null
                && stub.getImplementation().getTryBlocks().isEmpty() && body.size() == 4, SAVE_DISMISS + " isn't the Save patch's four-instruction close");
        int p = stub.getImplementation().getRegisterCount() - 1;
        requireFeature(body.get(0).getOpcode() == Opcode.CHECK_CAST && registerA(body.get(0)) == p && reference(body.get(0)).equals(menu),
                SAVE_DISMISS + " casts its argument to " + reference(body.get(0)) + ", not the post menu, " + menu);
        requireFeature(body.get(1).getOpcode() == Opcode.IGET_OBJECT && registerA(body.get(1)) == p && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == p
                && reference(body.get(1)).equals(sites.controller().toString()),
                SAVE_DISMISS + " reads " + reference(body.get(1)) + ", not the menu's controller, " + sites.controller());
        requireFeature(body.get(2).getOpcode() == Opcode.INVOKE_VIRTUAL && Arrays.equals(invokeRegisters(body.get(2)), new int[]{p})
                && reference(body.get(2)).equals(featureSig(sites.dismiss())),
                SAVE_DISMISS + " calls " + reference(body.get(2)) + ", not Copy link's close, " + featureSig(sites.dismiss()));
        requireFeature(body.get(3).getOpcode() == Opcode.RETURN_VOID, SAVE_DISMISS + " doesn't return right after closing the menu");
    }

    /** Whether [stub] is still the empty stub it ships as: return-void, or a zero returned. */
    static boolean featureSaveIsShipped(Method stub) {
        if (stub.getImplementation() == null) return false;
        List<Instruction> body = instructions(stub);
        return stub.getReturnType().equals("V")
                ? body.size() == 1 && body.get(0).getOpcode() == Opcode.RETURN_VOID
                : body.size() == 2 && java.util.Objects.equals(featureSaveConstant(body.get(0)), 0) && body.get(0).getOpcode() == Opcode.CONST_4
                        && body.get(1).getOpcode() == (kindOf(stub.getReturnType()) == 'L' ? Opcode.RETURN_OBJECT : Opcode.RETURN)
                        && registerA(body.get(0)) == registerA(body.get(1));
    }

    /** [signature], when the extension has it, still the empty stub it ships as. */
    static void featureSaveShipped(Map<String, List<Method>> patched, String signature) {
        if (!patched.containsKey(signature)) return;
        requireFeature(featureSaveIsShipped(featureMethod(patched, signature)), "omitted Save wrote " + signature);
    }

    /**
     * Left out, Save photos and videos makes no call to add, leaves the post menu lambdas that check
     * for Copy link as Threads wrote them, and leaves showRow, media, activity, dismiss and every
     * InstagramMedia bridge, when the extension has them, the empty stubs they ship as.
     */
    static void featureOmittedSaveMedia(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, ADD_SAVE_ROW, Map.of());
        String copyLink = featureSaveCopyLink(clean);
        featurePreserveTargets(clean, patched, m -> !m.getDefiningClass().startsWith(OWN) && m.getImplementation() != null
                && holdsNote(m, MENU_NOTE) && !featureSaveChecks(m, copyLink).isEmpty());
        for (String stub : List.of(SAVE_SHOW_ROW, SAVE_MEDIA_OF, SAVE_ACTIVITY_OF, SAVE_DISMISS)) featureSaveShipped(patched, stub);
        for (String stub : featureSaveBridgeSigs(patched)) featureSaveShipped(patched, stub);
    }
}
