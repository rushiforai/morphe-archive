.class public final Lagb;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;

.field public final f:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 69
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/lang/Object;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v0, p0, Lagb;->c:Ljava/lang/Object;

    new-instance v0, Ljava/util/LinkedHashMap;

    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object v0, p0, Lagb;->f:Ljava/lang/Object;

    new-instance v0, Ljava/util/LinkedHashMap;

    .line 70
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object v0, p0, Lagb;->d:Ljava/lang/Object;

    new-instance v0, Ljava/util/LinkedHashMap;

    .line 71
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object v0, p0, Lagb;->e:Ljava/lang/Object;

    .line 72
    new-instance v0, Ltd;

    invoke-direct {v0, p0}, Ltd;-><init>(Lagb;)V

    iput-object v0, p0, Lagb;->b:Ljava/lang/Object;

    new-instance v0, Lte;

    .line 73
    invoke-direct {v0, p0}, Lte;-><init>(Lagb;)V

    iput-object v0, p0, Lagb;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lacxw;Lacxs;Lacxx;)V
    .locals 1

    .line 74
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lagb;->d:Ljava/lang/Object;

    iput-object p2, p0, Lagb;->a:Ljava/lang/Object;

    iput-object p3, p0, Lagb;->f:Ljava/lang/Object;

    sget-object p1, Ladbh;->a:Ladbh;

    new-instance p2, Ladbd;

    const/4 p3, 0x0

    invoke-direct {p2, p3, p1}, Ladbd;-><init>(ZLacyz;)V

    iput-object p2, p0, Lagb;->c:Ljava/lang/Object;

    new-instance p1, Ladp;

    const/4 p2, 0x3

    invoke-direct {p1, p0, p2}, Ladp;-><init>(Ljava/lang/Object;I)V

    const/4 p2, 0x2

    const v0, 0x7fffffff

    .line 75
    invoke-static {v0, p3, p1, p2}, Lacyz;->x(IILacxs;I)Ladgf;

    move-result-object p1

    iput-object p1, p0, Lagb;->e:Ljava/lang/Object;

    new-instance p1, Lacul;

    .line 76
    invoke-direct {p1}, Lacul;-><init>()V

    iput-object p1, p0, Lagb;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Laqp;Lzq;Lagb;Lpd;Lalb;)V
    .locals 1

    .line 77
    const-string v0, "context"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "cameraPipe"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lagb;->e:Ljava/lang/Object;

    iput-object p2, p0, Lagb;->f:Ljava/lang/Object;

    iput-object p3, p0, Lagb;->d:Ljava/lang/Object;

    iput-object p4, p0, Lagb;->b:Ljava/lang/Object;

    iput-object p5, p0, Lagb;->a:Ljava/lang/Object;

    iput-object p6, p0, Lagb;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/hardware/camera2/params/StreamConfigurationMap;Lzk;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lagb;->b:Ljava/lang/Object;

    .line 5
    .line 6
    new-instance v0, Lmbk;

    .line 7
    .line 8
    invoke-direct {v0, p2}, Lmbk;-><init>(Lzk;)V

    .line 9
    .line 10
    .line 11
    iput-object v0, p0, Lagb;->a:Ljava/lang/Object;

    .line 12
    .line 13
    const-string p2, "StreamConfigurationMapCompat"

    .line 14
    .line 15
    iput-object p2, p0, Lagb;->d:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 18
    .line 19
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object p2, p0, Lagb;->c:Ljava/lang/Object;

    .line 23
    .line 24
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 25
    .line 26
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 27
    .line 28
    .line 29
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 30
    .line 31
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 32
    .line 33
    .line 34
    new-instance p2, Lmk;

    .line 35
    .line 36
    const/16 v0, 0xf

    .line 37
    .line 38
    invoke-direct {p2, p0, v0}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    new-instance v0, Lacto;

    .line 42
    .line 43
    invoke-direct {v0, p2}, Lacto;-><init>(Lacxh;)V

    .line 44
    .line 45
    .line 46
    iput-object v0, p0, Lagb;->f:Ljava/lang/Object;

    .line 47
    .line 48
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 49
    .line 50
    const/16 v0, 0x22

    .line 51
    .line 52
    if-lt p2, v0, :cond_0

    .line 53
    .line 54
    new-instance p2, Lrj;

    .line 55
    .line 56
    invoke-direct {p2, p1}, Lrk;-><init>(Landroid/hardware/camera2/params/StreamConfigurationMap;)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    new-instance p2, Lrk;

    .line 61
    .line 62
    invoke-direct {p2, p1}, Lrk;-><init>(Landroid/hardware/camera2/params/StreamConfigurationMap;)V

    .line 63
    .line 64
    .line 65
    :goto_0
    iput-object p2, p0, Lagb;->e:Ljava/lang/Object;

    .line 66
    .line 67
    return-void
.end method

.method public constructor <init>(Lzf;Lzb;Lahy;Labl;Laii;Laalt;)V
    .locals 1

    .line 68
    const-string v0, "graphListener"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "streamGraph"

    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "surfaceTracker"

    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lagb;->a:Ljava/lang/Object;

    iput-object p2, p0, Lagb;->b:Ljava/lang/Object;

    iput-object p3, p0, Lagb;->d:Ljava/lang/Object;

    iput-object p4, p0, Lagb;->c:Ljava/lang/Object;

    iput-object p5, p0, Lagb;->e:Ljava/lang/Object;

    iput-object p6, p0, Lagb;->f:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lagb;->f:Ljava/lang/Object;

    .line 4
    .line 5
    new-instance v1, Laju;

    .line 6
    .line 7
    invoke-direct {v1, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0, v1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-nez v0, :cond_3

    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Lagb;->f:Ljava/lang/Object;

    .line 17
    .line 18
    const/4 v0, 0x0

    .line 19
    invoke-interface {p0, v0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-nez v1, :cond_1

    .line 24
    .line 25
    if-nez p1, :cond_3

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/util/Map;->size()I

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    const/4 v2, 0x1

    .line 32
    if-ne v1, v2, :cond_3

    .line 33
    .line 34
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-static {p0}, Lzws;->aS(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Laju;

    .line 43
    .line 44
    if-nez p0, :cond_2

    .line 45
    .line 46
    :cond_1
    move-object p1, v0

    .line 47
    goto :goto_0

    .line 48
    :cond_2
    iget-object p1, p0, Laju;->a:Ljava/lang/String;

    .line 49
    .line 50
    :cond_3
    :goto_0
    return-object p1
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lagb;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lagb;->f:Ljava/lang/Object;

    .line 5
    .line 6
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 7
    .line 8
    .line 9
    iget-object v1, p0, Lagb;->d:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lagb;->e:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 17
    .line 18
    .line 19
    monitor-exit v0

    .line 20
    return-void

    .line 21
    :catchall_0
    move-exception p0

    .line 22
    monitor-exit v0

    .line 23
    throw p0
.end method

.method public final c(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lagb;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lagb;->f:Ljava/lang/Object;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    new-instance v1, Laju;

    .line 9
    .line 10
    invoke-direct {v1, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    invoke-interface {p0, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-interface {p0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    .line 20
    :goto_0
    monitor-exit v0

    .line 21
    return-void

    .line 22
    :catchall_0
    move-exception p0

    .line 23
    monitor-exit v0

    .line 24
    throw p0
.end method

.method public final d()Landroid/hardware/camera2/params/StreamConfigurationMap;
    .locals 0

    .line 1
    iget-object p0, p0, Lagb;->e:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lrk;

    .line 4
    .line 5
    iget-object p0, p0, Lrk;->a:Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 6
    .line 7
    return-object p0
.end method

.method public final e()Ljava/util/Set;
    .locals 0

    .line 1
    iget-object p0, p0, Lagb;->f:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/util/Set;

    .line 8
    .line 9
    return-object p0
.end method

.method public final f(I)[Landroid/util/Size;
    .locals 22

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v2, p1

    .line 4
    .line 5
    invoke-virtual {v1}, Lagb;->e()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    invoke-interface {v0, v3}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    iget-object v0, v1, Lagb;->c:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-interface {v0, v3}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result v4

    .line 25
    if-eqz v4, :cond_1

    .line 26
    .line 27
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, [Landroid/util/Size;

    .line 32
    .line 33
    if-eqz v0, :cond_0

    .line 34
    .line 35
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, [Landroid/util/Size;

    .line 40
    .line 41
    return-object v0

    .line 42
    :cond_0
    const/4 v0, 0x0

    .line 43
    return-object v0

    .line 44
    :cond_1
    :try_start_0
    iget-object v0, v1, Lagb;->e:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast v0, Lrk;

    .line 47
    .line 48
    invoke-virtual {v0, v2}, Lrk;->b(I)[Landroid/util/Size;

    .line 49
    .line 50
    .line 51
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    goto :goto_0

    .line 53
    :catchall_0
    move-exception v0

    .line 54
    iget-object v3, v1, Lagb;->d:Ljava/lang/Object;

    .line 55
    .line 56
    const-string v4, "Failed to get output sizes for "

    .line 57
    .line 58
    invoke-static {v2, v4}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v3, Ljava/lang/String;

    .line 63
    .line 64
    invoke-static {v3, v4, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 65
    .line 66
    .line 67
    const/4 v0, 0x0

    .line 68
    :goto_0
    if-eqz v0, :cond_28

    .line 69
    .line 70
    array-length v3, v0

    .line 71
    if-eqz v3, :cond_28

    .line 72
    .line 73
    iget-object v3, v1, Lagb;->a:Ljava/lang/Object;

    .line 74
    .line 75
    invoke-static {v0}, Lacsp;->t([Ljava/lang/Object;)Ljava/util/List;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v3, Lmbk;

    .line 80
    .line 81
    iget-object v4, v3, Lmbk;->e:Ljava/lang/Object;

    .line 82
    .line 83
    const/16 v5, 0x2d0

    .line 84
    .line 85
    const/16 v6, 0x5a0

    .line 86
    .line 87
    const/16 v7, 0x22

    .line 88
    .line 89
    const/16 v8, 0x438

    .line 90
    .line 91
    const/4 v9, 0x2

    .line 92
    const/4 v10, 0x1

    .line 93
    const/4 v11, 0x0

    .line 94
    if-eqz v4, :cond_4

    .line 95
    .line 96
    if-ne v2, v7, :cond_3

    .line 97
    .line 98
    invoke-static {}, Lkz;->H()Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    if-eqz v2, :cond_2

    .line 103
    .line 104
    new-array v2, v9, [Landroid/util/Size;

    .line 105
    .line 106
    new-instance v4, Landroid/util/Size;

    .line 107
    .line 108
    invoke-direct {v4, v6, v8}, Landroid/util/Size;-><init>(II)V

    .line 109
    .line 110
    .line 111
    aput-object v4, v2, v11

    .line 112
    .line 113
    new-instance v4, Landroid/util/Size;

    .line 114
    .line 115
    const/16 v12, 0x3c0

    .line 116
    .line 117
    invoke-direct {v4, v12, v5}, Landroid/util/Size;-><init>(II)V

    .line 118
    .line 119
    .line 120
    aput-object v4, v2, v10

    .line 121
    .line 122
    move-object v4, v2

    .line 123
    move v2, v7

    .line 124
    goto :goto_1

    .line 125
    :cond_2
    move v2, v7

    .line 126
    :cond_3
    new-array v4, v11, [Landroid/util/Size;

    .line 127
    .line 128
    :goto_1
    array-length v12, v4

    .line 129
    if-eqz v12, :cond_4

    .line 130
    .line 131
    invoke-static {v0, v4}, Lzws;->aD(Ljava/util/Collection;[Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    :cond_4
    move v4, v2

    .line 135
    iget-object v12, v3, Lmbk;->a:Ljava/lang/Object;

    .line 136
    .line 137
    if-eqz v12, :cond_1e

    .line 138
    .line 139
    iget-object v14, v3, Lmbk;->d:Ljava/lang/Object;

    .line 140
    .line 141
    if-eqz v14, :cond_1e

    .line 142
    .line 143
    invoke-interface {v12}, Lzk;->b()Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v12

    .line 147
    const-string v14, "cameraId"

    .line 148
    .line 149
    invoke-static {v12, v14}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-static {}, Lkz;->L()Z

    .line 153
    .line 154
    .line 155
    move-result v14

    .line 156
    const-string v15, "0"

    .line 157
    .line 158
    if-eqz v14, :cond_6

    .line 159
    .line 160
    invoke-static {v12, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 161
    .line 162
    .line 163
    move-result v5

    .line 164
    if-eqz v5, :cond_5

    .line 165
    .line 166
    const/16 v5, 0x100

    .line 167
    .line 168
    if-ne v2, v5, :cond_5

    .line 169
    .line 170
    new-instance v5, Landroid/util/Size;

    .line 171
    .line 172
    const/16 v6, 0x1040

    .line 173
    .line 174
    const/16 v7, 0xc30

    .line 175
    .line 176
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 177
    .line 178
    .line 179
    new-array v6, v9, [Landroid/util/Size;

    .line 180
    .line 181
    aput-object v5, v6, v11

    .line 182
    .line 183
    new-instance v5, Landroid/util/Size;

    .line 184
    .line 185
    const/16 v7, 0xfa0

    .line 186
    .line 187
    const/16 v8, 0xbb8

    .line 188
    .line 189
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 190
    .line 191
    .line 192
    aput-object v5, v6, v10

    .line 193
    .line 194
    invoke-static {v6}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 195
    .line 196
    .line 197
    move-result-object v5

    .line 198
    goto :goto_2

    .line 199
    :cond_5
    sget-object v5, Lacuo;->a:Lacuo;

    .line 200
    .line 201
    goto :goto_2

    .line 202
    :cond_6
    invoke-static {}, Lkz;->M()Z

    .line 203
    .line 204
    .line 205
    move-result v14

    .line 206
    if-eqz v14, :cond_8

    .line 207
    .line 208
    invoke-static {v12, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result v5

    .line 212
    if-eqz v5, :cond_7

    .line 213
    .line 214
    const/16 v5, 0x100

    .line 215
    .line 216
    if-ne v2, v5, :cond_7

    .line 217
    .line 218
    new-instance v5, Landroid/util/Size;

    .line 219
    .line 220
    const/16 v6, 0x1040

    .line 221
    .line 222
    const/16 v7, 0xc30

    .line 223
    .line 224
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 225
    .line 226
    .line 227
    new-array v6, v9, [Landroid/util/Size;

    .line 228
    .line 229
    aput-object v5, v6, v11

    .line 230
    .line 231
    new-instance v5, Landroid/util/Size;

    .line 232
    .line 233
    const/16 v7, 0xfa0

    .line 234
    .line 235
    const/16 v8, 0xbb8

    .line 236
    .line 237
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 238
    .line 239
    .line 240
    aput-object v5, v6, v10

    .line 241
    .line 242
    invoke-static {v6}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 243
    .line 244
    .line 245
    move-result-object v5

    .line 246
    goto :goto_2

    .line 247
    :cond_7
    sget-object v5, Lacuo;->a:Lacuo;

    .line 248
    .line 249
    :goto_2
    move/from16 v16, v10

    .line 250
    .line 251
    goto :goto_3

    .line 252
    :cond_8
    invoke-static {}, Lkz;->J()Z

    .line 253
    .line 254
    .line 255
    move-result v14

    .line 256
    move/from16 v16, v10

    .line 257
    .line 258
    const/16 v10, 0x23

    .line 259
    .line 260
    if-eqz v14, :cond_b

    .line 261
    .line 262
    invoke-static {v12, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    move-result v6

    .line 266
    if-eqz v6, :cond_a

    .line 267
    .line 268
    if-eq v2, v7, :cond_9

    .line 269
    .line 270
    if-ne v2, v10, :cond_a

    .line 271
    .line 272
    :cond_9
    new-instance v6, Landroid/util/Size;

    .line 273
    .line 274
    invoke-direct {v6, v5, v5}, Landroid/util/Size;-><init>(II)V

    .line 275
    .line 276
    .line 277
    new-array v5, v9, [Landroid/util/Size;

    .line 278
    .line 279
    aput-object v6, v5, v11

    .line 280
    .line 281
    new-instance v6, Landroid/util/Size;

    .line 282
    .line 283
    const/16 v7, 0x190

    .line 284
    .line 285
    invoke-direct {v6, v7, v7}, Landroid/util/Size;-><init>(II)V

    .line 286
    .line 287
    .line 288
    aput-object v6, v5, v16

    .line 289
    .line 290
    invoke-static {v5}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 291
    .line 292
    .line 293
    move-result-object v5

    .line 294
    goto :goto_3

    .line 295
    :cond_a
    sget-object v5, Lacuo;->a:Lacuo;

    .line 296
    .line 297
    :goto_3
    move/from16 v18, v11

    .line 298
    .line 299
    goto/16 :goto_4

    .line 300
    .line 301
    :cond_b
    invoke-static {}, Lkz;->Q()Z

    .line 302
    .line 303
    .line 304
    move-result v14

    .line 305
    move/from16 v17, v9

    .line 306
    .line 307
    const/16 v9, 0x72c

    .line 308
    .line 309
    move/from16 v18, v11

    .line 310
    .line 311
    const/16 v11, 0x1020

    .line 312
    .line 313
    const/16 p1, 0x3

    .line 314
    .line 315
    const/4 v13, 0x7

    .line 316
    const/16 v19, 0x5

    .line 317
    .line 318
    const/16 v20, 0x4

    .line 319
    .line 320
    const/16 v21, 0x6

    .line 321
    .line 322
    const/16 v8, 0x990

    .line 323
    .line 324
    const/16 v5, 0xcc0

    .line 325
    .line 326
    const/16 v6, 0x800

    .line 327
    .line 328
    if-eqz v14, :cond_10

    .line 329
    .line 330
    invoke-static {v12, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 331
    .line 332
    .line 333
    move-result v14

    .line 334
    if-eqz v14, :cond_d

    .line 335
    .line 336
    if-eq v2, v7, :cond_c

    .line 337
    .line 338
    if-ne v2, v10, :cond_f

    .line 339
    .line 340
    new-instance v7, Landroid/util/Size;

    .line 341
    .line 342
    const/16 v10, 0x912

    .line 343
    .line 344
    invoke-direct {v7, v11, v10}, Landroid/util/Size;-><init>(II)V

    .line 345
    .line 346
    .line 347
    new-array v10, v13, [Landroid/util/Size;

    .line 348
    .line 349
    aput-object v7, v10, v18

    .line 350
    .line 351
    new-instance v7, Landroid/util/Size;

    .line 352
    .line 353
    const/16 v11, 0xc10

    .line 354
    .line 355
    invoke-direct {v7, v11, v11}, Landroid/util/Size;-><init>(II)V

    .line 356
    .line 357
    .line 358
    aput-object v7, v10, v16

    .line 359
    .line 360
    new-instance v7, Landroid/util/Size;

    .line 361
    .line 362
    invoke-direct {v7, v5, v8}, Landroid/util/Size;-><init>(II)V

    .line 363
    .line 364
    .line 365
    aput-object v7, v10, v17

    .line 366
    .line 367
    new-instance v7, Landroid/util/Size;

    .line 368
    .line 369
    invoke-direct {v7, v5, v9}, Landroid/util/Size;-><init>(II)V

    .line 370
    .line 371
    .line 372
    aput-object v7, v10, p1

    .line 373
    .line 374
    new-instance v5, Landroid/util/Size;

    .line 375
    .line 376
    const/16 v7, 0x600

    .line 377
    .line 378
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 379
    .line 380
    .line 381
    aput-object v5, v10, v20

    .line 382
    .line 383
    new-instance v5, Landroid/util/Size;

    .line 384
    .line 385
    const/16 v7, 0x480

    .line 386
    .line 387
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 388
    .line 389
    .line 390
    aput-object v5, v10, v19

    .line 391
    .line 392
    new-instance v5, Landroid/util/Size;

    .line 393
    .line 394
    const/16 v6, 0x438

    .line 395
    .line 396
    const/16 v7, 0x780

    .line 397
    .line 398
    invoke-direct {v5, v7, v6}, Landroid/util/Size;-><init>(II)V

    .line 399
    .line 400
    .line 401
    aput-object v5, v10, v21

    .line 402
    .line 403
    invoke-static {v10}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 404
    .line 405
    .line 406
    move-result-object v5

    .line 407
    goto/16 :goto_4

    .line 408
    .line 409
    :cond_c
    new-instance v7, Landroid/util/Size;

    .line 410
    .line 411
    const/16 v10, 0xc18

    .line 412
    .line 413
    invoke-direct {v7, v11, v10}, Landroid/util/Size;-><init>(II)V

    .line 414
    .line 415
    .line 416
    const/16 v10, 0x8

    .line 417
    .line 418
    new-array v10, v10, [Landroid/util/Size;

    .line 419
    .line 420
    aput-object v7, v10, v18

    .line 421
    .line 422
    new-instance v7, Landroid/util/Size;

    .line 423
    .line 424
    const/16 v12, 0x912

    .line 425
    .line 426
    invoke-direct {v7, v11, v12}, Landroid/util/Size;-><init>(II)V

    .line 427
    .line 428
    .line 429
    aput-object v7, v10, v16

    .line 430
    .line 431
    new-instance v7, Landroid/util/Size;

    .line 432
    .line 433
    const/16 v11, 0xc10

    .line 434
    .line 435
    invoke-direct {v7, v11, v11}, Landroid/util/Size;-><init>(II)V

    .line 436
    .line 437
    .line 438
    aput-object v7, v10, v17

    .line 439
    .line 440
    new-instance v7, Landroid/util/Size;

    .line 441
    .line 442
    invoke-direct {v7, v5, v8}, Landroid/util/Size;-><init>(II)V

    .line 443
    .line 444
    .line 445
    aput-object v7, v10, p1

    .line 446
    .line 447
    new-instance v7, Landroid/util/Size;

    .line 448
    .line 449
    invoke-direct {v7, v5, v9}, Landroid/util/Size;-><init>(II)V

    .line 450
    .line 451
    .line 452
    aput-object v7, v10, v20

    .line 453
    .line 454
    new-instance v5, Landroid/util/Size;

    .line 455
    .line 456
    const/16 v7, 0x600

    .line 457
    .line 458
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 459
    .line 460
    .line 461
    aput-object v5, v10, v19

    .line 462
    .line 463
    new-instance v5, Landroid/util/Size;

    .line 464
    .line 465
    const/16 v7, 0x480

    .line 466
    .line 467
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 468
    .line 469
    .line 470
    aput-object v5, v10, v21

    .line 471
    .line 472
    new-instance v5, Landroid/util/Size;

    .line 473
    .line 474
    const/16 v6, 0x438

    .line 475
    .line 476
    const/16 v7, 0x780

    .line 477
    .line 478
    invoke-direct {v5, v7, v6}, Landroid/util/Size;-><init>(II)V

    .line 479
    .line 480
    .line 481
    aput-object v5, v10, v13

    .line 482
    .line 483
    invoke-static {v10}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 484
    .line 485
    .line 486
    move-result-object v5

    .line 487
    goto/16 :goto_4

    .line 488
    .line 489
    :cond_d
    const-string v11, "1"

    .line 490
    .line 491
    invoke-static {v12, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 492
    .line 493
    .line 494
    move-result v11

    .line 495
    if-eqz v11, :cond_f

    .line 496
    .line 497
    if-eq v2, v7, :cond_e

    .line 498
    .line 499
    if-ne v2, v10, :cond_f

    .line 500
    .line 501
    :cond_e
    new-instance v7, Landroid/util/Size;

    .line 502
    .line 503
    invoke-direct {v7, v5, v8}, Landroid/util/Size;-><init>(II)V

    .line 504
    .line 505
    .line 506
    new-array v10, v13, [Landroid/util/Size;

    .line 507
    .line 508
    aput-object v7, v10, v18

    .line 509
    .line 510
    new-instance v7, Landroid/util/Size;

    .line 511
    .line 512
    invoke-direct {v7, v5, v9}, Landroid/util/Size;-><init>(II)V

    .line 513
    .line 514
    .line 515
    aput-object v7, v10, v16

    .line 516
    .line 517
    new-instance v5, Landroid/util/Size;

    .line 518
    .line 519
    invoke-direct {v5, v8, v8}, Landroid/util/Size;-><init>(II)V

    .line 520
    .line 521
    .line 522
    aput-object v5, v10, v17

    .line 523
    .line 524
    new-instance v5, Landroid/util/Size;

    .line 525
    .line 526
    const/16 v7, 0x780

    .line 527
    .line 528
    invoke-direct {v5, v7, v7}, Landroid/util/Size;-><init>(II)V

    .line 529
    .line 530
    .line 531
    aput-object v5, v10, p1

    .line 532
    .line 533
    new-instance v5, Landroid/util/Size;

    .line 534
    .line 535
    const/16 v8, 0x600

    .line 536
    .line 537
    invoke-direct {v5, v6, v8}, Landroid/util/Size;-><init>(II)V

    .line 538
    .line 539
    .line 540
    aput-object v5, v10, v20

    .line 541
    .line 542
    new-instance v5, Landroid/util/Size;

    .line 543
    .line 544
    const/16 v8, 0x480

    .line 545
    .line 546
    invoke-direct {v5, v6, v8}, Landroid/util/Size;-><init>(II)V

    .line 547
    .line 548
    .line 549
    aput-object v5, v10, v19

    .line 550
    .line 551
    new-instance v5, Landroid/util/Size;

    .line 552
    .line 553
    const/16 v6, 0x438

    .line 554
    .line 555
    invoke-direct {v5, v7, v6}, Landroid/util/Size;-><init>(II)V

    .line 556
    .line 557
    .line 558
    aput-object v5, v10, v21

    .line 559
    .line 560
    invoke-static {v10}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 561
    .line 562
    .line 563
    move-result-object v5

    .line 564
    goto/16 :goto_4

    .line 565
    .line 566
    :cond_f
    sget-object v5, Lacuo;->a:Lacuo;

    .line 567
    .line 568
    goto/16 :goto_4

    .line 569
    .line 570
    :cond_10
    invoke-static {}, Lkz;->P()Z

    .line 571
    .line 572
    .line 573
    move-result v14

    .line 574
    if-eqz v14, :cond_15

    .line 575
    .line 576
    invoke-static {v12, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 577
    .line 578
    .line 579
    move-result v14

    .line 580
    if-eqz v14, :cond_12

    .line 581
    .line 582
    if-eq v2, v7, :cond_11

    .line 583
    .line 584
    if-ne v2, v10, :cond_14

    .line 585
    .line 586
    new-instance v5, Landroid/util/Size;

    .line 587
    .line 588
    const/16 v7, 0x600

    .line 589
    .line 590
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 591
    .line 592
    .line 593
    move/from16 v7, p1

    .line 594
    .line 595
    new-array v8, v7, [Landroid/util/Size;

    .line 596
    .line 597
    aput-object v5, v8, v18

    .line 598
    .line 599
    new-instance v5, Landroid/util/Size;

    .line 600
    .line 601
    const/16 v7, 0x480

    .line 602
    .line 603
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 604
    .line 605
    .line 606
    aput-object v5, v8, v16

    .line 607
    .line 608
    new-instance v5, Landroid/util/Size;

    .line 609
    .line 610
    const/16 v6, 0x438

    .line 611
    .line 612
    const/16 v7, 0x780

    .line 613
    .line 614
    invoke-direct {v5, v7, v6}, Landroid/util/Size;-><init>(II)V

    .line 615
    .line 616
    .line 617
    aput-object v5, v8, v17

    .line 618
    .line 619
    invoke-static {v8}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 620
    .line 621
    .line 622
    move-result-object v5

    .line 623
    goto/16 :goto_4

    .line 624
    .line 625
    :cond_11
    new-instance v7, Landroid/util/Size;

    .line 626
    .line 627
    const/16 v10, 0xc18

    .line 628
    .line 629
    invoke-direct {v7, v11, v10}, Landroid/util/Size;-><init>(II)V

    .line 630
    .line 631
    .line 632
    const/16 v10, 0x8

    .line 633
    .line 634
    new-array v10, v10, [Landroid/util/Size;

    .line 635
    .line 636
    aput-object v7, v10, v18

    .line 637
    .line 638
    new-instance v7, Landroid/util/Size;

    .line 639
    .line 640
    const/16 v12, 0x912

    .line 641
    .line 642
    invoke-direct {v7, v11, v12}, Landroid/util/Size;-><init>(II)V

    .line 643
    .line 644
    .line 645
    aput-object v7, v10, v16

    .line 646
    .line 647
    new-instance v7, Landroid/util/Size;

    .line 648
    .line 649
    const/16 v11, 0xc10

    .line 650
    .line 651
    invoke-direct {v7, v11, v11}, Landroid/util/Size;-><init>(II)V

    .line 652
    .line 653
    .line 654
    aput-object v7, v10, v17

    .line 655
    .line 656
    new-instance v7, Landroid/util/Size;

    .line 657
    .line 658
    invoke-direct {v7, v5, v8}, Landroid/util/Size;-><init>(II)V

    .line 659
    .line 660
    .line 661
    const/4 v8, 0x3

    .line 662
    aput-object v7, v10, v8

    .line 663
    .line 664
    new-instance v7, Landroid/util/Size;

    .line 665
    .line 666
    invoke-direct {v7, v5, v9}, Landroid/util/Size;-><init>(II)V

    .line 667
    .line 668
    .line 669
    aput-object v7, v10, v20

    .line 670
    .line 671
    new-instance v5, Landroid/util/Size;

    .line 672
    .line 673
    const/16 v7, 0x600

    .line 674
    .line 675
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 676
    .line 677
    .line 678
    aput-object v5, v10, v19

    .line 679
    .line 680
    new-instance v5, Landroid/util/Size;

    .line 681
    .line 682
    const/16 v7, 0x480

    .line 683
    .line 684
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 685
    .line 686
    .line 687
    aput-object v5, v10, v21

    .line 688
    .line 689
    new-instance v5, Landroid/util/Size;

    .line 690
    .line 691
    const/16 v6, 0x438

    .line 692
    .line 693
    const/16 v7, 0x780

    .line 694
    .line 695
    invoke-direct {v5, v7, v6}, Landroid/util/Size;-><init>(II)V

    .line 696
    .line 697
    .line 698
    aput-object v5, v10, v13

    .line 699
    .line 700
    invoke-static {v10}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 701
    .line 702
    .line 703
    move-result-object v5

    .line 704
    goto/16 :goto_4

    .line 705
    .line 706
    :cond_12
    const-string v5, "1"

    .line 707
    .line 708
    invoke-static {v12, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 709
    .line 710
    .line 711
    move-result v5

    .line 712
    if-eqz v5, :cond_14

    .line 713
    .line 714
    if-eq v2, v7, :cond_13

    .line 715
    .line 716
    if-ne v2, v10, :cond_14

    .line 717
    .line 718
    :cond_13
    new-instance v5, Landroid/util/Size;

    .line 719
    .line 720
    const/16 v7, 0xa10

    .line 721
    .line 722
    const/16 v8, 0x78c

    .line 723
    .line 724
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 725
    .line 726
    .line 727
    move/from16 v7, v21

    .line 728
    .line 729
    new-array v7, v7, [Landroid/util/Size;

    .line 730
    .line 731
    aput-object v5, v7, v18

    .line 732
    .line 733
    new-instance v5, Landroid/util/Size;

    .line 734
    .line 735
    const/16 v8, 0xa00

    .line 736
    .line 737
    const/16 v9, 0x5a0

    .line 738
    .line 739
    invoke-direct {v5, v8, v9}, Landroid/util/Size;-><init>(II)V

    .line 740
    .line 741
    .line 742
    aput-object v5, v7, v16

    .line 743
    .line 744
    new-instance v5, Landroid/util/Size;

    .line 745
    .line 746
    const/16 v8, 0x780

    .line 747
    .line 748
    invoke-direct {v5, v8, v8}, Landroid/util/Size;-><init>(II)V

    .line 749
    .line 750
    .line 751
    aput-object v5, v7, v17

    .line 752
    .line 753
    new-instance v5, Landroid/util/Size;

    .line 754
    .line 755
    const/16 v9, 0x600

    .line 756
    .line 757
    invoke-direct {v5, v6, v9}, Landroid/util/Size;-><init>(II)V

    .line 758
    .line 759
    .line 760
    const/4 v9, 0x3

    .line 761
    aput-object v5, v7, v9

    .line 762
    .line 763
    new-instance v5, Landroid/util/Size;

    .line 764
    .line 765
    const/16 v9, 0x480

    .line 766
    .line 767
    invoke-direct {v5, v6, v9}, Landroid/util/Size;-><init>(II)V

    .line 768
    .line 769
    .line 770
    aput-object v5, v7, v20

    .line 771
    .line 772
    new-instance v5, Landroid/util/Size;

    .line 773
    .line 774
    const/16 v6, 0x438

    .line 775
    .line 776
    invoke-direct {v5, v8, v6}, Landroid/util/Size;-><init>(II)V

    .line 777
    .line 778
    .line 779
    aput-object v5, v7, v19

    .line 780
    .line 781
    invoke-static {v7}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 782
    .line 783
    .line 784
    move-result-object v5

    .line 785
    goto/16 :goto_4

    .line 786
    .line 787
    :cond_14
    sget-object v5, Lacuo;->a:Lacuo;

    .line 788
    .line 789
    goto/16 :goto_4

    .line 790
    .line 791
    :cond_15
    invoke-static {}, Lkz;->N()Z

    .line 792
    .line 793
    .line 794
    move-result v6

    .line 795
    if-eqz v6, :cond_17

    .line 796
    .line 797
    invoke-static {v12, v15}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 798
    .line 799
    .line 800
    move-result v5

    .line 801
    if-eqz v5, :cond_16

    .line 802
    .line 803
    const/16 v5, 0x100

    .line 804
    .line 805
    if-ne v2, v5, :cond_16

    .line 806
    .line 807
    new-instance v5, Landroid/util/Size;

    .line 808
    .line 809
    const/16 v6, 0x2440

    .line 810
    .line 811
    const/16 v7, 0x1b20

    .line 812
    .line 813
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 814
    .line 815
    .line 816
    invoke-static {v5}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 817
    .line 818
    .line 819
    move-result-object v5

    .line 820
    goto/16 :goto_4

    .line 821
    .line 822
    :cond_16
    sget-object v5, Lacuo;->a:Lacuo;

    .line 823
    .line 824
    goto/16 :goto_4

    .line 825
    .line 826
    :cond_17
    invoke-static {}, Lkz;->O()Z

    .line 827
    .line 828
    .line 829
    move-result v6

    .line 830
    if-eqz v6, :cond_19

    .line 831
    .line 832
    if-ne v2, v10, :cond_18

    .line 833
    .line 834
    new-instance v6, Landroid/util/Size;

    .line 835
    .line 836
    const/16 v7, 0xf00

    .line 837
    .line 838
    const/16 v9, 0x870

    .line 839
    .line 840
    invoke-direct {v6, v7, v9}, Landroid/util/Size;-><init>(II)V

    .line 841
    .line 842
    .line 843
    new-array v7, v13, [Landroid/util/Size;

    .line 844
    .line 845
    aput-object v6, v7, v18

    .line 846
    .line 847
    new-instance v6, Landroid/util/Size;

    .line 848
    .line 849
    invoke-direct {v6, v5, v8}, Landroid/util/Size;-><init>(II)V

    .line 850
    .line 851
    .line 852
    aput-object v6, v7, v16

    .line 853
    .line 854
    new-instance v5, Landroid/util/Size;

    .line 855
    .line 856
    const/16 v6, 0xc80

    .line 857
    .line 858
    const/16 v8, 0x960

    .line 859
    .line 860
    invoke-direct {v5, v6, v8}, Landroid/util/Size;-><init>(II)V

    .line 861
    .line 862
    .line 863
    aput-object v5, v7, v17

    .line 864
    .line 865
    new-instance v5, Landroid/util/Size;

    .line 866
    .line 867
    const/16 v6, 0xa80

    .line 868
    .line 869
    const/16 v8, 0x5e8

    .line 870
    .line 871
    invoke-direct {v5, v6, v8}, Landroid/util/Size;-><init>(II)V

    .line 872
    .line 873
    .line 874
    const/4 v8, 0x3

    .line 875
    aput-object v5, v7, v8

    .line 876
    .line 877
    new-instance v5, Landroid/util/Size;

    .line 878
    .line 879
    const/16 v6, 0xa20

    .line 880
    .line 881
    const/16 v8, 0x798

    .line 882
    .line 883
    invoke-direct {v5, v6, v8}, Landroid/util/Size;-><init>(II)V

    .line 884
    .line 885
    .line 886
    aput-object v5, v7, v20

    .line 887
    .line 888
    new-instance v5, Landroid/util/Size;

    .line 889
    .line 890
    const/16 v8, 0x794

    .line 891
    .line 892
    invoke-direct {v5, v6, v8}, Landroid/util/Size;-><init>(II)V

    .line 893
    .line 894
    .line 895
    aput-object v5, v7, v19

    .line 896
    .line 897
    new-instance v5, Landroid/util/Size;

    .line 898
    .line 899
    const/16 v8, 0x780

    .line 900
    .line 901
    const/16 v9, 0x5a0

    .line 902
    .line 903
    invoke-direct {v5, v8, v9}, Landroid/util/Size;-><init>(II)V

    .line 904
    .line 905
    .line 906
    const/16 v21, 0x6

    .line 907
    .line 908
    aput-object v5, v7, v21

    .line 909
    .line 910
    invoke-static {v7}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 911
    .line 912
    .line 913
    move-result-object v5

    .line 914
    goto/16 :goto_4

    .line 915
    .line 916
    :cond_18
    sget-object v5, Lacuo;->a:Lacuo;

    .line 917
    .line 918
    goto/16 :goto_4

    .line 919
    .line 920
    :cond_19
    invoke-static {}, Lkz;->K()Z

    .line 921
    .line 922
    .line 923
    move-result v6

    .line 924
    if-eqz v6, :cond_1b

    .line 925
    .line 926
    if-ne v2, v10, :cond_1a

    .line 927
    .line 928
    new-instance v6, Landroid/util/Size;

    .line 929
    .line 930
    const/16 v7, 0xfc0

    .line 931
    .line 932
    const/16 v9, 0xbd0

    .line 933
    .line 934
    invoke-direct {v6, v7, v9}, Landroid/util/Size;-><init>(II)V

    .line 935
    .line 936
    .line 937
    new-array v7, v13, [Landroid/util/Size;

    .line 938
    .line 939
    aput-object v6, v7, v18

    .line 940
    .line 941
    new-instance v6, Landroid/util/Size;

    .line 942
    .line 943
    const/16 v9, 0xfa0

    .line 944
    .line 945
    const/16 v10, 0xbb8

    .line 946
    .line 947
    invoke-direct {v6, v9, v10}, Landroid/util/Size;-><init>(II)V

    .line 948
    .line 949
    .line 950
    aput-object v6, v7, v16

    .line 951
    .line 952
    new-instance v6, Landroid/util/Size;

    .line 953
    .line 954
    invoke-direct {v6, v5, v8}, Landroid/util/Size;-><init>(II)V

    .line 955
    .line 956
    .line 957
    aput-object v6, v7, v17

    .line 958
    .line 959
    new-instance v5, Landroid/util/Size;

    .line 960
    .line 961
    const/16 v6, 0xc80

    .line 962
    .line 963
    const/16 v9, 0x960

    .line 964
    .line 965
    invoke-direct {v5, v6, v9}, Landroid/util/Size;-><init>(II)V

    .line 966
    .line 967
    .line 968
    const/4 v9, 0x3

    .line 969
    aput-object v5, v7, v9

    .line 970
    .line 971
    new-instance v5, Landroid/util/Size;

    .line 972
    .line 973
    const/16 v6, 0xbd0

    .line 974
    .line 975
    invoke-direct {v5, v6, v6}, Landroid/util/Size;-><init>(II)V

    .line 976
    .line 977
    .line 978
    aput-object v5, v7, v20

    .line 979
    .line 980
    new-instance v5, Landroid/util/Size;

    .line 981
    .line 982
    const/16 v6, 0xba0

    .line 983
    .line 984
    invoke-direct {v5, v6, v6}, Landroid/util/Size;-><init>(II)V

    .line 985
    .line 986
    .line 987
    aput-object v5, v7, v19

    .line 988
    .line 989
    new-instance v5, Landroid/util/Size;

    .line 990
    .line 991
    invoke-direct {v5, v8, v8}, Landroid/util/Size;-><init>(II)V

    .line 992
    .line 993
    .line 994
    const/16 v21, 0x6

    .line 995
    .line 996
    aput-object v5, v7, v21

    .line 997
    .line 998
    invoke-static {v7}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 999
    .line 1000
    .line 1001
    move-result-object v5

    .line 1002
    goto/16 :goto_4

    .line 1003
    .line 1004
    :cond_1a
    sget-object v5, Lacuo;->a:Lacuo;

    .line 1005
    .line 1006
    goto/16 :goto_4

    .line 1007
    .line 1008
    :cond_1b
    invoke-static {}, Lkz;->R()Z

    .line 1009
    .line 1010
    .line 1011
    move-result v5

    .line 1012
    if-eqz v5, :cond_1d

    .line 1013
    .line 1014
    const-string v5, "1"

    .line 1015
    .line 1016
    invoke-static {v12, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 1017
    .line 1018
    .line 1019
    move-result v5

    .line 1020
    if-eqz v5, :cond_1c

    .line 1021
    .line 1022
    if-ne v2, v10, :cond_1c

    .line 1023
    .line 1024
    new-instance v5, Landroid/util/Size;

    .line 1025
    .line 1026
    const/16 v6, 0x500

    .line 1027
    .line 1028
    const/16 v7, 0x2d0

    .line 1029
    .line 1030
    invoke-direct {v5, v6, v7}, Landroid/util/Size;-><init>(II)V

    .line 1031
    .line 1032
    .line 1033
    const/16 v6, 0xc

    .line 1034
    .line 1035
    new-array v6, v6, [Landroid/util/Size;

    .line 1036
    .line 1037
    aput-object v5, v6, v18

    .line 1038
    .line 1039
    new-instance v5, Landroid/util/Size;

    .line 1040
    .line 1041
    const/16 v7, 0x438

    .line 1042
    .line 1043
    const/16 v8, 0x780

    .line 1044
    .line 1045
    invoke-direct {v5, v8, v7}, Landroid/util/Size;-><init>(II)V

    .line 1046
    .line 1047
    .line 1048
    aput-object v5, v6, v16

    .line 1049
    .line 1050
    new-instance v5, Landroid/util/Size;

    .line 1051
    .line 1052
    const/16 v7, 0x900

    .line 1053
    .line 1054
    const/16 v8, 0x510

    .line 1055
    .line 1056
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 1057
    .line 1058
    .line 1059
    aput-object v5, v6, v17

    .line 1060
    .line 1061
    new-instance v5, Landroid/util/Size;

    .line 1062
    .line 1063
    const/16 v7, 0x280

    .line 1064
    .line 1065
    const/16 v8, 0x168

    .line 1066
    .line 1067
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 1068
    .line 1069
    .line 1070
    const/4 v8, 0x3

    .line 1071
    aput-object v5, v6, v8

    .line 1072
    .line 1073
    new-instance v5, Landroid/util/Size;

    .line 1074
    .line 1075
    const/16 v7, 0xb1

    .line 1076
    .line 1077
    const/16 v8, 0x90

    .line 1078
    .line 1079
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 1080
    .line 1081
    .line 1082
    aput-object v5, v6, v20

    .line 1083
    .line 1084
    new-instance v5, Landroid/util/Size;

    .line 1085
    .line 1086
    const/16 v7, 0x920

    .line 1087
    .line 1088
    const/16 v8, 0x438

    .line 1089
    .line 1090
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 1091
    .line 1092
    .line 1093
    aput-object v5, v6, v19

    .line 1094
    .line 1095
    new-instance v5, Landroid/util/Size;

    .line 1096
    .line 1097
    const/16 v7, 0x960

    .line 1098
    .line 1099
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 1100
    .line 1101
    .line 1102
    const/16 v21, 0x6

    .line 1103
    .line 1104
    aput-object v5, v6, v21

    .line 1105
    .line 1106
    new-instance v5, Landroid/util/Size;

    .line 1107
    .line 1108
    const/16 v7, 0x338

    .line 1109
    .line 1110
    const/16 v8, 0x780

    .line 1111
    .line 1112
    invoke-direct {v5, v8, v7}, Landroid/util/Size;-><init>(II)V

    .line 1113
    .line 1114
    .line 1115
    aput-object v5, v6, v13

    .line 1116
    .line 1117
    new-instance v5, Landroid/util/Size;

    .line 1118
    .line 1119
    const/16 v7, 0x440

    .line 1120
    .line 1121
    invoke-direct {v5, v7, v7}, Landroid/util/Size;-><init>(II)V

    .line 1122
    .line 1123
    .line 1124
    const/16 v7, 0x8

    .line 1125
    .line 1126
    aput-object v5, v6, v7

    .line 1127
    .line 1128
    new-instance v5, Landroid/util/Size;

    .line 1129
    .line 1130
    const/16 v7, 0x6c0

    .line 1131
    .line 1132
    invoke-direct {v5, v7, v7}, Landroid/util/Size;-><init>(II)V

    .line 1133
    .line 1134
    .line 1135
    const/16 v7, 0x9

    .line 1136
    .line 1137
    aput-object v5, v6, v7

    .line 1138
    .line 1139
    new-instance v5, Landroid/util/Size;

    .line 1140
    .line 1141
    const/16 v7, 0xab0

    .line 1142
    .line 1143
    invoke-direct {v5, v7, v7}, Landroid/util/Size;-><init>(II)V

    .line 1144
    .line 1145
    .line 1146
    const/16 v7, 0xa

    .line 1147
    .line 1148
    aput-object v5, v6, v7

    .line 1149
    .line 1150
    new-instance v5, Landroid/util/Size;

    .line 1151
    .line 1152
    const/16 v7, 0x720

    .line 1153
    .line 1154
    const/16 v8, 0x2c8

    .line 1155
    .line 1156
    invoke-direct {v5, v7, v8}, Landroid/util/Size;-><init>(II)V

    .line 1157
    .line 1158
    .line 1159
    const/16 v7, 0xb

    .line 1160
    .line 1161
    aput-object v5, v6, v7

    .line 1162
    .line 1163
    invoke-static {v6}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 1164
    .line 1165
    .line 1166
    move-result-object v5

    .line 1167
    goto :goto_4

    .line 1168
    :cond_1c
    sget-object v5, Lacuo;->a:Lacuo;

    .line 1169
    .line 1170
    goto :goto_4

    .line 1171
    :cond_1d
    const-string v5, "ExcludedSupportedSizesQuirk"

    .line 1172
    .line 1173
    const-string v6, "Cannot retrieve list of supported sizes to exclude on this device."

    .line 1174
    .line 1175
    invoke-static {v5, v6}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 1176
    .line 1177
    .line 1178
    sget-object v5, Lacuo;->a:Lacuo;

    .line 1179
    .line 1180
    :goto_4
    invoke-interface {v5}, Ljava/util/Collection;->isEmpty()Z

    .line 1181
    .line 1182
    .line 1183
    move-result v6

    .line 1184
    if-nez v6, :cond_1f

    .line 1185
    .line 1186
    invoke-interface {v0, v5}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 1187
    .line 1188
    .line 1189
    goto :goto_5

    .line 1190
    :cond_1e
    move/from16 v16, v10

    .line 1191
    .line 1192
    move/from16 v18, v11

    .line 1193
    .line 1194
    :cond_1f
    :goto_5
    iget-object v5, v3, Lmbk;->b:Ljava/lang/Object;

    .line 1195
    .line 1196
    check-cast v5, Laxn;

    .line 1197
    .line 1198
    iget-object v6, v5, Laxn;->c:Ljava/lang/Object;

    .line 1199
    .line 1200
    if-eqz v6, :cond_25

    .line 1201
    .line 1202
    const/16 v4, 0x20

    .line 1203
    .line 1204
    if-eq v2, v4, :cond_20

    .line 1205
    .line 1206
    const/16 v4, 0x25

    .line 1207
    .line 1208
    if-eq v2, v4, :cond_20

    .line 1209
    .line 1210
    const/16 v4, 0x26

    .line 1211
    .line 1212
    if-eq v2, v4, :cond_20

    .line 1213
    .line 1214
    const/16 v4, 0x24

    .line 1215
    .line 1216
    if-ne v2, v4, :cond_26

    .line 1217
    .line 1218
    const/16 v2, 0x24

    .line 1219
    .line 1220
    :cond_20
    iget-object v4, v5, Laxn;->a:Ljava/lang/Object;

    .line 1221
    .line 1222
    if-eqz v4, :cond_26

    .line 1223
    .line 1224
    sget-object v6, Landroid/hardware/camera2/CameraCharacteristics;->SENSOR_INFO_PIXEL_ARRAY_SIZE:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 1225
    .line 1226
    const-string v7, "SENSOR_INFO_PIXEL_ARRAY_SIZE"

    .line 1227
    .line 1228
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1229
    .line 1230
    .line 1231
    invoke-interface {v4, v6}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 1232
    .line 1233
    .line 1234
    move-result-object v6

    .line 1235
    check-cast v6, Landroid/util/Size;

    .line 1236
    .line 1237
    sget-object v7, Landroid/hardware/camera2/CameraCharacteristics;->SENSOR_INFO_PRE_CORRECTION_ACTIVE_ARRAY_SIZE:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 1238
    .line 1239
    const-string v8, "SENSOR_INFO_PRE_CORRECTION_ACTIVE_ARRAY_SIZE"

    .line 1240
    .line 1241
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 1242
    .line 1243
    .line 1244
    invoke-interface {v4, v7}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 1245
    .line 1246
    .line 1247
    move-result-object v4

    .line 1248
    check-cast v4, Landroid/graphics/Rect;

    .line 1249
    .line 1250
    if-nez v6, :cond_21

    .line 1251
    .line 1252
    if-eqz v4, :cond_26

    .line 1253
    .line 1254
    :cond_21
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1255
    .line 1256
    .line 1257
    move-result-object v7

    .line 1258
    :goto_6
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 1259
    .line 1260
    .line 1261
    move-result v8

    .line 1262
    if-eqz v8, :cond_26

    .line 1263
    .line 1264
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v8

    .line 1268
    check-cast v8, Landroid/util/Size;

    .line 1269
    .line 1270
    if-eqz v6, :cond_22

    .line 1271
    .line 1272
    invoke-virtual {v6}, Landroid/util/Size;->getWidth()I

    .line 1273
    .line 1274
    .line 1275
    move-result v9

    .line 1276
    invoke-virtual {v6}, Landroid/util/Size;->getHeight()I

    .line 1277
    .line 1278
    .line 1279
    move-result v10

    .line 1280
    invoke-static {v8, v9, v10}, Laxn;->p(Landroid/util/Size;II)Z

    .line 1281
    .line 1282
    .line 1283
    move-result v9

    .line 1284
    if-eqz v9, :cond_22

    .line 1285
    .line 1286
    move/from16 v9, v16

    .line 1287
    .line 1288
    goto :goto_7

    .line 1289
    :cond_22
    move/from16 v9, v18

    .line 1290
    .line 1291
    :goto_7
    if-eqz v4, :cond_23

    .line 1292
    .line 1293
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 1294
    .line 1295
    .line 1296
    move-result v10

    .line 1297
    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    .line 1298
    .line 1299
    .line 1300
    move-result v11

    .line 1301
    invoke-static {v8, v10, v11}, Laxn;->p(Landroid/util/Size;II)Z

    .line 1302
    .line 1303
    .line 1304
    move-result v10

    .line 1305
    if-eqz v10, :cond_23

    .line 1306
    .line 1307
    move/from16 v10, v16

    .line 1308
    .line 1309
    goto :goto_8

    .line 1310
    :cond_23
    move/from16 v10, v18

    .line 1311
    .line 1312
    :goto_8
    if-nez v9, :cond_24

    .line 1313
    .line 1314
    if-nez v10, :cond_24

    .line 1315
    .line 1316
    iget-object v9, v5, Laxn;->b:Ljava/lang/Object;

    .line 1317
    .line 1318
    invoke-static {v8}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1319
    .line 1320
    .line 1321
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1322
    .line 1323
    .line 1324
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 1325
    .line 1326
    .line 1327
    check-cast v9, Ljava/lang/String;

    .line 1328
    .line 1329
    const/4 v8, 0x3

    .line 1330
    invoke-static {v9, v8}, Lamq;->f(Ljava/lang/String;I)Z

    .line 1331
    .line 1332
    .line 1333
    invoke-interface {v7}, Ljava/util/Iterator;->remove()V

    .line 1334
    .line 1335
    .line 1336
    :cond_24
    goto :goto_6

    .line 1337
    :cond_25
    move v2, v4

    .line 1338
    :cond_26
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 1339
    .line 1340
    .line 1341
    move-result v4

    .line 1342
    if-eqz v4, :cond_27

    .line 1343
    .line 1344
    iget-object v3, v3, Lmbk;->c:Ljava/lang/Object;

    .line 1345
    .line 1346
    check-cast v3, Ljava/lang/String;

    .line 1347
    .line 1348
    const-string v4, "Sizes array becomes empty after excluding problematic output sizes."

    .line 1349
    .line 1350
    invoke-static {v3, v4}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 1351
    .line 1352
    .line 1353
    :cond_27
    move/from16 v3, v18

    .line 1354
    .line 1355
    new-array v3, v3, [Landroid/util/Size;

    .line 1356
    .line 1357
    invoke-interface {v0, v3}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 1358
    .line 1359
    .line 1360
    move-result-object v0

    .line 1361
    check-cast v0, [Landroid/util/Size;

    .line 1362
    .line 1363
    iget-object v1, v1, Lagb;->c:Ljava/lang/Object;

    .line 1364
    .line 1365
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1366
    .line 1367
    .line 1368
    move-result-object v2

    .line 1369
    invoke-interface {v1, v2, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1370
    .line 1371
    .line 1372
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 1373
    .line 1374
    .line 1375
    move-result-object v0

    .line 1376
    check-cast v0, [Landroid/util/Size;

    .line 1377
    .line 1378
    return-object v0

    .line 1379
    :cond_28
    iget-object v1, v1, Lagb;->d:Ljava/lang/Object;

    .line 1380
    .line 1381
    const-string v3, "Retrieved output sizes array is null or empty for format "

    .line 1382
    .line 1383
    invoke-static {v2, v3}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 1384
    .line 1385
    .line 1386
    move-result-object v2

    .line 1387
    check-cast v1, Ljava/lang/String;

    .line 1388
    .line 1389
    invoke-static {v1, v2}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 1390
    .line 1391
    .line 1392
    return-object v0
.end method

.method public final g(Ljava/lang/Throwable;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lagb;->e:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Ladgf;->u(Ljava/lang/Throwable;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_1

    .line 8
    .line 9
    invoke-interface {v0}, Ladgf;->i()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    :goto_0
    invoke-static {p1}, Ladgj;->c(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    iget-object v2, p0, Lagb;->b:Ljava/lang/Object;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    invoke-static {p1}, Ladgj;->d(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    check-cast v2, Lacul;

    .line 25
    .line 26
    invoke-virtual {v2, p1}, Lacul;->addLast(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {v0}, Ladgf;->i()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    if-nez p1, :cond_1

    .line 39
    .line 40
    iget-object p0, p0, Lagb;->a:Ljava/lang/Object;

    .line 41
    .line 42
    invoke-static {v2}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    check-cast v2, Lacul;

    .line 50
    .line 51
    invoke-virtual {v2}, Lacul;->clear()V

    .line 52
    .line 53
    .line 54
    :cond_1
    return-void
.end method

.method public final h(Ljava/lang/Object;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lagb;->e:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ladgf;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Ladgj;->c(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method
