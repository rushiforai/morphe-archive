.class public final synthetic Llum;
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
    iput p1, p0, Llum;->$cid:I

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
    iget p0, p0, Llum;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    const-string v1, ""

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x0

    .line 8
    packed-switch p0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    sget-object p0, Labvj;->a:Labvj;

    .line 12
    .line 13
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 14
    .line 15
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 16
    .line 17
    const/16 v0, 0x32

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    if-nez p0, :cond_14

    .line 24
    .line 25
    sget-object p0, Labvm;->a:Lvfc;

    .line 26
    .line 27
    const/16 v0, 0x32

    .line 28
    .line 29
    const-string v2, "TrainerFeature__idle_constraint_scheduling_override_allowlist"

    .line 30
    .line 31
    invoke-virtual {p0, v0, v2, v1}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto/16 :goto_0

    .line 36
    .line 37
    :pswitch_0
    sget-object p0, Labvj;->a:Labvj;

    .line 38
    .line 39
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 40
    .line 41
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 42
    .line 43
    const/16 v0, 0x69

    .line 44
    .line 45
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    if-nez p0, :cond_0

    .line 50
    .line 51
    sget-object p0, Labvm;->a:Lvfc;

    .line 52
    .line 53
    const-wide/16 v1, 0x2710

    .line 54
    .line 55
    const-string v4, "TrainerFeature__tf_execution_teardown_extended_period_millis"

    .line 56
    .line 57
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    :cond_0
    check-cast p0, Lvem;

    .line 62
    .line 63
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 64
    .line 65
    .line 66
    move-result-wide v0

    .line 67
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    return-object p0

    .line 72
    :pswitch_1
    sget-object p0, Labvj;->a:Labvj;

    .line 73
    .line 74
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 75
    .line 76
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 77
    .line 78
    const/16 v0, 0x31

    .line 79
    .line 80
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    if-nez p0, :cond_1

    .line 85
    .line 86
    const-string p0, "TrainerFeature__http_use_cronet"

    .line 87
    .line 88
    sget-object v1, Labvm;->a:Lvfc;

    .line 89
    .line 90
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    :cond_1
    check-cast p0, Lveg;

    .line 95
    .line 96
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    return-object p0

    .line 105
    :pswitch_2
    sget-object p0, Labvf;->a:Labvf;

    .line 106
    .line 107
    iget-object p0, p0, Labvf;->b:Labvg;

    .line 108
    .line 109
    sget-object p0, Labvg;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 110
    .line 111
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    if-nez p0, :cond_2

    .line 116
    .line 117
    const-string p0, "EXAMPLE_STORE_ERROR_COUNT,TRAINING_SYSTEM_LOW_MEM_STATE,TRAINING_PROCESS_MEM_IMPORTANCE_STATE,TRAINING_PROCESS_MEM_LRU_STATE,SCHEDULER_SKEW_SECONDS,OPSTATS_DB_SIZE_BYTES,OPSTATS_DB_NUM_ENTRIES,OPSTATS_NUM_PRUNED_ENTRIES,OPSTATS_OLDEST_PRUNED_ENTRY_TENURE_HOURS"

    .line 118
    .line 119
    sget-object v0, Labvg;->a:Lvfc;

    .line 120
    .line 121
    const-string v1, "DiagnosisFeature__clearcut_counters_alias_opt_out"

    .line 122
    .line 123
    invoke-virtual {v0, v2, v1, p0}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    :cond_2
    check-cast p0, Lveu;

    .line 128
    .line 129
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    check-cast p0, Ljava/lang/String;

    .line 134
    .line 135
    return-object p0

    .line 136
    :pswitch_3
    sget-object p0, Labvj;->a:Labvj;

    .line 137
    .line 138
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 139
    .line 140
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 141
    .line 142
    const/16 v0, 0x5d

    .line 143
    .line 144
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    if-nez p0, :cond_3

    .line 149
    .line 150
    const-string p0, "TrainerFeature__resource_cache_initialization_error_is_fatal"

    .line 151
    .line 152
    sget-object v1, Labvm;->a:Lvfc;

    .line 153
    .line 154
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 155
    .line 156
    .line 157
    move-result-object p0

    .line 158
    :cond_3
    check-cast p0, Lveg;

    .line 159
    .line 160
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 161
    .line 162
    .line 163
    move-result p0

    .line 164
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    return-object p0

    .line 169
    :pswitch_4
    sget-object p0, Labvj;->a:Labvj;

    .line 170
    .line 171
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 172
    .line 173
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 174
    .line 175
    const/16 v0, 0x76

    .line 176
    .line 177
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object p0

    .line 181
    if-nez p0, :cond_4

    .line 182
    .line 183
    const-string p0, "TrainerFeature__training_service_use_bind_allow_oom_management_flag_whitelist"

    .line 184
    .line 185
    sget-object v2, Labvm;->a:Lvfc;

    .line 186
    .line 187
    invoke-virtual {v2, v0, p0, v1}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    :cond_4
    check-cast p0, Lveu;

    .line 192
    .line 193
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    check-cast p0, Ljava/lang/String;

    .line 198
    .line 199
    return-object p0

    .line 200
    :pswitch_5
    sget-object p0, Labvj;->a:Labvj;

    .line 201
    .line 202
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 203
    .line 204
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 205
    .line 206
    const/16 v0, 0x34

    .line 207
    .line 208
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    if-nez p0, :cond_5

    .line 213
    .line 214
    const-string p0, "TrainerFeature__inapp_training_blacklist"

    .line 215
    .line 216
    sget-object v2, Labvm;->a:Lvfc;

    .line 217
    .line 218
    invoke-virtual {v2, v0, p0, v1}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 219
    .line 220
    .line 221
    move-result-object p0

    .line 222
    :cond_5
    check-cast p0, Lveu;

    .line 223
    .line 224
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    check-cast p0, Ljava/lang/String;

    .line 229
    .line 230
    return-object p0

    .line 231
    :pswitch_6
    sget-object p0, Labvj;->a:Labvj;

    .line 232
    .line 233
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 234
    .line 235
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 236
    .line 237
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    if-nez p0, :cond_6

    .line 242
    .line 243
    sget-object p0, Labvm;->a:Lvfc;

    .line 244
    .line 245
    const-wide/16 v1, 0x0

    .line 246
    .line 247
    const-string v4, "TrainerFeature__app_hosted_example_store_chunk_size"

    .line 248
    .line 249
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    :cond_6
    check-cast p0, Lvem;

    .line 254
    .line 255
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 256
    .line 257
    .line 258
    move-result-wide v0

    .line 259
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 260
    .line 261
    .line 262
    move-result-object p0

    .line 263
    return-object p0

    .line 264
    :pswitch_7
    sget-object p0, Labvj;->a:Labvj;

    .line 265
    .line 266
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 267
    .line 268
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 269
    .line 270
    const/16 v0, 0x21

    .line 271
    .line 272
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    move-result-object p0

    .line 276
    if-nez p0, :cond_7

    .line 277
    .line 278
    const-string p0, "TrainerFeature__ensure_dynamic_tensors_are_released"

    .line 279
    .line 280
    sget-object v1, Labvm;->a:Lvfc;

    .line 281
    .line 282
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    :cond_7
    check-cast p0, Lveg;

    .line 287
    .line 288
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 289
    .line 290
    .line 291
    move-result p0

    .line 292
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    return-object p0

    .line 297
    :pswitch_8
    sget-object p0, Labvj;->a:Labvj;

    .line 298
    .line 299
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 300
    .line 301
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 302
    .line 303
    const/16 v0, 0x41

    .line 304
    .line 305
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 306
    .line 307
    .line 308
    move-result-object p0

    .line 309
    if-nez p0, :cond_8

    .line 310
    .line 311
    const-string p0, "*"

    .line 312
    .line 313
    sget-object v1, Labvm;->a:Lvfc;

    .line 314
    .line 315
    const-string v2, "TrainerFeature__lightweight_client_report_wire_format_allowlist"

    .line 316
    .line 317
    invoke-virtual {v1, v0, v2, p0}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    :cond_8
    check-cast p0, Lveu;

    .line 322
    .line 323
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 324
    .line 325
    .line 326
    move-result-object p0

    .line 327
    check-cast p0, Ljava/lang/String;

    .line 328
    .line 329
    return-object p0

    .line 330
    :pswitch_9
    sget-object p0, Labvj;->a:Labvj;

    .line 331
    .line 332
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 333
    .line 334
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 335
    .line 336
    const/16 v0, 0x1c

    .line 337
    .line 338
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object p0

    .line 342
    if-nez p0, :cond_9

    .line 343
    .line 344
    const-string p0, "45863897"

    .line 345
    .line 346
    sget-object v1, Labvm;->a:Lvfc;

    .line 347
    .line 348
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 349
    .line 350
    .line 351
    move-result-object p0

    .line 352
    :cond_9
    check-cast p0, Lveg;

    .line 353
    .line 354
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 355
    .line 356
    .line 357
    move-result p0

    .line 358
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    return-object p0

    .line 363
    :pswitch_a
    sget-object p0, Labvj;->a:Labvj;

    .line 364
    .line 365
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 366
    .line 367
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 368
    .line 369
    const/16 v0, 0x42

    .line 370
    .line 371
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 372
    .line 373
    .line 374
    move-result-object p0

    .line 375
    if-nez p0, :cond_a

    .line 376
    .line 377
    sget-object p0, Labvm;->a:Lvfc;

    .line 378
    .line 379
    const-wide v1, 0x3fc999999999999aL    # 0.2

    .line 380
    .line 381
    .line 382
    .line 383
    .line 384
    const-string v3, "45798609"

    .line 385
    .line 386
    invoke-virtual {p0, v0, v3, v1, v2}, Lvfc;->a(ILjava/lang/String;D)Lveu;

    .line 387
    .line 388
    .line 389
    move-result-object p0

    .line 390
    :cond_a
    check-cast p0, Lvek;

    .line 391
    .line 392
    invoke-virtual {p0}, Lvek;->k()D

    .line 393
    .line 394
    .line 395
    move-result-wide v0

    .line 396
    invoke-static {v0, v1}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 397
    .line 398
    .line 399
    move-result-object p0

    .line 400
    return-object p0

    .line 401
    :pswitch_b
    sget-object p0, Labvj;->a:Labvj;

    .line 402
    .line 403
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 404
    .line 405
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 406
    .line 407
    const/16 v0, 0x2e

    .line 408
    .line 409
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object p0

    .line 413
    if-nez p0, :cond_b

    .line 414
    .line 415
    sget-object p0, Labvm;->a:Lvfc;

    .line 416
    .line 417
    const-wide/32 v1, 0x10000

    .line 418
    .line 419
    .line 420
    const-string v4, "TrainerFeature__http_request_body_chunk_size_bytes"

    .line 421
    .line 422
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 423
    .line 424
    .line 425
    move-result-object p0

    .line 426
    :cond_b
    check-cast p0, Lvem;

    .line 427
    .line 428
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 429
    .line 430
    .line 431
    move-result-wide v0

    .line 432
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 433
    .line 434
    .line 435
    move-result-object p0

    .line 436
    return-object p0

    .line 437
    :pswitch_c
    sget-object p0, Labvj;->a:Labvj;

    .line 438
    .line 439
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 440
    .line 441
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 442
    .line 443
    const/16 v0, 0x82

    .line 444
    .line 445
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    move-result-object p0

    .line 449
    if-nez p0, :cond_c

    .line 450
    .line 451
    const-string p0, "45856788"

    .line 452
    .line 453
    sget-object v1, Labvm;->a:Lvfc;

    .line 454
    .line 455
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 456
    .line 457
    .line 458
    move-result-object p0

    .line 459
    :cond_c
    check-cast p0, Lveg;

    .line 460
    .line 461
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 462
    .line 463
    .line 464
    move-result p0

    .line 465
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 466
    .line 467
    .line 468
    move-result-object p0

    .line 469
    return-object p0

    .line 470
    :pswitch_d
    sget-object p0, Labvj;->a:Labvj;

    .line 471
    .line 472
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 473
    .line 474
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 475
    .line 476
    const/16 v1, 0x20

    .line 477
    .line 478
    invoke-virtual {p0, v1}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 479
    .line 480
    .line 481
    move-result-object p0

    .line 482
    if-nez p0, :cond_d

    .line 483
    .line 484
    const-string p0, "TrainerFeature__enable_willow_secure_aggregation"

    .line 485
    .line 486
    sget-object v2, Labvm;->a:Lvfc;

    .line 487
    .line 488
    invoke-virtual {v2, v1, p0, v0}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 489
    .line 490
    .line 491
    move-result-object p0

    .line 492
    :cond_d
    check-cast p0, Lveg;

    .line 493
    .line 494
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 495
    .line 496
    .line 497
    move-result p0

    .line 498
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 499
    .line 500
    .line 501
    move-result-object p0

    .line 502
    return-object p0

    .line 503
    :pswitch_e
    sget-object p0, Labvj;->a:Labvj;

    .line 504
    .line 505
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 506
    .line 507
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 508
    .line 509
    const/16 v0, 0x2c

    .line 510
    .line 511
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 512
    .line 513
    .line 514
    move-result-object p0

    .line 515
    if-nez p0, :cond_e

    .line 516
    .line 517
    sget-object p0, Labvm;->a:Lvfc;

    .line 518
    .line 519
    const-wide/16 v1, 0x3

    .line 520
    .line 521
    const-string v4, "TrainerFeature__http_max_concurrent_requests"

    .line 522
    .line 523
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 524
    .line 525
    .line 526
    move-result-object p0

    .line 527
    :cond_e
    check-cast p0, Lvem;

    .line 528
    .line 529
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 530
    .line 531
    .line 532
    move-result-wide v0

    .line 533
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 534
    .line 535
    .line 536
    move-result-object p0

    .line 537
    return-object p0

    .line 538
    :pswitch_f
    sget-object p0, Labvj;->a:Labvj;

    .line 539
    .line 540
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 541
    .line 542
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 543
    .line 544
    const/16 v0, 0x4f

    .line 545
    .line 546
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 547
    .line 548
    .line 549
    move-result-object p0

    .line 550
    if-nez p0, :cond_f

    .line 551
    .line 552
    sget-object p0, Labvm;->a:Lvfc;

    .line 553
    .line 554
    const-wide/32 v1, 0xa00000

    .line 555
    .line 556
    .line 557
    const-string v4, "TrainerFeature__min_fl_available_space_required_bytes"

    .line 558
    .line 559
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 560
    .line 561
    .line 562
    move-result-object p0

    .line 563
    :cond_f
    check-cast p0, Lvem;

    .line 564
    .line 565
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 566
    .line 567
    .line 568
    move-result-wide v0

    .line 569
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 570
    .line 571
    .line 572
    move-result-object p0

    .line 573
    return-object p0

    .line 574
    :pswitch_10
    sget-object p0, Labvj;->a:Labvj;

    .line 575
    .line 576
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 577
    .line 578
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 579
    .line 580
    const/16 v0, 0x64

    .line 581
    .line 582
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 583
    .line 584
    .line 585
    move-result-object p0

    .line 586
    if-nez p0, :cond_10

    .line 587
    .line 588
    const-string p0, "TrainerFeature__signal_task_completion_from_main_process_allowlist"

    .line 589
    .line 590
    sget-object v2, Labvm;->a:Lvfc;

    .line 591
    .line 592
    invoke-virtual {v2, v0, p0, v1}, Lvfc;->c(ILjava/lang/String;Ljava/lang/String;)Lveu;

    .line 593
    .line 594
    .line 595
    move-result-object p0

    .line 596
    :cond_10
    check-cast p0, Lveu;

    .line 597
    .line 598
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 599
    .line 600
    .line 601
    move-result-object p0

    .line 602
    check-cast p0, Ljava/lang/String;

    .line 603
    .line 604
    goto :goto_1

    .line 605
    :pswitch_11
    sget-object p0, Labvj;->a:Labvj;

    .line 606
    .line 607
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 608
    .line 609
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 610
    .line 611
    const/16 v0, 0x54

    .line 612
    .line 613
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 614
    .line 615
    .line 616
    move-result-object p0

    .line 617
    if-nez p0, :cond_11

    .line 618
    .line 619
    sget-object p0, Labvm;->a:Lvfc;

    .line 620
    .line 621
    const-wide/16 v1, 0x2

    .line 622
    .line 623
    const-string v4, "TrainerFeature__num_threads_for_tflite"

    .line 624
    .line 625
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 626
    .line 627
    .line 628
    move-result-object p0

    .line 629
    :cond_11
    check-cast p0, Lvem;

    .line 630
    .line 631
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 632
    .line 633
    .line 634
    move-result-wide v0

    .line 635
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 636
    .line 637
    .line 638
    move-result-object p0

    .line 639
    goto :goto_1

    .line 640
    :pswitch_12
    sget-object p0, Labvf;->a:Labvf;

    .line 641
    .line 642
    iget-object p0, p0, Labvf;->b:Labvg;

    .line 643
    .line 644
    sget-object p0, Labvg;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 645
    .line 646
    const/4 v0, 0x5

    .line 647
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 648
    .line 649
    .line 650
    move-result-object p0

    .line 651
    if-nez p0, :cond_12

    .line 652
    .line 653
    const-string p0, "DiagnosisFeature__debug_diag_enabled"

    .line 654
    .line 655
    sget-object v1, Labvg;->a:Lvfc;

    .line 656
    .line 657
    invoke-virtual {v1, v0, p0, v2}, Lvfc;->d(ILjava/lang/String;Z)Lveu;

    .line 658
    .line 659
    .line 660
    move-result-object p0

    .line 661
    :cond_12
    check-cast p0, Lveg;

    .line 662
    .line 663
    invoke-virtual {p0, v3}, Lveg;->l(Landroid/content/Context;)Z

    .line 664
    .line 665
    .line 666
    move-result p0

    .line 667
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 668
    .line 669
    .line 670
    move-result-object p0

    .line 671
    goto :goto_1

    .line 672
    :pswitch_13
    sget-object p0, Labvj;->a:Labvj;

    .line 673
    .line 674
    iget-object p0, p0, Labvj;->b:Labvm;

    .line 675
    .line 676
    sget-object p0, Labvm;->b:Ljava/util/concurrent/atomic/AtomicReferenceArray;

    .line 677
    .line 678
    const/16 v0, 0x30

    .line 679
    .line 680
    invoke-virtual {p0, v0}, Ljava/util/concurrent/atomic/AtomicReferenceArray;->get(I)Ljava/lang/Object;

    .line 681
    .line 682
    .line 683
    move-result-object p0

    .line 684
    if-nez p0, :cond_13

    .line 685
    .line 686
    sget-object p0, Labvm;->a:Lvfc;

    .line 687
    .line 688
    const-wide/32 v1, 0x10000

    .line 689
    .line 690
    .line 691
    const-string v4, "TrainerFeature__http_response_body_gzip_buffer_size_bytes"

    .line 692
    .line 693
    invoke-virtual {p0, v0, v4, v1, v2}, Lvfc;->b(ILjava/lang/String;J)Lveu;

    .line 694
    .line 695
    .line 696
    move-result-object p0

    .line 697
    :cond_13
    check-cast p0, Lvem;

    .line 698
    .line 699
    invoke-virtual {p0, v3}, Lvem;->k(Landroid/content/Context;)J

    .line 700
    .line 701
    .line 702
    move-result-wide v0

    .line 703
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 704
    .line 705
    .line 706
    move-result-object p0

    .line 707
    goto :goto_1

    .line 708
    :cond_14
    :goto_0
    check-cast p0, Lveu;

    .line 709
    .line 710
    invoke-interface {p0}, Lveu;->get()Ljava/lang/Object;

    .line 711
    .line 712
    .line 713
    move-result-object p0

    .line 714
    check-cast p0, Ljava/lang/String;

    .line 715
    .line 716
    :goto_1
    return-object p0

    .line 717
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
