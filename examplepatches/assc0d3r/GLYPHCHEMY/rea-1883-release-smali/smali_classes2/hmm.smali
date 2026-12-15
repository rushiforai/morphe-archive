.class public final synthetic Lhmm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhmm;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhmm;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhmm;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lhmm;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhmm;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhmm;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lhmm;->$cid:I

    .line 2
    .line 3
    const/16 v1, -0x27c7

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v0, Lhve;

    .line 18
    .line 19
    iput-object v1, v0, Lhve;->e:Lj$/time/Instant;

    .line 20
    .line 21
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_0
    sget-object v0, Lhup;->a:Lj$/time/Duration;

    .line 28
    .line 29
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 34
    .line 35
    .line 36
    move-result-wide v0

    .line 37
    iget-object v2, p0, Lhmm;->b:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v2, Lcgm;

    .line 40
    .line 41
    const-string v3, "jarvis_access_point_cooperative_mode_tooltip_show_timestamp"

    .line 42
    .line 43
    invoke-virtual {v2, v3, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 44
    .line 45
    .line 46
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 47
    .line 48
    sget-object v0, Lhxj;->r:Lhxj;

    .line 49
    .line 50
    new-array v1, v4, [Ljava/lang/Object;

    .line 51
    .line 52
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    return-void

    .line 56
    :pswitch_1
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 57
    .line 58
    move-object v1, v0

    .line 59
    check-cast v1, Lhtt;

    .line 60
    .line 61
    iget-boolean v2, v1, Lhtt;->x:Z

    .line 62
    .line 63
    if-eqz v2, :cond_5

    .line 64
    .line 65
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast p0, Landroid/support/v7/widget/RecyclerView;

    .line 68
    .line 69
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->k:Ljx;

    .line 70
    .line 71
    if-ne v2, v0, :cond_5

    .line 72
    .line 73
    iput-boolean v4, v1, Lhtt;->x:Z

    .line 74
    .line 75
    invoke-virtual {v1, p0, v4}, Lhtt;->P(Landroid/support/v7/widget/RecyclerView;Z)V

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_2
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast v0, Lhts;

    .line 82
    .line 83
    iget-object v1, v0, Lhts;->a:Landroid/view/View;

    .line 84
    .line 85
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    sget-object v3, Lhwk;->an:Lomh;

    .line 90
    .line 91
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    check-cast v3, Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    if-eqz v3, :cond_1

    .line 102
    .line 103
    iget-object v3, v0, Lhts;->s:Lcom/google/android/material/button/MaterialButton;

    .line 104
    .line 105
    invoke-virtual {v3}, Lcom/google/android/material/button/MaterialButton;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 106
    .line 107
    .line 108
    move-result-object v4

    .line 109
    if-eqz v4, :cond_1

    .line 110
    .line 111
    iget v5, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 112
    .line 113
    const/4 v6, -0x2

    .line 114
    if-ne v5, v6, :cond_0

    .line 115
    .line 116
    invoke-virtual {v3}, Lcom/google/android/material/button/MaterialButton;->isLayoutRequested()Z

    .line 117
    .line 118
    .line 119
    move-result v5

    .line 120
    if-nez v5, :cond_0

    .line 121
    .line 122
    if-gtz v2, :cond_1

    .line 123
    .line 124
    :cond_0
    iget v2, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 125
    .line 126
    iput v6, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 127
    .line 128
    invoke-virtual {v3, v4}, Lcom/google/android/material/button/MaterialButton;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 129
    .line 130
    .line 131
    new-instance v5, Landroid/graphics/Rect;

    .line 132
    .line 133
    invoke-direct {v5}, Landroid/graphics/Rect;-><init>()V

    .line 134
    .line 135
    .line 136
    invoke-static {v5}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 137
    .line 138
    .line 139
    invoke-static {v1, v5}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 140
    .line 141
    .line 142
    move-result-object v5

    .line 143
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 144
    .line 145
    .line 146
    move-result v5

    .line 147
    iput v2, v4, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 148
    .line 149
    invoke-virtual {v3, v4}, Lcom/google/android/material/button/MaterialButton;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 150
    .line 151
    .line 152
    move v2, v5

    .line 153
    :cond_1
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 154
    .line 155
    new-instance v3, Lhtg;

    .line 156
    .line 157
    check-cast p0, Lhtt;

    .line 158
    .line 159
    invoke-direct {v3, p0, v0, v2}, Lhtg;-><init>(Lhtt;Lhts;I)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v1, v3}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 163
    .line 164
    .line 165
    return-void

    .line 166
    :pswitch_3
    sget v0, Lhtt;->z:I

    .line 167
    .line 168
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast p0, Landroid/view/View;

    .line 173
    .line 174
    invoke-virtual {p0, v0}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 175
    .line 176
    .line 177
    return-void

    .line 178
    :pswitch_4
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 179
    .line 180
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast p0, Lhtf;

    .line 183
    .line 184
    invoke-virtual {p0, v0}, Lhtf;->d(Lycb;)Z

    .line 185
    .line 186
    .line 187
    move-result v1

    .line 188
    if-eqz v1, :cond_5

    .line 189
    .line 190
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 191
    .line 192
    .line 193
    move-result v0

    .line 194
    if-nez v0, :cond_5

    .line 195
    .line 196
    iget-object p0, p0, Lhtf;->h:Lacjv;

    .line 197
    .line 198
    invoke-virtual {p0}, Lacjv;->af()Z

    .line 199
    .line 200
    .line 201
    move-result v0

    .line 202
    if-eqz v0, :cond_5

    .line 203
    .line 204
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast p0, Lhsn;

    .line 207
    .line 208
    iget v0, p0, Lhsn;->Z:I

    .line 209
    .line 210
    sget-object v1, Lhsm;->b:Lhsm;

    .line 211
    .line 212
    invoke-virtual {p0, v0, v1}, Lhsn;->P(ILhsm;)V

    .line 213
    .line 214
    .line 215
    return-void

    .line 216
    :pswitch_5
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 217
    .line 218
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 219
    .line 220
    invoke-static {v1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-interface {p0, v0}, Lhwf;->P(Lojj;)V

    .line 225
    .line 226
    .line 227
    return-void

    .line 228
    :pswitch_6
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 229
    .line 230
    sget-object v1, Lhsm;->e:Lhsm;

    .line 231
    .line 232
    check-cast v0, Lhsn;

    .line 233
    .line 234
    iput-object v1, v0, Lhsn;->l:Lhsm;

    .line 235
    .line 236
    invoke-virtual {v0}, Lhsn;->F()V

    .line 237
    .line 238
    .line 239
    iget-object v1, v0, Lhsn;->e:Lhsk;

    .line 240
    .line 241
    const/4 v2, 0x4

    .line 242
    invoke-virtual {v1, v2}, Lhsk;->f(I)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {v0}, Lhsn;->d()Landroid/view/View;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    if-eqz v0, :cond_2

    .line 250
    .line 251
    invoke-virtual {v0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 252
    .line 253
    .line 254
    move-result-object v2

    .line 255
    const v3, 0x7f140545

    .line 256
    .line 257
    .line 258
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v2

    .line 262
    invoke-static {v0, v2}, Ltrw;->x(Landroid/view/View;Ljava/lang/CharSequence;)V

    .line 263
    .line 264
    .line 265
    :cond_2
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 266
    .line 267
    check-cast p0, Landroid/view/View;

    .line 268
    .line 269
    invoke-static {p0}, Lfhf;->bD(Landroid/view/View;)V

    .line 270
    .line 271
    .line 272
    const p0, 0x7f140541

    .line 273
    .line 274
    .line 275
    invoke-virtual {v1, p0}, Lhsk;->d(I)V

    .line 276
    .line 277
    .line 278
    invoke-virtual {v1, v4}, Lhsk;->c(I)V

    .line 279
    .line 280
    .line 281
    return-void

    .line 282
    :pswitch_7
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 283
    .line 284
    invoke-interface {v0}, Lycb;->isDone()Z

    .line 285
    .line 286
    .line 287
    move-result v0

    .line 288
    if-nez v0, :cond_5

    .line 289
    .line 290
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 291
    .line 292
    check-cast p0, Lhsa;

    .line 293
    .line 294
    iget v0, p0, Lhsa;->G:I

    .line 295
    .line 296
    sget-object v1, Lhrz;->b:Lhrz;

    .line 297
    .line 298
    invoke-virtual {p0, v0, v1}, Lhsa;->w(ILhrz;)V

    .line 299
    .line 300
    .line 301
    return-void

    .line 302
    :pswitch_8
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 303
    .line 304
    const/16 v1, -0x2728

    .line 305
    .line 306
    invoke-static {v1, v3}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    check-cast v0, Lhre;

    .line 311
    .line 312
    iget-object v2, v0, Lhre;->E:Lhrf;

    .line 313
    .line 314
    iget-object v2, v2, Lhrf;->u:Lhsa;

    .line 315
    .line 316
    iget-object v2, v2, Lhsa;->b:Lhwf;

    .line 317
    .line 318
    if-eqz v2, :cond_3

    .line 319
    .line 320
    invoke-interface {v2, v1}, Lhwf;->P(Lojj;)V

    .line 321
    .line 322
    .line 323
    :cond_3
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 324
    .line 325
    iget-object v0, v0, Lhre;->C:Landroid/content/Context;

    .line 326
    .line 327
    check-cast p0, Llsl;

    .line 328
    .line 329
    invoke-static {v0, p0}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 330
    .line 331
    .line 332
    return-void

    .line 333
    :pswitch_9
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast v0, Lev;

    .line 336
    .line 337
    iget-object v0, v0, Lev;->a:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast v0, Lhqs;

    .line 340
    .line 341
    iget-object v1, v0, Lhqs;->l:Landroid/view/View$OnAttachStateChangeListener;

    .line 342
    .line 343
    if-eqz v1, :cond_5

    .line 344
    .line 345
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 346
    .line 347
    check-cast p0, Landroid/view/View;

    .line 348
    .line 349
    invoke-virtual {p0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 350
    .line 351
    .line 352
    move-result p0

    .line 353
    if-nez p0, :cond_5

    .line 354
    .line 355
    invoke-virtual {v0}, Lhqs;->b()V

    .line 356
    .line 357
    .line 358
    return-void

    .line 359
    :pswitch_a
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast v0, Lhqg;

    .line 362
    .line 363
    iget-object v1, v0, Lhqg;->n:Lhpg;

    .line 364
    .line 365
    invoke-virtual {v1}, Lhpg;->a()V

    .line 366
    .line 367
    .line 368
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 369
    .line 370
    move-object v1, p0

    .line 371
    check-cast v1, Lrco;

    .line 372
    .line 373
    invoke-static {v2, v1}, Lhud;->a(ILrco;)V

    .line 374
    .line 375
    .line 376
    sget-object v1, Lhxj;->b:Lhxj;

    .line 377
    .line 378
    const/4 v3, 0x3

    .line 379
    new-array v3, v3, [Ljava/lang/Object;

    .line 380
    .line 381
    aput-object p0, v3, v4

    .line 382
    .line 383
    sget-object p0, Lxty;->b:Lxty;

    .line 384
    .line 385
    aput-object p0, v3, v2

    .line 386
    .line 387
    sget-object p0, Lovu;->e:Lovu;

    .line 388
    .line 389
    const/4 v2, 0x2

    .line 390
    aput-object p0, v3, v2

    .line 391
    .line 392
    iget-object p0, v0, Lhqg;->g:Lhqh;

    .line 393
    .line 394
    invoke-virtual {p0, v1, v3}, Lhqh;->n(Lqic;[Ljava/lang/Object;)V

    .line 395
    .line 396
    .line 397
    return-void

    .line 398
    :pswitch_b
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 399
    .line 400
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 401
    .line 402
    check-cast v0, Lqge;

    .line 403
    .line 404
    invoke-interface {p0, v0, v3, v3}, Lpnr;->a(Lqge;Lpnp;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V

    .line 405
    .line 406
    .line 407
    return-void

    .line 408
    :pswitch_c
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 409
    .line 410
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 411
    .line 412
    invoke-static {v1, v0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 413
    .line 414
    .line 415
    move-result-object v0

    .line 416
    invoke-interface {p0, v0}, Lhwf;->P(Lojj;)V

    .line 417
    .line 418
    .line 419
    return-void

    .line 420
    :pswitch_d
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 421
    .line 422
    check-cast v0, Lhpn;

    .line 423
    .line 424
    iget-object v1, v0, Lhpn;->o:Lpfx;

    .line 425
    .line 426
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 427
    .line 428
    invoke-static {v1, p0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 429
    .line 430
    .line 431
    move-result p0

    .line 432
    if-eqz p0, :cond_5

    .line 433
    .line 434
    iput-object v3, v0, Lhpn;->o:Lpfx;

    .line 435
    .line 436
    return-void

    .line 437
    :pswitch_e
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 438
    .line 439
    check-cast v0, Lhpc;

    .line 440
    .line 441
    iput-boolean v4, v0, Lhpc;->h:Z

    .line 442
    .line 443
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 444
    .line 445
    check-cast p0, Lhrj;

    .line 446
    .line 447
    iget-boolean v1, p0, Lhrj;->y:Z

    .line 448
    .line 449
    if-eqz v1, :cond_5

    .line 450
    .line 451
    iget-object p0, p0, Lhrj;->z:Lhrk;

    .line 452
    .line 453
    iget-object p0, p0, Lhrk;->o:Lhsn;

    .line 454
    .line 455
    invoke-virtual {p0, v4}, Lhsn;->k(I)V

    .line 456
    .line 457
    .line 458
    iput-boolean v2, v0, Lhpc;->c:Z

    .line 459
    .line 460
    goto :goto_0

    .line 461
    :pswitch_f
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 462
    .line 463
    new-instance v1, Lght;

    .line 464
    .line 465
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 466
    .line 467
    const/4 v2, 0x7

    .line 468
    invoke-direct {v1, p0, v0, v2, v3}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 469
    .line 470
    .line 471
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 472
    .line 473
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->B:Lnjs;

    .line 474
    .line 475
    invoke-virtual {p0, v1}, Lnjs;->b(Ljava/util/function/Consumer;)V

    .line 476
    .line 477
    .line 478
    goto :goto_0

    .line 479
    :pswitch_10
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 480
    .line 481
    move-object v1, v0

    .line 482
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 483
    .line 484
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->y:Lfpu;

    .line 485
    .line 486
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 487
    .line 488
    check-cast p0, Ljava/lang/String;

    .line 489
    .line 490
    invoke-virtual {v2, p0}, Lfpu;->b(Ljava/lang/String;)V

    .line 491
    .line 492
    .line 493
    invoke-virtual {v2}, Lfpu;->a()Ljava/lang/String;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 498
    .line 499
    .line 500
    move-result v2

    .line 501
    if-nez v2, :cond_4

    .line 502
    .line 503
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->A:Lnjs;

    .line 504
    .line 505
    new-instance v2, Lght;

    .line 506
    .line 507
    const/16 v4, 0x8

    .line 508
    .line 509
    invoke-direct {v2, v0, p0, v4, v3}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 510
    .line 511
    .line 512
    invoke-virtual {v1, v2}, Lnjs;->b(Ljava/util/function/Consumer;)V

    .line 513
    .line 514
    .line 515
    goto :goto_0

    .line 516
    :cond_4
    iget-object p0, v1, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->c:Ljava/util/concurrent/ExecutorService;

    .line 517
    .line 518
    new-instance v1, Lhex;

    .line 519
    .line 520
    const/16 v2, 0xc

    .line 521
    .line 522
    invoke-direct {v1, v0, v2}, Lhex;-><init>(Ljava/lang/Object;I)V

    .line 523
    .line 524
    .line 525
    invoke-interface {p0, v1}, Ljava/util/concurrent/ExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 526
    .line 527
    .line 528
    goto :goto_0

    .line 529
    :pswitch_11
    iget-object v0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 530
    .line 531
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;

    .line 532
    .line 533
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->y:Lfpu;

    .line 534
    .line 535
    invoke-virtual {v0}, Lfpu;->c()V

    .line 536
    .line 537
    .line 538
    iget-object p0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 539
    .line 540
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 541
    .line 542
    .line 543
    move-result v1

    .line 544
    if-nez v1, :cond_5

    .line 545
    .line 546
    invoke-interface {p0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 547
    .line 548
    .line 549
    move-result-object p0

    .line 550
    invoke-virtual {v0, p0}, Lfpu;->b(Ljava/lang/String;)V

    .line 551
    .line 552
    .line 553
    goto :goto_0

    .line 554
    :pswitch_12
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 555
    .line 556
    sget-object v1, Lhln;->a:Lj$/util/concurrent/ConcurrentHashMap;

    .line 557
    .line 558
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 559
    .line 560
    invoke-virtual {v1, p0, v0}, Lj$/util/concurrent/ConcurrentHashMap;->remove(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 561
    .line 562
    .line 563
    goto :goto_0

    .line 564
    :pswitch_13
    iget-object v0, p0, Lhmm;->b:Ljava/lang/Object;

    .line 565
    .line 566
    iget-object p0, p0, Lhmm;->a:Ljava/lang/Object;

    .line 567
    .line 568
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;

    .line 569
    .line 570
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->M(Ljava/util/List;)V

    .line 571
    .line 572
    .line 573
    :cond_5
    :goto_0
    return-void

    .line 574
    nop

    .line 575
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
