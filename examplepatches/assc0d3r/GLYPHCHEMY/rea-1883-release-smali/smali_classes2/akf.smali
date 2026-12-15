.class final Lakf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lamm;


# instance fields
.field private final a:Lakc;

.field private final b:[Lake;

.field private final c:Lamg;


# direct methods
.method public constructor <init>(Landroid/media/Image;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lajr;

    .line 5
    .line 6
    invoke-direct {v0, p1}, Lajr;-><init>(Landroid/media/Image;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lakf;->a:Lakc;

    .line 10
    .line 11
    move-object p1, v0

    .line 12
    check-cast p1, Lajr;

    .line 13
    .line 14
    invoke-virtual {v0}, Lajr;->b()Ljava/util/List;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    new-array v0, v0, [Lake;

    .line 23
    .line 24
    iput-object v0, p0, Lakf;->b:[Lake;

    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-ge v0, v1, :cond_0

    .line 32
    .line 33
    iget-object v1, p0, Lakf;->b:[Lake;

    .line 34
    .line 35
    new-instance v2, Lake;

    .line 36
    .line 37
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    check-cast v3, Lajy;

    .line 42
    .line 43
    invoke-direct {v2, v3}, Lake;-><init>(Lajy;)V

    .line 44
    .line 45
    .line 46
    aput-object v2, v1, v0

    .line 47
    .line 48
    add-int/lit8 v0, v0, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    sget-object v1, Latg;->a:Latg;

    .line 52
    .line 53
    iget-object p1, p0, Lakf;->a:Lakc;

    .line 54
    .line 55
    invoke-interface {p1}, Lakc;->a()J

    .line 56
    .line 57
    .line 58
    move-result-wide v2

    .line 59
    new-instance v5, Landroid/graphics/Matrix;

    .line 60
    .line 61
    invoke-direct {v5}, Landroid/graphics/Matrix;-><init>()V

    .line 62
    .line 63
    .line 64
    new-instance v0, Lamo;

    .line 65
    .line 66
    const/4 v4, 0x0

    .line 67
    const/4 v6, 0x0

    .line 68
    invoke-direct/range {v0 .. v6}, Lamo;-><init>(Latg;JILandroid/graphics/Matrix;I)V

    .line 69
    .line 70
    .line 71
    iput-object v0, p0, Lakf;->c:Lamg;

    .line 72
    .line 73
    return-void
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->a:Lakc;

    .line 2
    .line 3
    check-cast p0, Lajr;

    .line 4
    .line 5
    iget p0, p0, Lajr;->a:I

    .line 6
    .line 7
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->a:Lakc;

    .line 2
    .line 3
    check-cast p0, Lajr;

    .line 4
    .line 5
    iget p0, p0, Lajr;->c:I

    .line 6
    .line 7
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->a:Lakc;

    .line 2
    .line 3
    check-cast p0, Lajr;

    .line 4
    .line 5
    iget p0, p0, Lajr;->b:I

    .line 6
    .line 7
    return p0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->a:Lakc;

    .line 2
    .line 3
    invoke-interface {p0}, Lakc;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d()Landroid/media/Image;
    .locals 1

    .line 1
    iget-object p0, p0, Lakf;->a:Lakc;

    .line 2
    .line 3
    const-class v0, Landroid/media/Image;

    .line 4
    .line 5
    invoke-interface {p0, v0}, Lakc;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Landroid/media/Image;

    .line 10
    .line 11
    return-object p0
.end method

.method public final e()Lamg;
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->c:Lamg;

    .line 2
    .line 3
    return-object p0
.end method

.method public final f()Ljava/util/List;
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->a:Lakc;

    .line 2
    .line 3
    check-cast p0, Lajr;

    .line 4
    .line 5
    invoke-virtual {p0}, Lajr;->b()Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final g(Landroid/graphics/Rect;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final h()[Laml;
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->b:[Lake;

    .line 2
    .line 3
    return-object p0
.end method

.method public final k(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lakf;->a:Lakc;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lakc;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
