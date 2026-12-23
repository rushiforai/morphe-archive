package dexdiff;

import com.android.tools.smali.dexlib2.AccessFlags;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.ClassDef;
import com.android.tools.smali.dexlib2.iface.Field;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static dexdiff.Flow.*;
import static dexdiff.Names.*;
import static dexdiff.Prints.*;
import static dexdiff.Registers.*;
import static dexdiff.Structure.*;
import static dexdiff.Support.*;

/** Analytics, signer trust, the share tiles and the analytics alarm. */
final class Trust {
    static void featureAnalytics(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        int mask = featureConstant(patched, "analyticsAddressMask", "I");
        requireFeature((mask & 7) != 0 && (mask & ~15) == 0, "analytics has no valid recorded address coverage");
        Map<Method, Map<Integer, Integer>> wraps = new LinkedHashMap<>();
        if ((mask & 1) != 0) {
            Method pigeon = featureTarget(clean, m -> AccessFlags.STATIC.isSet(m.getAccessFlags())
                    && m.getReturnType().equals("Ljava/lang/String;") && m.getParameterTypes().equals(List.of("Ljava/lang/String;", "Z"))
                    && holds(m, "/pigeon_nest", "/logging_client_events"), "PIGEON");
            Map<Integer, Integer> returns = new TreeMap<>();
            List<Instruction> body = instructions(pigeon);
            for (int k = 0; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.RETURN_OBJECT)
                returns.put(k, ((OneRegisterInstruction) body.get(k)).getRegisterA());
            requireFeature(!returns.isEmpty(), "PIGEON has no address returns");
            wraps.put(pigeon, returns);
        }
        // A literal answer's hook goes in without labels: a branch onto its return carries some other
        // answer (454's notifications provider jumps there with its database) and must skip the hook.
        Map<Method, Map<Integer, FeatureBlock>> literals = new LinkedHashMap<>();
        if ((mask & 2) != 0) {
            int sites = 0;
            for (List<Method> definitions : clean.values()) for (Method m : definitions) {
                List<Instruction> body = instructions(m);
                for (int k = 1; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.RETURN_OBJECT
                        && reference(body.get(k - 1)).equals(LOGGING_URL)
                        && (body.get(k - 1).getOpcode() == Opcode.CONST_STRING || body.get(k - 1).getOpcode() == Opcode.CONST_STRING_JUMBO)
                        && ((OneRegisterInstruction) body.get(k - 1)).getRegisterA() == ((OneRegisterInstruction) body.get(k)).getRegisterA()) {
                    int register = ((OneRegisterInstruction) body.get(k)).getRegisterA();
                    FeatureInsert hook = (now, at) -> {
                        featureCall(now, at, ENDPOINT, register, register);
                        return 2;
                    };
                    literals.computeIfAbsent(m, key -> new TreeMap<>()).put(k, hook);
                    wraps.computeIfAbsent(m, key -> new TreeMap<>());
                    sites++;
                }
            }
            requireFeature(sites > 0, "DEFAULT has no literal address answers");
        }
        if ((mask & 4) != 0) {
            Method mqtt = featureTarget(clean, m -> m.getName().equals("<init>")
                    && m.getParameterTypes().equals(List.of("Lorg/json/JSONObject;"))
                    && holds(m, "analytics_endpoint"), "MQTT");
            List<Instruction> body = instructions(mqtt);
            // The setting is what the first call on the JSON object after its key answers. Since 460 a call to
            // Redex's string pool for the default comes between the two.
            int key = -1, read = -1;
            for (int k = 0; k < body.size(); k++) {
                if (reference(body.get(k)).equals("analytics_endpoint") && key < 0) key = k;
                if (key >= 0 && reference(body.get(k)).startsWith("Lorg/json/JSONObject;->")) { read = k + 1; break; }
            }
            requireFeature(read > 0 && read + 1 < body.size() && body.get(read).getOpcode() == Opcode.MOVE_RESULT_OBJECT,
                    "MQTT never reads its analytics address");
            wraps.computeIfAbsent(mqtt, unused -> new TreeMap<>()).put(read + 1, ((OneRegisterInstruction) body.get(read)).getRegisterA());
        }
        Map<String, Integer> calls = new TreeMap<>();
        for (Map.Entry<Method, Map<Integer, Integer>> e : wraps.entrySet()) {
            Map<Integer, FeatureBlock> inserted = literals.getOrDefault(e.getKey(), Map.of());
            featureBody(e.getKey(), featureMethod(patched, featureSig(e.getKey())), 0, e.getValue(), ENDPOINT, null, inserted);
            calls.put(featureSig(e.getKey()), e.getValue().size() + inserted.size());
        }
        featureHostCalls(patched, ENDPOINT, calls);
        if ((mask & 8) != 0) featureNativeUploads(clean, patched);
        else featureOmittedNativeUploads(clean, patched);
    }

    /**
     * Where a build decides who sends the native event queue's reports: the calls that tell native
     * code to, and the branches on the flag that gives the queue the app's own uploader.
     */
    record NativeUploadSites(Map<Method, List<Integer>> switches, Map<Method, List<Integer>> choices) {}

    static NativeUploadSites featureNativeUploadSites(Map<String, List<Method>> clean) {
        List<String> uploaders = new ArrayList<>();
        for (ClassDef bridge : CLEAN_CLASSES.getOrDefault(UPLOAD_BRIDGE, List.of()))
            for (Field f : bridge.getFields()) if (f.getName().equals("sUploader")) uploaders.add(f.getType());
        requireFeature(uploaders.size() == 1, UPLOAD_BRIDGE + " keeps " + uploaders.size() + " uploaders");
        NativeUploadSites sites = new NativeUploadSites(new LinkedHashMap<>(), new LinkedHashMap<>());
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            List<Instruction> body = instructions(m);
            List<Integer> calls = callSites(body, NATIVE_UPLOAD_SWITCH);
            if (!calls.isEmpty()) sites.switches().put(m, calls);
            for (int k = 0; k < body.size(); k++) {
                if (body.get(k).getOpcode() != Opcode.NEW_INSTANCE || !reference(body.get(k)).equals(uploaders.get(0))) continue;
                requireFeature(k >= 2 && body.get(k - 1).getOpcode() == Opcode.IF_EQZ && body.get(k - 2).getOpcode() == Opcode.IGET_BOOLEAN
                        && registerA(body.get(k - 1)) == registerA(body.get(k - 2)), featureSig(m) + " creates the app's uploader without asking a flag");
                sites.choices().computeIfAbsent(m, key -> new ArrayList<>()).add(k - 1);
            }
        }
        return sites;
    }

    /** Native code is told to send only when the extension says so, and the app's uploader goes in when it does. */
    static void featureNativeUploads(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        NativeUploadSites sites = featureNativeUploadSites(clean);
        requireFeature(!sites.switches().isEmpty() && !sites.choices().isEmpty(), "NATIVE has nothing deciding who sends the event queue");
        Map<String, Integer> asked = new TreeMap<>(), kept = new TreeMap<>();
        for (Map.Entry<Method, List<Integer>> e : sites.switches().entrySet()) {
            String sig = featureSig(e.getKey());
            Map<Integer, FeatureBlock> guards = new TreeMap<>();
            for (int call : e.getValue()) guards.put(call, (FeatureInsert) (now, at) -> {
                requireFeature(at + 4 < now.size() && isStaticInvoke(now.get(at).getOpcode()) && reference(now.get(at)).equals(NATIVE_UPLOADS)
                        && now.get(at + 1).getOpcode() == Opcode.MOVE_RESULT, sig + " doesn't ask " + NATIVE_UPLOADS + " before native code is told to send");
                requireFeature(featureBranch(now.get(at + 2), Opcode.IF_EQZ, registerA(now.get(at + 1)), featureUnits(now, at + 2, at + 4)),
                        sig + " doesn't step over the native upload on " + NATIVE_UPLOADS + "'s no");
                return 3;
            });
            featureBody(e.getKey(), featureMethod(patched, sig), 0, Map.of(), "", null, guards);
            asked.put(sig, guards.size());
        }
        for (Map.Entry<Method, List<Integer>> e : sites.choices().entrySet()) {
            Map<Integer, Integer> flags = new TreeMap<>();
            for (int branch : e.getValue()) flags.put(branch, registerA(instructions(e.getKey()).get(branch)));
            featureBody(e.getKey(), featureMethod(patched, featureSig(e.getKey())), 0, flags, APP_UPLOADER);
            kept.put(featureSig(e.getKey()), flags.size());
        }
        featureHostCalls(patched, NATIVE_UPLOADS, asked);
        featureHostCalls(patched, APP_UPLOADER, kept);
    }

    /** Left out, or not found, the queue is set up as Threads shipped it and nothing asks the extension. */
    static void featureOmittedNativeUploads(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, NATIVE_UPLOADS, Map.of());
        featureHostCalls(patched, APP_UPLOADER, Map.of());
        featurePreserveTargets(clean, patched, m -> !callSites(m, NATIVE_UPLOAD_SWITCH).isEmpty());
    }

    static void featureTrust(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        Method stock = featureTarget(clean, m -> m.getParameterTypes().isEmpty() && !AccessFlags.STATIC.isSet(m.getAccessFlags())
                && !callSites(m, "Landroid/content/pm/SigningInfo;->getApkContentsSigners()[Landroid/content/pm/Signature;").isEmpty()
                && !callSites(m, "Landroid/content/pm/SigningInfo;->getSigningCertificateHistory()[Landroid/content/pm/Signature;").isEmpty()
                && instructions(m).stream().anyMatch(i -> reference(i).equals("Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;")),
                "signature wrapper");
        Method actual = featureMethod(patched, featureSig(stock));
        List<Instruction> body = instructions(actual);
        requireFeature(body.size() >= 9 && body.get(0).getOpcode() == Opcode.MOVE_OBJECT_FROM16
                && body.get(1).getOpcode() == Opcode.IGET_OBJECT && body.get(4).getOpcode() == Opcode.IF_EQZ
                && body.get(5).getOpcode() == Opcode.NEW_INSTANCE && body.get(6).getOpcode() == Opcode.CONST_4
                && body.get(7).getOpcode() == Opcode.INVOKE_DIRECT && body.get(8).getOpcode() == Opcode.RETURN_OBJECT,
                "signature wrapper prefix is missing");
        FieldReference info = (FieldReference) ((ReferenceInstruction) body.get(1)).getReference();
        requireFeature(info.getDefiningClass().equals(stock.getDefiningClass()) && info.getType().equals("Landroid/content/pm/PackageInfo;")
                && instructions(stock).stream().anyMatch(i -> reference(i).equals(info.toString())), "signature wrapper reads the wrong PackageInfo");
        int self = actual.getImplementation().getRegisterCount() - 1;
        requireFeature(((TwoRegisterInstruction) body.get(0)).getRegisterA() == 0
                && ((TwoRegisterInstruction) body.get(0)).getRegisterB() == self
                && ((TwoRegisterInstruction) body.get(1)).getRegisterA() == 0 && ((TwoRegisterInstruction) body.get(1)).getRegisterB() == 0,
                "signature wrapper uses the wrong PackageInfo receiver");
        // The prefix writes v0 (the receiver copy, the PackageInfo, the result), v1 (the signers) and v2 (the false flag)
        // before the stock body runs. Each has to be a local, below the register `this` and the parameters start at.
        int locals = actual.getImplementation().getRegisterCount() - 1 - actual.getParameterTypes().stream().mapToInt(Registers::slots).sum();
        for (int k : new int[]{0, 1, 3, 5, 6}) {
            int written = ((OneRegisterInstruction) body.get(k)).getRegisterA();
            requireFeature(written < locals, "signature wrapper writes v" + written + ", which is " + (written == locals ? "this" : "a parameter")
                    + " and not one of the method's " + locals + (locals == 1 ? " local" : " locals"));
        }
        featureCall(body, 2, SIGNERS, 0, 1);
        requireFeature(((OneRegisterInstruction) body.get(4)).getRegisterA() == 1
                && ((OneRegisterInstruction) body.get(5)).getRegisterA() == 0 && reference(body.get(5)).equals(stock.getReturnType())
                && ((OneRegisterInstruction) body.get(6)).getRegisterA() == 2 && ((WideLiteralInstruction) body.get(6)).getWideLiteral() == 0
                && reference(body.get(7)).equals(stock.getReturnType() + "-><init>(Ljava/util/List;ZZ)V")
                && Arrays.equals(invokeRegisters(body.get(7)), new int[]{0, 1, 2, 2})
                && ((OneRegisterInstruction) body.get(8)).getRegisterA() == 0, "signature wrapper changes result flags or constructor");
        Layout layout = new Layout(actual.getImplementation());
        requireFeature(layout.addresses.get(4) + ((OffsetInstruction) body.get(4)).getCodeOffset() == layout.addresses.get(9),
                "null signers do not fall back to the original body");
        featureBody(stock, actual, 9, Map.of(), SIGNERS);
        featureHostCalls(patched, SIGNERS, Map.of(featureSig(stock), 1));
        featureShareTiles(clean, patched);
    }

    /**
     * The strings a share tile names: its own, and those of the static methods of its own class it
     * calls. 456 on, WhatsApp's tile builds its status intent in one beside the lambda.
     */
    static Set<String> featureTileStrings(Map<String, List<Method>> clean, Method m) {
        Set<String> strings = featureStrings(m);
        for (Instruction i : instructions(m)) {
            if (i.getOpcode() != Opcode.INVOKE_STATIC && i.getOpcode() != Opcode.INVOKE_STATIC_RANGE) continue;
            MethodReference called = (MethodReference) ((ReferenceInstruction) i).getReference();
            if (!called.getDefiningClass().equals(m.getDefiningClass())) continue;
            for (Method helper : clean.getOrDefault(featureSig(called), List.of())) {
                if (AccessFlags.STATIC.isSet(helper.getAccessFlags())) strings.addAll(featureStrings(helper));
            }
        }
        return strings;
    }

    /** A launcher call: an instance method taking a context and an intent and answering whether it started anything. */
    static boolean featureIsTileLaunch(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_VIRTUAL) return false;
        MethodReference called = (MethodReference) ((ReferenceInstruction) i).getReference();
        return called.getReturnType().equals("Z")
                && called.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("Landroid/content/Context;", "Landroid/content/Intent;"));
    }

    /** A call to a static helper taking a context and an intent and answering nothing, which may be an outlined launch. */
    static boolean featureIsOutlinedLaunch(Instruction i) {
        if (i.getOpcode() != Opcode.INVOKE_STATIC) return false;
        MethodReference called = (MethodReference) ((ReferenceInstruction) i).getReference();
        return called.getReturnType().equals("V")
                && called.getParameterTypes().stream().map(CharSequence::toString).toList().equals(List.of("Landroid/content/Context;", "Landroid/content/Intent;"));
    }

    /**
     * The launcher [helper] calls, when it is one Redex outlined from the tiles: static, it hands its
     * context and intent to the launcher as its last act and drops the answer, launching nothing else.
     */
    static String featureOutlinedLauncher(Map<String, List<Method>> clean, String helper) {
        List<Method> found = clean.getOrDefault(helper, List.of());
        if (found.size() != 1 || found.get(0).getImplementation() == null) return null;
        Method m = found.get(0);
        List<Instruction> body = instructions(m);
        if (!AccessFlags.STATIC.isSet(m.getAccessFlags()) || body.size() < 2 || body.get(body.size() - 1).getOpcode() != Opcode.RETURN_VOID
                || !featureIsTileLaunch(body.get(body.size() - 2)) || body.stream().filter(Trust::featureIsTileLaunch).count() != 1) return null;
        int context = m.getImplementation().getRegisterCount() - 2;
        int[] launch = invokeRegisters(body.get(body.size() - 2));
        return launch.length == 3 && launch[1] == context && launch[2] == context + 1 && launch[0] < context
                ? reference(body.get(body.size() - 2)) : null;
    }

    /**
     * The share sheet's tiles: the lambdas that start the apps, the launcher every one of them goes
     * through, and the answering twin the patch adds beside each helper Redex outlined a launch into.
     */
    record FeatureTiles(String launcher, List<Method> lambdas, Map<String, String> twins) {}

    /**
     * The share sheet's tiles, found the way the patch finds them. 453 kept them in one lambda; 454
     * spreads them over three. The tiles for Instagram, Facebook and WhatsApp name their share actions
     * and give the launcher, directly or through a static helper Redex outlined (455's ARMv7 builds and
     * its first x86 one). Messenger's is the one lambda naming Messenger, or Facebook's share entry
     * where Messenger's name is outlined, that hands that launcher an intent and drops the answer.
     * On 456 WhatsApp's link sits in a static method of the tile's own class.
     */
    static FeatureTiles featureShareTileLambdas(Map<String, List<Method>> clean) {
        List<Method> named = new ArrayList<>();
        Map<Method, Set<String>> tileStrings = new HashMap<>();
        for (List<Method> definitions : clean.values()) for (Method m : definitions) {
            if (!featureIsLambdaBody(m)) continue;
            Set<String> strings = featureTileStrings(clean, m);
            if (holds(m, MESSENGER) || holds(m, FACEBOOK_SHARE_ALIAS) || SHARE_TILE_ACTIONS.stream().anyMatch(strings::contains)) {
                named.add(m);
                tileStrings.put(m, strings);
            }
        }
        List<Method> apps = named.stream().filter(m -> SHARE_TILE_ACTIONS.stream().anyMatch(tileStrings.get(m)::contains)).toList();
        for (String action : SHARE_TILE_ACTIONS) requireFeature(apps.stream().anyMatch(m -> tileStrings.get(m).contains(action)), "no share tile starts " + action);
        List<Instruction> calls = apps.stream().flatMap(m -> instructions(m).stream()).toList();
        Map<String, String> twins = new TreeMap<>();
        List<String> launchers = new ArrayList<>(calls.stream().filter(Trust::featureIsTileLaunch).map(Support::reference).toList());
        for (String helper : calls.stream().filter(Trust::featureIsOutlinedLaunch).map(Support::reference).distinct().toList()) {
            String outlined = featureOutlinedLauncher(clean, helper);
            if (outlined == null) continue;
            launchers.add(outlined);
            int open = helper.indexOf('(');
            twins.put(helper, helper.substring(0, open) + "Answer" + helper.substring(open, helper.lastIndexOf(')') + 1) + "Z");
        }
        launchers = launchers.stream().distinct().toList();
        requireFeature(launchers.size() == 1, "the tiles for Instagram, Facebook and WhatsApp use " + launchers.size() + " launchers");
        String launcher = launchers.get(0);
        List<Method> messenger = named.stream().filter(m -> {
            List<Instruction> body = instructions(m);
            if (!holds(m, MESSENGER) && !holds(m, FACEBOOK_SHARE_ALIAS)) return false;
            for (int k = 0; k < body.size(); k++) if (body.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(body.get(k)).equals(launcher)
                    && (k + 1 >= body.size() || body.get(k + 1).getOpcode() != Opcode.MOVE_RESULT)) return true;
            return false;
        }).toList();
        requireFeature(messenger.size() == 1, messenger.size() + " lambdas look like Messenger's tile");
        Map<String, Method> tiles = new LinkedHashMap<>();
        for (Method m : apps) tiles.put(featureSig(m), m);
        tiles.put(featureSig(messenger.get(0)), messenger.get(0));
        return new FeatureTiles(launcher, new ArrayList<>(tiles.values()), twins);
    }

    /**
     * Share tiles on a re-signed build: each launch in each tile hands the launcher's answer and the
     * same context and intent to the extension, the answer in a register nothing reads after it, and
     * nothing else in the tile changes. A launch whose answer Threads reads hands over that register
     * and takes the extension's answer back in it. A launch through an outlined helper calls the
     * helper's twin instead, which is the helper with the launcher's answer handed back; the helper
     * stays as it was. Nothing else in Threads calls the extension.
     */
    static void featureShareTiles(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        FeatureTiles tiles = featureShareTileLambdas(clean);
        for (Map.Entry<String, String> e : tiles.twins().entrySet()) {
            Method helper = featureMethod(clean, e.getKey()), twin = featureMethod(patched, e.getValue());
            featureBody(helper, featureMethod(patched, e.getKey()), 0, Map.of(), OPEN_REFUSED_TILE);
            List<Instruction> stock = instructions(helper), copy = instructions(twin);
            int end = stock.size() - 1, launcher = invokeRegisters(stock.get(end - 1))[0];
            requireFeature(twin.getAccessFlags() == helper.getAccessFlags()
                    && twin.getImplementation().getRegisterCount() == helper.getImplementation().getRegisterCount()
                    && copy.size() == stock.size() + 1
                    && copy.subList(0, end).stream().map(Support::featureInstruction).toList()
                            .equals(stock.subList(0, end).stream().map(Support::featureInstruction).toList())
                    && copy.get(end).getOpcode() == Opcode.MOVE_RESULT && registerA(copy.get(end)) == launcher
                    && copy.get(end + 1).getOpcode() == Opcode.RETURN && registerA(copy.get(end + 1)) == launcher,
                    e.getValue() + " isn't " + e.getKey() + " handing back its launch's answer");
        }
        Map<String, Integer> calls = new TreeMap<>();
        for (Method stock : tiles.lambdas()) {
            FeatureFlow flow = new FeatureFlow(stock);
            List<Instruction> code = instructions(stock);
            Map<Integer, FeatureBlock> hooks = new HashMap<>();
            for (int k = 0; k < code.size(); k++) {
                boolean direct = code.get(k).getOpcode() == Opcode.INVOKE_VIRTUAL && reference(code.get(k)).equals(tiles.launcher());
                String twin = code.get(k).getOpcode() == Opcode.INVOKE_STATIC ? tiles.twins().get(reference(code.get(k))) : null;
                if (!direct && twin == null) continue;
                int[] launch = invokeRegisters(code.get(k));
                // The launcher takes the context and intent after itself, an outlined helper's twin takes them alone.
                int context = direct ? launch[1] : launch[0], intent = direct ? launch[2] : launch[1];
                int index = k, next = k + 1;
                if (direct && next < code.size() && code.get(next).getOpcode() == Opcode.MOVE_RESULT) {
                    int answer = registerA(code.get(next));
                    // Put in front of what follows the answer, so a branch landing there, from a
                    // path that made no launch (457 joins its two Instagram launches there), skips it.
                    hooks.put(next + 1, (FeatureInsert) (body, at) -> {
                        requireFeature(at + 1 < body.size() && isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(OPEN_REFUSED_TILE)
                                && Arrays.equals(invokeRegisters(body.get(at)), new int[]{answer, context, intent}),
                                "the share tile launch before original instruction " + next + " doesn't hand its answer, context and intent to " + OPEN_REFUSED_TILE);
                        requireFeature(body.get(at + 1).getOpcode() == Opcode.MOVE_RESULT && registerA(body.get(at + 1)) == answer,
                                "the share tile launch before original instruction " + next + " drops what the extension answered");
                        return 2;
                    });
                    continue;
                }
                FeatureBlock answered = (body, at) -> {
                    requireFeature(at + 1 < body.size() && body.get(at).getOpcode() == Opcode.MOVE_RESULT,
                            "the share tile launch before original instruction " + next + " drops its answer");
                    int answer = registerA(body.get(at));
                    requireFeature(isStaticInvoke(body.get(at + 1).getOpcode()) && reference(body.get(at + 1)).equals(OPEN_REFUSED_TILE)
                            && Arrays.equals(invokeRegisters(body.get(at + 1)), new int[]{answer, context, intent}),
                            "the share tile launch before original instruction " + next + " doesn't hand its answer, context and intent to " + OPEN_REFUSED_TILE);
                    requireFeature(flow.readsFrom(next, answer).isEmpty(), "the share tile hook clobbers v" + answer + ", which is read after it");
                    return 2;
                };
                if (direct) hooks.put(next, answered);
                else hooks.put(index, (FeatureSwap) (body, at) -> {
                    requireFeature(isStaticInvoke(body.get(at).getOpcode()) && reference(body.get(at)).equals(twin)
                            && Arrays.equals(invokeRegisters(body.get(at)), launch),
                            "the share tile launch at original instruction " + index + " doesn't call " + twin + " with its context and intent");
                    return 1 + answered.check(body, at + 1);
                });
            }
            requireFeature(!hooks.isEmpty(), featureSig(stock) + " has no share tile launch");
            featureBody(stock, featureMethod(patched, featureSig(stock)), 0, Map.of(), OPEN_REFUSED_TILE, null, hooks);
            calls.put(featureSig(stock), hooks.size());
        }
        featureHostCalls(patched, OPEN_REFUSED_TILE, calls);
    }

    record BatchAlarmTarget(Method method, int insert, int register) {}

    static BatchAlarmTarget featureBatchAlarmTarget(Map<String, List<Method>> clean) {
        Method stock = featureTarget(clean, m -> m.getReturnType().equals("V")
                && m.getParameterTypes().size() == 3 && m.getParameterTypes().get(2).toString().equals("I")
                && holds(m, "AnalyticsUploadAlarm", "action_batch_upload")
                && !holds(m, "action_upload_retry") && !holds(m, "WarmHeartbeat"), "analytics batch alarm");
        List<Instruction> body = instructions(stock);
        int label = -1;
        for (int k = 0; k < body.size(); k++) {
            if (reference(body.get(k)).equals("AnalyticsUploadAlarm")) {
                requireFeature(label < 0, "analytics batch alarm mentions AnalyticsUploadAlarm twice");
                label = k;
            }
        }
        int gate = label + 2;
        requireFeature(label >= 0 && gate + 3 < body.size()
                && body.get(gate - 1).getOpcode() == Opcode.IGET_BOOLEAN
                && body.get(gate).getOpcode() == Opcode.IF_NEZ
                && body.get(gate + 3).getOpcode() == Opcode.CONST_CLASS
                && reference(body.get(gate + 3)).equals("Lcom/instagram/analytics/uploadscheduler/AnalyticsUploadAlarmReceiver;"),
                "analytics batch alarm guard shape changed");
        int register = ((TwoRegisterInstruction) body.get(gate - 1)).getRegisterA();
        requireFeature(((OneRegisterInstruction) body.get(gate)).getRegisterA() == register,
                "analytics batch alarm guard reads another register");
        return new BatchAlarmTarget(stock, gate, register);
    }

    static void featureSkipBatchAlarm(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        BatchAlarmTarget target = featureBatchAlarmTarget(clean);
        System.out.println("[diff] threads-feature skipBatchAlarm: " + featureSig(target.method())
                + " at " + target.insert() + " v" + target.register());
        featureBody(target.method(), featureMethod(patched, featureSig(target.method())), 0,
                Map.of(target.insert(), target.register()), SKIP_BATCH_ALARM);
        featureHostCalls(patched, SKIP_BATCH_ALARM, Map.of(featureSig(target.method()), 1));
    }

    static void featureOmittedSkipBatchAlarm(Map<String, List<Method>> clean, Map<String, List<Method>> patched) {
        featureHostCalls(patched, SKIP_BATCH_ALARM, Map.of());
        featureShipped(patched, featureBatchAlarmTarget(clean).method());
    }
}
