.class public final Lado;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladm;


# static fields
.field private static final a:J


# instance fields
.field private final b:Lafu;

.field private final c:Lzpm;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget v0, Ladba;->b:I

    .line 2
    .line 3
    const/4 v0, 0x7

    .line 4
    sget-object v1, Ladbc;->d:Ladbc;

    .line 5
    .line 6
    invoke-static {v0, v1}, Lacyo;->M(ILadbc;)J

    .line 7
    .line 8
    .line 9
    move-result-wide v0

    .line 10
    sput-wide v0, Lado;->a:J

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Lzpm;Lafu;)V
    .locals 1

    .line 1
    const-string v0, "threads"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "retryingCameraStateOpener"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lado;->c:Lzpm;

    .line 15
    .line 16
    iput-object p2, p0, Lado;->b:Lafu;

    .line 17
    .line 18
    return-void
.end method

.method private final b(Landroid/hardware/camera2/CameraDevice;Laby;Z)V
    .locals 8

    .line 1
    invoke-virtual {p1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "getId(...)"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    new-instance v2, Lacyu;

    .line 11
    .line 12
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    sget-wide v3, Lado;->a:J

    .line 16
    .line 17
    new-instance v5, Lafb;

    .line 18
    .line 19
    const/4 v6, 0x0

    .line 20
    const/4 v7, 0x1

    .line 21
    invoke-direct {v5, p1, v2, v6, v7}, Lafb;-><init>(Landroid/hardware/camera2/CameraDevice;Lacyu;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Lado;->c:Lzpm;

    .line 25
    .line 26
    invoke-virtual {p0, v3, v4, v5}, Lzpm;->c(JLacxs;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lactx;

    .line 31
    .line 32
    const-string v5, "CXCP"

    .line 33
    .line 34
    if-nez p0, :cond_0

    .line 35
    .line 36
    invoke-static {v3, v4}, Ladba;->k(J)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    new-instance v3, Ljava/lang/StringBuilder;

    .line 41
    .line 42
    const-string v4, "Failed to close CameraDevice("

    .line 43
    .line 44
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    const-string v0, ") after "

    .line 51
    .line 52
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    const-string p0, ". The camera is likely in a bad state."

    .line 59
    .line 60
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-static {v5, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 68
    .line 69
    .line 70
    :cond_0
    invoke-virtual {p1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-static {p0}, Laki;->k(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    if-eqz p3, :cond_1

    .line 81
    .line 82
    iget-boolean p1, v2, Lacyu;->a:Z

    .line 83
    .line 84
    if-eqz p1, :cond_1

    .line 85
    .line 86
    iget-object p1, p2, Laby;->b:Ljava/util/concurrent/CountDownLatch;

    .line 87
    .line 88
    const-wide/16 p2, 0x7d0

    .line 89
    .line 90
    sget-object v0, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 91
    .line 92
    invoke-virtual {p1, p2, p3, v0}, Ljava/util/concurrent/CountDownLatch;->await(JLjava/util/concurrent/TimeUnit;)Z

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    if-nez p1, :cond_1

    .line 97
    .line 98
    invoke-static {p0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    new-instance p1, Ljava/lang/StringBuilder;

    .line 103
    .line 104
    const-string p2, "Failed to close "

    .line 105
    .line 106
    invoke-direct {p1, p2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 110
    .line 111
    .line 112
    const-string p0, " after 2000ms!"

    .line 113
    .line 114
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    invoke-static {v5, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 122
    .line 123
    .line 124
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(Laek;Landroid/hardware/camera2/CameraDevice;Laby;Lmbk;ZZZ)V
    .locals 15

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    move-object/from16 v3, p4

    .line 8
    .line 9
    move/from16 v4, p7

    .line 10
    .line 11
    const-string v5, "audioRestrictionController"

    .line 12
    .line 13
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-class v5, Landroid/hardware/camera2/CameraDevice;

    .line 17
    .line 18
    const/4 v6, 0x0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-interface {v0, v5}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v7

    .line 25
    check-cast v7, Landroid/hardware/camera2/CameraDevice;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move-object v7, v6

    .line 29
    :goto_0
    if-eqz v7, :cond_a

    .line 30
    .line 31
    invoke-virtual {v7}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v8

    .line 35
    const-string v9, "getId(...)"

    .line 36
    .line 37
    invoke-static {v8, v9}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-static {v8}, Laki;->k(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    if-eqz v1, :cond_1

    .line 44
    .line 45
    invoke-virtual {v1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v9

    .line 49
    invoke-static {v8, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v9

    .line 53
    if-nez v9, :cond_1

    .line 54
    .line 55
    invoke-virtual {v1}, Landroid/hardware/camera2/CameraDevice;->getId()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    new-instance v0, Ljava/lang/StringBuilder;

    .line 60
    .line 61
    const-string v1, "Unwrapped camera device has camera ID "

    .line 62
    .line 63
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v0, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    const-string v1, ", but the wrapped camera device has camera ID "

    .line 70
    .line 71
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 75
    .line 76
    .line 77
    const/16 p0, 0x21

    .line 78
    .line 79
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 87
    .line 88
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw v0

    .line 92
    :cond_1
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 93
    .line 94
    const/16 v8, 0x1e

    .line 95
    .line 96
    if-lt v1, v8, :cond_2

    .line 97
    .line 98
    const-string v1, "listener"

    .line 99
    .line 100
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 104
    .line 105
    if-lt v1, v8, :cond_2

    .line 106
    .line 107
    iget-object v1, v3, Lmbk;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast v1, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 110
    .line 111
    invoke-virtual {v1, v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    :cond_2
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    invoke-interface {v0}, Laek;->c()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v10

    .line 121
    if-eqz p5, :cond_3

    .line 122
    .line 123
    const-string v1, "Camera2DeviceCloserImpl#reopenCameraDevice"

    .line 124
    .line 125
    :try_start_0
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    invoke-direct {p0, v7, v2, v4}, Lado;->b(Landroid/hardware/camera2/CameraDevice;Laby;Z)V

    .line 129
    .line 130
    .line 131
    iget-object v9, p0, Lado;->b:Lafu;

    .line 132
    .line 133
    const-string v1, "cameraId"

    .line 134
    .line 135
    invoke-static {v10, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    invoke-static {v10}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    invoke-static {v9}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    iget-object v1, v9, Lafu;->b:Lzpm;

    .line 145
    .line 146
    iget-object v1, v1, Lzpm;->c:Ljava/lang/Object;

    .line 147
    .line 148
    new-instance v8, Lafs;

    .line 149
    .line 150
    const/4 v12, 0x0

    .line 151
    const/4 v13, 0x0

    .line 152
    move-object v11, p0

    .line 153
    invoke-direct/range {v8 .. v13}, Lafs;-><init>(Lafu;Ljava/lang/String;Ladm;Lacvx;I)V

    .line 154
    .line 155
    .line 156
    invoke-static {v1, v8}, Lacyz;->h(Lacwc;Lacxw;)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    check-cast v1, Lack;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 161
    .line 162
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 163
    .line 164
    .line 165
    goto :goto_1

    .line 166
    :catchall_0
    move-exception v0

    .line 167
    move-object p0, v0

    .line 168
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 169
    .line 170
    .line 171
    throw p0

    .line 172
    :cond_3
    new-instance v1, Lack;

    .line 173
    .line 174
    invoke-direct {v1, v0, v2}, Lack;-><init>(Laek;Laby;)V

    .line 175
    .line 176
    .line 177
    :goto_1
    iget-object v3, v1, Lack;->a:Laek;

    .line 178
    .line 179
    const-string v8, "CXCP"

    .line 180
    .line 181
    if-eqz v3, :cond_7

    .line 182
    .line 183
    iget-object v9, v1, Lack;->b:Laby;

    .line 184
    .line 185
    if-eqz v9, :cond_7

    .line 186
    .line 187
    if-eqz p6, :cond_6

    .line 188
    .line 189
    const-string v6, "Camera2DeviceCloserImpl#createCaptureSession"

    .line 190
    .line 191
    :try_start_1
    invoke-static {v6}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    new-instance v6, Landroid/graphics/SurfaceTexture;

    .line 195
    .line 196
    const/4 v9, 0x0

    .line 197
    invoke-direct {v6, v9}, Landroid/graphics/SurfaceTexture;-><init>(I)V

    .line 198
    .line 199
    .line 200
    const/16 v10, 0x280

    .line 201
    .line 202
    const/16 v12, 0x1e0

    .line 203
    .line 204
    invoke-virtual {v6, v10, v12}, Landroid/graphics/SurfaceTexture;->setDefaultBufferSize(II)V

    .line 205
    .line 206
    .line 207
    new-instance v10, Landroid/view/Surface;

    .line 208
    .line 209
    invoke-direct {v10, v6}, Landroid/view/Surface;-><init>(Landroid/graphics/SurfaceTexture;)V

    .line 210
    .line 211
    .line 212
    sget-object v12, Ladbh;->a:Ladbh;

    .line 213
    .line 214
    new-instance v13, Ladbd;

    .line 215
    .line 216
    invoke-direct {v13, v9, v12}, Ladbd;-><init>(ZLacyz;)V

    .line 217
    .line 218
    .line 219
    new-instance v9, Ljava/util/concurrent/CountDownLatch;

    .line 220
    .line 221
    const/4 v12, 0x1

    .line 222
    invoke-direct {v9, v12}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 223
    .line 224
    .line 225
    new-instance v12, Ladn;

    .line 226
    .line 227
    invoke-direct {v12, v9, v13, v10, v6}, Ladn;-><init>(Ljava/util/concurrent/CountDownLatch;Ladbd;Landroid/view/Surface;Landroid/graphics/SurfaceTexture;)V

    .line 228
    .line 229
    .line 230
    invoke-static {v10}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 231
    .line 232
    .line 233
    move-result-object v14

    .line 234
    invoke-interface {v3, v14, v12}, Laek;->h(Ljava/util/List;Laei;)Z

    .line 235
    .line 236
    .line 237
    move-result v3

    .line 238
    if-eqz v3, :cond_4

    .line 239
    .line 240
    invoke-virtual {v9}, Ljava/util/concurrent/CountDownLatch;->await()V

    .line 241
    .line 242
    .line 243
    goto :goto_2

    .line 244
    :cond_4
    const-string v3, "Failed to create a blank capture session! Surfaces may not be disconnected properly."

    .line 245
    .line 246
    invoke-static {v8, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 247
    .line 248
    .line 249
    invoke-virtual {v13}, Ladbd;->b()Z

    .line 250
    .line 251
    .line 252
    move-result v3

    .line 253
    if-eqz v3, :cond_5

    .line 254
    .line 255
    invoke-virtual {v10}, Landroid/view/Surface;->release()V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v6}, Landroid/graphics/SurfaceTexture;->release()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 259
    .line 260
    .line 261
    :cond_5
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 262
    .line 263
    .line 264
    goto :goto_3

    .line 265
    :catchall_1
    move-exception v0

    .line 266
    move-object p0, v0

    .line 267
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 268
    .line 269
    .line 270
    throw p0

    .line 271
    :cond_6
    :goto_3
    iget-object v3, v1, Lack;->a:Laek;

    .line 272
    .line 273
    iget-object v1, v1, Lack;->b:Laby;

    .line 274
    .line 275
    new-instance v6, Lactk;

    .line 276
    .line 277
    invoke-direct {v6, v3, v1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 278
    .line 279
    .line 280
    goto :goto_4

    .line 281
    :cond_7
    const-string v1, "Failed to retain an opened camera device!"

    .line 282
    .line 283
    invoke-static {v8, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 284
    .line 285
    .line 286
    :goto_4
    if-nez v6, :cond_8

    .line 287
    .line 288
    const-string p0, "Failed to handle quirks before closing the camera device!"

    .line 289
    .line 290
    invoke-static {v8, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 291
    .line 292
    .line 293
    invoke-interface {v0}, Laek;->f()V

    .line 294
    .line 295
    .line 296
    invoke-interface {v0}, Laek;->e()V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v2, v7}, Laby;->d(Landroid/hardware/camera2/CameraDevice;)V

    .line 300
    .line 301
    .line 302
    goto :goto_5

    .line 303
    :cond_8
    iget-object v1, v6, Lactk;->b:Ljava/lang/Object;

    .line 304
    .line 305
    iget-object v3, v6, Lactk;->a:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast v3, Laek;

    .line 308
    .line 309
    check-cast v1, Laby;

    .line 310
    .line 311
    invoke-interface {v3, v5}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object v3

    .line 315
    if-eqz v3, :cond_9

    .line 316
    .line 317
    check-cast v3, Landroid/hardware/camera2/CameraDevice;

    .line 318
    .line 319
    invoke-interface {v0}, Laek;->f()V

    .line 320
    .line 321
    .line 322
    invoke-direct {p0, v3, v1, v4}, Lado;->b(Landroid/hardware/camera2/CameraDevice;Laby;Z)V

    .line 323
    .line 324
    .line 325
    invoke-interface {v0}, Laek;->e()V

    .line 326
    .line 327
    .line 328
    if-eqz p5, :cond_b

    .line 329
    .line 330
    invoke-virtual {v2, v7}, Laby;->d(Landroid/hardware/camera2/CameraDevice;)V

    .line 331
    .line 332
    .line 333
    goto :goto_5

    .line 334
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 335
    .line 336
    const-string v0, "Required value was null."

    .line 337
    .line 338
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 339
    .line 340
    .line 341
    throw p0

    .line 342
    :cond_a
    if-eqz v1, :cond_b

    .line 343
    .line 344
    invoke-direct {p0, v1, v2, v4}, Lado;->b(Landroid/hardware/camera2/CameraDevice;Laby;Z)V

    .line 345
    .line 346
    .line 347
    :cond_b
    :goto_5
    return-void
.end method
