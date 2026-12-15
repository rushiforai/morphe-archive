.class public final synthetic Lyfv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lykt;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyfv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lzzx;)Lyds;
    .locals 2

    .line 1
    iget p0, p0, Lyfv;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    sget-object p0, Lymm;->a:Lykv;

    .line 7
    .line 8
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Ljava/lang/String;

    .line 11
    .line 12
    const-string v0, "type.googleapis.com/google.crypto.tink.HmacKey"

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-eqz p0, :cond_8

    .line 19
    .line 20
    :try_start_0
    iget-object p0, p1, Lzzx;->a:Ljava/lang/Object;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_3

    .line 21
    .line 22
    goto/16 :goto_0

    .line 23
    .line 24
    :pswitch_0
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Ljava/lang/String;

    .line 27
    .line 28
    const-string v0, "type.googleapis.com/google.crypto.tink.AesCmacKey"

    .line 29
    .line 30
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    if-eqz p0, :cond_1

    .line 35
    .line 36
    :try_start_1
    iget-object p0, p1, Lzzx;->a:Ljava/lang/Object;

    .line 37
    .line 38
    sget-object v0, Laawt;->a:Laawt;

    .line 39
    .line 40
    sget-object v1, Lymw;->a:Lymw;

    .line 41
    .line 42
    check-cast p0, Laawg;

    .line 43
    .line 44
    invoke-static {v1, p0, v0}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Lymw;
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_0

    .line 49
    .line 50
    new-instance v0, Laavh;

    .line 51
    .line 52
    const/4 v1, 0x0

    .line 53
    invoke-direct {v0, v1, v1, v1}, Laavh;-><init>([B[B[B)V

    .line 54
    .line 55
    .line 56
    iget v1, p0, Lymw;->c:I

    .line 57
    .line 58
    invoke-virtual {v0, v1}, Laavh;->d(I)V

    .line 59
    .line 60
    .line 61
    iget-object p0, p0, Lymw;->d:Lymx;

    .line 62
    .line 63
    if-nez p0, :cond_0

    .line 64
    .line 65
    sget-object p0, Lymx;->a:Lymx;

    .line 66
    .line 67
    :cond_0
    iget p0, p0, Lymx;->b:I

    .line 68
    .line 69
    invoke-virtual {v0, p0}, Laavh;->e(I)V

    .line 70
    .line 71
    .line 72
    iget-object p0, p1, Lzzx;->b:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p0, Lydv;

    .line 75
    .line 76
    invoke-static {p0}, Lymk;->b(Lydv;)Lylw;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    iput-object p0, v0, Laavh;->c:Ljava/lang/Object;

    .line 81
    .line 82
    invoke-virtual {v0}, Laavh;->c()Lylx;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    return-object p0

    .line 87
    :catch_0
    move-exception p0

    .line 88
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 89
    .line 90
    const-string v0, "Parsing AesCmacParameters failed: "

    .line 91
    .line 92
    invoke-direct {p1, v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 93
    .line 94
    .line 95
    throw p1

    .line 96
    :cond_1
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 97
    .line 98
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 103
    .line 104
    const-string v0, "Wrong type URL in call to AesCmacProtoSerialization.parseParameters: "

    .line 105
    .line 106
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    throw p1

    .line 114
    :pswitch_1
    invoke-static {p1}, Lyix;->b(Lzzx;)Lyhw;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    return-object p0

    .line 119
    :pswitch_2
    invoke-static {p1}, Lyjq;->b(Lzzx;)Lyie;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    return-object p0

    .line 124
    :pswitch_3
    invoke-static {p1}, Lyho;->d(Lzzx;)Lyhj;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    return-object p0

    .line 129
    :pswitch_4
    invoke-static {p1}, Lyhb;->b(Lzzx;)Lygi;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0

    .line 134
    :pswitch_5
    invoke-static {p1}, Lyha;->b(Lzzx;)Lyge;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    return-object p0

    .line 139
    :pswitch_6
    invoke-static {p1}, Lygr;->b(Lzzx;)Lyfi;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    return-object p0

    .line 144
    :pswitch_7
    invoke-static {p1}, Lygp;->b(Lzzx;)Lyfe;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    return-object p0

    .line 149
    :pswitch_8
    invoke-static {p1}, Lygn;->b(Lzzx;)Lyfa;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    return-object p0

    .line 154
    :pswitch_9
    invoke-static {p1}, Lygk;->b(Lzzx;)Lyev;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    return-object p0

    .line 159
    :pswitch_a
    invoke-static {p1}, Lygj;->b(Lzzx;)Lyer;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    return-object p0

    .line 164
    :pswitch_b
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 165
    .line 166
    check-cast p0, Ljava/lang/String;

    .line 167
    .line 168
    const-string v0, "type.googleapis.com/google.crypto.tink.KmsAeadKey"

    .line 169
    .line 170
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 171
    .line 172
    .line 173
    move-result p0

    .line 174
    if-eqz p0, :cond_2

    .line 175
    .line 176
    :try_start_2
    iget-object p0, p1, Lzzx;->a:Ljava/lang/Object;

    .line 177
    .line 178
    sget-object v0, Laawt;->a:Laawt;

    .line 179
    .line 180
    sget-object v1, Lyop;->a:Lyop;

    .line 181
    .line 182
    check-cast p0, Laawg;

    .line 183
    .line 184
    invoke-static {v1, p0, v0}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    check-cast p0, Lyop;
    :try_end_2
    .catch Laaya; {:try_start_2 .. :try_end_2} :catch_1

    .line 189
    .line 190
    iget-object p0, p0, Lyop;->b:Ljava/lang/String;

    .line 191
    .line 192
    iget-object p1, p1, Lzzx;->b:Ljava/lang/Object;

    .line 193
    .line 194
    check-cast p1, Lydv;

    .line 195
    .line 196
    invoke-static {p1}, Lyfp;->b(Lydv;)Lyfn;

    .line 197
    .line 198
    .line 199
    move-result-object p1

    .line 200
    new-instance v0, Lyfo;

    .line 201
    .line 202
    invoke-direct {v0, p0, p1}, Lyfo;-><init>(Ljava/lang/String;Lyfn;)V

    .line 203
    .line 204
    .line 205
    move-object p0, v0

    .line 206
    return-object p0

    .line 207
    :catch_1
    move-exception p0

    .line 208
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 209
    .line 210
    const-string v0, "Parsing KmsAeadKeyFormat failed: "

    .line 211
    .line 212
    invoke-direct {p1, v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 213
    .line 214
    .line 215
    throw p1

    .line 216
    :cond_2
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 217
    .line 218
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object p0

    .line 222
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 223
    .line 224
    const-string v0, "Wrong type URL in call to LegacyKmsAeadProtoSerialization.parseParameters: "

    .line 225
    .line 226
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    throw p1

    .line 234
    :pswitch_c
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast p0, Ljava/lang/String;

    .line 237
    .line 238
    const-string v0, "type.googleapis.com/google.crypto.tink.KmsEnvelopeAeadKey"

    .line 239
    .line 240
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    if-eqz p0, :cond_3

    .line 245
    .line 246
    :try_start_3
    iget-object p0, p1, Lzzx;->a:Ljava/lang/Object;

    .line 247
    .line 248
    sget-object v0, Laawt;->a:Laawt;

    .line 249
    .line 250
    sget-object v1, Lyor;->a:Lyor;

    .line 251
    .line 252
    check-cast p0, Laawg;

    .line 253
    .line 254
    invoke-static {v1, p0, v0}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 255
    .line 256
    .line 257
    move-result-object p0

    .line 258
    check-cast p0, Lyor;
    :try_end_3
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_2

    .line 259
    .line 260
    iget-object p1, p1, Lzzx;->b:Ljava/lang/Object;

    .line 261
    .line 262
    check-cast p1, Lydv;

    .line 263
    .line 264
    invoke-static {p0, p1}, Lyfy;->b(Lyor;Lydv;)Lyft;

    .line 265
    .line 266
    .line 267
    move-result-object p0

    .line 268
    goto :goto_1

    .line 269
    :catch_2
    move-exception p0

    .line 270
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 271
    .line 272
    const-string v0, "Parsing KmsEnvelopeAeadKeyFormat failed: "

    .line 273
    .line 274
    invoke-direct {p1, v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 275
    .line 276
    .line 277
    throw p1

    .line 278
    :cond_3
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 279
    .line 280
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 285
    .line 286
    const-string v0, "Wrong type URL in call to LegacyKmsEnvelopeAeadProtoSerialization.parseParameters: "

    .line 287
    .line 288
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 289
    .line 290
    .line 291
    move-result-object p0

    .line 292
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    throw p1

    .line 296
    :goto_0
    :try_start_4
    sget-object v0, Laawt;->a:Laawt;

    .line 297
    .line 298
    sget-object v1, Lynz;->a:Lynz;

    .line 299
    .line 300
    check-cast p0, Laawg;

    .line 301
    .line 302
    invoke-static {v1, p0, v0}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 303
    .line 304
    .line 305
    move-result-object p0

    .line 306
    check-cast p0, Lynz;
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_3

    .line 307
    .line 308
    iget v0, p0, Lynz;->e:I

    .line 309
    .line 310
    if-nez v0, :cond_7

    .line 311
    .line 312
    new-instance v0, Lymc;

    .line 313
    .line 314
    invoke-direct {v0}, Lymc;-><init>()V

    .line 315
    .line 316
    .line 317
    iget v1, p0, Lynz;->d:I

    .line 318
    .line 319
    invoke-virtual {v0, v1}, Lymc;->b(I)V

    .line 320
    .line 321
    .line 322
    iget-object v1, p0, Lynz;->c:Lyoa;

    .line 323
    .line 324
    if-nez v1, :cond_4

    .line 325
    .line 326
    sget-object v1, Lyoa;->a:Lyoa;

    .line 327
    .line 328
    :cond_4
    iget v1, v1, Lyoa;->c:I

    .line 329
    .line 330
    invoke-virtual {v0, v1}, Lymc;->c(I)V

    .line 331
    .line 332
    .line 333
    sget-object v1, Lymm;->c:Lylb;

    .line 334
    .line 335
    iget-object p0, p0, Lynz;->c:Lyoa;

    .line 336
    .line 337
    if-nez p0, :cond_5

    .line 338
    .line 339
    sget-object p0, Lyoa;->a:Lyoa;

    .line 340
    .line 341
    :cond_5
    iget p0, p0, Lyoa;->b:I

    .line 342
    .line 343
    invoke-static {p0}, Lynx;->b(I)Lynx;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    if-nez p0, :cond_6

    .line 348
    .line 349
    sget-object p0, Lynx;->g:Lynx;

    .line 350
    .line 351
    :cond_6
    invoke-virtual {v1, p0}, Lylb;->b(Ljava/lang/Enum;)Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    check-cast p0, Lymd;

    .line 356
    .line 357
    iput-object p0, v0, Lymc;->b:Ljava/lang/Object;

    .line 358
    .line 359
    iget-object p0, p1, Lzzx;->b:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast p0, Lydv;

    .line 362
    .line 363
    invoke-static {p0}, Lymm;->b(Lydv;)Lyme;

    .line 364
    .line 365
    .line 366
    move-result-object p0

    .line 367
    iput-object p0, v0, Lymc;->c:Ljava/lang/Object;

    .line 368
    .line 369
    invoke-virtual {v0}, Lymc;->a()Lymf;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    :goto_1
    return-object p0

    .line 374
    :cond_7
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 375
    .line 376
    iget p0, p0, Lynz;->e:I

    .line 377
    .line 378
    new-instance v0, Ljava/lang/StringBuilder;

    .line 379
    .line 380
    const-string v1, "Parsing HmacParameters failed: unknown Version "

    .line 381
    .line 382
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 383
    .line 384
    .line 385
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 386
    .line 387
    .line 388
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 393
    .line 394
    .line 395
    throw p1

    .line 396
    :catch_3
    move-exception p0

    .line 397
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 398
    .line 399
    const-string v0, "Parsing HmacParameters failed: "

    .line 400
    .line 401
    invoke-direct {p1, v0, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 402
    .line 403
    .line 404
    throw p1

    .line 405
    :cond_8
    iget-object p0, p1, Lzzx;->c:Ljava/lang/Object;

    .line 406
    .line 407
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 408
    .line 409
    .line 410
    move-result-object p0

    .line 411
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 412
    .line 413
    const-string v0, "Wrong type URL in call to HmacProtoSerialization.parseParameters: "

    .line 414
    .line 415
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 420
    .line 421
    .line 422
    throw p1

    .line 423
    :pswitch_data_0
    .packed-switch 0x0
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
