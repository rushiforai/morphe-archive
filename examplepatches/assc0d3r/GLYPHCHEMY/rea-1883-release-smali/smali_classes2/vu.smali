.class public final Lvu;
.super Lans;
.source "PG"


# instance fields
.field public final a:Landroid/util/Size;

.field private final b:Lth;

.field private final c:Lva;

.field private final d:Ljava/lang/Object;

.field private e:Laso;

.field private f:Lard;

.field private final t:Lryf;


# direct methods
.method public constructor <init>(Lth;Lvt;Lva;)V
    .locals 9

    .line 1
    const-string v0, "cameraProperties"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, p2}, Lans;-><init>(Latk;)V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lvu;->b:Lth;

    .line 10
    .line 11
    iput-object p3, p0, Lvu;->c:Lva;

    .line 12
    .line 13
    sget-object p2, Lvv;->a:Landroid/util/Size;

    .line 14
    .line 15
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    invoke-interface {p1}, Lth;->a()Lzk;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    sget-object p2, Landroid/hardware/camera2/CameraCharacteristics;->SCALER_STREAM_CONFIGURATION_MAP:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 23
    .line 24
    const-string v0, "SCALER_STREAM_CONFIGURATION_MAP"

    .line 25
    .line 26
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-interface {p1, p2}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Landroid/hardware/camera2/params/StreamConfigurationMap;

    .line 34
    .line 35
    const/4 p2, 0x0

    .line 36
    const-string v0, "CXCP"

    .line 37
    .line 38
    if-nez p1, :cond_1

    .line 39
    .line 40
    const/4 p1, 0x6

    .line 41
    invoke-static {v0, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 42
    .line 43
    .line 44
    move-result p1

    .line 45
    if-eqz p1, :cond_0

    .line 46
    .line 47
    const-string p1, "Can not retrieve SCALER_STREAM_CONFIGURATION_MAP."

    .line 48
    .line 49
    invoke-static {v0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 50
    .line 51
    .line 52
    :cond_0
    move-object p1, p2

    .line 53
    goto :goto_0

    .line 54
    :cond_1
    const/16 v1, 0x22

    .line 55
    .line 56
    invoke-virtual {p1, v1}, Landroid/hardware/camera2/params/StreamConfigurationMap;->getOutputSizes(I)[Landroid/util/Size;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    :goto_0
    if-nez p1, :cond_2

    .line 61
    .line 62
    sget-object p1, Lvv;->a:Landroid/util/Size;

    .line 63
    .line 64
    goto/16 :goto_6

    .line 65
    .line 66
    :cond_2
    array-length v1, p1

    .line 67
    if-nez v1, :cond_3

    .line 68
    .line 69
    sget-object p1, Lvv;->a:Landroid/util/Size;

    .line 70
    .line 71
    goto/16 :goto_6

    .line 72
    .line 73
    :cond_3
    sget-object v2, Lsc;->a:Landroid/util/Size;

    .line 74
    .line 75
    sget-object v2, Lro;->a:Lya;

    .line 76
    .line 77
    const-class v2, Landroidx/camera/camera2/compat/quirk/RepeatingStreamConstraintForVideoRecordingQuirk;

    .line 78
    .line 79
    invoke-static {v2}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    check-cast v2, Landroidx/camera/camera2/compat/quirk/RepeatingStreamConstraintForVideoRecordingQuirk;

    .line 84
    .line 85
    const/4 v3, 0x0

    .line 86
    if-nez v2, :cond_4

    .line 87
    .line 88
    move-object v1, p1

    .line 89
    goto :goto_2

    .line 90
    :cond_4
    new-instance v2, Ljava/util/ArrayList;

    .line 91
    .line 92
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 93
    .line 94
    .line 95
    move v4, v3

    .line 96
    :goto_1
    if-ge v4, v1, :cond_6

    .line 97
    .line 98
    aget-object v5, p1, v4

    .line 99
    .line 100
    sget-object v6, Lsc;->b:Ljava/util/Comparator;

    .line 101
    .line 102
    sget-object v7, Lsc;->a:Landroid/util/Size;

    .line 103
    .line 104
    invoke-interface {v6, v5, v7}, Ljava/util/Comparator;->compare(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 105
    .line 106
    .line 107
    move-result v6

    .line 108
    if-ltz v6, :cond_5

    .line 109
    .line 110
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    :cond_5
    add-int/lit8 v4, v4, 0x1

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_6
    new-array v1, v3, [Landroid/util/Size;

    .line 117
    .line 118
    invoke-interface {v2, v1}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    check-cast v1, [Landroid/util/Size;

    .line 123
    .line 124
    :goto_2
    array-length v2, v1

    .line 125
    if-nez v2, :cond_7

    .line 126
    .line 127
    const/4 v1, 0x5

    .line 128
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    if-eqz v1, :cond_8

    .line 133
    .line 134
    const-string v1, "No supported output size list, fallback to current list"

    .line 135
    .line 136
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 137
    .line 138
    .line 139
    goto :goto_3

    .line 140
    :cond_7
    move-object p1, v1

    .line 141
    :cond_8
    :goto_3
    array-length v0, p1

    .line 142
    const/4 v1, 0x1

    .line 143
    if-le v0, v1, :cond_9

    .line 144
    .line 145
    new-instance v2, Lagm;

    .line 146
    .line 147
    invoke-direct {v2, v1}, Lagm;-><init>(I)V

    .line 148
    .line 149
    .line 150
    invoke-static {p1, v2}, Lacsp;->h([Ljava/lang/Object;Ljava/util/Comparator;)V

    .line 151
    .line 152
    .line 153
    :cond_9
    invoke-virtual {p3}, Lva;->b()Landroid/util/Size;

    .line 154
    .line 155
    .line 156
    move-result-object p3

    .line 157
    invoke-virtual {p3}, Landroid/util/Size;->getWidth()I

    .line 158
    .line 159
    .line 160
    move-result v1

    .line 161
    int-to-long v1, v1

    .line 162
    invoke-virtual {p3}, Landroid/util/Size;->getHeight()I

    .line 163
    .line 164
    .line 165
    move-result p3

    .line 166
    int-to-long v4, p3

    .line 167
    mul-long/2addr v1, v4

    .line 168
    const-wide/32 v4, 0x4b000

    .line 169
    .line 170
    .line 171
    invoke-static {v4, v5, v1, v2}, Ljava/lang/Math;->min(JJ)J

    .line 172
    .line 173
    .line 174
    move-result-wide v1

    .line 175
    move p3, v3

    .line 176
    :goto_4
    if-ge p3, v0, :cond_c

    .line 177
    .line 178
    aget-object v4, p1, p3

    .line 179
    .line 180
    invoke-virtual {v4}, Landroid/util/Size;->getWidth()I

    .line 181
    .line 182
    .line 183
    move-result v5

    .line 184
    int-to-long v5, v5

    .line 185
    invoke-virtual {v4}, Landroid/util/Size;->getHeight()I

    .line 186
    .line 187
    .line 188
    move-result v7

    .line 189
    int-to-long v7, v7

    .line 190
    mul-long/2addr v5, v7

    .line 191
    cmp-long v5, v5, v1

    .line 192
    .line 193
    if-nez v5, :cond_a

    .line 194
    .line 195
    move-object p1, v4

    .line 196
    goto :goto_6

    .line 197
    :cond_a
    if-lez v5, :cond_b

    .line 198
    .line 199
    if-nez p2, :cond_d

    .line 200
    .line 201
    goto :goto_5

    .line 202
    :cond_b
    add-int/lit8 p3, p3, 0x1

    .line 203
    .line 204
    move-object p2, v4

    .line 205
    goto :goto_4

    .line 206
    :cond_c
    :goto_5
    if-nez p2, :cond_d

    .line 207
    .line 208
    aget-object p1, p1, v3

    .line 209
    .line 210
    goto :goto_6

    .line 211
    :cond_d
    move-object p1, p2

    .line 212
    :goto_6
    iput-object p1, p0, Lvu;->a:Landroid/util/Size;

    .line 213
    .line 214
    new-instance p1, Lryf;

    .line 215
    .line 216
    iget-object p2, p0, Lvu;->b:Lth;

    .line 217
    .line 218
    invoke-interface {p2}, Lth;->a()Lzk;

    .line 219
    .line 220
    .line 221
    move-result-object p2

    .line 222
    invoke-direct {p1, p2}, Lryf;-><init>(Lzk;)V

    .line 223
    .line 224
    .line 225
    iput-object p1, p0, Lvu;->t:Lryf;

    .line 226
    .line 227
    new-instance p1, Ljava/lang/Object;

    .line 228
    .line 229
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 230
    .line 231
    .line 232
    iput-object p1, p0, Lvu;->d:Ljava/lang/Object;

    .line 233
    .line 234
    return-void
.end method

.method public static final h(Ljava/util/List;Lqr;)Ljava/util/List;
    .locals 14

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-static {p0, v1}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_2

    .line 21
    .line 22
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    check-cast v1, Lasl;

    .line 27
    .line 28
    iget-object v2, v1, Lasl;->a:Latk;

    .line 29
    .line 30
    iget-object v1, v1, Lasl;->b:Lasz;

    .line 31
    .line 32
    iget-object v6, v1, Lasz;->b:Landroid/util/Size;

    .line 33
    .line 34
    const-string v3, "getResolution(...)"

    .line 35
    .line 36
    invoke-static {v6, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-interface {v2}, Latk;->b()I

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    invoke-interface {v2}, Latk;->k()Lata;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    const-string v5, "getStreamUseCase(...)"

    .line 48
    .line 49
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    const/4 v5, 0x0

    .line 53
    invoke-virtual {p1, v3, v6, v4, v5}, Lqr;->k(ILandroid/util/Size;Lata;Lqp;)Latd;

    .line 54
    .line 55
    .line 56
    move-result-object v4

    .line 57
    instance-of v3, v2, Laxu;

    .line 58
    .line 59
    if-eqz v3, :cond_0

    .line 60
    .line 61
    move-object v3, v2

    .line 62
    check-cast v3, Laxu;

    .line 63
    .line 64
    invoke-virtual {v3}, Laxu;->G()Ljava/util/List;

    .line 65
    .line 66
    .line 67
    move-result-object v3

    .line 68
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_0
    invoke-interface {v2}, Latk;->l()Latm;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    invoke-static {v3}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    :goto_1
    move-object v8, v3

    .line 81
    invoke-interface {v2}, Latk;->b()I

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    iget-object v7, v1, Lasz;->d:Lalf;

    .line 86
    .line 87
    iget-object v3, v1, Lasz;->g:Laqz;

    .line 88
    .line 89
    if-nez v3, :cond_1

    .line 90
    .line 91
    invoke-static {}, Larz;->a()Larz;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    :cond_1
    move-object v9, v3

    .line 96
    iget v10, v1, Lasz;->e:I

    .line 97
    .line 98
    iget-object v11, v1, Lasz;->f:Landroid/util/Range;

    .line 99
    .line 100
    invoke-interface {v2}, Latk;->x()Z

    .line 101
    .line 102
    .line 103
    move-result v12

    .line 104
    invoke-interface {v2, v6}, Latk;->a(Landroid/util/Size;)I

    .line 105
    .line 106
    .line 107
    move-result v13

    .line 108
    new-instance v3, Lapi;

    .line 109
    .line 110
    invoke-direct/range {v3 .. v13}, Lapi;-><init>(Latd;ILandroid/util/Size;Lalf;Ljava/util/List;Laqz;ILandroid/util/Range;ZI)V

    .line 111
    .line 112
    .line 113
    invoke-interface {v0, v3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_2
    return-object v0
.end method


# virtual methods
.method public final a(Ljava/util/List;)Lalf;
    .locals 3

    .line 1
    :try_start_0
    iget-object v0, p0, Lvu;->t:Lryf;

    .line 2
    .line 3
    iget-object v1, p0, Lans;->j:Latk;

    .line 4
    .line 5
    invoke-static {v1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x0

    .line 10
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-static {v2}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {v0, p1, v1, v2}, Lryf;->a(Ljava/util/List;Ljava/util/List;Ljava/util/List;)Ljava/util/Map;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    iget-object p0, p0, Lans;->j:Latk;

    .line 23
    .line 24
    invoke-interface {p1, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lalf;
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :catch_0
    move-exception p0

    .line 32
    const/4 p1, 0x5

    .line 33
    const-string v0, "CXCP"

    .line 34
    .line 35
    invoke-static {v0, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    const/4 v1, 0x0

    .line 40
    if-eqz p1, :cond_0

    .line 41
    .line 42
    const-string p1, "Failed to resolve dynamic range for MeteringRepeating"

    .line 43
    .line 44
    invoke-static {v0, p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 45
    .line 46
    .line 47
    :cond_0
    move-object p0, v1

    .line 48
    :goto_0
    return-object p0
.end method

.method protected final b(Lasz;Lasz;)Lasz;
    .locals 1

    .line 1
    iget-object p2, p1, Lasz;->d:Lalf;

    .line 2
    .line 3
    const-string v0, "getDynamicRange(...)"

    .line 4
    .line 5
    invoke-static {p2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lvu;->a:Landroid/util/Size;

    .line 9
    .line 10
    invoke-virtual {p0, v0, p2}, Lvu;->g(Landroid/util/Size;Lalf;)Lasn;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    invoke-virtual {p2}, Lasn;->a()Lasu;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-static {p2}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 19
    .line 20
    .line 21
    move-result-object p2

    .line 22
    invoke-virtual {p0, p2}, Lans;->P(Ljava/util/List;)V

    .line 23
    .line 24
    .line 25
    new-instance p0, Laaqb;

    .line 26
    .line 27
    invoke-direct {p0, p1}, Laaqb;-><init>(Lasz;)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0, v0}, Laaqb;->e(Landroid/util/Size;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0}, Laaqb;->b()Lasz;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method

.method public final synthetic c(Laqz;)Latj;
    .locals 1

    .line 1
    new-instance p1, Lvs;

    .line 2
    .line 3
    iget-object v0, p0, Lvu;->b:Lth;

    .line 4
    .line 5
    iget-object p0, p0, Lvu;->c:Lva;

    .line 6
    .line 7
    invoke-direct {p1, v0, p0}, Lvs;-><init>(Lth;Lva;)V

    .line 8
    .line 9
    .line 10
    return-object p1
.end method

.method public final bridge synthetic d(ZLato;)Latk;
    .locals 0

    .line 1
    const-string p1, "factory"

    .line 2
    .line 3
    invoke-static {p2, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance p1, Lvs;

    .line 7
    .line 8
    iget-object p2, p0, Lvu;->b:Lth;

    .line 9
    .line 10
    iget-object p0, p0, Lvu;->c:Lva;

    .line 11
    .line 12
    invoke-direct {p1, p2, p0}, Lvs;-><init>(Lth;Lva;)V

    .line 13
    .line 14
    .line 15
    new-instance p0, Lvt;

    .line 16
    .line 17
    invoke-direct {p0}, Lvt;-><init>()V

    .line 18
    .line 19
    .line 20
    return-object p0
.end method

.method public final e()V
    .locals 3

    .line 1
    iget-object v0, p0, Lvu;->e:Laso;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Laso;->b()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lvu;->e:Laso;

    .line 10
    .line 11
    iget-object v1, p0, Lvu;->d:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v1

    .line 14
    :try_start_0
    iget-object v2, p0, Lvu;->f:Lard;

    .line 15
    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    invoke-virtual {v2}, Lard;->d()V

    .line 19
    .line 20
    .line 21
    :cond_1
    iput-object v0, p0, Lvu;->f:Lard;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    .line 23
    monitor-exit v1

    .line 24
    return-void

    .line 25
    :catchall_0
    move-exception p0

    .line 26
    monitor-exit v1

    .line 27
    throw p0
.end method

.method public final f(Lalf;)V
    .locals 1

    .line 1
    sget-object v0, Lvv;->a:Landroid/util/Size;

    .line 2
    .line 3
    invoke-static {v0}, Lasz;->a(Landroid/util/Size;)Laaqb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iput-object p1, v0, Laaqb;->f:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-virtual {v0}, Laaqb;->b()Lasz;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    const/4 v0, 0x0

    .line 14
    invoke-virtual {p0, p1, v0}, Lans;->Q(Lasz;Lasz;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final g(Landroid/util/Size;Lalf;)Lasn;
    .locals 7

    .line 1
    iget-object v0, p0, Lvu;->d:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    new-instance v1, Landroid/graphics/SurfaceTexture;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    invoke-direct {v1, v2}, Landroid/graphics/SurfaceTexture;-><init>(I)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    invoke-virtual {v1, v3, v4}, Landroid/graphics/SurfaceTexture;->setDefaultBufferSize(II)V

    .line 19
    .line 20
    .line 21
    new-instance v3, Landroid/view/Surface;

    .line 22
    .line 23
    invoke-direct {v3, v1}, Landroid/view/Surface;-><init>(Landroid/graphics/SurfaceTexture;)V

    .line 24
    .line 25
    .line 26
    iget-object v4, p0, Lvu;->f:Lard;

    .line 27
    .line 28
    if-eqz v4, :cond_0

    .line 29
    .line 30
    invoke-virtual {v4}, Lard;->d()V

    .line 31
    .line 32
    .line 33
    :cond_0
    new-instance v4, Lart;

    .line 34
    .line 35
    invoke-virtual {p0}, Lans;->w()I

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    invoke-direct {v4, v3, p1, v5}, Lart;-><init>(Landroid/view/Surface;Landroid/util/Size;I)V

    .line 40
    .line 41
    .line 42
    iput-object v4, p0, Lvu;->f:Lard;

    .line 43
    .line 44
    invoke-virtual {v4}, Lard;->c()Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    new-instance v6, Lvq;

    .line 49
    .line 50
    invoke-direct {v6, v3, v1, v2}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-static {}, Laul;->a()Ljava/util/concurrent/Executor;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    invoke-interface {v5, v6, v1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    .line 59
    .line 60
    monitor-exit v0

    .line 61
    iget-object v0, p0, Lvu;->e:Laso;

    .line 62
    .line 63
    if-eqz v0, :cond_1

    .line 64
    .line 65
    invoke-virtual {v0}, Laso;->b()V

    .line 66
    .line 67
    .line 68
    :cond_1
    new-instance v0, Laso;

    .line 69
    .line 70
    new-instance v1, Lvr;

    .line 71
    .line 72
    invoke-direct {v1, p0, p1, p2}, Lvr;-><init>(Lvu;Landroid/util/Size;Lalf;)V

    .line 73
    .line 74
    .line 75
    invoke-direct {v0, v1}, Laso;-><init>(Lasp;)V

    .line 76
    .line 77
    .line 78
    iput-object v0, p0, Lvu;->e:Laso;

    .line 79
    .line 80
    new-instance p0, Lvt;

    .line 81
    .line 82
    invoke-direct {p0}, Lvt;-><init>()V

    .line 83
    .line 84
    .line 85
    invoke-static {p0, p1}, Lasn;->b(Latk;Landroid/util/Size;)Lasn;

    .line 86
    .line 87
    .line 88
    move-result-object p0

    .line 89
    const/4 p1, 0x1

    .line 90
    invoke-virtual {p0, p1}, Lasn;->m(I)V

    .line 91
    .line 92
    .line 93
    const/4 p1, 0x0

    .line 94
    const/4 v1, -0x1

    .line 95
    invoke-virtual {p0, v4, p2, p1, v1}, Lasn;->j(Lard;Lalf;Ljava/lang/String;I)V

    .line 96
    .line 97
    .line 98
    iput-object v0, p0, Lasn;->e:Lasp;

    .line 99
    .line 100
    return-object p0

    .line 101
    :catchall_0
    move-exception p0

    .line 102
    monitor-exit v0

    .line 103
    throw p0
.end method
