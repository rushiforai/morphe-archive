.class public final synthetic Lyed;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lykb;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyed;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lyds;Ljava/lang/Integer;)Lydf;
    .locals 4

    .line 1
    iget p0, p0, Lyed;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x18

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x1

    .line 7
    const/16 v3, 0x20

    .line 8
    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    check-cast p1, Lyie;

    .line 13
    .line 14
    invoke-static {p1, p2}, Lsxc;->f(Lyie;Ljava/lang/Integer;)Lyif;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0

    .line 19
    :pswitch_0
    check-cast p1, Lyie;

    .line 20
    .line 21
    invoke-static {p1, p2}, Lsxc;->f(Lyie;Ljava/lang/Integer;)Lyif;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0

    .line 26
    :pswitch_1
    check-cast p1, Lyhw;

    .line 27
    .line 28
    invoke-static {p1, p2}, Lsxc;->g(Lyhw;Ljava/lang/Integer;)Lyhx;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0

    .line 33
    :pswitch_2
    check-cast p1, Lyhw;

    .line 34
    .line 35
    invoke-static {p1, p2}, Lsxc;->g(Lyhw;Ljava/lang/Integer;)Lyhx;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    return-object p0

    .line 40
    :pswitch_3
    check-cast p1, Lyhj;

    .line 41
    .line 42
    invoke-static {p1}, Lyhh;->a(Lyhj;)V

    .line 43
    .line 44
    .line 45
    iget p0, p1, Lyhj;->a:I

    .line 46
    .line 47
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-static {p1, p0, p2}, Lsxc;->k(Lyhj;Lwin;Ljava/lang/Integer;)Lyhg;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    return-object p0

    .line 56
    :pswitch_4
    check-cast p1, Lygi;

    .line 57
    .line 58
    iget-object p0, p1, Lygi;->a:Lygh;

    .line 59
    .line 60
    sget-object p1, Lygg;->a:Lykz;

    .line 61
    .line 62
    invoke-static {v3}, Lwin;->v(I)Lwin;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    invoke-static {p0, p1, p2}, Lygf;->d(Lygh;Lwin;Ljava/lang/Integer;)Lygf;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    return-object p0

    .line 71
    :pswitch_5
    check-cast p1, Lyge;

    .line 72
    .line 73
    invoke-static {v3}, Lwin;->v(I)Lwin;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-static {p1, p0, p2}, Lygb;->d(Lyge;Lwin;Ljava/lang/Integer;)Lygb;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    return-object p0

    .line 82
    :pswitch_6
    check-cast p1, Lyft;

    .line 83
    .line 84
    sget-object p0, Lyfl;->a:Lydg;

    .line 85
    .line 86
    invoke-static {p1, p2}, Lyfq;->d(Lyft;Ljava/lang/Integer;)Lyfq;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    return-object p0

    .line 91
    :pswitch_7
    check-cast p1, Lyfo;

    .line 92
    .line 93
    sget-object p0, Lyfj;->a:Lykz;

    .line 94
    .line 95
    invoke-static {p1, p2}, Lyfm;->d(Lyfo;Ljava/lang/Integer;)Lyfm;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    return-object p0

    .line 100
    :pswitch_8
    check-cast p1, Lyfi;

    .line 101
    .line 102
    iget-object p0, p1, Lyfi;->a:Lyfh;

    .line 103
    .line 104
    sget-object p1, Lyfg;->a:Lykz;

    .line 105
    .line 106
    invoke-static {v3}, Lwin;->v(I)Lwin;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    invoke-static {p0, p1, p2}, Lyff;->d(Lyfh;Lwin;Ljava/lang/Integer;)Lyff;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    return-object p0

    .line 115
    :pswitch_9
    check-cast p1, Lyfe;

    .line 116
    .line 117
    iget p0, p1, Lyfe;->a:I

    .line 118
    .line 119
    sget-object v0, Lyfc;->a:Lykz;

    .line 120
    .line 121
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    invoke-static {p1, p0, p2}, Lswy;->m(Lyfe;Lwin;Ljava/lang/Integer;)Lyfb;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    return-object p0

    .line 130
    :pswitch_a
    check-cast p1, Lyfa;

    .line 131
    .line 132
    iget p0, p1, Lyfa;->a:I

    .line 133
    .line 134
    sget-object v1, Lyey;->a:Lykz;

    .line 135
    .line 136
    if-eq p0, v0, :cond_0

    .line 137
    .line 138
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    invoke-static {p1, p0, p2}, Lswy;->n(Lyfa;Lwin;Ljava/lang/Integer;)Lyew;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    return-object p0

    .line 147
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 148
    .line 149
    const-string p1, "192 bit AES GCM Parameters are not valid"

    .line 150
    .line 151
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    throw p0

    .line 155
    :pswitch_b
    check-cast p1, Lyev;

    .line 156
    .line 157
    iget p0, p1, Lyev;->a:I

    .line 158
    .line 159
    sget-object v1, Lyet;->a:Lykz;

    .line 160
    .line 161
    if-eq p0, v0, :cond_1

    .line 162
    .line 163
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    invoke-static {p1, p0, p2}, Lswy;->o(Lyev;Lwin;Ljava/lang/Integer;)Lyes;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    return-object p0

    .line 172
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 173
    .line 174
    const-string p1, "192 bit AES EAX Parameters are not valid"

    .line 175
    .line 176
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    throw p0

    .line 180
    :pswitch_c
    check-cast p1, Lyer;

    .line 181
    .line 182
    iget p0, p1, Lyer;->a:I

    .line 183
    .line 184
    sget-object v0, Lyeo;->a:Lykz;

    .line 185
    .line 186
    const/16 v0, 0x10

    .line 187
    .line 188
    if-eq p0, v0, :cond_2

    .line 189
    .line 190
    if-eq p0, v3, :cond_2

    .line 191
    .line 192
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 193
    .line 194
    const-string p1, "AES key size must be 16 or 32 bytes"

    .line 195
    .line 196
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    throw p0

    .line 200
    :cond_2
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 201
    .line 202
    .line 203
    move-result-object p0

    .line 204
    iget v0, p1, Lyer;->b:I

    .line 205
    .line 206
    invoke-static {v0}, Lwin;->v(I)Lwin;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    invoke-static {p1, p0, v0, p2}, Lswy;->p(Lyer;Lwin;Lwin;Ljava/lang/Integer;)Lyen;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    return-object p0

    .line 215
    :pswitch_d
    check-cast p1, Lyfe;

    .line 216
    .line 217
    sget-object p0, Lyej;->a:Lydb;

    .line 218
    .line 219
    invoke-static {v2}, Lsxc;->i(I)Z

    .line 220
    .line 221
    .line 222
    move-result p0

    .line 223
    if-eqz p0, :cond_3

    .line 224
    .line 225
    iget p0, p1, Lyfe;->a:I

    .line 226
    .line 227
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    invoke-static {p1, p0, p2}, Lswy;->m(Lyfe;Lwin;Ljava/lang/Integer;)Lyfb;

    .line 232
    .line 233
    .line 234
    move-result-object p0

    .line 235
    return-object p0

    .line 236
    :cond_3
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 237
    .line 238
    const-string p1, "Cannot use AES-GCM-SIV in FIPS-mode"

    .line 239
    .line 240
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    throw p0

    .line 244
    :pswitch_e
    check-cast p1, Lyfa;

    .line 245
    .line 246
    sget-object p0, Lyej;->a:Lydb;

    .line 247
    .line 248
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 249
    .line 250
    .line 251
    move-result p0

    .line 252
    if-eqz p0, :cond_4

    .line 253
    .line 254
    iget p0, p1, Lyfa;->a:I

    .line 255
    .line 256
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    invoke-static {p1, p0, p2}, Lswy;->n(Lyfa;Lwin;Ljava/lang/Integer;)Lyew;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    return-object p0

    .line 265
    :cond_4
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 266
    .line 267
    const-string p1, "Cannot use AES-GCM in FIPS-mode"

    .line 268
    .line 269
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    throw p0

    .line 273
    :pswitch_f
    check-cast p1, Lyge;

    .line 274
    .line 275
    sget-object p0, Lyej;->a:Lydb;

    .line 276
    .line 277
    invoke-static {v2}, Lsxc;->i(I)Z

    .line 278
    .line 279
    .line 280
    move-result p0

    .line 281
    if-eqz p0, :cond_5

    .line 282
    .line 283
    invoke-static {v3}, Lwin;->v(I)Lwin;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    invoke-static {p1, p0, p2}, Lygb;->d(Lyge;Lwin;Ljava/lang/Integer;)Lygb;

    .line 288
    .line 289
    .line 290
    move-result-object p0

    .line 291
    return-object p0

    .line 292
    :cond_5
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 293
    .line 294
    const-string p1, "Cannot use XAesGcm in FIPS-mode"

    .line 295
    .line 296
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 297
    .line 298
    .line 299
    throw p0

    .line 300
    :pswitch_10
    check-cast p1, Lygi;

    .line 301
    .line 302
    sget-object p0, Lyej;->a:Lydb;

    .line 303
    .line 304
    invoke-static {v2}, Lsxc;->i(I)Z

    .line 305
    .line 306
    .line 307
    move-result p0

    .line 308
    if-eqz p0, :cond_6

    .line 309
    .line 310
    iget-object p0, p1, Lygi;->a:Lygh;

    .line 311
    .line 312
    invoke-static {v3}, Lwin;->v(I)Lwin;

    .line 313
    .line 314
    .line 315
    move-result-object p1

    .line 316
    invoke-static {p0, p1, p2}, Lygf;->d(Lygh;Lwin;Ljava/lang/Integer;)Lygf;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    goto :goto_0

    .line 321
    :cond_6
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 322
    .line 323
    const-string p1, "Cannot use XChaCha20Poly1305 in FIPS-mode"

    .line 324
    .line 325
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 326
    .line 327
    .line 328
    throw p0

    .line 329
    :pswitch_11
    check-cast p1, Lyfi;

    .line 330
    .line 331
    sget-object p0, Lyej;->a:Lydb;

    .line 332
    .line 333
    invoke-static {v2}, Lsxc;->i(I)Z

    .line 334
    .line 335
    .line 336
    move-result p0

    .line 337
    if-eqz p0, :cond_7

    .line 338
    .line 339
    iget-object p0, p1, Lyfi;->a:Lyfh;

    .line 340
    .line 341
    invoke-static {v3}, Lwin;->v(I)Lwin;

    .line 342
    .line 343
    .line 344
    move-result-object p1

    .line 345
    invoke-static {p0, p1, p2}, Lyff;->d(Lyfh;Lwin;Ljava/lang/Integer;)Lyff;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    goto :goto_0

    .line 350
    :cond_7
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 351
    .line 352
    const-string p1, "Cannot use ChaCha20Poly1305 in FIPS-mode"

    .line 353
    .line 354
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    throw p0

    .line 358
    :pswitch_12
    check-cast p1, Lyev;

    .line 359
    .line 360
    sget-object p0, Lyej;->a:Lydb;

    .line 361
    .line 362
    invoke-static {v2}, Lsxc;->i(I)Z

    .line 363
    .line 364
    .line 365
    move-result p0

    .line 366
    if-eqz p0, :cond_8

    .line 367
    .line 368
    iget p0, p1, Lyev;->a:I

    .line 369
    .line 370
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    invoke-static {p1, p0, p2}, Lswy;->o(Lyev;Lwin;Ljava/lang/Integer;)Lyes;

    .line 375
    .line 376
    .line 377
    move-result-object p0

    .line 378
    goto :goto_0

    .line 379
    :cond_8
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 380
    .line 381
    const-string p1, "Cannot use AES-EAX in FIPS-mode"

    .line 382
    .line 383
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    throw p0

    .line 387
    :pswitch_13
    check-cast p1, Lyer;

    .line 388
    .line 389
    sget-object p0, Lyej;->a:Lydb;

    .line 390
    .line 391
    invoke-static {v1}, Lsxc;->i(I)Z

    .line 392
    .line 393
    .line 394
    move-result p0

    .line 395
    if-eqz p0, :cond_9

    .line 396
    .line 397
    iget p0, p1, Lyer;->a:I

    .line 398
    .line 399
    iget v0, p1, Lyer;->b:I

    .line 400
    .line 401
    invoke-static {p0}, Lwin;->v(I)Lwin;

    .line 402
    .line 403
    .line 404
    move-result-object p0

    .line 405
    invoke-static {v0}, Lwin;->v(I)Lwin;

    .line 406
    .line 407
    .line 408
    move-result-object v0

    .line 409
    invoke-static {p1, p0, v0, p2}, Lswy;->p(Lyer;Lwin;Lwin;Ljava/lang/Integer;)Lyen;

    .line 410
    .line 411
    .line 412
    move-result-object p0

    .line 413
    goto :goto_0

    .line 414
    :cond_9
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 415
    .line 416
    const-string p1, "Cannot use AES-CTR-HMAC in FIPS-mode"

    .line 417
    .line 418
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 419
    .line 420
    .line 421
    throw p0

    .line 422
    :goto_0
    return-object p0

    .line 423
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
