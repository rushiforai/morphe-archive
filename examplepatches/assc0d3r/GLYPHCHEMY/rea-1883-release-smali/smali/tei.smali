.class public final Ltei;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltef;


# static fields
.field public static final a:Lvki;

.field private static final b:Lxhg;

.field private static final c:Lj$/time/Duration;


# instance fields
.field private final d:Lten;

.field private final e:Lsqo;

.field private final f:Lqhw;

.field private final g:Ljava/util/concurrent/atomic/AtomicReference;

.field private final h:Lvon;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltei;->a:Lvki;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/logging/EligibilityLoggerImpl"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ltei;->b:Lxhg;

    .line 15
    .line 16
    const-wide/16 v0, 0x1e

    .line 17
    .line 18
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMinutes(J)Lj$/time/Duration;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    const-string v1, "ofMinutes(...)"

    .line 23
    .line 24
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Ltei;->c:Lj$/time/Duration;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lten;Lsqo;Lqhw;Lvon;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltei;->d:Lten;

    .line 5
    .line 6
    iput-object p2, p0, Ltei;->e:Lsqo;

    .line 7
    .line 8
    iput-object p3, p0, Ltei;->f:Lqhw;

    .line 9
    .line 10
    iput-object p4, p0, Ltei;->h:Lvon;

    .line 11
    .line 12
    sget-object p1, Ladod;->a:Ladod;

    .line 13
    .line 14
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    const-string p2, "builder"

    .line 21
    .line 22
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    const-string p2, "build(...)"

    .line 30
    .line 31
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    check-cast p1, Ladod;

    .line 35
    .line 36
    new-instance p2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 37
    .line 38
    invoke-direct {p2, p1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    iput-object p2, p0, Ltei;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 42
    .line 43
    new-instance p0, Ljava/util/concurrent/atomic/AtomicLong;

    .line 44
    .line 45
    const-wide/16 p1, 0x0

    .line 46
    .line 47
    invoke-direct {p0, p1, p2}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    .line 48
    .line 49
    .line 50
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Locale;Lesx;Ljava/util/Map;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p4, Lteh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lteh;

    .line 7
    .line 8
    iget v1, v0, Lteh;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lteh;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lteh;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Lteh;-><init>(Ltei;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p4, v0, Lteh;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lteh;->c:I

    .line 30
    .line 31
    const-string v3, "toLanguageTag(...)"

    .line 32
    .line 33
    const/4 v4, 0x1

    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    if-ne v2, v4, :cond_1

    .line 37
    .line 38
    iget-object p1, v0, Lteh;->f:Laawz;

    .line 39
    .line 40
    iget-object p3, v0, Lteh;->e:Lxei;

    .line 41
    .line 42
    iget-object p2, v0, Lteh;->d:Ljava/util/Locale;

    .line 43
    .line 44
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    move-object v9, p2

    .line 48
    move-object p2, p1

    .line 49
    move-object p1, v9

    .line 50
    goto/16 :goto_2

    .line 51
    .line 52
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0

    .line 60
    :cond_2
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    sget-object p4, Lsnk;->U:Lomh;

    .line 64
    .line 65
    invoke-interface {p4}, Lomh;->g()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p4

    .line 69
    check-cast p4, Ljava/lang/Boolean;

    .line 70
    .line 71
    invoke-virtual {p4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 72
    .line 73
    .line 74
    move-result p4

    .line 75
    if-eqz p4, :cond_8

    .line 76
    .line 77
    invoke-interface {p3, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result p4

    .line 81
    if-nez p4, :cond_3

    .line 82
    .line 83
    sget-object p4, Ltei;->b:Lxhg;

    .line 84
    .line 85
    invoke-virtual {p4}, Lxgw;->d()Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object p4

    .line 89
    const/16 v2, 0x4a

    .line 90
    .line 91
    const-string v5, "EligibilityLoggerImpl.kt"

    .line 92
    .line 93
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/logging/EligibilityLoggerImpl"

    .line 94
    .line 95
    const-string v7, "logEligibilityCheckResult"

    .line 96
    .line 97
    invoke-interface {p4, v6, v7, v2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 98
    .line 99
    .line 100
    move-result-object p4

    .line 101
    check-cast p4, Lxhd;

    .line 102
    .line 103
    const-string v2, "No eligibility for current dictation locale=%s. [SD]"

    .line 104
    .line 105
    invoke-interface {p4, v2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 106
    .line 107
    .line 108
    :cond_3
    iget-object p4, p0, Ltei;->d:Lten;

    .line 109
    .line 110
    invoke-virtual {p4, p2}, Lten;->e(Lesx;)Laawz;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    move-object p4, p3

    .line 115
    check-cast p4, Lxei;

    .line 116
    .line 117
    invoke-virtual {p4}, Lxei;->js()Lxaf;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    check-cast v2, Lxef;

    .line 122
    .line 123
    iget v5, v2, Lxef;->c:I

    .line 124
    .line 125
    new-instance v6, Ljava/util/ArrayList;

    .line 126
    .line 127
    invoke-direct {v6, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {v2}, Lxef;->k()Lxfo;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    if-eqz v5, :cond_4

    .line 139
    .line 140
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    check-cast v5, Ljava/util/Map$Entry;

    .line 145
    .line 146
    sget-object v7, Ladoj;->a:Ladoj;

    .line 147
    .line 148
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 149
    .line 150
    .line 151
    move-result-object v7

    .line 152
    invoke-static {v7}, Laeib;->l(Laawz;)Lzxb;

    .line 153
    .line 154
    .line 155
    move-result-object v7

    .line 156
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v8

    .line 160
    check-cast v8, Ljava/util/Locale;

    .line 161
    .line 162
    invoke-virtual {v8}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object v8

    .line 166
    invoke-static {v8, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 167
    .line 168
    .line 169
    invoke-virtual {v7, v8}, Lzxb;->P(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v5

    .line 176
    check-cast v5, Lkxh;

    .line 177
    .line 178
    invoke-virtual {v7, v5}, Lzxb;->O(Lkxh;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v7}, Lzxb;->N()Ladoj;

    .line 182
    .line 183
    .line 184
    move-result-object v5

    .line 185
    invoke-interface {v6, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    goto :goto_1

    .line 189
    :cond_4
    invoke-virtual {p2, v6}, Laawz;->cV(Ljava/lang/Iterable;)V

    .line 190
    .line 191
    .line 192
    iput-object p1, v0, Lteh;->d:Ljava/util/Locale;

    .line 193
    .line 194
    iput-object p4, v0, Lteh;->e:Lxei;

    .line 195
    .line 196
    iput-object p2, v0, Lteh;->f:Laawz;

    .line 197
    .line 198
    iput v4, v0, Lteh;->c:I

    .line 199
    .line 200
    invoke-virtual {p0, p3, v0}, Ltei;->c(Ljava/util/Map;Lacvx;)Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object p4

    .line 204
    if-eq p4, v1, :cond_9

    .line 205
    .line 206
    :goto_2
    check-cast p4, Ladoi;

    .line 207
    .line 208
    sget-object v0, Lkxj;->a:Lkxj;

    .line 209
    .line 210
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 211
    .line 212
    .line 213
    move-result-object v0

    .line 214
    invoke-static {v0}, Lktq;->i(Laawz;)Llhc;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    sget-object v1, Lkxh;->a:Lkxh;

    .line 219
    .line 220
    invoke-static {p3, p1, v1}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object p1

    .line 224
    check-cast p1, Lkxh;

    .line 225
    .line 226
    invoke-virtual {v0, p1}, Llhc;->f(Lkxh;)V

    .line 227
    .line 228
    .line 229
    check-cast p3, Lxei;

    .line 230
    .line 231
    invoke-virtual {p3}, Lxei;->js()Lxaf;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    check-cast p1, Lxef;

    .line 236
    .line 237
    invoke-virtual {p1}, Lxef;->k()Lxfo;

    .line 238
    .line 239
    .line 240
    move-result-object p1

    .line 241
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 242
    .line 243
    .line 244
    move-result p3

    .line 245
    if-eqz p3, :cond_5

    .line 246
    .line 247
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object p3

    .line 251
    check-cast p3, Ljava/util/Map$Entry;

    .line 252
    .line 253
    invoke-interface {p3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    check-cast v1, Ljava/util/Locale;

    .line 258
    .line 259
    invoke-interface {p3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object p3

    .line 263
    check-cast p3, Lkxh;

    .line 264
    .line 265
    invoke-virtual {v0}, Llhc;->h()V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v1}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v1

    .line 272
    invoke-static {v1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v0, v1, p3}, Llhc;->g(Ljava/lang/String;Lkxh;)V

    .line 276
    .line 277
    .line 278
    goto :goto_3

    .line 279
    :cond_5
    invoke-virtual {v0}, Llhc;->e()Lkxj;

    .line 280
    .line 281
    .line 282
    move-result-object p1

    .line 283
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 284
    .line 285
    .line 286
    move-result-object p3

    .line 287
    const-string v0, "build(...)"

    .line 288
    .line 289
    invoke-static {p3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    check-cast p3, Ladod;

    .line 293
    .line 294
    iget-object v1, p0, Ltei;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 295
    .line 296
    invoke-virtual {v1, p3}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object v1

    .line 300
    check-cast v1, Ladod;

    .line 301
    .line 302
    invoke-static {v1, p3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 303
    .line 304
    .line 305
    move-result p3

    .line 306
    if-eqz p3, :cond_6

    .line 307
    .line 308
    if-eqz p4, :cond_8

    .line 309
    .line 310
    :cond_6
    if-eqz p4, :cond_7

    .line 311
    .line 312
    invoke-virtual {p2}, Laawz;->O()V

    .line 313
    .line 314
    .line 315
    iget-object p3, p2, Laawz;->b:Laaxe;

    .line 316
    .line 317
    check-cast p3, Ladod;

    .line 318
    .line 319
    sget-object v1, Ladod;->a:Ladod;

    .line 320
    .line 321
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 322
    .line 323
    .line 324
    iput-object p4, p3, Ladod;->v:Ladoi;

    .line 325
    .line 326
    iget p4, p3, Ladod;->b:I

    .line 327
    .line 328
    const/high16 v1, 0x100000

    .line 329
    .line 330
    or-int/2addr p4, v1

    .line 331
    iput p4, p3, Ladod;->b:I

    .line 332
    .line 333
    :cond_7
    iget-object p3, p0, Ltei;->f:Lqhw;

    .line 334
    .line 335
    sget-object p4, Lsni;->q:Lsni;

    .line 336
    .line 337
    iget-object p0, p0, Ltei;->h:Lvon;

    .line 338
    .line 339
    invoke-virtual {p0}, Lvon;->e()Ltjf;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    const/4 v1, 0x3

    .line 344
    new-array v1, v1, [Ljava/lang/Object;

    .line 345
    .line 346
    aput-object p0, v1, v4

    .line 347
    .line 348
    sget-object p0, Ladoc;->a:Ladoc;

    .line 349
    .line 350
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    invoke-static {p0}, Laeib;->m(Laawz;)Lzxb;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 359
    .line 360
    .line 361
    move-result-object p2

    .line 362
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 363
    .line 364
    .line 365
    check-cast p2, Ladod;

    .line 366
    .line 367
    invoke-virtual {p0, p2}, Lzxb;->R(Ladod;)V

    .line 368
    .line 369
    .line 370
    invoke-virtual {p0}, Lzxb;->Q()Ladoc;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    const/4 p2, 0x0

    .line 375
    aput-object p1, v1, p2

    .line 376
    .line 377
    const/4 p1, 0x2

    .line 378
    aput-object p0, v1, p1

    .line 379
    .line 380
    invoke-interface {p3, p4, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 381
    .line 382
    .line 383
    :cond_8
    sget-object v1, Lactx;->a:Lactx;

    .line 384
    .line 385
    :cond_9
    return-object v1
.end method

.method public final b(Lesx;Ljava/util/Map;)V
    .locals 8

    .line 1
    const-string v0, "keyboardConfiguration"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Ltei;->d:Lten;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lten;->e(Lesx;)Laawz;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object p1, p1, Lesx;->e:Ljava/lang/String;

    .line 13
    .line 14
    invoke-static {p1}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    const-string v1, "forLanguageTag(...)"

    .line 19
    .line 20
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    if-eqz p2, :cond_0

    .line 24
    .line 25
    invoke-interface {p2, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Lkxh;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const/4 p1, 0x0

    .line 33
    :goto_0
    const-string v1, "build(...)"

    .line 34
    .line 35
    const/4 v2, 0x1

    .line 36
    if-eqz p1, :cond_1

    .line 37
    .line 38
    sget-object v3, Lkxi;->a:Lkxi;

    .line 39
    .line 40
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    const-string v4, "builder"

    .line 45
    .line 46
    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-virtual {v3}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v4, Lkxi;

    .line 55
    .line 56
    invoke-virtual {p1}, Lkxh;->a()I

    .line 57
    .line 58
    .line 59
    move-result p1

    .line 60
    iput p1, v4, Lkxi;->d:I

    .line 61
    .line 62
    iget p1, v4, Lkxi;->b:I

    .line 63
    .line 64
    or-int/2addr p1, v2

    .line 65
    iput p1, v4, Lkxi;->b:I

    .line 66
    .line 67
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    check-cast p1, Lkxi;

    .line 75
    .line 76
    invoke-virtual {v0}, Laawz;->O()V

    .line 77
    .line 78
    .line 79
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 80
    .line 81
    check-cast v3, Ladod;

    .line 82
    .line 83
    sget-object v4, Ladod;->a:Ladod;

    .line 84
    .line 85
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    iput-object p1, v3, Ladod;->c:Lkxi;

    .line 89
    .line 90
    iget p1, v3, Ladod;->b:I

    .line 91
    .line 92
    or-int/2addr p1, v2

    .line 93
    iput p1, v3, Ladod;->b:I

    .line 94
    .line 95
    :cond_1
    const-string p1, "toLanguageTag(...)"

    .line 96
    .line 97
    if-eqz p2, :cond_3

    .line 98
    .line 99
    move-object v3, p2

    .line 100
    check-cast v3, Lxei;

    .line 101
    .line 102
    invoke-virtual {v3}, Lxei;->js()Lxaf;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    new-instance v4, Ljava/util/ArrayList;

    .line 107
    .line 108
    const/16 v5, 0xa

    .line 109
    .line 110
    invoke-static {v3, v5}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 111
    .line 112
    .line 113
    move-result v5

    .line 114
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 115
    .line 116
    .line 117
    check-cast v3, Lxef;

    .line 118
    .line 119
    invoke-virtual {v3}, Lxef;->k()Lxfo;

    .line 120
    .line 121
    .line 122
    move-result-object v3

    .line 123
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 124
    .line 125
    .line 126
    move-result v5

    .line 127
    if-eqz v5, :cond_2

    .line 128
    .line 129
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    check-cast v5, Ljava/util/Map$Entry;

    .line 134
    .line 135
    sget-object v6, Ladoj;->a:Ladoj;

    .line 136
    .line 137
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 138
    .line 139
    .line 140
    move-result-object v6

    .line 141
    invoke-static {v6}, Laeib;->l(Laawz;)Lzxb;

    .line 142
    .line 143
    .line 144
    move-result-object v6

    .line 145
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v7

    .line 149
    check-cast v7, Ljava/util/Locale;

    .line 150
    .line 151
    invoke-virtual {v7}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object v7

    .line 155
    invoke-static {v7, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v6, v7}, Lzxb;->P(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v5

    .line 165
    check-cast v5, Lkxh;

    .line 166
    .line 167
    invoke-virtual {v6, v5}, Lzxb;->O(Lkxh;)V

    .line 168
    .line 169
    .line 170
    invoke-virtual {v6}, Lzxb;->N()Ladoj;

    .line 171
    .line 172
    .line 173
    move-result-object v5

    .line 174
    invoke-interface {v4, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 175
    .line 176
    .line 177
    goto :goto_1

    .line 178
    :cond_2
    invoke-virtual {v0, v4}, Laawz;->cV(Ljava/lang/Iterable;)V

    .line 179
    .line 180
    .line 181
    :cond_3
    sget-object v3, Lkxj;->a:Lkxj;

    .line 182
    .line 183
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 184
    .line 185
    .line 186
    move-result-object v3

    .line 187
    invoke-static {v3}, Lktq;->i(Laawz;)Llhc;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 192
    .line 193
    check-cast v4, Ladod;

    .line 194
    .line 195
    iget-object v4, v4, Ladod;->c:Lkxi;

    .line 196
    .line 197
    if-nez v4, :cond_4

    .line 198
    .line 199
    sget-object v4, Lkxi;->a:Lkxi;

    .line 200
    .line 201
    :cond_4
    iget v4, v4, Lkxi;->d:I

    .line 202
    .line 203
    invoke-static {v4}, Lkxh;->b(I)Lkxh;

    .line 204
    .line 205
    .line 206
    move-result-object v4

    .line 207
    if-nez v4, :cond_5

    .line 208
    .line 209
    sget-object v4, Lkxh;->T:Lkxh;

    .line 210
    .line 211
    :cond_5
    invoke-virtual {v3, v4}, Llhc;->f(Lkxh;)V

    .line 212
    .line 213
    .line 214
    if-eqz p2, :cond_6

    .line 215
    .line 216
    check-cast p2, Lxei;

    .line 217
    .line 218
    invoke-virtual {p2}, Lxei;->js()Lxaf;

    .line 219
    .line 220
    .line 221
    move-result-object p2

    .line 222
    check-cast p2, Lxef;

    .line 223
    .line 224
    invoke-virtual {p2}, Lxef;->k()Lxfo;

    .line 225
    .line 226
    .line 227
    move-result-object p2

    .line 228
    :goto_2
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 229
    .line 230
    .line 231
    move-result v4

    .line 232
    if-eqz v4, :cond_6

    .line 233
    .line 234
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v4

    .line 238
    check-cast v4, Ljava/util/Map$Entry;

    .line 239
    .line 240
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v5

    .line 244
    check-cast v5, Ljava/util/Locale;

    .line 245
    .line 246
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    move-result-object v4

    .line 250
    check-cast v4, Lkxh;

    .line 251
    .line 252
    invoke-virtual {v3}, Llhc;->h()V

    .line 253
    .line 254
    .line 255
    invoke-virtual {v5}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v5

    .line 259
    invoke-static {v5, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v3, v5, v4}, Llhc;->g(Ljava/lang/String;Lkxh;)V

    .line 263
    .line 264
    .line 265
    goto :goto_2

    .line 266
    :cond_6
    invoke-virtual {v3}, Llhc;->e()Lkxj;

    .line 267
    .line 268
    .line 269
    move-result-object p1

    .line 270
    const/4 p2, 0x2

    .line 271
    new-array p2, p2, [Ljava/lang/Object;

    .line 272
    .line 273
    const/4 v3, 0x0

    .line 274
    aput-object p1, p2, v3

    .line 275
    .line 276
    iget-object p0, p0, Ltei;->f:Lqhw;

    .line 277
    .line 278
    sget-object p1, Lsni;->r:Lsni;

    .line 279
    .line 280
    sget-object v3, Ladoc;->a:Ladoc;

    .line 281
    .line 282
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 283
    .line 284
    .line 285
    move-result-object v3

    .line 286
    invoke-static {v3}, Laeib;->m(Laawz;)Lzxb;

    .line 287
    .line 288
    .line 289
    move-result-object v3

    .line 290
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 295
    .line 296
    .line 297
    check-cast v0, Ladod;

    .line 298
    .line 299
    invoke-virtual {v3, v0}, Lzxb;->R(Ladod;)V

    .line 300
    .line 301
    .line 302
    invoke-virtual {v3}, Lzxb;->Q()Ladoc;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    aput-object v0, p2, v2

    .line 307
    .line 308
    invoke-interface {p0, p1, p2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 309
    .line 310
    .line 311
    return-void
.end method

.method public final c(Ljava/util/Map;Lacvx;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    instance-of v2, v0, Lteg;

    .line 6
    .line 7
    if-eqz v2, :cond_0

    .line 8
    .line 9
    move-object v2, v0

    .line 10
    check-cast v2, Lteg;

    .line 11
    .line 12
    iget v3, v2, Lteg;->c:I

    .line 13
    .line 14
    const/high16 v4, -0x80000000

    .line 15
    .line 16
    and-int v5, v3, v4

    .line 17
    .line 18
    if-eqz v5, :cond_0

    .line 19
    .line 20
    sub-int/2addr v3, v4

    .line 21
    iput v3, v2, Lteg;->c:I

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    new-instance v2, Lteg;

    .line 25
    .line 26
    invoke-direct {v2, v1, v0}, Lteg;-><init>(Ltei;Lacvx;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    iget-object v0, v2, Lteg;->a:Ljava/lang/Object;

    .line 30
    .line 31
    sget-object v3, Lacwf;->a:Lacwf;

    .line 32
    .line 33
    iget v4, v2, Lteg;->c:I

    .line 34
    .line 35
    const/4 v5, 0x1

    .line 36
    if-eqz v4, :cond_2

    .line 37
    .line 38
    if-ne v4, v5, :cond_1

    .line 39
    .line 40
    iget-object v2, v2, Lteg;->d:Lxei;

    .line 41
    .line 42
    :try_start_0
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 47
    .line 48
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 49
    .line 50
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw v0

    .line 54
    :cond_2
    invoke-static {v0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    :try_start_1
    iget-object v0, v1, Ltei;->e:Lsqo;

    .line 58
    .line 59
    iget-object v4, v0, Lsqo;->b:Lluk;

    .line 60
    .line 61
    invoke-virtual {v4}, Lluk;->h()Lycb;

    .line 62
    .line 63
    .line 64
    move-result-object v4

    .line 65
    new-instance v6, Lrhm;

    .line 66
    .line 67
    const/4 v7, 0x7

    .line 68
    invoke-direct {v6, v7}, Lrhm;-><init>(I)V

    .line 69
    .line 70
    .line 71
    iget-object v0, v0, Lsqo;->a:Ljava/util/concurrent/Executor;

    .line 72
    .line 73
    sget v7, Lwnx;->a:I

    .line 74
    .line 75
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 76
    .line 77
    .line 78
    move-result-object v7

    .line 79
    new-instance v8, Lwnv;

    .line 80
    .line 81
    invoke-direct {v8, v7, v6}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 82
    .line 83
    .line 84
    sget v6, Lyab;->c:I

    .line 85
    .line 86
    new-instance v6, Lyaa;

    .line 87
    .line 88
    invoke-direct {v6, v4, v8}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 89
    .line 90
    .line 91
    invoke-static {v0, v6}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    invoke-interface {v4, v6, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 96
    .line 97
    .line 98
    move-object/from16 v0, p1

    .line 99
    .line 100
    check-cast v0, Lxei;

    .line 101
    .line 102
    iput-object v0, v2, Lteg;->d:Lxei;

    .line 103
    .line 104
    iput v5, v2, Lteg;->c:I

    .line 105
    .line 106
    invoke-static {v6, v2}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 110
    if-eq v0, v3, :cond_1a

    .line 111
    .line 112
    move-object/from16 v2, p1

    .line 113
    .line 114
    :goto_1
    :try_start_2
    check-cast v0, Lj$/util/Optional;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 115
    .line 116
    goto :goto_3

    .line 117
    :catchall_0
    move-exception v0

    .line 118
    goto :goto_2

    .line 119
    :catchall_1
    move-exception v0

    .line 120
    move-object/from16 v2, p1

    .line 121
    .line 122
    :goto_2
    new-instance v3, Lactl;

    .line 123
    .line 124
    invoke-direct {v3, v0}, Lactl;-><init>(Ljava/lang/Throwable;)V

    .line 125
    .line 126
    .line 127
    move-object v0, v3

    .line 128
    :goto_3
    invoke-static {v0}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    if-eqz v3, :cond_3

    .line 133
    .line 134
    sget-object v4, Ltei;->b:Lxhg;

    .line 135
    .line 136
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object v4

    .line 140
    check-cast v4, Lxhd;

    .line 141
    .line 142
    invoke-interface {v4, v3}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    const/16 v4, 0xb6

    .line 147
    .line 148
    const-string v6, "EligibilityLoggerImpl.kt"

    .line 149
    .line 150
    const-string v7, "com/google/android/libraries/inputmethod/voice/smartdictation/service/logging/EligibilityLoggerImpl"

    .line 151
    .line 152
    const-string v8, "getAndUpdatePreviousEligibilityCheckCaught$<anonymous>"

    .line 153
    .line 154
    invoke-interface {v3, v7, v8, v4, v6}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 155
    .line 156
    .line 157
    move-result-object v3

    .line 158
    check-cast v3, Lxhd;

    .line 159
    .line 160
    const-string v4, "Failed to log and use previous eligibility checks. [SD]"

    .line 161
    .line 162
    invoke-interface {v3, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    :cond_3
    instance-of v3, v0, Lactl;

    .line 166
    .line 167
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 168
    .line 169
    .line 170
    move-result-object v4

    .line 171
    if-ne v5, v3, :cond_4

    .line 172
    .line 173
    move-object v0, v4

    .line 174
    :cond_4
    check-cast v0, Lj$/util/Optional;

    .line 175
    .line 176
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 177
    .line 178
    .line 179
    move-result v3

    .line 180
    const/4 v4, 0x0

    .line 181
    if-eqz v3, :cond_18

    .line 182
    .line 183
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    const-string v3, "getOrElse(...)"

    .line 188
    .line 189
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    check-cast v0, Lsqk;

    .line 193
    .line 194
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 195
    .line 196
    .line 197
    move-result-object v3

    .line 198
    const-string v6, "instant(...)"

    .line 199
    .line 200
    invoke-static {v3, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    iget-object v6, v0, Lsqk;->c:Laaxu;

    .line 204
    .line 205
    const-string v7, "getMetadataList(...)"

    .line 206
    .line 207
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    instance-of v8, v6, Ljava/util/Collection;

    .line 211
    .line 212
    const/4 v9, 0x0

    .line 213
    if-eqz v8, :cond_5

    .line 214
    .line 215
    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    .line 216
    .line 217
    .line 218
    move-result v8

    .line 219
    if-nez v8, :cond_8

    .line 220
    .line 221
    :cond_5
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 222
    .line 223
    .line 224
    move-result-object v6

    .line 225
    :goto_4
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 226
    .line 227
    .line 228
    move-result v8

    .line 229
    if-eqz v8, :cond_8

    .line 230
    .line 231
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v8

    .line 235
    check-cast v8, Lsqj;

    .line 236
    .line 237
    iget-object v10, v8, Lsqj;->e:Ljava/lang/String;

    .line 238
    .line 239
    invoke-static {v10}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    .line 240
    .line 241
    .line 242
    move-result-object v10

    .line 243
    invoke-interface {v2, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v10

    .line 247
    iget v8, v8, Lsqj;->f:I

    .line 248
    .line 249
    invoke-static {v8}, Lkxh;->b(I)Lkxh;

    .line 250
    .line 251
    .line 252
    move-result-object v8

    .line 253
    if-nez v8, :cond_6

    .line 254
    .line 255
    sget-object v8, Lkxh;->T:Lkxh;

    .line 256
    .line 257
    :cond_6
    if-eq v10, v8, :cond_7

    .line 258
    .line 259
    move v9, v5

    .line 260
    goto :goto_5

    .line 261
    :cond_7
    goto :goto_4

    .line 262
    :cond_8
    :goto_5
    iget-object v6, v0, Lsqk;->d:Laazg;

    .line 263
    .line 264
    if-nez v6, :cond_9

    .line 265
    .line 266
    sget-object v6, Laazg;->a:Laazg;

    .line 267
    .line 268
    :cond_9
    const-string v8, "getCheckTimestamp(...)"

    .line 269
    .line 270
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 271
    .line 272
    .line 273
    const-string v8, "<this>"

    .line 274
    .line 275
    if-nez v6, :cond_a

    .line 276
    .line 277
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 278
    .line 279
    .line 280
    :cond_a
    invoke-static {v6}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 281
    .line 282
    .line 283
    move-result-object v6

    .line 284
    const-string v10, "toJavaInstant(...)"

    .line 285
    .line 286
    invoke-static {v6, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    invoke-static {v6, v3}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 290
    .line 291
    .line 292
    move-result-object v6

    .line 293
    sget-object v11, Ltei;->c:Lj$/time/Duration;

    .line 294
    .line 295
    invoke-virtual {v6, v11}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 296
    .line 297
    .line 298
    move-result v6

    .line 299
    if-nez v9, :cond_b

    .line 300
    .line 301
    if-lez v6, :cond_19

    .line 302
    .line 303
    :cond_b
    sget-object v4, Ladoi;->a:Ladoi;

    .line 304
    .line 305
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 306
    .line 307
    .line 308
    move-result-object v4

    .line 309
    const-string v6, "builder"

    .line 310
    .line 311
    if-nez v4, :cond_c

    .line 312
    .line 313
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    :cond_c
    new-instance v9, Laazx;

    .line 317
    .line 318
    iget-object v11, v4, Laawz;->b:Laaxe;

    .line 319
    .line 320
    check-cast v11, Ladoi;

    .line 321
    .line 322
    iget-object v11, v11, Ladoi;->b:Laaxu;

    .line 323
    .line 324
    invoke-static {v11}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 325
    .line 326
    .line 327
    move-result-object v11

    .line 328
    invoke-static {v11, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    invoke-direct {v9, v11}, Laazx;-><init>(Ljava/util/List;)V

    .line 332
    .line 333
    .line 334
    iget-object v0, v0, Lsqk;->c:Laaxu;

    .line 335
    .line 336
    invoke-static {v0, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 337
    .line 338
    .line 339
    new-instance v7, Ljava/util/ArrayList;

    .line 340
    .line 341
    const/16 v9, 0xa

    .line 342
    .line 343
    invoke-static {v0, v9}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 344
    .line 345
    .line 346
    move-result v9

    .line 347
    invoke-direct {v7, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 348
    .line 349
    .line 350
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    :goto_6
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 355
    .line 356
    .line 357
    move-result v9

    .line 358
    const-string v11, "build(...)"

    .line 359
    .line 360
    if-eqz v9, :cond_16

    .line 361
    .line 362
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 363
    .line 364
    .line 365
    move-result-object v9

    .line 366
    check-cast v9, Lsqj;

    .line 367
    .line 368
    sget-object v12, Ladoh;->a:Ladoh;

    .line 369
    .line 370
    invoke-virtual {v12}, Laaxe;->n()Laawz;

    .line 371
    .line 372
    .line 373
    move-result-object v12

    .line 374
    if-nez v12, :cond_d

    .line 375
    .line 376
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 377
    .line 378
    .line 379
    :cond_d
    iget-object v13, v9, Lsqj;->e:Ljava/lang/String;

    .line 380
    .line 381
    const-string v14, "getLocale(...)"

    .line 382
    .line 383
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    const-string v14, "value"

    .line 387
    .line 388
    if-nez v13, :cond_e

    .line 389
    .line 390
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    :cond_e
    invoke-virtual {v12}, Laawz;->O()V

    .line 394
    .line 395
    .line 396
    iget-object v15, v12, Laawz;->b:Laaxe;

    .line 397
    .line 398
    check-cast v15, Ladoh;

    .line 399
    .line 400
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move/from16 p2, v5

    .line 404
    .line 405
    iget v5, v15, Ladoh;->b:I

    .line 406
    .line 407
    or-int/lit8 v5, v5, 0x4

    .line 408
    .line 409
    iput v5, v15, Ladoh;->b:I

    .line 410
    .line 411
    iput-object v13, v15, Ladoh;->e:Ljava/lang/String;

    .line 412
    .line 413
    iget v5, v9, Lsqj;->f:I

    .line 414
    .line 415
    invoke-static {v5}, Lkxh;->b(I)Lkxh;

    .line 416
    .line 417
    .line 418
    move-result-object v5

    .line 419
    if-nez v5, :cond_f

    .line 420
    .line 421
    sget-object v5, Lkxh;->T:Lkxh;

    .line 422
    .line 423
    :cond_f
    invoke-virtual {v12}, Laawz;->O()V

    .line 424
    .line 425
    .line 426
    iget-object v13, v12, Laawz;->b:Laaxe;

    .line 427
    .line 428
    check-cast v13, Ladoh;

    .line 429
    .line 430
    invoke-virtual {v5}, Lkxh;->a()I

    .line 431
    .line 432
    .line 433
    move-result v5

    .line 434
    iput v5, v13, Ladoh;->f:I

    .line 435
    .line 436
    iget v5, v13, Ladoh;->b:I

    .line 437
    .line 438
    or-int/lit8 v5, v5, 0x8

    .line 439
    .line 440
    iput v5, v13, Ladoh;->b:I

    .line 441
    .line 442
    iget-object v5, v9, Lsqj;->c:Laazg;

    .line 443
    .line 444
    if-nez v5, :cond_10

    .line 445
    .line 446
    sget-object v5, Laazg;->a:Laazg;

    .line 447
    .line 448
    :cond_10
    const-string v13, "getStatusChangeTimestamp(...)"

    .line 449
    .line 450
    invoke-static {v5, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    if-nez v5, :cond_11

    .line 454
    .line 455
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 456
    .line 457
    .line 458
    :cond_11
    invoke-static {v5}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 459
    .line 460
    .line 461
    move-result-object v5

    .line 462
    invoke-static {v5, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 463
    .line 464
    .line 465
    invoke-static {v5, v3}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 466
    .line 467
    .line 468
    move-result-object v5

    .line 469
    const-string v13, "between(...)"

    .line 470
    .line 471
    invoke-static {v5, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 472
    .line 473
    .line 474
    invoke-static {v5}, Laats;->b(Lj$/time/Duration;)Laawq;

    .line 475
    .line 476
    .line 477
    move-result-object v5

    .line 478
    if-nez v5, :cond_12

    .line 479
    .line 480
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V

    .line 481
    .line 482
    .line 483
    :cond_12
    invoke-virtual {v12}, Laawz;->O()V

    .line 484
    .line 485
    .line 486
    iget-object v15, v12, Laawz;->b:Laaxe;

    .line 487
    .line 488
    check-cast v15, Ladoh;

    .line 489
    .line 490
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 491
    .line 492
    .line 493
    iput-object v5, v15, Ladoh;->c:Laawq;

    .line 494
    .line 495
    iget v5, v15, Ladoh;->b:I

    .line 496
    .line 497
    or-int/lit8 v5, v5, 0x1

    .line 498
    .line 499
    iput v5, v15, Ladoh;->b:I

    .line 500
    .line 501
    iget-object v5, v9, Lsqj;->d:Laazg;

    .line 502
    .line 503
    if-nez v5, :cond_13

    .line 504
    .line 505
    sget-object v5, Laazg;->a:Laazg;

    .line 506
    .line 507
    :cond_13
    const-string v9, "getStatusFlipTimestamp(...)"

    .line 508
    .line 509
    invoke-static {v5, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 510
    .line 511
    .line 512
    if-nez v5, :cond_14

    .line 513
    .line 514
    invoke-static {v8}, Lacyo;->i(Ljava/lang/String;)V

    .line 515
    .line 516
    .line 517
    :cond_14
    invoke-static {v5}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 518
    .line 519
    .line 520
    move-result-object v5

    .line 521
    invoke-static {v5, v10}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 522
    .line 523
    .line 524
    invoke-static {v5, v3}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 525
    .line 526
    .line 527
    move-result-object v5

    .line 528
    invoke-static {v5, v13}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 529
    .line 530
    .line 531
    invoke-static {v5}, Laats;->b(Lj$/time/Duration;)Laawq;

    .line 532
    .line 533
    .line 534
    move-result-object v5

    .line 535
    if-nez v5, :cond_15

    .line 536
    .line 537
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V

    .line 538
    .line 539
    .line 540
    :cond_15
    invoke-virtual {v12}, Laawz;->O()V

    .line 541
    .line 542
    .line 543
    iget-object v9, v12, Laawz;->b:Laaxe;

    .line 544
    .line 545
    check-cast v9, Ladoh;

    .line 546
    .line 547
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 548
    .line 549
    .line 550
    iput-object v5, v9, Ladoh;->d:Laawq;

    .line 551
    .line 552
    iget v5, v9, Ladoh;->b:I

    .line 553
    .line 554
    or-int/lit8 v5, v5, 0x2

    .line 555
    .line 556
    iput v5, v9, Ladoh;->b:I

    .line 557
    .line 558
    invoke-virtual {v12}, Laawz;->J()Laaxe;

    .line 559
    .line 560
    .line 561
    move-result-object v5

    .line 562
    invoke-static {v5, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 563
    .line 564
    .line 565
    check-cast v5, Ladoh;

    .line 566
    .line 567
    invoke-interface {v7, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 568
    .line 569
    .line 570
    move/from16 v5, p2

    .line 571
    .line 572
    goto/16 :goto_6

    .line 573
    .line 574
    :cond_16
    move/from16 p2, v5

    .line 575
    .line 576
    invoke-virtual {v4}, Laawz;->O()V

    .line 577
    .line 578
    .line 579
    iget-object v0, v4, Laawz;->b:Laaxe;

    .line 580
    .line 581
    check-cast v0, Ladoi;

    .line 582
    .line 583
    iget-object v3, v0, Ladoi;->b:Laaxu;

    .line 584
    .line 585
    invoke-interface {v3}, Laaxu;->c()Z

    .line 586
    .line 587
    .line 588
    move-result v5

    .line 589
    if-nez v5, :cond_17

    .line 590
    .line 591
    invoke-interface {v3}, Laaxu;->size()I

    .line 592
    .line 593
    .line 594
    move-result v5

    .line 595
    shl-int/lit8 v5, v5, 0x1

    .line 596
    .line 597
    invoke-interface {v3, v5}, Laaxu;->e(I)Laaxu;

    .line 598
    .line 599
    .line 600
    move-result-object v3

    .line 601
    iput-object v3, v0, Ladoi;->b:Laaxu;

    .line 602
    .line 603
    :cond_17
    iget-object v0, v0, Ladoi;->b:Laaxu;

    .line 604
    .line 605
    invoke-static {v7, v0}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 606
    .line 607
    .line 608
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 609
    .line 610
    .line 611
    move-result-object v0

    .line 612
    invoke-static {v0, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 613
    .line 614
    .line 615
    move-object v3, v0

    .line 616
    check-cast v3, Ladoi;

    .line 617
    .line 618
    iget-object v0, v1, Ltei;->e:Lsqo;

    .line 619
    .line 620
    invoke-virtual {v0, v2}, Lsqo;->b(Ljava/util/Map;)V

    .line 621
    .line 622
    .line 623
    goto :goto_7

    .line 624
    :cond_18
    iget-object v0, v1, Ltei;->e:Lsqo;

    .line 625
    .line 626
    invoke-virtual {v0, v2}, Lsqo;->b(Ljava/util/Map;)V

    .line 627
    .line 628
    .line 629
    :cond_19
    move-object v3, v4

    .line 630
    :cond_1a
    :goto_7
    return-object v3
.end method
