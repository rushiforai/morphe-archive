.class public final synthetic Lyfw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyke;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyfw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lydf;Lyeb;)Laalr;
    .locals 3

    .line 1
    iget p0, p0, Lyfw;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    check-cast p1, Lyma;

    .line 7
    .line 8
    sget-object p0, Lymm;->a:Lykv;

    .line 9
    .line 10
    sget-object p0, Lyny;->a:Lyny;

    .line 11
    .line 12
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    iget-object p2, p1, Lyma;->a:Lymf;

    .line 17
    .line 18
    invoke-static {p2}, Lymm;->c(Lymf;)Lyoa;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-virtual {p0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v1, Lyny;

    .line 28
    .line 29
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iput-object v0, v1, Lyny;->d:Lyoa;

    .line 33
    .line 34
    iget v0, v1, Lyny;->b:I

    .line 35
    .line 36
    or-int/lit8 v0, v0, 0x1

    .line 37
    .line 38
    iput v0, v1, Lyny;->b:I

    .line 39
    .line 40
    iget-object v0, p1, Lyma;->d:Lwin;

    .line 41
    .line 42
    invoke-virtual {v0}, Lwin;->j()[B

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-static {v0}, Laawg;->s([B)Laawg;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {p0}, Laawz;->O()V

    .line 51
    .line 52
    .line 53
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 54
    .line 55
    check-cast v1, Lyny;

    .line 56
    .line 57
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    iput-object v0, v1, Lyny;->e:Laawg;

    .line 61
    .line 62
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Lyny;

    .line 67
    .line 68
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    iget-object p1, p1, Lyma;->c:Ljava/lang/Integer;

    .line 73
    .line 74
    sget-object v0, Lydu;->b:Lydu;

    .line 75
    .line 76
    iget-object p2, p2, Lymf;->c:Lyme;

    .line 77
    .line 78
    invoke-static {p2}, Lymm;->a(Lyme;)Lydv;

    .line 79
    .line 80
    .line 81
    move-result-object p2

    .line 82
    const-string v1, "type.googleapis.com/google.crypto.tink.HmacKey"

    .line 83
    .line 84
    invoke-static {v1, p0, v0, p2, p1}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    return-object p0

    .line 89
    :pswitch_0
    check-cast p1, Lylt;

    .line 90
    .line 91
    sget-object p0, Lymv;->a:Lymv;

    .line 92
    .line 93
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    iget-object p2, p1, Lylt;->a:Lylx;

    .line 98
    .line 99
    invoke-static {p2}, Lymk;->c(Lylx;)Lymx;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    invoke-virtual {p0}, Laawz;->O()V

    .line 104
    .line 105
    .line 106
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 107
    .line 108
    check-cast v1, Lymv;

    .line 109
    .line 110
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    iput-object v0, v1, Lymv;->e:Lymx;

    .line 114
    .line 115
    iget v0, v1, Lymv;->b:I

    .line 116
    .line 117
    or-int/lit8 v0, v0, 0x1

    .line 118
    .line 119
    iput v0, v1, Lymv;->b:I

    .line 120
    .line 121
    iget-object v0, p1, Lylt;->d:Lwin;

    .line 122
    .line 123
    invoke-virtual {v0}, Lwin;->j()[B

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    invoke-static {v0}, Laawg;->s([B)Laawg;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-virtual {p0}, Laawz;->O()V

    .line 132
    .line 133
    .line 134
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 135
    .line 136
    check-cast v1, Lymv;

    .line 137
    .line 138
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    iput-object v0, v1, Lymv;->d:Laawg;

    .line 142
    .line 143
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    check-cast p0, Lymv;

    .line 148
    .line 149
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    iget-object p1, p1, Lylt;->c:Ljava/lang/Integer;

    .line 154
    .line 155
    sget-object v0, Lydu;->b:Lydu;

    .line 156
    .line 157
    iget-object p2, p2, Lylx;->c:Lylw;

    .line 158
    .line 159
    invoke-static {p2}, Lymk;->a(Lylw;)Lydv;

    .line 160
    .line 161
    .line 162
    move-result-object p2

    .line 163
    const-string v1, "type.googleapis.com/google.crypto.tink.AesCmacKey"

    .line 164
    .line 165
    invoke-static {v1, p0, v0, p2, p1}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    return-object p0

    .line 170
    :pswitch_1
    check-cast p1, Lyki;

    .line 171
    .line 172
    invoke-virtual {p1, p2}, Lyki;->d(Lyeb;)Laalr;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    return-object p0

    .line 177
    :pswitch_2
    check-cast p1, Lyhx;

    .line 178
    .line 179
    invoke-static {p1}, Lyix;->f(Lyhx;)Laalr;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    return-object p0

    .line 184
    :pswitch_3
    check-cast p1, Lyhy;

    .line 185
    .line 186
    invoke-static {p1}, Lyix;->d(Lyhy;)Laalr;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    return-object p0

    .line 191
    :pswitch_4
    check-cast p1, Lyif;

    .line 192
    .line 193
    invoke-static {p1}, Lyjq;->f(Lyif;)Laalr;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    return-object p0

    .line 198
    :pswitch_5
    check-cast p1, Lyih;

    .line 199
    .line 200
    invoke-static {p1}, Lyjq;->d(Lyih;)Laalr;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    return-object p0

    .line 205
    :pswitch_6
    check-cast p1, Lyhg;

    .line 206
    .line 207
    sget-object p0, Lyho;->a:Lykv;

    .line 208
    .line 209
    sget-object p0, Lynk;->a:Lynk;

    .line 210
    .line 211
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    iget-object p2, p1, Lyhg;->d:Lwin;

    .line 216
    .line 217
    invoke-virtual {p2}, Lwin;->j()[B

    .line 218
    .line 219
    .line 220
    move-result-object p2

    .line 221
    invoke-static {p2}, Laawg;->s([B)Laawg;

    .line 222
    .line 223
    .line 224
    move-result-object p2

    .line 225
    invoke-virtual {p0}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast v0, Lynk;

    .line 231
    .line 232
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    iput-object p2, v0, Lynk;->c:Laawg;

    .line 236
    .line 237
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    check-cast p0, Lynk;

    .line 242
    .line 243
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    iget-object p2, p1, Lyhg;->a:Lyhj;

    .line 248
    .line 249
    iget-object p1, p1, Lyhg;->c:Ljava/lang/Integer;

    .line 250
    .line 251
    sget-object v0, Lydu;->b:Lydu;

    .line 252
    .line 253
    iget-object p2, p2, Lyhj;->b:Lyhi;

    .line 254
    .line 255
    invoke-static {p2}, Lyho;->a(Lyhi;)Lydv;

    .line 256
    .line 257
    .line 258
    move-result-object p2

    .line 259
    const-string v1, "type.googleapis.com/google.crypto.tink.AesSivKey"

    .line 260
    .line 261
    invoke-static {v1, p0, v0, p2, p1}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    return-object p0

    .line 266
    :pswitch_7
    check-cast p1, Lygf;

    .line 267
    .line 268
    invoke-static {p1}, Lyhb;->d(Lygf;)Laalr;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    return-object p0

    .line 273
    :pswitch_8
    check-cast p1, Lygb;

    .line 274
    .line 275
    invoke-static {p1}, Lyha;->d(Lygb;)Laalr;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    return-object p0

    .line 280
    :pswitch_9
    check-cast p1, Lyff;

    .line 281
    .line 282
    invoke-static {p1}, Lygr;->d(Lyff;)Laalr;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    return-object p0

    .line 287
    :pswitch_a
    check-cast p1, Lyfb;

    .line 288
    .line 289
    invoke-static {p1}, Lygp;->d(Lyfb;)Laalr;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    return-object p0

    .line 294
    :pswitch_b
    check-cast p1, Lyew;

    .line 295
    .line 296
    invoke-static {p1}, Lygn;->d(Lyew;)Laalr;

    .line 297
    .line 298
    .line 299
    move-result-object p0

    .line 300
    return-object p0

    .line 301
    :pswitch_c
    check-cast p1, Lyes;

    .line 302
    .line 303
    invoke-static {p1}, Lygk;->d(Lyes;)Laalr;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    return-object p0

    .line 308
    :pswitch_d
    check-cast p1, Lyen;

    .line 309
    .line 310
    invoke-static {p1}, Lygj;->d(Lyen;)Laalr;

    .line 311
    .line 312
    .line 313
    move-result-object p0

    .line 314
    return-object p0

    .line 315
    :pswitch_e
    check-cast p1, Lyfm;

    .line 316
    .line 317
    sget-object p0, Lyoo;->a:Lyoo;

    .line 318
    .line 319
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    sget-object p2, Lyop;->a:Lyop;

    .line 324
    .line 325
    invoke-virtual {p2}, Laaxe;->n()Laawz;

    .line 326
    .line 327
    .line 328
    move-result-object p2

    .line 329
    iget-object v0, p1, Lyfm;->a:Lyfo;

    .line 330
    .line 331
    invoke-virtual {p2}, Laawz;->O()V

    .line 332
    .line 333
    .line 334
    iget-object v1, p2, Laawz;->b:Laaxe;

    .line 335
    .line 336
    check-cast v1, Lyop;

    .line 337
    .line 338
    iget-object v2, v0, Lyfo;->a:Ljava/lang/String;

    .line 339
    .line 340
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    iput-object v2, v1, Lyop;->b:Ljava/lang/String;

    .line 344
    .line 345
    invoke-virtual {p2}, Laawz;->J()Laaxe;

    .line 346
    .line 347
    .line 348
    move-result-object p2

    .line 349
    check-cast p2, Lyop;

    .line 350
    .line 351
    invoke-virtual {p0}, Laawz;->O()V

    .line 352
    .line 353
    .line 354
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 355
    .line 356
    check-cast v1, Lyoo;

    .line 357
    .line 358
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    iput-object p2, v1, Lyoo;->d:Lyop;

    .line 362
    .line 363
    iget p2, v1, Lyoo;->b:I

    .line 364
    .line 365
    or-int/lit8 p2, p2, 0x1

    .line 366
    .line 367
    iput p2, v1, Lyoo;->b:I

    .line 368
    .line 369
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    check-cast p0, Lyoo;

    .line 374
    .line 375
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 376
    .line 377
    .line 378
    move-result-object p0

    .line 379
    iget-object p1, p1, Lyfm;->c:Ljava/lang/Integer;

    .line 380
    .line 381
    sget-object p2, Lydu;->e:Lydu;

    .line 382
    .line 383
    iget-object v0, v0, Lyfo;->b:Lyfn;

    .line 384
    .line 385
    invoke-static {v0}, Lyfp;->a(Lyfn;)Lydv;

    .line 386
    .line 387
    .line 388
    move-result-object v0

    .line 389
    const-string v1, "type.googleapis.com/google.crypto.tink.KmsAeadKey"

    .line 390
    .line 391
    invoke-static {v1, p0, p2, v0, p1}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 392
    .line 393
    .line 394
    move-result-object p0

    .line 395
    goto :goto_0

    .line 396
    :pswitch_f
    check-cast p1, Lyfq;

    .line 397
    .line 398
    sget-object p0, Lyoq;->a:Lyoq;

    .line 399
    .line 400
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 401
    .line 402
    .line 403
    move-result-object p0

    .line 404
    iget-object p2, p1, Lyfq;->a:Lyft;

    .line 405
    .line 406
    invoke-static {p2}, Lyfy;->c(Lyft;)Lyor;

    .line 407
    .line 408
    .line 409
    move-result-object v0

    .line 410
    invoke-virtual {p0}, Laawz;->O()V

    .line 411
    .line 412
    .line 413
    iget-object v1, p0, Laawz;->b:Laaxe;

    .line 414
    .line 415
    check-cast v1, Lyoq;

    .line 416
    .line 417
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    iput-object v0, v1, Lyoq;->d:Lyor;

    .line 421
    .line 422
    iget v0, v1, Lyoq;->b:I

    .line 423
    .line 424
    or-int/lit8 v0, v0, 0x1

    .line 425
    .line 426
    iput v0, v1, Lyoq;->b:I

    .line 427
    .line 428
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    check-cast p0, Lyoq;

    .line 433
    .line 434
    invoke-virtual {p0}, Laavp;->h()Laawg;

    .line 435
    .line 436
    .line 437
    move-result-object p0

    .line 438
    iget-object p1, p1, Lyfq;->c:Ljava/lang/Integer;

    .line 439
    .line 440
    sget-object v0, Lydu;->e:Lydu;

    .line 441
    .line 442
    iget-object p2, p2, Lyft;->a:Lyfs;

    .line 443
    .line 444
    invoke-static {p2}, Lyfy;->a(Lyfs;)Lydv;

    .line 445
    .line 446
    .line 447
    move-result-object p2

    .line 448
    const-string v1, "type.googleapis.com/google.crypto.tink.KmsEnvelopeAeadKey"

    .line 449
    .line 450
    invoke-static {v1, p0, v0, p2, p1}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 451
    .line 452
    .line 453
    move-result-object p0

    .line 454
    :goto_0
    return-object p0

    .line 455
    :pswitch_data_0
    .packed-switch 0x0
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
