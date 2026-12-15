.class public final synthetic Lfkm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lfkq;

.field public final synthetic b:Ljava/io/InputStream;

.field public final synthetic c:Lsnd;

.field public final synthetic d:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final synthetic e:Ljava/io/ByteArrayOutputStream;

.field public final synthetic f:Ljava/util/concurrent/atomic/AtomicReference;

.field public final synthetic g:Ljava/lang/Runnable;

.field public final synthetic h:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final synthetic i:Lycb;

.field public final synthetic j:Lj$/time/Duration;

.field public final synthetic k:Lfkn;


# direct methods
.method public synthetic constructor <init>(Lfkq;Ljava/io/InputStream;Lsnd;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/io/ByteArrayOutputStream;Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Runnable;Ljava/util/concurrent/atomic/AtomicBoolean;Lycb;Lj$/time/Duration;Lfkn;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfkm;->a:Lfkq;

    .line 5
    .line 6
    iput-object p2, p0, Lfkm;->b:Ljava/io/InputStream;

    .line 7
    .line 8
    iput-object p3, p0, Lfkm;->c:Lsnd;

    .line 9
    .line 10
    iput-object p4, p0, Lfkm;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 11
    .line 12
    iput-object p5, p0, Lfkm;->e:Ljava/io/ByteArrayOutputStream;

    .line 13
    .line 14
    iput-object p6, p0, Lfkm;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 15
    .line 16
    iput-object p7, p0, Lfkm;->g:Ljava/lang/Runnable;

    .line 17
    .line 18
    iput-object p8, p0, Lfkm;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 19
    .line 20
    iput-object p9, p0, Lfkm;->i:Lycb;

    .line 21
    .line 22
    iput-object p10, p0, Lfkm;->j:Lj$/time/Duration;

    .line 23
    .line 24
    iput-object p11, p0, Lfkm;->k:Lfkn;

    .line 25
    .line 26
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lfkm;->a:Lfkq;

    .line 4
    .line 5
    iget-object v2, v0, Lfkm;->b:Ljava/io/InputStream;

    .line 6
    .line 7
    iget-object v3, v0, Lfkm;->c:Lsnd;

    .line 8
    .line 9
    iget-object v4, v0, Lfkm;->e:Ljava/io/ByteArrayOutputStream;

    .line 10
    .line 11
    iget-object v5, v0, Lfkm;->d:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 12
    .line 13
    iget-object v6, v0, Lfkm;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 14
    .line 15
    iget-object v7, v0, Lfkm;->g:Ljava/lang/Runnable;

    .line 16
    .line 17
    iget-object v8, v0, Lfkm;->h:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 18
    .line 19
    iget-object v9, v0, Lfkm;->i:Lycb;

    .line 20
    .line 21
    iget-object v10, v0, Lfkm;->j:Lj$/time/Duration;

    .line 22
    .line 23
    iget-object v11, v0, Lfkm;->k:Lfkn;

    .line 24
    .line 25
    const/16 v0, 0x400

    .line 26
    .line 27
    new-array v0, v0, [B

    .line 28
    .line 29
    const-string v12, "JetsonLiteStreamingAsrAdapter.java"

    .line 30
    .line 31
    :goto_0
    :try_start_0
    invoke-virtual {v2, v0}, Ljava/io/InputStream;->read([B)I

    .line 32
    .line 33
    .line 34
    move-result v13

    .line 35
    const/4 v14, -0x1

    .line 36
    if-eq v13, v14, :cond_5

    .line 37
    .line 38
    invoke-virtual {v3, v0, v13}, Lsnd;->a([BI)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 42
    .line 43
    .line 44
    move-result v14

    .line 45
    const/4 v15, 0x0

    .line 46
    if-eqz v14, :cond_1

    .line 47
    .line 48
    monitor-enter v4
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 49
    :try_start_1
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 50
    .line 51
    .line 52
    move-result v14

    .line 53
    if-eqz v14, :cond_0

    .line 54
    .line 55
    invoke-virtual {v4, v0, v15, v13}, Ljava/io/ByteArrayOutputStream;->write([BII)V

    .line 56
    .line 57
    .line 58
    :cond_0
    monitor-exit v4

    .line 59
    goto :goto_2

    .line 60
    :goto_1
    monitor-exit v4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 61
    :try_start_2
    throw v0

    .line 62
    :catchall_0
    move-exception v0

    .line 63
    goto :goto_1

    .line 64
    :cond_1
    :goto_2
    invoke-virtual {v6}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v14

    .line 68
    check-cast v14, Ljava/io/OutputStream;
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 69
    .line 70
    if-eqz v14, :cond_2

    .line 71
    .line 72
    :try_start_3
    invoke-virtual {v14, v0, v15, v13}, Ljava/io/OutputStream;->write([BII)V
    :try_end_3
    .catch Ljava/io/IOException; {:try_start_3 .. :try_end_3} :catch_0
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 73
    .line 74
    .line 75
    goto :goto_3

    .line 76
    :catch_0
    :try_start_4
    invoke-static {v6, v14}, La;->y(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    :cond_2
    :goto_3
    iget-object v14, v1, Lfkq;->g:Ltli;

    .line 80
    .line 81
    if-eqz v14, :cond_3

    .line 82
    .line 83
    invoke-virtual {v14, v0, v13}, Ltli;->g([BI)V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 84
    .line 85
    .line 86
    :cond_3
    goto :goto_0

    .line 87
    :catch_1
    move-exception v0

    .line 88
    :try_start_5
    invoke-virtual {v0}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v2
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 92
    if-eqz v2, :cond_4

    .line 93
    .line 94
    :try_start_6
    invoke-virtual {v0}, Ljava/io/IOException;->getMessage()Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    const-string v3, "Pipe broken"

    .line 99
    .line 100
    invoke-virtual {v2, v3}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 101
    .line 102
    .line 103
    move-result v2

    .line 104
    if-eqz v2, :cond_4

    .line 105
    .line 106
    sget-object v0, Lfkq;->a:Lxhg;

    .line 107
    .line 108
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    check-cast v0, Lxhd;

    .line 113
    .line 114
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 115
    .line 116
    const-string v3, "startListening"

    .line 117
    .line 118
    const/16 v4, 0x1de

    .line 119
    .line 120
    invoke-interface {v0, v2, v3, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    check-cast v0, Lxhd;

    .line 125
    .line 126
    const-string v2, "[Lite] Background stream stopped due to broken pipe (intentional cancellation)."

    .line 127
    .line 128
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 129
    .line 130
    .line 131
    goto :goto_4

    .line 132
    :catchall_1
    move-exception v0

    .line 133
    move-object v4, v0

    .line 134
    move-object v3, v12

    .line 135
    const/4 v2, 0x6

    .line 136
    goto :goto_6

    .line 137
    :cond_4
    :try_start_7
    sget-object v2, Lfkq;->a:Lxhg;

    .line 138
    .line 139
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 140
    .line 141
    .line 142
    move-result-object v2

    .line 143
    check-cast v2, Lxhd;

    .line 144
    .line 145
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    check-cast v0, Lxhd;

    .line 150
    .line 151
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 152
    .line 153
    const-string v3, "startListening"

    .line 154
    .line 155
    const/16 v4, 0x1e2

    .line 156
    .line 157
    invoke-interface {v0, v2, v3, v4, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    check-cast v0, Lxhd;

    .line 162
    .line 163
    const-string v2, "Fault reading backgrounds streams bounds!"

    .line 164
    .line 165
    invoke-interface {v0, v2}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 166
    .line 167
    .line 168
    :cond_5
    :goto_4
    invoke-interface {v7}, Ljava/lang/Runnable;->run()V

    .line 169
    .line 170
    .line 171
    const/4 v2, 0x1

    .line 172
    :try_start_8
    invoke-virtual {v8, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 173
    .line 174
    .line 175
    const/4 v2, 0x0

    .line 176
    invoke-virtual {v6, v2}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    check-cast v0, Ljava/io/OutputStream;

    .line 181
    .line 182
    if-eqz v0, :cond_6

    .line 183
    .line 184
    invoke-virtual {v0}, Ljava/io/OutputStream;->close()V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_2

    .line 185
    .line 186
    .line 187
    :cond_6
    const/4 v2, 0x6

    .line 188
    goto :goto_5

    .line 189
    :catch_2
    move-exception v0

    .line 190
    move-object/from16 v18, v0

    .line 191
    .line 192
    sget-object v0, Lfkq;->a:Lxhg;

    .line 193
    .line 194
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    const-string v13, "Failed to close final output stream"

    .line 199
    .line 200
    const-string v14, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 201
    .line 202
    const-string v15, "startListening"

    .line 203
    .line 204
    const/16 v16, 0x1ed

    .line 205
    .line 206
    move-object/from16 v17, v12

    .line 207
    .line 208
    const/4 v2, 0x6

    .line 209
    move-object v12, v0

    .line 210
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 211
    .line 212
    .line 213
    :goto_5
    invoke-virtual {v10}, Lj$/time/Duration;->toMillis()J

    .line 214
    .line 215
    .line 216
    move-result-wide v3

    .line 217
    iget-object v0, v1, Lfkq;->c:Lycf;

    .line 218
    .line 219
    sget-object v5, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 220
    .line 221
    invoke-static {v9, v3, v4, v5, v0}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    new-instance v3, Lfdy;

    .line 226
    .line 227
    invoke-direct {v3, v1, v11, v2}, Lfdy;-><init>(Lfkq;Lfkn;I)V

    .line 228
    .line 229
    .line 230
    sget-object v1, Lnqi;->a:Lnqi;

    .line 231
    .line 232
    invoke-static {v0, v3, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 233
    .line 234
    .line 235
    return-void

    .line 236
    :catchall_2
    move-exception v0

    .line 237
    move-object v3, v12

    .line 238
    const/4 v2, 0x6

    .line 239
    move-object v4, v0

    .line 240
    :goto_6
    invoke-interface {v7}, Ljava/lang/Runnable;->run()V

    .line 241
    .line 242
    .line 243
    const/4 v5, 0x1

    .line 244
    :try_start_9
    invoke-virtual {v8, v5}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 245
    .line 246
    .line 247
    const/4 v5, 0x0

    .line 248
    invoke-virtual {v6, v5}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    check-cast v0, Ljava/io/OutputStream;

    .line 253
    .line 254
    if-eqz v0, :cond_7

    .line 255
    .line 256
    invoke-virtual {v0}, Ljava/io/OutputStream;->close()V
    :try_end_9
    .catch Ljava/io/IOException; {:try_start_9 .. :try_end_9} :catch_3

    .line 257
    .line 258
    .line 259
    goto :goto_7

    .line 260
    :catch_3
    move-exception v0

    .line 261
    move-object/from16 v18, v0

    .line 262
    .line 263
    sget-object v0, Lfkq;->a:Lxhg;

    .line 264
    .line 265
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 266
    .line 267
    .line 268
    move-result-object v12

    .line 269
    const-string v13, "Failed to close final output stream"

    .line 270
    .line 271
    const-string v14, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteStreamingAsrAdapter"

    .line 272
    .line 273
    const-string v15, "startListening"

    .line 274
    .line 275
    const/16 v16, 0x1ed

    .line 276
    .line 277
    move-object/from16 v17, v3

    .line 278
    .line 279
    invoke-static/range {v12 .. v18}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 280
    .line 281
    .line 282
    :cond_7
    :goto_7
    invoke-virtual {v10}, Lj$/time/Duration;->toMillis()J

    .line 283
    .line 284
    .line 285
    move-result-wide v5

    .line 286
    iget-object v0, v1, Lfkq;->c:Lycf;

    .line 287
    .line 288
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 289
    .line 290
    invoke-static {v9, v5, v6, v3, v0}, Lxku;->ar(Lycb;JLjava/util/concurrent/TimeUnit;Ljava/util/concurrent/ScheduledExecutorService;)Lycb;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    new-instance v3, Lfdy;

    .line 295
    .line 296
    invoke-direct {v3, v1, v11, v2}, Lfdy;-><init>(Lfkq;Lfkn;I)V

    .line 297
    .line 298
    .line 299
    sget-object v1, Lnqi;->a:Lnqi;

    .line 300
    .line 301
    invoke-static {v0, v3, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 302
    .line 303
    .line 304
    throw v4
.end method
