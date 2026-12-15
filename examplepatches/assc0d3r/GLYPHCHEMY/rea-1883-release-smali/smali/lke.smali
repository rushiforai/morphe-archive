.class public final Llke;
.super Lljz;
.source "PG"


# instance fields
.field private final a:Llma;

.field private final b:Llhc;


# direct methods
.method public constructor <init>(ILlma;Llhc;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lljz;-><init>(I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Llke;->b:Llhc;

    .line 5
    .line 6
    iput-object p2, p0, Llke;->a:Llma;

    .line 7
    .line 8
    const/4 p0, 0x2

    .line 9
    if-ne p1, p0, :cond_0

    .line 10
    .line 11
    iget-boolean p0, p2, Llma;->c:Z

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    const-string p1, "Best-effort write calls cannot pass methods that should auto-resolve missing features."

    .line 18
    .line 19
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    throw p0

    .line 23
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Llky;)I
    .locals 0

    .line 1
    iget-object p0, p0, Llke;->a:Llma;

    .line 2
    .line 3
    iget p0, p0, Llma;->d:I

    .line 4
    .line 5
    return p0
.end method

.method public final b(Ljava/util/concurrent/Executor;Ljava/lang/Runnable;)V
    .locals 2

    .line 1
    new-instance v0, Llkd;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p2, v1}, Llkd;-><init>(Ljava/lang/Runnable;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Llke;->b:Llhc;

    .line 8
    .line 9
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lmgt;

    .line 12
    .line 13
    invoke-virtual {p0, p1, v0}, Lmgt;->i(Ljava/util/concurrent/Executor;Lmgm;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final c(Llky;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Llke;->a:Llma;

    .line 2
    .line 3
    iget-boolean p0, p0, Llma;->c:Z

    .line 4
    .line 5
    return p0
.end method

.method public final d(Llky;)[Llhz;
    .locals 0

    .line 1
    iget-object p0, p0, Llke;->a:Llma;

    .line 2
    .line 3
    iget-object p0, p0, Llma;->b:[Llhz;

    .line 4
    .line 5
    return-object p0
.end method

.method public final f(Lcom/google/android/gms/common/api/Status;)V
    .locals 0

    .line 1
    iget-object p0, p0, Llke;->b:Llhc;

    .line 2
    .line 3
    invoke-static {p1}, Llqe;->az(Lcom/google/android/gms/common/api/Status;)Lljf;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Llhc;->k(Ljava/lang/Exception;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final g(Ljava/lang/Exception;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Llkg;->k(Ljava/lang/Exception;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Llke;->b:Llhc;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Llhc;->k(Ljava/lang/Exception;)V

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final h(Llky;)V
    .locals 2

    .line 1
    :try_start_0
    iget-object v0, p0, Llke;->a:Llma;

    .line 2
    .line 3
    iget-object p1, p1, Llky;->b:Llje;

    .line 4
    .line 5
    iget-object v1, p0, Llke;->b:Llhc;

    .line 6
    .line 7
    invoke-virtual {v0, p1, v1}, Llma;->a(Lliy;Llhc;)V
    :try_end_0
    .catch Landroid/os/DeadObjectException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Landroid/os/RemoteException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :catch_0
    move-exception p1

    .line 12
    invoke-virtual {p0, p1}, Llke;->g(Ljava/lang/Exception;)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :catch_1
    move-exception p1

    .line 17
    invoke-static {p1}, Llkg;->j(Landroid/os/RemoteException;)Lcom/google/android/gms/common/api/Status;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    invoke-virtual {p0, p1}, Llke;->f(Lcom/google/android/gms/common/api/Status;)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-void

    .line 25
    :catch_2
    move-exception p0

    .line 26
    throw p0
.end method

.method public final i(Lrig;Z)V
    .locals 1

    .line 1
    iget-object v0, p1, Lrig;->b:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object p0, p0, Llke;->b:Llhc;

    .line 4
    .line 5
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-interface {v0, p0, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    new-instance p2, Llks;

    .line 13
    .line 14
    invoke-direct {p2, p1, p0}, Llks;-><init>(Lrig;Llhc;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Llhc;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lmgt;

    .line 20
    .line 21
    invoke-virtual {p0, p2}, Lmgt;->l(Lmgm;)V

    .line 22
    .line 23
    .line 24
    return-void
.end method
