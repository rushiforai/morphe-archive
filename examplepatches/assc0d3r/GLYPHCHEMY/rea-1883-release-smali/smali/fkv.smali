.class public final enum Lfkv;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum A:Lfkv;

.field public static final enum B:Lfkv;

.field public static final enum C:Lfkv;

.field public static final enum D:Lfkv;

.field public static final enum E:Lfkv;

.field public static final enum F:Lfkv;

.field public static final enum G:Lfkv;

.field public static final enum H:Lfkv;

.field public static final enum I:Lfkv;

.field public static final enum J:Lfkv;

.field public static final enum K:Lfkv;

.field public static final enum L:Lfkv;

.field public static final enum M:Lfkv;

.field public static final enum N:Lfkv;

.field public static final enum O:Lfkv;

.field public static final enum P:Lfkv;

.field public static final enum Q:Lfkv;

.field public static final enum R:Lfkv;

.field public static final enum S:Lfkv;

.field public static final enum T:Lfkv;

.field public static final enum U:Lfkv;

.field public static final enum V:Lfkv;

.field public static final enum W:Lfkv;

.field public static final enum X:Lfkv;

.field private static final synthetic Y:[Lfkv;

.field public static final enum a:Lfkv;

.field public static final enum b:Lfkv;

.field public static final enum c:Lfkv;

.field public static final enum d:Lfkv;

.field public static final enum e:Lfkv;

.field public static final enum f:Lfkv;

.field public static final enum g:Lfkv;

.field public static final enum h:Lfkv;

.field public static final enum i:Lfkv;

.field public static final enum j:Lfkv;

.field public static final enum k:Lfkv;

.field public static final enum l:Lfkv;

.field public static final enum m:Lfkv;

.field public static final enum n:Lfkv;

.field public static final enum o:Lfkv;

.field public static final enum p:Lfkv;

.field public static final enum q:Lfkv;

.field public static final enum r:Lfkv;

.field public static final enum s:Lfkv;

.field public static final enum t:Lfkv;

.field public static final enum u:Lfkv;

.field public static final enum v:Lfkv;

.field public static final enum w:Lfkv;

.field public static final enum x:Lfkv;

.field public static final enum y:Lfkv;

.field public static final enum z:Lfkv;


# instance fields
.field private final Z:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lfkv;

    .line 2
    .line 3
    const-string v1, "USER_RETRY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Lfkv;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lfkv;->a:Lfkv;

    .line 10
    .line 11
    const/16 v1, 0x32

    .line 12
    .line 13
    new-array v1, v1, [Lfkv;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lfkv;

    .line 18
    .line 19
    const-string v2, "JETSON_SESSION_END"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3}, Lfkv;-><init>(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lfkv;->b:Lfkv;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lfkv;

    .line 30
    .line 31
    const-string v2, "JETSON_SESSION_COMMIT_TEXT"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3}, Lfkv;-><init>(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lfkv;->c:Lfkv;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lfkv;

    .line 42
    .line 43
    const-string v2, "JETSON_SESSION_WORD_COUNT"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    const-string v4, "VoiceInput.Jetson.SessionWords"

    .line 47
    .line 48
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 49
    .line 50
    .line 51
    sput-object v0, Lfkv;->d:Lfkv;

    .line 52
    .line 53
    aput-object v0, v1, v3

    .line 54
    .line 55
    new-instance v0, Lfkv;

    .line 56
    .line 57
    const-string v2, "JETSON_REJECTED_SESSION_WORD_COUNT"

    .line 58
    .line 59
    const/4 v3, 0x4

    .line 60
    const-string v4, "VoiceInput.Jetson.SessionRejectedWords"

    .line 61
    .line 62
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 63
    .line 64
    .line 65
    sput-object v0, Lfkv;->e:Lfkv;

    .line 66
    .line 67
    aput-object v0, v1, v3

    .line 68
    .line 69
    new-instance v0, Lfkv;

    .line 70
    .line 71
    const-string v2, "AGENTIC_DICTATION_INPUT_CONTEXT_CLEARED"

    .line 72
    .line 73
    const/4 v3, 0x5

    .line 74
    const-string v4, "VoiceInput.Jetson.InputContextCleared"

    .line 75
    .line 76
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 77
    .line 78
    .line 79
    sput-object v0, Lfkv;->f:Lfkv;

    .line 80
    .line 81
    aput-object v0, v1, v3

    .line 82
    .line 83
    new-instance v0, Lfkv;

    .line 84
    .line 85
    const-string v2, "AGENTIC_DICTATION_TEXT_COMMIT"

    .line 86
    .line 87
    const/4 v3, 0x6

    .line 88
    invoke-direct {v0, v2, v3}, Lfkv;-><init>(Ljava/lang/String;I)V

    .line 89
    .line 90
    .line 91
    sput-object v0, Lfkv;->g:Lfkv;

    .line 92
    .line 93
    aput-object v0, v1, v3

    .line 94
    .line 95
    new-instance v0, Lfkv;

    .line 96
    .line 97
    const-string v2, "AGENTIC_DICTATION_VOICE_TURN"

    .line 98
    .line 99
    const/4 v3, 0x7

    .line 100
    invoke-direct {v0, v2, v3}, Lfkv;-><init>(Ljava/lang/String;I)V

    .line 101
    .line 102
    .line 103
    sput-object v0, Lfkv;->h:Lfkv;

    .line 104
    .line 105
    aput-object v0, v1, v3

    .line 106
    .line 107
    new-instance v0, Lfkv;

    .line 108
    .line 109
    const-string v2, "JETSON_ACCEPTED_LAST_SESSION_WORD_COUNT"

    .line 110
    .line 111
    const/16 v3, 0x8

    .line 112
    .line 113
    const-string v4, "VoiceInput.Jetson.LastSessionAcceptedWords"

    .line 114
    .line 115
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 116
    .line 117
    .line 118
    sput-object v0, Lfkv;->i:Lfkv;

    .line 119
    .line 120
    aput-object v0, v1, v3

    .line 121
    .line 122
    new-instance v0, Lfkv;

    .line 123
    .line 124
    const-string v2, "JETSON_REJECTED_LAST_SESSION_WORD_COUNT"

    .line 125
    .line 126
    const/16 v3, 0x9

    .line 127
    .line 128
    const-string v4, "VoiceInput.Jetson.LastSessionRejectedWords"

    .line 129
    .line 130
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 131
    .line 132
    .line 133
    sput-object v0, Lfkv;->j:Lfkv;

    .line 134
    .line 135
    aput-object v0, v1, v3

    .line 136
    .line 137
    new-instance v0, Lfkv;

    .line 138
    .line 139
    const-string v2, "JETSON_LITE_LAST_SESSION_IS_ACCEPTED"

    .line 140
    .line 141
    const/16 v3, 0xa

    .line 142
    .line 143
    const-string v4, "VoiceInput.Jetson.Lite.LastSessionIsAccepted"

    .line 144
    .line 145
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 146
    .line 147
    .line 148
    sput-object v0, Lfkv;->k:Lfkv;

    .line 149
    .line 150
    aput-object v0, v1, v3

    .line 151
    .line 152
    new-instance v0, Lfkv;

    .line 153
    .line 154
    const-string v2, "VoiceInput.Jetson.MissingOrLateSosNonEmptySession"

    .line 155
    .line 156
    const-string v3, "JETSON_MISSING_OR_LATE_SOS_NON_EMPTY_SESSION"

    .line 157
    .line 158
    const/16 v4, 0xb

    .line 159
    .line 160
    invoke-direct {v0, v3, v4, v2}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 161
    .line 162
    .line 163
    sput-object v0, Lfkv;->l:Lfkv;

    .line 164
    .line 165
    aput-object v0, v1, v4

    .line 166
    .line 167
    new-instance v0, Lfkv;

    .line 168
    .line 169
    const-string v2, "JETSON_ONLINE_STREAMING_ERROR"

    .line 170
    .line 171
    const/16 v3, 0xc

    .line 172
    .line 173
    const-string v4, "VoiceInput.Jetson.OnlineStreaming.Error"

    .line 174
    .line 175
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 176
    .line 177
    .line 178
    sput-object v0, Lfkv;->m:Lfkv;

    .line 179
    .line 180
    aput-object v0, v1, v3

    .line 181
    .line 182
    new-instance v0, Lfkv;

    .line 183
    .line 184
    const-string v2, "JETSON_ONLINE_RETRY_ERROR"

    .line 185
    .line 186
    const/16 v3, 0xd

    .line 187
    .line 188
    const-string v4, "VoiceInput.Jetson.OnlineRetry.Error"

    .line 189
    .line 190
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 191
    .line 192
    .line 193
    sput-object v0, Lfkv;->n:Lfkv;

    .line 194
    .line 195
    aput-object v0, v1, v3

    .line 196
    .line 197
    new-instance v0, Lfkv;

    .line 198
    .line 199
    const-string v2, "JETSON_OFFLINE_STREAMING_ERROR"

    .line 200
    .line 201
    const/16 v3, 0xe

    .line 202
    .line 203
    const-string v4, "VoiceInput.Jetson.OfflineStreaming.Error"

    .line 204
    .line 205
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 206
    .line 207
    .line 208
    sput-object v0, Lfkv;->o:Lfkv;

    .line 209
    .line 210
    aput-object v0, v1, v3

    .line 211
    .line 212
    new-instance v0, Lfkv;

    .line 213
    .line 214
    const-string v2, "JETSON_OFFLINE_RETRY_ERROR"

    .line 215
    .line 216
    const/16 v3, 0xf

    .line 217
    .line 218
    const-string v4, "VoiceInput.Jetson.OfflineRetry.Error"

    .line 219
    .line 220
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 221
    .line 222
    .line 223
    sput-object v0, Lfkv;->p:Lfkv;

    .line 224
    .line 225
    aput-object v0, v1, v3

    .line 226
    .line 227
    new-instance v0, Lfkv;

    .line 228
    .line 229
    const-string v2, "JETSON_ONLINE_STREAMING_SESSION"

    .line 230
    .line 231
    const/16 v3, 0x10

    .line 232
    .line 233
    const-string v4, "VoiceInput.Jetson.OnlineStreaming.Session"

    .line 234
    .line 235
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 236
    .line 237
    .line 238
    sput-object v0, Lfkv;->q:Lfkv;

    .line 239
    .line 240
    aput-object v0, v1, v3

    .line 241
    .line 242
    new-instance v0, Lfkv;

    .line 243
    .line 244
    const-string v2, "JETSON_ONLINE_RETRY_SESSION"

    .line 245
    .line 246
    const/16 v3, 0x11

    .line 247
    .line 248
    const-string v4, "VoiceInput.Jetson.OnlineRetry.Session"

    .line 249
    .line 250
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 251
    .line 252
    .line 253
    sput-object v0, Lfkv;->r:Lfkv;

    .line 254
    .line 255
    aput-object v0, v1, v3

    .line 256
    .line 257
    new-instance v0, Lfkv;

    .line 258
    .line 259
    const-string v2, "JETSON_OFFLINE_STREAMING_SESSION"

    .line 260
    .line 261
    const/16 v3, 0x12

    .line 262
    .line 263
    const-string v4, "VoiceInput.Jetson.OfflineStreaming.Session"

    .line 264
    .line 265
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 266
    .line 267
    .line 268
    sput-object v0, Lfkv;->s:Lfkv;

    .line 269
    .line 270
    aput-object v0, v1, v3

    .line 271
    .line 272
    new-instance v0, Lfkv;

    .line 273
    .line 274
    const-string v2, "JETSON_OFFLINE_RETRY_SESSION"

    .line 275
    .line 276
    const/16 v3, 0x13

    .line 277
    .line 278
    const-string v4, "VoiceInput.Jetson.OfflineRetry.Session"

    .line 279
    .line 280
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 281
    .line 282
    .line 283
    sput-object v0, Lfkv;->t:Lfkv;

    .line 284
    .line 285
    aput-object v0, v1, v3

    .line 286
    .line 287
    new-instance v0, Lfkv;

    .line 288
    .line 289
    const-string v2, "JETSON_SESSION_VIA_PTT"

    .line 290
    .line 291
    const/16 v3, 0x14

    .line 292
    .line 293
    const-string v4, "VoiceInput.Jetson.SessionViaPtt"

    .line 294
    .line 295
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 296
    .line 297
    .line 298
    sput-object v0, Lfkv;->u:Lfkv;

    .line 299
    .line 300
    aput-object v0, v1, v3

    .line 301
    .line 302
    new-instance v0, Lfkv;

    .line 303
    .line 304
    const-string v2, "JETSON_SERVER_RESPONSE_INTENT"

    .line 305
    .line 306
    const/16 v3, 0x15

    .line 307
    .line 308
    const-string v4, "VoiceInput.Jetson.ServerResponseIntent"

    .line 309
    .line 310
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 311
    .line 312
    .line 313
    sput-object v0, Lfkv;->v:Lfkv;

    .line 314
    .line 315
    aput-object v0, v1, v3

    .line 316
    .line 317
    new-instance v0, Lfkv;

    .line 318
    .line 319
    const-string v2, "AGENTIC_DICTATION_PROMO_BANNER_SHOWN"

    .line 320
    .line 321
    const/16 v3, 0x16

    .line 322
    .line 323
    const-string v4, "VoiceInput.Jetson.PromoBannerShown"

    .line 324
    .line 325
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 326
    .line 327
    .line 328
    sput-object v0, Lfkv;->w:Lfkv;

    .line 329
    .line 330
    const/16 v2, 0x16

    .line 331
    .line 332
    aput-object v0, v1, v2

    .line 333
    .line 334
    new-instance v0, Lfkv;

    .line 335
    .line 336
    const-string v2, "AGENTIC_DICTATION_PROMO_BANNER_ACCEPTED"

    .line 337
    .line 338
    const/16 v3, 0x17

    .line 339
    .line 340
    const-string v4, "VoiceInput.Jetson.PromoBannerAccepted"

    .line 341
    .line 342
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 343
    .line 344
    .line 345
    sput-object v0, Lfkv;->x:Lfkv;

    .line 346
    .line 347
    const/16 v2, 0x17

    .line 348
    .line 349
    aput-object v0, v1, v2

    .line 350
    .line 351
    new-instance v0, Lfkv;

    .line 352
    .line 353
    const-string v2, "AGENTIC_DICTATION_PROMO_BANNER_DISMISSED"

    .line 354
    .line 355
    const/16 v3, 0x18

    .line 356
    .line 357
    const-string v4, "VoiceInput.Jetson.PromoBannerDismissed"

    .line 358
    .line 359
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 360
    .line 361
    .line 362
    sput-object v0, Lfkv;->y:Lfkv;

    .line 363
    .line 364
    const/16 v2, 0x18

    .line 365
    .line 366
    aput-object v0, v1, v2

    .line 367
    .line 368
    new-instance v0, Lfkv;

    .line 369
    .line 370
    const-string v2, "AGENTIC_DICTATION_ONBOARDING_SHOWN"

    .line 371
    .line 372
    const/16 v3, 0x19

    .line 373
    .line 374
    const-string v4, "VoiceInput.Jetson.OnboardingShown"

    .line 375
    .line 376
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 377
    .line 378
    .line 379
    sput-object v0, Lfkv;->z:Lfkv;

    .line 380
    .line 381
    const/16 v2, 0x19

    .line 382
    .line 383
    aput-object v0, v1, v2

    .line 384
    .line 385
    new-instance v0, Lfkv;

    .line 386
    .line 387
    const-string v2, "AGENTIC_DICTATION_ONBOARDING_ACCEPTED"

    .line 388
    .line 389
    const/16 v3, 0x1a

    .line 390
    .line 391
    const-string v4, "VoiceInput.Jetson.OnboardingAccepted"

    .line 392
    .line 393
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 394
    .line 395
    .line 396
    sput-object v0, Lfkv;->A:Lfkv;

    .line 397
    .line 398
    const/16 v2, 0x1a

    .line 399
    .line 400
    aput-object v0, v1, v2

    .line 401
    .line 402
    new-instance v0, Lfkv;

    .line 403
    .line 404
    const-string v2, "AGENTIC_DICTATION_ONBOARDING_ACCEPTED_FROM_PROMO"

    .line 405
    .line 406
    const/16 v3, 0x1b

    .line 407
    .line 408
    const-string v4, "VoiceInput.Jetson.OnboardingAcceptedFromPromo"

    .line 409
    .line 410
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 411
    .line 412
    .line 413
    sput-object v0, Lfkv;->B:Lfkv;

    .line 414
    .line 415
    const/16 v2, 0x1b

    .line 416
    .line 417
    aput-object v0, v1, v2

    .line 418
    .line 419
    new-instance v0, Lfkv;

    .line 420
    .line 421
    const-string v2, "AGENTIC_DICTATION_ONBOARDING_DISMISSED_WITHOUT_DECLINING"

    .line 422
    .line 423
    const/16 v3, 0x1c

    .line 424
    .line 425
    const-string v4, "VoiceInput.Jetson.OnboardingDismissedWithoutDeclining"

    .line 426
    .line 427
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 428
    .line 429
    .line 430
    sput-object v0, Lfkv;->C:Lfkv;

    .line 431
    .line 432
    const/16 v2, 0x1c

    .line 433
    .line 434
    aput-object v0, v1, v2

    .line 435
    .line 436
    new-instance v0, Lfkv;

    .line 437
    .line 438
    const-string v2, "AGENTIC_DICTATION_ONBOARDING_DISMISSED_WITH_DECLINING"

    .line 439
    .line 440
    const/16 v3, 0x1d

    .line 441
    .line 442
    const-string v4, "VoiceInput.Jetson.OnboardingDismissedWithDeclining"

    .line 443
    .line 444
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 445
    .line 446
    .line 447
    sput-object v0, Lfkv;->D:Lfkv;

    .line 448
    .line 449
    const/16 v2, 0x1d

    .line 450
    .line 451
    aput-object v0, v1, v2

    .line 452
    .line 453
    new-instance v0, Lfkv;

    .line 454
    .line 455
    const-string v2, "AGENTIC_DICTATION_ONBOARDING_DWELL_TIME"

    .line 456
    .line 457
    const/16 v3, 0x1e

    .line 458
    .line 459
    const-string v4, "VoiceInput.Jetson.OnboardingDwellTime"

    .line 460
    .line 461
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 462
    .line 463
    .line 464
    sput-object v0, Lfkv;->E:Lfkv;

    .line 465
    .line 466
    const/16 v2, 0x1e

    .line 467
    .line 468
    aput-object v0, v1, v2

    .line 469
    .line 470
    new-instance v0, Lfkv;

    .line 471
    .line 472
    const-string v2, "AGENTIC_DICTATION_TAP_MIC_OFF_EDU_SHOWN"

    .line 473
    .line 474
    const/16 v3, 0x1f

    .line 475
    .line 476
    const-string v4, "VoiceInput.Jetson.TapMicOffEduShown"

    .line 477
    .line 478
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 479
    .line 480
    .line 481
    sput-object v0, Lfkv;->F:Lfkv;

    .line 482
    .line 483
    const/16 v2, 0x1f

    .line 484
    .line 485
    aput-object v0, v1, v2

    .line 486
    .line 487
    new-instance v0, Lfkv;

    .line 488
    .line 489
    const-string v2, "AGENTIC_DICTATION_EDITS_EDU_SHOWN"

    .line 490
    .line 491
    const/16 v3, 0x20

    .line 492
    .line 493
    const-string v4, "VoiceInput.Jetson.EditsEduShown"

    .line 494
    .line 495
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 496
    .line 497
    .line 498
    sput-object v0, Lfkv;->G:Lfkv;

    .line 499
    .line 500
    const/16 v2, 0x20

    .line 501
    .line 502
    aput-object v0, v1, v2

    .line 503
    .line 504
    new-instance v0, Lfkv;

    .line 505
    .line 506
    const-string v2, "AGENTIC_DICTATION_EDITS_EDU_CLICKED"

    .line 507
    .line 508
    const/16 v3, 0x21

    .line 509
    .line 510
    const-string v4, "VoiceInput.Jetson.EditsEduClicked"

    .line 511
    .line 512
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 513
    .line 514
    .line 515
    sput-object v0, Lfkv;->H:Lfkv;

    .line 516
    .line 517
    const/16 v2, 0x21

    .line 518
    .line 519
    aput-object v0, v1, v2

    .line 520
    .line 521
    new-instance v0, Lfkv;

    .line 522
    .line 523
    const-string v2, "JETSON_DUAL_STREAM_BIASING_BIASED_BY_S3"

    .line 524
    .line 525
    const/16 v3, 0x22

    .line 526
    .line 527
    const-string v4, "VoiceInput.Jetson.Biasing.BiasedByS3"

    .line 528
    .line 529
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 530
    .line 531
    .line 532
    sput-object v0, Lfkv;->I:Lfkv;

    .line 533
    .line 534
    const/16 v2, 0x22

    .line 535
    .line 536
    aput-object v0, v1, v2

    .line 537
    .line 538
    new-instance v0, Lfkv;

    .line 539
    .line 540
    const-string v2, "JETSON_DUAL_STREAM_BIASING_TRIGGERED"

    .line 541
    .line 542
    const/16 v3, 0x23

    .line 543
    .line 544
    const-string v4, "VoiceInput.Jetson.Biasing.Triggered"

    .line 545
    .line 546
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 547
    .line 548
    .line 549
    sput-object v0, Lfkv;->J:Lfkv;

    .line 550
    .line 551
    const/16 v2, 0x23

    .line 552
    .line 553
    aput-object v0, v1, v2

    .line 554
    .line 555
    new-instance v0, Lfkv;

    .line 556
    .line 557
    const-string v2, "JETSON_DUAL_STREAM_BIASING_PROPER_NOUN_COUNT"

    .line 558
    .line 559
    const/16 v3, 0x24

    .line 560
    .line 561
    const-string v4, "VoiceInput.Jetson.Biasing.ProperNounCount"

    .line 562
    .line 563
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 564
    .line 565
    .line 566
    sput-object v0, Lfkv;->K:Lfkv;

    .line 567
    .line 568
    const/16 v2, 0x24

    .line 569
    .line 570
    aput-object v0, v1, v2

    .line 571
    .line 572
    new-instance v0, Lfkv;

    .line 573
    .line 574
    const-string v2, "JETSON_DUAL_STREAM_BIASING_CONTACT_COUNT"

    .line 575
    .line 576
    const/16 v3, 0x25

    .line 577
    .line 578
    const-string v4, "VoiceInput.Jetson.Biasing.ContactCount"

    .line 579
    .line 580
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 581
    .line 582
    .line 583
    sput-object v0, Lfkv;->L:Lfkv;

    .line 584
    .line 585
    const/16 v2, 0x25

    .line 586
    .line 587
    aput-object v0, v1, v2

    .line 588
    .line 589
    new-instance v0, Lfkv;

    .line 590
    .line 591
    const-string v2, "JETSON_DUAL_STREAM_BIASING_PUNCTUATION_COUNT"

    .line 592
    .line 593
    const/16 v3, 0x26

    .line 594
    .line 595
    const-string v4, "VoiceInput.Jetson.Biasing.PunctuationCount"

    .line 596
    .line 597
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 598
    .line 599
    .line 600
    sput-object v0, Lfkv;->M:Lfkv;

    .line 601
    .line 602
    const/16 v2, 0x26

    .line 603
    .line 604
    aput-object v0, v1, v2

    .line 605
    .line 606
    new-instance v0, Lfkv;

    .line 607
    .line 608
    const-string v2, "JETSON_DUAL_STREAM_BIASING_CASE_COUNT"

    .line 609
    .line 610
    const/16 v3, 0x27

    .line 611
    .line 612
    const-string v4, "VoiceInput.Jetson.Biasing.CaseCount"

    .line 613
    .line 614
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 615
    .line 616
    .line 617
    sput-object v0, Lfkv;->N:Lfkv;

    .line 618
    .line 619
    const/16 v2, 0x27

    .line 620
    .line 621
    aput-object v0, v1, v2

    .line 622
    .line 623
    new-instance v0, Lfkv;

    .line 624
    .line 625
    const-string v2, "JETSON_DUAL_STREAM_BIASING_SESSION"

    .line 626
    .line 627
    const/16 v3, 0x28

    .line 628
    .line 629
    const-string v4, "VoiceInput.Jetson.Biasing.Session"

    .line 630
    .line 631
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 632
    .line 633
    .line 634
    sput-object v0, Lfkv;->O:Lfkv;

    .line 635
    .line 636
    const/16 v2, 0x28

    .line 637
    .line 638
    aput-object v0, v1, v2

    .line 639
    .line 640
    new-instance v0, Lfkv;

    .line 641
    .line 642
    const-string v2, "JETSON_DUAL_STREAM_BIASING_REVERTED_WORD_COUNT"

    .line 643
    .line 644
    const/16 v3, 0x29

    .line 645
    .line 646
    const-string v4, "VoiceInput.Jetson.Biasing.RevertedWordCount"

    .line 647
    .line 648
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 649
    .line 650
    .line 651
    sput-object v0, Lfkv;->P:Lfkv;

    .line 652
    .line 653
    const/16 v2, 0x29

    .line 654
    .line 655
    aput-object v0, v1, v2

    .line 656
    .line 657
    new-instance v0, Lfkv;

    .line 658
    .line 659
    const-string v2, "JETSON_DUAL_STREAM_BIASING_MISSED_WORD_COUNT"

    .line 660
    .line 661
    const/16 v3, 0x2a

    .line 662
    .line 663
    const-string v4, "VoiceInput.Jetson.Biasing.MissedWordCount"

    .line 664
    .line 665
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 666
    .line 667
    .line 668
    sput-object v0, Lfkv;->Q:Lfkv;

    .line 669
    .line 670
    const/16 v2, 0x2a

    .line 671
    .line 672
    aput-object v0, v1, v2

    .line 673
    .line 674
    new-instance v0, Lfkv;

    .line 675
    .line 676
    const-string v2, "RAMBLER_AL_TOOLBAR_THUMB_UP_FEEDBACK"

    .line 677
    .line 678
    const/16 v3, 0x2b

    .line 679
    .line 680
    const-string v4, "VoiceInput.Jetson.Al.ThumbUp"

    .line 681
    .line 682
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 683
    .line 684
    .line 685
    sput-object v0, Lfkv;->R:Lfkv;

    .line 686
    .line 687
    const/16 v2, 0x2b

    .line 688
    .line 689
    aput-object v0, v1, v2

    .line 690
    .line 691
    new-instance v0, Lfkv;

    .line 692
    .line 693
    const-string v2, "RAMBLER_AL_TOOLBAR_THUMB_DOWN_FEEDBACK"

    .line 694
    .line 695
    const/16 v3, 0x2c

    .line 696
    .line 697
    const-string v4, "VoiceInput.Jetson.Al.ThumbDown"

    .line 698
    .line 699
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 700
    .line 701
    .line 702
    sput-object v0, Lfkv;->S:Lfkv;

    .line 703
    .line 704
    const/16 v2, 0x2c

    .line 705
    .line 706
    aput-object v0, v1, v2

    .line 707
    .line 708
    new-instance v0, Lfkv;

    .line 709
    .line 710
    const-string v2, "JETSON_QUOTA_WAITING_HOURS"

    .line 711
    .line 712
    const/16 v3, 0x2d

    .line 713
    .line 714
    const-string v4, "VoiceInput.Jetson.QuotaWaitingHours"

    .line 715
    .line 716
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 717
    .line 718
    .line 719
    sput-object v0, Lfkv;->T:Lfkv;

    .line 720
    .line 721
    const/16 v2, 0x2d

    .line 722
    .line 723
    aput-object v0, v1, v2

    .line 724
    .line 725
    new-instance v0, Lfkv;

    .line 726
    .line 727
    const-string v2, "JETSON_DROPPED_SURROUNDING_TEXT_RESULT"

    .line 728
    .line 729
    const/16 v3, 0x2e

    .line 730
    .line 731
    const-string v4, "VoiceInput.Jetson.Drop.Result"

    .line 732
    .line 733
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 734
    .line 735
    .line 736
    sput-object v0, Lfkv;->U:Lfkv;

    .line 737
    .line 738
    const/16 v2, 0x2e

    .line 739
    .line 740
    aput-object v0, v1, v2

    .line 741
    .line 742
    new-instance v0, Lfkv;

    .line 743
    .line 744
    const-string v2, "JETSON_DROPPED_SURROUNDING_TEXT_WORD_COUNT"

    .line 745
    .line 746
    const/16 v3, 0x2f

    .line 747
    .line 748
    const-string v4, "VoiceInput.Jetson.Drop.Words"

    .line 749
    .line 750
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 751
    .line 752
    .line 753
    sput-object v0, Lfkv;->V:Lfkv;

    .line 754
    .line 755
    const/16 v2, 0x2f

    .line 756
    .line 757
    aput-object v0, v1, v2

    .line 758
    .line 759
    new-instance v0, Lfkv;

    .line 760
    .line 761
    const-string v2, "JETSON_DROPPED_SURROUNDING_TEXT_WORD_RATIO"

    .line 762
    .line 763
    const/16 v3, 0x30

    .line 764
    .line 765
    const-string v4, "VoiceInput.Jetson.Drop.Ratio"

    .line 766
    .line 767
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 768
    .line 769
    .line 770
    sput-object v0, Lfkv;->W:Lfkv;

    .line 771
    .line 772
    const/16 v2, 0x30

    .line 773
    .line 774
    aput-object v0, v1, v2

    .line 775
    .line 776
    new-instance v0, Lfkv;

    .line 777
    .line 778
    const-string v2, "JETSON_DROPPED_SURROUNDING_TEXT_IS_MULTI_LINE"

    .line 779
    .line 780
    const/16 v3, 0x31

    .line 781
    .line 782
    const-string v4, "VoiceInput.Jetson.Drop.MultiLn"

    .line 783
    .line 784
    invoke-direct {v0, v2, v3, v4}, Lfkv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 785
    .line 786
    .line 787
    sput-object v0, Lfkv;->X:Lfkv;

    .line 788
    .line 789
    const/16 v2, 0x31

    .line 790
    .line 791
    aput-object v0, v1, v2

    .line 792
    .line 793
    sput-object v1, Lfkv;->Y:[Lfkv;

    .line 794
    .line 795
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    const-string p1, ""

    .line 5
    .line 6
    iput-object p1, p0, Lfkv;->Z:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 9
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    iput-object p3, p0, Lfkv;->Z:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lfkv;
    .locals 1

    .line 1
    sget-object v0, Lfkv;->Y:[Lfkv;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lfkv;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lfkv;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/16 p0, 0x3e8

    .line 2
    .line 3
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lfkv;->Z:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
