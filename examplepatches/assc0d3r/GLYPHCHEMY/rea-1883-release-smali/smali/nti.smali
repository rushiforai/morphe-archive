.class public final Lnti;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnth;
.implements Lobz;


# instance fields
.field public a:Lntb;

.field private final b:Lycf;

.field private c:Lorm;

.field private final d:Lqhw;


# direct methods
.method public constructor <init>(Lqhw;Lycf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnti;->d:Lqhw;

    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput-object p1, p0, Lnti;->a:Lntb;

    .line 8
    .line 9
    iput-object p2, p0, Lnti;->b:Lycf;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a()Lntb;
    .locals 0

    .line 1
    iget-object p0, p0, Lnti;->a:Lntb;

    .line 2
    .line 3
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lnti;->a:Lntb;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string p2, "The local content fetcher is null."

    .line 6
    .line 7
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    const-string v1, "The instance of local content fetcher is: "

    .line 24
    .line 25
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lnti;->a:Lntb;

    .line 33
    .line 34
    instance-of v1, v0, Lnva;

    .line 35
    .line 36
    if-eqz v1, :cond_1

    .line 37
    .line 38
    check-cast v0, Lnva;

    .line 39
    .line 40
    invoke-virtual {v0, p1, p2}, Lnva;->dump(Landroid/util/Printer;Z)V

    .line 41
    .line 42
    .line 43
    :cond_1
    :goto_0
    iget-object p0, p0, Lnti;->c:Lorm;

    .line 44
    .line 45
    if-nez p0, :cond_2

    .line 46
    .line 47
    const-string p0, "The init future is null."

    .line 48
    .line 49
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_2
    invoke-virtual {p0}, Lorm;->w()Lorw;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    const-string p2, "The state of init future is: "

    .line 62
    .line 63
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    :goto_1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 71
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 3

    .line 1
    const-string p2, "LocalContentFetcherModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object p2, Lobw;->b:Lobw;

    .line 7
    .line 8
    invoke-virtual {p2, p0}, Lobw;->a(Lobz;)V

    .line 9
    .line 10
    .line 11
    iget-object p2, p0, Lnti;->a:Lntb;

    .line 12
    .line 13
    if-nez p2, :cond_0

    .line 14
    .line 15
    new-instance p2, Lnva;

    .line 16
    .line 17
    iget-object v0, p0, Lnti;->d:Lqhw;

    .line 18
    .line 19
    invoke-direct {p2, p1, v0}, Lnva;-><init>(Landroid/content/Context;Lqhw;)V

    .line 20
    .line 21
    .line 22
    iput-object p2, p0, Lnti;->a:Lntb;

    .line 23
    .line 24
    sget-object p1, Lntc;->b:Lomh;

    .line 25
    .line 26
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    check-cast p1, Ljava/lang/Long;

    .line 31
    .line 32
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    .line 33
    .line 34
    .line 35
    move-result-wide p1

    .line 36
    iget-object v0, p0, Lnti;->b:Lycf;

    .line 37
    .line 38
    new-instance v1, Lmvu;

    .line 39
    .line 40
    const/16 v2, 0x14

    .line 41
    .line 42
    invoke-direct {v1, p0, v2}, Lmvu;-><init>(Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 46
    .line 47
    invoke-interface {v0, v1, p1, p2, v2}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-virtual {p1}, Lorm;->r()Lorm;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    iput-object p1, p0, Lnti;->c:Lorm;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 60
    .line 61
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "LocalContentFetcherModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object v0, Lobw;->b:Lobw;

    .line 7
    .line 8
    invoke-virtual {v0, p0}, Lobw;->c(Lobz;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lnti;->c:Lorm;

    .line 12
    .line 13
    invoke-static {v0}, Lory;->f(Ljava/util/concurrent/Future;)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lnti;->c:Lorm;

    .line 18
    .line 19
    iget-object v1, p0, Lnti;->a:Lntb;

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-interface {v1}, Lntb;->close()V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lnti;->a:Lntb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 29
    .line 30
    .line 31
    return-void

    .line 32
    :catchall_0
    move-exception p0

    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 34
    .line 35
    .line 36
    throw p0
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
