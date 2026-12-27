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

/**
 * Restores the SDK entry points virtualized in the analyzed build. See the analysis record.
 * The obfuscated names are those of 6.21.1 (448) and match no other build.
 */
internal object SdkCallbacks {
    data class Spec(val type: String, val name: String, val parameters: List<String>, val result: String,
        val asset: String, val body: String)

    private fun receiver(type: String, asset: String, body: String) = Spec(type, "onReceive",
        listOf("Landroid/content/Context;", "Landroid/content/Intent;"), "V", asset, body)
    private fun task(type: String, asset: String, body: String) = Spec(type, "doInBackground",
        listOf("[Ljava/lang/Object;"), "Ljava/lang/Object;", asset, body)
    private fun worker(type: String, asset: String, body: String) = Spec(type, "doWork", emptyList(), "La29;", asset, body)

    val specs = listOf(
        receiver("Lor7;", "lyNm9TQ6YkuMeVpo", """
            if-eqz p2, :done
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            sget-object v1, Lor7;->b:Ljava/util/List;
            invoke-interface {v1, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-virtual {p0, p1}, Lor7;->a(Landroid/content/Context;)V
            :done
            return-void
        """),
        receiver("Lsc0;", "24U4adcuI2czkuLp", """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "android.media.AUDIO_BECOMING_NOISY"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            iget-object v0, p0, Lsc0;->b:Li0g;
            new-instance v1, Ls1;
            const/16 v2, 0xb
            invoke-direct {v1, p0, v2}, Ls1;-><init>(Ljava/lang/Object;B)V
            invoke-virtual {v0, v1}, Li0g;->e(Ljava/lang/Runnable;)V
            :done
            return-void
        """),
        receiver("Lj86;", "U0dzFdFygJ1pPzPq", """
            sget-object v0, Lk86;->j:Ljava/lang/Object;
            monitor-enter v0
            :try_start
            sget-object v1, Lk86;->k:Lw90;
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
            check-cast v2, Lk86;
            invoke-virtual {v2}, Lk86;->e()V
            goto :loop
            :end
            monitor-exit v0
            :try_end
            iget-object v0, p0, Lj86;->a:Landroid/content/Context;
            invoke-virtual {v0, p0}, Landroid/content/Context;->unregisterReceiver(Landroid/content/BroadcastReceiver;)V
            return-void
            :failed
            move-exception v1
            monitor-exit v0
            throw v1
            .catchall {:try_start .. :try_end} :failed
        """),
        receiver("Ltaj;", "jFkZ0bBc7JWZkWJV", """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "android.intent.action.SCREEN_OFF"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-eqz v1, :present
            const/4 v1, 0x0
            iput-boolean v1, p0, Ltaj;->a:Z
            return-void
            :present
            const-string v1, "android.intent.action.USER_PRESENT"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            const/4 v0, 0x1
            iput-boolean v0, p0, Ltaj;->a:Z
            :done
            return-void
        """),
        receiver("Landroidx/work/impl/utils/ForceStopRunnable\$BroadcastReceiver;", "8bB0ixA3lPNh9McJ", """
            if-eqz p2, :done
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "ACTION_FORCE_STOP_RESCHEDULE"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-static {p1}, Llh6;->c(Landroid/content/Context;)V
            :done
            return-void
        """),
        receiver("Landroidx/work/impl/diagnostics/DiagnosticsReceiver;", "jqKBZmIJWYniqVNG", """
            if-eqz p2, :done
            invoke-static {p1}, Lw8i;->e(Landroid/content/Context;)Lw8i;
            move-result-object v0
            new-instance v1, Lh0b;
            const-class v2, Landroidx/work/impl/workers/DiagnosticsWorker;
            invoke-direct {v1, v2}, Lh0b;-><init>(Ljava/lang/Class;)V
            invoke-virtual {v1}, Lnec;->a()Lj9i;
            move-result-object v1
            invoke-virtual {v0, v1}, Lw8i;->c(Lj9i;)V
            :done
            return-void
        """),
        receiver("Landroidx/glance/appwidget/MyPackageReplacedReceiver;", "VOWh8NzPPzQgdWre", """
            new-instance v0, Ls49;
            const/16 v1, 0x16
            invoke-direct {v0, v1}, Ls49;-><init>(B)V
            invoke-static {p1, v0}, Lghi;->M(Landroid/content/Context;Lkotlin/jvm/functions/Function1;)Z
            move-result v0
            if-nez v0, :done
            sget-object v0, Lu75;->a:Lbk4;
            new-instance v1, Lk21;
            const/4 v2, 0x0
            const/4 v3, 0x2
            invoke-direct {v1, p1, v2, v3}, Lk21;-><init>(Landroid/content/Context;Lbn3;B)V
            invoke-static {p0, v0, v1}, La91;->M(Landroid/content/BroadcastReceiver;Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;)V
            :done
            return-void
        """),
        receiver("Lcom/facebook/AuthenticationTokenManager\$CurrentAuthenticationTokenChangedBroadcastReceiver;", "V8x2vzoYui6p5jAC", """
            invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
            return-void
        """),
        receiver("Lcom/facebook/CurrentAccessTokenExpirationBroadcastReceiver;", "y5SzHdNNgE6x4Ecd", """
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "com.facebook.sdk.ACTION_CURRENT_ACCESS_TOKEN_CHANGED"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            invoke-static {}, Lo06;->g()Z
            move-result v0
            if-eqz v0, :done
            sget-object v0, Ld53;->X:Lnkl;
            invoke-virtual {v0}, Lnkl;->s()Ld53;
            move-result-object v0
            iget-object v1, v0, Ld53;->i:Ljava/lang/Object;
            check-cast v1, Lu5;
            invoke-virtual {v0, v1, v1}, Ld53;->I(Lu5;Lu5;)V
            :done
            return-void
        """),
        receiver("Lcom/singular/sdk/SingularInstallReceiver;", "k4w9KSifRCKgctnx", """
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
        receiver("Lcom/singular/sdk/internal/NetworkMonitor\$NetworkChange;", "OJNFX5HERcqPtyIN", """
            iget-object v0, p0, Lcom/singular/sdk/internal/NetworkMonitor${'$'}NetworkChange;->apiManager:Lcom/singular/sdk/internal/ApiManager;
            invoke-static {p1, v0}, Lcom/singular/sdk/internal/NetworkMonitor;->notifyNetworkChange(Landroid/content/Context;Lcom/singular/sdk/internal/ApiManager;)V
            return-void
        """),
        receiver("Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/AlarmManagerSchedulerBroadcastReceiver;", "KVeXGgLLNbFgoIRR", """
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
            invoke-static {v0}, Lhic;->b(I)Leic;
            move-result-object v3
            invoke-static {p1}, Lyqg;->b(Landroid/content/Context;)V
            invoke-static {}, Lmk0;->a()Lfvj;
            move-result-object v0
            invoke-virtual {v0, v1}, Lfvj;->K(Ljava/lang/String;)V
            iput-object v3, v0, Lfvj;->i:Ljava/lang/Object;
            if-eqz v2, :ready
            const/4 v1, 0x0
            invoke-static {v2, v1}, Landroid/util/Base64;->decode(Ljava/lang/String;I)[B
            move-result-object v1
            iput-object v1, v0, Lfvj;->e:Ljava/lang/Object;
            :ready
            invoke-virtual {v0}, Lfvj;->x()Lmk0;
            move-result-object v2
            invoke-static {}, Lyqg;->a()Lyqg;
            move-result-object v0
            iget-object v1, v0, Lyqg;->d:Lxsi;
            const-string v0, "attemptNumber"
            const/4 v3, 0x0
            invoke-virtual {p2, v0, v3}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I
            move-result v3
            new-instance v4, Lio/github/wunderwungiel/patches/stepsapp/runtime/TransportCompletion;
            invoke-direct {v4}, Lio/github/wunderwungiel/patches/stepsapp/runtime/TransportCompletion;-><init>()V
            new-instance v0, Lsn5;
            invoke-direct {v0, v1, v2, v3, v4}, Lsn5;-><init>(Lxsi;Lmk0;ILjava/lang/Runnable;)V
            iget-object v1, v1, Lxsi;->e:Ljava/lang/Object;
            check-cast v1, Ljava/util/concurrent/Executor;
            invoke-interface {v1, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
            return-void
        """),
        task("Li46;", "ICEv4mJzIIJjiRJf", """
            check-cast p1, [Ljava/lang/String;
            invoke-virtual {p0, p1}, Li46;->a([Ljava/lang/String;)Ljava/lang/Boolean;
            move-result-object v0
            return-object v0
        """),
        task("Lyth;", "XpLhCXKY816NB3dl", """
            check-cast p1, [Ljava/lang/Void;
            invoke-virtual {p0, p1}, Lyth;->a([Ljava/lang/Void;)[Ljava/lang/String;
            move-result-object v0
            return-object v0
        """),
        task("Lo1l;", "g5InlONtE6DkrPDW", """
            iget-object v0, p0, Ln1l;->b:Le2j;
            const/4 v1, 0x0
            iput-object v1, v0, Le2j;->e:Ljava/lang/Object;
            return-object v1
        """),
        task("Lp1l;", "UxAcPr9eu9CxtxSF", """
            iget-object v0, p0, Lp1l;->d:Lorg/json/JSONObject;
            iget-byte v1, p0, Lp1l;->f:B
            if-eqz v1, :serialize
            iget-object v1, p0, Ln1l;->b:Le2j;
            iget-object v2, v1, Le2j;->e:Ljava/lang/Object;
            check-cast v2, Lorg/json/JSONObject;
            invoke-static {v0, v2}, Lk1l;->e(Lorg/json/JSONObject;Lorg/json/JSONObject;)Z
            move-result v2
            if-eqz v2, :changed
            const/4 v0, 0x0
            return-object v0
            :changed
            iput-object v0, v1, Le2j;->e:Ljava/lang/Object;
            :serialize
            invoke-virtual {v0}, Lorg/json/JSONObject;->toString()Ljava/lang/String;
            move-result-object v0
            return-object v0
        """),
        task("Lkjm;", "RBR1TMuX3g6a4ur1", searchAdBody),
        worker("Lcom/google/android/gms/ads/internal/offline/buffering/OfflinePingSender;", "W24YZDoilABPBSu9", """
            :try_start
            iget-object v0, p0, Lcom/google/android/gms/ads/internal/offline/buffering/OfflinePingSender;->e:Lnqj;
            invoke-interface {v0}, Lnqj;->g()V
            invoke-static {}, La29;->b()Lz19;
            move-result-object v0
            :try_end
            return-object v0
            :failed
            move-exception v0
            invoke-static {}, La29;->a()Lx19;
            move-result-object v0
            return-object v0
            .catch Landroid/os/RemoteException; {:try_start .. :try_end} :failed
        """),
        worker("Lcom/google/android/gms/ads/internal/offline/buffering/OfflineNotificationPoster;", "F3ZP4DcfeOwjDfoM", """
            invoke-virtual {p0}, Lb29;->getInputData()Lx04;
            move-result-object v0
            const-string v1, "uri"
            invoke-virtual {v0, v1}, Lx04;->d(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            const-string v2, "gws_query_id"
            invoke-virtual {v0, v2}, Lx04;->d(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v2
            const-string v3, "image_url"
            invoke-virtual {v0, v3}, Lx04;->d(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v3
            new-instance v4, Lrki;
            invoke-direct {v4, v1, v2, v3}, Lrki;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            :try_start
            invoke-virtual {p0}, Lb29;->getApplicationContext()Landroid/content/Context;
            move-result-object v0
            new-instance v1, Lupa;
            invoke-direct {v1, v0}, Lupa;-><init>(Ljava/lang/Object;)V
            iget-object v0, p0, Lcom/google/android/gms/ads/internal/offline/buffering/OfflineNotificationPoster;->e:Lnqj;
            invoke-interface {v0, v1, v4}, Lnqj;->p2(Lfq7;Lrki;)V
            invoke-static {}, La29;->b()Lz19;
            move-result-object v0
            :try_end
            return-object v0
            :failed
            move-exception v0
            invoke-static {}, La29;->a()Lx19;
            move-result-object v0
            return-object v0
            .catch Landroid/os/RemoteException; {:try_start .. :try_end} :failed
        """),
        receiver("Landroidx/glance/appwidget/UnmanagedSessionReceiver;", "VyBf1GIeYxoDTTZ5", """
            if-eqz p2, :done
            invoke-virtual {p2}, Landroid/content/Intent;->getAction()Ljava/lang/String;
            move-result-object v0
            const-string v1, "ACTION_TRIGGER_LAMBDA"
            invoke-static {v0, v1}, Lkotlin/jvm/internal/Intrinsics;->a(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :done
            const-string v0, "EXTRA_ACTION_KEY"
            invoke-virtual {p2, v0}, Landroid/content/Intent;->getStringExtra(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
            if-eqz v0, :missingAction
            const-string v0, "EXTRA_APPWIDGET_ID"
            const/4 v1, -0x1
            invoke-virtual {p2, v0, v1}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I
            move-result v0
            if-ne v0, v1, :missingWidget
            invoke-static {v0}, Lsxg;->l(I)V
            const-string v0, "GlanceAppWidget"
            const-string v1, "A lambda created by an unmanaged glance session cannot be servicedbecause that session is no longer running."
            invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
            return-void
            :missingWidget
            const-string v0, "Intent is missing AppWidgetId extra"
            invoke-static {v0}, Lmx0;->j(Ljava/lang/String;)V
            return-void
            :missingAction
            const-string v0, "Intent is missing ActionKey extra"
            invoke-static {v0}, Lmx0;->j(Ljava/lang/String;)V
            :done
            return-void
        """),
    )

    // Google Ads 25.5.0's search worker delegates to an URL builder inlined by the app's R8 build.
    private val searchAdBody get() = """
        iget-object v0, p0, Lkjm;->a:Lqmm;
        iget-object v1, v0, Lqmm;->v:Liy7;
        new-instance v2, Landroid/net/Uri${'$'}Builder;
        invoke-direct {v2}, Landroid/net/Uri${'$'}Builder;-><init>()V
        const-string v3, "https://"
        invoke-virtual {v2, v3}, Landroid/net/Uri${'$'}Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        sget-object v3, Lyhj;->d:Llz3;
        invoke-virtual {v3}, Llz3;->d()Ljava/lang/Object;
        move-result-object v3
        check-cast v3, Ljava/lang/String;
        invoke-virtual {v2, v3}, Landroid/net/Uri${'$'}Builder;->appendEncodedPath(Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        iget-object v3, v1, Liy7;->d:Ljava/lang/Object;
        check-cast v3, Ljava/lang/String;
        if-eqz v3, :publisher
        const-string v4, "query"
        invoke-virtual {v2, v4, v3}, Landroid/net/Uri${'$'}Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        :publisher
        const-string v3, "pubId"
        iget-object v4, v1, Liy7;->b:Ljava/lang/Object;
        check-cast v4, Ljava/lang/String;
        invoke-virtual {v2, v3, v4}, Landroid/net/Uri${'$'}Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        const-string v3, "mappver"
        iget-object v4, v1, Liy7;->f:Ljava/lang/Object;
        check-cast v4, Ljava/lang/String;
        invoke-virtual {v2, v3, v4}, Landroid/net/Uri${'$'}Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri${'$'}Builder;
        iget-object v1, v1, Liy7;->c:Ljava/lang/Object;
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
        invoke-virtual {v0}, Lqmm;->u4()Ljava/lang/String;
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

    fun apply(classBy: (String) -> MutableClass, specifications: List<Spec>) {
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
