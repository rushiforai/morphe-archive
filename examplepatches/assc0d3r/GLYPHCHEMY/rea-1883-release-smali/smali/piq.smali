.class public final Lpiq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lphq;
.implements Lphw;
.implements Lobz;
.implements Lpiv;
.implements Lpic;


# static fields
.field public static final a:Lxhg;

.field private static final ab:[Lskw;

.field private static final ac:Lxai;

.field private static final ad:Lskw;

.field private static volatile ae:Lpiq;

.field public static final b:Lqpc;

.field public static final c:Lqpc;

.field public static final d:Lqpc;

.field public static final e:Lomh;

.field public static volatile f:Lyce;


# instance fields
.field public A:Lqpd;

.field public B:Lqpd;

.field public volatile C:Lpiw;

.field public D:Lpio;

.field public E:Z

.field public final F:Ljava/util/concurrent/atomic/AtomicReference;

.field public final G:Lazo;

.field public H:Lwsj;

.field public I:Lpho;

.field public J:Lpib;

.field public K:Lwyx;

.field public L:Z

.field public M:Z

.field public volatile N:Lwyx;

.field public O:Lycb;

.field public P:[Lskw;

.field public Q:Lycb;

.field public final R:Lphc;

.field public S:Lomf;

.field public volatile T:Lxaf;

.field public U:Lomf;

.field public final V:Landroid/content/BroadcastReceiver;

.field public final W:Luci;

.field public X:Lvpd;

.field public volatile Y:Ljcv;

.field public Z:Llhc;

.field public aa:Lrig;

.field private volatile af:Ljava/lang/ref/WeakReference;

.field private final ag:Ljava/util/concurrent/atomic/AtomicReference;

.field private final ah:Ljava/util/concurrent/Executor;

.field public final g:Ljava/util/concurrent/CopyOnWriteArrayList;

.field public final h:Lazo;

.field public final i:Lbar;

.field public final j:Lphk;

.field public final k:Landroid/content/Context;

.field public final l:Lqhw;

.field public final m:Lqzm;

.field public final n:Lpid;

.field public final o:Ljava/util/Set;

.field public final p:Ljava/util/Set;

.field public q:Z

.field public r:Lycb;

.field public final s:Lnhp;

.field public t:Z

.field public volatile u:Z

.field public volatile v:Lphv;

.field public volatile w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

.field public volatile x:Lnxw;

.field public volatile y:Z

.field public z:Z


# direct methods
.method static constructor <clinit>()V
    .locals 11

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lpiq;->a:Lxhg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    new-array v0, v0, [Lskw;

    .line 11
    .line 12
    sput-object v0, Lpiq;->ab:[Lskw;

    .line 13
    .line 14
    new-instance v0, Lxag;

    .line 15
    .line 16
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    const-string v3, "ar"

    .line 25
    .line 26
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    new-instance v4, Lpix;

    .line 31
    .line 32
    const-string v5, "arabic"

    .line 33
    .line 34
    invoke-direct {v4, v3, v5}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    const/4 v2, 0x2

    .line 41
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    const-string v3, "fr-BE"

    .line 46
    .line 47
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    new-instance v4, Lpix;

    .line 52
    .line 53
    const-string v5, "azerty"

    .line 54
    .line 55
    invoke-direct {v4, v3, v5}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    const/4 v2, 0x3

    .line 62
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    const-string v3, "en-CA"

    .line 67
    .line 68
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    new-instance v4, Lpix;

    .line 73
    .line 74
    const-string v6, "qwerty"

    .line 75
    .line 76
    invoke-direct {v4, v3, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    const-string v3, "fr-CA"

    .line 83
    .line 84
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    new-instance v7, Lpix;

    .line 89
    .line 90
    invoke-direct {v7, v4, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v0, v2, v7}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    const/4 v2, 0x4

    .line 97
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 102
    .line 103
    .line 104
    move-result-object v3

    .line 105
    new-instance v4, Lpix;

    .line 106
    .line 107
    invoke-direct {v4, v3, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    const/4 v2, 0x5

    .line 114
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object v2

    .line 118
    const-string v3, "cs"

    .line 119
    .line 120
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    new-instance v4, Lpix;

    .line 125
    .line 126
    const-string v7, "qwertz"

    .line 127
    .line 128
    invoke-direct {v4, v3, v7}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    const/4 v2, 0x6

    .line 135
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    const-string v3, "da"

    .line 140
    .line 141
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 142
    .line 143
    .line 144
    move-result-object v3

    .line 145
    new-instance v4, Lpix;

    .line 146
    .line 147
    const-string v8, "nordic"

    .line 148
    .line 149
    invoke-direct {v4, v3, v8}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    const/4 v2, 0x7

    .line 156
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    const-string v3, "fi"

    .line 161
    .line 162
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 163
    .line 164
    .line 165
    move-result-object v3

    .line 166
    new-instance v4, Lpix;

    .line 167
    .line 168
    invoke-direct {v4, v3, v8}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    const/16 v2, 0x8

    .line 175
    .line 176
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    const-string v3, "fr"

    .line 181
    .line 182
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    new-instance v4, Lpix;

    .line 187
    .line 188
    invoke-direct {v4, v3, v5}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    const/16 v2, 0x9

    .line 195
    .line 196
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 197
    .line 198
    .line 199
    move-result-object v2

    .line 200
    const-string v3, "de"

    .line 201
    .line 202
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 203
    .line 204
    .line 205
    move-result-object v3

    .line 206
    new-instance v4, Lpix;

    .line 207
    .line 208
    invoke-direct {v4, v3, v7}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    const/16 v2, 0xa

    .line 215
    .line 216
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    const-string v3, "el"

    .line 221
    .line 222
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 223
    .line 224
    .line 225
    move-result-object v3

    .line 226
    new-instance v4, Lpix;

    .line 227
    .line 228
    const-string v5, "greek"

    .line 229
    .line 230
    invoke-direct {v4, v3, v5}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    const/16 v2, 0xb

    .line 237
    .line 238
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 239
    .line 240
    .line 241
    move-result-object v2

    .line 242
    const-string v3, "iw"

    .line 243
    .line 244
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 245
    .line 246
    .line 247
    move-result-object v3

    .line 248
    new-instance v4, Lpix;

    .line 249
    .line 250
    const-string v5, "hebrew"

    .line 251
    .line 252
    invoke-direct {v4, v3, v5}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 256
    .line 257
    .line 258
    const/16 v2, 0xc

    .line 259
    .line 260
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 261
    .line 262
    .line 263
    move-result-object v2

    .line 264
    const-string v3, "hu"

    .line 265
    .line 266
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 267
    .line 268
    .line 269
    move-result-object v3

    .line 270
    new-instance v4, Lpix;

    .line 271
    .line 272
    const-string v5, "hungarian"

    .line 273
    .line 274
    invoke-direct {v4, v3, v5}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 278
    .line 279
    .line 280
    const/16 v2, 0xd

    .line 281
    .line 282
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 283
    .line 284
    .line 285
    move-result-object v2

    .line 286
    const-string v3, "en-US"

    .line 287
    .line 288
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 289
    .line 290
    .line 291
    move-result-object v4

    .line 292
    new-instance v5, Lpix;

    .line 293
    .line 294
    invoke-direct {v5, v4, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 298
    .line 299
    .line 300
    const/16 v2, 0xe

    .line 301
    .line 302
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 303
    .line 304
    .line 305
    move-result-object v2

    .line 306
    const-string v4, "it"

    .line 307
    .line 308
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 309
    .line 310
    .line 311
    move-result-object v4

    .line 312
    new-instance v5, Lpix;

    .line 313
    .line 314
    invoke-direct {v5, v4, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 318
    .line 319
    .line 320
    const/16 v2, 0xf

    .line 321
    .line 322
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    const-string v4, "ja-JP"

    .line 327
    .line 328
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 329
    .line 330
    .line 331
    move-result-object v4

    .line 332
    new-instance v5, Lpix;

    .line 333
    .line 334
    const-string v9, "japanese_qwerty"

    .line 335
    .line 336
    invoke-direct {v5, v4, v9}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 340
    .line 341
    .line 342
    const/16 v2, 0x10

    .line 343
    .line 344
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 345
    .line 346
    .line 347
    move-result-object v2

    .line 348
    const-string v4, "ko"

    .line 349
    .line 350
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 351
    .line 352
    .line 353
    move-result-object v4

    .line 354
    new-instance v5, Lpix;

    .line 355
    .line 356
    const-string v9, "korean_two_bulsik"

    .line 357
    .line 358
    invoke-direct {v5, v4, v9}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 362
    .line 363
    .line 364
    const/16 v2, 0x11

    .line 365
    .line 366
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 367
    .line 368
    .line 369
    move-result-object v2

    .line 370
    const-string v4, "es-419"

    .line 371
    .line 372
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 373
    .line 374
    .line 375
    move-result-object v4

    .line 376
    new-instance v5, Lpix;

    .line 377
    .line 378
    const-string v9, "spanish"

    .line 379
    .line 380
    invoke-direct {v5, v4, v9}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 381
    .line 382
    .line 383
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 384
    .line 385
    .line 386
    const/16 v2, 0x12

    .line 387
    .line 388
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 389
    .line 390
    .line 391
    move-result-object v2

    .line 392
    const-string v4, "nl"

    .line 393
    .line 394
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 395
    .line 396
    .line 397
    move-result-object v4

    .line 398
    new-instance v5, Lpix;

    .line 399
    .line 400
    invoke-direct {v5, v4, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 401
    .line 402
    .line 403
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 404
    .line 405
    .line 406
    const/16 v2, 0x13

    .line 407
    .line 408
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 409
    .line 410
    .line 411
    move-result-object v2

    .line 412
    const-string v4, "nb"

    .line 413
    .line 414
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 415
    .line 416
    .line 417
    move-result-object v4

    .line 418
    new-instance v5, Lpix;

    .line 419
    .line 420
    invoke-direct {v5, v4, v8}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 424
    .line 425
    .line 426
    const/16 v2, 0x14

    .line 427
    .line 428
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 429
    .line 430
    .line 431
    move-result-object v2

    .line 432
    const-string v4, "fa"

    .line 433
    .line 434
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 435
    .line 436
    .line 437
    move-result-object v4

    .line 438
    new-instance v5, Lpix;

    .line 439
    .line 440
    const-string v10, "persian"

    .line 441
    .line 442
    invoke-direct {v5, v4, v10}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 446
    .line 447
    .line 448
    const/16 v2, 0x15

    .line 449
    .line 450
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 451
    .line 452
    .line 453
    move-result-object v2

    .line 454
    const-string v4, "pl"

    .line 455
    .line 456
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 457
    .line 458
    .line 459
    move-result-object v4

    .line 460
    new-instance v5, Lpix;

    .line 461
    .line 462
    invoke-direct {v5, v4, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 463
    .line 464
    .line 465
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 466
    .line 467
    .line 468
    const/16 v2, 0x16

    .line 469
    .line 470
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 471
    .line 472
    .line 473
    move-result-object v2

    .line 474
    const-string v4, "pt-PT"

    .line 475
    .line 476
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 477
    .line 478
    .line 479
    move-result-object v4

    .line 480
    new-instance v5, Lpix;

    .line 481
    .line 482
    invoke-direct {v5, v4, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 483
    .line 484
    .line 485
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 486
    .line 487
    .line 488
    const/16 v2, 0x17

    .line 489
    .line 490
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 491
    .line 492
    .line 493
    move-result-object v2

    .line 494
    const-string v4, "ru"

    .line 495
    .line 496
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 497
    .line 498
    .line 499
    move-result-object v4

    .line 500
    new-instance v5, Lpix;

    .line 501
    .line 502
    const-string v10, "russian"

    .line 503
    .line 504
    invoke-direct {v5, v4, v10}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 505
    .line 506
    .line 507
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 508
    .line 509
    .line 510
    const/16 v2, 0x18

    .line 511
    .line 512
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 513
    .line 514
    .line 515
    move-result-object v2

    .line 516
    const-string v4, "sk"

    .line 517
    .line 518
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 519
    .line 520
    .line 521
    move-result-object v4

    .line 522
    new-instance v5, Lpix;

    .line 523
    .line 524
    invoke-direct {v5, v4, v7}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 525
    .line 526
    .line 527
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 528
    .line 529
    .line 530
    const/16 v2, 0x19

    .line 531
    .line 532
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 533
    .line 534
    .line 535
    move-result-object v2

    .line 536
    const-string v4, "es-ES"

    .line 537
    .line 538
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 539
    .line 540
    .line 541
    move-result-object v4

    .line 542
    new-instance v5, Lpix;

    .line 543
    .line 544
    invoke-direct {v5, v4, v9}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 548
    .line 549
    .line 550
    const/16 v2, 0x1a

    .line 551
    .line 552
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 553
    .line 554
    .line 555
    move-result-object v2

    .line 556
    const-string v4, "sv"

    .line 557
    .line 558
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 559
    .line 560
    .line 561
    move-result-object v4

    .line 562
    new-instance v5, Lpix;

    .line 563
    .line 564
    invoke-direct {v5, v4, v8}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 565
    .line 566
    .line 567
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 568
    .line 569
    .line 570
    const/16 v2, 0x1b

    .line 571
    .line 572
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 573
    .line 574
    .line 575
    move-result-object v2

    .line 576
    const-string v4, "fr-CH"

    .line 577
    .line 578
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 579
    .line 580
    .line 581
    move-result-object v4

    .line 582
    new-instance v5, Lpix;

    .line 583
    .line 584
    const-string v7, "swiss"

    .line 585
    .line 586
    invoke-direct {v5, v4, v7}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 587
    .line 588
    .line 589
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 590
    .line 591
    .line 592
    const/16 v2, 0x1c

    .line 593
    .line 594
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 595
    .line 596
    .line 597
    move-result-object v2

    .line 598
    const-string v4, "de-CH"

    .line 599
    .line 600
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 601
    .line 602
    .line 603
    move-result-object v5

    .line 604
    new-instance v8, Lpix;

    .line 605
    .line 606
    invoke-direct {v8, v5, v7}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 607
    .line 608
    .line 609
    invoke-virtual {v0, v2, v8}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 610
    .line 611
    .line 612
    const/16 v2, 0x1d

    .line 613
    .line 614
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 615
    .line 616
    .line 617
    move-result-object v2

    .line 618
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 619
    .line 620
    .line 621
    move-result-object v4

    .line 622
    new-instance v5, Lpix;

    .line 623
    .line 624
    invoke-direct {v5, v4, v7}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 625
    .line 626
    .line 627
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 628
    .line 629
    .line 630
    const/16 v2, 0x1e

    .line 631
    .line 632
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 633
    .line 634
    .line 635
    move-result-object v2

    .line 636
    const-string v4, "zh-TW"

    .line 637
    .line 638
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 639
    .line 640
    .line 641
    move-result-object v4

    .line 642
    new-instance v5, Lpix;

    .line 643
    .line 644
    const-string v7, "zhuyin"

    .line 645
    .line 646
    invoke-direct {v5, v4, v7}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 647
    .line 648
    .line 649
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 650
    .line 651
    .line 652
    const/16 v2, 0x1f

    .line 653
    .line 654
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 655
    .line 656
    .line 657
    move-result-object v2

    .line 658
    const-string v4, "tr"

    .line 659
    .line 660
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 661
    .line 662
    .line 663
    move-result-object v5

    .line 664
    new-instance v7, Lpix;

    .line 665
    .line 666
    const-string v8, "turkish_q"

    .line 667
    .line 668
    invoke-direct {v7, v5, v8}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 669
    .line 670
    .line 671
    invoke-virtual {v0, v2, v7}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 672
    .line 673
    .line 674
    const/16 v2, 0x20

    .line 675
    .line 676
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 677
    .line 678
    .line 679
    move-result-object v2

    .line 680
    const-string v5, "en-GB"

    .line 681
    .line 682
    invoke-static {v5}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 683
    .line 684
    .line 685
    move-result-object v5

    .line 686
    new-instance v7, Lpix;

    .line 687
    .line 688
    invoke-direct {v7, v5, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 689
    .line 690
    .line 691
    invoke-virtual {v0, v2, v7}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 692
    .line 693
    .line 694
    const/16 v2, 0x21

    .line 695
    .line 696
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 697
    .line 698
    .line 699
    move-result-object v2

    .line 700
    invoke-static {v3}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 701
    .line 702
    .line 703
    move-result-object v3

    .line 704
    new-instance v5, Lpix;

    .line 705
    .line 706
    invoke-direct {v5, v3, v6}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 707
    .line 708
    .line 709
    invoke-virtual {v0, v2, v5}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 710
    .line 711
    .line 712
    const/16 v2, 0x23

    .line 713
    .line 714
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 715
    .line 716
    .line 717
    move-result-object v2

    .line 718
    invoke-static {v4}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 719
    .line 720
    .line 721
    move-result-object v3

    .line 722
    new-instance v4, Lpix;

    .line 723
    .line 724
    const-string v5, "turkish_f"

    .line 725
    .line 726
    invoke-direct {v4, v3, v5}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 727
    .line 728
    .line 729
    invoke-virtual {v0, v2, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 730
    .line 731
    .line 732
    invoke-virtual {v0}, Lxag;->a()Lxai;

    .line 733
    .line 734
    .line 735
    move-result-object v0

    .line 736
    sput-object v0, Lpiq;->ac:Lxai;

    .line 737
    .line 738
    new-instance v0, Lpip;

    .line 739
    .line 740
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 741
    .line 742
    .line 743
    sput-object v0, Lpiq;->b:Lqpc;

    .line 744
    .line 745
    new-instance v2, Lpin;

    .line 746
    .line 747
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 748
    .line 749
    .line 750
    sput-object v2, Lpiq;->c:Lqpc;

    .line 751
    .line 752
    new-instance v3, Lpim;

    .line 753
    .line 754
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 755
    .line 756
    .line 757
    sput-object v3, Lpiq;->d:Lqpc;

    .line 758
    .line 759
    const-string v4, "InputMethodEntryManager_UserUnlocked"

    .line 760
    .line 761
    invoke-static {v4, v0}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 762
    .line 763
    .line 764
    const-string v0, "InputMethodEntryManager_Initialized"

    .line 765
    .line 766
    invoke-static {v0, v2}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 767
    .line 768
    .line 769
    const-string v0, "InputMethodEntryManager_ImeListLoaded"

    .line 770
    .line 771
    invoke-static {v0, v3}, Lqpg;->e(Ljava/lang/String;Lqpc;)V

    .line 772
    .line 773
    .line 774
    const-string v0, "notify_current_input_method_entry_on_context_changed"

    .line 775
    .line 776
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 777
    .line 778
    .line 779
    move-result-object v0

    .line 780
    sput-object v0, Lpiq;->e:Lomh;

    .line 781
    .line 782
    const-string v0, "zz"

    .line 783
    .line 784
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 785
    .line 786
    .line 787
    move-result-object v0

    .line 788
    sput-object v0, Lpiq;->ad:Lskw;

    .line 789
    .line 790
    const/4 v0, 0x0

    .line 791
    sput-object v0, Lpiq;->f:Lyce;

    .line 792
    .line 793
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    sget v0, Lqht;->a:I

    .line 2
    .line 3
    sget-object v0, Lqhw;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lqhw;

    .line 10
    .line 11
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-virtual {v2}, Lnqa;->f()Lycf;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 24
    .line 25
    .line 26
    new-instance v3, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 27
    .line 28
    invoke-direct {v3}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object v3, p0, Lpiq;->g:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 32
    .line 33
    new-instance v3, Lazo;

    .line 34
    .line 35
    invoke-direct {v3}, Lazo;-><init>()V

    .line 36
    .line 37
    .line 38
    iput-object v3, p0, Lpiq;->h:Lazo;

    .line 39
    .line 40
    new-instance v3, Lbar;

    .line 41
    .line 42
    const/4 v4, 0x0

    .line 43
    invoke-direct {v3, v4}, Lbar;-><init>(I)V

    .line 44
    .line 45
    .line 46
    iput-object v3, p0, Lpiq;->i:Lbar;

    .line 47
    .line 48
    new-instance v3, Lphk;

    .line 49
    .line 50
    invoke-direct {v3}, Lphk;-><init>()V

    .line 51
    .line 52
    .line 53
    iput-object v3, p0, Lpiq;->j:Lphk;

    .line 54
    .line 55
    new-instance v3, Lazq;

    .line 56
    .line 57
    invoke-direct {v3, v4}, Lazq;-><init>(I)V

    .line 58
    .line 59
    .line 60
    iput-object v3, p0, Lpiq;->o:Ljava/util/Set;

    .line 61
    .line 62
    new-instance v3, Lazq;

    .line 63
    .line 64
    invoke-direct {v3, v4}, Lazq;-><init>(I)V

    .line 65
    .line 66
    .line 67
    iput-object v3, p0, Lpiq;->p:Ljava/util/Set;

    .line 68
    .line 69
    iput-boolean v4, p0, Lpiq;->q:Z

    .line 70
    .line 71
    new-instance v3, Lpih;

    .line 72
    .line 73
    invoke-direct {v3, p0}, Lpih;-><init>(Lpiq;)V

    .line 74
    .line 75
    .line 76
    iput-object v3, p0, Lpiq;->s:Lnhp;

    .line 77
    .line 78
    new-instance v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 79
    .line 80
    invoke-direct {v3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 81
    .line 82
    .line 83
    iput-object v3, p0, Lpiq;->F:Ljava/util/concurrent/atomic/AtomicReference;

    .line 84
    .line 85
    new-instance v3, Lazo;

    .line 86
    .line 87
    invoke-direct {v3}, Lazo;-><init>()V

    .line 88
    .line 89
    .line 90
    iput-object v3, p0, Lpiq;->G:Lazo;

    .line 91
    .line 92
    const/4 v3, 0x0

    .line 93
    iput-object v3, p0, Lpiq;->I:Lpho;

    .line 94
    .line 95
    iput-object v3, p0, Lpiq;->J:Lpib;

    .line 96
    .line 97
    sget-object v3, Lpiq;->ab:[Lskw;

    .line 98
    .line 99
    iput-object v3, p0, Lpiq;->P:[Lskw;

    .line 100
    .line 101
    new-instance v3, Ljava/util/concurrent/atomic/AtomicReference;

    .line 102
    .line 103
    invoke-direct {v3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 104
    .line 105
    .line 106
    iput-object v3, p0, Lpiq;->ag:Ljava/util/concurrent/atomic/AtomicReference;

    .line 107
    .line 108
    sget-object v3, Lxej;->a:Lxej;

    .line 109
    .line 110
    iput-object v3, p0, Lpiq;->T:Lxaf;

    .line 111
    .line 112
    new-instance v3, Lpii;

    .line 113
    .line 114
    invoke-direct {v3, p0}, Lpii;-><init>(Lpiq;)V

    .line 115
    .line 116
    .line 117
    iput-object v3, p0, Lpiq;->V:Landroid/content/BroadcastReceiver;

    .line 118
    .line 119
    iput-object p1, p0, Lpiq;->k:Landroid/content/Context;

    .line 120
    .line 121
    iput-object v0, p0, Lpiq;->l:Lqhw;

    .line 122
    .line 123
    iput-object v1, p0, Lpiq;->m:Lqzm;

    .line 124
    .line 125
    iput-object v2, p0, Lpiq;->ah:Ljava/util/concurrent/Executor;

    .line 126
    .line 127
    new-instance v1, Lpid;

    .line 128
    .line 129
    invoke-direct {v1, p1, p0}, Lpid;-><init>(Landroid/content/Context;Lpic;)V

    .line 130
    .line 131
    .line 132
    iput-object v1, p0, Lpiq;->n:Lpid;

    .line 133
    .line 134
    new-instance v1, Luci;

    .line 135
    .line 136
    invoke-direct {v1, p1}, Luci;-><init>(Landroid/content/Context;)V

    .line 137
    .line 138
    .line 139
    iput-object v1, p0, Lpiq;->W:Luci;

    .line 140
    .line 141
    new-instance v1, Lnxw;

    .line 142
    .line 143
    new-instance v2, Lrrd;

    .line 144
    .line 145
    invoke-direct {v2}, Lrrd;-><init>()V

    .line 146
    .line 147
    .line 148
    new-instance v3, Lnxs;

    .line 149
    .line 150
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 151
    .line 152
    .line 153
    invoke-direct {v1, p1, v2, v3}, Lnxw;-><init>(Landroid/content/Context;Lrrd;Lnxx;)V

    .line 154
    .line 155
    .line 156
    iput-object v1, p0, Lpiq;->x:Lnxw;

    .line 157
    .line 158
    new-instance v1, Lphc;

    .line 159
    .line 160
    invoke-direct {v1, p1, v0}, Lphc;-><init>(Landroid/content/Context;Lqhw;)V

    .line 161
    .line 162
    .line 163
    iput-object v1, p0, Lpiq;->R:Lphc;

    .line 164
    .line 165
    return-void
.end method

.method public static C(Ljava/util/Collection;Lskw;Ljava/lang/String;)Lpho;
    .locals 2

    .line 1
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lpho;

    .line 16
    .line 17
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1, p1}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_0

    .line 26
    .line 27
    invoke-interface {v0}, Lpho;->q()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-static {v1, p2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-nez v1, :cond_2

    .line 36
    .line 37
    :cond_0
    goto :goto_0

    .line 38
    :cond_1
    const/4 v0, 0x0

    .line 39
    :cond_2
    return-object v0
.end method

.method public static F(Landroid/content/Context;)Lpiq;
    .locals 2

    .line 1
    sget-object v0, Lpiq;->ae:Lpiq;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lpiq;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lpiq;->ae:Lpiq;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v0, Lpiq;

    .line 17
    .line 18
    invoke-direct {v0, p0}, Lpiq;-><init>(Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    sput-object v0, Lpiq;->ae:Lpiq;

    .line 22
    .line 23
    :cond_0
    monitor-exit v1

    .line 24
    goto :goto_1

    .line 25
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    throw p0

    .line 27
    :catchall_0
    move-exception p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    :goto_1
    return-object v0
.end method

.method public static I(Ljava/util/List;)Lwyx;
    .locals 2

    .line 1
    new-instance v0, Loej;

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {v0, v1}, Loej;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    new-instance v1, Lxat;

    .line 11
    .line 12
    invoke-direct {v1, p0, v0}, Lxat;-><init>(Ljava/lang/Iterable;Lwrm;)V

    .line 13
    .line 14
    .line 15
    invoke-static {v1}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public static J(Lwyx;)Lwyx;
    .locals 9

    .line 1
    invoke-virtual {p0}, Lwyx;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-le v0, v1, :cond_5

    .line 7
    .line 8
    const/4 v2, -0x1

    .line 9
    const/4 v3, 0x0

    .line 10
    move v4, v3

    .line 11
    move v5, v4

    .line 12
    :goto_0
    if-ge v4, v0, :cond_2

    .line 13
    .line 14
    invoke-virtual {p0, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v6

    .line 18
    check-cast v6, Lpho;

    .line 19
    .line 20
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 21
    .line 22
    .line 23
    move-result-object v7

    .line 24
    sget-object v8, Lpiq;->ad:Lskw;

    .line 25
    .line 26
    invoke-virtual {v7, v8}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v7

    .line 30
    if-eqz v7, :cond_0

    .line 31
    .line 32
    move v2, v4

    .line 33
    goto :goto_1

    .line 34
    :cond_0
    invoke-interface {v6}, Lpho;->u()Z

    .line 35
    .line 36
    .line 37
    move-result v6

    .line 38
    if-eqz v6, :cond_1

    .line 39
    .line 40
    move v5, v1

    .line 41
    :cond_1
    :goto_1
    add-int/lit8 v4, v4, 0x1

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_2
    if-eqz v5, :cond_5

    .line 45
    .line 46
    if-ltz v2, :cond_5

    .line 47
    .line 48
    new-instance v4, Lwys;

    .line 49
    .line 50
    const/4 v5, 0x4

    .line 51
    invoke-direct {v4, v5}, Lwym;-><init>(I)V

    .line 52
    .line 53
    .line 54
    if-lez v2, :cond_3

    .line 55
    .line 56
    invoke-virtual {p0, v3, v2}, Lwyx;->c(II)Lwyx;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    invoke-virtual {v4, v3}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 61
    .line 62
    .line 63
    :cond_3
    add-int/lit8 v3, v0, -0x1

    .line 64
    .line 65
    if-ge v2, v3, :cond_4

    .line 66
    .line 67
    add-int/2addr v2, v1

    .line 68
    invoke-virtual {p0, v2, v0}, Lwyx;->c(II)Lwyx;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    invoke-virtual {v4, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 73
    .line 74
    .line 75
    :cond_4
    invoke-virtual {v4}, Lwys;->g()Lwyx;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    :cond_5
    return-object p0
.end method

.method public static L(Ljava/lang/String;)Lxaf;
    .locals 2

    .line 1
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    new-instance v0, Lxad;

    .line 8
    .line 9
    invoke-direct {v0}, Lxad;-><init>()V

    .line 10
    .line 11
    .line 12
    sget-object v1, Lpid;->b:Lwsg;

    .line 13
    .line 14
    invoke-virtual {v1, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {v1}, Lpix;->b(Ljava/lang/String;)Lpix;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    if-eqz v1, :cond_0

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    :cond_0
    goto :goto_0

    .line 44
    :cond_1
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_1

    .line 49
    :cond_2
    sget-object p0, Lxej;->a:Lxej;

    .line 50
    .line 51
    :goto_1
    return-object p0
.end method

.method public static N()Lyce;
    .locals 1

    .line 1
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 6
    .line 7
    return-object v0
.end method

.method private static aA(Lpho;)Z
    .locals 2

    .line 1
    invoke-interface {p0}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 6
    .line 7
    const v0, 0x7f0b02e5

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x1

    .line 11
    invoke-virtual {p0, v0, v1}, Lqel;->d(IZ)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method private final aB(Z)Z
    .locals 12

    .line 1
    iget-object v0, p0, Lpiq;->af:Ljava/lang/ref/WeakReference;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object v0, p0, Lpiq;->af:Ljava/lang/ref/WeakReference;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    check-cast v0, Landroid/os/IBinder;

    .line 13
    .line 14
    move-object v2, v0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    move-object v2, v1

    .line 17
    :goto_0
    iget-object v0, p0, Lpiq;->Y:Ljcv;

    .line 18
    .line 19
    const/4 v3, 0x0

    .line 20
    if-eqz v0, :cond_2

    .line 21
    .line 22
    iget-object p0, p0, Lpiq;->Y:Ljcv;

    .line 23
    .line 24
    if-eqz v2, :cond_2

    .line 25
    .line 26
    if-nez p1, :cond_1

    .line 27
    .line 28
    iget-object p0, p0, Ljcv;->b:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Lskr;

    .line 31
    .line 32
    invoke-virtual {p0}, Lskr;->d()Landroid/view/inputmethod/InputMethodManager;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    invoke-virtual {p0, v2, v3}, Landroid/view/inputmethod/InputMethodManager;->switchToNextInputMethod(Landroid/os/IBinder;Z)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-eqz p0, :cond_2

    .line 41
    .line 42
    goto :goto_2

    .line 43
    :cond_1
    invoke-virtual {p0}, Ljcv;->e()Z

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    if-eqz p1, :cond_2

    .line 48
    .line 49
    iget-object p1, p0, Ljcv;->b:Ljava/lang/Object;

    .line 50
    .line 51
    const-string v6, "com.google.android.marvin.talkback"

    .line 52
    .line 53
    :try_start_0
    check-cast p1, Lskr;

    .line 54
    .line 55
    invoke-virtual {p1}, Lskr;->h()Ljava/util/List;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {p1, v6}, Lskr;->a(Ljava/util/List;Ljava/lang/String;)Landroid/view/inputmethod/InputMethodInfo;

    .line 60
    .line 61
    .line 62
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 63
    goto :goto_1

    .line 64
    :catch_0
    move-exception v0

    .line 65
    move-object p1, v0

    .line 66
    move-object v11, p1

    .line 67
    sget-object p1, Lskr;->a:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    const/16 v9, 0xdc

    .line 74
    .line 75
    const-string v10, "InputMethodManagerWrapper.java"

    .line 76
    .line 77
    const-string v5, "Failed to get enabled InputMethodInfo for %s"

    .line 78
    .line 79
    const-string v7, "com/google/android/libraries/inputmethod/utils/InputMethodManagerWrapper"

    .line 80
    .line 81
    const-string v8, "getEnabledInputMethodInfo"

    .line 82
    .line 83
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 84
    .line 85
    .line 86
    :goto_1
    if-eqz v1, :cond_2

    .line 87
    .line 88
    iget-object p0, p0, Ljcv;->b:Ljava/lang/Object;

    .line 89
    .line 90
    :try_start_1
    check-cast p0, Lskr;

    .line 91
    .line 92
    invoke-virtual {p0}, Lskr;->d()Landroid/view/inputmethod/InputMethodManager;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-virtual {v1}, Landroid/view/inputmethod/InputMethodInfo;->getId()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-virtual {p0, v2, p1}, Landroid/view/inputmethod/InputMethodManager;->setInputMethod(Landroid/os/IBinder;Ljava/lang/String;)V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 101
    .line 102
    .line 103
    :goto_2
    const/4 v3, 0x1

    .line 104
    goto :goto_3

    .line 105
    :catch_1
    move-exception v0

    .line 106
    move-object p0, v0

    .line 107
    move-object v10, p0

    .line 108
    sget-object p0, Lskr;->a:Lxhg;

    .line 109
    .line 110
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    const/16 v8, 0x14c

    .line 115
    .line 116
    const-string v9, "InputMethodManagerWrapper.java"

    .line 117
    .line 118
    const-string v5, "switchToInputMethod failed."

    .line 119
    .line 120
    const-string v6, "com/google/android/libraries/inputmethod/utils/InputMethodManagerWrapper"

    .line 121
    .line 122
    const-string v7, "switchToInputMethod"

    .line 123
    .line 124
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 125
    .line 126
    .line 127
    :cond_2
    :goto_3
    return v3
.end method

.method private static final aC()Lxaf;
    .locals 5

    .line 1
    new-instance v0, Lxad;

    .line 2
    .line 3
    invoke-direct {v0}, Lxad;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lphn;->a()Lwyx;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x0

    .line 15
    :goto_0
    if-ge v3, v2, :cond_0

    .line 16
    .line 17
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    check-cast v4, Lpho;

    .line 22
    .line 23
    invoke-interface {v4}, Lpho;->h()Lskw;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    invoke-virtual {v0, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    add-int/lit8 v3, v3, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    return-object v0
.end method

.method private final aD(Lskw;Ljava/lang/String;Lysr;Lyce;)Lycb;
    .locals 6

    .line 1
    iget-object v0, p0, Lpiq;->v:Lphv;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lybx;->a:Lycb;

    .line 6
    .line 7
    goto :goto_1

    .line 8
    :cond_0
    iget-object v1, p0, Lpiq;->v:Lphv;

    .line 9
    .line 10
    sget-object p0, Lrxk;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    const-string v0, "ImeDefCache.getImeDef"

    .line 17
    .line 18
    invoke-static {v0, p0}, Lrxk;->b(Ljava/lang/String;I)V

    .line 19
    .line 20
    .line 21
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 22
    .line 23
    .line 24
    move-result-wide v3

    .line 25
    iget-object v2, v1, Lphv;->c:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 26
    .line 27
    invoke-virtual {v2, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c(Lskw;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    if-eqz v2, :cond_1

    .line 32
    .line 33
    iget-object v5, v2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->e:Ljava/util/List;

    .line 34
    .line 35
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    if-nez v5, :cond_1

    .line 40
    .line 41
    invoke-virtual {v1, p1, v2, p3, p4}, Lphv;->f(Lskw;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;Lyce;)Lycb;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    new-instance v0, Lnjc;

    .line 46
    .line 47
    const/4 v5, 0x3

    .line 48
    move-object v2, p2

    .line 49
    invoke-direct/range {v0 .. v5}, Lnjc;-><init>(Ljava/lang/Object;Ljava/lang/String;JI)V

    .line 50
    .line 51
    .line 52
    sget-object p2, Lyav;->a:Lyav;

    .line 53
    .line 54
    sget p3, Lyab;->c:I

    .line 55
    .line 56
    new-instance p3, Lyaa;

    .line 57
    .line 58
    invoke-direct {p3, p1, v0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 59
    .line 60
    .line 61
    invoke-static {p2, p3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 62
    .line 63
    .line 64
    move-result-object p4

    .line 65
    invoke-interface {p1, p3, p4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 66
    .line 67
    .line 68
    new-instance p1, Lpht;

    .line 69
    .line 70
    const/4 p4, 0x1

    .line 71
    const/4 v0, 0x0

    .line 72
    invoke-direct {p1, v1, p0, p4, v0}, Lpht;-><init>(Lphv;II[B)V

    .line 73
    .line 74
    .line 75
    invoke-interface {p3, p1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_1
    sget-object p2, Lphv;->a:Lxhg;

    .line 80
    .line 81
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    check-cast p2, Lxhd;

    .line 86
    .line 87
    const/16 p3, 0x75

    .line 88
    .line 89
    const-string p4, "ImeDefCache.java"

    .line 90
    .line 91
    const-string v2, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 92
    .line 93
    const-string v5, "getImeDef"

    .line 94
    .line 95
    invoke-interface {p2, v2, v5, p3, p4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    check-cast p2, Lxhd;

    .line 100
    .line 101
    const-string p3, "There are no ImeDef resources defined for %s"

    .line 102
    .line 103
    invoke-interface {p2, p3, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    iget-object p1, v1, Lphv;->f:Lsqe;

    .line 107
    .line 108
    const/4 p2, 0x4

    .line 109
    invoke-virtual {p1, p2}, Lsqe;->g(I)V

    .line 110
    .line 111
    .line 112
    sget-object p1, Lpis;->e:Lpis;

    .line 113
    .line 114
    invoke-virtual {v1, p1, v3, v4}, Lphv;->c(Lqif;J)V

    .line 115
    .line 116
    .line 117
    invoke-static {v0, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 118
    .line 119
    .line 120
    sget-object p3, Lybx;->a:Lycb;

    .line 121
    .line 122
    :goto_0
    invoke-static {p3}, Lxku;->aj(Lycb;)Lycb;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    :goto_1
    return-object p0
.end method

.method private static final aE(Llhc;Lpho;)Lxaf;
    .locals 7

    .line 1
    invoke-static {p1}, Lpiq;->aA(Lpho;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_7

    .line 6
    .line 7
    new-instance v0, Lxad;

    .line 8
    .line 9
    invoke-direct {v0}, Lxad;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-static {}, Lphn;->a()Lwyx;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    const/4 v3, 0x0

    .line 21
    move v4, v3

    .line 22
    :goto_0
    if-ge v4, v2, :cond_1

    .line 23
    .line 24
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v5

    .line 28
    check-cast v5, Lpho;

    .line 29
    .line 30
    invoke-virtual {v5, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v6

    .line 34
    if-nez v6, :cond_0

    .line 35
    .line 36
    invoke-static {v5}, Lpiq;->aA(Lpho;)Z

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    if-eqz v6, :cond_0

    .line 41
    .line 42
    invoke-virtual {v0, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-nez v1, :cond_6

    .line 57
    .line 58
    invoke-virtual {p0, p1}, Llhc;->p(Lpho;)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-nez v1, :cond_2

    .line 63
    .line 64
    sget-object p0, Lxej;->a:Lxej;

    .line 65
    .line 66
    goto :goto_3

    .line 67
    :cond_2
    new-instance v1, Lazq;

    .line 68
    .line 69
    invoke-direct {v1, v3}, Lazq;-><init>(I)V

    .line 70
    .line 71
    .line 72
    invoke-interface {p1}, Lpho;->h()Lskw;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    new-instance v4, Lazq;

    .line 77
    .line 78
    invoke-direct {v4, v3}, Lazq;-><init>(I)V

    .line 79
    .line 80
    .line 81
    iget-object v2, v2, Lskw;->g:Ljava/lang/String;

    .line 82
    .line 83
    invoke-virtual {v4, v2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    if-eqz v2, :cond_5

    .line 95
    .line 96
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    check-cast v2, Lpho;

    .line 101
    .line 102
    invoke-interface {v2}, Lpho;->q()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    const-string v5, "handwriting"

    .line 107
    .line 108
    invoke-virtual {v5, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v3

    .line 112
    if-nez v3, :cond_4

    .line 113
    .line 114
    invoke-interface {v2}, Lpho;->h()Lskw;

    .line 115
    .line 116
    .line 117
    move-result-object v3

    .line 118
    iget-object v3, v3, Lskw;->g:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v4, v3}, Lazq;->contains(Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    if-nez v5, :cond_4

    .line 125
    .line 126
    invoke-virtual {p0, p1, v2}, Llhc;->o(Lpho;Lpho;)Z

    .line 127
    .line 128
    .line 129
    move-result v5

    .line 130
    if-nez v5, :cond_4

    .line 131
    .line 132
    new-instance v5, Lazp;

    .line 133
    .line 134
    invoke-direct {v5, v1}, Lazp;-><init>(Lazq;)V

    .line 135
    .line 136
    .line 137
    :goto_2
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 138
    .line 139
    .line 140
    move-result v6

    .line 141
    if-eqz v6, :cond_3

    .line 142
    .line 143
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    check-cast v6, Lpho;

    .line 148
    .line 149
    invoke-virtual {p0, v2, v6}, Llhc;->o(Lpho;Lpho;)Z

    .line 150
    .line 151
    .line 152
    move-result v6

    .line 153
    if-nez v6, :cond_4

    .line 154
    .line 155
    goto :goto_2

    .line 156
    :cond_3
    invoke-virtual {v1, v2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 157
    .line 158
    .line 159
    invoke-virtual {v4, v3}, Lazq;->add(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    :cond_4
    goto :goto_1

    .line 163
    :cond_5
    invoke-static {v1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    goto :goto_3

    .line 168
    :cond_6
    sget-object p0, Lxej;->a:Lxej;

    .line 169
    .line 170
    goto :goto_3

    .line 171
    :cond_7
    sget-object p0, Lxej;->a:Lxej;

    .line 172
    .line 173
    :goto_3
    return-object p0
.end method

.method public static bridge synthetic am(Lpiq;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lpiq;->O:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method private final ap(Lpho;Z)Landroid/content/Context;
    .locals 0

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lpiq;->k:Landroid/content/Context;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-interface {p1}, Lpho;->a()Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :goto_0
    return-object p0
.end method

.method private final aq(Lskw;)Lxaf;
    .locals 6

    .line 1
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iget-object v1, p0, Lpiq;->n:Lpid;

    .line 10
    .line 11
    iget-object v1, v1, Lpid;->c:Lqzm;

    .line 12
    .line 13
    const-string v2, "default_variant_"

    .line 14
    .line 15
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    const/4 v2, 0x0

    .line 20
    invoke-virtual {v1, v0, v2}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-nez v1, :cond_0

    .line 29
    .line 30
    new-instance p0, Lxev;

    .line 31
    .line 32
    invoke-direct {p0, v0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_0
    iget-object v0, p0, Lpiq;->j:Lphk;

    .line 37
    .line 38
    iget-object v1, v0, Lphk;->b:Lwze;

    .line 39
    .line 40
    invoke-virtual {p1}, Lskw;->s()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-virtual {v1, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    check-cast v1, Lwyx;

    .line 49
    .line 50
    if-nez v1, :cond_1

    .line 51
    .line 52
    iget-object v0, v0, Lphk;->b:Lwze;

    .line 53
    .line 54
    const-string v1, "all"

    .line 55
    .line 56
    sget-object v2, Lxed;->a:Lwyx;

    .line 57
    .line 58
    invoke-virtual {v0, v1, v2}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    move-object v1, v0

    .line 63
    check-cast v1, Lwyx;

    .line 64
    .line 65
    :cond_1
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    if-eqz v0, :cond_3

    .line 70
    .line 71
    iget-object p0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d(Lskw;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    if-eqz p0, :cond_2

    .line 78
    .line 79
    new-instance p1, Lxev;

    .line 80
    .line 81
    invoke-direct {p1, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    move-object p0, p1

    .line 85
    goto :goto_1

    .line 86
    :cond_2
    sget-object p0, Lxej;->a:Lxej;

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_3
    new-instance v0, Lxad;

    .line 90
    .line 91
    invoke-direct {v0}, Lxad;-><init>()V

    .line 92
    .line 93
    .line 94
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    const/4 v3, 0x0

    .line 99
    :goto_0
    if-ge v3, v2, :cond_6

    .line 100
    .line 101
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object v4

    .line 105
    check-cast v4, Ljava/lang/String;

    .line 106
    .line 107
    const-string v5, "default"

    .line 108
    .line 109
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v5

    .line 113
    if-eqz v5, :cond_4

    .line 114
    .line 115
    iget-object v4, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 116
    .line 117
    invoke-virtual {v4, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d(Lskw;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v4

    .line 121
    :cond_4
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 122
    .line 123
    .line 124
    move-result v5

    .line 125
    if-nez v5, :cond_5

    .line 126
    .line 127
    invoke-virtual {v0, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    :cond_5
    add-int/lit8 v3, v3, 0x1

    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_6
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    :goto_1
    return-object p0
.end method

.method private final ar(Lpho;Z)Ljava/lang/CharSequence;
    .locals 5

    .line 1
    invoke-direct {p0, p1, p2}, Lpiq;->at(Lpho;Z)Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, p1, p2}, Lpiq;->as(Lpho;Z)Ljava/lang/CharSequence;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-direct {p0, p1, p2}, Lpiq;->ap(Lpho;Z)Landroid/content/Context;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-virtual {v2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    invoke-virtual {v3}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    invoke-static {v3}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    const/4 v4, 0x0

    .line 28
    invoke-static {v3, v4}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    if-nez p2, :cond_0

    .line 33
    .line 34
    check-cast p1, Lphx;

    .line 35
    .line 36
    iget-object p1, p1, Lphx;->b:Lskw;

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Lpiq;->n(Lskw;)Z

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    if-nez p1, :cond_0

    .line 43
    .line 44
    iget-object v2, p0, Lpiq;->k:Landroid/content/Context;

    .line 45
    .line 46
    :cond_0
    const/4 p0, 0x2

    .line 47
    new-array p0, p0, [Ljava/lang/Object;

    .line 48
    .line 49
    aput-object v1, p0, v4

    .line 50
    .line 51
    const/4 p1, 0x1

    .line 52
    aput-object v0, p0, p1

    .line 53
    .line 54
    const p1, 0x7f140385

    .line 55
    .line 56
    .line 57
    invoke-virtual {v2, p1, p0}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-static {v3, p0}, Lslt;->d(Ljava/util/Locale;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    :cond_1
    return-object v1
.end method

.method private final as(Lpho;Z)Ljava/lang/CharSequence;
    .locals 3

    .line 1
    move-object v0, p1

    .line 2
    check-cast v0, Lphx;

    .line 3
    .line 4
    iget-object v1, v0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 5
    .line 6
    invoke-direct {p0, p1, p2}, Lpiq;->ap(Lpho;Z)Landroid/content/Context;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    invoke-virtual {v1, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    invoke-direct {p0, p1, p2}, Lpiq;->ap(Lpho;Z)Landroid/content/Context;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    iget-object p1, v0, Lphx;->b:Lskw;

    .line 21
    .line 22
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 23
    .line 24
    .line 25
    move-result-object p2

    .line 26
    invoke-virtual {p2}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    invoke-static {p2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 31
    .line 32
    .line 33
    move-result-object p2

    .line 34
    const/4 v0, 0x0

    .line 35
    invoke-static {p2, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 36
    .line 37
    .line 38
    move-result-object p2

    .line 39
    invoke-virtual {p1, p0, p2}, Lskw;->o(Landroid/content/Context;Ljava/util/Locale;)Ljava/lang/CharSequence;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    :cond_0
    return-object v1
.end method

.method private final at(Lpho;Z)Ljava/lang/CharSequence;
    .locals 2

    .line 1
    invoke-direct {p0, p1, p2}, Lpiq;->ap(Lpho;Z)Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    invoke-virtual {p2}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/res/Configuration;)Landroid/os/LocaleList;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const/4 v1, 0x0

    .line 18
    invoke-static {v0, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/os/LocaleList;I)Ljava/util/Locale;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast p1, Lphx;

    .line 23
    .line 24
    iget-object v1, p1, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 25
    .line 26
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 27
    .line 28
    iget v1, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->d:I

    .line 29
    .line 30
    if-nez v1, :cond_2

    .line 31
    .line 32
    iget-object p1, p1, Lphx;->c:Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 35
    .line 36
    .line 37
    move-result v1

    .line 38
    if-eqz v1, :cond_0

    .line 39
    .line 40
    const/4 p0, 0x0

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-object p0, p0, Lpiq;->h:Lazo;

    .line 43
    .line 44
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Ljava/lang/Integer;

    .line 49
    .line 50
    if-eqz p0, :cond_1

    .line 51
    .line 52
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    invoke-virtual {p2, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-static {v0, p0}, Lslt;->d(Ljava/util/Locale;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_0

    .line 65
    :cond_1
    sget-object p0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 66
    .line 67
    invoke-virtual {p1, p0}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-static {v0, p0}, Lslt;->d(Ljava/util/Locale;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :cond_2
    invoke-virtual {p2, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    invoke-static {v0, p0}, Lslt;->d(Ljava/util/Locale;Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    :goto_0
    return-object p0
.end method

.method private final au()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpiq;->O:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lpiq;->O:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method private final av(Landroid/util/Printer;Lpho;)V
    .locals 5

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string p0, "null"

    .line 4
    .line 5
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    goto :goto_1

    .line 9
    :cond_0
    invoke-interface {p2}, Lpho;->i()Lskw;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-interface {p2}, Lpho;->h()Lskw;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {p2}, Lpho;->q()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    new-instance v3, Ljava/lang/StringBuilder;

    .line 30
    .line 31
    const-string v4, "("

    .line 32
    .line 33
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 37
    .line 38
    .line 39
    const-string v0, " , "

    .line 40
    .line 41
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    const-string v0, ", "

    .line 48
    .line 49
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    const/16 v1, 0x29

    .line 56
    .line 57
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    iget-object p0, p0, Lpiq;->R:Lphc;

    .line 68
    .line 69
    invoke-virtual {p0, p2}, Lphc;->a(Lpho;)Lwyx;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result p2

    .line 77
    if-nez p2, :cond_1

    .line 78
    .line 79
    const-string p2, "Additional ImeDefs"

    .line 80
    .line 81
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 85
    .line 86
    .line 87
    move-result p2

    .line 88
    const/4 v1, 0x0

    .line 89
    :goto_0
    if-ge v1, p2, :cond_1

    .line 90
    .line 91
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 96
    .line 97
    iget-object v3, v2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->e:Ljava/lang/String;

    .line 98
    .line 99
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 100
    .line 101
    new-instance v4, Ljava/lang/StringBuilder;

    .line 102
    .line 103
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 104
    .line 105
    .line 106
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 113
    .line 114
    .line 115
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    add-int/lit8 v1, v1, 0x1

    .line 123
    .line 124
    goto :goto_0

    .line 125
    :cond_1
    :goto_1
    return-void
.end method

.method private static aw(Lskw;Lazq;)V
    .locals 4

    .line 1
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

    .line 20
    .line 21
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->am:Lskw;

    .line 22
    .line 23
    invoke-virtual {p0, v1}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->au:Lycb;

    .line 30
    .line 31
    if-eqz v1, :cond_0

    .line 32
    .line 33
    new-instance v2, Lhzy;

    .line 34
    .line 35
    const/16 v3, 0xf

    .line 36
    .line 37
    invoke-direct {v2, v0, v3}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    sget-object v0, Lnqi;->b:Lnqi;

    .line 41
    .line 42
    invoke-interface {v1, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_0
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aT()V

    .line 47
    .line 48
    .line 49
    :cond_1
    :goto_1
    goto :goto_0

    .line 50
    :cond_2
    return-void
.end method

.method private final ax(Lxaf;Z)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lpiq;->E(Lxaf;)Lpio;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lpil;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p0, p1, p2, v1}, Lpil;-><init>(Lpiq;Lpio;ZI)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p1, v0, v1}, Lpiq;->ay(Lpio;Lybn;Z)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method private final ay(Lpio;Lybn;Z)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lpiq;->O()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lpiq;->a:Lxhg;

    .line 5
    .line 6
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Lxhd;

    .line 11
    .line 12
    const/16 v1, 0x3af

    .line 13
    .line 14
    const-string v2, "InputMethodEntryManager.java"

    .line 15
    .line 16
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 17
    .line 18
    const-string v4, "updateInputMethodEntrySettingsLoadingTask"

    .line 19
    .line 20
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const-string v1, "update loading task with resetImplicitlyEnabledEntries is %b"

    .line 27
    .line 28
    invoke-static {p3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    iput-object p1, p0, Lpiq;->D:Lpio;

    .line 36
    .line 37
    iput-boolean p3, p0, Lpiq;->E:Z

    .line 38
    .line 39
    iget-object p3, p1, Lpio;->c:Lqzl;

    .line 40
    .line 41
    if-nez p3, :cond_0

    .line 42
    .line 43
    iget-object p3, p0, Lpiq;->m:Lqzm;

    .line 44
    .line 45
    const/4 v0, 0x0

    .line 46
    iput-boolean v0, p1, Lpio;->d:Z

    .line 47
    .line 48
    new-instance v0, Lfhm;

    .line 49
    .line 50
    const/16 v1, 0xb

    .line 51
    .line 52
    invoke-direct {v0, p1, v1}, Lfhm;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    iput-object v0, p1, Lpio;->c:Lqzl;

    .line 56
    .line 57
    iget-object p1, p1, Lpio;->c:Lqzl;

    .line 58
    .line 59
    const v0, 0x7f14097b

    .line 60
    .line 61
    .line 62
    const v1, 0x7f140918

    .line 63
    .line 64
    .line 65
    filled-new-array {v0, v1}, [I

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {p3, p1, v0}, Lqzm;->ab(Lqzl;[I)V

    .line 70
    .line 71
    .line 72
    :cond_0
    iget-object p0, p0, Lpiq;->D:Lpio;

    .line 73
    .line 74
    sget-object p1, Lnqi;->a:Lnqi;

    .line 75
    .line 76
    iget-object p0, p0, Lpio;->a:Lycb;

    .line 77
    .line 78
    new-instance p3, Lybp;

    .line 79
    .line 80
    invoke-direct {p3, p0, p2}, Lybp;-><init>(Lycb;Lybn;)V

    .line 81
    .line 82
    .line 83
    invoke-interface {p0, p3, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 84
    .line 85
    .line 86
    return-void
.end method

.method private final az()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lpiq;->D:Lpio;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lpiq;->r:Lycb;

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method


# virtual methods
.method public final A(Lskw;)Lskw;
    .locals 3

    .line 1
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lpiq;->X:Lvpd;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 10
    .line 11
    iget-object v1, p0, Lpiq;->k:Landroid/content/Context;

    .line 12
    .line 13
    iget-object v2, p0, Lpiq;->Z:Llhc;

    .line 14
    .line 15
    invoke-virtual {v0, v1, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->f(Landroid/content/Context;Llhc;)Lvpd;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iput-object v0, p0, Lpiq;->X:Lvpd;

    .line 20
    .line 21
    :cond_0
    sget-object p0, Lskw;->d:Lskw;

    .line 22
    .line 23
    invoke-virtual {p1, p0}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    const/4 v1, 0x0

    .line 28
    if-nez p0, :cond_2

    .line 29
    .line 30
    iget-object p0, p1, Lskw;->n:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {v0, p0}, Lvpd;->b(Ljava/lang/String;)Lskw;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    if-nez p0, :cond_1

    .line 37
    .line 38
    new-instance p0, Lsku;

    .line 39
    .line 40
    invoke-direct {p0, p1}, Lsku;-><init>(Lskw;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0}, Lsku;->e()Z

    .line 44
    .line 45
    .line 46
    invoke-static {p0, v0}, Lskw;->K(Lsku;Lvpd;)Lskw;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    if-nez p0, :cond_1

    .line 51
    .line 52
    iget-object v2, p1, Lskw;->i:Ljava/lang/String;

    .line 53
    .line 54
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-nez v2, :cond_1

    .line 59
    .line 60
    new-instance p0, Lsku;

    .line 61
    .line 62
    invoke-direct {p0, p1}, Lsku;-><init>(Lskw;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0, v1}, Lsku;->j(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    invoke-static {p0, v0}, Lskw;->K(Lsku;Lvpd;)Lskw;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    goto :goto_0

    .line 73
    :cond_1
    move-object v1, p0

    .line 74
    :cond_2
    :goto_0
    if-eqz v1, :cond_3

    .line 75
    .line 76
    move-object p1, v1

    .line 77
    :cond_3
    return-object p1
.end method

.method public final B(I)V
    .locals 3

    .line 1
    sget-object v0, Lpir;->c:Lpir;

    .line 2
    .line 3
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    iget-object p0, p0, Lpiq;->l:Lqhw;

    .line 14
    .line 15
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final D(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lskw;Ltuy;)Lphx;
    .locals 8

    .line 1
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 6
    .line 7
    invoke-virtual {v0, p2}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c(Lskw;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    :goto_0
    new-instance v1, Lphx;

    .line 14
    .line 15
    iget-object v2, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 16
    .line 17
    iget-object v4, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->c:Z

    .line 23
    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    const/4 v2, 0x1

    .line 27
    :cond_1
    move-object v7, p0

    .line 28
    move-object v3, p2

    .line 29
    move-object v6, p3

    .line 30
    move v5, v2

    .line 31
    move-object v2, p1

    .line 32
    invoke-direct/range {v1 .. v7}, Lphx;-><init>(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lskw;Ljava/lang/String;ZLtuy;Lphw;)V

    .line 33
    .line 34
    .line 35
    return-object v1
.end method

.method public final E(Lxaf;)Lpio;
    .locals 12

    .line 1
    sget-object v0, Lpiq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const-string v1, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 10
    .line 11
    const-string v2, "startLoadingInputMethodEntrySettings"

    .line 12
    .line 13
    const/16 v3, 0x32e

    .line 14
    .line 15
    const-string v4, "InputMethodEntryManager.java"

    .line 16
    .line 17
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "Start loading input method entry settings: %s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, p0, Lpiq;->i:Lbar;

    .line 29
    .line 30
    monitor-enter v0

    .line 31
    :try_start_0
    invoke-virtual {v0}, Lbar;->clear()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-eqz v2, :cond_5

    .line 43
    .line 44
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    check-cast v2, Lpix;

    .line 49
    .line 50
    iget-object v3, p0, Lpiq;->n:Lpid;

    .line 51
    .line 52
    const-string v4, "multilingual:"

    .line 53
    .line 54
    invoke-virtual {v2}, Lpix;->c()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    iget-object v3, v3, Lpid;->c:Lqzm;

    .line 63
    .line 64
    const/4 v5, 0x0

    .line 65
    invoke-virtual {v3, v4, v5}, Lcgm;->e(Ljava/lang/String;Ljava/util/Set;)Ljava/util/Set;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    const-string v4, "InputMethodEntryDataStore.java"

    .line 70
    .line 71
    if-eqz v3, :cond_3

    .line 72
    .line 73
    invoke-interface {v3}, Ljava/util/Collection;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    if-eqz v5, :cond_0

    .line 78
    .line 79
    sget-object v5, Lxej;->a:Lxej;

    .line 80
    .line 81
    goto :goto_3

    .line 82
    :cond_0
    new-instance v5, Lxad;

    .line 83
    .line 84
    invoke-direct {v5}, Lxad;-><init>()V

    .line 85
    .line 86
    .line 87
    sget-object v6, Lskw;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 88
    .line 89
    new-instance v6, Lsku;

    .line 90
    .line 91
    invoke-direct {v6}, Lsku;-><init>()V

    .line 92
    .line 93
    .line 94
    invoke-interface {v3}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 99
    .line 100
    .line 101
    move-result v7

    .line 102
    if-eqz v7, :cond_2

    .line 103
    .line 104
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    check-cast v7, Ljava/lang/String;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 109
    .line 110
    :try_start_1
    invoke-virtual {v6, v7}, Lsku;->c(Ljava/lang/String;)Lskw;

    .line 111
    .line 112
    .line 113
    move-result-object v8

    .line 114
    sget-object v9, Lskw;->d:Lskw;

    .line 115
    .line 116
    invoke-static {v8, v9}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result v9

    .line 120
    if-nez v9, :cond_1

    .line 121
    .line 122
    invoke-virtual {v5, v8}, Lxad;->h(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 123
    .line 124
    .line 125
    goto :goto_2

    .line 126
    :catch_0
    move-exception v8

    .line 127
    :try_start_2
    sget-object v9, Lpid;->a:Lxin;

    .line 128
    .line 129
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object v9

    .line 133
    check-cast v9, Lxij;

    .line 134
    .line 135
    invoke-interface {v9, v8}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v8

    .line 139
    check-cast v8, Lxij;

    .line 140
    .line 141
    const-string v9, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryDataStore"

    .line 142
    .line 143
    const-string v10, "convertToLanguageTagSet"

    .line 144
    .line 145
    const/16 v11, 0x1ad

    .line 146
    .line 147
    invoke-interface {v8, v9, v10, v11, v4}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object v8

    .line 151
    check-cast v8, Lxij;

    .line 152
    .line 153
    const-string v9, "Invalid language tag: %s"

    .line 154
    .line 155
    invoke-interface {v8, v9, v7}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 156
    .line 157
    .line 158
    :cond_1
    :goto_2
    goto :goto_1

    .line 159
    :cond_2
    invoke-virtual {v5}, Lxad;->g()Lxaf;

    .line 160
    .line 161
    .line 162
    move-result-object v5

    .line 163
    :cond_3
    :goto_3
    if-eqz v5, :cond_4

    .line 164
    .line 165
    iget-object v3, p0, Lpiq;->i:Lbar;

    .line 166
    .line 167
    invoke-virtual {v3, v2, v5}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    :cond_4
    goto/16 :goto_0

    .line 171
    .line 172
    :cond_5
    monitor-exit v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 173
    new-instance v0, Ljava/util/ArrayList;

    .line 174
    .line 175
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 179
    .line 180
    .line 181
    move-result-object v1

    .line 182
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 183
    .line 184
    .line 185
    move-result v2

    .line 186
    if-eqz v2, :cond_6

    .line 187
    .line 188
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    check-cast v2, Lpix;

    .line 193
    .line 194
    iget-object v3, v2, Lpix;->a:Lskw;

    .line 195
    .line 196
    iget-object v2, v2, Lpix;->b:Ljava/lang/String;

    .line 197
    .line 198
    invoke-virtual {p0, v3, v2}, Lpiq;->h(Lskw;Ljava/lang/String;)Lycb;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_6
    new-instance v1, Lyaq;

    .line 207
    .line 208
    invoke-static {v0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    const/4 v2, 0x1

    .line 213
    invoke-direct {v1, v0, v2}, Lyaq;-><init>(Lwyn;Z)V

    .line 214
    .line 215
    .line 216
    new-instance v0, Lfyd;

    .line 217
    .line 218
    const/4 v2, 0x7

    .line 219
    invoke-direct {v0, p0, p1, v2}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 220
    .line 221
    .line 222
    sget-object v2, Lyav;->a:Lyav;

    .line 223
    .line 224
    sget v3, Lyab;->c:I

    .line 225
    .line 226
    new-instance v3, Lxzz;

    .line 227
    .line 228
    invoke-direct {v3, v1, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 229
    .line 230
    .line 231
    invoke-static {v2, v3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 232
    .line 233
    .line 234
    move-result-object v0

    .line 235
    invoke-interface {v1, v3, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 236
    .line 237
    .line 238
    new-instance v0, Lkpu;

    .line 239
    .line 240
    const/16 v1, 0xd

    .line 241
    .line 242
    invoke-direct {v0, p0, v1}, Lkpu;-><init>(Ljava/lang/Object;I)V

    .line 243
    .line 244
    .line 245
    new-instance p0, Lxzz;

    .line 246
    .line 247
    invoke-direct {p0, v3, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 248
    .line 249
    .line 250
    invoke-static {v2, p0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 251
    .line 252
    .line 253
    move-result-object v0

    .line 254
    invoke-interface {v3, p0, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 255
    .line 256
    .line 257
    new-instance v0, Lpio;

    .line 258
    .line 259
    invoke-direct {v0, p0, p1}, Lpio;-><init>(Lycb;Lxaf;)V

    .line 260
    .line 261
    .line 262
    return-object v0

    .line 263
    :goto_5
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 264
    throw p0

    .line 265
    :catchall_0
    move-exception p0

    .line 266
    goto :goto_5
.end method

.method public final G(Lskw;Ljava/lang/String;)Ltuy;
    .locals 10

    .line 1
    new-instance v0, Ltuy;

    .line 2
    .line 3
    iget-object v1, p0, Lpiq;->k:Landroid/content/Context;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ltuy;-><init>(Landroid/content/Context;)V

    .line 6
    .line 7
    .line 8
    new-instance v1, Ltur;

    .line 9
    .line 10
    invoke-direct {v1, p1}, Ltur;-><init>(Lskw;)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ltuy;->b(Ltuh;)V

    .line 14
    .line 15
    .line 16
    const-string v1, "rtl_layout"

    .line 17
    .line 18
    invoke-virtual {p1}, Lskw;->G()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    invoke-virtual {v0, v1, v2}, Ltuy;->c(Ljava/lang/String;Z)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, p2}, Ltuy;->e(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p2, p0, Lpiq;->C:Lpiw;

    .line 29
    .line 30
    if-eqz p2, :cond_0

    .line 31
    .line 32
    iget-object p0, p0, Lpiq;->C:Lpiw;

    .line 33
    .line 34
    iget-object p2, p0, Lpiw;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 35
    .line 36
    iget-object v1, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d:[I

    .line 37
    .line 38
    iget-object v2, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->e:[I

    .line 39
    .line 40
    iget-object v3, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->f:[I

    .line 41
    .line 42
    iget-object v4, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->g:[I

    .line 43
    .line 44
    iget-object v5, p2, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->h:[I

    .line 45
    .line 46
    const/4 v6, 0x5

    .line 47
    new-array v7, v6, [[I

    .line 48
    .line 49
    const/4 v8, 0x0

    .line 50
    aput-object v1, v7, v8

    .line 51
    .line 52
    const/4 v1, 0x1

    .line 53
    aput-object v2, v7, v1

    .line 54
    .line 55
    const/4 v2, 0x2

    .line 56
    aput-object v3, v7, v2

    .line 57
    .line 58
    const/4 v3, 0x3

    .line 59
    aput-object v4, v7, v3

    .line 60
    .line 61
    const/4 v4, 0x4

    .line 62
    aput-object v5, v7, v4

    .line 63
    .line 64
    invoke-virtual {p0, v0, v7}, Lpiw;->c(Ltuy;[[I)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p2, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c(Lskw;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    if-eqz p1, :cond_0

    .line 72
    .line 73
    iget-object p2, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->h:[I

    .line 74
    .line 75
    iget-object v5, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->i:[I

    .line 76
    .line 77
    iget-object v7, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->j:[I

    .line 78
    .line 79
    iget-object v9, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->k:[I

    .line 80
    .line 81
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->l:[I

    .line 82
    .line 83
    new-array v6, v6, [[I

    .line 84
    .line 85
    aput-object p2, v6, v8

    .line 86
    .line 87
    aput-object v5, v6, v1

    .line 88
    .line 89
    aput-object v7, v6, v2

    .line 90
    .line 91
    aput-object v9, v6, v3

    .line 92
    .line 93
    aput-object p1, v6, v4

    .line 94
    .line 95
    invoke-virtual {p0, v0, v6}, Lpiw;->c(Ltuy;[[I)V

    .line 96
    .line 97
    .line 98
    :cond_0
    return-object v0
.end method

.method public final H(Ljava/util/Collection;)Lwyx;
    .locals 2

    .line 1
    new-instance v0, Loni;

    .line 2
    .line 3
    const/4 v1, 0x6

    .line 4
    invoke-direct {v0, p0, v1}, Loni;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p1, v0}, Lwcs;->at(Ljava/lang/Iterable;Lwrm;)Ljava/lang/Iterable;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final K()Lxaf;
    .locals 6

    .line 1
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    new-instance v0, Lxad;

    .line 6
    .line 7
    invoke-direct {v0}, Lxad;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lpiq;->P:[Lskw;

    .line 11
    .line 12
    invoke-virtual {p0, v1, v0}, Lpiq;->U([Lskw;Lxad;)V

    .line 13
    .line 14
    .line 15
    new-instance v1, Lxad;

    .line 16
    .line 17
    invoke-direct {v1}, Lxad;-><init>()V

    .line 18
    .line 19
    .line 20
    sget-object v2, Lrod;->b:Lrod;

    .line 21
    .line 22
    const-string v3, "vendor.provisioned.keyboard.region_id"

    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    invoke-virtual {v2, v3, v4}, Lrod;->b(Ljava/lang/String;I)I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-lez v2, :cond_0

    .line 30
    .line 31
    const/16 v3, 0x23

    .line 32
    .line 33
    if-gt v2, v3, :cond_0

    .line 34
    .line 35
    sget-object v3, Lpiq;->ac:Lxai;

    .line 36
    .line 37
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-virtual {v3, v2}, Lxai;->c(Ljava/lang/Object;)Lxaf;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    new-instance v3, Lmon;

    .line 50
    .line 51
    const/16 v5, 0x10

    .line 52
    .line 53
    invoke-direct {v3, p0, v5}, Lmon;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 61
    .line 62
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    check-cast v2, Ljava/lang/Iterable;

    .line 67
    .line 68
    invoke-virtual {v1, v2}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 69
    .line 70
    .line 71
    :cond_0
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 80
    .line 81
    .line 82
    move-result v2

    .line 83
    if-eqz v2, :cond_2

    .line 84
    .line 85
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    check-cast v2, Lskw;

    .line 90
    .line 91
    invoke-direct {p0, v2}, Lpiq;->aq(Lskw;)Lxaf;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v5

    .line 103
    if-eqz v5, :cond_1

    .line 104
    .line 105
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v4

    .line 109
    check-cast v4, Ljava/lang/String;

    .line 110
    .line 111
    new-instance v5, Lpix;

    .line 112
    .line 113
    invoke-direct {v5, v2, v4}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v1, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    const/4 v4, 0x1

    .line 120
    goto :goto_1

    .line 121
    :cond_1
    goto :goto_0

    .line 122
    :cond_2
    if-nez v4, :cond_4

    .line 123
    .line 124
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 125
    .line 126
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c:Ljava/lang/String;

    .line 127
    .line 128
    invoke-static {v0}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    if-nez v2, :cond_3

    .line 133
    .line 134
    new-instance v2, Lsku;

    .line 135
    .line 136
    invoke-direct {v2}, Lsku;-><init>()V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v2, v0}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    :cond_3
    invoke-direct {p0, v2}, Lpiq;->aq(Lskw;)Lxaf;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 152
    .line 153
    .line 154
    move-result v3

    .line 155
    if-eqz v3, :cond_4

    .line 156
    .line 157
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v3

    .line 161
    check-cast v3, Ljava/lang/String;

    .line 162
    .line 163
    new-instance v4, Lpix;

    .line 164
    .line 165
    invoke-direct {v4, v2, v3}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v1, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_4
    sget-object v0, Lpiq;->ad:Lskw;

    .line 173
    .line 174
    invoke-direct {p0, v0}, Lpiq;->aq(Lskw;)Lxaf;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 183
    .line 184
    .line 185
    move-result v2

    .line 186
    if-eqz v2, :cond_5

    .line 187
    .line 188
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    check-cast v2, Ljava/lang/String;

    .line 193
    .line 194
    new-instance v3, Lpix;

    .line 195
    .line 196
    invoke-direct {v3, v0, v2}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v1, v3}, Lxad;->h(Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    goto :goto_3

    .line 203
    :cond_5
    invoke-virtual {v1}, Lxad;->g()Lxaf;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    goto :goto_4

    .line 208
    :cond_6
    sget-object p0, Lxej;->a:Lxej;

    .line 209
    .line 210
    :goto_4
    return-object p0
.end method

.method public final M(Ljava/util/Collection;)Lycb;
    .locals 11

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lxej;->a:Lxej;

    .line 12
    .line 13
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto/16 :goto_3

    .line 18
    .line 19
    :cond_0
    new-instance v3, Lwyh;

    .line 20
    .line 21
    const/4 v6, 0x0

    .line 22
    invoke-direct {v3, v6}, Lwyh;-><init>([B)V

    .line 23
    .line 24
    .line 25
    invoke-static {}, Lphn;->a()Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    const/4 v2, 0x0

    .line 34
    :goto_0
    if-ge v2, v1, :cond_1

    .line 35
    .line 36
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    check-cast v4, Lpho;

    .line 41
    .line 42
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    invoke-interface {v4}, Lpho;->q()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    invoke-virtual {v3, v5, v4}, Lwyh;->l(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    add-int/lit8 v2, v2, 0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-static {}, Lpiq;->N()Lyce;

    .line 57
    .line 58
    .line 59
    move-result-object v7

    .line 60
    new-instance v8, Ljava/util/ArrayList;

    .line 61
    .line 62
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v3}, Lwyh;->i()Ljava/util/Set;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 70
    .line 71
    .line 72
    move-result-object v9

    .line 73
    :goto_1
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-eqz v0, :cond_3

    .line 78
    .line 79
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    move-object v2, v0

    .line 84
    check-cast v2, Lskw;

    .line 85
    .line 86
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 87
    .line 88
    invoke-virtual {v0, v2}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->a(Lskw;)I

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    invoke-virtual {p0, v0}, Lpiq;->al(I)Z

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    if-nez v0, :cond_2

    .line 97
    .line 98
    invoke-static {v2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-virtual {v8, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-object v1, p0

    .line 106
    goto :goto_2

    .line 107
    :cond_2
    invoke-virtual {p0, v2, v6}, Lpiq;->G(Lskw;Ljava/lang/String;)Ltuy;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-virtual {v0}, Ltuy;->f()Lysr;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    invoke-virtual {p0, v2, v0, v7}, Lpiq;->an(Lskw;Lysr;Lyce;)Lycb;

    .line 116
    .line 117
    .line 118
    move-result-object v10

    .line 119
    new-instance v0, Lgql;

    .line 120
    .line 121
    const/16 v4, 0x13

    .line 122
    .line 123
    const/4 v5, 0x0

    .line 124
    move-object v1, p0

    .line 125
    invoke-direct/range {v0 .. v5}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 126
    .line 127
    .line 128
    sget-object p0, Lyav;->a:Lyav;

    .line 129
    .line 130
    invoke-static {v10, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    invoke-virtual {v8, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    :goto_2
    move-object p0, v1

    .line 138
    goto :goto_1

    .line 139
    :cond_3
    invoke-static {v8}, Lxku;->ae(Ljava/lang/Iterable;)Lycb;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    new-instance v0, Losu;

    .line 144
    .line 145
    const/16 v1, 0x12

    .line 146
    .line 147
    invoke-direct {v0, v1}, Losu;-><init>(I)V

    .line 148
    .line 149
    .line 150
    sget-object v1, Lyav;->a:Lyav;

    .line 151
    .line 152
    invoke-static {p0, v0, v1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    :goto_3
    new-instance v0, Lgeg;

    .line 157
    .line 158
    const/16 v1, 0x14

    .line 159
    .line 160
    invoke-direct {v0, p1, v1}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 161
    .line 162
    .line 163
    sget-object p1, Lyav;->a:Lyav;

    .line 164
    .line 165
    invoke-static {p0, v0, p1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    goto :goto_4

    .line 170
    :cond_4
    sget-object p0, Lxed;->a:Lwyx;

    .line 171
    .line 172
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    :goto_4
    return-object p0
.end method

.method public final O()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpiq;->D:Lpio;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpiq;->m:Lqzm;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lpio;->a(Lqzm;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lpiq;->D:Lpio;

    .line 11
    .line 12
    iget-object v0, v0, Lpio;->a:Lycb;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 16
    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    iput-object v0, p0, Lpiq;->D:Lpio;

    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method public final P()V
    .locals 2

    .line 1
    iget-object v0, p0, Lpiq;->Q:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lpiq;->Q:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final Q(Lpho;Lpib;Ljava/lang/Runnable;Z)V
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-class v3, Lphf;

    .line 10
    .line 11
    invoke-virtual {v0, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lphf;

    .line 16
    .line 17
    const/4 v8, 0x0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    iget-object v0, v0, Lphf;->a:Lpho;

    .line 21
    .line 22
    move-object v9, v0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move-object v9, v8

    .line 25
    :goto_0
    invoke-virtual {v2, v9}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v10

    .line 29
    xor-int/lit8 v0, v10, 0x1

    .line 30
    .line 31
    sget-object v11, Lpiq;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    check-cast v3, Lxhd;

    .line 38
    .line 39
    const/16 v4, 0xc7b

    .line 40
    .line 41
    const-string v5, "InputMethodEntryManager.java"

    .line 42
    .line 43
    const-string v12, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 44
    .line 45
    const-string v6, "changeCurrentInputMethodEntry"

    .line 46
    .line 47
    invoke-interface {v3, v12, v6, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    check-cast v3, Lxhd;

    .line 52
    .line 53
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 54
    .line 55
    .line 56
    move-result-object v5

    .line 57
    invoke-static/range {p4 .. p4}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    move-object v2, v3

    .line 62
    const-string v3, "Set current input method entry: source=%s, entryChanged=%s, enablePersist=%b, %s"

    .line 63
    .line 64
    move-object/from16 v7, p1

    .line 65
    .line 66
    move-object/from16 v4, p2

    .line 67
    .line 68
    invoke-interface/range {v2 .. v7}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    move-object v3, v4

    .line 72
    move-object v2, v7

    .line 73
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 74
    .line 75
    .line 76
    move-result-wide v4

    .line 77
    if-eqz p4, :cond_3

    .line 78
    .line 79
    if-eqz v9, :cond_1

    .line 80
    .line 81
    invoke-static {v9}, Lpix;->a(Lpho;)Lpix;

    .line 82
    .line 83
    .line 84
    move-result-object v6

    .line 85
    goto :goto_1

    .line 86
    :cond_1
    move-object v6, v8

    .line 87
    :goto_1
    invoke-static {v2}, Lpix;->a(Lpho;)Lpix;

    .line 88
    .line 89
    .line 90
    move-result-object v7

    .line 91
    invoke-virtual {v7, v6}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    move-result v6

    .line 95
    if-nez v6, :cond_3

    .line 96
    .line 97
    iget-object v6, v1, Lpiq;->N:Lwyx;

    .line 98
    .line 99
    if-eqz v6, :cond_2

    .line 100
    .line 101
    iget-object v6, v1, Lpiq;->N:Lwyx;

    .line 102
    .line 103
    invoke-virtual {v6, v7}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v6

    .line 107
    if-nez v6, :cond_3

    .line 108
    .line 109
    :cond_2
    iget-object v6, v1, Lpiq;->n:Lpid;

    .line 110
    .line 111
    invoke-virtual {v7}, Lpix;->c()Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v7

    .line 115
    iget-object v6, v6, Lpid;->c:Lqzm;

    .line 116
    .line 117
    const v13, 0x7f140918

    .line 118
    .line 119
    .line 120
    invoke-virtual {v6, v13, v7}, Lcgm;->t(ILjava/lang/String;)V

    .line 121
    .line 122
    .line 123
    :cond_3
    invoke-virtual {v11}, Lxgw;->b()Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object v6

    .line 127
    check-cast v6, Lxhd;

    .line 128
    .line 129
    const/16 v7, 0xc9c

    .line 130
    .line 131
    const-string v11, "loadAdditionalImeDefsForCurrentEntry"

    .line 132
    .line 133
    const-string v13, "InputMethodEntryManager.java"

    .line 134
    .line 135
    invoke-interface {v6, v12, v11, v7, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    check-cast v6, Lxhd;

    .line 140
    .line 141
    const-string v7, "loadAdditionalImeDefsForCurrentEntry(): %s"

    .line 142
    .line 143
    invoke-interface {v6, v7, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    iget-object v6, v1, Lpiq;->K:Lwyx;

    .line 147
    .line 148
    if-eqz v6, :cond_4

    .line 149
    .line 150
    if-nez v10, :cond_6

    .line 151
    .line 152
    :cond_4
    if-eqz v9, :cond_5

    .line 153
    .line 154
    iget-object v6, v1, Lpiq;->R:Lphc;

    .line 155
    .line 156
    invoke-virtual {v6, v9}, Lphc;->a(Lpho;)Lwyx;

    .line 157
    .line 158
    .line 159
    move-result-object v6

    .line 160
    goto :goto_2

    .line 161
    :cond_5
    sget-object v6, Lxed;->a:Lwyx;

    .line 162
    .line 163
    :goto_2
    iput-object v6, v1, Lpiq;->K:Lwyx;

    .line 164
    .line 165
    :cond_6
    iget-object v6, v1, Lpiq;->R:Lphc;

    .line 166
    .line 167
    iget-boolean v7, v1, Lpiq;->z:Z

    .line 168
    .line 169
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 170
    .line 171
    .line 172
    move-result-object v11

    .line 173
    iget-object v11, v11, Lnqa;->b:Lycf;

    .line 174
    .line 175
    invoke-virtual {v6, v2, v7, v11}, Lphc;->c(Lpho;ZLyce;)Lycb;

    .line 176
    .line 177
    .line 178
    move-result-object v7

    .line 179
    invoke-interface {v7}, Lycb;->isDone()Z

    .line 180
    .line 181
    .line 182
    move-result v6

    .line 183
    const/4 v11, 0x0

    .line 184
    const/4 v12, 0x1

    .line 185
    if-eqz v6, :cond_8

    .line 186
    .line 187
    :try_start_0
    invoke-interface {v7}, Ljava/util/concurrent/Future;->isDone()Z

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    const-string v6, "Future was expected to be done: %s"

    .line 192
    .line 193
    invoke-static {v0, v6, v7}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    invoke-static {v7}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    check-cast v0, Lwyx;
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 201
    .line 202
    goto :goto_3

    .line 203
    :catch_0
    move-exception v0

    .line 204
    move-object/from16 v19, v0

    .line 205
    .line 206
    sget-object v0, Lpiq;->a:Lxhg;

    .line 207
    .line 208
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    const-string v16, "loadAdditionalImeDefsForCurrentEntry"

    .line 213
    .line 214
    const/16 v17, 0xcad

    .line 215
    .line 216
    const-string v14, "Failed to get additional ImeDefs"

    .line 217
    .line 218
    const-string v15, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 219
    .line 220
    move-object/from16 v18, v13

    .line 221
    .line 222
    move-object v13, v0

    .line 223
    invoke-static/range {v13 .. v19}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 224
    .line 225
    .line 226
    sget-object v0, Lxed;->a:Lwyx;

    .line 227
    .line 228
    :goto_3
    iget-object v6, v1, Lpiq;->K:Lwyx;

    .line 229
    .line 230
    invoke-static {v0, v6}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v0

    .line 234
    iput-object v8, v1, Lpiq;->I:Lpho;

    .line 235
    .line 236
    iput-object v8, v1, Lpiq;->J:Lpib;

    .line 237
    .line 238
    if-eqz v10, :cond_7

    .line 239
    .line 240
    if-eqz v0, :cond_7

    .line 241
    .line 242
    move v0, v11

    .line 243
    goto :goto_4

    .line 244
    :cond_7
    move v0, v12

    .line 245
    :goto_4
    invoke-virtual {v1, v2, v3, v0}, Lpiq;->X(Lpho;Lpib;Z)V

    .line 246
    .line 247
    .line 248
    iput-boolean v11, v1, Lpiq;->L:Z

    .line 249
    .line 250
    iput-object v8, v1, Lpiq;->K:Lwyx;

    .line 251
    .line 252
    sget-object v0, Lpis;->a:Lpis;

    .line 253
    .line 254
    invoke-virtual {v1, v0, v4, v5}, Lpiq;->aa(Lqif;J)V

    .line 255
    .line 256
    .line 257
    if-eqz p3, :cond_a

    .line 258
    .line 259
    invoke-interface/range {p3 .. p3}, Ljava/lang/Runnable;->run()V

    .line 260
    .line 261
    .line 262
    goto :goto_6

    .line 263
    :cond_8
    iput-object v8, v1, Lpiq;->I:Lpho;

    .line 264
    .line 265
    iput-object v8, v1, Lpiq;->J:Lpib;

    .line 266
    .line 267
    invoke-virtual {v1, v2, v3, v0}, Lpiq;->X(Lpho;Lpib;Z)V

    .line 268
    .line 269
    .line 270
    iget-boolean v0, v1, Lpiq;->L:Z

    .line 271
    .line 272
    if-nez v0, :cond_9

    .line 273
    .line 274
    if-eqz v10, :cond_9

    .line 275
    .line 276
    move v0, v11

    .line 277
    goto :goto_5

    .line 278
    :cond_9
    move v0, v12

    .line 279
    :goto_5
    iput-boolean v0, v1, Lpiq;->L:Z

    .line 280
    .line 281
    new-instance v0, Lpik;

    .line 282
    .line 283
    move-object/from16 v6, p3

    .line 284
    .line 285
    invoke-direct/range {v0 .. v6}, Lpik;-><init>(Lpiq;Lpho;Lpib;JLjava/lang/Runnable;)V

    .line 286
    .line 287
    .line 288
    sget-object v2, Lnqi;->a:Lnqi;

    .line 289
    .line 290
    new-instance v3, Lybp;

    .line 291
    .line 292
    invoke-direct {v3, v7, v0}, Lybp;-><init>(Lycb;Lybn;)V

    .line 293
    .line 294
    .line 295
    invoke-interface {v7, v3, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 296
    .line 297
    .line 298
    :cond_a
    :goto_6
    iget-object v0, v1, Lpiq;->l:Lqhw;

    .line 299
    .line 300
    sget-object v2, Lpir;->a:Lpir;

    .line 301
    .line 302
    invoke-virtual/range {p0 .. p1}, Lpiq;->w(Lpho;)Lxaf;

    .line 303
    .line 304
    .line 305
    move-result-object v3

    .line 306
    const/4 v4, 0x4

    .line 307
    new-array v4, v4, [Ljava/lang/Object;

    .line 308
    .line 309
    const/4 v5, 0x2

    .line 310
    aput-object v3, v4, v5

    .line 311
    .line 312
    iget-boolean v1, v1, Lpiq;->M:Z

    .line 313
    .line 314
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 315
    .line 316
    .line 317
    move-result-object v1

    .line 318
    aput-object v9, v4, v11

    .line 319
    .line 320
    aput-object p1, v4, v12

    .line 321
    .line 322
    const/4 v3, 0x3

    .line 323
    aput-object v1, v4, v3

    .line 324
    .line 325
    invoke-interface {v0, v2, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 326
    .line 327
    .line 328
    return-void
.end method

.method public final R(Lwyx;Z)V
    .locals 11

    .line 1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lpiq;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lxhd;

    .line 12
    .line 13
    const/16 v3, 0x73c

    .line 14
    .line 15
    const-string v4, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 16
    .line 17
    const-string v5, "changeEnabledInputMethodEntries"

    .line 18
    .line 19
    const-string v6, "InputMethodEntryManager.java"

    .line 20
    .line 21
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Lxhd;

    .line 26
    .line 27
    iget-boolean v3, p0, Lpiq;->y:Z

    .line 28
    .line 29
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    invoke-static {v0}, Lpid;->e(Ljava/util/Collection;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v7

    .line 37
    invoke-static {p1}, Lpid;->e(Ljava/util/Collection;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v8

    .line 41
    const-string v9, "Change enabled input method entries, useSystemLanguage=%s, old=%s, new=%s"

    .line 42
    .line 43
    invoke-interface {v2, v9, v3, v7, v8}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    const/4 v3, 0x0

    .line 51
    move v7, v3

    .line 52
    :goto_0
    if-ge v7, v2, :cond_1

    .line 53
    .line 54
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v8

    .line 58
    check-cast v8, Lpho;

    .line 59
    .line 60
    invoke-interface {v8}, Lpho;->i()Lskw;

    .line 61
    .line 62
    .line 63
    move-result-object v9

    .line 64
    invoke-interface {v8}, Lpho;->q()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v10

    .line 68
    invoke-static {p1, v9, v10}, Lpiq;->C(Ljava/util/Collection;Lskw;Ljava/lang/String;)Lpho;

    .line 69
    .line 70
    .line 71
    move-result-object v9

    .line 72
    if-nez v9, :cond_0

    .line 73
    .line 74
    invoke-virtual {p0, v8}, Lpiq;->ac(Lpho;)V

    .line 75
    .line 76
    .line 77
    :cond_0
    add-int/lit8 v7, v7, 0x1

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_1
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 81
    .line 82
    .line 83
    move-result v2

    .line 84
    move v7, v3

    .line 85
    :goto_1
    if-ge v7, v2, :cond_3

    .line 86
    .line 87
    invoke-interface {v0, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v8

    .line 91
    check-cast v8, Lpho;

    .line 92
    .line 93
    invoke-virtual {p1, v8}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 94
    .line 95
    .line 96
    move-result v9

    .line 97
    if-nez v9, :cond_2

    .line 98
    .line 99
    iget-object v9, p0, Lpiq;->k:Landroid/content/Context;

    .line 100
    .line 101
    invoke-static {v9}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 102
    .line 103
    .line 104
    move-result-object v9

    .line 105
    invoke-static {v8}, Lpjh;->c(Lpho;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v8

    .line 109
    invoke-virtual {v9, v8}, Lqzm;->w(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    :cond_2
    add-int/lit8 v7, v7, 0x1

    .line 113
    .line 114
    goto :goto_1

    .line 115
    :cond_3
    iget-boolean v0, p0, Lpiq;->y:Z

    .line 116
    .line 117
    if-eqz v0, :cond_4

    .line 118
    .line 119
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 120
    .line 121
    .line 122
    move-result v0

    .line 123
    :goto_2
    if-ge v3, v0, :cond_4

    .line 124
    .line 125
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    check-cast v2, Lpho;

    .line 130
    .line 131
    iget-object v7, p0, Lpiq;->k:Landroid/content/Context;

    .line 132
    .line 133
    const/4 v8, 0x1

    .line 134
    invoke-static {v7, v2, v8}, Lpjh;->d(Landroid/content/Context;Lpho;I)V

    .line 135
    .line 136
    .line 137
    add-int/lit8 v3, v3, 0x1

    .line 138
    .line 139
    goto :goto_2

    .line 140
    :cond_4
    if-eqz p2, :cond_6

    .line 141
    .line 142
    iget-object p2, p0, Lpiq;->n:Lpid;

    .line 143
    .line 144
    iget-boolean v0, p0, Lpiq;->y:Z

    .line 145
    .line 146
    if-eqz v0, :cond_5

    .line 147
    .line 148
    sget-object v0, Lxed;->a:Lwyx;

    .line 149
    .line 150
    goto :goto_3

    .line 151
    :cond_5
    move-object v0, p1

    .line 152
    :goto_3
    invoke-virtual {p2, v0}, Lpid;->h(Ljava/util/Collection;)V

    .line 153
    .line 154
    .line 155
    goto :goto_4

    .line 156
    :cond_6
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 157
    .line 158
    .line 159
    move-result-object p2

    .line 160
    check-cast p2, Lxhd;

    .line 161
    .line 162
    const/16 v0, 0x751

    .line 163
    .line 164
    invoke-interface {p2, v4, v5, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object p2

    .line 168
    check-cast p2, Lxhd;

    .line 169
    .line 170
    const-string v0, "Skip persist enabled input method entries"

    .line 171
    .line 172
    invoke-interface {p2, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 173
    .line 174
    .line 175
    :goto_4
    new-instance p2, Lrig;

    .line 176
    .line 177
    iget-object v0, p0, Lpiq;->aa:Lrig;

    .line 178
    .line 179
    invoke-direct {p2, v0, p1}, Lrig;-><init>(Lrig;Lwyx;)V

    .line 180
    .line 181
    .line 182
    iput-object p2, p0, Lpiq;->aa:Lrig;

    .line 183
    .line 184
    invoke-virtual {p0, p1}, Lpiq;->Y(Lwyx;)V

    .line 185
    .line 186
    .line 187
    return-void
.end method

.method public final S(Ljava/util/Collection;)V
    .locals 9

    .line 1
    sget-object v0, Lpiq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x8d1

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 12
    .line 13
    const-string v4, "disableTemporaryEnabledEntries"

    .line 14
    .line 15
    const-string v5, "InputMethodEntryManager.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    invoke-interface {v1}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, Lpiq;->N:Lwyx;

    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    if-eq v1, p1, :cond_0

    .line 32
    .line 33
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v6

    .line 37
    check-cast v6, Lxhd;

    .line 38
    .line 39
    const/16 v7, 0x8d4

    .line 40
    .line 41
    invoke-interface {v6, v3, v4, v7, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    check-cast v6, Lxhd;

    .line 46
    .line 47
    const-string v7, "The temporarily enabled entry tuples are changed"

    .line 48
    .line 49
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    new-instance v6, Loni;

    .line 53
    .line 54
    const/4 v7, 0x4

    .line 55
    invoke-direct {v6, v1, v7}, Loni;-><init>(Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    invoke-static {p1, v6}, Lwcs;->aV(Ljava/util/Collection;Lwrm;)Ljava/util/Collection;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    goto :goto_0

    .line 63
    :cond_0
    iput-object v2, p0, Lpiq;->N:Lwyx;

    .line 64
    .line 65
    :goto_0
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-nez v1, :cond_5

    .line 70
    .line 71
    invoke-static {}, Lphn;->a()Lwyx;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    new-instance v6, Ljava/util/ArrayList;

    .line 76
    .line 77
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 78
    .line 79
    .line 80
    invoke-static {}, Laakf;->l()Lpho;

    .line 81
    .line 82
    .line 83
    move-result-object v7

    .line 84
    if-eqz v7, :cond_1

    .line 85
    .line 86
    invoke-static {v7}, Lpix;->a(Lpho;)Lpix;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    :cond_1
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 95
    .line 96
    .line 97
    move-result v7

    .line 98
    if-eqz v7, :cond_4

    .line 99
    .line 100
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v7

    .line 104
    check-cast v7, Lpix;

    .line 105
    .line 106
    invoke-virtual {v7, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result v8

    .line 110
    if-eqz v8, :cond_2

    .line 111
    .line 112
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v7

    .line 116
    check-cast v7, Lxhd;

    .line 117
    .line 118
    const/16 v8, 0x8e9

    .line 119
    .line 120
    invoke-interface {v7, v3, v4, v8, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v7

    .line 124
    check-cast v7, Lxhd;

    .line 125
    .line 126
    const-string v8, "Current entry is listed in temporarilyEnabledEntryTuples"

    .line 127
    .line 128
    invoke-interface {v7, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_2
    iget-object v8, v7, Lpix;->a:Lskw;

    .line 133
    .line 134
    iget-object v7, v7, Lpix;->b:Ljava/lang/String;

    .line 135
    .line 136
    invoke-static {v1, v8, v7}, Lpiq;->C(Ljava/util/Collection;Lskw;Ljava/lang/String;)Lpho;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    if-eqz v7, :cond_3

    .line 141
    .line 142
    invoke-interface {v6, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    :cond_3
    :goto_2
    goto :goto_1

    .line 146
    :cond_4
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 147
    .line 148
    .line 149
    move-result p1

    .line 150
    if-nez p1, :cond_6

    .line 151
    .line 152
    new-instance p1, Loni;

    .line 153
    .line 154
    const/4 v0, 0x5

    .line 155
    invoke-direct {p1, v6, v0}, Loni;-><init>(Ljava/lang/Object;I)V

    .line 156
    .line 157
    .line 158
    invoke-static {v1, p1}, Lwcs;->at(Ljava/lang/Iterable;Lwrm;)Ljava/lang/Iterable;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    invoke-static {p1}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    new-instance v0, Lrig;

    .line 167
    .line 168
    iget-object v1, p0, Lpiq;->aa:Lrig;

    .line 169
    .line 170
    invoke-direct {v0, v1, p1}, Lrig;-><init>(Lrig;Lwyx;)V

    .line 171
    .line 172
    .line 173
    iput-object v0, p0, Lpiq;->aa:Lrig;

    .line 174
    .line 175
    invoke-virtual {p0, p1}, Lpiq;->Y(Lwyx;)V

    .line 176
    .line 177
    .line 178
    goto :goto_3

    .line 179
    :cond_5
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    check-cast p0, Lxhd;

    .line 184
    .line 185
    const/16 p1, 0x8de

    .line 186
    .line 187
    invoke-interface {p0, v3, v4, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    check-cast p0, Lxhd;

    .line 192
    .line 193
    const-string p1, "There is no temporarily enabled entries to be disabled"

    .line 194
    .line 195
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    :cond_6
    :goto_3
    return-void
.end method

.method public final T(Ljava/util/List;Lxad;)V
    .locals 11

    .line 1
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    if-eqz v0, :cond_11

    .line 4
    .line 5
    sget-object v0, Lskz;->a:Ljava/util/regex/Pattern;

    .line 6
    .line 7
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    sget-object v0, Lxed;->a:Lwyx;

    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    new-instance v0, Lwys;

    .line 18
    .line 19
    const/4 v2, 0x4

    .line 20
    invoke-direct {v0, v2}, Lwym;-><init>(I)V

    .line 21
    .line 22
    .line 23
    sget-object v2, Lsky;->a:Lwyx;

    .line 24
    .line 25
    move-object v3, v2

    .line 26
    check-cast v3, Lxed;

    .line 27
    .line 28
    iget v3, v3, Lxed;->d:I

    .line 29
    .line 30
    move v4, v1

    .line 31
    :goto_0
    if-ge v4, v3, :cond_2

    .line 32
    .line 33
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    check-cast v5, Lskw;

    .line 38
    .line 39
    iget-object v6, v5, Lskw;->j:Ljava/lang/String;

    .line 40
    .line 41
    invoke-interface {p1, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v6

    .line 45
    if-eqz v6, :cond_1

    .line 46
    .line 47
    invoke-virtual {v0, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    :goto_1
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    const/4 v3, 0x1

    .line 62
    if-nez v2, :cond_6

    .line 63
    .line 64
    iget-object v2, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 65
    .line 66
    iget-object v4, p0, Lpiq;->k:Landroid/content/Context;

    .line 67
    .line 68
    iget-object v5, p0, Lpiq;->Z:Llhc;

    .line 69
    .line 70
    invoke-virtual {v2, v4, v5}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->f(Landroid/content/Context;Llhc;)Lvpd;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    move-object v4, v0

    .line 75
    check-cast v4, Lxed;

    .line 76
    .line 77
    iget v4, v4, Lxed;->d:I

    .line 78
    .line 79
    move v5, v1

    .line 80
    move v6, v5

    .line 81
    :goto_2
    if-ge v5, v4, :cond_5

    .line 82
    .line 83
    invoke-interface {v0, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v7

    .line 87
    check-cast v7, Lskw;

    .line 88
    .line 89
    iget-object v8, v7, Lskw;->n:Ljava/lang/String;

    .line 90
    .line 91
    invoke-virtual {v2, v8}, Lvpd;->b(Ljava/lang/String;)Lskw;

    .line 92
    .line 93
    .line 94
    move-result-object v8

    .line 95
    if-nez v8, :cond_3

    .line 96
    .line 97
    new-instance v8, Lsku;

    .line 98
    .line 99
    invoke-direct {v8, v7}, Lsku;-><init>(Lskw;)V

    .line 100
    .line 101
    .line 102
    invoke-static {v8, v2}, Lskw;->K(Lsku;Lvpd;)Lskw;

    .line 103
    .line 104
    .line 105
    move-result-object v8

    .line 106
    :cond_3
    if-eqz v8, :cond_4

    .line 107
    .line 108
    invoke-virtual {p2, v8}, Lxad;->h(Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    move v6, v3

    .line 112
    :cond_4
    add-int/lit8 v5, v5, 0x1

    .line 113
    .line 114
    goto :goto_2

    .line 115
    :cond_5
    if-nez v6, :cond_11

    .line 116
    .line 117
    :cond_6
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 118
    .line 119
    iget-object v2, p0, Lpiq;->k:Landroid/content/Context;

    .line 120
    .line 121
    iget-object p0, p0, Lpiq;->Z:Llhc;

    .line 122
    .line 123
    invoke-virtual {v0, v2, p0}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->e(Landroid/content/Context;Llhc;)Ljava/util/List;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 132
    .line 133
    .line 134
    move-result v0

    .line 135
    move v2, v1

    .line 136
    :goto_3
    if-ge v2, v0, :cond_8

    .line 137
    .line 138
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    check-cast v4, Lskw;

    .line 143
    .line 144
    iget-object v5, v4, Lskw;->j:Ljava/lang/String;

    .line 145
    .line 146
    invoke-interface {p1, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result v5

    .line 150
    if-eqz v5, :cond_7

    .line 151
    .line 152
    invoke-virtual {p2, v4}, Lxad;->h(Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    :cond_7
    add-int/lit8 v2, v2, 0x1

    .line 156
    .line 157
    goto :goto_3

    .line 158
    :cond_8
    new-instance v0, Lazq;

    .line 159
    .line 160
    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    .line 161
    .line 162
    .line 163
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 164
    .line 165
    .line 166
    move-result-object v2

    .line 167
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 168
    .line 169
    .line 170
    move-result v4

    .line 171
    if-eqz v4, :cond_a

    .line 172
    .line 173
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v4

    .line 177
    check-cast v4, Ljava/lang/String;

    .line 178
    .line 179
    sget-object v5, Lskx;->a:Lwze;

    .line 180
    .line 181
    invoke-virtual {v5, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v4

    .line 185
    check-cast v4, [Ljava/lang/String;

    .line 186
    .line 187
    if-eqz v4, :cond_9

    .line 188
    .line 189
    invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 190
    .line 191
    .line 192
    move-result-object v4

    .line 193
    goto :goto_5

    .line 194
    :cond_9
    sget-object v4, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 195
    .line 196
    :goto_5
    invoke-virtual {v0, v4}, Lazq;->addAll(Ljava/util/Collection;)Z

    .line 197
    .line 198
    .line 199
    goto :goto_4

    .line 200
    :cond_a
    new-instance v2, Ljava/util/ArrayList;

    .line 201
    .line 202
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 203
    .line 204
    .line 205
    new-instance v4, Lazp;

    .line 206
    .line 207
    invoke-direct {v4, v0}, Lazp;-><init>(Lazq;)V

    .line 208
    .line 209
    .line 210
    :goto_6
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 211
    .line 212
    .line 213
    move-result v0

    .line 214
    if-eqz v0, :cond_11

    .line 215
    .line 216
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    check-cast v0, Ljava/lang/String;

    .line 221
    .line 222
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 223
    .line 224
    .line 225
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 226
    .line 227
    .line 228
    move-result v5

    .line 229
    move v6, v1

    .line 230
    move v7, v6

    .line 231
    :goto_7
    if-ge v6, v5, :cond_f

    .line 232
    .line 233
    invoke-interface {p0, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v8

    .line 237
    check-cast v8, Lskw;

    .line 238
    .line 239
    iget-object v9, v8, Lskw;->g:Ljava/lang/String;

    .line 240
    .line 241
    invoke-virtual {v0, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    move-result v9

    .line 245
    if-eqz v9, :cond_e

    .line 246
    .line 247
    iget-object v9, v8, Lskw;->j:Ljava/lang/String;

    .line 248
    .line 249
    invoke-interface {p1, v9}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    move-result v10

    .line 253
    if-eqz v10, :cond_b

    .line 254
    .line 255
    invoke-virtual {p2, v8}, Lxad;->h(Ljava/lang/Object;)V

    .line 256
    .line 257
    .line 258
    goto :goto_8

    .line 259
    :cond_b
    if-nez v7, :cond_d

    .line 260
    .line 261
    invoke-static {v9}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 262
    .line 263
    .line 264
    move-result v7

    .line 265
    if-eqz v7, :cond_c

    .line 266
    .line 267
    invoke-virtual {v2, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 268
    .line 269
    .line 270
    :cond_c
    move v7, v1

    .line 271
    goto :goto_9

    .line 272
    :cond_d
    :goto_8
    move v7, v3

    .line 273
    :cond_e
    :goto_9
    add-int/lit8 v6, v6, 0x1

    .line 274
    .line 275
    goto :goto_7

    .line 276
    :cond_f
    if-nez v7, :cond_10

    .line 277
    .line 278
    invoke-virtual {p2, v2}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 279
    .line 280
    .line 281
    :cond_10
    goto :goto_6

    .line 282
    :cond_11
    return-void
.end method

.method public final U([Lskw;Lxad;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 6
    .line 7
    if-eqz v2, :cond_e

    .line 8
    .line 9
    array-length v2, v1

    .line 10
    const/4 v3, 0x0

    .line 11
    move v4, v3

    .line 12
    :goto_0
    if-ge v4, v2, :cond_e

    .line 13
    .line 14
    aget-object v5, v1, v4

    .line 15
    .line 16
    sget-object v6, Lskw;->d:Lskw;

    .line 17
    .line 18
    invoke-static {v5, v6}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v6

    .line 22
    if-nez v6, :cond_e

    .line 23
    .line 24
    iget-object v6, v0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 25
    .line 26
    iget-object v7, v0, Lpiq;->k:Landroid/content/Context;

    .line 27
    .line 28
    iget-object v8, v0, Lpiq;->Z:Llhc;

    .line 29
    .line 30
    if-nez v7, :cond_0

    .line 31
    .line 32
    const-string v9, "context"

    .line 33
    .line 34
    invoke-static {v9}, Lacyo;->i(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    if-nez v5, :cond_1

    .line 38
    .line 39
    const-string v9, "languageTag"

    .line 40
    .line 41
    invoke-static {v9}, Lacyo;->i(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    :cond_1
    invoke-static {v5}, Lqev;->b(Lskw;)Lxaf;

    .line 45
    .line 46
    .line 47
    move-result-object v9

    .line 48
    invoke-virtual {v9}, Lxaf;->k()Lxfo;

    .line 49
    .line 50
    .line 51
    move-result-object v9

    .line 52
    const-string v10, "iterator(...)"

    .line 53
    .line 54
    invoke-static {v9, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    :goto_1
    invoke-virtual {v9}, Lxfo;->hasNext()Z

    .line 58
    .line 59
    .line 60
    move-result v10

    .line 61
    if-eqz v10, :cond_2

    .line 62
    .line 63
    invoke-virtual {v9}, Lxfo;->next()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v10

    .line 67
    const-string v12, "next(...)"

    .line 68
    .line 69
    invoke-static {v10, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    check-cast v10, Lskw;

    .line 73
    .line 74
    iget-object v10, v10, Lskw;->n:Ljava/lang/String;

    .line 75
    .line 76
    const-string v12, "toString(...)"

    .line 77
    .line 78
    invoke-static {v10, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v6, v10}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 82
    .line 83
    .line 84
    move-result-object v10

    .line 85
    if-nez v10, :cond_9

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_2
    iget-object v9, v5, Lskw;->i:Ljava/lang/String;

    .line 89
    .line 90
    if-eqz v9, :cond_3

    .line 91
    .line 92
    invoke-interface {v9}, Ljava/lang/CharSequence;->length()I

    .line 93
    .line 94
    .line 95
    move-result v10

    .line 96
    if-eqz v10, :cond_3

    .line 97
    .line 98
    const/4 v10, 0x1

    .line 99
    goto :goto_2

    .line 100
    :cond_3
    move v10, v3

    .line 101
    :goto_2
    iget-object v6, v6, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->a:Ljava/util/Map;

    .line 102
    .line 103
    invoke-interface {v6}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    const/4 v12, 0x0

    .line 112
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 113
    .line 114
    .line 115
    move-result v13

    .line 116
    if-eqz v13, :cond_8

    .line 117
    .line 118
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v13

    .line 122
    check-cast v13, Ljava/util/Map$Entry;

    .line 123
    .line 124
    iget-object v14, v5, Lskw;->g:Ljava/lang/String;

    .line 125
    .line 126
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v15

    .line 130
    check-cast v15, Ljava/lang/String;

    .line 131
    .line 132
    new-instance v11, Lsku;

    .line 133
    .line 134
    invoke-direct {v11}, Lsku;-><init>()V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v11, v15}, Lsku;->g(Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    iget-object v11, v11, Lsku;->b:Ljava/lang/String;

    .line 141
    .line 142
    invoke-static {v14, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result v11

    .line 146
    if-eqz v11, :cond_7

    .line 147
    .line 148
    if-nez v12, :cond_4

    .line 149
    .line 150
    invoke-interface {v13}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v11

    .line 154
    move-object v12, v11

    .line 155
    check-cast v12, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 156
    .line 157
    :cond_4
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v11

    .line 161
    check-cast v11, Ljava/lang/String;

    .line 162
    .line 163
    invoke-static {v11}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 164
    .line 165
    .line 166
    move-result-object v14

    .line 167
    if-nez v14, :cond_5

    .line 168
    .line 169
    new-instance v14, Lsku;

    .line 170
    .line 171
    invoke-direct {v14}, Lsku;-><init>()V

    .line 172
    .line 173
    .line 174
    invoke-virtual {v14, v11}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 175
    .line 176
    .line 177
    move-result-object v14

    .line 178
    :cond_5
    const-string v11, "fromString(...)"

    .line 179
    .line 180
    invoke-static {v14, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    if-eqz v10, :cond_6

    .line 184
    .line 185
    iget-object v11, v14, Lskw;->i:Ljava/lang/String;

    .line 186
    .line 187
    invoke-static {v11}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 188
    .line 189
    .line 190
    move-result v11

    .line 191
    if-eqz v11, :cond_7

    .line 192
    .line 193
    invoke-virtual {v14}, Lskw;->c()Lskw;

    .line 194
    .line 195
    .line 196
    move-result-object v11

    .line 197
    iget-object v11, v11, Lskw;->i:Ljava/lang/String;

    .line 198
    .line 199
    invoke-static {v9, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 200
    .line 201
    .line 202
    move-result v11

    .line 203
    if-eqz v11, :cond_7

    .line 204
    .line 205
    :cond_6
    invoke-interface {v13}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-result-object v5

    .line 209
    move-object v10, v5

    .line 210
    check-cast v10, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 211
    .line 212
    goto :goto_4

    .line 213
    :cond_7
    goto :goto_3

    .line 214
    :cond_8
    move-object v10, v12

    .line 215
    :cond_9
    :goto_4
    if-eqz v10, :cond_b

    .line 216
    .line 217
    invoke-static {v7, v10}, Lqev;->c(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;)Z

    .line 218
    .line 219
    .line 220
    move-result v5

    .line 221
    if-eqz v5, :cond_b

    .line 222
    .line 223
    if-eqz v8, :cond_a

    .line 224
    .line 225
    iget-object v5, v10, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->a:Ljava/lang/String;

    .line 226
    .line 227
    invoke-virtual {v8, v5, v3}, Llhc;->q(Ljava/lang/String;Z)Z

    .line 228
    .line 229
    .line 230
    move-result v5

    .line 231
    if-eqz v5, :cond_b

    .line 232
    .line 233
    :cond_a
    iget-object v5, v10, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->a:Ljava/lang/String;

    .line 234
    .line 235
    invoke-static {v5}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 236
    .line 237
    .line 238
    move-result-object v6

    .line 239
    if-nez v6, :cond_c

    .line 240
    .line 241
    new-instance v6, Lsku;

    .line 242
    .line 243
    invoke-direct {v6}, Lsku;-><init>()V

    .line 244
    .line 245
    .line 246
    invoke-virtual {v6, v5}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    goto :goto_5

    .line 251
    :cond_b
    const/4 v6, 0x0

    .line 252
    :cond_c
    :goto_5
    if-eqz v6, :cond_d

    .line 253
    .line 254
    const/4 v5, 0x0

    .line 255
    invoke-virtual {v0, v6, v5}, Lpiq;->ak(Lskw;Ljava/lang/String;)Z

    .line 256
    .line 257
    .line 258
    move-result v5

    .line 259
    if-nez v5, :cond_d

    .line 260
    .line 261
    move-object/from16 v5, p2

    .line 262
    .line 263
    invoke-virtual {v5, v6}, Lxad;->h(Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    :cond_d
    add-int/lit8 v4, v4, 0x1

    .line 267
    .line 268
    goto/16 :goto_0

    .line 269
    .line 270
    :cond_e
    return-void
.end method

.method public final V()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lpiq;->O()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lpiq;->B:Lqpd;

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    new-instance v0, Lpai;

    .line 9
    .line 10
    const/16 v1, 0x14

    .line 11
    .line 12
    invoke-direct {v0, p0, v1}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 13
    .line 14
    .line 15
    const/4 v1, 0x2

    .line 16
    new-array v1, v1, [Lqpc;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    sget-object v3, Lpiq;->d:Lqpc;

    .line 20
    .line 21
    aput-object v3, v1, v2

    .line 22
    .line 23
    const/4 v2, 0x1

    .line 24
    sget-object v3, Lphc;->b:Lphb;

    .line 25
    .line 26
    aput-object v3, v1, v2

    .line 27
    .line 28
    invoke-static {v0, v1}, Lqpg;->b(Ljava/lang/Runnable;[Lqpc;)Lqpd;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iput-object v0, p0, Lpiq;->B:Lqpd;

    .line 33
    .line 34
    sget-object p0, Lnqi;->a:Lnqi;

    .line 35
    .line 36
    invoke-virtual {v0, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 37
    .line 38
    .line 39
    :cond_0
    return-void
.end method

.method public final W(Ljava/lang/String;Z)V
    .locals 3

    .line 1
    sget-object v0, Lpir;->b:Lpir;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    const/4 v1, 0x2

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    aput-object p2, v1, p1

    .line 15
    .line 16
    iget-object p0, p0, Lpiq;->l:Lqhw;

    .line 17
    .line 18
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method final X(Lpho;Lpib;Z)V
    .locals 2

    .line 1
    invoke-interface {p1}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->z:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lpiy;->a:Lpiy;

    .line 10
    .line 11
    invoke-static {v0}, Lqpg;->g(Lqpc;)Z

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object v0, Lpiy;->a:Lpiy;

    .line 16
    .line 17
    invoke-static {v0}, Lqpg;->h(Lqpc;)Z

    .line 18
    .line 19
    .line 20
    :goto_0
    invoke-static {p1, p2, p3}, Lphf;->h(Lpho;Lpib;Z)V

    .line 21
    .line 22
    .line 23
    iget-boolean p1, p0, Lpiq;->u:Z

    .line 24
    .line 25
    if-nez p1, :cond_1

    .line 26
    .line 27
    sget-object p1, Lpiq;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lxhd;

    .line 34
    .line 35
    const/16 p2, 0xd30

    .line 36
    .line 37
    const-string p3, "InputMethodEntryManager.java"

    .line 38
    .line 39
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 40
    .line 41
    const-string v1, "notifyCurrentInputMethodEntryNotification"

    .line 42
    .line 43
    invoke-interface {p1, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    check-cast p1, Lxhd;

    .line 48
    .line 49
    const-string p2, "Notify InputMethodEntryManager initialized"

    .line 50
    .line 51
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    const/4 p1, 0x1

    .line 55
    iput-boolean p1, p0, Lpiq;->u:Z

    .line 56
    .line 57
    sget-object p1, Lpiq;->c:Lqpc;

    .line 58
    .line 59
    invoke-static {p1}, Lqpg;->g(Lqpc;)Z

    .line 60
    .line 61
    .line 62
    :cond_1
    invoke-virtual {p0}, Lpiq;->ah()V

    .line 63
    .line 64
    .line 65
    return-void
.end method

.method public final Y(Lwyx;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpiq;->R:Lphc;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lphc;->g(Lwyx;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    new-instance v1, Lphn;

    .line 11
    .line 12
    invoke-direct {v1, p1}, Lphn;-><init>(Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    const-string p1, "EnabledInputMethodEntriesNotification.notify->NotificationCenter.notify"

    .line 16
    .line 17
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 24
    .line 25
    .line 26
    iget-boolean p1, p0, Lpiq;->M:Z

    .line 27
    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    iget-object p0, p0, Lpiq;->n:Lpid;

    .line 31
    .line 32
    invoke-static {}, Lpiq;->aC()Lxaf;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    invoke-interface {p1}, Ljava/util/Set;->isEmpty()Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    const-string p1, ""

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    const-string v0, ";"

    .line 46
    .line 47
    const/4 v1, 0x0

    .line 48
    invoke-static {v0, p1, v1}, Lslw;->C(Ljava/lang/CharSequence;Ljava/lang/Iterable;Lwqz;)Ljava/lang/CharSequence;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    :goto_0
    iget-object p0, p0, Lpid;->c:Lqzm;

    .line 57
    .line 58
    const v0, 0x7f14097a

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0, v0, p1}, Lcgm;->t(ILjava/lang/String;)V

    .line 62
    .line 63
    .line 64
    :cond_1
    return-void

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public final Z(Ljava/util/Collection;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lpiq;->G:Lazo;

    .line 4
    .line 5
    invoke-static {p0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Lwze;->js()Lxaf;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-eqz p1, :cond_2

    .line 22
    .line 23
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Ljava/util/Map$Entry;

    .line 28
    .line 29
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lskw;

    .line 34
    .line 35
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Lazq;

    .line 40
    .line 41
    invoke-static {v0, p1}, Lpiq;->aw(Lskw;Lazq;)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_2

    .line 54
    .line 55
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    check-cast v0, Lskw;

    .line 60
    .line 61
    iget-object v1, p0, Lpiq;->G:Lazo;

    .line 62
    .line 63
    invoke-virtual {v1, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    check-cast v1, Lazq;

    .line 68
    .line 69
    if-eqz v1, :cond_1

    .line 70
    .line 71
    invoke-static {v0, v1}, Lpiq;->aw(Lskw;Lazq;)V

    .line 72
    .line 73
    .line 74
    :cond_1
    goto :goto_1

    .line 75
    :cond_2
    return-void
.end method

.method public final a(Lskw;)Lpho;
    .locals 11

    .line 1
    iget-object p0, p1, Lskw;->g:Ljava/lang/String;

    .line 2
    .line 3
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_9

    .line 8
    .line 9
    const-string v0, "und"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_9

    .line 16
    .line 17
    invoke-static {}, Lphn;->a()Lwyx;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-static {}, Lphn;->a()Lwyx;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    new-instance v2, Loxp;

    .line 26
    .line 27
    const/4 v3, 0x4

    .line 28
    invoke-direct {v2, v3}, Loxp;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v1, v2}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    const/4 v3, -0x1

    .line 40
    const/4 v4, 0x0

    .line 41
    move v5, v3

    .line 42
    move v6, v5

    .line 43
    move v7, v4

    .line 44
    move v4, v6

    .line 45
    :goto_0
    if-ge v7, v2, :cond_5

    .line 46
    .line 47
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v8

    .line 51
    check-cast v8, Lskw;

    .line 52
    .line 53
    invoke-virtual {p1, v8}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result v9

    .line 57
    if-eqz v9, :cond_0

    .line 58
    .line 59
    move v3, v7

    .line 60
    goto :goto_2

    .line 61
    :cond_0
    iget-object v9, v8, Lskw;->g:Ljava/lang/String;

    .line 62
    .line 63
    invoke-static {p0, v9}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 64
    .line 65
    .line 66
    move-result v9

    .line 67
    if-eqz v9, :cond_4

    .line 68
    .line 69
    if-gez v3, :cond_4

    .line 70
    .line 71
    iget-object v9, p1, Lskw;->i:Ljava/lang/String;

    .line 72
    .line 73
    iget-object v10, v8, Lskw;->i:Ljava/lang/String;

    .line 74
    .line 75
    invoke-static {v9, v10}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 76
    .line 77
    .line 78
    move-result v9

    .line 79
    if-eqz v9, :cond_2

    .line 80
    .line 81
    iget-object v8, v8, Lskw;->j:Ljava/lang/String;

    .line 82
    .line 83
    iget-object v9, p1, Lskw;->j:Ljava/lang/String;

    .line 84
    .line 85
    invoke-static {v8, v9}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 86
    .line 87
    .line 88
    move-result v8

    .line 89
    if-eqz v8, :cond_1

    .line 90
    .line 91
    move v3, v7

    .line 92
    goto :goto_1

    .line 93
    :cond_1
    if-gez v5, :cond_4

    .line 94
    .line 95
    move v5, v7

    .line 96
    goto :goto_1

    .line 97
    :cond_2
    iget-object v9, p1, Lskw;->j:Ljava/lang/String;

    .line 98
    .line 99
    iget-object v8, v8, Lskw;->j:Ljava/lang/String;

    .line 100
    .line 101
    invoke-static {v9, v8}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 102
    .line 103
    .line 104
    move-result v8

    .line 105
    if-eqz v8, :cond_3

    .line 106
    .line 107
    if-gez v4, :cond_4

    .line 108
    .line 109
    move v4, v7

    .line 110
    goto :goto_1

    .line 111
    :cond_3
    if-gez v6, :cond_4

    .line 112
    .line 113
    move v6, v7

    .line 114
    :cond_4
    :goto_1
    add-int/lit8 v7, v7, 0x1

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_5
    if-gez v3, :cond_8

    .line 118
    .line 119
    if-ltz v4, :cond_6

    .line 120
    .line 121
    move v3, v4

    .line 122
    goto :goto_2

    .line 123
    :cond_6
    if-gez v5, :cond_7

    .line 124
    .line 125
    move v3, v6

    .line 126
    goto :goto_2

    .line 127
    :cond_7
    move v3, v5

    .line 128
    :cond_8
    :goto_2
    if-ltz v3, :cond_9

    .line 129
    .line 130
    invoke-virtual {v0, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    check-cast p0, Lpho;

    .line 135
    .line 136
    goto :goto_3

    .line 137
    :cond_9
    const/4 p0, 0x0

    .line 138
    :goto_3
    return-object p0
.end method

.method public final aa(Lqif;J)V
    .locals 2

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    sub-long/2addr v0, p2

    .line 6
    iget-object p0, p0, Lpiq;->l:Lqhw;

    .line 7
    .line 8
    invoke-interface {p0, p1, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final ab()V
    .locals 6

    .line 1
    iget-object v0, p0, Lpiq;->v:Lphv;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lpiq;->n:Lpid;

    .line 6
    .line 7
    invoke-virtual {v0}, Lpid;->c()Lxaf;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sget-object v1, Lpiq;->a:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    check-cast v1, Lxhd;

    .line 18
    .line 19
    const/16 v2, 0xe95

    .line 20
    .line 21
    const-string v3, "InputMethodEntryManager.java"

    .line 22
    .line 23
    const-string v4, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 24
    .line 25
    const-string v5, "reloadInputMethodEntryPreferencesImpl"

    .line 26
    .line 27
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Lxhd;

    .line 32
    .line 33
    const-string v2, "reloadInputMethodEntryPreferencesImpl: %s"

    .line 34
    .line 35
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-eqz v1, :cond_0

    .line 43
    .line 44
    invoke-virtual {p0}, Lpiq;->af()V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0}, Lpiq;->K()Lxaf;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const/4 v1, 0x1

    .line 52
    invoke-direct {p0, v0, v1}, Lpiq;->ax(Lxaf;Z)V

    .line 53
    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_0
    invoke-virtual {p0}, Lpiq;->ag()V

    .line 57
    .line 58
    .line 59
    const/4 v1, 0x0

    .line 60
    invoke-direct {p0, v0, v1}, Lpiq;->ax(Lxaf;Z)V

    .line 61
    .line 62
    .line 63
    :cond_1
    :goto_0
    return-void
.end method

.method public final ac(Lpho;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lpiq;->i:Lbar;

    .line 2
    .line 3
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    monitor-enter v0

    .line 8
    :try_start_0
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lpiq;->n:Lpid;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-virtual {p0, p1, v1}, Lpid;->i(Lpix;Ljava/util/Collection;)V

    .line 15
    .line 16
    .line 17
    monitor-exit v0

    .line 18
    return-void

    .line 19
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    throw p0

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    goto :goto_0
.end method

.method public final ad(Ljava/util/Collection;Ljava/lang/String;)V
    .locals 5

    .line 1
    sget-object v0, Lpiq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xb68

    .line 10
    .line 11
    const-string v2, "InputMethodEntryManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 14
    .line 15
    const-string v4, "resetLanguages"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const-string v1, "resetLanguages() debounced: languages=%s, conditionName=%s"

    .line 24
    .line 25
    invoke-interface {v0, v1, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    if-nez p1, :cond_0

    .line 29
    .line 30
    const/4 p1, 0x1

    .line 31
    iput-boolean p1, p0, Lpiq;->q:Z

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget-boolean v0, p0, Lpiq;->q:Z

    .line 35
    .line 36
    if-nez v0, :cond_1

    .line 37
    .line 38
    iget-object v0, p0, Lpiq;->o:Ljava/util/Set;

    .line 39
    .line 40
    invoke-interface {v0, p1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 41
    .line 42
    .line 43
    :cond_1
    :goto_0
    if-eqz p2, :cond_2

    .line 44
    .line 45
    iget-object p1, p0, Lpiq;->p:Ljava/util/Set;

    .line 46
    .line 47
    invoke-interface {p1, p2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    :cond_2
    iget-object p1, p0, Lpiq;->r:Lycb;

    .line 51
    .line 52
    if-eqz p1, :cond_3

    .line 53
    .line 54
    const/4 p2, 0x0

    .line 55
    invoke-interface {p1, p2}, Lycb;->cancel(Z)Z

    .line 56
    .line 57
    .line 58
    :cond_3
    sget-object p1, Lnqi;->b:Lnqi;

    .line 59
    .line 60
    new-instance p2, Lnuc;

    .line 61
    .line 62
    const/16 v0, 0xe

    .line 63
    .line 64
    invoke-direct {p2, p0, v0}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 65
    .line 66
    .line 67
    invoke-interface {p1, p2}, Lycf;->hV(Ljava/lang/Runnable;)Lycb;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    iput-object p1, p0, Lpiq;->r:Lycb;

    .line 72
    .line 73
    return-void
.end method

.method public final ae(Landroid/os/IBinder;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p1, 0x0

    .line 4
    iput-object p1, p0, Lpiq;->af:Ljava/lang/ref/WeakReference;

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object v0, p0, Lpiq;->af:Ljava/lang/ref/WeakReference;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-object v0, p0, Lpiq;->af:Ljava/lang/ref/WeakReference;

    .line 12
    .line 13
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    if-eq v0, p1, :cond_2

    .line 18
    .line 19
    :cond_1
    new-instance v0, Ljava/lang/ref/WeakReference;

    .line 20
    .line 21
    invoke-direct {v0, p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lpiq;->af:Ljava/lang/ref/WeakReference;

    .line 25
    .line 26
    :cond_2
    :goto_0
    return-void
.end method

.method public final af()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpiq;->y:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    iput-boolean v0, p0, Lpiq;->y:Z

    .line 7
    .line 8
    iget-object v0, p0, Lpiq;->ah:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    new-instance v1, Lpai;

    .line 11
    .line 12
    const/16 v2, 0x12

    .line 13
    .line 14
    invoke-direct {v1, p0, v2}, Lpai;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    invoke-static {}, Lskw;->J()[Lskw;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iput-object v0, p0, Lpiq;->P:[Lskw;

    .line 25
    .line 26
    :cond_0
    return-void
.end method

.method public final ag()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpiq;->y:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    iput-boolean v0, p0, Lpiq;->y:Z

    .line 7
    .line 8
    iget-object v0, p0, Lpiq;->ah:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    new-instance v1, Lnuc;

    .line 11
    .line 12
    const/16 v2, 0xd

    .line 13
    .line 14
    invoke-direct {v1, p0, v2}, Lnuc;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Lpiq;->P()V

    .line 21
    .line 22
    .line 23
    sget-object v0, Lpiq;->ab:[Lskw;

    .line 24
    .line 25
    iput-object v0, p0, Lpiq;->P:[Lskw;

    .line 26
    .line 27
    :cond_0
    return-void
.end method

.method public final ah()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lpiq;->az()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const-class v1, Lphf;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lphf;

    .line 18
    .line 19
    const/4 v1, 0x0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object v0, v0, Lphf;->a:Lpho;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move-object v0, v1

    .line 26
    :goto_0
    if-eqz v0, :cond_1

    .line 27
    .line 28
    iget-object p0, p0, Lpiq;->ag:Ljava/util/concurrent/atomic/AtomicReference;

    .line 29
    .line 30
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lyco;

    .line 35
    .line 36
    if-eqz p0, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lyco;->n(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    :cond_1
    return-void
.end method

.method public final ai(Lpio;Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lpiq;->y:Z

    .line 2
    .line 3
    new-instance v1, Lpij;

    .line 4
    .line 5
    invoke-direct {v1, p0, p1, v0}, Lpij;-><init>(Lpiq;Lpio;Z)V

    .line 6
    .line 7
    .line 8
    invoke-direct {p0, p1, v1, p2}, Lpiq;->ay(Lpio;Lybn;Z)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final aj(Landroid/content/Context;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lpiq;->x:Lnxw;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lnxw;->a(Landroid/content/Context;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final ak(Lskw;Ljava/lang/String;)Z
    .locals 2

    .line 1
    iget-object p0, p0, Lpiq;->T:Lxaf;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxaf;->k()Lxfo;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lpix;

    .line 18
    .line 19
    iget-object v1, v0, Lpix;->a:Lskw;

    .line 20
    .line 21
    invoke-virtual {v1, p1}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    iget-object v0, v0, Lpix;->b:Ljava/lang/String;

    .line 28
    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-static {v0, p2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    :cond_0
    const/4 p0, 0x1

    .line 38
    goto :goto_1

    .line 39
    :cond_1
    goto :goto_0

    .line 40
    :cond_2
    const/4 p0, 0x0

    .line 41
    :goto_1
    return p0
.end method

.method public final al(I)Z
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lpiq;->k:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {p0, p1}, Lomk;->o(Landroid/content/Context;I)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method

.method public final an(Lskw;Lysr;Lyce;)Lycb;
    .locals 8

    .line 1
    iget-object v0, p0, Lpiq;->v:Lphv;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_1

    .line 11
    :cond_0
    iget-object p0, p0, Lpiq;->v:Lphv;

    .line 12
    .line 13
    const-string v0, "ImeDefCache.getImeDefs"

    .line 14
    .line 15
    invoke-static {v0}, Lrxk;->a(Ljava/lang/String;)I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 20
    .line 21
    .line 22
    move-result-wide v3

    .line 23
    iget-object v5, p0, Lphv;->c:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 24
    .line 25
    invoke-virtual {v5, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c(Lskw;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    if-eqz v5, :cond_1

    .line 30
    .line 31
    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->e:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v6

    .line 37
    if-nez v6, :cond_1

    .line 38
    .line 39
    invoke-virtual {p0, p1, v5, p2, p3}, Lphv;->f(Lskw;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;Lyce;)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    new-instance p2, Lhzg;

    .line 44
    .line 45
    const/4 p3, 0x3

    .line 46
    invoke-direct {p2, p0, v3, v4, p3}, Lhzg;-><init>(Ljava/lang/Object;JI)V

    .line 47
    .line 48
    .line 49
    sget-object v0, Lyav;->a:Lyav;

    .line 50
    .line 51
    invoke-static {p1, p2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    new-instance p2, Liwu;

    .line 56
    .line 57
    invoke-direct {p2, p0, v2, p3}, Liwu;-><init>(Lphv;II)V

    .line 58
    .line 59
    .line 60
    invoke-interface {p1, p2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 61
    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    sget-object p2, Lphv;->a:Lxhg;

    .line 65
    .line 66
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    check-cast p2, Lxhd;

    .line 71
    .line 72
    const/16 p3, 0xdb

    .line 73
    .line 74
    const-string v5, "ImeDefCache.java"

    .line 75
    .line 76
    const-string v6, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 77
    .line 78
    const-string v7, "getImeDefs"

    .line 79
    .line 80
    invoke-interface {p2, v6, v7, p3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p2

    .line 84
    check-cast p2, Lxhd;

    .line 85
    .line 86
    const-string p3, "There are no ImeDef resources defined for %s"

    .line 87
    .line 88
    invoke-interface {p2, p3, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    iget-object p1, p0, Lphv;->f:Lsqe;

    .line 92
    .line 93
    const/4 p2, 0x4

    .line 94
    invoke-virtual {p1, p2}, Lsqe;->g(I)V

    .line 95
    .line 96
    .line 97
    sget-object p1, Lpis;->g:Lpis;

    .line 98
    .line 99
    invoke-virtual {p0, p1, v3, v4}, Lphv;->c(Lqif;J)V

    .line 100
    .line 101
    .line 102
    invoke-static {v0, v2}, Lrxk;->c(Ljava/lang/String;I)V

    .line 103
    .line 104
    .line 105
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    :goto_0
    invoke-static {p1}, Lxku;->aj(Lycb;)Lycb;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    :goto_1
    return-object p0
.end method

.method public final ao(Lpho;)Llhc;
    .locals 3

    .line 1
    invoke-static {p1}, Lpiq;->aA(Lpho;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Lpiq;->g:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Llhc;

    .line 25
    .line 26
    invoke-virtual {v0, p1}, Llhc;->n(Lpho;)I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-lez v2, :cond_0

    .line 31
    .line 32
    move-object v1, v0

    .line 33
    goto :goto_1

    .line 34
    :cond_0
    goto :goto_0

    .line 35
    :cond_1
    :goto_1
    return-object v1
.end method

.method public final b()Lpix;
    .locals 0

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lpix;->a(Lpho;)Lpix;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method public final c()Lxaf;
    .locals 4

    .line 1
    iget-boolean v0, p0, Lpiq;->u:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    new-instance v0, Lxad;

    .line 10
    .line 11
    invoke-direct {v0}, Lxad;-><init>()V

    .line 12
    .line 13
    .line 14
    iget-object v1, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 15
    .line 16
    iget-object v2, p0, Lpiq;->k:Landroid/content/Context;

    .line 17
    .line 18
    iget-object p0, p0, Lpiq;->Z:Llhc;

    .line 19
    .line 20
    invoke-virtual {v1, v2, p0}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->e(Landroid/content/Context;Llhc;)Ljava/util/List;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {v0, p0}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 25
    .line 26
    .line 27
    invoke-static {}, Lphn;->a()Lwyx;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    const/4 v2, 0x0

    .line 36
    :goto_0
    if-ge v2, v1, :cond_0

    .line 37
    .line 38
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    check-cast v3, Lpho;

    .line 43
    .line 44
    invoke-interface {v3}, Lpho;->i()Lskw;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    invoke-virtual {v0, v3}, Lxad;->h(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    add-int/lit8 v2, v2, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    sget-object p0, Lpiq;->a:Lxhg;

    .line 60
    .line 61
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    const/16 v0, 0x5bb

    .line 68
    .line 69
    const-string v1, "InputMethodEntryManager.java"

    .line 70
    .line 71
    const-string v2, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 72
    .line 73
    const-string v3, "getAllLanguages"

    .line 74
    .line 75
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Lxhd;

    .line 80
    .line 81
    const-string v0, "getAllLanguages is called before initialized"

    .line 82
    .line 83
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    sget-object p0, Lxej;->a:Lxej;

    .line 87
    .line 88
    :goto_1
    return-object p0
.end method

.method public final d(Lxaf;Lpix;)Lycb;
    .locals 11

    .line 1
    iget-boolean v0, p0, Lpiq;->u:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const-string v2, "enableLanguagesAndChangeCurrentTemporarily"

    .line 5
    .line 6
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 7
    .line 8
    const-string v4, "InputMethodEntryManager.java"

    .line 9
    .line 10
    if-eqz v0, :cond_9

    .line 11
    .line 12
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 13
    .line 14
    if-eqz v0, :cond_9

    .line 15
    .line 16
    sget-object v0, Lpiq;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const/16 v5, 0x79f

    .line 25
    .line 26
    invoke-interface {v0, v3, v2, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const-string v2, "enabledLanguages: %s, specifiedCurrentLanguage %s"

    .line 33
    .line 34
    invoke-interface {v0, v2, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    invoke-direct {p0}, Lpiq;->au()V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p1}, Lxaf;->isEmpty()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_0

    .line 45
    .line 46
    sget-object p1, Lxed;->a:Lwyx;

    .line 47
    .line 48
    goto/16 :goto_4

    .line 49
    .line 50
    :cond_0
    invoke-static {}, Lphn;->a()Lwyx;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-static {}, Laakf;->l()Lpho;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    new-instance v3, Lwys;

    .line 59
    .line 60
    const/4 v4, 0x4

    .line 61
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 62
    .line 63
    .line 64
    new-instance v4, Lxad;

    .line 65
    .line 66
    invoke-direct {v4}, Lxad;-><init>()V

    .line 67
    .line 68
    .line 69
    const/4 v5, 0x0

    .line 70
    new-array v6, v5, [Lskw;

    .line 71
    .line 72
    invoke-virtual {p1, v6}, Lwyn;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    check-cast p1, [Lskw;

    .line 77
    .line 78
    invoke-virtual {p0, p1, v4}, Lpiq;->U([Lskw;Lxad;)V

    .line 79
    .line 80
    .line 81
    new-instance p1, Ljava/util/HashSet;

    .line 82
    .line 83
    invoke-direct {p1}, Ljava/util/HashSet;-><init>()V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v4}, Lxad;->g()Lxaf;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 91
    .line 92
    .line 93
    move-result-object v4

    .line 94
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 95
    .line 96
    .line 97
    move-result v6

    .line 98
    if-eqz v6, :cond_7

    .line 99
    .line 100
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v6

    .line 104
    check-cast v6, Lskw;

    .line 105
    .line 106
    sget-object v7, Lpiq;->ad:Lskw;

    .line 107
    .line 108
    invoke-virtual {v6, v7}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v7

    .line 112
    if-eqz v7, :cond_3

    .line 113
    .line 114
    if-eqz v2, :cond_1

    .line 115
    .line 116
    invoke-interface {v2}, Lpho;->u()Z

    .line 117
    .line 118
    .line 119
    move-result v7

    .line 120
    if-eqz v7, :cond_1

    .line 121
    .line 122
    move-object v9, v2

    .line 123
    goto :goto_2

    .line 124
    :cond_1
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 125
    .line 126
    .line 127
    move-result v7

    .line 128
    move v8, v5

    .line 129
    :goto_1
    if-ge v8, v7, :cond_2

    .line 130
    .line 131
    invoke-interface {v0, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v9

    .line 135
    check-cast v9, Lpho;

    .line 136
    .line 137
    invoke-interface {v9}, Lpho;->u()Z

    .line 138
    .line 139
    .line 140
    move-result v10

    .line 141
    add-int/lit8 v8, v8, 0x1

    .line 142
    .line 143
    if-nez v10, :cond_4

    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_2
    move-object v9, v1

    .line 147
    goto :goto_2

    .line 148
    :cond_3
    invoke-static {v0, v6}, Lpjh;->j(Lwyx;Lskw;)Lpho;

    .line 149
    .line 150
    .line 151
    move-result-object v9

    .line 152
    :cond_4
    :goto_2
    if-eqz v9, :cond_5

    .line 153
    .line 154
    invoke-interface {v9}, Lpho;->i()Lskw;

    .line 155
    .line 156
    .line 157
    move-result-object v6

    .line 158
    invoke-interface {p1, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    move-result v6

    .line 162
    if-eqz v6, :cond_6

    .line 163
    .line 164
    invoke-static {v9}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    goto :goto_3

    .line 169
    :cond_5
    invoke-interface {p1, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 170
    .line 171
    .line 172
    move-result v7

    .line 173
    if-eqz v7, :cond_6

    .line 174
    .line 175
    iget-object v7, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 176
    .line 177
    invoke-virtual {v7, v6}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d(Lskw;)Ljava/lang/String;

    .line 178
    .line 179
    .line 180
    move-result-object v7

    .line 181
    invoke-interface {p0, v6, v5}, Lphq;->g(Lskw;Z)Lycb;

    .line 182
    .line 183
    .line 184
    move-result-object v8

    .line 185
    new-instance v9, Lnis;

    .line 186
    .line 187
    const/4 v10, 0x3

    .line 188
    invoke-direct {v9, v6, v2, v7, v10}, Lnis;-><init>(Lskw;Lpho;Ljava/lang/String;I)V

    .line 189
    .line 190
    .line 191
    sget-object v6, Lyav;->a:Lyav;

    .line 192
    .line 193
    invoke-static {v8, v9, v6}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 194
    .line 195
    .line 196
    move-result-object v6

    .line 197
    :goto_3
    invoke-virtual {v3, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 198
    .line 199
    .line 200
    :cond_6
    goto :goto_0

    .line 201
    :cond_7
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 202
    .line 203
    .line 204
    move-result-object p1

    .line 205
    :goto_4
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 206
    .line 207
    .line 208
    move-result v0

    .line 209
    if-eqz v0, :cond_8

    .line 210
    .line 211
    if-nez p2, :cond_8

    .line 212
    .line 213
    invoke-virtual {p0}, Lpiq;->j()V

    .line 214
    .line 215
    .line 216
    invoke-static {}, Laakf;->l()Lpho;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    goto :goto_5

    .line 225
    :cond_8
    invoke-static {p1}, Lxku;->ae(Ljava/lang/Iterable;)Lycb;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    new-instance v0, Lpif;

    .line 230
    .line 231
    invoke-direct {v0, p0, p2}, Lpif;-><init>(Lpiq;Lpix;)V

    .line 232
    .line 233
    .line 234
    sget-object p2, Lnqi;->a:Lnqi;

    .line 235
    .line 236
    invoke-static {p1, v0, p2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 237
    .line 238
    .line 239
    move-result-object p1

    .line 240
    iput-object p1, p0, Lpiq;->O:Lycb;

    .line 241
    .line 242
    new-instance v0, Liwe;

    .line 243
    .line 244
    const/16 v1, 0xe

    .line 245
    .line 246
    invoke-direct {v0, p0, p1, v1}, Liwe;-><init>(Lpiq;Lycb;I)V

    .line 247
    .line 248
    .line 249
    invoke-static {p1, v0, p2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 250
    .line 251
    .line 252
    move-object p0, p1

    .line 253
    goto :goto_5

    .line 254
    :cond_9
    sget-object p0, Lpiq;->a:Lxhg;

    .line 255
    .line 256
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    check-cast p0, Lxhd;

    .line 261
    .line 262
    const/16 p1, 0x79a

    .line 263
    .line 264
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    check-cast p0, Lxhd;

    .line 269
    .line 270
    const-string p1, "enableLanguagesAndChangeCurrentTemporarily is called before initialized."

    .line 271
    .line 272
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 273
    .line 274
    .line 275
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    :goto_5
    return-object p0
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 3

    .line 1
    invoke-static {}, Laakf;->l()Lpho;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    const-string v1, "Current Input Method:"

    .line 8
    .line 9
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0, p1, v0}, Lpiq;->av(Landroid/util/Printer;Lpho;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, v0}, Lpiq;->w(Lpho;)Lxaf;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    const-string v0, "No multilingual secondary languages enabled."

    .line 26
    .line 27
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_0
    const-string v1, "Enabled multilingual secondary languages:"

    .line 32
    .line 33
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Lxaf;->k()Lxfo;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v1

    .line 44
    if-eqz v1, :cond_1

    .line 45
    .line 46
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lskw;

    .line 51
    .line 52
    iget-object v1, v1, Lskw;->n:Ljava/lang/String;

    .line 53
    .line 54
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_1
    :goto_1
    iget-object v0, p0, Lpiq;->v:Lphv;

    .line 59
    .line 60
    if-eqz v0, :cond_2

    .line 61
    .line 62
    const-string v0, "ImeDefCache:"

    .line 63
    .line 64
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    :cond_2
    const-string v0, "AdditionalImeDefCache:"

    .line 68
    .line 69
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    iget-object v0, p0, Lpiq;->R:Lphc;

    .line 73
    .line 74
    invoke-virtual {v0, p1, p2}, Lphc;->dump(Landroid/util/Printer;Z)V

    .line 75
    .line 76
    .line 77
    invoke-static {}, Lphn;->a()Lwyx;

    .line 78
    .line 79
    .line 80
    move-result-object p2

    .line 81
    invoke-virtual {p2}, Lwyx;->isEmpty()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-nez v0, :cond_3

    .line 86
    .line 87
    const-string v0, "Enabled Input Method Entries:"

    .line 88
    .line 89
    invoke-interface {p1, v0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 93
    .line 94
    .line 95
    move-result v0

    .line 96
    const/4 v1, 0x0

    .line 97
    :goto_2
    if-ge v1, v0, :cond_3

    .line 98
    .line 99
    invoke-interface {p2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    check-cast v2, Lpho;

    .line 104
    .line 105
    invoke-direct {p0, p1, v2}, Lpiq;->av(Landroid/util/Printer;Lpho;)V

    .line 106
    .line 107
    .line 108
    add-int/lit8 v1, v1, 0x1

    .line 109
    .line 110
    goto :goto_2

    .line 111
    :cond_3
    iget-boolean p2, p0, Lpiq;->y:Z

    .line 112
    .line 113
    new-instance v0, Ljava/lang/StringBuilder;

    .line 114
    .line 115
    const-string v1, "Use system language = "

    .line 116
    .line 117
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 121
    .line 122
    .line 123
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p2

    .line 127
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    iget-boolean p2, p0, Lpiq;->y:Z

    .line 131
    .line 132
    if-eqz p2, :cond_4

    .line 133
    .line 134
    iget-object p2, p0, Lpiq;->P:[Lskw;

    .line 135
    .line 136
    invoke-static {p2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 137
    .line 138
    .line 139
    move-result-object p2

    .line 140
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object p2

    .line 144
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object p2

    .line 148
    const-string v0, "Cache system locales = "

    .line 149
    .line 150
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object p2

    .line 154
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    invoke-static {}, Lskw;->J()[Lskw;

    .line 158
    .line 159
    .line 160
    move-result-object p2

    .line 161
    invoke-static {p2}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 162
    .line 163
    .line 164
    move-result-object p2

    .line 165
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object p2

    .line 169
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object p2

    .line 173
    const-string v0, "System locales = "

    .line 174
    .line 175
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p2

    .line 179
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    :cond_4
    iget-object p0, p0, Lpiq;->aa:Lrig;

    .line 183
    .line 184
    if-eqz p0, :cond_5

    .line 185
    .line 186
    iget-object p0, p0, Lrig;->b:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast p0, [I

    .line 189
    .line 190
    invoke-static {p0}, Lxku;->aF([I)Ljava/util/List;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    const-string p2, "Rotation List: "

    .line 203
    .line 204
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    :cond_5
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 212
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()Lycb;
    .locals 1

    .line 1
    invoke-direct {p0}, Lpiq;->az()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Laakf;->l()Lpho;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    iget-object p0, p0, Lpiq;->ag:Ljava/util/concurrent/atomic/AtomicReference;

    .line 19
    .line 20
    new-instance v0, Lpig;

    .line 21
    .line 22
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-static {p0, v0}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->updateAndGet(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lyco;

    .line 30
    .line 31
    :goto_0
    return-object p0
.end method

.method public final f(Lskw;)Lycb;
    .locals 5

    .line 1
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object p0, Lpiq;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 v0, 0x63c

    .line 15
    .line 16
    const-string v2, "InputMethodEntryManager.java"

    .line 17
    .line 18
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 19
    .line 20
    const-string v4, "getDefaultInputMethodEntry"

    .line 21
    .line 22
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string v0, "Can\'t get entry for %s. Entry list def is null."

    .line 29
    .line 30
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d(Lskw;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    const/4 v2, 0x0

    .line 45
    invoke-interface {p0, p1, v2}, Lphq;->g(Lskw;Z)Lycb;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    new-instance v2, Lnvh;

    .line 50
    .line 51
    const/4 v3, 0x7

    .line 52
    invoke-direct {v2, p1, v0, v3, v1}, Lnvh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 53
    .line 54
    .line 55
    sget-object p1, Lyav;->a:Lyav;

    .line 56
    .line 57
    invoke-static {p0, v2, p1}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    :goto_0
    return-object p0
.end method

.method public final g(Lskw;Z)Lycb;
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    if-nez p2, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0, p1, v0}, Lpiq;->ak(Lskw;Ljava/lang/String;)Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    sget-object p0, Lxed;->a:Lwyx;

    .line 11
    .line 12
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-static {}, Lpiq;->N()Lyce;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {p0, p1, v0}, Lpiq;->G(Lskw;Ljava/lang/String;)Ltuy;

    .line 22
    .line 23
    .line 24
    move-result-object v6

    .line 25
    invoke-virtual {v6}, Ltuy;->f()Lysr;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {p0, p1, v0, v1}, Lpiq;->an(Lskw;Lysr;Lyce;)Lycb;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    new-instance v2, Ltyl;

    .line 34
    .line 35
    const/4 v7, 0x1

    .line 36
    move-object v3, p0

    .line 37
    move-object v5, p1

    .line 38
    move v4, p2

    .line 39
    invoke-direct/range {v2 .. v7}, Ltyl;-><init>(Lpiq;ZLskw;Ltuy;I)V

    .line 40
    .line 41
    .line 42
    sget-object p0, Lyav;->a:Lyav;

    .line 43
    .line 44
    invoke-static {v0, v2, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    :goto_0
    return-object p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "InputMethodEntryManager"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h(Lskw;Ljava/lang/String;)Lycb;
    .locals 3

    .line 1
    invoke-virtual {p0, p1, p2}, Lpiq;->ak(Lskw;Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lybx;->a:Lycb;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 15
    .line 16
    invoke-virtual {p0, p1, p2}, Lpiq;->G(Lskw;Ljava/lang/String;)Ltuy;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-virtual {v1}, Ltuy;->f()Lysr;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-direct {p0, p1, p2, v2, v0}, Lpiq;->aD(Lskw;Ljava/lang/String;Lysr;Lyce;)Lycb;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    new-instance v0, Lnis;

    .line 29
    .line 30
    const/4 v2, 0x2

    .line 31
    invoke-direct {v0, p0, p1, v1, v2}, Lnis;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    sget-object p0, Lyav;->a:Lyav;

    .line 35
    .line 36
    sget p1, Lyab;->c:I

    .line 37
    .line 38
    new-instance p1, Lyaa;

    .line 39
    .line 40
    invoke-direct {p1, p2, v0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 41
    .line 42
    .line 43
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-interface {p2, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 48
    .line 49
    .line 50
    move-object p0, p1

    .line 51
    :goto_0
    return-object p0
.end method

.method public final varargs i(Lskw;Ljava/lang/String;[Ltuh;)Lycb;
    .locals 7

    .line 1
    invoke-virtual {p0, p1, p2}, Lpiq;->ak(Lskw;Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_3

    .line 6
    .line 7
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    iget-object v0, v0, Lnqa;->b:Lycf;

    .line 12
    .line 13
    invoke-virtual {p0, p1, p2}, Lpiq;->G(Lskw;Ljava/lang/String;)Ltuy;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    invoke-virtual {v4}, Ltuy;->a()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    array-length v2, p3

    .line 22
    const/4 v3, 0x0

    .line 23
    :goto_0
    if-ge v3, v2, :cond_0

    .line 24
    .line 25
    aget-object v5, p3, v3

    .line 26
    .line 27
    invoke-virtual {v4, v5}, Ltuy;->b(Ltuh;)V

    .line 28
    .line 29
    .line 30
    add-int/lit8 v3, v3, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {v4}, Ltuy;->a()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p3

    .line 37
    invoke-virtual {p3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result p3

    .line 41
    if-eqz p3, :cond_1

    .line 42
    .line 43
    invoke-virtual {v4}, Ltuy;->f()Lysr;

    .line 44
    .line 45
    .line 46
    move-result-object p3

    .line 47
    invoke-direct {p0, p1, p2, p3, v0}, Lpiq;->aD(Lskw;Ljava/lang/String;Lysr;Lyce;)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    invoke-virtual {v4}, Ltuy;->f()Lysr;

    .line 53
    .line 54
    .line 55
    move-result-object p3

    .line 56
    iget-object v1, p0, Lpiq;->v:Lphv;

    .line 57
    .line 58
    if-nez v1, :cond_2

    .line 59
    .line 60
    sget-object p2, Lybx;->a:Lycb;

    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_2
    iget-object v1, p0, Lpiq;->v:Lphv;

    .line 64
    .line 65
    invoke-virtual {v1, p1, p3, v0}, Lphv;->g(Lskw;Lysr;Lyce;)Lycb;

    .line 66
    .line 67
    .line 68
    move-result-object p3

    .line 69
    new-instance v0, Lgeg;

    .line 70
    .line 71
    const/16 v1, 0x12

    .line 72
    .line 73
    invoke-direct {v0, p2, v1}, Lgeg;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    sget-object p2, Lyav;->a:Lyav;

    .line 77
    .line 78
    sget v1, Lyab;->c:I

    .line 79
    .line 80
    new-instance v1, Lyaa;

    .line 81
    .line 82
    invoke-direct {v1, p3, v0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 83
    .line 84
    .line 85
    invoke-static {p2, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 86
    .line 87
    .line 88
    move-result-object p2

    .line 89
    invoke-interface {p3, v1, p2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 90
    .line 91
    .line 92
    move-object p2, v1

    .line 93
    :goto_1
    new-instance v1, Lgql;

    .line 94
    .line 95
    const/16 v5, 0x12

    .line 96
    .line 97
    const/4 v6, 0x0

    .line 98
    move-object v2, p0

    .line 99
    move-object v3, p1

    .line 100
    invoke-direct/range {v1 .. v6}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 101
    .line 102
    .line 103
    sget-object p0, Lyav;->a:Lyav;

    .line 104
    .line 105
    sget p1, Lyab;->c:I

    .line 106
    .line 107
    new-instance p1, Lyaa;

    .line 108
    .line 109
    invoke-direct {p1, p2, v1}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 110
    .line 111
    .line 112
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    invoke-interface {p2, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 117
    .line 118
    .line 119
    goto :goto_2

    .line 120
    :cond_3
    sget-object p1, Lybx;->a:Lycb;

    .line 121
    .line 122
    :goto_2
    return-object p1
.end method

.method public final j()V
    .locals 5

    .line 1
    invoke-direct {p0}, Lpiq;->au()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Lpiq;->M:Z

    .line 5
    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    sget-object v0, Lpiq;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lxhd;

    .line 15
    .line 16
    const/16 v1, 0x8ab

    .line 17
    .line 18
    const-string v2, "InputMethodEntryManager.java"

    .line 19
    .line 20
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 21
    .line 22
    const-string v4, "clearTemporarilyEnabledLanguages"

    .line 23
    .line 24
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    check-cast v0, Lxhd;

    .line 29
    .line 30
    iget-object v1, p0, Lpiq;->N:Lwyx;

    .line 31
    .line 32
    const-string v2, "temporarilyEnabledEntryTuples %s"

    .line 33
    .line 34
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    iput-boolean v0, p0, Lpiq;->M:Z

    .line 39
    .line 40
    iget-object v0, p0, Lpiq;->n:Lpid;

    .line 41
    .line 42
    invoke-virtual {v0}, Lpid;->a()Lpix;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    const/4 v1, 0x0

    .line 47
    if-eqz v0, :cond_0

    .line 48
    .line 49
    iget-object v2, v0, Lpix;->b:Ljava/lang/String;

    .line 50
    .line 51
    iget-object v0, v0, Lpix;->a:Lskw;

    .line 52
    .line 53
    invoke-static {}, Lphn;->a()Lwyx;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-static {v3, v0, v2}, Lpiq;->C(Ljava/util/Collection;Lskw;Ljava/lang/String;)Lpho;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    move-object v0, v1

    .line 63
    :goto_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    const-class v3, Lphf;

    .line 68
    .line 69
    invoke-virtual {v2, v3}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    check-cast v2, Lphf;

    .line 74
    .line 75
    if-eqz v2, :cond_1

    .line 76
    .line 77
    iget-object v2, v2, Lphf;->a:Lpho;

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_1
    move-object v2, v1

    .line 81
    :goto_1
    iget-object v3, p0, Lpiq;->N:Lwyx;

    .line 82
    .line 83
    if-eqz v0, :cond_3

    .line 84
    .line 85
    invoke-virtual {v0, v2}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-nez v2, :cond_3

    .line 90
    .line 91
    sget-object v2, Lpib;->a:Lpib;

    .line 92
    .line 93
    if-eqz v3, :cond_2

    .line 94
    .line 95
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 96
    .line 97
    .line 98
    move-result v4

    .line 99
    if-nez v4, :cond_2

    .line 100
    .line 101
    new-instance v1, Lmgh;

    .line 102
    .line 103
    const/16 v4, 0xf

    .line 104
    .line 105
    invoke-direct {v1, p0, v3, v4}, Lmgh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 106
    .line 107
    .line 108
    :cond_2
    const/4 v3, 0x1

    .line 109
    invoke-virtual {p0, v0, v2, v1, v3}, Lpiq;->Q(Lpho;Lpib;Ljava/lang/Runnable;Z)V

    .line 110
    .line 111
    .line 112
    goto :goto_2

    .line 113
    :cond_3
    if-eqz v3, :cond_4

    .line 114
    .line 115
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 116
    .line 117
    .line 118
    move-result v0

    .line 119
    if-nez v0, :cond_4

    .line 120
    .line 121
    invoke-virtual {p0, v3}, Lpiq;->S(Ljava/util/Collection;)V

    .line 122
    .line 123
    .line 124
    :cond_4
    :goto_2
    return-void
.end method

.method public final k(Ljava/util/Collection;)V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpiq;->u:Z

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-static {}, Lphn;->a()Lwyx;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    const/4 v1, 0x0

    .line 19
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    const/4 v3, 0x1

    .line 24
    if-eqz v2, :cond_1

    .line 25
    .line 26
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    check-cast v2, Lpho;

    .line 31
    .line 32
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v4

    .line 36
    if-nez v4, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move v1, v3

    .line 42
    :cond_0
    goto :goto_0

    .line 43
    :cond_1
    if-eqz v1, :cond_2

    .line 44
    .line 45
    invoke-virtual {p0}, Lpiq;->ag()V

    .line 46
    .line 47
    .line 48
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    invoke-virtual {p0, p1, v3}, Lpiq;->R(Lwyx;Z)V

    .line 53
    .line 54
    .line 55
    :cond_2
    return-void

    .line 56
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 57
    .line 58
    const-string p1, "enableInputMethodEntries is called before initialized"

    .line 59
    .line 60
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw p0
.end method

.method public final l(Lpho;Lpib;)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpiq;->u:Z

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lpiq;->s(Lpho;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-static {}, Laakf;->l()Lpho;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {}, Lphf;->c()Lpib;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-virtual {p1, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    if-eq p2, v1, :cond_2

    .line 26
    .line 27
    :cond_0
    const/4 v0, 0x0

    .line 28
    const/4 v1, 0x1

    .line 29
    invoke-virtual {p0, p1, p2, v0, v1}, Lpiq;->Q(Lpho;Lpib;Ljava/lang/Runnable;Z)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_1
    sget-object p0, Lpiq;->a:Lxhg;

    .line 34
    .line 35
    sget-object p2, Lood;->a:Lood;

    .line 36
    .line 37
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    const/16 p2, 0x788

    .line 42
    .line 43
    const-string v0, "InputMethodEntryManager.java"

    .line 44
    .line 45
    const-string v1, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 46
    .line 47
    const-string v2, "setCurrentInputMethodEntry"

    .line 48
    .line 49
    invoke-interface {p0, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    check-cast p0, Lxhd;

    .line 54
    .line 55
    invoke-static {}, Lphn;->a()Lwyx;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    const-string v0, "Entry %s must be enabled before it can be activated. Enabled ones are: %s"

    .line 60
    .line 61
    invoke-interface {p0, v0, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    :cond_2
    :goto_0
    return-void

    .line 65
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 66
    .line 67
    const-string p1, "setCurrentInputMethodEntry is called before initialized"

    .line 68
    .line 69
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    throw p0
.end method

.method public final m(Ljava/util/Collection;)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpiq;->u:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {p1}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {}, Lphn;->a()Lwyx;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {v1, v0}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Lpiq;->ag()V

    .line 20
    .line 21
    .line 22
    const/4 v1, 0x1

    .line 23
    invoke-virtual {p0, v0, v1}, Lpiq;->R(Lwyx;Z)V

    .line 24
    .line 25
    .line 26
    invoke-static {}, Laakf;->l()Lpho;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    invoke-interface {p1, v2}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    if-nez p1, :cond_0

    .line 35
    .line 36
    const/4 p1, 0x0

    .line 37
    invoke-virtual {v0, p1}, Lwyx;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lpho;

    .line 42
    .line 43
    sget-object v0, Lpib;->a:Lpib;

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    invoke-virtual {p0, p1, v0, v2, v1}, Lpiq;->Q(Lpho;Lpib;Ljava/lang/Runnable;Z)V

    .line 47
    .line 48
    .line 49
    :cond_0
    return-void

    .line 50
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 51
    .line 52
    const-string p1, "setEnabledInputMethodEntries is called before initialized"

    .line 53
    .line 54
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    throw p0
.end method

.method public final n(Lskw;)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    sget-object p0, Lpiq;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0xb1b

    .line 15
    .line 16
    const-string v0, "InputMethodEntryManager.java"

    .line 17
    .line 18
    const-string v2, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 19
    .line 20
    const-string v3, "hasLocalizedResources"

    .line 21
    .line 22
    invoke-interface {p0, v2, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "hasLocalizedResources is called before imeListDef loaded"

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_0
    iget-object p0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 35
    .line 36
    if-nez p1, :cond_1

    .line 37
    .line 38
    const-string v0, "languageTag"

    .line 39
    .line 40
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    iget-object v0, p1, Lskw;->n:Ljava/lang/String;

    .line 44
    .line 45
    const-string v2, "toString(...)"

    .line 46
    .line 47
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    const/4 v3, 0x1

    .line 55
    if-eqz v0, :cond_2

    .line 56
    .line 57
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->c:Z

    .line 58
    .line 59
    if-nez v0, :cond_4

    .line 60
    .line 61
    :cond_2
    invoke-virtual {p1}, Lskw;->c()Lskw;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    const-string v0, "addLikelySubtags(...)"

    .line 66
    .line 67
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    invoke-static {p1}, Lqev;->b(Lskw;)Lxaf;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    instance-of v0, p1, Ljava/util/Collection;

    .line 75
    .line 76
    if-eqz v0, :cond_3

    .line 77
    .line 78
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    if-nez v0, :cond_6

    .line 83
    .line 84
    :cond_3
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    if-eqz v0, :cond_6

    .line 93
    .line 94
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lskw;

    .line 99
    .line 100
    iget-object v0, v0, Lskw;->n:Ljava/lang/String;

    .line 101
    .line 102
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    if-eqz v0, :cond_5

    .line 110
    .line 111
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->c:Z

    .line 112
    .line 113
    if-ne v0, v3, :cond_5

    .line 114
    .line 115
    :cond_4
    move v1, v3

    .line 116
    goto :goto_1

    .line 117
    :cond_5
    goto :goto_0

    .line 118
    :cond_6
    :goto_1
    return v1
.end method

.method public final o()Z
    .locals 1

    .line 1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lwyx;->size()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    const/4 v0, 0x1

    .line 10
    if-gt p0, v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    :cond_0
    return v0
.end method

.method public final p(Z)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Lpiq;->o()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-nez v0, :cond_5

    .line 7
    .line 8
    iget-object v0, p0, Lpiq;->Y:Ljcv;

    .line 9
    .line 10
    iget-object p0, p0, Lpiq;->af:Ljava/lang/ref/WeakReference;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    if-eqz v0, :cond_4

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Landroid/os/IBinder;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    :goto_0
    if-nez p1, :cond_3

    .line 26
    .line 27
    iget-object p1, v0, Ljcv;->b:Ljava/lang/Object;

    .line 28
    .line 29
    const-string v0, "InputMethodManagerWrapper.hasOtherSwitchableImes"

    .line 30
    .line 31
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    if-eqz p0, :cond_1

    .line 35
    .line 36
    :try_start_0
    check-cast p1, Lskr;

    .line 37
    .line 38
    invoke-virtual {p1}, Lskr;->d()Landroid/view/inputmethod/InputMethodManager;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {p1, p0}, Landroid/view/inputmethod/InputMethodManager;->shouldOfferSwitchingToNextInputMethod(Landroid/os/IBinder;)Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    goto :goto_1

    .line 47
    :cond_1
    move-object p0, p1

    .line 48
    check-cast p0, Lskr;

    .line 49
    .line 50
    invoke-virtual {p0}, Lskr;->n()Z

    .line 51
    .line 52
    .line 53
    move-result p0

    .line 54
    if-nez p0, :cond_2

    .line 55
    .line 56
    const-string p0, "com.google."

    .line 57
    .line 58
    check-cast p1, Lskr;

    .line 59
    .line 60
    invoke-virtual {p1, p0}, Lskr;->m(Ljava/lang/String;)Z

    .line 61
    .line 62
    .line 63
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    if-nez p0, :cond_2

    .line 65
    .line 66
    move p0, v2

    .line 67
    goto :goto_1

    .line 68
    :cond_2
    move p0, v1

    .line 69
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 70
    .line 71
    .line 72
    goto :goto_2

    .line 73
    :catchall_0
    move-exception p0

    .line 74
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 75
    .line 76
    .line 77
    throw p0

    .line 78
    :cond_3
    invoke-virtual {v0}, Ljcv;->e()Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    if-eqz p0, :cond_4

    .line 83
    .line 84
    iget-object p0, v0, Ljcv;->b:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p0, Lskr;

    .line 87
    .line 88
    const-string p1, "com.google.android.marvin.talkback"

    .line 89
    .line 90
    invoke-virtual {p0, p1}, Lskr;->p(Ljava/lang/String;)Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    :goto_2
    if-nez p0, :cond_5

    .line 95
    .line 96
    :cond_4
    move v1, v2

    .line 97
    :cond_5
    return v1
.end method

.method public final q(Lskw;Lpho;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lpiq;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x654

    .line 14
    .line 15
    const-string p2, "InputMethodEntryManager.java"

    .line 16
    .line 17
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 18
    .line 19
    const-string v1, "isDefaultInputMethodEntry"

    .line 20
    .line 21
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "imeListDef is null."

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    const/4 p0, 0x0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget-object p0, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->d(Lskw;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-interface {p2}, Lpho;->q()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-static {p0, p1}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    :goto_0
    return p0
.end method

.method public final r(Lpho;)Z
    .locals 3

    .line 1
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_1

    .line 9
    .line 10
    iget-object v1, p0, Lpiq;->w:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 11
    .line 12
    invoke-virtual {v1, v0}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->a(Lskw;)I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    invoke-virtual {p0, v0}, Lpiq;->al(I)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    invoke-interface {p1}, Lpho;->e()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    invoke-virtual {p0, v0}, Lpiq;->al(I)Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    iget-object p0, p0, Lpiq;->Z:Llhc;

    .line 33
    .line 34
    const/4 v0, 0x1

    .line 35
    if-eqz p0, :cond_0

    .line 36
    .line 37
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    iget-object p1, p1, Lskw;->n:Ljava/lang/String;

    .line 42
    .line 43
    invoke-virtual {p0, p1, v2}, Llhc;->q(Ljava/lang/String;Z)Z

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    if-eqz p0, :cond_1

    .line 48
    .line 49
    :cond_0
    move v2, v0

    .line 50
    :cond_1
    return v2
.end method

.method public final s(Lpho;)Z
    .locals 0

    .line 1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0, p1}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t(Lpho;)Z
    .locals 6

    .line 1
    iget-object p0, p0, Lpiq;->N:Lwyx;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_1

    .line 5
    .line 6
    move v1, v0

    .line 7
    :goto_0
    move-object v2, p0

    .line 8
    check-cast v2, Lxed;

    .line 9
    .line 10
    iget v2, v2, Lxed;->d:I

    .line 11
    .line 12
    if-ge v1, v2, :cond_1

    .line 13
    .line 14
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lpix;

    .line 19
    .line 20
    invoke-interface {p1}, Lpho;->q()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    iget-object v5, v2, Lpix;->a:Lskw;

    .line 29
    .line 30
    invoke-virtual {v4, v5}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    if-eqz v4, :cond_0

    .line 35
    .line 36
    iget-object v2, v2, Lpix;->b:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-eqz v2, :cond_0

    .line 43
    .line 44
    const/4 v0, 0x1

    .line 45
    goto :goto_1

    .line 46
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_1
    :goto_1
    return v0
.end method

.method public final u(ZLpib;)Z
    .locals 7

    .line 1
    iget-object v0, p0, Lpiq;->aa:Lrig;

    .line 2
    .line 3
    const v1, 0x7f140a99

    .line 4
    .line 5
    .line 6
    const-string v2, "switchToNextInputMethodEntry"

    .line 7
    .line 8
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 9
    .line 10
    const/4 v4, 0x0

    .line 11
    const/4 v5, 0x1

    .line 12
    const-string v6, "InputMethodEntryManager.java"

    .line 13
    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    sget-object p2, Lpiq;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    check-cast p2, Lxhd;

    .line 23
    .line 24
    const/16 v0, 0xa99

    .line 25
    .line 26
    invoke-interface {p2, v3, v2, v0, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    check-cast p2, Lxhd;

    .line 31
    .line 32
    const-string v0, "The dynamic rotation list shouldn\'t be null"

    .line 33
    .line 34
    invoke-interface {p2, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-direct {p0, p1}, Lpiq;->aB(Z)Z

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    if-eqz p1, :cond_4

    .line 42
    .line 43
    iget-object p0, p0, Lpiq;->m:Lqzm;

    .line 44
    .line 45
    invoke-virtual {p0, v1, v5}, Lcgm;->q(IZ)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-static {}, Laakf;->l()Lpho;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    if-nez v0, :cond_1

    .line 54
    .line 55
    sget-object p0, Lpiq;->a:Lxhg;

    .line 56
    .line 57
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    check-cast p0, Lxhd;

    .line 62
    .line 63
    const/16 p1, 0xaa3

    .line 64
    .line 65
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Lxhd;

    .line 70
    .line 71
    const-string p1, "The current input method entry shouldn\'t be null"

    .line 72
    .line 73
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_1
    iget-object v2, p0, Lpiq;->aa:Lrig;

    .line 78
    .line 79
    invoke-virtual {v2, v0, v4}, Lrig;->e(Lpho;Z)Lpho;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    if-nez v2, :cond_3

    .line 84
    .line 85
    invoke-direct {p0, p1}, Lpiq;->aB(Z)Z

    .line 86
    .line 87
    .line 88
    move-result p1

    .line 89
    if-eqz p1, :cond_2

    .line 90
    .line 91
    iget-object p1, p0, Lpiq;->l:Lqhw;

    .line 92
    .line 93
    sget-object p2, Lpir;->d:Lpir;

    .line 94
    .line 95
    new-array v0, v4, [Ljava/lang/Object;

    .line 96
    .line 97
    invoke-interface {p1, p2, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    iget-object p0, p0, Lpiq;->m:Lqzm;

    .line 101
    .line 102
    invoke-virtual {p0, v1, v5}, Lcgm;->q(IZ)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_2
    iget-object p1, p0, Lpiq;->aa:Lrig;

    .line 107
    .line 108
    invoke-virtual {p1, v0, v5}, Lrig;->e(Lpho;Z)Lpho;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    :cond_3
    if-eqz v2, :cond_4

    .line 113
    .line 114
    invoke-virtual {v2, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result p1

    .line 118
    if-nez p1, :cond_4

    .line 119
    .line 120
    invoke-virtual {p0, v2, p2}, Lpiq;->l(Lpho;Lpib;)V

    .line 121
    .line 122
    .line 123
    :goto_0
    move v4, v5

    .line 124
    :cond_4
    :goto_1
    return v4
.end method

.method public final v(Landroid/content/Context;I)V
    .locals 2

    .line 1
    iget-object p0, p0, Lpiq;->H:Lwsj;

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const/4 v0, -0x1

    .line 10
    if-eq p2, v0, :cond_0

    .line 11
    .line 12
    move-object v0, p0

    .line 13
    check-cast v0, Landroid/content/Intent;

    .line 14
    .line 15
    const-string v1, "entry"

    .line 16
    .line 17
    invoke-virtual {v0, v1, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 18
    .line 19
    .line 20
    :cond_0
    check-cast p0, Landroid/content/Intent;

    .line 21
    .line 22
    invoke-virtual {p1, p0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    sget-object p0, Lpiq;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lxhd;

    .line 33
    .line 34
    const/16 p1, 0xadd

    .line 35
    .line 36
    const-string p2, "InputMethodEntryManager.java"

    .line 37
    .line 38
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 39
    .line 40
    const-string v1, "launchLanguageSettingActivity"

    .line 41
    .line 42
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    check-cast p0, Lxhd;

    .line 47
    .line 48
    const-string p1, "languageSettingIntentSupplier is not set!"

    .line 49
    .line 50
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    :goto_0
    return-void
.end method

.method public final w(Lpho;)Lxaf;
    .locals 7

    .line 1
    invoke-virtual {p0, p1}, Lpiq;->t(Lpho;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lxej;->a:Lxej;

    .line 8
    .line 9
    return-object p0

    .line 10
    :cond_0
    invoke-virtual {p0, p1}, Lpiq;->ao(Lpho;)Llhc;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    if-nez v0, :cond_1

    .line 15
    .line 16
    sget-object p0, Lxej;->a:Lxej;

    .line 17
    .line 18
    return-object p0

    .line 19
    :cond_1
    invoke-virtual {v0, p1}, Llhc;->n(Lpho;)I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-gtz v1, :cond_2

    .line 24
    .line 25
    sget-object p0, Lxej;->a:Lxej;

    .line 26
    .line 27
    goto :goto_3

    .line 28
    :cond_2
    iget-object p0, p0, Lpiq;->i:Lbar;

    .line 29
    .line 30
    monitor-enter p0

    .line 31
    :try_start_0
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-virtual {p0, v2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Lxaf;

    .line 40
    .line 41
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    if-nez v2, :cond_3

    .line 43
    .line 44
    const/4 p0, 0x0

    .line 45
    goto :goto_1

    .line 46
    :cond_3
    invoke-static {}, Lpiq;->aC()Lxaf;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    new-instance v3, Lxad;

    .line 51
    .line 52
    invoke-direct {v3}, Lxad;-><init>()V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    move v4, v1

    .line 60
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v5

    .line 64
    if-eqz v5, :cond_5

    .line 65
    .line 66
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v5

    .line 70
    check-cast v5, Lskw;

    .line 71
    .line 72
    invoke-virtual {p0, v5}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v6

    .line 76
    if-eqz v6, :cond_4

    .line 77
    .line 78
    invoke-virtual {v3, v5}, Lxad;->h(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    add-int/lit8 v4, v4, -0x1

    .line 82
    .line 83
    if-eqz v4, :cond_5

    .line 84
    .line 85
    :cond_4
    goto :goto_0

    .line 86
    :cond_5
    invoke-virtual {v3}, Lxad;->g()Lxaf;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    :goto_1
    if-nez p0, :cond_9

    .line 91
    .line 92
    invoke-static {v0, p1}, Lpiq;->aE(Llhc;Lpho;)Lxaf;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-virtual {p0}, Lxaf;->isEmpty()Z

    .line 97
    .line 98
    .line 99
    move-result p1

    .line 100
    if-eqz p1, :cond_6

    .line 101
    .line 102
    sget-object p0, Lxej;->a:Lxej;

    .line 103
    .line 104
    goto :goto_3

    .line 105
    :cond_6
    new-instance p1, Lazq;

    .line 106
    .line 107
    const/4 v0, 0x0

    .line 108
    invoke-direct {p1, v0}, Lazq;-><init>(I)V

    .line 109
    .line 110
    .line 111
    invoke-static {}, Lphn;->a()Lwyx;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 116
    .line 117
    .line 118
    move-result v3

    .line 119
    :goto_2
    if-ge v0, v3, :cond_8

    .line 120
    .line 121
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    check-cast v4, Lpho;

    .line 126
    .line 127
    invoke-virtual {p0, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    move-result v5

    .line 131
    if-eqz v5, :cond_7

    .line 132
    .line 133
    invoke-interface {v4}, Lpho;->h()Lskw;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    invoke-virtual {p1, v4}, Lazq;->add(Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    move-result v4

    .line 141
    if-eqz v4, :cond_7

    .line 142
    .line 143
    add-int/lit8 v1, v1, -0x1

    .line 144
    .line 145
    if-eqz v1, :cond_8

    .line 146
    .line 147
    :cond_7
    add-int/lit8 v0, v0, 0x1

    .line 148
    .line 149
    goto :goto_2

    .line 150
    :cond_8
    invoke-static {p1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    :cond_9
    :goto_3
    return-object p0

    .line 155
    :goto_4
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 156
    throw p1

    .line 157
    :catchall_0
    move-exception p1

    .line 158
    goto :goto_4
.end method

.method public final x(Lpho;)Lxaf;
    .locals 3

    .line 1
    iget-boolean v0, p0, Lpiq;->u:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lpiq;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lxhd;

    .line 12
    .line 13
    const/16 p1, 0x92f

    .line 14
    .line 15
    const-string v0, "InputMethodEntryManager.java"

    .line 16
    .line 17
    const-string v1, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 18
    .line 19
    const-string v2, "getSupportedMultilingualLanguages"

    .line 20
    .line 21
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lxhd;

    .line 26
    .line 27
    const-string p1, "getSupportedMultilingualLanguages is called before initialized"

    .line 28
    .line 29
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    sget-object p0, Lxej;->a:Lxej;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-virtual {p0, p1}, Lpiq;->ao(Lpho;)Llhc;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    if-eqz p0, :cond_1

    .line 40
    .line 41
    invoke-static {p0, p1}, Lpiq;->aE(Llhc;Lpho;)Lxaf;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :cond_1
    sget-object p0, Lxej;->a:Lxej;

    .line 47
    .line 48
    :goto_0
    return-object p0
.end method

.method public final y(Lpho;IZ)Ljava/lang/CharSequence;
    .locals 1

    .line 1
    if-eqz p2, :cond_3

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p2, v0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p2, v0, :cond_1

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lpiq;->z(Lpho;)Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    if-eqz p2, :cond_0

    .line 14
    .line 15
    invoke-direct {p0, p1, p3}, Lpiq;->ar(Lpho;Z)Ljava/lang/CharSequence;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-direct {p0, p1, p3}, Lpiq;->as(Lpho;Z)Ljava/lang/CharSequence;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    invoke-direct {p0, p1, p3}, Lpiq;->at(Lpho;Z)Ljava/lang/CharSequence;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    if-nez p0, :cond_4

    .line 30
    .line 31
    const-string p0, ""

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_2
    invoke-direct {p0, p1, p3}, Lpiq;->as(Lpho;Z)Ljava/lang/CharSequence;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    goto :goto_0

    .line 39
    :cond_3
    invoke-direct {p0, p1, p3}, Lpiq;->ar(Lpho;Z)Ljava/lang/CharSequence;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    :cond_4
    :goto_0
    return-object p0
.end method

.method public final z(Lpho;)Z
    .locals 7

    .line 1
    invoke-interface {p1}, Lpho;->x()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-nez p0, :cond_2

    .line 7
    .line 8
    invoke-static {}, Lphn;->a()Lwyx;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    const/4 v2, 0x0

    .line 17
    move v3, v2

    .line 18
    :goto_0
    if-ge v3, v1, :cond_1

    .line 19
    .line 20
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    check-cast v4, Lpho;

    .line 25
    .line 26
    invoke-interface {v4}, Lpho;->i()Lskw;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    move-object v6, p1

    .line 31
    check-cast v6, Lphx;

    .line 32
    .line 33
    iget-object v6, v6, Lphx;->b:Lskw;

    .line 34
    .line 35
    invoke-virtual {v5, v6}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    if-eqz v5, :cond_0

    .line 40
    .line 41
    invoke-virtual {v4, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-eqz v4, :cond_2

    .line 46
    .line 47
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    move v0, v2

    .line 51
    :cond_2
    return v0
.end method
