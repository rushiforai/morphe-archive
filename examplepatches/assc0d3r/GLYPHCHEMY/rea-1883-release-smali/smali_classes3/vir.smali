.class public final synthetic Lvir;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcom/google/mediapipe/framework/PacketCallback;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lvis;I)V
    .locals 0

    .line 12
    iput p2, p0, Lvir;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvir;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lzwi;I)V
    .locals 0

    .line 1
    iput p2, p0, Lvir;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvir;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final process(Lcom/google/mediapipe/framework/Packet;)V
    .locals 9

    .line 1
    iget v0, p0, Lvir;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_6

    .line 6
    .line 7
    if-eq v0, v2, :cond_3

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_2

    .line 11
    .line 12
    monitor-enter p0

    .line 13
    :try_start_0
    iget-object v0, p0, Lvir;->a:Ljava/lang/Object;

    .line 14
    .line 15
    move-object v4, v0

    .line 16
    check-cast v4, Lzwi;

    .line 17
    .line 18
    iget v4, v4, Lzwi;->i:I

    .line 19
    .line 20
    if-lez v4, :cond_1

    .line 21
    .line 22
    move-object v4, v0

    .line 23
    check-cast v4, Lzwi;

    .line 24
    .line 25
    iget-object v4, v4, Lzwi;->h:Ljava/util/Queue;

    .line 26
    .line 27
    invoke-interface {v4}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    check-cast v4, Ljava/lang/Long;

    .line 32
    .line 33
    if-eqz v4, :cond_0

    .line 34
    .line 35
    invoke-virtual {v4}, Ljava/lang/Long;->longValue()J

    .line 36
    .line 37
    .line 38
    move-result-wide v5

    .line 39
    invoke-virtual {p1}, Lcom/google/mediapipe/framework/Packet;->a()J

    .line 40
    .line 41
    .line 42
    move-result-wide v7

    .line 43
    cmp-long v5, v5, v7

    .line 44
    .line 45
    if-eqz v5, :cond_1

    .line 46
    .line 47
    :cond_0
    const-string v5, "FrameProcessor"

    .line 48
    .line 49
    const-string v6, "WARNING: output timestamp was %d, but expected %d. if output frames are skipped, in-flight accounting will break"

    .line 50
    .line 51
    invoke-virtual {p1}, Lcom/google/mediapipe/framework/Packet;->a()J

    .line 52
    .line 53
    .line 54
    move-result-wide v7

    .line 55
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 56
    .line 57
    .line 58
    move-result-object v7

    .line 59
    new-array v3, v3, [Ljava/lang/Object;

    .line 60
    .line 61
    aput-object v7, v3, v1

    .line 62
    .line 63
    aput-object v4, v3, v2

    .line 64
    .line 65
    invoke-static {v6, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-static {v5, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 70
    .line 71
    .line 72
    :cond_1
    check-cast v0, Lzwi;

    .line 73
    .line 74
    iget-object v0, v0, Lzwi;->a:Ljava/util/List;

    .line 75
    .line 76
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 77
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_8

    .line 86
    .line 87
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    check-cast v0, Lzwi;

    .line 92
    .line 93
    new-instance v1, Lcom/google/mediapipe/framework/GraphTextureFrame;

    .line 94
    .line 95
    invoke-virtual {p1}, Lcom/google/mediapipe/framework/Packet;->getNativeHandle()J

    .line 96
    .line 97
    .line 98
    move-result-wide v3

    .line 99
    invoke-static {v3, v4, v2}, Lcom/google/mediapipe/framework/PacketGetter;->nativeGetGpuBuffer(JZ)J

    .line 100
    .line 101
    .line 102
    move-result-wide v3

    .line 103
    invoke-virtual {p1}, Lcom/google/mediapipe/framework/Packet;->a()J

    .line 104
    .line 105
    .line 106
    move-result-wide v5

    .line 107
    invoke-direct {v1, v3, v4, v5, v6}, Lcom/google/mediapipe/framework/GraphTextureFrame;-><init>(JJ)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v0, v1}, Lzwi;->b(Lcom/google/mediapipe/framework/TextureFrame;)V

    .line 111
    .line 112
    .line 113
    goto :goto_0

    .line 114
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 115
    throw p1

    .line 116
    :catchall_0
    move-exception v0

    .line 117
    move-object p1, v0

    .line 118
    goto :goto_1

    .line 119
    :cond_2
    invoke-virtual {p1}, Lcom/google/mediapipe/framework/Packet;->a()J

    .line 120
    .line 121
    .line 122
    move-result-wide v0

    .line 123
    invoke-static {v0, v1}, Lxzb;->c(J)Lj$/time/Duration;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    iget-object p0, p0, Lvir;->a:Ljava/lang/Object;

    .line 128
    .line 129
    check-cast p0, Lvis;

    .line 130
    .line 131
    iget-object v1, p0, Lvis;->k:Lvio;

    .line 132
    .line 133
    invoke-virtual {v1, v0}, Lvio;->a(Lj$/time/Duration;)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {p1}, Lcom/google/mediapipe/framework/Packet;->a()J

    .line 137
    .line 138
    .line 139
    move-result-wide v0

    .line 140
    invoke-static {v0, v1}, Lxzb;->c(J)Lj$/time/Duration;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    iget-object p0, p0, Lvis;->c:Lviq;

    .line 145
    .line 146
    iput-object p1, p0, Lviq;->a:Lj$/time/Duration;

    .line 147
    .line 148
    return-void

    .line 149
    :cond_3
    iget-object p0, p0, Lvir;->a:Ljava/lang/Object;

    .line 150
    .line 151
    move-object v0, p0

    .line 152
    check-cast v0, Lvis;

    .line 153
    .line 154
    iget-object v3, v0, Lvis;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 155
    .line 156
    invoke-virtual {v3, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-eqz v1, :cond_4

    .line 161
    .line 162
    invoke-virtual {v0}, Lvis;->c()V

    .line 163
    .line 164
    .line 165
    :cond_4
    invoke-virtual {v0, v2}, Lvis;->a(Z)V

    .line 166
    .line 167
    .line 168
    iget-boolean v0, v0, Lvis;->d:Z

    .line 169
    .line 170
    if-eqz v0, :cond_8

    .line 171
    .line 172
    invoke-virtual {p1}, Lcom/google/mediapipe/framework/Packet;->getNativeHandle()J

    .line 173
    .line 174
    .line 175
    move-result-wide v0

    .line 176
    invoke-static {v0, v1}, Lcom/google/mediapipe/framework/PacketGetter;->nativeGetProtoBytes(J)[B

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    :try_start_2
    invoke-static {}, Laawt;->a()Laawt;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    sget-object v1, Labyp;->a:Labyp;

    .line 185
    .line 186
    invoke-static {v1, p1, v0}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    check-cast p1, Labyp;

    .line 191
    .line 192
    iget-boolean v0, p1, Labyp;->e:Z

    .line 193
    .line 194
    const-string v6, "MediapipeRunner.java"

    .line 195
    .line 196
    move-object v1, p0

    .line 197
    check-cast v1, Lvis;

    .line 198
    .line 199
    iget-object v1, v1, Lvis;->l:Ljava/util/function/Consumer;
    :try_end_2
    .catch Laaya; {:try_start_2 .. :try_end_2} :catch_1

    .line 200
    .line 201
    if-eqz v1, :cond_5

    .line 202
    .line 203
    :try_start_3
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    invoke-static {v1, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0
    .catch Laaya; {:try_start_3 .. :try_end_3} :catch_1

    .line 208
    .line 209
    .line 210
    goto :goto_2

    .line 211
    :catch_0
    move-exception v0

    .line 212
    move-object v7, v0

    .line 213
    :try_start_4
    sget-object v0, Lvis;->a:Lxhg;

    .line 214
    .line 215
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    const-string v3, "com/google/android/libraries/signlanguage/MediapipeRunner"

    .line 220
    .line 221
    const-string v4, "safeAcceptHandInSpaceConsumer"

    .line 222
    .line 223
    const-string v2, "Exception in handInSpaceConsumer"

    .line 224
    .line 225
    const/16 v5, 0x138

    .line 226
    .line 227
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 228
    .line 229
    .line 230
    :cond_5
    :goto_2
    check-cast p0, Lvis;

    .line 231
    .line 232
    iget-object p0, p0, Lvis;->c:Lviq;

    .line 233
    .line 234
    invoke-virtual {p0, p1}, Lviq;->c(Labyp;)V
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_1

    .line 235
    .line 236
    .line 237
    goto :goto_3

    .line 238
    :catch_1
    move-exception v0

    .line 239
    move-object p0, v0

    .line 240
    move-object v6, p0

    .line 241
    sget-object p0, Lvis;->a:Lxhg;

    .line 242
    .line 243
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 244
    .line 245
    .line 246
    move-result-object v0

    .line 247
    const-string v1, "Failed to parse LookAndSignOutput proto, exception received"

    .line 248
    .line 249
    const-string v2, "com/google/android/libraries/signlanguage/MediapipeRunner"

    .line 250
    .line 251
    const-string v3, "processAslOutput"

    .line 252
    .line 253
    const/16 v4, 0xcf

    .line 254
    .line 255
    const-string v5, "MediapipeRunner.java"

    .line 256
    .line 257
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 258
    .line 259
    .line 260
    goto :goto_3

    .line 261
    :cond_6
    iget-object p0, p0, Lvir;->a:Ljava/lang/Object;

    .line 262
    .line 263
    check-cast p0, Lvis;

    .line 264
    .line 265
    iget-object p1, p0, Lvis;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 266
    .line 267
    invoke-virtual {p1, v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 268
    .line 269
    .line 270
    move-result p1

    .line 271
    if-eqz p1, :cond_7

    .line 272
    .line 273
    invoke-virtual {p0}, Lvis;->c()V

    .line 274
    .line 275
    .line 276
    :cond_7
    invoke-virtual {p0, v1}, Lvis;->a(Z)V

    .line 277
    .line 278
    .line 279
    :cond_8
    :goto_3
    return-void
.end method
