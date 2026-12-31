package me.toidicakhia.patches

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SmaliExtensionContractTest {
    private val directCallRegex = Regex(
        """Lme/toidicakhia/extension/([^;\s"${'$'}]+);->([A-Za-z0-9_]+)\(([^)]*)\)""",
    )
    private val instanceInvokePrefixRegex = Regex(
        """\binvoke-(?:virtual|direct|interface|super)(?:/range)?\s+\{(?:[^{}]|\${'$'}\{[^}]*\})*\}\s*,\s*$""",
    )
    private val classDescriptorRegex = Regex("""Lme/toidicakhia/extension/([^;\s"${'$'}]+);""")
    private val constDescriptorRegex = Regex(
        """(?:const\s+)?val\s+([A-Za-z0-9_]+)\s*=\s*"Lme/toidicakhia/extension/([^;\s"${'$'}]+);"""",
    )
    private val immutableMethodRefRegex = Regex(
        """ImmutableMethodReference\s*\(\s*(?:"Lme/toidicakhia/extension/([^;\s"${'$'}]+);"|([A-Za-z0-9_]+))\s*,\s*"([A-Za-z0-9_]+)"\s*,\s*(emptyList\s*\(\s*\)|listOf\s*\(([^)]*)\))\s*,""",
        RegexOption.DOT_MATCHES_ALL,
    )
    private val quotedStringRegex = Regex(""""[^"]*"""")
    private val markMethodRegex = Regex("""markMethod\s*=\s*"([A-Za-z0-9_]+)"""")
    private val helperClassRegex = Regex(
        """helperClass\s*=\s*"Lme/toidicakhia/extension/([^;\s"${'$'}]+);"""",
    )
    private val annotationWithArgsRegex = Regex("""@[A-Za-z0-9_.]+\s*\([^)]*\)""")
    private val annotationRegex = Regex("""@[A-Za-z0-9_.]+""")
    private val javaModifierKeywords = setOf(
        "public", "protected", "private", "static", "final",
        "synchronized", "native", "abstract", "default", "strictfp",
    )

    private data class JavaMethodDecl(
        val isPublic: Boolean,
        val isStatic: Boolean,
        val paramCount: Int,
        val isVarargs: Boolean,
    ) {
        val isPublicStatic: Boolean get() = isPublic && isStatic
        val isPublicInstance: Boolean get() = isPublic && !isStatic
        fun matchesArity(expected: Int): Boolean = if (isVarargs) expected >= paramCount - 1 else expected == paramCount
    }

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
            stripJavaComments(file.readText())
        }

        val failures = mutableListOf<String>()
        val checkedClasses = mutableSetOf<String>()
        val checkedCalls = mutableSetOf<String>()

        fun verifyClass(relPatchPath: String, classPath: String): File? {
            val topLevelPath = classPath.substringBefore('$')
            checkedClasses.add(topLevelPath)
            val javaFile = File(extRoot, "$topLevelPath.java")
            if (!javaFile.isFile) {
                failures.add(
                    "$relPatchPath: missing Java class for Lme/toidicakhia/extension/$classPath; (expected ${javaFile.path})",
                )
                return null
            }
            return javaFile
        }

        fun verifyMethod(
            relPatchPath: String,
            classPath: String,
            methodName: String,
            expectedArity: Int?,
            requiresStatic: Boolean = true,
        ) {
            checkedCalls.add("$classPath->$methodName/${expectedArity ?: "?"}")
            val javaFile = verifyClass(relPatchPath, classPath) ?: return
            val javaSrc = readStrippedJava(javaFile)
            val declarations = findJavaMethodDeclarations(javaSrc, methodName)
            if (declarations.isEmpty()) {
                failures.add(
                    "$relPatchPath: method '$methodName' not declared in Lme/toidicakhia/extension/$classPath; (${javaFile.name})",
                )
                return
            }
            val matchingDecls = declarations.filter {
                if (requiresStatic) it.isPublicStatic else it.isPublicInstance
            }
            val requiredKind = if (requiresStatic) "public static" else "public instance"
            if (matchingDecls.isEmpty()) {
                failures.add(
                    "$relPatchPath: method '$methodName' in Lme/toidicakhia/extension/$classPath; (${javaFile.name}) must be $requiredKind",
                )
                return
            }
            if (expectedArity != null && matchingDecls.none { it.matchesArity(expectedArity) }) {
                val foundArities = matchingDecls.joinToString(", ") {
                    if (it.isVarargs) "${it.paramCount - 1}+" else it.paramCount.toString()
                }
                failures.add(
                    "$relPatchPath: method '$methodName' in Lme/toidicakhia/extension/$classPath; (${javaFile.name}) " +
                        "has $requiredKind arity [$foundArities], expected $expectedArity",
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

            // 2. Direct inline Lme/toidicakhia/extension/...;->method(args) calls.
            for (match in directCallRegex.findAll(text)) {
                val arity = countSmaliParams(match.groupValues[3])
                val requiresStatic = !isInstanceInvoke(text, match.range.first)
                verifyMethod(relPath, match.groupValues[1], match.groupValues[2], arity, requiresStatic)
            }

            // 3. File-level descriptor constants interpolated as $CONST->method(args) or ${CONST}->method(args).
            val constDescriptors = constDescriptorRegex.findAll(text)
                .associate { it.groupValues[1] to it.groupValues[2] }
            for ((constName, classPath) in constDescriptors) {
                val callRegex = Regex(
                    """(?:\$${Regex.escape(constName)}|\$\{${Regex.escape(constName)}\})->([A-Za-z0-9_]+)\(([^)]*)\)""",
                )
                for (match in callRegex.findAll(text)) {
                    val arity = countSmaliParams(match.groupValues[2])
                    val requiresStatic = !isInstanceInvoke(text, match.range.first)
                    verifyMethod(relPath, classPath, match.groupValues[1], arity, requiresStatic)
                }
            }

            // 4. ImmutableMethodReference(descriptorOrConst, "methodName", listOf(...)/emptyList(), ...) calls.
            for (match in immutableMethodRefRegex.findAll(text)) {
                val literalClass = match.groupValues[1]
                val constName = match.groupValues[2]
                val classPath = if (literalClass.isNotEmpty()) {
                    literalClass
                } else {
                    constDescriptors[constName] ?: continue
                }
                val methodName = match.groupValues[3]
                val listExpr = match.groupValues[4]
                val arity = if (listExpr.startsWith("emptyList")) {
                    0
                } else {
                    val listBody = match.groupValues[5]
                    if (listBody.isBlank()) {
                        0
                    } else if (listBody.contains('$')) {
                        null
                    } else {
                        quotedStringRegex.findAll(listBody).count()
                    }
                }
                verifyMethod(relPath, classPath, methodName, arity)
            }

            // 5. Locket factory calls (markMethod -> LocketSettings()V, helperClass -> apply(Activity)V).
            for (match in markMethodRegex.findAll(text)) {
                verifyMethod(relPath, "locket/LocketSettings", match.groupValues[1], 0)
            }
            for (match in helperClassRegex.findAll(text)) {
                verifyMethod(relPath, match.groupValues[1], "apply", 1)
            }

            // 6. Patches referencing extension classes must attach extensions/extension.mpe (directly or via factory).
            if (text.contains("Lme/toidicakhia/extension/")) {
                // Resource-workspace helpers reference extension descriptors without being bytecode
                // patches themselves; real bytecode patches declare compatibility or dependencies.
                val definesBytecodePatch = (text.contains("patch(") || text.contains("patch {")) &&
                    (text.contains("compatibleWith(") || text.contains("dependsOn("))
                val extendsExtension = text.contains("""extendWith("extensions/extension.mpe")""") ||
                    text.contains("locketMarkerPatch(") ||
                    text.contains("locketConfigTogglePatch(") ||
                    text.contains("locketActivityHookPatch(")
                if (definesBytecodePatch && !extendsExtension) {
                    failures.add(
                        "$relPath: references Lme/toidicakhia/extension/... without extendWith(\"extensions/extension.mpe\")",
                    )
                }
            }
        }

        assertTrue(checkedClasses.isNotEmpty(), "Expected at least one extension class reference to be verified.")
        assertTrue(checkedCalls.isNotEmpty(), "Expected at least one extension method call to be verified.")
        assertTrue(
            failures.isEmpty(),
            "Found ${failures.size} broken smali extension contract reference(s):\n${failures.joinToString("\n")}",
        )
    }

    @Test
    fun `distinguishes static and instance smali invoke prefixes`() {
        val instanceSamples = listOf(
            "invoke-virtual {v1, v0}, ",
            "invoke-virtual/range {v0 .. v1}, ",
            "invoke-virtual {v3, v${'$'}caption}, ",
            "invoke-virtual {v${'$'}{reg}}, ",
            "invoke-direct {v0}, ",
            "invoke-interface {v0, v1}, ",
            "invoke-super {p0}, ",
        )
        for (sample in instanceSamples) {
            assertEquals(true, isInstanceInvoke(sample, sample.length), "Expected instance invoke for: $sample")
        }

        val staticSamples = listOf(
            "invoke-static {v0}, ",
            "invoke-static/range {p0 .. p0}, ",
            "invoke-virtual {v0}, Lfoo;->a()V\ninvoke-static {}, ",
            "\"",
        )
        for (sample in staticSamples) {
            assertEquals(false, isInstanceInvoke(sample, sample.length), "Expected static/non-instance for: $sample")
        }
    }

    private fun isInstanceInvoke(text: String, matchStart: Int): Boolean {
        val lineStart = text.lastIndexOf('\n', matchStart - 1).let { if (it < 0) 0 else it + 1 }
        return instanceInvokePrefixRegex.containsMatchIn(text.substring(lineStart, matchStart))
    }

    private fun stripJavaComments(src: String): String {
        val out = StringBuilder(src.length)
        var i = 0
        while (i < src.length) {
            val ch = src[i]
            val next = if (i + 1 < src.length) src[i + 1] else '\u0000'
            when {
                ch == '/' && next == '/' -> {
                    i += 2
                    while (i < src.length && src[i] != '\n') i++
                }
                ch == '/' && next == '*' -> {
                    i += 2
                    while (i + 1 < src.length && !(src[i] == '*' && src[i + 1] == '/')) i++
                    i += 2
                    out.append(' ')
                }
                ch == '"' || ch == '\'' -> {
                    val quote = ch
                    out.append(ch)
                    i++
                    while (i < src.length) {
                        val c = src[i]
                        out.append(c)
                        i++
                        if (c == '\\' && i < src.length) {
                            out.append(src[i])
                            i++
                        } else if (c == quote) {
                            break
                        }
                    }
                }
                else -> {
                    out.append(ch)
                    i++
                }
            }
        }
        return out.toString()
    }

    private fun countSmaliParams(paramDescriptor: String): Int? {
        if (paramDescriptor.isEmpty()) return 0
        if (paramDescriptor.contains('$') || paramDescriptor.contains(' ') || paramDescriptor.contains('\n')) {
            return null
        }
        var count = 0
        var i = 0
        while (i < paramDescriptor.length) {
            when (paramDescriptor[i]) {
                '[' -> i++
                'L' -> {
                    val semi = paramDescriptor.indexOf(';', i + 1)
                    if (semi < 0) return null
                    count++
                    i = semi + 1
                }
                'Z', 'B', 'S', 'C', 'I', 'J', 'F', 'D' -> {
                    count++
                    i++
                }
                else -> return null
            }
        }
        return count
    }

    private fun findJavaMethodDeclarations(javaSrc: String, methodName: String): List<JavaMethodDecl> {
        val result = mutableListOf<JavaMethodDecl>()
        val nameRegex = Regex("""\b${Regex.escape(methodName)}\s*\(""")
        for (match in nameRegex.findAll(javaSrc)) {
            val openParen = match.range.last
            val closeParen = findMatchingParen(javaSrc, openParen) ?: continue
            val afterParams = javaSrc.substring(closeParen + 1).trimStart()
            if (!isMethodBodyFollow(afterParams)) continue

            val prefixStart = findDeclarationPrefixStart(javaSrc, match.range.first)
            val rawPrefix = javaSrc.substring(prefixStart, match.range.first)
                .replace(annotationWithArgsRegex, " ")
                .replace(annotationRegex, " ")
                .trim()
            if (rawPrefix.isEmpty()) continue
            val tokens = rawPrefix.split(Regex("""\s+""")).filter { it.isNotEmpty() }
            if (tokens.size < 2) continue
            // Reject control-flow or expression prefixes that aren't method declarations.
            if (tokens.any { it == "return" || it == "new" || it == "else" || it == "throw" || it.contains('=') }) {
                continue
            }
            val modifierTokens = tokens.takeWhile { it in javaModifierKeywords }
            if (modifierTokens.isEmpty()) continue
            val rawParams = javaSrc.substring(openParen + 1, closeParen)
            val (paramCount, isVarargs) = countJavaParams(rawParams)
            result.add(
                JavaMethodDecl(
                    isPublic = "public" in modifierTokens,
                    isStatic = "static" in modifierTokens,
                    paramCount = paramCount,
                    isVarargs = isVarargs,
                ),
            )
        }
        return result
    }

    private fun findDeclarationPrefixStart(src: String, nameIndex: Int): Int {
        var i = nameIndex - 1
        while (i >= 0) {
            val ch = src[i]
            if (ch == '{' || ch == '}' || ch == ';') {
                return i + 1
            }
            i--
        }
        return 0
    }

    private fun findMatchingParen(src: String, openIndex: Int): Int? {
        var depth = 0
        for (i in openIndex until src.length) {
            when (src[i]) {
                '(' -> depth++
                ')' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return null
    }

    private fun isMethodBodyFollow(afterParams: String): Boolean {
        if (afterParams.startsWith("{")) return true
        if (afterParams.startsWith("throws")) {
            val braceIdx = afterParams.indexOf('{')
            val semiIdx = afterParams.indexOf(';')
            return braceIdx >= 0 && (semiIdx < 0 || braceIdx < semiIdx)
        }
        return false
    }

    private fun countJavaParams(rawParams: String): Pair<Int, Boolean> {
        val cleaned = rawParams
            .replace(annotationWithArgsRegex, " ")
            .replace(annotationRegex, " ")
            .trim()
        if (cleaned.isEmpty()) return 0 to false
        var count = 1
        var angleDepth = 0
        var parenDepth = 0
        var bracketDepth = 0
        for (ch in cleaned) {
            when (ch) {
                '<' -> angleDepth++
                '>' -> if (angleDepth > 0) angleDepth--
                '(' -> parenDepth++
                ')' -> if (parenDepth > 0) parenDepth--
                '[' -> bracketDepth++
                ']' -> if (bracketDepth > 0) bracketDepth--
                ',' -> if (angleDepth == 0 && parenDepth == 0 && bracketDepth == 0) count++
            }
        }
        return count to cleaned.contains("...")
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
