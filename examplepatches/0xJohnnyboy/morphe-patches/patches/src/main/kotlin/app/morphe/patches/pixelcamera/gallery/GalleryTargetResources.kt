package app.morphe.patches.pixelcamera.gallery

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.ResourcePatchContext
import com.reandroid.arsc.chunk.xml.ResXmlDocument
import com.reandroid.arsc.chunk.xml.ResXmlElement
import com.reandroid.arsc.value.DataType
import org.w3c.dom.Element
import org.w3c.dom.Document
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

private const val androidNamespace = "http://schemas.android.com/apk/res/android"
private const val toggleTitle = "pref_camera_replace_google_photos_with_immich_title"
private const val toggleSummary = "pref_camera_replace_google_photos_with_immich_summary"

private fun Document.addImmichPreference(title: String, summary: String) {
    val categories = getElementsByTagName("androidx.preference.PreferenceCategory")
    val general = (0 until categories.length).map { categories.item(it) as Element }
        .single { it.getAttribute("android:key") == "pref_category_general" }
    val toggle = createElement("androidx.preference.SwitchPreferenceCompat")
    toggle.setAttributeNS(androidNamespace, "android:key", replacePhotosKey)
    toggle.setAttributeNS(androidNamespace, "android:title", title)
    toggle.setAttributeNS(androidNamespace, "android:summary", summary)
    toggle.setAttributeNS(androidNamespace, "android:defaultValue", "false")
    // AndroidX reserves Int.MAX_VALUE for preferences with no explicit order.
    toggle.setAttributeNS(androidNamespace, "android:order", (Int.MAX_VALUE - 1).toString())
    general.appendChild(toggle)
}

private fun Document.addImmichQuery() {
    val queries = getElementsByTagName("queries").item(0)
        ?: createElement("queries").also { documentElement.appendChild(it) }
    val immich = createElement("package")
    immich.setAttributeNS(androidNamespace, "android:name", immichPackage)
    queries.appendChild(immich)
}

private fun editRawBinaryXml(file: File, edit: ResXmlDocument.() -> Unit) {
    val document = ResXmlDocument()
    FileInputStream(file).use(document::readBytes)
    document.edit()
    document.refreshFull()
    FileOutputStream(file).use(document::writeBytes)
}

private fun ResXmlElement.addAndroidString(name: String, value: String, attributeId: Int) {
    val attribute = newAttribute()
    attribute.setNamespace(androidNamespace, "android")
    attribute.setName(name, attributeId)
    attribute.setDataAsString(value)
}

private fun ResXmlElement.addAndroidBoolean(name: String, value: Boolean, attributeId: Int) {
    val attribute = newAttribute()
    attribute.setNamespace(androidNamespace, "android")
    attribute.setName(name, attributeId)
    attribute.setDataType(DataType.BOOLEAN)
    attribute.setData(if (value) -1 else 0)
}

private fun ResXmlElement.addAndroidInteger(name: String, value: Int, attributeId: Int) {
    val attribute = newAttribute()
    attribute.setNamespace(androidNamespace, "android")
    attribute.setName(name, attributeId)
    attribute.setDataType(DataType.DEC)
    attribute.setData(value)
}

private fun ResXmlDocument.androidAttributeId(name: String): Int =
    recursiveAttributes().asSequence()
        .first { (it as com.reandroid.arsc.chunk.xml.ResXmlAttribute).let { attr ->
            attr.name == name && attr.uri == androidNamespace
        } }
        .let { (it as com.reandroid.arsc.chunk.xml.ResXmlAttribute).nameId }

// Morphe chooses RAW_ONLY before patches run. Outside Custom Looks, request its
// normal resource decoder lazily, after checking whether another patch already did.
@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
private fun ResourcePatchContext.decodeStockResources() {
    if ("res/values/strings.xml" !in listDecodableFiles("res/values/strings.xml")) {
        decodeOnFirstUse = true
    }
}

val galleryTargetResources = rawResourcePatch(
    name = "Replace Google Photos with Immich",
    description = "Adds a setting to open the Pixel Camera thumbnail in Immich.",
    default = true
) {
    compatibleWith(
        Compatibility(
            packageName = "com.google.android.GoogleCamera",
            name = "Pixel Camera",
            targets = listOf(
                AppTarget("11.1.040.982810059.19", 69703284, false, 37),
                AppTarget("11.3.038.1025013078.20", 69858628, false, 37)
            )
        )
    )
    dependsOn(galleryTargetPatch)

    finalize {
        // Custom Looks writes its compiled resources during execute.
        val apkRoot = get("pinlist.meta").parentFile
        val preferences = File(apkRoot, "res/xml/camera_gm3_preferences.xml")
        if (packageMetadata.versionCode != "69858628" || !preferences.isFile ||
            !File(apkRoot, "resources.arsc").isFile
        ) {
            decodeStockResources()
            val translations = mapOf(
                "values" to ("Replace Google Photos with Immich" to "Open the last photo in Immich from the camera thumbnail"),
                "values-fr" to ("Remplacer Google Photos par Immich" to "Ouvrir la dernière photo dans Immich depuis la miniature")
            )
            for ((locale, labels) in translations) {
                document("res/$locale/strings.xml").use { doc ->
                    for ((id, label) in mapOf(toggleTitle to labels.first, toggleSummary to labels.second)) {
                        val string = doc.createElement("string")
                        string.setAttribute("name", id)
                        string.textContent = label
                        doc.documentElement.appendChild(string)
                    }
                }
            }
            document("res/xml/camera_gm3_preferences.xml").use {
                it.addImmichPreference("@string/$toggleTitle", "@string/$toggleSummary")
            }
            document("AndroidManifest.xml").use { it.addImmichQuery() }
            return@finalize
        }
        editRawBinaryXml(preferences) {
            val general = recursiveElements().asSequence().filterIsInstance<ResXmlElement>()
                .single { element ->
                    element.name == "androidx.preference.PreferenceCategory" &&
                        element.searchAttributeByName("key")?.dataAsString == "pref_category_general"
                }
            val toggle = general.newElement("androidx.preference.SwitchPreferenceCompat")
            toggle.addAndroidString("key", replacePhotosKey, androidAttributeId("key"))
            toggle.addAndroidString("title", "Replace Google Photos with Immich", androidAttributeId("title"))
            toggle.addAndroidString("summary", "Open the last photo in Immich from the camera thumbnail", androidAttributeId("summary"))
            toggle.addAndroidBoolean("defaultValue", false, androidAttributeId("defaultValue"))
            toggle.addAndroidInteger("order", Int.MAX_VALUE - 1, androidAttributeId("order"))
        }
        editRawBinaryXml(File(apkRoot, "AndroidManifest.xml")) {
            val root = documentElement
            val queries = root.getElements("queries").asSequence().firstOrNull()
                ?: root.newElement("queries")
            val packageNode = queries.newElement("package")
            packageNode.addAndroidString("name", immichPackage, androidAttributeId("name"))
        }
    }
}
