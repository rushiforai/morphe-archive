.class public final synthetic Lgql;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lhgh;Lhgf;Lhfz;I)V
    .locals 0

    .line 14
    iput p4, p0, Lgql;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgql;->b:Ljava/lang/Object;

    iput-object p2, p0, Lgql;->a:Ljava/lang/Object;

    iput-object p3, p0, Lgql;->c:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Linf;Ljava/lang/String;I)V
    .locals 0

    .line 1
    iput p3, p0, Lgql;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lgql;->c:Ljava/lang/Object;

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-object p1, p0, Lgql;->a:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p2, p0, Lgql;->b:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 15
    iput p4, p0, Lgql;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgql;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgql;->c:Ljava/lang/Object;

    iput-object p3, p0, Lgql;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 16
    iput p4, p0, Lgql;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgql;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgql;->b:Ljava/lang/Object;

    iput-object p3, p0, Lgql;->a:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V
    .locals 0

    .line 17
    iput p4, p0, Lgql;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgql;->c:Ljava/lang/Object;

    iput-object p2, p0, Lgql;->a:Ljava/lang/Object;

    iput-object p3, p0, Lgql;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V
    .locals 0

    .line 18
    iput p4, p0, Lgql;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lgql;->a:Ljava/lang/Object;

    iput-object p2, p0, Lgql;->b:Ljava/lang/Object;

    iput-object p3, p0, Lgql;->c:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lgql;->$cid:I

    .line 4
    .line 5
    const/16 v2, 0xc

    .line 6
    .line 7
    const/16 v3, 0x8

    .line 8
    .line 9
    const/16 v4, 0xa

    .line 10
    .line 11
    const/4 v5, 0x4

    .line 12
    const/16 v6, 0x10

    .line 13
    .line 14
    const/4 v7, 0x2

    .line 15
    const/4 v8, 0x0

    .line 16
    const/4 v9, 0x0

    .line 17
    const/4 v10, 0x1

    .line 18
    packed-switch v1, :pswitch_data_0

    .line 19
    .line 20
    .line 21
    move-object/from16 v1, p1

    .line 22
    .line 23
    check-cast v1, Ljava/lang/Boolean;

    .line 24
    .line 25
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    iget-object v8, v0, Lgql;->a:Ljava/lang/Object;

    .line 30
    .line 31
    if-eqz v1, :cond_3c

    .line 32
    .line 33
    iget-object v1, v0, Lgql;->b:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast v0, Lszy;

    .line 38
    .line 39
    iget-object v2, v0, Lszy;->b:Labso;

    .line 40
    .line 41
    invoke-interface {v2}, Labso;->get()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Ltaa;

    .line 46
    .line 47
    iget-object v0, v0, Lszy;->e:Labso;

    .line 48
    .line 49
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Ltbm;

    .line 54
    .line 55
    invoke-interface {v0}, Ltbm;->b()V

    .line 56
    .line 57
    .line 58
    check-cast v1, Lwyx;

    .line 59
    .line 60
    check-cast v8, Lwyx;

    .line 61
    .line 62
    const v0, 0x7f14008c

    .line 63
    .line 64
    .line 65
    invoke-interface {v2, v8, v1, v0}, Ltaa;->m(Lwyx;Lwyx;I)Lwyx;

    .line 66
    .line 67
    .line 68
    move-result-object v8

    .line 69
    return-object v8

    .line 70
    :pswitch_0
    move-object/from16 v1, p1

    .line 71
    .line 72
    check-cast v1, Lwyx;

    .line 73
    .line 74
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 75
    .line 76
    iget-object v3, v0, Lgql;->a:Ljava/lang/Object;

    .line 77
    .line 78
    check-cast v2, Lwyh;

    .line 79
    .line 80
    invoke-virtual {v2, v3}, Lwyh;->d(Ljava/lang/Object;)Ljava/util/Set;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    if-eqz v1, :cond_1

    .line 85
    .line 86
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 87
    .line 88
    .line 89
    move-result v4

    .line 90
    if-nez v4, :cond_1

    .line 91
    .line 92
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 97
    .line 98
    .line 99
    move-result v4

    .line 100
    if-eqz v4, :cond_1

    .line 101
    .line 102
    iget-object v4, v0, Lgql;->c:Ljava/lang/Object;

    .line 103
    .line 104
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v5

    .line 108
    check-cast v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 109
    .line 110
    iget-object v6, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 111
    .line 112
    iget-object v6, v6, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 113
    .line 114
    check-cast v4, Lpiq;

    .line 115
    .line 116
    move-object v7, v3

    .line 117
    check-cast v7, Lskw;

    .line 118
    .line 119
    invoke-virtual {v4, v7, v6}, Lpiq;->ak(Lskw;Ljava/lang/String;)Z

    .line 120
    .line 121
    .line 122
    move-result v7

    .line 123
    if-nez v7, :cond_0

    .line 124
    .line 125
    iget v5, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->y:I

    .line 126
    .line 127
    invoke-virtual {v4, v5}, Lpiq;->al(I)Z

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    if-eqz v4, :cond_0

    .line 132
    .line 133
    invoke-interface {v2, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v4

    .line 137
    if-eqz v4, :cond_3c

    .line 138
    .line 139
    :cond_0
    goto :goto_0

    .line 140
    :cond_1
    move-object v8, v3

    .line 141
    return-object v8

    .line 142
    :pswitch_1
    move-object/from16 v1, p1

    .line 143
    .line 144
    check-cast v1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 145
    .line 146
    if-eqz v1, :cond_3c

    .line 147
    .line 148
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 149
    .line 150
    iget-object v3, v0, Lgql;->a:Ljava/lang/Object;

    .line 151
    .line 152
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast v0, Lpiq;

    .line 155
    .line 156
    check-cast v3, Lskw;

    .line 157
    .line 158
    check-cast v2, Ltuy;

    .line 159
    .line 160
    invoke-virtual {v0, v1, v3, v2}, Lpiq;->D(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lskw;Ltuy;)Lphx;

    .line 161
    .line 162
    .line 163
    move-result-object v8

    .line 164
    return-object v8

    .line 165
    :pswitch_2
    move-object/from16 v1, p1

    .line 166
    .line 167
    check-cast v1, Ljava/lang/Throwable;

    .line 168
    .line 169
    iget-object v2, v0, Lgql;->a:Ljava/lang/Object;

    .line 170
    .line 171
    invoke-interface {v2}, Lqib;->b()V

    .line 172
    .line 173
    .line 174
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 175
    .line 176
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast v0, Loso;

    .line 179
    .line 180
    check-cast v2, Ljava/lang/String;

    .line 181
    .line 182
    invoke-virtual {v0, v1, v2}, Loso;->i(Ljava/lang/Throwable;Ljava/lang/String;)Lovv;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    sget-object v2, Loso;->a:Locc;

    .line 187
    .line 188
    const-string v3, "generateResponseForTextStylization error: %s."

    .line 189
    .line 190
    invoke-virtual {v2, v3, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 191
    .line 192
    .line 193
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 194
    .line 195
    .line 196
    move-result-object v8

    .line 197
    return-object v8

    .line 198
    :pswitch_3
    move-object/from16 v1, p1

    .line 199
    .line 200
    check-cast v1, Ljava/lang/Throwable;

    .line 201
    .line 202
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 203
    .line 204
    iget-object v3, v0, Lgql;->c:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast v3, Loso;

    .line 207
    .line 208
    check-cast v2, Ljava/lang/String;

    .line 209
    .line 210
    invoke-virtual {v3, v1, v2}, Loso;->i(Ljava/lang/Throwable;Ljava/lang/String;)Lovv;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    iget-object v0, v0, Lgql;->a:Ljava/lang/Object;

    .line 215
    .line 216
    invoke-interface {v0}, Lqib;->b()V

    .line 217
    .line 218
    .line 219
    sget-object v0, Loso;->a:Locc;

    .line 220
    .line 221
    const-string v3, "generateResponseForProofread error: %s."

    .line 222
    .line 223
    invoke-virtual {v0, v3, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 227
    .line 228
    .line 229
    move-result-object v8

    .line 230
    return-object v8

    .line 231
    :pswitch_4
    move-object/from16 v1, p1

    .line 232
    .line 233
    check-cast v1, Ljava/lang/Throwable;

    .line 234
    .line 235
    iget-object v2, v0, Lgql;->a:Ljava/lang/Object;

    .line 236
    .line 237
    invoke-interface {v2}, Lqib;->b()V

    .line 238
    .line 239
    .line 240
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 241
    .line 242
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 243
    .line 244
    check-cast v0, Loso;

    .line 245
    .line 246
    check-cast v2, Ljava/lang/String;

    .line 247
    .line 248
    invoke-virtual {v0, v1, v2}, Loso;->i(Ljava/lang/Throwable;Ljava/lang/String;)Lovv;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    sget-object v2, Loso;->a:Locc;

    .line 253
    .line 254
    const-string v3, "generateResponse error: %s."

    .line 255
    .line 256
    invoke-virtual {v2, v3, v1}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 257
    .line 258
    .line 259
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 260
    .line 261
    .line 262
    move-result-object v8

    .line 263
    return-object v8

    .line 264
    :pswitch_5
    iget-object v1, v0, Lgql;->c:Ljava/lang/Object;

    .line 265
    .line 266
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 267
    .line 268
    move-object/from16 v3, p1

    .line 269
    .line 270
    check-cast v3, Lodd;

    .line 271
    .line 272
    sget-object v4, Locn;->a:Lxhg;

    .line 273
    .line 274
    sget-object v4, Lodd;->a:Lodd;

    .line 275
    .line 276
    invoke-virtual {v4, v3}, Laaxe;->o(Laaxe;)Laawz;

    .line 277
    .line 278
    .line 279
    move-result-object v3

    .line 280
    check-cast v1, Locz;

    .line 281
    .line 282
    invoke-static {v1}, Locn;->c(Locz;)Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object v1

    .line 286
    sget-object v4, Lodc;->a:Lodc;

    .line 287
    .line 288
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 289
    .line 290
    .line 291
    move-result-object v4

    .line 292
    invoke-virtual {v4}, Laawz;->O()V

    .line 293
    .line 294
    .line 295
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 296
    .line 297
    check-cast v6, Lodc;

    .line 298
    .line 299
    iget-object v0, v0, Lgql;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v0, Lpix;

    .line 302
    .line 303
    iget-object v8, v0, Lpix;->a:Lskw;

    .line 304
    .line 305
    iget-object v8, v8, Lskw;->n:Ljava/lang/String;

    .line 306
    .line 307
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 308
    .line 309
    .line 310
    iget v9, v6, Lodc;->b:I

    .line 311
    .line 312
    or-int/2addr v9, v10

    .line 313
    iput v9, v6, Lodc;->b:I

    .line 314
    .line 315
    iput-object v8, v6, Lodc;->c:Ljava/lang/String;

    .line 316
    .line 317
    invoke-virtual {v4}, Laawz;->O()V

    .line 318
    .line 319
    .line 320
    iget-object v6, v4, Laawz;->b:Laaxe;

    .line 321
    .line 322
    check-cast v6, Lodc;

    .line 323
    .line 324
    iget-object v0, v0, Lpix;->b:Ljava/lang/String;

    .line 325
    .line 326
    invoke-static {v0}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 327
    .line 328
    .line 329
    move-result-object v0

    .line 330
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    iget v8, v6, Lodc;->b:I

    .line 334
    .line 335
    or-int/2addr v8, v7

    .line 336
    iput v8, v6, Lodc;->b:I

    .line 337
    .line 338
    iput-object v0, v6, Lodc;->d:Ljava/lang/String;

    .line 339
    .line 340
    invoke-virtual {v4}, Laawz;->O()V

    .line 341
    .line 342
    .line 343
    iget-object v0, v4, Laawz;->b:Laaxe;

    .line 344
    .line 345
    check-cast v0, Lodc;

    .line 346
    .line 347
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 348
    .line 349
    .line 350
    check-cast v2, Laazg;

    .line 351
    .line 352
    iput-object v2, v0, Lodc;->e:Laazg;

    .line 353
    .line 354
    iget v2, v0, Lodc;->b:I

    .line 355
    .line 356
    or-int/2addr v2, v5

    .line 357
    iput v2, v0, Lodc;->b:I

    .line 358
    .line 359
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    check-cast v0, Lodc;

    .line 364
    .line 365
    invoke-virtual {v3, v1, v0}, Laawz;->at(Ljava/lang/String;Lodc;)V

    .line 366
    .line 367
    .line 368
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 369
    .line 370
    .line 371
    move-result-object v0

    .line 372
    move-object v8, v0

    .line 373
    check-cast v8, Lodd;

    .line 374
    .line 375
    return-object v8

    .line 376
    :pswitch_6
    move-object/from16 v1, p1

    .line 377
    .line 378
    check-cast v1, Lwyx;

    .line 379
    .line 380
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 381
    .line 382
    iget-object v3, v0, Lgql;->a:Ljava/lang/Object;

    .line 383
    .line 384
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 385
    .line 386
    new-instance v8, Lnsv;

    .line 387
    .line 388
    check-cast v0, Lnsu;

    .line 389
    .line 390
    check-cast v3, Lwrk;

    .line 391
    .line 392
    check-cast v2, Lwrk;

    .line 393
    .line 394
    invoke-direct {v8, v0, v1, v3, v2}, Lnsv;-><init>(Lnsu;Lwyx;Lwrk;Lwrk;)V

    .line 395
    .line 396
    .line 397
    return-object v8

    .line 398
    :pswitch_7
    iget-object v1, v0, Lgql;->a:Ljava/lang/Object;

    .line 399
    .line 400
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 401
    .line 402
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 403
    .line 404
    check-cast v0, Lnja;

    .line 405
    .line 406
    check-cast v2, Ljava/lang/String;

    .line 407
    .line 408
    invoke-virtual {v0, v2, v1}, Lnja;->d(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v8

    .line 412
    return-object v8

    .line 413
    :pswitch_8
    invoke-static/range {p1 .. p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/translation/Translator;

    .line 414
    .line 415
    .line 416
    move-result-object v1

    .line 417
    iget-object v3, v0, Lgql;->c:Ljava/lang/Object;

    .line 418
    .line 419
    if-nez v1, :cond_2

    .line 420
    .line 421
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->f:Lacnx;

    .line 422
    .line 423
    invoke-static {v3, v0}, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->e(Lkkp;Lacnx;)V

    .line 424
    .line 425
    .line 426
    return-object v8

    .line 427
    :cond_2
    iget-object v4, v0, Lgql;->b:Ljava/lang/Object;

    .line 428
    .line 429
    iget-object v0, v0, Lgql;->a:Ljava/lang/Object;

    .line 430
    .line 431
    new-instance v5, Landroid/view/translation/TranslationRequest$Builder;

    .line 432
    .line 433
    invoke-direct {v5}, Landroid/view/translation/TranslationRequest$Builder;-><init>()V

    .line 434
    .line 435
    .line 436
    check-cast v4, Lklt;

    .line 437
    .line 438
    iget-object v4, v4, Lklt;->a:Ljava/lang/String;

    .line 439
    .line 440
    invoke-static {v4}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/CharSequence;)Landroid/view/translation/TranslationRequestValue;

    .line 441
    .line 442
    .line 443
    move-result-object v4

    .line 444
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 445
    .line 446
    .line 447
    move-result-object v4

    .line 448
    invoke-static {v5, v4}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationRequest$Builder;Ljava/util/List;)Landroid/view/translation/TranslationRequest$Builder;

    .line 449
    .line 450
    .line 451
    move-result-object v4

    .line 452
    invoke-static {v4}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/TranslationRequest$Builder;)Landroid/view/translation/TranslationRequest;

    .line 453
    .line 454
    .line 455
    move-result-object v4

    .line 456
    new-instance v5, Lkak;

    .line 457
    .line 458
    invoke-direct {v5, v3, v2}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 459
    .line 460
    .line 461
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;

    .line 462
    .line 463
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/translate/SystemTranslateProvider;->d:Lyce;

    .line 464
    .line 465
    invoke-static {v1, v4, v8, v0, v5}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/translation/Translator;Landroid/view/translation/TranslationRequest;Landroid/os/CancellationSignal;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V

    .line 466
    .line 467
    .line 468
    return-object v8

    .line 469
    :pswitch_9
    move-object/from16 v1, p1

    .line 470
    .line 471
    check-cast v1, Lxaf;

    .line 472
    .line 473
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 474
    .line 475
    sget v4, Ljff;->e:I

    .line 476
    .line 477
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 478
    .line 479
    .line 480
    move-result-object v2

    .line 481
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    new-instance v4, Lima;

    .line 485
    .line 486
    invoke-direct {v4, v1, v6}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 487
    .line 488
    .line 489
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 490
    .line 491
    .line 492
    move-result-object v1

    .line 493
    iget-object v2, v0, Lgql;->a:Ljava/lang/Object;

    .line 494
    .line 495
    check-cast v2, Ljex;

    .line 496
    .line 497
    iget-boolean v2, v2, Ljex;->b:Z

    .line 498
    .line 499
    if-eqz v2, :cond_3

    .line 500
    .line 501
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 502
    .line 503
    check-cast v0, Landroid/content/Context;

    .line 504
    .line 505
    invoke-static {v0}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 506
    .line 507
    .line 508
    move-result-object v0

    .line 509
    new-instance v2, Livj;

    .line 510
    .line 511
    invoke-direct {v2, v0, v3}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 512
    .line 513
    .line 514
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 515
    .line 516
    .line 517
    move-result-object v1

    .line 518
    :cond_3
    invoke-interface {v1}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 519
    .line 520
    .line 521
    move-result-object v0

    .line 522
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 523
    .line 524
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    move-result-object v0

    .line 528
    move-object v8, v0

    .line 529
    check-cast v8, Lwyx;

    .line 530
    .line 531
    return-object v8

    .line 532
    :pswitch_a
    move-object/from16 v1, p1

    .line 533
    .line 534
    check-cast v1, Lwyx;

    .line 535
    .line 536
    invoke-static {v1}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    sget-object v2, Ljie;->a:Ljie;

    .line 541
    .line 542
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    iget-object v4, v0, Lgql;->a:Ljava/lang/Object;

    .line 547
    .line 548
    check-cast v4, Lwze;

    .line 549
    .line 550
    invoke-virtual {v4}, Lwze;->js()Lxaf;

    .line 551
    .line 552
    .line 553
    move-result-object v4

    .line 554
    invoke-virtual {v4}, Lxaf;->k()Lxfo;

    .line 555
    .line 556
    .line 557
    move-result-object v4

    .line 558
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 559
    .line 560
    .line 561
    move-result v8

    .line 562
    if-eqz v8, :cond_8

    .line 563
    .line 564
    iget-object v8, v0, Lgql;->b:Ljava/lang/Object;

    .line 565
    .line 566
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 567
    .line 568
    .line 569
    move-result-object v11

    .line 570
    check-cast v11, Ljava/util/Map$Entry;

    .line 571
    .line 572
    invoke-interface {v11}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 573
    .line 574
    .line 575
    move-result-object v12

    .line 576
    check-cast v12, Ljava/lang/String;

    .line 577
    .line 578
    invoke-interface {v11}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 579
    .line 580
    .line 581
    move-result-object v11

    .line 582
    check-cast v11, Lywx;

    .line 583
    .line 584
    check-cast v8, Lwze;

    .line 585
    .line 586
    invoke-virtual {v8, v12}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 587
    .line 588
    .line 589
    move-result-object v8

    .line 590
    check-cast v8, Lozf;

    .line 591
    .line 592
    if-nez v8, :cond_4

    .line 593
    .line 594
    sget-object v8, Ljaf;->a:Lxhg;

    .line 595
    .line 596
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 597
    .line 598
    .line 599
    move-result-object v8

    .line 600
    check-cast v8, Lxhd;

    .line 601
    .line 602
    const/16 v11, 0x11c

    .line 603
    .line 604
    const-string v13, "EmojiKitchenGemmaSearchResultRanker.java"

    .line 605
    .line 606
    const-string v14, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/EmojiKitchenGemmaSearchResultRanker"

    .line 607
    .line 608
    const-string v15, "createRankerRequestInternal"

    .line 609
    .line 610
    invoke-interface {v8, v14, v15, v11, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 611
    .line 612
    .line 613
    move-result-object v8

    .line 614
    check-cast v8, Lxhd;

    .line 615
    .line 616
    const-string v11, "No image found for keyword: %s"

    .line 617
    .line 618
    invoke-interface {v8, v11, v12}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 619
    .line 620
    .line 621
    move/from16 v16, v3

    .line 622
    .line 623
    goto/16 :goto_3

    .line 624
    .line 625
    :cond_4
    iget-object v13, v11, Lywx;->d:Laaxu;

    .line 626
    .line 627
    invoke-interface {v13}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 628
    .line 629
    .line 630
    move-result-object v13

    .line 631
    move v14, v9

    .line 632
    :goto_2
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 633
    .line 634
    .line 635
    move-result v15

    .line 636
    if-eqz v15, :cond_6

    .line 637
    .line 638
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 639
    .line 640
    .line 641
    move-result-object v15

    .line 642
    check-cast v15, Ljava/lang/String;

    .line 643
    .line 644
    invoke-virtual {v1, v15}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 645
    .line 646
    .line 647
    move-result v15

    .line 648
    if-eqz v15, :cond_5

    .line 649
    .line 650
    add-int/lit8 v14, v14, 0x1

    .line 651
    .line 652
    :cond_5
    goto :goto_2

    .line 653
    :cond_6
    sget-object v13, Ljhz;->a:Ljhz;

    .line 654
    .line 655
    invoke-virtual {v13}, Laaxe;->n()Laawz;

    .line 656
    .line 657
    .line 658
    move-result-object v13

    .line 659
    invoke-virtual {v13}, Laawz;->O()V

    .line 660
    .line 661
    .line 662
    iget-object v15, v13, Laawz;->b:Laaxe;

    .line 663
    .line 664
    check-cast v15, Ljhz;

    .line 665
    .line 666
    invoke-static {v12}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 667
    .line 668
    .line 669
    move/from16 v16, v3

    .line 670
    .line 671
    iget v3, v15, Ljhz;->b:I

    .line 672
    .line 673
    or-int/2addr v3, v10

    .line 674
    iput v3, v15, Ljhz;->b:I

    .line 675
    .line 676
    iput-object v12, v15, Ljhz;->c:Ljava/lang/String;

    .line 677
    .line 678
    int-to-float v3, v14

    .line 679
    invoke-virtual {v13}, Laawz;->O()V

    .line 680
    .line 681
    .line 682
    iget-object v12, v13, Laawz;->b:Laaxe;

    .line 683
    .line 684
    check-cast v12, Ljhz;

    .line 685
    .line 686
    iget v14, v12, Ljhz;->b:I

    .line 687
    .line 688
    or-int/2addr v14, v7

    .line 689
    iput v14, v12, Ljhz;->b:I

    .line 690
    .line 691
    iput v3, v12, Ljhz;->d:F

    .line 692
    .line 693
    iget v3, v11, Lywx;->e:F

    .line 694
    .line 695
    neg-float v3, v3

    .line 696
    invoke-virtual {v13}, Laawz;->O()V

    .line 697
    .line 698
    .line 699
    iget-object v11, v13, Laawz;->b:Laaxe;

    .line 700
    .line 701
    check-cast v11, Ljhz;

    .line 702
    .line 703
    iget v12, v11, Ljhz;->b:I

    .line 704
    .line 705
    or-int/lit8 v12, v12, 0x40

    .line 706
    .line 707
    iput v12, v11, Ljhz;->b:I

    .line 708
    .line 709
    iput v3, v11, Ljhz;->i:F

    .line 710
    .line 711
    iget v3, v8, Lozf;->y:I

    .line 712
    .line 713
    invoke-virtual {v13}, Laawz;->O()V

    .line 714
    .line 715
    .line 716
    iget-object v11, v13, Laawz;->b:Laaxe;

    .line 717
    .line 718
    check-cast v11, Ljhz;

    .line 719
    .line 720
    iget v12, v11, Ljhz;->b:I

    .line 721
    .line 722
    or-int/2addr v12, v5

    .line 723
    iput v12, v11, Ljhz;->b:I

    .line 724
    .line 725
    int-to-float v3, v3

    .line 726
    iput v3, v11, Ljhz;->e:F

    .line 727
    .line 728
    iget v3, v8, Lozf;->z:I

    .line 729
    .line 730
    invoke-virtual {v13}, Laawz;->O()V

    .line 731
    .line 732
    .line 733
    iget-object v11, v13, Laawz;->b:Laaxe;

    .line 734
    .line 735
    check-cast v11, Ljhz;

    .line 736
    .line 737
    iget v12, v11, Ljhz;->b:I

    .line 738
    .line 739
    or-int/lit8 v12, v12, 0x8

    .line 740
    .line 741
    iput v12, v11, Ljhz;->b:I

    .line 742
    .line 743
    int-to-float v3, v3

    .line 744
    iput v3, v11, Ljhz;->f:F

    .line 745
    .line 746
    iget v3, v8, Lozf;->A:I

    .line 747
    .line 748
    invoke-virtual {v13}, Laawz;->O()V

    .line 749
    .line 750
    .line 751
    iget-object v11, v13, Laawz;->b:Laaxe;

    .line 752
    .line 753
    check-cast v11, Ljhz;

    .line 754
    .line 755
    iget v12, v11, Ljhz;->b:I

    .line 756
    .line 757
    or-int/2addr v12, v6

    .line 758
    iput v12, v11, Ljhz;->b:I

    .line 759
    .line 760
    int-to-float v3, v3

    .line 761
    iput v3, v11, Ljhz;->g:F

    .line 762
    .line 763
    iget v3, v8, Lozf;->D:F

    .line 764
    .line 765
    invoke-virtual {v13}, Laawz;->O()V

    .line 766
    .line 767
    .line 768
    iget-object v11, v13, Laawz;->b:Laaxe;

    .line 769
    .line 770
    check-cast v11, Ljhz;

    .line 771
    .line 772
    iget v12, v11, Ljhz;->b:I

    .line 773
    .line 774
    or-int/lit8 v12, v12, 0x20

    .line 775
    .line 776
    iput v12, v11, Ljhz;->b:I

    .line 777
    .line 778
    iput v3, v11, Ljhz;->h:F

    .line 779
    .line 780
    iget v3, v8, Lozf;->C:F

    .line 781
    .line 782
    invoke-virtual {v13}, Laawz;->O()V

    .line 783
    .line 784
    .line 785
    iget-object v11, v13, Laawz;->b:Laaxe;

    .line 786
    .line 787
    check-cast v11, Ljhz;

    .line 788
    .line 789
    iget v12, v11, Ljhz;->b:I

    .line 790
    .line 791
    or-int/lit16 v12, v12, 0x100

    .line 792
    .line 793
    iput v12, v11, Ljhz;->b:I

    .line 794
    .line 795
    iput v3, v11, Ljhz;->k:F

    .line 796
    .line 797
    iget v3, v8, Lozf;->B:F

    .line 798
    .line 799
    invoke-virtual {v13}, Laawz;->O()V

    .line 800
    .line 801
    .line 802
    iget-object v8, v13, Laawz;->b:Laaxe;

    .line 803
    .line 804
    check-cast v8, Ljhz;

    .line 805
    .line 806
    iget v11, v8, Ljhz;->b:I

    .line 807
    .line 808
    or-int/lit16 v11, v11, 0x80

    .line 809
    .line 810
    iput v11, v8, Ljhz;->b:I

    .line 811
    .line 812
    iput v3, v8, Ljhz;->j:F

    .line 813
    .line 814
    invoke-virtual {v13}, Laawz;->J()Laaxe;

    .line 815
    .line 816
    .line 817
    move-result-object v3

    .line 818
    check-cast v3, Ljhz;

    .line 819
    .line 820
    invoke-virtual {v2}, Laawz;->O()V

    .line 821
    .line 822
    .line 823
    iget-object v8, v2, Laawz;->b:Laaxe;

    .line 824
    .line 825
    check-cast v8, Ljie;

    .line 826
    .line 827
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 828
    .line 829
    .line 830
    iget-object v11, v8, Ljie;->b:Laaxu;

    .line 831
    .line 832
    invoke-interface {v11}, Laaxu;->c()Z

    .line 833
    .line 834
    .line 835
    move-result v12

    .line 836
    if-nez v12, :cond_7

    .line 837
    .line 838
    invoke-static {v11}, Laaxe;->E(Laaxu;)Laaxu;

    .line 839
    .line 840
    .line 841
    move-result-object v11

    .line 842
    iput-object v11, v8, Ljie;->b:Laaxu;

    .line 843
    .line 844
    :cond_7
    iget-object v8, v8, Ljie;->b:Laaxu;

    .line 845
    .line 846
    invoke-interface {v8, v3}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 847
    .line 848
    .line 849
    :goto_3
    move/from16 v3, v16

    .line 850
    .line 851
    goto/16 :goto_1

    .line 852
    .line 853
    :cond_8
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 854
    .line 855
    .line 856
    move-result-object v0

    .line 857
    move-object v8, v0

    .line 858
    check-cast v8, Ljie;

    .line 859
    .line 860
    return-object v8

    .line 861
    :pswitch_b
    move-object/from16 v1, p1

    .line 862
    .line 863
    check-cast v1, Lwyx;

    .line 864
    .line 865
    sget-object v2, Liur;->a:Lxhg;

    .line 866
    .line 867
    iget-object v2, v0, Lgql;->a:Ljava/lang/Object;

    .line 868
    .line 869
    if-eqz v2, :cond_9

    .line 870
    .line 871
    invoke-interface {v2}, Lqib;->b()V

    .line 872
    .line 873
    .line 874
    :cond_9
    invoke-virtual {v1}, Lwyx;->isEmpty()Z

    .line 875
    .line 876
    .line 877
    move-result v3

    .line 878
    if-eqz v3, :cond_a

    .line 879
    .line 880
    invoke-static {}, Lovv;->r()Lovt;

    .line 881
    .line 882
    .line 883
    move-result-object v0

    .line 884
    sget-object v1, Lovw;->b:Lovw;

    .line 885
    .line 886
    invoke-virtual {v0, v1}, Lovt;->c(Lovw;)V

    .line 887
    .line 888
    .line 889
    invoke-virtual {v0}, Lovt;->a()Lovv;

    .line 890
    .line 891
    .line 892
    move-result-object v0

    .line 893
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 894
    .line 895
    .line 896
    move-result-object v8

    .line 897
    return-object v8

    .line 898
    :cond_a
    iget-object v3, v0, Lgql;->b:Ljava/lang/Object;

    .line 899
    .line 900
    new-instance v4, Ljava/util/ArrayList;

    .line 901
    .line 902
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 903
    .line 904
    .line 905
    new-instance v6, Ljava/util/HashSet;

    .line 906
    .line 907
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 908
    .line 909
    .line 910
    check-cast v3, Ljava/lang/String;

    .line 911
    .line 912
    invoke-virtual {v3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 913
    .line 914
    .line 915
    move-result-object v3

    .line 916
    invoke-interface {v6, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 917
    .line 918
    .line 919
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 920
    .line 921
    .line 922
    move-result v3

    .line 923
    move v7, v9

    .line 924
    :goto_4
    if-ge v7, v3, :cond_c

    .line 925
    .line 926
    invoke-interface {v1, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 927
    .line 928
    .line 929
    move-result-object v8

    .line 930
    check-cast v8, Liuy;

    .line 931
    .line 932
    iget-object v10, v8, Liuy;->a:Ljava/lang/String;

    .line 933
    .line 934
    invoke-virtual {v10}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 935
    .line 936
    .line 937
    move-result-object v10

    .line 938
    invoke-interface {v6, v10}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 939
    .line 940
    .line 941
    move-result v10

    .line 942
    if-eqz v10, :cond_b

    .line 943
    .line 944
    invoke-interface {v4, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 945
    .line 946
    .line 947
    :cond_b
    add-int/lit8 v7, v7, 0x1

    .line 948
    .line 949
    goto :goto_4

    .line 950
    :cond_c
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 951
    .line 952
    .line 953
    move-result v1

    .line 954
    if-eqz v1, :cond_d

    .line 955
    .line 956
    invoke-static {}, Lovv;->r()Lovt;

    .line 957
    .line 958
    .line 959
    move-result-object v0

    .line 960
    sget-object v1, Lovw;->c:Lovw;

    .line 961
    .line 962
    invoke-virtual {v0, v1}, Lovt;->c(Lovw;)V

    .line 963
    .line 964
    .line 965
    invoke-virtual {v0}, Lovt;->a()Lovv;

    .line 966
    .line 967
    .line 968
    move-result-object v0

    .line 969
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 970
    .line 971
    .line 972
    move-result-object v8

    .line 973
    return-object v8

    .line 974
    :cond_d
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 975
    .line 976
    if-eqz v2, :cond_e

    .line 977
    .line 978
    sget-object v1, Lovu;->a:Lovu;

    .line 979
    .line 980
    move-object v1, v0

    .line 981
    check-cast v1, Lovu;

    .line 982
    .line 983
    invoke-virtual {v1}, Lovu;->ordinal()I

    .line 984
    .line 985
    .line 986
    move-result v3

    .line 987
    packed-switch v3, :pswitch_data_1

    .line 988
    .line 989
    .line 990
    sget-object v3, Liur;->a:Lxhg;

    .line 991
    .line 992
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 993
    .line 994
    .line 995
    move-result-object v3

    .line 996
    check-cast v3, Lxhd;

    .line 997
    .line 998
    const/16 v6, 0x1d6

    .line 999
    .line 1000
    const-string v7, "AiCoreHandler.java"

    .line 1001
    .line 1002
    const-string v8, "com/google/android/apps/inputmethod/libs/ondevicegenai/AiCoreHandler"

    .line 1003
    .line 1004
    const-string v10, "getRespondSuccessTimerTypeForStyle"

    .line 1005
    .line 1006
    invoke-interface {v3, v8, v10, v6, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1007
    .line 1008
    .line 1009
    move-result-object v3

    .line 1010
    check-cast v3, Lxhd;

    .line 1011
    .line 1012
    iget v1, v1, Lovu;->p:I

    .line 1013
    .line 1014
    const-string v6, "Unsupported rewrite style: %d"

    .line 1015
    .line 1016
    invoke-interface {v3, v6, v1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 1017
    .line 1018
    .line 1019
    sget-object v1, Lota;->d:Lota;

    .line 1020
    .line 1021
    goto :goto_5

    .line 1022
    :pswitch_c
    sget-object v1, Lota;->o:Lota;

    .line 1023
    .line 1024
    goto :goto_5

    .line 1025
    :pswitch_d
    sget-object v1, Lota;->l:Lota;

    .line 1026
    .line 1027
    goto :goto_5

    .line 1028
    :pswitch_e
    sget-object v1, Lota;->p:Lota;

    .line 1029
    .line 1030
    goto :goto_5

    .line 1031
    :pswitch_f
    sget-object v1, Lota;->k:Lota;

    .line 1032
    .line 1033
    goto :goto_5

    .line 1034
    :pswitch_10
    sget-object v1, Lota;->m:Lota;

    .line 1035
    .line 1036
    goto :goto_5

    .line 1037
    :pswitch_11
    sget-object v1, Lota;->n:Lota;

    .line 1038
    .line 1039
    :goto_5
    invoke-interface {v2, v1}, Lqib;->c(Lqif;)V

    .line 1040
    .line 1041
    .line 1042
    :cond_e
    sget-object v1, Liur;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 1043
    .line 1044
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 1045
    .line 1046
    .line 1047
    move-result v1

    .line 1048
    new-instance v2, Ljava/lang/StringBuilder;

    .line 1049
    .line 1050
    const-string v3, "on_device_sid_"

    .line 1051
    .line 1052
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 1053
    .line 1054
    .line 1055
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 1056
    .line 1057
    .line 1058
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1059
    .line 1060
    .line 1061
    move-result-object v1

    .line 1062
    new-instance v2, Lwys;

    .line 1063
    .line 1064
    invoke-direct {v2, v5}, Lwym;-><init>(I)V

    .line 1065
    .line 1066
    .line 1067
    :goto_6
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1068
    .line 1069
    .line 1070
    move-result v3

    .line 1071
    if-ge v9, v3, :cond_f

    .line 1072
    .line 1073
    invoke-interface {v4, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1074
    .line 1075
    .line 1076
    move-result-object v3

    .line 1077
    check-cast v3, Liuy;

    .line 1078
    .line 1079
    iget-object v5, v3, Liuy;->a:Ljava/lang/String;

    .line 1080
    .line 1081
    invoke-static {}, Lovv;->a()Lovt;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v6

    .line 1085
    invoke-virtual {v6, v5}, Lovt;->i(Ljava/lang/String;)V

    .line 1086
    .line 1087
    .line 1088
    iget v5, v3, Liuy;->b:F

    .line 1089
    .line 1090
    float-to-double v7, v5

    .line 1091
    invoke-virtual {v6, v7, v8}, Lovt;->g(D)V

    .line 1092
    .line 1093
    .line 1094
    invoke-virtual {v6, v1}, Lovt;->h(Ljava/lang/String;)V

    .line 1095
    .line 1096
    .line 1097
    invoke-virtual {v6, v9}, Lovt;->d(I)V

    .line 1098
    .line 1099
    .line 1100
    sget-object v5, Lovr;->c:Lovr;

    .line 1101
    .line 1102
    invoke-virtual {v6, v5}, Lovt;->b(Lovr;)V

    .line 1103
    .line 1104
    .line 1105
    sget-object v5, Lovw;->a:Lovw;

    .line 1106
    .line 1107
    invoke-virtual {v6, v5}, Lovt;->c(Lovw;)V

    .line 1108
    .line 1109
    .line 1110
    invoke-static {v0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 1111
    .line 1112
    .line 1113
    move-result-object v5

    .line 1114
    invoke-virtual {v6, v5}, Lovt;->k(Lj$/util/Optional;)V

    .line 1115
    .line 1116
    .line 1117
    iget-object v3, v3, Liuy;->c:Ljava/lang/String;

    .line 1118
    .line 1119
    invoke-virtual {v6, v3}, Lovt;->f(Ljava/lang/String;)V

    .line 1120
    .line 1121
    .line 1122
    invoke-virtual {v6}, Lovt;->a()Lovv;

    .line 1123
    .line 1124
    .line 1125
    move-result-object v3

    .line 1126
    invoke-virtual {v2, v3}, Lwys;->h(Ljava/lang/Object;)V

    .line 1127
    .line 1128
    .line 1129
    add-int/lit8 v9, v9, 0x1

    .line 1130
    .line 1131
    goto :goto_6

    .line 1132
    :cond_f
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 1133
    .line 1134
    .line 1135
    move-result-object v8

    .line 1136
    return-object v8

    .line 1137
    :pswitch_12
    iget-object v1, v0, Lgql;->a:Ljava/lang/Object;

    .line 1138
    .line 1139
    check-cast v1, Lite;

    .line 1140
    .line 1141
    iget-object v2, v1, Lite;->d:Landroid/util/LruCache;

    .line 1142
    .line 1143
    move-object/from16 v3, p1

    .line 1144
    .line 1145
    check-cast v3, Lzzx;

    .line 1146
    .line 1147
    iget-object v4, v0, Lgql;->c:Ljava/lang/Object;

    .line 1148
    .line 1149
    check-cast v4, Lesx;

    .line 1150
    .line 1151
    iget-object v6, v4, Lesx;->e:Ljava/lang/String;

    .line 1152
    .line 1153
    invoke-virtual {v2, v6}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1154
    .line 1155
    .line 1156
    move-result-object v7

    .line 1157
    check-cast v7, Lwyx;

    .line 1158
    .line 1159
    if-nez v7, :cond_12

    .line 1160
    .line 1161
    new-instance v7, Lwys;

    .line 1162
    .line 1163
    invoke-direct {v7, v5}, Lwym;-><init>(I)V

    .line 1164
    .line 1165
    .line 1166
    invoke-virtual {v3}, Lzzx;->q()Z

    .line 1167
    .line 1168
    .line 1169
    move-result v5

    .line 1170
    if-eqz v5, :cond_10

    .line 1171
    .line 1172
    iget-object v5, v3, Lzzx;->c:Ljava/lang/Object;

    .line 1173
    .line 1174
    sget-object v8, Lzje;->a:Lzje;

    .line 1175
    .line 1176
    const-class v8, Lzje;

    .line 1177
    .line 1178
    invoke-static {v8}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 1179
    .line 1180
    .line 1181
    move-result-object v8

    .line 1182
    iget-object v9, v3, Lzzx;->b:Ljava/lang/Object;

    .line 1183
    .line 1184
    check-cast v9, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 1185
    .line 1186
    invoke-virtual {v9}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionConceptList()[B

    .line 1187
    .line 1188
    .line 1189
    move-result-object v9

    .line 1190
    check-cast v5, Lrcp;

    .line 1191
    .line 1192
    invoke-virtual {v5, v8, v9}, Lrcp;->a(Laayo;[B)Laayi;

    .line 1193
    .line 1194
    .line 1195
    move-result-object v5

    .line 1196
    check-cast v5, Lzje;

    .line 1197
    .line 1198
    if-nez v5, :cond_11

    .line 1199
    .line 1200
    :cond_10
    sget-object v5, Lzje;->a:Lzje;

    .line 1201
    .line 1202
    :cond_11
    iget-object v5, v5, Lzje;->b:Laaxu;

    .line 1203
    .line 1204
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1205
    .line 1206
    .line 1207
    move-result-object v5

    .line 1208
    new-instance v8, Liqs;

    .line 1209
    .line 1210
    const/16 v9, 0xe

    .line 1211
    .line 1212
    invoke-direct {v8, v9}, Liqs;-><init>(I)V

    .line 1213
    .line 1214
    .line 1215
    invoke-interface {v5, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1216
    .line 1217
    .line 1218
    move-result-object v5

    .line 1219
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1220
    .line 1221
    .line 1222
    new-instance v8, Lirf;

    .line 1223
    .line 1224
    const/4 v9, 0x6

    .line 1225
    invoke-direct {v8, v7, v9}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 1226
    .line 1227
    .line 1228
    invoke-interface {v5, v8}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 1229
    .line 1230
    .line 1231
    invoke-virtual {v7}, Lwys;->g()Lwyx;

    .line 1232
    .line 1233
    .line 1234
    move-result-object v7

    .line 1235
    invoke-virtual {v2, v6, v7}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1236
    .line 1237
    .line 1238
    :cond_12
    iget-object v0, v0, Lgql;->b:Ljava/lang/Object;

    .line 1239
    .line 1240
    check-cast v0, Laawz;

    .line 1241
    .line 1242
    invoke-virtual {v0}, Laawz;->O()V

    .line 1243
    .line 1244
    .line 1245
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 1246
    .line 1247
    check-cast v2, Letd;

    .line 1248
    .line 1249
    sget-object v5, Letd;->a:Letd;

    .line 1250
    .line 1251
    iget-object v5, v2, Letd;->k:Laaxu;

    .line 1252
    .line 1253
    invoke-interface {v5}, Laaxu;->c()Z

    .line 1254
    .line 1255
    .line 1256
    move-result v6

    .line 1257
    if-nez v6, :cond_13

    .line 1258
    .line 1259
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1260
    .line 1261
    .line 1262
    move-result-object v5

    .line 1263
    iput-object v5, v2, Letd;->k:Laaxu;

    .line 1264
    .line 1265
    :cond_13
    iget-object v2, v2, Letd;->k:Laaxu;

    .line 1266
    .line 1267
    invoke-static {v7, v2}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1268
    .line 1269
    .line 1270
    iget-object v2, v4, Lesx;->e:Ljava/lang/String;

    .line 1271
    .line 1272
    iget-object v1, v1, Lite;->e:Landroid/util/LruCache;

    .line 1273
    .line 1274
    invoke-virtual {v1, v2}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1275
    .line 1276
    .line 1277
    move-result-object v4

    .line 1278
    check-cast v4, Lwyx;

    .line 1279
    .line 1280
    if-nez v4, :cond_16

    .line 1281
    .line 1282
    invoke-virtual {v3}, Lzzx;->q()Z

    .line 1283
    .line 1284
    .line 1285
    move-result v4

    .line 1286
    if-eqz v4, :cond_14

    .line 1287
    .line 1288
    iget-object v4, v3, Lzzx;->c:Ljava/lang/Object;

    .line 1289
    .line 1290
    sget-object v5, Lzjj;->a:Lzjj;

    .line 1291
    .line 1292
    const-class v5, Lzjj;

    .line 1293
    .line 1294
    invoke-static {v5}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 1295
    .line 1296
    .line 1297
    move-result-object v5

    .line 1298
    iget-object v3, v3, Lzzx;->b:Ljava/lang/Object;

    .line 1299
    .line 1300
    check-cast v3, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;

    .line 1301
    .line 1302
    invoke-virtual {v3}, Lcom/google/android/keyboard/client/delight5/ConceptPredictionApi;->conceptPredictionStopwordList()[B

    .line 1303
    .line 1304
    .line 1305
    move-result-object v3

    .line 1306
    check-cast v4, Lrcp;

    .line 1307
    .line 1308
    invoke-virtual {v4, v5, v3}, Lrcp;->a(Laayo;[B)Laayi;

    .line 1309
    .line 1310
    .line 1311
    move-result-object v3

    .line 1312
    check-cast v3, Lzjj;

    .line 1313
    .line 1314
    if-nez v3, :cond_15

    .line 1315
    .line 1316
    :cond_14
    sget-object v3, Lzjj;->a:Lzjj;

    .line 1317
    .line 1318
    :cond_15
    iget-object v3, v3, Lzjj;->b:Laaxu;

    .line 1319
    .line 1320
    invoke-static {v3}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 1321
    .line 1322
    .line 1323
    move-result-object v4

    .line 1324
    invoke-virtual {v1, v2, v4}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1325
    .line 1326
    .line 1327
    :cond_16
    invoke-virtual {v0}, Laawz;->O()V

    .line 1328
    .line 1329
    .line 1330
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 1331
    .line 1332
    check-cast v1, Letd;

    .line 1333
    .line 1334
    iget-object v2, v1, Letd;->l:Laaxu;

    .line 1335
    .line 1336
    invoke-interface {v2}, Laaxu;->c()Z

    .line 1337
    .line 1338
    .line 1339
    move-result v3

    .line 1340
    if-nez v3, :cond_17

    .line 1341
    .line 1342
    invoke-static {v2}, Laaxe;->E(Laaxu;)Laaxu;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v2

    .line 1346
    iput-object v2, v1, Letd;->l:Laaxu;

    .line 1347
    .line 1348
    :cond_17
    iget-object v1, v1, Letd;->l:Laaxu;

    .line 1349
    .line 1350
    invoke-static {v4, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 1351
    .line 1352
    .line 1353
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v0

    .line 1357
    move-object v8, v0

    .line 1358
    check-cast v8, Letd;

    .line 1359
    .line 1360
    return-object v8

    .line 1361
    :pswitch_13
    move-object/from16 v1, p1

    .line 1362
    .line 1363
    check-cast v1, Laawg;

    .line 1364
    .line 1365
    invoke-virtual {v1}, Laawg;->y()Z

    .line 1366
    .line 1367
    .line 1368
    move-result v2

    .line 1369
    if-nez v2, :cond_18

    .line 1370
    .line 1371
    invoke-virtual {v1}, Laawg;->c()I

    .line 1372
    .line 1373
    .line 1374
    :cond_18
    iget-object v13, v0, Lgql;->b:Ljava/lang/Object;

    .line 1375
    .line 1376
    iget-object v2, v0, Lgql;->c:Ljava/lang/Object;

    .line 1377
    .line 1378
    invoke-static {v13}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 1379
    .line 1380
    .line 1381
    move-result v0

    .line 1382
    const-string v3, "Unknown"

    .line 1383
    .line 1384
    if-nez v0, :cond_1c

    .line 1385
    .line 1386
    move-object v5, v2

    .line 1387
    check-cast v5, Linf;

    .line 1388
    .line 1389
    iget-object v0, v5, Linf;->d:Landroid/util/LruCache;

    .line 1390
    .line 1391
    invoke-virtual {v0, v13}, Landroid/util/LruCache;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1392
    .line 1393
    .line 1394
    move-result-object v0

    .line 1395
    check-cast v0, Ljava/lang/String;

    .line 1396
    .line 1397
    if-eqz v0, :cond_19

    .line 1398
    .line 1399
    move-object v15, v0

    .line 1400
    goto :goto_8

    .line 1401
    :cond_19
    :try_start_0
    move-object v0, v2

    .line 1402
    check-cast v0, Linf;

    .line 1403
    .line 1404
    iget-object v0, v0, Linf;->b:Landroid/content/Context;

    .line 1405
    .line 1406
    if-eqz v0, :cond_1a

    .line 1407
    .line 1408
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 1409
    .line 1410
    .line 1411
    move-result-object v0

    .line 1412
    move-object v6, v13

    .line 1413
    check-cast v6, Ljava/lang/String;

    .line 1414
    .line 1415
    invoke-virtual {v0, v6, v9}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;

    .line 1416
    .line 1417
    .line 1418
    move-result-object v6

    .line 1419
    invoke-virtual {v0, v6}, Landroid/content/pm/PackageManager;->getApplicationLabel(Landroid/content/pm/ApplicationInfo;)Ljava/lang/CharSequence;

    .line 1420
    .line 1421
    .line 1422
    move-result-object v0

    .line 1423
    if-eqz v0, :cond_1a

    .line 1424
    .line 1425
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 1426
    .line 1427
    .line 1428
    move-result-object v0
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 1429
    goto :goto_7

    .line 1430
    :catch_0
    move-exception v0

    .line 1431
    move-object/from16 v18, v0

    .line 1432
    .line 1433
    sget-object v0, Linf;->a:Lxhg;

    .line 1434
    .line 1435
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1436
    .line 1437
    .line 1438
    move-result-object v11

    .line 1439
    const/16 v16, 0xf2

    .line 1440
    .line 1441
    const-string v17, "MuseContextModule.java"

    .line 1442
    .line 1443
    const-string v12, "Failed to get app name for package: %s"

    .line 1444
    .line 1445
    const-string v14, "com/google/android/apps/inputmethod/libs/muse/context/MuseContextModule"

    .line 1446
    .line 1447
    const-string v15, "fetchAppName"

    .line 1448
    .line 1449
    invoke-static/range {v11 .. v18}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1450
    .line 1451
    .line 1452
    :cond_1a
    move-object v0, v8

    .line 1453
    :goto_7
    iget-object v5, v5, Linf;->d:Landroid/util/LruCache;

    .line 1454
    .line 1455
    if-eqz v0, :cond_1b

    .line 1456
    .line 1457
    move-object v3, v0

    .line 1458
    :cond_1b
    invoke-virtual {v5, v13, v3}, Landroid/util/LruCache;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1459
    .line 1460
    .line 1461
    :cond_1c
    move-object v15, v3

    .line 1462
    :goto_8
    check-cast v2, Linf;

    .line 1463
    .line 1464
    iget-object v0, v2, Linf;->b:Landroid/content/Context;

    .line 1465
    .line 1466
    if-nez v0, :cond_1d

    .line 1467
    .line 1468
    sget-object v0, Lxed;->a:Lwyx;

    .line 1469
    .line 1470
    goto :goto_9

    .line 1471
    :cond_1d
    :try_start_1
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 1472
    .line 1473
    .line 1474
    move-result-object v0

    .line 1475
    const-class v3, Lsjz;

    .line 1476
    .line 1477
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 1478
    .line 1479
    .line 1480
    move-result-object v0

    .line 1481
    check-cast v0, Lsjz;

    .line 1482
    .line 1483
    if-eqz v0, :cond_1e

    .line 1484
    .line 1485
    sget-object v3, Lsji;->u:Lsji;

    .line 1486
    .line 1487
    const-class v5, Lsic;

    .line 1488
    .line 1489
    invoke-interface {v0, v3, v5}, Lsjz;->d(Lsji;Ljava/lang/Class;)Laayi;

    .line 1490
    .line 1491
    .line 1492
    move-result-object v0

    .line 1493
    check-cast v0, Lsic;

    .line 1494
    .line 1495
    if-eqz v0, :cond_1e

    .line 1496
    .line 1497
    iget-object v0, v0, Lsic;->d:Laaxu;

    .line 1498
    .line 1499
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1500
    .line 1501
    .line 1502
    move-result-object v0

    .line 1503
    new-instance v3, Liab;

    .line 1504
    .line 1505
    const/16 v5, 0x14

    .line 1506
    .line 1507
    invoke-direct {v3, v5}, Liab;-><init>(I)V

    .line 1508
    .line 1509
    .line 1510
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1511
    .line 1512
    .line 1513
    move-result-object v0

    .line 1514
    new-instance v3, Lgts;

    .line 1515
    .line 1516
    invoke-direct {v3, v5}, Lgts;-><init>(I)V

    .line 1517
    .line 1518
    .line 1519
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1520
    .line 1521
    .line 1522
    move-result-object v0

    .line 1523
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1524
    .line 1525
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1526
    .line 1527
    .line 1528
    move-result-object v0

    .line 1529
    check-cast v0, Lwyx;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 1530
    .line 1531
    goto :goto_9

    .line 1532
    :catch_1
    move-exception v0

    .line 1533
    move-object/from16 v22, v0

    .line 1534
    .line 1535
    sget-object v0, Linf;->a:Lxhg;

    .line 1536
    .line 1537
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 1538
    .line 1539
    .line 1540
    move-result-object v16

    .line 1541
    const/16 v20, 0xe2

    .line 1542
    .line 1543
    const-string v21, "MuseContextModule.java"

    .line 1544
    .line 1545
    const-string v17, "Failed to read MuseStats from UFC"

    .line 1546
    .line 1547
    const-string v18, "com/google/android/apps/inputmethod/libs/muse/context/MuseContextModule"

    .line 1548
    .line 1549
    const-string v19, "fetchPersonalContacts"

    .line 1550
    .line 1551
    invoke-static/range {v16 .. v22}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 1552
    .line 1553
    .line 1554
    :cond_1e
    sget-object v0, Lxed;->a:Lwyx;

    .line 1555
    .line 1556
    :goto_9
    const-string v3, ""

    .line 1557
    .line 1558
    if-nez v13, :cond_1f

    .line 1559
    .line 1560
    move-object v13, v3

    .line 1561
    :cond_1f
    invoke-virtual {v1}, Laawg;->y()Z

    .line 1562
    .line 1563
    .line 1564
    move-result v5

    .line 1565
    if-ne v10, v5, :cond_20

    .line 1566
    .line 1567
    move-object/from16 v20, v8

    .line 1568
    .line 1569
    goto :goto_a

    .line 1570
    :cond_20
    move-object/from16 v20, v1

    .line 1571
    .line 1572
    :goto_a
    iget-object v1, v2, Linf;->c:Lqzm;

    .line 1573
    .line 1574
    const-string v5, "pref_key_muse_name_dictionary"

    .line 1575
    .line 1576
    invoke-virtual {v1, v5, v3}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1577
    .line 1578
    .line 1579
    move-result-object v1

    .line 1580
    iget-object v5, v2, Linf;->c:Lqzm;

    .line 1581
    .line 1582
    const-string v6, "pref_key_muse_custom_rules"

    .line 1583
    .line 1584
    invoke-virtual {v5, v6, v3}, Lcgm;->d(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1585
    .line 1586
    .line 1587
    move-result-object v3

    .line 1588
    const/16 v5, 0x2c

    .line 1589
    .line 1590
    invoke-static {v5}, Lwsg;->b(C)Lwsg;

    .line 1591
    .line 1592
    .line 1593
    move-result-object v5

    .line 1594
    invoke-virtual {v5}, Lwsg;->h()Lwsg;

    .line 1595
    .line 1596
    .line 1597
    move-result-object v5

    .line 1598
    invoke-virtual {v5}, Lwsg;->a()Lwsg;

    .line 1599
    .line 1600
    .line 1601
    move-result-object v5

    .line 1602
    invoke-virtual {v5, v1}, Lwsg;->i(Ljava/lang/CharSequence;)Lj$/util/stream/Stream;

    .line 1603
    .line 1604
    .line 1605
    move-result-object v1

    .line 1606
    sget-object v5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1607
    .line 1608
    invoke-interface {v1, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1609
    .line 1610
    .line 1611
    move-result-object v1

    .line 1612
    check-cast v1, Lwyx;

    .line 1613
    .line 1614
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1615
    .line 1616
    .line 1617
    move-result-object v1

    .line 1618
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1619
    .line 1620
    .line 1621
    move-result-object v0

    .line 1622
    invoke-static {v1, v0}, Lj$/util/stream/Stream$-CC;->concat(Lj$/util/stream/Stream;Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 1623
    .line 1624
    .line 1625
    move-result-object v0

    .line 1626
    invoke-interface {v0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 1627
    .line 1628
    .line 1629
    move-result-object v0

    .line 1630
    invoke-interface {v0, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1631
    .line 1632
    .line 1633
    move-result-object v0

    .line 1634
    move-object/from16 v18, v0

    .line 1635
    .line 1636
    check-cast v18, Lwyx;

    .line 1637
    .line 1638
    new-instance v14, Line;

    .line 1639
    .line 1640
    iget-object v0, v2, Linf;->e:Lwyx;

    .line 1641
    .line 1642
    invoke-static {v4}, Lwsg;->b(C)Lwsg;

    .line 1643
    .line 1644
    .line 1645
    move-result-object v1

    .line 1646
    invoke-virtual {v1}, Lwsg;->h()Lwsg;

    .line 1647
    .line 1648
    .line 1649
    move-result-object v1

    .line 1650
    invoke-virtual {v1}, Lwsg;->a()Lwsg;

    .line 1651
    .line 1652
    .line 1653
    move-result-object v1

    .line 1654
    invoke-virtual {v1, v3}, Lwsg;->i(Ljava/lang/CharSequence;)Lj$/util/stream/Stream;

    .line 1655
    .line 1656
    .line 1657
    move-result-object v1

    .line 1658
    invoke-interface {v1, v5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1659
    .line 1660
    .line 1661
    move-result-object v1

    .line 1662
    move-object/from16 v19, v1

    .line 1663
    .line 1664
    check-cast v19, Lwyx;

    .line 1665
    .line 1666
    move-object/from16 v16, v13

    .line 1667
    .line 1668
    check-cast v16, Ljava/lang/String;

    .line 1669
    .line 1670
    move-object/from16 v17, v0

    .line 1671
    .line 1672
    invoke-direct/range {v14 .. v20}, Line;-><init>(Ljava/lang/String;Ljava/lang/String;Lwyx;Lwyx;Lwyx;Laawg;)V

    .line 1673
    .line 1674
    .line 1675
    move-object v8, v14

    .line 1676
    return-object v8

    .line 1677
    :pswitch_14
    move-object/from16 v1, p1

    .line 1678
    .line 1679
    check-cast v1, Ljava/util/List;

    .line 1680
    .line 1681
    new-instance v8, Ljava/util/HashSet;

    .line 1682
    .line 1683
    invoke-direct {v8}, Ljava/util/HashSet;-><init>()V

    .line 1684
    .line 1685
    .line 1686
    invoke-interface {v1, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1687
    .line 1688
    .line 1689
    move-result-object v2

    .line 1690
    iget-object v3, v0, Lgql;->a:Ljava/lang/Object;

    .line 1691
    .line 1692
    if-eqz v2, :cond_22

    .line 1693
    .line 1694
    invoke-interface {v1, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1695
    .line 1696
    .line 1697
    move-result-object v2

    .line 1698
    check-cast v2, Ljava/util/Map;

    .line 1699
    .line 1700
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1701
    .line 1702
    .line 1703
    move-result-object v2

    .line 1704
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1705
    .line 1706
    .line 1707
    move-result-object v2

    .line 1708
    :goto_b
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1709
    .line 1710
    .line 1711
    move-result v4

    .line 1712
    if-eqz v4, :cond_22

    .line 1713
    .line 1714
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1715
    .line 1716
    .line 1717
    move-result-object v4

    .line 1718
    check-cast v4, Ljava/util/Map$Entry;

    .line 1719
    .line 1720
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1721
    .line 1722
    .line 1723
    move-result-object v5

    .line 1724
    check-cast v5, Lskw;

    .line 1725
    .line 1726
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1727
    .line 1728
    .line 1729
    move-result-object v4

    .line 1730
    check-cast v4, Ljava/lang/String;

    .line 1731
    .line 1732
    invoke-virtual {v5}, Lskw;->t()Ljava/util/Locale;

    .line 1733
    .line 1734
    .line 1735
    move-result-object v6

    .line 1736
    move-object v7, v3

    .line 1737
    check-cast v7, Ljava/lang/String;

    .line 1738
    .line 1739
    invoke-virtual {v7, v6}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1740
    .line 1741
    .line 1742
    move-result-object v6

    .line 1743
    invoke-virtual {v4, v6}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 1744
    .line 1745
    .line 1746
    move-result v4

    .line 1747
    if-eqz v4, :cond_21

    .line 1748
    .line 1749
    invoke-interface {v8, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 1750
    .line 1751
    .line 1752
    :cond_21
    goto :goto_b

    .line 1753
    :cond_22
    :goto_c
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 1754
    .line 1755
    .line 1756
    move-result v2

    .line 1757
    if-ge v10, v2, :cond_25

    .line 1758
    .line 1759
    iget-object v2, v0, Lgql;->b:Ljava/lang/Object;

    .line 1760
    .line 1761
    add-int/lit8 v4, v10, -0x1

    .line 1762
    .line 1763
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1764
    .line 1765
    .line 1766
    move-result-object v2

    .line 1767
    check-cast v2, Ljava/util/Locale;

    .line 1768
    .line 1769
    move-object v4, v3

    .line 1770
    check-cast v4, Ljava/lang/String;

    .line 1771
    .line 1772
    invoke-virtual {v4, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1773
    .line 1774
    .line 1775
    move-result-object v2

    .line 1776
    invoke-interface {v1, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1777
    .line 1778
    .line 1779
    move-result-object v4

    .line 1780
    if-eqz v4, :cond_24

    .line 1781
    .line 1782
    invoke-interface {v1, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1783
    .line 1784
    .line 1785
    move-result-object v4

    .line 1786
    check-cast v4, Ljava/util/Map;

    .line 1787
    .line 1788
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1789
    .line 1790
    .line 1791
    move-result-object v4

    .line 1792
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1793
    .line 1794
    .line 1795
    move-result-object v4

    .line 1796
    :goto_d
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 1797
    .line 1798
    .line 1799
    move-result v5

    .line 1800
    if-eqz v5, :cond_24

    .line 1801
    .line 1802
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1803
    .line 1804
    .line 1805
    move-result-object v5

    .line 1806
    check-cast v5, Ljava/util/Map$Entry;

    .line 1807
    .line 1808
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1809
    .line 1810
    .line 1811
    move-result-object v6

    .line 1812
    check-cast v6, Ljava/lang/String;

    .line 1813
    .line 1814
    invoke-virtual {v6, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 1815
    .line 1816
    .line 1817
    move-result v6

    .line 1818
    if-eqz v6, :cond_23

    .line 1819
    .line 1820
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1821
    .line 1822
    .line 1823
    move-result-object v5

    .line 1824
    check-cast v5, Lskw;

    .line 1825
    .line 1826
    invoke-interface {v8, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 1827
    .line 1828
    .line 1829
    :cond_23
    goto :goto_d

    .line 1830
    :cond_24
    add-int/lit8 v10, v10, 0x1

    .line 1831
    .line 1832
    goto :goto_c

    .line 1833
    :cond_25
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1834
    .line 1835
    check-cast v3, Ljava/lang/String;

    .line 1836
    .line 1837
    invoke-virtual {v3, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1838
    .line 1839
    .line 1840
    move-result-object v1

    .line 1841
    sget-object v2, Ligw;->a:Lwze;

    .line 1842
    .line 1843
    invoke-virtual {v2}, Lwze;->js()Lxaf;

    .line 1844
    .line 1845
    .line 1846
    move-result-object v2

    .line 1847
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 1848
    .line 1849
    .line 1850
    move-result-object v2

    .line 1851
    :goto_e
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 1852
    .line 1853
    .line 1854
    move-result v3

    .line 1855
    if-eqz v3, :cond_3c

    .line 1856
    .line 1857
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1858
    .line 1859
    .line 1860
    move-result-object v3

    .line 1861
    check-cast v3, Ljava/util/Map$Entry;

    .line 1862
    .line 1863
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1864
    .line 1865
    .line 1866
    move-result-object v4

    .line 1867
    check-cast v4, Lwyx;

    .line 1868
    .line 1869
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1870
    .line 1871
    .line 1872
    move-result v5

    .line 1873
    move v6, v9

    .line 1874
    :goto_f
    if-ge v6, v5, :cond_28

    .line 1875
    .line 1876
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1877
    .line 1878
    .line 1879
    move-result-object v7

    .line 1880
    check-cast v7, Ljava/lang/String;

    .line 1881
    .line 1882
    invoke-virtual {v7, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 1883
    .line 1884
    .line 1885
    move-result v7

    .line 1886
    add-int/lit8 v6, v6, 0x1

    .line 1887
    .line 1888
    if-eqz v7, :cond_27

    .line 1889
    .line 1890
    iget-object v4, v0, Lgql;->c:Ljava/lang/Object;

    .line 1891
    .line 1892
    check-cast v4, Ligw;

    .line 1893
    .line 1894
    iget-object v4, v4, Ligw;->d:Lwyx;

    .line 1895
    .line 1896
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 1897
    .line 1898
    .line 1899
    move-result v5

    .line 1900
    move v6, v9

    .line 1901
    :goto_10
    if-ge v6, v5, :cond_28

    .line 1902
    .line 1903
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1904
    .line 1905
    .line 1906
    move-result-object v7

    .line 1907
    check-cast v7, Lskw;

    .line 1908
    .line 1909
    iget-object v10, v7, Lskw;->g:Ljava/lang/String;

    .line 1910
    .line 1911
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1912
    .line 1913
    .line 1914
    move-result-object v11

    .line 1915
    check-cast v11, Ljava/lang/CharSequence;

    .line 1916
    .line 1917
    invoke-static {v10, v11}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 1918
    .line 1919
    .line 1920
    move-result v10

    .line 1921
    if-eqz v10, :cond_26

    .line 1922
    .line 1923
    invoke-interface {v8, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 1924
    .line 1925
    .line 1926
    :cond_26
    add-int/lit8 v6, v6, 0x1

    .line 1927
    .line 1928
    goto :goto_10

    .line 1929
    :cond_27
    goto :goto_f

    .line 1930
    :cond_28
    goto :goto_e

    .line 1931
    :pswitch_15
    move-object/from16 v8, p1

    .line 1932
    .line 1933
    check-cast v8, Lwyx;

    .line 1934
    .line 1935
    iget-object v1, v0, Lgql;->c:Ljava/lang/Object;

    .line 1936
    .line 1937
    sget-object v2, Lovu;->e:Lovu;

    .line 1938
    .line 1939
    check-cast v1, Lhnh;

    .line 1940
    .line 1941
    iget-object v1, v1, Lhnh;->f:Livf;

    .line 1942
    .line 1943
    iget-object v3, v0, Lgql;->a:Ljava/lang/Object;

    .line 1944
    .line 1945
    iget-object v0, v0, Lgql;->b:Ljava/lang/Object;

    .line 1946
    .line 1947
    check-cast v0, Ljava/lang/String;

    .line 1948
    .line 1949
    check-cast v3, Lrmc;

    .line 1950
    .line 1951
    invoke-virtual {v1, v0, v2, v3, v8}, Livf;->d(Ljava/lang/String;Lovu;Lrmc;Lwyx;)V

    .line 1952
    .line 1953
    .line 1954
    return-object v8

    .line 1955
    :pswitch_16
    move-object/from16 v1, p1

    .line 1956
    .line 1957
    check-cast v1, Lpho;

    .line 1958
    .line 1959
    if-eqz v1, :cond_2a

    .line 1960
    .line 1961
    iget-object v2, v0, Lgql;->a:Ljava/lang/Object;

    .line 1962
    .line 1963
    check-cast v2, Lhjn;

    .line 1964
    .line 1965
    iget-object v3, v2, Lhjn;->a:Lhjo;

    .line 1966
    .line 1967
    iget-object v3, v3, Lhjo;->b:Lphq;

    .line 1968
    .line 1969
    invoke-interface {v3, v1}, Lphq;->s(Lpho;)Z

    .line 1970
    .line 1971
    .line 1972
    move-result v5

    .line 1973
    if-nez v5, :cond_29

    .line 1974
    .line 1975
    invoke-static {v1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 1976
    .line 1977
    .line 1978
    move-result-object v5

    .line 1979
    invoke-interface {v3, v5}, Lphq;->k(Ljava/util/Collection;)V

    .line 1980
    .line 1981
    .line 1982
    :cond_29
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 1983
    .line 1984
    invoke-static {v3, v1}, Lppj;->h(Lphq;Lpho;)V

    .line 1985
    .line 1986
    .line 1987
    sget-object v1, Lhjr;->a:Lxhg;

    .line 1988
    .line 1989
    check-cast v0, Landroid/content/Context;

    .line 1990
    .line 1991
    const v1, 0x7f140472

    .line 1992
    .line 1993
    .line 1994
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 1995
    .line 1996
    .line 1997
    move-result-object v13

    .line 1998
    const v1, 0x7f140473

    .line 1999
    .line 2000
    .line 2001
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 2002
    .line 2003
    .line 2004
    move-result-object v14

    .line 2005
    new-instance v15, Lfep;

    .line 2006
    .line 2007
    const/16 v0, 0xb

    .line 2008
    .line 2009
    invoke-direct {v15, v0}, Lfep;-><init>(I)V

    .line 2010
    .line 2011
    .line 2012
    const-string v12, ""

    .line 2013
    .line 2014
    const/16 v16, 0x0

    .line 2015
    .line 2016
    const-string v11, "HandwritingPromoToast"

    .line 2017
    .line 2018
    invoke-static/range {v11 .. v16}, Lrxi;->b(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Landroid/view/View$OnClickListener;Landroid/view/View$OnClickListener;)Loyq;

    .line 2019
    .line 2020
    .line 2021
    move-result-object v0

    .line 2022
    invoke-virtual {v0, v10}, Loyq;->n(Z)V

    .line 2023
    .line 2024
    .line 2025
    invoke-virtual {v0, v10}, Loyq;->q(Z)V

    .line 2026
    .line 2027
    .line 2028
    sget-object v1, Lhjr;->b:Lj$/time/Duration;

    .line 2029
    .line 2030
    invoke-virtual {v0, v1}, Loyq;->p(Lj$/time/Duration;)V

    .line 2031
    .line 2032
    .line 2033
    new-instance v1, Lhoc;

    .line 2034
    .line 2035
    invoke-direct {v1, v10}, Lhoc;-><init>(I)V

    .line 2036
    .line 2037
    .line 2038
    iput-object v1, v0, Loyq;->b:Loyy;

    .line 2039
    .line 2040
    invoke-virtual {v0}, Loyq;->a()Loyz;

    .line 2041
    .line 2042
    .line 2043
    move-result-object v0

    .line 2044
    sget-object v1, Lnqi;->b:Lnqi;

    .line 2045
    .line 2046
    new-instance v3, Lhex;

    .line 2047
    .line 2048
    invoke-direct {v3, v0, v4}, Lhex;-><init>(Ljava/lang/Object;I)V

    .line 2049
    .line 2050
    .line 2051
    const-wide/16 v4, 0x3e8

    .line 2052
    .line 2053
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 2054
    .line 2055
    invoke-interface {v1, v3, v4, v5, v0}, Lycf;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 2056
    .line 2057
    .line 2058
    move-result-object v0

    .line 2059
    new-instance v1, Lpld;

    .line 2060
    .line 2061
    invoke-direct {v1, v2, v10}, Lpld;-><init>(Lhjn;I)V

    .line 2062
    .line 2063
    .line 2064
    sget-object v2, Lyav;->a:Lyav;

    .line 2065
    .line 2066
    invoke-static {v0, v1, v2}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 2067
    .line 2068
    .line 2069
    return-object v8

    .line 2070
    :cond_2a
    iget-object v0, v0, Lgql;->b:Ljava/lang/Object;

    .line 2071
    .line 2072
    sget-object v1, Lhjo;->a:Lxhg;

    .line 2073
    .line 2074
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 2075
    .line 2076
    .line 2077
    move-result-object v1

    .line 2078
    check-cast v1, Lxhd;

    .line 2079
    .line 2080
    const/16 v2, 0x123

    .line 2081
    .line 2082
    const-string v3, "HandwritingPromoExtension.java"

    .line 2083
    .line 2084
    const-string v4, "com/google/android/apps/inputmethod/libs/handwritingpromo/HandwritingPromoExtension$2"

    .line 2085
    .line 2086
    const-string v5, "onPrepare"

    .line 2087
    .line 2088
    invoke-interface {v1, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2089
    .line 2090
    .line 2091
    move-result-object v1

    .line 2092
    check-cast v1, Lxhd;

    .line 2093
    .line 2094
    const-string v2, "Failed to get input method entry for the handwriting keyboard of %s."

    .line 2095
    .line 2096
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 2097
    .line 2098
    .line 2099
    return-object v8

    .line 2100
    :pswitch_17
    move-object/from16 v1, p1

    .line 2101
    .line 2102
    check-cast v1, Lhga;

    .line 2103
    .line 2104
    sget-object v2, Lxvj;->a:Lxvj;

    .line 2105
    .line 2106
    iget v3, v1, Lhga;->f:I

    .line 2107
    .line 2108
    iget-object v4, v0, Lgql;->b:Ljava/lang/Object;

    .line 2109
    .line 2110
    check-cast v4, Lhgh;

    .line 2111
    .line 2112
    iget v5, v4, Lhgh;->j:I

    .line 2113
    .line 2114
    iget-object v8, v0, Lgql;->c:Ljava/lang/Object;

    .line 2115
    .line 2116
    const/4 v11, 0x3

    .line 2117
    if-lt v3, v5, :cond_2c

    .line 2118
    .line 2119
    iget-object v0, v0, Lgql;->a:Ljava/lang/Object;

    .line 2120
    .line 2121
    iget v3, v1, Lhga;->g:I

    .line 2122
    .line 2123
    iget v5, v4, Lhgh;->k:I

    .line 2124
    .line 2125
    const-string v12, "PromoInfoProtoStore.java"

    .line 2126
    .line 2127
    const-string v13, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromoInfoProtoStore"

    .line 2128
    .line 2129
    if-lt v3, v5, :cond_30

    .line 2130
    .line 2131
    sget-object v3, Lhgf;->a:Lxhg;

    .line 2132
    .line 2133
    invoke-virtual {v3}, Lxgw;->b()Lxhu;

    .line 2134
    .line 2135
    .line 2136
    move-result-object v3

    .line 2137
    check-cast v3, Lxhd;

    .line 2138
    .line 2139
    const-string v5, "resetOnReeducation"

    .line 2140
    .line 2141
    const/16 v6, 0xa3

    .line 2142
    .line 2143
    invoke-interface {v3, v13, v5, v6, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2144
    .line 2145
    .line 2146
    move-result-object v3

    .line 2147
    check-cast v3, Lxhd;

    .line 2148
    .line 2149
    const-string v5, "resetOnReeducation: %s"

    .line 2150
    .line 2151
    invoke-interface {v3, v5, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 2152
    .line 2153
    .line 2154
    sget-object v3, Lhfz;->a:Lhfz;

    .line 2155
    .line 2156
    move-object v5, v8

    .line 2157
    check-cast v5, Lhfz;

    .line 2158
    .line 2159
    invoke-virtual {v5, v3}, Lhfz;->equals(Ljava/lang/Object;)Z

    .line 2160
    .line 2161
    .line 2162
    move-result v3

    .line 2163
    if-eqz v3, :cond_2b

    .line 2164
    .line 2165
    sget-object v0, Lybx;->a:Lycb;

    .line 2166
    .line 2167
    goto :goto_11

    .line 2168
    :cond_2b
    check-cast v0, Lhgf;

    .line 2169
    .line 2170
    iget-object v3, v0, Lhgf;->c:Lluk;

    .line 2171
    .line 2172
    new-instance v5, Lfld;

    .line 2173
    .line 2174
    invoke-direct {v5, v8, v11}, Lfld;-><init>(Ljava/lang/Object;I)V

    .line 2175
    .line 2176
    .line 2177
    invoke-virtual {v3, v5}, Lluk;->i(Lbms;)Lycb;

    .line 2178
    .line 2179
    .line 2180
    move-result-object v3

    .line 2181
    new-instance v5, Lgsh;

    .line 2182
    .line 2183
    const/16 v6, 0x11

    .line 2184
    .line 2185
    invoke-direct {v5, v6}, Lgsh;-><init>(I)V

    .line 2186
    .line 2187
    .line 2188
    iget-object v0, v0, Lhgf;->b:Ljava/util/concurrent/Executor;

    .line 2189
    .line 2190
    invoke-static {v3, v5, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 2191
    .line 2192
    .line 2193
    :cond_2c
    :goto_11
    iget-object v0, v1, Lhga;->e:Laaxu;

    .line 2194
    .line 2195
    invoke-interface {v0}, Laaxu;->size()I

    .line 2196
    .line 2197
    .line 2198
    move-result v0

    .line 2199
    iget v3, v4, Lhgh;->h:I

    .line 2200
    .line 2201
    if-lt v0, v3, :cond_2d

    .line 2202
    .line 2203
    sget-object v0, Lxvj;->h:Lxvj;

    .line 2204
    .line 2205
    goto/16 :goto_13

    .line 2206
    .line 2207
    :cond_2d
    iget-object v0, v1, Lhga;->e:Laaxu;

    .line 2208
    .line 2209
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 2210
    .line 2211
    .line 2212
    move-result v1

    .line 2213
    if-eqz v1, :cond_2f

    .line 2214
    .line 2215
    add-int/lit8 v3, v1, -0x1

    .line 2216
    .line 2217
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 2218
    .line 2219
    .line 2220
    move-result-object v5

    .line 2221
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 2222
    .line 2223
    .line 2224
    move-result-object v3

    .line 2225
    check-cast v3, Laazg;

    .line 2226
    .line 2227
    invoke-static {v3}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 2228
    .line 2229
    .line 2230
    move-result-object v3

    .line 2231
    sget-object v6, Lhgh;->b:Lj$/time/Duration;

    .line 2232
    .line 2233
    invoke-virtual {v3, v6}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 2234
    .line 2235
    .line 2236
    move-result-object v3

    .line 2237
    invoke-virtual {v3, v5}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 2238
    .line 2239
    .line 2240
    move-result v3

    .line 2241
    if-nez v3, :cond_2e

    .line 2242
    .line 2243
    iget v3, v4, Lhgh;->i:I

    .line 2244
    .line 2245
    if-lt v1, v3, :cond_2f

    .line 2246
    .line 2247
    sub-int/2addr v1, v3

    .line 2248
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 2249
    .line 2250
    .line 2251
    move-result-object v0

    .line 2252
    check-cast v0, Laazg;

    .line 2253
    .line 2254
    invoke-static {v0}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 2255
    .line 2256
    .line 2257
    move-result-object v0

    .line 2258
    sget-object v1, Lhgh;->c:Lj$/time/Duration;

    .line 2259
    .line 2260
    invoke-virtual {v0, v1}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 2261
    .line 2262
    .line 2263
    move-result-object v0

    .line 2264
    invoke-virtual {v0, v5}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 2265
    .line 2266
    .line 2267
    move-result v0

    .line 2268
    if-eqz v0, :cond_2f

    .line 2269
    .line 2270
    :cond_2e
    sget-object v0, Lxvj;->i:Lxvj;

    .line 2271
    .line 2272
    goto :goto_13

    .line 2273
    :cond_2f
    move-object v0, v2

    .line 2274
    goto :goto_13

    .line 2275
    :cond_30
    sget-object v1, Lhgf;->a:Lxhg;

    .line 2276
    .line 2277
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 2278
    .line 2279
    .line 2280
    move-result-object v1

    .line 2281
    check-cast v1, Lxhd;

    .line 2282
    .line 2283
    const-string v3, "incrementSkippedCountForEditType"

    .line 2284
    .line 2285
    const/16 v5, 0xc0

    .line 2286
    .line 2287
    invoke-interface {v1, v13, v3, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 2288
    .line 2289
    .line 2290
    move-result-object v1

    .line 2291
    check-cast v1, Lxhd;

    .line 2292
    .line 2293
    const-string v3, "incrementSkippedCountForEditType: %s"

    .line 2294
    .line 2295
    invoke-interface {v1, v3, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 2296
    .line 2297
    .line 2298
    sget-object v1, Lhfz;->a:Lhfz;

    .line 2299
    .line 2300
    move-object v3, v8

    .line 2301
    check-cast v3, Lhfz;

    .line 2302
    .line 2303
    invoke-virtual {v3, v1}, Lhfz;->equals(Ljava/lang/Object;)Z

    .line 2304
    .line 2305
    .line 2306
    move-result v1

    .line 2307
    if-eqz v1, :cond_31

    .line 2308
    .line 2309
    sget-object v0, Lybx;->a:Lycb;

    .line 2310
    .line 2311
    goto :goto_12

    .line 2312
    :cond_31
    check-cast v0, Lhgf;

    .line 2313
    .line 2314
    iget-object v1, v0, Lhgf;->c:Lluk;

    .line 2315
    .line 2316
    new-instance v3, Lfld;

    .line 2317
    .line 2318
    invoke-direct {v3, v8, v7}, Lfld;-><init>(Ljava/lang/Object;I)V

    .line 2319
    .line 2320
    .line 2321
    invoke-virtual {v1, v3}, Lluk;->i(Lbms;)Lycb;

    .line 2322
    .line 2323
    .line 2324
    move-result-object v1

    .line 2325
    new-instance v3, Lgsh;

    .line 2326
    .line 2327
    invoke-direct {v3, v6}, Lgsh;-><init>(I)V

    .line 2328
    .line 2329
    .line 2330
    iget-object v0, v0, Lhgf;->b:Ljava/util/concurrent/Executor;

    .line 2331
    .line 2332
    invoke-static {v1, v3, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 2333
    .line 2334
    .line 2335
    :goto_12
    sget-object v0, Lxvj;->j:Lxvj;

    .line 2336
    .line 2337
    :goto_13
    if-ne v0, v2, :cond_32

    .line 2338
    .line 2339
    sget-object v8, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 2340
    .line 2341
    return-object v8

    .line 2342
    :cond_32
    move-object v1, v8

    .line 2343
    check-cast v1, Lhfz;

    .line 2344
    .line 2345
    invoke-static {v1}, Lhgh;->a(Lhfz;)Z

    .line 2346
    .line 2347
    .line 2348
    move-result v1

    .line 2349
    if-eqz v1, :cond_33

    .line 2350
    .line 2351
    iget-object v1, v4, Lhgh;->g:Lqhw;

    .line 2352
    .line 2353
    sget-object v2, Lisb;->g:Lisb;

    .line 2354
    .line 2355
    new-array v3, v7, [Ljava/lang/Object;

    .line 2356
    .line 2357
    aput-object v8, v3, v9

    .line 2358
    .line 2359
    aput-object v0, v3, v10

    .line 2360
    .line 2361
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 2362
    .line 2363
    .line 2364
    goto :goto_14

    .line 2365
    :cond_33
    iget-object v1, v4, Lhgh;->g:Lqhw;

    .line 2366
    .line 2367
    sget-object v2, Lisg;->n:Lisg;

    .line 2368
    .line 2369
    new-array v3, v11, [Ljava/lang/Object;

    .line 2370
    .line 2371
    aput-object v8, v3, v9

    .line 2372
    .line 2373
    aput-object v0, v3, v10

    .line 2374
    .line 2375
    sget-object v0, Lxvk;->a:Lxvk;

    .line 2376
    .line 2377
    aput-object v0, v3, v7

    .line 2378
    .line 2379
    invoke-interface {v1, v2, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 2380
    .line 2381
    .line 2382
    :goto_14
    sget-object v8, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 2383
    .line 2384
    return-object v8

    .line 2385
    :pswitch_18
    move-object/from16 v1, p1

    .line 2386
    .line 2387
    check-cast v1, Ljava/util/List;

    .line 2388
    .line 2389
    sget v2, Lfrk;->c:I

    .line 2390
    .line 2391
    new-instance v2, Ljava/util/ArrayList;

    .line 2392
    .line 2393
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 2394
    .line 2395
    .line 2396
    if-eqz v1, :cond_35

    .line 2397
    .line 2398
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2399
    .line 2400
    .line 2401
    move-result-object v1

    .line 2402
    :goto_15
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 2403
    .line 2404
    .line 2405
    move-result v3

    .line 2406
    if-eqz v3, :cond_35

    .line 2407
    .line 2408
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 2409
    .line 2410
    .line 2411
    move-result-object v3

    .line 2412
    check-cast v3, Ljava/util/List;

    .line 2413
    .line 2414
    if-eqz v3, :cond_34

    .line 2415
    .line 2416
    invoke-interface {v2, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 2417
    .line 2418
    .line 2419
    :cond_34
    goto :goto_15

    .line 2420
    :cond_35
    iget-object v1, v0, Lgql;->b:Ljava/lang/Object;

    .line 2421
    .line 2422
    new-instance v3, Lagm;

    .line 2423
    .line 2424
    invoke-direct {v3, v6}, Lagm;-><init>(I)V

    .line 2425
    .line 2426
    .line 2427
    invoke-static {v2, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 2428
    .line 2429
    .line 2430
    new-instance v3, Lxag;

    .line 2431
    .line 2432
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 2433
    .line 2434
    .line 2435
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 2436
    .line 2437
    .line 2438
    move-result v4

    .line 2439
    if-nez v4, :cond_36

    .line 2440
    .line 2441
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 2442
    .line 2443
    .line 2444
    move-result-object v4

    .line 2445
    check-cast v4, Loje;

    .line 2446
    .line 2447
    iget-object v4, v4, Loje;->a:Ljava/lang/String;

    .line 2448
    .line 2449
    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 2450
    .line 2451
    .line 2452
    move-result v4

    .line 2453
    if-nez v4, :cond_37

    .line 2454
    .line 2455
    :cond_36
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 2456
    .line 2457
    .line 2458
    move-result-object v4

    .line 2459
    invoke-virtual {v3, v1, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2460
    .line 2461
    .line 2462
    :cond_37
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 2463
    .line 2464
    .line 2465
    move-result v1

    .line 2466
    move v4, v9

    .line 2467
    move v5, v4

    .line 2468
    :goto_16
    if-ge v9, v1, :cond_3a

    .line 2469
    .line 2470
    invoke-interface {v2, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 2471
    .line 2472
    .line 2473
    move-result-object v6

    .line 2474
    check-cast v6, Loje;

    .line 2475
    .line 2476
    iget-object v7, v6, Loje;->a:Ljava/lang/String;

    .line 2477
    .line 2478
    invoke-virtual {v7}, Ljava/lang/String;->length()I

    .line 2479
    .line 2480
    .line 2481
    move-result v8

    .line 2482
    iget v10, v6, Loje;->b:I

    .line 2483
    .line 2484
    iget v6, v6, Loje;->c:I

    .line 2485
    .line 2486
    add-int/2addr v8, v6

    .line 2487
    if-ne v6, v4, :cond_38

    .line 2488
    .line 2489
    if-ne v8, v5, :cond_38

    .line 2490
    .line 2491
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 2492
    .line 2493
    .line 2494
    move-result-object v6

    .line 2495
    invoke-virtual {v3, v7, v6}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2496
    .line 2497
    .line 2498
    goto :goto_17

    .line 2499
    :cond_38
    if-le v8, v5, :cond_39

    .line 2500
    .line 2501
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 2502
    .line 2503
    .line 2504
    move-result-object v4

    .line 2505
    invoke-virtual {v3, v7, v4}, Lxag;->b(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 2506
    .line 2507
    .line 2508
    move v4, v6

    .line 2509
    move v5, v8

    .line 2510
    :cond_39
    :goto_17
    add-int/lit8 v9, v9, 0x1

    .line 2511
    .line 2512
    goto :goto_16

    .line 2513
    :cond_3a
    iget-object v0, v0, Lgql;->c:Ljava/lang/Object;

    .line 2514
    .line 2515
    invoke-virtual {v3}, Lxag;->a()Lxai;

    .line 2516
    .line 2517
    .line 2518
    move-result-object v1

    .line 2519
    new-instance v2, Ljava/util/ArrayList;

    .line 2520
    .line 2521
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 2522
    .line 2523
    .line 2524
    check-cast v0, Lfqz;

    .line 2525
    .line 2526
    iget-object v3, v0, Lfqz;->e:Lj$/time/Instant;

    .line 2527
    .line 2528
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 2529
    .line 2530
    .line 2531
    move-result-wide v3

    .line 2532
    invoke-virtual {v0}, Lfqz;->e()I

    .line 2533
    .line 2534
    .line 2535
    move-result v0

    .line 2536
    invoke-interface {v1}, Lxdk;->e()I

    .line 2537
    .line 2538
    .line 2539
    move-result v5

    .line 2540
    add-int/lit8 v5, v5, -0x1

    .line 2541
    .line 2542
    invoke-interface {v1}, Lxdk;->f()Ljava/util/Collection;

    .line 2543
    .line 2544
    .line 2545
    move-result-object v1

    .line 2546
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2547
    .line 2548
    .line 2549
    move-result-object v1

    .line 2550
    :goto_18
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 2551
    .line 2552
    .line 2553
    move-result v6

    .line 2554
    if-eqz v6, :cond_3b

    .line 2555
    .line 2556
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 2557
    .line 2558
    .line 2559
    move-result-object v6

    .line 2560
    check-cast v6, Ljava/util/Map$Entry;

    .line 2561
    .line 2562
    new-instance v7, Lfqy;

    .line 2563
    .line 2564
    invoke-direct {v7}, Lfqy;-><init>()V

    .line 2565
    .line 2566
    .line 2567
    int-to-long v8, v5

    .line 2568
    sub-long v8, v3, v8

    .line 2569
    .line 2570
    iput-wide v8, v7, Lfqy;->a:J

    .line 2571
    .line 2572
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 2573
    .line 2574
    .line 2575
    move-result-object v8

    .line 2576
    check-cast v8, Ljava/lang/String;

    .line 2577
    .line 2578
    invoke-virtual {v7, v8}, Lfqy;->f(Ljava/lang/String;)V

    .line 2579
    .line 2580
    .line 2581
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 2582
    .line 2583
    .line 2584
    move-result-object v6

    .line 2585
    check-cast v6, Ljava/lang/Integer;

    .line 2586
    .line 2587
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 2588
    .line 2589
    .line 2590
    move-result v6

    .line 2591
    invoke-virtual {v7, v6}, Lfqy;->a(I)V

    .line 2592
    .line 2593
    .line 2594
    invoke-virtual {v7, v0}, Lfqy;->d(I)V

    .line 2595
    .line 2596
    .line 2597
    invoke-static {v3, v4}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 2598
    .line 2599
    .line 2600
    move-result-object v6

    .line 2601
    iput-object v6, v7, Lfqy;->b:Lj$/time/Instant;

    .line 2602
    .line 2603
    new-instance v6, Lfqz;

    .line 2604
    .line 2605
    invoke-direct {v6, v7}, Lfqz;-><init>(Lfqy;)V

    .line 2606
    .line 2607
    .line 2608
    invoke-interface {v2, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 2609
    .line 2610
    .line 2611
    add-int/lit8 v5, v5, -0x1

    .line 2612
    .line 2613
    goto :goto_18

    .line 2614
    :cond_3b
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 2615
    .line 2616
    .line 2617
    move-result-object v8

    .line 2618
    goto :goto_19

    .line 2619
    :pswitch_19
    move/from16 v16, v3

    .line 2620
    .line 2621
    move-object/from16 v1, p1

    .line 2622
    .line 2623
    check-cast v1, Lwyx;

    .line 2624
    .line 2625
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2626
    .line 2627
    .line 2628
    move-result-object v1

    .line 2629
    new-instance v3, Lfum;

    .line 2630
    .line 2631
    iget-object v5, v0, Lgql;->b:Ljava/lang/Object;

    .line 2632
    .line 2633
    invoke-direct {v3, v5, v2}, Lfum;-><init>(Ljava/lang/Object;I)V

    .line 2634
    .line 2635
    .line 2636
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 2637
    .line 2638
    .line 2639
    move-result-object v1

    .line 2640
    iget-object v2, v0, Lgql;->c:Ljava/lang/Object;

    .line 2641
    .line 2642
    new-instance v3, Lfqu;

    .line 2643
    .line 2644
    iget-object v0, v0, Lgql;->a:Ljava/lang/Object;

    .line 2645
    .line 2646
    invoke-direct {v3, v0, v2, v4}, Lfqu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 2647
    .line 2648
    .line 2649
    invoke-interface {v1, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 2650
    .line 2651
    .line 2652
    move-result-object v0

    .line 2653
    new-instance v1, Lgja;

    .line 2654
    .line 2655
    move/from16 v2, v16

    .line 2656
    .line 2657
    invoke-direct {v1, v2}, Lgja;-><init>(I)V

    .line 2658
    .line 2659
    .line 2660
    invoke-static {v1}, Lswa;->n(Ljava/util/function/Function;)Ljava/util/function/Predicate;

    .line 2661
    .line 2662
    .line 2663
    move-result-object v1

    .line 2664
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 2665
    .line 2666
    .line 2667
    move-result-object v0

    .line 2668
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 2669
    .line 2670
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 2671
    .line 2672
    .line 2673
    move-result-object v0

    .line 2674
    move-object v8, v0

    .line 2675
    check-cast v8, Lwyx;

    .line 2676
    .line 2677
    :cond_3c
    :goto_19
    return-object v8

    .line 2678
    nop

    .line 2679
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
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

    .line 2680
    .line 2681
    .line 2682
    .line 2683
    .line 2684
    .line 2685
    .line 2686
    .line 2687
    .line 2688
    .line 2689
    .line 2690
    .line 2691
    .line 2692
    .line 2693
    .line 2694
    .line 2695
    .line 2696
    .line 2697
    .line 2698
    .line 2699
    .line 2700
    .line 2701
    .line 2702
    .line 2703
    .line 2704
    .line 2705
    .line 2706
    .line 2707
    .line 2708
    .line 2709
    .line 2710
    .line 2711
    .line 2712
    .line 2713
    .line 2714
    .line 2715
    .line 2716
    .line 2717
    .line 2718
    .line 2719
    .line 2720
    .line 2721
    .line 2722
    .line 2723
    :pswitch_data_1
    .packed-switch 0x5
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
    .end packed-switch
.end method
