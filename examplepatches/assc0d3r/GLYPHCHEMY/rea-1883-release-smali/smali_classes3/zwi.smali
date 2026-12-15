.class public final Lzwi;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Lcom/google/mediapipe/framework/Graph;

.field public final c:Lcom/google/mediapipe/framework/AndroidPacketCreator;

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public f:Lcom/google/mediapipe/framework/SurfaceOutput;

.field public final g:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final h:Ljava/util/Queue;

.field public i:I


# direct methods
.method public constructor <init>([BLyqa;)V
    .locals 4

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lzwi;->a:Ljava/util/List;

    .line 10
    .line 11
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lzwi;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    new-instance v0, Ljava/util/ArrayDeque;

    .line 20
    .line 21
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lzwi;->h:Ljava/util/Queue;

    .line 25
    .line 26
    const/4 v0, 0x2

    .line 27
    iput v0, p0, Lzwi;->i:I

    .line 28
    .line 29
    new-instance v0, Lcom/google/mediapipe/framework/Graph;

    .line 30
    .line 31
    invoke-direct {v0}, Lcom/google/mediapipe/framework/Graph;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    .line 35
    .line 36
    invoke-virtual {v0, p1}, Lcom/google/mediapipe/framework/Graph;->g([B)V

    .line 37
    .line 38
    .line 39
    new-instance p1, Lcom/google/mediapipe/framework/AndroidPacketCreator;

    .line 40
    .line 41
    invoke-direct {p1, v0}, Lcom/google/mediapipe/framework/PacketCreator;-><init>(Lcom/google/mediapipe/framework/Graph;)V

    .line 42
    .line 43
    .line 44
    iput-object p1, p0, Lzwi;->c:Lcom/google/mediapipe/framework/AndroidPacketCreator;

    .line 45
    .line 46
    sget-object p0, Lypx;->a:Lypx;

    .line 47
    .line 48
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    sget-object p1, Lypw;->a:Lypw;

    .line 53
    .line 54
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Laaxb;

    .line 59
    .line 60
    sget-object v1, Lyqb;->d:Laegx;

    .line 61
    .line 62
    sget-object v2, Lyqb;->a:Lyqb;

    .line 63
    .line 64
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    invoke-virtual {v2}, Laawz;->O()V

    .line 69
    .line 70
    .line 71
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 72
    .line 73
    check-cast v3, Lyqb;

    .line 74
    .line 75
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    iput-object p2, v3, Lyqb;->c:Lyqa;

    .line 79
    .line 80
    iget p2, v3, Lyqb;->b:I

    .line 81
    .line 82
    or-int/lit8 p2, p2, 0x1

    .line 83
    .line 84
    iput p2, v3, Lyqb;->b:I

    .line 85
    .line 86
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    check-cast p2, Lyqb;

    .line 91
    .line 92
    invoke-virtual {p1, v1, p2}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {p0}, Laawz;->O()V

    .line 96
    .line 97
    .line 98
    iget-object p2, p0, Laawz;->b:Laaxe;

    .line 99
    .line 100
    check-cast p2, Lypx;

    .line 101
    .line 102
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    check-cast p1, Lypw;

    .line 107
    .line 108
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    iput-object p1, p2, Lypx;->c:Lypw;

    .line 112
    .line 113
    iget p1, p2, Lypx;->b:I

    .line 114
    .line 115
    or-int/lit8 p1, p1, 0x1

    .line 116
    .line 117
    iput p1, p2, Lypx;->b:I

    .line 118
    .line 119
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    check-cast p0, Lypx;

    .line 124
    .line 125
    invoke-virtual {v0, p0}, Lcom/google/mediapipe/framework/Graph;->h(Lypx;)V

    .line 126
    .line 127
    .line 128
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lcom/google/mediapipe/framework/Graph;->d(Ljava/lang/String;Lcom/google/mediapipe/framework/PacketCallback;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final b(Lcom/google/mediapipe/framework/TextureFrame;)V
    .locals 13

    .line 1
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->getTimestamp()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const/4 v2, 0x0

    .line 6
    :try_start_0
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->getTimestamp()J

    .line 7
    .line 8
    .line 9
    move-result-wide v3

    .line 10
    iget-object v5, p0, Lzwi;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    const/4 v6, 0x1

    .line 13
    invoke-virtual {v5, v6}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 14
    .line 15
    .line 16
    move-result v5
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_4
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 17
    if-nez v5, :cond_0

    .line 18
    .line 19
    :try_start_1
    invoke-virtual {p0}, Lzwi;->c()V
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :catchall_0
    move-exception v0

    .line 24
    move-object p0, v0

    .line 25
    move-object v10, p1

    .line 26
    goto/16 :goto_5

    .line 27
    .line 28
    :catch_0
    move-exception v0

    .line 29
    move-object p0, v0

    .line 30
    move-object v10, p1

    .line 31
    goto/16 :goto_7

    .line 32
    .line 33
    :cond_0
    :goto_0
    :try_start_2
    monitor-enter p0
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_4
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 34
    :try_start_3
    iget v5, p0, Lzwi;->i:I

    .line 35
    .line 36
    if-lez v5, :cond_2

    .line 37
    .line 38
    iget-object v5, p0, Lzwi;->h:Ljava/util/Queue;

    .line 39
    .line 40
    invoke-interface {v5}, Ljava/util/Queue;->size()I

    .line 41
    .line 42
    .line 43
    move-result v7

    .line 44
    iget v8, p0, Lzwi;->i:I

    .line 45
    .line 46
    if-lt v7, v8, :cond_1

    .line 47
    .line 48
    const-string v0, "%d frames already in flight and max is %d; dropping new frame ts %d"

    .line 49
    .line 50
    invoke-interface {v5}, Ljava/util/Queue;->size()I

    .line 51
    .line 52
    .line 53
    move-result v1

    .line 54
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    iget v5, p0, Lzwi;->i:I

    .line 59
    .line 60
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 61
    .line 62
    .line 63
    move-result-object v5

    .line 64
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    const/4 v4, 0x3

    .line 69
    new-array v4, v4, [Ljava/lang/Object;

    .line 70
    .line 71
    const/4 v7, 0x0

    .line 72
    aput-object v1, v4, v7

    .line 73
    .line 74
    aput-object v5, v4, v6

    .line 75
    .line 76
    const/4 v1, 0x2

    .line 77
    aput-object v3, v4, v1

    .line 78
    .line 79
    invoke-static {v0, v4}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 83
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->release()V

    .line 84
    .line 85
    .line 86
    goto :goto_2

    .line 87
    :cond_1
    :try_start_4
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    invoke-interface {v5, v3}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 92
    .line 93
    .line 94
    :cond_2
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 95
    :try_start_5
    iget-object v3, p0, Lzwi;->c:Lcom/google/mediapipe/framework/AndroidPacketCreator;

    .line 96
    .line 97
    iget-object v4, v3, Lcom/google/mediapipe/framework/PacketCreator;->a:Lcom/google/mediapipe/framework/Graph;

    .line 98
    .line 99
    invoke-virtual {v4}, Lcom/google/mediapipe/framework/Graph;->a()J

    .line 100
    .line 101
    .line 102
    move-result-wide v4

    .line 103
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->getTextureName()I

    .line 104
    .line 105
    .line 106
    move-result v6

    .line 107
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->getWidth()I

    .line 108
    .line 109
    .line 110
    move-result v7

    .line 111
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->getHeight()I

    .line 112
    .line 113
    .line 114
    move-result v8

    .line 115
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->getFormat()I

    .line 116
    .line 117
    .line 118
    move-result v9
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_4
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 119
    const/4 v11, 0x0

    .line 120
    move-object v10, p1

    .line 121
    :try_start_6
    invoke-virtual/range {v3 .. v11}, Lcom/google/mediapipe/framework/PacketCreator;->nativeCreateGpuBuffer(JIIIILcom/google/mediapipe/framework/TextureReleaseCallback;I)J

    .line 122
    .line 123
    .line 124
    move-result-wide v3

    .line 125
    invoke-static {v3, v4}, Lcom/google/mediapipe/framework/Packet;->create(J)Lcom/google/mediapipe/framework/Packet;

    .line 126
    .line 127
    .line 128
    move-result-object p1
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_3
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 129
    :try_start_7
    iget-object v3, p0, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    .line 130
    .line 131
    iget-object p0, p0, Lzwi;->d:Ljava/lang/String;

    .line 132
    .line 133
    invoke-virtual {v3, p0, p1, v0, v1}, Lcom/google/mediapipe/framework/Graph;->c(Ljava/lang/String;Lcom/google/mediapipe/framework/Packet;J)V
    :try_end_7
    .catch Lcom/google/mediapipe/framework/MediaPipeException; {:try_start_7 .. :try_end_7} :catch_1
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_2
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 134
    .line 135
    .line 136
    goto :goto_1

    .line 137
    :catch_1
    move-exception v0

    .line 138
    move-object p0, v0

    .line 139
    :try_start_8
    const-string v0, "FrameProcessor"

    .line 140
    .line 141
    const-string v1, "Mediapipe error: "

    .line 142
    .line 143
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_8
    .catch Ljava/lang/RuntimeException; {:try_start_8 .. :try_end_8} :catch_2
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 144
    .line 145
    .line 146
    move-object v2, p1

    .line 147
    :goto_1
    if-eqz v2, :cond_3

    .line 148
    .line 149
    invoke-virtual {v2}, Lcom/google/mediapipe/framework/Packet;->release()V

    .line 150
    .line 151
    .line 152
    :cond_3
    :goto_2
    return-void

    .line 153
    :catchall_1
    move-exception v0

    .line 154
    move-object p0, v0

    .line 155
    move-object v12, v2

    .line 156
    move-object v2, p1

    .line 157
    move-object p1, v12

    .line 158
    goto :goto_9

    .line 159
    :catch_2
    move-exception v0

    .line 160
    move-object p0, v0

    .line 161
    move-object v12, v2

    .line 162
    move-object v2, p1

    .line 163
    move-object p1, v12

    .line 164
    goto :goto_8

    .line 165
    :catchall_2
    move-exception v0

    .line 166
    move-object v10, p1

    .line 167
    :goto_3
    :try_start_9
    monitor-exit p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_4

    .line 168
    :try_start_a
    throw v0
    :try_end_a
    .catch Ljava/lang/RuntimeException; {:try_start_a .. :try_end_a} :catch_3
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 169
    :catchall_3
    move-exception v0

    .line 170
    goto :goto_4

    .line 171
    :catch_3
    move-exception v0

    .line 172
    goto :goto_6

    .line 173
    :catchall_4
    move-exception v0

    .line 174
    goto :goto_3

    .line 175
    :catchall_5
    move-exception v0

    .line 176
    move-object v10, p1

    .line 177
    :goto_4
    move-object p0, v0

    .line 178
    :goto_5
    move-object p1, v10

    .line 179
    goto :goto_9

    .line 180
    :catch_4
    move-exception v0

    .line 181
    move-object v10, p1

    .line 182
    :goto_6
    move-object p0, v0

    .line 183
    :goto_7
    move-object p1, v10

    .line 184
    :goto_8
    :try_start_b
    throw p0
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_6

    .line 185
    :catchall_6
    move-exception v0

    .line 186
    move-object p0, v0

    .line 187
    :goto_9
    if-eqz v2, :cond_4

    .line 188
    .line 189
    invoke-virtual {v2}, Lcom/google/mediapipe/framework/Packet;->release()V

    .line 190
    .line 191
    .line 192
    :cond_4
    if-eqz p1, :cond_5

    .line 193
    .line 194
    invoke-interface {p1}, Lcom/google/mediapipe/framework/TextureFrame;->release()V

    .line 195
    .line 196
    .line 197
    :cond_5
    throw p0
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lzwi;->b:Lcom/google/mediapipe/framework/Graph;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/mediapipe/framework/Graph;->j()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
