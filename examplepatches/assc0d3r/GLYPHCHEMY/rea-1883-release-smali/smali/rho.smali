.class public final Lrho;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final c:Lxhg;


# instance fields
.field public final a:Lomf;

.field public volatile b:Lwqz;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/shortcuts/module/ShortcutKeyAvailableChecker"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrho;->c:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lrho;->a()V

    .line 5
    .line 6
    .line 7
    new-instance v0, Lqyw;

    .line 8
    .line 9
    const/4 v1, 0x2

    .line 10
    invoke-direct {v0, p0, v1}, Lqyw;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lrho;->a:Lomf;

    .line 14
    .line 15
    sget-object p0, Lrhg;->a:Lomh;

    .line 16
    .line 17
    invoke-interface {p0, v0}, Lomh;->i(Lomf;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lrhg;->a:Lomh;

    .line 4
    .line 5
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    check-cast v1, Ljava/lang/String;

    .line 10
    .line 11
    sget-object v2, Lrho;->c:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lxhd;

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/shortcuts/module/ShortcutKeyAvailableChecker"

    .line 20
    .line 21
    const-string v4, "updateShortcutKeysBlocklist"

    .line 22
    .line 23
    const/16 v5, 0x27

    .line 24
    .line 25
    const-string v6, "ShortcutKeyAvailableChecker.java"

    .line 26
    .line 27
    invoke-interface {v2, v3, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Lxhd;

    .line 32
    .line 33
    const-string v4, "ShortcutKeysBlocklist: %s"

    .line 34
    .line 35
    invoke-interface {v2, v4, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    const/4 v4, 0x0

    .line 43
    if-eqz v2, :cond_0

    .line 44
    .line 45
    new-instance v1, Lrhm;

    .line 46
    .line 47
    invoke-direct {v1, v4}, Lrhm;-><init>(I)V

    .line 48
    .line 49
    .line 50
    iput-object v1, v0, Lrho;->b:Lwqz;

    .line 51
    .line 52
    return-void

    .line 53
    :cond_0
    const-string v2, "*"

    .line 54
    .line 55
    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    move-result v2

    .line 59
    if-nez v2, :cond_e

    .line 60
    .line 61
    new-instance v2, Lxad;

    .line 62
    .line 63
    invoke-direct {v2}, Lxad;-><init>()V

    .line 64
    .line 65
    .line 66
    const-string v5, ";"

    .line 67
    .line 68
    invoke-static {v5}, Lwsg;->f(Ljava/lang/String;)Lwsg;

    .line 69
    .line 70
    .line 71
    move-result-object v5

    .line 72
    invoke-virtual {v5, v1}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 81
    .line 82
    .line 83
    move-result v5

    .line 84
    if-eqz v5, :cond_d

    .line 85
    .line 86
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    check-cast v5, Ljava/lang/String;

    .line 91
    .line 92
    const-string v7, "\\+"

    .line 93
    .line 94
    invoke-static {v7}, Lwsg;->f(Ljava/lang/String;)Lwsg;

    .line 95
    .line 96
    .line 97
    move-result-object v7

    .line 98
    invoke-virtual {v7, v5}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 99
    .line 100
    .line 101
    move-result-object v7

    .line 102
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 103
    .line 104
    .line 105
    move-result v8

    .line 106
    invoke-static {v8}, Lxyw;->f(I)Laeaf;

    .line 107
    .line 108
    .line 109
    move-result-object v8

    .line 110
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    move v9, v4

    .line 115
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 116
    .line 117
    .line 118
    move-result v10

    .line 119
    if-eqz v10, :cond_9

    .line 120
    .line 121
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v10

    .line 125
    check-cast v10, Ljava/lang/String;

    .line 126
    .line 127
    sget-object v11, Lqgr;->a:Lwze;

    .line 128
    .line 129
    if-nez v10, :cond_1

    .line 130
    .line 131
    const-string v11, "modifierName"

    .line 132
    .line 133
    invoke-static {v11}, Lacyo;->i(Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    :cond_1
    sget-object v11, Lqgr;->a:Lwze;

    .line 137
    .line 138
    check-cast v11, Lxei;

    .line 139
    .line 140
    invoke-virtual {v11}, Lxei;->js()Lxaf;

    .line 141
    .line 142
    .line 143
    move-result-object v11

    .line 144
    invoke-virtual {v11}, Lxaf;->k()Lxfo;

    .line 145
    .line 146
    .line 147
    move-result-object v11

    .line 148
    const-string v12, "iterator(...)"

    .line 149
    .line 150
    invoke-static {v11, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    :goto_2
    invoke-virtual {v11}, Lxfo;->hasNext()Z

    .line 154
    .line 155
    .line 156
    move-result v13

    .line 157
    const-string v14, "<get-key>(...)"

    .line 158
    .line 159
    const-string v15, "next(...)"

    .line 160
    .line 161
    if-eqz v13, :cond_3

    .line 162
    .line 163
    invoke-virtual {v11}, Lxfo;->next()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v13

    .line 167
    invoke-static {v13, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    check-cast v13, Ljava/util/Map$Entry;

    .line 171
    .line 172
    invoke-interface {v13}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object v16

    .line 176
    move-object/from16 v4, v16

    .line 177
    .line 178
    check-cast v4, Ljava/lang/CharSequence;

    .line 179
    .line 180
    invoke-static {v10, v4}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 181
    .line 182
    .line 183
    move-result v4

    .line 184
    if-eqz v4, :cond_2

    .line 185
    .line 186
    invoke-interface {v13}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v4

    .line 190
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    check-cast v4, Ljava/lang/Number;

    .line 194
    .line 195
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 196
    .line 197
    .line 198
    move-result v4

    .line 199
    goto :goto_3

    .line 200
    :cond_2
    goto :goto_2

    .line 201
    :cond_3
    const/4 v4, 0x0

    .line 202
    :goto_3
    if-eqz v4, :cond_4

    .line 203
    .line 204
    or-int/2addr v9, v4

    .line 205
    goto :goto_6

    .line 206
    :cond_4
    if-nez v10, :cond_5

    .line 207
    .line 208
    const-string v4, "keyCodeName"

    .line 209
    .line 210
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    :cond_5
    sget-object v4, Lqgr;->c:Lwze;

    .line 214
    .line 215
    check-cast v4, Lxei;

    .line 216
    .line 217
    invoke-virtual {v4}, Lxei;->js()Lxaf;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 222
    .line 223
    .line 224
    move-result-object v4

    .line 225
    invoke-static {v4, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    :goto_4
    invoke-virtual {v4}, Lxfo;->hasNext()Z

    .line 229
    .line 230
    .line 231
    move-result v11

    .line 232
    if-eqz v11, :cond_7

    .line 233
    .line 234
    invoke-virtual {v4}, Lxfo;->next()Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v11

    .line 238
    invoke-static {v11, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    check-cast v11, Ljava/util/Map$Entry;

    .line 242
    .line 243
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v12

    .line 247
    check-cast v12, Ljava/lang/CharSequence;

    .line 248
    .line 249
    invoke-static {v10, v12}, Lwcs;->B(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 250
    .line 251
    .line 252
    move-result v12

    .line 253
    if-eqz v12, :cond_6

    .line 254
    .line 255
    invoke-interface {v11}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v4

    .line 259
    invoke-static {v4, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 260
    .line 261
    .line 262
    check-cast v4, Ljava/lang/Number;

    .line 263
    .line 264
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 265
    .line 266
    .line 267
    move-result v4

    .line 268
    goto :goto_5

    .line 269
    :cond_6
    goto :goto_4

    .line 270
    :cond_7
    :try_start_0
    sget-object v4, Lqfa;->a:Lqez;

    .line 271
    .line 272
    invoke-static {v10}, Lqez;->g(Ljava/lang/String;)I

    .line 273
    .line 274
    .line 275
    move-result v4
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 276
    goto :goto_5

    .line 277
    :catch_0
    const/4 v4, 0x0

    .line 278
    :goto_5
    if-nez v4, :cond_8

    .line 279
    .line 280
    sget-object v4, Lrho;->c:Lxhg;

    .line 281
    .line 282
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 283
    .line 284
    .line 285
    move-result-object v4

    .line 286
    check-cast v4, Lxhd;

    .line 287
    .line 288
    const-string v7, "parseBlocklist"

    .line 289
    .line 290
    const/16 v8, 0x47

    .line 291
    .line 292
    invoke-interface {v4, v3, v7, v8, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 293
    .line 294
    .line 295
    move-result-object v4

    .line 296
    check-cast v4, Lxhd;

    .line 297
    .line 298
    const-string v7, "Invalid shortcut key blocklist: %s"

    .line 299
    .line 300
    invoke-interface {v4, v7, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 301
    .line 302
    .line 303
    goto :goto_9

    .line 304
    :cond_8
    invoke-virtual {v8, v4}, Laeaf;->f(I)V

    .line 305
    .line 306
    .line 307
    :goto_6
    goto/16 :goto_1

    .line 308
    .line 309
    :cond_9
    invoke-virtual {v8}, Laeaf;->d()Lxyw;

    .line 310
    .line 311
    .line 312
    move-result-object v4

    .line 313
    invoke-virtual {v4}, Lxyw;->e()[I

    .line 314
    .line 315
    .line 316
    move-result-object v4

    .line 317
    array-length v5, v4

    .line 318
    if-lez v5, :cond_c

    .line 319
    .line 320
    invoke-virtual {v4}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 321
    .line 322
    .line 323
    add-int/lit8 v7, v5, -0x1

    .line 324
    .line 325
    const/4 v8, 0x0

    .line 326
    :goto_7
    if-ge v8, v7, :cond_a

    .line 327
    .line 328
    aget v10, v4, v8

    .line 329
    .line 330
    aget v11, v4, v7

    .line 331
    .line 332
    aput v11, v4, v8

    .line 333
    .line 334
    aput v10, v4, v7

    .line 335
    .line 336
    add-int/lit8 v8, v8, 0x1

    .line 337
    .line 338
    add-int/lit8 v7, v7, -0x1

    .line 339
    .line 340
    goto :goto_7

    .line 341
    :cond_a
    new-instance v7, Lrhn;

    .line 342
    .line 343
    if-nez v5, :cond_b

    .line 344
    .line 345
    sget-object v4, Lxyw;->a:Lxyw;

    .line 346
    .line 347
    goto :goto_8

    .line 348
    :cond_b
    new-instance v8, Lxyw;

    .line 349
    .line 350
    invoke-static {v4, v5}, Ljava/util/Arrays;->copyOf([II)[I

    .line 351
    .line 352
    .line 353
    move-result-object v4

    .line 354
    invoke-direct {v8, v4}, Lxyw;-><init>([I)V

    .line 355
    .line 356
    .line 357
    move-object v4, v8

    .line 358
    :goto_8
    invoke-direct {v7, v9, v4}, Lrhn;-><init>(ILxyw;)V

    .line 359
    .line 360
    .line 361
    invoke-virtual {v2, v7}, Lxad;->h(Ljava/lang/Object;)V

    .line 362
    .line 363
    .line 364
    :cond_c
    :goto_9
    const/4 v4, 0x0

    .line 365
    goto/16 :goto_0

    .line 366
    .line 367
    :cond_d
    invoke-virtual {v2}, Lxad;->g()Lxaf;

    .line 368
    .line 369
    .line 370
    move-result-object v1

    .line 371
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    new-instance v2, Lreg;

    .line 375
    .line 376
    const/4 v3, 0x3

    .line 377
    invoke-direct {v2, v1, v3}, Lreg;-><init>(Ljava/lang/Object;I)V

    .line 378
    .line 379
    .line 380
    iput-object v2, v0, Lrho;->b:Lwqz;

    .line 381
    .line 382
    goto :goto_a

    .line 383
    :cond_e
    new-instance v1, Lqbv;

    .line 384
    .line 385
    const/16 v2, 0xb

    .line 386
    .line 387
    invoke-direct {v1, v2}, Lqbv;-><init>(I)V

    .line 388
    .line 389
    .line 390
    iput-object v1, v0, Lrho;->b:Lwqz;

    .line 391
    .line 392
    :goto_a
    return-void
.end method
