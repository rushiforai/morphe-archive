.class public final synthetic Ljxe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljxe;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljxe;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 12

    .line 1
    iget v0, p0, Ljxe;->$cid:I

    .line 2
    .line 3
    const v1, 0x7f140a71

    .line 4
    .line 5
    .line 6
    const v2, 0x7f140a96

    .line 7
    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const/4 v4, 0x0

    .line 11
    const/4 v5, 0x1

    .line 12
    packed-switch v0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    sget-object p1, Lkfy;->a:Lxhg;

    .line 16
    .line 17
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {p0}, Lkgc;->x()V

    .line 20
    .line 21
    .line 22
    return-void

    .line 23
    :pswitch_0
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast p0, Lkfb;

    .line 26
    .line 27
    invoke-virtual {p0}, Lkfb;->a()V

    .line 28
    .line 29
    .line 30
    sget-object p1, Lkff;->c:Lkff;

    .line 31
    .line 32
    new-array v0, v4, [Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v2, p0, Lkfb;->d:Lqhw;

    .line 35
    .line 36
    invoke-interface {v2, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    new-instance p1, Lrfu;

    .line 40
    .line 41
    const/16 v0, 0x19

    .line 42
    .line 43
    invoke-direct {p1, v0}, Lrfu;-><init>(I)V

    .line 44
    .line 45
    .line 46
    const v0, 0x7f140a82

    .line 47
    .line 48
    .line 49
    filled-new-array {v1, v0}, [I

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iget-object p0, p0, Lkfb;->a:Landroid/content/Context;

    .line 54
    .line 55
    invoke-virtual {p1, p0, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 56
    .line 57
    .line 58
    invoke-static {p0, p1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :pswitch_1
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Lkfb;

    .line 65
    .line 66
    invoke-virtual {p0}, Lkfb;->a()V

    .line 67
    .line 68
    .line 69
    sget-object p1, Lkff;->b:Lkff;

    .line 70
    .line 71
    new-array v0, v4, [Ljava/lang/Object;

    .line 72
    .line 73
    iget-object p0, p0, Lkfb;->d:Lqhw;

    .line 74
    .line 75
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_2
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Lmr;

    .line 82
    .line 83
    invoke-virtual {p0}, Lmr;->onBackPressed()V

    .line 84
    .line 85
    .line 86
    return-void

    .line 87
    :pswitch_3
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 88
    .line 89
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;

    .line 90
    .line 91
    const-string p1, ""

    .line 92
    .line 93
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboard;->D(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    return-void

    .line 97
    :pswitch_4
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;

    .line 100
    .line 101
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->i:Landroid/view/View;

    .line 102
    .line 103
    if-eqz p1, :cond_7

    .line 104
    .line 105
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->z:Lpnq;

    .line 106
    .line 107
    invoke-interface {p1}, Lpnq;->E()Lqxf;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->j:Landroid/view/View;

    .line 112
    .line 113
    invoke-interface {v0, v1}, Lqxf;->A(Landroid/view/View;)Z

    .line 114
    .line 115
    .line 116
    move-result v1

    .line 117
    if-eqz v1, :cond_0

    .line 118
    .line 119
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->j:Landroid/view/View;

    .line 120
    .line 121
    invoke-interface {v0, p0}, Lqxf;->h(Landroid/view/View;)V

    .line 122
    .line 123
    .line 124
    return-void

    .line 125
    :cond_0
    invoke-interface {p1}, Lpnq;->E()Lqxf;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->y:Landroid/content/Context;

    .line 130
    .line 131
    const v4, 0x7f0e05cf

    .line 132
    .line 133
    .line 134
    invoke-interface {v1, v2, v4}, Lqxf;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 135
    .line 136
    .line 137
    move-result-object v1

    .line 138
    check-cast v1, Landroid/widget/LinearLayout;

    .line 139
    .line 140
    invoke-virtual {v1, v5}, Landroid/widget/LinearLayout;->setEnabled(Z)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {p0, v1, v3}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->P(Landroid/view/ViewGroup;Lkbl;)Landroid/view/View;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    iget-object v4, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->n:Ljava/util/List;

    .line 148
    .line 149
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 154
    .line 155
    .line 156
    move-result v6

    .line 157
    if-eqz v6, :cond_2

    .line 158
    .line 159
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v6

    .line 163
    check-cast v6, Lkbl;

    .line 164
    .line 165
    invoke-interface {v6}, Lkbl;->n()Z

    .line 166
    .line 167
    .line 168
    move-result v7

    .line 169
    if-eqz v7, :cond_1

    .line 170
    .line 171
    invoke-virtual {p0, v1, v6}, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->P(Landroid/view/ViewGroup;Lkbl;)Landroid/view/View;

    .line 172
    .line 173
    .line 174
    move-result-object v7

    .line 175
    iget-object v8, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->o:Lkbl;

    .line 176
    .line 177
    invoke-static {v6, v8}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 178
    .line 179
    .line 180
    move-result v6

    .line 181
    if-ne v5, v6, :cond_1

    .line 182
    .line 183
    move-object v3, v7

    .line 184
    :cond_1
    goto :goto_0

    .line 185
    :cond_2
    sget-object v4, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->g:Lbnb;

    .line 186
    .line 187
    invoke-static {v1, v4}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 195
    .line 196
    .line 197
    move-result-object v2

    .line 198
    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 199
    .line 200
    const/high16 v4, 0x41000000    # 8.0f

    .line 201
    .line 202
    mul-float/2addr v2, v4

    .line 203
    invoke-static {}, Lqyi;->v()Lqye;

    .line 204
    .line 205
    .line 206
    move-result-object v4

    .line 207
    invoke-virtual {v4, v1}, Lqye;->F(Landroid/view/View;)V

    .line 208
    .line 209
    .line 210
    iget-object v6, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->i:Landroid/view/View;

    .line 211
    .line 212
    invoke-virtual {v4, v6}, Lqye;->e(Landroid/view/View;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {v4}, Lqye;->U()V

    .line 216
    .line 217
    .line 218
    float-to-int v2, v2

    .line 219
    invoke-virtual {v4, v2}, Lqye;->L(I)V

    .line 220
    .line 221
    .line 222
    invoke-virtual {v4}, Lqye;->R()V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v4, v5}, Lqye;->z(Z)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v4, v5}, Lqye;->o(Z)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v4, v5}, Lqye;->B(Z)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v4, v5}, Lqye;->h(Z)V

    .line 235
    .line 236
    .line 237
    sget-object v5, Lqyd;->d:Lqyd;

    .line 238
    .line 239
    iput-object v5, v4, Lqye;->k:Lqyd;

    .line 240
    .line 241
    new-instance v5, Lkco;

    .line 242
    .line 243
    invoke-direct {v5, p0, v3, v0, v1}, Lkco;-><init>(Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;Landroid/view/View;Lqxf;Landroid/widget/LinearLayout;)V

    .line 244
    .line 245
    .line 246
    iput-object v5, v4, Lqye;->d:Lqxc;

    .line 247
    .line 248
    new-instance v3, Lqyh;

    .line 249
    .line 250
    neg-int v2, v2

    .line 251
    const/high16 v5, 0x3f800000    # 1.0f

    .line 252
    .line 253
    const/4 v6, 0x0

    .line 254
    invoke-direct {v3, v2, v5, v6, v6}, Lqyh;-><init>(IFFF)V

    .line 255
    .line 256
    .line 257
    invoke-static {v3}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 258
    .line 259
    .line 260
    move-result-object v2

    .line 261
    invoke-virtual {v4, v2}, Lqye;->n(Lwyx;)V

    .line 262
    .line 263
    .line 264
    invoke-virtual {v4}, Lqye;->c()Lqyi;

    .line 265
    .line 266
    .line 267
    move-result-object v2

    .line 268
    invoke-interface {v0, v2}, Lqxf;->v(Lqyi;)V

    .line 269
    .line 270
    .line 271
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->j:Landroid/view/View;

    .line 272
    .line 273
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/superinsert/impl/SuperInsertKeyboardPanel;->u:Lngt;

    .line 274
    .line 275
    invoke-interface {p1, p0}, Lpnq;->eh(Lngt;)V

    .line 276
    .line 277
    .line 278
    return-void

    .line 279
    :pswitch_5
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 280
    .line 281
    check-cast p0, Lkch;

    .line 282
    .line 283
    invoke-virtual {p0}, Lkch;->F()V

    .line 284
    .line 285
    .line 286
    return-void

    .line 287
    :pswitch_6
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 288
    .line 289
    check-cast p0, Lkcb;

    .line 290
    .line 291
    invoke-virtual {p0, v4}, Lkcb;->ah(Z)V

    .line 292
    .line 293
    .line 294
    return-void

    .line 295
    :pswitch_7
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 296
    .line 297
    sget-object p1, Ljzw;->b:Ljzw;

    .line 298
    .line 299
    check-cast p0, Lkaa;

    .line 300
    .line 301
    invoke-virtual {p0, p1}, Lkaa;->b(Ljzw;)V

    .line 302
    .line 303
    .line 304
    return-void

    .line 305
    :pswitch_8
    sget-object p1, Ljzy;->a:Lj$/time/Duration;

    .line 306
    .line 307
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 308
    .line 309
    check-cast p0, Lkaa;

    .line 310
    .line 311
    iget-object p1, p0, Lkaa;->b:Landroid/content/Context;

    .line 312
    .line 313
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 314
    .line 315
    .line 316
    move-result-object p1

    .line 317
    invoke-virtual {p1, v2, v4}, Lcgm;->x(IZ)Z

    .line 318
    .line 319
    .line 320
    move-result v0

    .line 321
    if-eqz v0, :cond_3

    .line 322
    .line 323
    invoke-virtual {p1, v2, v4}, Lcgm;->q(IZ)V

    .line 324
    .line 325
    .line 326
    const-string v0, "show_split_confirmation_toast"

    .line 327
    .line 328
    invoke-virtual {p1, v0, v5}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 329
    .line 330
    .line 331
    :cond_3
    sget-object p1, Ljzw;->d:Ljzw;

    .line 332
    .line 333
    invoke-virtual {p0, p1}, Lkaa;->b(Ljzw;)V

    .line 334
    .line 335
    .line 336
    return-void

    .line 337
    :pswitch_9
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 338
    .line 339
    sget-object p1, Ljzw;->f:Ljzw;

    .line 340
    .line 341
    new-array v0, v4, [Ljava/lang/Object;

    .line 342
    .line 343
    check-cast p0, Ljzv;

    .line 344
    .line 345
    iget-object v3, p0, Ljzv;->c:Lqhw;

    .line 346
    .line 347
    invoke-interface {v3, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 348
    .line 349
    .line 350
    new-instance p1, Lrfu;

    .line 351
    .line 352
    const/16 v0, 0x14

    .line 353
    .line 354
    invoke-direct {p1, v0}, Lrfu;-><init>(I)V

    .line 355
    .line 356
    .line 357
    filled-new-array {v1, v2}, [I

    .line 358
    .line 359
    .line 360
    move-result-object v0

    .line 361
    iget-object p0, p0, Ljzv;->b:Landroid/content/Context;

    .line 362
    .line 363
    invoke-virtual {p1, p0, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 364
    .line 365
    .line 366
    invoke-static {p0, p1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 367
    .line 368
    .line 369
    move-result p0

    .line 370
    if-eqz p0, :cond_4

    .line 371
    .line 372
    const-string p0, "split_prompt_confirmation_toast"

    .line 373
    .line 374
    invoke-static {p0, v4, v5}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 375
    .line 376
    .line 377
    return-void

    .line 378
    :cond_4
    sget-object p0, Ljzv;->a:Lxhg;

    .line 379
    .line 380
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 381
    .line 382
    .line 383
    move-result-object p0

    .line 384
    check-cast p0, Lxhd;

    .line 385
    .line 386
    const/16 p1, 0x58

    .line 387
    .line 388
    const-string v0, "SplitPromptConfirmationToast.java"

    .line 389
    .line 390
    const-string v1, "com/google/android/apps/inputmethod/libs/splitprompt/SplitPromptConfirmationToast"

    .line 391
    .line 392
    const-string v2, "getOnClickListener"

    .line 393
    .line 394
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 395
    .line 396
    .line 397
    move-result-object p0

    .line 398
    check-cast p0, Lxhd;

    .line 399
    .line 400
    const-string p1, "Cannot show split prompt confirmation toast."

    .line 401
    .line 402
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 403
    .line 404
    .line 405
    return-void

    .line 406
    :pswitch_a
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 407
    .line 408
    move-object p1, p0

    .line 409
    check-cast p1, Ljzu;

    .line 410
    .line 411
    invoke-virtual {p1}, Ljzu;->w()Z

    .line 412
    .line 413
    .line 414
    move-result v0

    .line 415
    if-nez v0, :cond_5

    .line 416
    .line 417
    iget-object v0, p1, Ljzu;->c:Lqzm;

    .line 418
    .line 419
    const v1, 0x7f140a25

    .line 420
    .line 421
    .line 422
    invoke-virtual {v0, v1, v5}, Lcgm;->r(II)V

    .line 423
    .line 424
    .line 425
    :cond_5
    invoke-virtual {p1}, Ljzu;->e()V

    .line 426
    .line 427
    .line 428
    iget p1, p1, Ljzu;->b:I

    .line 429
    .line 430
    const v0, 0x7fffffff

    .line 431
    .line 432
    .line 433
    if-eq p1, v5, :cond_6

    .line 434
    .line 435
    const/4 v1, 0x4

    .line 436
    if-ne p1, v1, :cond_7

    .line 437
    .line 438
    check-cast p0, Lojv;

    .line 439
    .line 440
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 441
    .line 442
    .line 443
    move-result-object p0

    .line 444
    new-instance p1, Lqey;

    .line 445
    .line 446
    const/16 v1, -0x27ad

    .line 447
    .line 448
    invoke-direct {p1, v1, v3, v3, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 449
    .line 450
    .line 451
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 452
    .line 453
    .line 454
    move-result-object p1

    .line 455
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 456
    .line 457
    .line 458
    return-void

    .line 459
    :cond_6
    check-cast p0, Lojv;

    .line 460
    .line 461
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 462
    .line 463
    .line 464
    move-result-object p0

    .line 465
    new-instance p1, Lqey;

    .line 466
    .line 467
    const/16 v1, -0x27ae

    .line 468
    .line 469
    invoke-direct {p1, v1, v3, v3, v0}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 470
    .line 471
    .line 472
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 473
    .line 474
    .line 475
    move-result-object p1

    .line 476
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 477
    .line 478
    .line 479
    return-void

    .line 480
    :pswitch_b
    invoke-static {p1}, Ljxy;->k(Landroid/view/View;)V

    .line 481
    .line 482
    .line 483
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 484
    .line 485
    move-object p1, p0

    .line 486
    check-cast p1, Ljxy;

    .line 487
    .line 488
    invoke-virtual {p1}, Ljxy;->a()V

    .line 489
    .line 490
    .line 491
    check-cast p0, Ldc;

    .line 492
    .line 493
    invoke-virtual {p0}, Ldc;->dismiss()V

    .line 494
    .line 495
    .line 496
    return-void

    .line 497
    :pswitch_c
    invoke-static {p1}, Ljxy;->k(Landroid/view/View;)V

    .line 498
    .line 499
    .line 500
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 501
    .line 502
    move-object p1, p0

    .line 503
    check-cast p1, Ljxy;

    .line 504
    .line 505
    invoke-virtual {p1}, Ljxy;->b()V

    .line 506
    .line 507
    .line 508
    check-cast p0, Ldc;

    .line 509
    .line 510
    invoke-virtual {p0}, Ldc;->dismiss()V

    .line 511
    .line 512
    .line 513
    return-void

    .line 514
    :pswitch_d
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 515
    .line 516
    sget-object p1, Lxvb;->d:Lxvb;

    .line 517
    .line 518
    move-object v0, p0

    .line 519
    check-cast v0, Ljxu;

    .line 520
    .line 521
    invoke-virtual {v0, p1}, Ljxu;->a(Lxvb;)V

    .line 522
    .line 523
    .line 524
    check-cast p0, Ldc;

    .line 525
    .line 526
    invoke-virtual {p0}, Ldc;->dismiss()V

    .line 527
    .line 528
    .line 529
    return-void

    .line 530
    :pswitch_e
    new-instance v8, Ljxm;

    .line 531
    .line 532
    invoke-static {}, Lphn;->a()Lwyx;

    .line 533
    .line 534
    .line 535
    move-result-object p1

    .line 536
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 537
    .line 538
    .line 539
    move-result-object p1

    .line 540
    invoke-direct {v8, p1, v4}, Ljxm;-><init>(Lwyx;Z)V

    .line 541
    .line 542
    .line 543
    iget-object v7, p0, Ljxe;->a:Ljava/lang/Object;

    .line 544
    .line 545
    move-object p0, v7

    .line 546
    check-cast p0, Landroid/content/Context;

    .line 547
    .line 548
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 549
    .line 550
    .line 551
    move-result-object p1

    .line 552
    const v0, 0x7f0e0155

    .line 553
    .line 554
    .line 555
    invoke-virtual {p1, v0, v3}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 556
    .line 557
    .line 558
    move-result-object p1

    .line 559
    new-instance v9, Landroid/app/Dialog;

    .line 560
    .line 561
    invoke-direct {v9, p0}, Landroid/app/Dialog;-><init>(Landroid/content/Context;)V

    .line 562
    .line 563
    .line 564
    invoke-virtual {v9, v5}, Landroid/app/Dialog;->requestWindowFeature(I)Z

    .line 565
    .line 566
    .line 567
    invoke-virtual {v9, p1}, Landroid/app/Dialog;->setContentView(Landroid/view/View;)V

    .line 568
    .line 569
    .line 570
    move-object p0, v7

    .line 571
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;

    .line 572
    .line 573
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->getWindow()Landroid/view/Window;

    .line 574
    .line 575
    .line 576
    move-result-object v0

    .line 577
    invoke-virtual {v0}, Landroid/view/Window;->getWindowManager()Landroid/view/WindowManager;

    .line 578
    .line 579
    .line 580
    move-result-object v0

    .line 581
    invoke-interface {v0}, Landroid/view/WindowManager;->getDefaultDisplay()Landroid/view/Display;

    .line 582
    .line 583
    .line 584
    move-result-object v0

    .line 585
    const v1, 0x7f0b0382

    .line 586
    .line 587
    .line 588
    invoke-virtual {p1, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 589
    .line 590
    .line 591
    move-result-object v1

    .line 592
    invoke-virtual {v0}, Landroid/view/Display;->getWidth()I

    .line 593
    .line 594
    .line 595
    move-result v0

    .line 596
    int-to-double v2, v0

    .line 597
    const-wide v10, 0x3fe8f5c28f5c28f6L    # 0.78

    .line 598
    .line 599
    .line 600
    .line 601
    .line 602
    mul-double/2addr v2, v10

    .line 603
    double-to-int v0, v2

    .line 604
    invoke-virtual {v1, v0}, Landroid/view/View;->setMinimumWidth(I)V

    .line 605
    .line 606
    .line 607
    const v0, 0x7f0b0384

    .line 608
    .line 609
    .line 610
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 615
    .line 616
    invoke-static {v0, v8}, Ljxi;->g(Landroid/support/v7/widget/RecyclerView;Ljxm;)V

    .line 617
    .line 618
    .line 619
    const v0, 0x7f0b0386

    .line 620
    .line 621
    .line 622
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 623
    .line 624
    .line 625
    move-result-object v0

    .line 626
    new-instance v6, Lfqt;

    .line 627
    .line 628
    const/16 v10, 0x12

    .line 629
    .line 630
    const/4 v11, 0x0

    .line 631
    invoke-direct/range {v6 .. v11}, Lfqt;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 632
    .line 633
    .line 634
    invoke-virtual {v0, v6}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 635
    .line 636
    .line 637
    const v0, 0x7f0b0385

    .line 638
    .line 639
    .line 640
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 641
    .line 642
    .line 643
    move-result-object p1

    .line 644
    new-instance v0, Ljxq;

    .line 645
    .line 646
    invoke-direct {v0, v7, v9, v5}, Ljxq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 647
    .line 648
    .line 649
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 650
    .line 651
    .line 652
    invoke-virtual {v9}, Landroid/app/Dialog;->show()V

    .line 653
    .line 654
    .line 655
    sget-object p1, Lxvf;->c:Lxvf;

    .line 656
    .line 657
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->t(Lxvf;)V

    .line 658
    .line 659
    .line 660
    goto :goto_1

    .line 661
    :pswitch_f
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 662
    .line 663
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;

    .line 664
    .line 665
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/sharing/SharingLinkReceiveActivity;->finish()V

    .line 666
    .line 667
    .line 668
    goto :goto_1

    .line 669
    :pswitch_10
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 670
    .line 671
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 672
    .line 673
    .line 674
    goto :goto_1

    .line 675
    :pswitch_11
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 676
    .line 677
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 678
    .line 679
    .line 680
    goto :goto_1

    .line 681
    :pswitch_12
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 682
    .line 683
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 684
    .line 685
    .line 686
    goto :goto_1

    .line 687
    :pswitch_13
    iget-object p0, p0, Ljxe;->a:Ljava/lang/Object;

    .line 688
    .line 689
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 690
    .line 691
    .line 692
    :cond_7
    :goto_1
    return-void

    .line 693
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
