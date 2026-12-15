.class public final synthetic Lpx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ladds;I)V
    .locals 0

    .line 1
    iput p2, p0, Lpx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpx;->b:Ljava/lang/Object;

    .line 7
    .line 8
    const-string p1, "Job.asListenableFuture"

    .line 9
    .line 10
    iput-object p1, p0, Lpx;->a:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p3, p0, Lpx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpx;->b:Ljava/lang/Object;

    iput-object p2, p0, Lpx;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Lpx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lpx;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 11

    .line 1
    iget v0, p0, Lpx;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x4

    .line 5
    const/16 v3, 0x8

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    move-object v7, p1

    .line 13
    new-instance p1, Ltis;

    .line 14
    .line 15
    invoke-direct {p1, v7, v4}, Ltis;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    sget-object v0, Lvkr;->a:Lvkr;

    .line 19
    .line 20
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Laaxb;

    .line 25
    .line 26
    sget-object v1, Lvkb;->a:Lvkb;

    .line 27
    .line 28
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    iget-object v6, p0, Lpx;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast v6, Ltit;

    .line 35
    .line 36
    iget-object v7, v6, Ltit;->b:Landroid/content/Context;

    .line 37
    .line 38
    invoke-virtual {v7}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v7

    .line 42
    invoke-virtual {v1}, Laawz;->O()V

    .line 43
    .line 44
    .line 45
    iget-object v8, v1, Laawz;->b:Laaxe;

    .line 46
    .line 47
    check-cast v8, Lvkb;

    .line 48
    .line 49
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    iget v9, v8, Lvkb;->b:I

    .line 53
    .line 54
    or-int/2addr v9, v5

    .line 55
    iput v9, v8, Lvkb;->b:I

    .line 56
    .line 57
    iput-object v7, v8, Lvkb;->c:Ljava/lang/String;

    .line 58
    .line 59
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    check-cast v1, Lvkb;

    .line 64
    .line 65
    invoke-virtual {v0}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object v7, v0, Laaxb;->b:Laaxe;

    .line 69
    .line 70
    check-cast v7, Lvkr;

    .line 71
    .line 72
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    iput-object v1, v7, Lvkr;->i:Lvkb;

    .line 76
    .line 77
    iget v1, v7, Lvkr;->b:I

    .line 78
    .line 79
    or-int/lit8 v1, v1, 0x10

    .line 80
    .line 81
    iput v1, v7, Lvkr;->b:I

    .line 82
    .line 83
    invoke-virtual {v0}, Laawz;->O()V

    .line 84
    .line 85
    .line 86
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 87
    .line 88
    check-cast v1, Lvkr;

    .line 89
    .line 90
    const/4 v7, 0x2

    .line 91
    iput v7, v1, Lvkr;->f:I

    .line 92
    .line 93
    iget v8, v1, Lvkr;->b:I

    .line 94
    .line 95
    or-int/2addr v8, v7

    .line 96
    iput v8, v1, Lvkr;->b:I

    .line 97
    .line 98
    invoke-virtual {v0}, Laawz;->O()V

    .line 99
    .line 100
    .line 101
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 102
    .line 103
    check-cast v1, Lvkr;

    .line 104
    .line 105
    iget-object p0, p0, Lpx;->b:Ljava/lang/Object;

    .line 106
    .line 107
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    iget v8, v1, Lvkr;->b:I

    .line 111
    .line 112
    or-int/2addr v8, v5

    .line 113
    iput v8, v1, Lvkr;->b:I

    .line 114
    .line 115
    move-object v8, p0

    .line 116
    check-cast v8, Ljava/lang/String;

    .line 117
    .line 118
    iput-object v8, v1, Lvkr;->e:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v0}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 124
    .line 125
    check-cast v1, Lvkr;

    .line 126
    .line 127
    iget v9, v1, Lvkr;->b:I

    .line 128
    .line 129
    or-int/2addr v9, v2

    .line 130
    iput v9, v1, Lvkr;->b:I

    .line 131
    .line 132
    iput-boolean v5, v1, Lvkr;->g:Z

    .line 133
    .line 134
    sget-object v1, Lvkl;->a:Lvkl;

    .line 135
    .line 136
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    invoke-virtual {v1}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object v9, v1, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast v9, Lvkl;

    .line 146
    .line 147
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    iget p0, v9, Lvkl;->b:I

    .line 151
    .line 152
    or-int/2addr p0, v5

    .line 153
    iput p0, v9, Lvkl;->b:I

    .line 154
    .line 155
    iput-object v8, v9, Lvkl;->c:Ljava/lang/String;

    .line 156
    .line 157
    invoke-virtual {v1}, Laawz;->O()V

    .line 158
    .line 159
    .line 160
    iget-object p0, v1, Laawz;->b:Laaxe;

    .line 161
    .line 162
    check-cast p0, Lvkl;

    .line 163
    .line 164
    iput v7, p0, Lvkl;->d:I

    .line 165
    .line 166
    iget v8, p0, Lvkl;->b:I

    .line 167
    .line 168
    or-int/2addr v8, v7

    .line 169
    iput v8, p0, Lvkl;->b:I

    .line 170
    .line 171
    invoke-virtual {v1}, Laawz;->O()V

    .line 172
    .line 173
    .line 174
    iget-object p0, v1, Laawz;->b:Laaxe;

    .line 175
    .line 176
    check-cast p0, Lvkl;

    .line 177
    .line 178
    iget v7, p0, Lvkl;->b:I

    .line 179
    .line 180
    or-int/2addr v7, v2

    .line 181
    iput v7, p0, Lvkl;->b:I

    .line 182
    .line 183
    iput-boolean v5, p0, Lvkl;->e:Z

    .line 184
    .line 185
    sget-object p0, Ltiq;->a:Lwyx;

    .line 186
    .line 187
    invoke-virtual {v1}, Laawz;->O()V

    .line 188
    .line 189
    .line 190
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 191
    .line 192
    check-cast v2, Lvkl;

    .line 193
    .line 194
    iget-object v5, v2, Lvkl;->f:Laaxl;

    .line 195
    .line 196
    invoke-interface {v5}, Laaxl;->c()Z

    .line 197
    .line 198
    .line 199
    move-result v7

    .line 200
    if-nez v7, :cond_1

    .line 201
    .line 202
    invoke-static {v5}, Laaxe;->C(Laaxl;)Laaxl;

    .line 203
    .line 204
    .line 205
    move-result-object v5

    .line 206
    iput-object v5, v2, Lvkl;->f:Laaxl;

    .line 207
    .line 208
    goto/16 :goto_0

    .line 209
    .line 210
    :pswitch_0
    iget-object v0, p0, Lpx;->b:Ljava/lang/Object;

    .line 211
    .line 212
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 213
    .line 214
    invoke-virtual {v0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    new-instance p1, Ljava/lang/StringBuilder;

    .line 218
    .line 219
    const-string v0, "Oration#"

    .line 220
    .line 221
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 225
    .line 226
    check-cast p0, Ltfx;

    .line 227
    .line 228
    iget-wide v0, p0, Ltfx;->g:J

    .line 229
    .line 230
    invoke-virtual {p1, v0, v1}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 231
    .line 232
    .line 233
    const-string p0, ".orationResponseStreamCompleted"

    .line 234
    .line 235
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 236
    .line 237
    .line 238
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object v1

    .line 242
    return-object v1

    .line 243
    :pswitch_1
    iget-object v0, p0, Lpx;->a:Ljava/lang/Object;

    .line 244
    .line 245
    check-cast v0, Lsqf;

    .line 246
    .line 247
    iput-object p1, v0, Lsqf;->n:Lbdi;

    .line 248
    .line 249
    new-instance p1, Ljava/lang/StringBuilder;

    .line 250
    .line 251
    const-string v0, "Dictation#"

    .line 252
    .line 253
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    iget-object p0, p0, Lpx;->b:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast p0, Ltjn;

    .line 259
    .line 260
    iget-object p0, p0, Ltjn;->g:Ljava/lang/String;

    .line 261
    .line 262
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 263
    .line 264
    .line 265
    const-string p0, " stopped future"

    .line 266
    .line 267
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 268
    .line 269
    .line 270
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 271
    .line 272
    .line 273
    move-result-object v1

    .line 274
    return-object v1

    .line 275
    :pswitch_2
    sget-object v0, Lirm;->a:Lxhg;

    .line 276
    .line 277
    iget-object v0, p0, Lpx;->b:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast v0, Landroid/speech/tts/TextToSpeech;

    .line 280
    .line 281
    const/high16 v1, 0x3f800000    # 1.0f

    .line 282
    .line 283
    invoke-virtual {v0, v1}, Landroid/speech/tts/TextToSpeech;->setSpeechRate(F)I

    .line 284
    .line 285
    .line 286
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 287
    .line 288
    new-instance v1, Lirk;

    .line 289
    .line 290
    check-cast p0, Landroid/content/Context;

    .line 291
    .line 292
    invoke-direct {v1, v0, p1, p0}, Lirk;-><init>(Landroid/speech/tts/TextToSpeech;Lbdi;Landroid/content/Context;)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v0, v1}, Landroid/speech/tts/TextToSpeech;->setOnUtteranceProgressListener(Landroid/speech/tts/UtteranceProgressListener;)I

    .line 296
    .line 297
    .line 298
    const-string v1, "create a new speakFuture"

    .line 299
    .line 300
    return-object v1

    .line 301
    :pswitch_3
    iget-object v0, p0, Lpx;->a:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;

    .line 304
    .line 305
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;->v:Likp;

    .line 306
    .line 307
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;->G:Lpac;

    .line 308
    .line 309
    invoke-static {v4, v2}, Lild;->a(Lpab;Likp;)Lilc;

    .line 310
    .line 311
    .line 312
    move-result-object v2

    .line 313
    iget-object v4, v2, Lilc;->a:Ljava/lang/String;

    .line 314
    .line 315
    iget-object v2, v2, Lilc;->b:Ljava/lang/String;

    .line 316
    .line 317
    new-instance v6, Lilm;

    .line 318
    .line 319
    invoke-direct {v6, v0, p1}, Lilm;-><init>(Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;Lbdi;)V

    .line 320
    .line 321
    .line 322
    sget-object p1, Lmla;->a:Lmla;

    .line 323
    .line 324
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 325
    .line 326
    .line 327
    move-result-object p1

    .line 328
    invoke-virtual {p1}, Laawz;->O()V

    .line 329
    .line 330
    .line 331
    iget-object v7, p1, Laawz;->b:Laaxe;

    .line 332
    .line 333
    check-cast v7, Lmla;

    .line 334
    .line 335
    const/4 v8, 0x5

    .line 336
    iput v8, v7, Lmla;->c:I

    .line 337
    .line 338
    iget v8, v7, Lmla;->b:I

    .line 339
    .line 340
    or-int/2addr v8, v5

    .line 341
    iput v8, v7, Lmla;->b:I

    .line 342
    .line 343
    sget-object v7, Lmlr;->a:Lmlr;

    .line 344
    .line 345
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 346
    .line 347
    .line 348
    move-result-object v7

    .line 349
    sget-object v8, Lmlp;->v:Lmlp;

    .line 350
    .line 351
    invoke-virtual {v7}, Laawz;->O()V

    .line 352
    .line 353
    .line 354
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 355
    .line 356
    check-cast v9, Lmlr;

    .line 357
    .line 358
    iget v8, v8, Lmlp;->x:I

    .line 359
    .line 360
    iput v8, v9, Lmlr;->c:I

    .line 361
    .line 362
    iget v8, v9, Lmlr;->b:I

    .line 363
    .line 364
    or-int/2addr v8, v5

    .line 365
    iput v8, v9, Lmlr;->b:I

    .line 366
    .line 367
    invoke-virtual {v7}, Laawz;->O()V

    .line 368
    .line 369
    .line 370
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 371
    .line 372
    check-cast v8, Lmlr;

    .line 373
    .line 374
    iget-object v9, v8, Lmlr;->h:Laaxu;

    .line 375
    .line 376
    invoke-interface {v9}, Laaxu;->c()Z

    .line 377
    .line 378
    .line 379
    move-result v10

    .line 380
    if-nez v10, :cond_0

    .line 381
    .line 382
    invoke-static {v9}, Laaxe;->E(Laaxu;)Laaxu;

    .line 383
    .line 384
    .line 385
    move-result-object v9

    .line 386
    iput-object v9, v8, Lmlr;->h:Laaxu;

    .line 387
    .line 388
    :cond_0
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;->u:Limz;

    .line 389
    .line 390
    iget-object p0, p0, Lpx;->b:Ljava/lang/Object;

    .line 391
    .line 392
    iget-object v8, v8, Lmlr;->h:Laaxu;

    .line 393
    .line 394
    invoke-static {p0, v8}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 395
    .line 396
    .line 397
    invoke-virtual {p1}, Laawz;->O()V

    .line 398
    .line 399
    .line 400
    iget-object p0, p1, Laawz;->b:Laaxe;

    .line 401
    .line 402
    check-cast p0, Lmla;

    .line 403
    .line 404
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 405
    .line 406
    .line 407
    move-result-object v7

    .line 408
    check-cast v7, Lmlr;

    .line 409
    .line 410
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    iput-object v7, p0, Lmla;->f:Lmlr;

    .line 414
    .line 415
    iget v7, p0, Lmla;->b:I

    .line 416
    .line 417
    or-int/2addr v7, v3

    .line 418
    iput v7, p0, Lmla;->b:I

    .line 419
    .line 420
    invoke-static {v5, v4, v2}, Limz;->w(ZLjava/lang/String;Ljava/lang/String;)Laawz;

    .line 421
    .line 422
    .line 423
    move-result-object p0

    .line 424
    invoke-virtual {p1}, Laawz;->O()V

    .line 425
    .line 426
    .line 427
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 428
    .line 429
    check-cast v2, Lmla;

    .line 430
    .line 431
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 432
    .line 433
    .line 434
    move-result-object p0

    .line 435
    check-cast p0, Lmkv;

    .line 436
    .line 437
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 438
    .line 439
    .line 440
    iput-object p0, v2, Lmla;->h:Lmkv;

    .line 441
    .line 442
    iget p0, v2, Lmla;->b:I

    .line 443
    .line 444
    or-int/lit8 p0, p0, 0x20

    .line 445
    .line 446
    iput p0, v2, Lmla;->b:I

    .line 447
    .line 448
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 449
    .line 450
    .line 451
    move-result-object p0

    .line 452
    check-cast p0, Lmla;

    .line 453
    .line 454
    invoke-virtual {v0, p0, v1, v6}, Limz;->e(Lmla;Lojj;Limv;)V

    .line 455
    .line 456
    .line 457
    const-string v1, "update-composition-future"

    .line 458
    .line 459
    return-object v1

    .line 460
    :pswitch_4
    new-instance v0, Lhzy;

    .line 461
    .line 462
    iget-object v5, p0, Lpx;->a:Ljava/lang/Object;

    .line 463
    .line 464
    invoke-direct {v0, v5, v3}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 465
    .line 466
    .line 467
    sget-object v1, Lnqi;->a:Lnqi;

    .line 468
    .line 469
    invoke-virtual {p1, v0, v1}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 470
    .line 471
    .line 472
    :try_start_0
    move-object v0, v5

    .line 473
    check-cast v0, Liea;

    .line 474
    .line 475
    iget-object v0, v0, Liea;->f:Lieb;

    .line 476
    .line 477
    move-object v1, v5

    .line 478
    check-cast v1, Liea;

    .line 479
    .line 480
    iget-object v1, v1, Liea;->a:Lidt;

    .line 481
    .line 482
    new-instance v6, Lped;

    .line 483
    .line 484
    iget-object v0, v0, Lieb;->a:Landroid/content/Context;

    .line 485
    .line 486
    new-instance v2, Lidu;

    .line 487
    .line 488
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 489
    .line 490
    .line 491
    new-instance v3, Lrig;

    .line 492
    .line 493
    invoke-direct {v3, v1}, Lrig;-><init>(Lpeb;)V

    .line 494
    .line 495
    .line 496
    invoke-direct {v6, v2, v3}, Lped;-><init>(Lpec;Lrig;)V

    .line 497
    .line 498
    .line 499
    move-object v2, v5

    .line 500
    check-cast v2, Liea;

    .line 501
    .line 502
    iput-object v6, v2, Liea;->c:Lped;

    .line 503
    .line 504
    new-instance v2, Lpea;

    .line 505
    .line 506
    move-object v3, v5

    .line 507
    check-cast v3, Liea;

    .line 508
    .line 509
    iget-object v3, v3, Liea;->b:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 510
    .line 511
    invoke-direct {v2, v0, v1, v3}, Lpea;-><init>(Landroid/content/Context;Lpeb;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)V

    .line 512
    .line 513
    .line 514
    invoke-virtual {v6, v2}, Lped;->b(Lpea;)V

    .line 515
    .line 516
    .line 517
    invoke-virtual {v6}, Lped;->k()V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 518
    .line 519
    .line 520
    iget-object v7, p0, Lpx;->b:Ljava/lang/Object;

    .line 521
    .line 522
    move-object p0, v7

    .line 523
    check-cast p0, Lqge;

    .line 524
    .line 525
    move-object v0, v5

    .line 526
    check-cast v0, Liea;

    .line 527
    .line 528
    invoke-virtual {v0, v6, p0}, Liea;->a(Lped;Lqge;)Lycb;

    .line 529
    .line 530
    .line 531
    move-result-object v1

    .line 532
    new-instance v4, Lfnx;

    .line 533
    .line 534
    const/4 v8, 0x6

    .line 535
    const/4 v9, 0x0

    .line 536
    invoke-direct/range {v4 .. v9}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 537
    .line 538
    .line 539
    sget-object v2, Lnqi;->b:Lnqi;

    .line 540
    .line 541
    invoke-static {v1, v4, v2}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 542
    .line 543
    .line 544
    move-result-object v1

    .line 545
    iput-object v1, v0, Liea;->d:Lycb;

    .line 546
    .line 547
    new-instance v3, Lidz;

    .line 548
    .line 549
    invoke-direct {v3, v0, p0, p1}, Lidz;-><init>(Liea;Lqge;Lbdi;)V

    .line 550
    .line 551
    .line 552
    invoke-static {v1, v3, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 553
    .line 554
    .line 555
    const-string v1, "KeyboardPreviewRenderer.requestKeyboardPreview"

    .line 556
    .line 557
    return-object v1

    .line 558
    :catch_0
    move-exception v0

    .line 559
    move-object p0, v0

    .line 560
    check-cast v5, Liea;

    .line 561
    .line 562
    invoke-virtual {v5}, Liea;->b()V

    .line 563
    .line 564
    .line 565
    throw p0

    .line 566
    :pswitch_5
    iget-object v0, p0, Lpx;->a:Ljava/lang/Object;

    .line 567
    .line 568
    new-instance v1, Lfjy;

    .line 569
    .line 570
    invoke-direct {v1, p1, v0}, Lfjy;-><init>(Lbdi;Lepa;)V

    .line 571
    .line 572
    .line 573
    iget-object p0, p0, Lpx;->b:Ljava/lang/Object;

    .line 574
    .line 575
    check-cast p0, Lepi;

    .line 576
    .line 577
    invoke-interface {v0, p0, v1}, Lepa;->e(Lepi;Lepj;)Lycb;

    .line 578
    .line 579
    .line 580
    const-string v1, "RamblerLite LLM Download"

    .line 581
    .line 582
    return-object v1

    .line 583
    :pswitch_6
    iget-object v0, p0, Lpx;->b:Ljava/lang/Object;

    .line 584
    .line 585
    new-instance v3, Lens;

    .line 586
    .line 587
    move-object v4, v0

    .line 588
    check-cast v4, Leps;

    .line 589
    .line 590
    invoke-direct {v3, v4, p1}, Lens;-><init>(Leps;Lbdi;)V

    .line 591
    .line 592
    .line 593
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 594
    .line 595
    const-string v8, "Failed to prepare inference engine."

    .line 596
    .line 597
    :try_start_1
    check-cast p0, Lepr;

    .line 598
    .line 599
    iget-object p0, p0, Lepr;->a:Ljava/lang/Object;

    .line 600
    .line 601
    check-cast v0, Leps;

    .line 602
    .line 603
    invoke-virtual {v0, p0, v3}, Leps;->f(Ljava/lang/Object;Lens;)Lene;

    .line 604
    .line 605
    .line 606
    move-result-object p0
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 607
    new-instance v0, Ldsw;

    .line 608
    .line 609
    invoke-direct {v0, p0, v2}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 610
    .line 611
    .line 612
    iget-object p0, v4, Leps;->d:Lyce;

    .line 613
    .line 614
    invoke-virtual {p1, v0, p0}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 615
    .line 616
    .line 617
    const-string v1, "prepareInferenceEngineFuture"

    .line 618
    .line 619
    return-object v1

    .line 620
    :catch_1
    move-exception v0

    .line 621
    move-object p0, v0

    .line 622
    move-object v9, p0

    .line 623
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 624
    .line 625
    invoke-static {p0, v8, v9}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 626
    .line 627
    .line 628
    new-instance v5, Lepg;

    .line 629
    .line 630
    const/4 v7, 0x0

    .line 631
    const/4 v10, 0x0

    .line 632
    const/4 v6, 0x3

    .line 633
    invoke-direct/range {v5 .. v10}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 634
    .line 635
    .line 636
    invoke-virtual {p1, v5}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 637
    .line 638
    .line 639
    return-object v1

    .line 640
    :catch_2
    move-exception v0

    .line 641
    move-object p0, v0

    .line 642
    move-object v9, p0

    .line 643
    sget-object p0, Leps;->a:Ljava/lang/String;

    .line 644
    .line 645
    invoke-static {p0, v8, v9}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 646
    .line 647
    .line 648
    new-instance v5, Lepg;

    .line 649
    .line 650
    const/4 v7, 0x6

    .line 651
    const/4 v10, 0x0

    .line 652
    const/4 v6, 0x3

    .line 653
    invoke-direct/range {v5 .. v10}, Lepg;-><init>(IILjava/lang/String;Ljava/lang/Throwable;Lenu;)V

    .line 654
    .line 655
    .line 656
    invoke-virtual {p1, v5}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 657
    .line 658
    .line 659
    return-object v1

    .line 660
    :pswitch_7
    new-instance v6, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 661
    .line 662
    invoke-direct {v6, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 663
    .line 664
    .line 665
    new-instance v0, Lbzi;

    .line 666
    .line 667
    const/16 v1, 0xd

    .line 668
    .line 669
    invoke-direct {v0, v6, v1}, Lbzi;-><init>(Ljava/lang/Object;I)V

    .line 670
    .line 671
    .line 672
    sget-object v1, Lcvo;->a:Lcvo;

    .line 673
    .line 674
    invoke-virtual {p1, v0, v1}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 675
    .line 676
    .line 677
    iget-object v8, p0, Lpx;->b:Ljava/lang/Object;

    .line 678
    .line 679
    new-instance v5, Lpf;

    .line 680
    .line 681
    const/16 v9, 0x12

    .line 682
    .line 683
    const/4 v10, 0x0

    .line 684
    move-object v7, p1

    .line 685
    invoke-direct/range {v5 .. v10}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 686
    .line 687
    .line 688
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 689
    .line 690
    invoke-interface {p0, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 691
    .line 692
    .line 693
    sget-object v1, Lactx;->a:Lactx;

    .line 694
    .line 695
    return-object v1

    .line 696
    :pswitch_8
    move-object v7, p1

    .line 697
    const-string p1, "TextureViewImpl"

    .line 698
    .line 699
    const/4 v0, 0x3

    .line 700
    invoke-static {p1, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 701
    .line 702
    .line 703
    iget-object p1, p0, Lpx;->b:Ljava/lang/Object;

    .line 704
    .line 705
    check-cast p1, Lazc;

    .line 706
    .line 707
    iget-object v0, p1, Lazc;->g:Lanq;

    .line 708
    .line 709
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 710
    .line 711
    .line 712
    move-result-object v1

    .line 713
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 714
    .line 715
    .line 716
    new-instance v2, Lgw;

    .line 717
    .line 718
    invoke-direct {v2, v7, v3}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 719
    .line 720
    .line 721
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 722
    .line 723
    move-object v3, p0

    .line 724
    check-cast v3, Landroid/view/Surface;

    .line 725
    .line 726
    invoke-virtual {v0, v3, v1, v2}, Lanq;->c(Landroid/view/Surface;Ljava/util/concurrent/Executor;Lbmr;)V

    .line 727
    .line 728
    .line 729
    new-instance v0, Ljava/lang/StringBuilder;

    .line 730
    .line 731
    const-string v1, "provideSurface[request="

    .line 732
    .line 733
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 734
    .line 735
    .line 736
    iget-object p1, p1, Lazc;->g:Lanq;

    .line 737
    .line 738
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 739
    .line 740
    .line 741
    const-string p1, " surface="

    .line 742
    .line 743
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 744
    .line 745
    .line 746
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 747
    .line 748
    .line 749
    const/16 p0, 0x5d

    .line 750
    .line 751
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 752
    .line 753
    .line 754
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 755
    .line 756
    .line 757
    move-result-object v1

    .line 758
    return-object v1

    .line 759
    :pswitch_9
    move-object v7, p1

    .line 760
    iget-object p1, p0, Lpx;->a:Ljava/lang/Object;

    .line 761
    .line 762
    new-instance v0, Layn;

    .line 763
    .line 764
    invoke-direct {v0, v7, p1}, Layn;-><init>(Lbdi;Laks;)V

    .line 765
    .line 766
    .line 767
    iget-object p0, p0, Lpx;->b:Ljava/lang/Object;

    .line 768
    .line 769
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 770
    .line 771
    .line 772
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 773
    .line 774
    .line 775
    move-result-object p0

    .line 776
    invoke-interface {p1, p0, v0}, Laqd;->t(Ljava/util/concurrent/Executor;Laki;)V

    .line 777
    .line 778
    .line 779
    const-string v1, "waitForCaptureResult"

    .line 780
    .line 781
    return-object v1

    .line 782
    :pswitch_a
    move-object v7, p1

    .line 783
    sget p1, Lanq;->k:I

    .line 784
    .line 785
    iget-object p1, p0, Lpx;->b:Ljava/lang/Object;

    .line 786
    .line 787
    check-cast p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 788
    .line 789
    invoke-virtual {p1, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 790
    .line 791
    .line 792
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 793
    .line 794
    check-cast p0, Ljava/lang/String;

    .line 795
    .line 796
    const-string p1, "-Surface"

    .line 797
    .line 798
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 799
    .line 800
    .line 801
    move-result-object v1

    .line 802
    return-object v1

    .line 803
    :pswitch_b
    move-object v7, p1

    .line 804
    sget p1, Lanq;->k:I

    .line 805
    .line 806
    iget-object p1, p0, Lpx;->b:Ljava/lang/Object;

    .line 807
    .line 808
    check-cast p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 809
    .line 810
    invoke-virtual {p1, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 811
    .line 812
    .line 813
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 814
    .line 815
    check-cast p0, Ljava/lang/String;

    .line 816
    .line 817
    const-string p1, "-status"

    .line 818
    .line 819
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 820
    .line 821
    .line 822
    move-result-object v1

    .line 823
    return-object v1

    .line 824
    :pswitch_c
    move-object v7, p1

    .line 825
    sget p1, Lanq;->k:I

    .line 826
    .line 827
    iget-object p1, p0, Lpx;->b:Ljava/lang/Object;

    .line 828
    .line 829
    check-cast p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 830
    .line 831
    invoke-virtual {p1, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 832
    .line 833
    .line 834
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 835
    .line 836
    check-cast p0, Ljava/lang/String;

    .line 837
    .line 838
    const-string p1, "-cancellation"

    .line 839
    .line 840
    invoke-virtual {p0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 841
    .line 842
    .line 843
    move-result-object v1

    .line 844
    return-object v1

    .line 845
    :pswitch_d
    move-object v7, p1

    .line 846
    iget-object p1, p0, Lpx;->b:Ljava/lang/Object;

    .line 847
    .line 848
    check-cast p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 849
    .line 850
    invoke-virtual {p1, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 851
    .line 852
    .line 853
    new-instance p1, Ljava/lang/StringBuilder;

    .line 854
    .line 855
    const-string v0, "SurfaceRequest-surface-recreation("

    .line 856
    .line 857
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 858
    .line 859
    .line 860
    iget-object p0, p0, Lpx;->a:Ljava/lang/Object;

    .line 861
    .line 862
    invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I

    .line 863
    .line 864
    .line 865
    move-result p0

    .line 866
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 867
    .line 868
    .line 869
    const/16 p0, 0x29

    .line 870
    .line 871
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 872
    .line 873
    .line 874
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 875
    .line 876
    .line 877
    move-result-object v1

    .line 878
    goto :goto_2

    .line 879
    :pswitch_e
    move-object v7, p1

    .line 880
    iget-object p1, p0, Lpx;->a:Ljava/lang/Object;

    .line 881
    .line 882
    iget-object p0, p0, Lpx;->b:Ljava/lang/Object;

    .line 883
    .line 884
    move-object v10, v7

    .line 885
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 886
    .line 887
    .line 888
    move-result-wide v6

    .line 889
    move-object v4, p0

    .line 890
    check-cast v4, Lala;

    .line 891
    .line 892
    iget-object v5, v4, Lala;->f:Ljava/util/concurrent/Executor;

    .line 893
    .line 894
    const/4 v8, 0x1

    .line 895
    move-object v9, p1

    .line 896
    check-cast v9, Landroid/content/Context;

    .line 897
    .line 898
    invoke-virtual/range {v4 .. v10}, Lala;->a(Ljava/util/concurrent/Executor;JILandroid/content/Context;Lbdi;)V

    .line 899
    .line 900
    .line 901
    const-string v1, "CameraX initInternal"

    .line 902
    .line 903
    goto :goto_2

    .line 904
    :pswitch_f
    move-object v7, p1

    .line 905
    new-instance p1, Ltc;

    .line 906
    .line 907
    invoke-direct {p1, v7, v5}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 908
    .line 909
    .line 910
    iget-object v0, p0, Lpx;->b:Ljava/lang/Object;

    .line 911
    .line 912
    invoke-interface {v0, p1}, Ladds;->z(Lacxs;)V

    .line 913
    .line 914
    .line 915
    iget-object v1, p0, Lpx;->a:Ljava/lang/Object;

    .line 916
    .line 917
    goto :goto_2

    .line 918
    :pswitch_10
    move-object v7, p1

    .line 919
    iget-object p1, p0, Lpx;->b:Ljava/lang/Object;

    .line 920
    .line 921
    new-instance v0, Lpw;

    .line 922
    .line 923
    invoke-direct {v0, v7, p1, v4}, Lpw;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 924
    .line 925
    .line 926
    invoke-interface {p1, v0}, Ladco;->z(Lacxs;)V

    .line 927
    .line 928
    .line 929
    iget-object v1, p0, Lpx;->a:Ljava/lang/Object;

    .line 930
    .line 931
    goto :goto_2

    .line 932
    :cond_1
    :goto_0
    invoke-virtual {p0, v4}, Lwyx;->E(I)Lxfp;

    .line 933
    .line 934
    .line 935
    move-result-object p0

    .line 936
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 937
    .line 938
    .line 939
    move-result v5

    .line 940
    if-eqz v5, :cond_2

    .line 941
    .line 942
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 943
    .line 944
    .line 945
    move-result-object v5

    .line 946
    check-cast v5, Labbm;

    .line 947
    .line 948
    iget-object v7, v2, Lvkl;->f:Laaxl;

    .line 949
    .line 950
    iget v5, v5, Labbm;->r:I

    .line 951
    .line 952
    invoke-interface {v7, v5}, Laaxl;->g(I)V

    .line 953
    .line 954
    .line 955
    goto :goto_1

    .line 956
    :cond_2
    iget-object p0, v6, Ltit;->d:Lvkh;

    .line 957
    .line 958
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 959
    .line 960
    .line 961
    move-result-object v1

    .line 962
    check-cast v1, Lvkl;

    .line 963
    .line 964
    invoke-virtual {v0}, Laawz;->O()V

    .line 965
    .line 966
    .line 967
    iget-object v2, v0, Laaxb;->b:Laaxe;

    .line 968
    .line 969
    check-cast v2, Lvkr;

    .line 970
    .line 971
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 972
    .line 973
    .line 974
    iput-object v1, v2, Lvkr;->d:Ljava/lang/Object;

    .line 975
    .line 976
    const/4 v1, 0x6

    .line 977
    iput v1, v2, Lvkr;->c:I

    .line 978
    .line 979
    invoke-virtual {v0}, Laawz;->O()V

    .line 980
    .line 981
    .line 982
    iget-object v1, v0, Laaxb;->b:Laaxe;

    .line 983
    .line 984
    check-cast v1, Lvkr;

    .line 985
    .line 986
    iget v2, v1, Lvkr;->b:I

    .line 987
    .line 988
    or-int/2addr v2, v3

    .line 989
    iput v2, v1, Lvkr;->b:I

    .line 990
    .line 991
    iput-boolean v4, v1, Lvkr;->h:Z

    .line 992
    .line 993
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 994
    .line 995
    .line 996
    move-result-object v0

    .line 997
    check-cast v0, Lvkr;

    .line 998
    .line 999
    invoke-virtual {p0, v0, p1}, Lvkh;->c(Lvkr;Lacsc;)V

    .line 1000
    .line 1001
    .line 1002
    const-string v1, "SbG requested LP download"

    .line 1003
    .line 1004
    :goto_2
    return-object v1

    .line 1005
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
