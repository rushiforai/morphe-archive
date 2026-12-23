package app.template.patches.opera.manifest

import com.android.apksig.ApkVerifier
import com.android.apksig.internal.apk.AndroidBinXmlParser as Xml
import java.io.File
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.zip.ZipFile
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

// Google apksig 8.6.0. Read only. Run on an isolated directory of original APKs.
private const val ANDROID = "http://schemas.android.com/apk/res/android"
private const val AD_ID = "com.google.android.gms.permission.AD_ID"
private const val BETA = "com.opera.browser.beta"

fun main(args: Array<String>) {
    require(args.size in 1..2 && (args.size == 1 || args[1] == "--patched"))
    val patched = args.size == 2
    val files = File(args.first()).listFiles()!!.filter { it.extension == "apk" }.sortedBy { it.name }
    require(files.size == 47) { "Expected the complete 105.1.5290.91889 input" }
    val signers = mutableSetOf<String>()
    val splits = mutableSetOf<String>()
    val declaring = mutableSetOf<String>()
    val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
    for (file in files) {
        val result = ApkVerifier.Builder(file).setMinCheckedPlatformVersion(29).build().verify()
        check(result.isVerified) { "Signature verification failed for ${file.name}: ${result.errors}" }
        val cert = result.signerCertificates.single()
        signers += MessageDigest.getInstance("SHA-256").digest(cert.encoded).joinToString("") { "%02x".format(it) }
        check(signers.size == 1) { "Mixed signing identities" }
        if (!patched) check(signers.single() == "5d6afbf87f652af04647ada0df634cf22370900b164b09d50bd23aa2cb5285b8") {
            "Signer differs from evidence/ANALYSIS.md"
        }
        val bytes = ZipFile(file).use { zip ->
            zip.getInputStream(zip.getEntry("AndroidManifest.xml")).use { it.readBytes() }
        }
        val xml = Xml(ByteBuffer.wrap(bytes))
        // Project elements and policy-relevant attributes only, preserving nesting.
        val doc = factory.newDocumentBuilder().newDocument()
        val stack = mutableListOf<Element>()
        while (xml.next() != Xml.EVENT_END_DOCUMENT) {
            when (xml.eventType) {
                Xml.EVENT_START_ELEMENT -> {
                    val e = doc.createElement(xml.name)
                    (stack.lastOrNull() ?: doc).appendChild(e)
                    stack += e
                    for (i in 0 until xml.attributeCount) {
                        val name = xml.getAttributeName(i)
                        val ns = xml.getAttributeNamespace(i)
                        if (stack.size == 1 && ns.isNullOrEmpty() && name in setOf("package","split")) {
                            e.setAttribute(name, xml.getAttributeStringValue(i))
                        } else if (ns == ANDROID && name == "versionCode" && stack.size == 1) {
                            check(xml.getAttributeIntValue(i) == 1910506306)
                            e.setAttribute("versionCode", "1910506306")
                        } else if (ns == ANDROID && name == "name" && e.tagName in
                            setOf("property","uses-permission","uses-permission-sdk-23")) {
                            e.setAttributeNS(ANDROID, "android:name", xml.getAttributeStringValue(i))
                        }
                    }
                }
                Xml.EVENT_END_ELEMENT -> stack.removeAt(stack.lastIndex)
            }
        }
        val root = doc.documentElement
        check(root.getAttribute("package") == BETA && root.hasAttribute("versionCode"))
        val split = root.getAttribute("split").ifEmpty { "base" }
        check(splits.add(split)) { "Duplicate split $split" }
        check(file.name == if (split == "base") "base.apk" else "split_$split.apk")
        val removed = removeTrackingManifestEntries(doc)
        val expected = when (split) {
            "base" -> setOf(AD_ID, "android.permission.READ_BASIC_PHONE_STATE",
                "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
                "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA")
            "pangle_ads" -> setOf(AD_ID)
            else -> emptySet()
        }
        if (patched) check(removed.isEmpty()) { "Residual tracking declarations in $split: $removed" }
        else check(removed.size == expected.size && removed.toSet() == expected)
        if (AD_ID in removed) declaring += split
        check(removeTrackingManifestEntries(doc).isEmpty())
        if (!patched && removed.isNotEmpty()) println("$split removed in memory: $removed")
    }
    if (!patched) check(declaring == setOf("base","pangle_ads")) { "Unexpected AD_ID owners $declaring" }
    check("base" in splits && "pangle_ads" in splits)
    println("Verified ${files.size} APKs. Common signer SHA256 ${signers.single()}")
    println("Manifest projection test only. No repacking or device execution.")
}
