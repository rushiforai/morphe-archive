.class public final Ltcr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ltce;


# instance fields
.field public final a:Ladci;

.field public final b:Laalr;

.field private final c:Ltka;

.field private final d:Luci;

.field private final e:Limy;

.field private final f:Lylb;


# direct methods
.method public constructor <init>(Luci;Laalr;Lylb;Ltka;Limy;Ladci;)V
    .locals 1

    .line 1
    const-string v0, "localizationManager"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "lightweightScope"

    .line 7
    .line 8
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Ltcr;->d:Luci;

    .line 15
    .line 16
    iput-object p2, p0, Ltcr;->b:Laalr;

    .line 17
    .line 18
    iput-object p3, p0, Ltcr;->f:Lylb;

    .line 19
    .line 20
    iput-object p4, p0, Ltcr;->c:Ltka;

    .line 21
    .line 22
    iput-object p5, p0, Ltcr;->e:Limy;

    .line 23
    .line 24
    iput-object p6, p0, Ltcr;->a:Ladci;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final a(Ltbx;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Ltcp;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, p0, p1, v1}, Ltcp;-><init>(Ltcr;Ltbx;Lacvx;)V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Ltcr;->a:Ladci;

    .line 8
    .line 9
    const/4 p1, 0x0

    .line 10
    const/4 v1, 0x3

    .line 11
    invoke-static {p0, p1, v0, v1}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ltbx;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lthk;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    invoke-direct {v0, p0, p1, v1, v2}, Lthk;-><init>(Ltcr;Ltbx;Lacvx;I)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Ltcr;->a:Ladci;

    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    const/4 v1, 0x3

    .line 12
    invoke-static {p0, p1, v0, v1}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final c(Ltbx;)Lycb;
    .locals 0

    .line 1
    sget-object p0, Lxed;->a:Lwyx;

    .line 2
    .line 3
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final d(Ltbx;)Lwyx;
    .locals 6

    .line 1
    iget-object v0, p1, Ltbx;->c:Ltaq;

    .line 2
    .line 3
    iget-object v0, v0, Ltaq;->l:Lkyi;

    .line 4
    .line 5
    iget v1, v0, Lkyi;->b:I

    .line 6
    .line 7
    invoke-static {v1}, Lkyh;->b(I)Lkyh;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    sget-object v2, Lkyh;->j:Lkyh;

    .line 14
    .line 15
    :cond_0
    sget-object v3, Lkyh;->h:Lkyh;

    .line 16
    .line 17
    const/4 v4, 0x0

    .line 18
    if-ne v2, v3, :cond_1

    .line 19
    .line 20
    iget-object p0, p0, Ltcr;->e:Limy;

    .line 21
    .line 22
    iget-object p1, p1, Ltbx;->d:Ljava/util/Locale;

    .line 23
    .line 24
    new-instance v0, Ltbs;

    .line 25
    .line 26
    invoke-direct {v0}, Ltbs;-><init>()V

    .line 27
    .line 28
    .line 29
    new-array v1, v4, [Ljava/lang/Object;

    .line 30
    .line 31
    iget-object p0, p0, Limy;->c:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Luci;

    .line 34
    .line 35
    const v2, 0x7f140111

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, p1, v2, v1}, Luci;->m(Ljava/util/Locale;I[Ljava/lang/Object;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    const-string p1, "getString(...)"

    .line 43
    .line 44
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, p0}, Ltbs;->b(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    sget-object p0, Ltbt;->b:Ltbt;

    .line 51
    .line 52
    iput-object p0, v0, Ltbs;->b:Ltbt;

    .line 53
    .line 54
    invoke-virtual {v0}, Ltbs;->a()Ltbu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0

    .line 63
    :cond_1
    iget-object v2, p0, Ltcr;->f:Lylb;

    .line 64
    .line 65
    invoke-static {v1}, Lkyh;->b(I)Lkyh;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    if-nez v1, :cond_2

    .line 70
    .line 71
    sget-object v1, Lkyh;->j:Lkyh;

    .line 72
    .line 73
    :cond_2
    sget-object v3, Lkyh;->i:Lkyh;

    .line 74
    .line 75
    const/4 v5, 0x1

    .line 76
    if-ne v1, v3, :cond_3

    .line 77
    .line 78
    iget v1, v0, Lkyi;->h:I

    .line 79
    .line 80
    if-gt v1, v5, :cond_3

    .line 81
    .line 82
    sget-object p0, Lacuo;->a:Lacuo;

    .line 83
    .line 84
    goto/16 :goto_2

    .line 85
    .line 86
    :cond_3
    iget-boolean v1, v0, Lkyi;->i:Z

    .line 87
    .line 88
    if-eqz v1, :cond_4

    .line 89
    .line 90
    sget-object p0, Lkxr;->x:Lkxr;

    .line 91
    .line 92
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto/16 :goto_2

    .line 101
    .line 102
    :cond_4
    iget-boolean v1, v0, Lkyi;->j:Z

    .line 103
    .line 104
    const/4 v3, 0x2

    .line 105
    if-eqz v1, :cond_8

    .line 106
    .line 107
    iget v1, v0, Lkyi;->h:I

    .line 108
    .line 109
    if-le v1, v5, :cond_8

    .line 110
    .line 111
    const-string p0, "request"

    .line 112
    .line 113
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 114
    .line 115
    .line 116
    iget p0, v0, Lkyi;->h:I

    .line 117
    .line 118
    if-le p0, v5, :cond_5

    .line 119
    .line 120
    iget v1, v0, Lkyi;->m:I

    .line 121
    .line 122
    if-lez v1, :cond_5

    .line 123
    .line 124
    move v1, v5

    .line 125
    goto :goto_0

    .line 126
    :cond_5
    move v1, v4

    .line 127
    :goto_0
    if-le p0, v5, :cond_6

    .line 128
    .line 129
    iget v0, v0, Lkyi;->m:I

    .line 130
    .line 131
    add-int/lit8 p0, p0, -0x1

    .line 132
    .line 133
    if-ge v0, p0, :cond_6

    .line 134
    .line 135
    move p0, v5

    .line 136
    goto :goto_1

    .line 137
    :cond_6
    move p0, v4

    .line 138
    :goto_1
    if-nez v1, :cond_7

    .line 139
    .line 140
    if-nez p0, :cond_7

    .line 141
    .line 142
    sget-object p0, Lacuo;->a:Lacuo;

    .line 143
    .line 144
    goto/16 :goto_2

    .line 145
    .line 146
    :cond_7
    sget-object p0, Lkxr;->h:Lkxr;

    .line 147
    .line 148
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    new-array v0, v3, [Ljava/util/List;

    .line 153
    .line 154
    aput-object p0, v0, v4

    .line 155
    .line 156
    sget-object p0, Lkxr;->g:Lkxr;

    .line 157
    .line 158
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    aput-object p0, v0, v5

    .line 163
    .line 164
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    goto/16 :goto_2

    .line 169
    .line 170
    :cond_8
    iget-boolean v1, v0, Lkyi;->g:Z

    .line 171
    .line 172
    if-eqz v1, :cond_9

    .line 173
    .line 174
    sget-object p0, Lkxr;->f:Lkxr;

    .line 175
    .line 176
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    new-array v0, v3, [Ljava/util/List;

    .line 181
    .line 182
    aput-object p0, v0, v4

    .line 183
    .line 184
    sget-object p0, Lkxr;->d:Lkxr;

    .line 185
    .line 186
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 187
    .line 188
    .line 189
    move-result-object p0

    .line 190
    aput-object p0, v0, v5

    .line 191
    .line 192
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    goto/16 :goto_2

    .line 197
    .line 198
    :cond_9
    iget-object p0, p0, Ltcr;->c:Ltka;

    .line 199
    .line 200
    invoke-virtual {p0, v0}, Ltka;->b(Lkyi;)Z

    .line 201
    .line 202
    .line 203
    move-result p0

    .line 204
    const/4 v1, 0x3

    .line 205
    if-eqz p0, :cond_a

    .line 206
    .line 207
    new-array p0, v3, [Lkxr;

    .line 208
    .line 209
    sget-object v0, Lkxr;->i:Lkxr;

    .line 210
    .line 211
    aput-object v0, p0, v4

    .line 212
    .line 213
    sget-object v0, Lkxr;->f:Lkxr;

    .line 214
    .line 215
    aput-object v0, p0, v5

    .line 216
    .line 217
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    new-array v0, v3, [Ljava/util/List;

    .line 222
    .line 223
    aput-object p0, v0, v4

    .line 224
    .line 225
    new-array p0, v1, [Lkxr;

    .line 226
    .line 227
    sget-object v1, Lkxr;->j:Lkxr;

    .line 228
    .line 229
    aput-object v1, p0, v4

    .line 230
    .line 231
    sget-object v1, Lkxr;->w:Lkxr;

    .line 232
    .line 233
    aput-object v1, p0, v5

    .line 234
    .line 235
    sget-object v1, Lkxr;->d:Lkxr;

    .line 236
    .line 237
    aput-object v1, p0, v3

    .line 238
    .line 239
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 240
    .line 241
    .line 242
    move-result-object p0

    .line 243
    aput-object p0, v0, v5

    .line 244
    .line 245
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    goto/16 :goto_2

    .line 250
    .line 251
    :cond_a
    iget p0, v0, Lkyi;->k:I

    .line 252
    .line 253
    invoke-static {p0}, La;->aI(I)I

    .line 254
    .line 255
    .line 256
    move-result p0

    .line 257
    if-eqz p0, :cond_b

    .line 258
    .line 259
    if-ne p0, v1, :cond_b

    .line 260
    .line 261
    sget-object p0, Lkxr;->z:Lkxr;

    .line 262
    .line 263
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 264
    .line 265
    .line 266
    move-result-object p0

    .line 267
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    goto/16 :goto_2

    .line 272
    .line 273
    :cond_b
    iget p0, v0, Lkyi;->l:I

    .line 274
    .line 275
    invoke-static {p0}, La;->ba(I)I

    .line 276
    .line 277
    .line 278
    move-result p0

    .line 279
    if-eqz p0, :cond_c

    .line 280
    .line 281
    if-ne p0, v3, :cond_c

    .line 282
    .line 283
    sget-object p0, Lkxr;->f:Lkxr;

    .line 284
    .line 285
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    new-array v0, v3, [Ljava/util/List;

    .line 290
    .line 291
    aput-object p0, v0, v4

    .line 292
    .line 293
    new-array p0, v3, [Lkxr;

    .line 294
    .line 295
    sget-object v1, Lkxr;->v:Lkxr;

    .line 296
    .line 297
    aput-object v1, p0, v4

    .line 298
    .line 299
    sget-object v1, Lkxr;->w:Lkxr;

    .line 300
    .line 301
    aput-object v1, p0, v5

    .line 302
    .line 303
    invoke-static {p0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    aput-object p0, v0, v5

    .line 308
    .line 309
    invoke-static {v0}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 310
    .line 311
    .line 312
    move-result-object p0

    .line 313
    goto :goto_2

    .line 314
    :cond_c
    iget p0, v0, Lkyi;->l:I

    .line 315
    .line 316
    invoke-static {p0}, La;->ba(I)I

    .line 317
    .line 318
    .line 319
    move-result p0

    .line 320
    if-eqz p0, :cond_d

    .line 321
    .line 322
    move v5, p0

    .line 323
    :cond_d
    add-int/lit8 v5, v5, -0x2

    .line 324
    .line 325
    packed-switch v5, :pswitch_data_0

    .line 326
    .line 327
    .line 328
    sget-object p0, Lacuo;->a:Lacuo;

    .line 329
    .line 330
    goto :goto_2

    .line 331
    :pswitch_0
    sget-object p0, Lkxr;->F:Lkxr;

    .line 332
    .line 333
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 338
    .line 339
    .line 340
    move-result-object p0

    .line 341
    goto :goto_2

    .line 342
    :pswitch_1
    sget-object p0, Lkxr;->E:Lkxr;

    .line 343
    .line 344
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 349
    .line 350
    .line 351
    move-result-object p0

    .line 352
    goto :goto_2

    .line 353
    :pswitch_2
    sget-object p0, Lkxr;->D:Lkxr;

    .line 354
    .line 355
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 356
    .line 357
    .line 358
    move-result-object p0

    .line 359
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    goto :goto_2

    .line 364
    :pswitch_3
    sget-object p0, Lkxr;->C:Lkxr;

    .line 365
    .line 366
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 367
    .line 368
    .line 369
    move-result-object p0

    .line 370
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    goto :goto_2

    .line 375
    :pswitch_4
    sget-object p0, Lkxr;->B:Lkxr;

    .line 376
    .line 377
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 378
    .line 379
    .line 380
    move-result-object p0

    .line 381
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 382
    .line 383
    .line 384
    move-result-object p0

    .line 385
    goto :goto_2

    .line 386
    :pswitch_5
    sget-object p0, Lkxr;->A:Lkxr;

    .line 387
    .line 388
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 393
    .line 394
    .line 395
    move-result-object p0

    .line 396
    :goto_2
    invoke-virtual {v2, p1, p0}, Lylb;->m(Ltbx;Ljava/util/List;)Lwyx;

    .line 397
    .line 398
    .line 399
    move-result-object p0

    .line 400
    return-object p0

    .line 401
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final e(Ltbx;Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p2, Ltcq;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Ltcq;

    .line 7
    .line 8
    iget v1, v0, Ltcq;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltcq;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltcq;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Ltcq;-><init>(Ltcr;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Ltcq;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltcq;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p1, v0, Ltcq;->d:Ltbx;

    .line 37
    .line 38
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto/16 :goto_3

    .line 42
    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    iget-object p2, p0, Ltcr;->b:Laalr;

    .line 55
    .line 56
    invoke-static {p1}, Laalr;->f(Ltbx;)Lkyd;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    invoke-static {v2}, Lvki;->bf(Lkyd;)Z

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    if-nez v2, :cond_3

    .line 65
    .line 66
    sget-object p2, Lxed;->a:Lwyx;

    .line 67
    .line 68
    invoke-static {p2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 69
    .line 70
    .line 71
    move-result-object p2

    .line 72
    goto :goto_2

    .line 73
    :cond_3
    iget-object v2, p2, Laalr;->c:Ljava/lang/Object;

    .line 74
    .line 75
    iget-boolean v4, p1, Ltbx;->e:Z

    .line 76
    .line 77
    iget-object v4, p1, Ltbx;->d:Ljava/util/Locale;

    .line 78
    .line 79
    invoke-static {v4}, Lsza;->b(Ljava/util/Locale;)Z

    .line 80
    .line 81
    .line 82
    move-result v5

    .line 83
    if-nez v5, :cond_4

    .line 84
    .line 85
    invoke-virtual {v4}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_4
    iget-object v5, p1, Ltbx;->b:Ltbw;

    .line 90
    .line 91
    iget-boolean v5, v5, Ltbw;->e:Z

    .line 92
    .line 93
    if-nez v5, :cond_5

    .line 94
    .line 95
    iget-object v5, p1, Ltbx;->c:Ltaq;

    .line 96
    .line 97
    iget-object v6, v5, Ltaq;->l:Lkyi;

    .line 98
    .line 99
    iget-boolean v7, v6, Lkyi;->c:Z

    .line 100
    .line 101
    if-nez v7, :cond_5

    .line 102
    .line 103
    iget-boolean v7, v6, Lkyi;->d:Z

    .line 104
    .line 105
    if-nez v7, :cond_5

    .line 106
    .line 107
    iget-boolean v7, v6, Lkyi;->i:Z

    .line 108
    .line 109
    if-nez v7, :cond_5

    .line 110
    .line 111
    check-cast v2, Ltct;

    .line 112
    .line 113
    iget-object v2, v2, Ltct;->b:Ltka;

    .line 114
    .line 115
    invoke-virtual {v2, v6}, Ltka;->a(Lkyi;)Z

    .line 116
    .line 117
    .line 118
    move-result v2

    .line 119
    if-nez v2, :cond_5

    .line 120
    .line 121
    iget-boolean v2, v5, Ltaq;->h:Z

    .line 122
    .line 123
    if-eqz v2, :cond_5

    .line 124
    .line 125
    iget-object v2, v5, Ltaq;->i:Ltan;

    .line 126
    .line 127
    iget-boolean v2, v2, Ltan;->a:Z

    .line 128
    .line 129
    if-eqz v2, :cond_5

    .line 130
    .line 131
    iget-object v2, v5, Ltaq;->g:Lkxw;

    .line 132
    .line 133
    iget-object v2, v2, Lkxw;->c:Laaxu;

    .line 134
    .line 135
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 136
    .line 137
    .line 138
    move-result v2

    .line 139
    if-nez v2, :cond_5

    .line 140
    .line 141
    iget-object v2, p2, Laalr;->e:Ljava/lang/Object;

    .line 142
    .line 143
    invoke-virtual {v5}, Ltaq;->b()Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v5

    .line 147
    invoke-interface {v2, v5, v4}, Ltby;->b(Ljava/lang/String;Ljava/util/Locale;)Lycb;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    new-instance v4, Ltci;

    .line 152
    .line 153
    const/4 v5, 0x0

    .line 154
    const/4 v6, 0x0

    .line 155
    invoke-direct {v4, p2, p1, v5, v6}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 156
    .line 157
    .line 158
    iget-object p2, p2, Laalr;->b:Ljava/lang/Object;

    .line 159
    .line 160
    invoke-static {v2, v4, p2}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 161
    .line 162
    .line 163
    move-result-object p2

    .line 164
    goto :goto_2

    .line 165
    :cond_5
    :goto_1
    sget-object p2, Lxed;->a:Lwyx;

    .line 166
    .line 167
    invoke-static {p2}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 168
    .line 169
    .line 170
    move-result-object p2

    .line 171
    :goto_2
    iput-object p1, v0, Ltcq;->d:Ltbx;

    .line 172
    .line 173
    iput v3, v0, Ltcq;->c:I

    .line 174
    .line 175
    invoke-static {p2, v0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object p2

    .line 179
    if-eq p2, v1, :cond_6

    .line 180
    .line 181
    :goto_3
    const-string v0, "await(...)"

    .line 182
    .line 183
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    move-object v1, p2

    .line 187
    check-cast v1, Lwyx;

    .line 188
    .line 189
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 190
    .line 191
    .line 192
    move-result p2

    .line 193
    if-eqz p2, :cond_6

    .line 194
    .line 195
    invoke-virtual {p0, p1}, Ltcr;->d(Ltbx;)Lwyx;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    :cond_6
    return-object v1
.end method
