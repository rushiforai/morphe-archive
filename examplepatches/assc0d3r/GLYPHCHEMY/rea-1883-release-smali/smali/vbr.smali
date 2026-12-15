.class public final Lvbr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public volatile a:Lvbu;

.field public volatile b:Z

.field public volatile c:Lvbl;


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lvbt;Labso;Lwrk;Lactd;Laccp;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lvbt;->a:Lvbu;

    .line 5
    .line 6
    iput-object v0, p0, Lvbr;->a:Lvbu;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lvbr;->b:Z

    .line 10
    .line 11
    new-instance v2, Lvbn;

    .line 12
    .line 13
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v2, p0, Lvbr;->c:Lvbl;

    .line 17
    .line 18
    invoke-virtual {p5}, Lwrk;->f()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    new-instance v3, Lvbq;

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    move-object v7, v0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move-object v7, p6

    .line 30
    :goto_0
    move-object v1, p0

    .line 31
    move-object v2, p1

    .line 32
    move-object v5, p2

    .line 33
    move-object v6, p3

    .line 34
    move-object v4, p7

    .line 35
    move-object v0, v3

    .line 36
    move-object v3, p4

    .line 37
    invoke-direct/range {v0 .. v7}, Lvbq;-><init>(Lvbr;Landroid/content/Context;Labso;Laccp;Ljava/util/concurrent/Executor;Lvbt;Lactd;)V

    .line 38
    .line 39
    .line 40
    invoke-interface {p2, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 41
    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final a(Labso;Laccp;)V
    .locals 7

    .line 1
    :try_start_0
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    check-cast p1, Luvh;

    .line 6
    .line 7
    invoke-interface {p1}, Luvh;->b()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    iput-boolean v0, p0, Lvbr;->b:Z

    .line 12
    .line 13
    invoke-interface {p1}, Luvh;->a()I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    new-instance v0, Lvbm;

    .line 18
    .line 19
    invoke-direct {v0, p1}, Lvbm;-><init>(I)V

    .line 20
    .line 21
    .line 22
    iget-boolean p1, p2, Laccp;->a:Z

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    new-instance p1, Lvbn;

    .line 27
    .line 28
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    new-instance p1, Lvbp;

    .line 33
    .line 34
    iget-object p2, p2, Laccp;->b:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-direct {p1, v0, p2}, Lvbp;-><init>(Lactd;Lmph;)V

    .line 37
    .line 38
    .line 39
    :goto_0
    iput-object p1, p0, Lvbr;->c:Lvbl;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    .line 41
    goto :goto_1

    .line 42
    :catchall_0
    move-exception v0

    .line 43
    move-object p1, v0

    .line 44
    move-object v6, p1

    .line 45
    sget-object p1, Lusp;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/16 v4, 0x7c

    .line 52
    .line 53
    const-string v5, "Sampler.java"

    .line 54
    .line 55
    const-string v1, "Couldn\'t get config"

    .line 56
    .line 57
    const-string v2, "com/google/android/libraries/performance/primes/sampling/Sampler"

    .line 58
    .line 59
    const-string v3, "fetchConfig"

    .line 60
    .line 61
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 62
    .line 63
    .line 64
    const/4 p1, 0x0

    .line 65
    iput-boolean p1, p0, Lvbr;->b:Z

    .line 66
    .line 67
    :goto_1
    return-void
.end method
