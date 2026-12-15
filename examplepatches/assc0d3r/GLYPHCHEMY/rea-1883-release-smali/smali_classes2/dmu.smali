.class public final synthetic Ldmu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ldmu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ldmu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget v0, p0, Ldmu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "it"

    .line 5
    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Landroid/service/personalcontext/hint/PublishedContextHint;

    .line 10
    .line 11
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p0, Ldse;

    .line 17
    .line 18
    iget-object p0, p0, Ldse;->b:Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Landroid/service/personalcontext/insight/BundleInsight$Builder;->addOriginHint(Landroid/service/personalcontext/hint/PublishedContextHint;)Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const-string p1, "addOriginHint(...)"

    .line 25
    .line 26
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    return-object p0

    .line 30
    :pswitch_0
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Ldse;

    .line 33
    .line 34
    iget-object p0, p0, Ldse;->b:Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 35
    .line 36
    check-cast p1, Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Landroid/service/personalcontext/insight/BundleInsight$Builder;->setInsightTypeName(Ljava/lang/String;)Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    const-string p1, "setInsightTypeName(...)"

    .line 43
    .line 44
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    return-object p0

    .line 48
    :pswitch_1
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast p0, Ldsd;

    .line 51
    .line 52
    iget-object p0, p0, Ldsd;->b:Landroid/service/personalcontext/hint/BundleHint$Builder;

    .line 53
    .line 54
    check-cast p1, Ljava/lang/String;

    .line 55
    .line 56
    invoke-virtual {p0, p1}, Landroid/service/personalcontext/hint/BundleHint$Builder;->setHintTypeName(Ljava/lang/String;)Landroid/service/personalcontext/hint/BundleHint$Builder;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    const-string p1, "setHintTypeName(...)"

    .line 61
    .line 62
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    return-object p0

    .line 66
    :pswitch_2
    check-cast p1, Landroid/service/personalcontext/hint/ContextHint;

    .line 67
    .line 68
    const-string v0, "hint"

    .line 69
    .line 70
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Ljava/lang/String;

    .line 80
    .line 81
    if-nez p0, :cond_0

    .line 82
    .line 83
    invoke-virtual {p1}, Landroid/service/personalcontext/hint/ContextHint;->getHintTypeName()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    const-string v0, "getHintTypeName(...)"

    .line 88
    .line 89
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    goto :goto_0

    .line 93
    :cond_0
    move-object p1, p0

    .line 94
    :goto_0
    const/16 v0, 0x2e

    .line 95
    .line 96
    invoke-static {p1, v0, p1}, Lacyo;->ah(Ljava/lang/String;CLjava/lang/String;)Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    new-instance v0, Ljava/lang/StringBuilder;

    .line 101
    .line 102
    const-string v1, ""

    .line 103
    .line 104
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    if-eqz p0, :cond_1

    .line 111
    .line 112
    const-string v1, "*"

    .line 113
    .line 114
    :cond_1
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    return-object p0

    .line 122
    :pswitch_3
    invoke-static {p1}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 127
    .line 128
    check-cast p0, Ldnk;

    .line 129
    .line 130
    invoke-virtual {p0, p1}, Ldnk;->b(Landroid/service/personalcontext/insight/ContextInsight;)V

    .line 131
    .line 132
    .line 133
    sget-object p0, Lactx;->a:Lactx;

    .line 134
    .line 135
    return-object p0

    .line 136
    :pswitch_4
    invoke-static {p1}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    const-string v0, "insight"

    .line 141
    .line 142
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Ldnk;

    .line 148
    .line 149
    invoke-virtual {p0, p1}, Ldnk;->b(Landroid/service/personalcontext/insight/ContextInsight;)V

    .line 150
    .line 151
    .line 152
    sget-object p0, Lactx;->a:Lactx;

    .line 153
    .line 154
    return-object p0

    .line 155
    :pswitch_5
    check-cast p1, Ldnf;

    .line 156
    .line 157
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 161
    .line 162
    check-cast p0, Ldmy;

    .line 163
    .line 164
    iget-object p1, p0, Ldmy;->n:Ldms;

    .line 165
    .line 166
    invoke-virtual {p1}, Ldms;->b()V

    .line 167
    .line 168
    .line 169
    iget-object p1, p0, Ldmy;->o:Ldmt;

    .line 170
    .line 171
    invoke-virtual {p1}, Ldmt;->c()V

    .line 172
    .line 173
    .line 174
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 175
    .line 176
    invoke-virtual {p0}, Ldmq;->a()V

    .line 177
    .line 178
    .line 179
    sget-object p0, Lactx;->a:Lactx;

    .line 180
    .line 181
    return-object p0

    .line 182
    :pswitch_6
    check-cast p1, Ljava/lang/Integer;

    .line 183
    .line 184
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 185
    .line 186
    .line 187
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 188
    .line 189
    check-cast p0, Ldmy;

    .line 190
    .line 191
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 192
    .line 193
    invoke-virtual {p0}, Ldmq;->a()V

    .line 194
    .line 195
    .line 196
    sget-object p0, Lactx;->a:Lactx;

    .line 197
    .line 198
    return-object p0

    .line 199
    :pswitch_7
    check-cast p1, Ljava/util/Set;

    .line 200
    .line 201
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 202
    .line 203
    .line 204
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast p0, Ldmy;

    .line 207
    .line 208
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 209
    .line 210
    invoke-virtual {p0}, Ldmq;->a()V

    .line 211
    .line 212
    .line 213
    sget-object p0, Lactx;->a:Lactx;

    .line 214
    .line 215
    return-object p0

    .line 216
    :pswitch_8
    check-cast p1, Ldoe;

    .line 217
    .line 218
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast p0, Ldmy;

    .line 224
    .line 225
    iget-object p0, p0, Ldmy;->o:Ldmt;

    .line 226
    .line 227
    invoke-virtual {p0}, Ldmt;->c()V

    .line 228
    .line 229
    .line 230
    sget-object p0, Lactx;->a:Lactx;

    .line 231
    .line 232
    return-object p0

    .line 233
    :pswitch_9
    check-cast p1, Ljava/lang/Float;

    .line 234
    .line 235
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 236
    .line 237
    .line 238
    move-result p1

    .line 239
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 240
    .line 241
    move-object v0, p0

    .line 242
    check-cast v0, Ldmy;

    .line 243
    .line 244
    invoke-virtual {v0}, Ldmy;->p()Z

    .line 245
    .line 246
    .line 247
    move-result v2

    .line 248
    if-eqz v2, :cond_2

    .line 249
    .line 250
    float-to-double v1, p1

    .line 251
    invoke-static {v1, v2}, Ljava/lang/Math;->ceil(D)D

    .line 252
    .line 253
    .line 254
    move-result-wide v1

    .line 255
    double-to-float p1, v1

    .line 256
    float-to-int v1, p1

    .line 257
    :cond_2
    check-cast p0, Landroid/view/View;

    .line 258
    .line 259
    invoke-virtual {p0, v1, v1, v1, v1}, Landroid/view/View;->setPadding(IIII)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v0}, Ldmy;->invalidate()V

    .line 263
    .line 264
    .line 265
    sget-object p0, Lactx;->a:Lactx;

    .line 266
    .line 267
    return-object p0

    .line 268
    :pswitch_a
    check-cast p1, Ljava/lang/Boolean;

    .line 269
    .line 270
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 271
    .line 272
    .line 273
    move-result p1

    .line 274
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 275
    .line 276
    if-eqz p1, :cond_3

    .line 277
    .line 278
    move-object p1, p0

    .line 279
    check-cast p1, Ldmy;

    .line 280
    .line 281
    invoke-virtual {p1}, Ldmy;->a()F

    .line 282
    .line 283
    .line 284
    move-result p1

    .line 285
    float-to-double v0, p1

    .line 286
    invoke-static {v0, v1}, Ljava/lang/Math;->ceil(D)D

    .line 287
    .line 288
    .line 289
    move-result-wide v0

    .line 290
    double-to-float p1, v0

    .line 291
    float-to-int v1, p1

    .line 292
    :cond_3
    move-object p1, p0

    .line 293
    check-cast p1, Landroid/view/View;

    .line 294
    .line 295
    invoke-virtual {p1, v1, v1, v1, v1}, Landroid/view/View;->setPadding(IIII)V

    .line 296
    .line 297
    .line 298
    check-cast p0, Ldmy;

    .line 299
    .line 300
    invoke-virtual {p0}, Ldmy;->invalidate()V

    .line 301
    .line 302
    .line 303
    sget-object p0, Lactx;->a:Lactx;

    .line 304
    .line 305
    return-object p0

    .line 306
    :pswitch_b
    check-cast p1, Ljava/util/Map;

    .line 307
    .line 308
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 312
    .line 313
    check-cast p0, Ldmy;

    .line 314
    .line 315
    iget-object p1, p0, Ldmy;->r:Ldir;

    .line 316
    .line 317
    invoke-virtual {p1}, Ldir;->d()V

    .line 318
    .line 319
    .line 320
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 321
    .line 322
    invoke-virtual {p0}, Ldmq;->a()V

    .line 323
    .line 324
    .line 325
    sget-object p0, Lactx;->a:Lactx;

    .line 326
    .line 327
    return-object p0

    .line 328
    :pswitch_c
    check-cast p1, Ljava/lang/Boolean;

    .line 329
    .line 330
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 331
    .line 332
    .line 333
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 334
    .line 335
    check-cast p0, Ldmy;

    .line 336
    .line 337
    iget-object p0, p0, Ldmy;->o:Ldmt;

    .line 338
    .line 339
    invoke-virtual {p0}, Ldmt;->c()V

    .line 340
    .line 341
    .line 342
    sget-object p0, Lactx;->a:Lactx;

    .line 343
    .line 344
    goto :goto_1

    .line 345
    :pswitch_d
    check-cast p1, Landroid/os/Bundle;

    .line 346
    .line 347
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 348
    .line 349
    .line 350
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 351
    .line 352
    check-cast p0, Ldmy;

    .line 353
    .line 354
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 355
    .line 356
    invoke-virtual {p0}, Ldmq;->a()V

    .line 357
    .line 358
    .line 359
    sget-object p0, Lactx;->a:Lactx;

    .line 360
    .line 361
    goto :goto_1

    .line 362
    :pswitch_e
    check-cast p1, Ljava/lang/Integer;

    .line 363
    .line 364
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 365
    .line 366
    .line 367
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 368
    .line 369
    check-cast p0, Ldmy;

    .line 370
    .line 371
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 372
    .line 373
    invoke-virtual {p0}, Ldmq;->a()V

    .line 374
    .line 375
    .line 376
    sget-object p0, Lactx;->a:Lactx;

    .line 377
    .line 378
    goto :goto_1

    .line 379
    :pswitch_f
    check-cast p1, Ljava/lang/Boolean;

    .line 380
    .line 381
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 382
    .line 383
    .line 384
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 385
    .line 386
    check-cast p0, Ldmy;

    .line 387
    .line 388
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 389
    .line 390
    invoke-virtual {p0}, Ldmq;->a()V

    .line 391
    .line 392
    .line 393
    sget-object p0, Lactx;->a:Lactx;

    .line 394
    .line 395
    goto :goto_1

    .line 396
    :pswitch_10
    check-cast p1, Ljava/lang/Boolean;

    .line 397
    .line 398
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 399
    .line 400
    .line 401
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 402
    .line 403
    check-cast p0, Ldmy;

    .line 404
    .line 405
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 406
    .line 407
    invoke-virtual {p0}, Ldmq;->a()V

    .line 408
    .line 409
    .line 410
    sget-object p0, Lactx;->a:Lactx;

    .line 411
    .line 412
    goto :goto_1

    .line 413
    :pswitch_11
    check-cast p1, Ljava/lang/Integer;

    .line 414
    .line 415
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 416
    .line 417
    .line 418
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast p0, Ldmy;

    .line 421
    .line 422
    iget-object p0, p0, Ldmy;->l:Ldmq;

    .line 423
    .line 424
    invoke-virtual {p0}, Ldmq;->a()V

    .line 425
    .line 426
    .line 427
    sget-object p0, Lactx;->a:Lactx;

    .line 428
    .line 429
    goto :goto_1

    .line 430
    :pswitch_12
    check-cast p1, Ljava/lang/Boolean;

    .line 431
    .line 432
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 433
    .line 434
    .line 435
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 436
    .line 437
    check-cast p0, Ldmt;

    .line 438
    .line 439
    iget-object p0, p0, Ldmt;->b:Ldmy;

    .line 440
    .line 441
    iget-object p0, p0, Ldmy;->r:Ldir;

    .line 442
    .line 443
    invoke-virtual {p0}, Ldir;->d()V

    .line 444
    .line 445
    .line 446
    sget-object p0, Lactx;->a:Lactx;

    .line 447
    .line 448
    goto :goto_1

    .line 449
    :pswitch_13
    check-cast p1, Ldol;

    .line 450
    .line 451
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 452
    .line 453
    .line 454
    iget-object p0, p0, Ldmu;->a:Ljava/lang/Object;

    .line 455
    .line 456
    check-cast p0, Ldmy;

    .line 457
    .line 458
    iget-object p0, p0, Ldmy;->n:Ldms;

    .line 459
    .line 460
    invoke-virtual {p0}, Ldms;->b()V

    .line 461
    .line 462
    .line 463
    sget-object p0, Lactx;->a:Lactx;

    .line 464
    .line 465
    :goto_1
    return-object p0

    .line 466
    nop

    .line 467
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
