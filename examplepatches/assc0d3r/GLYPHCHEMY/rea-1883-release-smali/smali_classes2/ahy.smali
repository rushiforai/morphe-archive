.class public final Lahy;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lzb;

.field public final b:Lahw;

.field public final c:Ljava/util/List;

.field public final d:Ladjd;

.field private final e:Lzf;


# direct methods
.method public constructor <init>(Lzpm;Lzf;Lzb;Laib;Ljava/util/List;Laef;)V
    .locals 14

    .line 1
    move-object/from16 v1, p3

    .line 2
    .line 3
    move-object/from16 v2, p4

    .line 4
    .line 5
    move-object/from16 v3, p5

    .line 6
    .line 7
    move-object/from16 v4, p6

    .line 8
    .line 9
    const-string v5, "threads"

    .line 10
    .line 11
    invoke-static {p1, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string v5, "graphListener3A"

    .line 15
    .line 16
    invoke-static {v2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    const-string v5, "graphListeners"

    .line 20
    .line 21
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    const-string v5, "camera2Quirks"

    .line 25
    .line 26
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 30
    .line 31
    .line 32
    move-object/from16 v5, p2

    .line 33
    .line 34
    iput-object v5, p0, Lahy;->e:Lzf;

    .line 35
    .line 36
    iput-object v1, p0, Lahy;->a:Lzb;

    .line 37
    .line 38
    iget-object v6, v1, Lzb;->l:Ljava/util/List;

    .line 39
    .line 40
    iput-object v6, p0, Lahy;->c:Ljava/util/List;

    .line 41
    .line 42
    iget-object v2, v1, Lzb;->j:Ljava/util/Map;

    .line 43
    .line 44
    iget-object v6, v1, Lzb;->m:Ljava/util/Map;

    .line 45
    .line 46
    sget-object v7, Lael;->a:Laka;

    .line 47
    .line 48
    sget-object v7, Lael;->c:Laka;

    .line 49
    .line 50
    invoke-interface {v2, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v8

    .line 54
    sget-object v9, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 55
    .line 56
    invoke-static {v8, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v8

    .line 60
    const/4 v10, 0x0

    .line 61
    const-string v11, "CXCP"

    .line 62
    .line 63
    if-nez v8, :cond_0

    .line 64
    .line 65
    invoke-static {v10, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v8

    .line 69
    if-eqz v8, :cond_1

    .line 70
    .line 71
    :cond_0
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    const-string v8, " is set to true, ignoring GraphState3A parameters."

    .line 75
    .line 76
    invoke-static {v7}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    invoke-virtual {v7, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v7

    .line 84
    invoke-static {v11, v7}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 85
    .line 86
    .line 87
    :cond_1
    iget-object v1, v1, Lzb;->n:Lzd;

    .line 88
    .line 89
    iget-object v4, v4, Laef;->d:Ljz;

    .line 90
    .line 91
    iget-object v1, v1, Lzd;->f:Laie;

    .line 92
    .line 93
    sget-object v4, Laef;->a:Ljava/util/Map;

    .line 94
    .line 95
    sget-object v7, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 96
    .line 97
    invoke-interface {v4, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v4

    .line 101
    check-cast v4, Ljava/util/Set;

    .line 102
    .line 103
    const/4 v7, 0x1

    .line 104
    const/4 v8, 0x0

    .line 105
    if-eqz v4, :cond_2

    .line 106
    .line 107
    sget-object v9, Landroid/os/Build;->DEVICE:Ljava/lang/String;

    .line 108
    .line 109
    invoke-interface {v4, v9}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 110
    .line 111
    .line 112
    move-result v4

    .line 113
    if-ne v4, v7, :cond_2

    .line 114
    .line 115
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 116
    .line 117
    const/16 v9, 0x22

    .line 118
    .line 119
    if-ge v4, v9, :cond_2

    .line 120
    .line 121
    const/16 v4, 0xa

    .line 122
    .line 123
    goto :goto_0

    .line 124
    :cond_2
    move v4, v8

    .line 125
    :goto_0
    iget v9, v1, Laie;->b:I

    .line 126
    .line 127
    iget v1, v1, Laie;->a:I

    .line 128
    .line 129
    invoke-static {v4, v1}, Ljava/lang/Math;->max(II)I

    .line 130
    .line 131
    .line 132
    move-result v1

    .line 133
    if-eqz v1, :cond_3

    .line 134
    .line 135
    new-instance v10, Lahg;

    .line 136
    .line 137
    int-to-long v12, v1

    .line 138
    invoke-direct {v10, v12, v13}, Lahg;-><init>(J)V

    .line 139
    .line 140
    .line 141
    :cond_3
    new-instance v1, Lahw;

    .line 142
    .line 143
    invoke-static {v10}, Lzws;->am(Ljava/lang/Object;)Ljava/util/List;

    .line 144
    .line 145
    .line 146
    move-result-object v4

    .line 147
    invoke-static {v3, v4}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    const/4 v3, 0x2

    .line 152
    new-array v3, v3, [Ljava/lang/Object;

    .line 153
    .line 154
    aput-object p4, v3, v8

    .line 155
    .line 156
    aput-object v10, v3, v7

    .line 157
    .line 158
    invoke-static {v3}, Lzws;->an([Ljava/lang/Object;)Ljava/util/List;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    move-object v5, v3

    .line 163
    move-object v3, v6

    .line 164
    iget-object v6, p1, Lzpm;->g:Ljava/lang/Object;

    .line 165
    .line 166
    iget-object v0, p1, Lzpm;->f:Ljava/lang/Object;

    .line 167
    .line 168
    move-object v7, v0

    .line 169
    check-cast v7, Ladcf;

    .line 170
    .line 171
    move-object v0, v1

    .line 172
    move-object/from16 v1, p2

    .line 173
    .line 174
    invoke-direct/range {v0 .. v7}, Lahw;-><init>(Lzf;Ljava/util/Map;Ljava/util/Map;Ljava/util/List;Ljava/util/List;Ladci;Ladcf;)V

    .line 175
    .line 176
    .line 177
    iput-object v0, p0, Lahy;->b:Lahw;

    .line 178
    .line 179
    if-eqz v10, :cond_5

    .line 180
    .line 181
    iget-object v1, v10, Lahg;->b:Lahw;

    .line 182
    .line 183
    if-nez v1, :cond_4

    .line 184
    .line 185
    iput-object v0, v10, Lahg;->b:Lahw;

    .line 186
    .line 187
    invoke-virtual {v0, v8}, Lahw;->i(Z)V

    .line 188
    .line 189
    .line 190
    iget-wide v1, v10, Lahg;->a:J

    .line 191
    .line 192
    new-instance v3, Ljava/lang/StringBuilder;

    .line 193
    .line 194
    const-string v4, "Capture processing has been disabled for "

    .line 195
    .line 196
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    const-string v0, " until "

    .line 203
    .line 204
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 205
    .line 206
    .line 207
    invoke-virtual {v3, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 208
    .line 209
    .line 210
    const-string v0, " frames have been completed."

    .line 211
    .line 212
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 213
    .line 214
    .line 215
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 216
    .line 217
    .line 218
    move-result-object v0

    .line 219
    invoke-static {v11, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 220
    .line 221
    .line 222
    goto :goto_1

    .line 223
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 224
    .line 225
    const-string v0, "GraphLoop has already been set!"

    .line 226
    .line 227
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 228
    .line 229
    .line 230
    throw p0

    .line 231
    :cond_5
    :goto_1
    sget-object v0, Laai;->a:Laai;

    .line 232
    .line 233
    invoke-static {v0}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    iput-object v0, p0, Lahy;->d:Ladjd;

    .line 238
    .line 239
    return-void
.end method


# virtual methods
.method public final a()Labd;
    .locals 0

    .line 1
    iget-object p0, p0, Lahy;->b:Lahw;

    .line 2
    .line 3
    invoke-virtual {p0}, Lahw;->a()Labd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final b(Laaf;)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    :goto_0
    iget-object v0, p0, Lahy;->d:Ladjd;

    .line 8
    .line 9
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    move-object v2, v1

    .line 14
    check-cast v2, Laak;

    .line 15
    .line 16
    instance-of v3, v2, Laaj;

    .line 17
    .line 18
    if-nez v3, :cond_0

    .line 19
    .line 20
    instance-of v2, v2, Laai;

    .line 21
    .line 22
    if-nez v2, :cond_0

    .line 23
    .line 24
    move-object v2, p1

    .line 25
    goto :goto_1

    .line 26
    :cond_0
    sget-object v2, Laai;->a:Laai;

    .line 27
    .line 28
    :goto_1
    invoke-virtual {v0, v1, v2}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v0

    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    iget-object p0, p0, Lahy;->c:Ljava/util/List;

    .line 35
    .line 36
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_1

    .line 45
    .line 46
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Lbfo;

    .line 51
    .line 52
    iget-object v1, v0, Lbfo;->c:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-virtual {v0}, Lbfo;->c()Lahd;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    check-cast v1, Lpn;

    .line 59
    .line 60
    invoke-virtual {v1, v0, p1}, Lpn;->b(Lahd;Laak;)V

    .line 61
    .line 62
    .line 63
    goto :goto_2

    .line 64
    :cond_1
    return-void

    .line 65
    :cond_2
    goto :goto_0
.end method

.method public final c(Labd;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lahy;->b:Lahw;

    .line 2
    .line 3
    iget-object v0, p0, Lahw;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lahw;->e:Labd;

    .line 7
    .line 8
    iput-object p1, p0, Lahw;->e:Labd;

    .line 9
    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    if-eqz p1, :cond_2

    .line 13
    .line 14
    :cond_0
    if-eqz p1, :cond_1

    .line 15
    .line 16
    iget-object v1, p0, Lahw;->l:Lmbk;

    .line 17
    .line 18
    new-instance v2, Laho;

    .line 19
    .line 20
    invoke-direct {v2, p1}, Laho;-><init>(Labd;)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1, v2}, Lmbk;->w(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget-object v1, p0, Lahw;->l:Lmbk;

    .line 28
    .line 29
    sget-object v2, Lahl;->d:Lahl;

    .line 30
    .line 31
    invoke-virtual {v1, v2}, Lmbk;->w(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    .line 34
    :cond_2
    :goto_0
    monitor-exit v0

    .line 35
    if-nez p1, :cond_3

    .line 36
    .line 37
    iget-object p0, p0, Lahw;->b:Ljava/util/List;

    .line 38
    .line 39
    invoke-interface {p0}, Ljava/util/Collection;->size()I

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    const/4 v0, 0x0

    .line 44
    :goto_1
    if-ge v0, p1, :cond_3

    .line 45
    .line 46
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    check-cast v1, Lahs;

    .line 51
    .line 52
    invoke-interface {v1}, Lahs;->r()V

    .line 53
    .line 54
    .line 55
    add-int/lit8 v0, v0, 0x1

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_3
    return-void

    .line 59
    :catchall_0
    move-exception p0

    .line 60
    monitor-exit v0

    .line 61
    throw p0
.end method

.method public final d(Ljava/util/Map;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lahy;->b:Lahw;

    .line 2
    .line 3
    iget-object v0, p0, Lahw;->d:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lahw;->l:Lmbk;

    .line 7
    .line 8
    new-instance v2, Lahn;

    .line 9
    .line 10
    iget-object p0, p0, Lahw;->f:Lahx;

    .line 11
    .line 12
    invoke-direct {v2, p0, p1}, Lahn;-><init>(Lahx;Ljava/util/Map;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1, v2}, Lmbk;->w(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 16
    .line 17
    .line 18
    monitor-exit v0

    .line 19
    return-void

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    monitor-exit v0

    .line 22
    throw p0
.end method

.method public final e(Ljava/util/Map;)Z
    .locals 1

    .line 1
    const-string v0, "parameters"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lahy;->b:Lahw;

    .line 10
    .line 11
    invoke-virtual {p0}, Lahw;->a()Labd;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    iget-object p0, p0, Lahw;->l:Lmbk;

    .line 18
    .line 19
    new-instance v0, Lahq;

    .line 20
    .line 21
    invoke-direct {v0, p1}, Lahq;-><init>(Ljava/util/Map;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v0}, Lmbk;->w(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    return p0

    .line 29
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 30
    .line 31
    const-string p1, "Cannot submit parameters without an active repeating request!"

    .line 32
    .line 33
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw p0
.end method

.method public final f()V
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lahy;->d:Ladjd;

    .line 5
    .line 6
    sget-object v1, Laai;->a:Laai;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Ladjd;->e(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lahy;->b:Lahw;

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-virtual {v0, v2}, Lahw;->j(Lahz;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lahy;->c:Ljava/util/List;

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lbfo;

    .line 34
    .line 35
    invoke-virtual {v0}, Lbfo;->c()Lahd;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iget-object v0, v0, Lbfo;->c:Ljava/lang/Object;

    .line 40
    .line 41
    check-cast v0, Lpn;

    .line 42
    .line 43
    invoke-virtual {v0, v2, v1}, Lpn;->b(Lahd;Laak;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "GraphProcessor(cameraGraph: "

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lahy;->e:Lzf;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 11
    .line 12
    .line 13
    const/16 p0, 0x29

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method
