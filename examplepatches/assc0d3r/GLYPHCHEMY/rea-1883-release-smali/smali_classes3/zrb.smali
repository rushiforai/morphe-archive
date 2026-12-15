.class public final enum Lzrb;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum A:Lzrb;

.field public static final enum B:Lzrb;

.field public static final enum C:Lzrb;

.field public static final enum D:Lzrb;

.field public static final enum E:Lzrb;

.field public static final enum F:Lzrb;

.field public static final enum G:Lzrb;

.field public static final enum H:Lzrb;

.field private static final synthetic I:[Lzrb;

.field public static final enum a:Lzrb;

.field public static final enum b:Lzrb;

.field public static final enum c:Lzrb;

.field public static final enum d:Lzrb;

.field public static final enum e:Lzrb;

.field public static final enum f:Lzrb;

.field public static final enum g:Lzrb;

.field public static final enum h:Lzrb;

.field public static final enum i:Lzrb;

.field public static final enum j:Lzrb;

.field public static final enum k:Lzrb;

.field public static final enum l:Lzrb;

.field public static final enum m:Lzrb;

.field public static final enum n:Lzrb;

.field public static final enum o:Lzrb;

.field public static final enum p:Lzrb;

.field public static final enum q:Lzrb;

.field public static final enum r:Lzrb;

.field public static final enum s:Lzrb;

.field public static final enum t:Lzrb;

.field public static final enum u:Lzrb;

.field public static final enum v:Lzrb;

.field public static final enum w:Lzrb;

.field public static final enum x:Lzrb;

.field public static final enum y:Lzrb;

.field public static final enum z:Lzrb;


# instance fields
.field private final J:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lzrb;

    .line 2
    .line 3
    const-string v1, "HISTOGRAM_COUNTER_UNDEFINED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lzrb;->a:Lzrb;

    .line 10
    .line 11
    const/16 v1, 0x22

    .line 12
    .line 13
    new-array v1, v1, [Lzrb;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lzrb;

    .line 18
    .line 19
    const-string v2, "TRAINING_RUN_PHASE_LATENCY"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lzrb;->b:Lzrb;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lzrb;

    .line 30
    .line 31
    const-string v2, "TRAINING_RUN_PHASE_END_TIME"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lzrb;->c:Lzrb;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lzrb;

    .line 42
    .line 43
    const-string v2, "TRAINING_RESTORE_STATE_LATENCY"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lzrb;->d:Lzrb;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lzrb;

    .line 54
    .line 55
    const-string v2, "TRAINING_RUN_CLIENT_EXECUTION_LATENCY"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lzrb;->e:Lzrb;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lzrb;

    .line 66
    .line 67
    const-string v2, "TRAINING_INIT_OP_LATENCY"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lzrb;->f:Lzrb;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lzrb;

    .line 78
    .line 79
    const-string v2, "TRAINING_BEFORE_OP_LATENCY"

    .line 80
    .line 81
    const/4 v3, 0x6

    .line 82
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lzrb;->g:Lzrb;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lzrb;

    .line 90
    .line 91
    const-string v2, "TRAINING_AFTER_OP_LATENCY"

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lzrb;->h:Lzrb;

    .line 98
    .line 99
    aput-object v0, v1, v3

    .line 100
    .line 101
    new-instance v0, Lzrb;

    .line 102
    .line 103
    const-string v2, "TRAINING_RUN_EPOCH_LATENCY"

    .line 104
    .line 105
    const/16 v3, 0x8

    .line 106
    .line 107
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Lzrb;->i:Lzrb;

    .line 111
    .line 112
    aput-object v0, v1, v3

    .line 113
    .line 114
    new-instance v0, Lzrb;

    .line 115
    .line 116
    const-string v2, "TRAINING_GATHER_MINI_BATCH_LATENCY"

    .line 117
    .line 118
    const/16 v3, 0x9

    .line 119
    .line 120
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 121
    .line 122
    .line 123
    sput-object v0, Lzrb;->j:Lzrb;

    .line 124
    .line 125
    aput-object v0, v1, v3

    .line 126
    .line 127
    new-instance v0, Lzrb;

    .line 128
    .line 129
    const-string v2, "TRAINING_RUN_MINI_BATCH_LATENCY"

    .line 130
    .line 131
    const/16 v3, 0xa

    .line 132
    .line 133
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lzrb;->k:Lzrb;

    .line 137
    .line 138
    aput-object v0, v1, v3

    .line 139
    .line 140
    new-instance v0, Lzrb;

    .line 141
    .line 142
    const-string v2, "TRAINING_INTERRUPT_TERMINATION_LATENCY"

    .line 143
    .line 144
    const/16 v3, 0xb

    .line 145
    .line 146
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 147
    .line 148
    .line 149
    sput-object v0, Lzrb;->l:Lzrb;

    .line 150
    .line 151
    aput-object v0, v1, v3

    .line 152
    .line 153
    new-instance v0, Lzrb;

    .line 154
    .line 155
    const-string v2, "TRAINING_OPSTATS_COMMIT_LATENCY"

    .line 156
    .line 157
    const/16 v3, 0xc

    .line 158
    .line 159
    invoke-direct {v0, v2, v3, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 160
    .line 161
    .line 162
    sput-object v0, Lzrb;->m:Lzrb;

    .line 163
    .line 164
    aput-object v0, v1, v3

    .line 165
    .line 166
    new-instance v0, Lzrb;

    .line 167
    .line 168
    const v2, 0x186a1

    .line 169
    .line 170
    .line 171
    const-string v3, "TRAINING_OVERALL_EXAMPLE_COUNT"

    .line 172
    .line 173
    const/16 v4, 0xd

    .line 174
    .line 175
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 176
    .line 177
    .line 178
    sput-object v0, Lzrb;->n:Lzrb;

    .line 179
    .line 180
    aput-object v0, v1, v4

    .line 181
    .line 182
    new-instance v0, Lzrb;

    .line 183
    .line 184
    const v2, 0x186a2

    .line 185
    .line 186
    .line 187
    const-string v3, "TRAINING_OVERALL_EXAMPLE_SIZE"

    .line 188
    .line 189
    const/16 v4, 0xe

    .line 190
    .line 191
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 192
    .line 193
    .line 194
    sput-object v0, Lzrb;->o:Lzrb;

    .line 195
    .line 196
    aput-object v0, v1, v4

    .line 197
    .line 198
    new-instance v0, Lzrb;

    .line 199
    .line 200
    const v2, 0x186a3

    .line 201
    .line 202
    .line 203
    const-string v3, "TRAINING_CLIENT_EXECUTION_EXAMPLE_COUNT"

    .line 204
    .line 205
    const/16 v4, 0xf

    .line 206
    .line 207
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 208
    .line 209
    .line 210
    sput-object v0, Lzrb;->p:Lzrb;

    .line 211
    .line 212
    aput-object v0, v1, v4

    .line 213
    .line 214
    new-instance v0, Lzrb;

    .line 215
    .line 216
    const v2, 0x186a4

    .line 217
    .line 218
    .line 219
    const-string v3, "TRAINING_CLIENT_EXECUTION_EXAMPLE_SIZE"

    .line 220
    .line 221
    const/16 v4, 0x10

    .line 222
    .line 223
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 224
    .line 225
    .line 226
    sput-object v0, Lzrb;->q:Lzrb;

    .line 227
    .line 228
    aput-object v0, v1, v4

    .line 229
    .line 230
    new-instance v0, Lzrb;

    .line 231
    .line 232
    const v2, 0x186a5

    .line 233
    .line 234
    .line 235
    const-string v3, "TRAINING_EPOCH_EXAMPLE_COUNT"

    .line 236
    .line 237
    const/16 v4, 0x11

    .line 238
    .line 239
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 240
    .line 241
    .line 242
    sput-object v0, Lzrb;->r:Lzrb;

    .line 243
    .line 244
    aput-object v0, v1, v4

    .line 245
    .line 246
    new-instance v0, Lzrb;

    .line 247
    .line 248
    const v2, 0x186a6

    .line 249
    .line 250
    .line 251
    const-string v3, "TRAINING_EPOCH_EXAMPLE_SIZE"

    .line 252
    .line 253
    const/16 v4, 0x12

    .line 254
    .line 255
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 256
    .line 257
    .line 258
    sput-object v0, Lzrb;->s:Lzrb;

    .line 259
    .line 260
    aput-object v0, v1, v4

    .line 261
    .line 262
    new-instance v0, Lzrb;

    .line 263
    .line 264
    const v2, 0x186a7

    .line 265
    .line 266
    .line 267
    const-string v3, "TRAINING_MINI_BATCH_EXAMPLE_COUNT"

    .line 268
    .line 269
    const/16 v4, 0x13

    .line 270
    .line 271
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 272
    .line 273
    .line 274
    sput-object v0, Lzrb;->t:Lzrb;

    .line 275
    .line 276
    aput-object v0, v1, v4

    .line 277
    .line 278
    new-instance v0, Lzrb;

    .line 279
    .line 280
    const v2, 0x186a8

    .line 281
    .line 282
    .line 283
    const-string v3, "TRAINING_MINI_BATCH_EXAMPLE_SIZE"

    .line 284
    .line 285
    const/16 v4, 0x14

    .line 286
    .line 287
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 288
    .line 289
    .line 290
    sput-object v0, Lzrb;->u:Lzrb;

    .line 291
    .line 292
    aput-object v0, v1, v4

    .line 293
    .line 294
    new-instance v0, Lzrb;

    .line 295
    .line 296
    const v2, 0x186a9

    .line 297
    .line 298
    .line 299
    const-string v3, "OPSTATS_DB_SIZE_BYTES"

    .line 300
    .line 301
    const/16 v4, 0x15

    .line 302
    .line 303
    invoke-direct {v0, v3, v4, v2}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 304
    .line 305
    .line 306
    sput-object v0, Lzrb;->v:Lzrb;

    .line 307
    .line 308
    aput-object v0, v1, v4

    .line 309
    .line 310
    new-instance v0, Lzrb;

    .line 311
    .line 312
    const/16 v2, 0x16

    .line 313
    .line 314
    const v3, 0x186aa

    .line 315
    .line 316
    .line 317
    const-string v4, "OPSTATS_DB_NUM_ENTRIES"

    .line 318
    .line 319
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 320
    .line 321
    .line 322
    sput-object v0, Lzrb;->w:Lzrb;

    .line 323
    .line 324
    aput-object v0, v1, v2

    .line 325
    .line 326
    new-instance v0, Lzrb;

    .line 327
    .line 328
    const/16 v2, 0x17

    .line 329
    .line 330
    const v3, 0x186ab

    .line 331
    .line 332
    .line 333
    const-string v4, "OPSTATS_NUM_PRUNED_ENTRIES"

    .line 334
    .line 335
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 336
    .line 337
    .line 338
    sput-object v0, Lzrb;->x:Lzrb;

    .line 339
    .line 340
    aput-object v0, v1, v2

    .line 341
    .line 342
    new-instance v0, Lzrb;

    .line 343
    .line 344
    const/16 v2, 0x18

    .line 345
    .line 346
    const v3, 0x186ac

    .line 347
    .line 348
    .line 349
    const-string v4, "OPSTATS_OLDEST_PRUNED_ENTRY_TENURE_HOURS"

    .line 350
    .line 351
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 352
    .line 353
    .line 354
    sput-object v0, Lzrb;->y:Lzrb;

    .line 355
    .line 356
    aput-object v0, v1, v2

    .line 357
    .line 358
    new-instance v0, Lzrb;

    .line 359
    .line 360
    const/16 v2, 0x19

    .line 361
    .line 362
    const v3, 0x30d41

    .line 363
    .line 364
    .line 365
    const-string v4, "TRAINING_FL_CHECKIN_LATENCY"

    .line 366
    .line 367
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 368
    .line 369
    .line 370
    sput-object v0, Lzrb;->z:Lzrb;

    .line 371
    .line 372
    aput-object v0, v1, v2

    .line 373
    .line 374
    new-instance v0, Lzrb;

    .line 375
    .line 376
    const/16 v2, 0x1a

    .line 377
    .line 378
    const v3, 0x30d42

    .line 379
    .line 380
    .line 381
    const-string v4, "TRAINING_FL_REPORT_RESULTS_END_TIME"

    .line 382
    .line 383
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 384
    .line 385
    .line 386
    sput-object v0, Lzrb;->A:Lzrb;

    .line 387
    .line 388
    aput-object v0, v1, v2

    .line 389
    .line 390
    new-instance v0, Lzrb;

    .line 391
    .line 392
    const/16 v2, 0x1b

    .line 393
    .line 394
    const v3, 0x30d43

    .line 395
    .line 396
    .line 397
    const-string v4, "TRAINING_FL_REPORT_RESULTS_LATENCY"

    .line 398
    .line 399
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 400
    .line 401
    .line 402
    sput-object v0, Lzrb;->B:Lzrb;

    .line 403
    .line 404
    aput-object v0, v1, v2

    .line 405
    .line 406
    new-instance v0, Lzrb;

    .line 407
    .line 408
    const/16 v2, 0x1c

    .line 409
    .line 410
    const v3, 0x30d44

    .line 411
    .line 412
    .line 413
    const-string v4, "TRAINING_FL_CHECKIN_END_TIME"

    .line 414
    .line 415
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 416
    .line 417
    .line 418
    sput-object v0, Lzrb;->C:Lzrb;

    .line 419
    .line 420
    aput-object v0, v1, v2

    .line 421
    .line 422
    new-instance v0, Lzrb;

    .line 423
    .line 424
    const/16 v2, 0x1d

    .line 425
    .line 426
    const v3, 0x30d45

    .line 427
    .line 428
    .line 429
    const-string v4, "TRAINING_FL_ELIGIBILITY_EVAL_CHECKIN_LATENCY"

    .line 430
    .line 431
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 432
    .line 433
    .line 434
    sput-object v0, Lzrb;->D:Lzrb;

    .line 435
    .line 436
    aput-object v0, v1, v2

    .line 437
    .line 438
    new-instance v0, Lzrb;

    .line 439
    .line 440
    const/16 v2, 0x1e

    .line 441
    .line 442
    const v3, 0x30d46

    .line 443
    .line 444
    .line 445
    const-string v4, "TRAINING_FL_MULTIPLE_TASK_ASSIGNMENTS_END_TIME"

    .line 446
    .line 447
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 448
    .line 449
    .line 450
    sput-object v0, Lzrb;->E:Lzrb;

    .line 451
    .line 452
    aput-object v0, v1, v2

    .line 453
    .line 454
    new-instance v0, Lzrb;

    .line 455
    .line 456
    const/16 v2, 0x1f

    .line 457
    .line 458
    const v3, 0x30d47

    .line 459
    .line 460
    .line 461
    const-string v4, "TRAINING_FL_MULTIPLE_TASK_ASSIGNMENTS_LATENCY"

    .line 462
    .line 463
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 464
    .line 465
    .line 466
    sput-object v0, Lzrb;->F:Lzrb;

    .line 467
    .line 468
    aput-object v0, v1, v2

    .line 469
    .line 470
    new-instance v0, Lzrb;

    .line 471
    .line 472
    const/16 v2, 0x20

    .line 473
    .line 474
    const v3, 0x30d48

    .line 475
    .line 476
    .line 477
    const-string v4, "TRAINING_FL_ROUND_SEPARATION"

    .line 478
    .line 479
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 480
    .line 481
    .line 482
    sput-object v0, Lzrb;->G:Lzrb;

    .line 483
    .line 484
    aput-object v0, v1, v2

    .line 485
    .line 486
    new-instance v0, Lzrb;

    .line 487
    .line 488
    const/16 v2, 0x21

    .line 489
    .line 490
    const/4 v3, -0x1

    .line 491
    const-string v4, "UNRECOGNIZED"

    .line 492
    .line 493
    invoke-direct {v0, v4, v2, v3}, Lzrb;-><init>(Ljava/lang/String;II)V

    .line 494
    .line 495
    .line 496
    sput-object v0, Lzrb;->H:Lzrb;

    .line 497
    .line 498
    aput-object v0, v1, v2

    .line 499
    .line 500
    sput-object v1, Lzrb;->I:[Lzrb;

    .line 501
    .line 502
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lzrb;->J:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lzrb;
    .locals 1

    .line 1
    sget-object v0, Lzrb;->I:[Lzrb;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lzrb;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lzrb;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Lzrb;->H:Lzrb;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Laaxv;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p0, Lzrb;->J:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lzrb;->J:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
