.class public final synthetic Lhuq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmvc;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhuq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhuq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lmvg;Landroid/view/View;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget v3, v0, Lhuq;->$cid:I

    .line 8
    .line 9
    if-eqz v3, :cond_d

    .line 10
    .line 11
    const/4 v4, 0x3

    .line 12
    const/4 v5, 0x1

    .line 13
    const/4 v6, 0x2

    .line 14
    const/4 v7, 0x0

    .line 15
    if-eq v3, v5, :cond_9

    .line 16
    .line 17
    if-eq v3, v6, :cond_7

    .line 18
    .line 19
    if-eq v3, v4, :cond_6

    .line 20
    .line 21
    const/4 v4, 0x4

    .line 22
    if-eq v3, v4, :cond_5

    .line 23
    .line 24
    const/4 v4, 0x5

    .line 25
    if-eq v3, v4, :cond_4

    .line 26
    .line 27
    const-string v3, "holderPosition"

    .line 28
    .line 29
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    const-string v3, "holderView"

    .line 33
    .line 34
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iget-object v0, v0, Lhuq;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v0, Lrmo;

    .line 40
    .line 41
    iget-object v3, v0, Lrmo;->b:Lrmn;

    .line 42
    .line 43
    invoke-interface {v3}, Lrmn;->k()Z

    .line 44
    .line 45
    .line 46
    invoke-interface {v3}, Lrmn;->k()Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    if-eqz v4, :cond_3

    .line 51
    .line 52
    invoke-interface {v3}, Lrmn;->m()I

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-ne v4, v6, :cond_3

    .line 57
    .line 58
    iget-object v4, v0, Lrmo;->c:Lmvg;

    .line 59
    .line 60
    if-eq v4, v1, :cond_0

    .line 61
    .line 62
    invoke-interface {v3}, Lrmn;->n()V

    .line 63
    .line 64
    .line 65
    invoke-interface {v3}, Lrmn;->j()V

    .line 66
    .line 67
    .line 68
    return-void

    .line 69
    :cond_0
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 70
    .line 71
    const/16 v4, 0x23

    .line 72
    .line 73
    if-lt v1, v4, :cond_2

    .line 74
    .line 75
    iget-object v1, v0, Lrmo;->e:Lrnr;

    .line 76
    .line 77
    if-eqz v1, :cond_2

    .line 78
    .line 79
    iget-object v4, v1, Lrnr;->d:Ltqv;

    .line 80
    .line 81
    if-eqz v4, :cond_1

    .line 82
    .line 83
    iget-object v4, v4, Ltqv;->e:Landroid/view/SurfaceView;

    .line 84
    .line 85
    if-eqz v4, :cond_1

    .line 86
    .line 87
    invoke-virtual {v4, v7}, Landroid/view/SurfaceView;->setVisibility(I)V

    .line 88
    .line 89
    .line 90
    :cond_1
    iget-object v1, v1, Lrnr;->d:Ltqv;

    .line 91
    .line 92
    if-eqz v1, :cond_2

    .line 93
    .line 94
    invoke-virtual {v1, v7}, Ltqv;->setVisibility(I)V

    .line 95
    .line 96
    .line 97
    :cond_2
    iput-boolean v5, v0, Lrmo;->q:Z

    .line 98
    .line 99
    invoke-interface {v3, v2}, Lrmn;->e(Landroid/view/View;)V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :cond_3
    invoke-virtual {v0}, Lrmo;->g()V

    .line 104
    .line 105
    .line 106
    return-void

    .line 107
    :cond_4
    iget-object v0, v0, Lhuq;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast v0, Lnli;

    .line 110
    .line 111
    invoke-virtual {v0, v2}, Lnli;->f(Landroid/view/View;)V

    .line 112
    .line 113
    .line 114
    return-void

    .line 115
    :cond_5
    iget-object v0, v0, Lhuq;->a:Ljava/lang/Object;

    .line 116
    .line 117
    check-cast v0, Lnli;

    .line 118
    .line 119
    invoke-virtual {v0, v2}, Lnli;->f(Landroid/view/View;)V

    .line 120
    .line 121
    .line 122
    return-void

    .line 123
    :cond_6
    iget-object v0, v0, Lhuq;->a:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast v0, Lhut;

    .line 126
    .line 127
    invoke-virtual {v0, v1, v2}, Lhut;->r(Lmvg;Landroid/view/View;)V

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :cond_7
    iget-object v0, v0, Lhuq;->a:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast v0, Lhut;

    .line 134
    .line 135
    iget-boolean v3, v0, Lhut;->o:Z

    .line 136
    .line 137
    if-nez v3, :cond_e

    .line 138
    .line 139
    invoke-virtual {v0, v1, v2}, Lhut;->r(Lmvg;Landroid/view/View;)V

    .line 140
    .line 141
    .line 142
    iget-object v3, v0, Lhut;->k:Lrmo;

    .line 143
    .line 144
    if-nez v3, :cond_8

    .line 145
    .line 146
    invoke-virtual {v0, v1, v7}, Lhut;->p(Lmvg;I)Lrmo;

    .line 147
    .line 148
    .line 149
    move-result-object v3

    .line 150
    iput-object v3, v0, Lhut;->k:Lrmo;

    .line 151
    .line 152
    :cond_8
    iget-object v0, v0, Lhut;->k:Lrmo;

    .line 153
    .line 154
    invoke-virtual {v0, v1, v2}, Lrmo;->c(Lmvg;Landroid/view/View;)V

    .line 155
    .line 156
    .line 157
    return-void

    .line 158
    :cond_9
    iget-object v0, v0, Lhuq;->a:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast v0, Lhun;

    .line 161
    .line 162
    iget-boolean v3, v0, Lhun;->u:Z

    .line 163
    .line 164
    if-nez v3, :cond_e

    .line 165
    .line 166
    invoke-virtual {v0}, Lhun;->f()V

    .line 167
    .line 168
    .line 169
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 170
    .line 171
    .line 172
    move-result-object v3

    .line 173
    iput-object v3, v0, Lhun;->n:Lj$/time/Instant;

    .line 174
    .line 175
    iget-object v3, v0, Lhun;->r:Lqhw;

    .line 176
    .line 177
    sget-object v8, Lhup;->a:Lj$/time/Duration;

    .line 178
    .line 179
    invoke-virtual {v2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 180
    .line 181
    .line 182
    move-result-object v8

    .line 183
    invoke-static {v8}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 184
    .line 185
    .line 186
    move-result-object v9

    .line 187
    const-string v10, "jarvis_writing_tools_used_count"

    .line 188
    .line 189
    invoke-virtual {v9, v10, v7}, Lcgm;->b(Ljava/lang/String;I)I

    .line 190
    .line 191
    .line 192
    move-result v10

    .line 193
    if-ge v10, v6, :cond_b

    .line 194
    .line 195
    const-string v10, "times_jarvis_access_point_cooperative_mode_tooltip_shown"

    .line 196
    .line 197
    invoke-virtual {v9, v10, v7}, Lcgm;->b(Ljava/lang/String;I)I

    .line 198
    .line 199
    .line 200
    move-result v10

    .line 201
    if-ge v10, v6, :cond_b

    .line 202
    .line 203
    const-string v10, "times_jarvis_access_point_cooperative_mode_shown"

    .line 204
    .line 205
    invoke-virtual {v9, v10, v7}, Lcgm;->b(Ljava/lang/String;I)I

    .line 206
    .line 207
    .line 208
    move-result v10

    .line 209
    int-to-long v10, v10

    .line 210
    sget-object v12, Lhwk;->U:Lomh;

    .line 211
    .line 212
    invoke-interface {v12}, Lomh;->g()Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v12

    .line 216
    check-cast v12, Ljava/lang/Long;

    .line 217
    .line 218
    invoke-virtual {v12}, Ljava/lang/Long;->longValue()J

    .line 219
    .line 220
    .line 221
    move-result-wide v12

    .line 222
    cmp-long v10, v10, v12

    .line 223
    .line 224
    if-ltz v10, :cond_b

    .line 225
    .line 226
    const-string v10, "cumulative_time_jarvis_access_point_cooperative_mode_shown"

    .line 227
    .line 228
    const-wide/16 v11, 0x0

    .line 229
    .line 230
    invoke-virtual {v9, v10, v11, v12}, Lcgm;->c(Ljava/lang/String;J)J

    .line 231
    .line 232
    .line 233
    move-result-wide v13

    .line 234
    sget-object v10, Lhwk;->V:Lomh;

    .line 235
    .line 236
    invoke-interface {v10}, Lomh;->g()Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v10

    .line 240
    check-cast v10, Ljava/lang/Long;

    .line 241
    .line 242
    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    .line 243
    .line 244
    .line 245
    move-result-wide v15

    .line 246
    cmp-long v10, v13, v15

    .line 247
    .line 248
    if-ltz v10, :cond_b

    .line 249
    .line 250
    const-string v10, "jarvis_access_point_cooperative_mode_tooltip_show_timestamp"

    .line 251
    .line 252
    invoke-virtual {v9, v10, v11, v12}, Lcgm;->c(Ljava/lang/String;J)J

    .line 253
    .line 254
    .line 255
    move-result-wide v10

    .line 256
    invoke-static {v9, v10, v11}, Lhup;->b(Lqzm;J)Z

    .line 257
    .line 258
    .line 259
    move-result v12

    .line 260
    if-eqz v12, :cond_a

    .line 261
    .line 262
    sget-object v12, Lhup;->b:Lj$/time/Duration;

    .line 263
    .line 264
    invoke-static {v10, v11, v12}, Lhup;->a(JLj$/time/Duration;)Z

    .line 265
    .line 266
    .line 267
    move-result v10

    .line 268
    if-eqz v10, :cond_b

    .line 269
    .line 270
    :cond_a
    invoke-virtual {v2}, Landroid/view/View;->isShown()Z

    .line 271
    .line 272
    .line 273
    move-result v10

    .line 274
    if-eqz v10, :cond_b

    .line 275
    .line 276
    invoke-virtual {v2}, Landroid/view/View;->getMeasuredWidth()I

    .line 277
    .line 278
    .line 279
    move-result v10

    .line 280
    if-eqz v10, :cond_b

    .line 281
    .line 282
    invoke-static {}, Loyz;->a()Loyq;

    .line 283
    .line 284
    .line 285
    move-result-object v10

    .line 286
    const-string v11, "JARVIS_ACCESS_POINT_COOPERATIVE_MODE_TOOLTIP"

    .line 287
    .line 288
    invoke-virtual {v10, v11}, Loyq;->s(Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    sget-object v11, Loyw;->a:Loyw;

    .line 292
    .line 293
    iput-object v11, v10, Loyq;->a:Loyw;

    .line 294
    .line 295
    iput-object v2, v10, Loyq;->d:Landroid/view/View;

    .line 296
    .line 297
    const v11, 0x7f0e0192

    .line 298
    .line 299
    .line 300
    invoke-virtual {v10, v11}, Loyq;->A(I)V

    .line 301
    .line 302
    .line 303
    new-instance v11, Lhuo;

    .line 304
    .line 305
    invoke-direct {v11, v2, v3, v8}, Lhuo;-><init>(Landroid/view/View;Lqhw;Landroid/content/Context;)V

    .line 306
    .line 307
    .line 308
    iput-object v11, v10, Loyq;->b:Loyy;

    .line 309
    .line 310
    invoke-virtual {v10, v5}, Loyq;->r(Z)V

    .line 311
    .line 312
    .line 313
    const v11, 0x7f14053a

    .line 314
    .line 315
    .line 316
    invoke-virtual {v8, v11}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v8

    .line 320
    invoke-virtual {v10, v8}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 321
    .line 322
    .line 323
    sget-object v8, Lhwk;->W:Lomh;

    .line 324
    .line 325
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v8

    .line 329
    check-cast v8, Ljava/lang/Long;

    .line 330
    .line 331
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 332
    .line 333
    .line 334
    move-result-wide v11

    .line 335
    invoke-static {v11, v12}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 336
    .line 337
    .line 338
    move-result-object v8

    .line 339
    invoke-virtual {v10, v8}, Loyq;->p(Lj$/time/Duration;)V

    .line 340
    .line 341
    .line 342
    new-instance v8, Lggy;

    .line 343
    .line 344
    invoke-direct {v8, v4}, Lggy;-><init>(I)V

    .line 345
    .line 346
    .line 347
    iput-object v8, v10, Loyq;->e:Loyv;

    .line 348
    .line 349
    new-instance v8, Lhmm;

    .line 350
    .line 351
    const/16 v11, 0x13

    .line 352
    .line 353
    const/4 v12, 0x0

    .line 354
    invoke-direct {v8, v9, v3, v11, v12}, Lhmm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 355
    .line 356
    .line 357
    iput-object v8, v10, Loyq;->k:Ljava/lang/Runnable;

    .line 358
    .line 359
    new-instance v8, Lhiz;

    .line 360
    .line 361
    const/16 v11, 0xa

    .line 362
    .line 363
    invoke-direct {v8, v9, v11}, Lhiz;-><init>(Ljava/lang/Object;I)V

    .line 364
    .line 365
    .line 366
    iput-object v8, v10, Loyq;->j:Ljava/util/function/Consumer;

    .line 367
    .line 368
    new-instance v8, Lffk;

    .line 369
    .line 370
    const/16 v9, 0x12

    .line 371
    .line 372
    invoke-direct {v8, v9}, Lffk;-><init>(I)V

    .line 373
    .line 374
    .line 375
    iput-object v8, v10, Loyq;->l:Ljava/util/function/Consumer;

    .line 376
    .line 377
    invoke-virtual {v10}, Loyq;->a()Loyz;

    .line 378
    .line 379
    .line 380
    move-result-object v8

    .line 381
    invoke-static {v8}, Loyi;->a(Loyz;)V

    .line 382
    .line 383
    .line 384
    :cond_b
    invoke-static {}, Lrco;->a()Lrcm;

    .line 385
    .line 386
    .line 387
    move-result-object v8

    .line 388
    sget-object v9, Lxtw;->u:Lxtw;

    .line 389
    .line 390
    iput-object v9, v8, Lrcm;->a:Lxtw;

    .line 391
    .line 392
    invoke-virtual {v8}, Lrcm;->a()Lrco;

    .line 393
    .line 394
    .line 395
    move-result-object v8

    .line 396
    new-array v4, v4, [Ljava/lang/Object;

    .line 397
    .line 398
    aput-object v8, v4, v7

    .line 399
    .line 400
    sget-object v7, Lhxj;->b:Lhxj;

    .line 401
    .line 402
    sget-object v8, Lxty;->h:Lxty;

    .line 403
    .line 404
    aput-object v8, v4, v5

    .line 405
    .line 406
    sget-object v5, Lovu;->e:Lovu;

    .line 407
    .line 408
    aput-object v5, v4, v6

    .line 409
    .line 410
    invoke-interface {v3, v7, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 411
    .line 412
    .line 413
    iget-object v4, v0, Lhun;->c:Lrmo;

    .line 414
    .line 415
    if-nez v4, :cond_c

    .line 416
    .line 417
    new-instance v4, Lhum;

    .line 418
    .line 419
    invoke-direct {v4, v0}, Lhum;-><init>(Lhun;)V

    .line 420
    .line 421
    .line 422
    sget-object v5, Lmvg;->f:Lmvg;

    .line 423
    .line 424
    invoke-static {v4, v3, v5}, Lhvg;->a(Lrmn;Lqhw;Lmvg;)Lrmo;

    .line 425
    .line 426
    .line 427
    move-result-object v3

    .line 428
    iput-object v3, v0, Lhun;->c:Lrmo;

    .line 429
    .line 430
    :cond_c
    iget-object v0, v0, Lhun;->c:Lrmo;

    .line 431
    .line 432
    invoke-virtual {v0, v1, v2}, Lrmo;->c(Lmvg;Landroid/view/View;)V

    .line 433
    .line 434
    .line 435
    goto :goto_0

    .line 436
    :cond_d
    iget-object v0, v0, Lhuq;->a:Ljava/lang/Object;

    .line 437
    .line 438
    check-cast v0, Lhut;

    .line 439
    .line 440
    invoke-virtual {v0, v1, v2}, Lhut;->r(Lmvg;Landroid/view/View;)V

    .line 441
    .line 442
    .line 443
    const/16 v0, 0x8

    .line 444
    .line 445
    invoke-virtual {v2, v0}, Landroid/view/View;->sendAccessibilityEvent(I)V

    .line 446
    .line 447
    .line 448
    :cond_e
    :goto_0
    return-void
.end method
