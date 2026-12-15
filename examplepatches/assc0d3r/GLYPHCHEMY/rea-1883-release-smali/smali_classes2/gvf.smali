.class public final Lgvf;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 32
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Landroid/content/Context;Lqxf;Lacjv;)V
    .locals 0

    .line 31
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgvf;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgvf;->d:Ljava/lang/Object;

    iput-object p3, p0, Lgvf;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcig;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgvf;->a:Ljava/lang/Object;

    .line 5
    .line 6
    new-instance p1, Lgvg;

    .line 7
    .line 8
    invoke-direct {p1, p0}, Lgvg;-><init>(Lgvf;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lgvf;->b:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance p1, Lchm;

    .line 14
    .line 15
    new-instance v0, Lgvh;

    .line 16
    .line 17
    invoke-direct {v0, p0}, Lgvh;-><init>(Lgvf;)V

    .line 18
    .line 19
    .line 20
    new-instance v1, Lgvi;

    .line 21
    .line 22
    invoke-direct {v1, p0}, Lgvi;-><init>(Lgvf;)V

    .line 23
    .line 24
    .line 25
    invoke-direct {p1, v0, v1}, Lchm;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iput-object p1, p0, Lgvf;->d:Ljava/lang/Object;

    .line 29
    .line 30
    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/ScheduledExecutorService;)V
    .locals 0

    .line 33
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgvf;->d:Ljava/lang/Object;

    new-instance p1, Ljava/lang/Object;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgvf;->a:Ljava/lang/Object;

    new-instance p1, Ljava/util/ArrayList;

    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lgvf;->b:Ljava/lang/Object;

    return-void
.end method

.method public static bridge synthetic g(Lgvf;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lgvf;->c:Ljava/lang/Object;

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final declared-synchronized a()Lgui;
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgvf;->c:Ljava/lang/Object;

    .line 3
    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lgvf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Lcig;

    .line 9
    .line 10
    const-class v1, Lgui;

    .line 11
    .line 12
    invoke-virtual {v0, v1}, Lcig;->e(Ljava/lang/Class;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lgui;

    .line 17
    .line 18
    iput-object v0, p0, Lgvf;->c:Ljava/lang/Object;

    .line 19
    .line 20
    :cond_0
    iget-object v0, p0, Lgvf;->c:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v0, Lgui;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    monitor-exit p0

    .line 25
    return-object v0

    .line 26
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 27
    throw v0

    .line 28
    :catchall_0
    move-exception v0

    .line 29
    goto :goto_0
.end method

.method public final b(Lacvx;)Ljava/lang/Object;
    .locals 3

    .line 1
    new-instance v0, Lewh;

    .line 2
    .line 3
    const/16 v1, 0x12

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lewh;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lgvf;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lcig;

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-static {p0, v1, v2, v0, p1}, Lcii;->m(Lcig;ZZLacxs;Lacvx;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final c()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Lgvf;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lgvf;->c:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-object p0

    .line 8
    :catchall_0
    move-exception p0

    .line 9
    monitor-exit v0

    .line 10
    throw p0
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Lgvf;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iput-object v1, p0, Lgvf;->c:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p0}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-interface {p0}, Ljava/util/List;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    monitor-exit v0

    .line 17
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_0

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lbdi;

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    return-void

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    monitor-exit v0

    .line 40
    throw p0
.end method

.method public final e(Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Lgvf;->c:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    iput-object v1, p0, Lgvf;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iget-object v2, p0, Lgvf;->d:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v0, Landroid/view/View;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-interface {v2, v0, v1, v3}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 14
    .line 15
    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Lgvf;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lacjv;

    .line 21
    .line 22
    invoke-virtual {p0}, Lacjv;->an()V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final f(Landroid/view/View;)V
    .locals 3

    .line 1
    invoke-static {}, Lqyi;->v()Lqye;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0, p1}, Lqye;->F(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lgvf;->d:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {v1}, Lqxf;->a()Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v0, v2}, Lqye;->e(Landroid/view/View;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lqye;->O()V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Lqye;->a()Lqye;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    sget-object v2, Lqyd;->d:Lqyd;

    .line 25
    .line 26
    iput-object v2, v0, Lqye;->k:Lqyd;

    .line 27
    .line 28
    const/4 v2, 0x1

    .line 29
    invoke-virtual {v0, v2}, Lqye;->g(Z)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v2}, Lqye;->h(Z)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v2}, Lqye;->q(Z)V

    .line 36
    .line 37
    .line 38
    new-instance v2, Lffw;

    .line 39
    .line 40
    invoke-direct {v2, p0, p1}, Lffw;-><init>(Lgvf;Landroid/view/View;)V

    .line 41
    .line 42
    .line 43
    iput-object v2, v0, Lqye;->d:Lqxc;

    .line 44
    .line 45
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    invoke-interface {v1, p0}, Lqxf;->v(Lqyi;)V

    .line 50
    .line 51
    .line 52
    return-void
.end method
