package app.arcgon.patches;

import app.morphe.patcher.extensions.InstructionExtensions;
import app.morphe.patcher.patch.*;
import app.morphe.patcher.util.Document;
import app.morphe.patcher.util.proxy.mutableTypes.*;
import app.morphe.patcher.util.proxy.mutableTypes.encodedValue.MutableStringEncodedValue;
import app.morphe.patcher.util.smali.ExternalLabel;
import com.android.tools.smali.dexlib2.builder.BuilderInstruction;
import com.android.tools.smali.dexlib2.builder.Label;
import com.android.tools.smali.dexlib2.builder.instruction.*;
import com.android.tools.smali.dexlib2.iface.instruction.Instruction;
import com.android.tools.smali.dexlib2.iface.instruction.formats.*;
import com.android.tools.smali.dexlib2.immutable.ImmutableField;
import com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import org.w3c.dom.*;

public final class ArcgonPatch {
    private static final String CLONE_PKG = "company.thebrowser.arc.gecko";
    private static final String MORPHE_PKG = "company.thebrowser.arc.gecko.morphe";

    private ArcgonPatch() {}

    private static Compatibility compat() {
        return new Compatibility("company.thebrowser.arc", "Arc Search", null,
                ApkFileType.APK, Integer.valueOf(0x2404AA), Collections.<String>emptySet(),
                List.of(new AppTarget("1.12.11", Collections.emptyMap(), false, null, null)),
                FormFactor.MOBILE);
    }

    private static InputStream res(String path) {
        InputStream in = ArcgonPatch.class.getClassLoader().getResourceAsStream(path);
        if (in == null) throw new IllegalStateException("Missing bundle resource " + path);
        return in;
    }

    private static List<String[]> index() {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                res("arcgon/index.txt"), StandardCharsets.UTF_8))) {
            List<String[]> out = new ArrayList<>();
            for (String line; (line = r.readLine()) != null;) {
                if (!line.isBlank()) out.add(line.split(" ", 2));
            }
            return out;
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    private static void copyRes(String bundlePath, File dst) {
        try {
            Files.createDirectories(dst.getParentFile().toPath());
            try (InputStream in = res(bundlePath)) {
                Files.copy(in, dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) { throw new RuntimeException(e); }
    }

    @SuppressWarnings("unused")
    public static final Patch arcgonBytecodePatch = PatchKt.bytecodePatch(
            "Arcgon Gecko engine", "GeckoView payload, extension dexes and Arc host hooks.", true,
            def -> {
                def.compatibleWith(compat());
                for (String dex : new String[]{"classes3", "classes4", "classes5", "classes6", "classes7", "helpers"}) {
                    def.extendWith(() -> res("extensions/" + dex + ".mpe"));
                }
                def.execute(ctx -> {
                    applyHooks(ctx);
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });

    @SuppressWarnings("unused")
    public static final Patch arcgonResourcePatch = PatchKt.resourcePatch(
            "Arcgon resources", "Manifest, Gecko services and added resources.", true,
            def -> {
                def.compatibleWith(compat());
                def.execute(ctx -> {
                    // Manifest: additions-only. The bundle carries only the
                    // elements Arcgon adds (queries, features, permissions,
                    // Gecko services, our activities); stock Arc's manifest
                    // stays in place and is edited in situ.
                    try (Document doc = PatchFunctionsKt.document("AndroidManifest.xml");
                         Document src = new Document(res("arcgon/manifest-additions.xml"))) {
                        Element root = doc.getDocumentElement();
                        Element frag = src.getDocumentElement();
                        root.setAttribute("package", CLONE_PKG);
                        root.setAttribute("android:versionCode", "191");
                        root.setAttribute("android:versionName", "1.12.11");
                        // Replace any uses-sdk with ours (29/36).
                        for (Element e : childElements(root, "uses-sdk"))
                            root.removeChild(e);
                        Element sdk = doc.createElement("uses-sdk");
                        sdk.setAttribute("android:minSdkVersion", "29");
                        sdk.setAttribute("android:targetSdkVersion", "36");
                        root.insertBefore(sdk, root.getFirstChild());
                        // Drop stock's dynamic-receiver permission; the
                        // additions fragment carries the clone-named one.
                        for (Element e : childElements(root, null)) {
                            String n = e.getAttribute("android:name");
                            if (n.equals("company.thebrowser.arc.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
                                root.removeChild(e);
                        }
                        Element app = childElements(root, "application").get(0);
                        // Root additions go before <application>, as in the
                        // reference build.
                        Element fragRoot = childElements(frag, "manifest").get(0);
                        for (Element e : childElements(fragRoot, null))
                            root.insertBefore(doc.importNode(e, true), app);
                        Element fragApp = childElements(frag, "application").get(0);
                        for (Element e : childElements(fragApp, null))
                            app.appendChild(doc.importNode(e, true));
                        // Application attribute changes vs stock.
                        app.setAttribute("android:label", "Arcgon");
                        app.setAttribute("android:zygotePreloadName", "org.mozilla.gecko.process.ZygotePreload");
                        app.setAttribute("android:extractNativeLibs", "true");
                        for (Element e : childElements(app, "activity-alias"))
                            if (e.getAttribute("android:label").equals("@string/app_name"))
                                e.setAttribute("android:label", "Arcgon");
                        // Provider authorities derive from the package.
                        for (Element e : childElements(app, "provider")) {
                            String auth = e.getAttribute("android:authorities");
                            if (auth.startsWith("company.thebrowser.arc.")
                                    && !auth.startsWith(CLONE_PKG))
                                e.setAttribute("android:authorities",
                                        CLONE_PKG + auth.substring("company.thebrowser.arc".length()));
                        }
                        // Morphe output gets its own package identity so it
                        // installs alongside the private clone96 build
                        // (company.thebrowser.arc.gecko, different signer)
                        // instead of conflicting with it. Rewrite the
                        // package attribute plus every package-derived
                        // value (custom permission, provider authorities);
                        // Arc class names (company.thebrowser.arc.*) are
                        // untouched. Label distinguishes the two icons.
                        rewriteIdentity(root);
                    }

                    for (String[] e : index()) {
                        if (e[0].equals("R")) {
                            copyRes("arcgon/files/" + e[1], PatchFunctionsKt.resourceFile(e[1], true));
                        } else if (e[0].equals("V")) {
                            mergeValues(e[1]);
                        }
                    }
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });

    private static void rewriteIdentity(Element el) {
        NamedNodeMap attrs = el.getAttributes();
        for (int i = 0; i < attrs.getLength(); i++) {
            Node a = attrs.item(i);
            String v = a.getNodeValue();
            if (v.contains(CLONE_PKG))
                a.setNodeValue(v.replace(CLONE_PKG, MORPHE_PKG));
            else if (a.getNodeName().equals("android:label") && v.equals("Arcgon"))
                a.setNodeValue("Arcgon Morphe");
        }
        NodeList kids = el.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++)
            if (kids.item(i) instanceof Element child) rewriteIdentity(child);
    }

    private static void mergeValues(String path) {
        // Installed split APKs may not carry every locale values file the
        // antisplit has (e.g. values-es-rUS absent when only the en language
        // split is delivered); Document(path) then throws FileNotFound.
        // Create the file from the added entries alone in that case: the
        // stock entries for that locale were never on the device either.
        // (Existence cannot be probed via resourceFile: decoding is lazy,
        // so present-but-undecoded files do not exist on disk yet.)
        Document opened;
        try {
            opened = PatchFunctionsKt.document(path);
        } catch (Exception e) {
            // PatchException extends Exception and is sneaky-thrown by Kotlin.
            for (Throwable c = e; c != null; c = c.getCause()) {
                if (c instanceof FileNotFoundException) {
                    copyRes("arcgon/files/" + path,
                            PatchFunctionsKt.resourceFile(path, true));
                    return;
                }
            }
            throw new RuntimeException(e);
        }
        try (Document doc = opened;
             Document src = new Document(res("arcgon/files/" + path))) {
            Element root = doc.getDocumentElement();
            Map<String, Element> existing = new HashMap<>();
            NodeList kids = root.getChildNodes();
            for (int i = 0; i < kids.getLength(); i++) {
                if (kids.item(i) instanceof Element el && el.hasAttribute("name"))
                    existing.put(el.getTagName() + "/" + el.getAttribute("type") + "/" + el.getAttribute("name"), el);
            }
            NodeList skids = src.getDocumentElement().getChildNodes();
            for (int i = 0; i < skids.getLength(); i++) {
                if (!(skids.item(i) instanceof Element el)) continue;
                String key = el.getTagName() + "/" + el.getAttribute("type") + "/" + el.getAttribute("name");
                Element old = existing.get(key);
                Node imported = doc.importNode(el, true);
                if (old != null) root.replaceChild(imported, old);
                else root.appendChild(imported);
            }
        }
    }

    @SuppressWarnings("unused")
    public static final Patch arcgonRawPatch = PatchKt.rawResourcePatch(
            "Arcgon native libraries", "Gecko native libraries, omni.ja and built-in extension assets.", true,
            def -> {
                def.compatibleWith(compat());
                def.execute(ctx -> {
                    for (String[] e : index()) {
                        if (e[0].equals("F"))
                            copyRes("arcgon/files/" + e[1], PatchFunctionsKt.resourceFile(e[1], true));
                    }
                    return Unit.INSTANCE;
                });
                return Unit.INSTANCE;
            });

    private static List<Element> childElements(Element parent, String tag) {
        List<Element> out = new ArrayList<>();
        NodeList kids = parent.getChildNodes();
        for (int i = 0; i < kids.getLength(); i++)
            if (kids.item(i) instanceof Element e && (tag == null || e.getTagName().equals(tag)))
                out.add(e);
        return out;
    }

    // ---- Instruction-level host hooks (arcgon/hooks.txt) ----
    // Only Arcgon's inserted/replaced instructions ship in the bundle,
    // anchored by class + method signature + instruction index + expected
    // opcode against stock Arc 1.12.11. No Arc class bodies are carried.

    private static final class HookOp {
        String kind; int index; int count; String expect;
        List<String> smali = new ArrayList<>();
        List<int[]> retargets = new ArrayList<>();
        Map<String, Integer> labels = new LinkedHashMap<>();
    }

    private static final class HookMethod {
        String sig; int registers;
        List<HookOp> ops = new ArrayList<>();
    }

    private static void applyHooks(BytecodePatchContext ctx) {
        List<String> lines;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                res("arcgon/hooks.txt"), StandardCharsets.UTF_8))) {
            lines = r.lines().toList();
        } catch (IOException e) { throw new RuntimeException(e); }

        MutableClass cls = null;
        HookMethod method = null;
        HookOp op = null;
        Map<String, Integer> pendingLabels = new LinkedHashMap<>();
        List<int[]> pendingRetargets = new ArrayList<>();
        int applied = 0;
        for (String line : lines) {
            if (line.isBlank() || line.startsWith("#")) continue;
            if (op != null) {
                if (line.equals("end")) {
                    applyOp(cls, method, op);
                    applied++;
                    op = null;
                } else {
                    op.smali.add(line.strip());
                }
                continue;
            }
            String[] parts = line.split(" ", 2);
            switch (parts[0]) {
                case "class" -> { flushMethod(cls, method); method = null;
                        cls = ctx.mutableClassDefBy(parts[1]); }
                case "unfinal" -> cls.setAccessFlags(cls.getAccessFlags() & ~0x10);
                case "field" -> {
                    String[] f = line.split(" ");
                    int flags = 0;
                    for (int i = 1; i < f.length - 2; i++)
                        flags |= switch (f[i]) {
                            case "public" -> 0x1; case "private" -> 0x2;
                            case "protected" -> 0x4; case "static" -> 0x8;
                            case "final" -> 0x10; case "synthetic" -> 0x1000;
                            default -> throw new IllegalStateException("field flag " + f[i]);
                        };
                    cls.getInstanceFields().add(new MutableField(new ImmutableField(
                            cls.getType(), f[f.length - 2], f[f.length - 1], flags,
                            null, List.of(), Set.of())));
                }
                case "annotation" -> {
                    // annotation name(proto)ret Ltype; element value
                    String[] f = line.split(" ");
                    MutableMethod m = findMethod(cls, f[1]);
                    for (MutableAnnotation a : m.getAnnotations()) {
                        if (!a.getType().equals(f[2])) continue;
                        for (MutableAnnotationElement e : a.getElements())
                            if (e.getName().equals(f[3]))
                                e.setValue(new MutableStringEncodedValue(
                                        new ImmutableStringEncodedValue(f[4])));
                    }
                }
                case "method" -> { flushMethod(cls, method);
                        method = new HookMethod(); method.sig = parts[1]; }
                case "registers" -> method.registers = Integer.parseInt(parts[1]);
                case "retarget" -> {
                    String[] f = line.split(" ");
                    pendingRetargets.add(new int[]{Integer.parseInt(f[1]), Integer.parseInt(f[2])});
                }
                case "label" -> {
                    String[] f = line.split(" ");
                    pendingLabels.put(f[1], Integer.parseInt(f[2]));
                }
                case "insert", "replace", "delete" -> {
                    String[] f = line.split(" ");
                    op = new HookOp();
                    op.kind = f[0];
                    op.index = Integer.parseInt(f[1]);
                    if (f[0].equals("insert")) {
                        op.count = 0;
                        op.expect = f[3];
                    } else {
                        op.count = Integer.parseInt(f[2]);
                        op.expect = f[4];
                    }
                    op.labels.putAll(pendingLabels);
                    pendingLabels.clear();
                    op.retargets.addAll(pendingRetargets);
                    pendingRetargets.clear();
                    if (f[0].equals("delete")) {
                        applyOp(cls, method, op);
                        applied++;
                        op = null;
                    }
                }
                default -> throw new IllegalStateException("hooks.txt: " + line);
            }
        }
        flushMethod(cls, method);
        if (applied == 0) throw new IllegalStateException("No hook ops applied");
    }

    // Registers must grow before any op in the method is applied, and the
    // original instruction objects (label targets) are captured first.
    private static final Map<HookMethod, MutableMethod> RESOLVED = new IdentityHashMap<>();
    private static final Map<HookMethod, List<Instruction>> ORIGINALS = new IdentityHashMap<>();
    private static final Map<HookMethod, Integer> DELTAS = new IdentityHashMap<>();

    private static void flushMethod(MutableClass cls, HookMethod method) {
        // Ops apply eagerly in file order; nothing deferred.
    }

    private static MutableMethod resolve(MutableClass cls, HookMethod method) {
        MutableMethod m = RESOLVED.get(method);
        if (m == null) {
            String sig = method.sig;
            String nameProto = sig.substring(sig.lastIndexOf(' ', sig.indexOf('(')) + 1);
            m = findMethod(cls, nameProto);
            if (method.registers > 0)
                m.addRegistersBeforeParameters$morphe_patcher(method.registers);
            List<Instruction> orig = new ArrayList<>();
            for (Instruction insn : m.getImplementation().getInstructions()) orig.add(insn);
            ORIGINALS.put(method, orig);
            DELTAS.put(method, 0);
            RESOLVED.put(method, m);
        }
        return m;
    }

    private static void applyOp(MutableClass cls, HookMethod method, HookOp op) {
        MutableMethod m = resolve(cls, method);
        int delta = DELTAS.get(method);
        int index = op.index + delta;
        List<? extends Instruction> current = m.getImplementation().getInstructions();
        if (!op.expect.equals("END")) {
            String actual = current.get(index).getOpcode().name;
            if (!actual.equals(op.expect))
                throw new IllegalStateException("Hook anchor mismatch in " + cls.getType()
                        + " " + method.sig + " @" + op.index + ": expected "
                        + op.expect + " got " + actual);
        }
        InstructionExtensions ext = InstructionExtensions.INSTANCE;
        if (!op.smali.isEmpty()) {
            List<Instruction> orig = ORIGINALS.get(method);
            ExternalLabel[] labels = op.labels.entrySet().stream()
                    .map(e -> new ExternalLabel(e.getKey(), orig.get(e.getValue())))
                    .toArray(ExternalLabel[]::new);
            if (op.count > 0) {
                // replaceInstructions keeps branch labels that targeted the
                // replaced instruction on the first new instruction;
                // remove+add would move them to the following instruction.
                if (labels.length > 0)
                    throw new IllegalStateException("replace with external labels unsupported");
                ext.replaceInstruction(m, index, op.smali.get(0));
                if (op.count > 1)
                    ext.removeInstructions(m, index + 1, op.count - 1);
                if (op.smali.size() > 1)
                    ext.addInstructions(m, index + 1,
                            String.join("\n", op.smali.subList(1, op.smali.size())));
            } else {
                ext.addInstructions(m, index, String.join("\n", op.smali), labels);
                // Branches that targeted a label at the insertion point and
                // must land on the first inserted instruction (the label
                // itself stays on the original instruction, which other
                // branches may still target).
                for (int[] rt : op.retargets) {
                    int branchIndex = rt[0] + (rt[0] >= op.index ? delta + op.smali.size() : delta);
                    var impl = m.getImplementation();
                    Label target = impl.getInstructions().get(index).getLocation().addNewLabel();
                    Instruction old = impl.getInstructions().get(branchIndex);
                    BuilderInstruction replacement;
                    if (old instanceof Instruction21t o)
                        replacement = new BuilderInstruction21t(o.getOpcode(), o.getRegisterA(), target);
                    else if (old instanceof Instruction22t o)
                        replacement = new BuilderInstruction22t(o.getOpcode(), o.getRegisterA(), o.getRegisterB(), target);
                    else if (old instanceof Instruction10t o)
                        replacement = new BuilderInstruction10t(o.getOpcode(), target);
                    else if (old instanceof Instruction20t o)
                        replacement = new BuilderInstruction20t(o.getOpcode(), target);
                    else if (old instanceof Instruction30t o)
                        replacement = new BuilderInstruction30t(o.getOpcode(), target);
                    else
                        throw new IllegalStateException("retarget format " + old.getOpcode());
                    impl.replaceInstruction(branchIndex, replacement);
                }
            }
        } else if (op.count > 0) {
            ext.removeInstructions(m, index, op.count);
        }
        DELTAS.put(method, delta + op.smali.size() - op.count);
    }

    private static MutableMethod findMethod(MutableClass cls, String nameProtoRet) {
        int lp = nameProtoRet.indexOf('(');
        int rp = nameProtoRet.indexOf(')');
        String name = nameProtoRet.substring(0, lp);
        String ret = nameProtoRet.substring(rp + 1);
        List<String> params = parseProto(nameProtoRet.substring(lp + 1, rp));
        for (MutableMethod m : cls.getMethods()) {
            if (!m.getName().equals(name) || !m.getReturnType().equals(ret)) continue;
            List<String> mp = new ArrayList<>();
            for (CharSequence p : m.getParameterTypes()) mp.add(p.toString());
            if (mp.equals(params)) return m;
        }
        throw new IllegalStateException("Method not found: " + cls.getType() + " " + nameProtoRet);
    }

    private static List<String> parseProto(String proto) {
        List<String> out = new ArrayList<>();
        for (int i = 0; i < proto.length();) {
            int start = i;
            while (proto.charAt(i) == '[') i++;
            if (proto.charAt(i) == 'L') i = proto.indexOf(';', i) + 1;
            else i++;
            out.add(proto.substring(start, i));
        }
        return out;
    }
}
