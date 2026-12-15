.class public final Lfxl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private a:Ljava/lang/String;

.field private b:Ljava/lang/String;

.field private c:Ljava/lang/String;

.field private d:Ljava/lang/String;

.field private e:Ljava/lang/String;

.field private f:Ljava/lang/String;

.field private g:Ljava/lang/String;

.field private h:Ljava/lang/String;

.field private i:Ljava/lang/String;

.field private j:F

.field private k:F

.field private l:Z

.field private m:F

.field private n:F

.field private o:F

.field private p:B


# virtual methods
.method public final a()Lfxm;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-byte v1, v0, Lfxl;->p:B

    .line 4
    .line 5
    const/16 v2, 0x3f

    .line 6
    .line 7
    if-ne v1, v2, :cond_0

    .line 8
    .line 9
    iget-object v1, v0, Lfxl;->a:Ljava/lang/String;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget-object v1, v0, Lfxl;->b:Ljava/lang/String;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, v0, Lfxl;->c:Ljava/lang/String;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, v0, Lfxl;->d:Ljava/lang/String;

    .line 22
    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    iget-object v1, v0, Lfxl;->e:Ljava/lang/String;

    .line 26
    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    iget-object v1, v0, Lfxl;->f:Ljava/lang/String;

    .line 30
    .line 31
    if-eqz v1, :cond_0

    .line 32
    .line 33
    iget-object v1, v0, Lfxl;->g:Ljava/lang/String;

    .line 34
    .line 35
    if-eqz v1, :cond_0

    .line 36
    .line 37
    iget-object v1, v0, Lfxl;->h:Ljava/lang/String;

    .line 38
    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget-object v1, v0, Lfxl;->i:Ljava/lang/String;

    .line 42
    .line 43
    if-eqz v1, :cond_0

    .line 44
    .line 45
    new-instance v1, Lfxm;

    .line 46
    .line 47
    move-object v2, v1

    .line 48
    iget-object v1, v0, Lfxl;->a:Ljava/lang/String;

    .line 49
    .line 50
    move-object v3, v2

    .line 51
    iget-object v2, v0, Lfxl;->b:Ljava/lang/String;

    .line 52
    .line 53
    move-object v4, v3

    .line 54
    iget-object v3, v0, Lfxl;->c:Ljava/lang/String;

    .line 55
    .line 56
    move-object v5, v4

    .line 57
    iget-object v4, v0, Lfxl;->d:Ljava/lang/String;

    .line 58
    .line 59
    move-object v6, v5

    .line 60
    iget-object v5, v0, Lfxl;->e:Ljava/lang/String;

    .line 61
    .line 62
    move-object v7, v6

    .line 63
    iget-object v6, v0, Lfxl;->f:Ljava/lang/String;

    .line 64
    .line 65
    move-object v8, v7

    .line 66
    iget-object v7, v0, Lfxl;->g:Ljava/lang/String;

    .line 67
    .line 68
    move-object v9, v8

    .line 69
    iget-object v8, v0, Lfxl;->h:Ljava/lang/String;

    .line 70
    .line 71
    move-object v10, v9

    .line 72
    iget-object v9, v0, Lfxl;->i:Ljava/lang/String;

    .line 73
    .line 74
    move-object v11, v10

    .line 75
    iget v10, v0, Lfxl;->j:F

    .line 76
    .line 77
    move-object v12, v11

    .line 78
    iget v11, v0, Lfxl;->k:F

    .line 79
    .line 80
    move-object v13, v12

    .line 81
    iget-boolean v12, v0, Lfxl;->l:Z

    .line 82
    .line 83
    move-object v14, v13

    .line 84
    iget v13, v0, Lfxl;->m:F

    .line 85
    .line 86
    move-object v15, v14

    .line 87
    iget v14, v0, Lfxl;->n:F

    .line 88
    .line 89
    move-object/from16 v16, v15

    .line 90
    .line 91
    iget v15, v0, Lfxl;->o:F

    .line 92
    .line 93
    move-object/from16 v0, v16

    .line 94
    .line 95
    invoke-direct/range {v0 .. v15}, Lfxm;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;FFZFFF)V

    .line 96
    .line 97
    .line 98
    return-object v0

    .line 99
    :cond_0
    new-instance v1, Ljava/lang/StringBuilder;

    .line 100
    .line 101
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 102
    .line 103
    .line 104
    iget-object v2, v0, Lfxl;->a:Ljava/lang/String;

    .line 105
    .line 106
    if-nez v2, :cond_1

    .line 107
    .line 108
    const-string v2, " tokenTablePath"

    .line 109
    .line 110
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    :cond_1
    iget-object v2, v0, Lfxl;->b:Ljava/lang/String;

    .line 114
    .line 115
    if-nez v2, :cond_2

    .line 116
    .line 117
    const-string v2, " modelPath"

    .line 118
    .line 119
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    :cond_2
    iget-object v2, v0, Lfxl;->c:Ljava/lang/String;

    .line 123
    .line 124
    if-nez v2, :cond_3

    .line 125
    .line 126
    const-string v2, " emojiMappingPath"

    .line 127
    .line 128
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 129
    .line 130
    .line 131
    :cond_3
    iget-object v2, v0, Lfxl;->d:Ljava/lang/String;

    .line 132
    .line 133
    if-nez v2, :cond_4

    .line 134
    .line 135
    const-string v2, " ruleBasedPredictionPath"

    .line 136
    .line 137
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 138
    .line 139
    .line 140
    :cond_4
    iget-object v2, v0, Lfxl;->e:Ljava/lang/String;

    .line 141
    .line 142
    if-nez v2, :cond_5

    .line 143
    .line 144
    const-string v2, " conceptTablePath"

    .line 145
    .line 146
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    :cond_5
    iget-object v2, v0, Lfxl;->f:Ljava/lang/String;

    .line 150
    .line 151
    if-nez v2, :cond_6

    .line 152
    .line 153
    const-string v2, " queryMappingPath"

    .line 154
    .line 155
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    :cond_6
    iget-object v2, v0, Lfxl;->g:Ljava/lang/String;

    .line 159
    .line 160
    if-nez v2, :cond_7

    .line 161
    .line 162
    const-string v2, " emojiToEntityPath"

    .line 163
    .line 164
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    :cond_7
    iget-object v2, v0, Lfxl;->h:Ljava/lang/String;

    .line 168
    .line 169
    if-nez v2, :cond_8

    .line 170
    .line 171
    const-string v2, " blocklistFilePath"

    .line 172
    .line 173
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 174
    .line 175
    .line 176
    :cond_8
    iget-object v2, v0, Lfxl;->i:Ljava/lang/String;

    .line 177
    .line 178
    if-nez v2, :cond_9

    .line 179
    .line 180
    const-string v2, " conceptDisplayNameFilePath"

    .line 181
    .line 182
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 183
    .line 184
    .line 185
    :cond_9
    iget-byte v2, v0, Lfxl;->p:B

    .line 186
    .line 187
    and-int/lit8 v2, v2, 0x1

    .line 188
    .line 189
    if-nez v2, :cond_a

    .line 190
    .line 191
    const-string v2, " unkThreshold"

    .line 192
    .line 193
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 194
    .line 195
    .line 196
    :cond_a
    iget-byte v2, v0, Lfxl;->p:B

    .line 197
    .line 198
    and-int/lit8 v2, v2, 0x2

    .line 199
    .line 200
    if-nez v2, :cond_b

    .line 201
    .line 202
    const-string v2, " tenorQueryThreshold"

    .line 203
    .line 204
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    :cond_b
    iget-byte v2, v0, Lfxl;->p:B

    .line 208
    .line 209
    and-int/lit8 v2, v2, 0x4

    .line 210
    .line 211
    if-nez v2, :cond_c

    .line 212
    .line 213
    const-string v2, " hasTenorQueryThreshold"

    .line 214
    .line 215
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 216
    .line 217
    .line 218
    :cond_c
    iget-byte v2, v0, Lfxl;->p:B

    .line 219
    .line 220
    and-int/lit8 v2, v2, 0x8

    .line 221
    .line 222
    if-nez v2, :cond_d

    .line 223
    .line 224
    const-string v2, " queryPredictionSlope"

    .line 225
    .line 226
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 227
    .line 228
    .line 229
    :cond_d
    iget-byte v2, v0, Lfxl;->p:B

    .line 230
    .line 231
    and-int/lit8 v2, v2, 0x10

    .line 232
    .line 233
    if-nez v2, :cond_e

    .line 234
    .line 235
    const-string v2, " queryPredictionIntercept"

    .line 236
    .line 237
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 238
    .line 239
    .line 240
    :cond_e
    iget-byte v0, v0, Lfxl;->p:B

    .line 241
    .line 242
    and-int/lit8 v0, v0, 0x20

    .line 243
    .line 244
    if-nez v0, :cond_f

    .line 245
    .line 246
    const-string v0, " contextualEmojiKitchenThreshold"

    .line 247
    .line 248
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 249
    .line 250
    .line 251
    :cond_f
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 252
    .line 253
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    const-string v2, "Missing required properties:"

    .line 258
    .line 259
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 260
    .line 261
    .line 262
    move-result-object v1

    .line 263
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    throw v0
.end method

.method public final b(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->h:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null blocklistFilePath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final c(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->i:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null conceptDisplayNameFilePath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->e:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null conceptTablePath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final e(F)V
    .locals 0

    .line 1
    iput p1, p0, Lfxl;->o:F

    .line 2
    .line 3
    iget-byte p1, p0, Lfxl;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lfxl;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final f(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->c:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null emojiMappingPath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final g(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->g:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null emojiToEntityPath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final h(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lfxl;->l:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lfxl;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lfxl;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final i(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->b:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null modelPath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final j(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->f:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null queryMappingPath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final k(F)V
    .locals 0

    .line 1
    iput p1, p0, Lfxl;->n:F

    .line 2
    .line 3
    iget-byte p1, p0, Lfxl;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lfxl;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final l(F)V
    .locals 0

    .line 1
    iput p1, p0, Lfxl;->m:F

    .line 2
    .line 3
    iget-byte p1, p0, Lfxl;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lfxl;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final m(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->d:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null ruleBasedPredictionPath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final n(F)V
    .locals 0

    .line 1
    iput p1, p0, Lfxl;->k:F

    .line 2
    .line 3
    iget-byte p1, p0, Lfxl;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lfxl;->p:B

    .line 9
    .line 10
    return-void
.end method

.method public final o(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lfxl;->a:Ljava/lang/String;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null tokenTablePath"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final p(F)V
    .locals 0

    .line 1
    iput p1, p0, Lfxl;->j:F

    .line 2
    .line 3
    iget-byte p1, p0, Lfxl;->p:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lfxl;->p:B

    .line 9
    .line 10
    return-void
.end method
