.class public final Laxn;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static d:Laxn;


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1171
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const-class v0, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;

    invoke-static {v0}, Lavv;->a(Ljava/lang/Class;)Lase;

    move-result-object v0

    check-cast v0, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;

    iput-object v0, p0, Laxn;->c:Ljava/lang/Object;

    const-class v0, Landroidx/camera/core/internal/compat/quirk/PreviewGreenTintQuirk;

    .line 1172
    invoke-static {v0}, Lavv;->a(Ljava/lang/Class;)Lase;

    move-result-object v0

    check-cast v0, Landroidx/camera/core/internal/compat/quirk/PreviewGreenTintQuirk;

    iput-object v0, p0, Laxn;->b:Ljava/lang/Object;

    const-class v0, Landroidx/camera/core/internal/compat/quirk/AbnormalStreamWhenHlg10WithStabilizationQuirk;

    .line 1173
    invoke-static {v0}, Lavv;->a(Ljava/lang/Class;)Lase;

    move-result-object v0

    check-cast v0, Landroidx/camera/core/internal/compat/quirk/AbnormalStreamWhenHlg10WithStabilizationQuirk;

    iput-object v0, p0, Laxn;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lactd;)V
    .locals 0

    .line 1151
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->c:Ljava/lang/Object;

    new-instance p1, Ljava/lang/Object;

    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->b:Ljava/lang/Object;

    new-instance p1, Ljava/util/LinkedHashMap;

    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    iput-object p1, p0, Laxn;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lafr;Labn;Lagy;)V
    .locals 1

    .line 1161
    const-string v0, "request"

    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "activeCamera"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->c:Ljava/lang/Object;

    iput-object p2, p0, Laxn;->a:Ljava/lang/Object;

    iput-object p3, p0, Laxn;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lagb;)V
    .locals 1

    .line 1144
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p0, p0, Laxn;->a:Ljava/lang/Object;

    iput-object p1, p0, Laxn;->c:Ljava/lang/Object;

    new-instance p1, Lsm;

    move-object v0, p0

    check-cast v0, Laxn;

    invoke-direct {p1, p0}, Lsm;-><init>(Laxn;)V

    invoke-static {p1}, Labua;->b(Labug;)Labug;

    move-result-object p1

    iput-object p1, p0, Laxn;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/location/LocationManager;)V
    .locals 1

    .line 1145
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ldj;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput-object v0, p0, Laxn;->c:Ljava/lang/Object;

    iput-object p1, p0, Laxn;->b:Ljava/lang/Object;

    iput-object p2, p0, Laxn;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/hardware/camera2/CameraDevice$CameraDeviceSetup;Ljava/lang/String;Laxn;)V
    .locals 1

    .line 1146
    const-string v0, "cameraId"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "cameraErrorListener"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->a:Ljava/lang/Object;

    iput-object p2, p0, Laxn;->b:Ljava/lang/Object;

    iput-object p3, p0, Laxn;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Laqd;Landroid/util/Size;)V
    .locals 2

    .line 1152
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->a:Ljava/lang/Object;

    invoke-interface {p1}, Laqd;->c()I

    .line 1153
    invoke-interface {p1}, Laqd;->b()I

    if-eqz p2, :cond_0

    .line 1154
    new-instance v0, Landroid/util/Rational;

    invoke-virtual {p2}, Landroid/util/Size;->getWidth()I

    move-result v1

    invoke-virtual {p2}, Landroid/util/Size;->getHeight()I

    move-result p2

    invoke-direct {v0, v1, p2}, Landroid/util/Rational;-><init>(II)V

    goto :goto_0

    :cond_0
    const/16 p2, 0x100

    .line 1155
    invoke-interface {p1, p2}, Laqd;->n(I)Ljava/util/List;

    move-result-object p2

    .line 1156
    invoke-interface {p2}, Ljava/util/List;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_1

    const/4 v0, 0x0

    goto :goto_0

    :cond_1
    new-instance v0, Latt;

    const/4 v1, 0x0

    invoke-direct {v0, v1}, Latt;-><init>(Z)V

    .line 1157
    invoke-static {p2, v0}, Ljava/util/Collections;->max(Ljava/util/Collection;Ljava/util/Comparator;)Ljava/lang/Object;

    move-result-object p2

    check-cast p2, Landroid/util/Size;

    .line 1158
    new-instance v0, Landroid/util/Rational;

    invoke-virtual {p2}, Landroid/util/Size;->getWidth()I

    move-result v1

    invoke-virtual {p2}, Landroid/util/Size;->getHeight()I

    move-result p2

    invoke-direct {v0, v1, p2}, Landroid/util/Rational;-><init>(II)V

    .line 1159
    :goto_0
    iput-object v0, p0, Laxn;->c:Ljava/lang/Object;

    new-instance p2, Lavr;

    move-object v1, v0

    check-cast v1, Landroid/util/Rational;

    .line 1160
    invoke-direct {p2, p1, v0}, Lavr;-><init>(Laqd;Landroid/util/Rational;)V

    iput-object p2, p0, Laxn;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Laxm;Laxo;)V
    .locals 0

    .line 1147
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->a:Ljava/lang/Object;

    iput-object p2, p0, Laxn;->b:Ljava/lang/Object;

    const/4 p1, 0x0

    iput-object p1, p0, Laxn;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcbd;Lcbd;)V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    const-string v3, "start"

    .line 8
    .line 9
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "end"

    .line 13
    .line 14
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object v1, v0, Laxn;->c:Ljava/lang/Object;

    .line 21
    .line 22
    iput-object v2, v0, Laxn;->b:Ljava/lang/Object;

    .line 23
    .line 24
    const-string v3, "p1"

    .line 25
    .line 26
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    const-string v3, "p2"

    .line 30
    .line 31
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    new-instance v3, Lbop;

    .line 35
    .line 36
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 37
    .line 38
    .line 39
    move-object v4, v1

    .line 40
    check-cast v4, Lcbd;

    .line 41
    .line 42
    invoke-static {v3, v1}, Lbop;->j(Lbop;Lcbd;)Lcba;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    new-instance v3, Lbop;

    .line 47
    .line 48
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 49
    .line 50
    .line 51
    move-object v4, v2

    .line 52
    check-cast v4, Lcbd;

    .line 53
    .line 54
    invoke-static {v3, v2}, Lbop;->j(Lbop;Lcbd;)Lcba;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    iget-object v3, v1, Lcba;->b:Ljava/util/List;

    .line 59
    .line 60
    iget-object v4, v2, Lcba;->b:Ljava/util/List;

    .line 61
    .line 62
    sget-object v5, Lcay;->a:Ljava/util/List;

    .line 63
    .line 64
    const-string v5, "features1"

    .line 65
    .line 66
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    const-string v6, "features2"

    .line 70
    .line 71
    invoke-static {v4, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    new-instance v7, Lacvd;

    .line 75
    .line 76
    const/16 v8, 0xa

    .line 77
    .line 78
    invoke-direct {v7, v8}, Lacvd;-><init>(I)V

    .line 79
    .line 80
    .line 81
    move-object v9, v3

    .line 82
    check-cast v9, Lacvd;

    .line 83
    .line 84
    iget v9, v9, Lacvd;->b:I

    .line 85
    .line 86
    const/4 v10, 0x0

    .line 87
    move v11, v10

    .line 88
    :goto_0
    if-ge v11, v9, :cond_1

    .line 89
    .line 90
    invoke-interface {v3, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object v12

    .line 94
    check-cast v12, Lcbb;

    .line 95
    .line 96
    iget-object v12, v12, Lcbb;->b:Lcax;

    .line 97
    .line 98
    instance-of v12, v12, Lcav;

    .line 99
    .line 100
    if-eqz v12, :cond_0

    .line 101
    .line 102
    invoke-interface {v3, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v12

    .line 106
    invoke-interface {v7, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    :cond_0
    add-int/lit8 v11, v11, 0x1

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_1
    invoke-virtual {v7}, Lacvd;->f()Ljava/util/List;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    new-instance v7, Lacvd;

    .line 117
    .line 118
    invoke-direct {v7, v8}, Lacvd;-><init>(I)V

    .line 119
    .line 120
    .line 121
    move-object v9, v4

    .line 122
    check-cast v9, Lacvd;

    .line 123
    .line 124
    iget v9, v9, Lacvd;->b:I

    .line 125
    .line 126
    move v11, v10

    .line 127
    :goto_1
    if-ge v11, v9, :cond_3

    .line 128
    .line 129
    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v12

    .line 133
    check-cast v12, Lcbb;

    .line 134
    .line 135
    iget-object v12, v12, Lcbb;->b:Lcax;

    .line 136
    .line 137
    instance-of v12, v12, Lcav;

    .line 138
    .line 139
    if-eqz v12, :cond_2

    .line 140
    .line 141
    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v12

    .line 145
    invoke-interface {v7, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    :cond_2
    add-int/lit8 v11, v11, 0x1

    .line 149
    .line 150
    goto :goto_1

    .line 151
    :cond_3
    invoke-virtual {v7}, Lacvd;->f()Ljava/util/List;

    .line 152
    .line 153
    .line 154
    move-result-object v4

    .line 155
    invoke-static {v3, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    invoke-static {v4, v6}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 159
    .line 160
    .line 161
    new-instance v5, Lacvd;

    .line 162
    .line 163
    invoke-direct {v5, v8}, Lacvd;-><init>(I)V

    .line 164
    .line 165
    .line 166
    check-cast v3, Lacvd;

    .line 167
    .line 168
    invoke-virtual {v3, v10}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 169
    .line 170
    .line 171
    move-result-object v3

    .line 172
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 173
    .line 174
    .line 175
    move-result v6

    .line 176
    const-string v7, "f2"

    .line 177
    .line 178
    const-string v9, "f1"

    .line 179
    .line 180
    if-eqz v6, :cond_7

    .line 181
    .line 182
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object v6

    .line 186
    check-cast v6, Lcbb;

    .line 187
    .line 188
    move-object v11, v4

    .line 189
    check-cast v11, Lacvd;

    .line 190
    .line 191
    invoke-virtual {v11, v10}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 192
    .line 193
    .line 194
    move-result-object v11

    .line 195
    :goto_3
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 196
    .line 197
    .line 198
    move-result v12

    .line 199
    if-eqz v12, :cond_6

    .line 200
    .line 201
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 202
    .line 203
    .line 204
    move-result-object v12

    .line 205
    check-cast v12, Lcbb;

    .line 206
    .line 207
    iget-object v13, v6, Lcbb;->b:Lcax;

    .line 208
    .line 209
    iget-object v14, v12, Lcbb;->b:Lcax;

    .line 210
    .line 211
    invoke-static {v13, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 212
    .line 213
    .line 214
    invoke-static {v14, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    instance-of v15, v13, Lcav;

    .line 218
    .line 219
    const v16, 0x7f7fffff    # Float.MAX_VALUE

    .line 220
    .line 221
    .line 222
    if-eqz v15, :cond_4

    .line 223
    .line 224
    instance-of v15, v14, Lcav;

    .line 225
    .line 226
    if-eqz v15, :cond_4

    .line 227
    .line 228
    move-object v15, v13

    .line 229
    check-cast v15, Lcav;

    .line 230
    .line 231
    iget-boolean v15, v15, Lcav;->a:Z

    .line 232
    .line 233
    move-object v8, v14

    .line 234
    check-cast v8, Lcav;

    .line 235
    .line 236
    iget-boolean v8, v8, Lcav;->a:Z

    .line 237
    .line 238
    if-eq v15, v8, :cond_4

    .line 239
    .line 240
    move/from16 p2, v10

    .line 241
    .line 242
    move-object v8, v11

    .line 243
    move/from16 v13, v16

    .line 244
    .line 245
    goto :goto_4

    .line 246
    :cond_4
    move/from16 p2, v10

    .line 247
    .line 248
    move-object v8, v11

    .line 249
    invoke-static {v13}, Lcay;->a(Lcax;)J

    .line 250
    .line 251
    .line 252
    move-result-wide v10

    .line 253
    invoke-static {v14}, Lcay;->a(Lcax;)J

    .line 254
    .line 255
    .line 256
    move-result-wide v13

    .line 257
    invoke-static {v10, v11, v13, v14}, Lboq;->x(JJ)J

    .line 258
    .line 259
    .line 260
    move-result-wide v10

    .line 261
    invoke-static {v10, v11}, Lboq;->t(J)F

    .line 262
    .line 263
    .line 264
    move-result v13

    .line 265
    invoke-static {v10, v11}, Lboq;->t(J)F

    .line 266
    .line 267
    .line 268
    move-result v14

    .line 269
    mul-float/2addr v13, v14

    .line 270
    invoke-static {v10, v11}, Lboq;->u(J)F

    .line 271
    .line 272
    .line 273
    move-result v14

    .line 274
    invoke-static {v10, v11}, Lboq;->u(J)F

    .line 275
    .line 276
    .line 277
    move-result v10

    .line 278
    mul-float/2addr v14, v10

    .line 279
    add-float/2addr v13, v14

    .line 280
    :goto_4
    cmpg-float v10, v13, v16

    .line 281
    .line 282
    if-eqz v10, :cond_5

    .line 283
    .line 284
    new-instance v10, Lcat;

    .line 285
    .line 286
    invoke-direct {v10, v13, v6, v12}, Lcat;-><init>(FLcbb;Lcbb;)V

    .line 287
    .line 288
    .line 289
    invoke-interface {v5, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 290
    .line 291
    .line 292
    :cond_5
    move/from16 v10, p2

    .line 293
    .line 294
    move-object v11, v8

    .line 295
    goto :goto_3

    .line 296
    :cond_6
    goto :goto_2

    .line 297
    :cond_7
    move/from16 p2, v10

    .line 298
    .line 299
    invoke-virtual {v5}, Lacvd;->f()Ljava/util/List;

    .line 300
    .line 301
    .line 302
    move-result-object v3

    .line 303
    new-instance v4, Lagm;

    .line 304
    .line 305
    const/16 v5, 0x9

    .line 306
    .line 307
    invoke-direct {v4, v5}, Lagm;-><init>(I)V

    .line 308
    .line 309
    .line 310
    invoke-static {v3, v4}, Lzws;->ba(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    .line 311
    .line 312
    .line 313
    move-result-object v3

    .line 314
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 315
    .line 316
    .line 317
    move-result v4

    .line 318
    const/4 v5, 0x2

    .line 319
    const/4 v10, 0x1

    .line 320
    const/high16 v11, 0x3f800000    # 1.0f

    .line 321
    .line 322
    if-eqz v4, :cond_8

    .line 323
    .line 324
    sget-object v3, Lcay;->a:Ljava/util/List;

    .line 325
    .line 326
    goto :goto_5

    .line 327
    :cond_8
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 328
    .line 329
    .line 330
    move-result v4

    .line 331
    if-ne v4, v10, :cond_9

    .line 332
    .line 333
    invoke-static {v3}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 334
    .line 335
    .line 336
    move-result-object v3

    .line 337
    check-cast v3, Lcat;

    .line 338
    .line 339
    iget-object v4, v3, Lcat;->b:Lcbb;

    .line 340
    .line 341
    iget v4, v4, Lcbb;->a:F

    .line 342
    .line 343
    iget-object v3, v3, Lcat;->c:Lcbb;

    .line 344
    .line 345
    iget v3, v3, Lcbb;->a:F

    .line 346
    .line 347
    new-array v7, v5, [Lactk;

    .line 348
    .line 349
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 350
    .line 351
    .line 352
    move-result-object v9

    .line 353
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 354
    .line 355
    .line 356
    move-result-object v12

    .line 357
    new-instance v13, Lactk;

    .line 358
    .line 359
    invoke-direct {v13, v9, v12}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 360
    .line 361
    .line 362
    aput-object v13, v7, p2

    .line 363
    .line 364
    const/high16 v9, 0x3f000000    # 0.5f

    .line 365
    .line 366
    add-float/2addr v4, v9

    .line 367
    rem-float/2addr v4, v11

    .line 368
    add-float/2addr v3, v9

    .line 369
    rem-float/2addr v3, v11

    .line 370
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 371
    .line 372
    .line 373
    move-result-object v4

    .line 374
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 375
    .line 376
    .line 377
    move-result-object v3

    .line 378
    new-instance v9, Lactk;

    .line 379
    .line 380
    invoke-direct {v9, v4, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 381
    .line 382
    .line 383
    aput-object v9, v7, v10

    .line 384
    .line 385
    invoke-static {v7}, Lzws;->al([Ljava/lang/Object;)Ljava/util/List;

    .line 386
    .line 387
    .line 388
    move-result-object v3

    .line 389
    :goto_5
    move/from16 v16, v5

    .line 390
    .line 391
    move/from16 v19, v11

    .line 392
    .line 393
    const/16 v17, -0x1

    .line 394
    .line 395
    const v18, 0x38d1b717    # 1.0E-4f

    .line 396
    .line 397
    .line 398
    goto/16 :goto_9

    .line 399
    .line 400
    :cond_9
    new-instance v4, Ljava/util/ArrayList;

    .line 401
    .line 402
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 403
    .line 404
    .line 405
    new-instance v12, Ljava/util/LinkedHashSet;

    .line 406
    .line 407
    invoke-direct {v12}, Ljava/util/LinkedHashSet;-><init>()V

    .line 408
    .line 409
    .line 410
    new-instance v13, Ljava/util/LinkedHashSet;

    .line 411
    .line 412
    invoke-direct {v13}, Ljava/util/LinkedHashSet;-><init>()V

    .line 413
    .line 414
    .line 415
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 416
    .line 417
    .line 418
    move-result-object v3

    .line 419
    :goto_6
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 420
    .line 421
    .line 422
    move-result v14

    .line 423
    if-eqz v14, :cond_f

    .line 424
    .line 425
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 426
    .line 427
    .line 428
    move-result-object v14

    .line 429
    check-cast v14, Lcat;

    .line 430
    .line 431
    iget-object v15, v14, Lcat;->b:Lcbb;

    .line 432
    .line 433
    iget-object v14, v14, Lcat;->c:Lcbb;

    .line 434
    .line 435
    invoke-static {v15, v9}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    invoke-static {v14, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 439
    .line 440
    .line 441
    invoke-interface {v12, v15}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 442
    .line 443
    .line 444
    move-result v16

    .line 445
    if-nez v16, :cond_d

    .line 446
    .line 447
    invoke-interface {v13, v14}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 448
    .line 449
    .line 450
    move-result v16

    .line 451
    if-nez v16, :cond_d

    .line 452
    .line 453
    move/from16 v16, v5

    .line 454
    .line 455
    iget v5, v15, Lcbb;->a:F

    .line 456
    .line 457
    invoke-static {v5}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 458
    .line 459
    .line 460
    move-result-object v5

    .line 461
    const/16 v17, -0x1

    .line 462
    .line 463
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 464
    .line 465
    .line 466
    move-result v6

    .line 467
    const v18, 0x38d1b717    # 1.0E-4f

    .line 468
    .line 469
    .line 470
    new-instance v8, Lxr;

    .line 471
    .line 472
    move/from16 v19, v11

    .line 473
    .line 474
    const/4 v11, 0x3

    .line 475
    invoke-direct {v8, v5, v11}, Lxr;-><init>(Ljava/lang/Object;I)V

    .line 476
    .line 477
    .line 478
    invoke-static {v4, v6, v8}, Lzws;->at(Ljava/util/List;ILacxs;)I

    .line 479
    .line 480
    .line 481
    move-result v5

    .line 482
    if-gez v5, :cond_c

    .line 483
    .line 484
    neg-int v5, v5

    .line 485
    add-int/lit8 v5, v5, -0x1

    .line 486
    .line 487
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 488
    .line 489
    .line 490
    move-result v6

    .line 491
    if-lez v6, :cond_a

    .line 492
    .line 493
    add-int v8, v5, v6

    .line 494
    .line 495
    add-int/lit8 v8, v8, -0x1

    .line 496
    .line 497
    rem-int/2addr v8, v6

    .line 498
    invoke-interface {v4, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 499
    .line 500
    .line 501
    move-result-object v8

    .line 502
    check-cast v8, Lactk;

    .line 503
    .line 504
    iget-object v11, v8, Lactk;->a:Ljava/lang/Object;

    .line 505
    .line 506
    check-cast v11, Ljava/lang/Number;

    .line 507
    .line 508
    invoke-virtual {v11}, Ljava/lang/Number;->floatValue()F

    .line 509
    .line 510
    .line 511
    move-result v11

    .line 512
    iget-object v8, v8, Lactk;->b:Ljava/lang/Object;

    .line 513
    .line 514
    check-cast v8, Ljava/lang/Number;

    .line 515
    .line 516
    invoke-virtual {v8}, Ljava/lang/Number;->floatValue()F

    .line 517
    .line 518
    .line 519
    move-result v8

    .line 520
    rem-int v10, v5, v6

    .line 521
    .line 522
    invoke-interface {v4, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 523
    .line 524
    .line 525
    move-result-object v10

    .line 526
    check-cast v10, Lactk;

    .line 527
    .line 528
    move-object/from16 v21, v3

    .line 529
    .line 530
    iget-object v3, v10, Lactk;->a:Ljava/lang/Object;

    .line 531
    .line 532
    check-cast v3, Ljava/lang/Number;

    .line 533
    .line 534
    invoke-virtual {v3}, Ljava/lang/Number;->floatValue()F

    .line 535
    .line 536
    .line 537
    move-result v3

    .line 538
    iget-object v10, v10, Lactk;->b:Ljava/lang/Object;

    .line 539
    .line 540
    check-cast v10, Ljava/lang/Number;

    .line 541
    .line 542
    invoke-virtual {v10}, Ljava/lang/Number;->floatValue()F

    .line 543
    .line 544
    .line 545
    move-result v10

    .line 546
    move-object/from16 v22, v7

    .line 547
    .line 548
    iget v7, v15, Lcbb;->a:F

    .line 549
    .line 550
    invoke-static {v7, v11}, Lbrq;->k(FF)F

    .line 551
    .line 552
    .line 553
    move-result v7

    .line 554
    cmpg-float v7, v7, v18

    .line 555
    .line 556
    if-ltz v7, :cond_e

    .line 557
    .line 558
    iget v7, v15, Lcbb;->a:F

    .line 559
    .line 560
    invoke-static {v7, v3}, Lbrq;->k(FF)F

    .line 561
    .line 562
    .line 563
    move-result v3

    .line 564
    cmpg-float v3, v3, v18

    .line 565
    .line 566
    if-ltz v3, :cond_e

    .line 567
    .line 568
    iget v3, v14, Lcbb;->a:F

    .line 569
    .line 570
    invoke-static {v3, v8}, Lbrq;->k(FF)F

    .line 571
    .line 572
    .line 573
    move-result v3

    .line 574
    cmpg-float v3, v3, v18

    .line 575
    .line 576
    if-ltz v3, :cond_e

    .line 577
    .line 578
    iget v3, v14, Lcbb;->a:F

    .line 579
    .line 580
    invoke-static {v3, v10}, Lbrq;->k(FF)F

    .line 581
    .line 582
    .line 583
    move-result v3

    .line 584
    cmpg-float v3, v3, v18

    .line 585
    .line 586
    if-ltz v3, :cond_e

    .line 587
    .line 588
    const/4 v3, 0x1

    .line 589
    if-le v6, v3, :cond_b

    .line 590
    .line 591
    iget v3, v14, Lcbb;->a:F

    .line 592
    .line 593
    invoke-static {v3, v8, v10}, Lbrq;->m(FFF)Z

    .line 594
    .line 595
    .line 596
    move-result v3

    .line 597
    if-eqz v3, :cond_e

    .line 598
    .line 599
    goto :goto_7

    .line 600
    :cond_a
    move-object/from16 v21, v3

    .line 601
    .line 602
    move-object/from16 v22, v7

    .line 603
    .line 604
    :cond_b
    :goto_7
    iget v3, v15, Lcbb;->a:F

    .line 605
    .line 606
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 607
    .line 608
    .line 609
    move-result-object v3

    .line 610
    iget v6, v14, Lcbb;->a:F

    .line 611
    .line 612
    invoke-static {v6}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 613
    .line 614
    .line 615
    move-result-object v6

    .line 616
    new-instance v7, Lactk;

    .line 617
    .line 618
    invoke-direct {v7, v3, v6}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 619
    .line 620
    .line 621
    invoke-interface {v4, v5, v7}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 622
    .line 623
    .line 624
    invoke-interface {v12, v15}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 625
    .line 626
    .line 627
    invoke-interface {v13, v14}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 628
    .line 629
    .line 630
    goto :goto_8

    .line 631
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 632
    .line 633
    const-string v1, "There can\'t be two features with the same progress"

    .line 634
    .line 635
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 636
    .line 637
    .line 638
    throw v0

    .line 639
    :cond_d
    move-object/from16 v21, v3

    .line 640
    .line 641
    move/from16 v16, v5

    .line 642
    .line 643
    move-object/from16 v22, v7

    .line 644
    .line 645
    move/from16 v19, v11

    .line 646
    .line 647
    :cond_e
    :goto_8
    move/from16 v5, v16

    .line 648
    .line 649
    move/from16 v11, v19

    .line 650
    .line 651
    move-object/from16 v3, v21

    .line 652
    .line 653
    move-object/from16 v7, v22

    .line 654
    .line 655
    goto/16 :goto_6

    .line 656
    .line 657
    :cond_f
    move/from16 v16, v5

    .line 658
    .line 659
    move/from16 v19, v11

    .line 660
    .line 661
    const/16 v17, -0x1

    .line 662
    .line 663
    const v18, 0x38d1b717    # 1.0E-4f

    .line 664
    .line 665
    .line 666
    move-object v3, v4

    .line 667
    :goto_9
    new-instance v4, Lcau;

    .line 668
    .line 669
    move/from16 v5, p2

    .line 670
    .line 671
    new-array v6, v5, [Lactk;

    .line 672
    .line 673
    invoke-interface {v3, v6}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 674
    .line 675
    .line 676
    move-result-object v3

    .line 677
    check-cast v3, [Lactk;

    .line 678
    .line 679
    array-length v5, v3

    .line 680
    invoke-static {v3, v5}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 681
    .line 682
    .line 683
    move-result-object v3

    .line 684
    check-cast v3, [Lactk;

    .line 685
    .line 686
    invoke-direct {v4, v3}, Lcau;-><init>([Lactk;)V

    .line 687
    .line 688
    .line 689
    const/4 v3, 0x0

    .line 690
    invoke-virtual {v4, v3}, Lcau;->a(F)F

    .line 691
    .line 692
    .line 693
    move-result v5

    .line 694
    cmpg-float v6, v5, v3

    .line 695
    .line 696
    if-ltz v6, :cond_1f

    .line 697
    .line 698
    cmpg-float v6, v5, v19

    .line 699
    .line 700
    if-gtz v6, :cond_1f

    .line 701
    .line 702
    cmpg-float v6, v5, v18

    .line 703
    .line 704
    if-gez v6, :cond_10

    .line 705
    .line 706
    const/16 v20, 0x1

    .line 707
    .line 708
    goto/16 :goto_f

    .line 709
    .line 710
    :cond_10
    iget-object v6, v2, Lcba;->a:Ljava/util/List;

    .line 711
    .line 712
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 713
    .line 714
    .line 715
    move-result-object v6

    .line 716
    const/4 v7, 0x0

    .line 717
    :goto_a
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 718
    .line 719
    .line 720
    move-result v8

    .line 721
    if-eqz v8, :cond_12

    .line 722
    .line 723
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 724
    .line 725
    .line 726
    move-result-object v8

    .line 727
    check-cast v8, Lcaz;

    .line 728
    .line 729
    iget v9, v8, Lcaz;->b:F

    .line 730
    .line 731
    iget v8, v8, Lcaz;->c:F

    .line 732
    .line 733
    cmpg-float v8, v5, v8

    .line 734
    .line 735
    if-gtz v8, :cond_11

    .line 736
    .line 737
    cmpg-float v8, v9, v5

    .line 738
    .line 739
    if-lez v8, :cond_13

    .line 740
    .line 741
    :cond_11
    add-int/lit8 v7, v7, 0x1

    .line 742
    .line 743
    goto :goto_a

    .line 744
    :cond_12
    move/from16 v7, v17

    .line 745
    .line 746
    :cond_13
    iget-object v6, v2, Lcba;->a:Ljava/util/List;

    .line 747
    .line 748
    invoke-interface {v6, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 749
    .line 750
    .line 751
    move-result-object v6

    .line 752
    check-cast v6, Lcaz;

    .line 753
    .line 754
    invoke-virtual {v6, v5}, Lcaz;->a(F)Lactk;

    .line 755
    .line 756
    .line 757
    move-result-object v6

    .line 758
    iget-object v8, v6, Lactk;->a:Ljava/lang/Object;

    .line 759
    .line 760
    check-cast v8, Lcaz;

    .line 761
    .line 762
    iget-object v6, v6, Lactk;->b:Ljava/lang/Object;

    .line 763
    .line 764
    check-cast v6, Lcaz;

    .line 765
    .line 766
    const/4 v9, 0x1

    .line 767
    new-array v10, v9, [Lcas;

    .line 768
    .line 769
    iget-object v6, v6, Lcaz;->a:Lcas;

    .line 770
    .line 771
    const/4 v9, 0x0

    .line 772
    aput-object v6, v10, v9

    .line 773
    .line 774
    invoke-static {v10}, Lzws;->ao([Ljava/lang/Object;)Ljava/util/List;

    .line 775
    .line 776
    .line 777
    move-result-object v6

    .line 778
    iget-object v9, v2, Lcba;->a:Ljava/util/List;

    .line 779
    .line 780
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 781
    .line 782
    .line 783
    move-result v9

    .line 784
    const/4 v10, 0x1

    .line 785
    :goto_b
    if-ge v10, v9, :cond_14

    .line 786
    .line 787
    iget-object v11, v2, Lcba;->a:Ljava/util/List;

    .line 788
    .line 789
    add-int v12, v10, v7

    .line 790
    .line 791
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 792
    .line 793
    .line 794
    move-result v13

    .line 795
    rem-int/2addr v12, v13

    .line 796
    invoke-interface {v11, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 797
    .line 798
    .line 799
    move-result-object v11

    .line 800
    check-cast v11, Lcaz;

    .line 801
    .line 802
    iget-object v11, v11, Lcaz;->a:Lcas;

    .line 803
    .line 804
    invoke-interface {v6, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 805
    .line 806
    .line 807
    add-int/lit8 v10, v10, 0x1

    .line 808
    .line 809
    goto :goto_b

    .line 810
    :cond_14
    iget-object v8, v8, Lcaz;->a:Lcas;

    .line 811
    .line 812
    invoke-interface {v6, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 813
    .line 814
    .line 815
    new-instance v8, Lazt;

    .line 816
    .line 817
    iget-object v9, v2, Lcba;->a:Ljava/util/List;

    .line 818
    .line 819
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 820
    .line 821
    .line 822
    move-result v9

    .line 823
    add-int/lit8 v9, v9, 0x2

    .line 824
    .line 825
    invoke-direct {v8, v9}, Lazt;-><init>(I)V

    .line 826
    .line 827
    .line 828
    iget-object v9, v2, Lcba;->a:Ljava/util/List;

    .line 829
    .line 830
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 831
    .line 832
    .line 833
    move-result v9

    .line 834
    add-int/lit8 v9, v9, 0x2

    .line 835
    .line 836
    const/4 v10, 0x0

    .line 837
    :goto_c
    if-ge v10, v9, :cond_17

    .line 838
    .line 839
    if-nez v10, :cond_15

    .line 840
    .line 841
    move v11, v3

    .line 842
    goto :goto_d

    .line 843
    :cond_15
    iget-object v11, v2, Lcba;->a:Ljava/util/List;

    .line 844
    .line 845
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 846
    .line 847
    .line 848
    move-result v11

    .line 849
    const/16 v20, 0x1

    .line 850
    .line 851
    add-int/lit8 v11, v11, 0x1

    .line 852
    .line 853
    if-ne v10, v11, :cond_16

    .line 854
    .line 855
    move/from16 v11, v19

    .line 856
    .line 857
    goto :goto_d

    .line 858
    :cond_16
    add-int v11, v7, v10

    .line 859
    .line 860
    add-int/lit8 v11, v11, -0x1

    .line 861
    .line 862
    iget-object v12, v2, Lcba;->a:Ljava/util/List;

    .line 863
    .line 864
    invoke-interface {v12}, Ljava/util/List;->size()I

    .line 865
    .line 866
    .line 867
    move-result v12

    .line 868
    rem-int/2addr v11, v12

    .line 869
    iget-object v12, v2, Lcba;->a:Ljava/util/List;

    .line 870
    .line 871
    invoke-interface {v12, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 872
    .line 873
    .line 874
    move-result-object v11

    .line 875
    check-cast v11, Lcaz;

    .line 876
    .line 877
    iget v11, v11, Lcaz;->c:F

    .line 878
    .line 879
    sub-float/2addr v11, v5

    .line 880
    sget v12, Lcbf;->a:F

    .line 881
    .line 882
    rem-float v11, v11, v19

    .line 883
    .line 884
    add-float v11, v11, v19

    .line 885
    .line 886
    rem-float v11, v11, v19

    .line 887
    .line 888
    :goto_d
    invoke-virtual {v8, v11}, Lazt;->c(F)V

    .line 889
    .line 890
    .line 891
    add-int/lit8 v10, v10, 0x1

    .line 892
    .line 893
    goto :goto_c

    .line 894
    :cond_17
    const/16 v20, 0x1

    .line 895
    .line 896
    new-instance v3, Lacvd;

    .line 897
    .line 898
    const/16 v7, 0xa

    .line 899
    .line 900
    invoke-direct {v3, v7}, Lacvd;-><init>(I)V

    .line 901
    .line 902
    .line 903
    iget-object v7, v2, Lcba;->b:Ljava/util/List;

    .line 904
    .line 905
    check-cast v7, Lacvd;

    .line 906
    .line 907
    iget v7, v7, Lacvd;->b:I

    .line 908
    .line 909
    const/4 v9, 0x0

    .line 910
    :goto_e
    if-ge v9, v7, :cond_18

    .line 911
    .line 912
    new-instance v10, Lcbb;

    .line 913
    .line 914
    iget-object v11, v2, Lcba;->b:Ljava/util/List;

    .line 915
    .line 916
    invoke-interface {v11, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 917
    .line 918
    .line 919
    move-result-object v11

    .line 920
    check-cast v11, Lcbb;

    .line 921
    .line 922
    iget v11, v11, Lcbb;->a:F

    .line 923
    .line 924
    sub-float/2addr v11, v5

    .line 925
    sget v12, Lcbf;->a:F

    .line 926
    .line 927
    iget-object v12, v2, Lcba;->b:Ljava/util/List;

    .line 928
    .line 929
    invoke-interface {v12, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 930
    .line 931
    .line 932
    move-result-object v12

    .line 933
    check-cast v12, Lcbb;

    .line 934
    .line 935
    iget-object v12, v12, Lcbb;->b:Lcax;

    .line 936
    .line 937
    rem-float v11, v11, v19

    .line 938
    .line 939
    add-float v11, v11, v19

    .line 940
    .line 941
    rem-float v11, v11, v19

    .line 942
    .line 943
    invoke-direct {v10, v11, v12}, Lcbb;-><init>(FLcax;)V

    .line 944
    .line 945
    .line 946
    invoke-interface {v3, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 947
    .line 948
    .line 949
    add-int/lit8 v9, v9, 0x1

    .line 950
    .line 951
    goto :goto_e

    .line 952
    :cond_18
    invoke-virtual {v3}, Lacvd;->f()Ljava/util/List;

    .line 953
    .line 954
    .line 955
    move-result-object v3

    .line 956
    new-instance v7, Lcba;

    .line 957
    .line 958
    iget-object v2, v2, Lcba;->c:Lbop;

    .line 959
    .line 960
    invoke-direct {v7, v2, v3, v6, v8}, Lcba;-><init>(Lbop;Ljava/util/List;Ljava/util/List;Lazt;)V

    .line 961
    .line 962
    .line 963
    move-object v2, v7

    .line 964
    :goto_f
    new-instance v3, Ljava/util/ArrayList;

    .line 965
    .line 966
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 967
    .line 968
    .line 969
    const/4 v9, 0x0

    .line 970
    invoke-static {v1, v9}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 971
    .line 972
    .line 973
    move-result-object v6

    .line 974
    check-cast v6, Lcaz;

    .line 975
    .line 976
    invoke-static {v2, v9}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 977
    .line 978
    .line 979
    move-result-object v7

    .line 980
    check-cast v7, Lcaz;

    .line 981
    .line 982
    move/from16 v8, v20

    .line 983
    .line 984
    move v10, v8

    .line 985
    :goto_10
    if-eqz v6, :cond_1d

    .line 986
    .line 987
    if-eqz v7, :cond_1e

    .line 988
    .line 989
    invoke-virtual {v1}, Lactz;->a()I

    .line 990
    .line 991
    .line 992
    move-result v9

    .line 993
    if-ne v10, v9, :cond_19

    .line 994
    .line 995
    move/from16 v9, v19

    .line 996
    .line 997
    goto :goto_11

    .line 998
    :cond_19
    iget v9, v6, Lcaz;->c:F

    .line 999
    .line 1000
    :goto_11
    invoke-virtual {v2}, Lactz;->a()I

    .line 1001
    .line 1002
    .line 1003
    move-result v11

    .line 1004
    if-ne v8, v11, :cond_1a

    .line 1005
    .line 1006
    move/from16 v11, v19

    .line 1007
    .line 1008
    goto :goto_12

    .line 1009
    :cond_1a
    iget v11, v7, Lcaz;->c:F

    .line 1010
    .line 1011
    add-float/2addr v11, v5

    .line 1012
    sget v12, Lcbf;->a:F

    .line 1013
    .line 1014
    iget-object v12, v4, Lcau;->b:Lazt;

    .line 1015
    .line 1016
    iget-object v13, v4, Lcau;->a:Lazt;

    .line 1017
    .line 1018
    rem-float v11, v11, v19

    .line 1019
    .line 1020
    add-float v11, v11, v19

    .line 1021
    .line 1022
    rem-float v11, v11, v19

    .line 1023
    .line 1024
    invoke-static {v12, v13, v11}, Lbrq;->j(Lazt;Lazt;F)F

    .line 1025
    .line 1026
    .line 1027
    move-result v11

    .line 1028
    :goto_12
    invoke-static {v9, v11}, Ljava/lang/Math;->min(FF)F

    .line 1029
    .line 1030
    .line 1031
    move-result v12

    .line 1032
    const v13, 0x358637bd    # 1.0E-6f

    .line 1033
    .line 1034
    .line 1035
    add-float/2addr v13, v12

    .line 1036
    cmpl-float v9, v9, v13

    .line 1037
    .line 1038
    if-lez v9, :cond_1b

    .line 1039
    .line 1040
    invoke-virtual {v6, v12}, Lcaz;->a(F)Lactk;

    .line 1041
    .line 1042
    .line 1043
    move-result-object v6

    .line 1044
    goto :goto_13

    .line 1045
    :cond_1b
    add-int/lit8 v9, v10, 0x1

    .line 1046
    .line 1047
    invoke-static {v1, v10}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 1048
    .line 1049
    .line 1050
    move-result-object v10

    .line 1051
    new-instance v14, Lactk;

    .line 1052
    .line 1053
    invoke-direct {v14, v6, v10}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1054
    .line 1055
    .line 1056
    move v10, v9

    .line 1057
    move-object v6, v14

    .line 1058
    :goto_13
    iget-object v9, v6, Lactk;->a:Ljava/lang/Object;

    .line 1059
    .line 1060
    check-cast v9, Lcaz;

    .line 1061
    .line 1062
    iget-object v6, v6, Lactk;->b:Ljava/lang/Object;

    .line 1063
    .line 1064
    check-cast v6, Lcaz;

    .line 1065
    .line 1066
    cmpl-float v11, v11, v13

    .line 1067
    .line 1068
    if-lez v11, :cond_1c

    .line 1069
    .line 1070
    invoke-virtual {v4, v12}, Lcau;->a(F)F

    .line 1071
    .line 1072
    .line 1073
    move-result v11

    .line 1074
    sub-float/2addr v11, v5

    .line 1075
    sget v12, Lcbf;->a:F

    .line 1076
    .line 1077
    rem-float v11, v11, v19

    .line 1078
    .line 1079
    add-float v11, v11, v19

    .line 1080
    .line 1081
    rem-float v11, v11, v19

    .line 1082
    .line 1083
    invoke-virtual {v7, v11}, Lcaz;->a(F)Lactk;

    .line 1084
    .line 1085
    .line 1086
    move-result-object v7

    .line 1087
    goto :goto_14

    .line 1088
    :cond_1c
    add-int/lit8 v11, v8, 0x1

    .line 1089
    .line 1090
    invoke-static {v2, v8}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 1091
    .line 1092
    .line 1093
    move-result-object v8

    .line 1094
    new-instance v12, Lactk;

    .line 1095
    .line 1096
    invoke-direct {v12, v7, v8}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1097
    .line 1098
    .line 1099
    move v8, v11

    .line 1100
    move-object v7, v12

    .line 1101
    :goto_14
    iget-object v11, v7, Lactk;->a:Ljava/lang/Object;

    .line 1102
    .line 1103
    check-cast v11, Lcaz;

    .line 1104
    .line 1105
    iget-object v7, v7, Lactk;->b:Ljava/lang/Object;

    .line 1106
    .line 1107
    check-cast v7, Lcaz;

    .line 1108
    .line 1109
    iget-object v9, v9, Lcaz;->a:Lcas;

    .line 1110
    .line 1111
    iget-object v11, v11, Lcaz;->a:Lcas;

    .line 1112
    .line 1113
    new-instance v12, Lactk;

    .line 1114
    .line 1115
    invoke-direct {v12, v9, v11}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1116
    .line 1117
    .line 1118
    invoke-interface {v3, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1119
    .line 1120
    .line 1121
    goto/16 :goto_10

    .line 1122
    .line 1123
    :cond_1d
    if-nez v7, :cond_1e

    .line 1124
    .line 1125
    iput-object v3, v0, Laxn;->a:Ljava/lang/Object;

    .line 1126
    .line 1127
    return-void

    .line 1128
    :cond_1e
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1129
    .line 1130
    const-string v1, "Expected both Polygon\'s Cubic to be fully matched"

    .line 1131
    .line 1132
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1133
    .line 1134
    .line 1135
    throw v0

    .line 1136
    :cond_1f
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1137
    .line 1138
    const-string v1, "Cutting point is expected to be between 0 and 1"

    .line 1139
    .line 1140
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1141
    .line 1142
    .line 1143
    throw v0
.end method

.method public constructor <init>(Ljava/lang/ClassLoader;Lcrm;)V
    .locals 0

    .line 1148
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->b:Ljava/lang/Object;

    iput-object p2, p0, Laxn;->c:Ljava/lang/Object;

    new-instance p2, Lcdy;

    invoke-direct {p2, p1}, Lcdy;-><init>(Ljava/lang/Object;)V

    iput-object p2, p0, Laxn;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;Lajj;)V
    .locals 2

    .line 1169
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->b:Ljava/lang/Object;

    sget-object p1, Ladbh;->a:Ladbh;

    new-instance v0, Ladbe;

    const/4 v1, 0x1

    invoke-direct {v0, v1, p1}, Ladbe;-><init>(ILacyz;)V

    iput-object v0, p0, Laxn;->a:Ljava/lang/Object;

    .line 1170
    new-instance v0, Ladbg;

    invoke-direct {v0, p2, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    iput-object v0, p0, Laxn;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Ljava/util/List;)V
    .locals 3

    .line 1162
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->c:Ljava/lang/Object;

    new-instance v0, Ljava/util/ArrayList;

    invoke-interface {p1}, Ljava/util/List;->size()I

    move-result v1

    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    iput-object v0, p0, Laxn;->a:Ljava/lang/Object;

    new-instance v0, Ljava/util/ArrayList;

    .line 1163
    invoke-interface {p1}, Ljava/util/List;->size()I

    move-result v1

    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(I)V

    iput-object v0, p0, Laxn;->b:Ljava/lang/Object;

    const/4 v0, 0x0

    .line 1164
    :goto_0
    invoke-interface {p1}, Ljava/util/List;->size()I

    move-result v1

    if-ge v0, v1, :cond_0

    iget-object v1, p0, Laxn;->a:Ljava/lang/Object;

    .line 1165
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ldhs;

    iget-object v2, v2, Ldhs;->a:Ldhh;

    invoke-virtual {v2}, Ldhh;->d()Ldgk;

    move-result-object v2

    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1166
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ldhs;

    iget-object v1, v1, Ldhs;->b:Ldhd;

    iget-object v2, p0, Laxn;->b:Ljava/lang/Object;

    .line 1167
    invoke-virtual {v1}, Ldhd;->a()Ldfy;

    move-result-object v1

    invoke-interface {v2, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    add-int/lit8 v0, v0, 0x1

    goto :goto_0

    :cond_0
    return-void
.end method

.method public constructor <init>(Lpd;Lato;Lavp;)V
    .locals 1

    .line 1149
    const-string v0, "useCaseConfigFactory"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    const-string v0, "streamSpecsCalculator"

    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->c:Ljava/lang/Object;

    iput-object p2, p0, Laxn;->a:Ljava/lang/Object;

    iput-object p3, p0, Laxn;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lzk;)V
    .locals 0

    .line 1168
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->a:Ljava/lang/Object;

    const-string p1, "DngCreatorSizeMismatch"

    iput-object p1, p0, Laxn;->b:Ljava/lang/Object;

    sget-object p1, Lro;->a:Lya;

    const-class p1, Landroidx/camera/camera2/compat/quirk/DngCreatorSizeMismatchQuirk;

    invoke-static {p1}, Lro;->a(Ljava/lang/Class;)Lase;

    move-result-object p1

    check-cast p1, Landroidx/camera/camera2/compat/quirk/DngCreatorSizeMismatchQuirk;

    iput-object p1, p0, Laxn;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lzk;Lagb;)V
    .locals 1

    .line 1150
    const-string v0, "streamConfigurationMapCompat"

    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Laxn;->a:Ljava/lang/Object;

    iput-object p2, p0, Laxn;->b:Ljava/lang/Object;

    new-instance p1, Lrm;

    invoke-direct {p1, p0}, Lrm;-><init>(Laxn;)V

    new-instance p2, Lacto;

    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    iput-object p2, p0, Laxn;->c:Ljava/lang/Object;

    return-void
.end method

.method static a(IZ)Landroid/util/Rational;
    .locals 1

    .line 1
    const/4 v0, -0x1

    .line 2
    if-eq p0, v0, :cond_2

    .line 3
    .line 4
    if-eqz p0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const-string p1, "Undefined target aspect ratio: "

    .line 10
    .line 11
    invoke-static {p0, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string p1, "SupportedOutputSizesCollector"

    .line 16
    .line 17
    invoke-static {p1, p0}, Lamq;->a(Ljava/lang/String;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    if-eqz p1, :cond_1

    .line 23
    .line 24
    sget-object p0, Latr;->c:Landroid/util/Rational;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    sget-object p0, Latr;->d:Landroid/util/Rational;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    if-eqz p1, :cond_3

    .line 31
    .line 32
    sget-object p0, Latr;->a:Landroid/util/Rational;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_3
    sget-object p0, Latr;->b:Landroid/util/Rational;

    .line 36
    .line 37
    :goto_0
    return-object p0
.end method

.method static b(Ljava/util/List;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Latr;->a:Landroid/util/Rational;

    .line 7
    .line 8
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    sget-object v1, Latr;->c:Landroid/util/Rational;

    .line 12
    .line 13
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Landroid/util/Size;

    .line 31
    .line 32
    new-instance v2, Landroid/util/Rational;

    .line 33
    .line 34
    invoke-virtual {v1}, Landroid/util/Size;->getWidth()I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    invoke-virtual {v1}, Landroid/util/Size;->getHeight()I

    .line 39
    .line 40
    .line 41
    move-result v4

    .line 42
    invoke-direct {v2, v3, v4}, Landroid/util/Rational;-><init>(II)V

    .line 43
    .line 44
    .line 45
    invoke-interface {v0, v2}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v3

    .line 49
    if-nez v3, :cond_1

    .line 50
    .line 51
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    const/4 v4, 0x0

    .line 56
    :goto_1
    if-ge v4, v3, :cond_0

    .line 57
    .line 58
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v5

    .line 62
    check-cast v5, Landroid/util/Rational;

    .line 63
    .line 64
    invoke-static {v1, v5}, Latr;->a(Landroid/util/Size;Landroid/util/Rational;)Z

    .line 65
    .line 66
    .line 67
    move-result v5

    .line 68
    add-int/lit8 v4, v4, 0x1

    .line 69
    .line 70
    if-nez v5, :cond_1

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_0
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    :cond_1
    goto :goto_0

    .line 77
    :cond_2
    return-object v0
.end method

.method public static d(Ljava/util/List;Lbmy;)Ljava/util/List;
    .locals 5

    .line 1
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    new-instance v1, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 14
    .line 15
    .line 16
    new-instance v2, Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-direct {v2, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 19
    .line 20
    .line 21
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_1

    .line 30
    .line 31
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    check-cast v3, Landroid/util/Size;

    .line 36
    .line 37
    invoke-interface {p1}, Lbmy;->a()Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_0
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    :goto_1
    goto :goto_0

    .line 51
    :cond_1
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-nez p1, :cond_2

    .line 56
    .line 57
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    if-nez p1, :cond_2

    .line 62
    .line 63
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 64
    .line 65
    .line 66
    move-object p0, v1

    .line 67
    :cond_2
    return-object p0
.end method

.method static e(Ljava/util/List;)Ljava/util/Map;
    .locals 5

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Laxn;->b(Ljava/util/List;)Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Landroid/util/Rational;

    .line 25
    .line 26
    new-instance v3, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    invoke-interface {v0, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    if-eqz v1, :cond_3

    .line 44
    .line 45
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Landroid/util/Size;

    .line 50
    .line 51
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 60
    .line 61
    .line 62
    move-result v3

    .line 63
    if-eqz v3, :cond_2

    .line 64
    .line 65
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v3

    .line 69
    check-cast v3, Landroid/util/Rational;

    .line 70
    .line 71
    invoke-static {v1, v3}, Latr;->a(Landroid/util/Size;Landroid/util/Rational;)Z

    .line 72
    .line 73
    .line 74
    move-result v4

    .line 75
    if-eqz v4, :cond_1

    .line 76
    .line 77
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    check-cast v3, Ljava/util/List;

    .line 82
    .line 83
    invoke-interface {v3, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 84
    .line 85
    .line 86
    :cond_1
    goto :goto_2

    .line 87
    :cond_2
    goto :goto_1

    .line 88
    :cond_3
    return-object v0
.end method

.method public static f(Laxn;Ljava/util/List;Landroid/util/Size;Landroid/util/Rational;Lbmy;)Ljava/util/List;
    .locals 5

    .line 1
    invoke-static {p1}, Laxn;->e(Ljava/util/List;)Ljava/util/Map;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    const/4 v1, 0x1

    .line 7
    if-eqz p3, :cond_0

    .line 8
    .line 9
    invoke-virtual {p3}, Landroid/util/Rational;->getNumerator()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-virtual {p3}, Landroid/util/Rational;->getDenominator()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-ge v2, v3, :cond_0

    .line 18
    .line 19
    move v1, v0

    .line 20
    :cond_0
    iget-object v2, p0, Laxn;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast v2, Laxm;

    .line 23
    .line 24
    iget v2, v2, Laxm;->c:I

    .line 25
    .line 26
    invoke-static {v2, v1}, Laxn;->a(IZ)Landroid/util/Rational;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    new-instance v2, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 37
    .line 38
    .line 39
    new-instance v3, Latq;

    .line 40
    .line 41
    invoke-direct {v3, v1, p3}, Latq;-><init>(Landroid/util/Rational;Landroid/util/Rational;)V

    .line 42
    .line 43
    .line 44
    invoke-static {v2, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 45
    .line 46
    .line 47
    new-instance p3, Ljava/util/LinkedHashMap;

    .line 48
    .line 49
    invoke-direct {p3}, Ljava/util/LinkedHashMap;-><init>()V

    .line 50
    .line 51
    .line 52
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    :goto_0
    if-ge v0, v1, :cond_1

    .line 57
    .line 58
    invoke-interface {v2, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    check-cast v3, Landroid/util/Rational;

    .line 63
    .line 64
    invoke-interface {p1, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    check-cast v4, Ljava/util/List;

    .line 69
    .line 70
    invoke-virtual {p3, v3, v4}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    add-int/lit8 v0, v0, 0x1

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    if-eqz p2, :cond_4

    .line 77
    .line 78
    invoke-static {p2}, Lavx;->a(Landroid/util/Size;)I

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    invoke-virtual {p3}, Ljava/util/LinkedHashMap;->keySet()Ljava/util/Set;

    .line 83
    .line 84
    .line 85
    move-result-object p2

    .line 86
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object p2

    .line 90
    :goto_1
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    if-eqz v0, :cond_4

    .line 95
    .line 96
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    check-cast v0, Landroid/util/Rational;

    .line 101
    .line 102
    invoke-virtual {p3, v0}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    check-cast v0, Ljava/util/List;

    .line 107
    .line 108
    new-instance v1, Ljava/util/ArrayList;

    .line 109
    .line 110
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 111
    .line 112
    .line 113
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 118
    .line 119
    .line 120
    move-result v3

    .line 121
    if-eqz v3, :cond_3

    .line 122
    .line 123
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v3

    .line 127
    check-cast v3, Landroid/util/Size;

    .line 128
    .line 129
    invoke-static {v3}, Lavx;->a(Landroid/util/Size;)I

    .line 130
    .line 131
    .line 132
    move-result v4

    .line 133
    if-gt v4, p1, :cond_2

    .line 134
    .line 135
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    :cond_2
    goto :goto_2

    .line 139
    :cond_3
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 140
    .line 141
    .line 142
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 143
    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_4
    iget-object p1, p0, Laxn;->b:Ljava/lang/Object;

    .line 147
    .line 148
    if-eqz p1, :cond_7

    .line 149
    .line 150
    invoke-virtual {p3}, Ljava/util/LinkedHashMap;->keySet()Ljava/util/Set;

    .line 151
    .line 152
    .line 153
    move-result-object p2

    .line 154
    invoke-interface {p2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 155
    .line 156
    .line 157
    move-result-object p2

    .line 158
    :goto_3
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    if-eqz v0, :cond_7

    .line 163
    .line 164
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    check-cast v0, Landroid/util/Rational;

    .line 169
    .line 170
    invoke-virtual {p3, v0}, Ljava/util/LinkedHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    check-cast v0, Ljava/util/List;

    .line 175
    .line 176
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 177
    .line 178
    .line 179
    move-result v1

    .line 180
    if-nez v1, :cond_6

    .line 181
    .line 182
    move-object v1, p1

    .line 183
    check-cast v1, Laxo;

    .line 184
    .line 185
    iget v2, v1, Laxo;->c:I

    .line 186
    .line 187
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 188
    .line 189
    .line 190
    move-result-object v3

    .line 191
    sget-object v4, Laxo;->a:Laxo;

    .line 192
    .line 193
    invoke-virtual {p1, v4}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result v4

    .line 197
    if-nez v4, :cond_6

    .line 198
    .line 199
    iget-object v1, v1, Laxo;->b:Landroid/util/Size;

    .line 200
    .line 201
    invoke-virtual {v3}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 202
    .line 203
    .line 204
    if-eqz v2, :cond_5

    .line 205
    .line 206
    invoke-static {v0, v1}, Laxn;->g(Ljava/util/List;Landroid/util/Size;)V

    .line 207
    .line 208
    .line 209
    goto :goto_4

    .line 210
    :cond_5
    invoke-interface {v0, v1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 211
    .line 212
    .line 213
    move-result v2

    .line 214
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 215
    .line 216
    .line 217
    if-eqz v2, :cond_6

    .line 218
    .line 219
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    :cond_6
    :goto_4
    goto :goto_3

    .line 223
    :cond_7
    if-eqz p4, :cond_8

    .line 224
    .line 225
    invoke-virtual {p3}, Ljava/util/LinkedHashMap;->entrySet()Ljava/util/Set;

    .line 226
    .line 227
    .line 228
    move-result-object p1

    .line 229
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 230
    .line 231
    .line 232
    move-result-object p1

    .line 233
    :goto_5
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 234
    .line 235
    .line 236
    move-result p2

    .line 237
    if-eqz p2, :cond_8

    .line 238
    .line 239
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object p2

    .line 243
    check-cast p2, Ljava/util/Map$Entry;

    .line 244
    .line 245
    invoke-interface {p2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    check-cast v0, Ljava/util/List;

    .line 250
    .line 251
    invoke-static {v0, p4}, Laxn;->d(Ljava/util/List;Lbmy;)Ljava/util/List;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    invoke-interface {p2, v0}, Ljava/util/Map$Entry;->setValue(Ljava/lang/Object;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    goto :goto_5

    .line 259
    :cond_8
    new-instance p1, Ljava/util/ArrayList;

    .line 260
    .line 261
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 262
    .line 263
    .line 264
    invoke-virtual {p3}, Ljava/util/LinkedHashMap;->values()Ljava/util/Collection;

    .line 265
    .line 266
    .line 267
    move-result-object p2

    .line 268
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 269
    .line 270
    .line 271
    move-result-object p2

    .line 272
    :goto_6
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 273
    .line 274
    .line 275
    move-result p3

    .line 276
    if-eqz p3, :cond_b

    .line 277
    .line 278
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object p3

    .line 282
    check-cast p3, Ljava/util/List;

    .line 283
    .line 284
    invoke-interface {p3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 285
    .line 286
    .line 287
    move-result-object p3

    .line 288
    :goto_7
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 289
    .line 290
    .line 291
    move-result p4

    .line 292
    if-eqz p4, :cond_a

    .line 293
    .line 294
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object p4

    .line 298
    check-cast p4, Landroid/util/Size;

    .line 299
    .line 300
    invoke-interface {p1, p4}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 301
    .line 302
    .line 303
    move-result v0

    .line 304
    if-nez v0, :cond_9

    .line 305
    .line 306
    invoke-interface {p1, p4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 307
    .line 308
    .line 309
    :cond_9
    goto :goto_7

    .line 310
    :cond_a
    goto :goto_6

    .line 311
    :cond_b
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 312
    .line 313
    return-object p1
.end method

.method static g(Ljava/util/List;Landroid/util/Size;)V
    .locals 5

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    add-int/lit8 v1, v1, -0x1

    .line 11
    .line 12
    :goto_0
    if-ltz v1, :cond_1

    .line 13
    .line 14
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Landroid/util/Size;

    .line 19
    .line 20
    invoke-virtual {v2}, Landroid/util/Size;->getWidth()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-lt v3, v4, :cond_0

    .line 29
    .line 30
    invoke-virtual {v2}, Landroid/util/Size;->getHeight()I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-ge v3, v4, :cond_1

    .line 39
    .line 40
    :cond_0
    const/4 v3, 0x0

    .line 41
    invoke-interface {v0, v3, v2}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    add-int/lit8 v1, v1, -0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    invoke-interface {p0, v0}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 48
    .line 49
    .line 50
    invoke-static {p0}, Ljava/util/Collections;->reverse(Ljava/util/List;)V

    .line 51
    .line 52
    .line 53
    invoke-interface {p0, v0}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 54
    .line 55
    .line 56
    return-void
.end method

.method public static final p(Landroid/util/Size;II)Z
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-ne v0, p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eq v0, p2, :cond_2

    .line 13
    .line 14
    :cond_0
    invoke-virtual {p0}, Landroid/util/Size;->getWidth()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v2, 0x0

    .line 19
    if-ne v0, p2, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/util/Size;->getHeight()I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eq p0, p1, :cond_2

    .line 26
    .line 27
    :cond_1
    move v1, v2

    .line 28
    :cond_2
    return v1
.end method

.method private final u()Z
    .locals 3

    .line 1
    const-class v0, Landroid/app/Activity;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v2, "WindowLayoutComponent#addWindowLayoutInfoListener("

    .line 10
    .line 11
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const-string v0, ", java.util.function.Consumer) is not valid"

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    new-instance v1, Lcth;

    .line 27
    .line 28
    const/16 v2, 0xe

    .line 29
    .line 30
    invoke-direct {v1, p0, v2}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-static {v0, v1}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    return p0
.end method


# virtual methods
.method public final c(Latk;)Ljava/util/List;
    .locals 13

    .line 1
    move-object v0, p1

    .line 2
    check-cast v0, Larq;

    .line 3
    .line 4
    invoke-interface {v0}, Larq;->M()Ljava/util/List;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-interface {p1}, Latk;->z()Lbmy;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    if-eqz v2, :cond_1a

    .line 15
    .line 16
    invoke-static {v1, v2}, Laxn;->d(Ljava/util/List;Lbmy;)Ljava/util/List;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    return-object v1

    .line 21
    :cond_0
    invoke-interface {v0}, Larq;->R()Laxn;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v0}, Larq;->S()Ljava/util/List;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    invoke-interface {p1}, Latk;->b()I

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    const/4 v5, 0x0

    .line 34
    if-eqz v3, :cond_2

    .line 35
    .line 36
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v6

    .line 44
    if-eqz v6, :cond_2

    .line 45
    .line 46
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v6

    .line 50
    check-cast v6, Landroid/util/Pair;

    .line 51
    .line 52
    iget-object v7, v6, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast v7, Ljava/lang/Integer;

    .line 55
    .line 56
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    if-ne v7, v4, :cond_1

    .line 61
    .line 62
    iget-object v3, v6, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast v3, [Landroid/util/Size;

    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_1
    goto :goto_0

    .line 68
    :cond_2
    move-object v3, v5

    .line 69
    :goto_1
    if-nez v3, :cond_3

    .line 70
    .line 71
    move-object v3, v5

    .line 72
    goto :goto_2

    .line 73
    :cond_3
    invoke-static {v3}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    :goto_2
    if-nez v3, :cond_4

    .line 78
    .line 79
    iget-object v3, p0, Laxn;->a:Ljava/lang/Object;

    .line 80
    .line 81
    invoke-interface {v3, v4}, Laqd;->n(I)Ljava/util/List;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    :cond_4
    new-instance v6, Ljava/util/ArrayList;

    .line 86
    .line 87
    invoke-direct {v6, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 88
    .line 89
    .line 90
    new-instance v3, Latt;

    .line 91
    .line 92
    const/4 v7, 0x1

    .line 93
    invoke-direct {v3, v7}, Latt;-><init>(Z)V

    .line 94
    .line 95
    .line 96
    invoke-static {v6, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 100
    .line 101
    .line 102
    move-result v3

    .line 103
    const-string v8, "SupportedOutputSizesCollector"

    .line 104
    .line 105
    if-eqz v3, :cond_5

    .line 106
    .line 107
    const/16 v3, 0x2e

    .line 108
    .line 109
    const-string v9, "The retrieved supported resolutions from camera info internal is empty. Format is "

    .line 110
    .line 111
    invoke-static {v3, v4, v9}, La;->cm(BILjava/lang/String;)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    invoke-static {v8, v3}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    :cond_5
    if-nez v1, :cond_18

    .line 119
    .line 120
    iget-object p0, p0, Laxn;->b:Ljava/lang/Object;

    .line 121
    .line 122
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 123
    .line 124
    .line 125
    move-result v1

    .line 126
    if-eqz v1, :cond_6

    .line 127
    .line 128
    move-object v1, v6

    .line 129
    return-object v1

    .line 130
    :cond_6
    invoke-interface {p1}, Latk;->z()Lbmy;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    new-instance v1, Ljava/util/ArrayList;

    .line 135
    .line 136
    invoke-direct {v1, v6}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 137
    .line 138
    .line 139
    new-instance v2, Latt;

    .line 140
    .line 141
    invoke-direct {v2, v7}, Latt;-><init>(Z)V

    .line 142
    .line 143
    .line 144
    invoke-static {v1, v2}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 145
    .line 146
    .line 147
    new-instance v2, Ljava/util/ArrayList;

    .line 148
    .line 149
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 150
    .line 151
    .line 152
    invoke-interface {v0}, Larq;->O()Landroid/util/Size;

    .line 153
    .line 154
    .line 155
    move-result-object v3

    .line 156
    const/4 v4, 0x0

    .line 157
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v6

    .line 161
    check-cast v6, Landroid/util/Size;

    .line 162
    .line 163
    if-eqz v3, :cond_7

    .line 164
    .line 165
    invoke-static {v6}, Lavx;->a(Landroid/util/Size;)I

    .line 166
    .line 167
    .line 168
    move-result v7

    .line 169
    invoke-static {v3}, Lavx;->a(Landroid/util/Size;)I

    .line 170
    .line 171
    .line 172
    move-result v8

    .line 173
    if-ge v7, v8, :cond_8

    .line 174
    .line 175
    :cond_7
    move-object v3, v6

    .line 176
    :cond_8
    check-cast p0, Lavr;

    .line 177
    .line 178
    invoke-virtual {p0, v0}, Lavr;->a(Larq;)Landroid/util/Size;

    .line 179
    .line 180
    .line 181
    move-result-object v6

    .line 182
    sget-object v7, Lavx;->b:Landroid/util/Size;

    .line 183
    .line 184
    invoke-static {v7}, Lavx;->a(Landroid/util/Size;)I

    .line 185
    .line 186
    .line 187
    move-result v8

    .line 188
    invoke-static {v3}, Lavx;->a(Landroid/util/Size;)I

    .line 189
    .line 190
    .line 191
    move-result v9

    .line 192
    if-ge v9, v8, :cond_9

    .line 193
    .line 194
    sget-object v7, Lavx;->a:Landroid/util/Size;

    .line 195
    .line 196
    goto :goto_3

    .line 197
    :cond_9
    if-eqz v6, :cond_a

    .line 198
    .line 199
    invoke-static {v6}, Lavx;->a(Landroid/util/Size;)I

    .line 200
    .line 201
    .line 202
    move-result v9

    .line 203
    if-ge v9, v8, :cond_a

    .line 204
    .line 205
    move-object v7, v6

    .line 206
    :cond_a
    :goto_3
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 207
    .line 208
    .line 209
    move-result v8

    .line 210
    move v9, v4

    .line 211
    :goto_4
    if-ge v9, v8, :cond_c

    .line 212
    .line 213
    invoke-interface {v1, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v10

    .line 217
    check-cast v10, Landroid/util/Size;

    .line 218
    .line 219
    invoke-static {v10}, Lavx;->a(Landroid/util/Size;)I

    .line 220
    .line 221
    .line 222
    move-result v11

    .line 223
    invoke-static {v3}, Lavx;->a(Landroid/util/Size;)I

    .line 224
    .line 225
    .line 226
    move-result v12

    .line 227
    if-gt v11, v12, :cond_b

    .line 228
    .line 229
    invoke-static {v10}, Lavx;->a(Landroid/util/Size;)I

    .line 230
    .line 231
    .line 232
    move-result v11

    .line 233
    invoke-static {v7}, Lavx;->a(Landroid/util/Size;)I

    .line 234
    .line 235
    .line 236
    move-result v12

    .line 237
    if-lt v11, v12, :cond_b

    .line 238
    .line 239
    invoke-interface {v2, v10}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v11

    .line 243
    if-nez v11, :cond_b

    .line 244
    .line 245
    invoke-interface {v2, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 246
    .line 247
    .line 248
    :cond_b
    add-int/lit8 v9, v9, 0x1

    .line 249
    .line 250
    goto :goto_4

    .line 251
    :cond_c
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 252
    .line 253
    .line 254
    move-result v8

    .line 255
    if-nez v8, :cond_17

    .line 256
    .line 257
    invoke-interface {v0}, Larq;->J()Z

    .line 258
    .line 259
    .line 260
    move-result v1

    .line 261
    if-eqz v1, :cond_d

    .line 262
    .line 263
    invoke-interface {v0}, Larq;->F()I

    .line 264
    .line 265
    .line 266
    move-result v1

    .line 267
    iget-boolean v3, p0, Lavr;->b:Z

    .line 268
    .line 269
    invoke-static {v1, v3}, Laxn;->a(IZ)Landroid/util/Rational;

    .line 270
    .line 271
    .line 272
    move-result-object v5

    .line 273
    goto :goto_6

    .line 274
    :cond_d
    invoke-virtual {p0, v0}, Lavr;->a(Larq;)Landroid/util/Size;

    .line 275
    .line 276
    .line 277
    move-result-object v1

    .line 278
    if-eqz v1, :cond_f

    .line 279
    .line 280
    invoke-static {v2}, Laxn;->b(Ljava/util/List;)Ljava/util/List;

    .line 281
    .line 282
    .line 283
    move-result-object v3

    .line 284
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 285
    .line 286
    .line 287
    move-result-object v3

    .line 288
    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 289
    .line 290
    .line 291
    move-result v5

    .line 292
    if-eqz v5, :cond_e

    .line 293
    .line 294
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v5

    .line 298
    check-cast v5, Landroid/util/Rational;

    .line 299
    .line 300
    invoke-static {v1, v5}, Latr;->a(Landroid/util/Size;Landroid/util/Rational;)Z

    .line 301
    .line 302
    .line 303
    move-result v7

    .line 304
    if-nez v7, :cond_f

    .line 305
    .line 306
    goto :goto_5

    .line 307
    :cond_e
    new-instance v5, Landroid/util/Rational;

    .line 308
    .line 309
    invoke-virtual {v1}, Landroid/util/Size;->getWidth()I

    .line 310
    .line 311
    .line 312
    move-result v3

    .line 313
    invoke-virtual {v1}, Landroid/util/Size;->getHeight()I

    .line 314
    .line 315
    .line 316
    move-result v1

    .line 317
    invoke-direct {v5, v3, v1}, Landroid/util/Rational;-><init>(II)V

    .line 318
    .line 319
    .line 320
    :cond_f
    :goto_6
    if-nez v6, :cond_10

    .line 321
    .line 322
    invoke-interface {v0}, Larq;->N()Landroid/util/Size;

    .line 323
    .line 324
    .line 325
    move-result-object v6

    .line 326
    :cond_10
    new-instance v1, Ljava/util/ArrayList;

    .line 327
    .line 328
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 329
    .line 330
    .line 331
    if-nez v5, :cond_12

    .line 332
    .line 333
    invoke-interface {v1, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 334
    .line 335
    .line 336
    if-eqz v6, :cond_11

    .line 337
    .line 338
    invoke-static {v1, v6}, Laxn;->g(Ljava/util/List;Landroid/util/Size;)V

    .line 339
    .line 340
    .line 341
    :cond_11
    if-eqz p1, :cond_1a

    .line 342
    .line 343
    invoke-static {v1, p1}, Laxn;->d(Ljava/util/List;Lbmy;)Ljava/util/List;

    .line 344
    .line 345
    .line 346
    move-result-object v1

    .line 347
    return-object v1

    .line 348
    :cond_12
    invoke-static {v2}, Laxn;->e(Ljava/util/List;)Ljava/util/Map;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    if-eqz v6, :cond_13

    .line 353
    .line 354
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 355
    .line 356
    .line 357
    move-result-object v2

    .line 358
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 359
    .line 360
    .line 361
    move-result-object v2

    .line 362
    :goto_7
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 363
    .line 364
    .line 365
    move-result v3

    .line 366
    if-eqz v3, :cond_13

    .line 367
    .line 368
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 369
    .line 370
    .line 371
    move-result-object v3

    .line 372
    check-cast v3, Landroid/util/Rational;

    .line 373
    .line 374
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    move-result-object v3

    .line 378
    check-cast v3, Ljava/util/List;

    .line 379
    .line 380
    invoke-static {v3, v6}, Laxn;->g(Ljava/util/List;Landroid/util/Size;)V

    .line 381
    .line 382
    .line 383
    goto :goto_7

    .line 384
    :cond_13
    if-eqz p1, :cond_14

    .line 385
    .line 386
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 387
    .line 388
    .line 389
    move-result-object v2

    .line 390
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 391
    .line 392
    .line 393
    move-result-object v2

    .line 394
    :goto_8
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 395
    .line 396
    .line 397
    move-result v3

    .line 398
    if-eqz v3, :cond_14

    .line 399
    .line 400
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 401
    .line 402
    .line 403
    move-result-object v3

    .line 404
    check-cast v3, Ljava/util/Map$Entry;

    .line 405
    .line 406
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 407
    .line 408
    .line 409
    move-result-object v6

    .line 410
    check-cast v6, Ljava/util/List;

    .line 411
    .line 412
    invoke-static {v6, p1}, Laxn;->d(Ljava/util/List;Lbmy;)Ljava/util/List;

    .line 413
    .line 414
    .line 415
    move-result-object v6

    .line 416
    invoke-interface {v3, v6}, Ljava/util/Map$Entry;->setValue(Ljava/lang/Object;)Ljava/lang/Object;

    .line 417
    .line 418
    .line 419
    goto :goto_8

    .line 420
    :cond_14
    new-instance p1, Ljava/util/ArrayList;

    .line 421
    .line 422
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 423
    .line 424
    .line 425
    move-result-object v2

    .line 426
    invoke-direct {p1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 427
    .line 428
    .line 429
    iget-object p0, p0, Lavr;->a:Landroid/util/Rational;

    .line 430
    .line 431
    new-instance v2, Latq;

    .line 432
    .line 433
    invoke-direct {v2, v5, p0}, Latq;-><init>(Landroid/util/Rational;Landroid/util/Rational;)V

    .line 434
    .line 435
    .line 436
    invoke-static {p1, v2}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 437
    .line 438
    .line 439
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 440
    .line 441
    .line 442
    move-result p0

    .line 443
    :goto_9
    if-ge v4, p0, :cond_1a

    .line 444
    .line 445
    invoke-interface {p1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 446
    .line 447
    .line 448
    move-result-object v2

    .line 449
    check-cast v2, Landroid/util/Rational;

    .line 450
    .line 451
    invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 452
    .line 453
    .line 454
    move-result-object v2

    .line 455
    check-cast v2, Ljava/util/List;

    .line 456
    .line 457
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 458
    .line 459
    .line 460
    move-result-object v2

    .line 461
    :goto_a
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 462
    .line 463
    .line 464
    move-result v3

    .line 465
    add-int/lit8 v5, v4, 0x1

    .line 466
    .line 467
    if-eqz v3, :cond_16

    .line 468
    .line 469
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 470
    .line 471
    .line 472
    move-result-object v3

    .line 473
    check-cast v3, Landroid/util/Size;

    .line 474
    .line 475
    invoke-interface {v1, v3}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 476
    .line 477
    .line 478
    move-result v5

    .line 479
    if-nez v5, :cond_15

    .line 480
    .line 481
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 482
    .line 483
    .line 484
    :cond_15
    goto :goto_a

    .line 485
    :cond_16
    move v4, v5

    .line 486
    goto :goto_9

    .line 487
    :cond_17
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 488
    .line 489
    new-instance p1, Ljava/lang/StringBuilder;

    .line 490
    .line 491
    const-string v0, "All supported output sizes are filtered out according to current resolution selection settings. \nminSize = "

    .line 492
    .line 493
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 494
    .line 495
    .line 496
    invoke-virtual {p1, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 497
    .line 498
    .line 499
    const-string v0, "\nmaxSize = "

    .line 500
    .line 501
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 502
    .line 503
    .line 504
    invoke-virtual {p1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 505
    .line 506
    .line 507
    const-string v0, "\ninitial size list: "

    .line 508
    .line 509
    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 510
    .line 511
    .line 512
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 513
    .line 514
    .line 515
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 516
    .line 517
    .line 518
    move-result-object p1

    .line 519
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 520
    .line 521
    .line 522
    throw p0

    .line 523
    :cond_18
    invoke-interface {v0}, Larq;->O()Landroid/util/Size;

    .line 524
    .line 525
    .line 526
    move-result-object v1

    .line 527
    invoke-interface {v0}, Larq;->U()I

    .line 528
    .line 529
    .line 530
    invoke-interface {p1}, Latk;->D()Z

    .line 531
    .line 532
    .line 533
    move-result v3

    .line 534
    if-nez v3, :cond_19

    .line 535
    .line 536
    invoke-interface {p1}, Latk;->b()I

    .line 537
    .line 538
    .line 539
    :cond_19
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 540
    .line 541
    .line 542
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 543
    .line 544
    .line 545
    const/4 p1, 0x3

    .line 546
    invoke-static {v8, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 547
    .line 548
    .line 549
    invoke-interface {v0}, Larq;->H()Laxn;

    .line 550
    .line 551
    .line 552
    move-result-object p1

    .line 553
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 554
    .line 555
    check-cast p0, Landroid/util/Rational;

    .line 556
    .line 557
    invoke-static {p1, v6, v1, p0, v2}, Laxn;->f(Laxn;Ljava/util/List;Landroid/util/Size;Landroid/util/Rational;Lbmy;)Ljava/util/List;

    .line 558
    .line 559
    .line 560
    move-result-object v1

    .line 561
    :cond_1a
    return-object v1
.end method

.method public final h()Landroidx/window/extensions/layout/WindowLayoutComponent;
    .locals 5

    .line 1
    iget-object v0, p0, Laxn;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lcdy;

    .line 4
    .line 5
    invoke-virtual {v0}, Lcdy;->b()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x0

    .line 10
    if-eqz v0, :cond_5

    .line 11
    .line 12
    new-instance v0, Lcth;

    .line 13
    .line 14
    const/16 v2, 0x9

    .line 15
    .line 16
    invoke-direct {v0, p0, v2}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 17
    .line 18
    .line 19
    const-string v2, "WindowExtensions#getWindowLayoutComponent is not valid"

    .line 20
    .line 21
    invoke-static {v2, v0}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-eqz v0, :cond_5

    .line 26
    .line 27
    new-instance v0, Lcth;

    .line 28
    .line 29
    const/16 v2, 0xa

    .line 30
    .line 31
    invoke-direct {v0, p0, v2}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    const-string v3, "FoldingFeature class is not valid"

    .line 35
    .line 36
    invoke-static {v3, v0}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 37
    .line 38
    .line 39
    move-result v0

    .line 40
    if-eqz v0, :cond_5

    .line 41
    .line 42
    sget v0, Lcrn;->a:I

    .line 43
    .line 44
    invoke-static {}, Lcrn;->a()I

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-lez v0, :cond_5

    .line 49
    .line 50
    const/4 v3, 0x1

    .line 51
    if-ne v0, v3, :cond_0

    .line 52
    .line 53
    invoke-direct {p0}, Laxn;->u()Z

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    goto :goto_0

    .line 58
    :cond_0
    const/4 v4, 0x5

    .line 59
    if-ge v0, v4, :cond_1

    .line 60
    .line 61
    invoke-virtual {p0}, Laxn;->l()Z

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    goto :goto_0

    .line 66
    :cond_1
    if-ge v0, v2, :cond_2

    .line 67
    .line 68
    invoke-virtual {p0}, Laxn;->m()Z

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    goto :goto_0

    .line 73
    :cond_2
    invoke-virtual {p0}, Laxn;->m()Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    const/4 v2, 0x0

    .line 78
    if-eqz v0, :cond_3

    .line 79
    .line 80
    new-instance v0, Lcth;

    .line 81
    .line 82
    const/16 v4, 0xf

    .line 83
    .line 84
    invoke-direct {v0, p0, v4}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    const-string p0, "WindowLayoutInfo#engagementMode is not valid"

    .line 88
    .line 89
    invoke-static {p0, v0}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 90
    .line 91
    .line 92
    move-result p0

    .line 93
    if-nez p0, :cond_4

    .line 94
    .line 95
    :cond_3
    move v3, v2

    .line 96
    :cond_4
    :goto_0
    if-eqz v3, :cond_5

    .line 97
    .line 98
    :try_start_0
    invoke-static {}, Lbv$$ExternalSyntheticApiModelOutline0;->m()Landroidx/window/extensions/WindowExtensions;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    invoke-static {p0}, Lbv$$ExternalSyntheticApiModelOutline0;->m(Landroidx/window/extensions/WindowExtensions;)Landroidx/window/extensions/layout/WindowLayoutComponent;

    .line 103
    .line 104
    .line 105
    move-result-object v1
    :try_end_0
    .catch Ljava/lang/UnsupportedOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 106
    :catch_0
    :cond_5
    return-object v1
.end method

.method public final i()Ljava/lang/Class;
    .locals 1

    .line 1
    iget-object p0, p0, Laxn;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/ClassLoader;

    .line 4
    .line 5
    const-string v0, "androidx.window.extensions.layout.DisplayFoldFeature"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v0, "loadClass(...)"

    .line 12
    .line 13
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-object p0
.end method

.method public final j()Ljava/lang/Class;
    .locals 1

    .line 1
    iget-object p0, p0, Laxn;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/ClassLoader;

    .line 4
    .line 5
    const-string v0, "androidx.window.extensions.layout.SupportedWindowFeatures"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v0, "loadClass(...)"

    .line 12
    .line 13
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-object p0
.end method

.method public final k()Ljava/lang/Class;
    .locals 1

    .line 1
    iget-object p0, p0, Laxn;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Ljava/lang/ClassLoader;

    .line 4
    .line 5
    const-string v0, "androidx.window.extensions.layout.WindowLayoutComponent"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/lang/ClassLoader;->loadClass(Ljava/lang/String;)Ljava/lang/Class;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const-string v0, "loadClass(...)"

    .line 12
    .line 13
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-object p0
.end method

.method public final l()Z
    .locals 3

    .line 1
    invoke-direct {p0}, Laxn;->u()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const-class v0, Landroid/content/Context;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v2, "WindowLayoutComponent#addWindowLayoutInfoListener("

    .line 16
    .line 17
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string v0, ", androidx.window.extensions.core.util.function.Consumer) is not valid"

    .line 24
    .line 25
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    new-instance v1, Lcth;

    .line 33
    .line 34
    const/16 v2, 0x10

    .line 35
    .line 36
    invoke-direct {v1, p0, v2}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 37
    .line 38
    .line 39
    invoke-static {v0, v1}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 40
    .line 41
    .line 42
    move-result p0

    .line 43
    if-eqz p0, :cond_0

    .line 44
    .line 45
    const/4 p0, 0x1

    .line 46
    goto :goto_0

    .line 47
    :cond_0
    const/4 p0, 0x0

    .line 48
    :goto_0
    return p0
.end method

.method public final m()Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Laxn;->l()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lcth;

    .line 8
    .line 9
    const/16 v1, 0xc

    .line 10
    .line 11
    invoke-direct {v0, p0, v1}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    const-string v1, "DisplayFoldFeature is not valid"

    .line 15
    .line 16
    invoke-static {v1, v0}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    new-instance v0, Lcth;

    .line 23
    .line 24
    const/16 v1, 0xb

    .line 25
    .line 26
    invoke-direct {v0, p0, v1}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    const-string v1, "SupportedWindowFeatures is not valid"

    .line 30
    .line 31
    invoke-static {v1, v0}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_0

    .line 36
    .line 37
    new-instance v0, Lcth;

    .line 38
    .line 39
    const/16 v1, 0xd

    .line 40
    .line 41
    invoke-direct {v0, p0, v1}, Lcth;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    const-string p0, "WindowLayoutComponent#getSupportedWindowFeatures is not valid"

    .line 45
    .line 46
    invoke-static {p0, v0}, Lfhf;->aM(Ljava/lang/String;Lacxh;)Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-eqz p0, :cond_0

    .line 51
    .line 52
    const/4 p0, 0x1

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    const/4 p0, 0x0

    .line 55
    :goto_0
    return p0
.end method

.method public final n(Ljava/lang/String;IZ)V
    .locals 3

    .line 1
    const-string v0, "cameraId"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laxn;->b:Ljava/lang/Object;

    .line 7
    .line 8
    monitor-enter v0

    .line 9
    :try_start_0
    iget-object v1, p0, Laxn;->a:Ljava/lang/Object;

    .line 10
    .line 11
    new-instance v2, Laju;

    .line 12
    .line 13
    invoke-direct {v2, p1}, Laju;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Laga;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    monitor-exit v0

    .line 23
    if-eqz v1, :cond_0

    .line 24
    .line 25
    new-instance v0, Laaf;

    .line 26
    .line 27
    invoke-direct {v0, p2, p3}, Laaf;-><init>(IZ)V

    .line 28
    .line 29
    .line 30
    iget-object p3, v1, Laga;->i:Lahy;

    .line 31
    .line 32
    invoke-virtual {p3, v0}, Lahy;->b(Laaf;)V

    .line 33
    .line 34
    .line 35
    const/4 p3, 0x4

    .line 36
    invoke-static {p2, p3}, Lrfl;->T(II)Z

    .line 37
    .line 38
    .line 39
    move-result p2

    .line 40
    if-eqz p2, :cond_0

    .line 41
    .line 42
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    check-cast p0, Laiq;

    .line 49
    .line 50
    invoke-interface {p0, p1}, Laiq;->f(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    :cond_0
    return-void

    .line 54
    :catchall_0
    move-exception p0

    .line 55
    monitor-exit v0

    .line 56
    throw p0
.end method

.method public final o()Lva;
    .locals 1

    .line 1
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lagb;

    .line 4
    .line 5
    invoke-static {p0}, Lsk;->b(Lagb;)Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object v0, Lva;->e:La;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, La;->bG(Landroid/content/Context;)Lva;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final q(Ljava/lang/String;)Landroid/location/Location;
    .locals 1

    .line 1
    :try_start_0
    iget-object p0, p0, Laxn;->a:Ljava/lang/Object;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    check-cast v0, Landroid/location/LocationManager;

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Landroid/location/LocationManager;->isProviderEnabled(Ljava/lang/String;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    check-cast p0, Landroid/location/LocationManager;

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Landroid/location/LocationManager;->getLastKnownLocation(Ljava/lang/String;)Landroid/location/Location;

    .line 15
    .line 16
    .line 17
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    goto :goto_0

    .line 19
    :catch_0
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return-object p0
.end method

.method public final r()Lya;
    .locals 0

    .line 1
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p0, Lagb;

    .line 4
    .line 5
    invoke-static {p0}, Lsk;->c(Lagb;)Lzq;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-virtual {p0}, Lzq;->e()Lya;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-static {p0}, Lzws;->l(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    return-object p0
.end method

.method public final s()Lpqu;
    .locals 1

    .line 1
    new-instance v0, Lpqu;

    .line 2
    .line 3
    iget-object p0, p0, Laxn;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Lpqu;-><init>(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public final t()Lya;
    .locals 0

    .line 1
    iget-object p0, p0, Laxn;->c:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lya;

    .line 8
    .line 9
    return-object p0
.end method
