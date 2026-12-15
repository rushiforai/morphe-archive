.class public final synthetic Lisy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lita;

.field public final synthetic b:Lkxk;


# direct methods
.method public synthetic constructor <init>(Lita;Lkxk;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lisy;->a:Lita;

    .line 5
    .line 6
    iput-object p2, p0, Lisy;->b:Lkxk;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 9

    .line 1
    iget-object v0, p0, Lisy;->b:Lkxk;

    .line 2
    .line 3
    iget v1, v0, Lkxk;->b:I

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    if-ne v1, v2, :cond_0

    .line 7
    .line 8
    iget-object v0, v0, Lkxk;->c:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast v0, Letb;

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sget-object v0, Letb;->a:Letb;

    .line 14
    .line 15
    :goto_0
    iget-object p0, p0, Lisy;->a:Lita;

    .line 16
    .line 17
    iget-object p0, p0, Lita;->a:Litb;

    .line 18
    .line 19
    iget-object p0, p0, Litb;->e:Liqf;

    .line 20
    .line 21
    iget-object v1, p0, Liqf;->d:Liqo;

    .line 22
    .line 23
    iget-object v3, v1, Liqo;->l:Lipm;

    .line 24
    .line 25
    invoke-virtual {v3}, Lipm;->a()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-nez v3, :cond_1

    .line 30
    .line 31
    sget-object p0, Liqf;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const/16 v0, 0x490

    .line 40
    .line 41
    const-string v2, "NgaExtension.java"

    .line 42
    .line 43
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/NgaExtension"

    .line 44
    .line 45
    const-string v4, "updateKeyboardUi"

    .line 46
    .line 47
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Lxhd;

    .line 52
    .line 53
    iget-object v0, v1, Liqo;->l:Lipm;

    .line 54
    .line 55
    const-string v1, "cannot update UI in state %s [SDG]"

    .line 56
    .line 57
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :cond_1
    iget-object v3, p0, Liqf;->C:Lity;

    .line 62
    .line 63
    iget v4, v0, Letb;->b:I

    .line 64
    .line 65
    and-int/2addr v4, v2

    .line 66
    if-eqz v4, :cond_3

    .line 67
    .line 68
    iget-object v2, v0, Letb;->c:Lesv;

    .line 69
    .line 70
    if-nez v2, :cond_2

    .line 71
    .line 72
    sget-object v2, Lesv;->a:Lesv;

    .line 73
    .line 74
    :cond_2
    iput-object v2, v3, Lity;->f:Lesv;

    .line 75
    .line 76
    iget-boolean v2, v3, Lity;->e:Z

    .line 77
    .line 78
    invoke-virtual {v3, v2}, Lity;->e(Z)V

    .line 79
    .line 80
    .line 81
    :cond_3
    iget-object v2, v3, Lity;->b:Liuc;

    .line 82
    .line 83
    iget v2, v0, Letb;->b:I

    .line 84
    .line 85
    and-int/lit8 v4, v2, 0x4

    .line 86
    .line 87
    const/4 v5, 0x0

    .line 88
    if-eqz v4, :cond_4

    .line 89
    .line 90
    sget-object v2, Liuc;->a:Lxhg;

    .line 91
    .line 92
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    check-cast v2, Lxhd;

    .line 97
    .line 98
    const/16 v4, 0x5f

    .line 99
    .line 100
    const-string v6, "UniversalDictationUiProxy.java"

    .line 101
    .line 102
    const-string v7, "com/google/android/apps/inputmethod/libs/nga/impl/ui/UniversalDictationUiProxy"

    .line 103
    .line 104
    const-string v8, "convertToUiCommand"

    .line 105
    .line 106
    invoke-interface {v2, v7, v8, v4, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    check-cast v2, Lxhd;

    .line 111
    .line 112
    const-string v4, "Education tip has been deprecated in b/322860171 [SDG]"

    .line 113
    .line 114
    invoke-interface {v2, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    goto/16 :goto_1

    .line 118
    .line 119
    :cond_4
    and-int/lit8 v4, v2, 0x10

    .line 120
    .line 121
    if-eqz v4, :cond_6

    .line 122
    .line 123
    sget-object v2, Leta;->a:Leta;

    .line 124
    .line 125
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 126
    .line 127
    .line 128
    move-result-object v2

    .line 129
    iget-object v4, v0, Letb;->e:Letf;

    .line 130
    .line 131
    if-nez v4, :cond_5

    .line 132
    .line 133
    sget-object v4, Letf;->a:Letf;

    .line 134
    .line 135
    :cond_5
    invoke-virtual {v2}, Laawz;->O()V

    .line 136
    .line 137
    .line 138
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 139
    .line 140
    check-cast v5, Leta;

    .line 141
    .line 142
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    iput-object v4, v5, Leta;->c:Ljava/lang/Object;

    .line 146
    .line 147
    const/4 v4, 0x5

    .line 148
    iput v4, v5, Leta;->b:I

    .line 149
    .line 150
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    move-object v5, v2

    .line 155
    check-cast v5, Leta;

    .line 156
    .line 157
    goto/16 :goto_1

    .line 158
    .line 159
    :cond_6
    and-int/lit8 v4, v2, 0x20

    .line 160
    .line 161
    if-eqz v4, :cond_8

    .line 162
    .line 163
    sget-object v2, Leta;->a:Leta;

    .line 164
    .line 165
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 166
    .line 167
    .line 168
    move-result-object v2

    .line 169
    iget-object v4, v0, Letb;->f:Letf;

    .line 170
    .line 171
    if-nez v4, :cond_7

    .line 172
    .line 173
    sget-object v4, Letf;->a:Letf;

    .line 174
    .line 175
    :cond_7
    invoke-virtual {v2}, Laawz;->O()V

    .line 176
    .line 177
    .line 178
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 179
    .line 180
    check-cast v5, Leta;

    .line 181
    .line 182
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    iput-object v4, v5, Leta;->c:Ljava/lang/Object;

    .line 186
    .line 187
    const/4 v4, 0x6

    .line 188
    iput v4, v5, Leta;->b:I

    .line 189
    .line 190
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 191
    .line 192
    .line 193
    move-result-object v2

    .line 194
    move-object v5, v2

    .line 195
    check-cast v5, Leta;

    .line 196
    .line 197
    goto/16 :goto_1

    .line 198
    .line 199
    :cond_8
    and-int/lit8 v4, v2, 0x40

    .line 200
    .line 201
    if-eqz v4, :cond_a

    .line 202
    .line 203
    sget-object v2, Leta;->a:Leta;

    .line 204
    .line 205
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 206
    .line 207
    .line 208
    move-result-object v2

    .line 209
    iget-object v4, v0, Letb;->g:Letg;

    .line 210
    .line 211
    if-nez v4, :cond_9

    .line 212
    .line 213
    sget-object v4, Letg;->a:Letg;

    .line 214
    .line 215
    :cond_9
    invoke-virtual {v2}, Laawz;->O()V

    .line 216
    .line 217
    .line 218
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 219
    .line 220
    check-cast v5, Leta;

    .line 221
    .line 222
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    iput-object v4, v5, Leta;->c:Ljava/lang/Object;

    .line 226
    .line 227
    const/4 v4, 0x7

    .line 228
    iput v4, v5, Leta;->b:I

    .line 229
    .line 230
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 231
    .line 232
    .line 233
    move-result-object v2

    .line 234
    move-object v5, v2

    .line 235
    check-cast v5, Leta;

    .line 236
    .line 237
    goto/16 :goto_1

    .line 238
    .line 239
    :cond_a
    and-int/lit16 v4, v2, 0x80

    .line 240
    .line 241
    if-eqz v4, :cond_c

    .line 242
    .line 243
    sget-object v2, Leta;->a:Leta;

    .line 244
    .line 245
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 246
    .line 247
    .line 248
    move-result-object v2

    .line 249
    iget-object v4, v0, Letb;->h:Letf;

    .line 250
    .line 251
    if-nez v4, :cond_b

    .line 252
    .line 253
    sget-object v4, Letf;->a:Letf;

    .line 254
    .line 255
    :cond_b
    invoke-virtual {v2}, Laawz;->O()V

    .line 256
    .line 257
    .line 258
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 259
    .line 260
    check-cast v5, Leta;

    .line 261
    .line 262
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    iput-object v4, v5, Leta;->c:Ljava/lang/Object;

    .line 266
    .line 267
    const/16 v4, 0xa

    .line 268
    .line 269
    iput v4, v5, Leta;->b:I

    .line 270
    .line 271
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 272
    .line 273
    .line 274
    move-result-object v2

    .line 275
    move-object v5, v2

    .line 276
    check-cast v5, Leta;

    .line 277
    .line 278
    goto :goto_1

    .line 279
    :cond_c
    and-int/lit16 v4, v2, 0x100

    .line 280
    .line 281
    if-eqz v4, :cond_e

    .line 282
    .line 283
    sget-object v2, Leta;->a:Leta;

    .line 284
    .line 285
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    iget-object v4, v0, Letb;->i:Letf;

    .line 290
    .line 291
    if-nez v4, :cond_d

    .line 292
    .line 293
    sget-object v4, Letf;->a:Letf;

    .line 294
    .line 295
    :cond_d
    invoke-virtual {v2}, Laawz;->O()V

    .line 296
    .line 297
    .line 298
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 299
    .line 300
    check-cast v5, Leta;

    .line 301
    .line 302
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    iput-object v4, v5, Leta;->c:Ljava/lang/Object;

    .line 306
    .line 307
    const/16 v4, 0xd

    .line 308
    .line 309
    iput v4, v5, Leta;->b:I

    .line 310
    .line 311
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 312
    .line 313
    .line 314
    move-result-object v2

    .line 315
    move-object v5, v2

    .line 316
    check-cast v5, Leta;

    .line 317
    .line 318
    goto :goto_1

    .line 319
    :cond_e
    and-int/lit16 v2, v2, 0x200

    .line 320
    .line 321
    if-eqz v2, :cond_10

    .line 322
    .line 323
    sget-object v2, Leta;->a:Leta;

    .line 324
    .line 325
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    iget-object v4, v0, Letb;->j:Letf;

    .line 330
    .line 331
    if-nez v4, :cond_f

    .line 332
    .line 333
    sget-object v4, Letf;->a:Letf;

    .line 334
    .line 335
    :cond_f
    invoke-virtual {v2}, Laawz;->O()V

    .line 336
    .line 337
    .line 338
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 339
    .line 340
    check-cast v5, Leta;

    .line 341
    .line 342
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    iput-object v4, v5, Leta;->c:Ljava/lang/Object;

    .line 346
    .line 347
    const/16 v4, 0x10

    .line 348
    .line 349
    iput v4, v5, Leta;->b:I

    .line 350
    .line 351
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    move-object v5, v2

    .line 356
    check-cast v5, Leta;

    .line 357
    .line 358
    :cond_10
    :goto_1
    invoke-virtual {v3, v5}, Lity;->c(Leta;)V

    .line 359
    .line 360
    .line 361
    sget-object v2, Lipj;->f:Lomh;

    .line 362
    .line 363
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object v2

    .line 367
    check-cast v2, Ljava/lang/Boolean;

    .line 368
    .line 369
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 370
    .line 371
    .line 372
    move-result v2

    .line 373
    const/4 v3, 0x0

    .line 374
    if-eqz v2, :cond_12

    .line 375
    .line 376
    iget-object v0, v0, Letb;->c:Lesv;

    .line 377
    .line 378
    if-nez v0, :cond_11

    .line 379
    .line 380
    sget-object v0, Lesv;->a:Lesv;

    .line 381
    .line 382
    :cond_11
    iget-object v0, v0, Lesv;->h:Ljava/lang/String;

    .line 383
    .line 384
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 385
    .line 386
    .line 387
    move-result v0

    .line 388
    if-nez v0, :cond_12

    .line 389
    .line 390
    const/4 v3, 0x1

    .line 391
    :cond_12
    iget-boolean v0, v1, Liqo;->j:Z

    .line 392
    .line 393
    if-eq v3, v0, :cond_13

    .line 394
    .line 395
    sget-object v0, Ljava/util/logging/Level;->INFO:Ljava/util/logging/Level;

    .line 396
    .line 397
    goto :goto_2

    .line 398
    :cond_13
    sget-object v0, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 399
    .line 400
    :goto_2
    sget-object v2, Liqo;->a:Lxhg;

    .line 401
    .line 402
    invoke-virtual {v2, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 403
    .line 404
    .line 405
    move-result-object v0

    .line 406
    const/16 v2, 0xa3

    .line 407
    .line 408
    const-string v4, "NgaStateManager.java"

    .line 409
    .line 410
    const-string v5, "com/google/android/apps/inputmethod/libs/nga/impl/NgaStateManager"

    .line 411
    .line 412
    const-string v6, "setLanguageIndicatorVisible"

    .line 413
    .line 414
    invoke-interface {v0, v5, v6, v2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 415
    .line 416
    .line 417
    move-result-object v0

    .line 418
    check-cast v0, Lxhd;

    .line 419
    .line 420
    iget-boolean v2, v1, Liqo;->j:Z

    .line 421
    .line 422
    const-string v4, "Language indicator visible %s -> %s"

    .line 423
    .line 424
    invoke-interface {v0, v4, v2, v3}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 425
    .line 426
    .line 427
    iput-boolean v3, v1, Liqo;->j:Z

    .line 428
    .line 429
    invoke-virtual {v1}, Liqo;->d()Z

    .line 430
    .line 431
    .line 432
    move-result v0

    .line 433
    if-eqz v0, :cond_14

    .line 434
    .line 435
    invoke-virtual {p0}, Liqf;->e()V

    .line 436
    .line 437
    .line 438
    :cond_14
    return-void
.end method
