.class public final Lmoa;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lldi;

.field public final b:Landroid/content/Context;

.field public final c:Lmnu;

.field public d:Lwyx;

.field public final e:Lwyx;

.field public final f:Lwze;

.field public final g:Lmny;

.field public final h:Z

.field public final i:Z


# direct methods
.method public constructor <init>(Lmnz;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lmnz;->a:Lldi;

    .line 5
    .line 6
    iput-object v0, p0, Lmoa;->a:Lldi;

    .line 7
    .line 8
    iget-object v0, p1, Lmnz;->b:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lmoa;->b:Landroid/content/Context;

    .line 14
    .line 15
    iget-object v0, p1, Lmnz;->c:Lmnu;

    .line 16
    .line 17
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lmoa;->c:Lmnu;

    .line 21
    .line 22
    iget-object v0, p1, Lmnz;->d:Lwyx;

    .line 23
    .line 24
    iput-object v0, p0, Lmoa;->d:Lwyx;

    .line 25
    .line 26
    iget-object v0, p1, Lmnz;->e:Lwyx;

    .line 27
    .line 28
    iput-object v0, p0, Lmoa;->e:Lwyx;

    .line 29
    .line 30
    iget-object v0, p1, Lmnz;->f:Ljava/util/Map;

    .line 31
    .line 32
    invoke-static {v0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    iput-object v0, p0, Lmoa;->f:Lwze;

    .line 37
    .line 38
    iget-object v0, p1, Lmnz;->g:Lmny;

    .line 39
    .line 40
    iput-object v0, p0, Lmoa;->g:Lmny;

    .line 41
    .line 42
    iget-boolean v0, p1, Lmnz;->h:Z

    .line 43
    .line 44
    iput-boolean v0, p0, Lmoa;->h:Z

    .line 45
    .line 46
    iget-boolean p1, p1, Lmnz;->i:Z

    .line 47
    .line 48
    iput-boolean p1, p0, Lmoa;->i:Z

    .line 49
    .line 50
    return-void
.end method


# virtual methods
.method public final a(Lldk;)Lmnw;
    .locals 1

    .line 1
    iget-object p0, p0, Lmoa;->f:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lmnw;

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    new-instance p0, Lmnw;

    .line 12
    .line 13
    const/4 v0, 0x2

    .line 14
    invoke-direct {p0, p1, v0}, Lmnw;-><init>(Lldk;I)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-object p0
.end method

.method public final b()Lwyx;
    .locals 4

    .line 1
    iget-object v0, p0, Lmoa;->d:Lwyx;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lmoa;->b:Landroid/content/Context;

    .line 6
    .line 7
    new-instance v1, Lnyp;

    .line 8
    .line 9
    invoke-direct {v1, v0}, Lnyp;-><init>(Landroid/content/Context;)V

    .line 10
    .line 11
    .line 12
    :try_start_0
    iget-object v0, v1, Lnyp;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v0, Lluk;

    .line 15
    .line 16
    invoke-virtual {v0}, Lluk;->h()Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    new-instance v2, Lkka;

    .line 21
    .line 22
    const/4 v3, 0x3

    .line 23
    invoke-direct {v2, v3}, Lkka;-><init>(I)V

    .line 24
    .line 25
    .line 26
    iget-object v1, v1, Lnyp;->b:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-static {v0, v2, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lxzq;

    .line 33
    .line 34
    invoke-virtual {v0}, Lxzq;->r()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Ljava/util/List;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 39
    .line 40
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    iput-object v0, p0, Lmoa;->d:Lwyx;

    .line 45
    .line 46
    if-nez v0, :cond_0

    .line 47
    .line 48
    sget-object v0, Lxed;->a:Lwyx;

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :catch_0
    move-exception p0

    .line 52
    goto :goto_0

    .line 53
    :catch_1
    move-exception p0

    .line 54
    :goto_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 55
    .line 56
    const-string v1, "Retrieval of recent fix data failed"

    .line 57
    .line 58
    invoke-direct {v0, v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    throw v0

    .line 62
    :cond_0
    :goto_1
    return-object v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-static {p0}, Lwcs;->bI(Ljava/lang/Object;)Lwrj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "entry_point"

    .line 6
    .line 7
    iget-object v2, p0, Lmoa;->a:Lldi;

    .line 8
    .line 9
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    const-string v1, "context"

    .line 13
    .line 14
    iget-object v2, p0, Lmoa;->b:Landroid/content/Context;

    .line 15
    .line 16
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    const-string v1, "appDoctorLogger"

    .line 20
    .line 21
    iget-object v2, p0, Lmoa;->c:Lmnu;

    .line 22
    .line 23
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    const-string v1, "recentFixes"

    .line 27
    .line 28
    iget-object v2, p0, Lmoa;->d:Lwyx;

    .line 29
    .line 30
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    const-string v1, "fixesExecutedThisIteration"

    .line 34
    .line 35
    iget-object v2, p0, Lmoa;->e:Lwyx;

    .line 36
    .line 37
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    const-string v1, "fixStatusesExecutedThisIteration"

    .line 41
    .line 42
    iget-object v2, p0, Lmoa;->f:Lwze;

    .line 43
    .line 44
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    const-string v1, "currentFixer"

    .line 48
    .line 49
    iget-object v2, p0, Lmoa;->g:Lmny;

    .line 50
    .line 51
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    const-string v1, "processRestartNeeded"

    .line 55
    .line 56
    iget-boolean v2, p0, Lmoa;->h:Z

    .line 57
    .line 58
    invoke-virtual {v0, v1, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 59
    .line 60
    .line 61
    const-string v1, "appRestartNeeded"

    .line 62
    .line 63
    iget-boolean p0, p0, Lmoa;->i:Z

    .line 64
    .line 65
    invoke-virtual {v0, v1, p0}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0
.end method
