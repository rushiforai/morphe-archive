.class public final Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final a:Ljava/util/concurrent/CountDownLatch;

.field final b:Ljava/util/concurrent/CountDownLatch;

.field private c:Z

.field private final d:Lwrk;

.field private final e:Lactd;


# direct methods
.method public constructor <init>(Lwrk;Lactd;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/concurrent/CountDownLatch;

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    invoke-direct {v0, v1}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->a:Ljava/util/concurrent/CountDownLatch;

    .line 11
    .line 12
    new-instance v0, Ljava/util/concurrent/CountDownLatch;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->b:Ljava/util/concurrent/CountDownLatch;

    .line 18
    .line 19
    iput-object p1, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->d:Lwrk;

    .line 20
    .line 21
    iput-object p2, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->e:Lactd;

    .line 22
    .line 23
    return-void
.end method

.method private static native awaitSignal()Ljava/nio/ByteBuffer;
.end method

.method static native doDiscardNativeCrashes()V
.end method

.method private static native initializeSignalHandler()Z
.end method

.method private static native unblockSignalHandler()V
.end method


# virtual methods
.method public final declared-synchronized a(Luxe;)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-boolean v0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->c:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x1

    .line 9
    :try_start_1
    iput-boolean v0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->c:Z

    .line 10
    .line 11
    new-instance v1, Ljava/lang/Thread;

    .line 12
    .line 13
    new-instance v2, Luxo;

    .line 14
    .line 15
    invoke-direct {v2, p0, p1}, Luxo;-><init>(Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;Luxe;)V

    .line 16
    .line 17
    .line 18
    const-string p1, "Primes-nativecrash-sidecar"

    .line 19
    .line 20
    invoke-direct {v1, v2, p1}, Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1, v0}, Ljava/lang/Thread;->setDaemon(Z)V

    .line 24
    .line 25
    .line 26
    const/16 p1, 0xa

    .line 27
    .line 28
    invoke-virtual {v1, p1}, Ljava/lang/Thread;->setPriority(I)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v1}, Ljava/lang/Thread;->start()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 32
    .line 33
    .line 34
    monitor-exit p0

    .line 35
    :goto_0
    return-void

    .line 36
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 37
    throw p1

    .line 38
    :catchall_0
    move-exception p1

    .line 39
    goto :goto_1
.end method

.method public final synthetic b(Luxe;)V
    .locals 7

    .line 1
    const-string v5, "NativeCrashHandlerImpl.java"

    .line 2
    .line 3
    iget-object v0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->d:Lwrk;

    .line 4
    .line 5
    invoke-virtual {v0}, Lwrk;->f()Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lactd;

    .line 16
    .line 17
    invoke-interface {v0}, Lactd;->get()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/lang/Boolean;

    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-nez v0, :cond_0

    .line 28
    .line 29
    iget-object p0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->b:Ljava/util/concurrent/CountDownLatch;

    .line 30
    .line 31
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 32
    .line 33
    .line 34
    return-void

    .line 35
    :cond_0
    :try_start_0
    const-string v0, "native_crash_handler_jni"

    .line 36
    .line 37
    invoke-static {v0}, Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V
    :try_end_0
    .catch Ljava/lang/UnsatisfiedLinkError; {:try_start_0 .. :try_end_0} :catch_0

    .line 38
    .line 39
    .line 40
    invoke-static {}, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->initializeSignalHandler()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-nez v0, :cond_1

    .line 45
    .line 46
    sget-object p0, Lusp;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const-string p1, "initialize"

    .line 55
    .line 56
    const/16 v0, 0x4b

    .line 57
    .line 58
    const-string v1, "com/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl"

    .line 59
    .line 60
    invoke-interface {p0, v1, p1, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast p0, Lxhd;

    .line 65
    .line 66
    const-string p1, "unable to initialize signal handler"

    .line 67
    .line 68
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    return-void

    .line 72
    :cond_1
    :try_start_1
    iget-object v0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->a:Ljava/util/concurrent/CountDownLatch;

    .line 73
    .line 74
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 75
    .line 76
    .line 77
    invoke-static {}, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->awaitSignal()Ljava/nio/ByteBuffer;

    .line 78
    .line 79
    .line 80
    move-result-object v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 81
    const/4 v1, 0x0

    .line 82
    if-eqz v0, :cond_3

    .line 83
    .line 84
    :try_start_2
    sget-object v2, Labba;->a:Labba;

    .line 85
    .line 86
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    sget v3, Laawj;->l:I

    .line 91
    .line 92
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->hasArray()Z

    .line 93
    .line 94
    .line 95
    move-result v3

    .line 96
    const/4 v4, 0x0

    .line 97
    if-eqz v3, :cond_2

    .line 98
    .line 99
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->array()[B

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 108
    .line 109
    .line 110
    move-result v6

    .line 111
    add-int/2addr v5, v6

    .line 112
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 113
    .line 114
    .line 115
    move-result v0

    .line 116
    invoke-static {v3, v5, v0, v4}, Laawj;->L([BIIZ)Laawj;

    .line 117
    .line 118
    .line 119
    move-result-object v0

    .line 120
    goto :goto_0

    .line 121
    :cond_2
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 122
    .line 123
    .line 124
    move-result v3

    .line 125
    new-array v5, v3, [B

    .line 126
    .line 127
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->duplicate()Ljava/nio/ByteBuffer;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    invoke-virtual {v0, v5}, Ljava/nio/ByteBuffer;->get([B)Ljava/nio/ByteBuffer;

    .line 132
    .line 133
    .line 134
    const/4 v0, 0x1

    .line 135
    invoke-static {v5, v4, v3, v0}, Laawj;->L([BIIZ)Laawj;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    :goto_0
    sget-object v3, Laawt;->a:Laawt;

    .line 140
    .line 141
    invoke-virtual {v2, v0, v3}, Laawz;->S(Laawj;Laawt;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 142
    .line 143
    .line 144
    goto :goto_1

    .line 145
    :catchall_0
    :cond_3
    move-object v2, v1

    .line 146
    :goto_1
    :try_start_3
    iget-object p0, p0, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->e:Lactd;

    .line 147
    .line 148
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    check-cast p0, Ljava/lang/Boolean;

    .line 153
    .line 154
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 155
    .line 156
    .line 157
    move-result p0

    .line 158
    if-eqz p0, :cond_4

    .line 159
    .line 160
    invoke-static {}, Ljava/lang/Thread;->getAllStackTraces()Ljava/util/Map;

    .line 161
    .line 162
    .line 163
    :cond_4
    if-eqz v2, :cond_5

    .line 164
    .line 165
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    check-cast p0, Labba;

    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_5
    move-object p0, v1

    .line 173
    :goto_2
    sget-object v0, Landroid/os/StrictMode$ThreadPolicy;->LAX:Landroid/os/StrictMode$ThreadPolicy;

    .line 174
    .line 175
    invoke-static {v0}, Landroid/os/StrictMode;->setThreadPolicy(Landroid/os/StrictMode$ThreadPolicy;)V

    .line 176
    .line 177
    .line 178
    sget-object v0, Landroid/os/StrictMode$VmPolicy;->LAX:Landroid/os/StrictMode$VmPolicy;

    .line 179
    .line 180
    invoke-static {v0}, Landroid/os/StrictMode;->setVmPolicy(Landroid/os/StrictMode$VmPolicy;)V

    .line 181
    .line 182
    .line 183
    move-object v0, p1

    .line 184
    check-cast v0, Luxh;

    .line 185
    .line 186
    iget-object v0, v0, Luxh;->g:Lvay;

    .line 187
    .line 188
    move-object v2, p1

    .line 189
    check-cast v2, Luxh;

    .line 190
    .line 191
    iget-object v2, v2, Luxh;->a:Lusg;

    .line 192
    .line 193
    invoke-virtual {v0, v2}, Lvay;->a(Lusg;)Laawz;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    invoke-virtual {v0}, Laawz;->O()V

    .line 198
    .line 199
    .line 200
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 201
    .line 202
    check-cast v2, Ladqt;

    .line 203
    .line 204
    sget-object v3, Ladqt;->a:Ladqt;

    .line 205
    .line 206
    const/4 v3, 0x5

    .line 207
    iput v3, v2, Ladqt;->g:I

    .line 208
    .line 209
    iget v3, v2, Ladqt;->b:I

    .line 210
    .line 211
    or-int/lit8 v3, v3, 0x10

    .line 212
    .line 213
    iput v3, v2, Ladqt;->b:I

    .line 214
    .line 215
    if-eqz p0, :cond_6

    .line 216
    .line 217
    invoke-virtual {v0}, Laawz;->O()V

    .line 218
    .line 219
    .line 220
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 221
    .line 222
    check-cast v2, Ladqt;

    .line 223
    .line 224
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    iput-object p0, v2, Ladqt;->j:Labba;

    .line 228
    .line 229
    iget p0, v2, Ladqt;->b:I

    .line 230
    .line 231
    or-int/lit16 p0, p0, 0x200

    .line 232
    .line 233
    iput p0, v2, Ladqt;->b:I

    .line 234
    .line 235
    :cond_6
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 236
    .line 237
    .line 238
    move-result-object p0

    .line 239
    check-cast p0, Ladqt;

    .line 240
    .line 241
    check-cast p1, Luxh;

    .line 242
    .line 243
    invoke-virtual {p1, p0, v1}, Luxh;->m(Ladqt;Luxx;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 244
    .line 245
    .line 246
    invoke-static {}, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->unblockSignalHandler()V

    .line 247
    .line 248
    .line 249
    goto :goto_3

    .line 250
    :catchall_1
    move-exception v0

    .line 251
    move-object p0, v0

    .line 252
    invoke-static {}, Lcom/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl;->unblockSignalHandler()V

    .line 253
    .line 254
    .line 255
    throw p0

    .line 256
    :catch_0
    move-exception v0

    .line 257
    move-object p0, v0

    .line 258
    move-object v6, p0

    .line 259
    sget-object p0, Lusp;->a:Lxhg;

    .line 260
    .line 261
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 262
    .line 263
    .line 264
    move-result-object v0

    .line 265
    const-string v3, "initialize"

    .line 266
    .line 267
    const/16 v4, 0x47

    .line 268
    .line 269
    const-string v1, "unable to load native_crash_handler_jni"

    .line 270
    .line 271
    const-string v2, "com/google/android/libraries/performance/primes/metrics/crash/NativeCrashHandlerImpl"

    .line 272
    .line 273
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 274
    .line 275
    .line 276
    :goto_3
    return-void
.end method
