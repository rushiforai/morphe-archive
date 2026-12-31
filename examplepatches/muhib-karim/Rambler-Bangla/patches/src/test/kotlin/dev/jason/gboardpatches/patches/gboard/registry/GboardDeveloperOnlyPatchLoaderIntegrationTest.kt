package dev.jason.gboardpatches.patches.gboard.registry

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarEntry
import java.util.jar.JarFile
import java.util.jar.JarOutputStream
import javax.tools.ToolProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes.*
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.MethodNode

class GboardDeveloperOnlyPatchLoaderIntegrationTest {
    @Test
    fun `real PatchLoader and production version matcher expose only external developer options`() {
        val sourceBundle = System.getProperty("gboard.test.mpp")?.let(Path::of) ?: throw AssertionError("Gradle did not provide the built MPP path")
        check(Files.isRegularFile(sourceBundle)) { "Built MPP does not exist: $sourceBundle" }
        val temp = Files.createTempDirectory("gboard-developer-only-loader")
        val shadows = compileDeveloperOnlyShadows(temp, sourceBundle)
        val developerOnlyBundle = temp.resolve("developer-only.mpp")
        replaceGeneratedContractClasses(sourceBundle, developerOnlyBundle, shadows.first)

        val javaExe = Path.of(System.getProperty("java.home"), "bin", if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "java.exe" else "java")
        val process = ProcessBuilder(
            javaExe.toString(), "-cp", listOf(shadows.second, developerOnlyBundle, System.getProperty("java.class.path")).joinToString(java.io.File.pathSeparator),
            "PatchLoaderProbe", developerOnlyBundle.toString(),
        ).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
        assertEquals("PatchLoader subprocess failed: $output", 0, process.waitFor())
        assertEquals(listOf("Developer options", EXTERNAL_PACKAGE, "APKM", EXTERNAL_SIGNATURE, EXTERNAL_VERSION, "true", "false").joinToString("\n"), output)
    }

    private fun compileDeveloperOnlyShadows(temp: Path, sourceBundle: Path): Pair<Path, Path> {
        val sources = temp.resolve("sources")
        val contractClasses = temp.resolve("contract-classes").also { Files.createDirectories(it) }
        val probeClasses = temp.resolve("probe-classes").also { Files.createDirectories(it) }
        val pkgPath = sources.resolve(GENERATED_PACKAGE.replace('.', '/')).also { Files.createDirectories(it) }
        val admissionSrc = pkgPath.resolve("GboardTargetAdmission.java").apply {
            Files.writeString(
                this,
                """
                package $GENERATED_PACKAGE;
                import app.morphe.patcher.patch.ApkFileType;
                import java.util.*;
                public final class GboardTargetAdmission {
                    public static final GboardTargetAdmission INSTANCE = new GboardTargetAdmission();
                    private GboardTargetAdmission() {}
                    public String getPackageName() { return "$EXTERNAL_PACKAGE"; }
                    public ApkFileType getApkFileType() { return ApkFileType.APKM; }
                    public Set<String> getSignatures() { return Collections.singleton("$EXTERNAL_SIGNATURE"); }
                    public List<String> getVersionNames() { return Collections.singletonList("$EXTERNAL_VERSION"); }
                    public Set<String> admittedContributions(String featureId) {
                        return "developer_options".equals(featureId) ? Collections.singleton("developer_options.resources") : Collections.emptySet();
                    }
                }
                """.trimIndent(),
                StandardCharsets.UTF_8,
            )
        }
        val probeSrc = sources.resolve("PatchLoaderProbe.java").apply {
            Files.writeString(
                this,
                """
                import java.io.File;
                import java.lang.reflect.Method;
                import java.util.*;
                public final class PatchLoaderProbe {
                    public static void main(String[] args) throws Exception {
                        File expectedBundle = new File(args[0]).getCanonicalFile();
                        Class<?> bindings = Class.forName("$GENERATED_PACKAGE.GboardVersionBindings");
                        File actualBundle = new File(bindings.getProtectionDomain().getCodeSource().getLocation().toURI()).getCanonicalFile();
                        if (!expectedBundle.equals(actualBundle)) throw new AssertionError("Bindings loaded from " + actualBundle + " instead of " + expectedBundle);
                        Set<?> patches = (Set<?>) Class.forName("app.morphe.patcher.patch.PatchKt").getMethod("loadPatchesFromJar", Set.class).invoke(null, Collections.singleton(new File(args[0])));
                        Set<String> ramblerNames = Set.of("AMOLED Dark Keyboard", "Clipboard Drag-to-Reorder", "Hidden Flags Override", "At-Mention & Email Strip Suggestions", "Row Swipe Undo & Redo", "Unlimited Undo History", "Unlimited Translate", "Inline Spell Checker Chips", "TalkBack Features Menu Fix", "Spoof Version");
                        TreeSet<String> names = new TreeSet<>();
                        Object developerOptions = null;
                        for (Object patch : patches) {
                            String n = (String) patch.getClass().getMethod("getName").invoke(patch);
                            if (n != null) {
                                if (!n.startsWith("Rambler ") && !ramblerNames.contains(n)) names.add(n);
                                if ("Developer options".equals(n)) developerOptions = patch;
                            }
                        }
                        if (developerOptions == null) throw new AssertionError("Developer options missing");
                        List<?> compatibilities = (List<?>) developerOptions.getClass().getMethod("getCompatibility").invoke(developerOptions);
                        if (compatibilities.size() != 1) throw new AssertionError("Expected exactly one compatibility");
                        Object compat = compatibilities.get(0);
                        String pkg = (String) compat.getClass().getMethod("getPackageName").invoke(compat);
                        Object apkType = compat.getClass().getMethod("getApkFileType").invoke(compat);
                        Set<?> sigs = (Set<?>) compat.getClass().getMethod("getSignatures").invoke(compat);
                        Method mostCommon = Class.forName("app.morphe.patcher.patch.PatchUtilsKt").getMethod("mostCommonCompatibleVersions", Set.class, Set.class, boolean.class);
                        Map<?, ?> gboardVersions = (Map<?, ?>) ((Map<?, ?>) mostCommon.invoke(null, Collections.singleton(developerOptions), Collections.singleton(pkg), false)).get(pkg);
                        if (gboardVersions == null) throw new AssertionError("Production matcher omitted " + pkg);
                        TreeSet<String> versions = new TreeSet<>();
                        for (Object v : gboardVersions.keySet()) versions.add((String) v);
                        System.out.print(String.join("\n", String.join("\n", names), pkg, apkType.toString(), String.join(",", new TreeSet<String>((Set<String>) sigs)), String.join(",", versions), Boolean.toString(gboardVersions.containsKey("$EXTERNAL_VERSION")), Boolean.toString(gboardVersions.containsKey("18.0.2.950000000-release-arm64-v8a"))));
                    }
                }
                """.trimIndent(),
                StandardCharsets.UTF_8,
            )
        }
        val compiler = ToolProvider.getSystemJavaCompiler() ?: throw AssertionError("A JDK compiler is required")
        assertEquals("Shadow admission compilation failed", 0, compiler.run(null, null, null, "--release", BUNDLE_JAVA_RELEASE, "-d", contractClasses.toString(), "-classpath", System.getProperty("java.class.path"), admissionSrc.toString()))
        assertEquals("PatchLoader probe compilation failed", 0, compiler.run(null, null, null, "--release", BUNDLE_JAVA_RELEASE, "-d", probeClasses.toString(), probeSrc.toString()))
        writeUnavailableBindingsShadow(sourceBundle, contractClasses)
        return contractClasses to probeClasses
    }

    private fun writeUnavailableBindingsShadow(sourceBundle: Path, classes: Path) {
        val originalBytes = JarFile(sourceBundle.toFile()).use { bundle ->
            val entry = bundle.getJarEntry(VERSION_BINDINGS_ENTRY) ?: throw AssertionError("MPP is missing $VERSION_BINDINGS_ENTRY")
            bundle.getInputStream(entry).use { it.readBytes() }
        }
        val original = ClassNode().also { ClassReader(originalBytes).accept(it, 0) }
        fun ClassNode.getterAbi() = methods.filter {
            it.access and ACC_PUBLIC != 0 && it.access and ACC_STATIC == 0 && it.name.startsWith("get") && Type.getArgumentTypes(it.desc).isEmpty()
        }
        val getters = original.getterAbi().also { check(it.isNotEmpty()) { "Generated binding ABI has no public getters" } }
        val originalAbi = getters.map { Triple(it.name, it.desc, it.access) }
        getters.forEach { g ->
            clearMethodBody(g)
            g.visitTypeInsn(NEW, "java/lang/IllegalStateException"); g.visitInsn(DUP)
            g.visitLdcInsn("Binding ${g.name.removePrefix("get")} is unavailable")
            g.visitMethodInsn(INVOKESPECIAL, "java/lang/IllegalStateException", "<init>", "(Ljava/lang/String;)V", false)
            g.visitInsn(ATHROW)
        }
        original.methods.single { it.name == "<clinit>" }.apply {
            clearMethodBody(this)
            visitTypeInsn(NEW, original.name); visitInsn(DUP)
            visitMethodInsn(INVOKESPECIAL, original.name, "<init>", "()V", false)
            visitFieldInsn(PUTSTATIC, original.name, "INSTANCE", "L${original.name};"); visitInsn(RETURN)
        }
        val shadowBytes = ClassWriter(ClassWriter.COMPUTE_MAXS or ClassWriter.COMPUTE_FRAMES).also { original.accept(it) }.toByteArray()
        val shadow = ClassNode().also { ClassReader(shadowBytes).accept(it, ClassReader.SKIP_CODE or ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES) }
        assertEquals("Unavailable shadow changed the generated getter ABI", originalAbi, shadow.getterAbi().map { Triple(it.name, it.desc, it.access) })
        classes.resolve(VERSION_BINDINGS_ENTRY).apply { Files.createDirectories(parent); Files.write(this, shadowBytes) }
    }

    private fun clearMethodBody(method: MethodNode) {
        method.instructions.clear(); method.tryCatchBlocks.clear(); method.localVariables?.clear()
        method.visibleLocalVariableAnnotations?.clear(); method.invisibleLocalVariableAnnotations?.clear()
    }

    private fun replaceGeneratedContractClasses(sourceBundle: Path, outputBundle: Path, shadowClasses: Path) {
        val replacements = REPLACED_CLASSES.associateWith { Files.readAllBytes(shadowClasses.resolve(it)) }
        JarFile(sourceBundle.toFile()).use { input ->
            JarOutputStream(Files.newOutputStream(outputBundle)).use { output ->
                for (entry in input.entries()) {
                    if (entry.name in replacements) continue
                    output.putNextEntry(JarEntry(entry.name))
                    if (!entry.isDirectory) input.getInputStream(entry).use { it.copyTo(output) }
                    output.closeEntry()
                }
                replacements.forEach { (name, bytes) -> output.putNextEntry(JarEntry(name)); output.write(bytes); output.closeEntry() }
            }
        }
    }

    private companion object {
        const val GENERATED_PACKAGE = "dev.jason.gboardpatches.patches.gboard.shared.generated"
        const val EXTERNAL_PACKAGE = "com.google.android.inputmethod.latin"
        const val EXTERNAL_SIGNATURE = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
        const val EXTERNAL_VERSION = "18.0.3.123456789-release-arm64-v8a"
        const val BUNDLE_JAVA_RELEASE = "17"
        val VERSION_BINDINGS_ENTRY = GENERATED_PACKAGE.replace('.', '/') + "/GboardVersionBindings.class"
        val REPLACED_CLASSES = setOf(GENERATED_PACKAGE.replace('.', '/') + "/GboardTargetAdmission.class", VERSION_BINDINGS_ENTRY)
    }
}
