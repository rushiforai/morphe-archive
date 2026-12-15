.class public final Lwjx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/List;

.field public final b:F

.field public final c:F

.field public final d:F

.field public final e:F

.field public final f:F

.field public final g:F

.field public final h:F

.field public final i:F

.field public final j:Lbaw;

.field public final k:F

.field public final l:F

.field public final m:Lvbh;

.field private final n:Ljava/lang/Float;

.field private final o:Ljava/lang/Float;

.field private final p:Z


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 97
    const/4 v0, 0x0

    invoke-direct {p0, v0}, Lwjx;-><init>([B)V

    return-void
.end method

.method public constructor <init>(Ljava/util/List;FFLvbh;FFFFFFLbaw;FF)V
    .locals 1

    .line 96
    const-string v0, "shapes"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "rotationMorphSpring"

    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "yFloatCubicBezier"

    invoke-static {p11, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwjx;->a:Ljava/util/List;

    iput p2, p0, Lwjx;->b:F

    iput p3, p0, Lwjx;->c:F

    iput-object p4, p0, Lwjx;->m:Lvbh;

    iput p5, p0, Lwjx;->d:F

    iput p6, p0, Lwjx;->e:F

    iput p7, p0, Lwjx;->f:F

    iput p8, p0, Lwjx;->g:F

    iput p9, p0, Lwjx;->h:F

    iput p10, p0, Lwjx;->i:F

    iput-object p11, p0, Lwjx;->j:Lbaw;

    iput p12, p0, Lwjx;->k:F

    iput p13, p0, Lwjx;->l:F

    const/4 p1, 0x0

    iput-object p1, p0, Lwjx;->n:Ljava/lang/Float;

    iput-object p1, p0, Lwjx;->o:Ljava/lang/Float;

    const/4 p1, 0x0

    iput-boolean p1, p0, Lwjx;->p:Z

    return-void
.end method

.method public synthetic constructor <init>([B)V
    .locals 14

    .line 1
    const/4 p1, 0x4

    .line 2
    new-array p1, p1, [Lwkc;

    .line 3
    .line 4
    sget-object v0, Lwkc;->a:Ljava/lang/String;

    .line 5
    .line 6
    new-instance v1, Lwkc;

    .line 7
    .line 8
    invoke-direct {v1, v0}, Lwkc;-><init>(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    aput-object v1, p1, v0

    .line 13
    .line 14
    sget-object v0, Lwkc;->c:Ljava/lang/String;

    .line 15
    .line 16
    new-instance v1, Lwkc;

    .line 17
    .line 18
    invoke-direct {v1, v0}, Lwkc;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const/4 v0, 0x1

    .line 22
    aput-object v1, p1, v0

    .line 23
    .line 24
    sget-object v0, Lwkc;->d:Ljava/lang/String;

    .line 25
    .line 26
    new-instance v1, Lwkc;

    .line 27
    .line 28
    invoke-direct {v1, v0}, Lwkc;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const/4 v0, 0x2

    .line 32
    aput-object v1, p1, v0

    .line 33
    .line 34
    sget-object v0, Lwkc;->e:Ljava/lang/String;

    .line 35
    .line 36
    new-instance v1, Lwkc;

    .line 37
    .line 38
    invoke-direct {v1, v0}, Lwkc;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    const/4 v0, 0x3

    .line 42
    aput-object v1, p1, v0

    .line 43
    .line 44
    invoke-static {p1}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    new-instance v4, Lvbh;

    .line 49
    .line 50
    const/high16 p1, 0x3f000000    # 0.5f

    .line 51
    .line 52
    invoke-direct {v4, p1}, Lvbh;-><init>(F)V

    .line 53
    .line 54
    .line 55
    new-instance v11, Lbaw;

    .line 56
    .line 57
    const p1, 0x3e4ccccd    # 0.2f

    .line 58
    .line 59
    .line 60
    const/high16 v0, 0x3f800000    # 1.0f

    .line 61
    .line 62
    const v2, 0x3ecccccd    # 0.4f

    .line 63
    .line 64
    .line 65
    const/4 v3, 0x0

    .line 66
    invoke-direct {v11, v2, v3, p1, v0}, Lbaw;-><init>(FFFF)V

    .line 67
    .line 68
    .line 69
    const/high16 v12, 0x41d80000    # 27.0f

    .line 70
    .line 71
    const/high16 v13, 0x3f800000    # 1.0f

    .line 72
    .line 73
    const/high16 v2, 0x42b40000    # 90.0f

    .line 74
    .line 75
    const v3, 0x3e99999a    # 0.3f

    .line 76
    .line 77
    .line 78
    const v5, 0x3f933333    # 1.15f

    .line 79
    .line 80
    .line 81
    const/high16 v6, 0x43b40000    # 360.0f

    .line 82
    .line 83
    const/high16 v7, 0x41a00000    # 20.0f

    .line 84
    .line 85
    const/high16 v8, 0x40400000    # 3.0f

    .line 86
    .line 87
    const/high16 v9, 0x41b00000    # 22.0f

    .line 88
    .line 89
    const/high16 v10, 0x40200000    # 2.5f

    .line 90
    .line 91
    move-object v0, p0

    .line 92
    invoke-direct/range {v0 .. v13}, Lwjx;-><init>(Ljava/util/List;FFLvbh;FFFFFFLbaw;FF)V

    .line 93
    .line 94
    .line 95
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_2

    .line 3
    .line 4
    instance-of v1, p1, Lwjx;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lwjx;

    .line 10
    .line 11
    iget-object v1, p0, Lwjx;->a:Ljava/util/List;

    .line 12
    .line 13
    iget-object v3, p1, Lwjx;->a:Ljava/util/List;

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
    iget v1, p0, Lwjx;->b:F

    .line 22
    .line 23
    iget v3, p1, Lwjx;->b:F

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
    iget v1, p0, Lwjx;->c:F

    .line 32
    .line 33
    iget v3, p1, Lwjx;->c:F

    .line 34
    .line 35
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-nez v1, :cond_0

    .line 40
    .line 41
    iget-object v1, p0, Lwjx;->m:Lvbh;

    .line 42
    .line 43
    iget-object v3, p1, Lwjx;->m:Lvbh;

    .line 44
    .line 45
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_0

    .line 50
    .line 51
    iget v1, p0, Lwjx;->d:F

    .line 52
    .line 53
    iget v3, p1, Lwjx;->d:F

    .line 54
    .line 55
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    if-nez v1, :cond_0

    .line 60
    .line 61
    iget v1, p0, Lwjx;->e:F

    .line 62
    .line 63
    iget v3, p1, Lwjx;->e:F

    .line 64
    .line 65
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-nez v1, :cond_0

    .line 70
    .line 71
    iget v1, p0, Lwjx;->f:F

    .line 72
    .line 73
    iget v3, p1, Lwjx;->f:F

    .line 74
    .line 75
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 76
    .line 77
    .line 78
    move-result v1

    .line 79
    if-nez v1, :cond_0

    .line 80
    .line 81
    iget v1, p0, Lwjx;->g:F

    .line 82
    .line 83
    iget v3, p1, Lwjx;->g:F

    .line 84
    .line 85
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    if-nez v1, :cond_0

    .line 90
    .line 91
    iget v1, p0, Lwjx;->h:F

    .line 92
    .line 93
    iget v3, p1, Lwjx;->h:F

    .line 94
    .line 95
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-nez v1, :cond_0

    .line 100
    .line 101
    iget v1, p0, Lwjx;->i:F

    .line 102
    .line 103
    iget v3, p1, Lwjx;->i:F

    .line 104
    .line 105
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 106
    .line 107
    .line 108
    move-result v1

    .line 109
    if-nez v1, :cond_0

    .line 110
    .line 111
    iget-object v1, p0, Lwjx;->j:Lbaw;

    .line 112
    .line 113
    iget-object v3, p1, Lwjx;->j:Lbaw;

    .line 114
    .line 115
    invoke-static {v1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    if-eqz v1, :cond_0

    .line 120
    .line 121
    iget v1, p0, Lwjx;->k:F

    .line 122
    .line 123
    iget v3, p1, Lwjx;->k:F

    .line 124
    .line 125
    invoke-static {v1, v3}, Ljava/lang/Float;->compare(FF)I

    .line 126
    .line 127
    .line 128
    move-result v1

    .line 129
    if-nez v1, :cond_0

    .line 130
    .line 131
    iget p0, p0, Lwjx;->l:F

    .line 132
    .line 133
    iget v1, p1, Lwjx;->l:F

    .line 134
    .line 135
    invoke-static {p0, v1}, Ljava/lang/Float;->compare(FF)I

    .line 136
    .line 137
    .line 138
    move-result p0

    .line 139
    if-nez p0, :cond_0

    .line 140
    .line 141
    iget-object p0, p1, Lwjx;->n:Ljava/lang/Float;

    .line 142
    .line 143
    const/4 p0, 0x0

    .line 144
    invoke-static {p0, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 145
    .line 146
    .line 147
    move-result v1

    .line 148
    if-eqz v1, :cond_0

    .line 149
    .line 150
    iget-object v1, p1, Lwjx;->o:Ljava/lang/Float;

    .line 151
    .line 152
    invoke-static {p0, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    move-result p0

    .line 156
    if-nez p0, :cond_1

    .line 157
    .line 158
    :cond_0
    move v0, v2

    .line 159
    goto :goto_0

    .line 160
    :cond_1
    iget-boolean p0, p1, Lwjx;->p:Z

    .line 161
    .line 162
    :cond_2
    :goto_0
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Lwjx;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    mul-int/lit8 v0, v0, 0x1f

    .line 8
    .line 9
    iget v1, p0, Lwjx;->b:F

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
    iget v1, p0, Lwjx;->c:F

    .line 17
    .line 18
    mul-int/lit8 v0, v0, 0x1f

    .line 19
    .line 20
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    add-int/2addr v0, v1

    .line 25
    iget-object v1, p0, Lwjx;->m:Lvbh;

    .line 26
    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    invoke-virtual {v1}, Lvbh;->hashCode()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    add-int/2addr v0, v1

    .line 34
    iget v1, p0, Lwjx;->d:F

    .line 35
    .line 36
    mul-int/lit8 v0, v0, 0x1f

    .line 37
    .line 38
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    add-int/2addr v0, v1

    .line 43
    iget v1, p0, Lwjx;->e:F

    .line 44
    .line 45
    mul-int/lit8 v0, v0, 0x1f

    .line 46
    .line 47
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    add-int/2addr v0, v1

    .line 52
    iget v1, p0, Lwjx;->f:F

    .line 53
    .line 54
    mul-int/lit8 v0, v0, 0x1f

    .line 55
    .line 56
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    add-int/2addr v0, v1

    .line 61
    iget v1, p0, Lwjx;->g:F

    .line 62
    .line 63
    mul-int/lit8 v0, v0, 0x1f

    .line 64
    .line 65
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    add-int/2addr v0, v1

    .line 70
    iget v1, p0, Lwjx;->h:F

    .line 71
    .line 72
    mul-int/lit8 v0, v0, 0x1f

    .line 73
    .line 74
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    add-int/2addr v0, v1

    .line 79
    iget v1, p0, Lwjx;->i:F

    .line 80
    .line 81
    mul-int/lit8 v0, v0, 0x1f

    .line 82
    .line 83
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 84
    .line 85
    .line 86
    move-result v1

    .line 87
    add-int/2addr v0, v1

    .line 88
    iget-object v1, p0, Lwjx;->j:Lbaw;

    .line 89
    .line 90
    mul-int/lit8 v0, v0, 0x1f

    .line 91
    .line 92
    invoke-virtual {v1}, Lbaw;->hashCode()I

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    add-int/2addr v0, v1

    .line 97
    iget v1, p0, Lwjx;->k:F

    .line 98
    .line 99
    mul-int/lit8 v0, v0, 0x1f

    .line 100
    .line 101
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 102
    .line 103
    .line 104
    move-result v1

    .line 105
    add-int/2addr v0, v1

    .line 106
    iget p0, p0, Lwjx;->l:F

    .line 107
    .line 108
    mul-int/lit8 v0, v0, 0x1f

    .line 109
    .line 110
    invoke-static {p0}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 111
    .line 112
    .line 113
    move-result p0

    .line 114
    add-int/2addr v0, p0

    .line 115
    mul-int/lit16 v0, v0, 0x745f

    .line 116
    .line 117
    add-int/lit16 v0, v0, 0x4d5

    .line 118
    .line 119
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "LoaderConfig(shapes="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lwjx;->a:Ljava/util/List;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const-string v1, ", morphAngle="

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    iget v1, p0, Lwjx;->b:F

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v1, ", morphDuration="

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    iget v1, p0, Lwjx;->c:F

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v1, ", rotationMorphSpring="

    .line 34
    .line 35
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget-object v1, p0, Lwjx;->m:Lvbh;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v1, ", stepInterval="

    .line 44
    .line 45
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    iget v1, p0, Lwjx;->d:F

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    const-string v1, ", rotationAngle="

    .line 54
    .line 55
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget v1, p0, Lwjx;->e:F

    .line 59
    .line 60
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v1, ", rotationDuration="

    .line 64
    .line 65
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    iget v1, p0, Lwjx;->f:F

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const-string v1, ", energyRotationDuration="

    .line 74
    .line 75
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    iget v1, p0, Lwjx;->g:F

    .line 79
    .line 80
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    const-string v1, ", yFloatAmount="

    .line 84
    .line 85
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    iget v1, p0, Lwjx;->h:F

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    const-string v1, ", yFloatDuration="

    .line 94
    .line 95
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    iget v1, p0, Lwjx;->i:F

    .line 99
    .line 100
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 101
    .line 102
    .line 103
    const-string v1, ", yFloatCubicBezier="

    .line 104
    .line 105
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    iget-object v1, p0, Lwjx;->j:Lbaw;

    .line 109
    .line 110
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    const-string v1, ", backgroundBlurAmount="

    .line 114
    .line 115
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    iget v1, p0, Lwjx;->k:F

    .line 119
    .line 120
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    const-string v1, ", backgroundBlurAlpha="

    .line 124
    .line 125
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    iget p0, p0, Lwjx;->l:F

    .line 129
    .line 130
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 131
    .line 132
    .line 133
    const-string p0, ", finalHeight=null, finalWidth=null, shouldScale=false)"

    .line 134
    .line 135
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    return-object p0
.end method
