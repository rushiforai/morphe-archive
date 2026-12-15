.class public final synthetic Ljmj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/String;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;

.field public final synthetic g:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljhv;Lnyp;Lnst;Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lwrk;Lwyx;I)V
    .locals 0

    .line 1
    iput p8, p0, Ljmj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljmj;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljmj;->g:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ljmj;->e:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Ljmj;->b:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Ljmj;->a:Ljava/lang/String;

    .line 15
    .line 16
    iput-object p6, p0, Ljmj;->f:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object p7, p0, Ljmj;->d:Ljava/lang/Object;

    .line 19
    .line 20
    return-void
.end method

.method public synthetic constructor <init>(Ljmo;Lozf;Ljava/lang/String;Lxqk;Lj$/util/Optional;Lwyx;Ljava/lang/String;I)V
    .locals 0

    .line 21
    iput p8, p0, Ljmj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljmj;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljmj;->c:Ljava/lang/Object;

    iput-object p3, p0, Ljmj;->d:Ljava/lang/Object;

    iput-object p4, p0, Ljmj;->e:Ljava/lang/Object;

    iput-object p5, p0, Ljmj;->f:Ljava/lang/Object;

    iput-object p6, p0, Ljmj;->g:Ljava/lang/Object;

    iput-object p7, p0, Ljmj;->a:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 12

    .line 1
    iget v0, p0, Ljmj;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object v0, p0, Ljmj;->e:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p1, Lgtl;

    .line 11
    .line 12
    check-cast v0, Lnst;

    .line 13
    .line 14
    iget-object v4, v0, Lnst;->b:Lnss;

    .line 15
    .line 16
    iget-object v0, v0, Lnst;->c:Lwrk;

    .line 17
    .line 18
    invoke-virtual {v0}, Lwrk;->e()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lntn;

    .line 23
    .line 24
    iget-object v5, p0, Ljmj;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v5, Ljhv;

    .line 27
    .line 28
    iget-object v6, v5, Ljhv;->a:Landroid/content/Context;

    .line 29
    .line 30
    iget-object v7, v5, Ljhv;->b:Lpnq;

    .line 31
    .line 32
    invoke-interface {v7}, Lpnq;->dB()Lmrd;

    .line 33
    .line 34
    .line 35
    move-result-object v8

    .line 36
    invoke-virtual {p1, v6, v8}, Lgtl;->b(Landroid/content/Context;Lmrd;)V

    .line 37
    .line 38
    .line 39
    iget-object v6, p1, Lgtl;->a:Lozf;

    .line 40
    .line 41
    iget-object v8, p0, Ljmj;->g:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast v8, Lnyp;

    .line 44
    .line 45
    invoke-virtual {v8, v6}, Lnyp;->b(Lozf;)V

    .line 46
    .line 47
    .line 48
    sget-object v6, Lxqp;->a:Lxqp;

    .line 49
    .line 50
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    invoke-virtual {v6}, Laawz;->O()V

    .line 55
    .line 56
    .line 57
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 58
    .line 59
    check-cast v8, Lxqp;

    .line 60
    .line 61
    const/16 v9, 0x9

    .line 62
    .line 63
    iput v9, v8, Lxqp;->c:I

    .line 64
    .line 65
    iget v9, v8, Lxqp;->b:I

    .line 66
    .line 67
    or-int/2addr v9, v3

    .line 68
    iput v9, v8, Lxqp;->b:I

    .line 69
    .line 70
    invoke-static {v4}, Ljhx;->b(Lnss;)Lxqo;

    .line 71
    .line 72
    .line 73
    move-result-object v8

    .line 74
    invoke-virtual {v6}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v9, Lxqp;

    .line 80
    .line 81
    iget v8, v8, Lxqo;->w:I

    .line 82
    .line 83
    iput v8, v9, Lxqp;->d:I

    .line 84
    .line 85
    iget v8, v9, Lxqp;->b:I

    .line 86
    .line 87
    or-int/2addr v8, v1

    .line 88
    iput v8, v9, Lxqp;->b:I

    .line 89
    .line 90
    invoke-static {p1, v0}, Lfhf;->aX(Lgtl;Lntn;)Lxrj;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    invoke-virtual {v6}, Laawz;->O()V

    .line 95
    .line 96
    .line 97
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 98
    .line 99
    check-cast v8, Lxqp;

    .line 100
    .line 101
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    iput-object v0, v8, Lxqp;->i:Lxrj;

    .line 105
    .line 106
    iget v0, v8, Lxqp;->b:I

    .line 107
    .line 108
    or-int/lit16 v0, v0, 0x80

    .line 109
    .line 110
    iput v0, v8, Lxqp;->b:I

    .line 111
    .line 112
    iget-object v0, p0, Ljmj;->a:Ljava/lang/String;

    .line 113
    .line 114
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 115
    .line 116
    .line 117
    move-result v8

    .line 118
    if-nez v8, :cond_0

    .line 119
    .line 120
    invoke-virtual {v6}, Laawz;->O()V

    .line 121
    .line 122
    .line 123
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 124
    .line 125
    check-cast v8, Lxqp;

    .line 126
    .line 127
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    iget v9, v8, Lxqp;->b:I

    .line 131
    .line 132
    or-int/lit16 v9, v9, 0x400

    .line 133
    .line 134
    iput v9, v8, Lxqp;->b:I

    .line 135
    .line 136
    iput-object v0, v8, Lxqp;->l:Ljava/lang/String;

    .line 137
    .line 138
    :cond_0
    invoke-virtual {v4}, Lnss;->ordinal()I

    .line 139
    .line 140
    .line 141
    move-result v0

    .line 142
    packed-switch v0, :pswitch_data_0

    .line 143
    .line 144
    .line 145
    new-instance p0, Ljava/lang/RuntimeException;

    .line 146
    .line 147
    const/4 p1, 0x0

    .line 148
    invoke-direct {p0, p1, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 149
    .line 150
    .line 151
    throw p0

    .line 152
    :pswitch_0
    sget-object v0, Lxqk;->o:Lxqk;

    .line 153
    .line 154
    goto :goto_0

    .line 155
    :pswitch_1
    sget-object v0, Lxqk;->n:Lxqk;

    .line 156
    .line 157
    goto :goto_0

    .line 158
    :pswitch_2
    sget-object v0, Lxqk;->k:Lxqk;

    .line 159
    .line 160
    goto :goto_0

    .line 161
    :pswitch_3
    sget-object v0, Lxqk;->j:Lxqk;

    .line 162
    .line 163
    goto :goto_0

    .line 164
    :pswitch_4
    sget-object v0, Lxqk;->i:Lxqk;

    .line 165
    .line 166
    goto :goto_0

    .line 167
    :pswitch_5
    sget-object v0, Lxqk;->e:Lxqk;

    .line 168
    .line 169
    goto :goto_0

    .line 170
    :pswitch_6
    sget-object v0, Lxqk;->d:Lxqk;

    .line 171
    .line 172
    goto :goto_0

    .line 173
    :pswitch_7
    sget-object v0, Lxqk;->c:Lxqk;

    .line 174
    .line 175
    goto :goto_0

    .line 176
    :pswitch_8
    sget-object v0, Lxqk;->b:Lxqk;

    .line 177
    .line 178
    goto :goto_0

    .line 179
    :pswitch_9
    sget-object v0, Lxqk;->r:Lxqk;

    .line 180
    .line 181
    goto :goto_0

    .line 182
    :pswitch_a
    sget-object v0, Lxqk;->s:Lxqk;

    .line 183
    .line 184
    :goto_0
    iget-object v8, p0, Ljmj;->d:Ljava/lang/Object;

    .line 185
    .line 186
    sget-object v9, Lxql;->a:Lxql;

    .line 187
    .line 188
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 189
    .line 190
    .line 191
    move-result-object v9

    .line 192
    invoke-virtual {v9}, Laawz;->O()V

    .line 193
    .line 194
    .line 195
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 196
    .line 197
    check-cast v10, Lxql;

    .line 198
    .line 199
    iget v0, v0, Lxqk;->t:I

    .line 200
    .line 201
    iput v0, v10, Lxql;->f:I

    .line 202
    .line 203
    iget v0, v10, Lxql;->b:I

    .line 204
    .line 205
    or-int/lit8 v0, v0, 0x8

    .line 206
    .line 207
    iput v0, v10, Lxql;->b:I

    .line 208
    .line 209
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    check-cast v0, Lxql;

    .line 214
    .line 215
    invoke-virtual {v6}, Laawz;->O()V

    .line 216
    .line 217
    .line 218
    iget-object v9, v6, Laawz;->b:Laaxe;

    .line 219
    .line 220
    check-cast v9, Lxqp;

    .line 221
    .line 222
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    iput-object v0, v9, Lxqp;->f:Lxql;

    .line 226
    .line 227
    iget v0, v9, Lxqp;->b:I

    .line 228
    .line 229
    or-int/lit8 v0, v0, 0x8

    .line 230
    .line 231
    iput v0, v9, Lxqp;->b:I

    .line 232
    .line 233
    iget-object v0, v5, Ljhv;->c:Lqhw;

    .line 234
    .line 235
    sget-object v9, Lgyn;->A:Lgyn;

    .line 236
    .line 237
    new-array v10, v3, [Ljava/lang/Object;

    .line 238
    .line 239
    aput-object v8, v10, v2

    .line 240
    .line 241
    invoke-interface {v0, v9, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 242
    .line 243
    .line 244
    sget-object v8, Lgyn;->y:Lgyn;

    .line 245
    .line 246
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    new-array v1, v1, [Ljava/lang/Object;

    .line 251
    .line 252
    aput-object v6, v1, v2

    .line 253
    .line 254
    aput-object p1, v1, v3

    .line 255
    .line 256
    invoke-interface {v0, v8, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    new-array v1, v3, [Ljava/lang/Object;

    .line 260
    .line 261
    sget-object v3, Lxed;->a:Lwyx;

    .line 262
    .line 263
    aput-object v3, v1, v2

    .line 264
    .line 265
    invoke-interface {v0, v9, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {p1}, Lgtl;->c()Z

    .line 269
    .line 270
    .line 271
    move-result p1

    .line 272
    if-eqz p1, :cond_3

    .line 273
    .line 274
    iget-object p1, p0, Ljmj;->f:Ljava/lang/Object;

    .line 275
    .line 276
    check-cast p1, Lwrk;

    .line 277
    .line 278
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 279
    .line 280
    .line 281
    move-result v0

    .line 282
    if-eqz v0, :cond_3

    .line 283
    .line 284
    iget-object p0, p0, Ljmj;->b:Ljava/lang/Object;

    .line 285
    .line 286
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object p1

    .line 290
    check-cast p1, Lnsu;

    .line 291
    .line 292
    iget-object v0, v5, Ljhv;->e:Lrfe;

    .line 293
    .line 294
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    new-instance v1, Ljht;

    .line 298
    .line 299
    invoke-direct {v1, v7, v2}, Ljht;-><init>(Ljava/lang/Object;I)V

    .line 300
    .line 301
    .line 302
    check-cast p0, Landroid/view/inputmethod/EditorInfo;

    .line 303
    .line 304
    invoke-static {p0, p1, v0, v4, v1}, Lhdu;->a(Landroid/view/inputmethod/EditorInfo;Lnsu;Lrfe;Lnss;Ljava/util/function/Consumer;)V

    .line 305
    .line 306
    .line 307
    return-void

    .line 308
    :cond_1
    iget-object v0, p0, Ljmj;->b:Ljava/lang/Object;

    .line 309
    .line 310
    check-cast v0, Ljmo;

    .line 311
    .line 312
    iget-object v4, v0, Ljmo;->c:Lpnq;

    .line 313
    .line 314
    check-cast p1, Lgtl;

    .line 315
    .line 316
    invoke-interface {v4}, Lpnq;->dB()Lmrd;

    .line 317
    .line 318
    .line 319
    move-result-object v4

    .line 320
    iget-object v5, v0, Ljmo;->b:Landroid/content/Context;

    .line 321
    .line 322
    invoke-virtual {p1, v5, v4}, Lgtl;->b(Landroid/content/Context;Lmrd;)V

    .line 323
    .line 324
    .line 325
    iget-object v4, v0, Ljmo;->y:Lnyp;

    .line 326
    .line 327
    iget-object v5, p0, Ljmj;->c:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast v5, Lozf;

    .line 330
    .line 331
    invoke-virtual {v4, v5}, Lnyp;->b(Lozf;)V

    .line 332
    .line 333
    .line 334
    sget-object v4, Lxql;->a:Lxql;

    .line 335
    .line 336
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 337
    .line 338
    .line 339
    move-result-object v4

    .line 340
    invoke-virtual {v4}, Laawz;->O()V

    .line 341
    .line 342
    .line 343
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 344
    .line 345
    check-cast v5, Lxql;

    .line 346
    .line 347
    iget-object v6, p0, Ljmj;->d:Ljava/lang/Object;

    .line 348
    .line 349
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    iget v7, v5, Lxql;->b:I

    .line 353
    .line 354
    or-int/2addr v7, v3

    .line 355
    iput v7, v5, Lxql;->b:I

    .line 356
    .line 357
    check-cast v6, Ljava/lang/String;

    .line 358
    .line 359
    iput-object v6, v5, Lxql;->c:Ljava/lang/String;

    .line 360
    .line 361
    invoke-virtual {v4}, Laawz;->O()V

    .line 362
    .line 363
    .line 364
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 365
    .line 366
    check-cast v5, Lxql;

    .line 367
    .line 368
    iget-object v6, p0, Ljmj;->e:Ljava/lang/Object;

    .line 369
    .line 370
    check-cast v6, Lxqk;

    .line 371
    .line 372
    iget v6, v6, Lxqk;->t:I

    .line 373
    .line 374
    iput v6, v5, Lxql;->f:I

    .line 375
    .line 376
    iget v6, v5, Lxql;->b:I

    .line 377
    .line 378
    or-int/lit8 v6, v6, 0x8

    .line 379
    .line 380
    iput v6, v5, Lxql;->b:I

    .line 381
    .line 382
    iget-object v5, p0, Ljmj;->f:Ljava/lang/Object;

    .line 383
    .line 384
    check-cast v5, Lj$/util/Optional;

    .line 385
    .line 386
    invoke-virtual {v5}, Lj$/util/Optional;->isPresent()Z

    .line 387
    .line 388
    .line 389
    move-result v6

    .line 390
    const/4 v7, -0x1

    .line 391
    if-eqz v6, :cond_2

    .line 392
    .line 393
    iget-object v6, v0, Ljmo;->o:Lwyx;

    .line 394
    .line 395
    invoke-virtual {v5}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 396
    .line 397
    .line 398
    move-result-object v8

    .line 399
    invoke-virtual {v6, v8}, Lwyx;->indexOf(Ljava/lang/Object;)I

    .line 400
    .line 401
    .line 402
    move-result v6

    .line 403
    if-eq v6, v7, :cond_2

    .line 404
    .line 405
    invoke-virtual {v4}, Laawz;->O()V

    .line 406
    .line 407
    .line 408
    iget-object v8, v4, Laawz;->b:Laaxe;

    .line 409
    .line 410
    check-cast v8, Lxql;

    .line 411
    .line 412
    iget v9, v8, Lxql;->b:I

    .line 413
    .line 414
    or-int/lit8 v9, v9, 0x4

    .line 415
    .line 416
    iput v9, v8, Lxql;->b:I

    .line 417
    .line 418
    iput v6, v8, Lxql;->e:I

    .line 419
    .line 420
    :cond_2
    iget-object v6, p0, Ljmj;->a:Ljava/lang/String;

    .line 421
    .line 422
    iget-object p0, p0, Ljmj;->g:Ljava/lang/Object;

    .line 423
    .line 424
    iget-object v8, v0, Ljmo;->g:Lqhw;

    .line 425
    .line 426
    sget-object v9, Lgyn;->z:Lgyn;

    .line 427
    .line 428
    new-array v10, v3, [Ljava/lang/Object;

    .line 429
    .line 430
    aput-object p0, v10, v2

    .line 431
    .line 432
    invoke-interface {v8, v9, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 433
    .line 434
    .line 435
    sget-object p0, Lgyn;->y:Lgyn;

    .line 436
    .line 437
    sget-object v9, Lxqp;->a:Lxqp;

    .line 438
    .line 439
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 440
    .line 441
    .line 442
    move-result-object v9

    .line 443
    invoke-virtual {v9}, Laawz;->O()V

    .line 444
    .line 445
    .line 446
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 447
    .line 448
    check-cast v10, Lxqp;

    .line 449
    .line 450
    iput v1, v10, Lxqp;->c:I

    .line 451
    .line 452
    iget v11, v10, Lxqp;->b:I

    .line 453
    .line 454
    or-int/2addr v11, v3

    .line 455
    iput v11, v10, Lxqp;->b:I

    .line 456
    .line 457
    invoke-static {v6, v5}, Ljmo;->c(Ljava/lang/String;Lj$/util/Optional;)Lxqo;

    .line 458
    .line 459
    .line 460
    move-result-object v5

    .line 461
    invoke-virtual {v9}, Laawz;->O()V

    .line 462
    .line 463
    .line 464
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 465
    .line 466
    check-cast v10, Lxqp;

    .line 467
    .line 468
    iget v5, v5, Lxqo;->w:I

    .line 469
    .line 470
    iput v5, v10, Lxqp;->d:I

    .line 471
    .line 472
    iget v5, v10, Lxqp;->b:I

    .line 473
    .line 474
    or-int/2addr v5, v1

    .line 475
    iput v5, v10, Lxqp;->b:I

    .line 476
    .line 477
    invoke-virtual {p1}, Lgtl;->a()Lxrj;

    .line 478
    .line 479
    .line 480
    move-result-object v5

    .line 481
    invoke-virtual {v9}, Laawz;->O()V

    .line 482
    .line 483
    .line 484
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 485
    .line 486
    check-cast v10, Lxqp;

    .line 487
    .line 488
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    iput-object v5, v10, Lxqp;->i:Lxrj;

    .line 492
    .line 493
    iget v5, v10, Lxqp;->b:I

    .line 494
    .line 495
    or-int/lit16 v5, v5, 0x80

    .line 496
    .line 497
    iput v5, v10, Lxqp;->b:I

    .line 498
    .line 499
    invoke-virtual {v9}, Laawz;->O()V

    .line 500
    .line 501
    .line 502
    iget-object v5, v9, Laawz;->b:Laaxe;

    .line 503
    .line 504
    check-cast v5, Lxqp;

    .line 505
    .line 506
    invoke-static {v6}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 507
    .line 508
    .line 509
    move-result-object v6

    .line 510
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    iget v10, v5, Lxqp;->b:I

    .line 514
    .line 515
    or-int/lit16 v10, v10, 0x400

    .line 516
    .line 517
    iput v10, v5, Lxqp;->b:I

    .line 518
    .line 519
    iput-object v6, v5, Lxqp;->l:Ljava/lang/String;

    .line 520
    .line 521
    iget-object v0, v0, Ljmo;->s:Lojw;

    .line 522
    .line 523
    invoke-static {v0}, Lgyo;->a(Lojw;)I

    .line 524
    .line 525
    .line 526
    move-result v0

    .line 527
    invoke-virtual {v9}, Laawz;->O()V

    .line 528
    .line 529
    .line 530
    iget-object v5, v9, Laawz;->b:Laaxe;

    .line 531
    .line 532
    check-cast v5, Lxqp;

    .line 533
    .line 534
    add-int/2addr v0, v7

    .line 535
    iput v0, v5, Lxqp;->e:I

    .line 536
    .line 537
    iget v0, v5, Lxqp;->b:I

    .line 538
    .line 539
    or-int/lit8 v0, v0, 0x4

    .line 540
    .line 541
    iput v0, v5, Lxqp;->b:I

    .line 542
    .line 543
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 544
    .line 545
    .line 546
    move-result-object v0

    .line 547
    check-cast v0, Lxql;

    .line 548
    .line 549
    invoke-virtual {v9}, Laawz;->O()V

    .line 550
    .line 551
    .line 552
    iget-object v4, v9, Laawz;->b:Laaxe;

    .line 553
    .line 554
    check-cast v4, Lxqp;

    .line 555
    .line 556
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    iput-object v0, v4, Lxqp;->f:Lxql;

    .line 560
    .line 561
    iget v0, v4, Lxqp;->b:I

    .line 562
    .line 563
    or-int/lit8 v0, v0, 0x8

    .line 564
    .line 565
    iput v0, v4, Lxqp;->b:I

    .line 566
    .line 567
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 568
    .line 569
    .line 570
    move-result-object v0

    .line 571
    new-array v1, v1, [Ljava/lang/Object;

    .line 572
    .line 573
    aput-object v0, v1, v2

    .line 574
    .line 575
    aput-object p1, v1, v3

    .line 576
    .line 577
    invoke-interface {v8, p0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 578
    .line 579
    .line 580
    :cond_3
    return-void

    .line 581
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_7
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Ljmj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method
