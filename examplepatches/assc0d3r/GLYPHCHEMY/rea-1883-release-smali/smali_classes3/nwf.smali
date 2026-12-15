.class public final synthetic Lnwf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p4, p0, Lnwf;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnwf;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnwf;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lnwf;->c:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p4, p0, Lnwf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnwf;->a:Ljava/lang/Object;

    iput-object p2, p0, Lnwf;->c:Ljava/lang/Object;

    iput-object p3, p0, Lnwf;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 14
    iput p4, p0, Lnwf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnwf;->c:Ljava/lang/Object;

    iput-object p2, p0, Lnwf;->b:Ljava/lang/Object;

    iput-object p3, p0, Lnwf;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 15
    iput p4, p0, Lnwf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnwf;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnwf;->c:Ljava/lang/Object;

    iput-object p3, p0, Lnwf;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lvhl;Lacxh;Lacxh;I)V
    .locals 0

    .line 16
    iput p4, p0, Lnwf;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnwf;->c:Ljava/lang/Object;

    iput-object p2, p0, Lnwf;->a:Ljava/lang/Object;

    iput-object p3, p0, Lnwf;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 21

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lnwf;->$cid:I

    .line 4
    .line 5
    const/high16 v2, 0x3f800000    # 1.0f

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    const-string v4, "SbgAsrRunner.java"

    .line 9
    .line 10
    const-string v6, "AsrSession.java"

    .line 11
    .line 12
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/sbg/SbgAsrRunner"

    .line 13
    .line 14
    const-string v8, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 15
    .line 16
    const/4 v9, 0x1

    .line 17
    packed-switch v1, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v0, Lvrb;

    .line 27
    .line 28
    check-cast v2, Labup;

    .line 29
    .line 30
    check-cast v1, Lvqp;

    .line 31
    .line 32
    invoke-virtual {v0, v2, v1}, Lvrb;->f(Labup;Lvqp;)V

    .line 33
    .line 34
    .line 35
    return-void

    .line 36
    :pswitch_0
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 37
    .line 38
    check-cast v1, Lvhl;

    .line 39
    .line 40
    iget-object v1, v1, Lvhl;->b:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 41
    .line 42
    invoke-virtual {v1}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->getAlpha()F

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    const/4 v4, 0x0

    .line 47
    cmpl-float v3, v3, v4

    .line 48
    .line 49
    if-lez v3, :cond_0

    .line 50
    .line 51
    iget-object v0, v0, Lnwf;->c:Ljava/lang/Object;

    .line 52
    .line 53
    sget-object v1, Lvhl;->a:Lj$/time/Duration;

    .line 54
    .line 55
    check-cast v0, Lmnh;

    .line 56
    .line 57
    invoke-virtual {v0, v2, v1}, Lmnh;->b(FLj$/time/Duration;)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :cond_0
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 62
    .line 63
    sget-object v2, Lvha;->a:Landroid/view/animation/PathInterpolator;

    .line 64
    .line 65
    sget-object v2, Lvha;->f:[F

    .line 66
    .line 67
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->r([F)V

    .line 68
    .line 69
    .line 70
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :pswitch_1
    sget-object v1, Lvha;->a:Landroid/view/animation/PathInterpolator;

    .line 75
    .line 76
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 77
    .line 78
    sget-object v2, Lvha;->f:[F

    .line 79
    .line 80
    check-cast v1, Lvhl;

    .line 81
    .line 82
    iget-object v1, v1, Lvhl;->b:Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;

    .line 83
    .line 84
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/search/p6glow/AssistantP6GlowView;->r([F)V

    .line 85
    .line 86
    .line 87
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 88
    .line 89
    invoke-interface {v1}, Lacxh;->a()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 93
    .line 94
    invoke-interface {v0}, Lacxh;->a()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :pswitch_2
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 99
    .line 100
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 101
    .line 102
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast v0, Lvbr;

    .line 105
    .line 106
    check-cast v1, Laccp;

    .line 107
    .line 108
    invoke-virtual {v0, v2, v1}, Lvbr;->a(Labso;Laccp;)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_3
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v1, Ltii;

    .line 115
    .line 116
    iget-boolean v2, v1, Ltii;->d:Z

    .line 117
    .line 118
    if-nez v2, :cond_16

    .line 119
    .line 120
    iget-object v2, v0, Lnwf;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast v2, Ltil;

    .line 123
    .line 124
    iget-object v5, v2, Ltil;->z:Ljava/util/concurrent/atomic/AtomicReference;

    .line 125
    .line 126
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v5

    .line 130
    check-cast v5, Ltij;

    .line 131
    .line 132
    sget-object v6, Ltij;->d:Ltij;

    .line 133
    .line 134
    invoke-virtual {v5, v6}, Ltij;->equals(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    const-string v6, "handlePartialRecognition"

    .line 139
    .line 140
    if-nez v5, :cond_1

    .line 141
    .line 142
    sget-object v0, Ltil;->a:Lxhg;

    .line 143
    .line 144
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    check-cast v0, Lxhd;

    .line 149
    .line 150
    const/16 v1, 0x4fa

    .line 151
    .line 152
    invoke-interface {v0, v7, v6, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Lxhd;

    .line 157
    .line 158
    const-string v1, "Ignored recognition result because session is already finished. [SD]"

    .line 159
    .line 160
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    return-void

    .line 164
    :cond_1
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 165
    .line 166
    new-instance v5, Lwrg;

    .line 167
    .line 168
    const-string v8, " "

    .line 169
    .line 170
    invoke-direct {v5, v8}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    new-instance v8, Lwre;

    .line 174
    .line 175
    invoke-direct {v8, v5, v5}, Lwre;-><init>(Lwrg;Lwrg;)V

    .line 176
    .line 177
    .line 178
    check-cast v0, Lvlh;

    .line 179
    .line 180
    iget-object v5, v0, Lvlh;->c:Ljava/lang/String;

    .line 181
    .line 182
    iget-object v10, v0, Lvlh;->d:Ljava/lang/String;

    .line 183
    .line 184
    const/4 v11, 0x0

    .line 185
    new-array v12, v11, [Ljava/lang/Object;

    .line 186
    .line 187
    invoke-virtual {v8, v5, v10, v12}, Lwrg;->g(Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v5

    .line 191
    invoke-static {v5}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 192
    .line 193
    .line 194
    move-result-object v5

    .line 195
    invoke-virtual {v2, v5, v9}, Ltil;->h(Lwyx;I)Lwyx;

    .line 196
    .line 197
    .line 198
    move-result-object v5

    .line 199
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 200
    .line 201
    .line 202
    move-result v8

    .line 203
    if-nez v8, :cond_8

    .line 204
    .line 205
    invoke-virtual {v5, v11}, Lwyx;->get(I)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v8

    .line 209
    check-cast v8, Ljava/lang/String;

    .line 210
    .line 211
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 212
    .line 213
    .line 214
    move-result v8

    .line 215
    if-nez v8, :cond_8

    .line 216
    .line 217
    invoke-virtual {v5, v11}, Lwyx;->get(I)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    check-cast v4, Ljava/lang/String;

    .line 222
    .line 223
    invoke-virtual {v4}, Ljava/lang/String;->isEmpty()Z

    .line 224
    .line 225
    .line 226
    move-result v6

    .line 227
    if-nez v6, :cond_6

    .line 228
    .line 229
    iput-boolean v11, v1, Ltii;->j:Z

    .line 230
    .line 231
    iget-object v6, v1, Ltii;->l:Ljava/lang/String;

    .line 232
    .line 233
    invoke-static {v4}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    invoke-static {v6}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 237
    .line 238
    .line 239
    invoke-interface {v4}, Ljava/lang/CharSequence;->length()I

    .line 240
    .line 241
    .line 242
    move-result v7

    .line 243
    invoke-interface {v6}, Ljava/lang/CharSequence;->length()I

    .line 244
    .line 245
    .line 246
    move-result v8

    .line 247
    invoke-static {v7, v8}, Ljava/lang/Math;->min(II)I

    .line 248
    .line 249
    .line 250
    move-result v7

    .line 251
    move v8, v11

    .line 252
    :goto_0
    if-ge v8, v7, :cond_2

    .line 253
    .line 254
    invoke-interface {v4, v8}, Ljava/lang/CharSequence;->charAt(I)C

    .line 255
    .line 256
    .line 257
    move-result v10

    .line 258
    invoke-interface {v6, v8}, Ljava/lang/CharSequence;->charAt(I)C

    .line 259
    .line 260
    .line 261
    move-result v12

    .line 262
    if-ne v10, v12, :cond_2

    .line 263
    .line 264
    add-int/lit8 v8, v8, 0x1

    .line 265
    .line 266
    goto :goto_0

    .line 267
    :cond_2
    add-int/lit8 v7, v8, -0x1

    .line 268
    .line 269
    invoke-static {v4, v7}, Lwcs;->bf(Ljava/lang/CharSequence;I)Z

    .line 270
    .line 271
    .line 272
    move-result v10

    .line 273
    if-nez v10, :cond_3

    .line 274
    .line 275
    invoke-static {v6, v7}, Lwcs;->bf(Ljava/lang/CharSequence;I)Z

    .line 276
    .line 277
    .line 278
    move-result v6

    .line 279
    if-eqz v6, :cond_4

    .line 280
    .line 281
    :cond_3
    move v8, v7

    .line 282
    :cond_4
    invoke-interface {v4, v11, v8}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 283
    .line 284
    .line 285
    move-result-object v6

    .line 286
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v6

    .line 290
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 291
    .line 292
    .line 293
    move-result v6

    .line 294
    if-lez v6, :cond_5

    .line 295
    .line 296
    iget v6, v1, Ltii;->k:I

    .line 297
    .line 298
    add-int/2addr v6, v9

    .line 299
    iput v6, v1, Ltii;->k:I

    .line 300
    .line 301
    goto :goto_1

    .line 302
    :cond_5
    iput v9, v1, Ltii;->k:I

    .line 303
    .line 304
    :goto_1
    iput-object v4, v1, Ltii;->l:Ljava/lang/String;

    .line 305
    .line 306
    :cond_6
    invoke-virtual {v2}, Ltil;->g()Z

    .line 307
    .line 308
    .line 309
    move-result v4

    .line 310
    if-eqz v4, :cond_7

    .line 311
    .line 312
    invoke-virtual {v5, v11}, Lwyx;->get(I)Ljava/lang/Object;

    .line 313
    .line 314
    .line 315
    :cond_7
    sget-object v4, Labib;->a:Labib;

    .line 316
    .line 317
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 318
    .line 319
    .line 320
    move-result-object v4

    .line 321
    invoke-virtual {v5, v11}, Lwyx;->get(I)Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    move-result-object v6

    .line 325
    check-cast v6, Ljava/lang/String;

    .line 326
    .line 327
    invoke-virtual {v4}, Laawz;->O()V

    .line 328
    .line 329
    .line 330
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 331
    .line 332
    check-cast v7, Labib;

    .line 333
    .line 334
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    iget v8, v7, Labib;->b:I

    .line 338
    .line 339
    or-int/2addr v8, v9

    .line 340
    iput v8, v7, Labib;->b:I

    .line 341
    .line 342
    iput-object v6, v7, Labib;->c:Ljava/lang/String;

    .line 343
    .line 344
    iget-object v0, v0, Lvlh;->b:Ljava/lang/String;

    .line 345
    .line 346
    invoke-virtual {v4}, Laawz;->O()V

    .line 347
    .line 348
    .line 349
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 350
    .line 351
    check-cast v6, Labib;

    .line 352
    .line 353
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    iget v7, v6, Labib;->b:I

    .line 357
    .line 358
    or-int/lit8 v7, v7, 0x8

    .line 359
    .line 360
    iput v7, v6, Labib;->b:I

    .line 361
    .line 362
    iput-object v0, v6, Labib;->f:Ljava/lang/String;

    .line 363
    .line 364
    invoke-virtual {v4}, Laawz;->O()V

    .line 365
    .line 366
    .line 367
    iget-object v0, v4, Laawz;->b:Laaxe;

    .line 368
    .line 369
    check-cast v0, Labib;

    .line 370
    .line 371
    iget v6, v0, Labib;->b:I

    .line 372
    .line 373
    or-int/2addr v6, v3

    .line 374
    iput v6, v0, Labib;->b:I

    .line 375
    .line 376
    iput-boolean v11, v0, Labib;->d:Z

    .line 377
    .line 378
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 379
    .line 380
    .line 381
    move-result-object v0

    .line 382
    check-cast v0, Labib;

    .line 383
    .line 384
    iget-object v1, v1, Ltii;->m:Lacjv;

    .line 385
    .line 386
    if-eqz v1, :cond_16

    .line 387
    .line 388
    sget-object v4, Lkxw;->a:Lkxw;

    .line 389
    .line 390
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 391
    .line 392
    .line 393
    move-result-object v4

    .line 394
    iget-object v2, v2, Ltil;->L:Labkn;

    .line 395
    .line 396
    invoke-virtual {v4}, Laawz;->O()V

    .line 397
    .line 398
    .line 399
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 400
    .line 401
    check-cast v6, Lkxw;

    .line 402
    .line 403
    iget v2, v2, Labkn;->f:I

    .line 404
    .line 405
    iput v2, v6, Lkxw;->f:I

    .line 406
    .line 407
    iget v2, v6, Lkxw;->b:I

    .line 408
    .line 409
    or-int/2addr v2, v3

    .line 410
    iput v2, v6, Lkxw;->b:I

    .line 411
    .line 412
    invoke-virtual {v4, v0}, Laawz;->aj(Labib;)V

    .line 413
    .line 414
    .line 415
    invoke-virtual {v4, v5}, Laawz;->ah(Ljava/lang/Iterable;)V

    .line 416
    .line 417
    .line 418
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    check-cast v0, Lkxw;

    .line 423
    .line 424
    invoke-virtual {v1, v0, v11}, Lacjv;->u(Lkxw;Z)V

    .line 425
    .line 426
    .line 427
    return-void

    .line 428
    :cond_8
    sget-object v0, Ltil;->a:Lxhg;

    .line 429
    .line 430
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 431
    .line 432
    .line 433
    move-result-object v0

    .line 434
    check-cast v0, Lxhd;

    .line 435
    .line 436
    const/16 v1, 0x504

    .line 437
    .line 438
    invoke-interface {v0, v7, v6, v1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 439
    .line 440
    .line 441
    move-result-object v0

    .line 442
    check-cast v0, Lxhd;

    .line 443
    .line 444
    const-string v1, "#handlePartialRecognition: ignoring empty recognition. [SD]"

    .line 445
    .line 446
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    return-void

    .line 450
    :pswitch_4
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 451
    .line 452
    check-cast v1, Ltii;

    .line 453
    .line 454
    iget-boolean v2, v1, Ltii;->d:Z

    .line 455
    .line 456
    if-nez v2, :cond_16

    .line 457
    .line 458
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 459
    .line 460
    check-cast v2, Lvlg;

    .line 461
    .line 462
    iget-object v10, v2, Lvlg;->b:Ljava/lang/String;

    .line 463
    .line 464
    iget v11, v2, Lvlg;->c:I

    .line 465
    .line 466
    invoke-static {v11}, Lvle;->b(I)Lvle;

    .line 467
    .line 468
    .line 469
    move-result-object v11

    .line 470
    if-nez v11, :cond_9

    .line 471
    .line 472
    sget-object v11, Lvle;->a:Lvle;

    .line 473
    .line 474
    :cond_9
    iget v12, v2, Lvlg;->d:I

    .line 475
    .line 476
    invoke-static {v12}, Lvlf;->b(I)Lvlf;

    .line 477
    .line 478
    .line 479
    move-result-object v12

    .line 480
    if-nez v12, :cond_a

    .line 481
    .line 482
    sget-object v12, Lvlf;->a:Lvlf;

    .line 483
    .line 484
    :cond_a
    iget v2, v2, Lvlg;->e:I

    .line 485
    .line 486
    invoke-static {v2}, La;->aC(I)I

    .line 487
    .line 488
    .line 489
    move-result v2

    .line 490
    if-nez v2, :cond_b

    .line 491
    .line 492
    move v2, v9

    .line 493
    :cond_b
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 494
    .line 495
    invoke-static {}, Ltih;->r()Laavh;

    .line 496
    .line 497
    .line 498
    move-result-object v13

    .line 499
    invoke-virtual {v13, v10}, Laavh;->k(Ljava/lang/String;)V

    .line 500
    .line 501
    .line 502
    iput-object v11, v13, Laavh;->a:Ljava/lang/Object;

    .line 503
    .line 504
    iput-object v12, v13, Laavh;->c:Ljava/lang/Object;

    .line 505
    .line 506
    invoke-virtual {v13}, Laavh;->j()Ltih;

    .line 507
    .line 508
    .line 509
    move-result-object v13

    .line 510
    check-cast v0, Ltil;

    .line 511
    .line 512
    iget-object v14, v0, Ltil;->F:Ljava/util/concurrent/atomic/AtomicReference;

    .line 513
    .line 514
    invoke-virtual {v14}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 515
    .line 516
    .line 517
    move-result-object v14

    .line 518
    check-cast v14, Ltic;

    .line 519
    .line 520
    if-eqz v14, :cond_16

    .line 521
    .line 522
    iget-object v1, v1, Ltii;->m:Lacjv;

    .line 523
    .line 524
    iget-boolean v14, v14, Ltic;->c:Z

    .line 525
    .line 526
    if-eqz v14, :cond_e

    .line 527
    .line 528
    invoke-static {}, Ltih;->r()Laavh;

    .line 529
    .line 530
    .line 531
    move-result-object v15

    .line 532
    invoke-virtual {v15}, Laavh;->j()Ltih;

    .line 533
    .line 534
    .line 535
    move-result-object v15

    .line 536
    invoke-virtual {v13, v15}, Ltih;->a(Ljava/lang/Object;)Z

    .line 537
    .line 538
    .line 539
    move-result v15

    .line 540
    if-nez v15, :cond_e

    .line 541
    .line 542
    iget-object v15, v0, Ltil;->I:Ltih;

    .line 543
    .line 544
    invoke-virtual {v13, v15}, Ltih;->a(Ljava/lang/Object;)Z

    .line 545
    .line 546
    .line 547
    move-result v15

    .line 548
    if-nez v15, :cond_e

    .line 549
    .line 550
    sget-object v15, Ltil;->a:Lxhg;

    .line 551
    .line 552
    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    .line 553
    .line 554
    .line 555
    move-result-object v16

    .line 556
    move-object/from16 v5, v16

    .line 557
    .line 558
    check-cast v5, Lxhd;

    .line 559
    .line 560
    const-string v3, "handleLangIdEvent"

    .line 561
    .line 562
    const/16 v9, 0x61a

    .line 563
    .line 564
    invoke-interface {v5, v7, v3, v9, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 565
    .line 566
    .line 567
    move-result-object v3

    .line 568
    check-cast v3, Lxhd;

    .line 569
    .line 570
    const-string v5, "handleLanguageDetectionResults %s [SD]"

    .line 571
    .line 572
    invoke-interface {v3, v5, v13}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 573
    .line 574
    .line 575
    iput-object v13, v0, Ltil;->I:Ltih;

    .line 576
    .line 577
    invoke-static {v10}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 578
    .line 579
    .line 580
    move-result-object v3

    .line 581
    invoke-static {v3}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 582
    .line 583
    .line 584
    move-result-object v3

    .line 585
    if-eqz v1, :cond_e

    .line 586
    .line 587
    invoke-virtual {v12}, Lvlf;->ordinal()I

    .line 588
    .line 589
    .line 590
    move-result v5

    .line 591
    const-string v9, "handleLanguageSwitchResult"

    .line 592
    .line 593
    const/4 v12, 0x1

    .line 594
    if-eq v5, v12, :cond_d

    .line 595
    .line 596
    const/4 v12, 0x2

    .line 597
    if-eq v5, v12, :cond_c

    .line 598
    .line 599
    const/4 v11, 0x3

    .line 600
    if-ne v5, v11, :cond_e

    .line 601
    .line 602
    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    .line 603
    .line 604
    .line 605
    move-result-object v5

    .line 606
    check-cast v5, Lxhd;

    .line 607
    .line 608
    const/16 v11, 0x646

    .line 609
    .line 610
    invoke-interface {v5, v7, v9, v11, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 611
    .line 612
    .line 613
    move-result-object v4

    .line 614
    check-cast v4, Lxhd;

    .line 615
    .line 616
    const-string v5, "Language switch to %s skipped, no model [SD]"

    .line 617
    .line 618
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 619
    .line 620
    .line 621
    sget-object v4, Ltfk;->a:Lxhg;

    .line 622
    .line 623
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 624
    .line 625
    .line 626
    move-result-object v4

    .line 627
    check-cast v4, Lxhd;

    .line 628
    .line 629
    const-string v5, "onLanguageSwitchNoModel"

    .line 630
    .line 631
    const/16 v7, 0x21c

    .line 632
    .line 633
    invoke-interface {v4, v8, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 634
    .line 635
    .line 636
    move-result-object v4

    .line 637
    check-cast v4, Lxhd;

    .line 638
    .line 639
    const-string v5, "onLanguageSwitchNoModel %s [SD]"

    .line 640
    .line 641
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 642
    .line 643
    .line 644
    iget-object v4, v1, Lacjv;->a:Ljava/lang/Object;

    .line 645
    .line 646
    check-cast v4, Ltfk;

    .line 647
    .line 648
    iget-object v5, v4, Ltfk;->e:Ltea;

    .line 649
    .line 650
    iget-object v4, v4, Ltfk;->j:Ljava/util/Locale;

    .line 651
    .line 652
    const-string v6, "NO_MODEL"

    .line 653
    .line 654
    invoke-interface {v5, v4, v3, v6}, Ltea;->i(Ljava/util/Locale;Ljava/util/Locale;Ljava/lang/String;)V

    .line 655
    .line 656
    .line 657
    goto :goto_2

    .line 658
    :cond_c
    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    .line 659
    .line 660
    .line 661
    move-result-object v5

    .line 662
    check-cast v5, Lxhd;

    .line 663
    .line 664
    const/16 v11, 0x642

    .line 665
    .line 666
    invoke-interface {v5, v7, v9, v11, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 667
    .line 668
    .line 669
    move-result-object v4

    .line 670
    check-cast v4, Lxhd;

    .line 671
    .line 672
    const-string v5, "Language switch to %s failed [SD]"

    .line 673
    .line 674
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 675
    .line 676
    .line 677
    sget-object v4, Ltfk;->a:Lxhg;

    .line 678
    .line 679
    invoke-virtual {v4}, Lxgw;->b()Lxhu;

    .line 680
    .line 681
    .line 682
    move-result-object v4

    .line 683
    check-cast v4, Lxhd;

    .line 684
    .line 685
    const-string v5, "onLanguageSwitchFailed"

    .line 686
    .line 687
    const/16 v7, 0x222

    .line 688
    .line 689
    invoke-interface {v4, v8, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 690
    .line 691
    .line 692
    move-result-object v4

    .line 693
    check-cast v4, Lxhd;

    .line 694
    .line 695
    const-string v5, "onLanguageSwitchFailed %s [SD]"

    .line 696
    .line 697
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 698
    .line 699
    .line 700
    iget-object v4, v1, Lacjv;->a:Ljava/lang/Object;

    .line 701
    .line 702
    check-cast v4, Ltfk;

    .line 703
    .line 704
    iget-object v5, v4, Ltfk;->e:Ltea;

    .line 705
    .line 706
    iget-object v4, v4, Ltfk;->j:Ljava/util/Locale;

    .line 707
    .line 708
    const-string v6, "UNKNOWN_FAILURE"

    .line 709
    .line 710
    invoke-interface {v5, v4, v3, v6}, Ltea;->i(Ljava/util/Locale;Ljava/util/Locale;Ljava/lang/String;)V

    .line 711
    .line 712
    .line 713
    goto :goto_2

    .line 714
    :cond_d
    invoke-virtual {v15}, Lxgw;->b()Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v5

    .line 718
    check-cast v5, Lxhd;

    .line 719
    .line 720
    const/16 v6, 0x63d

    .line 721
    .line 722
    invoke-interface {v5, v7, v9, v6, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 723
    .line 724
    .line 725
    move-result-object v4

    .line 726
    check-cast v4, Lxhd;

    .line 727
    .line 728
    const-string v5, "Language switch to %s succeeded [SD]"

    .line 729
    .line 730
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 731
    .line 732
    .line 733
    iget-object v4, v0, Ltil;->l:Ltea;

    .line 734
    .line 735
    invoke-interface {v4}, Ltea;->j()V

    .line 736
    .line 737
    .line 738
    invoke-virtual {v11}, Lvle;->name()Ljava/lang/String;

    .line 739
    .line 740
    .line 741
    move-result-object v18

    .line 742
    iget-object v4, v1, Lacjv;->a:Ljava/lang/Object;

    .line 743
    .line 744
    new-instance v15, Lnwf;

    .line 745
    .line 746
    const/16 v19, 0xd

    .line 747
    .line 748
    const/16 v20, 0x0

    .line 749
    .line 750
    move-object/from16 v16, v1

    .line 751
    .line 752
    move-object/from16 v17, v3

    .line 753
    .line 754
    invoke-direct/range {v15 .. v20}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 755
    .line 756
    .line 757
    check-cast v4, Ltfk;

    .line 758
    .line 759
    iget-object v3, v4, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 760
    .line 761
    invoke-interface {v3, v15}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 762
    .line 763
    .line 764
    :cond_e
    :goto_2
    if-eqz v14, :cond_16

    .line 765
    .line 766
    iget-boolean v3, v0, Ltil;->J:Z

    .line 767
    .line 768
    if-nez v3, :cond_16

    .line 769
    .line 770
    const/4 v3, 0x5

    .line 771
    if-ne v2, v3, :cond_16

    .line 772
    .line 773
    const/4 v12, 0x1

    .line 774
    iput-boolean v12, v0, Ltil;->J:Z

    .line 775
    .line 776
    invoke-static {v10}, Lvki;->aR(Ljava/lang/String;)Ljava/lang/String;

    .line 777
    .line 778
    .line 779
    move-result-object v0

    .line 780
    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 781
    .line 782
    .line 783
    move-result-object v0

    .line 784
    if-eqz v1, :cond_16

    .line 785
    .line 786
    new-instance v2, Lsqg;

    .line 787
    .line 788
    const/16 v3, 0x11

    .line 789
    .line 790
    const/4 v4, 0x0

    .line 791
    invoke-direct {v2, v1, v0, v3, v4}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 792
    .line 793
    .line 794
    iget-object v0, v1, Lacjv;->a:Ljava/lang/Object;

    .line 795
    .line 796
    check-cast v0, Ltfk;

    .line 797
    .line 798
    iget-object v0, v0, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 799
    .line 800
    invoke-interface {v0, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 801
    .line 802
    .line 803
    return-void

    .line 804
    :pswitch_5
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 805
    .line 806
    check-cast v1, Lacjv;

    .line 807
    .line 808
    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 809
    .line 810
    check-cast v1, Ltfk;

    .line 811
    .line 812
    invoke-virtual {v1}, Ltfk;->a()V

    .line 813
    .line 814
    .line 815
    iget-object v2, v1, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 816
    .line 817
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 818
    .line 819
    .line 820
    move-result v2

    .line 821
    const-string v3, "handleError"

    .line 822
    .line 823
    if-eqz v2, :cond_f

    .line 824
    .line 825
    sget-object v0, Ltfk;->a:Lxhg;

    .line 826
    .line 827
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 828
    .line 829
    .line 830
    move-result-object v0

    .line 831
    check-cast v0, Lxhd;

    .line 832
    .line 833
    const/16 v2, 0x2b2

    .line 834
    .line 835
    invoke-interface {v0, v8, v3, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 836
    .line 837
    .line 838
    move-result-object v0

    .line 839
    check-cast v0, Lxhd;

    .line 840
    .line 841
    iget-object v1, v1, Ltfk;->q:Ljava/lang/String;

    .line 842
    .line 843
    const-string v2, "%s stopped ignoring onError [SD]"

    .line 844
    .line 845
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 846
    .line 847
    .line 848
    return-void

    .line 849
    :cond_f
    iget-object v2, v0, Lnwf;->c:Ljava/lang/Object;

    .line 850
    .line 851
    iget-object v4, v1, Ltfk;->h:Lkxe;

    .line 852
    .line 853
    sget-object v5, Lkxe;->e:Lkxe;

    .line 854
    .line 855
    if-ne v4, v5, :cond_11

    .line 856
    .line 857
    iget-boolean v4, v1, Ltfk;->y:Z

    .line 858
    .line 859
    if-nez v4, :cond_11

    .line 860
    .line 861
    sget-object v4, Lspt;->e:Lspt;

    .line 862
    .line 863
    if-eq v2, v4, :cond_10

    .line 864
    .line 865
    sget-object v4, Lspt;->b:Lspt;

    .line 866
    .line 867
    if-ne v2, v4, :cond_11

    .line 868
    .line 869
    :cond_10
    iget-object v4, v1, Ltfk;->g:Ltad;

    .line 870
    .line 871
    invoke-interface {v4}, Ltad;->u()V

    .line 872
    .line 873
    .line 874
    :cond_11
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 875
    .line 876
    sget-object v4, Ltfk;->a:Lxhg;

    .line 877
    .line 878
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 879
    .line 880
    .line 881
    move-result-object v5

    .line 882
    check-cast v5, Lxhd;

    .line 883
    .line 884
    check-cast v0, Ljava/lang/Throwable;

    .line 885
    .line 886
    invoke-interface {v5, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 887
    .line 888
    .line 889
    move-result-object v5

    .line 890
    check-cast v5, Lxhd;

    .line 891
    .line 892
    const/16 v7, 0x2ba

    .line 893
    .line 894
    invoke-interface {v5, v8, v3, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 895
    .line 896
    .line 897
    move-result-object v5

    .line 898
    check-cast v5, Lxhd;

    .line 899
    .line 900
    iget-object v7, v1, Ltfk;->q:Ljava/lang/String;

    .line 901
    .line 902
    const-string v9, "ASR failed for %s because of %s, stopping Oration [SD]"

    .line 903
    .line 904
    invoke-interface {v5, v9, v7, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 905
    .line 906
    .line 907
    iget-object v5, v1, Ltfk;->o:Ljava/util/concurrent/atomic/AtomicReference;

    .line 908
    .line 909
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 910
    .line 911
    .line 912
    move-result-object v5

    .line 913
    check-cast v5, Lbdi;

    .line 914
    .line 915
    if-eqz v5, :cond_12

    .line 916
    .line 917
    new-instance v3, Ltfi;

    .line 918
    .line 919
    invoke-direct {v3, v1, v0}, Ltfi;-><init>(Ltfk;Ljava/lang/Throwable;)V

    .line 920
    .line 921
    .line 922
    invoke-virtual {v5, v3}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 923
    .line 924
    .line 925
    iget-object v0, v1, Ltfk;->b:Lspw;

    .line 926
    .line 927
    check-cast v2, Lspt;

    .line 928
    .line 929
    invoke-interface {v0, v2}, Lspw;->h(Lspt;)V

    .line 930
    .line 931
    .line 932
    return-void

    .line 933
    :cond_12
    sget-object v0, Lood;->a:Lood;

    .line 934
    .line 935
    invoke-virtual {v4, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 936
    .line 937
    .line 938
    move-result-object v0

    .line 939
    const/16 v1, 0x2c5

    .line 940
    .line 941
    invoke-interface {v0, v8, v3, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 942
    .line 943
    .line 944
    move-result-object v0

    .line 945
    check-cast v0, Lxhd;

    .line 946
    .line 947
    const-string v1, "onRecognizerStarted called after asrStartedCompleter was set to null [SD]"

    .line 948
    .line 949
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 950
    .line 951
    .line 952
    return-void

    .line 953
    :pswitch_6
    sget-object v1, Ltfk;->a:Lxhg;

    .line 954
    .line 955
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 956
    .line 957
    .line 958
    move-result-object v1

    .line 959
    check-cast v1, Lxhd;

    .line 960
    .line 961
    const-string v2, "onLanguageSwitch"

    .line 962
    .line 963
    const/16 v3, 0x20a

    .line 964
    .line 965
    invoke-interface {v1, v8, v2, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 966
    .line 967
    .line 968
    move-result-object v1

    .line 969
    check-cast v1, Lxhd;

    .line 970
    .line 971
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 972
    .line 973
    const-string v3, "onLanguageSwitch %s [SD]"

    .line 974
    .line 975
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 976
    .line 977
    .line 978
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 979
    .line 980
    check-cast v1, Lacjv;

    .line 981
    .line 982
    iget-object v1, v1, Lacjv;->a:Ljava/lang/Object;

    .line 983
    .line 984
    check-cast v1, Ltfk;

    .line 985
    .line 986
    iget-object v3, v1, Ltfk;->j:Ljava/util/Locale;

    .line 987
    .line 988
    iget-object v4, v1, Ltfk;->e:Ltea;

    .line 989
    .line 990
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 991
    .line 992
    check-cast v0, Ljava/lang/String;

    .line 993
    .line 994
    check-cast v2, Ljava/util/Locale;

    .line 995
    .line 996
    invoke-interface {v4, v3, v2, v0}, Ltea;->g(Ljava/util/Locale;Ljava/util/Locale;Ljava/lang/String;)V

    .line 997
    .line 998
    .line 999
    iget-object v0, v1, Ltfk;->b:Lspw;

    .line 1000
    .line 1001
    invoke-interface {v0, v2}, Lspw;->c(Ljava/util/Locale;)V

    .line 1002
    .line 1003
    .line 1004
    return-void

    .line 1005
    :pswitch_7
    sget-object v1, Lskh;->a:Lqpc;

    .line 1006
    .line 1007
    invoke-static {v1}, Lqpg;->f(Lqpc;)Z

    .line 1008
    .line 1009
    .line 1010
    move-result v2

    .line 1011
    iget-object v3, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1012
    .line 1013
    iget-object v4, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1014
    .line 1015
    if-eqz v2, :cond_13

    .line 1016
    .line 1017
    check-cast v4, Lskd;

    .line 1018
    .line 1019
    check-cast v3, Landroid/content/Context;

    .line 1020
    .line 1021
    invoke-virtual {v4, v3}, Lskd;->a(Landroid/content/Context;)V

    .line 1022
    .line 1023
    .line 1024
    return-void

    .line 1025
    :cond_13
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1026
    .line 1027
    const-string v2, "android.intent.action.USER_UNLOCKED"

    .line 1028
    .line 1029
    invoke-static {v0, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 1030
    .line 1031
    .line 1032
    move-result v0

    .line 1033
    if-eqz v0, :cond_16

    .line 1034
    .line 1035
    check-cast v3, Landroid/content/Context;

    .line 1036
    .line 1037
    const-class v0, Landroid/os/UserManager;

    .line 1038
    .line 1039
    invoke-virtual {v3, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 1040
    .line 1041
    .line 1042
    move-result-object v0

    .line 1043
    check-cast v0, Landroid/os/UserManager;

    .line 1044
    .line 1045
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/UserManager;)Z

    .line 1046
    .line 1047
    .line 1048
    move-result v0

    .line 1049
    if-eqz v0, :cond_14

    .line 1050
    .line 1051
    check-cast v4, Lskd;

    .line 1052
    .line 1053
    invoke-virtual {v4, v3}, Lskd;->a(Landroid/content/Context;)V

    .line 1054
    .line 1055
    .line 1056
    invoke-static {v1}, Lqpg;->g(Lqpc;)Z

    .line 1057
    .line 1058
    .line 1059
    return-void

    .line 1060
    :cond_14
    sget-object v0, Lskd;->a:Lxhg;

    .line 1061
    .line 1062
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 1063
    .line 1064
    .line 1065
    move-result-object v0

    .line 1066
    check-cast v0, Lxhd;

    .line 1067
    .line 1068
    const/16 v1, 0x79

    .line 1069
    .line 1070
    const-string v2, "UserUnlockMonitor.java"

    .line 1071
    .line 1072
    const-string v3, "com/google/android/libraries/inputmethod/userunlock/UserUnlockMonitor"

    .line 1073
    .line 1074
    const-string v4, "onReceive"

    .line 1075
    .line 1076
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1077
    .line 1078
    .line 1079
    move-result-object v0

    .line 1080
    check-cast v0, Lxhd;

    .line 1081
    .line 1082
    const-string v1, "Received ACTION_USER_UNLOCKED under locked or crypt keeper bounce state."

    .line 1083
    .line 1084
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1085
    .line 1086
    .line 1087
    return-void

    .line 1088
    :pswitch_8
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1089
    .line 1090
    check-cast v1, Lbdi;

    .line 1091
    .line 1092
    const/4 v4, 0x0

    .line 1093
    invoke-virtual {v1, v4}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 1094
    .line 1095
    .line 1096
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1097
    .line 1098
    check-cast v1, Lrye;

    .line 1099
    .line 1100
    iget-object v1, v1, Lrye;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 1101
    .line 1102
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1103
    .line 1104
    invoke-virtual {v1, v0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1105
    .line 1106
    .line 1107
    return-void

    .line 1108
    :pswitch_9
    iget-object v1, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1109
    .line 1110
    iget-object v2, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1111
    .line 1112
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1113
    .line 1114
    check-cast v0, Lqjf;

    .line 1115
    .line 1116
    check-cast v1, Lj$/time/Duration;

    .line 1117
    .line 1118
    invoke-virtual {v0, v2, v1}, Lqjf;->t(Lqif;Lj$/time/Duration;)V

    .line 1119
    .line 1120
    .line 1121
    return-void

    .line 1122
    :pswitch_a
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1123
    .line 1124
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1125
    .line 1126
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1127
    .line 1128
    check-cast v0, Lpmz;

    .line 1129
    .line 1130
    check-cast v2, [Landroid/content/Intent;

    .line 1131
    .line 1132
    check-cast v1, Landroid/os/Bundle;

    .line 1133
    .line 1134
    invoke-virtual {v0, v2, v1}, Lpmz;->b([Landroid/content/Intent;Landroid/os/Bundle;)V

    .line 1135
    .line 1136
    .line 1137
    return-void

    .line 1138
    :pswitch_b
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1139
    .line 1140
    iget-object v2, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1141
    .line 1142
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1143
    .line 1144
    check-cast v0, Lpmz;

    .line 1145
    .line 1146
    check-cast v2, Landroid/content/Intent;

    .line 1147
    .line 1148
    check-cast v1, Landroid/os/Bundle;

    .line 1149
    .line 1150
    invoke-virtual {v0, v2, v1}, Lpmz;->d(Landroid/content/Intent;Landroid/os/Bundle;)V

    .line 1151
    .line 1152
    .line 1153
    return-void

    .line 1154
    :pswitch_c
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1155
    .line 1156
    iget-object v2, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1157
    .line 1158
    iget-object v0, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1159
    .line 1160
    check-cast v0, Lpmw;

    .line 1161
    .line 1162
    check-cast v2, Landroid/content/Intent;

    .line 1163
    .line 1164
    check-cast v1, Landroid/os/Bundle;

    .line 1165
    .line 1166
    invoke-virtual {v0, v2, v1}, Lpmw;->X(Landroid/content/Intent;Landroid/os/Bundle;)V

    .line 1167
    .line 1168
    .line 1169
    return-void

    .line 1170
    :pswitch_d
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1171
    .line 1172
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1173
    .line 1174
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1175
    .line 1176
    check-cast v0, Lpmw;

    .line 1177
    .line 1178
    check-cast v2, [Landroid/content/Intent;

    .line 1179
    .line 1180
    check-cast v1, Landroid/os/Bundle;

    .line 1181
    .line 1182
    invoke-virtual {v0, v2, v1}, Lpmw;->V([Landroid/content/Intent;Landroid/os/Bundle;)V

    .line 1183
    .line 1184
    .line 1185
    return-void

    .line 1186
    :pswitch_e
    sget-object v1, Lpfp;->a:Lxhg;

    .line 1187
    .line 1188
    sget-object v1, Lpfu;->a:Lxhg;

    .line 1189
    .line 1190
    const-string v1, "InputConnectionUtil.performPrivateCommand"

    .line 1191
    .line 1192
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 1193
    .line 1194
    .line 1195
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1196
    .line 1197
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1198
    .line 1199
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1200
    .line 1201
    :try_start_0
    sget-object v3, Lpfu;->b:Locc;

    .line 1202
    .line 1203
    const-string v4, "performPrivateCommand(%s, <data>)"

    .line 1204
    .line 1205
    invoke-virtual {v3, v4, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1206
    .line 1207
    .line 1208
    check-cast v2, Ljava/lang/String;

    .line 1209
    .line 1210
    check-cast v1, Landroid/os/Bundle;

    .line 1211
    .line 1212
    invoke-interface {v0, v2, v1}, Landroid/view/inputmethod/InputConnection;->performPrivateCommand(Ljava/lang/String;Landroid/os/Bundle;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1213
    .line 1214
    .line 1215
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1216
    .line 1217
    .line 1218
    goto :goto_3

    .line 1219
    :catchall_0
    move-exception v0

    .line 1220
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1221
    .line 1222
    .line 1223
    throw v0

    .line 1224
    :pswitch_f
    sget-object v1, Lpfp;->a:Lxhg;

    .line 1225
    .line 1226
    sget-object v1, Lpfu;->a:Lxhg;

    .line 1227
    .line 1228
    const-string v1, "InputConnectionUtil.previewHandwritingGesture"

    .line 1229
    .line 1230
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 1231
    .line 1232
    .line 1233
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1234
    .line 1235
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1236
    .line 1237
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1238
    .line 1239
    :try_start_1
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 1240
    .line 1241
    const/16 v4, 0x22

    .line 1242
    .line 1243
    if-lt v3, v4, :cond_15

    .line 1244
    .line 1245
    sget-object v3, Lpfu;->b:Locc;

    .line 1246
    .line 1247
    const-string v4, "previewHandwritingGesture(gesture)"

    .line 1248
    .line 1249
    invoke-virtual {v3, v4}, Locc;->a(Ljava/lang/String;)V

    .line 1250
    .line 1251
    .line 1252
    invoke-static {v2}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/view/inputmethod/PreviewableHandwritingGesture;

    .line 1253
    .line 1254
    .line 1255
    move-result-object v2

    .line 1256
    check-cast v1, Landroid/os/CancellationSignal;

    .line 1257
    .line 1258
    invoke-static {v0, v2, v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/PreviewableHandwritingGesture;Landroid/os/CancellationSignal;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 1259
    .line 1260
    .line 1261
    :cond_15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1262
    .line 1263
    .line 1264
    goto :goto_3

    .line 1265
    :catchall_1
    move-exception v0

    .line 1266
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1267
    .line 1268
    .line 1269
    throw v0

    .line 1270
    :pswitch_10
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1271
    .line 1272
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1273
    .line 1274
    iget-object v0, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1275
    .line 1276
    check-cast v0, Lokc;

    .line 1277
    .line 1278
    check-cast v2, Ljava/lang/Class;

    .line 1279
    .line 1280
    invoke-virtual {v0, v2, v1}, Lokc;->l(Ljava/lang/Class;Lokk;)V

    .line 1281
    .line 1282
    .line 1283
    goto :goto_3

    .line 1284
    :pswitch_11
    iget-object v1, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1285
    .line 1286
    check-cast v1, Lyld;

    .line 1287
    .line 1288
    iget-object v1, v1, Lyld;->b:Ljava/lang/Object;

    .line 1289
    .line 1290
    iget-object v2, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1291
    .line 1292
    check-cast v2, Lnst;

    .line 1293
    .line 1294
    iget-object v2, v2, Lnst;->b:Lnss;

    .line 1295
    .line 1296
    iget-object v0, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1297
    .line 1298
    check-cast v0, Ljava/lang/Throwable;

    .line 1299
    .line 1300
    check-cast v1, Lnwi;

    .line 1301
    .line 1302
    invoke-virtual {v1, v0, v2}, Lnwi;->f(Ljava/lang/Throwable;Lnss;)V

    .line 1303
    .line 1304
    .line 1305
    goto :goto_3

    .line 1306
    :pswitch_12
    iget-object v1, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1307
    .line 1308
    check-cast v1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;

    .line 1309
    .line 1310
    const/4 v4, 0x0

    .line 1311
    iput-object v4, v1, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->h:Ljava/lang/Runnable;

    .line 1312
    .line 1313
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->setAlpha(F)V

    .line 1314
    .line 1315
    .line 1316
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1317
    .line 1318
    iget-object v0, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1319
    .line 1320
    check-cast v0, Landroid/animation/Animator;

    .line 1321
    .line 1322
    invoke-virtual {v1, v0, v2}, Lcom/google/android/libraries/inputmethod/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;->f(Landroid/animation/Animator;Ljava/lang/Runnable;)V

    .line 1323
    .line 1324
    .line 1325
    goto :goto_3

    .line 1326
    :pswitch_13
    iget-object v1, v0, Lnwf;->c:Ljava/lang/Object;

    .line 1327
    .line 1328
    iget-object v2, v0, Lnwf;->b:Ljava/lang/Object;

    .line 1329
    .line 1330
    iget-object v0, v0, Lnwf;->a:Ljava/lang/Object;

    .line 1331
    .line 1332
    check-cast v0, Lnwi;

    .line 1333
    .line 1334
    check-cast v2, Ljava/lang/Throwable;

    .line 1335
    .line 1336
    check-cast v1, Lnss;

    .line 1337
    .line 1338
    invoke-virtual {v0, v2, v1}, Lnwi;->f(Ljava/lang/Throwable;Lnss;)V

    .line 1339
    .line 1340
    .line 1341
    :cond_16
    :goto_3
    return-void

    .line 1342
    nop

    .line 1343
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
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
