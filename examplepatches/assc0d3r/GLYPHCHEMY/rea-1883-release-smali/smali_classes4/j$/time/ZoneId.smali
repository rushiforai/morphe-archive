.class public abstract Lj$/time/ZoneId;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Ljava/io/Serializable;


# static fields
.field public static final a:Ljava/util/Map;

.field private static final serialVersionUID:J = 0x798cab446e6L


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    const-string v0, "ACT"

    .line 2
    .line 3
    const-string v1, "Australia/Darwin"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const/16 v1, 0x1c

    .line 10
    .line 11
    new-array v2, v1, [Ljava/util/Map$Entry;

    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    aput-object v0, v2, v3

    .line 15
    .line 16
    const-string v0, "AET"

    .line 17
    .line 18
    const-string v4, "Australia/Sydney"

    .line 19
    .line 20
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const/4 v4, 0x1

    .line 25
    aput-object v0, v2, v4

    .line 26
    .line 27
    const-string v0, "AGT"

    .line 28
    .line 29
    const-string v4, "America/Argentina/Buenos_Aires"

    .line 30
    .line 31
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const/4 v4, 0x2

    .line 36
    aput-object v0, v2, v4

    .line 37
    .line 38
    const-string v0, "ART"

    .line 39
    .line 40
    const-string v4, "Africa/Cairo"

    .line 41
    .line 42
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    const/4 v4, 0x3

    .line 47
    aput-object v0, v2, v4

    .line 48
    .line 49
    const-string v0, "AST"

    .line 50
    .line 51
    const-string v4, "America/Anchorage"

    .line 52
    .line 53
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    const/4 v4, 0x4

    .line 58
    aput-object v0, v2, v4

    .line 59
    .line 60
    const-string v0, "BET"

    .line 61
    .line 62
    const-string v4, "America/Sao_Paulo"

    .line 63
    .line 64
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    const/4 v4, 0x5

    .line 69
    aput-object v0, v2, v4

    .line 70
    .line 71
    const-string v0, "BST"

    .line 72
    .line 73
    const-string v4, "Asia/Dhaka"

    .line 74
    .line 75
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    const/4 v4, 0x6

    .line 80
    aput-object v0, v2, v4

    .line 81
    .line 82
    const-string v0, "CAT"

    .line 83
    .line 84
    const-string v4, "Africa/Harare"

    .line 85
    .line 86
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    const/4 v4, 0x7

    .line 91
    aput-object v0, v2, v4

    .line 92
    .line 93
    const-string v0, "CNT"

    .line 94
    .line 95
    const-string v4, "America/St_Johns"

    .line 96
    .line 97
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    const/16 v4, 0x8

    .line 102
    .line 103
    aput-object v0, v2, v4

    .line 104
    .line 105
    const-string v0, "CST"

    .line 106
    .line 107
    const-string v4, "America/Chicago"

    .line 108
    .line 109
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    const/16 v4, 0x9

    .line 114
    .line 115
    aput-object v0, v2, v4

    .line 116
    .line 117
    const-string v0, "CTT"

    .line 118
    .line 119
    const-string v4, "Asia/Shanghai"

    .line 120
    .line 121
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    const/16 v4, 0xa

    .line 126
    .line 127
    aput-object v0, v2, v4

    .line 128
    .line 129
    const-string v0, "EAT"

    .line 130
    .line 131
    const-string v4, "Africa/Addis_Ababa"

    .line 132
    .line 133
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    const/16 v4, 0xb

    .line 138
    .line 139
    aput-object v0, v2, v4

    .line 140
    .line 141
    const-string v0, "ECT"

    .line 142
    .line 143
    const-string v4, "Europe/Paris"

    .line 144
    .line 145
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    const/16 v4, 0xc

    .line 150
    .line 151
    aput-object v0, v2, v4

    .line 152
    .line 153
    const-string v0, "IET"

    .line 154
    .line 155
    const-string v4, "America/Indiana/Indianapolis"

    .line 156
    .line 157
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    const/16 v4, 0xd

    .line 162
    .line 163
    aput-object v0, v2, v4

    .line 164
    .line 165
    const-string v0, "IST"

    .line 166
    .line 167
    const-string v4, "Asia/Kolkata"

    .line 168
    .line 169
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    const/16 v4, 0xe

    .line 174
    .line 175
    aput-object v0, v2, v4

    .line 176
    .line 177
    const-string v0, "JST"

    .line 178
    .line 179
    const-string v4, "Asia/Tokyo"

    .line 180
    .line 181
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    const/16 v4, 0xf

    .line 186
    .line 187
    aput-object v0, v2, v4

    .line 188
    .line 189
    const-string v0, "MIT"

    .line 190
    .line 191
    const-string v4, "Pacific/Apia"

    .line 192
    .line 193
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    const/16 v4, 0x10

    .line 198
    .line 199
    aput-object v0, v2, v4

    .line 200
    .line 201
    const-string v0, "NET"

    .line 202
    .line 203
    const-string v4, "Asia/Yerevan"

    .line 204
    .line 205
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    const/16 v4, 0x11

    .line 210
    .line 211
    aput-object v0, v2, v4

    .line 212
    .line 213
    const-string v0, "NST"

    .line 214
    .line 215
    const-string v4, "Pacific/Auckland"

    .line 216
    .line 217
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    const/16 v4, 0x12

    .line 222
    .line 223
    aput-object v0, v2, v4

    .line 224
    .line 225
    const-string v0, "PLT"

    .line 226
    .line 227
    const-string v4, "Asia/Karachi"

    .line 228
    .line 229
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    const/16 v4, 0x13

    .line 234
    .line 235
    aput-object v0, v2, v4

    .line 236
    .line 237
    const-string v0, "PNT"

    .line 238
    .line 239
    const-string v4, "America/Phoenix"

    .line 240
    .line 241
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 242
    .line 243
    .line 244
    move-result-object v0

    .line 245
    const/16 v4, 0x14

    .line 246
    .line 247
    aput-object v0, v2, v4

    .line 248
    .line 249
    const-string v0, "PRT"

    .line 250
    .line 251
    const-string v4, "America/Puerto_Rico"

    .line 252
    .line 253
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    const/16 v4, 0x15

    .line 258
    .line 259
    aput-object v0, v2, v4

    .line 260
    .line 261
    const-string v0, "PST"

    .line 262
    .line 263
    const-string v4, "America/Los_Angeles"

    .line 264
    .line 265
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    const/16 v4, 0x16

    .line 270
    .line 271
    aput-object v0, v2, v4

    .line 272
    .line 273
    const-string v0, "SST"

    .line 274
    .line 275
    const-string v4, "Pacific/Guadalcanal"

    .line 276
    .line 277
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    const/16 v4, 0x17

    .line 282
    .line 283
    aput-object v0, v2, v4

    .line 284
    .line 285
    const-string v0, "VST"

    .line 286
    .line 287
    const-string v4, "Asia/Ho_Chi_Minh"

    .line 288
    .line 289
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    const/16 v4, 0x18

    .line 294
    .line 295
    aput-object v0, v2, v4

    .line 296
    .line 297
    const-string v0, "EST"

    .line 298
    .line 299
    const-string v4, "-05:00"

    .line 300
    .line 301
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    const/16 v4, 0x19

    .line 306
    .line 307
    aput-object v0, v2, v4

    .line 308
    .line 309
    const-string v0, "MST"

    .line 310
    .line 311
    const-string v4, "-07:00"

    .line 312
    .line 313
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    const/16 v4, 0x1a

    .line 318
    .line 319
    aput-object v0, v2, v4

    .line 320
    .line 321
    const-string v0, "HST"

    .line 322
    .line 323
    const-string v4, "-10:00"

    .line 324
    .line 325
    invoke-static {v0, v4}, Lj$/com/android/tools/r8/c;->E(Ljava/lang/String;Ljava/lang/String;)Ljava/util/AbstractMap$SimpleImmutableEntry;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    const/16 v4, 0x1b

    .line 330
    .line 331
    aput-object v0, v2, v4

    .line 332
    .line 333
    new-instance v0, Ljava/util/HashMap;

    .line 334
    .line 335
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V

    .line 336
    .line 337
    .line 338
    :goto_0
    if-ge v3, v1, :cond_1

    .line 339
    .line 340
    aget-object v4, v2, v3

    .line 341
    .line 342
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 343
    .line 344
    .line 345
    move-result-object v5

    .line 346
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 347
    .line 348
    .line 349
    move-result-object v5

    .line 350
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object v4

    .line 354
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 355
    .line 356
    .line 357
    move-result-object v4

    .line 358
    invoke-virtual {v0, v5, v4}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v4

    .line 362
    if-nez v4, :cond_0

    .line 363
    .line 364
    add-int/lit8 v3, v3, 0x1

    .line 365
    .line 366
    goto :goto_0

    .line 367
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 368
    .line 369
    new-instance v1, Ljava/lang/StringBuilder;

    .line 370
    .line 371
    const-string v2, "duplicate key: "

    .line 372
    .line 373
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 377
    .line 378
    .line 379
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 384
    .line 385
    .line 386
    throw v0

    .line 387
    :cond_1
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    sput-object v0, Lj$/time/ZoneId;->a:Ljava/util/Map;

    .line 392
    .line 393
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    const-class v1, Lj$/time/ZoneOffset;

    .line 9
    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    const-class v0, Lj$/time/v;

    .line 17
    .line 18
    if-eq p0, v0, :cond_0

    .line 19
    .line 20
    new-instance p0, Ljava/lang/AssertionError;

    .line 21
    .line 22
    const-string v0, "Invalid subclass"

    .line 23
    .line 24
    invoke-direct {p0, v0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :cond_0
    return-void
.end method

.method public static D(Lj$/time/temporal/Temporal;)Lj$/time/ZoneId;
    .locals 3

    .line 1
    sget-object v0, Lj$/time/temporal/n;->e:Lj$/desugar/sun/nio/fs/n;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lj$/time/temporal/TemporalAccessor;->x(Lj$/time/temporal/TemporalQuery;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lj$/time/ZoneId;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    const-string v1, "Unable to obtain ZoneId from TemporalAccessor: "

    .line 24
    .line 25
    const-string v2, " of type "

    .line 26
    .line 27
    invoke-static {v1, v0, v2, p0}, Lj$/desugar/sun/nio/fs/h;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Lj$/time/f;->h(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    :cond_0
    return-object v0
.end method

.method public static F(Ljava/lang/String;Z)Lj$/time/ZoneId;
    .locals 2

    .line 1
    const-string v0, "zoneId"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x1

    .line 11
    if-le v0, v1, :cond_2

    .line 12
    .line 13
    const-string v0, "+"

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-nez v0, :cond_2

    .line 20
    .line 21
    const-string v0, "-"

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_2

    .line 28
    .line 29
    const-string v0, "UTC"

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-nez v0, :cond_1

    .line 36
    .line 37
    const-string v0, "GMT"

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-nez v0, :cond_1

    .line 44
    .line 45
    const-string v0, "UT"

    .line 46
    .line 47
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_0

    .line 52
    .line 53
    const/4 v0, 0x2

    .line 54
    invoke-static {p0, v0, p1}, Lj$/time/ZoneId;->H(Ljava/lang/String;IZ)Lj$/time/ZoneId;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    goto :goto_0

    .line 59
    :cond_0
    invoke-static {p0, p1}, Lj$/time/v;->J(Ljava/lang/String;Z)Lj$/time/v;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_0

    .line 64
    :cond_1
    const/4 v0, 0x3

    .line 65
    invoke-static {p0, v0, p1}, Lj$/time/ZoneId;->H(Ljava/lang/String;IZ)Lj$/time/ZoneId;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    goto :goto_0

    .line 70
    :cond_2
    invoke-static {p0}, Lj$/time/ZoneOffset;->K(Ljava/lang/String;)Lj$/time/ZoneOffset;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    :goto_0
    return-object p0
.end method

.method public static G(Ljava/lang/String;Lj$/time/ZoneOffset;)Lj$/time/ZoneId;
    .locals 1

    .line 1
    const-string v0, "prefix"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    const-string v0, "offset"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_2

    .line 16
    .line 17
    const-string v0, "GMT"

    .line 18
    .line 19
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-nez v0, :cond_0

    .line 24
    .line 25
    const-string v0, "UTC"

    .line 26
    .line 27
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_0

    .line 32
    .line 33
    const-string v0, "UT"

    .line 34
    .line 35
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-nez v0, :cond_0

    .line 40
    .line 41
    const-string p1, "prefix should be GMT, UTC or UT, is: "

    .line 42
    .line 43
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    const/4 p1, 0x0

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    invoke-virtual {p1}, Lj$/time/ZoneOffset;->getTotalSeconds()I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    if-eqz v0, :cond_1

    .line 57
    .line 58
    iget-object v0, p1, Lj$/time/ZoneOffset;->c:Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    :cond_1
    new-instance v0, Lj$/time/v;

    .line 65
    .line 66
    invoke-virtual {p1}, Lj$/time/ZoneOffset;->getRules()Lj$/time/zone/ZoneRules;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    invoke-direct {v0, p0, p1}, Lj$/time/v;-><init>(Ljava/lang/String;Lj$/time/zone/ZoneRules;)V

    .line 71
    .line 72
    .line 73
    move-object p1, v0

    .line 74
    :cond_2
    :goto_0
    return-object p1
.end method

.method public static H(Ljava/lang/String;IZ)Lj$/time/ZoneId;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0, p1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-ne v1, p1, :cond_0

    .line 11
    .line 12
    sget-object p0, Lj$/time/ZoneOffset;->UTC:Lj$/time/ZoneOffset;

    .line 13
    .line 14
    invoke-static {v0, p0}, Lj$/time/ZoneId;->G(Ljava/lang/String;Lj$/time/ZoneOffset;)Lj$/time/ZoneId;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const/16 v2, 0x2b

    .line 24
    .line 25
    if-eq v1, v2, :cond_1

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Ljava/lang/String;->charAt(I)C

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    const/16 v2, 0x2d

    .line 32
    .line 33
    if-eq v1, v2, :cond_1

    .line 34
    .line 35
    invoke-static {p0, p2}, Lj$/time/v;->J(Ljava/lang/String;Z)Lj$/time/v;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    goto :goto_0

    .line 40
    :cond_1
    :try_start_0
    invoke-virtual {p0, p1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-static {p1}, Lj$/time/ZoneOffset;->K(Ljava/lang/String;)Lj$/time/ZoneOffset;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    sget-object p2, Lj$/time/ZoneOffset;->UTC:Lj$/time/ZoneOffset;

    .line 49
    .line 50
    if-ne p1, p2, :cond_2

    .line 51
    .line 52
    invoke-static {v0, p1}, Lj$/time/ZoneId;->G(Ljava/lang/String;Lj$/time/ZoneOffset;)Lj$/time/ZoneId;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    goto :goto_0

    .line 57
    :cond_2
    invoke-static {v0, p1}, Lj$/time/ZoneId;->G(Ljava/lang/String;Lj$/time/ZoneOffset;)Lj$/time/ZoneId;

    .line 58
    .line 59
    .line 60
    move-result-object p0
    :try_end_0
    .catch Lj$/time/DateTimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 61
    :goto_0
    return-object p0

    .line 62
    :catch_0
    move-exception p1

    .line 63
    new-instance p2, Lj$/time/DateTimeException;

    .line 64
    .line 65
    const-string v0, "Invalid ID for offset-based ZoneId: "

    .line 66
    .line 67
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-direct {p2, p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    throw p2
.end method

.method public static of(Ljava/lang/String;)Lj$/time/ZoneId;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-static {p0, v0}, Lj$/time/ZoneId;->F(Ljava/lang/String;Z)Lj$/time/ZoneId;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    return-object p0
.end method

.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 0

    .line 1
    new-instance p0, Ljava/io/InvalidObjectException;

    .line 2
    .line 3
    const-string p1, "Deserialization via serialization delegate"

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ljava/io/InvalidObjectException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    throw p0
.end method

.method public static systemDefault()Lj$/time/ZoneId;
    .locals 3

    .line 1
    invoke-static {}, Ljava/util/TimeZone;->getDefault()Ljava/util/TimeZone;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Ljava/util/TimeZone;->getID()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    const-string v1, "zoneId"

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    const-string v1, "aliasMap"

    .line 15
    .line 16
    sget-object v2, Lj$/time/ZoneId;->a:Ljava/util/Map;

    .line 17
    .line 18
    invoke-static {v2, v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    invoke-interface {v2, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    check-cast v1, Ljava/lang/String;

    .line 26
    .line 27
    invoke-static {v1, v0}, Lj$/util/Objects;->requireNonNullElse(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Ljava/lang/String;

    .line 32
    .line 33
    invoke-static {v0}, Lj$/time/ZoneId;->of(Ljava/lang/String;)Lj$/time/ZoneId;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    return-object v0
.end method

.method private writeReplace()Ljava/lang/Object;
    .locals 2

    .line 1
    new-instance v0, Lj$/time/q;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, v1, p0}, Lj$/time/q;-><init>(BLjava/lang/Object;)V

    .line 5
    .line 6
    .line 7
    return-object v0
.end method


# virtual methods
.method public abstract E()Ljava/lang/String;
.end method

.method public abstract I(Ljava/io/ObjectOutput;)V
.end method

.method public equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    if-ne p0, p1, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p1, Lj$/time/ZoneId;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p1, Lj$/time/ZoneId;

    .line 10
    .line 11
    invoke-virtual {p0}, Lj$/time/ZoneId;->E()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-virtual {p1}, Lj$/time/ZoneId;->E()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    const/4 p0, 0x0

    .line 25
    :goto_0
    return p0
.end method

.method public abstract getRules()Lj$/time/zone/ZoneRules;
.end method

.method public hashCode()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lj$/time/ZoneId;->E()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public toString()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lj$/time/ZoneId;->E()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
