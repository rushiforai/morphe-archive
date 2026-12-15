.class public final synthetic Losx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    check-cast p1, Labhg;

    .line 2
    .line 3
    sget-object p0, Losz;->a:Lxhg;

    .line 4
    .line 5
    iget p0, p1, Labhg;->c:I

    .line 6
    .line 7
    const-string v0, "generateResponseInternal"

    .line 8
    .line 9
    const-string v1, "com/google/android/libraries/inputmethod/genai/GenAiPrivateInferenceAstreaHandler"

    .line 10
    .line 11
    const-string v2, "GenAiPrivateInferenceAstreaHandler.java"

    .line 12
    .line 13
    const/4 v3, 0x3

    .line 14
    if-ne p0, v3, :cond_11

    .line 15
    .line 16
    if-ne p0, v3, :cond_0

    .line 17
    .line 18
    iget-object p0, p1, Labhg;->d:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Labhb;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    sget-object p0, Labhb;->a:Labhb;

    .line 24
    .line 25
    :goto_0
    iget p1, p0, Labhb;->b:I

    .line 26
    .line 27
    const/4 v4, 0x4

    .line 28
    and-int/2addr p1, v4

    .line 29
    if-eqz p1, :cond_2

    .line 30
    .line 31
    iget-object p1, p0, Labhb;->d:Labha;

    .line 32
    .line 33
    if-nez p1, :cond_1

    .line 34
    .line 35
    sget-object p1, Labha;->a:Labha;

    .line 36
    .line 37
    :cond_1
    iget v5, p1, Labha;->b:I

    .line 38
    .line 39
    iget p1, p1, Labha;->c:I

    .line 40
    .line 41
    sget-object v6, Losz;->b:Locc;

    .line 42
    .line 43
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v7

    .line 51
    const-string v8, "Token usage: prompt=%d, thoughts=%d"

    .line 52
    .line 53
    invoke-virtual {v6, v8, v5, v7}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    if-lez p1, :cond_2

    .line 57
    .line 58
    sget-object p1, Lotb;->a:Lj$/time/Duration;

    .line 59
    .line 60
    :cond_2
    iget-object p1, p0, Labhb;->c:Laaxu;

    .line 61
    .line 62
    invoke-interface {p1}, Laaxu;->size()I

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    if-nez p1, :cond_3

    .line 67
    .line 68
    sget-object p0, Losz;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lxhd;

    .line 75
    .line 76
    const/16 p1, 0x150

    .line 77
    .line 78
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lxhd;

    .line 83
    .line 84
    const-string p1, "GenerateContentResponse has no contents"

    .line 85
    .line 86
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    sget-object p0, Losz;->b:Locc;

    .line 90
    .line 91
    const-string p1, "Response has no candidates"

    .line 92
    .line 93
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    sget-object p0, Lovw;->b:Lovw;

    .line 97
    .line 98
    invoke-static {p0}, Losz;->i(Lovw;)Lwyx;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    return-object p0

    .line 103
    :cond_3
    new-instance p1, Lwys;

    .line 104
    .line 105
    invoke-direct {p1, v4}, Lwym;-><init>(I)V

    .line 106
    .line 107
    .line 108
    iget-object p0, p0, Labhb;->c:Laaxu;

    .line 109
    .line 110
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    const/4 v0, 0x0

    .line 115
    move v1, v0

    .line 116
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 117
    .line 118
    .line 119
    move-result v2

    .line 120
    if-eqz v2, :cond_f

    .line 121
    .line 122
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v2

    .line 126
    check-cast v2, Labgp;

    .line 127
    .line 128
    iget v5, v2, Labgp;->e:I

    .line 129
    .line 130
    invoke-static {v5}, La;->aA(I)I

    .line 131
    .line 132
    .line 133
    move-result v5

    .line 134
    const/4 v6, 0x1

    .line 135
    if-nez v5, :cond_4

    .line 136
    .line 137
    move v5, v6

    .line 138
    :cond_4
    add-int/lit8 v5, v5, -0x2

    .line 139
    .line 140
    const/4 v7, 0x2

    .line 141
    if-eq v5, v7, :cond_d

    .line 142
    .line 143
    if-eq v5, v3, :cond_d

    .line 144
    .line 145
    if-eq v5, v4, :cond_d

    .line 146
    .line 147
    iget-object v5, v2, Labgp;->d:Labgs;

    .line 148
    .line 149
    if-nez v5, :cond_5

    .line 150
    .line 151
    sget-object v5, Labgs;->a:Labgs;

    .line 152
    .line 153
    :cond_5
    iget-object v7, v5, Labgs;->d:Laaxu;

    .line 154
    .line 155
    invoke-interface {v7}, Laaxu;->size()I

    .line 156
    .line 157
    .line 158
    move-result v7

    .line 159
    if-eqz v7, :cond_e

    .line 160
    .line 161
    new-instance v7, Ljava/lang/StringBuilder;

    .line 162
    .line 163
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 164
    .line 165
    .line 166
    iget-object v8, v5, Labgs;->d:Laaxu;

    .line 167
    .line 168
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 169
    .line 170
    .line 171
    move-result-object v8

    .line 172
    :goto_2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 173
    .line 174
    .line 175
    move-result v9

    .line 176
    if-eqz v9, :cond_8

    .line 177
    .line 178
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v9

    .line 182
    check-cast v9, Labhe;

    .line 183
    .line 184
    iget-boolean v10, v9, Labhe;->d:Z

    .line 185
    .line 186
    if-nez v10, :cond_7

    .line 187
    .line 188
    iget-boolean v10, v9, Labhe;->e:Z

    .line 189
    .line 190
    if-nez v10, :cond_7

    .line 191
    .line 192
    iget v10, v9, Labhe;->b:I

    .line 193
    .line 194
    if-ne v10, v6, :cond_7

    .line 195
    .line 196
    if-ne v10, v6, :cond_6

    .line 197
    .line 198
    iget-object v9, v9, Labhe;->c:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast v9, Ljava/lang/String;

    .line 201
    .line 202
    goto :goto_3

    .line 203
    :cond_6
    const-string v9, ""

    .line 204
    .line 205
    :goto_3
    invoke-virtual {v7, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 206
    .line 207
    .line 208
    :cond_7
    goto :goto_2

    .line 209
    :cond_8
    iget v6, v2, Labgp;->c:I

    .line 210
    .line 211
    iget v6, v2, Labgp;->e:I

    .line 212
    .line 213
    iget-object v5, v5, Labgs;->d:Laaxu;

    .line 214
    .line 215
    invoke-interface {v5}, Laaxu;->size()I

    .line 216
    .line 217
    .line 218
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->length()I

    .line 219
    .line 220
    .line 221
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->length()I

    .line 222
    .line 223
    .line 224
    move-result v5

    .line 225
    if-lez v5, :cond_e

    .line 226
    .line 227
    invoke-static {}, Lovv;->a()Lovt;

    .line 228
    .line 229
    .line 230
    move-result-object v5

    .line 231
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 232
    .line 233
    .line 234
    move-result-object v6

    .line 235
    invoke-virtual {v5, v6}, Lovt;->i(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    add-int/lit8 v6, v1, 0x1

    .line 239
    .line 240
    invoke-virtual {v5, v1}, Lovt;->d(I)V

    .line 241
    .line 242
    .line 243
    const-wide/16 v7, 0x0

    .line 244
    .line 245
    invoke-virtual {v5, v7, v8}, Lovt;->g(D)V

    .line 246
    .line 247
    .line 248
    const-string v1, "unknown"

    .line 249
    .line 250
    invoke-virtual {v5, v1}, Lovt;->h(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    sget-object v1, Lovr;->d:Lovr;

    .line 254
    .line 255
    invoke-virtual {v5, v1}, Lovt;->b(Lovr;)V

    .line 256
    .line 257
    .line 258
    iget v1, v2, Labgp;->b:I

    .line 259
    .line 260
    and-int/lit8 v1, v1, 0x8

    .line 261
    .line 262
    if-eqz v1, :cond_c

    .line 263
    .line 264
    iget-object v1, v2, Labgp;->f:Labgq;

    .line 265
    .line 266
    if-nez v1, :cond_9

    .line 267
    .line 268
    sget-object v1, Labgq;->a:Labgq;

    .line 269
    .line 270
    :cond_9
    iget-object v1, v1, Labgq;->b:Laaxu;

    .line 271
    .line 272
    invoke-interface {v1}, Laaxu;->size()I

    .line 273
    .line 274
    .line 275
    move-result v1

    .line 276
    if-eqz v1, :cond_c

    .line 277
    .line 278
    new-instance v1, Lwys;

    .line 279
    .line 280
    invoke-direct {v1, v4}, Lwym;-><init>(I)V

    .line 281
    .line 282
    .line 283
    iget-object v2, v2, Labgp;->f:Labgq;

    .line 284
    .line 285
    if-nez v2, :cond_a

    .line 286
    .line 287
    sget-object v2, Labgq;->a:Labgq;

    .line 288
    .line 289
    :cond_a
    iget-object v2, v2, Labgq;->b:Laaxu;

    .line 290
    .line 291
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 296
    .line 297
    .line 298
    move-result v7

    .line 299
    if-eqz v7, :cond_b

    .line 300
    .line 301
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 302
    .line 303
    .line 304
    move-result-object v7

    .line 305
    check-cast v7, Labgr;

    .line 306
    .line 307
    iget-object v8, v7, Labgr;->d:Ljava/lang/String;

    .line 308
    .line 309
    iget v9, v7, Labgr;->b:I

    .line 310
    .line 311
    iget v10, v7, Labgr;->c:I

    .line 312
    .line 313
    iget-object v7, v7, Labgr;->e:Ljava/lang/String;

    .line 314
    .line 315
    new-instance v11, Lots;

    .line 316
    .line 317
    invoke-direct {v11, v9, v10, v8, v7}, Lots;-><init>(IILjava/lang/String;Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    invoke-virtual {v1, v11}, Lwys;->h(Ljava/lang/Object;)V

    .line 321
    .line 322
    .line 323
    goto :goto_4

    .line 324
    :cond_b
    new-instance v2, Lott;

    .line 325
    .line 326
    invoke-virtual {v1}, Lwys;->g()Lwyx;

    .line 327
    .line 328
    .line 329
    move-result-object v1

    .line 330
    invoke-direct {v2, v1}, Lott;-><init>(Lwyx;)V

    .line 331
    .line 332
    .line 333
    invoke-virtual {v5, v2}, Lovt;->j(Lott;)V

    .line 334
    .line 335
    .line 336
    :cond_c
    invoke-virtual {v5}, Lovt;->a()Lovv;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    invoke-virtual {p1, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 341
    .line 342
    .line 343
    move v1, v6

    .line 344
    goto :goto_5

    .line 345
    :cond_d
    sget-object v0, Losz;->b:Locc;

    .line 346
    .line 347
    const-string v2, "Candidate blocked by safety"

    .line 348
    .line 349
    invoke-virtual {v0, v2}, Locc;->a(Ljava/lang/String;)V

    .line 350
    .line 351
    .line 352
    sget-object v0, Lotb;->a:Lj$/time/Duration;

    .line 353
    .line 354
    move v0, v6

    .line 355
    :cond_e
    :goto_5
    goto/16 :goto_1

    .line 356
    .line 357
    :cond_f
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 362
    .line 363
    .line 364
    move-result p1

    .line 365
    if-eqz p1, :cond_12

    .line 366
    .line 367
    if-eqz v0, :cond_10

    .line 368
    .line 369
    sget-object p0, Lovw;->h:Lovw;

    .line 370
    .line 371
    invoke-static {p0}, Losz;->i(Lovw;)Lwyx;

    .line 372
    .line 373
    .line 374
    move-result-object p0

    .line 375
    goto :goto_6

    .line 376
    :cond_10
    sget-object p0, Lovw;->b:Lovw;

    .line 377
    .line 378
    invoke-static {p0}, Losz;->i(Lovw;)Lwyx;

    .line 379
    .line 380
    .line 381
    move-result-object p0

    .line 382
    goto :goto_6

    .line 383
    :cond_11
    sget-object p0, Losz;->a:Lxhg;

    .line 384
    .line 385
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 386
    .line 387
    .line 388
    move-result-object p0

    .line 389
    check-cast p0, Lxhd;

    .line 390
    .line 391
    const/16 p1, 0x13b

    .line 392
    .line 393
    invoke-interface {p0, v1, v0, p1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 394
    .line 395
    .line 396
    move-result-object p0

    .line 397
    check-cast p0, Lxhd;

    .line 398
    .line 399
    const-string p1, "PrivateArateaResponse has no GenerateContentResponse"

    .line 400
    .line 401
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 402
    .line 403
    .line 404
    sget-object p0, Losz;->b:Locc;

    .line 405
    .line 406
    const-string p1, "Response has no GenerateContentResponse"

    .line 407
    .line 408
    invoke-virtual {p0, p1}, Locc;->a(Ljava/lang/String;)V

    .line 409
    .line 410
    .line 411
    sget-object p0, Lxed;->a:Lwyx;

    .line 412
    .line 413
    :cond_12
    :goto_6
    return-object p0
.end method
