.class public final Lssa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvgg;


# static fields
.field public static final a:Lswa;

.field private static final b:Lxhg;

.field private static final c:Lkxz;


# instance fields
.field private final d:Lacsc;

.field private final e:Ltgq;

.field private final f:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lswa;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lssa;->a:Lswa;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/performer/TextActionPerformer"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lssa;->b:Lxhg;

    .line 15
    .line 16
    sget-object v0, Lkxz;->a:Lkxz;

    .line 17
    .line 18
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {v0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v1, Lkxz;

    .line 28
    .line 29
    const/16 v2, 0x43

    .line 30
    .line 31
    iput v2, v1, Lkxz;->b:I

    .line 32
    .line 33
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    const-string v1, "build(...)"

    .line 38
    .line 39
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    check-cast v0, Lkxz;

    .line 43
    .line 44
    sput-object v0, Lssa;->c:Lkxz;

    .line 45
    .line 46
    return-void
.end method

.method public constructor <init>(Lacsc;Lacjv;Ltgq;)V
    .locals 1

    .line 1
    const-string v0, "requests"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "dictationController"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "orationRequestUtil"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lssa;->d:Lacsc;

    .line 20
    .line 21
    iput-object p2, p0, Lssa;->f:Lacjv;

    .line 22
    .line 23
    iput-object p3, p0, Lssa;->e:Ltgq;

    .line 24
    .line 25
    return-void
.end method


# virtual methods
.method public final a(Lwoh;)Lycb;
    .locals 5

    .line 1
    const-string v0, "clientOp"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p1, Lwoh;->d:Lwog;

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Lwog;->a:Lwog;

    .line 11
    .line 12
    :cond_0
    iget-object v0, v0, Lwog;->b:Laaxu;

    .line 13
    .line 14
    invoke-interface {v0}, Laaxu;->size()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const-string v1, "perform"

    .line 19
    .line 20
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/execution/performer/TextActionPerformer"

    .line 21
    .line 22
    const-string v3, "TextActionPerformer.kt"

    .line 23
    .line 24
    if-nez v0, :cond_1

    .line 25
    .line 26
    sget-object p0, Lssa;->b:Lxhg;

    .line 27
    .line 28
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    const/16 p1, 0x2d

    .line 33
    .line 34
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    const-string p1, "No action arguments provided. [SD]"

    .line 41
    .line 42
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    sget-object p0, Lvgh;->a:Lwoi;

    .line 46
    .line 47
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0

    .line 52
    :cond_1
    sget-object v0, Labam;->a:Labam;

    .line 53
    .line 54
    const-class v0, Labam;

    .line 55
    .line 56
    const-string v4, "action_args"

    .line 57
    .line 58
    invoke-static {v0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    invoke-static {p1, v4, v0}, Lswj;->f(Lwoh;Ljava/lang/String;Laayo;)Laayi;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    check-cast p1, Labam;

    .line 67
    .line 68
    if-nez p1, :cond_2

    .line 69
    .line 70
    sget-object p0, Lssa;->b:Lxhg;

    .line 71
    .line 72
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    const/16 p1, 0x35

    .line 77
    .line 78
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    check-cast p0, Lxhd;

    .line 83
    .line 84
    const-string p1, "Action Argument is null. [SD]"

    .line 85
    .line 86
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    sget-object p0, Lvgh;->a:Lwoi;

    .line 90
    .line 91
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    return-object p0

    .line 96
    :cond_2
    iget p1, p1, Labam;->b:I

    .line 97
    .line 98
    invoke-static {p1}, Laakf;->g(I)I

    .line 99
    .line 100
    .line 101
    move-result p1

    .line 102
    if-nez p1, :cond_3

    .line 103
    .line 104
    const/4 p1, 0x1

    .line 105
    :cond_3
    add-int/lit8 p1, p1, -0x2

    .line 106
    .line 107
    packed-switch p1, :pswitch_data_0

    .line 108
    .line 109
    .line 110
    sget-object p0, Lssa;->b:Lxhg;

    .line 111
    .line 112
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    const/16 p1, 0x6c

    .line 117
    .line 118
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    check-cast p0, Lxhd;

    .line 123
    .line 124
    const-string p1, "Tried to perform an unrecognized action. [SD]"

    .line 125
    .line 126
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    sget-object p0, Lybx;->a:Lycb;

    .line 130
    .line 131
    goto/16 :goto_0

    .line 132
    .line 133
    :pswitch_0
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 134
    .line 135
    const/16 v0, 0x1a

    .line 136
    .line 137
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 138
    .line 139
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    goto/16 :goto_0

    .line 144
    .line 145
    :pswitch_1
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 146
    .line 147
    const/16 v0, 0x19

    .line 148
    .line 149
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 150
    .line 151
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    goto/16 :goto_0

    .line 156
    .line 157
    :pswitch_2
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 158
    .line 159
    const/16 v0, 0x18

    .line 160
    .line 161
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 162
    .line 163
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    goto/16 :goto_0

    .line 168
    .line 169
    :pswitch_3
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 170
    .line 171
    const/16 v0, 0x17

    .line 172
    .line 173
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 174
    .line 175
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    goto/16 :goto_0

    .line 180
    .line 181
    :pswitch_4
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 182
    .line 183
    const/16 v0, 0x16

    .line 184
    .line 185
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 186
    .line 187
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    goto/16 :goto_0

    .line 192
    .line 193
    :pswitch_5
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 194
    .line 195
    const/16 v0, 0x15

    .line 196
    .line 197
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 198
    .line 199
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    goto/16 :goto_0

    .line 204
    .line 205
    :pswitch_6
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 206
    .line 207
    const/16 v0, 0x14

    .line 208
    .line 209
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 210
    .line 211
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    goto/16 :goto_0

    .line 216
    .line 217
    :pswitch_7
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 218
    .line 219
    const/16 v0, 0x13

    .line 220
    .line 221
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 222
    .line 223
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    goto/16 :goto_0

    .line 228
    .line 229
    :pswitch_8
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 230
    .line 231
    const/16 v0, 0x12

    .line 232
    .line 233
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 234
    .line 235
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    goto/16 :goto_0

    .line 240
    .line 241
    :pswitch_9
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 242
    .line 243
    const/16 v0, 0x11

    .line 244
    .line 245
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 246
    .line 247
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    goto/16 :goto_0

    .line 252
    .line 253
    :pswitch_a
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 254
    .line 255
    const/16 v0, 0xf

    .line 256
    .line 257
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 258
    .line 259
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 260
    .line 261
    .line 262
    move-result-object p0

    .line 263
    goto/16 :goto_0

    .line 264
    .line 265
    :pswitch_b
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 266
    .line 267
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 268
    .line 269
    sget-object v0, Lssa;->c:Lkxz;

    .line 270
    .line 271
    invoke-virtual {p1, v0, p0}, Ltgq;->b(Lkxz;Lacsc;)Lycb;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    goto/16 :goto_0

    .line 276
    .line 277
    :pswitch_c
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 278
    .line 279
    const/16 v0, 0xb

    .line 280
    .line 281
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 282
    .line 283
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    goto/16 :goto_0

    .line 288
    .line 289
    :pswitch_d
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 290
    .line 291
    const/16 v0, 0xa

    .line 292
    .line 293
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 294
    .line 295
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    goto/16 :goto_0

    .line 300
    .line 301
    :pswitch_e
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 302
    .line 303
    const/16 v0, 0x10

    .line 304
    .line 305
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 306
    .line 307
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 308
    .line 309
    .line 310
    move-result-object p0

    .line 311
    goto :goto_0

    .line 312
    :pswitch_f
    iget-object p0, p0, Lssa;->f:Lacjv;

    .line 313
    .line 314
    sget-object p1, Lkxc;->h:Lkxc;

    .line 315
    .line 316
    invoke-virtual {p0, p1}, Lacjv;->A(Lkxc;)Lycb;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    goto :goto_0

    .line 321
    :pswitch_10
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 322
    .line 323
    const/16 v0, 0xc

    .line 324
    .line 325
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 326
    .line 327
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    goto :goto_0

    .line 332
    :pswitch_11
    sget-object p0, Lssa;->b:Lxhg;

    .line 333
    .line 334
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 335
    .line 336
    .line 337
    move-result-object p0

    .line 338
    const/16 p1, 0x50

    .line 339
    .line 340
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 341
    .line 342
    .line 343
    move-result-object p0

    .line 344
    check-cast p0, Lxhd;

    .line 345
    .line 346
    const-string p1, "No support for PASTE Action. [SD]"

    .line 347
    .line 348
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    sget-object p0, Lybx;->a:Lycb;

    .line 352
    .line 353
    goto :goto_0

    .line 354
    :pswitch_12
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 355
    .line 356
    const/4 v0, 0x6

    .line 357
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 358
    .line 359
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    goto :goto_0

    .line 364
    :pswitch_13
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 365
    .line 366
    const/4 v0, 0x5

    .line 367
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 368
    .line 369
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    goto :goto_0

    .line 374
    :pswitch_14
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 375
    .line 376
    const/4 v0, 0x7

    .line 377
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 378
    .line 379
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 380
    .line 381
    .line 382
    move-result-object p0

    .line 383
    goto :goto_0

    .line 384
    :pswitch_15
    iget-object p1, p0, Lssa;->e:Ltgq;

    .line 385
    .line 386
    const/16 v0, 0x8

    .line 387
    .line 388
    iget-object p0, p0, Lssa;->d:Lacsc;

    .line 389
    .line 390
    invoke-virtual {p1, v0, p0}, Ltgq;->c(ILacsc;)Lycb;

    .line 391
    .line 392
    .line 393
    move-result-object p0

    .line 394
    goto :goto_0

    .line 395
    :pswitch_16
    sget-object p0, Lssa;->b:Lxhg;

    .line 396
    .line 397
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 398
    .line 399
    .line 400
    move-result-object p0

    .line 401
    const/16 p1, 0x68

    .line 402
    .line 403
    invoke-interface {p0, v2, v1, p1, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 404
    .line 405
    .line 406
    move-result-object p0

    .line 407
    check-cast p0, Lxhd;

    .line 408
    .line 409
    const-string p1, "Tried to perform an undefined action. [SD]"

    .line 410
    .line 411
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 412
    .line 413
    .line 414
    sget-object p0, Lybx;->a:Lycb;

    .line 415
    .line 416
    :goto_0
    sget-object p1, Lvgh;->a:Lwoi;

    .line 417
    .line 418
    invoke-static {p0, p1}, Ltjs;->i(Lycb;Ljava/lang/Object;)Lycb;

    .line 419
    .line 420
    .line 421
    move-result-object p0

    .line 422
    return-object p0

    .line 423
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_16
        :pswitch_15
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
