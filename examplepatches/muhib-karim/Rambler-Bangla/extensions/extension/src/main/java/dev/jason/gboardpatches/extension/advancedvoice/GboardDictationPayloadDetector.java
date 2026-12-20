package dev.jason.gboardpatches.extension.advancedvoice;

import android.content.Context;
import android.content.pm.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.*;

public final class GboardDictationPayloadDetector {
    private static final Pattern LIB_PAT = Pattern.compile("^lib/[^/]+/libdictation_jni\\.so$");
    private GboardDictationPayloadDetector() {}

    public static Detection detect(Context ctx, List<String> pkgs) {
        if (ctx == null || pkgs == null || pkgs.isEmpty()) return Detection.of(Status.UNKNOWN, null);
        Context app = ctx.getApplicationContext();
        PackageManager pm = (app != null ? app : ctx).getPackageManager();
        if (pm == null) return Detection.of(Status.UNKNOWN, null);
        for (String pkg : pkgs) {
            if (pkg == null || pkg.isEmpty()) continue;
            try { return inspectPackageArchives(pkg, archivePaths(pm.getApplicationInfo(pkg, 0))); }
            catch (PackageManager.NameNotFoundException ignored) {}
            catch (Throwable ignored) { return Detection.of(Status.UNKNOWN, pkg); }
        }
        return Detection.of(Status.UNKNOWN, null);
    }

    static Detection inspectPackageArchives(String pkg, List<String> apks) {
        if (apks == null || apks.isEmpty()) return Detection.of(Status.UNKNOWN, pkg);
        boolean ok = false, bad = false;
        for (String p : apks) {
            if (p == null || p.isEmpty()) { bad = true; continue; }
            try (ZipFile zip = new ZipFile(p)) {
                ok = true;
                for (Enumeration<? extends ZipEntry> es = zip.entries(); es.hasMoreElements(); ) {
                    ZipEntry e = es.nextElement();
                    if (e != null && LIB_PAT.matcher(e.getName()).matches()) return Detection.of(Status.PRESENT, pkg);
                }
            } catch (Throwable ignored) { bad = true; }
        }
        return Detection.of(!ok || bad ? Status.UNKNOWN : Status.ABSENT, pkg);
    }

    private static List<String> archivePaths(ApplicationInfo info) {
        if (info == null) return Collections.emptyList();
        List<String> paths = new ArrayList<>();
        if (info.sourceDir != null && !info.sourceDir.isEmpty()) paths.add(info.sourceDir);
        if (info.splitSourceDirs != null) for (String s : info.splitSourceDirs) if (s != null && !s.isEmpty()) paths.add(s);
        return paths;
    }

    public enum Status { PRESENT, ABSENT, UNKNOWN }

    public static final class Detection {
        private final Status status;
        private final String packageName;
        private Detection(Status s, String p) { this.status = s; this.packageName = p; }
        public Status getStatus() { return status; }
        public String getPackageName() { return packageName; }
        private static Detection of(Status s, String p) { return new Detection(s, p); }
    }
}
