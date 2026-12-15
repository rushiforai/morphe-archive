.class public final Lsmz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:[B


# instance fields
.field private final c:Landroid/content/Context;

.field private final d:Lswa;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsmz;->a:Lxhg;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    new-array v0, v0, [B

    .line 11
    .line 12
    sput-object v0, Lsmz;->b:[B

    .line 13
    .line 14
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    new-instance v0, Lswa;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lsmz;->c:Landroid/content/Context;

    .line 10
    .line 11
    iput-object v0, p0, Lsmz;->d:Lswa;

    .line 12
    .line 13
    return-void
.end method

.method private static d(Ljava/io/Closeable;)V
    .locals 7

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    :try_start_0
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :catch_0
    move-exception v0

    .line 8
    move-object v6, v0

    .line 9
    sget-object p0, Lsmz;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v4, 0x112

    .line 16
    .line 17
    const-string v5, "VoiceSoundManager.java"

    .line 18
    .line 19
    const-string v1, "Failed to close target"

    .line 20
    .line 21
    const-string v2, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 22
    .line 23
    const-string v3, "closeTargetSilently"

    .line 24
    .line 25
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    :goto_0
    return-void
.end method

.method private static e(Landroid/media/AudioTrack;)V
    .locals 5

    .line 1
    const-string v0, "VoiceSoundManager.java"

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    :try_start_0
    invoke-virtual {p0}, Landroid/media/AudioTrack;->getState()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const/4 v2, 0x1

    .line 10
    if-ne v1, v2, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/media/AudioTrack;->stop()V
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :catch_0
    move-exception v1

    .line 17
    :try_start_1
    sget-object v2, Lsmz;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    check-cast v2, Lxhd;

    .line 24
    .line 25
    invoke-interface {v2, v1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Lxhd;

    .line 30
    .line 31
    const-string v2, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 32
    .line 33
    const-string v3, "stopAndReleaseAudioTrack"

    .line 34
    .line 35
    const/16 v4, 0x5c

    .line 36
    .line 37
    invoke-interface {v1, v2, v3, v4, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Lxhd;

    .line 42
    .line 43
    const-string v1, "Failed to stop AudioTrack."

    .line 44
    .line 45
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 46
    .line 47
    .line 48
    :cond_0
    :goto_0
    invoke-virtual {p0}, Landroid/media/AudioTrack;->release()V

    .line 49
    .line 50
    .line 51
    :cond_1
    return-void

    .line 52
    :catchall_0
    move-exception v0

    .line 53
    invoke-virtual {p0}, Landroid/media/AudioTrack;->release()V

    .line 54
    .line 55
    .line 56
    throw v0
.end method


# virtual methods
.method public final declared-synchronized a()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const v0, 0x7f130046

    .line 3
    .line 4
    .line 5
    :try_start_0
    invoke-virtual {p0, v0}, Lsmz;->c(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    .line 7
    .line 8
    monitor-exit p0

    .line 9
    return-void

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method

.method public final declared-synchronized b()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    const v0, 0x7f13006c

    .line 3
    .line 4
    .line 5
    :try_start_0
    invoke-virtual {p0, v0}, Lsmz;->c(I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 6
    .line 7
    .line 8
    monitor-exit p0

    .line 9
    return-void

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method

.method public final declared-synchronized c(I)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    const-string v2, "VoiceSoundManager.java"
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 5
    .line 6
    const/4 v3, 0x0

    .line 7
    :try_start_1
    const-string v4, "VoiceSoundManager.java"

    .line 8
    .line 9
    sget-object v0, Lsms;->C:Lomh;

    .line 10
    .line 11
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v5, 0x1

    .line 22
    const/4 v6, 0x2

    .line 23
    const/high16 v7, 0x3f800000    # 1.0f

    .line 24
    .line 25
    if-eqz v0, :cond_3

    .line 26
    .line 27
    iget-object v0, v1, Lsmz;->c:Landroid/content/Context;

    .line 28
    .line 29
    const-string v8, "audio"

    .line 30
    .line 31
    invoke-virtual {v0, v8}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Landroid/media/AudioManager;

    .line 36
    .line 37
    const/4 v8, 0x0

    .line 38
    if-nez v0, :cond_0

    .line 39
    .line 40
    move v0, v7

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const/4 v9, 0x3

    .line 43
    invoke-virtual {v0, v9}, Landroid/media/AudioManager;->getStreamVolume(I)I

    .line 44
    .line 45
    .line 46
    move-result v10

    .line 47
    if-lez v10, :cond_1

    .line 48
    .line 49
    invoke-virtual {v0, v6}, Landroid/media/AudioManager;->getStreamVolume(I)I

    .line 50
    .line 51
    .line 52
    move-result v11

    .line 53
    if-lez v11, :cond_1

    .line 54
    .line 55
    invoke-virtual {v0, v9}, Landroid/media/AudioManager;->getStreamMaxVolume(I)I

    .line 56
    .line 57
    .line 58
    move-result v9

    .line 59
    invoke-virtual {v0, v6}, Landroid/media/AudioManager;->getStreamMaxVolume(I)I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-lez v9, :cond_1

    .line 64
    .line 65
    if-lez v0, :cond_1

    .line 66
    .line 67
    int-to-float v10, v10

    .line 68
    int-to-float v9, v9

    .line 69
    div-float/2addr v10, v9

    .line 70
    int-to-float v9, v11

    .line 71
    int-to-float v0, v0

    .line 72
    div-float/2addr v9, v0

    .line 73
    div-float/2addr v10, v9

    .line 74
    invoke-static {v7, v10}, Ljava/lang/Math;->min(FF)F

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    goto :goto_0

    .line 79
    :cond_1
    move v0, v8

    .line 80
    :goto_0
    cmpg-float v8, v0, v8

    .line 81
    .line 82
    if-gtz v8, :cond_2

    .line 83
    .line 84
    sget-object v0, Lsmz;->a:Lxhg;

    .line 85
    .line 86
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v0

    .line 90
    check-cast v0, Lxhd;

    .line 91
    .line 92
    const-string v6, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 93
    .line 94
    const-string v7, "createAndWriteAudioTrack"

    .line 95
    .line 96
    const/16 v8, 0x67

    .line 97
    .line 98
    invoke-interface {v0, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    check-cast v0, Lxhd;

    .line 103
    .line 104
    const-string v4, "Media or ring volume is muted; skipping voice sound playback"

    .line 105
    .line 106
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    goto/16 :goto_6

    .line 110
    .line 111
    :cond_2
    move v8, v0

    .line 112
    goto :goto_1

    .line 113
    :cond_3
    move v8, v7

    .line 114
    :goto_1
    const-string v9, "VoiceSoundManager.java"

    .line 115
    .line 116
    iget-object v0, v1, Lsmz;->c:Landroid/content/Context;

    .line 117
    .line 118
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 119
    .line 120
    .line 121
    move-result-object v0

    .line 122
    move/from16 v10, p1

    .line 123
    .line 124
    invoke-virtual {v0, v10}, Landroid/content/res/Resources;->openRawResourceFd(I)Landroid/content/res/AssetFileDescriptor;

    .line 125
    .line 126
    .line 127
    move-result-object v10

    .line 128
    invoke-virtual {v10}, Landroid/content/res/AssetFileDescriptor;->getLength()J

    .line 129
    .line 130
    .line 131
    move-result-wide v11

    .line 132
    const-wide/32 v13, 0x7fffffff

    .line 133
    .line 134
    .line 135
    cmp-long v0, v11, v13

    .line 136
    .line 137
    const/4 v11, 0x0

    .line 138
    if-lez v0, :cond_4

    .line 139
    .line 140
    invoke-static {v10}, Lsmz;->d(Ljava/io/Closeable;)V

    .line 141
    .line 142
    .line 143
    sget-object v0, Lsmz;->b:[B

    .line 144
    .line 145
    goto :goto_4

    .line 146
    :cond_4
    invoke-virtual {v10}, Landroid/content/res/AssetFileDescriptor;->getLength()J

    .line 147
    .line 148
    .line 149
    move-result-wide v12

    .line 150
    long-to-int v0, v12

    .line 151
    new-array v12, v0, [B
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_4
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 152
    .line 153
    :try_start_2
    invoke-virtual {v10}, Landroid/content/res/AssetFileDescriptor;->createInputStream()Ljava/io/FileInputStream;

    .line 154
    .line 155
    .line 156
    move-result-object v13
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 157
    :try_start_3
    invoke-static {v13, v12, v11, v0}, Lxns;->a(Ljava/io/InputStream;[BII)I

    .line 158
    .line 159
    .line 160
    move-result v14

    .line 161
    if-eq v14, v0, :cond_5

    .line 162
    .line 163
    sget-object v0, Lsmz;->b:[B
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 164
    .line 165
    goto :goto_3

    .line 166
    :cond_5
    :try_start_4
    invoke-static {v13}, Lsmz;->d(Ljava/io/Closeable;)V

    .line 167
    .line 168
    .line 169
    invoke-static {v10}, Lsmz;->d(Ljava/io/Closeable;)V
    :try_end_4
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 170
    .line 171
    .line 172
    move-object v0, v12

    .line 173
    goto :goto_4

    .line 174
    :catch_0
    move-exception v0

    .line 175
    goto :goto_2

    .line 176
    :catchall_0
    move-exception v0

    .line 177
    move-object v13, v3

    .line 178
    goto/16 :goto_8

    .line 179
    .line 180
    :catch_1
    move-exception v0

    .line 181
    move-object v13, v3

    .line 182
    :goto_2
    :try_start_5
    sget-object v12, Lsmz;->a:Lxhg;

    .line 183
    .line 184
    invoke-virtual {v12}, Lxgw;->c()Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object v12

    .line 188
    check-cast v12, Lxhd;

    .line 189
    .line 190
    invoke-interface {v12, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 191
    .line 192
    .line 193
    move-result-object v0

    .line 194
    check-cast v0, Lxhd;

    .line 195
    .line 196
    const-string v12, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 197
    .line 198
    const-string v14, "loadSound"

    .line 199
    .line 200
    const/16 v15, 0x102

    .line 201
    .line 202
    invoke-interface {v0, v12, v14, v15, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    check-cast v0, Lxhd;

    .line 207
    .line 208
    const-string v9, "Failed to load sound"

    .line 209
    .line 210
    invoke-interface {v0, v9}, Lxhd;->t(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    sget-object v0, Lsmz;->b:[B
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 214
    .line 215
    :goto_3
    :try_start_6
    invoke-static {v13}, Lsmz;->d(Ljava/io/Closeable;)V

    .line 216
    .line 217
    .line 218
    invoke-static {v10}, Lsmz;->d(Ljava/io/Closeable;)V

    .line 219
    .line 220
    .line 221
    :goto_4
    sget-object v9, Lsmz;->b:[B

    .line 222
    .line 223
    if-ne v0, v9, :cond_6

    .line 224
    .line 225
    sget-object v0, Lsmz;->a:Lxhg;

    .line 226
    .line 227
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    check-cast v0, Lxhd;

    .line 232
    .line 233
    const-string v6, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 234
    .line 235
    const-string v7, "createAndWriteAudioTrack"

    .line 236
    .line 237
    const/16 v8, 0x6d

    .line 238
    .line 239
    invoke-interface {v0, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    check-cast v0, Lxhd;

    .line 244
    .line 245
    const-string v4, "Invalid sound; cannot play"

    .line 246
    .line 247
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    goto/16 :goto_6

    .line 251
    .line 252
    :cond_6
    array-length v15, v0

    .line 253
    new-instance v9, Landroid/media/AudioAttributes$Builder;

    .line 254
    .line 255
    invoke-direct {v9}, Landroid/media/AudioAttributes$Builder;-><init>()V

    .line 256
    .line 257
    .line 258
    const/4 v10, 0x4

    .line 259
    invoke-virtual {v9, v10}, Landroid/media/AudioAttributes$Builder;->setContentType(I)Landroid/media/AudioAttributes$Builder;

    .line 260
    .line 261
    .line 262
    move-result-object v9

    .line 263
    const/16 v12, 0xd

    .line 264
    .line 265
    invoke-virtual {v9, v12}, Landroid/media/AudioAttributes$Builder;->setUsage(I)Landroid/media/AudioAttributes$Builder;

    .line 266
    .line 267
    .line 268
    move-result-object v9

    .line 269
    invoke-virtual {v9}, Landroid/media/AudioAttributes$Builder;->build()Landroid/media/AudioAttributes;

    .line 270
    .line 271
    .line 272
    move-result-object v13

    .line 273
    new-instance v9, Landroid/media/AudioFormat$Builder;

    .line 274
    .line 275
    invoke-direct {v9}, Landroid/media/AudioFormat$Builder;-><init>()V

    .line 276
    .line 277
    .line 278
    const/16 v12, 0x3e80

    .line 279
    .line 280
    invoke-virtual {v9, v12}, Landroid/media/AudioFormat$Builder;->setSampleRate(I)Landroid/media/AudioFormat$Builder;

    .line 281
    .line 282
    .line 283
    move-result-object v9

    .line 284
    invoke-virtual {v9, v10}, Landroid/media/AudioFormat$Builder;->setChannelMask(I)Landroid/media/AudioFormat$Builder;

    .line 285
    .line 286
    .line 287
    move-result-object v9

    .line 288
    invoke-virtual {v9, v6}, Landroid/media/AudioFormat$Builder;->setEncoding(I)Landroid/media/AudioFormat$Builder;

    .line 289
    .line 290
    .line 291
    move-result-object v6

    .line 292
    invoke-virtual {v6}, Landroid/media/AudioFormat$Builder;->build()Landroid/media/AudioFormat;

    .line 293
    .line 294
    .line 295
    move-result-object v14

    .line 296
    new-instance v12, Landroid/media/AudioTrack;

    .line 297
    .line 298
    const/16 v16, 0x0

    .line 299
    .line 300
    const/16 v17, 0x0

    .line 301
    .line 302
    invoke-direct/range {v12 .. v17}, Landroid/media/AudioTrack;-><init>(Landroid/media/AudioAttributes;Landroid/media/AudioFormat;III)V
    :try_end_6
    .catch Ljava/lang/InterruptedException; {:try_start_6 .. :try_end_6} :catch_4
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 303
    .line 304
    .line 305
    :try_start_7
    invoke-virtual {v12}, Landroid/media/AudioTrack;->getState()I

    .line 306
    .line 307
    .line 308
    move-result v6

    .line 309
    if-nez v6, :cond_7

    .line 310
    .line 311
    sget-object v0, Lsmz;->a:Lxhg;

    .line 312
    .line 313
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 314
    .line 315
    .line 316
    move-result-object v0

    .line 317
    check-cast v0, Lxhd;

    .line 318
    .line 319
    const-string v6, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 320
    .line 321
    const-string v7, "createAndWriteAudioTrack"

    .line 322
    .line 323
    const/16 v8, 0x77

    .line 324
    .line 325
    invoke-interface {v0, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 326
    .line 327
    .line 328
    move-result-object v0

    .line 329
    check-cast v0, Lxhd;

    .line 330
    .line 331
    const-string v6, "AudioTrack raw initialization failed (State 0)."

    .line 332
    .line 333
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    goto :goto_5

    .line 337
    :cond_7
    cmpg-float v6, v8, v7

    .line 338
    .line 339
    if-gez v6, :cond_8

    .line 340
    .line 341
    invoke-virtual {v12, v8}, Landroid/media/AudioTrack;->setVolume(F)I

    .line 342
    .line 343
    .line 344
    move-result v6

    .line 345
    if-eqz v6, :cond_8

    .line 346
    .line 347
    sget-object v7, Lsmz;->a:Lxhg;

    .line 348
    .line 349
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 350
    .line 351
    .line 352
    move-result-object v7

    .line 353
    check-cast v7, Lxhd;

    .line 354
    .line 355
    const-string v9, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 356
    .line 357
    const-string v10, "createAndWriteAudioTrack"

    .line 358
    .line 359
    const/16 v13, 0x7e

    .line 360
    .line 361
    invoke-interface {v7, v9, v10, v13, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 362
    .line 363
    .line 364
    move-result-object v7

    .line 365
    check-cast v7, Lxhd;

    .line 366
    .line 367
    const-string v9, "Failed to set AudioTrack volume to %f (result: %d)"

    .line 368
    .line 369
    invoke-interface {v7, v9, v8, v6}, Lxhd;->y(Ljava/lang/String;FI)V

    .line 370
    .line 371
    .line 372
    :cond_8
    invoke-virtual {v12, v0, v11, v15}, Landroid/media/AudioTrack;->write([BII)I

    .line 373
    .line 374
    .line 375
    invoke-virtual {v12}, Landroid/media/AudioTrack;->getState()I

    .line 376
    .line 377
    .line 378
    move-result v0

    .line 379
    if-eq v0, v5, :cond_9

    .line 380
    .line 381
    sget-object v0, Lsmz;->a:Lxhg;

    .line 382
    .line 383
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 384
    .line 385
    .line 386
    move-result-object v0

    .line 387
    check-cast v0, Lxhd;

    .line 388
    .line 389
    const-string v6, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 390
    .line 391
    const-string v7, "createAndWriteAudioTrack"

    .line 392
    .line 393
    const/16 v8, 0x88

    .line 394
    .line 395
    invoke-interface {v0, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 396
    .line 397
    .line 398
    move-result-object v0

    .line 399
    check-cast v0, Lxhd;

    .line 400
    .line 401
    const-string v6, "AudioTrack initialization failed after write()."

    .line 402
    .line 403
    invoke-interface {v0, v6}, Lxhd;->t(Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    goto :goto_5

    .line 407
    :cond_9
    shr-int/2addr v15, v5

    .line 408
    invoke-virtual {v12, v15}, Landroid/media/AudioTrack;->setNotificationMarkerPosition(I)I
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_2
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 409
    .line 410
    .line 411
    goto :goto_7

    .line 412
    :catch_2
    move-exception v0

    .line 413
    :try_start_8
    sget-object v6, Lsmz;->a:Lxhg;

    .line 414
    .line 415
    invoke-virtual {v6}, Lxgw;->c()Lxhu;

    .line 416
    .line 417
    .line 418
    move-result-object v6

    .line 419
    check-cast v6, Lxhd;

    .line 420
    .line 421
    invoke-interface {v6, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 422
    .line 423
    .line 424
    move-result-object v0

    .line 425
    check-cast v0, Lxhd;

    .line 426
    .line 427
    const-string v6, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 428
    .line 429
    const-string v7, "createAndWriteAudioTrack"

    .line 430
    .line 431
    const/16 v8, 0x93

    .line 432
    .line 433
    invoke-interface {v0, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 434
    .line 435
    .line 436
    move-result-object v0

    .line 437
    check-cast v0, Lxhd;

    .line 438
    .line 439
    const-string v4, "AudioTrack initialization or write failed."

    .line 440
    .line 441
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 442
    .line 443
    .line 444
    :goto_5
    :try_start_9
    invoke-virtual {v12}, Landroid/media/AudioTrack;->release()V
    :try_end_9
    .catch Ljava/lang/InterruptedException; {:try_start_9 .. :try_end_9} :catch_4
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 445
    .line 446
    .line 447
    :goto_6
    move-object v12, v3

    .line 448
    :goto_7
    if-eqz v12, :cond_b

    .line 449
    .line 450
    :try_start_a
    const-string v0, "VoiceSoundManager.java"

    .line 451
    .line 452
    const-string v3, "original"

    .line 453
    .line 454
    new-instance v4, Ljava/util/concurrent/CountDownLatch;

    .line 455
    .line 456
    invoke-direct {v4, v5}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 457
    .line 458
    .line 459
    invoke-virtual {v12}, Landroid/media/AudioTrack;->getNotificationMarkerPosition()I

    .line 460
    .line 461
    .line 462
    move-result v5

    .line 463
    new-instance v6, Lsmy;

    .line 464
    .line 465
    invoke-direct {v6, v4}, Lsmy;-><init>(Ljava/util/concurrent/CountDownLatch;)V

    .line 466
    .line 467
    .line 468
    new-instance v7, Landroid/os/Handler;

    .line 469
    .line 470
    invoke-static {}, Landroid/os/Looper;->getMainLooper()Landroid/os/Looper;

    .line 471
    .line 472
    .line 473
    move-result-object v8

    .line 474
    invoke-direct {v7, v8}, Landroid/os/Handler;-><init>(Landroid/os/Looper;)V

    .line 475
    .line 476
    .line 477
    invoke-virtual {v12, v6, v7}, Landroid/media/AudioTrack;->setPlaybackPositionUpdateListener(Landroid/media/AudioTrack$OnPlaybackPositionUpdateListener;Landroid/os/Handler;)V

    .line 478
    .line 479
    .line 480
    invoke-virtual {v12}, Landroid/media/AudioTrack;->play()V

    .line 481
    .line 482
    .line 483
    int-to-long v5, v5

    .line 484
    const-wide/16 v7, 0x3e8

    .line 485
    .line 486
    mul-long/2addr v5, v7

    .line 487
    const-wide/16 v7, 0x3e80

    .line 488
    .line 489
    div-long/2addr v5, v7

    .line 490
    const-wide/16 v7, 0x1f4

    .line 491
    .line 492
    add-long/2addr v5, v7

    .line 493
    sget-object v7, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 494
    .line 495
    invoke-virtual {v4, v5, v6, v7}, Ljava/util/concurrent/CountDownLatch;->await(JLjava/util/concurrent/TimeUnit;)Z

    .line 496
    .line 497
    .line 498
    move-result v4

    .line 499
    if-nez v4, :cond_a

    .line 500
    .line 501
    sget-object v4, Lsmz;->a:Lxhg;

    .line 502
    .line 503
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 504
    .line 505
    .line 506
    move-result-object v4

    .line 507
    check-cast v4, Lxhd;

    .line 508
    .line 509
    const-string v5, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 510
    .line 511
    const-string v6, "playAndWait"

    .line 512
    .line 513
    const/16 v7, 0xec

    .line 514
    .line 515
    invoke-interface {v4, v5, v6, v7, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 516
    .line 517
    .line 518
    move-result-object v0

    .line 519
    check-cast v0, Lxhd;

    .line 520
    .line 521
    const-string v4, "Audio playback timed out before marker was reached (%s)"

    .line 522
    .line 523
    invoke-interface {v0, v4, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_a
    .catch Ljava/lang/InterruptedException; {:try_start_a .. :try_end_a} :catch_3
    .catchall {:try_start_a .. :try_end_a} :catchall_1

    .line 524
    .line 525
    .line 526
    :cond_a
    move-object v3, v12

    .line 527
    goto :goto_a

    .line 528
    :catchall_1
    move-exception v0

    .line 529
    move-object v3, v12

    .line 530
    goto :goto_b

    .line 531
    :catch_3
    move-exception v0

    .line 532
    move-object v3, v12

    .line 533
    goto :goto_9

    .line 534
    :catchall_2
    move-exception v0

    .line 535
    :try_start_b
    invoke-virtual {v12}, Landroid/media/AudioTrack;->release()V

    .line 536
    .line 537
    .line 538
    throw v0

    .line 539
    :catchall_3
    move-exception v0

    .line 540
    :goto_8
    invoke-static {v13}, Lsmz;->d(Ljava/io/Closeable;)V

    .line 541
    .line 542
    .line 543
    invoke-static {v10}, Lsmz;->d(Ljava/io/Closeable;)V

    .line 544
    .line 545
    .line 546
    throw v0
    :try_end_b
    .catch Ljava/lang/InterruptedException; {:try_start_b .. :try_end_b} :catch_4
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 547
    :catch_4
    move-exception v0

    .line 548
    :goto_9
    :try_start_c
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 549
    .line 550
    .line 551
    move-result-object v4

    .line 552
    invoke-virtual {v4}, Ljava/lang/Thread;->interrupt()V

    .line 553
    .line 554
    .line 555
    sget-object v4, Lsmz;->a:Lxhg;

    .line 556
    .line 557
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 558
    .line 559
    .line 560
    move-result-object v4

    .line 561
    check-cast v4, Lxhd;

    .line 562
    .line 563
    invoke-interface {v4, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    check-cast v0, Lxhd;

    .line 568
    .line 569
    const-string v4, "com/google/android/libraries/inputmethod/voice/VoiceSoundManager"

    .line 570
    .line 571
    const-string v5, "playSound"

    .line 572
    .line 573
    const/16 v6, 0x4c

    .line 574
    .line 575
    invoke-interface {v0, v4, v5, v6, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 576
    .line 577
    .line 578
    move-result-object v0

    .line 579
    check-cast v0, Lxhd;

    .line 580
    .line 581
    const-string v2, "Sound playback interrupted."

    .line 582
    .line 583
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 584
    .line 585
    .line 586
    :cond_b
    :goto_a
    :try_start_d
    invoke-static {v3}, Lsmz;->e(Landroid/media/AudioTrack;)V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 587
    .line 588
    .line 589
    monitor-exit p0

    .line 590
    return-void

    .line 591
    :catchall_4
    move-exception v0

    .line 592
    :goto_b
    :try_start_e
    invoke-static {v3}, Lsmz;->e(Landroid/media/AudioTrack;)V

    .line 593
    .line 594
    .line 595
    throw v0

    .line 596
    :goto_c
    monitor-exit p0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_5

    .line 597
    throw v0

    .line 598
    :catchall_5
    move-exception v0

    .line 599
    goto :goto_c
.end method
