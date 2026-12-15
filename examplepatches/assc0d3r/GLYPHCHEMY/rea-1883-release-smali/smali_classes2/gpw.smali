.class public final synthetic Lgpw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lgpw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgpw;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget v0, p0, Lgpw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Lozm;

    .line 10
    .line 11
    invoke-static {p1}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 18
    .line 19
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->G:Lpac;

    .line 20
    .line 21
    invoke-interface {p0, p1, v1, v2}, Lpac;->a(Ljava/util/List;Lozm;Z)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_0
    check-cast p1, Lozm;

    .line 26
    .line 27
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;

    .line 30
    .line 31
    invoke-virtual {p0, p1, v3, v2}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->u(Lozm;ZZ)V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :pswitch_1
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lqey;

    .line 38
    .line 39
    iget v0, p0, Lqey;->c:I

    .line 40
    .line 41
    check-cast p1, Lify;

    .line 42
    .line 43
    const/16 v1, -0x271b

    .line 44
    .line 45
    const-string v4, "onGlobePressed"

    .line 46
    .line 47
    const-string v5, "com/google/android/apps/inputmethod/libs/languagepromo/NewLanguageBanner"

    .line 48
    .line 49
    const-string v6, "NewLanguageBanner.java"

    .line 50
    .line 51
    if-ne v0, v1, :cond_0

    .line 52
    .line 53
    sget-object p0, Lify;->a:Lxhg;

    .line 54
    .line 55
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Lxhd;

    .line 60
    .line 61
    const/16 v0, 0x87

    .line 62
    .line 63
    invoke-interface {p0, v5, v4, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    check-cast p0, Lxhd;

    .line 68
    .line 69
    const-string v0, "Dismiss the banner and the globe key motion because the globe key was short-pressed."

    .line 70
    .line 71
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1, v3}, Lify;->a(Z)V

    .line 75
    .line 76
    .line 77
    iget-object p0, p1, Lify;->c:Lqhw;

    .line 78
    .line 79
    sget-object p1, Lifu;->b:Lifu;

    .line 80
    .line 81
    new-array v0, v3, [Ljava/lang/Object;

    .line 82
    .line 83
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 84
    .line 85
    aput-object v1, v0, v2

    .line 86
    .line 87
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :cond_0
    const/16 v1, -0x2726

    .line 92
    .line 93
    if-ne v0, v1, :cond_2

    .line 94
    .line 95
    sget-object v0, Lify;->a:Lxhg;

    .line 96
    .line 97
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Lxhd;

    .line 102
    .line 103
    const/16 v1, 0x8c

    .line 104
    .line 105
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    check-cast v0, Lxhd;

    .line 110
    .line 111
    const-string v1, "Dismiss the banner and the globe key motion because the globe/space key was long-pressed."

    .line 112
    .line 113
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {p1, v3}, Lify;->a(Z)V

    .line 117
    .line 118
    .line 119
    iget-object p0, p0, Lqey;->e:Ljava/lang/Object;

    .line 120
    .line 121
    if-eqz p0, :cond_2

    .line 122
    .line 123
    const-string v0, "globe"

    .line 124
    .line 125
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result p0

    .line 129
    if-eqz p0, :cond_2

    .line 130
    .line 131
    iget-object p0, p1, Lify;->c:Lqhw;

    .line 132
    .line 133
    sget-object p1, Lifu;->b:Lifu;

    .line 134
    .line 135
    new-array v0, v3, [Ljava/lang/Object;

    .line 136
    .line 137
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 138
    .line 139
    aput-object v1, v0, v2

    .line 140
    .line 141
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    return-void

    .line 145
    :pswitch_2
    check-cast p1, Liao;

    .line 146
    .line 147
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtensionView;

    .line 150
    .line 151
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtensionView;->requestLayout()V

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :pswitch_3
    check-cast p1, Ljava/lang/String;

    .line 156
    .line 157
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Laawz;

    .line 160
    .line 161
    invoke-virtual {p0}, Laawz;->O()V

    .line 162
    .line 163
    .line 164
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 165
    .line 166
    check-cast p0, Loux;

    .line 167
    .line 168
    sget-object v0, Loux;->a:Loux;

    .line 169
    .line 170
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    iget v0, p0, Loux;->b:I

    .line 174
    .line 175
    or-int/lit16 v0, v0, 0x100

    .line 176
    .line 177
    iput v0, p0, Loux;->b:I

    .line 178
    .line 179
    iput-object p1, p0, Loux;->m:Ljava/lang/String;

    .line 180
    .line 181
    return-void

    .line 182
    :pswitch_4
    check-cast p1, Ljava/lang/String;

    .line 183
    .line 184
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Laawz;

    .line 187
    .line 188
    invoke-virtual {p0}, Laawz;->O()V

    .line 189
    .line 190
    .line 191
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 192
    .line 193
    check-cast p0, Loux;

    .line 194
    .line 195
    sget-object v0, Loux;->a:Loux;

    .line 196
    .line 197
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    iget v0, p0, Loux;->b:I

    .line 201
    .line 202
    or-int/lit8 v0, v0, 0x20

    .line 203
    .line 204
    iput v0, p0, Loux;->b:I

    .line 205
    .line 206
    iput-object p1, p0, Loux;->i:Ljava/lang/String;

    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_5
    check-cast p1, Lrmc;

    .line 210
    .line 211
    sget-object v0, Lhzh;->a:Lxhg;

    .line 212
    .line 213
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    check-cast v1, Lxhd;

    .line 218
    .line 219
    const/16 v2, 0x208

    .line 220
    .line 221
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptHandlerImpl"

    .line 222
    .line 223
    const-string v4, "sendPromptRequest"

    .line 224
    .line 225
    const-string v5, "JarvisPromptHandlerImpl.java"

    .line 226
    .line 227
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object v1

    .line 231
    check-cast v1, Lxhd;

    .line 232
    .line 233
    const-string v2, "Found SuperIconConversationData, converting to text"

    .line 234
    .line 235
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    invoke-static {p1}, Lrfl;->d(Lrmc;)Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 243
    .line 244
    .line 245
    move-result v1

    .line 246
    if-nez v1, :cond_2

    .line 247
    .line 248
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 249
    .line 250
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    check-cast v0, Lxhd;

    .line 255
    .line 256
    const/16 v1, 0x20d

    .line 257
    .line 258
    invoke-interface {v0, v3, v4, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    check-cast v0, Lxhd;

    .line 263
    .line 264
    const-string v1, "Set related text from SuperIconConversationData"

    .line 265
    .line 266
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    check-cast p0, Laawz;

    .line 270
    .line 271
    invoke-virtual {p0}, Laawz;->O()V

    .line 272
    .line 273
    .line 274
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 275
    .line 276
    check-cast p0, Loux;

    .line 277
    .line 278
    sget-object v0, Loux;->a:Loux;

    .line 279
    .line 280
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    iget v0, p0, Loux;->b:I

    .line 284
    .line 285
    or-int/lit8 v0, v0, 0x2

    .line 286
    .line 287
    iput v0, p0, Loux;->b:I

    .line 288
    .line 289
    iput-object p1, p0, Loux;->d:Ljava/lang/String;

    .line 290
    .line 291
    return-void

    .line 292
    :pswitch_6
    check-cast p1, Ljava/lang/String;

    .line 293
    .line 294
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 295
    .line 296
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 297
    .line 298
    iput-object p1, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->g:Ljava/lang/String;

    .line 299
    .line 300
    return-void

    .line 301
    :pswitch_7
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 302
    .line 303
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    return-void

    .line 307
    :pswitch_8
    check-cast p1, Lozf;

    .line 308
    .line 309
    new-instance v0, Lhri;

    .line 310
    .line 311
    invoke-direct {v0, v2}, Lhri;-><init>(I)V

    .line 312
    .line 313
    .line 314
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 315
    .line 316
    check-cast p0, Lhrj;

    .line 317
    .line 318
    iget-object p0, p0, Lhrj;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 319
    .line 320
    invoke-static {p0, p1, v0}, Lppj;->s(Lnem;Lozf;Lnel;)V

    .line 321
    .line 322
    .line 323
    return-void

    .line 324
    :pswitch_9
    check-cast p1, Lozf;

    .line 325
    .line 326
    new-instance v0, Lhri;

    .line 327
    .line 328
    invoke-direct {v0, v3}, Lhri;-><init>(I)V

    .line 329
    .line 330
    .line 331
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 332
    .line 333
    check-cast p0, Lhre;

    .line 334
    .line 335
    iget-object p0, p0, Lhre;->v:Lcom/google/android/libraries/inputmethod/animatedview/AnimatedImageView;

    .line 336
    .line 337
    invoke-static {p0, p1, v0}, Lppj;->s(Lnem;Lozf;Lnel;)V

    .line 338
    .line 339
    .line 340
    return-void

    .line 341
    :pswitch_a
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/japanese/keyboard/widget/MonolithicCandidatesRecyclerView;

    .line 342
    .line 343
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 344
    .line 345
    check-cast p0, Lhob;

    .line 346
    .line 347
    iget-object p0, p0, Lhob;->g:Ljz;

    .line 348
    .line 349
    if-eqz p0, :cond_1

    .line 350
    .line 351
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->aD(Ljz;)V

    .line 352
    .line 353
    .line 354
    :cond_1
    invoke-virtual {p1, v1}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 355
    .line 356
    .line 357
    invoke-virtual {p1, v1}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 358
    .line 359
    .line 360
    return-void

    .line 361
    :pswitch_b
    check-cast p1, Lozm;

    .line 362
    .line 363
    invoke-static {p1}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 364
    .line 365
    .line 366
    move-result-object p1

    .line 367
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 368
    .line 369
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;

    .line 370
    .line 371
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->G:Lpac;

    .line 372
    .line 373
    invoke-interface {p0, p1, v1, v2}, Lpac;->a(Ljava/util/List;Lozm;Z)V

    .line 374
    .line 375
    .line 376
    return-void

    .line 377
    :pswitch_c
    check-cast p1, Lryf;

    .line 378
    .line 379
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 380
    .line 381
    invoke-interface {p0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 382
    .line 383
    .line 384
    goto :goto_0

    .line 385
    :pswitch_d
    check-cast p1, Ljava/lang/String;

    .line 386
    .line 387
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 388
    .line 389
    check-cast p0, Lgtj;

    .line 390
    .line 391
    invoke-virtual {p0, p1}, Lgtj;->e(Ljava/lang/String;)V

    .line 392
    .line 393
    .line 394
    goto :goto_0

    .line 395
    :pswitch_e
    check-cast p1, Ljava/lang/String;

    .line 396
    .line 397
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 398
    .line 399
    check-cast p0, Lgtj;

    .line 400
    .line 401
    invoke-virtual {p0, p1}, Lgtj;->g(Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    goto :goto_0

    .line 405
    :pswitch_f
    check-cast p1, Ljava/lang/String;

    .line 406
    .line 407
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 408
    .line 409
    check-cast p0, Lgtj;

    .line 410
    .line 411
    invoke-virtual {p0, p1}, Lgtj;->b(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    goto :goto_0

    .line 415
    :pswitch_10
    check-cast p1, Ljava/lang/String;

    .line 416
    .line 417
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 418
    .line 419
    check-cast p0, Laawz;

    .line 420
    .line 421
    invoke-virtual {p0}, Laawz;->O()V

    .line 422
    .line 423
    .line 424
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 425
    .line 426
    check-cast p0, Lxrg;

    .line 427
    .line 428
    sget-object v0, Lxrg;->a:Lxrg;

    .line 429
    .line 430
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 431
    .line 432
    .line 433
    iget v0, p0, Lxrg;->b:I

    .line 434
    .line 435
    or-int/lit8 v0, v0, 0x4

    .line 436
    .line 437
    iput v0, p0, Lxrg;->b:I

    .line 438
    .line 439
    iput-object p1, p0, Lxrg;->e:Ljava/lang/String;

    .line 440
    .line 441
    goto :goto_0

    .line 442
    :pswitch_11
    check-cast p1, Ljava/lang/String;

    .line 443
    .line 444
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 445
    .line 446
    check-cast p0, Laawz;

    .line 447
    .line 448
    invoke-virtual {p0}, Laawz;->O()V

    .line 449
    .line 450
    .line 451
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 452
    .line 453
    check-cast p0, Lxrg;

    .line 454
    .line 455
    sget-object v0, Lxrg;->a:Lxrg;

    .line 456
    .line 457
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 458
    .line 459
    .line 460
    iget v0, p0, Lxrg;->b:I

    .line 461
    .line 462
    or-int/lit8 v0, v0, 0x2

    .line 463
    .line 464
    iput v0, p0, Lxrg;->b:I

    .line 465
    .line 466
    iput-object p1, p0, Lxrg;->d:Ljava/lang/String;

    .line 467
    .line 468
    goto :goto_0

    .line 469
    :pswitch_12
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 470
    .line 471
    check-cast p0, Lgor;

    .line 472
    .line 473
    iget-object p0, p0, Lgor;->b:Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;

    .line 474
    .line 475
    check-cast p1, Lgpn;

    .line 476
    .line 477
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/expression/expandableheader/ExpandableHeaderView;->g(Lgpn;)V

    .line 478
    .line 479
    .line 480
    goto :goto_0

    .line 481
    :pswitch_13
    check-cast p1, Ljava/lang/String;

    .line 482
    .line 483
    iget-object p0, p0, Lgpw;->a:Ljava/lang/Object;

    .line 484
    .line 485
    check-cast p0, Laawz;

    .line 486
    .line 487
    invoke-virtual {p0}, Laawz;->O()V

    .line 488
    .line 489
    .line 490
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 491
    .line 492
    check-cast p0, Lxrg;

    .line 493
    .line 494
    sget-object v0, Lxrg;->a:Lxrg;

    .line 495
    .line 496
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 497
    .line 498
    .line 499
    iget v0, p0, Lxrg;->b:I

    .line 500
    .line 501
    or-int/2addr v0, v3

    .line 502
    iput v0, p0, Lxrg;->b:I

    .line 503
    .line 504
    iput-object p1, p0, Lxrg;->c:Ljava/lang/String;

    .line 505
    .line 506
    :cond_2
    :goto_0
    return-void

    .line 507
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lgpw;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
