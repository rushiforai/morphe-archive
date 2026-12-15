.class public final Ltju;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ljava/util/Map;

.field public static final c:Lvki;


# instance fields
.field public final b:Llhc;


# direct methods
.method static constructor <clinit>()V
    .locals 11

    .line 1
    new-instance v0, Lvki;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltju;->c:Lvki;

    .line 7
    .line 8
    new-instance v0, Ljava/util/Locale;

    .line 9
    .line 10
    const-string v1, "en"

    .line 11
    .line 12
    const-string v2, "US"

    .line 13
    .line 14
    invoke-direct {v0, v1, v2}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    const/16 v3, 0x1a

    .line 18
    .line 19
    new-array v3, v3, [Ljava/util/Locale;

    .line 20
    .line 21
    const/4 v4, 0x0

    .line 22
    aput-object v0, v3, v4

    .line 23
    .line 24
    new-instance v0, Ljava/util/Locale;

    .line 25
    .line 26
    const-string v4, "CA"

    .line 27
    .line 28
    invoke-direct {v0, v1, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    const/4 v5, 0x1

    .line 32
    aput-object v0, v3, v5

    .line 33
    .line 34
    new-instance v0, Ljava/util/Locale;

    .line 35
    .line 36
    const-string v5, "GB"

    .line 37
    .line 38
    invoke-direct {v0, v1, v5}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    const/4 v5, 0x2

    .line 42
    aput-object v0, v3, v5

    .line 43
    .line 44
    new-instance v0, Ljava/util/Locale;

    .line 45
    .line 46
    const-string v5, "AU"

    .line 47
    .line 48
    invoke-direct {v0, v1, v5}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    const/4 v5, 0x3

    .line 52
    aput-object v0, v3, v5

    .line 53
    .line 54
    new-instance v0, Ljava/util/Locale;

    .line 55
    .line 56
    const-string v5, "IN"

    .line 57
    .line 58
    invoke-direct {v0, v1, v5}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    const/4 v6, 0x4

    .line 62
    aput-object v0, v3, v6

    .line 63
    .line 64
    new-instance v0, Ljava/util/Locale;

    .line 65
    .line 66
    const-string v6, "IE"

    .line 67
    .line 68
    invoke-direct {v0, v1, v6}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    const/4 v6, 0x5

    .line 72
    aput-object v0, v3, v6

    .line 73
    .line 74
    new-instance v0, Ljava/util/Locale;

    .line 75
    .line 76
    const-string v6, "SG"

    .line 77
    .line 78
    invoke-direct {v0, v1, v6}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    const/4 v1, 0x6

    .line 82
    aput-object v0, v3, v1

    .line 83
    .line 84
    new-instance v0, Ljava/util/Locale;

    .line 85
    .line 86
    const-string v1, "DE"

    .line 87
    .line 88
    const-string v6, "de"

    .line 89
    .line 90
    invoke-direct {v0, v6, v1}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    const/4 v1, 0x7

    .line 94
    aput-object v0, v3, v1

    .line 95
    .line 96
    new-instance v0, Ljava/util/Locale;

    .line 97
    .line 98
    const-string v1, "AT"

    .line 99
    .line 100
    invoke-direct {v0, v6, v1}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    const/16 v1, 0x8

    .line 104
    .line 105
    aput-object v0, v3, v1

    .line 106
    .line 107
    new-instance v0, Ljava/util/Locale;

    .line 108
    .line 109
    const-string v1, "CH"

    .line 110
    .line 111
    invoke-direct {v0, v6, v1}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    const/16 v7, 0x9

    .line 115
    .line 116
    aput-object v0, v3, v7

    .line 117
    .line 118
    new-instance v0, Ljava/util/Locale;

    .line 119
    .line 120
    const-string v8, "BE"

    .line 121
    .line 122
    invoke-direct {v0, v6, v8}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    const/16 v6, 0xa

    .line 126
    .line 127
    aput-object v0, v3, v6

    .line 128
    .line 129
    new-instance v0, Ljava/util/Locale;

    .line 130
    .line 131
    const-string v9, "FR"

    .line 132
    .line 133
    const-string v10, "fr"

    .line 134
    .line 135
    invoke-direct {v0, v10, v9}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    const/16 v9, 0xb

    .line 139
    .line 140
    aput-object v0, v3, v9

    .line 141
    .line 142
    new-instance v0, Ljava/util/Locale;

    .line 143
    .line 144
    invoke-direct {v0, v10, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    const/16 v4, 0xc

    .line 148
    .line 149
    aput-object v0, v3, v4

    .line 150
    .line 151
    new-instance v0, Ljava/util/Locale;

    .line 152
    .line 153
    invoke-direct {v0, v10, v1}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 154
    .line 155
    .line 156
    const/16 v4, 0xd

    .line 157
    .line 158
    aput-object v0, v3, v4

    .line 159
    .line 160
    new-instance v0, Ljava/util/Locale;

    .line 161
    .line 162
    invoke-direct {v0, v10, v8}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    const/16 v4, 0xe

    .line 166
    .line 167
    aput-object v0, v3, v4

    .line 168
    .line 169
    new-instance v0, Ljava/util/Locale;

    .line 170
    .line 171
    const-string v4, "es"

    .line 172
    .line 173
    invoke-direct {v0, v4, v2}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 174
    .line 175
    .line 176
    const/16 v2, 0xf

    .line 177
    .line 178
    aput-object v0, v3, v2

    .line 179
    .line 180
    new-instance v0, Ljava/util/Locale;

    .line 181
    .line 182
    const-string v2, "ES"

    .line 183
    .line 184
    invoke-direct {v0, v4, v2}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 185
    .line 186
    .line 187
    const/16 v2, 0x10

    .line 188
    .line 189
    aput-object v0, v3, v2

    .line 190
    .line 191
    new-instance v0, Ljava/util/Locale;

    .line 192
    .line 193
    const-string v4, "IT"

    .line 194
    .line 195
    const-string v8, "it"

    .line 196
    .line 197
    invoke-direct {v0, v8, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    const/16 v4, 0x11

    .line 201
    .line 202
    aput-object v0, v3, v4

    .line 203
    .line 204
    new-instance v0, Ljava/util/Locale;

    .line 205
    .line 206
    invoke-direct {v0, v8, v1}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 207
    .line 208
    .line 209
    const/16 v1, 0x12

    .line 210
    .line 211
    aput-object v0, v3, v1

    .line 212
    .line 213
    new-instance v0, Ljava/util/Locale;

    .line 214
    .line 215
    const-string v1, "ja"

    .line 216
    .line 217
    const-string v4, "JP"

    .line 218
    .line 219
    invoke-direct {v0, v1, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    const/16 v1, 0x13

    .line 223
    .line 224
    aput-object v0, v3, v1

    .line 225
    .line 226
    new-instance v0, Ljava/util/Locale;

    .line 227
    .line 228
    const-string v1, "hi"

    .line 229
    .line 230
    invoke-direct {v0, v1, v5}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 231
    .line 232
    .line 233
    const/16 v1, 0x14

    .line 234
    .line 235
    aput-object v0, v3, v1

    .line 236
    .line 237
    new-instance v0, Ljava/util/Locale;

    .line 238
    .line 239
    const-string v1, "zh"

    .line 240
    .line 241
    const-string v4, "TW"

    .line 242
    .line 243
    invoke-direct {v0, v1, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    const/16 v1, 0x15

    .line 247
    .line 248
    aput-object v0, v3, v1

    .line 249
    .line 250
    new-instance v0, Ljava/util/Locale;

    .line 251
    .line 252
    const-string v1, "da"

    .line 253
    .line 254
    const-string v4, "DK"

    .line 255
    .line 256
    invoke-direct {v0, v1, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 257
    .line 258
    .line 259
    const/16 v1, 0x16

    .line 260
    .line 261
    aput-object v0, v3, v1

    .line 262
    .line 263
    new-instance v0, Ljava/util/Locale;

    .line 264
    .line 265
    const-string v1, "nl"

    .line 266
    .line 267
    const-string v4, "NL"

    .line 268
    .line 269
    invoke-direct {v0, v1, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    const/16 v1, 0x17

    .line 273
    .line 274
    aput-object v0, v3, v1

    .line 275
    .line 276
    new-instance v0, Ljava/util/Locale;

    .line 277
    .line 278
    const-string v1, "nb"

    .line 279
    .line 280
    const-string v4, "NO"

    .line 281
    .line 282
    invoke-direct {v0, v1, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    const/16 v1, 0x18

    .line 286
    .line 287
    aput-object v0, v3, v1

    .line 288
    .line 289
    new-instance v0, Ljava/util/Locale;

    .line 290
    .line 291
    const-string v1, "sv"

    .line 292
    .line 293
    const-string v4, "SE"

    .line 294
    .line 295
    invoke-direct {v0, v1, v4}, Ljava/util/Locale;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    const/16 v1, 0x19

    .line 299
    .line 300
    aput-object v0, v3, v1

    .line 301
    .line 302
    invoke-static {v3}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 303
    .line 304
    .line 305
    move-result-object v0

    .line 306
    if-nez v0, :cond_0

    .line 307
    .line 308
    const-string v1, "<this>"

    .line 309
    .line 310
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 311
    .line 312
    .line 313
    :cond_0
    new-instance v1, Lacus;

    .line 314
    .line 315
    new-instance v3, Lsfu;

    .line 316
    .line 317
    invoke-direct {v3, v0, v7}, Lsfu;-><init>(Ljava/lang/Object;I)V

    .line 318
    .line 319
    .line 320
    invoke-direct {v1, v3}, Lacus;-><init>(Lacxh;)V

    .line 321
    .line 322
    .line 323
    invoke-static {v1, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 324
    .line 325
    .line 326
    move-result v0

    .line 327
    invoke-static {v0}, Lzws;->Y(I)I

    .line 328
    .line 329
    .line 330
    move-result v0

    .line 331
    invoke-static {v0, v2}, Lacyo;->r(II)I

    .line 332
    .line 333
    .line 334
    move-result v0

    .line 335
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 336
    .line 337
    invoke-direct {v2, v0}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 338
    .line 339
    .line 340
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 345
    .line 346
    .line 347
    move-result v1

    .line 348
    if-eqz v1, :cond_1

    .line 349
    .line 350
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 351
    .line 352
    .line 353
    move-result-object v1

    .line 354
    check-cast v1, Lacur;

    .line 355
    .line 356
    iget v3, v1, Lacur;->a:I

    .line 357
    .line 358
    iget-object v1, v1, Lacur;->b:Ljava/lang/Object;

    .line 359
    .line 360
    check-cast v1, Ljava/util/Locale;

    .line 361
    .line 362
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 363
    .line 364
    .line 365
    move-result-object v3

    .line 366
    new-instance v4, Lactk;

    .line 367
    .line 368
    invoke-direct {v4, v1, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 369
    .line 370
    .line 371
    iget-object v1, v4, Lactk;->a:Ljava/lang/Object;

    .line 372
    .line 373
    iget-object v3, v4, Lactk;->b:Ljava/lang/Object;

    .line 374
    .line 375
    invoke-interface {v2, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    goto :goto_0

    .line 379
    :cond_1
    sput-object v2, Ltju;->a:Ljava/util/Map;

    .line 380
    .line 381
    return-void
.end method

.method public constructor <init>(Llhc;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "keyboardGlobalState"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Ltju;->b:Llhc;

    .line 12
    .line 13
    return-void
.end method
