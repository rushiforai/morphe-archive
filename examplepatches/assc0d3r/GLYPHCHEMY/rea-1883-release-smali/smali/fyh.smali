.class public final Lfyh;
.super Lfxw;
.source "PG"


# static fields
.field private static volatile b:Lfyh;

.field private static final i:Lxhg;


# instance fields
.field public a:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/crank/transformerexpression/TransformerExpressionModelManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfyh;->i:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfza;Lyce;)V
    .locals 2

    .line 1
    const-string v0, "TransformerExpressionModelManager"

    .line 2
    .line 3
    invoke-direct {p0, v0, p1, p2}, Lfxw;-><init>(Ljava/lang/String;Lfza;Lyce;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const-class p2, Lphf;

    .line 11
    .line 12
    invoke-virtual {p1, p2}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    check-cast p1, Lphf;

    .line 17
    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    iget-object p1, p1, Lphf;->a:Lpho;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p1, 0x0

    .line 24
    :goto_0
    invoke-static {p1}, Lphf;->f(Lpho;)Ljava/util/Locale;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-nez p1, :cond_1

    .line 29
    .line 30
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    :cond_1
    const/4 p2, 0x1

    .line 35
    new-array v0, p2, [Ljava/lang/Object;

    .line 36
    .line 37
    const/4 v1, 0x0

    .line 38
    aput-object p1, v0, v1

    .line 39
    .line 40
    invoke-static {v0, p2}, Lxku;->y([Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    new-instance p1, Lxed;

    .line 44
    .line 45
    invoke-direct {p1, v0, p2}, Lxed;-><init>([Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    iput-object p1, p0, Lfyh;->a:Lwyx;

    .line 49
    .line 50
    return-void
.end method

.method public static o(Landroid/content/Context;)Lfyh;
    .locals 5

    .line 1
    sget-object v0, Lfyh;->b:Lfyh;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    const-class v1, Lfyh;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    sget-object v0, Lfyh;->b:Lfyh;

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    new-instance v0, Lfyh;

    .line 13
    .line 14
    sget v2, Lfyz;->a:I

    .line 15
    .line 16
    sget-object v2, Lfza;->b:Lnik;

    .line 17
    .line 18
    new-instance v3, Lfdr;

    .line 19
    .line 20
    const/16 v4, 0x9

    .line 21
    .line 22
    invoke-direct {v3, p0, v4}, Lfdr;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v2, v3}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lfza;

    .line 30
    .line 31
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    iget-object v2, v2, Lnqa;->d:Lycf;

    .line 36
    .line 37
    invoke-direct {v0, p0, v2}, Lfyh;-><init>(Lfza;Lyce;)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Lfyh;->b:Lfyh;

    .line 41
    .line 42
    :cond_0
    monitor-exit v1

    .line 43
    goto :goto_1

    .line 44
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    throw p0

    .line 46
    :catchall_0
    move-exception p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final a(Ljava/util/Locale;)Lfyg;
    .locals 12

    .line 1
    const-string v0, "contextual_emoji_kitchen_threshold"

    .line 2
    .line 3
    const-string v1, "semantic_emoji_for_search_threshold"

    .line 4
    .line 5
    const-string v2, "semantic_emoji_threshold"

    .line 6
    .line 7
    const-string v3, "dynamic_art_threshold"

    .line 8
    .line 9
    const-string v4, "tenor_query_threshold"

    .line 10
    .line 11
    const-string v5, "concept_threshold"

    .line 12
    .line 13
    const-string v6, "transformer_expression_triggering_threshold"

    .line 14
    .line 15
    const/4 v7, 0x0

    .line 16
    invoke-virtual {p0, p1, v7}, Lfxw;->j(Ljava/util/Locale;Ljava/lang/String;)Lfyw;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    sget-object p0, Lfyg;->a:Lfyg;

    .line 23
    .line 24
    return-object p0

    .line 25
    :cond_0
    invoke-virtual {p0}, Lfyw;->b()Ljava/io/File;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    if-nez p1, :cond_1

    .line 30
    .line 31
    sget-object p0, Lfyg;->a:Lfyg;

    .line 32
    .line 33
    return-object p0

    .line 34
    :cond_1
    invoke-virtual {p1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    if-eqz p1, :cond_16

    .line 39
    .line 40
    array-length v7, p1

    .line 41
    const/4 v8, 0x4

    .line 42
    if-lt v7, v8, :cond_16

    .line 43
    .line 44
    invoke-static {}, Lfyg;->a()Lfyf;

    .line 45
    .line 46
    .line 47
    move-result-object v8

    .line 48
    const/4 v9, 0x0

    .line 49
    :goto_0
    if-ge v9, v7, :cond_e

    .line 50
    .line 51
    aget-object v10, p1, v9

    .line 52
    .line 53
    invoke-virtual {v10}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v10

    .line 57
    const-string v11, ".tflite"

    .line 58
    .line 59
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 60
    .line 61
    .line 62
    move-result v11

    .line 63
    if-eqz v11, :cond_2

    .line 64
    .line 65
    invoke-virtual {v8, v10}, Lfyf;->k(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    goto/16 :goto_1

    .line 69
    .line 70
    :cond_2
    const-string v11, "token.csym"

    .line 71
    .line 72
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 73
    .line 74
    .line 75
    move-result v11

    .line 76
    if-eqz v11, :cond_3

    .line 77
    .line 78
    invoke-virtual {v8, v10}, Lfyf;->s(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    goto/16 :goto_1

    .line 82
    .line 83
    :cond_3
    const-string v11, ".blacklist"

    .line 84
    .line 85
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 86
    .line 87
    .line 88
    move-result v11

    .line 89
    if-eqz v11, :cond_4

    .line 90
    .line 91
    invoke-virtual {v8, v10}, Lfyf;->c(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    goto/16 :goto_1

    .line 95
    .line 96
    :cond_4
    const-string v11, ".whitelist"

    .line 97
    .line 98
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 99
    .line 100
    .line 101
    move-result v11

    .line 102
    if-eqz v11, :cond_5

    .line 103
    .line 104
    invoke-virtual {v8, v10}, Lfyf;->b(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_5
    const-string v11, "names.trietree"

    .line 109
    .line 110
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 111
    .line 112
    .line 113
    move-result v11

    .line 114
    if-eqz v11, :cond_6

    .line 115
    .line 116
    invoke-virtual {v8, v10}, Lfyf;->l(Ljava/lang/String;)V

    .line 117
    .line 118
    .line 119
    goto :goto_1

    .line 120
    :cond_6
    const-string v11, "concepts.csym"

    .line 121
    .line 122
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 123
    .line 124
    .line 125
    move-result v11

    .line 126
    if-eqz v11, :cond_7

    .line 127
    .line 128
    invoke-virtual {v8, v10}, Lfyf;->e(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_7
    const-string v11, "emoji_mapping.pb"

    .line 133
    .line 134
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 135
    .line 136
    .line 137
    move-result v11

    .line 138
    if-eqz v11, :cond_8

    .line 139
    .line 140
    invoke-virtual {v8, v10}, Lfyf;->i(Ljava/lang/String;)V

    .line 141
    .line 142
    .line 143
    goto :goto_1

    .line 144
    :cond_8
    const-string v11, "rules.pb"

    .line 145
    .line 146
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 147
    .line 148
    .line 149
    move-result v11

    .line 150
    if-eqz v11, :cond_9

    .line 151
    .line 152
    invoke-virtual {v8, v10}, Lfyf;->n(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    goto :goto_1

    .line 156
    :cond_9
    const-string v11, "query_mapping.pb"

    .line 157
    .line 158
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 159
    .line 160
    .line 161
    move-result v11

    .line 162
    if-eqz v11, :cond_a

    .line 163
    .line 164
    invoke-virtual {v8, v10}, Lfyf;->m(Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_a
    const-string v11, "emoji_to_entity.pb"

    .line 169
    .line 170
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 171
    .line 172
    .line 173
    move-result v11

    .line 174
    if-eqz v11, :cond_b

    .line 175
    .line 176
    invoke-virtual {v8, v10}, Lfyf;->j(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    goto :goto_1

    .line 180
    :cond_b
    const-string v11, "concept_display_name.pb"

    .line 181
    .line 182
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 183
    .line 184
    .line 185
    move-result v11

    .line 186
    if-eqz v11, :cond_c

    .line 187
    .line 188
    invoke-virtual {v8, v10}, Lfyf;->d(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    goto :goto_1

    .line 192
    :cond_c
    const-string v11, "stopwords.pb"

    .line 193
    .line 194
    invoke-virtual {v10, v11}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 195
    .line 196
    .line 197
    move-result v11

    .line 198
    if-eqz v11, :cond_d

    .line 199
    .line 200
    invoke-virtual {v8, v10}, Lfyf;->q(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    :cond_d
    :goto_1
    add-int/lit8 v9, v9, 0x1

    .line 204
    .line 205
    goto/16 :goto_0

    .line 206
    .line 207
    :cond_e
    invoke-virtual {p0}, Lfyw;->a()Lulo;

    .line 208
    .line 209
    .line 210
    move-result-object p0

    .line 211
    invoke-virtual {p0}, Lulo;->n()Lukc;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    :try_start_0
    invoke-virtual {p0}, Lukc;->d()Ljava/util/Set;

    .line 216
    .line 217
    .line 218
    move-result-object p1

    .line 219
    invoke-interface {p1, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    move-result p1

    .line 223
    if-eqz p1, :cond_f

    .line 224
    .line 225
    invoke-virtual {p0, v6}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    check-cast p1, Ljava/lang/String;

    .line 230
    .line 231
    invoke-static {p1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 232
    .line 233
    .line 234
    move-result p1

    .line 235
    invoke-virtual {v8, p1}, Lfyf;->t(F)V

    .line 236
    .line 237
    .line 238
    :cond_f
    invoke-virtual {p0}, Lukc;->d()Ljava/util/Set;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    invoke-interface {p1, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 243
    .line 244
    .line 245
    move-result p1

    .line 246
    if-eqz p1, :cond_10

    .line 247
    .line 248
    invoke-virtual {p0, v5}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    move-result-object p1

    .line 252
    check-cast p1, Ljava/lang/String;

    .line 253
    .line 254
    invoke-static {p1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 255
    .line 256
    .line 257
    move-result p1

    .line 258
    invoke-virtual {v8, p1}, Lfyf;->f(F)V

    .line 259
    .line 260
    .line 261
    :cond_10
    invoke-virtual {p0}, Lukc;->d()Ljava/util/Set;

    .line 262
    .line 263
    .line 264
    move-result-object p1

    .line 265
    invoke-interface {p1, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 266
    .line 267
    .line 268
    move-result p1

    .line 269
    if-eqz p1, :cond_11

    .line 270
    .line 271
    invoke-virtual {p0, v4}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    check-cast p1, Ljava/lang/String;

    .line 276
    .line 277
    invoke-static {p1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 278
    .line 279
    .line 280
    move-result p1

    .line 281
    invoke-virtual {v8, p1}, Lfyf;->r(F)V

    .line 282
    .line 283
    .line 284
    :cond_11
    invoke-virtual {p0}, Lukc;->d()Ljava/util/Set;

    .line 285
    .line 286
    .line 287
    move-result-object p1

    .line 288
    invoke-interface {p1, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 289
    .line 290
    .line 291
    move-result p1

    .line 292
    if-eqz p1, :cond_12

    .line 293
    .line 294
    invoke-virtual {p0, v3}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object p1

    .line 298
    check-cast p1, Ljava/lang/String;

    .line 299
    .line 300
    invoke-static {p1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 301
    .line 302
    .line 303
    move-result p1

    .line 304
    invoke-virtual {v8, p1}, Lfyf;->h(F)V

    .line 305
    .line 306
    .line 307
    :cond_12
    invoke-virtual {p0}, Lukc;->d()Ljava/util/Set;

    .line 308
    .line 309
    .line 310
    move-result-object p1

    .line 311
    invoke-interface {p1, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 312
    .line 313
    .line 314
    move-result p1

    .line 315
    if-eqz p1, :cond_13

    .line 316
    .line 317
    invoke-virtual {p0, v2}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 318
    .line 319
    .line 320
    move-result-object p1

    .line 321
    check-cast p1, Ljava/lang/String;

    .line 322
    .line 323
    invoke-static {p1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 324
    .line 325
    .line 326
    move-result p1

    .line 327
    invoke-virtual {v8, p1}, Lfyf;->p(F)V

    .line 328
    .line 329
    .line 330
    :cond_13
    invoke-virtual {p0}, Lukc;->d()Ljava/util/Set;

    .line 331
    .line 332
    .line 333
    move-result-object p1

    .line 334
    invoke-interface {p1, v1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 335
    .line 336
    .line 337
    move-result p1

    .line 338
    if-eqz p1, :cond_14

    .line 339
    .line 340
    invoke-virtual {p0, v1}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    move-result-object p1

    .line 344
    check-cast p1, Ljava/lang/String;

    .line 345
    .line 346
    invoke-static {p1}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 347
    .line 348
    .line 349
    move-result p1

    .line 350
    invoke-virtual {v8, p1}, Lfyf;->o(F)V

    .line 351
    .line 352
    .line 353
    :cond_14
    invoke-virtual {p0}, Lukc;->d()Ljava/util/Set;

    .line 354
    .line 355
    .line 356
    move-result-object p1

    .line 357
    invoke-interface {p1, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 358
    .line 359
    .line 360
    move-result p1

    .line 361
    if-eqz p1, :cond_15

    .line 362
    .line 363
    invoke-virtual {p0, v0}, Lukc;->a(Ljava/lang/String;)Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    check-cast p0, Ljava/lang/String;

    .line 368
    .line 369
    invoke-static {p0}, Ljava/lang/Float;->parseFloat(Ljava/lang/String;)F

    .line 370
    .line 371
    .line 372
    move-result p0

    .line 373
    invoke-virtual {v8, p0}, Lfyf;->g(F)V
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 374
    .line 375
    .line 376
    goto :goto_2

    .line 377
    :catch_0
    move-exception v0

    .line 378
    move-object p0, v0

    .line 379
    move-object v6, p0

    .line 380
    sget-object p0, Lfyh;->i:Lxhg;

    .line 381
    .line 382
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    const/16 v4, 0xeb

    .line 387
    .line 388
    const-string v5, "TransformerExpressionModelManager.java"

    .line 389
    .line 390
    const-string v1, "Failed to parse parameters"

    .line 391
    .line 392
    const-string v2, "com/google/android/apps/inputmethod/libs/crank/transformerexpression/TransformerExpressionModelManager"

    .line 393
    .line 394
    const-string v3, "getModelFiles"

    .line 395
    .line 396
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 397
    .line 398
    .line 399
    :cond_15
    :goto_2
    invoke-virtual {v8}, Lfyf;->a()Lfyg;

    .line 400
    .line 401
    .line 402
    move-result-object p0

    .line 403
    goto :goto_3

    .line 404
    :cond_16
    sget-object p0, Lfyg;->a:Lfyg;

    .line 405
    .line 406
    :goto_3
    return-object p0
.end method

.method protected final b()Lfzt;
    .locals 1

    .line 1
    new-instance p0, Lfzs;

    .line 2
    .line 3
    const-string v0, "transformer_expression"

    .line 4
    .line 5
    invoke-direct {p0, v0}, Lfzs;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/16 v0, 0x12c

    .line 9
    .line 10
    iput v0, p0, Lfzs;->e:I

    .line 11
    .line 12
    iput v0, p0, Lfzs;->f:I

    .line 13
    .line 14
    new-instance v0, Lfzt;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lfzt;-><init>(Lfzs;)V

    .line 17
    .line 18
    .line 19
    return-object v0
.end method

.method public final c()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->e:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final d()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->aq:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final e()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->ao:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final f()Lomh;
    .locals 0

    .line 1
    sget-object p0, Lfxj;->ap:Lomh;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final g()Luhx;
    .locals 1

    .line 1
    new-instance v0, Lfxx;

    .line 2
    .line 3
    iget-object p0, p0, Lfyh;->a:Lwyx;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lfxx;-><init>(Lwyx;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method protected final h()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "transformer_expression"

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "transformer_expression"

    .line 2
    .line 3
    return-object p0
.end method
