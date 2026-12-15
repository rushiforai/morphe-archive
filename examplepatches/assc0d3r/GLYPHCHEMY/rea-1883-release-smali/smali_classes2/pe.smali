.class public final Lpe;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lacth;

.field public final b:Laqp;

.field public final c:Lalb;

.field public final d:Z

.field public final e:Landroid/content/Context;

.field public final f:Lpd;

.field public final g:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final h:Lapd;

.field public final i:Lagb;

.field private final j:Laku;

.field private final k:Lavp;

.field private final l:Ljava/util/concurrent/Executor;

.field private final m:Lacth;

.field private n:Ljava/util/Set;

.field private final o:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacth;Landroid/content/Context;Laqp;Lagb;Laku;Lavp;Lalb;ZLjava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "streamSpecsCalculator"

    .line 7
    .line 8
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lpe;->a:Lacth;

    .line 15
    .line 16
    iput-object p3, p0, Lpe;->b:Laqp;

    .line 17
    .line 18
    iput-object p4, p0, Lpe;->i:Lagb;

    .line 19
    .line 20
    iput-object p5, p0, Lpe;->j:Laku;

    .line 21
    .line 22
    iput-object p6, p0, Lpe;->k:Lavp;

    .line 23
    .line 24
    iput-object p7, p0, Lpe;->c:Lalb;

    .line 25
    .line 26
    iput-boolean p8, p0, Lpe;->d:Z

    .line 27
    .line 28
    iput-object p9, p0, Lpe;->l:Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    invoke-static {p2}, Latu;->b(Landroid/content/Context;)Landroid/content/Context;

    .line 31
    .line 32
    .line 33
    move-result-object p2

    .line 34
    const-string p3, "getPersistentApplicationContext(...)"

    .line 35
    .line 36
    invoke-static {p2, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    iput-object p2, p0, Lpe;->e:Landroid/content/Context;

    .line 40
    .line 41
    new-instance p2, Lpd;

    .line 42
    .line 43
    invoke-interface {p1}, Lacth;->a()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p3

    .line 47
    check-cast p3, Lzq;

    .line 48
    .line 49
    invoke-interface {p1}, Lacth;->a()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    check-cast p1, Lzq;

    .line 54
    .line 55
    invoke-virtual {p1}, Lzq;->e()Lya;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-direct {p2, p1}, Lpd;-><init>(Lya;)V

    .line 60
    .line 61
    .line 62
    iput-object p2, p0, Lpe;->f:Lpd;

    .line 63
    .line 64
    new-instance p1, Lmk;

    .line 65
    .line 66
    const/4 p2, 0x6

    .line 67
    invoke-direct {p1, p0, p2}, Lmk;-><init>(Ljava/lang/Object;I)V

    .line 68
    .line 69
    .line 70
    new-instance p2, Lacto;

    .line 71
    .line 72
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 73
    .line 74
    .line 75
    iput-object p2, p0, Lpe;->m:Lacth;

    .line 76
    .line 77
    sget-object p1, Lacuq;->a:Lacuq;

    .line 78
    .line 79
    iput-object p1, p0, Lpe;->n:Ljava/util/Set;

    .line 80
    .line 81
    new-instance p1, Ljava/lang/Object;

    .line 82
    .line 83
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 84
    .line 85
    .line 86
    iput-object p1, p0, Lpe;->o:Ljava/lang/Object;

    .line 87
    .line 88
    new-instance p1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 89
    .line 90
    const/4 p2, 0x0

    .line 91
    invoke-direct {p1, p2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 92
    .line 93
    .line 94
    iput-object p1, p0, Lpe;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 95
    .line 96
    invoke-virtual {p0}, Lpe;->f()Laxn;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    invoke-virtual {p1}, Laxn;->r()Lya;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    invoke-virtual {p1}, Lya;->d()Ljava/util/List;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    if-eqz p1, :cond_0

    .line 109
    .line 110
    new-instance p2, Ljava/util/ArrayList;

    .line 111
    .line 112
    const/16 p3, 0xa

    .line 113
    .line 114
    invoke-static {p1, p3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 115
    .line 116
    .line 117
    move-result p3

    .line 118
    invoke-direct {p2, p3}, Ljava/util/ArrayList;-><init>(I)V

    .line 119
    .line 120
    .line 121
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 122
    .line 123
    .line 124
    move-result-object p1

    .line 125
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 126
    .line 127
    .line 128
    move-result p3

    .line 129
    if-eqz p3, :cond_1

    .line 130
    .line 131
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p3

    .line 135
    check-cast p3, Laju;

    .line 136
    .line 137
    iget-object p3, p3, Laju;->a:Ljava/lang/String;

    .line 138
    .line 139
    invoke-interface {p2, p3}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_0
    sget-object p2, Lacuo;->a:Lacuo;

    .line 144
    .line 145
    :cond_1
    new-instance p1, Lapd;

    .line 146
    .line 147
    iget-object p3, p0, Lpe;->a:Lacth;

    .line 148
    .line 149
    invoke-interface {p3}, Lacth;->a()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object p3

    .line 153
    check-cast p3, Lzq;

    .line 154
    .line 155
    invoke-virtual {p3}, Lzq;->e()Lya;

    .line 156
    .line 157
    .line 158
    move-result-object p3

    .line 159
    invoke-virtual {p3}, Lya;->e()Laalt;

    .line 160
    .line 161
    .line 162
    move-result-object p3

    .line 163
    iget-object p3, p3, Laalt;->d:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p3, Ladl;

    .line 166
    .line 167
    iget-object p3, p3, Ladl;->g:Ladhd;

    .line 168
    .line 169
    iget-object p4, p0, Lpe;->b:Laqp;

    .line 170
    .line 171
    iget-object p4, p4, Laqp;->a:Ljava/util/concurrent/Executor;

    .line 172
    .line 173
    invoke-static {p4}, Lacyo;->aN(Ljava/util/concurrent/Executor;)Ladcf;

    .line 174
    .line 175
    .line 176
    move-result-object p4

    .line 177
    invoke-static {p4}, Ladcl;->g(Lacwc;)Ladci;

    .line 178
    .line 179
    .line 180
    move-result-object p4

    .line 181
    iget-object p5, p0, Lpe;->e:Landroid/content/Context;

    .line 182
    .line 183
    invoke-direct {p1, p3, p4, p2, p5}, Lapd;-><init>(Ladhd;Ladci;Ljava/util/List;Landroid/content/Context;)V

    .line 184
    .line 185
    .line 186
    iput-object p1, p0, Lpe;->h:Lapd;

    .line 187
    .line 188
    invoke-virtual {p0, p2}, Lpe;->e(Ljava/util/List;)V

    .line 189
    .line 190
    .line 191
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Laqf;
    .locals 2

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lpe;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 7
    .line 8
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Lpe;->f()Laxn;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-virtual {v0}, Laxn;->s()Lpqu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Lsl;

    .line 23
    .line 24
    invoke-static {p1}, Laju;->b(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-direct {v1, p1}, Lsl;-><init>(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    iput-object v1, v0, Lpqu;->c:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object p0, p0, Lpe;->k:Lavp;

    .line 33
    .line 34
    invoke-virtual {v0, p0}, Lpqu;->A(Lavp;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0}, Lpqu;->z()Lso;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-virtual {p0}, Lso;->c()Laqf;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    return-object p0

    .line 46
    :cond_0
    new-instance p0, Laqq;

    .line 47
    .line 48
    invoke-direct {p0}, Laqq;-><init>()V

    .line 49
    .line 50
    .line 51
    throw p0
.end method

.method public final b(Ljava/util/List;)Ljava/util/Set;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const-string v1, "CXCP"

    .line 4
    .line 5
    invoke-virtual {v0}, Lpe;->f()Laxn;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-static/range {p1 .. p1}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    const-string v4, "cameraAppComponent"

    .line 14
    .line 15
    invoke-static {v2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    const-string v4, "cameraIdList"

    .line 19
    .line 20
    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    iget-object v4, v0, Lpe;->k:Lavp;

    .line 24
    .line 25
    const-string v5, "streamSpecsCalculator"

    .line 26
    .line 27
    invoke-static {v4, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    const/4 v5, 0x6

    .line 31
    :try_start_0
    new-instance v6, Ljava/util/ArrayList;

    .line 32
    .line 33
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v2}, Laxn;->r()Lya;

    .line 37
    .line 38
    .line 39
    move-result-object v7
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_2

    .line 40
    iget-object v8, v0, Lpe;->j:Laku;

    .line 41
    .line 42
    const/4 v9, 0x3

    .line 43
    const-string v10, "1"

    .line 44
    .line 45
    const-string v11, "0"

    .line 46
    .line 47
    if-eqz v8, :cond_5

    .line 48
    .line 49
    :try_start_1
    invoke-virtual {v8}, Laku;->b()Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v13
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_1

    .line 53
    if-eqz v13, :cond_1

    .line 54
    .line 55
    :try_start_2
    invoke-virtual {v13}, Ljava/lang/Integer;->intValue()I

    .line 56
    .line 57
    .line 58
    move-result v14
    :try_end_2
    .catch Laab; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_1

    .line 59
    const-string v15, "LENS_FACING"

    .line 60
    .line 61
    const/4 v12, 0x1

    .line 62
    if-ne v14, v12, :cond_0

    .line 63
    .line 64
    :try_start_3
    invoke-static {v11}, Laju;->b(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-static {v7, v11}, Ljz;->aa(Lya;Ljava/lang/String;)Lzk;

    .line 68
    .line 69
    .line 70
    move-result-object v7

    .line 71
    sget-object v13, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 72
    .line 73
    invoke-static {v13, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    invoke-interface {v7, v13}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    check-cast v7, Ljava/lang/Integer;

    .line 81
    .line 82
    if-eqz v7, :cond_1

    .line 83
    .line 84
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 85
    .line 86
    .line 87
    move-result v7

    .line 88
    if-ne v7, v12, :cond_1

    .line 89
    .line 90
    move-object v12, v10

    .line 91
    goto :goto_1

    .line 92
    :cond_0
    invoke-virtual {v13}, Ljava/lang/Integer;->intValue()I

    .line 93
    .line 94
    .line 95
    move-result v12

    .line 96
    if-nez v12, :cond_1

    .line 97
    .line 98
    invoke-static {v10}, Laju;->b(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    invoke-static {v7, v10}, Ljz;->aa(Lya;Ljava/lang/String;)Lzk;

    .line 102
    .line 103
    .line 104
    move-result-object v7

    .line 105
    sget-object v12, Landroid/hardware/camera2/CameraCharacteristics;->LENS_FACING:Landroid/hardware/camera2/CameraCharacteristics$Key;

    .line 106
    .line 107
    invoke-static {v12, v15}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 108
    .line 109
    .line 110
    invoke-interface {v7, v12}, Lzk;->ds(Landroid/hardware/camera2/CameraCharacteristics$Key;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    check-cast v7, Ljava/lang/Integer;

    .line 115
    .line 116
    if-eqz v7, :cond_1

    .line 117
    .line 118
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 119
    .line 120
    .line 121
    move-result v7
    :try_end_3
    .catch Laab; {:try_start_3 .. :try_end_3} :catch_0
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_1

    .line 122
    if-nez v7, :cond_1

    .line 123
    .line 124
    move-object v12, v11

    .line 125
    goto :goto_1

    .line 126
    :catch_0
    :try_start_4
    invoke-static {v1, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 127
    .line 128
    .line 129
    move-result v7

    .line 130
    if-eqz v7, :cond_1

    .line 131
    .line 132
    const-string v7, "Received Do Not Disturb exception while deciding camera id to skip. Please turn off Do Not Disturb mode"

    .line 133
    .line 134
    invoke-static {v1, v7}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_4
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_1

    .line 135
    .line 136
    .line 137
    goto :goto_0

    .line 138
    :catch_1
    :try_start_5
    invoke-static {v1, v9}, Lamq;->f(Ljava/lang/String;I)Z

    .line 139
    .line 140
    .line 141
    :cond_1
    :goto_0
    const/4 v12, 0x0

    .line 142
    :goto_1
    new-instance v7, Ljava/util/ArrayList;

    .line 143
    .line 144
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 145
    .line 146
    .line 147
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 152
    .line 153
    .line 154
    move-result v13

    .line 155
    if-eqz v13, :cond_3

    .line 156
    .line 157
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v13

    .line 161
    check-cast v13, Ljava/lang/String;

    .line 162
    .line 163
    invoke-static {v13, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 164
    .line 165
    .line 166
    move-result v14

    .line 167
    if-nez v14, :cond_2

    .line 168
    .line 169
    invoke-virtual {v2}, Laxn;->s()Lpqu;

    .line 170
    .line 171
    .line 172
    move-result-object v14

    .line 173
    new-instance v15, Lsl;

    .line 174
    .line 175
    invoke-static {v13}, Laju;->b(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    invoke-direct {v15, v13}, Lsl;-><init>(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    iput-object v15, v14, Lpqu;->c:Ljava/lang/Object;

    .line 182
    .line 183
    invoke-virtual {v14, v4}, Lpqu;->A(Lavp;)V

    .line 184
    .line 185
    .line 186
    invoke-virtual {v14}, Lpqu;->z()Lso;

    .line 187
    .line 188
    .line 189
    move-result-object v13

    .line 190
    invoke-virtual {v13}, Lso;->c()Laqf;

    .line 191
    .line 192
    .line 193
    move-result-object v13

    .line 194
    invoke-interface {v13}, Laqf;->d()Laqd;

    .line 195
    .line 196
    .line 197
    move-result-object v13

    .line 198
    const-string v14, "getCameraInfoInternal(...)"

    .line 199
    .line 200
    invoke-static {v13, v14}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    invoke-interface {v7, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 204
    .line 205
    .line 206
    :cond_2
    goto :goto_2

    .line 207
    :cond_3
    invoke-virtual {v8, v7}, Laku;->c(Ljava/util/List;)Ljava/util/List;

    .line 208
    .line 209
    .line 210
    move-result-object v2

    .line 211
    const-string v3, "filter(...)"

    .line 212
    .line 213
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 221
    .line 222
    .line 223
    move-result v3

    .line 224
    if-eqz v3, :cond_4

    .line 225
    .line 226
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 227
    .line 228
    .line 229
    move-result-object v3

    .line 230
    check-cast v3, Laks;

    .line 231
    .line 232
    const-string v4, "null cannot be cast to non-null type androidx.camera.core.impl.CameraInfoInternal"

    .line 233
    .line 234
    invoke-static {v3, v4}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 235
    .line 236
    .line 237
    check-cast v3, Laqd;

    .line 238
    .line 239
    invoke-interface {v3}, Laqd;->l()Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object v3

    .line 243
    const-string v4, "getCameraId(...)"

    .line 244
    .line 245
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    invoke-interface {v6, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_5
    .catch Ljava/lang/IllegalStateException; {:try_start_5 .. :try_end_5} :catch_2

    .line 249
    .line 250
    .line 251
    goto :goto_3

    .line 252
    :cond_4
    move-object v3, v6

    .line 253
    :cond_5
    new-instance v2, Ljava/util/LinkedHashSet;

    .line 254
    .line 255
    invoke-virtual {v0}, Lpe;->f()Laxn;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    invoke-virtual {v0}, Laxn;->r()Lya;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    const-string v4, "availableCameraIds"

    .line 264
    .line 265
    invoke-static {v3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    new-instance v4, Ljava/util/ArrayList;

    .line 269
    .line 270
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 271
    .line 272
    .line 273
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 274
    .line 275
    .line 276
    move-result-object v3

    .line 277
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 278
    .line 279
    .line 280
    move-result v5

    .line 281
    if-eqz v5, :cond_7

    .line 282
    .line 283
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v5

    .line 287
    move-object v6, v5

    .line 288
    check-cast v6, Ljava/lang/String;

    .line 289
    .line 290
    invoke-static {v6, v11}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 291
    .line 292
    .line 293
    move-result v7

    .line 294
    if-nez v7, :cond_6

    .line 295
    .line 296
    invoke-static {v6, v10}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 297
    .line 298
    .line 299
    move-result v7

    .line 300
    if-nez v7, :cond_6

    .line 301
    .line 302
    invoke-static {v6, v0}, La;->bP(Ljava/lang/String;Lya;)Z

    .line 303
    .line 304
    .line 305
    move-result v6

    .line 306
    if-nez v6, :cond_6

    .line 307
    .line 308
    invoke-static {v1, v9}, Lamq;->f(Ljava/lang/String;I)Z

    .line 309
    .line 310
    .line 311
    goto :goto_5

    .line 312
    :cond_6
    invoke-interface {v4, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 313
    .line 314
    .line 315
    :goto_5
    goto :goto_4

    .line 316
    :cond_7
    invoke-direct {v2, v4}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V

    .line 317
    .line 318
    .line 319
    return-object v2

    .line 320
    :catch_2
    move-exception v0

    .line 321
    invoke-static {v1, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 322
    .line 323
    .line 324
    move-result v2

    .line 325
    if-eqz v2, :cond_8

    .line 326
    .line 327
    const-string v2, "Error while accessing info about cameras."

    .line 328
    .line 329
    invoke-static {v1, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 330
    .line 331
    .line 332
    :cond_8
    new-instance v1, Lamp;

    .line 333
    .line 334
    invoke-direct {v1, v0}, Lamp;-><init>(Ljava/lang/Throwable;)V

    .line 335
    .line 336
    .line 337
    throw v1
.end method

.method public final c()Ljava/util/Set;
    .locals 2

    .line 1
    iget-object v0, p0, Lpe;->o:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Lpe;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 5
    .line 6
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    sget-object p0, Lacuq;->a:Lacuq;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    monitor-exit v0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    :try_start_1
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 17
    .line 18
    iget-object p0, p0, Lpe;->n:Ljava/util/Set;

    .line 19
    .line 20
    invoke-direct {v1, p0}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 21
    .line 22
    .line 23
    monitor-exit v0

    .line 24
    move-object p0, v1

    .line 25
    :goto_0
    return-object p0

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    monitor-exit v0

    .line 28
    throw p0
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Lpe;->b:Laqp;

    .line 2
    .line 3
    iget-object v0, v0, Laqp;->a:Ljava/util/concurrent/Executor;

    .line 4
    .line 5
    instance-of v1, v0, Ljava/util/concurrent/ExecutorService;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast v0, Ljava/util/concurrent/ExecutorService;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v0, 0x0

    .line 13
    :goto_0
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/concurrent/ExecutorService;->isShutdown()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    const/4 v1, 0x1

    .line 20
    if-ne v0, v1, :cond_1

    .line 21
    .line 22
    iget-object p0, p0, Lpe;->i:Lagb;

    .line 23
    .line 24
    invoke-virtual {p0}, Lagb;->b()V

    .line 25
    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_1
    :try_start_0
    iget-object v0, p0, Lpe;->l:Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    new-instance v1, Lms;

    .line 31
    .line 32
    const/4 v2, 0x2

    .line 33
    invoke-direct {v1, p0, v2}, Lms;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :catch_0
    iget-object p0, p0, Lpe;->i:Lagb;

    .line 41
    .line 42
    invoke-virtual {p0}, Lagb;->b()V

    .line 43
    .line 44
    .line 45
    :goto_1
    return-void
.end method

.method public final e(Ljava/util/List;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lpe;->g:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lpe;->b(Ljava/util/List;)Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iget-object v1, p0, Lpe;->o:Ljava/lang/Object;

    .line 14
    .line 15
    monitor-enter v1

    .line 16
    :try_start_0
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-nez v0, :cond_1

    .line 21
    .line 22
    iget-object v0, p0, Lpe;->n:Ljava/util/Set;

    .line 23
    .line 24
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-nez v0, :cond_1

    .line 29
    .line 30
    const-string v0, "CXCP"

    .line 31
    .line 32
    const/4 v2, 0x3

    .line 33
    invoke-static {v0, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_0

    .line 38
    .line 39
    iget-object v0, p0, Lpe;->n:Ljava/util/Set;

    .line 40
    .line 41
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    :cond_0
    iput-object p1, p0, Lpe;->n:Ljava/util/Set;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 48
    .line 49
    :cond_1
    monitor-exit v1

    .line 50
    :cond_2
    return-void

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    monitor-exit v1

    .line 53
    throw p0
.end method

.method public final f()Laxn;
    .locals 0

    .line 1
    iget-object p0, p0, Lpe;->m:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Laxn;

    .line 8
    .line 9
    return-object p0
.end method
