.class public final synthetic Ls;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcl;Ljava/lang/Runnable;I)V
    .locals 0

    .line 1
    iput p3, p0, Ls;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ls;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ls;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 11
    iput p3, p0, Ls;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ls;->a:Ljava/lang/Object;

    iput-object p2, p0, Ls;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lla;Ljava/util/ArrayList;I)V
    .locals 0

    .line 12
    iput p3, p0, Ls;->$cid:I

    iput-object p2, p0, Ls;->a:Ljava/lang/Object;

    iput-object p1, p0, Ls;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lmg;Lme;I)V
    .locals 0

    .line 13
    iput p3, p0, Ls;->$cid:I

    iput-object p2, p0, Ls;->b:Ljava/lang/Object;

    iput-object p1, p0, Ls;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lryf;Ljava/lang/Object;I)V
    .locals 0

    .line 14
    iput p3, p0, Ls;->$cid:I

    iput-object p1, p0, Ls;->b:Ljava/lang/Object;

    iput-object p2, p0, Ls;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Ls;->$cid:I

    .line 4
    .line 5
    const/high16 v2, 0x3f800000    # 1.0f

    .line 6
    .line 7
    const/4 v3, -0x1

    .line 8
    const-wide/16 v4, 0xfa

    .line 9
    .line 10
    const/4 v6, 0x0

    .line 11
    const/4 v7, 0x0

    .line 12
    const/4 v8, 0x0

    .line 13
    packed-switch v1, :pswitch_data_0

    .line 14
    .line 15
    .line 16
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast v1, Lryf;

    .line 19
    .line 20
    iget-object v1, v1, Lryf;->b:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-interface {v1, v0}, Labc;->j(Labf;)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_0
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v1, Lryf;

    .line 31
    .line 32
    iget-object v1, v1, Lryf;->b:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-interface {v1, v0}, Labc;->h(Labf;)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_1
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v1, Lryf;

    .line 43
    .line 44
    iget-object v1, v1, Lryf;->b:Ljava/lang/Object;

    .line 45
    .line 46
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v0, Labd;

    .line 49
    .line 50
    invoke-interface {v1, v0}, Labc;->a(Labd;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_2
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 55
    .line 56
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-static {v1}, Lta;->o(Labf;)I

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    check-cast v0, Laki;

    .line 63
    .line 64
    invoke-virtual {v0, v1}, Laki;->l(I)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :pswitch_3
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast v1, Lpp;

    .line 71
    .line 72
    iget-object v1, v1, Lpp;->a:Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 73
    .line 74
    iget-object v0, v0, Ls;->b:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v0, Landroid/hardware/camera2/CameraCaptureSession;

    .line 77
    .line 78
    invoke-virtual {v1, v0, v3}, Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;->onCaptureSequenceAborted(Landroid/hardware/camera2/CameraCaptureSession;I)V

    .line 79
    .line 80
    .line 81
    return-void

    .line 82
    :pswitch_4
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 83
    .line 84
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 85
    .line 86
    invoke-static {v1}, Lta;->o(Labf;)I

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    check-cast v0, Laki;

    .line 91
    .line 92
    invoke-virtual {v0, v1}, Laki;->n(I)V

    .line 93
    .line 94
    .line 95
    return-void

    .line 96
    :pswitch_5
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 97
    .line 98
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-interface {v0, v1}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_6
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 105
    .line 106
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 107
    .line 108
    invoke-interface {v0, v1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_7
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast v1, Lmg;

    .line 115
    .line 116
    iget-object v2, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 117
    .line 118
    if-eqz v2, :cond_d

    .line 119
    .line 120
    iget-boolean v2, v2, Landroid/support/v7/widget/RecyclerView;->o:Z

    .line 121
    .line 122
    if-eqz v2, :cond_d

    .line 123
    .line 124
    iget-object v2, v0, Ls;->b:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast v2, Lme;

    .line 127
    .line 128
    iget-boolean v4, v2, Lme;->n:Z

    .line 129
    .line 130
    if-nez v4, :cond_d

    .line 131
    .line 132
    iget-object v2, v2, Lme;->h:Lku;

    .line 133
    .line 134
    invoke-virtual {v2}, Lku;->a()I

    .line 135
    .line 136
    .line 137
    move-result v4

    .line 138
    if-eq v4, v3, :cond_d

    .line 139
    .line 140
    iget-object v3, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 141
    .line 142
    iget-object v3, v3, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 143
    .line 144
    if-eqz v3, :cond_0

    .line 145
    .line 146
    invoke-virtual {v3, v6}, Lka;->j(Lroa;)Z

    .line 147
    .line 148
    .line 149
    move-result v3

    .line 150
    if-nez v3, :cond_1

    .line 151
    .line 152
    :cond_0
    iget-object v3, v1, Lmg;->l:Ljava/util/List;

    .line 153
    .line 154
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 155
    .line 156
    .line 157
    move-result v4

    .line 158
    :goto_0
    if-ge v7, v4, :cond_3

    .line 159
    .line 160
    invoke-interface {v3, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v5

    .line 164
    check-cast v5, Lme;

    .line 165
    .line 166
    iget-boolean v5, v5, Lme;->o:Z

    .line 167
    .line 168
    if-nez v5, :cond_2

    .line 169
    .line 170
    :cond_1
    iget-object v1, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 171
    .line 172
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->post(Ljava/lang/Runnable;)Z

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :cond_2
    add-int/lit8 v7, v7, 0x1

    .line 177
    .line 178
    goto :goto_0

    .line 179
    :cond_3
    iget-object v0, v1, Lmg;->j:Lmb;

    .line 180
    .line 181
    invoke-virtual {v0, v2}, Lmb;->m(Lku;)V

    .line 182
    .line 183
    .line 184
    return-void

    .line 185
    :pswitch_8
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 186
    .line 187
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 188
    .line 189
    .line 190
    move-result v3

    .line 191
    :goto_1
    if-ge v7, v3, :cond_4

    .line 192
    .line 193
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v4

    .line 197
    check-cast v4, Lku;

    .line 198
    .line 199
    iget-object v5, v0, Ls;->b:Ljava/lang/Object;

    .line 200
    .line 201
    iget-object v6, v4, Lku;->a:Landroid/view/View;

    .line 202
    .line 203
    invoke-virtual {v6}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 204
    .line 205
    .line 206
    move-result-object v8

    .line 207
    check-cast v5, Lla;

    .line 208
    .line 209
    iget-object v9, v5, Lla;->e:Ljava/util/ArrayList;

    .line 210
    .line 211
    invoke-virtual {v9, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 212
    .line 213
    .line 214
    invoke-virtual {v8, v2}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 215
    .line 216
    .line 217
    move-result-object v9

    .line 218
    const-wide/16 v10, 0x78

    .line 219
    .line 220
    invoke-virtual {v9, v10, v11}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 221
    .line 222
    .line 223
    move-result-object v9

    .line 224
    new-instance v10, Lig;

    .line 225
    .line 226
    invoke-direct {v10, v5, v4, v6, v8}, Lig;-><init>(Lla;Lku;Landroid/view/View;Landroid/view/ViewPropertyAnimator;)V

    .line 227
    .line 228
    .line 229
    invoke-virtual {v9, v10}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 230
    .line 231
    .line 232
    move-result-object v4

    .line 233
    invoke-virtual {v4}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 234
    .line 235
    .line 236
    add-int/lit8 v7, v7, 0x1

    .line 237
    .line 238
    goto :goto_1

    .line 239
    :cond_4
    move-object v2, v1

    .line 240
    check-cast v2, Ljava/util/ArrayList;

    .line 241
    .line 242
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 243
    .line 244
    .line 245
    iget-object v0, v0, Ls;->b:Ljava/lang/Object;

    .line 246
    .line 247
    check-cast v0, Lla;

    .line 248
    .line 249
    iget-object v0, v0, Lla;->b:Ljava/util/ArrayList;

    .line 250
    .line 251
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 252
    .line 253
    .line 254
    return-void

    .line 255
    :pswitch_9
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 256
    .line 257
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 258
    .line 259
    .line 260
    move-result v3

    .line 261
    :goto_2
    if-ge v7, v3, :cond_9

    .line 262
    .line 263
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v9

    .line 267
    check-cast v9, Lik;

    .line 268
    .line 269
    iget-object v10, v0, Ls;->b:Ljava/lang/Object;

    .line 270
    .line 271
    iget-object v11, v9, Lik;->a:Lku;

    .line 272
    .line 273
    if-nez v11, :cond_5

    .line 274
    .line 275
    move-object v11, v6

    .line 276
    goto :goto_3

    .line 277
    :cond_5
    iget-object v11, v11, Lku;->a:Landroid/view/View;

    .line 278
    .line 279
    :goto_3
    iget-object v12, v9, Lik;->b:Lku;

    .line 280
    .line 281
    if-eqz v12, :cond_6

    .line 282
    .line 283
    iget-object v12, v12, Lku;->a:Landroid/view/View;

    .line 284
    .line 285
    goto :goto_4

    .line 286
    :cond_6
    move-object v12, v6

    .line 287
    :goto_4
    if-eqz v11, :cond_7

    .line 288
    .line 289
    invoke-virtual {v11}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 290
    .line 291
    .line 292
    move-result-object v13

    .line 293
    invoke-virtual {v13, v4, v5}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 294
    .line 295
    .line 296
    move-result-object v13

    .line 297
    move-object v14, v10

    .line 298
    check-cast v14, Lla;

    .line 299
    .line 300
    iget-object v15, v14, Lla;->h:Ljava/util/ArrayList;

    .line 301
    .line 302
    iget-object v6, v9, Lik;->a:Lku;

    .line 303
    .line 304
    invoke-virtual {v15, v6}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 305
    .line 306
    .line 307
    iget v6, v9, Lik;->e:I

    .line 308
    .line 309
    iget v15, v9, Lik;->c:I

    .line 310
    .line 311
    sub-int/2addr v6, v15

    .line 312
    int-to-float v6, v6

    .line 313
    invoke-virtual {v13, v6}, Landroid/view/ViewPropertyAnimator;->translationX(F)Landroid/view/ViewPropertyAnimator;

    .line 314
    .line 315
    .line 316
    iget v6, v9, Lik;->f:I

    .line 317
    .line 318
    iget v15, v9, Lik;->d:I

    .line 319
    .line 320
    sub-int/2addr v6, v15

    .line 321
    int-to-float v6, v6

    .line 322
    invoke-virtual {v13, v6}, Landroid/view/ViewPropertyAnimator;->translationY(F)Landroid/view/ViewPropertyAnimator;

    .line 323
    .line 324
    .line 325
    invoke-virtual {v13, v8}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 326
    .line 327
    .line 328
    move-result-object v6

    .line 329
    new-instance v15, Lii;

    .line 330
    .line 331
    invoke-direct {v15, v14, v9, v13, v11}, Lii;-><init>(Lla;Lik;Landroid/view/ViewPropertyAnimator;Landroid/view/View;)V

    .line 332
    .line 333
    .line 334
    invoke-virtual {v6, v15}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 335
    .line 336
    .line 337
    move-result-object v6

    .line 338
    invoke-virtual {v6}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 339
    .line 340
    .line 341
    :cond_7
    if-eqz v12, :cond_8

    .line 342
    .line 343
    check-cast v10, Lla;

    .line 344
    .line 345
    iget-object v6, v10, Lla;->h:Ljava/util/ArrayList;

    .line 346
    .line 347
    invoke-virtual {v12}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 348
    .line 349
    .line 350
    move-result-object v11

    .line 351
    iget-object v13, v9, Lik;->b:Lku;

    .line 352
    .line 353
    invoke-virtual {v6, v13}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    invoke-virtual {v11, v8}, Landroid/view/ViewPropertyAnimator;->translationX(F)Landroid/view/ViewPropertyAnimator;

    .line 357
    .line 358
    .line 359
    move-result-object v6

    .line 360
    invoke-virtual {v6, v8}, Landroid/view/ViewPropertyAnimator;->translationY(F)Landroid/view/ViewPropertyAnimator;

    .line 361
    .line 362
    .line 363
    move-result-object v6

    .line 364
    invoke-virtual {v6, v4, v5}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 365
    .line 366
    .line 367
    move-result-object v6

    .line 368
    invoke-virtual {v6, v2}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;

    .line 369
    .line 370
    .line 371
    move-result-object v6

    .line 372
    new-instance v13, Lij;

    .line 373
    .line 374
    invoke-direct {v13, v10, v9, v11, v12}, Lij;-><init>(Lla;Lik;Landroid/view/ViewPropertyAnimator;Landroid/view/View;)V

    .line 375
    .line 376
    .line 377
    invoke-virtual {v6, v13}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 378
    .line 379
    .line 380
    move-result-object v6

    .line 381
    invoke-virtual {v6}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 382
    .line 383
    .line 384
    :cond_8
    add-int/lit8 v7, v7, 0x1

    .line 385
    .line 386
    const/4 v6, 0x0

    .line 387
    goto :goto_2

    .line 388
    :cond_9
    move-object v2, v1

    .line 389
    check-cast v2, Ljava/util/ArrayList;

    .line 390
    .line 391
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 392
    .line 393
    .line 394
    iget-object v0, v0, Ls;->b:Ljava/lang/Object;

    .line 395
    .line 396
    check-cast v0, Lla;

    .line 397
    .line 398
    iget-object v0, v0, Lla;->d:Ljava/util/ArrayList;

    .line 399
    .line 400
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 401
    .line 402
    .line 403
    return-void

    .line 404
    :pswitch_a
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 405
    .line 406
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 407
    .line 408
    .line 409
    move-result v2

    .line 410
    :goto_5
    if-ge v7, v2, :cond_c

    .line 411
    .line 412
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object v3

    .line 416
    check-cast v3, Lil;

    .line 417
    .line 418
    iget-object v6, v0, Ls;->b:Ljava/lang/Object;

    .line 419
    .line 420
    iget-object v11, v3, Lil;->a:Lku;

    .line 421
    .line 422
    iget v9, v3, Lil;->b:I

    .line 423
    .line 424
    iget v10, v3, Lil;->c:I

    .line 425
    .line 426
    iget v12, v3, Lil;->d:I

    .line 427
    .line 428
    iget v3, v3, Lil;->e:I

    .line 429
    .line 430
    iget-object v13, v11, Lku;->a:Landroid/view/View;

    .line 431
    .line 432
    sub-int/2addr v12, v9

    .line 433
    sub-int v14, v3, v10

    .line 434
    .line 435
    if-eqz v12, :cond_a

    .line 436
    .line 437
    invoke-virtual {v13}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 438
    .line 439
    .line 440
    move-result-object v3

    .line 441
    invoke-virtual {v3, v8}, Landroid/view/ViewPropertyAnimator;->translationX(F)Landroid/view/ViewPropertyAnimator;

    .line 442
    .line 443
    .line 444
    :cond_a
    if-eqz v14, :cond_b

    .line 445
    .line 446
    invoke-virtual {v13}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 447
    .line 448
    .line 449
    move-result-object v3

    .line 450
    invoke-virtual {v3, v8}, Landroid/view/ViewPropertyAnimator;->translationY(F)Landroid/view/ViewPropertyAnimator;

    .line 451
    .line 452
    .line 453
    :cond_b
    invoke-virtual {v13}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 454
    .line 455
    .line 456
    move-result-object v15

    .line 457
    move-object v10, v6

    .line 458
    check-cast v10, Lla;

    .line 459
    .line 460
    iget-object v3, v10, Lla;->f:Ljava/util/ArrayList;

    .line 461
    .line 462
    invoke-virtual {v3, v11}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 463
    .line 464
    .line 465
    invoke-virtual {v15, v4, v5}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;

    .line 466
    .line 467
    .line 468
    move-result-object v3

    .line 469
    new-instance v9, Lih;

    .line 470
    .line 471
    invoke-direct/range {v9 .. v15}, Lih;-><init>(Lla;Lku;ILandroid/view/View;ILandroid/view/ViewPropertyAnimator;)V

    .line 472
    .line 473
    .line 474
    invoke-virtual {v3, v9}, Landroid/view/ViewPropertyAnimator;->setListener(Landroid/animation/Animator$AnimatorListener;)Landroid/view/ViewPropertyAnimator;

    .line 475
    .line 476
    .line 477
    move-result-object v3

    .line 478
    invoke-virtual {v3}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 479
    .line 480
    .line 481
    add-int/lit8 v7, v7, 0x1

    .line 482
    .line 483
    goto :goto_5

    .line 484
    :cond_c
    move-object v2, v1

    .line 485
    check-cast v2, Ljava/util/ArrayList;

    .line 486
    .line 487
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 488
    .line 489
    .line 490
    iget-object v0, v0, Ls;->b:Ljava/lang/Object;

    .line 491
    .line 492
    check-cast v0, Lla;

    .line 493
    .line 494
    iget-object v0, v0, Lla;->c:Ljava/util/ArrayList;

    .line 495
    .line 496
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 497
    .line 498
    .line 499
    return-void

    .line 500
    :pswitch_b
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 501
    .line 502
    iget-object v2, v0, Ls;->b:Ljava/lang/Object;

    .line 503
    .line 504
    :try_start_0
    invoke-interface {v1}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 505
    .line 506
    .line 507
    check-cast v2, Lcl;

    .line 508
    .line 509
    invoke-virtual {v2}, Lcl;->a()V

    .line 510
    .line 511
    .line 512
    return-void

    .line 513
    :catchall_0
    move-exception v0

    .line 514
    check-cast v2, Lcl;

    .line 515
    .line 516
    invoke-virtual {v2}, Lcl;->a()V

    .line 517
    .line 518
    .line 519
    throw v0

    .line 520
    :pswitch_c
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 521
    .line 522
    check-cast v1, Lbr;

    .line 523
    .line 524
    iget-object v2, v1, Lbr;->b:Ljava/util/List;

    .line 525
    .line 526
    iget-object v0, v0, Ls;->b:Ljava/lang/Object;

    .line 527
    .line 528
    invoke-interface {v2, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 529
    .line 530
    .line 531
    iget-object v1, v1, Lbr;->c:Ljava/util/List;

    .line 532
    .line 533
    invoke-interface {v1, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 534
    .line 535
    .line 536
    goto :goto_6

    .line 537
    :pswitch_d
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 538
    .line 539
    check-cast v1, Lbr;

    .line 540
    .line 541
    iget-object v2, v1, Lbr;->b:Ljava/util/List;

    .line 542
    .line 543
    iget-object v0, v0, Ls;->b:Ljava/lang/Object;

    .line 544
    .line 545
    invoke-interface {v2, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 546
    .line 547
    .line 548
    move-result v2

    .line 549
    if-eqz v2, :cond_d

    .line 550
    .line 551
    check-cast v0, Lbq;

    .line 552
    .line 553
    iget v2, v0, Lbq;->i:I

    .line 554
    .line 555
    iget-object v0, v0, Lbq;->a:Lac;

    .line 556
    .line 557
    iget-object v0, v0, Lac;->R:Landroid/view/View;

    .line 558
    .line 559
    const-string v3, "mView"

    .line 560
    .line 561
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 562
    .line 563
    .line 564
    iget-object v1, v1, Lbr;->a:Landroid/view/ViewGroup;

    .line 565
    .line 566
    invoke-static {v2, v0, v1}, La;->bz(ILandroid/view/View;Landroid/view/ViewGroup;)V

    .line 567
    .line 568
    .line 569
    goto :goto_6

    .line 570
    :pswitch_e
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 571
    .line 572
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 573
    .line 574
    check-cast v0, Lac;

    .line 575
    .line 576
    check-cast v1, Landroid/os/Bundle;

    .line 577
    .line 578
    invoke-virtual {v0, v1}, Lac;->e(Landroid/os/Bundle;)V

    .line 579
    .line 580
    .line 581
    goto :goto_6

    .line 582
    :pswitch_f
    iget-object v1, v0, Ls;->a:Ljava/lang/Object;

    .line 583
    .line 584
    check-cast v1, Lac;

    .line 585
    .line 586
    iget-object v2, v1, Lac;->R:Landroid/view/View;

    .line 587
    .line 588
    iget-object v0, v0, Ls;->b:Ljava/lang/Object;

    .line 589
    .line 590
    check-cast v0, Landroid/os/Bundle;

    .line 591
    .line 592
    invoke-virtual {v1, v2, v0}, Lac;->ac(Landroid/view/View;Landroid/os/Bundle;)V

    .line 593
    .line 594
    .line 595
    goto :goto_6

    .line 596
    :pswitch_10
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 597
    .line 598
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 599
    .line 600
    check-cast v0, Lac;

    .line 601
    .line 602
    check-cast v1, Landroid/os/Bundle;

    .line 603
    .line 604
    invoke-virtual {v0, v1}, Lac;->k(Landroid/os/Bundle;)V

    .line 605
    .line 606
    .line 607
    goto :goto_6

    .line 608
    :pswitch_11
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 609
    .line 610
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 611
    .line 612
    check-cast v0, Lac;

    .line 613
    .line 614
    check-cast v1, Landroid/os/Bundle;

    .line 615
    .line 616
    invoke-virtual {v0, v1}, Lac;->W(Landroid/os/Bundle;)V

    .line 617
    .line 618
    .line 619
    goto :goto_6

    .line 620
    :pswitch_12
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 621
    .line 622
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 623
    .line 624
    check-cast v0, Lbr;

    .line 625
    .line 626
    check-cast v1, Lbq;

    .line 627
    .line 628
    invoke-virtual {v0, v1}, Lbr;->d(Lbq;)V

    .line 629
    .line 630
    .line 631
    goto :goto_6

    .line 632
    :pswitch_13
    iget-object v1, v0, Ls;->b:Ljava/lang/Object;

    .line 633
    .line 634
    iget-object v0, v0, Ls;->a:Ljava/lang/Object;

    .line 635
    .line 636
    check-cast v0, Lac;

    .line 637
    .line 638
    check-cast v1, Landroid/os/Bundle;

    .line 639
    .line 640
    invoke-virtual {v0, v1}, Lac;->h(Landroid/os/Bundle;)V

    .line 641
    .line 642
    .line 643
    :cond_d
    :goto_6
    return-void

    .line 644
    nop

    .line 645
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
