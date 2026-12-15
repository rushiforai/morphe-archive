.class public Lhly;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# instance fields
.field public final a:Lqzm;

.field public final b:Ljava/util/List;

.field public final c:Ljava/util/List;

.field public final d:Ljava/util/List;

.field public final e:Ljava/util/List;

.field public f:Lozm;

.field public g:Lozm;

.field public h:Lskw;

.field public i:Z

.field public j:Z

.field public k:Z

.field public l:I

.field public m:I

.field public n:J

.field public o:J

.field public p:Z

.field public q:I

.field public r:Laawz;

.field private final s:Lqhs;

.field private final t:Lqia;

.field private final u:Landroid/content/Context;

.field private v:Lqhy;

.field private w:Laawz;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lqhs;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    new-instance v1, Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object v1, p0, Lhly;->b:Ljava/util/List;

    .line 14
    .line 15
    new-instance v1, Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v1, p0, Lhly;->c:Ljava/util/List;

    .line 21
    .line 22
    new-instance v1, Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object v1, p0, Lhly;->d:Ljava/util/List;

    .line 28
    .line 29
    new-instance v1, Ljava/util/ArrayList;

    .line 30
    .line 31
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lhly;->e:Ljava/util/List;

    .line 35
    .line 36
    const/4 v1, 0x0

    .line 37
    iput-boolean v1, p0, Lhly;->i:Z

    .line 38
    .line 39
    iput-boolean v1, p0, Lhly;->j:Z

    .line 40
    .line 41
    iput-boolean v1, p0, Lhly;->k:Z

    .line 42
    .line 43
    iput v1, p0, Lhly;->l:I

    .line 44
    .line 45
    iput v1, p0, Lhly;->m:I

    .line 46
    .line 47
    const-wide/16 v2, 0x0

    .line 48
    .line 49
    iput-wide v2, p0, Lhly;->n:J

    .line 50
    .line 51
    iput-wide v2, p0, Lhly;->o:J

    .line 52
    .line 53
    const/4 v2, 0x1

    .line 54
    iput v2, p0, Lhly;->q:I

    .line 55
    .line 56
    iput-boolean v1, p0, Lhly;->p:Z

    .line 57
    .line 58
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    iput-object p1, p0, Lhly;->u:Landroid/content/Context;

    .line 63
    .line 64
    iput-object p2, p0, Lhly;->s:Lqhs;

    .line 65
    .line 66
    new-instance p1, Lhlz;

    .line 67
    .line 68
    invoke-direct {p1, p0}, Lhlz;-><init>(Lhly;)V

    .line 69
    .line 70
    .line 71
    iput-object p1, p0, Lhly;->t:Lqia;

    .line 72
    .line 73
    iput-object v0, p0, Lhly;->a:Lqzm;

    .line 74
    .line 75
    invoke-static {}, Laakf;->l()Lpho;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-static {p1}, Lhly;->c(Lpho;)Lskw;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    iput-object p1, p0, Lhly;->h:Lskw;

    .line 84
    .line 85
    return-void
.end method

.method public static c(Lpho;)Lskw;
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0}, Lpho;->i()Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method public static d(Lozm;IZ)Lxpk;
    .locals 14

    .line 1
    sget-object v0, Lxpk;->a:Lxpk;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lozm;->e:Lozl;

    .line 8
    .line 9
    invoke-virtual {v1}, Lozl;->ordinal()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    const/4 v3, 0x5

    .line 14
    const/4 v4, 0x4

    .line 15
    const/4 v5, 0x3

    .line 16
    const/4 v6, 0x2

    .line 17
    const/4 v7, 0x1

    .line 18
    if-eq v2, v7, :cond_a

    .line 19
    .line 20
    const/4 v8, 0x7

    .line 21
    if-eq v2, v8, :cond_9

    .line 22
    .line 23
    if-eq v2, v5, :cond_8

    .line 24
    .line 25
    if-eq v2, v4, :cond_7

    .line 26
    .line 27
    if-eq v2, v3, :cond_6

    .line 28
    .line 29
    iget-object v2, p0, Lozm;->a:Ljava/lang/CharSequence;

    .line 30
    .line 31
    sget-object v8, Lslv;->a:Lxaf;

    .line 32
    .line 33
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 34
    .line 35
    .line 36
    move-result v8

    .line 37
    if-nez v8, :cond_3

    .line 38
    .line 39
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 40
    .line 41
    .line 42
    move-result v8

    .line 43
    if-lt v8, v6, :cond_3

    .line 44
    .line 45
    const/4 v8, 0x0

    .line 46
    move v9, v8

    .line 47
    move v10, v9

    .line 48
    move v11, v10

    .line 49
    :goto_0
    invoke-interface {v2}, Ljava/lang/CharSequence;->length()I

    .line 50
    .line 51
    .line 52
    move-result v12

    .line 53
    if-ge v9, v12, :cond_3

    .line 54
    .line 55
    invoke-interface {v2, v9}, Ljava/lang/CharSequence;->charAt(I)C

    .line 56
    .line 57
    .line 58
    move-result v12

    .line 59
    invoke-static {v12}, Ljava/lang/Character;->isLetter(C)Z

    .line 60
    .line 61
    .line 62
    move-result v13

    .line 63
    if-eqz v13, :cond_0

    .line 64
    .line 65
    if-nez v10, :cond_1

    .line 66
    .line 67
    move v11, v7

    .line 68
    move v10, v8

    .line 69
    goto :goto_1

    .line 70
    :cond_0
    invoke-static {v12}, Ljava/lang/Character;->isDigit(C)Z

    .line 71
    .line 72
    .line 73
    move-result v12

    .line 74
    if-eqz v12, :cond_2

    .line 75
    .line 76
    if-nez v11, :cond_1

    .line 77
    .line 78
    move v10, v7

    .line 79
    move v11, v8

    .line 80
    goto :goto_1

    .line 81
    :cond_1
    sget-object v2, Lzdq;->f:Lzdq;

    .line 82
    .line 83
    goto :goto_2

    .line 84
    :cond_2
    :goto_1
    add-int/lit8 v9, v9, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_3
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 88
    .line 89
    .line 90
    move-result v8

    .line 91
    if-nez v8, :cond_4

    .line 92
    .line 93
    sget-object v8, Lslv;->b:Ljava/util/regex/Pattern;

    .line 94
    .line 95
    invoke-virtual {v8, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 96
    .line 97
    .line 98
    move-result-object v8

    .line 99
    invoke-virtual {v8}, Ljava/util/regex/Matcher;->matches()Z

    .line 100
    .line 101
    .line 102
    move-result v8

    .line 103
    if-eqz v8, :cond_4

    .line 104
    .line 105
    sget-object v2, Lzdq;->g:Lzdq;

    .line 106
    .line 107
    goto :goto_2

    .line 108
    :cond_4
    invoke-static {v2}, Lslv;->j(Ljava/lang/CharSequence;)Z

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    if-eqz v2, :cond_5

    .line 113
    .line 114
    sget-object v2, Lzdq;->c:Lzdq;

    .line 115
    .line 116
    goto :goto_2

    .line 117
    :cond_5
    sget-object v2, Lzdq;->a:Lzdq;

    .line 118
    .line 119
    goto :goto_2

    .line 120
    :cond_6
    sget-object v2, Lzdq;->i:Lzdq;

    .line 121
    .line 122
    goto :goto_2

    .line 123
    :cond_7
    sget-object v2, Lzdq;->k:Lzdq;

    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_8
    sget-object v2, Lzdq;->h:Lzdq;

    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_9
    sget-object v2, Lzdq;->d:Lzdq;

    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_a
    sget-object v2, Lzdq;->b:Lzdq;

    .line 133
    .line 134
    :goto_2
    invoke-virtual {v0}, Laawz;->O()V

    .line 135
    .line 136
    .line 137
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 138
    .line 139
    check-cast v8, Lxpk;

    .line 140
    .line 141
    iget v9, v8, Lxpk;->b:I

    .line 142
    .line 143
    or-int/lit8 v9, v9, 0x8

    .line 144
    .line 145
    iput v9, v8, Lxpk;->b:I

    .line 146
    .line 147
    iget v2, v2, Lzdq;->J:I

    .line 148
    .line 149
    iput v2, v8, Lxpk;->g:I

    .line 150
    .line 151
    sget-object v2, Lozl;->c:Lozl;

    .line 152
    .line 153
    if-ne v1, v2, :cond_b

    .line 154
    .line 155
    iget v2, p0, Lozm;->r:I

    .line 156
    .line 157
    invoke-virtual {v0}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast v8, Lxpk;

    .line 163
    .line 164
    iget v9, v8, Lxpk;->b:I

    .line 165
    .line 166
    const/high16 v10, 0x10000

    .line 167
    .line 168
    or-int/2addr v9, v10

    .line 169
    iput v9, v8, Lxpk;->b:I

    .line 170
    .line 171
    iput v2, v8, Lxpk;->q:I

    .line 172
    .line 173
    iget v2, p0, Lozm;->s:I

    .line 174
    .line 175
    invoke-virtual {v0}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 179
    .line 180
    check-cast v8, Lxpk;

    .line 181
    .line 182
    iget v9, v8, Lxpk;->b:I

    .line 183
    .line 184
    const/high16 v10, 0x20000

    .line 185
    .line 186
    or-int/2addr v9, v10

    .line 187
    iput v9, v8, Lxpk;->b:I

    .line 188
    .line 189
    iput v2, v8, Lxpk;->r:I

    .line 190
    .line 191
    :cond_b
    sget-object v2, Lozl;->e:Lozl;

    .line 192
    .line 193
    if-ne v1, v2, :cond_c

    .line 194
    .line 195
    iget-object v1, p0, Lozm;->b:Ljava/lang/CharSequence;

    .line 196
    .line 197
    goto :goto_3

    .line 198
    :cond_c
    iget-object v1, p0, Lozm;->a:Ljava/lang/CharSequence;

    .line 199
    .line 200
    :goto_3
    if-eqz v1, :cond_d

    .line 201
    .line 202
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 203
    .line 204
    .line 205
    move-result v2

    .line 206
    invoke-virtual {v0}, Laawz;->O()V

    .line 207
    .line 208
    .line 209
    iget-object v8, v0, Laawz;->b:Laaxe;

    .line 210
    .line 211
    check-cast v8, Lxpk;

    .line 212
    .line 213
    iget v9, v8, Lxpk;->b:I

    .line 214
    .line 215
    or-int/lit8 v9, v9, 0x40

    .line 216
    .line 217
    iput v9, v8, Lxpk;->b:I

    .line 218
    .line 219
    iput v2, v8, Lxpk;->i:I

    .line 220
    .line 221
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 226
    .line 227
    check-cast v2, Lxpk;

    .line 228
    .line 229
    iget v2, v2, Lxpk;->g:I

    .line 230
    .line 231
    if-nez v2, :cond_d

    .line 232
    .line 233
    const-string v2, " "

    .line 234
    .line 235
    invoke-virtual {v1, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 236
    .line 237
    .line 238
    move-result v8

    .line 239
    if-eqz v8, :cond_d

    .line 240
    .line 241
    invoke-virtual {v1, v2}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object v1

    .line 245
    array-length v1, v1

    .line 246
    invoke-virtual {v0}, Laawz;->O()V

    .line 247
    .line 248
    .line 249
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 250
    .line 251
    check-cast v2, Lxpk;

    .line 252
    .line 253
    iget v8, v2, Lxpk;->b:I

    .line 254
    .line 255
    or-int/lit8 v8, v8, 0x20

    .line 256
    .line 257
    iput v8, v2, Lxpk;->b:I

    .line 258
    .line 259
    iput v1, v2, Lxpk;->h:I

    .line 260
    .line 261
    :cond_d
    invoke-virtual {v0}, Laawz;->O()V

    .line 262
    .line 263
    .line 264
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 265
    .line 266
    check-cast v1, Lxpk;

    .line 267
    .line 268
    iget v2, v1, Lxpk;->b:I

    .line 269
    .line 270
    or-int/lit16 v2, v2, 0x1000

    .line 271
    .line 272
    iput v2, v1, Lxpk;->b:I

    .line 273
    .line 274
    move/from16 v2, p2

    .line 275
    .line 276
    iput-boolean v2, v1, Lxpk;->m:Z

    .line 277
    .line 278
    invoke-virtual {v0}, Laawz;->O()V

    .line 279
    .line 280
    .line 281
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 282
    .line 283
    check-cast v1, Lxpk;

    .line 284
    .line 285
    iget v2, v1, Lxpk;->b:I

    .line 286
    .line 287
    or-int/lit16 v2, v2, 0x80

    .line 288
    .line 289
    iput v2, v1, Lxpk;->b:I

    .line 290
    .line 291
    iput p1, v1, Lxpk;->j:I

    .line 292
    .line 293
    iget v1, p0, Lozm;->p:I

    .line 294
    .line 295
    if-lez v1, :cond_e

    .line 296
    .line 297
    invoke-virtual {v0}, Laawz;->O()V

    .line 298
    .line 299
    .line 300
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 301
    .line 302
    check-cast v2, Lxpk;

    .line 303
    .line 304
    iget v8, v2, Lxpk;->b:I

    .line 305
    .line 306
    or-int/lit16 v8, v8, 0x4000

    .line 307
    .line 308
    iput v8, v2, Lxpk;->b:I

    .line 309
    .line 310
    iput v1, v2, Lxpk;->n:I

    .line 311
    .line 312
    :cond_e
    iget v1, p0, Lozm;->t:I

    .line 313
    .line 314
    if-lez v1, :cond_f

    .line 315
    .line 316
    invoke-virtual {v0}, Laawz;->O()V

    .line 317
    .line 318
    .line 319
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 320
    .line 321
    check-cast v2, Lxpk;

    .line 322
    .line 323
    iget v8, v2, Lxpk;->b:I

    .line 324
    .line 325
    const v9, 0x8000

    .line 326
    .line 327
    .line 328
    or-int/2addr v8, v9

    .line 329
    iput v8, v2, Lxpk;->b:I

    .line 330
    .line 331
    iput v1, v2, Lxpk;->o:I

    .line 332
    .line 333
    :cond_f
    iget-object v1, p0, Lozm;->u:Lozk;

    .line 334
    .line 335
    if-eqz v1, :cond_14

    .line 336
    .line 337
    iget v2, v1, Lozk;->b:I

    .line 338
    .line 339
    if-lez v2, :cond_10

    .line 340
    .line 341
    sget-object v8, Lxvt;->a:Lxvt;

    .line 342
    .line 343
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 344
    .line 345
    .line 346
    move-result-object v8

    .line 347
    invoke-virtual {v8}, Laawz;->O()V

    .line 348
    .line 349
    .line 350
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 351
    .line 352
    check-cast v9, Lxvt;

    .line 353
    .line 354
    iput v6, v9, Lxvt;->c:I

    .line 355
    .line 356
    iget v10, v9, Lxvt;->b:I

    .line 357
    .line 358
    or-int/2addr v10, v7

    .line 359
    iput v10, v9, Lxvt;->b:I

    .line 360
    .line 361
    invoke-virtual {v8}, Laawz;->O()V

    .line 362
    .line 363
    .line 364
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 365
    .line 366
    check-cast v9, Lxvt;

    .line 367
    .line 368
    iget v10, v9, Lxvt;->b:I

    .line 369
    .line 370
    or-int/2addr v10, v6

    .line 371
    iput v10, v9, Lxvt;->b:I

    .line 372
    .line 373
    iput v2, v9, Lxvt;->d:I

    .line 374
    .line 375
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 376
    .line 377
    .line 378
    move-result-object v2

    .line 379
    check-cast v2, Lxvt;

    .line 380
    .line 381
    invoke-virtual {v0, v2}, Laawz;->bk(Lxvt;)V

    .line 382
    .line 383
    .line 384
    :cond_10
    iget v2, v1, Lozk;->a:I

    .line 385
    .line 386
    if-lez v2, :cond_11

    .line 387
    .line 388
    sget-object v8, Lxvt;->a:Lxvt;

    .line 389
    .line 390
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 391
    .line 392
    .line 393
    move-result-object v8

    .line 394
    invoke-virtual {v8}, Laawz;->O()V

    .line 395
    .line 396
    .line 397
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 398
    .line 399
    check-cast v9, Lxvt;

    .line 400
    .line 401
    iput v7, v9, Lxvt;->c:I

    .line 402
    .line 403
    iget v10, v9, Lxvt;->b:I

    .line 404
    .line 405
    or-int/2addr v10, v7

    .line 406
    iput v10, v9, Lxvt;->b:I

    .line 407
    .line 408
    invoke-virtual {v8}, Laawz;->O()V

    .line 409
    .line 410
    .line 411
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 412
    .line 413
    check-cast v9, Lxvt;

    .line 414
    .line 415
    iget v10, v9, Lxvt;->b:I

    .line 416
    .line 417
    or-int/2addr v10, v6

    .line 418
    iput v10, v9, Lxvt;->b:I

    .line 419
    .line 420
    iput v2, v9, Lxvt;->d:I

    .line 421
    .line 422
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 423
    .line 424
    .line 425
    move-result-object v2

    .line 426
    check-cast v2, Lxvt;

    .line 427
    .line 428
    invoke-virtual {v0, v2}, Laawz;->bk(Lxvt;)V

    .line 429
    .line 430
    .line 431
    :cond_11
    iget v2, v1, Lozk;->c:I

    .line 432
    .line 433
    if-lez v2, :cond_12

    .line 434
    .line 435
    sget-object v8, Lxvt;->a:Lxvt;

    .line 436
    .line 437
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 438
    .line 439
    .line 440
    move-result-object v8

    .line 441
    invoke-virtual {v8}, Laawz;->O()V

    .line 442
    .line 443
    .line 444
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 445
    .line 446
    check-cast v9, Lxvt;

    .line 447
    .line 448
    iput v5, v9, Lxvt;->c:I

    .line 449
    .line 450
    iget v5, v9, Lxvt;->b:I

    .line 451
    .line 452
    or-int/2addr v5, v7

    .line 453
    iput v5, v9, Lxvt;->b:I

    .line 454
    .line 455
    invoke-virtual {v8}, Laawz;->O()V

    .line 456
    .line 457
    .line 458
    iget-object v5, v8, Laawz;->b:Laaxe;

    .line 459
    .line 460
    check-cast v5, Lxvt;

    .line 461
    .line 462
    iget v9, v5, Lxvt;->b:I

    .line 463
    .line 464
    or-int/2addr v9, v6

    .line 465
    iput v9, v5, Lxvt;->b:I

    .line 466
    .line 467
    iput v2, v5, Lxvt;->d:I

    .line 468
    .line 469
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 470
    .line 471
    .line 472
    move-result-object v2

    .line 473
    check-cast v2, Lxvt;

    .line 474
    .line 475
    invoke-virtual {v0, v2}, Laawz;->bk(Lxvt;)V

    .line 476
    .line 477
    .line 478
    :cond_12
    iget v2, v1, Lozk;->d:I

    .line 479
    .line 480
    if-lez v2, :cond_13

    .line 481
    .line 482
    sget-object v5, Lxvt;->a:Lxvt;

    .line 483
    .line 484
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 485
    .line 486
    .line 487
    move-result-object v5

    .line 488
    invoke-virtual {v5}, Laawz;->O()V

    .line 489
    .line 490
    .line 491
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 492
    .line 493
    check-cast v8, Lxvt;

    .line 494
    .line 495
    iput v4, v8, Lxvt;->c:I

    .line 496
    .line 497
    iget v4, v8, Lxvt;->b:I

    .line 498
    .line 499
    or-int/2addr v4, v7

    .line 500
    iput v4, v8, Lxvt;->b:I

    .line 501
    .line 502
    invoke-virtual {v5}, Laawz;->O()V

    .line 503
    .line 504
    .line 505
    iget-object v4, v5, Laawz;->b:Laaxe;

    .line 506
    .line 507
    check-cast v4, Lxvt;

    .line 508
    .line 509
    iget v8, v4, Lxvt;->b:I

    .line 510
    .line 511
    or-int/2addr v8, v6

    .line 512
    iput v8, v4, Lxvt;->b:I

    .line 513
    .line 514
    iput v2, v4, Lxvt;->d:I

    .line 515
    .line 516
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 517
    .line 518
    .line 519
    move-result-object v2

    .line 520
    check-cast v2, Lxvt;

    .line 521
    .line 522
    invoke-virtual {v0, v2}, Laawz;->bk(Lxvt;)V

    .line 523
    .line 524
    .line 525
    :cond_13
    iget v1, v1, Lozk;->e:I

    .line 526
    .line 527
    if-lez v1, :cond_14

    .line 528
    .line 529
    sget-object v2, Lxvt;->a:Lxvt;

    .line 530
    .line 531
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 532
    .line 533
    .line 534
    move-result-object v2

    .line 535
    invoke-virtual {v2}, Laawz;->O()V

    .line 536
    .line 537
    .line 538
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 539
    .line 540
    check-cast v4, Lxvt;

    .line 541
    .line 542
    iput v3, v4, Lxvt;->c:I

    .line 543
    .line 544
    iget v3, v4, Lxvt;->b:I

    .line 545
    .line 546
    or-int/2addr v3, v7

    .line 547
    iput v3, v4, Lxvt;->b:I

    .line 548
    .line 549
    invoke-virtual {v2}, Laawz;->O()V

    .line 550
    .line 551
    .line 552
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 553
    .line 554
    check-cast v3, Lxvt;

    .line 555
    .line 556
    iget v4, v3, Lxvt;->b:I

    .line 557
    .line 558
    or-int/2addr v4, v6

    .line 559
    iput v4, v3, Lxvt;->b:I

    .line 560
    .line 561
    iput v1, v3, Lxvt;->d:I

    .line 562
    .line 563
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 564
    .line 565
    .line 566
    move-result-object v1

    .line 567
    check-cast v1, Lxvt;

    .line 568
    .line 569
    invoke-virtual {v0, v1}, Laawz;->bk(Lxvt;)V

    .line 570
    .line 571
    .line 572
    :cond_14
    iget p0, p0, Lozm;->q:I

    .line 573
    .line 574
    invoke-virtual {v0}, Laawz;->O()V

    .line 575
    .line 576
    .line 577
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 578
    .line 579
    check-cast v1, Lxpk;

    .line 580
    .line 581
    iget v2, v1, Lxpk;->b:I

    .line 582
    .line 583
    or-int/2addr v2, v7

    .line 584
    iput v2, v1, Lxpk;->b:I

    .line 585
    .line 586
    iput p0, v1, Lxpk;->c:I

    .line 587
    .line 588
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 589
    .line 590
    .line 591
    move-result-object p0

    .line 592
    check-cast p0, Lxpk;

    .line 593
    .line 594
    return-object p0
.end method

.method public static e(Lhkr;Ljava/lang/String;)Lxrd;
    .locals 6

    .line 1
    sget-object v0, Lxrd;->a:Lxrd;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget v1, p0, Lhkr;->c:I

    .line 8
    .line 9
    add-int/lit8 v1, v1, -0x1

    .line 10
    .line 11
    const/4 v2, 0x4

    .line 12
    const/4 v3, 0x2

    .line 13
    const/4 v4, 0x1

    .line 14
    if-eqz v1, :cond_1

    .line 15
    .line 16
    if-eq v1, v4, :cond_0

    .line 17
    .line 18
    move v1, v2

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 v1, 0x3

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    move v1, v3

    .line 23
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v5, v0, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v5, Lxrd;

    .line 29
    .line 30
    add-int/lit8 v1, v1, -0x1

    .line 31
    .line 32
    iput v1, v5, Lxrd;->c:I

    .line 33
    .line 34
    iget v1, v5, Lxrd;->b:I

    .line 35
    .line 36
    or-int/2addr v1, v4

    .line 37
    iput v1, v5, Lxrd;->b:I

    .line 38
    .line 39
    invoke-virtual {v0}, Laawz;->O()V

    .line 40
    .line 41
    .line 42
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 43
    .line 44
    check-cast v1, Lxrd;

    .line 45
    .line 46
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    iget v4, v1, Lxrd;->b:I

    .line 50
    .line 51
    or-int/2addr v4, v3

    .line 52
    iput v4, v1, Lxrd;->b:I

    .line 53
    .line 54
    iput-object p1, v1, Lxrd;->d:Ljava/lang/String;

    .line 55
    .line 56
    iget p0, p0, Lhkr;->b:I

    .line 57
    .line 58
    int-to-long p0, p0

    .line 59
    invoke-virtual {v0}, Laawz;->O()V

    .line 60
    .line 61
    .line 62
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 63
    .line 64
    check-cast v1, Lxrd;

    .line 65
    .line 66
    iget v3, v1, Lxrd;->b:I

    .line 67
    .line 68
    or-int/2addr v3, v2

    .line 69
    iput v3, v1, Lxrd;->b:I

    .line 70
    .line 71
    iput-wide p0, v1, Lxrd;->e:J

    .line 72
    .line 73
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    check-cast p0, Lxrd;

    .line 78
    .line 79
    return-object p0
.end method

.method public static j(II)Lxsn;
    .locals 3

    .line 1
    sget-object v0, Lxsn;->a:Lxsn;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxsn;

    .line 13
    .line 14
    iget v2, v1, Lxsn;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x2

    .line 17
    .line 18
    iput v2, v1, Lxsn;->b:I

    .line 19
    .line 20
    iput p0, v1, Lxsn;->d:I

    .line 21
    .line 22
    invoke-virtual {v0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast p0, Lxsn;

    .line 28
    .line 29
    iget v1, p0, Lxsn;->b:I

    .line 30
    .line 31
    or-int/lit8 v1, v1, 0x8

    .line 32
    .line 33
    iput v1, p0, Lxsn;->b:I

    .line 34
    .line 35
    iput p1, p0, Lxsn;->f:I

    .line 36
    .line 37
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxsn;

    .line 42
    .line 43
    return-object p0
.end method

.method public static p(Lozm;Lozm;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;I[Ljava/lang/String;[ILskw;ZZIIJ)Laawz;
    .locals 17

    move-object/from16 v0, p0

    move-object/from16 v1, p1

    move-object/from16 v2, p6

    move-object/from16 v3, p7

    move-object/from16 v4, p8

    move/from16 v5, p12

    move-wide/from16 v6, p13

    .line 1
    sget-object v8, Lxwu;->a:Lxwu;

    .line 2
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    move-result-object v8

    .line 3
    invoke-static/range {p3 .. p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    move-result v9

    const/4 v10, 0x0

    if-eqz v9, :cond_0

    move v9, v10

    goto :goto_0

    :cond_0
    invoke-virtual/range {p3 .. p3}, Ljava/lang/String;->length()I

    move-result v9

    .line 4
    :goto_0
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v11, v8, Laawz;->b:Laaxe;

    check-cast v11, Lxwu;

    iget v12, v11, Lxwu;->b:I

    const/4 v13, 0x1

    or-int/2addr v12, v13

    iput v12, v11, Lxwu;->b:I

    iput v9, v11, Lxwu;->d:I

    .line 5
    invoke-virtual/range {p4 .. p4}, Ljava/lang/String;->length()I

    move-result v9

    .line 6
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v11, v8, Laawz;->b:Laaxe;

    check-cast v11, Lxwu;

    iget v12, v11, Lxwu;->b:I

    const/4 v14, 0x2

    or-int/2addr v12, v14

    iput v12, v11, Lxwu;->b:I

    iput v9, v11, Lxwu;->e:I

    const/high16 v9, 0x10000

    if-lez p5, :cond_2

    if-eqz v0, :cond_1

    add-int/lit8 v11, p5, -0x1

    goto :goto_1

    :cond_1
    move/from16 v11, p5

    .line 7
    :goto_1
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v12, v8, Laawz;->b:Laaxe;

    check-cast v12, Lxwu;

    iget v15, v12, Lxwu;->b:I

    or-int/2addr v15, v9

    iput v15, v12, Lxwu;->b:I

    iput v11, v12, Lxwu;->o:I

    goto :goto_2

    .line 8
    :cond_2
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v11, v8, Laawz;->b:Laaxe;

    check-cast v11, Lxwu;

    iget v12, v11, Lxwu;->b:I

    or-int/2addr v12, v9

    iput v12, v11, Lxwu;->b:I

    iput v10, v11, Lxwu;->o:I

    .line 9
    :goto_2
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v9, v8, Laawz;->b:Laaxe;

    check-cast v9, Lxwu;

    iget v11, v9, Lxwu;->b:I

    const/high16 v12, 0x800000

    or-int/2addr v11, v12

    iput v11, v9, Lxwu;->b:I

    iput v13, v9, Lxwu;->u:I

    if-eqz v2, :cond_8

    move v11, v10

    move v15, v11

    move/from16 p3, v12

    :goto_3
    array-length v12, v2

    if-ge v11, v12, :cond_5

    .line 10
    aget-object v12, v2, v11

    const-string v9, "GESTURE"

    invoke-virtual {v9, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_3

    .line 11
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v9, v8, Laawz;->b:Laaxe;

    check-cast v9, Lxwu;

    iget v12, v9, Lxwu;->b:I

    or-int v12, v12, p3

    iput v12, v9, Lxwu;->b:I

    iput v14, v9, Lxwu;->u:I

    add-int/lit8 v15, v15, 0x1

    goto :goto_4

    :cond_3
    const-string v9, "TAPPING_CORRECTED"

    invoke-virtual {v9, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v9

    if-eqz v9, :cond_4

    .line 12
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v9, v8, Laawz;->b:Laaxe;

    check-cast v9, Lxwu;

    iget v12, v9, Lxwu;->b:I

    const/high16 v16, 0x200000

    or-int v12, v12, v16

    iput v12, v9, Lxwu;->b:I

    iput-boolean v13, v9, Lxwu;->t:Z

    :cond_4
    :goto_4
    add-int/lit8 v11, v11, 0x1

    goto :goto_3

    :cond_5
    const/16 p4, 0x4

    .line 13
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxwu;

    iget v9, v2, Lxwu;->b:I

    const v11, 0x8000

    or-int/2addr v9, v11

    iput v9, v2, Lxwu;->b:I

    iput v15, v2, Lxwu;->n:I

    if-lez v15, :cond_7

    if-ne v12, v15, :cond_6

    .line 14
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxwu;

    iget v9, v2, Lxwu;->b:I

    or-int/lit8 v9, v9, 0x4

    iput v9, v2, Lxwu;->b:I

    iput-boolean v13, v2, Lxwu;->f:Z

    .line 15
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxwu;

    iget v9, v2, Lxwu;->b:I

    or-int/lit16 v9, v9, 0x4000

    iput v9, v2, Lxwu;->b:I

    iput-boolean v10, v2, Lxwu;->m:Z

    goto :goto_5

    .line 16
    :cond_6
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxwu;

    iget v9, v2, Lxwu;->b:I

    or-int/lit8 v9, v9, 0x4

    iput v9, v2, Lxwu;->b:I

    iput-boolean v10, v2, Lxwu;->f:Z

    .line 17
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxwu;

    iget v9, v2, Lxwu;->b:I

    or-int/lit16 v9, v9, 0x4000

    iput v9, v2, Lxwu;->b:I

    iput-boolean v13, v2, Lxwu;->m:Z

    goto :goto_5

    .line 18
    :cond_7
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxwu;

    iget v9, v2, Lxwu;->b:I

    or-int/lit8 v9, v9, 0x4

    iput v9, v2, Lxwu;->b:I

    iput-boolean v10, v2, Lxwu;->f:Z

    .line 19
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v2, v8, Laawz;->b:Laaxe;

    check-cast v2, Lxwu;

    iget v9, v2, Lxwu;->b:I

    or-int/lit16 v9, v9, 0x4000

    iput v9, v2, Lxwu;->b:I

    iput-boolean v10, v2, Lxwu;->m:Z

    goto :goto_5

    :cond_8
    move/from16 p3, v12

    const/16 p4, 0x4

    :goto_5
    if-eqz v4, :cond_14

    if-eqz v3, :cond_14

    move v2, v10

    move v9, v2

    move v11, v9

    .line 20
    :goto_6
    array-length v12, v3

    if-ge v2, v12, :cond_10

    .line 21
    aget v12, v3, v2

    const-string v15, "zh-CN"

    .line 22
    invoke-virtual {v4, v15}, Lskw;->v(Ljava/lang/String;)Z

    move-result v15

    const/16 v13, 0x10

    if-eqz v15, :cond_9

    if-ne v12, v13, :cond_f

    goto :goto_7

    :cond_9
    const-string v15, "zh-TW"

    .line 23
    invoke-virtual {v4, v15}, Lskw;->v(Ljava/lang/String;)Z

    move-result v15

    const/16 v10, 0x45

    if-nez v15, :cond_c

    const-string v15, "zh-HK"

    invoke-virtual {v4, v15}, Lskw;->v(Ljava/lang/String;)Z

    move-result v15

    if-nez v15, :cond_c

    const-string v15, "zh"

    .line 24
    invoke-virtual {v4, v15}, Lskw;->v(Ljava/lang/String;)Z

    move-result v15

    if-eqz v15, :cond_a

    if-eq v12, v13, :cond_d

    if-ne v12, v10, :cond_e

    goto :goto_7

    :cond_a
    const-string v10, "ko"

    .line 25
    invoke-virtual {v4, v10}, Lskw;->v(Ljava/lang/String;)Z

    move-result v10

    if-nez v10, :cond_b

    const-string v10, "ko-KR"

    invoke-virtual {v4, v10}, Lskw;->v(Ljava/lang/String;)Z

    move-result v10

    if-eqz v10, :cond_e

    :cond_b
    const/16 v10, 0x9

    if-ne v12, v10, :cond_e

    goto :goto_7

    :cond_c
    if-ne v12, v10, :cond_e

    :cond_d
    :goto_7
    const/4 v10, 0x1

    goto :goto_8

    :cond_e
    const/4 v10, 0x0

    :cond_f
    :goto_8
    xor-int/lit8 v12, v10, 0x1

    or-int/2addr v11, v12

    or-int/2addr v9, v10

    add-int/lit8 v2, v2, 0x1

    const/4 v10, 0x0

    goto :goto_6

    :cond_10
    const/high16 v2, 0x100000

    if-eqz v9, :cond_12

    if-eqz v11, :cond_11

    .line 26
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxwu;

    iput v14, v3, Lxwu;->s:I

    iget v4, v3, Lxwu;->b:I

    or-int/2addr v4, v2

    iput v4, v3, Lxwu;->b:I

    const/4 v4, 0x0

    goto :goto_9

    .line 27
    :cond_11
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxwu;

    const/4 v4, 0x0

    iput v4, v3, Lxwu;->s:I

    iget v9, v3, Lxwu;->b:I

    or-int/2addr v9, v2

    iput v9, v3, Lxwu;->b:I

    goto :goto_9

    :cond_12
    const/4 v4, 0x0

    if-eqz v11, :cond_13

    .line 28
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v3, v8, Laawz;->b:Laaxe;

    check-cast v3, Lxwu;

    const/4 v9, 0x1

    iput v9, v3, Lxwu;->s:I

    iget v10, v3, Lxwu;->b:I

    or-int/2addr v10, v2

    iput v10, v3, Lxwu;->b:I

    goto :goto_a

    :cond_13
    :goto_9
    const/4 v9, 0x1

    goto :goto_a

    :cond_14
    move v4, v10

    move v9, v13

    .line 29
    :goto_a
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->isEmpty()Z

    move-result v2

    if-nez v2, :cond_20

    new-instance v2, Ljava/util/ArrayList;

    .line 30
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 31
    invoke-interface/range {p2 .. p2}, Ljava/util/List;->size()I

    move-result v3

    .line 32
    sget-object v10, Lpag;->a:Lomh;

    .line 33
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    move-result-object v10

    check-cast v10, Ljava/lang/Long;

    invoke-virtual {v10}, Ljava/lang/Long;->intValue()I

    move-result v10

    invoke-static {v3, v10}, Ljava/lang/Math;->min(II)I

    move-result v10

    if-eqz v0, :cond_15

    move v11, v9

    goto :goto_b

    :cond_15
    move v11, v4

    :goto_b
    if-eqz v11, :cond_16

    add-int/lit8 v10, v10, -0x1

    :cond_16
    const/4 v12, 0x0

    move v13, v4

    move v14, v13

    :goto_c
    if-ge v13, v3, :cond_1c

    move-object/from16 v15, p2

    .line 34
    invoke-interface {v15, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v16

    move-object/from16 v4, v16

    check-cast v4, Lozm;

    if-eqz v12, :cond_17

    if-eq v14, v10, :cond_1c

    :cond_17
    if-eqz v11, :cond_19

    if-ne v4, v0, :cond_19

    if-ne v4, v1, :cond_18

    move v12, v9

    goto :goto_d

    :cond_18
    const/4 v12, 0x0

    .line 35
    :goto_d
    invoke-static {v4, v13, v12}, Lhly;->d(Lozm;IZ)Lxpk;

    move-result-object v4

    move-object v12, v4

    goto :goto_e

    :cond_19
    if-ge v14, v10, :cond_1b

    if-eq v4, v1, :cond_1a

    const/4 v9, 0x0

    .line 36
    :cond_1a
    invoke-static {v4, v13, v9}, Lhly;->d(Lozm;IZ)Lxpk;

    move-result-object v4

    .line 37
    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    add-int/lit8 v14, v14, 0x1

    :cond_1b
    :goto_e
    add-int/lit8 v13, v13, 0x1

    const/4 v9, 0x1

    goto :goto_c

    :cond_1c
    if-eqz v0, :cond_1e

    .line 38
    iget-object v1, v0, Lozm;->e:Lozl;

    sget-object v3, Lozl;->c:Lozl;

    if-ne v1, v3, :cond_1d

    .line 39
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    iget v1, v0, Lxwu;->b:I

    or-int v1, v1, p3

    iput v1, v0, Lxwu;->b:I

    move/from16 v1, p4

    iput v1, v0, Lxwu;->u:I

    goto :goto_f

    .line 40
    :cond_1d
    iget-boolean v0, v0, Lozm;->g:Z

    if-eqz v0, :cond_1e

    .line 41
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    iget v1, v0, Lxwu;->b:I

    or-int v1, v1, p3

    iput v1, v0, Lxwu;->b:I

    const/4 v1, 0x5

    iput v1, v0, Lxwu;->u:I

    :cond_1e
    :goto_f
    if-eqz v12, :cond_1f

    .line 42
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    .line 43
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object v12, v0, Lxwu;->g:Lxpk;

    iget v1, v0, Lxwu;->b:I

    or-int/lit8 v1, v1, 0x20

    iput v1, v0, Lxwu;->b:I

    .line 44
    :cond_1f
    invoke-virtual {v8, v2}, Laawz;->bv(Ljava/lang/Iterable;)V

    .line 45
    :cond_20
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    iget v1, v0, Lxwu;->b:I

    or-int/lit16 v1, v1, 0x200

    iput v1, v0, Lxwu;->b:I

    move/from16 v1, p9

    iput-boolean v1, v0, Lxwu;->i:Z

    .line 46
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    iget v1, v0, Lxwu;->b:I

    const/high16 v2, 0x80000

    or-int/2addr v1, v2

    iput v1, v0, Lxwu;->b:I

    move/from16 v1, p10

    iput-boolean v1, v0, Lxwu;->r:Z

    .line 47
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    iget v1, v0, Lxwu;->b:I

    const/high16 v2, 0x20000

    or-int/2addr v1, v2

    iput v1, v0, Lxwu;->b:I

    move/from16 v1, p11

    iput v1, v0, Lxwu;->p:I

    if-lez v5, :cond_21

    .line 48
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    iget v1, v0, Lxwu;->c:I

    or-int/2addr v1, v2

    iput v1, v0, Lxwu;->c:I

    iput v5, v0, Lxwu;->G:I

    :cond_21
    const-wide/16 v0, 0x0

    cmp-long v0, v6, v0

    if-lez v0, :cond_22

    .line 49
    invoke-virtual {v8}, Laawz;->O()V

    iget-object v0, v8, Laawz;->b:Laaxe;

    check-cast v0, Lxwu;

    iget v1, v0, Lxwu;->c:I

    const/high16 v2, 0x40000

    or-int/2addr v1, v2

    iput v1, v0, Lxwu;->c:I

    long-to-int v1, v6

    iput v1, v0, Lxwu;->H:I

    :cond_22
    return-object v8
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhly;->u:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v0, v0, Lqjq;->b:Lxtr;

    .line 8
    .line 9
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lhly;->w:Laawz;

    .line 14
    .line 15
    return-void
.end method

.method public final b()V
    .locals 0

    .line 1
    iget-object p0, p0, Lhly;->s:Lqhs;

    .line 2
    .line 3
    invoke-interface {p0}, Lqhs;->a()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final varargs f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lhly;->t:Lqia;

    .line 2
    .line 3
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final g(Lqhy;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhly;->v:Lqhy;

    .line 2
    .line 3
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lhlz;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method public final k()V
    .locals 4

    .line 1
    sget-object v0, Lxsg;->a:Lxsg;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxsg;

    .line 13
    .line 14
    iget v2, v1, Lxsg;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x40

    .line 17
    .line 18
    iput v2, v1, Lxsg;->b:I

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    iput-boolean v2, v1, Lxsg;->d:Z

    .line 22
    .line 23
    iget-object v1, p0, Lhly;->t:Lqia;

    .line 24
    .line 25
    check-cast v1, Lqhj;

    .line 26
    .line 27
    iget-object v1, v1, Lqhj;->b:Lqic;

    .line 28
    .line 29
    sget-object v2, Lpxs;->b:Lpxs;

    .line 30
    .line 31
    invoke-virtual {v0}, Laawz;->O()V

    .line 32
    .line 33
    .line 34
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 35
    .line 36
    check-cast v3, Lxsg;

    .line 37
    .line 38
    if-ne v1, v2, :cond_0

    .line 39
    .line 40
    const/4 v1, 0x6

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const/4 v1, 0x2

    .line 43
    :goto_0
    add-int/lit8 v1, v1, -0x1

    .line 44
    .line 45
    iput v1, v3, Lxsg;->c:I

    .line 46
    .line 47
    iget v1, v3, Lxsg;->b:I

    .line 48
    .line 49
    or-int/lit8 v1, v1, 0x10

    .line 50
    .line 51
    iput v1, v3, Lxsg;->b:I

    .line 52
    .line 53
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    check-cast v0, Lxsg;

    .line 58
    .line 59
    iget-object p0, p0, Lhly;->d:Ljava/util/List;

    .line 60
    .line 61
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    return-void
.end method

.method final l()V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    iput v0, p0, Lhly;->q:I

    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lhly;->r:Laawz;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-boolean v0, p0, Lhly;->i:Z

    .line 9
    .line 10
    iput-boolean v0, p0, Lhly;->j:Z

    .line 11
    .line 12
    iput-boolean v0, p0, Lhly;->k:Z

    .line 13
    .line 14
    iput v0, p0, Lhly;->l:I

    .line 15
    .line 16
    iput v0, p0, Lhly;->m:I

    .line 17
    .line 18
    const-wide/16 v0, 0x0

    .line 19
    .line 20
    iput-wide v0, p0, Lhly;->n:J

    .line 21
    .line 22
    iput-wide v0, p0, Lhly;->o:J

    .line 23
    .line 24
    invoke-virtual {p0}, Lhly;->m()V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lhly;->c:Ljava/util/List;

    .line 28
    .line 29
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 30
    .line 31
    .line 32
    iget-object p0, p0, Lhly;->e:Ljava/util/List;

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 35
    .line 36
    .line 37
    return-void
.end method

.method public final m()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lhly;->f:Lozm;

    .line 3
    .line 4
    iput-object v0, p0, Lhly;->g:Lozm;

    .line 5
    .line 6
    iget-object v0, p0, Lhly;->b:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Lhly;->p:Z

    .line 13
    .line 14
    return-void
.end method

.method public final n()V
    .locals 7

    .line 1
    iget v0, p0, Lhly;->q:I

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    const/4 v2, 0x5

    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    if-ne v0, v2, :cond_2

    .line 8
    .line 9
    :cond_0
    iget-object v0, p0, Lhly;->r:Laawz;

    .line 10
    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    sget-object v0, Lxqz;->a:Lxqz;

    .line 14
    .line 15
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iget-object v1, p0, Lhly;->r:Laawz;

    .line 20
    .line 21
    iget v3, p0, Lhly;->q:I

    .line 22
    .line 23
    if-ne v3, v2, :cond_1

    .line 24
    .line 25
    const/4 v2, 0x1

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    const/4 v2, 0x0

    .line 28
    :goto_0
    invoke-virtual {v1}, Laawz;->O()V

    .line 29
    .line 30
    .line 31
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 32
    .line 33
    check-cast v3, Lxwu;

    .line 34
    .line 35
    sget-object v4, Lxwu;->a:Lxwu;

    .line 36
    .line 37
    iget v4, v3, Lxwu;->b:I

    .line 38
    .line 39
    const/high16 v5, 0x40000

    .line 40
    .line 41
    or-int/2addr v4, v5

    .line 42
    iput v4, v3, Lxwu;->b:I

    .line 43
    .line 44
    iput-boolean v2, v3, Lxwu;->q:Z

    .line 45
    .line 46
    iget-boolean v2, p0, Lhly;->k:Z

    .line 47
    .line 48
    invoke-virtual {v1}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v3, Lxwu;

    .line 54
    .line 55
    iget v4, v3, Lxwu;->b:I

    .line 56
    .line 57
    const/high16 v6, 0x10000000

    .line 58
    .line 59
    or-int/2addr v4, v6

    .line 60
    iput v4, v3, Lxwu;->b:I

    .line 61
    .line 62
    iput-boolean v2, v3, Lxwu;->y:Z

    .line 63
    .line 64
    invoke-virtual {v0}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v2, Lxqz;

    .line 70
    .line 71
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Lxwu;

    .line 76
    .line 77
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    iput-object v1, v2, Lxqz;->t:Lxwu;

    .line 81
    .line 82
    iget v1, v2, Lxqz;->b:I

    .line 83
    .line 84
    or-int/2addr v1, v5

    .line 85
    iput v1, v2, Lxqz;->b:I

    .line 86
    .line 87
    const/16 v1, 0x1a

    .line 88
    .line 89
    invoke-virtual {p0, v0, v1}, Lhly;->q(Laawz;I)V

    .line 90
    .line 91
    .line 92
    const/4 v0, 0x0

    .line 93
    iput-object v0, p0, Lhly;->r:Laawz;

    .line 94
    .line 95
    :cond_2
    return-void
.end method

.method public final o()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhly;->n()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lhly;->l()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final q(Laawz;I)V
    .locals 10

    .line 1
    iget-object v0, p0, Lhly;->h:Lskw;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lskw;->n:Ljava/lang/String;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const-string v0, ""

    .line 9
    .line 10
    :goto_0
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_1

    .line 15
    .line 16
    iget-object v1, p0, Lhly;->w:Laawz;

    .line 17
    .line 18
    invoke-virtual {v1}, Laawz;->O()V

    .line 19
    .line 20
    .line 21
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 22
    .line 23
    check-cast v1, Lxtr;

    .line 24
    .line 25
    sget-object v2, Lxtr;->a:Lxtr;

    .line 26
    .line 27
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    iget v2, v1, Lxtr;->b:I

    .line 31
    .line 32
    or-int/lit8 v2, v2, 0x8

    .line 33
    .line 34
    iput v2, v1, Lxtr;->b:I

    .line 35
    .line 36
    iput-object v0, v1, Lxtr;->f:Ljava/lang/String;

    .line 37
    .line 38
    :cond_1
    const-string v1, "zh-CN"

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    const/high16 v2, 0x40000000    # 2.0f

    .line 45
    .line 46
    if-nez v1, :cond_2

    .line 47
    .line 48
    const-string v1, "zh-TW"

    .line 49
    .line 50
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    if-eqz v0, :cond_4

    .line 55
    .line 56
    :cond_2
    iget-object v0, p0, Lhly;->v:Lqhy;

    .line 57
    .line 58
    if-eqz v0, :cond_4

    .line 59
    .line 60
    const/4 v0, 0x3

    .line 61
    const/4 v1, 0x4

    .line 62
    if-eq p2, v0, :cond_3

    .line 63
    .line 64
    if-eq p2, v1, :cond_3

    .line 65
    .line 66
    const/4 v0, 0x5

    .line 67
    if-eq p2, v0, :cond_3

    .line 68
    .line 69
    const/4 v0, 0x6

    .line 70
    if-eq p2, v0, :cond_3

    .line 71
    .line 72
    const/16 v0, 0x16

    .line 73
    .line 74
    if-eq p2, v0, :cond_3

    .line 75
    .line 76
    const/16 v0, 0x29

    .line 77
    .line 78
    if-eq p2, v0, :cond_3

    .line 79
    .line 80
    const/16 v0, 0x57

    .line 81
    .line 82
    if-eq p2, v0, :cond_3

    .line 83
    .line 84
    const/16 v0, 0x19

    .line 85
    .line 86
    if-eq p2, v0, :cond_3

    .line 87
    .line 88
    const/16 v0, 0x1a

    .line 89
    .line 90
    if-ne p2, v0, :cond_4

    .line 91
    .line 92
    :cond_3
    iget-object v0, p0, Lhly;->w:Laawz;

    .line 93
    .line 94
    invoke-virtual {p1}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast v3, Lxqz;

    .line 100
    .line 101
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    check-cast v0, Lxtr;

    .line 106
    .line 107
    sget-object v4, Lxqz;->a:Lxqz;

    .line 108
    .line 109
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    iput-object v0, v3, Lxqz;->E:Lxtr;

    .line 113
    .line 114
    iget v0, v3, Lxqz;->b:I

    .line 115
    .line 116
    or-int/2addr v0, v2

    .line 117
    iput v0, v3, Lxqz;->b:I

    .line 118
    .line 119
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    check-cast p1, Lxqz;

    .line 124
    .line 125
    iget-object v0, p0, Lhly;->t:Lqia;

    .line 126
    .line 127
    check-cast v0, Lqhj;

    .line 128
    .line 129
    iget-wide v2, v0, Lqhj;->c:J

    .line 130
    .line 131
    iget-wide v4, v0, Lqhj;->d:J

    .line 132
    .line 133
    sget-object v0, Lzhw;->a:Lzhw;

    .line 134
    .line 135
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-virtual {v0}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object v6, v0, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast v6, Lzhw;

    .line 145
    .line 146
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    iput-object p1, v6, Lzhw;->d:Lxqz;

    .line 150
    .line 151
    iget p1, v6, Lzhw;->b:I

    .line 152
    .line 153
    or-int/lit8 p1, p1, 0x2

    .line 154
    .line 155
    iput p1, v6, Lzhw;->b:I

    .line 156
    .line 157
    invoke-virtual {v0}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast p1, Lzhw;

    .line 163
    .line 164
    iget v6, p1, Lzhw;->b:I

    .line 165
    .line 166
    const/4 v7, 0x1

    .line 167
    or-int/2addr v6, v7

    .line 168
    iput v6, p1, Lzhw;->b:I

    .line 169
    .line 170
    iput p2, p1, Lzhw;->c:I

    .line 171
    .line 172
    invoke-virtual {v0}, Laawz;->O()V

    .line 173
    .line 174
    .line 175
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 176
    .line 177
    check-cast p1, Lzhw;

    .line 178
    .line 179
    iget p2, p1, Lzhw;->b:I

    .line 180
    .line 181
    or-int/2addr p2, v1

    .line 182
    iput p2, p1, Lzhw;->b:I

    .line 183
    .line 184
    iput-wide v2, p1, Lzhw;->e:J

    .line 185
    .line 186
    invoke-virtual {v0}, Laawz;->O()V

    .line 187
    .line 188
    .line 189
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 190
    .line 191
    check-cast p1, Lzhw;

    .line 192
    .line 193
    iget p2, p1, Lzhw;->b:I

    .line 194
    .line 195
    or-int/lit8 p2, p2, 0x8

    .line 196
    .line 197
    iput p2, p1, Lzhw;->b:I

    .line 198
    .line 199
    iput-wide v4, p1, Lzhw;->f:J

    .line 200
    .line 201
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    check-cast p1, Lzhw;

    .line 206
    .line 207
    iget-object p0, p0, Lhly;->v:Lqhy;

    .line 208
    .line 209
    sget-object p2, Lsbl;->l:Lsbl;

    .line 210
    .line 211
    new-array v0, v7, [Ljava/lang/Object;

    .line 212
    .line 213
    const/4 v1, 0x0

    .line 214
    aput-object p1, v0, v1

    .line 215
    .line 216
    invoke-interface {p0, p2, v0}, Lqhy;->k(Lqic;[Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    goto :goto_1

    .line 220
    :cond_4
    iget-object v3, p0, Lhly;->s:Lqhs;

    .line 221
    .line 222
    iget-object v0, p0, Lhly;->w:Laawz;

    .line 223
    .line 224
    invoke-virtual {p1}, Laawz;->O()V

    .line 225
    .line 226
    .line 227
    iget-object v1, p1, Laawz;->b:Laaxe;

    .line 228
    .line 229
    check-cast v1, Lxqz;

    .line 230
    .line 231
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 232
    .line 233
    .line 234
    move-result-object v0

    .line 235
    check-cast v0, Lxtr;

    .line 236
    .line 237
    sget-object v4, Lxqz;->a:Lxqz;

    .line 238
    .line 239
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    iput-object v0, v1, Lxqz;->E:Lxtr;

    .line 243
    .line 244
    iget v0, v1, Lxqz;->b:I

    .line 245
    .line 246
    or-int/2addr v0, v2

    .line 247
    iput v0, v1, Lxqz;->b:I

    .line 248
    .line 249
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    move-object v4, p1

    .line 254
    check-cast v4, Lxqz;

    .line 255
    .line 256
    iget-object p0, p0, Lhly;->t:Lqia;

    .line 257
    .line 258
    check-cast p0, Lqhj;

    .line 259
    .line 260
    iget-wide v6, p0, Lqhj;->c:J

    .line 261
    .line 262
    iget-wide v8, p0, Lqhj;->d:J

    .line 263
    .line 264
    move v5, p2

    .line 265
    invoke-interface/range {v3 .. v9}, Lqhs;->f(Lxqz;IJJ)V

    .line 266
    .line 267
    .line 268
    :goto_1
    return-void
.end method
