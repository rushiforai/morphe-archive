.class public final Leqq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:F

.field public b:I

.field public c:F

.field public d:Lwyx;

.field public e:I

.field public f:I

.field public g:I

.field public h:Z

.field public i:I

.field public j:I

.field public k:I

.field public l:I

.field public m:S

.field public n:Ljava/lang/Object;

.field public o:Ljava/lang/Object;

.field public p:Ljava/lang/Object;

.field public q:Ljava/lang/Object;

.field public r:Ljava/lang/Object;

.field public s:Ljava/lang/Object;


# virtual methods
.method public final a()Leqr;
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-short v1, v0, Leqq;->m:S

    .line 4
    .line 5
    const/16 v2, 0x1fff

    .line 6
    .line 7
    if-ne v1, v2, :cond_0

    .line 8
    .line 9
    iget-object v1, v0, Leqq;->n:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget-object v7, v0, Leqq;->d:Lwyx;

    .line 14
    .line 15
    if-eqz v7, :cond_0

    .line 16
    .line 17
    iget-object v2, v0, Leqq;->q:Ljava/lang/Object;

    .line 18
    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    iget-object v3, v0, Leqq;->s:Ljava/lang/Object;

    .line 22
    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    move-object v4, v2

    .line 26
    new-instance v2, Leqr;

    .line 27
    .line 28
    move-object v5, v4

    .line 29
    iget v4, v0, Leqq;->a:F

    .line 30
    .line 31
    move-object v6, v5

    .line 32
    iget v5, v0, Leqq;->b:I

    .line 33
    .line 34
    move-object v8, v6

    .line 35
    iget v6, v0, Leqq;->c:F

    .line 36
    .line 37
    move-object v9, v8

    .line 38
    iget v8, v0, Leqq;->e:I

    .line 39
    .line 40
    move-object v10, v9

    .line 41
    iget v9, v0, Leqq;->f:I

    .line 42
    .line 43
    move-object v11, v10

    .line 44
    iget v10, v0, Leqq;->g:I

    .line 45
    .line 46
    move-object v12, v11

    .line 47
    iget-object v11, v0, Leqq;->o:Ljava/lang/Object;

    .line 48
    .line 49
    move-object v13, v12

    .line 50
    iget-boolean v12, v0, Leqq;->h:Z

    .line 51
    .line 52
    move-object v14, v13

    .line 53
    iget v13, v0, Leqq;->i:I

    .line 54
    .line 55
    move-object v15, v14

    .line 56
    iget v14, v0, Leqq;->j:I

    .line 57
    .line 58
    move-object/from16 v16, v15

    .line 59
    .line 60
    iget v15, v0, Leqq;->k:I

    .line 61
    .line 62
    move-object/from16 v17, v1

    .line 63
    .line 64
    iget-object v1, v0, Leqq;->p:Ljava/lang/Object;

    .line 65
    .line 66
    move-object/from16 v18, v1

    .line 67
    .line 68
    iget v1, v0, Leqq;->l:I

    .line 69
    .line 70
    iget-object v0, v0, Leqq;->r:Ljava/lang/Object;

    .line 71
    .line 72
    move-object/from16 v19, v0

    .line 73
    .line 74
    check-cast v19, Lera;

    .line 75
    .line 76
    move-object/from16 v0, v18

    .line 77
    .line 78
    check-cast v0, Ljava/io/File;

    .line 79
    .line 80
    move-object/from16 v20, v3

    .line 81
    .line 82
    check-cast v20, Lerm;

    .line 83
    .line 84
    move-object/from16 v18, v16

    .line 85
    .line 86
    check-cast v18, Lepk;

    .line 87
    .line 88
    move-object/from16 v3, v17

    .line 89
    .line 90
    check-cast v3, Lwyx;

    .line 91
    .line 92
    move-object/from16 v16, v0

    .line 93
    .line 94
    move/from16 v17, v1

    .line 95
    .line 96
    invoke-direct/range {v2 .. v20}, Leqr;-><init>(Lwyx;FIFLwyx;IIILeqy;ZIIILjava/io/File;ILepk;Lera;Lerm;)V

    .line 97
    .line 98
    .line 99
    return-object v2

    .line 100
    :cond_0
    new-instance v1, Ljava/lang/StringBuilder;

    .line 101
    .line 102
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 103
    .line 104
    .line 105
    iget-object v2, v0, Leqq;->n:Ljava/lang/Object;

    .line 106
    .line 107
    if-nez v2, :cond_1

    .line 108
    .line 109
    const-string v2, " messages"

    .line 110
    .line 111
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    :cond_1
    iget-short v2, v0, Leqq;->m:S

    .line 115
    .line 116
    and-int/lit8 v2, v2, 0x1

    .line 117
    .line 118
    if-nez v2, :cond_2

    .line 119
    .line 120
    const-string v2, " temperature"

    .line 121
    .line 122
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    :cond_2
    iget-short v2, v0, Leqq;->m:S

    .line 126
    .line 127
    and-int/lit8 v2, v2, 0x2

    .line 128
    .line 129
    if-nez v2, :cond_3

    .line 130
    .line 131
    const-string v2, " topK"

    .line 132
    .line 133
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    :cond_3
    iget-short v2, v0, Leqq;->m:S

    .line 137
    .line 138
    and-int/lit8 v2, v2, 0x4

    .line 139
    .line 140
    if-nez v2, :cond_4

    .line 141
    .line 142
    const-string v2, " topP"

    .line 143
    .line 144
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 145
    .line 146
    .line 147
    :cond_4
    iget-object v2, v0, Leqq;->d:Lwyx;

    .line 148
    .line 149
    if-nez v2, :cond_5

    .line 150
    .line 151
    const-string v2, " stopTokensList"

    .line 152
    .line 153
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    :cond_5
    iget-short v2, v0, Leqq;->m:S

    .line 157
    .line 158
    and-int/lit8 v2, v2, 0x8

    .line 159
    .line 160
    if-nez v2, :cond_6

    .line 161
    .line 162
    const-string v2, " targetReplyLengthMin"

    .line 163
    .line 164
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    :cond_6
    iget-short v2, v0, Leqq;->m:S

    .line 168
    .line 169
    and-int/lit8 v2, v2, 0x10

    .line 170
    .line 171
    if-nez v2, :cond_7

    .line 172
    .line 173
    const-string v2, " targetReplyLengthMax"

    .line 174
    .line 175
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 176
    .line 177
    .line 178
    :cond_7
    iget-short v2, v0, Leqq;->m:S

    .line 179
    .line 180
    and-int/lit8 v2, v2, 0x20

    .line 181
    .line 182
    if-nez v2, :cond_8

    .line 183
    .line 184
    const-string v2, " numSamples"

    .line 185
    .line 186
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 187
    .line 188
    .line 189
    :cond_8
    iget-short v2, v0, Leqq;->m:S

    .line 190
    .line 191
    and-int/lit8 v2, v2, 0x40

    .line 192
    .line 193
    if-nez v2, :cond_9

    .line 194
    .line 195
    const-string v2, " shouldApplySafetyFilter"

    .line 196
    .line 197
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 198
    .line 199
    .line 200
    :cond_9
    iget-short v2, v0, Leqq;->m:S

    .line 201
    .line 202
    and-int/lit16 v2, v2, 0x80

    .line 203
    .line 204
    if-nez v2, :cond_a

    .line 205
    .line 206
    const-string v2, " preferredImageWidth"

    .line 207
    .line 208
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    :cond_a
    iget-short v2, v0, Leqq;->m:S

    .line 212
    .line 213
    and-int/lit16 v2, v2, 0x100

    .line 214
    .line 215
    if-nez v2, :cond_b

    .line 216
    .line 217
    const-string v2, " preferredImageHeight"

    .line 218
    .line 219
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 220
    .line 221
    .line 222
    :cond_b
    iget-short v2, v0, Leqq;->m:S

    .line 223
    .line 224
    and-int/lit16 v2, v2, 0x200

    .line 225
    .line 226
    if-nez v2, :cond_c

    .line 227
    .line 228
    const-string v2, " numSoftTokens"

    .line 229
    .line 230
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 231
    .line 232
    .line 233
    :cond_c
    iget-short v2, v0, Leqq;->m:S

    .line 234
    .line 235
    and-int/lit16 v2, v2, 0x400

    .line 236
    .line 237
    if-nez v2, :cond_d

    .line 238
    .line 239
    const-string v2, " rngSeed"

    .line 240
    .line 241
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 242
    .line 243
    .line 244
    :cond_d
    iget-object v2, v0, Leqq;->q:Ljava/lang/Object;

    .line 245
    .line 246
    if-nez v2, :cond_e

    .line 247
    .line 248
    const-string v2, " userProperties"

    .line 249
    .line 250
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 251
    .line 252
    .line 253
    :cond_e
    iget-short v2, v0, Leqq;->m:S

    .line 254
    .line 255
    and-int/lit16 v2, v2, 0x800

    .line 256
    .line 257
    if-nez v2, :cond_f

    .line 258
    .line 259
    const-string v2, " overrideRequestKind"

    .line 260
    .line 261
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 262
    .line 263
    .line 264
    :cond_f
    iget-short v2, v0, Leqq;->m:S

    .line 265
    .line 266
    and-int/lit16 v2, v2, 0x1000

    .line 267
    .line 268
    if-nez v2, :cond_10

    .line 269
    .line 270
    const-string v2, " enableThinking"

    .line 271
    .line 272
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 273
    .line 274
    .line 275
    :cond_10
    iget-object v0, v0, Leqq;->s:Ljava/lang/Object;

    .line 276
    .line 277
    if-nez v0, :cond_11

    .line 278
    .line 279
    const-string v0, " tools"

    .line 280
    .line 281
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 282
    .line 283
    .line 284
    :cond_11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 285
    .line 286
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v1

    .line 290
    const-string v2, "Missing required properties:"

    .line 291
    .line 292
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v1

    .line 296
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    throw v0
.end method

.method public final b(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Leqq;->n:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final c(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->g:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final d(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->k:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x200

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final e(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->j:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x100

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final f(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->i:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x80

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final g(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Leqq;->d:Lwyx;

    .line 6
    .line 7
    return-void
.end method

.method public final h(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->f:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->e:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final j(F)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->a:F

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x1

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final k(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->b:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x2

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final l(F)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->c:F

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final m(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->k:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x400

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final n(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->j:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x80

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final o(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->i:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final p(I)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->l:I

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x100

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final q(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Leqq;->p:Ljava/lang/Object;

    .line 6
    .line 7
    return-void
.end method

.method public final r(F)V
    .locals 0

    .line 1
    iput p1, p0, Leqq;->c:F

    .line 2
    .line 3
    iget-short p1, p0, Leqq;->m:S

    .line 4
    .line 5
    or-int/lit16 p1, p1, 0x800

    .line 6
    .line 7
    int-to-short p1, p1

    .line 8
    iput-short p1, p0, Leqq;->m:S

    .line 9
    .line 10
    return-void
.end method

.method public final s()V
    .locals 1

    .line 1
    iget-short v0, p0, Leqq;->m:S

    .line 2
    .line 3
    or-int/lit16 v0, v0, 0x1000

    .line 4
    .line 5
    int-to-short v0, v0

    .line 6
    iput-short v0, p0, Leqq;->m:S

    .line 7
    .line 8
    return-void
.end method

.method public final t()V
    .locals 1

    .line 1
    iget-short v0, p0, Leqq;->m:S

    .line 2
    .line 3
    or-int/lit16 v0, v0, 0x200

    .line 4
    .line 5
    int-to-short v0, v0

    .line 6
    iput-short v0, p0, Leqq;->m:S

    .line 7
    .line 8
    return-void
.end method
