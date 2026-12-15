.class public final synthetic Leqe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lfff;I)V
    .locals 0

    .line 1
    iput p2, p0, Leqe;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Leqe;->a:Ljava/lang/Object;

    .line 7
    .line 8
    const-string p1, "https://www.gstatic.com/android/keyboard/assets/00000001.mov"

    .line 9
    .line 10
    iput-object p1, p0, Leqe;->b:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p3, p0, Leqe;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Leqe;->a:Ljava/lang/Object;

    iput-object p2, p0, Leqe;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Leqe;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Leqe;->b:Ljava/lang/Object;

    iput-object p2, p0, Leqe;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 15

    .line 1
    iget v0, p0, Leqe;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x1

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Lfmf;

    .line 13
    .line 14
    iget-object v1, v0, Lfmf;->e:Lfmg;

    .line 15
    .line 16
    sget-object v2, Lfmg;->e:Lfmg;

    .line 17
    .line 18
    if-ne v1, v2, :cond_19

    .line 19
    .line 20
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-virtual {v0}, Lfmf;->a()Lflz;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-interface {v0, p0}, Lflz;->p(Ljava/lang/CharSequence;)V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :pswitch_0
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v0, Lflt;

    .line 33
    .line 34
    iget-object v1, v0, Lflt;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    sget-object v2, Lfmg;->d:Lfmg;

    .line 41
    .line 42
    if-ne v1, v2, :cond_19

    .line 43
    .line 44
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 45
    .line 46
    iget-object v0, v0, Lflt;->d:Lfmf;

    .line 47
    .line 48
    invoke-virtual {v0, p0, v4}, Lfmf;->d(Ljava/lang/CharSequence;Z)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_1
    sget-object v0, Lfkq;->a:Lxhg;

    .line 53
    .line 54
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 57
    .line 58
    invoke-virtual {v0, v4, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 63
    .line 64
    if-eqz v0, :cond_19

    .line 65
    .line 66
    monitor-enter p0

    .line 67
    :try_start_0
    move-object v0, p0

    .line 68
    check-cast v0, Ljava/io/ByteArrayOutputStream;

    .line 69
    .line 70
    invoke-virtual {v0}, Ljava/io/ByteArrayOutputStream;->reset()V

    .line 71
    .line 72
    .line 73
    monitor-exit p0

    .line 74
    return-void

    .line 75
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 76
    throw v0

    .line 77
    :catchall_0
    move-exception v0

    .line 78
    goto :goto_0

    .line 79
    :pswitch_2
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast v0, Lfjh;

    .line 82
    .line 83
    iget-object v1, v0, Lfjh;->e:Lkrm;

    .line 84
    .line 85
    if-eqz v1, :cond_0

    .line 86
    .line 87
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast p0, Lsna;

    .line 90
    .line 91
    invoke-virtual {v1, p0}, Lkrm;->c(Lsna;)V

    .line 92
    .line 93
    .line 94
    :cond_0
    invoke-virtual {v0}, Lfjh;->b()V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :pswitch_3
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast v0, Lfjh;

    .line 101
    .line 102
    iget-object v1, v0, Lfjh;->e:Lkrm;

    .line 103
    .line 104
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 105
    .line 106
    if-eqz v1, :cond_1

    .line 107
    .line 108
    move-object v2, p0

    .line 109
    check-cast v2, Lqge;

    .line 110
    .line 111
    invoke-virtual {v1, v2}, Lkrm;->d(Lqge;)V

    .line 112
    .line 113
    .line 114
    :cond_1
    check-cast p0, Lqge;

    .line 115
    .line 116
    iput-object p0, v0, Lfjh;->h:Lqge;

    .line 117
    .line 118
    return-void

    .line 119
    :pswitch_4
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 120
    .line 121
    check-cast v0, Ljava/lang/Boolean;

    .line 122
    .line 123
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 124
    .line 125
    .line 126
    move-result v0

    .line 127
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast p0, Lfjh;

    .line 130
    .line 131
    iget-object p0, p0, Lfjh;->c:Lsmo;

    .line 132
    .line 133
    check-cast p0, Lfmx;

    .line 134
    .line 135
    iget-object p0, p0, Lfmx;->a:Lflt;

    .line 136
    .line 137
    if-eqz v0, :cond_2

    .line 138
    .line 139
    sget-object v0, Lfmg;->b:Lfmg;

    .line 140
    .line 141
    invoke-virtual {p0, v0}, Lflt;->A(Lfmg;)V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :cond_2
    invoke-virtual {p0}, Lflt;->h()Lfmg;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    sget-object v1, Lfmg;->c:Lfmg;

    .line 150
    .line 151
    if-ne v0, v1, :cond_3

    .line 152
    .line 153
    sget-object v0, Lfmg;->d:Lfmg;

    .line 154
    .line 155
    invoke-virtual {p0, v0}, Lflt;->A(Lfmg;)V

    .line 156
    .line 157
    .line 158
    return-void

    .line 159
    :cond_3
    sget-object v1, Lfmg;->b:Lfmg;

    .line 160
    .line 161
    if-ne v0, v1, :cond_19

    .line 162
    .line 163
    sget-object v0, Lndf;->L:Lomh;

    .line 164
    .line 165
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast v0, Ljava/lang/Boolean;

    .line 170
    .line 171
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 172
    .line 173
    .line 174
    move-result v0

    .line 175
    if-eqz v0, :cond_4

    .line 176
    .line 177
    sget-object v0, Lfmg;->d:Lfmg;

    .line 178
    .line 179
    goto :goto_1

    .line 180
    :cond_4
    sget-object v0, Lfmg;->a:Lfmg;

    .line 181
    .line 182
    :goto_1
    invoke-virtual {p0, v0}, Lflt;->A(Lfmg;)V

    .line 183
    .line 184
    .line 185
    return-void

    .line 186
    :pswitch_5
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast v0, Lfjh;

    .line 189
    .line 190
    iget-object v0, v0, Lfjh;->e:Lkrm;

    .line 191
    .line 192
    if-eqz v0, :cond_19

    .line 193
    .line 194
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast p0, Lsmj;

    .line 197
    .line 198
    invoke-virtual {v0, p0}, Lkrm;->f(Lsmj;)V

    .line 199
    .line 200
    .line 201
    return-void

    .line 202
    :pswitch_6
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 203
    .line 204
    check-cast v0, Lfiu;

    .line 205
    .line 206
    iget-object v1, v0, Lfiu;->c:Lflt;

    .line 207
    .line 208
    if-eqz v1, :cond_19

    .line 209
    .line 210
    invoke-virtual {v1}, Lflt;->h()Lfmg;

    .line 211
    .line 212
    .line 213
    move-result-object v1

    .line 214
    sget-object v2, Lfmg;->a:Lfmg;

    .line 215
    .line 216
    if-ne v1, v2, :cond_19

    .line 217
    .line 218
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast p0, Lfjh;

    .line 221
    .line 222
    invoke-virtual {v0, p0}, Lfiu;->B(Lfjh;)V

    .line 223
    .line 224
    .line 225
    return-void

    .line 226
    :pswitch_7
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 227
    .line 228
    check-cast v0, Lfhg;

    .line 229
    .line 230
    iget-object v0, v0, Lfhg;->g:Landroid/text/SpannableStringBuilder;

    .line 231
    .line 232
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 233
    .line 234
    invoke-virtual {v0, p0}, Landroid/text/SpannableStringBuilder;->removeSpan(Ljava/lang/Object;)V

    .line 235
    .line 236
    .line 237
    return-void

    .line 238
    :pswitch_8
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 239
    .line 240
    invoke-static {}, Lfgp;->e()Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    check-cast v0, Lfgm;

    .line 245
    .line 246
    iget-object v0, v0, Lfgm;->b:Lfgp;

    .line 247
    .line 248
    iget-object v4, v0, Lfgp;->l:Lvjf;

    .line 249
    .line 250
    iget-object v4, v4, Lvjf;->f:Lviq;

    .line 251
    .line 252
    invoke-virtual {v4}, Lviq;->d()V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v4, v1}, Lviq;->h(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v0}, Lfgp;->h()V

    .line 259
    .line 260
    .line 261
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 262
    .line 263
    if-eqz p0, :cond_5

    .line 264
    .line 265
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 266
    .line 267
    const/16 v4, 0x1f

    .line 268
    .line 269
    if-lt v1, v4, :cond_5

    .line 270
    .line 271
    check-cast p0, Landroid/view/TextureView;

    .line 272
    .line 273
    invoke-static {p0, v2}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/TextureView;Landroid/graphics/RenderEffect;)V

    .line 274
    .line 275
    .line 276
    :cond_5
    iget-object p0, v0, Lfgp;->G:Lfgn;

    .line 277
    .line 278
    if-eqz p0, :cond_6

    .line 279
    .line 280
    const/4 v1, 0x0

    .line 281
    invoke-virtual {p0, v1}, Lfgn;->a(F)V

    .line 282
    .line 283
    .line 284
    :cond_6
    iget-object p0, v0, Lfgp;->A:Lcom/google/android/libraries/signlanguage/LandmarksRenderer;

    .line 285
    .line 286
    if-eqz p0, :cond_19

    .line 287
    .line 288
    invoke-virtual {p0, v3}, Lcom/google/android/libraries/signlanguage/LandmarksRenderer;->setVisibility(I)V

    .line 289
    .line 290
    .line 291
    return-void

    .line 292
    :pswitch_9
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast v0, Lfgp;

    .line 295
    .line 296
    iput-boolean v4, v0, Lfgp;->j:Z

    .line 297
    .line 298
    iget-object v1, v0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 299
    .line 300
    if-eqz v1, :cond_19

    .line 301
    .line 302
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->isShown()Z

    .line 303
    .line 304
    .line 305
    move-result v2

    .line 306
    if-eqz v2, :cond_19

    .line 307
    .line 308
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 309
    .line 310
    invoke-interface {p0}, Lqib;->b()V

    .line 311
    .line 312
    .line 313
    const p0, 0x7f0b0730

    .line 314
    .line 315
    .line 316
    invoke-virtual {v1, p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->findViewById(I)Landroid/view/View;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    const/16 v1, 0x8

    .line 321
    .line 322
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 323
    .line 324
    .line 325
    iget-object p0, v0, Lfgp;->h:Landroid/view/View;

    .line 326
    .line 327
    if-eqz p0, :cond_19

    .line 328
    .line 329
    iget-boolean v1, v0, Lfgp;->j:Z

    .line 330
    .line 331
    if-eqz v1, :cond_19

    .line 332
    .line 333
    invoke-virtual {v0}, Lfgp;->B()Z

    .line 334
    .line 335
    .line 336
    move-result v0

    .line 337
    if-nez v0, :cond_19

    .line 338
    .line 339
    const/4 v0, 0x4

    .line 340
    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V

    .line 341
    .line 342
    .line 343
    return-void

    .line 344
    :pswitch_a
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 345
    .line 346
    sget-object v1, Lnqi;->a:Lnqi;

    .line 347
    .line 348
    new-instance v2, Leqe;

    .line 349
    .line 350
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 351
    .line 352
    const/16 v3, 0xa

    .line 353
    .line 354
    invoke-direct {v2, p0, v0, v3}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 355
    .line 356
    .line 357
    invoke-interface {v1, v2}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 358
    .line 359
    .line 360
    return-void

    .line 361
    :pswitch_b
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 362
    .line 363
    move-object v1, v0

    .line 364
    check-cast v1, Lffr;

    .line 365
    .line 366
    invoke-virtual {v1}, Lffr;->E()Z

    .line 367
    .line 368
    .line 369
    move-result v2

    .line 370
    if-eqz v2, :cond_a

    .line 371
    .line 372
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 373
    .line 374
    invoke-static {}, Lrji;->c()Z

    .line 375
    .line 376
    .line 377
    move-result v2

    .line 378
    if-nez v2, :cond_7

    .line 379
    .line 380
    new-array v0, v3, [Ljava/lang/Object;

    .line 381
    .line 382
    check-cast p0, Landroid/content/Context;

    .line 383
    .line 384
    const v1, 0x7f140d3e

    .line 385
    .line 386
    .line 387
    invoke-static {p0, v4, v1, v0}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 388
    .line 389
    .line 390
    return-void

    .line 391
    :cond_7
    invoke-virtual {v1}, Lffr;->v()V

    .line 392
    .line 393
    .line 394
    check-cast p0, Landroid/content/Context;

    .line 395
    .line 396
    invoke-virtual {v1, p0}, Lffr;->u(Landroid/content/Context;)V

    .line 397
    .line 398
    .line 399
    iget-object p0, v1, Lffr;->f:Lfgp;

    .line 400
    .line 401
    iget-object v2, p0, Lfgp;->i:Landroid/view/inputmethod/EditorInfo;

    .line 402
    .line 403
    if-nez v2, :cond_9

    .line 404
    .line 405
    check-cast v0, Lojv;

    .line 406
    .line 407
    iget-object v2, v0, Lojv;->P:Landroid/view/inputmethod/EditorInfo;

    .line 408
    .line 409
    if-nez v2, :cond_8

    .line 410
    .line 411
    invoke-virtual {v0}, Lojv;->ah()Z

    .line 412
    .line 413
    .line 414
    move-result v3

    .line 415
    if-nez v3, :cond_8

    .line 416
    .line 417
    invoke-virtual {v0}, Lojv;->aj()Loki;

    .line 418
    .line 419
    .line 420
    move-result-object v0

    .line 421
    invoke-virtual {v0}, Loki;->o()Landroid/view/inputmethod/EditorInfo;

    .line 422
    .line 423
    .line 424
    move-result-object v2

    .line 425
    :cond_8
    if-eqz v2, :cond_9

    .line 426
    .line 427
    invoke-virtual {p0, v2, v4}, Lfgp;->k(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 428
    .line 429
    .line 430
    :cond_9
    iget-object v0, v1, Lffr;->q:Landroid/view/inputmethod/CursorAnchorInfo;

    .line 431
    .line 432
    invoke-virtual {p0, v0}, Lfgp;->l(Landroid/view/inputmethod/CursorAnchorInfo;)V

    .line 433
    .line 434
    .line 435
    invoke-virtual {p0, v4}, Lfgp;->q(Z)V

    .line 436
    .line 437
    .line 438
    return-void

    .line 439
    :cond_a
    iput-boolean v4, v1, Lffr;->m:Z

    .line 440
    .line 441
    iput-boolean v3, v1, Lffr;->o:Z

    .line 442
    .line 443
    iget-object p0, v1, Lffr;->g:Landroid/content/Context;

    .line 444
    .line 445
    invoke-static {p0}, Lolo;->a(Landroid/content/Context;)Lolq;

    .line 446
    .line 447
    .line 448
    move-result-object p0

    .line 449
    iget-boolean v2, v1, Lffr;->D:Z

    .line 450
    .line 451
    if-nez v2, :cond_b

    .line 452
    .line 453
    sget-object v2, Lcom/google/android/libraries/inputmethod/staticflag/AllFlags;->SIGNBOARDMODULENAME:Ljava/lang/String;

    .line 454
    .line 455
    new-instance v5, Lfbg;

    .line 456
    .line 457
    const/4 v6, 0x5

    .line 458
    invoke-direct {v5, v0, v6}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 459
    .line 460
    .line 461
    new-instance v6, Lffl;

    .line 462
    .line 463
    invoke-direct {v6, v0, v4}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 464
    .line 465
    .line 466
    new-instance v4, Lffl;

    .line 467
    .line 468
    invoke-direct {v4, v0, v3}, Lffl;-><init>(Ljava/lang/Object;I)V

    .line 469
    .line 470
    .line 471
    invoke-interface {p0, v2, v5, v6, v4}, Lolq;->b(Ljava/lang/String;Ljava/util/function/Consumer;Ljava/lang/Runnable;Ljava/lang/Runnable;)V

    .line 472
    .line 473
    .line 474
    :cond_b
    invoke-virtual {v1}, Lffr;->v()V

    .line 475
    .line 476
    .line 477
    invoke-virtual {v1}, Lffr;->B()V

    .line 478
    .line 479
    .line 480
    return-void

    .line 481
    :pswitch_c
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 482
    .line 483
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 484
    .line 485
    :try_start_1
    check-cast v0, Ljava/lang/String;

    .line 486
    .line 487
    invoke-static {v0}, Ljava/net/URI;->create(Ljava/lang/String;)Ljava/net/URI;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    invoke-virtual {v0}, Ljava/net/URI;->toURL()Ljava/net/URL;

    .line 492
    .line 493
    .line 494
    move-result-object v0

    .line 495
    invoke-virtual {v0}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    .line 496
    .line 497
    .line 498
    move-result-object v0

    .line 499
    check-cast v0, Ljava/net/HttpURLConnection;

    .line 500
    .line 501
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->connect()V

    .line 502
    .line 503
    .line 504
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/net/HttpURLConnection;)J

    .line 505
    .line 506
    .line 507
    move-result-wide v5

    .line 508
    move-object v2, p0

    .line 509
    check-cast v2, Lfff;

    .line 510
    .line 511
    iget-object v2, v2, Lfff;->b:Ljava/lang/Object;

    .line 512
    .line 513
    monitor-enter v2
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 514
    :try_start_2
    move-object v7, p0

    .line 515
    check-cast v7, Lfff;

    .line 516
    .line 517
    iput-wide v5, v7, Lfff;->e:J

    .line 518
    .line 519
    invoke-virtual {v2}, Ljava/lang/Object;->notifyAll()V

    .line 520
    .line 521
    .line 522
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_7

    .line 523
    :try_start_3
    invoke-virtual {v0}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    .line 524
    .line 525
    .line 526
    move-result-object v2
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_0

    .line 527
    :try_start_4
    const-string v0, "AES/CBC/PKCS5PADDING"

    .line 528
    .line 529
    invoke-static {v0}, Ljavax/crypto/Cipher;->getInstance(Ljava/lang/String;)Ljavax/crypto/Cipher;

    .line 530
    .line 531
    .line 532
    move-result-object v0

    .line 533
    new-instance v5, Ljavax/crypto/spec/SecretKeySpec;

    .line 534
    .line 535
    const-string v6, "GboardSignboardK"

    .line 536
    .line 537
    sget-object v7, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 538
    .line 539
    invoke-virtual {v6, v7}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 540
    .line 541
    .line 542
    move-result-object v6

    .line 543
    const-string v7, "AES"

    .line 544
    .line 545
    invoke-direct {v5, v6, v7}, Ljavax/crypto/spec/SecretKeySpec;-><init>([BLjava/lang/String;)V

    .line 546
    .line 547
    .line 548
    new-instance v6, Ljavax/crypto/spec/IvParameterSpec;

    .line 549
    .line 550
    const-string v7, "GboardSignboardI"

    .line 551
    .line 552
    sget-object v8, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 553
    .line 554
    invoke-virtual {v7, v8}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 555
    .line 556
    .line 557
    move-result-object v7

    .line 558
    invoke-direct {v6, v7}, Ljavax/crypto/spec/IvParameterSpec;-><init>([B)V

    .line 559
    .line 560
    .line 561
    invoke-virtual {v0, v1, v5, v6}, Ljavax/crypto/Cipher;->init(ILjava/security/Key;Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 562
    .line 563
    .line 564
    new-instance v1, Ljavax/crypto/CipherInputStream;

    .line 565
    .line 566
    invoke-direct {v1, v2, v0}, Ljavax/crypto/CipherInputStream;-><init>(Ljava/io/InputStream;Ljavax/crypto/Cipher;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 567
    .line 568
    .line 569
    const/16 v0, 0x1000

    .line 570
    .line 571
    :try_start_5
    new-array v0, v0, [B

    .line 572
    .line 573
    :goto_2
    invoke-virtual {v1, v0}, Ljavax/crypto/CipherInputStream;->read([B)I

    .line 574
    .line 575
    .line 576
    move-result v5

    .line 577
    const/4 v6, -0x1

    .line 578
    if-eq v5, v6, :cond_d

    .line 579
    .line 580
    move-object v6, p0

    .line 581
    check-cast v6, Lfff;

    .line 582
    .line 583
    iget-object v6, v6, Lfff;->b:Ljava/lang/Object;

    .line 584
    .line 585
    monitor-enter v6
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 586
    :try_start_6
    move-object v7, p0

    .line 587
    check-cast v7, Lfff;

    .line 588
    .line 589
    iget v7, v7, Lfff;->d:I

    .line 590
    .line 591
    add-int/2addr v7, v5

    .line 592
    move-object v8, p0

    .line 593
    check-cast v8, Lfff;

    .line 594
    .line 595
    iget-object v8, v8, Lfff;->c:[B

    .line 596
    .line 597
    array-length v8, v8

    .line 598
    if-le v7, v8, :cond_c

    .line 599
    .line 600
    shl-int/lit8 v8, v8, 0x1

    .line 601
    .line 602
    invoke-static {v8, v7}, Ljava/lang/Math;->max(II)I

    .line 603
    .line 604
    .line 605
    move-result v7

    .line 606
    new-array v7, v7, [B

    .line 607
    .line 608
    move-object v8, p0

    .line 609
    check-cast v8, Lfff;

    .line 610
    .line 611
    iget-object v8, v8, Lfff;->c:[B

    .line 612
    .line 613
    move-object v9, p0

    .line 614
    check-cast v9, Lfff;

    .line 615
    .line 616
    iget v9, v9, Lfff;->d:I

    .line 617
    .line 618
    invoke-static {v8, v3, v7, v3, v9}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 619
    .line 620
    .line 621
    move-object v8, p0

    .line 622
    check-cast v8, Lfff;

    .line 623
    .line 624
    iput-object v7, v8, Lfff;->c:[B

    .line 625
    .line 626
    :cond_c
    move-object v7, p0

    .line 627
    check-cast v7, Lfff;

    .line 628
    .line 629
    iget-object v7, v7, Lfff;->c:[B

    .line 630
    .line 631
    move-object v8, p0

    .line 632
    check-cast v8, Lfff;

    .line 633
    .line 634
    iget v8, v8, Lfff;->d:I

    .line 635
    .line 636
    invoke-static {v0, v3, v7, v8, v5}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 637
    .line 638
    .line 639
    move-object v7, p0

    .line 640
    check-cast v7, Lfff;

    .line 641
    .line 642
    iget v7, v7, Lfff;->d:I

    .line 643
    .line 644
    add-int/2addr v7, v5

    .line 645
    move-object v5, p0

    .line 646
    check-cast v5, Lfff;

    .line 647
    .line 648
    iput v7, v5, Lfff;->d:I

    .line 649
    .line 650
    invoke-virtual {v6}, Ljava/lang/Object;->notifyAll()V

    .line 651
    .line 652
    .line 653
    monitor-exit v6

    .line 654
    goto :goto_2

    .line 655
    :goto_3
    monitor-exit v6
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 656
    :try_start_7
    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 657
    :catchall_1
    move-exception v0

    .line 658
    goto :goto_3

    .line 659
    :cond_d
    :try_start_8
    invoke-virtual {v1}, Ljavax/crypto/CipherInputStream;->close()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 660
    .line 661
    .line 662
    if-eqz v2, :cond_e

    .line 663
    .line 664
    :try_start_9
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V

    .line 665
    .line 666
    .line 667
    :cond_e
    move-object v0, p0

    .line 668
    check-cast v0, Lfff;

    .line 669
    .line 670
    iget-object v1, v0, Lfff;->b:Ljava/lang/Object;

    .line 671
    .line 672
    monitor-enter v1
    :try_end_9
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_0

    .line 673
    :try_start_a
    move-object v0, p0

    .line 674
    check-cast v0, Lfff;

    .line 675
    .line 676
    iput-boolean v4, v0, Lfff;->f:Z

    .line 677
    .line 678
    move-object v0, p0

    .line 679
    check-cast v0, Lfff;

    .line 680
    .line 681
    iget v0, v0, Lfff;->d:I

    .line 682
    .line 683
    int-to-long v2, v0

    .line 684
    move-object v0, p0

    .line 685
    check-cast v0, Lfff;

    .line 686
    .line 687
    iput-wide v2, v0, Lfff;->e:J

    .line 688
    .line 689
    invoke-virtual {v1}, Ljava/lang/Object;->notifyAll()V

    .line 690
    .line 691
    .line 692
    monitor-exit v1

    .line 693
    return-void

    .line 694
    :goto_4
    monitor-exit v1
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 695
    :try_start_b
    throw v0
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_0

    .line 696
    :catchall_2
    move-exception v0

    .line 697
    goto :goto_4

    .line 698
    :catchall_3
    move-exception v0

    .line 699
    move-object v3, v0

    .line 700
    :try_start_c
    invoke-virtual {v1}, Ljavax/crypto/CipherInputStream;->close()V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 701
    .line 702
    .line 703
    goto :goto_5

    .line 704
    :catchall_4
    move-exception v0

    .line 705
    :try_start_d
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 706
    .line 707
    .line 708
    :goto_5
    throw v3
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 709
    :catchall_5
    move-exception v0

    .line 710
    move-object v1, v0

    .line 711
    if-eqz v2, :cond_f

    .line 712
    .line 713
    :try_start_e
    invoke-virtual {v2}, Ljava/io/InputStream;->close()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_6

    .line 714
    .line 715
    .line 716
    goto :goto_6

    .line 717
    :catchall_6
    move-exception v0

    .line 718
    :try_start_f
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 719
    .line 720
    .line 721
    :cond_f
    :goto_6
    throw v1
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_0

    .line 722
    :goto_7
    :try_start_10
    monitor-exit v2
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_7

    .line 723
    :try_start_11
    throw v0
    :try_end_11
    .catch Ljava/lang/Exception; {:try_start_11 .. :try_end_11} :catch_0

    .line 724
    :catchall_7
    move-exception v0

    .line 725
    goto :goto_7

    .line 726
    :catch_0
    move-exception v0

    .line 727
    move-object v1, p0

    .line 728
    check-cast v1, Lfff;

    .line 729
    .line 730
    iget-object v1, v1, Lfff;->b:Ljava/lang/Object;

    .line 731
    .line 732
    monitor-enter v1

    .line 733
    :try_start_12
    instance-of v2, v0, Ljava/io/IOException;

    .line 734
    .line 735
    if-eqz v2, :cond_10

    .line 736
    .line 737
    check-cast v0, Ljava/io/IOException;

    .line 738
    .line 739
    goto :goto_8

    .line 740
    :cond_10
    new-instance v2, Ljava/io/IOException;

    .line 741
    .line 742
    invoke-direct {v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/Throwable;)V

    .line 743
    .line 744
    .line 745
    move-object v0, v2

    .line 746
    :goto_8
    check-cast p0, Lfff;

    .line 747
    .line 748
    iput-object v0, p0, Lfff;->g:Ljava/io/IOException;

    .line 749
    .line 750
    invoke-virtual {v1}, Ljava/lang/Object;->notifyAll()V

    .line 751
    .line 752
    .line 753
    monitor-exit v1

    .line 754
    return-void

    .line 755
    :goto_9
    monitor-exit v1
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_8

    .line 756
    throw p0

    .line 757
    :catchall_8
    move-exception v0

    .line 758
    move-object p0, v0

    .line 759
    goto :goto_9

    .line 760
    :pswitch_d
    new-instance v0, Lga;

    .line 761
    .line 762
    iget-object v1, p0, Leqe;->b:Ljava/lang/Object;

    .line 763
    .line 764
    const/16 v3, 0xd

    .line 765
    .line 766
    invoke-direct {v0, v1, v3, v2}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 767
    .line 768
    .line 769
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 770
    .line 771
    check-cast p0, Landroid/view/View;

    .line 772
    .line 773
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 774
    .line 775
    .line 776
    return-void

    .line 777
    :pswitch_e
    new-instance v5, Ljava/util/LinkedHashSet;

    .line 778
    .line 779
    invoke-direct {v5}, Ljava/util/LinkedHashSet;-><init>()V

    .line 780
    .line 781
    .line 782
    new-instance v6, Ljava/util/LinkedHashSet;

    .line 783
    .line 784
    invoke-direct {v6}, Ljava/util/LinkedHashSet;-><init>()V

    .line 785
    .line 786
    .line 787
    new-instance v7, Ljava/util/LinkedHashSet;

    .line 788
    .line 789
    invoke-direct {v7}, Ljava/util/LinkedHashSet;-><init>()V

    .line 790
    .line 791
    .line 792
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 793
    .line 794
    :try_start_13
    check-cast v0, Landroid/content/Context;

    .line 795
    .line 796
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 797
    .line 798
    .line 799
    move-result-object v0

    .line 800
    const-class v1, Lsjz;

    .line 801
    .line 802
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 803
    .line 804
    .line 805
    move-result-object v0

    .line 806
    check-cast v0, Lsjz;

    .line 807
    .line 808
    if-eqz v0, :cond_11

    .line 809
    .line 810
    sget-object v1, Lsji;->u:Lsji;

    .line 811
    .line 812
    const-class v2, Lsic;

    .line 813
    .line 814
    invoke-interface {v0, v1, v2}, Lsjz;->d(Lsji;Ljava/lang/Class;)Laayi;

    .line 815
    .line 816
    .line 817
    move-result-object v0

    .line 818
    move-object v2, v0

    .line 819
    check-cast v2, Lsic;

    .line 820
    .line 821
    :cond_11
    if-eqz v2, :cond_14

    .line 822
    .line 823
    invoke-static {v2}, Lfhf;->b(Lsic;)Lwyx;

    .line 824
    .line 825
    .line 826
    move-result-object v0

    .line 827
    invoke-interface {v7, v0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 828
    .line 829
    .line 830
    invoke-static {v2}, Lfhf;->b(Lsic;)Lwyx;

    .line 831
    .line 832
    .line 833
    move-result-object v0

    .line 834
    invoke-interface {v5, v0}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 835
    .line 836
    .line 837
    iget-object v0, v2, Lsic;->d:Laaxu;

    .line 838
    .line 839
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 840
    .line 841
    .line 842
    move-result-object v0

    .line 843
    :goto_a
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 844
    .line 845
    .line 846
    move-result v1

    .line 847
    if-eqz v1, :cond_13

    .line 848
    .line 849
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 850
    .line 851
    .line 852
    move-result-object v1

    .line 853
    check-cast v1, Lsib;

    .line 854
    .line 855
    iget-object v3, v1, Lsib;->c:Ljava/lang/String;

    .line 856
    .line 857
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 858
    .line 859
    .line 860
    move-result v3

    .line 861
    if-nez v3, :cond_12

    .line 862
    .line 863
    iget-object v1, v1, Lsib;->c:Ljava/lang/String;

    .line 864
    .line 865
    invoke-interface {v5, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 866
    .line 867
    .line 868
    :cond_12
    goto :goto_a

    .line 869
    :cond_13
    iget-object v0, v2, Lsic;->b:Laaxu;

    .line 870
    .line 871
    invoke-static {v0, v5, v6}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aH(Ljava/util/List;Ljava/util/Set;Ljava/util/Set;)V

    .line 872
    .line 873
    .line 874
    iget-object v0, v2, Lsic;->e:Laaxu;

    .line 875
    .line 876
    invoke-static {v0, v5, v6}, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->aH(Ljava/util/List;Ljava/util/Set;Ljava/util/Set;)V
    :try_end_13
    .catch Ljava/lang/RuntimeException; {:try_start_13 .. :try_end_13} :catch_1

    .line 877
    .line 878
    .line 879
    goto :goto_b

    .line 880
    :catch_1
    move-exception v0

    .line 881
    move-object v14, v0

    .line 882
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->ak:Lxhg;

    .line 883
    .line 884
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 885
    .line 886
    .line 887
    move-result-object v8

    .line 888
    const-string v9, "Failed to read MuseStats"

    .line 889
    .line 890
    const-string v10, "com/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment"

    .line 891
    .line 892
    const-string v11, "loadWordsInBackground"

    .line 893
    .line 894
    const/16 v12, 0x142

    .line 895
    .line 896
    const-string v13, "VoiceCorrectionListFragment.java"

    .line 897
    .line 898
    invoke-static/range {v8 .. v14}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 899
    .line 900
    .line 901
    :cond_14
    :goto_b
    iget-object v4, p0, Leqe;->b:Ljava/lang/Object;

    .line 902
    .line 903
    sget-object p0, Lnqi;->a:Lnqi;

    .line 904
    .line 905
    new-instance v3, Lew;

    .line 906
    .line 907
    const/16 v8, 0xa

    .line 908
    .line 909
    const/4 v9, 0x0

    .line 910
    invoke-direct/range {v3 .. v9}, Lew;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 911
    .line 912
    .line 913
    invoke-interface {p0, v3}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 914
    .line 915
    .line 916
    return-void

    .line 917
    :pswitch_f
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 918
    .line 919
    check-cast v0, Lfdf;

    .line 920
    .line 921
    iget-object v0, v0, Lfdf;->a:Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;

    .line 922
    .line 923
    invoke-virtual {v0}, Lac;->E()Laf;

    .line 924
    .line 925
    .line 926
    move-result-object v0

    .line 927
    check-cast v0, Lney;

    .line 928
    .line 929
    new-instance v1, Lcom/google/android/apps/inputmethod/libs/nga/impl/preference/VoiceCommandsListFragment;

    .line 930
    .line 931
    invoke-direct {v1}, Lcom/google/android/apps/inputmethod/libs/nga/impl/preference/VoiceCommandsListFragment;-><init>()V

    .line 932
    .line 933
    .line 934
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 935
    .line 936
    check-cast p0, Ljcv;

    .line 937
    .line 938
    iget-object p0, p0, Ljcv;->a:Ljava/lang/Object;

    .line 939
    .line 940
    iput-object p0, v1, Lcom/google/android/apps/inputmethod/libs/nga/impl/preference/VoiceCommandsListFragment;->al:Litc;

    .line 941
    .line 942
    invoke-interface {v0, v1}, Lney;->I(Lac;)V

    .line 943
    .line 944
    .line 945
    return-void

    .line 946
    :pswitch_10
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 947
    .line 948
    check-cast v0, Lpqd;

    .line 949
    .line 950
    iget v0, v0, Lpqd;->a:I

    .line 951
    .line 952
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 953
    .line 954
    check-cast p0, Lcqa;

    .line 955
    .line 956
    invoke-virtual {p0, v0, v3}, Lcqa;->fk(IZ)V

    .line 957
    .line 958
    .line 959
    return-void

    .line 960
    :pswitch_11
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 961
    .line 962
    check-cast v0, Leya;

    .line 963
    .line 964
    iget-object v2, v0, Leya;->g:Lfas;

    .line 965
    .line 966
    if-eqz v2, :cond_19

    .line 967
    .line 968
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 969
    .line 970
    invoke-interface {v2, p0}, Lfas;->k(Ljava/util/List;)V

    .line 971
    .line 972
    .line 973
    iget-object p0, v0, Leya;->e:Lpnj;

    .line 974
    .line 975
    invoke-interface {p0}, Lpnj;->p()Z

    .line 976
    .line 977
    .line 978
    move-result v2

    .line 979
    if-eqz v2, :cond_19

    .line 980
    .line 981
    iget-object v2, v0, Leya;->f:Lpop;

    .line 982
    .line 983
    iget-boolean v5, v0, Leya;->i:Z

    .line 984
    .line 985
    if-eq v4, v5, :cond_15

    .line 986
    .line 987
    move v5, v1

    .line 988
    goto :goto_c

    .line 989
    :cond_15
    move v5, v4

    .line 990
    :goto_c
    iget-boolean v6, v0, Leya;->j:Z

    .line 991
    .line 992
    invoke-virtual {v2, v5, v6}, Lpop;->i(IZ)V

    .line 993
    .line 994
    .line 995
    invoke-virtual {v2}, Lpop;->a()Landroid/view/View;

    .line 996
    .line 997
    .line 998
    move-result-object v2

    .line 999
    const v5, 0x7f0b05e9

    .line 1000
    .line 1001
    .line 1002
    invoke-virtual {v2, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 1003
    .line 1004
    .line 1005
    move-result-object v2

    .line 1006
    iget-boolean v5, v0, Leya;->k:Z

    .line 1007
    .line 1008
    instance-of v6, v2, Landroid/widget/TextView;

    .line 1009
    .line 1010
    if-eqz v6, :cond_17

    .line 1011
    .line 1012
    check-cast v2, Landroid/widget/TextView;

    .line 1013
    .line 1014
    invoke-virtual {v2}, Landroid/widget/TextView;->getPaintFlags()I

    .line 1015
    .line 1016
    .line 1017
    move-result v6

    .line 1018
    if-nez v5, :cond_16

    .line 1019
    .line 1020
    and-int/lit8 v6, v6, -0x11

    .line 1021
    .line 1022
    invoke-virtual {v2, v6}, Landroid/widget/TextView;->setPaintFlags(I)V

    .line 1023
    .line 1024
    .line 1025
    goto :goto_d

    .line 1026
    :cond_16
    or-int/lit8 v6, v6, 0x10

    .line 1027
    .line 1028
    invoke-virtual {v2, v6}, Landroid/widget/TextView;->setPaintFlags(I)V

    .line 1029
    .line 1030
    .line 1031
    :cond_17
    :goto_d
    iget-boolean v2, v0, Leya;->h:Z

    .line 1032
    .line 1033
    if-nez v2, :cond_19

    .line 1034
    .line 1035
    invoke-interface {p0}, Lpnj;->eO()Lpvz;

    .line 1036
    .line 1037
    .line 1038
    move-result-object v5

    .line 1039
    sget-object v6, Leya;->a:Lqgi;

    .line 1040
    .line 1041
    sget-object v9, Lpvy;->b:Lpvy;

    .line 1042
    .line 1043
    const/4 v10, 0x1

    .line 1044
    const/4 v11, 0x0

    .line 1045
    const v7, 0x7f0b00bb

    .line 1046
    .line 1047
    .line 1048
    const/4 v8, 0x0

    .line 1049
    invoke-interface/range {v5 .. v11}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 1050
    .line 1051
    .line 1052
    move-result v2

    .line 1053
    if-eqz v2, :cond_19

    .line 1054
    .line 1055
    invoke-interface {p0}, Lpnj;->eX()Lqhw;

    .line 1056
    .line 1057
    .line 1058
    move-result-object p0

    .line 1059
    sget-object v2, Lpee;->l:Lpee;

    .line 1060
    .line 1061
    iget-boolean v5, v0, Leya;->i:Z

    .line 1062
    .line 1063
    if-eqz v5, :cond_18

    .line 1064
    .line 1065
    sget-object v5, Ltqk;->b:Ltqk;

    .line 1066
    .line 1067
    goto :goto_e

    .line 1068
    :cond_18
    sget-object v5, Ltqk;->c:Ltqk;

    .line 1069
    .line 1070
    :goto_e
    invoke-static {v6}, Lpea;->d(Lqgi;)Lpdz;

    .line 1071
    .line 1072
    .line 1073
    move-result-object v6

    .line 1074
    new-array v1, v1, [Ljava/lang/Object;

    .line 1075
    .line 1076
    aput-object v5, v1, v3

    .line 1077
    .line 1078
    aput-object v6, v1, v4

    .line 1079
    .line 1080
    invoke-interface {p0, v2, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 1081
    .line 1082
    .line 1083
    iput-boolean v4, v0, Leya;->h:Z

    .line 1084
    .line 1085
    goto :goto_f

    .line 1086
    :pswitch_12
    iget-object v0, p0, Leqe;->a:Ljava/lang/Object;

    .line 1087
    .line 1088
    iget-object p0, p0, Leqe;->b:Ljava/lang/Object;

    .line 1089
    .line 1090
    check-cast p0, Leqb;

    .line 1091
    .line 1092
    check-cast v0, Leoz;

    .line 1093
    .line 1094
    invoke-virtual {p0, v0}, Leqb;->g(Leoz;)V

    .line 1095
    .line 1096
    .line 1097
    goto :goto_f

    .line 1098
    :pswitch_13
    iget-object v0, p0, Leqe;->b:Ljava/lang/Object;

    .line 1099
    .line 1100
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 1101
    .line 1102
    .line 1103
    move-result-object v0

    .line 1104
    check-cast v0, Ljava/lang/Throwable;

    .line 1105
    .line 1106
    iget-object p0, p0, Leqe;->a:Ljava/lang/Object;

    .line 1107
    .line 1108
    check-cast p0, Lbdi;

    .line 1109
    .line 1110
    invoke-virtual {p0, v0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 1111
    .line 1112
    .line 1113
    :cond_19
    :goto_f
    return-void

    .line 1114
    nop

    .line 1115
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
