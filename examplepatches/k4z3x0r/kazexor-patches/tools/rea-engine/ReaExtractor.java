import jadx.api.DecompilationMode;
import jadx.api.JadxArgs;
import jadx.api.JadxDecompiler;
import jadx.api.JavaClass;
import jadx.core.dex.info.AccessInfo;
import jadx.core.dex.instructions.args.ArgType;
import jadx.core.dex.nodes.ClassNode;
import jadx.core.dex.nodes.FieldNode;
import jadx.core.dex.nodes.MethodNode;
import jadx.core.dex.nodes.RootNode;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * KazeXor REA Extractor — Fast JADX + Smali structural & index extractor.
 *
 * Extracts classes, methods, fields, package dependencies, cross-references,
 * decoded resources/AndroidManifest.xml, and targeted Java + Smali decompilations
 * for entry points, app packages, and patch-referenced classes.
 */
public class ReaExtractor {

    public static void main(String[] args) throws Exception {
        Map<String, String> opts = parseArgs(args);
        String apkPath = opts.get("apk");
        String outPath = opts.get("out");
        String appPkg = opts.getOrDefault("app-pkg", "");
        String extraTargets = opts.getOrDefault("targets", "");
        int threads = Integer.parseInt(opts.getOrDefault("threads", "4"));
        int maxDecompile = Integer.parseInt(opts.getOrDefault("max-decompile", "250"));
        int maxSmali = Integer.parseInt(opts.getOrDefault("max-smali", "150"));

        if (apkPath == null || outPath == null) {
            System.err.println("Usage: ReaExtractor --apk <path> --out <dir> [--app-pkg <pkg>] [--targets <c1,c2>] [--threads 4] [--max-decompile 250] [--max-smali 150]");
            System.exit(2);
        }

        long t0 = System.currentTimeMillis();
        Path outDir = Path.of(outPath).toAbsolutePath();
        Path metaDir = outDir.resolve("metadata");
        Path decompDir = outDir.resolve("decompiled");
        Path smaliDir = outDir.resolve("smali");
        Path resDir = outDir.resolve("resources");
        Path nativeDir = outDir.resolve("native");
        Path idxDir = outDir.resolve("indexes");
        Path archDir = outDir.resolve("architecture");
        Path compatDir = outDir.resolve("compatibility");
        Path logsDir = outDir.resolve("logs");
        for (Path d : Arrays.asList(metaDir, decompDir, smaliDir, resDir, nativeDir, idxDir, archDir, compatDir, logsDir)) {
            Files.createDirectories(d);
        }

        Set<String> targetSet = new HashSet<>();
        if (!extraTargets.isEmpty()) {
            for (String s : extraTargets.split(",")) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) targetSet.add(trimmed);
            }
        }

        String pkgPrefix = computePkgPrefix(appPkg);
        List<String> logLines = new ArrayList<>();
        logLines.add("ReaExtractor start: apk=" + apkPath + " appPkg=" + appPkg + " pkgPrefix=" + pkgPrefix);

        JadxArgs jadxArgs = new JadxArgs();
        jadxArgs.setInputFile(new File(apkPath));
        jadxArgs.setOutDir(outDir.toFile());
        jadxArgs.setOutDirSrc(decompDir.toFile());
        jadxArgs.setOutDirRes(resDir.toFile());
        jadxArgs.setThreadsCount(threads);
        jadxArgs.setDecompilationMode(DecompilationMode.SIMPLE);
        jadxArgs.setShowInconsistentCode(true);
        jadxArgs.setSkipResources(false);
        jadxArgs.setSkipSources(true); // We selectively decompile prioritized classes cleanly

        int totalClasses = 0;
        int totalMethods = 0;
        int totalFields = 0;
        int obfuscatedClasses = 0;
        int appPkgClasses = 0;
        int decompiledCount = 0;
        int decompileErrors = 0;
        int smaliCount = 0;
        int smaliErrors = 0;
        boolean manifestSaved = false;

        Map<String, Integer> pkgClassCounts = new HashMap<>();
        Map<String, Map<String, Integer>> pkgDeps = new HashMap<>();
        List<JavaClass> priorityClasses = new ArrayList<>();

        try (JadxDecompiler jadx = new JadxDecompiler(jadxArgs)) {
            jadx.load();
            long tLoad = System.currentTimeMillis() - t0;
            logLines.add("jadx.load() completed in " + tLoad + " ms");

            // Decode resources + AndroidManifest.xml
            try {
                jadx.saveResources();
                Path manifestSrc = resDir.resolve("AndroidManifest.xml");
                if (Files.isRegularFile(manifestSrc)) {
                    Files.copy(manifestSrc, metaDir.resolve("manifest.xml"), StandardCopyOption.REPLACE_EXISTING);
                    manifestSaved = true;
                }
                logLines.add("jadx.saveResources() completed; manifestSaved=" + manifestSaved);
            } catch (Throwable ex) {
                logLines.add("WARN saveResources failed: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
            }

            RootNode root = jadx.getRoot();
            List<ClassNode> allClassNodes = root.getClasses(true);
            totalClasses = allClassNodes.size();

            try (BufferedWriter clsOut = utf8Writer(idxDir.resolve("classes.jsonl"));
                 BufferedWriter mthOut = utf8Writer(idxDir.resolve("methods.jsonl"));
                 BufferedWriter fldOut = utf8Writer(idxDir.resolve("fields.jsonl"))) {

                for (ClassNode cn : allClassNodes) {
                    String fullName = safeStr(cn.getFullName());
                    String rawName = safeStr(cn.getRawName());
                    String shortName = safeStr(cn.getShortName());
                    String pkg = extractPackage(fullName);
                    String superCls = cn.getSuperClass() != null ? cn.getSuperClass().toString() : "";
                    List<String> ifaces = new ArrayList<>();
                    if (cn.getInterfaces() != null) {
                        for (ArgType itf : cn.getInterfaces()) {
                            ifaces.add(itf.toString());
                        }
                    }
                    AccessInfo acc = cn.getAccessFlags();
                    String accStr = acc != null ? acc.makeString(false).trim() : "";
                    boolean isObf = isObfuscatedName(pkg, shortName);
                    if (isObf) obfuscatedClasses++;
                    boolean isApp = (!pkgPrefix.isEmpty() && fullName.startsWith(pkgPrefix))
                            || (!appPkg.isEmpty() && fullName.startsWith(appPkg));
                    if (isApp) appPkgClasses++;

                    String topPkg = topPackage(pkg);
                    pkgClassCounts.merge(topPkg, 1, Integer::sum);

                    int mCount = cn.getMethods() != null ? cn.getMethods().size() : 0;
                    int fCount = cn.getFields() != null ? cn.getFields().size() : 0;
                    totalMethods += mCount;
                    totalFields += fCount;

                    // Package dependency edges (superclass + interfaces)
                    if (!superCls.isEmpty() && !superCls.startsWith("java.")) {
                        addDep(pkgDeps, topPkg, topPackage(extractPackage(superCls)));
                    }
                    for (String itf : ifaces) {
                        if (!itf.startsWith("java.")) {
                            addDep(pkgDeps, topPkg, topPackage(extractPackage(itf)));
                        }
                    }

                    // Write class record
                    clsOut.write("{\"fullName\":" + jq(fullName)
                            + ",\"rawName\":" + jq(rawName)
                            + ",\"pkg\":" + jq(pkg)
                            + ",\"shortName\":" + jq(shortName)
                            + ",\"superClass\":" + jq(superCls)
                            + ",\"interfaces\":" + jArr(ifaces)
                            + ",\"access\":" + jq(accStr)
                            + ",\"obfuscated\":" + isObf
                            + ",\"isAppPkg\":" + isApp
                            + ",\"methods\":" + mCount
                            + ",\"fields\":" + fCount
                            + "}\n");

                    // Write method records
                    if (cn.getMethods() != null) {
                        for (MethodNode mn : cn.getMethods()) {
                            String mName = safeStr(mn.getName());
                            String shortId = mn.getMethodInfo() != null ? safeStr(mn.getMethodInfo().getShortId()) : mName;
                            String retType = (mn.getMethodInfo() != null && mn.getMethodInfo().getReturnType() != null)
                                    ? mn.getMethodInfo().getReturnType().toString() : "";
                            String mAcc = mn.getAccessFlags() != null ? mn.getAccessFlags().makeString(false).trim() : "";
                            mthOut.write("{\"cls\":" + jq(fullName)
                                    + ",\"name\":" + jq(mName)
                                    + ",\"shortId\":" + jq(shortId)
                                    + ",\"ret\":" + jq(retType)
                                    + ",\"access\":" + jq(mAcc)
                                    + "}\n");
                        }
                    }

                    // Write field records
                    if (cn.getFields() != null) {
                        for (FieldNode fn : cn.getFields()) {
                            String fName = safeStr(fn.getName());
                            String fType = (fn.getFieldInfo() != null && fn.getFieldInfo().getType() != null)
                                    ? fn.getFieldInfo().getType().toString() : "";
                            String fAcc = fn.getAccessFlags() != null ? fn.getAccessFlags().makeString(false).trim() : "";
                            fldOut.write("{\"cls\":" + jq(fullName)
                                    + ",\"name\":" + jq(fName)
                                    + ",\"type\":" + jq(fType)
                                    + ",\"access\":" + jq(fAcc)
                                    + "}\n");
                        }
                    }
                }
            }

            // Select priority classes for clean Java decompilation & Smali disassembly:
            // 1) Explicitly targeted classes (manifest entry points + patch-referenced classes)
            // 2) App-package top-level classes (activities, application, settings, services, managers)
            List<JavaClass> topClasses = jadx.getClasses();
            List<JavaClass> exactTargets = new ArrayList<>();
            List<JavaClass> appCoreTargets = new ArrayList<>();
            for (JavaClass jc : topClasses) {
                String fn = jc.getFullName();
                if (targetSet.contains(fn)) {
                    exactTargets.add(jc);
                } else if ((!appPkg.isEmpty() && fn.startsWith(appPkg))
                        || (!pkgPrefix.isEmpty() && fn.startsWith(pkgPrefix))) {
                    appCoreTargets.add(jc);
                }
            }
            // Prioritize meaningful non-obfuscated app classes (Application, Activity, Settings, Service, Manager, etc.)
            appCoreTargets.sort(Comparator.comparingInt(ReaExtractor::priorityScore).reversed()
                    .thenComparing(JavaClass::getFullName));

            priorityClasses.addAll(exactTargets);
            Set<String> seenPriority = new HashSet<>();
            for (JavaClass jc : exactTargets) seenPriority.add(jc.getFullName());
            for (JavaClass jc : appCoreTargets) {
                if (priorityClasses.size() >= maxDecompile) break;
                if (seenPriority.add(jc.getFullName())) {
                    priorityClasses.add(jc);
                }
            }

            // Decompile priority classes to Java & Smali + collect cross-references
            try (BufferedWriter xrefOut = utf8Writer(idxDir.resolve("xrefs.jsonl"))) {
                int idx = 0;
                for (JavaClass jc : priorityClasses) {
                    idx++;
                    String relPath = jc.getFullName().replace('.', '/');
                    // Java decompile
                    try {
                        String code = jc.getCode();
                        if (code != null && !code.isEmpty()) {
                            Path javaFile = decompDir.resolve(relPath + ".java");
                            Files.createDirectories(javaFile.getParent());
                            Files.writeString(javaFile, code, StandardCharsets.UTF_8);
                            decompiledCount++;
                        }
                    } catch (Throwable ex) {
                        decompileErrors++;
                        if (decompileErrors <= 25) {
                            logLines.add("DECOMPILE_ERR " + jc.getFullName() + ": " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
                        }
                    }

                    // Smali disassembly for top maxSmali classes
                    if (idx <= maxSmali) {
                        try {
                            String smali = jc.getSmali();
                            if (smali != null && !smali.isEmpty()) {
                                Path smaliFile = smaliDir.resolve(relPath + ".smali");
                                Files.createDirectories(smaliFile.getParent());
                                Files.writeString(smaliFile, smali, StandardCharsets.UTF_8);
                                smaliCount++;
                            }
                        } catch (Throwable ex) {
                            smaliErrors++;
                            if (smaliErrors <= 25) {
                                logLines.add("SMALI_ERR " + jc.getFullName() + ": " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
                            }
                        }
                    }

                    // Cross-references for this class
                    try {
                        ClassNode cn = jc.getClassNode();
                        List<ClassNode> usedIn = cn.getUseIn();
                        if (usedIn != null && !usedIn.isEmpty()) {
                            List<String> callers = new ArrayList<>();
                            for (int i = 0; i < Math.min(usedIn.size(), 30); i++) {
                                callers.add(usedIn.get(i).getFullName());
                            }
                            xrefOut.write("{\"target\":" + jq(jc.getFullName())
                                    + ",\"useInCount\":" + usedIn.size()
                                    + ",\"sampleCallers\":" + jArr(callers)
                                    + "}\n");
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        // Write top package summary & dependency graph
        List<Map.Entry<String, Integer>> sortedPkgs = new ArrayList<>(pkgClassCounts.entrySet());
        sortedPkgs.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        StringBuilder depJson = new StringBuilder();
        depJson.append("{\n  \"topPackages\": [\n");
        int pLimit = Math.min(sortedPkgs.size(), 60);
        for (int i = 0; i < pLimit; i++) {
            Map.Entry<String, Integer> e = sortedPkgs.get(i);
            depJson.append("    {\"package\":").append(jq(e.getKey()))
                    .append(",\"classCount\":").append(e.getValue()).append("}");
            if (i + 1 < pLimit) depJson.append(",");
            depJson.append("\n");
        }
        depJson.append("  ],\n  \"edges\": [\n");
        List<String> edgeLines = new ArrayList<>();
        for (Map.Entry<String, Map<String, Integer>> src : pkgDeps.entrySet()) {
            for (Map.Entry<String, Integer> dst : src.getValue().entrySet()) {
                if (dst.getValue() >= 3 && !src.getKey().equals(dst.getKey())) {
                    edgeLines.add("    {\"from\":" + jq(src.getKey()) + ",\"to\":" + jq(dst.getKey()) + ",\"weight\":" + dst.getValue() + "}");
                }
            }
        }
        Collections.sort(edgeLines);
        int eLimit = Math.min(edgeLines.size(), 300);
        for (int i = 0; i < eLimit; i++) {
            depJson.append(edgeLines.get(i));
            if (i + 1 < eLimit) depJson.append(",");
            depJson.append("\n");
        }
        depJson.append("  ]\n}\n");
        Files.writeString(idxDir.resolve("dependencies.json"), depJson.toString(), StandardCharsets.UTF_8);

        long elapsedMs = System.currentTimeMillis() - t0;
        double obfRatio = totalClasses > 0 ? (double) obfuscatedClasses / totalClasses : 0.0;

        String summary = "{\n"
                + "  \"apkPath\": " + jq(apkPath) + ",\n"
                + "  \"appPackage\": " + jq(appPkg) + ",\n"
                + "  \"totalClasses\": " + totalClasses + ",\n"
                + "  \"totalMethods\": " + totalMethods + ",\n"
                + "  \"totalFields\": " + totalFields + ",\n"
                + "  \"appPackageClasses\": " + appPkgClasses + ",\n"
                + "  \"obfuscatedClasses\": " + obfuscatedClasses + ",\n"
                + "  \"obfuscationRatio\": " + String.format(java.util.Locale.US, "%.4f", obfRatio) + ",\n"
                + "  \"decompiledJavaFiles\": " + decompiledCount + ",\n"
                + "  \"decompileErrors\": " + decompileErrors + ",\n"
                + "  \"smaliFiles\": " + smaliCount + ",\n"
                + "  \"smaliErrors\": " + smaliErrors + ",\n"
                + "  \"manifestDecoded\": " + manifestSaved + ",\n"
                + "  \"uniqueTopPackages\": " + pkgClassCounts.size() + ",\n"
                + "  \"elapsedMs\": " + elapsedMs + "\n"
                + "}\n";
        Files.writeString(idxDir.resolve("jadx_summary.json"), summary, StandardCharsets.UTF_8);

        logLines.add("DONE classes=" + totalClasses + " methods=" + totalMethods + " fields=" + totalFields
                + " obfRatio=" + String.format(java.util.Locale.US, "%.2f%%", obfRatio * 100.0)
                + " java=" + decompiledCount + " (err=" + decompileErrors + ")"
                + " smali=" + smaliCount + " (err=" + smaliErrors + ")"
                + " elapsedMs=" + elapsedMs);
        Files.writeString(logsDir.resolve("jadx_extractor.log"), String.join("\n", logLines) + "\n", StandardCharsets.UTF_8);

        System.out.println("REA_OK classes=" + totalClasses + " methods=" + totalMethods + " fields=" + totalFields
                + " java=" + decompiledCount + " smali=" + smaliCount + " ms=" + elapsedMs);
    }

    private static int priorityScore(JavaClass jc) {
        String n = jc.getName();
        String fn = jc.getFullName();
        int score = 0;
        if (n.contains("Application") || n.contains("AppShell")) score += 100;
        if (n.contains("Settings") || n.contains("Preference") || n.contains("Config")) score += 80;
        if (n.contains("MainActivity") || n.contains("HomeActivity") || n.contains("Launcher")) score += 75;
        if (n.endsWith("Activity") || n.endsWith("Fragment")) score += 50;
        if (n.endsWith("Service") || n.endsWith("Receiver") || n.endsWith("Provider")) score += 45;
        if (n.contains("Manager") || n.contains("Controller") || n.contains("Router")) score += 30;
        if (n.length() <= 2) score -= 50;
        if (fn.contains(".ui.") || fn.contains(".navigation.") || fn.contains(".settings.")) score += 20;
        return score;
    }

    private static String computePkgPrefix(String appPkg) {
        if (appPkg == null || appPkg.isEmpty()) return "";
        String[] parts = appPkg.split("\\.");
        if (parts.length >= 2) return parts[0] + "." + parts[1] + ".";
        return appPkg;
    }

    private static String extractPackage(String fullName) {
        int idx = fullName.lastIndexOf('.');
        return idx > 0 ? fullName.substring(0, idx) : "";
    }

    private static String topPackage(String pkg) {
        if (pkg == null || pkg.isEmpty()) return "(default)";
        String[] parts = pkg.split("\\.");
        if (parts.length >= 3) return parts[0] + "." + parts[1] + "." + parts[2];
        return pkg;
    }

    private static boolean isObfuscatedName(String pkg, String shortName) {
        if (shortName == null || shortName.isEmpty()) return false;
        String base = shortName.contains("$") ? shortName.substring(0, shortName.indexOf('$')) : shortName;
        if (base.length() <= 2) return true;
        if (pkg.equals("X") || pkg.startsWith("X.") || pkg.equals("p") || pkg.startsWith("p.")
                || pkg.equals("o") || pkg.startsWith("o.") || pkg.equals("defpackage")) return true;
        return false;
    }

    private static void addDep(Map<String, Map<String, Integer>> map, String from, String to) {
        if (from.isEmpty() || to.isEmpty() || from.equals(to)) return;
        map.computeIfAbsent(from, k -> new HashMap<>()).merge(to, 1, Integer::sum);
    }

    private static BufferedWriter utf8Writer(Path p) throws IOException {
        return new BufferedWriter(new OutputStreamWriter(new FileOutputStream(p.toFile()), StandardCharsets.UTF_8), 65536);
    }

    private static String safeStr(String s) {
        return s == null ? "" : s;
    }

    private static String jq(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder(s.length() + 4);
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private static String jArr(List<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(jq(items.get(i)));
        }
        sb.append(']');
        return sb.toString();
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("--") && i + 1 < args.length) {
                map.put(args[i].substring(2), args[i + 1]);
                i++;
            }
        }
        return map;
    }
}
