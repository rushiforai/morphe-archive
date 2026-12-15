.class public final synthetic Lfnw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(ILepa;I)V
    .locals 0

    .line 1
    iput p3, p0, Lfnw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Lfnw;->a:I

    .line 7
    .line 8
    iput-object p2, p0, Lfnw;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 11
    iput p3, p0, Lfnw;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfnw;->b:Ljava/lang/Object;

    iput p2, p0, Lfnw;->a:I

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 7

    .line 1
    iget v0, p0, Lfnw;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_c

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    if-eq v0, v2, :cond_a

    .line 9
    .line 10
    if-eq v0, v1, :cond_8

    .line 11
    .line 12
    check-cast p1, Lnue;

    .line 13
    .line 14
    iget-object v0, p1, Lnue;->b:Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;

    .line 15
    .line 16
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/contentsuggestion/contentfetcher/sqlite/EmojiKitchenDatabase;->A()Lnus;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-object p1, p1, Lnue;->g:Lntk;

    .line 21
    .line 22
    iget p1, p1, Lntk;->c:I

    .line 23
    .line 24
    if-gtz p1, :cond_0

    .line 25
    .line 26
    sget-object p1, Lxed;->a:Lwyx;

    .line 27
    .line 28
    invoke-static {p1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    goto/16 :goto_5

    .line 33
    .line 34
    :cond_0
    iget v1, p0, Lfnw;->a:I

    .line 35
    .line 36
    invoke-static {v1, p1}, Ljava/lang/Math;->min(II)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-lt v1, p1, :cond_1

    .line 41
    .line 42
    new-instance v1, Ljava/util/ArrayList;

    .line 43
    .line 44
    invoke-direct {v1, p1}, Ljava/util/ArrayList;-><init>(I)V

    .line 45
    .line 46
    .line 47
    :goto_0
    if-gt v2, p1, :cond_7

    .line 48
    .line 49
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    add-int/lit8 v2, v2, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    shr-int/lit8 v3, p1, 0x1

    .line 60
    .line 61
    if-le v1, v3, :cond_5

    .line 62
    .line 63
    sub-int v3, p1, v1

    .line 64
    .line 65
    new-instance v4, Ljava/util/HashSet;

    .line 66
    .line 67
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 68
    .line 69
    .line 70
    invoke-static {}, Lj$/util/concurrent/ThreadLocalRandom;->current()Lj$/util/concurrent/ThreadLocalRandom;

    .line 71
    .line 72
    .line 73
    move-result-object v5

    .line 74
    :goto_1
    invoke-interface {v4}, Ljava/util/Set;->size()I

    .line 75
    .line 76
    .line 77
    move-result v6

    .line 78
    if-ge v6, v3, :cond_2

    .line 79
    .line 80
    invoke-virtual {v5, p1}, Lj$/util/concurrent/ThreadLocalRandom;->nextInt(I)I

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    add-int/2addr v6, v2

    .line 85
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    invoke-interface {v4, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_2
    new-instance v3, Ljava/util/ArrayList;

    .line 94
    .line 95
    invoke-direct {v3, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 96
    .line 97
    .line 98
    :goto_2
    if-gt v2, p1, :cond_4

    .line 99
    .line 100
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    invoke-interface {v4, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v5

    .line 108
    if-nez v5, :cond_3

    .line 109
    .line 110
    invoke-interface {v3, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    :cond_3
    add-int/lit8 v2, v2, 0x1

    .line 114
    .line 115
    goto :goto_2

    .line 116
    :cond_4
    move-object v1, v3

    .line 117
    goto :goto_4

    .line 118
    :cond_5
    new-instance v3, Ljava/util/HashSet;

    .line 119
    .line 120
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 121
    .line 122
    .line 123
    invoke-static {}, Lj$/util/concurrent/ThreadLocalRandom;->current()Lj$/util/concurrent/ThreadLocalRandom;

    .line 124
    .line 125
    .line 126
    move-result-object v4

    .line 127
    :goto_3
    invoke-interface {v3}, Ljava/util/Set;->size()I

    .line 128
    .line 129
    .line 130
    move-result v5

    .line 131
    if-ge v5, v1, :cond_6

    .line 132
    .line 133
    invoke-virtual {v4, p1}, Lj$/util/concurrent/ThreadLocalRandom;->nextInt(I)I

    .line 134
    .line 135
    .line 136
    move-result v5

    .line 137
    add-int/2addr v5, v2

    .line 138
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 139
    .line 140
    .line 141
    move-result-object v5

    .line 142
    invoke-interface {v3, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    goto :goto_3

    .line 146
    :cond_6
    new-instance v1, Ljava/util/ArrayList;

    .line 147
    .line 148
    invoke-direct {v1, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 149
    .line 150
    .line 151
    :cond_7
    :goto_4
    new-instance p1, Ljava/lang/StringBuilder;

    .line 152
    .line 153
    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    .line 154
    .line 155
    .line 156
    const-string v2, "SELECT * FROM emoji_kitchen_images WHERE rowid IN ("

    .line 157
    .line 158
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 159
    .line 160
    .line 161
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 162
    .line 163
    .line 164
    move-result v2

    .line 165
    invoke-static {p1, v2}, Lbow;->g(Ljava/lang/StringBuilder;I)V

    .line 166
    .line 167
    .line 168
    const/16 v2, 0x29

    .line 169
    .line 170
    invoke-virtual {p1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 171
    .line 172
    .line 173
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    check-cast v0, Lnuv;

    .line 178
    .line 179
    iget-object v0, v0, Lnuv;->a:Lcig;

    .line 180
    .line 181
    new-instance v2, Ldnh;

    .line 182
    .line 183
    const/16 v3, 0x12

    .line 184
    .line 185
    invoke-direct {v2, p1, v1, v3}, Ldnh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 186
    .line 187
    .line 188
    invoke-static {v0, v2}, Lcii;->n(Lcig;Lacxs;)Lycb;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 193
    .line 194
    .line 195
    move-result-object p1

    .line 196
    new-instance v0, Lnta;

    .line 197
    .line 198
    const/4 v1, 0x3

    .line 199
    invoke-direct {v0, v1}, Lnta;-><init>(I)V

    .line 200
    .line 201
    .line 202
    sget-object v1, Lyav;->a:Lyav;

    .line 203
    .line 204
    invoke-virtual {p1, v0, v1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    :goto_5
    iget-object p0, p0, Lfnw;->b:Ljava/lang/Object;

    .line 209
    .line 210
    invoke-static {p1}, Lorm;->i(Lycb;)Lorm;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    new-instance v0, Lnta;

    .line 215
    .line 216
    const/4 v1, 0x4

    .line 217
    invoke-direct {v0, v1}, Lnta;-><init>(I)V

    .line 218
    .line 219
    .line 220
    check-cast p0, Lnva;

    .line 221
    .line 222
    iget-object p0, p0, Lnva;->c:Lyce;

    .line 223
    .line 224
    invoke-virtual {p1, v0, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    return-object p0

    .line 229
    :cond_8
    check-cast p1, Lwyx;

    .line 230
    .line 231
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 232
    .line 233
    .line 234
    move-result-object p1

    .line 235
    new-instance v0, Ljhb;

    .line 236
    .line 237
    const/16 v1, 0xb

    .line 238
    .line 239
    invoke-direct {v0, v1}, Ljhb;-><init>(I)V

    .line 240
    .line 241
    .line 242
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    new-instance v0, Ljhb;

    .line 247
    .line 248
    const/16 v1, 0xd

    .line 249
    .line 250
    invoke-direct {v0, v1}, Ljhb;-><init>(I)V

    .line 251
    .line 252
    .line 253
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 254
    .line 255
    .line 256
    move-result-object p1

    .line 257
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 258
    .line 259
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object p1

    .line 263
    check-cast p1, Lwyx;

    .line 264
    .line 265
    invoke-virtual {p1}, Lwyx;->size()I

    .line 266
    .line 267
    .line 268
    move-result v0

    .line 269
    iget v1, p0, Lfnw;->a:I

    .line 270
    .line 271
    if-lt v0, v1, :cond_9

    .line 272
    .line 273
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    goto :goto_6

    .line 278
    :cond_9
    iget-object p0, p0, Lfnw;->b:Ljava/lang/Object;

    .line 279
    .line 280
    invoke-virtual {p1}, Lwyx;->size()I

    .line 281
    .line 282
    .line 283
    move-result v0

    .line 284
    sub-int/2addr v1, v0

    .line 285
    invoke-static {v3, v1}, Ljava/lang/Math;->max(II)I

    .line 286
    .line 287
    .line 288
    move-result v0

    .line 289
    check-cast p0, Ljhl;

    .line 290
    .line 291
    invoke-virtual {p0, v0}, Ljhl;->d(I)Lorm;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    new-instance v1, Ljfh;

    .line 296
    .line 297
    const/4 v2, 0x5

    .line 298
    invoke-direct {v1, p1, v2}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 299
    .line 300
    .line 301
    iget-object p0, p0, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 302
    .line 303
    invoke-virtual {v0, v1, p0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    goto :goto_6

    .line 308
    :cond_a
    check-cast p1, Lepi;

    .line 309
    .line 310
    iget v0, p0, Lfnw;->a:I

    .line 311
    .line 312
    if-nez p1, :cond_b

    .line 313
    .line 314
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 315
    .line 316
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 317
    .line 318
    .line 319
    move-result-object p1

    .line 320
    new-array v0, v2, [Ljava/lang/Object;

    .line 321
    .line 322
    aput-object p1, v0, v3

    .line 323
    .line 324
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 325
    .line 326
    const-string v1, "Failed to get local feature %d"

    .line 327
    .line 328
    invoke-static {p1, v1, v0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 329
    .line 330
    .line 331
    move-result-object p1

    .line 332
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 333
    .line 334
    .line 335
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 336
    .line 337
    .line 338
    move-result-object p0

    .line 339
    goto :goto_6

    .line 340
    :cond_b
    iget-object p0, p0, Lfnw;->b:Ljava/lang/Object;

    .line 341
    .line 342
    invoke-interface {p0, p1}, Lepa;->c(Lepi;)Lycb;

    .line 343
    .line 344
    .line 345
    move-result-object v1

    .line 346
    new-instance v3, Lgae;

    .line 347
    .line 348
    invoke-direct {v3, v0, p0, p1, v2}, Lgae;-><init>(ILjava/lang/Object;Ljava/lang/Object;I)V

    .line 349
    .line 350
    .line 351
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 356
    .line 357
    invoke-static {v1, v3, p0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    goto :goto_6

    .line 362
    :cond_c
    iget v0, p0, Lfnw;->a:I

    .line 363
    .line 364
    check-cast p1, Ljava/lang/Throwable;

    .line 365
    .line 366
    if-ge v0, v1, :cond_d

    .line 367
    .line 368
    iget-object p0, p0, Lfnw;->b:Ljava/lang/Object;

    .line 369
    .line 370
    sget-object p1, Lfnz;->a:Locc;

    .line 371
    .line 372
    check-cast p0, Lfnz;

    .line 373
    .line 374
    iget-object v1, p0, Lfnz;->e:Lfnt;

    .line 375
    .line 376
    invoke-interface {v1}, Lfnt;->f()Ljava/lang/String;

    .line 377
    .line 378
    .line 379
    move-result-object v1

    .line 380
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 381
    .line 382
    .line 383
    move-result-object v3

    .line 384
    const-string v4, "%s findAiCoreFeature failed, retryCount=%d"

    .line 385
    .line 386
    invoke-virtual {p1, v4, v1, v3}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 387
    .line 388
    .line 389
    add-int/2addr v0, v2

    .line 390
    invoke-virtual {p0, v0}, Lfnz;->e(I)Lycb;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    goto :goto_6

    .line 395
    :cond_d
    invoke-static {p1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    :goto_6
    return-object p0
.end method
