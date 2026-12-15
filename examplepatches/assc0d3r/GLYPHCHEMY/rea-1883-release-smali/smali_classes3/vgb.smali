.class public final Lvgb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lspy;Lsqe;)V
    .locals 0

    .line 24
    iput-object p1, p0, Lvgb;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lvgb;->b:Ljava/lang/Object;

    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    const/4 p2, 0x0

    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    iput-object p1, p0, Lvgb;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Luww;Legd;Ldyc;)V
    .locals 0

    .line 25
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lvgb;->c:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Lvgb;->a:Ljava/lang/Object;

    iput-object p3, p0, Lvgb;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lvgc;Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvgb;->c:Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Lvgb;->a:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance p1, Lvga;

    .line 12
    .line 13
    invoke-direct {p1, p0, p3, p4}, Lvga;-><init>(Lvgb;II)V

    .line 14
    .line 15
    .line 16
    new-instance p2, Lvfz;

    .line 17
    .line 18
    invoke-direct {p2, p1}, Lvfz;-><init>(Lwsj;)V

    .line 19
    .line 20
    .line 21
    iput-object p2, p0, Lvgb;->b:Ljava/lang/Object;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a(Laayh;Landroid/content/res/Resources;I)V
    .locals 0

    .line 1
    invoke-virtual {p2, p3}, Landroid/content/res/Resources;->openRawResource(I)Ljava/io/InputStream;

    .line 2
    .line 3
    .line 4
    move-result-object p2

    .line 5
    :try_start_0
    iget-object p0, p0, Lvgb;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Lvgc;

    .line 8
    .line 9
    iget-object p0, p0, Lvgc;->f:Lywd;

    .line 10
    .line 11
    iget p3, p0, Lywd;->b:I

    .line 12
    .line 13
    add-int/lit8 p3, p3, 0x1

    .line 14
    .line 15
    iput p3, p0, Lywd;->b:I

    .line 16
    .line 17
    invoke-virtual {p2}, Ljava/io/InputStream;->available()I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    const/16 p3, 0x1000

    .line 22
    .line 23
    invoke-static {p3, p0}, Ljava/lang/Math;->min(II)I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    const/16 p3, 0x200

    .line 28
    .line 29
    invoke-static {p3, p0}, Ljava/lang/Math;->max(II)I

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    invoke-static {p2, p0}, Laawj;->K(Ljava/io/InputStream;I)Laawj;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    sget-object p3, Laawt;->a:Laawt;

    .line 38
    .line 39
    check-cast p1, Laawz;

    .line 40
    .line 41
    invoke-virtual {p1, p0, p3}, Laawz;->S(Laawj;Laawt;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 42
    .line 43
    .line 44
    if-eqz p2, :cond_0

    .line 45
    .line 46
    invoke-virtual {p2}, Ljava/io/InputStream;->close()V

    .line 47
    .line 48
    .line 49
    :cond_0
    return-void

    .line 50
    :catchall_0
    move-exception p0

    .line 51
    if-eqz p2, :cond_1

    .line 52
    .line 53
    :try_start_1
    invoke-virtual {p2}, Ljava/io/InputStream;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :catchall_1
    move-exception p1

    .line 58
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 59
    .line 60
    .line 61
    :cond_1
    :goto_0
    throw p0
.end method

.method public final b(Lvgj;)V
    .locals 12

    .line 1
    const-string v0, "audioData"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget v0, p1, Lvgj;->b:I

    .line 7
    .line 8
    const/4 v1, 0x3

    .line 9
    const/4 v2, 0x2

    .line 10
    const/4 v3, 0x0

    .line 11
    const/4 v4, 0x1

    .line 12
    if-eqz v0, :cond_3

    .line 13
    .line 14
    if-eq v0, v4, :cond_2

    .line 15
    .line 16
    if-eq v0, v2, :cond_1

    .line 17
    .line 18
    const/4 v5, 0x7

    .line 19
    if-eq v0, v5, :cond_0

    .line 20
    .line 21
    move v5, v3

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    move v5, v1

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    move v5, v2

    .line 26
    goto :goto_0

    .line 27
    :cond_2
    move v5, v4

    .line 28
    goto :goto_0

    .line 29
    :cond_3
    const/4 v5, 0x4

    .line 30
    :goto_0
    if-eqz v5, :cond_12

    .line 31
    .line 32
    add-int/lit8 v5, v5, -0x1

    .line 33
    .line 34
    const-string v6, "AudioSession.kt"

    .line 35
    .line 36
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession$AudioBytesReceiverImpl"

    .line 37
    .line 38
    if-eqz v5, :cond_6

    .line 39
    .line 40
    const-string p1, "onNext"

    .line 41
    .line 42
    if-eq v5, v4, :cond_5

    .line 43
    .line 44
    if-eq v5, v2, :cond_11

    .line 45
    .line 46
    if-ne v5, v1, :cond_4

    .line 47
    .line 48
    sget-object p0, Lspy;->a:Lxhg;

    .line 49
    .line 50
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    const/16 v0, 0x10c

    .line 55
    .line 56
    invoke-interface {p0, v7, p1, v0, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast p0, Lxhd;

    .line 61
    .line 62
    const-string p1, "Got unhandled AudioData.DATA_NOT_SET [SD]"

    .line 63
    .line 64
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :cond_4
    new-instance p0, Lacti;

    .line 69
    .line 70
    invoke-direct {p0}, Lacti;-><init>()V

    .line 71
    .line 72
    .line 73
    throw p0

    .line 74
    :cond_5
    sget-object v0, Lspy;->a:Lxhg;

    .line 75
    .line 76
    iget-object v0, p0, Lvgb;->c:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v0, Lspy;

    .line 79
    .line 80
    iget-object v1, v0, Lspy;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 81
    .line 82
    invoke-virtual {v1, v3, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    if-eqz v1, :cond_11

    .line 87
    .line 88
    sget-object v1, Lspy;->a:Lxhg;

    .line 89
    .line 90
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    const/16 v2, 0xff

    .line 95
    .line 96
    invoke-interface {v1, v7, p1, v2, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    check-cast p1, Lxhd;

    .line 101
    .line 102
    const-string v1, "Unexpected audio/END_OF_DATA before end of capture. [SD]"

    .line 103
    .line 104
    invoke-interface {p1, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    invoke-virtual {v0}, Lspy;->a()Lycb;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    iget-object v0, v0, Lspy;->o:Ljava/lang/String;

    .line 112
    .line 113
    new-array v1, v4, [Ljava/lang/Object;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    const-string v0, "Failed to stop audio session in %s. [SD]"

    .line 118
    .line 119
    invoke-static {p1, v0, v1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    iget-object p0, p0, Lvgb;->b:Ljava/lang/Object;

    .line 123
    .line 124
    sget-object p1, Lsqw;->a:Lsqw;

    .line 125
    .line 126
    check-cast p0, Lsqe;

    .line 127
    .line 128
    invoke-virtual {p0, p1}, Lsqe;->a(Lsqw;)V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :cond_6
    if-ne v0, v4, :cond_7

    .line 133
    .line 134
    iget-object v0, p1, Lvgj;->c:Ljava/lang/Object;

    .line 135
    .line 136
    check-cast v0, Lvgi;

    .line 137
    .line 138
    goto :goto_1

    .line 139
    :cond_7
    sget-object v0, Lvgi;->a:Lvgi;

    .line 140
    .line 141
    :goto_1
    iget-object v0, v0, Lvgi;->c:Laawg;

    .line 142
    .line 143
    invoke-virtual {v0}, Laawg;->A()[B

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    sget-object v1, Lspy;->a:Lxhg;

    .line 148
    .line 149
    array-length v1, v0

    .line 150
    iget-object v2, p0, Lvgb;->c:Ljava/lang/Object;

    .line 151
    .line 152
    iget v5, p1, Lvgj;->b:I

    .line 153
    .line 154
    if-ne v5, v4, :cond_8

    .line 155
    .line 156
    iget-object v5, p1, Lvgj;->c:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast v5, Lvgi;

    .line 159
    .line 160
    goto :goto_2

    .line 161
    :cond_8
    sget-object v5, Lvgi;->a:Lvgi;

    .line 162
    .line 163
    :goto_2
    iget-object v5, v5, Lvgi;->c:Laawg;

    .line 164
    .line 165
    invoke-virtual {v5}, Laawg;->c()I

    .line 166
    .line 167
    .line 168
    sget-object v5, Lspy;->a:Lxhg;

    .line 169
    .line 170
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    check-cast v8, Lxhd;

    .line 175
    .line 176
    const/16 v9, 0x12c

    .line 177
    .line 178
    sget-object v10, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 179
    .line 180
    invoke-interface {v8, v9, v10}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object v8

    .line 184
    const-string v9, "onAudio"

    .line 185
    .line 186
    const/16 v10, 0xb5

    .line 187
    .line 188
    const-string v11, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 189
    .line 190
    invoke-interface {v8, v11, v9, v10, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 191
    .line 192
    .line 193
    move-result-object v8

    .line 194
    check-cast v8, Lxhd;

    .line 195
    .line 196
    iget v9, p1, Lvgj;->b:I

    .line 197
    .line 198
    if-ne v9, v4, :cond_9

    .line 199
    .line 200
    iget-object v9, p1, Lvgj;->c:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast v9, Lvgi;

    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_9
    sget-object v9, Lvgi;->a:Lvgi;

    .line 206
    .line 207
    :goto_3
    iget-object v9, v9, Lvgi;->c:Laawg;

    .line 208
    .line 209
    invoke-virtual {v9}, Laawg;->c()I

    .line 210
    .line 211
    .line 212
    move-result v9

    .line 213
    const-string v10, "#onAudioData: %s bytes [SD]"

    .line 214
    .line 215
    invoke-interface {v8, v10, v9}, Lxhd;->u(Ljava/lang/String;I)V

    .line 216
    .line 217
    .line 218
    move-object v8, v2

    .line 219
    check-cast v8, Lspy;

    .line 220
    .line 221
    iget-object v9, v8, Lspy;->j:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 222
    .line 223
    invoke-virtual {v9, v3, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 224
    .line 225
    .line 226
    move-result v9

    .line 227
    if-eqz v9, :cond_a

    .line 228
    .line 229
    iget-object v9, v8, Lspy;->d:Ltea;

    .line 230
    .line 231
    iget-object v10, v8, Lspy;->k:Ljava/util/concurrent/atomic/AtomicReference;

    .line 232
    .line 233
    invoke-virtual {v10}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object v10

    .line 237
    check-cast v10, Lkyd;

    .line 238
    .line 239
    invoke-interface {v9, v10}, Ltea;->m(Lkyd;)V

    .line 240
    .line 241
    .line 242
    :cond_a
    iget-object v9, v8, Lspy;->d:Ltea;

    .line 243
    .line 244
    iget v10, p1, Lvgj;->b:I

    .line 245
    .line 246
    if-ne v10, v4, :cond_b

    .line 247
    .line 248
    iget-object v10, p1, Lvgj;->c:Ljava/lang/Object;

    .line 249
    .line 250
    check-cast v10, Lvgi;

    .line 251
    .line 252
    goto :goto_4

    .line 253
    :cond_b
    sget-object v10, Lvgi;->a:Lvgi;

    .line 254
    .line 255
    :goto_4
    iget-object v10, v10, Lvgi;->c:Laawg;

    .line 256
    .line 257
    invoke-interface {v9, v10}, Ltea;->e(Laawg;)V

    .line 258
    .line 259
    .line 260
    iget-object v9, v8, Lspy;->n:Ltli;

    .line 261
    .line 262
    if-eqz v9, :cond_d

    .line 263
    .line 264
    iget v10, p1, Lvgj;->b:I

    .line 265
    .line 266
    if-ne v10, v4, :cond_c

    .line 267
    .line 268
    iget-object v10, p1, Lvgj;->c:Ljava/lang/Object;

    .line 269
    .line 270
    check-cast v10, Lvgi;

    .line 271
    .line 272
    goto :goto_5

    .line 273
    :cond_c
    sget-object v10, Lvgi;->a:Lvgi;

    .line 274
    .line 275
    :goto_5
    iget-object v10, v10, Lvgi;->c:Laawg;

    .line 276
    .line 277
    invoke-virtual {v10}, Laawg;->A()[B

    .line 278
    .line 279
    .line 280
    move-result-object v10

    .line 281
    array-length v11, v10

    .line 282
    invoke-virtual {v9, v10, v11}, Ltli;->g([BI)V

    .line 283
    .line 284
    .line 285
    :cond_d
    new-instance v9, Lqqo;

    .line 286
    .line 287
    const/16 v10, 0x14

    .line 288
    .line 289
    invoke-direct {v9, v2, p1, v10}, Lqqo;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 290
    .line 291
    .line 292
    iget-object p1, v8, Lspy;->g:Ljava/util/concurrent/Executor;

    .line 293
    .line 294
    invoke-static {v9, p1}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 295
    .line 296
    .line 297
    move-result-object p1

    .line 298
    iget-object v2, v8, Lspy;->o:Ljava/lang/String;

    .line 299
    .line 300
    new-array v9, v4, [Ljava/lang/Object;

    .line 301
    .line 302
    aput-object v2, v9, v3

    .line 303
    .line 304
    const-string v2, "Failed to handle audio in %s. [SD]"

    .line 305
    .line 306
    invoke-static {p1, v2, v9}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 307
    .line 308
    .line 309
    iget-object p1, v8, Lspy;->f:Landroid/content/Context;

    .line 310
    .line 311
    invoke-static {p1}, Ltma;->c(Landroid/content/Context;)Z

    .line 312
    .line 313
    .line 314
    move-result p1

    .line 315
    if-nez p1, :cond_11

    .line 316
    .line 317
    move p1, v3

    .line 318
    :goto_6
    if-ge p1, v1, :cond_f

    .line 319
    .line 320
    aget-byte v2, v0, p1

    .line 321
    .line 322
    if-nez v2, :cond_e

    .line 323
    .line 324
    add-int/lit8 p1, p1, 0x1

    .line 325
    .line 326
    goto :goto_6

    .line 327
    :cond_e
    iget-object p0, p0, Lvgb;->a:Ljava/lang/Object;

    .line 328
    .line 329
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 330
    .line 331
    invoke-virtual {p0, v3}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 332
    .line 333
    .line 334
    goto :goto_7

    .line 335
    :cond_f
    iget-object p1, p0, Lvgb;->a:Ljava/lang/Object;

    .line 336
    .line 337
    check-cast p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 338
    .line 339
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->incrementAndGet()I

    .line 340
    .line 341
    .line 342
    move-result p1

    .line 343
    const-string v0, "checkAndLogOnlyZeros"

    .line 344
    .line 345
    if-le p1, v4, :cond_10

    .line 346
    .line 347
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 348
    .line 349
    .line 350
    move-result-object v1

    .line 351
    check-cast v1, Lxhd;

    .line 352
    .line 353
    sget-object v2, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 354
    .line 355
    invoke-interface {v1, v4, v2}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 356
    .line 357
    .line 358
    move-result-object v1

    .line 359
    const/16 v2, 0x118

    .line 360
    .line 361
    invoke-interface {v1, v7, v0, v2, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 362
    .line 363
    .line 364
    move-result-object v1

    .line 365
    check-cast v1, Lxhd;

    .line 366
    .line 367
    int-to-long v2, p1

    .line 368
    new-instance v4, Luug;

    .line 369
    .line 370
    invoke-direct {v4, v2, v3}, Luug;-><init>(J)V

    .line 371
    .line 372
    .line 373
    const-string v2, "Received %s chunks of bytes with only zeros. [SD]"

    .line 374
    .line 375
    invoke-interface {v1, v2, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 376
    .line 377
    .line 378
    :cond_10
    sget v1, Lspy;->c:I

    .line 379
    .line 380
    if-lt p1, v1, :cond_11

    .line 381
    .line 382
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object p1

    .line 386
    const/16 v1, 0x123

    .line 387
    .line 388
    invoke-interface {p1, v7, v0, v1, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 389
    .line 390
    .line 391
    move-result-object p1

    .line 392
    check-cast p1, Lxhd;

    .line 393
    .line 394
    const-string v0, "Only zeros received from Audio stream. [SD]"

    .line 395
    .line 396
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 397
    .line 398
    .line 399
    iget-object p0, p0, Lvgb;->b:Ljava/lang/Object;

    .line 400
    .line 401
    sget-object p1, Lsqw;->b:Lsqw;

    .line 402
    .line 403
    check-cast p0, Lsqe;

    .line 404
    .line 405
    invoke-virtual {p0, p1}, Lsqe;->a(Lsqw;)V

    .line 406
    .line 407
    .line 408
    :cond_11
    :goto_7
    return-void

    .line 409
    :cond_12
    const/4 p0, 0x0

    .line 410
    throw p0
.end method
