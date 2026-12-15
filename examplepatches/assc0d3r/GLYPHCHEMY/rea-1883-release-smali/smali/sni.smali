.class public final enum Lsni;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum A:Lsni;

.field public static final enum B:Lsni;

.field public static final enum C:Lsni;

.field public static final enum D:Lsni;

.field public static final enum E:Lsni;

.field public static final enum F:Lsni;

.field public static final enum G:Lsni;

.field public static final enum H:Lsni;

.field public static final enum I:Lsni;

.field public static final enum J:Lsni;

.field public static final enum K:Lsni;

.field public static final enum L:Lsni;

.field public static final enum M:Lsni;

.field public static final enum N:Lsni;

.field public static final enum O:Lsni;

.field public static final enum P:Lsni;

.field public static final enum Q:Lsni;

.field public static final enum R:Lsni;

.field public static final enum S:Lsni;

.field public static final enum T:Lsni;

.field public static final enum U:Lsni;

.field public static final enum V:Lsni;

.field public static final enum W:Lsni;

.field public static final enum X:Lsni;

.field public static final enum Y:Lsni;

.field public static final enum Z:Lsni;

.field public static final enum a:Lsni;

.field public static final enum aA:Lsni;

.field public static final enum aB:Lsni;

.field public static final enum aC:Lsni;

.field public static final enum aD:Lsni;

.field public static final enum aE:Lsni;

.field public static final enum aF:Lsni;

.field public static final enum aG:Lsni;

.field public static final enum aH:Lsni;

.field public static final enum aI:Lsni;

.field private static final synthetic aJ:[Lsni;

.field public static final enum aa:Lsni;

.field public static final enum ab:Lsni;

.field public static final enum ac:Lsni;

.field public static final enum ad:Lsni;

.field public static final enum ae:Lsni;

.field public static final enum af:Lsni;

.field public static final enum ag:Lsni;

.field public static final enum ah:Lsni;

.field public static final enum ai:Lsni;

.field public static final enum aj:Lsni;

.field public static final enum ak:Lsni;

.field public static final enum al:Lsni;

.field public static final enum am:Lsni;

.field public static final enum an:Lsni;

.field public static final enum ao:Lsni;

.field public static final enum ap:Lsni;

.field public static final enum aq:Lsni;

.field public static final enum ar:Lsni;

.field public static final enum as:Lsni;

.field public static final enum at:Lsni;

.field public static final enum au:Lsni;

.field public static final enum av:Lsni;

.field public static final enum aw:Lsni;

.field public static final enum ax:Lsni;

.field public static final enum ay:Lsni;

.field public static final enum az:Lsni;

.field public static final enum b:Lsni;

.field public static final enum c:Lsni;

.field public static final enum d:Lsni;

.field public static final enum e:Lsni;

.field public static final enum f:Lsni;

.field public static final enum g:Lsni;

.field public static final enum h:Lsni;

.field public static final enum i:Lsni;

.field public static final enum j:Lsni;

.field public static final enum k:Lsni;

.field public static final enum l:Lsni;

.field public static final enum m:Lsni;

.field public static final enum n:Lsni;

.field public static final enum o:Lsni;

.field public static final enum p:Lsni;

.field public static final enum q:Lsni;

.field public static final enum r:Lsni;

.field public static final enum s:Lsni;

.field public static final enum t:Lsni;

.field public static final enum u:Lsni;

.field public static final enum v:Lsni;

.field public static final enum w:Lsni;

.field public static final enum x:Lsni;

.field public static final enum y:Lsni;

.field public static final enum z:Lsni;


# instance fields
.field private final aK:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lsni;

    .line 2
    .line 3
    const-string v1, "NGA_DICTATION_STARTED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, ""

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lsni;->a:Lsni;

    .line 12
    .line 13
    const/16 v1, 0x57

    .line 14
    .line 15
    new-array v1, v1, [Lsni;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Lsni;

    .line 20
    .line 21
    const-string v2, "NGA_DICTATION_STOPPED"

    .line 22
    .line 23
    const/4 v4, 0x1

    .line 24
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lsni;->b:Lsni;

    .line 28
    .line 29
    aput-object v0, v1, v4

    .line 30
    .line 31
    new-instance v0, Lsni;

    .line 32
    .line 33
    const-string v2, "NGA_ACTION_RECEIVED"

    .line 34
    .line 35
    const/4 v4, 0x2

    .line 36
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 37
    .line 38
    .line 39
    sput-object v0, Lsni;->c:Lsni;

    .line 40
    .line 41
    aput-object v0, v1, v4

    .line 42
    .line 43
    new-instance v0, Lsni;

    .line 44
    .line 45
    const-string v2, "NGA_VISIBILITY_ACTION_RECEIVED"

    .line 46
    .line 47
    const/4 v4, 0x3

    .line 48
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 49
    .line 50
    .line 51
    sput-object v0, Lsni;->d:Lsni;

    .line 52
    .line 53
    aput-object v0, v1, v4

    .line 54
    .line 55
    new-instance v0, Lsni;

    .line 56
    .line 57
    const-string v2, "NGA_TEXT_COMMITTED"

    .line 58
    .line 59
    const/4 v4, 0x4

    .line 60
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 61
    .line 62
    .line 63
    sput-object v0, Lsni;->e:Lsni;

    .line 64
    .line 65
    aput-object v0, v1, v4

    .line 66
    .line 67
    new-instance v0, Lsni;

    .line 68
    .line 69
    const-string v2, "NGA_MIC_BUTTON_TAPPED"

    .line 70
    .line 71
    const/4 v4, 0x5

    .line 72
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 73
    .line 74
    .line 75
    sput-object v0, Lsni;->f:Lsni;

    .line 76
    .line 77
    aput-object v0, v1, v4

    .line 78
    .line 79
    new-instance v0, Lsni;

    .line 80
    .line 81
    const-string v2, "NGA_STICKY_MIC_BUTTON_TAPPED"

    .line 82
    .line 83
    const/4 v4, 0x6

    .line 84
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 85
    .line 86
    .line 87
    sput-object v0, Lsni;->g:Lsni;

    .line 88
    .line 89
    aput-object v0, v1, v4

    .line 90
    .line 91
    new-instance v0, Lsni;

    .line 92
    .line 93
    const-string v2, "NGA_MIC_TAP_NOT_HANDLED"

    .line 94
    .line 95
    const/4 v4, 0x7

    .line 96
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lsni;->h:Lsni;

    .line 100
    .line 101
    aput-object v0, v1, v4

    .line 102
    .line 103
    new-instance v0, Lsni;

    .line 104
    .line 105
    const-string v2, "NGA_MIC_TIMEOUT_FALLBACK_FAILED"

    .line 106
    .line 107
    const/16 v4, 0x8

    .line 108
    .line 109
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 110
    .line 111
    .line 112
    sput-object v0, Lsni;->i:Lsni;

    .line 113
    .line 114
    aput-object v0, v1, v4

    .line 115
    .line 116
    new-instance v0, Lsni;

    .line 117
    .line 118
    const-string v2, "PUNCTUATION_DELETED_AFTER_NGA_DICTATION"

    .line 119
    .line 120
    const/16 v4, 0x9

    .line 121
    .line 122
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 123
    .line 124
    .line 125
    sput-object v0, Lsni;->j:Lsni;

    .line 126
    .line 127
    aput-object v0, v1, v4

    .line 128
    .line 129
    new-instance v0, Lsni;

    .line 130
    .line 131
    const-string v2, "PUNCTUATION_AT_END_DELETED_AFTER_NGA_DICTATION"

    .line 132
    .line 133
    const/16 v4, 0xa

    .line 134
    .line 135
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 136
    .line 137
    .line 138
    sput-object v0, Lsni;->k:Lsni;

    .line 139
    .line 140
    aput-object v0, v1, v4

    .line 141
    .line 142
    new-instance v0, Lsni;

    .line 143
    .line 144
    const-string v2, "PUNCTUATION_EDITED_AFTER_NGA_DICTATION"

    .line 145
    .line 146
    const/16 v4, 0xb

    .line 147
    .line 148
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 149
    .line 150
    .line 151
    sput-object v0, Lsni;->l:Lsni;

    .line 152
    .line 153
    aput-object v0, v1, v4

    .line 154
    .line 155
    new-instance v0, Lsni;

    .line 156
    .line 157
    const-string v2, "NGA_VOICE_COMMAND_SUFFIX_MATCH"

    .line 158
    .line 159
    const/16 v4, 0xc

    .line 160
    .line 161
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 162
    .line 163
    .line 164
    sput-object v0, Lsni;->m:Lsni;

    .line 165
    .line 166
    aput-object v0, v1, v4

    .line 167
    .line 168
    new-instance v0, Lsni;

    .line 169
    .line 170
    const-string v2, "NGA_VOICE_COMMAND_IMMEDIATE_DELETION"

    .line 171
    .line 172
    const/16 v4, 0xd

    .line 173
    .line 174
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 175
    .line 176
    .line 177
    sput-object v0, Lsni;->n:Lsni;

    .line 178
    .line 179
    aput-object v0, v1, v4

    .line 180
    .line 181
    new-instance v0, Lsni;

    .line 182
    .line 183
    const-string v2, "NGA_VOICE_COMMAND_INFERRED_FALSE_NEGATIVE"

    .line 184
    .line 185
    const/16 v4, 0xe

    .line 186
    .line 187
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 188
    .line 189
    .line 190
    sput-object v0, Lsni;->o:Lsni;

    .line 191
    .line 192
    aput-object v0, v1, v4

    .line 193
    .line 194
    new-instance v0, Lsni;

    .line 195
    .line 196
    const-string v2, "NGA_SUFFIX_COMMAND_DETECTED"

    .line 197
    .line 198
    const/16 v4, 0xf

    .line 199
    .line 200
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 201
    .line 202
    .line 203
    sput-object v0, Lsni;->p:Lsni;

    .line 204
    .line 205
    aput-object v0, v1, v4

    .line 206
    .line 207
    new-instance v0, Lsni;

    .line 208
    .line 209
    const-string v2, "NGA_ELIGIBILITY_UPDATED"

    .line 210
    .line 211
    const/16 v4, 0x10

    .line 212
    .line 213
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 214
    .line 215
    .line 216
    sput-object v0, Lsni;->q:Lsni;

    .line 217
    .line 218
    aput-object v0, v1, v4

    .line 219
    .line 220
    new-instance v0, Lsni;

    .line 221
    .line 222
    const-string v2, "SMART_DICTATION_ELIGIBILITY_CHECK_MIC_TAPPED"

    .line 223
    .line 224
    const/16 v4, 0x11

    .line 225
    .line 226
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 227
    .line 228
    .line 229
    sput-object v0, Lsni;->r:Lsni;

    .line 230
    .line 231
    aput-object v0, v1, v4

    .line 232
    .line 233
    new-instance v0, Lsni;

    .line 234
    .line 235
    const-string v2, "SMART_DICTATION_KEYBOARD_REQUESTED_DICTATION"

    .line 236
    .line 237
    const/16 v4, 0x12

    .line 238
    .line 239
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 240
    .line 241
    .line 242
    sput-object v0, Lsni;->s:Lsni;

    .line 243
    .line 244
    aput-object v0, v1, v4

    .line 245
    .line 246
    new-instance v0, Lsni;

    .line 247
    .line 248
    const-string v2, "SMART_DICTATION_STARTED"

    .line 249
    .line 250
    const/16 v4, 0x13

    .line 251
    .line 252
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 253
    .line 254
    .line 255
    sput-object v0, Lsni;->t:Lsni;

    .line 256
    .line 257
    aput-object v0, v1, v4

    .line 258
    .line 259
    new-instance v0, Lsni;

    .line 260
    .line 261
    const-string v2, "SMART_DICTATION_ALREADY_DICTATING"

    .line 262
    .line 263
    const/16 v4, 0x14

    .line 264
    .line 265
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 266
    .line 267
    .line 268
    sput-object v0, Lsni;->u:Lsni;

    .line 269
    .line 270
    aput-object v0, v1, v4

    .line 271
    .line 272
    new-instance v0, Lsni;

    .line 273
    .line 274
    const-string v2, "SMART_DICTATION_FAILED_TO_START"

    .line 275
    .line 276
    const/16 v4, 0x15

    .line 277
    .line 278
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 279
    .line 280
    .line 281
    sput-object v0, Lsni;->v:Lsni;

    .line 282
    .line 283
    const/16 v2, 0x15

    .line 284
    .line 285
    aput-object v0, v1, v2

    .line 286
    .line 287
    new-instance v0, Lsni;

    .line 288
    .line 289
    const-string v2, "SMART_DICTATION_STOPPED"

    .line 290
    .line 291
    const/16 v4, 0x16

    .line 292
    .line 293
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 294
    .line 295
    .line 296
    sput-object v0, Lsni;->w:Lsni;

    .line 297
    .line 298
    const/16 v2, 0x16

    .line 299
    .line 300
    aput-object v0, v1, v2

    .line 301
    .line 302
    new-instance v0, Lsni;

    .line 303
    .line 304
    const-string v2, "SMART_DICTATION_QUALITY_METRICS"

    .line 305
    .line 306
    const/16 v4, 0x17

    .line 307
    .line 308
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 309
    .line 310
    .line 311
    sput-object v0, Lsni;->x:Lsni;

    .line 312
    .line 313
    const/16 v2, 0x17

    .line 314
    .line 315
    aput-object v0, v1, v2

    .line 316
    .line 317
    new-instance v0, Lsni;

    .line 318
    .line 319
    const-string v2, "SMART_DICTATION_ASR_START_REQUESTED"

    .line 320
    .line 321
    const/16 v4, 0x18

    .line 322
    .line 323
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 324
    .line 325
    .line 326
    sput-object v0, Lsni;->y:Lsni;

    .line 327
    .line 328
    const/16 v2, 0x18

    .line 329
    .line 330
    aput-object v0, v1, v2

    .line 331
    .line 332
    new-instance v0, Lsni;

    .line 333
    .line 334
    const-string v2, "SMART_DICTATION_SPEECH_RECOGNIZER_ERROR"

    .line 335
    .line 336
    const/16 v4, 0x19

    .line 337
    .line 338
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 339
    .line 340
    .line 341
    sput-object v0, Lsni;->z:Lsni;

    .line 342
    .line 343
    const/16 v2, 0x19

    .line 344
    .line 345
    aput-object v0, v1, v2

    .line 346
    .line 347
    new-instance v0, Lsni;

    .line 348
    .line 349
    const-string v2, "SMART_DICTATION_FIRST_AUDIO"

    .line 350
    .line 351
    const/16 v4, 0x1a

    .line 352
    .line 353
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 354
    .line 355
    .line 356
    sput-object v0, Lsni;->A:Lsni;

    .line 357
    .line 358
    const/16 v2, 0x1a

    .line 359
    .line 360
    aput-object v0, v1, v2

    .line 361
    .line 362
    new-instance v0, Lsni;

    .line 363
    .line 364
    const-string v2, "SMART_DICTATION_FIRST_TEXT"

    .line 365
    .line 366
    const/16 v4, 0x1b

    .line 367
    .line 368
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 369
    .line 370
    .line 371
    sput-object v0, Lsni;->B:Lsni;

    .line 372
    .line 373
    const/16 v2, 0x1b

    .line 374
    .line 375
    aput-object v0, v1, v2

    .line 376
    .line 377
    new-instance v0, Lsni;

    .line 378
    .line 379
    const-string v2, "SMART_DICTATION_FIRST_TEXT_TO_KEYBOARD"

    .line 380
    .line 381
    const/16 v4, 0x1c

    .line 382
    .line 383
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 384
    .line 385
    .line 386
    sput-object v0, Lsni;->C:Lsni;

    .line 387
    .line 388
    const/16 v2, 0x1c

    .line 389
    .line 390
    aput-object v0, v1, v2

    .line 391
    .line 392
    new-instance v0, Lsni;

    .line 393
    .line 394
    const-string v2, "SMART_DICTATION_FIRST_TEXT_TO_KEYBOARD_AFTER_LANGUAGE_SWITCH"

    .line 395
    .line 396
    const/16 v4, 0x1d

    .line 397
    .line 398
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 399
    .line 400
    .line 401
    sput-object v0, Lsni;->D:Lsni;

    .line 402
    .line 403
    const/16 v2, 0x1d

    .line 404
    .line 405
    aput-object v0, v1, v2

    .line 406
    .line 407
    new-instance v0, Lsni;

    .line 408
    .line 409
    const-string v2, "SMART_DICTATION_ORATION_START"

    .line 410
    .line 411
    const/16 v4, 0x1e

    .line 412
    .line 413
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 414
    .line 415
    .line 416
    sput-object v0, Lsni;->E:Lsni;

    .line 417
    .line 418
    const/16 v2, 0x1e

    .line 419
    .line 420
    aput-object v0, v1, v2

    .line 421
    .line 422
    new-instance v0, Lsni;

    .line 423
    .line 424
    const-string v2, "SMART_DICTATION_ORATION_END"

    .line 425
    .line 426
    const/16 v4, 0x1f

    .line 427
    .line 428
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 429
    .line 430
    .line 431
    sput-object v0, Lsni;->F:Lsni;

    .line 432
    .line 433
    const/16 v2, 0x1f

    .line 434
    .line 435
    aput-object v0, v1, v2

    .line 436
    .line 437
    new-instance v0, Lsni;

    .line 438
    .line 439
    const-string v2, "SMART_DICTATION_ORATION_ELIGIBILITY_RESULT"

    .line 440
    .line 441
    const/16 v4, 0x20

    .line 442
    .line 443
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 444
    .line 445
    .line 446
    sput-object v0, Lsni;->G:Lsni;

    .line 447
    .line 448
    const/16 v2, 0x20

    .line 449
    .line 450
    aput-object v0, v1, v2

    .line 451
    .line 452
    new-instance v0, Lsni;

    .line 453
    .line 454
    const-string v2, "SMART_DICTATION_ORATION_KEYBOARD_INTERACTION"

    .line 455
    .line 456
    const/16 v4, 0x21

    .line 457
    .line 458
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 459
    .line 460
    .line 461
    sput-object v0, Lsni;->H:Lsni;

    .line 462
    .line 463
    const/16 v2, 0x21

    .line 464
    .line 465
    aput-object v0, v1, v2

    .line 466
    .line 467
    new-instance v0, Lsni;

    .line 468
    .line 469
    const-string v2, "SMART_DICTATION_STOP_REQUESTED"

    .line 470
    .line 471
    const/16 v4, 0x22

    .line 472
    .line 473
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 474
    .line 475
    .line 476
    sput-object v0, Lsni;->I:Lsni;

    .line 477
    .line 478
    const/16 v2, 0x22

    .line 479
    .line 480
    aput-object v0, v1, v2

    .line 481
    .line 482
    new-instance v0, Lsni;

    .line 483
    .line 484
    const-string v2, "SMART_DICTATION_ACTUALLY_STOPPED"

    .line 485
    .line 486
    const/16 v4, 0x23

    .line 487
    .line 488
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 489
    .line 490
    .line 491
    sput-object v0, Lsni;->J:Lsni;

    .line 492
    .line 493
    const/16 v2, 0x23

    .line 494
    .line 495
    aput-object v0, v1, v2

    .line 496
    .line 497
    new-instance v0, Lsni;

    .line 498
    .line 499
    const-string v2, "SMART_DICTATION_EMPTY_FINAL_AFTER_NON_EMPTY_PARTIAL"

    .line 500
    .line 501
    const/16 v4, 0x24

    .line 502
    .line 503
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 504
    .line 505
    .line 506
    sput-object v0, Lsni;->K:Lsni;

    .line 507
    .line 508
    const/16 v2, 0x24

    .line 509
    .line 510
    aput-object v0, v1, v2

    .line 511
    .line 512
    new-instance v0, Lsni;

    .line 513
    .line 514
    const-string v2, "SMART_DICTATION_ONBOARDING_FEATURE_SHOWN"

    .line 515
    .line 516
    const/16 v4, 0x25

    .line 517
    .line 518
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 519
    .line 520
    .line 521
    sput-object v0, Lsni;->L:Lsni;

    .line 522
    .line 523
    const/16 v2, 0x25

    .line 524
    .line 525
    aput-object v0, v1, v2

    .line 526
    .line 527
    new-instance v0, Lsni;

    .line 528
    .line 529
    const-string v2, "SMART_DICTATION_ONBOARDING_FEATURE_DISMISSED"

    .line 530
    .line 531
    const/16 v4, 0x26

    .line 532
    .line 533
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 534
    .line 535
    .line 536
    sput-object v0, Lsni;->M:Lsni;

    .line 537
    .line 538
    const/16 v2, 0x26

    .line 539
    .line 540
    aput-object v0, v1, v2

    .line 541
    .line 542
    new-instance v0, Lsni;

    .line 543
    .line 544
    const-string v2, "SMART_DICTATION_SPOKEN_EMOJI"

    .line 545
    .line 546
    const/16 v4, 0x27

    .line 547
    .line 548
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 549
    .line 550
    .line 551
    sput-object v0, Lsni;->N:Lsni;

    .line 552
    .line 553
    const/16 v2, 0x27

    .line 554
    .line 555
    aput-object v0, v1, v2

    .line 556
    .line 557
    new-instance v0, Lsni;

    .line 558
    .line 559
    const-string v2, "SMART_DICTATION_EMOJI_SUGGESTIONS_SPOKEN"

    .line 560
    .line 561
    const/16 v4, 0x28

    .line 562
    .line 563
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 564
    .line 565
    .line 566
    sput-object v0, Lsni;->O:Lsni;

    .line 567
    .line 568
    const/16 v2, 0x28

    .line 569
    .line 570
    aput-object v0, v1, v2

    .line 571
    .line 572
    new-instance v0, Lsni;

    .line 573
    .line 574
    const-string v2, "SMART_DICTATION_EMOJI_SUGGESTIONS_TAPPED"

    .line 575
    .line 576
    const/16 v4, 0x29

    .line 577
    .line 578
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 579
    .line 580
    .line 581
    sput-object v0, Lsni;->P:Lsni;

    .line 582
    .line 583
    const/16 v2, 0x29

    .line 584
    .line 585
    aput-object v0, v1, v2

    .line 586
    .line 587
    new-instance v0, Lsni;

    .line 588
    .line 589
    const-string v2, "SMART_DICTATION_UTTERANCE_DICTATED"

    .line 590
    .line 591
    const/16 v4, 0x2a

    .line 592
    .line 593
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 594
    .line 595
    .line 596
    sput-object v0, Lsni;->Q:Lsni;

    .line 597
    .line 598
    const/16 v2, 0x2a

    .line 599
    .line 600
    aput-object v0, v1, v2

    .line 601
    .line 602
    new-instance v0, Lsni;

    .line 603
    .line 604
    const-string v2, "SMART_DICTATION_EMOJI_SUGGESTIONS_DISPLAYED"

    .line 605
    .line 606
    const/16 v4, 0x2b

    .line 607
    .line 608
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 609
    .line 610
    .line 611
    sput-object v0, Lsni;->R:Lsni;

    .line 612
    .line 613
    const/16 v2, 0x2b

    .line 614
    .line 615
    aput-object v0, v1, v2

    .line 616
    .line 617
    new-instance v0, Lsni;

    .line 618
    .line 619
    const-string v2, "SMART_DICTATION_EMOJI_PROCESSING_ERROR"

    .line 620
    .line 621
    const/16 v4, 0x2c

    .line 622
    .line 623
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 624
    .line 625
    .line 626
    sput-object v0, Lsni;->S:Lsni;

    .line 627
    .line 628
    const/16 v2, 0x2c

    .line 629
    .line 630
    aput-object v0, v1, v2

    .line 631
    .line 632
    new-instance v0, Lsni;

    .line 633
    .line 634
    const-string v2, "SMART_DICTATION_EMOJI_SUGGESTIONS_CONCEPT_PREFERENCE_SET"

    .line 635
    .line 636
    const/16 v4, 0x2d

    .line 637
    .line 638
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 639
    .line 640
    .line 641
    sput-object v0, Lsni;->T:Lsni;

    .line 642
    .line 643
    const/16 v2, 0x2d

    .line 644
    .line 645
    aput-object v0, v1, v2

    .line 646
    .line 647
    new-instance v0, Lsni;

    .line 648
    .line 649
    const-string v2, "SMART_DICTATION_UNRECOGNIZED_SPOKEN_EMOJI"

    .line 650
    .line 651
    const/16 v4, 0x2e

    .line 652
    .line 653
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 654
    .line 655
    .line 656
    sput-object v0, Lsni;->U:Lsni;

    .line 657
    .line 658
    const/16 v2, 0x2e

    .line 659
    .line 660
    aput-object v0, v1, v2

    .line 661
    .line 662
    new-instance v0, Lsni;

    .line 663
    .line 664
    const-string v2, "SMART_DICTATION_VOICE_COMMAND"

    .line 665
    .line 666
    const/16 v4, 0x2f

    .line 667
    .line 668
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 669
    .line 670
    .line 671
    sput-object v0, Lsni;->V:Lsni;

    .line 672
    .line 673
    const/16 v2, 0x2f

    .line 674
    .line 675
    aput-object v0, v1, v2

    .line 676
    .line 677
    new-instance v0, Lsni;

    .line 678
    .line 679
    const-string v2, "SMART_DICTATION_BUTTON_COMMAND"

    .line 680
    .line 681
    const/16 v4, 0x30

    .line 682
    .line 683
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 684
    .line 685
    .line 686
    sput-object v0, Lsni;->W:Lsni;

    .line 687
    .line 688
    const/16 v2, 0x30

    .line 689
    .line 690
    aput-object v0, v1, v2

    .line 691
    .line 692
    new-instance v0, Lsni;

    .line 693
    .line 694
    const-string v2, "SMART_DICTATION_UNSUPPORTED_VOICE_COMMAND"

    .line 695
    .line 696
    const/16 v4, 0x31

    .line 697
    .line 698
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 699
    .line 700
    .line 701
    sput-object v0, Lsni;->X:Lsni;

    .line 702
    .line 703
    const/16 v2, 0x31

    .line 704
    .line 705
    aput-object v0, v1, v2

    .line 706
    .line 707
    new-instance v0, Lsni;

    .line 708
    .line 709
    const-string v2, "SMART_DICTATION_FALSE_ENDPOINT_ANALYSIS_VOICE_COMMAND"

    .line 710
    .line 711
    const/16 v4, 0x32

    .line 712
    .line 713
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 714
    .line 715
    .line 716
    sput-object v0, Lsni;->Y:Lsni;

    .line 717
    .line 718
    const/16 v2, 0x32

    .line 719
    .line 720
    aput-object v0, v1, v2

    .line 721
    .line 722
    new-instance v0, Lsni;

    .line 723
    .line 724
    const-string v2, "SMART_DICTATION_SUFFIX_COMMAND_DETECTED"

    .line 725
    .line 726
    const/16 v4, 0x33

    .line 727
    .line 728
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 729
    .line 730
    .line 731
    sput-object v0, Lsni;->Z:Lsni;

    .line 732
    .line 733
    const/16 v2, 0x33

    .line 734
    .line 735
    aput-object v0, v1, v2

    .line 736
    .line 737
    new-instance v0, Lsni;

    .line 738
    .line 739
    const-string v2, "SMART_DICTATION_KEYBOARD_OPENED"

    .line 740
    .line 741
    const/16 v4, 0x34

    .line 742
    .line 743
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 744
    .line 745
    .line 746
    sput-object v0, Lsni;->aa:Lsni;

    .line 747
    .line 748
    const/16 v2, 0x34

    .line 749
    .line 750
    aput-object v0, v1, v2

    .line 751
    .line 752
    new-instance v0, Lsni;

    .line 753
    .line 754
    const-string v2, "SMART_DICTATION_KEYBOARD_CLOSED"

    .line 755
    .line 756
    const/16 v4, 0x35

    .line 757
    .line 758
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 759
    .line 760
    .line 761
    sput-object v0, Lsni;->ab:Lsni;

    .line 762
    .line 763
    const/16 v2, 0x35

    .line 764
    .line 765
    aput-object v0, v1, v2

    .line 766
    .line 767
    new-instance v0, Lsni;

    .line 768
    .line 769
    const-string v2, "SMART_DICTATION_MANUAL_LANGUAGE_SWITCH"

    .line 770
    .line 771
    const/16 v4, 0x36

    .line 772
    .line 773
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 774
    .line 775
    .line 776
    sput-object v0, Lsni;->ac:Lsni;

    .line 777
    .line 778
    const/16 v2, 0x36

    .line 779
    .line 780
    aput-object v0, v1, v2

    .line 781
    .line 782
    new-instance v0, Lsni;

    .line 783
    .line 784
    const-string v2, "SMART_DICTATION_AUTOMATIC_LANGUAGE_SWITCH"

    .line 785
    .line 786
    const/16 v4, 0x37

    .line 787
    .line 788
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 789
    .line 790
    .line 791
    sput-object v0, Lsni;->ad:Lsni;

    .line 792
    .line 793
    const/16 v2, 0x37

    .line 794
    .line 795
    aput-object v0, v1, v2

    .line 796
    .line 797
    new-instance v0, Lsni;

    .line 798
    .line 799
    const-string v2, "SMART_DICTATION_AUTOMATIC_LANGUAGE_SWITCH_FAILED"

    .line 800
    .line 801
    const/16 v4, 0x38

    .line 802
    .line 803
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 804
    .line 805
    .line 806
    sput-object v0, Lsni;->ae:Lsni;

    .line 807
    .line 808
    const/16 v2, 0x38

    .line 809
    .line 810
    aput-object v0, v1, v2

    .line 811
    .line 812
    new-instance v0, Lsni;

    .line 813
    .line 814
    const-string v2, "SMART_DICTATION_LANGUAGE_CHANGE_REQUESTED"

    .line 815
    .line 816
    const/16 v4, 0x39

    .line 817
    .line 818
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 819
    .line 820
    .line 821
    sput-object v0, Lsni;->af:Lsni;

    .line 822
    .line 823
    const/16 v2, 0x39

    .line 824
    .line 825
    aput-object v0, v1, v2

    .line 826
    .line 827
    new-instance v0, Lsni;

    .line 828
    .line 829
    const-string v2, "SMART_DICTATION_AUTOMATIC_LANGUAGE_SWITCH_END"

    .line 830
    .line 831
    const/16 v4, 0x3a

    .line 832
    .line 833
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 834
    .line 835
    .line 836
    sput-object v0, Lsni;->ag:Lsni;

    .line 837
    .line 838
    const/16 v2, 0x3a

    .line 839
    .line 840
    aput-object v0, v1, v2

    .line 841
    .line 842
    new-instance v0, Lsni;

    .line 843
    .line 844
    const-string v2, "SMART_DICTATION_MIC_OPENED"

    .line 845
    .line 846
    const/16 v4, 0x3b

    .line 847
    .line 848
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 849
    .line 850
    .line 851
    sput-object v0, Lsni;->ah:Lsni;

    .line 852
    .line 853
    const/16 v2, 0x3b

    .line 854
    .line 855
    aput-object v0, v1, v2

    .line 856
    .line 857
    new-instance v0, Lsni;

    .line 858
    .line 859
    const-string v2, "SMART_DICTATION_MODEL_READY"

    .line 860
    .line 861
    const/16 v4, 0x3c

    .line 862
    .line 863
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 864
    .line 865
    .line 866
    sput-object v0, Lsni;->ai:Lsni;

    .line 867
    .line 868
    const/16 v2, 0x3c

    .line 869
    .line 870
    aput-object v0, v1, v2

    .line 871
    .line 872
    new-instance v0, Lsni;

    .line 873
    .line 874
    const-string v2, "SMART_DICTATION_PROCESSING_QUEUE_OVERFLOW"

    .line 875
    .line 876
    const/16 v4, 0x3d

    .line 877
    .line 878
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 879
    .line 880
    .line 881
    sput-object v0, Lsni;->aj:Lsni;

    .line 882
    .line 883
    const/16 v2, 0x3d

    .line 884
    .line 885
    aput-object v0, v1, v2

    .line 886
    .line 887
    new-instance v0, Lsni;

    .line 888
    .line 889
    const-string v2, "SMART_DICTATION_TEXT_DUPLICATION"

    .line 890
    .line 891
    const/16 v4, 0x3e

    .line 892
    .line 893
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 894
    .line 895
    .line 896
    sput-object v0, Lsni;->ak:Lsni;

    .line 897
    .line 898
    const/16 v2, 0x3e

    .line 899
    .line 900
    aput-object v0, v1, v2

    .line 901
    .line 902
    new-instance v0, Lsni;

    .line 903
    .line 904
    const-string v2, "SMART_DICTATION_LANGUAGE_ADHERENCE_FAILURE"

    .line 905
    .line 906
    const/16 v4, 0x3f

    .line 907
    .line 908
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 909
    .line 910
    .line 911
    sput-object v0, Lsni;->al:Lsni;

    .line 912
    .line 913
    const/16 v2, 0x3f

    .line 914
    .line 915
    aput-object v0, v1, v2

    .line 916
    .line 917
    new-instance v0, Lsni;

    .line 918
    .line 919
    const-string v2, "SMART_DICTATION_SUGGESTION_CHIPS_DISPLAYED"

    .line 920
    .line 921
    const/16 v4, 0x40

    .line 922
    .line 923
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 924
    .line 925
    .line 926
    sput-object v0, Lsni;->am:Lsni;

    .line 927
    .line 928
    const/16 v2, 0x40

    .line 929
    .line 930
    aput-object v0, v1, v2

    .line 931
    .line 932
    new-instance v0, Lsni;

    .line 933
    .line 934
    const-string v2, "SMART_DICTATION_BUTTON_LEARNING_CENTER"

    .line 935
    .line 936
    const/16 v4, 0x41

    .line 937
    .line 938
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 939
    .line 940
    .line 941
    sput-object v0, Lsni;->an:Lsni;

    .line 942
    .line 943
    const/16 v2, 0x41

    .line 944
    .line 945
    aput-object v0, v1, v2

    .line 946
    .line 947
    new-instance v0, Lsni;

    .line 948
    .line 949
    const-string v2, "SMART_DICTATION_APPLICATION_CONSUMED_CONTENT"

    .line 950
    .line 951
    const/16 v4, 0x42

    .line 952
    .line 953
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 954
    .line 955
    .line 956
    sput-object v0, Lsni;->ao:Lsni;

    .line 957
    .line 958
    const/16 v2, 0x42

    .line 959
    .line 960
    aput-object v0, v1, v2

    .line 961
    .line 962
    new-instance v0, Lsni;

    .line 963
    .line 964
    const-string v2, "SMART_DICTATION_ALTERNATIVES_GENERATED"

    .line 965
    .line 966
    const/16 v4, 0x43

    .line 967
    .line 968
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 969
    .line 970
    .line 971
    sput-object v0, Lsni;->ap:Lsni;

    .line 972
    .line 973
    const/16 v2, 0x43

    .line 974
    .line 975
    aput-object v0, v1, v2

    .line 976
    .line 977
    new-instance v0, Lsni;

    .line 978
    .line 979
    const-string v2, "SMART_DICTATION_LANGUAGE_PICKER_LP_DOWNLOAD_REQUESTED"

    .line 980
    .line 981
    const/16 v4, 0x44

    .line 982
    .line 983
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 984
    .line 985
    .line 986
    sput-object v0, Lsni;->aq:Lsni;

    .line 987
    .line 988
    const/16 v2, 0x44

    .line 989
    .line 990
    aput-object v0, v1, v2

    .line 991
    .line 992
    new-instance v0, Lsni;

    .line 993
    .line 994
    const-string v2, "SMART_DICTATION_EXPLICIT_LP_DOWNLOAD_STARTED"

    .line 995
    .line 996
    const/16 v4, 0x45

    .line 997
    .line 998
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 999
    .line 1000
    .line 1001
    sput-object v0, Lsni;->ar:Lsni;

    .line 1002
    .line 1003
    const/16 v2, 0x45

    .line 1004
    .line 1005
    aput-object v0, v1, v2

    .line 1006
    .line 1007
    new-instance v0, Lsni;

    .line 1008
    .line 1009
    const-string v2, "SMART_DICTATION_EXPLICIT_LP_DOWNLOAD_FAILED_TO_START"

    .line 1010
    .line 1011
    const/16 v4, 0x46

    .line 1012
    .line 1013
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1014
    .line 1015
    .line 1016
    sput-object v0, Lsni;->as:Lsni;

    .line 1017
    .line 1018
    const/16 v2, 0x46

    .line 1019
    .line 1020
    aput-object v0, v1, v2

    .line 1021
    .line 1022
    new-instance v0, Lsni;

    .line 1023
    .line 1024
    const-string v2, "SMART_DICTATION_EXPLICIT_LP_DOWNLOAD_FINISHED"

    .line 1025
    .line 1026
    const/16 v4, 0x47

    .line 1027
    .line 1028
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1029
    .line 1030
    .line 1031
    sput-object v0, Lsni;->at:Lsni;

    .line 1032
    .line 1033
    const/16 v2, 0x47

    .line 1034
    .line 1035
    aput-object v0, v1, v2

    .line 1036
    .line 1037
    new-instance v0, Lsni;

    .line 1038
    .line 1039
    const-string v2, "SMART_DICTATION_SENT_CONTEXT_DATA"

    .line 1040
    .line 1041
    const/16 v4, 0x48

    .line 1042
    .line 1043
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1044
    .line 1045
    .line 1046
    sput-object v0, Lsni;->au:Lsni;

    .line 1047
    .line 1048
    const/16 v2, 0x48

    .line 1049
    .line 1050
    aput-object v0, v1, v2

    .line 1051
    .line 1052
    new-instance v0, Lsni;

    .line 1053
    .line 1054
    const-string v2, "SMART_DICTATION_RAW_CONTACT_COUNT"

    .line 1055
    .line 1056
    const/16 v4, 0x49

    .line 1057
    .line 1058
    const-string v5, "Dictation.RawContactCount"

    .line 1059
    .line 1060
    invoke-direct {v0, v2, v4, v5}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1061
    .line 1062
    .line 1063
    sput-object v0, Lsni;->av:Lsni;

    .line 1064
    .line 1065
    const/16 v2, 0x49

    .line 1066
    .line 1067
    aput-object v0, v1, v2

    .line 1068
    .line 1069
    new-instance v0, Lsni;

    .line 1070
    .line 1071
    const-string v2, "SMART_DICTATION_UNCAPPED_CORRECTION_COUNT"

    .line 1072
    .line 1073
    const/16 v4, 0x4a

    .line 1074
    .line 1075
    const-string v5, "Dictation.UncappedCorrectionCount"

    .line 1076
    .line 1077
    invoke-direct {v0, v2, v4, v5}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1078
    .line 1079
    .line 1080
    sput-object v0, Lsni;->aw:Lsni;

    .line 1081
    .line 1082
    const/16 v2, 0x4a

    .line 1083
    .line 1084
    aput-object v0, v1, v2

    .line 1085
    .line 1086
    new-instance v0, Lsni;

    .line 1087
    .line 1088
    const-string v2, "SMART_DICTATION_CONTACT_CHARACTER_LENGTH"

    .line 1089
    .line 1090
    const/16 v4, 0x4b

    .line 1091
    .line 1092
    const-string v5, "Dictation.ContactLength"

    .line 1093
    .line 1094
    invoke-direct {v0, v2, v4, v5}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1095
    .line 1096
    .line 1097
    sput-object v0, Lsni;->ax:Lsni;

    .line 1098
    .line 1099
    const/16 v2, 0x4b

    .line 1100
    .line 1101
    aput-object v0, v1, v2

    .line 1102
    .line 1103
    new-instance v0, Lsni;

    .line 1104
    .line 1105
    const-string v2, "SMART_DICTATION_CORRECTION_CHARACTER_LENGTH"

    .line 1106
    .line 1107
    const/16 v4, 0x4c

    .line 1108
    .line 1109
    const-string v5, "Dictation.CorrectionLength"

    .line 1110
    .line 1111
    invoke-direct {v0, v2, v4, v5}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1112
    .line 1113
    .line 1114
    sput-object v0, Lsni;->ay:Lsni;

    .line 1115
    .line 1116
    const/16 v2, 0x4c

    .line 1117
    .line 1118
    aput-object v0, v1, v2

    .line 1119
    .line 1120
    new-instance v0, Lsni;

    .line 1121
    .line 1122
    const-string v2, "SMART_DICTATION_ASR_SESSION_SODA_START"

    .line 1123
    .line 1124
    const/16 v4, 0x4d

    .line 1125
    .line 1126
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1127
    .line 1128
    .line 1129
    sput-object v0, Lsni;->az:Lsni;

    .line 1130
    .line 1131
    const/16 v2, 0x4d

    .line 1132
    .line 1133
    aput-object v0, v1, v2

    .line 1134
    .line 1135
    new-instance v0, Lsni;

    .line 1136
    .line 1137
    const-string v2, "SMART_DICTATION_ASR_SESSION_SODA_ERROR"

    .line 1138
    .line 1139
    const/16 v4, 0x4e

    .line 1140
    .line 1141
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1142
    .line 1143
    .line 1144
    sput-object v0, Lsni;->aA:Lsni;

    .line 1145
    .line 1146
    const/16 v2, 0x4e

    .line 1147
    .line 1148
    aput-object v0, v1, v2

    .line 1149
    .line 1150
    new-instance v0, Lsni;

    .line 1151
    .line 1152
    const-string v2, "SMART_DICTATION_ASR_SESSION_SODA_FIRST_FINAL"

    .line 1153
    .line 1154
    const/16 v4, 0x4f

    .line 1155
    .line 1156
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1157
    .line 1158
    .line 1159
    sput-object v0, Lsni;->aB:Lsni;

    .line 1160
    .line 1161
    const/16 v2, 0x4f

    .line 1162
    .line 1163
    aput-object v0, v1, v2

    .line 1164
    .line 1165
    new-instance v0, Lsni;

    .line 1166
    .line 1167
    const-string v2, "SMART_DICTATION_AUDIO_SESSION_STARTED"

    .line 1168
    .line 1169
    const/16 v4, 0x50

    .line 1170
    .line 1171
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1172
    .line 1173
    .line 1174
    sput-object v0, Lsni;->aC:Lsni;

    .line 1175
    .line 1176
    const/16 v2, 0x50

    .line 1177
    .line 1178
    aput-object v0, v1, v2

    .line 1179
    .line 1180
    new-instance v0, Lsni;

    .line 1181
    .line 1182
    const-string v2, "SMART_DICTATION_ORATION_TRANSITION_LATENCY"

    .line 1183
    .line 1184
    const/16 v4, 0x51

    .line 1185
    .line 1186
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1187
    .line 1188
    .line 1189
    sput-object v0, Lsni;->aD:Lsni;

    .line 1190
    .line 1191
    const/16 v2, 0x51

    .line 1192
    .line 1193
    aput-object v0, v1, v2

    .line 1194
    .line 1195
    new-instance v0, Lsni;

    .line 1196
    .line 1197
    const-string v2, "SMART_DICTATION_AUDIO_SESSION_BYTES_RECEIVED"

    .line 1198
    .line 1199
    const/16 v4, 0x52

    .line 1200
    .line 1201
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1202
    .line 1203
    .line 1204
    sput-object v0, Lsni;->aE:Lsni;

    .line 1205
    .line 1206
    const/16 v2, 0x52

    .line 1207
    .line 1208
    aput-object v0, v1, v2

    .line 1209
    .line 1210
    new-instance v0, Lsni;

    .line 1211
    .line 1212
    const-string v2, "SMART_DICTATION_AUDIO_SESSION_CLOSED"

    .line 1213
    .line 1214
    const/16 v4, 0x53

    .line 1215
    .line 1216
    invoke-direct {v0, v2, v4, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1217
    .line 1218
    .line 1219
    sput-object v0, Lsni;->aF:Lsni;

    .line 1220
    .line 1221
    const/16 v2, 0x53

    .line 1222
    .line 1223
    aput-object v0, v1, v2

    .line 1224
    .line 1225
    new-instance v0, Lsni;

    .line 1226
    .line 1227
    const/16 v2, 0x54

    .line 1228
    .line 1229
    const-string v3, "Dictation.Sbg.EmptyFinalAfterNonEmptyPartial"

    .line 1230
    .line 1231
    const-string v4, "SMART_DICTATION_SBG_EMPTY_FINAL_AFTER_NON_EMPTY_PARTIAL"

    .line 1232
    .line 1233
    invoke-direct {v0, v4, v2, v3}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1234
    .line 1235
    .line 1236
    sput-object v0, Lsni;->aG:Lsni;

    .line 1237
    .line 1238
    aput-object v0, v1, v2

    .line 1239
    .line 1240
    new-instance v0, Lsni;

    .line 1241
    .line 1242
    const-string v2, "SMART_DICTATION_S3_EMPTY_FINAL_AFTER_NON_EMPTY_PARTIAL"

    .line 1243
    .line 1244
    const/16 v3, 0x55

    .line 1245
    .line 1246
    const-string v4, "Dictation.S3.EmptyFinalAfterNonEmptyPartial"

    .line 1247
    .line 1248
    invoke-direct {v0, v2, v3, v4}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1249
    .line 1250
    .line 1251
    sput-object v0, Lsni;->aH:Lsni;

    .line 1252
    .line 1253
    const/16 v2, 0x55

    .line 1254
    .line 1255
    aput-object v0, v1, v2

    .line 1256
    .line 1257
    new-instance v0, Lsni;

    .line 1258
    .line 1259
    const-string v2, "SMART_DICTATION_SBG_AUDIO_BUFFER_EVICTED"

    .line 1260
    .line 1261
    const/16 v3, 0x56

    .line 1262
    .line 1263
    const-string v4, "Dictation.Sbg.AudioBufferEvicted"

    .line 1264
    .line 1265
    invoke-direct {v0, v2, v3, v4}, Lsni;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 1266
    .line 1267
    .line 1268
    sput-object v0, Lsni;->aI:Lsni;

    .line 1269
    .line 1270
    const/16 v2, 0x56

    .line 1271
    .line 1272
    aput-object v0, v1, v2

    .line 1273
    .line 1274
    sput-object v1, Lsni;->aJ:[Lsni;

    .line 1275
    .line 1276
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lsni;->aK:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lsni;
    .locals 1

    .line 1
    sget-object v0, Lsni;->aJ:[Lsni;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lsni;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lsni;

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
    iget-object p0, p0, Lsni;->aK:Ljava/lang/String;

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
