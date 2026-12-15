.class public final synthetic Lss;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ldcn;Ljava/util/UUID;Lcvp;Landroid/content/Context;I)V
    .locals 0

    .line 1
    iput p5, p0, Lss;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lss;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lss;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lss;->a:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Lss;->d:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lhpg;Lwyx;Lrco;Lacjv;I)V
    .locals 0

    .line 15
    iput p5, p0, Lss;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lss;->d:Ljava/lang/Object;

    iput-object p2, p0, Lss;->b:Ljava/lang/Object;

    iput-object p3, p0, Lss;->c:Ljava/lang/Object;

    iput-object p4, p0, Lss;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 16
    iput p5, p0, Lss;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lss;->d:Ljava/lang/Object;

    iput-object p2, p0, Lss;->c:Ljava/lang/Object;

    iput-object p3, p0, Lss;->a:Ljava/lang/Object;

    iput-object p4, p0, Lss;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lql;Ljava/lang/Integer;Ltb;Lbfo;I)V
    .locals 0

    .line 17
    iput p5, p0, Lss;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lss;->a:Ljava/lang/Object;

    iput-object p2, p0, Lss;->b:Ljava/lang/Object;

    iput-object p3, p0, Lss;->c:Ljava/lang/Object;

    iput-object p4, p0, Lss;->d:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lss;->$cid:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    if-eqz v1, :cond_c

    .line 10
    .line 11
    const/4 v6, 0x3

    .line 12
    if-eq v1, v5, :cond_a

    .line 13
    .line 14
    if-eq v1, v2, :cond_5

    .line 15
    .line 16
    if-eq v1, v6, :cond_1

    .line 17
    .line 18
    iget-object v2, v0, Lss;->a:Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v3, 0x4

    .line 21
    if-eq v1, v3, :cond_0

    .line 22
    .line 23
    iget-object v1, v0, Lss;->c:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v3, v0, Lss;->b:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v0, v0, Lss;->d:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v0, Lhpg;

    .line 30
    .line 31
    check-cast v3, Lwyx;

    .line 32
    .line 33
    check-cast v1, Lrco;

    .line 34
    .line 35
    check-cast v2, Lacjv;

    .line 36
    .line 37
    invoke-virtual {v0, v3, v4, v1, v2}, Lhpg;->d(Lwyx;ZLrco;Lacjv;)V

    .line 38
    .line 39
    .line 40
    sget-object v3, Lactx;->a:Lactx;

    .line 41
    .line 42
    return-object v3

    .line 43
    :cond_0
    iget-object v1, v0, Lss;->c:Ljava/lang/Object;

    .line 44
    .line 45
    iget-object v3, v0, Lss;->b:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v0, v0, Lss;->d:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast v0, Lhpg;

    .line 50
    .line 51
    check-cast v3, Lwyx;

    .line 52
    .line 53
    check-cast v1, Lrco;

    .line 54
    .line 55
    check-cast v2, Lacjv;

    .line 56
    .line 57
    invoke-virtual {v0, v3, v5, v1, v2}, Lhpg;->d(Lwyx;ZLrco;Lacjv;)V

    .line 58
    .line 59
    .line 60
    sget-object v3, Lactx;->a:Lactx;

    .line 61
    .line 62
    return-object v3

    .line 63
    :cond_1
    iget-object v1, v0, Lss;->c:Ljava/lang/Object;

    .line 64
    .line 65
    move-object v2, v1

    .line 66
    check-cast v2, Lwyx;

    .line 67
    .line 68
    invoke-virtual {v2, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Lfqz;

    .line 73
    .line 74
    iget-object v2, v2, Lfqz;->e:Lj$/time/Instant;

    .line 75
    .line 76
    invoke-virtual {v2}, Lj$/time/Instant;->toEpochMilli()J

    .line 77
    .line 78
    .line 79
    iget-object v2, v0, Lss;->b:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast v2, Lwyx;

    .line 82
    .line 83
    invoke-virtual {v2, v4}, Lwyx;->E(I)Lxfp;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 88
    .line 89
    .line 90
    move-result v3

    .line 91
    if-eqz v3, :cond_2

    .line 92
    .line 93
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    check-cast v3, Landroid/view/View;

    .line 98
    .line 99
    invoke-virtual {v3}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    invoke-virtual {v3}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 104
    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_2
    iget-object v2, v0, Lss;->a:Ljava/lang/Object;

    .line 108
    .line 109
    iget-object v0, v0, Lss;->d:Ljava/lang/Object;

    .line 110
    .line 111
    sget-object v3, Lqgi;->a:Lqgi;

    .line 112
    .line 113
    if-ne v2, v3, :cond_3

    .line 114
    .line 115
    move-object v2, v0

    .line 116
    check-cast v2, Lfqx;

    .line 117
    .line 118
    iget-object v2, v2, Lfqx;->f:Lftr;

    .line 119
    .line 120
    invoke-virtual {v2}, Lftr;->a()V

    .line 121
    .line 122
    .line 123
    :cond_3
    check-cast v0, Lfqx;

    .line 124
    .line 125
    iget-object v2, v0, Lfqx;->k:Lwyx;

    .line 126
    .line 127
    invoke-static {v1, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    if-eqz v1, :cond_4

    .line 132
    .line 133
    iput-boolean v4, v0, Lfqx;->q:Z

    .line 134
    .line 135
    iget-boolean v1, v0, Lfqx;->p:Z

    .line 136
    .line 137
    if-eqz v1, :cond_4

    .line 138
    .line 139
    invoke-virtual {v0, v5}, Lfqx;->e(Z)V

    .line 140
    .line 141
    .line 142
    :cond_4
    sget-object v3, Lactx;->a:Lactx;

    .line 143
    .line 144
    return-object v3

    .line 145
    :cond_5
    iget-object v1, v0, Lss;->b:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast v1, Ljava/util/UUID;

    .line 148
    .line 149
    invoke-virtual {v1}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    iget-object v2, v0, Lss;->c:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast v2, Ldcn;

    .line 156
    .line 157
    iget-object v6, v2, Ldcn;->b:Ldbh;

    .line 158
    .line 159
    invoke-interface {v6, v1}, Ldbh;->c(Ljava/lang/String;)Ldbg;

    .line 160
    .line 161
    .line 162
    move-result-object v6

    .line 163
    iget-object v7, v0, Lss;->a:Ljava/lang/Object;

    .line 164
    .line 165
    const-string v8, "WorkManager: ProcessorForegroundLck"

    .line 166
    .line 167
    if-eqz v6, :cond_9

    .line 168
    .line 169
    iget-object v9, v6, Ldbg;->c:Lcwi;

    .line 170
    .line 171
    invoke-virtual {v9}, Lcwi;->a()Z

    .line 172
    .line 173
    .line 174
    move-result v9

    .line 175
    if-nez v9, :cond_9

    .line 176
    .line 177
    iget-object v2, v2, Ldcn;->a:Ldai;

    .line 178
    .line 179
    move-object v9, v2

    .line 180
    check-cast v9, Lcxc;

    .line 181
    .line 182
    iget-object v10, v9, Lcxc;->l:Ljava/lang/Object;

    .line 183
    .line 184
    monitor-enter v10

    .line 185
    :try_start_0
    invoke-static {}, Lcvy;->b()V

    .line 186
    .line 187
    .line 188
    sget-object v11, Lcxc;->a:Ljava/lang/String;

    .line 189
    .line 190
    const-string v12, "Moving WorkSpec ("

    .line 191
    .line 192
    const-string v13, ") to the foreground"

    .line 193
    .line 194
    invoke-static {v1, v12, v13}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v12

    .line 198
    invoke-static {v11, v12}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 199
    .line 200
    .line 201
    move-object v11, v2

    .line 202
    check-cast v11, Lcxc;

    .line 203
    .line 204
    iget-object v11, v11, Lcxc;->g:Ljava/util/Map;

    .line 205
    .line 206
    invoke-interface {v11, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v11

    .line 210
    check-cast v11, Lcyp;

    .line 211
    .line 212
    if-nez v11, :cond_6

    .line 213
    .line 214
    monitor-exit v10

    .line 215
    goto/16 :goto_3

    .line 216
    .line 217
    :cond_6
    move-object v12, v2

    .line 218
    check-cast v12, Lcxc;

    .line 219
    .line 220
    iget-object v12, v12, Lcxc;->b:Landroid/os/PowerManager$WakeLock;

    .line 221
    .line 222
    if-nez v12, :cond_7

    .line 223
    .line 224
    move-object v12, v2

    .line 225
    check-cast v12, Lcxc;

    .line 226
    .line 227
    iget-object v12, v12, Lcxc;->c:Landroid/content/Context;

    .line 228
    .line 229
    sget v13, Ldcj;->a:I

    .line 230
    .line 231
    const-string v13, "context"

    .line 232
    .line 233
    invoke-static {v12, v13}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v12}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 237
    .line 238
    .line 239
    move-result-object v12

    .line 240
    const-string v13, "power"

    .line 241
    .line 242
    invoke-virtual {v12, v13}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v12

    .line 246
    const-string v13, "null cannot be cast to non-null type android.os.PowerManager"

    .line 247
    .line 248
    invoke-static {v12, v13}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    check-cast v12, Landroid/os/PowerManager;

    .line 252
    .line 253
    invoke-virtual {v12, v5, v8}, Landroid/os/PowerManager;->newWakeLock(ILjava/lang/String;)Landroid/os/PowerManager$WakeLock;

    .line 254
    .line 255
    .line 256
    move-result-object v12

    .line 257
    sget-object v13, Ldck;->a:Ldck;

    .line 258
    .line 259
    monitor-enter v13
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 260
    :try_start_1
    sget-object v14, Ldck;->b:Ljava/util/WeakHashMap;

    .line 261
    .line 262
    invoke-virtual {v14, v12, v8}, Ljava/util/WeakHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v8

    .line 266
    check-cast v8, Ljava/lang/String;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 267
    .line 268
    :try_start_2
    monitor-exit v13

    .line 269
    invoke-static {v12}, Lacyo;->c(Ljava/lang/Object;)V

    .line 270
    .line 271
    .line 272
    move-object v8, v2

    .line 273
    check-cast v8, Lcxc;

    .line 274
    .line 275
    iput-object v12, v8, Lcxc;->b:Landroid/os/PowerManager$WakeLock;

    .line 276
    .line 277
    move-object v8, v2

    .line 278
    check-cast v8, Lcxc;

    .line 279
    .line 280
    iget-object v8, v8, Lcxc;->b:Landroid/os/PowerManager$WakeLock;

    .line 281
    .line 282
    invoke-virtual {v8}, Landroid/os/PowerManager$WakeLock;->acquire()V

    .line 283
    .line 284
    .line 285
    goto :goto_1

    .line 286
    :catchall_0
    move-exception v0

    .line 287
    monitor-exit v13

    .line 288
    throw v0

    .line 289
    :cond_7
    :goto_1
    move-object v8, v2

    .line 290
    check-cast v8, Lcxc;

    .line 291
    .line 292
    iget-object v8, v8, Lcxc;->f:Ljava/util/Map;

    .line 293
    .line 294
    invoke-interface {v8, v1, v11}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-object v1, v2

    .line 298
    check-cast v1, Lcxc;

    .line 299
    .line 300
    iget-object v1, v1, Lcxc;->c:Landroid/content/Context;

    .line 301
    .line 302
    invoke-virtual {v11}, Lcyp;->a()Ldaz;

    .line 303
    .line 304
    .line 305
    move-result-object v8

    .line 306
    sget v12, Ldak;->k:I

    .line 307
    .line 308
    new-instance v12, Landroid/content/Intent;

    .line 309
    .line 310
    const-class v13, Landroidx/work/impl/foreground/SystemForegroundService;

    .line 311
    .line 312
    invoke-direct {v12, v1, v13}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 313
    .line 314
    .line 315
    const-string v1, "ACTION_START_FOREGROUND"

    .line 316
    .line 317
    invoke-virtual {v12, v1}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 318
    .line 319
    .line 320
    const-string v1, "KEY_WORKSPEC_ID"

    .line 321
    .line 322
    iget-object v13, v8, Ldaz;->a:Ljava/lang/String;

    .line 323
    .line 324
    invoke-virtual {v12, v1, v13}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 325
    .line 326
    .line 327
    const-string v1, "KEY_GENERATION"

    .line 328
    .line 329
    iget v8, v8, Ldaz;->b:I

    .line 330
    .line 331
    invoke-virtual {v12, v1, v8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 332
    .line 333
    .line 334
    const-string v1, "KEY_NOTIFICATION_ID"

    .line 335
    .line 336
    move-object v8, v7

    .line 337
    check-cast v8, Lcvp;

    .line 338
    .line 339
    iget v8, v8, Lcvp;->a:I

    .line 340
    .line 341
    invoke-virtual {v12, v1, v8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 342
    .line 343
    .line 344
    const-string v1, "KEY_FOREGROUND_SERVICE_TYPE"

    .line 345
    .line 346
    move-object v8, v7

    .line 347
    check-cast v8, Lcvp;

    .line 348
    .line 349
    iget v8, v8, Lcvp;->b:I

    .line 350
    .line 351
    invoke-virtual {v12, v1, v8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 352
    .line 353
    .line 354
    const-string v1, "KEY_NOTIFICATION"

    .line 355
    .line 356
    move-object v8, v7

    .line 357
    check-cast v8, Lcvp;

    .line 358
    .line 359
    iget-object v8, v8, Lcvp;->c:Landroid/app/Notification;

    .line 360
    .line 361
    invoke-virtual {v12, v1, v8}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 362
    .line 363
    .line 364
    new-instance v1, Ljava/util/ArrayList;

    .line 365
    .line 366
    check-cast v2, Lcxc;

    .line 367
    .line 368
    iget-object v2, v2, Lcxc;->k:Ljava/util/List;

    .line 369
    .line 370
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 371
    .line 372
    .line 373
    invoke-virtual {v11}, Lcyp;->a()Ldaz;

    .line 374
    .line 375
    .line 376
    move-result-object v2

    .line 377
    monitor-exit v10
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 378
    iget-object v8, v9, Lcxc;->c:Landroid/content/Context;

    .line 379
    .line 380
    invoke-static {v8, v12}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;Landroid/content/Intent;)Landroid/content/ComponentName;

    .line 381
    .line 382
    .line 383
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 384
    .line 385
    .line 386
    move-result v8

    .line 387
    :goto_2
    if-ge v4, v8, :cond_8

    .line 388
    .line 389
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v9

    .line 393
    check-cast v9, Lcwr;

    .line 394
    .line 395
    invoke-interface {v9, v2, v5}, Lcwr;->a(Ldaz;Z)V

    .line 396
    .line 397
    .line 398
    add-int/lit8 v4, v4, 0x1

    .line 399
    .line 400
    goto :goto_2

    .line 401
    :cond_8
    :goto_3
    iget-object v0, v0, Lss;->d:Ljava/lang/Object;

    .line 402
    .line 403
    invoke-static {v6}, Lbou;->S(Ldbg;)Ldaz;

    .line 404
    .line 405
    .line 406
    move-result-object v1

    .line 407
    sget v2, Ldak;->k:I

    .line 408
    .line 409
    new-instance v2, Landroid/content/Intent;

    .line 410
    .line 411
    check-cast v0, Landroid/content/Context;

    .line 412
    .line 413
    const-class v4, Landroidx/work/impl/foreground/SystemForegroundService;

    .line 414
    .line 415
    invoke-direct {v2, v0, v4}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 416
    .line 417
    .line 418
    const-string v4, "ACTION_NOTIFY"

    .line 419
    .line 420
    invoke-virtual {v2, v4}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 421
    .line 422
    .line 423
    check-cast v7, Lcvp;

    .line 424
    .line 425
    iget v4, v7, Lcvp;->a:I

    .line 426
    .line 427
    const-string v5, "KEY_NOTIFICATION_ID"

    .line 428
    .line 429
    invoke-virtual {v2, v5, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 430
    .line 431
    .line 432
    iget v4, v7, Lcvp;->b:I

    .line 433
    .line 434
    const-string v5, "KEY_FOREGROUND_SERVICE_TYPE"

    .line 435
    .line 436
    invoke-virtual {v2, v5, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 437
    .line 438
    .line 439
    iget-object v4, v7, Lcvp;->c:Landroid/app/Notification;

    .line 440
    .line 441
    const-string v5, "KEY_NOTIFICATION"

    .line 442
    .line 443
    invoke-virtual {v2, v5, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Landroid/os/Parcelable;)Landroid/content/Intent;

    .line 444
    .line 445
    .line 446
    iget-object v4, v1, Ldaz;->a:Ljava/lang/String;

    .line 447
    .line 448
    const-string v5, "KEY_WORKSPEC_ID"

    .line 449
    .line 450
    invoke-virtual {v2, v5, v4}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 451
    .line 452
    .line 453
    iget v1, v1, Ldaz;->b:I

    .line 454
    .line 455
    const-string v4, "KEY_GENERATION"

    .line 456
    .line 457
    invoke-virtual {v2, v4, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 458
    .line 459
    .line 460
    invoke-virtual {v0, v2}, Landroid/content/Context;->startService(Landroid/content/Intent;)Landroid/content/ComponentName;

    .line 461
    .line 462
    .line 463
    return-object v3

    .line 464
    :goto_4
    :try_start_3
    monitor-exit v10
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 465
    throw v0

    .line 466
    :catchall_1
    move-exception v0

    .line 467
    goto :goto_4

    .line 468
    :cond_9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 469
    .line 470
    const-string v1, "Calls to setForegroundAsync() must complete before a ListenableWorker signals completion of work by returning an instance of Result."

    .line 471
    .line 472
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 473
    .line 474
    .line 475
    throw v0

    .line 476
    :cond_a
    iget-object v1, v0, Lss;->b:Ljava/lang/Object;

    .line 477
    .line 478
    iget-object v2, v0, Lss;->a:Ljava/lang/Object;

    .line 479
    .line 480
    iget-object v7, v0, Lss;->c:Ljava/lang/Object;

    .line 481
    .line 482
    iget-object v0, v0, Lss;->d:Ljava/lang/Object;

    .line 483
    .line 484
    const-string v8, "Create CameraPipe"

    .line 485
    .line 486
    :try_start_4
    invoke-static {v8}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 487
    .line 488
    .line 489
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 490
    .line 491
    .line 492
    move-result-wide v8

    .line 493
    new-instance v10, Lzn;

    .line 494
    .line 495
    new-instance v12, Lzp;

    .line 496
    .line 497
    invoke-direct {v12, v7}, Lzp;-><init>(Ljava/util/concurrent/Executor;)V

    .line 498
    .line 499
    .line 500
    new-instance v14, Lzm;

    .line 501
    .line 502
    move-object v7, v2

    .line 503
    check-cast v7, Lagb;

    .line 504
    .line 505
    iget-object v7, v7, Lagb;->b:Ljava/lang/Object;

    .line 506
    .line 507
    check-cast v2, Lagb;

    .line 508
    .line 509
    iget-object v2, v2, Lagb;->a:Ljava/lang/Object;

    .line 510
    .line 511
    check-cast v2, Lte;

    .line 512
    .line 513
    check-cast v7, Landroid/hardware/camera2/CameraDevice$StateCallback;

    .line 514
    .line 515
    check-cast v1, Ladba;

    .line 516
    .line 517
    invoke-direct {v14, v7, v2, v1}, Lzm;-><init>(Landroid/hardware/camera2/CameraDevice$StateCallback;Lte;Ladba;)V

    .line 518
    .line 519
    .line 520
    new-instance v15, Lzo;

    .line 521
    .line 522
    invoke-direct {v15, v3}, Lzo;-><init>([B)V

    .line 523
    .line 524
    .line 525
    new-instance v13, Lya;

    .line 526
    .line 527
    sget-object v1, Lacup;->a:Lacup;

    .line 528
    .line 529
    invoke-direct {v13, v1}, Lya;-><init>(Ljava/lang/Object;)V

    .line 530
    .line 531
    .line 532
    new-instance v16, Lya;

    .line 533
    .line 534
    invoke-direct/range {v16 .. v16}, Lya;-><init>()V

    .line 535
    .line 536
    .line 537
    move-object v11, v0

    .line 538
    check-cast v11, Landroid/content/Context;

    .line 539
    .line 540
    invoke-direct/range {v10 .. v16}, Lzn;-><init>(Landroid/content/Context;Lzp;Lya;Lzm;Lzo;Lya;)V

    .line 541
    .line 542
    .line 543
    sget-object v0, Lzr;->a:Ladbe;

    .line 544
    .line 545
    const-string v0, "CameraPipe"
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 546
    .line 547
    :try_start_5
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 548
    .line 549
    .line 550
    new-instance v0, Lsl;

    .line 551
    .line 552
    invoke-direct {v0, v10}, Lsl;-><init>(Ljava/lang/Object;)V

    .line 553
    .line 554
    .line 555
    new-instance v1, Laekn;

    .line 556
    .line 557
    iget-object v2, v10, Lzn;->b:Lzp;

    .line 558
    .line 559
    invoke-direct {v1, v2}, Laekn;-><init>(Lzp;)V

    .line 560
    .line 561
    .line 562
    new-instance v2, Lagg;

    .line 563
    .line 564
    invoke-direct {v2, v0, v1}, Lagg;-><init>(Lsl;Laekn;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 565
    .line 566
    .line 567
    :try_start_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 568
    .line 569
    .line 570
    new-instance v0, Lzq;

    .line 571
    .line 572
    invoke-direct {v0, v2}, Lzq;-><init>(Lagg;)V

    .line 573
    .line 574
    .line 575
    const-string v1, "CXCP"

    .line 576
    .line 577
    invoke-static {v1, v6}, Lamq;->f(Ljava/lang/String;I)Z

    .line 578
    .line 579
    .line 580
    move-result v1

    .line 581
    if-eqz v1, :cond_b

    .line 582
    .line 583
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 584
    .line 585
    .line 586
    move-result-wide v1

    .line 587
    sget v7, Ladba;->b:I

    .line 588
    .line 589
    sub-long/2addr v1, v8

    .line 590
    sget-object v7, Ladbc;->a:Ladbc;

    .line 591
    .line 592
    invoke-static {v1, v2, v7}, Lacyo;->N(JLadbc;)J

    .line 593
    .line 594
    .line 595
    move-result-wide v1

    .line 596
    const-string v7, "%."

    .line 597
    .line 598
    const-string v8, "f ms"

    .line 599
    .line 600
    invoke-static {v6, v7, v8}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 601
    .line 602
    .line 603
    move-result-object v6

    .line 604
    sget-object v7, Ladbc;->c:Ladbc;

    .line 605
    .line 606
    invoke-static {v1, v2, v7}, Ladba;->a(JLadbc;)D

    .line 607
    .line 608
    .line 609
    move-result-wide v1

    .line 610
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 611
    .line 612
    .line 613
    move-result-object v1

    .line 614
    new-array v2, v5, [Ljava/lang/Object;

    .line 615
    .line 616
    aput-object v1, v2, v4

    .line 617
    .line 618
    invoke-static {v2, v5}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 619
    .line 620
    .line 621
    move-result-object v1

    .line 622
    invoke-static {v3, v6, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 623
    .line 624
    .line 625
    move-result-object v1

    .line 626
    const-string v2, "format(...)"

    .line 627
    .line 628
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 629
    .line 630
    .line 631
    :cond_b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 632
    .line 633
    .line 634
    move-object v3, v0

    .line 635
    goto :goto_6

    .line 636
    :catchall_2
    move-exception v0

    .line 637
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 638
    .line 639
    .line 640
    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 641
    :catchall_3
    move-exception v0

    .line 642
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 643
    .line 644
    .line 645
    throw v0

    .line 646
    :cond_c
    iget-object v1, v0, Lss;->a:Ljava/lang/Object;

    .line 647
    .line 648
    check-cast v1, Lql;

    .line 649
    .line 650
    invoke-virtual {v1}, Lql;->c()Lasu;

    .line 651
    .line 652
    .line 653
    move-result-object v8

    .line 654
    if-eqz v8, :cond_d

    .line 655
    .line 656
    new-instance v3, Lsy;

    .line 657
    .line 658
    invoke-virtual {v8}, Lasu;->d()Laqz;

    .line 659
    .line 660
    .line 661
    move-result-object v6

    .line 662
    const-string v7, "getImplementationOptions(...)"

    .line 663
    .line 664
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 665
    .line 666
    .line 667
    invoke-direct {v3, v6}, Lsy;-><init>(Laqz;)V

    .line 668
    .line 669
    .line 670
    iget v6, v8, Lasu;->h:I

    .line 671
    .line 672
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 673
    .line 674
    .line 675
    move-result-object v6

    .line 676
    invoke-virtual {v3, v6}, Lsy;->c(Ljava/lang/Integer;)Ljava/lang/Integer;

    .line 677
    .line 678
    .line 679
    move-result-object v3

    .line 680
    if-nez v3, :cond_d

    .line 681
    .line 682
    iget v3, v8, Lasu;->h:I

    .line 683
    .line 684
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 685
    .line 686
    .line 687
    move-result-object v3

    .line 688
    :cond_d
    iget-object v6, v0, Lss;->b:Ljava/lang/Object;

    .line 689
    .line 690
    if-nez v6, :cond_11

    .line 691
    .line 692
    if-eqz v8, :cond_f

    .line 693
    .line 694
    if-eqz v3, :cond_10

    .line 695
    .line 696
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 697
    .line 698
    .line 699
    move-result v2

    .line 700
    if-ne v2, v5, :cond_e

    .line 701
    .line 702
    move v7, v5

    .line 703
    goto :goto_5

    .line 704
    :cond_e
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 705
    .line 706
    .line 707
    move-result v2

    .line 708
    if-nez v2, :cond_10

    .line 709
    .line 710
    :cond_f
    move v7, v4

    .line 711
    goto :goto_5

    .line 712
    :cond_10
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 713
    .line 714
    .line 715
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 716
    .line 717
    .line 718
    move-result v2

    .line 719
    if-eqz v2, :cond_12

    .line 720
    .line 721
    if-eq v2, v5, :cond_13

    .line 722
    .line 723
    :cond_11
    move v7, v2

    .line 724
    :goto_5
    iget-object v2, v0, Lss;->d:Ljava/lang/Object;

    .line 725
    .line 726
    iget-object v0, v0, Lss;->c:Ljava/lang/Object;

    .line 727
    .line 728
    iget-object v1, v1, Lql;->e:Lacth;

    .line 729
    .line 730
    invoke-interface {v1}, Lacth;->a()Ljava/lang/Object;

    .line 731
    .line 732
    .line 733
    move-result-object v1

    .line 734
    move-object v12, v1

    .line 735
    check-cast v12, Ljava/util/Map;

    .line 736
    .line 737
    check-cast v0, Ltb;

    .line 738
    .line 739
    move-object v10, v2

    .line 740
    check-cast v10, Lbfo;

    .line 741
    .line 742
    move-object v11, v6

    .line 743
    check-cast v11, Ljava/lang/Integer;

    .line 744
    .line 745
    const/4 v9, 0x0

    .line 746
    move-object v6, v0

    .line 747
    invoke-virtual/range {v6 .. v12}, Ltb;->b(ILasu;ZLbfo;Ljava/lang/Integer;Ljava/util/Map;)Lvm;

    .line 748
    .line 749
    .line 750
    move-result-object v3

    .line 751
    :goto_6
    return-object v3

    .line 752
    :cond_12
    move v5, v2

    .line 753
    :cond_13
    const-string v0, "CXCP"

    .line 754
    .line 755
    const-string v1, "Custom operating mode "

    .line 756
    .line 757
    const-string v2, " conflicts with standard modes"

    .line 758
    .line 759
    invoke-static {v5, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 760
    .line 761
    .line 762
    move-result-object v1

    .line 763
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 764
    .line 765
    .line 766
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 767
    .line 768
    const-string v1, "kotlin.Unit"

    .line 769
    .line 770
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 771
    .line 772
    .line 773
    throw v0
.end method
