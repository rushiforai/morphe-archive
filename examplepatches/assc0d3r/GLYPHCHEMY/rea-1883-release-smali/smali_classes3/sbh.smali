.class public final synthetic Lsbh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lsbh;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsbh;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 7

    .line 1
    iget v0, p0, Lsbh;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Lacjv;

    .line 11
    .line 12
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Ltfk;

    .line 15
    .line 16
    iget-object v0, p0, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_c

    .line 23
    .line 24
    sget-object v0, Ltfk;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lxhd;

    .line 31
    .line 32
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 33
    .line 34
    const-string v2, "onSpeechStart"

    .line 35
    .line 36
    const/16 v3, 0x235

    .line 37
    .line 38
    const-string v4, "AsrSession.java"

    .line 39
    .line 40
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    check-cast v0, Lxhd;

    .line 45
    .line 46
    iget-object p0, p0, Ltfk;->q:Ljava/lang/String;

    .line 47
    .line 48
    const-string v1, "%s stopped ignoring onSpeechStart [SD]"

    .line 49
    .line 50
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :pswitch_0
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Lacjv;

    .line 57
    .line 58
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Ltfk;

    .line 61
    .line 62
    iget-object v0, p0, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 63
    .line 64
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    if-eqz v0, :cond_0

    .line 69
    .line 70
    sget-object v0, Ltfk;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Lxhd;

    .line 77
    .line 78
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 79
    .line 80
    const-string v2, "onSpeechEnd"

    .line 81
    .line 82
    const/16 v3, 0x245

    .line 83
    .line 84
    const-string v4, "AsrSession.java"

    .line 85
    .line 86
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    check-cast v0, Lxhd;

    .line 91
    .line 92
    iget-object p0, p0, Ltfk;->q:Ljava/lang/String;

    .line 93
    .line 94
    const-string v1, "%s stopped ignoring onSpeechEnd [SD]"

    .line 95
    .line 96
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    return-void

    .line 100
    :cond_0
    iget-object v0, p0, Ltfk;->e:Ltea;

    .line 101
    .line 102
    iget-object p0, p0, Ltfk;->l:Lmph;

    .line 103
    .line 104
    invoke-interface {p0}, Lmph;->d()Lj$/time/Duration;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    invoke-interface {v0, p0}, Ltea;->D(Lj$/time/Duration;)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_1
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p0, Lacjv;

    .line 115
    .line 116
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast p0, Ltfk;

    .line 119
    .line 120
    iget-object v0, p0, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 121
    .line 122
    const-string v1, "AsrSession.java"

    .line 123
    .line 124
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 125
    .line 126
    .line 127
    move-result v0

    .line 128
    if-eqz v0, :cond_1

    .line 129
    .line 130
    sget-object v0, Ltfk;->a:Lxhg;

    .line 131
    .line 132
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    check-cast v0, Lxhd;

    .line 137
    .line 138
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 139
    .line 140
    const-string v3, "onRecognitionCompleted"

    .line 141
    .line 142
    const/16 v4, 0x251

    .line 143
    .line 144
    invoke-interface {v0, v2, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    check-cast v0, Lxhd;

    .line 149
    .line 150
    iget-object p0, p0, Ltfk;->q:Ljava/lang/String;

    .line 151
    .line 152
    const-string v1, "%s stopped ignoring onRecognitionCompleted [SD]"

    .line 153
    .line 154
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    return-void

    .line 158
    :cond_1
    sget-object v0, Ltfk;->a:Lxhg;

    .line 159
    .line 160
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    check-cast v0, Lxhd;

    .line 165
    .line 166
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 167
    .line 168
    const-string v3, "onRecognitionCompleted"

    .line 169
    .line 170
    const/16 v4, 0x255

    .line 171
    .line 172
    invoke-interface {v0, v2, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    check-cast v0, Lxhd;

    .line 177
    .line 178
    const-string v1, "onRecognitionCompleted [SD]"

    .line 179
    .line 180
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    iget-object p0, p0, Ltfk;->b:Lspw;

    .line 184
    .line 185
    sget-object v0, Lspt;->a:Lspt;

    .line 186
    .line 187
    invoke-interface {p0, v0}, Lspw;->h(Lspt;)V

    .line 188
    .line 189
    .line 190
    return-void

    .line 191
    :pswitch_2
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast p0, Lacjv;

    .line 194
    .line 195
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast p0, Ltfk;

    .line 198
    .line 199
    invoke-virtual {p0}, Ltfk;->a()V

    .line 200
    .line 201
    .line 202
    iget-object v0, p0, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 203
    .line 204
    const-string v1, "AsrSession.java"

    .line 205
    .line 206
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 207
    .line 208
    .line 209
    move-result v0

    .line 210
    if-nez v0, :cond_4

    .line 211
    .line 212
    iget-boolean v0, p0, Ltfk;->u:Z

    .line 213
    .line 214
    if-nez v0, :cond_4

    .line 215
    .line 216
    iget-boolean v0, p0, Ltfk;->v:Z

    .line 217
    .line 218
    if-nez v0, :cond_4

    .line 219
    .line 220
    iget-boolean v0, p0, Ltfk;->w:Z

    .line 221
    .line 222
    if-nez v0, :cond_4

    .line 223
    .line 224
    iput-boolean v2, p0, Ltfk;->w:Z

    .line 225
    .line 226
    sget-object v0, Ltfk;->a:Lxhg;

    .line 227
    .line 228
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 229
    .line 230
    .line 231
    move-result-object v2

    .line 232
    check-cast v2, Lxhd;

    .line 233
    .line 234
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 235
    .line 236
    const-string v4, "onRecognizerStartTimeout"

    .line 237
    .line 238
    const/16 v5, 0x289

    .line 239
    .line 240
    invoke-interface {v2, v3, v4, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 241
    .line 242
    .line 243
    move-result-object v2

    .line 244
    check-cast v2, Lxhd;

    .line 245
    .line 246
    iget-object v3, p0, Ltfk;->q:Ljava/lang/String;

    .line 247
    .line 248
    const-string v4, "ASR timed out while starting for %s, stopping Oration [SD]"

    .line 249
    .line 250
    invoke-interface {v2, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    iget-object v2, p0, Ltfk;->o:Ljava/util/concurrent/atomic/AtomicReference;

    .line 254
    .line 255
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v2

    .line 259
    check-cast v2, Lbdi;

    .line 260
    .line 261
    if-eqz v2, :cond_3

    .line 262
    .line 263
    sget-object v0, Lsnk;->Q:Lomh;

    .line 264
    .line 265
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    check-cast v0, Ljava/lang/Boolean;

    .line 270
    .line 271
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 272
    .line 273
    .line 274
    move-result v0

    .line 275
    if-nez v0, :cond_2

    .line 276
    .line 277
    iget-object v0, p0, Ltfk;->h:Lkxe;

    .line 278
    .line 279
    sget-object v1, Lkxe;->e:Lkxe;

    .line 280
    .line 281
    if-ne v0, v1, :cond_2

    .line 282
    .line 283
    iget-boolean v0, p0, Ltfk;->y:Z

    .line 284
    .line 285
    if-nez v0, :cond_2

    .line 286
    .line 287
    iget-object v0, p0, Ltfk;->g:Ltad;

    .line 288
    .line 289
    invoke-interface {v0}, Ltad;->u()V

    .line 290
    .line 291
    .line 292
    :cond_2
    new-instance v0, Ltfj;

    .line 293
    .line 294
    invoke-direct {v0, p0}, Ltfj;-><init>(Ltfk;)V

    .line 295
    .line 296
    .line 297
    invoke-virtual {v2, v0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 298
    .line 299
    .line 300
    iget-object v0, p0, Ltfk;->b:Lspw;

    .line 301
    .line 302
    sget-object v1, Lspt;->f:Lspt;

    .line 303
    .line 304
    invoke-interface {v0, v1}, Lspw;->h(Lspt;)V

    .line 305
    .line 306
    .line 307
    goto :goto_0

    .line 308
    :cond_3
    sget-object v2, Lood;->a:Lood;

    .line 309
    .line 310
    invoke-virtual {v0, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 315
    .line 316
    const-string v3, "onRecognizerStartTimeout"

    .line 317
    .line 318
    const/16 v4, 0x29b

    .line 319
    .line 320
    invoke-interface {v0, v2, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    check-cast v0, Lxhd;

    .line 325
    .line 326
    const-string v1, "onRecognizerStartTimeout called after asrStartedCompleter was set to null [SD]"

    .line 327
    .line 328
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    :goto_0
    sget-object v0, Lspt;->f:Lspt;

    .line 332
    .line 333
    invoke-virtual {p0, v0}, Ltfk;->b(Lspt;)V

    .line 334
    .line 335
    .line 336
    return-void

    .line 337
    :cond_4
    sget-object v0, Ltfk;->a:Lxhg;

    .line 338
    .line 339
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    check-cast v0, Lxhd;

    .line 344
    .line 345
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 346
    .line 347
    const-string v3, "onRecognizerStartTimeout"

    .line 348
    .line 349
    const/16 v4, 0x283

    .line 350
    .line 351
    invoke-interface {v0, v2, v3, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 352
    .line 353
    .line 354
    move-result-object v0

    .line 355
    check-cast v0, Lxhd;

    .line 356
    .line 357
    iget-object p0, p0, Ltfk;->q:Ljava/lang/String;

    .line 358
    .line 359
    const-string v1, "%s stopped or already started, ignoring onRecognizerStartTimeout [SD]"

    .line 360
    .line 361
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 362
    .line 363
    .line 364
    return-void

    .line 365
    :pswitch_3
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 366
    .line 367
    check-cast p0, Lacjv;

    .line 368
    .line 369
    iget-object p0, p0, Lacjv;->a:Ljava/lang/Object;

    .line 370
    .line 371
    check-cast p0, Ltfk;

    .line 372
    .line 373
    iget-object v0, p0, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 374
    .line 375
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 376
    .line 377
    .line 378
    move-result v0

    .line 379
    if-nez v0, :cond_5

    .line 380
    .line 381
    iget-boolean v0, p0, Ltfk;->w:Z

    .line 382
    .line 383
    if-nez v0, :cond_5

    .line 384
    .line 385
    iput-boolean v2, p0, Ltfk;->v:Z

    .line 386
    .line 387
    invoke-virtual {p0}, Ltfk;->a()V

    .line 388
    .line 389
    .line 390
    return-void

    .line 391
    :cond_5
    sget-object v0, Ltfk;->a:Lxhg;

    .line 392
    .line 393
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 394
    .line 395
    .line 396
    move-result-object v0

    .line 397
    check-cast v0, Lxhd;

    .line 398
    .line 399
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 400
    .line 401
    const-string v2, "onRecognizerConnected"

    .line 402
    .line 403
    const/16 v3, 0x1a6

    .line 404
    .line 405
    const-string v4, "AsrSession.java"

    .line 406
    .line 407
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 408
    .line 409
    .line 410
    move-result-object v0

    .line 411
    check-cast v0, Lxhd;

    .line 412
    .line 413
    iget-object p0, p0, Ltfk;->q:Ljava/lang/String;

    .line 414
    .line 415
    const-string v1, "%s stopped or timed out, ignoring onRecognizerConnected [SD]"

    .line 416
    .line 417
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 418
    .line 419
    .line 420
    return-void

    .line 421
    :pswitch_4
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 422
    .line 423
    move-object v0, p0

    .line 424
    check-cast v0, Lacjv;

    .line 425
    .line 426
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 427
    .line 428
    check-cast v0, Ltfk;

    .line 429
    .line 430
    iget-object v0, v0, Ltfk;->p:Ljava/util/concurrent/Executor;

    .line 431
    .line 432
    new-instance v1, Lsbh;

    .line 433
    .line 434
    const/16 v2, 0x11

    .line 435
    .line 436
    invoke-direct {v1, p0, v2}, Lsbh;-><init>(Ljava/lang/Object;I)V

    .line 437
    .line 438
    .line 439
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 440
    .line 441
    .line 442
    return-void

    .line 443
    :pswitch_5
    sget-object v0, Ltfk;->a:Lxhg;

    .line 444
    .line 445
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 446
    .line 447
    .line 448
    move-result-object v0

    .line 449
    check-cast v0, Lxhd;

    .line 450
    .line 451
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession"

    .line 452
    .line 453
    const-string v3, "pause"

    .line 454
    .line 455
    const/16 v4, 0x13e

    .line 456
    .line 457
    const-string v5, "AsrSession.java"

    .line 458
    .line 459
    invoke-interface {v0, v1, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 460
    .line 461
    .line 462
    move-result-object v0

    .line 463
    check-cast v0, Lxhd;

    .line 464
    .line 465
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 466
    .line 467
    move-object v1, p0

    .line 468
    check-cast v1, Ltfk;

    .line 469
    .line 470
    const-string v3, "Pausing %s [SD]"

    .line 471
    .line 472
    iget-object v4, v1, Ltfk;->q:Ljava/lang/String;

    .line 473
    .line 474
    invoke-interface {v0, v3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 475
    .line 476
    .line 477
    iget-object v0, v1, Ltfk;->c:Ltfo;

    .line 478
    .line 479
    check-cast v0, Lspy;

    .line 480
    .line 481
    iget-object v1, v0, Lspy;->l:Ljava/util/concurrent/atomic/AtomicReference;

    .line 482
    .line 483
    invoke-static {v1, p0}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 484
    .line 485
    .line 486
    move-result p0

    .line 487
    if-eqz p0, :cond_d

    .line 488
    .line 489
    sget-object p0, Lsnk;->ac:Lomh;

    .line 490
    .line 491
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 492
    .line 493
    .line 494
    move-result-object p0

    .line 495
    check-cast p0, Ljava/lang/Boolean;

    .line 496
    .line 497
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 498
    .line 499
    .line 500
    move-result p0

    .line 501
    if-eqz p0, :cond_d

    .line 502
    .line 503
    iget-object p0, v0, Lspy;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 504
    .line 505
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 506
    .line 507
    .line 508
    invoke-virtual {v0}, Lspy;->b()V

    .line 509
    .line 510
    .line 511
    return-void

    .line 512
    :pswitch_6
    sget-object v0, Ltai;->a:Lxhg;

    .line 513
    .line 514
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    check-cast v0, Lxhd;

    .line 519
    .line 520
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardui/KeyboardUiManagerImpl"

    .line 521
    .line 522
    const-string v4, "onRecognizerReady"

    .line 523
    .line 524
    const/16 v5, 0x119

    .line 525
    .line 526
    const-string v6, "KeyboardUiManagerImpl.java"

    .line 527
    .line 528
    invoke-interface {v0, v3, v4, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 529
    .line 530
    .line 531
    move-result-object v0

    .line 532
    check-cast v0, Lxhd;

    .line 533
    .line 534
    const-string v3, "#onRecognizerReady [SD]"

    .line 535
    .line 536
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 537
    .line 538
    .line 539
    new-instance v0, Lsnq;

    .line 540
    .line 541
    invoke-direct {v0, v1}, Lsnq;-><init>(I)V

    .line 542
    .line 543
    .line 544
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 545
    .line 546
    check-cast p0, Ltai;

    .line 547
    .line 548
    iget-object v1, p0, Ltai;->i:Ltas;

    .line 549
    .line 550
    invoke-virtual {v1, v0}, Ltas;->j(Lacxs;)V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v1}, Ltas;->m()Z

    .line 554
    .line 555
    .line 556
    move-result v0

    .line 557
    if-eqz v0, :cond_6

    .line 558
    .line 559
    invoke-virtual {p0}, Ltai;->I()V

    .line 560
    .line 561
    .line 562
    goto :goto_1

    .line 563
    :cond_6
    invoke-virtual {p0}, Ltai;->H()V

    .line 564
    .line 565
    .line 566
    :goto_1
    sget-object v0, Lsnk;->S:Lomh;

    .line 567
    .line 568
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 569
    .line 570
    .line 571
    move-result-object v0

    .line 572
    check-cast v0, Ljava/lang/Boolean;

    .line 573
    .line 574
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 575
    .line 576
    .line 577
    move-result v0

    .line 578
    if-eqz v0, :cond_7

    .line 579
    .line 580
    invoke-virtual {p0, v2}, Ltai;->E(Z)V

    .line 581
    .line 582
    .line 583
    :cond_7
    iget-object v0, p0, Ltai;->r:Lj$/time/Instant;

    .line 584
    .line 585
    sget-object v1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 586
    .line 587
    invoke-static {v0, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 588
    .line 589
    .line 590
    move-result v0

    .line 591
    if-nez v0, :cond_d

    .line 592
    .line 593
    iget-object v0, p0, Ltai;->r:Lj$/time/Instant;

    .line 594
    .line 595
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 596
    .line 597
    .line 598
    move-result-object v1

    .line 599
    invoke-static {v0, v1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 600
    .line 601
    .line 602
    move-result-object v0

    .line 603
    iget-object v1, p0, Ltai;->s:Lqhw;

    .line 604
    .line 605
    sget-object v2, Ltez;->x:Ltez;

    .line 606
    .line 607
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 608
    .line 609
    .line 610
    move-result-wide v3

    .line 611
    invoke-interface {v1, v2, v3, v4}, Lqhw;->p(Lqif;J)V

    .line 612
    .line 613
    .line 614
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 615
    .line 616
    iput-object v0, p0, Ltai;->r:Lj$/time/Instant;

    .line 617
    .line 618
    return-void

    .line 619
    :pswitch_7
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 620
    .line 621
    check-cast p0, Ltai;

    .line 622
    .line 623
    invoke-virtual {p0}, Ltai;->D()V

    .line 624
    .line 625
    .line 626
    return-void

    .line 627
    :pswitch_8
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 628
    .line 629
    check-cast p0, Lsxy;

    .line 630
    .line 631
    iget-object p0, p0, Lsxy;->o:Lactd;

    .line 632
    .line 633
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    move-result-object p0

    .line 637
    check-cast p0, Lstw;

    .line 638
    .line 639
    iget-object p0, p0, Lstw;->c:Ltje;

    .line 640
    .line 641
    invoke-virtual {p0}, Ltje;->b()V

    .line 642
    .line 643
    .line 644
    return-void

    .line 645
    :pswitch_9
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 646
    .line 647
    check-cast p0, Lsxy;

    .line 648
    .line 649
    iget-object p0, p0, Lsxy;->n:Lactd;

    .line 650
    .line 651
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 652
    .line 653
    .line 654
    move-result-object p0

    .line 655
    check-cast p0, Lssp;

    .line 656
    .line 657
    iget-object p0, p0, Lssp;->b:Ltje;

    .line 658
    .line 659
    invoke-virtual {p0}, Ltje;->b()V

    .line 660
    .line 661
    .line 662
    return-void

    .line 663
    :pswitch_a
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 664
    .line 665
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 666
    .line 667
    .line 668
    move-result-wide v0

    .line 669
    sget-object v2, Ltez;->t:Ltez;

    .line 670
    .line 671
    check-cast p0, Lsqt;

    .line 672
    .line 673
    iget-wide v3, p0, Lsqt;->l:J

    .line 674
    .line 675
    sub-long v3, v0, v3

    .line 676
    .line 677
    iget-object v5, p0, Lsqt;->d:Lqhw;

    .line 678
    .line 679
    invoke-interface {v5, v2, v3, v4}, Lqhw;->p(Lqif;J)V

    .line 680
    .line 681
    .line 682
    iget-object p0, p0, Lsqt;->f:Lsmz;

    .line 683
    .line 684
    invoke-virtual {p0}, Lsmz;->b()V

    .line 685
    .line 686
    .line 687
    sget-object p0, Ltez;->u:Ltez;

    .line 688
    .line 689
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 690
    .line 691
    .line 692
    move-result-wide v2

    .line 693
    sub-long/2addr v2, v0

    .line 694
    invoke-interface {v5, p0, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 695
    .line 696
    .line 697
    return-void

    .line 698
    :pswitch_b
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 699
    .line 700
    sget-object v0, Labat;->o:Labat;

    .line 701
    .line 702
    check-cast p0, Lsqf;

    .line 703
    .line 704
    invoke-virtual {p0, v0}, Lsqf;->g(Labat;)V

    .line 705
    .line 706
    .line 707
    return-void

    .line 708
    :pswitch_c
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 709
    .line 710
    check-cast p0, Lspy;

    .line 711
    .line 712
    iget-object p0, p0, Lspy;->h:Ljava/util/Queue;

    .line 713
    .line 714
    invoke-interface {p0}, Ljava/util/Queue;->clear()V

    .line 715
    .line 716
    .line 717
    return-void

    .line 718
    :pswitch_d
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 719
    .line 720
    move-object v0, p0

    .line 721
    check-cast v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 722
    .line 723
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->d:Ljava/lang/Object;

    .line 724
    .line 725
    monitor-enter v0

    .line 726
    :try_start_0
    move-object v1, p0

    .line 727
    check-cast v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 728
    .line 729
    iget-boolean v1, v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->e:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 730
    .line 731
    const-string v2, "UserFeatureCache.java"

    .line 732
    .line 733
    if-eqz v1, :cond_8

    .line 734
    .line 735
    :try_start_1
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 736
    .line 737
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 738
    .line 739
    .line 740
    move-result-object p0

    .line 741
    check-cast p0, Lxhd;

    .line 742
    .line 743
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 744
    .line 745
    const-string v3, "flagsUpdated"

    .line 746
    .line 747
    const/16 v4, 0x3da

    .line 748
    .line 749
    invoke-interface {p0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 750
    .line 751
    .line 752
    move-result-object p0

    .line 753
    check-cast p0, Lxhd;

    .line 754
    .line 755
    const-string v1, "Skip updating InputActionsUserFeatureProcessor after close()."

    .line 756
    .line 757
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 758
    .line 759
    .line 760
    monitor-exit v0

    .line 761
    return-void

    .line 762
    :cond_8
    sget-object v1, Lsjn;->d:Lona;

    .line 763
    .line 764
    invoke-virtual {v1}, Lona;->l()Laayi;

    .line 765
    .line 766
    .line 767
    move-result-object v1

    .line 768
    check-cast v1, Lsjq;

    .line 769
    .line 770
    iget-object v1, v1, Lsjq;->b:Laaxu;

    .line 771
    .line 772
    invoke-interface {v1}, Laaxu;->size()I

    .line 773
    .line 774
    .line 775
    move-result v1

    .line 776
    if-lez v1, :cond_9

    .line 777
    .line 778
    sget-object p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 779
    .line 780
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 781
    .line 782
    .line 783
    move-result-object p0

    .line 784
    check-cast p0, Lxhd;

    .line 785
    .line 786
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 787
    .line 788
    const-string v3, "flagsUpdated"

    .line 789
    .line 790
    const/16 v4, 0x3e2

    .line 791
    .line 792
    invoke-interface {p0, v1, v3, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 793
    .line 794
    .line 795
    move-result-object p0

    .line 796
    check-cast p0, Lxhd;

    .line 797
    .line 798
    const-string v1, "Ignoring legacy InputActionsUserFeatureProcessor flag update because userFeatureCacheProcessors is active."

    .line 799
    .line 800
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 801
    .line 802
    .line 803
    monitor-exit v0

    .line 804
    return-void

    .line 805
    :cond_9
    sget-object v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 806
    .line 807
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 808
    .line 809
    .line 810
    move-result-object v1

    .line 811
    check-cast v1, Lxhd;

    .line 812
    .line 813
    const-string v3, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 814
    .line 815
    const-string v4, "flagsUpdated"

    .line 816
    .line 817
    const/16 v5, 0x3e7

    .line 818
    .line 819
    invoke-interface {v1, v3, v4, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 820
    .line 821
    .line 822
    move-result-object v1

    .line 823
    check-cast v1, Lxhd;

    .line 824
    .line 825
    const-string v2, "InputActionsUserFeatureProcessor flag updated."

    .line 826
    .line 827
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 828
    .line 829
    .line 830
    sget-object v1, Lska;->d:Lomh;

    .line 831
    .line 832
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 833
    .line 834
    .line 835
    move-result-object v1

    .line 836
    check-cast v1, Ljava/lang/Boolean;

    .line 837
    .line 838
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 839
    .line 840
    .line 841
    move-result v1

    .line 842
    if-nez v1, :cond_a

    .line 843
    .line 844
    move-object v1, p0

    .line 845
    check-cast v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 846
    .line 847
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 848
    .line 849
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l(Lqhw;)V

    .line 850
    .line 851
    .line 852
    move-object v2, p0

    .line 853
    check-cast v2, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 854
    .line 855
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 856
    .line 857
    sget-object v3, Lska;->a:Lona;

    .line 858
    .line 859
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 860
    .line 861
    .line 862
    move-result-object v3

    .line 863
    check-cast v3, Labaq;

    .line 864
    .line 865
    iget-object v3, v3, Labaq;->b:Laaxu;

    .line 866
    .line 867
    check-cast p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 868
    .line 869
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->o()[B

    .line 870
    .line 871
    .line 872
    move-result-object p0

    .line 873
    invoke-static {v1, v2, v3, p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->j(Lqhw;Landroid/content/Context;Ljava/util/List;[B)V

    .line 874
    .line 875
    .line 876
    goto :goto_2

    .line 877
    :cond_a
    move-object v1, p0

    .line 878
    check-cast v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 879
    .line 880
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->g:Lqhw;

    .line 881
    .line 882
    invoke-static {v1}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->l(Lqhw;)V

    .line 883
    .line 884
    .line 885
    move-object v2, p0

    .line 886
    check-cast v2, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 887
    .line 888
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->f:Landroid/content/Context;

    .line 889
    .line 890
    sget-object v3, Lska;->c:Lona;

    .line 891
    .line 892
    invoke-virtual {v3}, Lona;->l()Laayi;

    .line 893
    .line 894
    .line 895
    move-result-object v3

    .line 896
    check-cast v3, Lshn;

    .line 897
    .line 898
    sget-object v4, Lska;->a:Lona;

    .line 899
    .line 900
    invoke-virtual {v4}, Lona;->l()Laayi;

    .line 901
    .line 902
    .line 903
    move-result-object v4

    .line 904
    check-cast v4, Labaq;

    .line 905
    .line 906
    iget-object v4, v4, Labaq;->b:Laaxu;

    .line 907
    .line 908
    check-cast p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 909
    .line 910
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->b:Lshi;

    .line 911
    .line 912
    invoke-static {v1, v2, v3, v4, p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/metrics/InputActionsUserFeatureProcessor;->k(Lqhw;Landroid/content/Context;Lshn;Ljava/util/List;Lshi;)V

    .line 913
    .line 914
    .line 915
    :goto_2
    monitor-exit v0

    .line 916
    return-void

    .line 917
    :goto_3
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 918
    throw p0

    .line 919
    :catchall_0
    move-exception p0

    .line 920
    goto :goto_3

    .line 921
    :pswitch_e
    sget-object v0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->a:Lxhg;

    .line 922
    .line 923
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 924
    .line 925
    .line 926
    move-result-object v0

    .line 927
    check-cast v0, Lxhd;

    .line 928
    .line 929
    const-string v1, "com/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache"

    .line 930
    .line 931
    const-string v2, "flagsUpdated"

    .line 932
    .line 933
    const/16 v3, 0x3bd

    .line 934
    .line 935
    const-string v4, "UserFeatureCache.java"

    .line 936
    .line 937
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 938
    .line 939
    .line 940
    move-result-object v0

    .line 941
    check-cast v0, Lxhd;

    .line 942
    .line 943
    const-string v1, "UserFeatureCacheFlags updated: recreate user feature cache."

    .line 944
    .line 945
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 946
    .line 947
    .line 948
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 949
    .line 950
    check-cast p0, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;

    .line 951
    .line 952
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/userfeaturecache/UserFeatureCache;->m()V

    .line 953
    .line 954
    .line 955
    return-void

    .line 956
    :pswitch_f
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 957
    .line 958
    check-cast p0, Lshf;

    .line 959
    .line 960
    invoke-virtual {p0}, Lshf;->b()V

    .line 961
    .line 962
    .line 963
    return-void

    .line 964
    :pswitch_10
    sget v0, Lscp;->a:I

    .line 965
    .line 966
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 967
    .line 968
    check-cast p0, Lrig;

    .line 969
    .line 970
    iget-object v0, p0, Lrig;->b:Ljava/lang/Object;

    .line 971
    .line 972
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 973
    .line 974
    .line 975
    iget-object p0, p0, Lrig;->c:Ljava/lang/Object;

    .line 976
    .line 977
    check-cast p0, Lscg;

    .line 978
    .line 979
    iget-object v0, p0, Lscg;->f:Lpmi;

    .line 980
    .line 981
    if-eqz v0, :cond_b

    .line 982
    .line 983
    invoke-virtual {v0}, Lpmi;->g()V

    .line 984
    .line 985
    .line 986
    :cond_b
    iget-object p0, p0, Lscg;->e:Lqco;

    .line 987
    .line 988
    if-eqz p0, :cond_d

    .line 989
    .line 990
    invoke-virtual {p0}, Lqco;->e()V

    .line 991
    .line 992
    .line 993
    goto :goto_5

    .line 994
    :pswitch_11
    sget-object v0, Lscj;->a:Lxhg;

    .line 995
    .line 996
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 997
    .line 998
    .line 999
    move-result-object v0

    .line 1000
    check-cast v0, Lxhd;

    .line 1001
    .line 1002
    const-string v1, "com/google/android/libraries/inputmethod/trainingcache/storage/ProtoxDbBufferWrapper"

    .line 1003
    .line 1004
    const-string v2, "addDataItems"

    .line 1005
    .line 1006
    const/16 v3, 0x3e

    .line 1007
    .line 1008
    const-string v4, "ProtoxDbBufferWrapper.java"

    .line 1009
    .line 1010
    invoke-interface {v0, v1, v2, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1011
    .line 1012
    .line 1013
    move-result-object v0

    .line 1014
    check-cast v0, Lxhd;

    .line 1015
    .line 1016
    const-string v1, "The pending queue size hits the cache size limit, flushing the cached data to storage now."

    .line 1017
    .line 1018
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 1019
    .line 1020
    .line 1021
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 1022
    .line 1023
    check-cast p0, Lscj;

    .line 1024
    .line 1025
    invoke-virtual {p0}, Lscj;->f()V

    .line 1026
    .line 1027
    .line 1028
    goto :goto_5

    .line 1029
    :pswitch_12
    iget-object p0, p0, Lsbh;->a:Ljava/lang/Object;

    .line 1030
    .line 1031
    invoke-interface {p0}, Ljava/util/concurrent/ExecutorService;->shutdown()V

    .line 1032
    .line 1033
    .line 1034
    goto :goto_5

    .line 1035
    :pswitch_13
    sget-object v0, Lcom/google/android/libraries/inputmethod/trainingcache/maintenance/maintainer/MaintenanceTaskWorker;->e:[Ljava/lang/String;

    .line 1036
    .line 1037
    array-length v2, v0

    .line 1038
    const/4 v2, 0x0

    .line 1039
    :goto_4
    if-ge v2, v1, :cond_d

    .line 1040
    .line 1041
    iget-object v3, p0, Lsbh;->a:Ljava/lang/Object;

    .line 1042
    .line 1043
    aget-object v4, v0, v2

    .line 1044
    .line 1045
    check-cast v3, Landroid/content/Context;

    .line 1046
    .line 1047
    invoke-virtual {v3, v4}, Landroid/content/Context;->deleteDatabase(Ljava/lang/String;)Z

    .line 1048
    .line 1049
    .line 1050
    add-int/lit8 v2, v2, 0x1

    .line 1051
    .line 1052
    goto :goto_4

    .line 1053
    :cond_c
    iget-object v0, p0, Ltfk;->e:Ltea;

    .line 1054
    .line 1055
    invoke-interface {v0}, Ltea;->E()V

    .line 1056
    .line 1057
    .line 1058
    iget-object v0, p0, Ltfk;->b:Lspw;

    .line 1059
    .line 1060
    sget-object v1, Lkyz;->a:Lkyz;

    .line 1061
    .line 1062
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1063
    .line 1064
    .line 1065
    move-result-object v1

    .line 1066
    iget-object p0, p0, Ltfk;->l:Lmph;

    .line 1067
    .line 1068
    invoke-interface {p0}, Lmph;->a()J

    .line 1069
    .line 1070
    .line 1071
    move-result-wide v3

    .line 1072
    invoke-virtual {v1}, Laawz;->O()V

    .line 1073
    .line 1074
    .line 1075
    iget-object p0, v1, Laawz;->b:Laaxe;

    .line 1076
    .line 1077
    check-cast p0, Lkyz;

    .line 1078
    .line 1079
    iput v2, p0, Lkyz;->b:I

    .line 1080
    .line 1081
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 1082
    .line 1083
    .line 1084
    move-result-object v2

    .line 1085
    iput-object v2, p0, Lkyz;->c:Ljava/lang/Object;

    .line 1086
    .line 1087
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1088
    .line 1089
    .line 1090
    move-result-object p0

    .line 1091
    check-cast p0, Lkyz;

    .line 1092
    .line 1093
    invoke-interface {v0, p0}, Lspw;->d(Lkyz;)V

    .line 1094
    .line 1095
    .line 1096
    :cond_d
    :goto_5
    return-void

    .line 1097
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
