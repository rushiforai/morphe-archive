// Run in Java source-file mode with Morphe Desktop on the classpath.
import com.android.apksig.ApkVerifier;
import com.android.apksig.internal.apk.AndroidBinXmlParser;
import com.android.tools.smali.dexlib2.DexFileFactory;
import com.android.tools.smali.dexlib2.Opcode;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.zip.ZipFile;

class Verify {
    static final String APP = "Ldaldev/android/gradehelper/";
    static final String DRAWER = "Ljj/e$a;->a";
    static final String START = APP + "MainActivity;->onCreate";
    // Instruction indexes in the pinned original. Check the original branch target as well as its opcode.
    static final Map<String, Integer> PROMPTS = Map.of(
        APP + "home/a;->a", 72, "Lsk/a0;->w", 104, "Lsk/l0;->f", 100
    );
    static final String ANALYTICS = "firebase_analytics_collection_deactivated";
    static final String CRASHLYTICS = "firebase_crashlytics_collection_enabled";
    static final String INSTALL_CHECK = "com.pairip.licensecheck.LicenseContentProvider";
    enum Patch { STARTUP, ADS, APPLE, RATING, ANALYTICS, CRASHES, BACKUP }
    static final String SCREEN = APP + "backup/BackupActivity;";
    static final String WORKER = APP + "backup/workers/DriveRestoreWorker;";
    static final String APPLICATION = APP + "utilities/MyApplication;";
    static final String EXT = "Lapp/bensonheimer/backup/";
    static final String SYNC = EXT + "PlannerSync;";
    static final String FOLDERS = EXT + "WebDavFolders;";
    static final String DAV_REQUEST = "Lokhttp3/OkHttpClient$Builder;->listWebDavFolders";
    static final Map<String, String> BACKUP_CALLS = Map.ofEntries(
        Map.entry(SCREEN + "->onCreate", EXT + "PlannerBackup;->attach("),
        Map.entry(SCREEN + "->onActivityResult", EXT + "PlannerBackup;->result("),
        Map.entry(SCREEN + "->openPlanner", "Lio/realm/z0;->n1()"),
        Map.entry(SCREEN + "->restorePlanner", "Ldi/r;->restoreFile("),
        Map.entry(APPLICATION + "->onCreate", SYNC + "->start("),
        Map.entry(APPLICATION + "->openDatabase", "Lio/realm/z0;->p1("),
        Map.entry(APPLICATION + "->selectPlanner", "Lpk/f0;->W("),
        Map.entry("Lxk/f;->onStart", SYNC + "->onOpen("),
        Map.entry("Lio/realm/z0$a;->run", SYNC + "->rejectEdit("),
        Map.entry("Lio/realm/z0;->copyRows", "Lio/realm/z0;->f1("),
        Map.entry("Lio/realm/z0;->clearRows", "Lio/realm/v1;->d()"),
        Map.entry("Lio/realm/z0;->revision", "->getVersionID()"),
        Map.entry(SYNC + "->schedule", "->setPeriodic("),
        Map.entry(SYNC + "->sync", EXT + "SyncTransfer;->run("),
        Map.entry(EXT + "SyncSettings;->cipher", "->updateAAD("),
        Map.entry(FOLDERS + "->request", DAV_REQUEST),
        Map.entry(DAV_REQUEST, "PROPFIND"),
        Map.entry(FOLDERS + "->a", FOLDERS + "->failed("),
        Map.entry(FOLDERS + "->b", FOLDERS + "->response("),
        Map.entry(FOLDERS + "->response", FOLDERS + "->parse("),
        Map.entry("Lio/realm/z0;->writeSnapshot", "OsSharedRealm;->writeCopy("),
        Map.entry("Ldi/r;->restoreFile", "Lu7/q0;->d("),
        Map.entry(WORKER + "->a", EXT + "BackupFiles;->directory("),
        Map.entry(WORKER + "->h", EXT + "BackupFiles;->claim("),
        Map.entry(SCREEN + "->tintBackupRow", "Lzi/x;->o("),
        Map.entry(SCREEN + "->backupSheet", "Lg8/c;-><init>(Landroid/content/Context;Lg8/a;ILkotlin/jvm/internal/k;)V"),
        Map.entry(EXT + "PlannerBackup;->webDav", "->keepFieldVisible("),
        Map.entry(EXT + "PlannerBackup;->keepFieldVisible", "->addOnLayoutChangeListener("),
        Map.entry(SCREEN + "->backupProgress", SCREEN + "->i2("),
        Map.entry(SCREEN + "->backupError", SCREEN + "->D2("),
        Map.entry(SCREEN + "->configureBackupField", "TextInputLayout;->setHint("),
        Map.entry(SCREEN + "->backupFieldError", "TextInputLayout;->setError(")
    );
    final Set<String> backupHooks = new HashSet<>();
    int guardedWrites = 0;
    final Map<String, List<Instruction>> methods = new HashMap<>();
    final Map<String, Boolean> providers = new HashMap<>();
    final Map<String, Boolean> firebaseFlags = new HashMap<>();

    static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }

    Verify(File apk) throws Exception {
        // Morphe Desktop emits v2 signatures, supported from Android 7.
        var signature = new ApkVerifier.Builder(apk).setMinCheckedPlatformVersion(24).build().verify();
        check(signature.isVerified(), apk + " signature failed " + signature.getAllErrors());
        readManifest(apk);
        var wanted = new HashSet<>(List.of(DRAWER, START, "Lfi/c;->o", "Lfi/c;->l", "Lxk/e;->d"));
        wanted.addAll(PROMPTS.keySet());
        var dex = DexFileFactory.loadDexContainer(apk, null);
        for (String entry : dex.getDexEntryNames()) {
            for (var cls : dex.getEntry(entry).getDexFile().getClasses()) {
                if (cls.getType().startsWith(EXT)) backupHooks.add(cls.getType());
                if (cls.getInterfaces().contains(EXT + "PlannerData$Edit;")) {
                    check(cls.getInterfaces().contains("Lio/realm/z0$b;"), "Unrelated edit guard");
                    boolean guarded = false;
                    for (var method : cls.getMethods()) guarded |= method.getName().equals("rejectEdit");
                    check(guarded, "Missing read-only result");
                    guardedWrites++;
                }
                if (cls.getType().equals(SCREEN) || cls.getType().equals("Lio/realm/z0;") || cls.getType().equals(APPLICATION)) {
                    for (String type : cls.getInterfaces()) if (type.startsWith(EXT)) backupHooks.add(cls.getType() + type);
                }
                for (var method : cls.getMethods()) {
                    String key = cls.getType() + "->" + method.getName();
                    if (cls.getType().equals(WORKER) && method.toString().equals(WORKER + "-><init>(Landroid/content/Context;Landroidx/work/WorkerParameters;)V")) {
                        backupHooks.add("local worker");
                    }
                    if (cls.getType().startsWith(EXT) && method.getImplementation() != null) {
                        for (var insn : method.getImplementation().getInstructions()) {
                            check(!references(insn, "Landroid/app/AlertDialog"), "Unexpected platform dialog in " + key);
                            if (references(insn, "->requestRectangleOnScreen(Landroid/graphics/Rect;Z)Z")) {
                                backupHooks.add("scroll focused field");
                            }
                            if (insn instanceof NarrowLiteralInstruction literal) {
                                switch (literal.getNarrowLiteral()) {
                                    case 0x7f0d001f -> backupHooks.add("activity_backup_v2");
                                    case 0x7f0d017a -> backupHooks.add("dialog_edittext");
                                }
                            }
                        }
                    }
                    if (BACKUP_CALLS.containsKey(key)) {
                        for (var insn : method.getImplementation().getInstructions()) {
                            if (references(insn, BACKUP_CALLS.get(key))) backupHooks.add(key);
                            if (key.equals("Lio/realm/z0$a;->run") && references(insn, SYNC + "->finishTransaction("))
                                backupHooks.add("commit guard");
                        }
                    }
                    if (!wanted.contains(key)) continue;
                    var code = new ArrayList<Instruction>();
                    method.getImplementation().getInstructions().forEach(code::add);
                    check(methods.put(key, code) == null, "Duplicate " + key);
                }
            }
        }
        check(methods.keySet().equals(wanted), apk + " missing a target method");
    }

    void readManifest(File apk) throws Exception {
        try (var zip = new ZipFile(apk)) {
            var bytes = zip.getInputStream(zip.getEntry("AndroidManifest.xml")).readAllBytes();
            var xml = new AndroidBinXmlParser(ByteBuffer.wrap(bytes));
            while (xml.next() != AndroidBinXmlParser.EVENT_END_DOCUMENT) {
                if (xml.getEventType() != AndroidBinXmlParser.EVENT_START_ELEMENT || xml.getDepth() != 3) continue;
                boolean provider = xml.getName().equals("provider");
                boolean service = xml.getName().equals("service");
                if (!provider && !service && !xml.getName().equals("meta-data")) continue;
                String name = "";
                String permission = "";
                int value = -1;
                for (int i = 0; i < xml.getAttributeCount(); i++) {
                    if (xml.getAttributeName(i).equals("name")) name = xml.getAttributeStringValue(i);
                    if (service && xml.getAttributeName(i).equals("permission")) permission = xml.getAttributeStringValue(i);
                    if (xml.getAttributeName(i).equals(provider ? "enabled" : "value")) value = i;
                }
                if (service && name.equals("app.bensonheimer.backup.PlannerSync")) {
                    check(permission.equals("android.permission.BIND_JOB_SERVICE"), "Unprotected sync service");
                    check(backupHooks.add("sync service"), "Duplicate sync service");
                } else if (provider) {
                    // Android enables providers by default when the attribute is absent.
                    boolean enabled = value == -1 || xml.getAttributeBooleanValue(value);
                    check(providers.put(name, enabled) == null, "Duplicate provider " + name);
                } else if (name.equals(ANALYTICS) || name.equals(CRASHLYTICS)) {
                    check(firebaseFlags.put(name, xml.getAttributeBooleanValue(value)) == null, "Duplicate " + name);
                }
            }
        }
    }

    static boolean references(Instruction insn, String target) {
        return insn instanceof ReferenceInstruction ref && ref.getReference().toString().contains(target);
    }

    List<String> drawerItems() {
        var items = new ArrayList<String>();
        var code = methods.get(DRAWER);
        for (int i = 3; i < code.size(); i++) {
            if (references(code.get(i), "Ljj/f;->a(Ljj/d;)V")) {
                items.add(((ReferenceInstruction) code.get(i - 3)).getReference().toString());
            }
        }
        return items;
    }

    void verify(File file, Set<Patch> patches) throws Exception {
        var patched = new Verify(file);
        check(patched.guardedWrites == (patches.contains(Patch.BACKUP) ? 65 : 0), "Wrong edit guard count");
        if (patches.contains(Patch.BACKUP)) {
            for (var key : BACKUP_CALLS.keySet()) check(patched.backupHooks.contains(key), "Missing hook " + key);
            for (String key : List.of("local worker", "activity_backup_v2", "dialog_edittext", "scroll focused field",
                    "sync service", "commit guard", SYNC, EXT + "PlannerData;", EXT + "SyncSettings;",
                    EXT + "WebDavPath;", FOLDERS,
                    APPLICATION + EXT + "PlannerData$Host;", "Lio/realm/z0;" + EXT + "PlannerData$Database;",
                    EXT + "PlannerBackup;", EXT + "WebDav;", EXT + "BackupFiles;",
                    SCREEN + EXT + "PlannerBackup$Host;", "Lio/realm/z0;" + EXT + "PlannerBackup$Snapshot;")) {
                check(patched.backupHooks.contains(key), "Missing " + key);
            }
        } else {
            check(patched.backupHooks.isEmpty(), "Unexpected backup extension in " + file);
        }
        var expectedProviders = new HashMap<>(providers);
        check(Boolean.TRUE.equals(providers.get(INSTALL_CHECK)), "Expected the original install check");
        if (patches.contains(Patch.STARTUP)) expectedProviders.put(INSTALL_CHECK, false);
        check(patched.providers.equals(expectedProviders), "Unexpected provider changes in " + file);
        boolean ads = patches.contains(Patch.ADS);
        for (String key : List.of("Lfi/c;->o", "Lfi/c;->l", "Lxk/e;->d")) {
            boolean skipped = key.equals("Lxk/e;->d") ? patches.contains(Patch.RATING) : ads;
            check((patched.methods.get(key).get(0).getOpcode() == Opcode.RETURN_VOID) == skipped, key);
        }
        check(patched.methods.get(START).stream().anyMatch(i -> references(i, "->requestConsentInfoUpdate(")) != ads,
            "Ad consent request");
        var expected = drawerItems();
        if (ads) check(expected.remove("Ljj/c;->G:Ljj/c;"), "Missing Remove ads entry");
        if (patches.contains(Patch.APPLE)) check(expected.remove("Ljj/c;->J:Ljj/c;"), "Missing iOS entry");
        check(patched.drawerItems().equals(expected), "Unexpected drawer changes");
        PROMPTS.forEach((key, index) -> {
            var before = methods.get(key);
            var after = patched.methods.get(key);
            check(before.size() == after.size() && before.get(index).getOpcode() == Opcode.IF_NEZ, key);
            for (int i = 0; i < before.size(); i++) {
                var wanted = ads && i == index ? Opcode.GOTO_16 : before.get(i).getOpcode();
                check(after.get(i).getOpcode() == wanted, key + " opcode " + i);
                if (before.get(i) instanceof OffsetInstruction branch) {
                    check(((OffsetInstruction) after.get(i)).getCodeOffset() == branch.getCodeOffset(), key + " jump " + i);
                }
            }
        });
        var flags = new HashMap<String, Boolean>();
        if (patches.contains(Patch.ANALYTICS)) flags.put(ANALYTICS, true);
        if (patches.contains(Patch.CRASHES)) flags.put(CRASHLYTICS, false);
        check(patched.firebaseFlags.equals(flags), "Wrong Firebase flags in " + file);
        System.out.println("Verified signature, providers, DEX and Firebase flags in " + file);
    }

    public static void main(String[] args) throws Exception {
        var original = new Verify(new File(args[0], "base.apk"));
        original.verify(new File(args[0], "default.apk"), Set.of(Patch.STARTUP, Patch.ADS, Patch.APPLE, Patch.RATING));
        original.verify(new File(args[0], "startup.apk"), Set.of(Patch.STARTUP));
        original.verify(new File(args[0], "first.apk"), Set.of(Patch.APPLE, Patch.ANALYTICS));
        original.verify(new File(args[0], "second.apk"), Set.of(Patch.RATING, Patch.CRASHES));
        original.verify(new File(args[0], "backup.apk"), Set.of(Patch.BACKUP));
        original.verify(new File(args[0], "all.apk"), EnumSet.allOf(Patch.class));
    }
}
