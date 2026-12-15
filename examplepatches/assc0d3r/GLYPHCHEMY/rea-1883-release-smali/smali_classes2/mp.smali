.class public final synthetic Lmp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/widget/TextView;Landroid/graphics/Typeface;II)V
    .locals 0

    .line 1
    iput p4, p0, Lmp;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lmp;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lmp;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput p3, p0, Lmp;->a:I

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Lave;ILycb;I)V
    .locals 0

    .line 13
    iput p4, p0, Lmp;->$cid:I

    iput p2, p0, Lmp;->a:I

    iput-object p3, p0, Lmp;->c:Ljava/lang/Object;

    iput-object p1, p0, Lmp;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;I)V
    .locals 0

    .line 14
    iput p4, p0, Lmp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmp;->c:Ljava/lang/Object;

    iput p2, p0, Lmp;->a:I

    iput-object p3, p0, Lmp;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;ILjava/lang/Object;I[B)V
    .locals 0

    .line 15
    iput p4, p0, Lmp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmp;->b:Ljava/lang/Object;

    iput p2, p0, Lmp;->a:I

    iput-object p3, p0, Lmp;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;II)V
    .locals 0

    .line 16
    iput p4, p0, Lmp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmp;->b:Ljava/lang/Object;

    iput-object p2, p0, Lmp;->c:Ljava/lang/Object;

    iput p3, p0, Lmp;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;II[B)V
    .locals 0

    .line 17
    iput p4, p0, Lmp;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lmp;->c:Ljava/lang/Object;

    iput-object p2, p0, Lmp;->b:Ljava/lang/Object;

    iput p3, p0, Lmp;->a:I

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 13

    .line 1
    iget v0, p0, Lmp;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    const/4 v2, -0x1

    .line 6
    const/4 v3, 0x3

    .line 7
    const/4 v4, 0x1

    .line 8
    const/4 v5, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget v0, p0, Lmp;->a:I

    .line 13
    .line 14
    iget-object v1, p0, Lmp;->c:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lpaq;

    .line 19
    .line 20
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 21
    .line 22
    invoke-interface {p0, v1, v0}, Lpac;->u(Ljava/lang/CharSequence;I)V

    .line 23
    .line 24
    .line 25
    return-void

    .line 26
    :pswitch_0
    iget v0, p0, Lmp;->a:I

    .line 27
    .line 28
    iget-object v1, p0, Lmp;->c:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Lpaq;

    .line 33
    .line 34
    iget-object p0, p0, Lpaq;->a:Lpac;

    .line 35
    .line 36
    invoke-interface {p0, v1, v0}, Lpac;->e(Ljava/lang/CharSequence;I)V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_1
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v0, Lsl;

    .line 43
    .line 44
    iget-object v0, v0, Lsl;->a:Ljava/lang/Object;

    .line 45
    .line 46
    iget v1, p0, Lmp;->a:I

    .line 47
    .line 48
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast p0, Lnr;

    .line 51
    .line 52
    invoke-virtual {p0, v1, v0}, Lnr;->h(ILjava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    return-void

    .line 56
    :pswitch_2
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v0, Lkuq;

    .line 59
    .line 60
    iget-object v1, v0, Lkuq;->c:Lsmi;

    .line 61
    .line 62
    iget v3, p0, Lmp;->a:I

    .line 63
    .line 64
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 65
    .line 66
    if-eqz v1, :cond_1

    .line 67
    .line 68
    iget-object v4, v0, Lkuq;->d:Lktt;

    .line 69
    .line 70
    iget-boolean v4, v4, Lktt;->n:Z

    .line 71
    .line 72
    if-eqz v4, :cond_1

    .line 73
    .line 74
    invoke-interface {v1}, Lsmi;->c()Lpfg;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    invoke-interface {v1, v5, v5, v5}, Lpfg;->m(III)Lpgo;

    .line 79
    .line 80
    .line 81
    move-result-object v1

    .line 82
    if-eqz v1, :cond_0

    .line 83
    .line 84
    invoke-virtual {v1}, Lpgo;->c()I

    .line 85
    .line 86
    .line 87
    move-result v2

    .line 88
    :cond_0
    iget-object v0, v0, Lkuq;->b:Ltli;

    .line 89
    .line 90
    invoke-virtual {v0, p0, v2, v3}, Ltli;->h(Ljava/util/List;II)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :cond_1
    iget-object v0, v0, Lkuq;->b:Ltli;

    .line 95
    .line 96
    invoke-virtual {v0, p0, v2, v3}, Ltli;->h(Ljava/util/List;II)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :pswitch_3
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 101
    .line 102
    iget v1, p0, Lmp;->a:I

    .line 103
    .line 104
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast p0, Lkhs;

    .line 107
    .line 108
    check-cast v0, Lkhn;

    .line 109
    .line 110
    invoke-virtual {p0, v1, v0}, Lkhs;->E(ILkhn;)V

    .line 111
    .line 112
    .line 113
    return-void

    .line 114
    :pswitch_4
    iget-object v0, p0, Lmp;->c:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;

    .line 117
    .line 118
    iget v1, v0, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->i:I

    .line 119
    .line 120
    iget v2, p0, Lmp;->a:I

    .line 121
    .line 122
    if-eq v2, v1, :cond_2

    .line 123
    .line 124
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->h:Lxhg;

    .line 125
    .line 126
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    check-cast p0, Lxhd;

    .line 131
    .line 132
    const-string v1, "com/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager"

    .line 133
    .line 134
    const-string v3, "notifyPageSelected"

    .line 135
    .line 136
    const/16 v4, 0x64

    .line 137
    .line 138
    const-string v5, "CategoryViewPager.java"

    .line 139
    .line 140
    invoke-interface {p0, v1, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    check-cast p0, Lxhd;

    .line 145
    .line 146
    iget v0, v0, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->i:I

    .line 147
    .line 148
    const-string v1, "Selected page %d changed to %d while waiting for view instantiation"

    .line 149
    .line 150
    invoke-interface {p0, v1, v2, v0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :cond_2
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 155
    .line 156
    invoke-virtual {v0, p0, v2, v5}, Lcom/google/android/apps/inputmethod/libs/search/widget/CategoryViewPager;->x(Ljwx;IZ)V

    .line 157
    .line 158
    .line 159
    return-void

    .line 160
    :pswitch_5
    iget-object v0, p0, Lmp;->c:Ljava/lang/Object;

    .line 161
    .line 162
    check-cast v0, Labbf;

    .line 163
    .line 164
    invoke-virtual {v0}, Labbf;->ordinal()I

    .line 165
    .line 166
    .line 167
    move-result v2

    .line 168
    if-eqz v2, :cond_f

    .line 169
    .line 170
    if-eq v2, v1, :cond_f

    .line 171
    .line 172
    iget v1, p0, Lmp;->a:I

    .line 173
    .line 174
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 175
    .line 176
    sget-object v2, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->a:Lxhg;

    .line 177
    .line 178
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    check-cast v2, Lxhd;

    .line 183
    .line 184
    const-string v6, "com/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager"

    .line 185
    .line 186
    const-string v7, "onUnfulfilledVoiceCommandIntent"

    .line 187
    .line 188
    const/16 v8, 0x257

    .line 189
    .line 190
    const-string v9, "NgaInputManager.java"

    .line 191
    .line 192
    invoke-interface {v2, v6, v7, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 193
    .line 194
    .line 195
    move-result-object v2

    .line 196
    check-cast v2, Lxhd;

    .line 197
    .line 198
    invoke-virtual {v0}, Labbf;->name()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v6

    .line 202
    const-string v7, "SmartEdit: Unsupported voice command intent %s [SDG]"

    .line 203
    .line 204
    invoke-interface {v2, v7, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 205
    .line 206
    .line 207
    new-instance v2, Lire;

    .line 208
    .line 209
    invoke-direct {v2, v0, v1}, Lire;-><init>(Labbf;I)V

    .line 210
    .line 211
    .line 212
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 213
    .line 214
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->j:Lj$/util/Optional;

    .line 215
    .line 216
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 217
    .line 218
    .line 219
    move-result v0

    .line 220
    if-ne v4, v0, :cond_f

    .line 221
    .line 222
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    iget-object v0, v2, Lire;->a:Labbf;

    .line 227
    .line 228
    iget v1, v2, Lire;->b:I

    .line 229
    .line 230
    sget-object v2, Lovx;->o:Lomh;

    .line 231
    .line 232
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    check-cast v2, Ljava/lang/Boolean;

    .line 237
    .line 238
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 239
    .line 240
    .line 241
    move-result v2

    .line 242
    const/4 v6, 0x2

    .line 243
    if-nez v2, :cond_3

    .line 244
    .line 245
    check-cast p0, Lhez;

    .line 246
    .line 247
    iget-object p0, p0, Lhez;->f:Lqhw;

    .line 248
    .line 249
    sget-object v2, Lisg;->k:Lisg;

    .line 250
    .line 251
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 252
    .line 253
    .line 254
    move-result-object v1

    .line 255
    new-array v3, v3, [Ljava/lang/Object;

    .line 256
    .line 257
    aput-object v1, v3, v4

    .line 258
    .line 259
    aput-object v0, v3, v5

    .line 260
    .line 261
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 262
    .line 263
    aput-object v0, v3, v6

    .line 264
    .line 265
    invoke-interface {p0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 266
    .line 267
    .line 268
    return-void

    .line 269
    :cond_3
    invoke-virtual {v0}, Labbf;->ordinal()I

    .line 270
    .line 271
    .line 272
    move-result v2

    .line 273
    if-eq v2, v6, :cond_8

    .line 274
    .line 275
    if-eq v2, v3, :cond_7

    .line 276
    .line 277
    const/4 v7, 0x4

    .line 278
    if-eq v2, v7, :cond_6

    .line 279
    .line 280
    const/4 v7, 0x5

    .line 281
    if-eq v2, v7, :cond_5

    .line 282
    .line 283
    const/4 v7, 0x7

    .line 284
    if-eq v2, v7, :cond_4

    .line 285
    .line 286
    const/16 v7, 0x9

    .line 287
    .line 288
    if-eq v2, v7, :cond_7

    .line 289
    .line 290
    const/16 v7, 0xa

    .line 291
    .line 292
    if-eq v2, v7, :cond_7

    .line 293
    .line 294
    const-string v2, ""

    .line 295
    .line 296
    goto :goto_0

    .line 297
    :cond_4
    move-object v2, p0

    .line 298
    check-cast v2, Lhez;

    .line 299
    .line 300
    iget-object v2, v2, Lhez;->d:Landroid/content/Context;

    .line 301
    .line 302
    const v7, 0x7f140d51

    .line 303
    .line 304
    .line 305
    invoke-virtual {v2, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 306
    .line 307
    .line 308
    move-result-object v2

    .line 309
    goto :goto_0

    .line 310
    :cond_5
    move-object v2, p0

    .line 311
    check-cast v2, Lhez;

    .line 312
    .line 313
    iget-object v2, v2, Lhez;->d:Landroid/content/Context;

    .line 314
    .line 315
    const v7, 0x7f140d4f

    .line 316
    .line 317
    .line 318
    invoke-virtual {v2, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object v2

    .line 322
    goto :goto_0

    .line 323
    :cond_6
    move-object v2, p0

    .line 324
    check-cast v2, Lhez;

    .line 325
    .line 326
    iget-object v2, v2, Lhez;->d:Landroid/content/Context;

    .line 327
    .line 328
    const v7, 0x7f140d50

    .line 329
    .line 330
    .line 331
    invoke-virtual {v2, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 332
    .line 333
    .line 334
    move-result-object v2

    .line 335
    goto :goto_0

    .line 336
    :cond_7
    move-object v2, p0

    .line 337
    check-cast v2, Lhez;

    .line 338
    .line 339
    iget-object v2, v2, Lhez;->d:Landroid/content/Context;

    .line 340
    .line 341
    const v7, 0x7f140d4d

    .line 342
    .line 343
    .line 344
    invoke-virtual {v2, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v2

    .line 348
    goto :goto_0

    .line 349
    :cond_8
    move-object v2, p0

    .line 350
    check-cast v2, Lhez;

    .line 351
    .line 352
    iget-object v2, v2, Lhez;->d:Landroid/content/Context;

    .line 353
    .line 354
    const v7, 0x7f140d4e

    .line 355
    .line 356
    .line 357
    invoke-virtual {v2, v7}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 358
    .line 359
    .line 360
    move-result-object v2

    .line 361
    :goto_0
    move-object v8, v2

    .line 362
    check-cast p0, Lhez;

    .line 363
    .line 364
    iget-object p0, p0, Lhez;->f:Lqhw;

    .line 365
    .line 366
    sget-object v2, Lisg;->k:Lisg;

    .line 367
    .line 368
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 369
    .line 370
    .line 371
    move-result-object v1

    .line 372
    new-array v3, v3, [Ljava/lang/Object;

    .line 373
    .line 374
    aput-object v1, v3, v4

    .line 375
    .line 376
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 377
    .line 378
    .line 379
    move-result v1

    .line 380
    xor-int/2addr v1, v4

    .line 381
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 382
    .line 383
    .line 384
    move-result-object v1

    .line 385
    aput-object v0, v3, v5

    .line 386
    .line 387
    aput-object v1, v3, v6

    .line 388
    .line 389
    invoke-interface {p0, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v8}, Ljava/lang/String;->isEmpty()Z

    .line 393
    .line 394
    .line 395
    move-result p0

    .line 396
    if-nez p0, :cond_f

    .line 397
    .line 398
    const-string v7, "SmartEditUnsupportedIntent"

    .line 399
    .line 400
    const/4 v11, 0x0

    .line 401
    const/4 v12, 0x0

    .line 402
    const/4 v10, 0x0

    .line 403
    move-object v9, v8

    .line 404
    invoke-static/range {v7 .. v12}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 405
    .line 406
    .line 407
    move-result-object p0

    .line 408
    sget-object v0, Lhez;->b:Lj$/time/Duration;

    .line 409
    .line 410
    invoke-virtual {p0, v0}, Loyq;->p(Lj$/time/Duration;)V

    .line 411
    .line 412
    .line 413
    invoke-virtual {p0, v4}, Loyq;->r(Z)V

    .line 414
    .line 415
    .line 416
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 417
    .line 418
    .line 419
    move-result-object p0

    .line 420
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 421
    .line 422
    .line 423
    return-void

    .line 424
    :pswitch_6
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 425
    .line 426
    move-object v2, v0

    .line 427
    check-cast v2, Liky;

    .line 428
    .line 429
    iget-object v2, v2, Liky;->d:Limq;

    .line 430
    .line 431
    iget v3, p0, Lmp;->a:I

    .line 432
    .line 433
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 434
    .line 435
    const-string v4, "MozcContactsDataHandler.java"

    .line 436
    .line 437
    monitor-enter v2

    .line 438
    :try_start_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 439
    .line 440
    .line 441
    move-result-object v5

    .line 442
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 443
    .line 444
    .line 445
    move-result-object v6

    .line 446
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 447
    .line 448
    .line 449
    move-result v7

    .line 450
    if-eqz v7, :cond_9

    .line 451
    .line 452
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 453
    .line 454
    .line 455
    move-result-object v7

    .line 456
    check-cast v7, Lnqy;

    .line 457
    .line 458
    invoke-virtual {v7, v3, v5}, Lnqy;->a(ILj$/time/Instant;)V

    .line 459
    .line 460
    .line 461
    goto :goto_1

    .line 462
    :cond_9
    new-instance v3, Lix;

    .line 463
    .line 464
    invoke-direct {v3, v1}, Lix;-><init>(I)V

    .line 465
    .line 466
    .line 467
    invoke-static {p0, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 468
    .line 469
    .line 470
    invoke-static {p0}, Lilg;->c(Ljava/util/List;)V

    .line 471
    .line 472
    .line 473
    new-instance v1, Ljava/util/ArrayList;

    .line 474
    .line 475
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 476
    .line 477
    .line 478
    move-result v3

    .line 479
    invoke-direct {v1, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 480
    .line 481
    .line 482
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 483
    .line 484
    .line 485
    move-result-object p0

    .line 486
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 487
    .line 488
    .line 489
    move-result v3

    .line 490
    if-eqz v3, :cond_a

    .line 491
    .line 492
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v3

    .line 496
    check-cast v3, Lnqy;

    .line 497
    .line 498
    iget-object v3, v3, Lnqy;->a:Ljava/lang/Object;

    .line 499
    .line 500
    check-cast v3, Lilf;

    .line 501
    .line 502
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 503
    .line 504
    .line 505
    goto :goto_2

    .line 506
    :cond_a
    invoke-static {v1}, Lilg;->f(Ljava/util/List;)[B

    .line 507
    .line 508
    .line 509
    move-result-object p0

    .line 510
    move-object v3, v0

    .line 511
    check-cast v3, Liky;

    .line 512
    .line 513
    iget-object v3, v3, Liky;->e:[B

    .line 514
    .line 515
    invoke-static {p0, v3}, Ljava/util/Arrays;->equals([B[B)Z

    .line 516
    .line 517
    .line 518
    move-result v3

    .line 519
    if-eqz v3, :cond_b

    .line 520
    .line 521
    monitor-exit v2

    .line 522
    return-void

    .line 523
    :cond_b
    check-cast v0, Liky;

    .line 524
    .line 525
    iput-object p0, v0, Liky;->e:[B

    .line 526
    .line 527
    sget-object p0, Liky;->a:Lxin;

    .line 528
    .line 529
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    check-cast p0, Lxij;

    .line 534
    .line 535
    const-string v0, "com/google/android/apps/inputmethod/libs/mozc/ime/MozcContactsDataHandler"

    .line 536
    .line 537
    const-string v3, "maybeImportUserDictionary"

    .line 538
    .line 539
    const/16 v5, 0xd7

    .line 540
    .line 541
    invoke-interface {p0, v0, v3, v5, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 542
    .line 543
    .line 544
    move-result-object p0

    .line 545
    check-cast p0, Lxij;

    .line 546
    .line 547
    const-string v0, "Contact importer identified %s records"

    .line 548
    .line 549
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 550
    .line 551
    .line 552
    move-result v3

    .line 553
    invoke-interface {p0, v0, v3}, Lxij;->u(Ljava/lang/String;I)V

    .line 554
    .line 555
    .line 556
    const-string p0, "__auto_imported_android_contacts_dictionary"

    .line 557
    .line 558
    invoke-static {v1}, Lilg;->a(Ljava/util/List;)Lwyx;

    .line 559
    .line 560
    .line 561
    move-result-object v0

    .line 562
    invoke-virtual {v2, p0, v0}, Limq;->a(Ljava/lang/String;Ljava/util/List;)V

    .line 563
    .line 564
    .line 565
    monitor-exit v2

    .line 566
    return-void

    .line 567
    :goto_3
    monitor-exit v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 568
    throw p0

    .line 569
    :catchall_0
    move-exception v0

    .line 570
    move-object p0, v0

    .line 571
    goto :goto_3

    .line 572
    :pswitch_7
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 573
    .line 574
    check-cast v0, Landroid/support/v7/widget/RecyclerView;

    .line 575
    .line 576
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 577
    .line 578
    iget v2, p0, Lmp;->a:I

    .line 579
    .line 580
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 581
    .line 582
    if-eqz v1, :cond_c

    .line 583
    .line 584
    new-instance v3, Lroa;

    .line 585
    .line 586
    check-cast p0, Lhtt;

    .line 587
    .line 588
    invoke-direct {v3, p0, v0, v2}, Lroa;-><init>(Lhtt;Landroid/support/v7/widget/RecyclerView;I)V

    .line 589
    .line 590
    .line 591
    invoke-virtual {v1, v3}, Lka;->j(Lroa;)Z

    .line 592
    .line 593
    .line 594
    return-void

    .line 595
    :cond_c
    check-cast p0, Lhtt;

    .line 596
    .line 597
    invoke-virtual {p0, v0, v2}, Lhtt;->E(Landroid/support/v7/widget/RecyclerView;I)V

    .line 598
    .line 599
    .line 600
    return-void

    .line 601
    :pswitch_8
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 602
    .line 603
    check-cast v0, Lfjp;

    .line 604
    .line 605
    iput v3, v0, Lfjp;->i:I

    .line 606
    .line 607
    iget v1, p0, Lmp;->a:I

    .line 608
    .line 609
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 610
    .line 611
    check-cast p0, Ljava/lang/String;

    .line 612
    .line 613
    invoke-virtual {v0, p0, v1}, Lfjp;->a(Ljava/lang/String;I)V

    .line 614
    .line 615
    .line 616
    return-void

    .line 617
    :pswitch_9
    iget-object v0, p0, Lmp;->c:Ljava/lang/Object;

    .line 618
    .line 619
    check-cast v0, Lfeo;

    .line 620
    .line 621
    iget-boolean v1, v0, Lfeo;->d:Z

    .line 622
    .line 623
    if-eqz v1, :cond_f

    .line 624
    .line 625
    iget v1, p0, Lmp;->a:I

    .line 626
    .line 627
    iget v2, v0, Lfeo;->e:I

    .line 628
    .line 629
    if-ne v2, v1, :cond_f

    .line 630
    .line 631
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 632
    .line 633
    check-cast p0, Landroid/content/Context;

    .line 634
    .line 635
    invoke-virtual {v0, p0}, Lfeo;->b(Landroid/content/Context;)V

    .line 636
    .line 637
    .line 638
    return-void

    .line 639
    :pswitch_a
    iget v0, p0, Lmp;->a:I

    .line 640
    .line 641
    if-eq v0, v4, :cond_d

    .line 642
    .line 643
    move v4, v5

    .line 644
    :cond_d
    iget-object v0, p0, Lmp;->c:Ljava/lang/Object;

    .line 645
    .line 646
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 647
    .line 648
    check-cast v0, Leqg;

    .line 649
    .line 650
    iget-object v1, v0, Leqg;->b:Lepj;

    .line 651
    .line 652
    iget-object v0, v0, Leqg;->a:Lepi;

    .line 653
    .line 654
    check-cast p0, Lepg;

    .line 655
    .line 656
    invoke-interface {v1, v0, v4, p0}, Lepj;->c(Lepi;ILepg;)V

    .line 657
    .line 658
    .line 659
    return-void

    .line 660
    :pswitch_b
    iget v0, p0, Lmp;->a:I

    .line 661
    .line 662
    iget-object v1, p0, Lmp;->b:Ljava/lang/Object;

    .line 663
    .line 664
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 665
    .line 666
    .line 667
    move-result-object v0

    .line 668
    check-cast v1, Lcac;

    .line 669
    .line 670
    iget-object v1, v1, Lcac;->c:Ljava/util/HashMap;

    .line 671
    .line 672
    invoke-virtual {v1, v0}, Ljava/util/HashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 673
    .line 674
    .line 675
    move-result-object v0

    .line 676
    check-cast v0, Lcab;

    .line 677
    .line 678
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 679
    .line 680
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 681
    .line 682
    .line 683
    return-void

    .line 684
    :pswitch_c
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 685
    .line 686
    iget v1, p0, Lmp;->a:I

    .line 687
    .line 688
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 689
    .line 690
    check-cast v0, Lave;

    .line 691
    .line 692
    invoke-virtual {v0, v1, p0}, Lave;->a(ILjava/util/concurrent/Future;)V

    .line 693
    .line 694
    .line 695
    return-void

    .line 696
    :pswitch_d
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 697
    .line 698
    check-cast v0, Laqk;

    .line 699
    .line 700
    iget-object v1, v0, Laqk;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 701
    .line 702
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 703
    .line 704
    .line 705
    move-result v1

    .line 706
    if-eqz v1, :cond_f

    .line 707
    .line 708
    iget-object v1, p0, Lmp;->c:Ljava/lang/Object;

    .line 709
    .line 710
    iget-object v4, v0, Laqk;->g:Ljava/util/List;

    .line 711
    .line 712
    invoke-static {v4, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 713
    .line 714
    .line 715
    move-result v4

    .line 716
    if-eqz v4, :cond_f

    .line 717
    .line 718
    const-string v4, "CameraPresencePrvdr"

    .line 719
    .line 720
    invoke-static {v4, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 721
    .line 722
    .line 723
    iget-object v3, v0, Laqk;->e:Lasb;

    .line 724
    .line 725
    if-eqz v3, :cond_e

    .line 726
    .line 727
    invoke-interface {v3}, Lasb;->c()Lycb;

    .line 728
    .line 729
    .line 730
    :cond_e
    iget p0, p0, Lmp;->a:I

    .line 731
    .line 732
    add-int/2addr p0, v2

    .line 733
    invoke-virtual {v0, p0, v1}, Laqk;->d(ILjava/util/List;)V

    .line 734
    .line 735
    .line 736
    goto :goto_4

    .line 737
    :pswitch_e
    iget v0, p0, Lmp;->a:I

    .line 738
    .line 739
    iget-object v1, p0, Lmp;->c:Ljava/lang/Object;

    .line 740
    .line 741
    new-instance v2, Lmp;

    .line 742
    .line 743
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 744
    .line 745
    const/4 v3, 0x6

    .line 746
    invoke-direct {v2, p0, v1, v0, v3}, Lmp;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 747
    .line 748
    .line 749
    check-cast p0, Laqk;

    .line 750
    .line 751
    iget-object p0, p0, Laqk;->a:Ljava/util/concurrent/Executor;

    .line 752
    .line 753
    invoke-interface {p0, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 754
    .line 755
    .line 756
    goto :goto_4

    .line 757
    :pswitch_f
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 758
    .line 759
    invoke-static {v0}, Lta;->o(Labf;)I

    .line 760
    .line 761
    .line 762
    move-result v0

    .line 763
    iget v1, p0, Lmp;->a:I

    .line 764
    .line 765
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 766
    .line 767
    check-cast p0, Laki;

    .line 768
    .line 769
    invoke-virtual {p0, v0, v1}, Laki;->m(II)V

    .line 770
    .line 771
    .line 772
    goto :goto_4

    .line 773
    :pswitch_10
    iget-object v0, p0, Lmp;->b:Ljava/lang/Object;

    .line 774
    .line 775
    iget v1, p0, Lmp;->a:I

    .line 776
    .line 777
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 778
    .line 779
    check-cast p0, Laki;

    .line 780
    .line 781
    invoke-virtual {p0, v1, v0}, Laki;->a(ILapp;)V

    .line 782
    .line 783
    .line 784
    goto :goto_4

    .line 785
    :pswitch_11
    new-instance v0, Landroid/content/Intent;

    .line 786
    .line 787
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 788
    .line 789
    .line 790
    const-string v1, "androidx.activity.result.contract.action.INTENT_SENDER_REQUEST"

    .line 791
    .line 792
    invoke-virtual {v0, v1}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 793
    .line 794
    .line 795
    move-result-object v0

    .line 796
    const-string v1, "androidx.activity.result.contract.extra.SEND_INTENT_EXCEPTION"

    .line 797
    .line 798
    iget-object v2, p0, Lmp;->b:Ljava/lang/Object;

    .line 799
    .line 800
    invoke-virtual {v0, v1, v2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/io/Serializable;)Landroid/content/Intent;

    .line 801
    .line 802
    .line 803
    move-result-object v0

    .line 804
    iget v1, p0, Lmp;->a:I

    .line 805
    .line 806
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 807
    .line 808
    check-cast p0, Lnr;

    .line 809
    .line 810
    invoke-virtual {p0, v1, v5, v0}, Lnr;->g(IILandroid/content/Intent;)Z

    .line 811
    .line 812
    .line 813
    goto :goto_4

    .line 814
    :pswitch_12
    iget v0, p0, Lmp;->a:I

    .line 815
    .line 816
    iget-object v1, p0, Lmp;->b:Ljava/lang/Object;

    .line 817
    .line 818
    iget-object p0, p0, Lmp;->c:Ljava/lang/Object;

    .line 819
    .line 820
    check-cast p0, Landroid/widget/TextView;

    .line 821
    .line 822
    check-cast v1, Landroid/graphics/Typeface;

    .line 823
    .line 824
    invoke-static {p0, v1, v0}, Lhu;->f(Landroid/widget/TextView;Landroid/graphics/Typeface;I)V

    .line 825
    .line 826
    .line 827
    goto :goto_4

    .line 828
    :pswitch_13
    iget-object v0, p0, Lmp;->c:Ljava/lang/Object;

    .line 829
    .line 830
    check-cast v0, Lsl;

    .line 831
    .line 832
    iget-object v0, v0, Lsl;->a:Ljava/lang/Object;

    .line 833
    .line 834
    iget v1, p0, Lmp;->a:I

    .line 835
    .line 836
    iget-object p0, p0, Lmp;->b:Ljava/lang/Object;

    .line 837
    .line 838
    check-cast p0, Lnr;

    .line 839
    .line 840
    invoke-virtual {p0, v1, v0}, Lnr;->h(ILjava/lang/Object;)V

    .line 841
    .line 842
    .line 843
    :cond_f
    :goto_4
    return-void

    .line 844
    nop

    .line 845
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
