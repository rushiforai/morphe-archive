.class public final Lwn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field public final a:Lcdr;

.field public b:Ladby;

.field private final c:Lwb;

.field private d:Lwu;

.field private final e:Z

.field private f:Lwm;

.field private final g:Z

.field private final h:I

.field private final i:Lcdr;

.field private j:Ladby;


# direct methods
.method public constructor <init>(Lth;Lwb;Laalt;)V
    .locals 6

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "state3AControl"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "threads"

    .line 12
    .line 13
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p2, p0, Lwn;->c:Lwb;

    .line 20
    .line 21
    invoke-static {p1}, La;->bR(Lth;)Z

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    iput-boolean p2, p0, Lwn;->e:Z

    .line 26
    .line 27
    new-instance p2, Lcdr;

    .line 28
    .line 29
    const/4 p3, 0x0

    .line 30
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    invoke-direct {p2, v0}, Lcdo;-><init>(Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    iput-object p2, p0, Lwn;->a:Lcdr;

    .line 38
    .line 39
    sget-object p2, Lzk;->a:Lzj;

    .line 40
    .line 41
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    const-string v0, "<this>"

    .line 46
    .line 47
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 51
    .line 52
    const-string v2, "FLASH_TORCH_STRENGTH_MAX_LEVEL"

    .line 53
    .line 54
    const-string v3, "cameraMetadata"

    .line 55
    .line 56
    const/4 v4, 0x1

    .line 57
    const/16 v5, 0x23

    .line 58
    .line 59
    if-lt v1, v5, :cond_0

    .line 60
    .line 61
    invoke-static {p2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    invoke-static {}, Lmr$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    invoke-interface {p2, v1}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p2

    .line 75
    check-cast p2, Ljava/lang/Integer;

    .line 76
    .line 77
    if-eqz p2, :cond_0

    .line 78
    .line 79
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 80
    .line 81
    .line 82
    move-result p2

    .line 83
    if-le p2, v4, :cond_0

    .line 84
    .line 85
    move p3, v4

    .line 86
    :cond_0
    iput-boolean p3, p0, Lwn;->g:Z

    .line 87
    .line 88
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 89
    .line 90
    .line 91
    move-result-object p2

    .line 92
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    sget p3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 96
    .line 97
    if-lt p3, v5, :cond_1

    .line 98
    .line 99
    invoke-static {p2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-static {}, Lmr$$ExternalSyntheticApiModelOutline1;->m$2()Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 103
    .line 104
    .line 105
    move-result-object p3

    .line 106
    const-string v1, "FLASH_TORCH_STRENGTH_DEFAULT_LEVEL"

    .line 107
    .line 108
    invoke-static {p3, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    invoke-interface {p2, p3}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 112
    .line 113
    .line 114
    move-result-object p2

    .line 115
    check-cast p2, Ljava/lang/Integer;

    .line 116
    .line 117
    if-eqz p2, :cond_1

    .line 118
    .line 119
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    :cond_1
    iput v4, p0, Lwn;->h:I

    .line 124
    .line 125
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 133
    .line 134
    if-lt p2, v5, :cond_2

    .line 135
    .line 136
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    invoke-static {}, Lmr$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    invoke-static {p2, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    invoke-interface {p1, p2}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    check-cast p1, Ljava/lang/Integer;

    .line 151
    .line 152
    if-eqz p1, :cond_2

    .line 153
    .line 154
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 155
    .line 156
    .line 157
    :cond_2
    new-instance p1, Lcdr;

    .line 158
    .line 159
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 160
    .line 161
    .line 162
    move-result-object p2

    .line 163
    invoke-direct {p1, p2}, Lcdo;-><init>(Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    iput-object p1, p0, Lwn;->i:Lcdr;

    .line 167
    .line 168
    return-void
.end method

.method private final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Lwn;->j:Ladby;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v1, Lakk;

    .line 6
    .line 7
    const-string v2, "There is a new enableTorch being set"

    .line 8
    .line 9
    invoke-direct {v1, v2}, Lakk;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    iput-object v0, p0, Lwn;->j:Ladby;

    .line 17
    .line 18
    return-void
.end method

.method private final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lwn;->b:Ladby;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v1, Lakk;

    .line 6
    .line 7
    const-string v2, "There is a new torch strength being set"

    .line 8
    .line 9
    invoke-direct {v1, v2}, Lakk;-><init>(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v0, v1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 13
    .line 14
    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    iput-object v0, p0, Lwn;->b:Ladby;

    .line 17
    .line 18
    return-void
.end method

.method private final f(I)V
    .locals 1

    .line 1
    new-instance v0, Lwm;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lwm;-><init>(I)V

    .line 4
    .line 5
    .line 6
    iput-object v0, p0, Lwn;->f:Lwm;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-static {p1, v0}, Lrfl;->T(II)Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    iget-object p0, p0, Lwn;->a:Lcdr;

    .line 14
    .line 15
    invoke-static {}, La;->ak()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    invoke-virtual {p0, p1}, Lcdr;->i(Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    invoke-virtual {p0, p1}, Lcdr;->k(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method private static final g(I)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, v0}, Lrfl;->T(II)Z

    .line 3
    .line 4
    .line 5
    move-result p0

    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    :cond_0
    return v0
.end method

.method private final h(ILahe;)V
    .locals 3

    .line 1
    new-instance v0, Ladby;

    .line 2
    .line 3
    invoke-direct {v0}, Ladby;-><init>()V

    .line 4
    .line 5
    .line 6
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 7
    .line 8
    const/16 v2, 0x23

    .line 9
    .line 10
    if-lt v1, v2, :cond_3

    .line 11
    .line 12
    iget-boolean v1, p0, Lwn;->g:Z

    .line 13
    .line 14
    if-eqz v1, :cond_3

    .line 15
    .line 16
    iget-object v1, p0, Lwn;->b:Ladby;

    .line 17
    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    invoke-direct {p0}, Lwn;->e()V

    .line 21
    .line 22
    .line 23
    :cond_0
    iput-object v0, p0, Lwn;->b:Ladby;

    .line 24
    .line 25
    new-instance v1, Ltc;

    .line 26
    .line 27
    const/16 v2, 0xa

    .line 28
    .line 29
    invoke-direct {v1, p0, v2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v1}, Ladef;->z(Lacxs;)V

    .line 33
    .line 34
    .line 35
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 36
    .line 37
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 38
    .line 39
    .line 40
    invoke-static {}, Lmr$$ExternalSyntheticApiModelOutline1;->m()Landroid/hardware/camera2/CaptureRequest$Key;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-interface {v1, v2, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lwn;->d:Lwu;

    .line 52
    .line 53
    if-eqz p0, :cond_1

    .line 54
    .line 55
    sget-object p1, Lwt;->b:Lwt;

    .line 56
    .line 57
    sget-object v2, Lws;->b:Laqy;

    .line 58
    .line 59
    invoke-interface {p0, v1, p1, v2, p2}, Lwu;->j(Ljava/util/Map;Lwt;Laqy;Lahe;)Ladco;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_0

    .line 64
    :cond_1
    const/4 p0, 0x0

    .line 65
    :goto_0
    if-eqz p0, :cond_2

    .line 66
    .line 67
    new-instance p1, Ltc;

    .line 68
    .line 69
    const/16 p2, 0xb

    .line 70
    .line 71
    invoke-direct {p1, v0, p2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 72
    .line 73
    .line 74
    invoke-interface {p0, p1}, Ladco;->z(Lacxs;)V

    .line 75
    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_2
    new-instance p0, Lakk;

    .line 79
    .line 80
    const-string p1, "Camera is not active."

    .line 81
    .line 82
    invoke-direct {p0, p1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_3
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 90
    .line 91
    const-string p1, "Configuring torch strength is not supported on the device."

    .line 92
    .line 93
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 97
    .line 98
    .line 99
    :goto_1
    return-void
.end method


# virtual methods
.method public final c(IZZLahe;)Ladco;
    .locals 4

    .line 1
    const-string v0, "CXCP"

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-static {p1}, Lwm;->a(I)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    :cond_0
    new-instance v0, Ladby;

    .line 14
    .line 15
    invoke-direct {v0}, Ladby;-><init>()V

    .line 16
    .line 17
    .line 18
    if-nez p3, :cond_1

    .line 19
    .line 20
    iget-boolean p3, p0, Lwn;->e:Z

    .line 21
    .line 22
    if-nez p3, :cond_1

    .line 23
    .line 24
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 25
    .line 26
    const-string p1, "No flash unit"

    .line 27
    .line 28
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 32
    .line 33
    .line 34
    return-object v0

    .line 35
    :cond_1
    iget-object p3, p0, Lwn;->d:Lwu;

    .line 36
    .line 37
    if-eqz p3, :cond_a

    .line 38
    .line 39
    invoke-direct {p0, p1}, Lwn;->f(I)V

    .line 40
    .line 41
    .line 42
    if-eqz p2, :cond_2

    .line 43
    .line 44
    invoke-direct {p0}, Lwn;->d()V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_2
    iget-object p2, p0, Lwn;->j:Ladby;

    .line 49
    .line 50
    if-eqz p2, :cond_3

    .line 51
    .line 52
    invoke-static {v0, p2}, Ljz;->G(Ladco;Ladby;)V

    .line 53
    .line 54
    .line 55
    :cond_3
    :goto_0
    iput-object v0, p0, Lwn;->j:Ladby;

    .line 56
    .line 57
    iget-object p2, p0, Lwn;->c:Lwb;

    .line 58
    .line 59
    invoke-static {p1}, Lwn;->g(I)Z

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    const/4 v2, 0x1

    .line 64
    if-eqz v1, :cond_4

    .line 65
    .line 66
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object v1

    .line 70
    goto :goto_1

    .line 71
    :cond_4
    const/4 v1, 0x0

    .line 72
    :goto_1
    iget-object v3, p2, Lwb;->b:Ljava/lang/Object;

    .line 73
    .line 74
    monitor-enter v3

    .line 75
    :try_start_0
    iput-object v1, p2, Lwb;->i:Ljava/lang/Integer;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 76
    .line 77
    monitor-exit v3

    .line 78
    invoke-virtual {p2, p4}, Lwb;->i(Lahe;)Ladco;

    .line 79
    .line 80
    .line 81
    sget-object p2, Lyg;->a:Ljava/util/List;

    .line 82
    .line 83
    iget-object p2, p0, Lwn;->c:Lwb;

    .line 84
    .line 85
    invoke-virtual {p2}, Lwb;->d()I

    .line 86
    .line 87
    .line 88
    move-result v1

    .line 89
    invoke-static {v1}, Ljz;->V(I)Lyg;

    .line 90
    .line 91
    .line 92
    move-result-object v1

    .line 93
    if-eqz v1, :cond_5

    .line 94
    .line 95
    iget p2, v1, Lyg;->b:I

    .line 96
    .line 97
    goto :goto_2

    .line 98
    :cond_5
    const-string v1, "CXCP"

    .line 99
    .line 100
    const/4 v3, 0x5

    .line 101
    invoke-static {v1, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 102
    .line 103
    .line 104
    move-result v1

    .line 105
    if-eqz v1, :cond_6

    .line 106
    .line 107
    invoke-virtual {p2}, Lwb;->d()I

    .line 108
    .line 109
    .line 110
    move-result p2

    .line 111
    new-instance v1, Ljava/lang/StringBuilder;

    .line 112
    .line 113
    const-string v3, "TorchControl#setTorchAsync: Failed to convert ae mode of value "

    .line 114
    .line 115
    invoke-direct {v1, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 119
    .line 120
    .line 121
    const-string p2, " with AeMode.fromIntOrNull, fallback to AeMode.ON"

    .line 122
    .line 123
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    move-result-object p2

    .line 130
    const-string v1, "CXCP"

    .line 131
    .line 132
    invoke-static {v1, p2}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 133
    .line 134
    .line 135
    :cond_6
    move p2, v2

    .line 136
    :goto_2
    invoke-static {p1}, Lwn;->g(I)Z

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    if-eqz v1, :cond_9

    .line 141
    .line 142
    invoke-static {p1, v2}, Lrfl;->T(II)Z

    .line 143
    .line 144
    .line 145
    move-result p1

    .line 146
    if-eqz p1, :cond_7

    .line 147
    .line 148
    iget-object p1, p0, Lwn;->i:Lcdr;

    .line 149
    .line 150
    invoke-virtual {p1}, Lcdo;->c()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    check-cast p1, Ljava/lang/Integer;

    .line 155
    .line 156
    if-eqz p1, :cond_8

    .line 157
    .line 158
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 159
    .line 160
    .line 161
    move-result p1

    .line 162
    invoke-direct {p0, p1, p4}, Lwn;->h(ILahe;)V

    .line 163
    .line 164
    .line 165
    goto :goto_3

    .line 166
    :cond_7
    iget p1, p0, Lwn;->h:I

    .line 167
    .line 168
    invoke-direct {p0, p1, p4}, Lwn;->h(ILahe;)V

    .line 169
    .line 170
    .line 171
    :cond_8
    :goto_3
    invoke-interface {p3, p4}, Lwu;->l(Lahe;)Ladco;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    goto :goto_4

    .line 176
    :cond_9
    invoke-interface {p3, p2, p4}, Lwu;->k(ILahe;)Ladco;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    :goto_4
    new-instance p1, Ltc;

    .line 181
    .line 182
    const/16 p2, 0x9

    .line 183
    .line 184
    invoke-direct {p1, v0, p2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 185
    .line 186
    .line 187
    invoke-interface {p0, p1}, Ladco;->z(Lacxs;)V

    .line 188
    .line 189
    .line 190
    goto :goto_5

    .line 191
    :catchall_0
    move-exception p0

    .line 192
    monitor-exit v3

    .line 193
    throw p0

    .line 194
    :cond_a
    new-instance p0, Lakk;

    .line 195
    .line 196
    const-string p1, "Camera is not active."

    .line 197
    .line 198
    invoke-direct {p0, p1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 202
    .line 203
    .line 204
    :goto_5
    return-object v0
.end method

.method public final dq()V
    .locals 3

    .line 1
    invoke-direct {p0}, Lwn;->d()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lwn;->e()V

    .line 5
    .line 6
    .line 7
    iget-object v0, p0, Lwn;->f:Lwm;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-direct {p0, v0}, Lwn;->f(I)V

    .line 13
    .line 14
    .line 15
    const/4 v1, 0x1

    .line 16
    const/4 v2, 0x0

    .line 17
    invoke-virtual {p0, v0, v1, v0, v2}, Lwn;->c(IZZLahe;)Ladco;

    .line 18
    .line 19
    .line 20
    iput-object v2, p0, Lwn;->f:Lwm;

    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final dr(Lwu;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lwn;->d:Lwu;

    .line 2
    .line 3
    iget-object p1, p0, Lwn;->f:Lwm;

    .line 4
    .line 5
    if-eqz p1, :cond_2

    .line 6
    .line 7
    iget-object p1, p0, Lwn;->a:Lcdr;

    .line 8
    .line 9
    invoke-virtual {p1}, Lcdo;->c()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Ljava/lang/Integer;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    if-eqz p1, :cond_0

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    const/4 v1, 0x1

    .line 23
    if-eq p1, v1, :cond_1

    .line 24
    .line 25
    :cond_0
    move v1, v0

    .line 26
    :cond_1
    const/4 p1, 0x0

    .line 27
    invoke-virtual {p0, v1, v0, v0, p1}, Lwn;->c(IZZLahe;)Ladco;

    .line 28
    .line 29
    .line 30
    :cond_2
    return-void
.end method
