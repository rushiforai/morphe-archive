package io.github.wunderwungiel.patches.stepsapp

/** Exact symbols reanalyzed for 6.21.1 (448); never used to match unknown builds. */
internal object StepsAppSymbols {
    private val types = mapOf(
        "La60;" to "Lw90;",
        "La93;" to "Lbn3;",
        "Lb4k;" to "Lkjm;",
        "Lbyi;" to "Lacl;",
        "Lc4h;" to "Lyhj;",
        "Lc7k;" to "Lqmm;",
        "Lcc5;" to "Lnkl;",
        "Lco6;" to "Lfq7;",
        "Ldri;" to "Lw4l;",
        "Le05;" to "Lsn5;",
        "Lffg;" to "Lxsi;",
        "Lfl3;" to "Llz3;",
        "Lfm9;" to "Lh0b;",
        "Lfp6;" to "Lor7;",
        "Lgm3;" to "Lx04;",
        "Lh30;" to "Lk21;",
        "Lh5;" to "Lu5;",
        "Lh9j;" to "Lenl;",
        "Lhge;" to "Lghi;",
        "Lihh;" to "Lfvj;",
        "Lik4;" to "Lu75;",
        "Lix7;" to "Ls49;",
        "Liyi;" to "La91;",
        "Lj1;" to "Ls1;",
        "Ljxf;" to "Lw8i;",
        "Ll8j;" to "Lhml;",
        "Lmc9;" to "Lupa;",
        "Lmr2;" to "Ld53;",
        "Lnr5;" to "Llh6;",
        "Loe5;" to "Li46;",
        "Loi5;" to "Lj86;",
        "Loke;" to "Lyqg;",
        "Lpi5;" to "Lk86;",
        "Lpni;" to "Lk1l;",
        "Lqg0;" to "Lmk0;",
        "Lqza;" to "Leic;",
        "Lrrg;" to "Liy7;",
        "Lrud;" to "Li0g;",
        "Lsza;" to "Lhic;",
        "Ltch;" to "Lnqj;",
        "Ltni;" to "Ln1l;",
        "Ltu7;" to "Lx19;",
        "Lu0k;" to "Lrfm;",
        "Luni;" to "Lo1l;",
        "Lv1k;" to "Ltgm;",
        "Lvni;" to "Lp1l;",
        "Lvu7;" to "Lz19;",
        "Lw7i;" to "Le2j;",
        "Lw80;" to "Lsc0;",
        "Lwjf;" to "Lyth;",
        "Lwu7;" to "La29;",
        "Lwwg;" to "Ltaj;",
        "Lwxf;" to "Lj9i;",
        "Lx6g;" to "Lrki;",
        "Lxu7;" to "Lb29;",
        "Lxz3;" to "Lbk4;",
        "Lyva;" to "Lnec;",
        "Lza5;" to "Lo06;",
    )
    private val members = mapOf(
        "Lcc5;->r()Lmr2;" to "Lnkl;->s()Ld53;",
        "Ldri;->j2(Ljava/lang/Runnable;)V" to "Lw4l;->p2(Ljava/lang/Runnable;)V",
        "Lgm3;->a(Ljava/lang/String;)Ljava/lang/String;" to "Lx04;->d(Ljava/lang/String;)Ljava/lang/String;",
        "Lhge;->N(Landroid/content/Context;Lkotlin/jvm/functions/Function1;)Z" to "Lghi;->M(Landroid/content/Context;Lkotlin/jvm/functions/Function1;)Z",
        "Lihh;->J(Ljava/lang/String;)V" to "Lfvj;->K(Ljava/lang/String;)V",
        "Lihh;->z()Lqg0;" to "Lfvj;->x()Lmk0;",
        "Liyi;->z(Landroid/content/BroadcastReceiver;Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;)V" to "La91;->M(Landroid/content/BroadcastReceiver;Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;)V",
        "Ljxf;->b(Lwxf;)V" to "Lw8i;->c(Lj9i;)V",
        "Ljxf;->d(Landroid/content/Context;)Ljxf;" to "Lw8i;->e(Landroid/content/Context;)Lw8i;",
        "Ll8j;->e2()Z" to "Lhml;->k2()Z",
        "Lmr2;->M(Lh5;Lh5;)V" to "Ld53;->I(Lu5;Lu5;)V",
        "Ltch;->f()V" to "Lnqj;->g()V",
        "Ltch;->t2(Lco6;Lx6g;)V" to "Lnqj;->p2(Lfq7;Lrki;)V",
    )
    private val assets = mapOf(
        "5oZfXqRqEFAm0ANa" to "V8x2vzoYui6p5jAC",
        "7OCpVgWzXP8piqzK" to "RBR1TMuX3g6a4ur1",
        "DvNCU9OemfPe17un" to "F3ZP4DcfeOwjDfoM",
        "FfGLpMkQ4BfmJSRn" to "g5InlONtE6DkrPDW",
        "Hil0AkYOsrKf4IOS" to "XpLhCXKY816NB3dl",
        "KWwDw3qMT1ejUlmw" to "W24YZDoilABPBSu9",
        "LNRhSxqr6pgooQxb" to "jFkZ0bBc7JWZkWJV",
        "NpmrQUxGEelUGioI" to "lyNm9TQ6YkuMeVpo",
        "Opzz2AptyfeaAWOi" to "y5SzHdNNgE6x4Ecd",
        "RWxOsC7Q7gkDENB8" to "U0dzFdFygJ1pPzPq",
        "S5nBQLUa6ypgp5XG" to "24U4adcuI2czkuLp",
        "eYp6imCr1pTNPpIY" to "VOWh8NzPPzQgdWre",
        "iJBAVJe5NHsgA6Ju" to "8bB0ixA3lPNh9McJ",
        "l4uKcgc1E2mBRWJ3" to "KVeXGgLLNbFgoIRR",
        "pgmAIH43sMdSquUR" to "ICEv4mJzIIJjiRJf",
        "rI9AOp2oiAT3xKm4" to "jqKBZmIJWYniqVNG",
        "trLLkJYDWeObygLX" to "k4w9KSifRCKgctnx",
        "wjJNp11auAvOSIA9" to "OJNFX5HERcqPtyIN",
        "xrtOhI0cKa0R7m33" to "UxAcPr9eu9CxtxSF",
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
            asset = "VyBf1GIeYxoDTTZ5",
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
            """,
        )
}
