.class public final Lwjw;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:[F


# instance fields
.field public final b:Ljava/lang/Float;

.field public final c:Ljava/lang/Float;

.field public final d:[F

.field public final e:F

.field public final f:F

.field public final g:Z

.field public final h:Z

.field public final i:Z

.field public final j:F

.field public final k:Ljava/lang/String;

.field public final l:F

.field public final m:F

.field private final n:Ljava/lang/Float;

.field private final o:Ljava/lang/Float;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const v0, 0x461c4000    # 10000.0f

    .line 2
    .line 3
    .line 4
    invoke-static {v0}, Lwmc;->e(F)[F

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    sput-object v0, Lwjw;->a:[F

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>()V
    .locals 12

    .line 91
    const/4 v10, 0x0

    const/16 v11, 0xfff

    const/4 v1, 0x0

    const/4 v2, 0x0

    const/4 v3, 0x0

    const/4 v4, 0x0

    const/4 v5, 0x0

    const/4 v6, 0x0

    const/4 v7, 0x0

    const/4 v8, 0x0

    const/4 v9, 0x0

    move-object v0, p0

    invoke-direct/range {v0 .. v11}, Lwjw;-><init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZZZFLjava/lang/String;I)V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZFI)V
    .locals 12

    .line 1
    move/from16 v0, p8

    .line 2
    .line 3
    and-int/lit8 v1, v0, 0x4

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    const/high16 p3, 0x42000000    # 32.0f

    .line 8
    .line 9
    invoke-static {p3}, Lwmc;->e(F)[F

    .line 10
    .line 11
    .line 12
    move-result-object p3

    .line 13
    :cond_0
    move-object v3, p3

    .line 14
    and-int/lit8 p3, v0, 0x2

    .line 15
    .line 16
    and-int/lit8 v1, v0, 0x1

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    if-eqz p3, :cond_1

    .line 20
    .line 21
    move-object p2, v2

    .line 22
    :cond_1
    const/4 p3, 0x1

    .line 23
    if-ne p3, v1, :cond_2

    .line 24
    .line 25
    move-object v1, v2

    .line 26
    goto :goto_0

    .line 27
    :cond_2
    move-object v1, p1

    .line 28
    :goto_0
    and-int/lit8 p1, v0, 0x8

    .line 29
    .line 30
    const/high16 v2, 0x3f000000    # 0.5f

    .line 31
    .line 32
    if-eqz p1, :cond_3

    .line 33
    .line 34
    move v4, v2

    .line 35
    goto :goto_1

    .line 36
    :cond_3
    move/from16 v4, p4

    .line 37
    .line 38
    :goto_1
    and-int/lit8 p1, v0, 0x10

    .line 39
    .line 40
    if-eqz p1, :cond_4

    .line 41
    .line 42
    move v5, v2

    .line 43
    goto :goto_2

    .line 44
    :cond_4
    move/from16 v5, p5

    .line 45
    .line 46
    :goto_2
    and-int/lit8 p1, v0, 0x20

    .line 47
    .line 48
    const/4 v2, 0x0

    .line 49
    if-eqz p1, :cond_5

    .line 50
    .line 51
    move v6, p3

    .line 52
    goto :goto_3

    .line 53
    :cond_5
    move v6, v2

    .line 54
    :goto_3
    and-int/lit8 p1, v0, 0x40

    .line 55
    .line 56
    if-nez p1, :cond_6

    .line 57
    .line 58
    move v2, p3

    .line 59
    :cond_6
    xor-int/2addr v2, p3

    .line 60
    or-int v8, v2, p6

    .line 61
    .line 62
    and-int/lit16 p1, v0, 0x80

    .line 63
    .line 64
    if-eqz p1, :cond_7

    .line 65
    .line 66
    const/4 p1, 0x0

    .line 67
    move v9, p1

    .line 68
    goto :goto_4

    .line 69
    :cond_7
    move/from16 v9, p7

    .line 70
    .line 71
    :goto_4
    sget-object v10, Lwkc;->a:Ljava/lang/String;

    .line 72
    .line 73
    const-string p1, "cornerRadii"

    .line 74
    .line 75
    invoke-static {v3, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    const/4 v11, 0x3

    .line 79
    move v7, v6

    .line 80
    move-object v0, p0

    .line 81
    move-object v2, p2

    .line 82
    invoke-direct/range {v0 .. v11}, Lwjw;-><init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZZZFLjava/lang/String;I)V

    .line 83
    .line 84
    .line 85
    return-void
.end method

.method private constructor <init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZZZFLjava/lang/String;)V
    .locals 1

    const-string v0, "cornerRadii"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "shape"

    invoke-static {p10, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 86
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput-object v0, p0, Lwjw;->n:Ljava/lang/Float;

    iput-object v0, p0, Lwjw;->o:Ljava/lang/Float;

    iput-object p1, p0, Lwjw;->b:Ljava/lang/Float;

    iput-object p2, p0, Lwjw;->c:Ljava/lang/Float;

    iput-object p3, p0, Lwjw;->d:[F

    iput p4, p0, Lwjw;->e:F

    iput p5, p0, Lwjw;->f:F

    iput-boolean p6, p0, Lwjw;->g:Z

    iput-boolean p7, p0, Lwjw;->h:Z

    iput-boolean p8, p0, Lwjw;->i:Z

    iput p9, p0, Lwjw;->j:F

    iput-object p10, p0, Lwjw;->k:Ljava/lang/String;

    invoke-static {p3}, Lwhw;->f([F)F

    move-result p1

    iput p1, p0, Lwjw;->l:F

    .line 87
    invoke-static {p3}, Lwhw;->g([F)F

    move-result p1

    iput p1, p0, Lwjw;->m:F

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZZZFLjava/lang/String;I)V
    .locals 3

    and-int/lit8 v0, p11, 0x10

    if-eqz v0, :cond_0

    const/high16 p3, 0x42000000    # 32.0f

    .line 88
    invoke-static {p3}, Lwmc;->e(F)[F

    move-result-object p3

    :cond_0
    and-int/lit8 v0, p11, 0x20

    const/high16 v1, 0x3f000000    # 0.5f

    if-eqz v0, :cond_1

    move p4, v1

    :cond_1
    and-int/lit8 v0, p11, 0x40

    if-eqz v0, :cond_2

    move p5, v1

    :cond_2
    and-int/lit16 v0, p11, 0x80

    const/4 v1, 0x0

    const/4 v2, 0x1

    if-eqz v0, :cond_3

    move v0, v1

    goto :goto_0

    :cond_3
    move v0, v2

    :goto_0
    xor-int/2addr v0, v2

    or-int/2addr p6, v0

    and-int/lit16 v0, p11, 0x100

    if-eqz v0, :cond_4

    move v0, v1

    goto :goto_1

    :cond_4
    move v0, v2

    :goto_1
    xor-int/2addr v0, v2

    or-int/2addr p7, v0

    and-int/lit16 v0, p11, 0x200

    if-nez v0, :cond_5

    move v1, v2

    :cond_5
    xor-int/2addr v1, v2

    or-int/2addr p8, v1

    and-int/lit16 v0, p11, 0x400

    if-eqz v0, :cond_6

    const/4 p9, 0x0

    :cond_6
    and-int/lit16 v0, p11, 0x800

    if-eqz v0, :cond_7

    .line 89
    sget-object p10, Lwkc;->a:Ljava/lang/String;

    :cond_7
    and-int/lit8 v0, p11, 0x8

    and-int/lit8 p11, p11, 0x4

    const/4 v1, 0x0

    if-eqz v0, :cond_8

    move-object p2, v1

    :cond_8
    if-eqz p11, :cond_9

    move-object p1, v1

    .line 90
    :cond_9
    invoke-direct/range {p0 .. p10}, Lwjw;-><init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZZZFLjava/lang/String;)V

    return-void
.end method

.method public static synthetic a(Lwjw;[FFI)Lwjw;
    .locals 13

    .line 1
    and-int/lit8 v0, p3, 0x1

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lwjw;->n:Ljava/lang/Float;

    .line 6
    .line 7
    :cond_0
    and-int/lit8 v0, p3, 0x2

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-object v0, p0, Lwjw;->o:Ljava/lang/Float;

    .line 12
    .line 13
    :cond_1
    and-int/lit8 v0, p3, 0x4

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    iget-object v0, p0, Lwjw;->b:Ljava/lang/Float;

    .line 19
    .line 20
    move-object v3, v0

    .line 21
    goto :goto_0

    .line 22
    :cond_2
    move-object v3, v1

    .line 23
    :goto_0
    and-int/lit8 v0, p3, 0x8

    .line 24
    .line 25
    if-eqz v0, :cond_3

    .line 26
    .line 27
    iget-object v1, p0, Lwjw;->c:Ljava/lang/Float;

    .line 28
    .line 29
    :cond_3
    move-object v4, v1

    .line 30
    and-int/lit8 v0, p3, 0x10

    .line 31
    .line 32
    if-eqz v0, :cond_4

    .line 33
    .line 34
    iget-object p1, p0, Lwjw;->d:[F

    .line 35
    .line 36
    :cond_4
    move-object v5, p1

    .line 37
    and-int/lit8 p1, p3, 0x20

    .line 38
    .line 39
    if-eqz p1, :cond_5

    .line 40
    .line 41
    iget p1, p0, Lwjw;->e:F

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_5
    const/4 p1, 0x0

    .line 45
    :goto_1
    move v6, p1

    .line 46
    and-int/lit8 p1, p3, 0x40

    .line 47
    .line 48
    if-eqz p1, :cond_6

    .line 49
    .line 50
    iget p1, p0, Lwjw;->f:F

    .line 51
    .line 52
    move v7, p1

    .line 53
    goto :goto_2

    .line 54
    :cond_6
    move v7, p2

    .line 55
    :goto_2
    iget-boolean v8, p0, Lwjw;->g:Z

    .line 56
    .line 57
    iget-boolean v9, p0, Lwjw;->h:Z

    .line 58
    .line 59
    iget-boolean v10, p0, Lwjw;->i:Z

    .line 60
    .line 61
    iget v11, p0, Lwjw;->j:F

    .line 62
    .line 63
    iget-object v12, p0, Lwjw;->k:Ljava/lang/String;

    .line 64
    .line 65
    const-string p0, "cornerRadii"

    .line 66
    .line 67
    invoke-static {v5, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    const-string p0, "shape"

    .line 71
    .line 72
    invoke-static {v12, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    new-instance v2, Lwjw;

    .line 76
    .line 77
    invoke-direct/range {v2 .. v12}, Lwjw;-><init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZZZFLjava/lang/String;)V

    .line 78
    .line 79
    .line 80
    return-object v2
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lwjw;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lwjw;

    .line 10
    .line 11
    iget-object v1, p1, Lwjw;->n:Ljava/lang/Float;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-static {v1, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-eqz v3, :cond_0

    .line 19
    .line 20
    iget-object v3, p1, Lwjw;->o:Ljava/lang/Float;

    .line 21
    .line 22
    invoke-static {v1, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_0

    .line 27
    .line 28
    iget-object v1, p0, Lwjw;->b:Ljava/lang/Float;

    .line 29
    .line 30
    iget-object v3, p1, Lwjw;->b:Ljava/lang/Float;

    .line 31
    .line 32
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    if-eqz v1, :cond_0

    .line 37
    .line 38
    iget-object v1, p0, Lwjw;->c:Ljava/lang/Float;

    .line 39
    .line 40
    iget-object v3, p1, Lwjw;->c:Ljava/lang/Float;

    .line 41
    .line 42
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    iget-object v1, p0, Lwjw;->d:[F

    .line 49
    .line 50
    iget-object v3, p1, Lwjw;->d:[F

    .line 51
    .line 52
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-eqz v1, :cond_0

    .line 57
    .line 58
    iget v1, p0, Lwjw;->e:F

    .line 59
    .line 60
    iget v3, p1, Lwjw;->e:F

    .line 61
    .line 62
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-nez v1, :cond_0

    .line 67
    .line 68
    iget v1, p0, Lwjw;->f:F

    .line 69
    .line 70
    iget v3, p1, Lwjw;->f:F

    .line 71
    .line 72
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    if-nez v1, :cond_0

    .line 77
    .line 78
    iget-boolean v1, p0, Lwjw;->g:Z

    .line 79
    .line 80
    iget-boolean v3, p1, Lwjw;->g:Z

    .line 81
    .line 82
    if-ne v1, v3, :cond_0

    .line 83
    .line 84
    iget-boolean v1, p0, Lwjw;->h:Z

    .line 85
    .line 86
    iget-boolean v3, p1, Lwjw;->h:Z

    .line 87
    .line 88
    if-ne v1, v3, :cond_0

    .line 89
    .line 90
    iget-boolean v1, p0, Lwjw;->i:Z

    .line 91
    .line 92
    iget-boolean v3, p1, Lwjw;->i:Z

    .line 93
    .line 94
    if-ne v1, v3, :cond_0

    .line 95
    .line 96
    iget v1, p0, Lwjw;->j:F

    .line 97
    .line 98
    iget v3, p1, Lwjw;->j:F

    .line 99
    .line 100
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    if-nez v1, :cond_0

    .line 105
    .line 106
    iget-object p0, p0, Lwjw;->k:Ljava/lang/String;

    .line 107
    .line 108
    iget-object p1, p1, Lwjw;->k:Ljava/lang/String;

    .line 109
    .line 110
    sget-object v1, Lwkc;->a:Ljava/lang/String;

    .line 111
    .line 112
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    if-nez p0, :cond_1

    .line 117
    .line 118
    :cond_0
    move v0, v2

    .line 119
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-object v0, p0, Lwjw;->b:Ljava/lang/Float;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    move v0, v1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    :goto_0
    iget-object v2, p0, Lwjw;->c:Ljava/lang/Float;

    .line 13
    .line 14
    if-eqz v2, :cond_1

    .line 15
    .line 16
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    :cond_1
    mul-int/lit8 v0, v0, 0x1f

    .line 21
    .line 22
    iget-object v2, p0, Lwjw;->d:[F

    .line 23
    .line 24
    add-int/2addr v0, v1

    .line 25
    mul-int/lit8 v0, v0, 0x1f

    .line 26
    .line 27
    invoke-static {v2}, Ljava/util/Arrays;->hashCode([F)I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    add-int/2addr v0, v1

    .line 32
    iget v1, p0, Lwjw;->e:F

    .line 33
    .line 34
    mul-int/lit8 v0, v0, 0x1f

    .line 35
    .line 36
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    add-int/2addr v0, v1

    .line 41
    iget v1, p0, Lwjw;->f:F

    .line 42
    .line 43
    mul-int/lit8 v0, v0, 0x1f

    .line 44
    .line 45
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    add-int/2addr v0, v1

    .line 50
    iget-boolean v1, p0, Lwjw;->g:Z

    .line 51
    .line 52
    iget-boolean v2, p0, Lwjw;->h:Z

    .line 53
    .line 54
    iget-boolean v3, p0, Lwjw;->i:Z

    .line 55
    .line 56
    iget v4, p0, Lwjw;->j:F

    .line 57
    .line 58
    mul-int/lit8 v0, v0, 0x1f

    .line 59
    .line 60
    invoke-static {v1}, La;->i(Z)I

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    add-int/2addr v0, v1

    .line 65
    mul-int/lit8 v0, v0, 0x1f

    .line 66
    .line 67
    invoke-static {v2}, La;->i(Z)I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    add-int/2addr v0, v1

    .line 72
    mul-int/lit8 v0, v0, 0x1f

    .line 73
    .line 74
    invoke-static {v3}, La;->i(Z)I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    add-int/2addr v0, v1

    .line 79
    mul-int/lit8 v0, v0, 0x1f

    .line 80
    .line 81
    invoke-static {v4}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    add-int/2addr v0, v1

    .line 86
    iget-object p0, p0, Lwjw;->k:Ljava/lang/String;

    .line 87
    .line 88
    sget-object v1, Lwkc;->a:Ljava/lang/String;

    .line 89
    .line 90
    mul-int/lit8 v0, v0, 0x1f

    .line 91
    .line 92
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 93
    .line 94
    .line 95
    move-result p0

    .line 96
    add-int/2addr v0, p0

    .line 97
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 5

    .line 1
    iget-object v0, p0, Lwjw;->d:[F

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/Arrays;->toString([F)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v2, "CornerRadii(values="

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 v0, 0x29

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    iget-object v2, p0, Lwjw;->k:Ljava/lang/String;

    .line 27
    .line 28
    invoke-static {v2}, Lwkc;->b(Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    new-instance v3, Ljava/lang/StringBuilder;

    .line 33
    .line 34
    const-string v4, "LayoutConfig(centerX=null, centerY=null, height="

    .line 35
    .line 36
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    iget-object v4, p0, Lwjw;->b:Ljava/lang/Float;

    .line 40
    .line 41
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    const-string v4, ", width="

    .line 45
    .line 46
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    iget-object v4, p0, Lwjw;->c:Ljava/lang/Float;

    .line 50
    .line 51
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    const-string v4, ", cornerRadii="

    .line 55
    .line 56
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    const-string v1, ", anchorPercentX="

    .line 63
    .line 64
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 65
    .line 66
    .line 67
    iget v1, p0, Lwjw;->e:F

    .line 68
    .line 69
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    const-string v1, ", anchorPercentY="

    .line 73
    .line 74
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    iget v1, p0, Lwjw;->f:F

    .line 78
    .line 79
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    const-string v1, ", updateHeightForBounds="

    .line 83
    .line 84
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    iget-boolean v1, p0, Lwjw;->g:Z

    .line 88
    .line 89
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    const-string v1, ", updateWidthForBounds="

    .line 93
    .line 94
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    iget-boolean v1, p0, Lwjw;->h:Z

    .line 98
    .line 99
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const-string v1, ", limitRadiiByBounds="

    .line 103
    .line 104
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    iget-boolean v1, p0, Lwjw;->i:Z

    .line 108
    .line 109
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    const-string v1, ", spread="

    .line 113
    .line 114
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    iget p0, p0, Lwjw;->j:F

    .line 118
    .line 119
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    const-string p0, ", shape="

    .line 123
    .line 124
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 125
    .line 126
    .line 127
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 131
    .line 132
    .line 133
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    return-object p0
.end method
