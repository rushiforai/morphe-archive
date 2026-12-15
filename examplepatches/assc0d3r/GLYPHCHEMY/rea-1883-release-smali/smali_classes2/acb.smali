.class public final Lacb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laez;


# instance fields
.field private final a:Lzb;

.field private final b:Laih;

.field private final c:Lzpm;

.field private final d:Lzpm;


# direct methods
.method public constructor <init>(Lzpm;Lzb;Laih;Lzpm;Ljz;)V
    .locals 1

    .line 1
    const-string v0, "threads"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "camera2MetadataProvider"

    .line 7
    .line 8
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "strictMode"

    .line 12
    .line 13
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lacb;->c:Lzpm;

    .line 20
    .line 21
    iput-object p2, p0, Lacb;->a:Lzb;

    .line 22
    .line 23
    iput-object p3, p0, Lacb;->b:Laih;

    .line 24
    .line 25
    iput-object p4, p0, Lacb;->d:Lzpm;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a(Laek;Ljava/util/Map;Laff;)Laey;
    .locals 12

    .line 1
    const-string v0, "cameraDevice"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "surfaces"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lacb;->a:Lzb;

    .line 12
    .line 13
    iget v1, v0, Lzb;->h:I

    .line 14
    .line 15
    const/4 v2, 0x2

    .line 16
    invoke-static {v1, v2}, Lrfl;->T(II)Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_9

    .line 21
    .line 22
    iget-object v6, v0, Lzb;->g:Ljava/util/Map;

    .line 23
    .line 24
    sget-object v1, Lael;->a:Laka;

    .line 25
    .line 26
    sget-object v1, Lael;->a:Laka;

    .line 27
    .line 28
    invoke-interface {v6, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    instance-of v2, v1, Ljava/lang/Integer;

    .line 33
    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    check-cast v1, Ljava/lang/Integer;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    const/4 v1, 0x0

    .line 40
    :goto_0
    if-eqz v1, :cond_8

    .line 41
    .line 42
    iget-object v2, v0, Lzb;->d:Ljava/util/List;

    .line 43
    .line 44
    invoke-virtual {v1}, Ljava/lang/Number;->intValue()I

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-nez v2, :cond_7

    .line 49
    .line 50
    iget-object v2, p0, Lacb;->d:Lzpm;

    .line 51
    .line 52
    invoke-interface {p1}, Laek;->c()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    invoke-virtual {v2, v3}, Lzpm;->f(Ljava/lang/String;)Lzk;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    invoke-interface {v2}, Lzk;->h()Ljava/util/Set;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 65
    .line 66
    .line 67
    move-result-object v7

    .line 68
    invoke-interface {v3, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 69
    .line 70
    .line 71
    move-result v4

    .line 72
    const-string v10, "CXCP"

    .line 73
    .line 74
    if-nez v4, :cond_1

    .line 75
    .line 76
    new-instance v4, Ljava/lang/StringBuilder;

    .line 77
    .line 78
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v4, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    const-string v5, " does not support extension mode "

    .line 85
    .line 86
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    const-string v5, ". Supported extensions are "

    .line 93
    .line 94
    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 98
    .line 99
    .line 100
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    invoke-static {v10, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 105
    .line 106
    .line 107
    :cond_1
    iget-object v3, v0, Lzb;->e:Lzs;

    .line 108
    .line 109
    const/4 v4, 0x1

    .line 110
    if-eqz v3, :cond_3

    .line 111
    .line 112
    invoke-interface {v2, v1}, Lzk;->i(I)Lacx;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    iget-object v1, v1, Lacx;->d:Lacth;

    .line 117
    .line 118
    invoke-interface {v1}, Lacth;->a()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v1

    .line 122
    check-cast v1, Ljava/lang/Boolean;

    .line 123
    .line 124
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 125
    .line 126
    .line 127
    move-result v1

    .line 128
    if-nez v1, :cond_2

    .line 129
    .line 130
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    const-string v1, " does not support Postview streams"

    .line 134
    .line 135
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    invoke-static {v10, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 144
    .line 145
    .line 146
    :cond_2
    iget-object v1, v3, Lzs;->a:Ljava/util/List;

    .line 147
    .line 148
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 149
    .line 150
    .line 151
    move-result v1

    .line 152
    if-eq v1, v4, :cond_3

    .line 153
    .line 154
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 155
    .line 156
    const-string p1, "Postview streams can only have one OutputStream.config object"

    .line 157
    .line 158
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    throw p0

    .line 162
    :cond_3
    iget-object v1, p0, Lacb;->b:Laih;

    .line 163
    .line 164
    invoke-static {v0, v1, p2}, Lagq;->n(Lzb;Laih;Ljava/util/Map;)Lafn;

    .line 165
    .line 166
    .line 167
    move-result-object p2

    .line 168
    iget-object v2, p2, Lafn;->a:Ljava/util/List;

    .line 169
    .line 170
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 171
    .line 172
    .line 173
    move-result v1

    .line 174
    if-nez v1, :cond_6

    .line 175
    .line 176
    iget-object v11, p2, Lafn;->b:Ljava/util/Map;

    .line 177
    .line 178
    invoke-interface {v11}, Ljava/util/Map;->isEmpty()Z

    .line 179
    .line 180
    .line 181
    move-result v1

    .line 182
    if-eqz v1, :cond_5

    .line 183
    .line 184
    new-instance v8, Lafj;

    .line 185
    .line 186
    invoke-direct {v8, p3}, Lafj;-><init>(Laff;)V

    .line 187
    .line 188
    .line 189
    iget-object p0, p0, Lacb;->c:Lzpm;

    .line 190
    .line 191
    new-instance v1, Lafi;

    .line 192
    .line 193
    new-instance v3, Lcms;

    .line 194
    .line 195
    invoke-virtual {p0}, Lzpm;->b()Landroid/os/Handler;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    invoke-direct {v3, p0, v4}, Lcms;-><init>(Landroid/os/Handler;I)V

    .line 200
    .line 201
    .line 202
    iget v5, v0, Lzb;->f:I

    .line 203
    .line 204
    iget-object v9, p2, Lafn;->d:Lach;

    .line 205
    .line 206
    move-object v4, p3

    .line 207
    invoke-direct/range {v1 .. v9}, Lafi;-><init>(Ljava/util/List;Ljava/util/concurrent/Executor;Laei;ILjava/util/Map;Ljava/lang/Integer;Lafj;Lach;)V

    .line 208
    .line 209
    .line 210
    invoke-interface {p1, v1}, Laek;->l(Lafi;)Z

    .line 211
    .line 212
    .line 213
    move-result p0

    .line 214
    if-nez p0, :cond_4

    .line 215
    .line 216
    const-string p0, "Failed to create ExtensionCaptureSession from "

    .line 217
    .line 218
    const-string p2, " for "

    .line 219
    .line 220
    const/16 p3, 0x21

    .line 221
    .line 222
    invoke-static {p3, v4, p1, p0, p2}, La;->cr(BLjava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object p0

    .line 226
    invoke-static {v10, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 227
    .line 228
    .line 229
    invoke-virtual {v4}, Laff;->h()V

    .line 230
    .line 231
    .line 232
    sget-object p0, Laew;->a:Laew;

    .line 233
    .line 234
    goto :goto_1

    .line 235
    :cond_4
    iget-object p0, p2, Lafn;->c:Ljava/util/Map;

    .line 236
    .line 237
    new-instance p1, Laex;

    .line 238
    .line 239
    invoke-direct {p1, v11, p0}, Laex;-><init>(Ljava/util/Map;Ljava/util/Map;)V

    .line 240
    .line 241
    .line 242
    move-object p0, p1

    .line 243
    goto :goto_1

    .line 244
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 245
    .line 246
    const-string p1, "Deferred output is not supported for Extensions"

    .line 247
    .line 248
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    throw p0

    .line 252
    :cond_6
    move-object v4, p3

    .line 253
    invoke-static {v0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    const-string p1, "Failed to create OutputConfigurations for "

    .line 261
    .line 262
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-static {v10, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 267
    .line 268
    .line 269
    invoke-virtual {v4}, Laff;->h()V

    .line 270
    .line 271
    .line 272
    sget-object p0, Laew;->a:Laew;

    .line 273
    .line 274
    :goto_1
    return-object p0

    .line 275
    :cond_7
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 276
    .line 277
    const-string p1, "Reprocessing is not supported for Extensions"

    .line 278
    .line 279
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    throw p0

    .line 283
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 284
    .line 285
    const-string p1, "The CameraPipeKeys.camera2ExtensionMode must be set in the sessionParameters of the CameraGraph.Config when creating an Extension CameraGraph."

    .line 286
    .line 287
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 288
    .line 289
    .line 290
    throw p0

    .line 291
    :cond_9
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 292
    .line 293
    invoke-static {v1}, Lze;->a(I)Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    move-result-object p1

    .line 297
    new-instance p2, Ljava/lang/StringBuilder;

    .line 298
    .line 299
    const-string p3, "Unsupported session mode: "

    .line 300
    .line 301
    invoke-direct {p2, p3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 302
    .line 303
    .line 304
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 305
    .line 306
    .line 307
    const-string p1, " for Extension CameraGraph"

    .line 308
    .line 309
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 310
    .line 311
    .line 312
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 313
    .line 314
    .line 315
    move-result-object p1

    .line 316
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    throw p0
.end method
