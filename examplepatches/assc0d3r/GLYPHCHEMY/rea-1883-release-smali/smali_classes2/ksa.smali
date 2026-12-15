.class public final synthetic Lksa;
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
    iput p2, p0, Lksa;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lksa;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 15

    .line 1
    iget v0, p0, Lksa;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    sget-object v0, Llcd;->a:Ljava/util/Set;

    .line 11
    .line 12
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Llcd;

    .line 15
    .line 16
    invoke-virtual {p0}, Llcd;->n()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_c

    .line 21
    .line 22
    iget v0, p0, Llcd;->o:I

    .line 23
    .line 24
    if-eq v0, v1, :cond_c

    .line 25
    .line 26
    invoke-virtual {p0}, Llcd;->m()V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :pswitch_0
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast p0, Llca;

    .line 33
    .line 34
    iget-object p0, p0, Llca;->a:Llcd;

    .line 35
    .line 36
    const-string v0, "onBindingDied"

    .line 37
    .line 38
    invoke-virtual {p0, v0, v3, v2}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :pswitch_1
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Llca;

    .line 45
    .line 46
    iget-object p0, p0, Llca;->a:Llcd;

    .line 47
    .line 48
    invoke-virtual {p0}, Llcd;->l()V

    .line 49
    .line 50
    .line 51
    new-instance v0, Llcp;

    .line 52
    .line 53
    const-string v1, "Lost connection to other profile"

    .line 54
    .line 55
    invoke-direct {v0, v1}, Llcp;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0, v0}, Llcd;->j(Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0}, Llcd;->m()V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0}, Llcd;->d()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0}, Llcd;->c()V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p0}, Llcd;->b()V

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :pswitch_2
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast p0, Llca;

    .line 77
    .line 78
    iget-object p0, p0, Llca;->a:Llcd;

    .line 79
    .line 80
    const-string v0, "onNullBinding"

    .line 81
    .line 82
    invoke-virtual {p0, v0, v3, v2}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 83
    .line 84
    .line 85
    return-void

    .line 86
    :pswitch_3
    const-string v0, "CrossProfileSender"

    .line 87
    .line 88
    const-string v1, "drainAsyncQueue"

    .line 89
    .line 90
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 91
    .line 92
    .line 93
    :goto_0
    iget-object v0, p0, Lksa;->a:Ljava/lang/Object;

    .line 94
    .line 95
    move-object v1, v0

    .line 96
    check-cast v1, Llcd;

    .line 97
    .line 98
    iget-object v2, v1, Llcd;->m:Ljava/util/concurrent/ConcurrentLinkedDeque;

    .line 99
    .line 100
    invoke-virtual {v2}, Ljava/util/concurrent/ConcurrentLinkedDeque;->pollFirst()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Llcc;

    .line 105
    .line 106
    if-eqz v3, :cond_d

    .line 107
    .line 108
    new-instance v9, Llcg;

    .line 109
    .line 110
    invoke-direct {v9, v1, v3}, Llcg;-><init>(Llcd;Llcc;)V

    .line 111
    .line 112
    .line 113
    :try_start_0
    move-object v4, v0

    .line 114
    check-cast v4, Llcd;

    .line 115
    .line 116
    iget-object v4, v4, Llcd;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 117
    .line 118
    invoke-virtual {v4}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    move-object v5, v4

    .line 123
    check-cast v5, Llck;

    .line 124
    .line 125
    if-nez v5, :cond_0

    .line 126
    .line 127
    const-string p0, "CrossProfileSender"

    .line 128
    .line 129
    const-string v0, "OngoingCrossProfileCall: not bound anymore, adding back to queue"

    .line 130
    .line 131
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 132
    .line 133
    .line 134
    invoke-virtual {v2, v3}, Ljava/util/concurrent/ConcurrentLinkedDeque;->add(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    return-void

    .line 138
    :cond_0
    new-instance v4, Lcom/google/android/enterprise/connectedapps/internal/CrossProfileBundleCallSender;

    .line 139
    .line 140
    iget-wide v6, v3, Llcc;->a:J

    .line 141
    .line 142
    iget v8, v3, Llcc;->b:I

    .line 143
    .line 144
    invoke-direct/range {v4 .. v9}, Lcom/google/android/enterprise/connectedapps/internal/CrossProfileBundleCallSender;-><init>(Llck;JILlch;)V

    .line 145
    .line 146
    .line 147
    iget-object v2, v3, Llcc;->c:Landroid/os/Bundle;

    .line 148
    .line 149
    invoke-virtual {v4, v2}, Lcom/google/android/enterprise/connectedapps/internal/CrossProfileBundleCallSender;->makeBundleCall(Landroid/os/Bundle;)Landroid/os/Bundle;

    .line 150
    .line 151
    .line 152
    move-result-object v2

    .line 153
    const-string v4, "throwable"

    .line 154
    .line 155
    invoke-virtual {v2, v4}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 156
    .line 157
    .line 158
    move-result v4

    .line 159
    if-nez v4, :cond_1

    .line 160
    .line 161
    goto :goto_0

    .line 162
    :cond_1
    invoke-static {v2}, Lkvl;->d(Landroid/os/Bundle;)Ljava/lang/Throwable;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    check-cast p0, Ljava/lang/RuntimeException;

    .line 167
    .line 168
    iget-object v2, v9, Llcg;->a:Llcc;

    .line 169
    .line 170
    check-cast v0, Llcd;

    .line 171
    .line 172
    invoke-virtual {v0, v2}, Llcd;->h(Ljava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    new-instance v0, Llco;

    .line 176
    .line 177
    invoke-direct {v0, p0}, Llco;-><init>(Ljava/lang/Throwable;)V

    .line 178
    .line 179
    .line 180
    throw v0
    :try_end_0
    .catch Llcp; {:try_start_0 .. :try_end_0} :catch_0

    .line 181
    :catch_0
    const-string p0, "CrossProfileSender"

    .line 182
    .line 183
    const-string v0, "OngoingCrossProfileCall: UnavailableProfileException, adding back to queue"

    .line 184
    .line 185
    invoke-static {p0, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 186
    .line 187
    .line 188
    iget-object p0, v1, Llcd;->m:Ljava/util/concurrent/ConcurrentLinkedDeque;

    .line 189
    .line 190
    invoke-virtual {p0, v3}, Ljava/util/concurrent/ConcurrentLinkedDeque;->add(Ljava/lang/Object;)Z

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :pswitch_4
    const-string v0, "CrossProfileSender"

    .line 195
    .line 196
    const-string v5, "Attempting to bind"

    .line 197
    .line 198
    invoke-static {v0, v5}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 199
    .line 200
    .line 201
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 202
    .line 203
    move-object v5, p0

    .line 204
    check-cast v5, Llcd;

    .line 205
    .line 206
    iget-object v0, v5, Llcd;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 207
    .line 208
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    check-cast v0, Ljava/util/concurrent/ScheduledFuture;

    .line 213
    .line 214
    if-eqz v0, :cond_2

    .line 215
    .line 216
    invoke-interface {v0, v4}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 217
    .line 218
    .line 219
    :cond_2
    iget-boolean v0, v5, Llcd;->e:Z

    .line 220
    .line 221
    if-nez v0, :cond_3

    .line 222
    .line 223
    const-string p0, "Required APIs are unavailable. Binding is not possible."

    .line 224
    .line 225
    invoke-virtual {v5, p0, v3, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 226
    .line 227
    .line 228
    return-void

    .line 229
    :cond_3
    invoke-virtual {v5}, Llcd;->o()Z

    .line 230
    .line 231
    .line 232
    move-result v0

    .line 233
    if-eqz v0, :cond_4

    .line 234
    .line 235
    const-string p0, "CrossProfileSender"

    .line 236
    .line 237
    const-string v0, "Already bound"

    .line 238
    .line 239
    invoke-static {p0, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 240
    .line 241
    .line 242
    invoke-virtual {v5}, Llcd;->g()V

    .line 243
    .line 244
    .line 245
    return-void

    .line 246
    :cond_4
    iget-object v0, v5, Llcd;->j:Ljava/util/Set;

    .line 247
    .line 248
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 249
    .line 250
    .line 251
    move-result v0

    .line 252
    if-eqz v0, :cond_5

    .line 253
    .line 254
    const-string p0, "Not trying to bind"

    .line 255
    .line 256
    invoke-virtual {v5, p0, v3, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 257
    .line 258
    .line 259
    return-void

    .line 260
    :cond_5
    iget-object v0, v5, Llcd;->p:Llbu;

    .line 261
    .line 262
    iget-object v6, v5, Llcd;->c:Landroid/content/Context;

    .line 263
    .line 264
    invoke-virtual {v0, v6}, Llbu;->a(Landroid/content/Context;)Z

    .line 265
    .line 266
    .line 267
    move-result v0

    .line 268
    if-nez v0, :cond_6

    .line 269
    .line 270
    const-string p0, "Permission not granted"

    .line 271
    .line 272
    invoke-virtual {v5, p0, v3, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :cond_6
    invoke-virtual {v5}, Llcd;->n()Z

    .line 277
    .line 278
    .line 279
    move-result v0

    .line 280
    if-nez v0, :cond_7

    .line 281
    .line 282
    const-string p0, "No profile available"

    .line 283
    .line 284
    invoke-virtual {v5, p0, v3, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 285
    .line 286
    .line 287
    return-void

    .line 288
    :cond_7
    iget-object v0, v5, Llcd;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 289
    .line 290
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object v7

    .line 294
    if-nez v7, :cond_a

    .line 295
    .line 296
    :try_start_1
    move-object v7, p0

    .line 297
    check-cast v7, Llcd;

    .line 298
    .line 299
    iget-object v7, v7, Llcd;->b:Ljava/util/concurrent/ScheduledExecutorService;

    .line 300
    .line 301
    new-instance v8, Lksa;

    .line 302
    .line 303
    const/16 v9, 0xe

    .line 304
    .line 305
    invoke-direct {v8, p0, v9}, Lksa;-><init>(Ljava/lang/Object;I)V

    .line 306
    .line 307
    .line 308
    sget-object v9, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 309
    .line 310
    const-wide/16 v10, 0x1

    .line 311
    .line 312
    invoke-interface {v7, v8, v10, v11, v9}, Ljava/util/concurrent/ScheduledExecutorService;->schedule(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Ljava/util/concurrent/ScheduledFuture;

    .line 313
    .line 314
    .line 315
    move-result-object v7

    .line 316
    invoke-virtual {v0, v7}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 317
    .line 318
    .line 319
    move-object v0, p0

    .line 320
    check-cast v0, Llcd;

    .line 321
    .line 322
    iget-object v0, v0, Llcd;->d:Landroid/content/ComponentName;

    .line 323
    .line 324
    move-object v7, p0

    .line 325
    check-cast v7, Llcd;

    .line 326
    .line 327
    iget-object v7, v7, Llcd;->n:Landroid/content/ServiceConnection;

    .line 328
    .line 329
    move-object v8, p0

    .line 330
    check-cast v8, Llcd;

    .line 331
    .line 332
    iget-object v8, v8, Llcd;->f:Llcm;

    .line 333
    .line 334
    invoke-static {v6, v8}, Llcd;->a(Landroid/content/Context;Llcm;)Landroid/os/UserHandle;

    .line 335
    .line 336
    .line 337
    move-result-object v8

    .line 338
    if-eqz v8, :cond_8

    .line 339
    .line 340
    new-instance v9, Landroid/content/Intent;

    .line 341
    .line 342
    invoke-direct {v9}, Landroid/content/Intent;-><init>()V

    .line 343
    .line 344
    .line 345
    invoke-virtual {v9, v0}, Landroid/content/Intent;->setComponent(Landroid/content/ComponentName;)Landroid/content/Intent;
    :try_end_1
    .catch Llcn; {:try_start_1 .. :try_end_1} :catch_6
    .catch Llcp; {:try_start_1 .. :try_end_1} :catch_5
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_4

    .line 346
    .line 347
    .line 348
    :try_start_2
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    const-string v10, "bindServiceAsUser"

    .line 353
    .line 354
    const/4 v11, 0x4

    .line 355
    new-array v12, v11, [Ljava/lang/Class;

    .line 356
    .line 357
    const-class v13, Landroid/content/Intent;

    .line 358
    .line 359
    aput-object v13, v12, v4

    .line 360
    .line 361
    const-class v13, Landroid/content/ServiceConnection;

    .line 362
    .line 363
    aput-object v13, v12, v2

    .line 364
    .line 365
    sget-object v13, Ljava/lang/Integer;->TYPE:Ljava/lang/Class;

    .line 366
    .line 367
    aput-object v13, v12, v1

    .line 368
    .line 369
    const-class v13, Landroid/os/UserHandle;

    .line 370
    .line 371
    const/4 v14, 0x3

    .line 372
    aput-object v13, v12, v14

    .line 373
    .line 374
    invoke-virtual {v0, v10, v12}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 375
    .line 376
    .line 377
    move-result-object v0

    .line 378
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 379
    .line 380
    .line 381
    move-result-object v10

    .line 382
    new-array v11, v11, [Ljava/lang/Object;

    .line 383
    .line 384
    aput-object v9, v11, v4

    .line 385
    .line 386
    aput-object v7, v11, v2

    .line 387
    .line 388
    aput-object v10, v11, v1

    .line 389
    .line 390
    aput-object v8, v11, v14

    .line 391
    .line 392
    invoke-virtual {v0, v6, v11}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 393
    .line 394
    .line 395
    move-result-object v0

    .line 396
    check-cast v0, Ljava/lang/Boolean;

    .line 397
    .line 398
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 399
    .line 400
    .line 401
    move-result v0
    :try_end_2
    .catch Ljava/lang/IllegalAccessException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/lang/NoSuchMethodException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Llcn; {:try_start_2 .. :try_end_2} :catch_6
    .catch Llcp; {:try_start_2 .. :try_end_2} :catch_5
    .catch Ljava/lang/IllegalArgumentException; {:try_start_2 .. :try_end_2} :catch_4

    .line 402
    if-nez v0, :cond_9

    .line 403
    .line 404
    :try_start_3
    invoke-virtual {v6, v7}, Landroid/content/Context;->unbindService(Landroid/content/ServiceConnection;)V

    .line 405
    .line 406
    .line 407
    :cond_8
    const-string v0, "No profile available, app not installed in other profile, or service not included in manifest"

    .line 408
    .line 409
    check-cast p0, Llcd;

    .line 410
    .line 411
    invoke-virtual {p0, v0, v3, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 412
    .line 413
    .line 414
    return-void

    .line 415
    :cond_9
    const-string p0, "CrossProfileSender"

    .line 416
    .line 417
    const-string v0, "binder.tryBind returned true, expecting onServiceConnected"

    .line 418
    .line 419
    invoke-static {p0, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 420
    .line 421
    .line 422
    return-void

    .line 423
    :catch_1
    move-exception v0

    .line 424
    goto :goto_1

    .line 425
    :catch_2
    move-exception v0

    .line 426
    goto :goto_1

    .line 427
    :catch_3
    move-exception v0

    .line 428
    :goto_1
    move-object p0, v0

    .line 429
    new-instance v0, Llcn;

    .line 430
    .line 431
    invoke-direct {v0, p0}, Llcn;-><init>(Ljava/lang/Throwable;)V

    .line 432
    .line 433
    .line 434
    throw v0
    :try_end_3
    .catch Llcn; {:try_start_3 .. :try_end_3} :catch_6
    .catch Llcp; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ljava/lang/IllegalArgumentException; {:try_start_3 .. :try_end_3} :catch_4

    .line 435
    :catch_4
    move-exception v0

    .line 436
    move-object p0, v0

    .line 437
    const-string v0, "CrossProfileSender"

    .line 438
    .line 439
    const-string v1, "IllegalArgumentException when trying to bind"

    .line 440
    .line 441
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 442
    .line 443
    .line 444
    const-string v0, "IllegalArgumentException"

    .line 445
    .line 446
    invoke-virtual {v5, v0, p0, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 447
    .line 448
    .line 449
    return-void

    .line 450
    :catch_5
    move-exception v0

    .line 451
    move-object p0, v0

    .line 452
    const-string v0, "CrossProfileSender"

    .line 453
    .line 454
    const-string v1, "Error while trying to bind"

    .line 455
    .line 456
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 457
    .line 458
    .line 459
    invoke-virtual {p0}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    invoke-virtual {v5, v0, p0, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 464
    .line 465
    .line 466
    return-void

    .line 467
    :catch_6
    move-exception v0

    .line 468
    move-object p0, v0

    .line 469
    const-string v0, "CrossProfileSender"

    .line 470
    .line 471
    const-string v1, "MissingApiException when trying to bind"

    .line 472
    .line 473
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 474
    .line 475
    .line 476
    const-string v0, "Missing API"

    .line 477
    .line 478
    invoke-virtual {v5, v0, p0, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 479
    .line 480
    .line 481
    return-void

    .line 482
    :cond_a
    const-string p0, "CrossProfileSender"

    .line 483
    .line 484
    const-string v0, "Already waiting to bind"

    .line 485
    .line 486
    invoke-static {p0, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 487
    .line 488
    .line 489
    return-void

    .line 490
    :pswitch_5
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 491
    .line 492
    check-cast p0, Llcd;

    .line 493
    .line 494
    const-string v0, "Timed out while waiting for onServiceConnected"

    .line 495
    .line 496
    invoke-virtual {p0, v0, v3, v4}, Llcd;->f(Ljava/lang/String;Ljava/lang/Exception;Z)V

    .line 497
    .line 498
    .line 499
    return-void

    .line 500
    :pswitch_6
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 501
    .line 502
    move-object v0, p0

    .line 503
    check-cast v0, Llbi;

    .line 504
    .line 505
    iget-object v1, v0, Llbi;->f:Ljava/lang/Object;

    .line 506
    .line 507
    monitor-enter v1

    .line 508
    :try_start_4
    move-object v0, p0

    .line 509
    check-cast v0, Llbi;

    .line 510
    .line 511
    iget v0, v0, Llbi;->h:I

    .line 512
    .line 513
    add-int/lit8 v0, v0, -0x1

    .line 514
    .line 515
    move-object v2, p0

    .line 516
    check-cast v2, Llbi;

    .line 517
    .line 518
    iput v0, v2, Llbi;->h:I

    .line 519
    .line 520
    check-cast p0, Llbi;

    .line 521
    .line 522
    invoke-virtual {p0}, Llbi;->d()V

    .line 523
    .line 524
    .line 525
    monitor-exit v1

    .line 526
    return-void

    .line 527
    :goto_2
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 528
    throw p0

    .line 529
    :catchall_0
    move-exception v0

    .line 530
    move-object p0, v0

    .line 531
    goto :goto_2

    .line 532
    :pswitch_7
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 533
    .line 534
    check-cast p0, Llbi;

    .line 535
    .line 536
    invoke-virtual {p0}, Llbi;->b()V

    .line 537
    .line 538
    .line 539
    return-void

    .line 540
    :pswitch_8
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 541
    .line 542
    check-cast p0, Llao;

    .line 543
    .line 544
    iget-object v0, p0, Llao;->b:Lycb;

    .line 545
    .line 546
    invoke-interface {v0}, Lycb;->isCancelled()Z

    .line 547
    .line 548
    .line 549
    move-result v0

    .line 550
    if-eqz v0, :cond_d

    .line 551
    .line 552
    iget-object p0, p0, Llao;->a:Lorg/chromium/net/UrlRequest;

    .line 553
    .line 554
    invoke-virtual {p0}, Lorg/chromium/net/UrlRequest;->cancel()V

    .line 555
    .line 556
    .line 557
    return-void

    .line 558
    :pswitch_9
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 559
    .line 560
    check-cast p0, Lkuq;

    .line 561
    .line 562
    iget-boolean v0, p0, Lkuq;->e:Z

    .line 563
    .line 564
    if-eqz v0, :cond_d

    .line 565
    .line 566
    iput-boolean v4, p0, Lkuq;->e:Z

    .line 567
    .line 568
    invoke-virtual {p0}, Lkuq;->n()V

    .line 569
    .line 570
    .line 571
    return-void

    .line 572
    :pswitch_a
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 573
    .line 574
    check-cast p0, Lkuq;

    .line 575
    .line 576
    iget-object v0, p0, Lkuq;->b:Ltli;

    .line 577
    .line 578
    invoke-virtual {v0, v4}, Ltli;->a(Z)Lycb;

    .line 579
    .line 580
    .line 581
    move-result-object v0

    .line 582
    new-instance v1, Lfli;

    .line 583
    .line 584
    const/16 v2, 0xf

    .line 585
    .line 586
    invoke-direct {v1, p0, v2}, Lfli;-><init>(Lkuq;I)V

    .line 587
    .line 588
    .line 589
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 590
    .line 591
    .line 592
    move-result-object p0

    .line 593
    iget-object p0, p0, Lnqa;->b:Lycf;

    .line 594
    .line 595
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 596
    .line 597
    .line 598
    return-void

    .line 599
    :pswitch_b
    sget-object v0, Lkrs;->a:Lkrs;

    .line 600
    .line 601
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 602
    .line 603
    .line 604
    move-result-wide v1

    .line 605
    invoke-virtual {v0, v1, v2}, Lkrs;->e(J)V

    .line 606
    .line 607
    .line 608
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 609
    .line 610
    check-cast p0, Lkun;

    .line 611
    .line 612
    iget-object p0, p0, Lkun;->b:Lsmz;

    .line 613
    .line 614
    invoke-virtual {p0}, Lsmz;->b()V

    .line 615
    .line 616
    .line 617
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 618
    .line 619
    .line 620
    move-result-wide v1

    .line 621
    invoke-virtual {v0, v1, v2}, Lkrs;->d(J)V

    .line 622
    .line 623
    .line 624
    goto :goto_3

    .line 625
    :pswitch_c
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 626
    .line 627
    check-cast p0, Lslz;

    .line 628
    .line 629
    invoke-virtual {p0}, Lslz;->c()V

    .line 630
    .line 631
    .line 632
    goto :goto_3

    .line 633
    :pswitch_d
    sget-object v0, Lkrs;->a:Lkrs;

    .line 634
    .line 635
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 636
    .line 637
    .line 638
    move-result-wide v1

    .line 639
    invoke-virtual {v0, v1, v2}, Lkrs;->e(J)V

    .line 640
    .line 641
    .line 642
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 643
    .line 644
    check-cast p0, Lksy;

    .line 645
    .line 646
    iget-object p0, p0, Lksy;->g:Lsmz;

    .line 647
    .line 648
    invoke-virtual {p0}, Lsmz;->b()V

    .line 649
    .line 650
    .line 651
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 652
    .line 653
    .line 654
    move-result-wide v1

    .line 655
    invoke-virtual {v0, v1, v2}, Lkrs;->d(J)V

    .line 656
    .line 657
    .line 658
    goto :goto_3

    .line 659
    :pswitch_e
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 660
    .line 661
    check-cast p0, Lksf;

    .line 662
    .line 663
    iget-object p0, p0, Lksf;->c:Lsmm;

    .line 664
    .line 665
    if-eqz p0, :cond_d

    .line 666
    .line 667
    invoke-interface {p0}, Lsmm;->s()V

    .line 668
    .line 669
    .line 670
    goto :goto_3

    .line 671
    :pswitch_f
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 672
    .line 673
    check-cast p0, Lksf;

    .line 674
    .line 675
    iget-object v0, p0, Lksf;->c:Lsmm;

    .line 676
    .line 677
    if-eqz v0, :cond_b

    .line 678
    .line 679
    iput-object v3, p0, Lksf;->c:Lsmm;

    .line 680
    .line 681
    :cond_b
    iput-boolean v4, p0, Lksf;->e:Z

    .line 682
    .line 683
    iput-boolean v4, p0, Lksf;->f:Z

    .line 684
    .line 685
    iput-boolean v4, p0, Lksf;->g:Z

    .line 686
    .line 687
    iput-boolean v4, p0, Lksf;->i:Z

    .line 688
    .line 689
    goto :goto_3

    .line 690
    :pswitch_10
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 691
    .line 692
    check-cast p0, Lksf;

    .line 693
    .line 694
    iget-object p0, p0, Lksf;->c:Lsmm;

    .line 695
    .line 696
    if-eqz p0, :cond_d

    .line 697
    .line 698
    invoke-interface {p0}, Lsmm;->r()V

    .line 699
    .line 700
    .line 701
    goto :goto_3

    .line 702
    :pswitch_11
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 703
    .line 704
    check-cast p0, Lksf;

    .line 705
    .line 706
    invoke-virtual {p0, v4}, Lksf;->g(Z)Z

    .line 707
    .line 708
    .line 709
    goto :goto_3

    .line 710
    :pswitch_12
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 711
    .line 712
    check-cast p0, Lksf;

    .line 713
    .line 714
    iget-object p0, p0, Lksf;->c:Lsmm;

    .line 715
    .line 716
    if-eqz p0, :cond_d

    .line 717
    .line 718
    invoke-interface {p0}, Lsmm;->p()V

    .line 719
    .line 720
    .line 721
    goto :goto_3

    .line 722
    :pswitch_13
    iget-object p0, p0, Lksa;->a:Ljava/lang/Object;

    .line 723
    .line 724
    check-cast p0, Lksf;

    .line 725
    .line 726
    iget-object p0, p0, Lksf;->c:Lsmm;

    .line 727
    .line 728
    if-eqz p0, :cond_d

    .line 729
    .line 730
    invoke-interface {p0}, Lsmm;->q()V

    .line 731
    .line 732
    .line 733
    goto :goto_3

    .line 734
    :cond_c
    invoke-virtual {p0}, Llcd;->n()Z

    .line 735
    .line 736
    .line 737
    move-result v0

    .line 738
    if-nez v0, :cond_d

    .line 739
    .line 740
    iget v0, p0, Llcd;->o:I

    .line 741
    .line 742
    if-eq v0, v2, :cond_d

    .line 743
    .line 744
    invoke-virtual {p0}, Llcd;->m()V

    .line 745
    .line 746
    .line 747
    :cond_d
    :goto_3
    return-void

    .line 748
    nop

    .line 749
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
