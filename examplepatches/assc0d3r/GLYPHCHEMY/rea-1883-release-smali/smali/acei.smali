.class public final synthetic Lacei;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laceu;


# instance fields
.field public final synthetic a:Lacej;


# direct methods
.method public synthetic constructor <init>(Lacej;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lacei;->a:Lacej;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(ILandroid/os/Parcel;)Z
    .locals 11

    .line 1
    iget-object p0, p0, Lacei;->a:Lacej;

    .line 2
    .line 3
    const/16 v0, 0x3e9

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x3

    .line 8
    const/4 v4, 0x1

    .line 9
    if-ge p1, v0, :cond_9

    .line 10
    .line 11
    :try_start_0
    monitor-enter p0
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_3

    .line 12
    if-eq p1, v4, :cond_7

    .line 13
    .line 14
    const/4 v0, 0x2

    .line 15
    if-eq p1, v0, :cond_6

    .line 16
    .line 17
    if-eq p1, v3, :cond_2

    .line 18
    .line 19
    const/4 v0, 0x4

    .line 20
    const/4 v1, 0x5

    .line 21
    if-eq p1, v0, :cond_1

    .line 22
    .line 23
    if-eq p1, v1, :cond_0

    .line 24
    .line 25
    :try_start_1
    monitor-exit p0

    .line 26
    return v2

    .line 27
    :cond_0
    invoke-virtual {p0, p2}, Lacej;->g(Landroid/os/Parcel;)V

    .line 28
    .line 29
    .line 30
    goto/16 :goto_7

    .line 31
    .line 32
    :cond_1
    invoke-virtual {p2}, Landroid/os/Parcel;->readInt()I

    .line 33
    .line 34
    .line 35
    move-result p2

    .line 36
    iget v0, p0, Lacej;->u:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_5

    .line 37
    .line 38
    if-ne v0, v3, :cond_8

    .line 39
    .line 40
    :try_start_2
    invoke-static {}, Lacff;->c()Lacff;

    .line 41
    .line 42
    .line 43
    move-result-object v3
    :try_end_2
    .catch Landroid/os/RemoteException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 44
    :try_start_3
    invoke-virtual {v3}, Lacff;->a()Landroid/os/Parcel;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-virtual {v0, p2}, Landroid/os/Parcel;->writeInt(I)V

    .line 49
    .line 50
    .line 51
    iget-object p2, p0, Lacej;->q:Lacfc;

    .line 52
    .line 53
    invoke-virtual {p2, v1, v3}, Lacfc;->a(ILacff;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 54
    .line 55
    .line 56
    :try_start_4
    invoke-virtual {v3}, Lacff;->close()V
    :try_end_4
    .catch Landroid/os/RemoteException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 57
    .line 58
    .line 59
    goto/16 :goto_7

    .line 60
    .line 61
    :catchall_0
    move-exception v0

    .line 62
    move-object p2, v0

    .line 63
    :try_start_5
    invoke-virtual {v3}, Lacff;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :catchall_1
    move-exception v0

    .line 68
    :try_start_6
    invoke-virtual {p2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 69
    .line 70
    .line 71
    :goto_0
    throw p2
    :try_end_6
    .catch Landroid/os/RemoteException; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_5

    .line 72
    :cond_2
    :try_start_7
    invoke-virtual {p2}, Landroid/os/Parcel;->readLong()J

    .line 73
    .line 74
    .line 75
    move-result-wide v5

    .line 76
    iget-object p2, p0, Lacej;->r:Lacem;

    .line 77
    .line 78
    invoke-virtual {p2, v5, v6}, Lacem;->a(J)Z

    .line 79
    .line 80
    .line 81
    move-result p2

    .line 82
    if-eqz p2, :cond_8

    .line 83
    .line 84
    sget-object p2, Lacej;->g:Ljava/util/logging/Logger;

    .line 85
    .line 86
    sget-object v0, Ljava/util/logging/Level;->FINE:Ljava/util/logging/Level;

    .line 87
    .line 88
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    const-string v5, "handleAcknowledgedBytes: Transmit Window No-Longer Full. Unblock calls: "

    .line 93
    .line 94
    invoke-virtual {v5, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v3

    .line 98
    const-string v5, "handleAcknowledgedBytes"

    .line 99
    .line 100
    const-string v6, "io.grpc.binder.internal.BinderTransport"

    .line 101
    .line 102
    invoke-virtual {p2, v0, v6, v5, v3}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    iget-object p2, p0, Lacej;->n:Ljava/util/LinkedHashSet;

    .line 106
    .line 107
    iget-object v3, p0, Lacej;->m:Lj$/util/concurrent/ConcurrentHashMap;

    .line 108
    .line 109
    invoke-virtual {v3}, Lj$/util/concurrent/ConcurrentHashMap;->keySet()Ljava/util/Set;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    invoke-virtual {p2, v0}, Ljava/util/LinkedHashSet;->addAll(Ljava/util/Collection;)Z

    .line 114
    .line 115
    .line 116
    invoke-virtual {p2}, Ljava/util/LinkedHashSet;->iterator()Ljava/util/Iterator;

    .line 117
    .line 118
    .line 119
    move-result-object p2

    .line 120
    :goto_1
    invoke-virtual {p0}, Lacej;->x()Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    if-eqz v0, :cond_8

    .line 125
    .line 126
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 127
    .line 128
    .line 129
    move-result v0

    .line 130
    if-eqz v0, :cond_8

    .line 131
    .line 132
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-virtual {v3, v0}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    move-object v5, v0

    .line 141
    check-cast v5, Laceq;

    .line 142
    .line 143
    invoke-interface {p2}, Ljava/util/Iterator;->remove()V

    .line 144
    .line 145
    .line 146
    if-eqz v5, :cond_5

    .line 147
    .line 148
    monitor-enter v5
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_5

    .line 149
    :try_start_8
    invoke-virtual {v5}, Laceq;->n()Z

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    if-nez v0, :cond_3

    .line 154
    .line 155
    iget-object v0, v5, Laceq;->g:Lacof;

    .line 156
    .line 157
    goto :goto_2

    .line 158
    :cond_3
    move-object v0, v1

    .line 159
    :goto_2
    iget-object v6, v5, Laceq;->e:Lacfe;

    .line 160
    .line 161
    monitor-exit v5
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 162
    if-eqz v0, :cond_4

    .line 163
    .line 164
    :try_start_9
    invoke-interface {v0}, Lacof;->e()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_5

    .line 165
    .line 166
    .line 167
    :cond_4
    if-eqz v6, :cond_5

    .line 168
    .line 169
    :try_start_a
    monitor-enter v6
    :try_end_a
    .catch Lacdh; {:try_start_a .. :try_end_a} :catch_0
    .catchall {:try_start_a .. :try_end_a} :catchall_5

    .line 170
    :try_start_b
    invoke-virtual {v6}, Lacfe;->f()V

    .line 171
    .line 172
    .line 173
    monitor-exit v6

    .line 174
    goto :goto_6

    .line 175
    :goto_3
    monitor-exit v6
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_2

    .line 176
    :try_start_c
    throw v0
    :try_end_c
    .catch Lacdh; {:try_start_c .. :try_end_c} :catch_0
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 177
    :catchall_2
    move-exception v0

    .line 178
    goto :goto_3

    .line 179
    :catch_0
    move-exception v0

    .line 180
    :try_start_d
    monitor-enter v5
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_5

    .line 181
    :try_start_e
    iget-object v0, v0, Lacdh;->a:Lacdg;

    .line 182
    .line 183
    invoke-virtual {v5, v0, v0, v2}, Laceq;->h(Lacdg;Lacdg;Z)V

    .line 184
    .line 185
    .line 186
    monitor-exit v5

    .line 187
    goto :goto_6

    .line 188
    :goto_4
    monitor-exit v5
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 189
    :try_start_f
    throw p2
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    .line 190
    :catchall_3
    move-exception v0

    .line 191
    move-object p2, v0

    .line 192
    goto :goto_4

    .line 193
    :goto_5
    :try_start_10
    monitor-exit v5
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_4

    .line 194
    :try_start_11
    throw p2

    .line 195
    :catchall_4
    move-exception v0

    .line 196
    move-object p2, v0

    .line 197
    goto :goto_5

    .line 198
    :cond_5
    :goto_6
    goto :goto_1

    .line 199
    :cond_6
    sget-object p2, Lacdg;->l:Lacdg;

    .line 200
    .line 201
    const-string v0, "transport shutdown by peer"

    .line 202
    .line 203
    invoke-virtual {p2, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 204
    .line 205
    .line 206
    move-result-object p2

    .line 207
    invoke-virtual {p0, p2, v4}, Lacej;->w(Lacdg;Z)V

    .line 208
    .line 209
    .line 210
    goto :goto_7

    .line 211
    :cond_7
    invoke-virtual {p0, p2}, Lacej;->i(Landroid/os/Parcel;)V

    .line 212
    .line 213
    .line 214
    :catch_1
    :cond_8
    :goto_7
    monitor-exit p0

    .line 215
    goto/16 :goto_e

    .line 216
    .line 217
    :goto_8
    monitor-exit p0
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    .line 218
    :try_start_12
    throw p2

    .line 219
    :catchall_5
    move-exception v0

    .line 220
    move-object p2, v0

    .line 221
    goto :goto_8

    .line 222
    :cond_9
    invoke-virtual {p2}, Landroid/os/Parcel;->dataSize()I

    .line 223
    .line 224
    .line 225
    move-result v0

    .line 226
    iget-object v5, p0, Lacej;->m:Lj$/util/concurrent/ConcurrentHashMap;

    .line 227
    .line 228
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 229
    .line 230
    .line 231
    move-result-object v6

    .line 232
    invoke-virtual {v5, v6}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v5

    .line 236
    check-cast v5, Laceq;

    .line 237
    .line 238
    if-nez v5, :cond_a

    .line 239
    .line 240
    monitor-enter p0
    :try_end_12
    .catch Ljava/lang/RuntimeException; {:try_start_12 .. :try_end_12} :catch_3

    .line 241
    :try_start_13
    monitor-exit p0

    .line 242
    goto :goto_a

    .line 243
    :goto_9
    monitor-exit p0
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_6

    .line 244
    :try_start_14
    throw p2

    .line 245
    :catchall_6
    move-exception v0

    .line 246
    move-object p2, v0

    .line 247
    goto :goto_9

    .line 248
    :cond_a
    move-object v1, v5

    .line 249
    :goto_a
    if-eqz v1, :cond_b

    .line 250
    .line 251
    invoke-virtual {v1, p2}, Laceq;->j(Landroid/os/Parcel;)V

    .line 252
    .line 253
    .line 254
    :cond_b
    iget-wide v5, p0, Lacej;->s:J

    .line 255
    .line 256
    int-to-long v0, v0

    .line 257
    add-long/2addr v5, v0

    .line 258
    iput-wide v5, p0, Lacej;->s:J

    .line 259
    .line 260
    iget-wide v0, p0, Lacej;->t:J

    .line 261
    .line 262
    sub-long/2addr v5, v0

    .line 263
    const-wide/16 v0, 0x4000

    .line 264
    .line 265
    cmp-long p2, v5, v0

    .line 266
    .line 267
    if-lez p2, :cond_c

    .line 268
    .line 269
    monitor-enter p0
    :try_end_14
    .catch Ljava/lang/RuntimeException; {:try_start_14 .. :try_end_14} :catch_3

    .line 270
    :try_start_15
    iget-object p2, p0, Lacej;->q:Lacfc;

    .line 271
    .line 272
    invoke-static {p2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 273
    .line 274
    .line 275
    iget-wide v0, p0, Lacej;->s:J
    :try_end_15
    .catchall {:try_start_15 .. :try_end_15} :catchall_9

    .line 276
    .line 277
    :try_start_16
    invoke-static {}, Lacff;->c()Lacff;

    .line 278
    .line 279
    .line 280
    move-result-object v5
    :try_end_16
    .catch Landroid/os/RemoteException; {:try_start_16 .. :try_end_16} :catch_2
    .catchall {:try_start_16 .. :try_end_16} :catchall_9

    .line 281
    :try_start_17
    invoke-virtual {v5}, Lacff;->a()Landroid/os/Parcel;

    .line 282
    .line 283
    .line 284
    move-result-object v6

    .line 285
    invoke-virtual {v6, v0, v1}, Landroid/os/Parcel;->writeLong(J)V

    .line 286
    .line 287
    .line 288
    invoke-virtual {p2, v3, v5}, Lacfc;->a(ILacff;)V
    :try_end_17
    .catchall {:try_start_17 .. :try_end_17} :catchall_7

    .line 289
    .line 290
    .line 291
    :try_start_18
    invoke-virtual {v5}, Lacff;->close()V
    :try_end_18
    .catch Landroid/os/RemoteException; {:try_start_18 .. :try_end_18} :catch_2
    .catchall {:try_start_18 .. :try_end_18} :catchall_9

    .line 292
    .line 293
    .line 294
    goto :goto_c

    .line 295
    :catchall_7
    move-exception v0

    .line 296
    move-object p2, v0

    .line 297
    :try_start_19
    invoke-virtual {v5}, Lacff;->close()V
    :try_end_19
    .catchall {:try_start_19 .. :try_end_19} :catchall_8

    .line 298
    .line 299
    .line 300
    goto :goto_b

    .line 301
    :catchall_8
    move-exception v0

    .line 302
    :try_start_1a
    invoke-virtual {p2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 303
    .line 304
    .line 305
    :goto_b
    throw p2
    :try_end_1a
    .catch Landroid/os/RemoteException; {:try_start_1a .. :try_end_1a} :catch_2
    .catchall {:try_start_1a .. :try_end_1a} :catchall_9

    .line 306
    :catch_2
    move-exception v0

    .line 307
    move-object p2, v0

    .line 308
    :try_start_1b
    invoke-static {p2}, Lacej;->u(Landroid/os/RemoteException;)Lacdg;

    .line 309
    .line 310
    .line 311
    move-result-object p2

    .line 312
    invoke-virtual {p0, p2, v4}, Lacej;->w(Lacdg;Z)V

    .line 313
    .line 314
    .line 315
    :goto_c
    monitor-exit p0
    :try_end_1b
    .catchall {:try_start_1b .. :try_end_1b} :catchall_9

    .line 316
    :try_start_1c
    iget-wide v0, p0, Lacej;->s:J

    .line 317
    .line 318
    iput-wide v0, p0, Lacej;->t:J
    :try_end_1c
    .catch Ljava/lang/RuntimeException; {:try_start_1c .. :try_end_1c} :catch_3

    .line 319
    .line 320
    goto :goto_e

    .line 321
    :goto_d
    :try_start_1d
    monitor-exit p0
    :try_end_1d
    .catchall {:try_start_1d .. :try_end_1d} :catchall_9

    .line 322
    :try_start_1e
    throw p2
    :try_end_1e
    .catch Ljava/lang/RuntimeException; {:try_start_1e .. :try_end_1e} :catch_3

    .line 323
    :catchall_9
    move-exception v0

    .line 324
    move-object p2, v0

    .line 325
    goto :goto_d

    .line 326
    :cond_c
    :goto_e
    move v2, v4

    .line 327
    goto :goto_f

    .line 328
    :catch_3
    move-exception v0

    .line 329
    move-object p2, v0

    .line 330
    move-object v10, p2

    .line 331
    const-string p2, "Terminating transport for uncaught Exception in transaction "

    .line 332
    .line 333
    sget-object v5, Lacej;->g:Ljava/util/logging/Logger;

    .line 334
    .line 335
    sget-object v6, Ljava/util/logging/Level;->SEVERE:Ljava/util/logging/Level;

    .line 336
    .line 337
    invoke-static {p1, p2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v9

    .line 341
    const-string v7, "io.grpc.binder.internal.BinderTransport"

    .line 342
    .line 343
    const-string v8, "handleTransaction"

    .line 344
    .line 345
    invoke-virtual/range {v5 .. v10}, Ljava/util/logging/Logger;->logp(Ljava/util/logging/Level;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 346
    .line 347
    .line 348
    monitor-enter p0

    .line 349
    :try_start_1f
    sget-object p1, Lacdg;->k:Lacdg;

    .line 350
    .line 351
    invoke-virtual {p1, v10}, Lacdg;->d(Ljava/lang/Throwable;)Lacdg;

    .line 352
    .line 353
    .line 354
    move-result-object p1

    .line 355
    invoke-virtual {p0, p1, v4}, Lacej;->w(Lacdg;Z)V

    .line 356
    .line 357
    .line 358
    monitor-exit p0

    .line 359
    :goto_f
    return v2

    .line 360
    :goto_10
    monitor-exit p0
    :try_end_1f
    .catchall {:try_start_1f .. :try_end_1f} :catchall_a

    .line 361
    throw p1

    .line 362
    :catchall_a
    move-exception v0

    .line 363
    move-object p1, v0

    .line 364
    goto :goto_10
.end method
