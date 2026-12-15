.class public final synthetic Luav;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Luav;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luav;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luav;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Luay;Laaxe;I)V
    .locals 0

    .line 11
    iput p3, p0, Luav;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luav;->b:Ljava/lang/Object;

    iput-object p2, p0, Luav;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 13

    .line 1
    iget v0, p0, Luav;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Ludg;

    .line 10
    .line 11
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p0, Lubb;

    .line 16
    .line 17
    check-cast v0, Ludg;

    .line 18
    .line 19
    invoke-virtual {p0, v0, p1}, Lubb;->i(Ludg;Ludg;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0

    .line 24
    :pswitch_0
    check-cast p1, Ludg;

    .line 25
    .line 26
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 27
    .line 28
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 29
    .line 30
    check-cast p0, Lubb;

    .line 31
    .line 32
    check-cast v0, Ludg;

    .line 33
    .line 34
    invoke-virtual {p0, v0, p1}, Lubb;->i(Ludg;Ludg;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0

    .line 39
    :pswitch_1
    check-cast p1, Ludg;

    .line 40
    .line 41
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Luay;

    .line 46
    .line 47
    check-cast v0, Ludg;

    .line 48
    .line 49
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    return-object p0

    .line 54
    :pswitch_2
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 55
    .line 56
    move-object v1, v0

    .line 57
    check-cast v1, Luay;

    .line 58
    .line 59
    iget-object v2, v1, Luay;->a:Lubm;

    .line 60
    .line 61
    check-cast p1, Ludg;

    .line 62
    .line 63
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast p0, Ltxq;

    .line 66
    .line 67
    invoke-virtual {v2, p0}, Lubm;->a(Ltxq;)Lycb;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-virtual {v1, p0}, Luay;->n(Lycb;)Lycb;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    new-instance v2, Luav;

    .line 76
    .line 77
    const/4 v3, 0x5

    .line 78
    invoke-direct {v2, v0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 79
    .line 80
    .line 81
    iget-object p1, v1, Luay;->b:Ljava/util/concurrent/Executor;

    .line 82
    .line 83
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    return-object p0

    .line 88
    :pswitch_3
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 89
    .line 90
    move-object v1, v0

    .line 91
    check-cast v1, Luay;

    .line 92
    .line 93
    iget-object v3, v1, Luay;->a:Lubm;

    .line 94
    .line 95
    check-cast p1, Ludg;

    .line 96
    .line 97
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p0, Ltxx;

    .line 100
    .line 101
    invoke-virtual {v3, p0}, Lubm;->g(Ltxx;)Lycb;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-virtual {v1, p0}, Luay;->n(Lycb;)Lycb;

    .line 106
    .line 107
    .line 108
    move-result-object p0

    .line 109
    new-instance v3, Luav;

    .line 110
    .line 111
    invoke-direct {v3, v0, p1, v2}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 112
    .line 113
    .line 114
    iget-object p1, v1, Luay;->b:Ljava/util/concurrent/Executor;

    .line 115
    .line 116
    invoke-static {p0, v3, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    return-object p0

    .line 121
    :pswitch_4
    check-cast p1, Ludg;

    .line 122
    .line 123
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 124
    .line 125
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast p0, Luay;

    .line 128
    .line 129
    check-cast v0, Ludg;

    .line 130
    .line 131
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    return-object p0

    .line 136
    :pswitch_5
    iget-object v0, p0, Luav;->a:Ljava/lang/Object;

    .line 137
    .line 138
    move-object v1, v0

    .line 139
    check-cast v1, Luay;

    .line 140
    .line 141
    iget-object v2, v1, Luay;->a:Lubm;

    .line 142
    .line 143
    check-cast p1, Ludg;

    .line 144
    .line 145
    iget-object p0, p0, Luav;->b:Ljava/lang/Object;

    .line 146
    .line 147
    invoke-virtual {v2, p0}, Lubm;->j(Ljava/util/List;)Lycb;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    invoke-virtual {v1, p0}, Luay;->n(Lycb;)Lycb;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    new-instance v2, Luav;

    .line 156
    .line 157
    const/4 v3, 0x3

    .line 158
    invoke-direct {v2, v0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 159
    .line 160
    .line 161
    iget-object p1, v1, Luay;->b:Ljava/util/concurrent/Executor;

    .line 162
    .line 163
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    return-object p0

    .line 168
    :pswitch_6
    iget-object v1, p0, Luav;->a:Ljava/lang/Object;

    .line 169
    .line 170
    move-object v6, v1

    .line 171
    check-cast v6, Luay;

    .line 172
    .line 173
    iget-object v0, v6, Luay;->a:Lubm;

    .line 174
    .line 175
    move-object v2, p1

    .line 176
    check-cast v2, Ludg;

    .line 177
    .line 178
    invoke-virtual {v0}, Lubm;->d()Lycb;

    .line 179
    .line 180
    .line 181
    move-result-object p1

    .line 182
    invoke-virtual {v6, p1}, Luay;->n(Lycb;)Lycb;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    iget-object v3, p0, Luav;->b:Ljava/lang/Object;

    .line 187
    .line 188
    new-instance v0, Lqbl;

    .line 189
    .line 190
    const/16 v4, 0xf

    .line 191
    .line 192
    const/4 v5, 0x0

    .line 193
    invoke-direct/range {v0 .. v5}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 194
    .line 195
    .line 196
    iget-object p0, v6, Luay;->b:Ljava/util/concurrent/Executor;

    .line 197
    .line 198
    invoke-static {p1, v0, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    return-object p0

    .line 203
    :pswitch_7
    check-cast p1, Ludg;

    .line 204
    .line 205
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 206
    .line 207
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 208
    .line 209
    check-cast p0, Luay;

    .line 210
    .line 211
    check-cast v0, Ludg;

    .line 212
    .line 213
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    return-object p0

    .line 218
    :pswitch_8
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 219
    .line 220
    move-object v1, v0

    .line 221
    check-cast v1, Luay;

    .line 222
    .line 223
    iget-object v2, v1, Luay;->a:Lubm;

    .line 224
    .line 225
    check-cast p1, Ludg;

    .line 226
    .line 227
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 228
    .line 229
    check-cast p0, Ltxx;

    .line 230
    .line 231
    invoke-virtual {v2, p0}, Lubm;->h(Ltxx;)Lycb;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    invoke-virtual {v1, p0}, Luay;->n(Lycb;)Lycb;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    new-instance v2, Luav;

    .line 240
    .line 241
    const/16 v3, 0x12

    .line 242
    .line 243
    invoke-direct {v2, v0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 244
    .line 245
    .line 246
    iget-object p1, v1, Luay;->b:Ljava/util/concurrent/Executor;

    .line 247
    .line 248
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    return-object p0

    .line 253
    :pswitch_9
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 254
    .line 255
    move-object v1, v0

    .line 256
    check-cast v1, Luay;

    .line 257
    .line 258
    iget-object v2, v1, Luay;->a:Lubm;

    .line 259
    .line 260
    check-cast p1, Ludg;

    .line 261
    .line 262
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p0, Ltxx;

    .line 265
    .line 266
    invoke-virtual {v2, p0}, Lubm;->i(Ltxx;)Lycb;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    invoke-virtual {v1, p0}, Luay;->n(Lycb;)Lycb;

    .line 271
    .line 272
    .line 273
    move-result-object p0

    .line 274
    new-instance v2, Luav;

    .line 275
    .line 276
    const/16 v3, 0xf

    .line 277
    .line 278
    invoke-direct {v2, v0, p1, v3}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 279
    .line 280
    .line 281
    iget-object p1, v1, Luay;->b:Ljava/util/concurrent/Executor;

    .line 282
    .line 283
    invoke-static {p0, v2, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    return-object p0

    .line 288
    :pswitch_a
    check-cast p1, Ludg;

    .line 289
    .line 290
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 291
    .line 292
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 293
    .line 294
    check-cast p0, Luay;

    .line 295
    .line 296
    check-cast v0, Ludg;

    .line 297
    .line 298
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    return-object p0

    .line 303
    :pswitch_b
    check-cast p1, Ludg;

    .line 304
    .line 305
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 306
    .line 307
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 308
    .line 309
    check-cast p0, Luay;

    .line 310
    .line 311
    check-cast v0, Ludg;

    .line 312
    .line 313
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 314
    .line 315
    .line 316
    move-result-object p0

    .line 317
    return-object p0

    .line 318
    :pswitch_c
    check-cast p1, Ludg;

    .line 319
    .line 320
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 321
    .line 322
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 323
    .line 324
    check-cast p0, Luay;

    .line 325
    .line 326
    check-cast v0, Ludg;

    .line 327
    .line 328
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    return-object p0

    .line 333
    :pswitch_d
    iget-object v0, p0, Luav;->a:Ljava/lang/Object;

    .line 334
    .line 335
    move-object v2, v0

    .line 336
    check-cast v2, Luay;

    .line 337
    .line 338
    iget-object v3, v2, Luay;->a:Lubm;

    .line 339
    .line 340
    check-cast p1, Ludg;

    .line 341
    .line 342
    iget-object p0, p0, Luav;->b:Ljava/lang/Object;

    .line 343
    .line 344
    invoke-virtual {v3, p0}, Lubm;->m(Ljava/util/List;)Lycb;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    invoke-virtual {v2, p0}, Luay;->n(Lycb;)Lycb;

    .line 349
    .line 350
    .line 351
    move-result-object p0

    .line 352
    new-instance v3, Luav;

    .line 353
    .line 354
    invoke-direct {v3, v0, p1, v1}, Luav;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 355
    .line 356
    .line 357
    iget-object p1, v2, Luay;->b:Ljava/util/concurrent/Executor;

    .line 358
    .line 359
    invoke-static {p0, v3, p1}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    return-object p0

    .line 364
    :pswitch_e
    check-cast p1, Ludg;

    .line 365
    .line 366
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 367
    .line 368
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 369
    .line 370
    check-cast p0, Luay;

    .line 371
    .line 372
    check-cast v0, Ludg;

    .line 373
    .line 374
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 375
    .line 376
    .line 377
    move-result-object p0

    .line 378
    return-object p0

    .line 379
    :pswitch_f
    check-cast p1, Ludg;

    .line 380
    .line 381
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 382
    .line 383
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 384
    .line 385
    check-cast p0, Luay;

    .line 386
    .line 387
    check-cast v0, Ludg;

    .line 388
    .line 389
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 390
    .line 391
    .line 392
    move-result-object p0

    .line 393
    return-object p0

    .line 394
    :pswitch_10
    check-cast p1, Ludg;

    .line 395
    .line 396
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 397
    .line 398
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 399
    .line 400
    check-cast p0, Luay;

    .line 401
    .line 402
    check-cast v0, Ludg;

    .line 403
    .line 404
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 405
    .line 406
    .line 407
    move-result-object p0

    .line 408
    return-object p0

    .line 409
    :pswitch_11
    iget-object v0, p0, Luav;->a:Ljava/lang/Object;

    .line 410
    .line 411
    move-object v1, v0

    .line 412
    check-cast v1, Luay;

    .line 413
    .line 414
    iget-object v3, v1, Luay;->a:Lubm;

    .line 415
    .line 416
    check-cast p1, Ludg;

    .line 417
    .line 418
    invoke-virtual {v3}, Lubm;->c()Lycb;

    .line 419
    .line 420
    .line 421
    move-result-object v3

    .line 422
    invoke-virtual {v1, v3}, Luay;->n(Lycb;)Lycb;

    .line 423
    .line 424
    .line 425
    move-result-object v3

    .line 426
    iget-object p0, p0, Luav;->b:Ljava/lang/Object;

    .line 427
    .line 428
    new-instance v4, Luaw;

    .line 429
    .line 430
    invoke-direct {v4, v0, p1, p0, v2}, Luaw;-><init>(Ljava/lang/Object;Ludg;Ljava/util/Comparator;I)V

    .line 431
    .line 432
    .line 433
    iget-object p0, v1, Luay;->b:Ljava/util/concurrent/Executor;

    .line 434
    .line 435
    invoke-static {v3, v4, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    return-object p0

    .line 440
    :pswitch_12
    move-object v5, p1

    .line 441
    check-cast v5, Luce;

    .line 442
    .line 443
    iget-object v4, v5, Luce;->b:Ltxq;

    .line 444
    .line 445
    new-instance p1, Ljava/util/ArrayList;

    .line 446
    .line 447
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 448
    .line 449
    .line 450
    iget-object v0, v4, Ltxq;->o:Laaxu;

    .line 451
    .line 452
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 453
    .line 454
    .line 455
    move-result-object v0

    .line 456
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 457
    .line 458
    .line 459
    move-result v2

    .line 460
    if-eqz v2, :cond_2

    .line 461
    .line 462
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 463
    .line 464
    .line 465
    move-result-object v2

    .line 466
    check-cast v2, Ltxn;

    .line 467
    .line 468
    iget v3, v4, Ltxq;->j:I

    .line 469
    .line 470
    invoke-static {v3}, La;->at(I)I

    .line 471
    .line 472
    .line 473
    move-result v3

    .line 474
    if-nez v3, :cond_0

    .line 475
    .line 476
    const/4 v3, 0x1

    .line 477
    :cond_0
    iget-object v6, p0, Luav;->b:Ljava/lang/Object;

    .line 478
    .line 479
    move v7, v3

    .line 480
    iget-object v3, p0, Luav;->a:Ljava/lang/Object;

    .line 481
    .line 482
    invoke-static {v2, v7}, Lvki;->an(Ltxn;I)Ltya;

    .line 483
    .line 484
    .line 485
    move-result-object v7

    .line 486
    check-cast v6, Ljava/util/concurrent/atomic/AtomicReference;

    .line 487
    .line 488
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 489
    .line 490
    .line 491
    move-result-object v8

    .line 492
    check-cast v8, Ljava/util/Map;

    .line 493
    .line 494
    iget-object v9, v7, Ltya;->e:Ljava/lang/String;

    .line 495
    .line 496
    invoke-interface {v8, v9}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 497
    .line 498
    .line 499
    move-result v8

    .line 500
    if-eqz v8, :cond_1

    .line 501
    .line 502
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 503
    .line 504
    .line 505
    move-result-object v2

    .line 506
    check-cast v2, Ljava/util/Map;

    .line 507
    .line 508
    iget-object v6, v7, Ltya;->e:Ljava/lang/String;

    .line 509
    .line 510
    invoke-interface {v2, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 511
    .line 512
    .line 513
    move-result-object v2

    .line 514
    check-cast v2, Lycb;

    .line 515
    .line 516
    goto :goto_1

    .line 517
    :cond_1
    move-object v8, v3

    .line 518
    check-cast v8, Lubv;

    .line 519
    .line 520
    iget-object v8, v8, Lubv;->f:Ljava/lang/Object;

    .line 521
    .line 522
    move-object v9, v8

    .line 523
    check-cast v9, Lubv;

    .line 524
    .line 525
    invoke-virtual {v9, v7}, Lubv;->f(Ltya;)Lycb;

    .line 526
    .line 527
    .line 528
    move-result-object v10

    .line 529
    invoke-static {v10}, Luds;->d(Lycb;)Luds;

    .line 530
    .line 531
    .line 532
    move-result-object v10

    .line 533
    new-instance v11, Luaw;

    .line 534
    .line 535
    const/4 v12, 0x7

    .line 536
    invoke-direct {v11, v8, v7, v2, v12}, Luaw;-><init>(Ljava/lang/Object;Laaxe;Laaxe;I)V

    .line 537
    .line 538
    .line 539
    iget-object v2, v9, Lubv;->i:Ljava/lang/Object;

    .line 540
    .line 541
    invoke-virtual {v10, v11, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 542
    .line 543
    .line 544
    move-result-object v2

    .line 545
    new-instance v8, Luag;

    .line 546
    .line 547
    invoke-direct {v8, v7, v2}, Luag;-><init>(Ltya;Lycb;)V

    .line 548
    .line 549
    .line 550
    invoke-static {v6, v8}, Lj$/util/concurrent/atomic/DesugarAtomicReference;->getAndUpdate(Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/function/UnaryOperator;)Ljava/lang/Object;

    .line 551
    .line 552
    .line 553
    :goto_1
    move-object v8, v2

    .line 554
    invoke-static {v8}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 555
    .line 556
    .line 557
    new-instance v2, Llay;

    .line 558
    .line 559
    const/16 v6, 0xe

    .line 560
    .line 561
    const/4 v7, 0x0

    .line 562
    invoke-direct/range {v2 .. v7}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 563
    .line 564
    .line 565
    check-cast v3, Lubv;

    .line 566
    .line 567
    iget-object v3, v3, Lubv;->e:Ljava/lang/Object;

    .line 568
    .line 569
    const-class v6, Lubw;

    .line 570
    .line 571
    invoke-static {v8, v6, v2, v3}, Lwcs;->F(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 572
    .line 573
    .line 574
    move-result-object v2

    .line 575
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 576
    .line 577
    .line 578
    goto :goto_0

    .line 579
    :cond_2
    invoke-static {p1}, Lvki;->J(Ljava/lang/Iterable;)Lucg;

    .line 580
    .line 581
    .line 582
    move-result-object p0

    .line 583
    new-instance p1, Llai;

    .line 584
    .line 585
    invoke-direct {p1, v1}, Llai;-><init>(I)V

    .line 586
    .line 587
    .line 588
    sget-object v0, Lyav;->a:Lyav;

    .line 589
    .line 590
    invoke-virtual {p0, p1, v0}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 591
    .line 592
    .line 593
    move-result-object p0

    .line 594
    goto :goto_2

    .line 595
    :pswitch_13
    check-cast p1, Ludg;

    .line 596
    .line 597
    iget-object v0, p0, Luav;->b:Ljava/lang/Object;

    .line 598
    .line 599
    iget-object p0, p0, Luav;->a:Ljava/lang/Object;

    .line 600
    .line 601
    check-cast p0, Luay;

    .line 602
    .line 603
    check-cast v0, Ludg;

    .line 604
    .line 605
    invoke-virtual {p0, v0, p1}, Luay;->o(Ludg;Ludg;)Lycb;

    .line 606
    .line 607
    .line 608
    move-result-object p0

    .line 609
    :goto_2
    return-object p0

    .line 610
    nop

    .line 611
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
