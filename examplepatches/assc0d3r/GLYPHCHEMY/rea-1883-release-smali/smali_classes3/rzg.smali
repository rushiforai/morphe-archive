.class public final Lrzg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Ljava/util/List;

.field private c:I

.field private d:Z

.field private e:J

.field private f:J

.field private final g:Lscn;

.field private final h:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationMaterializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrzg;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lscn;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lrzg;->b:Ljava/util/List;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput v0, p0, Lrzg;->c:I

    .line 13
    .line 14
    iput-boolean v0, p0, Lrzg;->d:Z

    .line 15
    .line 16
    const-wide/16 v0, 0x0

    .line 17
    .line 18
    iput-wide v0, p0, Lrzg;->e:J

    .line 19
    .line 20
    const-wide/16 v0, 0xc8

    .line 21
    .line 22
    iput-wide v0, p0, Lrzg;->f:J

    .line 23
    .line 24
    iput-object p1, p0, Lrzg;->g:Lscn;

    .line 25
    .line 26
    new-instance v0, Lacjv;

    .line 27
    .line 28
    invoke-direct {v0, p1}, Lacjv;-><init>(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lrzg;->h:Lacjv;

    .line 32
    .line 33
    return-void
.end method

.method private static f(JJ)J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p0, v0

    .line 4
    .line 5
    if-gtz v0, :cond_0

    .line 6
    .line 7
    move-wide p0, p2

    .line 8
    :cond_0
    return-wide p0
.end method

.method private final g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V
    .locals 10

    .line 1
    :try_start_0
    iget-object v0, p0, Lrzg;->h:Lacjv;

    .line 2
    .line 3
    iget-wide v4, p0, Lrzg;->f:J

    .line 4
    .line 5
    iget-wide v6, p0, Lrzg;->e:J

    .line 6
    .line 7
    iget-object p0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    sget-object v0, Lsac;->k:Lsac;

    .line 10
    .line 11
    new-instance v1, Lrym;

    .line 12
    .line 13
    sget-object v8, Lryt;->a:Lryt;

    .line 14
    .line 15
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 16
    .line 17
    .line 18
    move-result-object v9

    .line 19
    move-object v2, p2

    .line 20
    move-object v3, p3

    .line 21
    invoke-direct/range {v1 .. v9}, Lrym;-><init>(Ljava/lang/String;Ljava/lang/String;JJLryt;Lj$/util/Optional;)V

    .line 22
    .line 23
    .line 24
    new-instance p2, Lryn;

    .line 25
    .line 26
    check-cast p0, Lscn;

    .line 27
    .line 28
    invoke-direct {p2, v0, p0, v1}, Lryn;-><init>(Lrdg;Lscn;Lrym;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    .line 30
    .line 31
    :try_start_1
    invoke-interface {p2}, Lryu;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_3

    .line 36
    .line 37
    invoke-virtual {p2}, Lryn;->a()Lryq;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    iget-object p0, p0, Lryq;->b:Lwyx;

    .line 42
    .line 43
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    new-instance p3, Lpwx;

    .line 48
    .line 49
    const/16 v0, 0xa

    .line 50
    .line 51
    invoke-direct {p3, v0}, Lpwx;-><init>(I)V

    .line 52
    .line 53
    .line 54
    invoke-interface {p0, p3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    sget-object p3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 59
    .line 60
    invoke-interface {p0, p3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lwyx;

    .line 65
    .line 66
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 67
    .line 68
    .line 69
    move-result p3

    .line 70
    if-nez p3, :cond_3

    .line 71
    .line 72
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 73
    .line 74
    .line 75
    move-result-object p3

    .line 76
    new-instance v0, Lryb;

    .line 77
    .line 78
    const/4 v1, 0x3

    .line 79
    invoke-direct {v0, v1}, Lryb;-><init>(I)V

    .line 80
    .line 81
    .line 82
    invoke-interface {p3, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 83
    .line 84
    .line 85
    move-result-object p3

    .line 86
    const-string v0, "\n"

    .line 87
    .line 88
    invoke-static {v0}, Lj$/util/stream/Collectors;->joining(Ljava/lang/CharSequence;)Lj$/util/stream/Collector;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-interface {p3, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p3

    .line 96
    check-cast p3, Ljava/lang/String;

    .line 97
    .line 98
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 99
    .line 100
    const/4 v1, 0x0

    .line 101
    invoke-virtual {p0, v1}, Lwyx;->E(I)Lxfp;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 106
    .line 107
    .line 108
    move-result v1

    .line 109
    const/4 v2, 0x1

    .line 110
    if-eqz v1, :cond_1

    .line 111
    .line 112
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    check-cast v1, Lryr;

    .line 117
    .line 118
    iget-object v1, v1, Lryr;->b:Lj$/time/Instant;

    .line 119
    .line 120
    invoke-virtual {v1, v0}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    if-ne v2, v4, :cond_0

    .line 125
    .line 126
    move-object v0, v1

    .line 127
    :cond_0
    goto :goto_0

    .line 128
    :cond_1
    sget-object p0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 129
    .line 130
    invoke-virtual {v0, p0}, Lj$/time/Instant;->equals(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    move-result p0

    .line 134
    if-eqz p0, :cond_2

    .line 135
    .line 136
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    invoke-static {p0}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    goto :goto_1

    .line 145
    :cond_2
    invoke-static {v0}, Lsdb;->a(Lj$/time/Instant;)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    :goto_1
    sget-object v0, Laeiu;->a:Laeiu;

    .line 150
    .line 151
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 152
    .line 153
    .line 154
    move-result-object v0

    .line 155
    invoke-static {v0, p0}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    const-string p0, "conversation_id"

    .line 159
    .line 160
    sget-object v1, Laeir;->a:Laeir;

    .line 161
    .line 162
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 163
    .line 164
    .line 165
    move-result-object v4

    .line 166
    sget-object v5, Laeio;->a:Laeio;

    .line 167
    .line 168
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    invoke-static {p1}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 173
    .line 174
    .line 175
    move-result-object v7

    .line 176
    invoke-virtual {v6, v7}, Laawz;->dd(Laawg;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v4}, Laawz;->O()V

    .line 180
    .line 181
    .line 182
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 183
    .line 184
    check-cast v7, Laeir;

    .line 185
    .line 186
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 187
    .line 188
    .line 189
    move-result-object v6

    .line 190
    check-cast v6, Laeio;

    .line 191
    .line 192
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    iput-object v6, v7, Laeir;->c:Ljava/lang/Object;

    .line 196
    .line 197
    iput v2, v7, Laeir;->b:I

    .line 198
    .line 199
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 200
    .line 201
    .line 202
    move-result-object v4

    .line 203
    check-cast v4, Laeir;

    .line 204
    .line 205
    invoke-virtual {v0, p0, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 206
    .line 207
    .line 208
    const-string p0, "package_name"

    .line 209
    .line 210
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 211
    .line 212
    .line 213
    move-result-object v4

    .line 214
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 215
    .line 216
    .line 217
    move-result-object v6

    .line 218
    invoke-static {v3}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 219
    .line 220
    .line 221
    move-result-object v3

    .line 222
    invoke-virtual {v6, v3}, Laawz;->dd(Laawg;)V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v4}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object v3, v4, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast v3, Laeir;

    .line 231
    .line 232
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 233
    .line 234
    .line 235
    move-result-object v6

    .line 236
    check-cast v6, Laeio;

    .line 237
    .line 238
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    iput-object v6, v3, Laeir;->c:Ljava/lang/Object;

    .line 242
    .line 243
    iput v2, v3, Laeir;->b:I

    .line 244
    .line 245
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 246
    .line 247
    .line 248
    move-result-object v3

    .line 249
    check-cast v3, Laeir;

    .line 250
    .line 251
    invoke-virtual {v0, p0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 252
    .line 253
    .line 254
    const-string p0, "conversation_text"

    .line 255
    .line 256
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 261
    .line 262
    .line 263
    move-result-object v3

    .line 264
    invoke-static {p3}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 265
    .line 266
    .line 267
    move-result-object p3

    .line 268
    invoke-virtual {v3, p3}, Laawz;->dd(Laawg;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v1}, Laawz;->O()V

    .line 272
    .line 273
    .line 274
    iget-object p3, v1, Laawz;->b:Laaxe;

    .line 275
    .line 276
    check-cast p3, Laeir;

    .line 277
    .line 278
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 279
    .line 280
    .line 281
    move-result-object v3

    .line 282
    check-cast v3, Laeio;

    .line 283
    .line 284
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 285
    .line 286
    .line 287
    iput-object v3, p3, Laeir;->c:Ljava/lang/Object;

    .line 288
    .line 289
    iput v2, p3, Laeir;->b:I

    .line 290
    .line 291
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 292
    .line 293
    .line 294
    move-result-object p3

    .line 295
    check-cast p3, Laeir;

    .line 296
    .line 297
    invoke-virtual {v0, p0, p3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 298
    .line 299
    .line 300
    sget-object p0, Laeip;->a:Laeip;

    .line 301
    .line 302
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    invoke-virtual {p0}, Laawz;->O()V

    .line 307
    .line 308
    .line 309
    iget-object p3, p0, Laawz;->b:Laaxe;

    .line 310
    .line 311
    check-cast p3, Laeip;

    .line 312
    .line 313
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    check-cast v0, Laeiu;

    .line 318
    .line 319
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    iput-object v0, p3, Laeip;->c:Laeiu;

    .line 323
    .line 324
    iget v0, p3, Laeip;->b:I

    .line 325
    .line 326
    or-int/2addr v0, v2

    .line 327
    iput v0, p3, Laeip;->b:I

    .line 328
    .line 329
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    check-cast p0, Laeip;

    .line 334
    .line 335
    new-instance p3, Lryf;

    .line 336
    .line 337
    invoke-virtual {p0}, Laavp;->j()[B

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    const/4 v0, 0x0

    .line 342
    invoke-direct {p3, v0, p0}, Lryf;-><init>([B[B)V

    .line 343
    .line 344
    .line 345
    invoke-interface {p4, p3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 346
    .line 347
    .line 348
    :cond_3
    :try_start_2
    invoke-interface {p2}, Lryu;->close()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_0

    .line 349
    .line 350
    .line 351
    goto :goto_3

    .line 352
    :catchall_0
    move-exception v0

    .line 353
    move-object p0, v0

    .line 354
    :try_start_3
    invoke-interface {p2}, Lryu;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 355
    .line 356
    .line 357
    goto :goto_2

    .line 358
    :catchall_1
    move-exception v0

    .line 359
    move-object p2, v0

    .line 360
    :try_start_4
    invoke-virtual {p0, p2}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 361
    .line 362
    .line 363
    :goto_2
    throw p0
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_0

    .line 364
    :catch_0
    move-exception v0

    .line 365
    move-object p0, v0

    .line 366
    move-object v7, p0

    .line 367
    sget-object p0, Lrzg;->a:Lxhg;

    .line 368
    .line 369
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 370
    .line 371
    .line 372
    move-result-object v0

    .line 373
    const/16 v5, 0x103

    .line 374
    .line 375
    const-string v6, "ConversationMaterializer.java"

    .line 376
    .line 377
    const-string v1, "[ConversationLc] Failed to process conversation: %s"

    .line 378
    .line 379
    const-string v3, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationMaterializer"

    .line 380
    .line 381
    const-string v4, "materializeConversation"

    .line 382
    .line 383
    move-object v2, p1

    .line 384
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 385
    .line 386
    .line 387
    :goto_3
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-boolean v1, p0, Lrzg;->d:Z

    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    const-string v1, "global"

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    const-string v3, ""

    .line 14
    .line 15
    invoke-direct {p0, v1, v2, v3, v0}, Lrzg;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 16
    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    iput-boolean v1, p0, Lrzg;->d:Z

    .line 20
    .line 21
    :cond_0
    :goto_0
    iget v1, p0, Lrzg;->c:I

    .line 22
    .line 23
    iget-object v2, p0, Lrzg;->b:Ljava/util/List;

    .line 24
    .line 25
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-ge v1, v3, :cond_1

    .line 30
    .line 31
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    const/16 v3, 0xa

    .line 36
    .line 37
    if-ge v1, v3, :cond_1

    .line 38
    .line 39
    iget v1, p0, Lrzg;->c:I

    .line 40
    .line 41
    add-int/lit8 v3, v1, 0x1

    .line 42
    .line 43
    iput v3, p0, Lrzg;->c:I

    .line 44
    .line 45
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Lrzf;

    .line 50
    .line 51
    iget-object v2, v1, Lrzf;->a:Ljava/lang/String;

    .line 52
    .line 53
    iget-object v1, v1, Lrzf;->b:Ljava/lang/String;

    .line 54
    .line 55
    invoke-direct {p0, v2, v2, v1, v0}, Lrzg;->g(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;)V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    return-object p0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 9

    .line 1
    iget-object p1, p0, Lrzg;->b:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lrzg;->c:I

    .line 8
    .line 9
    iput-boolean v0, p0, Lrzg;->d:Z

    .line 10
    .line 11
    invoke-static {p2, p3}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->j([B[B)Lzno;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    iget p3, p2, Lzno;->k:I

    .line 16
    .line 17
    int-to-long v1, p3

    .line 18
    const-wide/16 v3, 0x0

    .line 19
    .line 20
    invoke-static {v1, v2, v3, v4}, Lrzg;->f(JJ)J

    .line 21
    .line 22
    .line 23
    move-result-wide v1

    .line 24
    iput-wide v1, p0, Lrzg;->e:J

    .line 25
    .line 26
    iget p2, p2, Lzno;->l:I

    .line 27
    .line 28
    int-to-long p2, p2

    .line 29
    const-wide/16 v1, 0xc8

    .line 30
    .line 31
    invoke-static {p2, p3, v1, v2}, Lrzg;->f(JJ)J

    .line 32
    .line 33
    .line 34
    move-result-wide p2

    .line 35
    iput-wide p2, p0, Lrzg;->f:J

    .line 36
    .line 37
    sget-object p2, Lrdu;->a:Ljava/util/regex/Pattern;

    .line 38
    .line 39
    new-instance p2, Lrdr;

    .line 40
    .line 41
    invoke-direct {p2}, Lrdr;-><init>()V

    .line 42
    .line 43
    .line 44
    const-string p3, "package_name"

    .line 45
    .line 46
    filled-new-array {p3}, [Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-virtual {p2, v1}, Lrdr;->b([Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-static {}, Lrdq;->r()Lrdq;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    invoke-virtual {v1}, Lrdq;->a()Lrdq;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    new-array v2, v0, [Lrdq;

    .line 62
    .line 63
    invoke-virtual {p2, v1, v2}, Lrdr;->d(Lrdq;[Lrdq;)V

    .line 64
    .line 65
    .line 66
    sget-object v1, Lrdz;->b:Lrdz;

    .line 67
    .line 68
    const-string v2, ""

    .line 69
    .line 70
    filled-new-array {v2}, [Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v2

    .line 74
    const-string v3, "conversation_id"

    .line 75
    .line 76
    invoke-static {v3, v1, v2}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    sget-object v2, Lrdz;->k:Lrdz;

    .line 81
    .line 82
    const-string v4, "com.google.android.inputmethod.latin%"

    .line 83
    .line 84
    filled-new-array {v4}, [Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    invoke-virtual {v1, p3, v2, v4}, Laalq;->l(Ljava/lang/String;Lrdz;[Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    new-instance v2, Lrea;

    .line 92
    .line 93
    invoke-direct {v2, v1}, Lrea;-><init>(Laalq;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {p2, v2}, Lrdr;->e(Lrea;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {p2}, Lrdr;->c()V

    .line 100
    .line 101
    .line 102
    const/16 v1, 0x64

    .line 103
    .line 104
    iput v1, p2, Lrdr;->b:I

    .line 105
    .line 106
    invoke-virtual {p2}, Lrdr;->a()Lrdu;

    .line 107
    .line 108
    .line 109
    move-result-object p2

    .line 110
    new-instance v1, Ljava/util/ArrayList;

    .line 111
    .line 112
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 113
    .line 114
    .line 115
    :try_start_0
    iget-object v2, p0, Lrzg;->g:Lscn;

    .line 116
    .line 117
    sget-object v4, Lsac;->k:Lsac;

    .line 118
    .line 119
    invoke-virtual {v2, v4, p2}, Lscn;->h(Lrdg;Lrdu;)Lwyx;

    .line 120
    .line 121
    .line 122
    move-result-object p2

    .line 123
    invoke-virtual {p2, v0}, Lwyx;->E(I)Lxfp;

    .line 124
    .line 125
    .line 126
    move-result-object p2

    .line 127
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 128
    .line 129
    .line 130
    move-result v0

    .line 131
    if-eqz v0, :cond_0

    .line 132
    .line 133
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    check-cast v0, Lrdv;

    .line 138
    .line 139
    new-instance v2, Lrzf;

    .line 140
    .line 141
    invoke-interface {v0, v3}, Lrdv;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    invoke-interface {v0, p3}, Lrdv;->i(Ljava/lang/String;)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    invoke-direct {v2, v4, v0}, Lrzf;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 153
    .line 154
    .line 155
    goto :goto_0

    .line 156
    :catch_0
    move-exception v0

    .line 157
    move-object p2, v0

    .line 158
    move-object v8, p2

    .line 159
    sget-object p2, Lrzg;->a:Lxhg;

    .line 160
    .line 161
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object v2

    .line 165
    const/16 v6, 0xb9

    .line 166
    .line 167
    const-string v7, "ConversationMaterializer.java"

    .line 168
    .line 169
    const-string v3, "[ConversationLc] Failed to query conversation IDs and package names."

    .line 170
    .line 171
    const-string v4, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationMaterializer"

    .line 172
    .line 173
    const-string v5, "queryRecentConversationKeys"

    .line 174
    .line 175
    invoke-static/range {v2 .. v8}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 176
    .line 177
    .line 178
    :cond_0
    invoke-interface {p1, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 179
    .line 180
    .line 181
    sget-object p1, Lrzg;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object p1

    .line 187
    check-cast p1, Lxhd;

    .line 188
    .line 189
    const/16 p2, 0x97

    .line 190
    .line 191
    const-string p3, "ConversationMaterializer.java"

    .line 192
    .line 193
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/ConversationMaterializer"

    .line 194
    .line 195
    const-string v1, "start"

    .line 196
    .line 197
    invoke-interface {p1, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p1

    .line 201
    check-cast p1, Lxhd;

    .line 202
    .line 203
    iget-object p2, p0, Lrzg;->b:Ljava/util/List;

    .line 204
    .line 205
    invoke-interface {p2}, Ljava/util/List;->size()I

    .line 206
    .line 207
    .line 208
    move-result p2

    .line 209
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 210
    .line 211
    .line 212
    move-result-object p2

    .line 213
    iget-wide v0, p0, Lrzg;->e:J

    .line 214
    .line 215
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 216
    .line 217
    .line 218
    move-result-object p3

    .line 219
    iget-wide v0, p0, Lrzg;->f:J

    .line 220
    .line 221
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    const-string v0, "[ConversationLc] Started ConversationMaterializer with %d conversations, min=%d, max=%d."

    .line 226
    .line 227
    invoke-interface {p1, v0, p2, p3, p0}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 228
    .line 229
    .line 230
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrzg;->b:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Lrzg;->d:Z

    .line 8
    .line 9
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
