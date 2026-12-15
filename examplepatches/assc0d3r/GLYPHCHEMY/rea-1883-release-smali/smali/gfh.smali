.class public Lgfh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgfo;


# instance fields
.field public final a:Lyce;

.field private final b:Lgfn;

.field private final c:Lqhs;

.field private final d:Lqhw;

.field private e:Lgfj;

.field private final f:Lphl;

.field private final g:Ljava/util/function/Consumer;

.field private final h:Lomj;

.field private final i:Landroid/content/Context;

.field private final j:Ladxy;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhs;Lqhw;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lphl;

    .line 5
    .line 6
    new-instance v1, Lfdt;

    .line 7
    .line 8
    const/4 v2, 0x3

    .line 9
    invoke-direct {v1, v2}, Lfdt;-><init>(I)V

    .line 10
    .line 11
    .line 12
    new-instance v3, Lgbb;

    .line 13
    .line 14
    invoke-direct {v3, p0, v2}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-direct {v0, v1, v3}, Lphl;-><init>(Ljava/util/function/Function;Ljava/util/function/Consumer;)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lgfh;->f:Lphl;

    .line 21
    .line 22
    new-instance v0, Lgbb;

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    invoke-direct {v0, p0, v1}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    iput-object v0, p0, Lgfh;->g:Ljava/util/function/Consumer;

    .line 29
    .line 30
    iput-object p1, p0, Lgfh;->i:Landroid/content/Context;

    .line 31
    .line 32
    iput-object p2, p0, Lgfh;->c:Lqhs;

    .line 33
    .line 34
    iput-object p3, p0, Lgfh;->d:Lqhw;

    .line 35
    .line 36
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 37
    .line 38
    .line 39
    move-result-object p2

    .line 40
    iget-object p2, p2, Lnqa;->c:Lycf;

    .line 41
    .line 42
    iput-object p2, p0, Lgfh;->a:Lyce;

    .line 43
    .line 44
    new-instance p3, Ladxy;

    .line 45
    .line 46
    invoke-direct {p3, p0}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    iput-object p3, p0, Lgfh;->j:Ladxy;

    .line 50
    .line 51
    new-instance p3, Lgfn;

    .line 52
    .line 53
    invoke-static {p1}, Lqbo;->a(Landroid/content/Context;)Lqbo;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-static {p1}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    invoke-direct {p3, p1, v0, p2, v1}, Lgfn;-><init>(Landroid/content/Context;Lqbo;Lyce;Lnzo;)V

    .line 62
    .line 63
    .line 64
    iput-object p3, p0, Lgfh;->b:Lgfn;

    .line 65
    .line 66
    new-instance p1, Levm;

    .line 67
    .line 68
    const/4 p2, 0x6

    .line 69
    invoke-direct {p1, p0, p2}, Levm;-><init>(Ljava/lang/Object;I)V

    .line 70
    .line 71
    .line 72
    iput-object p1, p0, Lgfh;->h:Lomj;

    .line 73
    .line 74
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;)Lycb;
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lgfm;

    .line 6
    .line 7
    iget-object p0, p0, Lgfh;->b:Lgfn;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-direct {v0, p0, v1}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 18
    .line 19
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Ljava/lang/Iterable;

    .line 24
    .line 25
    new-instance p1, Lyaq;

    .line 26
    .line 27
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    const/4 v0, 0x1

    .line 32
    invoke-direct {p1, p0, v0}, Lyaq;-><init>(Lwyn;Z)V

    .line 33
    .line 34
    .line 35
    return-object p1
.end method

.method public final b(Lxaf;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lgfh;->b:Lgfn;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lgfn;->c(Lxaf;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final c(Ljava/util/List;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Lgbo;->a(Ljava/util/List;)Lxaf;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Lgfh;->b(Lxaf;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 6
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 4

    .line 1
    const-string p2, "DelightKlpDownloadModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object p2, p0, Lgfh;->f:Lphl;

    .line 7
    .line 8
    iget-object v0, p0, Lgfh;->a:Lyce;

    .line 9
    .line 10
    invoke-virtual {p2, v0}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 11
    .line 12
    .line 13
    iget-object p2, p0, Lgfh;->h:Lomj;

    .line 14
    .line 15
    const/4 v0, 0x2

    .line 16
    new-array v0, v0, [Lomh;

    .line 17
    .line 18
    sget-object v1, Lgey;->a:Lomh;

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    aput-object v1, v0, v2

    .line 22
    .line 23
    sget-object v1, Lgey;->b:Lomh;

    .line 24
    .line 25
    const/4 v3, 0x1

    .line 26
    aput-object v1, v0, v3

    .line 27
    .line 28
    sget-object v1, Lomk;->a:Lomh;

    .line 29
    .line 30
    sget-object v1, Lomq;->a:Lomq;

    .line 31
    .line 32
    invoke-virtual {v1, p2, v0}, Lomq;->o(Lomj;[Lomh;)V

    .line 33
    .line 34
    .line 35
    invoke-static {p1}, Lgea;->a(Landroid/content/Context;)Lgea;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    iget-object v0, p0, Lgfh;->j:Ladxy;

    .line 40
    .line 41
    iget-object p2, p2, Lgea;->c:Ljava/util/List;

    .line 42
    .line 43
    invoke-interface {p2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    iget-object p2, p0, Lgfh;->i:Landroid/content/Context;

    .line 47
    .line 48
    invoke-static {p2}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 49
    .line 50
    .line 51
    move-result-object p2

    .line 52
    const-string v0, "delight"

    .line 53
    .line 54
    iget-object v1, p0, Lgfh;->g:Ljava/util/function/Consumer;

    .line 55
    .line 56
    invoke-virtual {p2, v0, v1}, Lnzo;->d(Ljava/lang/String;Ljava/util/function/Consumer;)V

    .line 57
    .line 58
    .line 59
    new-instance p2, Lgfj;

    .line 60
    .line 61
    iget-object v0, p0, Lgfh;->b:Lgfn;

    .line 62
    .line 63
    iget-object v1, p0, Lgfh;->c:Lqhs;

    .line 64
    .line 65
    invoke-direct {p2, p1, v0, v1}, Lgfj;-><init>(Landroid/content/Context;Lgfn;Lqhs;)V

    .line 66
    .line 67
    .line 68
    iput-object p2, p0, Lgfh;->e:Lgfj;

    .line 69
    .line 70
    iget-object p0, p0, Lgfh;->d:Lqhw;

    .line 71
    .line 72
    new-array p1, v3, [Ljava/lang/Object;

    .line 73
    .line 74
    aput-object p2, p1, v2

    .line 75
    .line 76
    invoke-static {p1, v3}, Lxku;->y([Ljava/lang/Object;I)V

    .line 77
    .line 78
    .line 79
    new-instance p2, Lxed;

    .line 80
    .line 81
    invoke-direct {p2, p1, v3}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 82
    .line 83
    .line 84
    invoke-interface {p0, p2}, Lqhw;->b(Ljava/util/Collection;)Lqhw;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 85
    .line 86
    .line 87
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :catchall_0
    move-exception p0

    .line 92
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 93
    .line 94
    .line 95
    throw p0
.end method

.method public final gc()V
    .locals 3

    .line 1
    const-string v0, "DelightKlpDownloadModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lgfh;->f:Lphl;

    .line 7
    .line 8
    invoke-virtual {v0}, Lphm;->f()V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lgfh;->h:Lomj;

    .line 12
    .line 13
    invoke-static {v0}, Lomk;->l(Lomj;)V

    .line 14
    .line 15
    .line 16
    iget-object v0, p0, Lgfh;->i:Landroid/content/Context;

    .line 17
    .line 18
    invoke-static {v0}, Lgea;->a(Landroid/content/Context;)Lgea;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    iget-object v2, p0, Lgfh;->j:Ladxy;

    .line 23
    .line 24
    iget-object v1, v1, Lgea;->c:Ljava/util/List;

    .line 25
    .line 26
    invoke-interface {v1, v2}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    invoke-static {v0}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    const-string v1, "delight"

    .line 34
    .line 35
    iget-object v2, p0, Lgfh;->g:Ljava/util/function/Consumer;

    .line 36
    .line 37
    invoke-virtual {v0, v1, v2}, Lnzo;->e(Ljava/lang/String;Ljava/util/function/Consumer;)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lgfh;->e:Lgfj;

    .line 41
    .line 42
    if-eqz v0, :cond_0

    .line 43
    .line 44
    iget-object v1, p0, Lgfh;->d:Lqhw;

    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-interface {v1, v0}, Lqhw;->d(Ljava/util/Collection;)Lqhw;

    .line 55
    .line 56
    .line 57
    const/4 v0, 0x0

    .line 58
    iput-object v0, p0, Lgfh;->e:Lgfj;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 59
    .line 60
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 61
    .line 62
    .line 63
    return-void

    .line 64
    :catchall_0
    move-exception p0

    .line 65
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 66
    .line 67
    .line 68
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
