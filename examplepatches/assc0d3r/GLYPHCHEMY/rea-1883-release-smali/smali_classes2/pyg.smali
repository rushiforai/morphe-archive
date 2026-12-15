.class public final synthetic Lpyg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lpyg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lpyg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lqmf;I[I)V
    .locals 0

    .line 13
    iput p2, p0, Lpyg;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lpyg;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lqmf;I[S)V
    .locals 0

    .line 1
    iput p2, p0, Lpyg;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lpyg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 10

    .line 1
    iget v0, p0, Lpyg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    move-object v0, p0

    .line 12
    check-cast v0, Lqpa;

    .line 13
    .line 14
    invoke-virtual {v0}, Lqpa;->u()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    invoke-virtual {v0}, Lqpa;->t()Z

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    check-cast p0, Lojv;

    .line 23
    .line 24
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-virtual {p0}, Loki;->B()Lqge;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    const/16 v5, 0x1a

    .line 33
    .line 34
    const/16 v6, 0x23

    .line 35
    .line 36
    if-eqz v4, :cond_6

    .line 37
    .line 38
    if-eqz v1, :cond_5

    .line 39
    .line 40
    sget-object v1, Lqge;->e:Lqge;

    .line 41
    .line 42
    if-ne p0, v1, :cond_6

    .line 43
    .line 44
    goto/16 :goto_3

    .line 45
    .line 46
    :pswitch_0
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 47
    .line 48
    invoke-interface {p0}, Ladrz;->a()V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :pswitch_1
    sget-object v0, Lcom/google/android/libraries/inputmethod/nativelib/NativeLibHelper;->a:Lqpc;

    .line 53
    .line 54
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Landroid/content/Context;

    .line 57
    .line 58
    invoke-static {p0}, Lskm;->a(Landroid/content/Context;)I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    new-instance v4, Ljava/lang/StringBuilder;

    .line 63
    .line 64
    const-string v5, "temp_lib_"

    .line 65
    .line 66
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    new-instance v4, Lumz;

    .line 81
    .line 82
    invoke-direct {v4, v0, v2, v1}, Lumz;-><init>(Ljava/lang/String;I[B)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p0, v4}, Ljava/io/File;->listFiles(Ljava/io/FileFilter;)[Ljava/io/File;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    if-eqz p0, :cond_d

    .line 90
    .line 91
    move v0, v3

    .line 92
    :goto_0
    array-length v1, p0

    .line 93
    if-ge v0, v1, :cond_d

    .line 94
    .line 95
    aget-object v1, p0, v0

    .line 96
    .line 97
    invoke-virtual {v1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    if-eqz v2, :cond_0

    .line 102
    .line 103
    move v4, v3

    .line 104
    :goto_1
    array-length v5, v2

    .line 105
    if-ge v4, v5, :cond_0

    .line 106
    .line 107
    aget-object v5, v2, v4

    .line 108
    .line 109
    invoke-virtual {v5}, Ljava/io/File;->delete()Z

    .line 110
    .line 111
    .line 112
    add-int/lit8 v4, v4, 0x1

    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_0
    invoke-virtual {v1}, Ljava/io/File;->delete()Z

    .line 116
    .line 117
    .line 118
    add-int/lit8 v0, v0, 0x1

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :pswitch_2
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 122
    .line 123
    check-cast p0, Lqmf;

    .line 124
    .line 125
    invoke-virtual {p0}, Lqmf;->z()V

    .line 126
    .line 127
    .line 128
    invoke-virtual {p0}, Lqmf;->h()Lmrd;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    invoke-interface {v0}, Lmrd;->w()Z

    .line 133
    .line 134
    .line 135
    move-result v0

    .line 136
    if-nez v0, :cond_d

    .line 137
    .line 138
    invoke-virtual {p0}, Lqmf;->h()Lmrd;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    iget-object p0, p0, Lqmf;->n:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 143
    .line 144
    invoke-interface {v0, p0}, Lmrd;->l(Landroid/view/View;)V

    .line 145
    .line 146
    .line 147
    return-void

    .line 148
    :pswitch_3
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast p0, Lqmf;

    .line 151
    .line 152
    iget-object v0, p0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 153
    .line 154
    if-eqz v0, :cond_d

    .line 155
    .line 156
    iget-object p0, p0, Lqmf;->s:Lqmg;

    .line 157
    .line 158
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 159
    .line 160
    .line 161
    move-result-object v0

    .line 162
    invoke-interface {p0, v0}, Lqmg;->k(Lqey;)V

    .line 163
    .line 164
    .line 165
    return-void

    .line 166
    :pswitch_4
    sget-object v0, Lqmf;->a:Lomh;

    .line 167
    .line 168
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Ljava/lang/ref/WeakReference;

    .line 171
    .line 172
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    check-cast p0, Landroid/view/View;

    .line 177
    .line 178
    if-eqz p0, :cond_d

    .line 179
    .line 180
    invoke-virtual {p0, v3}, Landroid/view/View;->setPressed(Z)V

    .line 181
    .line 182
    .line 183
    return-void

    .line 184
    :pswitch_5
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 185
    .line 186
    sget-object v0, Lqdz;->b:Lqdz;

    .line 187
    .line 188
    move-object v1, p0

    .line 189
    check-cast v1, Lqmf;

    .line 190
    .line 191
    invoke-virtual {v1, v0}, Lqmf;->l(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 192
    .line 193
    .line 194
    move-result-object v2

    .line 195
    if-eqz v2, :cond_d

    .line 196
    .line 197
    iget-object p0, v1, Lqmf;->s:Lqmg;

    .line 198
    .line 199
    check-cast p0, Lqmd;

    .line 200
    .line 201
    iget-object v3, p0, Lqmd;->d:Lqml;

    .line 202
    .line 203
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 204
    .line 205
    .line 206
    move-result-wide v6

    .line 207
    invoke-interface {v3}, Lqml;->n()V

    .line 208
    .line 209
    .line 210
    iget-boolean v5, v2, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->e:Z

    .line 211
    .line 212
    const/4 v4, 0x1

    .line 213
    const/high16 v8, -0x80000000

    .line 214
    .line 215
    const/4 v3, 0x0

    .line 216
    invoke-virtual/range {v1 .. v8}, Lqmf;->o(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;ZZZJI)V

    .line 217
    .line 218
    .line 219
    iget-object v2, v1, Lqmf;->j:Lqdz;

    .line 220
    .line 221
    if-ne v2, v0, :cond_1

    .line 222
    .line 223
    iget-object p0, p0, Lqmd;->o:Lqmh;

    .line 224
    .line 225
    invoke-virtual {p0}, Lqmh;->d()V

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :cond_1
    const-wide/16 v2, 0x0

    .line 230
    .line 231
    invoke-virtual {v1, v2, v3}, Lqmf;->F(J)V

    .line 232
    .line 233
    .line 234
    return-void

    .line 235
    :pswitch_6
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 236
    .line 237
    move-object v0, p0

    .line 238
    check-cast v0, Lqmf;

    .line 239
    .line 240
    invoke-virtual {v0}, Lqmf;->K()Z

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    if-eqz p0, :cond_d

    .line 245
    .line 246
    iget-object v1, v0, Lqmf;->o:Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 247
    .line 248
    iget-boolean p0, v1, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->f:Z

    .line 249
    .line 250
    if-eqz p0, :cond_d

    .line 251
    .line 252
    invoke-virtual {v0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    invoke-virtual {v0}, Lqmf;->g()J

    .line 257
    .line 258
    .line 259
    move-result-wide v3

    .line 260
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    .line 261
    .line 262
    .line 263
    move-result-wide v6

    .line 264
    const/4 v5, 0x1

    .line 265
    const/high16 v8, -0x80000000

    .line 266
    .line 267
    invoke-virtual/range {v0 .. v8}, Lqmf;->s(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;JZJI)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {v0}, Lqmf;->n()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    if-eqz p0, :cond_d

    .line 275
    .line 276
    iget-object v1, v0, Lqmf;->t:Lycf;

    .line 277
    .line 278
    iget-object v2, v0, Lqmf;->B:Ljava/lang/Runnable;

    .line 279
    .line 280
    iget p0, p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->p:I

    .line 281
    .line 282
    int-to-long v3, p0

    .line 283
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 284
    .line 285
    invoke-interface {v1, v2, v3, v4, p0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    iput-object p0, v0, Lqmf;->A:Lycb;

    .line 290
    .line 291
    return-void

    .line 292
    :pswitch_7
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast p0, Lqmf;

    .line 295
    .line 296
    iget-wide v0, p0, Lqmf;->z:J

    .line 297
    .line 298
    invoke-virtual {p0}, Lqmf;->r()V

    .line 299
    .line 300
    .line 301
    invoke-virtual {p0, v0, v1}, Lqmf;->u(J)V

    .line 302
    .line 303
    .line 304
    iget-boolean v0, p0, Lqmf;->m:Z

    .line 305
    .line 306
    if-eqz v0, :cond_d

    .line 307
    .line 308
    iput-boolean v3, p0, Lqmf;->m:Z

    .line 309
    .line 310
    iget-object v0, p0, Lqmf;->s:Lqmg;

    .line 311
    .line 312
    invoke-interface {v0, p0}, Lqmg;->j(Lqmf;)V

    .line 313
    .line 314
    .line 315
    return-void

    .line 316
    :pswitch_8
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 317
    .line 318
    check-cast p0, Lqkf;

    .line 319
    .line 320
    const-string v0, "MIC_TOOLTIP_SHOWED"

    .line 321
    .line 322
    invoke-virtual {p0, v0}, Lqkf;->e(Ljava/lang/String;)V

    .line 323
    .line 324
    .line 325
    return-void

    .line 326
    :pswitch_9
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 327
    .line 328
    instance-of v0, p0, Ljava/lang/RuntimeException;

    .line 329
    .line 330
    if-eqz v0, :cond_2

    .line 331
    .line 332
    check-cast p0, Ljava/lang/RuntimeException;

    .line 333
    .line 334
    throw p0

    .line 335
    :cond_2
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 336
    .line 337
    check-cast p0, Ljava/lang/Throwable;

    .line 338
    .line 339
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/Throwable;)V

    .line 340
    .line 341
    .line 342
    throw v0

    .line 343
    :pswitch_a
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 344
    .line 345
    check-cast p0, Lqdd;

    .line 346
    .line 347
    invoke-virtual {p0}, Lqdd;->c()V

    .line 348
    .line 349
    .line 350
    return-void

    .line 351
    :pswitch_b
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 352
    .line 353
    check-cast p0, Lqdd;

    .line 354
    .line 355
    invoke-virtual {p0}, Lqdd;->c()V

    .line 356
    .line 357
    .line 358
    return-void

    .line 359
    :pswitch_c
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast p0, Lqas;

    .line 362
    .line 363
    invoke-virtual {p0}, Lqas;->a()Landroid/os/Bundle;

    .line 364
    .line 365
    .line 366
    move-result-object v0

    .line 367
    invoke-virtual {p0, v0}, Lqas;->c(Landroid/os/Bundle;)V

    .line 368
    .line 369
    .line 370
    return-void

    .line 371
    :pswitch_d
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 372
    .line 373
    move-object v0, p0

    .line 374
    check-cast v0, Lqas;

    .line 375
    .line 376
    iget-object v2, v0, Lqas;->b:Landroid/content/Context;

    .line 377
    .line 378
    check-cast p0, Landroid/content/BroadcastReceiver;

    .line 379
    .line 380
    invoke-virtual {v2, p0}, Landroid/content/Context;->unregisterReceiver(Landroid/content/BroadcastReceiver;)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v0, v1}, Lqas;->c(Landroid/os/Bundle;)V

    .line 384
    .line 385
    .line 386
    return-void

    .line 387
    :pswitch_e
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 388
    .line 389
    check-cast p0, Lzfx;

    .line 390
    .line 391
    iget p0, p0, Lzfx;->aw:I

    .line 392
    .line 393
    invoke-static {p0, v2}, Lnrp;->x(IZ)V

    .line 394
    .line 395
    .line 396
    return-void

    .line 397
    :pswitch_f
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 398
    .line 399
    check-cast p0, Lzfx;

    .line 400
    .line 401
    iget p0, p0, Lzfx;->aw:I

    .line 402
    .line 403
    invoke-static {p0, v3}, Lnrp;->x(IZ)V

    .line 404
    .line 405
    .line 406
    return-void

    .line 407
    :pswitch_10
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 408
    .line 409
    check-cast p0, Lpyy;

    .line 410
    .line 411
    invoke-virtual {p0}, Lpyy;->getContext()Landroid/content/Context;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    check-cast v0, Lpzc;

    .line 416
    .line 417
    iget p0, p0, Lpyy;->a:I

    .line 418
    .line 419
    sget-object v1, Lpzc;->p:Landroid/util/SparseArray;

    .line 420
    .line 421
    invoke-virtual {v1, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 422
    .line 423
    .line 424
    move-result-object v1

    .line 425
    check-cast v1, Ljava/lang/String;

    .line 426
    .line 427
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 428
    .line 429
    .line 430
    move-result v4

    .line 431
    if-nez v4, :cond_3

    .line 432
    .line 433
    iget-object v4, v0, Lpzc;->q:Lqhw;

    .line 434
    .line 435
    sget-object v5, Lqit;->r:Lqit;

    .line 436
    .line 437
    new-array v6, v2, [Ljava/lang/Object;

    .line 438
    .line 439
    aput-object v1, v6, v3

    .line 440
    .line 441
    invoke-interface {v4, v5, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 442
    .line 443
    .line 444
    goto :goto_2

    .line 445
    :cond_3
    sget-object v1, Lpzc;->o:Lxhg;

    .line 446
    .line 447
    sget-object v3, Lood;->a:Lood;

    .line 448
    .line 449
    invoke-virtual {v1, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 450
    .line 451
    .line 452
    move-result-object v1

    .line 453
    const/16 v3, 0x1b0

    .line 454
    .line 455
    const-string v4, "FirstRunActivity.java"

    .line 456
    .line 457
    const-string v5, "com/google/android/libraries/inputmethod/launcher/firstrun/FirstRunActivity"

    .line 458
    .line 459
    const-string v6, "onSetupFinished"

    .line 460
    .line 461
    invoke-interface {v1, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 462
    .line 463
    .line 464
    move-result-object v1

    .line 465
    check-cast v1, Lxhd;

    .line 466
    .line 467
    invoke-static {p0}, Lslj;->k(I)Ljava/lang/String;

    .line 468
    .line 469
    .line 470
    move-result-object v3

    .line 471
    const-string v4, "PageId=%s (%s) doesn\'t have valid page name"

    .line 472
    .line 473
    invoke-interface {v1, v4, p0, v3}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 474
    .line 475
    .line 476
    :goto_2
    invoke-virtual {v0, p0}, Lpzc;->v(I)I

    .line 477
    .line 478
    .line 479
    move-result p0

    .line 480
    add-int/2addr p0, v2

    .line 481
    iget-object v1, v0, Lpzc;->w:[I

    .line 482
    .line 483
    array-length v1, v1

    .line 484
    if-ne p0, v1, :cond_4

    .line 485
    .line 486
    invoke-virtual {v0}, Lpzc;->finish()V

    .line 487
    .line 488
    .line 489
    return-void

    .line 490
    :cond_4
    invoke-virtual {v0, p0}, Lpzc;->x(I)V

    .line 491
    .line 492
    .line 493
    return-void

    .line 494
    :pswitch_11
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 495
    .line 496
    check-cast p0, Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;

    .line 497
    .line 498
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;->a()V

    .line 499
    .line 500
    .line 501
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/launcher/LauncherActivity;->c:Lqpd;

    .line 502
    .line 503
    goto :goto_6

    .line 504
    :pswitch_12
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 505
    .line 506
    check-cast p0, Lojv;

    .line 507
    .line 508
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 509
    .line 510
    .line 511
    move-result-object p0

    .line 512
    const/16 v0, -0x2714

    .line 513
    .line 514
    sget-object v1, Lqge;->b:Lqge;

    .line 515
    .line 516
    invoke-static {v0, v1}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 517
    .line 518
    .line 519
    move-result-object v0

    .line 520
    invoke-virtual {p0, v0}, Loki;->O(Lojj;)V

    .line 521
    .line 522
    .line 523
    goto :goto_6

    .line 524
    :pswitch_13
    sget v0, Lpyi;->a:I

    .line 525
    .line 526
    iget-object p0, p0, Lpyg;->a:Ljava/lang/Object;

    .line 527
    .line 528
    check-cast p0, Landroid/widget/AdapterView;

    .line 529
    .line 530
    invoke-virtual {p0, v3}, Landroid/widget/AdapterView;->setSelection(I)V

    .line 531
    .line 532
    .line 533
    goto :goto_6

    .line 534
    :cond_5
    :goto_3
    move p0, v6

    .line 535
    goto :goto_4

    .line 536
    :cond_6
    move p0, v5

    .line 537
    :goto_4
    iget-object v1, v0, Lqpa;->d:Lqhw;

    .line 538
    .line 539
    sget-object v4, Lqow;->c:Lqow;

    .line 540
    .line 541
    invoke-virtual {v0}, Lqpa;->e()I

    .line 542
    .line 543
    .line 544
    move-result v7

    .line 545
    const/4 v8, 0x3

    .line 546
    if-ne p0, v6, :cond_8

    .line 547
    .line 548
    const/4 v9, 0x2

    .line 549
    if-ne v7, v9, :cond_7

    .line 550
    .line 551
    move v8, v9

    .line 552
    goto :goto_5

    .line 553
    :cond_7
    if-ne v7, v8, :cond_a

    .line 554
    .line 555
    const/4 v8, 0x4

    .line 556
    goto :goto_5

    .line 557
    :cond_8
    if-ne v7, v2, :cond_9

    .line 558
    .line 559
    move v8, v2

    .line 560
    goto :goto_5

    .line 561
    :cond_9
    if-eq v7, v8, :cond_b

    .line 562
    .line 563
    :cond_a
    move v8, v3

    .line 564
    :cond_b
    :goto_5
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 565
    .line 566
    .line 567
    move-result-object v7

    .line 568
    new-array v2, v2, [Ljava/lang/Object;

    .line 569
    .line 570
    aput-object v7, v2, v3

    .line 571
    .line 572
    invoke-interface {v1, v4, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 573
    .line 574
    .line 575
    const v1, 0x7f140a71

    .line 576
    .line 577
    .line 578
    if-ne p0, v6, :cond_c

    .line 579
    .line 580
    iget-object p0, v0, Lqpa;->b:Landroid/content/Context;

    .line 581
    .line 582
    new-instance v2, Lrfu;

    .line 583
    .line 584
    invoke-direct {v2, v6}, Lrfu;-><init>(I)V

    .line 585
    .line 586
    .line 587
    iget-object v0, v0, Lqpa;->b:Landroid/content/Context;

    .line 588
    .line 589
    const v3, 0x7f1409d2

    .line 590
    .line 591
    .line 592
    filled-new-array {v1, v3}, [I

    .line 593
    .line 594
    .line 595
    move-result-object v1

    .line 596
    invoke-virtual {v2, v0, v1}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 597
    .line 598
    .line 599
    invoke-static {p0, v2}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 600
    .line 601
    .line 602
    goto :goto_6

    .line 603
    :cond_c
    iget-object p0, v0, Lqpa;->b:Landroid/content/Context;

    .line 604
    .line 605
    new-instance v2, Lrfu;

    .line 606
    .line 607
    invoke-direct {v2, v5}, Lrfu;-><init>(I)V

    .line 608
    .line 609
    .line 610
    iget-object v0, v0, Lqpa;->b:Landroid/content/Context;

    .line 611
    .line 612
    const v3, 0x7f1409d3

    .line 613
    .line 614
    .line 615
    filled-new-array {v1, v3}, [I

    .line 616
    .line 617
    .line 618
    move-result-object v1

    .line 619
    invoke-virtual {v2, v0, v1}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 620
    .line 621
    .line 622
    invoke-static {p0, v2}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 623
    .line 624
    .line 625
    :cond_d
    :goto_6
    return-void

    .line 626
    nop

    .line 627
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
