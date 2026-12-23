package app.template.patches.opera.manifest

import org.w3c.dom.Document
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

private const val NS = "http://schemas.android.com/apk/res/android"
private const val PHONE = "android.permission.READ_BASIC_PHONE_STATE"
private const val STORE = "com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA"
private const val UNRECOGNIZED = "android.permission.AD_SERVICES_CONFIG"
private const val PROP = "android.adservices.AD_SERVICES_CONFIG"
private val ads = setOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private fun fixture(pkg: String): Document {
    val permissions = (ads + PHONE + STORE + UNRECOGNIZED + "android.permission.INTERNET")
        .joinToString("\n") { "<uses-permission a:name=\"$it\" />" }
    val xml = """
        <manifest xmlns:a="$NS" package="$pkg">
            $permissions
            <uses-permission-sdk-23 a:name="com.google.android.gms.permission.AD_ID" />
            <application>
                <property a:name="$PROP" />
                <property a:name="keep.me" />
                <service><property a:name="$PROP" /></service>
            </application>
        </manifest>
    """.trimIndent()
    return DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        .newDocumentBuilder().parse(xml.byteInputStream())
}

private fun names(doc: Document, tag: String): List<String> {
    val nodes = doc.getElementsByTagName(tag)
    return (0 until nodes.length).map { (nodes.item(it) as Element).getAttributeNS(NS, "name") }
}

fun main() {
    val mini = fixture("com.opera.mini.native")
    val miniRemoved = removeTrackingManifestEntries(mini)
    check(miniRemoved.size == 8 && miniRemoved.toSet() == ads + PROP)
    check(names(mini, "uses-permission").toSet() == setOf(PHONE, STORE, UNRECOGNIZED, "android.permission.INTERNET"))
    check(names(mini, "uses-permission-sdk-23").isEmpty())
    check(names(mini, "property") == listOf("keep.me"))
    check(removeTrackingManifestEntries(mini).isEmpty())
    println("PASS Mini: exact ad-only scope, nested removal, unrelated preservation, idempotent transform")

    for (pkg in listOf("com.opera.browser", "com.opera.browser.beta", "com.opera.gx")) {
        val doc = fixture(pkg)
        val removed = removeTrackingManifestEntries(doc)
        check(removed.size == 10 && removed.toSet() == ads + PHONE + STORE + PROP)
        check(names(doc, "uses-permission").toSet() == setOf(UNRECOGNIZED, "android.permission.INTERNET"))
        check(names(doc, "property") == listOf("keep.me"))
        println("PASS $pkg: original policy and parent-correct removal")
    }

    val unknown = fixture("com.example.other")
    val before = names(unknown, "uses-permission")
    check(runCatching { removeTrackingManifestEntries(unknown) }.isFailure)
    check(names(unknown, "uses-permission") == before && names(unknown, "property").size == 3)
    println("PASS unknown package rejected without mutation")
}
