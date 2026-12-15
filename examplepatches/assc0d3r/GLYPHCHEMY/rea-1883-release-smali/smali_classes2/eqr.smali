.class public final Leqr;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lwyx;

.field public final b:F

.field public final c:I

.field public final d:F

.field public final e:Lwyx;

.field public final f:I

.field public final g:I

.field public final h:I

.field public final i:Leqy;

.field public final j:Z

.field public final k:I

.field public final l:I

.field public final m:I

.field public final n:Ljava/io/File;

.field public final o:I

.field public final p:Lepk;

.field public final q:Lera;

.field public final r:Lerm;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 2
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Lwyx;FIFLwyx;IIILeqy;ZIIILjava/io/File;ILepk;Lera;Lerm;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Leqr;->a:Lwyx;

    iput p2, p0, Leqr;->b:F

    iput p3, p0, Leqr;->c:I

    iput p4, p0, Leqr;->d:F

    iput-object p5, p0, Leqr;->e:Lwyx;

    iput p6, p0, Leqr;->f:I

    iput p7, p0, Leqr;->g:I

    iput p8, p0, Leqr;->h:I

    iput-object p9, p0, Leqr;->i:Leqy;

    iput-boolean p10, p0, Leqr;->j:Z

    iput p11, p0, Leqr;->k:I

    iput p12, p0, Leqr;->l:I

    iput p13, p0, Leqr;->m:I

    iput-object p14, p0, Leqr;->n:Ljava/io/File;

    iput p15, p0, Leqr;->o:I

    move-object/from16 p1, p16

    iput-object p1, p0, Leqr;->p:Lepk;

    move-object/from16 p1, p17

    iput-object p1, p0, Leqr;->q:Lera;

    move-object/from16 p1, p18

    iput-object p1, p0, Leqr;->r:Lerm;

    return-void
.end method

.method public static a()Leqq;
    .locals 3

    .line 1
    new-instance v0, Leqq;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const v1, 0x3dcccccd    # 0.1f

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0, v1}, Leqq;->j(F)V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x3

    .line 13
    invoke-virtual {v0, v1}, Leqq;->k(I)V

    .line 14
    .line 15
    .line 16
    sget-object v1, Lxed;->a:Lwyx;

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Leqq;->g(Ljava/util/List;)V

    .line 19
    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-virtual {v0, v1}, Leqq;->i(I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, v1}, Leqq;->h(I)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v1}, Leqq;->f(I)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v1}, Leqq;->e(I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, v1}, Leqq;->d(I)V

    .line 35
    .line 36
    .line 37
    const/4 v1, 0x1

    .line 38
    iput-boolean v1, v0, Leqq;->h:Z

    .line 39
    .line 40
    iget-short v2, v0, Leqq;->m:S

    .line 41
    .line 42
    or-int/lit8 v2, v2, 0x40

    .line 43
    .line 44
    int-to-short v2, v2

    .line 45
    iput-short v2, v0, Leqq;->m:S

    .line 46
    .line 47
    invoke-virtual {v0, v1}, Leqq;->c(I)V

    .line 48
    .line 49
    .line 50
    const/16 v1, 0x7b

    .line 51
    .line 52
    iput v1, v0, Leqq;->l:I

    .line 53
    .line 54
    iget-short v1, v0, Leqq;->m:S

    .line 55
    .line 56
    sget-object v2, Lepk;->a:Lepk;

    .line 57
    .line 58
    iput-object v2, v0, Leqq;->q:Ljava/lang/Object;

    .line 59
    .line 60
    or-int/lit16 v1, v1, 0xc00

    .line 61
    .line 62
    int-to-short v1, v1

    .line 63
    iput-short v1, v0, Leqq;->m:S

    .line 64
    .line 65
    const/high16 v1, 0x3f800000    # 1.0f

    .line 66
    .line 67
    invoke-virtual {v0, v1}, Leqq;->l(F)V

    .line 68
    .line 69
    .line 70
    iget-short v1, v0, Leqq;->m:S

    .line 71
    .line 72
    or-int/lit16 v1, v1, 0x1000

    .line 73
    .line 74
    int-to-short v1, v1

    .line 75
    iput-short v1, v0, Leqq;->m:S

    .line 76
    .line 77
    const/4 v1, 0x0

    .line 78
    iput-object v1, v0, Leqq;->r:Ljava/lang/Object;

    .line 79
    .line 80
    sget-object v1, Lerm;->a:Lerm;

    .line 81
    .line 82
    if-eqz v1, :cond_0

    .line 83
    .line 84
    iput-object v1, v0, Leqq;->s:Ljava/lang/Object;

    .line 85
    .line 86
    return-object v0

    .line 87
    :cond_0
    new-instance v0, Ljava/lang/NullPointerException;

    .line 88
    .line 89
    const-string v1, "Null tools"

    .line 90
    .line 91
    invoke-direct {v0, v1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    throw v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_4

    .line 3
    .line 4
    instance-of v1, p1, Leqr;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_3

    .line 8
    .line 9
    check-cast p1, Leqr;

    .line 10
    .line 11
    iget-object v1, p0, Leqr;->a:Lwyx;

    .line 12
    .line 13
    iget-object v3, p1, Leqr;->a:Lwyx;

    .line 14
    .line 15
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_3

    .line 20
    .line 21
    iget v1, p0, Leqr;->b:F

    .line 22
    .line 23
    iget v3, p1, Leqr;->b:F

    .line 24
    .line 25
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-ne v1, v3, :cond_3

    .line 34
    .line 35
    iget v1, p0, Leqr;->c:I

    .line 36
    .line 37
    iget v3, p1, Leqr;->c:I

    .line 38
    .line 39
    if-ne v1, v3, :cond_3

    .line 40
    .line 41
    iget v1, p0, Leqr;->d:F

    .line 42
    .line 43
    iget v3, p1, Leqr;->d:F

    .line 44
    .line 45
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 50
    .line 51
    .line 52
    move-result v3

    .line 53
    if-ne v1, v3, :cond_3

    .line 54
    .line 55
    iget-object v1, p0, Leqr;->e:Lwyx;

    .line 56
    .line 57
    iget-object v3, p1, Leqr;->e:Lwyx;

    .line 58
    .line 59
    invoke-static {v1, v3}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    if-eqz v1, :cond_3

    .line 64
    .line 65
    iget v1, p0, Leqr;->f:I

    .line 66
    .line 67
    iget v3, p1, Leqr;->f:I

    .line 68
    .line 69
    if-ne v1, v3, :cond_3

    .line 70
    .line 71
    iget v1, p0, Leqr;->g:I

    .line 72
    .line 73
    iget v3, p1, Leqr;->g:I

    .line 74
    .line 75
    if-ne v1, v3, :cond_3

    .line 76
    .line 77
    iget v1, p0, Leqr;->h:I

    .line 78
    .line 79
    iget v3, p1, Leqr;->h:I

    .line 80
    .line 81
    if-ne v1, v3, :cond_3

    .line 82
    .line 83
    iget-object v1, p0, Leqr;->i:Leqy;

    .line 84
    .line 85
    if-nez v1, :cond_0

    .line 86
    .line 87
    iget-object v1, p1, Leqr;->i:Leqy;

    .line 88
    .line 89
    if-nez v1, :cond_3

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_0
    iget-object v3, p1, Leqr;->i:Leqy;

    .line 93
    .line 94
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    move-result v1

    .line 98
    if-eqz v1, :cond_3

    .line 99
    .line 100
    :goto_0
    iget-boolean v1, p0, Leqr;->j:Z

    .line 101
    .line 102
    iget-boolean v3, p1, Leqr;->j:Z

    .line 103
    .line 104
    if-ne v1, v3, :cond_3

    .line 105
    .line 106
    iget v1, p0, Leqr;->k:I

    .line 107
    .line 108
    iget v3, p1, Leqr;->k:I

    .line 109
    .line 110
    if-ne v1, v3, :cond_3

    .line 111
    .line 112
    iget v1, p0, Leqr;->l:I

    .line 113
    .line 114
    iget v3, p1, Leqr;->l:I

    .line 115
    .line 116
    if-ne v1, v3, :cond_3

    .line 117
    .line 118
    iget v1, p0, Leqr;->m:I

    .line 119
    .line 120
    iget v3, p1, Leqr;->m:I

    .line 121
    .line 122
    if-ne v1, v3, :cond_3

    .line 123
    .line 124
    iget-object v1, p0, Leqr;->n:Ljava/io/File;

    .line 125
    .line 126
    if-nez v1, :cond_1

    .line 127
    .line 128
    iget-object v1, p1, Leqr;->n:Ljava/io/File;

    .line 129
    .line 130
    if-nez v1, :cond_3

    .line 131
    .line 132
    goto :goto_1

    .line 133
    :cond_1
    iget-object v3, p1, Leqr;->n:Ljava/io/File;

    .line 134
    .line 135
    invoke-virtual {v1, v3}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    if-eqz v1, :cond_3

    .line 140
    .line 141
    :goto_1
    iget v1, p0, Leqr;->o:I

    .line 142
    .line 143
    iget v3, p1, Leqr;->o:I

    .line 144
    .line 145
    if-ne v1, v3, :cond_3

    .line 146
    .line 147
    iget-object v1, p0, Leqr;->p:Lepk;

    .line 148
    .line 149
    iget-object v3, p1, Leqr;->p:Lepk;

    .line 150
    .line 151
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result v1

    .line 155
    if-eqz v1, :cond_3

    .line 156
    .line 157
    iget-object v1, p0, Leqr;->q:Lera;

    .line 158
    .line 159
    if-nez v1, :cond_2

    .line 160
    .line 161
    iget-object v1, p1, Leqr;->q:Lera;

    .line 162
    .line 163
    if-nez v1, :cond_3

    .line 164
    .line 165
    goto :goto_2

    .line 166
    :cond_2
    iget-object v3, p1, Leqr;->q:Lera;

    .line 167
    .line 168
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result v1

    .line 172
    if-eqz v1, :cond_3

    .line 173
    .line 174
    :goto_2
    iget-object p0, p0, Leqr;->r:Lerm;

    .line 175
    .line 176
    iget-object p1, p1, Leqr;->r:Lerm;

    .line 177
    .line 178
    invoke-virtual {p0, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 179
    .line 180
    .line 181
    move-result p0

    .line 182
    if-nez p0, :cond_4

    .line 183
    .line 184
    :cond_3
    move v0, v2

    .line 185
    :cond_4
    return v0
.end method

.method public final hashCode()I
    .locals 6

    .line 1
    iget-object v0, p0, Leqr;->a:Lwyx;

    .line 2
    .line 3
    invoke-virtual {v0}, Lwyx;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0xf4243

    .line 8
    .line 9
    .line 10
    xor-int/2addr v0, v1

    .line 11
    iget v2, p0, Leqr;->b:F

    .line 12
    .line 13
    mul-int/2addr v0, v1

    .line 14
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    xor-int/2addr v0, v2

    .line 19
    iget v2, p0, Leqr;->d:F

    .line 20
    .line 21
    mul-int/2addr v0, v1

    .line 22
    iget v3, p0, Leqr;->c:I

    .line 23
    .line 24
    xor-int/2addr v0, v3

    .line 25
    mul-int/2addr v0, v1

    .line 26
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    xor-int/2addr v0, v2

    .line 31
    iget-object v2, p0, Leqr;->e:Lwyx;

    .line 32
    .line 33
    mul-int/2addr v0, v1

    .line 34
    invoke-virtual {v2}, Lwyx;->hashCode()I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    xor-int/2addr v0, v2

    .line 39
    iget-object v2, p0, Leqr;->i:Leqy;

    .line 40
    .line 41
    const/4 v3, 0x0

    .line 42
    if-nez v2, :cond_0

    .line 43
    .line 44
    move v2, v3

    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    :goto_0
    mul-int/2addr v0, v1

    .line 51
    iget v4, p0, Leqr;->f:I

    .line 52
    .line 53
    xor-int/2addr v0, v4

    .line 54
    mul-int/2addr v0, v1

    .line 55
    iget v4, p0, Leqr;->g:I

    .line 56
    .line 57
    xor-int/2addr v0, v4

    .line 58
    mul-int/2addr v0, v1

    .line 59
    iget v4, p0, Leqr;->h:I

    .line 60
    .line 61
    xor-int/2addr v0, v4

    .line 62
    mul-int/2addr v0, v1

    .line 63
    xor-int/2addr v0, v2

    .line 64
    mul-int/2addr v0, v1

    .line 65
    const/4 v2, 0x1

    .line 66
    iget-boolean v4, p0, Leqr;->j:Z

    .line 67
    .line 68
    const/16 v5, 0x4d5

    .line 69
    .line 70
    if-eq v2, v4, :cond_1

    .line 71
    .line 72
    move v2, v5

    .line 73
    goto :goto_1

    .line 74
    :cond_1
    const/16 v2, 0x4cf

    .line 75
    .line 76
    :goto_1
    xor-int/2addr v0, v2

    .line 77
    mul-int/2addr v0, v1

    .line 78
    iget v2, p0, Leqr;->k:I

    .line 79
    .line 80
    xor-int/2addr v0, v2

    .line 81
    mul-int/2addr v0, v1

    .line 82
    iget v2, p0, Leqr;->l:I

    .line 83
    .line 84
    xor-int/2addr v0, v2

    .line 85
    mul-int/2addr v0, v1

    .line 86
    iget v2, p0, Leqr;->m:I

    .line 87
    .line 88
    xor-int/2addr v0, v2

    .line 89
    mul-int/2addr v0, v1

    .line 90
    iget-object v2, p0, Leqr;->n:Ljava/io/File;

    .line 91
    .line 92
    if-nez v2, :cond_2

    .line 93
    .line 94
    move v2, v3

    .line 95
    goto :goto_2

    .line 96
    :cond_2
    invoke-virtual {v2}, Ljava/io/File;->hashCode()I

    .line 97
    .line 98
    .line 99
    move-result v2

    .line 100
    :goto_2
    xor-int/2addr v0, v2

    .line 101
    const v2, 0x22cd8cdb

    .line 102
    .line 103
    .line 104
    mul-int/2addr v0, v2

    .line 105
    iget v2, p0, Leqr;->o:I

    .line 106
    .line 107
    xor-int/2addr v0, v2

    .line 108
    mul-int/2addr v0, v1

    .line 109
    const v2, 0xf4696

    .line 110
    .line 111
    .line 112
    xor-int/2addr v0, v2

    .line 113
    const v2, 0x5af15351

    .line 114
    .line 115
    .line 116
    mul-int/2addr v0, v2

    .line 117
    xor-int/2addr v0, v5

    .line 118
    mul-int/2addr v0, v1

    .line 119
    iget-object v2, p0, Leqr;->q:Lera;

    .line 120
    .line 121
    if-eqz v2, :cond_3

    .line 122
    .line 123
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 124
    .line 125
    .line 126
    move-result v3

    .line 127
    :cond_3
    xor-int/2addr v0, v3

    .line 128
    mul-int/2addr v0, v1

    .line 129
    iget-object p0, p0, Leqr;->r:Lerm;

    .line 130
    .line 131
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    xor-int/2addr v0, p0

    .line 136
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 9

    .line 1
    iget-object v0, p0, Leqr;->r:Lerm;

    .line 2
    .line 3
    iget-object v1, p0, Leqr;->q:Lera;

    .line 4
    .line 5
    iget-object v2, p0, Leqr;->p:Lepk;

    .line 6
    .line 7
    iget-object v3, p0, Leqr;->n:Ljava/io/File;

    .line 8
    .line 9
    iget-object v4, p0, Leqr;->i:Leqy;

    .line 10
    .line 11
    iget-object v5, p0, Leqr;->e:Lwyx;

    .line 12
    .line 13
    iget-object v6, p0, Leqr;->a:Lwyx;

    .line 14
    .line 15
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v6

    .line 19
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v5

    .line 23
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    new-instance v7, Ljava/lang/StringBuilder;

    .line 44
    .line 45
    const-string v8, "LlmRequest{messages="

    .line 46
    .line 47
    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    const-string v6, ", temperature="

    .line 54
    .line 55
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    iget v6, p0, Leqr;->b:F

    .line 59
    .line 60
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v6, ", topK="

    .line 64
    .line 65
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    iget v6, p0, Leqr;->c:I

    .line 69
    .line 70
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const-string v6, ", topP="

    .line 74
    .line 75
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    iget v6, p0, Leqr;->d:F

    .line 79
    .line 80
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    const-string v6, ", stopTokensList="

    .line 84
    .line 85
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 86
    .line 87
    .line 88
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    const-string v5, ", targetReplyLengthMin="

    .line 92
    .line 93
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    iget v5, p0, Leqr;->f:I

    .line 97
    .line 98
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    const-string v5, ", targetReplyLengthMax="

    .line 102
    .line 103
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 104
    .line 105
    .line 106
    iget v5, p0, Leqr;->g:I

    .line 107
    .line 108
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    const-string v5, ", numSamples="

    .line 112
    .line 113
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 114
    .line 115
    .line 116
    iget v5, p0, Leqr;->h:I

    .line 117
    .line 118
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    const-string v5, ", streamingCallback="

    .line 122
    .line 123
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    const-string v4, ", shouldApplySafetyFilter="

    .line 130
    .line 131
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 132
    .line 133
    .line 134
    iget-boolean v4, p0, Leqr;->j:Z

    .line 135
    .line 136
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 137
    .line 138
    .line 139
    const-string v4, ", preferredImageWidth="

    .line 140
    .line 141
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 142
    .line 143
    .line 144
    iget v4, p0, Leqr;->k:I

    .line 145
    .line 146
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    const-string v4, ", preferredImageHeight="

    .line 150
    .line 151
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    iget v4, p0, Leqr;->l:I

    .line 155
    .line 156
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    const-string v4, ", numSoftTokens="

    .line 160
    .line 161
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 162
    .line 163
    .line 164
    iget v4, p0, Leqr;->m:I

    .line 165
    .line 166
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 167
    .line 168
    .line 169
    const-string v4, ", loraFile="

    .line 170
    .line 171
    invoke-virtual {v7, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 172
    .line 173
    .line 174
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 175
    .line 176
    .line 177
    const-string v3, ", drafterLoraFile=null, sessionStateFile=null, rngSeed="

    .line 178
    .line 179
    invoke-virtual {v7, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 180
    .line 181
    .line 182
    iget p0, p0, Leqr;->o:I

    .line 183
    .line 184
    invoke-virtual {v7, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    const-string p0, ", userProperties="

    .line 188
    .line 189
    invoke-virtual {v7, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    invoke-virtual {v7, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 193
    .line 194
    .line 195
    const-string p0, ", overrideRequestKind=0, llmPrefixParam=null, llmResponseSchema=null, enableThinking=false, thinkingConfig="

    .line 196
    .line 197
    invoke-virtual {v7, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 198
    .line 199
    .line 200
    invoke-virtual {v7, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    const-string p0, ", tools="

    .line 204
    .line 205
    invoke-virtual {v7, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 206
    .line 207
    .line 208
    invoke-virtual {v7, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    const/16 p0, 0x7d

    .line 212
    .line 213
    invoke-virtual {v7, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 214
    .line 215
    .line 216
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    return-object p0
.end method
