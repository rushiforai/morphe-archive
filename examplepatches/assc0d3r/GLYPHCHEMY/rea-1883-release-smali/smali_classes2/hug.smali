.class public final synthetic Lhug;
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

    .line 1
    iput p2, p0, Lhug;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhug;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 8

    .line 1
    iget v0, p0, Lhug;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lfmp;

    .line 13
    .line 14
    iget-object p0, p0, Lfmp;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Lhzs;

    .line 17
    .line 18
    invoke-virtual {p0, v4}, Lhzs;->a(Z)V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :pswitch_0
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lhzs;

    .line 25
    .line 26
    invoke-virtual {p0}, Lhzs;->c()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :pswitch_1
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lhzs;

    .line 33
    .line 34
    invoke-virtual {p0, v3}, Lhzs;->a(Z)V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :pswitch_2
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast p0, Lhzs;

    .line 41
    .line 42
    invoke-virtual {p0, v3}, Lhzs;->a(Z)V

    .line 43
    .line 44
    .line 45
    return-void

    .line 46
    :pswitch_3
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 49
    .line 50
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->e:Liaq;

    .line 51
    .line 52
    if-eqz p0, :cond_f

    .line 53
    .line 54
    invoke-virtual {p0}, Liaq;->A()V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :pswitch_4
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 61
    .line 62
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->e:Liaq;

    .line 63
    .line 64
    if-eqz p0, :cond_f

    .line 65
    .line 66
    iget-boolean v0, p0, Liaq;->N:Z

    .line 67
    .line 68
    if-eqz v0, :cond_0

    .line 69
    .line 70
    invoke-virtual {p0, v4}, Liaq;->G(Z)V

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :cond_0
    iget-object v0, p0, Liaq;->w:Libd;

    .line 75
    .line 76
    if-eqz v0, :cond_1

    .line 77
    .line 78
    invoke-virtual {v0}, Libd;->gJ()I

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-gtz v0, :cond_2

    .line 83
    .line 84
    :cond_1
    move v3, v4

    .line 85
    :cond_2
    invoke-virtual {p0, v3}, Liaq;->k(Z)V

    .line 86
    .line 87
    .line 88
    return-void

    .line 89
    :pswitch_5
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 92
    .line 93
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->q:I

    .line 94
    .line 95
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    invoke-virtual {p0, v0, v3, v1}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->E(IZLj$/util/Optional;)V

    .line 100
    .line 101
    .line 102
    return-void

    .line 103
    :pswitch_6
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 104
    .line 105
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 106
    .line 107
    iget v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->q:I

    .line 108
    .line 109
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    invoke-virtual {p0, v0, v3, v1}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->E(IZLj$/util/Optional;)V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :pswitch_7
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 118
    .line 119
    move-object v0, p0

    .line 120
    check-cast v0, Ltrb;

    .line 121
    .line 122
    invoke-virtual {v0}, Ltrb;->c()I

    .line 123
    .line 124
    .line 125
    move-result v0

    .line 126
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtensionView;

    .line 127
    .line 128
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtensionView;->a:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 129
    .line 130
    if-eqz p0, :cond_f

    .line 131
    .line 132
    iget v1, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->r:I

    .line 133
    .line 134
    if-eq v1, v0, :cond_f

    .line 135
    .line 136
    if-eqz v1, :cond_6

    .line 137
    .line 138
    iget-boolean v1, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->u:Z

    .line 139
    .line 140
    if-eqz v1, :cond_5

    .line 141
    .line 142
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->c:Landroid/view/View;

    .line 143
    .line 144
    if-eqz v1, :cond_3

    .line 145
    .line 146
    invoke-virtual {v1}, Landroid/view/View;->getVisibility()I

    .line 147
    .line 148
    .line 149
    move-result v1

    .line 150
    if-eqz v1, :cond_4

    .line 151
    .line 152
    :cond_3
    move v3, v4

    .line 153
    :cond_4
    invoke-virtual {p0, v3}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->G(Z)V

    .line 154
    .line 155
    .line 156
    goto :goto_0

    .line 157
    :cond_5
    iget v1, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->q:I

    .line 158
    .line 159
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    invoke-virtual {p0, v1, v4, v2}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->E(IZLj$/util/Optional;)V

    .line 164
    .line 165
    .line 166
    :cond_6
    :goto_0
    iput v0, p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->r:I

    .line 167
    .line 168
    return-void

    .line 169
    :pswitch_8
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 170
    .line 171
    move-object v0, p0

    .line 172
    check-cast v0, Lhye;

    .line 173
    .line 174
    iget-object v2, v0, Lhye;->a:Landroid/support/v7/widget/RecyclerView;

    .line 175
    .line 176
    iget-object v5, v2, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 177
    .line 178
    check-cast v5, Landroid/support/v7/widget/LinearLayoutManager;

    .line 179
    .line 180
    if-eqz v5, :cond_f

    .line 181
    .line 182
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    iget v2, v2, Landroid/util/DisplayMetrics;->density:F

    .line 195
    .line 196
    const/high16 v5, 0x41c80000    # 25.0f

    .line 197
    .line 198
    mul-float/2addr v2, v5

    .line 199
    iget v5, v0, Lhye;->d:I

    .line 200
    .line 201
    const/4 v6, 0x2

    .line 202
    if-lt v5, v6, :cond_7

    .line 203
    .line 204
    iput-boolean v3, v0, Lhye;->e:Z

    .line 205
    .line 206
    iget-object p0, v0, Lhye;->b:Lqzm;

    .line 207
    .line 208
    const-string v0, "writing_tools_scroll_hint_anim_shown_times"

    .line 209
    .line 210
    invoke-virtual {p0, v0, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 211
    .line 212
    .line 213
    move-result v2

    .line 214
    add-int/2addr v2, v3

    .line 215
    invoke-virtual {p0, v0, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 216
    .line 217
    .line 218
    if-ne v2, v1, :cond_f

    .line 219
    .line 220
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 225
    .line 226
    .line 227
    move-result-wide v0

    .line 228
    const-string v2, "writing_tools_scroll_hint_last_shown_timestamp"

    .line 229
    .line 230
    invoke-virtual {p0, v2, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 231
    .line 232
    .line 233
    return-void

    .line 234
    :cond_7
    iget-object v1, v0, Lhye;->c:Lbwe;

    .line 235
    .line 236
    iget-boolean v3, v1, Lbvz;->q:Z

    .line 237
    .line 238
    if-eqz v3, :cond_8

    .line 239
    .line 240
    invoke-virtual {v1}, Lbvz;->d()V

    .line 241
    .line 242
    .line 243
    :cond_8
    float-to-int v2, v2

    .line 244
    int-to-float v2, v2

    .line 245
    invoke-virtual {v1, v2}, Lbwe;->p(F)V

    .line 246
    .line 247
    .line 248
    iget-object v1, v0, Lhye;->g:Lycb;

    .line 249
    .line 250
    if-eqz v1, :cond_9

    .line 251
    .line 252
    invoke-interface {v1, v4}, Lycb;->cancel(Z)Z

    .line 253
    .line 254
    .line 255
    :cond_9
    sget-object v1, Lnqi;->b:Lnqi;

    .line 256
    .line 257
    new-instance v2, Lhug;

    .line 258
    .line 259
    const/16 v3, 0xa

    .line 260
    .line 261
    invoke-direct {v2, p0, v3}, Lhug;-><init>(Ljava/lang/Object;I)V

    .line 262
    .line 263
    .line 264
    const-wide/16 v3, 0xc8

    .line 265
    .line 266
    sget-object p0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 267
    .line 268
    invoke-interface {v1, v2, v3, v4, p0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    iput-object p0, v0, Lhye;->g:Lycb;

    .line 273
    .line 274
    return-void

    .line 275
    :pswitch_9
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 276
    .line 277
    move-object v0, p0

    .line 278
    check-cast v0, Lhye;

    .line 279
    .line 280
    iget-object v2, v0, Lhye;->c:Lbwe;

    .line 281
    .line 282
    iget-boolean v3, v2, Lbvz;->q:Z

    .line 283
    .line 284
    if-eqz v3, :cond_a

    .line 285
    .line 286
    invoke-virtual {v2}, Lbvz;->d()V

    .line 287
    .line 288
    .line 289
    :cond_a
    const/4 v3, 0x0

    .line 290
    invoke-virtual {v2, v3}, Lbwe;->p(F)V

    .line 291
    .line 292
    .line 293
    new-instance v3, Lhqn;

    .line 294
    .line 295
    invoke-direct {v3, p0, v1}, Lhqn;-><init>(Ljava/lang/Object;I)V

    .line 296
    .line 297
    .line 298
    iput-object v3, v0, Lhye;->f:Lbvw;

    .line 299
    .line 300
    iget-object p0, v0, Lhye;->f:Lbvw;

    .line 301
    .line 302
    invoke-virtual {v2, p0}, Lbvz;->l(Lbvw;)V

    .line 303
    .line 304
    .line 305
    return-void

    .line 306
    :pswitch_a
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Landroid/widget/FrameLayout;

    .line 309
    .line 310
    const v0, 0x7f0b01d3

    .line 311
    .line 312
    .line 313
    invoke-virtual {p0, v0}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    if-eqz v0, :cond_f

    .line 318
    .line 319
    invoke-virtual {p0, v0}, Landroid/widget/FrameLayout;->removeView(Landroid/view/View;)V

    .line 320
    .line 321
    .line 322
    sget-object p0, Lhwb;->a:Lxhg;

    .line 323
    .line 324
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 325
    .line 326
    .line 327
    move-result-object p0

    .line 328
    check-cast p0, Lxhd;

    .line 329
    .line 330
    const/16 v0, 0x1bd

    .line 331
    .line 332
    const-string v1, "JarvisConsentToggleController.java"

    .line 333
    .line 334
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/consent/JarvisConsentToggleController"

    .line 335
    .line 336
    const-string v3, "onRemoteSurfaceViewReceived"

    .line 337
    .line 338
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    check-cast p0, Lxhd;

    .line 343
    .line 344
    const-string v0, "Placeholder removed after surface package applied"

    .line 345
    .line 346
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    return-void

    .line 350
    :pswitch_b
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Landroid/content/Context;

    .line 353
    .line 354
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    const-string v0, "has_shown_jarvis_candidate_tooltip"

    .line 359
    .line 360
    invoke-virtual {p0, v0, v3}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 361
    .line 362
    .line 363
    return-void

    .line 364
    :pswitch_c
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 365
    .line 366
    check-cast p0, Lhve;

    .line 367
    .line 368
    iget-object v0, p0, Lhve;->e:Lj$/time/Instant;

    .line 369
    .line 370
    if-eqz v0, :cond_b

    .line 371
    .line 372
    iget-object v1, p0, Lhve;->d:Lqzm;

    .line 373
    .line 374
    const-string v5, "jarvis_expand_label_animation_shown_timestamp_in_session"

    .line 375
    .line 376
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 377
    .line 378
    .line 379
    move-result-wide v6

    .line 380
    invoke-virtual {v1, v5, v6, v7}, Lcgm;->h(Ljava/lang/String;J)V

    .line 381
    .line 382
    .line 383
    const-string v0, "jarvis_expand_label_animation_shown_times_in_session"

    .line 384
    .line 385
    invoke-virtual {v1, v0, v4}, Lcgm;->b(Ljava/lang/String;I)I

    .line 386
    .line 387
    .line 388
    move-result v4

    .line 389
    add-int/2addr v4, v3

    .line 390
    invoke-virtual {v1, v0, v4}, Lcgm;->g(Ljava/lang/String;I)V

    .line 391
    .line 392
    .line 393
    iput-object v2, p0, Lhve;->e:Lj$/time/Instant;

    .line 394
    .line 395
    :cond_b
    invoke-virtual {p0, v3}, Lhve;->a(Z)V

    .line 396
    .line 397
    .line 398
    goto :goto_1

    .line 399
    :pswitch_d
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 400
    .line 401
    check-cast p0, Lhut;

    .line 402
    .line 403
    iget-object p0, p0, Lhut;->p:Lhuz;

    .line 404
    .line 405
    iget-object p0, p0, Lhuz;->a:Lhva;

    .line 406
    .line 407
    invoke-virtual {p0, v4}, Lhva;->w(Z)V

    .line 408
    .line 409
    .line 410
    goto :goto_1

    .line 411
    :pswitch_e
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 412
    .line 413
    check-cast p0, Lhun;

    .line 414
    .line 415
    iput-boolean v3, p0, Lhun;->k:Z

    .line 416
    .line 417
    invoke-virtual {p0}, Lhun;->g()V

    .line 418
    .line 419
    .line 420
    goto :goto_1

    .line 421
    :pswitch_f
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast p0, Lhun;

    .line 424
    .line 425
    iput-object v2, p0, Lhun;->h:Lhub;

    .line 426
    .line 427
    goto :goto_1

    .line 428
    :pswitch_10
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 429
    .line 430
    check-cast p0, Lhun;

    .line 431
    .line 432
    iget-object v0, p0, Lhun;->h:Lhub;

    .line 433
    .line 434
    if-eqz v0, :cond_c

    .line 435
    .line 436
    invoke-virtual {v0}, Lhub;->b()V

    .line 437
    .line 438
    .line 439
    iput-object v2, p0, Lhun;->h:Lhub;

    .line 440
    .line 441
    :cond_c
    iput-object v2, p0, Lhun;->g:Ljava/lang/Runnable;

    .line 442
    .line 443
    goto :goto_1

    .line 444
    :pswitch_11
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 445
    .line 446
    check-cast p0, Lhun;

    .line 447
    .line 448
    iget-object v0, p0, Lhun;->v:Lhva;

    .line 449
    .line 450
    iget-object v0, v0, Lhva;->d:Lhwf;

    .line 451
    .line 452
    if-eqz v0, :cond_d

    .line 453
    .line 454
    invoke-interface {v0, v4}, Lhwf;->x(Z)Lpgo;

    .line 455
    .line 456
    .line 457
    move-result-object v2

    .line 458
    :cond_d
    if-eqz v2, :cond_e

    .line 459
    .line 460
    invoke-virtual {v2}, Lpgo;->toString()Ljava/lang/String;

    .line 461
    .line 462
    .line 463
    move-result-object v0

    .line 464
    invoke-static {v0}, Lnrp;->ar(Ljava/lang/String;)I

    .line 465
    .line 466
    .line 467
    move-result v1

    .line 468
    int-to-long v1, v1

    .line 469
    sget-object v3, Lhwk;->o:Lomh;

    .line 470
    .line 471
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object v3

    .line 475
    check-cast v3, Ljava/lang/Long;

    .line 476
    .line 477
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 478
    .line 479
    .line 480
    move-result-wide v3

    .line 481
    cmp-long v1, v1, v3

    .line 482
    .line 483
    if-gtz v1, :cond_f

    .line 484
    .line 485
    iget-object v1, p0, Lhun;->q:Lfpf;

    .line 486
    .line 487
    if-eqz v1, :cond_e

    .line 488
    .line 489
    invoke-interface {v1, v0}, Lfpf;->e(Ljava/lang/String;)Lwyx;

    .line 490
    .line 491
    .line 492
    move-result-object v0

    .line 493
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 494
    .line 495
    .line 496
    move-result v0

    .line 497
    if-eqz v0, :cond_f

    .line 498
    .line 499
    :cond_e
    const v0, 0x7f0b04fd

    .line 500
    .line 501
    .line 502
    invoke-virtual {p0}, Lhun;->a()Lmvd;

    .line 503
    .line 504
    .line 505
    move-result-object p0

    .line 506
    invoke-static {v0, p0}, Lmvp;->d(ILmvd;)V

    .line 507
    .line 508
    .line 509
    goto :goto_1

    .line 510
    :pswitch_12
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 511
    .line 512
    check-cast p0, Lhue;

    .line 513
    .line 514
    iput-object v2, p0, Lhue;->a:Lhub;

    .line 515
    .line 516
    goto :goto_1

    .line 517
    :pswitch_13
    iget-object p0, p0, Lhug;->a:Ljava/lang/Object;

    .line 518
    .line 519
    check-cast p0, Lhun;

    .line 520
    .line 521
    iput-boolean v4, p0, Lhun;->k:Z

    .line 522
    .line 523
    :cond_f
    :goto_1
    return-void

    .line 524
    nop

    .line 525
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
