package me.toidicakhia.patches

import java.io.File
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SmaliExtensionContractTest {
    private val directCallRegex = Regex("""Lme/toidicakhia/extension/([^;\s"${'$'}]+);->([A-Za-z0-9_]+)\(""")
    private val classDescriptorRegex = Regex("""Lme/toidicakhia/extension/([^;\s"${'$'}]+);""")
    private val constDescriptorRegex = Regex(
        """(?:const\s+)?val\s+([A-Za-z0-9_]+)\s*=\s*"Lme/toidicakhia/extension/([^;\s"${'$'}]+);"""",
    )
    private val markMethodRegex = Regex("""markMethod\s*=\s*"([A-Za-z0-9_]+)"""")
    private val helperClassRegex = Regex(
        """helperClass\s*=\s*"Lme/toidicakhia/extension/([^;\s"${'$'}]+);"""",
    )
    private val blockCommentRegex = Regex("""/\*.*?\*/""", RegexOption.DOT_MATCHES_ALL)
    private val lineCommentRegex = Regex("""//[^\r\n]*""")

    @Test
    fun `every smali extension class and method reference resolves to real Java source`() {
        val repoRoot = locateRepoRoot()
        assertNotNull(repoRoot, "Could not locate repository root from user.dir=${System.getProperty("user.dir")}")

        val patchesRoot = File(repoRoot, "patches/src/main/kotlin")
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/me/toidicakhia/extension")
        assertTrue(patchesRoot.isDirectory, "Missing patches source root: $patchesRoot")
        assertTrue(extRoot.isDirectory, "Missing extension Java source root: $extRoot")

        val javaSourceCache = HashMap<File, String>()
        fun readStrippedJava(file: File): String = javaSourceCache.getOrPut(file) {
            file.readText()
                .replace(blockCommentRegex, " ")
                .replace(lineCommentRegex, " ")
        }

        val failures = mutableListOf<String>()
        val checkedClasses = mutableSetOf<String>()
        val checkedCalls = mutableSetOf<String>()

        fun verifyClass(relPatchPath: String, classPath: String): File? {
            val topLevelPath = classPath.substringBefore('$')
            checkedClasses.add(topLevelPath)
            val javaFile = File(extRoot, "$topLevelPath.java")
            if (!javaFile.isFile) {
                failures.add("$relPatchPath: missing Java class for Lme/toidicakhia/extension/$classPath; (expected ${javaFile.path})")
                return null
            }
            return javaFile
        }

        fun verifyMethod(relPatchPath: String, classPath: String, methodName: String) {
            checkedCalls.add("$classPath->$methodName")
            val javaFile = verifyClass(relPatchPath, classPath) ?: return
            val javaSrc = readStrippedJava(javaFile)
            val methodDeclRegex = Regex(
                """\b(?:public|protected|private|static|final|synchronized|native|abstract)\b[^{;=]*\b${
                    Regex.escape(
                        methodName
                    )
                }\s*\(""",
            )
            if (!methodDeclRegex.containsMatchIn(javaSrc)) {
                failures.add(
                    "$relPatchPath: method '$methodName' not declared in Lme/toidicakhia/extension/$classPath; (${javaFile.name})",
                )
            }
        }

        val ktFiles = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .sortedBy { it.path }
            .toList()

        for (file in ktFiles) {
            val relPath = file.relativeTo(patchesRoot).path.replace('\\', '/')
            val text = file.readText()

            // 1. Every concrete class descriptor resolves to a Java source file.
            for (match in classDescriptorRegex.findAll(text)) {
                verifyClass(relPath, match.groupValues[1])
            }

            // 2. Direct inline Lme/toidicakhia/extension/...;->method( calls.
            for (match in directCallRegex.findAll(text)) {
                verifyMethod(relPath, match.groupValues[1], match.groupValues[2])
            }

            // 3. File-level descriptor constants interpolated as $CONST->method( or ${CONST}->method(.
            val constDescriptors = constDescriptorRegex.findAll(text)
                .associate { it.groupValues[1] to it.groupValues[2] }
            for ((constName, classPath) in constDescriptors) {
                val callRegex =
                    Regex("""(?:\$${Regex.escape(constName)}|\$\{${Regex.escape(constName)}\})->([A-Za-z0-9_]+)\(""")
                for (match in callRegex.findAll(text)) {
                    verifyMethod(relPath, classPath, match.groupValues[1])
                }
            }

            // 4. Locket factory calls (markMethod -> LocketSettings, helperClass -> apply).
            for (match in markMethodRegex.findAll(text)) {
                verifyMethod(relPath, "locket/LocketSettings", match.groupValues[1])
            }
            for (match in helperClassRegex.findAll(text)) {
                verifyMethod(relPath, match.groupValues[1], "apply")
            }
        }

        assertTrue(checkedClasses.isNotEmpty(), "Expected at least one extension class reference to be verified.")
        assertTrue(checkedCalls.isNotEmpty(), "Expected at least one extension method call to be verified.")
        assertTrue(
            failures.isEmpty(),
            "Found ${failures.size} broken smali extension contract reference(s):\n${failures.joinToString("\n")}",
        )
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null &&
                File(dir, "patches/src/main/kotlin").isDirectory &&
                File(dir, "extensions/extension/src/main/java").isDirectory
            ) {
                return dir
            }
            dir = dir?.parentFile
        }
        return null
    }
}
