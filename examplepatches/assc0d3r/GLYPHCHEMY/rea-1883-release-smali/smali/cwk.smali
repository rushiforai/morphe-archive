.class public abstract Lcwk;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Z

.field public b:Ljava/util/UUID;

.field public c:Ldbg;

.field public final d:Ljava/util/Set;

.field private final e:Ljava/lang/Class;


# direct methods
.method public constructor <init>(Ljava/lang/Class;)V
    .locals 36

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    move-object/from16 v1, p1

    .line 7
    .line 8
    iput-object v1, v0, Lcwk;->e:Ljava/lang/Class;

    .line 9
    .line 10
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const-string v3, "randomUUID(...)"

    .line 15
    .line 16
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    iput-object v2, v0, Lcwk;->b:Ljava/util/UUID;

    .line 20
    .line 21
    new-instance v2, Ldbg;

    .line 22
    .line 23
    iget-object v3, v0, Lcwk;->b:Ljava/util/UUID;

    .line 24
    .line 25
    invoke-virtual {v3}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    const-string v4, "toString(...)"

    .line 30
    .line 31
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    const-string v4, "getName(...)"

    .line 39
    .line 40
    invoke-static {v5, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    if-nez v3, :cond_0

    .line 44
    .line 45
    const-string v4, "id"

    .line 46
    .line 47
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    if-nez v5, :cond_1

    .line 51
    .line 52
    const-string v4, "workerClassName_"

    .line 53
    .line 54
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :cond_1
    const/16 v34, 0x0

    .line 58
    .line 59
    const v35, 0x1fffffa

    .line 60
    .line 61
    .line 62
    const/4 v4, 0x0

    .line 63
    const/4 v6, 0x0

    .line 64
    const/4 v7, 0x0

    .line 65
    const/4 v8, 0x0

    .line 66
    const-wide/16 v9, 0x0

    .line 67
    .line 68
    const-wide/16 v11, 0x0

    .line 69
    .line 70
    const-wide/16 v13, 0x0

    .line 71
    .line 72
    const/4 v15, 0x0

    .line 73
    const/16 v16, 0x0

    .line 74
    .line 75
    const/16 v17, 0x0

    .line 76
    .line 77
    const-wide/16 v18, 0x0

    .line 78
    .line 79
    const-wide/16 v20, 0x0

    .line 80
    .line 81
    const-wide/16 v22, 0x0

    .line 82
    .line 83
    const-wide/16 v24, 0x0

    .line 84
    .line 85
    const/16 v26, 0x0

    .line 86
    .line 87
    const/16 v27, 0x0

    .line 88
    .line 89
    const/16 v28, 0x0

    .line 90
    .line 91
    const-wide/16 v29, 0x0

    .line 92
    .line 93
    const/16 v31, 0x0

    .line 94
    .line 95
    const/16 v32, 0x0

    .line 96
    .line 97
    const/16 v33, 0x0

    .line 98
    .line 99
    invoke-direct/range {v2 .. v35}, Ldbg;-><init>(Ljava/lang/String;Lcwi;Ljava/lang/String;Ljava/lang/String;Lcvl;Lcvl;JJJLcvj;IIJJJJZIIJIILjava/lang/String;Ljava/lang/Boolean;I)V

    .line 100
    .line 101
    .line 102
    iput-object v2, v0, Lcwk;->c:Ldbg;

    .line 103
    .line 104
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    filled-new-array {v1}, [Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    new-instance v2, Ljava/util/LinkedHashSet;

    .line 113
    .line 114
    const/4 v3, 0x1

    .line 115
    invoke-static {v3}, Lzws;->Y(I)I

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    invoke-direct {v2, v3}, Ljava/util/LinkedHashSet;-><init>(I)V

    .line 120
    .line 121
    .line 122
    invoke-static {v1, v2}, Lacsp;->G([Ljava/lang/Object;Ljava/util/Collection;)V

    .line 123
    .line 124
    .line 125
    iput-object v2, v0, Lcwk;->d:Ljava/util/Set;

    .line 126
    .line 127
    return-void
.end method


# virtual methods
.method public abstract a()Lluk;
.end method

.method public final b(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcwk;->d:Ljava/util/Set;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(JLjava/util/concurrent/TimeUnit;)V
    .locals 6

    .line 1
    if-nez p3, :cond_0

    .line 2
    .line 3
    const-string v0, "timeUnit"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Lcwk;->a:Z

    .line 10
    .line 11
    iget-object p0, p0, Lcwk;->c:Ldbg;

    .line 12
    .line 13
    iput v0, p0, Ldbg;->y:I

    .line 14
    .line 15
    invoke-virtual {p3, p1, p2}, Ljava/util/concurrent/TimeUnit;->toMillis(J)J

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    const-wide/32 p1, 0x112a880

    .line 20
    .line 21
    .line 22
    cmp-long p1, v0, p1

    .line 23
    .line 24
    if-lez p1, :cond_1

    .line 25
    .line 26
    invoke-static {}, Lcvy;->b()V

    .line 27
    .line 28
    .line 29
    sget-object p1, Ldbg;->a:Ljava/lang/String;

    .line 30
    .line 31
    const-string p2, "Backoff delay duration exceeds maximum value"

    .line 32
    .line 33
    invoke-static {p1, p2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 34
    .line 35
    .line 36
    :cond_1
    const-wide/16 p1, 0x2710

    .line 37
    .line 38
    cmp-long p1, v0, p1

    .line 39
    .line 40
    if-gez p1, :cond_2

    .line 41
    .line 42
    invoke-static {}, Lcvy;->b()V

    .line 43
    .line 44
    .line 45
    sget-object p1, Ldbg;->a:Ljava/lang/String;

    .line 46
    .line 47
    const-string p2, "Backoff delay duration less than minimum value"

    .line 48
    .line 49
    invoke-static {p1, p2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 50
    .line 51
    .line 52
    :cond_2
    const-wide/16 v2, 0x2710

    .line 53
    .line 54
    const-wide/32 v4, 0x112a880

    .line 55
    .line 56
    .line 57
    invoke-static/range {v0 .. v5}, Lacyo;->x(JJJ)J

    .line 58
    .line 59
    .line 60
    move-result-wide p1

    .line 61
    iput-wide p1, p0, Ldbg;->m:J

    .line 62
    .line 63
    return-void
.end method

.method public final d(Lcvj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcwk;->c:Ldbg;

    .line 2
    .line 3
    iput-object p1, p0, Ldbg;->k:Lcvj;

    .line 4
    .line 5
    return-void
.end method

.method public final e(Lcvl;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcwk;->c:Ldbg;

    .line 2
    .line 3
    iput-object p1, p0, Ldbg;->f:Lcvl;

    .line 4
    .line 5
    return-void
.end method

.method public final f(Ljava/lang/String;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcwk;->c:Ldbg;

    .line 2
    .line 3
    iput-object p1, p0, Ldbg;->w:Ljava/lang/String;

    .line 4
    .line 5
    return-void
.end method

.method public final g()Lluk;
    .locals 40

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Lcwk;->a()Lluk;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object v2, v0, Lcwk;->c:Ldbg;

    .line 8
    .line 9
    iget-object v2, v2, Ldbg;->k:Lcvj;

    .line 10
    .line 11
    invoke-virtual {v2}, Lcvj;->b()Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const/4 v4, 0x0

    .line 16
    const/4 v5, 0x1

    .line 17
    if-nez v3, :cond_0

    .line 18
    .line 19
    iget-boolean v3, v2, Lcvj;->e:Z

    .line 20
    .line 21
    if-nez v3, :cond_0

    .line 22
    .line 23
    iget-boolean v3, v2, Lcvj;->c:Z

    .line 24
    .line 25
    if-nez v3, :cond_0

    .line 26
    .line 27
    iget-boolean v2, v2, Lcvj;->d:Z

    .line 28
    .line 29
    if-nez v2, :cond_0

    .line 30
    .line 31
    move v2, v4

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    move v2, v5

    .line 34
    :goto_0
    iget-object v3, v0, Lcwk;->c:Ldbg;

    .line 35
    .line 36
    iget-boolean v6, v3, Ldbg;->q:Z

    .line 37
    .line 38
    if-eqz v6, :cond_2

    .line 39
    .line 40
    if-nez v2, :cond_1

    .line 41
    .line 42
    iget-wide v6, v3, Ldbg;->h:J

    .line 43
    .line 44
    const-wide/16 v8, 0x0

    .line 45
    .line 46
    cmp-long v2, v6, v8

    .line 47
    .line 48
    if-lez v2, :cond_2

    .line 49
    .line 50
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 51
    .line 52
    const-string v1, "Expedited jobs cannot be delayed"

    .line 53
    .line 54
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw v0

    .line 58
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 59
    .line 60
    const-string v1, "Expedited jobs only support network and storage constraints"

    .line 61
    .line 62
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw v0

    .line 66
    :cond_2
    iget-object v2, v3, Ldbg;->w:Ljava/lang/String;

    .line 67
    .line 68
    const/16 v6, 0x7f

    .line 69
    .line 70
    if-nez v2, :cond_5

    .line 71
    .line 72
    iget-object v2, v3, Ldbg;->d:Ljava/lang/String;

    .line 73
    .line 74
    const-string v7, "."

    .line 75
    .line 76
    filled-new-array {v7}, [Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    invoke-static {v2, v7, v4}, Lacyo;->ax(Ljava/lang/CharSequence;[Ljava/lang/String;I)Ljava/util/List;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 85
    .line 86
    .line 87
    move-result v7

    .line 88
    if-ne v7, v5, :cond_3

    .line 89
    .line 90
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    check-cast v2, Ljava/lang/String;

    .line 95
    .line 96
    goto :goto_1

    .line 97
    :cond_3
    invoke-static {v2}, Lzws;->aQ(Ljava/util/List;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    check-cast v2, Ljava/lang/String;

    .line 102
    .line 103
    :goto_1
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    if-le v4, v6, :cond_4

    .line 108
    .line 109
    invoke-static {v2, v6}, Lacyo;->aA(Ljava/lang/String;I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    :cond_4
    iput-object v2, v3, Ldbg;->w:Ljava/lang/String;

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_5
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 117
    .line 118
    .line 119
    move-result v4

    .line 120
    if-le v4, v6, :cond_6

    .line 121
    .line 122
    invoke-static {v2, v6}, Lacyo;->aA(Ljava/lang/String;I)Ljava/lang/String;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    iput-object v2, v3, Ldbg;->w:Ljava/lang/String;

    .line 127
    .line 128
    :cond_6
    :goto_2
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    const-string v3, "randomUUID(...)"

    .line 133
    .line 134
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    if-nez v2, :cond_7

    .line 138
    .line 139
    const-string v3, "id"

    .line 140
    .line 141
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    :cond_7
    iput-object v2, v0, Lcwk;->b:Ljava/util/UUID;

    .line 145
    .line 146
    new-instance v3, Ldbg;

    .line 147
    .line 148
    invoke-virtual {v2}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    const-string v2, "toString(...)"

    .line 153
    .line 154
    invoke-static {v4, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    iget-object v2, v0, Lcwk;->c:Ldbg;

    .line 158
    .line 159
    if-nez v4, :cond_8

    .line 160
    .line 161
    const-string v5, "newId"

    .line 162
    .line 163
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    :cond_8
    if-nez v2, :cond_9

    .line 167
    .line 168
    const-string v5, "other"

    .line 169
    .line 170
    invoke-static {v5}, Lacyo;->i(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    :cond_9
    iget-object v6, v2, Ldbg;->d:Ljava/lang/String;

    .line 174
    .line 175
    iget-object v5, v2, Ldbg;->c:Lcwi;

    .line 176
    .line 177
    iget-object v7, v2, Ldbg;->e:Ljava/lang/String;

    .line 178
    .line 179
    new-instance v8, Lcvl;

    .line 180
    .line 181
    iget-object v9, v2, Ldbg;->f:Lcvl;

    .line 182
    .line 183
    invoke-direct {v8, v9}, Lcvl;-><init>(Lcvl;)V

    .line 184
    .line 185
    .line 186
    new-instance v9, Lcvl;

    .line 187
    .line 188
    iget-object v10, v2, Ldbg;->g:Lcvl;

    .line 189
    .line 190
    invoke-direct {v9, v10}, Lcvl;-><init>(Lcvl;)V

    .line 191
    .line 192
    .line 193
    iget-wide v10, v2, Ldbg;->h:J

    .line 194
    .line 195
    iget-wide v12, v2, Ldbg;->i:J

    .line 196
    .line 197
    iget-wide v14, v2, Ldbg;->j:J

    .line 198
    .line 199
    move-object/from16 v37, v1

    .line 200
    .line 201
    new-instance v1, Lcvj;

    .line 202
    .line 203
    move-object/from16 v16, v3

    .line 204
    .line 205
    iget-object v3, v2, Ldbg;->k:Lcvj;

    .line 206
    .line 207
    invoke-direct {v1, v3}, Lcvj;-><init>(Lcvj;)V

    .line 208
    .line 209
    .line 210
    iget v3, v2, Ldbg;->l:I

    .line 211
    .line 212
    move-object/from16 v17, v1

    .line 213
    .line 214
    iget v1, v2, Ldbg;->y:I

    .line 215
    .line 216
    move/from16 v19, v3

    .line 217
    .line 218
    move-object/from16 v18, v4

    .line 219
    .line 220
    iget-wide v3, v2, Ldbg;->m:J

    .line 221
    .line 222
    move-wide/from16 v20, v3

    .line 223
    .line 224
    iget-wide v3, v2, Ldbg;->n:J

    .line 225
    .line 226
    move-wide/from16 v22, v3

    .line 227
    .line 228
    iget-wide v3, v2, Ldbg;->o:J

    .line 229
    .line 230
    move-wide/from16 v24, v3

    .line 231
    .line 232
    iget-wide v3, v2, Ldbg;->p:J

    .line 233
    .line 234
    move/from16 v26, v1

    .line 235
    .line 236
    iget-boolean v1, v2, Ldbg;->q:Z

    .line 237
    .line 238
    move/from16 v27, v1

    .line 239
    .line 240
    iget v1, v2, Ldbg;->z:I

    .line 241
    .line 242
    move/from16 v28, v1

    .line 243
    .line 244
    iget v1, v2, Ldbg;->r:I

    .line 245
    .line 246
    move-wide/from16 v29, v3

    .line 247
    .line 248
    iget-wide v3, v2, Ldbg;->t:J

    .line 249
    .line 250
    move/from16 v31, v1

    .line 251
    .line 252
    iget v1, v2, Ldbg;->u:I

    .line 253
    .line 254
    move/from16 v32, v1

    .line 255
    .line 256
    iget v1, v2, Ldbg;->v:I

    .line 257
    .line 258
    move/from16 v33, v1

    .line 259
    .line 260
    iget-object v1, v2, Ldbg;->w:Ljava/lang/String;

    .line 261
    .line 262
    iget-object v2, v2, Ldbg;->x:Ljava/lang/Boolean;

    .line 263
    .line 264
    const/high16 v36, 0x80000

    .line 265
    .line 266
    move-object/from16 v34, v1

    .line 267
    .line 268
    move-object/from16 v35, v2

    .line 269
    .line 270
    move-wide/from16 v38, v3

    .line 271
    .line 272
    move-object/from16 v3, v16

    .line 273
    .line 274
    move-object/from16 v16, v17

    .line 275
    .line 276
    move-object/from16 v4, v18

    .line 277
    .line 278
    move/from16 v17, v19

    .line 279
    .line 280
    move-wide/from16 v19, v20

    .line 281
    .line 282
    move-wide/from16 v21, v22

    .line 283
    .line 284
    move-wide/from16 v23, v24

    .line 285
    .line 286
    move/from16 v18, v26

    .line 287
    .line 288
    move-wide/from16 v25, v29

    .line 289
    .line 290
    move/from16 v29, v31

    .line 291
    .line 292
    move-wide/from16 v30, v38

    .line 293
    .line 294
    invoke-direct/range {v3 .. v36}, Ldbg;-><init>(Ljava/lang/String;Lcwi;Ljava/lang/String;Ljava/lang/String;Lcvl;Lcvl;JJJLcvj;IIJJJJZIIJIILjava/lang/String;Ljava/lang/Boolean;I)V

    .line 295
    .line 296
    .line 297
    iput-object v3, v0, Lcwk;->c:Ldbg;

    .line 298
    .line 299
    return-object v37
.end method
