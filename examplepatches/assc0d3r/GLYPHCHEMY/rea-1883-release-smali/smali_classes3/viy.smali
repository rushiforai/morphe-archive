.class public final synthetic Lviy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/google/android/material/loadingindicator/LoadingIndicator;I)V
    .locals 0

    .line 13
    iput p2, p0, Lviy;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lviy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lcom/google/android/material/loadingindicator/LoadingIndicator;I[B)V
    .locals 0

    .line 14
    iput p2, p0, Lviy;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lviy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lviy;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lviy;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lvvq;I)V
    .locals 0

    .line 1
    iput p2, p0, Lviy;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lviy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Lwat;I)V
    .locals 0

    .line 15
    iput p2, p0, Lviy;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lviy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lwat;I[B)V
    .locals 0

    .line 16
    iput p2, p0, Lviy;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lviy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget v0, p0, Lviy;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x1

    .line 7
    const/4 v5, 0x0

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast p0, Lwee;

    .line 14
    .line 15
    const/4 v0, -0x1

    .line 16
    iput v0, p0, Lwee;->k:I

    .line 17
    .line 18
    invoke-virtual {p0}, Lwee;->invalidate()V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :pswitch_0
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Lwat;

    .line 25
    .line 26
    invoke-virtual {p0}, Lwat;->getCurrentDrawable()Landroid/graphics/drawable/Drawable;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lwbm;

    .line 31
    .line 32
    invoke-virtual {v0, v5, v5, v4}, Lwbm;->l(ZZZ)Z

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0}, Lwat;->b()Lwbi;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    if-eqz v0, :cond_0

    .line 40
    .line 41
    invoke-virtual {p0}, Lwat;->b()Lwbi;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-virtual {v0}, Lwbi;->isVisible()Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-nez v0, :cond_c

    .line 50
    .line 51
    :cond_0
    invoke-virtual {p0}, Lwat;->c()Lwbq;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    if-eqz v0, :cond_1

    .line 56
    .line 57
    invoke-virtual {p0}, Lwat;->c()Lwbq;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    invoke-virtual {v0}, Lwbq;->isVisible()Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-nez v0, :cond_c

    .line 66
    .line 67
    :cond_1
    invoke-virtual {p0, v1}, Lwat;->setVisibility(I)V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :pswitch_1
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast p0, Lwat;

    .line 74
    .line 75
    invoke-virtual {p0}, Lwat;->e()V

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_2
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast p0, Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 82
    .line 83
    iget-object v0, p0, Lcom/google/android/material/loadingindicator/LoadingIndicator;->a:Lwae;

    .line 84
    .line 85
    invoke-virtual {v0, v5, v5, v4}, Lwae;->a(ZZZ)Z

    .line 86
    .line 87
    .line 88
    invoke-virtual {v0}, Lwae;->isVisible()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-nez v0, :cond_c

    .line 93
    .line 94
    invoke-virtual {p0, v1}, Lcom/google/android/material/loadingindicator/LoadingIndicator;->setVisibility(I)V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :pswitch_3
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Lcom/google/android/material/loadingindicator/LoadingIndicator;

    .line 101
    .line 102
    invoke-virtual {p0}, Lcom/google/android/material/loadingindicator/LoadingIndicator;->a()V

    .line 103
    .line 104
    .line 105
    return-void

    .line 106
    :pswitch_4
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast p0, Lcom/google/android/material/button/MaterialButton;

    .line 109
    .line 110
    iget-boolean v0, p0, Lcom/google/android/material/button/MaterialButton;->j:Z

    .line 111
    .line 112
    if-eqz v0, :cond_2

    .line 113
    .line 114
    iget-boolean v0, p0, Lcom/google/android/material/button/MaterialButton;->l:Z

    .line 115
    .line 116
    if-eqz v0, :cond_2

    .line 117
    .line 118
    iget-object v0, p0, Lcom/google/android/material/button/MaterialButton;->b:Lvwh;

    .line 119
    .line 120
    invoke-virtual {v0, v5}, Lvwh;->a(Z)Lwcw;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    if-eqz v0, :cond_2

    .line 125
    .line 126
    invoke-virtual {v0}, Lwcw;->s()F

    .line 127
    .line 128
    .line 129
    move-result v0

    .line 130
    const v1, 0x3de147ae    # 0.11f

    .line 131
    .line 132
    .line 133
    mul-float/2addr v0, v1

    .line 134
    float-to-int v5, v0

    .line 135
    :cond_2
    iput v5, p0, Lcom/google/android/material/button/MaterialButton;->k:I

    .line 136
    .line 137
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->C()V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p0}, Lcom/google/android/material/button/MaterialButton;->invalidate()V

    .line 141
    .line 142
    .line 143
    return-void

    .line 144
    :pswitch_5
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 145
    .line 146
    check-cast p0, Lvvq;

    .line 147
    .line 148
    iput-boolean v5, p0, Lvvq;->b:Z

    .line 149
    .line 150
    iget-object v0, p0, Lvvq;->c:Lcom/google/android/material/bottomsheet/BottomSheetBehavior;

    .line 151
    .line 152
    iget-object v1, v0, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->z:Lbsd;

    .line 153
    .line 154
    if-eqz v1, :cond_3

    .line 155
    .line 156
    invoke-virtual {v1}, Lbsd;->l()Z

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-eqz v1, :cond_3

    .line 161
    .line 162
    iget v0, p0, Lvvq;->a:I

    .line 163
    .line 164
    invoke-virtual {p0, v0}, Lvvq;->a(I)V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :cond_3
    iget v1, v0, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->y:I

    .line 169
    .line 170
    if-ne v1, v2, :cond_c

    .line 171
    .line 172
    iget p0, p0, Lvvq;->a:I

    .line 173
    .line 174
    invoke-virtual {v0, p0}, Lcom/google/android/material/bottomsheet/BottomSheetBehavior;->Y(I)V

    .line 175
    .line 176
    .line 177
    return-void

    .line 178
    :pswitch_6
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 179
    .line 180
    check-cast p0, Lvte;

    .line 181
    .line 182
    iput-boolean v4, p0, Lvte;->j:Z

    .line 183
    .line 184
    iget-object p0, p0, Lvte;->u:Landroid/app/Activity;

    .line 185
    .line 186
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V

    .line 187
    .line 188
    .line 189
    return-void

    .line 190
    :pswitch_7
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 191
    .line 192
    check-cast p0, Lvsq;

    .line 193
    .line 194
    iget-object v0, p0, Lvsq;->a:Lvsp;

    .line 195
    .line 196
    if-eqz v0, :cond_c

    .line 197
    .line 198
    invoke-interface {v0, v2}, Lvsp;->a(I)V

    .line 199
    .line 200
    .line 201
    iput-object v3, p0, Lvsq;->a:Lvsp;

    .line 202
    .line 203
    return-void

    .line 204
    :pswitch_8
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast p0, Lvsq;

    .line 207
    .line 208
    iget-object v0, p0, Lvsq;->a:Lvsp;

    .line 209
    .line 210
    if-eqz v0, :cond_c

    .line 211
    .line 212
    invoke-interface {v0, v4}, Lvsp;->a(I)V

    .line 213
    .line 214
    .line 215
    iput-object v3, p0, Lvsq;->a:Lvsp;

    .line 216
    .line 217
    return-void

    .line 218
    :pswitch_9
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast p0, Landroid/widget/EditText;

    .line 221
    .line 222
    invoke-virtual {p0, v4}, Landroid/widget/EditText;->setFocusable(Z)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {p0, v4}, Landroid/widget/EditText;->setFocusableInTouchMode(Z)V

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :pswitch_a
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 230
    .line 231
    check-cast p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;

    .line 232
    .line 233
    iput-boolean v5, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->d:Z

    .line 234
    .line 235
    sget-object v0, Lswj;->a:Lacjv;

    .line 236
    .line 237
    if-eqz v0, :cond_c

    .line 238
    .line 239
    iget-object v1, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->c:Lvtj;

    .line 240
    .line 241
    if-eqz v1, :cond_c

    .line 242
    .line 243
    new-instance v2, Laavh;

    .line 244
    .line 245
    invoke-direct {v2, v3}, Laavh;-><init>([B)V

    .line 246
    .line 247
    .line 248
    iget-object v1, v1, Lvtj;->f:Labge;

    .line 249
    .line 250
    iget-object v1, v1, Labge;->b:Ljava/lang/String;

    .line 251
    .line 252
    invoke-virtual {v2, v1}, Laavh;->g(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    iget-object v1, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->c:Lvtj;

    .line 256
    .line 257
    iget-object v1, v1, Lvtj;->e:Ljava/lang/String;

    .line 258
    .line 259
    invoke-virtual {v2, v1}, Laavh;->i(Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    iget-object p0, p0, Lcom/google/android/libraries/surveys/internal/view/EmbeddedSurveyFragment;->c:Lvtj;

    .line 263
    .line 264
    iget-object p0, p0, Lvtj;->l:Lvqw;

    .line 265
    .line 266
    invoke-virtual {v2, p0}, Laavh;->h(Lvqw;)V

    .line 267
    .line 268
    .line 269
    invoke-virtual {v2}, Laavh;->f()Lvqs;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    invoke-virtual {v0, p0}, Lacjv;->i(Lvqs;)V

    .line 274
    .line 275
    .line 276
    return-void

    .line 277
    :pswitch_b
    new-instance v0, Ladnf;

    .line 278
    .line 279
    invoke-direct {v0}, Ladnf;-><init>()V

    .line 280
    .line 281
    .line 282
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 283
    .line 284
    sget-object v1, Lvqq;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 285
    .line 286
    check-cast p0, Lvqp;

    .line 287
    .line 288
    iget-object v7, p0, Lvqp;->b:Ljava/lang/Object;

    .line 289
    .line 290
    iget-object v3, p0, Lvqp;->a:Ljava/lang/Object;

    .line 291
    .line 292
    iget-object p0, p0, Lvqp;->c:Ljava/lang/Object;

    .line 293
    .line 294
    monitor-enter v1

    .line 295
    :try_start_0
    move-object v6, v3

    .line 296
    check-cast v6, Lvql;

    .line 297
    .line 298
    iget-object v12, v6, Lvql;->c:Ljava/lang/Object;

    .line 299
    .line 300
    invoke-static {v12}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 301
    .line 302
    .line 303
    move-result v6

    .line 304
    if-eqz v6, :cond_4

    .line 305
    .line 306
    const-string p0, "SurveyController"

    .line 307
    .line 308
    const-string v0, "No trigger ID set, ignoring show request."

    .line 309
    .line 310
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 311
    .line 312
    .line 313
    sget-object p0, Lvqk;->d:Lvqk;

    .line 314
    .line 315
    check-cast v12, Ljava/lang/String;

    .line 316
    .line 317
    invoke-static {v12, p0}, Lyld;->d(Ljava/lang/String;Lvqk;)V

    .line 318
    .line 319
    .line 320
    monitor-exit v1

    .line 321
    return-void

    .line 322
    :cond_4
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 323
    .line 324
    .line 325
    move-result-object v6

    .line 326
    invoke-virtual {v6}, Lj$/time/Instant;->toEpochMilli()J

    .line 327
    .line 328
    .line 329
    move-result-wide v8

    .line 330
    move-object v6, p0

    .line 331
    check-cast v6, Lvqq;

    .line 332
    .line 333
    iput-wide v8, v6, Lvqq;->g:J

    .line 334
    .line 335
    check-cast p0, Lvqq;

    .line 336
    .line 337
    iget-object p0, p0, Lvqq;->c:Lvqr;

    .line 338
    .line 339
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 340
    .line 341
    .line 342
    move-result-object v6

    .line 343
    invoke-virtual {v6}, Lj$/time/Instant;->toEpochMilli()J

    .line 344
    .line 345
    .line 346
    move-result-wide v8

    .line 347
    iget-object p0, p0, Lvqr;->c:Ljava/util/Map;

    .line 348
    .line 349
    invoke-static {v8, v9}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 350
    .line 351
    .line 352
    move-result-object v6

    .line 353
    invoke-interface {p0, v12, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 354
    .line 355
    .line 356
    sget-object p0, Labgi;->a:Labgi;

    .line 357
    .line 358
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    invoke-virtual {p0}, Laawz;->O()V

    .line 363
    .line 364
    .line 365
    iget-object v6, p0, Laawz;->b:Laaxe;

    .line 366
    .line 367
    check-cast v6, Labgi;

    .line 368
    .line 369
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 370
    .line 371
    .line 372
    move-object v8, v12

    .line 373
    check-cast v8, Ljava/lang/String;

    .line 374
    .line 375
    iput-object v8, v6, Labgi;->b:Ljava/lang/String;

    .line 376
    .line 377
    sget-object v6, Lvri;->c:Lswj;

    .line 378
    .line 379
    sget-object v6, Lvri;->b:Landroid/content/Context;

    .line 380
    .line 381
    sget-object v8, Labyj;->a:Labyj;

    .line 382
    .line 383
    iget-object v8, v8, Labyj;->b:Labyk;

    .line 384
    .line 385
    sget-object v8, Labyk;->c:Lveg;

    .line 386
    .line 387
    invoke-virtual {v8, v6}, Lveg;->k(Landroid/content/Context;)Z

    .line 388
    .line 389
    .line 390
    move-result v6

    .line 391
    invoke-static {v6}, Lvri;->c(Z)Z

    .line 392
    .line 393
    .line 394
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 395
    .line 396
    .line 397
    move-result-object v6

    .line 398
    invoke-virtual {v6}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;

    .line 399
    .line 400
    .line 401
    move-result-object v6

    .line 402
    sget-object v8, Lvri;->c:Lswj;

    .line 403
    .line 404
    sget-object v8, Lvri;->b:Landroid/content/Context;

    .line 405
    .line 406
    invoke-static {v8}, Labyd;->a(Landroid/content/Context;)Z

    .line 407
    .line 408
    .line 409
    move-result v8

    .line 410
    invoke-static {v8}, Lvri;->b(Z)Z

    .line 411
    .line 412
    .line 413
    move-result v8

    .line 414
    if-eqz v8, :cond_5

    .line 415
    .line 416
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 417
    .line 418
    .line 419
    move-result-object v6

    .line 420
    invoke-virtual {v6}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 421
    .line 422
    .line 423
    move-result-object v6

    .line 424
    :cond_5
    invoke-static {v6}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 425
    .line 426
    .line 427
    move-result-object v6

    .line 428
    invoke-virtual {p0}, Laawz;->O()V

    .line 429
    .line 430
    .line 431
    iget-object v8, p0, Laawz;->b:Laaxe;

    .line 432
    .line 433
    check-cast v8, Labgi;

    .line 434
    .line 435
    iget-object v9, v8, Labgi;->c:Laaxu;

    .line 436
    .line 437
    invoke-interface {v9}, Laaxu;->c()Z

    .line 438
    .line 439
    .line 440
    move-result v10

    .line 441
    if-nez v10, :cond_6

    .line 442
    .line 443
    invoke-static {v9}, Laaxe;->E(Laaxu;)Laaxu;

    .line 444
    .line 445
    .line 446
    move-result-object v9

    .line 447
    iput-object v9, v8, Labgi;->c:Laaxu;

    .line 448
    .line 449
    :cond_6
    iget-object v8, v8, Labgi;->c:Laaxu;

    .line 450
    .line 451
    invoke-static {v6, v8}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 452
    .line 453
    .line 454
    move-object v6, v3

    .line 455
    check-cast v6, Lvql;

    .line 456
    .line 457
    iget-boolean v13, v6, Lvql;->a:Z

    .line 458
    .line 459
    invoke-virtual {p0}, Laawz;->O()V

    .line 460
    .line 461
    .line 462
    iget-object v6, p0, Laawz;->b:Laaxe;

    .line 463
    .line 464
    check-cast v6, Labgi;

    .line 465
    .line 466
    iput-boolean v13, v6, Labgi;->d:Z

    .line 467
    .line 468
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 469
    .line 470
    .line 471
    move-result-object p0

    .line 472
    check-cast p0, Labgi;

    .line 473
    .line 474
    check-cast v3, Lvql;

    .line 475
    .line 476
    iget-object v3, v3, Lvql;->b:Ljava/lang/Object;

    .line 477
    .line 478
    move-object v6, v3

    .line 479
    check-cast v6, Landroid/content/Context;

    .line 480
    .line 481
    invoke-static {v6}, Lvrk;->d(Landroid/content/Context;)Labeu;

    .line 482
    .line 483
    .line 484
    move-result-object v6

    .line 485
    sget-object v8, Labek;->a:Labek;

    .line 486
    .line 487
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 488
    .line 489
    .line 490
    move-result-object v8

    .line 491
    invoke-virtual {v8}, Laawz;->O()V

    .line 492
    .line 493
    .line 494
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 495
    .line 496
    check-cast v9, Labek;

    .line 497
    .line 498
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    iput-object p0, v9, Labek;->c:Labgi;

    .line 502
    .line 503
    iget p0, v9, Labek;->b:I

    .line 504
    .line 505
    or-int/2addr p0, v4

    .line 506
    iput p0, v9, Labek;->b:I

    .line 507
    .line 508
    invoke-virtual {v8}, Laawz;->O()V

    .line 509
    .line 510
    .line 511
    iget-object p0, v8, Laawz;->b:Laaxe;

    .line 512
    .line 513
    check-cast p0, Labek;

    .line 514
    .line 515
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    iput-object v6, p0, Labek;->d:Labeu;

    .line 519
    .line 520
    iget v4, p0, Labek;->b:I

    .line 521
    .line 522
    or-int/2addr v4, v2

    .line 523
    iput v4, p0, Labek;->b:I

    .line 524
    .line 525
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 526
    .line 527
    .line 528
    move-result-object p0

    .line 529
    move-object v8, p0

    .line 530
    check-cast v8, Labek;

    .line 531
    .line 532
    new-instance v9, Ladnf;

    .line 533
    .line 534
    invoke-direct {v9}, Ladnf;-><init>()V

    .line 535
    .line 536
    .line 537
    if-nez v8, :cond_7

    .line 538
    .line 539
    const-string p0, "NetworkCallerGrpc"

    .line 540
    .line 541
    const-string v2, "Survey trigger request was null"

    .line 542
    .line 543
    invoke-static {p0, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 544
    .line 545
    .line 546
    goto :goto_0

    .line 547
    :cond_7
    invoke-static {}, Lvqx;->a()Ljava/util/concurrent/Executor;

    .line 548
    .line 549
    .line 550
    move-result-object p0

    .line 551
    new-instance v6, Lwhj;

    .line 552
    .line 553
    const/4 v10, 0x1

    .line 554
    const/4 v11, 0x0

    .line 555
    invoke-direct/range {v6 .. v11}, Lwhj;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 556
    .line 557
    .line 558
    invoke-interface {p0, v6}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 559
    .line 560
    .line 561
    :goto_0
    sget-object p0, Labcw;->a:Labcw;

    .line 562
    .line 563
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 564
    .line 565
    .line 566
    move-result-object p0

    .line 567
    invoke-virtual {p0}, Laawz;->O()V

    .line 568
    .line 569
    .line 570
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 571
    .line 572
    check-cast v2, Labcw;

    .line 573
    .line 574
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 575
    .line 576
    .line 577
    check-cast v12, Ljava/lang/String;

    .line 578
    .line 579
    iput-object v12, v2, Labcw;->b:Ljava/lang/String;

    .line 580
    .line 581
    invoke-virtual {p0}, Laawz;->O()V

    .line 582
    .line 583
    .line 584
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 585
    .line 586
    check-cast v2, Labcw;

    .line 587
    .line 588
    iput-boolean v13, v2, Labcw;->c:Z

    .line 589
    .line 590
    invoke-virtual {p0}, Laawz;->O()V

    .line 591
    .line 592
    .line 593
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 594
    .line 595
    check-cast v2, Labcw;

    .line 596
    .line 597
    iput-boolean v5, v2, Labcw;->d:Z

    .line 598
    .line 599
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 600
    .line 601
    .line 602
    move-result-object p0

    .line 603
    check-cast p0, Labcw;

    .line 604
    .line 605
    sget-object v2, Lvri;->c:Lswj;

    .line 606
    .line 607
    sget-object v2, Lvri;->b:Landroid/content/Context;

    .line 608
    .line 609
    invoke-static {v2}, Labxh;->a(Landroid/content/Context;)Z

    .line 610
    .line 611
    .line 612
    move-result v2

    .line 613
    invoke-static {v2}, Lvri;->c(Z)Z

    .line 614
    .line 615
    .line 616
    move-result v2

    .line 617
    if-eqz v2, :cond_8

    .line 618
    .line 619
    invoke-static {}, Lvrj;->a()Lvrj;

    .line 620
    .line 621
    .line 622
    move-result-object v4

    .line 623
    sget-object v2, Labcx;->a:Labcx;

    .line 624
    .line 625
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 626
    .line 627
    .line 628
    move-result-object v2

    .line 629
    invoke-virtual {v2}, Laawz;->O()V

    .line 630
    .line 631
    .line 632
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 633
    .line 634
    check-cast v5, Labcx;

    .line 635
    .line 636
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    iput-object p0, v5, Labcx;->c:Ljava/lang/Object;

    .line 640
    .line 641
    const/4 p0, 0x3

    .line 642
    iput p0, v5, Labcx;->b:I

    .line 643
    .line 644
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 645
    .line 646
    .line 647
    move-result-object p0

    .line 648
    move-object v5, p0

    .line 649
    check-cast v5, Labcx;

    .line 650
    .line 651
    invoke-virtual {v0}, Ladnf;->b()Laazg;

    .line 652
    .line 653
    .line 654
    move-result-object v6

    .line 655
    invoke-virtual {v0}, Ladnf;->a()Laawq;

    .line 656
    .line 657
    .line 658
    move-result-object v7

    .line 659
    move-object v8, v3

    .line 660
    check-cast v8, Landroid/content/Context;

    .line 661
    .line 662
    const/4 v9, 0x0

    .line 663
    invoke-virtual/range {v4 .. v9}, Lvrj;->c(Labcx;Laazg;Laawq;Landroid/content/Context;Ljava/lang/String;)V

    .line 664
    .line 665
    .line 666
    :cond_8
    monitor-exit v1

    .line 667
    return-void

    .line 668
    :goto_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 669
    throw p0

    .line 670
    :catchall_0
    move-exception v0

    .line 671
    move-object p0, v0

    .line 672
    goto :goto_1

    .line 673
    :pswitch_c
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 674
    .line 675
    check-cast p0, Lvqg;

    .line 676
    .line 677
    invoke-virtual {p0}, Lvqg;->b()V

    .line 678
    .line 679
    .line 680
    return-void

    .line 681
    :pswitch_d
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 682
    .line 683
    move-object v0, p0

    .line 684
    check-cast v0, Lvpn;

    .line 685
    .line 686
    iget-object v1, v0, Lvpn;->h:Ljava/lang/Object;

    .line 687
    .line 688
    monitor-enter v1

    .line 689
    :try_start_1
    move-object v2, p0

    .line 690
    check-cast v2, Lvpn;

    .line 691
    .line 692
    iget-object v2, v2, Lvpn;->k:Lycb;

    .line 693
    .line 694
    move-object v5, p0

    .line 695
    check-cast v5, Lvpn;

    .line 696
    .line 697
    iget v5, v5, Lvpn;->l:I

    .line 698
    .line 699
    if-nez v5, :cond_b

    .line 700
    .line 701
    if-eqz v2, :cond_b

    .line 702
    .line 703
    move-object v5, p0

    .line 704
    check-cast v5, Lvpn;

    .line 705
    .line 706
    iput-object v3, v5, Lvpn;->k:Lycb;

    .line 707
    .line 708
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 709
    invoke-interface {v2, v4}, Lycb;->cancel(Z)Z

    .line 710
    .line 711
    .line 712
    move-result v1

    .line 713
    if-nez v1, :cond_9

    .line 714
    .line 715
    :try_start_2
    invoke-static {v2}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 716
    .line 717
    .line 718
    move-result-object v1

    .line 719
    check-cast v1, Landroid/database/sqlite/SQLiteDatabase;

    .line 720
    .line 721
    invoke-virtual {v1}, Landroid/database/sqlite/SQLiteDatabase;->close()V
    :try_end_2
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_2 .. :try_end_2} :catch_0

    .line 722
    .line 723
    .line 724
    :catch_0
    :cond_9
    iget-object v1, v0, Lvpn;->b:Landroid/content/Context;

    .line 725
    .line 726
    invoke-virtual {v1, p0}, Landroid/content/Context;->unregisterComponentCallbacks(Landroid/content/ComponentCallbacks;)V

    .line 727
    .line 728
    .line 729
    iget-object p0, v0, Lvpn;->g:Ljava/util/Set;

    .line 730
    .line 731
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 732
    .line 733
    .line 734
    move-result-object p0

    .line 735
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 736
    .line 737
    .line 738
    move-result v0

    .line 739
    if-eqz v0, :cond_c

    .line 740
    .line 741
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 742
    .line 743
    .line 744
    move-result-object v0

    .line 745
    check-cast v0, Ljava/lang/ref/WeakReference;

    .line 746
    .line 747
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 748
    .line 749
    .line 750
    move-result-object v0

    .line 751
    if-nez v0, :cond_a

    .line 752
    .line 753
    invoke-interface {p0}, Ljava/util/Iterator;->remove()V

    .line 754
    .line 755
    .line 756
    :cond_a
    goto :goto_2

    .line 757
    :cond_b
    :try_start_3
    monitor-exit v1

    .line 758
    goto :goto_4

    .line 759
    :goto_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 760
    throw p0

    .line 761
    :catchall_1
    move-exception v0

    .line 762
    move-object p0, v0

    .line 763
    goto :goto_3

    .line 764
    :pswitch_e
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 765
    .line 766
    invoke-interface {p0}, Lvlu;->b()V

    .line 767
    .line 768
    .line 769
    goto :goto_4

    .line 770
    :pswitch_f
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 771
    .line 772
    invoke-interface {p0}, Lvlu;->a()V

    .line 773
    .line 774
    .line 775
    goto :goto_4

    .line 776
    :pswitch_10
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 777
    .line 778
    check-cast p0, Lviq;

    .line 779
    .line 780
    invoke-virtual {p0}, Lviq;->e()V

    .line 781
    .line 782
    .line 783
    goto :goto_4

    .line 784
    :pswitch_11
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 785
    .line 786
    check-cast p0, Lvjf;

    .line 787
    .line 788
    iget-object p0, p0, Lvjf;->r:Ljava/lang/Runnable;

    .line 789
    .line 790
    if-eqz p0, :cond_c

    .line 791
    .line 792
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 793
    .line 794
    .line 795
    goto :goto_4

    .line 796
    :pswitch_12
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 797
    .line 798
    check-cast p0, Lviq;

    .line 799
    .line 800
    invoke-virtual {p0}, Lviq;->b()V

    .line 801
    .line 802
    .line 803
    goto :goto_4

    .line 804
    :pswitch_13
    iget-object p0, p0, Lviy;->a:Ljava/lang/Object;

    .line 805
    .line 806
    check-cast p0, Lvjf;

    .line 807
    .line 808
    iget-object v0, p0, Lvjf;->m:Ljava/lang/Runnable;

    .line 809
    .line 810
    if-eqz v0, :cond_c

    .line 811
    .line 812
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 813
    .line 814
    .line 815
    iput-object v3, p0, Lvjf;->m:Ljava/lang/Runnable;

    .line 816
    .line 817
    :cond_c
    :goto_4
    return-void

    .line 818
    nop

    .line 819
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
