.class public final Lblx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbmr;Ljava/lang/Object;I)V
    .locals 0

    .line 18
    iput p3, p0, Lblx;->$cid:I

    iput-object p1, p0, Lblx;->b:Ljava/lang/Object;

    iput-object p2, p0, Lblx;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lbon;Landroid/graphics/Typeface;I)V
    .locals 0

    .line 14
    iput p3, p0, Lblx;->$cid:I

    iput-object p1, p0, Lblx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lblx;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ldzt;Ljava/lang/Runnable;I)V
    .locals 0

    .line 1
    iput p3, p0, Lblx;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lblx;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Lblx;->b:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p3, p0, Lblx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lblx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lblx;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 16
    iput p3, p0, Lblx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lblx;->b:Ljava/lang/Object;

    iput-object p2, p0, Lblx;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 17
    iput p3, p0, Lblx;->$cid:I

    iput-object p2, p0, Lblx;->a:Ljava/lang/Object;

    iput-object p1, p0, Lblx;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 12

    .line 1
    iget v0, p0, Lblx;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    move-object v7, p0

    .line 9
    iget-object p0, v7, Lblx;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Leps;

    .line 12
    .line 13
    iget-object p0, p0, Leps;->c:Lepi;

    .line 14
    .line 15
    iget-object v0, v7, Lblx;->b:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {v0, p0}, Lepj;->a(Lepi;)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_0
    iget-object v0, p0, Lblx;->b:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast v0, Ldzt;

    .line 24
    .line 25
    iget-boolean v0, v0, Ldzt;->a:Z

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    new-instance v0, Landroid/os/StrictMode$ThreadPolicy$Builder;

    .line 30
    .line 31
    invoke-direct {v0}, Landroid/os/StrictMode$ThreadPolicy$Builder;-><init>()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0}, Landroid/os/StrictMode$ThreadPolicy$Builder;->detectNetwork()Landroid/os/StrictMode$ThreadPolicy$Builder;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-virtual {v0}, Landroid/os/StrictMode$ThreadPolicy$Builder;->penaltyDeath()Landroid/os/StrictMode$ThreadPolicy$Builder;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-virtual {v0}, Landroid/os/StrictMode$ThreadPolicy$Builder;->build()Landroid/os/StrictMode$ThreadPolicy;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    :try_start_0
    iget-object p0, p0, Lblx;->a:Ljava/lang/Object;

    .line 50
    .line 51
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :catchall_0
    move-exception v0

    .line 56
    move-object p0, v0

    .line 57
    const-string v0, "GlideExecutor"

    .line 58
    .line 59
    const/4 v1, 0x6

    .line 60
    invoke-static {v0, v1}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_b

    .line 65
    .line 66
    const-string v0, "GlideExecutor"

    .line 67
    .line 68
    const-string v1, "Request threw uncaught throwable"

    .line 69
    .line 70
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :pswitch_1
    iget-object v0, p0, Lblx;->a:Ljava/lang/Object;

    .line 75
    .line 76
    :try_start_1
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_1
    .catch Ldmh; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0

    .line 77
    .line 78
    .line 79
    return-void

    .line 80
    :catch_0
    move-exception v0

    .line 81
    iget-object p0, p0, Lblx;->b:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast p0, Ldmm;

    .line 84
    .line 85
    iget-object v1, p0, Ldmm;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 86
    .line 87
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 88
    .line 89
    .line 90
    move-result v1

    .line 91
    if-eqz v1, :cond_1

    .line 92
    .line 93
    const-string p0, "PlatformExceptionGuard"

    .line 94
    .line 95
    const-string v1, "Client-lib dropping platform callback exception after close [AceEmbeddedLifecycle]"

    .line 96
    .line 97
    invoke-static {p0, v1, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :cond_1
    iget-object p0, p0, Ldmm;->a:Ljava/util/UUID;

    .line 102
    .line 103
    const-string v1, "<unused var>"

    .line 104
    .line 105
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw v0

    .line 109
    :catch_1
    move-exception v0

    .line 110
    move-object p0, v0

    .line 111
    iget-object p0, p0, Ldmh;->a:Ljava/lang/Throwable;

    .line 112
    .line 113
    throw p0

    .line 114
    :pswitch_2
    iget-object v0, p0, Lblx;->a:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast v0, Ljava/util/UUID;

    .line 117
    .line 118
    invoke-virtual {v0}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    const-string v1, "toString(...)"

    .line 123
    .line 124
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    iget-object p0, p0, Lblx;->b:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast p0, Lcyd;

    .line 130
    .line 131
    invoke-static {p0, v0}, Ldtk;->hr(Lcyd;Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    return-void

    .line 135
    :pswitch_3
    iget-object v0, p0, Lblx;->b:Ljava/lang/Object;

    .line 136
    .line 137
    check-cast v0, Ldak;

    .line 138
    .line 139
    iget-object v0, v0, Ldak;->b:Lcyd;

    .line 140
    .line 141
    iget-object v0, v0, Lcyd;->f:Lcxc;

    .line 142
    .line 143
    iget-object v1, v0, Lcxc;->l:Ljava/lang/Object;

    .line 144
    .line 145
    iget-object v3, p0, Lblx;->a:Ljava/lang/Object;

    .line 146
    .line 147
    monitor-enter v1

    .line 148
    :try_start_2
    check-cast v3, Ljava/lang/String;

    .line 149
    .line 150
    invoke-virtual {v0, v3}, Lcxc;->b(Ljava/lang/String;)Lcyp;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    if-eqz v0, :cond_2

    .line 155
    .line 156
    iget-object v2, v0, Lcyp;->a:Ldbg;

    .line 157
    .line 158
    monitor-exit v1

    .line 159
    goto :goto_0

    .line 160
    :cond_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 161
    :goto_0
    if-eqz v2, :cond_b

    .line 162
    .line 163
    invoke-virtual {v2}, Ldbg;->c()Z

    .line 164
    .line 165
    .line 166
    move-result v0

    .line 167
    if-eqz v0, :cond_b

    .line 168
    .line 169
    iget-object p0, p0, Lblx;->b:Ljava/lang/Object;

    .line 170
    .line 171
    move-object v0, p0

    .line 172
    check-cast v0, Ldak;

    .line 173
    .line 174
    iget-object v1, v0, Ldak;->c:Ljava/lang/Object;

    .line 175
    .line 176
    monitor-enter v1

    .line 177
    :try_start_3
    move-object v0, p0

    .line 178
    check-cast v0, Ldak;

    .line 179
    .line 180
    iget-object v0, v0, Ldak;->f:Ljava/util/Map;

    .line 181
    .line 182
    invoke-static {v2}, Lbou;->S(Ldbg;)Ldaz;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    invoke-interface {v0, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-object v0, p0

    .line 190
    check-cast v0, Ldak;

    .line 191
    .line 192
    iget-object v0, v0, Ldak;->j:Llut;

    .line 193
    .line 194
    move-object v3, p0

    .line 195
    check-cast v3, Ldak;

    .line 196
    .line 197
    iget-object v3, v3, Ldak;->i:Lvet;

    .line 198
    .line 199
    iget-object v3, v3, Lvet;->e:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast v3, Ladcf;

    .line 202
    .line 203
    invoke-static {v0, v2, v3, p0}, Lczj;->a(Llut;Ldbg;Ladcf;Lcze;)Ladds;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    check-cast p0, Ldak;

    .line 208
    .line 209
    iget-object p0, p0, Ldak;->g:Ljava/util/Map;

    .line 210
    .line 211
    invoke-static {v2}, Lbou;->S(Ldbg;)Ldaz;

    .line 212
    .line 213
    .line 214
    move-result-object v2

    .line 215
    invoke-interface {p0, v2, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    monitor-exit v1

    .line 219
    return-void

    .line 220
    :goto_1
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 221
    throw p0

    .line 222
    :catchall_1
    move-exception v0

    .line 223
    move-object p0, v0

    .line 224
    goto :goto_1

    .line 225
    :goto_2
    :try_start_4
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 226
    throw p0

    .line 227
    :catchall_2
    move-exception v0

    .line 228
    move-object p0, v0

    .line 229
    goto :goto_2

    .line 230
    :pswitch_4
    iget-object v0, p0, Lblx;->a:Ljava/lang/Object;

    .line 231
    .line 232
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 237
    .line 238
    .line 239
    move-result v1

    .line 240
    if-eqz v1, :cond_b

    .line 241
    .line 242
    iget-object v1, p0, Lblx;->b:Ljava/lang/Object;

    .line 243
    .line 244
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v2

    .line 248
    check-cast v2, Lihy;

    .line 249
    .line 250
    check-cast v1, Ldab;

    .line 251
    .line 252
    iget-object v1, v1, Ldab;->d:Ljava/lang/Object;

    .line 253
    .line 254
    invoke-virtual {v2, v1}, Lihy;->b(Ljava/lang/Object;)V

    .line 255
    .line 256
    .line 257
    goto :goto_3

    .line 258
    :pswitch_5
    iget-object v0, p0, Lblx;->b:Ljava/lang/Object;

    .line 259
    .line 260
    move-object v3, v0

    .line 261
    check-cast v3, Lcyx;

    .line 262
    .line 263
    iget-object v4, v3, Lcyx;->g:Ljava/util/Map;

    .line 264
    .line 265
    iget-object v5, p0, Lblx;->a:Ljava/lang/Object;

    .line 266
    .line 267
    invoke-interface {v4, v5}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 268
    .line 269
    .line 270
    move-result v6

    .line 271
    if-eqz v6, :cond_b

    .line 272
    .line 273
    move-object v6, v5

    .line 274
    check-cast v6, Ldaz;

    .line 275
    .line 276
    iget-object v6, v6, Ldaz;->a:Ljava/lang/String;

    .line 277
    .line 278
    invoke-static {}, Lcvy;->b()V

    .line 279
    .line 280
    .line 281
    iget-object v3, v3, Lcyx;->e:Landroidx/work/impl/WorkDatabase;

    .line 282
    .line 283
    invoke-virtual {v3}, Landroidx/work/impl/WorkDatabase;->E()Ldbh;

    .line 284
    .line 285
    .line 286
    move-result-object v7

    .line 287
    invoke-interface {v7, v6}, Ldbh;->c(Ljava/lang/String;)Ldbg;

    .line 288
    .line 289
    .line 290
    move-result-object v7

    .line 291
    if-eqz v7, :cond_4

    .line 292
    .line 293
    iget-object v8, v7, Ldbg;->c:Lcwi;

    .line 294
    .line 295
    sget-object v9, Lcwi;->b:Lcwi;

    .line 296
    .line 297
    if-ne v8, v9, :cond_4

    .line 298
    .line 299
    invoke-static {v7}, Lbou;->S(Ldbg;)Ldaz;

    .line 300
    .line 301
    .line 302
    move-result-object v8

    .line 303
    invoke-virtual {v3}, Landroidx/work/impl/WorkDatabase;->B()Ldaw;

    .line 304
    .line 305
    .line 306
    move-result-object v3

    .line 307
    invoke-interface {v3, v8}, Ldaw;->a(Ldaz;)Ldav;

    .line 308
    .line 309
    .line 310
    move-result-object v3

    .line 311
    if-eqz v3, :cond_4

    .line 312
    .line 313
    iget v3, v3, Ldav;->c:I

    .line 314
    .line 315
    :try_start_5
    move-object v4, v0

    .line 316
    check-cast v4, Lcyx;

    .line 317
    .line 318
    iget-object v4, v4, Lcyx;->d:Lcyw;

    .line 319
    .line 320
    sget-wide v8, Lcyx;->c:J

    .line 321
    .line 322
    invoke-virtual {v4, v7, v3, v8, v9}, Lcyw;->a(Ldbg;IJ)Landroid/app/job/JobInfo;

    .line 323
    .line 324
    .line 325
    move-result-object v4

    .line 326
    check-cast v0, Lcyx;

    .line 327
    .line 328
    invoke-virtual {v0, v7, v3, v4}, Lcyx;->i(Ldbg;ILandroid/app/job/JobInfo;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 329
    .line 330
    .line 331
    goto :goto_4

    .line 332
    :catchall_3
    move-exception v0

    .line 333
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v3

    .line 337
    invoke-static {}, Lcvy;->b()V

    .line 338
    .line 339
    .line 340
    const-string v4, "Unable to delay work "

    .line 341
    .line 342
    sget-object v5, Lcyx;->a:Ljava/lang/String;

    .line 343
    .line 344
    invoke-virtual {v4, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v3

    .line 348
    invoke-static {v5, v3, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 349
    .line 350
    .line 351
    :goto_4
    iget-object v0, p0, Lblx;->b:Ljava/lang/Object;

    .line 352
    .line 353
    check-cast v0, Lcyx;

    .line 354
    .line 355
    iget-object v0, v0, Lcyx;->f:Lcwg;

    .line 356
    .line 357
    move-object v3, v0

    .line 358
    check-cast v3, Ldbx;

    .line 359
    .line 360
    iget-object v3, v3, Ldbx;->d:Ljava/lang/Object;

    .line 361
    .line 362
    sget-wide v5, Lcyx;->b:J

    .line 363
    .line 364
    monitor-enter v3

    .line 365
    :try_start_6
    move-object v4, v0

    .line 366
    check-cast v4, Ldbx;

    .line 367
    .line 368
    iget-object v10, v4, Ldbx;->c:Ljava/util/Map;

    .line 369
    .line 370
    invoke-interface {v10, p0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 371
    .line 372
    .line 373
    move-result-object v4

    .line 374
    check-cast v4, Ladds;

    .line 375
    .line 376
    if-eqz v4, :cond_3

    .line 377
    .line 378
    invoke-interface {v4, v2}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 379
    .line 380
    .line 381
    :cond_3
    move-object v2, v0

    .line 382
    check-cast v2, Ldbx;

    .line 383
    .line 384
    iget-object v2, v2, Ldbx;->a:Ladci;

    .line 385
    .line 386
    move-object v4, v0

    .line 387
    check-cast v4, Ldbx;

    .line 388
    .line 389
    iget-object v11, v4, Ldbx;->b:Ladcf;

    .line 390
    .line 391
    new-instance v4, Ldbw;

    .line 392
    .line 393
    move-object v8, v0

    .line 394
    check-cast v8, Ldbx;

    .line 395
    .line 396
    const/4 v9, 0x0

    .line 397
    move-object v7, p0

    .line 398
    invoke-direct/range {v4 .. v9}, Ldbw;-><init>(JLjava/lang/Runnable;Ldbx;Lacvx;)V

    .line 399
    .line 400
    .line 401
    const/4 p0, 0x2

    .line 402
    invoke-static {v2, v11, v1, v4, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    invoke-interface {v10, v7, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 407
    .line 408
    .line 409
    monitor-exit v3

    .line 410
    return-void

    .line 411
    :catchall_4
    move-exception v0

    .line 412
    move-object p0, v0

    .line 413
    monitor-exit v3

    .line 414
    throw p0

    .line 415
    :cond_4
    invoke-interface {v4, v5}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    return-void

    .line 419
    :pswitch_6
    move-object v7, p0

    .line 420
    sget-object p0, Lcxc;->a:Ljava/lang/String;

    .line 421
    .line 422
    iget-object p0, v7, Lblx;->a:Ljava/lang/Object;

    .line 423
    .line 424
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 425
    .line 426
    .line 427
    move-result-object p0

    .line 428
    :goto_5
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 429
    .line 430
    .line 431
    move-result v0

    .line 432
    if-eqz v0, :cond_b

    .line 433
    .line 434
    iget-object v0, v7, Lblx;->b:Ljava/lang/Object;

    .line 435
    .line 436
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 437
    .line 438
    .line 439
    move-result-object v2

    .line 440
    check-cast v2, Lcwr;

    .line 441
    .line 442
    check-cast v0, Ldaz;

    .line 443
    .line 444
    invoke-interface {v2, v0, v1}, Lcwr;->a(Ldaz;Z)V

    .line 445
    .line 446
    .line 447
    goto :goto_5

    .line 448
    :pswitch_7
    move-object v7, p0

    .line 449
    iget-object p0, v7, Lblx;->a:Ljava/lang/Object;

    .line 450
    .line 451
    check-cast p0, Lvlw;

    .line 452
    .line 453
    iget-object p0, p0, Lvlw;->a:Ljava/lang/Object;

    .line 454
    .line 455
    iget-object v0, v7, Lblx;->b:Ljava/lang/Object;

    .line 456
    .line 457
    invoke-interface {p0, v0}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 458
    .line 459
    .line 460
    return-void

    .line 461
    :pswitch_8
    move-object v7, p0

    .line 462
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 463
    .line 464
    iget-object v0, v7, Lblx;->a:Ljava/lang/Object;

    .line 465
    .line 466
    :try_start_7
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 467
    .line 468
    .line 469
    check-cast p0, Lcip;

    .line 470
    .line 471
    invoke-virtual {p0}, Lcip;->a()V

    .line 472
    .line 473
    .line 474
    return-void

    .line 475
    :catchall_5
    move-exception v0

    .line 476
    check-cast p0, Lcip;

    .line 477
    .line 478
    invoke-virtual {p0}, Lcip;->a()V

    .line 479
    .line 480
    .line 481
    throw v0

    .line 482
    :pswitch_9
    move-object v7, p0

    .line 483
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 484
    .line 485
    check-cast p0, Lcfg;

    .line 486
    .line 487
    invoke-virtual {p0}, Lcfg;->f()Z

    .line 488
    .line 489
    .line 490
    move-result v0

    .line 491
    if-eqz v0, :cond_5

    .line 492
    .line 493
    invoke-virtual {p0}, Lcfg;->c()V

    .line 494
    .line 495
    .line 496
    goto :goto_6

    .line 497
    :cond_5
    iget-object v0, v7, Lblx;->a:Ljava/lang/Object;

    .line 498
    .line 499
    invoke-virtual {p0, v0}, Lcfg;->b(Ljava/lang/Object;)V

    .line 500
    .line 501
    .line 502
    :goto_6
    const/4 v0, 0x3

    .line 503
    iput v0, p0, Lcfg;->f:I

    .line 504
    .line 505
    return-void

    .line 506
    :pswitch_a
    move-object v7, p0

    .line 507
    iget-object p0, v7, Lblx;->a:Ljava/lang/Object;

    .line 508
    .line 509
    check-cast p0, Lcac;

    .line 510
    .line 511
    iget-object p0, p0, Lcac;->e:Ljava/util/HashSet;

    .line 512
    .line 513
    iget-object v0, v7, Lblx;->b:Ljava/lang/Object;

    .line 514
    .line 515
    invoke-virtual {p0, v0}, Ljava/util/HashSet;->remove(Ljava/lang/Object;)Z

    .line 516
    .line 517
    .line 518
    return-void

    .line 519
    :pswitch_b
    move-object v7, p0

    .line 520
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 521
    .line 522
    check-cast p0, Lcac;

    .line 523
    .line 524
    iget-object v0, p0, Lcac;->c:Ljava/util/HashMap;

    .line 525
    .line 526
    invoke-virtual {p0}, Lcac;->a()Lcah;

    .line 527
    .line 528
    .line 529
    move-result-object v1

    .line 530
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 531
    .line 532
    .line 533
    move-result-object v3

    .line 534
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 535
    .line 536
    .line 537
    move-result-object v3

    .line 538
    :goto_7
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 539
    .line 540
    .line 541
    move-result v4

    .line 542
    if-eqz v4, :cond_6

    .line 543
    .line 544
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 545
    .line 546
    .line 547
    move-result-object v4

    .line 548
    check-cast v4, Ljava/util/Map$Entry;

    .line 549
    .line 550
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 551
    .line 552
    .line 553
    move-result-object v4

    .line 554
    check-cast v4, Lcab;

    .line 555
    .line 556
    goto :goto_7

    .line 557
    :cond_6
    iget-object v3, v7, Lblx;->a:Ljava/lang/Object;

    .line 558
    .line 559
    invoke-interface {v3}, Ljava/lang/Runnable;->run()V

    .line 560
    .line 561
    .line 562
    invoke-virtual {v0}, Ljava/util/HashMap;->clear()V

    .line 563
    .line 564
    .line 565
    iget-object v0, p0, Lcac;->e:Ljava/util/HashSet;

    .line 566
    .line 567
    invoke-virtual {v0}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    .line 568
    .line 569
    .line 570
    move-result-object v3

    .line 571
    const-string v4, "iterator(...)"

    .line 572
    .line 573
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 574
    .line 575
    .line 576
    :goto_8
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 577
    .line 578
    .line 579
    move-result v4

    .line 580
    if-eqz v4, :cond_7

    .line 581
    .line 582
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object v4

    .line 586
    const-string v5, "next(...)"

    .line 587
    .line 588
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 589
    .line 590
    .line 591
    check-cast v4, Lbzw;

    .line 592
    .line 593
    invoke-interface {v4}, Lbzw;->b()V

    .line 594
    .line 595
    .line 596
    goto :goto_8

    .line 597
    :cond_7
    invoke-virtual {v0}, Ljava/util/HashSet;->clear()V

    .line 598
    .line 599
    .line 600
    iget-object v0, v1, Lcah;->b:Landroid/opengl/EGLContext;

    .line 601
    .line 602
    sget-object v3, Landroid/opengl/EGL14;->EGL_NO_CONTEXT:Landroid/opengl/EGLContext;

    .line 603
    .line 604
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 605
    .line 606
    .line 607
    move-result v3

    .line 608
    if-nez v3, :cond_a

    .line 609
    .line 610
    iget-object v3, v1, Lcah;->c:Lcaj;

    .line 611
    .line 612
    const-string v4, "eglContext"

    .line 613
    .line 614
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 615
    .line 616
    .line 617
    invoke-static {}, Lcai;->b()Landroid/opengl/EGLDisplay;

    .line 618
    .line 619
    .line 620
    move-result-object v4

    .line 621
    invoke-static {v4, v0}, Landroid/opengl/EGL14;->eglDestroyContext(Landroid/opengl/EGLDisplay;Landroid/opengl/EGLContext;)Z

    .line 622
    .line 623
    .line 624
    move-result v0

    .line 625
    if-eqz v0, :cond_9

    .line 626
    .line 627
    iget-object v0, v1, Lcah;->a:Landroid/opengl/EGLSurface;

    .line 628
    .line 629
    sget-object v4, Landroid/opengl/EGL14;->EGL_NO_SURFACE:Landroid/opengl/EGLSurface;

    .line 630
    .line 631
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 632
    .line 633
    .line 634
    move-result v4

    .line 635
    if-nez v4, :cond_8

    .line 636
    .line 637
    const-string v4, "surface"

    .line 638
    .line 639
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 640
    .line 641
    .line 642
    invoke-static {}, Lcai;->b()Landroid/opengl/EGLDisplay;

    .line 643
    .line 644
    .line 645
    move-result-object v4

    .line 646
    invoke-static {v4, v0}, Landroid/opengl/EGL14;->eglDestroySurface(Landroid/opengl/EGLDisplay;Landroid/opengl/EGLSurface;)Z

    .line 647
    .line 648
    .line 649
    :cond_8
    sget-object v0, Landroid/opengl/EGL14;->EGL_NO_SURFACE:Landroid/opengl/EGLSurface;

    .line 650
    .line 651
    const-string v4, "EGL_NO_SURFACE"

    .line 652
    .line 653
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 654
    .line 655
    .line 656
    iput-object v0, v1, Lcah;->a:Landroid/opengl/EGLSurface;

    .line 657
    .line 658
    sget-object v0, Landroid/opengl/EGL14;->EGL_NO_CONTEXT:Landroid/opengl/EGLContext;

    .line 659
    .line 660
    const-string v4, "EGL_NO_CONTEXT"

    .line 661
    .line 662
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 663
    .line 664
    .line 665
    sget-object v4, Landroid/opengl/EGL14;->EGL_NO_SURFACE:Landroid/opengl/EGLSurface;

    .line 666
    .line 667
    const-string v5, "EGL_NO_SURFACE"

    .line 668
    .line 669
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 670
    .line 671
    .line 672
    sget-object v5, Landroid/opengl/EGL14;->EGL_NO_SURFACE:Landroid/opengl/EGLSurface;

    .line 673
    .line 674
    const-string v6, "EGL_NO_SURFACE"

    .line 675
    .line 676
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 677
    .line 678
    .line 679
    invoke-interface {v3, v0, v4, v5}, Lcaj;->a(Landroid/opengl/EGLContext;Landroid/opengl/EGLSurface;Landroid/opengl/EGLSurface;)Z

    .line 680
    .line 681
    .line 682
    sget-object v0, Landroid/opengl/EGL14;->EGL_NO_CONTEXT:Landroid/opengl/EGLContext;

    .line 683
    .line 684
    const-string v3, "EGL_NO_CONTEXT"

    .line 685
    .line 686
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 687
    .line 688
    .line 689
    iput-object v0, v1, Lcah;->b:Landroid/opengl/EGLContext;

    .line 690
    .line 691
    iput-object v2, v1, Lcah;->d:Ljava/util/Set;

    .line 692
    .line 693
    goto :goto_9

    .line 694
    :cond_9
    new-instance p0, Lcag;

    .line 695
    .line 696
    invoke-static {}, Landroid/opengl/EGL14;->eglGetError()I

    .line 697
    .line 698
    .line 699
    move-result v0

    .line 700
    const-string v1, "Unable to destroy EGLContext"

    .line 701
    .line 702
    invoke-direct {p0, v0, v1}, Lcag;-><init>(ILjava/lang/String;)V

    .line 703
    .line 704
    .line 705
    throw p0

    .line 706
    :cond_a
    :goto_9
    iput-object v2, p0, Lcac;->b:Lcah;

    .line 707
    .line 708
    invoke-virtual {p0}, Lcac;->quit()Z

    .line 709
    .line 710
    .line 711
    return-void

    .line 712
    :pswitch_c
    move-object v7, p0

    .line 713
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 714
    .line 715
    check-cast p0, Lcac;

    .line 716
    .line 717
    iget-object v0, p0, Lcac;->e:Ljava/util/HashSet;

    .line 718
    .line 719
    iget-object v1, v7, Lblx;->a:Ljava/lang/Object;

    .line 720
    .line 721
    invoke-virtual {v0, v1}, Ljava/util/HashSet;->addAll(Ljava/util/Collection;)Z

    .line 722
    .line 723
    .line 724
    iget-object p0, p0, Lcac;->b:Lcah;

    .line 725
    .line 726
    if-eqz p0, :cond_b

    .line 727
    .line 728
    check-cast v1, Ljava/util/ArrayList;

    .line 729
    .line 730
    invoke-virtual {v1}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 731
    .line 732
    .line 733
    move-result-object v0

    .line 734
    const-string v1, "iterator(...)"

    .line 735
    .line 736
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 737
    .line 738
    .line 739
    :goto_a
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 740
    .line 741
    .line 742
    move-result v1

    .line 743
    if-eqz v1, :cond_b

    .line 744
    .line 745
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 746
    .line 747
    .line 748
    move-result-object v1

    .line 749
    const-string v2, "next(...)"

    .line 750
    .line 751
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 752
    .line 753
    .line 754
    check-cast v1, Lbzw;

    .line 755
    .line 756
    invoke-interface {v1, p0}, Lbzw;->a(Lcah;)V

    .line 757
    .line 758
    .line 759
    goto :goto_a

    .line 760
    :pswitch_d
    move-object v7, p0

    .line 761
    iget-object p0, v7, Lblx;->a:Ljava/lang/Object;

    .line 762
    .line 763
    check-cast p0, Lcac;

    .line 764
    .line 765
    iget-object v0, p0, Lcac;->e:Ljava/util/HashSet;

    .line 766
    .line 767
    iget-object v1, v7, Lblx;->b:Ljava/lang/Object;

    .line 768
    .line 769
    invoke-virtual {v0, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 770
    .line 771
    .line 772
    iget-object p0, p0, Lcac;->b:Lcah;

    .line 773
    .line 774
    if-eqz p0, :cond_b

    .line 775
    .line 776
    invoke-interface {v1, p0}, Lbzw;->a(Lcah;)V

    .line 777
    .line 778
    .line 779
    goto :goto_b

    .line 780
    :pswitch_e
    move-object v7, p0

    .line 781
    sget-object p0, Lbzy;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 782
    .line 783
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 784
    .line 785
    iget-object v0, v7, Lblx;->a:Ljava/lang/Object;

    .line 786
    .line 787
    invoke-interface {v0, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 788
    .line 789
    .line 790
    goto :goto_b

    .line 791
    :pswitch_f
    move-object v7, p0

    .line 792
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 793
    .line 794
    iget-object v0, v7, Lblx;->a:Ljava/lang/Object;

    .line 795
    .line 796
    sget v1, Lbyt;->a:I

    .line 797
    .line 798
    const-string v1, "Policy violation with PENALTY_DEATH in "

    .line 799
    .line 800
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 801
    .line 802
    .line 803
    move-result-object v0

    .line 804
    const-string v2, "FragmentStrictMode"

    .line 805
    .line 806
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 807
    .line 808
    .line 809
    move-result-object v0

    .line 810
    check-cast p0, Ljava/lang/Throwable;

    .line 811
    .line 812
    invoke-static {v2, v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 813
    .line 814
    .line 815
    throw p0

    .line 816
    :pswitch_10
    move-object v7, p0

    .line 817
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 818
    .line 819
    check-cast p0, Lbxi;

    .line 820
    .line 821
    iget-object p0, p0, Lbxi;->a:Ljava/lang/Object;

    .line 822
    .line 823
    iget-object v0, v7, Lblx;->a:Ljava/lang/Object;

    .line 824
    .line 825
    check-cast v0, Ljava/lang/Throwable;

    .line 826
    .line 827
    check-cast p0, Lbor;

    .line 828
    .line 829
    invoke-virtual {p0, v0}, Lbor;->a(Ljava/lang/Throwable;)V

    .line 830
    .line 831
    .line 832
    goto :goto_b

    .line 833
    :pswitch_11
    move-object v7, p0

    .line 834
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 835
    .line 836
    iget-object v0, v7, Lblx;->a:Ljava/lang/Object;

    .line 837
    .line 838
    invoke-interface {p0, v0}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 839
    .line 840
    .line 841
    goto :goto_b

    .line 842
    :pswitch_12
    move-object v7, p0

    .line 843
    iget-object p0, v7, Lblx;->b:Ljava/lang/Object;

    .line 844
    .line 845
    iget-object v0, v7, Lblx;->a:Ljava/lang/Object;

    .line 846
    .line 847
    check-cast v0, Lbku;

    .line 848
    .line 849
    check-cast p0, Landroid/graphics/Typeface;

    .line 850
    .line 851
    invoke-virtual {v0, p0}, Lbku;->b(Landroid/graphics/Typeface;)V

    .line 852
    .line 853
    .line 854
    goto :goto_b

    .line 855
    :pswitch_13
    move-object v7, p0

    .line 856
    iget-object p0, v7, Lblx;->a:Ljava/lang/Object;

    .line 857
    .line 858
    iget-object v0, v7, Lblx;->b:Ljava/lang/Object;

    .line 859
    .line 860
    check-cast v0, Landroid/graphics/Typeface;

    .line 861
    .line 862
    check-cast p0, Lbon;

    .line 863
    .line 864
    invoke-virtual {p0, v0}, Lbon;->i(Landroid/graphics/Typeface;)V

    .line 865
    .line 866
    .line 867
    :cond_b
    :goto_b
    return-void

    .line 868
    nop

    .line 869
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
