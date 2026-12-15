.class public final synthetic Lvja;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lvjf;

.field public final synthetic b:Landroid/content/Context;


# direct methods
.method public synthetic constructor <init>(Lvjf;Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvja;->a:Lvjf;

    .line 5
    .line 6
    iput-object p2, p0, Lvja;->b:Landroid/content/Context;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    const-string v1, "triggerModelCompilation"

    .line 2
    .line 3
    const-string v2, "com/google/android/libraries/signlanguage/MediapipeRunner"

    .line 4
    .line 5
    new-instance v3, Lviy;

    .line 6
    .line 7
    iget-object v0, p0, Lvja;->a:Lvjf;

    .line 8
    .line 9
    const/4 v4, 0x2

    .line 10
    invoke-direct {v3, v0, v4}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    const-string v9, "MediapipeRunner.java"

    .line 14
    .line 15
    iget-object v0, v0, Lvjf;->g:Lvis;

    .line 16
    .line 17
    iget-boolean v4, v0, Lvis;->f:Z

    .line 18
    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    invoke-static {v3}, Lvis;->b(Ljava/lang/Runnable;)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :cond_0
    new-instance v11, Lzwl;

    .line 26
    .line 27
    const/4 v4, 0x0

    .line 28
    invoke-direct {v11, v4}, Lzwl;-><init>(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    new-instance v12, Lcom/google/mediapipe/framework/Graph;

    .line 32
    .line 33
    invoke-direct {v12}, Lcom/google/mediapipe/framework/Graph;-><init>()V

    .line 34
    .line 35
    .line 36
    :try_start_0
    invoke-virtual {v11}, Lzwl;->e()Ljavax/microedition/khronos/egl/EGLSurface;

    .line 37
    .line 38
    .line 39
    move-result-object v13
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_2
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 40
    :try_start_1
    invoke-virtual {v11, v13, v13}, Lzwl;->b(Ljavax/microedition/khronos/egl/EGLSurface;Ljavax/microedition/khronos/egl/EGLSurface;)V

    .line 41
    .line 42
    .line 43
    iget-object v4, v0, Lvis;->m:Lyqa;
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 44
    .line 45
    iget-object p0, p0, Lvja;->b:Landroid/content/Context;

    .line 46
    .line 47
    if-eqz v4, :cond_1

    .line 48
    .line 49
    :try_start_2
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    iget-object v4, v0, Lvis;->b:Ljava/lang/String;

    .line 54
    .line 55
    invoke-static {p0}, Lcom/google/mediapipe/framework/AndroidAssetUtil;->a(Landroid/content/res/AssetManager;)[B

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-virtual {v12, p0}, Lcom/google/mediapipe/framework/Graph;->g([B)V

    .line 60
    .line 61
    .line 62
    sget-object p0, Lypx;->a:Lypx;

    .line 63
    .line 64
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    sget-object v4, Lypw;->a:Lypw;

    .line 69
    .line 70
    invoke-virtual {v4}, Laaxe;->n()Laawz;

    .line 71
    .line 72
    .line 73
    move-result-object v4

    .line 74
    check-cast v4, Laaxb;

    .line 75
    .line 76
    sget-object v5, Lyqb;->d:Laegx;

    .line 77
    .line 78
    sget-object v6, Lyqb;->a:Lyqb;

    .line 79
    .line 80
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    iget-object v0, v0, Lvis;->m:Lyqa;

    .line 85
    .line 86
    invoke-virtual {v6}, Laawz;->O()V

    .line 87
    .line 88
    .line 89
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 90
    .line 91
    check-cast v7, Lyqb;

    .line 92
    .line 93
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    iput-object v0, v7, Lyqb;->c:Lyqa;

    .line 97
    .line 98
    iget v0, v7, Lyqb;->b:I

    .line 99
    .line 100
    or-int/lit8 v0, v0, 0x1

    .line 101
    .line 102
    iput v0, v7, Lyqb;->b:I

    .line 103
    .line 104
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    check-cast v0, Lyqb;

    .line 109
    .line 110
    invoke-virtual {v4, v5, v0}, Laaxb;->h(Laegx;Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {p0}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast v0, Lypx;

    .line 119
    .line 120
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 121
    .line 122
    .line 123
    move-result-object v4

    .line 124
    check-cast v4, Lypw;

    .line 125
    .line 126
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    iput-object v4, v0, Lypx;->c:Lypw;

    .line 130
    .line 131
    iget v4, v0, Lypx;->b:I

    .line 132
    .line 133
    or-int/lit8 v4, v4, 0x1

    .line 134
    .line 135
    iput v4, v0, Lypx;->b:I

    .line 136
    .line 137
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 138
    .line 139
    .line 140
    move-result-object p0

    .line 141
    check-cast p0, Lypx;

    .line 142
    .line 143
    invoke-virtual {v12, p0}, Lcom/google/mediapipe/framework/Graph;->h(Lypx;)V

    .line 144
    .line 145
    .line 146
    goto :goto_0

    .line 147
    :cond_1
    sget-object v4, Lvis;->a:Lxhg;

    .line 148
    .line 149
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object v4

    .line 153
    check-cast v4, Lxhd;

    .line 154
    .line 155
    const/16 v5, 0x107

    .line 156
    .line 157
    invoke-interface {v4, v2, v1, v5, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object v4

    .line 161
    check-cast v4, Lxhd;

    .line 162
    .line 163
    const-string v5, "templateDict is null, falling back to raw binary graph load."

    .line 164
    .line 165
    invoke-interface {v4, v5}, Lxhd;->t(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {p0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    iget-object v0, v0, Lvis;->b:Ljava/lang/String;

    .line 173
    .line 174
    invoke-static {p0}, Lcom/google/mediapipe/framework/AndroidAssetUtil;->a(Landroid/content/res/AssetManager;)[B

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    invoke-virtual {v12, p0}, Lcom/google/mediapipe/framework/Graph;->f([B)V

    .line 179
    .line 180
    .line 181
    :goto_0
    invoke-virtual {v11}, Lzwl;->a()J

    .line 182
    .line 183
    .line 184
    move-result-wide v4

    .line 185
    invoke-virtual {v12, v4, v5}, Lcom/google/mediapipe/framework/Graph;->i(J)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->j()V
    :try_end_2
    .catch Ljava/lang/RuntimeException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 189
    .line 190
    .line 191
    :try_start_3
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->e()V

    .line 192
    .line 193
    .line 194
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->l()V
    :try_end_3
    .catch Ljava/lang/RuntimeException; {:try_start_3 .. :try_end_3} :catch_0

    .line 195
    .line 196
    .line 197
    goto :goto_1

    .line 198
    :catch_0
    move-exception v0

    .line 199
    move-object p0, v0

    .line 200
    move-object v10, p0

    .line 201
    sget-object p0, Lvis;->a:Lxhg;

    .line 202
    .line 203
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 204
    .line 205
    .line 206
    move-result-object v4

    .line 207
    const-string v7, "triggerModelCompilation"

    .line 208
    .line 209
    const/16 v8, 0x114

    .line 210
    .line 211
    const-string v5, "Error closing graph"

    .line 212
    .line 213
    const-string v6, "com/google/android/libraries/signlanguage/MediapipeRunner"

    .line 214
    .line 215
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 216
    .line 217
    .line 218
    :goto_1
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->k()V

    .line 219
    .line 220
    .line 221
    goto :goto_4

    .line 222
    :catch_1
    move-exception v0

    .line 223
    move-object p0, v0

    .line 224
    goto :goto_2

    .line 225
    :catchall_0
    move-exception v0

    .line 226
    move-object p0, v0

    .line 227
    move-object v13, v4

    .line 228
    goto :goto_5

    .line 229
    :catch_2
    move-exception v0

    .line 230
    move-object p0, v0

    .line 231
    move-object v13, v4

    .line 232
    :goto_2
    :try_start_4
    sget-object v0, Lvis;->a:Lxhg;

    .line 233
    .line 234
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    check-cast v0, Lxhd;

    .line 239
    .line 240
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    check-cast p0, Lxhd;

    .line 245
    .line 246
    const/16 v0, 0x10e

    .line 247
    .line 248
    invoke-interface {p0, v2, v1, v0, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object p0

    .line 252
    check-cast p0, Lxhd;

    .line 253
    .line 254
    const-string v0, "Error during MediaPipe warm-up"

    .line 255
    .line 256
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 257
    .line 258
    .line 259
    :try_start_5
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->e()V

    .line 260
    .line 261
    .line 262
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->l()V
    :try_end_5
    .catch Ljava/lang/RuntimeException; {:try_start_5 .. :try_end_5} :catch_3

    .line 263
    .line 264
    .line 265
    goto :goto_3

    .line 266
    :catch_3
    move-exception v0

    .line 267
    move-object p0, v0

    .line 268
    move-object v10, p0

    .line 269
    sget-object p0, Lvis;->a:Lxhg;

    .line 270
    .line 271
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object v4

    .line 275
    const-string v7, "triggerModelCompilation"

    .line 276
    .line 277
    const/16 v8, 0x114

    .line 278
    .line 279
    const-string v5, "Error closing graph"

    .line 280
    .line 281
    const-string v6, "com/google/android/libraries/signlanguage/MediapipeRunner"

    .line 282
    .line 283
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 284
    .line 285
    .line 286
    :goto_3
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->k()V

    .line 287
    .line 288
    .line 289
    if-eqz v13, :cond_2

    .line 290
    .line 291
    :goto_4
    invoke-virtual {v11, v13}, Lzwl;->d(Ljavax/microedition/khronos/egl/EGLSurface;)V

    .line 292
    .line 293
    .line 294
    :cond_2
    invoke-static {v3}, Lvis;->b(Ljava/lang/Runnable;)V

    .line 295
    .line 296
    .line 297
    invoke-virtual {v11}, Lzwl;->c()V

    .line 298
    .line 299
    .line 300
    return-void

    .line 301
    :catchall_1
    move-exception v0

    .line 302
    move-object p0, v0

    .line 303
    :goto_5
    :try_start_6
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->e()V

    .line 304
    .line 305
    .line 306
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->l()V
    :try_end_6
    .catch Ljava/lang/RuntimeException; {:try_start_6 .. :try_end_6} :catch_4

    .line 307
    .line 308
    .line 309
    goto :goto_6

    .line 310
    :catch_4
    move-exception v0

    .line 311
    move-object v10, v0

    .line 312
    sget-object v0, Lvis;->a:Lxhg;

    .line 313
    .line 314
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object v4

    .line 318
    const-string v7, "triggerModelCompilation"

    .line 319
    .line 320
    const/16 v8, 0x114

    .line 321
    .line 322
    const-string v5, "Error closing graph"

    .line 323
    .line 324
    const-string v6, "com/google/android/libraries/signlanguage/MediapipeRunner"

    .line 325
    .line 326
    invoke-static/range {v4 .. v10}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 327
    .line 328
    .line 329
    :goto_6
    invoke-virtual {v12}, Lcom/google/mediapipe/framework/Graph;->k()V

    .line 330
    .line 331
    .line 332
    if-eqz v13, :cond_3

    .line 333
    .line 334
    invoke-virtual {v11, v13}, Lzwl;->d(Ljavax/microedition/khronos/egl/EGLSurface;)V

    .line 335
    .line 336
    .line 337
    :cond_3
    invoke-static {v3}, Lvis;->b(Ljava/lang/Runnable;)V

    .line 338
    .line 339
    .line 340
    invoke-virtual {v11}, Lzwl;->c()V

    .line 341
    .line 342
    .line 343
    throw p0
.end method
