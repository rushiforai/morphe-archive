.class public final synthetic Lrsl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lrsl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrsl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 2

    .line 1
    iget v0, p0, Lrsl;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lrsl;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_f

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_7

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    const/4 v3, 0x0

    .line 10
    if-eq v0, v2, :cond_6

    .line 11
    .line 12
    const/4 v2, 0x3

    .line 13
    if-eq v0, v2, :cond_3

    .line 14
    .line 15
    check-cast p1, Ltwt;

    .line 16
    .line 17
    iget-object p0, p0, Lrsl;->a:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Ltxq;

    .line 20
    .line 21
    iget-object p0, p0, Ltxq;->o:Laaxu;

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v0, :cond_2

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Ltxn;

    .line 38
    .line 39
    iget-object v1, v0, Ltxn;->c:Ljava/lang/String;

    .line 40
    .line 41
    iget-object v2, p1, Ltwt;->c:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_1

    .line 48
    .line 49
    sget-object p0, Ltxa;->d:Laegx;

    .line 50
    .line 51
    invoke-virtual {p1, p0}, Laaxc;->d(Laegx;)V

    .line 52
    .line 53
    .line 54
    iget-object v1, p1, Laaxc;->w:Laawv;

    .line 55
    .line 56
    iget-object v2, p0, Laegx;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v2, Laaxd;

    .line 59
    .line 60
    invoke-virtual {v1, v2}, Laawv;->l(Laaxd;)Z

    .line 61
    .line 62
    .line 63
    move-result v1

    .line 64
    if-eqz v1, :cond_10

    .line 65
    .line 66
    invoke-virtual {p1, p0}, Laaxc;->d(Laegx;)V

    .line 67
    .line 68
    .line 69
    iget-object p1, p1, Laaxc;->w:Laawv;

    .line 70
    .line 71
    invoke-virtual {p1, v2}, Laawv;->j(Laaxd;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    if-nez p1, :cond_0

    .line 76
    .line 77
    iget-object p1, p0, Laegx;->d:Ljava/lang/Object;

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_0
    invoke-virtual {p0, p1}, Laegx;->b(Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    :goto_1
    check-cast p1, Ltxa;

    .line 84
    .line 85
    invoke-virtual {v0}, Laaxe;->q()Laawz;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    iget-wide v0, p1, Ltxa;->b:J

    .line 90
    .line 91
    invoke-virtual {p0}, Laawz;->O()V

    .line 92
    .line 93
    .line 94
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 95
    .line 96
    check-cast v2, Ltxn;

    .line 97
    .line 98
    iget v3, v2, Ltxn;->b:I

    .line 99
    .line 100
    or-int/lit8 v3, v3, 0x4

    .line 101
    .line 102
    iput v3, v2, Ltxn;->b:I

    .line 103
    .line 104
    iput-wide v0, v2, Ltxn;->e:J

    .line 105
    .line 106
    iget-wide v0, p1, Ltxa;->c:J

    .line 107
    .line 108
    invoke-virtual {p0}, Laawz;->O()V

    .line 109
    .line 110
    .line 111
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 112
    .line 113
    check-cast p1, Ltxn;

    .line 114
    .line 115
    iget v2, p1, Ltxn;->b:I

    .line 116
    .line 117
    or-int/lit16 v2, v2, 0x80

    .line 118
    .line 119
    iput v2, p1, Ltxn;->b:I

    .line 120
    .line 121
    iput-wide v0, p1, Ltxn;->j:J

    .line 122
    .line 123
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    move-object v0, p0

    .line 128
    check-cast v0, Ltxn;

    .line 129
    .line 130
    return-object v0

    .line 131
    :cond_1
    goto :goto_0

    .line 132
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 133
    .line 134
    iget-object p1, p1, Ltwt;->c:Ljava/lang/String;

    .line 135
    .line 136
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    const-string v0, "DataFileGroupInternal does not contain DataFile with fileId: "

    .line 141
    .line 142
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    throw p0

    .line 150
    :cond_3
    check-cast p1, Ljava/lang/String;

    .line 151
    .line 152
    sget-object v0, Ltur;->a:Lwsg;

    .line 153
    .line 154
    invoke-virtual {v0, p1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 163
    .line 164
    .line 165
    move-result v0

    .line 166
    if-eqz v0, :cond_4

    .line 167
    .line 168
    iget-object v0, p0, Lrsl;->a:Ljava/lang/Object;

    .line 169
    .line 170
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v2

    .line 174
    check-cast v2, Ljava/lang/String;

    .line 175
    .line 176
    check-cast v0, Ltur;

    .line 177
    .line 178
    iget-object v0, v0, Ltur;->b:Lskw;

    .line 179
    .line 180
    invoke-virtual {v0, v2}, Lskw;->v(Ljava/lang/String;)Z

    .line 181
    .line 182
    .line 183
    move-result v0

    .line 184
    if-nez v0, :cond_5

    .line 185
    .line 186
    goto :goto_2

    .line 187
    :cond_4
    move v1, v3

    .line 188
    :cond_5
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    return-object v0

    .line 193
    :cond_6
    check-cast p1, Ljava/lang/String;

    .line 194
    .line 195
    iget-object p0, p0, Lrsl;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast p0, Landroid/content/Context;

    .line 198
    .line 199
    invoke-static {p0, p1, v3}, Lsle;->d(Landroid/content/Context;Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    invoke-static {p0}, Lsle;->b(Landroid/content/pm/PackageInfo;)J

    .line 204
    .line 205
    .line 206
    move-result-wide v0

    .line 207
    sget-object p0, Lsle;->a:Lxhg;

    .line 208
    .line 209
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    check-cast p0, Lxhd;

    .line 214
    .line 215
    const/16 v2, 0x63

    .line 216
    .line 217
    const-string v3, "PackageUtil.java"

    .line 218
    .line 219
    const-string v4, "com/google/android/libraries/inputmethod/utils/PackageUtil"

    .line 220
    .line 221
    const-string v5, "getPackageVersionCode"

    .line 222
    .line 223
    invoke-interface {p0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    check-cast p0, Lxhd;

    .line 228
    .line 229
    const-string v2, "Retrieved version for package %s: %d"

    .line 230
    .line 231
    invoke-interface {p0, v2, p1, v0, v1}, Lxhd;->H(Ljava/lang/String;Ljava/lang/Object;J)V

    .line 232
    .line 233
    .line 234
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    return-object v0

    .line 239
    :cond_7
    check-cast p1, Lrpx;

    .line 240
    .line 241
    sget-object v0, Lrph;->a:Lrph;

    .line 242
    .line 243
    iget-object v0, p1, Lrpx;->g:Lrpy;

    .line 244
    .line 245
    iget-boolean v2, v0, Lrpy;->a:Z

    .line 246
    .line 247
    if-eqz v2, :cond_8

    .line 248
    .line 249
    sget-object v3, Lrpk;->e:Lrpk;

    .line 250
    .line 251
    goto :goto_3

    .line 252
    :cond_8
    iget-boolean v3, v0, Lrpy;->b:Z

    .line 253
    .line 254
    if-eqz v3, :cond_9

    .line 255
    .line 256
    sget-object v3, Lrpk;->b:Lrpk;

    .line 257
    .line 258
    goto :goto_3

    .line 259
    :cond_9
    sget-object v3, Lrpk;->c:Lrpk;

    .line 260
    .line 261
    :goto_3
    iget-object v4, p1, Lrpx;->e:Lrpj;

    .line 262
    .line 263
    iget-object v4, v4, Lrpj;->a:Lwze;

    .line 264
    .line 265
    invoke-virtual {v4, v3}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v4

    .line 269
    check-cast v4, Lrpi;

    .line 270
    .line 271
    if-nez v4, :cond_a

    .line 272
    .line 273
    sget-object p0, Lrpx;->a:Lxhg;

    .line 274
    .line 275
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    check-cast p0, Lxhd;

    .line 280
    .line 281
    const/16 p1, 0x36

    .line 282
    .line 283
    const-string v0, "TenorResult.java"

    .line 284
    .line 285
    const-string v1, "com/google/android/libraries/inputmethod/tenor/TenorResult"

    .line 286
    .line 287
    const-string v2, "getImage"

    .line 288
    .line 289
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    check-cast p0, Lxhd;

    .line 294
    .line 295
    const-string p1, "Result does not have valid media for %s"

    .line 296
    .line 297
    invoke-interface {p0, p1, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 298
    .line 299
    .line 300
    sget-object v0, Lwpr;->a:Lwpr;

    .line 301
    .line 302
    return-object v0

    .line 303
    :cond_a
    iget-object v3, v4, Lrpi;->a:Landroid/net/Uri;

    .line 304
    .line 305
    sget-object v5, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 306
    .line 307
    invoke-virtual {v5, v3}, Landroid/net/Uri;->equals(Ljava/lang/Object;)Z

    .line 308
    .line 309
    .line 310
    move-result v5

    .line 311
    if-eqz v5, :cond_b

    .line 312
    .line 313
    const/4 p0, 0x0

    .line 314
    goto :goto_4

    .line 315
    :cond_b
    iget-object p0, p0, Lrsl;->a:Ljava/lang/Object;

    .line 316
    .line 317
    invoke-virtual {v3}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v3

    .line 321
    check-cast p0, Lrov;

    .line 322
    .line 323
    iget-object v5, p0, Lrov;->b:Ljava/lang/String;

    .line 324
    .line 325
    iget-object p0, p0, Lrov;->a:Ljava/lang/String;

    .line 326
    .line 327
    invoke-virtual {v3, p0, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    invoke-static {p0}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    :goto_4
    iget v3, v4, Lrpi;->c:I

    .line 336
    .line 337
    invoke-static {}, Lozf;->a()Loze;

    .line 338
    .line 339
    .line 340
    move-result-object v5

    .line 341
    invoke-virtual {v5, v3}, Loze;->v(I)V

    .line 342
    .line 343
    .line 344
    iget v3, v4, Lrpi;->d:I

    .line 345
    .line 346
    invoke-virtual {v5, v3}, Loze;->j(I)V

    .line 347
    .line 348
    .line 349
    iget-object v3, v4, Lrpi;->b:Landroid/net/Uri;

    .line 350
    .line 351
    invoke-virtual {v5, v3}, Loze;->l(Landroid/net/Uri;)V

    .line 352
    .line 353
    .line 354
    iput-object p0, v5, Loze;->a:Landroid/net/Uri;

    .line 355
    .line 356
    iget-object p0, p1, Lrpx;->c:Ljava/lang/String;

    .line 357
    .line 358
    iput-object p0, v5, Loze;->e:Ljava/lang/String;

    .line 359
    .line 360
    const-string p0, "tenor.com"

    .line 361
    .line 362
    iput-object p0, v5, Loze;->d:Ljava/lang/String;

    .line 363
    .line 364
    iget-object p0, p1, Lrpx;->d:Landroid/net/Uri;

    .line 365
    .line 366
    invoke-virtual {p0}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object p0

    .line 370
    iput-object p0, v5, Loze;->c:Ljava/lang/String;

    .line 371
    .line 372
    iget-object p0, p1, Lrpx;->b:Ljava/lang/String;

    .line 373
    .line 374
    invoke-virtual {v5, p0}, Loze;->k(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    iget-object p0, p1, Lrpx;->h:Ljava/lang/String;

    .line 378
    .line 379
    iput-object p0, v5, Loze;->b:Ljava/lang/String;

    .line 380
    .line 381
    iget-boolean p0, v0, Lrpy;->b:Z

    .line 382
    .line 383
    if-eq v1, p0, :cond_c

    .line 384
    .line 385
    const-string v0, "tenor_gif"

    .line 386
    .line 387
    goto :goto_5

    .line 388
    :cond_c
    const-string v0, "sticker"

    .line 389
    .line 390
    :goto_5
    invoke-virtual {v5, v0}, Loze;->s(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    if-eqz p0, :cond_d

    .line 394
    .line 395
    sget-object p0, Lxri;->g:Lxri;

    .line 396
    .line 397
    goto :goto_6

    .line 398
    :cond_d
    sget-object p0, Lxri;->k:Lxri;

    .line 399
    .line 400
    :goto_6
    invoke-virtual {v5, p0}, Loze;->g(Lxri;)V

    .line 401
    .line 402
    .line 403
    iget p0, p1, Lrpx;->f:I

    .line 404
    .line 405
    invoke-virtual {v5, p0}, Loze;->f(I)V

    .line 406
    .line 407
    .line 408
    iget-object p0, p1, Lrpx;->i:Lwyx;

    .line 409
    .line 410
    invoke-virtual {v5, p0}, Loze;->t(Lwyx;)V

    .line 411
    .line 412
    .line 413
    if-eqz v2, :cond_e

    .line 414
    .line 415
    sget-object p0, Lqnz;->f:Lqnz;

    .line 416
    .line 417
    goto :goto_7

    .line 418
    :cond_e
    sget-object p0, Lqnz;->e:Lqnz;

    .line 419
    .line 420
    :goto_7
    iput-object p0, v5, Loze;->f:Lqnz;

    .line 421
    .line 422
    invoke-virtual {v5}, Loze;->a()Lozf;

    .line 423
    .line 424
    .line 425
    move-result-object p0

    .line 426
    new-instance v0, Lwrt;

    .line 427
    .line 428
    invoke-direct {v0, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    goto :goto_8

    .line 432
    :cond_f
    check-cast p1, Lruw;

    .line 433
    .line 434
    iget-object p0, p0, Lrsl;->a:Ljava/lang/Object;

    .line 435
    .line 436
    check-cast p0, Lrrq;

    .line 437
    .line 438
    invoke-virtual {p0}, Lrrq;->getContext()Landroid/content/Context;

    .line 439
    .line 440
    .line 441
    move-result-object p0

    .line 442
    invoke-interface {p1, p0}, Lruw;->d(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;

    .line 443
    .line 444
    .line 445
    move-result-object v0

    .line 446
    :cond_10
    :goto_8
    return-object v0
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 2

    .line 1
    iget v0, p0, Lrsl;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method
