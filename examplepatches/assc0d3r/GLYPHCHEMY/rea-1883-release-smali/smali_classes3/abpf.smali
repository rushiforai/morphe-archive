.class public final Labpf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Labny;


# instance fields
.field public final b:Labpj;

.field public final c:Ljava/util/List;

.field public final d:Z

.field public final e:D

.field public final f:Labny;

.field public final g:Labpm;

.field public final h:Labpm;

.field public final i:Labpm;

.field public final j:Labpm;

.field public final k:Labpm;

.field public final l:Labpm;

.field public final m:I

.field public final n:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Labny;->a:Labny;

    .line 2
    .line 3
    sput-object v0, Labpf;->a:Labny;

    .line 4
    .line 5
    return-void
.end method

.method public constructor <init>(Labpj;Z)V
    .locals 11

    .line 1
    sget-object v4, Labpf;->a:Labny;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {v4}, Labpa;->k(Labny;)Lzzv;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    check-cast v2, Labpj;

    .line 17
    .line 18
    const/4 v3, 0x3

    .line 19
    invoke-virtual {p1, v3, v2, p2}, Lzzv;->Q(ILabpj;Z)Labpm;

    .line 20
    .line 21
    .line 22
    move-result-object v5

    .line 23
    invoke-static {v4}, Labpa;->k(Labny;)Lzzv;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Labpj;

    .line 32
    .line 33
    invoke-virtual {p1, v3, v2}, Lzzv;->R(ILabpj;)Labpm;

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    invoke-static {v4}, Labpa;->k(Labny;)Lzzv;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Labpj;

    .line 46
    .line 47
    invoke-virtual {p1, v3, v2}, Lzzv;->S(ILabpj;)Labpm;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    invoke-static {v4}, Labpa;->k(Labny;)Lzzv;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    check-cast v2, Labpj;

    .line 60
    .line 61
    invoke-virtual {p1, v3, v2}, Lzzv;->O(ILabpj;)Labpm;

    .line 62
    .line 63
    .line 64
    move-result-object v8

    .line 65
    invoke-static {v4}, Labpa;->k(Labny;)Lzzv;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    check-cast v2, Labpj;

    .line 74
    .line 75
    invoke-virtual {p1, v3, v2}, Lzzv;->P(ILabpj;)Labpm;

    .line 76
    .line 77
    .line 78
    move-result-object v9

    .line 79
    invoke-static {v4}, Labpa;->k(Labny;)Lzzv;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    check-cast v0, Labpj;

    .line 88
    .line 89
    invoke-virtual {p1, v3, v0}, Lzzv;->N(ILabpj;)Lj$/util/Optional;

    .line 90
    .line 91
    .line 92
    move-result-object v10

    .line 93
    const/4 v2, 0x3

    .line 94
    move-object v0, p0

    .line 95
    move v3, p2

    .line 96
    invoke-direct/range {v0 .. v10}, Labpf;-><init>(Ljava/util/List;IZLabny;Labpm;Labpm;Labpm;Labpm;Labpm;Lj$/util/Optional;)V

    .line 97
    .line 98
    .line 99
    return-void
.end method

.method public constructor <init>(Ljava/util/List;IZLabny;Labpm;Labpm;Labpm;Labpm;Labpm;Lj$/util/Optional;)V
    .locals 1

    .line 100
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    if-eqz p1, :cond_1

    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-nez v0, :cond_1

    const/4 v0, 0x0

    .line 101
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Labpj;

    iput-object v0, p0, Labpf;->b:Labpj;

    iget v0, v0, Labpj;->d:I

    iput p2, p0, Labpf;->m:I

    iput-boolean p3, p0, Labpf;->d:Z

    const-wide/16 p2, 0x0

    iput-wide p2, p0, Labpf;->e:D

    const/4 p2, 0x1

    iput p2, p0, Labpf;->n:I

    sget-object p2, Labny;->c:Labny;

    if-ne p4, p2, :cond_0

    sget-object p4, Labny;->b:Labny;

    :cond_0
    iput-object p4, p0, Labpf;->f:Labny;

    iput-object p1, p0, Labpf;->c:Ljava/util/List;

    iput-object p5, p0, Labpf;->g:Labpm;

    iput-object p6, p0, Labpf;->h:Labpm;

    iput-object p7, p0, Labpf;->i:Labpm;

    iput-object p8, p0, Labpf;->j:Labpm;

    iput-object p9, p0, Labpf;->k:Labpm;

    const-wide/high16 p1, 0x4039000000000000L    # 25.0

    const-wide/high16 p3, 0x4055000000000000L    # 84.0

    .line 102
    invoke-static {p1, p2, p3, p4}, Labpm;->c(DD)Labpm;

    move-result-object p1

    invoke-virtual {p10, p1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Labpm;

    iput-object p1, p0, Labpf;->l:Labpm;

    return-void

    .line 103
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    const-string p1, "sourceColorHctList cannot be empty"

    .line 104
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw p0
.end method

.method public static B(Labpf;)Labpf;
    .locals 11

    .line 1
    new-instance v0, Labpf;

    .line 2
    .line 3
    iget-object v1, p0, Labpf;->c:Ljava/util/List;

    .line 4
    .line 5
    iget v2, p0, Labpf;->m:I

    .line 6
    .line 7
    iget v3, p0, Labpf;->n:I

    .line 8
    .line 9
    iget-object v4, p0, Labpf;->f:Labny;

    .line 10
    .line 11
    iget-object v5, p0, Labpf;->g:Labpm;

    .line 12
    .line 13
    iget-object v6, p0, Labpf;->h:Labpm;

    .line 14
    .line 15
    iget-object v7, p0, Labpf;->i:Labpm;

    .line 16
    .line 17
    iget-object v8, p0, Labpf;->j:Labpm;

    .line 18
    .line 19
    iget-object v9, p0, Labpf;->k:Labpm;

    .line 20
    .line 21
    iget-object p0, p0, Labpf;->l:Labpm;

    .line 22
    .line 23
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 24
    .line 25
    .line 26
    move-result-object v10

    .line 27
    const/4 v3, 0x0

    .line 28
    invoke-direct/range {v0 .. v10}, Labpf;-><init>(Ljava/util/List;IZLabny;Labpm;Labpm;Labpm;Labpm;Labpm;Lj$/util/Optional;)V

    .line 29
    .line 30
    .line 31
    return-object v0
.end method

.method public static a(Labpj;[D[D)D
    .locals 6

    .line 1
    array-length v0, p1

    .line 2
    add-int/lit8 v0, v0, -0x1

    .line 3
    .line 4
    array-length v1, p2

    .line 5
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    iget-wide v1, p0, Labpj;->a:D

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    :goto_0
    if-ge p0, v0, :cond_1

    .line 13
    .line 14
    add-int/lit8 v3, p0, 0x1

    .line 15
    .line 16
    aget-wide v4, p1, p0

    .line 17
    .line 18
    cmpl-double v4, v1, v4

    .line 19
    .line 20
    if-ltz v4, :cond_0

    .line 21
    .line 22
    aget-wide v4, p1, v3

    .line 23
    .line 24
    cmpg-double v4, v1, v4

    .line 25
    .line 26
    if-gez v4, :cond_0

    .line 27
    .line 28
    aget-wide p0, p2, p0

    .line 29
    .line 30
    invoke-static {p0, p1}, Lzzz;->c(D)D

    .line 31
    .line 32
    .line 33
    move-result-wide v1

    .line 34
    goto :goto_1

    .line 35
    :cond_0
    move p0, v3

    .line 36
    goto :goto_0

    .line 37
    :cond_1
    :goto_1
    return-wide v1
.end method

.method public static b(Labpj;[D[D)D
    .locals 2

    .line 1
    array-length v0, p1

    .line 2
    add-int/lit8 v0, v0, -0x1

    .line 3
    .line 4
    array-length v1, p2

    .line 5
    invoke-static {p0, p1, p2}, Labpf;->a(Labpj;[D[D)D

    .line 6
    .line 7
    .line 8
    move-result-wide p1

    .line 9
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-gtz v0, :cond_0

    .line 14
    .line 15
    const-wide/16 p1, 0x0

    .line 16
    .line 17
    :cond_0
    iget-wide v0, p0, Labpj;->a:D

    .line 18
    .line 19
    add-double/2addr v0, p1

    .line 20
    invoke-static {v0, v1}, Lzzz;->c(D)D

    .line 21
    .line 22
    .line 23
    move-result-wide p0

    .line 24
    return-wide p0
.end method


# virtual methods
.method public final A()I
    .locals 4

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->f()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "text_primary_inverse"

    .line 12
    .line 13
    iput-object v1, v0, Labpd;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    new-instance v2, Labpd;

    .line 20
    .line 21
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v1, v2, Labpd;->a:Ljava/lang/String;

    .line 25
    .line 26
    new-instance v1, Labof;

    .line 27
    .line 28
    const/16 v3, 0xf

    .line 29
    .line 30
    invoke-direct {v1, v3}, Labof;-><init>(I)V

    .line 31
    .line 32
    .line 33
    iput-object v1, v2, Labpd;->b:Ljava/util/function/Function;

    .line 34
    .line 35
    new-instance v1, Labof;

    .line 36
    .line 37
    const/16 v3, 0x10

    .line 38
    .line 39
    invoke-direct {v1, v3}, Labof;-><init>(I)V

    .line 40
    .line 41
    .line 42
    iput-object v1, v2, Labpd;->c:Ljava/util/function/Function;

    .line 43
    .line 44
    invoke-virtual {v2}, Labpd;->b()Labpe;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    invoke-virtual {v1}, Labpe;->d()Labpd;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    sget-object v2, Labny;->b:Labny;

    .line 53
    .line 54
    invoke-virtual {v1, v2, v0}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    return p0
.end method

.method public final c()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->b()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final d()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->c()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final e()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->d()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final f()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->f()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final g()I
    .locals 8

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    new-instance v1, Labpd;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "inverse_primary"

    .line 9
    .line 10
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 11
    .line 12
    new-instance v3, Laboo;

    .line 13
    .line 14
    const/16 v4, 0x13

    .line 15
    .line 16
    invoke-direct {v3, v4}, Laboo;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iput-object v3, v1, Labpd;->b:Ljava/util/function/Function;

    .line 20
    .line 21
    new-instance v3, Laboo;

    .line 22
    .line 23
    const/16 v5, 0x14

    .line 24
    .line 25
    invoke-direct {v3, v5}, Laboo;-><init>(I)V

    .line 26
    .line 27
    .line 28
    iput-object v3, v1, Labpd;->c:Ljava/util/function/Function;

    .line 29
    .line 30
    new-instance v3, Labon;

    .line 31
    .line 32
    move-object v6, v0

    .line 33
    check-cast v6, Laboq;

    .line 34
    .line 35
    const/16 v7, 0xa

    .line 36
    .line 37
    invoke-direct {v3, v6, v7}, Labon;-><init>(Laboq;I)V

    .line 38
    .line 39
    .line 40
    iput-object v3, v1, Labpd;->f:Ljava/util/function/Function;

    .line 41
    .line 42
    new-instance v3, Labop;

    .line 43
    .line 44
    const/4 v6, 0x1

    .line 45
    invoke-direct {v3, v6}, Labop;-><init>(I)V

    .line 46
    .line 47
    .line 48
    iput-object v3, v1, Labpd;->h:Ljava/util/function/Function;

    .line 49
    .line 50
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    new-instance v3, Labpd;

    .line 55
    .line 56
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 60
    .line 61
    new-instance v2, Labod;

    .line 62
    .line 63
    const/16 v6, 0x12

    .line 64
    .line 65
    invoke-direct {v2, v6}, Labod;-><init>(I)V

    .line 66
    .line 67
    .line 68
    iput-object v2, v3, Labpd;->b:Ljava/util/function/Function;

    .line 69
    .line 70
    new-instance v2, Labod;

    .line 71
    .line 72
    invoke-direct {v2, v4}, Labod;-><init>(I)V

    .line 73
    .line 74
    .line 75
    iput-object v2, v3, Labpd;->c:Ljava/util/function/Function;

    .line 76
    .line 77
    new-instance v2, Laboa;

    .line 78
    .line 79
    const/16 v4, 0x11

    .line 80
    .line 81
    invoke-direct {v2, v0, v4}, Laboa;-><init>(Lzzv;I)V

    .line 82
    .line 83
    .line 84
    iput-object v2, v3, Labpd;->f:Ljava/util/function/Function;

    .line 85
    .line 86
    new-instance v0, Labod;

    .line 87
    .line 88
    invoke-direct {v0, v5}, Labod;-><init>(I)V

    .line 89
    .line 90
    .line 91
    iput-object v0, v3, Labpd;->h:Ljava/util/function/Function;

    .line 92
    .line 93
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    sget-object v2, Labny;->b:Labny;

    .line 102
    .line 103
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 104
    .line 105
    .line 106
    move-result-object v0

    .line 107
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 112
    .line 113
    .line 114
    move-result p0

    .line 115
    return p0
.end method

.method public final h()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->g()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final i()I
    .locals 6

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->h()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1}, Labpe;->d()Labpd;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    const-string v2, "on_background"

    .line 12
    .line 13
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 14
    .line 15
    new-instance v3, Labok;

    .line 16
    .line 17
    move-object v4, v0

    .line 18
    check-cast v4, Laboq;

    .line 19
    .line 20
    const/16 v5, 0xf

    .line 21
    .line 22
    invoke-direct {v3, v4, v5}, Labok;-><init>(Laboq;I)V

    .line 23
    .line 24
    .line 25
    iput-object v3, v1, Labpd;->c:Ljava/util/function/Function;

    .line 26
    .line 27
    new-instance v3, Labpd;

    .line 28
    .line 29
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 30
    .line 31
    .line 32
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 33
    .line 34
    new-instance v2, Labof;

    .line 35
    .line 36
    const/4 v4, 0x5

    .line 37
    invoke-direct {v2, v4}, Labof;-><init>(I)V

    .line 38
    .line 39
    .line 40
    iput-object v2, v3, Labpd;->b:Ljava/util/function/Function;

    .line 41
    .line 42
    new-instance v2, Labof;

    .line 43
    .line 44
    const/4 v4, 0x6

    .line 45
    invoke-direct {v2, v4}, Labof;-><init>(I)V

    .line 46
    .line 47
    .line 48
    iput-object v2, v3, Labpd;->c:Ljava/util/function/Function;

    .line 49
    .line 50
    new-instance v2, Laboa;

    .line 51
    .line 52
    const/16 v4, 0x13

    .line 53
    .line 54
    invoke-direct {v2, v0, v4}, Laboa;-><init>(Lzzv;I)V

    .line 55
    .line 56
    .line 57
    iput-object v2, v3, Labpd;->f:Ljava/util/function/Function;

    .line 58
    .line 59
    new-instance v0, Labof;

    .line 60
    .line 61
    const/4 v2, 0x7

    .line 62
    invoke-direct {v0, v2}, Labof;-><init>(I)V

    .line 63
    .line 64
    .line 65
    iput-object v0, v3, Labpd;->h:Ljava/util/function/Function;

    .line 66
    .line 67
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    sget-object v2, Labny;->b:Labny;

    .line 76
    .line 77
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    return p0
.end method

.method public final j()I
    .locals 8

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    new-instance v1, Labpd;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "on_error"

    .line 9
    .line 10
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 11
    .line 12
    new-instance v3, Labot;

    .line 13
    .line 14
    const/4 v4, 0x5

    .line 15
    invoke-direct {v3, v4}, Labot;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v3, v1, Labpd;->b:Ljava/util/function/Function;

    .line 19
    .line 20
    new-instance v3, Labos;

    .line 21
    .line 22
    move-object v4, v0

    .line 23
    check-cast v4, Laboz;

    .line 24
    .line 25
    const/16 v5, 0xb

    .line 26
    .line 27
    invoke-direct {v3, v4, v5}, Labos;-><init>(Laboz;I)V

    .line 28
    .line 29
    .line 30
    iput-object v3, v1, Labpd;->f:Ljava/util/function/Function;

    .line 31
    .line 32
    new-instance v3, Labot;

    .line 33
    .line 34
    const/4 v4, 0x6

    .line 35
    invoke-direct {v3, v4}, Labot;-><init>(I)V

    .line 36
    .line 37
    .line 38
    iput-object v3, v1, Labpd;->h:Ljava/util/function/Function;

    .line 39
    .line 40
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    new-instance v3, Labpd;

    .line 45
    .line 46
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 50
    .line 51
    new-instance v4, Labol;

    .line 52
    .line 53
    const/16 v6, 0xa

    .line 54
    .line 55
    invoke-direct {v4, v6}, Labol;-><init>(I)V

    .line 56
    .line 57
    .line 58
    iput-object v4, v3, Labpd;->b:Ljava/util/function/Function;

    .line 59
    .line 60
    new-instance v4, Labok;

    .line 61
    .line 62
    move-object v6, v0

    .line 63
    check-cast v6, Laboq;

    .line 64
    .line 65
    const/4 v7, 0x7

    .line 66
    invoke-direct {v4, v6, v7}, Labok;-><init>(Laboq;I)V

    .line 67
    .line 68
    .line 69
    iput-object v4, v3, Labpd;->f:Ljava/util/function/Function;

    .line 70
    .line 71
    new-instance v4, Labol;

    .line 72
    .line 73
    invoke-direct {v4, v5}, Labol;-><init>(I)V

    .line 74
    .line 75
    .line 76
    iput-object v4, v3, Labpd;->h:Ljava/util/function/Function;

    .line 77
    .line 78
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    new-instance v4, Labpd;

    .line 83
    .line 84
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 85
    .line 86
    .line 87
    iput-object v2, v4, Labpd;->a:Ljava/lang/String;

    .line 88
    .line 89
    new-instance v2, Laboc;

    .line 90
    .line 91
    const/4 v5, 0x0

    .line 92
    invoke-direct {v2, v5}, Laboc;-><init>(I)V

    .line 93
    .line 94
    .line 95
    iput-object v2, v4, Labpd;->b:Ljava/util/function/Function;

    .line 96
    .line 97
    new-instance v2, Laboc;

    .line 98
    .line 99
    const/4 v5, 0x2

    .line 100
    invoke-direct {v2, v5}, Laboc;-><init>(I)V

    .line 101
    .line 102
    .line 103
    iput-object v2, v4, Labpd;->c:Ljava/util/function/Function;

    .line 104
    .line 105
    new-instance v2, Laboa;

    .line 106
    .line 107
    invoke-direct {v2, v0, v7}, Laboa;-><init>(Lzzv;I)V

    .line 108
    .line 109
    .line 110
    iput-object v2, v4, Labpd;->f:Ljava/util/function/Function;

    .line 111
    .line 112
    new-instance v0, Laboc;

    .line 113
    .line 114
    const/4 v2, 0x4

    .line 115
    invoke-direct {v0, v2}, Laboc;-><init>(I)V

    .line 116
    .line 117
    .line 118
    iput-object v0, v4, Labpd;->h:Ljava/util/function/Function;

    .line 119
    .line 120
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    sget-object v2, Labny;->b:Labny;

    .line 129
    .line 130
    invoke-virtual {v0, v2, v3}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    sget-object v2, Labny;->c:Labny;

    .line 143
    .line 144
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 153
    .line 154
    .line 155
    move-result p0

    .line 156
    return p0
.end method

.method public final k()I
    .locals 8

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    new-instance v1, Labpd;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "on_primary"

    .line 9
    .line 10
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 11
    .line 12
    new-instance v3, Labor;

    .line 13
    .line 14
    const/16 v4, 0x9

    .line 15
    .line 16
    invoke-direct {v3, v4}, Labor;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iput-object v3, v1, Labpd;->b:Ljava/util/function/Function;

    .line 20
    .line 21
    new-instance v3, Labos;

    .line 22
    .line 23
    move-object v4, v0

    .line 24
    check-cast v4, Laboz;

    .line 25
    .line 26
    const/4 v5, 0x2

    .line 27
    invoke-direct {v3, v4, v5}, Labos;-><init>(Laboz;I)V

    .line 28
    .line 29
    .line 30
    iput-object v3, v1, Labpd;->f:Ljava/util/function/Function;

    .line 31
    .line 32
    new-instance v3, Labor;

    .line 33
    .line 34
    const/16 v4, 0xa

    .line 35
    .line 36
    invoke-direct {v3, v4}, Labor;-><init>(I)V

    .line 37
    .line 38
    .line 39
    iput-object v3, v1, Labpd;->h:Ljava/util/function/Function;

    .line 40
    .line 41
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    new-instance v3, Labpd;

    .line 46
    .line 47
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 48
    .line 49
    .line 50
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 51
    .line 52
    new-instance v4, Labom;

    .line 53
    .line 54
    const/16 v6, 0x10

    .line 55
    .line 56
    invoke-direct {v4, v6}, Labom;-><init>(I)V

    .line 57
    .line 58
    .line 59
    iput-object v4, v3, Labpd;->b:Ljava/util/function/Function;

    .line 60
    .line 61
    new-instance v4, Labok;

    .line 62
    .line 63
    move-object v6, v0

    .line 64
    check-cast v6, Laboq;

    .line 65
    .line 66
    const/16 v7, 0x13

    .line 67
    .line 68
    invoke-direct {v4, v6, v7}, Labok;-><init>(Laboq;I)V

    .line 69
    .line 70
    .line 71
    iput-object v4, v3, Labpd;->f:Ljava/util/function/Function;

    .line 72
    .line 73
    new-instance v4, Labom;

    .line 74
    .line 75
    const/16 v6, 0x11

    .line 76
    .line 77
    invoke-direct {v4, v6}, Labom;-><init>(I)V

    .line 78
    .line 79
    .line 80
    iput-object v4, v3, Labpd;->h:Ljava/util/function/Function;

    .line 81
    .line 82
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    new-instance v4, Labpd;

    .line 87
    .line 88
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 89
    .line 90
    .line 91
    iput-object v2, v4, Labpd;->a:Ljava/lang/String;

    .line 92
    .line 93
    new-instance v2, Labog;

    .line 94
    .line 95
    const/4 v6, 0x0

    .line 96
    invoke-direct {v2, v6}, Labog;-><init>(I)V

    .line 97
    .line 98
    .line 99
    iput-object v2, v4, Labpd;->b:Ljava/util/function/Function;

    .line 100
    .line 101
    new-instance v2, Labog;

    .line 102
    .line 103
    invoke-direct {v2, v5}, Labog;-><init>(I)V

    .line 104
    .line 105
    .line 106
    iput-object v2, v4, Labpd;->c:Ljava/util/function/Function;

    .line 107
    .line 108
    new-instance v2, Laboh;

    .line 109
    .line 110
    invoke-direct {v2, v0, v6}, Laboh;-><init>(Lzzv;I)V

    .line 111
    .line 112
    .line 113
    iput-object v2, v4, Labpd;->f:Ljava/util/function/Function;

    .line 114
    .line 115
    new-instance v0, Labog;

    .line 116
    .line 117
    const/4 v2, 0x3

    .line 118
    invoke-direct {v0, v2}, Labog;-><init>(I)V

    .line 119
    .line 120
    .line 121
    iput-object v0, v4, Labpd;->h:Ljava/util/function/Function;

    .line 122
    .line 123
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    sget-object v2, Labny;->b:Labny;

    .line 132
    .line 133
    invoke-virtual {v0, v2, v3}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    sget-object v2, Labny;->c:Labny;

    .line 146
    .line 147
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 156
    .line 157
    .line 158
    move-result p0

    .line 159
    return p0
.end method

.method public final l()I
    .locals 8

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    new-instance v1, Labpd;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "on_secondary"

    .line 9
    .line 10
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 11
    .line 12
    new-instance v3, Labox;

    .line 13
    .line 14
    const/4 v4, 0x5

    .line 15
    invoke-direct {v3, v4}, Labox;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v3, v1, Labpd;->b:Ljava/util/function/Function;

    .line 19
    .line 20
    new-instance v3, Labov;

    .line 21
    .line 22
    move-object v4, v0

    .line 23
    check-cast v4, Laboz;

    .line 24
    .line 25
    const/16 v5, 0x13

    .line 26
    .line 27
    invoke-direct {v3, v4, v5}, Labov;-><init>(Laboz;I)V

    .line 28
    .line 29
    .line 30
    iput-object v3, v1, Labpd;->f:Ljava/util/function/Function;

    .line 31
    .line 32
    new-instance v3, Labox;

    .line 33
    .line 34
    const/4 v4, 0x6

    .line 35
    invoke-direct {v3, v4}, Labox;-><init>(I)V

    .line 36
    .line 37
    .line 38
    iput-object v3, v1, Labpd;->h:Ljava/util/function/Function;

    .line 39
    .line 40
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    new-instance v3, Labpd;

    .line 45
    .line 46
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 50
    .line 51
    new-instance v4, Laboo;

    .line 52
    .line 53
    const/4 v5, 0x1

    .line 54
    invoke-direct {v4, v5}, Laboo;-><init>(I)V

    .line 55
    .line 56
    .line 57
    iput-object v4, v3, Labpd;->b:Ljava/util/function/Function;

    .line 58
    .line 59
    new-instance v4, Labon;

    .line 60
    .line 61
    move-object v6, v0

    .line 62
    check-cast v6, Laboq;

    .line 63
    .line 64
    const/4 v7, 0x0

    .line 65
    invoke-direct {v4, v6, v7}, Labon;-><init>(Laboq;I)V

    .line 66
    .line 67
    .line 68
    iput-object v4, v3, Labpd;->f:Ljava/util/function/Function;

    .line 69
    .line 70
    new-instance v4, Laboo;

    .line 71
    .line 72
    const/4 v6, 0x2

    .line 73
    invoke-direct {v4, v6}, Laboo;-><init>(I)V

    .line 74
    .line 75
    .line 76
    iput-object v4, v3, Labpd;->h:Ljava/util/function/Function;

    .line 77
    .line 78
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    new-instance v4, Labpd;

    .line 83
    .line 84
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 85
    .line 86
    .line 87
    iput-object v2, v4, Labpd;->a:Ljava/lang/String;

    .line 88
    .line 89
    new-instance v2, Labof;

    .line 90
    .line 91
    const/16 v6, 0xc

    .line 92
    .line 93
    invoke-direct {v2, v6}, Labof;-><init>(I)V

    .line 94
    .line 95
    .line 96
    iput-object v2, v4, Labpd;->b:Ljava/util/function/Function;

    .line 97
    .line 98
    new-instance v2, Labof;

    .line 99
    .line 100
    const/16 v6, 0xd

    .line 101
    .line 102
    invoke-direct {v2, v6}, Labof;-><init>(I)V

    .line 103
    .line 104
    .line 105
    iput-object v2, v4, Labpd;->c:Ljava/util/function/Function;

    .line 106
    .line 107
    new-instance v2, Laboh;

    .line 108
    .line 109
    invoke-direct {v2, v0, v5}, Laboh;-><init>(Lzzv;I)V

    .line 110
    .line 111
    .line 112
    iput-object v2, v4, Labpd;->f:Ljava/util/function/Function;

    .line 113
    .line 114
    new-instance v0, Labof;

    .line 115
    .line 116
    const/16 v2, 0xe

    .line 117
    .line 118
    invoke-direct {v0, v2}, Labof;-><init>(I)V

    .line 119
    .line 120
    .line 121
    iput-object v0, v4, Labpd;->h:Ljava/util/function/Function;

    .line 122
    .line 123
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    sget-object v2, Labny;->b:Labny;

    .line 132
    .line 133
    invoke-virtual {v0, v2, v3}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    sget-object v2, Labny;->c:Labny;

    .line 146
    .line 147
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 156
    .line 157
    .line 158
    move-result p0

    .line 159
    return p0
.end method

.method public final m()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->h()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final n()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->i()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final o()I
    .locals 8

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    new-instance v1, Labpd;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "on_tertiary"

    .line 9
    .line 10
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 11
    .line 12
    new-instance v3, Labox;

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    invoke-direct {v3, v4}, Labox;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v3, v1, Labpd;->b:Ljava/util/function/Function;

    .line 19
    .line 20
    new-instance v3, Labov;

    .line 21
    .line 22
    move-object v5, v0

    .line 23
    check-cast v5, Laboz;

    .line 24
    .line 25
    const/16 v6, 0x11

    .line 26
    .line 27
    invoke-direct {v3, v5, v6}, Labov;-><init>(Laboz;I)V

    .line 28
    .line 29
    .line 30
    iput-object v3, v1, Labpd;->f:Ljava/util/function/Function;

    .line 31
    .line 32
    new-instance v3, Labox;

    .line 33
    .line 34
    const/4 v5, 0x2

    .line 35
    invoke-direct {v3, v5}, Labox;-><init>(I)V

    .line 36
    .line 37
    .line 38
    iput-object v3, v1, Labpd;->h:Ljava/util/function/Function;

    .line 39
    .line 40
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    new-instance v3, Labpd;

    .line 45
    .line 46
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 50
    .line 51
    new-instance v5, Laboo;

    .line 52
    .line 53
    const/16 v6, 0x9

    .line 54
    .line 55
    invoke-direct {v5, v6}, Laboo;-><init>(I)V

    .line 56
    .line 57
    .line 58
    iput-object v5, v3, Labpd;->b:Ljava/util/function/Function;

    .line 59
    .line 60
    new-instance v5, Labon;

    .line 61
    .line 62
    move-object v6, v0

    .line 63
    check-cast v6, Laboq;

    .line 64
    .line 65
    const/4 v7, 0x7

    .line 66
    invoke-direct {v5, v6, v7}, Labon;-><init>(Laboq;I)V

    .line 67
    .line 68
    .line 69
    iput-object v5, v3, Labpd;->f:Ljava/util/function/Function;

    .line 70
    .line 71
    new-instance v5, Laboo;

    .line 72
    .line 73
    const/16 v6, 0xa

    .line 74
    .line 75
    invoke-direct {v5, v6}, Laboo;-><init>(I)V

    .line 76
    .line 77
    .line 78
    iput-object v5, v3, Labpd;->h:Ljava/util/function/Function;

    .line 79
    .line 80
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    new-instance v5, Labpd;

    .line 85
    .line 86
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 87
    .line 88
    .line 89
    iput-object v2, v5, Labpd;->a:Ljava/lang/String;

    .line 90
    .line 91
    new-instance v2, Labog;

    .line 92
    .line 93
    const/16 v6, 0x12

    .line 94
    .line 95
    invoke-direct {v2, v6}, Labog;-><init>(I)V

    .line 96
    .line 97
    .line 98
    iput-object v2, v5, Labpd;->b:Ljava/util/function/Function;

    .line 99
    .line 100
    new-instance v2, Labog;

    .line 101
    .line 102
    const/16 v6, 0x14

    .line 103
    .line 104
    invoke-direct {v2, v6}, Labog;-><init>(I)V

    .line 105
    .line 106
    .line 107
    iput-object v2, v5, Labpd;->c:Ljava/util/function/Function;

    .line 108
    .line 109
    new-instance v2, Laboh;

    .line 110
    .line 111
    const/16 v6, 0x8

    .line 112
    .line 113
    invoke-direct {v2, v0, v6}, Laboh;-><init>(Lzzv;I)V

    .line 114
    .line 115
    .line 116
    iput-object v2, v5, Labpd;->f:Ljava/util/function/Function;

    .line 117
    .line 118
    new-instance v0, Laboi;

    .line 119
    .line 120
    invoke-direct {v0, v4}, Laboi;-><init>(I)V

    .line 121
    .line 122
    .line 123
    iput-object v0, v5, Labpd;->h:Ljava/util/function/Function;

    .line 124
    .line 125
    invoke-virtual {v5}, Labpd;->b()Labpe;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    sget-object v2, Labny;->b:Labny;

    .line 134
    .line 135
    invoke-virtual {v0, v2, v3}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 140
    .line 141
    .line 142
    move-result-object v0

    .line 143
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    sget-object v2, Labny;->c:Labny;

    .line 148
    .line 149
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    return p0
.end method

.method public final p()I
    .locals 8

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    new-instance v1, Labpd;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "outline"

    .line 9
    .line 10
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 11
    .line 12
    new-instance v3, Labou;

    .line 13
    .line 14
    const/16 v4, 0xb

    .line 15
    .line 16
    invoke-direct {v3, v4}, Labou;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iput-object v3, v1, Labpd;->b:Ljava/util/function/Function;

    .line 20
    .line 21
    new-instance v3, Labou;

    .line 22
    .line 23
    const/16 v5, 0xc

    .line 24
    .line 25
    invoke-direct {v3, v5}, Labou;-><init>(I)V

    .line 26
    .line 27
    .line 28
    iput-object v3, v1, Labpd;->e:Ljava/util/function/Function;

    .line 29
    .line 30
    new-instance v3, Labov;

    .line 31
    .line 32
    move-object v5, v0

    .line 33
    check-cast v5, Laboz;

    .line 34
    .line 35
    const/4 v6, 0x3

    .line 36
    invoke-direct {v3, v5, v6}, Labov;-><init>(Laboz;I)V

    .line 37
    .line 38
    .line 39
    iput-object v3, v1, Labpd;->f:Ljava/util/function/Function;

    .line 40
    .line 41
    new-instance v3, Labou;

    .line 42
    .line 43
    const/16 v5, 0xe

    .line 44
    .line 45
    invoke-direct {v3, v5}, Labou;-><init>(I)V

    .line 46
    .line 47
    .line 48
    iput-object v3, v1, Labpd;->h:Ljava/util/function/Function;

    .line 49
    .line 50
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    new-instance v3, Labpd;

    .line 55
    .line 56
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 57
    .line 58
    .line 59
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 60
    .line 61
    new-instance v5, Laboj;

    .line 62
    .line 63
    const/16 v7, 0x9

    .line 64
    .line 65
    invoke-direct {v5, v7}, Laboj;-><init>(I)V

    .line 66
    .line 67
    .line 68
    iput-object v5, v3, Labpd;->b:Ljava/util/function/Function;

    .line 69
    .line 70
    new-instance v5, Laboj;

    .line 71
    .line 72
    const/16 v7, 0xa

    .line 73
    .line 74
    invoke-direct {v5, v7}, Laboj;-><init>(I)V

    .line 75
    .line 76
    .line 77
    iput-object v5, v3, Labpd;->e:Ljava/util/function/Function;

    .line 78
    .line 79
    new-instance v5, Laboh;

    .line 80
    .line 81
    const/16 v7, 0x13

    .line 82
    .line 83
    invoke-direct {v5, v0, v7}, Laboh;-><init>(Lzzv;I)V

    .line 84
    .line 85
    .line 86
    iput-object v5, v3, Labpd;->f:Ljava/util/function/Function;

    .line 87
    .line 88
    new-instance v5, Laboj;

    .line 89
    .line 90
    invoke-direct {v5, v4}, Laboj;-><init>(I)V

    .line 91
    .line 92
    .line 93
    iput-object v5, v3, Labpd;->h:Ljava/util/function/Function;

    .line 94
    .line 95
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    new-instance v4, Labpd;

    .line 100
    .line 101
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 102
    .line 103
    .line 104
    iput-object v2, v4, Labpd;->a:Ljava/lang/String;

    .line 105
    .line 106
    new-instance v2, Labob;

    .line 107
    .line 108
    const/16 v5, 0x8

    .line 109
    .line 110
    invoke-direct {v2, v5}, Labob;-><init>(I)V

    .line 111
    .line 112
    .line 113
    iput-object v2, v4, Labpd;->b:Ljava/util/function/Function;

    .line 114
    .line 115
    new-instance v2, Labob;

    .line 116
    .line 117
    const/16 v5, 0x11

    .line 118
    .line 119
    invoke-direct {v2, v5}, Labob;-><init>(I)V

    .line 120
    .line 121
    .line 122
    iput-object v2, v4, Labpd;->c:Ljava/util/function/Function;

    .line 123
    .line 124
    new-instance v2, Lsog;

    .line 125
    .line 126
    const/16 v5, 0x10

    .line 127
    .line 128
    invoke-direct {v2, v0, v5}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 129
    .line 130
    .line 131
    iput-object v2, v4, Labpd;->f:Ljava/util/function/Function;

    .line 132
    .line 133
    new-instance v0, Laboc;

    .line 134
    .line 135
    invoke-direct {v0, v6}, Laboc;-><init>(I)V

    .line 136
    .line 137
    .line 138
    iput-object v0, v4, Labpd;->h:Ljava/util/function/Function;

    .line 139
    .line 140
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    sget-object v2, Labny;->b:Labny;

    .line 149
    .line 150
    invoke-virtual {v0, v2, v3}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    sget-object v2, Labny;->c:Labny;

    .line 163
    .line 164
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    return p0
.end method

.method public final q()I
    .locals 7

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    new-instance v1, Labpd;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-string v2, "outline_variant"

    .line 9
    .line 10
    iput-object v2, v1, Labpd;->a:Ljava/lang/String;

    .line 11
    .line 12
    new-instance v3, Labox;

    .line 13
    .line 14
    const/16 v4, 0xa

    .line 15
    .line 16
    invoke-direct {v3, v4}, Labox;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iput-object v3, v1, Labpd;->b:Ljava/util/function/Function;

    .line 20
    .line 21
    new-instance v3, Labox;

    .line 22
    .line 23
    const/16 v5, 0xb

    .line 24
    .line 25
    invoke-direct {v3, v5}, Labox;-><init>(I)V

    .line 26
    .line 27
    .line 28
    iput-object v3, v1, Labpd;->e:Ljava/util/function/Function;

    .line 29
    .line 30
    new-instance v3, Labov;

    .line 31
    .line 32
    move-object v5, v0

    .line 33
    check-cast v5, Laboz;

    .line 34
    .line 35
    const/16 v6, 0x14

    .line 36
    .line 37
    invoke-direct {v3, v5, v6}, Labov;-><init>(Laboz;I)V

    .line 38
    .line 39
    .line 40
    iput-object v3, v1, Labpd;->f:Ljava/util/function/Function;

    .line 41
    .line 42
    new-instance v3, Labox;

    .line 43
    .line 44
    const/16 v5, 0xc

    .line 45
    .line 46
    invoke-direct {v3, v5}, Labox;-><init>(I)V

    .line 47
    .line 48
    .line 49
    iput-object v3, v1, Labpd;->h:Ljava/util/function/Function;

    .line 50
    .line 51
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    new-instance v3, Labpd;

    .line 56
    .line 57
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 58
    .line 59
    .line 60
    iput-object v2, v3, Labpd;->a:Ljava/lang/String;

    .line 61
    .line 62
    new-instance v5, Laboi;

    .line 63
    .line 64
    const/16 v6, 0xd

    .line 65
    .line 66
    invoke-direct {v5, v6}, Laboi;-><init>(I)V

    .line 67
    .line 68
    .line 69
    iput-object v5, v3, Labpd;->b:Ljava/util/function/Function;

    .line 70
    .line 71
    new-instance v5, Laboi;

    .line 72
    .line 73
    const/16 v6, 0xe

    .line 74
    .line 75
    invoke-direct {v5, v6}, Laboi;-><init>(I)V

    .line 76
    .line 77
    .line 78
    iput-object v5, v3, Labpd;->e:Ljava/util/function/Function;

    .line 79
    .line 80
    new-instance v5, Laboh;

    .line 81
    .line 82
    invoke-direct {v5, v0, v4}, Laboh;-><init>(Lzzv;I)V

    .line 83
    .line 84
    .line 85
    iput-object v5, v3, Labpd;->f:Ljava/util/function/Function;

    .line 86
    .line 87
    new-instance v4, Laboi;

    .line 88
    .line 89
    const/16 v5, 0xf

    .line 90
    .line 91
    invoke-direct {v4, v5}, Laboi;-><init>(I)V

    .line 92
    .line 93
    .line 94
    iput-object v4, v3, Labpd;->h:Ljava/util/function/Function;

    .line 95
    .line 96
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 97
    .line 98
    .line 99
    move-result-object v3

    .line 100
    new-instance v4, Labpd;

    .line 101
    .line 102
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 103
    .line 104
    .line 105
    iput-object v2, v4, Labpd;->a:Ljava/lang/String;

    .line 106
    .line 107
    new-instance v2, Labob;

    .line 108
    .line 109
    const/4 v5, 0x2

    .line 110
    invoke-direct {v2, v5}, Labob;-><init>(I)V

    .line 111
    .line 112
    .line 113
    iput-object v2, v4, Labpd;->b:Ljava/util/function/Function;

    .line 114
    .line 115
    new-instance v2, Labob;

    .line 116
    .line 117
    const/4 v5, 0x3

    .line 118
    invoke-direct {v2, v5}, Labob;-><init>(I)V

    .line 119
    .line 120
    .line 121
    iput-object v2, v4, Labpd;->c:Ljava/util/function/Function;

    .line 122
    .line 123
    new-instance v2, Lsog;

    .line 124
    .line 125
    const/16 v5, 0x10

    .line 126
    .line 127
    invoke-direct {v2, v0, v5}, Lsog;-><init>(Ljava/lang/Object;I)V

    .line 128
    .line 129
    .line 130
    iput-object v2, v4, Labpd;->f:Ljava/util/function/Function;

    .line 131
    .line 132
    new-instance v0, Labob;

    .line 133
    .line 134
    const/4 v2, 0x4

    .line 135
    invoke-direct {v0, v2}, Labob;-><init>(I)V

    .line 136
    .line 137
    .line 138
    iput-object v0, v4, Labpd;->h:Ljava/util/function/Function;

    .line 139
    .line 140
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    sget-object v2, Labny;->b:Labny;

    .line 149
    .line 150
    invoke-virtual {v0, v2, v3}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    sget-object v2, Labny;->c:Labny;

    .line 163
    .line 164
    invoke-virtual {v0, v2, v1}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 169
    .line 170
    .line 171
    move-result-object v0

    .line 172
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    return p0
.end method

.method public final r()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->j()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final s()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->k()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final t()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->n()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 10

    .line 1
    iget v0, p0, Labpf;->m:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    const-string v0, "VIBRANT"

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const-string v0, "TONAL_SPOT"

    .line 10
    .line 11
    :goto_0
    iget-boolean v2, p0, Labpf;->d:Z

    .line 12
    .line 13
    const/4 v3, 0x1

    .line 14
    if-eq v3, v2, :cond_1

    .line 15
    .line 16
    const-string v2, "light"

    .line 17
    .line 18
    goto :goto_1

    .line 19
    :cond_1
    const-string v2, "dark"

    .line 20
    .line 21
    :goto_1
    const-string v4, "PHONE"

    .line 22
    .line 23
    sget-object v5, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 24
    .line 25
    invoke-virtual {v4, v5}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v4

    .line 29
    new-instance v5, Ljava/text/DecimalFormat;

    .line 30
    .line 31
    const-string v6, "0.0"

    .line 32
    .line 33
    invoke-direct {v5, v6}, Ljava/text/DecimalFormat;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    const-wide/16 v6, 0x0

    .line 37
    .line 38
    invoke-virtual {v5, v6, v7}, Ljava/text/DecimalFormat;->format(D)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v5

    .line 42
    iget-object v6, p0, Labpf;->b:Labpj;

    .line 43
    .line 44
    iget-object v7, p0, Labpf;->c:Ljava/util/List;

    .line 45
    .line 46
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 47
    .line 48
    .line 49
    move-result v8

    .line 50
    if-gt v8, v3, :cond_2

    .line 51
    .line 52
    const-string v7, ""

    .line 53
    .line 54
    goto :goto_2

    .line 55
    :cond_2
    invoke-static {v7}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 56
    .line 57
    .line 58
    move-result-object v7

    .line 59
    new-instance v8, Labox;

    .line 60
    .line 61
    const/16 v9, 0x12

    .line 62
    .line 63
    invoke-direct {v8, v9}, Labox;-><init>(I)V

    .line 64
    .line 65
    .line 66
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 67
    .line 68
    .line 69
    move-result-object v7

    .line 70
    const-string v8, ", "

    .line 71
    .line 72
    invoke-static {v8}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 73
    .line 74
    .line 75
    move-result-object v8

    .line 76
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    check-cast v7, Ljava/lang/String;

    .line 81
    .line 82
    new-instance v8, Ljava/lang/StringBuilder;

    .line 83
    .line 84
    const-string v9, "sourceColorHctList=["

    .line 85
    .line 86
    invoke-direct {v8, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    const-string v7, "], "

    .line 93
    .line 94
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    :goto_2
    iget-object p0, p0, Labpf;->f:Labny;

    .line 102
    .line 103
    const/4 v8, 0x7

    .line 104
    new-array v8, v8, [Ljava/lang/Object;

    .line 105
    .line 106
    const/4 v9, 0x0

    .line 107
    aput-object v0, v8, v9

    .line 108
    .line 109
    aput-object v2, v8, v3

    .line 110
    .line 111
    const/4 v0, 0x2

    .line 112
    aput-object v4, v8, v0

    .line 113
    .line 114
    aput-object v5, v8, v1

    .line 115
    .line 116
    const/4 v0, 0x4

    .line 117
    aput-object v6, v8, v0

    .line 118
    .line 119
    const/4 v0, 0x5

    .line 120
    aput-object v7, v8, v0

    .line 121
    .line 122
    const/4 v0, 0x6

    .line 123
    aput-object p0, v8, v0

    .line 124
    .line 125
    const-string p0, "Scheme: variant=%s, mode=%s, platform=%s, contrastLevel=%s, seed=%s, %sspecVersion=%s"

    .line 126
    .line 127
    invoke-static {p0, v8}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    return-object p0
.end method

.method public final u()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->o()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final v()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->r()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final w()I
    .locals 8

    .line 1
    new-instance v0, Labpd;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "surface_container"

    .line 7
    .line 8
    iput-object v1, v0, Labpd;->a:Ljava/lang/String;

    .line 9
    .line 10
    new-instance v2, Labou;

    .line 11
    .line 12
    const/16 v3, 0x11

    .line 13
    .line 14
    invoke-direct {v2, v3}, Labou;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v2, v0, Labpd;->b:Ljava/util/function/Function;

    .line 18
    .line 19
    new-instance v2, Labou;

    .line 20
    .line 21
    const/16 v3, 0x12

    .line 22
    .line 23
    invoke-direct {v2, v3}, Labou;-><init>(I)V

    .line 24
    .line 25
    .line 26
    iput-object v2, v0, Labpd;->c:Ljava/util/function/Function;

    .line 27
    .line 28
    new-instance v2, Labou;

    .line 29
    .line 30
    const/16 v3, 0x13

    .line 31
    .line 32
    invoke-direct {v2, v3}, Labou;-><init>(I)V

    .line 33
    .line 34
    .line 35
    iput-object v2, v0, Labpd;->e:Ljava/util/function/Function;

    .line 36
    .line 37
    const/4 v2, 0x1

    .line 38
    iput-boolean v2, v0, Labpd;->d:Z

    .line 39
    .line 40
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    new-instance v3, Labpd;

    .line 45
    .line 46
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object v1, v3, Labpd;->a:Ljava/lang/String;

    .line 50
    .line 51
    new-instance v4, Labom;

    .line 52
    .line 53
    const/16 v5, 0xb

    .line 54
    .line 55
    invoke-direct {v4, v5}, Labom;-><init>(I)V

    .line 56
    .line 57
    .line 58
    iput-object v4, v3, Labpd;->b:Ljava/util/function/Function;

    .line 59
    .line 60
    new-instance v4, Labom;

    .line 61
    .line 62
    const/16 v6, 0xc

    .line 63
    .line 64
    invoke-direct {v4, v6}, Labom;-><init>(I)V

    .line 65
    .line 66
    .line 67
    iput-object v4, v3, Labpd;->c:Ljava/util/function/Function;

    .line 68
    .line 69
    iput-boolean v2, v3, Labpd;->d:Z

    .line 70
    .line 71
    new-instance v4, Labom;

    .line 72
    .line 73
    const/16 v7, 0xd

    .line 74
    .line 75
    invoke-direct {v4, v7}, Labom;-><init>(I)V

    .line 76
    .line 77
    .line 78
    iput-object v4, v3, Labpd;->e:Ljava/util/function/Function;

    .line 79
    .line 80
    invoke-virtual {v3}, Labpd;->b()Labpe;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    new-instance v4, Labpd;

    .line 85
    .line 86
    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 87
    .line 88
    .line 89
    iput-object v1, v4, Labpd;->a:Ljava/lang/String;

    .line 90
    .line 91
    new-instance v1, Labod;

    .line 92
    .line 93
    invoke-direct {v1, v5}, Labod;-><init>(I)V

    .line 94
    .line 95
    .line 96
    iput-object v1, v4, Labpd;->b:Ljava/util/function/Function;

    .line 97
    .line 98
    new-instance v1, Labod;

    .line 99
    .line 100
    invoke-direct {v1, v6}, Labod;-><init>(I)V

    .line 101
    .line 102
    .line 103
    iput-object v1, v4, Labpd;->c:Ljava/util/function/Function;

    .line 104
    .line 105
    iput-boolean v2, v4, Labpd;->d:Z

    .line 106
    .line 107
    invoke-virtual {v4}, Labpd;->b()Labpe;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    invoke-virtual {v1}, Labpe;->d()Labpd;

    .line 112
    .line 113
    .line 114
    move-result-object v1

    .line 115
    sget-object v2, Labny;->b:Labny;

    .line 116
    .line 117
    invoke-virtual {v1, v2, v3}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    invoke-virtual {v1}, Labpd;->b()Labpe;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    invoke-virtual {v1}, Labpe;->d()Labpd;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    sget-object v2, Labny;->c:Labny;

    .line 130
    .line 131
    invoke-virtual {v1, v2, v0}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 140
    .line 141
    .line 142
    move-result p0

    .line 143
    return p0
.end method

.method public final x()I
    .locals 4

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->t()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Labpe;->d()Labpd;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-string v1, "surface_variant"

    .line 12
    .line 13
    iput-object v1, v0, Labpd;->a:Ljava/lang/String;

    .line 14
    .line 15
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    new-instance v2, Labpd;

    .line 20
    .line 21
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v1, v2, Labpd;->a:Ljava/lang/String;

    .line 25
    .line 26
    new-instance v1, Laboi;

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    invoke-direct {v1, v3}, Laboi;-><init>(I)V

    .line 30
    .line 31
    .line 32
    iput-object v1, v2, Labpd;->b:Ljava/util/function/Function;

    .line 33
    .line 34
    new-instance v1, Laboi;

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    invoke-direct {v1, v3}, Laboi;-><init>(I)V

    .line 38
    .line 39
    .line 40
    iput-object v1, v2, Labpd;->c:Ljava/util/function/Function;

    .line 41
    .line 42
    const/4 v1, 0x1

    .line 43
    iput-boolean v1, v2, Labpd;->d:Z

    .line 44
    .line 45
    invoke-virtual {v2}, Labpd;->b()Labpe;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    invoke-virtual {v1}, Labpe;->d()Labpd;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    sget-object v2, Labny;->b:Labny;

    .line 54
    .line 55
    invoke-virtual {v1, v2, v0}, Labpd;->a(Labny;Labpe;)Labpd;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-virtual {v0}, Labpd;->b()Labpe;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 64
    .line 65
    .line 66
    move-result p0

    .line 67
    return p0
.end method

.method public final y()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->v()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final z()I
    .locals 1

    .line 1
    sget-object v0, Labpg;->a:Lzzv;

    .line 2
    .line 3
    invoke-virtual {v0}, Lzzv;->w()Labpe;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p0}, Labpe;->c(Labpf;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method
