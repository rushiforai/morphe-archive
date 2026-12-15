.class public final Lalu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lauw;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lalu;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lalu;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 8

    .line 1
    iget p1, p0, Lalu;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_b

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_a

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq p1, v1, :cond_c

    .line 10
    .line 11
    new-instance p1, Lawn;

    .line 12
    .line 13
    iget-object p0, p0, Lalu;->a:Ljava/lang/Object;

    .line 14
    .line 15
    const/16 v2, 0xa

    .line 16
    .line 17
    invoke-direct {p1, p0, v2}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    invoke-static {}, La;->ak()Z

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    if-eqz v2, :cond_0

    .line 25
    .line 26
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    new-instance v2, Ljava/util/concurrent/CountDownLatch;

    .line 31
    .line 32
    invoke-direct {v2, v0}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 33
    .line 34
    .line 35
    invoke-static {}, Laus;->g()Landroid/os/Handler;

    .line 36
    .line 37
    .line 38
    move-result-object v3

    .line 39
    new-instance v4, Laqg;

    .line 40
    .line 41
    const/4 v5, 0x6

    .line 42
    invoke-direct {v4, p1, v2, v5}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v3, v4}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z

    .line 46
    .line 47
    .line 48
    move-result p1

    .line 49
    const-string v3, "Unable to post to main thread"

    .line 50
    .line 51
    invoke-static {p1, v3}, Lbou;->i(ZLjava/lang/String;)V

    .line 52
    .line 53
    .line 54
    :try_start_0
    sget-object p1, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 55
    .line 56
    const-wide/16 v3, 0x7530

    .line 57
    .line 58
    invoke-virtual {v2, v3, v4, p1}, Ljava/util/concurrent/CountDownLatch;->await(JLjava/util/concurrent/TimeUnit;)Z

    .line 59
    .line 60
    .line 61
    move-result p1
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0

    .line 62
    if-eqz p1, :cond_9

    .line 63
    .line 64
    :goto_0
    move-object p1, p0

    .line 65
    check-cast p1, Layg;

    .line 66
    .line 67
    iget-object p1, p1, Layg;->a:Ljava/lang/Object;

    .line 68
    .line 69
    monitor-enter p1

    .line 70
    :try_start_1
    move-object v2, p0

    .line 71
    check-cast v2, Layg;

    .line 72
    .line 73
    const/4 v3, 0x0

    .line 74
    iput-object v3, v2, Layg;->b:Lycb;

    .line 75
    .line 76
    move-object v2, p0

    .line 77
    check-cast v2, Layg;

    .line 78
    .line 79
    iget-object v2, v2, Layg;->f:Ljava/util/Map;

    .line 80
    .line 81
    invoke-interface {v2}, Ljava/util/Map;->clear()V

    .line 82
    .line 83
    .line 84
    move-object v2, p0

    .line 85
    check-cast v2, Layg;

    .line 86
    .line 87
    iget-object v2, v2, Layg;->g:Ljava/util/HashSet;

    .line 88
    .line 89
    invoke-virtual {v2}, Ljava/util/HashSet;->clear()V

    .line 90
    .line 91
    .line 92
    move-object v2, p0

    .line 93
    check-cast v2, Layg;

    .line 94
    .line 95
    iget-object v2, v2, Layg;->d:Lala;

    .line 96
    .line 97
    if-eqz v2, :cond_8

    .line 98
    .line 99
    iget-object v4, v2, Lala;->m:Laqk;

    .line 100
    .line 101
    iget-object v4, v4, Laqk;->j:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 102
    .line 103
    new-instance v5, Ladp;

    .line 104
    .line 105
    const/4 v6, 0x5

    .line 106
    invoke-direct {v5, p0, v6}, Ladp;-><init>(Ljava/lang/Object;I)V

    .line 107
    .line 108
    .line 109
    invoke-static {v4, v5}, Lzws;->aF(Ljava/util/List;Lacxs;)V

    .line 110
    .line 111
    .line 112
    iget-object v4, v2, Lala;->d:Ljava/lang/Object;

    .line 113
    .line 114
    monitor-enter v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 115
    :try_start_2
    iget-object v5, v2, Lala;->g:Landroid/os/Handler;

    .line 116
    .line 117
    const-string v7, "retry_token"

    .line 118
    .line 119
    invoke-virtual {v5, v7}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    iget v5, v2, Lala;->q:I

    .line 123
    .line 124
    add-int/lit8 v7, v5, -0x1

    .line 125
    .line 126
    if-eqz v5, :cond_7

    .line 127
    .line 128
    if-eqz v7, :cond_6

    .line 129
    .line 130
    if-eq v7, v0, :cond_5

    .line 131
    .line 132
    if-eq v7, v1, :cond_1

    .line 133
    .line 134
    const/4 v0, 0x3

    .line 135
    if-ne v7, v0, :cond_4

    .line 136
    .line 137
    :cond_1
    iput v6, v2, Lala;->q:I

    .line 138
    .line 139
    iget-object v0, v2, Lala;->p:Ljava/lang/Integer;

    .line 140
    .line 141
    sget-object v1, Lala;->a:Ljava/lang/Object;

    .line 142
    .line 143
    monitor-enter v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 144
    if-nez v0, :cond_2

    .line 145
    .line 146
    :try_start_3
    monitor-exit v1

    .line 147
    goto :goto_2

    .line 148
    :cond_2
    sget-object v5, Lala;->b:Landroid/util/SparseArray;

    .line 149
    .line 150
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 151
    .line 152
    .line 153
    move-result v6

    .line 154
    invoke-virtual {v5, v6}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v6

    .line 158
    check-cast v6, Ljava/lang/Integer;

    .line 159
    .line 160
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    add-int/lit8 v6, v6, -0x1

    .line 165
    .line 166
    if-nez v6, :cond_3

    .line 167
    .line 168
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    invoke-virtual {v5, v0}, Landroid/util/SparseArray;->remove(I)V

    .line 173
    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_3
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 177
    .line 178
    .line 179
    move-result v0

    .line 180
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 181
    .line 182
    .line 183
    move-result-object v6

    .line 184
    invoke-virtual {v5, v0, v6}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    :goto_1
    invoke-static {}, Lala;->c()V

    .line 188
    .line 189
    .line 190
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 191
    :goto_2
    :try_start_4
    new-instance v0, Lakz;

    .line 192
    .line 193
    const/4 v1, 0x0

    .line 194
    invoke-direct {v0, v2, v1}, Lakz;-><init>(Ljava/lang/Object;I)V

    .line 195
    .line 196
    .line 197
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    iput-object v0, v2, Lala;->o:Lycb;

    .line 202
    .line 203
    :cond_4
    iget-object v0, v2, Lala;->o:Lycb;

    .line 204
    .line 205
    monitor-exit v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 206
    goto :goto_4

    .line 207
    :goto_3
    :try_start_5
    monitor-exit v1
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 208
    :try_start_6
    throw p0

    .line 209
    :catchall_0
    move-exception p0

    .line 210
    goto :goto_3

    .line 211
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 212
    .line 213
    const-string v0, "CameraX could not be shutdown when it is initializing."

    .line 214
    .line 215
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    throw p0

    .line 219
    :cond_6
    iput v6, v2, Lala;->q:I

    .line 220
    .line 221
    invoke-static {v3}, Laus;->o(Ljava/lang/Object;)Lycb;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    monitor-exit v4
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 226
    :goto_4
    :try_start_7
    const-string v1, "shutdown(...)"

    .line 227
    .line 228
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 229
    .line 230
    .line 231
    move-object v1, p0

    .line 232
    check-cast v1, Layg;

    .line 233
    .line 234
    iput-object v0, v1, Layg;->c:Lycb;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 235
    .line 236
    goto :goto_6

    .line 237
    :cond_7
    :try_start_8
    throw v3

    .line 238
    :goto_5
    monitor-exit v4
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 239
    :try_start_9
    throw p0

    .line 240
    :catchall_1
    move-exception p0

    .line 241
    goto :goto_5

    .line 242
    :cond_8
    :goto_6
    check-cast p0, Layg;

    .line 243
    .line 244
    invoke-virtual {p0, v3, v3}, Layg;->d(Lala;Landroid/content/Context;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 245
    .line 246
    .line 247
    monitor-exit p1

    .line 248
    goto :goto_7

    .line 249
    :catchall_2
    move-exception p0

    .line 250
    monitor-exit p1

    .line 251
    throw p0

    .line 252
    :cond_9
    :try_start_a
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 253
    .line 254
    const-string p1, "Timeout to wait main thread execution"

    .line 255
    .line 256
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 257
    .line 258
    .line 259
    throw p0
    :try_end_a
    .catch Ljava/lang/InterruptedException; {:try_start_a .. :try_end_a} :catch_0

    .line 260
    :catch_0
    move-exception p0

    .line 261
    new-instance p1, Lauf;

    .line 262
    .line 263
    invoke-direct {p1, p0}, Lauf;-><init>(Ljava/lang/Throwable;)V

    .line 264
    .line 265
    .line 266
    throw p1

    .line 267
    :cond_a
    iget-object p0, p0, Lalu;->a:Ljava/lang/Object;

    .line 268
    .line 269
    invoke-interface {p0}, Lamm;->close()V

    .line 270
    .line 271
    .line 272
    goto :goto_7

    .line 273
    :cond_b
    iget-object p0, p0, Lalu;->a:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast p0, Lali;

    .line 276
    .line 277
    invoke-virtual {p0}, Lali;->close()V

    .line 278
    .line 279
    .line 280
    :cond_c
    :goto_7
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 2

    .line 1
    iget v0, p0, Lalu;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    check-cast p1, Ljava/lang/Void;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    check-cast p1, Ljava/lang/Void;

    .line 15
    .line 16
    iget-object p0, p0, Lalu;->a:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    check-cast p1, Ljava/lang/Void;

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_2
    check-cast p1, Ljava/lang/Void;

    .line 26
    .line 27
    :goto_0
    return-void
.end method
