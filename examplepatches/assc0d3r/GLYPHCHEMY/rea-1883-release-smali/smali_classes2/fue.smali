.class public final synthetic Lfue;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfue;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfue;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lfue;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v0, Lzzx;

    .line 10
    .line 11
    check-cast p0, Landroid/content/Context;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lzzx;-><init>(Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    goto/16 :goto_1

    .line 17
    .line 18
    :pswitch_0
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/ondevicegenai/GenAiDelegate;

    .line 21
    .line 22
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/ondevicegenai/GenAiDelegate;->nativeCreateGenAiDelegate()J

    .line 23
    .line 24
    .line 25
    move-result-wide v0

    .line 26
    const-wide/16 v2, 0x0

    .line 27
    .line 28
    cmp-long p0, v0, v2

    .line 29
    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0

    .line 37
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 38
    .line 39
    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :pswitch_1
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 44
    .line 45
    invoke-interface {p0}, Lsmi;->e()Lqhw;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    return-object p0

    .line 50
    :pswitch_2
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 51
    .line 52
    new-instance v0, Limn;

    .line 53
    .line 54
    check-cast p0, Landroid/content/Context;

    .line 55
    .line 56
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-direct {v0, p0}, Limn;-><init>(Landroid/content/Context;)V

    .line 61
    .line 62
    .line 63
    goto/16 :goto_1

    .line 64
    .line 65
    :pswitch_3
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    check-cast p0, Ljava/lang/String;

    .line 72
    .line 73
    return-object p0

    .line 74
    :pswitch_4
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;->a:Lxhg;

    .line 75
    .line 76
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 77
    .line 78
    return-object p0

    .line 79
    :pswitch_5
    sget-object v0, Lhoj;->a:Ljava/util/regex/Pattern;

    .line 80
    .line 81
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 82
    .line 83
    const v0, 0x7f0e018c

    .line 84
    .line 85
    .line 86
    invoke-interface {p0, v0}, Lqxf;->c(I)Landroid/view/View;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    return-object p0

    .line 91
    :pswitch_6
    sget-object v0, Lhnl;->f:Lomh;

    .line 92
    .line 93
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    check-cast v0, Ljava/lang/Double;

    .line 98
    .line 99
    invoke-virtual {v0}, Ljava/lang/Double;->floatValue()F

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 104
    .line 105
    check-cast p0, Landroid/content/Context;

    .line 106
    .line 107
    invoke-static {p0, v0, v1}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 108
    .line 109
    .line 110
    move-result p0

    .line 111
    float-to-int p0, p0

    .line 112
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    return-object p0

    .line 117
    :pswitch_7
    sget-object v0, Lhnl;->b:Lomh;

    .line 118
    .line 119
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    check-cast v0, Ljava/lang/Long;

    .line 124
    .line 125
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 126
    .line 127
    .line 128
    move-result-wide v2

    .line 129
    long-to-float v0, v2

    .line 130
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast p0, Landroid/content/Context;

    .line 133
    .line 134
    invoke-static {p0, v0, v1}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    float-to-int p0, p0

    .line 139
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    return-object p0

    .line 144
    :pswitch_8
    sget-object v0, Lhnl;->c:Lomh;

    .line 145
    .line 146
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    check-cast v0, Ljava/lang/Long;

    .line 151
    .line 152
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 153
    .line 154
    .line 155
    move-result-wide v2

    .line 156
    long-to-float v0, v2

    .line 157
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 158
    .line 159
    check-cast p0, Landroid/content/Context;

    .line 160
    .line 161
    invoke-static {p0, v0, v1}, Lpjh;->aH(Landroid/content/Context;FI)F

    .line 162
    .line 163
    .line 164
    move-result p0

    .line 165
    float-to-int p0, p0

    .line 166
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    return-object p0

    .line 171
    :pswitch_9
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 172
    .line 173
    .line 174
    move-result-object v0

    .line 175
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 176
    .line 177
    .line 178
    move-result-wide v0

    .line 179
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 180
    .line 181
    check-cast p0, Lhob;

    .line 182
    .line 183
    iget-wide v2, p0, Lhob;->d:J

    .line 184
    .line 185
    sub-long/2addr v0, v2

    .line 186
    sget-object p0, Lhnl;->a:Lomh;

    .line 187
    .line 188
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    check-cast p0, Ljava/lang/Long;

    .line 193
    .line 194
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 195
    .line 196
    .line 197
    move-result-wide v2

    .line 198
    cmp-long p0, v0, v2

    .line 199
    .line 200
    ushr-int/lit8 p0, p0, 0x1f

    .line 201
    .line 202
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    return-object p0

    .line 207
    :pswitch_a
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 208
    .line 209
    check-cast p0, Lhbl;

    .line 210
    .line 211
    iget-object p0, p0, Lhbl;->a:Lwyx;

    .line 212
    .line 213
    if-eqz p0, :cond_2

    .line 214
    .line 215
    new-instance v0, Lgsh;

    .line 216
    .line 217
    const/16 v1, 0xb

    .line 218
    .line 219
    invoke-direct {v0, v1}, Lgsh;-><init>(I)V

    .line 220
    .line 221
    .line 222
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 223
    .line 224
    .line 225
    move-result-object v1

    .line 226
    invoke-interface {p0}, Ljava/util/Collection;->size()I

    .line 227
    .line 228
    .line 229
    move-result p0

    .line 230
    invoke-static {p0}, Lwze;->g(I)Lwza;

    .line 231
    .line 232
    .line 233
    move-result-object p0

    .line 234
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 235
    .line 236
    .line 237
    move-result v2

    .line 238
    if-eqz v2, :cond_1

    .line 239
    .line 240
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 241
    .line 242
    .line 243
    move-result-object v2

    .line 244
    invoke-interface {v0, v2}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 245
    .line 246
    .line 247
    move-result-object v3

    .line 248
    invoke-virtual {p0, v3, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    goto :goto_0

    .line 252
    :cond_1
    const/4 v0, 0x1

    .line 253
    :try_start_0
    invoke-virtual {p0, v0}, Lwza;->f(Z)Lwze;

    .line 254
    .line 255
    .line 256
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 257
    return-object p0

    .line 258
    :catch_0
    move-exception p0

    .line 259
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 260
    .line 261
    invoke-virtual {p0}, Ljava/lang/IllegalArgumentException;->getMessage()Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    const-string v1, ". To index multiple values under a key, use Multimaps.index."

    .line 270
    .line 271
    invoke-virtual {p0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    throw v0

    .line 279
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 280
    .line 281
    const-string v0, "Property \"all\" has not been set"

    .line 282
    .line 283
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    throw p0

    .line 287
    :pswitch_b
    sget-object v0, Lhat;->a:Lxhg;

    .line 288
    .line 289
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 290
    .line 291
    check-cast p0, Landroid/content/Context;

    .line 292
    .line 293
    const/4 v0, 0x0

    .line 294
    invoke-static {p0, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    return-object p0

    .line 299
    :pswitch_c
    sget-object v0, Lhat;->a:Lxhg;

    .line 300
    .line 301
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 302
    .line 303
    check-cast p0, Landroid/content/Context;

    .line 304
    .line 305
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    return-object p0

    .line 310
    :pswitch_d
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 311
    .line 312
    sget-object v0, Lhai;->a:Lnik;

    .line 313
    .line 314
    new-instance v2, Lfue;

    .line 315
    .line 316
    check-cast p0, Lhai;

    .line 317
    .line 318
    iget-object p0, p0, Lhai;->b:Landroid/content/Context;

    .line 319
    .line 320
    invoke-direct {v2, p0, v1}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 321
    .line 322
    .line 323
    invoke-virtual {v0, v2}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object p0

    .line 327
    check-cast p0, Lnvt;

    .line 328
    .line 329
    goto :goto_2

    .line 330
    :pswitch_e
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 331
    .line 332
    invoke-static {}, Lqht;->b()Lqhw;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    check-cast p0, Landroid/content/Context;

    .line 337
    .line 338
    invoke-static {p0, v0}, Lizp;->a(Landroid/content/Context;Lqhw;)Lizp;

    .line 339
    .line 340
    .line 341
    move-result-object v1

    .line 342
    new-instance v2, Ljao;

    .line 343
    .line 344
    invoke-direct {v2, p0, v0, v1}, Ljao;-><init>(Landroid/content/Context;Lqhw;Lntb;)V

    .line 345
    .line 346
    .line 347
    new-instance v3, Ljag;

    .line 348
    .line 349
    sget-object v4, Ljah;->f:Ljah;

    .line 350
    .line 351
    invoke-direct {v3, v4}, Ljag;-><init>(Ljah;)V

    .line 352
    .line 353
    .line 354
    invoke-static {p0, v0, v3, v2, v1}, Ljai;->c(Landroid/content/Context;Lqhw;Ljag;Ljao;Lntb;)Lnvt;

    .line 355
    .line 356
    .line 357
    move-result-object p0

    .line 358
    goto :goto_2

    .line 359
    :pswitch_f
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 360
    .line 361
    new-instance v0, Lzzx;

    .line 362
    .line 363
    check-cast p0, Landroid/content/Context;

    .line 364
    .line 365
    invoke-direct {v0, p0}, Lzzx;-><init>(Landroid/content/Context;)V

    .line 366
    .line 367
    .line 368
    :goto_1
    move-object p0, v0

    .line 369
    goto :goto_2

    .line 370
    :pswitch_10
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 371
    .line 372
    check-cast p0, Landroid/content/Context;

    .line 373
    .line 374
    invoke-static {p0}, Lgmf;->a(Landroid/content/Context;)Lgmf;

    .line 375
    .line 376
    .line 377
    move-result-object p0

    .line 378
    goto :goto_2

    .line 379
    :pswitch_11
    sget-object v0, Lgmf;->a:Lomh;

    .line 380
    .line 381
    sget-object v1, Lgmf;->b:Lomh;

    .line 382
    .line 383
    sget-object v2, Ljjw;->a:Lxhg;

    .line 384
    .line 385
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 386
    .line 387
    check-cast p0, Landroid/content/Context;

    .line 388
    .line 389
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 390
    .line 391
    .line 392
    move-result-object p0

    .line 393
    new-instance v2, Ljjw;

    .line 394
    .line 395
    invoke-direct {v2, p0, v0, v1}, Ljjw;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager;Lomh;Lomh;)V

    .line 396
    .line 397
    .line 398
    iget-object p0, v2, Ljjw;->d:Lomh;

    .line 399
    .line 400
    invoke-interface {p0, v2}, Lomh;->i(Lomf;)V

    .line 401
    .line 402
    .line 403
    move-object p0, v2

    .line 404
    goto :goto_2

    .line 405
    :pswitch_12
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 406
    .line 407
    sget v0, Lfdv;->a:I

    .line 408
    .line 409
    sget-object v0, Loam;->f:Loam;

    .line 410
    .line 411
    check-cast p0, Landroid/content/Context;

    .line 412
    .line 413
    invoke-static {p0, v0}, Lpvr;->k(Landroid/content/Context;Loam;)Lpvm;

    .line 414
    .line 415
    .line 416
    move-result-object v0

    .line 417
    invoke-static {p0, v0}, Lpvr;->o(Landroid/content/Context;Lpvm;)Ljava/lang/String;

    .line 418
    .line 419
    .line 420
    move-result-object p0

    .line 421
    goto :goto_2

    .line 422
    :pswitch_13
    sget-object v0, Lfuf;->a:Lomh;

    .line 423
    .line 424
    iget-object p0, p0, Lfue;->a:Ljava/lang/Object;

    .line 425
    .line 426
    check-cast p0, Landroid/content/Context;

    .line 427
    .line 428
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 429
    .line 430
    .line 431
    move-result-object p0

    .line 432
    const v0, 0x7f030097

    .line 433
    .line 434
    .line 435
    invoke-virtual {p0, v0}, Landroid/content/res/Resources;->getStringArray(I)[Ljava/lang/String;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    invoke-static {p0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 440
    .line 441
    .line 442
    move-result-object p0

    .line 443
    invoke-static {p0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 444
    .line 445
    .line 446
    move-result-object p0

    .line 447
    :goto_2
    return-object p0

    .line 448
    nop

    .line 449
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
