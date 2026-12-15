.class public final Lofn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lxhg;

.field private static final c:Ljava/util/concurrent/atomic/AtomicReference;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/emoji/picker/EmojiFontRevisionUtil"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lofn;->b:Lxhg;

    .line 8
    .line 9
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lofn;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 16
    .line 17
    return-void
.end method

.method public static a()Lofl;
    .locals 23

    .line 1
    sget-object v0, Lofn;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lofl;

    .line 8
    .line 9
    if-nez v1, :cond_b

    .line 10
    .line 11
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 12
    .line 13
    const/16 v2, 0x25

    .line 14
    .line 15
    if-lt v1, v2, :cond_a

    .line 16
    .line 17
    :try_start_0
    new-instance v8, Landroid/graphics/Paint;

    .line 18
    .line 19
    invoke-direct {v8}, Landroid/graphics/Paint;-><init>()V

    .line 20
    .line 21
    .line 22
    const-string v0, "\ud83e\udd1d"

    .line 23
    .line 24
    const/4 v6, 0x0

    .line 25
    const/4 v7, 0x0

    .line 26
    const/4 v1, 0x0

    .line 27
    const/4 v2, 0x2

    .line 28
    const/4 v3, 0x0

    .line 29
    const/4 v4, 0x2

    .line 30
    const/4 v5, 0x0

    .line 31
    invoke-static/range {v0 .. v8}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/CharSequence;IIIIFFZLandroid/graphics/Paint;)Landroid/graphics/text/PositionedGlyphs;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-static {v0}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/text/PositionedGlyphs;)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-lez v1, :cond_9

    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    invoke-static {v0, v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/text/PositionedGlyphs;I)Landroid/graphics/fonts/Font;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    if-eqz v0, :cond_9

    .line 47
    .line 48
    invoke-static {v0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/fonts/Font;)Ljava/nio/ByteBuffer;

    .line 49
    .line 50
    .line 51
    move-result-object v2

    .line 52
    invoke-static {v0}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/fonts/Font;)I

    .line 53
    .line 54
    .line 55
    move-result v0

    .line 56
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->asReadOnlyBuffer()Ljava/nio/ByteBuffer;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    sget-object v3, Ljava/nio/ByteOrder;->BIG_ENDIAN:Ljava/nio/ByteOrder;

    .line 61
    .line 62
    invoke-virtual {v2, v3}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->limit()I

    .line 67
    .line 68
    .line 69
    move-result v3

    .line 70
    int-to-long v3, v3

    .line 71
    const-wide/16 v5, 0xc

    .line 72
    .line 73
    cmp-long v7, v3, v5

    .line 74
    .line 75
    if-ltz v7, :cond_5

    .line 76
    .line 77
    if-ltz v0, :cond_5

    .line 78
    .line 79
    invoke-virtual {v2, v1}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 80
    .line 81
    .line 82
    move-result v7

    .line 83
    const v9, 0x74746366

    .line 84
    .line 85
    .line 86
    if-ne v7, v9, :cond_0

    .line 87
    .line 88
    const/16 v7, 0x8

    .line 89
    .line 90
    invoke-virtual {v2, v7}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 91
    .line 92
    .line 93
    move-result v7

    .line 94
    invoke-static {v7}, Lnrp;->s(I)J

    .line 95
    .line 96
    .line 97
    move-result-wide v9

    .line 98
    int-to-long v11, v0

    .line 99
    const/4 v0, 0x2

    .line 100
    shl-long v13, v11, v0

    .line 101
    .line 102
    move-wide v15, v5

    .line 103
    add-long v5, v13, v15

    .line 104
    .line 105
    cmp-long v0, v11, v9

    .line 106
    .line 107
    if-gez v0, :cond_5

    .line 108
    .line 109
    const-wide/16 v9, 0x10

    .line 110
    .line 111
    add-long/2addr v13, v9

    .line 112
    cmp-long v0, v13, v3

    .line 113
    .line 114
    if-gtz v0, :cond_5

    .line 115
    .line 116
    long-to-int v0, v5

    .line 117
    invoke-virtual {v2, v0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    invoke-static {v0}, Lnrp;->s(I)J

    .line 122
    .line 123
    .line 124
    move-result-wide v5

    .line 125
    add-long v9, v5, v15

    .line 126
    .line 127
    cmp-long v0, v9, v3

    .line 128
    .line 129
    if-gtz v0, :cond_5

    .line 130
    .line 131
    long-to-int v0, v5

    .line 132
    invoke-virtual {v2, v0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 133
    .line 134
    .line 135
    move-result v7

    .line 136
    goto :goto_0

    .line 137
    :cond_0
    move-wide v15, v5

    .line 138
    if-nez v0, :cond_5

    .line 139
    .line 140
    const-wide/16 v5, 0x0

    .line 141
    .line 142
    :goto_0
    const/high16 v0, 0x10000

    .line 143
    .line 144
    if-eq v7, v0, :cond_1

    .line 145
    .line 146
    const v9, 0x4f54544f    # 3.562295E9f

    .line 147
    .line 148
    .line 149
    if-eq v7, v9, :cond_1

    .line 150
    .line 151
    const v9, 0x74727565

    .line 152
    .line 153
    .line 154
    if-ne v7, v9, :cond_5

    .line 155
    .line 156
    :cond_1
    long-to-int v7, v5

    .line 157
    const/4 v9, 0x4

    .line 158
    add-int/2addr v7, v9

    .line 159
    invoke-virtual {v2, v7}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 160
    .line 161
    .line 162
    move-result v7

    .line 163
    int-to-char v7, v7

    .line 164
    add-long/2addr v5, v15

    .line 165
    int-to-long v10, v7

    .line 166
    if-lez v7, :cond_5

    .line 167
    .line 168
    const/16 v12, 0x1000

    .line 169
    .line 170
    if-gt v7, v12, :cond_5

    .line 171
    .line 172
    shl-long/2addr v10, v9

    .line 173
    add-long/2addr v10, v5

    .line 174
    cmp-long v12, v10, v3

    .line 175
    .line 176
    if-gtz v12, :cond_5

    .line 177
    .line 178
    const/4 v12, -0x1

    .line 179
    move v13, v1

    .line 180
    move v14, v13

    .line 181
    move v15, v12

    .line 182
    move v12, v14

    .line 183
    :goto_1
    if-ge v1, v7, :cond_4

    .line 184
    .line 185
    move/from16 v17, v9

    .line 186
    .line 187
    int-to-long v8, v1

    .line 188
    shl-long v8, v8, v17

    .line 189
    .line 190
    add-long/2addr v8, v5

    .line 191
    long-to-int v8, v8

    .line 192
    invoke-virtual {v2, v8}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 193
    .line 194
    .line 195
    move-result v9

    .line 196
    add-int/lit8 v0, v8, 0x8

    .line 197
    .line 198
    invoke-virtual {v2, v0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 199
    .line 200
    .line 201
    move-result v0

    .line 202
    move/from16 v18, v1

    .line 203
    .line 204
    invoke-static {v0}, Lnrp;->s(I)J

    .line 205
    .line 206
    .line 207
    move-result-wide v0

    .line 208
    add-int/lit8 v8, v8, 0xc

    .line 209
    .line 210
    invoke-virtual {v2, v8}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 211
    .line 212
    .line 213
    move-result v8

    .line 214
    invoke-static {v8}, Lnrp;->s(I)J

    .line 215
    .line 216
    .line 217
    move-result-wide v19

    .line 218
    cmp-long v8, v0, v10

    .line 219
    .line 220
    if-ltz v8, :cond_3

    .line 221
    .line 222
    add-long v21, v0, v19

    .line 223
    .line 224
    cmp-long v8, v21, v3

    .line 225
    .line 226
    if-gtz v8, :cond_3

    .line 227
    .line 228
    const v8, 0x68656164

    .line 229
    .line 230
    .line 231
    const/16 v21, 0x1

    .line 232
    .line 233
    if-ne v9, v8, :cond_2

    .line 234
    .line 235
    const-wide/16 v8, 0x36

    .line 236
    .line 237
    cmp-long v8, v19, v8

    .line 238
    .line 239
    if-ltz v8, :cond_5

    .line 240
    .line 241
    long-to-int v0, v0

    .line 242
    invoke-virtual {v2, v0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 243
    .line 244
    .line 245
    move-result v1

    .line 246
    const/high16 v8, 0x10000

    .line 247
    .line 248
    if-ne v1, v8, :cond_5

    .line 249
    .line 250
    add-int/lit8 v1, v0, 0xc

    .line 251
    .line 252
    invoke-virtual {v2, v1}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 253
    .line 254
    .line 255
    move-result v1

    .line 256
    const v9, 0x5f0f3cf5

    .line 257
    .line 258
    .line 259
    if-ne v1, v9, :cond_5

    .line 260
    .line 261
    add-int/lit8 v1, v0, 0x4

    .line 262
    .line 263
    invoke-virtual {v2, v1}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 264
    .line 265
    .line 266
    move-result v1

    .line 267
    add-int/lit8 v0, v0, 0x6

    .line 268
    .line 269
    invoke-virtual {v2, v0}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    int-to-char v0, v0

    .line 274
    move v13, v0

    .line 275
    move v15, v1

    .line 276
    move/from16 v12, v21

    .line 277
    .line 278
    goto :goto_2

    .line 279
    :cond_2
    const v0, 0x73626978

    .line 280
    .line 281
    .line 282
    if-ne v9, v0, :cond_3

    .line 283
    .line 284
    const-wide/16 v0, 0x8

    .line 285
    .line 286
    cmp-long v0, v19, v0

    .line 287
    .line 288
    if-ltz v0, :cond_3

    .line 289
    .line 290
    move/from16 v14, v21

    .line 291
    .line 292
    :cond_3
    :goto_2
    add-int/lit8 v1, v18, 0x1

    .line 293
    .line 294
    move/from16 v9, v17

    .line 295
    .line 296
    goto :goto_1

    .line 297
    :cond_4
    if-eqz v12, :cond_5

    .line 298
    .line 299
    new-instance v8, Lofm;

    .line 300
    .line 301
    invoke-direct {v8, v15, v13, v14}, Lofm;-><init>(IIZ)V

    .line 302
    .line 303
    .line 304
    goto :goto_3

    .line 305
    :cond_5
    const/4 v8, 0x0

    .line 306
    :goto_3
    if-eqz v8, :cond_9

    .line 307
    .line 308
    iget-boolean v0, v8, Lofm;->c:Z

    .line 309
    .line 310
    const/16 v1, 0xd50

    .line 311
    .line 312
    const/4 v2, 0x3

    .line 313
    if-eqz v0, :cond_6

    .line 314
    .line 315
    iget v3, v8, Lofm;->a:I

    .line 316
    .line 317
    if-ne v3, v2, :cond_6

    .line 318
    .line 319
    iget v3, v8, Lofm;->b:I

    .line 320
    .line 321
    if-ne v3, v1, :cond_6

    .line 322
    .line 323
    sget-object v0, Lofl;->b:Lofl;

    .line 324
    .line 325
    goto :goto_4

    .line 326
    :cond_6
    if-eqz v0, :cond_8

    .line 327
    .line 328
    iget v0, v8, Lofm;->a:I

    .line 329
    .line 330
    if-gt v0, v2, :cond_7

    .line 331
    .line 332
    if-ne v0, v2, :cond_8

    .line 333
    .line 334
    iget v0, v8, Lofm;->b:I

    .line 335
    .line 336
    if-le v0, v1, :cond_8

    .line 337
    .line 338
    :cond_7
    sget-object v0, Lofl;->c:Lofl;

    .line 339
    .line 340
    goto :goto_4

    .line 341
    :cond_8
    sget-object v0, Lofl;->a:Lofl;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 342
    .line 343
    goto :goto_4

    .line 344
    :catchall_0
    move-exception v0

    .line 345
    move-object v6, v0

    .line 346
    sget-object v0, Lofn;->b:Lxhg;

    .line 347
    .line 348
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    const/16 v4, 0xbb

    .line 353
    .line 354
    const-string v5, "EmojiFontRevisionUtil.java"

    .line 355
    .line 356
    const-string v1, "Failed to inspect active emoji font via TextRunShaper"

    .line 357
    .line 358
    const-string v2, "com/google/android/libraries/inputmethod/emoji/picker/EmojiFontRevisionUtil"

    .line 359
    .line 360
    const-string v3, "checkActiveEmojiFontRevision"

    .line 361
    .line 362
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 363
    .line 364
    .line 365
    :cond_9
    sget-object v0, Lofl;->a:Lofl;

    .line 366
    .line 367
    :goto_4
    move-object v1, v0

    .line 368
    sget-object v0, Lofn;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 369
    .line 370
    invoke-static {v0, v1}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 371
    .line 372
    .line 373
    goto :goto_5

    .line 374
    :cond_a
    sget-object v1, Lofl;->a:Lofl;

    .line 375
    .line 376
    invoke-static {v0, v1}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 377
    .line 378
    .line 379
    :cond_b
    :goto_5
    return-object v1
.end method

.method public static b()Z
    .locals 2

    .line 1
    sget-object v0, Loid;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lofn;->a()Lofl;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    sget-object v1, Lofl;->a:Lofl;

    .line 20
    .line 21
    if-eq v0, v1, :cond_0

    .line 22
    .line 23
    sget-object v0, Lohu;->instance:Lohu;

    .line 24
    .line 25
    iget-object v0, v0, Lohu;->i:Lohs;

    .line 26
    .line 27
    iget-boolean v0, v0, Lohs;->c:Z

    .line 28
    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    const/4 v0, 0x1

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 v0, 0x0

    .line 34
    :goto_0
    return v0
.end method
