.class public final Lvl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwo;


# instance fields
.field private final a:Lth;

.field private final b:Lwb;

.field private c:Lwu;

.field private final d:Ljava/lang/Integer;

.field private final e:Ljava/lang/Integer;

.field private final f:Ljava/lang/Integer;

.field private final g:Ljava/util/concurrent/atomic/AtomicReference;

.field private h:Ladby;


# direct methods
.method public constructor <init>(Lth;Lwb;Laalt;)V
    .locals 4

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
    iput-object p1, p0, Lvl;->a:Lth;

    .line 20
    .line 21
    iput-object p2, p0, Lvl;->b:Lwb;

    .line 22
    .line 23
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    sget-object p3, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_MAX_REGIONS_AF:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 28
    .line 29
    const-string v0, "CONTROL_MAX_REGIONS_AF"

    .line 30
    .line 31
    invoke-static {p3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const/4 v0, 0x0

    .line 35
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-interface {p2, p3, v1}, Lzk;->dt(Landroid/hardware/camera2/CameraCharacteristics$Key;Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    check-cast p2, Ljava/lang/Integer;

    .line 44
    .line 45
    iput-object p2, p0, Lvl;->d:Ljava/lang/Integer;

    .line 46
    .line 47
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    sget-object p3, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_MAX_REGIONS_AE:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 52
    .line 53
    const-string v2, "CONTROL_MAX_REGIONS_AE"

    .line 54
    .line 55
    invoke-static {p3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-interface {p2, p3, v1}, Lzk;->dt(Landroid/hardware/camera2/CameraCharacteristics$Key;Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    check-cast p2, Ljava/lang/Integer;

    .line 63
    .line 64
    iput-object p2, p0, Lvl;->e:Ljava/lang/Integer;

    .line 65
    .line 66
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    sget-object p3, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_MAX_REGIONS_AWB:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 71
    .line 72
    const-string v2, "CONTROL_MAX_REGIONS_AWB"

    .line 73
    .line 74
    invoke-static {p3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-interface {p2, p3, v1}, Lzk;->dt(Landroid/hardware/camera2/CameraCharacteristics$Key;Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p2

    .line 81
    check-cast p2, Ljava/lang/Integer;

    .line 82
    .line 83
    iput-object p2, p0, Lvl;->f:Ljava/lang/Integer;

    .line 84
    .line 85
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    sget-object p2, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_AE_AVAILABLE_MODES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 90
    .line 91
    const-string p3, "CONTROL_AE_AVAILABLE_MODES"

    .line 92
    .line 93
    invoke-static {p2, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-interface {p1, p2}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    check-cast p1, [I

    .line 101
    .line 102
    if-eqz p1, :cond_0

    .line 103
    .line 104
    new-instance p2, Ljava/util/ArrayList;

    .line 105
    .line 106
    array-length p3, p1

    .line 107
    invoke-direct {p2, p3}, Ljava/util/ArrayList;-><init>(I)V

    .line 108
    .line 109
    .line 110
    move v1, v0

    .line 111
    :goto_0
    if-ge v1, p3, :cond_0

    .line 112
    .line 113
    aget v2, p1, v1

    .line 114
    .line 115
    sget-object v3, Lyg;->a:Ljava/util/List;

    .line 116
    .line 117
    invoke-static {v2}, Ljz;->V(I)Lyg;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    invoke-interface {p2, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    add-int/lit8 v1, v1, 0x1

    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_0
    iget-object p1, p0, Lvl;->a:Lth;

    .line 128
    .line 129
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    sget-object p2, Landroid/hardware/camera2/CameraCharacteristics;->CONTROL_AF_AVAILABLE_MODES:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 134
    .line 135
    const-string p3, "CONTROL_AF_AVAILABLE_MODES"

    .line 136
    .line 137
    invoke-static {p2, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    invoke-interface {p1, p2}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    check-cast p1, [I

    .line 145
    .line 146
    if-eqz p1, :cond_1

    .line 147
    .line 148
    new-instance p2, Ljava/util/ArrayList;

    .line 149
    .line 150
    array-length p3, p1

    .line 151
    invoke-direct {p2, p3}, Ljava/util/ArrayList;-><init>(I)V

    .line 152
    .line 153
    .line 154
    :goto_1
    if-ge v0, p3, :cond_1

    .line 155
    .line 156
    aget v1, p1, v0

    .line 157
    .line 158
    sget-object v2, Lyh;->a:Ljava/util/List;

    .line 159
    .line 160
    invoke-static {v1}, Ljz;->U(I)Lyh;

    .line 161
    .line 162
    .line 163
    move-result-object v1

    .line 164
    invoke-interface {p2, v1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 165
    .line 166
    .line 167
    add-int/lit8 v0, v0, 0x1

    .line 168
    .line 169
    goto :goto_1

    .line 170
    :cond_1
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 171
    .line 172
    const/4 p2, 0x0

    .line 173
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 174
    .line 175
    .line 176
    iput-object p1, p0, Lvl;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 177
    .line 178
    return-void
.end method


# virtual methods
.method public final dq()V
    .locals 5

    .line 1
    new-instance v0, Ladby;

    .line 2
    .line 3
    invoke-direct {v0}, Ladby;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lvl;->c:Lwu;

    .line 7
    .line 8
    if-eqz v1, :cond_5

    .line 9
    .line 10
    iget-object v2, p0, Lvl;->h:Ladby;

    .line 11
    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    new-instance v3, Lakk;

    .line 15
    .line 16
    const-string v4, "Cancelled by another cancelFocusAndMetering()"

    .line 17
    .line 18
    invoke-direct {v3, v4}, Lakk;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v2, v3}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 22
    .line 23
    .line 24
    :cond_0
    iput-object v0, p0, Lvl;->h:Ladby;

    .line 25
    .line 26
    iget-object v2, p0, Lvl;->g:Ljava/util/concurrent/atomic/AtomicReference;

    .line 27
    .line 28
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    check-cast v3, Ladco;

    .line 33
    .line 34
    const/4 v4, 0x0

    .line 35
    if-eqz v3, :cond_1

    .line 36
    .line 37
    invoke-interface {v3, v4}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    invoke-static {v2, v3}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    iget-object v2, p0, Lvl;->b:Lwb;

    .line 44
    .line 45
    iget-object v3, v2, Lwb;->b:Ljava/lang/Object;

    .line 46
    .line 47
    monitor-enter v3

    .line 48
    monitor-exit v3

    .line 49
    invoke-virtual {v2, v4}, Lwb;->i(Lahe;)Ladco;

    .line 50
    .line 51
    .line 52
    iget-object v2, p0, Lvl;->e:Ljava/lang/Integer;

    .line 53
    .line 54
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-lez v2, :cond_2

    .line 59
    .line 60
    sget-object v2, Lzc;->a:[Landroid/hardware/camera2/params/MeteringRectangle;

    .line 61
    .line 62
    sget-object v2, Lzc;->a:[Landroid/hardware/camera2/params/MeteringRectangle;

    .line 63
    .line 64
    invoke-static {v2}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    goto :goto_0

    .line 69
    :cond_2
    move-object v2, v4

    .line 70
    :goto_0
    iget-object v3, p0, Lvl;->d:Ljava/lang/Integer;

    .line 71
    .line 72
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    if-lez v3, :cond_3

    .line 77
    .line 78
    sget-object v3, Lzc;->a:[Landroid/hardware/camera2/params/MeteringRectangle;

    .line 79
    .line 80
    sget-object v3, Lzc;->a:[Landroid/hardware/camera2/params/MeteringRectangle;

    .line 81
    .line 82
    invoke-static {v3}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    goto :goto_1

    .line 87
    :cond_3
    move-object v3, v4

    .line 88
    :goto_1
    iget-object p0, p0, Lvl;->f:Ljava/lang/Integer;

    .line 89
    .line 90
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-lez p0, :cond_4

    .line 95
    .line 96
    sget-object p0, Lzc;->a:[Landroid/hardware/camera2/params/MeteringRectangle;

    .line 97
    .line 98
    sget-object p0, Lzc;->a:[Landroid/hardware/camera2/params/MeteringRectangle;

    .line 99
    .line 100
    invoke-static {p0}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    :cond_4
    invoke-interface {v1, v2, v3, v4}, Lwu;->d(Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ladco;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    new-instance v1, Ltc;

    .line 109
    .line 110
    const/16 v2, 0x8

    .line 111
    .line 112
    invoke-direct {v1, v0, v2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 113
    .line 114
    .line 115
    invoke-interface {p0, v1}, Ladco;->z(Lacxs;)V

    .line 116
    .line 117
    .line 118
    goto :goto_2

    .line 119
    :cond_5
    new-instance p0, Lakk;

    .line 120
    .line 121
    const-string v1, "Camera is not active."

    .line 122
    .line 123
    invoke-direct {p0, v1}, Lakk;-><init>(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v0, p0}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 127
    .line 128
    .line 129
    :goto_2
    return-void
.end method

.method public final dr(Lwu;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lvl;->c:Lwu;

    .line 2
    .line 3
    return-void
.end method
