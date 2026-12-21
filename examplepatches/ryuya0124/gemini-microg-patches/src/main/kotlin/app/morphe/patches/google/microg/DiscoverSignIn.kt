package app.morphe.patches.google.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.google.common.patchLogger
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Change only the error card, preserving the failure code, retry logic and original requests. */
internal fun app.morphe.patcher.patch.BytecodePatchContext.bindDiscoverSignIn() {
    val owner = classDefByStrings("Can't render a stream with status: ").single {
        it.instanceFields.any { f ->
            f.type == "Lcom/google/android/apps/search/googleapp/discover/streamui/surface/TngDiscoverSurface;"
        }
    }
    val context = owner.instanceFields.single { it.type == "Landroid/content/Context;" }
    val callback = classDefByStrings("signed out error").single()
    val marker = callback.methods.mapNotNull { m ->
        val code = m.implementation?.instructions?.toList() ?: return@mapNotNull null
        val at = code.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "signed out error" }
        if (at < 0) return@mapNotNull null
        code.take(at).windowed(2).last { (load, call) ->
            load.opcode == Opcode.SGET_OBJECT &&
                (call as? ReferenceInstruction)?.reference.toString() == "Ljava/util/List;->contains(Ljava/lang/Object;)Z"
        }.first().let { (it as ReferenceInstruction).reference as FieldReference }
    }.single()
    val errors = listOf("Unexpected", "Response", "Authentication").map { kind ->
        classDefByStrings(kind + "ErrorRenderableSlice(errorTime=").single()
    }
    val slice = errors.map { it.superclass }.distinct().single()
    check(classDefBy(marker.type).superclass == slice && marker.type == marker.definingClass)
    val render = mutableClassDefBy(owner).methods.single {
        it.parameterTypes == listOf("I", slice) && it.returnType.startsWith("L")
    }
    check(!AccessFlags.STATIC.isSet(render.accessFlags) && render.implementation!!.registerCount in 5..16)
    // Both locals are free at entry. Never cast p2 itself on a path that rejoins the original method.
    val branches = errors.mapIndexed { i, error ->
        val cause = error.instanceFields.single { it.type == "Ljava/lang/Throwable;" }
        check(AccessFlags.PUBLIC.isSet(cause.accessFlags))
        """
            instance-of v0, p2, ${error.type}
            if-eqz v0, :next_$i
            move-object v1, p2
            check-cast v1, ${error.type}
            iget-object v1, v1, $cause
            goto :classify
            :next_$i
        """.trimIndent()
    }.joinToString("\n")
    render.addInstructionsWithLabels(0, """
        $branches
        goto :keep_error
        :classify
        iget-object v0, p0, $context
        invoke-static {v0, v1}, Lapp/geminipatch/extension/DiscoverSignIn;->shouldOffer(Landroid/content/Context;Ljava/lang/Throwable;)Z
        move-result v0
        if-eqz v0, :keep_error
        sget-object p2, $marker
    """.trimIndent(), ExternalLabel("keep_error", render.getInstruction(0)))
    patchLogger.info("[Discover] Native signed-out card: $render")
}
