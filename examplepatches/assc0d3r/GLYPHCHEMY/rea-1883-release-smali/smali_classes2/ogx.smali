.class public final Logx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:I

.field public final b:F

.field public final c:I

.field public final d:F

.field public final e:Z

.field public final f:Ljava/util/function/Supplier;

.field public final g:I

.field public final h:I

.field public final i:I

.field public final j:Ljava/lang/CharSequence;

.field public final k:Z

.field public final l:I

.field public final m:Z

.field public final n:Z

.field public final o:Z

.field public final p:Z

.field public final q:I

.field public final r:I

.field public final s:I

.field public final t:Logv;

.field public final u:Lacjv;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 2
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(IIFIFZLjava/util/function/Supplier;IIILjava/lang/CharSequence;ZLogv;IZLacjv;ZZIIZ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Logx;->q:I

    iput p2, p0, Logx;->a:I

    iput p3, p0, Logx;->b:F

    iput p4, p0, Logx;->c:I

    iput p5, p0, Logx;->d:F

    iput-boolean p6, p0, Logx;->e:Z

    iput-object p7, p0, Logx;->f:Ljava/util/function/Supplier;

    iput p8, p0, Logx;->g:I

    iput p9, p0, Logx;->h:I

    iput p10, p0, Logx;->i:I

    iput-object p11, p0, Logx;->j:Ljava/lang/CharSequence;

    iput-boolean p12, p0, Logx;->k:Z

    iput-object p13, p0, Logx;->t:Logv;

    iput p14, p0, Logx;->l:I

    iput-boolean p15, p0, Logx;->m:Z

    move-object/from16 p1, p16

    iput-object p1, p0, Logx;->u:Lacjv;

    move/from16 p1, p17

    iput-boolean p1, p0, Logx;->n:Z

    move/from16 p1, p18

    iput-boolean p1, p0, Logx;->o:Z

    move/from16 p1, p19

    iput p1, p0, Logx;->r:I

    move/from16 p1, p20

    iput p1, p0, Logx;->s:I

    move/from16 p1, p21

    iput-boolean p1, p0, Logx;->p:Z

    return-void
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_8

    .line 3
    .line 4
    instance-of v1, p1, Logx;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_7

    .line 8
    .line 9
    check-cast p1, Logx;

    .line 10
    .line 11
    iget v1, p0, Logx;->q:I

    .line 12
    .line 13
    iget v3, p1, Logx;->q:I

    .line 14
    .line 15
    const/4 v4, 0x0

    .line 16
    if-eqz v1, :cond_6

    .line 17
    .line 18
    if-ne v1, v3, :cond_7

    .line 19
    .line 20
    iget v1, p0, Logx;->a:I

    .line 21
    .line 22
    iget v3, p1, Logx;->a:I

    .line 23
    .line 24
    if-ne v1, v3, :cond_7

    .line 25
    .line 26
    iget v1, p0, Logx;->b:F

    .line 27
    .line 28
    iget v3, p1, Logx;->b:F

    .line 29
    .line 30
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-ne v1, v3, :cond_7

    .line 39
    .line 40
    iget v1, p0, Logx;->c:I

    .line 41
    .line 42
    iget v3, p1, Logx;->c:I

    .line 43
    .line 44
    if-ne v1, v3, :cond_7

    .line 45
    .line 46
    iget v1, p0, Logx;->d:F

    .line 47
    .line 48
    iget v3, p1, Logx;->d:F

    .line 49
    .line 50
    invoke-static {v1}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    invoke-static {v3}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    if-ne v1, v3, :cond_7

    .line 59
    .line 60
    iget-boolean v1, p0, Logx;->e:Z

    .line 61
    .line 62
    iget-boolean v3, p1, Logx;->e:Z

    .line 63
    .line 64
    if-ne v1, v3, :cond_7

    .line 65
    .line 66
    iget-object v1, p0, Logx;->f:Ljava/util/function/Supplier;

    .line 67
    .line 68
    if-nez v1, :cond_0

    .line 69
    .line 70
    iget-object v1, p1, Logx;->f:Ljava/util/function/Supplier;

    .line 71
    .line 72
    if-nez v1, :cond_7

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_0
    iget-object v3, p1, Logx;->f:Ljava/util/function/Supplier;

    .line 76
    .line 77
    invoke-static {v1, v3}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/function/Supplier;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v1

    .line 81
    if-eqz v1, :cond_7

    .line 82
    .line 83
    :goto_0
    iget v1, p0, Logx;->g:I

    .line 84
    .line 85
    iget v3, p1, Logx;->g:I

    .line 86
    .line 87
    if-ne v1, v3, :cond_7

    .line 88
    .line 89
    iget v1, p0, Logx;->h:I

    .line 90
    .line 91
    iget v3, p1, Logx;->h:I

    .line 92
    .line 93
    if-ne v1, v3, :cond_7

    .line 94
    .line 95
    iget v1, p0, Logx;->i:I

    .line 96
    .line 97
    iget v3, p1, Logx;->i:I

    .line 98
    .line 99
    if-ne v1, v3, :cond_7

    .line 100
    .line 101
    iget-object v1, p0, Logx;->j:Ljava/lang/CharSequence;

    .line 102
    .line 103
    if-nez v1, :cond_1

    .line 104
    .line 105
    iget-object v1, p1, Logx;->j:Ljava/lang/CharSequence;

    .line 106
    .line 107
    if-nez v1, :cond_7

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_1
    iget-object v3, p1, Logx;->j:Ljava/lang/CharSequence;

    .line 111
    .line 112
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    if-eqz v1, :cond_7

    .line 117
    .line 118
    :goto_1
    iget-boolean v1, p0, Logx;->k:Z

    .line 119
    .line 120
    iget-boolean v3, p1, Logx;->k:Z

    .line 121
    .line 122
    if-ne v1, v3, :cond_7

    .line 123
    .line 124
    iget-object v1, p0, Logx;->t:Logv;

    .line 125
    .line 126
    if-nez v1, :cond_2

    .line 127
    .line 128
    iget-object v1, p1, Logx;->t:Logv;

    .line 129
    .line 130
    if-nez v1, :cond_7

    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_2
    iget-object v3, p1, Logx;->t:Logv;

    .line 134
    .line 135
    invoke-virtual {v1, v3}, Logv;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v1

    .line 139
    if-eqz v1, :cond_7

    .line 140
    .line 141
    :goto_2
    iget v1, p0, Logx;->l:I

    .line 142
    .line 143
    iget v3, p1, Logx;->l:I

    .line 144
    .line 145
    if-ne v1, v3, :cond_7

    .line 146
    .line 147
    iget-boolean v1, p0, Logx;->m:Z

    .line 148
    .line 149
    iget-boolean v3, p1, Logx;->m:Z

    .line 150
    .line 151
    if-ne v1, v3, :cond_7

    .line 152
    .line 153
    iget-object v1, p0, Logx;->u:Lacjv;

    .line 154
    .line 155
    if-nez v1, :cond_3

    .line 156
    .line 157
    iget-object v1, p1, Logx;->u:Lacjv;

    .line 158
    .line 159
    if-nez v1, :cond_7

    .line 160
    .line 161
    goto :goto_3

    .line 162
    :cond_3
    iget-object v3, p1, Logx;->u:Lacjv;

    .line 163
    .line 164
    invoke-virtual {v1, v3}, Lacjv;->equals(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    if-eqz v1, :cond_7

    .line 169
    .line 170
    :goto_3
    iget-boolean v1, p0, Logx;->n:Z

    .line 171
    .line 172
    iget-boolean v3, p1, Logx;->n:Z

    .line 173
    .line 174
    if-ne v1, v3, :cond_7

    .line 175
    .line 176
    iget-boolean v1, p0, Logx;->o:Z

    .line 177
    .line 178
    iget-boolean v3, p1, Logx;->o:Z

    .line 179
    .line 180
    if-ne v1, v3, :cond_7

    .line 181
    .line 182
    iget v1, p0, Logx;->r:I

    .line 183
    .line 184
    iget v3, p1, Logx;->r:I

    .line 185
    .line 186
    if-eqz v1, :cond_5

    .line 187
    .line 188
    if-ne v1, v3, :cond_7

    .line 189
    .line 190
    iget v1, p0, Logx;->s:I

    .line 191
    .line 192
    iget v3, p1, Logx;->s:I

    .line 193
    .line 194
    if-eqz v1, :cond_4

    .line 195
    .line 196
    if-ne v1, v3, :cond_7

    .line 197
    .line 198
    iget-boolean p0, p0, Logx;->p:Z

    .line 199
    .line 200
    iget-boolean p1, p1, Logx;->p:Z

    .line 201
    .line 202
    if-ne p0, p1, :cond_7

    .line 203
    .line 204
    goto :goto_4

    .line 205
    :cond_4
    throw v4

    .line 206
    :cond_5
    throw v4

    .line 207
    :cond_6
    throw v4

    .line 208
    :cond_7
    move v0, v2

    .line 209
    :cond_8
    :goto_4
    return v0
.end method

.method public final hashCode()I
    .locals 9

    .line 1
    iget v0, p0, Logx;->q:I

    .line 2
    .line 3
    invoke-static {v0}, La;->aL(I)V

    .line 4
    .line 5
    .line 6
    const v1, 0xf4243

    .line 7
    .line 8
    .line 9
    xor-int/2addr v0, v1

    .line 10
    iget v2, p0, Logx;->b:F

    .line 11
    .line 12
    const v3, -0x2aff6277

    .line 13
    .line 14
    .line 15
    mul-int/2addr v0, v3

    .line 16
    iget v4, p0, Logx;->a:I

    .line 17
    .line 18
    xor-int/2addr v0, v4

    .line 19
    mul-int/2addr v0, v1

    .line 20
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    xor-int/2addr v0, v2

    .line 25
    iget v2, p0, Logx;->d:F

    .line 26
    .line 27
    mul-int/2addr v0, v1

    .line 28
    iget v4, p0, Logx;->c:I

    .line 29
    .line 30
    xor-int/2addr v0, v4

    .line 31
    mul-int/2addr v0, v1

    .line 32
    invoke-static {v2}, Ljava/lang/Float;->floatToIntBits(F)I

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    xor-int/2addr v0, v2

    .line 37
    iget-object v2, p0, Logx;->f:Ljava/util/function/Supplier;

    .line 38
    .line 39
    const/4 v4, 0x0

    .line 40
    if-nez v2, :cond_0

    .line 41
    .line 42
    move v2, v4

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    invoke-static {v2}, Lk$$ExternalSyntheticApiModelOutline0;->m(Ljava/util/function/Supplier;)I

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    :goto_0
    iget-boolean v5, p0, Logx;->e:Z

    .line 49
    .line 50
    const/16 v6, 0x4cf

    .line 51
    .line 52
    const/4 v7, 0x1

    .line 53
    const/16 v8, 0x4d5

    .line 54
    .line 55
    if-eq v7, v5, :cond_1

    .line 56
    .line 57
    move v5, v8

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    move v5, v6

    .line 60
    :goto_1
    mul-int/2addr v0, v1

    .line 61
    xor-int/2addr v0, v5

    .line 62
    mul-int/2addr v0, v1

    .line 63
    xor-int/2addr v0, v2

    .line 64
    mul-int/2addr v0, v1

    .line 65
    iget v2, p0, Logx;->g:I

    .line 66
    .line 67
    xor-int/2addr v0, v2

    .line 68
    mul-int/2addr v0, v1

    .line 69
    iget v2, p0, Logx;->h:I

    .line 70
    .line 71
    xor-int/2addr v0, v2

    .line 72
    mul-int/2addr v0, v1

    .line 73
    iget v2, p0, Logx;->i:I

    .line 74
    .line 75
    xor-int/2addr v0, v2

    .line 76
    mul-int/2addr v0, v3

    .line 77
    xor-int/2addr v0, v8

    .line 78
    mul-int/2addr v0, v1

    .line 79
    iget-object v2, p0, Logx;->j:Ljava/lang/CharSequence;

    .line 80
    .line 81
    if-nez v2, :cond_2

    .line 82
    .line 83
    move v2, v4

    .line 84
    goto :goto_2

    .line 85
    :cond_2
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    :goto_2
    xor-int/2addr v0, v2

    .line 90
    mul-int/2addr v0, v1

    .line 91
    iget-boolean v2, p0, Logx;->k:Z

    .line 92
    .line 93
    if-eq v7, v2, :cond_3

    .line 94
    .line 95
    move v2, v8

    .line 96
    goto :goto_3

    .line 97
    :cond_3
    move v2, v6

    .line 98
    :goto_3
    xor-int/2addr v0, v2

    .line 99
    iget-object v2, p0, Logx;->t:Logv;

    .line 100
    .line 101
    if-nez v2, :cond_4

    .line 102
    .line 103
    move v2, v4

    .line 104
    goto :goto_4

    .line 105
    :cond_4
    invoke-virtual {v2}, Logv;->hashCode()I

    .line 106
    .line 107
    .line 108
    move-result v2

    .line 109
    :goto_4
    const v5, 0x22cd8cdb

    .line 110
    .line 111
    .line 112
    mul-int/2addr v0, v5

    .line 113
    xor-int/2addr v0, v2

    .line 114
    mul-int/2addr v0, v1

    .line 115
    xor-int/2addr v0, v8

    .line 116
    mul-int/2addr v0, v1

    .line 117
    iget v2, p0, Logx;->l:I

    .line 118
    .line 119
    xor-int/2addr v0, v2

    .line 120
    mul-int/2addr v0, v1

    .line 121
    xor-int/2addr v0, v8

    .line 122
    mul-int/2addr v0, v1

    .line 123
    iget-boolean v2, p0, Logx;->m:Z

    .line 124
    .line 125
    if-eq v7, v2, :cond_5

    .line 126
    .line 127
    move v2, v8

    .line 128
    goto :goto_5

    .line 129
    :cond_5
    move v2, v6

    .line 130
    :goto_5
    xor-int/2addr v0, v2

    .line 131
    mul-int/2addr v0, v3

    .line 132
    iget-object v2, p0, Logx;->u:Lacjv;

    .line 133
    .line 134
    if-eqz v2, :cond_6

    .line 135
    .line 136
    invoke-virtual {v2}, Lacjv;->hashCode()I

    .line 137
    .line 138
    .line 139
    move-result v4

    .line 140
    :cond_6
    xor-int/2addr v0, v4

    .line 141
    mul-int/2addr v0, v1

    .line 142
    iget-boolean v2, p0, Logx;->n:Z

    .line 143
    .line 144
    if-eq v7, v2, :cond_7

    .line 145
    .line 146
    move v2, v8

    .line 147
    goto :goto_6

    .line 148
    :cond_7
    move v2, v6

    .line 149
    :goto_6
    xor-int/2addr v0, v2

    .line 150
    mul-int/2addr v0, v1

    .line 151
    iget-boolean v2, p0, Logx;->o:Z

    .line 152
    .line 153
    if-eq v7, v2, :cond_8

    .line 154
    .line 155
    move v2, v8

    .line 156
    goto :goto_7

    .line 157
    :cond_8
    move v2, v6

    .line 158
    :goto_7
    xor-int/2addr v0, v2

    .line 159
    mul-int/2addr v0, v1

    .line 160
    iget v2, p0, Logx;->r:I

    .line 161
    .line 162
    invoke-static {v2}, La;->aL(I)V

    .line 163
    .line 164
    .line 165
    xor-int/2addr v0, v2

    .line 166
    mul-int/2addr v0, v1

    .line 167
    iget v2, p0, Logx;->s:I

    .line 168
    .line 169
    invoke-static {v2}, La;->aL(I)V

    .line 170
    .line 171
    .line 172
    xor-int/2addr v0, v2

    .line 173
    mul-int/2addr v0, v1

    .line 174
    iget-boolean p0, p0, Logx;->p:Z

    .line 175
    .line 176
    if-eq v7, p0, :cond_9

    .line 177
    .line 178
    move v6, v8

    .line 179
    :cond_9
    xor-int/2addr v0, v6

    .line 180
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Logx;->q:I

    .line 4
    .line 5
    const-string v2, "null"

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    const/4 v4, 0x1

    .line 9
    if-eq v1, v4, :cond_1

    .line 10
    .line 11
    if-eq v1, v3, :cond_0

    .line 12
    .line 13
    move-object v1, v2

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const-string v1, "VERTICAL"

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    const-string v1, "HORIZONTAL"

    .line 19
    .line 20
    :goto_0
    iget v5, v0, Logx;->a:I

    .line 21
    .line 22
    iget v6, v0, Logx;->b:F

    .line 23
    .line 24
    iget v7, v0, Logx;->c:I

    .line 25
    .line 26
    iget v8, v0, Logx;->d:F

    .line 27
    .line 28
    iget-boolean v9, v0, Logx;->e:Z

    .line 29
    .line 30
    iget-object v10, v0, Logx;->f:Ljava/util/function/Supplier;

    .line 31
    .line 32
    iget v11, v0, Logx;->g:I

    .line 33
    .line 34
    iget v12, v0, Logx;->h:I

    .line 35
    .line 36
    iget v13, v0, Logx;->i:I

    .line 37
    .line 38
    iget-object v14, v0, Logx;->j:Ljava/lang/CharSequence;

    .line 39
    .line 40
    iget-boolean v15, v0, Logx;->k:Z

    .line 41
    .line 42
    iget-object v3, v0, Logx;->t:Logv;

    .line 43
    .line 44
    iget v4, v0, Logx;->l:I

    .line 45
    .line 46
    move-object/from16 v17, v2

    .line 47
    .line 48
    iget-boolean v2, v0, Logx;->m:Z

    .line 49
    .line 50
    move-object/from16 v18, v3

    .line 51
    .line 52
    iget-object v3, v0, Logx;->u:Lacjv;

    .line 53
    .line 54
    move-object/from16 v19, v3

    .line 55
    .line 56
    iget-boolean v3, v0, Logx;->n:Z

    .line 57
    .line 58
    move-object/from16 v20, v10

    .line 59
    .line 60
    iget-boolean v10, v0, Logx;->o:Z

    .line 61
    .line 62
    move-object/from16 v21, v14

    .line 63
    .line 64
    iget v14, v0, Logx;->r:I

    .line 65
    .line 66
    move/from16 v22, v10

    .line 67
    .line 68
    invoke-static/range {v20 .. v20}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v10

    .line 72
    move/from16 v20, v3

    .line 73
    .line 74
    invoke-static/range {v21 .. v21}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    move/from16 v21, v2

    .line 79
    .line 80
    invoke-static/range {v18 .. v18}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    move/from16 v18, v4

    .line 85
    .line 86
    invoke-static/range {v19 .. v19}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    const-string v19, "UNKNOWN"

    .line 91
    .line 92
    move-object/from16 v23, v4

    .line 93
    .line 94
    const/4 v4, 0x1

    .line 95
    if-eq v14, v4, :cond_4

    .line 96
    .line 97
    const/4 v4, 0x2

    .line 98
    if-eq v14, v4, :cond_3

    .line 99
    .line 100
    const/4 v4, 0x3

    .line 101
    if-eq v14, v4, :cond_2

    .line 102
    .line 103
    move-object/from16 v4, v17

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_2
    const-string v4, "HIGH_LIGHT_ON_SINGLE_TAP"

    .line 107
    .line 108
    goto :goto_1

    .line 109
    :cond_3
    const-string v4, "HIGH_LIGHT_LAST_ONE"

    .line 110
    .line 111
    goto :goto_1

    .line 112
    :cond_4
    move-object/from16 v4, v19

    .line 113
    .line 114
    :goto_1
    iget v14, v0, Logx;->s:I

    .line 115
    .line 116
    move-object/from16 v24, v4

    .line 117
    .line 118
    const/4 v4, 0x1

    .line 119
    if-eq v14, v4, :cond_6

    .line 120
    .line 121
    const/4 v4, 0x2

    .line 122
    if-eq v14, v4, :cond_5

    .line 123
    .line 124
    move-object/from16 v4, v17

    .line 125
    .line 126
    goto :goto_2

    .line 127
    :cond_5
    const-string v4, "SCROLL_TO_OWN_CATEGORY"

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_6
    move-object/from16 v4, v19

    .line 131
    .line 132
    :goto_2
    iget-boolean v0, v0, Logx;->p:Z

    .line 133
    .line 134
    new-instance v14, Ljava/lang/StringBuilder;

    .line 135
    .line 136
    move/from16 v16, v0

    .line 137
    .line 138
    const-string v0, "EmojiPickerUiOptions{headerLayoutOrientation="

    .line 139
    .line 140
    invoke-direct {v14, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v14, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    const-string v0, ", headerIconSelectedOverrideTint=0, columns="

    .line 147
    .line 148
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    invoke-virtual {v14, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    const-string v0, ", rows="

    .line 155
    .line 156
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 157
    .line 158
    .line 159
    invoke-virtual {v14, v6}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    const-string v0, ", rowHeight="

    .line 163
    .line 164
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    invoke-virtual {v14, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 168
    .line 169
    .line 170
    const-string v0, ", defaultEmojiSize="

    .line 171
    .line 172
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    invoke-virtual {v14, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    const-string v0, ", emojiScalingEnabled="

    .line 179
    .line 180
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    invoke-virtual {v14, v9}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 184
    .line 185
    .line 186
    const-string v0, ", fontScaleProvider="

    .line 187
    .line 188
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 189
    .line 190
    .line 191
    invoke-virtual {v14, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    const-string v0, ", maxRecentCount="

    .line 195
    .line 196
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 197
    .line 198
    .line 199
    invoke-virtual {v14, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    const-string v0, ", poolSize="

    .line 203
    .line 204
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    invoke-virtual {v14, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 208
    .line 209
    .line 210
    const-string v0, ", minRowsPerCategory="

    .line 211
    .line 212
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 213
    .line 214
    .line 215
    invoke-virtual {v14, v13}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 216
    .line 217
    .line 218
    const-string v0, ", emojiIconBackground=0, hideCategoryTitle=false, selectedEmoji="

    .line 219
    .line 220
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 221
    .line 222
    .line 223
    invoke-virtual {v14, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 224
    .line 225
    .line 226
    const-string v0, ", displayEmojiVariants="

    .line 227
    .line 228
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 229
    .line 230
    .line 231
    invoke-virtual {v14, v15}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 232
    .line 233
    .line 234
    const-string v0, ", emojiPlaceHolderDrawable=0, customEmojiTypeface=0, popupViewController="

    .line 235
    .line 236
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 237
    .line 238
    .line 239
    invoke-virtual {v14, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 240
    .line 241
    .line 242
    const-string v0, ", popupWindowFocusable=false, categoryIconMinWidth="

    .line 243
    .line 244
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    move/from16 v0, v18

    .line 248
    .line 249
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 250
    .line 251
    .line 252
    const-string v0, ", headerIconsFillSpace=false, enableHeaderIconPeek="

    .line 253
    .line 254
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    move/from16 v0, v21

    .line 258
    .line 259
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    const-string v0, ", popupWindowBackgroundDrawable=null, emojiPickerUiBehavior="

    .line 263
    .line 264
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 265
    .line 266
    .line 267
    move-object/from16 v0, v23

    .line 268
    .line 269
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 270
    .line 271
    .line 272
    const-string v0, ", scrollToHeaderPositionOnCategoryChange="

    .line 273
    .line 274
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 275
    .line 276
    .line 277
    move/from16 v0, v20

    .line 278
    .line 279
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 280
    .line 281
    .line 282
    const-string v0, ", enableHorizontalCategoryStartMargin="

    .line 283
    .line 284
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 285
    .line 286
    .line 287
    move/from16 v0, v22

    .line 288
    .line 289
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 290
    .line 291
    .line 292
    const-string v0, ", highLightSelectedEmojiStatus="

    .line 293
    .line 294
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 295
    .line 296
    .line 297
    move-object/from16 v0, v24

    .line 298
    .line 299
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 300
    .line 301
    .line 302
    const-string v0, ", scrollToInitialEmojiOption="

    .line 303
    .line 304
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 305
    .line 306
    .line 307
    invoke-virtual {v14, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 308
    .line 309
    .line 310
    const-string v0, ", useTitleCaseCategoryNames="

    .line 311
    .line 312
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 313
    .line 314
    .line 315
    move/from16 v0, v16

    .line 316
    .line 317
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 318
    .line 319
    .line 320
    const/16 v0, 0x7d

    .line 321
    .line 322
    invoke-virtual {v14, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 323
    .line 324
    .line 325
    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    return-object v0
.end method
