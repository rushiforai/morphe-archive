.class public final synthetic Lfbp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lfbp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfbp;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lfbp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfbp;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfbp;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 13

    .line 1
    iget v0, p0, Lfbp;->$cid:I

    .line 2
    .line 3
    const-string v1, "auto_translate_banner"

    .line 4
    .line 5
    const-string v2, ""

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x1

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p1, Lrco;

    .line 15
    .line 16
    invoke-static {p1}, Lhqg;->a(Lrco;)Lwyx;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-static {p1}, Lrco;->r(Lrco;)Lrcm;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    sget-object v1, Lxtw;->o:Lxtw;

    .line 25
    .line 26
    iput-object v1, p1, Lrcm;->a:Lxtw;

    .line 27
    .line 28
    invoke-virtual {p1}, Lrcm;->a()Lrco;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lhqg;

    .line 35
    .line 36
    invoke-virtual {p0, v0, p1}, Lhqg;->r(Lwyx;Lrco;)Z

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_0
    sget-object p1, Lhgh;->a:Lxhg;

    .line 41
    .line 42
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    const/16 v1, 0x11d

    .line 49
    .line 50
    const-string v2, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromoUiManager"

    .line 51
    .line 52
    const-string v5, "createOnPromoBannerViewInflatedCallback"

    .line 53
    .line 54
    const-string v6, "PromoUiManager.java"

    .line 55
    .line 56
    invoke-interface {v0, v2, v5, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    check-cast v0, Lxhd;

    .line 61
    .line 62
    const-string v1, "SmartEdit promo banner more button clicked"

    .line 63
    .line 64
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iget-object v0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 68
    .line 69
    if-eqz v0, :cond_0

    .line 70
    .line 71
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lhfz;

    .line 74
    .line 75
    invoke-interface {v0, p0}, Lhfm;->a(Lhfz;)V

    .line 76
    .line 77
    .line 78
    const-string p0, "SmartEditPromoBanner"

    .line 79
    .line 80
    invoke-static {p0, v3, v4}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 81
    .line 82
    .line 83
    return-void

    .line 84
    :cond_0
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    check-cast p0, Lxhd;

    .line 89
    .line 90
    const/16 p1, 0x123

    .line 91
    .line 92
    invoke-interface {p0, v2, v5, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lxhd;

    .line 97
    .line 98
    const-string p1, "Cannot open learning center UI: Delegate is null"

    .line 99
    .line 100
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    return-void

    .line 104
    :pswitch_1
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;

    .line 107
    .line 108
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;->a:Lgrx;

    .line 109
    .line 110
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 111
    .line 112
    new-instance v0, Laalq;

    .line 113
    .line 114
    check-cast p0, Lgrj;

    .line 115
    .line 116
    invoke-direct {v0, p0}, Laalq;-><init>(Lgrj;)V

    .line 117
    .line 118
    .line 119
    new-instance p0, Lgrc;

    .line 120
    .line 121
    const/16 v1, -0x2712

    .line 122
    .line 123
    invoke-direct {p0, v1, v2}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 124
    .line 125
    .line 126
    iput-object p0, v0, Laalq;->b:Ljava/lang/Object;

    .line 127
    .line 128
    invoke-virtual {v0}, Laalq;->v()Lgrj;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    invoke-interface {p1, p0, v3}, Lgrx;->e(Lgrj;Z)V

    .line 133
    .line 134
    .line 135
    return-void

    .line 136
    :pswitch_2
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;

    .line 139
    .line 140
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;->a:Lgrx;

    .line 141
    .line 142
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 143
    .line 144
    new-instance v0, Laalq;

    .line 145
    .line 146
    check-cast p0, Lgrj;

    .line 147
    .line 148
    invoke-direct {v0, p0}, Laalq;-><init>(Lgrj;)V

    .line 149
    .line 150
    .line 151
    new-instance p0, Lgrc;

    .line 152
    .line 153
    const/16 v1, -0x2711

    .line 154
    .line 155
    invoke-direct {p0, v1, v2}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 156
    .line 157
    .line 158
    iput-object p0, v0, Laalq;->b:Ljava/lang/Object;

    .line 159
    .line 160
    invoke-virtual {v0}, Laalq;->v()Lgrj;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    invoke-interface {p1, p0, v3}, Lgrx;->e(Lgrj;Z)V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :pswitch_3
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;

    .line 171
    .line 172
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;->a:Lgrx;

    .line 173
    .line 174
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 175
    .line 176
    new-instance v0, Laalq;

    .line 177
    .line 178
    check-cast p0, Lgrj;

    .line 179
    .line 180
    invoke-direct {v0, p0}, Laalq;-><init>(Lgrj;)V

    .line 181
    .line 182
    .line 183
    new-instance p0, Lgrc;

    .line 184
    .line 185
    const/16 v1, -0x2713

    .line 186
    .line 187
    invoke-direct {p0, v1, v2}, Lgrc;-><init>(ILjava/lang/String;)V

    .line 188
    .line 189
    .line 190
    iput-object p0, v0, Laalq;->b:Ljava/lang/Object;

    .line 191
    .line 192
    invoke-virtual {v0}, Laalq;->v()Lgrj;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    invoke-interface {p1, p0, v3}, Lgrx;->e(Lgrj;Z)V

    .line 197
    .line 198
    .line 199
    return-void

    .line 200
    :pswitch_4
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;

    .line 203
    .line 204
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ShortHeaderView;->a:Lgrx;

    .line 205
    .line 206
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast p0, Lgrj;

    .line 209
    .line 210
    invoke-interface {p1, p0, v3}, Lgrx;->e(Lgrj;Z)V

    .line 211
    .line 212
    .line 213
    return-void

    .line 214
    :pswitch_5
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 215
    .line 216
    move-object v0, p1

    .line 217
    check-cast v0, Lku;

    .line 218
    .line 219
    invoke-virtual {v0}, Lku;->b()I

    .line 220
    .line 221
    .line 222
    move-result v0

    .line 223
    new-instance v1, Lgrp;

    .line 224
    .line 225
    sget-object v2, Lgro;->b:Lgro;

    .line 226
    .line 227
    invoke-direct {v1, v2, v0}, Lgrp;-><init>(Lgro;I)V

    .line 228
    .line 229
    .line 230
    check-cast p1, Lgrq;

    .line 231
    .line 232
    iget-object p1, p1, Lgrq;->s:Lgrk;

    .line 233
    .line 234
    iget-object p1, p1, Lgrk;->a:Lgrw;

    .line 235
    .line 236
    invoke-interface {p1, v1}, Lgrw;->r(Lgrp;)Z

    .line 237
    .line 238
    .line 239
    move-result v0

    .line 240
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast p0, Lgrj;

    .line 243
    .line 244
    invoke-interface {p1, p0, v0}, Lgrw;->g(Lgrj;Z)V

    .line 245
    .line 246
    .line 247
    return-void

    .line 248
    :pswitch_6
    iget-object p1, p0, Lfbp;->b:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;

    .line 251
    .line 252
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/expression/header/ConstraintHeaderViewImpl;->e:Lgrx;

    .line 253
    .line 254
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p0, Lgrj;

    .line 257
    .line 258
    invoke-interface {p1, p0, v3}, Lgrx;->e(Lgrj;Z)V

    .line 259
    .line 260
    .line 261
    return-void

    .line 262
    :pswitch_7
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 263
    .line 264
    .line 265
    move-result-object v0

    .line 266
    invoke-interface {v0, p1, v3}, Lpxm;->g(Landroid/view/View;I)V

    .line 267
    .line 268
    .line 269
    iget-object v0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 270
    .line 271
    move-object v1, v0

    .line 272
    check-cast v1, Lgqk;

    .line 273
    .line 274
    iget-object v2, v1, Lgqk;->v:Lnyp;

    .line 275
    .line 276
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 277
    .line 278
    move-object v5, p0

    .line 279
    check-cast v5, Lgkc;

    .line 280
    .line 281
    invoke-virtual {v5}, Lgkc;->h()Lozf;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    invoke-virtual {v2, v6}, Lnyp;->d(Lozf;)V

    .line 286
    .line 287
    .line 288
    iget-object v2, v1, Lgqk;->l:Landroid/view/inputmethod/EditorInfo;

    .line 289
    .line 290
    if-nez v2, :cond_1

    .line 291
    .line 292
    new-instance v2, Landroid/view/inputmethod/EditorInfo;

    .line 293
    .line 294
    invoke-direct {v2}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 295
    .line 296
    .line 297
    :cond_1
    iget-object v6, v1, Lgqk;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 298
    .line 299
    invoke-virtual {v6, p1}, Landroid/support/v7/widget/RecyclerView;->d(Landroid/view/View;)I

    .line 300
    .line 301
    .line 302
    move-result p1

    .line 303
    invoke-static {}, Lgtk;->a()Lgtj;

    .line 304
    .line 305
    .line 306
    move-result-object v6

    .line 307
    invoke-virtual {v6, v2}, Lgtj;->d(Landroid/view/inputmethod/EditorInfo;)V

    .line 308
    .line 309
    .line 310
    invoke-virtual {v5}, Lgkc;->h()Lozf;

    .line 311
    .line 312
    .line 313
    move-result-object v2

    .line 314
    invoke-virtual {v6, v2}, Lgtj;->f(Lozf;)V

    .line 315
    .line 316
    .line 317
    iget-object v2, v1, Lgqk;->i:Ljava/util/function/Function;

    .line 318
    .line 319
    invoke-virtual {v5}, Lgkc;->h()Lozf;

    .line 320
    .line 321
    .line 322
    move-result-object v7

    .line 323
    invoke-static {v2, v7}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object v2

    .line 327
    check-cast v2, Lj$/util/Optional;

    .line 328
    .line 329
    invoke-virtual {v6, v2}, Lgtj;->j(Lj$/util/Optional;)V

    .line 330
    .line 331
    .line 332
    invoke-virtual {v6, p1}, Lgtj;->h(I)V

    .line 333
    .line 334
    .line 335
    iget-object p1, v1, Lgqk;->u:Loki;

    .line 336
    .line 337
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    new-instance v2, Lfts;

    .line 341
    .line 342
    const/4 v7, 0x7

    .line 343
    invoke-direct {v2, p1, v7}, Lfts;-><init>(Ljava/lang/Object;I)V

    .line 344
    .line 345
    .line 346
    iput-object v2, v6, Lgtj;->c:Ljava/util/function/Consumer;

    .line 347
    .line 348
    invoke-static {v5}, Lgqk;->c(Lgkc;)Lj$/util/Optional;

    .line 349
    .line 350
    .line 351
    move-result-object p1

    .line 352
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    new-instance v2, Lgpw;

    .line 356
    .line 357
    const/4 v7, 0x4

    .line 358
    invoke-direct {v2, v6, v7}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 359
    .line 360
    .line 361
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 362
    .line 363
    .line 364
    move-result v7

    .line 365
    if-ne v4, v7, :cond_2

    .line 366
    .line 367
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 368
    .line 369
    .line 370
    move-result-object p1

    .line 371
    iget-object v2, v2, Lgpw;->a:Ljava/lang/Object;

    .line 372
    .line 373
    check-cast v2, Lgtj;

    .line 374
    .line 375
    check-cast p1, Ljava/lang/String;

    .line 376
    .line 377
    invoke-virtual {v2, p1}, Lgtj;->b(Ljava/lang/String;)V

    .line 378
    .line 379
    .line 380
    :cond_2
    invoke-static {v5}, Lgqk;->e(Lgkc;)Lj$/util/Optional;

    .line 381
    .line 382
    .line 383
    move-result-object p1

    .line 384
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 385
    .line 386
    .line 387
    new-instance v2, Lgpw;

    .line 388
    .line 389
    const/4 v7, 0x5

    .line 390
    invoke-direct {v2, v6, v7}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 391
    .line 392
    .line 393
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 394
    .line 395
    .line 396
    move-result v7

    .line 397
    if-ne v4, v7, :cond_3

    .line 398
    .line 399
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 400
    .line 401
    .line 402
    move-result-object p1

    .line 403
    iget-object v2, v2, Lgpw;->a:Ljava/lang/Object;

    .line 404
    .line 405
    check-cast v2, Lgtj;

    .line 406
    .line 407
    check-cast p1, Ljava/lang/String;

    .line 408
    .line 409
    invoke-virtual {v2, p1}, Lgtj;->g(Ljava/lang/String;)V

    .line 410
    .line 411
    .line 412
    :cond_3
    invoke-static {v5}, Lgqk;->d(Lgkc;)Lj$/util/Optional;

    .line 413
    .line 414
    .line 415
    move-result-object p1

    .line 416
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    new-instance v2, Lgpw;

    .line 420
    .line 421
    const/4 v7, 0x6

    .line 422
    invoke-direct {v2, v6, v7}, Lgpw;-><init>(Ljava/lang/Object;I)V

    .line 423
    .line 424
    .line 425
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 426
    .line 427
    .line 428
    move-result v7

    .line 429
    if-ne v4, v7, :cond_4

    .line 430
    .line 431
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object p1

    .line 435
    iget-object v2, v2, Lgpw;->a:Ljava/lang/Object;

    .line 436
    .line 437
    check-cast v2, Lgtj;

    .line 438
    .line 439
    check-cast p1, Ljava/lang/String;

    .line 440
    .line 441
    invoke-virtual {v2, p1}, Lgtj;->e(Ljava/lang/String;)V

    .line 442
    .line 443
    .line 444
    :cond_4
    iget-object p1, v1, Lgqk;->h:Lactd;

    .line 445
    .line 446
    check-cast p1, Lgtp;

    .line 447
    .line 448
    invoke-virtual {p1}, Lgtp;->a()Lgto;

    .line 449
    .line 450
    .line 451
    move-result-object p1

    .line 452
    invoke-virtual {v6}, Lgtj;->a()Lgtk;

    .line 453
    .line 454
    .line 455
    move-result-object v2

    .line 456
    invoke-virtual {p1, v2}, Lgto;->a(Lgtk;)Lorm;

    .line 457
    .line 458
    .line 459
    move-result-object p1

    .line 460
    new-instance v2, Lght;

    .line 461
    .line 462
    const/4 v6, 0x2

    .line 463
    invoke-direct {v2, v0, p0, v6}, Lght;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 464
    .line 465
    .line 466
    sget-object p0, Lnqi;->b:Lnqi;

    .line 467
    .line 468
    invoke-virtual {p1, v2, p0}, Lorm;->e(Ljava/util/function/Consumer;Ljava/util/concurrent/Executor;)Lorm;

    .line 469
    .line 470
    .line 471
    iget-object p0, v1, Lgqk;->c:Lqhw;

    .line 472
    .line 473
    sget-object p1, Lgyn;->S:Lgyn;

    .line 474
    .line 475
    invoke-static {v5}, Lgqk;->a(Lgkc;)I

    .line 476
    .line 477
    .line 478
    move-result v0

    .line 479
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 480
    .line 481
    .line 482
    move-result-object v0

    .line 483
    new-array v2, v4, [Ljava/lang/Object;

    .line 484
    .line 485
    aput-object v0, v2, v3

    .line 486
    .line 487
    invoke-interface {p0, p1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 488
    .line 489
    .line 490
    iget p1, v1, Lgqk;->m:I

    .line 491
    .line 492
    add-int/2addr p1, v4

    .line 493
    iput p1, v1, Lgqk;->m:I

    .line 494
    .line 495
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 496
    .line 497
    .line 498
    move-result-wide v5

    .line 499
    iget-wide v0, v1, Lgqk;->r:J

    .line 500
    .line 501
    sub-long/2addr v5, v0

    .line 502
    sget-object p1, Lgyn;->T:Lgyn;

    .line 503
    .line 504
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    new-array v1, v4, [Ljava/lang/Object;

    .line 509
    .line 510
    aput-object v0, v1, v3

    .line 511
    .line 512
    invoke-interface {p0, p1, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 513
    .line 514
    .line 515
    return-void

    .line 516
    :pswitch_8
    iget-object p1, p0, Lfbp;->b:Ljava/lang/Object;

    .line 517
    .line 518
    check-cast p1, Lfvo;

    .line 519
    .line 520
    iget-object p1, p1, Lfvo;->a:Landroid/content/Context;

    .line 521
    .line 522
    invoke-static {p1}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 523
    .line 524
    .line 525
    move-result-object p1

    .line 526
    new-instance v0, Lfvk;

    .line 527
    .line 528
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 529
    .line 530
    invoke-direct {v0, p0, v3}, Lfvk;-><init>(Ljava/lang/Object;I)V

    .line 531
    .line 532
    .line 533
    const-string p0, "android.permission.READ_CONTACTS"

    .line 534
    .line 535
    filled-new-array {p0}, [Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object p0

    .line 539
    invoke-virtual {p1, v0, p0}, Lqte;->m(Lqtc;[Ljava/lang/String;)Z

    .line 540
    .line 541
    .line 542
    return-void

    .line 543
    :pswitch_9
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 544
    .line 545
    .line 546
    move-result-object p1

    .line 547
    const-class v0, Lsgi;

    .line 548
    .line 549
    invoke-static {p1, v0}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object p1

    .line 553
    check-cast p1, Lsgi;

    .line 554
    .line 555
    invoke-interface {p1}, Lsgi;->bh()Lsgf;

    .line 556
    .line 557
    .line 558
    move-result-object p1

    .line 559
    const-string v0, "super_insert_quick_paste_used"

    .line 560
    .line 561
    invoke-virtual {p1, v0}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 562
    .line 563
    .line 564
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 565
    .line 566
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 567
    .line 568
    invoke-interface {p1}, Lkbf;->d()Lpfg;

    .line 569
    .line 570
    .line 571
    move-result-object v0

    .line 572
    check-cast p0, Lfqz;

    .line 573
    .line 574
    invoke-virtual {p0}, Lfqz;->i()Ljava/lang/String;

    .line 575
    .line 576
    .line 577
    move-result-object p0

    .line 578
    invoke-interface {v0, p0}, Lpfg;->a(Ljava/lang/CharSequence;)V

    .line 579
    .line 580
    .line 581
    invoke-interface {p1, v3}, Lkbf;->g(Z)V

    .line 582
    .line 583
    .line 584
    return-void

    .line 585
    :pswitch_a
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 586
    .line 587
    check-cast p1, Lcgm;

    .line 588
    .line 589
    const v0, 0x7f140910

    .line 590
    .line 591
    .line 592
    invoke-virtual {p1, v0, v4}, Lcgm;->q(IZ)V

    .line 593
    .line 594
    .line 595
    const v0, 0x7f14090f

    .line 596
    .line 597
    .line 598
    invoke-virtual {p1, v0, v4}, Lcgm;->q(IZ)V

    .line 599
    .line 600
    .line 601
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 602
    .line 603
    check-cast p0, Lfuo;

    .line 604
    .line 605
    iget-object p0, p0, Lfuo;->b:Lkbf;

    .line 606
    .line 607
    if-eqz p0, :cond_7

    .line 608
    .line 609
    invoke-interface {p0}, Lkbf;->h()V

    .line 610
    .line 611
    .line 612
    return-void

    .line 613
    :pswitch_b
    iget-object p1, p0, Lfbp;->b:Ljava/lang/Object;

    .line 614
    .line 615
    check-cast p1, Lfox;

    .line 616
    .line 617
    iget-object v0, p1, Lfox;->b:Lqzm;

    .line 618
    .line 619
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 620
    .line 621
    check-cast p0, Ljava/lang/String;

    .line 622
    .line 623
    invoke-virtual {v0, p0, v3}, Lcgm;->b(Ljava/lang/String;I)I

    .line 624
    .line 625
    .line 626
    move-result v2

    .line 627
    add-int/2addr v2, v4

    .line 628
    invoke-virtual {v0, p0, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 629
    .line 630
    .line 631
    sget-object p0, Lfov;->c:Lfov;

    .line 632
    .line 633
    new-array v0, v3, [Ljava/lang/Object;

    .line 634
    .line 635
    iget-object p1, p1, Lfox;->h:Lqhw;

    .line 636
    .line 637
    invoke-interface {p1, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 638
    .line 639
    .line 640
    invoke-static {v1, v4, v4}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 641
    .line 642
    .line 643
    return-void

    .line 644
    :pswitch_c
    iget-object p1, p0, Lfbp;->b:Ljava/lang/Object;

    .line 645
    .line 646
    check-cast p1, Lfox;

    .line 647
    .line 648
    iget-object v0, p1, Lfox;->b:Lqzm;

    .line 649
    .line 650
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 651
    .line 652
    check-cast p0, Ljava/lang/String;

    .line 653
    .line 654
    const/4 v2, -0x1

    .line 655
    invoke-virtual {v0, p0, v2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 656
    .line 657
    .line 658
    invoke-virtual {p1}, Lfox;->u()V

    .line 659
    .line 660
    .line 661
    invoke-static {v1, v4, v4}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 662
    .line 663
    .line 664
    sget-object p0, Lfov;->b:Lfov;

    .line 665
    .line 666
    new-array v0, v3, [Ljava/lang/Object;

    .line 667
    .line 668
    iget-object p1, p1, Lfox;->h:Lqhw;

    .line 669
    .line 670
    invoke-interface {p1, p0, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 671
    .line 672
    .line 673
    return-void

    .line 674
    :pswitch_d
    sget-object v0, Lfnm;->j:Lxhg;

    .line 675
    .line 676
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 677
    .line 678
    .line 679
    move-result-object v0

    .line 680
    check-cast v0, Lxhd;

    .line 681
    .line 682
    const/16 v1, 0x225

    .line 683
    .line 684
    const-string v2, "RamblerUiVkController.java"

    .line 685
    .line 686
    const-string v5, "com/google/android/apps/inputmethod/libs/agenticdictation/ui/impl/RamblerUiVkController"

    .line 687
    .line 688
    const-string v6, "onEditsChipClicked"

    .line 689
    .line 690
    invoke-interface {v0, v5, v6, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 691
    .line 692
    .line 693
    move-result-object v0

    .line 694
    check-cast v0, Lxhd;

    .line 695
    .line 696
    const-string v1, "Edits chip clicked"

    .line 697
    .line 698
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 699
    .line 700
    .line 701
    iget-object v6, p0, Lfbp;->a:Ljava/lang/Object;

    .line 702
    .line 703
    move-object v0, v6

    .line 704
    check-cast v0, Lfnm;

    .line 705
    .line 706
    iget-boolean v1, v0, Lfnm;->t:Z

    .line 707
    .line 708
    const-string v2, "agentic_dictation_edits_tooltip"

    .line 709
    .line 710
    if-eqz v1, :cond_5

    .line 711
    .line 712
    invoke-static {v2, v4, v4}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 713
    .line 714
    .line 715
    return-void

    .line 716
    :cond_5
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 717
    .line 718
    invoke-static {}, Lqht;->b()Lqhw;

    .line 719
    .line 720
    .line 721
    move-result-object v1

    .line 722
    sget-object v5, Lfkv;->H:Lfkv;

    .line 723
    .line 724
    new-array v3, v3, [Ljava/lang/Object;

    .line 725
    .line 726
    invoke-interface {v1, v5, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 727
    .line 728
    .line 729
    check-cast p0, Landroid/view/View;

    .line 730
    .line 731
    const v1, 0x7f0b00fd

    .line 732
    .line 733
    .line 734
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 735
    .line 736
    .line 737
    move-result-object v8

    .line 738
    const v1, 0x7f0b00fe

    .line 739
    .line 740
    .line 741
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 742
    .line 743
    .line 744
    move-result-object v9

    .line 745
    invoke-static {}, Loyz;->a()Loyq;

    .line 746
    .line 747
    .line 748
    move-result-object v1

    .line 749
    invoke-virtual {v1, v2}, Loyq;->s(Ljava/lang/String;)V

    .line 750
    .line 751
    .line 752
    sget-object v2, Loyw;->a:Loyw;

    .line 753
    .line 754
    iput-object v2, v1, Loyq;->a:Loyw;

    .line 755
    .line 756
    const v2, 0x7f0e003c

    .line 757
    .line 758
    .line 759
    invoke-virtual {v1, v2}, Loyq;->A(I)V

    .line 760
    .line 761
    .line 762
    sget-object v2, Loyx;->b:Loyx;

    .line 763
    .line 764
    iput-object v2, v1, Loyq;->h:Loyx;

    .line 765
    .line 766
    move-object v2, v6

    .line 767
    check-cast v2, Lfmo;

    .line 768
    .line 769
    invoke-virtual {v2}, Lfmo;->B()Landroid/content/Context;

    .line 770
    .line 771
    .line 772
    move-result-object v2

    .line 773
    const v3, 0x7f14004e

    .line 774
    .line 775
    .line 776
    invoke-virtual {v2, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 777
    .line 778
    .line 779
    move-result-object v2

    .line 780
    iput-object v2, v1, Loyq;->i:Ljava/lang/CharSequence;

    .line 781
    .line 782
    const v2, 0x7f0b00f8

    .line 783
    .line 784
    .line 785
    invoke-virtual {v1, v2}, Loyq;->t(I)V

    .line 786
    .line 787
    .line 788
    new-instance v2, Lffj;

    .line 789
    .line 790
    const/4 v3, 0x3

    .line 791
    invoke-direct {v2, v6, v3}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 792
    .line 793
    .line 794
    iput-object v2, v1, Loyq;->b:Loyy;

    .line 795
    .line 796
    iput-object p1, v1, Loyq;->d:Landroid/view/View;

    .line 797
    .line 798
    sget-object v2, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 799
    .line 800
    invoke-virtual {v1, v2}, Loyq;->p(Lj$/time/Duration;)V

    .line 801
    .line 802
    .line 803
    new-instance v2, Lpdl;

    .line 804
    .line 805
    invoke-direct {v2, v0, p0, p1, v4}, Lpdl;-><init>(Lfnm;Landroid/view/View;Landroid/view/View;I)V

    .line 806
    .line 807
    .line 808
    iput-object v2, v1, Loyq;->e:Loyv;

    .line 809
    .line 810
    new-instance v5, Lew;

    .line 811
    .line 812
    const/16 v10, 0x11

    .line 813
    .line 814
    const/4 v11, 0x0

    .line 815
    move-object v7, p1

    .line 816
    invoke-direct/range {v5 .. v11}, Lew;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 817
    .line 818
    .line 819
    iput-object v5, v1, Loyq;->k:Ljava/lang/Runnable;

    .line 820
    .line 821
    move-object v11, v9

    .line 822
    move-object v9, v7

    .line 823
    new-instance v7, Liqw;

    .line 824
    .line 825
    const/4 v12, 0x1

    .line 826
    move-object v10, v8

    .line 827
    move-object v8, v0

    .line 828
    invoke-direct/range {v7 .. v12}, Liqw;-><init>(Lfnm;Landroid/view/View;Landroid/view/View;Landroid/view/View;I)V

    .line 829
    .line 830
    .line 831
    iput-object v7, v1, Loyq;->j:Ljava/util/function/Consumer;

    .line 832
    .line 833
    invoke-virtual {v1}, Loyq;->a()Loyz;

    .line 834
    .line 835
    .line 836
    move-result-object p0

    .line 837
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 838
    .line 839
    .line 840
    return-void

    .line 841
    :pswitch_e
    iget-object p1, p0, Lfbp;->b:Ljava/lang/Object;

    .line 842
    .line 843
    check-cast p1, Landroid/content/Context;

    .line 844
    .line 845
    invoke-static {p1}, Lfid;->a(Landroid/content/Context;)V

    .line 846
    .line 847
    .line 848
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 849
    .line 850
    check-cast p0, Lfnd;

    .line 851
    .line 852
    invoke-virtual {p0}, Lfnd;->i()Z

    .line 853
    .line 854
    .line 855
    return-void

    .line 856
    :pswitch_f
    new-instance p1, Lrfu;

    .line 857
    .line 858
    const/16 v0, 0x15

    .line 859
    .line 860
    invoke-direct {p1, v0}, Lrfu;-><init>(I)V

    .line 861
    .line 862
    .line 863
    const-string v0, "ENTER_PREF_HEADER"

    .line 864
    .line 865
    const v1, 0x7f140a79

    .line 866
    .line 867
    .line 868
    invoke-virtual {p1, v0, v1}, Lrfu;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 869
    .line 870
    .line 871
    filled-new-array {v1}, [I

    .line 872
    .line 873
    .line 874
    move-result-object v0

    .line 875
    iget-object v1, p0, Lfbp;->b:Ljava/lang/Object;

    .line 876
    .line 877
    check-cast v1, Landroid/content/Context;

    .line 878
    .line 879
    invoke-virtual {p1, v1, v0}, Lrfu;->a(Landroid/content/Context;[I)V

    .line 880
    .line 881
    .line 882
    invoke-static {v1, p1}, Lppj;->f(Landroid/content/Context;Lrfu;)Z

    .line 883
    .line 884
    .line 885
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 886
    .line 887
    check-cast p0, Lfnd;

    .line 888
    .line 889
    invoke-virtual {p0}, Lfnd;->i()Z

    .line 890
    .line 891
    .line 892
    goto :goto_0

    .line 893
    :pswitch_10
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 894
    .line 895
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 896
    .line 897
    check-cast p0, Lffh;

    .line 898
    .line 899
    invoke-virtual {p0, p1}, Lffh;->b(Lqxf;)V

    .line 900
    .line 901
    .line 902
    goto :goto_0

    .line 903
    :pswitch_11
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 904
    .line 905
    check-cast p1, [Z

    .line 906
    .line 907
    aget-boolean p1, p1, v3

    .line 908
    .line 909
    if-nez p1, :cond_7

    .line 910
    .line 911
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 912
    .line 913
    check-cast p0, Lcom/airbnb/lottie/LottieAnimationView;

    .line 914
    .line 915
    invoke-virtual {p0}, Lcom/airbnb/lottie/LottieAnimationView;->p()Z

    .line 916
    .line 917
    .line 918
    move-result p1

    .line 919
    if-eqz p1, :cond_6

    .line 920
    .line 921
    invoke-virtual {p0}, Lcom/airbnb/lottie/LottieAnimationView;->e()V

    .line 922
    .line 923
    .line 924
    goto :goto_0

    .line 925
    :cond_6
    iget-object p1, p0, Lcom/airbnb/lottie/LottieAnimationView;->e:Ljava/util/Set;

    .line 926
    .line 927
    sget-object v0, Ldea;->f:Ldea;

    .line 928
    .line 929
    invoke-interface {p1, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 930
    .line 931
    .line 932
    iget-object p0, p0, Lcom/airbnb/lottie/LottieAnimationView;->c:Lden;

    .line 933
    .line 934
    invoke-virtual {p0}, Lden;->m()V

    .line 935
    .line 936
    .line 937
    goto :goto_0

    .line 938
    :pswitch_12
    iget-object p1, p0, Lfbp;->a:Ljava/lang/Object;

    .line 939
    .line 940
    move-object v0, p1

    .line 941
    check-cast v0, Landroidx/preference/TwoStatePreference;

    .line 942
    .line 943
    invoke-virtual {v0}, Landroidx/preference/TwoStatePreference;->am()Z

    .line 944
    .line 945
    .line 946
    move-result v0

    .line 947
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 948
    .line 949
    .line 950
    move-result-object v1

    .line 951
    check-cast p1, Landroidx/preference/Preference;

    .line 952
    .line 953
    invoke-virtual {p1, v1}, Landroidx/preference/Preference;->Z(Ljava/lang/Object;)Z

    .line 954
    .line 955
    .line 956
    move-result p1

    .line 957
    if-nez p1, :cond_7

    .line 958
    .line 959
    iget-object p0, p0, Lfbp;->b:Ljava/lang/Object;

    .line 960
    .line 961
    xor-int/2addr v0, v4

    .line 962
    check-cast p0, Lcom/android/settingslib/widget/MainSwitchBar;

    .line 963
    .line 964
    invoke-virtual {p0, v0}, Lcom/android/settingslib/widget/MainSwitchBar;->b(Z)V

    .line 965
    .line 966
    .line 967
    goto :goto_0

    .line 968
    :pswitch_13
    iget-object p1, p0, Lfbp;->b:Ljava/lang/Object;

    .line 969
    .line 970
    check-cast p1, Landroid/widget/EditText;

    .line 971
    .line 972
    invoke-virtual {p1, v2}, Landroid/widget/EditText;->setText(Ljava/lang/CharSequence;)V

    .line 973
    .line 974
    .line 975
    iget-object p0, p0, Lfbp;->a:Ljava/lang/Object;

    .line 976
    .line 977
    check-cast p0, Lfbs;

    .line 978
    .line 979
    iget-object p0, p0, Lfbs;->ak:Landroid/widget/EditText;

    .line 980
    .line 981
    if-eqz p0, :cond_7

    .line 982
    .line 983
    invoke-virtual {p0}, Landroid/widget/EditText;->requestFocus()Z

    .line 984
    .line 985
    .line 986
    invoke-virtual {p0}, Landroid/widget/EditText;->length()I

    .line 987
    .line 988
    .line 989
    move-result p1

    .line 990
    invoke-virtual {p0, p1}, Landroid/widget/EditText;->setSelection(I)V

    .line 991
    .line 992
    .line 993
    invoke-virtual {p0}, Landroid/widget/EditText;->getContext()Landroid/content/Context;

    .line 994
    .line 995
    .line 996
    move-result-object p1

    .line 997
    const-class v0, Landroid/view/inputmethod/InputMethodManager;

    .line 998
    .line 999
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    .line 1000
    .line 1001
    .line 1002
    move-result-object p1

    .line 1003
    check-cast p1, Landroid/view/inputmethod/InputMethodManager;

    .line 1004
    .line 1005
    if-eqz p1, :cond_7

    .line 1006
    .line 1007
    invoke-virtual {p1, p0, v4}, Landroid/view/inputmethod/InputMethodManager;->showSoftInput(Landroid/view/View;I)Z

    .line 1008
    .line 1009
    .line 1010
    :cond_7
    :goto_0
    return-void

    .line 1011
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
