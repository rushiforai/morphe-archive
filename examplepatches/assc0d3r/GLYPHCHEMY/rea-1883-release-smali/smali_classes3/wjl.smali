.class public final Lwjl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Lwjk;


# instance fields
.field public final b:Ljava/lang/String;

.field public final c:F

.field public final d:I

.field public final e:F

.field public final f:F

.field public final g:F

.field public final h:F

.field public final i:F

.field public final j:F

.field public final k:F

.field public final l:F

.field public final m:F

.field public final n:F

.field public final o:Lwju;

.field private final p:Z

.field private final q:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget v0, Lwju;->a:I

    .line 2
    .line 3
    sget-object v0, Lwjk;->a:Lwjk;

    .line 4
    .line 5
    sput-object v0, Lwjl;->a:Lwjk;

    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>()V
    .locals 15

    .line 48
    sget v3, Lwju;->a:I

    const/high16 v13, 0x3f800000    # 1.0f

    sget-object v14, Lwju;->b:Lwju;

    .line 49
    const-string v1, "return blurredSdfMask;"

    const/high16 v2, 0x3f800000    # 1.0f

    const/4 v4, 0x0

    const v5, 0x3ca3d70a    # 0.02f

    const/high16 v6, 0x40400000    # 3.0f

    const/high16 v7, 0x41200000    # 10.0f

    const/high16 v8, 0x426c0000    # 59.0f

    const/high16 v10, 0x40600000    # 3.5f

    const v11, 0x3df5c28f    # 0.12f

    const v12, -0x4270a3d7    # -0.07f

    move v9, v8

    move-object v0, p0

    invoke-direct/range {v0 .. v14}, Lwjl;-><init>(Ljava/lang/String;FIFFFFFFFFFFLwju;)V

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;FIFFFFFFFFFFLwju;)V
    .locals 1

    .line 1
    const-string v0, "mask"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "internalDotsConfig"

    .line 7
    .line 8
    invoke-static {p14, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lwjl;->b:Ljava/lang/String;

    .line 15
    .line 16
    iput p2, p0, Lwjl;->c:F

    .line 17
    .line 18
    iput p3, p0, Lwjl;->d:I

    .line 19
    .line 20
    iput p4, p0, Lwjl;->e:F

    .line 21
    .line 22
    iput p5, p0, Lwjl;->f:F

    .line 23
    .line 24
    iput p6, p0, Lwjl;->g:F

    .line 25
    .line 26
    iput p7, p0, Lwjl;->h:F

    .line 27
    .line 28
    iput p8, p0, Lwjl;->i:F

    .line 29
    .line 30
    iput p9, p0, Lwjl;->j:F

    .line 31
    .line 32
    iput p10, p0, Lwjl;->k:F

    .line 33
    .line 34
    iput p11, p0, Lwjl;->l:F

    .line 35
    .line 36
    iput p12, p0, Lwjl;->m:F

    .line 37
    .line 38
    iput p13, p0, Lwjl;->n:F

    .line 39
    .line 40
    const/4 p1, 0x0

    .line 41
    iput-boolean p1, p0, Lwjl;->p:Z

    .line 42
    .line 43
    iput-boolean p1, p0, Lwjl;->q:Z

    .line 44
    .line 45
    iput-object p14, p0, Lwjl;->o:Lwju;

    .line 46
    .line 47
    return-void
.end method

.method public synthetic constructor <init>([B)V
    .locals 15

    .line 50
    sget v3, Lwju;->a:I

    sget-object v0, Lwjl;->a:Lwjk;

    const-string v1, "deviceType"

    .line 51
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    invoke-static {v0}, Lwhw;->h(Lwjk;)Lwju;

    move-result-object v14

    const v12, -0x4270a3d7    # -0.07f

    const/high16 v13, 0x3f800000    # 1.0f

    .line 53
    const-string v1, "return blurredSdfMask;"

    const/high16 v2, 0x3f800000    # 1.0f

    const/4 v4, 0x0

    const v5, 0x3ca3d70a    # 0.02f

    const/high16 v6, 0x40400000    # 3.0f

    const/high16 v7, 0x41200000    # 10.0f

    const/high16 v8, 0x426c0000    # 59.0f

    const/high16 v10, 0x40600000    # 3.5f

    const v11, 0x3df5c28f    # 0.12f

    move v9, v8

    move-object v0, p0

    invoke-direct/range {v0 .. v14}, Lwjl;-><init>(Ljava/lang/String;FIFFFFFFFFFFLwju;)V

    return-void
.end method

.method public static synthetic a(Lwjl;FIFI)Lwjl;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p4

    .line 4
    .line 5
    and-int/lit8 v2, v1, 0x1

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    iget-object v2, v0, Lwjl;->b:Ljava/lang/String;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v2, 0x0

    .line 13
    :goto_0
    and-int/lit8 v3, v1, 0x2

    .line 14
    .line 15
    if-eqz v3, :cond_1

    .line 16
    .line 17
    iget v3, v0, Lwjl;->c:F

    .line 18
    .line 19
    goto :goto_1

    .line 20
    :cond_1
    move/from16 v3, p1

    .line 21
    .line 22
    :goto_1
    and-int/lit8 v4, v1, 0x4

    .line 23
    .line 24
    if-eqz v4, :cond_2

    .line 25
    .line 26
    iget v4, v0, Lwjl;->d:I

    .line 27
    .line 28
    goto :goto_2

    .line 29
    :cond_2
    move/from16 v4, p2

    .line 30
    .line 31
    :goto_2
    and-int/lit8 v5, v1, 0x8

    .line 32
    .line 33
    const/4 v6, 0x0

    .line 34
    if-eqz v5, :cond_3

    .line 35
    .line 36
    iget v5, v0, Lwjl;->e:F

    .line 37
    .line 38
    goto :goto_3

    .line 39
    :cond_3
    move v5, v6

    .line 40
    :goto_3
    and-int/lit8 v7, v1, 0x10

    .line 41
    .line 42
    if-eqz v7, :cond_4

    .line 43
    .line 44
    iget v7, v0, Lwjl;->f:F

    .line 45
    .line 46
    goto :goto_4

    .line 47
    :cond_4
    move v7, v6

    .line 48
    :goto_4
    and-int/lit8 v8, v1, 0x20

    .line 49
    .line 50
    if-eqz v8, :cond_5

    .line 51
    .line 52
    iget v8, v0, Lwjl;->g:F

    .line 53
    .line 54
    goto :goto_5

    .line 55
    :cond_5
    move v8, v6

    .line 56
    :goto_5
    and-int/lit8 v9, v1, 0x40

    .line 57
    .line 58
    if-eqz v9, :cond_6

    .line 59
    .line 60
    iget v9, v0, Lwjl;->h:F

    .line 61
    .line 62
    goto :goto_6

    .line 63
    :cond_6
    move v9, v6

    .line 64
    :goto_6
    and-int/lit16 v10, v1, 0x80

    .line 65
    .line 66
    if-eqz v10, :cond_7

    .line 67
    .line 68
    iget v10, v0, Lwjl;->i:F

    .line 69
    .line 70
    goto :goto_7

    .line 71
    :cond_7
    move v10, v6

    .line 72
    :goto_7
    and-int/lit16 v11, v1, 0x100

    .line 73
    .line 74
    if-eqz v11, :cond_8

    .line 75
    .line 76
    iget v11, v0, Lwjl;->j:F

    .line 77
    .line 78
    goto :goto_8

    .line 79
    :cond_8
    move v11, v6

    .line 80
    :goto_8
    and-int/lit16 v12, v1, 0x200

    .line 81
    .line 82
    if-eqz v12, :cond_9

    .line 83
    .line 84
    iget v12, v0, Lwjl;->k:F

    .line 85
    .line 86
    goto :goto_9

    .line 87
    :cond_9
    move v12, v6

    .line 88
    :goto_9
    and-int/lit16 v13, v1, 0x400

    .line 89
    .line 90
    if-eqz v13, :cond_a

    .line 91
    .line 92
    iget v13, v0, Lwjl;->l:F

    .line 93
    .line 94
    goto :goto_a

    .line 95
    :cond_a
    move/from16 v13, p3

    .line 96
    .line 97
    :goto_a
    and-int/lit16 v1, v1, 0x800

    .line 98
    .line 99
    if-eqz v1, :cond_b

    .line 100
    .line 101
    iget v6, v0, Lwjl;->m:F

    .line 102
    .line 103
    :cond_b
    move v1, v3

    .line 104
    move v3, v4

    .line 105
    move v4, v5

    .line 106
    move v5, v7

    .line 107
    move v7, v9

    .line 108
    move v9, v11

    .line 109
    move v11, v13

    .line 110
    iget v13, v0, Lwjl;->n:F

    .line 111
    .line 112
    iget-object v14, v0, Lwjl;->o:Lwju;

    .line 113
    .line 114
    const-string v0, "mask"

    .line 115
    .line 116
    invoke-static {v2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    const-string v0, "internalDotsConfig"

    .line 120
    .line 121
    invoke-static {v14, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    new-instance v0, Lwjl;

    .line 125
    .line 126
    move-object v15, v2

    .line 127
    move v2, v1

    .line 128
    move-object v1, v15

    .line 129
    move v15, v12

    .line 130
    move v12, v6

    .line 131
    move v6, v8

    .line 132
    move v8, v10

    .line 133
    move v10, v15

    .line 134
    invoke-direct/range {v0 .. v14}, Lwjl;-><init>(Ljava/lang/String;FIFFFFFFFFFFLwju;)V

    .line 135
    .line 136
    .line 137
    return-object v0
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
    instance-of v1, p1, Lwjl;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lwjl;

    .line 10
    .line 11
    iget-object v1, p0, Lwjl;->b:Ljava/lang/String;

    .line 12
    .line 13
    iget-object v3, p1, Lwjl;->b:Ljava/lang/String;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget v1, p0, Lwjl;->c:F

    .line 22
    .line 23
    iget v3, p1, Lwjl;->c:F

    .line 24
    .line 25
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    iget v1, p0, Lwjl;->d:I

    .line 32
    .line 33
    iget v3, p1, Lwjl;->d:I

    .line 34
    .line 35
    if-ne v1, v3, :cond_0

    .line 36
    .line 37
    iget v1, p0, Lwjl;->e:F

    .line 38
    .line 39
    iget v3, p1, Lwjl;->e:F

    .line 40
    .line 41
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    if-nez v1, :cond_0

    .line 46
    .line 47
    iget v1, p0, Lwjl;->f:F

    .line 48
    .line 49
    iget v3, p1, Lwjl;->f:F

    .line 50
    .line 51
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 52
    .line 53
    .line 54
    move-result v1

    .line 55
    if-nez v1, :cond_0

    .line 56
    .line 57
    iget v1, p0, Lwjl;->g:F

    .line 58
    .line 59
    iget v3, p1, Lwjl;->g:F

    .line 60
    .line 61
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    if-nez v1, :cond_0

    .line 66
    .line 67
    iget v1, p0, Lwjl;->h:F

    .line 68
    .line 69
    iget v3, p1, Lwjl;->h:F

    .line 70
    .line 71
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-nez v1, :cond_0

    .line 76
    .line 77
    iget v1, p0, Lwjl;->i:F

    .line 78
    .line 79
    iget v3, p1, Lwjl;->i:F

    .line 80
    .line 81
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    if-nez v1, :cond_0

    .line 86
    .line 87
    iget v1, p0, Lwjl;->j:F

    .line 88
    .line 89
    iget v3, p1, Lwjl;->j:F

    .line 90
    .line 91
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 92
    .line 93
    .line 94
    move-result v1

    .line 95
    if-nez v1, :cond_0

    .line 96
    .line 97
    iget v1, p0, Lwjl;->k:F

    .line 98
    .line 99
    iget v3, p1, Lwjl;->k:F

    .line 100
    .line 101
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 102
    .line 103
    .line 104
    move-result v1

    .line 105
    if-nez v1, :cond_0

    .line 106
    .line 107
    iget v1, p0, Lwjl;->l:F

    .line 108
    .line 109
    iget v3, p1, Lwjl;->l:F

    .line 110
    .line 111
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 112
    .line 113
    .line 114
    move-result v1

    .line 115
    if-nez v1, :cond_0

    .line 116
    .line 117
    iget v1, p0, Lwjl;->m:F

    .line 118
    .line 119
    iget v3, p1, Lwjl;->m:F

    .line 120
    .line 121
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 122
    .line 123
    .line 124
    move-result v1

    .line 125
    if-nez v1, :cond_0

    .line 126
    .line 127
    iget v1, p0, Lwjl;->n:F

    .line 128
    .line 129
    iget v3, p1, Lwjl;->n:F

    .line 130
    .line 131
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 132
    .line 133
    .line 134
    move-result v1

    .line 135
    if-nez v1, :cond_0

    .line 136
    .line 137
    iget-boolean v1, p1, Lwjl;->p:Z

    .line 138
    .line 139
    iget-boolean v1, p1, Lwjl;->q:Z

    .line 140
    .line 141
    iget-object p0, p0, Lwjl;->o:Lwju;

    .line 142
    .line 143
    iget-object p1, p1, Lwjl;->o:Lwju;

    .line 144
    .line 145
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    move-result p0

    .line 149
    if-nez p0, :cond_1

    .line 150
    .line 151
    :cond_0
    move v0, v2

    .line 152
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 3

    .line 1
    iget-object v0, p0, Lwjl;->b:Ljava/lang/String;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget v1, p0, Lwjl;->c:F

    .line 10
    .line 11
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    add-int/2addr v0, v1

    .line 16
    iget v1, p0, Lwjl;->e:F

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    iget v2, p0, Lwjl;->d:I

    .line 21
    .line 22
    add-int/2addr v0, v2

    .line 23
    mul-int/lit8 v0, v0, 0x1f

    .line 24
    .line 25
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    add-int/2addr v0, v1

    .line 30
    iget v1, p0, Lwjl;->f:F

    .line 31
    .line 32
    mul-int/lit8 v0, v0, 0x1f

    .line 33
    .line 34
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    add-int/2addr v0, v1

    .line 39
    iget v1, p0, Lwjl;->g:F

    .line 40
    .line 41
    mul-int/lit8 v0, v0, 0x1f

    .line 42
    .line 43
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    add-int/2addr v0, v1

    .line 48
    iget v1, p0, Lwjl;->h:F

    .line 49
    .line 50
    mul-int/lit8 v0, v0, 0x1f

    .line 51
    .line 52
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    add-int/2addr v0, v1

    .line 57
    iget v1, p0, Lwjl;->i:F

    .line 58
    .line 59
    mul-int/lit8 v0, v0, 0x1f

    .line 60
    .line 61
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    add-int/2addr v0, v1

    .line 66
    iget v1, p0, Lwjl;->j:F

    .line 67
    .line 68
    mul-int/lit8 v0, v0, 0x1f

    .line 69
    .line 70
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    add-int/2addr v0, v1

    .line 75
    iget v1, p0, Lwjl;->k:F

    .line 76
    .line 77
    mul-int/lit8 v0, v0, 0x1f

    .line 78
    .line 79
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 80
    .line 81
    .line 82
    move-result v1

    .line 83
    add-int/2addr v0, v1

    .line 84
    iget v1, p0, Lwjl;->l:F

    .line 85
    .line 86
    mul-int/lit8 v0, v0, 0x1f

    .line 87
    .line 88
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    add-int/2addr v0, v1

    .line 93
    iget v1, p0, Lwjl;->m:F

    .line 94
    .line 95
    mul-int/lit8 v0, v0, 0x1f

    .line 96
    .line 97
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 98
    .line 99
    .line 100
    move-result v1

    .line 101
    add-int/2addr v0, v1

    .line 102
    iget v1, p0, Lwjl;->n:F

    .line 103
    .line 104
    mul-int/lit8 v0, v0, 0x1f

    .line 105
    .line 106
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 107
    .line 108
    .line 109
    move-result v1

    .line 110
    add-int/2addr v0, v1

    .line 111
    mul-int/lit8 v0, v0, 0x1f

    .line 112
    .line 113
    add-int/lit16 v0, v0, 0x4d5

    .line 114
    .line 115
    mul-int/lit8 v0, v0, 0x1f

    .line 116
    .line 117
    iget-object p0, p0, Lwjl;->o:Lwju;

    .line 118
    .line 119
    add-int/lit16 v0, v0, 0x4d5

    .line 120
    .line 121
    mul-int/lit8 v0, v0, 0x1f

    .line 122
    .line 123
    invoke-virtual {p0}, Lwju;->hashCode()I

    .line 124
    .line 125
    .line 126
    move-result p0

    .line 127
    add-int/2addr v0, p0

    .line 128
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 15

    .line 1
    iget-object v0, p0, Lwjl;->b:Ljava/lang/String;

    .line 2
    .line 3
    const-string v1, "return 1;"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    const-string v0, "None"

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const-string v1, "return blurredSdfMask;"

    .line 15
    .line 16
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_1

    .line 21
    .line 22
    const-string v0, "Panel"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    const-string v1, "return smoothstep(100,-100,p.y)*saturate(calculatePulse()*2);"

    .line 26
    .line 27
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    const-string v0, "Loader"

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_2
    const-string v0, "Unknown"

    .line 37
    .line 38
    :goto_0
    iget v1, p0, Lwjl;->c:F

    .line 39
    .line 40
    iget v2, p0, Lwjl;->d:I

    .line 41
    .line 42
    iget v3, p0, Lwjl;->e:F

    .line 43
    .line 44
    iget v4, p0, Lwjl;->f:F

    .line 45
    .line 46
    iget v5, p0, Lwjl;->g:F

    .line 47
    .line 48
    iget v6, p0, Lwjl;->h:F

    .line 49
    .line 50
    iget v7, p0, Lwjl;->i:F

    .line 51
    .line 52
    iget v8, p0, Lwjl;->j:F

    .line 53
    .line 54
    iget v9, p0, Lwjl;->k:F

    .line 55
    .line 56
    iget v10, p0, Lwjl;->l:F

    .line 57
    .line 58
    iget v11, p0, Lwjl;->m:F

    .line 59
    .line 60
    iget v12, p0, Lwjl;->n:F

    .line 61
    .line 62
    iget-object p0, p0, Lwjl;->o:Lwju;

    .line 63
    .line 64
    new-instance v13, Ljava/lang/StringBuilder;

    .line 65
    .line 66
    const-string v14, "DotsConfig(mask="

    .line 67
    .line 68
    invoke-direct {v13, v14}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    const-string v0, ", alpha="

    .line 75
    .line 76
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    invoke-virtual {v13, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    const-string v0, ", color="

    .line 83
    .line 84
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    invoke-virtual {v13, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 88
    .line 89
    .line 90
    const-string v0, ", yFractGradientWeight="

    .line 91
    .line 92
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v13, v3}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    const-string v0, ", waveFrequency="

    .line 99
    .line 100
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    invoke-virtual {v13, v4}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    const-string v0, ", waveAmplitude="

    .line 107
    .line 108
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {v13, v5}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    const-string v0, ", waveSpeed="

    .line 115
    .line 116
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    invoke-virtual {v13, v6}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    const-string v0, ", maskInnerStrokeWidth="

    .line 123
    .line 124
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 125
    .line 126
    .line 127
    invoke-virtual {v13, v7}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    const-string v0, ", maskOuterStrokeWidth="

    .line 131
    .line 132
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 133
    .line 134
    .line 135
    invoke-virtual {v13, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    const-string v0, ", gridSize="

    .line 139
    .line 140
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    invoke-virtual {v13, v9}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    const-string v0, ", maxRadius="

    .line 147
    .line 148
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    invoke-virtual {v13, v10}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    const-string v0, ", minRadius="

    .line 155
    .line 156
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    invoke-virtual {v13, v11}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    const-string v0, ", hdrBoost="

    .line 163
    .line 164
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    invoke-virtual {v13, v12}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 168
    .line 169
    .line 170
    const-string v0, ", antiAlias=false, showMaskOnly=false, internalDotsConfig="

    .line 171
    .line 172
    invoke-virtual {v13, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    invoke-virtual {v13, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    const/16 p0, 0x29

    .line 179
    .line 180
    invoke-virtual {v13, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    invoke-virtual {v13}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    return-object p0
.end method
