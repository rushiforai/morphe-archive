.class public final synthetic Lzwf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lzwh;

.field public final synthetic b:Landroid/graphics/SurfaceTexture;


# direct methods
.method public synthetic constructor <init>(Lzwh;Landroid/graphics/SurfaceTexture;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lzwf;->a:Lzwh;

    .line 5
    .line 6
    iput-object p2, p0, Lzwf;->b:Landroid/graphics/SurfaceTexture;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lzwf;->b:Landroid/graphics/SurfaceTexture;

    .line 4
    .line 5
    iget-object v2, v0, Lzwf;->a:Lzwh;

    .line 6
    .line 7
    iget-object v0, v2, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 8
    .line 9
    if-ne v1, v0, :cond_b

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    iput-boolean v0, v2, Lzwh;->d:Z

    .line 13
    .line 14
    iget-object v1, v2, Lzwh;->c:Ljava/util/List;

    .line 15
    .line 16
    monitor-enter v1

    .line 17
    :try_start_0
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    const/4 v4, 0x0

    .line 22
    move v5, v4

    .line 23
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    if-eqz v6, :cond_9

    .line 28
    .line 29
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    check-cast v5, Lzwi;

    .line 34
    .line 35
    monitor-enter v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 36
    :try_start_1
    iget-object v6, v2, Lzwh;->e:Ljava/util/Queue;

    .line 37
    .line 38
    invoke-interface {v6}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    check-cast v6, Lzwg;

    .line 43
    .line 44
    iget v7, v2, Lzwh;->f:I

    .line 45
    .line 46
    add-int/2addr v7, v0

    .line 47
    iput v7, v2, Lzwh;->f:I

    .line 48
    .line 49
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 50
    if-nez v6, :cond_0

    .line 51
    .line 52
    :try_start_2
    invoke-virtual {v2}, Lzwh;->a()Lzwg;

    .line 53
    .line 54
    .line 55
    move-result-object v6

    .line 56
    goto :goto_1

    .line 57
    :cond_0
    iget v7, v6, Lzwj;->c:I

    .line 58
    .line 59
    iget v8, v2, Lzwh;->l:I

    .line 60
    .line 61
    if-ne v7, v8, :cond_1

    .line 62
    .line 63
    iget v7, v6, Lzwj;->d:I

    .line 64
    .line 65
    iget v8, v2, Lzwh;->m:I

    .line 66
    .line 67
    if-ne v7, v8, :cond_1

    .line 68
    .line 69
    invoke-static {v6, v0}, Lzwh;->g(Lzwj;Z)V

    .line 70
    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_1
    invoke-static {v6}, Lzwh;->h(Lzwj;)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {v2}, Lzwh;->a()Lzwg;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    :goto_1
    iget v7, v6, Lzwj;->b:I

    .line 81
    .line 82
    iget v8, v2, Lzwh;->l:I

    .line 83
    .line 84
    iget v9, v2, Lzwh;->m:I

    .line 85
    .line 86
    invoke-virtual {v2, v7, v8, v9}, Lzwo;->i(III)V

    .line 87
    .line 88
    .line 89
    iget-object v7, v2, Lzwh;->g:Lzwn;

    .line 90
    .line 91
    iget-object v8, v2, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 92
    .line 93
    const/16 v9, 0x4000

    .line 94
    .line 95
    invoke-static {v9}, Landroid/opengl/GLES20;->glClear(I)V

    .line 96
    .line 97
    .line 98
    const v9, 0x84c0

    .line 99
    .line 100
    .line 101
    invoke-static {v9}, Landroid/opengl/GLES20;->glActiveTexture(I)V

    .line 102
    .line 103
    .line 104
    const-string v9, "glActiveTexture"

    .line 105
    .line 106
    invoke-static {v9}, Lzwq;->c(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v8}, Landroid/graphics/SurfaceTexture;->updateTexImage()V

    .line 110
    .line 111
    .line 112
    iget-object v9, v7, Lzwn;->j:[F

    .line 113
    .line 114
    invoke-virtual {v8, v9}, Landroid/graphics/SurfaceTexture;->getTransformMatrix([F)V

    .line 115
    .line 116
    .line 117
    const/16 v8, 0x2801

    .line 118
    .line 119
    const/16 v10, 0x2601

    .line 120
    .line 121
    const v11, 0x8d65

    .line 122
    .line 123
    .line 124
    invoke-static {v11, v8, v10}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 125
    .line 126
    .line 127
    const/16 v8, 0x2800

    .line 128
    .line 129
    invoke-static {v11, v8, v10}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 130
    .line 131
    .line 132
    const/16 v8, 0x2802

    .line 133
    .line 134
    const v10, 0x812f

    .line 135
    .line 136
    .line 137
    invoke-static {v11, v8, v10}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 138
    .line 139
    .line 140
    const/16 v8, 0x2803

    .line 141
    .line 142
    invoke-static {v11, v8, v10}, Landroid/opengl/GLES20;->glTexParameteri(III)V

    .line 143
    .line 144
    .line 145
    const-string v8, "glTexParameteri"

    .line 146
    .line 147
    invoke-static {v8}, Lzwq;->c(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    iget v8, v7, Lzwn;->g:I

    .line 151
    .line 152
    invoke-static {v8}, Landroid/opengl/GLES20;->glUseProgram(I)V

    .line 153
    .line 154
    .line 155
    const-string v8, "glUseProgram"

    .line 156
    .line 157
    invoke-static {v8}, Lzwq;->c(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    iget v8, v7, Lzwn;->h:I

    .line 161
    .line 162
    invoke-static {v8, v4}, Landroid/opengl/GLES20;->glUniform1i(II)V

    .line 163
    .line 164
    .line 165
    const-string v8, "glUniform1i"

    .line 166
    .line 167
    invoke-static {v8}, Lzwq;->c(Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    iget v8, v7, Lzwn;->i:I

    .line 171
    .line 172
    invoke-static {v8, v0, v4, v9, v4}, Landroid/opengl/GLES20;->glUniformMatrix4fv(IIZ[FI)V

    .line 173
    .line 174
    .line 175
    const-string v8, "glUniformMatrix4fv"

    .line 176
    .line 177
    invoke-static {v8}, Lzwq;->c(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    invoke-static {v0}, Landroid/opengl/GLES20;->glEnableVertexAttribArray(I)V

    .line 181
    .line 182
    .line 183
    iget v8, v7, Lzwn;->l:I

    .line 184
    .line 185
    const/4 v9, 0x2

    .line 186
    if-eq v8, v0, :cond_4

    .line 187
    .line 188
    if-eq v8, v9, :cond_3

    .line 189
    .line 190
    const/4 v10, 0x3

    .line 191
    if-eq v8, v10, :cond_2

    .line 192
    .line 193
    sget-object v8, Lzwn;->c:Ljava/nio/FloatBuffer;

    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_2
    sget-object v8, Lzwn;->f:Ljava/nio/FloatBuffer;

    .line 197
    .line 198
    goto :goto_2

    .line 199
    :cond_3
    sget-object v8, Lzwn;->e:Ljava/nio/FloatBuffer;

    .line 200
    .line 201
    goto :goto_2

    .line 202
    :cond_4
    sget-object v8, Lzwn;->d:Ljava/nio/FloatBuffer;

    .line 203
    .line 204
    :goto_2
    move-object/from16 v17, v8

    .line 205
    .line 206
    const/4 v15, 0x0

    .line 207
    const/16 v16, 0x0

    .line 208
    .line 209
    const/4 v12, 0x1

    .line 210
    const/4 v13, 0x2

    .line 211
    const/16 v14, 0x1406

    .line 212
    .line 213
    invoke-static/range {v12 .. v17}, Landroid/opengl/GLES20;->glVertexAttribPointer(IIIZILjava/nio/Buffer;)V

    .line 214
    .line 215
    .line 216
    invoke-static {v9}, Landroid/opengl/GLES20;->glEnableVertexAttribArray(I)V

    .line 217
    .line 218
    .line 219
    iget-boolean v8, v7, Lzwn;->k:Z

    .line 220
    .line 221
    if-eqz v8, :cond_5

    .line 222
    .line 223
    sget-object v8, Lzwn;->b:Ljava/nio/FloatBuffer;

    .line 224
    .line 225
    goto :goto_3

    .line 226
    :cond_5
    sget-object v8, Lzwn;->a:Ljava/nio/FloatBuffer;

    .line 227
    .line 228
    :goto_3
    move-object/from16 v17, v8

    .line 229
    .line 230
    const/4 v15, 0x0

    .line 231
    const/16 v16, 0x0

    .line 232
    .line 233
    const/4 v12, 0x2

    .line 234
    const/4 v13, 0x2

    .line 235
    const/16 v14, 0x1406

    .line 236
    .line 237
    invoke-static/range {v12 .. v17}, Landroid/opengl/GLES20;->glVertexAttribPointer(IIIZILjava/nio/Buffer;)V

    .line 238
    .line 239
    .line 240
    const-string v8, "program setup"

    .line 241
    .line 242
    invoke-static {v8}, Lzwq;->c(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    const/4 v8, 0x5

    .line 246
    const/4 v9, 0x4

    .line 247
    invoke-static {v8, v4, v9}, Landroid/opengl/GLES20;->glDrawArrays(III)V

    .line 248
    .line 249
    .line 250
    const-string v8, "glDrawArrays"

    .line 251
    .line 252
    invoke-static {v8}, Lzwq;->c(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    invoke-static {v11, v4}, Landroid/opengl/GLES20;->glBindTexture(II)V

    .line 256
    .line 257
    .line 258
    const-string v8, "glBindTexture"

    .line 259
    .line 260
    invoke-static {v8}, Lzwq;->c(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    iget-boolean v7, v7, Lzwn;->m:Z

    .line 264
    .line 265
    invoke-static {}, Landroid/opengl/GLES20;->glFinish()V

    .line 266
    .line 267
    .line 268
    iget-object v7, v2, Lzwh;->n:Lacjv;

    .line 269
    .line 270
    iget-object v8, v2, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 271
    .line 272
    invoke-virtual {v8}, Landroid/graphics/SurfaceTexture;->getTimestamp()J

    .line 273
    .line 274
    .line 275
    move-result-wide v8

    .line 276
    invoke-static {v8, v9}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 277
    .line 278
    .line 279
    move-result-object v8

    .line 280
    iget-object v7, v7, Lacjv;->a:Ljava/lang/Object;

    .line 281
    .line 282
    invoke-virtual {v8}, Lj$/time/Duration;->toNanos()J

    .line 283
    .line 284
    .line 285
    move-result-wide v8

    .line 286
    const-wide/16 v10, 0x3e8

    .line 287
    .line 288
    div-long/2addr v8, v10

    .line 289
    move-object v12, v7

    .line 290
    check-cast v12, Lzwh;

    .line 291
    .line 292
    iget-boolean v12, v12, Lzwh;->h:Z

    .line 293
    .line 294
    if-eqz v12, :cond_6

    .line 295
    .line 296
    move-object v12, v7

    .line 297
    check-cast v12, Lzwh;

    .line 298
    .line 299
    iget-boolean v12, v12, Lzwh;->k:Z

    .line 300
    .line 301
    if-eqz v12, :cond_6

    .line 302
    .line 303
    move-object v12, v7

    .line 304
    check-cast v12, Lzwh;

    .line 305
    .line 306
    iget-wide v12, v12, Lzwh;->i:J

    .line 307
    .line 308
    add-long/2addr v12, v8

    .line 309
    move-object v14, v7

    .line 310
    check-cast v14, Lzwh;

    .line 311
    .line 312
    iget-wide v14, v14, Lzwh;->j:J

    .line 313
    .line 314
    cmp-long v12, v12, v14

    .line 315
    .line 316
    if-gtz v12, :cond_6

    .line 317
    .line 318
    const-wide/16 v12, 0x1

    .line 319
    .line 320
    add-long/2addr v14, v12

    .line 321
    sub-long/2addr v14, v8

    .line 322
    move-object v12, v7

    .line 323
    check-cast v12, Lzwh;

    .line 324
    .line 325
    iput-wide v14, v12, Lzwh;->i:J

    .line 326
    .line 327
    :cond_6
    check-cast v7, Lzwh;

    .line 328
    .line 329
    iget-wide v12, v7, Lzwh;->i:J

    .line 330
    .line 331
    add-long/2addr v8, v12

    .line 332
    mul-long/2addr v8, v10

    .line 333
    invoke-static {v8, v9}, Lj$/time/Duration;->ofNanos(J)Lj$/time/Duration;

    .line 334
    .line 335
    .line 336
    move-result-object v7

    .line 337
    invoke-virtual {v7}, Lj$/time/Duration;->toNanos()J

    .line 338
    .line 339
    .line 340
    move-result-wide v7

    .line 341
    div-long/2addr v7, v10

    .line 342
    iput-wide v7, v6, Lzwj;->e:J

    .line 343
    .line 344
    iput-wide v7, v2, Lzwh;->j:J

    .line 345
    .line 346
    iput-boolean v0, v2, Lzwh;->k:Z

    .line 347
    .line 348
    if-eqz v5, :cond_8

    .line 349
    .line 350
    monitor-enter v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 351
    :try_start_3
    iget-object v7, v6, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 352
    .line 353
    if-eqz v7, :cond_7

    .line 354
    .line 355
    invoke-interface {v7}, Lcom/google/mediapipe/framework/GlSyncToken;->release()V

    .line 356
    .line 357
    .line 358
    const/4 v7, 0x0

    .line 359
    iput-object v7, v6, Lzwj;->g:Lcom/google/mediapipe/framework/GlSyncToken;

    .line 360
    .line 361
    :cond_7
    iput-boolean v0, v6, Lzwj;->f:Z

    .line 362
    .line 363
    monitor-exit v6
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 364
    :try_start_4
    invoke-virtual {v5, v6}, Lzwi;->b(Lcom/google/mediapipe/framework/TextureFrame;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 365
    .line 366
    .line 367
    goto :goto_5

    .line 368
    :goto_4
    :try_start_5
    monitor-exit v6
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 369
    :try_start_6
    throw v0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 370
    :catchall_0
    move-exception v0

    .line 371
    goto :goto_4

    .line 372
    :cond_8
    :goto_5
    move v5, v0

    .line 373
    goto/16 :goto_0

    .line 374
    .line 375
    :goto_6
    :try_start_7
    monitor-exit v2
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 376
    :try_start_8
    throw v0

    .line 377
    :catchall_1
    move-exception v0

    .line 378
    goto :goto_6

    .line 379
    :cond_9
    if-nez v5, :cond_a

    .line 380
    .line 381
    iget-object v0, v2, Lzwh;->a:Landroid/graphics/SurfaceTexture;

    .line 382
    .line 383
    invoke-virtual {v0}, Landroid/graphics/SurfaceTexture;->updateTexImage()V

    .line 384
    .line 385
    .line 386
    :cond_a
    monitor-exit v1

    .line 387
    :cond_b
    return-void

    .line 388
    :goto_7
    monitor-exit v1
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 389
    throw v0

    .line 390
    :catchall_2
    move-exception v0

    .line 391
    goto :goto_7
.end method
