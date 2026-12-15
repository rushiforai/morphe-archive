.class public final Lvfu;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lvcz;

.field public final b:Lwsj;

.field public final c:Ljava/lang/String;

.field public final d:Z

.field private final e:Ljava/lang/String;


# direct methods
.method public constructor <init>(Lvcz;Ljava/lang/String;Ljava/lang/String;Z)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvfu;->a:Lvcz;

    .line 5
    .line 6
    iput-object p2, p0, Lvfu;->c:Ljava/lang/String;

    .line 7
    .line 8
    iput-object p3, p0, Lvfu;->e:Ljava/lang/String;

    .line 9
    .line 10
    iput-boolean p4, p0, Lvfu;->d:Z

    .line 11
    .line 12
    new-instance v0, Lvfq;

    .line 13
    .line 14
    invoke-direct {v0, p4, p1, p3, p2}, Lvfq;-><init>(ZLvcz;Ljava/lang/String;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    iput-object p1, p0, Lvfu;->b:Lwsj;

    .line 22
    .line 23
    return-void
.end method

.method public static b(Lvdj;)Lvfv;
    .locals 10

    .line 1
    sget-object v0, Lvfv;->a:Lvfv;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lvfv;

    .line 14
    .line 15
    return-object p0

    .line 16
    :cond_0
    iget-object v1, p0, Lvdj;->f:Laaxu;

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const/4 v3, 0x4

    .line 27
    const/4 v4, 0x2

    .line 28
    const/4 v5, 0x1

    .line 29
    if-eqz v2, :cond_d

    .line 30
    .line 31
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    check-cast v2, Lvdk;

    .line 36
    .line 37
    sget-object v6, Lvfw;->a:Lvfw;

    .line 38
    .line 39
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    iget-object v7, v2, Lvdk;->e:Ljava/lang/String;

    .line 44
    .line 45
    invoke-virtual {v6}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v8, Lvfw;

    .line 51
    .line 52
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    iget v9, v8, Lvfw;->b:I

    .line 56
    .line 57
    or-int/2addr v9, v5

    .line 58
    iput v9, v8, Lvfw;->b:I

    .line 59
    .line 60
    iput-object v7, v8, Lvfw;->e:Ljava/lang/String;

    .line 61
    .line 62
    iget v7, v2, Lvdk;->c:I

    .line 63
    .line 64
    invoke-static {v7}, La;->aB(I)I

    .line 65
    .line 66
    .line 67
    move-result v8

    .line 68
    if-eqz v8, :cond_c

    .line 69
    .line 70
    add-int/lit8 v8, v8, -0x1

    .line 71
    .line 72
    if-eqz v8, :cond_9

    .line 73
    .line 74
    const/4 v9, 0x3

    .line 75
    if-eq v8, v5, :cond_7

    .line 76
    .line 77
    if-eq v8, v4, :cond_5

    .line 78
    .line 79
    const/4 v4, 0x5

    .line 80
    if-eq v8, v9, :cond_3

    .line 81
    .line 82
    if-ne v8, v3, :cond_2

    .line 83
    .line 84
    if-ne v7, v4, :cond_1

    .line 85
    .line 86
    iget-object v2, v2, Lvdk;->d:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast v2, Laawg;

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_1
    sget-object v2, Laawg;->d:Laawg;

    .line 92
    .line 93
    :goto_1
    invoke-virtual {v6}, Laawz;->O()V

    .line 94
    .line 95
    .line 96
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 97
    .line 98
    check-cast v3, Lvfw;

    .line 99
    .line 100
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    const/4 v4, 0x6

    .line 104
    iput v4, v3, Lvfw;->c:I

    .line 105
    .line 106
    iput-object v2, v3, Lvfw;->d:Ljava/lang/Object;

    .line 107
    .line 108
    goto/16 :goto_6

    .line 109
    .line 110
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 111
    .line 112
    const-string v0, "No known flag type"

    .line 113
    .line 114
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    throw p0

    .line 118
    :cond_3
    if-ne v7, v3, :cond_4

    .line 119
    .line 120
    iget-object v2, v2, Lvdk;->d:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast v2, Ljava/lang/String;

    .line 123
    .line 124
    goto :goto_2

    .line 125
    :cond_4
    const-string v2, ""

    .line 126
    .line 127
    :goto_2
    invoke-virtual {v6}, Laawz;->O()V

    .line 128
    .line 129
    .line 130
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 131
    .line 132
    check-cast v3, Lvfw;

    .line 133
    .line 134
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    iput v4, v3, Lvfw;->c:I

    .line 138
    .line 139
    iput-object v2, v3, Lvfw;->d:Ljava/lang/Object;

    .line 140
    .line 141
    goto :goto_6

    .line 142
    :cond_5
    if-ne v7, v9, :cond_6

    .line 143
    .line 144
    iget-object v2, v2, Lvdk;->d:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast v2, Ljava/lang/Double;

    .line 147
    .line 148
    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    .line 149
    .line 150
    .line 151
    move-result-wide v7

    .line 152
    goto :goto_3

    .line 153
    :cond_6
    const-wide/16 v7, 0x0

    .line 154
    .line 155
    :goto_3
    invoke-virtual {v6}, Laawz;->O()V

    .line 156
    .line 157
    .line 158
    iget-object v2, v6, Laawz;->b:Laaxe;

    .line 159
    .line 160
    check-cast v2, Lvfw;

    .line 161
    .line 162
    iput v3, v2, Lvfw;->c:I

    .line 163
    .line 164
    invoke-static {v7, v8}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    iput-object v3, v2, Lvfw;->d:Ljava/lang/Object;

    .line 169
    .line 170
    goto :goto_6

    .line 171
    :cond_7
    if-ne v7, v4, :cond_8

    .line 172
    .line 173
    iget-object v2, v2, Lvdk;->d:Ljava/lang/Object;

    .line 174
    .line 175
    check-cast v2, Ljava/lang/Boolean;

    .line 176
    .line 177
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 178
    .line 179
    .line 180
    move-result v2

    .line 181
    goto :goto_4

    .line 182
    :cond_8
    const/4 v2, 0x0

    .line 183
    :goto_4
    invoke-virtual {v6}, Laawz;->O()V

    .line 184
    .line 185
    .line 186
    iget-object v3, v6, Laawz;->b:Laaxe;

    .line 187
    .line 188
    check-cast v3, Lvfw;

    .line 189
    .line 190
    iput v9, v3, Lvfw;->c:I

    .line 191
    .line 192
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    iput-object v2, v3, Lvfw;->d:Ljava/lang/Object;

    .line 197
    .line 198
    goto :goto_6

    .line 199
    :cond_9
    if-ne v7, v5, :cond_a

    .line 200
    .line 201
    iget-object v2, v2, Lvdk;->d:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast v2, Ljava/lang/Long;

    .line 204
    .line 205
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 206
    .line 207
    .line 208
    move-result-wide v2

    .line 209
    goto :goto_5

    .line 210
    :cond_a
    const-wide/16 v2, 0x0

    .line 211
    .line 212
    :goto_5
    invoke-virtual {v6}, Laawz;->O()V

    .line 213
    .line 214
    .line 215
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 216
    .line 217
    check-cast v7, Lvfw;

    .line 218
    .line 219
    iput v4, v7, Lvfw;->c:I

    .line 220
    .line 221
    invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 222
    .line 223
    .line 224
    move-result-object v2

    .line 225
    iput-object v2, v7, Lvfw;->d:Ljava/lang/Object;

    .line 226
    .line 227
    :goto_6
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 228
    .line 229
    .line 230
    move-result-object v2

    .line 231
    check-cast v2, Lvfw;

    .line 232
    .line 233
    invoke-virtual {v0}, Laawz;->O()V

    .line 234
    .line 235
    .line 236
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 237
    .line 238
    check-cast v3, Lvfv;

    .line 239
    .line 240
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    iget-object v4, v3, Lvfv;->g:Laaxu;

    .line 244
    .line 245
    invoke-interface {v4}, Laaxu;->c()Z

    .line 246
    .line 247
    .line 248
    move-result v6

    .line 249
    if-nez v6, :cond_b

    .line 250
    .line 251
    invoke-interface {v4}, Laaxu;->size()I

    .line 252
    .line 253
    .line 254
    move-result v6

    .line 255
    shl-int/2addr v6, v5

    .line 256
    invoke-interface {v4, v6}, Laaxu;->e(I)Laaxu;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    iput-object v4, v3, Lvfv;->g:Laaxu;

    .line 261
    .line 262
    :cond_b
    iget-object v3, v3, Lvfv;->g:Laaxu;

    .line 263
    .line 264
    invoke-interface {v3, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 265
    .line 266
    .line 267
    goto/16 :goto_0

    .line 268
    .line 269
    :cond_c
    const/4 p0, 0x0

    .line 270
    throw p0

    .line 271
    :cond_d
    iget-object v1, p0, Lvdj;->e:Ljava/lang/String;

    .line 272
    .line 273
    invoke-virtual {v0}, Laawz;->O()V

    .line 274
    .line 275
    .line 276
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 277
    .line 278
    check-cast v2, Lvfv;

    .line 279
    .line 280
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    iget v6, v2, Lvfv;->b:I

    .line 284
    .line 285
    or-int/2addr v6, v3

    .line 286
    iput v6, v2, Lvfv;->b:I

    .line 287
    .line 288
    iput-object v1, v2, Lvfv;->e:Ljava/lang/String;

    .line 289
    .line 290
    iget-object v1, p0, Lvdj;->c:Ljava/lang/String;

    .line 291
    .line 292
    invoke-virtual {v0}, Laawz;->O()V

    .line 293
    .line 294
    .line 295
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 296
    .line 297
    check-cast v2, Lvfv;

    .line 298
    .line 299
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    iget v3, v2, Lvfv;->b:I

    .line 303
    .line 304
    or-int/2addr v3, v5

    .line 305
    iput v3, v2, Lvfv;->b:I

    .line 306
    .line 307
    iput-object v1, v2, Lvfv;->c:Ljava/lang/String;

    .line 308
    .line 309
    iget-wide v1, p0, Lvdj;->i:J

    .line 310
    .line 311
    invoke-virtual {v0}, Laawz;->O()V

    .line 312
    .line 313
    .line 314
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 315
    .line 316
    check-cast v3, Lvfv;

    .line 317
    .line 318
    iget v5, v3, Lvfv;->b:I

    .line 319
    .line 320
    or-int/lit8 v5, v5, 0x8

    .line 321
    .line 322
    iput v5, v3, Lvfv;->b:I

    .line 323
    .line 324
    iput-wide v1, v3, Lvfv;->f:J

    .line 325
    .line 326
    iget v1, p0, Lvdj;->b:I

    .line 327
    .line 328
    and-int/2addr v1, v4

    .line 329
    if-eqz v1, :cond_e

    .line 330
    .line 331
    iget-object p0, p0, Lvdj;->d:Laawg;

    .line 332
    .line 333
    invoke-virtual {v0}, Laawz;->O()V

    .line 334
    .line 335
    .line 336
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 337
    .line 338
    check-cast v1, Lvfv;

    .line 339
    .line 340
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    iget v2, v1, Lvfv;->b:I

    .line 344
    .line 345
    or-int/2addr v2, v4

    .line 346
    iput v2, v1, Lvfv;->b:I

    .line 347
    .line 348
    iput-object p0, v1, Lvfv;->d:Laawg;

    .line 349
    .line 350
    :cond_e
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    check-cast p0, Lvfv;

    .line 355
    .line 356
    return-object p0
.end method


# virtual methods
.method public final a()Lvft;
    .locals 25

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v0, "Unsupported version: "

    .line 4
    .line 5
    iget-boolean v2, v1, Lvfu;->d:Z

    .line 6
    .line 7
    const/4 v3, 0x3

    .line 8
    const/4 v4, 0x0

    .line 9
    if-nez v2, :cond_0

    .line 10
    .line 11
    iget-object v5, v1, Lvfu;->a:Lvcz;

    .line 12
    .line 13
    iget-object v5, v5, Lvcz;->c:Landroid/content/Context;

    .line 14
    .line 15
    invoke-static {v5}, Lmpr;->e(Landroid/content/Context;)Z

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    if-nez v5, :cond_0

    .line 20
    .line 21
    sget-object v0, Lvfv;->a:Lvfv;

    .line 22
    .line 23
    new-instance v1, Lvfs;

    .line 24
    .line 25
    const/16 v2, 0x11

    .line 26
    .line 27
    invoke-direct {v1, v3, v2, v4}, Lvfs;-><init>(IIZ)V

    .line 28
    .line 29
    .line 30
    new-instance v2, Lvft;

    .line 31
    .line 32
    invoke-direct {v2, v0, v1}, Lvft;-><init>(Lvfv;Lvfs;)V

    .line 33
    .line 34
    .line 35
    return-object v2

    .line 36
    :cond_0
    invoke-static {}, Lvcw;->d()Z

    .line 37
    .line 38
    .line 39
    move-result v5

    .line 40
    if-nez v5, :cond_12

    .line 41
    .line 42
    iget-object v5, v1, Lvfu;->a:Lvcz;

    .line 43
    .line 44
    iget-object v6, v5, Lvcz;->f:Lvfx;

    .line 45
    .line 46
    invoke-virtual {v6, v2}, Lvfx;->c(Z)Lvfp;

    .line 47
    .line 48
    .line 49
    move-result-object v6

    .line 50
    iget-object v7, v1, Lvfu;->c:Ljava/lang/String;

    .line 51
    .line 52
    sget-object v8, Lyqc;->d:Lyqc;

    .line 53
    .line 54
    invoke-static {v7}, Lvcw;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v9

    .line 58
    if-nez v9, :cond_1

    .line 59
    .line 60
    const-string v10, "staticPackageName"

    .line 61
    .line 62
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    :cond_1
    iget-boolean v10, v6, Lvfp;->h:Z

    .line 66
    .line 67
    if-nez v10, :cond_2

    .line 68
    .line 69
    const/16 v8, 0xe

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    iget-boolean v10, v6, Lvfp;->a:Z

    .line 73
    .line 74
    if-eqz v10, :cond_6

    .line 75
    .line 76
    iget-object v10, v6, Lvfp;->b:Ljava/util/List;

    .line 77
    .line 78
    invoke-interface {v10, v8}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result v8

    .line 82
    if-eqz v8, :cond_6

    .line 83
    .line 84
    iget-object v8, v6, Lvfp;->c:Laawg;

    .line 85
    .line 86
    invoke-virtual {v8}, Laawg;->y()Z

    .line 87
    .line 88
    .line 89
    move-result v8

    .line 90
    if-eqz v8, :cond_3

    .line 91
    .line 92
    const/4 v8, 0x4

    .line 93
    goto :goto_0

    .line 94
    :cond_3
    iget-object v8, v6, Lvfp;->f:Ljava/util/List;

    .line 95
    .line 96
    invoke-interface {v8}, Ljava/util/Collection;->isEmpty()Z

    .line 97
    .line 98
    .line 99
    move-result v10

    .line 100
    if-nez v10, :cond_4

    .line 101
    .line 102
    invoke-interface {v8, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v8

    .line 106
    if-nez v8, :cond_4

    .line 107
    .line 108
    const/4 v8, 0x5

    .line 109
    goto :goto_0

    .line 110
    :cond_4
    iget-object v8, v6, Lvfp;->g:Ljava/util/List;

    .line 111
    .line 112
    invoke-interface {v8, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v8

    .line 116
    if-eqz v8, :cond_5

    .line 117
    .line 118
    const/4 v8, 0x6

    .line 119
    goto :goto_0

    .line 120
    :cond_5
    move v8, v4

    .line 121
    goto :goto_0

    .line 122
    :cond_6
    move v8, v3

    .line 123
    :goto_0
    const/4 v9, 0x0

    .line 124
    const/16 v10, 0x1000

    .line 125
    .line 126
    const/4 v13, 0x1

    .line 127
    if-eqz v8, :cond_7

    .line 128
    .line 129
    new-instance v0, Lvfs;

    .line 130
    .line 131
    invoke-direct {v0, v8, v13}, Lvfs;-><init>(IZ)V

    .line 132
    .line 133
    .line 134
    new-instance v2, Lvfr;

    .line 135
    .line 136
    invoke-direct {v2, v9, v0}, Lvfr;-><init>(Lvdv;Lvfs;)V

    .line 137
    .line 138
    .line 139
    goto/16 :goto_7

    .line 140
    .line 141
    :cond_7
    iget-object v8, v6, Lvfp;->e:Ljava/lang/String;

    .line 142
    .line 143
    iget-object v14, v6, Lvfp;->c:Laawg;

    .line 144
    .line 145
    sget-object v15, Lvdu;->a:Lxnn;

    .line 146
    .line 147
    iget-object v15, v1, Lvfu;->e:Ljava/lang/String;

    .line 148
    .line 149
    new-instance v12, Luzq;

    .line 150
    .line 151
    const/16 v9, 0x9

    .line 152
    .line 153
    invoke-direct {v12, v14, v9}, Luzq;-><init>(Ljava/lang/Object;I)V

    .line 154
    .line 155
    .line 156
    invoke-static {v12}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 157
    .line 158
    .line 159
    move-result-object v12

    .line 160
    new-instance v9, Lnxt;

    .line 161
    .line 162
    const/16 v11, 0x8

    .line 163
    .line 164
    invoke-direct {v9, v7, v15, v11}, Lnxt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 165
    .line 166
    .line 167
    invoke-static {v9}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 168
    .line 169
    .line 170
    move-result-object v7

    .line 171
    invoke-virtual {v14}, Laawg;->y()Z

    .line 172
    .line 173
    .line 174
    move-result v9

    .line 175
    if-nez v9, :cond_11

    .line 176
    .line 177
    iget-object v6, v6, Lvfp;->d:Ljava/lang/String;

    .line 178
    .line 179
    :try_start_0
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 180
    .line 181
    .line 182
    move-result v9

    .line 183
    if-eqz v9, :cond_a

    .line 184
    .line 185
    iget-object v8, v5, Lvcz;->g:Lwsj;

    .line 186
    .line 187
    invoke-interface {v8}, Lwsj;->get()Ljava/lang/Object;

    .line 188
    .line 189
    .line 190
    move-result-object v8

    .line 191
    check-cast v8, Lwrk;

    .line 192
    .line 193
    invoke-virtual {v8}, Lwrk;->f()Z

    .line 194
    .line 195
    .line 196
    move-result v9

    .line 197
    if-nez v9, :cond_8

    .line 198
    .line 199
    sget-object v17, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 200
    .line 201
    invoke-virtual {v5}, Lvcz;->b()Lycf;

    .line 202
    .line 203
    .line 204
    move-result-object v0

    .line 205
    const-string v19, "Unable to get GMS application info, using defaults."

    .line 206
    .line 207
    new-array v2, v4, [Ljava/lang/Object;

    .line 208
    .line 209
    new-instance v16, Lhpa;

    .line 210
    .line 211
    const/16 v21, 0x11

    .line 212
    .line 213
    const/16 v22, 0x0

    .line 214
    .line 215
    const/16 v18, 0x0

    .line 216
    .line 217
    move-object/from16 v20, v2

    .line 218
    .line 219
    invoke-direct/range {v16 .. v22}, Lhpa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 220
    .line 221
    .line 222
    move-object/from16 v2, v16

    .line 223
    .line 224
    sget v5, Lwnx;->a:I

    .line 225
    .line 226
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 227
    .line 228
    .line 229
    move-result-object v5

    .line 230
    new-instance v6, Lacyx;

    .line 231
    .line 232
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 233
    .line 234
    .line 235
    new-instance v7, Lacdk;

    .line 236
    .line 237
    invoke-direct {v7, v6, v5, v2, v13}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 238
    .line 239
    .line 240
    invoke-interface {v0, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 241
    .line 242
    .line 243
    sget-object v0, Lvdv;->a:Lvdv;

    .line 244
    .line 245
    new-instance v2, Lvfs;

    .line 246
    .line 247
    const/4 v5, 0x7

    .line 248
    invoke-direct {v2, v3, v5, v4}, Lvfs;-><init>(IIZ)V

    .line 249
    .line 250
    .line 251
    new-instance v5, Lvfr;

    .line 252
    .line 253
    invoke-direct {v5, v0, v2}, Lvfr;-><init>(Lvdv;Lvfs;)V

    .line 254
    .line 255
    .line 256
    goto/16 :goto_6

    .line 257
    .line 258
    :cond_8
    if-eqz v2, :cond_9

    .line 259
    .line 260
    sget v2, Lmpr;->a:I

    .line 261
    .line 262
    invoke-virtual {v8}, Lwrk;->b()Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v2

    .line 266
    check-cast v2, Landroid/content/pm/ApplicationInfo;

    .line 267
    .line 268
    invoke-static {v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/pm/ApplicationInfo;)Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v8

    .line 272
    goto :goto_1

    .line 273
    :cond_9
    invoke-virtual {v8}, Lwrk;->b()Ljava/lang/Object;

    .line 274
    .line 275
    .line 276
    move-result-object v2

    .line 277
    check-cast v2, Landroid/content/pm/ApplicationInfo;

    .line 278
    .line 279
    iget-object v8, v2, Landroid/content/pm/ApplicationInfo;->dataDir:Ljava/lang/String;

    .line 280
    .line 281
    :cond_a
    :goto_1
    sget-object v2, Ljava/io/File;->separator:Ljava/lang/String;

    .line 282
    .line 283
    sget-object v5, Ljava/io/File;->separator:Ljava/lang/String;

    .line 284
    .line 285
    new-instance v9, Ljava/io/File;

    .line 286
    .line 287
    invoke-interface {v12}, Lwsj;->get()Ljava/lang/Object;

    .line 288
    .line 289
    .line 290
    move-result-object v12

    .line 291
    check-cast v12, Ljava/lang/String;

    .line 292
    .line 293
    invoke-interface {v7}, Lwsj;->get()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object v7

    .line 297
    check-cast v7, Ljava/lang/String;

    .line 298
    .line 299
    new-instance v14, Ljava/lang/StringBuilder;

    .line 300
    .line 301
    invoke-direct {v14}, Ljava/lang/StringBuilder;-><init>()V

    .line 302
    .line 303
    .line 304
    invoke-virtual {v14, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 305
    .line 306
    .line 307
    const/16 v12, 0x2f

    .line 308
    .line 309
    invoke-virtual {v14, v12}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 310
    .line 311
    .line 312
    invoke-virtual {v14, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 313
    .line 314
    .line 315
    const-string v7, ".pb"

    .line 316
    .line 317
    invoke-virtual {v14, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 318
    .line 319
    .line 320
    invoke-virtual {v14}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 321
    .line 322
    .line 323
    move-result-object v7

    .line 324
    invoke-direct {v9, v7}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 325
    .line 326
    .line 327
    invoke-virtual {v9}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object v7

    .line 331
    new-instance v9, Ljava/lang/StringBuilder;

    .line 332
    .line 333
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    .line 334
    .line 335
    .line 336
    invoke-virtual {v9, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 337
    .line 338
    .line 339
    invoke-virtual {v9, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 340
    .line 341
    .line 342
    invoke-virtual {v9, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    invoke-virtual {v9, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 346
    .line 347
    .line 348
    invoke-virtual {v9, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 349
    .line 350
    .line 351
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 352
    .line 353
    .line 354
    move-result-object v2
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2

    .line 355
    :try_start_1
    new-instance v5, Ljava/io/FileInputStream;

    .line 356
    .line 357
    invoke-direct {v5, v2}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/io/FileNotFoundException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_2

    .line 358
    .line 359
    .line 360
    :try_start_2
    sget v2, Laawj;->l:I

    .line 361
    .line 362
    new-instance v2, Laawi;

    .line 363
    .line 364
    invoke-direct {v2, v5, v10}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 365
    .line 366
    .line 367
    sget-object v6, Lvdv;->a:Lvdv;

    .line 368
    .line 369
    invoke-virtual {v2}, Laawi;->r()I

    .line 370
    .line 371
    .line 372
    move-result v6

    .line 373
    if-gt v6, v13, :cond_e

    .line 374
    .line 375
    invoke-virtual {v2}, Laawi;->r()I

    .line 376
    .line 377
    .line 378
    invoke-virtual {v2}, Laawi;->k()I

    .line 379
    .line 380
    .line 381
    move-result v0

    .line 382
    invoke-virtual {v2, v0}, Laawj;->f(I)I

    .line 383
    .line 384
    .line 385
    move-result v0

    .line 386
    sget-object v6, Laawt;->a:Laawt;

    .line 387
    .line 388
    sget-object v7, Lvdo;->a:Lvdo;

    .line 389
    .line 390
    invoke-static {v7, v2, v6}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 391
    .line 392
    .line 393
    move-result-object v6

    .line 394
    invoke-static {v6}, Laaxe;->S(Laaxe;)V

    .line 395
    .line 396
    .line 397
    check-cast v6, Lvdo;

    .line 398
    .line 399
    invoke-virtual {v2, v0}, Laawj;->A(I)V

    .line 400
    .line 401
    .line 402
    new-instance v7, Lvdr;

    .line 403
    .line 404
    invoke-direct {v7}, Lvdr;-><init>()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_4

    .line 405
    .line 406
    .line 407
    :try_start_3
    invoke-virtual {v2}, Laawi;->k()I

    .line 408
    .line 409
    .line 410
    move-result v0

    .line 411
    const/16 v8, 0x3000

    .line 412
    .line 413
    if-le v0, v8, :cond_c

    .line 414
    .line 415
    invoke-virtual {v2, v0}, Laawj;->f(I)I

    .line 416
    .line 417
    .line 418
    move-result v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 419
    :try_start_4
    new-instance v8, Ljava/util/zip/InflaterInputStream;

    .line 420
    .line 421
    new-instance v9, Lvdq;

    .line 422
    .line 423
    invoke-direct {v9, v7, v2}, Lvdq;-><init>(Lvdr;Laawj;)V

    .line 424
    .line 425
    .line 426
    iget-object v12, v7, Lvdr;->a:Ljava/util/zip/Inflater;

    .line 427
    .line 428
    invoke-direct {v8, v9, v12, v10}, Ljava/util/zip/InflaterInputStream;-><init>(Ljava/io/InputStream;Ljava/util/zip/Inflater;I)V

    .line 429
    .line 430
    .line 431
    new-instance v9, Laawi;

    .line 432
    .line 433
    invoke-direct {v9, v8, v10}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 434
    .line 435
    .line 436
    invoke-static {v9}, Lvdt;->a(Laawj;)Lvdt;

    .line 437
    .line 438
    .line 439
    move-result-object v8
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 440
    :try_start_5
    iget-object v9, v7, Lvdr;->a:Ljava/util/zip/Inflater;

    .line 441
    .line 442
    invoke-virtual {v9}, Ljava/util/zip/Inflater;->reset()V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v2}, Laawj;->d()I

    .line 446
    .line 447
    .line 448
    move-result v9

    .line 449
    if-lez v9, :cond_b

    .line 450
    .line 451
    invoke-virtual {v2, v9}, Laawj;->B(I)V

    .line 452
    .line 453
    .line 454
    :cond_b
    invoke-virtual {v2, v0}, Laawj;->A(I)V

    .line 455
    .line 456
    .line 457
    goto :goto_3

    .line 458
    :catchall_0
    move-exception v0

    .line 459
    iget-object v2, v7, Lvdr;->a:Ljava/util/zip/Inflater;

    .line 460
    .line 461
    invoke-virtual {v2}, Ljava/util/zip/Inflater;->reset()V

    .line 462
    .line 463
    .line 464
    throw v0

    .line 465
    :cond_c
    iget v8, v2, Laawi;->d:I

    .line 466
    .line 467
    iget v9, v2, Laawi;->c:I

    .line 468
    .line 469
    sub-int/2addr v9, v8

    .line 470
    if-gt v0, v9, :cond_d

    .line 471
    .line 472
    if-lez v0, :cond_d

    .line 473
    .line 474
    add-int/2addr v0, v8

    .line 475
    iput v0, v2, Laawi;->d:I

    .line 476
    .line 477
    iget-object v2, v2, Laawi;->b:[B

    .line 478
    .line 479
    invoke-static {v2, v8, v0}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    goto :goto_2

    .line 484
    :cond_d
    invoke-virtual {v2, v0}, Laawi;->I(I)[B

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    :goto_2
    iget-object v2, v7, Lvdr;->a:Ljava/util/zip/Inflater;

    .line 489
    .line 490
    invoke-virtual {v2, v0}, Ljava/util/zip/Inflater;->setInput([B)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 491
    .line 492
    .line 493
    :try_start_6
    new-instance v0, Lvdp;

    .line 494
    .line 495
    invoke-direct {v0, v7}, Lvdp;-><init>(Lvdr;)V

    .line 496
    .line 497
    .line 498
    new-instance v2, Laawi;

    .line 499
    .line 500
    invoke-direct {v2, v0, v10}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 501
    .line 502
    .line 503
    invoke-static {v2}, Lvdt;->a(Laawj;)Lvdt;

    .line 504
    .line 505
    .line 506
    move-result-object v8
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 507
    :try_start_7
    iget-object v0, v7, Lvdr;->a:Ljava/util/zip/Inflater;

    .line 508
    .line 509
    invoke-virtual {v0}, Ljava/util/zip/Inflater;->reset()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 510
    .line 511
    .line 512
    :goto_3
    :try_start_8
    invoke-virtual {v7}, Lvdr;->close()V

    .line 513
    .line 514
    .line 515
    new-instance v0, Lvdv;

    .line 516
    .line 517
    invoke-direct {v0, v8, v6}, Lvdv;-><init>(Lvdt;Lvdo;)V

    .line 518
    .line 519
    .line 520
    new-instance v2, Lvfs;

    .line 521
    .line 522
    const/4 v6, 0x2

    .line 523
    const/4 v7, 0x5

    .line 524
    invoke-direct {v2, v7, v6, v4}, Lvfs;-><init>(IIZ)V

    .line 525
    .line 526
    .line 527
    new-instance v6, Lvfr;

    .line 528
    .line 529
    invoke-direct {v6, v0, v2}, Lvfr;-><init>(Lvdv;Lvfs;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 530
    .line 531
    .line 532
    :try_start_9
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_9
    .catch Ljava/io/FileNotFoundException; {:try_start_9 .. :try_end_9} :catch_1
    .catch Laaya; {:try_start_9 .. :try_end_9} :catch_0
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_2

    .line 533
    .line 534
    .line 535
    move-object v2, v6

    .line 536
    goto/16 :goto_7

    .line 537
    .line 538
    :catchall_1
    move-exception v0

    .line 539
    :try_start_a
    iget-object v2, v7, Lvdr;->a:Ljava/util/zip/Inflater;

    .line 540
    .line 541
    invoke-virtual {v2}, Ljava/util/zip/Inflater;->reset()V

    .line 542
    .line 543
    .line 544
    throw v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 545
    :catchall_2
    move-exception v0

    .line 546
    move-object v2, v0

    .line 547
    :try_start_b
    invoke-virtual {v7}, Lvdr;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 548
    .line 549
    .line 550
    goto :goto_4

    .line 551
    :catchall_3
    move-exception v0

    .line 552
    :try_start_c
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 553
    .line 554
    .line 555
    :goto_4
    throw v2

    .line 556
    :cond_e
    new-instance v2, Laaya;

    .line 557
    .line 558
    new-instance v7, Ljava/lang/StringBuilder;

    .line 559
    .line 560
    invoke-direct {v7, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 561
    .line 562
    .line 563
    invoke-virtual {v7, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 564
    .line 565
    .line 566
    const-string v0, ". Current version is: 1"

    .line 567
    .line 568
    invoke-virtual {v7, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 569
    .line 570
    .line 571
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 572
    .line 573
    .line 574
    move-result-object v0

    .line 575
    invoke-direct {v2, v0}, Laaya;-><init>(Ljava/lang/String;)V

    .line 576
    .line 577
    .line 578
    throw v2
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 579
    :catchall_4
    move-exception v0

    .line 580
    move-object v2, v0

    .line 581
    :try_start_d
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 582
    .line 583
    .line 584
    goto :goto_5

    .line 585
    :catchall_5
    move-exception v0

    .line 586
    :try_start_e
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 587
    .line 588
    .line 589
    :goto_5
    throw v2
    :try_end_e
    .catch Ljava/io/FileNotFoundException; {:try_start_e .. :try_end_e} :catch_1
    .catch Laaya; {:try_start_e .. :try_end_e} :catch_0
    .catch Ljava/lang/Exception; {:try_start_e .. :try_end_e} :catch_2

    .line 590
    :catch_0
    move-exception v0

    .line 591
    move-object/from16 v20, v0

    .line 592
    .line 593
    :try_start_f
    sget-object v19, Ljava/util/logging/Level;->SEVERE:Ljava/util/logging/Level;

    .line 594
    .line 595
    iget-object v0, v1, Lvfu;->a:Lvcz;

    .line 596
    .line 597
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 598
    .line 599
    .line 600
    move-result-object v0

    .line 601
    const-string v21, "Failed to parse snapshot from shared storage for %s"

    .line 602
    .line 603
    iget-object v2, v1, Lvfu;->c:Ljava/lang/String;

    .line 604
    .line 605
    new-array v5, v13, [Ljava/lang/Object;

    .line 606
    .line 607
    aput-object v2, v5, v4

    .line 608
    .line 609
    new-instance v18, Lhpa;

    .line 610
    .line 611
    const/16 v23, 0x11

    .line 612
    .line 613
    const/16 v24, 0x0

    .line 614
    .line 615
    move-object/from16 v22, v5

    .line 616
    .line 617
    invoke-direct/range {v18 .. v24}, Lhpa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 618
    .line 619
    .line 620
    move-object/from16 v2, v18

    .line 621
    .line 622
    sget v5, Lwnx;->a:I

    .line 623
    .line 624
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 625
    .line 626
    .line 627
    move-result-object v5

    .line 628
    new-instance v6, Lacyx;

    .line 629
    .line 630
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 631
    .line 632
    .line 633
    new-instance v7, Lacdk;

    .line 634
    .line 635
    invoke-direct {v7, v6, v5, v2, v13}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 636
    .line 637
    .line 638
    invoke-interface {v0, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 639
    .line 640
    .line 641
    new-instance v0, Lvfs;

    .line 642
    .line 643
    const/16 v2, 0x9

    .line 644
    .line 645
    invoke-direct {v0, v2, v4}, Lvfs;-><init>(IZ)V

    .line 646
    .line 647
    .line 648
    new-instance v2, Lvfr;

    .line 649
    .line 650
    const/4 v5, 0x0

    .line 651
    invoke-direct {v2, v5, v0}, Lvfr;-><init>(Lvdv;Lvfs;)V

    .line 652
    .line 653
    .line 654
    goto/16 :goto_7

    .line 655
    .line 656
    :catch_1
    sget-object v18, Ljava/util/logging/Level;->INFO:Ljava/util/logging/Level;

    .line 657
    .line 658
    iget-object v0, v1, Lvfu;->a:Lvcz;

    .line 659
    .line 660
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 661
    .line 662
    .line 663
    move-result-object v0

    .line 664
    const-string v20, "Shared storage file not found for %s"

    .line 665
    .line 666
    iget-object v2, v1, Lvfu;->c:Ljava/lang/String;

    .line 667
    .line 668
    new-array v5, v13, [Ljava/lang/Object;

    .line 669
    .line 670
    aput-object v2, v5, v4

    .line 671
    .line 672
    new-instance v17, Lhpa;

    .line 673
    .line 674
    const/16 v22, 0x11

    .line 675
    .line 676
    const/16 v23, 0x0

    .line 677
    .line 678
    const/16 v19, 0x0

    .line 679
    .line 680
    move-object/from16 v21, v5

    .line 681
    .line 682
    invoke-direct/range {v17 .. v23}, Lhpa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 683
    .line 684
    .line 685
    move-object/from16 v2, v17

    .line 686
    .line 687
    sget v5, Lwnx;->a:I

    .line 688
    .line 689
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 690
    .line 691
    .line 692
    move-result-object v5

    .line 693
    new-instance v6, Lacyx;

    .line 694
    .line 695
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 696
    .line 697
    .line 698
    new-instance v7, Lacdk;

    .line 699
    .line 700
    invoke-direct {v7, v6, v5, v2, v13}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 701
    .line 702
    .line 703
    invoke-interface {v0, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 704
    .line 705
    .line 706
    new-instance v0, Lvfs;

    .line 707
    .line 708
    invoke-direct {v0, v11, v4}, Lvfs;-><init>(IZ)V

    .line 709
    .line 710
    .line 711
    new-instance v2, Lvfr;

    .line 712
    .line 713
    const/4 v5, 0x0

    .line 714
    invoke-direct {v2, v5, v0}, Lvfr;-><init>(Lvdv;Lvfs;)V
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_2

    .line 715
    .line 716
    .line 717
    goto :goto_7

    .line 718
    :catch_2
    move-exception v0

    .line 719
    move-object/from16 v18, v0

    .line 720
    .line 721
    iget-object v0, v1, Lvfu;->a:Lvcz;

    .line 722
    .line 723
    sget-object v17, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 724
    .line 725
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 726
    .line 727
    .line 728
    move-result-object v0

    .line 729
    iget-object v2, v1, Lvfu;->c:Ljava/lang/String;

    .line 730
    .line 731
    new-array v5, v13, [Ljava/lang/Object;

    .line 732
    .line 733
    aput-object v2, v5, v4

    .line 734
    .line 735
    new-instance v16, Lhpa;

    .line 736
    .line 737
    const/16 v21, 0x11

    .line 738
    .line 739
    const/16 v22, 0x0

    .line 740
    .line 741
    const-string v19, "Failed to read shared file for %s"

    .line 742
    .line 743
    move-object/from16 v20, v5

    .line 744
    .line 745
    invoke-direct/range {v16 .. v22}, Lhpa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 746
    .line 747
    .line 748
    move-object/from16 v2, v16

    .line 749
    .line 750
    sget v5, Lwnx;->a:I

    .line 751
    .line 752
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 753
    .line 754
    .line 755
    move-result-object v5

    .line 756
    new-instance v6, Lacyx;

    .line 757
    .line 758
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 759
    .line 760
    .line 761
    new-instance v7, Lacdk;

    .line 762
    .line 763
    invoke-direct {v7, v6, v5, v2, v13}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 764
    .line 765
    .line 766
    invoke-interface {v0, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 767
    .line 768
    .line 769
    sget-object v0, Lvdv;->a:Lvdv;

    .line 770
    .line 771
    new-instance v2, Lvfs;

    .line 772
    .line 773
    const/16 v5, 0xa

    .line 774
    .line 775
    invoke-direct {v2, v3, v5, v4}, Lvfs;-><init>(IIZ)V

    .line 776
    .line 777
    .line 778
    new-instance v5, Lvfr;

    .line 779
    .line 780
    invoke-direct {v5, v0, v2}, Lvfr;-><init>(Lvdv;Lvfs;)V

    .line 781
    .line 782
    .line 783
    :goto_6
    move-object v2, v5

    .line 784
    :goto_7
    iget-object v0, v2, Lvfr;->a:Lvdv;

    .line 785
    .line 786
    if-eqz v0, :cond_f

    .line 787
    .line 788
    iget-object v0, v2, Lvfr;->a:Lvdv;

    .line 789
    .line 790
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 791
    .line 792
    .line 793
    iget-object v1, v2, Lvfr;->b:Lvfs;

    .line 794
    .line 795
    new-instance v2, Lvft;

    .line 796
    .line 797
    invoke-direct {v2, v0, v1}, Lvft;-><init>(Lvdv;Lvfs;)V

    .line 798
    .line 799
    .line 800
    return-object v2

    .line 801
    :cond_f
    iget-object v2, v2, Lvfr;->b:Lvfs;

    .line 802
    .line 803
    :try_start_10
    iget-object v0, v1, Lvfu;->b:Lwsj;

    .line 804
    .line 805
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 806
    .line 807
    .line 808
    move-result-object v0

    .line 809
    check-cast v0, Ljava/lang/String;

    .line 810
    .line 811
    new-instance v5, Ljava/io/FileInputStream;

    .line 812
    .line 813
    invoke-direct {v5, v0}, Ljava/io/FileInputStream;-><init>(Ljava/lang/String;)V
    :try_end_10
    .catch Ljava/io/IOException; {:try_start_10 .. :try_end_10} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_10 .. :try_end_10} :catch_3

    .line 814
    .line 815
    .line 816
    :try_start_11
    sget-object v0, Laawt;->a:Laawt;

    .line 817
    .line 818
    sget-object v6, Lvfv;->a:Lvfv;

    .line 819
    .line 820
    sget v7, Laawj;->l:I

    .line 821
    .line 822
    new-instance v7, Laawi;

    .line 823
    .line 824
    invoke-direct {v7, v5, v10}, Laawi;-><init>(Ljava/io/InputStream;I)V

    .line 825
    .line 826
    .line 827
    invoke-static {v6, v7, v0}, Laaxe;->z(Laaxe;Laawj;Laawt;)Laaxe;

    .line 828
    .line 829
    .line 830
    move-result-object v0

    .line 831
    invoke-static {v0}, Laaxe;->S(Laaxe;)V

    .line 832
    .line 833
    .line 834
    check-cast v0, Lvfv;

    .line 835
    .line 836
    new-instance v6, Lvfs;

    .line 837
    .line 838
    iget v7, v2, Lvfs;->c:I

    .line 839
    .line 840
    iget-boolean v8, v2, Lvfs;->a:Z

    .line 841
    .line 842
    const/4 v9, 0x4

    .line 843
    invoke-direct {v6, v9, v7, v8}, Lvfs;-><init>(IIZ)V

    .line 844
    .line 845
    .line 846
    new-instance v7, Lvft;

    .line 847
    .line 848
    invoke-direct {v7, v0, v6}, Lvft;-><init>(Lvfv;Lvfs;)V
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_6

    .line 849
    .line 850
    .line 851
    :try_start_12
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_12
    .catch Ljava/io/IOException; {:try_start_12 .. :try_end_12} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_12 .. :try_end_12} :catch_3

    .line 852
    .line 853
    .line 854
    move-object v2, v7

    .line 855
    goto :goto_9

    .line 856
    :catchall_6
    move-exception v0

    .line 857
    move-object v6, v0

    .line 858
    :try_start_13
    invoke-virtual {v5}, Ljava/io/InputStream;->close()V
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_7

    .line 859
    .line 860
    .line 861
    goto :goto_8

    .line 862
    :catchall_7
    move-exception v0

    .line 863
    :try_start_14
    invoke-virtual {v6, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 864
    .line 865
    .line 866
    :goto_8
    throw v6
    :try_end_14
    .catch Ljava/io/IOException; {:try_start_14 .. :try_end_14} :catch_3
    .catch Ljava/lang/RuntimeException; {:try_start_14 .. :try_end_14} :catch_3

    .line 867
    :catch_3
    iget-object v0, v1, Lvfu;->a:Lvcz;

    .line 868
    .line 869
    sget-object v6, Ljava/util/logging/Level;->INFO:Ljava/util/logging/Level;

    .line 870
    .line 871
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 872
    .line 873
    .line 874
    move-result-object v0

    .line 875
    iget-object v1, v1, Lvfu;->c:Ljava/lang/String;

    .line 876
    .line 877
    new-array v9, v13, [Ljava/lang/Object;

    .line 878
    .line 879
    aput-object v1, v9, v4

    .line 880
    .line 881
    new-instance v5, Lhpa;

    .line 882
    .line 883
    const/16 v10, 0x11

    .line 884
    .line 885
    const/4 v11, 0x0

    .line 886
    const/4 v7, 0x0

    .line 887
    const-string v8, "Unable to retrieve flag snapshot for %s, using defaults."

    .line 888
    .line 889
    invoke-direct/range {v5 .. v11}, Lhpa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 890
    .line 891
    .line 892
    sget v1, Lwnx;->a:I

    .line 893
    .line 894
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 895
    .line 896
    .line 897
    move-result-object v1

    .line 898
    new-instance v6, Lacyx;

    .line 899
    .line 900
    invoke-direct {v6}, Ljava/lang/Object;-><init>()V

    .line 901
    .line 902
    .line 903
    new-instance v7, Lacdk;

    .line 904
    .line 905
    invoke-direct {v7, v6, v1, v5, v13}, Lacdk;-><init>(Lacyx;Lwnp;Ljava/lang/Runnable;I)V

    .line 906
    .line 907
    .line 908
    invoke-interface {v0, v7}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 909
    .line 910
    .line 911
    iget-boolean v0, v2, Lvfs;->a:Z

    .line 912
    .line 913
    if-eqz v0, :cond_10

    .line 914
    .line 915
    sget-object v0, Lvfv;->a:Lvfv;

    .line 916
    .line 917
    new-instance v1, Lvfs;

    .line 918
    .line 919
    const/16 v2, 0xb

    .line 920
    .line 921
    invoke-direct {v1, v3, v2, v13}, Lvfs;-><init>(IIZ)V

    .line 922
    .line 923
    .line 924
    new-instance v2, Lvft;

    .line 925
    .line 926
    invoke-direct {v2, v0, v1}, Lvft;-><init>(Lvfv;Lvfs;)V

    .line 927
    .line 928
    .line 929
    goto :goto_9

    .line 930
    :cond_10
    sget-object v0, Lvdv;->a:Lvdv;

    .line 931
    .line 932
    new-instance v1, Lvfs;

    .line 933
    .line 934
    const/16 v2, 0x10

    .line 935
    .line 936
    invoke-direct {v1, v3, v2, v4}, Lvfs;-><init>(IIZ)V

    .line 937
    .line 938
    .line 939
    new-instance v2, Lvft;

    .line 940
    .line 941
    invoke-direct {v2, v0, v1}, Lvft;-><init>(Lvdv;Lvfs;)V

    .line 942
    .line 943
    .line 944
    goto :goto_9

    .line 945
    :cond_11
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 946
    .line 947
    const-string v1, "secret must not be empty"

    .line 948
    .line 949
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 950
    .line 951
    .line 952
    throw v0

    .line 953
    :cond_12
    sget-object v0, Lvfv;->a:Lvfv;

    .line 954
    .line 955
    new-instance v1, Lvfs;

    .line 956
    .line 957
    const/16 v2, 0x12

    .line 958
    .line 959
    invoke-direct {v1, v3, v2, v4}, Lvfs;-><init>(IIZ)V

    .line 960
    .line 961
    .line 962
    new-instance v2, Lvft;

    .line 963
    .line 964
    invoke-direct {v2, v0, v1}, Lvft;-><init>(Lvfv;Lvfs;)V

    .line 965
    .line 966
    .line 967
    :goto_9
    return-object v2
.end method

.method public final c(Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lvfu;->a:Lvcz;

    .line 2
    .line 3
    invoke-virtual {v0}, Lvcz;->e()Lucg;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iget-object p0, p0, Lvfu;->c:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 10
    .line 11
    .line 12
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 13
    .line 14
    .line 15
    iget-object v1, v1, Lucg;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v1, Lmfb;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-virtual {v1, p0, p1, v2}, Lmfb;->c(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lmgt;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    sget-object p1, Lyav;->a:Lyav;

    .line 25
    .line 26
    new-instance v1, Lvdm;

    .line 27
    .line 28
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, p1, v1}, Lmgt;->a(Ljava/util/concurrent/Executor;Lmgf;)Lmgt;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-static {p0}, Lucg;->l(Lmgt;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    new-instance p1, Lunm;

    .line 40
    .line 41
    const/16 v1, 0xa

    .line 42
    .line 43
    invoke-direct {p1, v1}, Lunm;-><init>(I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Lvcz;->b()Lycf;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    sget v1, Lyab;->c:I

    .line 51
    .line 52
    new-instance v1, Lyaa;

    .line 53
    .line 54
    invoke-direct {v1, p0, p1}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 55
    .line 56
    .line 57
    invoke-static {v0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-interface {p0, v1, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 62
    .line 63
    .line 64
    return-object v1
.end method

.method public final d(Lvfv;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lkfv;

    .line 2
    .line 3
    const/16 v1, 0x14

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lkfv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lvfu;->a:Lvcz;

    .line 10
    .line 11
    invoke-virtual {p0}, Lvcz;->b()Lycf;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance p1, Lycw;

    .line 16
    .line 17
    invoke-direct {p1, v0}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 18
    .line 19
    .line 20
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 21
    .line 22
    .line 23
    return-object p1
.end method
