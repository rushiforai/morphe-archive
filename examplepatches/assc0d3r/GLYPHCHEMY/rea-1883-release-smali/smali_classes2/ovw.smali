.class public final enum Lovw;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum A:Lovw;

.field public static final enum B:Lovw;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field

.field private static final synthetic D:[Lovw;

.field public static final enum a:Lovw;

.field public static final enum b:Lovw;

.field public static final enum c:Lovw;

.field public static final enum d:Lovw;

.field public static final enum e:Lovw;

.field public static final enum f:Lovw;

.field public static final enum g:Lovw;

.field public static final enum h:Lovw;

.field public static final enum i:Lovw;

.field public static final enum j:Lovw;

.field public static final enum k:Lovw;

.field public static final enum l:Lovw;

.field public static final enum m:Lovw;

.field public static final enum n:Lovw;

.field public static final enum o:Lovw;

.field public static final enum p:Lovw;

.field public static final enum q:Lovw;

.field public static final enum r:Lovw;

.field public static final enum s:Lovw;

.field public static final enum t:Lovw;

.field public static final enum u:Lovw;

.field public static final enum v:Lovw;

.field public static final enum w:Lovw;

.field public static final enum x:Lovw;

.field public static final enum y:Lovw;

.field public static final enum z:Lovw;


# instance fields
.field public final C:I


# direct methods
.method static constructor <clinit>()V
    .locals 11

    .line 1
    new-instance v0, Lovw;

    .line 2
    .line 3
    const-string v1, "NO_ERROR"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lovw;->a:Lovw;

    .line 10
    .line 11
    const/16 v1, 0x1c

    .line 12
    .line 13
    new-array v1, v1, [Lovw;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lovw;

    .line 18
    .line 19
    const-string v2, "NO_OR_EMPTY_RESPONSE"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lovw;->b:Lovw;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lovw;

    .line 30
    .line 31
    const-string v2, "SAME_WITH_REQUEST"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lovw;->c:Lovw;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lovw;

    .line 42
    .line 43
    const-string v2, "CANCELLED"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lovw;->d:Lovw;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lovw;

    .line 54
    .line 55
    const-string v2, "TIMEOUT"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    const/4 v4, 0x6

    .line 59
    invoke-direct {v0, v2, v3, v4}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Lovw;->e:Lovw;

    .line 63
    .line 64
    aput-object v0, v1, v3

    .line 65
    .line 66
    new-instance v0, Lovw;

    .line 67
    .line 68
    const-string v2, "OTHER"

    .line 69
    .line 70
    const/4 v5, 0x5

    .line 71
    invoke-direct {v0, v2, v5, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 72
    .line 73
    .line 74
    sput-object v0, Lovw;->f:Lovw;

    .line 75
    .line 76
    aput-object v0, v1, v5

    .line 77
    .line 78
    new-instance v0, Lovw;

    .line 79
    .line 80
    const-string v2, "FILTERED_BEFORE_REQUEST"

    .line 81
    .line 82
    const/16 v3, 0x10

    .line 83
    .line 84
    invoke-direct {v0, v2, v4, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 85
    .line 86
    .line 87
    sput-object v0, Lovw;->g:Lovw;

    .line 88
    .line 89
    aput-object v0, v1, v4

    .line 90
    .line 91
    new-instance v0, Lovw;

    .line 92
    .line 93
    const-string v2, "FILTERED_OUT_BY_SERVER"

    .line 94
    .line 95
    const/4 v4, 0x7

    .line 96
    const/16 v5, 0x12

    .line 97
    .line 98
    invoke-direct {v0, v2, v4, v5}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 99
    .line 100
    .line 101
    sput-object v0, Lovw;->h:Lovw;

    .line 102
    .line 103
    aput-object v0, v1, v4

    .line 104
    .line 105
    new-instance v0, Lovw;

    .line 106
    .line 107
    const-string v2, "FILTERED_OUT_BY_POST_PROCESSOR"

    .line 108
    .line 109
    const/16 v6, 0x8

    .line 110
    .line 111
    const/16 v7, 0x13

    .line 112
    .line 113
    invoke-direct {v0, v2, v6, v7}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 114
    .line 115
    .line 116
    sput-object v0, Lovw;->i:Lovw;

    .line 117
    .line 118
    aput-object v0, v1, v6

    .line 119
    .line 120
    new-instance v0, Lovw;

    .line 121
    .line 122
    const-string v2, "FILTERED_OUT_BY_MODEL_SAFETY_RESPONSE"

    .line 123
    .line 124
    const/16 v8, 0x9

    .line 125
    .line 126
    const/16 v9, 0x18

    .line 127
    .line 128
    invoke-direct {v0, v2, v8, v9}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 129
    .line 130
    .line 131
    sput-object v0, Lovw;->j:Lovw;

    .line 132
    .line 133
    aput-object v0, v1, v8

    .line 134
    .line 135
    new-instance v0, Lovw;

    .line 136
    .line 137
    const-string v2, "AI_CORE_CONNECTION_ERROR"

    .line 138
    .line 139
    const/16 v10, 0xa

    .line 140
    .line 141
    invoke-direct {v0, v2, v10, v4}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 142
    .line 143
    .line 144
    sput-object v0, Lovw;->k:Lovw;

    .line 145
    .line 146
    aput-object v0, v1, v10

    .line 147
    .line 148
    new-instance v0, Lovw;

    .line 149
    .line 150
    const-string v2, "UNKNOWN_SERVER_ERROR"

    .line 151
    .line 152
    const/16 v4, 0xb

    .line 153
    .line 154
    invoke-direct {v0, v2, v4, v6}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 155
    .line 156
    .line 157
    sput-object v0, Lovw;->l:Lovw;

    .line 158
    .line 159
    aput-object v0, v1, v4

    .line 160
    .line 161
    new-instance v0, Lovw;

    .line 162
    .line 163
    const-string v2, "TEXT_CONTAINS_UNSUPPORTED_LANGUAGES"

    .line 164
    .line 165
    const/16 v6, 0xc

    .line 166
    .line 167
    invoke-direct {v0, v2, v6, v8}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 168
    .line 169
    .line 170
    sput-object v0, Lovw;->m:Lovw;

    .line 171
    .line 172
    aput-object v0, v1, v6

    .line 173
    .line 174
    new-instance v0, Lovw;

    .line 175
    .line 176
    const-string v2, "AI_CORE_MODEL_NOT_READY"

    .line 177
    .line 178
    const/16 v8, 0xd

    .line 179
    .line 180
    invoke-direct {v0, v2, v8, v10}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 181
    .line 182
    .line 183
    sput-object v0, Lovw;->n:Lovw;

    .line 184
    .line 185
    aput-object v0, v1, v8

    .line 186
    .line 187
    new-instance v0, Lovw;

    .line 188
    .line 189
    const-string v2, "AI_CORE_BUSY"

    .line 190
    .line 191
    const/16 v10, 0xe

    .line 192
    .line 193
    invoke-direct {v0, v2, v10, v4}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 194
    .line 195
    .line 196
    sput-object v0, Lovw;->o:Lovw;

    .line 197
    .line 198
    aput-object v0, v1, v10

    .line 199
    .line 200
    new-instance v0, Lovw;

    .line 201
    .line 202
    const-string v2, "AI_CORE_OTHER_ERROR"

    .line 203
    .line 204
    const/16 v4, 0xf

    .line 205
    .line 206
    invoke-direct {v0, v2, v4, v6}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 207
    .line 208
    .line 209
    sput-object v0, Lovw;->p:Lovw;

    .line 210
    .line 211
    aput-object v0, v1, v4

    .line 212
    .line 213
    new-instance v0, Lovw;

    .line 214
    .line 215
    const-string v2, "TEXT_INVALID"

    .line 216
    .line 217
    invoke-direct {v0, v2, v3, v8}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 218
    .line 219
    .line 220
    sput-object v0, Lovw;->q:Lovw;

    .line 221
    .line 222
    aput-object v0, v1, v3

    .line 223
    .line 224
    new-instance v0, Lovw;

    .line 225
    .line 226
    const-string v2, "MODEL_NOT_READY"

    .line 227
    .line 228
    const/16 v3, 0x11

    .line 229
    .line 230
    invoke-direct {v0, v2, v3, v10}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 231
    .line 232
    .line 233
    sput-object v0, Lovw;->r:Lovw;

    .line 234
    .line 235
    aput-object v0, v1, v3

    .line 236
    .line 237
    new-instance v0, Lovw;

    .line 238
    .line 239
    const-string v2, "AI_CORE_BLOCKED_CANNED_RESPONSE"

    .line 240
    .line 241
    invoke-direct {v0, v2, v5, v4}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 242
    .line 243
    .line 244
    sput-object v0, Lovw;->s:Lovw;

    .line 245
    .line 246
    aput-object v0, v1, v5

    .line 247
    .line 248
    new-instance v0, Lovw;

    .line 249
    .line 250
    const-string v2, "AI_CORE_LOAD_MODEL_TIMEOUT"

    .line 251
    .line 252
    invoke-direct {v0, v2, v7, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 253
    .line 254
    .line 255
    sput-object v0, Lovw;->t:Lovw;

    .line 256
    .line 257
    aput-object v0, v1, v7

    .line 258
    .line 259
    new-instance v0, Lovw;

    .line 260
    .line 261
    const-string v2, "CANCELLED_INVALIDATE"

    .line 262
    .line 263
    const/16 v3, 0x14

    .line 264
    .line 265
    invoke-direct {v0, v2, v3, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 266
    .line 267
    .line 268
    sput-object v0, Lovw;->u:Lovw;

    .line 269
    .line 270
    aput-object v0, v1, v3

    .line 271
    .line 272
    new-instance v0, Lovw;

    .line 273
    .line 274
    const-string v2, "AI_CORE_BLOCKED_HADES"

    .line 275
    .line 276
    const/16 v3, 0x15

    .line 277
    .line 278
    invoke-direct {v0, v2, v3, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 279
    .line 280
    .line 281
    sput-object v0, Lovw;->v:Lovw;

    .line 282
    .line 283
    const/16 v2, 0x15

    .line 284
    .line 285
    aput-object v0, v1, v2

    .line 286
    .line 287
    new-instance v0, Lovw;

    .line 288
    .line 289
    const-string v2, "AI_CORE_HADES_INTERNAL_ERROR"

    .line 290
    .line 291
    const/16 v3, 0x16

    .line 292
    .line 293
    invoke-direct {v0, v2, v3, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 294
    .line 295
    .line 296
    sput-object v0, Lovw;->w:Lovw;

    .line 297
    .line 298
    const/16 v2, 0x16

    .line 299
    .line 300
    aput-object v0, v1, v2

    .line 301
    .line 302
    new-instance v0, Lovw;

    .line 303
    .line 304
    const-string v2, "TEXT_INVALID_SINGLE_EMOJI"

    .line 305
    .line 306
    const/16 v3, 0x17

    .line 307
    .line 308
    invoke-direct {v0, v2, v3, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 309
    .line 310
    .line 311
    sput-object v0, Lovw;->x:Lovw;

    .line 312
    .line 313
    const/16 v2, 0x17

    .line 314
    .line 315
    aput-object v0, v1, v2

    .line 316
    .line 317
    new-instance v0, Lovw;

    .line 318
    .line 319
    const-string v2, "PRIVATE_INFERENCE_NO_NETWORK"

    .line 320
    .line 321
    const/16 v3, 0x1e

    .line 322
    .line 323
    invoke-direct {v0, v2, v9, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 324
    .line 325
    .line 326
    sput-object v0, Lovw;->y:Lovw;

    .line 327
    .line 328
    aput-object v0, v1, v9

    .line 329
    .line 330
    new-instance v0, Lovw;

    .line 331
    .line 332
    const/16 v2, 0x19

    .line 333
    .line 334
    const/16 v3, 0x1f

    .line 335
    .line 336
    const-string v4, "PRIVATE_INFERENCE_CONNECTION_ERROR"

    .line 337
    .line 338
    invoke-direct {v0, v4, v2, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 339
    .line 340
    .line 341
    sput-object v0, Lovw;->z:Lovw;

    .line 342
    .line 343
    aput-object v0, v1, v2

    .line 344
    .line 345
    new-instance v0, Lovw;

    .line 346
    .line 347
    const/16 v2, 0x1a

    .line 348
    .line 349
    const/16 v3, 0x20

    .line 350
    .line 351
    const-string v4, "PRIVATE_INFERENCE_INTERNAL_ERROR"

    .line 352
    .line 353
    invoke-direct {v0, v4, v2, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 354
    .line 355
    .line 356
    sput-object v0, Lovw;->A:Lovw;

    .line 357
    .line 358
    aput-object v0, v1, v2

    .line 359
    .line 360
    new-instance v0, Lovw;

    .line 361
    .line 362
    const/16 v2, 0x1b

    .line 363
    .line 364
    const/16 v3, 0x21

    .line 365
    .line 366
    const-string v4, "PRIVATE_INFERENCE_REQUIRED_BUT_NOT_ENABLED"

    .line 367
    .line 368
    invoke-direct {v0, v4, v2, v3}, Lovw;-><init>(Ljava/lang/String;II)V

    .line 369
    .line 370
    .line 371
    sput-object v0, Lovw;->B:Lovw;

    .line 372
    .line 373
    aput-object v0, v1, v2

    .line 374
    .line 375
    sput-object v1, Lovw;->D:[Lovw;

    .line 376
    .line 377
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lovw;->C:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lovw;
    .locals 1

    .line 1
    sget-object v0, Lovw;->D:[Lovw;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lovw;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lovw;

    .line 8
    .line 9
    return-object v0
.end method
