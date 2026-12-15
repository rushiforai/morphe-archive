.class public final Lte;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lvy;

.field final synthetic b:Lagb;


# direct methods
.method public constructor <init>(Lagb;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lte;->b:Lagb;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance p1, Lvy;

    .line 7
    .line 8
    invoke-direct {p1}, Landroid/hardware/camera2/CameraCaptureSession;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lte;->a:Lvy;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;IZ)Ljava/util/List;
    .locals 3

    .line 1
    iget-object p0, p0, Lte;->b:Lagb;

    .line 2
    .line 3
    iget-object v0, p0, Lagb;->c:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lagb;->e:Ljava/lang/Object;

    .line 7
    .line 8
    new-instance v2, Lzg;

    .line 9
    .line 10
    invoke-direct {v2, p2}, Lzg;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    check-cast p2, Lefl;

    .line 18
    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    iget-object p2, p2, Lefl;->b:Ljava/lang/Object;

    .line 22
    .line 23
    if-nez p2, :cond_4

    .line 24
    .line 25
    :cond_0
    if-eqz p3, :cond_3

    .line 26
    .line 27
    iget-object p2, p0, Lagb;->f:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lagb;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    const/4 p1, 0x0

    .line 34
    if-eqz p0, :cond_1

    .line 35
    .line 36
    new-instance p3, Laju;

    .line 37
    .line 38
    invoke-direct {p3, p0}, Laju;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    move-object p3, p1

    .line 43
    :goto_0
    invoke-interface {p2, p3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lapc;

    .line 48
    .line 49
    if-eqz p0, :cond_2

    .line 50
    .line 51
    iget-object p0, p0, Lapc;->b:Ljava/lang/Object;

    .line 52
    .line 53
    move-object p2, p0

    .line 54
    goto :goto_1

    .line 55
    :cond_2
    move-object p2, p1

    .line 56
    :goto_1
    if-nez p2, :cond_4

    .line 57
    .line 58
    sget-object p2, Lacuo;->a:Lacuo;

    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_3
    sget-object p2, Lacuo;->a:Lacuo;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 62
    .line 63
    :cond_4
    :goto_2
    monitor-exit v0

    .line 64
    return-object p2

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    monitor-exit v0

    .line 67
    throw p0
.end method

.method public final b(Ljava/lang/String;I)V
    .locals 3

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lte;->b:Lagb;

    .line 7
    .line 8
    iget-object v0, p1, Lagb;->c:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v0

    .line 11
    :try_start_0
    iget-object p1, p1, Lagb;->e:Ljava/lang/Object;

    .line 12
    .line 13
    new-instance v1, Lzg;

    .line 14
    .line 15
    invoke-direct {v1, p2}, Lzg;-><init>(I)V

    .line 16
    .line 17
    .line 18
    invoke-interface {p1, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    check-cast p2, Lefl;

    .line 23
    .line 24
    if-eqz p2, :cond_1

    .line 25
    .line 26
    iget-boolean v1, p2, Lefl;->a:Z

    .line 27
    .line 28
    if-nez v1, :cond_0

    .line 29
    .line 30
    invoke-interface {p1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    new-instance v1, Ltc;

    .line 35
    .line 36
    const/4 v2, 0x5

    .line 37
    invoke-direct {v1, p2, v2}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-static {p1, v1}, Lzws;->aE(Ljava/lang/Iterable;Lacxs;)V

    .line 41
    .line 42
    .line 43
    :cond_0
    iget-object p1, p2, Lefl;->b:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 44
    .line 45
    monitor-exit v0

    .line 46
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 51
    .line 52
    .line 53
    move-result p2

    .line 54
    if-eqz p2, :cond_2

    .line 55
    .line 56
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    check-cast p2, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 61
    .line 62
    iget-object v0, p0, Lte;->a:Lvy;

    .line 63
    .line 64
    invoke-virtual {p2, v0}, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;->onClosed(Landroid/hardware/camera2/CameraCaptureSession;)V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    monitor-exit v0

    .line 69
    :cond_2
    return-void

    .line 70
    :catchall_0
    move-exception p0

    .line 71
    monitor-exit v0

    .line 72
    throw p0
.end method

.method public final c(Ljava/lang/String;I)V
    .locals 1

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    invoke-virtual {p0, p1, p2, v0}, Lte;->a(Ljava/lang/String;IZ)Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p2

    .line 25
    check-cast p2, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 26
    .line 27
    iget-object v0, p0, Lte;->a:Lvy;

    .line 28
    .line 29
    invoke-virtual {p2, v0}, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;->onConfigureFailed(Landroid/hardware/camera2/CameraCaptureSession;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    return-void
.end method

.method public final d(Ljava/lang/String;I)V
    .locals 10

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lte;->b:Lagb;

    .line 7
    .line 8
    iget-object v1, v0, Lagb;->c:Ljava/lang/Object;

    .line 9
    .line 10
    monitor-enter v1

    .line 11
    :try_start_0
    invoke-virtual {v0, p1}, Lagb;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iget-object v2, v0, Lagb;->f:Ljava/lang/Object;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    new-instance v4, Laju;

    .line 21
    .line 22
    invoke-direct {v4, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    move-object v4, v3

    .line 27
    :goto_0
    invoke-interface {v2, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    check-cast v2, Lapc;

    .line 32
    .line 33
    if-eqz v2, :cond_a

    .line 34
    .line 35
    iget-object v4, v0, Lagb;->e:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-interface {v4}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    new-instance v6, Ltc;

    .line 42
    .line 43
    const/4 v7, 0x6

    .line 44
    invoke-direct {v6, p1, v7}, Ltc;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-static {v5, v6}, Lzws;->aE(Ljava/lang/Iterable;Lacxs;)V

    .line 48
    .line 49
    .line 50
    invoke-interface {v4}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    invoke-interface {v5}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v5

    .line 58
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    const/4 v7, 0x1

    .line 63
    const/4 v8, 0x0

    .line 64
    if-eqz v6, :cond_4

    .line 65
    .line 66
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v6

    .line 70
    check-cast v6, Lefl;

    .line 71
    .line 72
    iget-object v9, v6, Lefl;->c:Ljava/lang/Object;

    .line 73
    .line 74
    if-nez v9, :cond_1

    .line 75
    .line 76
    if-nez p1, :cond_2

    .line 77
    .line 78
    move v8, v7

    .line 79
    goto :goto_2

    .line 80
    :cond_1
    if-eqz p1, :cond_2

    .line 81
    .line 82
    invoke-static {v9, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    move-result v8

    .line 86
    :cond_2
    :goto_2
    if-eqz v8, :cond_3

    .line 87
    .line 88
    iput-boolean v7, v6, Lefl;->a:Z

    .line 89
    .line 90
    :cond_3
    goto :goto_1

    .line 91
    :cond_4
    iget-object v0, v0, Lagb;->d:Ljava/lang/Object;

    .line 92
    .line 93
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 102
    .line 103
    .line 104
    move-result v5

    .line 105
    if-eqz v5, :cond_9

    .line 106
    .line 107
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    check-cast v5, Ltf;

    .line 112
    .line 113
    iget-object v6, v5, Ltf;->a:Ljava/lang/String;

    .line 114
    .line 115
    if-nez v6, :cond_5

    .line 116
    .line 117
    if-nez p1, :cond_6

    .line 118
    .line 119
    move v6, v7

    .line 120
    goto :goto_4

    .line 121
    :cond_5
    if-nez p1, :cond_7

    .line 122
    .line 123
    :cond_6
    move v6, v8

    .line 124
    goto :goto_4

    .line 125
    :cond_7
    invoke-static {v6, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result v6

    .line 129
    :goto_4
    if-eqz v6, :cond_8

    .line 130
    .line 131
    iget-boolean v6, v5, Ltf;->d:Z

    .line 132
    .line 133
    if-nez v6, :cond_8

    .line 134
    .line 135
    iput-object v3, v5, Ltf;->c:Ljava/util/List;

    .line 136
    .line 137
    :cond_8
    goto :goto_3

    .line 138
    :cond_9
    new-instance v0, Lzg;

    .line 139
    .line 140
    invoke-direct {v0, p2}, Lzg;-><init>(I)V

    .line 141
    .line 142
    .line 143
    new-instance p2, Lefl;

    .line 144
    .line 145
    iget-object v2, v2, Lapc;->b:Ljava/lang/Object;

    .line 146
    .line 147
    invoke-direct {p2, p1, v2}, Lefl;-><init>(Ljava/lang/String;Ljava/util/List;)V

    .line 148
    .line 149
    .line 150
    invoke-interface {v4, v0, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 151
    .line 152
    .line 153
    monitor-exit v1

    .line 154
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    :goto_5
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 159
    .line 160
    .line 161
    move-result p2

    .line 162
    if-eqz p2, :cond_b

    .line 163
    .line 164
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object p2

    .line 168
    check-cast p2, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 169
    .line 170
    iget-object v0, p0, Lte;->a:Lvy;

    .line 171
    .line 172
    invoke-virtual {p2, v0}, Landroid/hardware/camera2/CameraCaptureSession$StateCallback;->onConfigured(Landroid/hardware/camera2/CameraCaptureSession;)V

    .line 173
    .line 174
    .line 175
    goto :goto_5

    .line 176
    :cond_a
    monitor-exit v1

    .line 177
    :cond_b
    return-void

    .line 178
    :catchall_0
    move-exception p0

    .line 179
    monitor-exit v1

    .line 180
    throw p0
.end method
