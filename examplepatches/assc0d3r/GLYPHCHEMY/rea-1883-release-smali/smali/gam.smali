.class public final Lgam;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfza;


# instance fields
.field public c:Lbdi;

.field private final d:Lgal;

.field private final e:Lybv;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lakz;

    .line 5
    .line 6
    const/16 v1, 0xf

    .line 7
    .line 8
    invoke-direct {v0, p0, v1}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iput-object v0, p0, Lgam;->e:Lybv;

    .line 20
    .line 21
    new-instance v0, Lgal;

    .line 22
    .line 23
    new-instance v1, Lgbb;

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    invoke-direct {v1, p0, v2}, Lgbb;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    const-class v2, Lfzz;

    .line 30
    .line 31
    invoke-direct {v0, v2, v1}, Lgal;-><init>(Ljava/lang/Class;Ljava/util/function/Consumer;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lgam;->d:Lgal;

    .line 35
    .line 36
    invoke-virtual {v0, p1}, Lgal;->b(Landroid/content/Context;)V

    .line 37
    .line 38
    .line 39
    return-void
.end method


# virtual methods
.method public final a()Lfyq;
    .locals 1

    .line 1
    :try_start_0
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxzq;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lxzq;->get()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lfza;

    .line 14
    .line 15
    invoke-interface {p0}, Lfza;->a()Lfyq;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance p0, Lgaj;

    .line 21
    .line 22
    const/4 v0, 0x1

    .line 23
    invoke-direct {p0, v0}, Lgaj;-><init>(I)V
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :catch_0
    new-instance p0, Lgaj;

    .line 28
    .line 29
    const/4 v0, 0x0

    .line 30
    invoke-direct {p0, v0}, Lgaj;-><init>(I)V

    .line 31
    .line 32
    .line 33
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/String;)Lfyv;
    .locals 1

    .line 1
    :try_start_0
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxzq;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Lxzq;->get()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lfza;

    .line 14
    .line 15
    invoke-interface {p0, p1}, Lfza;->b(Ljava/lang/String;)Lfyv;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    sget-object p0, Lfyv;->a:Lfyv;
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :catch_0
    sget-object p0, Lfyv;->a:Lfyv;

    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lgab;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, p1, v1}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final d(Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lfxv;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p1, v1}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final e(Ljava/lang/String;Ljava/util/Collection;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lepo;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, p1, p2, v1}, Lepo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 9
    .line 10
    sget-object p1, Lyav;->a:Lyav;

    .line 11
    .line 12
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final f(Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lfxv;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p1, v1}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final g(Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lgab;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p1, v1}, Lgab;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final h(Ljava/lang/String;I)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lwml;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p1, p2, v1}, Lwml;-><init>(Ljava/lang/Object;II)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final i(Ljava/lang/String;ILukh;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lgmq;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p1, p2, p3, v1}, Lgmq;-><init>(Ljava/lang/String;ILukh;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final j(Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lfxv;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, p1, v1}, Lfxv;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object p1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final k(Ljava/lang/String;Lukc;)Lycb;
    .locals 1

    .line 1
    new-instance p1, Lepo;

    .line 2
    .line 3
    const/16 v0, 0x9

    .line 4
    .line 5
    invoke-direct {p1, p2, v0}, Lepo;-><init>(Lukc;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 9
    .line 10
    sget-object p2, Lyav;->a:Lyav;

    .line 11
    .line 12
    invoke-virtual {p0, p1, p2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final l(Ljava/lang/String;Luhx;Lukc;)Lycb;
    .locals 6

    .line 1
    new-instance v0, Lfnx;

    .line 2
    .line 3
    const/4 v4, 0x5

    .line 4
    const/4 v5, 0x0

    .line 5
    move-object v1, p1

    .line 6
    move-object v2, p2

    .line 7
    move-object v3, p3

    .line 8
    invoke-direct/range {v0 .. v5}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 12
    .line 13
    sget-object p1, Lyav;->a:Lyav;

    .line 14
    .line 15
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final m()Lycb;
    .locals 2

    .line 1
    new-instance v0, Lfyx;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Lfyx;-><init>(I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object v1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-virtual {p0, v0, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final n(Lfzt;)V
    .locals 2

    .line 1
    new-instance v0, Lfzc;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p0, p1, v1}, Lfzc;-><init>(Lgam;Lfzt;I)V

    .line 5
    .line 6
    .line 7
    sget-object p1, Lyav;->a:Lyav;

    .line 8
    .line 9
    new-instance v1, Lybp;

    .line 10
    .line 11
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 12
    .line 13
    invoke-direct {v1, p0, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0, v1, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final o()V
    .locals 3

    .line 1
    new-instance v0, Lgcr;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lgcr;-><init>(Lgam;I)V

    .line 5
    .line 6
    .line 7
    sget-object v1, Lyav;->a:Lyav;

    .line 8
    .line 9
    new-instance v2, Lybp;

    .line 10
    .line 11
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 12
    .line 13
    invoke-direct {v2, p0, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0, v2, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public final p()V
    .locals 2

    .line 1
    new-instance v0, Lfli;

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {v0, p0, v1}, Lfli;-><init>(Lgam;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 8
    .line 9
    sget-object v1, Lyav;->a:Lyav;

    .line 10
    .line 11
    invoke-static {p0, v0, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final q(Ljava/lang/String;)Lkso;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final r(Ljava/util/List;Ljava/lang/String;ILuhx;Lfzt;)Lycb;
    .locals 6

    .line 1
    new-instance v0, Lgak;

    .line 2
    .line 3
    move-object v1, p1

    .line 4
    move-object v2, p2

    .line 5
    move v3, p3

    .line 6
    move-object v4, p4

    .line 7
    move-object v5, p5

    .line 8
    invoke-direct/range {v0 .. v5}, Lgak;-><init>(Ljava/util/List;Ljava/lang/String;ILuhx;Lfzt;)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lgam;->e:Lybv;

    .line 12
    .line 13
    sget-object p1, Lyav;->a:Lyav;

    .line 14
    .line 15
    invoke-virtual {p0, v0, p1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method
