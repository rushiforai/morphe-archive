.class public final Lbcu;
.super Lbch;
.source "PG"


# static fields
.field private static final o:Lbco;


# instance fields
.field public final d:Lbcw;

.field public final e:F

.field public final f:F

.field public final g:Lbcv;

.field public final h:[F

.field public final i:[F

.field public final j:[F

.field public final k:Lbco;

.field public final l:Lbco;

.field public final m:Lbco;

.field public final n:Lbco;

.field private final p:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lbci;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, v1}, Lbci;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lbcu;->o:Lbco;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ljava/lang/String;[FLbcw;DFFI)V
    .locals 17

    move-wide/from16 v1, p4

    const-wide/high16 v3, 0x3ff0000000000000L    # 1.0

    cmpg-double v0, v1, v3

    if-nez v0, :cond_0

    .line 35
    sget-object v3, Lbcu;->o:Lbco;

    goto :goto_0

    .line 36
    :cond_0
    new-instance v3, Lbct;

    const/4 v4, 0x1

    .line 37
    invoke-direct {v3, v1, v2, v4}, Lbct;-><init>(DI)V

    :goto_0
    move-object v15, v3

    if-nez v0, :cond_1

    .line 38
    sget-object v0, Lbcu;->o:Lbco;

    goto :goto_1

    .line 39
    :cond_1
    new-instance v0, Lbct;

    const/4 v3, 0x0

    .line 40
    invoke-direct {v0, v1, v2, v3}, Lbct;-><init>(DI)V

    :goto_1
    move-object/from16 v16, v0

    .line 41
    new-instance v10, Lbcv;

    const-wide/16 v11, 0x0

    const-wide/16 v13, 0x0

    const-wide/high16 v3, 0x3ff0000000000000L    # 1.0

    const-wide/16 v5, 0x0

    const-wide/16 v7, 0x0

    move-object v0, v10

    const-wide/16 v9, 0x0

    invoke-direct/range {v0 .. v14}, Lbcv;-><init>(DDDDDDD)V

    const/4 v5, 0x0

    move-object/from16 v1, p0

    move-object/from16 v2, p1

    move-object/from16 v3, p2

    move-object/from16 v4, p3

    move/from16 v8, p6

    move/from16 v9, p7

    move/from16 v11, p8

    move-object v10, v0

    move-object v6, v15

    move-object/from16 v7, v16

    .line 42
    invoke-direct/range {v1 .. v11}, Lbcu;-><init>(Ljava/lang/String;[FLbcw;[FLbco;Lbco;FFLbcv;I)V

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;[FLbcw;Lbcv;I)V
    .locals 11

    .line 22
    invoke-virtual {p4}, Lbcv;->a()Z

    move-result v0

    const-wide/16 v1, 0x0

    if-eqz v0, :cond_0

    new-instance v0, Lbcs;

    const/4 v3, 0x6

    .line 23
    invoke-direct {v0, p4, v3}, Lbcs;-><init>(Ljava/lang/Object;I)V

    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {p4}, Lbcv;->b()Z

    move-result v0

    if-eqz v0, :cond_1

    new-instance v0, Lbcs;

    const/4 v3, 0x7

    .line 25
    invoke-direct {v0, p4, v3}, Lbcs;-><init>(Ljava/lang/Object;I)V

    goto :goto_0

    :cond_1
    iget-wide v3, p4, Lbcv;->f:D

    cmpg-double v0, v3, v1

    if-nez v0, :cond_2

    iget-wide v3, p4, Lbcv;->g:D

    cmpg-double v0, v3, v1

    if-nez v0, :cond_2

    new-instance v0, Lbcs;

    const/16 v3, 0x8

    .line 26
    invoke-direct {v0, p4, v3}, Lbcs;-><init>(Ljava/lang/Object;I)V

    goto :goto_0

    :cond_2
    new-instance v0, Lbcs;

    const/16 v3, 0x9

    .line 27
    invoke-direct {v0, p4, v3}, Lbcs;-><init>(Ljava/lang/Object;I)V

    :goto_0
    move-object v5, v0

    .line 28
    invoke-virtual {p4}, Lbcv;->a()Z

    move-result v0

    if-eqz v0, :cond_3

    new-instance v0, Lbcs;

    const/4 v1, 0x2

    .line 29
    invoke-direct {v0, p4, v1}, Lbcs;-><init>(Ljava/lang/Object;I)V

    goto :goto_1

    .line 30
    :cond_3
    invoke-virtual {p4}, Lbcv;->b()Z

    move-result v0

    if-eqz v0, :cond_4

    new-instance v0, Lbcs;

    const/4 v1, 0x3

    .line 31
    invoke-direct {v0, p4, v1}, Lbcs;-><init>(Ljava/lang/Object;I)V

    goto :goto_1

    :cond_4
    iget-wide v3, p4, Lbcv;->f:D

    cmpg-double v0, v3, v1

    if-nez v0, :cond_5

    iget-wide v3, p4, Lbcv;->g:D

    cmpg-double v0, v3, v1

    if-nez v0, :cond_5

    new-instance v0, Lbcs;

    const/4 v1, 0x4

    .line 32
    invoke-direct {v0, p4, v1}, Lbcs;-><init>(Ljava/lang/Object;I)V

    goto :goto_1

    :cond_5
    new-instance v0, Lbcs;

    const/4 v1, 0x5

    .line 33
    invoke-direct {v0, p4, v1}, Lbcs;-><init>(Ljava/lang/Object;I)V

    :goto_1
    move-object v6, v0

    const/4 v7, 0x0

    const/high16 v8, 0x3f800000    # 1.0f

    const/4 v4, 0x0

    move-object v0, p0

    move-object v1, p1

    move-object v2, p2

    move-object v3, p3

    move-object v9, p4

    move/from16 v10, p5

    .line 34
    invoke-direct/range {v0 .. v10}, Lbcu;-><init>(Ljava/lang/String;[FLbcw;[FLbco;Lbco;FFLbcv;I)V

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;[FLbcw;[FLbco;Lbco;FFLbcv;I)V
    .locals 32

    move-object/from16 v0, p0

    move-object/from16 v1, p2

    move-object/from16 v2, p3

    move-object/from16 v3, p4

    move-object/from16 v4, p5

    move-object/from16 v5, p6

    move/from16 v6, p7

    move/from16 v7, p8

    move/from16 v8, p10

    const-wide v9, 0x300000000L

    move-object/from16 v11, p1

    .line 1
    invoke-direct {v0, v11, v9, v10, v8}, Lbch;-><init>(Ljava/lang/String;JI)V

    iput-object v2, v0, Lbcu;->d:Lbcw;

    iput v6, v0, Lbcu;->e:F

    iput v7, v0, Lbcu;->f:F

    move-object/from16 v9, p9

    iput-object v9, v0, Lbcu;->g:Lbcv;

    iput-object v4, v0, Lbcu;->k:Lbco;

    new-instance v9, Lbcs;

    const/4 v10, 0x1

    invoke-direct {v9, v0, v10}, Lbcs;-><init>(Ljava/lang/Object;I)V

    iput-object v9, v0, Lbcu;->l:Lbco;

    iput-object v5, v0, Lbcu;->m:Lbco;

    new-instance v9, Lbcs;

    const/4 v11, 0x0

    invoke-direct {v9, v0, v11}, Lbcs;-><init>(Ljava/lang/Object;I)V

    iput-object v9, v0, Lbcu;->n:Lbco;

    .line 2
    array-length v9, v1

    cmpl-float v9, v6, v7

    if-gez v9, :cond_5

    const/4 v9, 0x6

    new-array v12, v9, [F

    .line 3
    invoke-static {v1, v12, v9, v9}, Lacsp;->B([F[FII)V

    iput-object v12, v0, Lbcu;->h:[F

    if-nez v3, :cond_0

    .line 4
    aget v3, v12, v11

    .line 5
    aget v13, v12, v10

    const/4 v14, 0x2

    .line 6
    aget v15, v12, v14

    const/16 v16, 0x3

    .line 7
    aget v17, v12, v16

    const/16 v18, 0x4

    .line 8
    aget v19, v12, v18

    const/16 v20, 0x5

    .line 9
    aget v21, v12, v20

    const/high16 p1, 0x3f800000    # 1.0f

    iget v1, v2, Lbcw;->a:F

    move/from16 p9, v10

    iget v10, v2, Lbcw;->b:F

    sub-float v22, p1, v3

    div-float v23, v22, v13

    sub-float v24, p1, v15

    div-float v25, v24, v17

    sub-float v26, p1, v19

    div-float v27, v26, v21

    sub-float v28, p1, v1

    div-float v28, v28, v10

    div-float v29, v3, v13

    div-float v30, v15, v17

    div-float v31, v19, v21

    div-float/2addr v1, v10

    sub-float v27, v27, v23

    sub-float v31, v31, v29

    sub-float v28, v28, v23

    sub-float v30, v30, v29

    mul-float v27, v27, v30

    sub-float v1, v1, v29

    sub-float v25, v25, v23

    mul-float v10, v31, v25

    mul-float v28, v28, v30

    mul-float v25, v25, v1

    sub-float v28, v28, v25

    sub-float v27, v27, v10

    div-float v28, v28, v27

    mul-float v31, v31, v28

    sub-float v1, v1, v31

    div-float v1, v1, v30

    sub-float v10, p1, v1

    sub-float v10, v10, v28

    div-float v23, v10, v13

    div-float v25, v1, v17

    div-float v27, v28, v21

    mul-float v3, v3, v23

    sub-float v22, v22, v13

    mul-float v23, v23, v22

    mul-float v15, v15, v25

    sub-float v24, v24, v17

    mul-float v25, v25, v24

    mul-float v19, v19, v27

    sub-float v26, v26, v21

    mul-float v27, v27, v26

    const/16 v13, 0x9

    new-array v13, v13, [F

    aput v3, v13, v11

    aput v10, v13, p9

    aput v23, v13, v14

    aput v15, v13, v16

    aput v1, v13, v18

    aput v25, v13, v20

    aput v19, v13, v9

    const/4 v1, 0x7

    aput v28, v13, v1

    const/16 v1, 0x8

    aput v27, v13, v1

    iput-object v13, v0, Lbcu;->i:[F

    goto :goto_0

    :cond_0
    move/from16 p9, v10

    const/high16 p1, 0x3f800000    # 1.0f

    .line 10
    iput-object v3, v0, Lbcu;->i:[F

    move-object v13, v3

    .line 11
    :goto_0
    invoke-static {v13}, Lbbx;->j([F)[F

    move-result-object v1

    iput-object v1, v0, Lbcu;->j:[F

    .line 12
    invoke-static {v12}, Lbbx;->c([F)F

    sget-object v1, Lbcj;->a:[F

    sget-object v1, Lbcj;->b:[F

    invoke-static {v1}, Lbbx;->c([F)F

    if-eqz v8, :cond_3

    .line 13
    sget-object v1, Lbcj;->a:[F

    if-eq v12, v1, :cond_2

    move v3, v11

    :goto_1
    if-ge v3, v9, :cond_2

    .line 14
    aget v8, v12, v3

    aget v10, v1, v3

    invoke-static {v8, v10}, Ljava/lang/Float;->compare(FF)I

    move-result v8

    if-eqz v8, :cond_1

    aget v8, v12, v3

    aget v10, v1, v3

    sub-float/2addr v8, v10

    invoke-static {v8}, Ljava/lang/Math;->abs(F)F

    move-result v8

    const v10, 0x3a83126f    # 0.001f

    cmpl-float v8, v8, v10

    if-gtz v8, :cond_4

    :cond_1
    add-int/lit8 v3, v3, 0x1

    goto :goto_1

    .line 15
    :cond_2
    sget-object v1, Lbcp;->a:Lbcw;

    sget-object v1, Lbcp;->d:Lbcw;

    invoke-static {v2, v1}, Lbbx;->h(Lbcw;Lbcw;)Z

    move-result v1

    if-eqz v1, :cond_4

    const/4 v1, 0x0

    cmpg-float v1, v6, v1

    if-nez v1, :cond_4

    cmpg-float v1, v7, p1

    if-nez v1, :cond_4

    sget-object v1, Lbcj;->e:Lbcu;

    const-wide/16 v2, 0x0

    :goto_2
    const-wide/high16 v6, 0x3ff0000000000000L    # 1.0

    cmpg-double v6, v2, v6

    if-gtz v6, :cond_3

    iget-object v6, v1, Lbcu;->k:Lbco;

    .line 16
    invoke-static {v2, v3, v4, v6}, Lbbx;->d(DLbco;Lbco;)Z

    move-result v6

    if-eqz v6, :cond_4

    iget-object v6, v1, Lbcu;->m:Lbco;

    .line 17
    invoke-static {v2, v3, v5, v6}, Lbbx;->d(DLbco;Lbco;)Z

    move-result v6

    if-eqz v6, :cond_4

    const-wide v6, 0x3f70101010101010L    # 0.00392156862745098

    add-double/2addr v2, v6

    goto :goto_2

    :cond_3
    move/from16 v10, p9

    goto :goto_3

    :cond_4
    move v10, v11

    .line 18
    :goto_3
    iput-boolean v10, v0, Lbcu;->p:Z

    return-void

    .line 19
    :cond_5
    new-instance v0, Ljava/lang/IllegalArgumentException;

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "Invalid range: min="

    .line 20
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, v6}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    const-string v2, ", max="

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    const-string v2, "; min must be strictly < max"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    .line 21
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
.end method


# virtual methods
.method public final a(I)F
    .locals 0

    .line 1
    iget p0, p0, Lbcu;->f:F

    .line 2
    .line 3
    return p0
.end method

.method public final b(I)F
    .locals 0

    .line 1
    iget p0, p0, Lbcu;->e:F

    .line 2
    .line 3
    return p0
.end method

.method public final c(FFF)F
    .locals 3

    .line 1
    iget-object v0, p0, Lbcu;->n:Lbco;

    .line 2
    .line 3
    float-to-double v1, p1

    .line 4
    invoke-interface {v0, v1, v2}, Lbco;->a(D)D

    .line 5
    .line 6
    .line 7
    move-result-wide v1

    .line 8
    double-to-float p1, v1

    .line 9
    float-to-double v1, p2

    .line 10
    invoke-interface {v0, v1, v2}, Lbco;->a(D)D

    .line 11
    .line 12
    .line 13
    move-result-wide v1

    .line 14
    double-to-float p2, v1

    .line 15
    float-to-double v1, p3

    .line 16
    invoke-interface {v0, v1, v2}, Lbco;->a(D)D

    .line 17
    .line 18
    .line 19
    move-result-wide v0

    .line 20
    double-to-float p3, v0

    .line 21
    iget-object p0, p0, Lbcu;->i:[F

    .line 22
    .line 23
    const/4 v0, 0x2

    .line 24
    aget v0, p0, v0

    .line 25
    .line 26
    mul-float/2addr v0, p1

    .line 27
    const/4 p1, 0x5

    .line 28
    aget p1, p0, p1

    .line 29
    .line 30
    mul-float/2addr p1, p2

    .line 31
    const/16 p2, 0x8

    .line 32
    .line 33
    aget p0, p0, p2

    .line 34
    .line 35
    mul-float/2addr p0, p3

    .line 36
    add-float/2addr v0, p1

    .line 37
    add-float/2addr v0, p0

    .line 38
    return v0
.end method

.method public final d(FFF)J
    .locals 4

    .line 1
    iget-object v0, p0, Lbcu;->n:Lbco;

    .line 2
    .line 3
    float-to-double v1, p1

    .line 4
    invoke-interface {v0, v1, v2}, Lbco;->a(D)D

    .line 5
    .line 6
    .line 7
    move-result-wide v1

    .line 8
    double-to-float p1, v1

    .line 9
    float-to-double v1, p2

    .line 10
    invoke-interface {v0, v1, v2}, Lbco;->a(D)D

    .line 11
    .line 12
    .line 13
    move-result-wide v1

    .line 14
    double-to-float p2, v1

    .line 15
    float-to-double v1, p3

    .line 16
    invoke-interface {v0, v1, v2}, Lbco;->a(D)D

    .line 17
    .line 18
    .line 19
    move-result-wide v0

    .line 20
    double-to-float p3, v0

    .line 21
    iget-object p0, p0, Lbcu;->i:[F

    .line 22
    .line 23
    array-length v0, p0

    .line 24
    const/4 v0, 0x0

    .line 25
    aget v0, p0, v0

    .line 26
    .line 27
    mul-float/2addr v0, p1

    .line 28
    const/4 v1, 0x3

    .line 29
    aget v1, p0, v1

    .line 30
    .line 31
    mul-float/2addr v1, p2

    .line 32
    const/4 v2, 0x6

    .line 33
    aget v2, p0, v2

    .line 34
    .line 35
    mul-float/2addr v2, p3

    .line 36
    const/4 v3, 0x1

    .line 37
    aget v3, p0, v3

    .line 38
    .line 39
    mul-float/2addr v3, p1

    .line 40
    const/4 p1, 0x4

    .line 41
    aget p1, p0, p1

    .line 42
    .line 43
    mul-float/2addr p1, p2

    .line 44
    const/4 p2, 0x7

    .line 45
    aget p0, p0, p2

    .line 46
    .line 47
    mul-float/2addr p0, p3

    .line 48
    add-float/2addr v0, v1

    .line 49
    add-float/2addr v0, v2

    .line 50
    invoke-static {v0}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 51
    .line 52
    .line 53
    move-result p2

    .line 54
    int-to-long p2, p2

    .line 55
    add-float/2addr v3, p1

    .line 56
    add-float/2addr v3, p0

    .line 57
    invoke-static {v3}, Ljava/lang/Float;->floatToRawIntBits(F)I

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    int-to-long p0, p0

    .line 62
    const/16 v0, 0x20

    .line 63
    .line 64
    shl-long/2addr p2, v0

    .line 65
    const-wide v0, 0xffffffffL

    .line 66
    .line 67
    .line 68
    .line 69
    .line 70
    and-long/2addr p0, v0

    .line 71
    or-long/2addr p2, p0

    .line 72
    return-wide p2
.end method

.method public final e(FFFFLbch;)J
    .locals 8

    .line 1
    iget-object v0, p0, Lbcu;->j:[F

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    aget v1, v0, v1

    .line 5
    .line 6
    mul-float/2addr v1, p1

    .line 7
    const/4 v2, 0x3

    .line 8
    aget v2, v0, v2

    .line 9
    .line 10
    mul-float/2addr v2, p2

    .line 11
    const/4 v3, 0x6

    .line 12
    aget v3, v0, v3

    .line 13
    .line 14
    mul-float/2addr v3, p3

    .line 15
    const/4 v4, 0x1

    .line 16
    aget v4, v0, v4

    .line 17
    .line 18
    mul-float/2addr v4, p1

    .line 19
    const/4 v5, 0x4

    .line 20
    aget v5, v0, v5

    .line 21
    .line 22
    mul-float/2addr v5, p2

    .line 23
    const/4 v6, 0x7

    .line 24
    aget v6, v0, v6

    .line 25
    .line 26
    mul-float/2addr v6, p3

    .line 27
    const/4 v7, 0x2

    .line 28
    aget v7, v0, v7

    .line 29
    .line 30
    mul-float/2addr v7, p1

    .line 31
    const/4 p1, 0x5

    .line 32
    aget p1, v0, p1

    .line 33
    .line 34
    mul-float/2addr p1, p2

    .line 35
    const/16 p2, 0x8

    .line 36
    .line 37
    aget p2, v0, p2

    .line 38
    .line 39
    mul-float/2addr p2, p3

    .line 40
    add-float/2addr v1, v2

    .line 41
    add-float/2addr v1, v3

    .line 42
    iget-object p0, p0, Lbcu;->l:Lbco;

    .line 43
    .line 44
    float-to-double v0, v1

    .line 45
    invoke-interface {p0, v0, v1}, Lbco;->a(D)D

    .line 46
    .line 47
    .line 48
    move-result-wide v0

    .line 49
    double-to-float p3, v0

    .line 50
    add-float/2addr v4, v5

    .line 51
    add-float/2addr v4, v6

    .line 52
    float-to-double v0, v4

    .line 53
    invoke-interface {p0, v0, v1}, Lbco;->a(D)D

    .line 54
    .line 55
    .line 56
    move-result-wide v0

    .line 57
    double-to-float v0, v0

    .line 58
    add-float/2addr v7, p1

    .line 59
    add-float/2addr v7, p2

    .line 60
    float-to-double p1, v7

    .line 61
    invoke-interface {p0, p1, p2}, Lbco;->a(D)D

    .line 62
    .line 63
    .line 64
    move-result-wide p0

    .line 65
    double-to-float p0, p0

    .line 66
    invoke-static {p3, v0, p0, p4, p5}, Lbjl;->B(FFFFLbch;)J

    .line 67
    .line 68
    .line 69
    move-result-wide p0

    .line 70
    return-wide p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_2

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p1, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    if-ne v2, v3, :cond_1

    .line 16
    .line 17
    invoke-super {p0, p1}, Lbch;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    if-eqz v2, :cond_1

    .line 22
    .line 23
    check-cast p1, Lbcu;

    .line 24
    .line 25
    iget v2, p1, Lbcu;->e:F

    .line 26
    .line 27
    iget v3, p0, Lbcu;->e:F

    .line 28
    .line 29
    invoke-static {v2, v3}, Ljava/lang/Float;->compare(FF)I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-nez v2, :cond_1

    .line 34
    .line 35
    iget v2, p1, Lbcu;->f:F

    .line 36
    .line 37
    iget v3, p0, Lbcu;->f:F

    .line 38
    .line 39
    invoke-static {v2, v3}, Ljava/lang/Float;->compare(FF)I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-nez v2, :cond_1

    .line 44
    .line 45
    iget-object v2, p0, Lbcu;->d:Lbcw;

    .line 46
    .line 47
    iget-object v3, p1, Lbcu;->d:Lbcw;

    .line 48
    .line 49
    invoke-static {v2, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-eqz v2, :cond_1

    .line 54
    .line 55
    iget-object v2, p0, Lbcu;->h:[F

    .line 56
    .line 57
    iget-object v3, p1, Lbcu;->h:[F

    .line 58
    .line 59
    invoke-static {v2, v3}, Ljava/util/Arrays;->equals([F[F)Z

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    if-eqz v2, :cond_1

    .line 64
    .line 65
    iget-object v2, p0, Lbcu;->g:Lbcv;

    .line 66
    .line 67
    if-eqz v2, :cond_0

    .line 68
    .line 69
    iget-object p0, p1, Lbcu;->g:Lbcv;

    .line 70
    .line 71
    invoke-static {v2, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    goto :goto_0

    .line 76
    :cond_0
    iget-object v2, p1, Lbcu;->g:Lbcv;

    .line 77
    .line 78
    if-eqz v2, :cond_2

    .line 79
    .line 80
    iget-object v0, p0, Lbcu;->k:Lbco;

    .line 81
    .line 82
    iget-object v2, p1, Lbcu;->k:Lbco;

    .line 83
    .line 84
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 85
    .line 86
    .line 87
    move-result v0

    .line 88
    if-eqz v0, :cond_1

    .line 89
    .line 90
    iget-object p0, p0, Lbcu;->m:Lbco;

    .line 91
    .line 92
    iget-object p1, p1, Lbcu;->m:Lbco;

    .line 93
    .line 94
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    goto :goto_0

    .line 99
    :cond_1
    move v0, v1

    .line 100
    :cond_2
    :goto_0
    return v0
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lbcu;->p:Z

    .line 2
    .line 3
    return p0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    invoke-super {p0}, Lbch;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    mul-int/lit8 v0, v0, 0x1f

    .line 6
    .line 7
    iget-object v1, p0, Lbcu;->d:Lbcw;

    .line 8
    .line 9
    invoke-virtual {v1}, Lbcw;->hashCode()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    add-int/2addr v0, v1

    .line 14
    iget-object v1, p0, Lbcu;->h:[F

    .line 15
    .line 16
    mul-int/lit8 v0, v0, 0x1f

    .line 17
    .line 18
    invoke-static {v1}, Ljava/util/Arrays;->hashCode([F)I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    add-int/2addr v0, v1

    .line 23
    iget v1, p0, Lbcu;->e:F

    .line 24
    .line 25
    const/4 v2, 0x0

    .line 26
    cmpg-float v3, v1, v2

    .line 27
    .line 28
    const/4 v4, 0x0

    .line 29
    if-nez v3, :cond_0

    .line 30
    .line 31
    move v1, v4

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    :goto_0
    mul-int/lit8 v0, v0, 0x1f

    .line 38
    .line 39
    add-int/2addr v0, v1

    .line 40
    mul-int/lit8 v0, v0, 0x1f

    .line 41
    .line 42
    iget v1, p0, Lbcu;->f:F

    .line 43
    .line 44
    cmpg-float v2, v1, v2

    .line 45
    .line 46
    if-nez v2, :cond_1

    .line 47
    .line 48
    move v1, v4

    .line 49
    goto :goto_1

    .line 50
    :cond_1
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    :goto_1
    add-int/2addr v0, v1

    .line 55
    mul-int/lit8 v0, v0, 0x1f

    .line 56
    .line 57
    iget-object v1, p0, Lbcu;->g:Lbcv;

    .line 58
    .line 59
    if-eqz v1, :cond_2

    .line 60
    .line 61
    invoke-virtual {v1}, Lbcv;->hashCode()I

    .line 62
    .line 63
    .line 64
    move-result v4

    .line 65
    :cond_2
    add-int/2addr v0, v4

    .line 66
    if-nez v1, :cond_3

    .line 67
    .line 68
    mul-int/lit8 v0, v0, 0x1f

    .line 69
    .line 70
    iget-object v1, p0, Lbcu;->k:Lbco;

    .line 71
    .line 72
    invoke-virtual {v1}, Ljava/lang/Object;->hashCode()I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    add-int/2addr v0, v1

    .line 77
    mul-int/lit8 v0, v0, 0x1f

    .line 78
    .line 79
    iget-object p0, p0, Lbcu;->m:Lbco;

    .line 80
    .line 81
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    add-int/2addr v0, p0

    .line 86
    :cond_3
    return v0
.end method
