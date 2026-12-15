.class public final enum Llft;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum A:Llft;

.field public static final enum B:Llft;

.field public static final enum C:Llft;

.field public static final enum D:Llft;

.field public static final enum E:Llft;

.field public static final enum F:Llft;

.field public static final enum G:Llft;

.field public static final enum H:Llft;

.field public static final enum I:Llft;

.field public static final enum J:Llft;

.field public static final enum K:Llft;

.field public static final enum L:Llft;

.field public static final enum M:Llft;

.field public static final enum N:Llft;

.field public static final enum O:Llft;

.field public static final enum P:Llft;

.field public static final enum Q:Llft;

.field public static final enum R:Llft;

.field public static final enum S:Llft;

.field public static final enum T:Llft;

.field public static final enum U:Llft;

.field public static final enum V:Llft;

.field public static final enum W:Llft;

.field public static final enum X:Llft;

.field public static final enum Y:Llft;

.field public static final enum Z:Llft;

.field public static final enum a:Llft;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum aa:Llft;

.field public static final enum ab:Llft;

.field public static final enum ac:Llft;

.field public static final enum ad:Llft;

.field public static final enum ae:Llft;

.field public static final enum af:Llft;

.field public static final enum ag:Llft;

.field public static final enum ah:Llft;

.field public static final enum ai:Llft;

.field public static final enum aj:Llft;

.field public static final enum ak:Llft;

.field private static final synthetic am:[Llft;

.field public static final enum b:Llft;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field public static final enum c:Llft;

.field public static final enum d:Llft;

.field public static final enum e:Llft;

.field public static final enum f:Llft;

.field public static final enum g:Llft;

.field public static final enum h:Llft;

.field public static final enum i:Llft;

.field public static final enum j:Llft;

.field public static final enum k:Llft;

.field public static final enum l:Llft;

.field public static final enum m:Llft;

.field public static final enum n:Llft;

.field public static final enum o:Llft;

.field public static final enum p:Llft;

.field public static final enum q:Llft;

.field public static final enum r:Llft;

.field public static final enum s:Llft;

.field public static final enum t:Llft;

.field public static final enum u:Llft;

.field public static final enum v:Llft;

.field public static final enum w:Llft;

.field public static final enum x:Llft;

.field public static final enum y:Llft;

.field public static final enum z:Llft;


# instance fields
.field public final al:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Llft;

    .line 2
    .line 3
    const-string v1, "CLIENT_LOGIN_DISABLED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "ClientLoginDisabled"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Llft;->a:Llft;

    .line 12
    .line 13
    const/16 v1, 0x3f

    .line 14
    .line 15
    new-array v1, v1, [Llft;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Llft;

    .line 20
    .line 21
    const-string v2, "SOCKET_TIMEOUT"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "SocketTimeout"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Llft;->b:Llft;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Llft;

    .line 34
    .line 35
    const-string v2, "SUCCESS"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "Ok"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Llft;->c:Llft;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Llft;

    .line 48
    .line 49
    const-string v2, "UNKNOWN_ERROR"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "UNKNOWN_ERR"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Llft;->d:Llft;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Llft;

    .line 62
    .line 63
    const-string v2, "NETWORK_ERROR"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "NetworkError"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Llft;->e:Llft;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Llft;

    .line 76
    .line 77
    const-string v2, "SERVICE_UNAVAILABLE"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "ServiceUnavailable"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Llft;->f:Llft;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Llft;

    .line 90
    .line 91
    const-string v2, "INTNERNAL_ERROR"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "InternalError"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Llft;->g:Llft;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Llft;

    .line 104
    .line 105
    const-string v2, "ILLEGAL_ARGUMENT"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v4, "IllegalArgument"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Llft;->h:Llft;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    new-instance v0, Llft;

    .line 118
    .line 119
    const-string v2, "BAD_AUTHENTICATION"

    .line 120
    .line 121
    const/16 v3, 0x8

    .line 122
    .line 123
    const-string v4, "BadAuthentication"

    .line 124
    .line 125
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 126
    .line 127
    .line 128
    sput-object v0, Llft;->i:Llft;

    .line 129
    .line 130
    aput-object v0, v1, v3

    .line 131
    .line 132
    new-instance v0, Llft;

    .line 133
    .line 134
    const-string v2, "BAD_TOKEN_REQUEST"

    .line 135
    .line 136
    const/16 v3, 0x9

    .line 137
    .line 138
    const-string v4, "BAD_REQUEST"

    .line 139
    .line 140
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 141
    .line 142
    .line 143
    sput-object v0, Llft;->j:Llft;

    .line 144
    .line 145
    aput-object v0, v1, v3

    .line 146
    .line 147
    new-instance v0, Llft;

    .line 148
    .line 149
    const-string v2, "EMPTY_CONSUMER_PKG_OR_SIG"

    .line 150
    .line 151
    const/16 v3, 0xa

    .line 152
    .line 153
    const-string v5, "EmptyConsumerPackageOrSig"

    .line 154
    .line 155
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 156
    .line 157
    .line 158
    sput-object v0, Llft;->k:Llft;

    .line 159
    .line 160
    aput-object v0, v1, v3

    .line 161
    .line 162
    new-instance v0, Llft;

    .line 163
    .line 164
    const-string v2, "NEEDS_2F"

    .line 165
    .line 166
    const/16 v3, 0xb

    .line 167
    .line 168
    const-string v5, "InvalidSecondFactor"

    .line 169
    .line 170
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 171
    .line 172
    .line 173
    sput-object v0, Llft;->l:Llft;

    .line 174
    .line 175
    aput-object v0, v1, v3

    .line 176
    .line 177
    new-instance v0, Llft;

    .line 178
    .line 179
    const-string v2, "NEEDS_POST_SIGN_IN_FLOW"

    .line 180
    .line 181
    const/16 v3, 0xc

    .line 182
    .line 183
    const-string v5, "PostSignInFlowRequired"

    .line 184
    .line 185
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Llft;->m:Llft;

    .line 189
    .line 190
    aput-object v0, v1, v3

    .line 191
    .line 192
    new-instance v0, Llft;

    .line 193
    .line 194
    const-string v2, "NEEDS_BROWSER"

    .line 195
    .line 196
    const/16 v3, 0xd

    .line 197
    .line 198
    const-string v5, "NeedsBrowser"

    .line 199
    .line 200
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 201
    .line 202
    .line 203
    sput-object v0, Llft;->n:Llft;

    .line 204
    .line 205
    aput-object v0, v1, v3

    .line 206
    .line 207
    new-instance v0, Llft;

    .line 208
    .line 209
    const-string v2, "UNKNOWN"

    .line 210
    .line 211
    const/16 v3, 0xe

    .line 212
    .line 213
    const-string v5, "Unknown"

    .line 214
    .line 215
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 216
    .line 217
    .line 218
    sput-object v0, Llft;->o:Llft;

    .line 219
    .line 220
    aput-object v0, v1, v3

    .line 221
    .line 222
    new-instance v0, Llft;

    .line 223
    .line 224
    const-string v2, "NOT_VERIFIED"

    .line 225
    .line 226
    const/16 v3, 0xf

    .line 227
    .line 228
    const-string v5, "NotVerified"

    .line 229
    .line 230
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 231
    .line 232
    .line 233
    sput-object v0, Llft;->p:Llft;

    .line 234
    .line 235
    aput-object v0, v1, v3

    .line 236
    .line 237
    new-instance v0, Llft;

    .line 238
    .line 239
    const-string v2, "TERMS_NOT_AGREED"

    .line 240
    .line 241
    const/16 v3, 0x10

    .line 242
    .line 243
    const-string v5, "TermsNotAgreed"

    .line 244
    .line 245
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 246
    .line 247
    .line 248
    sput-object v0, Llft;->q:Llft;

    .line 249
    .line 250
    aput-object v0, v1, v3

    .line 251
    .line 252
    new-instance v0, Llft;

    .line 253
    .line 254
    const-string v2, "ACCOUNT_DISABLED"

    .line 255
    .line 256
    const/16 v3, 0x11

    .line 257
    .line 258
    const-string v5, "AccountDisabled"

    .line 259
    .line 260
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 261
    .line 262
    .line 263
    sput-object v0, Llft;->r:Llft;

    .line 264
    .line 265
    aput-object v0, v1, v3

    .line 266
    .line 267
    new-instance v0, Llft;

    .line 268
    .line 269
    const-string v2, "CAPTCHA"

    .line 270
    .line 271
    const/16 v3, 0x12

    .line 272
    .line 273
    const-string v5, "CaptchaRequired"

    .line 274
    .line 275
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 276
    .line 277
    .line 278
    sput-object v0, Llft;->s:Llft;

    .line 279
    .line 280
    aput-object v0, v1, v3

    .line 281
    .line 282
    new-instance v0, Llft;

    .line 283
    .line 284
    const-string v2, "ACCOUNT_DELETED"

    .line 285
    .line 286
    const/16 v3, 0x13

    .line 287
    .line 288
    const-string v5, "AccountDeleted"

    .line 289
    .line 290
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 291
    .line 292
    .line 293
    sput-object v0, Llft;->t:Llft;

    .line 294
    .line 295
    aput-object v0, v1, v3

    .line 296
    .line 297
    new-instance v0, Llft;

    .line 298
    .line 299
    const-string v2, "SERVICE_DISABLED"

    .line 300
    .line 301
    const/16 v3, 0x14

    .line 302
    .line 303
    const-string v5, "ServiceDisabled"

    .line 304
    .line 305
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 306
    .line 307
    .line 308
    sput-object v0, Llft;->u:Llft;

    .line 309
    .line 310
    aput-object v0, v1, v3

    .line 311
    .line 312
    new-instance v0, Llft;

    .line 313
    .line 314
    const-string v2, "CHALLENGE_REQUIRED"

    .line 315
    .line 316
    const/16 v3, 0x15

    .line 317
    .line 318
    const-string v5, "ChallengeRequired"

    .line 319
    .line 320
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 321
    .line 322
    .line 323
    sput-object v0, Llft;->v:Llft;

    .line 324
    .line 325
    const/16 v2, 0x15

    .line 326
    .line 327
    aput-object v0, v1, v2

    .line 328
    .line 329
    new-instance v0, Llft;

    .line 330
    .line 331
    const-string v2, "NEED_PERMISSION"

    .line 332
    .line 333
    const/16 v3, 0x16

    .line 334
    .line 335
    const-string v5, "NeedPermission"

    .line 336
    .line 337
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 338
    .line 339
    .line 340
    sput-object v0, Llft;->w:Llft;

    .line 341
    .line 342
    const/16 v2, 0x16

    .line 343
    .line 344
    aput-object v0, v1, v2

    .line 345
    .line 346
    new-instance v0, Llft;

    .line 347
    .line 348
    const-string v2, "NEED_REMOTE_CONSENT"

    .line 349
    .line 350
    const/16 v3, 0x17

    .line 351
    .line 352
    const-string v5, "NeedRemoteConsent"

    .line 353
    .line 354
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 355
    .line 356
    .line 357
    sput-object v0, Llft;->x:Llft;

    .line 358
    .line 359
    const/16 v2, 0x17

    .line 360
    .line 361
    aput-object v0, v1, v2

    .line 362
    .line 363
    new-instance v0, Llft;

    .line 364
    .line 365
    const-string v2, "INVALID_SCOPE"

    .line 366
    .line 367
    const/16 v3, 0x18

    .line 368
    .line 369
    const-string v5, "INVALID_SCOPE"

    .line 370
    .line 371
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 372
    .line 373
    .line 374
    sput-object v0, Llft;->y:Llft;

    .line 375
    .line 376
    const/16 v2, 0x18

    .line 377
    .line 378
    aput-object v0, v1, v2

    .line 379
    .line 380
    new-instance v0, Llft;

    .line 381
    .line 382
    const-string v2, "USER_CANCEL"

    .line 383
    .line 384
    const/16 v3, 0x19

    .line 385
    .line 386
    const-string v5, "UserCancel"

    .line 387
    .line 388
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 389
    .line 390
    .line 391
    sput-object v0, Llft;->z:Llft;

    .line 392
    .line 393
    const/16 v2, 0x19

    .line 394
    .line 395
    aput-object v0, v1, v2

    .line 396
    .line 397
    new-instance v0, Llft;

    .line 398
    .line 399
    const-string v2, "PERMISSION_DENIED"

    .line 400
    .line 401
    const/16 v3, 0x1a

    .line 402
    .line 403
    const-string v5, "PermissionDenied"

    .line 404
    .line 405
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 406
    .line 407
    .line 408
    sput-object v0, Llft;->A:Llft;

    .line 409
    .line 410
    const/16 v2, 0x1a

    .line 411
    .line 412
    aput-object v0, v1, v2

    .line 413
    .line 414
    new-instance v0, Llft;

    .line 415
    .line 416
    const-string v2, "RESTRICTED_CLIENT"

    .line 417
    .line 418
    const/16 v3, 0x1b

    .line 419
    .line 420
    const-string v5, "RESTRICTED_CLIENT"

    .line 421
    .line 422
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 423
    .line 424
    .line 425
    sput-object v0, Llft;->B:Llft;

    .line 426
    .line 427
    const/16 v2, 0x1b

    .line 428
    .line 429
    aput-object v0, v1, v2

    .line 430
    .line 431
    new-instance v0, Llft;

    .line 432
    .line 433
    const-string v2, "INVALID_AUDIENCE"

    .line 434
    .line 435
    const/16 v3, 0x1c

    .line 436
    .line 437
    const-string v5, "INVALID_AUDIENCE"

    .line 438
    .line 439
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 440
    .line 441
    .line 442
    sput-object v0, Llft;->C:Llft;

    .line 443
    .line 444
    const/16 v2, 0x1c

    .line 445
    .line 446
    aput-object v0, v1, v2

    .line 447
    .line 448
    new-instance v0, Llft;

    .line 449
    .line 450
    const-string v2, "UNREGISTERED_ON_API_CONSOLE"

    .line 451
    .line 452
    const/16 v3, 0x1d

    .line 453
    .line 454
    const-string v5, "UNREGISTERED_ON_API_CONSOLE"

    .line 455
    .line 456
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 457
    .line 458
    .line 459
    sput-object v0, Llft;->D:Llft;

    .line 460
    .line 461
    const/16 v2, 0x1d

    .line 462
    .line 463
    aput-object v0, v1, v2

    .line 464
    .line 465
    new-instance v0, Llft;

    .line 466
    .line 467
    const-string v2, "THIRD_PARTY_DEVICE_MANAGEMENT_REQUIRED"

    .line 468
    .line 469
    const/16 v3, 0x1e

    .line 470
    .line 471
    const-string v5, "ThirdPartyDeviceManagementRequired"

    .line 472
    .line 473
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 474
    .line 475
    .line 476
    sput-object v0, Llft;->E:Llft;

    .line 477
    .line 478
    const/16 v2, 0x1e

    .line 479
    .line 480
    aput-object v0, v1, v2

    .line 481
    .line 482
    new-instance v0, Llft;

    .line 483
    .line 484
    const-string v2, "DM_INTERNAL_ERROR"

    .line 485
    .line 486
    const/16 v3, 0x1f

    .line 487
    .line 488
    const-string v5, "DeviceManagementInternalError"

    .line 489
    .line 490
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 491
    .line 492
    .line 493
    sput-object v0, Llft;->F:Llft;

    .line 494
    .line 495
    const/16 v2, 0x1f

    .line 496
    .line 497
    aput-object v0, v1, v2

    .line 498
    .line 499
    new-instance v0, Llft;

    .line 500
    .line 501
    const-string v2, "DM_SYNC_DISABLED"

    .line 502
    .line 503
    const/16 v3, 0x20

    .line 504
    .line 505
    const-string v5, "DeviceManagementSyncDisabled"

    .line 506
    .line 507
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 508
    .line 509
    .line 510
    sput-object v0, Llft;->G:Llft;

    .line 511
    .line 512
    const/16 v2, 0x20

    .line 513
    .line 514
    aput-object v0, v1, v2

    .line 515
    .line 516
    new-instance v0, Llft;

    .line 517
    .line 518
    const-string v2, "DM_ADMIN_BLOCKED"

    .line 519
    .line 520
    const/16 v3, 0x21

    .line 521
    .line 522
    const-string v5, "DeviceManagementAdminBlocked"

    .line 523
    .line 524
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 525
    .line 526
    .line 527
    sput-object v0, Llft;->H:Llft;

    .line 528
    .line 529
    const/16 v2, 0x21

    .line 530
    .line 531
    aput-object v0, v1, v2

    .line 532
    .line 533
    new-instance v0, Llft;

    .line 534
    .line 535
    const-string v2, "DM_ADMIN_PENDING_APPROVAL"

    .line 536
    .line 537
    const/16 v3, 0x22

    .line 538
    .line 539
    const-string v5, "DeviceManagementAdminPendingApproval"

    .line 540
    .line 541
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 542
    .line 543
    .line 544
    sput-object v0, Llft;->I:Llft;

    .line 545
    .line 546
    const/16 v2, 0x22

    .line 547
    .line 548
    aput-object v0, v1, v2

    .line 549
    .line 550
    new-instance v0, Llft;

    .line 551
    .line 552
    const-string v2, "DM_STALE_SYNC_REQUIRED"

    .line 553
    .line 554
    const/16 v3, 0x23

    .line 555
    .line 556
    const-string v5, "DeviceManagementStaleSyncRequired"

    .line 557
    .line 558
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 559
    .line 560
    .line 561
    sput-object v0, Llft;->J:Llft;

    .line 562
    .line 563
    const/16 v2, 0x23

    .line 564
    .line 565
    aput-object v0, v1, v2

    .line 566
    .line 567
    new-instance v0, Llft;

    .line 568
    .line 569
    const-string v2, "DM_DEACTIVATED"

    .line 570
    .line 571
    const/16 v3, 0x24

    .line 572
    .line 573
    const-string v5, "DeviceManagementDeactivated"

    .line 574
    .line 575
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 576
    .line 577
    .line 578
    sput-object v0, Llft;->K:Llft;

    .line 579
    .line 580
    const/16 v2, 0x24

    .line 581
    .line 582
    aput-object v0, v1, v2

    .line 583
    .line 584
    new-instance v0, Llft;

    .line 585
    .line 586
    const-string v2, "DM_SCREENLOCK_REQUIRED"

    .line 587
    .line 588
    const/16 v3, 0x25

    .line 589
    .line 590
    const-string v5, "DeviceManagementScreenlockRequired"

    .line 591
    .line 592
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 593
    .line 594
    .line 595
    sput-object v0, Llft;->L:Llft;

    .line 596
    .line 597
    const/16 v2, 0x25

    .line 598
    .line 599
    aput-object v0, v1, v2

    .line 600
    .line 601
    new-instance v0, Llft;

    .line 602
    .line 603
    const-string v2, "DM_REQUIRED"

    .line 604
    .line 605
    const/16 v3, 0x26

    .line 606
    .line 607
    const-string v5, "DeviceManagementRequired"

    .line 608
    .line 609
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 610
    .line 611
    .line 612
    sput-object v0, Llft;->M:Llft;

    .line 613
    .line 614
    const/16 v2, 0x26

    .line 615
    .line 616
    aput-object v0, v1, v2

    .line 617
    .line 618
    new-instance v0, Llft;

    .line 619
    .line 620
    const-string v2, "DEVICE_MANAGEMENT_REQUIRED"

    .line 621
    .line 622
    const/16 v3, 0x27

    .line 623
    .line 624
    const-string v5, "DeviceManagementRequiredOrSyncDisabled"

    .line 625
    .line 626
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 627
    .line 628
    .line 629
    sput-object v0, Llft;->N:Llft;

    .line 630
    .line 631
    const/16 v2, 0x27

    .line 632
    .line 633
    aput-object v0, v1, v2

    .line 634
    .line 635
    new-instance v0, Llft;

    .line 636
    .line 637
    const-string v2, "ALREADY_HAS_GMAIL"

    .line 638
    .line 639
    const/16 v3, 0x28

    .line 640
    .line 641
    const-string v5, "ALREADY_HAS_GMAIL"

    .line 642
    .line 643
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 644
    .line 645
    .line 646
    sput-object v0, Llft;->O:Llft;

    .line 647
    .line 648
    const/16 v2, 0x28

    .line 649
    .line 650
    aput-object v0, v1, v2

    .line 651
    .line 652
    new-instance v0, Llft;

    .line 653
    .line 654
    const-string v2, "BAD_PASSWORD"

    .line 655
    .line 656
    const/16 v3, 0x29

    .line 657
    .line 658
    const-string v5, "WeakPassword"

    .line 659
    .line 660
    invoke-direct {v0, v2, v3, v5}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 661
    .line 662
    .line 663
    sput-object v0, Llft;->P:Llft;

    .line 664
    .line 665
    const/16 v2, 0x29

    .line 666
    .line 667
    aput-object v0, v1, v2

    .line 668
    .line 669
    new-instance v0, Llft;

    .line 670
    .line 671
    const/16 v2, 0x2a

    .line 672
    .line 673
    const-string v3, "BadRequest"

    .line 674
    .line 675
    invoke-direct {v0, v4, v2, v3}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 676
    .line 677
    .line 678
    sput-object v0, Llft;->Q:Llft;

    .line 679
    .line 680
    aput-object v0, v1, v2

    .line 681
    .line 682
    new-instance v0, Llft;

    .line 683
    .line 684
    const-string v2, "BAD_USERNAME"

    .line 685
    .line 686
    const/16 v3, 0x2b

    .line 687
    .line 688
    const-string v4, "BadUsername"

    .line 689
    .line 690
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 691
    .line 692
    .line 693
    sput-object v0, Llft;->R:Llft;

    .line 694
    .line 695
    const/16 v2, 0x2b

    .line 696
    .line 697
    aput-object v0, v1, v2

    .line 698
    .line 699
    new-instance v0, Llft;

    .line 700
    .line 701
    const-string v2, "DELETED_GMAIL"

    .line 702
    .line 703
    const/16 v3, 0x2c

    .line 704
    .line 705
    const-string v4, "DeletedGmail"

    .line 706
    .line 707
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 708
    .line 709
    .line 710
    sput-object v0, Llft;->S:Llft;

    .line 711
    .line 712
    const/16 v2, 0x2c

    .line 713
    .line 714
    aput-object v0, v1, v2

    .line 715
    .line 716
    new-instance v0, Llft;

    .line 717
    .line 718
    const-string v2, "EXISTING_USERNAME"

    .line 719
    .line 720
    const/16 v3, 0x2d

    .line 721
    .line 722
    const-string v4, "ExistingUsername"

    .line 723
    .line 724
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 725
    .line 726
    .line 727
    sput-object v0, Llft;->T:Llft;

    .line 728
    .line 729
    const/16 v2, 0x2d

    .line 730
    .line 731
    aput-object v0, v1, v2

    .line 732
    .line 733
    new-instance v0, Llft;

    .line 734
    .line 735
    const-string v2, "LOGIN_FAIL"

    .line 736
    .line 737
    const/16 v3, 0x2e

    .line 738
    .line 739
    const-string v4, "LoginFail"

    .line 740
    .line 741
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 742
    .line 743
    .line 744
    sput-object v0, Llft;->U:Llft;

    .line 745
    .line 746
    const/16 v2, 0x2e

    .line 747
    .line 748
    aput-object v0, v1, v2

    .line 749
    .line 750
    new-instance v0, Llft;

    .line 751
    .line 752
    const-string v2, "NOT_LOGGED_IN"

    .line 753
    .line 754
    const/16 v3, 0x2f

    .line 755
    .line 756
    const-string v4, "NotLoggedIn"

    .line 757
    .line 758
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 759
    .line 760
    .line 761
    sput-object v0, Llft;->V:Llft;

    .line 762
    .line 763
    const/16 v2, 0x2f

    .line 764
    .line 765
    aput-object v0, v1, v2

    .line 766
    .line 767
    new-instance v0, Llft;

    .line 768
    .line 769
    const/16 v2, 0x30

    .line 770
    .line 771
    const-string v3, "NoGmail"

    .line 772
    .line 773
    const-string v4, "NO_GMAIL"

    .line 774
    .line 775
    invoke-direct {v0, v4, v2, v3}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 776
    .line 777
    .line 778
    sput-object v0, Llft;->W:Llft;

    .line 779
    .line 780
    aput-object v0, v1, v2

    .line 781
    .line 782
    new-instance v0, Llft;

    .line 783
    .line 784
    const-string v2, "REQUEST_DENIED"

    .line 785
    .line 786
    const/16 v3, 0x31

    .line 787
    .line 788
    const-string v4, "RequestDenied"

    .line 789
    .line 790
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 791
    .line 792
    .line 793
    sput-object v0, Llft;->X:Llft;

    .line 794
    .line 795
    const/16 v2, 0x31

    .line 796
    .line 797
    aput-object v0, v1, v2

    .line 798
    .line 799
    new-instance v0, Llft;

    .line 800
    .line 801
    const-string v2, "SERVER_ERROR"

    .line 802
    .line 803
    const/16 v3, 0x32

    .line 804
    .line 805
    const-string v4, "ServerError"

    .line 806
    .line 807
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 808
    .line 809
    .line 810
    sput-object v0, Llft;->Y:Llft;

    .line 811
    .line 812
    const/16 v2, 0x32

    .line 813
    .line 814
    aput-object v0, v1, v2

    .line 815
    .line 816
    new-instance v0, Llft;

    .line 817
    .line 818
    const-string v2, "USERNAME_UNAVAILABLE"

    .line 819
    .line 820
    const/16 v3, 0x33

    .line 821
    .line 822
    const-string v4, "UsernameUnavailable"

    .line 823
    .line 824
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 825
    .line 826
    .line 827
    sput-object v0, Llft;->Z:Llft;

    .line 828
    .line 829
    const/16 v2, 0x33

    .line 830
    .line 831
    aput-object v0, v1, v2

    .line 832
    .line 833
    new-instance v0, Llft;

    .line 834
    .line 835
    const-string v2, "GPLUS_OTHER"

    .line 836
    .line 837
    const/16 v3, 0x34

    .line 838
    .line 839
    const-string v4, "GPlusOther"

    .line 840
    .line 841
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 842
    .line 843
    .line 844
    sput-object v0, Llft;->aa:Llft;

    .line 845
    .line 846
    const/16 v2, 0x34

    .line 847
    .line 848
    aput-object v0, v1, v2

    .line 849
    .line 850
    new-instance v0, Llft;

    .line 851
    .line 852
    const-string v2, "GPLUS_NICKNAME"

    .line 853
    .line 854
    const/16 v3, 0x35

    .line 855
    .line 856
    const-string v4, "GPlusNickname"

    .line 857
    .line 858
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 859
    .line 860
    .line 861
    sput-object v0, Llft;->ab:Llft;

    .line 862
    .line 863
    const/16 v2, 0x35

    .line 864
    .line 865
    aput-object v0, v1, v2

    .line 866
    .line 867
    new-instance v0, Llft;

    .line 868
    .line 869
    const-string v2, "GPLUS_INVALID_CHAR"

    .line 870
    .line 871
    const/16 v3, 0x36

    .line 872
    .line 873
    const-string v4, "GPlusInvalidChar"

    .line 874
    .line 875
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 876
    .line 877
    .line 878
    sput-object v0, Llft;->ac:Llft;

    .line 879
    .line 880
    const/16 v2, 0x36

    .line 881
    .line 882
    aput-object v0, v1, v2

    .line 883
    .line 884
    new-instance v0, Llft;

    .line 885
    .line 886
    const-string v2, "GPLUS_INTERSTITIAL"

    .line 887
    .line 888
    const/16 v3, 0x37

    .line 889
    .line 890
    const-string v4, "GPlusInterstitial"

    .line 891
    .line 892
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 893
    .line 894
    .line 895
    sput-object v0, Llft;->ad:Llft;

    .line 896
    .line 897
    const/16 v2, 0x37

    .line 898
    .line 899
    aput-object v0, v1, v2

    .line 900
    .line 901
    new-instance v0, Llft;

    .line 902
    .line 903
    const-string v2, "GPLUS_PROFILE_ERROR"

    .line 904
    .line 905
    const/16 v3, 0x38

    .line 906
    .line 907
    const-string v4, "ProfileUpgradeError"

    .line 908
    .line 909
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 910
    .line 911
    .line 912
    sput-object v0, Llft;->ae:Llft;

    .line 913
    .line 914
    const/16 v2, 0x38

    .line 915
    .line 916
    aput-object v0, v1, v2

    .line 917
    .line 918
    new-instance v0, Llft;

    .line 919
    .line 920
    const-string v2, "AUTH_SECURITY_ERROR"

    .line 921
    .line 922
    const/16 v3, 0x39

    .line 923
    .line 924
    const-string v4, "AuthSecurityError"

    .line 925
    .line 926
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 927
    .line 928
    .line 929
    sput-object v0, Llft;->af:Llft;

    .line 930
    .line 931
    const/16 v2, 0x39

    .line 932
    .line 933
    aput-object v0, v1, v2

    .line 934
    .line 935
    new-instance v0, Llft;

    .line 936
    .line 937
    const-string v2, "AUTH_BINDING_ERROR"

    .line 938
    .line 939
    const/16 v3, 0x3a

    .line 940
    .line 941
    const-string v4, "AuthBindingError"

    .line 942
    .line 943
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 944
    .line 945
    .line 946
    sput-object v0, Llft;->ag:Llft;

    .line 947
    .line 948
    const/16 v2, 0x3a

    .line 949
    .line 950
    aput-object v0, v1, v2

    .line 951
    .line 952
    new-instance v0, Llft;

    .line 953
    .line 954
    const-string v2, "ACCOUNT_NOT_PRESENT"

    .line 955
    .line 956
    const/16 v3, 0x3b

    .line 957
    .line 958
    const-string v4, "AccountNotPresent"

    .line 959
    .line 960
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 961
    .line 962
    .line 963
    sput-object v0, Llft;->ah:Llft;

    .line 964
    .line 965
    const/16 v2, 0x3b

    .line 966
    .line 967
    aput-object v0, v1, v2

    .line 968
    .line 969
    new-instance v0, Llft;

    .line 970
    .line 971
    const-string v2, "APP_SUSPENDED"

    .line 972
    .line 973
    const/16 v3, 0x3c

    .line 974
    .line 975
    const-string v4, "AppSuspended"

    .line 976
    .line 977
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 978
    .line 979
    .line 980
    sput-object v0, Llft;->ai:Llft;

    .line 981
    .line 982
    const/16 v2, 0x3c

    .line 983
    .line 984
    aput-object v0, v1, v2

    .line 985
    .line 986
    new-instance v0, Llft;

    .line 987
    .line 988
    const-string v2, "FRP_ACTIVE"

    .line 989
    .line 990
    const/16 v3, 0x3d

    .line 991
    .line 992
    const-string v4, "FrpActive"

    .line 993
    .line 994
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 995
    .line 996
    .line 997
    sput-object v0, Llft;->aj:Llft;

    .line 998
    .line 999
    const/16 v2, 0x3d

    .line 1000
    .line 1001
    aput-object v0, v1, v2

    .line 1002
    .line 1003
    new-instance v0, Llft;

    .line 1004
    .line 1005
    const-string v2, "DROIDGUARD_ERROR"

    .line 1006
    .line 1007
    const/16 v3, 0x3e

    .line 1008
    .line 1009
    const-string v4, "DroidguardError"

    .line 1010
    .line 1011
    invoke-direct {v0, v2, v3, v4}, Llft;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1012
    .line 1013
    .line 1014
    sput-object v0, Llft;->ak:Llft;

    .line 1015
    .line 1016
    const/16 v2, 0x3e

    .line 1017
    .line 1018
    aput-object v0, v1, v2

    .line 1019
    .line 1020
    sput-object v1, Llft;->am:[Llft;

    .line 1021
    .line 1022
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Llft;->al:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Llft;
    .locals 1

    .line 1
    sget-object v0, Llft;->am:[Llft;

    .line 2
    .line 3
    invoke-virtual {v0}, [Llft;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Llft;

    .line 8
    .line 9
    return-object v0
.end method
