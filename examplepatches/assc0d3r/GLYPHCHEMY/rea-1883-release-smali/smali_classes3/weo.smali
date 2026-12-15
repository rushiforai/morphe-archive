.class public final Lweo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/material/textfield/TextInputLayout;I[B)V
    .locals 0

    .line 16
    iput p2, p0, Lweo;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lweo;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lweo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lweo;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lwes;I)V
    .locals 0

    .line 14
    iput p2, p0, Lweo;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lweo;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lwes;I[B)V
    .locals 0

    .line 1
    iput p2, p0, Lweo;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lweo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lwes;I[C)V
    .locals 0

    .line 15
    iput p2, p0, Lweo;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lweo;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lwhh;I)V
    .locals 0

    .line 13
    iput p2, p0, Lweo;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lweo;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 8

    .line 1
    iget v0, p0, Lweo;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x4

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x2

    .line 7
    const/4 v5, 0x0

    .line 8
    const/4 v6, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lzwj;

    .line 15
    .line 16
    invoke-static {p0}, Lzwh;->h(Lzwj;)V

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :pswitch_0
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lzqf;

    .line 23
    .line 24
    iget-object v0, p0, Lzqf;->b:Lzqj;

    .line 25
    .line 26
    invoke-virtual {v0}, Lzqj;->close()V

    .line 27
    .line 28
    .line 29
    iget-object p0, p0, Lzqf;->a:Llub;

    .line 30
    .line 31
    invoke-interface {p0}, Llub;->close()V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :pswitch_1
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lzwz;

    .line 38
    .line 39
    invoke-virtual {p0}, Lzwz;->j()V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_2
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Lyvy;

    .line 46
    .line 47
    iget-boolean v0, p0, Lyvy;->a:Z

    .line 48
    .line 49
    if-nez v0, :cond_a

    .line 50
    .line 51
    iget-object p0, p0, Lyvy;->c:Lzwz;

    .line 52
    .line 53
    invoke-virtual {p0}, Lzwz;->j()V

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :pswitch_3
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lywc;

    .line 60
    .line 61
    iget-boolean v0, p0, Lywc;->h:Z

    .line 62
    .line 63
    if-nez v0, :cond_a

    .line 64
    .line 65
    iput-boolean v6, p0, Lywc;->f:Z

    .line 66
    .line 67
    invoke-virtual {p0}, Lywc;->k()V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :pswitch_4
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lyvr;

    .line 74
    .line 75
    iget-object p0, p0, Lyvr;->c:Lzwz;

    .line 76
    .line 77
    invoke-virtual {p0}, Lzwz;->e()V

    .line 78
    .line 79
    .line 80
    return-void

    .line 81
    :pswitch_5
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-interface {p0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Lyuc;

    .line 88
    .line 89
    invoke-interface {p0}, Lyuc;->a()V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :pswitch_6
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast p0, Ljava/net/HttpURLConnection;

    .line 96
    .line 97
    invoke-virtual {p0}, Ljava/net/HttpURLConnection;->disconnect()V

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :pswitch_7
    iget-object v3, p0, Lweo;->a:Ljava/lang/Object;

    .line 102
    .line 103
    monitor-enter v3

    .line 104
    :try_start_0
    move-object p0, v3

    .line 105
    check-cast p0, Lyqs;

    .line 106
    .line 107
    iget p0, p0, Lyqs;->n:I

    .line 108
    .line 109
    if-ne p0, v2, :cond_0

    .line 110
    .line 111
    monitor-exit v3

    .line 112
    return-void

    .line 113
    :cond_0
    move-object v0, v3

    .line 114
    check-cast v0, Lyqs;

    .line 115
    .line 116
    iput v2, v0, Lyqs;->n:I

    .line 117
    .line 118
    const-string v0, "request cancelled via close()"

    .line 119
    .line 120
    move-object v2, v3

    .line 121
    check-cast v2, Lyqs;

    .line 122
    .line 123
    invoke-virtual {v2, v1, v0, p0}, Lyqs;->r(ILjava/lang/String;I)V

    .line 124
    .line 125
    .line 126
    move-object p0, v3

    .line 127
    check-cast p0, Lyqs;

    .line 128
    .line 129
    iget-object p0, p0, Lyqs;->i:Ljava/util/concurrent/Future;

    .line 130
    .line 131
    if-eqz p0, :cond_1

    .line 132
    .line 133
    invoke-interface {p0, v6}, Ljava/util/concurrent/Future;->cancel(Z)Z

    .line 134
    .line 135
    .line 136
    :cond_1
    move-object p0, v3

    .line 137
    check-cast p0, Lyqs;

    .line 138
    .line 139
    iget-boolean p0, p0, Lyqs;->f:Z

    .line 140
    .line 141
    if-eqz p0, :cond_2

    .line 142
    .line 143
    move-object p0, v3

    .line 144
    check-cast p0, Lyqs;

    .line 145
    .line 146
    iget-object p0, p0, Lyqs;->h:Ljava/lang/Runnable;

    .line 147
    .line 148
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 149
    .line 150
    .line 151
    :cond_2
    monitor-exit v3

    .line 152
    return-void

    .line 153
    :goto_0
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 154
    throw p0

    .line 155
    :catchall_0
    move-exception v0

    .line 156
    move-object p0, v0

    .line 157
    goto :goto_0

    .line 158
    :pswitch_8
    sget-object v0, Lyap;->a:Lyca;

    .line 159
    .line 160
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 161
    .line 162
    :try_start_1
    invoke-interface {p0}, Ljava/lang/AutoCloseable;->close()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 163
    .line 164
    .line 165
    return-void

    .line 166
    :catch_0
    move-exception v0

    .line 167
    move-object v5, v0

    .line 168
    invoke-static {v5}, Lxku;->X(Ljava/lang/Throwable;)V

    .line 169
    .line 170
    .line 171
    sget-object p0, Lyap;->a:Lyca;

    .line 172
    .line 173
    invoke-virtual {p0}, Lyca;->a()Ljava/util/logging/Logger;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    sget-object v1, Ljava/util/logging/Level;->WARNING:Ljava/util/logging/Level;

    .line 178
    .line 179
    const-string v2, "com.google.common.util.concurrent.ClosingFuture"

    .line 180
    .line 181
    const-string v3, "closeQuietly"

    .line 182
    .line 183
    const-string v4, "thrown by close()"

    .line 184
    .line 185
    invoke-virtual/range {v0 .. v5}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 186
    .line 187
    .line 188
    return-void

    .line 189
    :goto_1
    :pswitch_9
    iget-object v0, p0, Lweo;->a:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast v0, [Lj$/util/stream/Stream;

    .line 192
    .line 193
    array-length v1, v0

    .line 194
    if-ge v5, v1, :cond_4

    .line 195
    .line 196
    aget-object v0, v0, v5

    .line 197
    .line 198
    :try_start_2
    invoke-interface {v0}, Lj$/util/stream/BaseStream;->close()V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_1

    .line 199
    .line 200
    .line 201
    goto :goto_2

    .line 202
    :catch_1
    move-exception v0

    .line 203
    if-nez v3, :cond_3

    .line 204
    .line 205
    move-object v3, v0

    .line 206
    goto :goto_2

    .line 207
    :cond_3
    invoke-virtual {v3, v0}, Ljava/lang/Exception;->addSuppressed(Ljava/lang/Throwable;)V

    .line 208
    .line 209
    .line 210
    :goto_2
    add-int/lit8 v5, v5, 0x1

    .line 211
    .line 212
    goto :goto_1

    .line 213
    :cond_4
    if-eqz v3, :cond_a

    .line 214
    .line 215
    throw v3

    .line 216
    :pswitch_a
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 217
    .line 218
    invoke-interface {p0}, Lj$/util/stream/BaseStream;->close()V

    .line 219
    .line 220
    .line 221
    return-void

    .line 222
    :pswitch_b
    :try_start_3
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 223
    .line 224
    check-cast p0, Lwhh;

    .line 225
    .line 226
    iget-object p0, p0, Lwhh;->b:Lwgz;

    .line 227
    .line 228
    invoke-virtual {p0}, Lwgz;->j()V
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_2

    .line 229
    .line 230
    .line 231
    return-void

    .line 232
    :catch_2
    move-exception v0

    .line 233
    move-object p0, v0

    .line 234
    const-string v0, "SplitCompat"

    .line 235
    .line 236
    const-string v1, "Failed to cleanup splitcompat storage"

    .line 237
    .line 238
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 239
    .line 240
    .line 241
    return-void

    .line 242
    :pswitch_c
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 243
    .line 244
    sget-object v0, Lwhh;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 245
    .line 246
    :try_start_4
    check-cast p0, Landroid/content/Context;

    .line 247
    .line 248
    invoke-static {p0}, Lwic;->f(Landroid/content/Context;)Lwic;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    invoke-virtual {p0}, Lwgm;->e()V
    :try_end_4
    .catch Ljava/lang/SecurityException; {:try_start_4 .. :try_end_4} :catch_3

    .line 253
    .line 254
    .line 255
    return-void

    .line 256
    :catch_3
    const-string p0, "SplitCompat"

    .line 257
    .line 258
    const-string v0, "Failed to set broadcast receiver to always on."

    .line 259
    .line 260
    invoke-static {p0, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 261
    .line 262
    .line 263
    return-void

    .line 264
    :pswitch_d
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 265
    .line 266
    check-cast p0, Lcom/google/android/material/textfield/TextInputLayout;

    .line 267
    .line 268
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->b:Lwfn;

    .line 269
    .line 270
    iget-object p0, p0, Lwfn;->d:Lcom/google/android/material/internal/CheckableImageButton;

    .line 271
    .line 272
    invoke-virtual {p0}, Lcom/google/android/material/internal/CheckableImageButton;->performClick()Z

    .line 273
    .line 274
    .line 275
    invoke-virtual {p0}, Lcom/google/android/material/internal/CheckableImageButton;->jumpDrawablesToCurrentState()V

    .line 276
    .line 277
    .line 278
    return-void

    .line 279
    :pswitch_e
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 280
    .line 281
    check-cast p0, Lcom/google/android/material/textfield/TextInputLayout;

    .line 282
    .line 283
    iget-object p0, p0, Lcom/google/android/material/textfield/TextInputLayout;->c:Landroid/widget/EditText;

    .line 284
    .line 285
    invoke-virtual {p0}, Landroid/widget/EditText;->requestLayout()V

    .line 286
    .line 287
    .line 288
    return-void

    .line 289
    :pswitch_f
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast p0, Lwfj;

    .line 292
    .line 293
    iget-object v0, p0, Lwfj;->a:Landroid/widget/AutoCompleteTextView;

    .line 294
    .line 295
    invoke-virtual {v0}, Landroid/widget/AutoCompleteTextView;->isPopupShowing()Z

    .line 296
    .line 297
    .line 298
    move-result v0

    .line 299
    invoke-virtual {p0, v0}, Lwfj;->k(Z)V

    .line 300
    .line 301
    .line 302
    iput-boolean v0, p0, Lwfj;->c:Z

    .line 303
    .line 304
    return-void

    .line 305
    :pswitch_10
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast p0, Lwfb;

    .line 308
    .line 309
    invoke-virtual {p0, v6}, Lwfb;->f(Z)V

    .line 310
    .line 311
    .line 312
    return-void

    .line 313
    :pswitch_11
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 314
    .line 315
    check-cast p0, Lwes;

    .line 316
    .line 317
    iget-object v0, p0, Lwes;->j:Lwer;

    .line 318
    .line 319
    if-eqz v0, :cond_a

    .line 320
    .line 321
    invoke-virtual {v0}, Lwer;->getParent()Landroid/view/ViewParent;

    .line 322
    .line 323
    .line 324
    move-result-object v7

    .line 325
    if-eqz v7, :cond_5

    .line 326
    .line 327
    invoke-virtual {v0, v5}, Lwer;->setVisibility(I)V

    .line 328
    .line 329
    .line 330
    :cond_5
    iget v7, v0, Lwer;->c:I

    .line 331
    .line 332
    if-ne v7, v6, :cond_6

    .line 333
    .line 334
    new-array v0, v4, [F

    .line 335
    .line 336
    fill-array-data v0, :array_0

    .line 337
    .line 338
    .line 339
    invoke-virtual {p0, v0}, Lwes;->c([F)Landroid/animation/ValueAnimator;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    new-array v2, v4, [F

    .line 344
    .line 345
    fill-array-data v2, :array_1

    .line 346
    .line 347
    .line 348
    invoke-static {v2}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 349
    .line 350
    .line 351
    move-result-object v2

    .line 352
    iget-object v7, p0, Lwes;->g:Landroid/animation/TimeInterpolator;

    .line 353
    .line 354
    invoke-virtual {v2, v7}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 355
    .line 356
    .line 357
    new-instance v7, Lvvj;

    .line 358
    .line 359
    invoke-direct {v7, p0, v1, v3}, Lvvj;-><init>(Lwes;I[B)V

    .line 360
    .line 361
    .line 362
    invoke-virtual {v2, v7}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 363
    .line 364
    .line 365
    new-instance v1, Landroid/animation/AnimatorSet;

    .line 366
    .line 367
    invoke-direct {v1}, Landroid/animation/AnimatorSet;-><init>()V

    .line 368
    .line 369
    .line 370
    new-array v3, v4, [Landroid/animation/Animator;

    .line 371
    .line 372
    aput-object v0, v3, v5

    .line 373
    .line 374
    aput-object v2, v3, v6

    .line 375
    .line 376
    invoke-virtual {v1, v3}, Landroid/animation/AnimatorSet;->playTogether([Landroid/animation/Animator;)V

    .line 377
    .line 378
    .line 379
    iget v0, p0, Lwes;->c:I

    .line 380
    .line 381
    int-to-long v2, v0

    .line 382
    invoke-virtual {v1, v2, v3}, Landroid/animation/AnimatorSet;->setDuration(J)Landroid/animation/AnimatorSet;

    .line 383
    .line 384
    .line 385
    new-instance v0, Lwep;

    .line 386
    .line 387
    invoke-direct {v0, p0}, Lwep;-><init>(Lwes;)V

    .line 388
    .line 389
    .line 390
    invoke-virtual {v1, v0}, Landroid/animation/AnimatorSet;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 391
    .line 392
    .line 393
    invoke-virtual {v1}, Landroid/animation/AnimatorSet;->start()V

    .line 394
    .line 395
    .line 396
    return-void

    .line 397
    :cond_6
    invoke-virtual {p0}, Lwes;->b()I

    .line 398
    .line 399
    .line 400
    move-result v1

    .line 401
    int-to-float v4, v1

    .line 402
    invoke-virtual {v0, v4}, Lwer;->setTranslationY(F)V

    .line 403
    .line 404
    .line 405
    new-instance v0, Landroid/animation/ValueAnimator;

    .line 406
    .line 407
    invoke-direct {v0}, Landroid/animation/ValueAnimator;-><init>()V

    .line 408
    .line 409
    .line 410
    filled-new-array {v1, v5}, [I

    .line 411
    .line 412
    .line 413
    move-result-object v1

    .line 414
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setIntValues([I)V

    .line 415
    .line 416
    .line 417
    iget-object v1, p0, Lwes;->f:Landroid/animation/TimeInterpolator;

    .line 418
    .line 419
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)V

    .line 420
    .line 421
    .line 422
    iget v1, p0, Lwes;->e:I

    .line 423
    .line 424
    int-to-long v4, v1

    .line 425
    invoke-virtual {v0, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 426
    .line 427
    .line 428
    new-instance v1, Lwek;

    .line 429
    .line 430
    invoke-direct {v1, p0}, Lwek;-><init>(Lwes;)V

    .line 431
    .line 432
    .line 433
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 434
    .line 435
    .line 436
    new-instance v1, Lvvj;

    .line 437
    .line 438
    invoke-direct {v1, p0, v2, v3}, Lvvj;-><init>(Lwes;I[C)V

    .line 439
    .line 440
    .line 441
    invoke-virtual {v0, v1}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 442
    .line 443
    .line 444
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->start()V

    .line 445
    .line 446
    .line 447
    return-void

    .line 448
    :pswitch_12
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 449
    .line 450
    check-cast p0, Lwes;

    .line 451
    .line 452
    iget-object v0, p0, Lwes;->j:Lwer;

    .line 453
    .line 454
    if-eqz v0, :cond_a

    .line 455
    .line 456
    iget-object v1, p0, Lwes;->i:Landroid/content/Context;

    .line 457
    .line 458
    if-eqz v1, :cond_a

    .line 459
    .line 460
    const-string v2, "window"

    .line 461
    .line 462
    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v1

    .line 466
    check-cast v1, Landroid/view/WindowManager;

    .line 467
    .line 468
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 469
    .line 470
    const/16 v3, 0x1e

    .line 471
    .line 472
    if-lt v2, v3, :cond_7

    .line 473
    .line 474
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowManager;)Landroid/view/WindowMetrics;

    .line 475
    .line 476
    .line 477
    move-result-object v1

    .line 478
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/WindowMetrics;)Landroid/graphics/Rect;

    .line 479
    .line 480
    .line 481
    move-result-object v1

    .line 482
    goto :goto_3

    .line 483
    :cond_7
    invoke-interface {v1}, Landroid/view/WindowManager;->getDefaultDisplay()Landroid/view/Display;

    .line 484
    .line 485
    .line 486
    move-result-object v1

    .line 487
    new-instance v2, Landroid/graphics/Point;

    .line 488
    .line 489
    invoke-direct {v2}, Landroid/graphics/Point;-><init>()V

    .line 490
    .line 491
    .line 492
    invoke-virtual {v1, v2}, Landroid/view/Display;->getRealSize(Landroid/graphics/Point;)V

    .line 493
    .line 494
    .line 495
    new-instance v1, Landroid/graphics/Rect;

    .line 496
    .line 497
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 498
    .line 499
    .line 500
    iget v3, v2, Landroid/graphics/Point;->x:I

    .line 501
    .line 502
    iput v3, v1, Landroid/graphics/Rect;->right:I

    .line 503
    .line 504
    iget v2, v2, Landroid/graphics/Point;->y:I

    .line 505
    .line 506
    iput v2, v1, Landroid/graphics/Rect;->bottom:I

    .line 507
    .line 508
    :goto_3
    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    .line 509
    .line 510
    .line 511
    move-result v1

    .line 512
    new-array v2, v4, [I

    .line 513
    .line 514
    invoke-virtual {v0, v2}, Lwer;->getLocationInWindow([I)V

    .line 515
    .line 516
    .line 517
    aget v2, v2, v6

    .line 518
    .line 519
    invoke-virtual {v0}, Lwer;->getHeight()I

    .line 520
    .line 521
    .line 522
    move-result v3

    .line 523
    add-int/2addr v2, v3

    .line 524
    sub-int/2addr v1, v2

    .line 525
    invoke-virtual {v0}, Lwer;->getTranslationY()F

    .line 526
    .line 527
    .line 528
    move-result v2

    .line 529
    float-to-int v2, v2

    .line 530
    iget v3, p0, Lwes;->p:I

    .line 531
    .line 532
    add-int/2addr v1, v2

    .line 533
    if-lt v1, v3, :cond_8

    .line 534
    .line 535
    iput v3, p0, Lwes;->q:I

    .line 536
    .line 537
    goto :goto_4

    .line 538
    :cond_8
    invoke-virtual {v0}, Lwer;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 539
    .line 540
    .line 541
    move-result-object v2

    .line 542
    instance-of v3, v2, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 543
    .line 544
    if-nez v3, :cond_9

    .line 545
    .line 546
    sget-object p0, Lwes;->b:Ljava/lang/String;

    .line 547
    .line 548
    const-string v0, "Unable to apply gesture inset because layout params are not MarginLayoutParams"

    .line 549
    .line 550
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 551
    .line 552
    .line 553
    goto :goto_4

    .line 554
    :cond_9
    iget v3, p0, Lwes;->p:I

    .line 555
    .line 556
    iput v3, p0, Lwes;->q:I

    .line 557
    .line 558
    check-cast v2, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 559
    .line 560
    iget v3, v2, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 561
    .line 562
    iget p0, p0, Lwes;->p:I

    .line 563
    .line 564
    sub-int/2addr p0, v1

    .line 565
    add-int/2addr v3, p0

    .line 566
    iput v3, v2, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 567
    .line 568
    invoke-virtual {v0}, Lwer;->requestLayout()V

    .line 569
    .line 570
    .line 571
    goto :goto_4

    .line 572
    :pswitch_13
    iget-object p0, p0, Lweo;->a:Ljava/lang/Object;

    .line 573
    .line 574
    check-cast p0, Lwes;

    .line 575
    .line 576
    invoke-virtual {p0}, Lwes;->j()V

    .line 577
    .line 578
    .line 579
    :cond_a
    :goto_4
    return-void

    .line 580
    nop

    .line 581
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

    .line 582
    .line 583
    .line 584
    .line 585
    .line 586
    .line 587
    .line 588
    .line 589
    .line 590
    .line 591
    .line 592
    .line 593
    .line 594
    .line 595
    .line 596
    .line 597
    .line 598
    .line 599
    .line 600
    .line 601
    .line 602
    .line 603
    .line 604
    .line 605
    .line 606
    .line 607
    .line 608
    .line 609
    .line 610
    .line 611
    .line 612
    .line 613
    .line 614
    .line 615
    .line 616
    .line 617
    .line 618
    .line 619
    .line 620
    .line 621
    .line 622
    .line 623
    .line 624
    .line 625
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data

    .line 626
    .line 627
    .line 628
    .line 629
    .line 630
    .line 631
    .line 632
    .line 633
    :array_1
    .array-data 4
        0x3f4ccccd    # 0.8f
        0x3f800000    # 1.0f
    .end array-data
.end method
