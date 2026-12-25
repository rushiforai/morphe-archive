package app.template.patches.adguardmini

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val SELECTION_NAME = "ginarena.patched.adguardmini.selection.v2"
private const val OLD_SELECTION_NAME = "ginarena.patched.adguardmini.selection.v1"
internal var miniPriorSelection: String? = null
internal val miniSelections = mutableSetOf<String>()

private val miniSessionResource = resourcePatch {
    execute {
        miniSelections.clear()
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AdGuard Mini manifest has no application")
            val oldMarkerPresent = (0 until app.childNodes.length).any { i ->
                val node = app.childNodes.item(i) as? Element
                node?.tagName == "meta-data" && node.getAttributeNS(ANDROID_NS, "name") == OLD_SELECTION_NAME
            }
            if (oldMarkerPresent) throw PatchException("AdGuard Mini earlier patch revision; patch the stock APK instead.")
            val values = (0 until app.childNodes.length).mapNotNull { i ->
                val node = app.childNodes.item(i) as? Element ?: return@mapNotNull null
                if (node.tagName == "meta-data" && node.getAttributeNS(ANDROID_NS, "name") == SELECTION_NAME)
                    node.getAttributeNS(ANDROID_NS, "value") else null
            }
            if (values.size > 1) throw PatchException("AdGuard Mini selection markers are inconsistent; patch the stock APK instead.")
            miniPriorSelection = values.singleOrNull()
        }
    }
    finalize {
        val selection = "v2:" + miniSelections.sorted().joinToString(",")
        if (miniPriorSelection != null && miniPriorSelection != selection)
            throw PatchException("AdGuard Mini patch selection changed; patch the stock APK instead.")
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AdGuard Mini manifest has no application")
            val node = (0 until app.childNodes.length).mapNotNull { i ->
                val child = app.childNodes.item(i) as? Element ?: return@mapNotNull null
                if (child.tagName == "meta-data" && child.getAttributeNS(ANDROID_NS, "name") == SELECTION_NAME) child else null
            }.singleOrNull() ?: doc.createElement("meta-data").also {
                it.setAttributeNS(ANDROID_NS, "android:name", SELECTION_NAME)
                app.appendChild(it)
            }
            node.setAttributeNS(ANDROID_NS, "android:value", selection)
        }
    }
}

/** Reject recognizable older unmarked modifications; not a general tamper check. */
internal val miniSessionPatch = bytecodePatch {
    dependsOn(miniSessionResource)
    execute {
        if (miniPriorSelection == null) {
            fun isFieldReturn(type: String, name: String, fieldType: String, fieldName: String): Boolean {
                val method = classDefByOrNull(type)?.methods?.firstOrNull {
                    it.name == name && (if (type == "LB/b\$a;") it.parameterTypes.size == 1
                        else it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/Boolean;")
                }
                    ?: throw PatchException("AdGuard Mini patch-state anchor missing; patch the stock APK instead.")
                val insns = method.implementation?.instructions?.toList().orEmpty()
                val field = (insns.firstOrNull() as? ReferenceInstruction)?.reference as? FieldReference
                return insns.size >= 2 && insns[0].opcode == Opcode.SGET_OBJECT &&
                    field?.definingClass == fieldType && field.name == fieldName && insns[1].opcode == Opcode.RETURN_OBJECT
            }
            if (isFieldReturn("LB/b\$a;", "a", "LB/b;", "Valid") ||
                isFieldReturn("LL/w;", "c", "Ljava/lang/Boolean;", "FALSE"))
                throw PatchException("AdGuard Mini prior unmarked patch state is unknown; patch the stock APK instead.")
        }
    }
}
