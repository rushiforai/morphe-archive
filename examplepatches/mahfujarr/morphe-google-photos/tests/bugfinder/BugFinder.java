import com.sun.source.tree.BinaryTree;
import com.sun.source.tree.CatchTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.IfTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;

import javax.lang.model.element.Modifier;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Offline AST & repository invariant bug finder for morphe-google-photos.
 * Parses every extension Java source via JDK 17 Compiler Tree API without external tools.
 */
public final class BugFinder {

    private static final Set<String> OPEN_CONNECTION_ALLOWLIST = new HashSet<>(Arrays.asList(
            "TrustedGoogleMedia.java",
            "DynamicLinkRedirectResolver.java",
            "Requester.java",
            "CdnAssetDownloader.java",
            "GooglePhotosAccountAvatar.java"
    ));

    private static final Set<String> STRICT_LOCALE_FILES = new HashSet<>(Arrays.asList(
            "MediaExportEngine.java",
            "ExportSessionLedger.java",
            "ToolkitBatchPlanner.java",
            "DedupBreaker.java",
            "TrustedGoogleMedia.java",
            "DynamicLinkRedirectResolver.java",
            "ExportSafety.java",
            "MediaExport.java",
            "TimelineSqlRewriter.java",
            "FloatingTabBarHelper.java",
            "DiagnosticRedactor.java",
            "AllFilesPermission.java",
            "SessionLogManager.java",
            "StoryFontResolver.java",
            "PhotosModelSeeder.java"
    ));

    private static final List<String> findings = new ArrayList<>();
    private static int checksRun = 0;

    private static void report(String rule, Path file, long line, String detail) {
        findings.add("[" + rule + "] " + file + ":" + line + " -> " + detail);
    }

    public static void main(String[] args) throws Exception {
        Path repoDir = Paths.get("").toAbsolutePath();
        Path extJavaRoot = repoDir.resolve("extensions/shared/library/src/main/java");
        Path patchesKtRoot = repoDir.resolve("patches/src/main/kotlin");

        List<Path> javaFiles;
        try (Stream<Path> walk = Files.walk(extJavaRoot)) {
            javaFiles = walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .sorted()
                    .collect(Collectors.toList());
        }

        analyzeJavaAst(repoDir, javaFiles);
        analyzeKotlinPatchInvariants(repoDir, patchesKtRoot);
        analyzeShellScripts(repoDir);

        System.out.println("Scanned " + javaFiles.size() + " Java files (" + checksRun + " AST/repo checks).");
        if (!findings.isEmpty()) {
            System.err.println("BUG FINDER DETECTED " + findings.size() + " ISSUE(S):");
            for (String f : findings) {
                System.err.println("  " + f);
            }
            System.exit(1);
        }
        System.out.println("Passed bug finder with 0 findings.");
    }

    private static void analyzeJavaAst(Path repoDir, List<Path> javaFiles) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("JDK compiler unavailable");
        }
        try (StandardJavaFileManager fm = compiler.getStandardFileManager(null, null, StandardCharsets.UTF_8)) {
            Iterable<? extends JavaFileObject> units = fm.getJavaFileObjectsFromPaths(javaFiles);
            JavacTask task = (JavacTask) compiler.getTask(
                    null, fm, d -> {}, Arrays.asList("-proc:none", "--release", "17"), null, units
            );
            Iterable<? extends CompilationUnitTree> asts = task.parse();
            com.sun.source.util.Trees trees = com.sun.source.util.Trees.instance(task);

            for (CompilationUnitTree cu : asts) {
                Path rel = repoDir.relativize(Paths.get(cu.getSourceFile().toUri()));
                String filename = rel.getFileName().toString();
                checksRun++;

                new TreeScanner<Void, ContextState>() {
                    @Override
                    public Void visitVariable(VariableTree node, ContextState state) {
                        checksRun++;
                        ModifiersTree mods = node.getModifiers();
                        boolean isStatic = mods != null && mods.getFlags().contains(Modifier.STATIC);
                        String typeName = node.getType() != null ? node.getType().toString() : "";
                        // 1. Static SimpleDateFormat race & ConstantLocale detector
                        if (isStatic && (typeName.equals("SimpleDateFormat") || typeName.endsWith(".SimpleDateFormat"))) {
                            long line = cu.getLineMap().getLineNumber(trees.getSourcePositions().getStartPosition(cu, node));
                            report("STATIC_DATE_FORMAT", rel, line,
                                    "Static SimpleDateFormat field '" + node.getName() + "' is not thread-safe and triggers ConstantLocale");
                        }
                        // 1b. Unbounded static byte[] or Bitmap Map caches (should use bounded LruCache)
                        if (isStatic && (typeName.contains("Map<") || typeName.contains("Map "))
                                && (typeName.contains("byte[]") || typeName.contains("Bitmap"))) {
                            long line = cu.getLineMap().getLineNumber(trees.getSourcePositions().getStartPosition(cu, node));
                            report("UNBOUNDED_CACHE", rel, line,
                                    "Static unbounded cache '" + node.getName() + "' (" + typeName + ") must use bounded LruCache");
                        }
                        return super.visitVariable(node, state);
                    }

                    @Override
                    public Void visitCatch(CatchTree node, ContextState state) {
                        if (state.insideAuthGate) {
                            String catchBody = node.getBlock() != null ? node.getBlock().toString() : "";
                            if (catchBody.contains("onSuccess")) {
                                long line = cu.getLineMap().getLineNumber(trees.getSourcePositions().getStartPosition(cu, node));
                                report("FAIL_OPEN_AUTH", rel, line,
                                        "Authentication catch block must fail closed instead of calling onSuccess");
                            }
                        }
                        return super.visitCatch(node, state);
                    }

                    @Override
                    public Void visitClass(ClassTree node, ContextState state) {
                        boolean hasNewApiSuppress = hasSuppressLint(node.getModifiers(), "NewApi");
                        return super.visitClass(node, state.withSuppress(state.suppressNewApi || hasNewApiSuppress));
                    }

                    @Override
                    public Void visitMethod(MethodTree node, ContextState state) {
                        boolean hasNewApiSuppress = hasSuppressLint(node.getModifiers(), "NewApi");
                        boolean hasRecvSuppress = hasSuppressLint(node.getModifiers(), "UnspecifiedRegisterReceiverFlag");
                        String mName = node.getName().toString();
                        String mBody = node.getBody() != null ? node.getBody().toString() : "";
                        boolean isAuthGate = mName.contains("LockedFolder")
                                && (mBody.contains("BiometricPrompt") || mBody.contains("isDeviceSecure"));
                        if (isAuthGate) {
                            long line = cu.getLineMap().getLineNumber(trees.getSourcePositions().getStartPosition(cu, node));
                            // Detect trailing `onSuccess.run()` fallthrough outside biometric callbacks / < API P
                            String tail = mBody.length() > 300 ? mBody.substring(mBody.length() - 300) : mBody;
                            if (tail.contains("onSuccess.run()") && mBody.contains("SDK_INT >= Build.VERSION_CODES.P")) {
                                report("FAIL_OPEN_AUTH", rel, line,
                                        "Auth gate '" + mName + "' falls through to onSuccess.run() on pre-P or error");
                            }
                        }
                        return super.visitMethod(node, state
                                .withSuppress(state.suppressNewApi || hasNewApiSuppress)
                                .withRecvSuppress(state.suppressRecv || hasRecvSuppress)
                                .withAuthGate(isAuthGate));
                    }

                    @Override
                    public Void visitIf(IfTree node, ContextState state) {
                        String cond = node.getCondition().toString();
                        boolean hasPositiveSdk30 = cond.contains("SDK_INT >= 30") || cond.contains("SDK_INT >= Build.VERSION_CODES.R") || cond.contains("SDK_INT > 29");
                        boolean hasNegativeSdk30 = cond.contains("SDK_INT < 30") || cond.contains("SDK_INT < Build.VERSION_CODES.R") || cond.contains("SDK_INT <= 29");
                        boolean hasPositiveTiramisu = cond.contains("SDK_INT >= 33") || cond.contains("SDK_INT >= Build.VERSION_CODES.TIRAMISU") || cond.contains("SDK_INT > 32");
                        boolean hasNegativeTiramisu = cond.contains("SDK_INT < 33") || cond.contains("SDK_INT < Build.VERSION_CODES.TIRAMISU") || cond.contains("SDK_INT <= 32");
                        boolean genericSdk = cond.contains("SDK_INT") && !hasPositiveSdk30 && !hasNegativeSdk30 && !hasPositiveTiramisu && !hasNegativeTiramisu;
                        scan(node.getCondition(), state);
                        boolean thenSdk30 = state.insideSdk30Guard || hasPositiveSdk30 || genericSdk;
                        boolean elseSdk30 = state.insideSdk30Guard || hasNegativeSdk30;
                        boolean thenLegacyRecv = state.insideLegacyRecvGuard || hasNegativeTiramisu;
                        boolean elseLegacyRecv = state.insideLegacyRecvGuard || hasPositiveTiramisu || genericSdk;
                        scan(node.getThenStatement(), state.withGuards(thenSdk30, thenLegacyRecv));
                        if (node.getElseStatement() != null) {
                            scan(node.getElseStatement(), state.withGuards(elseSdk30, elseLegacyRecv));
                        }
                        return null;
                    }

                    @Override
                    public Void visitBinary(BinaryTree node, ContextState state) {
                        // Guard applies to RHS only when LHS checks SDK_INT with short-circuit && (>=) or || (<)
                        String lhs = node.getLeftOperand().toString();
                        boolean lhsPositiveGuard = node.getKind() == com.sun.source.tree.Tree.Kind.CONDITIONAL_AND
                                && (lhs.contains("SDK_INT >= 30") || lhs.contains("SDK_INT >= Build.VERSION_CODES.R") || lhs.contains("SDK_INT >= 33") || lhs.contains("SDK_INT >= Build.VERSION_CODES.TIRAMISU") || lhs.contains("SDK_INT"));
                        boolean lhsNegativeGuard = node.getKind() == com.sun.source.tree.Tree.Kind.CONDITIONAL_OR
                                && (lhs.contains("SDK_INT < 30") || lhs.contains("SDK_INT < Build.VERSION_CODES.R") || lhs.contains("SDK_INT < 33") || lhs.contains("SDK_INT < Build.VERSION_CODES.TIRAMISU"));
                        scan(node.getLeftOperand(), state);
                        if (lhsPositiveGuard || lhsNegativeGuard) {
                            scan(node.getRightOperand(), state.withSdkGuard(true));
                        } else {
                            scan(node.getRightOperand(), state);
                        }
                        return null;
                    }

                    @Override
                    public Void visitMethodInvocation(MethodInvocationTree node, ContextState state) {
                        checksRun++;
                        long line = cu.getLineMap().getLineNumber(trees.getSourcePositions().getStartPosition(cu, node));
                        String sel = node.getMethodSelect().toString();

                        // 2. Network bypass guard
                        if ((sel.endsWith(".openConnection") || sel.equals("openConnection"))
                                && !OPEN_CONNECTION_ALLOWLIST.contains(filename)) {
                            report("BYPASS_TRUSTED_MEDIA", rel, line,
                                    "Direct openConnection() outside TrustedGoogleMedia/allowlist: " + sel);
                        }

                        // 3. Unguarded API 30 Environment.isExternalStorageManager()
                        if ((sel.endsWith(".isExternalStorageManager") || sel.equals("isExternalStorageManager"))
                                && !state.insideSdk30Guard && !state.suppressNewApi) {
                            report("UNGUARDED_API_30", rel, line,
                                    "Environment.isExternalStorageManager() without Build.VERSION.SDK_INT >= R guard");
                        }

                        // 4. DefaultLocale zero-arg toLowerCase()/toUpperCase() in critical classes
                        if ((sel.endsWith(".toLowerCase") || sel.endsWith(".toUpperCase"))
                                && node.getArguments().isEmpty()
                                && STRICT_LOCALE_FILES.contains(filename)) {
                            report("DEFAULT_LOCALE", rel, line,
                                    "Zero-arg case conversion without Locale.ROOT in critical class: " + sel);
                        }

                        // 5. Android 14+ non-sticky registerReceiver without flag or pre-Tiramisu guard
                        if ((sel.endsWith(".registerReceiver") || sel.equals("registerReceiver"))
                                && (node.getArguments().size() == 2 || node.getArguments().size() == 4)) {
                            ExpressionTree firstArg = node.getArguments().get(0);
                            boolean isNullReceiver = firstArg instanceof LiteralTree
                                    && ((LiteralTree) firstArg).getValue() == null;
                            if (!isNullReceiver && !state.insideLegacyRecvGuard && !state.suppressRecv) {
                                report("UNSAFE_REGISTER_RECEIVER", rel, line,
                                        "registerReceiver without pre-TIRAMISU guard or RECEIVER_NOT_EXPORTED flag");
                            }
                        }

                        return super.visitMethodInvocation(node, state);
                    }
                }.scan(cu, new ContextState(false, false, false, false, false));
            }
        }
    }

    private static boolean hasSuppressLint(ModifiersTree mods, String value) {
        if (mods == null) return false;
        String s = mods.getAnnotations().toString();
        return s.contains("SuppressLint") && s.contains(value);
    }

    private static final class ContextState {
        final boolean insideSdk30Guard;
        final boolean insideLegacyRecvGuard;
        final boolean suppressNewApi;
        final boolean suppressRecv;
        final boolean insideAuthGate;

        ContextState(boolean insideSdk30Guard, boolean insideLegacyRecvGuard, boolean suppressNewApi, boolean suppressRecv, boolean insideAuthGate) {
            this.insideSdk30Guard = insideSdk30Guard;
            this.insideLegacyRecvGuard = insideLegacyRecvGuard;
            this.suppressNewApi = suppressNewApi;
            this.suppressRecv = suppressRecv;
            this.insideAuthGate = insideAuthGate;
        }

        ContextState withSdkGuard(boolean v) {
            return (v == insideSdk30Guard && v == insideLegacyRecvGuard)
                    ? this : new ContextState(v, v, suppressNewApi, suppressRecv, insideAuthGate);
        }

        ContextState withGuards(boolean sdk30, boolean legacyRecv) {
            return (sdk30 == insideSdk30Guard && legacyRecv == insideLegacyRecvGuard)
                    ? this : new ContextState(sdk30, legacyRecv, suppressNewApi, suppressRecv, insideAuthGate);
        }

        ContextState withSuppress(boolean v) {
            return v == suppressNewApi ? this : new ContextState(insideSdk30Guard, insideLegacyRecvGuard, v, suppressRecv, insideAuthGate);
        }

        ContextState withRecvSuppress(boolean v) {
            return v == suppressRecv ? this : new ContextState(insideSdk30Guard, insideLegacyRecvGuard, suppressNewApi, v, insideAuthGate);
        }

        ContextState withAuthGate(boolean v) {
            return v == insideAuthGate ? this : new ContextState(insideSdk30Guard, insideLegacyRecvGuard, suppressNewApi, suppressRecv, v);
        }
    }

    private static void analyzeKotlinPatchInvariants(Path repoDir, Path patchesKtRoot) throws IOException {
        List<Path> ktFiles;
        try (Stream<Path> walk = Files.walk(patchesKtRoot)) {
            ktFiles = walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".kt"))
                    .sorted()
                    .collect(Collectors.toList());
        }
        for (Path kt : ktFiles) {
            checksRun++;
            Path rel = repoDir.relativize(kt);
            List<String> lines = Files.readAllLines(kt, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                int lineNo = i + 1;
                // Catch classic `reduce { acc, flag -> acc and flag }` bitwise mask regression
                if (line.contains("acc and flag")) {
                    report("BITMASK_REGRESSION", rel, lineNo, "Bitmask removeFlags regression (`acc and flag` instead of `acc or flag`)");
                }
                // Flag naive v$reg 4-bit invoke without checking register limit or range when manipulating viewRegister
                if (line.contains("invoke-static { v$viewRegister }") && !String.join("\n", lines).contains("invoke-static/range")) {
                    report("REGISTER_WIDTH_HAZARD", rel, lineNo, "4-bit invoke-static { v$viewRegister } without /range handling");
                }
                // Flag silent binding no-ops (`?.returnEarly(`) on extension binding helper lookups
                if ((kt.getFileName().toString().equals("ToolkitBindingsPatch.kt")
                        || kt.getFileName().toString().equals("GmsCoreBackup.kt"))
                        && line.contains("?.returnEarly(")) {
                    report("SILENT_BINDING_NOOP", rel, lineNo,
                            "Extension binding lookup uses `?.returnEarly(...)`, silently skipping missing extension methods");
                }
                // Flag unguarded RETURN_VOID hooks reading p0..p9 without ReturnVoidSafety
                if (line.contains("Opcode.RETURN_VOID")) {
                    String joined = String.join("\n", lines);
                    if (!joined.contains("ReturnVoidSafety")) {
                        StringBuilder window = new StringBuilder();
                        int end = Math.min(lines.size(), i + 15);
                        for (int k = i; k < end; k++) {
                            window.append(lines.get(k)).append('\n');
                        }
                        if (java.util.regex.Pattern.compile("invoke-static[^\\n]*\\{[^}]*\\bp[0-9]+\\b").matcher(window).find()) {
                            report("RETURN_PARAM_CLOBBER", rel, lineNo,
                                    "RETURN_VOID hook reads parameter register without ReturnVoidSafety verification");
                        }
                    }
                }
            }
        }
    }

    private static void analyzeShellScripts(Path repoDir) throws IOException {
        for (String dir : new String[]{"scripts", "tests"}) {
            Path root = repoDir.resolve(dir);
            if (!Files.isDirectory(root)) continue;
            try (Stream<Path> walk = Files.walk(root)) {
                List<Path> scripts = walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".sh"))
                        .sorted()
                        .collect(Collectors.toList());
                for (Path sh : scripts) {
                    checksRun++;
                    Path rel = repoDir.relativize(sh);
                    if (!Files.isExecutable(sh)) {
                        report("SCRIPT_NOT_EXECUTABLE", rel, 1, "Shell script missing executable (+x) bit");
                    }
                    String text = Files.readString(sh, StandardCharsets.UTF_8);
                    if (!text.contains("set -e") && !text.contains("set -eu")) {
                        report("SCRIPT_MISSING_STRICT_MODE", rel, 1, "Shell script missing `set -e` / `set -eu`");
                    }
                }
            }
        }
    }
}
