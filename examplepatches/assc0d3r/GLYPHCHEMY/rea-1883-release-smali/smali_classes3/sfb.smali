.class public final Lsfb;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I


# direct methods
.method public constructor <init>(Lacvx;I)V
    .locals 0

    .line 1
    iput p2, p0, Lsfb;->$cid:I

    .line 2
    .line 3
    const/4 p2, 0x2

    .line 4
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>(Lacvx;I[B)V
    .locals 0

    .line 8
    iput p2, p0, Lsfb;->$cid:I

    const/4 p2, 0x2

    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lacvx;I[C)V
    .locals 0

    .line 9
    iput p2, p0, Lsfb;->$cid:I

    const/4 p2, 0x2

    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lacvx;I[S)V
    .locals 0

    .line 10
    iput p2, p0, Lsfb;->$cid:I

    const/4 p2, 0x2

    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget p0, p0, Lsfb;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    if-eq p0, v0, :cond_1

    .line 8
    .line 9
    const/4 v0, 0x2

    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    check-cast p1, Ladci;

    .line 13
    .line 14
    check-cast p2, Lacvx;

    .line 15
    .line 16
    new-instance p0, Lsfb;

    .line 17
    .line 18
    const/4 p1, 0x3

    .line 19
    invoke-direct {p0, p2, p1, v1}, Lsfb;-><init>(Lacvx;I[S)V

    .line 20
    .line 21
    .line 22
    sget-object p1, Lactx;->a:Lactx;

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Lsfb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    check-cast p1, Ladci;

    .line 30
    .line 31
    check-cast p2, Lacvx;

    .line 32
    .line 33
    new-instance p0, Lsfb;

    .line 34
    .line 35
    invoke-direct {p0, p2, v0, v1}, Lsfb;-><init>(Lacvx;I[C)V

    .line 36
    .line 37
    .line 38
    sget-object p1, Lactx;->a:Lactx;

    .line 39
    .line 40
    invoke-virtual {p0, p1}, Lsfb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    goto :goto_0

    .line 45
    :cond_1
    check-cast p1, Ladci;

    .line 46
    .line 47
    check-cast p2, Lacvx;

    .line 48
    .line 49
    new-instance p0, Lsfb;

    .line 50
    .line 51
    invoke-direct {p0, p2, v0, v1}, Lsfb;-><init>(Lacvx;I[B)V

    .line 52
    .line 53
    .line 54
    sget-object p1, Lactx;->a:Lactx;

    .line 55
    .line 56
    invoke-virtual {p0, p1}, Lsfb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :cond_2
    check-cast p1, Ladci;

    .line 62
    .line 63
    check-cast p2, Lacvx;

    .line 64
    .line 65
    new-instance p0, Lsfb;

    .line 66
    .line 67
    const/4 p1, 0x0

    .line 68
    invoke-direct {p0, p2, p1}, Lsfb;-><init>(Lacvx;I)V

    .line 69
    .line 70
    .line 71
    sget-object p1, Lactx;->a:Lactx;

    .line 72
    .line 73
    invoke-virtual {p0, p1}, Lsfb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    iget v0, p0, Lsfb;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_5

    .line 5
    .line 6
    if-eq v0, v1, :cond_3

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_1

    .line 10
    .line 11
    sget-object v0, Lacwf;->a:Lacwf;

    .line 12
    .line 13
    iget v2, p0, Lsfb;->a:I

    .line 14
    .line 15
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    sget-object p1, Lwjs;->a:[I

    .line 21
    .line 22
    iput v1, p0, Lsfb;->a:I

    .line 23
    .line 24
    new-instance p1, Lfvq;

    .line 25
    .line 26
    const/4 v1, 0x6

    .line 27
    invoke-direct {p1, v1}, Lfvq;-><init>(I)V

    .line 28
    .line 29
    .line 30
    sget-object v1, Lwjr;->a:Lwjr;

    .line 31
    .line 32
    new-instance v2, Landroid/util/SizeF;

    .line 33
    .line 34
    const/high16 v3, 0x447a0000    # 1000.0f

    .line 35
    .line 36
    const/high16 v4, 0x3f800000    # 1.0f

    .line 37
    .line 38
    invoke-direct {v2, v3, v4}, Landroid/util/SizeF;-><init>(FF)V

    .line 39
    .line 40
    .line 41
    new-instance v3, Landroid/graphics/LinearGradient;

    .line 42
    .line 43
    invoke-virtual {v2}, Landroid/util/SizeF;->getWidth()F

    .line 44
    .line 45
    .line 46
    move-result v6

    .line 47
    invoke-virtual {v2}, Landroid/util/SizeF;->getHeight()F

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    sget-object v8, Lwjs;->a:[I

    .line 52
    .line 53
    sget-object v9, Lwjs;->b:[F

    .line 54
    .line 55
    sget-object v10, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 56
    .line 57
    const/4 v4, 0x0

    .line 58
    const/4 v5, 0x0

    .line 59
    invoke-direct/range {v3 .. v10}, Landroid/graphics/LinearGradient;-><init>(FFFF[I[FLandroid/graphics/Shader$TileMode;)V

    .line 60
    .line 61
    .line 62
    new-instance v4, Landroid/util/Size;

    .line 63
    .line 64
    invoke-virtual {v2}, Landroid/util/SizeF;->getWidth()F

    .line 65
    .line 66
    .line 67
    move-result v5

    .line 68
    float-to-int v5, v5

    .line 69
    invoke-virtual {v2}, Landroid/util/SizeF;->getHeight()F

    .line 70
    .line 71
    .line 72
    move-result v6

    .line 73
    float-to-int v6, v6

    .line 74
    invoke-direct {v4, v5, v6}, Landroid/util/Size;-><init>(II)V

    .line 75
    .line 76
    .line 77
    new-instance v5, Ladby;

    .line 78
    .line 79
    invoke-direct {v5}, Ladby;-><init>()V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    new-instance v7, Ljava/lang/Integer;

    .line 87
    .line 88
    invoke-direct {v7, v6}, Ljava/lang/Integer;-><init>(I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {v4}, Landroid/util/Size;->getHeight()I

    .line 92
    .line 93
    .line 94
    move-result v6

    .line 95
    new-instance v8, Ljava/lang/Integer;

    .line 96
    .line 97
    invoke-direct {v8, v6}, Ljava/lang/Integer;-><init>(I)V

    .line 98
    .line 99
    .line 100
    invoke-interface {p1, v7, v8}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    :try_start_0
    invoke-interface {v1, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 108
    :try_start_1
    new-instance v6, Landroid/graphics/RenderNode;

    .line 109
    .line 110
    const-string v7, "GoogleColorsGradient"

    .line 111
    .line 112
    invoke-direct {v6, v7}, Landroid/graphics/RenderNode;-><init>(Ljava/lang/String;)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 116
    .line 117
    .line 118
    move-result v7

    .line 119
    invoke-virtual {v4}, Landroid/util/Size;->getHeight()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    const/4 v8, 0x0

    .line 124
    invoke-static {v6, v8, v8, v7, v4}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RenderNode;IIII)Z

    .line 125
    .line 126
    .line 127
    sget-object v4, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 128
    .line 129
    const/high16 v7, 0x42200000    # 40.0f

    .line 130
    .line 131
    const/4 v8, 0x0

    .line 132
    invoke-static {v7, v8, v4}, Lht$$ExternalSyntheticApiModelOutline0;->m(FFLandroid/graphics/Shader$TileMode;)Landroid/graphics/RenderEffect;

    .line 133
    .line 134
    .line 135
    move-result-object v4

    .line 136
    invoke-static {v6, v4}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/graphics/RenderNode;Landroid/graphics/RenderEffect;)Z

    .line 137
    .line 138
    .line 139
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/graphics/HardwareBufferRenderer;

    .line 140
    .line 141
    .line 142
    move-result-object v4

    .line 143
    invoke-static {v4, v6}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/HardwareBufferRenderer;Landroid/graphics/RenderNode;)V

    .line 144
    .line 145
    .line 146
    invoke-static {v6}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RenderNode;)Landroid/graphics/RecordingCanvas;

    .line 147
    .line 148
    .line 149
    move-result-object v7

    .line 150
    const-string v4, "beginRecording(...)"

    .line 151
    .line 152
    invoke-static {v7, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    new-instance v12, Landroid/graphics/Paint;

    .line 156
    .line 157
    invoke-direct {v12}, Landroid/graphics/Paint;-><init>()V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v12, v3}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 161
    .line 162
    .line 163
    invoke-virtual {v2}, Landroid/util/SizeF;->getWidth()F

    .line 164
    .line 165
    .line 166
    move-result v10

    .line 167
    invoke-virtual {v2}, Landroid/util/SizeF;->getHeight()F

    .line 168
    .line 169
    .line 170
    move-result v11

    .line 171
    const/4 v8, 0x0

    .line 172
    const/4 v9, 0x0

    .line 173
    invoke-static/range {v7 .. v12}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RecordingCanvas;FFFFLandroid/graphics/Paint;)V

    .line 174
    .line 175
    .line 176
    invoke-static {v6}, Ley$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/RenderNode;)V

    .line 177
    .line 178
    .line 179
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/graphics/ColorSpace$Named;

    .line 180
    .line 181
    .line 182
    move-result-object v2

    .line 183
    invoke-static {v2}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/ColorSpace$Named;)Landroid/graphics/ColorSpace;

    .line 184
    .line 185
    .line 186
    move-result-object v2

    .line 187
    const-string v3, "get(...)"

    .line 188
    .line 189
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    invoke-static {v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/graphics/HardwareBufferRenderer;

    .line 193
    .line 194
    .line 195
    move-result-object v3

    .line 196
    invoke-static {v3}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/HardwareBufferRenderer;)Landroid/graphics/HardwareBufferRenderer$RenderRequest;

    .line 197
    .line 198
    .line 199
    move-result-object v3

    .line 200
    invoke-static {v3, v2}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/HardwareBufferRenderer$RenderRequest;Landroid/graphics/ColorSpace;)Landroid/graphics/HardwareBufferRenderer$RenderRequest;

    .line 201
    .line 202
    .line 203
    move-result-object v3

    .line 204
    new-instance v4, Lcss;

    .line 205
    .line 206
    const/16 v6, 0x9

    .line 207
    .line 208
    invoke-direct {v4, v6}, Lcss;-><init>(I)V

    .line 209
    .line 210
    .line 211
    new-instance v6, Lwjq;

    .line 212
    .line 213
    invoke-static {p1}, Lk$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/hardware/HardwareBuffer;

    .line 214
    .line 215
    .line 216
    move-result-object v7

    .line 217
    invoke-direct {v6, v7, v2, v5}, Lwjq;-><init>(Landroid/hardware/HardwareBuffer;Landroid/graphics/ColorSpace;Ladby;)V

    .line 218
    .line 219
    .line 220
    invoke-static {v3, v4, v6}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/HardwareBufferRenderer$RenderRequest;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 221
    .line 222
    .line 223
    const/4 v2, 0x0

    .line 224
    :try_start_2
    invoke-static {v1, v2}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 225
    .line 226
    .line 227
    invoke-static {p1, v2}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 228
    .line 229
    .line 230
    sget p1, Ladba;->b:I

    .line 231
    .line 232
    const/16 p1, 0x7d0

    .line 233
    .line 234
    sget-object v1, Ladbc;->c:Ladbc;

    .line 235
    .line 236
    invoke-static {p1, v1}, Lacyo;->M(ILadbc;)J

    .line 237
    .line 238
    .line 239
    move-result-wide v3

    .line 240
    new-instance p1, Lsfz;

    .line 241
    .line 242
    const/16 v1, 0xd

    .line 243
    .line 244
    invoke-direct {p1, v5, v2, v1}, Lsfz;-><init>(Ladby;Lacvx;I)V

    .line 245
    .line 246
    .line 247
    invoke-static {v3, v4, p1, p0}, Lzyx;->h(JLacxw;Lacvx;)Ljava/lang/Object;

    .line 248
    .line 249
    .line 250
    move-result-object p1

    .line 251
    if-eq p1, v0, :cond_7

    .line 252
    .line 253
    :cond_0
    move-object v0, p1

    .line 254
    check-cast v0, Landroid/graphics/BitmapShader;

    .line 255
    .line 256
    if-nez v0, :cond_7

    .line 257
    .line 258
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 259
    .line 260
    const-string p1, "Failed to create GoogleColorsGradient bitmap shader"

    .line 261
    .line 262
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    throw p0

    .line 266
    :catchall_0
    move-exception v0

    .line 267
    move-object p0, v0

    .line 268
    :try_start_3
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 269
    :catchall_1
    move-exception v0

    .line 270
    :try_start_4
    invoke-static {v1, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 271
    .line 272
    .line 273
    throw v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 274
    :catchall_2
    move-exception v0

    .line 275
    move-object p0, v0

    .line 276
    :try_start_5
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 277
    :catchall_3
    move-exception v0

    .line 278
    invoke-static {p1, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 279
    .line 280
    .line 281
    throw v0

    .line 282
    :cond_1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 283
    .line 284
    iget v2, p0, Lsfb;->a:I

    .line 285
    .line 286
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    if-nez v2, :cond_2

    .line 290
    .line 291
    invoke-static {}, Lpjv;->a()Landroid/content/Context;

    .line 292
    .line 293
    .line 294
    move-result-object p1

    .line 295
    if-eqz p1, :cond_2

    .line 296
    .line 297
    sget-object v2, Lctv;->c:Lctu;

    .line 298
    .line 299
    invoke-virtual {v2, p1}, Lctu;->a(Landroid/content/Context;)Lctv;

    .line 300
    .line 301
    .line 302
    move-result-object v2

    .line 303
    invoke-interface {v2, p1}, Lctv;->a(Landroid/content/Context;)Ladhd;

    .line 304
    .line 305
    .line 306
    move-result-object p1

    .line 307
    sget-object v2, Ltry;->a:Ltry;

    .line 308
    .line 309
    iput v1, p0, Lsfb;->a:I

    .line 310
    .line 311
    invoke-interface {p1, v2, p0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    if-eq p0, v0, :cond_7

    .line 316
    .line 317
    :cond_2
    sget-object v0, Lactx;->a:Lactx;

    .line 318
    .line 319
    goto :goto_0

    .line 320
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 321
    .line 322
    iget v2, p0, Lsfb;->a:I

    .line 323
    .line 324
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 325
    .line 326
    .line 327
    if-nez v2, :cond_4

    .line 328
    .line 329
    sget-wide v2, Laeu;->a:J

    .line 330
    .line 331
    iput v1, p0, Lsfb;->a:I

    .line 332
    .line 333
    invoke-static {v2, v3, p0}, Lacyo;->aU(JLacvx;)Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    if-eq p0, v0, :cond_7

    .line 338
    .line 339
    :cond_4
    sget-object v0, Lactx;->a:Lactx;

    .line 340
    .line 341
    goto :goto_0

    .line 342
    :cond_5
    sget-object v0, Lacwf;->a:Lacwf;

    .line 343
    .line 344
    iget v2, p0, Lsfb;->a:I

    .line 345
    .line 346
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 347
    .line 348
    .line 349
    if-nez v2, :cond_6

    .line 350
    .line 351
    sget-wide v2, Lsfd;->a:J

    .line 352
    .line 353
    iput v1, p0, Lsfb;->a:I

    .line 354
    .line 355
    invoke-static {v2, v3, p0}, Lacyo;->aU(JLacvx;)Ljava/lang/Object;

    .line 356
    .line 357
    .line 358
    move-result-object p0

    .line 359
    if-eq p0, v0, :cond_7

    .line 360
    .line 361
    :cond_6
    sget-wide p0, Lsfd;->a:J

    .line 362
    .line 363
    sget-object p0, Lsex;->a:Ljava/util/EnumSet;

    .line 364
    .line 365
    sget-object p0, Lsew;->c:Lsew;

    .line 366
    .line 367
    invoke-static {p0, v1}, Lqev;->M(Lsew;Z)V

    .line 368
    .line 369
    .line 370
    sget-object v0, Lactx;->a:Lactx;

    .line 371
    .line 372
    :cond_7
    :goto_0
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    iget p0, p0, Lsfb;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    const/4 v0, 0x0

    .line 7
    if-eq p0, p1, :cond_1

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    if-eq p0, p1, :cond_0

    .line 11
    .line 12
    new-instance p0, Lsfb;

    .line 13
    .line 14
    const/4 p1, 0x3

    .line 15
    invoke-direct {p0, p2, p1, v0}, Lsfb;-><init>(Lacvx;I[S)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance p0, Lsfb;

    .line 20
    .line 21
    invoke-direct {p0, p2, p1, v0}, Lsfb;-><init>(Lacvx;I[C)V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    new-instance p0, Lsfb;

    .line 26
    .line 27
    invoke-direct {p0, p2, p1, v0}, Lsfb;-><init>(Lacvx;I[B)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    new-instance p0, Lsfb;

    .line 32
    .line 33
    const/4 p1, 0x0

    .line 34
    invoke-direct {p0, p2, p1}, Lsfb;-><init>(Lacvx;I)V

    .line 35
    .line 36
    .line 37
    :goto_0
    return-object p0
.end method
