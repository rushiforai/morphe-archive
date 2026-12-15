.class public final synthetic Liqz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Liqz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liqz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget v0, p0, Liqz;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    check-cast p1, Ltbq;

    .line 8
    .line 9
    iget-object p1, p1, Ltbq;->a:Letb;

    .line 10
    .line 11
    iget v0, p1, Letb;->b:I

    .line 12
    .line 13
    and-int/lit16 v0, v0, 0x200

    .line 14
    .line 15
    if-eqz v0, :cond_4

    .line 16
    .line 17
    iget-object p1, p1, Letb;->j:Letf;

    .line 18
    .line 19
    if-nez p1, :cond_2

    .line 20
    .line 21
    sget-object p1, Letf;->a:Letf;

    .line 22
    .line 23
    goto/16 :goto_0

    .line 24
    .line 25
    :pswitch_0
    check-cast p1, Lsl;

    .line 26
    .line 27
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p0, Lwyx;

    .line 30
    .line 31
    invoke-virtual {p0}, Lwyx;->size()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    invoke-virtual {p1, p0}, Lsl;->f(I)V

    .line 36
    .line 37
    .line 38
    return-void

    .line 39
    :pswitch_1
    check-cast p1, Lsl;

    .line 40
    .line 41
    sget v0, Lsoz;->a:I

    .line 42
    .line 43
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 46
    .line 47
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    invoke-virtual {p1, p0}, Lsl;->g(I)V

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :pswitch_2
    check-cast p1, Ljava/lang/String;

    .line 56
    .line 57
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lwys;

    .line 60
    .line 61
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :pswitch_3
    check-cast p1, Lj$/time/Duration;

    .line 66
    .line 67
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p0, Lrcm;

    .line 70
    .line 71
    invoke-virtual {p0, p1}, Lrcm;->f(Lj$/time/Duration;)V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :pswitch_4
    check-cast p1, Ljava/lang/String;

    .line 76
    .line 77
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 78
    .line 79
    sget-object v0, Lqnc;->a:Lacbv;

    .line 80
    .line 81
    check-cast p0, Lacca;

    .line 82
    .line 83
    invoke-virtual {p0, v0, p1}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    return-void

    .line 87
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 88
    .line 89
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Lzzx;

    .line 92
    .line 93
    invoke-virtual {p0, p1}, Lzzx;->k(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    return-void

    .line 97
    :pswitch_6
    check-cast p1, Lovj;

    .line 98
    .line 99
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 104
    .line 105
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 106
    .line 107
    invoke-interface {p1, p0, v0}, Lovj;->d(Lovi;Ljava/util/concurrent/Executor;)V

    .line 108
    .line 109
    .line 110
    check-cast p0, Lotn;

    .line 111
    .line 112
    invoke-virtual {p0}, Lotn;->a()Lorm;

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :pswitch_7
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :pswitch_8
    check-cast p1, [B

    .line 123
    .line 124
    invoke-static {p1}, Laawg;->s([B)Laawg;

    .line 125
    .line 126
    .line 127
    move-result-object p1

    .line 128
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p0, Laawz;

    .line 131
    .line 132
    invoke-virtual {p0}, Laawz;->O()V

    .line 133
    .line 134
    .line 135
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 136
    .line 137
    check-cast p0, Lwpm;

    .line 138
    .line 139
    sget-object v0, Lwpm;->a:Lwpm;

    .line 140
    .line 141
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    iget v0, p0, Lwpm;->b:I

    .line 145
    .line 146
    or-int/lit8 v0, v0, 0x10

    .line 147
    .line 148
    iput v0, p0, Lwpm;->b:I

    .line 149
    .line 150
    iput-object p1, p0, Lwpm;->f:Laawg;

    .line 151
    .line 152
    return-void

    .line 153
    :pswitch_9
    check-cast p1, Lkbi;

    .line 154
    .line 155
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 156
    .line 157
    check-cast p0, Lwys;

    .line 158
    .line 159
    invoke-virtual {p0, p1}, Lwys;->h(Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_a
    check-cast p1, Ljava/lang/String;

    .line 164
    .line 165
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Laawz;

    .line 168
    .line 169
    invoke-virtual {p0}, Laawz;->O()V

    .line 170
    .line 171
    .line 172
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 173
    .line 174
    check-cast p0, Lxti;

    .line 175
    .line 176
    sget-object v0, Lxti;->a:Lxti;

    .line 177
    .line 178
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    iget v0, p0, Lxti;->b:I

    .line 182
    .line 183
    or-int/2addr v0, v1

    .line 184
    iput v0, p0, Lxti;->b:I

    .line 185
    .line 186
    iput-object p1, p0, Lxti;->c:Ljava/lang/String;

    .line 187
    .line 188
    return-void

    .line 189
    :pswitch_b
    check-cast p1, Lgqs;

    .line 190
    .line 191
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 192
    .line 193
    invoke-interface {p0, p1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    return-void

    .line 197
    :pswitch_c
    check-cast p1, Lhez;

    .line 198
    .line 199
    const/4 v0, 0x2

    .line 200
    invoke-virtual {p1, v0}, Lhez;->h(I)V

    .line 201
    .line 202
    .line 203
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 204
    .line 205
    invoke-virtual {p1, p0}, Lhez;->f(Lhgm;)V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_d
    check-cast p1, Lion;

    .line 210
    .line 211
    iget-object v0, p1, Lion;->c:Labju;

    .line 212
    .line 213
    sget-object v2, Labia;->a:Labia;

    .line 214
    .line 215
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 216
    .line 217
    .line 218
    move-result-object v2

    .line 219
    invoke-virtual {v2}, Laawz;->O()V

    .line 220
    .line 221
    .line 222
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 223
    .line 224
    check-cast v3, Labia;

    .line 225
    .line 226
    invoke-virtual {v0}, Labju;->a()I

    .line 227
    .line 228
    .line 229
    move-result v0

    .line 230
    iput v0, v3, Labia;->c:I

    .line 231
    .line 232
    iget v0, v3, Labia;->b:I

    .line 233
    .line 234
    or-int/2addr v0, v1

    .line 235
    iput v0, v3, Labia;->b:I

    .line 236
    .line 237
    iget-object v0, p1, Lion;->d:Ljava/lang/String;

    .line 238
    .line 239
    invoke-virtual {v2}, Laawz;->O()V

    .line 240
    .line 241
    .line 242
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 243
    .line 244
    check-cast v3, Labia;

    .line 245
    .line 246
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    iget v4, v3, Labia;->b:I

    .line 250
    .line 251
    or-int/lit8 v4, v4, 0x8

    .line 252
    .line 253
    iput v4, v3, Labia;->b:I

    .line 254
    .line 255
    iput-object v0, v3, Labia;->d:Ljava/lang/String;

    .line 256
    .line 257
    iget-object v0, p1, Lion;->b:Lj$/util/Optional;

    .line 258
    .line 259
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 260
    .line 261
    .line 262
    move-result v3

    .line 263
    if-eqz v3, :cond_0

    .line 264
    .line 265
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    invoke-virtual {v2}, Laawz;->O()V

    .line 270
    .line 271
    .line 272
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 273
    .line 274
    check-cast v3, Labia;

    .line 275
    .line 276
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    check-cast v0, Labiz;

    .line 280
    .line 281
    iput-object v0, v3, Labia;->e:Labiz;

    .line 282
    .line 283
    iget v0, v3, Labia;->b:I

    .line 284
    .line 285
    or-int/lit8 v0, v0, 0x10

    .line 286
    .line 287
    iput v0, v3, Labia;->b:I

    .line 288
    .line 289
    :cond_0
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 290
    .line 291
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    check-cast v0, Labia;

    .line 296
    .line 297
    check-cast p0, Laawz;

    .line 298
    .line 299
    invoke-virtual {p0}, Laawz;->O()V

    .line 300
    .line 301
    .line 302
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 303
    .line 304
    check-cast v2, Labib;

    .line 305
    .line 306
    sget-object v3, Labib;->a:Labib;

    .line 307
    .line 308
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    iput-object v0, v2, Labib;->j:Labia;

    .line 312
    .line 313
    iget v0, v2, Labib;->b:I

    .line 314
    .line 315
    or-int/lit8 v0, v0, 0x40

    .line 316
    .line 317
    iput v0, v2, Labib;->b:I

    .line 318
    .line 319
    iget-boolean p1, p1, Lion;->e:Z

    .line 320
    .line 321
    if-eqz p1, :cond_4

    .line 322
    .line 323
    invoke-virtual {p0}, Laawz;->O()V

    .line 324
    .line 325
    .line 326
    iget-object p0, p0, Laawz;->b:Laaxe;

    .line 327
    .line 328
    check-cast p0, Labib;

    .line 329
    .line 330
    iget p1, p0, Labib;->b:I

    .line 331
    .line 332
    or-int/lit16 p1, p1, 0x80

    .line 333
    .line 334
    iput p1, p0, Labib;->b:I

    .line 335
    .line 336
    iput-boolean v1, p0, Labib;->k:Z

    .line 337
    .line 338
    goto :goto_1

    .line 339
    :pswitch_e
    check-cast p1, Lhez;

    .line 340
    .line 341
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;->a:Lxhg;

    .line 342
    .line 343
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 344
    .line 345
    iput-object p0, p1, Lhez;->q:Liqr;

    .line 346
    .line 347
    iget-object p1, p1, Lhez;->s:Lhgj;

    .line 348
    .line 349
    if-eqz p1, :cond_1

    .line 350
    .line 351
    iput-object p0, p1, Lhgj;->f:Lhfm;

    .line 352
    .line 353
    goto :goto_1

    .line 354
    :cond_1
    sget-object p0, Lhez;->a:Lxhg;

    .line 355
    .line 356
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 357
    .line 358
    .line 359
    move-result-object p0

    .line 360
    check-cast p0, Lxhd;

    .line 361
    .line 362
    const/16 p1, 0x33b

    .line 363
    .line 364
    const-string v0, "SmartEdit.java"

    .line 365
    .line 366
    const-string v1, "com/google/android/apps/inputmethod/libs/genaivoice/SmartEdit"

    .line 367
    .line 368
    const-string v2, "setGenAiVoiceEditManager"

    .line 369
    .line 370
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 371
    .line 372
    .line 373
    move-result-object p0

    .line 374
    check-cast p0, Lxhd;

    .line 375
    .line 376
    const-string p1, "Cannot set LC UI delegate: promotionManager is null"

    .line 377
    .line 378
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 379
    .line 380
    .line 381
    goto :goto_1

    .line 382
    :cond_2
    :goto_0
    iget-object p1, p1, Letf;->e:Laawq;

    .line 383
    .line 384
    if-nez p1, :cond_3

    .line 385
    .line 386
    sget-object p1, Laawq;->a:Laawq;

    .line 387
    .line 388
    :cond_3
    iget-object p0, p0, Liqz;->a:Ljava/lang/Object;

    .line 389
    .line 390
    invoke-static {p1}, Laatr;->h(Laawq;)Lj$/time/Duration;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    invoke-virtual {v0, p1}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 399
    .line 400
    .line 401
    move-result-object p1

    .line 402
    check-cast p0, Ltai;

    .line 403
    .line 404
    iput-object p1, p0, Ltai;->q:Lj$/time/Instant;

    .line 405
    .line 406
    :cond_4
    :goto_1
    return-void

    .line 407
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Liqz;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    :goto_0
    return-object p0

    .line 86
    nop

    .line 87
    :pswitch_data_0
    .packed-switch 0x0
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
