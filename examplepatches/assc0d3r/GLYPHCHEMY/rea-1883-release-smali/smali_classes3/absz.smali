.class public final Labsz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcej;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labsv;Leuh;I)V
    .locals 0

    .line 1
    iput p3, p0, Labsz;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Labsz;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Labtd;Landroid/content/Context;I)V
    .locals 0

    .line 13
    iput p3, p0, Labsz;->$cid:I

    iput-object p2, p0, Labsz;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Labsz;->$cid:I

    iput-object p1, p0, Labsz;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Class;)Lceh;
    .locals 1

    .line 1
    iget p0, p0, Labsz;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    invoke-static {p1}, Lcdv;->e(Ljava/lang/Class;)Lceh;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p1}, Lcdv;->e(Ljava/lang/Class;)Lceh;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p1}, Lcdv;->e(Ljava/lang/Class;)Lceh;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Class;Lcet;)Lceh;
    .locals 4

    .line 1
    iget v0, p0, Labsz;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_b

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    new-instance p1, Labtg;

    .line 9
    .line 10
    invoke-direct {p1, p2}, Labtg;-><init>(Lcet;)V

    .line 11
    .line 12
    .line 13
    sget-object v0, Labtq;->b:Lces;

    .line 14
    .line 15
    invoke-virtual {p2, v0}, Lcet;->a(Lces;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p2

    .line 19
    check-cast p2, Labts;

    .line 20
    .line 21
    iget-object p0, p0, Labsz;->a:Ljava/lang/Object;

    .line 22
    .line 23
    instance-of v0, p0, Labtw;

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    check-cast p0, Labtw;

    .line 28
    .line 29
    invoke-interface {p0}, Labtw;->a()Labtv;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Labsy;

    .line 34
    .line 35
    iget-object p0, p0, Labsy;->b:Labtv;

    .line 36
    .line 37
    invoke-interface {p0}, Labtv;->b()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const-class v0, Labtj;

    .line 42
    .line 43
    invoke-static {p0, v0}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Labtj;

    .line 48
    .line 49
    invoke-interface {p0}, Labtj;->b()Leug;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    iput-object p1, p0, Leug;->a:Labtg;

    .line 54
    .line 55
    if-nez p2, :cond_0

    .line 56
    .line 57
    sget-object p2, Labts;->a:Labts;

    .line 58
    .line 59
    :cond_0
    iput-object p2, p0, Leug;->b:Labts;

    .line 60
    .line 61
    iget-object p2, p0, Leug;->a:Labtg;

    .line 62
    .line 63
    const-class v0, Labtg;

    .line 64
    .line 65
    invoke-static {p2, v0}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 66
    .line 67
    .line 68
    iget-object p2, p0, Leug;->b:Labts;

    .line 69
    .line 70
    const-class v0, Labts;

    .line 71
    .line 72
    invoke-static {p2, v0}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 73
    .line 74
    .line 75
    iget-object p2, p0, Leug;->d:Leun;

    .line 76
    .line 77
    iget-object p0, p0, Leug;->c:Leuq;

    .line 78
    .line 79
    new-instance v0, Leup;

    .line 80
    .line 81
    invoke-direct {v0, p0, p2}, Leup;-><init>(Leuq;Leun;)V

    .line 82
    .line 83
    .line 84
    new-instance p0, Labtk;

    .line 85
    .line 86
    invoke-direct {p0, v0, p1}, Labtk;-><init>(Labsr;Labtg;)V

    .line 87
    .line 88
    .line 89
    return-object p0

    .line 90
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 91
    .line 92
    const-string p1, "ScreenRetainedComponent cannot be instantiated without a host"

    .line 93
    .line 94
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    throw p0

    .line 98
    :cond_2
    new-instance v0, Labsw;

    .line 99
    .line 100
    invoke-direct {v0}, Labsw;-><init>()V

    .line 101
    .line 102
    .line 103
    sget-object v1, Labtr;->b:Lces;

    .line 104
    .line 105
    invoke-virtual {p2, v1}, Lcet;->a(Lces;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    check-cast v1, Labtr;

    .line 110
    .line 111
    if-nez v1, :cond_3

    .line 112
    .line 113
    sget-object v1, Labtr;->a:Labtr;

    .line 114
    .line 115
    :cond_3
    sget-object v2, Labtq;->c:Lces;

    .line 116
    .line 117
    invoke-virtual {p2, v2}, Lcet;->a(Lces;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    check-cast v2, Labts;

    .line 122
    .line 123
    iget-object p0, p0, Labsz;->a:Ljava/lang/Object;

    .line 124
    .line 125
    invoke-static {p2}, Lcec;->a(Lcet;)Lcdy;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    check-cast p0, Leuh;

    .line 130
    .line 131
    iput-object v3, p0, Leuh;->a:Lcdy;

    .line 132
    .line 133
    iput-object v0, p0, Leuh;->b:Labsq;

    .line 134
    .line 135
    invoke-static {v1}, Lzws;->k(Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    iput-object v1, p0, Leuh;->c:Labtr;

    .line 139
    .line 140
    if-nez v2, :cond_4

    .line 141
    .line 142
    sget-object v2, Labts;->a:Labts;

    .line 143
    .line 144
    :cond_4
    iput-object v2, p0, Leuh;->d:Labts;

    .line 145
    .line 146
    iget-object v1, p0, Leuh;->a:Lcdy;

    .line 147
    .line 148
    const-class v2, Lcdy;

    .line 149
    .line 150
    invoke-static {v1, v2}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 151
    .line 152
    .line 153
    iget-object v1, p0, Leuh;->b:Labsq;

    .line 154
    .line 155
    const-class v2, Labsq;

    .line 156
    .line 157
    invoke-static {v1, v2}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 158
    .line 159
    .line 160
    iget-object v1, p0, Leuh;->c:Labtr;

    .line 161
    .line 162
    const-class v2, Labtr;

    .line 163
    .line 164
    invoke-static {v1, v2}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 165
    .line 166
    .line 167
    iget-object v1, p0, Leuh;->d:Labts;

    .line 168
    .line 169
    const-class v2, Labts;

    .line 170
    .line 171
    invoke-static {v1, v2}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 172
    .line 173
    .line 174
    iget-object v1, p0, Leuh;->e:Leuq;

    .line 175
    .line 176
    iget-object p0, p0, Leuh;->f:Leun;

    .line 177
    .line 178
    new-instance v2, Leur;

    .line 179
    .line 180
    invoke-direct {v2, v1, p0}, Leur;-><init>(Leuq;Leun;)V

    .line 181
    .line 182
    .line 183
    const-class p0, Labsu;

    .line 184
    .line 185
    invoke-static {v2, p0}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    check-cast v1, Labsu;

    .line 190
    .line 191
    invoke-interface {v1}, Labsu;->b()Ljava/util/Map;

    .line 192
    .line 193
    .line 194
    move-result-object v1

    .line 195
    invoke-interface {v1, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    check-cast v1, Lactd;

    .line 200
    .line 201
    sget-object v3, Labsv;->a:Lces;

    .line 202
    .line 203
    invoke-virtual {p2, v3}, Lcet;->a(Lces;)Ljava/lang/Object;

    .line 204
    .line 205
    .line 206
    move-result-object p2

    .line 207
    check-cast p2, Lacxs;

    .line 208
    .line 209
    invoke-static {v2, p0}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    check-cast p0, Labsu;

    .line 214
    .line 215
    invoke-interface {p0}, Labsu;->a()Ljava/util/Map;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    if-nez p0, :cond_7

    .line 224
    .line 225
    if-nez p2, :cond_6

    .line 226
    .line 227
    if-eqz v1, :cond_5

    .line 228
    .line 229
    invoke-interface {v1}, Lactd;->get()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    check-cast p0, Lceh;

    .line 234
    .line 235
    goto :goto_0

    .line 236
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 237
    .line 238
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    new-instance p2, Ljava/lang/StringBuilder;

    .line 243
    .line 244
    const-string v0, "Expected the @HiltViewModel-annotated class "

    .line 245
    .line 246
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 250
    .line 251
    .line 252
    const-string p1, " to be available in the multi-binding of @HiltViewModelMap but none was found."

    .line 253
    .line 254
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object p1

    .line 261
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 262
    .line 263
    .line 264
    throw p0

    .line 265
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 266
    .line 267
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 268
    .line 269
    .line 270
    move-result-object p1

    .line 271
    new-instance p2, Ljava/lang/StringBuilder;

    .line 272
    .line 273
    const-string v0, "Found creation callback but class "

    .line 274
    .line 275
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 279
    .line 280
    .line 281
    const-string p1, " does not have an assisted factory specified in @HiltViewModel."

    .line 282
    .line 283
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object p1

    .line 290
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 291
    .line 292
    .line 293
    throw p0

    .line 294
    :cond_7
    if-nez v1, :cond_a

    .line 295
    .line 296
    if-eqz p2, :cond_9

    .line 297
    .line 298
    invoke-interface {p2, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    check-cast p0, Lceh;

    .line 303
    .line 304
    :goto_0
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 305
    .line 306
    .line 307
    new-instance p1, Labst;

    .line 308
    .line 309
    invoke-direct {p1, v0}, Labst;-><init>(Labsw;)V

    .line 310
    .line 311
    .line 312
    iget-object p2, p0, Lceh;->h:Lcew;

    .line 313
    .line 314
    iget-boolean v0, p2, Lcew;->c:Z

    .line 315
    .line 316
    if-eqz v0, :cond_8

    .line 317
    .line 318
    invoke-static {p1}, Lcew;->a(Ljava/lang/AutoCloseable;)V

    .line 319
    .line 320
    .line 321
    return-object p0

    .line 322
    :cond_8
    iget-object v0, p2, Lcew;->d:Lbot;

    .line 323
    .line 324
    monitor-enter v0

    .line 325
    :try_start_0
    iget-object p2, p2, Lcew;->b:Ljava/util/Set;

    .line 326
    .line 327
    invoke-interface {p2, p1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 328
    .line 329
    .line 330
    monitor-exit v0

    .line 331
    goto :goto_1

    .line 332
    :catchall_0
    move-exception p0

    .line 333
    monitor-exit v0

    .line 334
    throw p0

    .line 335
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 336
    .line 337
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object p1

    .line 341
    new-instance p2, Ljava/lang/StringBuilder;

    .line 342
    .line 343
    const-string v0, "Found @HiltViewModel-annotated class "

    .line 344
    .line 345
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 346
    .line 347
    .line 348
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 349
    .line 350
    .line 351
    const-string p1, " using @AssistedInject but no creation callback was provided in CreationExtras."

    .line 352
    .line 353
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 354
    .line 355
    .line 356
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 357
    .line 358
    .line 359
    move-result-object p1

    .line 360
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    throw p0

    .line 364
    :cond_a
    new-instance p0, Ljava/lang/AssertionError;

    .line 365
    .line 366
    invoke-virtual {p1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object p1

    .line 370
    new-instance p2, Ljava/lang/StringBuilder;

    .line 371
    .line 372
    const-string v0, "Found the @HiltViewModel-annotated class "

    .line 373
    .line 374
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 375
    .line 376
    .line 377
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 378
    .line 379
    .line 380
    const-string p1, " in both the multi-bindings of @HiltViewModelMap and @HiltViewModelAssistedMap."

    .line 381
    .line 382
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 383
    .line 384
    .line 385
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 386
    .line 387
    .line 388
    move-result-object p1

    .line 389
    invoke-direct {p0, p1}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 390
    .line 391
    .line 392
    throw p0

    .line 393
    :cond_b
    new-instance p1, Labtg;

    .line 394
    .line 395
    invoke-direct {p1, p2}, Labtg;-><init>(Lcet;)V

    .line 396
    .line 397
    .line 398
    sget-object v0, Labtq;->a:Lces;

    .line 399
    .line 400
    invoke-virtual {p2, v0}, Lcet;->a(Lces;)Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object p2

    .line 404
    check-cast p2, Labts;

    .line 405
    .line 406
    iget-object p0, p0, Labsz;->a:Ljava/lang/Object;

    .line 407
    .line 408
    check-cast p0, Landroid/content/Context;

    .line 409
    .line 410
    const-class v0, Labta;

    .line 411
    .line 412
    invoke-static {p0, v0}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 413
    .line 414
    .line 415
    move-result-object p0

    .line 416
    check-cast p0, Labta;

    .line 417
    .line 418
    invoke-interface {p0}, Labta;->bn()Lpqu;

    .line 419
    .line 420
    .line 421
    move-result-object p0

    .line 422
    iput-object p1, p0, Lpqu;->b:Ljava/lang/Object;

    .line 423
    .line 424
    if-nez p2, :cond_c

    .line 425
    .line 426
    sget-object p2, Labts;->a:Labts;

    .line 427
    .line 428
    :cond_c
    iput-object p2, p0, Lpqu;->c:Ljava/lang/Object;

    .line 429
    .line 430
    iget-object p2, p0, Lpqu;->b:Ljava/lang/Object;

    .line 431
    .line 432
    const-class v0, Labtg;

    .line 433
    .line 434
    invoke-static {p2, v0}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 435
    .line 436
    .line 437
    iget-object p2, p0, Lpqu;->c:Ljava/lang/Object;

    .line 438
    .line 439
    const-class v0, Labts;

    .line 440
    .line 441
    invoke-static {p2, v0}, Lzws;->j(Ljava/lang/Object;Ljava/lang/Class;)V

    .line 442
    .line 443
    .line 444
    iget-object p0, p0, Lpqu;->a:Ljava/lang/Object;

    .line 445
    .line 446
    new-instance p2, Leun;

    .line 447
    .line 448
    check-cast p0, Leuq;

    .line 449
    .line 450
    invoke-direct {p2, p0}, Leun;-><init>(Leuq;)V

    .line 451
    .line 452
    .line 453
    new-instance p0, Labtb;

    .line 454
    .line 455
    invoke-direct {p0, p2, p1}, Labtb;-><init>(Leun;Labtg;)V

    .line 456
    .line 457
    .line 458
    :goto_1
    return-object p0
.end method

.method public final synthetic d(Laczr;Lcet;)Lceh;
    .locals 2

    .line 1
    iget v0, p0, Labsz;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    invoke-static {p0, p1, p2}, Lcdv;->d(Lcej;Laczr;Lcet;)Lceh;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p0, p1, p2}, Lcdv;->d(Lcej;Laczr;Lcet;)Lceh;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p0, p1, p2}, Lcdv;->d(Lcej;Laczr;Lcet;)Lceh;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method
