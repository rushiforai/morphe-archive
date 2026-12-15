.class public final Labpa;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lzzv;

.field private static final b:Lzzv;

.field private static final c:Lzzv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lzzv;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labpa;->a:Lzzv;

    .line 7
    .line 8
    new-instance v0, Laboq;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v0, Labpa;->b:Lzzv;

    .line 14
    .line 15
    new-instance v0, Laboz;

    .line 16
    .line 17
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    sput-object v0, Labpa;->c:Lzzv;

    .line 21
    .line 22
    return-void
.end method

.method static synthetic a(DDDZ)D
    .locals 8

    .line 1
    invoke-static/range {p0 .. p5}, Labpj;->a(DDD)Labpj;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    move-object v2, v0

    .line 6
    move-wide v0, p4

    .line 7
    :goto_0
    iget-wide v3, v2, Labpj;->b:D

    .line 8
    .line 9
    cmpg-double v5, v3, p2

    .line 10
    .line 11
    if-gez v5, :cond_2

    .line 12
    .line 13
    const-wide/16 v5, 0x0

    .line 14
    .line 15
    cmpg-double v5, p4, v5

    .line 16
    .line 17
    if-ltz v5, :cond_2

    .line 18
    .line 19
    const-wide/high16 v5, 0x4059000000000000L    # 100.0

    .line 20
    .line 21
    cmpl-double v5, p4, v5

    .line 22
    .line 23
    if-gtz v5, :cond_2

    .line 24
    .line 25
    const/4 v5, 0x1

    .line 26
    if-eq v5, p6, :cond_0

    .line 27
    .line 28
    const-wide/high16 v5, 0x3ff0000000000000L    # 1.0

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_0
    const-wide/high16 v5, -0x4010000000000000L    # -1.0

    .line 32
    .line 33
    :goto_1
    add-double/2addr p4, v5

    .line 34
    invoke-static/range {p0 .. p5}, Labpj;->a(DDD)Labpj;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    iget-wide v6, v5, Labpj;->b:D

    .line 39
    .line 40
    cmpg-double v3, v3, v6

    .line 41
    .line 42
    if-gez v3, :cond_1

    .line 43
    .line 44
    move-wide v0, p4

    .line 45
    move-object v2, v5

    .line 46
    :cond_1
    goto :goto_0

    .line 47
    :cond_2
    return-wide v0
.end method

.method public static synthetic b(D)Labpb;
    .locals 7

    .line 1
    const-wide/high16 v0, 0x3ff8000000000000L    # 1.5

    .line 2
    .line 3
    cmpl-double v2, p0, v0

    .line 4
    .line 5
    const-wide/high16 v3, 0x4008000000000000L    # 3.0

    .line 6
    .line 7
    if-eqz v2, :cond_1

    .line 8
    .line 9
    cmpl-double v0, p0, v3

    .line 10
    .line 11
    const-wide/high16 v1, 0x4012000000000000L    # 4.5

    .line 12
    .line 13
    if-eqz v0, :cond_3

    .line 14
    .line 15
    cmpl-double v0, p0, v1

    .line 16
    .line 17
    const-wide/high16 v3, 0x401c000000000000L    # 7.0

    .line 18
    .line 19
    if-nez v0, :cond_0

    .line 20
    .line 21
    move-wide p0, v1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const-wide/high16 v0, 0x4018000000000000L    # 6.0

    .line 24
    .line 25
    cmpl-double v2, p0, v0

    .line 26
    .line 27
    if-nez v2, :cond_2

    .line 28
    .line 29
    :cond_1
    move-wide p0, v0

    .line 30
    goto :goto_0

    .line 31
    :cond_2
    cmpl-double v0, p0, v3

    .line 32
    .line 33
    const-wide/high16 v1, 0x4026000000000000L    # 11.0

    .line 34
    .line 35
    if-nez v0, :cond_4

    .line 36
    .line 37
    :cond_3
    move-wide p0, v3

    .line 38
    move-wide v3, v1

    .line 39
    goto :goto_0

    .line 40
    :cond_4
    const-wide/high16 v5, 0x4022000000000000L    # 9.0

    .line 41
    .line 42
    cmpl-double v0, p0, v5

    .line 43
    .line 44
    if-nez v0, :cond_5

    .line 45
    .line 46
    move-wide v3, v1

    .line 47
    move-wide p0, v5

    .line 48
    goto :goto_0

    .line 49
    :cond_5
    cmpl-double v0, p0, v1

    .line 50
    .line 51
    const-wide/high16 v5, 0x4035000000000000L    # 21.0

    .line 52
    .line 53
    if-nez v0, :cond_6

    .line 54
    .line 55
    move-wide p0, v1

    .line 56
    move-wide v3, v5

    .line 57
    goto :goto_0

    .line 58
    :cond_6
    cmpl-double v0, p0, v5

    .line 59
    .line 60
    if-eqz v0, :cond_7

    .line 61
    .line 62
    :goto_0
    new-instance v0, Labpb;

    .line 63
    .line 64
    invoke-direct {v0, p0, p1, v3, v4}, Labpb;-><init>(DD)V

    .line 65
    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_7
    new-instance v0, Labpb;

    .line 69
    .line 70
    invoke-direct {v0, v5, v6, v5, v6}, Labpb;-><init>(DD)V

    .line 71
    .line 72
    .line 73
    :goto_1
    return-object v0
.end method

.method static synthetic c(Labpf;)Ljava/lang/Double;
    .locals 2

    .line 1
    iget p0, p0, Labpf;->m:I

    .line 2
    .line 3
    const-wide/16 v0, 0x0

    .line 4
    .line 5
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method static synthetic d(Laboq;Labpf;)Labpe;
    .locals 1

    .line 1
    iget v0, p1, Labpf;->n:I

    .line 2
    .line 3
    iget-boolean p1, p1, Labpf;->d:Z

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lzzv;->s()Labpe;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p0}, Lzzv;->u()Labpe;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    return-object p0
.end method

.method static synthetic e(Labpf;)Labpm;
    .locals 1

    .line 1
    iget v0, p0, Labpf;->n:I

    .line 2
    .line 3
    iget-object p0, p0, Labpf;->j:Labpm;

    .line 4
    .line 5
    return-object p0
.end method

.method static synthetic f(Labpf;)Ljava/lang/Double;
    .locals 2

    .line 1
    iget-boolean v0, p0, Labpf;->d:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget p0, p0, Labpf;->n:I

    .line 6
    .line 7
    const-wide v0, 0x4056800000000000L    # 90.0

    .line 8
    .line 9
    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const-wide/high16 v0, 0x4024000000000000L    # 10.0

    .line 14
    .line 15
    :goto_0
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method static synthetic g(Labpf;)Ljava/lang/Double;
    .locals 2

    .line 1
    iget v0, p0, Labpf;->n:I

    .line 2
    .line 3
    iget p0, p0, Labpf;->m:I

    .line 4
    .line 5
    const/4 v0, 0x3

    .line 6
    if-ne p0, v0, :cond_0

    .line 7
    .line 8
    const-wide v0, 0x3ffb333333333333L    # 1.7

    .line 9
    .line 10
    .line 11
    .line 12
    .line 13
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    .line 19
    .line 20
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :goto_0
    return-object p0
.end method

.method static synthetic h(Labpf;)V
    .locals 2

    .line 1
    iget v0, p0, Labpf;->n:I

    .line 2
    .line 3
    iget-wide v0, p0, Labpf;->e:D

    .line 4
    .line 5
    return-void
.end method

.method static synthetic i(Labpf;)V
    .locals 2

    .line 1
    iget v0, p0, Labpf;->n:I

    .line 2
    .line 3
    iget-wide v0, p0, Labpf;->e:D

    .line 4
    .line 5
    return-void
.end method

.method static synthetic j(Labpf;)V
    .locals 0

    .line 1
    iget p0, p0, Labpf;->n:I

    .line 2
    .line 3
    return-void
.end method

.method public static final k(Labny;)Lzzv;
    .locals 1

    .line 1
    invoke-virtual {p0}, Labny;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Labpa;->a:Lzzv;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Labpa;->c:Lzzv;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Labpa;->b:Lzzv;

    .line 18
    .line 19
    :goto_0
    return-object p0
.end method
