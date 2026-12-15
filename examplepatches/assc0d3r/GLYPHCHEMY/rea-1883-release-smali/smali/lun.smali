.class public final synthetic Llun;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbmz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Llun;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 5

    .line 1
    iget p0, p0, Llun;->$cid:I

    .line 2
    .line 3
    const-wide/16 v0, 0xa

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    sget-object p0, Labvj;->a:Labvj;

    .line 11
    .line 12
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 13
    .line 14
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 15
    .line 16
    const/16 v0, 0x29

    .line 17
    .line 18
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    if-nez p0, :cond_13

    .line 23
    .line 24
    sget-object p0, Labvm;->a:Lvfc;

    .line 25
    .line 26
    const-wide/16 v1, 0x2710

    .line 27
    .line 28
    const-string v4, "TrainerFeature__http_connect_timeout_ms"

    .line 29
    .line 30
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto/16 :goto_0

    .line 35
    .line 36
    :pswitch_0
    sget-object p0, Labvj;->a:Labvj;

    .line 37
    .line 38
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 39
    .line 40
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 41
    .line 42
    const/16 v0, 0x1d

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    if-nez p0, :cond_0

    .line 49
    .line 50
    const-string p0, "TrainerFeature__enable_result_handling_callback_for_federated_computation"

    .line 51
    .line 52
    sget-object v1, Labvm;->a:Lvfc;

    .line 53
    .line 54
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    :cond_0
    check-cast p0, Lveg;

    .line 59
    .line 60
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    return-object p0

    .line 69
    :pswitch_1
    sget-object p0, Labvj;->a:Labvj;

    .line 70
    .line 71
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 72
    .line 73
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 74
    .line 75
    const/16 v0, 0x19

    .line 76
    .line 77
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    if-nez p0, :cond_1

    .line 82
    .line 83
    const-string p0, "45769096"

    .line 84
    .line 85
    sget-object v1, Labvm;->a:Lvfc;

    .line 86
    .line 87
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    :cond_1
    check-cast p0, Lveg;

    .line 92
    .line 93
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 94
    .line 95
    .line 96
    move-result p0

    .line 97
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    return-object p0

    .line 102
    :pswitch_2
    sget-object p0, Labvj;->a:Labvj;

    .line 103
    .line 104
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 105
    .line 106
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 107
    .line 108
    const/16 v2, 0x5e

    .line 109
    .line 110
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    if-nez p0, :cond_2

    .line 115
    .line 116
    const-string p0, "TrainerFeature__result_handling_service_bind_service_timeout_secs"

    .line 117
    .line 118
    sget-object v4, Labvm;->a:Lvfc;

    .line 119
    .line 120
    invoke-virtual {v4, v2, p0, v0, v1}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    :cond_2
    check-cast p0, Lvem;

    .line 125
    .line 126
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 127
    .line 128
    .line 129
    move-result-wide v0

    .line 130
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    return-object p0

    .line 135
    :pswitch_3
    sget-object p0, Labvj;->a:Labvj;

    .line 136
    .line 137
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 138
    .line 139
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 140
    .line 141
    const/16 v0, 0x18

    .line 142
    .line 143
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    if-nez p0, :cond_3

    .line 148
    .line 149
    const-string p0, "TrainerFeature__enable_federated_select"

    .line 150
    .line 151
    sget-object v1, Labvm;->a:Lvfc;

    .line 152
    .line 153
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    :cond_3
    check-cast p0, Lveg;

    .line 158
    .line 159
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 160
    .line 161
    .line 162
    move-result p0

    .line 163
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    return-object p0

    .line 168
    :pswitch_4
    sget-object p0, Labvj;->a:Labvj;

    .line 169
    .line 170
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 171
    .line 172
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 173
    .line 174
    const/16 v0, 0x46

    .line 175
    .line 176
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    if-nez p0, :cond_4

    .line 181
    .line 182
    sget-object p0, Labvm;->a:Lvfc;

    .line 183
    .line 184
    const/4 v1, 0x0

    .line 185
    const-string v2, "TrainerFeature__log_http_client_initialization_latency"

    .line 186
    .line 187
    invoke-virtual {p0, v0, v2, v1}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    :cond_4
    check-cast p0, Lveg;

    .line 192
    .line 193
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 194
    .line 195
    .line 196
    move-result p0

    .line 197
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    return-object p0

    .line 202
    :pswitch_5
    sget-object p0, Labvj;->a:Labvj;

    .line 203
    .line 204
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 205
    .line 206
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 207
    .line 208
    const/16 v0, 0x2d

    .line 209
    .line 210
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object p0

    .line 214
    if-nez p0, :cond_5

    .line 215
    .line 216
    sget-object p0, Labvm;->a:Lvfc;

    .line 217
    .line 218
    const-wide/32 v1, 0xea60

    .line 219
    .line 220
    .line 221
    const-string v4, "TrainerFeature__http_read_timeout_ms"

    .line 222
    .line 223
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    :cond_5
    check-cast p0, Lvem;

    .line 228
    .line 229
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 230
    .line 231
    .line 232
    move-result-wide v0

    .line 233
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    return-object p0

    .line 238
    :pswitch_6
    sget-object p0, Labvj;->a:Labvj;

    .line 239
    .line 240
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 241
    .line 242
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 243
    .line 244
    const/4 v0, 0x4

    .line 245
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    if-nez p0, :cond_6

    .line 250
    .line 251
    sget-object p0, Labvm;->a:Lvfc;

    .line 252
    .line 253
    const-wide/16 v1, 0x3e8

    .line 254
    .line 255
    const-string v4, "TrainerFeature__condition_polling_period_millis"

    .line 256
    .line 257
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    :cond_6
    check-cast p0, Lvem;

    .line 262
    .line 263
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 264
    .line 265
    .line 266
    move-result-wide v0

    .line 267
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 268
    .line 269
    .line 270
    move-result-object p0

    .line 271
    return-object p0

    .line 272
    :pswitch_7
    sget-object p0, Labvj;->a:Labvj;

    .line 273
    .line 274
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 275
    .line 276
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 277
    .line 278
    const/16 v0, 0x39

    .line 279
    .line 280
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object p0

    .line 284
    if-nez p0, :cond_7

    .line 285
    .line 286
    sget-object p0, Labvm;->a:Lvfc;

    .line 287
    .line 288
    const-wide/32 v1, 0x2a300

    .line 289
    .line 290
    .line 291
    const-string v4, "TrainerFeature__inapp_training_max_scheduling_period_secs"

    .line 292
    .line 293
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    :cond_7
    check-cast p0, Lvem;

    .line 298
    .line 299
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 300
    .line 301
    .line 302
    move-result-wide v0

    .line 303
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 304
    .line 305
    .line 306
    move-result-object p0

    .line 307
    return-object p0

    .line 308
    :pswitch_8
    sget-object p0, Labvj;->a:Labvj;

    .line 309
    .line 310
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 311
    .line 312
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 313
    .line 314
    const/16 v0, 0x14

    .line 315
    .line 316
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object p0

    .line 320
    if-nez p0, :cond_8

    .line 321
    .line 322
    const-string p0, "TrainerFeature__enable_brella_invocation"

    .line 323
    .line 324
    sget-object v1, Labvm;->a:Lvfc;

    .line 325
    .line 326
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 327
    .line 328
    .line 329
    move-result-object p0

    .line 330
    :cond_8
    check-cast p0, Lveg;

    .line 331
    .line 332
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 333
    .line 334
    .line 335
    move-result p0

    .line 336
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    return-object p0

    .line 341
    :pswitch_9
    sget-object p0, Labvj;->a:Labvj;

    .line 342
    .line 343
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 344
    .line 345
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 346
    .line 347
    const/16 v0, 0x1b

    .line 348
    .line 349
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    if-nez p0, :cond_9

    .line 354
    .line 355
    const-string p0, "TrainerFeature__enable_private_logger"

    .line 356
    .line 357
    sget-object v1, Labvm;->a:Lvfc;

    .line 358
    .line 359
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    :cond_9
    check-cast p0, Lveg;

    .line 364
    .line 365
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 366
    .line 367
    .line 368
    move-result p0

    .line 369
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 370
    .line 371
    .line 372
    move-result-object p0

    .line 373
    return-object p0

    .line 374
    :pswitch_a
    sget-object p0, Labvj;->a:Labvj;

    .line 375
    .line 376
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 377
    .line 378
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 379
    .line 380
    const/16 v2, 0x3a

    .line 381
    .line 382
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 383
    .line 384
    .line 385
    move-result-object p0

    .line 386
    if-nez p0, :cond_a

    .line 387
    .line 388
    const-string p0, "TrainerFeature__inapp_training_on_trim_memory_interrupt_level"

    .line 389
    .line 390
    sget-object v4, Labvm;->a:Lvfc;

    .line 391
    .line 392
    invoke-virtual {v4, v2, p0, v0, v1}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 393
    .line 394
    .line 395
    move-result-object p0

    .line 396
    :cond_a
    check-cast p0, Lvem;

    .line 397
    .line 398
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 399
    .line 400
    .line 401
    move-result-wide v0

    .line 402
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 403
    .line 404
    .line 405
    move-result-object p0

    .line 406
    return-object p0

    .line 407
    :pswitch_b
    sget-object p0, Labvj;->a:Labvj;

    .line 408
    .line 409
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 410
    .line 411
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 412
    .line 413
    const/16 v0, 0xc

    .line 414
    .line 415
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 416
    .line 417
    .line 418
    move-result-object p0

    .line 419
    if-nez p0, :cond_b

    .line 420
    .line 421
    const-string p0, "TrainerFeature__droid_guard_enabled"

    .line 422
    .line 423
    sget-object v1, Labvm;->a:Lvfc;

    .line 424
    .line 425
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 426
    .line 427
    .line 428
    move-result-object p0

    .line 429
    :cond_b
    check-cast p0, Lveg;

    .line 430
    .line 431
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 432
    .line 433
    .line 434
    move-result p0

    .line 435
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 436
    .line 437
    .line 438
    move-result-object p0

    .line 439
    return-object p0

    .line 440
    :pswitch_c
    sget-object p0, Labvj;->a:Labvj;

    .line 441
    .line 442
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 443
    .line 444
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 445
    .line 446
    const/16 v2, 0x88

    .line 447
    .line 448
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 449
    .line 450
    .line 451
    move-result-object p0

    .line 452
    if-nez p0, :cond_c

    .line 453
    .line 454
    const-string p0, "TrainerFeature__waiting_period_sec_for_cancellation"

    .line 455
    .line 456
    sget-object v4, Labvm;->a:Lvfc;

    .line 457
    .line 458
    invoke-virtual {v4, v2, p0, v0, v1}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    :cond_c
    check-cast p0, Lvem;

    .line 463
    .line 464
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 465
    .line 466
    .line 467
    move-result-wide v0

    .line 468
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 469
    .line 470
    .line 471
    move-result-object p0

    .line 472
    return-object p0

    .line 473
    :pswitch_d
    sget-object p0, Labvj;->a:Labvj;

    .line 474
    .line 475
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 476
    .line 477
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 478
    .line 479
    const/16 v0, 0x28

    .line 480
    .line 481
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 482
    .line 483
    .line 484
    move-result-object p0

    .line 485
    if-nez p0, :cond_d

    .line 486
    .line 487
    sget-object p0, Labvm;->a:Lvfc;

    .line 488
    .line 489
    const-wide/high16 v1, 0x3fe0000000000000L    # 0.5

    .line 490
    .line 491
    const-string v3, "TrainerFeature__http2_estimated_header_compression_ratio"

    .line 492
    .line 493
    invoke-virtual {p0, v0, v3, v1, v2}, Lvfc;->a(ILjava/lang/String;D)Lveu;

    .line 494
    .line 495
    .line 496
    move-result-object p0

    .line 497
    :cond_d
    check-cast p0, Lvek;

    .line 498
    .line 499
    invoke-virtual {p0}, Lvek;->k()D

    .line 500
    .line 501
    .line 502
    move-result-wide v0

    .line 503
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 504
    .line 505
    .line 506
    move-result-object p0

    .line 507
    return-object p0

    .line 508
    :pswitch_e
    sget-object p0, Labvj;->a:Labvj;

    .line 509
    .line 510
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 511
    .line 512
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 513
    .line 514
    const/16 v0, 0x2f

    .line 515
    .line 516
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 517
    .line 518
    .line 519
    move-result-object p0

    .line 520
    if-nez p0, :cond_e

    .line 521
    .line 522
    sget-object p0, Labvm;->a:Lvfc;

    .line 523
    .line 524
    const-wide/32 v1, 0x10000

    .line 525
    .line 526
    .line 527
    const-string v4, "TrainerFeature__http_response_body_chunk_size_bytes"

    .line 528
    .line 529
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 530
    .line 531
    .line 532
    move-result-object p0

    .line 533
    :cond_e
    check-cast p0, Lvem;

    .line 534
    .line 535
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 536
    .line 537
    .line 538
    move-result-wide v0

    .line 539
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 540
    .line 541
    .line 542
    move-result-object p0

    .line 543
    return-object p0

    .line 544
    :pswitch_f
    sget-object p0, Labvj;->a:Labvj;

    .line 545
    .line 546
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 547
    .line 548
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 549
    .line 550
    const/16 v0, 0x50

    .line 551
    .line 552
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 553
    .line 554
    .line 555
    move-result-object p0

    .line 556
    if-nez p0, :cond_f

    .line 557
    .line 558
    sget-object p0, Labvm;->a:Lvfc;

    .line 559
    .line 560
    const-wide/32 v1, 0xa00000

    .line 561
    .line 562
    .line 563
    const-string v4, "TrainerFeature__min_pl_available_space_required_bytes"

    .line 564
    .line 565
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 566
    .line 567
    .line 568
    move-result-object p0

    .line 569
    :cond_f
    check-cast p0, Lvem;

    .line 570
    .line 571
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 572
    .line 573
    .line 574
    move-result-wide v0

    .line 575
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 576
    .line 577
    .line 578
    move-result-object p0

    .line 579
    goto :goto_1

    .line 580
    :pswitch_10
    sget-object p0, Labvj;->a:Labvj;

    .line 581
    .line 582
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 583
    .line 584
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 585
    .line 586
    const/16 v0, 0x4e

    .line 587
    .line 588
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 589
    .line 590
    .line 591
    move-result-object p0

    .line 592
    if-nez p0, :cond_10

    .line 593
    .line 594
    sget-object p0, Labvm;->a:Lvfc;

    .line 595
    .line 596
    const-wide/32 v1, 0x7e900

    .line 597
    .line 598
    .line 599
    const-string v4, "TrainerFeature__max_user_specified_scheduling_interval_sec_for_federated_computation"

    .line 600
    .line 601
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 602
    .line 603
    .line 604
    move-result-object p0

    .line 605
    :cond_10
    check-cast p0, Lvem;

    .line 606
    .line 607
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 608
    .line 609
    .line 610
    move-result-wide v0

    .line 611
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 612
    .line 613
    .line 614
    move-result-object p0

    .line 615
    goto :goto_1

    .line 616
    :pswitch_11
    sget-object p0, Labvf;->a:Labvf;

    .line 617
    .line 618
    iget-object p0, p0, Labvf;->b:Labvg;

    .line 619
    .line 620
    sget-object p0, Labvg;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 621
    .line 622
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 623
    .line 624
    .line 625
    move-result-object p0

    .line 626
    if-nez p0, :cond_11

    .line 627
    .line 628
    const-string p0, "DiagnosisFeature__clearcut_counters_default_alias"

    .line 629
    .line 630
    sget-object v4, Labvg;->a:Lvfc;

    .line 631
    .line 632
    invoke-virtual {v4, v2, p0, v0, v1}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 633
    .line 634
    .line 635
    move-result-object p0

    .line 636
    :cond_11
    check-cast p0, Lvem;

    .line 637
    .line 638
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 639
    .line 640
    .line 641
    move-result-wide v0

    .line 642
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 643
    .line 644
    .line 645
    move-result-object p0

    .line 646
    goto :goto_1

    .line 647
    :pswitch_12
    sget-object p0, Labvj;->a:Labvj;

    .line 648
    .line 649
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 650
    .line 651
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 652
    .line 653
    const/16 v0, 0x6e

    .line 654
    .line 655
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 656
    .line 657
    .line 658
    move-result-object p0

    .line 659
    if-nez p0, :cond_12

    .line 660
    .line 661
    sget-object p0, Labvm;->a:Lvfc;

    .line 662
    .line 663
    const-wide/16 v1, 0x2

    .line 664
    .line 665
    const-string v4, "TrainerFeature__thermal_status_to_throttle"

    .line 666
    .line 667
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 668
    .line 669
    .line 670
    move-result-object p0

    .line 671
    :cond_12
    check-cast p0, Lvem;

    .line 672
    .line 673
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 674
    .line 675
    .line 676
    move-result-wide v0

    .line 677
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 678
    .line 679
    .line 680
    move-result-object p0

    .line 681
    goto :goto_1

    .line 682
    :cond_13
    :goto_0
    check-cast p0, Lvem;

    .line 683
    .line 684
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 685
    .line 686
    .line 687
    move-result-wide v0

    .line 688
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 689
    .line 690
    .line 691
    move-result-object p0

    .line 692
    :goto_1
    return-object p0

    .line 693
    :pswitch_data_0
    .packed-switch 0x0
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
