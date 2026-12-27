package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.util.findMutableMethodOf
import java.util.logging.Logger

private const val FDL_TASK_CLASS = "Lcom/google/android/apps/photos/firebase/FirebaseDeepLinkProviderTask;"
private const val RESOLVER_CLASS = "Lapp/morphe/extension/shared/patches/DynamicLinkResolver;"

/**
 * Injects an HTTPS redirect resolution fallback into Google Photos' FirebaseDeepLinkProviderTask
 * so {@code photos.app.goo.gl} shared album URLs resolve cleanly even when MicroG/GmsCore does
 * not expose the rewritten {@code firebase.dynamiclinks.service.START} action.
 */
internal fun BytecodePatchContext.applyGmsCoreDynamicLinks() {
    val logger = Logger.getLogger("GmsCoreDynamicLinks")

    val taskClass = classDefByOrNull(FDL_TASK_CLASS)
    if (taskClass == null) {
        logger.warning("FirebaseDeepLinkProviderTask not found; skipping dynamic links fallback hook")
        return
    }

    val intentField = taskClass.fields.firstOrNull { it.type == "Landroid/content/Intent;" }
    if (intentField == null) {
        logger.warning("Intent field not found on FirebaseDeepLinkProviderTask; skipping hook")
        return
    }

    val executeMethod = taskClass.methods.firstOrNull { method ->
        method.name != "<init>" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            method.returnType != "Ljava/util/concurrent/Executor;" &&
            method.returnType.startsWith("L")
    }
    if (executeMethod == null) {
        logger.warning("Background execute method not found on FirebaseDeepLinkProviderTask; skipping hook")
        return
    }

    val taskResultType = executeMethod.returnType
    val taskResultClass = classDefByOrNull(taskResultType)
    if (taskResultClass == null) {
        logger.warning("TaskResult class $taskResultType not found; skipping hook")
        return
    }

    val taskResultInit = taskResultClass.methods.firstOrNull { m ->
        m.name == "<init>" &&
            m.parameterTypes.size == 3 &&
            m.parameterTypes[0].toString() == "I" &&
            m.parameterTypes[1].toString() == "Ljava/lang/Exception;" &&
            m.parameterTypes[2].toString() == "Ljava/lang/String;"
    }
    val extrasGetter = taskResultClass.methods.firstOrNull { m ->
        m.parameterTypes.isEmpty() && m.returnType == "Landroid/os/Bundle;"
    }
    if (taskResultInit == null || extrasGetter == null) {
        logger.warning("TaskResult constructor or Bundle getter not found on $taskResultType; skipping hook")
        return
    }

    val mutableMethod = mutableClassDefBy(taskClass).findMutableMethodOf(executeMethod)
    val impl = mutableMethod.implementation
    if (impl == null || impl.registerCount < 6 || impl.registerCount > 15) {
        logger.warning("Unexpected register count (${impl?.registerCount}) on ${executeMethod.name}; skipping hook")
        return
    }

    mutableMethod.addInstructions(
        0,
        """
            iget-object v0, p0, $FDL_TASK_CLASS->${intentField.name}:Landroid/content/Intent;
            invoke-static {v0}, $RESOLVER_CLASS->resolve(Landroid/content/Intent;)Landroid/net/Uri;
            move-result-object v0
            if-eqz v0, :fallback_gms_fdl
            new-instance v1, $taskResultType
            const/16 v2, 0xc8
            const/4 v3, 0x0
            invoke-direct {v1, v2, v3, v3}, $taskResultType-><init>(ILjava/lang/Exception;Ljava/lang/String;)V
            invoke-virtual {v1}, $taskResultType->${extrasGetter.name}()Landroid/os/Bundle;
            move-result-object v2
            const-string v3, "extra_deep_link_uri"
            invoke-virtual {v2, v3, v0}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V
            return-object v1
            :fallback_gms_fdl
            nop
        """.trimIndent(),
    )
}
