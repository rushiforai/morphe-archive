.class public final synthetic Laqg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lauv;Lycb;I)V
    .locals 0

    .line 1
    iput p3, p0, Laqg;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Laqg;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p1, p0, Laqg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lawc;Landroid/os/Handler;I)V
    .locals 0

    .line 11
    iput p3, p0, Laqg;->$cid:I

    iput-object p2, p0, Laqg;->a:Ljava/lang/Object;

    iput-object p1, p0, Laqg;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p3, p0, Laqg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laqg;->a:Ljava/lang/Object;

    iput-object p2, p0, Laqg;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 13
    iput p3, p0, Laqg;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laqg;->b:Ljava/lang/Object;

    iput-object p2, p0, Laqg;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 14
    iput p3, p0, Laqg;->$cid:I

    iput-object p1, p0, Laqg;->a:Ljava/lang/Object;

    iput-object p2, p0, Laqg;->b:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget v0, p0, Laqg;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, -0x1

    .line 5
    const/4 v3, 0x2

    .line 6
    const/4 v4, 0x0

    .line 7
    const/4 v5, 0x1

    .line 8
    const/4 v6, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    :try_start_0
    sget-object v0, Lbjt;->d:Ljava/lang/reflect/Method;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_3
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 13
    .line 14
    goto/16 :goto_8

    .line 15
    .line 16
    :pswitch_0
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v0, Landroid/app/Application;

    .line 21
    .line 22
    invoke-virtual {v0, p0}, Landroid/app/Application;->unregisterActivityLifecycleCallbacks(Landroid/app/Application$ActivityLifecycleCallbacks;)V

    .line 23
    .line 24
    .line 25
    return-void

    .line 26
    :pswitch_1
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast v0, Lbjs;

    .line 31
    .line 32
    iput-object p0, v0, Lbjs;->a:Ljava/lang/Object;

    .line 33
    .line 34
    return-void

    .line 35
    :pswitch_2
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast v0, Lbio;

    .line 38
    .line 39
    iget v1, v0, Lbio;->g:I

    .line 40
    .line 41
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 42
    .line 43
    if-eq v1, v2, :cond_0

    .line 44
    .line 45
    move-object v1, p0

    .line 46
    check-cast v1, [Landroid/view/View;

    .line 47
    .line 48
    array-length v3, v1

    .line 49
    move v5, v4

    .line 50
    :goto_0
    if-ge v5, v3, :cond_0

    .line 51
    .line 52
    aget-object v7, v1, v5

    .line 53
    .line 54
    iget v8, v0, Lbio;->g:I

    .line 55
    .line 56
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 57
    .line 58
    .line 59
    move-result-wide v9

    .line 60
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 61
    .line 62
    .line 63
    move-result-object v9

    .line 64
    invoke-virtual {v7, v8, v9}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    add-int/lit8 v5, v5, 0x1

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_0
    iget v1, v0, Lbio;->h:I

    .line 71
    .line 72
    if-eq v1, v2, :cond_b

    .line 73
    .line 74
    check-cast p0, [Landroid/view/View;

    .line 75
    .line 76
    array-length v1, p0

    .line 77
    :goto_1
    if-ge v4, v1, :cond_b

    .line 78
    .line 79
    aget-object v2, p0, v4

    .line 80
    .line 81
    iget v3, v0, Lbio;->h:I

    .line 82
    .line 83
    invoke-virtual {v2, v3, v6}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    add-int/lit8 v4, v4, 0x1

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :pswitch_3
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast v0, Lazc;

    .line 92
    .line 93
    iget-object v1, v0, Lazc;->g:Lanq;

    .line 94
    .line 95
    if-eqz v1, :cond_1

    .line 96
    .line 97
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 98
    .line 99
    if-ne v1, p0, :cond_1

    .line 100
    .line 101
    iput-object v6, v0, Lazc;->g:Lanq;

    .line 102
    .line 103
    iput-object v6, v0, Lazc;->f:Lycb;

    .line 104
    .line 105
    :cond_1
    invoke-virtual {v0}, Lazc;->i()V

    .line 106
    .line 107
    .line 108
    return-void

    .line 109
    :pswitch_4
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 110
    .line 111
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 112
    .line 113
    check-cast p0, Layr;

    .line 114
    .line 115
    iget-object p0, p0, Layr;->a:Landroidx/camera/view/PreviewView;

    .line 116
    .line 117
    iget-object p0, p0, Landroidx/camera/view/PreviewView;->j:Lamw;

    .line 118
    .line 119
    check-cast v0, Lanq;

    .line 120
    .line 121
    invoke-interface {p0, v0}, Lamw;->a(Lanq;)V

    .line 122
    .line 123
    .line 124
    return-void

    .line 125
    :pswitch_5
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 126
    .line 127
    new-instance v1, Lavy;

    .line 128
    .line 129
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 130
    .line 131
    invoke-direct {v1, p0, v0, v3, v6}, Lavy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 132
    .line 133
    .line 134
    check-cast p0, Lawz;

    .line 135
    .line 136
    iget-object v2, p0, Lawz;->d:Ljava/util/concurrent/Executor;

    .line 137
    .line 138
    move-object v3, v0

    .line 139
    check-cast v3, Lawq;

    .line 140
    .line 141
    invoke-virtual {v3, v2, v1}, Lawq;->a(Ljava/util/concurrent/Executor;Lbmr;)Landroid/view/Surface;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    iget-object v2, p0, Lawz;->b:Lawu;

    .line 146
    .line 147
    invoke-virtual {v2, v1}, Lawi;->d(Landroid/view/Surface;)V

    .line 148
    .line 149
    .line 150
    iget-object p0, p0, Lawz;->h:Ljava/util/Map;

    .line 151
    .line 152
    invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :pswitch_6
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 157
    .line 158
    move-object v1, v0

    .line 159
    check-cast v1, Lawz;

    .line 160
    .line 161
    iget-object v2, v1, Lawz;->b:Lawu;

    .line 162
    .line 163
    iget-object v3, v2, Lawu;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 164
    .line 165
    new-instance v4, Landroid/graphics/SurfaceTexture;

    .line 166
    .line 167
    invoke-static {v3, v5}, Laxg;->h(Ljava/util/concurrent/atomic/AtomicBoolean;Z)V

    .line 168
    .line 169
    .line 170
    iget-object v3, v2, Lawu;->c:Ljava/lang/Thread;

    .line 171
    .line 172
    invoke-static {v3}, Laxg;->g(Ljava/lang/Thread;)V

    .line 173
    .line 174
    .line 175
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 176
    .line 177
    check-cast p0, Lanq;

    .line 178
    .line 179
    iget-boolean v3, p0, Lanq;->e:Z

    .line 180
    .line 181
    if-eqz v3, :cond_2

    .line 182
    .line 183
    iget v2, v2, Lawu;->o:I

    .line 184
    .line 185
    goto :goto_2

    .line 186
    :cond_2
    iget v2, v2, Lawu;->p:I

    .line 187
    .line 188
    :goto_2
    invoke-direct {v4, v2}, Landroid/graphics/SurfaceTexture;-><init>(I)V

    .line 189
    .line 190
    .line 191
    iget-object v2, p0, Lanq;->b:Landroid/util/Size;

    .line 192
    .line 193
    invoke-virtual {v2}, Landroid/util/Size;->getWidth()I

    .line 194
    .line 195
    .line 196
    move-result v6

    .line 197
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 198
    .line 199
    .line 200
    move-result v2

    .line 201
    invoke-virtual {v4, v6, v2}, Landroid/graphics/SurfaceTexture;->setDefaultBufferSize(II)V

    .line 202
    .line 203
    .line 204
    new-instance v2, Landroid/view/Surface;

    .line 205
    .line 206
    invoke-direct {v2, v4}, Landroid/view/Surface;-><init>(Landroid/graphics/SurfaceTexture;)V

    .line 207
    .line 208
    .line 209
    sget-object v6, Lawz;->a:Ljava/lang/ThreadLocal;

    .line 210
    .line 211
    invoke-virtual {v6}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v6

    .line 215
    check-cast v6, Ljava/util/Map;

    .line 216
    .line 217
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 218
    .line 219
    .line 220
    move-result-object v6

    .line 221
    check-cast v6, Ljava/util/Map;

    .line 222
    .line 223
    invoke-interface {v6, v4, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    iget-object v6, v1, Lawz;->d:Ljava/util/concurrent/Executor;

    .line 227
    .line 228
    new-instance v7, Lvjc;

    .line 229
    .line 230
    invoke-direct {v7, v1, v4, v2, v5}, Lvjc;-><init>(Lawz;Landroid/graphics/SurfaceTexture;Landroid/view/Surface;I)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {p0, v2, v6, v7}, Lanq;->c(Landroid/view/Surface;Ljava/util/concurrent/Executor;Lbmr;)V

    .line 234
    .line 235
    .line 236
    if-eqz v3, :cond_3

    .line 237
    .line 238
    iput-object v4, v1, Lawz;->i:Landroid/graphics/SurfaceTexture;

    .line 239
    .line 240
    return-void

    .line 241
    :cond_3
    iput-object v4, v1, Lawz;->j:Landroid/graphics/SurfaceTexture;

    .line 242
    .line 243
    iget-object p0, v1, Lawz;->e:Landroid/os/Handler;

    .line 244
    .line 245
    invoke-virtual {v4, v0, p0}, Landroid/graphics/SurfaceTexture;->setOnFrameAvailableListener(Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;Landroid/os/Handler;)V

    .line 246
    .line 247
    .line 248
    return-void

    .line 249
    :pswitch_7
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 250
    .line 251
    check-cast v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 252
    .line 253
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    check-cast v0, Lbmr;

    .line 258
    .line 259
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 260
    .line 261
    new-instance v1, Lanj;

    .line 262
    .line 263
    check-cast p0, Lawq;

    .line 264
    .line 265
    invoke-direct {v1, p0}, Lanj;-><init>(Lawq;)V

    .line 266
    .line 267
    .line 268
    invoke-interface {v0, v1}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 269
    .line 270
    .line 271
    return-void

    .line 272
    :pswitch_8
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 273
    .line 274
    move-object v1, v0

    .line 275
    check-cast v1, Lawg;

    .line 276
    .line 277
    iput v2, v1, Lawg;->j:I

    .line 278
    .line 279
    iget-object v2, v1, Lawg;->b:Lawi;

    .line 280
    .line 281
    iget-object v3, v2, Lawi;->a:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 282
    .line 283
    new-instance v4, Landroid/graphics/SurfaceTexture;

    .line 284
    .line 285
    invoke-static {v3, v5}, Laxg;->h(Ljava/util/concurrent/atomic/AtomicBoolean;Z)V

    .line 286
    .line 287
    .line 288
    iget-object v3, v2, Lawi;->c:Ljava/lang/Thread;

    .line 289
    .line 290
    invoke-static {v3}, Laxg;->g(Ljava/lang/Thread;)V

    .line 291
    .line 292
    .line 293
    iget v2, v2, Lawi;->n:I

    .line 294
    .line 295
    invoke-direct {v4, v2}, Landroid/graphics/SurfaceTexture;-><init>(I)V

    .line 296
    .line 297
    .line 298
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 299
    .line 300
    check-cast p0, Lanq;

    .line 301
    .line 302
    iget-object v2, p0, Lanq;->b:Landroid/util/Size;

    .line 303
    .line 304
    invoke-virtual {v2}, Landroid/util/Size;->getWidth()I

    .line 305
    .line 306
    .line 307
    move-result v3

    .line 308
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 309
    .line 310
    .line 311
    move-result v2

    .line 312
    invoke-virtual {v4, v3, v2}, Landroid/graphics/SurfaceTexture;->setDefaultBufferSize(II)V

    .line 313
    .line 314
    .line 315
    new-instance v2, Landroid/view/Surface;

    .line 316
    .line 317
    invoke-direct {v2, v4}, Landroid/view/Surface;-><init>(Landroid/graphics/SurfaceTexture;)V

    .line 318
    .line 319
    .line 320
    sget-object v3, Lawg;->a:Ljava/lang/ThreadLocal;

    .line 321
    .line 322
    invoke-virtual {v3}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v3

    .line 326
    check-cast v3, Ljava/util/Map;

    .line 327
    .line 328
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object v3

    .line 332
    check-cast v3, Ljava/util/Map;

    .line 333
    .line 334
    invoke-interface {v3, v4, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 335
    .line 336
    .line 337
    new-instance v3, Lawa;

    .line 338
    .line 339
    invoke-direct {v3, v1, p0}, Lawa;-><init>(Lawg;Lanq;)V

    .line 340
    .line 341
    .line 342
    iget-object v5, v1, Lawg;->d:Ljava/util/concurrent/Executor;

    .line 343
    .line 344
    invoke-virtual {p0, v5, v3}, Lanq;->d(Ljava/util/concurrent/Executor;Lanp;)V

    .line 345
    .line 346
    .line 347
    new-instance v3, Lawb;

    .line 348
    .line 349
    invoke-direct {v3, v1, p0, v4, v2}, Lawb;-><init>(Lawg;Lanq;Landroid/graphics/SurfaceTexture;Landroid/view/Surface;)V

    .line 350
    .line 351
    .line 352
    invoke-virtual {p0, v2, v5, v3}, Lanq;->c(Landroid/view/Surface;Ljava/util/concurrent/Executor;Lbmr;)V

    .line 353
    .line 354
    .line 355
    iget-object p0, v1, Lawg;->e:Landroid/os/Handler;

    .line 356
    .line 357
    invoke-virtual {v4, v0, p0}, Landroid/graphics/SurfaceTexture;->setOnFrameAvailableListener(Landroid/graphics/SurfaceTexture$OnFrameAvailableListener;Landroid/os/Handler;)V

    .line 358
    .line 359
    .line 360
    return-void

    .line 361
    :pswitch_9
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 362
    .line 363
    new-instance v1, Lavy;

    .line 364
    .line 365
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 366
    .line 367
    invoke-direct {v1, p0, v0, v4}, Lavy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 368
    .line 369
    .line 370
    check-cast p0, Lawg;

    .line 371
    .line 372
    iget-object v2, p0, Lawg;->d:Ljava/util/concurrent/Executor;

    .line 373
    .line 374
    move-object v3, v0

    .line 375
    check-cast v3, Lawq;

    .line 376
    .line 377
    invoke-virtual {v3, v2, v1}, Lawq;->a(Ljava/util/concurrent/Executor;Lbmr;)Landroid/view/Surface;

    .line 378
    .line 379
    .line 380
    move-result-object v1

    .line 381
    iget-object v2, p0, Lawg;->b:Lawi;

    .line 382
    .line 383
    invoke-virtual {v2, v1}, Lawi;->d(Landroid/view/Surface;)V

    .line 384
    .line 385
    .line 386
    iget-object p0, p0, Lawg;->g:Ljava/util/Map;

    .line 387
    .line 388
    invoke-interface {p0, v0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    return-void

    .line 392
    :pswitch_a
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 393
    .line 394
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 395
    .line 396
    check-cast p0, Lawg;

    .line 397
    .line 398
    iget-object p0, p0, Lawg;->k:Ljava/util/List;

    .line 399
    .line 400
    invoke-interface {p0, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 401
    .line 402
    .line 403
    return-void

    .line 404
    :pswitch_b
    :try_start_1
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 405
    .line 406
    iget-object v1, p0, Laqg;->b:Ljava/lang/Object;

    .line 407
    .line 408
    invoke-static {v1}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    check-cast v0, Laux;

    .line 413
    .line 414
    iget-object v0, v0, Laux;->b:Lbdi;

    .line 415
    .line 416
    if-eqz v0, :cond_4

    .line 417
    .line 418
    invoke-virtual {v0, v1}, Lbdi;->b(Ljava/lang/Object;)Z
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 419
    .line 420
    .line 421
    :cond_4
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast p0, Lauv;

    .line 424
    .line 425
    iput-object v6, p0, Lauv;->a:Lycb;

    .line 426
    .line 427
    return-void

    .line 428
    :catch_0
    move-exception v0

    .line 429
    :try_start_2
    iget-object v1, p0, Laqg;->a:Ljava/lang/Object;

    .line 430
    .line 431
    invoke-virtual {v0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 432
    .line 433
    .line 434
    move-result-object v0

    .line 435
    move-object v2, v1

    .line 436
    check-cast v2, Laux;

    .line 437
    .line 438
    invoke-virtual {v2, v0}, Laux;->c(Ljava/lang/Throwable;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 439
    .line 440
    .line 441
    check-cast v1, Lauv;

    .line 442
    .line 443
    iput-object v6, v1, Lauv;->a:Lycb;

    .line 444
    .line 445
    return-void

    .line 446
    :catch_1
    :try_start_3
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 447
    .line 448
    check-cast v0, Laux;

    .line 449
    .line 450
    invoke-virtual {v0, v4}, Laux;->cancel(Z)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 451
    .line 452
    .line 453
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 454
    .line 455
    check-cast p0, Lauv;

    .line 456
    .line 457
    iput-object v6, p0, Lauv;->a:Lycb;

    .line 458
    .line 459
    return-void

    .line 460
    :catchall_0
    move-exception v0

    .line 461
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 462
    .line 463
    check-cast p0, Lauv;

    .line 464
    .line 465
    iput-object v6, p0, Lauv;->a:Lycb;

    .line 466
    .line 467
    throw v0

    .line 468
    :pswitch_c
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 469
    .line 470
    check-cast v0, Lawc;

    .line 471
    .line 472
    iget-object v0, v0, Lawc;->a:Ljava/lang/Object;

    .line 473
    .line 474
    move-object v1, v0

    .line 475
    check-cast v1, Laun;

    .line 476
    .line 477
    iget-object v1, v1, Laun;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 478
    .line 479
    invoke-virtual {v1, v6}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    move-result-object v1

    .line 483
    if-eqz v1, :cond_b

    .line 484
    .line 485
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 486
    .line 487
    check-cast p0, Landroid/os/Handler;

    .line 488
    .line 489
    invoke-virtual {p0, v0}, Landroid/os/Handler;->removeCallbacks(Ljava/lang/Runnable;)V

    .line 490
    .line 491
    .line 492
    return-void

    .line 493
    :pswitch_d
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 494
    .line 495
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 496
    .line 497
    :try_start_4
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 498
    .line 499
    .line 500
    check-cast v0, Ljava/util/concurrent/CountDownLatch;

    .line 501
    .line 502
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 503
    .line 504
    .line 505
    return-void

    .line 506
    :catchall_1
    move-exception p0

    .line 507
    check-cast v0, Ljava/util/concurrent/CountDownLatch;

    .line 508
    .line 509
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 510
    .line 511
    .line 512
    throw p0

    .line 513
    :pswitch_e
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 514
    .line 515
    check-cast v0, Larx;

    .line 516
    .line 517
    iget-object v0, v0, Larx;->a:Lcdr;

    .line 518
    .line 519
    invoke-virtual {v0}, Lcdo;->c()Ljava/lang/Object;

    .line 520
    .line 521
    .line 522
    move-result-object v0

    .line 523
    check-cast v0, Larw;

    .line 524
    .line 525
    if-eqz v0, :cond_b

    .line 526
    .line 527
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 528
    .line 529
    iget-object v0, v0, Larw;->a:Ljava/lang/Object;

    .line 530
    .line 531
    invoke-interface {p0, v0}, Lasa;->a(Ljava/lang/Object;)V

    .line 532
    .line 533
    .line 534
    return-void

    .line 535
    :pswitch_f
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 536
    .line 537
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 538
    .line 539
    .line 540
    move-result-object v0

    .line 541
    check-cast v0, Lasa;

    .line 542
    .line 543
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 544
    .line 545
    check-cast p0, Larw;

    .line 546
    .line 547
    iget-object p0, p0, Larw;->a:Ljava/lang/Object;

    .line 548
    .line 549
    invoke-interface {v0, p0}, Lasa;->a(Ljava/lang/Object;)V

    .line 550
    .line 551
    .line 552
    return-void

    .line 553
    :pswitch_10
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 554
    .line 555
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 556
    .line 557
    :try_start_5
    move-object v2, p0

    .line 558
    check-cast v2, Lard;

    .line 559
    .line 560
    iget-object v2, v2, Lard;->i:Lycb;

    .line 561
    .line 562
    invoke-interface {v2}, Lycb;->get()Ljava/lang/Object;

    .line 563
    .line 564
    .line 565
    const-string v2, "Surface terminated"

    .line 566
    .line 567
    sget-object v6, Lard;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 568
    .line 569
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 570
    .line 571
    .line 572
    move-result v6

    .line 573
    sget-object v7, Lard;->c:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 574
    .line 575
    invoke-virtual {v7}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 576
    .line 577
    .line 578
    move-result v7

    .line 579
    move-object v8, p0

    .line 580
    check-cast v8, Lard;

    .line 581
    .line 582
    invoke-virtual {v8, v2, v6, v7}, Lard;->g(Ljava/lang/String;II)V
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_2

    .line 583
    .line 584
    .line 585
    return-void

    .line 586
    :catch_2
    move-exception v2

    .line 587
    new-instance v6, Ljava/lang/StringBuilder;

    .line 588
    .line 589
    const-string v7, "Unexpected surface termination for "

    .line 590
    .line 591
    invoke-direct {v6, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 592
    .line 593
    .line 594
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 595
    .line 596
    .line 597
    const-string v7, "\nStack Trace:\n"

    .line 598
    .line 599
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 600
    .line 601
    .line 602
    check-cast v0, Ljava/lang/String;

    .line 603
    .line 604
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 605
    .line 606
    .line 607
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 608
    .line 609
    .line 610
    move-result-object v0

    .line 611
    const-string v6, "DeferrableSurface"

    .line 612
    .line 613
    invoke-static {v6, v0}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 614
    .line 615
    .line 616
    move-object v0, p0

    .line 617
    check-cast v0, Lard;

    .line 618
    .line 619
    iget-object v0, v0, Lard;->e:Ljava/lang/Object;

    .line 620
    .line 621
    monitor-enter v0

    .line 622
    :try_start_6
    new-instance v6, Ljava/lang/IllegalArgumentException;

    .line 623
    .line 624
    const-string v7, "DeferrableSurface %s [closed: %b, use_count: %s] terminated with unexpected exception."

    .line 625
    .line 626
    move-object v8, p0

    .line 627
    check-cast v8, Lard;

    .line 628
    .line 629
    iget-boolean v8, v8, Lard;->g:Z

    .line 630
    .line 631
    invoke-static {v8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 632
    .line 633
    .line 634
    move-result-object v8

    .line 635
    move-object v9, p0

    .line 636
    check-cast v9, Lard;

    .line 637
    .line 638
    iget v9, v9, Lard;->f:I

    .line 639
    .line 640
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 641
    .line 642
    .line 643
    move-result-object v9

    .line 644
    new-array v1, v1, [Ljava/lang/Object;

    .line 645
    .line 646
    aput-object p0, v1, v4

    .line 647
    .line 648
    aput-object v8, v1, v5

    .line 649
    .line 650
    aput-object v9, v1, v3

    .line 651
    .line 652
    invoke-static {v7, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 653
    .line 654
    .line 655
    move-result-object p0

    .line 656
    invoke-direct {v6, p0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 657
    .line 658
    .line 659
    throw v6

    .line 660
    :goto_3
    monitor-exit v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 661
    throw p0

    .line 662
    :catchall_2
    move-exception p0

    .line 663
    goto :goto_3

    .line 664
    :pswitch_11
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 665
    .line 666
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 667
    .line 668
    move-object v1, p0

    .line 669
    check-cast v1, Laqo;

    .line 670
    .line 671
    iget-object v1, v1, Laqo;->a:Ljava/lang/Object;

    .line 672
    .line 673
    monitor-enter v1

    .line 674
    :try_start_7
    move-object v2, p0

    .line 675
    check-cast v2, Laqo;

    .line 676
    .line 677
    iget-object v2, v2, Laqo;->c:Ljava/util/Set;

    .line 678
    .line 679
    invoke-interface {v2, v0}, Ljava/util/Set;->remove(Ljava/lang/Object;)Z

    .line 680
    .line 681
    .line 682
    invoke-interface {v2}, Ljava/util/Set;->isEmpty()Z

    .line 683
    .line 684
    .line 685
    move-result v0

    .line 686
    if-eqz v0, :cond_5

    .line 687
    .line 688
    move-object v0, p0

    .line 689
    check-cast v0, Laqo;

    .line 690
    .line 691
    iget-object v0, v0, Laqo;->e:Lbdi;

    .line 692
    .line 693
    invoke-static {v0}, Lbou;->m(Ljava/lang/Object;)V

    .line 694
    .line 695
    .line 696
    move-object v0, p0

    .line 697
    check-cast v0, Laqo;

    .line 698
    .line 699
    iget-object v0, v0, Laqo;->e:Lbdi;

    .line 700
    .line 701
    invoke-virtual {v0, v6}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 702
    .line 703
    .line 704
    move-object v0, p0

    .line 705
    check-cast v0, Laqo;

    .line 706
    .line 707
    iput-object v6, v0, Laqo;->e:Lbdi;

    .line 708
    .line 709
    check-cast p0, Laqo;

    .line 710
    .line 711
    iput-object v6, p0, Laqo;->d:Lycb;

    .line 712
    .line 713
    :cond_5
    monitor-exit v1

    .line 714
    return-void

    .line 715
    :goto_4
    monitor-exit v1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 716
    throw p0

    .line 717
    :catchall_3
    move-exception p0

    .line 718
    goto :goto_4

    .line 719
    :pswitch_12
    iget-object v0, p0, Laqg;->b:Ljava/lang/Object;

    .line 720
    .line 721
    const-string v1, "removedCameraIds"

    .line 722
    .line 723
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 724
    .line 725
    .line 726
    invoke-static {}, Laus;->h()V

    .line 727
    .line 728
    .line 729
    iget-object p0, p0, Laqg;->a:Ljava/lang/Object;

    .line 730
    .line 731
    check-cast p0, Laqi;

    .line 732
    .line 733
    iget-object p0, p0, Laqi;->b:Layg;

    .line 734
    .line 735
    iget-object v1, p0, Layg;->a:Ljava/lang/Object;

    .line 736
    .line 737
    monitor-enter v1

    .line 738
    :try_start_8
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 739
    .line 740
    .line 741
    move-result-object v0

    .line 742
    :goto_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 743
    .line 744
    .line 745
    move-result v2

    .line 746
    if-eqz v2, :cond_9

    .line 747
    .line 748
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 749
    .line 750
    .line 751
    move-result-object v2

    .line 752
    check-cast v2, Lakr;

    .line 753
    .line 754
    iget-object v3, p0, Layg;->f:Ljava/util/Map;

    .line 755
    .line 756
    invoke-interface {v3}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 757
    .line 758
    .line 759
    move-result-object v4

    .line 760
    new-instance v5, Ljava/util/ArrayList;

    .line 761
    .line 762
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 763
    .line 764
    .line 765
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 766
    .line 767
    .line 768
    move-result-object v4

    .line 769
    :goto_6
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 770
    .line 771
    .line 772
    move-result v6

    .line 773
    if-eqz v6, :cond_7

    .line 774
    .line 775
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 776
    .line 777
    .line 778
    move-result-object v6

    .line 779
    move-object v7, v6

    .line 780
    check-cast v7, Lakr;

    .line 781
    .line 782
    iget-object v7, v7, Lakr;->a:Ljava/util/List;

    .line 783
    .line 784
    iget-object v8, v2, Lakr;->a:Ljava/util/List;

    .line 785
    .line 786
    invoke-static {v7, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 787
    .line 788
    .line 789
    move-result v7

    .line 790
    if-eqz v7, :cond_6

    .line 791
    .line 792
    invoke-interface {v5, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 793
    .line 794
    .line 795
    :cond_6
    goto :goto_6

    .line 796
    :cond_7
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 797
    .line 798
    .line 799
    move-result-object v2

    .line 800
    :goto_7
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 801
    .line 802
    .line 803
    move-result v4

    .line 804
    if-eqz v4, :cond_8

    .line 805
    .line 806
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 807
    .line 808
    .line 809
    move-result-object v4

    .line 810
    check-cast v4, Lakr;

    .line 811
    .line 812
    invoke-interface {v3, v4}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 813
    .line 814
    .line 815
    goto :goto_7

    .line 816
    :cond_8
    goto :goto_5

    .line 817
    :cond_9
    monitor-exit v1

    .line 818
    goto :goto_9

    .line 819
    :catchall_4
    move-exception p0

    .line 820
    monitor-exit v1

    .line 821
    throw p0

    .line 822
    :pswitch_13
    iget-object v0, p0, Laqg;->a:Ljava/lang/Object;

    .line 823
    .line 824
    check-cast v0, Laqi;

    .line 825
    .line 826
    iget-object v0, v0, Laqi;->b:Layg;

    .line 827
    .line 828
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 829
    .line 830
    const-string v0, "addedCameraIds"

    .line 831
    .line 832
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 833
    .line 834
    .line 835
    goto :goto_9

    .line 836
    :goto_8
    if-eqz v0, :cond_a

    .line 837
    .line 838
    :try_start_9
    iget-object v2, p0, Laqg;->a:Ljava/lang/Object;

    .line 839
    .line 840
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 841
    .line 842
    new-array v1, v1, [Ljava/lang/Object;

    .line 843
    .line 844
    aput-object p0, v1, v4

    .line 845
    .line 846
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 847
    .line 848
    aput-object p0, v1, v5

    .line 849
    .line 850
    const-string p0, "AppCompat recreation"

    .line 851
    .line 852
    aput-object p0, v1, v3

    .line 853
    .line 854
    invoke-virtual {v0, v2, v1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 855
    .line 856
    .line 857
    goto :goto_9

    .line 858
    :cond_a
    sget-object v0, Lbjt;->e:Ljava/lang/reflect/Method;

    .line 859
    .line 860
    iget-object v1, p0, Laqg;->a:Ljava/lang/Object;

    .line 861
    .line 862
    iget-object p0, p0, Laqg;->b:Ljava/lang/Object;

    .line 863
    .line 864
    new-array v2, v3, [Ljava/lang/Object;

    .line 865
    .line 866
    aput-object p0, v2, v4

    .line 867
    .line 868
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 869
    .line 870
    aput-object p0, v2, v5

    .line 871
    .line 872
    invoke-virtual {v0, v1, v2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_9
    .catch Ljava/lang/RuntimeException; {:try_start_9 .. :try_end_9} :catch_3
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 873
    .line 874
    .line 875
    goto :goto_9

    .line 876
    :catchall_5
    move-exception p0

    .line 877
    const-string v0, "ActivityRecreator"

    .line 878
    .line 879
    const-string v1, "Exception while invoking performStopActivity"

    .line 880
    .line 881
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 882
    .line 883
    .line 884
    goto :goto_9

    .line 885
    :catch_3
    move-exception p0

    .line 886
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 887
    .line 888
    .line 889
    move-result-object v0

    .line 890
    const-class v1, Ljava/lang/RuntimeException;

    .line 891
    .line 892
    if-ne v0, v1, :cond_b

    .line 893
    .line 894
    invoke-virtual {p0}, Ljava/lang/RuntimeException;->getMessage()Ljava/lang/String;

    .line 895
    .line 896
    .line 897
    move-result-object v0

    .line 898
    if-eqz v0, :cond_b

    .line 899
    .line 900
    invoke-virtual {p0}, Ljava/lang/RuntimeException;->getMessage()Ljava/lang/String;

    .line 901
    .line 902
    .line 903
    move-result-object v0

    .line 904
    const-string v1, "Unable to stop"

    .line 905
    .line 906
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 907
    .line 908
    .line 909
    move-result v0

    .line 910
    if-eqz v0, :cond_b

    .line 911
    .line 912
    throw p0

    .line 913
    :cond_b
    :goto_9
    return-void

    .line 914
    nop

    .line 915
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
