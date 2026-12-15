.class public final synthetic Lluq;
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
    iput p1, p0, Lluq;->$cid:I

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
    iget p0, p0, Lluq;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    sget-object p0, Labvj;->a:Labvj;

    .line 10
    .line 11
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 12
    .line 13
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 14
    .line 15
    const/16 v0, 0x67

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-nez p0, :cond_14

    .line 22
    .line 23
    sget-object p0, Labvm;->a:Lvfc;

    .line 24
    .line 25
    const/16 v0, 0x67

    .line 26
    .line 27
    const-string v3, "TrainerFeature__support_local_computation_with_multiple_inputs"

    .line 28
    .line 29
    invoke-virtual {p0, v0, v3, v1}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto/16 :goto_0

    .line 34
    .line 35
    :pswitch_0
    sget-object p0, Labvj;->a:Labvj;

    .line 36
    .line 37
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 38
    .line 39
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 40
    .line 41
    const/16 v0, 0x3e

    .line 42
    .line 43
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    if-nez p0, :cond_0

    .line 48
    .line 49
    const-string p0, "45872548"

    .line 50
    .line 51
    sget-object v3, Labvm;->a:Lvfc;

    .line 52
    .line 53
    invoke-virtual {v3, v0, p0, v1}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    :cond_0
    check-cast p0, Lveg;

    .line 58
    .line 59
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    return-object p0

    .line 68
    :pswitch_1
    sget-object p0, Labvj;->a:Labvj;

    .line 69
    .line 70
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 71
    .line 72
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 73
    .line 74
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    if-nez p0, :cond_1

    .line 79
    .line 80
    const-string p0, "TrainerFeature__allow_attestation_client_override"

    .line 81
    .line 82
    sget-object v3, Labvm;->a:Lvfc;

    .line 83
    .line 84
    invoke-virtual {v3, v1, p0, v0}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    :cond_1
    check-cast p0, Lveg;

    .line 89
    .line 90
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    return-object p0

    .line 99
    :pswitch_2
    sget-object p0, Labvj;->a:Labvj;

    .line 100
    .line 101
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 102
    .line 103
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 104
    .line 105
    const/16 v0, 0x3b

    .line 106
    .line 107
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    if-nez p0, :cond_2

    .line 112
    .line 113
    sget-object p0, Labvm;->a:Lvfc;

    .line 114
    .line 115
    const-wide/16 v3, 0x0

    .line 116
    .line 117
    const-string v1, "TrainerFeature__inapp_training_override_deadline_ms_for_testing"

    .line 118
    .line 119
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    :cond_2
    check-cast p0, Lvem;

    .line 124
    .line 125
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 126
    .line 127
    .line 128
    move-result-wide v0

    .line 129
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0

    .line 134
    :pswitch_3
    sget-object p0, Labvj;->a:Labvj;

    .line 135
    .line 136
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 137
    .line 138
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 139
    .line 140
    const/16 v0, 0x25

    .line 141
    .line 142
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    if-nez p0, :cond_3

    .line 147
    .line 148
    sget-object p0, Labvm;->a:Lvfc;

    .line 149
    .line 150
    const-wide/16 v3, 0x3840

    .line 151
    .line 152
    const-string v1, "TrainerFeature__federated_training_permanent_errors_retry_delay_secs"

    .line 153
    .line 154
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    :cond_3
    check-cast p0, Lvem;

    .line 159
    .line 160
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 161
    .line 162
    .line 163
    move-result-wide v0

    .line 164
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    return-object p0

    .line 169
    :pswitch_4
    sget-object p0, Labvf;->a:Labvf;

    .line 170
    .line 171
    iget-object p0, p0, Labvf;->b:Labvg;

    .line 172
    .line 173
    sget-object p0, Labvg;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 174
    .line 175
    const/16 v1, 0x9

    .line 176
    .line 177
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    if-nez p0, :cond_4

    .line 182
    .line 183
    const-string p0, "DiagnosisFeature__production_diag_enabled"

    .line 184
    .line 185
    sget-object v3, Labvg;->a:Lvfc;

    .line 186
    .line 187
    invoke-virtual {v3, v1, p0, v0}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    :cond_4
    check-cast p0, Lveg;

    .line 192
    .line 193
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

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
    const/16 v0, 0x74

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
    const-string p0, ""

    .line 217
    .line 218
    sget-object v1, Labvm;->a:Lvfc;

    .line 219
    .line 220
    const-string v2, "TrainerFeature__training_min_battery_level_override_allowlist"

    .line 221
    .line 222
    invoke-virtual {v1, v0, v2, p0}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    :cond_5
    check-cast p0, Lveu;

    .line 227
    .line 228
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object p0

    .line 232
    check-cast p0, Ljava/lang/String;

    .line 233
    .line 234
    return-object p0

    .line 235
    :pswitch_6
    sget-object p0, Labvj;->a:Labvj;

    .line 236
    .line 237
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 238
    .line 239
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 240
    .line 241
    const/16 v0, 0x43

    .line 242
    .line 243
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    if-nez p0, :cond_6

    .line 248
    .line 249
    const-string p0, "45798610"

    .line 250
    .line 251
    sget-object v3, Labvm;->a:Lvfc;

    .line 252
    .line 253
    invoke-virtual {v3, v0, p0, v1}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    :cond_6
    check-cast p0, Lveg;

    .line 258
    .line 259
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 260
    .line 261
    .line 262
    move-result p0

    .line 263
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 264
    .line 265
    .line 266
    move-result-object p0

    .line 267
    return-object p0

    .line 268
    :pswitch_7
    sget-object p0, Labvf;->a:Labvf;

    .line 269
    .line 270
    iget-object p0, p0, Labvf;->b:Labvg;

    .line 271
    .line 272
    sget-object p0, Labvg;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 273
    .line 274
    const/4 v0, 0x3

    .line 275
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    if-nez p0, :cond_7

    .line 280
    .line 281
    const-string p0, "DiagnosisFeature__clearcut_log_to_file_enabled_for_test"

    .line 282
    .line 283
    sget-object v3, Labvg;->a:Lvfc;

    .line 284
    .line 285
    invoke-virtual {v3, v0, p0, v1}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    :cond_7
    check-cast p0, Lveg;

    .line 290
    .line 291
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 292
    .line 293
    .line 294
    move-result p0

    .line 295
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    return-object p0

    .line 300
    :pswitch_8
    sget-object p0, Labvj;->a:Labvj;

    .line 301
    .line 302
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 303
    .line 304
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 305
    .line 306
    const/16 v0, 0x4d

    .line 307
    .line 308
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    if-nez p0, :cond_8

    .line 313
    .line 314
    sget-object p0, Labvm;->a:Lvfc;

    .line 315
    .line 316
    const-wide/32 v3, 0x7e900

    .line 317
    .line 318
    .line 319
    const-string v1, "TrainerFeature__max_scheduling_interval_sec_for_local_computation"

    .line 320
    .line 321
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    :cond_8
    check-cast p0, Lvem;

    .line 326
    .line 327
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 328
    .line 329
    .line 330
    move-result-wide v0

    .line 331
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    return-object p0

    .line 336
    :pswitch_9
    sget-object p0, Labvj;->a:Labvj;

    .line 337
    .line 338
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 339
    .line 340
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 341
    .line 342
    const/16 v0, 0x4c

    .line 343
    .line 344
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object p0

    .line 348
    if-nez p0, :cond_9

    .line 349
    .line 350
    sget-object p0, Labvm;->a:Lvfc;

    .line 351
    .line 352
    const-wide/32 v3, 0x500000

    .line 353
    .line 354
    .line 355
    const-string v1, "TrainerFeature__max_resource_cache_size_bytes"

    .line 356
    .line 357
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 358
    .line 359
    .line 360
    move-result-object p0

    .line 361
    :cond_9
    check-cast p0, Lvem;

    .line 362
    .line 363
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 364
    .line 365
    .line 366
    move-result-wide v0

    .line 367
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    return-object p0

    .line 372
    :pswitch_a
    sget-object p0, Labvj;->a:Labvj;

    .line 373
    .line 374
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 375
    .line 376
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 377
    .line 378
    const/16 v0, 0x26

    .line 379
    .line 380
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object p0

    .line 384
    if-nez p0, :cond_a

    .line 385
    .line 386
    sget-object p0, Labvm;->a:Lvfc;

    .line 387
    .line 388
    const-wide v1, 0x3fc999999999999aL    # 0.2

    .line 389
    .line 390
    .line 391
    .line 392
    .line 393
    const-string v3, "TrainerFeature__federated_training_transient_errors_retry_delay_jitter_percent"

    .line 394
    .line 395
    invoke-virtual {p0, v0, v3, v1, v2}, Lvfc;->a(ILjava/lang/String;D)Lveu;

    .line 396
    .line 397
    .line 398
    move-result-object p0

    .line 399
    :cond_a
    check-cast p0, Lvek;

    .line 400
    .line 401
    invoke-virtual {p0}, Lvek;->k()D

    .line 402
    .line 403
    .line 404
    move-result-wide v0

    .line 405
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 406
    .line 407
    .line 408
    move-result-object p0

    .line 409
    return-object p0

    .line 410
    :pswitch_b
    sget-object p0, Labvj;->a:Labvj;

    .line 411
    .line 412
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 413
    .line 414
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 415
    .line 416
    const/16 v0, 0x4a

    .line 417
    .line 418
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 419
    .line 420
    .line 421
    move-result-object p0

    .line 422
    if-nez p0, :cond_b

    .line 423
    .line 424
    sget-object p0, Labvm;->a:Lvfc;

    .line 425
    .line 426
    const-wide/16 v3, 0x2000

    .line 427
    .line 428
    const-string v1, "TrainerFeature__max_context_data_in_training_api_size_bytes"

    .line 429
    .line 430
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 431
    .line 432
    .line 433
    move-result-object p0

    .line 434
    :cond_b
    check-cast p0, Lvem;

    .line 435
    .line 436
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 437
    .line 438
    .line 439
    move-result-wide v0

    .line 440
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 441
    .line 442
    .line 443
    move-result-object p0

    .line 444
    return-object p0

    .line 445
    :pswitch_c
    sget-object p0, Labvj;->a:Labvj;

    .line 446
    .line 447
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 448
    .line 449
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 450
    .line 451
    const/16 v1, 0x1e

    .line 452
    .line 453
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 454
    .line 455
    .line 456
    move-result-object p0

    .line 457
    if-nez p0, :cond_c

    .line 458
    .line 459
    const-string p0, "TrainerFeature__enable_resumable_local_computation_tasks"

    .line 460
    .line 461
    sget-object v3, Labvm;->a:Lvfc;

    .line 462
    .line 463
    invoke-virtual {v3, v1, p0, v0}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 464
    .line 465
    .line 466
    move-result-object p0

    .line 467
    :cond_c
    check-cast p0, Lveg;

    .line 468
    .line 469
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 470
    .line 471
    .line 472
    move-result p0

    .line 473
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 474
    .line 475
    .line 476
    move-result-object p0

    .line 477
    return-object p0

    .line 478
    :pswitch_d
    sget-object p0, Labvj;->a:Labvj;

    .line 479
    .line 480
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 481
    .line 482
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 483
    .line 484
    const/16 v0, 0x38

    .line 485
    .line 486
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 487
    .line 488
    .line 489
    move-result-object p0

    .line 490
    if-nez p0, :cond_d

    .line 491
    .line 492
    sget-object p0, Labvm;->a:Lvfc;

    .line 493
    .line 494
    const-wide/16 v3, 0x384

    .line 495
    .line 496
    const-string v1, "TrainerFeature__inapp_training_failed_run_retry_period_secs"

    .line 497
    .line 498
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 499
    .line 500
    .line 501
    move-result-object p0

    .line 502
    :cond_d
    check-cast p0, Lvem;

    .line 503
    .line 504
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 505
    .line 506
    .line 507
    move-result-wide v0

    .line 508
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 509
    .line 510
    .line 511
    move-result-object p0

    .line 512
    return-object p0

    .line 513
    :pswitch_e
    sget-object p0, Labvj;->a:Labvj;

    .line 514
    .line 515
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 516
    .line 517
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 518
    .line 519
    const/16 v0, 0xa

    .line 520
    .line 521
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 522
    .line 523
    .line 524
    move-result-object p0

    .line 525
    if-nez p0, :cond_e

    .line 526
    .line 527
    sget-object p0, Labvm;->a:Lvfc;

    .line 528
    .line 529
    const-wide/16 v3, 0x3c

    .line 530
    .line 531
    const-string v1, "TrainerFeature__default_interval_for_resumption_task_sec"

    .line 532
    .line 533
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 534
    .line 535
    .line 536
    move-result-object p0

    .line 537
    :cond_e
    check-cast p0, Lvem;

    .line 538
    .line 539
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 540
    .line 541
    .line 542
    move-result-wide v0

    .line 543
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 544
    .line 545
    .line 546
    move-result-object p0

    .line 547
    return-object p0

    .line 548
    :pswitch_f
    sget-object p0, Labvj;->a:Labvj;

    .line 549
    .line 550
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 551
    .line 552
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 553
    .line 554
    const/16 v0, 0x56

    .line 555
    .line 556
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 557
    .line 558
    .line 559
    move-result-object p0

    .line 560
    if-nez p0, :cond_f

    .line 561
    .line 562
    sget-object p0, Labvm;->a:Lvfc;

    .line 563
    .line 564
    const-wide/16 v3, 0x1f

    .line 565
    .line 566
    const-string v1, "TrainerFeature__opstats_ttl_days"

    .line 567
    .line 568
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 569
    .line 570
    .line 571
    move-result-object p0

    .line 572
    :cond_f
    check-cast p0, Lvem;

    .line 573
    .line 574
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 575
    .line 576
    .line 577
    move-result-wide v0

    .line 578
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 579
    .line 580
    .line 581
    move-result-object p0

    .line 582
    return-object p0

    .line 583
    :pswitch_10
    sget-object p0, Labvj;->a:Labvj;

    .line 584
    .line 585
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 586
    .line 587
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 588
    .line 589
    const/16 v1, 0x49

    .line 590
    .line 591
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 592
    .line 593
    .line 594
    move-result-object p0

    .line 595
    if-nez p0, :cond_10

    .line 596
    .line 597
    const-string p0, "TrainerFeature__log_system_memory_counters"

    .line 598
    .line 599
    sget-object v3, Labvm;->a:Lvfc;

    .line 600
    .line 601
    invoke-virtual {v3, v1, p0, v0}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 602
    .line 603
    .line 604
    move-result-object p0

    .line 605
    :cond_10
    check-cast p0, Lveg;

    .line 606
    .line 607
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 608
    .line 609
    .line 610
    move-result p0

    .line 611
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 612
    .line 613
    .line 614
    move-result-object p0

    .line 615
    goto :goto_1

    .line 616
    :pswitch_11
    sget-object p0, Labvj;->a:Labvj;

    .line 617
    .line 618
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 619
    .line 620
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 621
    .line 622
    const/16 v0, 0x5f

    .line 623
    .line 624
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 625
    .line 626
    .line 627
    move-result-object p0

    .line 628
    if-nez p0, :cond_11

    .line 629
    .line 630
    sget-object p0, Labvm;->a:Lvfc;

    .line 631
    .line 632
    const-wide/16 v3, 0x249

    .line 633
    .line 634
    const-string v1, "TrainerFeature__result_handling_service_callback_timeout_secs"

    .line 635
    .line 636
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 637
    .line 638
    .line 639
    move-result-object p0

    .line 640
    :cond_11
    check-cast p0, Lvem;

    .line 641
    .line 642
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 643
    .line 644
    .line 645
    move-result-wide v0

    .line 646
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 647
    .line 648
    .line 649
    move-result-object p0

    .line 650
    goto :goto_1

    .line 651
    :pswitch_12
    sget-object p0, Labvj;->a:Labvj;

    .line 652
    .line 653
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 654
    .line 655
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 656
    .line 657
    const/16 v0, 0x7b

    .line 658
    .line 659
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 660
    .line 661
    .line 662
    move-result-object p0

    .line 663
    if-nez p0, :cond_12

    .line 664
    .line 665
    const-string p0, ""

    .line 666
    .line 667
    sget-object v1, Labvm;->a:Lvfc;

    .line 668
    .line 669
    const-string v2, "TrainerFeature__training_service_use_bind_waive_priority_flag_whitelist"

    .line 670
    .line 671
    invoke-virtual {v1, v0, v2, p0}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 672
    .line 673
    .line 674
    move-result-object p0

    .line 675
    :cond_12
    check-cast p0, Lveu;

    .line 676
    .line 677
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 678
    .line 679
    .line 680
    move-result-object p0

    .line 681
    check-cast p0, Ljava/lang/String;

    .line 682
    .line 683
    goto :goto_1

    .line 684
    :pswitch_13
    sget-object p0, Labvj;->a:Labvj;

    .line 685
    .line 686
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 687
    .line 688
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 689
    .line 690
    const/16 v0, 0x6a

    .line 691
    .line 692
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 693
    .line 694
    .line 695
    move-result-object p0

    .line 696
    if-nez p0, :cond_13

    .line 697
    .line 698
    sget-object p0, Labvm;->a:Lvfc;

    .line 699
    .line 700
    const-wide/16 v3, 0x2710

    .line 701
    .line 702
    const-string v1, "TrainerFeature__tf_execution_teardown_grace_period_millis"

    .line 703
    .line 704
    invoke-virtual {p0, v0, v1, v3, v4}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 705
    .line 706
    .line 707
    move-result-object p0

    .line 708
    :cond_13
    check-cast p0, Lvem;

    .line 709
    .line 710
    invoke-virtual {p0, v2}, Lvem;->k(Landroid/content/Context;)J

    .line 711
    .line 712
    .line 713
    move-result-wide v0

    .line 714
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 715
    .line 716
    .line 717
    move-result-object p0

    .line 718
    goto :goto_1

    .line 719
    :cond_14
    :goto_0
    check-cast p0, Lveg;

    .line 720
    .line 721
    invoke-virtual {p0, v2}, Lveg;->l(Landroid/content/Context;)Z

    .line 722
    .line 723
    .line 724
    move-result p0

    .line 725
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 726
    .line 727
    .line 728
    move-result-object p0

    .line 729
    :goto_1
    return-object p0

    .line 730
    nop

    .line 731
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
