.class public final synthetic Lfnx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lfnz;Lfnr;Lepi;I)V
    .locals 0

    .line 1
    iput p4, p0, Lfnx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfnx;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lfnx;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lfnx;->b:Ljava/lang/Object;

    .line 11
    .line 12
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 13
    iput p4, p0, Lfnx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfnx;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfnx;->a:Ljava/lang/Object;

    iput-object p3, p0, Lfnx;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 14
    iput p4, p0, Lfnx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfnx;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfnx;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfnx;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 15
    iput p4, p0, Lfnx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfnx;->b:Ljava/lang/Object;

    iput-object p2, p0, Lfnx;->c:Ljava/lang/Object;

    iput-object p3, p0, Lfnx;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 16
    iput p4, p0, Lfnx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfnx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lfnx;->b:Ljava/lang/Object;

    iput-object p3, p0, Lfnx;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Lkso;Ljava/lang/String;Lbjz;I)V
    .locals 0

    .line 17
    iput p4, p0, Lfnx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfnx;->c:Ljava/lang/Object;

    iput-object p2, p0, Lfnx;->a:Ljava/lang/Object;

    iput-object p3, p0, Lfnx;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lfnx;->$cid:I

    .line 4
    .line 5
    const/16 v3, 0x5f

    .line 6
    .line 7
    const-string v4, "SpeechPackManager.java"

    .line 8
    .line 9
    const/4 v5, 0x5

    .line 10
    const-class v6, Ljava/lang/Throwable;

    .line 11
    .line 12
    const/4 v7, 0x0

    .line 13
    const/4 v8, 0x3

    .line 14
    const/4 v10, 0x4

    .line 15
    const/4 v11, 0x0

    .line 16
    const/4 v12, 0x1

    .line 17
    packed-switch v1, :pswitch_data_0

    .line 18
    .line 19
    .line 20
    move-object/from16 v1, p1

    .line 21
    .line 22
    check-cast v1, Lskw;

    .line 23
    .line 24
    if-nez v1, :cond_1f

    .line 25
    .line 26
    iget-object v0, v0, Lfnx;->a:Ljava/lang/Object;

    .line 27
    .line 28
    sget-object v1, Lksp;->a:Lxhg;

    .line 29
    .line 30
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    check-cast v1, Lxhd;

    .line 35
    .line 36
    const-string v2, "updateNotificationWaitForWifi"

    .line 37
    .line 38
    const/16 v3, 0x268

    .line 39
    .line 40
    const-string v5, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager$SpeechpackNotificationUpdater"

    .line 41
    .line 42
    invoke-interface {v1, v5, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    check-cast v1, Lxhd;

    .line 47
    .line 48
    const-string v2, "Unable to find language tag associated with pack name: %s"

    .line 49
    .line 50
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    sget-object v0, Lybx;->a:Lycb;

    .line 54
    .line 55
    return-object v0

    .line 56
    :pswitch_0
    move-object/from16 v1, p1

    .line 57
    .line 58
    check-cast v1, Luhz;

    .line 59
    .line 60
    if-nez v1, :cond_0

    .line 61
    .line 62
    iget-object v1, v0, Lfnx;->c:Ljava/lang/Object;

    .line 63
    .line 64
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 65
    .line 66
    sget-object v2, Lksp;->a:Lxhg;

    .line 67
    .line 68
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Lxhd;

    .line 73
    .line 74
    const-string v3, "getLanguageTagAssociatedWithPackName"

    .line 75
    .line 76
    const/16 v5, 0x29e

    .line 77
    .line 78
    const-string v6, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackManager"

    .line 79
    .line 80
    invoke-interface {v2, v6, v3, v5, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    check-cast v2, Lxhd;

    .line 85
    .line 86
    check-cast v0, Lksp;

    .line 87
    .line 88
    const-string v3, "Could not find SuperpackManifest for superpack %s and version %d"

    .line 89
    .line 90
    iget-object v0, v0, Lksp;->e:Ljava/lang/String;

    .line 91
    .line 92
    invoke-interface {v2, v3, v0, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    invoke-static {v7}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 96
    .line 97
    .line 98
    move-result-object v0

    .line 99
    return-object v0

    .line 100
    :cond_0
    invoke-virtual {v1}, Luhz;->i()Ljava/util/Collection;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    check-cast v1, Lwyx;

    .line 105
    .line 106
    invoke-virtual {v1, v11}, Lwyx;->E(I)Lxfp;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    if-eqz v2, :cond_2

    .line 115
    .line 116
    iget-object v2, v0, Lfnx;->a:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v3

    .line 122
    check-cast v3, Lulo;

    .line 123
    .line 124
    invoke-virtual {v3}, Lulo;->i()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v4

    .line 128
    check-cast v2, Ljava/lang/String;

    .line 129
    .line 130
    invoke-virtual {v2, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    move-result v2

    .line 134
    if-eqz v2, :cond_1

    .line 135
    .line 136
    invoke-static {v3}, Lksr;->a(Lulo;)Lskw;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    goto :goto_1

    .line 141
    :cond_1
    goto :goto_0

    .line 142
    :cond_2
    :goto_1
    invoke-static {v7}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 143
    .line 144
    .line 145
    move-result-object v0

    .line 146
    return-object v0

    .line 147
    :pswitch_1
    move-object/from16 v1, p1

    .line 148
    .line 149
    check-cast v1, Lwyx;

    .line 150
    .line 151
    new-instance v2, Lwys;

    .line 152
    .line 153
    invoke-direct {v2, v10}, Lwym;-><init>(I)V

    .line 154
    .line 155
    .line 156
    iget-object v4, v0, Lfnx;->a:Ljava/lang/Object;

    .line 157
    .line 158
    invoke-static {v4}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 159
    .line 160
    .line 161
    move-result-object v4

    .line 162
    invoke-virtual {v2, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    iget-object v4, v0, Lfnx;->c:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast v4, Lnsu;

    .line 168
    .line 169
    iget-object v5, v4, Lnsu;->c:Lwrk;

    .line 170
    .line 171
    invoke-virtual {v5}, Lwrk;->f()Z

    .line 172
    .line 173
    .line 174
    move-result v5

    .line 175
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 176
    .line 177
    if-eqz v5, :cond_4

    .line 178
    .line 179
    invoke-virtual {v4}, Lnsu;->b()Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object v5

    .line 183
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 184
    .line 185
    .line 186
    move-result v6

    .line 187
    if-eqz v6, :cond_3

    .line 188
    .line 189
    sget-object v5, Lxed;->a:Lwyx;

    .line 190
    .line 191
    invoke-static {v5}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 192
    .line 193
    .line 194
    move-result-object v5

    .line 195
    goto :goto_2

    .line 196
    :cond_3
    move-object v6, v0

    .line 197
    check-cast v6, Ljhl;

    .line 198
    .line 199
    iget-object v6, v6, Ljhl;->c:Lntb;

    .line 200
    .line 201
    invoke-interface {v6, v5}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 202
    .line 203
    .line 204
    move-result-object v6

    .line 205
    new-instance v7, Ljfh;

    .line 206
    .line 207
    invoke-direct {v7, v5, v8}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 208
    .line 209
    .line 210
    sget-object v5, Lnqi;->b:Lnqi;

    .line 211
    .line 212
    invoke-virtual {v6, v7, v5}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 213
    .line 214
    .line 215
    move-result-object v5

    .line 216
    :goto_2
    invoke-virtual {v2, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    :cond_4
    new-instance v5, Lwys;

    .line 220
    .line 221
    invoke-direct {v5, v10}, Lwym;-><init>(I)V

    .line 222
    .line 223
    .line 224
    iget-object v4, v4, Lnsu;->b:Ljava/lang/String;

    .line 225
    .line 226
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 227
    .line 228
    .line 229
    move-result v6

    .line 230
    if-nez v6, :cond_7

    .line 231
    .line 232
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 233
    .line 234
    .line 235
    move-result-object v6

    .line 236
    new-instance v7, Lwys;

    .line 237
    .line 238
    invoke-direct {v7, v10}, Lwym;-><init>(I)V

    .line 239
    .line 240
    .line 241
    move-object v8, v6

    .line 242
    check-cast v8, Lxed;

    .line 243
    .line 244
    iget v8, v8, Lxed;->d:I

    .line 245
    .line 246
    move v12, v11

    .line 247
    :goto_3
    if-ge v12, v8, :cond_6

    .line 248
    .line 249
    invoke-interface {v6, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v13

    .line 253
    check-cast v13, Ljava/lang/String;

    .line 254
    .line 255
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 256
    .line 257
    .line 258
    move-result v14

    .line 259
    move v15, v11

    .line 260
    :goto_4
    add-int/lit8 v16, v12, 0x1

    .line 261
    .line 262
    if-ge v15, v14, :cond_5

    .line 263
    .line 264
    invoke-interface {v1, v15}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 265
    .line 266
    .line 267
    move-result-object v16

    .line 268
    move-object/from16 v10, v16

    .line 269
    .line 270
    check-cast v10, Ljava/lang/String;

    .line 271
    .line 272
    new-instance v9, Ljava/lang/StringBuilder;

    .line 273
    .line 274
    invoke-direct {v9}, Ljava/lang/StringBuilder;-><init>()V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v9, v13}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 278
    .line 279
    .line 280
    invoke-virtual {v9, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 281
    .line 282
    .line 283
    invoke-virtual {v9, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 284
    .line 285
    .line 286
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v9

    .line 290
    invoke-virtual {v7, v9}, Lwys;->h(Ljava/lang/Object;)V

    .line 291
    .line 292
    .line 293
    add-int/lit8 v15, v15, 0x1

    .line 294
    .line 295
    goto :goto_4

    .line 296
    :cond_5
    move/from16 v12, v16

    .line 297
    .line 298
    goto :goto_3

    .line 299
    :cond_6
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 300
    .line 301
    .line 302
    move-result-object v1

    .line 303
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 304
    .line 305
    .line 306
    move-result-object v1

    .line 307
    invoke-interface {v1}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 308
    .line 309
    .line 310
    move-result-object v1

    .line 311
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 312
    .line 313
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    check-cast v1, Lwyx;

    .line 318
    .line 319
    move-object v3, v0

    .line 320
    check-cast v3, Ljhl;

    .line 321
    .line 322
    iget-object v6, v3, Ljhl;->c:Lntb;

    .line 323
    .line 324
    iget v7, v3, Ljhl;->h:I

    .line 325
    .line 326
    invoke-interface {v6, v1, v4, v7}, Lntb;->e(Lwyx;Ljava/lang/String;I)Lorm;

    .line 327
    .line 328
    .line 329
    move-result-object v1

    .line 330
    new-instance v7, Ljhi;

    .line 331
    .line 332
    invoke-direct {v7, v11}, Ljhi;-><init>(I)V

    .line 333
    .line 334
    .line 335
    iget-object v3, v3, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 336
    .line 337
    invoke-virtual {v1, v7, v3}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 338
    .line 339
    .line 340
    move-result-object v1

    .line 341
    invoke-virtual {v5, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 342
    .line 343
    .line 344
    invoke-interface {v6, v4}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 345
    .line 346
    .line 347
    move-result-object v1

    .line 348
    new-instance v6, Ljhi;

    .line 349
    .line 350
    const/4 v7, 0x2

    .line 351
    invoke-direct {v6, v7}, Ljhi;-><init>(I)V

    .line 352
    .line 353
    .line 354
    invoke-virtual {v1, v6, v3}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 355
    .line 356
    .line 357
    move-result-object v1

    .line 358
    invoke-virtual {v5, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 359
    .line 360
    .line 361
    goto :goto_5

    .line 362
    :cond_7
    sget-object v1, Ljhl;->a:Lxhg;

    .line 363
    .line 364
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 365
    .line 366
    .line 367
    move-result-object v1

    .line 368
    check-cast v1, Lxhd;

    .line 369
    .line 370
    const/16 v3, 0x1d8

    .line 371
    .line 372
    const-string v6, "EmojiKitchenBrowseZeroStateResultsFetcher.java"

    .line 373
    .line 374
    const-string v7, "com/google/android/apps/inputmethod/libs/search/emojikitchenbrowse/data/EmojiKitchenBrowseZeroStateResultsFetcher"

    .line 375
    .line 376
    const-string v8, "getPreorderRelevantContentForContentSuggestionQueries"

    .line 377
    .line 378
    invoke-interface {v1, v7, v8, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 379
    .line 380
    .line 381
    move-result-object v1

    .line 382
    check-cast v1, Lxhd;

    .line 383
    .line 384
    const-string v3, "Try to fetch content suggestion queries related EKs when primary emoji is empty"

    .line 385
    .line 386
    invoke-interface {v1, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 387
    .line 388
    .line 389
    :goto_5
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 390
    .line 391
    .line 392
    move-result v1

    .line 393
    if-eqz v1, :cond_8

    .line 394
    .line 395
    sget-object v1, Lxed;->a:Lwyx;

    .line 396
    .line 397
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 398
    .line 399
    .line 400
    move-result-object v1

    .line 401
    goto :goto_6

    .line 402
    :cond_8
    move-object v1, v0

    .line 403
    check-cast v1, Ljhl;

    .line 404
    .line 405
    iget-object v3, v1, Ljhl;->e:Loee;

    .line 406
    .line 407
    invoke-virtual {v3, v4}, Loee;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 408
    .line 409
    .line 410
    move-result-object v3

    .line 411
    invoke-static {v3}, Lkwf;->C(Ljava/lang/String;)Ljava/lang/String;

    .line 412
    .line 413
    .line 414
    move-result-object v3

    .line 415
    iget-object v4, v1, Ljhl;->c:Lntb;

    .line 416
    .line 417
    invoke-interface {v4, v3}, Lntb;->d(Ljava/lang/String;)Lorm;

    .line 418
    .line 419
    .line 420
    move-result-object v4

    .line 421
    new-instance v6, Lied;

    .line 422
    .line 423
    const/16 v7, 0xf

    .line 424
    .line 425
    invoke-direct {v6, v0, v7}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 426
    .line 427
    .line 428
    iget-object v1, v1, Ljhl;->g:Ljava/util/concurrent/Executor;

    .line 429
    .line 430
    invoke-virtual {v4, v6, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 431
    .line 432
    .line 433
    move-result-object v1

    .line 434
    new-instance v4, Ljfh;

    .line 435
    .line 436
    const/4 v6, 0x4

    .line 437
    invoke-direct {v4, v3, v6}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 438
    .line 439
    .line 440
    sget-object v3, Lnqi;->b:Lnqi;

    .line 441
    .line 442
    invoke-virtual {v1, v4, v3}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 443
    .line 444
    .line 445
    move-result-object v1

    .line 446
    :goto_6
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 447
    .line 448
    .line 449
    move-result-object v9

    .line 450
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 451
    .line 452
    .line 453
    move-result-object v7

    .line 454
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 455
    .line 456
    .line 457
    move-result-object v8

    .line 458
    move-object v6, v0

    .line 459
    check-cast v6, Ljhl;

    .line 460
    .line 461
    const/4 v10, 0x1

    .line 462
    const v11, 0x7fffffff

    .line 463
    .line 464
    .line 465
    invoke-virtual/range {v6 .. v11}, Ljhl;->e(Lwyx;Lwyx;Lwyx;ZI)Lorm;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    return-object v0

    .line 470
    :pswitch_2
    move-object/from16 v1, p1

    .line 471
    .line 472
    check-cast v1, Lwrk;

    .line 473
    .line 474
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 475
    .line 476
    .line 477
    move-result v2

    .line 478
    if-nez v2, :cond_9

    .line 479
    .line 480
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 481
    .line 482
    const-string v1, "Failed to create the http request"

    .line 483
    .line 484
    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 485
    .line 486
    .line 487
    invoke-static {v0}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 488
    .line 489
    .line 490
    move-result-object v0

    .line 491
    return-object v0

    .line 492
    :cond_9
    iget-object v2, v0, Lfnx;->c:Ljava/lang/Object;

    .line 493
    .line 494
    iget-object v3, v0, Lfnx;->a:Ljava/lang/Object;

    .line 495
    .line 496
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 497
    .line 498
    invoke-virtual {v1}, Lwrk;->b()Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    move-result-object v1

    .line 502
    check-cast v1, Lqnu;

    .line 503
    .line 504
    check-cast v0, Ljfs;

    .line 505
    .line 506
    iget-object v4, v0, Ljfs;->d:Lqnd;

    .line 507
    .line 508
    invoke-virtual {v4, v1}, Lqnd;->c(Lqnu;)Lycb;

    .line 509
    .line 510
    .line 511
    move-result-object v1

    .line 512
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 513
    .line 514
    .line 515
    move-result-object v1

    .line 516
    new-instance v4, Ljfr;

    .line 517
    .line 518
    check-cast v3, Ljava/util/Locale;

    .line 519
    .line 520
    check-cast v2, Ljava/lang/String;

    .line 521
    .line 522
    invoke-direct {v4, v0, v3, v2}, Ljfr;-><init>(Ljfs;Ljava/util/Locale;Ljava/lang/String;)V

    .line 523
    .line 524
    .line 525
    iget-object v0, v0, Ljfs;->g:Lycf;

    .line 526
    .line 527
    invoke-virtual {v1, v4, v0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 528
    .line 529
    .line 530
    move-result-object v0

    .line 531
    return-object v0

    .line 532
    :pswitch_3
    move-object/from16 v3, p1

    .line 533
    .line 534
    check-cast v3, Lwyx;

    .line 535
    .line 536
    iget-object v2, v0, Lfnx;->b:Ljava/lang/Object;

    .line 537
    .line 538
    move-object v1, v2

    .line 539
    check-cast v1, Landroid/content/Context;

    .line 540
    .line 541
    invoke-static {v1}, Lodz;->a(Landroid/content/Context;)Lodz;

    .line 542
    .line 543
    .line 544
    move-result-object v1

    .line 545
    invoke-virtual {v1}, Lodz;->b()Lorm;

    .line 546
    .line 547
    .line 548
    move-result-object v7

    .line 549
    iget-object v4, v0, Lfnx;->c:Ljava/lang/Object;

    .line 550
    .line 551
    new-instance v1, Lgql;

    .line 552
    .line 553
    const/16 v5, 0xa

    .line 554
    .line 555
    const/4 v6, 0x0

    .line 556
    invoke-direct/range {v1 .. v6}, Lgql;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 557
    .line 558
    .line 559
    iget-object v0, v0, Lfnx;->a:Ljava/lang/Object;

    .line 560
    .line 561
    check-cast v0, Ljff;

    .line 562
    .line 563
    iget-object v0, v0, Ljff;->c:Ljava/util/concurrent/Executor;

    .line 564
    .line 565
    invoke-virtual {v7, v1, v0}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 566
    .line 567
    .line 568
    move-result-object v0

    .line 569
    return-object v0

    .line 570
    :pswitch_4
    move-object/from16 v1, p1

    .line 571
    .line 572
    check-cast v1, Lwyx;

    .line 573
    .line 574
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 575
    .line 576
    .line 577
    move-result v2

    .line 578
    if-eqz v2, :cond_a

    .line 579
    .line 580
    invoke-static {v1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 581
    .line 582
    .line 583
    move-result-object v0

    .line 584
    return-object v0

    .line 585
    :cond_a
    iget-object v2, v0, Lfnx;->c:Ljava/lang/Object;

    .line 586
    .line 587
    iget-object v3, v0, Lfnx;->a:Ljava/lang/Object;

    .line 588
    .line 589
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 590
    .line 591
    sget-object v4, Ljqu;->b:Ljqu;

    .line 592
    .line 593
    check-cast v0, Ljev;

    .line 594
    .line 595
    iget-object v5, v0, Ljev;->b:Landroid/content/Context;

    .line 596
    .line 597
    check-cast v3, Ljava/util/Locale;

    .line 598
    .line 599
    check-cast v2, Ljava/lang/String;

    .line 600
    .line 601
    invoke-static {v5, v3, v2, v4}, Ljwl;->c(Landroid/content/Context;Ljava/util/Locale;Ljava/lang/String;Ljqu;)Lorm;

    .line 602
    .line 603
    .line 604
    move-result-object v2

    .line 605
    new-instance v3, Lied;

    .line 606
    .line 607
    const/16 v4, 0xc

    .line 608
    .line 609
    invoke-direct {v3, v1, v4}, Lied;-><init>(Ljava/lang/Object;I)V

    .line 610
    .line 611
    .line 612
    iget-object v0, v0, Ljev;->d:Lycf;

    .line 613
    .line 614
    invoke-virtual {v2, v3, v0}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 615
    .line 616
    .line 617
    move-result-object v0

    .line 618
    return-object v0

    .line 619
    :pswitch_5
    move-object/from16 v1, p1

    .line 620
    .line 621
    check-cast v1, Ljava/lang/Boolean;

    .line 622
    .line 623
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 624
    .line 625
    .line 626
    move-result v1

    .line 627
    if-eqz v1, :cond_b

    .line 628
    .line 629
    iget-object v1, v0, Lfnx;->c:Ljava/lang/Object;

    .line 630
    .line 631
    iget-object v2, v0, Lfnx;->a:Ljava/lang/Object;

    .line 632
    .line 633
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 634
    .line 635
    check-cast v0, Ljai;

    .line 636
    .line 637
    iget-object v0, v0, Ljai;->b:Lwrk;

    .line 638
    .line 639
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object v0

    .line 643
    check-cast v0, Lnvt;

    .line 644
    .line 645
    check-cast v2, Ljava/lang/String;

    .line 646
    .line 647
    check-cast v1, Lnvp;

    .line 648
    .line 649
    invoke-interface {v0, v2, v1}, Lnvt;->b(Ljava/lang/String;Lnvp;)Lorm;

    .line 650
    .line 651
    .line 652
    move-result-object v0

    .line 653
    return-object v0

    .line 654
    :cond_b
    sget-object v0, Lxed;->a:Lwyx;

    .line 655
    .line 656
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 657
    .line 658
    .line 659
    move-result-object v0

    .line 660
    return-object v0

    .line 661
    :pswitch_6
    move-object/from16 v1, p1

    .line 662
    .line 663
    check-cast v1, Ljava/lang/Throwable;

    .line 664
    .line 665
    instance-of v2, v1, Lnvq;

    .line 666
    .line 667
    if-eqz v2, :cond_e

    .line 668
    .line 669
    move-object v2, v1

    .line 670
    check-cast v2, Lnvq;

    .line 671
    .line 672
    sget-object v3, Ljas;->s:Lomh;

    .line 673
    .line 674
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 675
    .line 676
    .line 677
    move-result-object v3

    .line 678
    check-cast v3, Ljava/lang/Boolean;

    .line 679
    .line 680
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 681
    .line 682
    .line 683
    move-result v3

    .line 684
    if-eqz v3, :cond_c

    .line 685
    .line 686
    iget-object v3, v2, Lnvq;->a:Lnvr;

    .line 687
    .line 688
    invoke-virtual {v3}, Lnvr;->ordinal()I

    .line 689
    .line 690
    .line 691
    move-result v3

    .line 692
    const/4 v7, 0x2

    .line 693
    if-eq v3, v7, :cond_d

    .line 694
    .line 695
    if-eq v3, v8, :cond_d

    .line 696
    .line 697
    const/4 v6, 0x4

    .line 698
    if-eq v3, v6, :cond_d

    .line 699
    .line 700
    :cond_c
    sget-object v3, Ljas;->t:Lomh;

    .line 701
    .line 702
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 703
    .line 704
    .line 705
    move-result-object v3

    .line 706
    check-cast v3, Ljava/lang/Boolean;

    .line 707
    .line 708
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 709
    .line 710
    .line 711
    move-result v3

    .line 712
    if-eqz v3, :cond_e

    .line 713
    .line 714
    iget-object v2, v2, Lnvq;->a:Lnvr;

    .line 715
    .line 716
    invoke-virtual {v2}, Lnvr;->ordinal()I

    .line 717
    .line 718
    .line 719
    move-result v2

    .line 720
    packed-switch v2, :pswitch_data_1

    .line 721
    .line 722
    .line 723
    goto :goto_7

    .line 724
    :cond_d
    :pswitch_7
    iget-object v1, v0, Lfnx;->c:Ljava/lang/Object;

    .line 725
    .line 726
    iget-object v2, v0, Lfnx;->a:Ljava/lang/Object;

    .line 727
    .line 728
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 729
    .line 730
    check-cast v0, Ljai;

    .line 731
    .line 732
    check-cast v2, Ljava/lang/String;

    .line 733
    .line 734
    check-cast v1, Lnvp;

    .line 735
    .line 736
    invoke-virtual {v0, v2, v1}, Ljai;->f(Ljava/lang/String;Lnvp;)Lorm;

    .line 737
    .line 738
    .line 739
    move-result-object v0

    .line 740
    return-object v0

    .line 741
    :cond_e
    :goto_7
    invoke-static {v1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 742
    .line 743
    .line 744
    move-result-object v0

    .line 745
    return-object v0

    .line 746
    :pswitch_8
    move-object/from16 v1, p1

    .line 747
    .line 748
    check-cast v1, Ljava/lang/Boolean;

    .line 749
    .line 750
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 751
    .line 752
    .line 753
    move-result v1

    .line 754
    iget-object v2, v0, Lfnx;->c:Ljava/lang/Object;

    .line 755
    .line 756
    iget-object v3, v0, Lfnx;->a:Ljava/lang/Object;

    .line 757
    .line 758
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 759
    .line 760
    if-eqz v1, :cond_f

    .line 761
    .line 762
    move-object v1, v0

    .line 763
    check-cast v1, Ljai;

    .line 764
    .line 765
    iget-object v4, v1, Ljai;->a:Lnvt;

    .line 766
    .line 767
    move-object v5, v3

    .line 768
    check-cast v5, Ljava/lang/String;

    .line 769
    .line 770
    move-object v7, v2

    .line 771
    check-cast v7, Lnvp;

    .line 772
    .line 773
    invoke-interface {v4, v5, v7}, Lnvt;->b(Ljava/lang/String;Lnvp;)Lorm;

    .line 774
    .line 775
    .line 776
    move-result-object v4

    .line 777
    new-instance v5, Lfnx;

    .line 778
    .line 779
    const/16 v7, 0xd

    .line 780
    .line 781
    invoke-direct {v5, v0, v3, v2, v7}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 782
    .line 783
    .line 784
    iget-object v0, v1, Ljai;->c:Lycf;

    .line 785
    .line 786
    invoke-virtual {v4, v6, v5, v0}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 787
    .line 788
    .line 789
    move-result-object v0

    .line 790
    return-object v0

    .line 791
    :cond_f
    check-cast v0, Ljai;

    .line 792
    .line 793
    check-cast v3, Ljava/lang/String;

    .line 794
    .line 795
    check-cast v2, Lnvp;

    .line 796
    .line 797
    invoke-virtual {v0, v3, v2}, Ljai;->f(Ljava/lang/String;Lnvp;)Lorm;

    .line 798
    .line 799
    .line 800
    move-result-object v0

    .line 801
    return-object v0

    .line 802
    :pswitch_9
    move-object/from16 v2, p1

    .line 803
    .line 804
    check-cast v2, Lwyx;

    .line 805
    .line 806
    invoke-virtual {v2}, Lwyx;->size()I

    .line 807
    .line 808
    .line 809
    invoke-virtual {v2}, Lwyx;->isEmpty()Z

    .line 810
    .line 811
    .line 812
    move-result v1

    .line 813
    if-eqz v1, :cond_10

    .line 814
    .line 815
    sget-object v0, Lxed;->a:Lwyx;

    .line 816
    .line 817
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 818
    .line 819
    .line 820
    move-result-object v0

    .line 821
    return-object v0

    .line 822
    :cond_10
    iget-object v1, v0, Lfnx;->c:Ljava/lang/Object;

    .line 823
    .line 824
    iget-object v3, v0, Lfnx;->a:Ljava/lang/Object;

    .line 825
    .line 826
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 827
    .line 828
    check-cast v0, Ljaf;

    .line 829
    .line 830
    invoke-virtual {v0}, Ljaf;->a()Lorm;

    .line 831
    .line 832
    .line 833
    move-result-object v6

    .line 834
    move-object v4, v1

    .line 835
    move-object v1, v0

    .line 836
    new-instance v0, Lgaa;

    .line 837
    .line 838
    check-cast v3, Ljava/lang/String;

    .line 839
    .line 840
    check-cast v4, Lwze;

    .line 841
    .line 842
    const/4 v5, 0x6

    .line 843
    invoke-direct/range {v0 .. v5}, Lgaa;-><init>(Ljaf;Lwyx;Ljava/lang/String;Lwze;I)V

    .line 844
    .line 845
    .line 846
    iget-object v1, v1, Ljaf;->d:Ljava/util/concurrent/Executor;

    .line 847
    .line 848
    invoke-virtual {v6, v0, v1}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 849
    .line 850
    .line 851
    move-result-object v0

    .line 852
    return-object v0

    .line 853
    :pswitch_a
    iget-object v1, v0, Lfnx;->c:Ljava/lang/Object;

    .line 854
    .line 855
    check-cast v1, Lnvp;

    .line 856
    .line 857
    iget v1, v1, Lnvp;->b:I

    .line 858
    .line 859
    iget-object v2, v0, Lfnx;->b:Ljava/lang/Object;

    .line 860
    .line 861
    check-cast v2, Ljad;

    .line 862
    .line 863
    iget-object v2, v2, Ljad;->f:Ljaf;

    .line 864
    .line 865
    move-object/from16 v3, p1

    .line 866
    .line 867
    check-cast v3, Lywy;

    .line 868
    .line 869
    iget-object v0, v0, Lfnx;->a:Ljava/lang/Object;

    .line 870
    .line 871
    check-cast v0, Ljava/lang/String;

    .line 872
    .line 873
    invoke-virtual {v2, v3, v0, v1}, Ljaf;->b(Lywy;Ljava/lang/String;I)Lorm;

    .line 874
    .line 875
    .line 876
    move-result-object v0

    .line 877
    return-object v0

    .line 878
    :pswitch_b
    move-object/from16 v1, p1

    .line 879
    .line 880
    check-cast v1, [F

    .line 881
    .line 882
    iget-object v2, v0, Lfnx;->b:Ljava/lang/Object;

    .line 883
    .line 884
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 885
    .line 886
    .line 887
    move-result-object v10

    .line 888
    sget-object v3, Lgyr;->Z:Lgyr;

    .line 889
    .line 890
    move-object v8, v2

    .line 891
    check-cast v8, Ljad;

    .line 892
    .line 893
    iget-object v2, v8, Ljad;->c:Lqhw;

    .line 894
    .line 895
    invoke-interface {v2, v3}, Lqhw;->e(Lqif;)Lqib;

    .line 896
    .line 897
    .line 898
    move-result-object v9

    .line 899
    sget-object v2, Ljas;->w:Lomh;

    .line 900
    .line 901
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 902
    .line 903
    .line 904
    move-result-object v2

    .line 905
    check-cast v2, Ljava/lang/Long;

    .line 906
    .line 907
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 908
    .line 909
    .line 910
    move-result v2

    .line 911
    sget-object v3, Ljas;->B:Lomh;

    .line 912
    .line 913
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 914
    .line 915
    .line 916
    move-result-object v3

    .line 917
    check-cast v3, Ljava/lang/Long;

    .line 918
    .line 919
    invoke-virtual {v3}, Ljava/lang/Long;->intValue()I

    .line 920
    .line 921
    .line 922
    move-result v3

    .line 923
    iget-object v4, v0, Lfnx;->a:Ljava/lang/Object;

    .line 924
    .line 925
    check-cast v4, Lnvp;

    .line 926
    .line 927
    iget v4, v4, Lnvp;->c:F

    .line 928
    .line 929
    iget-object v0, v0, Lfnx;->c:Ljava/lang/Object;

    .line 930
    .line 931
    invoke-interface {v0, v1, v2, v4, v3}, Ljbb;->a([FIFI)Lorm;

    .line 932
    .line 933
    .line 934
    move-result-object v0

    .line 935
    new-instance v1, Lfyx;

    .line 936
    .line 937
    const/16 v2, 0xb

    .line 938
    .line 939
    invoke-direct {v1, v2}, Lfyx;-><init>(I)V

    .line 940
    .line 941
    .line 942
    sget-object v2, Lyav;->a:Lyav;

    .line 943
    .line 944
    invoke-virtual {v0, v6, v1, v2}, Lorm;->d(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 945
    .line 946
    .line 947
    move-result-object v0

    .line 948
    new-instance v7, Lfir;

    .line 949
    .line 950
    const/16 v11, 0xb

    .line 951
    .line 952
    const/4 v12, 0x0

    .line 953
    invoke-direct/range {v7 .. v12}, Lfir;-><init>(Ljad;Lqib;Lj$/time/Instant;I[B)V

    .line 954
    .line 955
    .line 956
    invoke-virtual {v0, v7, v2}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 957
    .line 958
    .line 959
    return-object v0

    .line 960
    :pswitch_c
    move-object/from16 v1, p1

    .line 961
    .line 962
    check-cast v1, Ljava/lang/Integer;

    .line 963
    .line 964
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 965
    .line 966
    .line 967
    move-result v1

    .line 968
    iget-object v2, v0, Lfnx;->b:Ljava/lang/Object;

    .line 969
    .line 970
    iget-object v3, v0, Lfnx;->c:Ljava/lang/Object;

    .line 971
    .line 972
    if-eqz v1, :cond_12

    .line 973
    .line 974
    if-eq v1, v8, :cond_11

    .line 975
    .line 976
    iget-object v0, v0, Lfnx;->a:Ljava/lang/Object;

    .line 977
    .line 978
    sget-object v1, Liwa;->a:Locc;

    .line 979
    .line 980
    check-cast v3, Liwa;

    .line 981
    .line 982
    iget-object v4, v3, Liwa;->f:Lskw;

    .line 983
    .line 984
    const-string v5, "Proofreader.downloadFeature %s start"

    .line 985
    .line 986
    invoke-virtual {v1, v5, v4}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 987
    .line 988
    .line 989
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 990
    .line 991
    .line 992
    new-instance v1, Livz;

    .line 993
    .line 994
    check-cast v0, Laasx;

    .line 995
    .line 996
    invoke-direct {v1, v0, v12}, Livz;-><init>(Laasx;I)V

    .line 997
    .line 998
    .line 999
    iget-object v0, v3, Liwa;->n:Landroid/content/Context;

    .line 1000
    .line 1001
    invoke-static {v1, v2, v0}, Livd;->b(Livb;Ljava/lang/Object;Landroid/content/Context;)Lycb;

    .line 1002
    .line 1003
    .line 1004
    move-result-object v0

    .line 1005
    return-object v0

    .line 1006
    :cond_11
    sget-object v0, Liwa;->a:Locc;

    .line 1007
    .line 1008
    check-cast v3, Liwa;

    .line 1009
    .line 1010
    iget-object v1, v3, Liwa;->f:Lskw;

    .line 1011
    .line 1012
    const-string v3, "Proofreader.downloadFeature %s available"

    .line 1013
    .line 1014
    invoke-virtual {v0, v3, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1015
    .line 1016
    .line 1017
    check-cast v2, Livv;

    .line 1018
    .line 1019
    invoke-virtual {v2}, Livv;->a()V

    .line 1020
    .line 1021
    .line 1022
    sget-object v0, Lybx;->a:Lycb;

    .line 1023
    .line 1024
    return-object v0

    .line 1025
    :cond_12
    sget-object v0, Liwa;->a:Locc;

    .line 1026
    .line 1027
    check-cast v3, Liwa;

    .line 1028
    .line 1029
    iget-object v1, v3, Liwa;->f:Lskw;

    .line 1030
    .line 1031
    const-string v2, "Proofreader.downloadFeature %s unavailable"

    .line 1032
    .line 1033
    invoke-virtual {v0, v2, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1034
    .line 1035
    .line 1036
    sget-object v0, Lybx;->a:Lycb;

    .line 1037
    .line 1038
    return-object v0

    .line 1039
    :pswitch_d
    move-object/from16 v1, p1

    .line 1040
    .line 1041
    check-cast v1, Ljava/lang/Boolean;

    .line 1042
    .line 1043
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 1044
    .line 1045
    .line 1046
    move-result v2

    .line 1047
    if-nez v2, :cond_13

    .line 1048
    .line 1049
    iget-object v2, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1050
    .line 1051
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 1052
    .line 1053
    .line 1054
    move-result v2

    .line 1055
    if-nez v2, :cond_13

    .line 1056
    .line 1057
    iget-object v1, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1058
    .line 1059
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1060
    .line 1061
    sget-object v2, Lifo;->a:Lxhg;

    .line 1062
    .line 1063
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 1064
    .line 1065
    .line 1066
    move-result-object v2

    .line 1067
    check-cast v2, Lxhd;

    .line 1068
    .line 1069
    const/16 v3, 0x1ae

    .line 1070
    .line 1071
    const-string v4, "LanguagePromoExtension.java"

    .line 1072
    .line 1073
    const-string v5, "com/google/android/apps/inputmethod/libs/languagepromo/LanguagePromoExtension"

    .line 1074
    .line 1075
    const-string v6, "enableSuggestedEntries"

    .line 1076
    .line 1077
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1078
    .line 1079
    .line 1080
    move-result-object v2

    .line 1081
    check-cast v2, Lxhd;

    .line 1082
    .line 1083
    const-string v3, "All suggested variants are invalid, try to enable the default entry."

    .line 1084
    .line 1085
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 1086
    .line 1087
    .line 1088
    check-cast v0, Lifo;

    .line 1089
    .line 1090
    iget-object v2, v0, Lifo;->b:Lphq;

    .line 1091
    .line 1092
    check-cast v1, Lskw;

    .line 1093
    .line 1094
    invoke-interface {v2, v1}, Lphq;->f(Lskw;)Lycb;

    .line 1095
    .line 1096
    .line 1097
    move-result-object v1

    .line 1098
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 1099
    .line 1100
    .line 1101
    move-result-object v1

    .line 1102
    invoke-virtual {v0, v1}, Lifo;->e(Ljava/util/List;)Lycb;

    .line 1103
    .line 1104
    .line 1105
    move-result-object v0

    .line 1106
    return-object v0

    .line 1107
    :cond_13
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1108
    .line 1109
    .line 1110
    move-result-object v0

    .line 1111
    return-object v0

    .line 1112
    :pswitch_e
    move-object/from16 v1, p1

    .line 1113
    .line 1114
    check-cast v1, Lpnp;

    .line 1115
    .line 1116
    if-nez v1, :cond_14

    .line 1117
    .line 1118
    iget-object v2, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1119
    .line 1120
    check-cast v2, Liea;

    .line 1121
    .line 1122
    iget-boolean v3, v2, Liea;->e:Z

    .line 1123
    .line 1124
    if-nez v3, :cond_14

    .line 1125
    .line 1126
    iget-object v1, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1127
    .line 1128
    iget-object v0, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1129
    .line 1130
    check-cast v0, Lped;

    .line 1131
    .line 1132
    check-cast v1, Lqge;

    .line 1133
    .line 1134
    invoke-virtual {v2, v0, v1}, Liea;->a(Lped;Lqge;)Lycb;

    .line 1135
    .line 1136
    .line 1137
    move-result-object v0

    .line 1138
    return-object v0

    .line 1139
    :cond_14
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1140
    .line 1141
    .line 1142
    move-result-object v0

    .line 1143
    return-object v0

    .line 1144
    :pswitch_f
    move-object/from16 v1, p1

    .line 1145
    .line 1146
    check-cast v1, Lfza;

    .line 1147
    .line 1148
    iget-object v2, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1149
    .line 1150
    iget-object v3, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1151
    .line 1152
    iget-object v0, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1153
    .line 1154
    check-cast v0, Ljava/lang/String;

    .line 1155
    .line 1156
    check-cast v2, Lukc;

    .line 1157
    .line 1158
    invoke-interface {v1, v0, v3, v2}, Lfza;->l(Ljava/lang/String;Luhx;Lukc;)Lycb;

    .line 1159
    .line 1160
    .line 1161
    move-result-object v0

    .line 1162
    return-object v0

    .line 1163
    :pswitch_10
    move-object/from16 v1, p1

    .line 1164
    .line 1165
    check-cast v1, Lfyv;

    .line 1166
    .line 1167
    invoke-virtual {v1}, Lfyv;->i()Z

    .line 1168
    .line 1169
    .line 1170
    move-result v4

    .line 1171
    if-eqz v4, :cond_15

    .line 1172
    .line 1173
    invoke-static {v7}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1174
    .line 1175
    .line 1176
    move-result-object v0

    .line 1177
    return-object v0

    .line 1178
    :cond_15
    iget-object v4, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1179
    .line 1180
    iget-object v5, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1181
    .line 1182
    check-cast v4, Ljava/lang/Integer;

    .line 1183
    .line 1184
    invoke-virtual {v4}, Ljava/lang/Integer;->intValue()I

    .line 1185
    .line 1186
    .line 1187
    move-result v4

    .line 1188
    sget-object v6, Ltwu;->a:Ltwu;

    .line 1189
    .line 1190
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v6

    .line 1194
    invoke-virtual {v6}, Laawz;->O()V

    .line 1195
    .line 1196
    .line 1197
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 1198
    .line 1199
    check-cast v7, Ltwu;

    .line 1200
    .line 1201
    check-cast v5, Lgaf;

    .line 1202
    .line 1203
    iget-object v5, v5, Lgaf;->h:Ljava/lang/String;

    .line 1204
    .line 1205
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1206
    .line 1207
    .line 1208
    iget v8, v7, Ltwu;->b:I

    .line 1209
    .line 1210
    or-int/2addr v8, v12

    .line 1211
    iput v8, v7, Ltwu;->b:I

    .line 1212
    .line 1213
    iput-object v5, v7, Ltwu;->c:Ljava/lang/String;

    .line 1214
    .line 1215
    invoke-virtual {v6}, Laawz;->O()V

    .line 1216
    .line 1217
    .line 1218
    iget-object v5, v6, Laawz;->b:Laaxe;

    .line 1219
    .line 1220
    check-cast v5, Ltwu;

    .line 1221
    .line 1222
    iget v7, v5, Ltwu;->b:I

    .line 1223
    .line 1224
    const/16 v17, 0x4

    .line 1225
    .line 1226
    or-int/lit8 v7, v7, 0x4

    .line 1227
    .line 1228
    iput v7, v5, Ltwu;->b:I

    .line 1229
    .line 1230
    iput v4, v5, Ltwu;->e:I

    .line 1231
    .line 1232
    invoke-virtual {v6}, Laawz;->O()V

    .line 1233
    .line 1234
    .line 1235
    iget-object v4, v6, Laawz;->b:Laaxe;

    .line 1236
    .line 1237
    check-cast v4, Ltwu;

    .line 1238
    .line 1239
    iget v5, v4, Ltwu;->b:I

    .line 1240
    .line 1241
    or-int/lit16 v5, v5, 0x1000

    .line 1242
    .line 1243
    iput v5, v4, Ltwu;->b:I

    .line 1244
    .line 1245
    iput-boolean v12, v4, Ltwu;->i:Z

    .line 1246
    .line 1247
    sget-object v4, Laavs;->a:Laavs;

    .line 1248
    .line 1249
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 1250
    .line 1251
    .line 1252
    move-result-object v4

    .line 1253
    const-class v5, Lfzy;

    .line 1254
    .line 1255
    invoke-virtual {v5}, Ljava/lang/Class;->getCanonicalName()Ljava/lang/String;

    .line 1256
    .line 1257
    .line 1258
    move-result-object v5

    .line 1259
    invoke-virtual {v4}, Laawz;->O()V

    .line 1260
    .line 1261
    .line 1262
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 1263
    .line 1264
    check-cast v7, Laavs;

    .line 1265
    .line 1266
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1267
    .line 1268
    .line 1269
    iput-object v5, v7, Laavs;->b:Ljava/lang/String;

    .line 1270
    .line 1271
    invoke-virtual {v1}, Lfyv;->g()Ljava/util/Collection;

    .line 1272
    .line 1273
    .line 1274
    move-result-object v5

    .line 1275
    invoke-static {v5}, Lgqi;->ac(Ljava/util/Collection;)Lfzy;

    .line 1276
    .line 1277
    .line 1278
    move-result-object v5

    .line 1279
    invoke-virtual {v5}, Laavp;->h()Laawg;

    .line 1280
    .line 1281
    .line 1282
    move-result-object v5

    .line 1283
    invoke-virtual {v4}, Laawz;->O()V

    .line 1284
    .line 1285
    .line 1286
    iget-object v7, v4, Laawz;->b:Laaxe;

    .line 1287
    .line 1288
    check-cast v7, Laavs;

    .line 1289
    .line 1290
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1291
    .line 1292
    .line 1293
    iput-object v5, v7, Laavs;->c:Laawg;

    .line 1294
    .line 1295
    invoke-virtual {v6}, Laawz;->O()V

    .line 1296
    .line 1297
    .line 1298
    iget-object v5, v6, Laawz;->b:Laaxe;

    .line 1299
    .line 1300
    check-cast v5, Ltwu;

    .line 1301
    .line 1302
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 1303
    .line 1304
    .line 1305
    move-result-object v4

    .line 1306
    check-cast v4, Laavs;

    .line 1307
    .line 1308
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1309
    .line 1310
    .line 1311
    iput-object v4, v5, Ltwu;->f:Laavs;

    .line 1312
    .line 1313
    iget v4, v5, Ltwu;->b:I

    .line 1314
    .line 1315
    or-int/lit8 v4, v4, 0x10

    .line 1316
    .line 1317
    iput v4, v5, Ltwu;->b:I

    .line 1318
    .line 1319
    invoke-virtual {v1}, Lfyv;->g()Ljava/util/Collection;

    .line 1320
    .line 1321
    .line 1322
    move-result-object v4

    .line 1323
    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 1324
    .line 1325
    .line 1326
    move-result-object v4

    .line 1327
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1328
    .line 1329
    .line 1330
    move-result v5

    .line 1331
    if-eqz v5, :cond_1a

    .line 1332
    .line 1333
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1334
    .line 1335
    .line 1336
    move-result-object v5

    .line 1337
    check-cast v5, Lulo;

    .line 1338
    .line 1339
    invoke-virtual {v5}, Lulo;->i()Ljava/lang/String;

    .line 1340
    .line 1341
    .line 1342
    move-result-object v7

    .line 1343
    invoke-virtual {v1, v7}, Lfyv;->c(Ljava/lang/String;)Lfyw;

    .line 1344
    .line 1345
    .line 1346
    move-result-object v7

    .line 1347
    invoke-virtual {v7}, Lfyw;->b()Ljava/io/File;

    .line 1348
    .line 1349
    .line 1350
    move-result-object v7

    .line 1351
    invoke-virtual {v7}, Ljava/io/File;->isDirectory()Z

    .line 1352
    .line 1353
    .line 1354
    move-result v8

    .line 1355
    if-eqz v8, :cond_16

    .line 1356
    .line 1357
    invoke-virtual {v7}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 1358
    .line 1359
    .line 1360
    move-result-object v8

    .line 1361
    if-nez v8, :cond_17

    .line 1362
    .line 1363
    new-array v8, v12, [Ljava/io/File;

    .line 1364
    .line 1365
    aput-object v7, v8, v11

    .line 1366
    .line 1367
    goto :goto_9

    .line 1368
    :cond_16
    new-array v8, v12, [Ljava/io/File;

    .line 1369
    .line 1370
    aput-object v7, v8, v11

    .line 1371
    .line 1372
    :cond_17
    :goto_9
    array-length v9, v8

    .line 1373
    move v10, v11

    .line 1374
    :goto_a
    if-ge v10, v9, :cond_19

    .line 1375
    .line 1376
    aget-object v13, v8, v10

    .line 1377
    .line 1378
    invoke-virtual {v5}, Lulo;->i()Ljava/lang/String;

    .line 1379
    .line 1380
    .line 1381
    move-result-object v14

    .line 1382
    invoke-virtual {v13, v7}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    .line 1383
    .line 1384
    .line 1385
    move-result v15

    .line 1386
    const/16 v11, 0x2f

    .line 1387
    .line 1388
    if-nez v15, :cond_18

    .line 1389
    .line 1390
    invoke-virtual {v13}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1391
    .line 1392
    .line 1393
    move-result-object v15

    .line 1394
    invoke-virtual {v7}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1395
    .line 1396
    .line 1397
    move-result-object v17

    .line 1398
    const/16 v19, 0x8

    .line 1399
    .line 1400
    invoke-virtual/range {v17 .. v17}, Ljava/lang/String;->length()I

    .line 1401
    .line 1402
    .line 1403
    move-result v2

    .line 1404
    invoke-virtual {v15, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 1405
    .line 1406
    .line 1407
    move-result-object v2

    .line 1408
    new-instance v15, Ljava/lang/StringBuilder;

    .line 1409
    .line 1410
    invoke-direct {v15}, Ljava/lang/StringBuilder;-><init>()V

    .line 1411
    .line 1412
    .line 1413
    invoke-virtual {v15, v14}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1414
    .line 1415
    .line 1416
    invoke-virtual {v15, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 1417
    .line 1418
    .line 1419
    invoke-virtual {v15, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1420
    .line 1421
    .line 1422
    invoke-virtual {v15}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1423
    .line 1424
    .line 1425
    move-result-object v14

    .line 1426
    goto :goto_b

    .line 1427
    :cond_18
    const/16 v19, 0x8

    .line 1428
    .line 1429
    :goto_b
    sget-object v2, Ltwt;->a:Ltwt;

    .line 1430
    .line 1431
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 1432
    .line 1433
    .line 1434
    move-result-object v2

    .line 1435
    check-cast v2, Laaxb;

    .line 1436
    .line 1437
    invoke-virtual {v14, v11, v3}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    .line 1438
    .line 1439
    .line 1440
    move-result-object v11

    .line 1441
    invoke-virtual {v2}, Laawz;->O()V

    .line 1442
    .line 1443
    .line 1444
    iget-object v15, v2, Laaxb;->b:Laaxe;

    .line 1445
    .line 1446
    check-cast v15, Ltwt;

    .line 1447
    .line 1448
    invoke-static {v11}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1449
    .line 1450
    .line 1451
    iget v3, v15, Ltwt;->b:I

    .line 1452
    .line 1453
    or-int/2addr v3, v12

    .line 1454
    iput v3, v15, Ltwt;->b:I

    .line 1455
    .line 1456
    iput-object v11, v15, Ltwt;->c:Ljava/lang/String;

    .line 1457
    .line 1458
    invoke-virtual {v2}, Laawz;->O()V

    .line 1459
    .line 1460
    .line 1461
    iget-object v3, v2, Laaxb;->b:Laaxe;

    .line 1462
    .line 1463
    check-cast v3, Ltwt;

    .line 1464
    .line 1465
    invoke-static {v14}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1466
    .line 1467
    .line 1468
    iget v11, v3, Ltwt;->b:I

    .line 1469
    .line 1470
    or-int/lit16 v11, v11, 0x1000

    .line 1471
    .line 1472
    iput v11, v3, Ltwt;->b:I

    .line 1473
    .line 1474
    iput-object v14, v3, Ltwt;->l:Ljava/lang/String;

    .line 1475
    .line 1476
    invoke-virtual {v5}, Lulo;->d()J

    .line 1477
    .line 1478
    .line 1479
    move-result-wide v14

    .line 1480
    long-to-int v3, v14

    .line 1481
    invoke-virtual {v2}, Laawz;->O()V

    .line 1482
    .line 1483
    .line 1484
    iget-object v11, v2, Laaxb;->b:Laaxe;

    .line 1485
    .line 1486
    check-cast v11, Ltwt;

    .line 1487
    .line 1488
    iget v14, v11, Ltwt;->b:I

    .line 1489
    .line 1490
    or-int/lit16 v14, v14, 0x80

    .line 1491
    .line 1492
    iput v14, v11, Ltwt;->b:I

    .line 1493
    .line 1494
    int-to-long v14, v3

    .line 1495
    iput-wide v14, v11, Ltwt;->j:J

    .line 1496
    .line 1497
    invoke-virtual {v2}, Laawz;->O()V

    .line 1498
    .line 1499
    .line 1500
    iget-object v3, v2, Laaxb;->b:Laaxe;

    .line 1501
    .line 1502
    check-cast v3, Ltwt;

    .line 1503
    .line 1504
    iput v12, v3, Ltwt;->f:I

    .line 1505
    .line 1506
    iget v11, v3, Ltwt;->b:I

    .line 1507
    .line 1508
    or-int/lit8 v11, v11, 0x8

    .line 1509
    .line 1510
    iput v11, v3, Ltwt;->b:I

    .line 1511
    .line 1512
    invoke-virtual {v13}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1513
    .line 1514
    .line 1515
    move-result-object v3

    .line 1516
    invoke-static {v3}, Lfzu;->c(Ljava/lang/String;)Ljava/lang/String;

    .line 1517
    .line 1518
    .line 1519
    move-result-object v3

    .line 1520
    invoke-virtual {v2}, Laawz;->O()V

    .line 1521
    .line 1522
    .line 1523
    iget-object v11, v2, Laaxb;->b:Laaxe;

    .line 1524
    .line 1525
    check-cast v11, Ltwt;

    .line 1526
    .line 1527
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1528
    .line 1529
    .line 1530
    iget v13, v11, Ltwt;->b:I

    .line 1531
    .line 1532
    const/16 v18, 0x2

    .line 1533
    .line 1534
    or-int/lit8 v13, v13, 0x2

    .line 1535
    .line 1536
    iput v13, v11, Ltwt;->b:I

    .line 1537
    .line 1538
    iput-object v3, v11, Ltwt;->d:Ljava/lang/String;

    .line 1539
    .line 1540
    invoke-virtual {v6, v2}, Laawz;->bX(Laaxb;)V

    .line 1541
    .line 1542
    .line 1543
    add-int/lit8 v10, v10, 0x1

    .line 1544
    .line 1545
    const/16 v3, 0x5f

    .line 1546
    .line 1547
    const/4 v11, 0x0

    .line 1548
    goto/16 :goto_a

    .line 1549
    .line 1550
    :cond_19
    goto/16 :goto_8

    .line 1551
    .line 1552
    :cond_1a
    iget-object v0, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1553
    .line 1554
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 1555
    .line 1556
    .line 1557
    move-result-object v1

    .line 1558
    check-cast v1, Ltwu;

    .line 1559
    .line 1560
    check-cast v0, Lqbo;

    .line 1561
    .line 1562
    invoke-virtual {v0, v1}, Lqbo;->d(Ltwu;)Lycb;

    .line 1563
    .line 1564
    .line 1565
    move-result-object v0

    .line 1566
    return-object v0

    .line 1567
    :pswitch_11
    move-object/from16 v2, p1

    .line 1568
    .line 1569
    check-cast v2, Luhz;

    .line 1570
    .line 1571
    iget-object v1, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1572
    .line 1573
    if-eqz v2, :cond_1b

    .line 1574
    .line 1575
    iget-object v3, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1576
    .line 1577
    move-object v4, v3

    .line 1578
    iget-object v3, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1579
    .line 1580
    check-cast v1, Lgaf;

    .line 1581
    .line 1582
    invoke-virtual {v1}, Lgaf;->h()Lycb;

    .line 1583
    .line 1584
    .line 1585
    move-result-object v0

    .line 1586
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 1587
    .line 1588
    .line 1589
    move-result-object v6

    .line 1590
    new-instance v0, Lgaa;

    .line 1591
    .line 1592
    check-cast v4, Lukc;

    .line 1593
    .line 1594
    const/4 v5, 0x0

    .line 1595
    invoke-direct/range {v0 .. v5}, Lgaa;-><init>(Lgaf;Luhz;Luhx;Lukc;I)V

    .line 1596
    .line 1597
    .line 1598
    iget-object v1, v1, Lgaf;->e:Lyce;

    .line 1599
    .line 1600
    invoke-virtual {v6, v0, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 1601
    .line 1602
    .line 1603
    move-result-object v0

    .line 1604
    return-object v0

    .line 1605
    :cond_1b
    sget-object v0, Lgaf;->a:Lxhg;

    .line 1606
    .line 1607
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 1608
    .line 1609
    .line 1610
    move-result-object v0

    .line 1611
    check-cast v0, Lxhd;

    .line 1612
    .line 1613
    const/16 v2, 0x12d

    .line 1614
    .line 1615
    const-string v3, "MddSuperpacks.java"

    .line 1616
    .line 1617
    const-string v4, "com/google/android/apps/inputmethod/libs/dataservice/superpacks/mdd/MddSuperpacks"

    .line 1618
    .line 1619
    const-string v5, "syncInternal"

    .line 1620
    .line 1621
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1622
    .line 1623
    .line 1624
    move-result-object v0

    .line 1625
    check-cast v0, Lxhd;

    .line 1626
    .line 1627
    check-cast v1, Lgaf;

    .line 1628
    .line 1629
    iget-object v1, v1, Lgaf;->c:Lfzt;

    .line 1630
    .line 1631
    const-string v2, "Nothing to sync for %s because manifest missing"

    .line 1632
    .line 1633
    iget-object v1, v1, Lfzt;->a:Ljava/lang/String;

    .line 1634
    .line 1635
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1636
    .line 1637
    .line 1638
    sget-object v0, Lxed;->a:Lwyx;

    .line 1639
    .line 1640
    invoke-static {v0, v0, v7, v7, v12}, Luiu;->h(Ljava/util/Collection;Ljava/util/Collection;[B[BZ)Luiu;

    .line 1641
    .line 1642
    .line 1643
    move-result-object v0

    .line 1644
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1645
    .line 1646
    .line 1647
    move-result-object v0

    .line 1648
    return-object v0

    .line 1649
    :pswitch_12
    const/16 v19, 0x8

    .line 1650
    .line 1651
    move-object/from16 v1, p1

    .line 1652
    .line 1653
    check-cast v1, Ljava/lang/Integer;

    .line 1654
    .line 1655
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 1656
    .line 1657
    .line 1658
    move-result v1

    .line 1659
    iget-object v2, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1660
    .line 1661
    if-eq v1, v12, :cond_1d

    .line 1662
    .line 1663
    const/4 v7, 0x2

    .line 1664
    if-eq v1, v7, :cond_1e

    .line 1665
    .line 1666
    if-eq v1, v8, :cond_1c

    .line 1667
    .line 1668
    check-cast v2, Lfnr;

    .line 1669
    .line 1670
    invoke-virtual {v2, v5}, Lfnr;->f(I)V

    .line 1671
    .line 1672
    .line 1673
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 1674
    .line 1675
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1676
    .line 1677
    .line 1678
    move-result-object v0

    .line 1679
    return-object v0

    .line 1680
    :cond_1c
    check-cast v2, Lfnr;

    .line 1681
    .line 1682
    const/4 v6, 0x4

    .line 1683
    invoke-virtual {v2, v6}, Lfnr;->f(I)V

    .line 1684
    .line 1685
    .line 1686
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 1687
    .line 1688
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 1689
    .line 1690
    .line 1691
    move-result-object v0

    .line 1692
    return-object v0

    .line 1693
    :cond_1d
    move-object v1, v2

    .line 1694
    check-cast v1, Lfnr;

    .line 1695
    .line 1696
    const/4 v7, 0x2

    .line 1697
    invoke-virtual {v1, v7}, Lfnr;->f(I)V

    .line 1698
    .line 1699
    .line 1700
    :cond_1e
    iget-object v1, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1701
    .line 1702
    iget-object v0, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1703
    .line 1704
    move-object v3, v1

    .line 1705
    check-cast v3, Lepi;

    .line 1706
    .line 1707
    iget v4, v3, Lepi;->d:I

    .line 1708
    .line 1709
    iget v3, v3, Lepi;->c:I

    .line 1710
    .line 1711
    sget-object v5, Lfno;->a:Locc;

    .line 1712
    .line 1713
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1714
    .line 1715
    .line 1716
    move-result-object v3

    .line 1717
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1718
    .line 1719
    .line 1720
    move-result-object v4

    .line 1721
    const-string v7, "requestDownloadableFeature: request id: %d, version: %d"

    .line 1722
    .line 1723
    invoke-virtual {v5, v7, v3, v4}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1724
    .line 1725
    .line 1726
    move-object v3, v0

    .line 1727
    check-cast v3, Lfnz;

    .line 1728
    .line 1729
    iget-object v0, v3, Lfnz;->c:Lfno;

    .line 1730
    .line 1731
    :try_start_0
    iget-object v0, v0, Lfno;->b:Lepa;

    .line 1732
    .line 1733
    move-object v4, v1

    .line 1734
    check-cast v4, Lepi;

    .line 1735
    .line 1736
    invoke-interface {v0, v4, v2}, Lepa;->e(Lepi;Lepj;)Lycb;

    .line 1737
    .line 1738
    .line 1739
    move-result-object v0

    .line 1740
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 1741
    .line 1742
    .line 1743
    move-result-object v0

    .line 1744
    new-instance v4, Lfdi;

    .line 1745
    .line 1746
    const/4 v5, 0x4

    .line 1747
    invoke-direct {v4, v1, v5}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 1748
    .line 1749
    .line 1750
    sget-object v5, Lyav;->a:Lyav;

    .line 1751
    .line 1752
    invoke-virtual {v0, v4, v5}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 1753
    .line 1754
    .line 1755
    move-result-object v0

    .line 1756
    new-instance v4, Lepm;

    .line 1757
    .line 1758
    move/from16 v7, v19

    .line 1759
    .line 1760
    invoke-direct {v4, v1, v7}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 1761
    .line 1762
    .line 1763
    invoke-virtual {v0, v6, v4, v5}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 1764
    .line 1765
    .line 1766
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 1767
    goto :goto_c

    .line 1768
    :catchall_0
    move-exception v0

    .line 1769
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 1770
    .line 1771
    .line 1772
    move-result-object v0

    .line 1773
    :goto_c
    new-instance v1, Lfdi;

    .line 1774
    .line 1775
    const/4 v4, 0x6

    .line 1776
    invoke-direct {v1, v2, v4}, Lfdi;-><init>(Ljava/lang/Object;I)V

    .line 1777
    .line 1778
    .line 1779
    iget-object v2, v3, Lfnz;->b:Lycf;

    .line 1780
    .line 1781
    invoke-static {v0, v1, v2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 1782
    .line 1783
    .line 1784
    move-result-object v0

    .line 1785
    return-object v0

    .line 1786
    :pswitch_13
    move-object/from16 v1, p1

    .line 1787
    .line 1788
    check-cast v1, Ljava/lang/Void;

    .line 1789
    .line 1790
    iget-object v1, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1791
    .line 1792
    sget-object v2, Lfnz;->a:Locc;

    .line 1793
    .line 1794
    check-cast v1, Lfnz;

    .line 1795
    .line 1796
    iget-object v3, v1, Lfnz;->e:Lfnt;

    .line 1797
    .line 1798
    invoke-interface {v3}, Lfnt;->f()Ljava/lang/String;

    .line 1799
    .line 1800
    .line 1801
    move-result-object v3

    .line 1802
    iget-object v1, v1, Lfnz;->d:Ljava/lang/String;

    .line 1803
    .line 1804
    const-string v4, "%s runInference %s start."

    .line 1805
    .line 1806
    invoke-virtual {v2, v4, v3, v1}, Locc;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1807
    .line 1808
    .line 1809
    iget-object v1, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1810
    .line 1811
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1812
    .line 1813
    invoke-interface {v0, v1}, Leph;->b(Ljava/lang/Object;)Lycb;

    .line 1814
    .line 1815
    .line 1816
    move-result-object v0

    .line 1817
    return-object v0

    .line 1818
    :pswitch_14
    move-object/from16 v3, p1

    .line 1819
    .line 1820
    check-cast v3, Leph;

    .line 1821
    .line 1822
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 1823
    .line 1824
    .line 1825
    move-result-object v1

    .line 1826
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 1827
    .line 1828
    .line 1829
    move-result-wide v7

    .line 1830
    iget-object v2, v0, Lfnx;->b:Ljava/lang/Object;

    .line 1831
    .line 1832
    move-object v9, v2

    .line 1833
    check-cast v9, Lfnz;

    .line 1834
    .line 1835
    iget-object v1, v9, Lfnz;->e:Lfnt;

    .line 1836
    .line 1837
    invoke-interface {v1}, Lfnt;->a()I

    .line 1838
    .line 1839
    .line 1840
    move-result v10

    .line 1841
    invoke-interface {v1}, Lfnt;->i()Z

    .line 1842
    .line 1843
    .line 1844
    move-result v1

    .line 1845
    invoke-virtual {v9, v3, v1}, Lfnz;->g(Leph;Z)Lycb;

    .line 1846
    .line 1847
    .line 1848
    move-result-object v1

    .line 1849
    invoke-static {v1}, Lorm;->i(Lycb;)Lorm;

    .line 1850
    .line 1851
    .line 1852
    move-result-object v11

    .line 1853
    iget-object v4, v0, Lfnx;->a:Ljava/lang/Object;

    .line 1854
    .line 1855
    new-instance v1, Lfnx;

    .line 1856
    .line 1857
    const/4 v5, 0x1

    .line 1858
    const/4 v6, 0x0

    .line 1859
    invoke-direct/range {v1 .. v6}, Lfnx;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1860
    .line 1861
    .line 1862
    sget-object v2, Lyav;->a:Lyav;

    .line 1863
    .line 1864
    invoke-virtual {v11, v1, v2}, Lorm;->t(Lyah;Ljava/util/concurrent/Executor;)Lorm;

    .line 1865
    .line 1866
    .line 1867
    move-result-object v1

    .line 1868
    iget-object v0, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1869
    .line 1870
    iget-object v3, v9, Lfnz;->b:Lycf;

    .line 1871
    .line 1872
    check-cast v0, Lj$/time/Duration;

    .line 1873
    .line 1874
    invoke-virtual {v1, v0, v3}, Lorm;->u(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lorm;

    .line 1875
    .line 1876
    .line 1877
    move-result-object v0

    .line 1878
    new-instance v1, Lfny;

    .line 1879
    .line 1880
    invoke-direct {v1, v9, v10, v7, v8}, Lfny;-><init>(Lfnz;IJ)V

    .line 1881
    .line 1882
    .line 1883
    invoke-virtual {v0, v1, v2}, Lorm;->F(Lybn;Ljava/util/concurrent/Executor;)V

    .line 1884
    .line 1885
    .line 1886
    return-object v0

    .line 1887
    :cond_1f
    iget-object v2, v0, Lfnx;->c:Ljava/lang/Object;

    .line 1888
    .line 1889
    check-cast v2, Lkso;

    .line 1890
    .line 1891
    iget-object v2, v2, Lkso;->a:Landroid/content/Context;

    .line 1892
    .line 1893
    const v3, 0x7f1416c0

    .line 1894
    .line 1895
    .line 1896
    invoke-virtual {v2, v3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 1897
    .line 1898
    .line 1899
    move-result-object v3

    .line 1900
    new-instance v4, Landroid/content/Intent;

    .line 1901
    .line 1902
    invoke-direct {v4}, Landroid/content/Intent;-><init>()V

    .line 1903
    .line 1904
    .line 1905
    const-class v6, Lksm;

    .line 1906
    .line 1907
    invoke-virtual {v4, v2, v6}, Landroid/content/Intent;->setClass(Landroid/content/Context;Ljava/lang/Class;)Landroid/content/Intent;

    .line 1908
    .line 1909
    .line 1910
    const-string v6, "language_tag"

    .line 1911
    .line 1912
    iget-object v1, v1, Lskw;->n:Ljava/lang/String;

    .line 1913
    .line 1914
    invoke-virtual {v4, v6, v1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 1915
    .line 1916
    .line 1917
    sget-object v1, Lvhq;->a:Landroid/content/ClipData;

    .line 1918
    .line 1919
    invoke-virtual {v4}, Landroid/content/Intent;->getComponent()Landroid/content/ComponentName;

    .line 1920
    .line 1921
    .line 1922
    move-result-object v1

    .line 1923
    if-eqz v1, :cond_20

    .line 1924
    .line 1925
    move v1, v12

    .line 1926
    goto :goto_d

    .line 1927
    :cond_20
    const/4 v1, 0x0

    .line 1928
    :goto_d
    const-string v6, "Must set component on Intent."

    .line 1929
    .line 1930
    invoke-static {v1, v6}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 1931
    .line 1932
    .line 1933
    const/4 v1, 0x0

    .line 1934
    invoke-static {v1, v12}, Lvhq;->a(II)Z

    .line 1935
    .line 1936
    .line 1937
    move-result v6

    .line 1938
    const/high16 v1, 0x4000000

    .line 1939
    .line 1940
    const/high16 v7, 0x4c000000    # 3.3554432E7f

    .line 1941
    .line 1942
    if-eqz v6, :cond_21

    .line 1943
    .line 1944
    invoke-static {v7, v1}, Lvhq;->a(II)Z

    .line 1945
    .line 1946
    .line 1947
    move-result v6

    .line 1948
    xor-int/2addr v6, v12

    .line 1949
    const-string v9, "Cannot set mutability flags if PendingIntent.FLAG_IMMUTABLE is set."

    .line 1950
    .line 1951
    invoke-static {v6, v9}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 1952
    .line 1953
    .line 1954
    goto :goto_e

    .line 1955
    :cond_21
    invoke-static {v7, v1}, Lvhq;->a(II)Z

    .line 1956
    .line 1957
    .line 1958
    move-result v6

    .line 1959
    const-string v9, "Must set PendingIntent.FLAG_IMMUTABLE for SDK >= 23 if no parts of intent are mutable."

    .line 1960
    .line 1961
    invoke-static {v6, v9}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 1962
    .line 1963
    .line 1964
    :goto_e
    new-instance v6, Landroid/content/Intent;

    .line 1965
    .line 1966
    invoke-direct {v6, v4}, Landroid/content/Intent;-><init>(Landroid/content/Intent;)V

    .line 1967
    .line 1968
    .line 1969
    invoke-static {v7, v1}, Lvhq;->a(II)Z

    .line 1970
    .line 1971
    .line 1972
    move-result v1

    .line 1973
    if-nez v1, :cond_26

    .line 1974
    .line 1975
    invoke-virtual {v6}, Landroid/content/Intent;->getPackage()Ljava/lang/String;

    .line 1976
    .line 1977
    .line 1978
    move-result-object v1

    .line 1979
    if-nez v1, :cond_22

    .line 1980
    .line 1981
    invoke-virtual {v6}, Landroid/content/Intent;->getComponent()Landroid/content/ComponentName;

    .line 1982
    .line 1983
    .line 1984
    move-result-object v1

    .line 1985
    invoke-virtual {v1}, Landroid/content/ComponentName;->getPackageName()Ljava/lang/String;

    .line 1986
    .line 1987
    .line 1988
    move-result-object v1

    .line 1989
    invoke-virtual {v6, v1}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 1990
    .line 1991
    .line 1992
    :cond_22
    const/4 v1, 0x0

    .line 1993
    invoke-static {v1, v8}, Lvhq;->a(II)Z

    .line 1994
    .line 1995
    .line 1996
    move-result v4

    .line 1997
    const-string v8, ""

    .line 1998
    .line 1999
    if-nez v4, :cond_23

    .line 2000
    .line 2001
    invoke-virtual {v6}, Landroid/content/Intent;->getAction()Ljava/lang/String;

    .line 2002
    .line 2003
    .line 2004
    move-result-object v4

    .line 2005
    if-nez v4, :cond_23

    .line 2006
    .line 2007
    invoke-virtual {v6, v8}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 2008
    .line 2009
    .line 2010
    :cond_23
    const/16 v4, 0x9

    .line 2011
    .line 2012
    invoke-static {v1, v4}, Lvhq;->a(II)Z

    .line 2013
    .line 2014
    .line 2015
    move-result v4

    .line 2016
    if-nez v4, :cond_24

    .line 2017
    .line 2018
    invoke-virtual {v6}, Landroid/content/Intent;->getCategories()Ljava/util/Set;

    .line 2019
    .line 2020
    .line 2021
    move-result-object v4

    .line 2022
    if-nez v4, :cond_24

    .line 2023
    .line 2024
    invoke-virtual {v6, v8}, Landroid/content/Intent;->addCategory(Ljava/lang/String;)Landroid/content/Intent;

    .line 2025
    .line 2026
    .line 2027
    :cond_24
    invoke-static {v1, v5}, Lvhq;->a(II)Z

    .line 2028
    .line 2029
    .line 2030
    move-result v4

    .line 2031
    if-nez v4, :cond_25

    .line 2032
    .line 2033
    invoke-virtual {v6}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    .line 2034
    .line 2035
    .line 2036
    move-result-object v4

    .line 2037
    if-nez v4, :cond_25

    .line 2038
    .line 2039
    sget-object v4, Landroid/net/Uri;->EMPTY:Landroid/net/Uri;

    .line 2040
    .line 2041
    const-string v5, "*/*"

    .line 2042
    .line 2043
    invoke-virtual {v6, v4, v5}, Landroid/content/Intent;->setDataAndType(Landroid/net/Uri;Ljava/lang/String;)Landroid/content/Intent;

    .line 2044
    .line 2045
    .line 2046
    :cond_25
    const/16 v4, 0x11

    .line 2047
    .line 2048
    invoke-static {v1, v4}, Lvhq;->a(II)Z

    .line 2049
    .line 2050
    .line 2051
    move-result v1

    .line 2052
    if-nez v1, :cond_26

    .line 2053
    .line 2054
    invoke-virtual {v6}, Landroid/content/Intent;->getClipData()Landroid/content/ClipData;

    .line 2055
    .line 2056
    .line 2057
    move-result-object v1

    .line 2058
    if-nez v1, :cond_26

    .line 2059
    .line 2060
    sget-object v1, Lvhq;->a:Landroid/content/ClipData;

    .line 2061
    .line 2062
    invoke-virtual {v6, v1}, Landroid/content/Intent;->setClipData(Landroid/content/ClipData;)V

    .line 2063
    .line 2064
    .line 2065
    :cond_26
    iget-object v0, v0, Lfnx;->b:Ljava/lang/Object;

    .line 2066
    .line 2067
    const/16 v1, 0x3039

    .line 2068
    .line 2069
    invoke-static {v2, v1, v6, v7}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    .line 2070
    .line 2071
    .line 2072
    move-result-object v1

    .line 2073
    check-cast v0, Lbjz;

    .line 2074
    .line 2075
    const v2, 0x7f0805f4

    .line 2076
    .line 2077
    .line 2078
    invoke-virtual {v0, v2, v3, v1}, Lbjz;->d(ILjava/lang/CharSequence;Landroid/app/PendingIntent;)V

    .line 2079
    .line 2080
    .line 2081
    sget-object v0, Lybx;->a:Lycb;

    .line 2082
    .line 2083
    return-object v0

    .line 2084
    nop

    .line 2085
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 2086
    .line 2087
    .line 2088
    .line 2089
    .line 2090
    .line 2091
    .line 2092
    .line 2093
    .line 2094
    .line 2095
    .line 2096
    .line 2097
    .line 2098
    .line 2099
    .line 2100
    .line 2101
    .line 2102
    .line 2103
    .line 2104
    .line 2105
    .line 2106
    .line 2107
    .line 2108
    .line 2109
    .line 2110
    .line 2111
    .line 2112
    .line 2113
    .line 2114
    .line 2115
    .line 2116
    .line 2117
    .line 2118
    .line 2119
    .line 2120
    .line 2121
    .line 2122
    .line 2123
    .line 2124
    .line 2125
    .line 2126
    .line 2127
    .line 2128
    .line 2129
    :pswitch_data_1
    .packed-switch 0x5
        :pswitch_7
        :pswitch_7
        :pswitch_7
        :pswitch_7
        :pswitch_7
        :pswitch_7
        :pswitch_7
    .end packed-switch
.end method
