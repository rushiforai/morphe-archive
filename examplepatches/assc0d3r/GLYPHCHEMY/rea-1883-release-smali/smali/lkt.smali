.class public final Llkt;
.super Llko;
.source "PG"


# instance fields
.field public final e:Lazq;

.field private final g:Llld;


# direct methods
.method public constructor <init>(Lllk;Llld;)V
    .locals 1

    .line 1
    sget-object v0, Llic;->a:Llic;

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Llko;-><init>(Lllk;Llic;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Lazq;

    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    invoke-direct {p1, v0}, Lazq;-><init>(I)V

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Llkt;->e:Lazq;

    .line 13
    .line 14
    iput-object p2, p0, Llkt;->g:Llld;

    .line 15
    .line 16
    iget-object p1, p0, Llkt;->f:Lllk;

    .line 17
    .line 18
    const-string p2, "ConnectionlessLifecycleHelper"

    .line 19
    .line 20
    invoke-interface {p1, p2, p0}, Lllk;->c(Ljava/lang/String;Lllj;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method private final m()V
    .locals 1

    .line 1
    iget-object v0, p0, Llkt;->e:Lazq;

    .line 2
    .line 3
    invoke-virtual {v0}, Lazq;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Llkt;->g:Llld;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Llld;->f(Llkt;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method


# virtual methods
.method protected final e(Llhx;I)V
    .locals 0

    .line 1
    iget-object p0, p0, Llkt;->g:Llld;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Llld;->d(Llhx;I)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method protected final f()V
    .locals 0

    .line 1
    iget-object p0, p0, Llkt;->g:Llld;

    .line 2
    .line 3
    invoke-virtual {p0}, Llld;->e()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final h()V
    .locals 0

    .line 1
    invoke-direct {p0}, Llkt;->m()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final i()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Llko;->a:Z

    .line 3
    .line 4
    invoke-direct {p0}, Llkt;->m()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Llko;->a:Z

    .line 3
    .line 4
    sget-object v0, Llld;->c:Ljava/lang/Object;

    .line 5
    .line 6
    iget-object v1, p0, Llkt;->g:Llld;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    iget-object v2, v1, Llld;->l:Llkt;

    .line 10
    .line 11
    if-ne v2, p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    iput-object p0, v1, Llld;->l:Llkt;

    .line 15
    .line 16
    iget-object p0, v1, Llld;->m:Ljava/util/Set;

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 19
    .line 20
    .line 21
    :cond_0
    monitor-exit v0

    .line 22
    return-void

    .line 23
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    throw p0

    .line 25
    :catchall_0
    move-exception p0

    .line 26
    goto :goto_0
.end method
