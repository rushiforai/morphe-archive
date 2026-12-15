.class public final Laco;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field private synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladb;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Laco;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Laco;->b:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ladl;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Laco;->$cid:I

    iput-object p1, p0, Laco;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lcsv;Lacvx;I)V
    .locals 0

    .line 11
    iput p3, p0, Laco;->$cid:I

    iput-object p1, p0, Laco;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ldlr;Lacvx;I)V
    .locals 0

    .line 12
    iput p3, p0, Laco;->$cid:I

    iput-object p1, p0, Laco;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Luj;Lacvx;I)V
    .locals 0

    .line 13
    iput p3, p0, Laco;->$cid:I

    iput-object p1, p0, Laco;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Laco;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_0

    .line 13
    .line 14
    check-cast p1, Ladhe;

    .line 15
    .line 16
    check-cast p2, Lacvx;

    .line 17
    .line 18
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    sget-object p1, Lactx;->a:Lactx;

    .line 23
    .line 24
    check-cast p0, Laco;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Laco;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    check-cast p1, Ladgp;

    .line 32
    .line 33
    check-cast p2, Lacvx;

    .line 34
    .line 35
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    sget-object p1, Lactx;->a:Lactx;

    .line 40
    .line 41
    check-cast p0, Laco;

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Laco;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    goto :goto_0

    .line 48
    :cond_1
    check-cast p1, Ladgp;

    .line 49
    .line 50
    check-cast p2, Lacvx;

    .line 51
    .line 52
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    sget-object p1, Lactx;->a:Lactx;

    .line 57
    .line 58
    check-cast p0, Laco;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Laco;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    check-cast p1, Lahe;

    .line 66
    .line 67
    check-cast p2, Lacvx;

    .line 68
    .line 69
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    sget-object p1, Lactx;->a:Lactx;

    .line 74
    .line 75
    check-cast p0, Laco;

    .line 76
    .line 77
    invoke-virtual {p0, p1}, Laco;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    goto :goto_0

    .line 82
    :cond_3
    check-cast p1, Ladgp;

    .line 83
    .line 84
    check-cast p2, Lacvx;

    .line 85
    .line 86
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    sget-object p1, Lactx;->a:Lactx;

    .line 91
    .line 92
    check-cast p0, Laco;

    .line 93
    .line 94
    invoke-virtual {p0, p1}, Laco;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Laco;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x1c

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    const/4 v3, 0x0

    .line 7
    const/4 v4, 0x1

    .line 8
    if-eqz v0, :cond_c

    .line 9
    .line 10
    if-eq v0, v4, :cond_8

    .line 11
    .line 12
    const/4 v5, 0x2

    .line 13
    if-eq v0, v5, :cond_5

    .line 14
    .line 15
    if-eq v0, v2, :cond_1

    .line 16
    .line 17
    sget-object v0, Lacwf;->a:Lacwf;

    .line 18
    .line 19
    iget v1, p0, Laco;->a:I

    .line 20
    .line 21
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    if-nez v1, :cond_0

    .line 25
    .line 26
    iget-object p1, p0, Laco;->c:Ljava/lang/Object;

    .line 27
    .line 28
    check-cast p1, Ladhe;

    .line 29
    .line 30
    iget-object v1, p0, Laco;->b:Ljava/lang/Object;

    .line 31
    .line 32
    iput v4, p0, Laco;->a:I

    .line 33
    .line 34
    invoke-interface {p1, v1, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    if-eq p0, v0, :cond_f

    .line 39
    .line 40
    :cond_0
    sget-object v0, Lactx;->a:Lactx;

    .line 41
    .line 42
    return-object v0

    .line 43
    :cond_1
    iget-object v0, p0, Laco;->c:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v0, Ladgp;

    .line 46
    .line 47
    sget-object v1, Lacwf;->a:Lacwf;

    .line 48
    .line 49
    iget v2, p0, Laco;->a:I

    .line 50
    .line 51
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    if-nez v2, :cond_4

    .line 55
    .line 56
    iget-object p1, p0, Laco;->b:Ljava/lang/Object;

    .line 57
    .line 58
    new-instance v2, Ladg;

    .line 59
    .line 60
    move-object v5, p1

    .line 61
    check-cast v5, Ladl;

    .line 62
    .line 63
    invoke-direct {v2, v5, v0}, Ladg;-><init>(Ladl;Ladgp;)V

    .line 64
    .line 65
    .line 66
    iget-object v6, v5, Ladl;->b:Lactd;

    .line 67
    .line 68
    invoke-interface {v6}, Lactd;->get()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    check-cast v6, Landroid/hardware/camera2/CameraManager;

    .line 73
    .line 74
    iget-object v7, v5, Ladl;->i:Lzpm;

    .line 75
    .line 76
    invoke-virtual {v7}, Lzpm;->b()Landroid/os/Handler;

    .line 77
    .line 78
    .line 79
    move-result-object v7

    .line 80
    invoke-virtual {v6, v2, v7}, Landroid/hardware/camera2/CameraManager;->registerAvailabilityCallback(Landroid/hardware/camera2/CameraManager$AvailabilityCallback;Landroid/os/Handler;)V

    .line 81
    .line 82
    .line 83
    iget-object v5, v5, Ladl;->e:Ljava/lang/Object;

    .line 84
    .line 85
    monitor-enter v5

    .line 86
    :try_start_0
    check-cast p1, Ladl;

    .line 87
    .line 88
    iget-object p1, p1, Ladl;->f:Ljava/util/List;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 89
    .line 90
    monitor-exit v5

    .line 91
    if-eqz p1, :cond_2

    .line 92
    .line 93
    invoke-static {v0, p1}, Ladl;->h(Ladgp;Ljava/util/List;)V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_2
    iget-object p1, p0, Laco;->b:Ljava/lang/Object;

    .line 98
    .line 99
    check-cast p1, Ladl;

    .line 100
    .line 101
    invoke-virtual {p1}, Ladl;->d()Ljava/util/List;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    if-eqz p1, :cond_3

    .line 106
    .line 107
    invoke-static {v0, p1}, Ladl;->h(Ladgp;Ljava/util/List;)V

    .line 108
    .line 109
    .line 110
    :cond_3
    :goto_0
    new-instance p1, Lqm;

    .line 111
    .line 112
    const/4 v5, 0x5

    .line 113
    invoke-direct {p1, v6, v2, v5}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 114
    .line 115
    .line 116
    iput-object v3, p0, Laco;->c:Ljava/lang/Object;

    .line 117
    .line 118
    iput v4, p0, Laco;->a:I

    .line 119
    .line 120
    invoke-static {v0, p1, p0}, Ladzx;->A(Ladgp;Lacxh;Lacvx;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    if-eq p0, v1, :cond_9

    .line 125
    .line 126
    :cond_4
    sget-object v0, Lactx;->a:Lactx;

    .line 127
    .line 128
    return-object v0

    .line 129
    :catchall_0
    move-exception p0

    .line 130
    monitor-exit v5

    .line 131
    throw p0

    .line 132
    :cond_5
    iget-object v0, p0, Laco;->c:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast v0, Ladgp;

    .line 135
    .line 136
    sget-object v2, Lacwf;->a:Lacwf;

    .line 137
    .line 138
    iget v5, p0, Laco;->a:I

    .line 139
    .line 140
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    if-nez v5, :cond_7

    .line 144
    .line 145
    iget-object p1, p0, Laco;->b:Ljava/lang/Object;

    .line 146
    .line 147
    new-instance v5, Lada;

    .line 148
    .line 149
    move-object v6, p1

    .line 150
    check-cast v6, Ladb;

    .line 151
    .line 152
    invoke-direct {v5, v0, v6}, Lada;-><init>(Ladgp;Ladb;)V

    .line 153
    .line 154
    .line 155
    sget v7, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 156
    .line 157
    if-lt v7, v1, :cond_6

    .line 158
    .line 159
    iget-object v1, v6, Ladb;->b:Landroid/hardware/camera2/CameraManager;

    .line 160
    .line 161
    const-string v7, "access$getManager$p(...)"

    .line 162
    .line 163
    invoke-static {v1, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    iget-object v6, v6, Ladb;->h:Lzpm;

    .line 167
    .line 168
    invoke-virtual {v6}, Lzpm;->d()Ljava/util/concurrent/Executor;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    invoke-static {v1, v6, v5}, Lagq;->o(Landroid/hardware/camera2/CameraManager;Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraManager$AvailabilityCallback;)V

    .line 173
    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_6
    iget-object v1, v6, Ladb;->b:Landroid/hardware/camera2/CameraManager;

    .line 177
    .line 178
    iget-object v6, v6, Ladb;->h:Lzpm;

    .line 179
    .line 180
    invoke-virtual {v6}, Lzpm;->b()Landroid/os/Handler;

    .line 181
    .line 182
    .line 183
    move-result-object v6

    .line 184
    invoke-virtual {v1, v5, v6}, Landroid/hardware/camera2/CameraManager;->registerAvailabilityCallback(Landroid/hardware/camera2/CameraManager$AvailabilityCallback;Landroid/os/Handler;)V

    .line 185
    .line 186
    .line 187
    :goto_1
    new-instance v1, Lqm;

    .line 188
    .line 189
    const/4 v6, 0x4

    .line 190
    invoke-direct {v1, p1, v5, v6, v3}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 191
    .line 192
    .line 193
    iput-object v3, p0, Laco;->c:Ljava/lang/Object;

    .line 194
    .line 195
    iput v4, p0, Laco;->a:I

    .line 196
    .line 197
    invoke-static {v0, v1, p0}, Ladzx;->A(Ladgp;Lacxh;Lacvx;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    if-ne p0, v2, :cond_7

    .line 202
    .line 203
    move-object v0, v2

    .line 204
    goto :goto_3

    .line 205
    :cond_7
    sget-object v0, Lactx;->a:Lactx;

    .line 206
    .line 207
    goto :goto_3

    .line 208
    :cond_8
    iget-object v0, p0, Laco;->c:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast v0, Lahe;

    .line 211
    .line 212
    sget-object v1, Lacwf;->a:Lacwf;

    .line 213
    .line 214
    iget v5, p0, Laco;->a:I

    .line 215
    .line 216
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 217
    .line 218
    .line 219
    if-nez v5, :cond_a

    .line 220
    .line 221
    if-eqz v0, :cond_b

    .line 222
    .line 223
    const-string p1, "CXCP"

    .line 224
    .line 225
    invoke-static {p1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 226
    .line 227
    .line 228
    sget-wide v5, Luk;->b:J

    .line 229
    .line 230
    iput-object v3, p0, Laco;->c:Ljava/lang/Object;

    .line 231
    .line 232
    iput v4, p0, Laco;->a:I

    .line 233
    .line 234
    invoke-static {v0, v5, v6, p0}, Luj;->q(Lahe;JLacvx;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    if-ne p0, v1, :cond_a

    .line 239
    .line 240
    :cond_9
    move-object v0, v1

    .line 241
    goto :goto_3

    .line 242
    :cond_a
    const-string p0, "CXCP"

    .line 243
    .line 244
    invoke-static {p0, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 245
    .line 246
    .line 247
    :cond_b
    sget-object v0, Lactx;->a:Lactx;

    .line 248
    .line 249
    goto :goto_3

    .line 250
    :cond_c
    iget-object v0, p0, Laco;->c:Ljava/lang/Object;

    .line 251
    .line 252
    check-cast v0, Ladgp;

    .line 253
    .line 254
    sget-object v5, Lacwf;->a:Lacwf;

    .line 255
    .line 256
    iget v6, p0, Laco;->a:I

    .line 257
    .line 258
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 259
    .line 260
    .line 261
    if-nez v6, :cond_e

    .line 262
    .line 263
    new-instance p1, Lacn;

    .line 264
    .line 265
    invoke-direct {p1, v0}, Lacn;-><init>(Ladgp;)V

    .line 266
    .line 267
    .line 268
    iget-object v6, p0, Laco;->b:Ljava/lang/Object;

    .line 269
    .line 270
    check-cast v6, Lcsv;

    .line 271
    .line 272
    iget-object v7, v6, Lcsv;->d:Ljava/lang/Object;

    .line 273
    .line 274
    invoke-interface {v7}, Lactd;->get()Ljava/lang/Object;

    .line 275
    .line 276
    .line 277
    move-result-object v7

    .line 278
    check-cast v7, Landroid/hardware/camera2/CameraManager;

    .line 279
    .line 280
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 281
    .line 282
    if-lt v8, v1, :cond_d

    .line 283
    .line 284
    invoke-static {v7}, Lacyo;->c(Ljava/lang/Object;)V

    .line 285
    .line 286
    .line 287
    iget-object v1, v6, Lcsv;->b:Ljava/lang/Object;

    .line 288
    .line 289
    check-cast v1, Lzpm;

    .line 290
    .line 291
    invoke-virtual {v1}, Lzpm;->d()Ljava/util/concurrent/Executor;

    .line 292
    .line 293
    .line 294
    move-result-object v1

    .line 295
    invoke-static {v7, v1, p1}, Lagq;->o(Landroid/hardware/camera2/CameraManager;Ljava/util/concurrent/Executor;Landroid/hardware/camera2/CameraManager$AvailabilityCallback;)V

    .line 296
    .line 297
    .line 298
    goto :goto_2

    .line 299
    :cond_d
    iget-object v1, v6, Lcsv;->b:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v1, Lzpm;

    .line 302
    .line 303
    invoke-virtual {v1}, Lzpm;->b()Landroid/os/Handler;

    .line 304
    .line 305
    .line 306
    move-result-object v1

    .line 307
    invoke-virtual {v7, p1, v1}, Landroid/hardware/camera2/CameraManager;->registerAvailabilityCallback(Landroid/hardware/camera2/CameraManager$AvailabilityCallback;Landroid/os/Handler;)V

    .line 308
    .line 309
    .line 310
    :goto_2
    new-instance v1, Lqm;

    .line 311
    .line 312
    invoke-direct {v1, v7, p1, v2}, Lqm;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 313
    .line 314
    .line 315
    iput-object v3, p0, Laco;->c:Ljava/lang/Object;

    .line 316
    .line 317
    iput v4, p0, Laco;->a:I

    .line 318
    .line 319
    invoke-static {v0, v1, p0}, Ladzx;->A(Ladgp;Lacxh;Lacvx;)Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    if-ne p0, v5, :cond_e

    .line 324
    .line 325
    move-object v0, v5

    .line 326
    goto :goto_3

    .line 327
    :cond_e
    sget-object v0, Lactx;->a:Lactx;

    .line 328
    .line 329
    :cond_f
    :goto_3
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 2

    .line 1
    iget v0, p0, Laco;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_1

    .line 10
    .line 11
    iget-object p0, p0, Laco;->b:Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    if-eq v0, v1, :cond_0

    .line 15
    .line 16
    new-instance v0, Laco;

    .line 17
    .line 18
    check-cast p0, Ldlr;

    .line 19
    .line 20
    const/4 v1, 0x4

    .line 21
    invoke-direct {v0, p0, p2, v1}, Laco;-><init>(Ldlr;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    iput-object p1, v0, Laco;->c:Ljava/lang/Object;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance v0, Laco;

    .line 28
    .line 29
    check-cast p0, Ladl;

    .line 30
    .line 31
    invoke-direct {v0, p0, p2, v1}, Laco;-><init>(Ladl;Lacvx;I)V

    .line 32
    .line 33
    .line 34
    iput-object p1, v0, Laco;->c:Ljava/lang/Object;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    iget-object p0, p0, Laco;->b:Ljava/lang/Object;

    .line 38
    .line 39
    new-instance v0, Laco;

    .line 40
    .line 41
    check-cast p0, Ladb;

    .line 42
    .line 43
    invoke-direct {v0, p0, p2, v1}, Laco;-><init>(Ladb;Lacvx;I)V

    .line 44
    .line 45
    .line 46
    iput-object p1, v0, Laco;->c:Ljava/lang/Object;

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    iget-object p0, p0, Laco;->b:Ljava/lang/Object;

    .line 50
    .line 51
    new-instance v0, Laco;

    .line 52
    .line 53
    check-cast p0, Luj;

    .line 54
    .line 55
    invoke-direct {v0, p0, p2, v1}, Laco;-><init>(Luj;Lacvx;I)V

    .line 56
    .line 57
    .line 58
    iput-object p1, v0, Laco;->c:Ljava/lang/Object;

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_3
    iget-object p0, p0, Laco;->b:Ljava/lang/Object;

    .line 62
    .line 63
    new-instance v0, Laco;

    .line 64
    .line 65
    check-cast p0, Lcsv;

    .line 66
    .line 67
    const/4 v1, 0x0

    .line 68
    invoke-direct {v0, p0, p2, v1}, Laco;-><init>(Lcsv;Lacvx;I)V

    .line 69
    .line 70
    .line 71
    iput-object p1, v0, Laco;->c:Ljava/lang/Object;

    .line 72
    .line 73
    :goto_0
    return-object v0
.end method
