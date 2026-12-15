.class public final Layg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public b:Lycb;

.field public c:Lycb;

.field public volatile d:Lala;

.field public e:Layj;

.field public final f:Ljava/util/Map;

.field public final g:Ljava/util/HashSet;

.field private volatile h:Landroid/content/Context;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Layg;->a:Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-static {v0}, Laus;->o(Ljava/lang/Object;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    iput-object v0, p0, Layg;->c:Lycb;

    .line 17
    .line 18
    new-instance v0, Ljava/util/HashMap;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Layg;->f:Ljava/util/Map;

    .line 24
    .line 25
    new-instance v0, Ljava/util/HashSet;

    .line 26
    .line 27
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Layg;->g:Ljava/util/HashSet;

    .line 31
    .line 32
    return-void
.end method


# virtual methods
.method public final a(Laku;)Laks;
    .locals 5

    .line 1
    const-string v0, "cameraSelector"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "CX:getCameraInfo"

    .line 7
    .line 8
    invoke-static {v0}, Lcii;->v(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    :try_start_0
    invoke-virtual {p0}, Layg;->c()Lala;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {p0, p1}, Layg;->b(Laku;)Laku;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    iget-object v0, v0, Lala;->c:Laqo;

    .line 20
    .line 21
    invoke-virtual {v0}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    invoke-virtual {p1, v0}, Laku;->a(Ljava/util/LinkedHashSet;)Laqf;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-interface {v0}, Laqf;->d()Laqd;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    const-string v1, "getCameraInfoInternal(...)"

    .line 34
    .line 35
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object v1, p1, Laku;->c:Ljava/util/LinkedHashSet;

    .line 39
    .line 40
    invoke-virtual {v1}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    const-string v2, "iterator(...)"

    .line 45
    .line 46
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-eqz v2, :cond_1

    .line 54
    .line 55
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    const-string v3, "next(...)"

    .line 60
    .line 61
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    check-cast v2, Lakp;

    .line 65
    .line 66
    invoke-interface {v2}, Lakp;->a()Larl;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    sget-object v4, Lakp;->a:Larl;

    .line 71
    .line 72
    invoke-static {v3, v4}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    if-nez v3, :cond_0

    .line 77
    .line 78
    invoke-interface {v2}, Lakp;->a()Larl;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    sget-object v3, Lari;->a:Ljava/lang/Object;

    .line 83
    .line 84
    monitor-enter v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 85
    :try_start_1
    sget-object v4, Lari;->b:Ljava/util/Map;

    .line 86
    .line 87
    invoke-interface {v4, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    check-cast v2, Lapu;

    .line 92
    .line 93
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 94
    :try_start_2
    iget-object v2, p0, Layg;->h:Landroid/content/Context;

    .line 95
    .line 96
    if-nez v2, :cond_0

    .line 97
    .line 98
    const-string p0, "CameraX is not initialized."

    .line 99
    .line 100
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 101
    .line 102
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    throw p1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 106
    :goto_1
    :try_start_3
    monitor-exit v3
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 107
    :try_start_4
    throw p0

    .line 108
    :catchall_0
    move-exception p0

    .line 109
    goto :goto_1

    .line 110
    :cond_0
    goto :goto_0

    .line 111
    :cond_1
    sget-object v1, Lapw;->a:Lapt;

    .line 112
    .line 113
    iget-object p1, p1, Laku;->d:Ljava/lang/String;

    .line 114
    .line 115
    new-instance v2, Lakq;

    .line 116
    .line 117
    invoke-interface {v0}, Laqd;->l()Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v3

    .line 121
    const-string v4, "getCameraId(...)"

    .line 122
    .line 123
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    invoke-direct {v2, v3, p1}, Lakq;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-static {v2}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 130
    .line 131
    .line 132
    move-result-object v2

    .line 133
    move-object v3, v1

    .line 134
    check-cast v3, Lapv;

    .line 135
    .line 136
    iget-object v3, v3, Lapv;->h:Larl;

    .line 137
    .line 138
    invoke-static {v2, v3}, Laki;->e(Ljava/util/List;Larl;)Lakr;

    .line 139
    .line 140
    .line 141
    move-result-object v2

    .line 142
    iget-object v3, p0, Layg;->a:Ljava/lang/Object;

    .line 143
    .line 144
    monitor-enter v3
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 145
    :try_start_5
    iget-object p0, p0, Layg;->f:Ljava/util/Map;

    .line 146
    .line 147
    invoke-interface {p0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    move-result-object v4

    .line 151
    if-nez v4, :cond_2

    .line 152
    .line 153
    new-instance v4, Lapg;

    .line 154
    .line 155
    invoke-direct {v4, v0, p1, v1}, Lapg;-><init>(Laqd;Ljava/lang/String;Lapt;)V

    .line 156
    .line 157
    .line 158
    invoke-interface {p0, v2, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 159
    .line 160
    .line 161
    :cond_2
    :try_start_6
    monitor-exit v3

    .line 162
    check-cast v4, Lapg;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 163
    .line 164
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 165
    .line 166
    .line 167
    return-object v4

    .line 168
    :catchall_1
    move-exception p0

    .line 169
    :try_start_7
    monitor-exit v3

    .line 170
    throw p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 171
    :catchall_2
    move-exception p0

    .line 172
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 173
    .line 174
    .line 175
    throw p0
.end method

.method public final b(Laku;)Laku;
    .locals 9

    .line 1
    iget-object v0, p1, Laku;->e:Ljava/lang/Integer;

    .line 2
    .line 3
    if-eqz v0, :cond_1c

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const-string v1, "CX:getAvailableCameraInfos"

    .line 10
    .line 11
    invoke-static {v1}, Lcii;->v(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :try_start_0
    iget-object p0, p0, Layg;->d:Lala;

    .line 15
    .line 16
    if-eqz p0, :cond_0

    .line 17
    .line 18
    iget-object p0, p0, Lala;->c:Laqo;

    .line 19
    .line 20
    invoke-virtual {p0}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    new-instance v1, Ljava/util/ArrayList;

    .line 25
    .line 26
    const/16 v2, 0xa

    .line 27
    .line 28
    invoke-static {p0, v2}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 33
    .line 34
    .line 35
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-eqz v2, :cond_1

    .line 44
    .line 45
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    check-cast v2, Laqf;

    .line 50
    .line 51
    invoke-interface {v2}, Laqf;->a()Laks;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-interface {v1, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    sget-object v1, Lacuo;->a:Lacuo;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 60
    .line 61
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p1, v1}, Laku;->c(Ljava/util/List;)Ljava/util/List;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    const-string v1, "filter(...)"

    .line 69
    .line 70
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    new-instance v1, Ljava/util/ArrayList;

    .line 74
    .line 75
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 76
    .line 77
    .line 78
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    const/4 v4, 0x0

    .line 87
    if-eqz v3, :cond_2

    .line 88
    .line 89
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    check-cast v3, Laks;

    .line 94
    .line 95
    new-instance v5, Layf;

    .line 96
    .line 97
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    const/4 v6, 0x0

    .line 101
    invoke-direct {v5, v3, v6, v4, v4}, Layf;-><init>(Laks;ZLaks;Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    invoke-interface {v1, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_2
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 113
    .line 114
    .line 115
    move-result v2

    .line 116
    const/4 v3, 0x1

    .line 117
    if-eqz v2, :cond_7

    .line 118
    .line 119
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    check-cast v2, Laks;

    .line 124
    .line 125
    invoke-interface {v2}, Laks;->p()Ljava/util/Set;

    .line 126
    .line 127
    .line 128
    move-result-object v5

    .line 129
    invoke-interface {v5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    :goto_3
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 134
    .line 135
    .line 136
    move-result v6

    .line 137
    if-eqz v6, :cond_6

    .line 138
    .line 139
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v6

    .line 143
    check-cast v6, Laks;

    .line 144
    .line 145
    invoke-interface {v6}, Laks;->f()Laku;

    .line 146
    .line 147
    .line 148
    move-result-object v7

    .line 149
    iget-object v7, v7, Laku;->d:Ljava/lang/String;

    .line 150
    .line 151
    if-nez v7, :cond_5

    .line 152
    .line 153
    instance-of v7, v6, Laqd;

    .line 154
    .line 155
    if-eqz v7, :cond_3

    .line 156
    .line 157
    move-object v7, v6

    .line 158
    check-cast v7, Laqd;

    .line 159
    .line 160
    goto :goto_4

    .line 161
    :cond_3
    move-object v7, v4

    .line 162
    :goto_4
    if-eqz v7, :cond_4

    .line 163
    .line 164
    invoke-interface {v7}, Laqd;->l()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    goto :goto_5

    .line 169
    :cond_4
    move-object v7, v4

    .line 170
    :cond_5
    :goto_5
    new-instance v8, Layf;

    .line 171
    .line 172
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    invoke-direct {v8, v6, v3, v2, v7}, Layf;-><init>(Laks;ZLaks;Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    invoke-interface {v1, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 179
    .line 180
    .line 181
    goto :goto_3

    .line 182
    :cond_6
    goto :goto_2

    .line 183
    :cond_7
    new-instance p0, Lagm;

    .line 184
    .line 185
    const/4 v2, 0x6

    .line 186
    invoke-direct {p0, v2}, Lagm;-><init>(I)V

    .line 187
    .line 188
    .line 189
    invoke-static {v1, p0}, Lzws;->ba(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    const/high16 v1, 0x3f800000    # 1.0f

    .line 194
    .line 195
    if-eqz v0, :cond_13

    .line 196
    .line 197
    if-eq v0, v3, :cond_10

    .line 198
    .line 199
    const/4 v2, 0x2

    .line 200
    if-eq v0, v2, :cond_d

    .line 201
    .line 202
    const/4 v1, 0x3

    .line 203
    if-eq v0, v1, :cond_c

    .line 204
    .line 205
    const/4 v1, 0x4

    .line 206
    if-eq v0, v1, :cond_8

    .line 207
    .line 208
    move-object v1, v4

    .line 209
    goto/16 :goto_b

    .line 210
    .line 211
    :cond_8
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 212
    .line 213
    .line 214
    move-result-object p0

    .line 215
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 216
    .line 217
    .line 218
    move-result v1

    .line 219
    if-nez v1, :cond_9

    .line 220
    .line 221
    move-object v1, v4

    .line 222
    goto :goto_7

    .line 223
    :cond_9
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object v1

    .line 227
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 228
    .line 229
    .line 230
    move-result v2

    .line 231
    if-eqz v2, :cond_b

    .line 232
    .line 233
    move-object v2, v1

    .line 234
    check-cast v2, Layf;

    .line 235
    .line 236
    iget-object v2, v2, Layf;->a:Laks;

    .line 237
    .line 238
    invoke-interface {v2}, Laks;->a()F

    .line 239
    .line 240
    .line 241
    move-result v2

    .line 242
    :goto_6
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v3

    .line 246
    move-object v5, v3

    .line 247
    check-cast v5, Layf;

    .line 248
    .line 249
    iget-object v5, v5, Layf;->a:Laks;

    .line 250
    .line 251
    invoke-interface {v5}, Laks;->a()F

    .line 252
    .line 253
    .line 254
    move-result v5

    .line 255
    invoke-static {v2, v5}, Ljava/lang/Float;->compare(FF)I

    .line 256
    .line 257
    .line 258
    move-result v6

    .line 259
    if-gez v6, :cond_a

    .line 260
    .line 261
    move-object v1, v3

    .line 262
    move v2, v5

    .line 263
    :cond_a
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 264
    .line 265
    .line 266
    move-result v3

    .line 267
    if-eqz v3, :cond_b

    .line 268
    .line 269
    goto :goto_6

    .line 270
    :cond_b
    :goto_7
    check-cast v1, Layf;

    .line 271
    .line 272
    goto/16 :goto_b

    .line 273
    .line 274
    :cond_c
    invoke-static {p0}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object p0

    .line 278
    move-object v1, p0

    .line 279
    check-cast v1, Layf;

    .line 280
    .line 281
    goto :goto_b

    .line 282
    :cond_d
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    :goto_8
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 287
    .line 288
    .line 289
    move-result v2

    .line 290
    if-eqz v2, :cond_e

    .line 291
    .line 292
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 293
    .line 294
    .line 295
    move-result-object v2

    .line 296
    move-object v3, v2

    .line 297
    check-cast v3, Layf;

    .line 298
    .line 299
    iget-object v3, v3, Layf;->a:Laks;

    .line 300
    .line 301
    invoke-interface {v3}, Laks;->a()F

    .line 302
    .line 303
    .line 304
    move-result v3

    .line 305
    cmpl-float v3, v3, v1

    .line 306
    .line 307
    if-gtz v3, :cond_f

    .line 308
    .line 309
    goto :goto_8

    .line 310
    :cond_e
    move-object v2, v4

    .line 311
    :cond_f
    move-object v1, v2

    .line 312
    check-cast v1, Layf;

    .line 313
    .line 314
    goto :goto_b

    .line 315
    :cond_10
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 316
    .line 317
    .line 318
    move-result-object p0

    .line 319
    :goto_9
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 320
    .line 321
    .line 322
    move-result v2

    .line 323
    if-eqz v2, :cond_11

    .line 324
    .line 325
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    move-object v3, v2

    .line 330
    check-cast v3, Layf;

    .line 331
    .line 332
    iget-object v3, v3, Layf;->a:Laks;

    .line 333
    .line 334
    invoke-interface {v3}, Laks;->a()F

    .line 335
    .line 336
    .line 337
    move-result v3

    .line 338
    cmpg-float v3, v3, v1

    .line 339
    .line 340
    if-eqz v3, :cond_12

    .line 341
    .line 342
    goto :goto_9

    .line 343
    :cond_11
    move-object v2, v4

    .line 344
    :cond_12
    move-object v1, v2

    .line 345
    check-cast v1, Layf;

    .line 346
    .line 347
    goto :goto_b

    .line 348
    :cond_13
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 349
    .line 350
    .line 351
    move-result-object p0

    .line 352
    :goto_a
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 353
    .line 354
    .line 355
    move-result v2

    .line 356
    if-eqz v2, :cond_14

    .line 357
    .line 358
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v2

    .line 362
    move-object v3, v2

    .line 363
    check-cast v3, Layf;

    .line 364
    .line 365
    iget-object v3, v3, Layf;->a:Laks;

    .line 366
    .line 367
    invoke-interface {v3}, Laks;->a()F

    .line 368
    .line 369
    .line 370
    move-result v3

    .line 371
    cmpg-float v3, v3, v1

    .line 372
    .line 373
    if-ltz v3, :cond_15

    .line 374
    .line 375
    goto :goto_a

    .line 376
    :cond_14
    move-object v2, v4

    .line 377
    :cond_15
    move-object v1, v2

    .line 378
    check-cast v1, Layf;

    .line 379
    .line 380
    :goto_b
    if-eqz v1, :cond_1b

    .line 381
    .line 382
    iget-object p0, v1, Layf;->c:Laks;

    .line 383
    .line 384
    if-nez p0, :cond_16

    .line 385
    .line 386
    iget-object p0, v1, Layf;->a:Laks;

    .line 387
    .line 388
    :cond_16
    invoke-interface {p0}, Laks;->f()Laku;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 393
    .line 394
    invoke-direct {v0}, Ljava/util/LinkedHashSet;-><init>()V

    .line 395
    .line 396
    .line 397
    iget-object p1, p1, Laku;->c:Ljava/util/LinkedHashSet;

    .line 398
    .line 399
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 400
    .line 401
    .line 402
    move-result-object p1

    .line 403
    :goto_c
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 404
    .line 405
    .line 406
    move-result v2

    .line 407
    if-eqz v2, :cond_17

    .line 408
    .line 409
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 410
    .line 411
    .line 412
    move-result-object v2

    .line 413
    check-cast v2, Lakp;

    .line 414
    .line 415
    invoke-virtual {v0, v2}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 416
    .line 417
    .line 418
    goto :goto_c

    .line 419
    :cond_17
    iget-object p0, p0, Laku;->c:Ljava/util/LinkedHashSet;

    .line 420
    .line 421
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 422
    .line 423
    .line 424
    move-result-object p0

    .line 425
    :goto_d
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 426
    .line 427
    .line 428
    move-result p1

    .line 429
    if-eqz p1, :cond_18

    .line 430
    .line 431
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 432
    .line 433
    .line 434
    move-result-object p1

    .line 435
    check-cast p1, Lakp;

    .line 436
    .line 437
    invoke-virtual {v0, p1}, Ljava/util/LinkedHashSet;->add(Ljava/lang/Object;)Z

    .line 438
    .line 439
    .line 440
    goto :goto_d

    .line 441
    :cond_18
    iget-boolean p0, v1, Layf;->b:Z

    .line 442
    .line 443
    if-eqz p0, :cond_19

    .line 444
    .line 445
    iget-object p0, v1, Layf;->d:Ljava/lang/String;

    .line 446
    .line 447
    if-nez p0, :cond_1a

    .line 448
    .line 449
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 450
    .line 451
    const-string p1, "Physical camera ID cannot be determined"

    .line 452
    .line 453
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 454
    .line 455
    .line 456
    throw p0

    .line 457
    :cond_19
    move-object p0, v4

    .line 458
    :cond_1a
    invoke-static {v0, p0, v4}, Laki;->c(Ljava/util/LinkedHashSet;Ljava/lang/String;Ljava/lang/Integer;)Laku;

    .line 459
    .line 460
    .line 461
    move-result-object p1

    .line 462
    goto :goto_e

    .line 463
    :cond_1b
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 464
    .line 465
    new-instance v1, Ljava/lang/StringBuilder;

    .line 466
    .line 467
    const-string v2, "No available camera found for requested LensCategory "

    .line 468
    .line 469
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 473
    .line 474
    .line 475
    const-string v0, " with selector "

    .line 476
    .line 477
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 478
    .line 479
    .line 480
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 481
    .line 482
    .line 483
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 484
    .line 485
    .line 486
    move-result-object p1

    .line 487
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 488
    .line 489
    .line 490
    throw p0

    .line 491
    :catchall_0
    move-exception p0

    .line 492
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 493
    .line 494
    .line 495
    throw p0

    .line 496
    :cond_1c
    :goto_e
    return-object p1
.end method

.method public final c()Lala;
    .locals 1

    .line 1
    iget-object p0, p0, Layg;->d:Lala;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    return-object p0

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    const-string v0, "CameraX is not initialized."

    .line 9
    .line 10
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final d(Lala;Landroid/content/Context;)V
    .locals 2

    .line 1
    iget-object v0, p0, Layg;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Layg;->d:Lala;

    .line 5
    .line 6
    iput-object p2, p0, Layg;->h:Landroid/content/Context;

    .line 7
    .line 8
    iget-object p1, p0, Layg;->d:Lala;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    iget-object p1, p1, Lala;->m:Laqk;

    .line 13
    .line 14
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    const-string v1, "mainThreadExecutor(...)"

    .line 19
    .line 20
    invoke-static {p2, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    const-string v1, "executor"

    .line 24
    .line 25
    invoke-static {p2, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    new-instance v1, Laqi;

    .line 29
    .line 30
    invoke-direct {v1, p0, p2}, Laqi;-><init>(Layg;Ljava/util/concurrent/Executor;)V

    .line 31
    .line 32
    .line 33
    iget-object p0, p1, Laqk;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 34
    .line 35
    invoke-virtual {p0, v1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    new-instance p0, Laos;

    .line 39
    .line 40
    const/4 v1, 0x7

    .line 41
    invoke-direct {p0, p1, v1}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    invoke-interface {p2, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    :cond_0
    monitor-exit v0

    .line 48
    return-void

    .line 49
    :catchall_0
    move-exception p0

    .line 50
    monitor-exit v0

    .line 51
    throw p0
.end method

.method public final e(I)V
    .locals 3

    .line 1
    iget-object p0, p0, Layg;->d:Lala;

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    invoke-virtual {p0}, Lala;->d()Lpe;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget-object p0, p0, Lpe;->f:Lpd;

    .line 10
    .line 11
    iget-object v0, p0, Lpd;->a:Ljava/lang/Object;

    .line 12
    .line 13
    monitor-enter v0

    .line 14
    :try_start_0
    iget-object p0, p0, Lpd;->b:Laqo;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    if-eqz p0, :cond_2

    .line 18
    .line 19
    invoke-virtual {p0}, Laqo;->c()Ljava/util/LinkedHashSet;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-virtual {p0}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const-string v0, "iterator(...)"

    .line 28
    .line 29
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_2

    .line 37
    .line 38
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Laqf;

    .line 43
    .line 44
    instance-of v1, v0, Lpj;

    .line 45
    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    check-cast v0, Lpj;

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_0
    const/4 v0, 0x0

    .line 52
    :goto_1
    if-eqz v0, :cond_1

    .line 53
    .line 54
    const/4 v1, 0x1

    .line 55
    if-ne p1, v1, :cond_1

    .line 56
    .line 57
    iget-object v0, v0, Lpj;->a:Lxl;

    .line 58
    .line 59
    iget-object v2, v0, Lxl;->d:Ljava/lang/Object;

    .line 60
    .line 61
    monitor-enter v2

    .line 62
    :try_start_1
    iput-boolean v1, v0, Lxl;->i:Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 63
    .line 64
    monitor-exit v2

    .line 65
    goto :goto_2

    .line 66
    :catchall_0
    move-exception p0

    .line 67
    monitor-exit v2

    .line 68
    throw p0

    .line 69
    :cond_1
    :goto_2
    goto :goto_0

    .line 70
    :catchall_1
    move-exception p0

    .line 71
    monitor-exit v0

    .line 72
    throw p0

    .line 73
    :cond_2
    return-void
.end method

.method public final f()V
    .locals 4

    .line 1
    const-string v0, "CX:unbindAll"

    .line 2
    .line 3
    invoke-static {v0}, Lcii;->v(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-static {}, Laus;->h()V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p0, v0}, Layg;->e(I)V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Layg;->e:Layj;

    .line 14
    .line 15
    if-eqz v0, :cond_2

    .line 16
    .line 17
    iget-object p0, p0, Layg;->g:Ljava/util/HashSet;

    .line 18
    .line 19
    iget-object v1, v0, Layj;->a:Ljava/lang/Object;

    .line 20
    .line 21
    monitor-enter v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 22
    :try_start_1
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_1

    .line 31
    .line 32
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Layi;

    .line 37
    .line 38
    iget-object v3, v0, Layj;->b:Ljava/util/Map;

    .line 39
    .line 40
    invoke-interface {v3, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    check-cast v2, Landroidx/camera/lifecycle/LifecycleCamera;

    .line 45
    .line 46
    if-eqz v2, :cond_0

    .line 47
    .line 48
    invoke-virtual {v2}, Landroidx/camera/lifecycle/LifecycleCamera;->e()V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v2}, Landroidx/camera/lifecycle/LifecycleCamera;->b()Lcdh;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-virtual {v0, v2}, Layj;->c(Lcdh;)V

    .line 56
    .line 57
    .line 58
    :cond_0
    goto :goto_0

    .line 59
    :cond_1
    monitor-exit v1

    .line 60
    goto :goto_2

    .line 61
    :goto_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 62
    :try_start_2
    throw p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    goto :goto_1

    .line 65
    :cond_2
    :goto_2
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 66
    .line 67
    .line 68
    return-void

    .line 69
    :catchall_1
    move-exception p0

    .line 70
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 71
    .line 72
    .line 73
    throw p0
.end method
