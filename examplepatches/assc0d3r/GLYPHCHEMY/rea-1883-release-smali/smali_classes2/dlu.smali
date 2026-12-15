.class public final synthetic Ldlu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ldlu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldlu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Ldlu;->$cid:I

    .line 2
    .line 3
    const-string v1, "getContext(...)"

    .line 4
    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Ljcu;

    .line 11
    .line 12
    iget-object p0, p0, Ljcu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 13
    .line 14
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v0, "context"

    .line 22
    .line 23
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 27
    .line 28
    const v1, 0x7f150248

    .line 29
    .line 30
    .line 31
    invoke-direct {v0, p0, v1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 32
    .line 33
    .line 34
    goto/16 :goto_2

    .line 35
    .line 36
    :pswitch_0
    sget-object v0, Ljcp;->a:Lxhg;

    .line 37
    .line 38
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    const/16 v1, 0x55

    .line 43
    .line 44
    const-string v2, "MythweaverClientDataSource.kt"

    .line 45
    .line 46
    const-string v3, "com/google/android/apps/inputmethod/libs/search/customsticker/data/repository/MythweaverClientDataSource"

    .line 47
    .line 48
    const-string v4, "initFlow$<anonymous>$<anonymous>"

    .line 49
    .line 50
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Lxhd;

    .line 55
    .line 56
    const-string v1, "closing connection to mythweaver"

    .line 57
    .line 58
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast p0, Lkxb;

    .line 64
    .line 65
    invoke-virtual {p0}, Lkxb;->close()V

    .line 66
    .line 67
    .line 68
    sget-object p0, Lactx;->a:Lactx;

    .line 69
    .line 70
    return-object p0

    .line 71
    :pswitch_1
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 72
    .line 73
    new-instance v0, Lazp;

    .line 74
    .line 75
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;

    .line 76
    .line 77
    iget-object v1, p0, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->b:Lazq;

    .line 78
    .line 79
    invoke-direct {v0, v1}, Lazp;-><init>(Lazq;)V

    .line 80
    .line 81
    .line 82
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v2

    .line 86
    if-eqz v2, :cond_0

    .line 87
    .line 88
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    check-cast v2, Landroid/view/View;

    .line 93
    .line 94
    const/4 v3, 0x0

    .line 95
    invoke-virtual {p0, v2, v3}, Lcom/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsClippableHolderView;->n(Landroid/view/View;Landroid/view/SurfaceView;)V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_0
    invoke-virtual {v1}, Lazq;->clear()V

    .line 100
    .line 101
    .line 102
    sget-object p0, Lactx;->a:Lactx;

    .line 103
    .line 104
    return-object p0

    .line 105
    :pswitch_2
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 110
    .line 111
    .line 112
    move-result-wide v0

    .line 113
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast p0, Lifo;

    .line 116
    .line 117
    iget-wide v2, p0, Lifo;->g:J

    .line 118
    .line 119
    sub-long/2addr v0, v2

    .line 120
    sget-object v2, Lifp;->f:Lomh;

    .line 121
    .line 122
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    check-cast v2, Ljava/lang/Long;

    .line 127
    .line 128
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 129
    .line 130
    .line 131
    move-result-wide v2

    .line 132
    cmp-long v0, v0, v2

    .line 133
    .line 134
    const-wide/16 v1, 0x0

    .line 135
    .line 136
    if-ltz v0, :cond_1

    .line 137
    .line 138
    iget-boolean v0, p0, Lifo;->h:Z

    .line 139
    .line 140
    if-nez v0, :cond_2

    .line 141
    .line 142
    iget-object v0, p0, Lifo;->e:Lwyx;

    .line 143
    .line 144
    if-eqz v0, :cond_2

    .line 145
    .line 146
    iget-object v0, p0, Lifo;->c:Lqzm;

    .line 147
    .line 148
    const-string v3, "pref_key_language_promo_shown_count"

    .line 149
    .line 150
    invoke-virtual {v0, v3, v1, v2}, Lcgm;->c(Ljava/lang/String;J)J

    .line 151
    .line 152
    .line 153
    move-result-wide v4

    .line 154
    const-wide/16 v6, 0x1

    .line 155
    .line 156
    add-long/2addr v4, v6

    .line 157
    invoke-virtual {v0, v3, v4, v5}, Lcgm;->h(Ljava/lang/String;J)V

    .line 158
    .line 159
    .line 160
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 161
    .line 162
    .line 163
    move-result-object v3

    .line 164
    invoke-virtual {v3}, Lj$/time/Instant;->getEpochSecond()J

    .line 165
    .line 166
    .line 167
    move-result-wide v3

    .line 168
    const-string v5, "pref_key_language_promo_last_shown_seconds"

    .line 169
    .line 170
    invoke-virtual {v0, v5, v3, v4}, Lcgm;->h(Ljava/lang/String;J)V

    .line 171
    .line 172
    .line 173
    const/4 v0, 0x1

    .line 174
    iput-boolean v0, p0, Lifo;->h:Z

    .line 175
    .line 176
    goto :goto_1

    .line 177
    :cond_1
    sget-object v0, Lifo;->a:Lxhg;

    .line 178
    .line 179
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object v0

    .line 183
    check-cast v0, Lxhd;

    .line 184
    .line 185
    const/16 v3, 0x147

    .line 186
    .line 187
    const-string v4, "LanguagePromoExtension.java"

    .line 188
    .line 189
    const-string v5, "com/google/android/apps/inputmethod/libs/languagepromo/LanguagePromoExtension"

    .line 190
    .line 191
    const-string v6, "createProactiveSuggestions"

    .line 192
    .line 193
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    check-cast v0, Lxhd;

    .line 198
    .line 199
    const-string v3, "The language promo chips were shown shortly."

    .line 200
    .line 201
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    :cond_2
    :goto_1
    iput-wide v1, p0, Lifo;->g:J

    .line 205
    .line 206
    sget-object p0, Lactx;->a:Lactx;

    .line 207
    .line 208
    return-object p0

    .line 209
    :pswitch_3
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 210
    .line 211
    new-instance v0, Licf;

    .line 212
    .line 213
    check-cast p0, Lice;

    .line 214
    .line 215
    invoke-direct {v0, p0}, Licf;-><init>(Lice;)V

    .line 216
    .line 217
    .line 218
    goto/16 :goto_2

    .line 219
    .line 220
    :pswitch_4
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 221
    .line 222
    new-instance v0, Licc;

    .line 223
    .line 224
    check-cast p0, Licb;

    .line 225
    .line 226
    invoke-direct {v0, p0}, Licc;-><init>(Licb;)V

    .line 227
    .line 228
    .line 229
    goto/16 :goto_2

    .line 230
    .line 231
    :pswitch_5
    sget-object v0, Lhwb;->a:Lxhg;

    .line 232
    .line 233
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    check-cast v0, Lxhd;

    .line 238
    .line 239
    const/16 v1, 0x272

    .line 240
    .line 241
    const-string v2, "JarvisConsentToggleController.java"

    .line 242
    .line 243
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/consent/JarvisConsentToggleController"

    .line 244
    .line 245
    const-string v4, "onRenderingFailed"

    .line 246
    .line 247
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    check-cast v0, Lxhd;

    .line 252
    .line 253
    const-string v1, "Consent toggle rendering failed. Hide the option."

    .line 254
    .line 255
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 259
    .line 260
    check-cast p0, Lhwb;

    .line 261
    .line 262
    iget-object v0, p0, Lhwb;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 263
    .line 264
    if-eqz v0, :cond_3

    .line 265
    .line 266
    const/4 v1, 0x0

    .line 267
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 268
    .line 269
    .line 270
    :cond_3
    const/16 v0, 0x8

    .line 271
    .line 272
    invoke-virtual {p0, v0}, Lhwb;->f(I)V

    .line 273
    .line 274
    .line 275
    sget-object p0, Lactx;->a:Lactx;

    .line 276
    .line 277
    return-object p0

    .line 278
    :pswitch_6
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 279
    .line 280
    check-cast p0, Lvxf;

    .line 281
    .line 282
    invoke-virtual {p0}, Lvxf;->b()V

    .line 283
    .line 284
    .line 285
    sget-object p0, Lactx;->a:Lactx;

    .line 286
    .line 287
    return-object p0

    .line 288
    :pswitch_7
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast p0, Lvxf;

    .line 291
    .line 292
    invoke-virtual {p0}, Lvxf;->b()V

    .line 293
    .line 294
    .line 295
    sget-object p0, Lactx;->a:Lactx;

    .line 296
    .line 297
    return-object p0

    .line 298
    :pswitch_8
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 299
    .line 300
    check-cast p0, Lvxf;

    .line 301
    .line 302
    iget-object v0, p0, Lvxf;->d:Ljava/lang/Object;

    .line 303
    .line 304
    iget-object v1, p0, Lvxf;->c:Ljava/lang/Object;

    .line 305
    .line 306
    iget-object v2, p0, Lvxf;->b:Ljava/lang/Object;

    .line 307
    .line 308
    iget v5, p0, Lvxf;->a:I

    .line 309
    .line 310
    check-cast v2, Landroid/view/View;

    .line 311
    .line 312
    check-cast v1, Landroid/view/View;

    .line 313
    .line 314
    const/4 v4, 0x0

    .line 315
    const/4 v6, 0x0

    .line 316
    const v3, 0x8b53

    .line 317
    .line 318
    .line 319
    invoke-static/range {v0 .. v6}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 320
    .line 321
    .line 322
    sget-object p0, Lactx;->a:Lactx;

    .line 323
    .line 324
    return-object p0

    .line 325
    :pswitch_9
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 326
    .line 327
    check-cast p0, Lgui;

    .line 328
    .line 329
    iget-object p0, p0, Lgui;->a:Landroid/content/Context;

    .line 330
    .line 331
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    invoke-virtual {p0}, Ljava/io/File;->getCanonicalFile()Ljava/io/File;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    invoke-static {p0}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    return-object p0

    .line 344
    :pswitch_a
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 345
    .line 346
    check-cast p0, Lgge;

    .line 347
    .line 348
    invoke-virtual {p0}, Lgge;->x()V

    .line 349
    .line 350
    .line 351
    invoke-virtual {p0}, Lgge;->w()V

    .line 352
    .line 353
    .line 354
    sget-object p0, Lactx;->a:Lactx;

    .line 355
    .line 356
    return-object p0

    .line 357
    :pswitch_b
    sget-object v0, Lfvw;->a:Lj$/time/Duration;

    .line 358
    .line 359
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 360
    .line 361
    return-object p0

    .line 362
    :pswitch_c
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 363
    .line 364
    check-cast p0, Lfvo;

    .line 365
    .line 366
    iget-object p0, p0, Lfvo;->d:Lfwi;

    .line 367
    .line 368
    return-object p0

    .line 369
    :pswitch_d
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p0, Ldms;

    .line 372
    .line 373
    iget-object p0, p0, Ldms;->b:Ldmy;

    .line 374
    .line 375
    invoke-virtual {p0}, Ldmy;->getContext()Landroid/content/Context;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 380
    .line 381
    .line 382
    const-string v0, "<this>"

    .line 383
    .line 384
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    sget-object v0, Lcub;->a:Lcua;

    .line 388
    .line 389
    invoke-virtual {v0}, Lcua;->b()Lcub;

    .line 390
    .line 391
    .line 392
    move-result-object v0

    .line 393
    invoke-interface {v0, p0}, Lcub;->a(Landroid/content/Context;)Lctz;

    .line 394
    .line 395
    .line 396
    move-result-object p0

    .line 397
    invoke-virtual {p0}, Lctz;->a()Landroid/graphics/Rect;

    .line 398
    .line 399
    .line 400
    move-result-object p0

    .line 401
    new-instance v0, Landroid/graphics/RectF;

    .line 402
    .line 403
    invoke-direct {v0, p0}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 404
    .line 405
    .line 406
    :goto_2
    move-object p0, v0

    .line 407
    return-object p0

    .line 408
    :pswitch_e
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 409
    .line 410
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 411
    .line 412
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->getConfiguration()Landroid/content/res/Configuration;

    .line 413
    .line 414
    .line 415
    move-result-object p0

    .line 416
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 417
    .line 418
    .line 419
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 420
    .line 421
    .line 422
    move-result-object p0

    .line 423
    const-string v0, "configuration="

    .line 424
    .line 425
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    goto :goto_3

    .line 430
    :pswitch_f
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 431
    .line 432
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 433
    .line 434
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->getExtras()Landroid/os/Bundle;

    .line 435
    .line 436
    .line 437
    move-result-object p0

    .line 438
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 439
    .line 440
    .line 441
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 442
    .line 443
    .line 444
    move-result-object p0

    .line 445
    const-string v0, "extras="

    .line 446
    .line 447
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 448
    .line 449
    .line 450
    move-result-object p0

    .line 451
    goto :goto_3

    .line 452
    :pswitch_10
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 453
    .line 454
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 455
    .line 456
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->getThemeResourceId()I

    .line 457
    .line 458
    .line 459
    move-result p0

    .line 460
    new-instance v0, Ljava/lang/StringBuilder;

    .line 461
    .line 462
    const-string v1, "themeResourceId="

    .line 463
    .line 464
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 465
    .line 466
    .line 467
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 468
    .line 469
    .line 470
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 471
    .line 472
    .line 473
    move-result-object p0

    .line 474
    goto :goto_3

    .line 475
    :pswitch_11
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 476
    .line 477
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 478
    .line 479
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->shouldBlur()Z

    .line 480
    .line 481
    .line 482
    move-result p0

    .line 483
    new-instance v0, Ljava/lang/StringBuilder;

    .line 484
    .line 485
    const-string v1, "shouldBlur="

    .line 486
    .line 487
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 488
    .line 489
    .line 490
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 491
    .line 492
    .line 493
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    goto :goto_3

    .line 498
    :pswitch_12
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 499
    .line 500
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 501
    .line 502
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->getNestedScrollAxes()I

    .line 503
    .line 504
    .line 505
    move-result p0

    .line 506
    new-instance v0, Ljava/lang/StringBuilder;

    .line 507
    .line 508
    const-string v1, "nestedScrollAxes="

    .line 509
    .line 510
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 511
    .line 512
    .line 513
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 514
    .line 515
    .line 516
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 517
    .line 518
    .line 519
    move-result-object p0

    .line 520
    goto :goto_3

    .line 521
    :pswitch_13
    iget-object p0, p0, Ldlu;->a:Ljava/lang/Object;

    .line 522
    .line 523
    check-cast p0, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;

    .line 524
    .line 525
    invoke-virtual {p0}, Landroid/service/personalcontext/embedded/InsightSurfaceClientUpdate;->isNestedScrollAxisLocked()Z

    .line 526
    .line 527
    .line 528
    move-result p0

    .line 529
    new-instance v0, Ljava/lang/StringBuilder;

    .line 530
    .line 531
    const-string v1, "nestedScrollAxisLocked="

    .line 532
    .line 533
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 534
    .line 535
    .line 536
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 537
    .line 538
    .line 539
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 540
    .line 541
    .line 542
    move-result-object p0

    .line 543
    :goto_3
    return-object p0

    .line 544
    nop

    .line 545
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
