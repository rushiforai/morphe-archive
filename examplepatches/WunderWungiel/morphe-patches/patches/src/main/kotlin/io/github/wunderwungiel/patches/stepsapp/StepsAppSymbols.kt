package io.github.wunderwungiel.patches.stepsapp

/** Exact symbols reanalyzed for 6.20.0 (446); never used to match unknown builds. */
internal object StepsAppSymbols {
    private val types = mapOf(
        "La60;" to "Ly90;",
        "La93;" to "Lhm3;",
        "Lb4k;" to "Ldbm;",
        "Lbyi;" to "Lt3l;",
        "Lc4h;" to "Lo9j;",
        "Lc7k;" to "Lkem;",
        "Lcc5;" to "Lgcl;",
        "Lco6;" to "Llm7;",
        "Ldri;" to "Lpwk;",
        "Le05;" to "Lxm5;",
        "Lffg;" to "Lmki;",
        "Lfl3;" to "Lqy3;",
        "Lfm9;" to "Lnva;",
        "Lfp6;" to "Lun7;",
        "Lgm3;" to "Lc04;",
        "Lh30;" to "Lo21;",
        "Lh5;" to "Lu5;",
        "Lh9j;" to "Lxel;",
        "Lhge;" to "Lgvc;",
        "Lihh;" to "Lwmj;",
        "Lik4;" to "Ly65;",
        "Lix7;" to "Lp49;",
        "Liyi;" to "Ls40;",
        "Lj1;" to "Ls1;",
        "Ljxf;" to "Lxzh;",
        "Ll8j;" to "Lael;",
        "Lmc9;" to "Lgla;",
        "Lmr2;" to "Lj43;",
        "Lnr5;" to "Log6;",
        "Loe5;" to "Lk36;",
        "Loi5;" to "Ln76;",
        "Loke;" to "Ltig;",
        "Lpi5;" to "Lo76;",
        "Lpni;" to "Lctk;",
        "Lqg0;" to "Lqk0;",
        "Lqza;" to "Ledc;",
        "Lrrg;" to "Lou7;",
        "Lrud;" to "Lcsf;",
        "Lsza;" to "Lhdc;",
        "Ltch;" to "Leij;",
        "Ltni;" to "Lftk;",
        "Ltu7;" to "Ley8;",
        "Lu0k;" to "Lk7m;",
        "Luni;" to "Lgtk;",
        "Lv1k;" to "Lm8m;",
        "Lvni;" to "Lhtk;",
        "Lvu7;" to "Lgy8;",
        "Lw7i;" to "Lv4j;",
        "Lw80;" to "Luc0;",
        "Lwjf;" to "Lalh;",
        "Lwu7;" to "Lhy8;",
        "Lwwg;" to "Li2j;",
        "Lwxf;" to "Lj0i;",
        "Lx6g;" to "Lzbi;",
        "Lxu7;" to "Liy8;",
        "Lxz3;" to "Lfj4;",
        "Lyva;" to "Ln9c;",
        "Lza5;" to "Lrz5;",
    )
    private val members = mapOf(
        "Lcc5;->r()Lmr2;" to "Lgcl;->s()Lj43;",
        "Ldri;->j2(Ljava/lang/Runnable;)V" to "Lpwk;->p2(Ljava/lang/Runnable;)V",
        "Lgm3;->a(Ljava/lang/String;)Ljava/lang/String;" to "Lc04;->d(Ljava/lang/String;)Ljava/lang/String;",
        "Lhge;->N(Landroid/content/Context;Lkotlin/jvm/functions/Function1;)Z" to "Lgvc;->G(Landroid/content/Context;Lkotlin/jvm/functions/Function1;)Z",
        "Lihh;->J(Ljava/lang/String;)V" to "Lwmj;->K(Ljava/lang/String;)V",
        "Lihh;->z()Lqg0;" to "Lwmj;->x()Lqk0;",
        "Liyi;->z(Landroid/content/BroadcastReceiver;Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;)V" to "Ls40;->F(Landroid/content/BroadcastReceiver;Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;)V",
        "Ljxf;->b(Lwxf;)V" to "Lxzh;->c(Lj0i;)V",
        "Ljxf;->d(Landroid/content/Context;)Ljxf;" to "Lxzh;->e(Landroid/content/Context;)Lxzh;",
        "Ll8j;->e2()Z" to "Lael;->k2()Z",
        "Lmr2;->M(Lh5;Lh5;)V" to "Lj43;->I(Lu5;Lu5;)V",
        "Ltch;->f()V" to "Leij;->g()V",
        "Ltch;->t2(Lco6;Lx6g;)V" to "Leij;->p2(Llm7;Lzbi;)V",
    )
    private val assets = mapOf(
        "5oZfXqRqEFAm0ANa" to "8SiZ4QNiP2FuTXFS",
        "7OCpVgWzXP8piqzK" to "vmC8zmzKlKROssJF",
        "DvNCU9OemfPe17un" to "w9NqtHtfgsAco52e",
        "FfGLpMkQ4BfmJSRn" to "uWhjjn5keDDdoSzP",
        "Hil0AkYOsrKf4IOS" to "RyR6KNXbRdTNLw42",
        "KWwDw3qMT1ejUlmw" to "mKWhRafzNCWP7mMj",
        "LNRhSxqr6pgooQxb" to "XCVB2tLVrNLaxh6o",
        "NpmrQUxGEelUGioI" to "cOwVdKSKecVmtp2l",
        "Opzz2AptyfeaAWOi" to "ARLtjuxVwD7fNFlc",
        "RWxOsC7Q7gkDENB8" to "28bDqNtGfPax15dK",
        "S5nBQLUa6ypgp5XG" to "EPV7WAi1e2ql1MjZ",
        "eYp6imCr1pTNPpIY" to "9e6rCyNDMUwt5qTO",
        "iJBAVJe5NHsgA6Ju" to "XPij1y5BaFqzmqP3",
        "l4uKcgc1E2mBRWJ3" to "6wbEjn1xNxQSp6Se",
        "pgmAIH43sMdSquUR" to "DT8soCQj3tu7StgN",
        "rI9AOp2oiAT3xKm4" to "0VYNiqIN9iZKPOvM",
        "trLLkJYDWeObygLX" to "TPomi9del3oklOUm",
        "wjJNp11auAvOSIA9" to "2uNq0NlHGHR1Z0sK",
        "xrtOhI0cKa0R7m33" to "2t5RVwt9vBxSRm7Y",
    )

    private val typeReference = Regex("L[^;\\s]+;")
    private val reference = Regex("L[^;\\s]+;(?:->[^\\s,]+)?")

    private fun rewrite(text: String): String = reference.replace(text) { match ->
        members[match.value] ?: typeReference.replace(match.value) { types[it.value] ?: it.value }
    }

    val sdkSpecs: List<SdkCallbacks.Spec> = SdkCallbacks.specs
        .filterNot { it.type == "Lh9j;" }
        .map { spec ->
            spec.copy(type = rewrite(spec.type), parameters = spec.parameters.map(::rewrite),
                result = rewrite(spec.result), asset = assets.getValue(spec.asset), body = rewrite(spec.body))
        } + SdkCallbacks.Spec(
            type = "Landroidx/glance/appwidget/UnmanagedSessionReceiver;",
            name = "onReceive",
            parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
            result = "V",
            asset = "vIYle6oBuYANdA9W",
            body = """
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
                invoke-static {v0}, Lnpg;->l(I)V
                const-string v0, "GlanceAppWidget"
                const-string v1, "A lambda created by an unmanaged glance session cannot be servicedbecause that session is no longer running."
                invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
                return-void
                :missingWidget
                const-string v0, "Intent is missing AppWidgetId extra"
                invoke-static {v0}, Lqx0;->j(Ljava/lang/String;)V
                return-void
                :missingAction
                const-string v0, "Intent is missing ActionKey extra"
                invoke-static {v0}, Lqx0;->j(Ljava/lang/String;)V
                :done
                return-void
            """,
        )
}
