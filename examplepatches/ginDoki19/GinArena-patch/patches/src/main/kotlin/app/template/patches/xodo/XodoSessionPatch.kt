package app.template.patches.xodo

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val SELECTION_NAME = "ginarena.patched.xodo.selection.v1"
internal var xodoPriorSelection: String? = null
internal val xodoSelections = mutableSetOf<String>()

private val xodoSessionResource = resourcePatch {
    execute {
        xodoSelections.clear()
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Xodo manifest has no application")
            val values = (0 until app.childNodes.length).mapNotNull { i ->
                val node = app.childNodes.item(i) as? Element ?: return@mapNotNull null
                if (node.tagName == "meta-data" && node.getAttributeNS(ANDROID_NS, "name") == SELECTION_NAME)
                    node.getAttributeNS(ANDROID_NS, "value") else null
            }
            if (values.size > 1) throw PatchException("Xodo selection markers are inconsistent; patch the stock APK instead.")
            xodoPriorSelection = values.singleOrNull()
        }
    }
    finalize {
        val selection = "v1:" + xodoSelections.sorted().joinToString(",")
        if (xodoPriorSelection != null && xodoPriorSelection != selection)
            throw PatchException("Xodo patch selection changed; patch the stock APK instead.")
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Xodo manifest has no application")
            val existing = (0 until app.childNodes.length).mapNotNull { i ->
                val node = app.childNodes.item(i) as? Element ?: return@mapNotNull null
                if (node.tagName == "meta-data" && node.getAttributeNS(ANDROID_NS, "name") == SELECTION_NAME) node else null
            }.singleOrNull()
            val node = existing ?: doc.createElement("meta-data").also {
                it.setAttributeNS(ANDROID_NS, "android:name", SELECTION_NAME)
                app.appendChild(it)
            }
            node.setAttributeNS(ANDROID_NS, "android:value", selection)
        }
    }
}

/** Reject recognizable unmarked legacy modifications; this is not general tamper detection. */
internal val xodoSessionPatch = bytecodePatch {
    dependsOn(xodoSessionResource)
    execute {
        if (xodoPriorSelection == null) {
            val pro = classDefByOrNull("LUd/n;")?.methods?.singleOrNull {
                it.name == "u" && it.returnType == "Z" && it.parameterTypes.isEmpty()
            } ?: throw PatchException("Xodo Pro state anchor missing; patch the stock APK instead.")
            val first = pro.implementation?.instructions?.firstOrNull()
            val premodifiedPro = first?.opcode == Opcode.CONST_4 &&
                (first as? WideLiteralInstruction)?.wideLiteral == 1L
            val host = classDefByOrNull(SPOOF_HOST_TYPE)
                ?: throw PatchException("Xodo signature anchor missing; patch the stock APK instead.")
            val premodifiedSpoof = "Landroid/os/Parcelable\$Creator;" in host.interfaces ||
                host.methods.any { it.name == "install" }
            if (premodifiedPro || premodifiedSpoof)
                throw PatchException("Xodo prior unmarked patch state is unknown; patch the stock APK instead.")
        }
    }
}
