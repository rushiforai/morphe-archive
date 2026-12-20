package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableAnnotation
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.ByteArrayInputStream
import java.io.StringWriter
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NamedNodeMap
import org.w3c.dom.Node
import org.w3c.dom.NodeList

internal val testRepoRoot: Path by lazy {
    val wd = Path.of("").toAbsolutePath().normalize()
    generateSequence(wd) { it.parent }
        .firstOrNull { Files.isRegularFile(it.resolve("settings.gradle.kts")) }
        ?: error("Could not locate repository root from $wd")
}

internal fun repoPath(relative: String): Path = testRepoRoot.resolve(relative)

internal fun repoText(relative: String, normalizeCrlf: Boolean = true): String =
    Files.readString(repoPath(relative), StandardCharsets.UTF_8).let { text ->
        if (normalizeCrlf) text.replace("\r\n", "\n") else text
    }

internal fun repoJson(relative: String): JsonObject =
    JsonParser.parseString(repoText(relative, normalizeCrlf = false)).asJsonObject

internal fun collectRepoSources(
    vararg relativeRoots: String,
    extensions: Set<String> = setOf("kt", "java"),
): String = relativeRoots.joinToString("\n") { rel ->
    Files.walk(repoPath(rel)).use { paths ->
        paths.filter { p ->
            Files.isRegularFile(p) && p.fileName.toString().substringAfterLast('.', "") in extensions
        }.sorted().map { Files.readString(it, StandardCharsets.UTF_8).replace("\r\n", "\n") }
            .toList().joinToString("\n")
    }
}

internal fun String.countExact(needle: String): Int = split(needle).size - 1

internal fun String.substringBetween(startToken: String, endToken: String): String {
    val start = indexOf(startToken)
    check(start >= 0) { "Missing start token: $startToken" }
    val end = indexOf(endToken, start + startToken.length)
    check(end > start) { "Missing end token: $endToken" }
    return substring(start, end)
}

internal fun sha256Upper(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02X".format(it) }

internal fun testFixtureBytes(path: String): ByteArray =
    checkNotNull(object {}.javaClass.getResourceAsStream(path)) { "Missing fixture $path" }
        .use { it.readBytes() }

internal fun testFixtureText(path: String): String = String(testFixtureBytes(path), StandardCharsets.UTF_8)

internal fun parseTestXml(bytes: ByteArray, namespaceAware: Boolean = true): Document =
    DocumentBuilderFactory.newInstance().apply { isNamespaceAware = namespaceAware }
        .newDocumentBuilder().parse(ByteArrayInputStream(bytes))

internal fun parseTestXml(xml: String, namespaceAware: Boolean = true): Document =
    parseTestXml(xml.toByteArray(StandardCharsets.UTF_8), namespaceAware)

internal fun serializeTestXml(document: Document): String = StringWriter().also { writer ->
    TransformerFactory.newInstance().newTransformer().apply {
        setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes")
        setOutputProperty(OutputKeys.INDENT, "no")
    }.transform(DOMSource(document), StreamResult(writer))
}.toString()

internal fun NodeList.asNodeList(): List<Node> = (0 until length).map(::item)
internal fun NamedNodeMap.asNodeList(): List<Node> = (0 until length).map(::item)

internal fun Document.xmlElementsByTag(tagName: String): List<Element> =
    getElementsByTagName("*").asNodeList().filterIsInstance<Element>().filter {
        (it.localName ?: it.tagName.substringAfter(':')) == tagName
    }

internal fun Element.xmlChildElements(tagName: String): List<Element> =
    getElementsByTagName("*").asNodeList().filterIsInstance<Element>().filter {
        (it.localName ?: it.tagName.substringAfter(':')) == tagName
    }

internal fun Element.testAndroidAttr(localName: String): String? =
    getAttributeNS(ANDROID_NS, localName).takeIf { it.isNotBlank() }
        ?: attributes.asNodeList().firstOrNull {
            it.localName == localName && it.namespaceURI == ANDROID_NS
        }?.nodeValue
        ?: getAttribute("android:$localName").takeIf { it.isNotBlank() }

internal fun Document.countTestAndroidKey(key: String): Int =
    documentElement.getElementsByTagName("*").elements().count { it.testAndroidAttr("key") == key }

internal fun testMethod(
    owner: String,
    name: String,
    params: List<String> = emptyList(),
    ret: String = "V",
    accessFlags: Int = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    regs: Int = 4,
    smali: String? = null,
    withLabels: Boolean = false,
): MutableMethod = ImmutableMethod(
    owner,
    name,
    params.map { ImmutableMethodParameter(it, emptySet<ImmutableAnnotation>(), null) },
    ret,
    accessFlags,
    emptySet(),
    emptySet(),
    MutableMethodImplementation(regs),
).toMutable().apply {
    if (smali != null) {
        val text = smali.trimIndent()
        if (withLabels) addInstructionsWithLabels(0, text) else addInstructions(0, text)
    }
}

internal fun testClassDef(
    type: String,
    flags: Int = AccessFlags.PUBLIC.value,
    superClass: String = "Ljava/lang/Object;",
    methods: List<Method> = emptyList(),
): ImmutableClassDef = ImmutableClassDef(type, flags, superClass, emptyList(), null, emptySet(), emptyList(), methods)

internal fun testMutableClassDef(
    type: String,
    flags: Int = AccessFlags.PUBLIC.value,
    superClass: String = "Ljava/lang/Object;",
    methods: List<Method> = emptyList(),
): MutableClass = MutableClass(testClassDef(type, flags, superClass, methods))

internal fun Method.insnsList(): List<Instruction> = checkNotNull(implementation).instructions.toList()

internal fun gboardLookup(classes: List<ClassDef>): (String) -> MutableClass {
    val byType = classes.associateBy { it.type }
    val cache = hashMapOf<String, MutableClass>()
    return { type -> cache.getOrPut(type) { MutableClass(byType.getValue(type)) } }
}
