.class public final Ltix;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final f:Lvki;


# instance fields
.field public final a:Lvkh;

.field private final b:Lvkg;

.field private final c:Ltjl;

.field private final d:Ljava/util/concurrent/atomic/AtomicBoolean;

.field private final e:Lvon;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltix;->f:Lvki;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Lvkh;Lvkg;Lvon;Ltjl;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "googleAsrServiceStub"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string v0, "googleAsrServiceFutureStub"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    if-nez p4, :cond_2

    .line 16
    .line 17
    const-string v0, "debounceHelper"

    .line 18
    .line 19
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p1, p0, Ltix;->a:Lvkh;

    .line 26
    .line 27
    iput-object p2, p0, Ltix;->b:Lvkg;

    .line 28
    .line 29
    iput-object p3, p0, Ltix;->e:Lvon;

    .line 30
    .line 31
    iput-object p4, p0, Ltix;->c:Ltjl;

    .line 32
    .line 33
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 34
    .line 35
    const/4 p2, 0x0

    .line 36
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 37
    .line 38
    .line 39
    iput-object p1, p0, Ltix;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 40
    .line 41
    return-void
.end method

.method private static final b(Ljava/util/List;)Z
    .locals 3

    .line 1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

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
    if-eqz v0, :cond_2

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lvkp;

    .line 16
    .line 17
    iget v1, v0, Lvkp;->c:I

    .line 18
    .line 19
    const/4 v2, 0x6

    .line 20
    if-ne v1, v2, :cond_0

    .line 21
    .line 22
    iget-object v0, v0, Lvkp;->d:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast v0, Lvju;

    .line 25
    .line 26
    goto :goto_1

    .line 27
    :cond_0
    sget-object v0, Lvju;->a:Lvju;

    .line 28
    .line 29
    :goto_1
    iget v0, v0, Lvju;->b:I

    .line 30
    .line 31
    const/16 v1, 0x10c

    .line 32
    .line 33
    if-ne v0, v1, :cond_1

    .line 34
    .line 35
    const/4 p0, 0x1

    .line 36
    goto :goto_2

    .line 37
    :cond_1
    goto :goto_0

    .line 38
    :cond_2
    const/4 p0, 0x0

    .line 39
    :goto_2
    return p0
.end method


# virtual methods
.method public final a(Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    const-string v0, "build(...)"

    .line 2
    .line 3
    instance-of v1, p1, Ltiw;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    move-object v1, p1

    .line 8
    check-cast v1, Ltiw;

    .line 9
    .line 10
    iget v2, v1, Ltiw;->c:I

    .line 11
    .line 12
    const/high16 v3, -0x80000000

    .line 13
    .line 14
    and-int v4, v2, v3

    .line 15
    .line 16
    if-eqz v4, :cond_0

    .line 17
    .line 18
    sub-int/2addr v2, v3

    .line 19
    iput v2, v1, Ltiw;->c:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance v1, Ltiw;

    .line 23
    .line 24
    invoke-direct {v1, p0, p1}, Ltiw;-><init>(Ltix;Lacvx;)V

    .line 25
    .line 26
    .line 27
    :goto_0
    iget-object p1, v1, Ltiw;->a:Ljava/lang/Object;

    .line 28
    .line 29
    sget-object v2, Lacwf;->a:Lacwf;

    .line 30
    .line 31
    iget v3, v1, Ltiw;->c:I

    .line 32
    .line 33
    const/4 v4, 0x1

    .line 34
    const/4 v5, 0x0

    .line 35
    if-eqz v3, :cond_2

    .line 36
    .line 37
    if-ne v3, v4, :cond_1

    .line 38
    .line 39
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 40
    .line 41
    .line 42
    goto/16 :goto_2

    .line 43
    .line 44
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 45
    .line 46
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    iget-object p1, p0, Ltix;->e:Lvon;

    .line 56
    .line 57
    invoke-virtual {p1}, Lvon;->g()Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-nez p1, :cond_3

    .line 62
    .line 63
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 64
    .line 65
    return-object v2

    .line 66
    :cond_3
    iget-object p1, p0, Ltix;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 67
    .line 68
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    if-eqz p1, :cond_4

    .line 73
    .line 74
    new-array p0, v5, [Ljava/lang/Object;

    .line 75
    .line 76
    const-string p1, "Speech Enhancement model is already downloaded (based on cached result). [SD]"

    .line 77
    .line 78
    invoke-static {p1, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 82
    .line 83
    return-object v2

    .line 84
    :cond_4
    iget-object p1, p0, Ltix;->c:Ltjl;

    .line 85
    .line 86
    sget-object v3, Ltjl;->a:Lj$/time/Duration;

    .line 87
    .line 88
    if-nez v3, :cond_5

    .line 89
    .line 90
    const-string v6, "debounceInterval"

    .line 91
    .line 92
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    :cond_5
    iget-object v6, p1, Ltjl;->c:Ljava/util/Map;

    .line 96
    .line 97
    const-string v7, "SPEECH_ENHANCEMENT_MODEL_DOWNLOAD"

    .line 98
    .line 99
    invoke-interface {v6, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v8

    .line 103
    check-cast v8, Lj$/time/Instant;

    .line 104
    .line 105
    if-nez v8, :cond_6

    .line 106
    .line 107
    iget-object p1, p1, Ltjl;->b:Lxzd;

    .line 108
    .line 109
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-interface {v6, v7, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_6
    iget-object p1, p1, Ltjl;->b:Lxzd;

    .line 118
    .line 119
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 120
    .line 121
    .line 122
    move-result-object p1

    .line 123
    const-string v9, "instant(...)"

    .line 124
    .line 125
    invoke-static {p1, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    invoke-static {v8, p1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 129
    .line 130
    .line 131
    move-result-object v8

    .line 132
    invoke-virtual {v8, v3}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 133
    .line 134
    .line 135
    move-result v3

    .line 136
    if-gez v3, :cond_7

    .line 137
    .line 138
    new-array p0, v5, [Ljava/lang/Object;

    .line 139
    .line 140
    const-string p1, "Throttling Speech Enhancement model availability check. [SD]"

    .line 141
    .line 142
    invoke-static {p1, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 143
    .line 144
    .line 145
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 146
    .line 147
    return-object v2

    .line 148
    :cond_7
    invoke-interface {v6, v7, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    :goto_1
    :try_start_1
    iget-object p1, p0, Ltix;->b:Lvkg;

    .line 152
    .line 153
    sget-object v3, Lvko;->a:Lvko;

    .line 154
    .line 155
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 156
    .line 157
    .line 158
    move-result-object v3

    .line 159
    check-cast v3, Laaxb;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 160
    .line 161
    const-string v6, "builder"

    .line 162
    .line 163
    if-nez v3, :cond_8

    .line 164
    .line 165
    :try_start_2
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    :cond_8
    sget-object v7, Lvjv;->a:Lvjv;

    .line 169
    .line 170
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 171
    .line 172
    .line 173
    move-result-object v7

    .line 174
    if-nez v7, :cond_9

    .line 175
    .line 176
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    :cond_9
    invoke-virtual {v7}, Laawz;->O()V

    .line 180
    .line 181
    .line 182
    iget-object v6, v7, Laawz;->b:Laaxe;

    .line 183
    .line 184
    check-cast v6, Lvjv;

    .line 185
    .line 186
    iget v8, v6, Lvjv;->b:I

    .line 187
    .line 188
    or-int/2addr v8, v4

    .line 189
    iput v8, v6, Lvjv;->b:I

    .line 190
    .line 191
    const/16 v8, 0x10c

    .line 192
    .line 193
    iput v8, v6, Lvjv;->c:I

    .line 194
    .line 195
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 196
    .line 197
    .line 198
    move-result-object v6

    .line 199
    invoke-static {v6, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    check-cast v6, Lvjv;

    .line 203
    .line 204
    const-string v7, "value"

    .line 205
    .line 206
    if-nez v6, :cond_a

    .line 207
    .line 208
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    :cond_a
    invoke-virtual {v3}, Laawz;->O()V

    .line 212
    .line 213
    .line 214
    iget-object v7, v3, Laaxb;->b:Laaxe;

    .line 215
    .line 216
    check-cast v7, Lvko;

    .line 217
    .line 218
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    iput-object v6, v7, Lvko;->d:Ljava/lang/Object;

    .line 222
    .line 223
    const/4 v6, 0x7

    .line 224
    iput v6, v7, Lvko;->c:I

    .line 225
    .line 226
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    invoke-static {v3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    check-cast v3, Lvko;

    .line 234
    .line 235
    invoke-virtual {p1, v3}, Lvkg;->b(Lvko;)Lycb;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    iput v4, v1, Ltiw;->c:I

    .line 240
    .line 241
    invoke-static {p1, v1}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object p1

    .line 245
    if-eq p1, v2, :cond_e

    .line 246
    .line 247
    :goto_2
    check-cast p1, Lvkq;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0

    .line 248
    .line 249
    iget-object v0, p1, Lvkq;->b:Laaxu;

    .line 250
    .line 251
    const-string v1, "getDownloadedModelList(...)"

    .line 252
    .line 253
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    invoke-static {v0}, Ltix;->b(Ljava/util/List;)Z

    .line 257
    .line 258
    .line 259
    move-result v0

    .line 260
    if-nez v0, :cond_d

    .line 261
    .line 262
    iget-object p0, p1, Lvkq;->d:Laaxu;

    .line 263
    .line 264
    const-string v0, "getDownloadingModelList(...)"

    .line 265
    .line 266
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 267
    .line 268
    .line 269
    invoke-static {p0}, Ltix;->b(Ljava/util/List;)Z

    .line 270
    .line 271
    .line 272
    move-result p0

    .line 273
    if-nez p0, :cond_c

    .line 274
    .line 275
    iget-object p0, p1, Lvkq;->c:Laaxu;

    .line 276
    .line 277
    const-string p1, "getDownloadableModelList(...)"

    .line 278
    .line 279
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    invoke-static {p0}, Ltix;->b(Ljava/util/List;)Z

    .line 283
    .line 284
    .line 285
    move-result p0

    .line 286
    if-eqz p0, :cond_b

    .line 287
    .line 288
    new-array p0, v5, [Ljava/lang/Object;

    .line 289
    .line 290
    const-string p1, "Speech Enhancement model is not downloaded but available for download. [SD]"

    .line 291
    .line 292
    invoke-static {p1, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 293
    .line 294
    .line 295
    sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 296
    .line 297
    goto :goto_3

    .line 298
    :cond_b
    new-array p0, v5, [Ljava/lang/Object;

    .line 299
    .line 300
    sget-object p1, Ltkg;->a:Lxhg;

    .line 301
    .line 302
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 303
    .line 304
    .line 305
    move-result-object p1

    .line 306
    check-cast p1, Lxhd;

    .line 307
    .line 308
    const/16 v0, 0x1e

    .line 309
    .line 310
    const-string v1, "SpeechEnhancementLogger.java"

    .line 311
    .line 312
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/shared/SpeechEnhancementLogger"

    .line 313
    .line 314
    const-string v3, "logAtWarning"

    .line 315
    .line 316
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object p1

    .line 320
    check-cast p1, Lxhd;

    .line 321
    .line 322
    const-string v0, "Speech Enhancement model is not supported. [SD]"

    .line 323
    .line 324
    invoke-interface {p1, v0, p0}, Lxhd;->W(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 325
    .line 326
    .line 327
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 328
    .line 329
    goto :goto_3

    .line 330
    :cond_c
    new-array p0, v5, [Ljava/lang/Object;

    .line 331
    .line 332
    const-string p1, "Speech Enhancement model download is in progress. [SD]"

    .line 333
    .line 334
    invoke-static {p1, p0}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 335
    .line 336
    .line 337
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 338
    .line 339
    goto :goto_3

    .line 340
    :cond_d
    new-array p1, v5, [Ljava/lang/Object;

    .line 341
    .line 342
    const-string v0, "Speech Enhancement model is already downloaded. [SD]"

    .line 343
    .line 344
    invoke-static {v0, p1}, Ltkg;->a(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 345
    .line 346
    .line 347
    iget-object p0, p0, Ltix;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 348
    .line 349
    invoke-virtual {p0, v4}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 350
    .line 351
    .line 352
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 353
    .line 354
    goto :goto_3

    .line 355
    :catch_0
    move-exception p0

    .line 356
    new-array p1, v5, [Ljava/lang/Object;

    .line 357
    .line 358
    const-string v0, "Speech Enhancement model availability check failed. [SD]"

    .line 359
    .line 360
    invoke-static {p0, v0, p1}, Ltkg;->b(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 361
    .line 362
    .line 363
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 364
    .line 365
    :cond_e
    :goto_3
    return-object v2
.end method
