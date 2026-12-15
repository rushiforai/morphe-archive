.class public abstract Llcr;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method private final f(JI[B)[B
    .locals 7

    .line 1
    const-string v0, "BundleCallSender"

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    :goto_0
    :try_start_0
    invoke-virtual {p0, p1, p2, p3, p4}, Llcr;->b(JI[B)[B

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    if-eqz v2, :cond_0

    .line 10
    .line 11
    array-length v3, v2

    .line 12
    if-nez v3, :cond_1

    .line 13
    .line 14
    :cond_0
    const-string v3, "Call returned null or empty bytes from %s"

    .line 15
    .line 16
    invoke-super {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    invoke-virtual {v4}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    const/4 v5, 0x1

    .line 25
    new-array v5, v5, [Ljava/lang/Object;

    .line 26
    .line 27
    const/4 v6, 0x0

    .line 28
    aput-object v4, v5, v6

    .line 29
    .line 30
    invoke-static {v3, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    invoke-static {v0, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catch Landroid/os/TransactionTooLargeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 35
    .line 36
    .line 37
    :cond_1
    return-object v2

    .line 38
    :catch_0
    move-exception v2

    .line 39
    add-int/lit8 v3, v1, -0x1

    .line 40
    .line 41
    if-lez v1, :cond_2

    .line 42
    .line 43
    const-wide/16 v1, 0xa

    .line 44
    .line 45
    :try_start_1
    invoke-static {v1, v2}, Ljava/lang/Thread;->sleep(J)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :catch_1
    move-exception v1

    .line 50
    const-string v2, "Interrupted on prepare retry"

    .line 51
    .line 52
    invoke-static {v0, v2, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 53
    .line 54
    .line 55
    :goto_1
    move v1, v3

    .line 56
    goto :goto_0

    .line 57
    :cond_2
    throw v2
.end method

.method private final g(JI)[B
    .locals 4

    .line 1
    const/16 v0, 0xa

    .line 2
    .line 3
    :goto_0
    :try_start_0
    invoke-virtual {p0, p1, p2, p3}, Llcr;->c(JI)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0
    :try_end_0
    .catch Landroid/os/TransactionTooLargeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 7
    return-object p0

    .line 8
    :catch_0
    move-exception v1

    .line 9
    add-int/lit8 v2, v0, -0x1

    .line 10
    .line 11
    if-lez v0, :cond_0

    .line 12
    .line 13
    const-wide/16 v0, 0xa

    .line 14
    .line 15
    :try_start_1
    invoke-static {v0, v1}, Ljava/lang/Thread;->sleep(J)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :catch_1
    move-exception v0

    .line 20
    const-string v1, "BundleCallSender"

    .line 21
    .line 22
    const-string v3, "Interrupted on prepare retry"

    .line 23
    .line 24
    invoke-static {v1, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 25
    .line 26
    .line 27
    :goto_1
    move v0, v2

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    throw v1
.end method

.method private final h(J)Landroid/os/Bundle;
    .locals 4

    .line 1
    const/16 v0, 0xa

    .line 2
    .line 3
    :goto_0
    :try_start_0
    invoke-virtual {p0, p1, p2}, Llcr;->d(J)Landroid/os/Bundle;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const-class v2, Llcs;

    .line 8
    .line 9
    invoke-virtual {v2}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V
    :try_end_0
    .catch Landroid/os/TransactionTooLargeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 14
    .line 15
    .line 16
    return-object v1

    .line 17
    :catch_0
    move-exception v1

    .line 18
    add-int/lit8 v2, v0, -0x1

    .line 19
    .line 20
    if-lez v0, :cond_0

    .line 21
    .line 22
    const-wide/16 v0, 0xa

    .line 23
    .line 24
    :try_start_1
    invoke-static {v0, v1}, Ljava/lang/Thread;->sleep(J)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1

    .line 25
    .line 26
    .line 27
    goto :goto_1

    .line 28
    :catch_1
    move-exception v0

    .line 29
    const-string v1, "BundleCallSender"

    .line 30
    .line 31
    const-string v3, "Interrupted on prepare retry"

    .line 32
    .line 33
    invoke-static {v1, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 34
    .line 35
    .line 36
    :goto_1
    move v0, v2

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    throw v1
.end method

.method private final i(JLandroid/os/Bundle;)V
    .locals 4

    .line 1
    const/16 v0, 0xa

    .line 2
    .line 3
    :goto_0
    :try_start_0
    invoke-virtual {p0, p1, p2, p3}, Llcr;->e(JLandroid/os/Bundle;)V
    :try_end_0
    .catch Landroid/os/TransactionTooLargeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    return-void

    .line 7
    :catch_0
    move-exception v1

    .line 8
    add-int/lit8 v2, v0, -0x1

    .line 9
    .line 10
    if-lez v0, :cond_0

    .line 11
    .line 12
    const-wide/16 v0, 0xa

    .line 13
    .line 14
    :try_start_1
    invoke-static {v0, v1}, Ljava/lang/Thread;->sleep(J)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1

    .line 15
    .line 16
    .line 17
    goto :goto_1

    .line 18
    :catch_1
    move-exception v0

    .line 19
    const-string v1, "BundleCallSender"

    .line 20
    .line 21
    const-string v3, "Interrupted on prepare retry"

    .line 22
    .line 23
    invoke-static {v1, v3, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 24
    .line 25
    .line 26
    :goto_1
    move v0, v2

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    throw v1
.end method

.method private final j(JII[B)V
    .locals 7

    .line 1
    const/16 v0, 0xa

    .line 2
    .line 3
    move-object v1, p0

    .line 4
    move-wide v2, p1

    .line 5
    move v4, p3

    .line 6
    move v5, p4

    .line 7
    move-object v6, p5

    .line 8
    move p0, v0

    .line 9
    :goto_0
    :try_start_0
    invoke-virtual/range {v1 .. v6}, Llcr;->a(JII[B)V
    :try_end_0
    .catch Landroid/os/TransactionTooLargeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 10
    .line 11
    .line 12
    return-void

    .line 13
    :catch_0
    move-exception v0

    .line 14
    move-object p1, v0

    .line 15
    add-int/lit8 p2, p0, -0x1

    .line 16
    .line 17
    if-lez p0, :cond_0

    .line 18
    .line 19
    const-wide/16 p0, 0xa

    .line 20
    .line 21
    :try_start_1
    invoke-static {p0, p1}, Ljava/lang/Thread;->sleep(J)V
    :try_end_1
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_1

    .line 22
    .line 23
    .line 24
    goto :goto_1

    .line 25
    :catch_1
    move-exception v0

    .line 26
    move-object p0, v0

    .line 27
    const-string p1, "BundleCallSender"

    .line 28
    .line 29
    const-string p3, "Interrupted on prepare retry"

    .line 30
    .line 31
    invoke-static {p1, p3, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 32
    .line 33
    .line 34
    :goto_1
    move p0, p2

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    throw p1
.end method


# virtual methods
.method public abstract a(JII[B)V
.end method

.method public abstract b(JI[B)[B
.end method

.method public abstract c(JI)[B
.end method

.method public abstract d(J)Landroid/os/Bundle;
.end method

.method public abstract e(JLandroid/os/Bundle;)V
.end method

.method public makeBundleCall(Landroid/os/Bundle;)Landroid/os/Bundle;
    .locals 13

    .line 1
    const-string v1, "Could not access other profile"

    .line 2
    .line 3
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ljava/util/UUID;->getMostSignificantBits()J

    .line 8
    .line 9
    .line 10
    move-result-wide v3

    .line 11
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-virtual {p1, v2, v0}, Landroid/os/Bundle;->writeToParcel(Landroid/os/Parcel;I)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v2, v0}, Landroid/os/Parcel;->setDataPosition(I)V

    .line 20
    .line 21
    .line 22
    const/4 v8, 0x1

    .line 23
    :try_start_0
    invoke-virtual {v2}, Landroid/os/Parcel;->marshall()[B

    .line 24
    .line 25
    .line 26
    move-result-object p1
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/AssertionError; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    goto :goto_0

    .line 28
    :catch_0
    :try_start_1
    invoke-direct {p0, v3, v4, p1}, Llcr;->i(JLandroid/os/Bundle;)V
    :try_end_1
    .catch Landroid/os/RemoteException; {:try_start_1 .. :try_end_1} :catch_4
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 29
    .line 30
    .line 31
    :try_start_2
    new-array p1, v8, [B

    .line 32
    .line 33
    const/4 v5, 0x2

    .line 34
    aput-byte v5, p1, v0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 35
    .line 36
    :goto_0
    invoke-virtual {v2}, Landroid/os/Parcel;->recycle()V

    .line 37
    .line 38
    .line 39
    :try_start_3
    array-length v2, p1

    .line 40
    int-to-double v5, v2

    .line 41
    const-wide v9, 0x410e848000000000L    # 250000.0

    .line 42
    .line 43
    .line 44
    .line 45
    .line 46
    div-double/2addr v5, v9

    .line 47
    invoke-static {v5, v6}, Ljava/lang/Math;->ceil(D)D

    .line 48
    .line 49
    .line 50
    move-result-wide v5

    .line 51
    double-to-int v11, v5

    .line 52
    const v12, 0x3d090

    .line 53
    .line 54
    .line 55
    if-le v11, v8, :cond_1

    .line 56
    .line 57
    new-array v7, v12, [B

    .line 58
    .line 59
    move v5, v0

    .line 60
    :goto_1
    mul-int v2, v5, v12

    .line 61
    .line 62
    add-int/lit8 v6, v11, -0x1

    .line 63
    .line 64
    if-ge v5, v6, :cond_0

    .line 65
    .line 66
    invoke-static {p1, v2, v7, v0, v12}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 67
    .line 68
    .line 69
    array-length v6, p1

    .line 70
    move-object v2, p0

    .line 71
    invoke-direct/range {v2 .. v7}, Llcr;->j(JII[B)V

    .line 72
    .line 73
    .line 74
    move-object p0, v2

    .line 75
    add-int/lit8 v5, v5, 0x1

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_0
    array-length v6, p1

    .line 79
    invoke-static {p1, v2, v6}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    goto :goto_2

    .line 84
    :cond_1
    move v5, v0

    .line 85
    :goto_2
    invoke-direct {p0, v3, v4, v5, p1}, Llcr;->f(JI[B)[B

    .line 86
    .line 87
    .line 88
    move-result-object p1
    :try_end_3
    .catch Landroid/os/RemoteException; {:try_start_3 .. :try_end_3} :catch_3

    .line 89
    if-eqz p1, :cond_6

    .line 90
    .line 91
    array-length v2, p1

    .line 92
    if-nez v2, :cond_2

    .line 93
    .line 94
    const-string p0, "BundleCallSender"

    .line 95
    .line 96
    const-string p1, "Return bytes are empty"

    .line 97
    .line 98
    invoke-static {p0, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 99
    .line 100
    .line 101
    const/4 p0, 0x0

    .line 102
    goto :goto_5

    .line 103
    :cond_2
    invoke-static {p1}, Lcom/google/android/enterprise/connectedapps/internal/BundleCallReceiver;->b([B)Z

    .line 104
    .line 105
    .line 106
    move-result v2

    .line 107
    if-eqz v2, :cond_3

    .line 108
    .line 109
    :try_start_4
    invoke-direct {p0, v3, v4}, Llcr;->h(J)Landroid/os/Bundle;

    .line 110
    .line 111
    .line 112
    move-result-object p0
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_1

    .line 113
    goto :goto_5

    .line 114
    :catch_1
    move-exception v0

    .line 115
    move-object p0, v0

    .line 116
    new-instance p1, Llcp;

    .line 117
    .line 118
    const-string v0, "Error fetching bundle for response"

    .line 119
    .line 120
    invoke-direct {p1, v0, p0}, Llcp;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 121
    .line 122
    .line 123
    throw p1

    .line 124
    :cond_3
    aget-byte v2, p1, v0

    .line 125
    .line 126
    if-ne v2, v8, :cond_5

    .line 127
    .line 128
    invoke-static {p1}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;

    .line 129
    .line 130
    .line 131
    move-result-object v2

    .line 132
    invoke-virtual {v2, v8}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    :try_start_5
    new-array v5, v2, [B

    .line 137
    .line 138
    const/4 v6, 0x5

    .line 139
    invoke-static {p1, v6, v5, v0, v12}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 140
    .line 141
    .line 142
    int-to-double v6, v2

    .line 143
    div-double/2addr v6, v9

    .line 144
    invoke-static {v6, v7}, Ljava/lang/Math;->ceil(D)D

    .line 145
    .line 146
    .line 147
    move-result-wide v6

    .line 148
    double-to-int p1, v6

    .line 149
    :goto_3
    if-ge v8, p1, :cond_4

    .line 150
    .line 151
    invoke-direct {p0, v3, v4, v8}, Llcr;->g(JI)[B

    .line 152
    .line 153
    .line 154
    move-result-object v2

    .line 155
    mul-int v6, v8, v12

    .line 156
    .line 157
    array-length v7, v2

    .line 158
    invoke-static {v2, v0, v5, v6, v7}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V
    :try_end_5
    .catch Landroid/os/RemoteException; {:try_start_5 .. :try_end_5} :catch_2

    .line 159
    .line 160
    .line 161
    add-int/lit8 v8, v8, 0x1

    .line 162
    .line 163
    goto :goto_3

    .line 164
    :cond_4
    move v8, v0

    .line 165
    move-object p1, v5

    .line 166
    goto :goto_4

    .line 167
    :catch_2
    move-exception v0

    .line 168
    move-object p0, v0

    .line 169
    new-instance p1, Llcp;

    .line 170
    .line 171
    invoke-direct {p1, v1, p0}, Llcp;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 172
    .line 173
    .line 174
    throw p1

    .line 175
    :cond_5
    :goto_4
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    array-length v1, p1

    .line 180
    sub-int/2addr v1, v8

    .line 181
    invoke-virtual {p0, p1, v8, v1}, Landroid/os/Parcel;->unmarshall([BII)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {p0, v0}, Landroid/os/Parcel;->setDataPosition(I)V

    .line 185
    .line 186
    .line 187
    const-class p1, Llcs;

    .line 188
    .line 189
    new-instance v0, Landroid/os/Bundle;

    .line 190
    .line 191
    invoke-virtual {p1}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 192
    .line 193
    .line 194
    move-result-object p1

    .line 195
    invoke-direct {v0, p1}, Landroid/os/Bundle;-><init>(Ljava/lang/ClassLoader;)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v0, p0}, Landroid/os/Bundle;->readFromParcel(Landroid/os/Parcel;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {p0}, Landroid/os/Parcel;->recycle()V

    .line 202
    .line 203
    .line 204
    move-object p0, v0

    .line 205
    :goto_5
    return-object p0

    .line 206
    :cond_6
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 207
    .line 208
    const-string p1, "Return bytes are null"

    .line 209
    .line 210
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    throw p0

    .line 214
    :catch_3
    move-exception v0

    .line 215
    move-object p0, v0

    .line 216
    new-instance p1, Llcp;

    .line 217
    .line 218
    invoke-direct {p1, v1, p0}, Llcp;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 219
    .line 220
    .line 221
    throw p1

    .line 222
    :catch_4
    move-exception v0

    .line 223
    move-object p0, v0

    .line 224
    :try_start_6
    new-instance p1, Llcp;

    .line 225
    .line 226
    const-string v0, "Error passing bundle for call"

    .line 227
    .line 228
    invoke-direct {p1, v0, p0}, Llcp;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 229
    .line 230
    .line 231
    throw p1
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 232
    :catchall_0
    move-exception v0

    .line 233
    move-object p0, v0

    .line 234
    invoke-virtual {v2}, Landroid/os/Parcel;->recycle()V

    .line 235
    .line 236
    .line 237
    throw p0
.end method
