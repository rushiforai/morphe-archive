.class public final synthetic Lphi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lphj;

.field public final synthetic b:Lpho;

.field public final synthetic c:Ljava/lang/String;

.field public final synthetic d:Ljava/util/List;

.field public final synthetic e:Lwze;

.field public final synthetic f:Z

.field public final synthetic g:Lysr;


# direct methods
.method public synthetic constructor <init>(Lphj;Lpho;Ljava/lang/String;Ljava/util/List;Lwze;ZLysr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lphi;->a:Lphj;

    .line 5
    .line 6
    iput-object p2, p0, Lphi;->b:Lpho;

    .line 7
    .line 8
    iput-object p3, p0, Lphi;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-object p4, p0, Lphi;->d:Ljava/util/List;

    .line 11
    .line 12
    iput-object p5, p0, Lphi;->e:Lwze;

    .line 13
    .line 14
    iput-boolean p6, p0, Lphi;->f:Z

    .line 15
    .line 16
    iput-object p7, p0, Lphi;->g:Lysr;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lphi;->e:Lwze;

    .line 4
    .line 5
    iget-object v2, v0, Lphi;->d:Ljava/util/List;

    .line 6
    .line 7
    iget-object v3, v0, Lphi;->c:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v4, v0, Lphi;->a:Lphj;

    .line 10
    .line 11
    move-object/from16 v5, p1

    .line 12
    .line 13
    check-cast v5, Lpho;

    .line 14
    .line 15
    iget-object v6, v0, Lphi;->b:Lpho;

    .line 16
    .line 17
    invoke-interface {v6}, Lpho;->E()Z

    .line 18
    .line 19
    .line 20
    move-result v7

    .line 21
    const-string v9, "ImeDef$Companion.loadImeDef"

    .line 22
    .line 23
    const-string v10, "context"

    .line 24
    .line 25
    const-string v11, "ImeDef.loadImeDef"

    .line 26
    .line 27
    if-nez v7, :cond_4

    .line 28
    .line 29
    if-eqz v5, :cond_4

    .line 30
    .line 31
    iget-object v7, v4, Lphj;->b:Landroid/content/Context;

    .line 32
    .line 33
    iget-object v12, v4, Lphj;->e:Lqev;

    .line 34
    .line 35
    invoke-interface {v5}, Lpho;->b()Lysr;

    .line 36
    .line 37
    .line 38
    move-result-object v13

    .line 39
    sget-object v14, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 40
    .line 41
    invoke-static {v11}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    check-cast v12, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 45
    .line 46
    iget v12, v12, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;->a:I

    .line 47
    .line 48
    :try_start_0
    invoke-static {v9}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 49
    .line 50
    .line 51
    if-nez v7, :cond_0

    .line 52
    .line 53
    :try_start_1
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    :cond_0
    new-instance v14, Lqer;

    .line 57
    .line 58
    invoke-direct {v14}, Lqer;-><init>()V

    .line 59
    .line 60
    .line 61
    iput-object v13, v14, Lqer;->B:Lysr;

    .line 62
    .line 63
    invoke-virtual {v14, v7, v12}, Lqer;->f(Landroid/content/Context;I)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v14, v3}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 67
    .line 68
    .line 69
    move-result-object v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 70
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 71
    .line 72
    .line 73
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 74
    .line 75
    .line 76
    invoke-interface {v5}, Lpho;->g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 77
    .line 78
    .line 79
    move-result-object v12

    .line 80
    iget-object v13, v12, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 81
    .line 82
    sget-object v14, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->a:Lxhg;

    .line 83
    .line 84
    if-nez v13, :cond_1

    .line 85
    .line 86
    const-string v14, "def"

    .line 87
    .line 88
    invoke-static {v14}, Lacyo;->i(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    :cond_1
    new-instance v14, Lqfz;

    .line 92
    .line 93
    invoke-direct {v14, v13}, Lqfz;-><init>(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)V

    .line 94
    .line 95
    .line 96
    iget-object v13, v4, Lphj;->h:Ljava/util/List;

    .line 97
    .line 98
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 99
    .line 100
    .line 101
    move-result-object v13

    .line 102
    :goto_0
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 103
    .line 104
    .line 105
    move-result v15

    .line 106
    if-eqz v15, :cond_3

    .line 107
    .line 108
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v15

    .line 112
    check-cast v15, Lqge;

    .line 113
    .line 114
    iget-object v8, v7, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 115
    .line 116
    invoke-virtual {v8, v15}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->b(Lqge;)Ljava/util/List;

    .line 117
    .line 118
    .line 119
    move-result-object v8

    .line 120
    if-eqz v8, :cond_2

    .line 121
    .line 122
    invoke-virtual {v14, v15, v8}, Lqfz;->c(Lqge;Ljava/util/List;)V

    .line 123
    .line 124
    .line 125
    :cond_2
    goto :goto_0

    .line 126
    :cond_3
    iget-object v8, v14, Lqfz;->m:Lqgn;

    .line 127
    .line 128
    iget-object v13, v7, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 129
    .line 130
    iget-object v13, v13, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->o:Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 131
    .line 132
    iget-object v13, v13, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;->a:Lwyx;

    .line 133
    .line 134
    invoke-virtual {v8, v13}, Lqgn;->b(Ljava/util/List;)V

    .line 135
    .line 136
    .line 137
    invoke-static {v7}, Lqev;->d(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Lqer;

    .line 138
    .line 139
    .line 140
    move-result-object v7

    .line 141
    iget-boolean v8, v12, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->k:Z

    .line 142
    .line 143
    iput-boolean v8, v7, Lqer;->h:Z

    .line 144
    .line 145
    new-instance v8, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 146
    .line 147
    invoke-direct {v8, v14}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;-><init>(Lqfz;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v7, v8}, Lqer;->j(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)V

    .line 151
    .line 152
    .line 153
    iget-object v8, v12, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->x:Lwze;

    .line 154
    .line 155
    invoke-virtual {v7, v8}, Lqer;->c(Ljava/util/Map;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v7, v1}, Lqer;->c(Ljava/util/Map;)V

    .line 159
    .line 160
    .line 161
    const/4 v8, 0x0

    .line 162
    invoke-virtual {v7, v8}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 163
    .line 164
    .line 165
    move-result-object v7

    .line 166
    invoke-interface {v2, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    goto :goto_1

    .line 170
    :catchall_0
    move-exception v0

    .line 171
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 172
    .line 173
    .line 174
    throw v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 175
    :catchall_1
    move-exception v0

    .line 176
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 177
    .line 178
    .line 179
    throw v0

    .line 180
    :cond_4
    :goto_1
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 181
    .line 182
    .line 183
    move-result-object v7

    .line 184
    invoke-static {v7}, Lphj;->a(Lskw;)V

    .line 185
    .line 186
    .line 187
    if-eqz v5, :cond_7

    .line 188
    .line 189
    invoke-interface {v6}, Lpho;->u()Z

    .line 190
    .line 191
    .line 192
    move-result v7

    .line 193
    if-eqz v7, :cond_5

    .line 194
    .line 195
    invoke-interface {v6}, Lpho;->E()Z

    .line 196
    .line 197
    .line 198
    move-result v7

    .line 199
    if-eqz v7, :cond_7

    .line 200
    .line 201
    :cond_5
    iget-object v7, v4, Lphj;->b:Landroid/content/Context;

    .line 202
    .line 203
    iget-object v8, v4, Lphj;->d:Lqev;

    .line 204
    .line 205
    invoke-interface {v5}, Lpho;->b()Lysr;

    .line 206
    .line 207
    .line 208
    move-result-object v5

    .line 209
    sget-object v12, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 210
    .line 211
    invoke-static {v11}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    check-cast v8, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 215
    .line 216
    iget v8, v8, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;->a:I

    .line 217
    .line 218
    :try_start_4
    invoke-static {v9}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 219
    .line 220
    .line 221
    if-nez v7, :cond_6

    .line 222
    .line 223
    :try_start_5
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    :cond_6
    new-instance v12, Lqer;

    .line 227
    .line 228
    invoke-direct {v12}, Lqer;-><init>()V

    .line 229
    .line 230
    .line 231
    iput-object v5, v12, Lqer;->B:Lysr;

    .line 232
    .line 233
    invoke-virtual {v12, v7, v8}, Lqer;->f(Landroid/content/Context;I)V

    .line 234
    .line 235
    .line 236
    invoke-virtual {v12, v3}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 237
    .line 238
    .line 239
    move-result-object v5
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 240
    :try_start_6
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 241
    .line 242
    .line 243
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 244
    .line 245
    .line 246
    invoke-static {v5}, Lqev;->d(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Lqer;

    .line 247
    .line 248
    .line 249
    move-result-object v5

    .line 250
    invoke-virtual {v5, v1}, Lqer;->c(Ljava/util/Map;)V

    .line 251
    .line 252
    .line 253
    const/4 v8, 0x0

    .line 254
    invoke-virtual {v5, v8}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 255
    .line 256
    .line 257
    move-result-object v1

    .line 258
    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    goto :goto_2

    .line 262
    :catchall_2
    move-exception v0

    .line 263
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 264
    .line 265
    .line 266
    throw v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_3

    .line 267
    :catchall_3
    move-exception v0

    .line 268
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 269
    .line 270
    .line 271
    throw v0

    .line 272
    :cond_7
    :goto_2
    iget-object v1, v0, Lphi;->g:Lysr;

    .line 273
    .line 274
    iget-boolean v0, v0, Lphi;->f:Z

    .line 275
    .line 276
    if-nez v0, :cond_9

    .line 277
    .line 278
    iget-object v0, v4, Lphj;->g:Lqev;

    .line 279
    .line 280
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 281
    .line 282
    iget v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;->a:I

    .line 283
    .line 284
    if-eqz v0, :cond_9

    .line 285
    .line 286
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 287
    .line 288
    .line 289
    move-result-object v5

    .line 290
    invoke-static {v5}, Lphj;->a(Lskw;)V

    .line 291
    .line 292
    .line 293
    iget-object v4, v4, Lphj;->b:Landroid/content/Context;

    .line 294
    .line 295
    sget-object v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 296
    .line 297
    invoke-static {v11}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    :try_start_8
    invoke-static {v9}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 301
    .line 302
    .line 303
    if-nez v4, :cond_8

    .line 304
    .line 305
    :try_start_9
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    :cond_8
    new-instance v5, Lqer;

    .line 309
    .line 310
    invoke-direct {v5}, Lqer;-><init>()V

    .line 311
    .line 312
    .line 313
    iput-object v1, v5, Lqer;->B:Lysr;

    .line 314
    .line 315
    invoke-virtual {v5, v4, v0}, Lqer;->f(Landroid/content/Context;I)V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v5, v3}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 319
    .line 320
    .line 321
    move-result-object v0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 322
    :try_start_a
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 323
    .line 324
    .line 325
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 326
    .line 327
    .line 328
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 329
    .line 330
    .line 331
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    goto :goto_4

    .line 336
    :catchall_4
    move-exception v0

    .line 337
    :try_start_b
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 338
    .line 339
    .line 340
    throw v0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_5

    .line 341
    :catchall_5
    move-exception v0

    .line 342
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 343
    .line 344
    .line 345
    throw v0

    .line 346
    :cond_9
    iget-object v0, v4, Lphj;->f:Lqev;

    .line 347
    .line 348
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 349
    .line 350
    iget v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;->a:I

    .line 351
    .line 352
    if-eqz v0, :cond_b

    .line 353
    .line 354
    invoke-interface {v6}, Lpho;->u()Z

    .line 355
    .line 356
    .line 357
    move-result v5

    .line 358
    if-nez v5, :cond_b

    .line 359
    .line 360
    invoke-interface {v6}, Lpho;->i()Lskw;

    .line 361
    .line 362
    .line 363
    move-result-object v5

    .line 364
    invoke-static {v5}, Lphj;->a(Lskw;)V

    .line 365
    .line 366
    .line 367
    iget-object v4, v4, Lphj;->b:Landroid/content/Context;

    .line 368
    .line 369
    sget-object v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 370
    .line 371
    invoke-static {v11}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 372
    .line 373
    .line 374
    :try_start_c
    invoke-static {v9}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_7

    .line 375
    .line 376
    .line 377
    if-nez v4, :cond_a

    .line 378
    .line 379
    :try_start_d
    invoke-static {v10}, Lacyo;->i(Ljava/lang/String;)V

    .line 380
    .line 381
    .line 382
    :cond_a
    new-instance v5, Lqer;

    .line 383
    .line 384
    invoke-direct {v5}, Lqer;-><init>()V

    .line 385
    .line 386
    .line 387
    iput-object v1, v5, Lqer;->B:Lysr;

    .line 388
    .line 389
    invoke-virtual {v5, v4, v0}, Lqer;->f(Landroid/content/Context;I)V

    .line 390
    .line 391
    .line 392
    invoke-virtual {v5, v3}, Lqer;->b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 393
    .line 394
    .line 395
    move-result-object v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_6

    .line 396
    :try_start_e
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_7

    .line 397
    .line 398
    .line 399
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 400
    .line 401
    .line 402
    invoke-interface {v2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 403
    .line 404
    .line 405
    goto :goto_3

    .line 406
    :catchall_6
    move-exception v0

    .line 407
    :try_start_f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 408
    .line 409
    .line 410
    throw v0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_7

    .line 411
    :catchall_7
    move-exception v0

    .line 412
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 413
    .line 414
    .line 415
    throw v0

    .line 416
    :cond_b
    :goto_3
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 417
    .line 418
    .line 419
    move-result-object v0

    .line 420
    :goto_4
    return-object v0
.end method
