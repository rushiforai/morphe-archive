.class public final Labq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laek;


# instance fields
.field public final a:Ljava/lang/String;

.field private final b:Lzk;

.field private final c:Landroid/hardware/camera2/CameraDevice;

.field private final d:Ladbd;

.field private final e:Ladbg;

.field private final f:Lte;

.field private final g:Lzpm;

.field private final h:Laxn;


# direct methods
.method public constructor <init>(Lzk;Landroid/hardware/camera2/CameraDevice;Ljava/lang/String;Laxn;Lte;Lzpm;)V
    .locals 1

    .line 1
    const-string v0, "cameraMetadata"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "cameraDevice"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "cameraId"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "cameraErrorListener"

    .line 17
    .line 18
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const-string v0, "threads"

    .line 22
    .line 23
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Labq;->b:Lzk;

    .line 30
    .line 31
    iput-object p2, p0, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 32
    .line 33
    iput-object p3, p0, Labq;->a:Ljava/lang/String;

    .line 34
    .line 35
    iput-object p4, p0, Labq;->h:Laxn;

    .line 36
    .line 37
    iput-object p5, p0, Labq;->f:Lte;

    .line 38
    .line 39
    iput-object p6, p0, Labq;->g:Lzpm;

    .line 40
    .line 41
    sget-object p1, Ladbh;->a:Ladbh;

    .line 42
    .line 43
    new-instance p2, Ladbd;

    .line 44
    .line 45
    const/4 p3, 0x0

    .line 46
    invoke-direct {p2, p3, p1}, Ladbd;-><init>(ZLacyz;)V

    .line 47
    .line 48
    .line 49
    iput-object p2, p0, Labq;->d:Ladbd;

    .line 50
    .line 51
    new-instance p2, Ladbg;

    .line 52
    .line 53
    const/4 p3, 0x0

    .line 54
    invoke-direct {p2, p3, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 55
    .line 56
    .line 57
    iput-object p2, p0, Labq;->e:Ladbg;

    .line 58
    .line 59
    return-void
.end method

.method private final n(Lafx;)Lactk;
    .locals 2

    .line 1
    iget-object v0, p0, Labq;->d:Ladbd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladbd;->a()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0, p1}, Labq;->p(Lafx;)V

    .line 10
    .line 11
    .line 12
    new-instance p0, Lactk;

    .line 13
    .line 14
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    invoke-direct {p0, p1, v0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object p0, p0, Labq;->e:Ladbg;

    .line 22
    .line 23
    new-instance v0, Lactk;

    .line 24
    .line 25
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Ladbg;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-direct {v0, v1, p0}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    move-object p0, v0

    .line 35
    :goto_0
    return-object p0
.end method

.method private final o(Lafx;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    const-string v0, "#onSessionDisconnected"

    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :try_start_0
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p1}, Lafx;->g()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :catchall_0
    move-exception p0

    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    throw p0
.end method

.method private final p(Lafx;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    const-string v0, "#onSessionFinalized"

    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :try_start_0
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-interface {p1}, Lafx;->h()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :catchall_0
    move-exception p0

    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    throw p0
.end method


# virtual methods
.method public final a(I)Landroid/hardware/camera2/CaptureRequest$Builder;
    .locals 10

    .line 1
    const-string v0, "format(...)"

    .line 2
    .line 3
    iget-object v1, p0, Labq;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const-string v3, "CXCP#createCaptureRequest-"

    .line 10
    .line 11
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 16
    .line 17
    .line 18
    move-result-wide v3

    .line 19
    const-string v5, "%.3f ms"

    .line 20
    .line 21
    const/4 v6, 0x0

    .line 22
    const/4 v7, 0x1

    .line 23
    const/4 v8, 0x0

    .line 24
    :try_start_0
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iget-object v2, p0, Labq;->h:Laxn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    :try_start_1
    iget-object p0, p0, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Landroid/hardware/camera2/CameraDevice;->createCaptureRequest(I)Landroid/hardware/camera2/CaptureRequest$Builder;

    .line 32
    .line 33
    .line 34
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 35
    goto :goto_1

    .line 36
    :catch_0
    move-exception p0

    .line 37
    :try_start_2
    instance-of p1, p0, Landroid/hardware/camera2/CameraAccessException;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 38
    .line 39
    const-string v9, "CXCP"

    .line 40
    .line 41
    if-eqz p1, :cond_0

    .line 42
    .line 43
    :try_start_3
    const-string p1, "Failed to execute call: Camera encountered an error: "

    .line 44
    .line 45
    invoke-static {p0, p1}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-static {v9, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 50
    .line 51
    .line 52
    check-cast p0, Landroid/hardware/camera2/CameraAccessException;

    .line 53
    .line 54
    invoke-static {p0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    invoke-virtual {v2, v1, p0, v7}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    instance-of p1, p0, Ljava/lang/IllegalArgumentException;

    .line 63
    .line 64
    if-nez p1, :cond_1

    .line 65
    .line 66
    instance-of p1, p0, Ljava/lang/SecurityException;

    .line 67
    .line 68
    if-nez p1, :cond_1

    .line 69
    .line 70
    instance-of p1, p0, Ljava/lang/UnsupportedOperationException;

    .line 71
    .line 72
    if-nez p1, :cond_1

    .line 73
    .line 74
    instance-of p1, p0, Ljava/lang/NullPointerException;

    .line 75
    .line 76
    if-nez p1, :cond_1

    .line 77
    .line 78
    instance-of p1, p0, Ljava/lang/IllegalStateException;

    .line 79
    .line 80
    if-nez p1, :cond_2

    .line 81
    .line 82
    throw p0

    .line 83
    :cond_1
    const-string p1, "Failed to execute call: Unexpected exception: "

    .line 84
    .line 85
    invoke-static {p0, p1}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-static {v9, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 90
    .line 91
    .line 92
    const/16 p0, 0x9

    .line 93
    .line 94
    invoke-virtual {v2, v1, p0, v6}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 95
    .line 96
    .line 97
    :cond_2
    :goto_0
    move-object p0, v8

    .line 98
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 99
    .line 100
    .line 101
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 102
    .line 103
    .line 104
    move-result-wide v1

    .line 105
    sget p1, Ladba;->b:I

    .line 106
    .line 107
    sub-long/2addr v1, v3

    .line 108
    sget-object p1, Ladbc;->a:Ladbc;

    .line 109
    .line 110
    invoke-static {v1, v2, p1}, Lacyo;->N(JLadbc;)J

    .line 111
    .line 112
    .line 113
    move-result-wide v1

    .line 114
    sget-object p1, Ladbc;->c:Ladbc;

    .line 115
    .line 116
    invoke-static {v1, v2, p1}, Ladba;->a(JLadbc;)D

    .line 117
    .line 118
    .line 119
    move-result-wide v1

    .line 120
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    new-array v1, v7, [Ljava/lang/Object;

    .line 125
    .line 126
    aput-object p1, v1, v6

    .line 127
    .line 128
    invoke-static {v1, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    invoke-static {v8, v5, p1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    return-object p0

    .line 140
    :catchall_0
    move-exception p0

    .line 141
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 142
    .line 143
    .line 144
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 145
    .line 146
    .line 147
    move-result-wide v1

    .line 148
    sget p1, Ladba;->b:I

    .line 149
    .line 150
    sub-long/2addr v1, v3

    .line 151
    sget-object p1, Ladbc;->a:Ladbc;

    .line 152
    .line 153
    invoke-static {v1, v2, p1}, Lacyo;->N(JLadbc;)J

    .line 154
    .line 155
    .line 156
    move-result-wide v1

    .line 157
    sget-object p1, Ladbc;->c:Ladbc;

    .line 158
    .line 159
    invoke-static {v1, v2, p1}, Ladba;->a(JLadbc;)D

    .line 160
    .line 161
    .line 162
    move-result-wide v1

    .line 163
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    new-array v1, v7, [Ljava/lang/Object;

    .line 168
    .line 169
    aput-object p1, v1, v6

    .line 170
    .line 171
    invoke-static {v1, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object p1

    .line 175
    invoke-static {v8, v5, p1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    throw p0
.end method

.method public final b(Landroid/hardware/camera2/TotalCaptureResult;)Landroid/hardware/camera2/CaptureRequest$Builder;
    .locals 10

    .line 1
    const-string v0, "format(...)"

    .line 2
    .line 3
    iget-object v1, p0, Labq;->a:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    const-string v3, "CXCP#createReprocessCaptureRequest-"

    .line 10
    .line 11
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 16
    .line 17
    .line 18
    move-result-wide v3

    .line 19
    const-string v5, "%.3f ms"

    .line 20
    .line 21
    const/4 v6, 0x0

    .line 22
    const/4 v7, 0x1

    .line 23
    const/4 v8, 0x0

    .line 24
    :try_start_0
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iget-object v2, p0, Labq;->h:Laxn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 28
    .line 29
    :try_start_1
    iget-object p0, p0, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Landroid/hardware/camera2/CameraDevice;->createReprocessCaptureRequest(Landroid/hardware/camera2/TotalCaptureResult;)Landroid/hardware/camera2/CaptureRequest$Builder;

    .line 32
    .line 33
    .line 34
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 35
    goto :goto_1

    .line 36
    :catch_0
    move-exception p0

    .line 37
    :try_start_2
    instance-of p1, p0, Landroid/hardware/camera2/CameraAccessException;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 38
    .line 39
    const-string v9, "CXCP"

    .line 40
    .line 41
    if-eqz p1, :cond_0

    .line 42
    .line 43
    :try_start_3
    const-string p1, "Failed to execute call: Camera encountered an error: "

    .line 44
    .line 45
    invoke-static {p0, p1}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-static {v9, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 50
    .line 51
    .line 52
    check-cast p0, Landroid/hardware/camera2/CameraAccessException;

    .line 53
    .line 54
    invoke-static {p0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    invoke-virtual {v2, v1, p0, v7}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    instance-of p1, p0, Ljava/lang/IllegalArgumentException;

    .line 63
    .line 64
    if-nez p1, :cond_1

    .line 65
    .line 66
    instance-of p1, p0, Ljava/lang/SecurityException;

    .line 67
    .line 68
    if-nez p1, :cond_1

    .line 69
    .line 70
    instance-of p1, p0, Ljava/lang/UnsupportedOperationException;

    .line 71
    .line 72
    if-nez p1, :cond_1

    .line 73
    .line 74
    instance-of p1, p0, Ljava/lang/NullPointerException;

    .line 75
    .line 76
    if-nez p1, :cond_1

    .line 77
    .line 78
    instance-of p1, p0, Ljava/lang/IllegalStateException;

    .line 79
    .line 80
    if-nez p1, :cond_2

    .line 81
    .line 82
    throw p0

    .line 83
    :cond_1
    const-string p1, "Failed to execute call: Unexpected exception: "

    .line 84
    .line 85
    invoke-static {p0, p1}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    invoke-static {v9, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 90
    .line 91
    .line 92
    const/16 p0, 0x9

    .line 93
    .line 94
    invoke-virtual {v2, v1, p0, v6}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 95
    .line 96
    .line 97
    :cond_2
    :goto_0
    move-object p0, v8

    .line 98
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 99
    .line 100
    .line 101
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 102
    .line 103
    .line 104
    move-result-wide v1

    .line 105
    sget p1, Ladba;->b:I

    .line 106
    .line 107
    sub-long/2addr v1, v3

    .line 108
    sget-object p1, Ladbc;->a:Ladbc;

    .line 109
    .line 110
    invoke-static {v1, v2, p1}, Lacyo;->N(JLadbc;)J

    .line 111
    .line 112
    .line 113
    move-result-wide v1

    .line 114
    sget-object p1, Ladbc;->c:Ladbc;

    .line 115
    .line 116
    invoke-static {v1, v2, p1}, Ladba;->a(JLadbc;)D

    .line 117
    .line 118
    .line 119
    move-result-wide v1

    .line 120
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    new-array v1, v7, [Ljava/lang/Object;

    .line 125
    .line 126
    aput-object p1, v1, v6

    .line 127
    .line 128
    invoke-static {v1, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    invoke-static {v8, v5, p1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    return-object p0

    .line 140
    :catchall_0
    move-exception p0

    .line 141
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 142
    .line 143
    .line 144
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 145
    .line 146
    .line 147
    move-result-wide v1

    .line 148
    sget p1, Ladba;->b:I

    .line 149
    .line 150
    sub-long/2addr v1, v3

    .line 151
    sget-object p1, Ladbc;->a:Ladbc;

    .line 152
    .line 153
    invoke-static {v1, v2, p1}, Lacyo;->N(JLadbc;)J

    .line 154
    .line 155
    .line 156
    move-result-wide v1

    .line 157
    sget-object p1, Ladbc;->c:Ladbc;

    .line 158
    .line 159
    invoke-static {v1, v2, p1}, Ladba;->a(JLadbc;)D

    .line 160
    .line 161
    .line 162
    move-result-wide v1

    .line 163
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    new-array v1, v7, [Ljava/lang/Object;

    .line 168
    .line 169
    aput-object p1, v1, v6

    .line 170
    .line 171
    invoke-static {v1, v7}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object p1

    .line 175
    invoke-static {v8, v5, p1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    throw p0
.end method

.method public final c()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final d(I)V
    .locals 3

    .line 1
    const-string v0, "setCameraAudioRestriction"

    .line 2
    .line 3
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Labq;->a:Ljava/lang/String;

    .line 7
    .line 8
    iget-object v1, p0, Labq;->h:Laxn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    .line 10
    :try_start_1
    iget-object p0, p0, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 11
    .line 12
    const-string v2, "cameraDevice"

    .line 13
    .line 14
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/CameraDevice;I)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :catch_0
    move-exception p0

    .line 22
    :try_start_2
    instance-of p1, p0, Landroid/hardware/camera2/CameraAccessException;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 23
    .line 24
    const-string v2, "CXCP"

    .line 25
    .line 26
    if-eqz p1, :cond_0

    .line 27
    .line 28
    :try_start_3
    const-string p1, "Failed to execute call: Camera encountered an error: "

    .line 29
    .line 30
    invoke-static {p0, p1}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-static {v2, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    check-cast p0, Landroid/hardware/camera2/CameraAccessException;

    .line 38
    .line 39
    invoke-static {p0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    const/4 p1, 0x1

    .line 44
    invoke-virtual {v1, v0, p0, p1}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    instance-of p1, p0, Ljava/lang/IllegalArgumentException;

    .line 49
    .line 50
    if-nez p1, :cond_1

    .line 51
    .line 52
    instance-of p1, p0, Ljava/lang/SecurityException;

    .line 53
    .line 54
    if-nez p1, :cond_1

    .line 55
    .line 56
    instance-of p1, p0, Ljava/lang/UnsupportedOperationException;

    .line 57
    .line 58
    if-nez p1, :cond_1

    .line 59
    .line 60
    instance-of p1, p0, Ljava/lang/NullPointerException;

    .line 61
    .line 62
    if-nez p1, :cond_1

    .line 63
    .line 64
    instance-of p1, p0, Ljava/lang/IllegalStateException;

    .line 65
    .line 66
    if-nez p1, :cond_2

    .line 67
    .line 68
    throw p0

    .line 69
    :cond_1
    const-string p1, "Failed to execute call: Unexpected exception: "

    .line 70
    .line 71
    invoke-static {p0, p1}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    invoke-static {v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 76
    .line 77
    .line 78
    const/16 p0, 0x9

    .line 79
    .line 80
    const/4 p1, 0x0

    .line 81
    invoke-virtual {v1, v0, p0, p1}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 82
    .line 83
    .line 84
    :cond_2
    :goto_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 85
    .line 86
    .line 87
    return-void

    .line 88
    :catchall_0
    move-exception p0

    .line 89
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 90
    .line 91
    .line 92
    throw p0
.end method

.method public final e()V
    .locals 2

    .line 1
    iget-object v0, p0, Labq;->d:Ladbd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladbd;->a()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Labq;->e:Ladbg;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {v0, v1}, Ladbg;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lafx;

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-direct {p0, v0}, Labq;->p(Lafx;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void

    .line 24
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 25
    .line 26
    const-string v0, "Check failed."

    .line 27
    .line 28
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Labq;->d:Ladbd;

    .line 2
    .line 3
    invoke-virtual {v0}, Ladbd;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Labq;->e:Ladbg;

    .line 10
    .line 11
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Lafx;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-direct {p0, v0}, Labq;->o(Lafx;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final g(Lafw;)Z
    .locals 31

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    const-string v8, "format(...)"

    .line 6
    .line 7
    const-string v9, "CXCP"

    .line 8
    .line 9
    iget-object v2, v7, Lafw;->e:Laei;

    .line 10
    .line 11
    invoke-direct {v1, v2}, Labq;->n(Lafx;)Lactk;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v3, v0, Lactk;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v3, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    iget-object v0, v0, Lactk;->b:Ljava/lang/Object;

    .line 24
    .line 25
    const-string v10, "%.3f ms"

    .line 26
    .line 27
    move-object v4, v0

    .line 28
    check-cast v4, Lafx;

    .line 29
    .line 30
    if-eqz v3, :cond_23

    .line 31
    .line 32
    if-eqz v4, :cond_0

    .line 33
    .line 34
    invoke-direct {v1, v4}, Labq;->o(Lafx;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    iget-object v12, v1, Labq;->a:Ljava/lang/String;

    .line 38
    .line 39
    const-string v0, "CXCP#createCaptureSession-"

    .line 40
    .line 41
    invoke-static {v12}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 50
    .line 51
    .line 52
    move-result-wide v13

    .line 53
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    move-object v3, v4

    .line 57
    iget-object v4, v1, Labq;->h:Laxn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_8

    .line 58
    .line 59
    :try_start_1
    iget v0, v7, Lafw;->a:I

    .line 60
    .line 61
    iget-object v6, v7, Lafw;->c:Ljava/util/List;

    .line 62
    .line 63
    new-instance v11, Ljava/util/ArrayList;

    .line 64
    .line 65
    const/16 v15, 0xa

    .line 66
    .line 67
    invoke-static {v6, v15}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    invoke-direct {v11, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 72
    .line 73
    .line 74
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 75
    .line 76
    .line 77
    move-result-object v5

    .line 78
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v6
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_b
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 82
    if-eqz v6, :cond_1

    .line 83
    .line 84
    :try_start_2
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    check-cast v6, Lach;

    .line 89
    .line 90
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Ljava/lang/Class;

    .line 91
    .line 92
    .line 93
    move-result-object v15

    .line 94
    invoke-interface {v6, v15}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v6

    .line 98
    invoke-interface {v11, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_b
    .catchall {:try_start_2 .. :try_end_2} :catchall_8

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_1
    :try_start_3
    iget-object v15, v7, Lafw;->d:Ljava/util/concurrent/Executor;

    .line 103
    .line 104
    move v5, v0

    .line 105
    new-instance v0, Laca;

    .line 106
    .line 107
    move v6, v5

    .line 108
    iget-object v5, v1, Labq;->f:Lte;

    .line 109
    .line 110
    move-object/from16 v17, v0

    .line 111
    .line 112
    iget-object v0, v1, Labq;->g:Lzpm;

    .line 113
    .line 114
    invoke-virtual {v0}, Lzpm;->b()Landroid/os/Handler;

    .line 115
    .line 116
    .line 117
    move-result-object v0
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_b
    .catchall {:try_start_3 .. :try_end_3} :catchall_6

    .line 118
    move-wide/from16 v18, v13

    .line 119
    .line 120
    move v14, v6

    .line 121
    move-object v6, v0

    .line 122
    move-object/from16 v0, v17

    .line 123
    .line 124
    :try_start_4
    invoke-direct/range {v0 .. v6}, Laca;-><init>(Laek;Laei;Lafx;Laxn;Lte;Landroid/os/Handler;)V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_a
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 125
    .line 126
    .line 127
    :try_start_5
    const-string v2, "executor"

    .line 128
    .line 129
    invoke-static {v15, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    new-instance v2, Landroid/hardware/camera2/params/SessionConfiguration;

    .line 133
    .line 134
    invoke-direct {v2, v14, v11, v15, v0}, Landroid/hardware/camera2/params/SessionConfiguration;-><init>(ILjava/util/List;Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraCaptureSession$StateCallback;)V

    .line 135
    .line 136
    .line 137
    iget-object v0, v7, Lafw;->b:Ljava/util/List;
    :try_end_5
    .catch Ljava/lang/Exception; {:try_start_5 .. :try_end_5} :catch_9
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 138
    .line 139
    if-eqz v0, :cond_6

    .line 140
    .line 141
    :try_start_6
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 142
    .line 143
    const/16 v6, 0x1f

    .line 144
    .line 145
    if-lt v5, v6, :cond_5

    .line 146
    .line 147
    const-string v5, "cameraId"

    .line 148
    .line 149
    invoke-static {v12, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 153
    .line 154
    .line 155
    move-result v5

    .line 156
    if-nez v5, :cond_4

    .line 157
    .line 158
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 159
    .line 160
    .line 161
    move-result v5

    .line 162
    const/4 v6, 0x1

    .line 163
    if-ne v5, v6, :cond_2

    .line 164
    .line 165
    invoke-static {v0}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast v0, Lafk;

    .line 170
    .line 171
    new-instance v5, Landroid/hardware/camera2/params/InputConfiguration;

    .line 172
    .line 173
    iget v6, v0, Lafk;->a:I

    .line 174
    .line 175
    iget v11, v0, Lafk;->b:I

    .line 176
    .line 177
    iget v0, v0, Lafk;->c:I

    .line 178
    .line 179
    invoke-direct {v5, v6, v11, v0}, Landroid/hardware/camera2/params/InputConfiguration;-><init>(III)V

    .line 180
    .line 181
    .line 182
    goto :goto_2

    .line 183
    :cond_2
    new-instance v5, Ljava/util/ArrayList;

    .line 184
    .line 185
    const/16 v6, 0xa

    .line 186
    .line 187
    invoke-static {v0, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 188
    .line 189
    .line 190
    move-result v11

    .line 191
    invoke-direct {v5, v11}, Ljava/util/ArrayList;-><init>(I)V

    .line 192
    .line 193
    .line 194
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 195
    .line 196
    .line 197
    move-result-object v6

    .line 198
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 199
    .line 200
    .line 201
    move-result v11

    .line 202
    if-eqz v11, :cond_3

    .line 203
    .line 204
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v11

    .line 208
    check-cast v11, Lafk;

    .line 209
    .line 210
    new-instance v14, Landroid/hardware/camera2/params/MultiResolutionStreamInfo;

    .line 211
    .line 212
    iget v15, v11, Lafk;->a:I

    .line 213
    .line 214
    iget v11, v11, Lafk;->b:I

    .line 215
    .line 216
    invoke-direct {v14, v15, v11, v12}, Landroid/hardware/camera2/params/MultiResolutionStreamInfo;-><init>(IILjava/lang/String;)V

    .line 217
    .line 218
    .line 219
    invoke-interface {v5, v14}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    goto :goto_1

    .line 223
    :cond_3
    new-instance v6, Landroid/hardware/camera2/params/InputConfiguration;

    .line 224
    .line 225
    invoke-static {v0}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    check-cast v0, Lafk;

    .line 230
    .line 231
    iget v0, v0, Lafk;->c:I

    .line 232
    .line 233
    invoke-direct {v6, v5, v0}, Landroid/hardware/camera2/params/InputConfiguration;-><init>(Ljava/util/Collection;I)V

    .line 234
    .line 235
    .line 236
    move-object v5, v6

    .line 237
    :goto_2
    invoke-static {v2, v5}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/params/SessionConfiguration;Landroid/hardware/camera2/params/InputConfiguration;)V

    .line 238
    .line 239
    .line 240
    goto :goto_3

    .line 241
    :cond_4
    const-string v0, "Call to create InputConfiguration but list of InputConfigData is empty."

    .line 242
    .line 243
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 244
    .line 245
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    throw v2

    .line 249
    :cond_5
    new-instance v5, Landroid/hardware/camera2/params/InputConfiguration;

    .line 250
    .line 251
    invoke-static {v0}, Lzws;->aT(Ljava/util/List;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object v6

    .line 255
    check-cast v6, Lafk;

    .line 256
    .line 257
    iget v6, v6, Lafk;->a:I

    .line 258
    .line 259
    invoke-static {v0}, Lzws;->aT(Ljava/util/List;)Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v11

    .line 263
    check-cast v11, Lafk;

    .line 264
    .line 265
    iget v11, v11, Lafk;->b:I

    .line 266
    .line 267
    invoke-static {v0}, Lzws;->aT(Ljava/util/List;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    check-cast v0, Lafk;

    .line 272
    .line 273
    iget v0, v0, Lafk;->c:I

    .line 274
    .line 275
    invoke-direct {v5, v6, v11, v0}, Landroid/hardware/camera2/params/InputConfiguration;-><init>(III)V

    .line 276
    .line 277
    .line 278
    invoke-static {v2, v5}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/params/SessionConfiguration;Landroid/hardware/camera2/params/InputConfiguration;)V
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_9
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 279
    .line 280
    .line 281
    goto :goto_3

    .line 282
    :catchall_0
    move-exception v0

    .line 283
    move-object v5, v8

    .line 284
    move-object v4, v10

    .line 285
    goto/16 :goto_15

    .line 286
    .line 287
    :cond_6
    :goto_3
    :try_start_7
    iget-object v0, v7, Lafw;->h:Ljava/lang/String;

    .line 288
    .line 289
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 290
    .line 291
    const/16 v6, 0x22

    .line 292
    .line 293
    if-lt v5, v6, :cond_1a

    .line 294
    .line 295
    if-eqz v0, :cond_1a

    .line 296
    .line 297
    const-string v5, "UNKNOWN"

    .line 298
    .line 299
    const-string v11, "SRGB"

    .line 300
    .line 301
    const-string v14, "LINEAR_SRGB"

    .line 302
    .line 303
    const-string v15, "EXTENDED_SRGB"

    .line 304
    .line 305
    const-string v13, "LINEAR_EXTENDED_SRGB"

    .line 306
    .line 307
    const-string v6, "BT709"
    :try_end_7
    .catch Ljava/lang/Exception; {:try_start_7 .. :try_end_7} :catch_9
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 308
    .line 309
    move-object/from16 v20, v3

    .line 310
    .line 311
    :try_start_8
    const-string v3, "BT2020"
    :try_end_8
    .catch Ljava/lang/Exception; {:try_start_8 .. :try_end_8} :catch_6
    .catchall {:try_start_8 .. :try_end_8} :catchall_5

    .line 312
    .line 313
    move-object/from16 v21, v8

    .line 314
    .line 315
    :try_start_9
    const-string v8, "DCI_P3"
    :try_end_9
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_5
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 316
    .line 317
    move-object/from16 v22, v10

    .line 318
    .line 319
    :try_start_a
    const-string v10, "DISPLAY_P3"
    :try_end_a
    .catch Ljava/lang/Exception; {:try_start_a .. :try_end_a} :catch_4
    .catchall {:try_start_a .. :try_end_a} :catchall_7

    .line 320
    .line 321
    move-object/from16 v23, v4

    .line 322
    .line 323
    :try_start_b
    const-string v4, "NTSC_1953"
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_3
    .catchall {:try_start_b .. :try_end_b} :catchall_7

    .line 324
    .line 325
    move-object/from16 v24, v12

    .line 326
    .line 327
    :try_start_c
    const-string v12, "SMPTE_C"

    .line 328
    .line 329
    const-string v7, "ADOBE_RGB"

    .line 330
    .line 331
    const-string v1, "PRO_PHOTO_RGB"
    :try_end_c
    .catch Ljava/lang/Exception; {:try_start_c .. :try_end_c} :catch_2
    .catchall {:try_start_c .. :try_end_c} :catchall_7

    .line 332
    .line 333
    move-object/from16 v25, v9

    .line 334
    .line 335
    :try_start_d
    const-string v9, "ACES"

    .line 336
    .line 337
    move-object/from16 v26, v2

    .line 338
    .line 339
    const-string v2, "ACESCG"

    .line 340
    .line 341
    move-object/from16 v27, v2

    .line 342
    .line 343
    const-string v2, "CIE_XYZ"

    .line 344
    .line 345
    move-object/from16 v28, v2

    .line 346
    .line 347
    const-string v2, "CIE_LAB"

    .line 348
    .line 349
    move-object/from16 v29, v2

    .line 350
    .line 351
    const-string v2, "BT2020_HLG"

    .line 352
    .line 353
    move-object/from16 v30, v2

    .line 354
    .line 355
    const-string v2, "BT2020_PQ"

    .line 356
    .line 357
    invoke-static {v0, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 358
    .line 359
    .line 360
    move-result v5

    .line 361
    if-nez v5, :cond_18

    .line 362
    .line 363
    invoke-static {v0, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 364
    .line 365
    .line 366
    move-result v5
    :try_end_d
    .catch Ljava/lang/Exception; {:try_start_d .. :try_end_d} :catch_1
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 367
    if-eqz v5, :cond_7

    .line 368
    .line 369
    :try_start_e
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/graphics/ColorSpace$Named;

    .line 370
    .line 371
    .line 372
    move-result-object v3
    :try_end_e
    .catch Ljava/lang/Exception; {:try_start_e .. :try_end_e} :catch_0
    .catchall {:try_start_e .. :try_end_e} :catchall_7

    .line 373
    goto/16 :goto_4

    .line 374
    .line 375
    :cond_7
    :try_start_f
    invoke-static {v0, v14}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 376
    .line 377
    .line 378
    move-result v5
    :try_end_f
    .catch Ljava/lang/Exception; {:try_start_f .. :try_end_f} :catch_1
    .catchall {:try_start_f .. :try_end_f} :catchall_7

    .line 379
    if-eqz v5, :cond_8

    .line 380
    .line 381
    :try_start_10
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$2()Landroid/graphics/ColorSpace$Named;

    .line 382
    .line 383
    .line 384
    move-result-object v3
    :try_end_10
    .catch Ljava/lang/Exception; {:try_start_10 .. :try_end_10} :catch_0
    .catchall {:try_start_10 .. :try_end_10} :catchall_7

    .line 385
    goto/16 :goto_4

    .line 386
    .line 387
    :cond_8
    :try_start_11
    invoke-static {v0, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 388
    .line 389
    .line 390
    move-result v5
    :try_end_11
    .catch Ljava/lang/Exception; {:try_start_11 .. :try_end_11} :catch_1
    .catchall {:try_start_11 .. :try_end_11} :catchall_7

    .line 391
    if-eqz v5, :cond_9

    .line 392
    .line 393
    :try_start_12
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$3()Landroid/graphics/ColorSpace$Named;

    .line 394
    .line 395
    .line 396
    move-result-object v3
    :try_end_12
    .catch Ljava/lang/Exception; {:try_start_12 .. :try_end_12} :catch_0
    .catchall {:try_start_12 .. :try_end_12} :catchall_7

    .line 397
    goto/16 :goto_4

    .line 398
    .line 399
    :cond_9
    :try_start_13
    invoke-static {v0, v13}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 400
    .line 401
    .line 402
    move-result v5
    :try_end_13
    .catch Ljava/lang/Exception; {:try_start_13 .. :try_end_13} :catch_1
    .catchall {:try_start_13 .. :try_end_13} :catchall_7

    .line 403
    if-eqz v5, :cond_a

    .line 404
    .line 405
    :try_start_14
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$4()Landroid/graphics/ColorSpace$Named;

    .line 406
    .line 407
    .line 408
    move-result-object v3
    :try_end_14
    .catch Ljava/lang/Exception; {:try_start_14 .. :try_end_14} :catch_0
    .catchall {:try_start_14 .. :try_end_14} :catchall_7

    .line 409
    goto/16 :goto_4

    .line 410
    .line 411
    :cond_a
    :try_start_15
    invoke-static {v0, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 412
    .line 413
    .line 414
    move-result v5
    :try_end_15
    .catch Ljava/lang/Exception; {:try_start_15 .. :try_end_15} :catch_1
    .catchall {:try_start_15 .. :try_end_15} :catchall_7

    .line 415
    if-eqz v5, :cond_b

    .line 416
    .line 417
    :try_start_16
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$5()Landroid/graphics/ColorSpace$Named;

    .line 418
    .line 419
    .line 420
    move-result-object v3
    :try_end_16
    .catch Ljava/lang/Exception; {:try_start_16 .. :try_end_16} :catch_0
    .catchall {:try_start_16 .. :try_end_16} :catchall_7

    .line 421
    goto/16 :goto_4

    .line 422
    .line 423
    :cond_b
    :try_start_17
    invoke-static {v0, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 424
    .line 425
    .line 426
    move-result v3
    :try_end_17
    .catch Ljava/lang/Exception; {:try_start_17 .. :try_end_17} :catch_1
    .catchall {:try_start_17 .. :try_end_17} :catchall_7

    .line 427
    if-eqz v3, :cond_c

    .line 428
    .line 429
    :try_start_18
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$6()Landroid/graphics/ColorSpace$Named;

    .line 430
    .line 431
    .line 432
    move-result-object v3
    :try_end_18
    .catch Ljava/lang/Exception; {:try_start_18 .. :try_end_18} :catch_0
    .catchall {:try_start_18 .. :try_end_18} :catchall_7

    .line 433
    goto/16 :goto_4

    .line 434
    .line 435
    :cond_c
    :try_start_19
    invoke-static {v0, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 436
    .line 437
    .line 438
    move-result v3
    :try_end_19
    .catch Ljava/lang/Exception; {:try_start_19 .. :try_end_19} :catch_1
    .catchall {:try_start_19 .. :try_end_19} :catchall_7

    .line 439
    if-eqz v3, :cond_d

    .line 440
    .line 441
    :try_start_1a
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$8()Landroid/graphics/ColorSpace$Named;

    .line 442
    .line 443
    .line 444
    move-result-object v3
    :try_end_1a
    .catch Ljava/lang/Exception; {:try_start_1a .. :try_end_1a} :catch_0
    .catchall {:try_start_1a .. :try_end_1a} :catchall_7

    .line 445
    goto/16 :goto_4

    .line 446
    .line 447
    :cond_d
    :try_start_1b
    invoke-static {v0, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 448
    .line 449
    .line 450
    move-result v3
    :try_end_1b
    .catch Ljava/lang/Exception; {:try_start_1b .. :try_end_1b} :catch_1
    .catchall {:try_start_1b .. :try_end_1b} :catchall_7

    .line 451
    if-eqz v3, :cond_e

    .line 452
    .line 453
    :try_start_1c
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$9()Landroid/graphics/ColorSpace$Named;

    .line 454
    .line 455
    .line 456
    move-result-object v3
    :try_end_1c
    .catch Ljava/lang/Exception; {:try_start_1c .. :try_end_1c} :catch_0
    .catchall {:try_start_1c .. :try_end_1c} :catchall_7

    .line 457
    goto/16 :goto_4

    .line 458
    .line 459
    :cond_e
    :try_start_1d
    invoke-static {v0, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 460
    .line 461
    .line 462
    move-result v3
    :try_end_1d
    .catch Ljava/lang/Exception; {:try_start_1d .. :try_end_1d} :catch_1
    .catchall {:try_start_1d .. :try_end_1d} :catchall_7

    .line 463
    if-eqz v3, :cond_f

    .line 464
    .line 465
    :try_start_1e
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$10()Landroid/graphics/ColorSpace$Named;

    .line 466
    .line 467
    .line 468
    move-result-object v3
    :try_end_1e
    .catch Ljava/lang/Exception; {:try_start_1e .. :try_end_1e} :catch_0
    .catchall {:try_start_1e .. :try_end_1e} :catchall_7

    .line 469
    goto/16 :goto_4

    .line 470
    .line 471
    :cond_f
    :try_start_1f
    invoke-static {v0, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 472
    .line 473
    .line 474
    move-result v3
    :try_end_1f
    .catch Ljava/lang/Exception; {:try_start_1f .. :try_end_1f} :catch_1
    .catchall {:try_start_1f .. :try_end_1f} :catchall_7

    .line 475
    if-eqz v3, :cond_10

    .line 476
    .line 477
    :try_start_20
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$11()Landroid/graphics/ColorSpace$Named;

    .line 478
    .line 479
    .line 480
    move-result-object v3
    :try_end_20
    .catch Ljava/lang/Exception; {:try_start_20 .. :try_end_20} :catch_0
    .catchall {:try_start_20 .. :try_end_20} :catchall_7

    .line 481
    goto/16 :goto_4

    .line 482
    .line 483
    :cond_10
    :try_start_21
    invoke-static {v0, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 484
    .line 485
    .line 486
    move-result v3
    :try_end_21
    .catch Ljava/lang/Exception; {:try_start_21 .. :try_end_21} :catch_1
    .catchall {:try_start_21 .. :try_end_21} :catchall_7

    .line 487
    if-eqz v3, :cond_11

    .line 488
    .line 489
    :try_start_22
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/ColorSpace$Named;

    .line 490
    .line 491
    .line 492
    move-result-object v3
    :try_end_22
    .catch Ljava/lang/Exception; {:try_start_22 .. :try_end_22} :catch_0
    .catchall {:try_start_22 .. :try_end_22} :catchall_7

    .line 493
    goto :goto_4

    .line 494
    :cond_11
    :try_start_23
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 495
    .line 496
    .line 497
    move-result v1
    :try_end_23
    .catch Ljava/lang/Exception; {:try_start_23 .. :try_end_23} :catch_1
    .catchall {:try_start_23 .. :try_end_23} :catchall_7

    .line 498
    if-eqz v1, :cond_12

    .line 499
    .line 500
    :try_start_24
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$7()Landroid/graphics/ColorSpace$Named;

    .line 501
    .line 502
    .line 503
    move-result-object v3
    :try_end_24
    .catch Ljava/lang/Exception; {:try_start_24 .. :try_end_24} :catch_0
    .catchall {:try_start_24 .. :try_end_24} :catchall_7

    .line 504
    goto :goto_4

    .line 505
    :cond_12
    :try_start_25
    invoke-static {v0, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 506
    .line 507
    .line 508
    move-result v1
    :try_end_25
    .catch Ljava/lang/Exception; {:try_start_25 .. :try_end_25} :catch_1
    .catchall {:try_start_25 .. :try_end_25} :catchall_7

    .line 509
    if-eqz v1, :cond_13

    .line 510
    .line 511
    :try_start_26
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$12()Landroid/graphics/ColorSpace$Named;

    .line 512
    .line 513
    .line 514
    move-result-object v3
    :try_end_26
    .catch Ljava/lang/Exception; {:try_start_26 .. :try_end_26} :catch_0
    .catchall {:try_start_26 .. :try_end_26} :catchall_7

    .line 515
    goto :goto_4

    .line 516
    :cond_13
    move-object/from16 v1, v27

    .line 517
    .line 518
    :try_start_27
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 519
    .line 520
    .line 521
    move-result v1
    :try_end_27
    .catch Ljava/lang/Exception; {:try_start_27 .. :try_end_27} :catch_1
    .catchall {:try_start_27 .. :try_end_27} :catchall_7

    .line 522
    if-eqz v1, :cond_14

    .line 523
    .line 524
    :try_start_28
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$13()Landroid/graphics/ColorSpace$Named;

    .line 525
    .line 526
    .line 527
    move-result-object v3
    :try_end_28
    .catch Ljava/lang/Exception; {:try_start_28 .. :try_end_28} :catch_0
    .catchall {:try_start_28 .. :try_end_28} :catchall_7

    .line 528
    goto :goto_4

    .line 529
    :cond_14
    move-object/from16 v1, v28

    .line 530
    .line 531
    :try_start_29
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 532
    .line 533
    .line 534
    move-result v1
    :try_end_29
    .catch Ljava/lang/Exception; {:try_start_29 .. :try_end_29} :catch_1
    .catchall {:try_start_29 .. :try_end_29} :catchall_7

    .line 535
    if-eqz v1, :cond_15

    .line 536
    .line 537
    :try_start_2a
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$14()Landroid/graphics/ColorSpace$Named;

    .line 538
    .line 539
    .line 540
    move-result-object v3
    :try_end_2a
    .catch Ljava/lang/Exception; {:try_start_2a .. :try_end_2a} :catch_0
    .catchall {:try_start_2a .. :try_end_2a} :catchall_7

    .line 541
    goto :goto_4

    .line 542
    :cond_15
    move-object/from16 v1, v29

    .line 543
    .line 544
    :try_start_2b
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 545
    .line 546
    .line 547
    move-result v1
    :try_end_2b
    .catch Ljava/lang/Exception; {:try_start_2b .. :try_end_2b} :catch_1
    .catchall {:try_start_2b .. :try_end_2b} :catchall_7

    .line 548
    if-eqz v1, :cond_16

    .line 549
    .line 550
    :try_start_2c
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$15()Landroid/graphics/ColorSpace$Named;

    .line 551
    .line 552
    .line 553
    move-result-object v3
    :try_end_2c
    .catch Ljava/lang/Exception; {:try_start_2c .. :try_end_2c} :catch_0
    .catchall {:try_start_2c .. :try_end_2c} :catchall_7

    .line 554
    goto :goto_4

    .line 555
    :cond_16
    :try_start_2d
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 556
    .line 557
    const/16 v3, 0x22

    .line 558
    .line 559
    if-lt v1, v3, :cond_18

    .line 560
    .line 561
    move-object/from16 v1, v30

    .line 562
    .line 563
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 564
    .line 565
    .line 566
    move-result v1
    :try_end_2d
    .catch Ljava/lang/Exception; {:try_start_2d .. :try_end_2d} :catch_1
    .catchall {:try_start_2d .. :try_end_2d} :catchall_7

    .line 567
    if-eqz v1, :cond_17

    .line 568
    .line 569
    :try_start_2e
    invoke-static {}, Labq$$ExternalSyntheticApiModelOutline7;->m()Landroid/graphics/ColorSpace$Named;

    .line 570
    .line 571
    .line 572
    move-result-object v3
    :try_end_2e
    .catch Ljava/lang/Exception; {:try_start_2e .. :try_end_2e} :catch_0
    .catchall {:try_start_2e .. :try_end_2e} :catchall_7

    .line 573
    goto :goto_4

    .line 574
    :cond_17
    :try_start_2f
    invoke-static {v0, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 575
    .line 576
    .line 577
    move-result v1
    :try_end_2f
    .catch Ljava/lang/Exception; {:try_start_2f .. :try_end_2f} :catch_1
    .catchall {:try_start_2f .. :try_end_2f} :catchall_7

    .line 578
    if-eqz v1, :cond_18

    .line 579
    .line 580
    :try_start_30
    invoke-static {}, Labq$$ExternalSyntheticApiModelOutline7;->m$1()Landroid/graphics/ColorSpace$Named;

    .line 581
    .line 582
    .line 583
    move-result-object v3

    .line 584
    goto :goto_4

    .line 585
    :cond_18
    const/4 v3, 0x0

    .line 586
    :goto_4
    if-eqz v3, :cond_19

    .line 587
    .line 588
    move-object/from16 v1, v26

    .line 589
    .line 590
    invoke-static {v1, v3}, Labq$$ExternalSyntheticApiModelOutline7;->m(Landroid/hardware/camera2/params/SessionConfiguration;Landroid/graphics/ColorSpace$Named;)V
    :try_end_30
    .catch Ljava/lang/Exception; {:try_start_30 .. :try_end_30} :catch_0
    .catchall {:try_start_30 .. :try_end_30} :catchall_7

    .line 591
    .line 592
    .line 593
    move-object/from16 v2, v25

    .line 594
    .line 595
    goto :goto_6

    .line 596
    :catch_0
    move-exception v0

    .line 597
    move-object/from16 v3, p0

    .line 598
    .line 599
    move-object/from16 v2, v25

    .line 600
    .line 601
    goto/16 :goto_10

    .line 602
    .line 603
    :cond_19
    move-object/from16 v1, v26

    .line 604
    .line 605
    :try_start_31
    const-string v2, "Provided session color space "

    .line 606
    .line 607
    const-string v3, " is not supported"

    .line 608
    .line 609
    invoke-static {v0, v2, v3}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 610
    .line 611
    .line 612
    move-result-object v0
    :try_end_31
    .catch Ljava/lang/Exception; {:try_start_31 .. :try_end_31} :catch_1
    .catchall {:try_start_31 .. :try_end_31} :catchall_7

    .line 613
    move-object/from16 v2, v25

    .line 614
    .line 615
    :try_start_32
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 616
    .line 617
    .line 618
    goto :goto_6

    .line 619
    :catch_1
    move-exception v0

    .line 620
    move-object/from16 v2, v25

    .line 621
    .line 622
    goto/16 :goto_d

    .line 623
    .line 624
    :catch_2
    move-exception v0

    .line 625
    move-object v2, v9

    .line 626
    goto/16 :goto_d

    .line 627
    .line 628
    :catch_3
    move-exception v0

    .line 629
    goto :goto_5

    .line 630
    :catch_4
    move-exception v0

    .line 631
    move-object/from16 v23, v4

    .line 632
    .line 633
    :goto_5
    move-object v2, v9

    .line 634
    goto/16 :goto_c

    .line 635
    .line 636
    :catchall_1
    move-exception v0

    .line 637
    goto/16 :goto_e

    .line 638
    .line 639
    :catch_5
    move-exception v0

    .line 640
    move-object/from16 v23, v4

    .line 641
    .line 642
    goto/16 :goto_b

    .line 643
    .line 644
    :catch_6
    move-exception v0

    .line 645
    goto/16 :goto_a

    .line 646
    .line 647
    :cond_1a
    move-object v1, v2

    .line 648
    move-object/from16 v20, v3

    .line 649
    .line 650
    move-object/from16 v23, v4

    .line 651
    .line 652
    move-object/from16 v21, v8

    .line 653
    .line 654
    move-object v2, v9

    .line 655
    move-object/from16 v22, v10

    .line 656
    .line 657
    move-object/from16 v24, v12

    .line 658
    .line 659
    if-eqz v0, :cond_1b

    .line 660
    .line 661
    const-string v3, "Failed to set session color space to "

    .line 662
    .line 663
    const-string v4, ", at least API level 34 is required"

    .line 664
    .line 665
    invoke-static {v0, v3, v4}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 666
    .line 667
    .line 668
    move-result-object v0

    .line 669
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 670
    .line 671
    .line 672
    :cond_1b
    :goto_6
    const-string v0, "createCaptureRequest"
    :try_end_32
    .catch Ljava/lang/Exception; {:try_start_32 .. :try_end_32} :catch_8
    .catchall {:try_start_32 .. :try_end_32} :catchall_7

    .line 673
    .line 674
    :try_start_33
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_33
    .catchall {:try_start_33 .. :try_end_33} :catchall_4

    .line 675
    .line 676
    .line 677
    move-object/from16 v3, p0

    .line 678
    .line 679
    :try_start_34
    iget-object v0, v3, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 680
    .line 681
    move-object/from16 v7, p1

    .line 682
    .line 683
    iget v4, v7, Lafw;->f:I

    .line 684
    .line 685
    invoke-virtual {v0, v4}, Landroid/hardware/camera2/CameraDevice;->createCaptureRequest(I)Landroid/hardware/camera2/CaptureRequest$Builder;

    .line 686
    .line 687
    .line 688
    move-result-object v0
    :try_end_34
    .catchall {:try_start_34 .. :try_end_34} :catchall_3

    .line 689
    :try_start_35
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 690
    .line 691
    .line 692
    const-string v4, "trace(...)"

    .line 693
    .line 694
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 695
    .line 696
    .line 697
    iget-object v4, v3, Labq;->b:Lzk;

    .line 698
    .line 699
    invoke-interface {v4}, Lzk;->g()Ljava/util/Set;

    .line 700
    .line 701
    .line 702
    move-result-object v4

    .line 703
    new-instance v5, Ljava/util/ArrayList;

    .line 704
    .line 705
    const/16 v6, 0xa

    .line 706
    .line 707
    invoke-static {v4, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 708
    .line 709
    .line 710
    move-result v6

    .line 711
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 712
    .line 713
    .line 714
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 715
    .line 716
    .line 717
    move-result-object v4

    .line 718
    :goto_7
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 719
    .line 720
    .line 721
    move-result v6

    .line 722
    if-eqz v6, :cond_1c

    .line 723
    .line 724
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 725
    .line 726
    .line 727
    move-result-object v6

    .line 728
    check-cast v6, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 729
    .line 730
    invoke-virtual {v6}, Landroid/hardware/camera2/CaptureRequest$Key;->getName()Ljava/lang/String;

    .line 731
    .line 732
    .line 733
    move-result-object v6

    .line 734
    invoke-interface {v5, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 735
    .line 736
    .line 737
    goto :goto_7

    .line 738
    :cond_1c
    iget-object v4, v7, Lafw;->g:Ljava/util/Map;

    .line 739
    .line 740
    invoke-interface {v4}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 741
    .line 742
    .line 743
    move-result-object v4

    .line 744
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 745
    .line 746
    .line 747
    move-result-object v4

    .line 748
    :goto_8
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 749
    .line 750
    .line 751
    move-result v6

    .line 752
    if-eqz v6, :cond_1e

    .line 753
    .line 754
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 755
    .line 756
    .line 757
    move-result-object v6

    .line 758
    check-cast v6, Ljava/util/Map$Entry;

    .line 759
    .line 760
    invoke-interface {v6}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 761
    .line 762
    .line 763
    move-result-object v7

    .line 764
    invoke-interface {v6}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 765
    .line 766
    .line 767
    move-result-object v6

    .line 768
    instance-of v8, v7, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 769
    .line 770
    if-eqz v8, :cond_1d

    .line 771
    .line 772
    move-object v8, v7

    .line 773
    check-cast v8, Landroid/hardware/camera2/CaptureRequest$Key;

    .line 774
    .line 775
    invoke-virtual {v8}, Landroid/hardware/camera2/CaptureRequest$Key;->getName()Ljava/lang/String;

    .line 776
    .line 777
    .line 778
    move-result-object v8

    .line 779
    invoke-interface {v5, v8}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 780
    .line 781
    .line 782
    move-result v8

    .line 783
    if-eqz v8, :cond_1d

    .line 784
    .line 785
    invoke-static {v0, v7, v6}, Ljz;->N(Landroid/hardware/camera2/CaptureRequest$Builder;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 786
    .line 787
    .line 788
    :cond_1d
    goto :goto_8

    .line 789
    :cond_1e
    invoke-virtual {v0}, Landroid/hardware/camera2/CaptureRequest$Builder;->build()Landroid/hardware/camera2/CaptureRequest;

    .line 790
    .line 791
    .line 792
    move-result-object v0

    .line 793
    const-string v4, "build(...)"

    .line 794
    .line 795
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 796
    .line 797
    .line 798
    invoke-static {v1, v0}, Lagq;->p(Landroid/hardware/camera2/params/SessionConfiguration;Landroid/hardware/camera2/CaptureRequest;)V

    .line 799
    .line 800
    .line 801
    const-string v0, "Api28Compat.createCaptureSession"
    :try_end_35
    .catch Ljava/lang/Exception; {:try_start_35 .. :try_end_35} :catch_7
    .catchall {:try_start_35 .. :try_end_35} :catchall_7

    .line 802
    .line 803
    :try_start_36
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 804
    .line 805
    .line 806
    iget-object v0, v3, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 807
    .line 808
    const-string v4, "cameraDevice"

    .line 809
    .line 810
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 811
    .line 812
    .line 813
    invoke-static {v0, v1}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/CameraDevice;Landroid/hardware/camera2/params/SessionConfiguration;)V
    :try_end_36
    .catchall {:try_start_36 .. :try_end_36} :catchall_2

    .line 814
    .line 815
    .line 816
    :try_start_37
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 817
    .line 818
    .line 819
    sget-object v0, Lactx;->a:Lactx;

    .line 820
    .line 821
    goto/16 :goto_12

    .line 822
    .line 823
    :catchall_2
    move-exception v0

    .line 824
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 825
    .line 826
    .line 827
    throw v0

    .line 828
    :catchall_3
    move-exception v0

    .line 829
    goto :goto_9

    .line 830
    :catchall_4
    move-exception v0

    .line 831
    move-object/from16 v3, p0

    .line 832
    .line 833
    :goto_9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 834
    .line 835
    .line 836
    throw v0
    :try_end_37
    .catch Ljava/lang/Exception; {:try_start_37 .. :try_end_37} :catch_7
    .catchall {:try_start_37 .. :try_end_37} :catchall_7

    .line 837
    :catch_7
    move-exception v0

    .line 838
    goto :goto_10

    .line 839
    :catch_8
    move-exception v0

    .line 840
    goto :goto_d

    .line 841
    :catch_9
    move-exception v0

    .line 842
    move-object/from16 v20, v3

    .line 843
    .line 844
    :goto_a
    move-object/from16 v23, v4

    .line 845
    .line 846
    move-object/from16 v21, v8

    .line 847
    .line 848
    :goto_b
    move-object v2, v9

    .line 849
    move-object/from16 v22, v10

    .line 850
    .line 851
    :goto_c
    move-object/from16 v24, v12

    .line 852
    .line 853
    :goto_d
    move-object/from16 v3, p0

    .line 854
    .line 855
    goto :goto_10

    .line 856
    :catchall_5
    move-exception v0

    .line 857
    move-object/from16 v21, v8

    .line 858
    .line 859
    :goto_e
    move-object/from16 v22, v10

    .line 860
    .line 861
    goto/16 :goto_14

    .line 862
    .line 863
    :catch_a
    move-exception v0

    .line 864
    move-object/from16 v20, v3

    .line 865
    .line 866
    move-object/from16 v23, v4

    .line 867
    .line 868
    move-object/from16 v21, v8

    .line 869
    .line 870
    move-object v2, v9

    .line 871
    move-object/from16 v22, v10

    .line 872
    .line 873
    move-object/from16 v24, v12

    .line 874
    .line 875
    goto :goto_f

    .line 876
    :catchall_6
    move-exception v0

    .line 877
    move-object/from16 v21, v8

    .line 878
    .line 879
    move-object/from16 v22, v10

    .line 880
    .line 881
    move-wide/from16 v18, v13

    .line 882
    .line 883
    goto/16 :goto_14

    .line 884
    .line 885
    :catch_b
    move-exception v0

    .line 886
    move-object/from16 v20, v3

    .line 887
    .line 888
    move-object/from16 v23, v4

    .line 889
    .line 890
    move-object/from16 v21, v8

    .line 891
    .line 892
    move-object v2, v9

    .line 893
    move-object/from16 v22, v10

    .line 894
    .line 895
    move-object/from16 v24, v12

    .line 896
    .line 897
    move-wide/from16 v18, v13

    .line 898
    .line 899
    :goto_f
    move-object v3, v1

    .line 900
    :goto_10
    :try_start_38
    instance-of v1, v0, Landroid/hardware/camera2/CameraAccessException;

    .line 901
    .line 902
    if-eqz v1, :cond_1f

    .line 903
    .line 904
    const-string v1, "Failed to execute call: Camera encountered an error: "

    .line 905
    .line 906
    invoke-static {v0, v1}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 907
    .line 908
    .line 909
    move-result-object v1

    .line 910
    invoke-static {v2, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 911
    .line 912
    .line 913
    check-cast v0, Landroid/hardware/camera2/CameraAccessException;

    .line 914
    .line 915
    invoke-static {v0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 916
    .line 917
    .line 918
    move-result v0

    .line 919
    move-object/from16 v4, v23

    .line 920
    .line 921
    move-object/from16 v1, v24

    .line 922
    .line 923
    const/4 v6, 0x1

    .line 924
    invoke-virtual {v4, v1, v0, v6}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 925
    .line 926
    .line 927
    goto :goto_11

    .line 928
    :cond_1f
    move-object/from16 v4, v23

    .line 929
    .line 930
    move-object/from16 v1, v24

    .line 931
    .line 932
    instance-of v5, v0, Ljava/lang/IllegalArgumentException;

    .line 933
    .line 934
    if-nez v5, :cond_20

    .line 935
    .line 936
    instance-of v5, v0, Ljava/lang/SecurityException;

    .line 937
    .line 938
    if-nez v5, :cond_20

    .line 939
    .line 940
    instance-of v5, v0, Ljava/lang/UnsupportedOperationException;

    .line 941
    .line 942
    if-nez v5, :cond_20

    .line 943
    .line 944
    instance-of v5, v0, Ljava/lang/NullPointerException;

    .line 945
    .line 946
    if-nez v5, :cond_20

    .line 947
    .line 948
    instance-of v1, v0, Ljava/lang/IllegalStateException;

    .line 949
    .line 950
    if-nez v1, :cond_21

    .line 951
    .line 952
    throw v0

    .line 953
    :cond_20
    const-string v5, "Failed to execute call: Unexpected exception: "

    .line 954
    .line 955
    invoke-static {v0, v5}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 956
    .line 957
    .line 958
    move-result-object v0

    .line 959
    invoke-static {v2, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 960
    .line 961
    .line 962
    const/16 v0, 0x9

    .line 963
    .line 964
    const/4 v5, 0x0

    .line 965
    invoke-virtual {v4, v1, v0, v5}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_38
    .catchall {:try_start_38 .. :try_end_38} :catchall_7

    .line 966
    .line 967
    .line 968
    :cond_21
    :goto_11
    const/4 v0, 0x0

    .line 969
    :goto_12
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 970
    .line 971
    .line 972
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 973
    .line 974
    .line 975
    move-result-wide v4

    .line 976
    sget v1, Ladba;->b:I

    .line 977
    .line 978
    sub-long v4, v4, v18

    .line 979
    .line 980
    sget-object v1, Ladbc;->a:Ladbc;

    .line 981
    .line 982
    invoke-static {v4, v5, v1}, Lacyo;->N(JLadbc;)J

    .line 983
    .line 984
    .line 985
    move-result-wide v4

    .line 986
    sget-object v1, Ladbc;->c:Ladbc;

    .line 987
    .line 988
    invoke-static {v4, v5, v1}, Ladba;->a(JLadbc;)D

    .line 989
    .line 990
    .line 991
    move-result-wide v4

    .line 992
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 993
    .line 994
    .line 995
    move-result-object v1

    .line 996
    const/4 v6, 0x1

    .line 997
    new-array v4, v6, [Ljava/lang/Object;

    .line 998
    .line 999
    const/16 v16, 0x0

    .line 1000
    .line 1001
    aput-object v1, v4, v16

    .line 1002
    .line 1003
    invoke-static {v4, v6}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 1004
    .line 1005
    .line 1006
    move-result-object v1

    .line 1007
    move-object/from16 v4, v22

    .line 1008
    .line 1009
    const/4 v5, 0x0

    .line 1010
    invoke-static {v5, v4, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1011
    .line 1012
    .line 1013
    move-result-object v1

    .line 1014
    move-object/from16 v5, v21

    .line 1015
    .line 1016
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1017
    .line 1018
    .line 1019
    if-nez v0, :cond_22

    .line 1020
    .line 1021
    iget-object v1, v3, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 1022
    .line 1023
    new-instance v4, Ljava/lang/StringBuilder;

    .line 1024
    .line 1025
    const-string v5, "Failed to create capture session from "

    .line 1026
    .line 1027
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 1028
    .line 1029
    .line 1030
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 1031
    .line 1032
    .line 1033
    const-string v1, ". Finalizing previous session"

    .line 1034
    .line 1035
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 1036
    .line 1037
    .line 1038
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1039
    .line 1040
    .line 1041
    move-result-object v1

    .line 1042
    invoke-static {v2, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 1043
    .line 1044
    .line 1045
    if-eqz v20, :cond_22

    .line 1046
    .line 1047
    move-object/from16 v1, v20

    .line 1048
    .line 1049
    invoke-direct {v3, v1}, Labq;->p(Lafx;)V

    .line 1050
    .line 1051
    .line 1052
    :cond_22
    if-eqz v0, :cond_23

    .line 1053
    .line 1054
    const/4 v11, 0x1

    .line 1055
    goto :goto_13

    .line 1056
    :cond_23
    const/4 v11, 0x0

    .line 1057
    :goto_13
    return v11

    .line 1058
    :catchall_7
    move-exception v0

    .line 1059
    :goto_14
    move-object/from16 v5, v21

    .line 1060
    .line 1061
    move-object/from16 v4, v22

    .line 1062
    .line 1063
    goto :goto_15

    .line 1064
    :catchall_8
    move-exception v0

    .line 1065
    move-object v5, v8

    .line 1066
    move-object v4, v10

    .line 1067
    move-wide/from16 v18, v13

    .line 1068
    .line 1069
    :goto_15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 1070
    .line 1071
    .line 1072
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 1073
    .line 1074
    .line 1075
    move-result-wide v1

    .line 1076
    sget v3, Ladba;->b:I

    .line 1077
    .line 1078
    sub-long v1, v1, v18

    .line 1079
    .line 1080
    sget-object v3, Ladbc;->a:Ladbc;

    .line 1081
    .line 1082
    invoke-static {v1, v2, v3}, Lacyo;->N(JLadbc;)J

    .line 1083
    .line 1084
    .line 1085
    move-result-wide v1

    .line 1086
    sget-object v3, Ladbc;->c:Ladbc;

    .line 1087
    .line 1088
    invoke-static {v1, v2, v3}, Ladba;->a(JLadbc;)D

    .line 1089
    .line 1090
    .line 1091
    move-result-wide v1

    .line 1092
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 1093
    .line 1094
    .line 1095
    move-result-object v1

    .line 1096
    const/4 v6, 0x1

    .line 1097
    new-array v2, v6, [Ljava/lang/Object;

    .line 1098
    .line 1099
    const/16 v16, 0x0

    .line 1100
    .line 1101
    aput-object v1, v2, v16

    .line 1102
    .line 1103
    invoke-static {v2, v6}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 1104
    .line 1105
    .line 1106
    move-result-object v1

    .line 1107
    const/4 v13, 0x0

    .line 1108
    invoke-static {v13, v4, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 1109
    .line 1110
    .line 1111
    move-result-object v1

    .line 1112
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1113
    .line 1114
    .line 1115
    throw v0
.end method

.method public final h(Ljava/util/List;Laei;)Z
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    const-string v8, "format(...)"

    .line 6
    .line 7
    const-string v9, "CXCP"

    .line 8
    .line 9
    const-string v0, "outputs"

    .line 10
    .line 11
    invoke-static {v7, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    move-object/from16 v2, p2

    .line 15
    .line 16
    invoke-direct {v1, v2}, Labq;->n(Lafx;)Lactk;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    iget-object v3, v0, Lactk;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v3, Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    iget-object v0, v0, Lactk;->b:Ljava/lang/Object;

    .line 29
    .line 30
    move-object v4, v0

    .line 31
    check-cast v4, Lafx;

    .line 32
    .line 33
    const-string v10, "%.3f ms"

    .line 34
    .line 35
    if-eqz v3, :cond_5

    .line 36
    .line 37
    if-eqz v4, :cond_0

    .line 38
    .line 39
    invoke-direct {v1, v4}, Labq;->o(Lafx;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    iget-object v12, v1, Labq;->a:Ljava/lang/String;

    .line 43
    .line 44
    const-string v0, "CXCP#createCaptureSession-"

    .line 45
    .line 46
    invoke-static {v12}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 55
    .line 56
    .line 57
    move-result-wide v13

    .line 58
    const/4 v3, 0x1

    .line 59
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 60
    .line 61
    .line 62
    move v5, v3

    .line 63
    move-object v3, v4

    .line 64
    :try_start_1
    iget-object v4, v1, Labq;->h:Laxn;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 65
    .line 66
    :try_start_2
    iget-object v0, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 67
    .line 68
    move-object v6, v0

    .line 69
    new-instance v0, Laca;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 70
    .line 71
    move/from16 v16, v5

    .line 72
    .line 73
    :try_start_3
    iget-object v5, v1, Labq;->f:Lte;

    .line 74
    .line 75
    iget-object v15, v1, Labq;->g:Lzpm;

    .line 76
    .line 77
    move-object/from16 v17, v6

    .line 78
    .line 79
    invoke-virtual {v15}, Lzpm;->b()Landroid/os/Handler;

    .line 80
    .line 81
    .line 82
    move-result-object v6
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 83
    move-wide/from16 v19, v13

    .line 84
    .line 85
    move/from16 v13, v16

    .line 86
    .line 87
    move-object/from16 v11, v17

    .line 88
    .line 89
    :try_start_4
    invoke-direct/range {v0 .. v6}, Laca;-><init>(Laek;Laei;Lafx;Laxn;Lte;Landroid/os/Handler;)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v15}, Lzpm;->b()Landroid/os/Handler;

    .line 93
    .line 94
    .line 95
    move-result-object v2

    .line 96
    invoke-virtual {v11, v7, v0, v2}, Landroid/hardware/camera2/CameraDevice;->createCaptureSession(Ljava/util/List;Landroid/hardware/camera2/CameraCaptureSession$StateCallback;Landroid/os/Handler;)V

    .line 97
    .line 98
    .line 99
    sget-object v0, Lactx;->a:Lactx;
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 100
    .line 101
    goto :goto_2

    .line 102
    :catch_0
    move-exception v0

    .line 103
    goto :goto_0

    .line 104
    :catchall_0
    move-exception v0

    .line 105
    move-wide/from16 v19, v13

    .line 106
    .line 107
    move/from16 v13, v16

    .line 108
    .line 109
    goto/16 :goto_4

    .line 110
    .line 111
    :catch_1
    move-exception v0

    .line 112
    move-wide/from16 v19, v13

    .line 113
    .line 114
    move/from16 v13, v16

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :catch_2
    move-exception v0

    .line 118
    move-wide/from16 v19, v13

    .line 119
    .line 120
    move v13, v5

    .line 121
    :goto_0
    :try_start_5
    instance-of v2, v0, Landroid/hardware/camera2/CameraAccessException;

    .line 122
    .line 123
    if-eqz v2, :cond_1

    .line 124
    .line 125
    const-string v2, "Failed to execute call: Camera encountered an error: "

    .line 126
    .line 127
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    invoke-static {v9, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 132
    .line 133
    .line 134
    check-cast v0, Landroid/hardware/camera2/CameraAccessException;

    .line 135
    .line 136
    invoke-static {v0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    invoke-virtual {v4, v12, v0, v13}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 141
    .line 142
    .line 143
    goto :goto_1

    .line 144
    :cond_1
    instance-of v2, v0, Ljava/lang/IllegalArgumentException;

    .line 145
    .line 146
    if-nez v2, :cond_2

    .line 147
    .line 148
    instance-of v2, v0, Ljava/lang/SecurityException;

    .line 149
    .line 150
    if-nez v2, :cond_2

    .line 151
    .line 152
    instance-of v2, v0, Ljava/lang/UnsupportedOperationException;

    .line 153
    .line 154
    if-nez v2, :cond_2

    .line 155
    .line 156
    instance-of v2, v0, Ljava/lang/NullPointerException;

    .line 157
    .line 158
    if-nez v2, :cond_2

    .line 159
    .line 160
    instance-of v2, v0, Ljava/lang/IllegalStateException;

    .line 161
    .line 162
    if-nez v2, :cond_3

    .line 163
    .line 164
    throw v0

    .line 165
    :cond_2
    const-string v2, "Failed to execute call: Unexpected exception: "

    .line 166
    .line 167
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    invoke-static {v9, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 172
    .line 173
    .line 174
    const/16 v0, 0x9

    .line 175
    .line 176
    const/4 v2, 0x0

    .line 177
    invoke-virtual {v4, v12, v0, v2}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 178
    .line 179
    .line 180
    :cond_3
    :goto_1
    const/4 v0, 0x0

    .line 181
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 182
    .line 183
    .line 184
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 185
    .line 186
    .line 187
    move-result-wide v4

    .line 188
    sget v2, Ladba;->b:I

    .line 189
    .line 190
    sub-long v4, v4, v19

    .line 191
    .line 192
    sget-object v2, Ladbc;->a:Ladbc;

    .line 193
    .line 194
    invoke-static {v4, v5, v2}, Lacyo;->N(JLadbc;)J

    .line 195
    .line 196
    .line 197
    move-result-wide v4

    .line 198
    sget-object v2, Ladbc;->c:Ladbc;

    .line 199
    .line 200
    invoke-static {v4, v5, v2}, Ladba;->a(JLadbc;)D

    .line 201
    .line 202
    .line 203
    move-result-wide v4

    .line 204
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 205
    .line 206
    .line 207
    move-result-object v2

    .line 208
    new-array v4, v13, [Ljava/lang/Object;

    .line 209
    .line 210
    const/16 v18, 0x0

    .line 211
    .line 212
    aput-object v2, v4, v18

    .line 213
    .line 214
    invoke-static {v4, v13}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    const/4 v4, 0x0

    .line 219
    invoke-static {v4, v10, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    invoke-static {v2, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    if-nez v0, :cond_4

    .line 227
    .line 228
    iget-object v2, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 229
    .line 230
    new-instance v4, Ljava/lang/StringBuilder;

    .line 231
    .line 232
    const-string v5, "Failed to create capture session from "

    .line 233
    .line 234
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 238
    .line 239
    .line 240
    const-string v2, ". Finalizing previous session"

    .line 241
    .line 242
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 243
    .line 244
    .line 245
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 246
    .line 247
    .line 248
    move-result-object v2

    .line 249
    invoke-static {v9, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 250
    .line 251
    .line 252
    if-eqz v3, :cond_4

    .line 253
    .line 254
    invoke-direct {v1, v3}, Labq;->p(Lafx;)V

    .line 255
    .line 256
    .line 257
    :cond_4
    if-eqz v0, :cond_5

    .line 258
    .line 259
    move v11, v13

    .line 260
    goto :goto_3

    .line 261
    :cond_5
    const/4 v11, 0x0

    .line 262
    :goto_3
    return v11

    .line 263
    :catchall_1
    move-exception v0

    .line 264
    goto :goto_4

    .line 265
    :catchall_2
    move-exception v0

    .line 266
    move-wide/from16 v19, v13

    .line 267
    .line 268
    move v13, v5

    .line 269
    goto :goto_4

    .line 270
    :catchall_3
    move-exception v0

    .line 271
    move-wide/from16 v19, v13

    .line 272
    .line 273
    move v13, v3

    .line 274
    :goto_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 275
    .line 276
    .line 277
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 278
    .line 279
    .line 280
    move-result-wide v1

    .line 281
    sget v3, Ladba;->b:I

    .line 282
    .line 283
    sub-long v1, v1, v19

    .line 284
    .line 285
    sget-object v3, Ladbc;->a:Ladbc;

    .line 286
    .line 287
    invoke-static {v1, v2, v3}, Lacyo;->N(JLadbc;)J

    .line 288
    .line 289
    .line 290
    move-result-wide v1

    .line 291
    sget-object v3, Ladbc;->c:Ladbc;

    .line 292
    .line 293
    invoke-static {v1, v2, v3}, Ladba;->a(JLadbc;)D

    .line 294
    .line 295
    .line 296
    move-result-wide v1

    .line 297
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    new-array v2, v13, [Ljava/lang/Object;

    .line 302
    .line 303
    const/16 v18, 0x0

    .line 304
    .line 305
    aput-object v1, v2, v18

    .line 306
    .line 307
    invoke-static {v2, v13}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 308
    .line 309
    .line 310
    move-result-object v1

    .line 311
    const/4 v4, 0x0

    .line 312
    invoke-static {v4, v10, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object v1

    .line 316
    invoke-static {v1, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    throw v0
.end method

.method public final i(Ljava/util/List;Laei;)Z
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v7, "format(...)"

    .line 4
    .line 5
    const-string v8, "CXCP"

    .line 6
    .line 7
    move-object/from16 v2, p2

    .line 8
    .line 9
    invoke-direct {v1, v2}, Labq;->n(Lafx;)Lactk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v3, v0, Lactk;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v3, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    iget-object v0, v0, Lactk;->b:Ljava/lang/Object;

    .line 22
    .line 23
    move-object v4, v0

    .line 24
    check-cast v4, Lafx;

    .line 25
    .line 26
    const-string v9, "%.3f ms"

    .line 27
    .line 28
    if-eqz v3, :cond_6

    .line 29
    .line 30
    if-eqz v4, :cond_0

    .line 31
    .line 32
    invoke-direct {v1, v4}, Labq;->o(Lafx;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object v11, v1, Labq;->a:Ljava/lang/String;

    .line 36
    .line 37
    const-string v0, "CXCP#createCaptureSessionByOutputConfigurations-"

    .line 38
    .line 39
    invoke-static {v11}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 48
    .line 49
    .line 50
    move-result-wide v12

    .line 51
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    move-object v3, v4

    .line 55
    iget-object v4, v1, Labq;->h:Laxn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 56
    .line 57
    :try_start_1
    iget-object v0, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 58
    .line 59
    new-instance v5, Ljava/util/ArrayList;

    .line 60
    .line 61
    const/16 v6, 0xa

    .line 62
    .line 63
    move-object/from16 v14, p1

    .line 64
    .line 65
    invoke-static {v14, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 66
    .line 67
    .line 68
    move-result v6

    .line 69
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 70
    .line 71
    .line 72
    invoke-interface {v14}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 73
    .line 74
    .line 75
    move-result-object v6

    .line 76
    :goto_0
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 77
    .line 78
    .line 79
    move-result v14

    .line 80
    if-eqz v14, :cond_1

    .line 81
    .line 82
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v14

    .line 86
    check-cast v14, Lach;

    .line 87
    .line 88
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Ljava/lang/Class;

    .line 89
    .line 90
    .line 91
    move-result-object v10

    .line 92
    invoke-interface {v14, v10}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object v10

    .line 96
    invoke-interface {v5, v10}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 97
    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_1
    move-object v6, v0

    .line 101
    new-instance v0, Laca;

    .line 102
    .line 103
    move-object v10, v5

    .line 104
    iget-object v5, v1, Labq;->f:Lte;

    .line 105
    .line 106
    iget-object v14, v1, Labq;->g:Lzpm;

    .line 107
    .line 108
    move-object/from16 v17, v6

    .line 109
    .line 110
    invoke-virtual {v14}, Lzpm;->b()Landroid/os/Handler;

    .line 111
    .line 112
    .line 113
    move-result-object v6

    .line 114
    move-object v15, v10

    .line 115
    move-object/from16 v10, v17

    .line 116
    .line 117
    invoke-direct/range {v0 .. v6}, Laca;-><init>(Laek;Laei;Lafx;Laxn;Lte;Landroid/os/Handler;)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {v14}, Lzpm;->b()Landroid/os/Handler;

    .line 121
    .line 122
    .line 123
    move-result-object v2

    .line 124
    invoke-static {v10, v15, v0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/camera2/CameraDevice;Ljava/util/List;Landroid/hardware/camera2/CameraCaptureSession$StateCallback;Landroid/os/Handler;)V

    .line 125
    .line 126
    .line 127
    sget-object v0, Lactx;->a:Lactx;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :catch_0
    move-exception v0

    .line 131
    :try_start_2
    instance-of v2, v0, Landroid/hardware/camera2/CameraAccessException;

    .line 132
    .line 133
    if-eqz v2, :cond_2

    .line 134
    .line 135
    const-string v2, "Failed to execute call: Camera encountered an error: "

    .line 136
    .line 137
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    invoke-static {v8, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 142
    .line 143
    .line 144
    check-cast v0, Landroid/hardware/camera2/CameraAccessException;

    .line 145
    .line 146
    invoke-static {v0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 147
    .line 148
    .line 149
    move-result v0

    .line 150
    const/4 v2, 0x1

    .line 151
    invoke-virtual {v4, v11, v0, v2}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_2
    instance-of v2, v0, Ljava/lang/IllegalArgumentException;

    .line 156
    .line 157
    if-nez v2, :cond_3

    .line 158
    .line 159
    instance-of v2, v0, Ljava/lang/SecurityException;

    .line 160
    .line 161
    if-nez v2, :cond_3

    .line 162
    .line 163
    instance-of v2, v0, Ljava/lang/UnsupportedOperationException;

    .line 164
    .line 165
    if-nez v2, :cond_3

    .line 166
    .line 167
    instance-of v2, v0, Ljava/lang/NullPointerException;

    .line 168
    .line 169
    if-nez v2, :cond_3

    .line 170
    .line 171
    instance-of v2, v0, Ljava/lang/IllegalStateException;

    .line 172
    .line 173
    if-nez v2, :cond_4

    .line 174
    .line 175
    throw v0

    .line 176
    :cond_3
    const-string v2, "Failed to execute call: Unexpected exception: "

    .line 177
    .line 178
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    invoke-static {v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 183
    .line 184
    .line 185
    const/16 v0, 0x9

    .line 186
    .line 187
    const/4 v2, 0x0

    .line 188
    invoke-virtual {v4, v11, v0, v2}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 189
    .line 190
    .line 191
    :cond_4
    :goto_1
    const/4 v0, 0x0

    .line 192
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 193
    .line 194
    .line 195
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 196
    .line 197
    .line 198
    move-result-wide v4

    .line 199
    sget v2, Ladba;->b:I

    .line 200
    .line 201
    sub-long/2addr v4, v12

    .line 202
    sget-object v2, Ladbc;->a:Ladbc;

    .line 203
    .line 204
    invoke-static {v4, v5, v2}, Lacyo;->N(JLadbc;)J

    .line 205
    .line 206
    .line 207
    move-result-wide v4

    .line 208
    sget-object v2, Ladbc;->c:Ladbc;

    .line 209
    .line 210
    invoke-static {v4, v5, v2}, Ladba;->a(JLadbc;)D

    .line 211
    .line 212
    .line 213
    move-result-wide v4

    .line 214
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    const/4 v4, 0x1

    .line 219
    new-array v5, v4, [Ljava/lang/Object;

    .line 220
    .line 221
    const/16 v16, 0x0

    .line 222
    .line 223
    aput-object v2, v5, v16

    .line 224
    .line 225
    invoke-static {v5, v4}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v2

    .line 229
    const/4 v4, 0x0

    .line 230
    invoke-static {v4, v9, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v2

    .line 234
    invoke-static {v2, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    if-nez v0, :cond_5

    .line 238
    .line 239
    iget-object v2, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 240
    .line 241
    new-instance v4, Ljava/lang/StringBuilder;

    .line 242
    .line 243
    const-string v5, "Failed to create capture session from "

    .line 244
    .line 245
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 249
    .line 250
    .line 251
    const-string v2, ". Finalizing previous session"

    .line 252
    .line 253
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v2

    .line 260
    invoke-static {v8, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 261
    .line 262
    .line 263
    if-eqz v3, :cond_5

    .line 264
    .line 265
    invoke-direct {v1, v3}, Labq;->p(Lafx;)V

    .line 266
    .line 267
    .line 268
    :cond_5
    if-eqz v0, :cond_6

    .line 269
    .line 270
    const/4 v10, 0x1

    .line 271
    goto :goto_3

    .line 272
    :cond_6
    const/4 v10, 0x0

    .line 273
    :goto_3
    return v10

    .line 274
    :catchall_0
    move-exception v0

    .line 275
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 276
    .line 277
    .line 278
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 279
    .line 280
    .line 281
    move-result-wide v1

    .line 282
    sget v3, Ladba;->b:I

    .line 283
    .line 284
    sub-long/2addr v1, v12

    .line 285
    sget-object v3, Ladbc;->a:Ladbc;

    .line 286
    .line 287
    invoke-static {v1, v2, v3}, Lacyo;->N(JLadbc;)J

    .line 288
    .line 289
    .line 290
    move-result-wide v1

    .line 291
    sget-object v3, Ladbc;->c:Ladbc;

    .line 292
    .line 293
    invoke-static {v1, v2, v3}, Ladba;->a(JLadbc;)D

    .line 294
    .line 295
    .line 296
    move-result-wide v1

    .line 297
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    const/4 v2, 0x1

    .line 302
    new-array v3, v2, [Ljava/lang/Object;

    .line 303
    .line 304
    const/16 v16, 0x0

    .line 305
    .line 306
    aput-object v1, v3, v16

    .line 307
    .line 308
    invoke-static {v3, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    const/4 v4, 0x0

    .line 313
    invoke-static {v4, v9, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    invoke-static {v1, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    throw v0
.end method

.method public final j(Ljava/util/List;Laei;)Z
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v7, "format(...)"

    .line 4
    .line 5
    const-string v8, "CXCP"

    .line 6
    .line 7
    move-object/from16 v2, p2

    .line 8
    .line 9
    invoke-direct {v1, v2}, Labq;->n(Lafx;)Lactk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iget-object v3, v0, Lactk;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v3, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    iget-object v0, v0, Lactk;->b:Ljava/lang/Object;

    .line 22
    .line 23
    move-object v4, v0

    .line 24
    check-cast v4, Lafx;

    .line 25
    .line 26
    const-string v9, "%.3f ms"

    .line 27
    .line 28
    if-eqz v3, :cond_5

    .line 29
    .line 30
    if-eqz v4, :cond_0

    .line 31
    .line 32
    invoke-direct {v1, v4}, Labq;->o(Lafx;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object v11, v1, Labq;->a:Ljava/lang/String;

    .line 36
    .line 37
    const-string v0, "CXCP#createConstrainedHighSpeedCaptureSession-"

    .line 38
    .line 39
    invoke-static {v11}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 48
    .line 49
    .line 50
    move-result-wide v12

    .line 51
    const/4 v15, 0x1

    .line 52
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    move-object v3, v4

    .line 56
    iget-object v4, v1, Labq;->h:Laxn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    .line 58
    :try_start_1
    iget-object v0, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 59
    .line 60
    move-object v5, v0

    .line 61
    new-instance v0, Laca;

    .line 62
    .line 63
    move-object v6, v5

    .line 64
    iget-object v5, v1, Labq;->f:Lte;

    .line 65
    .line 66
    iget-object v14, v1, Labq;->g:Lzpm;

    .line 67
    .line 68
    move-object/from16 v16, v6

    .line 69
    .line 70
    invoke-virtual {v14}, Lzpm;->b()Landroid/os/Handler;

    .line 71
    .line 72
    .line 73
    move-result-object v6

    .line 74
    move-object/from16 v10, v16

    .line 75
    .line 76
    invoke-direct/range {v0 .. v6}, Laca;-><init>(Laek;Laei;Lafx;Laxn;Lte;Landroid/os/Handler;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v14}, Lzpm;->b()Landroid/os/Handler;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    move-object/from16 v5, p1

    .line 84
    .line 85
    invoke-virtual {v10, v5, v0, v2}, Landroid/hardware/camera2/CameraDevice;->createConstrainedHighSpeedCaptureSession(Ljava/util/List;Landroid/hardware/camera2/CameraCaptureSession$StateCallback;Landroid/os/Handler;)V

    .line 86
    .line 87
    .line 88
    sget-object v0, Lactx;->a:Lactx;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :catch_0
    move-exception v0

    .line 92
    :try_start_2
    instance-of v2, v0, Landroid/hardware/camera2/CameraAccessException;

    .line 93
    .line 94
    if-eqz v2, :cond_1

    .line 95
    .line 96
    const-string v2, "Failed to execute call: Camera encountered an error: "

    .line 97
    .line 98
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    invoke-static {v8, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 103
    .line 104
    .line 105
    check-cast v0, Landroid/hardware/camera2/CameraAccessException;

    .line 106
    .line 107
    invoke-static {v0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    invoke-virtual {v4, v11, v0, v15}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 112
    .line 113
    .line 114
    goto :goto_0

    .line 115
    :cond_1
    instance-of v2, v0, Ljava/lang/IllegalArgumentException;

    .line 116
    .line 117
    if-nez v2, :cond_2

    .line 118
    .line 119
    instance-of v2, v0, Ljava/lang/SecurityException;

    .line 120
    .line 121
    if-nez v2, :cond_2

    .line 122
    .line 123
    instance-of v2, v0, Ljava/lang/UnsupportedOperationException;

    .line 124
    .line 125
    if-nez v2, :cond_2

    .line 126
    .line 127
    instance-of v2, v0, Ljava/lang/NullPointerException;

    .line 128
    .line 129
    if-nez v2, :cond_2

    .line 130
    .line 131
    instance-of v2, v0, Ljava/lang/IllegalStateException;

    .line 132
    .line 133
    if-nez v2, :cond_3

    .line 134
    .line 135
    throw v0

    .line 136
    :cond_2
    const-string v2, "Failed to execute call: Unexpected exception: "

    .line 137
    .line 138
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v0

    .line 142
    invoke-static {v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 143
    .line 144
    .line 145
    const/16 v0, 0x9

    .line 146
    .line 147
    const/4 v2, 0x0

    .line 148
    invoke-virtual {v4, v11, v0, v2}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 149
    .line 150
    .line 151
    :cond_3
    :goto_0
    const/4 v0, 0x0

    .line 152
    :goto_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 153
    .line 154
    .line 155
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 156
    .line 157
    .line 158
    move-result-wide v4

    .line 159
    sget v2, Ladba;->b:I

    .line 160
    .line 161
    sub-long/2addr v4, v12

    .line 162
    sget-object v2, Ladbc;->a:Ladbc;

    .line 163
    .line 164
    invoke-static {v4, v5, v2}, Lacyo;->N(JLadbc;)J

    .line 165
    .line 166
    .line 167
    move-result-wide v4

    .line 168
    sget-object v2, Ladbc;->c:Ladbc;

    .line 169
    .line 170
    invoke-static {v4, v5, v2}, Ladba;->a(JLadbc;)D

    .line 171
    .line 172
    .line 173
    move-result-wide v4

    .line 174
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 175
    .line 176
    .line 177
    move-result-object v2

    .line 178
    new-array v4, v15, [Ljava/lang/Object;

    .line 179
    .line 180
    const/16 v17, 0x0

    .line 181
    .line 182
    aput-object v2, v4, v17

    .line 183
    .line 184
    invoke-static {v4, v15}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    const/4 v4, 0x0

    .line 189
    invoke-static {v4, v9, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    invoke-static {v2, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    if-nez v0, :cond_4

    .line 197
    .line 198
    iget-object v2, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 199
    .line 200
    new-instance v4, Ljava/lang/StringBuilder;

    .line 201
    .line 202
    const-string v5, "Failed to create capture session from "

    .line 203
    .line 204
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 208
    .line 209
    .line 210
    const-string v2, ". Finalizing previous session"

    .line 211
    .line 212
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 213
    .line 214
    .line 215
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v2

    .line 219
    invoke-static {v8, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 220
    .line 221
    .line 222
    if-eqz v3, :cond_4

    .line 223
    .line 224
    invoke-direct {v1, v3}, Labq;->p(Lafx;)V

    .line 225
    .line 226
    .line 227
    :cond_4
    if-eqz v0, :cond_5

    .line 228
    .line 229
    move v10, v15

    .line 230
    goto :goto_2

    .line 231
    :cond_5
    const/4 v10, 0x0

    .line 232
    :goto_2
    return v10

    .line 233
    :catchall_0
    move-exception v0

    .line 234
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 235
    .line 236
    .line 237
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 238
    .line 239
    .line 240
    move-result-wide v1

    .line 241
    sget v3, Ladba;->b:I

    .line 242
    .line 243
    sub-long/2addr v1, v12

    .line 244
    sget-object v3, Ladbc;->a:Ladbc;

    .line 245
    .line 246
    invoke-static {v1, v2, v3}, Lacyo;->N(JLadbc;)J

    .line 247
    .line 248
    .line 249
    move-result-wide v1

    .line 250
    sget-object v3, Ladbc;->c:Ladbc;

    .line 251
    .line 252
    invoke-static {v1, v2, v3}, Ladba;->a(JLadbc;)D

    .line 253
    .line 254
    .line 255
    move-result-wide v1

    .line 256
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    new-array v2, v15, [Ljava/lang/Object;

    .line 261
    .line 262
    const/16 v17, 0x0

    .line 263
    .line 264
    aput-object v1, v2, v17

    .line 265
    .line 266
    invoke-static {v2, v15}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 267
    .line 268
    .line 269
    move-result-object v1

    .line 270
    const/4 v4, 0x0

    .line 271
    invoke-static {v4, v9, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v1

    .line 275
    invoke-static {v1, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    throw v0
.end method

.method public final k(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 1

    .line 1
    const-class v0, Landroid/hardware/camera2/CameraDevice;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 10
    .line 11
    const-string p1, "null cannot be cast to non-null type T of androidx.camera.camera2.pipe.compat.AndroidCameraDevice.unwrapAs"

    .line 12
    .line 13
    invoke-static {p0, p1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return-object p0
.end method

.method public final l(Lafi;)Z
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v7, p1

    .line 4
    .line 5
    const-string v8, "format(...)"

    .line 6
    .line 7
    const-string v9, "CXCP"

    .line 8
    .line 9
    iget-object v2, v7, Lafi;->d:Lafj;

    .line 10
    .line 11
    invoke-direct {v1, v2}, Labq;->n(Lafx;)Lactk;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget-object v3, v0, Lactk;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v3, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    iget-object v0, v0, Lactk;->b:Ljava/lang/Object;

    .line 24
    .line 25
    const-string v10, "%.3f ms"

    .line 26
    .line 27
    move-object v4, v0

    .line 28
    check-cast v4, Lafx;

    .line 29
    .line 30
    if-eqz v3, :cond_8

    .line 31
    .line 32
    if-eqz v4, :cond_0

    .line 33
    .line 34
    invoke-direct {v1, v4}, Labq;->o(Lafx;)V

    .line 35
    .line 36
    .line 37
    :cond_0
    iget-object v12, v1, Labq;->a:Ljava/lang/String;

    .line 38
    .line 39
    const-string v0, "CXCP#createExtensionSession-"

    .line 40
    .line 41
    invoke-static {v12}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 50
    .line 51
    .line 52
    move-result-wide v13

    .line 53
    const/4 v3, 0x1

    .line 54
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 55
    .line 56
    .line 57
    move v5, v3

    .line 58
    move-object v3, v4

    .line 59
    :try_start_1
    iget-object v4, v1, Labq;->h:Laxn;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 60
    .line 61
    :try_start_2
    iget-object v0, v7, Lafi;->c:Ljava/lang/Integer;

    .line 62
    .line 63
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    iget-object v6, v7, Lafi;->a:Ljava/util/List;

    .line 68
    .line 69
    new-instance v15, Ljava/util/ArrayList;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 70
    .line 71
    const/16 v5, 0xa

    .line 72
    .line 73
    :try_start_3
    invoke-static {v6, v5}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    invoke-direct {v15, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 78
    .line 79
    .line 80
    invoke-interface {v6}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 81
    .line 82
    .line 83
    move-result-object v5

    .line 84
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 85
    .line 86
    .line 87
    move-result v6

    .line 88
    if-eqz v6, :cond_1

    .line 89
    .line 90
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v6

    .line 94
    check-cast v6, Lach;

    .line 95
    .line 96
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Ljava/lang/Class;

    .line 97
    .line 98
    .line 99
    move-result-object v11

    .line 100
    invoke-interface {v6, v11}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v6

    .line 104
    invoke-interface {v15, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_1
    iget-object v6, v7, Lafi;->b:Ljava/util/concurrent/Executor;

    .line 109
    .line 110
    move v5, v0

    .line 111
    new-instance v0, Lacc;

    .line 112
    .line 113
    move v11, v5

    .line 114
    iget-object v5, v1, Labq;->f:Lte;
    :try_end_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 115
    .line 116
    move-wide/from16 v17, v13

    .line 117
    .line 118
    const/4 v13, 0x1

    .line 119
    :try_start_4
    invoke-direct/range {v0 .. v6}, Lacc;-><init>(Laek;Lafj;Lafx;Laxn;Lte;Ljava/util/concurrent/Executor;)V

    .line 120
    .line 121
    .line 122
    new-instance v2, Landroid/hardware/camera2/params/ExtensionSessionConfiguration;

    .line 123
    .line 124
    invoke-direct {v2, v11, v15, v6, v0}, Landroid/hardware/camera2/params/ExtensionSessionConfiguration;-><init>(ILjava/util/List;Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraExtensionSession$StateCallback;)V

    .line 125
    .line 126
    .line 127
    iget-object v0, v7, Lafi;->e:Lach;

    .line 128
    .line 129
    if-eqz v0, :cond_3

    .line 130
    .line 131
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 132
    .line 133
    const/16 v6, 0x22

    .line 134
    .line 135
    if-lt v5, v6, :cond_3

    .line 136
    .line 137
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Ljava/lang/Class;

    .line 138
    .line 139
    .line 140
    move-result-object v5

    .line 141
    invoke-interface {v0, v5}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    if-eqz v0, :cond_2

    .line 146
    .line 147
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Landroid/hardware/camera2/params/OutputConfiguration;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    invoke-static {v2, v0}, Labq$$ExternalSyntheticApiModelOutline7;->m(Landroid/hardware/camera2/params/ExtensionSessionConfiguration;Landroid/hardware/camera2/params/OutputConfiguration;)V

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_2
    const-string v0, "Failed to unwrap Postview OutputConfiguration"

    .line 156
    .line 157
    new-instance v2, Ljava/lang/IllegalStateException;

    .line 158
    .line 159
    invoke-direct {v2, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    throw v2

    .line 163
    :cond_3
    :goto_1
    iget-object v0, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 164
    .line 165
    const-string v5, "cameraDevice"

    .line 166
    .line 167
    invoke-static {v0, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    invoke-static {v0, v2}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/CameraDevice;Landroid/hardware/camera2/params/ExtensionSessionConfiguration;)V

    .line 171
    .line 172
    .line 173
    sget-object v0, Lactx;->a:Lactx;
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 174
    .line 175
    goto :goto_4

    .line 176
    :catch_0
    move-exception v0

    .line 177
    goto :goto_2

    .line 178
    :catchall_0
    move-exception v0

    .line 179
    move-wide/from16 v17, v13

    .line 180
    .line 181
    const/4 v13, 0x1

    .line 182
    goto/16 :goto_6

    .line 183
    .line 184
    :catch_1
    move-exception v0

    .line 185
    move-wide/from16 v17, v13

    .line 186
    .line 187
    const/4 v13, 0x1

    .line 188
    goto :goto_2

    .line 189
    :catch_2
    move-exception v0

    .line 190
    move-wide/from16 v17, v13

    .line 191
    .line 192
    move v13, v5

    .line 193
    :goto_2
    :try_start_5
    instance-of v2, v0, Landroid/hardware/camera2/CameraAccessException;

    .line 194
    .line 195
    if-eqz v2, :cond_4

    .line 196
    .line 197
    const-string v2, "Failed to execute call: Camera encountered an error: "

    .line 198
    .line 199
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    invoke-static {v9, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 204
    .line 205
    .line 206
    check-cast v0, Landroid/hardware/camera2/CameraAccessException;

    .line 207
    .line 208
    invoke-static {v0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 209
    .line 210
    .line 211
    move-result v0

    .line 212
    invoke-virtual {v4, v12, v0, v13}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 213
    .line 214
    .line 215
    goto :goto_3

    .line 216
    :cond_4
    instance-of v2, v0, Ljava/lang/IllegalArgumentException;

    .line 217
    .line 218
    if-nez v2, :cond_5

    .line 219
    .line 220
    instance-of v2, v0, Ljava/lang/SecurityException;

    .line 221
    .line 222
    if-nez v2, :cond_5

    .line 223
    .line 224
    instance-of v2, v0, Ljava/lang/UnsupportedOperationException;

    .line 225
    .line 226
    if-nez v2, :cond_5

    .line 227
    .line 228
    instance-of v2, v0, Ljava/lang/NullPointerException;

    .line 229
    .line 230
    if-nez v2, :cond_5

    .line 231
    .line 232
    instance-of v2, v0, Ljava/lang/IllegalStateException;

    .line 233
    .line 234
    if-nez v2, :cond_6

    .line 235
    .line 236
    throw v0

    .line 237
    :cond_5
    const-string v2, "Failed to execute call: Unexpected exception: "

    .line 238
    .line 239
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    invoke-static {v9, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 244
    .line 245
    .line 246
    const/16 v0, 0x9

    .line 247
    .line 248
    const/4 v2, 0x0

    .line 249
    invoke-virtual {v4, v12, v0, v2}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 250
    .line 251
    .line 252
    :cond_6
    :goto_3
    const/4 v0, 0x0

    .line 253
    :goto_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 254
    .line 255
    .line 256
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 257
    .line 258
    .line 259
    move-result-wide v4

    .line 260
    sget v2, Ladba;->b:I

    .line 261
    .line 262
    sub-long v4, v4, v17

    .line 263
    .line 264
    sget-object v2, Ladbc;->a:Ladbc;

    .line 265
    .line 266
    invoke-static {v4, v5, v2}, Lacyo;->N(JLadbc;)J

    .line 267
    .line 268
    .line 269
    move-result-wide v4

    .line 270
    sget-object v2, Ladbc;->c:Ladbc;

    .line 271
    .line 272
    invoke-static {v4, v5, v2}, Ladba;->a(JLadbc;)D

    .line 273
    .line 274
    .line 275
    move-result-wide v4

    .line 276
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 277
    .line 278
    .line 279
    move-result-object v2

    .line 280
    new-array v4, v13, [Ljava/lang/Object;

    .line 281
    .line 282
    const/16 v16, 0x0

    .line 283
    .line 284
    aput-object v2, v4, v16

    .line 285
    .line 286
    invoke-static {v4, v13}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    const/4 v4, 0x0

    .line 291
    invoke-static {v4, v10, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object v2

    .line 295
    invoke-static {v2, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    if-nez v0, :cond_7

    .line 299
    .line 300
    iget-object v2, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 301
    .line 302
    new-instance v4, Ljava/lang/StringBuilder;

    .line 303
    .line 304
    const-string v5, "Failed to create extension session from "

    .line 305
    .line 306
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 307
    .line 308
    .line 309
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 310
    .line 311
    .line 312
    const-string v2, ". Finalizing previous session"

    .line 313
    .line 314
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 315
    .line 316
    .line 317
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v2

    .line 321
    invoke-static {v9, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 322
    .line 323
    .line 324
    if-eqz v3, :cond_7

    .line 325
    .line 326
    invoke-direct {v1, v3}, Labq;->p(Lafx;)V

    .line 327
    .line 328
    .line 329
    :cond_7
    if-eqz v0, :cond_8

    .line 330
    .line 331
    move v11, v13

    .line 332
    goto :goto_5

    .line 333
    :cond_8
    const/4 v11, 0x0

    .line 334
    :goto_5
    return v11

    .line 335
    :catchall_1
    move-exception v0

    .line 336
    goto :goto_6

    .line 337
    :catchall_2
    move-exception v0

    .line 338
    move-wide/from16 v17, v13

    .line 339
    .line 340
    move v13, v5

    .line 341
    goto :goto_6

    .line 342
    :catchall_3
    move-exception v0

    .line 343
    move-wide/from16 v17, v13

    .line 344
    .line 345
    move v13, v3

    .line 346
    :goto_6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 347
    .line 348
    .line 349
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 350
    .line 351
    .line 352
    move-result-wide v1

    .line 353
    sget v3, Ladba;->b:I

    .line 354
    .line 355
    sub-long v1, v1, v17

    .line 356
    .line 357
    sget-object v3, Ladbc;->a:Ladbc;

    .line 358
    .line 359
    invoke-static {v1, v2, v3}, Lacyo;->N(JLadbc;)J

    .line 360
    .line 361
    .line 362
    move-result-wide v1

    .line 363
    sget-object v3, Ladbc;->c:Ladbc;

    .line 364
    .line 365
    invoke-static {v1, v2, v3}, Ladba;->a(JLadbc;)D

    .line 366
    .line 367
    .line 368
    move-result-wide v1

    .line 369
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 370
    .line 371
    .line 372
    move-result-object v1

    .line 373
    new-array v2, v13, [Ljava/lang/Object;

    .line 374
    .line 375
    const/16 v16, 0x0

    .line 376
    .line 377
    aput-object v1, v2, v16

    .line 378
    .line 379
    invoke-static {v2, v13}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 380
    .line 381
    .line 382
    move-result-object v1

    .line 383
    const/4 v4, 0x0

    .line 384
    invoke-static {v4, v10, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object v1

    .line 388
    invoke-static {v1, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    throw v0
.end method

.method public final m(Lafk;Ljava/util/List;Laei;)Z
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    const-string v7, "format(...)"

    .line 6
    .line 7
    const-string v8, "CXCP"

    .line 8
    .line 9
    move-object/from16 v2, p3

    .line 10
    .line 11
    invoke-direct {v1, v2}, Labq;->n(Lafx;)Lactk;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    iget-object v4, v3, Lactk;->a:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v4, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v4

    .line 23
    iget-object v3, v3, Lactk;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v3, Lafx;

    .line 26
    .line 27
    const-string v9, "%.3f ms"

    .line 28
    .line 29
    if-eqz v4, :cond_6

    .line 30
    .line 31
    if-eqz v3, :cond_0

    .line 32
    .line 33
    invoke-direct {v1, v3}, Labq;->o(Lafx;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    iget-object v11, v1, Labq;->a:Ljava/lang/String;

    .line 37
    .line 38
    const-string v4, "CXCP#createReprocessableCaptureSessionByConfigurations-"

    .line 39
    .line 40
    invoke-static {v11}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    invoke-virtual {v4, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 49
    .line 50
    .line 51
    move-result-wide v12

    .line 52
    :try_start_0
    invoke-static {v4}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    iget-object v4, v1, Labq;->h:Laxn;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 56
    .line 57
    :try_start_1
    iget-object v5, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 58
    .line 59
    new-instance v6, Landroid/hardware/camera2/params/InputConfiguration;

    .line 60
    .line 61
    iget v14, v0, Lafk;->a:I

    .line 62
    .line 63
    iget v10, v0, Lafk;->b:I

    .line 64
    .line 65
    iget v0, v0, Lafk;->c:I

    .line 66
    .line 67
    invoke-direct {v6, v14, v10, v0}, Landroid/hardware/camera2/params/InputConfiguration;-><init>(III)V

    .line 68
    .line 69
    .line 70
    new-instance v10, Ljava/util/ArrayList;

    .line 71
    .line 72
    const/16 v0, 0xa

    .line 73
    .line 74
    move-object/from16 v14, p2

    .line 75
    .line 76
    invoke-static {v14, v0}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    invoke-direct {v10, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 81
    .line 82
    .line 83
    invoke-interface {v14}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 88
    .line 89
    .line 90
    move-result v14

    .line 91
    if-eqz v14, :cond_1

    .line 92
    .line 93
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v14

    .line 97
    check-cast v14, Lach;

    .line 98
    .line 99
    invoke-static {}, La$$ExternalSyntheticApiModelOutline1;->m()Ljava/lang/Class;

    .line 100
    .line 101
    .line 102
    move-result-object v15

    .line 103
    invoke-interface {v14, v15}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object v14

    .line 107
    invoke-interface {v10, v14}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_1
    new-instance v0, Laca;

    .line 112
    .line 113
    move-object v14, v5

    .line 114
    iget-object v5, v1, Labq;->f:Lte;

    .line 115
    .line 116
    iget-object v15, v1, Labq;->g:Lzpm;

    .line 117
    .line 118
    move-object/from16 v17, v6

    .line 119
    .line 120
    invoke-virtual {v15}, Lzpm;->b()Landroid/os/Handler;

    .line 121
    .line 122
    .line 123
    move-result-object v6
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 124
    move-wide/from16 v19, v12

    .line 125
    .line 126
    move-object/from16 v12, v17

    .line 127
    .line 128
    move-wide/from16 v17, v19

    .line 129
    .line 130
    :try_start_2
    invoke-direct/range {v0 .. v6}, Laca;-><init>(Laek;Laei;Lafx;Laxn;Lte;Landroid/os/Handler;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {v15}, Lzpm;->b()Landroid/os/Handler;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    invoke-static {v14, v12, v10, v0, v2}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/camera2/CameraDevice;Landroid/hardware/camera2/params/InputConfiguration;Ljava/util/List;Landroid/hardware/camera2/CameraCaptureSession$StateCallback;Landroid/os/Handler;)V

    .line 138
    .line 139
    .line 140
    sget-object v0, Lactx;->a:Lactx;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 141
    .line 142
    goto :goto_3

    .line 143
    :catch_0
    move-exception v0

    .line 144
    goto :goto_1

    .line 145
    :catch_1
    move-exception v0

    .line 146
    move-wide/from16 v17, v12

    .line 147
    .line 148
    :goto_1
    :try_start_3
    instance-of v2, v0, Landroid/hardware/camera2/CameraAccessException;

    .line 149
    .line 150
    if-eqz v2, :cond_2

    .line 151
    .line 152
    const-string v2, "Failed to execute call: Camera encountered an error: "

    .line 153
    .line 154
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    invoke-static {v8, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 159
    .line 160
    .line 161
    check-cast v0, Landroid/hardware/camera2/CameraAccessException;

    .line 162
    .line 163
    invoke-static {v0}, Ljz;->R(Landroid/hardware/camera2/CameraAccessException;)I

    .line 164
    .line 165
    .line 166
    move-result v0

    .line 167
    const/4 v2, 0x1

    .line 168
    invoke-virtual {v4, v11, v0, v2}, Laxn;->n(Ljava/lang/String;IZ)V

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_2
    instance-of v2, v0, Ljava/lang/IllegalArgumentException;

    .line 173
    .line 174
    if-nez v2, :cond_3

    .line 175
    .line 176
    instance-of v2, v0, Ljava/lang/SecurityException;

    .line 177
    .line 178
    if-nez v2, :cond_3

    .line 179
    .line 180
    instance-of v2, v0, Ljava/lang/UnsupportedOperationException;

    .line 181
    .line 182
    if-nez v2, :cond_3

    .line 183
    .line 184
    instance-of v2, v0, Ljava/lang/NullPointerException;

    .line 185
    .line 186
    if-nez v2, :cond_3

    .line 187
    .line 188
    instance-of v2, v0, Ljava/lang/IllegalStateException;

    .line 189
    .line 190
    if-nez v2, :cond_4

    .line 191
    .line 192
    throw v0

    .line 193
    :cond_3
    const-string v2, "Failed to execute call: Unexpected exception: "

    .line 194
    .line 195
    invoke-static {v0, v2}, La;->cq(Ljava/lang/Exception;Ljava/lang/String;)Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    invoke-static {v8, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 200
    .line 201
    .line 202
    const/16 v0, 0x9

    .line 203
    .line 204
    const/4 v2, 0x0

    .line 205
    invoke-virtual {v4, v11, v0, v2}, Laxn;->n(Ljava/lang/String;IZ)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 206
    .line 207
    .line 208
    :cond_4
    :goto_2
    const/4 v0, 0x0

    .line 209
    :goto_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 210
    .line 211
    .line 212
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 213
    .line 214
    .line 215
    move-result-wide v4

    .line 216
    sget v2, Ladba;->b:I

    .line 217
    .line 218
    sub-long v4, v4, v17

    .line 219
    .line 220
    sget-object v2, Ladbc;->a:Ladbc;

    .line 221
    .line 222
    invoke-static {v4, v5, v2}, Lacyo;->N(JLadbc;)J

    .line 223
    .line 224
    .line 225
    move-result-wide v4

    .line 226
    sget-object v2, Ladbc;->c:Ladbc;

    .line 227
    .line 228
    invoke-static {v4, v5, v2}, Ladba;->a(JLadbc;)D

    .line 229
    .line 230
    .line 231
    move-result-wide v4

    .line 232
    invoke-static {v4, v5}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 233
    .line 234
    .line 235
    move-result-object v2

    .line 236
    const/4 v4, 0x1

    .line 237
    new-array v5, v4, [Ljava/lang/Object;

    .line 238
    .line 239
    const/16 v16, 0x0

    .line 240
    .line 241
    aput-object v2, v5, v16

    .line 242
    .line 243
    invoke-static {v5, v4}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v2

    .line 247
    const/4 v4, 0x0

    .line 248
    invoke-static {v4, v9, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    invoke-static {v2, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    if-nez v0, :cond_5

    .line 256
    .line 257
    iget-object v2, v1, Labq;->c:Landroid/hardware/camera2/CameraDevice;

    .line 258
    .line 259
    new-instance v4, Ljava/lang/StringBuilder;

    .line 260
    .line 261
    const-string v5, "Failed to create reprocess session from "

    .line 262
    .line 263
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 267
    .line 268
    .line 269
    const-string v2, ". Finalizing previous session"

    .line 270
    .line 271
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 272
    .line 273
    .line 274
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 275
    .line 276
    .line 277
    move-result-object v2

    .line 278
    invoke-static {v8, v2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 279
    .line 280
    .line 281
    if-eqz v3, :cond_5

    .line 282
    .line 283
    invoke-direct {v1, v3}, Labq;->p(Lafx;)V

    .line 284
    .line 285
    .line 286
    :cond_5
    if-eqz v0, :cond_6

    .line 287
    .line 288
    const/4 v10, 0x1

    .line 289
    goto :goto_4

    .line 290
    :cond_6
    const/4 v10, 0x0

    .line 291
    :goto_4
    return v10

    .line 292
    :catchall_0
    move-exception v0

    .line 293
    goto :goto_5

    .line 294
    :catchall_1
    move-exception v0

    .line 295
    move-wide/from16 v17, v12

    .line 296
    .line 297
    :goto_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 298
    .line 299
    .line 300
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 301
    .line 302
    .line 303
    move-result-wide v1

    .line 304
    sget v3, Ladba;->b:I

    .line 305
    .line 306
    sub-long v1, v1, v17

    .line 307
    .line 308
    sget-object v3, Ladbc;->a:Ladbc;

    .line 309
    .line 310
    invoke-static {v1, v2, v3}, Lacyo;->N(JLadbc;)J

    .line 311
    .line 312
    .line 313
    move-result-wide v1

    .line 314
    sget-object v3, Ladbc;->c:Ladbc;

    .line 315
    .line 316
    invoke-static {v1, v2, v3}, Ladba;->a(JLadbc;)D

    .line 317
    .line 318
    .line 319
    move-result-wide v1

    .line 320
    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 321
    .line 322
    .line 323
    move-result-object v1

    .line 324
    const/4 v2, 0x1

    .line 325
    new-array v3, v2, [Ljava/lang/Object;

    .line 326
    .line 327
    const/16 v16, 0x0

    .line 328
    .line 329
    aput-object v1, v3, v16

    .line 330
    .line 331
    invoke-static {v3, v2}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v1

    .line 335
    const/4 v4, 0x0

    .line 336
    invoke-static {v4, v9, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object v1

    .line 340
    invoke-static {v1, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 341
    .line 342
    .line 343
    throw v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "AndroidCameraDevice(camera="

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Labq;->a:Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {p0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 p0, 0x29

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method
