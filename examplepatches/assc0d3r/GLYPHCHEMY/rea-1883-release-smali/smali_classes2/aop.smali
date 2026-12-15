.class public final Laop;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lars;


# instance fields
.field public a:Laow;

.field private final b:Lars;


# direct methods
.method public constructor <init>(Lars;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Laop;->b:Lars;

    .line 5
    .line 6
    return-void
.end method

.method private final k(Lamm;)Lamm;
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    iget-object v1, p0, Laop;->a:Laow;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    sget-object v1, Latg;->a:Latg;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object v2, v1, Laow;->i:Ljava/util/List;

    .line 12
    .line 13
    new-instance v3, Landroid/util/Pair;

    .line 14
    .line 15
    iget-object v1, v1, Laow;->h:Ljava/lang/String;

    .line 16
    .line 17
    const/4 v4, 0x0

    .line 18
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-direct {v3, v1, v2}, Landroid/util/Pair;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    sget-object v1, Latg;->a:Latg;

    .line 26
    .line 27
    new-instance v1, Landroid/util/ArrayMap;

    .line 28
    .line 29
    invoke-direct {v1}, Landroid/util/ArrayMap;-><init>()V

    .line 30
    .line 31
    .line 32
    iget-object v2, v3, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v2, Ljava/lang/String;

    .line 35
    .line 36
    iget-object v3, v3, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 37
    .line 38
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    new-instance v2, Latg;

    .line 42
    .line 43
    invoke-direct {v2, v1}, Latg;-><init>(Ljava/util/Map;)V

    .line 44
    .line 45
    .line 46
    move-object v1, v2

    .line 47
    :goto_0
    iput-object v0, p0, Laop;->a:Laow;

    .line 48
    .line 49
    new-instance p0, Lang;

    .line 50
    .line 51
    new-instance v2, Landroid/util/Size;

    .line 52
    .line 53
    invoke-interface {p1}, Lamm;->c()I

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    invoke-interface {p1}, Lamm;->b()I

    .line 58
    .line 59
    .line 60
    move-result v4

    .line 61
    invoke-direct {v2, v3, v4}, Landroid/util/Size;-><init>(II)V

    .line 62
    .line 63
    .line 64
    new-instance v3, Lavg;

    .line 65
    .line 66
    new-instance v4, Laxy;

    .line 67
    .line 68
    invoke-interface {p1}, Lamm;->e()Lamg;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    invoke-interface {v5}, Lamg;->c()J

    .line 73
    .line 74
    .line 75
    move-result-wide v5

    .line 76
    invoke-direct {v4, v0, v1, v5, v6}, Laxy;-><init>(Lapp;Latg;J)V

    .line 77
    .line 78
    .line 79
    invoke-direct {v3, v4}, Lavg;-><init>(Lapp;)V

    .line 80
    .line 81
    .line 82
    invoke-direct {p0, p1, v2, v3}, Lang;-><init>(Lamm;Landroid/util/Size;Lamg;)V

    .line 83
    .line 84
    .line 85
    move-object v0, p0

    .line 86
    :cond_1
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {p0}, Lars;->a()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {p0}, Lars;->b()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget-object p0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {p0}, Lars;->c()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final d()I
    .locals 0

    .line 1
    iget-object p0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {p0}, Lars;->d()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final e()Landroid/view/Surface;
    .locals 0

    .line 1
    iget-object p0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {p0}, Lars;->e()Landroid/view/Surface;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final f()Lamm;
    .locals 1

    .line 1
    iget-object v0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {v0}, Lars;->f()Lamm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-direct {p0, v0}, Laop;->k(Lamm;)Lamm;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final g()Lamm;
    .locals 1

    .line 1
    iget-object v0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {v0}, Lars;->g()Lamm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-direct {p0, v0}, Laop;->k(Lamm;)Lamm;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final h()V
    .locals 0

    .line 1
    iget-object p0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {p0}, Lars;->h()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final i()V
    .locals 0

    .line 1
    iget-object p0, p0, Laop;->b:Lars;

    .line 2
    .line 3
    invoke-interface {p0}, Lars;->i()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final j(Larr;Ljava/util/concurrent/Executor;)V
    .locals 2

    .line 1
    new-instance v0, Land;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p0, p1, v1}, Land;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Laop;->b:Lars;

    .line 8
    .line 9
    invoke-interface {p0, v0, p2}, Lars;->j(Larr;Ljava/util/concurrent/Executor;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
