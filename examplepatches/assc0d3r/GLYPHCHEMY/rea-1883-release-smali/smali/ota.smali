.class public final enum Lota;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum A:Lota;

.field public static final enum B:Lota;

.field public static final enum C:Lota;

.field public static final enum D:Lota;

.field public static final enum E:Lota;

.field public static final enum F:Lota;

.field public static final enum G:Lota;

.field public static final enum H:Lota;

.field public static final enum I:Lota;

.field public static final enum J:Lota;

.field public static final enum K:Lota;

.field public static final enum L:Lota;

.field public static final enum M:Lota;

.field public static final enum N:Lota;

.field public static final enum O:Lota;

.field public static final enum P:Lota;

.field public static final enum Q:Lota;

.field public static final enum R:Lota;

.field public static final enum S:Lota;

.field public static final enum T:Lota;

.field public static final enum U:Lota;

.field public static final enum V:Lota;

.field public static final enum W:Lota;

.field private static final synthetic X:[Lota;

.field public static final enum a:Lota;

.field public static final enum b:Lota;

.field public static final enum c:Lota;

.field public static final enum d:Lota;

.field public static final enum e:Lota;

.field public static final enum f:Lota;

.field public static final enum g:Lota;

.field public static final enum h:Lota;

.field public static final enum i:Lota;

.field public static final enum j:Lota;

.field public static final enum k:Lota;

.field public static final enum l:Lota;

.field public static final enum m:Lota;

.field public static final enum n:Lota;

.field public static final enum o:Lota;

.field public static final enum p:Lota;

.field public static final enum q:Lota;

.field public static final enum r:Lota;

.field public static final enum s:Lota;

.field public static final enum t:Lota;

.field public static final enum u:Lota;

.field public static final enum v:Lota;

.field public static final enum w:Lota;

.field public static final enum x:Lota;

.field public static final enum y:Lota;

.field public static final enum z:Lota;


# instance fields
.field private final Y:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lota;

    .line 2
    .line 3
    const-string v1, "LLM_RESPOND"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "LLM.Respond.Time"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lota;->a:Lota;

    .line 12
    .line 13
    const/16 v1, 0x31

    .line 14
    .line 15
    new-array v1, v1, [Lota;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Lota;

    .line 20
    .line 21
    const-string v2, "LLM_RESPOND_SUCCESS"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "LLM.RespondSuccess.Time"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lota;->b:Lota;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Lota;

    .line 34
    .line 35
    const-string v2, "ON_DEVICE_LLM_RESPOND"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "OnDeviceLlm.Respond.Time"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lota;->c:Lota;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Lota;

    .line 48
    .line 49
    const-string v2, "ON_DEVICE_LLM_RESPOND_SUCCESS"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "OnDeviceLlm.Success.Time"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lota;->d:Lota;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Lota;

    .line 62
    .line 63
    const-string v2, "ON_DEVICE_LLM_RESPOND_TEXT_STYLE_CASUALIZE"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "ODL.Resp.Casualize.Time"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lota;->e:Lota;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Lota;

    .line 76
    .line 77
    const-string v2, "ON_DEVICE_LLM_RESPOND_TEXT_STYLE_ELABORATE"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "ODL.Resp.Elaborate.Time"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lota;->f:Lota;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lota;

    .line 90
    .line 91
    const-string v2, "ON_DEVICE_LLM_RESPOND_TEXT_STYLE_FORMALIZE"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "ODL.Resp.Formalize.Time"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lota;->g:Lota;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Lota;

    .line 104
    .line 105
    const-string v2, "ON_DEVICE_LLM_RESPOND_TEXT_STYLE_REPHRASE"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v4, "ODL.Resp.Rephrase.Time"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Lota;->h:Lota;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    new-instance v0, Lota;

    .line 118
    .line 119
    const-string v2, "ON_DEVICE_LLM_RESPOND_TEXT_STYLE_SHORTEN"

    .line 120
    .line 121
    const/16 v3, 0x8

    .line 122
    .line 123
    const-string v4, "ODL.Resp.Shorten.Time"

    .line 124
    .line 125
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 126
    .line 127
    .line 128
    sput-object v0, Lota;->i:Lota;

    .line 129
    .line 130
    aput-object v0, v1, v3

    .line 131
    .line 132
    new-instance v0, Lota;

    .line 133
    .line 134
    const-string v2, "ON_DEVICE_LLM_RESPOND_TEXT_STYLE_EMOJIFY"

    .line 135
    .line 136
    const/16 v3, 0x9

    .line 137
    .line 138
    const-string v4, "ODL.Resp.Emojify.Time"

    .line 139
    .line 140
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 141
    .line 142
    .line 143
    sput-object v0, Lota;->j:Lota;

    .line 144
    .line 145
    aput-object v0, v1, v3

    .line 146
    .line 147
    new-instance v0, Lota;

    .line 148
    .line 149
    const-string v2, "ODL.Succ.Casualize.Time"

    .line 150
    .line 151
    const-string v3, "ON_DEVICE_LLM_RESPOND_SUCCESS_TEXT_STYLE_CASUALIZE"

    .line 152
    .line 153
    const/16 v4, 0xa

    .line 154
    .line 155
    invoke-direct {v0, v3, v4, v2}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 156
    .line 157
    .line 158
    sput-object v0, Lota;->k:Lota;

    .line 159
    .line 160
    aput-object v0, v1, v4

    .line 161
    .line 162
    new-instance v0, Lota;

    .line 163
    .line 164
    const-string v2, "ON_DEVICE_LLM_RESPOND_SUCCESS_TEXT_STYLE_ELABORATE"

    .line 165
    .line 166
    const/16 v3, 0xb

    .line 167
    .line 168
    const-string v4, "ODL.Succ.Elaborate.Time"

    .line 169
    .line 170
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 171
    .line 172
    .line 173
    sput-object v0, Lota;->l:Lota;

    .line 174
    .line 175
    aput-object v0, v1, v3

    .line 176
    .line 177
    new-instance v0, Lota;

    .line 178
    .line 179
    const-string v2, "ON_DEVICE_LLM_RESPOND_SUCCESS_TEXT_STYLE_FORMALIZE"

    .line 180
    .line 181
    const/16 v3, 0xc

    .line 182
    .line 183
    const-string v4, "ODL.Succ.Formalize.Time"

    .line 184
    .line 185
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Lota;->m:Lota;

    .line 189
    .line 190
    aput-object v0, v1, v3

    .line 191
    .line 192
    new-instance v0, Lota;

    .line 193
    .line 194
    const-string v2, "ON_DEVICE_LLM_RESPOND_SUCCESS_TEXT_STYLE_REPHRASE"

    .line 195
    .line 196
    const/16 v3, 0xd

    .line 197
    .line 198
    const-string v4, "ODL.Succ.Rephrase.Time"

    .line 199
    .line 200
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 201
    .line 202
    .line 203
    sput-object v0, Lota;->n:Lota;

    .line 204
    .line 205
    aput-object v0, v1, v3

    .line 206
    .line 207
    new-instance v0, Lota;

    .line 208
    .line 209
    const-string v2, "ON_DEVICE_LLM_RESPOND_SUCCESS_TEXT_STYLE_SHORTEN"

    .line 210
    .line 211
    const/16 v3, 0xe

    .line 212
    .line 213
    const-string v4, "ODL.Succ.Shorten.Time"

    .line 214
    .line 215
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 216
    .line 217
    .line 218
    sput-object v0, Lota;->o:Lota;

    .line 219
    .line 220
    aput-object v0, v1, v3

    .line 221
    .line 222
    new-instance v0, Lota;

    .line 223
    .line 224
    const-string v2, "ON_DEVICE_LLM_RESPOND_SUCCESS_TEXT_STYLE_EMOJIFY"

    .line 225
    .line 226
    const/16 v3, 0xf

    .line 227
    .line 228
    const-string v4, "ODL.Succ.Emojify.Time"

    .line 229
    .line 230
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 231
    .line 232
    .line 233
    sput-object v0, Lota;->p:Lota;

    .line 234
    .line 235
    aput-object v0, v1, v3

    .line 236
    .line 237
    new-instance v0, Lota;

    .line 238
    .line 239
    const-string v2, "ON_DEVICE_LLM_INFERENCE_PROOFREAD"

    .line 240
    .line 241
    const/16 v3, 0x10

    .line 242
    .line 243
    const-string v4, "ODL.Inf.Proofread.Time"

    .line 244
    .line 245
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 246
    .line 247
    .line 248
    sput-object v0, Lota;->q:Lota;

    .line 249
    .line 250
    aput-object v0, v1, v3

    .line 251
    .line 252
    new-instance v0, Lota;

    .line 253
    .line 254
    const-string v2, "ON_DEVICE_LLM_INFERENCE_CASUALIZE"

    .line 255
    .line 256
    const/16 v3, 0x11

    .line 257
    .line 258
    const-string v4, "ODL.Inf.Casualize.Time"

    .line 259
    .line 260
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 261
    .line 262
    .line 263
    sput-object v0, Lota;->r:Lota;

    .line 264
    .line 265
    aput-object v0, v1, v3

    .line 266
    .line 267
    new-instance v0, Lota;

    .line 268
    .line 269
    const-string v2, "ON_DEVICE_LLM_INFERENCE_ELABORATE"

    .line 270
    .line 271
    const/16 v3, 0x12

    .line 272
    .line 273
    const-string v4, "ODL.Inf.Elaborate.Time"

    .line 274
    .line 275
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 276
    .line 277
    .line 278
    sput-object v0, Lota;->s:Lota;

    .line 279
    .line 280
    aput-object v0, v1, v3

    .line 281
    .line 282
    new-instance v0, Lota;

    .line 283
    .line 284
    const-string v2, "ON_DEVICE_LLM_INFERENCE_FORMALIZE"

    .line 285
    .line 286
    const/16 v3, 0x13

    .line 287
    .line 288
    const-string v4, "ODL.Inf.Formalize.Time"

    .line 289
    .line 290
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 291
    .line 292
    .line 293
    sput-object v0, Lota;->t:Lota;

    .line 294
    .line 295
    aput-object v0, v1, v3

    .line 296
    .line 297
    new-instance v0, Lota;

    .line 298
    .line 299
    const-string v2, "ON_DEVICE_LLM_INFERENCE_REPHRASE"

    .line 300
    .line 301
    const/16 v3, 0x14

    .line 302
    .line 303
    const-string v4, "ODL.Inf.Rephrase.Time"

    .line 304
    .line 305
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 306
    .line 307
    .line 308
    sput-object v0, Lota;->u:Lota;

    .line 309
    .line 310
    aput-object v0, v1, v3

    .line 311
    .line 312
    new-instance v0, Lota;

    .line 313
    .line 314
    const-string v2, "ON_DEVICE_LLM_INFERENCE_SHORTEN"

    .line 315
    .line 316
    const/16 v3, 0x15

    .line 317
    .line 318
    const-string v4, "ODL.Inf.Shorten.Time"

    .line 319
    .line 320
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 321
    .line 322
    .line 323
    sput-object v0, Lota;->v:Lota;

    .line 324
    .line 325
    aput-object v0, v1, v3

    .line 326
    .line 327
    new-instance v0, Lota;

    .line 328
    .line 329
    const-string v2, "ON_DEVICE_LLM_INFERENCE_EMOJIFY"

    .line 330
    .line 331
    const/16 v3, 0x16

    .line 332
    .line 333
    const-string v4, "ODL.Inf.Emojify.Time"

    .line 334
    .line 335
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 336
    .line 337
    .line 338
    sput-object v0, Lota;->w:Lota;

    .line 339
    .line 340
    const/16 v2, 0x16

    .line 341
    .line 342
    aput-object v0, v1, v2

    .line 343
    .line 344
    new-instance v0, Lota;

    .line 345
    .line 346
    const-string v2, "ON_DEVICE_LLM_PREPARE_ENGINE"

    .line 347
    .line 348
    const/16 v3, 0x17

    .line 349
    .line 350
    const-string v4, "ODL.PrepareEngine.Time"

    .line 351
    .line 352
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 353
    .line 354
    .line 355
    sput-object v0, Lota;->x:Lota;

    .line 356
    .line 357
    const/16 v2, 0x17

    .line 358
    .line 359
    aput-object v0, v1, v2

    .line 360
    .line 361
    new-instance v0, Lota;

    .line 362
    .line 363
    const-string v2, "PI_INFERENCE_PROOFREAD"

    .line 364
    .line 365
    const/16 v3, 0x18

    .line 366
    .line 367
    const-string v4, "PI.Inf.Proofread.Time"

    .line 368
    .line 369
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 370
    .line 371
    .line 372
    sput-object v0, Lota;->y:Lota;

    .line 373
    .line 374
    const/16 v2, 0x18

    .line 375
    .line 376
    aput-object v0, v1, v2

    .line 377
    .line 378
    new-instance v0, Lota;

    .line 379
    .line 380
    const-string v2, "PI_INFERENCE_CASUALIZE"

    .line 381
    .line 382
    const/16 v3, 0x19

    .line 383
    .line 384
    const-string v4, "PI.Inf.Casualize.Time"

    .line 385
    .line 386
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 387
    .line 388
    .line 389
    sput-object v0, Lota;->z:Lota;

    .line 390
    .line 391
    const/16 v2, 0x19

    .line 392
    .line 393
    aput-object v0, v1, v2

    .line 394
    .line 395
    new-instance v0, Lota;

    .line 396
    .line 397
    const-string v2, "PI_INFERENCE_ELABORATE"

    .line 398
    .line 399
    const/16 v3, 0x1a

    .line 400
    .line 401
    const-string v4, "PI.Inf.Elaborate.Time"

    .line 402
    .line 403
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 404
    .line 405
    .line 406
    sput-object v0, Lota;->A:Lota;

    .line 407
    .line 408
    const/16 v2, 0x1a

    .line 409
    .line 410
    aput-object v0, v1, v2

    .line 411
    .line 412
    new-instance v0, Lota;

    .line 413
    .line 414
    const-string v2, "PI_INFERENCE_FORMALIZE"

    .line 415
    .line 416
    const/16 v3, 0x1b

    .line 417
    .line 418
    const-string v4, "PI.Inf.Formalize.Time"

    .line 419
    .line 420
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 421
    .line 422
    .line 423
    sput-object v0, Lota;->B:Lota;

    .line 424
    .line 425
    const/16 v2, 0x1b

    .line 426
    .line 427
    aput-object v0, v1, v2

    .line 428
    .line 429
    new-instance v0, Lota;

    .line 430
    .line 431
    const-string v2, "PI_INFERENCE_REPHRASE"

    .line 432
    .line 433
    const/16 v3, 0x1c

    .line 434
    .line 435
    const-string v4, "PI.Inf.Rephrase.Time"

    .line 436
    .line 437
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 438
    .line 439
    .line 440
    sput-object v0, Lota;->C:Lota;

    .line 441
    .line 442
    const/16 v2, 0x1c

    .line 443
    .line 444
    aput-object v0, v1, v2

    .line 445
    .line 446
    new-instance v0, Lota;

    .line 447
    .line 448
    const-string v2, "PI_INFERENCE_SHORTEN"

    .line 449
    .line 450
    const/16 v3, 0x1d

    .line 451
    .line 452
    const-string v4, "PI.Inf.Shorten.Time"

    .line 453
    .line 454
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 455
    .line 456
    .line 457
    sput-object v0, Lota;->D:Lota;

    .line 458
    .line 459
    const/16 v2, 0x1d

    .line 460
    .line 461
    aput-object v0, v1, v2

    .line 462
    .line 463
    new-instance v0, Lota;

    .line 464
    .line 465
    const-string v2, "PI_INFERENCE_EMOJIFY"

    .line 466
    .line 467
    const/16 v3, 0x1e

    .line 468
    .line 469
    const-string v4, "PI.Inf.Emojify.Time"

    .line 470
    .line 471
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 472
    .line 473
    .line 474
    sput-object v0, Lota;->E:Lota;

    .line 475
    .line 476
    const/16 v2, 0x1e

    .line 477
    .line 478
    aput-object v0, v1, v2

    .line 479
    .line 480
    new-instance v0, Lota;

    .line 481
    .line 482
    const-string v2, "PI_INFERENCE_GENERATE_RESPONSE"

    .line 483
    .line 484
    const/16 v3, 0x1f

    .line 485
    .line 486
    const-string v4, "PI.Inf.GenerateResponse.Time"

    .line 487
    .line 488
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 489
    .line 490
    .line 491
    sput-object v0, Lota;->F:Lota;

    .line 492
    .line 493
    const/16 v2, 0x1f

    .line 494
    .line 495
    aput-object v0, v1, v2

    .line 496
    .line 497
    new-instance v0, Lota;

    .line 498
    .line 499
    const-string v2, "PI_INFERENCE_PREPARE_ENGINE"

    .line 500
    .line 501
    const/16 v3, 0x20

    .line 502
    .line 503
    const-string v4, "PI.Inf.PrepareEngine.Time"

    .line 504
    .line 505
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 506
    .line 507
    .line 508
    sput-object v0, Lota;->G:Lota;

    .line 509
    .line 510
    const/16 v2, 0x20

    .line 511
    .line 512
    aput-object v0, v1, v2

    .line 513
    .line 514
    new-instance v0, Lota;

    .line 515
    .line 516
    const-string v2, "LLM_RESPOND_TEXT_STYLE_CASUALIZE"

    .line 517
    .line 518
    const/16 v3, 0x21

    .line 519
    .line 520
    const-string v4, "LLM.Resp.Casualize.Time"

    .line 521
    .line 522
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 523
    .line 524
    .line 525
    sput-object v0, Lota;->H:Lota;

    .line 526
    .line 527
    const/16 v2, 0x21

    .line 528
    .line 529
    aput-object v0, v1, v2

    .line 530
    .line 531
    new-instance v0, Lota;

    .line 532
    .line 533
    const-string v2, "LLM_RESPOND_TEXT_STYLE_ELABORATE"

    .line 534
    .line 535
    const/16 v3, 0x22

    .line 536
    .line 537
    const-string v4, "LLM.Resp.Elaborate.Time"

    .line 538
    .line 539
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 540
    .line 541
    .line 542
    sput-object v0, Lota;->I:Lota;

    .line 543
    .line 544
    const/16 v2, 0x22

    .line 545
    .line 546
    aput-object v0, v1, v2

    .line 547
    .line 548
    new-instance v0, Lota;

    .line 549
    .line 550
    const-string v2, "LLM_RESPOND_TEXT_STYLE_FORMALIZE"

    .line 551
    .line 552
    const/16 v3, 0x23

    .line 553
    .line 554
    const-string v4, "LLM.Resp.Formalize.Time"

    .line 555
    .line 556
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 557
    .line 558
    .line 559
    sput-object v0, Lota;->J:Lota;

    .line 560
    .line 561
    const/16 v2, 0x23

    .line 562
    .line 563
    aput-object v0, v1, v2

    .line 564
    .line 565
    new-instance v0, Lota;

    .line 566
    .line 567
    const-string v2, "LLM_RESPOND_TEXT_STYLE_REPHRASE"

    .line 568
    .line 569
    const/16 v3, 0x24

    .line 570
    .line 571
    const-string v4, "LLM.Resp.Rephrase.Time"

    .line 572
    .line 573
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 574
    .line 575
    .line 576
    sput-object v0, Lota;->K:Lota;

    .line 577
    .line 578
    const/16 v2, 0x24

    .line 579
    .line 580
    aput-object v0, v1, v2

    .line 581
    .line 582
    new-instance v0, Lota;

    .line 583
    .line 584
    const-string v2, "LLM_RESPOND_TEXT_STYLE_SHORTEN"

    .line 585
    .line 586
    const/16 v3, 0x25

    .line 587
    .line 588
    const-string v4, "LLM.Resp.Shorten.Time"

    .line 589
    .line 590
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 591
    .line 592
    .line 593
    sput-object v0, Lota;->L:Lota;

    .line 594
    .line 595
    const/16 v2, 0x25

    .line 596
    .line 597
    aput-object v0, v1, v2

    .line 598
    .line 599
    new-instance v0, Lota;

    .line 600
    .line 601
    const-string v2, "LLM_RESPOND_TEXT_STYLE_EMOJIFY"

    .line 602
    .line 603
    const/16 v3, 0x26

    .line 604
    .line 605
    const-string v4, "LLM.Resp.Emojify.Time"

    .line 606
    .line 607
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 608
    .line 609
    .line 610
    sput-object v0, Lota;->M:Lota;

    .line 611
    .line 612
    const/16 v2, 0x26

    .line 613
    .line 614
    aput-object v0, v1, v2

    .line 615
    .line 616
    new-instance v0, Lota;

    .line 617
    .line 618
    const-string v2, "LLM_RESPOND_SUCCESS_TEXT_STYLE_CASUALIZE"

    .line 619
    .line 620
    const/16 v3, 0x27

    .line 621
    .line 622
    const-string v4, "LLM.Succ.Casualize.Time"

    .line 623
    .line 624
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 625
    .line 626
    .line 627
    sput-object v0, Lota;->N:Lota;

    .line 628
    .line 629
    const/16 v2, 0x27

    .line 630
    .line 631
    aput-object v0, v1, v2

    .line 632
    .line 633
    new-instance v0, Lota;

    .line 634
    .line 635
    const-string v2, "LLM_RESPOND_SUCCESS_TEXT_STYLE_ELABORATE"

    .line 636
    .line 637
    const/16 v3, 0x28

    .line 638
    .line 639
    const-string v4, "LLM.Succ.Elaborate.Time"

    .line 640
    .line 641
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 642
    .line 643
    .line 644
    sput-object v0, Lota;->O:Lota;

    .line 645
    .line 646
    const/16 v2, 0x28

    .line 647
    .line 648
    aput-object v0, v1, v2

    .line 649
    .line 650
    new-instance v0, Lota;

    .line 651
    .line 652
    const-string v2, "LLM_RESPOND_SUCCESS_TEXT_STYLE_FORMALIZE"

    .line 653
    .line 654
    const/16 v3, 0x29

    .line 655
    .line 656
    const-string v4, "LLM.Succ.Formalize.Time"

    .line 657
    .line 658
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 659
    .line 660
    .line 661
    sput-object v0, Lota;->P:Lota;

    .line 662
    .line 663
    const/16 v2, 0x29

    .line 664
    .line 665
    aput-object v0, v1, v2

    .line 666
    .line 667
    new-instance v0, Lota;

    .line 668
    .line 669
    const-string v2, "LLM_RESPOND_SUCCESS_TEXT_STYLE_REPHRASE"

    .line 670
    .line 671
    const/16 v3, 0x2a

    .line 672
    .line 673
    const-string v4, "LLM.Succ.Rephrase.Time"

    .line 674
    .line 675
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 676
    .line 677
    .line 678
    sput-object v0, Lota;->Q:Lota;

    .line 679
    .line 680
    const/16 v2, 0x2a

    .line 681
    .line 682
    aput-object v0, v1, v2

    .line 683
    .line 684
    new-instance v0, Lota;

    .line 685
    .line 686
    const-string v2, "LLM_RESPOND_SUCCESS_TEXT_STYLE_SHORTEN"

    .line 687
    .line 688
    const/16 v3, 0x2b

    .line 689
    .line 690
    const-string v4, "LLM.Succ.Shorten.Time"

    .line 691
    .line 692
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 693
    .line 694
    .line 695
    sput-object v0, Lota;->R:Lota;

    .line 696
    .line 697
    const/16 v2, 0x2b

    .line 698
    .line 699
    aput-object v0, v1, v2

    .line 700
    .line 701
    new-instance v0, Lota;

    .line 702
    .line 703
    const-string v2, "LLM_RESPOND_SUCCESS_TEXT_STYLE_EMOJIFY"

    .line 704
    .line 705
    const/16 v3, 0x2c

    .line 706
    .line 707
    const-string v4, "LLM.Succ.Emojify.Time"

    .line 708
    .line 709
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 710
    .line 711
    .line 712
    sput-object v0, Lota;->S:Lota;

    .line 713
    .line 714
    const/16 v2, 0x2c

    .line 715
    .line 716
    aput-object v0, v1, v2

    .line 717
    .line 718
    new-instance v0, Lota;

    .line 719
    .line 720
    const-string v2, "ZERO_STATE_SUGGESTION_SMART_REPLY"

    .line 721
    .line 722
    const/16 v3, 0x2d

    .line 723
    .line 724
    const-string v4, "ZeroStateSuggestion.SmartReply.Time"

    .line 725
    .line 726
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 727
    .line 728
    .line 729
    sput-object v0, Lota;->T:Lota;

    .line 730
    .line 731
    const/16 v2, 0x2d

    .line 732
    .line 733
    aput-object v0, v1, v2

    .line 734
    .line 735
    new-instance v0, Lota;

    .line 736
    .line 737
    const-string v2, "PROMPT_DOWNLOAD_GET_PROMPT_TEMPLATE"

    .line 738
    .line 739
    const/16 v3, 0x2e

    .line 740
    .line 741
    const-string v4, "PromptDownload.GetPromptTemplate.Time"

    .line 742
    .line 743
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 744
    .line 745
    .line 746
    sput-object v0, Lota;->U:Lota;

    .line 747
    .line 748
    const/16 v2, 0x2e

    .line 749
    .line 750
    aput-object v0, v1, v2

    .line 751
    .line 752
    new-instance v0, Lota;

    .line 753
    .line 754
    const-string v2, "PROMPT_DOWNLOAD_REFRESH_PROMPT_TEMPLATES"

    .line 755
    .line 756
    const/16 v3, 0x2f

    .line 757
    .line 758
    const-string v4, "PromptDownload.RefreshPromptTemplates.Time"

    .line 759
    .line 760
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 761
    .line 762
    .line 763
    sput-object v0, Lota;->V:Lota;

    .line 764
    .line 765
    const/16 v2, 0x2f

    .line 766
    .line 767
    aput-object v0, v1, v2

    .line 768
    .line 769
    new-instance v0, Lota;

    .line 770
    .line 771
    const-string v2, "PROMPT_DOWNLOAD_READ_PROMPT_TEMPLATE_FILE"

    .line 772
    .line 773
    const/16 v3, 0x30

    .line 774
    .line 775
    const-string v4, "PromptDownload.ReadPromptTemplateFile.Time"

    .line 776
    .line 777
    invoke-direct {v0, v2, v3, v4}, Lota;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 778
    .line 779
    .line 780
    sput-object v0, Lota;->W:Lota;

    .line 781
    .line 782
    const/16 v2, 0x30

    .line 783
    .line 784
    aput-object v0, v1, v2

    .line 785
    .line 786
    sput-object v1, Lota;->X:[Lota;

    .line 787
    .line 788
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lota;->Y:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lota;
    .locals 1

    .line 1
    sget-object v0, Lota;->X:[Lota;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lota;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lota;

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
    iget-object p0, p0, Lota;->Y:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c()I
    .locals 0

    .line 1
    const/4 p0, 0x2

    .line 2
    return p0
.end method
