package app.morphe.scripts;

import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import java.io.*;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.*;

/** Automated Google Photos Toolkit Obfuscation Aligner scanning target APKs via dexlib2. */
public class ToolkitAligner {
    public static class AlignmentResult {
        public String apkVersion = "Unknown", serviceLocatorClass = "cdhf", serviceLocatorMethod = "e";
        public String taskRunnerClass = "bcpr", taskRunnerSyncMethod = "c", addMediaToAlbumBuilderClass = "pdd", addMediaToEnvelopeBuilderClass = "aphh";
        public String privateAlbumRemoveClass = "pcw", privateAlbumRemoveMethod = "i", marsCollectionClass = "ammr";
        public String[] marsRemoveConfig = {"okp", "bcpt", "mo", "tbw", "s"};
        public String trashCollectionClass = "bmrd", trashFactoryClass = "bmqw", trashFactoryMethod = "b", keysCollectionClass = "qhs", keysCollectionMethod = "f", keysCollectionBuilder = "qhr";
        public String coreMediaLoaderClass = "zgu", coreMediaLoaderMethod = "B", featuresRequestBuilderClass = "zev", featuresRequestClass = "zex";
        public String dedupKeyFeatureClass = "acdt", remoteMediaKeyFeatureClass = "nrm", actionFlusherClass = "arfq";
        public String archiveServiceClass = "shd", archiveServiceMethod = "a", archiveBuilderClass = "rsv", archiveActionClass = "rsw";
        public String moveToTrashActionClass = "bgqg", glideSingletonClass = "mpa", remoteMediaModelClass = "anof", remoteMediaOptionsClass = "anog";
    }

    private static String simple(String t) {
        if (t == null) return "";
        String f = (t.startsWith("L") && t.endsWith(";")) ? t.substring(1, t.length() - 1).replace('/', '.') : t;
        int i = f.lastIndexOf('.');
        return i >= 0 ? f.substring(i + 1) : f;
    }

    private static <T extends Reference> List<T> refs(Method m, Class<T> cls) {
        List<T> out = new ArrayList<>();
        if (m.getImplementation() != null)
            for (Instruction i : m.getImplementation().getInstructions())
                if (i instanceof ReferenceInstruction && cls.isInstance(((ReferenceInstruction) i).getReference()))
                    out.add(cls.cast(((ReferenceInstruction) i).getReference()));
        return out;
    }

    private static boolean hasStr(Method m, String s, boolean exact) {
        for (StringReference r : refs(m, StringReference.class))
            if (exact ? r.getString().equals(s) : r.getString().contains(s)) return true;
        return false;
    }

    private static boolean paramsAre(List<?> params, String... exp) {
        if (params.size() != exp.length) return false;
        for (int i = 0; i < exp.length; i++) {
            String p = params.get(i) instanceof MethodParameter ? ((MethodParameter) params.get(i)).getType() : params.get(i).toString();
            if (!p.equals(exp[i])) return false;
        }
        return true;
    }

    private static Set<String> allInterfaces(String iface, Map<String, ClassDef> map) {
        Set<String> res = new LinkedHashSet<>();
        for (Queue<String> q = new LinkedList<>(List.of(iface)); !q.isEmpty();) {
            String c = q.poll();
            if (res.add(c) && map.containsKey(c)) q.addAll(map.get(c).getInterfaces());
        }
        return res;
    }

    public static String extractVersionName(File apk) {
        try (ZipFile zf = new ZipFile(apk)) {
            ZipEntry ze = zf.getEntry("AndroidManifest.xml");
            if (ze != null) try (InputStream is = zf.getInputStream(ze)) {
                ByteBuffer buf = ByteBuffer.wrap(is.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
                buf.position(16); int count = buf.getInt(); buf.getInt();
                boolean utf8 = (buf.getInt() & 256) != 0; int base = 8 + buf.getInt(); buf.getInt();
                int[] offs = new int[count]; for (int i = 0; i < count; i++) offs[i] = buf.getInt();
                for (int i = 0; i < count; i++) {
                    buf.position(base + offs[i]);
                    String s;
                    if (utf8) {
                        if (((buf.get() & 0xFF) & 0x80) != 0) buf.get();
                        int l2 = buf.get() & 0xFF; if ((l2 & 0x80) != 0) l2 = ((l2 & 0x7F) << 8) | (buf.get() & 0xFF);
                        byte[] b = new byte[l2]; buf.get(b); s = new String(b, "UTF-8");
                    } else {
                        int l = buf.getShort() & 0xFFFF; if ((l & 0x8000) != 0) l = ((l & 0x7FFF) << 16) | (buf.getShort() & 0xFFFF);
                        char[] c = new char[l]; for (int j = 0; j < l; j++) c[j] = buf.getChar(); s = new String(c);
                    }
                    if (s.matches("^\\d+\\.\\d+\\.\\d+\\.\\d+$")) return s;
                }
            }
        } catch (Throwable ignored) {}
        var m = java.util.regex.Pattern.compile("(\\d+\\.\\d+\\.\\d+\\.\\d+)").matcher(apk.getName());
        return m.find() ? m.group(1) : "Unknown";
    }

    public static AlignmentResult alignApk(File apk) throws Exception {
        AlignmentResult res = new AlignmentResult();
        res.apkVersion = extractVersionName(apk);
        MultiDexContainer<? extends DexFile> container = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault());
        Map<String, ClassDef> allClasses = new HashMap<>();
        List<ClassDef> classList = new ArrayList<>();
        for (String name : container.getDexEntryNames())
            for (ClassDef cd : container.getEntry(name).getDexFile().getClasses()) { allClasses.put(cd.getType(), cd); classList.add(cd); }
        System.out.printf("Morphe Toolkit Aligner: %s (Photos %s, %d classes)%n", apk.getName(), res.apkVersion, classList.size());

        for (ClassDef cd : classList) if (!cd.getType().startsWith("Lapp/morphe")) for (Method m : cd.getMethods())
            if (m.getName().equals("e") && m.getReturnType().equals("Ljava/lang/Object;") && paramsAre(m.getParameters(), "Landroid/content/Context;", "Ljava/lang/Class;")) {
                res.serviceLocatorClass = simple(cd.getType()); res.serviceLocatorMethod = m.getName();
            }
        ClassDef alb = allClasses.get("Lcom/google/android/apps/photos/album/tasks/AddMediaToAlbumTask;");
        if (alb != null) for (Method m : alb.getMethods()) if (m.getName().equals("<init>") && m.getParameters().size() == 1) res.addMediaToAlbumBuilderClass = simple(m.getParameters().get(0).getType());
        ClassDef env = allClasses.getOrDefault("Lcom/google/android/apps/photos/envelope/addmedia/AddMediaToEnvelopeTask;", allClasses.get("Lcom/google/android/apps/photos/envelope/tasks/AddMediaToEnvelopeTask;"));
        if (env != null) for (Method m : env.getMethods()) if (m.getName().equals("<init>") && m.getParameters().size() == 1) res.addMediaToEnvelopeBuilderClass = simple(m.getParameters().get(0).getType());

        ClassDef tw = allClasses.get("Lcom/google/android/apps/photos/trash/MoveToTrashActionWrapper;");
        if (tw != null) {
            String svc = null;
            for (Method m : tw.getMethods()) if (m.getName().equals("a") && m.getParameters().size() == 1)
                for (MethodReference mr : refs(m, MethodReference.class)) if (mr.getParameterTypes().size() == 5 && mr.getParameterTypes().get(0).equals("I") && mr.getParameterTypes().get(1).equals("Ljava/util/Collection;")) svc = mr.getDefiningClass();
            if (svc != null) for (ClassDef cd : classList) if (cd.getInterfaces().contains(svc))
                for (Method m : cd.getMethods()) for (MethodReference mr : refs(m, MethodReference.class))
                    if (mr.getParameterTypes().size() == 6 && mr.getParameterTypes().get(0).equals("I") && mr.getParameterTypes().get(1).equals("Ljava/util/Collection;")) res.moveToTrashActionClass = simple(mr.getDefiningClass());
        }
        ClassDef upd = allClasses.get("Lcom/google/android/apps/photos/folderstatus/mixin/UpdateFolderStatusTask;");
        if (upd != null) for (Method m : upd.getMethods()) for (MethodReference mr : refs(m, MethodReference.class))
            if (mr.getParameterTypes().size() == 2 && mr.getParameterTypes().get(0).equals("Landroid/content/Context;")) { res.taskRunnerClass = simple(mr.getDefiningClass()); res.taskRunnerSyncMethod = mr.getName(); }

        String mediaIface = "Lbypn;", featIface = "Lbypk;";
        for (ClassDef cd : classList) for (Method m : cd.getMethods())
            if (m.getName().equals("e") && m.getParameters().isEmpty() && m.getReturnType().equals("Ljava/lang/String;") && hasStr(m, "com.google.android.apps.photos.trash.data.TrashCore", true))
                for (String ifc : cd.getInterfaces()) if (!ifc.startsWith("Landroid/")) { mediaIface = ifc; break; }
        for (String ifc : allInterfaces(mediaIface, allClasses)) {
            ClassDef cd = allClasses.get(ifc);
            if (cd != null) for (Method m : cd.getMethods()) if (m.getName().equals("b") && paramsAre(m.getParameters(), "Ljava/lang/Class;")) featIface = m.getReturnType();
        }

        for (ClassDef cd : classList) if (cd.getInterfaces().contains(mediaIface) || cd.getInterfaces().contains("Lbypn;")) for (Method m : cd.getMethods()) {
            if (m.getName().equals("e") && m.getParameters().isEmpty() && m.getReturnType().equals("Ljava/lang/String;") && cd.getMethods().stream().anyMatch(c -> c.getName().equals("<init>") && paramsAre(c.getParameters(), "I"))) {
                if (hasStr(m, "com.google.android.apps.photos.mars.data.core", true)) res.marsCollectionClass = simple(cd.getType());
                if (hasStr(m, "com.google.android.apps.photos.trash.data.TrashCore", true)) res.trashCollectionClass = simple(cd.getType());
            }
            if (Modifier.isStatic(m.getAccessFlags()) && (m.getReturnType().equals(mediaIface) || m.getReturnType().equals("Lbypn;")) && m.getParameters().size() == 2
                && m.getParameters().get(0).getType().equals("I") && (m.getParameters().get(1).getType().equals("Ljava/util/List;") || m.getParameters().get(1).getType().equals("Ljava/util/Collection;"))) {
                res.keysCollectionClass = simple(cd.getType()); res.keysCollectionMethod = m.getName();
                for (Method c : cd.getMethods()) if (c.getName().equals("<init>") && c.getParameters().size() == 1 && !c.getParameters().get(0).getType().equals("Landroid/os/Parcel;")) res.keysCollectionBuilder = simple(c.getParameters().get(0).getType());
            }
        }

        for (ClassDef cd : classList) {
            if (cd.getType().length() <= 8) for (Method m : cd.getMethods()) if (Modifier.isStatic(m.getAccessFlags()) && m.getReturnType().equals("Ljava/util/List;")
                && m.getParameters().size() == 3 && m.getParameters().get(0).getType().equals("Landroid/content/Context;") && !m.getParameters().get(2).getType().startsWith("Ljava/")
                && (m.getParameters().get(1).getType().equals(mediaIface) || m.getParameters().get(1).getType().equals("Lbypn;") || m.getParameters().get(1).getType().equals("Lzgq;"))) {
                String reqT = m.getParameters().get(2).getType();
                if (allClasses.get(reqT) != null && allClasses.get(reqT).getInterfaces().contains("Landroid/os/Parcelable;")) {
                    res.coreMediaLoaderClass = simple(cd.getType()); res.coreMediaLoaderMethod = m.getName(); res.featuresRequestClass = simple(reqT);
                    for (ClassDef bc : classList) if (bc.getType().length() <= 8 && bc.getMethods().stream().anyMatch(x -> x.getName().equals("<init>") && paramsAre(x.getParameters(), "Z"))
                        && bc.getMethods().stream().anyMatch(x -> x.getName().equals("a") && x.getParameters().isEmpty() && x.getReturnType().equals(reqT))) res.featuresRequestBuilderClass = simple(bc.getType());
                }
            }
            if (cd.getInterfaces().contains(featIface) || cd.getInterfaces().contains("Lbypk;")) for (Method m : cd.getMethods()) if (m.getName().equals("toString")) {
                if (hasStr(m, "DedupKeyFeature", false)) res.dedupKeyFeatureClass = simple(cd.getType());
                if (hasStr(m, "CloudKeyFeature", false)) res.remoteMediaKeyFeatureClass = simple(cd.getType());
            }
            if (!cd.getType().startsWith("Lapp/morphe")) for (Method m : cd.getMethods()) {
                if (m.getParameters().size() == 3 && m.getParameters().get(0).getType().equals("I") && hasStr(m, "RemoveMediaFromPrivateAlbumTask", true)
                    && (m.getParameters().get(2).getType().equals("Ljava/util/List;") || m.getParameters().get(2).getType().equals("Ljava/util/Collection;"))) {
                    res.privateAlbumRemoveClass = simple(cd.getType()); res.privateAlbumRemoveMethod = m.getName();
                }
                if (hasStr(m, "mars_remove_result", true)) {
                    String arg = null, enC = null, enF = null, bC = null, bM = null;
                    for (MethodReference mr : refs(m, MethodReference.class)) {
                        if (mr.getName().equals("<init>") && paramsAre(mr.getParameterTypes(), "Ljava/lang/Object;", "I", "I")) arg = simple(mr.getDefiningClass());
                        else if (mr.getParameterTypes().size() == 4 && mr.getParameterTypes().get(0).equals("Ljava/lang/String;") && mr.getParameterTypes().get(2).equals("Ljava/lang/String;")) { bC = simple(mr.getDefiningClass()); bM = mr.getName(); }
                    }
                    for (FieldReference fr : refs(m, FieldReference.class)) if (fr.getType().startsWith("L") && fr.getType().equals(fr.getDefiningClass())) { enC = simple(fr.getDefiningClass()); enF = fr.getName(); }
                    if (arg != null && enC != null && bC != null) res.marsRemoveConfig = new String[]{arg, enC, enF, bC, bM};
                }
            }
            if (cd.getType().length() <= 8 && cd.getMethods().stream().anyMatch(x -> x.getName().equals("<init>") && paramsAre(x.getParameters(), "I", "J"))
                && cd.getMethods().stream().anyMatch(x -> x.getName().equals("a") && paramsAre(x.getParameters(), "Landroid/content/Context;"))) res.actionFlusherClass = simple(cd.getType());
            if (cd.getMethods().stream().anyMatch(m -> hasStr(m, "UndoableSetArchiveStateAction", false)))
                for (Method m : cd.getMethods()) if (m.getName().equals("g") && m.getParameters().size() == 2)
                    for (MethodReference mr : refs(m, MethodReference.class)) if (mr.getName().equals("<init>") && mr.getParameterTypes().size() == 5 && mr.getParameterTypes().get(0).equals("I") && mr.getParameterTypes().get(1).equals("Z"))
                        if (allClasses.get(mr.getDefiningClass()) != null) for (Method rm : allClasses.get(mr.getDefiningClass()).getMethods()) if (rm.getName().equals("h"))
                            for (MethodReference r2 : refs(rm, MethodReference.class)) if (r2.getName().equals("a") && r2.getParameterTypes().size() == 4 && r2.getParameterTypes().get(0).equals("I") && r2.getParameterTypes().get(2).equals("Z")) {
                                res.archiveServiceClass = simple(r2.getDefiningClass()); res.archiveServiceMethod = r2.getName();
                            }
            if (cd.getMethods().stream().anyMatch(m -> m.getName().equals("i") && m.getParameters().isEmpty() && hasStr(m, "com.google.android.apps.photos.archive.actions.archive-state-action", true))) {
                res.archiveActionClass = simple(cd.getType());
                for (Method c : cd.getMethods()) if (c.getName().equals("<init>") && c.getParameters().size() == 1) res.archiveBuilderClass = simple(c.getParameters().get(0).getType());
            }
            for (Method m : cd.getMethods()) if (m.getName().equals("toString") && hasStr(m, "RemoteMediaModel", false))
                for (Method c : cd.getMethods()) if (c.getName().equals("<init>") && c.getParameters().size() == 3 && c.getParameters().get(0).getType().equals("Ljava/lang/String;") && c.getParameters().get(1).getType().equals("I") && c.getParameters().get(2).getType().startsWith("L")) {
                    res.remoteMediaModelClass = simple(cd.getType()); res.remoteMediaOptionsClass = simple(c.getParameters().get(2).getType());
                }
        }

        String trashDesc = "L" + res.trashCollectionClass.replace('.', '/') + ";";
        if (allClasses.containsKey(trashDesc)) for (ClassDef cd : classList) if (cd.getType().length() <= 8)
            for (Method m : cd.getMethods()) if (Modifier.isStatic(m.getAccessFlags()) && paramsAre(m.getParameters(), "I") && refs(m, MethodReference.class).stream().anyMatch(r -> r.getName().equals("<init>") && r.getDefiningClass().equals(trashDesc))) {
                res.trashFactoryClass = simple(cd.getType()); res.trashFactoryMethod = m.getName();
            }
        for (ClassDef cd : classList) for (Method m : cd.getMethods()) if (hasStr(m, "You cannot start a load on a null Context", true)) {
            String rc = cd.getType(), rm = m.getName(), rt = m.getReturnType();
            for (ClassDef c2 : classList) if (!c2.getType().equals(rc)) for (Method m2 : c2.getMethods())
                if (Modifier.isStatic(m2.getAccessFlags()) && paramsAre(m2.getParameters(), "Landroid/content/Context;") && m2.getReturnType().equals(rt)
                    && refs(m2, MethodReference.class).stream().anyMatch(r -> r.getDefiningClass().equals(rc) && r.getName().equals(rm))) { res.glideSingletonClass = simple(c2.getType()); return res; }
        }
        return res;
    }

    private static String arr(String first, String... others) {
        Set<String> set = new LinkedHashSet<>(); if (first != null && !first.isEmpty()) set.add(first);
        for (String o : others) if (o != null && !o.isEmpty()) set.add(o);
        return "{\"" + String.join("\", \"", set) + "\"}";
    }

    public static void generateMappingsFile(AlignmentResult r, File targetFile) throws Exception {
        String mc = arr(r.marsRemoveConfig[0], r.marsRemoveConfig[1], r.marsRemoveConfig[2], r.marsRemoveConfig[3], r.marsRemoveConfig[4]);
        String out = String.join("\n",
            "package app.morphe.extension.shared.patches.toolkit;", "",
            "/** Auto-generated mappings for Google Photos " + r.apkVersion + ". */",
            "public final class ToolkitMappings {",
            "    public static final String TARGET_VERSION = \"" + r.apkVersion + "\";",
            "    public static final String SERVICE_LOCATOR_CLASS = \"" + r.serviceLocatorClass + "\", SERVICE_LOCATOR_METHOD = \"" + r.serviceLocatorMethod + "\";",
            "    public static final String[] SERVICE_LOCATOR_CLASSES = " + arr(r.serviceLocatorClass, "cbyf", "bzoq", "bxoe") + ";",
            "    public static final String TASK_RUNNER_CLASS = \"" + r.taskRunnerClass + "\", TASK_RUNNER_SYNC_METHOD = \"" + r.taskRunnerSyncMethod + "\";",
            "    public static final String[] TASK_RUNNER_CLASSES = " + arr(r.taskRunnerClass, "bsyv", "bztw", "cbsq", "cagl", "cant", "bxue") + ";",
            "    public static final String ADD_MEDIA_TO_ALBUM_BUILDER_CLASS = \"" + r.addMediaToAlbumBuilderClass + "\", ADD_MEDIA_TO_ENVELOPE_BUILDER_CLASS = \"" + r.addMediaToEnvelopeBuilderClass + "\";",
            "    public static final String[] ADD_MEDIA_TO_ALBUM_BUILDER_CLASSES = " + arr(r.addMediaToAlbumBuilderClass, "orw", "otz", "orn", "ovo", "mtl", "mqw") + ";",
            "    public static final String[] ADD_MEDIA_TO_ENVELOPE_BUILDER_CLASSES = " + arr(r.addMediaToEnvelopeBuilderClass, "aphh", "apfz", "apjt", "amwa") + ";",
            "    public static final String PRIVATE_ALBUM_REMOVE_CLASS = \"" + r.privateAlbumRemoveClass + "\", PRIVATE_ALBUM_REMOVE_METHOD = \"" + r.privateAlbumRemoveMethod + "\";",
            "    public static final String[] PRIVATE_ALBUM_REMOVE_CLASSES = " + arr(r.privateAlbumRemoveClass, "oqm", "osi", "iyo") + ";",
            "    public static final String[] MARS_REMOVE_CONFIG_CURRENT = " + mc + ";",
            "    public static final String[][] MARS_REMOVE_CONFIGS = { " + mc + ", {\"oac\", \"bbuk\", \"ms\", \"ssk\", \"l\"}, {\"odi\", \"bdft\", \"ms\", \"stk\", \"s\"}, {\"oax\", \"bbzi\", \"ms\", \"sgz\", \"n\"}, {\"ofl\", \"bcdu\", \"ms\", \"tfb\", \"p\"}, {\"mbj\", \"azlk\", \"mu\", \"rga\", \"l\"} };",
            "    public static final String MARS_COLLECTION_CLASS = \"" + r.marsCollectionClass + "\", TRASH_COLLECTION_CLASS = \"" + r.trashCollectionClass + "\", TRASH_FACTORY_CLASS = \"" + r.trashFactoryClass + "\", TRASH_FACTORY_METHOD = \"" + r.trashFactoryMethod + "\";",
            "    public static final String[] MARS_COLLECTION_CLASSES = " + arr(r.marsCollectionClass, "ammr", "alrk", "alsd", "alqt", "alww", "ajhx") + ";",
            "    public static final String[][] TRASH_FACTORIES = { {\"" + r.trashFactoryClass + "\", \"" + r.trashFactoryMethod + "\"}, {\"bliu\", \"b\"}, {\"bnew\", \"b\"}, {\"blvo\", \"b\"}, {\"bmcu\", \"b\"}, {\"bjjo\", \"b\"} };",
            "    public static final String[] TRASH_COLLECTION_CLASSES = " + arr(r.trashCollectionClass, r.trashFactoryClass, "bmrd", "bmqw", "blja", "bliu", "bnew", "blvo", "bmcu", "bjjo", "bjjq") + ";",
            "    public static final String KEYS_COLLECTION_CLASS = \"" + r.keysCollectionClass + "\", KEYS_COLLECTION_METHOD = \"" + r.keysCollectionMethod + "\", KEYS_COLLECTION_BUILDER = \"" + r.keysCollectionBuilder + "\";",
            "    public static final String[][] KEYS_COLLECTION_FACTORIES = { {\"" + r.keysCollectionClass + "\", \"" + r.keysCollectionMethod + "\"}, {\"qhs\", \"f\"}, {\"pti\", \"f\"}, {\"pyk\", \"f\"}, {\"pvv\", \"f\"}, {\"pzv\", \"f\"}, {\"num\", \"f\"} };",
            "    public static final String[] KEYS_COLLECTION_BUILDERS = " + arr(r.keysCollectionBuilder, "qhr", "pth", "pyj", "pvu", "pzu", "nul") + ";",
            "    public static final String CORE_MEDIA_LOADER_CLASS = \"" + r.coreMediaLoaderClass + "\", CORE_MEDIA_LOADER_METHOD = \"" + r.coreMediaLoaderMethod + "\", FEATURES_REQUEST_BUILDER_CLASS = \"" + r.featuresRequestBuilderClass + "\", FEATURES_REQUEST_CLASS = \"" + r.featuresRequestClass + "\";",
            "    public static final String[] CORE_MEDIA_LOADER_CLASSES = " + arr(r.coreMediaLoaderClass, "zgu", "yrq", "yul", "yxq", "zap", "wrl") + ";",
            "    public static final String[][] FEATURES_REQUEST_PAIRS = { {\"" + r.featuresRequestBuilderClass + "\", \"" + r.featuresRequestClass + "\"}, {\"zev\", \"zex\"}, {\"yqd\", \"yqf\"}, {\"wqa\", \"wqb\"}, {\"yta\", \"ytc\"}, {\"yyq\", \"yyr\"} };",
            "    public static final String DEDUP_KEY_FEATURE_CLASS = \"" + r.dedupKeyFeatureClass + "\", REMOTE_MEDIA_KEY_FEATURE_CLASS = \"" + r.remoteMediaKeyFeatureClass + "\", ACTION_FLUSHER_CLASS = \"" + r.actionFlusherClass + "\";",
            "    public static final String[] DEDUP_KEY_FEATURE_CLASSES = " + arr(r.dedupKeyFeatureClass, "acdt", "acds", "abmv", "zon", "zoi", "zog", "zkr") + ";",
            "    public static final String[] REMOTE_MEDIA_KEY_FEATURE_CLASSES = " + arr(r.remoteMediaKeyFeatureClass, "nrm", "nfl", "bams", "bamo", "bamk", "azxs") + ";",
            "    public static final String[] ACTION_FLUSHER_CLASSES = " + arr(r.actionFlusherClass, "arfq", "arbz", "aqmp", "aqgz", "aqgr", "aokq", "amwa") + ";",
            "    public static final String ARCHIVE_SERVICE_CLASS = \"" + r.archiveServiceClass + "\", ARCHIVE_SERVICE_METHOD = \"" + r.archiveServiceMethod + "\", ARCHIVE_BUILDER_CLASS = \"" + r.archiveBuilderClass + "\", ARCHIVE_ACTION_CLASS = \"" + r.archiveActionClass + "\";",
            "    public static final String[] ARCHIVE_SERVICE_CLASSES = " + arr(r.archiveServiceClass, "shd", "scm", "rvd", "rsr", "psu") + ";",
            "    public static final String[] ARCHIVE_BUILDER_CLASSES = " + arr(r.archiveBuilderClass, "rsv", "psy") + ";",
            "    public static final String MOVE_TO_TRASH_ACTION_CLASS = \"" + r.moveToTrashActionClass + "\", GLIDE_SINGLETON_CLASS = \"" + r.glideSingletonClass + "\", REMOTE_MEDIA_MODEL_CLASS = \"" + r.remoteMediaModelClass + "\", REMOTE_MEDIA_OPTIONS_CLASS = \"" + r.remoteMediaOptionsClass + "\";",
            "    public static final String[] MOVE_TO_TRASH_ACTION_CLASSES = " + arr(r.moveToTrashActionClass, "bgqg", "bmpy", "bglr", "bfsn", "bfjt", "bjir") + ";",
            "    public static final String[] GLIDE_SINGLETON_CLASSES = " + arr(r.glideSingletonClass, "mez", "mdm", "mil", "khc", "mgg", "mkp", "kjo") + ";",
            "    public static final String[][] REMOTE_MEDIA_MODEL_PAIRS = { {\"" + r.remoteMediaModelClass + "\", \"" + r.remoteMediaOptionsClass + "\"}, {\"amwm\", \"amwn\"}, {\"amsr\", \"amss\"}, {\"amri\", \"amrj\"}, {\"amxw\", \"amxx\"}, {\"akin\", \"akio\"}, {\"aklr\", \"akls\"} };",
            "    private ToolkitMappings() {}", "}", "");
        Files.writeString(targetFile.toPath(), out);
        System.out.println("Updated: " + targetFile.getAbsolutePath());
    }

    public static void printReport(AlignmentResult r) {
        System.out.printf("ALIGN v%s | sl=%s#%s tr=%s#%s alb=%s env=%s prv=%s#%s mars=%s,%s.%s,%s.%s mc=%s tc=%s(%s#%s) kc=%s#%s(%s) cml=%s#%s fr=%s(%s) dk=%s rmk=%s af=%s arch=%s#%s(%s/%s) mtt=%s gl=%s rm=%s(%s)%n",
            r.apkVersion, r.serviceLocatorClass, r.serviceLocatorMethod, r.taskRunnerClass, r.taskRunnerSyncMethod, r.addMediaToAlbumBuilderClass,
            r.addMediaToEnvelopeBuilderClass, r.privateAlbumRemoveClass, r.privateAlbumRemoveMethod, r.marsRemoveConfig[0], r.marsRemoveConfig[1],
            r.marsRemoveConfig[2], r.marsRemoveConfig[3], r.marsRemoveConfig[4], r.marsCollectionClass, r.trashCollectionClass, r.trashFactoryClass,
            r.trashFactoryMethod, r.keysCollectionClass, r.keysCollectionMethod, r.keysCollectionBuilder, r.coreMediaLoaderClass, r.coreMediaLoaderMethod,
            r.featuresRequestClass, r.featuresRequestBuilderClass, r.dedupKeyFeatureClass, r.remoteMediaKeyFeatureClass, r.actionFlusherClass,
            r.archiveServiceClass, r.archiveServiceMethod, r.archiveBuilderClass, r.archiveActionClass, r.moveToTrashActionClass, r.glideSingletonClass,
            r.remoteMediaModelClass, r.remoteMediaOptionsClass);
    }

    public static void main(String[] args) {
        if (args.length < 1) { System.err.println("Usage: ToolkitAligner [--version-only] <apk> [ToolkitMappings.java]"); System.exit(1); }
        boolean verOnly = args[0].equals("--version-only");
        if (verOnly && args.length < 2) { System.err.println("Usage: ToolkitAligner --version-only <apk>"); System.exit(1); }
        File apk = new File(args[verOnly ? 1 : 0]);
        if (!apk.exists()) { System.err.println("Error: APK not found: " + apk.getAbsolutePath()); System.exit(1); }
        if (verOnly) { System.out.println(extractVersionName(apk)); return; }
        File target = args.length >= 2 ? new File(args[1]) : new File("extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/toolkit/ToolkitMappings.java");
        if (!target.exists() && args.length < 2) target = new File("patches/morphe-google-photos/extensions/shared/library/src/main/java/app/morphe/extension/shared/patches/toolkit/ToolkitMappings.java");
        try {
            AlignmentResult res = alignApk(apk); printReport(res);
            if (target.getParentFile() != null && target.getParentFile().exists()) generateMappingsFile(res, target);
            System.out.println("Alignment completed successfully!");
        } catch (Throwable t) { System.err.println("Alignment failed: " + t.getMessage()); t.printStackTrace(); System.exit(2); }
    }
}
