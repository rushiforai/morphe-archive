.class public final Lcfq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lacul;

.field public final b:Lacul;

.field public c:Lcfm;

.field public d:I

.field public e:Lcfp;

.field public final f:Ladjd;

.field private final g:Ladjb;

.field private h:Z

.field private i:Z

.field private j:Z

.field private k:Z

.field private l:Z

.field private m:Z

.field private final n:Ladjd;

.field private final o:Lbam;

.field private final p:Lbam;

.field private final q:Lbam;


# direct methods
.method public constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lcfr;->a:Lcfr;

    .line 5
    .line 6
    invoke-static {v0}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    iput-object v0, p0, Lcfq;->f:Ladjd;

    .line 11
    .line 12
    new-instance v0, Lcfn;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-direct {v0, v1}, Lcfn;-><init>([B)V

    .line 16
    .line 17
    .line 18
    invoke-static {v0}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Lcfq;->n:Ladjd;

    .line 23
    .line 24
    new-instance v2, Ladin;

    .line 25
    .line 26
    invoke-direct {v2, v0, v1}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 27
    .line 28
    .line 29
    iput-object v2, p0, Lcfq;->g:Ladjb;

    .line 30
    .line 31
    new-instance v0, Lacul;

    .line 32
    .line 33
    invoke-direct {v0}, Lacul;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Lcfq;->a:Lacul;

    .line 37
    .line 38
    new-instance v0, Lacul;

    .line 39
    .line 40
    invoke-direct {v0}, Lacul;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object v0, p0, Lcfq;->b:Lacul;

    .line 44
    .line 45
    sget v0, Lban;->a:I

    .line 46
    .line 47
    new-instance v0, Lbam;

    .line 48
    .line 49
    const/4 v1, 0x6

    .line 50
    invoke-direct {v0, v1}, Lbam;-><init>(I)V

    .line 51
    .line 52
    .line 53
    iput-object v0, p0, Lcfq;->o:Lbam;

    .line 54
    .line 55
    new-instance v0, Lbam;

    .line 56
    .line 57
    invoke-direct {v0, v1}, Lbam;-><init>(I)V

    .line 58
    .line 59
    .line 60
    iput-object v0, p0, Lcfq;->p:Lbam;

    .line 61
    .line 62
    new-instance v0, Lbam;

    .line 63
    .line 64
    invoke-direct {v0, v1}, Lbam;-><init>(I)V

    .line 65
    .line 66
    .line 67
    iput-object v0, p0, Lcfq;->q:Lbam;

    .line 68
    .line 69
    return-void
.end method


# virtual methods
.method public final a(I)Lcfm;
    .locals 3

    .line 1
    iget-object v0, p0, Lcfq;->a:Lacul;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, -0x1

    .line 5
    if-eq p1, v2, :cond_4

    .line 6
    .line 7
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    move-object v2, v0

    .line 22
    check-cast v2, Lcfm;

    .line 23
    .line 24
    iget-boolean v2, v2, Lcfm;->e:Z

    .line 25
    .line 26
    if-nez v2, :cond_1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    move-object v0, v1

    .line 30
    :cond_1
    check-cast v0, Lcfm;

    .line 31
    .line 32
    if-nez v0, :cond_9

    .line 33
    .line 34
    iget-object p0, p0, Lcfq;->b:Lacul;

    .line 35
    .line 36
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-eqz p1, :cond_3

    .line 45
    .line 46
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    move-object v0, p1

    .line 51
    check-cast v0, Lcfm;

    .line 52
    .line 53
    iget-boolean v0, v0, Lcfm;->e:Z

    .line 54
    .line 55
    if-eqz v0, :cond_2

    .line 56
    .line 57
    move-object v1, p1

    .line 58
    goto :goto_2

    .line 59
    :cond_2
    goto :goto_1

    .line 60
    :cond_3
    :goto_2
    move-object v0, v1

    .line 61
    check-cast v0, Lcfm;

    .line 62
    .line 63
    goto :goto_6

    .line 64
    :cond_4
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_5

    .line 73
    .line 74
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    move-object v2, v0

    .line 79
    check-cast v2, Lcfm;

    .line 80
    .line 81
    iget-boolean v2, v2, Lcfm;->e:Z

    .line 82
    .line 83
    if-nez v2, :cond_6

    .line 84
    .line 85
    goto :goto_3

    .line 86
    :cond_5
    move-object v0, v1

    .line 87
    :cond_6
    check-cast v0, Lcfm;

    .line 88
    .line 89
    if-nez v0, :cond_9

    .line 90
    .line 91
    iget-object p0, p0, Lcfq;->b:Lacul;

    .line 92
    .line 93
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    if-eqz p1, :cond_8

    .line 102
    .line 103
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p1

    .line 107
    move-object v0, p1

    .line 108
    check-cast v0, Lcfm;

    .line 109
    .line 110
    iget-boolean v0, v0, Lcfm;->e:Z

    .line 111
    .line 112
    if-eqz v0, :cond_7

    .line 113
    .line 114
    move-object v1, p1

    .line 115
    goto :goto_5

    .line 116
    :cond_7
    goto :goto_4

    .line 117
    :cond_8
    :goto_5
    move-object v0, v1

    .line 118
    check-cast v0, Lcfm;

    .line 119
    .line 120
    :cond_9
    :goto_6
    return-object v0
.end method

.method public final b()V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lcfq;->a:Lacul;

    .line 4
    .line 5
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-nez v2, :cond_1

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    if-eqz v5, :cond_1

    .line 20
    .line 21
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    check-cast v5, Lcfm;

    .line 26
    .line 27
    iget-boolean v5, v5, Lcfm;->e:Z

    .line 28
    .line 29
    if-eqz v5, :cond_0

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    goto :goto_1

    .line 33
    :cond_0
    goto :goto_0

    .line 34
    :cond_1
    const/4 v2, 0x0

    .line 35
    :goto_1
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    if-nez v5, :cond_2

    .line 40
    .line 41
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    :goto_2
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    if-eqz v6, :cond_2

    .line 50
    .line 51
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    check-cast v6, Lcfm;

    .line 56
    .line 57
    goto :goto_2

    .line 58
    :cond_2
    iget-object v5, v0, Lcfq;->b:Lacul;

    .line 59
    .line 60
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 61
    .line 62
    .line 63
    move-result v6

    .line 64
    if-nez v6, :cond_4

    .line 65
    .line 66
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 71
    .line 72
    .line 73
    move-result v7

    .line 74
    if-eqz v7, :cond_4

    .line 75
    .line 76
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    check-cast v7, Lcfm;

    .line 81
    .line 82
    iget-boolean v7, v7, Lcfm;->e:Z

    .line 83
    .line 84
    if-eqz v7, :cond_3

    .line 85
    .line 86
    const/4 v6, 0x1

    .line 87
    goto :goto_4

    .line 88
    :cond_3
    goto :goto_3

    .line 89
    :cond_4
    const/4 v6, 0x0

    .line 90
    :goto_4
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 91
    .line 92
    .line 93
    move-result v7

    .line 94
    if-nez v7, :cond_5

    .line 95
    .line 96
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 97
    .line 98
    .line 99
    move-result-object v7

    .line 100
    :goto_5
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 101
    .line 102
    .line 103
    move-result v8

    .line 104
    if-eqz v8, :cond_5

    .line 105
    .line 106
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v8

    .line 110
    check-cast v8, Lcfm;

    .line 111
    .line 112
    goto :goto_5

    .line 113
    :cond_5
    if-nez v2, :cond_6

    .line 114
    .line 115
    if-nez v6, :cond_6

    .line 116
    .line 117
    const/4 v7, 0x0

    .line 118
    goto :goto_6

    .line 119
    :cond_6
    const/4 v7, 0x1

    .line 120
    :goto_6
    iget-boolean v8, v0, Lcfq;->j:Z

    .line 121
    .line 122
    if-eq v8, v2, :cond_7

    .line 123
    .line 124
    const/4 v8, 0x1

    .line 125
    goto :goto_7

    .line 126
    :cond_7
    const/4 v8, 0x0

    .line 127
    :goto_7
    iget-boolean v9, v0, Lcfq;->k:Z

    .line 128
    .line 129
    if-eq v9, v2, :cond_8

    .line 130
    .line 131
    const/4 v9, 0x1

    .line 132
    goto :goto_8

    .line 133
    :cond_8
    const/4 v9, 0x0

    .line 134
    :goto_8
    iget-boolean v10, v0, Lcfq;->h:Z

    .line 135
    .line 136
    if-eq v10, v6, :cond_9

    .line 137
    .line 138
    const/4 v10, 0x1

    .line 139
    goto :goto_9

    .line 140
    :cond_9
    const/4 v10, 0x0

    .line 141
    :goto_9
    iget-boolean v11, v0, Lcfq;->i:Z

    .line 142
    .line 143
    if-eq v11, v6, :cond_a

    .line 144
    .line 145
    const/4 v11, 0x1

    .line 146
    goto :goto_a

    .line 147
    :cond_a
    const/4 v11, 0x0

    .line 148
    :goto_a
    iget-boolean v12, v0, Lcfq;->l:Z

    .line 149
    .line 150
    if-eq v12, v7, :cond_b

    .line 151
    .line 152
    const/4 v12, 0x1

    .line 153
    goto :goto_b

    .line 154
    :cond_b
    const/4 v12, 0x0

    .line 155
    :goto_b
    iget-boolean v13, v0, Lcfq;->m:Z

    .line 156
    .line 157
    if-eq v13, v7, :cond_c

    .line 158
    .line 159
    const/4 v13, 0x1

    .line 160
    goto :goto_c

    .line 161
    :cond_c
    const/4 v13, 0x0

    .line 162
    :goto_c
    const/16 v16, 0x1f

    .line 163
    .line 164
    const v3, 0x7fffffff

    .line 165
    .line 166
    .line 167
    if-nez v8, :cond_e

    .line 168
    .line 169
    if-nez v9, :cond_d

    .line 170
    .line 171
    const-wide/32 v17, 0x7fffffff

    .line 172
    .line 173
    .line 174
    goto :goto_e

    .line 175
    :cond_d
    const/4 v9, 0x1

    .line 176
    :cond_e
    const-wide/32 v17, 0x7fffffff

    .line 177
    .line 178
    .line 179
    iget-object v14, v0, Lcfq;->q:Lbam;

    .line 180
    .line 181
    iget-object v15, v14, Lbam;->b:[Ljava/lang/Object;

    .line 182
    .line 183
    iget-object v4, v14, Lbam;->c:[J

    .line 184
    .line 185
    iget v14, v14, Lbam;->e:I

    .line 186
    .line 187
    :goto_d
    if-eq v14, v3, :cond_11

    .line 188
    .line 189
    aget-wide v19, v4, v14

    .line 190
    .line 191
    shr-long v19, v19, v16

    .line 192
    .line 193
    move-object/from16 v21, v4

    .line 194
    .line 195
    and-long v3, v19, v17

    .line 196
    .line 197
    aget-object v14, v15, v14

    .line 198
    .line 199
    check-cast v14, Lcfp;

    .line 200
    .line 201
    if-eqz v8, :cond_f

    .line 202
    .line 203
    invoke-virtual {v14}, Lcfp;->a()V

    .line 204
    .line 205
    .line 206
    :cond_f
    if-eqz v9, :cond_10

    .line 207
    .line 208
    invoke-virtual {v14, v2}, Lcfp;->c(Z)V

    .line 209
    .line 210
    .line 211
    :cond_10
    long-to-int v14, v3

    .line 212
    move-object/from16 v4, v21

    .line 213
    .line 214
    const v3, 0x7fffffff

    .line 215
    .line 216
    .line 217
    goto :goto_d

    .line 218
    :cond_11
    :goto_e
    if-nez v10, :cond_12

    .line 219
    .line 220
    if-eqz v11, :cond_15

    .line 221
    .line 222
    const/4 v11, 0x1

    .line 223
    :cond_12
    iget-object v3, v0, Lcfq;->p:Lbam;

    .line 224
    .line 225
    iget-object v4, v3, Lbam;->b:[Ljava/lang/Object;

    .line 226
    .line 227
    iget-object v8, v3, Lbam;->c:[J

    .line 228
    .line 229
    iget v3, v3, Lbam;->e:I

    .line 230
    .line 231
    const v9, 0x7fffffff

    .line 232
    .line 233
    .line 234
    :goto_f
    if-eq v3, v9, :cond_15

    .line 235
    .line 236
    aget-wide v14, v8, v3

    .line 237
    .line 238
    shr-long v14, v14, v16

    .line 239
    .line 240
    and-long v14, v14, v17

    .line 241
    .line 242
    aget-object v3, v4, v3

    .line 243
    .line 244
    check-cast v3, Lcfp;

    .line 245
    .line 246
    if-eqz v10, :cond_13

    .line 247
    .line 248
    invoke-virtual {v3}, Lcfp;->a()V

    .line 249
    .line 250
    .line 251
    :cond_13
    if-eqz v11, :cond_14

    .line 252
    .line 253
    invoke-virtual {v3, v6}, Lcfp;->c(Z)V

    .line 254
    .line 255
    .line 256
    :cond_14
    long-to-int v3, v14

    .line 257
    const v9, 0x7fffffff

    .line 258
    .line 259
    .line 260
    goto :goto_f

    .line 261
    :cond_15
    if-nez v12, :cond_16

    .line 262
    .line 263
    if-eqz v13, :cond_19

    .line 264
    .line 265
    const/4 v3, 0x1

    .line 266
    goto :goto_10

    .line 267
    :cond_16
    move v3, v13

    .line 268
    :goto_10
    iget-object v4, v0, Lcfq;->o:Lbam;

    .line 269
    .line 270
    iget-object v8, v4, Lbam;->b:[Ljava/lang/Object;

    .line 271
    .line 272
    iget-object v9, v4, Lbam;->c:[J

    .line 273
    .line 274
    iget v4, v4, Lbam;->e:I

    .line 275
    .line 276
    const v10, 0x7fffffff

    .line 277
    .line 278
    .line 279
    :goto_11
    if-eq v4, v10, :cond_19

    .line 280
    .line 281
    aget-wide v10, v9, v4

    .line 282
    .line 283
    shr-long v10, v10, v16

    .line 284
    .line 285
    and-long v10, v10, v17

    .line 286
    .line 287
    aget-object v4, v8, v4

    .line 288
    .line 289
    check-cast v4, Lcfp;

    .line 290
    .line 291
    if-eqz v12, :cond_17

    .line 292
    .line 293
    invoke-virtual {v4}, Lcfp;->a()V

    .line 294
    .line 295
    .line 296
    :cond_17
    if-eqz v3, :cond_18

    .line 297
    .line 298
    invoke-virtual {v4, v7}, Lcfp;->c(Z)V

    .line 299
    .line 300
    .line 301
    :cond_18
    long-to-int v4, v10

    .line 302
    const v10, 0x7fffffff

    .line 303
    .line 304
    .line 305
    goto :goto_11

    .line 306
    :cond_19
    iput-boolean v2, v0, Lcfq;->j:Z

    .line 307
    .line 308
    iput-boolean v2, v0, Lcfq;->k:Z

    .line 309
    .line 310
    iput-boolean v6, v0, Lcfq;->h:Z

    .line 311
    .line 312
    iput-boolean v6, v0, Lcfq;->i:Z

    .line 313
    .line 314
    iput-boolean v7, v0, Lcfq;->l:Z

    .line 315
    .line 316
    iput-boolean v7, v0, Lcfq;->m:Z

    .line 317
    .line 318
    iget-object v2, v0, Lcfq;->c:Lcfm;

    .line 319
    .line 320
    const/4 v3, 0x0

    .line 321
    if-nez v2, :cond_1a

    .line 322
    .line 323
    invoke-virtual {v0, v3}, Lcfq;->a(I)Lcfm;

    .line 324
    .line 325
    .line 326
    move-result-object v2

    .line 327
    :cond_1a
    iget-object v4, v0, Lcfq;->c:Lcfm;

    .line 328
    .line 329
    if-nez v4, :cond_1b

    .line 330
    .line 331
    invoke-virtual {v0, v3}, Lcfq;->a(I)Lcfm;

    .line 332
    .line 333
    .line 334
    move-result-object v4

    .line 335
    :cond_1b
    invoke-static {v4, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 336
    .line 337
    .line 338
    move-result v2

    .line 339
    if-eqz v2, :cond_23

    .line 340
    .line 341
    if-nez v4, :cond_1c

    .line 342
    .line 343
    new-instance v1, Lcfn;

    .line 344
    .line 345
    const/4 v2, 0x0

    .line 346
    invoke-direct {v1, v2}, Lcfn;-><init>([B)V

    .line 347
    .line 348
    .line 349
    goto :goto_14

    .line 350
    :cond_1c
    new-instance v2, Ljava/util/ArrayList;

    .line 351
    .line 352
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 353
    .line 354
    .line 355
    invoke-virtual {v1}, Lacul;->iterator()Ljava/util/Iterator;

    .line 356
    .line 357
    .line 358
    move-result-object v1

    .line 359
    :goto_12
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 360
    .line 361
    .line 362
    move-result v3

    .line 363
    if-eqz v3, :cond_1e

    .line 364
    .line 365
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-result-object v3

    .line 369
    check-cast v3, Lcfm;

    .line 370
    .line 371
    iget-boolean v6, v3, Lcfm;->e:Z

    .line 372
    .line 373
    if-eqz v6, :cond_1d

    .line 374
    .line 375
    iget-object v3, v3, Lcfm;->c:Ljava/util/List;

    .line 376
    .line 377
    :cond_1d
    goto :goto_12

    .line 378
    :cond_1e
    invoke-virtual {v5}, Lacul;->iterator()Ljava/util/Iterator;

    .line 379
    .line 380
    .line 381
    move-result-object v1

    .line 382
    :goto_13
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 383
    .line 384
    .line 385
    move-result v3

    .line 386
    if-eqz v3, :cond_20

    .line 387
    .line 388
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    move-result-object v3

    .line 392
    check-cast v3, Lcfm;

    .line 393
    .line 394
    iget-boolean v5, v3, Lcfm;->e:Z

    .line 395
    .line 396
    if-eqz v5, :cond_1f

    .line 397
    .line 398
    iget-object v3, v3, Lcfm;->c:Ljava/util/List;

    .line 399
    .line 400
    :cond_1f
    goto :goto_13

    .line 401
    :cond_20
    iget-object v1, v4, Lcfm;->b:Lcfo;

    .line 402
    .line 403
    iget-object v3, v4, Lcfm;->d:Ljava/util/List;

    .line 404
    .line 405
    new-instance v4, Lcfn;

    .line 406
    .line 407
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 408
    .line 409
    .line 410
    move-result v5

    .line 411
    invoke-direct {v4, v1, v2, v3, v5}, Lcfn;-><init>(Lcfo;Ljava/util/List;Ljava/util/List;I)V

    .line 412
    .line 413
    .line 414
    move-object v1, v4

    .line 415
    :goto_14
    iget-object v2, v0, Lcfq;->n:Ladjd;

    .line 416
    .line 417
    invoke-virtual {v2}, Ladjd;->c()Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v3

    .line 421
    check-cast v3, Lcfn;

    .line 422
    .line 423
    invoke-static {v3, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 424
    .line 425
    .line 426
    move-result v3

    .line 427
    if-nez v3, :cond_23

    .line 428
    .line 429
    invoke-virtual {v2, v1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 430
    .line 431
    .line 432
    iget-object v2, v0, Lcfq;->q:Lbam;

    .line 433
    .line 434
    iget-object v3, v2, Lbam;->b:[Ljava/lang/Object;

    .line 435
    .line 436
    iget-object v4, v2, Lbam;->c:[J

    .line 437
    .line 438
    iget v2, v2, Lbam;->e:I

    .line 439
    .line 440
    const v9, 0x7fffffff

    .line 441
    .line 442
    .line 443
    :goto_15
    if-eq v2, v9, :cond_21

    .line 444
    .line 445
    aget-wide v5, v4, v2

    .line 446
    .line 447
    shr-long v5, v5, v16

    .line 448
    .line 449
    and-long v5, v5, v17

    .line 450
    .line 451
    aget-object v2, v3, v2

    .line 452
    .line 453
    check-cast v2, Lcfp;

    .line 454
    .line 455
    invoke-static {v1}, Lcfp;->d(Lcfn;)V

    .line 456
    .line 457
    .line 458
    long-to-int v2, v5

    .line 459
    const v9, 0x7fffffff

    .line 460
    .line 461
    .line 462
    goto :goto_15

    .line 463
    :cond_21
    iget-object v2, v0, Lcfq;->p:Lbam;

    .line 464
    .line 465
    iget-object v3, v2, Lbam;->b:[Ljava/lang/Object;

    .line 466
    .line 467
    iget-object v4, v2, Lbam;->c:[J

    .line 468
    .line 469
    iget v2, v2, Lbam;->e:I

    .line 470
    .line 471
    const v9, 0x7fffffff

    .line 472
    .line 473
    .line 474
    :goto_16
    if-eq v2, v9, :cond_22

    .line 475
    .line 476
    aget-wide v5, v4, v2

    .line 477
    .line 478
    shr-long v5, v5, v16

    .line 479
    .line 480
    and-long v5, v5, v17

    .line 481
    .line 482
    aget-object v2, v3, v2

    .line 483
    .line 484
    check-cast v2, Lcfp;

    .line 485
    .line 486
    invoke-static {v1}, Lcfp;->d(Lcfn;)V

    .line 487
    .line 488
    .line 489
    long-to-int v2, v5

    .line 490
    const v9, 0x7fffffff

    .line 491
    .line 492
    .line 493
    goto :goto_16

    .line 494
    :cond_22
    iget-object v0, v0, Lcfq;->o:Lbam;

    .line 495
    .line 496
    iget-object v2, v0, Lbam;->b:[Ljava/lang/Object;

    .line 497
    .line 498
    iget-object v3, v0, Lbam;->c:[J

    .line 499
    .line 500
    iget v0, v0, Lbam;->e:I

    .line 501
    .line 502
    const v9, 0x7fffffff

    .line 503
    .line 504
    .line 505
    :goto_17
    if-eq v0, v9, :cond_23

    .line 506
    .line 507
    aget-wide v4, v3, v0

    .line 508
    .line 509
    shr-long v4, v4, v16

    .line 510
    .line 511
    and-long v4, v4, v17

    .line 512
    .line 513
    aget-object v0, v2, v0

    .line 514
    .line 515
    check-cast v0, Lcfp;

    .line 516
    .line 517
    invoke-static {v1}, Lcfp;->d(Lcfn;)V

    .line 518
    .line 519
    .line 520
    long-to-int v0, v4

    .line 521
    goto :goto_17

    .line 522
    :cond_23
    return-void
.end method

.method public final c(Lcsv;Lcfp;I)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    if-eqz v2, :cond_1

    .line 9
    .line 10
    if-eq v2, v3, :cond_0

    .line 11
    .line 12
    iget-object v4, v0, Lcfq;->o:Lbam;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    iget-object v4, v0, Lcfq;->p:Lbam;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    iget-object v4, v0, Lcfq;->q:Lbam;

    .line 19
    .line 20
    :goto_0
    invoke-virtual {v4, v1}, Lbam;->a(Ljava/lang/Object;)I

    .line 21
    .line 22
    .line 23
    move-result v5

    .line 24
    iget-object v6, v4, Lbam;->b:[Ljava/lang/Object;

    .line 25
    .line 26
    aput-object v1, v6, v5

    .line 27
    .line 28
    iget-object v6, v4, Lbam;->c:[J

    .line 29
    .line 30
    iget v7, v4, Lbam;->d:I

    .line 31
    .line 32
    int-to-long v8, v7

    .line 33
    const-wide/32 v10, 0x7fffffff

    .line 34
    .line 35
    .line 36
    and-long/2addr v8, v10

    .line 37
    const-wide v12, 0x3fffffff80000000L    # 1.9999995231628418

    .line 38
    .line 39
    .line 40
    .line 41
    .line 42
    or-long/2addr v8, v12

    .line 43
    aput-wide v8, v6, v5

    .line 44
    .line 45
    const v8, 0x7fffffff

    .line 46
    .line 47
    .line 48
    if-eq v7, v8, :cond_2

    .line 49
    .line 50
    aget-wide v12, v6, v7

    .line 51
    .line 52
    const-wide v14, -0x3fffffff80000001L    # -2.000000953674316

    .line 53
    .line 54
    .line 55
    .line 56
    .line 57
    and-long/2addr v12, v14

    .line 58
    int-to-long v14, v5

    .line 59
    and-long/2addr v14, v10

    .line 60
    const/16 v9, 0x1f

    .line 61
    .line 62
    shl-long/2addr v14, v9

    .line 63
    or-long/2addr v12, v14

    .line 64
    aput-wide v12, v6, v7

    .line 65
    .line 66
    :cond_2
    iput v5, v4, Lbam;->d:I

    .line 67
    .line 68
    iget v6, v4, Lbam;->e:I

    .line 69
    .line 70
    if-ne v6, v8, :cond_3

    .line 71
    .line 72
    iput v5, v4, Lbam;->e:I

    .line 73
    .line 74
    :cond_3
    iget-object v4, v1, Lcfp;->d:Lcsv;

    .line 75
    .line 76
    if-nez v4, :cond_6

    .line 77
    .line 78
    move-object/from16 v5, p1

    .line 79
    .line 80
    iput-object v5, v1, Lcfp;->d:Lcsv;

    .line 81
    .line 82
    iget-object v4, v0, Lcfq;->g:Ladjb;

    .line 83
    .line 84
    invoke-interface {v4}, Ladjb;->c()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    check-cast v4, Lcfn;

    .line 89
    .line 90
    invoke-static {v4}, Lcfp;->d(Lcfn;)V

    .line 91
    .line 92
    .line 93
    if-eqz v2, :cond_5

    .line 94
    .line 95
    if-eq v2, v3, :cond_4

    .line 96
    .line 97
    iget-boolean v0, v0, Lcfq;->m:Z

    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_4
    iget-boolean v0, v0, Lcfq;->i:Z

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_5
    iget-boolean v0, v0, Lcfq;->k:Z

    .line 104
    .line 105
    :goto_1
    invoke-virtual {v1, v0}, Lcfp;->c(Z)V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :cond_6
    const-string v0, "Input \'"

    .line 110
    .line 111
    const-string v2, "\' is already added to dispatcher "

    .line 112
    .line 113
    const/16 v3, 0x2e

    .line 114
    .line 115
    invoke-static {v3, v4, v1, v0, v2}, La;->cr(BLjava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 120
    .line 121
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    throw v1
.end method
