.class public final synthetic Ljan;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljao;Lgmx;Ljava/lang/String;Ljal;I)V
    .locals 0

    .line 1
    iput p5, p0, Ljan;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljan;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljan;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ljan;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Ljan;->d:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p5, p0, Ljan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljan;->b:Ljava/lang/Object;

    iput-object p2, p0, Ljan;->d:Ljava/lang/Object;

    iput-object p3, p0, Ljan;->a:Ljava/lang/Object;

    iput-object p4, p0, Ljan;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lotn;Ljava/lang/String;Landroid/content/Context;Loux;I)V
    .locals 0

    .line 16
    iput p5, p0, Ljan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljan;->d:Ljava/lang/Object;

    iput-object p2, p0, Ljan;->c:Ljava/lang/Object;

    iput-object p3, p0, Ljan;->b:Ljava/lang/Object;

    iput-object p4, p0, Ljan;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lovp;Laayo;Louq;Ljava/lang/String;I)V
    .locals 0

    .line 17
    iput p5, p0, Ljan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljan;->d:Ljava/lang/Object;

    iput-object p2, p0, Ljan;->a:Ljava/lang/Object;

    iput-object p3, p0, Ljan;->b:Ljava/lang/Object;

    iput-object p4, p0, Ljan;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lovp;Louq;Ljava/lang/String;Ljava/lang/String;I)V
    .locals 0

    .line 18
    iput p5, p0, Ljan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljan;->d:Ljava/lang/Object;

    iput-object p2, p0, Ljan;->b:Ljava/lang/Object;

    iput-object p3, p0, Ljan;->a:Ljava/lang/Object;

    iput-object p4, p0, Ljan;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lssm;Ljava/lang/String;Lssh;Lssd;I)V
    .locals 0

    .line 19
    iput p5, p0, Ljan;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ljan;->a:Ljava/lang/Object;

    iput-object p2, p0, Ljan;->c:Ljava/lang/Object;

    iput-object p3, p0, Ljan;->d:Ljava/lang/Object;

    iput-object p4, p0, Ljan;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v0, p0, Ljan;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x4

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_12

    .line 7
    .line 8
    if-eq v0, v3, :cond_11

    .line 9
    .line 10
    const/4 v4, 0x2

    .line 11
    if-eq v0, v4, :cond_9

    .line 12
    .line 13
    const/4 v5, 0x3

    .line 14
    if-eq v0, v5, :cond_8

    .line 15
    .line 16
    if-eq v0, v2, :cond_6

    .line 17
    .line 18
    const/4 v2, 0x5

    .line 19
    if-eq v0, v2, :cond_5

    .line 20
    .line 21
    check-cast p1, Letv;

    .line 22
    .line 23
    iget-object v0, p1, Letv;->c:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v2, p1, Letv;->e:Ljava/lang/String;

    .line 26
    .line 27
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    new-instance v5, Lssf;

    .line 36
    .line 37
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 38
    .line 39
    .line 40
    move-result v0

    .line 41
    iget-object v6, p0, Ljan;->a:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object v7, p0, Ljan;->b:Ljava/lang/Object;

    .line 44
    .line 45
    if-eqz v0, :cond_0

    .line 46
    .line 47
    sget-object v0, Lkxw;->a:Lkxw;

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    iget-object v0, p1, Letv;->d:Labbn;

    .line 51
    .line 52
    if-nez v0, :cond_1

    .line 53
    .line 54
    sget-object v0, Labbn;->a:Labbn;

    .line 55
    .line 56
    :cond_1
    move-object v8, v7

    .line 57
    check-cast v8, Lssd;

    .line 58
    .line 59
    invoke-virtual {v8, v0}, Lssd;->c(Labbn;)Lssd;

    .line 60
    .line 61
    .line 62
    move-result-object v8

    .line 63
    move-object v9, v6

    .line 64
    check-cast v9, Lssm;

    .line 65
    .line 66
    invoke-virtual {v9, v0, v1, v8}, Lssm;->b(Labbn;ZLssd;)Lkxw;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    :goto_0
    check-cast v7, Lssd;

    .line 71
    .line 72
    check-cast v6, Lssm;

    .line 73
    .line 74
    invoke-virtual {v6, p1, v7}, Lssm;->c(Letv;Lssd;)Lkxw;

    .line 75
    .line 76
    .line 77
    move-result-object v1

    .line 78
    sget-object v6, Lkxw;->a:Lkxw;

    .line 79
    .line 80
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    iget-object v0, v0, Lkxw;->c:Laaxu;

    .line 85
    .line 86
    invoke-virtual {v6, v0}, Laawz;->ai(Ljava/lang/Iterable;)V

    .line 87
    .line 88
    .line 89
    iget-object v0, v1, Lkxw;->c:Laaxu;

    .line 90
    .line 91
    invoke-virtual {v6, v0}, Laawz;->ai(Ljava/lang/Iterable;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Lkxw;

    .line 99
    .line 100
    iget-object v1, p1, Letv;->h:Leto;

    .line 101
    .line 102
    if-nez v1, :cond_2

    .line 103
    .line 104
    sget-object v1, Leto;->b:Leto;

    .line 105
    .line 106
    :cond_2
    iget v1, v1, Leto;->f:I

    .line 107
    .line 108
    iget-object p1, p1, Letv;->h:Leto;

    .line 109
    .line 110
    if-nez p1, :cond_3

    .line 111
    .line 112
    sget-object p1, Leto;->b:Leto;

    .line 113
    .line 114
    :cond_3
    iget-object v6, p0, Ljan;->d:Ljava/lang/Object;

    .line 115
    .line 116
    check-cast v6, Lssh;

    .line 117
    .line 118
    iget-object v7, v6, Lssh;->d:Lj$/util/Optional;

    .line 119
    .line 120
    iget p1, p1, Leto;->g:I

    .line 121
    .line 122
    invoke-virtual {v7}, Lj$/util/Optional;->isPresent()Z

    .line 123
    .line 124
    .line 125
    move-result v8

    .line 126
    if-eqz v8, :cond_4

    .line 127
    .line 128
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v8

    .line 132
    check-cast v8, Lssg;

    .line 133
    .line 134
    iget v8, v8, Lssg;->d:I

    .line 135
    .line 136
    add-int/2addr v1, v8

    .line 137
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v8

    .line 141
    check-cast v8, Lssg;

    .line 142
    .line 143
    iget v8, v8, Lssg;->e:I

    .line 144
    .line 145
    add-int/2addr p1, v8

    .line 146
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v7

    .line 150
    check-cast v7, Lssg;

    .line 151
    .line 152
    iget v7, v7, Lssg;->f:I

    .line 153
    .line 154
    add-int/2addr v3, v7

    .line 155
    :cond_4
    move v12, p1

    .line 156
    move v11, v1

    .line 157
    move v13, v3

    .line 158
    iget-object p0, p0, Ljan;->c:Ljava/lang/Object;

    .line 159
    .line 160
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v10

    .line 164
    iget-object p1, v6, Lssh;->b:Lwyx;

    .line 165
    .line 166
    iget-object v1, v6, Lssh;->c:Lssn;

    .line 167
    .line 168
    new-instance v7, Lssg;

    .line 169
    .line 170
    const/4 v8, 0x0

    .line 171
    const-string v9, ""

    .line 172
    .line 173
    invoke-direct/range {v7 .. v13}, Lssg;-><init>(ZLjava/lang/String;Ljava/lang/String;III)V

    .line 174
    .line 175
    .line 176
    invoke-static {v7}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 177
    .line 178
    .line 179
    move-result-object v2

    .line 180
    new-instance v3, Lssh;

    .line 181
    .line 182
    invoke-direct {v3, p1, v1, v2}, Lssh;-><init>(Lwyx;Lssn;Lj$/util/Optional;)V

    .line 183
    .line 184
    .line 185
    check-cast p0, Ljava/lang/String;

    .line 186
    .line 187
    invoke-direct {v5, p0, v0, v3}, Lssf;-><init>(Ljava/lang/String;Lkxw;Lssh;)V

    .line 188
    .line 189
    .line 190
    return-object v5

    .line 191
    :cond_5
    move-object v1, p1

    .line 192
    check-cast v1, Ltwi;

    .line 193
    .line 194
    iget-object p1, p0, Ljan;->c:Ljava/lang/Object;

    .line 195
    .line 196
    iget-object v0, p0, Ljan;->a:Ljava/lang/Object;

    .line 197
    .line 198
    iget-object v2, p0, Ljan;->b:Ljava/lang/Object;

    .line 199
    .line 200
    iget-object p0, p0, Ljan;->d:Ljava/lang/Object;

    .line 201
    .line 202
    check-cast p0, Lovp;

    .line 203
    .line 204
    check-cast v2, Louq;

    .line 205
    .line 206
    move-object v3, v0

    .line 207
    check-cast v3, Ljava/lang/String;

    .line 208
    .line 209
    move-object v4, p1

    .line 210
    check-cast v4, Ljava/lang/String;

    .line 211
    .line 212
    const/4 v5, 0x1

    .line 213
    move-object v0, p0

    .line 214
    invoke-virtual/range {v0 .. v5}, Lovp;->f(Ltwi;Louq;Ljava/lang/String;Ljava/lang/String;Z)Lj$/util/Optional;

    .line 215
    .line 216
    .line 217
    move-result-object v5

    .line 218
    return-object v5

    .line 219
    :cond_6
    iget-object v0, p0, Ljan;->d:Ljava/lang/Object;

    .line 220
    .line 221
    iget-object v2, p0, Ljan;->a:Ljava/lang/Object;

    .line 222
    .line 223
    iget-object v6, p0, Ljan;->b:Ljava/lang/Object;

    .line 224
    .line 225
    iget-object p0, p0, Ljan;->c:Ljava/lang/Object;

    .line 226
    .line 227
    check-cast p1, Lj$/util/Optional;

    .line 228
    .line 229
    new-instance v7, Lovm;

    .line 230
    .line 231
    check-cast p0, Ljava/lang/String;

    .line 232
    .line 233
    check-cast v6, Louq;

    .line 234
    .line 235
    check-cast v0, Lovp;

    .line 236
    .line 237
    invoke-direct {v7, v0, v2, v6, p0}, Lovm;-><init>(Lovp;Laayo;Louq;Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    if-eq v3, p0, :cond_7

    .line 245
    .line 246
    move-object v5, p1

    .line 247
    return-object v5

    .line 248
    :cond_7
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    iget-object p1, v7, Lovm;->a:Lovp;

    .line 253
    .line 254
    iget-object v0, v7, Lovm;->b:Laayo;

    .line 255
    .line 256
    iget-object v2, v7, Lovm;->c:Louq;

    .line 257
    .line 258
    iget-object v6, v7, Lovm;->d:Ljava/lang/String;

    .line 259
    .line 260
    check-cast p0, [B

    .line 261
    .line 262
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 263
    .line 264
    .line 265
    move-result-object v7

    .line 266
    invoke-interface {v0, p0, v7}, Laayo;->j([BLaawt;)Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 271
    .line 272
    .line 273
    move-result-object p0
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 274
    goto :goto_1

    .line 275
    :catch_0
    move-exception v0

    .line 276
    move-object p0, v0

    .line 277
    sget-object v0, Loum;->ab:Lomh;

    .line 278
    .line 279
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    check-cast v0, Ljava/lang/String;

    .line 284
    .line 285
    invoke-static {v2, v6}, Lovp;->h(Louq;Ljava/lang/String;)Ljava/lang/String;

    .line 286
    .line 287
    .line 288
    move-result-object v7

    .line 289
    new-array v5, v5, [Ljava/lang/Object;

    .line 290
    .line 291
    aput-object v7, v5, v4

    .line 292
    .line 293
    iget-object p1, p1, Lovp;->i:Lqhw;

    .line 294
    .line 295
    sget-object v4, Louz;->o:Louz;

    .line 296
    .line 297
    sget-object v7, Lxrw;->e:Lxrw;

    .line 298
    .line 299
    aput-object v7, v5, v1

    .line 300
    .line 301
    aput-object v0, v5, v3

    .line 302
    .line 303
    invoke-interface {p1, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 304
    .line 305
    .line 306
    sget-object p1, Lovp;->b:Lxhg;

    .line 307
    .line 308
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 309
    .line 310
    .line 311
    move-result-object p1

    .line 312
    check-cast p1, Lxhd;

    .line 313
    .line 314
    invoke-interface {p1, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object p0

    .line 318
    check-cast p0, Lxhd;

    .line 319
    .line 320
    const/16 p1, 0x24c

    .line 321
    .line 322
    const-string v0, "PromptDownloadManagerImpl.java"

    .line 323
    .line 324
    const-string v1, "com/google/android/libraries/inputmethod/genai/prompts/PromptDownloadManagerImpl"

    .line 325
    .line 326
    const-string v3, "getPromptTemplateProto"

    .line 327
    .line 328
    invoke-interface {p0, v1, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    check-cast p0, Lxhd;

    .line 333
    .line 334
    invoke-virtual {v2}, Louq;->name()Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object p1

    .line 338
    const-string v0, "WTv2: prompt downloads: Failed to parse proto for type %s, version: %s"

    .line 339
    .line 340
    invoke-interface {p0, v0, p1, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 341
    .line 342
    .line 343
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    :goto_1
    move-object v5, p0

    .line 348
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 349
    .line 350
    .line 351
    return-object v5

    .line 352
    :cond_8
    check-cast p1, Ljava/lang/Throwable;

    .line 353
    .line 354
    sget-object v0, Lotn;->a:Lxhg;

    .line 355
    .line 356
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 357
    .line 358
    .line 359
    move-result-object v0

    .line 360
    check-cast v0, Lxhd;

    .line 361
    .line 362
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 363
    .line 364
    .line 365
    move-result-object p1

    .line 366
    check-cast p1, Lxhd;

    .line 367
    .line 368
    const/16 v0, 0x165

    .line 369
    .line 370
    const-string v1, "PromptTemplateManager.java"

    .line 371
    .line 372
    const-string v2, "com/google/android/libraries/inputmethod/genai/PromptTemplateManager"

    .line 373
    .line 374
    const-string v3, "populateOpenPromptTemplate"

    .line 375
    .line 376
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 377
    .line 378
    .line 379
    move-result-object p1

    .line 380
    check-cast p1, Lxhd;

    .line 381
    .line 382
    iget-object v0, p0, Ljan;->c:Ljava/lang/Object;

    .line 383
    .line 384
    const-string v1, "Previous attempt(s) to get the open prompt template failed, falling back to template %s. This is the final fallback."

    .line 385
    .line 386
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 387
    .line 388
    .line 389
    iget-object p1, p0, Ljan;->a:Ljava/lang/Object;

    .line 390
    .line 391
    iget-object p0, p0, Ljan;->b:Ljava/lang/Object;

    .line 392
    .line 393
    check-cast p0, Landroid/content/Context;

    .line 394
    .line 395
    check-cast p1, Loux;

    .line 396
    .line 397
    check-cast v0, Ljava/lang/String;

    .line 398
    .line 399
    invoke-static {p0, v0, p1}, Lcom/google/android/libraries/inputmethod/genai/conversational/ModularPromptTemplates;->b(Landroid/content/Context;Ljava/lang/String;Loux;)Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object v5

    .line 403
    return-object v5

    .line 404
    :cond_9
    check-cast p1, Lsgx;

    .line 405
    .line 406
    new-instance v0, Ljava/util/HashMap;

    .line 407
    .line 408
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 409
    .line 410
    .line 411
    if-eqz p1, :cond_a

    .line 412
    .line 413
    iget-object p1, p1, Lsgx;->b:Laaxu;

    .line 414
    .line 415
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 416
    .line 417
    .line 418
    move-result-object p1

    .line 419
    :goto_2
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 420
    .line 421
    .line 422
    move-result v5

    .line 423
    if-eqz v5, :cond_a

    .line 424
    .line 425
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v5

    .line 429
    check-cast v5, Lsgw;

    .line 430
    .line 431
    iget-object v6, v5, Lsgw;->c:Ljava/lang/String;

    .line 432
    .line 433
    invoke-interface {v0, v6, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 434
    .line 435
    .line 436
    goto :goto_2

    .line 437
    :cond_a
    sget-object p1, Lsgx;->a:Lsgx;

    .line 438
    .line 439
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 440
    .line 441
    .line 442
    move-result-object p1

    .line 443
    :goto_3
    iget-object v5, p0, Ljan;->b:Ljava/lang/Object;

    .line 444
    .line 445
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 446
    .line 447
    .line 448
    move-result v6

    .line 449
    if-ge v1, v6, :cond_10

    .line 450
    .line 451
    invoke-interface {v5, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    move-result-object v5

    .line 455
    check-cast v5, Laawg;

    .line 456
    .line 457
    invoke-virtual {v5}, Laawg;->w()Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v5

    .line 461
    invoke-interface {v0, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 462
    .line 463
    .line 464
    move-result-object v6

    .line 465
    check-cast v6, Lsgw;

    .line 466
    .line 467
    if-eqz v6, :cond_b

    .line 468
    .line 469
    invoke-virtual {v6}, Laaxe;->q()Laawz;

    .line 470
    .line 471
    .line 472
    move-result-object v5

    .line 473
    goto :goto_4

    .line 474
    :cond_b
    sget-object v6, Lsgw;->a:Lsgw;

    .line 475
    .line 476
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 477
    .line 478
    .line 479
    move-result-object v6

    .line 480
    invoke-virtual {v6}, Laawz;->O()V

    .line 481
    .line 482
    .line 483
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 484
    .line 485
    check-cast v7, Lsgw;

    .line 486
    .line 487
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 488
    .line 489
    .line 490
    iget v8, v7, Lsgw;->b:I

    .line 491
    .line 492
    or-int/2addr v8, v3

    .line 493
    iput v8, v7, Lsgw;->b:I

    .line 494
    .line 495
    iput-object v5, v7, Lsgw;->c:Ljava/lang/String;

    .line 496
    .line 497
    move-object v5, v6

    .line 498
    :goto_4
    iget-object v6, p0, Ljan;->d:Ljava/lang/Object;

    .line 499
    .line 500
    invoke-static {}, Labak;->d()Laazg;

    .line 501
    .line 502
    .line 503
    move-result-object v7

    .line 504
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 505
    .line 506
    .line 507
    move-result v8

    .line 508
    if-nez v8, :cond_c

    .line 509
    .line 510
    invoke-interface {v6, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    move-result-object v6

    .line 514
    check-cast v6, Laawg;

    .line 515
    .line 516
    invoke-virtual {v6}, Laawg;->w()Ljava/lang/String;

    .line 517
    .line 518
    .line 519
    move-result-object v6

    .line 520
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 521
    .line 522
    .line 523
    move-result v8

    .line 524
    if-nez v8, :cond_c

    .line 525
    .line 526
    invoke-virtual {v5}, Laawz;->O()V

    .line 527
    .line 528
    .line 529
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 530
    .line 531
    check-cast v8, Lsgw;

    .line 532
    .line 533
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    iget v9, v8, Lsgw;->b:I

    .line 537
    .line 538
    or-int/lit8 v9, v9, 0x8

    .line 539
    .line 540
    iput v9, v8, Lsgw;->b:I

    .line 541
    .line 542
    iput-object v6, v8, Lsgw;->f:Ljava/lang/String;

    .line 543
    .line 544
    invoke-virtual {v5}, Laawz;->O()V

    .line 545
    .line 546
    .line 547
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 548
    .line 549
    check-cast v6, Lsgw;

    .line 550
    .line 551
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 552
    .line 553
    .line 554
    iput-object v7, v6, Lsgw;->g:Laazg;

    .line 555
    .line 556
    iget v8, v6, Lsgw;->b:I

    .line 557
    .line 558
    or-int/lit8 v8, v8, 0x10

    .line 559
    .line 560
    iput v8, v6, Lsgw;->b:I

    .line 561
    .line 562
    :cond_c
    iget-object v6, p0, Ljan;->a:Ljava/lang/Object;

    .line 563
    .line 564
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 565
    .line 566
    .line 567
    move-result v8

    .line 568
    if-nez v8, :cond_d

    .line 569
    .line 570
    invoke-interface {v6, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 571
    .line 572
    .line 573
    move-result-object v6

    .line 574
    check-cast v6, Laawg;

    .line 575
    .line 576
    invoke-virtual {v6}, Laawg;->w()Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object v6

    .line 580
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 581
    .line 582
    .line 583
    move-result v8

    .line 584
    if-nez v8, :cond_d

    .line 585
    .line 586
    invoke-virtual {v5}, Laawz;->O()V

    .line 587
    .line 588
    .line 589
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 590
    .line 591
    check-cast v8, Lsgw;

    .line 592
    .line 593
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 594
    .line 595
    .line 596
    iget v9, v8, Lsgw;->b:I

    .line 597
    .line 598
    or-int/2addr v9, v4

    .line 599
    iput v9, v8, Lsgw;->b:I

    .line 600
    .line 601
    iput-object v6, v8, Lsgw;->d:Ljava/lang/String;

    .line 602
    .line 603
    invoke-virtual {v5}, Laawz;->O()V

    .line 604
    .line 605
    .line 606
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 607
    .line 608
    check-cast v6, Lsgw;

    .line 609
    .line 610
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 611
    .line 612
    .line 613
    iput-object v7, v6, Lsgw;->e:Laazg;

    .line 614
    .line 615
    iget v8, v6, Lsgw;->b:I

    .line 616
    .line 617
    or-int/2addr v8, v2

    .line 618
    iput v8, v6, Lsgw;->b:I

    .line 619
    .line 620
    :cond_d
    iget-object v6, p0, Ljan;->c:Ljava/lang/Object;

    .line 621
    .line 622
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 623
    .line 624
    .line 625
    move-result v8

    .line 626
    if-nez v8, :cond_e

    .line 627
    .line 628
    invoke-interface {v6, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    move-result-object v6

    .line 632
    check-cast v6, Laawg;

    .line 633
    .line 634
    invoke-virtual {v6}, Laawg;->w()Ljava/lang/String;

    .line 635
    .line 636
    .line 637
    move-result-object v6

    .line 638
    invoke-virtual {v6}, Ljava/lang/String;->isEmpty()Z

    .line 639
    .line 640
    .line 641
    move-result v8

    .line 642
    if-nez v8, :cond_e

    .line 643
    .line 644
    invoke-virtual {v5}, Laawz;->O()V

    .line 645
    .line 646
    .line 647
    iget-object v8, v5, Laawz;->b:Laaxe;

    .line 648
    .line 649
    check-cast v8, Lsgw;

    .line 650
    .line 651
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 652
    .line 653
    .line 654
    iget v9, v8, Lsgw;->b:I

    .line 655
    .line 656
    or-int/lit8 v9, v9, 0x20

    .line 657
    .line 658
    iput v9, v8, Lsgw;->b:I

    .line 659
    .line 660
    iput-object v6, v8, Lsgw;->h:Ljava/lang/String;

    .line 661
    .line 662
    invoke-virtual {v5}, Laawz;->O()V

    .line 663
    .line 664
    .line 665
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 666
    .line 667
    check-cast v6, Lsgw;

    .line 668
    .line 669
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 670
    .line 671
    .line 672
    iput-object v7, v6, Lsgw;->i:Laazg;

    .line 673
    .line 674
    iget v7, v6, Lsgw;->b:I

    .line 675
    .line 676
    or-int/lit8 v7, v7, 0x40

    .line 677
    .line 678
    iput v7, v6, Lsgw;->b:I

    .line 679
    .line 680
    :cond_e
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 681
    .line 682
    .line 683
    move-result-object v5

    .line 684
    check-cast v5, Lsgw;

    .line 685
    .line 686
    invoke-virtual {p1}, Laawz;->O()V

    .line 687
    .line 688
    .line 689
    iget-object v6, p1, Laawz;->b:Laaxe;

    .line 690
    .line 691
    check-cast v6, Lsgx;

    .line 692
    .line 693
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 694
    .line 695
    .line 696
    iget-object v7, v6, Lsgx;->b:Laaxu;

    .line 697
    .line 698
    invoke-interface {v7}, Laaxu;->c()Z

    .line 699
    .line 700
    .line 701
    move-result v8

    .line 702
    if-nez v8, :cond_f

    .line 703
    .line 704
    invoke-static {v7}, Laaxe;->E(Laaxu;)Laaxu;

    .line 705
    .line 706
    .line 707
    move-result-object v7

    .line 708
    iput-object v7, v6, Lsgx;->b:Laaxu;

    .line 709
    .line 710
    :cond_f
    iget-object v6, v6, Lsgx;->b:Laaxu;

    .line 711
    .line 712
    invoke-interface {v6, v5}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 713
    .line 714
    .line 715
    add-int/lit8 v1, v1, 0x1

    .line 716
    .line 717
    goto/16 :goto_3

    .line 718
    .line 719
    :cond_10
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 720
    .line 721
    .line 722
    move-result-object p0

    .line 723
    move-object v5, p0

    .line 724
    check-cast v5, Lsgx;

    .line 725
    .line 726
    return-object v5

    .line 727
    :cond_11
    check-cast p1, Ltwi;

    .line 728
    .line 729
    iget-object p1, p0, Ljan;->b:Ljava/lang/Object;

    .line 730
    .line 731
    iget-object v0, p0, Ljan;->a:Ljava/lang/Object;

    .line 732
    .line 733
    iget-object v1, p0, Ljan;->c:Ljava/lang/Object;

    .line 734
    .line 735
    iget-object p0, p0, Ljan;->d:Ljava/lang/Object;

    .line 736
    .line 737
    move-object v2, p0

    .line 738
    check-cast v2, Lugp;

    .line 739
    .line 740
    iget-object v7, v2, Lugp;->c:[B

    .line 741
    .line 742
    iget-boolean v8, v2, Lugp;->b:Z

    .line 743
    .line 744
    sget-object v2, Lgaf;->a:Lxhg;

    .line 745
    .line 746
    check-cast p1, Lfyv;

    .line 747
    .line 748
    invoke-virtual {p1}, Lfyv;->g()Ljava/util/Collection;

    .line 749
    .line 750
    .line 751
    move-result-object v3

    .line 752
    check-cast p0, Luhw;

    .line 753
    .line 754
    invoke-virtual {p0}, Luhw;->d()Lwyx;

    .line 755
    .line 756
    .line 757
    move-result-object v4

    .line 758
    move-object v6, v1

    .line 759
    check-cast v6, Lxaf;

    .line 760
    .line 761
    move-object v5, v0

    .line 762
    check-cast v5, Lxaf;

    .line 763
    .line 764
    invoke-static/range {v3 .. v8}, Lgaf;->d(Ljava/util/Collection;Ljava/util/Collection;Lxaf;Lxaf;[BZ)Luiu;

    .line 765
    .line 766
    .line 767
    move-result-object v5

    .line 768
    return-object v5

    .line 769
    :cond_12
    check-cast p1, Lwrk;

    .line 770
    .line 771
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 772
    .line 773
    .line 774
    move-result v0

    .line 775
    if-nez v0, :cond_13

    .line 776
    .line 777
    sget-object v5, Lxed;->a:Lwyx;

    .line 778
    .line 779
    return-object v5

    .line 780
    :cond_13
    iget-object v0, p0, Ljan;->c:Ljava/lang/Object;

    .line 781
    .line 782
    iget-object v4, p0, Ljan;->b:Ljava/lang/Object;

    .line 783
    .line 784
    invoke-static {}, Lphf;->g()Ljava/util/Locale;

    .line 785
    .line 786
    .line 787
    move-result-object v5

    .line 788
    check-cast v0, Ljava/lang/String;

    .line 789
    .line 790
    invoke-interface {v4, v0, v5}, Lgmx;->b(Ljava/lang/String;Ljava/util/Locale;)Lgnd;

    .line 791
    .line 792
    .line 793
    move-result-object v0

    .line 794
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 795
    .line 796
    .line 797
    move-result-object p1

    .line 798
    check-cast p1, Lxaf;

    .line 799
    .line 800
    iget-object v4, v0, Lgnd;->b:Laaxu;

    .line 801
    .line 802
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 803
    .line 804
    .line 805
    move-result v4

    .line 806
    if-eqz v4, :cond_14

    .line 807
    .line 808
    sget-object v5, Lxed;->a:Lwyx;

    .line 809
    .line 810
    return-object v5

    .line 811
    :cond_14
    iget-object v4, p0, Ljan;->d:Ljava/lang/Object;

    .line 812
    .line 813
    iget-object p0, p0, Ljan;->a:Ljava/lang/Object;

    .line 814
    .line 815
    iget-object v0, v0, Lgnd;->b:Laaxu;

    .line 816
    .line 817
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 818
    .line 819
    .line 820
    move-result-object v0

    .line 821
    new-instance v5, Ljam;

    .line 822
    .line 823
    invoke-direct {v5, p0, p1, v1}, Ljam;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 824
    .line 825
    .line 826
    invoke-interface {v0, v5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 827
    .line 828
    .line 829
    move-result-object p1

    .line 830
    new-instance v0, Lipi;

    .line 831
    .line 832
    invoke-direct {v0, v2}, Lipi;-><init>(I)V

    .line 833
    .line 834
    .line 835
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 836
    .line 837
    .line 838
    move-result-object p1

    .line 839
    new-instance v0, Lfcm;

    .line 840
    .line 841
    const/16 v5, 0xc

    .line 842
    .line 843
    invoke-direct {v0, v5}, Lfcm;-><init>(I)V

    .line 844
    .line 845
    .line 846
    invoke-static {v0}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 847
    .line 848
    .line 849
    move-result-object v0

    .line 850
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 851
    .line 852
    .line 853
    move-result-object p1

    .line 854
    check-cast p1, Ljava/util/List;

    .line 855
    .line 856
    new-instance v0, Lgbz;

    .line 857
    .line 858
    invoke-direct {v0, v2}, Lgbz;-><init>(I)V

    .line 859
    .line 860
    .line 861
    invoke-static {v0}, Lj$/util/Comparator$-CC;->comparingInt(Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;

    .line 862
    .line 863
    .line 864
    move-result-object v0

    .line 865
    invoke-static {v0}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 866
    .line 867
    .line 868
    move-result-object v0

    .line 869
    invoke-static {p1, v0}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 870
    .line 871
    .line 872
    new-instance v0, Lwys;

    .line 873
    .line 874
    invoke-direct {v0, v2}, Lwym;-><init>(I)V

    .line 875
    .line 876
    .line 877
    new-instance v5, Ljava/util/LinkedHashSet;

    .line 878
    .line 879
    invoke-direct {v5}, Ljava/util/LinkedHashSet;-><init>()V

    .line 880
    .line 881
    .line 882
    :goto_5
    move-object v6, v4

    .line 883
    check-cast v6, Ljal;

    .line 884
    .line 885
    iget v6, v6, Ljal;->b:I

    .line 886
    .line 887
    invoke-virtual {v5}, Ljava/util/LinkedHashSet;->size()I

    .line 888
    .line 889
    .line 890
    move-result v7

    .line 891
    if-ge v7, v6, :cond_19

    .line 892
    .line 893
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 894
    .line 895
    .line 896
    move-result v7

    .line 897
    if-ge v3, v7, :cond_19

    .line 898
    .line 899
    move v7, v1

    .line 900
    :goto_6
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 901
    .line 902
    .line 903
    move-result v8

    .line 904
    sub-int/2addr v8, v3

    .line 905
    if-ge v7, v8, :cond_18

    .line 906
    .line 907
    add-int v8, v7, v3

    .line 908
    .line 909
    invoke-interface {p1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 910
    .line 911
    .line 912
    move-result-object v9

    .line 913
    check-cast v9, Lgnc;

    .line 914
    .line 915
    iget-object v9, v9, Lgnc;->b:Laaxu;

    .line 916
    .line 917
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 918
    .line 919
    .line 920
    move-result-object v9

    .line 921
    :goto_7
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 922
    .line 923
    .line 924
    move-result v10

    .line 925
    if-eqz v10, :cond_17

    .line 926
    .line 927
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 928
    .line 929
    .line 930
    move-result-object v10

    .line 931
    check-cast v10, Ljava/lang/String;

    .line 932
    .line 933
    invoke-interface {p1, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 934
    .line 935
    .line 936
    move-result-object v11

    .line 937
    check-cast v11, Lgnc;

    .line 938
    .line 939
    iget-object v11, v11, Lgnc;->b:Laaxu;

    .line 940
    .line 941
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 942
    .line 943
    .line 944
    move-result-object v11

    .line 945
    :goto_8
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 946
    .line 947
    .line 948
    move-result v12

    .line 949
    if-eqz v12, :cond_16

    .line 950
    .line 951
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 952
    .line 953
    .line 954
    move-result-object v12

    .line 955
    check-cast v12, Ljava/lang/String;

    .line 956
    .line 957
    move-object v13, p0

    .line 958
    check-cast v13, Ljao;

    .line 959
    .line 960
    invoke-virtual {v13, v10, v12, v5}, Ljao;->b(Ljava/lang/String;Ljava/lang/String;Ljava/util/Set;)Lwrk;

    .line 961
    .line 962
    .line 963
    move-result-object v12

    .line 964
    invoke-virtual {v12}, Lwrk;->f()Z

    .line 965
    .line 966
    .line 967
    move-result v13

    .line 968
    if-eqz v13, :cond_15

    .line 969
    .line 970
    invoke-virtual {v12}, Lwrk;->b()Ljava/lang/Object;

    .line 971
    .line 972
    .line 973
    move-result-object v12

    .line 974
    invoke-virtual {v5, v12}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 975
    .line 976
    .line 977
    invoke-virtual {v5}, Ljava/util/LinkedHashSet;->size()I

    .line 978
    .line 979
    .line 980
    move-result v12

    .line 981
    if-lt v12, v6, :cond_15

    .line 982
    .line 983
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 984
    .line 985
    .line 986
    move-result-object p0

    .line 987
    goto :goto_9

    .line 988
    :cond_15
    goto :goto_8

    .line 989
    :cond_16
    goto :goto_7

    .line 990
    :cond_17
    add-int/lit8 v7, v7, 0x1

    .line 991
    .line 992
    goto :goto_6

    .line 993
    :cond_18
    add-int/lit8 v3, v3, 0x1

    .line 994
    .line 995
    goto :goto_5

    .line 996
    :cond_19
    invoke-static {v5}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 997
    .line 998
    .line 999
    move-result-object p0

    .line 1000
    :goto_9
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1001
    .line 1002
    .line 1003
    move-result-object p1

    .line 1004
    new-instance v1, Ljae;

    .line 1005
    .line 1006
    invoke-direct {v1, v2}, Ljae;-><init>(I)V

    .line 1007
    .line 1008
    .line 1009
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1010
    .line 1011
    .line 1012
    move-result-object p1

    .line 1013
    invoke-interface {p1}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 1014
    .line 1015
    .line 1016
    move-result-object p1

    .line 1017
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1018
    .line 1019
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1020
    .line 1021
    .line 1022
    move-result-object p1

    .line 1023
    check-cast p1, Lwyx;

    .line 1024
    .line 1025
    sget-object v1, Lntm;->f:Lntm;

    .line 1026
    .line 1027
    invoke-static {p0, v1}, Lqua;->o(Lwyx;Lntm;)Lwyx;

    .line 1028
    .line 1029
    .line 1030
    move-result-object p0

    .line 1031
    invoke-virtual {v0, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 1032
    .line 1033
    .line 1034
    sget-object p0, Lntm;->b:Lntm;

    .line 1035
    .line 1036
    invoke-static {p1, p0}, Lqua;->o(Lwyx;Lntm;)Lwyx;

    .line 1037
    .line 1038
    .line 1039
    move-result-object p0

    .line 1040
    invoke-virtual {v0, p0}, Lwys;->j(Ljava/lang/Iterable;)V

    .line 1041
    .line 1042
    .line 1043
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 1044
    .line 1045
    .line 1046
    move-result-object v5

    .line 1047
    return-object v5
.end method
