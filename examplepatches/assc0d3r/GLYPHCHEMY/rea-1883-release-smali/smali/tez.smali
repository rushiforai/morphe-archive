.class public final enum Ltez;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum A:Ltez;

.field public static final enum B:Ltez;

.field public static final enum C:Ltez;

.field private static final synthetic D:[Ltez;

.field public static final enum a:Ltez;

.field public static final enum b:Ltez;

.field public static final enum c:Ltez;

.field public static final enum d:Ltez;

.field public static final enum e:Ltez;

.field public static final enum f:Ltez;

.field public static final enum g:Ltez;

.field public static final enum h:Ltez;

.field public static final enum i:Ltez;

.field public static final enum j:Ltez;

.field public static final enum k:Ltez;

.field public static final enum l:Ltez;

.field public static final enum m:Ltez;

.field public static final enum n:Ltez;

.field public static final enum o:Ltez;

.field public static final enum p:Ltez;

.field public static final enum q:Ltez;

.field public static final enum r:Ltez;

.field public static final enum s:Ltez;

.field public static final enum t:Ltez;

.field public static final enum u:Ltez;

.field public static final enum v:Ltez;

.field public static final enum w:Ltez;

.field public static final enum x:Ltez;

.field public static final enum y:Ltez;

.field public static final enum z:Ltez;


# instance fields
.field private final E:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 15

    .line 1
    new-instance v0, Ltez;

    .line 2
    .line 3
    const-string v1, "NGA_LAST_PARTIAL_TO_FINAL_TEXT_TIME"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "VoiceInput.NGA.lastPartialToFinalText-time"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Ltez;->a:Ltez;

    .line 12
    .line 13
    new-instance v1, Ltez;

    .line 14
    .line 15
    const-string v3, "NGA_AG_LAST_PARTIAL_TO_FINAL_TEXT_TIME"

    .line 16
    .line 17
    const/4 v4, 0x1

    .line 18
    const-string v5, "VoiceInput.AG.lastPartialToFinalText-time"

    .line 19
    .line 20
    invoke-direct {v1, v3, v4, v5}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 21
    .line 22
    .line 23
    sput-object v1, Ltez;->b:Ltez;

    .line 24
    .line 25
    const/16 v3, 0x1d

    .line 26
    .line 27
    new-array v3, v3, [Ltez;

    .line 28
    .line 29
    aput-object v1, v3, v4

    .line 30
    .line 31
    new-instance v1, Ltez;

    .line 32
    .line 33
    const-string v4, "NGA_LAST_PARTIAL_TO_FINAL_TEXT_TEXTAWARE_TIME"

    .line 34
    .line 35
    const/4 v5, 0x2

    .line 36
    const-string v6, "VoiceInput.NGA.lastPartialToFinalText-textAwareTime"

    .line 37
    .line 38
    invoke-direct {v1, v4, v5, v6}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 39
    .line 40
    .line 41
    sput-object v1, Ltez;->c:Ltez;

    .line 42
    .line 43
    aput-object v1, v3, v5

    .line 44
    .line 45
    new-instance v1, Ltez;

    .line 46
    .line 47
    const-string v4, "NGA_AG_LAST_PARTIAL_TO_FINAL_TEXT_TEXTAWARE_TIME"

    .line 48
    .line 49
    const/4 v5, 0x3

    .line 50
    const-string v6, "VoiceInput.AG.lastPartialToFinalText-textAwareTime"

    .line 51
    .line 52
    invoke-direct {v1, v4, v5, v6}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 53
    .line 54
    .line 55
    sput-object v1, Ltez;->d:Ltez;

    .line 56
    .line 57
    aput-object v1, v3, v5

    .line 58
    .line 59
    new-instance v1, Ltez;

    .line 60
    .line 61
    const-string v4, "NGA_SPEECH_END_TO_FINAL_TEXT_TIME"

    .line 62
    .line 63
    const/4 v5, 0x4

    .line 64
    const-string v6, "VoiceInput.NGA.speechEndToFinalText-time"

    .line 65
    .line 66
    invoke-direct {v1, v4, v5, v6}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 67
    .line 68
    .line 69
    sput-object v1, Ltez;->e:Ltez;

    .line 70
    .line 71
    new-instance v4, Ltez;

    .line 72
    .line 73
    const-string v6, "NGA_AG_SPEECH_END_TO_FINAL_TEXT_TIME"

    .line 74
    .line 75
    const/4 v7, 0x5

    .line 76
    const-string v8, "VoiceInput.AG.speechEndToFinalText-time"

    .line 77
    .line 78
    invoke-direct {v4, v6, v7, v8}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 79
    .line 80
    .line 81
    sput-object v4, Ltez;->f:Ltez;

    .line 82
    .line 83
    aput-object v4, v3, v7

    .line 84
    .line 85
    new-instance v4, Ltez;

    .line 86
    .line 87
    const-string v6, "NGA_SPEECH_END_TO_FINAL_TEXT_TEXTAWARE_TIME"

    .line 88
    .line 89
    const/4 v7, 0x6

    .line 90
    const-string v8, "VoiceInput.NGA.speechEndToFinalText-textAwareTime"

    .line 91
    .line 92
    invoke-direct {v4, v6, v7, v8}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 93
    .line 94
    .line 95
    sput-object v4, Ltez;->g:Ltez;

    .line 96
    .line 97
    aput-object v4, v3, v7

    .line 98
    .line 99
    new-instance v4, Ltez;

    .line 100
    .line 101
    const-string v6, "NGA_AG_SPEECH_END_TO_FINAL_TEXT_TEXTAWARE_TIME"

    .line 102
    .line 103
    const/4 v7, 0x7

    .line 104
    const-string v8, "VoiceInput.AG.speechEndToFinalText-textAwareTime"

    .line 105
    .line 106
    invoke-direct {v4, v6, v7, v8}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 107
    .line 108
    .line 109
    sput-object v4, Ltez;->h:Ltez;

    .line 110
    .line 111
    aput-object v4, v3, v7

    .line 112
    .line 113
    new-instance v4, Ltez;

    .line 114
    .line 115
    const-string v6, "NEW_RD_SPEECH_START_TO_FIRST_TEXT_TIME"

    .line 116
    .line 117
    const/16 v7, 0x8

    .line 118
    .line 119
    const-string v8, "VoiceInput.NewRD.speechStartToFirstText-time"

    .line 120
    .line 121
    invoke-direct {v4, v6, v7, v8}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 122
    .line 123
    .line 124
    sput-object v4, Ltez;->i:Ltez;

    .line 125
    .line 126
    aput-object v4, v3, v7

    .line 127
    .line 128
    new-instance v4, Ltez;

    .line 129
    .line 130
    const-string v6, "NEW_RD_S3_SPEECH_START_TO_FIRST_TEXT_TIME"

    .line 131
    .line 132
    const/16 v7, 0x9

    .line 133
    .line 134
    const-string v8, "VoiceInput.NewRD.S3.speechStartToFirstText-time"

    .line 135
    .line 136
    invoke-direct {v4, v6, v7, v8}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 137
    .line 138
    .line 139
    sput-object v4, Ltez;->j:Ltez;

    .line 140
    .line 141
    new-instance v6, Ltez;

    .line 142
    .line 143
    const-string v8, "NEW_RD_ON_DEVICE_SPEECH_START_TO_FIRST_TEXT_TIME"

    .line 144
    .line 145
    const/16 v9, 0xa

    .line 146
    .line 147
    const-string v10, "VoiceInput.NewRD.OnDevice.speechStartToFirstText-time"

    .line 148
    .line 149
    invoke-direct {v6, v8, v9, v10}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 150
    .line 151
    .line 152
    sput-object v6, Ltez;->k:Ltez;

    .line 153
    .line 154
    aput-object v6, v3, v9

    .line 155
    .line 156
    new-instance v6, Ltez;

    .line 157
    .line 158
    const-string v8, "NEW_RD_LAST_PARTIAL_TO_FINAL_TEXT_TIME"

    .line 159
    .line 160
    const/16 v9, 0xb

    .line 161
    .line 162
    const-string v10, "VoiceInput.NewRD.lastPartialToFinalText-time"

    .line 163
    .line 164
    invoke-direct {v6, v8, v9, v10}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 165
    .line 166
    .line 167
    sput-object v6, Ltez;->l:Ltez;

    .line 168
    .line 169
    aput-object v6, v3, v9

    .line 170
    .line 171
    new-instance v6, Ltez;

    .line 172
    .line 173
    const-string v8, "NEW_RD_S3_LAST_PARTIAL_TO_FINAL_TEXT_TIME"

    .line 174
    .line 175
    const/16 v9, 0xc

    .line 176
    .line 177
    const-string v10, "VoiceInput.NewRD.S3.lastPartialToFinalText-time"

    .line 178
    .line 179
    invoke-direct {v6, v8, v9, v10}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 180
    .line 181
    .line 182
    sput-object v6, Ltez;->m:Ltez;

    .line 183
    .line 184
    new-instance v8, Ltez;

    .line 185
    .line 186
    const-string v10, "NEW_RD_ON_DEVICE_LAST_PARTIAL_TO_FINAL_TEXT_TIME"

    .line 187
    .line 188
    const/16 v11, 0xd

    .line 189
    .line 190
    const-string v12, "VoiceInput.NewRD.OnDevice.lastPartialToFinalText-time"

    .line 191
    .line 192
    invoke-direct {v8, v10, v11, v12}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 193
    .line 194
    .line 195
    sput-object v8, Ltez;->n:Ltez;

    .line 196
    .line 197
    aput-object v8, v3, v11

    .line 198
    .line 199
    new-instance v8, Ltez;

    .line 200
    .line 201
    const-string v10, "VoiceInput.NewRD.speechEndToFinalText-time"

    .line 202
    .line 203
    const-string v11, "NEW_RD_SPEECH_END_TO_FINAL_TEXT_TIME"

    .line 204
    .line 205
    const/16 v12, 0xe

    .line 206
    .line 207
    invoke-direct {v8, v11, v12, v10}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 208
    .line 209
    .line 210
    sput-object v8, Ltez;->o:Ltez;

    .line 211
    .line 212
    aput-object v8, v3, v12

    .line 213
    .line 214
    new-instance v8, Ltez;

    .line 215
    .line 216
    const-string v10, "NEW_RD_S3_SPEECH_END_TO_FINAL_TEXT_TIME"

    .line 217
    .line 218
    const/16 v11, 0xf

    .line 219
    .line 220
    const-string v12, "VoiceInput.NewRD.S3.speechEndToFinalText-time"

    .line 221
    .line 222
    invoke-direct {v8, v10, v11, v12}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 223
    .line 224
    .line 225
    sput-object v8, Ltez;->p:Ltez;

    .line 226
    .line 227
    new-instance v10, Ltez;

    .line 228
    .line 229
    const-string v12, "NEW_RD_ON_DEVICE_SPEECH_END_TO_FINAL_TEXT_TIME"

    .line 230
    .line 231
    const/16 v13, 0x10

    .line 232
    .line 233
    const-string v14, "VoiceInput.NewRD.OnDevice.speechEndToFinalText-time"

    .line 234
    .line 235
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 236
    .line 237
    .line 238
    sput-object v10, Ltez;->q:Ltez;

    .line 239
    .line 240
    aput-object v10, v3, v13

    .line 241
    .line 242
    new-instance v10, Ltez;

    .line 243
    .line 244
    const-string v12, "SD_SPEECH_START_TO_FIRST_TEXT_TIME"

    .line 245
    .line 246
    const/16 v13, 0x11

    .line 247
    .line 248
    const-string v14, "VoiceInput.SD.speechStartToFirstText-time"

    .line 249
    .line 250
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 251
    .line 252
    .line 253
    sput-object v10, Ltez;->r:Ltez;

    .line 254
    .line 255
    aput-object v10, v3, v13

    .line 256
    .line 257
    new-instance v10, Ltez;

    .line 258
    .line 259
    const-string v12, "VOICE_IME_AUDIO_FOCUS_REQUEST_TO_GRANTED"

    .line 260
    .line 261
    const/16 v13, 0x12

    .line 262
    .line 263
    const-string v14, "VoiceInput.SD.AudioFocusRequestToGranted"

    .line 264
    .line 265
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 266
    .line 267
    .line 268
    sput-object v10, Ltez;->s:Ltez;

    .line 269
    .line 270
    aput-object v10, v3, v13

    .line 271
    .line 272
    new-instance v10, Ltez;

    .line 273
    .line 274
    const-string v12, "VOICE_IME_AUDIO_FOCUS_GRANTED_TO_START_SOUND_PLAY"

    .line 275
    .line 276
    const/16 v13, 0x13

    .line 277
    .line 278
    const-string v14, "VoiceInput.SD.AudioFocusGrantedToStartSoundPlay"

    .line 279
    .line 280
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 281
    .line 282
    .line 283
    sput-object v10, Ltez;->t:Ltez;

    .line 284
    .line 285
    aput-object v10, v3, v13

    .line 286
    .line 287
    new-instance v10, Ltez;

    .line 288
    .line 289
    const-string v12, "VOICE_IME_START_SOUND_PLAY_DURATION"

    .line 290
    .line 291
    const/16 v13, 0x14

    .line 292
    .line 293
    const-string v14, "VoiceInput.SD.StartSoundPlayDuration"

    .line 294
    .line 295
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 296
    .line 297
    .line 298
    sput-object v10, Ltez;->u:Ltez;

    .line 299
    .line 300
    aput-object v10, v3, v13

    .line 301
    .line 302
    new-instance v10, Ltez;

    .line 303
    .line 304
    const-string v12, "VOICE_IME_AUDIO_FOCUS_GRANTED_TO_START_LISTENING"

    .line 305
    .line 306
    const/16 v13, 0x15

    .line 307
    .line 308
    const-string v14, "VoiceInput.SD.AudioFocusGrantedToStartListening"

    .line 309
    .line 310
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 311
    .line 312
    .line 313
    sput-object v10, Ltez;->v:Ltez;

    .line 314
    .line 315
    aput-object v10, v3, v13

    .line 316
    .line 317
    new-instance v10, Ltez;

    .line 318
    .line 319
    const-string v12, "VOICE_IME_MIC_OPEN_TO_START_LISTENING"

    .line 320
    .line 321
    const/16 v13, 0x16

    .line 322
    .line 323
    const-string v14, "VoiceInput.SD.MicOpenToStartListening"

    .line 324
    .line 325
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 326
    .line 327
    .line 328
    sput-object v10, Ltez;->w:Ltez;

    .line 329
    .line 330
    const/16 v12, 0x16

    .line 331
    .line 332
    aput-object v10, v3, v12

    .line 333
    .line 334
    new-instance v10, Ltez;

    .line 335
    .line 336
    const-string v12, "SMART_DICTATION_INITIALIZING_LATENCY"

    .line 337
    .line 338
    const/16 v13, 0x17

    .line 339
    .line 340
    const-string v14, "Dictation.Initializing.Overall.Latency"

    .line 341
    .line 342
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 343
    .line 344
    .line 345
    sput-object v10, Ltez;->x:Ltez;

    .line 346
    .line 347
    const/16 v12, 0x17

    .line 348
    .line 349
    aput-object v10, v3, v12

    .line 350
    .line 351
    new-instance v10, Ltez;

    .line 352
    .line 353
    const-string v12, "SMART_DICTATION_ASR_INITIALIZING_LATENCY"

    .line 354
    .line 355
    const/16 v13, 0x18

    .line 356
    .line 357
    const-string v14, "Dictation.Initializing.Asr.Latency"

    .line 358
    .line 359
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 360
    .line 361
    .line 362
    sput-object v10, Ltez;->y:Ltez;

    .line 363
    .line 364
    const/16 v12, 0x18

    .line 365
    .line 366
    aput-object v10, v3, v12

    .line 367
    .line 368
    new-instance v10, Ltez;

    .line 369
    .line 370
    const-string v12, "SMART_DICTATION_ASR_INITIALIZING_LATENCY_SD"

    .line 371
    .line 372
    const/16 v13, 0x19

    .line 373
    .line 374
    const-string v14, "Dictation.Initializing.Asr.Latency.Sd"

    .line 375
    .line 376
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 377
    .line 378
    .line 379
    sput-object v10, Ltez;->z:Ltez;

    .line 380
    .line 381
    const/16 v12, 0x19

    .line 382
    .line 383
    aput-object v10, v3, v12

    .line 384
    .line 385
    new-instance v10, Ltez;

    .line 386
    .line 387
    const-string v12, "SMART_DICTATION_ASR_INITIALIZING_LATENCY_SD_AG"

    .line 388
    .line 389
    const/16 v13, 0x1a

    .line 390
    .line 391
    const-string v14, "Dictation.Initializing.Asr.Latency.SdAg"

    .line 392
    .line 393
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 394
    .line 395
    .line 396
    sput-object v10, Ltez;->A:Ltez;

    .line 397
    .line 398
    const/16 v12, 0x1a

    .line 399
    .line 400
    aput-object v10, v3, v12

    .line 401
    .line 402
    new-instance v10, Ltez;

    .line 403
    .line 404
    const-string v12, "SMART_DICTATION_ASR_INITIALIZING_LATENCY_RD_S3"

    .line 405
    .line 406
    const/16 v13, 0x1b

    .line 407
    .line 408
    const-string v14, "Dictation.Initializing.Asr.Latency.RdS3"

    .line 409
    .line 410
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 411
    .line 412
    .line 413
    sput-object v10, Ltez;->B:Ltez;

    .line 414
    .line 415
    const/16 v12, 0x1b

    .line 416
    .line 417
    aput-object v10, v3, v12

    .line 418
    .line 419
    new-instance v10, Ltez;

    .line 420
    .line 421
    const-string v12, "SMART_DICTATION_ASR_INITIALIZING_LATENCY_RD_FALLBACK"

    .line 422
    .line 423
    const/16 v13, 0x1c

    .line 424
    .line 425
    const-string v14, "Dictation.Initializing.Asr.Latency.RdFallback"

    .line 426
    .line 427
    invoke-direct {v10, v12, v13, v14}, Ltez;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 428
    .line 429
    .line 430
    sput-object v10, Ltez;->C:Ltez;

    .line 431
    .line 432
    aput-object v0, v3, v2

    .line 433
    .line 434
    aput-object v1, v3, v5

    .line 435
    .line 436
    aput-object v4, v3, v7

    .line 437
    .line 438
    aput-object v6, v3, v9

    .line 439
    .line 440
    aput-object v8, v3, v11

    .line 441
    .line 442
    const/16 v2, 0x1c

    .line 443
    .line 444
    aput-object v10, v3, v2

    .line 445
    .line 446
    sput-object v3, Ltez;->D:[Ltez;

    .line 447
    .line 448
    invoke-static {v0, v1, v4, v6, v8}, Lwyx;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 449
    .line 450
    .line 451
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Ltez;->E:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ltez;
    .locals 1

    .line 1
    sget-object v0, Ltez;->D:[Ltez;

    .line 2
    .line 3
    invoke-virtual {v0}, [Ltez;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ltez;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/4 p0, -0x1

    .line 2
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ltez;->E:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
