// java -cp "$MORPHE_CLI" tools/morphe/VerifyDex.java stock.apk patched.apk [updates] [catalogues] [lighting] [backup] [account]
import com.android.tools.smali.dexlib2.*;
import com.android.tools.smali.dexlib2.dexbacked.*;
import com.android.tools.smali.dexlib2.dexbacked.instruction.DexBackedInstruction;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.io.File;
import java.io.IOException;
import java.util.*;
import static com.android.tools.smali.dexlib2.Opcode.*;

/** Postconditions on the emitted DEX, independent of the patcher's resolver and mutable IR. */
public class VerifyDex {
    static final String APP = "www/romateck/com/", U = APP + "u1/", X = APP + "x/", UI = X + "ui/activity/",
        SETTINGS = UI + "x2setting/", SET = SETTINGS + "X2SettingActivity", CHOOSE = U + "ChooseProductActivity",
        START = U + "SofabatonApp", ADD = UI + "device/add/", IR = ADD + "ir/", WIFI = ADD + "wifi/",
        TEC = ADD + "remotetec/", EDIT = UI + "device/edit/key/", HUB = UI + "FirmwaresActivity",
        REMOTE = SETTINGS + "remote/RemoteFirmwaresActivity", WALL = SETTINGS + "wb/WbFirmwaresActivity",
        REPEATER = SETTINGS + "repeater/RepeaterFirmwaresActivity", EXT = "org/local/x2/",
        POLICY = "L" + EXT + "FeaturePolicy;->", CAT = "L" + EXT + "Catalogue;->",
        EXEC = "Lcom/lzy/okgo/request/base/Request;->execute(Lcom/lzy/okgo/callback/Callback;)V",
        GET = "/OkGo;->get(", POST = "/OkGo;->post(", INIT = "initData", CLICK = "onClick";
    static final Set<String> GROUPS = Set.of("updates", "catalogues", "lighting", "backup", "account");
    // Groups with a preferences extension, a capability marker and runtime controls.
    // Account-free setup is compile-time only and owns none of those.
    static final Set<String> MARKERS = Set.of("updates", "catalogues", "lighting", "backup");
    final Set<String> groups;
    final Map<String, DexBackedClassDef> stock, output;
    final Map<String, Code> edits = new HashMap<>();
    final Set<String> added = new HashSet<>();

    public static void main(String[] args) throws IOException {
        check(args.length >= 2, "Expected stock.apk patched.apk [updates] [catalogues] [lighting] [backup]");
        var groups = Set.of(Arrays.copyOfRange(args, 2, args.length));
        check(GROUPS.containsAll(groups), "Unknown selection: " + groups);
        var v = new VerifyDex(args[0], args[1], groups);
        v.extensions();
        v.privacy();
        v.updates();
        v.catalogues();
        if (groups.contains("lighting")) v.lighting();
        if (groups.contains("backup")) v.backup();
        if (groups.contains("account")) v.account();
        v.compare();
        System.out.println("DEX verified: baseline + " + groups + ", " + v.output.size() + " classes");
    }

    VerifyDex(String original, String patched, Set<String> groups) throws IOException {
        this.groups = groups;
        stock = read(original);
        output = read(patched);
    }

    static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
    }

    static String type(String owner) { return "L" + owner + ";"; }
    static String url(String name) { return "Lwww/thl/mvp/base/Urls;->" + name + ":Ljava/lang/String;"; }
    static String id(String name) { return type(X + "R$id") + "->" + name + ":I"; }

    static Map<String, DexBackedClassDef> read(String apk) throws IOException {
        var container = DexFileFactory.loadDexContainer(new File(apk), null);
        var classes = new HashMap<String, DexBackedClassDef>();
        for (String entry : container.getDexEntryNames()) {
            var file = container.getEntry(entry).getDexFile();
            for (var cls : file.getClassSection()) {
                String name = cls.getType();
                check(classes.put(name, cls) == null, entry + ": duplicate class " + name);
            }
        }
        check(!classes.isEmpty(), "No DEX definitions: " + apk);
        return classes;
    }

    // DexBackedClassDef's default iterators silently coalesce duplicate members.
    static Map<String, Member> members(DexBackedClassDef cls) {
        var result = new HashMap<String, Member>();
        for (Iterable<? extends Member> part : List.<Iterable<? extends Member>>of(
                cls.getDirectMethods(false), cls.getVirtualMethods(false),
                cls.getStaticFields(false), cls.getInstanceFields(false))) {
            for (var member : part) {
                String descriptor = member.toString();
                if (result.put(descriptor, member) != null)
                    throw new IllegalStateException("Duplicate member " + descriptor);
            }
        }
        return result;
    }

    // Compare each unowned body once, including stock account flows and omitted options.
    // DEX placement, pool indexes, debug info and member order are not behavior.
    static boolean same(MethodImplementation a, MethodImplementation b) {
        if (a == null || b == null) return a == b;
        if (a.getRegisterCount() != b.getRegisterCount() || !a.getTryBlocks().equals(b.getTryBlocks())) return false;
        var right = b.getInstructions().iterator();
        for (var insn : a.getInstructions()) {
            if (!right.hasNext()) return false;
            var x = (DexBackedInstruction) insn;
            var y = (DexBackedInstruction) right.next();
            if (x.getOpcode() != y.getOpcode() || x.getCodeUnits() != y.getCodeUnits()) return false;
            // All standard DEX reference formats encode the index in unit 1
            // (1..2 for jumbo), and the second index in unit 3 for 45cc/4rcc.
            boolean ref = x instanceof ReferenceInstruction;
            boolean dual = x instanceof DualReferenceInstruction;
            if (ref && !((ReferenceInstruction)x).getReference().equals(((ReferenceInstruction)y).getReference())) return false;
            if (dual && !((DualReferenceInstruction)x).getReference2().equals(((DualReferenceInstruction)y).getReference2())) return false;
            for (int u = 0; u < x.getCodeUnits(); u++) {
                if (ref && (u == 1 || (u == 2 && x.getOpcode() == CONST_STRING_JUMBO) || (u == 3 && dual))) continue;
                if (x.dexFile.getDataBuffer().readUshort(x.instructionStart + 2*u) !=
                    y.dexFile.getDataBuffer().readUshort(y.instructionStart + 2*u)) return false;
            }
        }
        return !right.hasNext();
    }

    void compare() {
        for (var source : stock.values()) {
            String name = source.getType();
            var dest = output.get(name);
            check(dest != null && source.getAccessFlags() == dest.getAccessFlags() &&
                Objects.equals(source.getSuperclass(), dest.getSuperclass()) &&
                source.getInterfaces().equals(dest.getInterfaces()), "Changed or missing stock class " + name);
            var after = members(dest);
            for (var item : members(source).entrySet()) {
                String sig = item.getKey();
                Member before = item.getValue(), now = after.remove(sig);
                if (now == null || before.getAccessFlags() != now.getAccessFlags())
                    throw new IllegalStateException("Changed or missing stock member " + sig);
                if (before instanceof Field f && !Objects.equals(f.getInitialValue(), ((Field)now).getInitialValue()))
                    throw new IllegalStateException("Changed field value " + sig);
                if (before instanceof Method m) {
                    Code edited = edits.get(sig);
                    if (edited != null) links(edited, new HashSet<>(new Code(m).refs));
                    else if (!same(m.getImplementation(), ((Method)now).getImplementation()))
                        throw new IllegalStateException("Unexpected code change " + sig);
                }
            }
            for (var sig : after.keySet()) {
                check(added.remove(sig), "Unexpected stock addition " + sig);
                if (edits.containsKey(sig)) links(edits.get(sig), Set.of());
            }
        }
        check(added.isEmpty(), "Missing additions " + added);
    }

    Method method(String owner, String signature) {
        var cls = output.get(type(owner));
        check(cls != null, "Missing class " + owner);
        var matches = new ArrayList<Method>();
        for (var m : cls.getMethods()) {
            if (signature.contains("(") ? m.toString().equals(cls.getType() + "->" + signature) :
                    m.getName().equals(signature)) matches.add(m);
        }
        check(matches.size() == 1, owner + "->" + signature + ": expected one definition, got " + matches.size());
        return matches.get(0);
    }

    Code code(String owner, String signature) { return new Code(method(owner, signature)); }
    Code edit(String owner, String signature) {
        Method m = method(owner, signature);
        return edits.computeIfAbsent(m.toString(), k -> new Code(m));
    }
    Code add(String owner, String signature) {
        var c = edit(owner, signature);
        added.add(c.where);
        return c;
    }

    static int reg(Instruction i) { return ((OneRegisterInstruction)i).getRegisterA(); }
    static int arg(Instruction i, int index) {
        if (i instanceof RegisterRangeInstruction r) return r.getStartRegister() + index;
        var f = (FiveRegisterInstruction)i;
        return switch (index) {
            case 0 -> f.getRegisterC(); case 1 -> f.getRegisterD(); case 2 -> f.getRegisterE();
            case 3 -> f.getRegisterF(); case 4 -> f.getRegisterG(); default -> throw new IllegalArgumentException();
        };
    }

    /** A method-local normal-flow graph. Edges use DEX code-unit addresses, including
     * switch targets relative to the referring instruction, not the payload. */
    static class Code {
        final String where;
        final List<Instruction> ops = new ArrayList<>();
        final List<String> refs = new ArrayList<>();
        final List<Integer> pc = new ArrayList<>();
        final Map<Integer, Integer> index = new HashMap<>();
        final Map<String, Set<String>> hooks = new HashMap<>();
        final BitSet live;

        Code(Method m) {
            where = m.toString();
            check(m.getImplementation() != null, where + ": no code");
            int offset = 0;
            for (var op : m.getImplementation().getInstructions()) {
                index.put(offset, ops.size());
                pc.add(offset);
                ops.add(op);
                offset += op.getCodeUnits();
                refs.add(op instanceof ReferenceInstruction r ? r.getReference().toString() : "");
            }
            live = walk(Map.of());
        }

        int at(int address) {
            var n = index.get(address);
            check(n != null, where + ": invalid branch target " + address);
            return n;
        }
        int target(int i) { return at(pc.get(i) + ((OffsetInstruction)ops.get(i)).getCodeOffset()); }
        Opcode op(int i) { return ops.get(i).getOpcode(); }

        BitSet walk(Map<Integer, Boolean> force) {
            var seen = new BitSet();
            var queue = new ArrayDeque<Integer>();
            queue.add(0);
            while (!queue.isEmpty()) {
                int i = queue.remove();
                if (seen.get(i)) continue;
                seen.set(i);
                var take = force.get(i);
                if (ops.get(i) instanceof OffsetInstruction && op(i) != FILL_ARRAY_DATA && take != Boolean.FALSE) {
                    int dest = target(i);
                    if (ops.get(dest) instanceof SwitchPayload sw) {
                        for (var e : sw.getSwitchElements()) queue.add(at(pc.get(i) + e.getOffset()));
                    } else queue.add(dest);
                }
                if (op(i).canContinue() && take != Boolean.TRUE) queue.add(i + 1);
            }
            return seen;
        }

        List<Integer> sites(BitSet path, String ref) {
            var r = new ArrayList<Integer>();
            for (int i = path.nextSetBit(0); i >= 0; i = path.nextSetBit(i+1))
                if (refs.get(i).contains(ref)) r.add(i);
            return r;
        }
        List<Integer> destinations(String owner) {
            return sites(live, type(owner)).stream().filter(i -> op(i) == CONST_CLASS).toList();
        }
        int one(String ref) {
            var hits = sites(live, ref);
            check(hits.size() == 1, where + ": expected one " + ref + ", got " + hits.size());
            return hits.get(0);
        }
        Code require(String... parts) {
            for (var part : parts) check(!sites(live, part).isEmpty(), where + ": missing " + part);
            return this;
        }
        Code forbid(String... parts) {
            for (var part : parts) check(sites(live, part).isEmpty(), where + ": unexpected " + part);
            return this;
        }
        void ordered(String... parts) {
            int prev = -1;
            for (var part : parts) {
                int start = prev;
                prev = sites(live, part).stream().filter(i -> i > start).findFirst()
                    .orElseThrow(() -> new IllegalStateException(where + ": missing/out of order " + part));
            }
        }
        int source(int before, int register) {
            for (int i = before-1; i >= 0; i--)
                if (op(i).setsRegister() && reg(ops.get(i)) == register) return i;
            return -1;
        }
        void literal(int call, int position, int expected) {
            int src = source(call, arg(ops.get(call), position));
            check(src >= 0 && ops.get(src) instanceof NarrowLiteralInstruction n && n.getNarrowLiteral() == expected,
                where + ": expected argument " + expected + " at " + refs.get(call));
        }
        void row(String name, String action) {
            int start = one(id(name)), dest = one(action);
            int i = start + 1;
            while (i < dest && op(i) != IF_NE) i++;
            check(i < dest && ((TwoRegisterInstruction)ops.get(i)).getRegisterB() == reg(ops.get(start)) &&
                target(i) > dest && !walk(Map.of(i, true)).get(dest), where + ": wrong click arm " + name);
        }
        void permit(String owner, String... names) {
            hooks.computeIfAbsent(owner, k -> new HashSet<>()).addAll(List.of(names));
        }

        // Follow the actual boolean result, not a nearby label or string. Leave
        // unrelated gates and all switch siblings unconstrained on the denied path.
        BitSet denied(String key) {
            var force = new HashMap<Integer, Boolean>();
            for (int i : sites(live, "L" + EXT)) {
                if (!(ops.get(i) instanceof ReferenceInstruction ins) || !(ins.getReference() instanceof MethodReference m)
                    || !Set.of("enabled","allow","active","allowed").contains(m.getName())) continue;
                if (key != null) {
                    int pos = ((VariableRegisterInstruction)ins).getRegisterCount()-1;
                    int src = source(i, arg(ins, pos));
                    if (src < 0 || !refs.get(src).equals(key)) continue;
                }
                check(op(i+1) == MOVE_RESULT && (op(i+2) == IF_EQZ || op(i+2) == IF_NEZ) &&
                    reg(ops.get(i+1)) == reg(ops.get(i+2)), where + ": unused policy result");
                force.put(i+2, op(i+2) == IF_EQZ);
                permit(m.getDefiningClass(), m.getName());
            }
            check(!force.isEmpty(), where + ": missing gate " + key);
            return walk(force);
        }
        BitSet guard(String key, String... targets) {
            var off = denied(key);
            for (var t : targets) check(!sites(live,t).isEmpty() && sites(off,t).isEmpty(),
                where + ": missing or unguarded " + t + " (" + key + ")");
            return off;
        }
    }

    static final String LOCAL = "L" + EXT;
    static final Set<String> CORE = Set.of("AppliedFeatures", "FeaturePolicy", "FeaturePolicy$Feature", "PreferencesActivity");
    static final Set<String> BACKUP = Set.of("Archive", "BackupActivity", "BackupSession", "HubBackupAdapter",
        "HubPort", "HubPort$Reply", "Merge", "References", "Snapshot", "StockHub", "StockHub$Call",
        "StockHub$Pages", "StockHub$Sets", "X2Frames");
    final Map<String, Map<String, Member>> symbols = new HashMap<>();

    void extensions() {
        var expected = new HashSet<String>();
        boolean prefs = !Collections.disjoint(groups, MARKERS);
        if (prefs) expected.addAll(CORE);
        if (groups.contains("catalogues")) expected.add("Catalogue");
        if (groups.contains("backup")) expected.addAll(BACKUP);
        for (var cls : output.values()) {
            String name = cls.getType();
            if (stock.containsKey(name)) {
                check(!name.startsWith(LOCAL), "Stock already extended");
                continue;
            }
            check(name.startsWith(LOCAL) && !groups.isEmpty(), "Unexpected payload " + name);
            String simple = name.substring(LOCAL.length(), name.length()-1);
            String outer = simple.split("\\$", 2)[0];
            boolean generated = outer.equals("core/R") || outer.equals("runtime/R") ||
                MARKERS.stream().anyMatch(g -> outer.equals(g + "/R"));
            check(expected.contains(outer) || generated, "Unselected extension " + name);
            symbols.put(name, members(cls));
            // Rewritten classes can leave unused pool entries in an otherwise
            // unchanged DEX. Check definitions and actual uses, not dead IDs.
            resolved(cls.getSuperclass(), name);
            for (var i : cls.getInterfaces()) resolved(i, name);
            for (var f : cls.getFields()) resolved(f.getType(), name);
            for (var m : cls.getMethods()) {
                resolved(m.getReturnType(), name);
                for (var p : m.getParameterTypes()) resolved(p, name);
                if (m.getImplementation() != null) links(new Code(m), Set.of());
            }
        }
        for (String name : expected) check(output.containsKey(type(EXT + name)), "Missing extension " + name);
        if (!prefs) return;
        var installed = code(EXT + "FeaturePolicy$Feature", "installed");
        var ui = code(EXT + "PreferencesActivity", "onCreate");
        for (String group : MARKERS) {
            var flag = code(EXT + "AppliedFeatures", group + "()Z");
            int value = groups.contains(group) ? 1 : 0;
            check(flag.live.cardinality() == 2 && Set.of(CONST_4, CONST_16, CONST).contains(flag.op(0)) &&
                flag.ops.get(0) instanceof NarrowLiteralInstruction literal &&
                literal.getNarrowLiteral() == value && flag.op(1) == RETURN &&
                reg(flag.ops.get(0)) == reg(flag.ops.get(1)), flag.where + ": expected " + value);
            ui.one(flag.where);
            installed.one(flag.where);
        }
        code(EXT + "FeaturePolicy", "init").ordered("org.local.x2.preferences", "->getSharedPreferences(", "->applyDefaults(");
        code(EXT + "FeaturePolicy", "enabled").ordered("->installed()Z", "->getBoolean(");
        for (String owner : List.of(START, CHOOSE, SET)) {
            boolean init = owner.equals(START);
            String hook = init ? "init" : "attach";
            var c = edit(owner, init ? "onCreate" : owner.equals(SET) ? "bindUI" : "bindEvent");
            c.permit(type(EXT + "FeaturePolicy"), hook);
            int call = c.one(POLICY + hook + "(");
            int anchor = c.one(init ? "/Application;->onCreate()V" :
                owner.equals(SET) ? id("tv_hub_name") : "/XActivity;->bindEvent()V");
            check(owner.equals(SET) ? call < anchor : call > anchor, c.where + ": misplaced " + hook);
        }
    }

    boolean resolved(String descriptor, String where) {
        String name = descriptor.substring(descriptor.lastIndexOf('[')+1);
        if (name.length() == 1 || name.startsWith("Ljava/") || name.startsWith("Ljavax/") ||
            name.startsWith("Landroid/") || name.startsWith("Lorg/json/")) return false;
        check(output.containsKey(name), where + ": unresolved class " + name);
        return true;
    }

    // Resolve exact descriptors across the complete class index.
    void links(Code c, Set<String> originalRefs) {
        boolean extension = c.where.startsWith(LOCAL);
        for (var op : c.ops) {
            if (!(op instanceof ReferenceInstruction ins) || ins.getReference() instanceof StringReference) continue;
            var ref = ins.getReference();
            String name = ref instanceof MethodReference m ? m.getDefiningClass() :
                ref instanceof FieldReference f ? f.getDefiningClass() : ref.toString();
            boolean local = name.startsWith(LOCAL);
            if (!extension && !local && originalRefs.contains(ref.toString())) continue;
            if (!resolved(name,c.where) || name.startsWith("[")) continue; // e.g. enum values() clones an array
            var cls = output.get(name);
            if (!(ref instanceof MethodReference || ref instanceof FieldReference)) continue;
            var target = symbols.computeIfAbsent(name, n -> members(cls)).get(ref.toString());
            check(target != null, c.where + ": unresolved descriptor " + ref);
            var opcode = op.getOpcode();
            boolean stat = opcode == INVOKE_STATIC || opcode == INVOKE_STATIC_RANGE ||
                opcode.name.startsWith("sget") || opcode.name.startsWith("sput");
            check(stat == AccessFlags.STATIC.isSet(target.getAccessFlags()), c.where + ": wrong storage " + ref);
            if (extension != local) check(AccessFlags.PUBLIC.isSet(cls.getAccessFlags()) &&
                AccessFlags.PUBLIC.isSet(target.getAccessFlags()), c.where + ": inaccessible " + ref);
            if (ref instanceof MethodReference m) {
                check((opcode == INVOKE_INTERFACE || opcode == INVOKE_INTERFACE_RANGE) ==
                    AccessFlags.INTERFACE.isSet(cls.getAccessFlags()) || stat, c.where + ": wrong invoke " + ref);
                if (!extension && local) check(c.hooks.getOrDefault(name, Set.of()).contains(m.getName()),
                    c.where + ": unowned hook " + ref);
            }
        }
        if (extension && !c.where.startsWith(LOCAL + "Catalogue;"))
            c.forbid("restoreFactoryModel", "CheckCanAdd", "/backup/ui/", "/Urls;->", "okgo/", "okhttp", "http://", "https://");
    }

    void inert(String owner, String signature) {
        var c = edit(owner, signature);
        check(c.op(0) == RETURN_VOID, c.where + ": callback not inert");
    }

    void privacy() {
        for (var owner : List.of("m1", "c00")) inert(owner, "onComplete");
        inert(U + "MyFirebaseMessagingService", "onNewToken");
        inert(U + "EasemobReceiver", "onNotificationClick");
        inert(U + "EasemobReceiver", "onNotifyMessageArrived");
        inert("jm0", "OooOOOO()V");
        inert("jm0", "OooOoO0()V");
        edit("gj", "success").forbid("EMClient;->");
        edit("oOo00o00", "run").forbid(url("GETPUSHLOGINMSG"));
        for (var c : List.of(edit(START,"onCreate"), edit("l5","onSuccess"))) {
            int level = c.one("HttpLoggingInterceptor$Level;->NONE:");
            int set = c.one("->setPrintLevel(");
            check(c.source(set, arg(c.ops.get(set), 1)) == level, c.where + ": logging not disabled");
            c.forbid("->BODY:", "Lcom/hyphenate/");
        }
        String legacy = APP + "u/ui/activity/MainActivity";
        for (var c : List.of(edit(legacy, INIT), edit(X + "XMainActivity","bindUI"), edit(U + "ui/UMainActivity","bindUI")))
            c.forbid("Lcom/google/firebase/", url("GETUNREADNUM"));
        inert(legacy, "OooOoO0");
        edit(X + "XMainActivity", INIT).forbid(url("LOGIN"), EXEC, "RemoteTec;->init(");
        var chooser = edit(CHOOSE, INIT).forbid(url("APPUPDATELOG"), EXEC, "EMClient;->", "KookongSDK;->init(");
        chooser.require("BConfig;->account:", "->getIntExtra(");
        edit(UI + "ScanActivity", INIT).forbid(url("SYSTEMMESSAGE"), EXEC).require("->getIntent(", "->getIntExtra(");
        edit(UI + "net/ReportChannelActivity", CLICK).forbid(url("REPORTCHANNEL"), EXEC);
        edit("g3", "onCheckedChanged").forbid(url("SETAPISTATE"), EXEC);
        for (var c : List.of(edit(ADD + "rf/RfLearnFillDeviceMsgActivity","OooOoO"),
                edit(APP + "u/ui/activity/add/learn/LearnThirdStepActivity", INIT),
                edit(WIFI + "HueSetDeviceMsgActivity", CLICK), edit(WIFI + "SonosSetDeviceMsgActivity", CLICK),
                edit(WIFI + "RokuSetDeviceMsgActivity", CLICK))) {
            c.forbid(url("ADDLOG"));
            int remaining = c.where.contains("/RokuSet") || c.where.contains("/SonosSet") ? 1 : 0;
            check(c.sites(c.live, EXEC).size() == remaining, c.where + ": wrong number of functional requests");
        }
        for (var owner : List.of("oO00Oo00","tk"))
            edit(owner, "success").forbid(url("SHAREINPUTCONFIG"), EXEC).require("->OooOoO0(");
        edit(UI + "device/edit/input/SourceConfigurationActivity", CLICK)
            .forbid(url("SHAREINPUTCONFIG")).require("Lq90;->OooO0Oo(");
        var accept = edit("io","onAccept").forbid("->check(", GET, POST);
        for (var pair : Map.of("CheckUpgradeX2Utils","Lj20;", "CheckUpgradeXUtils","Lk20;").entrySet()) {
            int set = accept.one(pair.getKey() + ";->setListener(");
            int ok = accept.one(pair.getValue() + "->ok()V");
            check(set < ok && arg(accept.ops.get(set),1) == arg(accept.ops.get(ok),0),
                "Missing connection continuation " + pair.getKey());
        }
        support();
    }

    void support() {
        String personal = X + "ui/fragment/PersonalCenterFragment";
        inert(personal,"OooOO0O");
        inert(personal,"handleEvent4");
        for (var c : List.of(edit(personal,"OooO0o"), edit(personal,CLICK))) {
            c.forbid(id("cv_wenjuan"), id("tv_changjianwenti"), id("tv_diaoyan"), id("v_shouhoufankui"),
                id("iv_exitwenjuan"), id("tv_num2"), "->toTroubleshooting(", EXEC);
            c.require(id("tv_mqtt"), id("tv_yinsizhengce"), id("tv_terms_of_use"), id("tv_api"));
        }
        edit(personal,CLICK).one(type(SET));
        inert(X + "utils/IntentUtils", "toTroubleshooting");
        inert("www/thl/mvp/base/BConfig", "toAfterSales");
        inert(UI + "AboutUsActivity", CLICK);
        for (String owner : List.of("am","c8","d50","o000000","o0000O00"))
            edit(owner,CLICK).forbid("/x/utils/IntentUtils;->toTroubleshooting(", "->toAfterSales(");
        for (String screen : List.of("net/SetupHubZero", "net/NetTroubleshooting", "ac/AcControlTroubleshooting",
                "device/DeviceControlTroubleshooting", "device/add/ir/IrTestFail"))
            edit(UI + screen + "Activity","bindUI").forbid(id("tv_contact"), "->customer_support_tip:",
                "->customer_support_tip2:", "->devicetroubleshooting_tip10:");
        edit(UI + "net/SetupHubZeroActivity","bindUI").require("->customer_support_tip6:", "->customer_support6:");
        edit(IR + "IrTestFailActivity","bindUI").require(id("btn_learning"));
        edit(UI + "FqaActivity","onKeyDown").forbid("->canGoBack(").require("->onKeyDown(");
        for (String screen : List.of("FqaActivity","WebViewActivity","survey/CompletedActivity0",
                "survey/StartActivity","survey/SubmitActivity")) {
            if (screen.startsWith("survey/")) {
                inert(UI + screen, CLICK);
                inert(UI + screen, "bindUI");
            }
            var c = edit(UI + screen, screen.equals("FqaActivity") ? "bindUI" : INIT);
            c.require("->finish()V").forbid("->loadUrl(", "->go(", EXEC, "->toTroubleshooting(");
        }
        check(edit("m5","success").destinations(UI + "survey/CompletedActivity").isEmpty() &&
            edit("m5","error").destinations(UI + "survey/StartActivity").isEmpty(), "Active X2 survey navigation");
        // The separate legacy survey switch case and IR matching must survive.
        edit("o50",CLICK).forbid(UI + "survey/SubmitActivity;").one(url("PUTSURVEY"));
    }

    void updates() {
        String auto = X + "utils/upgrade2/CheckUpgradeX2Utils";
        var init = edit(auto,"<init>()V");
        int store = init.one("->isStop:Z");
        int value = init.source(store, reg(init.ops.get(store)));
        check(init.op(store) == IPUT_BOOLEAN && value >= 0 && init.ops.get(value) instanceof NarrowLiteralInstruction n &&
            n.getNarrowLiteral() == 1, "Automatic checker not stopped");
        var resume = code(auto,"continueUpdate");
        int read = resume.one("->isStop:Z"), next = resume.one("->checkRemoteAndRepeater(");
        check(resume.op(read+1) == IF_EQZ && reg(resume.ops.get(read)) == reg(resume.ops.get(read+1)) &&
            !resume.walk(Map.of(read+1,false)).get(next), "Late scan can start a firmware check");
        for (String listener : List.of("fv","gv","o0Oo0oo"))
            edit(listener,"onFinish").require("ArrayList;->add(").forbid("Upgrade;->check(");
        var bind = code(SET,"bindUI");
        for (String row : List.of("tv_check","tv_backup","tv_hubgujian")) bind.one(id(row));
        code(SET,"onResume").forbid(GET, POST, EXEC, "->check(");
        boolean manual = groups.contains("updates"), backup = groups.contains("backup");
        var click = manual || backup ? edit(SET,CLICK) : code(SET,CLICK);
        click.row("tv_check", url("APPUPDATELOG"));
        click.ordered(url("APPUPDATELOG"), POST, EXEC);
        click.row("tv_hubgujian", type(HUB));
        String open = LOCAL + "BackupActivity;->open(Landroid/app/Activity;)V";
        click.row("tv_backup", backup ? open : type(X + "backup/ui/BackupListActivity"));
        if (backup) {
            click.permit(type(EXT + "BackupActivity"), "open");
            click.forbid("/backup/ui/", "CheckCanAdd");
        }
        String button = "bindManualCheck(Landroid/app/Activity;Landroid/view/View$OnClickListener;)V";
        add(HUB, button).ordered(id("tv_check"), "->setId(", "->setOnClickListener(", "->addView(");
        for (String owner : List.of(HUB, REMOTE, REPEATER, WALL)) {
            boolean hub = owner.equals(HUB);
            String lookup = hub ? "requestReleases()V" : "initializeOrCheck(Z)V";
            var load = add(owner,lookup);
            var action = edit(owner,CLICK);
            var start = hub ? edit(owner,"OooOoO0()V") : edit(owner,INIT);
            action.row("tv_check", type(owner) + "->" + lookup);
            action.row("cv_banben", url("GETFIRMWARES"));
            start.forbid(POST, EXEC);
            if (hub) {
                code(owner,INIT).require("->OooOoO0()V").forbid(POST, EXEC);
                start.one(button);
            } else {
                start.literal(start.one(lookup),1,0);
                action.literal(action.one(lookup),1,1);
                check(load.op(0) == IF_NEZ && reg(load.ops.get(0)) ==
                    method(owner,lookup).getImplementation().getRegisterCount()-1, load.where + ": no click discriminator");
                var entry = load.walk(Map.of(0,false));
                check(entry.get(load.one(button)) && !entry.get(load.one(EXEC)) && load.walk(Map.of(0,true)).get(load.one(EXEC)),
                    load.where + ": lookup is not exclusive to clicks");
            }
            for (var c : List.of(load, action)) {
                c.ordered(url("GETFIRMWARES"), POST, EXEC);
                if (manual) dispatch(c,"firmware");
            }
            if (manual) action.guard("firmware",lookup,url("GETFIRMWARES"));
        }
        if (!manual) return;
        click.guard("firmware", type(HUB));
        click.guard("app", url("APPUPDATELOG"), EXEC);
        dispatch(click,"app");
        var result = edit("m5","success");
        var denied = result.denied("app");
        String dialog = "AppUpdateLogDialog;-><init>";
        check(result.sites(result.live, dialog).size() > result.sites(denied, dialog).size(),
            "Settings result not guarded");
        edit(X + "ui/dialog/AppUpdateLogDialog","onViewCreated").ordered(id("btn_queding"), "LoO00OO0O;-><init>");
        edit("oO00OO0O",CLICK).require("->dismiss()V").forbid("startActivity","market:","install","download","OkGo;");
        for (var route : Map.of("cv",REMOTE,"dv",REPEATER,"ev",WALL,
                UI + "upgrade/X2RemoteTipActivity",UI + "upgrade/X2RemoteUpgradeActivity",
                SETTINGS + "wb/ota/WbUpradeTipActivity",SETTINGS + "wb/ota/WbUpradeActivity").entrySet())
            edit(route.getKey(),CLICK).guard("firmware", type(route.getValue()));
        for (String callback : List.of("be","oz","tz","ij0")) {
            edit(callback,"success").guard("firmware","->setData(");
            edit(callback,"error").denied("firmware");
        }
        edit("so","OooO0Oo").guard("firmware", "/X2RepeaterUpradeActivity;",url("CHECKFIRMWAREUPGRADE"));
        edit("u2","OooO0Oo").guard("firmware","/X2HubUpgradeActivity;");
        edit("i20","OooO0Oo").guard("firmware","/WbUpradeTipActivity;");
        edit(REMOTE,"OooOoO0").guard("firmware","/X2RemoteTipActivity;");
        for (var c : List.of(edit(HUB,"OooOoO"),edit(REMOTE,"OooOoO"),edit("so","OooO0Oo"))) {
            c.guard("firmware", c.where.startsWith(type(HUB)) ? GET : url("CHECKFIRMWAREUPGRADE"));
            c.guard("firmware",EXEC);
        }
        for (String name : List.of("OooO0O0(Lr90;)V","onFail(I)V"))
            edit("o00O0OO0",name).guard("firmware","/XRemoteUpgradeActivity;", "/FirmwaresActivity;->OooOoO(");
        edit("j5","onSuccess").guard("firmware","Lq90;->OooO0Oo(");
        for (String name : List.of("onReceive(Lr90;)V","onFail(I)V"))
            edit("o000O0O0",name).guard("firmware","/XUpgradeActivity;");
    }
    static void dispatch(Code c, String key) {
        String retry = "->retryCount(I)";
        c.guard(key, retry, EXEC);
        int call = c.one(retry);
        c.literal(call,1,0);
        check(call < c.one(EXEC), c.where + ": late retry policy");
    }

    void lighting() {
        for (String owner : List.of(WIFI + "WfDevicesActivity", UI + "device/edit/SetIpActivity")) {
            var c = edit(owner, INIT);
            var off = c.guard("hue", "https://discovery.meethue.com/",GET,EXEC);
            if (owner.startsWith(WIFI)) code(owner,"onResume").require("->discoverServices(");
            else check(off.get(c.one("->discoverServices(")), "LAN discovery gated");
            code(owner,"handleEvent").ordered(GET,EXEC);
        }
        edit("q40","onSuccess").guard("hue","http://");
        for (var pair : Map.of("govee","GoveeActivity","lifx","LifxActivity").entrySet()) {
            String key = pair.getKey(), destination = type(WIFI + pair.getValue());
            var picker = edit("qj0",CLICK);
            var off = picker.guard(key,destination);
            check(off.get(picker.one(type(WIFI + (key.equals("govee") ? "LifxActivity" : "GoveeActivity")))),
                "Vendor gates not independent");
            var bind = edit(WIFI + pair.getValue(),"bindUI");
            bind.literal(bind.one("->setInputType("),1,0x81);
            bind.literal(bind.one("->setSaveEnabled("),1,0);
            var tag = key.equals("govee") ? edit("og","onSuccess") : edit("kp",CLICK);
            tag.guard(key,"vendorSetup", "/LightMsgActivity;");
            tag.ordered("vendorSetup",key,"Ls00;->OooO0oo(", "/LightMsgActivity;");
        }
        var request = edit("ng",CLICK);
        request.guard("govee","developer-api.govee.com",EXEC,"->startActivity(");
        request.ordered("->followRedirects(","->client(","->headers(",EXEC);
        request.literal(request.one("->followRedirects("),1,0);
        edit("og","onError").forbid("AbsCallback;->onError(");
        edit("kp",CLICK).guard("lifx","https://cloud.lifx.com","->startActivity(");
        for (String name : List.of("OooOoO","OooOoO0")) edit(WIFI + "LifxActivity",name);
        for (String owner : List.of("ng","og","kp", WIFI + "GoveeActivity", WIFI + "LifxActivity"))
            for (var m : output.get(type(owner)).getMethods()) if (m.getImplementation() != null)
                new Code(m).forbid("Landroid/util/Log;->","PrintStream;->print","Lll0;->OooO(",
                    "->printStackTrace(", "Ljm0;->OooOoOO(");
        var save = edit(WIFI + "LightMsgActivity", CLICK);
        save.ordered("vendorSetup","->getStringExtra(","govee","lifx",POLICY + "allow(");
        save.guard(null,"/IrSynCodeMsgActivity;");
    }

    void implementsApi(String name, String api) {
        var cls = output.get(type(name));
        check(cls.getInterfaces().contains(type(api)), name + " missing interface " + api);
        for (var m : output.get(type(api)).getVirtualMethods()) {
            var target = method(name,m.toString().split("->", 2)[1]);
            check(target.getImplementation() != null && AccessFlags.PUBLIC.isSet(target.getAccessFlags()) &&
                !AccessFlags.STATIC.isSet(target.getAccessFlags()), "Invalid implementation " + target);
        }
    }

    void backup() {
        String hub = EXT + "StockHub", reply = LOCAL + "HubPort$Reply;";
        code(EXT + "BackupActivity","open").ordered(POLICY + "allow(", "->connected()", "->startActivity(");
        var session = code(EXT + "BackupSession","<init>()V");
        if (session.sites(session.live,type(hub)).isEmpty()) session.ordered("org.local.x2.StockHub","->forName(");
        session.ordered("->getDeclaredConstructor(","->newInstance(");
        code(EXT + "BackupSession","start").require(POLICY + "enabled(");
        check(AccessFlags.PUBLIC.isSet(method(hub,"<init>()V").getAccessFlags()), "StockHub not constructible");
        implementsApi(hub, EXT + "HubPort");
        implementsApi(hub + "$Call", X + "utils/SocketUtils$StateListener");
        check(output.get(type(hub + "$Call")).getSuperclass().equals("Ld60;") &&
            output.get(type(hub + "$Pages")).getSuperclass().equals("Lz90;"), "Wrong transport listener");
        for (String result : List.of("done","failed")) method(EXT + "HubPort$Reply",result + "(Ljava/lang/String;)V");
        code(hub,"identity()Ljava/lang/String;").require("Lp90;->OooO00o:Lq90;", "Lq90;->OooO0Oo:Z",
            "Ld5;->OooO00o:Ls10;", "Ls10;->OooOOOO()Z", "HubBean;->mac:Ljava/lang/String;",
            "HubBean;->hardware_version:I", "HubBean;->firmware_version:I");
        code(hub,"begin").require("->identity()", POLICY + "enabled(");
        code(hub,"read(Ljava/lang/String;I" + reply + ")V").require("->begin(", "PowerStateGets;->get(", "XGets;->get(");
        code(hub,"write(Ljava/lang/String;Ljava/lang/String;" + reply + ")V").ordered("->begin(","$Sets;->encode(");
        code(hub,"sync(" + reply + ")V").ordered("->begin(","SocketUtils;->snyAll(");
        code(hub,"cancel()V").require("->detach(");
        var pages = code(hub + "$Pages","<init>");
        for (String category : List.of("Device","Activity","Codes","Macro","KeyToKey","KeySort","Input")) {
            String getter = X + "backup/get/" + category + "Gets";
            pages.one(type(getter) + "-><init>(");
            implementsApi(getter,X + "backup/get/XGets");
        }
        code(hub + "$Sets","encode").require("X2Frames;->edit(Ljava/util/List;Z)Ljava/util/List;",
            "X2Frames;->input(Ljava/util/List;Ljava/lang/String;)Ljava/util/List;");
    }

    // Legacy 09, 15 and 16: the seed falls through to the stock gate, both failing
    // token-refresh arms navigate to the hub like the stock success path, and no other
    // arm, the success method or the login routing changes.
    void account() {
        var seed = edit(U + "WelcomeActivity", "initData(Landroid/os/Bundle;)V");
        seed.ordered("esp_email", "->getStringSF(", "owner@x2.local", "esp_userid", "x2-local-owner",
            "Altas WelcomeActivity initData ", "Ls10;->OooO0o0(");
        check(seed.sites(seed.live, "->setStringSF(").size() == 2 &&
            seed.sites(seed.live, "->getStringSF(").size() == 1, seed.where + ": wrong seed writes");
        var error = edit("o0OO0O0", "error(I)V");
        check(error.destinations(UI + "net/NetHubActivity").size() == 2,
            error.where + ": expected two offline hub destinations");
        check(error.sites(error.live, "Ls00;->OooO0o0:I").size() == 1,
            error.where + ": expected one re-setup marker");
        error.require("Ls00;->OooO0OO(", "Ls00;->OooO0O0()V", "SetupHubTwoActivity;->OooO0Oo:I",
            "NetTipActivity;->OooO0OO:I", "/SettingActivity;", "DeleteUserAccountActivity;", "/AccountActivity;")
            .forbid("Landroid/net/Uri;->parse(", "->setIntergerSF(", "Landroid/content/Intent;", "->startActivity(");
    }

    void catalogues() {
        String region = TEC + "ChooseRegionActivity";
        added.add(type(CHOOSE) + "->x2MatchReady:Z");
        added.add(type(region) + "->x2InitializedHub:Ljava/lang/String;");
        var lazy = add(CHOOSE,"x2EnsureMatch(Landroid/content/Context;)Z");
        lazy.ordered("->x2MatchReady:Z","KookongSDK;->init(","->x2MatchReady:Z");
        var key = edit(IR + "IrTestKeyActivity", INIT);
        key.ordered(lazy.where, "->getMatchKey(");
        var ee = edit("ee",CLICK);
        for (var c : List.of(ee,edit("o50",CLICK))) {
            c.ordered(lazy.where, "->getAllRemoteIds(");
            check(c.sites(c.live,lazy.where).size() == c.sites(c.live,"->getAllRemoteIds(").size(),
                c.where + ": missing lazy match initializer");
        }
        var regions = edit(region,INIT);
        regions.ordered("->x2InitializedHub:", "RemoteTec;->init(", "->x2InitializedHub:", "->GetSupportedRegion(");
        if (!groups.contains("catalogues")) return;
        adapter();
        key.guard("ir",lazy.where,"->getMatchKey(");
        regions.guard("ir","RemoteTec;->init(","->GetSupportedRegion(");
        for (String picker : List.of("SelectDeviceMethodActivity","SelectDeviceMethod2Activity")) {
            var c = edit(IR + picker,CLICK);
            var off = c.guard("ir","/SelectBrandActivity;", "/ChooseRegionActivity;");
            check(off.get(c.one("/LearnChooseTypeActivity;")), c.where + ": offline learning lost");
        }
        edit(ADD + "SelectDeviceTypeActivity",CLICK).guard("bt","/BtBrandsActivity;","/BtDeviceActivity;");
        var share = edit("h50",CLICK);
        var launch = share.destinations(UI + "share/ShareCodeActivity");
        check(launch.size() == 1 && !share.denied("ir").get(launch.get(0)), "Missing/unguarded share entry");
        fixed(ADD + "bt/BtBrandsActivity",INIT,"bt",url("GETBRANDSBYTYPE"));
        fixed(ADD + "bt/x2/BtDeviceActivity",INIT,"bt",url("GETBT"));
        fixed("oOOO00Oo","OooO00o","bt",url("GETBTCODEID"));
        fixed("d30","OooO00o","ir",url("GETALLBRANDS")).guard("ir",url("GETALLXBRANDS"));
        fixed(IR + "SelectModelActivity",INIT,"ir",url("GETALLMODELS"));
        fixed(IR + "IrTestChooseTypeActivity",INIT,"ir",url("GETTYPESBYBRANDID"));
        fixed(IR + "IrCheckCodeActivity",INIT,"ir","api/decode_keys/",url("GETCODEMSG"));
        fixed(X + "utils/DialogUtils","showTypesDialog","ir",url("GETTYPES"));
        fixed(UI + "share/ShareCodeActivity",INIT,"ir",url("GETTYPES"),url("GETALLBRANDS"));
        var learn = fixed(ADD + "learn/LearnChooseTypeActivity",INIT,"ir",url("GETTYPES"));
        learn.permit(type(EXT + "FeaturePolicy"),"genericName");
        var offline = learn.denied("ir");
        for (String ref : List.of(POLICY + "genericName(", "/TypeBean;-><init>(", "/LearnPowerActivity;", "->finish()V"))
            check(!learn.sites(offline,ref).isEmpty(), "Offline learning missing " + ref);
        check(learn.sites(offline,"->getP(").isEmpty(), "Offline learning invokes presenter");
        for (String name : List.of("GetMasterKey","GetServerTimestamp","GetSupportedBrand","GetSupportedDevice",
                "GetSupportedRegion","InteractiveSearch","PrepareInteractiveSearch","UserRegister")) {
            var c = edit("www/thl/mvp/remotetec/RemoteTec",name).forbid(EXEC);
            c.permit(type(EXT + "Catalogue"),"executeIr");
            c.one(CAT + "executeIr(");
        }
        edit(TEC + "ChooseDeviceTypeActivity",INIT).guard("ir","->GetSupportedDevice(");
        edit(TEC + "ChooseBrandActivity",INIT).guard("ir","->GetSupportedBrand(");
        for (var c : List.of(edit(TEC + "TecTestActivity",INIT),edit(TEC + "TecTestActivity",CLICK),edit("aa0",CLICK)))
            c.guard("ir","RemoteTec;->InteractiveSearch(");
        edit("o50",CLICK).guard("ir","->PrepareInteractiveSearch(");
        edit("o000O00O",CLICK).guard("ir","->GetMasterKey(");
        edit("i20","onSuccess").guard("ir","->GetMasterKey(");
        for (String call : List.of("getAllRemoteIds","groupKeyNotWork","keyIsWorking")) {
            var c = call.equals("keyIsWorking") ? edit("fe",CLICK) : ee;
            String ref = "->" + call + "(";
            check(c.sites(c.live,ref).size() == 2 && c.sites(c.denied("ir"),ref).size() == 1,
                c.where + ": expected only X2 " + call + " gated");
        }
        edit("s10","onSuccess(Ljava/lang/String;Ljava/lang/Object;)V").guard("ir",type(IR + "IrTestKeyActivity"));
        edit("s10","onFail(Ljava/lang/Integer;Ljava/lang/String;)V").denied("ir");
        for (String name : List.of("onError","onMatchedIR","onNextGroupKey","onNotMatchIR")) edit("u2",name).denied("ir");
        origins();
    }

    Code fixed(String owner, String signature, String key, String... endpoints) {
        String wrapper = key.equals("bt") ? "executeBt" : "executeIr";
        var c = edit(owner,signature).forbid(EXEC);
        c.permit(type(EXT + "Catalogue"), wrapper);
        String call = CAT + wrapper + "(";
        c.guard(key,endpoints);
        c.guard(key,call);
        var sites = c.sites(c.live,call);
        check(sites.size() == endpoints.length, c.where + ": wrong number of " + wrapper + " calls");
        for (int i = 0; i < endpoints.length; i++) {
            int source = c.one(endpoints[i]);
            check(source < sites.get(i) && (i == 0 || source > sites.get(i-1)), c.where + ": wrong endpoint order");
        }
        return c;
    }

    void adapter() {
        String cat = EXT + "Catalogue";
        implementsApi(cat,"okhttp3/Interceptor");
        implementsApi(cat,"com/lzy/okgo/callback/Callback");
        for (String wrapper : List.of("executeIr","executeBt")) {
            var c = code(cat,wrapper);
            c.literal(c.one(CAT + "execute("),2,wrapper.equals("executeIr") ? 1 : 3);
        }
        var key = code(cat,"key(I)Ljava/lang/String;");
        int param = method(cat,"key").getImplementation().getRegisterCount()-1;
        for (int kind : List.of(1,3,-1,0,2)) {
            var branches = new HashMap<Integer,Boolean>();
            for (int i = 0; i < key.ops.size(); i++) {
                if (key.op(i) != IF_EQ && key.op(i) != IF_NE) continue;
                var test = (TwoRegisterInstruction)key.ops.get(i);
                int other = test.getRegisterA() == param ? test.getRegisterB() : test.getRegisterA();
                int src = key.source(i,other);
                check(src >= 0 && key.ops.get(src) instanceof NarrowLiteralInstruction, "Unexpected codeType comparison");
                int constant = ((NarrowLiteralInstruction)key.ops.get(src)).getNarrowLiteral();
                branches.put(i, (key.op(i) == IF_EQ) == (kind == constant));
            }
            var path = key.walk(branches);
            check(path.get(key.one("ir")) == (kind == 1) && path.get(key.one("bt")) == (kind == 3),
                "Wrong catalogue origin for codeType " + kind);
        }
        code(cat,"<init>").require("->key(I)", "->feature:");
        code(cat,"active").require(POLICY + "enabled(", "->finish(");
        code(cat,"allowed").require("->feature:",POLICY + "enabled(","->stopped:");
        var run = code(cat,"execute");
        run.ordered("->newBuilder(","->addInterceptor(","->addNetworkInterceptor(","->client(",EXEC);
        run.guard(null,EXEC);
        code(cat,"intercept").ordered("->checkAttempt(","->proceed(");
        code(cat,"checkAttempt").require("->allowed()Z","Ljava/io/IOException;");
        for (String callback : List.of("onSuccess","onCacheSuccess","onError"))
            code(cat,callback).require("->isCanceled(", "->cancel(").guard(null,"Callback;->" + callback + "(");
    }

    void origins() {
        String fill = IR + "IrFillDeviceMsgActivity", fix = EDIT + "FixKeyDialog";
        for (var c : List.of(edit(IR + "IrCheckCodeActivity",CLICK),edit(IR + "IREmitterSettingsEActivity",CLICK),
                edit("oOOO00o0","OooO0O0"),edit(ADD + "bt/BtBrandsActivity","OooOoO0"))) {
            boolean ir = c.where.startsWith("L" + IR);
            c.guard(ir ? "ir" : "bt",type(fill));
            int key = c.one("codeType");
            var put = c.sites(c.live, "Ls00;->OooO0o0(Ljava/lang/String;I)V").stream()
                .filter(i -> c.source(i,arg(c.ops.get(i),1)) == key).toList();
            check(put.size() == 1, c.where + ": missing codeType extra");
            c.literal(put.get(0),2,ir ? 1 : 3);
        }
        var init = code(fill,INIT);
        init.ordered("codeType","->getIntExtra(","->OooO:I");
        String field = type(fix) + "->x2CodeType:I";
        added.add(field);
        var editor = edit(EDIT + "KeyEditActivity",CLICK);
        editor.ordered("DeviceBean;->codeType:I", CAT + "allow(", field);
        editor.guard(null,field);
        for (var c : List.of(edit(fill,CLICK),edit(fix,"onViewCreated"),edit("ee",CLICK))) {
            boolean download = c.where.startsWith(type(fill));
            c.forbid(EXEC);
            c.permit(type(EXT + "Catalogue"),"execute");
            c.guard(null, CAT + "execute(");
            var calls = c.sites(c.live, CAT + "execute(");
            check(calls.size() == (download ? 2 : 1), c.where + ": lost dynamic dispatch");
            for (var call : calls) {
                int origin = c.source(call,arg(c.ops.get(call),2));
                check(origin >= 0 && c.refs.get(origin).equals(download ? type(fill) + "->OooO:I" : field),
                    c.where + ": lost retry origin");
            }
        }
    }
}
