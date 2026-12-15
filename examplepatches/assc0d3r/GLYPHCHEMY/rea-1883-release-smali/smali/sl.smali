.class public final Lsl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 44
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object v0, Lro;->a:Lya;

    const-class v0, Landroidx/camera/camera2/compat/quirk/ExtraCroppingQuirk;

    invoke-static {v0}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object v0

    check-cast v0, Landroidx/camera/camera2/compat/quirk/ExtraCroppingQuirk;

    iput-object v0, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/app/admin/DevicePolicyManager;)V
    .locals 1

    .line 43
    const-string v0, "devicePolicyManager"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;[B)V
    .locals 0

    .line 46
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-class p2, Landroid/app/KeyguardManager;

    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/Class;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Landroid/app/KeyguardManager;

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;)V
    .locals 0

    .line 29
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;[B)V
    .locals 0

    .line 30
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/String;)V
    .locals 1

    .line 31
    const-string v0, "cameraId"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/Map;)V
    .locals 0

    .line 41
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-static {p1}, Lwze;->i(Ljava/util/Map;)Lwze;

    move-result-object p1

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Llhc;)V
    .locals 1

    .line 32
    const-string v0, "singleLocaleHandlerFactory"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lsxq;)V
    .locals 1

    .line 33
    const-string v0, "interactionManager"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lsxq;[B)V
    .locals 0

    if-nez p1, :cond_0

    .line 37
    const-string p2, "interactionManager"

    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    :cond_0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 42
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lro;->a:Lya;

    const-class p1, Landroidx/camera/camera2/compat/quirk/SmallDisplaySizeQuirk;

    invoke-static {p1}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object p1

    check-cast p1, Landroidx/camera/camera2/compat/quirk/SmallDisplaySizeQuirk;

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B)V
    .locals 0

    .line 38
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ladno;

    invoke-direct {p1}, Ladno;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B[B)V
    .locals 0

    .line 34
    new-instance p1, Lsl;

    const/4 p2, 0x0

    invoke-direct {p1, p2, p2}, Lsl;-><init>([B[C)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[B[C)V
    .locals 0

    .line 39
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ljava/util/concurrent/atomic/AtomicInteger;

    const/4 p2, 0x0

    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[C)V
    .locals 0

    .line 35
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Lbv;

    const/4 p2, 0x4

    invoke-direct {p1, p2}, Lbv;-><init>(I)V

    new-instance p2, Lacto;

    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    iput-object p2, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([B[S)V
    .locals 0

    .line 45
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Lazo;

    invoke-direct {p1}, Lazo;-><init>()V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([C)V
    .locals 11

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Laid;

    .line 5
    .line 6
    const/4 v9, 0x0

    .line 7
    const/4 v10, 0x0

    .line 8
    const/4 v1, 0x0

    .line 9
    const/4 v2, 0x0

    .line 10
    const/4 v3, 0x0

    .line 11
    const/4 v4, 0x0

    .line 12
    const/4 v5, 0x0

    .line 13
    const/4 v6, 0x0

    .line 14
    const/4 v7, 0x0

    .line 15
    const/4 v8, 0x0

    .line 16
    invoke-direct/range {v0 .. v10}, Laid;-><init>(Lyg;Lyh;Lyj;Laac;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;)V

    .line 17
    .line 18
    .line 19
    sget-object p1, Ladbh;->a:Ladbh;

    .line 20
    .line 21
    new-instance v1, Ladbg;

    .line 22
    .line 23
    invoke-direct {v1, v0, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 24
    .line 25
    .line 26
    iput-object v1, p0, Lsl;->a:Ljava/lang/Object;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>([C[B)V
    .locals 0

    .line 36
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Lkpp;

    const/4 p2, 0x0

    invoke-direct {p1, p2, p2}, Lkpp;-><init>([B[B)V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([I)V
    .locals 2

    .line 47
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Ljava/util/concurrent/atomic/AtomicLong;

    const-wide/16 v0, 0x1

    invoke-direct {p1, v0, v1}, Ljava/util/concurrent/atomic/AtomicLong;-><init>(J)V

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([S)V
    .locals 0

    .line 40
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    sget-object p1, Lro;->a:Lya;

    const-class p1, Landroidx/camera/camera2/compat/quirk/CloseCameraDeviceOnCameraGraphCloseQuirk;

    invoke-static {p1}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object p1

    check-cast p1, Landroidx/camera/camera2/compat/quirk/CloseCameraDeviceOnCameraGraphCloseQuirk;

    iput-object p1, p0, Lsl;->a:Ljava/lang/Object;

    return-void
.end method

.method public static final l(Lojj;Lopb;Lacxs;)Lopb;
    .locals 2

    .line 1
    const-string v0, "event"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lojj;->a()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/16 v1, -0x27ff

    .line 11
    .line 12
    if-ne v0, v1, :cond_0

    .line 13
    .line 14
    const-class v0, Landroid/view/MotionEvent;

    .line 15
    .line 16
    invoke-virtual {p0, v0, v1}, Lojj;->h(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Landroid/view/MotionEvent;

    .line 21
    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    :try_start_0
    invoke-interface {p2, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    check-cast p1, Lopb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 29
    .line 30
    invoke-virtual {p0}, Landroid/view/MotionEvent;->recycle()V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :catchall_0
    move-exception p1

    .line 35
    invoke-virtual {p0}, Landroid/view/MotionEvent;->recycle()V

    .line 36
    .line 37
    .line 38
    throw p1

    .line 39
    :cond_0
    :goto_0
    return-object p1
.end method


# virtual methods
.method public final a()Laid;
    .locals 0

    .line 1
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ladbg;

    .line 4
    .line 5
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast p0, Laid;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b()Ljava/util/Map;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lsl;->a()Laid;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "<this>"

    .line 6
    .line 7
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 11
    .line 12
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Laid;->a:Lyg;

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    sget-object v2, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 20
    .line 21
    const-string v3, "CONTROL_AE_MODE"

    .line 22
    .line 23
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    iget v1, v1, Lyg;->b:I

    .line 27
    .line 28
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    :cond_0
    iget-object v1, p0, Laid;->b:Lyh;

    .line 36
    .line 37
    if-eqz v1, :cond_1

    .line 38
    .line 39
    sget-object v2, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AF_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 40
    .line 41
    const-string v3, "CONTROL_AF_MODE"

    .line 42
    .line 43
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iget v1, v1, Lyh;->b:I

    .line 47
    .line 48
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    :cond_1
    iget-object v1, p0, Laid;->c:Lyj;

    .line 56
    .line 57
    if-eqz v1, :cond_2

    .line 58
    .line 59
    sget-object v2, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AWB_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 60
    .line 61
    const-string v3, "CONTROL_AWB_MODE"

    .line 62
    .line 63
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    iget v1, v1, Lyj;->b:I

    .line 67
    .line 68
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    :cond_2
    iget-object v1, p0, Laid;->d:Laac;

    .line 76
    .line 77
    if-eqz v1, :cond_3

    .line 78
    .line 79
    sget-object v2, Landroid/hardware/camera2/CaptureRequest;->FLASH_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 80
    .line 81
    const-string v3, "FLASH_MODE"

    .line 82
    .line 83
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    iget v1, v1, Laac;->a:I

    .line 87
    .line 88
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    invoke-interface {v0, v2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    :cond_3
    iget-object v1, p0, Laid;->e:Ljava/util/List;

    .line 96
    .line 97
    const/4 v2, 0x0

    .line 98
    if-eqz v1, :cond_4

    .line 99
    .line 100
    sget-object v3, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_REGIONS:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 101
    .line 102
    const-string v4, "CONTROL_AE_REGIONS"

    .line 103
    .line 104
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    new-array v4, v2, [Landroid/hardware/camera2/params/MeteringRectangle;

    .line 108
    .line 109
    invoke-interface {v1, v4}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    invoke-interface {v0, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    :cond_4
    iget-object v1, p0, Laid;->f:Ljava/util/List;

    .line 117
    .line 118
    if-eqz v1, :cond_5

    .line 119
    .line 120
    sget-object v3, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AF_REGIONS:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 121
    .line 122
    const-string v4, "CONTROL_AF_REGIONS"

    .line 123
    .line 124
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    new-array v4, v2, [Landroid/hardware/camera2/params/MeteringRectangle;

    .line 128
    .line 129
    invoke-interface {v1, v4}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    invoke-interface {v0, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    :cond_5
    iget-object v1, p0, Laid;->g:Ljava/util/List;

    .line 137
    .line 138
    if-eqz v1, :cond_6

    .line 139
    .line 140
    sget-object v3, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AWB_REGIONS:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 141
    .line 142
    const-string v4, "CONTROL_AWB_REGIONS"

    .line 143
    .line 144
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    new-array v2, v2, [Landroid/hardware/camera2/params/MeteringRectangle;

    .line 148
    .line 149
    invoke-interface {v1, v2}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v1

    .line 153
    invoke-interface {v0, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 154
    .line 155
    .line 156
    :cond_6
    iget-object v1, p0, Laid;->h:Ljava/lang/Boolean;

    .line 157
    .line 158
    if-eqz v1, :cond_7

    .line 159
    .line 160
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 161
    .line 162
    .line 163
    sget-object v1, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AE_LOCK:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 164
    .line 165
    const-string v2, "CONTROL_AE_LOCK"

    .line 166
    .line 167
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 171
    .line 172
    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    :cond_7
    iget-object p0, p0, Laid;->j:Ljava/lang/Boolean;

    .line 176
    .line 177
    if-eqz p0, :cond_8

    .line 178
    .line 179
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 180
    .line 181
    .line 182
    sget-object p0, Landroid/hardware/camera2/CaptureRequest;->CONTROL_AWB_LOCK:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 183
    .line 184
    const-string v1, "CONTROL_AWB_LOCK"

    .line 185
    .line 186
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 190
    .line 191
    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    :cond_8
    return-object v0
.end method

.method public final c(Lyg;Lyh;Lyj;Laac;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;)V
    .locals 14

    :goto_0
    iget-object v0, p0, Lsl;->a:Ljava/lang/Object;

    check-cast v0, Ladbg;

    .line 1
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    move-object v2, v1

    check-cast v2, Laid;

    if-nez p1, :cond_0

    iget-object v3, v2, Laid;->a:Lyg;

    move-object v4, v3

    goto :goto_1

    :cond_0
    move-object v4, p1

    :goto_1
    if-nez p2, :cond_1

    iget-object v3, v2, Laid;->b:Lyh;

    move-object v5, v3

    goto :goto_2

    :cond_1
    move-object/from16 v5, p2

    :goto_2
    if-nez p3, :cond_2

    iget-object v3, v2, Laid;->c:Lyj;

    move-object v6, v3

    goto :goto_3

    :cond_2
    move-object/from16 v6, p3

    :goto_3
    if-nez p4, :cond_3

    iget-object v3, v2, Laid;->d:Laac;

    move-object v7, v3

    goto :goto_4

    :cond_3
    move-object/from16 v7, p4

    :goto_4
    const/4 v3, 0x0

    const/4 v8, 0x1

    if-eqz p5, :cond_5

    .line 2
    invoke-interface/range {p5 .. p5}, Ljava/util/Collection;->isEmpty()Z

    move-result v9

    if-eq v8, v9, :cond_4

    move-object/from16 v9, p5

    goto :goto_5

    :cond_4
    move-object v9, v3

    :goto_5
    if-nez v9, :cond_6

    :cond_5
    iget-object v9, v2, Laid;->e:Ljava/util/List;

    :cond_6
    if-eqz p6, :cond_8

    .line 3
    invoke-interface/range {p6 .. p6}, Ljava/util/Collection;->isEmpty()Z

    move-result v10

    if-eq v8, v10, :cond_7

    move-object/from16 v10, p6

    goto :goto_6

    :cond_7
    move-object v10, v3

    :goto_6
    if-nez v10, :cond_9

    :cond_8
    iget-object v10, v2, Laid;->f:Ljava/util/List;

    :cond_9
    if-eqz p7, :cond_b

    .line 4
    invoke-interface/range {p7 .. p7}, Ljava/util/Collection;->isEmpty()Z

    move-result v11

    if-eq v8, v11, :cond_a

    move-object/from16 v3, p7

    :cond_a
    if-nez v3, :cond_c

    :cond_b
    iget-object v3, v2, Laid;->g:Ljava/util/List;

    :cond_c
    if-nez p8, :cond_d

    iget-object v8, v2, Laid;->h:Ljava/lang/Boolean;

    move-object v11, v8

    goto :goto_7

    :cond_d
    move-object/from16 v11, p8

    :goto_7
    if-nez p9, :cond_e

    iget-object v8, v2, Laid;->i:Ljava/lang/Boolean;

    move-object v12, v8

    goto :goto_8

    :cond_e
    move-object/from16 v12, p9

    :goto_8
    if-nez p10, :cond_f

    iget-object v2, v2, Laid;->j:Ljava/lang/Boolean;

    move-object v13, v2

    goto :goto_9

    :cond_f
    move-object/from16 v13, p10

    :goto_9
    move-object v8, v9

    move-object v9, v10

    move-object v10, v3

    new-instance v3, Laid;

    invoke-direct/range {v3 .. v13}, Laid;-><init>(Lyg;Lyh;Lyj;Laac;Ljava/util/List;Ljava/util/List;Ljava/util/List;Ljava/lang/Boolean;Ljava/lang/Boolean;Ljava/lang/Boolean;)V

    .line 5
    invoke-virtual {v0, v1, v3}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_10

    return-void

    :cond_10
    goto :goto_0
.end method

.method public final d()Landroid/os/Bundle;
    .locals 2

    .line 1
    new-instance v0, Landroid/os/Bundle;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    check-cast p0, Ljava/lang/Integer;

    .line 11
    .line 12
    const-string v1, "android.support.customtabs.extra.TOOLBAR_COLOR"

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    invoke-virtual {v0, v1, p0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-object v0
.end method

.method public final e(ZLjava/lang/String;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ltdz;

    .line 4
    .line 5
    iget-object p0, p0, Ltdz;->e:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lvqc;

    .line 12
    .line 13
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const/4 v0, 0x2

    .line 18
    new-array v0, v0, [Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    aput-object p1, v0, v1

    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    aput-object p2, v0, p1

    .line 25
    .line 26
    const-wide/16 p1, 0x1

    .line 27
    .line 28
    invoke-virtual {p0, p1, p2, v0}, Lvqc;->b(J[Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final f(I)V
    .locals 2

    .line 1
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ltdz;

    .line 4
    .line 5
    iget-object p0, p0, Ltdz;->c:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lvqc;

    .line 12
    .line 13
    int-to-long v0, p1

    .line 14
    const/4 p1, 0x0

    .line 15
    new-array p1, p1, [Ljava/lang/Object;

    .line 16
    .line 17
    invoke-virtual {p0, v0, v1, p1}, Lvqc;->b(J[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final g(I)V
    .locals 2

    .line 1
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ltdz;

    .line 4
    .line 5
    iget-object p0, p0, Ltdz;->d:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lvqc;

    .line 12
    .line 13
    int-to-long v0, p1

    .line 14
    const/4 p1, 0x0

    .line 15
    new-array p1, p1, [Ljava/lang/Object;

    .line 16
    .line 17
    invoke-virtual {p0, v0, v1, p1}, Lvqc;->b(J[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final h(ZLjava/lang/String;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ltdz;

    .line 4
    .line 5
    iget-object p0, p0, Ltdz;->f:Ljava/lang/Object;

    .line 6
    .line 7
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lvqc;

    .line 12
    .line 13
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    const/4 v0, 0x3

    .line 18
    new-array v0, v0, [Ljava/lang/Object;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    aput-object p1, v0, v1

    .line 22
    .line 23
    const/4 p1, 0x1

    .line 24
    aput-object p2, v0, p1

    .line 25
    .line 26
    const-string p1, "ERROR_TYPE_NONE"

    .line 27
    .line 28
    const/4 p2, 0x2

    .line 29
    aput-object p1, v0, p2

    .line 30
    .line 31
    const-wide/16 p1, 0x1

    .line 32
    .line 33
    invoke-virtual {p0, p1, p2, v0}, Lvqc;->b(J[Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    return-void
.end method

.method public final i()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Landroid/app/KeyguardManager;

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/app/KeyguardManager;->isKeyguardLocked()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final j(ILandroid/view/KeyCharacterMap;Lzdi;)V
    .locals 1

    .line 1
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lpxc;

    .line 6
    .line 7
    invoke-direct {v0, p2, p3}, Lpxc;-><init>(Landroid/view/KeyCharacterMap;Lzdi;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lbar;

    .line 13
    .line 14
    invoke-virtual {p0, p1, v0}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final k(Landroid/view/MotionEvent;Landroid/graphics/PointF;Landroid/graphics/PointF;Lj$/time/Duration;)Loqr;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    move-object/from16 v3, p3

    .line 8
    .line 9
    move-object/from16 v4, p4

    .line 10
    .line 11
    const-string v5, "motionEvent"

    .line 12
    .line 13
    invoke-static {v1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    const-string v5, "previousEventTime"

    .line 17
    .line 18
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    const/4 v5, 0x0

    .line 22
    invoke-static {v1, v5}, Loqe;->f(Landroid/view/MotionEvent;I)Landroid/graphics/PointF;

    .line 23
    .line 24
    .line 25
    move-result-object v6

    .line 26
    iget v7, v6, Landroid/graphics/PointF;->x:F

    .line 27
    .line 28
    iget v8, v3, Landroid/graphics/PointF;->x:F

    .line 29
    .line 30
    sub-float/2addr v7, v8

    .line 31
    iget v8, v6, Landroid/graphics/PointF;->y:F

    .line 32
    .line 33
    iget v3, v3, Landroid/graphics/PointF;->y:F

    .line 34
    .line 35
    sub-float/2addr v8, v3

    .line 36
    float-to-double v9, v7

    .line 37
    float-to-double v11, v8

    .line 38
    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->hypot(DD)D

    .line 39
    .line 40
    .line 41
    move-result-wide v9

    .line 42
    double-to-float v3, v9

    .line 43
    iget v9, v2, Landroid/graphics/PointF;->x:F

    .line 44
    .line 45
    add-float/2addr v9, v7

    .line 46
    invoke-static {}, Ltsh;->w()I

    .line 47
    .line 48
    .line 49
    move-result v7

    .line 50
    int-to-float v7, v7

    .line 51
    const/4 v10, 0x0

    .line 52
    invoke-static {v9, v10, v7}, Lacyo;->q(FFF)F

    .line 53
    .line 54
    .line 55
    move-result v7

    .line 56
    iget v2, v2, Landroid/graphics/PointF;->y:F

    .line 57
    .line 58
    add-float/2addr v2, v8

    .line 59
    invoke-static {}, Ltsh;->u()I

    .line 60
    .line 61
    .line 62
    move-result v8

    .line 63
    int-to-float v8, v8

    .line 64
    invoke-static {v2, v10, v8}, Lacyo;->q(FFF)F

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    new-instance v8, Landroid/graphics/PointF;

    .line 69
    .line 70
    invoke-direct {v8, v7, v2}, Landroid/graphics/PointF;-><init>(FF)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getEventTime()J

    .line 74
    .line 75
    .line 76
    move-result-wide v1

    .line 77
    invoke-static {v1, v2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    const-string v2, "ofMillis(...)"

    .line 82
    .line 83
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v1, v4}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    const-string v4, "minus(...)"

    .line 91
    .line 92
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 96
    .line 97
    .line 98
    move-result-wide v11

    .line 99
    const-wide/16 v13, 0x0

    .line 100
    .line 101
    cmp-long v4, v11, v13

    .line 102
    .line 103
    if-lez v4, :cond_0

    .line 104
    .line 105
    float-to-double v11, v3

    .line 106
    iget-object v4, v0, Lsl;->a:Ljava/lang/Object;

    .line 107
    .line 108
    check-cast v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 109
    .line 110
    iget-object v4, v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->y:Landroid/content/Context;

    .line 111
    .line 112
    const-string v7, "context"

    .line 113
    .line 114
    invoke-static {v4, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    invoke-static {v11, v12, v4}, Loqe;->c(DLandroid/content/Context;)D

    .line 118
    .line 119
    .line 120
    move-result-wide v11

    .line 121
    const-string v4, "<this>"

    .line 122
    .line 123
    invoke-static {v2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    sget v4, Lxzb;->a:I

    .line 127
    .line 128
    invoke-virtual {v2}, Lj$/time/Duration;->getSeconds()J

    .line 129
    .line 130
    .line 131
    move-result-wide v13

    .line 132
    long-to-double v13, v13

    .line 133
    invoke-virtual {v2}, Lj$/time/Duration;->getNano()I

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    move/from16 p3, v10

    .line 138
    .line 139
    move-wide/from16 p1, v11

    .line 140
    .line 141
    int-to-double v10, v2

    .line 142
    const-wide v15, 0x41cdcd6500000000L    # 1.0E9

    .line 143
    .line 144
    .line 145
    .line 146
    .line 147
    div-double/2addr v10, v15

    .line 148
    add-double/2addr v13, v10

    .line 149
    div-double v11, p1, v13

    .line 150
    .line 151
    goto :goto_0

    .line 152
    :cond_0
    move/from16 p3, v10

    .line 153
    .line 154
    const-wide/16 v11, 0x0

    .line 155
    .line 156
    :goto_0
    iget-object v0, v0, Lsl;->a:Ljava/lang/Object;

    .line 157
    .line 158
    invoke-static {v11, v12}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    move-object v4, v0

    .line 163
    check-cast v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 164
    .line 165
    iget-object v7, v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->g:Look;

    .line 166
    .line 167
    invoke-virtual {v7, v2}, Look;->c(Ljava/lang/Double;)V

    .line 168
    .line 169
    .line 170
    invoke-virtual {v7, v8}, Look;->d(Landroid/graphics/PointF;)V

    .line 171
    .line 172
    .line 173
    sget v2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 174
    .line 175
    const/16 v7, 0x22

    .line 176
    .line 177
    if-lt v2, v7, :cond_3

    .line 178
    .line 179
    iget-object v2, v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->h:Lope;

    .line 180
    .line 181
    const/4 v7, 0x0

    .line 182
    if-eqz v2, :cond_1

    .line 183
    .line 184
    iget-object v2, v2, Lope;->f:Lpfx;

    .line 185
    .line 186
    goto :goto_1

    .line 187
    :cond_1
    move-object v2, v7

    .line 188
    :goto_1
    if-eqz v2, :cond_2

    .line 189
    .line 190
    invoke-virtual {v2}, Lpfx;->n()Z

    .line 191
    .line 192
    .line 193
    move-result v2

    .line 194
    if-nez v2, :cond_3

    .line 195
    .line 196
    :cond_2
    new-instance v2, Landroid/graphics/RectF;

    .line 197
    .line 198
    iget v9, v8, Landroid/graphics/PointF;->x:F

    .line 199
    .line 200
    const/high16 v10, -0x3d380000    # -100.0f

    .line 201
    .line 202
    add-float/2addr v9, v10

    .line 203
    iget v13, v8, Landroid/graphics/PointF;->y:F

    .line 204
    .line 205
    add-float/2addr v13, v10

    .line 206
    iget v10, v8, Landroid/graphics/PointF;->x:F

    .line 207
    .line 208
    const/high16 v14, 0x42c80000    # 100.0f

    .line 209
    .line 210
    add-float/2addr v10, v14

    .line 211
    iget v15, v8, Landroid/graphics/PointF;->y:F

    .line 212
    .line 213
    add-float/2addr v15, v14

    .line 214
    invoke-direct {v2, v9, v13, v10, v15}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 215
    .line 216
    .line 217
    iget-object v9, v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->e:Ljava/util/concurrent/Executor;

    .line 218
    .line 219
    iget-object v10, v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->p:Lpfg;

    .line 220
    .line 221
    if-eqz v10, :cond_3

    .line 222
    .line 223
    new-instance v13, Lnwe;

    .line 224
    .line 225
    const/16 v14, 0xa

    .line 226
    .line 227
    invoke-direct {v13, v8, v0, v14, v7}, Lnwe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 228
    .line 229
    .line 230
    invoke-interface {v10, v2, v9, v13}, Lpfg;->c(Landroid/graphics/RectF;Ljava/util/concurrent/Executor;Ljava/util/function/Consumer;)V

    .line 231
    .line 232
    .line 233
    :cond_3
    iget-object v0, v4, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->j:Lopb;

    .line 234
    .line 235
    instance-of v0, v0, Loqs;

    .line 236
    .line 237
    const/4 v2, 0x1

    .line 238
    if-eqz v0, :cond_4

    .line 239
    .line 240
    sget-object v0, Loou;->m:Lomh;

    .line 241
    .line 242
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    check-cast v0, Ljava/lang/Number;

    .line 247
    .line 248
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 249
    .line 250
    .line 251
    move-result-wide v9

    .line 252
    cmpl-double v0, v11, v9

    .line 253
    .line 254
    if-ltz v0, :cond_5

    .line 255
    .line 256
    goto :goto_2

    .line 257
    :cond_4
    sget-object v0, Loou;->k:Lomh;

    .line 258
    .line 259
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    check-cast v0, Ljava/lang/Number;

    .line 264
    .line 265
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 266
    .line 267
    .line 268
    move-result-wide v9

    .line 269
    cmpl-double v0, v11, v9

    .line 270
    .line 271
    if-lez v0, :cond_5

    .line 272
    .line 273
    :goto_2
    move v5, v2

    .line 274
    :cond_5
    cmpl-float v0, v3, p3

    .line 275
    .line 276
    if-lez v0, :cond_6

    .line 277
    .line 278
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;->L()V

    .line 279
    .line 280
    .line 281
    :cond_6
    new-instance v0, Loqr;

    .line 282
    .line 283
    invoke-direct {v0, v8, v6, v5, v1}, Loqr;-><init>(Landroid/graphics/PointF;Landroid/graphics/PointF;ZLj$/time/Duration;)V

    .line 284
    .line 285
    .line 286
    return-object v0
.end method

.method public final m()V
    .locals 0

    .line 1
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lkpp;

    .line 4
    .line 5
    invoke-virtual {p0}, Lkpp;->g()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final n(Lpqu;)Lmnd;
    .locals 2

    .line 1
    invoke-virtual {p1}, Lpqu;->n()Lmnj;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lmnf;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p0, p1, v1}, Lmnf;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    new-instance v1, Ljava/lang/StringBuilder;

    .line 22
    .line 23
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 27
    .line 28
    .line 29
    const-string p0, " as "

    .line 30
    .line 31
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-static {v0, p0}, Lkwf;->h(Lmnd;Ljava/lang/String;)Lmnn;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0
.end method

.method public final o()Lnyp;
    .locals 1

    .line 1
    new-instance v0, Lnyp;

    .line 2
    .line 3
    iget-object p0, p0, Lsl;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lnyp;-><init>(Lmnd;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method
