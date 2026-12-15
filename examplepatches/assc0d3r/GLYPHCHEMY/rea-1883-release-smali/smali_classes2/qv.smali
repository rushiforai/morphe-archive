.class public final Lqv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqu;


# instance fields
.field public final a:Lzk;

.field public volatile b:Z

.field public volatile c:Z

.field public volatile d:Z

.field public volatile e:Lane;

.field public final f:Lbxi;

.field private final g:Lth;

.field private final h:Lacth;

.field private final i:Z

.field private j:Lard;

.field private final k:Ljava/util/List;


# direct methods
.method public constructor <init>(Lth;)V
    .locals 2

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lqv;->g:Lth;

    .line 10
    .line 11
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lqv;->a:Lzk;

    .line 16
    .line 17
    new-instance v0, Lmk;

    .line 18
    .line 19
    const/16 v1, 0xe

    .line 20
    .line 21
    invoke-direct {v0, p0, v1}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 22
    .line 23
    .line 24
    new-instance v1, Lacto;

    .line 25
    .line 26
    invoke-direct {v1, v0}, Lacto;-><init>(Lacxh;)V

    .line 27
    .line 28
    .line 29
    iput-object v1, p0, Lqv;->h:Lacth;

    .line 30
    .line 31
    new-instance v0, Lbxi;

    .line 32
    .line 33
    invoke-direct {v0}, Lbxi;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v0, p0, Lqv;->f:Lbxi;

    .line 37
    .line 38
    sget-object v0, Lro;->a:Lya;

    .line 39
    .line 40
    const-class v0, Landroidx/camera/camera2/compat/quirk/ZslDisablerQuirk;

    .line 41
    .line 42
    invoke-static {v0}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    const/4 v0, 0x1

    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/4 v0, 0x0

    .line 51
    :goto_0
    iput-boolean v0, p0, Lqv;->i:Z

    .line 52
    .line 53
    invoke-static {p1}, Lqx;->a(Lzk;)Ljava/util/List;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    iput-object p1, p0, Lqv;->k:Ljava/util/List;

    .line 58
    .line 59
    return-void
.end method

.method private final k()V
    .locals 3

    .line 1
    iget-object v0, p0, Lqv;->j:Lard;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lqv;->e:Lane;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v1}, Lane;->h()V

    .line 11
    .line 12
    .line 13
    iput-object v2, p0, Lqv;->e:Lane;

    .line 14
    .line 15
    :cond_0
    invoke-virtual {v0}, Lard;->d()V

    .line 16
    .line 17
    .line 18
    iput-object v2, p0, Lqv;->j:Lard;

    .line 19
    .line 20
    :cond_1
    invoke-virtual {p0}, Lqv;->b()V

    .line 21
    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a()Lamm;
    .locals 2

    .line 1
    :try_start_0
    iget-object p0, p0, Lqv;->f:Lbxi;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbxi;->h()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lamm;
    :try_end_0
    .catch Ljava/util/NoSuchElementException; {:try_start_0 .. :try_end_0} :catch_0

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :catch_0
    const/4 p0, 0x5

    .line 11
    const-string v0, "CXCP"

    .line 12
    .line 13
    invoke-static {v0, p0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    const/4 v1, 0x0

    .line 18
    if-eqz p0, :cond_0

    .line 19
    .line 20
    const-string p0, "ZslControlImpl#dequeueImageFromBuffer: No such element"

    .line 21
    .line 22
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 23
    .line 24
    .line 25
    :cond_0
    move-object p0, v1

    .line 26
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 3

    .line 1
    :goto_0
    iget-object v0, p0, Lqv;->f:Lbxi;

    .line 2
    .line 3
    iget-object v1, v0, Lbxi;->a:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v1

    .line 6
    :try_start_0
    iget-object v2, v0, Lbxi;->b:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v2, Ljava/util/ArrayDeque;

    .line 9
    .line 10
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    if-nez v2, :cond_0

    .line 16
    .line 17
    :try_start_1
    invoke-virtual {v0}, Lbxi;->h()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lamm;

    .line 22
    .line 23
    invoke-interface {v0}, Lamm;->close()V
    :try_end_1
    .catch Ljava/util/NoSuchElementException; {:try_start_1 .. :try_end_1} :catch_0

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :catch_0
    :cond_0
    return-void

    .line 28
    :goto_1
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 29
    throw p0

    .line 30
    :catchall_0
    move-exception p0

    .line 31
    goto :goto_1
.end method

.method public final c()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqv;->k()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lqv;->d:Z

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lqv;->b()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final e(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lqv;->c:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eq v0, p1, :cond_0

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    :cond_0
    iput-boolean p1, p0, Lqv;->c:Z

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {p0}, Lqv;->b()V

    .line 14
    .line 15
    .line 16
    :cond_1
    return-void
.end method

.method public final f(Z)V
    .locals 2

    .line 1
    iget-boolean v0, p0, Lqv;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eq v0, p1, :cond_0

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    const/4 v1, 0x1

    .line 9
    :cond_0
    iput-boolean p1, p0, Lqv;->b:Z

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {p0}, Lqv;->b()V

    .line 14
    .line 15
    .line 16
    :cond_1
    return-void
.end method

.method public final g()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lqv;->c:Z

    .line 2
    .line 3
    return p0
.end method

.method public final h()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lqv;->b:Z

    .line 2
    .line 3
    return p0
.end method

.method public final i(Lard;Lasu;)Z
    .locals 1

    .line 1
    const-string p0, "surface"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p2, Lasu;->i:Landroid/hardware/camera2/params/InputConfiguration;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    iget p2, p1, Lard;->m:I

    .line 11
    .line 12
    invoke-virtual {p0}, Landroid/hardware/camera2/params/InputConfiguration;->getFormat()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-ne p2, v0, :cond_0

    .line 17
    .line 18
    iget-object p1, p1, Lard;->l:Landroid/util/Size;

    .line 19
    .line 20
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    invoke-virtual {p0}, Landroid/hardware/camera2/params/InputConfiguration;->getWidth()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-ne p2, v0, :cond_0

    .line 29
    .line 30
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    invoke-virtual {p0}, Landroid/hardware/camera2/params/InputConfiguration;->getHeight()I

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-ne p1, p0, :cond_0

    .line 39
    .line 40
    const/4 p0, 0x1

    .line 41
    goto :goto_0

    .line 42
    :cond_0
    const/4 p0, 0x0

    .line 43
    :goto_0
    return p0
.end method

.method public final j(Lasn;)V
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lqv;->d:Z

    .line 3
    .line 4
    invoke-direct {p0}, Lqv;->k()V

    .line 5
    .line 6
    .line 7
    iget-boolean v0, p0, Lqv;->b:Z

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p1, v1}, Lasn;->m(I)V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :cond_0
    iget-boolean v0, p0, Lqv;->i:Z

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-virtual {p1, v1}, Lasn;->m(I)V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :cond_1
    iget-object v0, p0, Lqv;->a:Lzk;

    .line 25
    .line 26
    sget-object v2, Lzk;->a:Lzj;

    .line 27
    .line 28
    invoke-virtual {v2, v0}, Lzj;->c(Lzk;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    const-string v2, "CXCP"

    .line 33
    .line 34
    if-nez v0, :cond_3

    .line 35
    .line 36
    const/4 p0, 0x4

    .line 37
    invoke-static {v2, p0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    if-eqz p0, :cond_2

    .line 42
    .line 43
    const-string p0, "ZslControlImpl: Private reprocessing isn\'t supported"

    .line 44
    .line 45
    invoke-static {v2, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 46
    .line 47
    .line 48
    :cond_2
    invoke-virtual {p1, v1}, Lasn;->m(I)V

    .line 49
    .line 50
    .line 51
    return-void

    .line 52
    :cond_3
    iget-object v0, p0, Lqv;->k:Ljava/util/List;

    .line 53
    .line 54
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    const/4 v4, 0x0

    .line 63
    if-nez v3, :cond_4

    .line 64
    .line 65
    move-object v3, v4

    .line 66
    goto :goto_1

    .line 67
    :cond_4
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v5

    .line 75
    if-eqz v5, :cond_6

    .line 76
    .line 77
    move-object v5, v3

    .line 78
    check-cast v5, Landroid/util/Size;

    .line 79
    .line 80
    invoke-static {v5}, La;->bF(Landroid/util/Size;)I

    .line 81
    .line 82
    .line 83
    move-result v5

    .line 84
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v6

    .line 88
    move-object v7, v6

    .line 89
    check-cast v7, Landroid/util/Size;

    .line 90
    .line 91
    invoke-static {v7}, La;->bF(Landroid/util/Size;)I

    .line 92
    .line 93
    .line 94
    move-result v7

    .line 95
    if-ge v5, v7, :cond_5

    .line 96
    .line 97
    move-object v3, v6

    .line 98
    move v5, v7

    .line 99
    :cond_5
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    if-eqz v6, :cond_6

    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_6
    :goto_1
    check-cast v3, Landroid/util/Size;

    .line 107
    .line 108
    const/4 v0, 0x5

    .line 109
    if-nez v3, :cond_7

    .line 110
    .line 111
    invoke-static {v2, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 112
    .line 113
    .line 114
    move-result p0

    .line 115
    if-eqz p0, :cond_a

    .line 116
    .line 117
    const-string p0, "ZslControlImpl: Unable to find a supported size for ZSL"

    .line 118
    .line 119
    invoke-static {v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 120
    .line 121
    .line 122
    return-void

    .line 123
    :cond_7
    const/4 v5, 0x3

    .line 124
    invoke-static {v2, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 125
    .line 126
    .line 127
    move-result v6

    .line 128
    if-eqz v6, :cond_8

    .line 129
    .line 130
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    :cond_8
    iget-object v6, p0, Lqv;->h:Lacth;

    .line 134
    .line 135
    invoke-interface {v6}, Lacth;->a()Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    check-cast v6, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 140
    .line 141
    const/16 v7, 0x22

    .line 142
    .line 143
    invoke-virtual {v6, v7}, Landroid/hardware/camera2/params/StreamConfigurationMap;->getValidOutputFormatsForInput(I)[I

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    const-string v8, "getValidOutputFormatsForInput(...)"

    .line 148
    .line 149
    invoke-static {v6, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    const/16 v8, 0x100

    .line 153
    .line 154
    invoke-static {v6, v8}, Lacsp;->v([II)Z

    .line 155
    .line 156
    .line 157
    move-result v6

    .line 158
    if-nez v6, :cond_9

    .line 159
    .line 160
    invoke-static {v2, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 161
    .line 162
    .line 163
    move-result p0

    .line 164
    if-eqz p0, :cond_a

    .line 165
    .line 166
    const-string p0, "ZslControlImpl: JPEG isn\'t valid output for ZSL format"

    .line 167
    .line 168
    invoke-static {v2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 169
    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_9
    new-instance v0, Lams;

    .line 173
    .line 174
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 175
    .line 176
    .line 177
    move-result v2

    .line 178
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 179
    .line 180
    .line 181
    move-result v3

    .line 182
    const/16 v6, 0x9

    .line 183
    .line 184
    invoke-direct {v0, v2, v3, v7, v6}, Lams;-><init>(IIII)V

    .line 185
    .line 186
    .line 187
    iget-object v2, v0, Lams;->f:Laki;

    .line 188
    .line 189
    const-string v3, "getCameraCaptureCallback(...)"

    .line 190
    .line 191
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    new-instance v3, Lane;

    .line 195
    .line 196
    invoke-direct {v3, v0}, Lane;-><init>(Lars;)V

    .line 197
    .line 198
    .line 199
    iput-object v3, p0, Lqv;->e:Lane;

    .line 200
    .line 201
    new-instance v0, Land;

    .line 202
    .line 203
    invoke-direct {v0, p0, v3, v1}, Land;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 204
    .line 205
    .line 206
    invoke-static {}, Laur;->a()Ljava/util/concurrent/Executor;

    .line 207
    .line 208
    .line 209
    move-result-object v1

    .line 210
    invoke-virtual {v3, v0, v1}, Lane;->j(Larr;Ljava/util/concurrent/Executor;)V

    .line 211
    .line 212
    .line 213
    new-instance v0, Lart;

    .line 214
    .line 215
    invoke-virtual {v3}, Lane;->e()Landroid/view/Surface;

    .line 216
    .line 217
    .line 218
    move-result-object v1

    .line 219
    if-eqz v1, :cond_b

    .line 220
    .line 221
    new-instance v6, Landroid/util/Size;

    .line 222
    .line 223
    invoke-virtual {v3}, Lane;->d()I

    .line 224
    .line 225
    .line 226
    move-result v8

    .line 227
    invoke-virtual {v3}, Lane;->a()I

    .line 228
    .line 229
    .line 230
    move-result v9

    .line 231
    invoke-direct {v6, v8, v9}, Landroid/util/Size;-><init>(II)V

    .line 232
    .line 233
    .line 234
    invoke-direct {v0, v1, v6, v7}, Lart;-><init>(Landroid/view/Surface;Landroid/util/Size;I)V

    .line 235
    .line 236
    .line 237
    invoke-virtual {v0}, Lard;->c()Lycb;

    .line 238
    .line 239
    .line 240
    move-result-object v1

    .line 241
    new-instance v6, Lms;

    .line 242
    .line 243
    invoke-direct {v6, v3, v5}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 244
    .line 245
    .line 246
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 247
    .line 248
    .line 249
    move-result-object v5

    .line 250
    invoke-interface {v1, v6, v5}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 251
    .line 252
    .line 253
    sget-object v1, Lalf;->b:Lalf;

    .line 254
    .line 255
    const/4 v5, -0x1

    .line 256
    invoke-virtual {p1, v0, v1, v4, v5}, Lasn;->j(Lard;Lalf;Ljava/lang/String;I)V

    .line 257
    .line 258
    .line 259
    invoke-virtual {p1, v2}, Lasn;->o(Laki;)V

    .line 260
    .line 261
    .line 262
    new-instance v1, Landroid/hardware/camera2/params/InputConfiguration;

    .line 263
    .line 264
    invoke-virtual {v3}, Lane;->d()I

    .line 265
    .line 266
    .line 267
    move-result v2

    .line 268
    invoke-virtual {v3}, Lane;->a()I

    .line 269
    .line 270
    .line 271
    move-result v4

    .line 272
    invoke-virtual {v3}, Lane;->b()I

    .line 273
    .line 274
    .line 275
    move-result v3

    .line 276
    invoke-direct {v1, v2, v4, v3}, Landroid/hardware/camera2/params/InputConfiguration;-><init>(III)V

    .line 277
    .line 278
    .line 279
    iput-object v1, p1, Lasn;->f:Landroid/hardware/camera2/params/InputConfiguration;

    .line 280
    .line 281
    iput-object v0, p0, Lqv;->j:Lard;

    .line 282
    .line 283
    :cond_a
    :goto_2
    return-void

    .line 284
    :cond_b
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 285
    .line 286
    const-string p1, "Required value was null."

    .line 287
    .line 288
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    throw p0
.end method
