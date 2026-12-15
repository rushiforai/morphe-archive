.class public final synthetic Ladfo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacpx;Ljava/util/concurrent/CyclicBarrier;Ljava/util/concurrent/CountDownLatch;I)V
    .locals 0

    .line 1
    iput p4, p0, Ladfo;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Ladfo;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Ladfo;->a:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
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

    .line 16
    iput p3, p0, Ladfo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladfo;->a:Ljava/lang/Object;

    iput-object p2, p0, Ladfo;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p3, p0, Ladfo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ladfo;->b:Ljava/lang/Object;

    iput-object p2, p0, Ladfo;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Runnable;I)V
    .locals 0

    .line 15
    iput p2, p0, Ladfo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-string p2, "onFailed"

    iput-object p2, p0, Ladfo;->b:Ljava/lang/Object;

    iput-object p1, p0, Ladfo;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget v0, p0, Ladfo;->$cid:I

    .line 2
    .line 3
    const-string v1, " running callback"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 10
    .line 11
    iget-object p0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 12
    .line 13
    goto/16 :goto_5

    .line 14
    .line 15
    :pswitch_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 16
    .line 17
    const-string v3, "Cronet JavaUrlRequest.AsyncUrlRequestCallback#executeOnUserExecutor "

    .line 18
    .line 19
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    iget-object v3, p0, Ladfo;->b:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v3, Ljava/lang/String;

    .line 25
    .line 26
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    new-instance v1, Laecf;

    .line 37
    .line 38
    invoke-direct {v1, v0, v2}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 39
    .line 40
    .line 41
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 42
    .line 43
    :try_start_0
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    .line 46
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :catchall_0
    move-exception p0

    .line 51
    :try_start_1
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :catchall_1
    move-exception v0

    .line 56
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 57
    .line 58
    .line 59
    :goto_0
    throw p0

    .line 60
    :pswitch_1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 61
    .line 62
    const-string v3, "Cronet JavaUrlRequest.AsyncUrlRequestCallback#executeOnFallbackExecutor  "

    .line 63
    .line 64
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iget-object v3, p0, Ladfo;->b:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast v3, Ljava/lang/String;

    .line 70
    .line 71
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    new-instance v1, Laecf;

    .line 82
    .line 83
    invoke-direct {v1, v0, v2}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 84
    .line 85
    .line 86
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 87
    .line 88
    :try_start_2
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 89
    .line 90
    .line 91
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 92
    .line 93
    .line 94
    return-void

    .line 95
    :catchall_2
    move-exception p0

    .line 96
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :catchall_3
    move-exception v0

    .line 101
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 102
    .line 103
    .line 104
    :goto_1
    throw p0

    .line 105
    :pswitch_2
    iget-object v0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 106
    .line 107
    iget-object p0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 108
    .line 109
    :try_start_4
    move-object v1, p0

    .line 110
    check-cast v1, Laeep;

    .line 111
    .line 112
    iget-object v1, v1, Laeep;->a:Laefd;

    .line 113
    .line 114
    move-object v2, p0

    .line 115
    check-cast v2, Laeep;

    .line 116
    .line 117
    iget-object v2, v2, Laeep;->d:Laeer;

    .line 118
    .line 119
    check-cast v0, Lorg/chromium/net/UrlResponseInfo;

    .line 120
    .line 121
    invoke-virtual {v1, v2, v0}, Laefd;->onSucceeded(Lorg/chromium/net/UrlRequest;Lorg/chromium/net/UrlResponseInfo;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0

    .line 122
    .line 123
    .line 124
    goto :goto_2

    .line 125
    :catch_0
    move-exception v0

    .line 126
    move-object v1, p0

    .line 127
    check-cast v1, Laeep;

    .line 128
    .line 129
    iget-object v1, v1, Laeep;->d:Laeer;

    .line 130
    .line 131
    const-string v2, "onSucceded"

    .line 132
    .line 133
    invoke-virtual {v1, v2, v0}, Laeer;->i(Ljava/lang/String;Ljava/lang/Exception;)V

    .line 134
    .line 135
    .line 136
    :goto_2
    check-cast p0, Laeep;

    .line 137
    .line 138
    invoke-virtual {p0}, Laeep;->c()V

    .line 139
    .line 140
    .line 141
    iget-object p0, p0, Laeep;->d:Laeer;

    .line 142
    .line 143
    iget-object p0, p0, Laeer;->r:Laeee;

    .line 144
    .line 145
    invoke-virtual {p0}, Laeee;->a()V

    .line 146
    .line 147
    .line 148
    return-void

    .line 149
    :pswitch_3
    iget-object v0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 150
    .line 151
    new-instance v1, Ladfo;

    .line 152
    .line 153
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 154
    .line 155
    const/4 v2, 0x5

    .line 156
    invoke-direct {v1, p0, v0, v2}, Ladfo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 157
    .line 158
    .line 159
    check-cast p0, Laeer;

    .line 160
    .line 161
    const-string v0, "read"

    .line 162
    .line 163
    invoke-virtual {p0, v1, v0}, Laeer;->d(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    return-void

    .line 167
    :pswitch_4
    sget-object v0, Laeer;->a:Ljava/lang/String;

    .line 168
    .line 169
    new-instance v0, Ljava/lang/StringBuilder;

    .line 170
    .line 171
    const-string v3, "Cronet JavaUrlRequest#executeOnExecutor "

    .line 172
    .line 173
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    iget-object v3, p0, Ladfo;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast v3, Ljava/lang/String;

    .line 179
    .line 180
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 181
    .line 182
    .line 183
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 184
    .line 185
    .line 186
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v0

    .line 190
    new-instance v1, Laecf;

    .line 191
    .line 192
    invoke-direct {v1, v0, v2}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 193
    .line 194
    .line 195
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 196
    .line 197
    :try_start_5
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 198
    .line 199
    .line 200
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 201
    .line 202
    .line 203
    return-void

    .line 204
    :catchall_4
    move-exception p0

    .line 205
    :try_start_6
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 206
    .line 207
    .line 208
    goto :goto_3

    .line 209
    :catchall_5
    move-exception v0

    .line 210
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 211
    .line 212
    .line 213
    :goto_3
    throw p0

    .line 214
    :pswitch_5
    iget-object v0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 215
    .line 216
    :try_start_7
    invoke-interface {v0}, Laees;->a()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_6

    .line 217
    .line 218
    .line 219
    return-void

    .line 220
    :catchall_6
    move-exception v0

    .line 221
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 222
    .line 223
    new-instance v1, Laeek;

    .line 224
    .line 225
    const/4 v2, 0x4

    .line 226
    invoke-direct {v1, p0, v2}, Laeek;-><init>(Ljava/lang/Object;I)V

    .line 227
    .line 228
    .line 229
    check-cast p0, Laeer;

    .line 230
    .line 231
    const-string v2, "enterUserErrorState"

    .line 232
    .line 233
    invoke-virtual {p0, v1, v2}, Laeer;->d(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    new-instance v1, Laedn;

    .line 237
    .line 238
    const-string v2, "Exception received from UrlRequest.Callback"

    .line 239
    .line 240
    invoke-direct {v1, v2, v0}, Laedn;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 241
    .line 242
    .line 243
    invoke-virtual {p0, v1}, Laeer;->b(Lorg/chromium/net/CronetException;)V

    .line 244
    .line 245
    .line 246
    return-void

    .line 247
    :pswitch_6
    iget-object v0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 248
    .line 249
    check-cast v0, Laeer;

    .line 250
    .line 251
    iget-object v1, v0, Laeer;->p:Ljava/lang/String;

    .line 252
    .line 253
    new-instance v3, Laeeo;

    .line 254
    .line 255
    iget-object v0, v0, Laeer;->b:Laeep;

    .line 256
    .line 257
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 258
    .line 259
    check-cast p0, Lorg/chromium/net/UrlResponseInfo;

    .line 260
    .line 261
    invoke-direct {v3, v0, p0, v1, v2}, Laeeo;-><init>(Laeep;Lorg/chromium/net/UrlResponseInfo;Ljava/lang/Object;I)V

    .line 262
    .line 263
    .line 264
    const-string p0, "onRedirectReceived"

    .line 265
    .line 266
    invoke-virtual {v0, v3, p0}, Laeep;->a(Laees;Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    return-void

    .line 270
    :pswitch_7
    iget-object v0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 271
    .line 272
    :try_start_8
    invoke-interface {v0}, Laees;->a()V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_7

    .line 273
    .line 274
    .line 275
    return-void

    .line 276
    :catchall_7
    move-exception v0

    .line 277
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast p0, Laeer;

    .line 280
    .line 281
    invoke-virtual {p0, v0}, Laeer;->c(Ljava/lang/Throwable;)V

    .line 282
    .line 283
    .line 284
    return-void

    .line 285
    :pswitch_8
    iget-object v0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 286
    .line 287
    :try_start_9
    invoke-interface {v0}, Laees;->a()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_8

    .line 288
    .line 289
    .line 290
    return-void

    .line 291
    :catchall_8
    move-exception v0

    .line 292
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 293
    .line 294
    new-instance v1, Laedr;

    .line 295
    .line 296
    const-string v2, "System error"

    .line 297
    .line 298
    invoke-direct {v1, v2, v0}, Laedr;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 299
    .line 300
    .line 301
    check-cast p0, Laeer;

    .line 302
    .line 303
    invoke-virtual {p0, v1}, Laeer;->b(Lorg/chromium/net/CronetException;)V

    .line 304
    .line 305
    .line 306
    return-void

    .line 307
    :pswitch_9
    new-instance v0, Ljava/lang/StringBuilder;

    .line 308
    .line 309
    const-string v3, "JavaUploadDataSinkBase#executeOnExecutor "

    .line 310
    .line 311
    invoke-direct {v0, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    iget-object v3, p0, Ladfo;->b:Ljava/lang/Object;

    .line 315
    .line 316
    check-cast v3, Ljava/lang/String;

    .line 317
    .line 318
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 319
    .line 320
    .line 321
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 322
    .line 323
    .line 324
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object v0

    .line 328
    new-instance v1, Laecf;

    .line 329
    .line 330
    invoke-direct {v1, v0, v2}, Laecf;-><init>(Ljava/lang/String;I)V

    .line 331
    .line 332
    .line 333
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 334
    .line 335
    :try_start_a
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_9

    .line 336
    .line 337
    .line 338
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 339
    .line 340
    .line 341
    goto :goto_7

    .line 342
    :catchall_9
    move-exception p0

    .line 343
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_a

    .line 344
    .line 345
    .line 346
    goto :goto_4

    .line 347
    :catchall_a
    move-exception v0

    .line 348
    invoke-virtual {p0, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 349
    .line 350
    .line 351
    :goto_4
    throw p0

    .line 352
    :pswitch_a
    sget v0, Laecz;->b:I

    .line 353
    .line 354
    iget-object v0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 355
    .line 356
    iget-object p0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 357
    .line 358
    :try_start_c
    check-cast p0, Laefb;

    .line 359
    .line 360
    check-cast v0, Lorg/chromium/net/RequestFinishedInfo;

    .line 361
    .line 362
    invoke-virtual {p0, v0}, Laefb;->onRequestFinished(Lorg/chromium/net/RequestFinishedInfo;)V
    :try_end_c
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_1

    .line 363
    .line 364
    .line 365
    goto :goto_7

    .line 366
    :catch_1
    move-exception p0

    .line 367
    const-string v0, "cn_HttpEngineWrapper"

    .line 368
    .line 369
    const-string v1, "Exception thrown from observation task"

    .line 370
    .line 371
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 372
    .line 373
    .line 374
    goto :goto_7

    .line 375
    :pswitch_b
    iget-object v0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 376
    .line 377
    iget-object p0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 378
    .line 379
    sget-object v1, Lactx;->a:Lactx;

    .line 380
    .line 381
    check-cast p0, Ladnk;

    .line 382
    .line 383
    invoke-virtual {p0, v0, v1}, Ladnk;->g(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 384
    .line 385
    .line 386
    goto :goto_7

    .line 387
    :pswitch_c
    :try_start_d
    iget-object v0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 388
    .line 389
    sget-object v1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 390
    .line 391
    check-cast v0, Ljava/util/concurrent/CyclicBarrier;

    .line 392
    .line 393
    const-wide/16 v2, 0x3e8

    .line 394
    .line 395
    invoke-virtual {v0, v2, v3, v1}, Ljava/util/concurrent/CyclicBarrier;->await(JLjava/util/concurrent/TimeUnit;)I

    .line 396
    .line 397
    .line 398
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p0, Ljava/util/concurrent/CountDownLatch;

    .line 401
    .line 402
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->await()V
    :try_end_d
    .catch Ljava/util/concurrent/BrokenBarrierException; {:try_start_d .. :try_end_d} :catch_4
    .catch Ljava/util/concurrent/TimeoutException; {:try_start_d .. :try_end_d} :catch_4
    .catch Ljava/lang/InterruptedException; {:try_start_d .. :try_end_d} :catch_2

    .line 403
    .line 404
    .line 405
    goto :goto_7

    .line 406
    :catch_2
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 407
    .line 408
    .line 409
    move-result-object p0

    .line 410
    invoke-virtual {p0}, Ljava/lang/Thread;->interrupt()V

    .line 411
    .line 412
    .line 413
    goto :goto_7

    .line 414
    :pswitch_d
    iget-object v0, p0, Ladfo;->b:Ljava/lang/Object;

    .line 415
    .line 416
    iget-object p0, p0, Ladfo;->a:Ljava/lang/Object;

    .line 417
    .line 418
    sget-object v1, Lactx;->a:Lactx;

    .line 419
    .line 420
    check-cast v0, Ladcf;

    .line 421
    .line 422
    invoke-interface {p0, v0, v1}, Ladbr;->i(Ladcf;Ljava/lang/Object;)V

    .line 423
    .line 424
    .line 425
    goto :goto_7

    .line 426
    :goto_5
    :try_start_e
    move-object v1, p0

    .line 427
    check-cast v1, Laeep;

    .line 428
    .line 429
    iget-object v1, v1, Laeep;->a:Laefd;

    .line 430
    .line 431
    move-object v2, p0

    .line 432
    check-cast v2, Laeep;

    .line 433
    .line 434
    iget-object v2, v2, Laeep;->d:Laeer;

    .line 435
    .line 436
    check-cast v0, Lorg/chromium/net/UrlResponseInfo;

    .line 437
    .line 438
    invoke-virtual {v1, v2, v0}, Lorg/chromium/net/UrlRequest$Callback;->onCanceled(Lorg/chromium/net/UrlRequest;Lorg/chromium/net/UrlResponseInfo;)V
    :try_end_e
    .catch Ljava/lang/Exception; {:try_start_e .. :try_end_e} :catch_3

    .line 439
    .line 440
    .line 441
    goto :goto_6

    .line 442
    :catch_3
    move-exception v0

    .line 443
    move-object v1, p0

    .line 444
    check-cast v1, Laeep;

    .line 445
    .line 446
    iget-object v1, v1, Laeep;->d:Laeer;

    .line 447
    .line 448
    const-string v2, "onCanceled"

    .line 449
    .line 450
    invoke-virtual {v1, v2, v0}, Laeer;->i(Ljava/lang/String;Ljava/lang/Exception;)V

    .line 451
    .line 452
    .line 453
    :goto_6
    check-cast p0, Laeep;

    .line 454
    .line 455
    invoke-virtual {p0}, Laeep;->c()V

    .line 456
    .line 457
    .line 458
    iget-object p0, p0, Laeep;->d:Laeer;

    .line 459
    .line 460
    iget-object p0, p0, Laeer;->r:Laeee;

    .line 461
    .line 462
    invoke-virtual {p0}, Laeee;->a()V

    .line 463
    .line 464
    .line 465
    :catch_4
    :goto_7
    return-void

    .line 466
    nop

    .line 467
    :pswitch_data_0
    .packed-switch 0x0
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
