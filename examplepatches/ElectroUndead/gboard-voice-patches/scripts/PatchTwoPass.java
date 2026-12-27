import app.morphe.patcher.Patcher;
import app.morphe.patcher.PatcherConfig;
import app.morphe.patcher.PatcherResult;
import app.morphe.patcher.apk.ApkUtils;
import app.morphe.patcher.dex.BytecodeMode;
import app.morphe.patcher.dex.NoOpDexVerifier;
import app.morphe.patcher.patch.Patch;
import app.morphe.patcher.patch.PatchLoader;
import app.morphe.patcher.patch.PatchResult;
import app.morphe.patcher.resource.CpuArchitecture;
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlinx.coroutines.BuildersKt;

public class PatchTwoPass {
    private static boolean mustBeStored(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.equals("resources.arsc") || lower.endsWith(".so") || lower.endsWith(".wav");
    }

    private static boolean isSig(String name) {
        return name.startsWith("META-INF/")
                && (name.endsWith(".SF") || name.endsWith(".RSA") || name.endsWith(".DSA")
                || name.endsWith(".EC") || name.equals("META-INF/MANIFEST.MF"));
    }

    private static void applyMpp(File inApk, File mppFile, File outApk, File workDir, String pkgName) throws Exception {
        workDir.mkdirs();
        PatchLoader.Jar loader = new PatchLoader.Jar(Set.of(mppFile));
        Set<Patch<?>> selected = new LinkedHashSet<>();
        for (Patch<?> p : loader) {
            if (p.getDefault()) {
                if ("Package Rename".equals(p.getName()) && pkgName != null && !pkgName.isEmpty()) {
                    p.getOptions().set("package_name", pkgName);
                }
                selected.add(p);
            }
        }
        System.out.println("[patch] " + mppFile.getName() + " -> selected " + selected.size() + " default patches");
        Files.copy(inApk.toPath(), outApk.toPath(), StandardCopyOption.REPLACE_EXISTING);
        PatcherConfig cfg = new PatcherConfig(
                outApk, new File(workDir, "tmp"), Set.of(CpuArchitecture.ARM64_V8A),
                BytecodeMode.FULL, NoOpDexVerifier.INSTANCE, null, null, true);
        try (Patcher patcher = new Patcher(cfg)) {
            patcher.plusAssign(selected);
            List<PatchResult> results = new ArrayList<>();
            BuildersKt.runBlocking(EmptyCoroutineContext.INSTANCE,
                    (scope, cont) -> patcher.invoke().collect((r, c) -> {
                        results.add(r);
                        return Unit.INSTANCE;
                    }, cont));
            boolean failed = false;
            for (PatchResult r : results) {
                if (r.getException() != null) {
                    failed = true;
                    System.err.println("PATCH FAILED: " + r.getPatch().getName());
                    r.getException().printStackTrace(System.err);
                }
            }
            if (failed) System.exit(1);
            PatcherResult res = patcher.get();
            ApkUtils.INSTANCE.applyTo(res, outApk);
        }
    }

    private static void repack(File inApk, File outApk, int versionCode) throws Exception {
        try (ZipFile zf = new ZipFile(inApk);
             ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outApk)))) {
            byte[] buf = new byte[65536];
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                String name = e.getName();
                if (e.isDirectory() || isSig(name)) continue;
                if (name.equals("AndroidManifest.xml")) {
                    byte[] data;
                    try (InputStream is = zf.getInputStream(e)) {
                        AndroidManifestBlock m = AndroidManifestBlock.load(is);
                        m.setVersionCode(versionCode);
                        m.refresh();
                        data = m.getBytes();
                    }
                    ZipEntry oe = new ZipEntry(name);
                    oe.setMethod(ZipEntry.DEFLATED);
                    zos.putNextEntry(oe);
                    zos.write(data);
                    zos.closeEntry();
                } else if (mustBeStored(name) || e.getMethod() == ZipEntry.STORED) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    CRC32 crc = new CRC32();
                    long sz = 0;
                    try (InputStream is = zf.getInputStream(e)) {
                        int r;
                        while ((r = is.read(buf)) > 0) { baos.write(buf, 0, r); crc.update(buf, 0, r); sz += r; }
                    }
                    ZipEntry oe = new ZipEntry(name);
                    oe.setMethod(ZipEntry.STORED);
                    oe.setSize(sz);
                    oe.setCompressedSize(sz);
                    oe.setCrc(crc.getValue());
                    zos.putNextEntry(oe);
                    baos.writeTo(zos);
                    zos.closeEntry();
                } else {
                    ZipEntry oe = new ZipEntry(name);
                    oe.setMethod(ZipEntry.DEFLATED);
                    zos.putNextEntry(oe);
                    try (InputStream is = zf.getInputStream(e)) {
                        int r;
                        while ((r = is.read(buf)) > 0) zos.write(buf, 0, r);
                    }
                    zos.closeEntry();
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        File baseApk = new File(args[0]);
        File upstreamMpp = new File(args[1]);
        File ourMpp = new File(args[2]);
        File repackedApk = new File(args[3]);
        File workDir = new File(args[4]);
        int versionCode = Integer.parseInt(args[5]);
        String pkgName = args[6];

        File pass1Apk = new File(workDir, "pass1-samsung.apk");
        File pass2Apk = new File(workDir, "pass2-voice.apk");
        applyMpp(baseApk, upstreamMpp, pass1Apk, new File(workDir, "p1"), pkgName);
        applyMpp(pass1Apk, ourMpp, pass2Apk, new File(workDir, "p2"), "");
        repack(pass2Apk, repackedApk, versionCode);
        System.out.println("[patch] Repacked cleanly: " + repackedApk.getAbsolutePath());
    }
}