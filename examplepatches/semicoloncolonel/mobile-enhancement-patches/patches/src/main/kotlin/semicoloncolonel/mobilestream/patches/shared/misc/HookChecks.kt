package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Whether any method of [type] already calls into [extensionClass], because
 * another selected patch hooked it first. Lets a shared hook run once when two
 * patches that use it are both selected.
 */
internal fun BytecodePatchContext.callsExtension(type: String, extensionClass: String): Boolean =
    classDefByOrNull(type)?.methods?.any { method ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == extensionClass
        } == true
    } == true
