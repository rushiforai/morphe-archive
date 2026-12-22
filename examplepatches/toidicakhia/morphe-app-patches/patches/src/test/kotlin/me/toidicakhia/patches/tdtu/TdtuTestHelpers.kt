package me.toidicakhia.patches.tdtu

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

internal const val TEST_ANDROID_NS = "http://schemas.android.com/apk/res/android"

internal fun parseXml(xml: String, namespaceAware: Boolean = false): Document {
    val factory = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = namespaceAware
    }
    return factory.newDocumentBuilder().parse(xml.byteInputStream())
}

internal fun Element.androidAttr(localName: String): String {
    val prefixed = getAttribute("android:$localName")
    if (prefixed.isNotEmpty()) return prefixed
    return getAttributeNS(TEST_ANDROID_NS, localName)
}

internal fun directChildElements(parent: Element, tagName: String): List<Element> =
    (0 until parent.childNodes.length)
        .mapNotNull { parent.childNodes.item(it) as? Element }
        .filter { it.tagName == tagName }

internal fun buildMutableMethod(
    definingClass: String = "LTestTarget;",
    name: String = "target",
    parameters: List<ImmutableMethodParameter> = emptyList(),
    returnType: String = "V",
    accessFlags: Int = AccessFlags.PUBLIC.value,
    registerCount: Int = 6,
    smaliBody: String = "return-void",
): MutableMethod {
    val staging = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        null,
        null,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    staging.addInstructions(0, smaliBody)

    val original = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        null,
        null,
        staging.implementation,
    )
    val mutableClass = ImmutableClassDef(
        definingClass,
        AccessFlags.PUBLIC.value,
        "Ljava/lang/Object;",
        emptyList(),
        null,
        emptySet(),
        emptyList(),
        listOf(original),
    ).toMutable()
    return mutableClass.methods.single()
}

internal fun resolveOptionalTestApk(propertyName: String, envName: String): File? {
    val raw = System.getProperty(propertyName)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envName)?.takeIf { it.isNotBlank() }
        ?: return null
    val file = File(raw)
    return if (file.isFile) file else null
}
