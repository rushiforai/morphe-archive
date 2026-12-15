.class public final synthetic Lqtf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lnl;


# instance fields
.field public final synthetic a:Landroid/app/Activity;

.field public final synthetic b:Lqtg;


# direct methods
.method public synthetic constructor <init>(Landroid/app/Activity;Lqtg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqtf;->a:Landroid/app/Activity;

    .line 5
    .line 6
    iput-object p2, p0, Lqtf;->b:Lqtg;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)V
    .locals 12

    .line 1
    check-cast p1, Ljava/util/Map;

    .line 2
    .line 3
    const-string v0, "it"

    .line 4
    .line 5
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lqtf;->a:Landroid/app/Activity;

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    const-string v2, "IME_PERMISSION_REQUEST_CODE"

    .line 15
    .line 16
    const/4 v3, 0x0

    .line 17
    invoke-virtual {v1, v2, v3}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    invoke-virtual {v0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    const-string v2, "IME_PERMISSION_REQUEST_CODE"

    .line 26
    .line 27
    invoke-virtual {v0, v2}, Landroid/content/Intent;->removeExtra(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iget-object p0, p0, Lqtf;->b:Lqtg;

    .line 31
    .line 32
    iget-object p0, p0, Lqtg;->a:Landroid/app/Application;

    .line 33
    .line 34
    invoke-static {p0}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    sget-object v0, Lqte;->a:Lxhg;

    .line 39
    .line 40
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lxhd;

    .line 45
    .line 46
    const-string v2, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 47
    .line 48
    const-string v4, "onRequestPermissionsResult"

    .line 49
    .line 50
    const-string v5, "FeaturePermissionsManager.java"

    .line 51
    .line 52
    const/16 v6, 0x1fb

    .line 53
    .line 54
    invoke-interface {v0, v2, v4, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    check-cast v0, Lxhd;

    .line 59
    .line 60
    const-string v2, "Got permission result, requestCode=%s, grantResults=%s"

    .line 61
    .line 62
    invoke-interface {v0, v2, v1, p1}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    invoke-static {}, Lqht;->b()Lqhw;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-interface {p1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    const/4 v6, 0x1

    .line 82
    if-eqz v4, :cond_1

    .line 83
    .line 84
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    check-cast v4, Ljava/util/Map$Entry;

    .line 89
    .line 90
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v7

    .line 94
    check-cast v7, Ljava/lang/String;

    .line 95
    .line 96
    sget-object v8, Lqth;->b:Lqth;

    .line 97
    .line 98
    new-array v9, v6, [Ljava/lang/Object;

    .line 99
    .line 100
    aput-object v7, v9, v3

    .line 101
    .line 102
    invoke-interface {v0, v8, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v4

    .line 109
    check-cast v4, Ljava/lang/Boolean;

    .line 110
    .line 111
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 112
    .line 113
    .line 114
    move-result v4

    .line 115
    if-eqz v4, :cond_0

    .line 116
    .line 117
    sget-object v4, Lqth;->a:Lqth;

    .line 118
    .line 119
    new-array v6, v6, [Ljava/lang/Object;

    .line 120
    .line 121
    aput-object v7, v6, v3

    .line 122
    .line 123
    invoke-interface {v0, v4, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    :cond_0
    goto :goto_0

    .line 127
    :cond_1
    invoke-virtual {p0, v1}, Lqte;->d(I)Lqtd;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    if-eqz v0, :cond_3

    .line 132
    .line 133
    iget-object p0, p0, Lqte;->g:Landroid/app/Activity;

    .line 134
    .line 135
    instance-of v1, p0, Lcom/google/android/libraries/inputmethod/permissions/PermissionsActivity;

    .line 136
    .line 137
    if-eqz v1, :cond_2

    .line 138
    .line 139
    check-cast p0, Lcom/google/android/libraries/inputmethod/permissions/PermissionsActivity;

    .line 140
    .line 141
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/permissions/PermissionsActivity;->b:Lncz;

    .line 142
    .line 143
    goto :goto_1

    .line 144
    :cond_2
    const/4 p0, 0x0

    .line 145
    :goto_1
    invoke-interface {v0, p1, p0}, Lqtd;->a(Ljava/util/Map;Lncz;)V

    .line 146
    .line 147
    .line 148
    return-void

    .line 149
    :cond_3
    iget-object p1, p0, Lqte;->e:Landroid/util/SparseArray;

    .line 150
    .line 151
    monitor-enter p1

    .line 152
    :try_start_0
    invoke-virtual {p1, v1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    check-cast v0, Ljava/util/List;

    .line 157
    .line 158
    if-eqz v0, :cond_4

    .line 159
    .line 160
    invoke-virtual {p1, v1}, Landroid/util/SparseArray;->remove(I)V

    .line 161
    .line 162
    .line 163
    :cond_4
    monitor-exit p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 164
    sget-object p1, Lqte;->a:Lxhg;

    .line 165
    .line 166
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    check-cast v2, Lxhd;

    .line 171
    .line 172
    const-string v4, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 173
    .line 174
    const-string v7, "onRequestPermissionsResult"

    .line 175
    .line 176
    const/16 v8, 0x20d

    .line 177
    .line 178
    invoke-interface {v2, v4, v7, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    check-cast v2, Lxhd;

    .line 183
    .line 184
    const-string v4, "Features = %s"

    .line 185
    .line 186
    invoke-interface {v2, v4, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    if-eqz v0, :cond_c

    .line 190
    .line 191
    new-instance v1, Ljava/util/ArrayList;

    .line 192
    .line 193
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 194
    .line 195
    .line 196
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    if-eqz v2, :cond_8

    .line 205
    .line 206
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v2

    .line 210
    check-cast v2, Ljava/lang/String;

    .line 211
    .line 212
    iget-object v4, p0, Lqte;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 213
    .line 214
    invoke-virtual {v4, v2}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v4

    .line 218
    check-cast v4, Lqsz;

    .line 219
    .line 220
    if-nez v4, :cond_5

    .line 221
    .line 222
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 223
    .line 224
    .line 225
    move-result-object v4

    .line 226
    check-cast v4, Lxhd;

    .line 227
    .line 228
    const-string v7, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 229
    .line 230
    const-string v8, "onRequestPermissionsResult"

    .line 231
    .line 232
    const/16 v9, 0x213

    .line 233
    .line 234
    invoke-interface {v4, v7, v8, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object v4

    .line 238
    check-cast v4, Lxhd;

    .line 239
    .line 240
    const-string v7, "Feature %s not found"

    .line 241
    .line 242
    invoke-interface {v4, v7, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    goto :goto_3

    .line 246
    :cond_5
    iget-object v7, p0, Lqte;->c:Lqzm;

    .line 247
    .line 248
    invoke-virtual {v7, v2, v3, v3}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 249
    .line 250
    .line 251
    move-result v8

    .line 252
    if-eqz v8, :cond_7

    .line 253
    .line 254
    iget-object v8, p0, Lqte;->b:Landroid/content/Context;

    .line 255
    .line 256
    iget-object v9, v4, Lqsz;->b:[Ljava/lang/String;

    .line 257
    .line 258
    invoke-static {v8, v9}, Lqtj;->c(Landroid/content/Context;[Ljava/lang/String;)Z

    .line 259
    .line 260
    .line 261
    move-result v8

    .line 262
    if-nez v8, :cond_6

    .line 263
    .line 264
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object v8

    .line 268
    check-cast v8, Lxhd;

    .line 269
    .line 270
    const-string v9, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 271
    .line 272
    const-string v10, "onRequestPermissionsResult"

    .line 273
    .line 274
    const/16 v11, 0x21c

    .line 275
    .line 276
    invoke-interface {v8, v9, v10, v11, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 277
    .line 278
    .line 279
    move-result-object v8

    .line 280
    check-cast v8, Lxhd;

    .line 281
    .line 282
    const-string v9, "%s : Not Granted"

    .line 283
    .line 284
    invoke-interface {v8, v9, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 285
    .line 286
    .line 287
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object v8

    .line 291
    const-string v9, "denied_feature_"

    .line 292
    .line 293
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object v8

    .line 297
    invoke-virtual {v7, v8, v6}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 298
    .line 299
    .line 300
    invoke-virtual {v7, p0}, Lqzm;->ag(Lqzl;)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v7, v2, v3}, Lcgm;->f(Ljava/lang/String;Z)V

    .line 304
    .line 305
    .line 306
    invoke-virtual {v7, p0}, Lqzm;->Y(Lqzl;)V

    .line 307
    .line 308
    .line 309
    invoke-virtual {v1, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 310
    .line 311
    .line 312
    goto :goto_3

    .line 313
    :cond_6
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 314
    .line 315
    .line 316
    move-result-object v8

    .line 317
    check-cast v8, Lxhd;

    .line 318
    .line 319
    const-string v9, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 320
    .line 321
    const-string v10, "onRequestPermissionsResult"

    .line 322
    .line 323
    const/16 v11, 0x21f

    .line 324
    .line 325
    invoke-interface {v8, v9, v10, v11, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 326
    .line 327
    .line 328
    move-result-object v8

    .line 329
    check-cast v8, Lxhd;

    .line 330
    .line 331
    const-string v9, "%s : Granted"

    .line 332
    .line 333
    invoke-interface {v8, v9, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 334
    .line 335
    .line 336
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v8

    .line 340
    const-string v9, "denied_feature_"

    .line 341
    .line 342
    invoke-virtual {v9, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v8

    .line 346
    invoke-virtual {v7, v8}, Lqzm;->w(Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    invoke-static {v2, v4, v6}, Lqte;->g(Ljava/lang/String;Lqsz;Z)V

    .line 350
    .line 351
    .line 352
    :cond_7
    :goto_3
    goto/16 :goto_2

    .line 353
    .line 354
    :cond_8
    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 355
    .line 356
    .line 357
    move-result v0

    .line 358
    if-nez v0, :cond_d

    .line 359
    .line 360
    iget-object p0, p0, Lqte;->g:Landroid/app/Activity;

    .line 361
    .line 362
    if-nez p0, :cond_a

    .line 363
    .line 364
    invoke-static {}, Laakf;->l()Lpho;

    .line 365
    .line 366
    .line 367
    move-result-object p0

    .line 368
    if-nez p0, :cond_9

    .line 369
    .line 370
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    check-cast p0, Lxhd;

    .line 375
    .line 376
    const-string p1, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 377
    .line 378
    const-string v0, "showToast"

    .line 379
    .line 380
    const/16 v1, 0x259

    .line 381
    .line 382
    const-string v2, "FeaturePermissionsManager.java"

    .line 383
    .line 384
    invoke-interface {p0, p1, v0, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    check-cast p0, Lxhd;

    .line 389
    .line 390
    const-string p1, "No entry to provide context, can\'t show toast!"

    .line 391
    .line 392
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    goto :goto_5

    .line 396
    :cond_9
    invoke-interface {p0}, Lpho;->a()Landroid/content/Context;

    .line 397
    .line 398
    .line 399
    move-result-object p0

    .line 400
    :cond_a
    new-instance p1, Ljava/lang/StringBuilder;

    .line 401
    .line 402
    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    .line 403
    .line 404
    .line 405
    const v0, 0x7f1411ed

    .line 406
    .line 407
    .line 408
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 409
    .line 410
    .line 411
    move-result-object v0

    .line 412
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 413
    .line 414
    .line 415
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 420
    .line 421
    .line 422
    move-result v1

    .line 423
    if-eqz v1, :cond_b

    .line 424
    .line 425
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v1

    .line 429
    check-cast v1, Lqsz;

    .line 430
    .line 431
    const/16 v2, 0xa

    .line 432
    .line 433
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 434
    .line 435
    .line 436
    iget v1, v1, Lqsz;->a:I

    .line 437
    .line 438
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 439
    .line 440
    .line 441
    move-result-object v1

    .line 442
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 443
    .line 444
    .line 445
    goto :goto_4

    .line 446
    :cond_b
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 447
    .line 448
    .line 449
    move-result-object p1

    .line 450
    invoke-static {p0, p1}, Lslt;->c(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 451
    .line 452
    .line 453
    move-result-object p1

    .line 454
    invoke-static {p0, v3, p1, v6}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 455
    .line 456
    .line 457
    goto :goto_5

    .line 458
    :cond_c
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    check-cast p0, Lxhd;

    .line 463
    .line 464
    const-string p1, "com/google/android/libraries/inputmethod/permissions/FeaturePermissionsManager"

    .line 465
    .line 466
    const-string v0, "onRequestPermissionsResult"

    .line 467
    .line 468
    const/16 v2, 0x234

    .line 469
    .line 470
    invoke-interface {p0, p1, v0, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 471
    .line 472
    .line 473
    move-result-object p0

    .line 474
    check-cast p0, Lxhd;

    .line 475
    .line 476
    const-string p1, "Invalid request code: %d"

    .line 477
    .line 478
    invoke-interface {p0, p1, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 479
    .line 480
    .line 481
    :cond_d
    :goto_5
    return-void

    .line 482
    :goto_6
    :try_start_1
    monitor-exit p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 483
    throw p0

    .line 484
    :catchall_0
    move-exception p0

    .line 485
    goto :goto_6
.end method
