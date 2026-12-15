.class public final synthetic Lvqy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Labei;

.field public final synthetic b:Lvrb;

.field public final synthetic c:Ladnf;


# direct methods
.method public synthetic constructor <init>(Lvrb;Labei;Ladnf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvqy;->b:Lvrb;

    .line 5
    .line 6
    iput-object p2, p0, Lvqy;->a:Labei;

    .line 7
    .line 8
    iput-object p3, p0, Lvqy;->c:Ladnf;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget-object v1, p0, Lvqy;->b:Lvrb;

    .line 2
    .line 3
    invoke-virtual {v1}, Lvrb;->c()Lwph;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v1, v0}, Lvrb;->d(Lwph;)Labza;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    const-string p0, "NetworkCallerGrpc"

    .line 14
    .line 15
    const-string v0, "Could not get channel for recordEvent."

    .line 16
    .line 17
    invoke-static {p0, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    iget-object v3, p0, Lvqy;->c:Ladnf;

    .line 22
    .line 23
    iget-object p0, p0, Lvqy;->a:Labei;

    .line 24
    .line 25
    sget-object v4, Lvqo;->a:Lvqo;

    .line 26
    .line 27
    iget-boolean v4, v4, Lvqo;->b:Z

    .line 28
    .line 29
    if-eqz v4, :cond_6

    .line 30
    .line 31
    :try_start_0
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    invoke-static {}, Laawt;->a()Laawt;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    sget-object v6, Labur;->a:Labur;

    .line 40
    .line 41
    invoke-static {v6, v4, v5}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 42
    .line 43
    .line 44
    move-result-object v4

    .line 45
    check-cast v4, Labur;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 46
    .line 47
    if-eqz v0, :cond_3

    .line 48
    .line 49
    invoke-static {v2}, Labux;->a(Labza;)Labuw;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    new-instance v5, Lacdu;

    .line 54
    .line 55
    invoke-direct {v5, v0}, Lacdu;-><init>(Lwox;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2, v5}, Lacrs;->i(Laakh;)Lacrs;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Labuw;

    .line 63
    .line 64
    iget-object v2, v0, Lacrs;->a:Labza;

    .line 65
    .line 66
    sget-object v5, Labux;->c:Lacce;

    .line 67
    .line 68
    if-nez v5, :cond_2

    .line 69
    .line 70
    const-class v6, Labux;

    .line 71
    .line 72
    monitor-enter v6

    .line 73
    :try_start_1
    sget-object v5, Labux;->c:Lacce;

    .line 74
    .line 75
    if-nez v5, :cond_1

    .line 76
    .line 77
    invoke-static {}, Lacce;->c()Laccb;

    .line 78
    .line 79
    .line 80
    move-result-object v5

    .line 81
    sget-object v7, Laccd;->a:Laccd;

    .line 82
    .line 83
    iput-object v7, v5, Laccb;->c:Laccd;

    .line 84
    .line 85
    const-string v7, "google.internal.feedback.v1.SurveyService"

    .line 86
    .line 87
    const-string v8, "RecordEvent"

    .line 88
    .line 89
    invoke-static {v7, v8}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v7

    .line 93
    iput-object v7, v5, Laccb;->d:Ljava/lang/String;

    .line 94
    .line 95
    invoke-virtual {v5}, Laccb;->b()V

    .line 96
    .line 97
    .line 98
    sget-object v7, Labur;->a:Labur;

    .line 99
    .line 100
    sget-object v8, Lacro;->a:Laawt;

    .line 101
    .line 102
    new-instance v8, Lacrm;

    .line 103
    .line 104
    invoke-direct {v8, v7}, Lacrm;-><init>(Laayi;)V

    .line 105
    .line 106
    .line 107
    iput-object v8, v5, Laccb;->a:Laccc;

    .line 108
    .line 109
    sget-object v7, Labus;->a:Labus;

    .line 110
    .line 111
    new-instance v8, Lacrm;

    .line 112
    .line 113
    invoke-direct {v8, v7}, Lacrm;-><init>(Laayi;)V

    .line 114
    .line 115
    .line 116
    iput-object v8, v5, Laccb;->b:Laccc;

    .line 117
    .line 118
    invoke-virtual {v5}, Laccb;->a()Lacce;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    sput-object v5, Labux;->c:Lacce;

    .line 123
    .line 124
    :cond_1
    monitor-exit v6

    .line 125
    goto :goto_1

    .line 126
    :goto_0
    monitor-exit v6
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 127
    throw p0

    .line 128
    :catchall_0
    move-exception v0

    .line 129
    move-object p0, v0

    .line 130
    goto :goto_0

    .line 131
    :cond_2
    :goto_1
    iget-object v0, v0, Lacrs;->b:Labyz;

    .line 132
    .line 133
    invoke-virtual {v2, v5, v0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    invoke-static {v0, v4}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    goto :goto_4

    .line 142
    :cond_3
    invoke-static {v2}, Labux;->a(Labza;)Labuw;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    iget-object v2, v0, Lacrs;->a:Labza;

    .line 147
    .line 148
    sget-object v5, Labux;->d:Lacce;

    .line 149
    .line 150
    if-nez v5, :cond_5

    .line 151
    .line 152
    const-class v6, Labux;

    .line 153
    .line 154
    monitor-enter v6

    .line 155
    :try_start_2
    sget-object v5, Labux;->d:Lacce;

    .line 156
    .line 157
    if-nez v5, :cond_4

    .line 158
    .line 159
    invoke-static {}, Lacce;->c()Laccb;

    .line 160
    .line 161
    .line 162
    move-result-object v5

    .line 163
    sget-object v7, Laccd;->a:Laccd;

    .line 164
    .line 165
    iput-object v7, v5, Laccb;->c:Laccd;

    .line 166
    .line 167
    const-string v7, "google.internal.feedback.v1.SurveyService"

    .line 168
    .line 169
    const-string v8, "RecordEventAnonymous"

    .line 170
    .line 171
    invoke-static {v7, v8}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v7

    .line 175
    iput-object v7, v5, Laccb;->d:Ljava/lang/String;

    .line 176
    .line 177
    invoke-virtual {v5}, Laccb;->b()V

    .line 178
    .line 179
    .line 180
    sget-object v7, Labur;->a:Labur;

    .line 181
    .line 182
    sget-object v8, Lacro;->a:Laawt;

    .line 183
    .line 184
    new-instance v8, Lacrm;

    .line 185
    .line 186
    invoke-direct {v8, v7}, Lacrm;-><init>(Laayi;)V

    .line 187
    .line 188
    .line 189
    iput-object v8, v5, Laccb;->a:Laccc;

    .line 190
    .line 191
    sget-object v7, Labus;->a:Labus;

    .line 192
    .line 193
    new-instance v8, Lacrm;

    .line 194
    .line 195
    invoke-direct {v8, v7}, Lacrm;-><init>(Laayi;)V

    .line 196
    .line 197
    .line 198
    iput-object v8, v5, Laccb;->b:Laccc;

    .line 199
    .line 200
    invoke-virtual {v5}, Laccb;->a()Lacce;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    sput-object v5, Labux;->d:Lacce;

    .line 205
    .line 206
    :cond_4
    monitor-exit v6

    .line 207
    goto :goto_3

    .line 208
    :goto_2
    monitor-exit v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 209
    throw p0

    .line 210
    :catchall_1
    move-exception v0

    .line 211
    move-object p0, v0

    .line 212
    goto :goto_2

    .line 213
    :cond_5
    :goto_3
    iget-object v0, v0, Lacrs;->b:Labyz;

    .line 214
    .line 215
    invoke-virtual {v2, v5, v0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    invoke-static {v0, v4}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    :goto_4
    move-object v6, v0

    .line 224
    new-instance v0, Lovn;

    .line 225
    .line 226
    const/4 v4, 0x5

    .line 227
    const/4 v5, 0x0

    .line 228
    move-object v2, p0

    .line 229
    invoke-direct/range {v0 .. v5}, Lovn;-><init>(Lvrb;Labei;Ladnf;I[B)V

    .line 230
    .line 231
    .line 232
    invoke-static {}, Lvqx;->a()Ljava/util/concurrent/Executor;

    .line 233
    .line 234
    .line 235
    move-result-object p0

    .line 236
    invoke-static {v6, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 237
    .line 238
    .line 239
    return-void

    .line 240
    :catch_0
    move-exception v0

    .line 241
    move-object p0, v0

    .line 242
    const-string v0, "NetworkCallerGrpc"

    .line 243
    .line 244
    const-string v1, "Failed to convert scone record event request to feedback1p."

    .line 245
    .line 246
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 247
    .line 248
    .line 249
    return-void

    .line 250
    :cond_6
    if-eqz v0, :cond_9

    .line 251
    .line 252
    invoke-static {v2}, Labgk;->a(Labza;)Labgj;

    .line 253
    .line 254
    .line 255
    move-result-object v2

    .line 256
    new-instance v4, Lacdu;

    .line 257
    .line 258
    invoke-direct {v4, v0}, Lacdu;-><init>(Lwox;)V

    .line 259
    .line 260
    .line 261
    invoke-virtual {v2, v4}, Lacrs;->i(Laakh;)Lacrs;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    check-cast v0, Labgj;

    .line 266
    .line 267
    iget-object v2, v0, Lacrs;->a:Labza;

    .line 268
    .line 269
    sget-object v4, Labgk;->c:Lacce;

    .line 270
    .line 271
    if-nez v4, :cond_8

    .line 272
    .line 273
    const-class v5, Labgk;

    .line 274
    .line 275
    monitor-enter v5

    .line 276
    :try_start_3
    sget-object v4, Labgk;->c:Lacce;

    .line 277
    .line 278
    if-nez v4, :cond_7

    .line 279
    .line 280
    invoke-static {}, Lacce;->c()Laccb;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    sget-object v6, Laccd;->a:Laccd;

    .line 285
    .line 286
    iput-object v6, v4, Laccb;->c:Laccd;

    .line 287
    .line 288
    const-string v6, "scone.v1.SurveyService"

    .line 289
    .line 290
    const-string v7, "RecordEvent"

    .line 291
    .line 292
    invoke-static {v6, v7}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v6

    .line 296
    iput-object v6, v4, Laccb;->d:Ljava/lang/String;

    .line 297
    .line 298
    invoke-virtual {v4}, Laccb;->b()V

    .line 299
    .line 300
    .line 301
    sget-object v6, Labei;->a:Labei;

    .line 302
    .line 303
    sget-object v7, Lacro;->a:Laawt;

    .line 304
    .line 305
    new-instance v7, Lacrm;

    .line 306
    .line 307
    invoke-direct {v7, v6}, Lacrm;-><init>(Laayi;)V

    .line 308
    .line 309
    .line 310
    iput-object v7, v4, Laccb;->a:Laccc;

    .line 311
    .line 312
    sget-object v6, Labej;->a:Labej;

    .line 313
    .line 314
    new-instance v7, Lacrm;

    .line 315
    .line 316
    invoke-direct {v7, v6}, Lacrm;-><init>(Laayi;)V

    .line 317
    .line 318
    .line 319
    iput-object v7, v4, Laccb;->b:Laccc;

    .line 320
    .line 321
    invoke-virtual {v4}, Laccb;->a()Lacce;

    .line 322
    .line 323
    .line 324
    move-result-object v4

    .line 325
    sput-object v4, Labgk;->c:Lacce;

    .line 326
    .line 327
    :cond_7
    monitor-exit v5

    .line 328
    goto :goto_6

    .line 329
    :goto_5
    monitor-exit v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 330
    throw p0

    .line 331
    :catchall_2
    move-exception v0

    .line 332
    move-object p0, v0

    .line 333
    goto :goto_5

    .line 334
    :cond_8
    :goto_6
    iget-object v0, v0, Lacrs;->b:Labyz;

    .line 335
    .line 336
    invoke-virtual {v2, v4, v0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 337
    .line 338
    .line 339
    move-result-object v0

    .line 340
    invoke-static {v0, p0}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    goto :goto_9

    .line 345
    :cond_9
    invoke-static {v2}, Labgk;->a(Labza;)Labgj;

    .line 346
    .line 347
    .line 348
    move-result-object v0

    .line 349
    iget-object v2, v0, Lacrs;->a:Labza;

    .line 350
    .line 351
    sget-object v4, Labgk;->d:Lacce;

    .line 352
    .line 353
    if-nez v4, :cond_b

    .line 354
    .line 355
    const-class v5, Labgk;

    .line 356
    .line 357
    monitor-enter v5

    .line 358
    :try_start_4
    sget-object v4, Labgk;->d:Lacce;

    .line 359
    .line 360
    if-nez v4, :cond_a

    .line 361
    .line 362
    invoke-static {}, Lacce;->c()Laccb;

    .line 363
    .line 364
    .line 365
    move-result-object v4

    .line 366
    sget-object v6, Laccd;->a:Laccd;

    .line 367
    .line 368
    iput-object v6, v4, Laccb;->c:Laccd;

    .line 369
    .line 370
    const-string v6, "scone.v1.SurveyService"

    .line 371
    .line 372
    const-string v7, "RecordEventAnonymous"

    .line 373
    .line 374
    invoke-static {v6, v7}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 375
    .line 376
    .line 377
    move-result-object v6

    .line 378
    iput-object v6, v4, Laccb;->d:Ljava/lang/String;

    .line 379
    .line 380
    invoke-virtual {v4}, Laccb;->b()V

    .line 381
    .line 382
    .line 383
    sget-object v6, Labei;->a:Labei;

    .line 384
    .line 385
    sget-object v7, Lacro;->a:Laawt;

    .line 386
    .line 387
    new-instance v7, Lacrm;

    .line 388
    .line 389
    invoke-direct {v7, v6}, Lacrm;-><init>(Laayi;)V

    .line 390
    .line 391
    .line 392
    iput-object v7, v4, Laccb;->a:Laccc;

    .line 393
    .line 394
    sget-object v6, Labej;->a:Labej;

    .line 395
    .line 396
    new-instance v7, Lacrm;

    .line 397
    .line 398
    invoke-direct {v7, v6}, Lacrm;-><init>(Laayi;)V

    .line 399
    .line 400
    .line 401
    iput-object v7, v4, Laccb;->b:Laccc;

    .line 402
    .line 403
    invoke-virtual {v4}, Laccb;->a()Lacce;

    .line 404
    .line 405
    .line 406
    move-result-object v4

    .line 407
    sput-object v4, Labgk;->d:Lacce;

    .line 408
    .line 409
    :cond_a
    monitor-exit v5

    .line 410
    goto :goto_8

    .line 411
    :goto_7
    monitor-exit v5
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 412
    throw p0

    .line 413
    :catchall_3
    move-exception v0

    .line 414
    move-object p0, v0

    .line 415
    goto :goto_7

    .line 416
    :cond_b
    :goto_8
    iget-object v0, v0, Lacrs;->b:Labyz;

    .line 417
    .line 418
    invoke-virtual {v2, v4, v0}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 419
    .line 420
    .line 421
    move-result-object v0

    .line 422
    invoke-static {v0, p0}, Lacrz;->a(Lzwz;Ljava/lang/Object;)Lycb;

    .line 423
    .line 424
    .line 425
    move-result-object v0

    .line 426
    :goto_9
    new-instance v2, Lovn;

    .line 427
    .line 428
    const/4 v4, 0x4

    .line 429
    invoke-direct {v2, v1, p0, v3, v4}, Lovn;-><init>(Lvrb;Labei;Ladnf;I)V

    .line 430
    .line 431
    .line 432
    invoke-static {}, Lvqx;->a()Ljava/util/concurrent/Executor;

    .line 433
    .line 434
    .line 435
    move-result-object p0

    .line 436
    invoke-static {v0, v2, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 437
    .line 438
    .line 439
    return-void
.end method
