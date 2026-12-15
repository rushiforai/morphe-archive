.class public final Ldmd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/service/personalcontext/embedded/InsightSurfaceClient$ClientCallback;


# instance fields
.field final synthetic a:Ldmf;

.field final synthetic b:Ladci;

.field final synthetic c:Lacxs;

.field final synthetic d:Lacxs;

.field final synthetic e:Ladby;


# direct methods
.method public constructor <init>(Ldmf;Ladby;Ladci;Lacxs;Lacxs;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldmd;->a:Ldmf;

    .line 2
    .line 3
    iput-object p2, p0, Ldmd;->e:Ladby;

    .line 4
    .line 5
    iput-object p3, p0, Ldmd;->b:Ladci;

    .line 6
    .line 7
    iput-object p4, p0, Ldmd;->c:Lacxs;

    .line 8
    .line 9
    iput-object p5, p0, Ldmd;->d:Lacxs;

    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final onError(Landroid/service/personalcontext/embedded/InsightSurfaceSessionException;)V
    .locals 2

    .line 1
    const-string v0, "exception"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ldmd;->e:Ladby;

    .line 7
    .line 8
    :try_start_0
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Ladef;->w()Z

    .line 12
    .line 13
    .line 14
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    iget-object p0, p0, Ldmd;->b:Ladci;

    .line 16
    .line 17
    const-string v1, "onError"

    .line 18
    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    :try_start_1
    new-instance v0, Ldmp;

    .line 22
    .line 23
    invoke-direct {v0, p1}, Ldmp;-><init>(Ljava/lang/Exception;)V

    .line 24
    .line 25
    .line 26
    invoke-static {p0, v1, v0}, Ladcl;->j(Ladci;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    new-instance v0, Ldmo;

    .line 31
    .line 32
    invoke-direct {v0, p1}, Ldmo;-><init>(Ljava/lang/Exception;)V

    .line 33
    .line 34
    .line 35
    invoke-static {p0, v1, v0}, Ladcl;->j(Ladci;Ljava/lang/String;Ljava/lang/Throwable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 36
    .line 37
    .line 38
    :goto_0
    return-void

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    new-instance p1, Ldmh;

    .line 41
    .line 42
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 43
    .line 44
    .line 45
    throw p1
.end method

.method public final onScrollDelta(FF)V
    .locals 6

    .line 1
    iget-object p0, p0, Ldmd;->d:Lacxs;

    .line 2
    .line 3
    :try_start_0
    new-instance v0, Ldqg;

    .line 4
    .line 5
    sget-object v1, Ldry;->b:Ldry;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/16 v5, 0x12

    .line 9
    .line 10
    move v3, p1

    .line 11
    move v4, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Ldqg;-><init>(Ldry;IFFI)V

    .line 13
    .line 14
    .line 15
    invoke-static {v0}, Lfhf;->ab(Ldos;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception v0

    .line 24
    move-object p0, v0

    .line 25
    new-instance p1, Ldmh;

    .line 26
    .line 27
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 28
    .line 29
    .line 30
    throw p1
.end method

.method public final onScrollStart(I)V
    .locals 6

    .line 1
    iget-object p0, p0, Ldmd;->d:Lacxs;

    .line 2
    .line 3
    :try_start_0
    new-instance v0, Ldqg;

    .line 4
    .line 5
    sget-object v1, Ldry;->a:Ldry;

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    const/16 v5, 0x1c

    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    move v2, p1

    .line 12
    invoke-direct/range {v0 .. v5}, Ldqg;-><init>(Ldry;IFFI)V

    .line 13
    .line 14
    .line 15
    invoke-static {v0}, Lfhf;->ab(Ldos;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception v0

    .line 24
    move-object p0, v0

    .line 25
    new-instance p1, Ldmh;

    .line 26
    .line 27
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 28
    .line 29
    .line 30
    throw p1
.end method

.method public final onScrollStop(IFF)V
    .locals 6

    .line 1
    iget-object p0, p0, Ldmd;->d:Lacxs;

    .line 2
    .line 3
    :try_start_0
    new-instance v0, Ldqg;

    .line 4
    .line 5
    sget-object v1, Ldry;->c:Ldry;

    .line 6
    .line 7
    const/16 v5, 0x10

    .line 8
    .line 9
    move v2, p1

    .line 10
    move v3, p2

    .line 11
    move v4, p3

    .line 12
    invoke-direct/range {v0 .. v5}, Ldqg;-><init>(Ldry;IFFI)V

    .line 13
    .line 14
    .line 15
    invoke-static {v0}, Lfhf;->ab(Ldos;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :catchall_0
    move-exception v0

    .line 24
    move-object p0, v0

    .line 25
    new-instance p1, Ldmh;

    .line 26
    .line 27
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 28
    .line 29
    .line 30
    throw p1
.end method

.method public final onSessionCreated(Landroid/service/personalcontext/embedded/InsightSurfaceSession;)V
    .locals 1

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ldmd;->a:Ldmf;

    .line 7
    .line 8
    :try_start_0
    iput-object p1, v0, Ldmf;->f:Landroid/service/personalcontext/embedded/InsightSurfaceSession;

    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/service/personalcontext/embedded/InsightSurfaceSession;->getSurfacePackage()Landroid/view/SurfaceControlViewHost$SurfacePackage;

    .line 11
    .line 12
    .line 13
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    iget-object p0, p0, Ldmd;->e:Ladby;

    .line 15
    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    :try_start_1
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 23
    .line 24
    const-string v0, "Session created with null SurfacePackage."

    .line 25
    .line 26
    invoke-direct {p1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, p1}, Ladby;->c(Ljava/lang/Throwable;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    .line 31
    .line 32
    :goto_0
    return-void

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    new-instance p1, Ldmh;

    .line 35
    .line 36
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 37
    .line 38
    .line 39
    throw p1
.end method

.method public final onSessionDestroyed(Landroid/service/personalcontext/embedded/InsightSurfaceSession;)V
    .locals 1

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ldmd;->b:Ladci;

    .line 7
    .line 8
    :try_start_0
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    const-string p1, "onSessionDestroyed"

    .line 12
    .line 13
    new-instance v0, Ldmn;

    .line 14
    .line 15
    invoke-direct {v0}, Ldmn;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-static {p0, p1, v0}, Ladcl;->j(Ladci;Ljava/lang/String;Ljava/lang/Throwable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    new-instance p1, Ldmh;

    .line 24
    .line 25
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 26
    .line 27
    .line 28
    throw p1
.end method

.method public final onSessionUpdated(Landroid/service/personalcontext/embedded/InsightSurfaceSession;)V
    .locals 1

    .line 1
    const-string v0, "session"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Ldmd;->a:Ldmf;

    .line 7
    .line 8
    :try_start_0
    iget-object p0, p0, Ldmf;->h:Ladby;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    sget-object p1, Lactx;->a:Lactx;

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Ladef;->S(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void

    .line 18
    :catchall_0
    move-exception p0

    .line 19
    new-instance p1, Ldmh;

    .line 20
    .line 21
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 22
    .line 23
    .line 24
    throw p1
.end method

.method public final onSizeChanged(II)V
    .locals 1

    .line 1
    iget-object p0, p0, Ldmd;->c:Lacxs;

    .line 2
    .line 3
    :try_start_0
    new-instance v0, Ldmg;

    .line 4
    .line 5
    invoke-direct {v0, p1, p2}, Ldmg;-><init>(II)V

    .line 6
    .line 7
    .line 8
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    .line 11
    return-void

    .line 12
    :catchall_0
    move-exception p0

    .line 13
    new-instance p1, Ldmh;

    .line 14
    .line 15
    invoke-direct {p1, p0}, Ldmh;-><init>(Ljava/lang/Throwable;)V

    .line 16
    .line 17
    .line 18
    throw p1
.end method
