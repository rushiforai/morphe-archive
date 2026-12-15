.class public final Lnur;
.super Ldtk;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Ljava/lang/String;

.field public final c:Ljava/lang/String;

.field public final d:I

.field public final e:I

.field public final f:I

.field public final g:Z

.field public final h:Z

.field public final i:Z

.field public final j:Z

.field public final k:F

.field public final l:I

.field public final m:I

.field public final n:I

.field public final o:F

.field public final p:F


# direct methods
.method public constructor <init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIIZZZZFIIIFF)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ldtk;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnur;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p2, p0, Lnur;->b:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lnur;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput p4, p0, Lnur;->d:I

    .line 11
    .line 12
    iput p5, p0, Lnur;->e:I

    .line 13
    .line 14
    iput p6, p0, Lnur;->f:I

    .line 15
    .line 16
    iput-boolean p7, p0, Lnur;->g:Z

    .line 17
    .line 18
    iput-boolean p8, p0, Lnur;->h:Z

    .line 19
    .line 20
    iput-boolean p9, p0, Lnur;->i:Z

    .line 21
    .line 22
    iput-boolean p10, p0, Lnur;->j:Z

    .line 23
    .line 24
    iput p11, p0, Lnur;->k:F

    .line 25
    .line 26
    iput p12, p0, Lnur;->l:I

    .line 27
    .line 28
    iput p13, p0, Lnur;->m:I

    .line 29
    .line 30
    iput p14, p0, Lnur;->n:I

    .line 31
    .line 32
    iput p15, p0, Lnur;->o:F

    .line 33
    .line 34
    move/from16 p1, p16

    .line 35
    .line 36
    iput p1, p0, Lnur;->p:F

    .line 37
    .line 38
    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p1, Lnur;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast p1, Lnur;

    .line 7
    .line 8
    iget-boolean v0, p0, Lnur;->g:Z

    .line 9
    .line 10
    iget-boolean v2, p1, Lnur;->g:Z

    .line 11
    .line 12
    if-ne v0, v2, :cond_0

    .line 13
    .line 14
    iget-boolean v0, p0, Lnur;->h:Z

    .line 15
    .line 16
    iget-boolean v2, p1, Lnur;->h:Z

    .line 17
    .line 18
    if-ne v0, v2, :cond_0

    .line 19
    .line 20
    iget-boolean v0, p0, Lnur;->i:Z

    .line 21
    .line 22
    iget-boolean v2, p1, Lnur;->i:Z

    .line 23
    .line 24
    if-ne v0, v2, :cond_0

    .line 25
    .line 26
    iget-boolean v0, p0, Lnur;->j:Z

    .line 27
    .line 28
    iget-boolean v2, p1, Lnur;->j:Z

    .line 29
    .line 30
    if-ne v0, v2, :cond_0

    .line 31
    .line 32
    iget v0, p0, Lnur;->d:I

    .line 33
    .line 34
    iget v2, p1, Lnur;->d:I

    .line 35
    .line 36
    if-ne v0, v2, :cond_0

    .line 37
    .line 38
    iget v0, p0, Lnur;->e:I

    .line 39
    .line 40
    iget v2, p1, Lnur;->e:I

    .line 41
    .line 42
    if-ne v0, v2, :cond_0

    .line 43
    .line 44
    iget v0, p0, Lnur;->f:I

    .line 45
    .line 46
    iget v2, p1, Lnur;->f:I

    .line 47
    .line 48
    if-ne v0, v2, :cond_0

    .line 49
    .line 50
    iget v0, p0, Lnur;->l:I

    .line 51
    .line 52
    iget v2, p1, Lnur;->l:I

    .line 53
    .line 54
    if-ne v0, v2, :cond_0

    .line 55
    .line 56
    iget v0, p0, Lnur;->m:I

    .line 57
    .line 58
    iget v2, p1, Lnur;->m:I

    .line 59
    .line 60
    if-ne v0, v2, :cond_0

    .line 61
    .line 62
    iget v0, p0, Lnur;->n:I

    .line 63
    .line 64
    iget v2, p1, Lnur;->n:I

    .line 65
    .line 66
    if-ne v0, v2, :cond_0

    .line 67
    .line 68
    iget v0, p0, Lnur;->k:F

    .line 69
    .line 70
    iget v2, p1, Lnur;->k:F

    .line 71
    .line 72
    invoke-static {v0, v2}, Ljava/lang/Float;->compare(FF)I

    .line 73
    .line 74
    .line 75
    move-result v0

    .line 76
    if-nez v0, :cond_0

    .line 77
    .line 78
    iget v0, p0, Lnur;->o:F

    .line 79
    .line 80
    iget v2, p1, Lnur;->o:F

    .line 81
    .line 82
    invoke-static {v0, v2}, Ljava/lang/Float;->compare(FF)I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    if-nez v0, :cond_0

    .line 87
    .line 88
    iget v0, p0, Lnur;->p:F

    .line 89
    .line 90
    iget v2, p1, Lnur;->p:F

    .line 91
    .line 92
    invoke-static {v0, v2}, Ljava/lang/Float;->compare(FF)I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    if-nez v0, :cond_0

    .line 97
    .line 98
    iget-object v0, p0, Lnur;->a:Ljava/lang/String;

    .line 99
    .line 100
    iget-object v2, p1, Lnur;->a:Ljava/lang/String;

    .line 101
    .line 102
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v0

    .line 106
    if-eqz v0, :cond_0

    .line 107
    .line 108
    iget-object v0, p0, Lnur;->b:Ljava/lang/String;

    .line 109
    .line 110
    iget-object v2, p1, Lnur;->b:Ljava/lang/String;

    .line 111
    .line 112
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    if-eqz v0, :cond_0

    .line 117
    .line 118
    iget-object p0, p0, Lnur;->c:Ljava/lang/String;

    .line 119
    .line 120
    iget-object p1, p1, Lnur;->c:Ljava/lang/String;

    .line 121
    .line 122
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result p0

    .line 126
    if-eqz p0, :cond_0

    .line 127
    .line 128
    const/4 v1, 0x1

    .line 129
    :cond_0
    return v1
.end method

.method public final hashCode()I
    .locals 4

    .line 1
    iget-boolean v0, p0, Lnur;->g:Z

    .line 2
    .line 3
    invoke-static {v0}, La;->i(Z)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-boolean v1, p0, Lnur;->j:Z

    .line 8
    .line 9
    iget-boolean v2, p0, Lnur;->i:Z

    .line 10
    .line 11
    iget-boolean v3, p0, Lnur;->h:Z

    .line 12
    .line 13
    mul-int/lit8 v0, v0, 0x1f

    .line 14
    .line 15
    invoke-static {v3}, La;->i(Z)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    add-int/2addr v0, v3

    .line 20
    mul-int/lit8 v0, v0, 0x1f

    .line 21
    .line 22
    invoke-static {v2}, La;->i(Z)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    add-int/2addr v0, v2

    .line 27
    mul-int/lit8 v0, v0, 0x1f

    .line 28
    .line 29
    invoke-static {v1}, La;->i(Z)I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    add-int/2addr v0, v1

    .line 34
    mul-int/lit8 v0, v0, 0x1f

    .line 35
    .line 36
    iget v1, p0, Lnur;->d:I

    .line 37
    .line 38
    add-int/2addr v0, v1

    .line 39
    mul-int/lit8 v0, v0, 0x1f

    .line 40
    .line 41
    iget v1, p0, Lnur;->e:I

    .line 42
    .line 43
    add-int/2addr v0, v1

    .line 44
    mul-int/lit8 v0, v0, 0x1f

    .line 45
    .line 46
    iget v1, p0, Lnur;->f:I

    .line 47
    .line 48
    add-int/2addr v0, v1

    .line 49
    mul-int/lit8 v0, v0, 0x1f

    .line 50
    .line 51
    iget v1, p0, Lnur;->l:I

    .line 52
    .line 53
    add-int/2addr v0, v1

    .line 54
    mul-int/lit8 v0, v0, 0x1f

    .line 55
    .line 56
    iget v1, p0, Lnur;->m:I

    .line 57
    .line 58
    add-int/2addr v0, v1

    .line 59
    mul-int/lit8 v0, v0, 0x1f

    .line 60
    .line 61
    iget v1, p0, Lnur;->k:F

    .line 62
    .line 63
    iget v2, p0, Lnur;->n:I

    .line 64
    .line 65
    add-int/2addr v0, v2

    .line 66
    mul-int/lit8 v0, v0, 0x1f

    .line 67
    .line 68
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 69
    .line 70
    .line 71
    move-result v1

    .line 72
    add-int/2addr v0, v1

    .line 73
    iget v1, p0, Lnur;->o:F

    .line 74
    .line 75
    mul-int/lit8 v0, v0, 0x1f

    .line 76
    .line 77
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    add-int/2addr v0, v1

    .line 82
    iget v1, p0, Lnur;->p:F

    .line 83
    .line 84
    mul-int/lit8 v0, v0, 0x1f

    .line 85
    .line 86
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    add-int/2addr v0, v1

    .line 91
    iget-object v1, p0, Lnur;->a:Ljava/lang/String;

    .line 92
    .line 93
    mul-int/lit8 v0, v0, 0x1f

    .line 94
    .line 95
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    add-int/2addr v0, v1

    .line 100
    iget-object v1, p0, Lnur;->b:Ljava/lang/String;

    .line 101
    .line 102
    mul-int/lit8 v0, v0, 0x1f

    .line 103
    .line 104
    invoke-static {v1}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 105
    .line 106
    .line 107
    move-result v1

    .line 108
    add-int/2addr v0, v1

    .line 109
    iget-object p0, p0, Lnur;->c:Ljava/lang/String;

    .line 110
    .line 111
    mul-int/lit8 v0, v0, 0x1f

    .line 112
    .line 113
    invoke-static {p0}, Lj$/util/Objects;->hashCode(Ljava/lang/Object;)I

    .line 114
    .line 115
    .line 116
    move-result p0

    .line 117
    add-int/2addr v0, p0

    .line 118
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 6

    .line 1
    iget-object v0, p0, Lnur;->a:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Lnur;->b:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p0, Lnur;->c:Ljava/lang/String;

    .line 6
    .line 7
    iget v3, p0, Lnur;->d:I

    .line 8
    .line 9
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const/16 v4, 0x10

    .line 14
    .line 15
    new-array v4, v4, [Ljava/lang/Object;

    .line 16
    .line 17
    const/4 v5, 0x3

    .line 18
    aput-object v3, v4, v5

    .line 19
    .line 20
    iget v3, p0, Lnur;->e:I

    .line 21
    .line 22
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    const/4 v5, 0x4

    .line 27
    aput-object v3, v4, v5

    .line 28
    .line 29
    iget v3, p0, Lnur;->f:I

    .line 30
    .line 31
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    const/4 v5, 0x5

    .line 36
    aput-object v3, v4, v5

    .line 37
    .line 38
    iget-boolean v3, p0, Lnur;->g:Z

    .line 39
    .line 40
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    const/4 v5, 0x6

    .line 45
    aput-object v3, v4, v5

    .line 46
    .line 47
    iget-boolean v3, p0, Lnur;->h:Z

    .line 48
    .line 49
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    const/4 v5, 0x7

    .line 54
    aput-object v3, v4, v5

    .line 55
    .line 56
    iget-boolean v3, p0, Lnur;->i:Z

    .line 57
    .line 58
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    const/16 v5, 0x8

    .line 63
    .line 64
    aput-object v3, v4, v5

    .line 65
    .line 66
    iget-boolean v3, p0, Lnur;->j:Z

    .line 67
    .line 68
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    const/16 v5, 0x9

    .line 73
    .line 74
    aput-object v3, v4, v5

    .line 75
    .line 76
    iget v3, p0, Lnur;->k:F

    .line 77
    .line 78
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    const/16 v5, 0xa

    .line 83
    .line 84
    aput-object v3, v4, v5

    .line 85
    .line 86
    iget v3, p0, Lnur;->l:I

    .line 87
    .line 88
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    const/16 v5, 0xb

    .line 93
    .line 94
    aput-object v3, v4, v5

    .line 95
    .line 96
    iget v3, p0, Lnur;->m:I

    .line 97
    .line 98
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 99
    .line 100
    .line 101
    move-result-object v3

    .line 102
    const/16 v5, 0xc

    .line 103
    .line 104
    aput-object v3, v4, v5

    .line 105
    .line 106
    iget v3, p0, Lnur;->n:I

    .line 107
    .line 108
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    const/16 v5, 0xd

    .line 113
    .line 114
    aput-object v3, v4, v5

    .line 115
    .line 116
    iget v3, p0, Lnur;->o:F

    .line 117
    .line 118
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 119
    .line 120
    .line 121
    move-result-object v3

    .line 122
    const/16 v5, 0xe

    .line 123
    .line 124
    aput-object v3, v4, v5

    .line 125
    .line 126
    iget p0, p0, Lnur;->p:F

    .line 127
    .line 128
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    const/4 v3, 0x0

    .line 133
    aput-object v0, v4, v3

    .line 134
    .line 135
    const/4 v0, 0x1

    .line 136
    aput-object v1, v4, v0

    .line 137
    .line 138
    const/4 v0, 0x2

    .line 139
    aput-object v2, v4, v0

    .line 140
    .line 141
    const/16 v0, 0xf

    .line 142
    .line 143
    aput-object p0, v4, v0

    .line 144
    .line 145
    const-string p0, "emoji1;emoji2;url;width;height;size;isHomeFeed;isPrimaryForEmoji1;isPrimaryForEmoji2;isCurated;popularity;emotionCount;animalCount;objectCount;visualAppeal;inappropriateScore"

    .line 146
    .line 147
    const-string v0, ";"

    .line 148
    .line 149
    invoke-virtual {p0, v0}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    new-instance v0, Ljava/lang/StringBuilder;

    .line 154
    .line 155
    const-string v1, "nur["

    .line 156
    .line 157
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    :goto_0
    array-length v1, p0

    .line 161
    if-ge v3, v1, :cond_1

    .line 162
    .line 163
    aget-object v2, p0, v3

    .line 164
    .line 165
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 166
    .line 167
    .line 168
    const/16 v2, 0x3d

    .line 169
    .line 170
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 171
    .line 172
    .line 173
    aget-object v2, v4, v3

    .line 174
    .line 175
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    add-int/lit8 v1, v1, -0x1

    .line 179
    .line 180
    if-eq v3, v1, :cond_0

    .line 181
    .line 182
    const-string v1, ", "

    .line 183
    .line 184
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 188
    .line 189
    goto :goto_0

    .line 190
    :cond_1
    const/16 p0, 0x5d

    .line 191
    .line 192
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    return-object p0
.end method
