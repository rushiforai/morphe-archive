.class public final synthetic Ljab;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lick;Licl;Ljava/lang/String;Ljava/lang/String;Landroid/graphics/Bitmap;Lotf;I)V
    .locals 0

    .line 1
    iput p7, p0, Ljab;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljab;->d:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljab;->f:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ljab;->e:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Ljab;->b:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Ljab;->a:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p6, p0, Ljab;->c:Ljava/lang/Object;

    .line 17
    .line 18
    return-void
.end method

.method public synthetic constructor <init>(Ljad;Ljava/util/Locale;Ljava/lang/String;Ljqu;Ljava/lang/String;Lnvp;I)V
    .locals 0

    .line 19
    iput p7, p0, Ljab;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljab;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljab;->b:Ljava/lang/Object;

    iput-object p3, p0, Ljab;->c:Ljava/lang/Object;

    iput-object p4, p0, Ljab;->d:Ljava/lang/Object;

    iput-object p5, p0, Ljab;->e:Ljava/lang/Object;

    iput-object p6, p0, Ljab;->f:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Losv;Lwyx;Lovu;Lote;Ljava/lang/String;Ljava/lang/String;I)V
    .locals 0

    .line 20
    iput p7, p0, Ljab;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljab;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljab;->c:Ljava/lang/Object;

    iput-object p3, p0, Ljab;->f:Ljava/lang/Object;

    iput-object p4, p0, Ljab;->d:Ljava/lang/Object;

    iput-object p5, p0, Ljab;->e:Ljava/lang/Object;

    iput-object p6, p0, Ljab;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lrye;Ljava/lang/String;Lryh;[B[BLsbo;I)V
    .locals 0

    .line 21
    iput p7, p0, Ljab;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljab;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljab;->c:Ljava/lang/Object;

    iput-object p3, p0, Ljab;->d:Ljava/lang/Object;

    iput-object p4, p0, Ljab;->e:Ljava/lang/Object;

    iput-object p5, p0, Ljab;->b:Ljava/lang/Object;

    iput-object p6, p0, Ljab;->f:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lubv;Ltxx;Ltxq;Ltxn;Ltya;Ltxs;I)V
    .locals 0

    .line 22
    iput p7, p0, Ljab;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljab;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljab;->c:Ljava/lang/Object;

    iput-object p3, p0, Ljab;->d:Ljava/lang/Object;

    iput-object p4, p0, Ljab;->a:Ljava/lang/Object;

    iput-object p5, p0, Ljab;->e:Ljava/lang/Object;

    iput-object p6, p0, Ljab;->f:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ljab;->$cid:I

    .line 4
    .line 5
    const/16 v2, 0xa

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x2

    .line 9
    if-eqz v1, :cond_e

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    if-eq v1, v5, :cond_6

    .line 13
    .line 14
    if-eq v1, v4, :cond_2

    .line 15
    .line 16
    const/4 v2, 0x3

    .line 17
    if-eq v1, v2, :cond_1

    .line 18
    .line 19
    move-object/from16 v1, p1

    .line 20
    .line 21
    check-cast v1, Ljava/lang/Void;

    .line 22
    .line 23
    iget-object v1, v0, Ljab;->f:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v2, v0, Ljab;->e:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v3, v0, Ljab;->a:Ljava/lang/Object;

    .line 28
    .line 29
    iget-object v4, v0, Ljab;->d:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object v5, v0, Ljab;->c:Ljava/lang/Object;

    .line 32
    .line 33
    iget-object v0, v0, Ljab;->b:Ljava/lang/Object;

    .line 34
    .line 35
    :try_start_0
    move-object v6, v0

    .line 36
    check-cast v6, Lubv;

    .line 37
    .line 38
    iget-object v6, v6, Lubv;->f:Ljava/lang/Object;

    .line 39
    .line 40
    move-object v7, v4

    .line 41
    check-cast v7, Ltxq;

    .line 42
    .line 43
    iget v9, v7, Ltxq;->f:I

    .line 44
    .line 45
    move-object v7, v4

    .line 46
    check-cast v7, Ltxq;

    .line 47
    .line 48
    iget-wide v10, v7, Ltxq;->s:J

    .line 49
    .line 50
    move-object v7, v4

    .line 51
    check-cast v7, Ltxq;

    .line 52
    .line 53
    iget-object v12, v7, Ltxq;->t:Ljava/lang/String;

    .line 54
    .line 55
    move-object v7, v4

    .line 56
    check-cast v7, Ltxq;

    .line 57
    .line 58
    iget v7, v7, Ltxq;->p:I

    .line 59
    .line 60
    move-object v8, v4

    .line 61
    check-cast v8, Ltxq;

    .line 62
    .line 63
    iget-object v8, v8, Ltxq;->q:Laaxu;

    .line 64
    .line 65
    move-object v13, v4

    .line 66
    check-cast v13, Ltxq;

    .line 67
    .line 68
    iget-object v13, v13, Ltxq;->i:Laavs;

    .line 69
    .line 70
    if-nez v13, :cond_0

    .line 71
    .line 72
    sget-object v13, Laavs;->a:Laavs;

    .line 73
    .line 74
    :cond_0
    move-object/from16 v18, v13

    .line 75
    .line 76
    check-cast v6, Lubv;

    .line 77
    .line 78
    check-cast v5, Ltxx;

    .line 79
    .line 80
    move-object v13, v3

    .line 81
    check-cast v13, Ltxn;

    .line 82
    .line 83
    move-object v14, v2

    .line 84
    check-cast v14, Ltya;

    .line 85
    .line 86
    move-object v15, v1

    .line 87
    check-cast v15, Ltxs;

    .line 88
    .line 89
    move/from16 v16, v7

    .line 90
    .line 91
    move-object/from16 v17, v8

    .line 92
    .line 93
    move-object v8, v5

    .line 94
    move-object v7, v6

    .line 95
    invoke-virtual/range {v7 .. v18}, Lubv;->g(Ltxx;IJLjava/lang/String;Ltxn;Ltya;Ltxs;ILjava/util/List;Laavs;)Lycb;

    .line 96
    .line 97
    .line 98
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 99
    new-instance v5, Lgaa;

    .line 100
    .line 101
    move-object v6, v0

    .line 102
    check-cast v6, Lubv;

    .line 103
    .line 104
    move-object v7, v4

    .line 105
    check-cast v7, Ltxq;

    .line 106
    .line 107
    move-object v8, v3

    .line 108
    check-cast v8, Ltxn;

    .line 109
    .line 110
    move-object v9, v2

    .line 111
    check-cast v9, Ltya;

    .line 112
    .line 113
    const/16 v10, 0xd

    .line 114
    .line 115
    invoke-direct/range {v5 .. v10}, Lgaa;-><init>(Lubv;Ltxq;Ltxn;Ltya;I)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v6, v1, v5}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    return-object v0

    .line 123
    :catch_0
    move-exception v0

    .line 124
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    sget-object v2, Ltxd;->c:Ltxd;

    .line 129
    .line 130
    iput-object v2, v1, Ltxc;->a:Ltxd;

    .line 131
    .line 132
    iput-object v0, v1, Ltxc;->c:Ljava/lang/Throwable;

    .line 133
    .line 134
    invoke-virtual {v1}, Ltxc;->a()Ltxe;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    new-instance v1, Lyco;

    .line 139
    .line 140
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 141
    .line 142
    .line 143
    move-object v0, v1

    .line 144
    return-object v0

    .line 145
    :cond_1
    iget-object v1, v0, Ljab;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast v1, Lrye;

    .line 148
    .line 149
    iget-object v2, v1, Lrye;->c:Ljava/util/function/Function;

    .line 150
    .line 151
    move-object/from16 v3, p1

    .line 152
    .line 153
    check-cast v3, Lscn;

    .line 154
    .line 155
    iget-object v4, v0, Ljab;->c:Ljava/lang/Object;

    .line 156
    .line 157
    invoke-static {v2, v4}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    move-object v8, v2

    .line 162
    check-cast v8, Lycf;

    .line 163
    .line 164
    iget-object v2, v0, Ljab;->f:Ljava/lang/Object;

    .line 165
    .line 166
    iget-object v5, v0, Ljab;->b:Ljava/lang/Object;

    .line 167
    .line 168
    iget-object v6, v0, Ljab;->e:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object v0, v0, Ljab;->d:Ljava/lang/Object;

    .line 171
    .line 172
    move-object v7, v0

    .line 173
    new-instance v0, Lrya;

    .line 174
    .line 175
    check-cast v7, Lryh;

    .line 176
    .line 177
    check-cast v6, [B

    .line 178
    .line 179
    check-cast v5, [B

    .line 180
    .line 181
    check-cast v2, Lsbo;

    .line 182
    .line 183
    check-cast v4, Ljava/lang/String;

    .line 184
    .line 185
    move-object/from16 v19, v7

    .line 186
    .line 187
    move-object v7, v2

    .line 188
    move-object/from16 v2, v19

    .line 189
    .line 190
    move-object/from16 v19, v6

    .line 191
    .line 192
    move-object v6, v5

    .line 193
    move-object/from16 v5, v19

    .line 194
    .line 195
    invoke-direct/range {v0 .. v8}, Lrya;-><init>(Lrye;Lryh;Lscn;Ljava/lang/String;[B[BLsbo;Lycf;)V

    .line 196
    .line 197
    .line 198
    invoke-interface {v8, v0}, Lycf;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    return-object v0

    .line 203
    :cond_2
    iget-object v1, v0, Ljab;->c:Ljava/lang/Object;

    .line 204
    .line 205
    move-object/from16 v2, p1

    .line 206
    .line 207
    check-cast v2, Leqv;

    .line 208
    .line 209
    invoke-static {}, Leqr;->a()Leqq;

    .line 210
    .line 211
    .line 212
    move-result-object v4

    .line 213
    invoke-virtual {v4, v1}, Leqq;->b(Ljava/util/List;)V

    .line 214
    .line 215
    .line 216
    const v1, 0x3f333333    # 0.7f

    .line 217
    .line 218
    .line 219
    invoke-virtual {v4, v1}, Leqq;->j(F)V

    .line 220
    .line 221
    .line 222
    const/16 v1, 0x40

    .line 223
    .line 224
    invoke-virtual {v4, v1}, Leqq;->k(I)V

    .line 225
    .line 226
    .line 227
    sget-object v1, Losl;->n:Lomh;

    .line 228
    .line 229
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    check-cast v1, Ljava/lang/Long;

    .line 234
    .line 235
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 236
    .line 237
    .line 238
    move-result v1

    .line 239
    invoke-virtual {v4, v1}, Leqq;->c(I)V

    .line 240
    .line 241
    .line 242
    iget-object v1, v0, Ljab;->f:Ljava/lang/Object;

    .line 243
    .line 244
    move-object v7, v1

    .line 245
    check-cast v7, Lovu;

    .line 246
    .line 247
    invoke-static {v7}, Losl;->a(Lovu;)I

    .line 248
    .line 249
    .line 250
    move-result v8

    .line 251
    if-lez v8, :cond_4

    .line 252
    .line 253
    new-instance v1, Leqz;

    .line 254
    .line 255
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v1, v3}, Leqz;->a(I)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {v1, v8}, Leqz;->a(I)V

    .line 262
    .line 263
    .line 264
    iget-byte v3, v1, Leqz;->b:B

    .line 265
    .line 266
    if-ne v3, v5, :cond_3

    .line 267
    .line 268
    new-instance v3, Lera;

    .line 269
    .line 270
    iget v1, v1, Leqz;->a:I

    .line 271
    .line 272
    invoke-direct {v3, v1}, Lera;-><init>(I)V

    .line 273
    .line 274
    .line 275
    iput-object v3, v4, Leqq;->r:Ljava/lang/Object;

    .line 276
    .line 277
    goto :goto_0

    .line 278
    :cond_3
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 279
    .line 280
    const-string v1, "Missing required properties: thinkingBudget"

    .line 281
    .line 282
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    throw v0

    .line 286
    :cond_4
    :goto_0
    iget-object v1, v0, Ljab;->d:Ljava/lang/Object;

    .line 287
    .line 288
    if-eqz v1, :cond_5

    .line 289
    .line 290
    sget-object v3, Losl;->j:Lomh;

    .line 291
    .line 292
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v3

    .line 296
    check-cast v3, Ljava/lang/Boolean;

    .line 297
    .line 298
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 299
    .line 300
    .line 301
    move-result v3

    .line 302
    if-eqz v3, :cond_5

    .line 303
    .line 304
    const-string v3, "answer"

    .line 305
    .line 306
    invoke-static {v1, v3}, Lzxq;->d(Lote;Ljava/lang/String;)Lote;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    new-instance v3, Lost;

    .line 311
    .line 312
    invoke-direct {v3, v1, v5}, Lost;-><init>(Lote;I)V

    .line 313
    .line 314
    .line 315
    iput-object v3, v4, Leqq;->o:Ljava/lang/Object;

    .line 316
    .line 317
    :cond_5
    iget-object v1, v0, Ljab;->b:Ljava/lang/Object;

    .line 318
    .line 319
    iget-object v3, v0, Ljab;->e:Ljava/lang/Object;

    .line 320
    .line 321
    iget-object v0, v0, Ljab;->a:Ljava/lang/Object;

    .line 322
    .line 323
    invoke-virtual {v4}, Leqq;->a()Leqr;

    .line 324
    .line 325
    .line 326
    move-result-object v4

    .line 327
    invoke-virtual {v2, v4}, Leps;->b(Ljava/lang/Object;)Lycb;

    .line 328
    .line 329
    .line 330
    move-result-object v2

    .line 331
    new-instance v6, Lixb;

    .line 332
    .line 333
    move-object v9, v3

    .line 334
    check-cast v9, Ljava/lang/String;

    .line 335
    .line 336
    move-object v10, v1

    .line 337
    check-cast v10, Ljava/lang/String;

    .line 338
    .line 339
    const/4 v11, 0x3

    .line 340
    invoke-direct/range {v6 .. v11}, Lixb;-><init>(Lovu;ILjava/lang/String;Ljava/lang/String;I)V

    .line 341
    .line 342
    .line 343
    check-cast v0, Losv;

    .line 344
    .line 345
    iget-object v0, v0, Losv;->f:Ljava/util/concurrent/Executor;

    .line 346
    .line 347
    invoke-static {v2, v6, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 348
    .line 349
    .line 350
    move-result-object v0

    .line 351
    return-object v0

    .line 352
    :cond_6
    move-object/from16 v1, p1

    .line 353
    .line 354
    check-cast v1, Lj$/util/Optional;

    .line 355
    .line 356
    sget-object v3, Lick;->a:Lxhg;

    .line 357
    .line 358
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 359
    .line 360
    .line 361
    move-result-object v6

    .line 362
    check-cast v6, Lxhd;

    .line 363
    .line 364
    const/16 v7, 0x139

    .line 365
    .line 366
    const-string v8, "com/google/android/apps/inputmethod/libs/jarvis/suggestions/impl/SmartReplySuggestionFetcher"

    .line 367
    .line 368
    const-string v9, "getSmartReplyZeroStateSuggestion"

    .line 369
    .line 370
    const-string v10, "SmartReplySuggestionFetcher.java"

    .line 371
    .line 372
    invoke-interface {v6, v8, v9, v7, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 373
    .line 374
    .line 375
    move-result-object v6

    .line 376
    check-cast v6, Lxhd;

    .line 377
    .line 378
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 379
    .line 380
    .line 381
    move-result v7

    .line 382
    if-eq v5, v7, :cond_7

    .line 383
    .line 384
    const-string v7, "empty"

    .line 385
    .line 386
    goto :goto_1

    .line 387
    :cond_7
    const-string v7, "present"

    .line 388
    .line 389
    :goto_1
    iget-object v11, v0, Ljab;->f:Ljava/lang/Object;

    .line 390
    .line 391
    move-object v12, v11

    .line 392
    check-cast v12, Licl;

    .line 393
    .line 394
    iget-object v12, v12, Licl;->e:Ljava/lang/String;

    .line 395
    .line 396
    const-string v13, "The downloaded template is: %s for :%s"

    .line 397
    .line 398
    invoke-interface {v6, v13, v7, v12}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 399
    .line 400
    .line 401
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 402
    .line 403
    .line 404
    new-instance v6, Ljfb;

    .line 405
    .line 406
    invoke-direct {v6, v11, v5}, Ljfb;-><init>(Ljava/lang/Object;I)V

    .line 407
    .line 408
    .line 409
    invoke-virtual {v1}, Lj$/util/Optional;->isPresent()Z

    .line 410
    .line 411
    .line 412
    move-result v7

    .line 413
    if-eq v5, v7, :cond_8

    .line 414
    .line 415
    iget-object v1, v6, Ljfb;->a:Ljava/lang/Object;

    .line 416
    .line 417
    check-cast v1, Licl;

    .line 418
    .line 419
    iget-object v1, v1, Licl;->f:Ljava/lang/String;

    .line 420
    .line 421
    goto :goto_2

    .line 422
    :cond_8
    invoke-virtual {v1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 423
    .line 424
    .line 425
    move-result-object v1

    .line 426
    :goto_2
    iget-object v6, v0, Ljab;->b:Ljava/lang/Object;

    .line 427
    .line 428
    iget-object v7, v0, Ljab;->e:Ljava/lang/Object;

    .line 429
    .line 430
    check-cast v1, Ljava/lang/String;

    .line 431
    .line 432
    sget-object v11, Loux;->a:Loux;

    .line 433
    .line 434
    invoke-virtual {v11}, Laaxe;->n()Laawz;

    .line 435
    .line 436
    .line 437
    move-result-object v11

    .line 438
    invoke-virtual {v11}, Laawz;->O()V

    .line 439
    .line 440
    .line 441
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 442
    .line 443
    check-cast v12, Loux;

    .line 444
    .line 445
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    iget v13, v12, Loux;->b:I

    .line 449
    .line 450
    or-int/lit8 v13, v13, 0x20

    .line 451
    .line 452
    iput v13, v12, Loux;->b:I

    .line 453
    .line 454
    move-object v13, v7

    .line 455
    check-cast v13, Ljava/lang/String;

    .line 456
    .line 457
    iput-object v13, v12, Loux;->i:Ljava/lang/String;

    .line 458
    .line 459
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 460
    .line 461
    .line 462
    move-result v12

    .line 463
    if-nez v12, :cond_9

    .line 464
    .line 465
    invoke-virtual {v11}, Laawz;->O()V

    .line 466
    .line 467
    .line 468
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 469
    .line 470
    check-cast v12, Loux;

    .line 471
    .line 472
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 473
    .line 474
    .line 475
    iget v13, v12, Loux;->b:I

    .line 476
    .line 477
    or-int/2addr v13, v4

    .line 478
    iput v13, v12, Loux;->b:I

    .line 479
    .line 480
    check-cast v6, Ljava/lang/String;

    .line 481
    .line 482
    iput-object v6, v12, Loux;->d:Ljava/lang/String;

    .line 483
    .line 484
    :cond_9
    iget-object v6, v0, Ljab;->a:Ljava/lang/Object;

    .line 485
    .line 486
    if-eqz v6, :cond_a

    .line 487
    .line 488
    invoke-virtual {v11}, Laawz;->O()V

    .line 489
    .line 490
    .line 491
    iget-object v12, v11, Laawz;->b:Laaxe;

    .line 492
    .line 493
    check-cast v12, Loux;

    .line 494
    .line 495
    iget v13, v12, Loux;->b:I

    .line 496
    .line 497
    or-int/lit16 v13, v13, 0x800

    .line 498
    .line 499
    iput v13, v12, Loux;->b:I

    .line 500
    .line 501
    iput v5, v12, Loux;->q:I

    .line 502
    .line 503
    :cond_a
    iget-object v12, v0, Ljab;->d:Ljava/lang/Object;

    .line 504
    .line 505
    invoke-virtual {v11}, Laawz;->J()Laaxe;

    .line 506
    .line 507
    .line 508
    move-result-object v11

    .line 509
    check-cast v11, Loux;

    .line 510
    .line 511
    check-cast v12, Lick;

    .line 512
    .line 513
    iget-object v12, v12, Lick;->b:Landroid/content/Context;

    .line 514
    .line 515
    invoke-static {v12, v11, v1}, Lcom/google/android/libraries/inputmethod/genai/conversational/ModularPromptTemplates;->a(Landroid/content/Context;Loux;Ljava/lang/String;)Ljava/lang/String;

    .line 516
    .line 517
    .line 518
    move-result-object v1

    .line 519
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 520
    .line 521
    .line 522
    move-result-object v3

    .line 523
    check-cast v3, Lxhd;

    .line 524
    .line 525
    const/16 v11, 0x149

    .line 526
    .line 527
    invoke-interface {v3, v8, v9, v11, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 528
    .line 529
    .line 530
    move-result-object v3

    .line 531
    check-cast v3, Lxhd;

    .line 532
    .line 533
    const-string v8, "Starts to generate response from handler"

    .line 534
    .line 535
    invoke-interface {v3, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 536
    .line 537
    .line 538
    const-string v3, "llmInput"

    .line 539
    .line 540
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 541
    .line 542
    .line 543
    new-instance v3, Lacvd;

    .line 544
    .line 545
    invoke-direct {v3, v2}, Lacvd;-><init>(I)V

    .line 546
    .line 547
    .line 548
    if-eqz v6, :cond_b

    .line 549
    .line 550
    check-cast v6, Landroid/graphics/Bitmap;

    .line 551
    .line 552
    invoke-static {v6, v4}, Lurl;->f(Landroid/graphics/Bitmap;I)Lurl;

    .line 553
    .line 554
    .line 555
    move-result-object v2

    .line 556
    invoke-interface {v3, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 557
    .line 558
    .line 559
    :cond_b
    new-instance v13, Lurl;

    .line 560
    .line 561
    invoke-static {v1}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 562
    .line 563
    .line 564
    move-result-object v14

    .line 565
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 566
    .line 567
    .line 568
    move-result-object v15

    .line 569
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 570
    .line 571
    .line 572
    move-result-object v16

    .line 573
    const/16 v17, 0x2

    .line 574
    .line 575
    const/16 v18, 0x2

    .line 576
    .line 577
    invoke-direct/range {v13 .. v18}, Lurl;-><init>(Lj$/util/Optional;Lj$/util/Optional;Lj$/util/Optional;II)V

    .line 578
    .line 579
    .line 580
    invoke-interface {v3, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 581
    .line 582
    .line 583
    invoke-virtual {v3}, Lacvd;->f()Ljava/util/List;

    .line 584
    .line 585
    .line 586
    move-result-object v1

    .line 587
    invoke-static {v1}, Lwcs;->aL(Ljava/util/Collection;)Lwyx;

    .line 588
    .line 589
    .line 590
    move-result-object v1

    .line 591
    invoke-static {v7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 592
    .line 593
    .line 594
    move-result v2

    .line 595
    if-eq v5, v2, :cond_c

    .line 596
    .line 597
    const/4 v2, 0x6

    .line 598
    goto :goto_3

    .line 599
    :cond_c
    const/4 v2, 0x5

    .line 600
    :goto_3
    invoke-static {v12, v2}, Losl;->b(Landroid/content/Context;I)Z

    .line 601
    .line 602
    .line 603
    move-result v2

    .line 604
    const/4 v3, 0x0

    .line 605
    if-eqz v2, :cond_d

    .line 606
    .line 607
    sget-object v2, Losl;->l:Lomh;

    .line 608
    .line 609
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 610
    .line 611
    .line 612
    move-result-object v2

    .line 613
    check-cast v2, Ljava/lang/String;

    .line 614
    .line 615
    sget-object v4, Losl;->m:Lomh;

    .line 616
    .line 617
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 618
    .line 619
    .line 620
    move-result-object v4

    .line 621
    check-cast v4, Ljava/lang/Long;

    .line 622
    .line 623
    invoke-virtual {v4}, Ljava/lang/Long;->intValue()I

    .line 624
    .line 625
    .line 626
    move-result v4

    .line 627
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 628
    .line 629
    .line 630
    move-result-object v4

    .line 631
    move-object v8, v2

    .line 632
    move-object v9, v4

    .line 633
    goto :goto_4

    .line 634
    :cond_d
    move-object v8, v3

    .line 635
    move-object v9, v8

    .line 636
    :goto_4
    iget-object v0, v0, Ljab;->c:Ljava/lang/Object;

    .line 637
    .line 638
    new-instance v4, Lotd;

    .line 639
    .line 640
    sget-object v2, Loum;->R:Lomh;

    .line 641
    .line 642
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 643
    .line 644
    .line 645
    move-result-object v2

    .line 646
    check-cast v2, Ljava/lang/Double;

    .line 647
    .line 648
    invoke-virtual {v2}, Ljava/lang/Double;->floatValue()F

    .line 649
    .line 650
    .line 651
    move-result v5

    .line 652
    sget-object v2, Loum;->S:Lomh;

    .line 653
    .line 654
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object v2

    .line 658
    check-cast v2, Ljava/lang/Long;

    .line 659
    .line 660
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 661
    .line 662
    .line 663
    move-result v6

    .line 664
    sget-object v2, Loum;->T:Lomh;

    .line 665
    .line 666
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 667
    .line 668
    .line 669
    move-result-object v2

    .line 670
    check-cast v2, Ljava/lang/Double;

    .line 671
    .line 672
    invoke-virtual {v2}, Ljava/lang/Double;->floatValue()F

    .line 673
    .line 674
    .line 675
    move-result v7

    .line 676
    invoke-direct/range {v4 .. v9}, Lotd;-><init>(FIFLjava/lang/String;Ljava/lang/Integer;)V

    .line 677
    .line 678
    .line 679
    invoke-interface {v0, v12, v1, v3, v4}, Lotf;->c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;

    .line 680
    .line 681
    .line 682
    move-result-object v0

    .line 683
    return-object v0

    .line 684
    :cond_e
    move-object/from16 v1, p1

    .line 685
    .line 686
    check-cast v1, Lwyx;

    .line 687
    .line 688
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 689
    .line 690
    .line 691
    move-result v5

    .line 692
    if-eqz v5, :cond_f

    .line 693
    .line 694
    sget-object v0, Lxed;->a:Lwyx;

    .line 695
    .line 696
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 697
    .line 698
    .line 699
    move-result-object v0

    .line 700
    return-object v0

    .line 701
    :cond_f
    sget-object v5, Lywy;->a:Lywy;

    .line 702
    .line 703
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 704
    .line 705
    .line 706
    move-result-object v5

    .line 707
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 708
    .line 709
    .line 710
    move-result v6

    .line 711
    :goto_5
    if-ge v3, v6, :cond_11

    .line 712
    .line 713
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 714
    .line 715
    .line 716
    move-result-object v7

    .line 717
    check-cast v7, Lqrx;

    .line 718
    .line 719
    sget-object v8, Lywx;->a:Lywx;

    .line 720
    .line 721
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 722
    .line 723
    .line 724
    move-result-object v8

    .line 725
    iget-object v9, v7, Lqrx;->a:Ljava/lang/String;

    .line 726
    .line 727
    invoke-virtual {v8}, Laawz;->O()V

    .line 728
    .line 729
    .line 730
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 731
    .line 732
    check-cast v10, Lywx;

    .line 733
    .line 734
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 735
    .line 736
    .line 737
    iget v11, v10, Lywx;->b:I

    .line 738
    .line 739
    or-int/2addr v11, v4

    .line 740
    iput v11, v10, Lywx;->b:I

    .line 741
    .line 742
    iput-object v9, v10, Lywx;->c:Ljava/lang/String;

    .line 743
    .line 744
    iget v7, v7, Lqrx;->b:F

    .line 745
    .line 746
    invoke-virtual {v8}, Laawz;->O()V

    .line 747
    .line 748
    .line 749
    iget-object v10, v8, Laawz;->b:Laaxe;

    .line 750
    .line 751
    check-cast v10, Lywx;

    .line 752
    .line 753
    iget v11, v10, Lywx;->b:I

    .line 754
    .line 755
    or-int/lit8 v11, v11, 0x4

    .line 756
    .line 757
    iput v11, v10, Lywx;->b:I

    .line 758
    .line 759
    iput v7, v10, Lywx;->e:F

    .line 760
    .line 761
    const-string v7, "_"

    .line 762
    .line 763
    invoke-static {v7}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 764
    .line 765
    .line 766
    move-result-object v7

    .line 767
    invoke-virtual {v7, v9}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 768
    .line 769
    .line 770
    move-result-object v7

    .line 771
    invoke-virtual {v8}, Laawz;->O()V

    .line 772
    .line 773
    .line 774
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 775
    .line 776
    check-cast v9, Lywx;

    .line 777
    .line 778
    iget-object v10, v9, Lywx;->d:Laaxu;

    .line 779
    .line 780
    invoke-interface {v10}, Laaxu;->c()Z

    .line 781
    .line 782
    .line 783
    move-result v11

    .line 784
    if-nez v11, :cond_10

    .line 785
    .line 786
    invoke-static {v10}, Laaxe;->E(Laaxu;)Laaxu;

    .line 787
    .line 788
    .line 789
    move-result-object v10

    .line 790
    iput-object v10, v9, Lywx;->d:Laaxu;

    .line 791
    .line 792
    :cond_10
    iget-object v9, v9, Lywx;->d:Laaxu;

    .line 793
    .line 794
    invoke-static {v7, v9}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 795
    .line 796
    .line 797
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 798
    .line 799
    .line 800
    move-result-object v7

    .line 801
    check-cast v7, Lywx;

    .line 802
    .line 803
    invoke-virtual {v5, v7}, Laawz;->bC(Lywx;)V

    .line 804
    .line 805
    .line 806
    add-int/lit8 v3, v3, 0x1

    .line 807
    .line 808
    goto :goto_5

    .line 809
    :cond_11
    iget-object v10, v0, Ljab;->d:Ljava/lang/Object;

    .line 810
    .line 811
    iget-object v1, v0, Ljab;->c:Ljava/lang/Object;

    .line 812
    .line 813
    iget-object v9, v0, Ljab;->b:Ljava/lang/Object;

    .line 814
    .line 815
    iget-object v3, v0, Ljab;->a:Ljava/lang/Object;

    .line 816
    .line 817
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 818
    .line 819
    .line 820
    move-result-object v4

    .line 821
    check-cast v4, Lywy;

    .line 822
    .line 823
    move-object v5, v3

    .line 824
    check-cast v5, Ljad;

    .line 825
    .line 826
    iget-object v6, v5, Ljad;->b:Landroid/content/Context;

    .line 827
    .line 828
    move-object v7, v9

    .line 829
    check-cast v7, Ljava/util/Locale;

    .line 830
    .line 831
    check-cast v1, Ljava/lang/String;

    .line 832
    .line 833
    move-object v8, v10

    .line 834
    check-cast v8, Ljqu;

    .line 835
    .line 836
    invoke-static {v6, v7, v1, v4, v8}, Ljaj;->e(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Lywy;Ljqu;)Lywy;

    .line 837
    .line 838
    .line 839
    move-result-object v4

    .line 840
    iget-object v11, v4, Lywy;->b:Laaxu;

    .line 841
    .line 842
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 843
    .line 844
    .line 845
    move-result v11

    .line 846
    if-eqz v11, :cond_12

    .line 847
    .line 848
    invoke-static {v4}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 849
    .line 850
    .line 851
    move-result-object v1

    .line 852
    goto :goto_6

    .line 853
    :cond_12
    invoke-static {v6}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 854
    .line 855
    .line 856
    move-result-object v11

    .line 857
    const-class v12, Ljeo;

    .line 858
    .line 859
    invoke-virtual {v11, v12}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 860
    .line 861
    .line 862
    move-result-object v11

    .line 863
    check-cast v11, Ljeo;

    .line 864
    .line 865
    if-nez v11, :cond_13

    .line 866
    .line 867
    invoke-static {v4}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 868
    .line 869
    .line 870
    move-result-object v1

    .line 871
    goto :goto_6

    .line 872
    :cond_13
    invoke-static {v6, v7, v1, v8}, Ljwl;->c(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Ljqu;)Lorm;

    .line 873
    .line 874
    .line 875
    move-result-object v1

    .line 876
    new-instance v6, Lgaa;

    .line 877
    .line 878
    move-object v8, v11

    .line 879
    const/4 v11, 0x5

    .line 880
    const/4 v12, 0x0

    .line 881
    move-object v7, v4

    .line 882
    invoke-direct/range {v6 .. v12}, Lgaa;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 883
    .line 884
    .line 885
    iget-object v4, v5, Ljad;->e:Lycf;

    .line 886
    .line 887
    invoke-virtual {v1, v6, v4}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 888
    .line 889
    .line 890
    move-result-object v1

    .line 891
    :goto_6
    iget-object v4, v0, Ljab;->f:Ljava/lang/Object;

    .line 892
    .line 893
    iget-object v0, v0, Ljab;->e:Ljava/lang/Object;

    .line 894
    .line 895
    new-instance v6, Lfnx;

    .line 896
    .line 897
    invoke-direct {v6, v3, v0, v4, v2}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 898
    .line 899
    .line 900
    iget-object v0, v5, Ljad;->d:Lycf;

    .line 901
    .line 902
    invoke-virtual {v1, v6, v0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 903
    .line 904
    .line 905
    move-result-object v0

    .line 906
    return-object v0
.end method
