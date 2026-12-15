.class public final synthetic Lhyj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lhyj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhyj;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lhyj;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lhyj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lhyj;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhyj;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lhyj;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 10
    .line 11
    move-object v1, v0

    .line 12
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;

    .line 13
    .line 14
    invoke-virtual {v1, v3}, Lcom/google/android/apps/inputmethod/libs/handwriting/ime/HandwritingIme;->J(Z)V

    .line 15
    .line 16
    .line 17
    const/16 v1, -0x27b9

    .line 18
    .line 19
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-static {v1, p0}, Lojj;->e(ILjava/lang/Object;)Lojj;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;

    .line 26
    .line 27
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/handwriting/JapaneseHandwritingIme;->G:Lpac;

    .line 28
    .line 29
    invoke-interface {v0, p0}, Lpac;->h(Lojj;)V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :pswitch_0
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v0, Lpbv;

    .line 36
    .line 37
    iget-object v0, v0, Lpbv;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 40
    .line 41
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->G:Lpac;

    .line 42
    .line 43
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 44
    .line 45
    invoke-interface {v0, p0}, Lpac;->M(Ljava/lang/CharSequence;)V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :pswitch_1
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 50
    .line 51
    check-cast v0, Lpbv;

    .line 52
    .line 53
    iget-object v0, v0, Lpbv;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 56
    .line 57
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->G:Lpac;

    .line 58
    .line 59
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Lojj;

    .line 62
    .line 63
    invoke-interface {v0, p0}, Lpac;->h(Lojj;)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :pswitch_2
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast v0, Lpbv;

    .line 70
    .line 71
    iget-object v0, v0, Lpbv;->a:Ljava/lang/Object;

    .line 72
    .line 73
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 74
    .line 75
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->G:Lpac;

    .line 76
    .line 77
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {v0, p0}, Lpac;->H(Ljava/lang/CharSequence;)V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :pswitch_3
    new-instance v0, Lhzy;

    .line 84
    .line 85
    iget-object v1, p0, Lhyj;->b:Ljava/lang/Object;

    .line 86
    .line 87
    const/16 v2, 0x14

    .line 88
    .line 89
    invoke-direct {v0, v1, v2}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 90
    .line 91
    .line 92
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 93
    .line 94
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->G:Lpac;

    .line 95
    .line 96
    iget-object v3, v1, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->k:Lrrg;

    .line 97
    .line 98
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->g:Lpbq;

    .line 99
    .line 100
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast p0, Lojj;

    .line 103
    .line 104
    invoke-static {p0, v1, v3, v2, v0}, Lnrp;->J(Lojj;Lpbq;Lrrg;Lpac;Ljava/lang/Runnable;)Z

    .line 105
    .line 106
    .line 107
    return-void

    .line 108
    :pswitch_4
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 109
    .line 110
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 111
    .line 112
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->k:Lrrg;

    .line 113
    .line 114
    invoke-virtual {v1}, Lrrg;->b()V

    .line 115
    .line 116
    .line 117
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->G:Lpac;

    .line 118
    .line 119
    invoke-interface {v0}, Lpac;->b()V

    .line 120
    .line 121
    .line 122
    invoke-interface {v0}, Lpac;->j()V

    .line 123
    .line 124
    .line 125
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast p0, Lozm;

    .line 128
    .line 129
    iget-object p0, p0, Lozm;->a:Ljava/lang/CharSequence;

    .line 130
    .line 131
    invoke-interface {v0, p0}, Lpac;->H(Ljava/lang/CharSequence;)V

    .line 132
    .line 133
    .line 134
    invoke-interface {v0}, Lpac;->i()V

    .line 135
    .line 136
    .line 137
    return-void

    .line 138
    :pswitch_5
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast v0, Lqgq;

    .line 141
    .line 142
    iget-object v1, v0, Lqgq;->c:Ljava/lang/CharSequence;

    .line 143
    .line 144
    iget v2, v0, Lqgq;->b:I

    .line 145
    .line 146
    iget v0, v0, Lqgq;->a:I

    .line 147
    .line 148
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;

    .line 151
    .line 152
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/mozc/ime/SimpleJapaneseIme;->G:Lpac;

    .line 153
    .line 154
    invoke-interface {p0, v0, v2, v1, v3}, Lpac;->K(IILjava/lang/CharSequence;Z)V

    .line 155
    .line 156
    .line 157
    return-void

    .line 158
    :pswitch_6
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 159
    .line 160
    move-object v1, v0

    .line 161
    check-cast v1, Lile;

    .line 162
    .line 163
    iget-object v1, v1, Lile;->d:Limq;

    .line 164
    .line 165
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 166
    .line 167
    const-string v2, "MozcShortcutsDataHandler.java"

    .line 168
    .line 169
    monitor-enter v1

    .line 170
    :try_start_0
    invoke-static {p0}, Lilg;->c(Ljava/util/List;)V

    .line 171
    .line 172
    .line 173
    invoke-static {p0}, Lilg;->f(Ljava/util/List;)[B

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    move-object v4, v0

    .line 178
    check-cast v4, Lile;

    .line 179
    .line 180
    iget-object v4, v4, Lile;->e:[B

    .line 181
    .line 182
    invoke-static {v3, v4}, Ljava/util/Arrays;->equals([B[B)Z

    .line 183
    .line 184
    .line 185
    move-result v4

    .line 186
    if-eqz v4, :cond_0

    .line 187
    .line 188
    monitor-exit v1

    .line 189
    return-void

    .line 190
    :cond_0
    check-cast v0, Lile;

    .line 191
    .line 192
    iput-object v3, v0, Lile;->e:[B

    .line 193
    .line 194
    sget-object v0, Lile;->a:Lxin;

    .line 195
    .line 196
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    check-cast v0, Lxij;

    .line 201
    .line 202
    const-string v3, "com/google/android/apps/inputmethod/libs/mozc/ime/MozcShortcutsDataHandler"

    .line 203
    .line 204
    const-string v4, "maybeImportUserDictionary"

    .line 205
    .line 206
    const/16 v5, 0x8c

    .line 207
    .line 208
    invoke-interface {v0, v3, v4, v5, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    check-cast v0, Lxij;

    .line 213
    .line 214
    const-string v2, "Shortcut importer identified %s records"

    .line 215
    .line 216
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 217
    .line 218
    .line 219
    move-result v3

    .line 220
    invoke-interface {v0, v2, v3}, Lxij;->u(Ljava/lang/String;I)V

    .line 221
    .line 222
    .line 223
    const-string v0, "__auto_imported_android_shortcuts_dictionary"

    .line 224
    .line 225
    sget-object v2, Lmmb;->a:Lmmb;

    .line 226
    .line 227
    invoke-static {p0, v2}, Lilg;->b(Ljava/util/List;Lmmb;)Lwyx;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    invoke-virtual {v1, v0, p0}, Limq;->a(Ljava/lang/String;Ljava/util/List;)V

    .line 232
    .line 233
    .line 234
    monitor-exit v1

    .line 235
    return-void

    .line 236
    :goto_0
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 237
    throw p0

    .line 238
    :catchall_0
    move-exception p0

    .line 239
    goto :goto_0

    .line 240
    :pswitch_7
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 241
    .line 242
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 243
    .line 244
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->c:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 245
    .line 246
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 247
    .line 248
    iget-object v1, v0, Lgba;->A:Lgcm;

    .line 249
    .line 250
    if-eqz v1, :cond_9

    .line 251
    .line 252
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 253
    .line 254
    sget-object v4, Lrbq;->f:Lrbq;

    .line 255
    .line 256
    if-ne p0, v4, :cond_1

    .line 257
    .line 258
    sget-object v2, Lzet;->a:Lzet;

    .line 259
    .line 260
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 261
    .line 262
    .line 263
    move-result-object v2

    .line 264
    sget-object v4, Lgbn;->B:Lomh;

    .line 265
    .line 266
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v4

    .line 270
    check-cast v4, Ljava/lang/Double;

    .line 271
    .line 272
    invoke-virtual {v4}, Ljava/lang/Double;->floatValue()F

    .line 273
    .line 274
    .line 275
    move-result v4

    .line 276
    invoke-virtual {v2}, Laawz;->O()V

    .line 277
    .line 278
    .line 279
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 280
    .line 281
    check-cast v5, Lzet;

    .line 282
    .line 283
    iget v6, v5, Lzet;->b:I

    .line 284
    .line 285
    or-int/2addr v6, v3

    .line 286
    iput v6, v5, Lzet;->b:I

    .line 287
    .line 288
    iput v4, v5, Lzet;->c:F

    .line 289
    .line 290
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 291
    .line 292
    .line 293
    move-result-object v2

    .line 294
    check-cast v2, Lzet;

    .line 295
    .line 296
    :cond_1
    iget-object v0, v0, Lgba;->g:Lgct;

    .line 297
    .line 298
    if-nez v2, :cond_2

    .line 299
    .line 300
    sget-object v2, Lzdr;->a:Lzdr;

    .line 301
    .line 302
    goto :goto_1

    .line 303
    :cond_2
    sget-object v4, Lzdr;->a:Lzdr;

    .line 304
    .line 305
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 306
    .line 307
    .line 308
    move-result-object v4

    .line 309
    invoke-virtual {v4}, Laawz;->O()V

    .line 310
    .line 311
    .line 312
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 313
    .line 314
    check-cast v5, Lzdr;

    .line 315
    .line 316
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    iput-object v2, v5, Lzdr;->c:Lzet;

    .line 320
    .line 321
    iget v2, v5, Lzdr;->b:I

    .line 322
    .line 323
    or-int/2addr v2, v3

    .line 324
    iput v2, v5, Lzdr;->b:I

    .line 325
    .line 326
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 327
    .line 328
    .line 329
    move-result-object v2

    .line 330
    check-cast v2, Lzdr;

    .line 331
    .line 332
    :goto_1
    iget-object v0, v0, Lgct;->a:Lcom/google/android/keyboard/client/delight5/Decoder;

    .line 333
    .line 334
    invoke-virtual {v0, v2}, Lcom/google/android/keyboard/client/delight5/Decoder;->checkGenAiTriggerCondition(Lzdr;)Lzds;

    .line 335
    .line 336
    .line 337
    move-result-object v0

    .line 338
    iget v2, v0, Lzds;->b:I

    .line 339
    .line 340
    and-int/2addr v2, v3

    .line 341
    if-eqz v2, :cond_9

    .line 342
    .line 343
    iget-object v0, v0, Lzds;->c:Lzeu;

    .line 344
    .line 345
    if-nez v0, :cond_3

    .line 346
    .line 347
    sget-object v0, Lzeu;->a:Lzeu;

    .line 348
    .line 349
    :cond_3
    check-cast p0, Lrbq;

    .line 350
    .line 351
    invoke-virtual {v1, v0, p0}, Lgcm;->j(Lzeu;Lrbq;)V

    .line 352
    .line 353
    .line 354
    return-void

    .line 355
    :pswitch_8
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 356
    .line 357
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 358
    .line 359
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 360
    .line 361
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->K(Ljava/lang/Runnable;)V

    .line 362
    .line 363
    .line 364
    return-void

    .line 365
    :pswitch_9
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 366
    .line 367
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 368
    .line 369
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 370
    .line 371
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->K(Ljava/lang/Runnable;)V

    .line 372
    .line 373
    .line 374
    return-void

    .line 375
    :pswitch_a
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 376
    .line 377
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;

    .line 378
    .line 379
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->N()Z

    .line 380
    .line 381
    .line 382
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->s:Lgcc;

    .line 383
    .line 384
    iget-object v5, v4, Lgcc;->a:Ljava/lang/Object;

    .line 385
    .line 386
    sget-object v6, Lgcb;->a:Lgcb;

    .line 387
    .line 388
    iput-object v6, v4, Lgcc;->a:Ljava/lang/Object;

    .line 389
    .line 390
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->y:Lrrg;

    .line 391
    .line 392
    invoke-virtual {v4}, Lrrg;->b()V

    .line 393
    .line 394
    .line 395
    iput-object v2, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->f:Ljava/lang/Runnable;

    .line 396
    .line 397
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 398
    .line 399
    move-object v4, p0

    .line 400
    check-cast v4, Lpgc;

    .line 401
    .line 402
    iget-object v4, v4, Lpgc;->i:Lpgb;

    .line 403
    .line 404
    sget-object v6, Lpgb;->h:Lpgb;

    .line 405
    .line 406
    if-ne v4, v6, :cond_4

    .line 407
    .line 408
    const/16 v4, 0xb

    .line 409
    .line 410
    goto :goto_2

    .line 411
    :cond_4
    const/4 v4, 0x5

    .line 412
    :goto_2
    check-cast v5, Lgcb;

    .line 413
    .line 414
    invoke-virtual {v0, v3, v5, v4}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->C(ZLgcb;I)Lpgo;

    .line 415
    .line 416
    .line 417
    iget-object v4, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->d:Ljzh;

    .line 418
    .line 419
    if-eqz v4, :cond_5

    .line 420
    .line 421
    iget-boolean v4, v4, Ljzh;->c:Z

    .line 422
    .line 423
    if-eqz v4, :cond_5

    .line 424
    .line 425
    sget-object p0, Lrbm;->b:Lomh;

    .line 426
    .line 427
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 428
    .line 429
    .line 430
    move-result-object p0

    .line 431
    check-cast p0, Ljava/lang/Boolean;

    .line 432
    .line 433
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 434
    .line 435
    .line 436
    move-result p0

    .line 437
    if-eqz p0, :cond_6

    .line 438
    .line 439
    invoke-virtual {v0, v1}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->H(Z)V

    .line 440
    .line 441
    .line 442
    goto :goto_3

    .line 443
    :cond_5
    const-wide/16 v4, 0x0

    .line 444
    .line 445
    invoke-virtual {v0, v3, v4, v5, v1}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->E(ZJZ)V

    .line 446
    .line 447
    .line 448
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->G:Lpac;

    .line 449
    .line 450
    new-instance v3, Lqey;

    .line 451
    .line 452
    const/16 v4, -0x278e

    .line 453
    .line 454
    const v5, 0x7fffffff

    .line 455
    .line 456
    .line 457
    invoke-direct {v3, v4, v2, p0, v5}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 458
    .line 459
    .line 460
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 461
    .line 462
    .line 463
    move-result-object p0

    .line 464
    invoke-interface {v1, p0}, Lpac;->h(Lojj;)V

    .line 465
    .line 466
    .line 467
    :cond_6
    :goto_3
    iget-boolean p0, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->v:Z

    .line 468
    .line 469
    if-eqz p0, :cond_9

    .line 470
    .line 471
    iget-object p0, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->x:Lgcm;

    .line 472
    .line 473
    iget-boolean p0, p0, Lgcm;->o:Z

    .line 474
    .line 475
    if-eqz p0, :cond_9

    .line 476
    .line 477
    sget-object p0, Lrbq;->g:Lrbq;

    .line 478
    .line 479
    iget-wide v1, v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->u:J

    .line 480
    .line 481
    invoke-virtual {v0, p0, v1, v2}, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->J(Lrbq;J)V

    .line 482
    .line 483
    .line 484
    return-void

    .line 485
    :pswitch_b
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 486
    .line 487
    move-object v3, v0

    .line 488
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

    .line 489
    .line 490
    iput-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ax:Lqpd;

    .line 491
    .line 492
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aN()V

    .line 493
    .line 494
    .line 495
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aO()V

    .line 496
    .line 497
    .line 498
    iget-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ao:Lphq;

    .line 499
    .line 500
    iget-object v4, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->am:Lskw;

    .line 501
    .line 502
    invoke-interface {v2, v4, v1}, Lphq;->g(Lskw;Z)Lycb;

    .line 503
    .line 504
    .line 505
    move-result-object v2

    .line 506
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 507
    .line 508
    new-instance v4, Lihc;

    .line 509
    .line 510
    check-cast p0, Landroid/os/Bundle;

    .line 511
    .line 512
    invoke-direct {v4, v3, p0}, Lihc;-><init>(Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;Landroid/os/Bundle;)V

    .line 513
    .line 514
    .line 515
    sget-object p0, Lnqi;->b:Lnqi;

    .line 516
    .line 517
    invoke-static {v2, v4, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 518
    .line 519
    .line 520
    move-result-object p0

    .line 521
    iput-object p0, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->au:Lycb;

    .line 522
    .line 523
    new-instance v2, Lfkj;

    .line 524
    .line 525
    const/16 v4, 0xe

    .line 526
    .line 527
    invoke-direct {v2, v3, p0, v4}, Lfkj;-><init>(Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;Lycb;I)V

    .line 528
    .line 529
    .line 530
    sget-object v4, Lnqi;->a:Lnqi;

    .line 531
    .line 532
    invoke-static {p0, v2, v4}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 533
    .line 534
    .line 535
    iget-object p0, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->ao:Lphq;

    .line 536
    .line 537
    iget-object v2, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->am:Lskw;

    .line 538
    .line 539
    check-cast p0, Lpiq;

    .line 540
    .line 541
    iget-object p0, p0, Lpiq;->G:Lazo;

    .line 542
    .line 543
    invoke-virtual {p0, v2}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 544
    .line 545
    .line 546
    move-result-object v3

    .line 547
    check-cast v3, Lazq;

    .line 548
    .line 549
    if-nez v3, :cond_7

    .line 550
    .line 551
    new-instance v3, Lazq;

    .line 552
    .line 553
    invoke-direct {v3, v1}, Lazq;-><init>(I)V

    .line 554
    .line 555
    .line 556
    invoke-virtual {p0, v2, v3}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    :cond_7
    invoke-virtual {v3, v0}, Lazq;->add(Ljava/lang/Object;)Z

    .line 560
    .line 561
    .line 562
    return-void

    .line 563
    :pswitch_c
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 564
    .line 565
    check-cast v0, Lku;

    .line 566
    .line 567
    invoke-virtual {v0}, Lku;->b()I

    .line 568
    .line 569
    .line 570
    move-result v0

    .line 571
    const/4 v1, -0x1

    .line 572
    if-eq v0, v1, :cond_9

    .line 573
    .line 574
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 575
    .line 576
    check-cast p0, Ligi;

    .line 577
    .line 578
    invoke-virtual {p0, v0}, Ligi;->z(I)Z

    .line 579
    .line 580
    .line 581
    return-void

    .line 582
    :pswitch_d
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 583
    .line 584
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 585
    .line 586
    check-cast p0, Lnyp;

    .line 587
    .line 588
    iget-object p0, p0, Lnyp;->a:Ljava/lang/Object;

    .line 589
    .line 590
    check-cast p0, Landroid/content/Context;

    .line 591
    .line 592
    check-cast v0, Llsl;

    .line 593
    .line 594
    invoke-static {p0, v0}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 595
    .line 596
    .line 597
    return-void

    .line 598
    :pswitch_e
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 599
    .line 600
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;

    .line 601
    .line 602
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNotice;->getVisibility()I

    .line 603
    .line 604
    .line 605
    move-result v0

    .line 606
    if-nez v0, :cond_9

    .line 607
    .line 608
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 609
    .line 610
    check-cast p0, Lhzt;

    .line 611
    .line 612
    iget v0, p0, Lhzt;->b:I

    .line 613
    .line 614
    iget-object p0, p0, Lhzt;->a:Lhyv;

    .line 615
    .line 616
    invoke-interface {p0, v0}, Lhyv;->d(I)V

    .line 617
    .line 618
    .line 619
    return-void

    .line 620
    :pswitch_f
    sget-object v0, Lhzs;->a:Lxhg;

    .line 621
    .line 622
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 623
    .line 624
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 625
    .line 626
    check-cast p0, Landroid/content/Context;

    .line 627
    .line 628
    check-cast v0, Landroid/content/Intent;

    .line 629
    .line 630
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 631
    .line 632
    .line 633
    goto :goto_4

    .line 634
    :pswitch_10
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 635
    .line 636
    check-cast v0, Lhzk;

    .line 637
    .line 638
    iget-object v0, v0, Lhzk;->e:Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 639
    .line 640
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->e:Liaq;

    .line 641
    .line 642
    if-eqz v0, :cond_8

    .line 643
    .line 644
    invoke-virtual {v0, v3}, Liaq;->w(Z)V

    .line 645
    .line 646
    .line 647
    :cond_8
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 648
    .line 649
    check-cast p0, Lj$/util/Optional;

    .line 650
    .line 651
    invoke-virtual {p0}, Lj$/util/Optional;->isPresent()Z

    .line 652
    .line 653
    .line 654
    move-result v0

    .line 655
    if-ne v3, v0, :cond_9

    .line 656
    .line 657
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 658
    .line 659
    .line 660
    move-result-object p0

    .line 661
    check-cast p0, Liao;

    .line 662
    .line 663
    iget-object p0, p0, Liao;->b:Ljava/lang/Runnable;

    .line 664
    .line 665
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 666
    .line 667
    .line 668
    goto :goto_4

    .line 669
    :pswitch_11
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 670
    .line 671
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;

    .line 672
    .line 673
    iget-boolean v0, v0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptKeyboard;->u:Z

    .line 674
    .line 675
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 676
    .line 677
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtensionView;

    .line 678
    .line 679
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptExtensionView;->a(Z)V

    .line 680
    .line 681
    .line 682
    goto :goto_4

    .line 683
    :pswitch_12
    iget-object v0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 684
    .line 685
    check-cast v0, Landroid/view/View;

    .line 686
    .line 687
    invoke-virtual {v0}, Landroid/view/View;->isAttachedToWindow()Z

    .line 688
    .line 689
    .line 690
    move-result v0

    .line 691
    if-eqz v0, :cond_9

    .line 692
    .line 693
    iget-object p0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 694
    .line 695
    sget-object v0, Lhwb;->a:Lxhg;

    .line 696
    .line 697
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 698
    .line 699
    .line 700
    move-result-object v0

    .line 701
    check-cast v0, Lxhd;

    .line 702
    .line 703
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/consent/JarvisConsentToggleController"

    .line 704
    .line 705
    const-string v2, "executeRequestRemoteView"

    .line 706
    .line 707
    const/16 v3, 0x166

    .line 708
    .line 709
    const-string v4, "JarvisConsentToggleController.java"

    .line 710
    .line 711
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 712
    .line 713
    .line 714
    move-result-object v0

    .line 715
    check-cast v0, Lxhd;

    .line 716
    .line 717
    const-string v1, "Consent toggle timeout. Hide the option."

    .line 718
    .line 719
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 720
    .line 721
    .line 722
    check-cast p0, Lhwb;

    .line 723
    .line 724
    const/16 v0, 0x8

    .line 725
    .line 726
    invoke-virtual {p0, v0}, Lhwb;->f(I)V

    .line 727
    .line 728
    .line 729
    goto :goto_4

    .line 730
    :pswitch_13
    iget-object v0, p0, Lhyj;->a:Ljava/lang/Object;

    .line 731
    .line 732
    move-object v1, v0

    .line 733
    check-cast v1, Lgvf;

    .line 734
    .line 735
    iget-object v1, v1, Lgvf;->a:Ljava/lang/Object;

    .line 736
    .line 737
    iget-object p0, p0, Lhyj;->b:Ljava/lang/Object;

    .line 738
    .line 739
    monitor-enter v1

    .line 740
    :try_start_1
    check-cast v0, Lgvf;

    .line 741
    .line 742
    iget-object v0, v0, Lgvf;->b:Ljava/lang/Object;

    .line 743
    .line 744
    invoke-interface {v0, p0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 745
    .line 746
    .line 747
    monitor-exit v1

    .line 748
    goto :goto_4

    .line 749
    :catchall_1
    move-exception p0

    .line 750
    monitor-exit v1

    .line 751
    throw p0

    .line 752
    :cond_9
    :goto_4
    return-void

    .line 753
    :pswitch_data_0
    .packed-switch 0x0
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
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
