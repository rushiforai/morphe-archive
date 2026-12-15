.class public final Lsw;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lactd;

.field public final b:Lpn;

.field public final c:Lactd;

.field public final d:Lacth;

.field public volatile e:Z

.field public final f:Lbfo;

.field private final g:Lacth;


# direct methods
.method public constructor <init>(Lactd;Lpn;Lbfo;Lactd;)V
    .locals 1

    .line 1
    const-string v0, "cameraStateAdapter"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lsw;->a:Lactd;

    .line 10
    .line 11
    iput-object p2, p0, Lsw;->b:Lpn;

    .line 12
    .line 13
    iput-object p3, p0, Lsw;->f:Lbfo;

    .line 14
    .line 15
    iput-object p4, p0, Lsw;->c:Lactd;

    .line 16
    .line 17
    new-instance p1, Lsu;

    .line 18
    .line 19
    const/4 p2, 0x1

    .line 20
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    new-instance p2, Lacto;

    .line 24
    .line 25
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 26
    .line 27
    .line 28
    iput-object p2, p0, Lsw;->d:Lacth;

    .line 29
    .line 30
    new-instance p1, Lsu;

    .line 31
    .line 32
    const/4 p2, 0x0

    .line 33
    invoke-direct {p1, p0, p2}, Lsu;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    new-instance p2, Lacto;

    .line 37
    .line 38
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 39
    .line 40
    .line 41
    iput-object p2, p0, Lsw;->g:Lacth;

    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p1, Lsv;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Lsv;

    .line 7
    .line 8
    iget v1, v0, Lsv;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lsv;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lsv;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Lsv;-><init>(Lsw;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Lsv;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lsv;->c:I

    .line 30
    .line 31
    const-string v3, "UseCaseCameraContext is closed"

    .line 32
    .line 33
    const/4 v4, 0x1

    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    if-ne v2, v4, :cond_1

    .line 37
    .line 38
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iget-boolean p1, p0, Lsw;->e:Z

    .line 54
    .line 55
    if-nez p1, :cond_4

    .line 56
    .line 57
    invoke-virtual {p0}, Lsw;->d()Lahd;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    iput v4, v0, Lsv;->c:I

    .line 62
    .line 63
    invoke-virtual {p1, v0}, Lahd;->b(Lacvx;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    if-eq p1, v1, :cond_3

    .line 68
    .line 69
    :goto_1
    move-object v1, p1

    .line 70
    check-cast v1, Lahe;

    .line 71
    .line 72
    iget-boolean p0, p0, Lsw;->e:Z

    .line 73
    .line 74
    if-eqz p0, :cond_3

    .line 75
    .line 76
    invoke-static {v1}, Laakf;->m(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    new-instance p0, Ljava/util/concurrent/CancellationException;

    .line 80
    .line 81
    invoke-direct {p0, v3}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    throw p0

    .line 85
    :cond_3
    return-object v1

    .line 86
    :cond_4
    new-instance p0, Ljava/util/concurrent/CancellationException;

    .line 87
    .line 88
    invoke-direct {p0, v3}, Ljava/util/concurrent/CancellationException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw p0
.end method

.method public final b()Ljava/util/Map;
    .locals 0

    .line 1
    iget-object p0, p0, Lsw;->g:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/util/Map;

    .line 8
    .line 9
    return-object p0
.end method

.method public final c(Ljava/util/Collection;)Ljava/util/Set;
    .locals 3

    .line 1
    const-string v0, "deferrableSurfaces"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 7
    .line 8
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Lard;

    .line 26
    .line 27
    invoke-virtual {p0}, Lsw;->b()Ljava/util/Map;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    check-cast v1, Labm;

    .line 36
    .line 37
    if-eqz v1, :cond_0

    .line 38
    .line 39
    iget v1, v1, Labm;->a:I

    .line 40
    .line 41
    new-instance v2, Labm;

    .line 42
    .line 43
    invoke-direct {v2, v1}, Labm;-><init>(I)V

    .line 44
    .line 45
    .line 46
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 47
    .line 48
    .line 49
    :cond_0
    goto :goto_0

    .line 50
    :cond_1
    return-object v0
.end method

.method public final d()Lahd;
    .locals 1

    .line 1
    iget-object p0, p0, Lsw;->d:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, "getValue(...)"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast p0, Lahd;

    .line 13
    .line 14
    return-object p0
.end method
