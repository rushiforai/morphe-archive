.class public final Ladux;
.super Laduc;
.source "PG"


# instance fields
.field final synthetic a:Laduy;


# direct methods
.method public constructor <init>(Laduy;Ljava/lang/String;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladux;->a:Laduy;

    .line 2
    .line 3
    const/4 p1, 0x1

    .line 4
    invoke-direct {p0, p2, p1}, Laduc;-><init>(Ljava/lang/String;Z)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final a()J
    .locals 22

    .line 1
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    move-object/from16 v2, p0

    .line 6
    .line 7
    iget-object v2, v2, Ladux;->a:Laduy;

    .line 8
    .line 9
    iget-wide v3, v2, Laduy;->a:J

    .line 10
    .line 11
    sub-long v3, v0, v3

    .line 12
    .line 13
    iget-object v5, v2, Laduy;->d:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast v5, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 16
    .line 17
    invoke-virtual {v5}, Lj$/util/concurrent/ConcurrentLinkedQueue;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    const-string v6, "iterator(...)"

    .line 22
    .line 23
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    const-wide/16 v6, 0x1

    .line 27
    .line 28
    add-long/2addr v6, v3

    .line 29
    const-wide v8, 0x7fffffffffffffffL

    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    const/4 v12, 0x0

    .line 35
    const/4 v13, 0x0

    .line 36
    const/4 v14, 0x0

    .line 37
    const/4 v15, 0x0

    .line 38
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 39
    .line 40
    .line 41
    move-result v16

    .line 42
    if-eqz v16, :cond_8

    .line 43
    .line 44
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v16

    .line 48
    move-object/from16 v10, v16

    .line 49
    .line 50
    check-cast v10, Laduw;

    .line 51
    .line 52
    if-nez v10, :cond_0

    .line 53
    .line 54
    invoke-static {}, Lacyo;->g()V

    .line 55
    .line 56
    .line 57
    :cond_0
    monitor-enter v10

    .line 58
    :try_start_0
    sget-object v16, Ladtq;->a:Ljava/util/TimeZone;

    .line 59
    .line 60
    iget-object v11, v10, Laduw;->m:Ljava/util/List;

    .line 61
    .line 62
    move-wide/from16 v17, v0

    .line 63
    .line 64
    const/4 v0, 0x0

    .line 65
    :goto_1
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    if-ge v0, v1, :cond_4

    .line 70
    .line 71
    invoke-interface {v11, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    check-cast v1, Ljava/lang/ref/Reference;

    .line 76
    .line 77
    invoke-virtual {v1}, Ljava/lang/ref/Reference;->get()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v19

    .line 81
    if-eqz v19, :cond_1

    .line 82
    .line 83
    add-int/lit8 v0, v0, 0x1

    .line 84
    .line 85
    move-object/from16 v19, v5

    .line 86
    .line 87
    move-wide/from16 v20, v6

    .line 88
    .line 89
    goto :goto_2

    .line 90
    :cond_1
    const-string v19, "null cannot be cast to non-null type okhttp3.internal.connection.RealCall.CallReference"

    .line 91
    .line 92
    if-nez v1, :cond_2

    .line 93
    .line 94
    invoke-static/range {v19 .. v19}, Lacyo;->h(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    :cond_2
    check-cast v1, Ladut;

    .line 98
    .line 99
    move-object/from16 v19, v5

    .line 100
    .line 101
    iget-object v5, v10, Laduw;->b:Ladtg;

    .line 102
    .line 103
    iget-object v5, v5, Ladtg;->a:Ladrp;

    .line 104
    .line 105
    iget-object v5, v5, Ladrp;->i:Ladss;

    .line 106
    .line 107
    move-wide/from16 v20, v6

    .line 108
    .line 109
    new-instance v6, Ljava/lang/StringBuilder;

    .line 110
    .line 111
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 112
    .line 113
    .line 114
    const-string v7, "A connection to "

    .line 115
    .line 116
    invoke-virtual {v6, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 117
    .line 118
    .line 119
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    const-string v5, " was leaked. Did you forget to close a response body?"

    .line 123
    .line 124
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 125
    .line 126
    .line 127
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    sget-object v6, Ladxs;->c:Ladxs;

    .line 132
    .line 133
    iget-object v1, v1, Ladut;->a:Ljava/lang/Object;

    .line 134
    .line 135
    invoke-virtual {v6, v5, v1}, Ladxs;->i(Ljava/lang/String;Ljava/lang/Object;)V

    .line 136
    .line 137
    .line 138
    invoke-interface {v11, v0}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    invoke-interface {v11}, Ljava/util/List;->isEmpty()Z

    .line 142
    .line 143
    .line 144
    move-result v1

    .line 145
    if-eqz v1, :cond_3

    .line 146
    .line 147
    iput-wide v3, v10, Laduw;->n:J

    .line 148
    .line 149
    goto :goto_3

    .line 150
    :cond_3
    :goto_2
    move-object/from16 v5, v19

    .line 151
    .line 152
    move-wide/from16 v6, v20

    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_4
    move-object/from16 v19, v5

    .line 156
    .line 157
    move-wide/from16 v20, v6

    .line 158
    .line 159
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 160
    .line 161
    .line 162
    move-result v0

    .line 163
    if-lez v0, :cond_5

    .line 164
    .line 165
    add-int/lit8 v15, v15, 0x1

    .line 166
    .line 167
    move-wide/from16 v6, v20

    .line 168
    .line 169
    goto :goto_5

    .line 170
    :cond_5
    :goto_3
    iget-wide v0, v10, Laduw;->n:J
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 171
    .line 172
    cmp-long v5, v0, v20

    .line 173
    .line 174
    if-gez v5, :cond_6

    .line 175
    .line 176
    move-wide v6, v0

    .line 177
    move-object v12, v10

    .line 178
    goto :goto_4

    .line 179
    :cond_6
    move-wide/from16 v6, v20

    .line 180
    .line 181
    :goto_4
    add-int/lit8 v13, v13, 0x1

    .line 182
    .line 183
    cmp-long v5, v0, v8

    .line 184
    .line 185
    if-gez v5, :cond_7

    .line 186
    .line 187
    move-wide v8, v0

    .line 188
    move-object v14, v10

    .line 189
    :cond_7
    :goto_5
    monitor-exit v10

    .line 190
    move-wide/from16 v0, v17

    .line 191
    .line 192
    move-object/from16 v5, v19

    .line 193
    .line 194
    goto/16 :goto_0

    .line 195
    .line 196
    :catchall_0
    move-exception v0

    .line 197
    monitor-exit v10

    .line 198
    throw v0

    .line 199
    :cond_8
    move-wide/from16 v17, v0

    .line 200
    .line 201
    move-wide/from16 v20, v6

    .line 202
    .line 203
    const-wide/16 v0, -0x1

    .line 204
    .line 205
    if-eqz v12, :cond_9

    .line 206
    .line 207
    move-object v11, v12

    .line 208
    move-wide/from16 v6, v20

    .line 209
    .line 210
    goto :goto_6

    .line 211
    :cond_9
    const/4 v3, 0x5

    .line 212
    if-le v13, v3, :cond_a

    .line 213
    .line 214
    move-wide v6, v8

    .line 215
    move-object v11, v14

    .line 216
    goto :goto_6

    .line 217
    :cond_a
    move-wide v6, v0

    .line 218
    const/4 v11, 0x0

    .line 219
    :goto_6
    if-eqz v11, :cond_e

    .line 220
    .line 221
    monitor-enter v11

    .line 222
    :try_start_1
    iget-object v0, v11, Laduw;->m:Ljava/util/List;

    .line 223
    .line 224
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 225
    .line 226
    .line 227
    move-result v0

    .line 228
    const-wide/16 v3, 0x0

    .line 229
    .line 230
    if-eqz v0, :cond_b

    .line 231
    .line 232
    iget-wide v0, v11, Laduw;->n:J
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 233
    .line 234
    cmp-long v0, v0, v6

    .line 235
    .line 236
    if-eqz v0, :cond_c

    .line 237
    .line 238
    :cond_b
    monitor-exit v11

    .line 239
    goto :goto_7

    .line 240
    :cond_c
    :try_start_2
    invoke-virtual {v11}, Laduw;->i()V

    .line 241
    .line 242
    .line 243
    iget-object v0, v2, Laduy;->d:Ljava/lang/Object;

    .line 244
    .line 245
    check-cast v0, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 246
    .line 247
    invoke-virtual {v0, v11}, Lj$/util/concurrent/ConcurrentLinkedQueue;->remove(Ljava/lang/Object;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 248
    .line 249
    .line 250
    monitor-exit v11

    .line 251
    iget-object v0, v11, Laduw;->c:Ljava/net/Socket;

    .line 252
    .line 253
    invoke-static {v0}, Ladtq;->i(Ljava/net/Socket;)V

    .line 254
    .line 255
    .line 256
    iget-object v0, v2, Laduy;->d:Ljava/lang/Object;

    .line 257
    .line 258
    check-cast v0, Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 259
    .line 260
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->isEmpty()Z

    .line 261
    .line 262
    .line 263
    move-result v0

    .line 264
    if-eqz v0, :cond_d

    .line 265
    .line 266
    iget-object v0, v2, Laduy;->c:Ljava/lang/Object;

    .line 267
    .line 268
    check-cast v0, Ladue;

    .line 269
    .line 270
    invoke-virtual {v0}, Ladue;->a()V

    .line 271
    .line 272
    .line 273
    :cond_d
    :goto_7
    move-wide v0, v3

    .line 274
    goto :goto_8

    .line 275
    :catchall_1
    move-exception v0

    .line 276
    monitor-exit v11

    .line 277
    throw v0

    .line 278
    :cond_e
    if-eqz v14, :cond_f

    .line 279
    .line 280
    iget-wide v0, v2, Laduy;->a:J

    .line 281
    .line 282
    add-long/2addr v8, v0

    .line 283
    sub-long v0, v8, v17

    .line 284
    .line 285
    goto :goto_8

    .line 286
    :cond_f
    if-lez v15, :cond_10

    .line 287
    .line 288
    iget-wide v0, v2, Laduy;->a:J

    .line 289
    .line 290
    :cond_10
    :goto_8
    return-wide v0
.end method
