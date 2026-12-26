package io.github.wunderwungiel.patches.stepsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/** Restores the SDK entry points virtualized in the analyzed build. See the analysis record. */
internal object SdkCallbacks {
    data class Spec(val type: String, val name: String, val parameters: List<String>, val result: String,
        val asset: String, val body: String)

    private fun receiver(type: String, asset: String, body: String) = Spec(type, "onReceive",
        listOf("Landroid/content/Context;", "Landroid/content/Intent;"), "V", asset, body)
    private fun task(type: String, asset: String, body: String) = Spec(type, "doInBackground",
        listOf("[Ljava/lang/Object;"), "Ljava/lang/Object;", asset, body)
    private fun worker(type: String, asset: String, body: String) = Spec(type, "doWork", emptyList(), "Lwu7;", asset, body)

    val specs = listOf(
        receiver("Lfp6;", "NpmrQUxGEelUGioI", """
            if-eqz p2, :done
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            sget-object v1, Lfp6;->b:Ljava/util/List;
            invoke-interface {v1, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0, p1}, Lfp6;->a(Landroid/content/Context;)V
            :done
            return-void
        """),
        receiver("Lw80;", "S5nBQLUa6ypgp5XG", """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "android.media.AUDIO_BECOMING_NOISY"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            iget-object v0, p0, Lw80;->b:Lrud;
            new-instance v1, Lj1;
            const/16 v2, 0xb
            invoke-direct {v1, p0, v2}, Lj1;-><init>(Ljava/lang/Object;B)V
            invoke-virtual {v0, v1}, Lrud;->e(Ljava/lang/Runnable;)V
            :done
            return-void
        """),
        receiver("Loi5;", "RWxOsC7Q7gkDENB8", """
            sget-object v0, Lpi5;->j:Ljava/lang/Object;
            monitor-enter v0
            :try_start
            sget-object v1, Lpi5;->k:La60;
            invoke-interface {v1}, Ljava/util/Map;->values()Ljava/util/Collection;
            move-result-object v1
            invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;
            move-result-object v1
            :loop
            invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
            move-result v2
            if-eqz v2, :end
            invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object v2
            check-cast v2, Lpi5;
            invoke-virtual {v2}, Lpi5;->e()V
            goto :loop
            :end
            monitor-exit v0
            :try_end
            iget-object v0, p0, Loi5;->a:Landroid/content/Context;
            invoke-virtual {v0, p0}, Landroid/content/Context;->unregisterReceiver(Landroid/content/BroadcastReceiver;)V
            return-void
            :failed
            move-exception v1
            monitor-exit v0
            throw v1
            .catchall {:try_start .. :try_end} :failed
        """),
        receiver("Lh9j;", "aEKORFP6HEfkov3f", """
            iget-object v0, p0, Lh9j;->a:Lv1k;
            invoke-virtual {v0}, Lv1k;->k0()V
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v1
            const-string v2, "android.net.conn.CONNECTIVITY_CHANGE"
            invoke-virtual {v2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :done
            iget-object v1, v0, Lv1k;->e:Ll8j;
            invoke-static {v1}, Lv1k;->T(Lu0k;)V
            invoke-virtual {v1}, Ll8j;->e2()Z
            move-result v1
            iget-boolean v2, p0, Lh9j;->c:Z
            if-eq v1, v2, :done
            iput-boolean v1, p0, Lh9j;->c:Z
            new-instance v2, Lbyi;
            invoke-direct {v2, p0, v1}, Lbyi;-><init>(Lh9j;Z)V
            invoke-virtual {v0}, Lv1k;->U0()Ldri;
            move-result-object v0
            invoke-virtual {v0, v2}, Ldri;->j2(Ljava/lang/Runnable;)V
            :done
            return-void
        """),
        receiver("Lwwg;", "LNRhSxqr6pgooQxb", """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "android.intent.action.SCREEN_OFF"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :present
            const/4 v1, 0x0
            iput-boolean v1, p0, Lwwg;->a:Z
            return-void
            :present
            const-string v1, "android.intent.action.USER_PRESENT"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            const/4 v0, 0x1
            iput-boolean v0, p0, Lwwg;->a:Z
            :done
            return-void
        """),
        receiver("Landroidx/work/impl/utils/ForceStopRunnable\$BroadcastReceiver;", "iJBAVJe5NHsgA6Ju", """
            if-eqz p2, :done
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "ACTION_FORCE_STOP_RESCHEDULE"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-static {p1}, Lnr5;->c(Landroid/content/Context;)V
            :done
            return-void
        """),
        receiver("Landroidx/work/impl/diagnostics/DiagnosticsReceiver;", "rI9AOp2oiAT3xKm4", """
            if-eqz p2, :done
            invoke-static {p1}, Ljxf;->d(Landroid/content/Context;)Ljxf;
            move-result-object v0
            new-instance v1, Lfm9;
            const-class v2, Landroidx/work/impl/workers/DiagnosticsWorker;
            invoke-direct {v1, v2}, Lfm9;-><init>(Ljava/lang/Class;)V
            invoke-virtual {v1}, Lyva;->a()Lwxf;
            move-result-object v1
            invoke-virtual {v0, v1}, Ljxf;->b(Lwxf;)V
            :done
            return-void
        """),
        receiver("Landroidx/glance/appwidget/MyPackageReplacedReceiver;", "eYp6imCr1pTNPpIY", """
            new-instance v0, Lix7;
            const/16 v1, 0x16
            invoke-direct {v0, v1}, Lix7;-><init>(B)V
            invoke-static {p1, v0}, Lhge;->N(Landroid/content/Context;Lkotlin/jvm/functions/Function1;)Z
            move-result v0
            if-nez v0, :done
            sget-object v0, Lik4;->a:Lxz3;
            new-instance v1, Lh30;
            const/4 v2, 0x0
            const/4 v3, 0x2
            invoke-direct {v1, p1, v2, v3}, Lh30;-><init>(Landroid/content/Context;La93;B)V
            invoke-static {p0, v0, v1}, Liyi;->z(Landroid/content/BroadcastReceiver;Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;)V
            :done
            return-void
        """),
        receiver("Lcom/facebook/AuthenticationTokenManager\$CurrentAuthenticationTokenChangedBroadcastReceiver;", "5oZfXqRqEFAm0ANa", """
            invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            return-void
        """),
        receiver("Lcom/facebook/CurrentAccessTokenExpirationBroadcastReceiver;", "Opzz2AptyfeaAWOi", """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "com.facebook.sdk.ACTION_CURRENT_ACCESS_TOKEN_CHANGED"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-static {}, Lza5;->g()Z
            move-result v0
            if-eqz v0, :done
            sget-object v0, Lmr2;->X:Lcc5;
            invoke-virtual {v0}, Lcc5;->r()Lmr2;
            move-result-object v0
            iget-object v1, v0, Lmr2;->i:Ljava/lang/Object;
            check-cast v1, Lh5;
            invoke-virtual {v0, v1, v1}, Lmr2;->M(Lh5;Lh5;)V
            :done
            return-void
        """),
        receiver("Lcom/singular/sdk/SingularInstallReceiver;", "trLLkJYDWeObygLX", """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "com.android.vending.INSTALL_REFERRER"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            const-string v0, "referrer"
            invoke-virtual {p2, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, Lcom/singular/sdk/internal/Utils;->isEmptyOrNull(Ljava/lang/String;)Z
            move-result v1
            if-nez v1, :done
            invoke-static {p1, v0}, Lcom/singular/sdk/internal/Utils;->saveCSIReferrer(Landroid/content/Context;Ljava/lang/String;)V
            :done
            return-void
        """),
        receiver("Lcom/singular/sdk/internal/NetworkMonitor\$NetworkChange;", "wjJNp11auAvOSIA9", """
            iget-object v0, p0, Lcom/singular/sdk/internal/NetworkMonitor${'$'}NetworkChange;->apiManager:Lcom/singular/sdk/internal/ApiManager;
            invoke-static {p1, v0}, Lcom/singular/sdk/internal/NetworkMonitor;->notifyNetworkChange(Landroid/content/Context;Lcom/singular/sdk/internal/ApiManager;)V
            return-void
        """),
        receiver("Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/AlarmManagerSchedulerBroadcastReceiver;", "l4uKcgc1E2mBRWJ3", """
            invoke-virtual {p2}, Landroid/content/Intent;->getData()Landroid/net/Uri;
            move-result-object v0
            const-string v1, "backendName"
            invoke-virtual {v0, v1}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            const-string v2, "extras"
            invoke-virtual {v0, v2}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v2
            const-string v3, "priority"
            invoke-virtual {v0, v3}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            invoke-static {v0}, Ljava/lang/Integer;->valueOf(Ljava/lang/String;)Ljava/lang/Integer;
            move-result-object v0
            invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
            move-result v0
            invoke-static {v0}, Lsza;->b(I)Lqza;
            move-result-object v3
            invoke-static {p1}, Loke;->b(Landroid/content/Context;)V
            invoke-static {}, Lqg0;->a()Lihh;
            move-result-object v0
            invoke-virtual {v0, v1}, Lihh;->J(Ljava/lang/String;)V
            iput-object v3, v0, Lihh;->i:Ljava/lang/Object;
            if-eqz v2, :ready
            const/4 v1, 0x0
            invoke-static {v2, v1}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
            move-result-object v1
            iput-object v1, v0, Lihh;->e:Ljava/lang/Object;
            :ready
            invoke-virtual {v0}, Lihh;->z()Lqg0;
            move-result-object v2
            invoke-static {}, Loke;->a()Loke;
            move-result-object v0
            iget-object v1, v0, Loke;->d:Lffg;
            const-string v0, "attemptNumber"
            const/4 v3, 0x0
            invoke-virtual {p2, v0, v3}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I
            move-result v3
            new-instance v4, Lio/github/wunderwungiel/patches/stepsapp/runtime/TransportCompletion;
            invoke-direct {v4}, Lio/github/wunderwungiel/patches/stepsapp/runtime/TransportCompletion;-><init>()V
            new-instance v0, Le05;
            invoke-direct {v0, v1, v2, v3, v4}, Le05;-><init>(Lffg;Lqg0;ILjava/lang/Runnable;)V
            iget-object v1, v1, Lffg;->e:Ljava/lang/Object;
            check-cast v1, Ljava/util/concurrent/Executor;
            invoke-interface {v1, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
            return-void
        """),
        task("Loe5;", "pgmAIH43sMdSquUR", """
            check-cast p1, [Ljava/lang/String;
            invoke-virtual {p0, p1}, Loe5;->a([Ljava/lang/String;)Ljava/lang/Boolean;
            move-result-object v0
            return-object v0
        """),
        task("Lwjf;", "Hil0AkYOsrKf4IOS", """
            check-cast p1, [Ljava/lang/Void;
            invoke-virtual {p0, p1}, Lwjf;->a([Ljava/lang/Void;)[Ljava/lang/String;
            move-result-object v0
            return-object v0
        """),
        task("Luni;", "FfGLpMkQ4BfmJSRn", """
            iget-object v0, p0, Ltni;->b:Lw7i;
            const/4 v1, 0x0
            iput-object v1, v0, Lw7i;->e:Ljava/lang/Object;
            return-object v1
        """),
        task("Lvni;", "xrtOhI0cKa0R7m33", """
            iget-object v0, p0, Lvni;->d:Lorg/json/JSONObject;
            iget-byte v1, p0, Lvni;->f:B
            if-eqz v1, :serialize
            iget-object v1, p0, Ltni;->b:Lw7i;
            iget-object v2, v1, Lw7i;->e:Ljava/lang/Object;
            check-cast v2, Lorg/json/JSONObject;
            invoke-static {v0, v2}, Lpni;->e(Lorg/json/JSONObject;Lorg/json/JSONObject;)Z
            move-result v2
            if-eqz v2, :changed
            const/4 v0, 0x0
            return-object v0
            :changed
            iput-object v0, v1, Lw7i;->e:Ljava/lang/Object;
            :serialize
            invoke-virtual {v0}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """),
        task("Lb4k;", "7OCpVgWzXP8piqzK", searchAdBody),
        worker("Lcom/google/android/gms/ads/internal/offline/buffering/OfflinePingSender;", "KWwDw3qMT1ejUlmw", """
            :try_start
            iget-object v0, p0, Lcom/google/android/gms/ads/internal/offline/buffering/OfflinePingSender;->e:Ltch;
            invoke-interface {v0}, Ltch;->f()V
            invoke-static {}, Lwu7;->b()Lvu7;
            move-result-object v0
            :try_end
            return-object v0
            :failed
            move-exception v0
            invoke-static {}, Lwu7;->a()Ltu7;
            move-result-object v0
            return-object v0
            .catch Landroid/os/RemoteException; {:try_start .. :try_end} :failed
        """),
        worker("Lcom/google/android/gms/ads/internal/offline/buffering/OfflineNotificationPoster;", "DvNCU9OemfPe17un", """
            invoke-virtual {p0}, Lxu7;->getInputData()Lgm3;
            move-result-object v0
            const-string v1, "uri"
            invoke-virtual {v0, v1}, Lgm3;->a(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            const-string v2, "gws_query_id"
            invoke-virtual {v0, v2}, Lgm3;->a(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v2
            const-string v3, "image_url"
            invoke-virtual {v0, v3}, Lgm3;->a(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v3
            new-instance v4, Lx6g;
            invoke-direct {v4, v1, v2, v3}, Lx6g;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            :try_start
            invoke-virtual {p0}, Lxu7;->getApplicationContext()Landroid/content/Context;
            move-result-object v0
            new-instance v1, Lmc9;
            invoke-direct {v1, v0}, Lmc9;-><init>(Ljava/lang/Object;)V
            iget-object v0, p0, Lcom/google/android/gms/ads/internal/offline/buffering/OfflineNotificationPoster;->e:Ltch;
            invoke-interface {v0, v1, v4}, Ltch;->t2(Lco6;Lx6g;)V
            invoke-static {}, Lwu7;->b()Lvu7;
            move-result-object v0
            :try_end
            return-object v0
            :failed
            move-exception v0
            invoke-static {}, Lwu7;->a()Ltu7;
            move-result-object v0
            return-object v0
            .catch Landroid/os/RemoteException; {:try_start .. :try_end} :failed
        """),
    )

    // Google Ads 25.5.0's search worker delegates to an URL builder inlined by the app's R8 build.
    private val searchAdBody get() = """
        iget-object v0, p0, Lb4k;->a:Lc7k;
        iget-object v1, v0, Lc7k;->v:Lrrg;
        new-instance v2, Landroid/net/Uri${'$'}Builder;
        invoke-direct {v2}, Landroid/net/Uri${'$'}Builder;-><init>()V
        const-string v3, "https://"
        invoke-virtual {v2, v3}, Landroid/net/Uri${'$'}Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        sget-object v3, Lc4h;->d:Lfl3;
        invoke-virtual {v3}, Lfl3;->d()Ljava/lang/Object;
        move-result-object v3
        check-cast v3, Ljava/lang/String;
        invoke-virtual {v2, v3}, Landroid/net/Uri${'$'}Builder;->appendEncodedPath(Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        iget-object v3, v1, Lrrg;->d:Ljava/lang/Object;
        check-cast v3, Ljava/lang/String;
        if-eqz v3, :publisher
        const-string v4, "query"
        invoke-virtual {v2, v4, v3}, Landroid/net/Uri${'$'}Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        :publisher
        const-string v3, "pubId"
        iget-object v4, v1, Lrrg;->b:Ljava/lang/Object;
        check-cast v4, Ljava/lang/String;
        invoke-virtual {v2, v3, v4}, Landroid/net/Uri${'$'}Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        const-string v3, "mappver"
        iget-object v4, v1, Lrrg;->f:Ljava/lang/Object;
        check-cast v4, Ljava/lang/String;
        invoke-virtual {v2, v3, v4}, Landroid/net/Uri${'$'}Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        iget-object v1, v1, Lrrg;->c:Ljava/lang/Object;
        check-cast v1, Ljava/util/Map;
        invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;
        move-result-object v3
        invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;
        move-result-object v3
        :loop
        invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z
        move-result v4
        if-eqz v4, :finish
        invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;
        move-result-object v4
        check-cast v4, Ljava/lang/String;
        invoke-interface {v1, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v5
        check-cast v5, Ljava/lang/String;
        invoke-virtual {v2, v4, v5}, Landroid/net/Uri${'$'}Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        goto :loop
        :finish
        invoke-virtual {v2}, Landroid/net/Uri${'$'}Builder;->build()Landroid/net/Uri;
        move-result-object v1
        invoke-virtual {v1}, Landroid/net/Uri;->getEncodedQuery()Ljava/lang/String;
        move-result-object v1
        invoke-virtual {v0}, Lc7k;->u4()Ljava/lang/String;
        move-result-object v0
        new-instance v2, Ljava/lang/StringBuilder;
        invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V
        invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
        const-string v0, "#"
        invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
        invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
        invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
        move-result-object v0
        return-object v0
    """

    fun apply(classBy: (String) -> MutableClass, specifications: List<Spec> = specs) {
        val prepared = specifications.map { spec ->
            val owner = classBy(spec.type)
            val method = owner.exactMethod(spec.name, spec.parameters, spec.result)
            val instructions = method.implementation?.instructions
                ?: throw PatchException("Missing virtualized StepsApp SDK callback.")
            if (instructions.count {
                    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == spec.asset
                } != 1 || instructions.count {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.definingClass == "Lcom/pairip/VMRunner;" && reference.name == "invoke"
                } != 1) {
                throw PatchException("StepsApp SDK callback differs from the analyzed VM stub: ${spec.type}")
            }
            val replacement = ImmutableMethod(owner.type, method.name, method.parameters, method.returnType,
                method.accessFlags, method.annotations, method.hiddenApiRestrictions, MutableMethodImplementation(12)).toMutable()
            replacement.addInstructions(0, spec.body.trimIndent())
            Triple(owner, method, replacement)
        }
        prepared.forEach { (owner, old, replacement) ->
            owner.methods.remove(old)
            owner.methods.add(replacement)
        }
    }
}
