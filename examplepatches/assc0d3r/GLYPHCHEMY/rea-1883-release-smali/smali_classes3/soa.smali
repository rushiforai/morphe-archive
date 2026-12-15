.class public final Lsoa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lsnw;


# static fields
.field static final a:Lona;

.field public static final synthetic b:I

.field private static final c:Lxhg;


# instance fields
.field private final d:Ltdy;

.field private final e:Lwcx;

.field private final f:Lvon;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/commandemergencyfix/CommandEmergencyFixSource"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsoa;->c:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lsnk;->n:Lona;

    .line 10
    .line 11
    sput-object v0, Lsoa;->a:Lona;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Ltdy;Lvon;Lwcx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lsoa;->d:Ltdy;

    .line 5
    .line 6
    iput-object p2, p0, Lsoa;->f:Lvon;

    .line 7
    .line 8
    iput-object p3, p0, Lsoa;->e:Lwcx;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final synthetic a(Lesx;)Lwze;
    .locals 0

    .line 1
    sget-object p0, Lxei;->b:Lwze;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lesx;ILjava/lang/String;Lwyx;)Lablw;
    .locals 5

    .line 1
    iget-object p1, p0, Lsoa;->f:Lvon;

    .line 2
    .line 3
    invoke-virtual {p1}, Lvon;->g()Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    new-instance p4, Ljava/util/HashSet;

    .line 8
    .line 9
    invoke-direct {p4}, Ljava/util/HashSet;-><init>()V

    .line 10
    .line 11
    .line 12
    sget-object v0, Lsoa;->a:Lona;

    .line 13
    .line 14
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Llab;

    .line 19
    .line 20
    iget-object v0, v0, Llab;->b:Laaxu;

    .line 21
    .line 22
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_1

    .line 31
    .line 32
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    check-cast v1, Llaa;

    .line 37
    .line 38
    iget v2, v1, Llaa;->b:I

    .line 39
    .line 40
    if-gt v2, p2, :cond_0

    .line 41
    .line 42
    iget v2, v1, Llaa;->c:I

    .line 43
    .line 44
    if-gt p2, v2, :cond_0

    .line 45
    .line 46
    iget-object v2, v1, Llaa;->d:Ljava/lang/String;

    .line 47
    .line 48
    invoke-virtual {p3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v2

    .line 52
    if-eqz v2, :cond_0

    .line 53
    .line 54
    iget-object v1, v1, Llaa;->e:Laaxu;

    .line 55
    .line 56
    invoke-virtual {p4, v1}, Ljava/util/HashSet;->addAll(Ljava/util/Collection;)Z

    .line 57
    .line 58
    .line 59
    :cond_0
    goto :goto_0

    .line 60
    :cond_1
    sget-object p2, Lsoc;->a:Lxaf;

    .line 61
    .line 62
    new-instance p2, Lxad;

    .line 63
    .line 64
    invoke-direct {p2}, Lxad;-><init>()V

    .line 65
    .line 66
    .line 67
    sget-object v0, Lsnk;->w:Lomh;

    .line 68
    .line 69
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    check-cast v0, Ljava/lang/Boolean;

    .line 74
    .line 75
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_2

    .line 80
    .line 81
    sget-object v0, Lsoc;->a:Lxaf;

    .line 82
    .line 83
    invoke-virtual {v0, p3}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    move-result v0

    .line 87
    if-eqz v0, :cond_2

    .line 88
    .line 89
    sget-object v0, Lsob;->a:Lxaf;

    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_2
    sget-object v0, Lsnk;->x:Lomh;

    .line 93
    .line 94
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Ljava/lang/Boolean;

    .line 99
    .line 100
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-eqz v0, :cond_3

    .line 105
    .line 106
    const-string v0, "de-DE"

    .line 107
    .line 108
    invoke-virtual {p3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    if-eqz v0, :cond_3

    .line 113
    .line 114
    sget-object v0, Lsob;->c:Lxaf;

    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_3
    sget-object v0, Lsnk;->y:Lomh;

    .line 118
    .line 119
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    check-cast v0, Ljava/lang/Boolean;

    .line 124
    .line 125
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    if-eqz v0, :cond_4

    .line 130
    .line 131
    sget-object v0, Lsoc;->b:Lxaf;

    .line 132
    .line 133
    invoke-virtual {v0, p3}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-eqz v0, :cond_4

    .line 138
    .line 139
    sget-object v0, Lsob;->e:Lxaf;

    .line 140
    .line 141
    goto :goto_1

    .line 142
    :cond_4
    sget-object v0, Lsnk;->z:Lomh;

    .line 143
    .line 144
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    check-cast v0, Ljava/lang/Boolean;

    .line 149
    .line 150
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 151
    .line 152
    .line 153
    move-result v0

    .line 154
    if-eqz v0, :cond_5

    .line 155
    .line 156
    sget-object v0, Lsoc;->c:Lxaf;

    .line 157
    .line 158
    invoke-virtual {v0, p3}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    if-eqz v0, :cond_5

    .line 163
    .line 164
    sget-object v0, Lsob;->g:Lxaf;

    .line 165
    .line 166
    goto :goto_1

    .line 167
    :cond_5
    sget-object v0, Lsnk;->A:Lomh;

    .line 168
    .line 169
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    check-cast v0, Ljava/lang/Boolean;

    .line 174
    .line 175
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 176
    .line 177
    .line 178
    move-result v0

    .line 179
    if-eqz v0, :cond_6

    .line 180
    .line 181
    const-string v0, "it-IT"

    .line 182
    .line 183
    invoke-virtual {p3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 184
    .line 185
    .line 186
    move-result v0

    .line 187
    if-eqz v0, :cond_6

    .line 188
    .line 189
    sget-object v0, Lsob;->i:Lxaf;

    .line 190
    .line 191
    goto :goto_1

    .line 192
    :cond_6
    sget-object v0, Lxej;->a:Lxej;

    .line 193
    .line 194
    :goto_1
    invoke-virtual {p2, v0}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 195
    .line 196
    .line 197
    if-eqz p1, :cond_c

    .line 198
    .line 199
    const-string v0, "en"

    .line 200
    .line 201
    invoke-virtual {p3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 202
    .line 203
    .line 204
    move-result v0

    .line 205
    if-eqz v0, :cond_7

    .line 206
    .line 207
    sget-object v0, Lsob;->b:Lxaf;

    .line 208
    .line 209
    goto :goto_2

    .line 210
    :cond_7
    const-string v0, "de"

    .line 211
    .line 212
    invoke-virtual {p3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 213
    .line 214
    .line 215
    move-result v0

    .line 216
    if-eqz v0, :cond_8

    .line 217
    .line 218
    sget-object v0, Lsob;->d:Lxaf;

    .line 219
    .line 220
    goto :goto_2

    .line 221
    :cond_8
    const-string v0, "es"

    .line 222
    .line 223
    invoke-virtual {p3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 224
    .line 225
    .line 226
    move-result v0

    .line 227
    if-eqz v0, :cond_9

    .line 228
    .line 229
    sget-object v0, Lsob;->f:Lxaf;

    .line 230
    .line 231
    goto :goto_2

    .line 232
    :cond_9
    const-string v0, "fr"

    .line 233
    .line 234
    invoke-virtual {p3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 235
    .line 236
    .line 237
    move-result v0

    .line 238
    if-eqz v0, :cond_a

    .line 239
    .line 240
    sget-object v0, Lsob;->h:Lxaf;

    .line 241
    .line 242
    goto :goto_2

    .line 243
    :cond_a
    const-string v0, "it"

    .line 244
    .line 245
    invoke-virtual {p3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 246
    .line 247
    .line 248
    move-result v0

    .line 249
    if-eqz v0, :cond_b

    .line 250
    .line 251
    sget-object v0, Lsob;->j:Lxaf;

    .line 252
    .line 253
    goto :goto_2

    .line 254
    :cond_b
    sget-object v0, Lxej;->a:Lxej;

    .line 255
    .line 256
    :goto_2
    invoke-virtual {p2, v0}, Lxad;->j(Ljava/lang/Iterable;)V

    .line 257
    .line 258
    .line 259
    :cond_c
    invoke-virtual {p2}, Lxad;->g()Lxaf;

    .line 260
    .line 261
    .line 262
    move-result-object p2

    .line 263
    invoke-virtual {p4, p2}, Ljava/util/HashSet;->addAll(Ljava/util/Collection;)Z

    .line 264
    .line 265
    .line 266
    sget-object p2, Lsnk;->g:Lomh;

    .line 267
    .line 268
    invoke-interface {p2}, Lomh;->g()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object p2

    .line 272
    check-cast p2, Ljava/lang/Boolean;

    .line 273
    .line 274
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 275
    .line 276
    .line 277
    move-result p2

    .line 278
    if-eqz p2, :cond_d

    .line 279
    .line 280
    sget-object p2, Lsoa;->c:Lxhg;

    .line 281
    .line 282
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 283
    .line 284
    .line 285
    move-result-object p2

    .line 286
    check-cast p2, Lxhd;

    .line 287
    .line 288
    const/16 v0, 0x4d

    .line 289
    .line 290
    const-string v1, "CommandEmergencyFixSource.java"

    .line 291
    .line 292
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/biasing/commandemergencyfix/CommandEmergencyFixSource"

    .line 293
    .line 294
    const-string v3, "getContextInput"

    .line 295
    .line 296
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object p2

    .line 300
    check-cast p2, Lxhd;

    .line 301
    .line 302
    const-string v0, "CommandEmergencyFixSource phrases: %s [SD]"

    .line 303
    .line 304
    invoke-interface {p2, v0, p4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 305
    .line 306
    .line 307
    :cond_d
    invoke-virtual {p4}, Ljava/util/HashSet;->isEmpty()Z

    .line 308
    .line 309
    .line 310
    move-result p2

    .line 311
    if-eqz p2, :cond_e

    .line 312
    .line 313
    sget-object p0, Lablw;->a:Lablw;

    .line 314
    .line 315
    return-object p0

    .line 316
    :cond_e
    invoke-static {p4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 317
    .line 318
    .line 319
    move-result-object p2

    .line 320
    invoke-interface {p2}, Lj$/util/stream/Stream;->sorted()Lj$/util/stream/Stream;

    .line 321
    .line 322
    .line 323
    move-result-object p2

    .line 324
    new-instance v0, Lryb;

    .line 325
    .line 326
    const/4 v1, 0x7

    .line 327
    invoke-direct {v0, v1}, Lryb;-><init>(I)V

    .line 328
    .line 329
    .line 330
    invoke-interface {p2, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 331
    .line 332
    .line 333
    move-result-object p2

    .line 334
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 335
    .line 336
    invoke-interface {p2, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 337
    .line 338
    .line 339
    move-result-object p2

    .line 340
    check-cast p2, Lwyx;

    .line 341
    .line 342
    const-string v1, "$OOV_CLASS_ENHANCED_VOICE_DICTATION_GENERIC_PHRASE"

    .line 343
    .line 344
    const/4 v2, 0x1

    .line 345
    if-eqz p1, :cond_f

    .line 346
    .line 347
    const-string p1, "enhanced-voice-dictation-commands"

    .line 348
    .line 349
    goto :goto_3

    .line 350
    :cond_f
    const-string p1, "en-US"

    .line 351
    .line 352
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 353
    .line 354
    .line 355
    move-result v3

    .line 356
    if-ne v2, v3, :cond_10

    .line 357
    .line 358
    const-string v1, "$OOV_CLASS_ENHANCED_VOICE_DICTATION_COMMAND_EMERGENCY_FIX"

    .line 359
    .line 360
    :cond_10
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 361
    .line 362
    .line 363
    move-result p1

    .line 364
    if-eq v2, p1, :cond_11

    .line 365
    .line 366
    const-string p1, "enhanced-voice-dictation-corrections"

    .line 367
    .line 368
    goto :goto_3

    .line 369
    :cond_11
    const-string p1, "enhanced-voice-command-emergency-fix"

    .line 370
    .line 371
    :goto_3
    iget-object p3, p0, Lsoa;->d:Ltdy;

    .line 372
    .line 373
    const/4 v3, 0x4

    .line 374
    invoke-virtual {p2}, Lwyx;->size()I

    .line 375
    .line 376
    .line 377
    move-result v4

    .line 378
    invoke-interface {p3, v3, p1, v1, v4}, Ltdy;->h(ILjava/lang/String;Ljava/lang/String;I)V

    .line 379
    .line 380
    .line 381
    invoke-static {p4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 382
    .line 383
    .line 384
    move-result-object p3

    .line 385
    new-instance p4, Lryb;

    .line 386
    .line 387
    const/16 v3, 0x8

    .line 388
    .line 389
    invoke-direct {p4, v3}, Lryb;-><init>(I)V

    .line 390
    .line 391
    .line 392
    invoke-interface {p3, p4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 393
    .line 394
    .line 395
    move-result-object p3

    .line 396
    invoke-interface {p3, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 397
    .line 398
    .line 399
    move-result-object p3

    .line 400
    check-cast p3, Lwyx;

    .line 401
    .line 402
    iget-object p0, p0, Lsoa;->e:Lwcx;

    .line 403
    .line 404
    invoke-virtual {p0, p1, p3}, Lwcx;->e(Ljava/lang/String;Lwyx;)V

    .line 405
    .line 406
    .line 407
    sget-object p0, Lablw;->a:Lablw;

    .line 408
    .line 409
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 410
    .line 411
    .line 412
    move-result-object p0

    .line 413
    invoke-virtual {p0}, Laawz;->O()V

    .line 414
    .line 415
    .line 416
    iget-object p3, p0, Laawz;->b:Laaxe;

    .line 417
    .line 418
    check-cast p3, Lablw;

    .line 419
    .line 420
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 421
    .line 422
    .line 423
    iget p4, p3, Lablw;->b:I

    .line 424
    .line 425
    or-int/2addr p4, v2

    .line 426
    iput p4, p3, Lablw;->b:I

    .line 427
    .line 428
    iput-object p1, p3, Lablw;->e:Ljava/lang/String;

    .line 429
    .line 430
    sget-object p1, Lablt;->a:Lablt;

    .line 431
    .line 432
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 433
    .line 434
    .line 435
    move-result-object p1

    .line 436
    invoke-virtual {p1}, Laawz;->O()V

    .line 437
    .line 438
    .line 439
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 440
    .line 441
    check-cast p3, Lablt;

    .line 442
    .line 443
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 444
    .line 445
    .line 446
    iget p4, p3, Lablt;->b:I

    .line 447
    .line 448
    or-int/2addr p4, v2

    .line 449
    iput p4, p3, Lablt;->b:I

    .line 450
    .line 451
    iput-object v1, p3, Lablt;->c:Ljava/lang/String;

    .line 452
    .line 453
    invoke-virtual {p1, p2}, Laawz;->cS(Ljava/lang/Iterable;)V

    .line 454
    .line 455
    .line 456
    invoke-virtual {p0}, Laawz;->O()V

    .line 457
    .line 458
    .line 459
    iget-object p2, p0, Laawz;->b:Laaxe;

    .line 460
    .line 461
    check-cast p2, Lablw;

    .line 462
    .line 463
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 464
    .line 465
    .line 466
    move-result-object p1

    .line 467
    check-cast p1, Lablt;

    .line 468
    .line 469
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    iput-object p1, p2, Lablw;->d:Ljava/lang/Object;

    .line 473
    .line 474
    const/4 p1, 0x3

    .line 475
    iput p1, p2, Lablw;->c:I

    .line 476
    .line 477
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 478
    .line 479
    .line 480
    move-result-object p0

    .line 481
    check-cast p0, Lablw;

    .line 482
    .line 483
    return-object p0
.end method
