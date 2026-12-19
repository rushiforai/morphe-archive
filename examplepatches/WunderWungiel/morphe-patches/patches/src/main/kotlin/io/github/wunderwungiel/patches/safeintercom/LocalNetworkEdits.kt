package io.github.wunderwungiel.patches.safeintercom

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

internal object LocalNetworkEdits {
    const val permission = "android.permission.ACCESS_LOCAL_NETWORK"
    const val activityType = "Lru/beward/intercom/app/AppActivity;"
    const val helperType = "Lio/github/wunderwungiel/patches/safeintercom/runtime/LocalNetworkPermission;"
    private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

    /** Appends the permission after the last existing `uses-permission`; refuses to duplicate it. */
    fun addPermission(manifest: Document) {
        val root = manifest.documentElement
        val existing = (0 until manifest.getElementsByTagName("uses-permission").length)
            .map { manifest.getElementsByTagName("uses-permission").item(it) as Element }
        if (existing.any { it.getAttributeNS(ANDROID_NS, "name") == permission }) {
            throw PatchException("SAFE Intercom already declares $permission; the input is not the analyzed original.")
        }
        val element = manifest.createElement("uses-permission")
        element.setAttributeNS(ANDROID_NS, "android:name", permission)
        val last = existing.lastOrNull()
        if (last != null) root.insertBefore(element, last.nextSibling) else root.insertBefore(element, root.firstChild)
    }

    /** Inserts `LocalNetworkPermission.request(this)` as the first instruction of `AppActivity.onResume()V`. */
    fun hookOnResume(lookup: (String) -> MutableClass) {
        val type = lookup(activityType)
        if (type.type != activityType) throw failure()
        val method = type.methods.singleOrNull {
            it.name == "onResume" && it.returnType == "V" && it.parameterTypes.isEmpty()
        } ?: throw failure()
        val body = method.implementation as? MutableMethodImplementation ?: throw failure()
        // invoke-static encodes registers in four bits; `this` is the last register of a parameterless instance method.
        if (body.registerCount !in 1..16) throw failure()
        val alreadyHooked = body.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == helperType
        }
        if (alreadyHooked) throw PatchException("SAFE Intercom is already patched; the input is not the analyzed original.")
        body.addInstruction(0, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, body.registerCount - 1, 0, 0, 0, 0,
            ImmutableMethodReference(helperType, "request", listOf("Landroid/app/Activity;"), "V")))
    }

    private fun failure() =
        PatchException("Unexpected SAFE Intercom AppActivity.onResume; no edits were applied.")
}
