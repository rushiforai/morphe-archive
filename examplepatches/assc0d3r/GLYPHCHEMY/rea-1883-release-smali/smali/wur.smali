.class public final Lwur;
.super Ljava/util/AbstractMap;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/ConcurrentMap;
.implements Lj$/util/concurrent/ConcurrentMap;


# static fields
.field static final a:Ljava/util/logging/Logger;

.field static final b:Lwug;

.field static final c:Ljava/util/Queue;

.field public static final synthetic x:I

.field private static final y:Z


# instance fields
.field final d:I

.field final e:I

.field final f:[Lwtx;

.field final g:I

.field final h:Lwqq;

.field final i:Lwqq;

.field final j:Lwtz;

.field final k:Lwtz;

.field final l:J

.field final m:J

.field final n:J

.field final o:Ljava/util/Queue;

.field final p:Lwut;

.field final q:Lwsp;

.field final r:Lwto;

.field s:Ljava/util/Set;

.field t:Ljava/util/Collection;

.field u:Ljava/util/Set;

.field final v:Lwsz;

.field final w:Lswq;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-class v0, Lwur;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Ljava/util/logging/Logger;->getLogger(Ljava/lang/String;)Ljava/util/logging/Logger;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Lwur;->a:Ljava/util/logging/Logger;

    .line 12
    .line 13
    new-instance v0, Lwtb;

    .line 14
    .line 15
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    sput-object v0, Lwur;->b:Lwug;

    .line 19
    .line 20
    new-instance v0, Lwtc;

    .line 21
    .line 22
    invoke-direct {v0}, Lwtc;-><init>()V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lwur;->c:Ljava/util/Queue;

    .line 26
    .line 27
    const-string v0, "java.runtime.name"

    .line 28
    .line 29
    const-string v1, ""

    .line 30
    .line 31
    invoke-static {v0, v1}, Ljava/lang/System;->getProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Ljava/lang/String;

    .line 40
    .line 41
    const-string v1, "Android"

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    sput-boolean v0, Lwur;->y:Z

    .line 48
    .line 49
    return-void
.end method

.method public constructor <init>(Lwta;)V
    .locals 13

    .line 1
    invoke-direct {p0}, Ljava/util/AbstractMap;-><init>()V

    .line 2
    .line 3
    .line 4
    iget v0, p1, Lwta;->d:I

    .line 5
    .line 6
    const/4 v1, -0x1

    .line 7
    const/4 v2, 0x4

    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    move v0, v2

    .line 11
    :cond_0
    const/high16 v1, 0x10000

    .line 12
    .line 13
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iput v0, p0, Lwur;->g:I

    .line 18
    .line 19
    invoke-virtual {p1}, Lwta;->b()Lwtz;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    iput-object v0, p0, Lwur;->j:Lwtz;

    .line 24
    .line 25
    invoke-virtual {p1}, Lwta;->c()Lwtz;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    iput-object v1, p0, Lwur;->k:Lwtz;

    .line 30
    .line 31
    iget-object v1, p1, Lwta;->k:Lwqq;

    .line 32
    .line 33
    invoke-virtual {p1}, Lwta;->b()Lwtz;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    invoke-virtual {v3}, Lwtz;->a()Lwqq;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-static {v1, v3}, Lwcs;->bJ(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    check-cast v1, Lwqq;

    .line 46
    .line 47
    iput-object v1, p0, Lwur;->h:Lwqq;

    .line 48
    .line 49
    iget-object v1, p1, Lwta;->l:Lwqq;

    .line 50
    .line 51
    invoke-virtual {p1}, Lwta;->c()Lwtz;

    .line 52
    .line 53
    .line 54
    move-result-object v3

    .line 55
    invoke-virtual {v3}, Lwtz;->a()Lwqq;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    invoke-static {v1, v3}, Lwcs;->bJ(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    check-cast v1, Lwqq;

    .line 64
    .line 65
    iput-object v1, p0, Lwur;->i:Lwqq;

    .line 66
    .line 67
    iget-wide v3, p1, Lwta;->i:J

    .line 68
    .line 69
    const-wide/16 v5, 0x0

    .line 70
    .line 71
    cmp-long v1, v3, v5

    .line 72
    .line 73
    if-eqz v1, :cond_2

    .line 74
    .line 75
    iget-wide v3, p1, Lwta;->j:J

    .line 76
    .line 77
    cmp-long v1, v3, v5

    .line 78
    .line 79
    if-eqz v1, :cond_2

    .line 80
    .line 81
    iget-object v1, p1, Lwta;->p:Lwsz;

    .line 82
    .line 83
    if-nez v1, :cond_1

    .line 84
    .line 85
    iget-wide v3, p1, Lwta;->e:J

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_1
    iget-wide v3, p1, Lwta;->f:J

    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_2
    move-wide v3, v5

    .line 92
    :goto_0
    iput-wide v3, p0, Lwur;->l:J

    .line 93
    .line 94
    iget-object v1, p1, Lwta;->p:Lwsz;

    .line 95
    .line 96
    sget-object v7, Lwsz;->a:Lwsz;

    .line 97
    .line 98
    invoke-static {v1, v7}, Lwcs;->bJ(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    check-cast v1, Lwsz;

    .line 103
    .line 104
    iput-object v1, p0, Lwur;->v:Lwsz;

    .line 105
    .line 106
    iget-wide v7, p1, Lwta;->j:J

    .line 107
    .line 108
    const-wide/16 v9, -0x1

    .line 109
    .line 110
    cmp-long v1, v7, v9

    .line 111
    .line 112
    if-nez v1, :cond_3

    .line 113
    .line 114
    move-wide v7, v5

    .line 115
    :cond_3
    iput-wide v7, p0, Lwur;->m:J

    .line 116
    .line 117
    iget-wide v7, p1, Lwta;->i:J

    .line 118
    .line 119
    cmp-long v1, v7, v9

    .line 120
    .line 121
    if-eqz v1, :cond_4

    .line 122
    .line 123
    move-wide v5, v7

    .line 124
    :cond_4
    iput-wide v5, p0, Lwur;->n:J

    .line 125
    .line 126
    iget-object v1, p1, Lwta;->m:Lwut;

    .line 127
    .line 128
    sget-object v5, Lwsy;->a:Lwsy;

    .line 129
    .line 130
    invoke-static {v1, v5}, Lwcs;->bJ(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    check-cast v1, Lwut;

    .line 135
    .line 136
    iput-object v1, p0, Lwur;->p:Lwut;

    .line 137
    .line 138
    if-ne v1, v5, :cond_5

    .line 139
    .line 140
    sget-object v1, Lwur;->c:Ljava/util/Queue;

    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_5
    new-instance v1, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 144
    .line 145
    invoke-direct {v1}, Lj$/util/concurrent/ConcurrentLinkedQueue;-><init>()V

    .line 146
    .line 147
    .line 148
    :goto_1
    iput-object v1, p0, Lwur;->o:Ljava/util/Queue;

    .line 149
    .line 150
    invoke-virtual {p0}, Lwur;->l()Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    const/4 v5, 0x0

    .line 155
    const/4 v6, 0x1

    .line 156
    if-nez v1, :cond_6

    .line 157
    .line 158
    invoke-virtual {p0}, Lwur;->i()Z

    .line 159
    .line 160
    .line 161
    move-result v1

    .line 162
    if-nez v1, :cond_6

    .line 163
    .line 164
    move v1, v5

    .line 165
    goto :goto_2

    .line 166
    :cond_6
    move v1, v6

    .line 167
    :goto_2
    iget-object v7, p1, Lwta;->n:Lwsp;

    .line 168
    .line 169
    if-nez v7, :cond_8

    .line 170
    .line 171
    if-eqz v1, :cond_7

    .line 172
    .line 173
    sget-object v7, Lwsp;->b:Lwsp;

    .line 174
    .line 175
    goto :goto_3

    .line 176
    :cond_7
    sget-object v7, Lwta;->b:Lwsp;

    .line 177
    .line 178
    :cond_8
    :goto_3
    iput-object v7, p0, Lwur;->q:Lwsp;

    .line 179
    .line 180
    invoke-virtual {p0}, Lwur;->m()Z

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    if-nez v1, :cond_9

    .line 185
    .line 186
    invoke-virtual {p0}, Lwur;->i()Z

    .line 187
    .line 188
    .line 189
    move-result v1

    .line 190
    if-nez v1, :cond_9

    .line 191
    .line 192
    move v1, v5

    .line 193
    goto :goto_4

    .line 194
    :cond_9
    move v1, v6

    .line 195
    :goto_4
    invoke-virtual {p0}, Lwur;->j()Z

    .line 196
    .line 197
    .line 198
    move-result v7

    .line 199
    if-nez v7, :cond_a

    .line 200
    .line 201
    invoke-virtual {p0}, Lwur;->l()Z

    .line 202
    .line 203
    .line 204
    move-result v7

    .line 205
    if-nez v7, :cond_a

    .line 206
    .line 207
    move v7, v5

    .line 208
    goto :goto_5

    .line 209
    :cond_a
    move v7, v6

    .line 210
    :goto_5
    sget-object v8, Lwto;->a:Lwto;

    .line 211
    .line 212
    sget-object v8, Lwtz;->c:Lwtz;

    .line 213
    .line 214
    if-eq v0, v8, :cond_b

    .line 215
    .line 216
    move v2, v5

    .line 217
    :cond_b
    or-int/2addr v2, v1

    .line 218
    if-eq v6, v7, :cond_c

    .line 219
    .line 220
    move v0, v5

    .line 221
    goto :goto_6

    .line 222
    :cond_c
    const/4 v0, 0x2

    .line 223
    :goto_6
    or-int/2addr v2, v0

    .line 224
    sget-object v0, Lwto;->i:[Lwto;

    .line 225
    .line 226
    aget-object v0, v0, v2

    .line 227
    .line 228
    iput-object v0, p0, Lwur;->r:Lwto;

    .line 229
    .line 230
    iget-object v0, p1, Lwta;->o:Lwsj;

    .line 231
    .line 232
    check-cast v0, Lwsm;

    .line 233
    .line 234
    iget-object v0, v0, Lwsm;->a:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v0, Lwcs;

    .line 237
    .line 238
    const/4 v0, 0x0

    .line 239
    iput-object v0, p0, Lwur;->w:Lswq;

    .line 240
    .line 241
    invoke-virtual {p0}, Lwur;->h()Z

    .line 242
    .line 243
    .line 244
    move-result v0

    .line 245
    if-eqz v0, :cond_d

    .line 246
    .line 247
    invoke-virtual {p0}, Lwur;->g()Z

    .line 248
    .line 249
    .line 250
    move-result v0

    .line 251
    if-nez v0, :cond_d

    .line 252
    .line 253
    const-wide/16 v0, 0x10

    .line 254
    .line 255
    invoke-static {v0, v1, v3, v4}, Ljava/lang/Math;->min(JJ)J

    .line 256
    .line 257
    .line 258
    move-result-wide v0

    .line 259
    long-to-int v0, v0

    .line 260
    goto :goto_7

    .line 261
    :cond_d
    const/16 v0, 0x10

    .line 262
    .line 263
    :goto_7
    move v2, v5

    .line 264
    move v1, v6

    .line 265
    :goto_8
    iget v3, p0, Lwur;->g:I

    .line 266
    .line 267
    if-ge v1, v3, :cond_f

    .line 268
    .line 269
    invoke-virtual {p0}, Lwur;->h()Z

    .line 270
    .line 271
    .line 272
    move-result v3

    .line 273
    if-eqz v3, :cond_e

    .line 274
    .line 275
    int-to-long v3, v1

    .line 276
    const-wide/16 v7, 0x14

    .line 277
    .line 278
    mul-long/2addr v3, v7

    .line 279
    iget-wide v7, p0, Lwur;->l:J

    .line 280
    .line 281
    cmp-long v3, v3, v7

    .line 282
    .line 283
    if-gtz v3, :cond_f

    .line 284
    .line 285
    :cond_e
    add-int/lit8 v2, v2, 0x1

    .line 286
    .line 287
    shl-int/lit8 v1, v1, 0x1

    .line 288
    .line 289
    goto :goto_8

    .line 290
    :cond_f
    rsub-int/lit8 v2, v2, 0x20

    .line 291
    .line 292
    iput v2, p0, Lwur;->e:I

    .line 293
    .line 294
    add-int/lit8 v2, v1, -0x1

    .line 295
    .line 296
    iput v2, p0, Lwur;->d:I

    .line 297
    .line 298
    new-array v2, v1, [Lwtx;

    .line 299
    .line 300
    iput-object v2, p0, Lwur;->f:[Lwtx;

    .line 301
    .line 302
    div-int v2, v0, v1

    .line 303
    .line 304
    mul-int v3, v2, v1

    .line 305
    .line 306
    if-ge v3, v0, :cond_10

    .line 307
    .line 308
    add-int/lit8 v2, v2, 0x1

    .line 309
    .line 310
    :cond_10
    :goto_9
    if-ge v6, v2, :cond_11

    .line 311
    .line 312
    shl-int/lit8 v6, v6, 0x1

    .line 313
    .line 314
    goto :goto_9

    .line 315
    :cond_11
    invoke-virtual {p0}, Lwur;->h()Z

    .line 316
    .line 317
    .line 318
    move-result v0

    .line 319
    if-eqz v0, :cond_13

    .line 320
    .line 321
    int-to-long v0, v1

    .line 322
    iget-wide v2, p0, Lwur;->l:J

    .line 323
    .line 324
    div-long v7, v2, v0

    .line 325
    .line 326
    const-wide/16 v11, 0x1

    .line 327
    .line 328
    add-long/2addr v7, v11

    .line 329
    rem-long/2addr v2, v0

    .line 330
    :goto_a
    iget-object v0, p0, Lwur;->f:[Lwtx;

    .line 331
    .line 332
    array-length v1, v0

    .line 333
    if-ge v5, v1, :cond_14

    .line 334
    .line 335
    int-to-long v11, v5

    .line 336
    cmp-long v1, v11, v2

    .line 337
    .line 338
    if-nez v1, :cond_12

    .line 339
    .line 340
    add-long/2addr v7, v9

    .line 341
    :cond_12
    iget-object v1, p1, Lwta;->o:Lwsj;

    .line 342
    .line 343
    check-cast v1, Lwsm;

    .line 344
    .line 345
    iget-object v1, v1, Lwsm;->a:Ljava/lang/Object;

    .line 346
    .line 347
    check-cast v1, Lwcs;

    .line 348
    .line 349
    new-instance v1, Lwtx;

    .line 350
    .line 351
    invoke-direct {v1, p0, v6, v7, v8}, Lwtx;-><init>(Lwur;IJ)V

    .line 352
    .line 353
    .line 354
    aput-object v1, v0, v5

    .line 355
    .line 356
    add-int/lit8 v5, v5, 0x1

    .line 357
    .line 358
    goto :goto_a

    .line 359
    :cond_13
    :goto_b
    iget-object v0, p0, Lwur;->f:[Lwtx;

    .line 360
    .line 361
    array-length v1, v0

    .line 362
    if-ge v5, v1, :cond_14

    .line 363
    .line 364
    iget-object v1, p1, Lwta;->o:Lwsj;

    .line 365
    .line 366
    check-cast v1, Lwsm;

    .line 367
    .line 368
    iget-object v1, v1, Lwsm;->a:Ljava/lang/Object;

    .line 369
    .line 370
    check-cast v1, Lwcs;

    .line 371
    .line 372
    new-instance v1, Lwtx;

    .line 373
    .line 374
    invoke-direct {v1, p0, v6, v9, v10}, Lwtx;-><init>(Lwur;IJ)V

    .line 375
    .line 376
    .line 377
    aput-object v1, v0, v5

    .line 378
    .line 379
    add-int/lit8 v5, v5, 0x1

    .line 380
    .line 381
    goto :goto_b

    .line 382
    :cond_14
    return-void
.end method

.method static c(Lwus;Lwus;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1}, Lwus;->l(Lwus;)V

    .line 2
    .line 3
    .line 4
    invoke-interface {p1, p0}, Lwus;->n(Lwus;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method static d(Lwus;Lwus;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1}, Lwus;->m(Lwus;)V

    .line 2
    .line 3
    .line 4
    invoke-interface {p1, p0}, Lwus;->o(Lwus;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method static e(Lwus;)V
    .locals 1

    .line 1
    sget-object v0, Lwtw;->a:Lwtw;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lwus;->l(Lwus;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0, v0}, Lwus;->n(Lwus;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method static f(Lwus;)V
    .locals 1

    .line 1
    sget-object v0, Lwtw;->a:Lwtw;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lwus;->m(Lwus;)V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0, v0}, Lwus;->o(Lwus;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public static p(Ljava/lang/Object;)V
    .locals 2

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    sget-boolean v0, Lwur;->y:Z

    .line 4
    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    sparse-switch v1, :sswitch_data_0

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :sswitch_0
    const-string v1, "java.time.chrono.ThaiBuddhistDate"

    .line 24
    .line 25
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    return-void

    .line 32
    :sswitch_1
    const-string v1, "java.time.ZonedDateTime"

    .line 33
    .line 34
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    if-nez v0, :cond_0

    .line 39
    .line 40
    return-void

    .line 41
    :sswitch_2
    const-string v1, "java.time.Instant"

    .line 42
    .line 43
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-nez v0, :cond_0

    .line 48
    .line 49
    return-void

    .line 50
    :sswitch_3
    const-string v1, "java.time.chrono.JapaneseDate"

    .line 51
    .line 52
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-nez v0, :cond_0

    .line 57
    .line 58
    return-void

    .line 59
    :sswitch_4
    const-string v1, "java.lang.Double"

    .line 60
    .line 61
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-nez v0, :cond_0

    .line 66
    .line 67
    return-void

    .line 68
    :sswitch_5
    const-string v1, "java.time.Period"

    .line 69
    .line 70
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-nez v0, :cond_0

    .line 75
    .line 76
    return-void

    .line 77
    :sswitch_6
    const-string v1, "java.time.MonthDay"

    .line 78
    .line 79
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result v0

    .line 83
    if-nez v0, :cond_0

    .line 84
    .line 85
    return-void

    .line 86
    :sswitch_7
    const-string v1, "java.lang.Byte"

    .line 87
    .line 88
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-nez v0, :cond_0

    .line 93
    .line 94
    return-void

    .line 95
    :sswitch_8
    const-string v1, "java.lang.Character"

    .line 96
    .line 97
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v0

    .line 101
    if-nez v0, :cond_0

    .line 102
    .line 103
    return-void

    .line 104
    :sswitch_9
    const-string v1, "java.util.OptionalLong"

    .line 105
    .line 106
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    if-nez v0, :cond_0

    .line 111
    .line 112
    return-void

    .line 113
    :sswitch_a
    const-string v1, "java.lang.Short"

    .line 114
    .line 115
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-nez v0, :cond_0

    .line 120
    .line 121
    goto :goto_0

    .line 122
    :sswitch_b
    const-string v1, "java.time.YearMonth"

    .line 123
    .line 124
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    if-nez v0, :cond_0

    .line 129
    .line 130
    goto :goto_0

    .line 131
    :sswitch_c
    const-string v1, "java.util.Optional"

    .line 132
    .line 133
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-nez v0, :cond_0

    .line 138
    .line 139
    goto :goto_0

    .line 140
    :sswitch_d
    const-string v1, "java.time.chrono.MinguoDate"

    .line 141
    .line 142
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result v0

    .line 146
    if-nez v0, :cond_0

    .line 147
    .line 148
    goto :goto_0

    .line 149
    :sswitch_e
    const-string v1, "java.time.Duration"

    .line 150
    .line 151
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 152
    .line 153
    .line 154
    move-result v0

    .line 155
    if-nez v0, :cond_0

    .line 156
    .line 157
    goto :goto_0

    .line 158
    :sswitch_f
    const-string v1, "java.time.Year"

    .line 159
    .line 160
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    if-nez v0, :cond_0

    .line 165
    .line 166
    goto :goto_0

    .line 167
    :sswitch_10
    const-string v1, "java.util.OptionalDouble"

    .line 168
    .line 169
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    move-result v0

    .line 173
    if-nez v0, :cond_0

    .line 174
    .line 175
    goto :goto_0

    .line 176
    :sswitch_11
    const-string v1, "java.time.LocalTime"

    .line 177
    .line 178
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    if-nez v0, :cond_0

    .line 183
    .line 184
    goto :goto_0

    .line 185
    :sswitch_12
    const-string v1, "java.time.LocalDate"

    .line 186
    .line 187
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    if-nez v0, :cond_0

    .line 192
    .line 193
    goto :goto_0

    .line 194
    :sswitch_13
    const-string v1, "java.time.OffsetTime"

    .line 195
    .line 196
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v0

    .line 200
    if-nez v0, :cond_0

    .line 201
    .line 202
    goto :goto_0

    .line 203
    :sswitch_14
    const-string v1, "java.util.OptionalInt"

    .line 204
    .line 205
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 206
    .line 207
    .line 208
    move-result v0

    .line 209
    if-nez v0, :cond_0

    .line 210
    .line 211
    goto :goto_0

    .line 212
    :sswitch_15
    const-string v1, "java.time.chrono.HijrahDate"

    .line 213
    .line 214
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result v0

    .line 218
    if-eqz v0, :cond_1

    .line 219
    .line 220
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 225
    .line 226
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    const-string v1, "Cannot create a weak or soft reference to a value class: "

    .line 235
    .line 236
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    throw v0

    .line 244
    :cond_1
    :goto_0
    return-void

    .line 245
    :sswitch_data_0
    .sparse-switch
        -0x7e8aff8c -> :sswitch_15
        -0x7b9d8951 -> :sswitch_14
        -0x724a7beb -> :sswitch_13
        -0x4a4c5afc -> :sswitch_12
        -0x4a44f7dd -> :sswitch_11
        -0x4a26daef -> :sswitch_10
        -0x3f5829ee -> :sswitch_f
        -0x3d015717 -> :sswitch_e
        -0x3cf8114d -> :sswitch_d
        -0x2d66eae0 -> :sswitch_c
        -0x2009a872 -> :sswitch_b
        -0x1ec16c58 -> :sswitch_a
        0x7edbfbc -> :sswitch_9
        0x9415455 -> :sswitch_8
        0x17c0bc5c -> :sswitch_7
        0x26b63451 -> :sswitch_6
        0x26b6a256 -> :sswitch_5
        0x2d605225 -> :sswitch_4
        0x39b49635 -> :sswitch_3
        0x4d408bec -> :sswitch_2
        0x59b99fbe -> :sswitch_1
        0x5a7c2ef5 -> :sswitch_0
    .end sparse-switch
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)I
    .locals 1

    .line 1
    iget-object p0, p0, Lwur;->h:Lwqq;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lwqq;->c(Ljava/lang/Object;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    shl-int/lit8 p1, p0, 0xf

    .line 8
    .line 9
    xor-int/lit16 p1, p1, -0x3283

    .line 10
    .line 11
    add-int/2addr p0, p1

    .line 12
    ushr-int/lit8 p1, p0, 0xa

    .line 13
    .line 14
    xor-int/2addr p0, p1

    .line 15
    shl-int/lit8 p1, p0, 0x3

    .line 16
    .line 17
    add-int/2addr p0, p1

    .line 18
    ushr-int/lit8 p1, p0, 0x6

    .line 19
    .line 20
    xor-int/2addr p0, p1

    .line 21
    shl-int/lit8 p1, p0, 0x2

    .line 22
    .line 23
    shl-int/lit8 v0, p0, 0xe

    .line 24
    .line 25
    add-int/2addr p1, v0

    .line 26
    add-int/2addr p0, p1

    .line 27
    ushr-int/lit8 p1, p0, 0x10

    .line 28
    .line 29
    xor-int/2addr p0, p1

    .line 30
    return p0
.end method

.method public final b(I)Lwtx;
    .locals 1

    .line 1
    iget v0, p0, Lwur;->e:I

    .line 2
    .line 3
    ushr-int/2addr p1, v0

    .line 4
    iget v0, p0, Lwur;->d:I

    .line 5
    .line 6
    iget-object p0, p0, Lwur;->f:[Lwtx;

    .line 7
    .line 8
    and-int/2addr p1, v0

    .line 9
    aget-object p0, p0, p1

    .line 10
    .line 11
    return-object p0
.end method

.method public final clear()V
    .locals 13

    .line 1
    iget-object p0, p0, Lwur;->f:[Lwtx;

    .line 2
    .line 3
    array-length v0, p0

    .line 4
    const/4 v1, 0x0

    .line 5
    move v2, v1

    .line 6
    :goto_0
    if-ge v2, v0, :cond_8

    .line 7
    .line 8
    aget-object v3, p0, v2

    .line 9
    .line 10
    iget v4, v3, Lwtx;->b:I

    .line 11
    .line 12
    if-eqz v4, :cond_7

    .line 13
    .line 14
    invoke-virtual {v3}, Lwtx;->lock()V

    .line 15
    .line 16
    .line 17
    :try_start_0
    iget-object v4, v3, Lwtx;->a:Lwur;

    .line 18
    .line 19
    iget-object v5, v4, Lwur;->q:Lwsp;

    .line 20
    .line 21
    invoke-virtual {v5}, Lwsp;->a()J

    .line 22
    .line 23
    .line 24
    move-result-wide v5

    .line 25
    invoke-virtual {v3, v5, v6}, Lwtx;->l(J)V

    .line 26
    .line 27
    .line 28
    iget-object v5, v3, Lwtx;->f:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 29
    .line 30
    move v6, v1

    .line 31
    :goto_1
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->length()I

    .line 32
    .line 33
    .line 34
    move-result v7

    .line 35
    const/4 v8, 0x1

    .line 36
    if-ge v6, v7, :cond_3

    .line 37
    .line 38
    invoke-virtual {v5, v6}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v7

    .line 42
    check-cast v7, Lwus;

    .line 43
    .line 44
    :goto_2
    if-eqz v7, :cond_2

    .line 45
    .line 46
    invoke-interface {v7}, Lwus;->d()Lwug;

    .line 47
    .line 48
    .line 49
    move-result-object v9

    .line 50
    invoke-interface {v9}, Lwug;->d()Z

    .line 51
    .line 52
    .line 53
    move-result v9

    .line 54
    if-eqz v9, :cond_1

    .line 55
    .line 56
    invoke-interface {v7}, Lwus;->j()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v9

    .line 60
    invoke-interface {v7}, Lwus;->d()Lwug;

    .line 61
    .line 62
    .line 63
    move-result-object v10

    .line 64
    invoke-interface {v10}, Lwug;->get()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v10

    .line 68
    const/4 v11, 0x3

    .line 69
    if-eqz v9, :cond_0

    .line 70
    .line 71
    if-eqz v10, :cond_0

    .line 72
    .line 73
    move v11, v8

    .line 74
    :cond_0
    invoke-interface {v7}, Lwus;->a()I

    .line 75
    .line 76
    .line 77
    invoke-interface {v7}, Lwus;->d()Lwug;

    .line 78
    .line 79
    .line 80
    move-result-object v12

    .line 81
    invoke-interface {v12}, Lwug;->a()I

    .line 82
    .line 83
    .line 84
    move-result v12

    .line 85
    invoke-virtual {v3, v9, v10, v12, v11}, Lwtx;->q(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 86
    .line 87
    .line 88
    :cond_1
    invoke-interface {v7}, Lwus;->e()Lwus;

    .line 89
    .line 90
    .line 91
    move-result-object v7

    .line 92
    goto :goto_2

    .line 93
    :cond_2
    add-int/lit8 v6, v6, 0x1

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_3
    move v6, v1

    .line 97
    :goto_3
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->length()I

    .line 98
    .line 99
    .line 100
    move-result v7

    .line 101
    if-ge v6, v7, :cond_4

    .line 102
    .line 103
    const/4 v7, 0x0

    .line 104
    invoke-virtual {v5, v6, v7}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->set(ILjava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    add-int/lit8 v6, v6, 0x1

    .line 108
    .line 109
    goto :goto_3

    .line 110
    :cond_4
    invoke-virtual {v4}, Lwur;->n()Z

    .line 111
    .line 112
    .line 113
    move-result v5

    .line 114
    if-eqz v5, :cond_5

    .line 115
    .line 116
    :goto_4
    iget-object v5, v3, Lwtx;->h:Ljava/lang/ref/ReferenceQueue;

    .line 117
    .line 118
    invoke-virtual {v5}, Ljava/lang/ref/ReferenceQueue;->poll()Ljava/lang/ref/Reference;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    if-eqz v5, :cond_5

    .line 123
    .line 124
    goto :goto_4

    .line 125
    :cond_5
    invoke-virtual {v4}, Lwur;->o()Z

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    if-eqz v4, :cond_6

    .line 130
    .line 131
    :goto_5
    iget-object v4, v3, Lwtx;->i:Ljava/lang/ref/ReferenceQueue;

    .line 132
    .line 133
    invoke-virtual {v4}, Ljava/lang/ref/ReferenceQueue;->poll()Ljava/lang/ref/Reference;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    if-eqz v4, :cond_6

    .line 138
    .line 139
    goto :goto_5

    .line 140
    :cond_6
    iget-object v4, v3, Lwtx;->l:Ljava/util/Queue;

    .line 141
    .line 142
    invoke-interface {v4}, Ljava/util/Queue;->clear()V

    .line 143
    .line 144
    .line 145
    iget-object v4, v3, Lwtx;->m:Ljava/util/Queue;

    .line 146
    .line 147
    invoke-interface {v4}, Ljava/util/Queue;->clear()V

    .line 148
    .line 149
    .line 150
    iget-object v4, v3, Lwtx;->k:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 151
    .line 152
    invoke-virtual {v4, v1}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 153
    .line 154
    .line 155
    iget v4, v3, Lwtx;->d:I

    .line 156
    .line 157
    add-int/2addr v4, v8

    .line 158
    iput v4, v3, Lwtx;->d:I

    .line 159
    .line 160
    iput v1, v3, Lwtx;->b:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 161
    .line 162
    invoke-virtual {v3}, Lwtx;->unlock()V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v3}, Lwtx;->m()V

    .line 166
    .line 167
    .line 168
    goto :goto_6

    .line 169
    :catchall_0
    move-exception p0

    .line 170
    invoke-virtual {v3}, Lwtx;->unlock()V

    .line 171
    .line 172
    .line 173
    invoke-virtual {v3}, Lwtx;->m()V

    .line 174
    .line 175
    .line 176
    throw p0

    .line 177
    :cond_7
    :goto_6
    add-int/lit8 v2, v2, 0x1

    .line 178
    .line 179
    goto/16 :goto_0

    .line 180
    .line 181
    :cond_8
    return-void
.end method

.method public final synthetic compute(Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lj$/util/concurrent/ConcurrentMap$-CC;->$default$compute(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lj$/util/concurrent/ConcurrentMap$-CC;->$default$computeIfAbsent(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic computeIfPresent(Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2}, Lj$/util/concurrent/ConcurrentMap$-CC;->$default$computeIfPresent(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final containsKey(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    invoke-virtual {p0, p1}, Lwur;->a(Ljava/lang/Object;)I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    invoke-virtual {p0, v1}, Lwur;->b(I)Lwtx;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :try_start_0
    iget v2, p0, Lwtx;->b:I

    .line 13
    .line 14
    if-eqz v2, :cond_0

    .line 15
    .line 16
    iget-object v2, p0, Lwtx;->a:Lwur;

    .line 17
    .line 18
    iget-object v2, v2, Lwur;->q:Lwsp;

    .line 19
    .line 20
    invoke-virtual {v2}, Lwsp;->a()J

    .line 21
    .line 22
    .line 23
    move-result-wide v2

    .line 24
    invoke-virtual {p0, p1, v1, v2, v3}, Lwtx;->b(Ljava/lang/Object;IJ)Lwus;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    invoke-interface {p1}, Lwus;->d()Lwug;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-interface {p1}, Lwug;->get()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 38
    if-eqz p1, :cond_0

    .line 39
    .line 40
    const/4 v0, 0x1

    .line 41
    :cond_0
    invoke-virtual {p0}, Lwtx;->i()V

    .line 42
    .line 43
    .line 44
    :cond_1
    return v0

    .line 45
    :catchall_0
    move-exception p1

    .line 46
    invoke-virtual {p0}, Lwtx;->i()V

    .line 47
    .line 48
    .line 49
    throw p1
.end method

.method public final containsValue(Ljava/lang/Object;)Z
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    if-eqz v1, :cond_7

    .line 6
    .line 7
    iget-object v3, v0, Lwur;->q:Lwsp;

    .line 8
    .line 9
    iget-object v4, v0, Lwur;->f:[Lwtx;

    .line 10
    .line 11
    invoke-virtual {v3}, Lwsp;->a()J

    .line 12
    .line 13
    .line 14
    move-result-wide v5

    .line 15
    const-wide/16 v7, -0x1

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    :goto_0
    const/4 v9, 0x3

    .line 19
    if-ge v3, v9, :cond_7

    .line 20
    .line 21
    array-length v9, v4

    .line 22
    const-wide/16 v10, 0x0

    .line 23
    .line 24
    const/4 v12, 0x0

    .line 25
    :goto_1
    if-ge v12, v9, :cond_6

    .line 26
    .line 27
    aget-object v13, v4, v12

    .line 28
    .line 29
    iget v14, v13, Lwtx;->b:I

    .line 30
    .line 31
    iget-object v14, v13, Lwtx;->f:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 32
    .line 33
    const/4 v15, 0x0

    .line 34
    :goto_2
    invoke-virtual {v14}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->length()I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-ge v15, v2, :cond_5

    .line 39
    .line 40
    invoke-virtual {v14, v15}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    check-cast v2, Lwus;

    .line 45
    .line 46
    :goto_3
    if-eqz v2, :cond_4

    .line 47
    .line 48
    invoke-interface {v2}, Lwus;->j()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v16

    .line 52
    const/16 v17, 0x0

    .line 53
    .line 54
    if-nez v16, :cond_0

    .line 55
    .line 56
    invoke-virtual {v13}, Lwtx;->n()V

    .line 57
    .line 58
    .line 59
    goto :goto_4

    .line 60
    :cond_0
    invoke-interface {v2}, Lwus;->d()Lwug;

    .line 61
    .line 62
    .line 63
    move-result-object v16

    .line 64
    invoke-interface/range {v16 .. v16}, Lwug;->get()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v16

    .line 68
    if-nez v16, :cond_1

    .line 69
    .line 70
    invoke-virtual {v13}, Lwtx;->n()V

    .line 71
    .line 72
    .line 73
    :goto_4
    move/from16 v18, v3

    .line 74
    .line 75
    goto :goto_5

    .line 76
    :cond_1
    move/from16 v18, v3

    .line 77
    .line 78
    iget-object v3, v13, Lwtx;->a:Lwur;

    .line 79
    .line 80
    invoke-virtual {v3, v2, v5, v6}, Lwur;->k(Lwus;J)Z

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    if-eqz v3, :cond_2

    .line 85
    .line 86
    invoke-virtual {v13, v5, v6}, Lwtx;->o(J)V

    .line 87
    .line 88
    .line 89
    :goto_5
    move-object/from16 v3, v17

    .line 90
    .line 91
    goto :goto_6

    .line 92
    :cond_2
    move-object/from16 v3, v16

    .line 93
    .line 94
    :goto_6
    move-object/from16 v16, v2

    .line 95
    .line 96
    if-eqz v3, :cond_3

    .line 97
    .line 98
    iget-object v2, v0, Lwur;->i:Lwqq;

    .line 99
    .line 100
    invoke-virtual {v2, v1, v3}, Lwqq;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    if-eqz v2, :cond_3

    .line 105
    .line 106
    const/4 v2, 0x1

    .line 107
    goto :goto_7

    .line 108
    :cond_3
    invoke-interface/range {v16 .. v16}, Lwus;->e()Lwus;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    move/from16 v3, v18

    .line 113
    .line 114
    goto :goto_3

    .line 115
    :cond_4
    add-int/lit8 v15, v15, 0x1

    .line 116
    .line 117
    goto :goto_2

    .line 118
    :cond_5
    move/from16 v18, v3

    .line 119
    .line 120
    iget v2, v13, Lwtx;->d:I

    .line 121
    .line 122
    int-to-long v2, v2

    .line 123
    add-long/2addr v10, v2

    .line 124
    add-int/lit8 v12, v12, 0x1

    .line 125
    .line 126
    move/from16 v3, v18

    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_6
    move/from16 v18, v3

    .line 130
    .line 131
    cmp-long v2, v10, v7

    .line 132
    .line 133
    if-eqz v2, :cond_7

    .line 134
    .line 135
    add-int/lit8 v3, v18, 0x1

    .line 136
    .line 137
    move-wide v7, v10

    .line 138
    goto :goto_0

    .line 139
    :cond_7
    const/4 v2, 0x0

    .line 140
    :goto_7
    return v2
.end method

.method public final entrySet()Ljava/util/Set;
    .locals 1

    .line 1
    iget-object v0, p0, Lwur;->u:Ljava/util/Set;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lwtq;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lwtq;-><init>(Lwur;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lwur;->u:Ljava/util/Set;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method public final synthetic forEach(Ljava/util/function/BiConsumer;)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/concurrent/ConcurrentMap$-CC;->$default$forEach(Ljava/util/concurrent/ConcurrentMap;Ljava/util/function/BiConsumer;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method final g()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lwur;->v:Lwsz;

    .line 2
    .line 3
    sget-object v0, Lwsz;->a:Lwsz;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final get(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-virtual {p0, p1}, Lwur;->a(Ljava/lang/Object;)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-virtual {p0, v0}, Lwur;->b(I)Lwtx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-virtual {p0, p1, v0}, Lwtx;->c(Ljava/lang/Object;I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    :goto_0
    return-object p0
.end method

.method public final getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lwur;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    move-object p2, p0

    .line 8
    :cond_0
    return-object p2
.end method

.method final h()Z
    .locals 4

    .line 1
    iget-wide v0, p0, Lwur;->l:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long p0, v0, v2

    .line 6
    .line 7
    if-ltz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method final i()Z
    .locals 4

    .line 1
    iget-wide v0, p0, Lwur;->m:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long p0, v0, v2

    .line 6
    .line 7
    if-lez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final isEmpty()Z
    .locals 10

    .line 1
    iget-object p0, p0, Lwur;->f:[Lwtx;

    .line 2
    .line 3
    array-length v0, p0

    .line 4
    const/4 v1, 0x0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    move v4, v1

    .line 8
    move-wide v5, v2

    .line 9
    :goto_0
    if-ge v4, v0, :cond_0

    .line 10
    .line 11
    aget-object v7, p0, v4

    .line 12
    .line 13
    iget v8, v7, Lwtx;->b:I

    .line 14
    .line 15
    if-nez v8, :cond_3

    .line 16
    .line 17
    iget v7, v7, Lwtx;->d:I

    .line 18
    .line 19
    int-to-long v7, v7

    .line 20
    add-long/2addr v5, v7

    .line 21
    add-int/lit8 v4, v4, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    cmp-long v4, v5, v2

    .line 25
    .line 26
    const/4 v7, 0x1

    .line 27
    if-eqz v4, :cond_2

    .line 28
    .line 29
    move v4, v1

    .line 30
    :goto_1
    if-ge v4, v0, :cond_1

    .line 31
    .line 32
    aget-object v8, p0, v4

    .line 33
    .line 34
    iget v9, v8, Lwtx;->b:I

    .line 35
    .line 36
    if-nez v9, :cond_3

    .line 37
    .line 38
    iget v8, v8, Lwtx;->d:I

    .line 39
    .line 40
    int-to-long v8, v8

    .line 41
    sub-long/2addr v5, v8

    .line 42
    add-int/lit8 v4, v4, 0x1

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_1
    cmp-long p0, v5, v2

    .line 46
    .line 47
    if-nez p0, :cond_3

    .line 48
    .line 49
    :cond_2
    move v1, v7

    .line 50
    :cond_3
    return v1
.end method

.method final j()Z
    .locals 4

    .line 1
    iget-wide v0, p0, Lwur;->n:J

    .line 2
    .line 3
    const-wide/16 v2, 0x0

    .line 4
    .line 5
    cmp-long p0, v0, v2

    .line 6
    .line 7
    if-lez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method final k(Lwus;J)Z
    .locals 6

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lwur;->i()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Lwus;->b()J

    .line 12
    .line 13
    .line 14
    move-result-wide v2

    .line 15
    sub-long v2, p2, v2

    .line 16
    .line 17
    iget-wide v4, p0, Lwur;->m:J

    .line 18
    .line 19
    cmp-long v0, v2, v4

    .line 20
    .line 21
    if-gez v0, :cond_2

    .line 22
    .line 23
    :cond_0
    invoke-virtual {p0}, Lwur;->j()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    invoke-interface {p1}, Lwus;->c()J

    .line 30
    .line 31
    .line 32
    move-result-wide v2

    .line 33
    sub-long/2addr p2, v2

    .line 34
    iget-wide p0, p0, Lwur;->n:J

    .line 35
    .line 36
    cmp-long p0, p2, p0

    .line 37
    .line 38
    if-gez p0, :cond_2

    .line 39
    .line 40
    :cond_1
    const/4 v1, 0x0

    .line 41
    :cond_2
    return v1
.end method

.method public final keySet()Ljava/util/Set;
    .locals 1

    .line 1
    iget-object v0, p0, Lwur;->s:Ljava/util/Set;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lwtt;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lwtt;-><init>(Lwur;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lwur;->s:Ljava/util/Set;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method final l()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwur;->j()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x1

    .line 10
    :goto_0
    return p0
.end method

.method final m()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lwur;->i()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lwur;->h()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x1

    .line 16
    :goto_0
    return p0
.end method

.method public final synthetic merge(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p0, p1, p2, p3}, Lj$/util/concurrent/ConcurrentMap$-CC;->$default$merge(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method final n()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lwur;->j:Lwtz;

    .line 2
    .line 3
    sget-object v0, Lwtz;->a:Lwtz;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method final o()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lwur;->k:Lwtz;

    .line 2
    .line 3
    sget-object v0, Lwtz;->a:Lwtz;

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lwur;->a(Ljava/lang/Object;)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p0, v0}, Lwur;->b(I)Lwtx;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-virtual {p0, p1, v0, p2, v1}, Lwtx;->d(Ljava/lang/Object;ILjava/lang/Object;Z)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final putAll(Ljava/util/Map;)V
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Ljava/util/Map$Entry;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {p0, v1, v0}, Lwur;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    return-void
.end method

.method public final putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, p1}, Lwur;->a(Ljava/lang/Object;)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p0, v0}, Lwur;->b(I)Lwtx;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const/4 v1, 0x1

    .line 16
    invoke-virtual {p0, p1, v0, p2, v1}, Lwtx;->d(Ljava/lang/Object;ILjava/lang/Object;Z)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final remove(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 11

    const/4 v0, 0x0

    if-eqz p1, :cond_3

    .line 142
    invoke-virtual {p0, p1}, Lwur;->a(Ljava/lang/Object;)I

    move-result v1

    .line 143
    invoke-virtual {p0, v1}, Lwur;->b(I)Lwtx;

    move-result-object v2

    .line 144
    invoke-virtual {v2}, Lwtx;->lock()V

    :try_start_0
    iget-object p0, v2, Lwtx;->a:Lwur;

    .line 145
    iget-object v3, p0, Lwur;->q:Lwsp;

    invoke-virtual {v3}, Lwsp;->a()J

    move-result-wide v3

    .line 146
    invoke-virtual {v2, v3, v4}, Lwtx;->l(J)V

    iget-object v9, v2, Lwtx;->f:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 147
    invoke-virtual {v9}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->length()I

    move-result v3

    add-int/lit8 v3, v3, -0x1

    and-int v10, v1, v3

    .line 148
    invoke-virtual {v9, v10}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lwus;

    move-object v4, v3

    :goto_0
    if-eqz v4, :cond_2

    .line 149
    invoke-interface {v4}, Lwus;->j()Ljava/lang/Object;

    move-result-object v5

    .line 150
    invoke-interface {v4}, Lwus;->a()I

    move-result v6

    if-ne v6, v1, :cond_1

    if-eqz v5, :cond_1

    iget-object v6, p0, Lwur;->h:Lwqq;

    .line 151
    invoke-virtual {v6, p1, v5}, Lwqq;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v6

    if-eqz v6, :cond_1

    .line 152
    invoke-interface {v4}, Lwus;->d()Lwug;

    move-result-object v7

    .line 153
    invoke-interface {v7}, Lwug;->get()Ljava/lang/Object;

    move-result-object v6

    const/4 p0, 0x1

    if-eqz v6, :cond_0

    move v8, p0

    goto :goto_1

    .line 154
    :cond_0
    invoke-interface {v7}, Lwug;->d()Z

    move-result p1

    if-eqz p1, :cond_2

    const/4 p1, 0x3

    move v8, p1

    .line 155
    :goto_1
    iget p1, v2, Lwtx;->d:I

    add-int/2addr p1, p0

    iput p1, v2, Lwtx;->d:I

    .line 156
    invoke-virtual/range {v2 .. v8}, Lwtx;->r(Lwus;Lwus;Ljava/lang/Object;Ljava/lang/Object;Lwug;I)Lwus;

    move-result-object p0

    .line 157
    invoke-virtual {v9, v10, p0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->set(ILjava/lang/Object;)V

    iget p0, v2, Lwtx;->b:I

    add-int/lit8 p0, p0, -0x1

    iput p0, v2, Lwtx;->b:I

    move-object v0, v6

    goto :goto_2

    .line 158
    :cond_1
    invoke-interface {v4}, Lwus;->e()Lwus;

    move-result-object v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    .line 159
    :cond_2
    :goto_2
    invoke-virtual {v2}, Lwtx;->unlock()V

    .line 160
    invoke-virtual {v2}, Lwtx;->m()V

    :cond_3
    return-object v0

    :catchall_0
    move-exception v0

    move-object p0, v0

    .line 161
    invoke-virtual {v2}, Lwtx;->unlock()V

    .line 162
    invoke-virtual {v2}, Lwtx;->m()V

    .line 163
    throw p0
.end method

.method public final remove(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 11

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_3

    .line 3
    .line 4
    if-eqz p2, :cond_3

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lwur;->a(Ljava/lang/Object;)I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    invoke-virtual {p0, v1}, Lwur;->b(I)Lwtx;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v2}, Lwtx;->lock()V

    .line 15
    .line 16
    .line 17
    :try_start_0
    iget-object p0, v2, Lwtx;->a:Lwur;

    .line 18
    .line 19
    iget-object v3, p0, Lwur;->q:Lwsp;

    .line 20
    .line 21
    invoke-virtual {v3}, Lwsp;->a()J

    .line 22
    .line 23
    .line 24
    move-result-wide v3

    .line 25
    invoke-virtual {v2, v3, v4}, Lwtx;->l(J)V

    .line 26
    .line 27
    .line 28
    iget-object v9, v2, Lwtx;->f:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 29
    .line 30
    invoke-virtual {v9}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->length()I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    add-int/lit8 v3, v3, -0x1

    .line 35
    .line 36
    and-int v10, v1, v3

    .line 37
    .line 38
    invoke-virtual {v9, v10}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    check-cast v3, Lwus;

    .line 43
    .line 44
    move-object v4, v3

    .line 45
    :goto_0
    if-eqz v4, :cond_2

    .line 46
    .line 47
    invoke-interface {v4}, Lwus;->j()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    invoke-interface {v4}, Lwus;->a()I

    .line 52
    .line 53
    .line 54
    move-result v6

    .line 55
    if-ne v6, v1, :cond_1

    .line 56
    .line 57
    if-eqz v5, :cond_1

    .line 58
    .line 59
    iget-object v6, p0, Lwur;->h:Lwqq;

    .line 60
    .line 61
    invoke-virtual {v6, p1, v5}, Lwqq;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    if-eqz v6, :cond_1

    .line 66
    .line 67
    invoke-interface {v4}, Lwus;->d()Lwug;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    invoke-interface {v7}, Lwug;->get()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    iget-object p0, p0, Lwur;->i:Lwqq;

    .line 76
    .line 77
    invoke-virtual {p0, p2, p1}, Lwqq;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result p0

    .line 81
    const/4 p2, 0x1

    .line 82
    if-eqz p0, :cond_0

    .line 83
    .line 84
    move v8, p2

    .line 85
    goto :goto_1

    .line 86
    :cond_0
    if-nez p1, :cond_2

    .line 87
    .line 88
    invoke-interface {v7}, Lwug;->d()Z

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    if-eqz p0, :cond_2

    .line 93
    .line 94
    const/4 p0, 0x3

    .line 95
    const/4 p1, 0x0

    .line 96
    move v8, p0

    .line 97
    :goto_1
    move-object v6, p1

    .line 98
    iget p0, v2, Lwtx;->d:I

    .line 99
    .line 100
    add-int/2addr p0, p2

    .line 101
    iput p0, v2, Lwtx;->d:I

    .line 102
    .line 103
    invoke-virtual/range {v2 .. v8}, Lwtx;->r(Lwus;Lwus;Ljava/lang/Object;Ljava/lang/Object;Lwug;I)Lwus;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    invoke-virtual {v9, v10, p0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->set(ILjava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    iget p0, v2, Lwtx;->b:I

    .line 111
    .line 112
    add-int/lit8 p0, p0, -0x1

    .line 113
    .line 114
    iput p0, v2, Lwtx;->b:I

    .line 115
    .line 116
    if-ne v8, p2, :cond_2

    .line 117
    .line 118
    move v0, p2

    .line 119
    goto :goto_2

    .line 120
    :cond_1
    invoke-interface {v4}, Lwus;->e()Lwus;

    .line 121
    .line 122
    .line 123
    move-result-object v4
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 124
    goto :goto_0

    .line 125
    :cond_2
    :goto_2
    invoke-virtual {v2}, Lwtx;->unlock()V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v2}, Lwtx;->m()V

    .line 129
    .line 130
    .line 131
    goto :goto_3

    .line 132
    :catchall_0
    move-exception v0

    .line 133
    move-object p0, v0

    .line 134
    invoke-virtual {v2}, Lwtx;->unlock()V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v2}, Lwtx;->m()V

    .line 138
    .line 139
    .line 140
    throw p0

    .line 141
    :cond_3
    :goto_3
    return v0
.end method

.method public final replace(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 175
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 176
    invoke-static {p2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 177
    invoke-virtual {p0, p1}, Lwur;->a(Ljava/lang/Object;)I

    move-result v0

    .line 178
    invoke-virtual {p0, v0}, Lwur;->b(I)Lwtx;

    move-result-object v1

    .line 179
    invoke-virtual {v1}, Lwtx;->lock()V

    :try_start_0
    iget-object p0, v1, Lwtx;->a:Lwur;

    .line 180
    iget-object v2, p0, Lwur;->q:Lwsp;

    invoke-virtual {v2}, Lwsp;->a()J

    move-result-wide v2

    .line 181
    invoke-virtual {v1, v2, v3}, Lwtx;->l(J)V

    iget-object v8, v1, Lwtx;->f:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 182
    invoke-virtual {v8}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->length()I

    move-result v4

    add-int/lit8 v4, v4, -0x1

    and-int v9, v0, v4

    .line 183
    invoke-virtual {v8, v9}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Lwus;

    move-wide v5, v2

    move-object v3, v4

    :goto_0
    const/4 v10, 0x0

    if-eqz v3, :cond_2

    move-object v2, v4

    .line 184
    invoke-interface {v3}, Lwus;->j()Ljava/lang/Object;

    move-result-object v4

    .line 185
    invoke-interface {v3}, Lwus;->a()I

    move-result v7

    if-ne v7, v0, :cond_1

    if-eqz v4, :cond_1

    iget-object v7, p0, Lwur;->h:Lwqq;

    .line 186
    invoke-virtual {v7, p1, v4}, Lwqq;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v7

    if-eqz v7, :cond_1

    move-wide v11, v5

    .line 187
    invoke-interface {v3}, Lwus;->d()Lwug;

    move-result-object v6

    .line 188
    invoke-interface {v6}, Lwug;->get()Ljava/lang/Object;

    move-result-object p0

    if-nez p0, :cond_0

    .line 189
    invoke-interface {v6}, Lwug;->d()Z

    move-result p0

    if-eqz p0, :cond_2

    iget p0, v1, Lwtx;->d:I

    add-int/lit8 p0, p0, 0x1

    iput p0, v1, Lwtx;->d:I

    const/4 v5, 0x0

    const/4 v7, 0x3

    .line 190
    invoke-virtual/range {v1 .. v7}, Lwtx;->r(Lwus;Lwus;Ljava/lang/Object;Ljava/lang/Object;Lwug;I)Lwus;

    move-result-object p0

    .line 191
    invoke-virtual {v8, v9, p0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->set(ILjava/lang/Object;)V

    iget p0, v1, Lwtx;->b:I

    add-int/lit8 p0, p0, -0x1

    iput p0, v1, Lwtx;->b:I

    goto :goto_1

    .line 192
    :cond_0
    iget v0, v1, Lwtx;->d:I

    add-int/lit8 v0, v0, 0x1

    iput v0, v1, Lwtx;->d:I

    .line 193
    invoke-interface {v6}, Lwug;->a()I

    move-result v0

    const/4 v2, 0x2

    .line 194
    invoke-virtual {v1, p1, p0, v0, v2}, Lwtx;->q(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 195
    invoke-virtual {v1, v3, p2, v11, v12}, Lwtx;->s(Lwus;Ljava/lang/Object;J)V

    .line 196
    invoke-virtual {v1, v3}, Lwtx;->g(Lwus;)V

    move-object v10, p0

    goto :goto_1

    :cond_1
    move-wide v11, v5

    .line 197
    invoke-interface {v3}, Lwus;->e()Lwus;

    move-result-object v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    move-object v4, v2

    move-wide v5, v11

    goto :goto_0

    .line 198
    :cond_2
    :goto_1
    invoke-virtual {v1}, Lwtx;->unlock()V

    .line 199
    invoke-virtual {v1}, Lwtx;->m()V

    return-object v10

    :catchall_0
    move-exception v0

    move-object p0, v0

    .line 200
    invoke-virtual {v1}, Lwtx;->unlock()V

    .line 201
    invoke-virtual {v1}, Lwtx;->m()V

    .line 202
    throw p0
.end method

.method public final replace(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 15

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    invoke-static {v0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    invoke-static/range {p3 .. p3}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    if-eqz v1, :cond_4

    .line 13
    .line 14
    invoke-virtual/range {p0 .. p1}, Lwur;->a(Ljava/lang/Object;)I

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    invoke-virtual {p0, v3}, Lwur;->b(I)Lwtx;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    invoke-virtual {v4}, Lwtx;->lock()V

    .line 23
    .line 24
    .line 25
    :try_start_0
    iget-object p0, v4, Lwtx;->a:Lwur;

    .line 26
    .line 27
    iget-object v5, p0, Lwur;->q:Lwsp;

    .line 28
    .line 29
    invoke-virtual {v5}, Lwsp;->a()J

    .line 30
    .line 31
    .line 32
    move-result-wide v5

    .line 33
    invoke-virtual {v4, v5, v6}, Lwtx;->l(J)V

    .line 34
    .line 35
    .line 36
    iget-object v11, v4, Lwtx;->f:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 37
    .line 38
    invoke-virtual {v11}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->length()I

    .line 39
    .line 40
    .line 41
    move-result v7

    .line 42
    add-int/lit8 v7, v7, -0x1

    .line 43
    .line 44
    and-int v12, v3, v7

    .line 45
    .line 46
    invoke-virtual {v11, v12}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v7

    .line 50
    check-cast v7, Lwus;

    .line 51
    .line 52
    move-wide v8, v5

    .line 53
    move-object v6, v7

    .line 54
    :goto_0
    if-eqz v6, :cond_3

    .line 55
    .line 56
    move-object v5, v7

    .line 57
    invoke-interface {v6}, Lwus;->j()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    invoke-interface {v6}, Lwus;->a()I

    .line 62
    .line 63
    .line 64
    move-result v10

    .line 65
    if-ne v10, v3, :cond_2

    .line 66
    .line 67
    if-eqz v7, :cond_2

    .line 68
    .line 69
    iget-object v10, p0, Lwur;->h:Lwqq;

    .line 70
    .line 71
    invoke-virtual {v10, v0, v7}, Lwqq;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v10

    .line 75
    if-eqz v10, :cond_2

    .line 76
    .line 77
    move-wide v13, v8

    .line 78
    invoke-interface {v6}, Lwus;->d()Lwug;

    .line 79
    .line 80
    .line 81
    move-result-object v9

    .line 82
    invoke-interface {v9}, Lwug;->get()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    const/4 v8, 0x1

    .line 87
    if-nez v3, :cond_0

    .line 88
    .line 89
    invoke-interface {v9}, Lwug;->d()Z

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    if-eqz p0, :cond_3

    .line 94
    .line 95
    iget p0, v4, Lwtx;->d:I

    .line 96
    .line 97
    add-int/2addr p0, v8

    .line 98
    iput p0, v4, Lwtx;->d:I

    .line 99
    .line 100
    const/4 v8, 0x0

    .line 101
    const/4 v10, 0x3

    .line 102
    invoke-virtual/range {v4 .. v10}, Lwtx;->r(Lwus;Lwus;Ljava/lang/Object;Ljava/lang/Object;Lwug;I)Lwus;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-virtual {v11, v12, p0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->set(ILjava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    iget p0, v4, Lwtx;->b:I

    .line 110
    .line 111
    add-int/lit8 p0, p0, -0x1

    .line 112
    .line 113
    iput p0, v4, Lwtx;->b:I

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_0
    iget-object p0, p0, Lwur;->i:Lwqq;

    .line 117
    .line 118
    invoke-virtual {p0, v1, v3}, Lwqq;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result p0

    .line 122
    if-eqz p0, :cond_1

    .line 123
    .line 124
    iget p0, v4, Lwtx;->d:I

    .line 125
    .line 126
    add-int/2addr p0, v8

    .line 127
    iput p0, v4, Lwtx;->d:I

    .line 128
    .line 129
    invoke-interface {v9}, Lwug;->a()I

    .line 130
    .line 131
    .line 132
    move-result p0

    .line 133
    const/4 v1, 0x2

    .line 134
    invoke-virtual {v4, v0, v3, p0, v1}, Lwtx;->q(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 135
    .line 136
    .line 137
    move-object/from16 v5, p3

    .line 138
    .line 139
    invoke-virtual {v4, v6, v5, v13, v14}, Lwtx;->s(Lwus;Ljava/lang/Object;J)V

    .line 140
    .line 141
    .line 142
    invoke-virtual {v4, v6}, Lwtx;->g(Lwus;)V

    .line 143
    .line 144
    .line 145
    move v2, v8

    .line 146
    goto :goto_1

    .line 147
    :cond_1
    invoke-virtual {v4, v6, v13, v14}, Lwtx;->j(Lwus;J)V

    .line 148
    .line 149
    .line 150
    goto :goto_1

    .line 151
    :cond_2
    move-object v7, v5

    .line 152
    move-wide v13, v8

    .line 153
    invoke-interface {v6}, Lwus;->e()Lwus;

    .line 154
    .line 155
    .line 156
    move-result-object v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 157
    move-wide v8, v13

    .line 158
    goto :goto_0

    .line 159
    :cond_3
    :goto_1
    invoke-virtual {v4}, Lwtx;->unlock()V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v4}, Lwtx;->m()V

    .line 163
    .line 164
    .line 165
    :cond_4
    return v2

    .line 166
    :catchall_0
    move-exception v0

    .line 167
    move-object p0, v0

    .line 168
    invoke-virtual {v4}, Lwtx;->unlock()V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v4}, Lwtx;->m()V

    .line 172
    .line 173
    .line 174
    throw p0
.end method

.method public final synthetic replaceAll(Ljava/util/function/BiFunction;)V
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/concurrent/ConcurrentMap$-CC;->$default$replaceAll(Ljava/util/concurrent/ConcurrentMap;Ljava/util/function/BiFunction;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final size()I
    .locals 7

    .line 1
    iget-object p0, p0, Lwur;->f:[Lwtx;

    .line 2
    .line 3
    array-length v0, p0

    .line 4
    const/4 v1, 0x0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    move v4, v1

    .line 8
    :goto_0
    if-ge v4, v0, :cond_0

    .line 9
    .line 10
    aget-object v5, p0, v4

    .line 11
    .line 12
    iget v5, v5, Lwtx;->b:I

    .line 13
    .line 14
    invoke-static {v1, v5}, Ljava/lang/Math;->max(II)I

    .line 15
    .line 16
    .line 17
    move-result v5

    .line 18
    int-to-long v5, v5

    .line 19
    add-long/2addr v2, v5

    .line 20
    add-int/lit8 v4, v4, 0x1

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    invoke-static {v2, v3}, Lxku;->aE(J)I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    return p0
.end method

.method public final values()Ljava/util/Collection;
    .locals 1

    .line 1
    iget-object v0, p0, Lwur;->t:Ljava/util/Collection;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lwuh;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lwuh;-><init>(Lwur;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lwur;->t:Ljava/util/Collection;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method
