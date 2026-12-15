.class public final enum Labat;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum A:Labat;

.field public static final enum B:Labat;

.field public static final enum C:Labat;

.field public static final enum D:Labat;

.field public static final enum E:Labat;

.field public static final enum F:Labat;

.field public static final enum G:Labat;

.field public static final enum H:Labat;

.field public static final enum I:Labat;

.field public static final enum J:Labat;

.field public static final enum K:Labat;

.field public static final enum L:Labat;

.field public static final enum M:Labat;

.field public static final enum N:Labat;

.field public static final enum O:Labat;

.field public static final enum P:Labat;

.field public static final enum Q:Labat;

.field public static final enum R:Labat;

.field public static final enum S:Labat;

.field public static final enum T:Labat;

.field public static final enum U:Labat;

.field public static final enum V:Labat;

.field public static final enum W:Labat;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum X:Labat;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum Y:Labat;

.field private static final synthetic Z:[Labat;

.field public static final enum a:Labat;

.field public static final enum b:Labat;

.field public static final enum c:Labat;

.field public static final enum d:Labat;

.field public static final enum e:Labat;

.field public static final enum f:Labat;

.field public static final enum g:Labat;

.field public static final enum h:Labat;

.field public static final enum i:Labat;

.field public static final enum j:Labat;

.field public static final enum k:Labat;

.field public static final enum l:Labat;

.field public static final enum m:Labat;

.field public static final enum n:Labat;

.field public static final enum o:Labat;

.field public static final enum p:Labat;

.field public static final enum q:Labat;

.field public static final enum r:Labat;

.field public static final enum s:Labat;

.field public static final enum t:Labat;

.field public static final enum u:Labat;

.field public static final enum v:Labat;

.field public static final enum w:Labat;

.field public static final enum x:Labat;

.field public static final enum y:Labat;

.field public static final enum z:Labat;


# instance fields
.field private final aa:I


# direct methods
.method static constructor <clinit>()V
    .locals 16

    .line 1
    new-instance v0, Labat;

    .line 2
    .line 3
    const-string v1, "UNKNOWN_STATUS"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Labat;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Labat;->a:Labat;

    .line 10
    .line 11
    const/16 v1, 0x33

    .line 12
    .line 13
    new-array v1, v1, [Labat;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Labat;

    .line 18
    .line 19
    const-string v2, "SUCCESS_STARTED"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Labat;->b:Labat;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Labat;

    .line 30
    .line 31
    const-string v2, "SUCCESS_KEYBOARD_STOP_REQUEST"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Labat;->c:Labat;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Labat;

    .line 42
    .line 43
    const-string v2, "SUCCESS_ASSISTANT_STOP_REQUEST"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Labat;->d:Labat;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Labat;

    .line 54
    .line 55
    const-string v2, "SUCCESS_VOICE_STOP_REQUEST"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    const/16 v4, 0x13

    .line 59
    .line 60
    invoke-direct {v0, v2, v3, v4}, Labat;-><init>(Ljava/lang/String;II)V

    .line 61
    .line 62
    .line 63
    sput-object v0, Labat;->e:Labat;

    .line 64
    .line 65
    aput-object v0, v1, v3

    .line 66
    .line 67
    new-instance v0, Labat;

    .line 68
    .line 69
    const-string v2, "SUCCESS_KEYBOARD_HIDDEN"

    .line 70
    .line 71
    const/4 v5, 0x5

    .line 72
    invoke-direct {v0, v2, v5, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 73
    .line 74
    .line 75
    sput-object v0, Labat;->f:Labat;

    .line 76
    .line 77
    aput-object v0, v1, v5

    .line 78
    .line 79
    new-instance v0, Labat;

    .line 80
    .line 81
    const-string v2, "SUCCESS_MOVED_TO_UNSUPPORTED_FIELD"

    .line 82
    .line 83
    const/4 v3, 0x6

    .line 84
    invoke-direct {v0, v2, v3, v5}, Labat;-><init>(Ljava/lang/String;II)V

    .line 85
    .line 86
    .line 87
    sput-object v0, Labat;->g:Labat;

    .line 88
    .line 89
    const/4 v2, 0x6

    .line 90
    aput-object v0, v1, v2

    .line 91
    .line 92
    new-instance v0, Labat;

    .line 93
    .line 94
    const-string v2, "SUCCESS_LANGUAGE_CHANGED"

    .line 95
    .line 96
    const/4 v3, 0x7

    .line 97
    const/16 v5, 0x2c

    .line 98
    .line 99
    invoke-direct {v0, v2, v3, v5}, Labat;-><init>(Ljava/lang/String;II)V

    .line 100
    .line 101
    .line 102
    sput-object v0, Labat;->h:Labat;

    .line 103
    .line 104
    aput-object v0, v1, v3

    .line 105
    .line 106
    new-instance v0, Labat;

    .line 107
    .line 108
    const-string v2, "SUCCESS_LANGUAGE_CHANGED_SWITCH_TO_REGULAR_DICTATION"

    .line 109
    .line 110
    const/16 v6, 0x8

    .line 111
    .line 112
    const/16 v7, 0x2d

    .line 113
    .line 114
    invoke-direct {v0, v2, v6, v7}, Labat;-><init>(Ljava/lang/String;II)V

    .line 115
    .line 116
    .line 117
    sput-object v0, Labat;->i:Labat;

    .line 118
    .line 119
    aput-object v0, v1, v6

    .line 120
    .line 121
    new-instance v0, Labat;

    .line 122
    .line 123
    const-string v2, "SUCCESS_SWITCH_TO_UNSUPPORTED_FIELD"

    .line 124
    .line 125
    const/16 v8, 0x9

    .line 126
    .line 127
    const/16 v9, 0x2a

    .line 128
    .line 129
    invoke-direct {v0, v2, v8, v9}, Labat;-><init>(Ljava/lang/String;II)V

    .line 130
    .line 131
    .line 132
    sput-object v0, Labat;->j:Labat;

    .line 133
    .line 134
    aput-object v0, v1, v8

    .line 135
    .line 136
    new-instance v0, Labat;

    .line 137
    .line 138
    const-string v2, "SUCCESS_SEND"

    .line 139
    .line 140
    const/16 v10, 0xa

    .line 141
    .line 142
    invoke-direct {v0, v2, v10, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 143
    .line 144
    .line 145
    sput-object v0, Labat;->k:Labat;

    .line 146
    .line 147
    aput-object v0, v1, v10

    .line 148
    .line 149
    new-instance v0, Labat;

    .line 150
    .line 151
    const-string v2, "SUCCESS_SEND_DELAYED"

    .line 152
    .line 153
    const/16 v3, 0xb

    .line 154
    .line 155
    const/16 v11, 0x29

    .line 156
    .line 157
    invoke-direct {v0, v2, v3, v11}, Labat;-><init>(Ljava/lang/String;II)V

    .line 158
    .line 159
    .line 160
    sput-object v0, Labat;->l:Labat;

    .line 161
    .line 162
    aput-object v0, v1, v3

    .line 163
    .line 164
    new-instance v0, Labat;

    .line 165
    .line 166
    const-string v2, "SUCCESS_SEARCH"

    .line 167
    .line 168
    const/16 v12, 0xc

    .line 169
    .line 170
    invoke-direct {v0, v2, v12, v6}, Labat;-><init>(Ljava/lang/String;II)V

    .line 171
    .line 172
    .line 173
    sput-object v0, Labat;->m:Labat;

    .line 174
    .line 175
    aput-object v0, v1, v12

    .line 176
    .line 177
    new-instance v0, Labat;

    .line 178
    .line 179
    const-string v2, "SUCCESS_APP_SUBMITTED_CONTENTS"

    .line 180
    .line 181
    const/16 v6, 0xd

    .line 182
    .line 183
    invoke-direct {v0, v2, v6, v8}, Labat;-><init>(Ljava/lang/String;II)V

    .line 184
    .line 185
    .line 186
    sput-object v0, Labat;->n:Labat;

    .line 187
    .line 188
    aput-object v0, v1, v6

    .line 189
    .line 190
    new-instance v0, Labat;

    .line 191
    .line 192
    const-string v2, "SUCCESS_IDLE_TIMEOUT"

    .line 193
    .line 194
    const/16 v8, 0xe

    .line 195
    .line 196
    invoke-direct {v0, v2, v8, v10}, Labat;-><init>(Ljava/lang/String;II)V

    .line 197
    .line 198
    .line 199
    sput-object v0, Labat;->o:Labat;

    .line 200
    .line 201
    aput-object v0, v1, v8

    .line 202
    .line 203
    new-instance v0, Labat;

    .line 204
    .line 205
    const-string v2, "SUCCESS_STOPPED_SHUTDOWN"

    .line 206
    .line 207
    const/16 v10, 0xf

    .line 208
    .line 209
    const/16 v13, 0x17

    .line 210
    .line 211
    invoke-direct {v0, v2, v10, v13}, Labat;-><init>(Ljava/lang/String;II)V

    .line 212
    .line 213
    .line 214
    sput-object v0, Labat;->p:Labat;

    .line 215
    .line 216
    aput-object v0, v1, v10

    .line 217
    .line 218
    new-instance v0, Labat;

    .line 219
    .line 220
    const/16 v2, 0x34

    .line 221
    .line 222
    const-string v14, "SUCCESS_MANUAL_INTERACTION"

    .line 223
    .line 224
    const/16 v15, 0x10

    .line 225
    .line 226
    invoke-direct {v0, v14, v15, v2}, Labat;-><init>(Ljava/lang/String;II)V

    .line 227
    .line 228
    .line 229
    sput-object v0, Labat;->q:Labat;

    .line 230
    .line 231
    aput-object v0, v1, v15

    .line 232
    .line 233
    new-instance v0, Labat;

    .line 234
    .line 235
    const-string v2, "SUCCESS_STOPPED_UNKNOWN"

    .line 236
    .line 237
    const/16 v14, 0x11

    .line 238
    .line 239
    invoke-direct {v0, v2, v14, v6}, Labat;-><init>(Ljava/lang/String;II)V

    .line 240
    .line 241
    .line 242
    sput-object v0, Labat;->r:Labat;

    .line 243
    .line 244
    const/16 v2, 0x11

    .line 245
    .line 246
    aput-object v0, v1, v2

    .line 247
    .line 248
    new-instance v0, Labat;

    .line 249
    .line 250
    const-string v2, "FAILURE_START_AUDIO_LIBRARY_ERROR"

    .line 251
    .line 252
    const/16 v6, 0x12

    .line 253
    .line 254
    invoke-direct {v0, v2, v6, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 255
    .line 256
    .line 257
    sput-object v0, Labat;->s:Labat;

    .line 258
    .line 259
    const/16 v2, 0x12

    .line 260
    .line 261
    aput-object v0, v1, v2

    .line 262
    .line 263
    new-instance v0, Labat;

    .line 264
    .line 265
    const-string v2, "FAILURE_AUDIO_LIBRARY_STOPPED"

    .line 266
    .line 267
    const/16 v3, 0x12

    .line 268
    .line 269
    invoke-direct {v0, v2, v4, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 270
    .line 271
    .line 272
    sput-object v0, Labat;->t:Labat;

    .line 273
    .line 274
    aput-object v0, v1, v4

    .line 275
    .line 276
    new-instance v0, Labat;

    .line 277
    .line 278
    const/16 v2, 0x14

    .line 279
    .line 280
    const/16 v3, 0x32

    .line 281
    .line 282
    const-string v4, "FAILURE_AUDIO_MIC_SILENCED_MULTIPLE_LISTENERS"

    .line 283
    .line 284
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 285
    .line 286
    .line 287
    sput-object v0, Labat;->u:Labat;

    .line 288
    .line 289
    aput-object v0, v1, v2

    .line 290
    .line 291
    new-instance v0, Labat;

    .line 292
    .line 293
    const/16 v2, 0x15

    .line 294
    .line 295
    const/16 v3, 0x33

    .line 296
    .line 297
    const-string v4, "FAILURE_AUDIO_MIC_SILENCED_ZEROS"

    .line 298
    .line 299
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 300
    .line 301
    .line 302
    sput-object v0, Labat;->v:Labat;

    .line 303
    .line 304
    aput-object v0, v1, v2

    .line 305
    .line 306
    new-instance v0, Labat;

    .line 307
    .line 308
    const/16 v2, 0x16

    .line 309
    .line 310
    const/16 v3, 0x35

    .line 311
    .line 312
    const-string v4, "FAILURE_AUDIO_FOCUS_NOT_ACQUIRED"

    .line 313
    .line 314
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 315
    .line 316
    .line 317
    sput-object v0, Labat;->w:Labat;

    .line 318
    .line 319
    aput-object v0, v1, v2

    .line 320
    .line 321
    new-instance v0, Labat;

    .line 322
    .line 323
    const-string v2, "FAILURE_UNCLASSIFIED_ASR_ERROR"

    .line 324
    .line 325
    const/16 v3, 0x19

    .line 326
    .line 327
    invoke-direct {v0, v2, v13, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 328
    .line 329
    .line 330
    sput-object v0, Labat;->x:Labat;

    .line 331
    .line 332
    aput-object v0, v1, v13

    .line 333
    .line 334
    new-instance v0, Labat;

    .line 335
    .line 336
    const/16 v2, 0x18

    .line 337
    .line 338
    const/16 v3, 0x2f

    .line 339
    .line 340
    const-string v4, "FAILURE_ASR_SEND_AUDIO_ERROR"

    .line 341
    .line 342
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 343
    .line 344
    .line 345
    sput-object v0, Labat;->y:Labat;

    .line 346
    .line 347
    aput-object v0, v1, v2

    .line 348
    .line 349
    new-instance v0, Labat;

    .line 350
    .line 351
    const/16 v2, 0x19

    .line 352
    .line 353
    const/16 v3, 0x30

    .line 354
    .line 355
    const-string v4, "FAILURE_ASR_RECOGNIZER_ERROR"

    .line 356
    .line 357
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 358
    .line 359
    .line 360
    sput-object v0, Labat;->z:Labat;

    .line 361
    .line 362
    aput-object v0, v1, v2

    .line 363
    .line 364
    new-instance v0, Labat;

    .line 365
    .line 366
    const/16 v2, 0x1a

    .line 367
    .line 368
    const/16 v3, 0x31

    .line 369
    .line 370
    const-string v4, "FAILURE_ASR_START_ERROR"

    .line 371
    .line 372
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 373
    .line 374
    .line 375
    sput-object v0, Labat;->A:Labat;

    .line 376
    .line 377
    aput-object v0, v1, v2

    .line 378
    .line 379
    new-instance v0, Labat;

    .line 380
    .line 381
    const/16 v2, 0x1b

    .line 382
    .line 383
    const/16 v3, 0x28

    .line 384
    .line 385
    const-string v4, "FAILURE_ASR_START_TIMEOUT"

    .line 386
    .line 387
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 388
    .line 389
    .line 390
    sput-object v0, Labat;->B:Labat;

    .line 391
    .line 392
    aput-object v0, v1, v2

    .line 393
    .line 394
    new-instance v0, Labat;

    .line 395
    .line 396
    const/16 v2, 0x1c

    .line 397
    .line 398
    const/16 v3, 0x2e

    .line 399
    .line 400
    const-string v4, "FAILURE_ASR_AUDIO_LEVEL_UPDATE_TIMEOUT"

    .line 401
    .line 402
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 403
    .line 404
    .line 405
    sput-object v0, Labat;->C:Labat;

    .line 406
    .line 407
    aput-object v0, v1, v2

    .line 408
    .line 409
    new-instance v0, Labat;

    .line 410
    .line 411
    const/16 v2, 0x1d

    .line 412
    .line 413
    const/16 v3, 0x1b

    .line 414
    .line 415
    const-string v4, "FAILURE_ORATION_PROCESSOR_ERROR"

    .line 416
    .line 417
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 418
    .line 419
    .line 420
    sput-object v0, Labat;->D:Labat;

    .line 421
    .line 422
    aput-object v0, v1, v2

    .line 423
    .line 424
    new-instance v0, Labat;

    .line 425
    .line 426
    const/16 v2, 0x1e

    .line 427
    .line 428
    const/16 v3, 0x1c

    .line 429
    .line 430
    const-string v4, "FAILURE_ORATION_PROCESSOR_STALLED"

    .line 431
    .line 432
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 433
    .line 434
    .line 435
    sput-object v0, Labat;->E:Labat;

    .line 436
    .line 437
    aput-object v0, v1, v2

    .line 438
    .line 439
    new-instance v0, Labat;

    .line 440
    .line 441
    const/16 v2, 0x1f

    .line 442
    .line 443
    const/16 v3, 0x1d

    .line 444
    .line 445
    const-string v4, "FAILURE_ORATION_CLEANUP_ERROR"

    .line 446
    .line 447
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 448
    .line 449
    .line 450
    sput-object v0, Labat;->F:Labat;

    .line 451
    .line 452
    aput-object v0, v1, v2

    .line 453
    .line 454
    new-instance v0, Labat;

    .line 455
    .line 456
    const-string v2, "FAILURE_KEYBOARD_RPC_ERROR"

    .line 457
    .line 458
    const/16 v3, 0x20

    .line 459
    .line 460
    invoke-direct {v0, v2, v3, v12}, Labat;-><init>(Ljava/lang/String;II)V

    .line 461
    .line 462
    .line 463
    sput-object v0, Labat;->G:Labat;

    .line 464
    .line 465
    const/16 v2, 0x20

    .line 466
    .line 467
    aput-object v0, v1, v2

    .line 468
    .line 469
    new-instance v0, Labat;

    .line 470
    .line 471
    const/16 v2, 0x21

    .line 472
    .line 473
    const/16 v3, 0x15

    .line 474
    .line 475
    const-string v4, "FAILURE_KEYBOARD_DISCONNECTED"

    .line 476
    .line 477
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 478
    .line 479
    .line 480
    sput-object v0, Labat;->H:Labat;

    .line 481
    .line 482
    aput-object v0, v1, v2

    .line 483
    .line 484
    new-instance v0, Labat;

    .line 485
    .line 486
    const/16 v2, 0x22

    .line 487
    .line 488
    const/16 v3, 0x16

    .line 489
    .line 490
    const-string v4, "FAILURE_SHUTDOWN_ERROR"

    .line 491
    .line 492
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 493
    .line 494
    .line 495
    sput-object v0, Labat;->I:Labat;

    .line 496
    .line 497
    aput-object v0, v1, v2

    .line 498
    .line 499
    new-instance v0, Labat;

    .line 500
    .line 501
    const/16 v2, 0x23

    .line 502
    .line 503
    const/16 v3, 0x2b

    .line 504
    .line 505
    const-string v4, "FAILURE_ORATION_INIT_ERROR"

    .line 506
    .line 507
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 508
    .line 509
    .line 510
    sput-object v0, Labat;->J:Labat;

    .line 511
    .line 512
    aput-object v0, v1, v2

    .line 513
    .line 514
    new-instance v0, Labat;

    .line 515
    .line 516
    const/16 v2, 0x24

    .line 517
    .line 518
    const/16 v3, 0x21

    .line 519
    .line 520
    const-string v4, "CANCEL_ALREADY_DICTATING"

    .line 521
    .line 522
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 523
    .line 524
    .line 525
    sput-object v0, Labat;->K:Labat;

    .line 526
    .line 527
    aput-object v0, v1, v2

    .line 528
    .line 529
    new-instance v0, Labat;

    .line 530
    .line 531
    const/16 v2, 0x25

    .line 532
    .line 533
    const/16 v3, 0x22

    .line 534
    .line 535
    const-string v4, "CANCEL_PREPARATION_WAIT_FOR_KEYBOARD_UP_TIMEOUT"

    .line 536
    .line 537
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 538
    .line 539
    .line 540
    sput-object v0, Labat;->L:Labat;

    .line 541
    .line 542
    aput-object v0, v1, v2

    .line 543
    .line 544
    new-instance v0, Labat;

    .line 545
    .line 546
    const/16 v2, 0x26

    .line 547
    .line 548
    const/16 v3, 0x23

    .line 549
    .line 550
    const-string v4, "CANCEL_PREPARATION_REQUIRE_KEYBOARD_UP_NOT_UP"

    .line 551
    .line 552
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 553
    .line 554
    .line 555
    sput-object v0, Labat;->M:Labat;

    .line 556
    .line 557
    aput-object v0, v1, v2

    .line 558
    .line 559
    new-instance v0, Labat;

    .line 560
    .line 561
    const/16 v2, 0x27

    .line 562
    .line 563
    const/16 v3, 0x25

    .line 564
    .line 565
    const-string v4, "CANCEL_PREPARATION_REQUIRE_KEYBOARD_UP_FOREGROUND_APP_MISMATCH"

    .line 566
    .line 567
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 568
    .line 569
    .line 570
    sput-object v0, Labat;->N:Labat;

    .line 571
    .line 572
    aput-object v0, v1, v2

    .line 573
    .line 574
    new-instance v0, Labat;

    .line 575
    .line 576
    const/16 v2, 0x28

    .line 577
    .line 578
    const/16 v3, 0x26

    .line 579
    .line 580
    const-string v4, "CANCEL_PREPARATION_WAIT_FOR_KEYBOARD_UP_FOREGROUND_APP_MISMATCH"

    .line 581
    .line 582
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 583
    .line 584
    .line 585
    sput-object v0, Labat;->O:Labat;

    .line 586
    .line 587
    aput-object v0, v1, v2

    .line 588
    .line 589
    new-instance v0, Labat;

    .line 590
    .line 591
    const-string v2, "CANCEL_PREPARATION_BRING_KEYBOARD_UP_FOREGROUND_APP_MISMATCH"

    .line 592
    .line 593
    const/16 v3, 0x27

    .line 594
    .line 595
    invoke-direct {v0, v2, v11, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 596
    .line 597
    .line 598
    sput-object v0, Labat;->P:Labat;

    .line 599
    .line 600
    aput-object v0, v1, v11

    .line 601
    .line 602
    new-instance v0, Labat;

    .line 603
    .line 604
    const-string v2, "FAILURE_KEYBOARD_UNAVAILABLE"

    .line 605
    .line 606
    const/16 v3, 0x20

    .line 607
    .line 608
    invoke-direct {v0, v2, v9, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 609
    .line 610
    .line 611
    sput-object v0, Labat;->Q:Labat;

    .line 612
    .line 613
    aput-object v0, v1, v9

    .line 614
    .line 615
    new-instance v0, Labat;

    .line 616
    .line 617
    const/16 v2, 0x2b

    .line 618
    .line 619
    const/16 v3, 0x1e

    .line 620
    .line 621
    const-string v4, "FAILURE_KEYBOARD_CONFIGURATION_ERROR"

    .line 622
    .line 623
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 624
    .line 625
    .line 626
    sput-object v0, Labat;->R:Labat;

    .line 627
    .line 628
    aput-object v0, v1, v2

    .line 629
    .line 630
    new-instance v0, Labat;

    .line 631
    .line 632
    const-string v2, "FAILURE_KEYBOARD_PREPARATION_ERROR"

    .line 633
    .line 634
    invoke-direct {v0, v2, v5, v8}, Labat;-><init>(Ljava/lang/String;II)V

    .line 635
    .line 636
    .line 637
    sput-object v0, Labat;->S:Labat;

    .line 638
    .line 639
    aput-object v0, v1, v5

    .line 640
    .line 641
    new-instance v0, Labat;

    .line 642
    .line 643
    const-string v2, "FAILURE_KEYBOARD_PREPARATION_BRING_KEYBOARD_UP"

    .line 644
    .line 645
    const/16 v3, 0x24

    .line 646
    .line 647
    invoke-direct {v0, v2, v7, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 648
    .line 649
    .line 650
    sput-object v0, Labat;->T:Labat;

    .line 651
    .line 652
    aput-object v0, v1, v7

    .line 653
    .line 654
    new-instance v0, Labat;

    .line 655
    .line 656
    const/16 v2, 0x2e

    .line 657
    .line 658
    const/16 v3, 0x1f

    .line 659
    .line 660
    const-string v4, "FAILURE_NOT_ELIGIBLE"

    .line 661
    .line 662
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 663
    .line 664
    .line 665
    sput-object v0, Labat;->U:Labat;

    .line 666
    .line 667
    aput-object v0, v1, v2

    .line 668
    .line 669
    new-instance v0, Labat;

    .line 670
    .line 671
    const-string v2, "FAILURE_UNCLASSIFIED_START_ERROR"

    .line 672
    .line 673
    const/16 v3, 0x2f

    .line 674
    .line 675
    invoke-direct {v0, v2, v3, v15}, Labat;-><init>(Ljava/lang/String;II)V

    .line 676
    .line 677
    .line 678
    sput-object v0, Labat;->V:Labat;

    .line 679
    .line 680
    const/16 v2, 0x2f

    .line 681
    .line 682
    aput-object v0, v1, v2

    .line 683
    .line 684
    new-instance v0, Labat;

    .line 685
    .line 686
    const-string v2, "FAILURE_CAUSE_UNKNOWN"

    .line 687
    .line 688
    const/16 v3, 0x30

    .line 689
    .line 690
    invoke-direct {v0, v2, v3, v10}, Labat;-><init>(Ljava/lang/String;II)V

    .line 691
    .line 692
    .line 693
    sput-object v0, Labat;->W:Labat;

    .line 694
    .line 695
    const/16 v2, 0x30

    .line 696
    .line 697
    aput-object v0, v1, v2

    .line 698
    .line 699
    new-instance v0, Labat;

    .line 700
    .line 701
    const/16 v2, 0x31

    .line 702
    .line 703
    const/16 v3, 0x14

    .line 704
    .line 705
    const-string v4, "FAILURE_ORATION_ERROR"

    .line 706
    .line 707
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 708
    .line 709
    .line 710
    sput-object v0, Labat;->X:Labat;

    .line 711
    .line 712
    aput-object v0, v1, v2

    .line 713
    .line 714
    new-instance v0, Labat;

    .line 715
    .line 716
    const/16 v2, 0x32

    .line 717
    .line 718
    const/4 v3, -0x1

    .line 719
    const-string v4, "UNRECOGNIZED"

    .line 720
    .line 721
    invoke-direct {v0, v4, v2, v3}, Labat;-><init>(Ljava/lang/String;II)V

    .line 722
    .line 723
    .line 724
    sput-object v0, Labat;->Y:Labat;

    .line 725
    .line 726
    aput-object v0, v1, v2

    .line 727
    .line 728
    sput-object v1, Labat;->Z:[Labat;

    .line 729
    .line 730
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Labat;->aa:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Labat;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    :pswitch_0
    const/4 p0, 0x0

    .line 5
    return-object p0

    .line 6
    :pswitch_1
    sget-object p0, Labat;->w:Labat;

    .line 7
    .line 8
    return-object p0

    .line 9
    :pswitch_2
    sget-object p0, Labat;->q:Labat;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_3
    sget-object p0, Labat;->v:Labat;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_4
    sget-object p0, Labat;->u:Labat;

    .line 16
    .line 17
    return-object p0

    .line 18
    :pswitch_5
    sget-object p0, Labat;->A:Labat;

    .line 19
    .line 20
    return-object p0

    .line 21
    :pswitch_6
    sget-object p0, Labat;->z:Labat;

    .line 22
    .line 23
    return-object p0

    .line 24
    :pswitch_7
    sget-object p0, Labat;->y:Labat;

    .line 25
    .line 26
    return-object p0

    .line 27
    :pswitch_8
    sget-object p0, Labat;->C:Labat;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :pswitch_9
    sget-object p0, Labat;->i:Labat;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :pswitch_a
    sget-object p0, Labat;->h:Labat;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :pswitch_b
    sget-object p0, Labat;->J:Labat;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :pswitch_c
    sget-object p0, Labat;->j:Labat;

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_d
    sget-object p0, Labat;->l:Labat;

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :pswitch_e
    sget-object p0, Labat;->B:Labat;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :pswitch_f
    sget-object p0, Labat;->P:Labat;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :pswitch_10
    sget-object p0, Labat;->O:Labat;

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :pswitch_11
    sget-object p0, Labat;->N:Labat;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :pswitch_12
    sget-object p0, Labat;->T:Labat;

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :pswitch_13
    sget-object p0, Labat;->M:Labat;

    .line 61
    .line 62
    goto :goto_0

    .line 63
    :pswitch_14
    sget-object p0, Labat;->L:Labat;

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :pswitch_15
    sget-object p0, Labat;->K:Labat;

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :pswitch_16
    sget-object p0, Labat;->Q:Labat;

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :pswitch_17
    sget-object p0, Labat;->U:Labat;

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :pswitch_18
    sget-object p0, Labat;->R:Labat;

    .line 76
    .line 77
    goto :goto_0

    .line 78
    :pswitch_19
    sget-object p0, Labat;->F:Labat;

    .line 79
    .line 80
    goto :goto_0

    .line 81
    :pswitch_1a
    sget-object p0, Labat;->E:Labat;

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :pswitch_1b
    sget-object p0, Labat;->D:Labat;

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :pswitch_1c
    sget-object p0, Labat;->x:Labat;

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :pswitch_1d
    sget-object p0, Labat;->p:Labat;

    .line 91
    .line 92
    goto :goto_0

    .line 93
    :pswitch_1e
    sget-object p0, Labat;->I:Labat;

    .line 94
    .line 95
    goto :goto_0

    .line 96
    :pswitch_1f
    sget-object p0, Labat;->H:Labat;

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :pswitch_20
    sget-object p0, Labat;->X:Labat;

    .line 100
    .line 101
    goto :goto_0

    .line 102
    :pswitch_21
    sget-object p0, Labat;->e:Labat;

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :pswitch_22
    sget-object p0, Labat;->t:Labat;

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :pswitch_23
    sget-object p0, Labat;->V:Labat;

    .line 109
    .line 110
    goto :goto_0

    .line 111
    :pswitch_24
    sget-object p0, Labat;->W:Labat;

    .line 112
    .line 113
    goto :goto_0

    .line 114
    :pswitch_25
    sget-object p0, Labat;->S:Labat;

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :pswitch_26
    sget-object p0, Labat;->r:Labat;

    .line 118
    .line 119
    goto :goto_0

    .line 120
    :pswitch_27
    sget-object p0, Labat;->G:Labat;

    .line 121
    .line 122
    goto :goto_0

    .line 123
    :pswitch_28
    sget-object p0, Labat;->s:Labat;

    .line 124
    .line 125
    goto :goto_0

    .line 126
    :pswitch_29
    sget-object p0, Labat;->o:Labat;

    .line 127
    .line 128
    goto :goto_0

    .line 129
    :pswitch_2a
    sget-object p0, Labat;->n:Labat;

    .line 130
    .line 131
    goto :goto_0

    .line 132
    :pswitch_2b
    sget-object p0, Labat;->m:Labat;

    .line 133
    .line 134
    goto :goto_0

    .line 135
    :pswitch_2c
    sget-object p0, Labat;->k:Labat;

    .line 136
    .line 137
    goto :goto_0

    .line 138
    :pswitch_2d
    sget-object p0, Labat;->g:Labat;

    .line 139
    .line 140
    goto :goto_0

    .line 141
    :pswitch_2e
    sget-object p0, Labat;->f:Labat;

    .line 142
    .line 143
    goto :goto_0

    .line 144
    :pswitch_2f
    sget-object p0, Labat;->d:Labat;

    .line 145
    .line 146
    goto :goto_0

    .line 147
    :pswitch_30
    sget-object p0, Labat;->c:Labat;

    .line 148
    .line 149
    goto :goto_0

    .line 150
    :pswitch_31
    sget-object p0, Labat;->b:Labat;

    .line 151
    .line 152
    goto :goto_0

    .line 153
    :pswitch_32
    sget-object p0, Labat;->a:Labat;

    .line 154
    .line 155
    :goto_0
    return-object p0

    .line 156
    nop

    .line 157
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_32
        :pswitch_31
        :pswitch_30
        :pswitch_2f
        :pswitch_2e
        :pswitch_2d
        :pswitch_0
        :pswitch_2c
        :pswitch_2b
        :pswitch_2a
        :pswitch_29
        :pswitch_28
        :pswitch_27
        :pswitch_26
        :pswitch_25
        :pswitch_24
        :pswitch_23
        :pswitch_0
        :pswitch_22
        :pswitch_21
        :pswitch_20
        :pswitch_1f
        :pswitch_1e
        :pswitch_1d
        :pswitch_0
        :pswitch_1c
        :pswitch_0
        :pswitch_1b
        :pswitch_1a
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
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
    .end packed-switch
.end method

.method public static values()[Labat;
    .locals 1

    .line 1
    sget-object v0, Labat;->Z:[Labat;

    .line 2
    .line 3
    invoke-virtual {v0}, [Labat;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Labat;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Labat;->Y:Labat;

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
    iget p0, p0, Labat;->aa:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Labat;->aa:I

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
