.class public final enum Lsna;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum A:Lsna;

.field public static final enum B:Lsna;

.field public static final enum C:Lsna;

.field public static final enum D:Lsna;

.field public static final enum E:Lsna;

.field public static final enum F:Lsna;

.field public static final enum G:Lsna;

.field public static final enum H:Lsna;

.field public static final enum I:Lsna;

.field public static final enum J:Lsna;

.field public static final enum K:Lsna;

.field public static final enum L:Lsna;

.field public static final enum M:Lsna;

.field public static final enum N:Lsna;

.field public static final enum O:Lsna;

.field public static final enum P:Lsna;

.field public static final enum Q:Lsna;

.field public static final enum R:Lsna;

.field public static final enum S:Lsna;

.field public static final enum T:Lsna;

.field public static final enum U:Lsna;

.field public static final enum V:Lsna;

.field public static final enum W:Lsna;

.field private static final synthetic Z:[Lsna;

.field public static final enum a:Lsna;

.field public static final enum b:Lsna;

.field public static final enum c:Lsna;

.field public static final enum d:Lsna;

.field public static final enum e:Lsna;

.field public static final enum f:Lsna;

.field public static final enum g:Lsna;

.field public static final enum h:Lsna;

.field public static final enum i:Lsna;

.field public static final enum j:Lsna;

.field public static final enum k:Lsna;

.field public static final enum l:Lsna;

.field public static final enum m:Lsna;

.field public static final enum n:Lsna;

.field public static final enum o:Lsna;

.field public static final enum p:Lsna;

.field public static final enum q:Lsna;

.field public static final enum r:Lsna;

.field public static final enum s:Lsna;

.field public static final enum t:Lsna;

.field public static final enum u:Lsna;

.field public static final enum v:Lsna;

.field public static final enum w:Lsna;

.field public static final enum x:Lsna;

.field public static final enum y:Lsna;

.field public static final enum z:Lsna;


# instance fields
.field public final X:I

.field public final Y:Z


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lsna;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lsna;->a:Lsna;

    .line 10
    .line 11
    const/16 v1, 0x31

    .line 12
    .line 13
    new-array v1, v1, [Lsna;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lsna;

    .line 18
    .line 19
    const-string v3, "TIMEOUT"

    .line 20
    .line 21
    const/4 v4, 0x1

    .line 22
    invoke-direct {v0, v3, v4, v4, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lsna;->b:Lsna;

    .line 26
    .line 27
    aput-object v0, v1, v4

    .line 28
    .line 29
    new-instance v0, Lsna;

    .line 30
    .line 31
    const-string v3, "USER_TERMINATED"

    .line 32
    .line 33
    const/4 v5, 0x2

    .line 34
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lsna;->c:Lsna;

    .line 38
    .line 39
    aput-object v0, v1, v5

    .line 40
    .line 41
    new-instance v0, Lsna;

    .line 42
    .line 43
    const-string v3, "RECOGNITION_ERROR"

    .line 44
    .line 45
    const/4 v5, 0x3

    .line 46
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lsna;->d:Lsna;

    .line 50
    .line 51
    aput-object v0, v1, v5

    .line 52
    .line 53
    new-instance v0, Lsna;

    .line 54
    .line 55
    const-string v3, "RECOGNITION_NETWORK_ERROR"

    .line 56
    .line 57
    const/4 v5, 0x4

    .line 58
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lsna;->e:Lsna;

    .line 62
    .line 63
    aput-object v0, v1, v5

    .line 64
    .line 65
    new-instance v0, Lsna;

    .line 66
    .line 67
    const-string v3, "RECOGNITION_SERVER_PROTOCOL_ERROR"

    .line 68
    .line 69
    const/4 v5, 0x5

    .line 70
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lsna;->f:Lsna;

    .line 74
    .line 75
    aput-object v0, v1, v5

    .line 76
    .line 77
    new-instance v0, Lsna;

    .line 78
    .line 79
    const-string v3, "RECOGNITION_AUDIO_ERROR"

    .line 80
    .line 81
    const/4 v5, 0x6

    .line 82
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lsna;->g:Lsna;

    .line 86
    .line 87
    aput-object v0, v1, v5

    .line 88
    .line 89
    new-instance v0, Lsna;

    .line 90
    .line 91
    const-string v3, "AUDIO_FOCUS_FAILURE"

    .line 92
    .line 93
    const/4 v5, 0x7

    .line 94
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lsna;->h:Lsna;

    .line 98
    .line 99
    aput-object v0, v1, v5

    .line 100
    .line 101
    new-instance v0, Lsna;

    .line 102
    .line 103
    const-string v3, "INITIALIZATION_ERROR"

    .line 104
    .line 105
    const/16 v5, 0x8

    .line 106
    .line 107
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Lsna;->i:Lsna;

    .line 111
    .line 112
    aput-object v0, v1, v5

    .line 113
    .line 114
    new-instance v0, Lsna;

    .line 115
    .line 116
    const-string v3, "NGA_DICTATION_STOPPED"

    .line 117
    .line 118
    const/16 v5, 0x9

    .line 119
    .line 120
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 121
    .line 122
    .line 123
    sput-object v0, Lsna;->j:Lsna;

    .line 124
    .line 125
    aput-object v0, v1, v5

    .line 126
    .line 127
    new-instance v0, Lsna;

    .line 128
    .line 129
    const-string v3, "END_OF_DATA"

    .line 130
    .line 131
    const/16 v5, 0xa

    .line 132
    .line 133
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 134
    .line 135
    .line 136
    sput-object v0, Lsna;->k:Lsna;

    .line 137
    .line 138
    aput-object v0, v1, v5

    .line 139
    .line 140
    new-instance v0, Lsna;

    .line 141
    .line 142
    const-string v3, "ONLY_ZEROS"

    .line 143
    .line 144
    const/16 v5, 0xb

    .line 145
    .line 146
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 147
    .line 148
    .line 149
    sput-object v0, Lsna;->l:Lsna;

    .line 150
    .line 151
    aput-object v0, v1, v5

    .line 152
    .line 153
    new-instance v0, Lsna;

    .line 154
    .line 155
    const-string v3, "SYSTEM_SILENCED"

    .line 156
    .line 157
    const/16 v5, 0xc

    .line 158
    .line 159
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 160
    .line 161
    .line 162
    sput-object v0, Lsna;->m:Lsna;

    .line 163
    .line 164
    aput-object v0, v1, v5

    .line 165
    .line 166
    new-instance v0, Lsna;

    .line 167
    .line 168
    const-string v3, "WEAR_RESTART_VOICE"

    .line 169
    .line 170
    const/16 v5, 0xd

    .line 171
    .line 172
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 173
    .line 174
    .line 175
    sput-object v0, Lsna;->n:Lsna;

    .line 176
    .line 177
    aput-object v0, v1, v5

    .line 178
    .line 179
    new-instance v0, Lsna;

    .line 180
    .line 181
    const-string v3, "KEYBOARD_CHANGE"

    .line 182
    .line 183
    const/16 v5, 0xe

    .line 184
    .line 185
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Lsna;->o:Lsna;

    .line 189
    .line 190
    aput-object v0, v1, v5

    .line 191
    .line 192
    new-instance v0, Lsna;

    .line 193
    .line 194
    const-string v3, "SELECTION_CHANGE"

    .line 195
    .line 196
    const/16 v5, 0xf

    .line 197
    .line 198
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 199
    .line 200
    .line 201
    sput-object v0, Lsna;->p:Lsna;

    .line 202
    .line 203
    aput-object v0, v1, v5

    .line 204
    .line 205
    new-instance v0, Lsna;

    .line 206
    .line 207
    const-string v3, "ABORT_COMPOSING"

    .line 208
    .line 209
    const/16 v5, 0x10

    .line 210
    .line 211
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 212
    .line 213
    .line 214
    sput-object v0, Lsna;->q:Lsna;

    .line 215
    .line 216
    aput-object v0, v1, v5

    .line 217
    .line 218
    new-instance v0, Lsna;

    .line 219
    .line 220
    const-string v3, "FACTORY_CHANGED"

    .line 221
    .line 222
    const/16 v5, 0x11

    .line 223
    .line 224
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 225
    .line 226
    .line 227
    sput-object v0, Lsna;->r:Lsna;

    .line 228
    .line 229
    aput-object v0, v1, v5

    .line 230
    .line 231
    new-instance v0, Lsna;

    .line 232
    .line 233
    const-string v3, "VOICE_INPUT_HANDLER_CHANGE"

    .line 234
    .line 235
    const/16 v5, 0x12

    .line 236
    .line 237
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 238
    .line 239
    .line 240
    sput-object v0, Lsna;->s:Lsna;

    .line 241
    .line 242
    aput-object v0, v1, v5

    .line 243
    .line 244
    new-instance v0, Lsna;

    .line 245
    .line 246
    const-string v3, "MIC_TAP"

    .line 247
    .line 248
    const/16 v5, 0x13

    .line 249
    .line 250
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 251
    .line 252
    .line 253
    sput-object v0, Lsna;->t:Lsna;

    .line 254
    .line 255
    aput-object v0, v1, v5

    .line 256
    .line 257
    new-instance v0, Lsna;

    .line 258
    .line 259
    const-string v3, "UNIVERSAL_DICTATION_FLAG_CHANGE"

    .line 260
    .line 261
    const/16 v5, 0x14

    .line 262
    .line 263
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 264
    .line 265
    .line 266
    sput-object v0, Lsna;->u:Lsna;

    .line 267
    .line 268
    aput-object v0, v1, v5

    .line 269
    .line 270
    new-instance v0, Lsna;

    .line 271
    .line 272
    const-string v3, "PREVIOUS_SESSION_NOT_CLOSE"

    .line 273
    .line 274
    const/16 v5, 0x15

    .line 275
    .line 276
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 277
    .line 278
    .line 279
    sput-object v0, Lsna;->v:Lsna;

    .line 280
    .line 281
    aput-object v0, v1, v5

    .line 282
    .line 283
    new-instance v0, Lsna;

    .line 284
    .line 285
    const-string v3, "UI_CLOSED"

    .line 286
    .line 287
    const/16 v5, 0x16

    .line 288
    .line 289
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 290
    .line 291
    .line 292
    sput-object v0, Lsna;->w:Lsna;

    .line 293
    .line 294
    const/16 v3, 0x16

    .line 295
    .line 296
    aput-object v0, v1, v3

    .line 297
    .line 298
    new-instance v0, Lsna;

    .line 299
    .line 300
    const-string v3, "RECEIVED_A11Y_TALKBACK_EVENT"

    .line 301
    .line 302
    const/16 v5, 0x17

    .line 303
    .line 304
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 305
    .line 306
    .line 307
    sput-object v0, Lsna;->x:Lsna;

    .line 308
    .line 309
    const/16 v3, 0x17

    .line 310
    .line 311
    aput-object v0, v1, v3

    .line 312
    .line 313
    new-instance v0, Lsna;

    .line 314
    .line 315
    const-string v3, "SHUTDOWN"

    .line 316
    .line 317
    const/16 v5, 0x18

    .line 318
    .line 319
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 320
    .line 321
    .line 322
    sput-object v0, Lsna;->y:Lsna;

    .line 323
    .line 324
    const/16 v3, 0x18

    .line 325
    .line 326
    aput-object v0, v1, v3

    .line 327
    .line 328
    new-instance v0, Lsna;

    .line 329
    .line 330
    const-string v3, "SHUTDOWN_ON_DEACTIVATE"

    .line 331
    .line 332
    const/16 v5, 0x19

    .line 333
    .line 334
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 335
    .line 336
    .line 337
    sput-object v0, Lsna;->z:Lsna;

    .line 338
    .line 339
    const/16 v3, 0x19

    .line 340
    .line 341
    aput-object v0, v1, v3

    .line 342
    .line 343
    new-instance v0, Lsna;

    .line 344
    .line 345
    const-string v3, "SHUTDOWN_DELAYED"

    .line 346
    .line 347
    const/16 v5, 0x1a

    .line 348
    .line 349
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 350
    .line 351
    .line 352
    sput-object v0, Lsna;->A:Lsna;

    .line 353
    .line 354
    const/16 v3, 0x1a

    .line 355
    .line 356
    aput-object v0, v1, v3

    .line 357
    .line 358
    new-instance v0, Lsna;

    .line 359
    .line 360
    const-string v3, "SHUTDOWN_LATIN_IME_ON_DEACTIVATE"

    .line 361
    .line 362
    const/16 v5, 0x1b

    .line 363
    .line 364
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 365
    .line 366
    .line 367
    sput-object v0, Lsna;->B:Lsna;

    .line 368
    .line 369
    const/16 v3, 0x1b

    .line 370
    .line 371
    aput-object v0, v1, v3

    .line 372
    .line 373
    new-instance v0, Lsna;

    .line 374
    .line 375
    const-string v3, "SHUTDOWN_AGENTIC_EXTENSION_ON_DEACTIVATE"

    .line 376
    .line 377
    const/16 v5, 0x1c

    .line 378
    .line 379
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 380
    .line 381
    .line 382
    sput-object v0, Lsna;->C:Lsna;

    .line 383
    .line 384
    const/16 v3, 0x1c

    .line 385
    .line 386
    aput-object v0, v1, v3

    .line 387
    .line 388
    new-instance v0, Lsna;

    .line 389
    .line 390
    const-string v3, "SHUTDOWN_UNIVERSAL_EXTENSION_ON_DEACTIVATE"

    .line 391
    .line 392
    const/16 v5, 0x1d

    .line 393
    .line 394
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 395
    .line 396
    .line 397
    sput-object v0, Lsna;->D:Lsna;

    .line 398
    .line 399
    const/16 v3, 0x1d

    .line 400
    .line 401
    aput-object v0, v1, v3

    .line 402
    .line 403
    new-instance v0, Lsna;

    .line 404
    .line 405
    const-string v3, "SHUTDOWN_HMM_PROCESSOR_ON_DEACTIVATE"

    .line 406
    .line 407
    const/16 v5, 0x1e

    .line 408
    .line 409
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 410
    .line 411
    .line 412
    sput-object v0, Lsna;->E:Lsna;

    .line 413
    .line 414
    const/16 v3, 0x1e

    .line 415
    .line 416
    aput-object v0, v1, v3

    .line 417
    .line 418
    new-instance v0, Lsna;

    .line 419
    .line 420
    const-string v3, "SHUTDOWN_SIMPLE_JAPANESE_IME_ON_DEACTIVATE"

    .line 421
    .line 422
    const/16 v5, 0x1f

    .line 423
    .line 424
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 425
    .line 426
    .line 427
    sput-object v0, Lsna;->F:Lsna;

    .line 428
    .line 429
    const/16 v3, 0x1f

    .line 430
    .line 431
    aput-object v0, v1, v3

    .line 432
    .line 433
    new-instance v0, Lsna;

    .line 434
    .line 435
    const-string v3, "SHUTDOWN_HANDWRITING_IME_ON_DEACTIVATE"

    .line 436
    .line 437
    const/16 v5, 0x20

    .line 438
    .line 439
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 440
    .line 441
    .line 442
    sput-object v0, Lsna;->G:Lsna;

    .line 443
    .line 444
    const/16 v3, 0x20

    .line 445
    .line 446
    aput-object v0, v1, v3

    .line 447
    .line 448
    new-instance v0, Lsna;

    .line 449
    .line 450
    const-string v3, "SHUTDOWN_SWITCHER_ON_DEACTIVATE"

    .line 451
    .line 452
    const/16 v5, 0x21

    .line 453
    .line 454
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 455
    .line 456
    .line 457
    sput-object v0, Lsna;->H:Lsna;

    .line 458
    .line 459
    const/16 v3, 0x21

    .line 460
    .line 461
    aput-object v0, v1, v3

    .line 462
    .line 463
    new-instance v0, Lsna;

    .line 464
    .line 465
    const-string v3, "SHUTDOWN_SWITCH_TO_FALLBACK"

    .line 466
    .line 467
    const/16 v5, 0x22

    .line 468
    .line 469
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 470
    .line 471
    .line 472
    sput-object v0, Lsna;->I:Lsna;

    .line 473
    .line 474
    const/16 v3, 0x22

    .line 475
    .line 476
    aput-object v0, v1, v3

    .line 477
    .line 478
    new-instance v0, Lsna;

    .line 479
    .line 480
    const-string v3, "SHUTDOWN_RESTORE_PRIMARY"

    .line 481
    .line 482
    const/16 v5, 0x23

    .line 483
    .line 484
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 485
    .line 486
    .line 487
    sput-object v0, Lsna;->J:Lsna;

    .line 488
    .line 489
    const/16 v3, 0x23

    .line 490
    .line 491
    aput-object v0, v1, v3

    .line 492
    .line 493
    new-instance v0, Lsna;

    .line 494
    .line 495
    const-string v3, "SHUTDOWN_NGA_ON_DEACTIVATE"

    .line 496
    .line 497
    const/16 v5, 0x24

    .line 498
    .line 499
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 500
    .line 501
    .line 502
    sput-object v0, Lsna;->K:Lsna;

    .line 503
    .line 504
    const/16 v3, 0x24

    .line 505
    .line 506
    aput-object v0, v1, v3

    .line 507
    .line 508
    new-instance v0, Lsna;

    .line 509
    .line 510
    const-string v3, "SHUTDOWN_NGA_INPUT_CONDITION_CHANGED"

    .line 511
    .line 512
    const/16 v5, 0x25

    .line 513
    .line 514
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 515
    .line 516
    .line 517
    sput-object v0, Lsna;->L:Lsna;

    .line 518
    .line 519
    const/16 v3, 0x25

    .line 520
    .line 521
    aput-object v0, v1, v3

    .line 522
    .line 523
    new-instance v0, Lsna;

    .line 524
    .line 525
    const-string v3, "SHUTDOWN_NGA_ON_CLOSE"

    .line 526
    .line 527
    const/16 v5, 0x26

    .line 528
    .line 529
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 530
    .line 531
    .line 532
    sput-object v0, Lsna;->M:Lsna;

    .line 533
    .line 534
    const/16 v3, 0x26

    .line 535
    .line 536
    aput-object v0, v1, v3

    .line 537
    .line 538
    new-instance v0, Lsna;

    .line 539
    .line 540
    const-string v3, "SHUTDOWN_AGENTIC_WRAPPER_ON_DEACTIVATE"

    .line 541
    .line 542
    const/16 v5, 0x27

    .line 543
    .line 544
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 545
    .line 546
    .line 547
    sput-object v0, Lsna;->N:Lsna;

    .line 548
    .line 549
    const/16 v3, 0x27

    .line 550
    .line 551
    aput-object v0, v1, v3

    .line 552
    .line 553
    new-instance v0, Lsna;

    .line 554
    .line 555
    const-string v3, "SHUTDOWN_VOICE_HANDLER_WRAPPER_ON_DEACTIVATE"

    .line 556
    .line 557
    const/16 v5, 0x28

    .line 558
    .line 559
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 560
    .line 561
    .line 562
    sput-object v0, Lsna;->O:Lsna;

    .line 563
    .line 564
    const/16 v3, 0x28

    .line 565
    .line 566
    aput-object v0, v1, v3

    .line 567
    .line 568
    new-instance v0, Lsna;

    .line 569
    .line 570
    const-string v3, "RESHOW_UI"

    .line 571
    .line 572
    const/16 v5, 0x29

    .line 573
    .line 574
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 575
    .line 576
    .line 577
    sput-object v0, Lsna;->P:Lsna;

    .line 578
    .line 579
    const/16 v3, 0x29

    .line 580
    .line 581
    aput-object v0, v1, v3

    .line 582
    .line 583
    new-instance v0, Lsna;

    .line 584
    .line 585
    const-string v3, "STOP_LISTENING"

    .line 586
    .line 587
    const/16 v5, 0x2a

    .line 588
    .line 589
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 590
    .line 591
    .line 592
    sput-object v0, Lsna;->Q:Lsna;

    .line 593
    .line 594
    const/16 v3, 0x2a

    .line 595
    .line 596
    aput-object v0, v1, v3

    .line 597
    .line 598
    new-instance v0, Lsna;

    .line 599
    .line 600
    const-string v3, "STOP_RECOGNITION"

    .line 601
    .line 602
    const/16 v5, 0x2b

    .line 603
    .line 604
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 605
    .line 606
    .line 607
    sput-object v0, Lsna;->R:Lsna;

    .line 608
    .line 609
    const/16 v3, 0x2b

    .line 610
    .line 611
    aput-object v0, v1, v3

    .line 612
    .line 613
    new-instance v0, Lsna;

    .line 614
    .line 615
    const-string v3, "UNHANDLED_KEY_CODE"

    .line 616
    .line 617
    const/16 v5, 0x2c

    .line 618
    .line 619
    invoke-direct {v0, v3, v5, v5, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 620
    .line 621
    .line 622
    sput-object v0, Lsna;->S:Lsna;

    .line 623
    .line 624
    const/16 v3, 0x2c

    .line 625
    .line 626
    aput-object v0, v1, v3

    .line 627
    .line 628
    new-instance v0, Lsna;

    .line 629
    .line 630
    const-string v3, "EMPTY_RESULT"

    .line 631
    .line 632
    const/16 v5, 0x2d

    .line 633
    .line 634
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 635
    .line 636
    .line 637
    sput-object v0, Lsna;->T:Lsna;

    .line 638
    .line 639
    const/16 v3, 0x2d

    .line 640
    .line 641
    aput-object v0, v1, v3

    .line 642
    .line 643
    new-instance v0, Lsna;

    .line 644
    .line 645
    const-string v3, "SAFETY_BLOCKAGE"

    .line 646
    .line 647
    const/16 v5, 0x2e

    .line 648
    .line 649
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 650
    .line 651
    .line 652
    sput-object v0, Lsna;->U:Lsna;

    .line 653
    .line 654
    const/16 v3, 0x2e

    .line 655
    .line 656
    aput-object v0, v1, v3

    .line 657
    .line 658
    new-instance v0, Lsna;

    .line 659
    .line 660
    const-string v3, "SERVER_QUOTA_DRAINED"

    .line 661
    .line 662
    const/16 v5, 0x2f

    .line 663
    .line 664
    invoke-direct {v0, v3, v5, v5, v4}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 665
    .line 666
    .line 667
    sput-object v0, Lsna;->V:Lsna;

    .line 668
    .line 669
    const/16 v3, 0x2f

    .line 670
    .line 671
    aput-object v0, v1, v3

    .line 672
    .line 673
    new-instance v0, Lsna;

    .line 674
    .line 675
    const-string v3, "OTHER"

    .line 676
    .line 677
    const/16 v4, 0x30

    .line 678
    .line 679
    invoke-direct {v0, v3, v4, v4, v2}, Lsna;-><init>(Ljava/lang/String;IIZ)V

    .line 680
    .line 681
    .line 682
    sput-object v0, Lsna;->W:Lsna;

    .line 683
    .line 684
    const/16 v2, 0x30

    .line 685
    .line 686
    aput-object v0, v1, v2

    .line 687
    .line 688
    sput-object v1, Lsna;->Z:[Lsna;

    .line 689
    .line 690
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IIZ)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lsna;->X:I

    .line 5
    .line 6
    iput-boolean p4, p0, Lsna;->Y:Z

    .line 7
    .line 8
    return-void
.end method

.method public static values()[Lsna;
    .locals 1

    .line 1
    sget-object v0, Lsna;->Z:[Lsna;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lsna;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lsna;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    sget-object v0, Lsna;->e:Lsna;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lsna;->f:Lsna;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lsna;->g:Lsna;

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Lsna;->d:Lsna;

    .line 14
    .line 15
    if-eq p0, v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Lsna;->i:Lsna;

    .line 18
    .line 19
    if-eq p0, v0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method
