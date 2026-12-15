.class public final Luqs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lulk;
.implements Lukn;


# static fields
.field public static final a:J


# instance fields
.field public final b:Lucj;

.field private d:Lurb;

.field private final e:Z

.field private final f:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->DAYS:Ljava/util/concurrent/TimeUnit;

    .line 2
    .line 3
    const-wide/32 v0, 0x5265c00

    .line 4
    .line 5
    .line 6
    sput-wide v0, Luqs;->a:J

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Luqr;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Luqr;->b:Lurb;

    .line 5
    .line 6
    iput-object v0, p0, Luqs;->d:Lurb;

    .line 7
    .line 8
    iget-object v0, p1, Luqr;->e:Lucj;

    .line 9
    .line 10
    iput-object v0, p0, Luqs;->b:Lucj;

    .line 11
    .line 12
    iget-boolean v0, p1, Luqr;->c:Z

    .line 13
    .line 14
    iput-boolean v0, p0, Luqs;->e:Z

    .line 15
    .line 16
    iget-wide v0, p1, Luqr;->d:J

    .line 17
    .line 18
    iput-wide v0, p0, Luqs;->f:J

    .line 19
    .line 20
    return-void
.end method


# virtual methods
.method public final a(Lulo;)Lulh;
    .locals 3

    .line 1
    invoke-virtual {p1}, Lulo;->g()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_1

    .line 10
    .line 11
    invoke-virtual {p1}, Lulo;->c()J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    invoke-virtual {p1}, Lulo;->k()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    sget p1, Luju;->a:I

    .line 20
    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-static {p0}, Luju;->e(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    new-instance p1, Lulh;

    .line 27
    .line 28
    const-string v2, "compressedSize"

    .line 29
    .line 30
    invoke-static {v2, v0, v1}, Lulc;->n(Ljava/lang/String;J)V

    .line 31
    .line 32
    .line 33
    invoke-direct {p1, v0, v1, p0}, Lulh;-><init>(JLjava/lang/String;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    sget-object p0, Lujt;->a:Lxin;

    .line 38
    .line 39
    const/4 p1, 0x0

    .line 40
    :goto_0
    return-object p1
.end method

.method public final declared-synchronized b(Lukd;)Lycb;
    .locals 13

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lujt;->a:Lxin;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 3
    .line 4
    :try_start_1
    iget-object v0, p0, Luqs;->d:Lurb;

    .line 5
    .line 6
    iget-object v1, p0, Luqs;->b:Lucj;

    .line 7
    .line 8
    invoke-virtual {p1}, Lukd;->toString()Ljava/lang/String;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 13
    .line 14
    .line 15
    move-result-wide v3

    .line 16
    sget-object v2, Luqw;->a:Ljava/lang/Object;

    .line 17
    .line 18
    const-string v2, "ScheduledDownloadManager.java"

    .line 19
    .line 20
    const-wide/16 v5, 0x0

    .line 21
    .line 22
    cmp-long v5, v3, v5

    .line 23
    .line 24
    if-lez v5, :cond_7

    .line 25
    .line 26
    sget-object v5, Luqw;->a:Ljava/lang/Object;

    .line 27
    .line 28
    monitor-enter v5
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Lura; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 29
    :try_start_2
    sget-object v6, Luqw;->c:Ljava/util/Map;

    .line 30
    .line 31
    invoke-interface {v6, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    check-cast v7, Lycb;

    .line 36
    .line 37
    if-eqz v7, :cond_0

    .line 38
    .line 39
    monitor-exit v5

    .line 40
    goto/16 :goto_1

    .line 41
    .line 42
    :cond_0
    invoke-virtual {v1, p1}, Lucj;->a(Ljava/lang/String;)Lumg;

    .line 43
    .line 44
    .line 45
    move-result-object v7

    .line 46
    const/4 v8, 0x0

    .line 47
    if-eqz v7, :cond_5

    .line 48
    .line 49
    iget-boolean v9, v7, Lumg;->c:Z

    .line 50
    .line 51
    const/4 v10, 0x1

    .line 52
    if-nez v9, :cond_4

    .line 53
    .line 54
    sget-object v9, Luqw;->e:Lvpu;

    .line 55
    .line 56
    invoke-virtual {v9, p1}, Lvpu;->c(Ljava/lang/String;)Z

    .line 57
    .line 58
    .line 59
    move-result v11

    .line 60
    if-eqz v11, :cond_2

    .line 61
    .line 62
    sget-object v0, Lujt;->a:Lxin;

    .line 63
    .line 64
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    check-cast v0, Lxij;

    .line 69
    .line 70
    const-string v1, "com/google/android/libraries/micore/superpacks/scheduling/ScheduledDownloadManager"

    .line 71
    .line 72
    const-string v3, "cancel"

    .line 73
    .line 74
    const/16 v4, 0xe0

    .line 75
    .line 76
    invoke-interface {v0, v1, v3, v4, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    check-cast v0, Lxij;

    .line 81
    .line 82
    const-string v1, "Canceling active download: %s"

    .line 83
    .line 84
    invoke-virtual {v7}, Lumg;->f()Lukd;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    invoke-virtual {v2, v10}, Lukd;->e(Z)Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v2

    .line 92
    invoke-interface {v0, v1, v2}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    iget-object v0, v9, Lvpu;->b:Ljava/lang/Object;

    .line 96
    .line 97
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    check-cast v0, Lupr;

    .line 102
    .line 103
    if-eqz v0, :cond_1

    .line 104
    .line 105
    sget-object v1, Lupm;->b:Lupm;

    .line 106
    .line 107
    iget-object v2, v9, Lvpu;->d:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast v2, Lucg;

    .line 110
    .line 111
    invoke-virtual {v0, v1, v2}, Lupr;->b(Lupm;Lucg;)V

    .line 112
    .line 113
    .line 114
    :cond_1
    new-instance v7, Lyco;

    .line 115
    .line 116
    invoke-direct {v7}, Lyco;-><init>()V

    .line 117
    .line 118
    .line 119
    invoke-interface {v6, p1, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    monitor-exit v5

    .line 123
    goto :goto_1

    .line 124
    :cond_2
    sget-object v6, Lujt;->a:Lxin;

    .line 125
    .line 126
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object v6

    .line 130
    check-cast v6, Lxij;

    .line 131
    .line 132
    const-string v9, "com/google/android/libraries/micore/superpacks/scheduling/ScheduledDownloadManager"

    .line 133
    .line 134
    const-string v11, "cancel"

    .line 135
    .line 136
    const/16 v12, 0xf1

    .line 137
    .line 138
    invoke-interface {v6, v9, v11, v12, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    check-cast v2, Lxij;

    .line 143
    .line 144
    const-string v6, "Canceling inactive download: %s"

    .line 145
    .line 146
    invoke-virtual {v7}, Lumg;->f()Lukd;

    .line 147
    .line 148
    .line 149
    move-result-object v7

    .line 150
    invoke-virtual {v7, v10}, Lukd;->e(Z)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object v7

    .line 154
    invoke-interface {v2, v6, v7}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    sget-object v2, Luqw;->b:Ljava/util/Map;

    .line 158
    .line 159
    invoke-interface {v2, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v2

    .line 163
    check-cast v2, Lyco;

    .line 164
    .line 165
    if-eqz v2, :cond_3

    .line 166
    .line 167
    invoke-virtual {v2, v8}, Lyco;->cancel(Z)Z

    .line 168
    .line 169
    .line 170
    :cond_3
    invoke-virtual {v1, p1}, Lucj;->c(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    move v8, v10

    .line 174
    goto :goto_0

    .line 175
    :cond_4
    sget-object v6, Lujt;->a:Lxin;

    .line 176
    .line 177
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v6

    .line 181
    check-cast v6, Lxij;

    .line 182
    .line 183
    const-string v9, "com/google/android/libraries/micore/superpacks/scheduling/ScheduledDownloadManager"

    .line 184
    .line 185
    const-string v11, "cancel"

    .line 186
    .line 187
    const/16 v12, 0x102

    .line 188
    .line 189
    invoke-interface {v6, v9, v11, v12, v2}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    check-cast v2, Lxij;

    .line 194
    .line 195
    const-string v6, "Canceling completed download: %s"

    .line 196
    .line 197
    invoke-virtual {v7}, Lumg;->f()Lukd;

    .line 198
    .line 199
    .line 200
    move-result-object v7

    .line 201
    invoke-virtual {v7, v10}, Lukd;->e(Z)Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object v7

    .line 205
    invoke-interface {v2, v6, v7}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {v1, p1}, Lucj;->c(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    :cond_5
    :goto_0
    monitor-exit v5
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 212
    if-eqz v8, :cond_6

    .line 213
    .line 214
    :try_start_3
    const-string v5, "download cancelled"

    .line 215
    .line 216
    const/4 v2, 0x0

    .line 217
    invoke-static/range {v0 .. v5}, Luqw;->b(Lurb;Lucj;Luqy;JLjava/lang/String;)V

    .line 218
    .line 219
    .line 220
    :cond_6
    sget-object v7, Lybx;->a:Lycb;
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_1
    .catch Lura; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 221
    .line 222
    :goto_1
    monitor-exit p0

    .line 223
    goto :goto_4

    .line 224
    :goto_2
    :try_start_4
    monitor-exit v5
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 225
    :try_start_5
    throw p1

    .line 226
    :catchall_0
    move-exception v0

    .line 227
    move-object p1, v0

    .line 228
    goto :goto_2

    .line 229
    :cond_7
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 230
    .line 231
    invoke-direct {p1}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 232
    .line 233
    .line 234
    throw p1
    :try_end_5
    .catch Ljava/io/IOException; {:try_start_5 .. :try_end_5} :catch_1
    .catch Lura; {:try_start_5 .. :try_end_5} :catch_0
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 235
    :catch_0
    move-exception v0

    .line 236
    goto :goto_3

    .line 237
    :catch_1
    move-exception v0

    .line 238
    :goto_3
    move-object p1, v0

    .line 239
    :try_start_6
    new-instance v7, Lyco;

    .line 240
    .line 241
    invoke-direct {v7, p1}, Lyco;-><init>(Ljava/lang/Throwable;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 242
    .line 243
    .line 244
    monitor-exit p0

    .line 245
    :goto_4
    return-object v7

    .line 246
    :goto_5
    :try_start_7
    monitor-exit p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 247
    throw p1

    .line 248
    :catchall_1
    move-exception v0

    .line 249
    move-object p1, v0

    .line 250
    goto :goto_5
.end method

.method public final c(Lulo;Luli;Ljava/io/File;)Lycb;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    const-string v0, "SqlitePendingDownloadQueue#insert, SQL insert failed, download: "

    .line 6
    .line 7
    sget-object v3, Lujt;->a:Lxin;

    .line 8
    .line 9
    invoke-virtual {v2}, Lulo;->o()Lukd;

    .line 10
    .line 11
    .line 12
    invoke-virtual {v2}, Lulo;->g()Lwyx;

    .line 13
    .line 14
    .line 15
    move-result-object v3

    .line 16
    invoke-virtual {v3}, Lwyx;->isEmpty()Z

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    if-nez v3, :cond_11

    .line 21
    .line 22
    if-nez p2, :cond_0

    .line 23
    .line 24
    sget-object v3, Luli;->g:Luli;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    move-object/from16 v3, p2

    .line 28
    .line 29
    :goto_0
    invoke-virtual {v2}, Lulo;->o()Lukd;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    invoke-virtual {v4}, Lukd;->toString()Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v4

    .line 37
    invoke-static {}, Lumi;->n()Lumh;

    .line 38
    .line 39
    .line 40
    move-result-object v5

    .line 41
    invoke-virtual {v5, v4}, Lumh;->c(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {v2}, Lulo;->e()Luld;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    iput-object v4, v5, Lumh;->a:Luld;

    .line 49
    .line 50
    invoke-virtual {v2}, Lulo;->a()I

    .line 51
    .line 52
    .line 53
    move-result v4

    .line 54
    move-object v6, v3

    .line 55
    check-cast v6, Lule;

    .line 56
    .line 57
    iget-object v7, v6, Lule;->a:Lujf;

    .line 58
    .line 59
    invoke-virtual {v7, v4}, Lujf;->c(I)I

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    invoke-virtual {v5, v4}, Lumh;->d(I)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2}, Lulo;->g()Lwyx;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    invoke-virtual {v5, v4}, Lumh;->l(Lwyx;)V

    .line 71
    .line 72
    .line 73
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 74
    .line 75
    .line 76
    move-result-wide v7

    .line 77
    invoke-virtual {v5, v7, v8}, Lumh;->j(J)V

    .line 78
    .line 79
    .line 80
    iget-boolean v4, v1, Luqs;->e:Z

    .line 81
    .line 82
    invoke-virtual {v3, v4}, Luli;->g(Z)Z

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    invoke-virtual {v5, v3}, Lumh;->h(Z)V

    .line 87
    .line 88
    .line 89
    iget v3, v6, Lule;->c:I

    .line 90
    .line 91
    const/4 v4, 0x1

    .line 92
    const/4 v7, 0x0

    .line 93
    if-eq v3, v4, :cond_1

    .line 94
    .line 95
    move v3, v7

    .line 96
    goto :goto_1

    .line 97
    :cond_1
    move v3, v4

    .line 98
    :goto_1
    invoke-virtual {v5, v3}, Lumh;->f(Z)V

    .line 99
    .line 100
    .line 101
    iget v3, v6, Lule;->d:I

    .line 102
    .line 103
    if-eq v3, v4, :cond_2

    .line 104
    .line 105
    move v3, v7

    .line 106
    goto :goto_2

    .line 107
    :cond_2
    move v3, v4

    .line 108
    :goto_2
    invoke-virtual {v5, v3}, Lumh;->g(Z)V

    .line 109
    .line 110
    .line 111
    iget v3, v6, Lule;->e:I

    .line 112
    .line 113
    if-eq v3, v4, :cond_3

    .line 114
    .line 115
    move v3, v7

    .line 116
    goto :goto_3

    .line 117
    :cond_3
    move v3, v4

    .line 118
    :goto_3
    invoke-virtual {v5, v3}, Lumh;->e(Z)V

    .line 119
    .line 120
    .line 121
    iget-wide v8, v1, Luqs;->f:J

    .line 122
    .line 123
    invoke-virtual {v5, v8, v9}, Lumh;->k(J)V

    .line 124
    .line 125
    .line 126
    invoke-virtual/range {p3 .. p3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    invoke-virtual {v5, v3}, Lumh;->b(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    iget v3, v6, Lule;->f:I

    .line 134
    .line 135
    if-nez v3, :cond_4

    .line 136
    .line 137
    const/4 v3, 0x2

    .line 138
    :cond_4
    invoke-virtual {v5, v3}, Lumh;->i(I)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v5}, Lumh;->a()Lumi;

    .line 142
    .line 143
    .line 144
    move-result-object v9

    .line 145
    new-instance v8, Lumg;

    .line 146
    .line 147
    const-wide/16 v12, 0x0

    .line 148
    .line 149
    const-wide/16 v14, 0x0

    .line 150
    .line 151
    const/4 v10, 0x0

    .line 152
    const/4 v11, 0x0

    .line 153
    invoke-direct/range {v8 .. v15}, Lumg;-><init>(Lumi;ZLjava/lang/String;JJ)V

    .line 154
    .line 155
    .line 156
    :try_start_0
    monitor-enter p0
    :try_end_0
    .catch Lura; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 157
    :try_start_1
    iget-object v9, v1, Luqs;->d:Lurb;

    .line 158
    .line 159
    iget-object v10, v1, Luqs;->b:Lucj;

    .line 160
    .line 161
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 162
    .line 163
    .line 164
    move-result-wide v12

    .line 165
    sget-object v3, Luqw;->a:Ljava/lang/Object;

    .line 166
    .line 167
    const-wide/16 v5, 0x0

    .line 168
    .line 169
    cmp-long v3, v12, v5

    .line 170
    .line 171
    if-lez v3, :cond_10

    .line 172
    .line 173
    invoke-virtual {v8}, Lumg;->l()Ljava/lang/String;

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    sget-object v11, Luqw;->a:Ljava/lang/Object;

    .line 178
    .line 179
    monitor-enter v11
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 180
    :try_start_2
    invoke-virtual {v10, v3}, Lucj;->a(Ljava/lang/String;)Lumg;

    .line 181
    .line 182
    .line 183
    move-result-object v14

    .line 184
    const/4 v15, 0x0

    .line 185
    if-eqz v14, :cond_a

    .line 186
    .line 187
    iget-boolean v0, v14, Lumg;->c:Z

    .line 188
    .line 189
    sget-object v5, Lujt;->a:Lxin;

    .line 190
    .line 191
    if-eqz v0, :cond_7

    .line 192
    .line 193
    invoke-virtual {v10, v3}, Lucj;->c(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    iget-object v0, v14, Lumg;->d:Ljava/lang/String;

    .line 197
    .line 198
    if-eqz v0, :cond_5

    .line 199
    .line 200
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 201
    .line 202
    .line 203
    move-result v3

    .line 204
    if-nez v3, :cond_5

    .line 205
    .line 206
    sget-object v3, Lujt;->a:Lxin;

    .line 207
    .line 208
    new-instance v3, Luqa;

    .line 209
    .line 210
    invoke-direct {v3, v0}, Luqa;-><init>(Ljava/lang/String;)V

    .line 211
    .line 212
    .line 213
    new-instance v0, Lyco;

    .line 214
    .line 215
    invoke-direct {v0, v3}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 216
    .line 217
    .line 218
    monitor-exit v11

    .line 219
    goto :goto_4

    .line 220
    :cond_5
    sget-object v0, Lujt;->a:Lxin;

    .line 221
    .line 222
    invoke-virtual {v14}, Lumg;->i()Lwyx;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 227
    .line 228
    .line 229
    move-result v0

    .line 230
    if-nez v0, :cond_6

    .line 231
    .line 232
    invoke-virtual {v14}, Lumg;->i()Lwyx;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    invoke-virtual {v0, v7}, Lwyx;->get(I)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object v0

    .line 240
    move-object v15, v0

    .line 241
    check-cast v15, Ljava/lang/String;

    .line 242
    .line 243
    :cond_6
    new-instance v0, Lulj;

    .line 244
    .line 245
    invoke-direct {v0, v15}, Lulj;-><init>(Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    new-instance v3, Lybx;

    .line 249
    .line 250
    invoke-direct {v3, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 251
    .line 252
    .line 253
    monitor-exit v11

    .line 254
    move-object v0, v3

    .line 255
    :goto_4
    move-object v4, v8

    .line 256
    goto/16 :goto_8

    .line 257
    .line 258
    :cond_7
    invoke-virtual {v8}, Lumg;->b()I

    .line 259
    .line 260
    .line 261
    move-result v0

    .line 262
    and-int/2addr v0, v4

    .line 263
    if-nez v0, :cond_9

    .line 264
    .line 265
    iget-wide v4, v8, Lumg;->e:J

    .line 266
    .line 267
    move-object/from16 p3, v8

    .line 268
    .line 269
    iget-wide v7, v14, Lumg;->e:J

    .line 270
    .line 271
    cmp-long v0, v4, v7

    .line 272
    .line 273
    if-gez v0, :cond_8

    .line 274
    .line 275
    move-object/from16 v4, p3

    .line 276
    .line 277
    invoke-virtual {v4, v7, v8}, Lumg;->m(J)V

    .line 278
    .line 279
    .line 280
    iget-wide v5, v14, Lumg;->f:J

    .line 281
    .line 282
    iput-wide v5, v4, Lumg;->f:J

    .line 283
    .line 284
    goto :goto_5

    .line 285
    :cond_8
    move-object/from16 v4, p3

    .line 286
    .line 287
    goto :goto_5

    .line 288
    :cond_9
    move-object v4, v8

    .line 289
    :goto_5
    invoke-virtual {v10, v4}, Lucj;->d(Lumg;)V

    .line 290
    .line 291
    .line 292
    goto :goto_6

    .line 293
    :cond_a
    move-object v4, v8

    .line 294
    sget-object v7, Lujt;->a:Lxin;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 295
    .line 296
    :try_start_3
    iget-object v7, v10, Lucj;->a:Ljava/lang/Object;

    .line 297
    .line 298
    invoke-interface {v7}, Luly;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;

    .line 299
    .line 300
    .line 301
    move-result-object v8

    .line 302
    const-string v14, "pending_downloads"

    .line 303
    .line 304
    move-wide/from16 v16, v5

    .line 305
    .line 306
    invoke-virtual {v4}, Lumg;->e()Landroid/content/ContentValues;

    .line 307
    .line 308
    .line 309
    move-result-object v5

    .line 310
    invoke-virtual {v8, v14, v15, v5}, Landroid/database/sqlite/SQLiteDatabase;->insertOrThrow(Ljava/lang/String;Ljava/lang/String;Landroid/content/ContentValues;)J

    .line 311
    .line 312
    .line 313
    move-result-wide v5
    :try_end_3
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 314
    cmp-long v5, v5, v16

    .line 315
    .line 316
    if-ltz v5, :cond_f

    .line 317
    .line 318
    :goto_6
    :try_start_4
    sget-object v0, Luqw;->b:Ljava/util/Map;

    .line 319
    .line 320
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    move-result-object v5

    .line 324
    check-cast v5, Lyco;

    .line 325
    .line 326
    if-nez v5, :cond_b

    .line 327
    .line 328
    new-instance v5, Lyco;

    .line 329
    .line 330
    invoke-direct {v5}, Lyco;-><init>()V

    .line 331
    .line 332
    .line 333
    invoke-interface {v0, v3, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    :cond_b
    sget-object v0, Luqw;->e:Lvpu;

    .line 337
    .line 338
    iget-object v3, v0, Lvpu;->b:Ljava/lang/Object;

    .line 339
    .line 340
    invoke-virtual {v4}, Lumg;->l()Ljava/lang/String;

    .line 341
    .line 342
    .line 343
    move-result-object v6

    .line 344
    invoke-interface {v3, v6}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object v6

    .line 348
    check-cast v6, Lupr;

    .line 349
    .line 350
    if-eqz v6, :cond_e

    .line 351
    .line 352
    invoke-virtual {v4}, Lumg;->a()I

    .line 353
    .line 354
    .line 355
    move-result v7

    .line 356
    iget-object v8, v6, Lupr;->a:Lumg;

    .line 357
    .line 358
    invoke-virtual {v8}, Lumg;->a()I

    .line 359
    .line 360
    .line 361
    move-result v8

    .line 362
    iget-object v14, v6, Lupr;->b:Lukl;

    .line 363
    .line 364
    invoke-static {v4}, Luqz;->a(Lumg;)Lukl;

    .line 365
    .line 366
    .line 367
    move-result-object v15

    .line 368
    invoke-virtual {v14, v15}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 369
    .line 370
    .line 371
    move-result v14

    .line 372
    if-eqz v14, :cond_d

    .line 373
    .line 374
    if-lt v7, v8, :cond_d

    .line 375
    .line 376
    if-le v7, v8, :cond_e

    .line 377
    .line 378
    invoke-virtual {v6}, Lupr;->a()Z

    .line 379
    .line 380
    .line 381
    move-result v7

    .line 382
    if-nez v7, :cond_e

    .line 383
    .line 384
    iput-object v4, v6, Lupr;->a:Lumg;

    .line 385
    .line 386
    invoke-static {v4}, Luqz;->a(Lumg;)Lukl;

    .line 387
    .line 388
    .line 389
    move-result-object v7

    .line 390
    iput-object v7, v6, Lupr;->b:Lukl;

    .line 391
    .line 392
    invoke-interface {v3}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 393
    .line 394
    .line 395
    move-result-object v3

    .line 396
    invoke-interface {v3}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 397
    .line 398
    .line 399
    move-result-object v3

    .line 400
    :goto_7
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 401
    .line 402
    .line 403
    move-result v7

    .line 404
    if-eqz v7, :cond_e

    .line 405
    .line 406
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v7

    .line 410
    check-cast v7, Lupr;

    .line 411
    .line 412
    if-eq v7, v6, :cond_c

    .line 413
    .line 414
    sget-object v8, Lupm;->e:Lupm;

    .line 415
    .line 416
    iget-object v14, v0, Lvpu;->d:Ljava/lang/Object;

    .line 417
    .line 418
    check-cast v14, Lucg;

    .line 419
    .line 420
    invoke-virtual {v7, v8, v14}, Lupr;->b(Lupm;Lucg;)V

    .line 421
    .line 422
    .line 423
    :cond_c
    goto :goto_7

    .line 424
    :cond_d
    sget-object v3, Lupm;->d:Lupm;

    .line 425
    .line 426
    iget-object v0, v0, Lvpu;->d:Ljava/lang/Object;

    .line 427
    .line 428
    check-cast v0, Lucg;

    .line 429
    .line 430
    invoke-virtual {v6, v3, v0}, Lupr;->b(Lupm;Lucg;)V

    .line 431
    .line 432
    .line 433
    :cond_e
    monitor-exit v11
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 434
    :try_start_5
    const-string v14, "download registered"

    .line 435
    .line 436
    const/4 v11, 0x0

    .line 437
    invoke-static/range {v9 .. v14}, Luqw;->b(Lurb;Lucj;Luqy;JLjava/lang/String;)V

    .line 438
    .line 439
    .line 440
    invoke-static {v5}, Lxku;->aj(Lycb;)Lycb;

    .line 441
    .line 442
    .line 443
    move-result-object v0

    .line 444
    :goto_8
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 445
    :try_start_6
    sget-object v1, Luqw;->f:Lucg;

    .line 446
    .line 447
    new-instance v3, Luqq;

    .line 448
    .line 449
    const/4 v5, 0x0

    .line 450
    invoke-direct {v3, v2, v4, v5}, Luqq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 451
    .line 452
    .line 453
    invoke-virtual {v1, v3}, Lucg;->r(Luen;)V
    :try_end_6
    .catch Lura; {:try_start_6 .. :try_end_6} :catch_2
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1

    .line 454
    .line 455
    .line 456
    goto :goto_c

    .line 457
    :cond_f
    :try_start_7
    new-instance v3, Ljava/io/IOException;

    .line 458
    .line 459
    invoke-virtual {v4}, Lumg;->l()Ljava/lang/String;

    .line 460
    .line 461
    .line 462
    move-result-object v5

    .line 463
    new-instance v6, Ljava/lang/StringBuilder;

    .line 464
    .line 465
    invoke-direct {v6, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 466
    .line 467
    .line 468
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 469
    .line 470
    .line 471
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 472
    .line 473
    .line 474
    move-result-object v0

    .line 475
    invoke-direct {v3, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 476
    .line 477
    .line 478
    invoke-interface {v7, v3}, Luly;->a(Ljava/io/IOException;)V

    .line 479
    .line 480
    .line 481
    throw v3
    :try_end_7
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 482
    :catch_0
    move-exception v0

    .line 483
    :try_start_8
    iget-object v3, v10, Lucj;->a:Ljava/lang/Object;

    .line 484
    .line 485
    new-instance v5, Ljava/io/IOException;

    .line 486
    .line 487
    invoke-virtual {v4}, Lumg;->l()Ljava/lang/String;

    .line 488
    .line 489
    .line 490
    move-result-object v4

    .line 491
    const-string v6, "SqlitePendingDownloadQueue#insert, SQL insert failed, download: "

    .line 492
    .line 493
    invoke-virtual {v6, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 494
    .line 495
    .line 496
    move-result-object v4

    .line 497
    invoke-direct {v5, v4, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 498
    .line 499
    .line 500
    invoke-interface {v3, v5}, Luly;->a(Ljava/io/IOException;)V

    .line 501
    .line 502
    .line 503
    throw v5

    .line 504
    :goto_9
    monitor-exit v11
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 505
    :try_start_9
    throw v0

    .line 506
    :catchall_0
    move-exception v0

    .line 507
    goto :goto_9

    .line 508
    :cond_10
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 509
    .line 510
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 511
    .line 512
    .line 513
    throw v0

    .line 514
    :goto_a
    monitor-exit p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 515
    :try_start_a
    throw v0
    :try_end_a
    .catch Lura; {:try_start_a .. :try_end_a} :catch_2
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_1

    .line 516
    :catchall_1
    move-exception v0

    .line 517
    goto :goto_a

    .line 518
    :catch_1
    move-exception v0

    .line 519
    new-instance v1, Lyco;

    .line 520
    .line 521
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 522
    .line 523
    .line 524
    goto :goto_b

    .line 525
    :catch_2
    move-exception v0

    .line 526
    sget-object v1, Luqw;->f:Lucg;

    .line 527
    .line 528
    new-instance v3, Lugu;

    .line 529
    .line 530
    const/4 v4, 0x6

    .line 531
    invoke-direct {v3, v2, v0, v4}, Lugu;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 532
    .line 533
    .line 534
    invoke-virtual {v1, v3}, Lucg;->r(Luen;)V

    .line 535
    .line 536
    .line 537
    new-instance v1, Lyco;

    .line 538
    .line 539
    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 540
    .line 541
    .line 542
    :goto_b
    move-object v0, v1

    .line 543
    :goto_c
    return-object v0

    .line 544
    :cond_11
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 545
    .line 546
    const-string v1, "The pack manifest has no download URLs."

    .line 547
    .line 548
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 549
    .line 550
    .line 551
    throw v0
.end method

.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "ScheduledDownloadFetcher"

    .line 2
    .line 3
    return-object p0
.end method

.method public final e(Ljava/io/PrintWriter;Z)V
    .locals 6

    .line 1
    const-string v0, "## ScheduledDownloadFetcher status report"

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Ljava/io/PrintWriter;->println(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 7
    .line 8
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 9
    .line 10
    const/4 v2, 0x1

    .line 11
    new-array v3, v2, [Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v4, 0x0

    .line 14
    aput-object v1, v3, v4

    .line 15
    .line 16
    const-string v5, "- requires charging: %b\n"

    .line 17
    .line 18
    invoke-virtual {p1, v0, v5, v3}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 19
    .line 20
    .line 21
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 22
    .line 23
    iget-boolean v3, p0, Luqs;->e:Z

    .line 24
    .line 25
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    new-array v5, v2, [Ljava/lang/Object;

    .line 30
    .line 31
    aput-object v3, v5, v4

    .line 32
    .line 33
    const-string v3, "- requires unmetered: %b\n"

    .line 34
    .line 35
    invoke-virtual {p1, v0, v3, v5}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 36
    .line 37
    .line 38
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 39
    .line 40
    new-array v3, v2, [Ljava/lang/Object;

    .line 41
    .line 42
    aput-object v1, v3, v4

    .line 43
    .line 44
    const-string v5, "- requires idle: %b\n"

    .line 45
    .line 46
    invoke-virtual {p1, v0, v5, v3}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 47
    .line 48
    .line 49
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 50
    .line 51
    new-array v3, v2, [Ljava/lang/Object;

    .line 52
    .line 53
    aput-object v1, v3, v4

    .line 54
    .line 55
    const-string v1, "- requires battery-not-low: %b\n"

    .line 56
    .line 57
    invoke-virtual {p1, v0, v1, v3}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 58
    .line 59
    .line 60
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 61
    .line 62
    const/4 v1, 0x2

    .line 63
    invoke-static {v1}, Lulc;->j(I)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    new-array v2, v2, [Ljava/lang/Object;

    .line 68
    .line 69
    aput-object v1, v2, v4

    .line 70
    .line 71
    const-string v1, "- scheduling flags: %s\n"

    .line 72
    .line 73
    invoke-virtual {p1, v0, v1, v2}, Ljava/io/PrintWriter;->printf(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/io/PrintWriter;

    .line 74
    .line 75
    .line 76
    invoke-virtual {p1}, Ljava/io/PrintWriter;->println()V

    .line 77
    .line 78
    .line 79
    iget-object p0, p0, Luqs;->b:Lucj;

    .line 80
    .line 81
    iget-object p0, p0, Lucj;->b:Ljava/lang/Object;

    .line 82
    .line 83
    invoke-interface {p0, p1, p2}, Lukn;->e(Ljava/io/PrintWriter;Z)V

    .line 84
    .line 85
    .line 86
    return-void
.end method

.method public final declared-synchronized f()Lurb;
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Luqs;->d:Lurb;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 3
    .line 4
    monitor-exit p0

    .line 5
    return-object v0

    .line 6
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final declared-synchronized g(Lurb;)V
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Luqs;->d:Lurb;

    .line 3
    .line 4
    invoke-interface {v0}, Lurb;->b()V

    .line 5
    .line 6
    .line 7
    iput-object p1, p0, Luqs;->d:Lurb;

    .line 8
    .line 9
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 14
    .line 15
    .line 16
    move-result-wide v3

    .line 17
    const-string v5, "scheduler changed"

    .line 18
    .line 19
    iget-object v1, p0, Luqs;->b:Lucj;

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    move-object v0, p1

    .line 23
    invoke-static/range {v0 .. v5}, Luqw;->b(Lurb;Lucj;Luqy;JLjava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    monitor-exit p0

    .line 27
    return-void

    .line 28
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 29
    throw p1

    .line 30
    :catchall_0
    move-exception v0

    .line 31
    move-object p1, v0

    .line 32
    goto :goto_0
.end method
