.class public final Lrpv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lycf;

.field public final c:Ljava/util/HashMap;

.field private final d:Lqnd;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqnd;Lycf;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lrpv;->c:Ljava/util/HashMap;

    .line 10
    .line 11
    iput-object p1, p0, Lrpv;->a:Landroid/content/Context;

    .line 12
    .line 13
    iput-object p2, p0, Lrpv;->d:Lqnd;

    .line 14
    .line 15
    iput-object p3, p0, Lrpv;->b:Lycf;

    .line 16
    .line 17
    return-void
.end method

.method public static f(Landroid/content/Context;)Lrpv;
    .locals 2

    .line 1
    new-instance v0, Lycq;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lycq;-><init>([B)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {v0, p0}, Lycq;->e(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0}, Lycq;->g()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0}, Lycq;->f()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0}, Lycq;->d()Lrpv;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method private final g(Lrpo;Lrpu;Lj$/time/Duration;)Lorm;
    .locals 6

    .line 1
    new-instance v0, Lrpr;

    .line 2
    .line 3
    const/4 v5, 0x0

    .line 4
    move-object v1, p0

    .line 5
    move-object v3, p1

    .line 6
    move-object v2, p2

    .line 7
    move-object v4, p3

    .line 8
    invoke-direct/range {v0 .. v5}, Lrpr;-><init>(Lrpv;Lrpu;Lrpo;Lj$/time/Duration;I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, v1, Lrpv;->b:Lycf;

    .line 12
    .line 13
    invoke-static {v0, p0}, Lorm;->o(Lyag;Ljava/util/concurrent/Executor;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method


# virtual methods
.method public final a(Lrpo;)Lorm;
    .locals 1

    .line 1
    iget-object v0, p0, Lrpv;->a:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Lrpv;->d:Lqnd;

    .line 4
    .line 5
    invoke-interface {p1, v0}, Lrpo;->iX(Landroid/content/Context;)Lqnu;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p0, p1}, Lqnd;->c(Lqnu;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p0}, Lorm;->i(Lycb;)Lorm;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Lroy;)Lorm;
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lrpv;->a(Lrpo;)Lorm;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lqbv;

    .line 6
    .line 7
    const/16 v1, 0xf

    .line 8
    .line 9
    invoke-direct {v0, v1}, Lqbv;-><init>(I)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lrpv;->b:Lycf;

    .line 13
    .line 14
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final c(Lroz;)Lorm;
    .locals 3

    .line 1
    sget-object v0, Lrpu;->a:Lrpu;

    .line 2
    .line 3
    sget-object v1, Lrpd;->l:Lomh;

    .line 4
    .line 5
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljava/lang/Long;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    invoke-static {v1, v2}, Lj$/time/Duration;->ofHours(J)Lj$/time/Duration;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-direct {p0, p1, v0, v1}, Lrpv;->g(Lrpo;Lrpu;Lj$/time/Duration;)Lorm;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    new-instance v0, Lqbv;

    .line 24
    .line 25
    const/16 v1, 0x10

    .line 26
    .line 27
    invoke-direct {v0, v1}, Lqbv;-><init>(I)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Lrpv;->b:Lycf;

    .line 31
    .line 32
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method public final close()V
    .locals 2

    .line 1
    iget-object p0, p0, Lrpv;->c:Ljava/util/HashMap;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    invoke-virtual {p0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lqnf;

    .line 23
    .line 24
    invoke-virtual {v1}, Lqnf;->close()V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {p0}, Ljava/util/HashMap;->clear()V

    .line 29
    .line 30
    .line 31
    monitor-exit p0

    .line 32
    return-void

    .line 33
    :goto_1
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    throw v0

    .line 35
    :catchall_0
    move-exception v0

    .line 36
    goto :goto_1
.end method

.method public final d(Lrqe;)Lorm;
    .locals 3

    .line 1
    sget-object v0, Lrpu;->b:Lrpu;

    .line 2
    .line 3
    sget-object v1, Lrpd;->m:Lomh;

    .line 4
    .line 5
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljava/lang/Long;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    invoke-static {v1, v2}, Lj$/time/Duration;->ofHours(J)Lj$/time/Duration;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-direct {p0, p1, v0, v1}, Lrpv;->g(Lrpo;Lrpu;Lj$/time/Duration;)Lorm;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    new-instance v0, Lqbv;

    .line 24
    .line 25
    const/16 v1, 0xf

    .line 26
    .line 27
    invoke-direct {v0, v1}, Lqbv;-><init>(I)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Lrpv;->b:Lycf;

    .line 31
    .line 32
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0
.end method

.method public final e(Lrpm;)Lorn;
    .locals 3

    .line 1
    new-instance v0, Llwz;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Llwz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    new-instance p0, Lorp;

    .line 10
    .line 11
    invoke-direct {p0, v0}, Lorp;-><init>(Lwqz;)V

    .line 12
    .line 13
    .line 14
    return-object p0
.end method
