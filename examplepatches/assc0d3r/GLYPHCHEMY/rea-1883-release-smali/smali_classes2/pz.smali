.class public final Lpz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lare;


# instance fields
.field private final b:Ljava/lang/String;

.field private final c:Z

.field private final d:I

.field private final e:Ljava/util/Map;

.field private final f:Lya;


# direct methods
.method public constructor <init>(Ljava/lang/String;Lya;)V
    .locals 1

    .line 1
    const-string v0, "cameraIdString"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "cameraQuirks"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lpz;->b:Ljava/lang/String;

    .line 15
    .line 16
    iput-object p2, p0, Lpz;->f:Lya;

    .line 17
    .line 18
    new-instance p2, Ljava/util/LinkedHashMap;

    .line 19
    .line 20
    invoke-direct {p2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object p2, p0, Lpz;->e:Ljava/util/Map;

    .line 24
    .line 25
    :try_start_0
    invoke-static {p1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 26
    .line 27
    .line 28
    move-result p1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 29
    const/4 p2, 0x1

    .line 30
    goto :goto_0

    .line 31
    :catch_0
    iget-object p1, p0, Lpz;->b:Ljava/lang/String;

    .line 32
    .line 33
    new-instance p2, Ljava/lang/StringBuilder;

    .line 34
    .line 35
    const-string v0, "Camera id is not an integer:  "

    .line 36
    .line 37
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string p1, ", unable to create EncoderProfilesProviderAdapter."

    .line 44
    .line 45
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    const-string p2, "EncoderProfilesProviderAdapter"

    .line 53
    .line 54
    invoke-static {p2, p1}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const/4 p1, -0x1

    .line 58
    const/4 p2, 0x0

    .line 59
    :goto_0
    iput-boolean p2, p0, Lpz;->c:Z

    .line 60
    .line 61
    iput p1, p0, Lpz;->d:I

    .line 62
    .line 63
    return-void
.end method


# virtual methods
.method public final a(I)Z
    .locals 2

    .line 1
    iget-boolean v0, p0, Lpz;->c:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lpz;->b(I)Larg;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    :cond_0
    return v1
.end method

.method public final b(I)Larg;
    .locals 23

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v2, p1

    .line 4
    .line 5
    const-string v0, "Unable to call from(EncoderProfiles) on API "

    .line 6
    .line 7
    iget-boolean v3, v1, Lpz;->c:Z

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    if-eqz v3, :cond_11

    .line 11
    .line 12
    iget v3, v1, Lpz;->d:I

    .line 13
    .line 14
    invoke-static {v3, v2}, Landroid/media/CamcorderProfile;->hasProfile(II)Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-eqz v3, :cond_11

    .line 19
    .line 20
    iget-object v3, v1, Lpz;->e:Ljava/util/Map;

    .line 21
    .line 22
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 23
    .line 24
    .line 25
    move-result-object v5

    .line 26
    invoke-interface {v3, v5}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-eqz v3, :cond_0

    .line 31
    .line 32
    iget-object v0, v1, Lpz;->e:Ljava/util/Map;

    .line 33
    .line 34
    invoke-interface {v0, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    move-object v4, v0

    .line 39
    check-cast v4, Larg;

    .line 40
    .line 41
    return-object v4

    .line 42
    :cond_0
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 43
    .line 44
    const/4 v5, 0x3

    .line 45
    const-string v6, "EncoderProfilesProviderAdapter"

    .line 46
    .line 47
    const/16 v7, 0x1f

    .line 48
    .line 49
    if-lt v3, v7, :cond_6

    .line 50
    .line 51
    iget-object v3, v1, Lpz;->b:Ljava/lang/String;

    .line 52
    .line 53
    const-string v8, "cameraId"

    .line 54
    .line 55
    invoke-static {v3, v8}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-static {v3, v2}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/String;I)Landroid/media/EncoderProfiles;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    if-eqz v3, :cond_b

    .line 63
    .line 64
    sget-object v8, Lro;->a:Lya;

    .line 65
    .line 66
    const-class v8, Landroidx/camera/camera2/compat/quirk/InvalidVideoProfilesQuirk;

    .line 67
    .line 68
    invoke-static {v8}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 69
    .line 70
    .line 71
    move-result-object v8

    .line 72
    if-eqz v8, :cond_1

    .line 73
    .line 74
    invoke-static {v6, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 75
    .line 76
    .line 77
    goto/16 :goto_2

    .line 78
    .line 79
    :cond_1
    :try_start_0
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 80
    .line 81
    const/16 v9, 0x21

    .line 82
    .line 83
    if-lt v8, v9, :cond_3

    .line 84
    .line 85
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles;)I

    .line 86
    .line 87
    .line 88
    move-result v0

    .line 89
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles;)I

    .line 90
    .line 91
    .line 92
    move-result v8

    .line 93
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles;)Ljava/util/List;

    .line 94
    .line 95
    .line 96
    move-result-object v9

    .line 97
    invoke-static {v9}, Lauh;->h(Ljava/util/List;)Ljava/util/List;

    .line 98
    .line 99
    .line 100
    move-result-object v9

    .line 101
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles;)Ljava/util/List;

    .line 102
    .line 103
    .line 104
    move-result-object v3

    .line 105
    new-instance v10, Ljava/util/ArrayList;

    .line 106
    .line 107
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 108
    .line 109
    .line 110
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 111
    .line 112
    .line 113
    move-result-object v3

    .line 114
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 115
    .line 116
    .line 117
    move-result v11

    .line 118
    if-eqz v11, :cond_2

    .line 119
    .line 120
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v11

    .line 124
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/media/EncoderProfiles$VideoProfile;

    .line 125
    .line 126
    .line 127
    move-result-object v11

    .line 128
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 129
    .line 130
    .line 131
    move-result v13

    .line 132
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles$VideoProfile;)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object v14

    .line 136
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 137
    .line 138
    .line 139
    move-result v15

    .line 140
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 141
    .line 142
    .line 143
    move-result v16

    .line 144
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m$1(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 145
    .line 146
    .line 147
    move-result v17

    .line 148
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m$2(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 149
    .line 150
    .line 151
    move-result v18

    .line 152
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m$3(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 153
    .line 154
    .line 155
    move-result v19

    .line 156
    invoke-static {v11}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 157
    .line 158
    .line 159
    move-result v20

    .line 160
    invoke-static {v11}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 161
    .line 162
    .line 163
    move-result v21

    .line 164
    invoke-static {v11}, Lan$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 165
    .line 166
    .line 167
    move-result v22

    .line 168
    new-instance v12, Larh;

    .line 169
    .line 170
    invoke-direct/range {v12 .. v22}, Larh;-><init>(ILjava/lang/String;IIIIIIII)V

    .line 171
    .line 172
    .line 173
    invoke-interface {v10, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 174
    .line 175
    .line 176
    goto :goto_0

    .line 177
    :cond_2
    invoke-static {v0, v8, v9, v10}, Larg;->a(IILjava/util/List;Ljava/util/List;)Larg;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    goto/16 :goto_7

    .line 182
    .line 183
    :cond_3
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 184
    .line 185
    if-lt v8, v7, :cond_5

    .line 186
    .line 187
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles;)I

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles;)I

    .line 192
    .line 193
    .line 194
    move-result v8

    .line 195
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles;)Ljava/util/List;

    .line 196
    .line 197
    .line 198
    move-result-object v9

    .line 199
    invoke-static {v9}, Lauh;->h(Ljava/util/List;)Ljava/util/List;

    .line 200
    .line 201
    .line 202
    move-result-object v9

    .line 203
    invoke-static {v3}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles;)Ljava/util/List;

    .line 204
    .line 205
    .line 206
    move-result-object v3

    .line 207
    new-instance v10, Ljava/util/ArrayList;

    .line 208
    .line 209
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 210
    .line 211
    .line 212
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 213
    .line 214
    .line 215
    move-result-object v3

    .line 216
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 217
    .line 218
    .line 219
    move-result v11

    .line 220
    if-eqz v11, :cond_4

    .line 221
    .line 222
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 223
    .line 224
    .line 225
    move-result-object v11

    .line 226
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/media/EncoderProfiles$VideoProfile;

    .line 227
    .line 228
    .line 229
    move-result-object v11

    .line 230
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 231
    .line 232
    .line 233
    move-result v13

    .line 234
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles$VideoProfile;)Ljava/lang/String;

    .line 235
    .line 236
    .line 237
    move-result-object v14

    .line 238
    invoke-static {v11}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 239
    .line 240
    .line 241
    move-result v15

    .line 242
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 243
    .line 244
    .line 245
    move-result v16

    .line 246
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m$1(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 247
    .line 248
    .line 249
    move-result v17

    .line 250
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m$2(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 251
    .line 252
    .line 253
    move-result v18

    .line 254
    invoke-static {v11}, Lpz$$ExternalSyntheticApiModelOutline6;->m$3(Landroid/media/EncoderProfiles$VideoProfile;)I

    .line 255
    .line 256
    .line 257
    move-result v19

    .line 258
    new-instance v12, Larh;

    .line 259
    .line 260
    const/16 v21, 0x0

    .line 261
    .line 262
    const/16 v22, 0x0

    .line 263
    .line 264
    const/16 v20, 0x8

    .line 265
    .line 266
    invoke-direct/range {v12 .. v22}, Larh;-><init>(ILjava/lang/String;IIIIIIII)V

    .line 267
    .line 268
    .line 269
    invoke-interface {v10, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    goto :goto_1

    .line 273
    :cond_4
    invoke-static {v0, v8, v9, v10}, Larg;->a(IILjava/util/List;Ljava/util/List;)Larg;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    goto/16 :goto_7

    .line 278
    .line 279
    :cond_5
    new-instance v3, Ljava/lang/RuntimeException;

    .line 280
    .line 281
    new-instance v8, Ljava/lang/StringBuilder;

    .line 282
    .line 283
    invoke-direct {v8, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 287
    .line 288
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 289
    .line 290
    .line 291
    const-string v0, ". Version 31 or higher required."

    .line 292
    .line 293
    invoke-virtual {v8, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 294
    .line 295
    .line 296
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    invoke-direct {v3, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 301
    .line 302
    .line 303
    throw v3
    :try_end_0
    .catch Ljava/lang/NullPointerException; {:try_start_0 .. :try_end_0} :catch_0

    .line 304
    :catch_0
    invoke-static {v6, v5}, Lamq;->f(Ljava/lang/String;I)Z

    .line 305
    .line 306
    .line 307
    :cond_6
    :goto_2
    :try_start_1
    iget v0, v1, Lpz;->d:I

    .line 308
    .line 309
    invoke-static {v0, v2}, Landroid/media/CamcorderProfile;->get(II)Landroid/media/CamcorderProfile;

    .line 310
    .line 311
    .line 312
    move-result-object v0
    :try_end_1
    .catch Ljava/lang/RuntimeException; {:try_start_1 .. :try_end_1} :catch_1

    .line 313
    goto :goto_3

    .line 314
    :catch_1
    move-exception v0

    .line 315
    const-string v3, "Unable to get CamcorderProfile by quality: "

    .line 316
    .line 317
    invoke-static {v2, v3}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object v3

    .line 321
    invoke-static {v6, v3, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 322
    .line 323
    .line 324
    move-object v0, v4

    .line 325
    :goto_3
    if-eqz v0, :cond_b

    .line 326
    .line 327
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 328
    .line 329
    if-lt v3, v7, :cond_7

    .line 330
    .line 331
    new-instance v3, Ljava/lang/StringBuilder;

    .line 332
    .line 333
    const-string v6, "Should use from(EncoderProfiles) on API "

    .line 334
    .line 335
    invoke-direct {v3, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 339
    .line 340
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 341
    .line 342
    .line 343
    const-string v6, "instead. CamcorderProfile is deprecated on API 31."

    .line 344
    .line 345
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 346
    .line 347
    .line 348
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 349
    .line 350
    .line 351
    move-result-object v3

    .line 352
    const-string v6, "EncoderProfilesProxyCompat"

    .line 353
    .line 354
    invoke-static {v6, v3}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 355
    .line 356
    .line 357
    :cond_7
    iget v3, v0, Landroid/media/CamcorderProfile;->duration:I

    .line 358
    .line 359
    iget v6, v0, Landroid/media/CamcorderProfile;->fileFormat:I

    .line 360
    .line 361
    new-instance v7, Ljava/util/ArrayList;

    .line 362
    .line 363
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 364
    .line 365
    .line 366
    iget v9, v0, Landroid/media/CamcorderProfile;->audioCodec:I

    .line 367
    .line 368
    iget v8, v0, Landroid/media/CamcorderProfile;->audioCodec:I

    .line 369
    .line 370
    packed-switch v8, :pswitch_data_0

    .line 371
    .line 372
    .line 373
    const-string v8, "audio/none"

    .line 374
    .line 375
    goto :goto_4

    .line 376
    :pswitch_0
    const-string v8, "audio/opus"

    .line 377
    .line 378
    goto :goto_4

    .line 379
    :pswitch_1
    const-string v8, "audio/vorbis"

    .line 380
    .line 381
    goto :goto_4

    .line 382
    :pswitch_2
    const-string v8, "audio/mp4a-latm"

    .line 383
    .line 384
    goto :goto_4

    .line 385
    :pswitch_3
    const-string v8, "audio/amr-wb"

    .line 386
    .line 387
    goto :goto_4

    .line 388
    :pswitch_4
    const-string v8, "audio/3gpp"

    .line 389
    .line 390
    :goto_4
    move-object v10, v8

    .line 391
    iget v11, v0, Landroid/media/CamcorderProfile;->audioBitRate:I

    .line 392
    .line 393
    iget v12, v0, Landroid/media/CamcorderProfile;->audioSampleRate:I

    .line 394
    .line 395
    iget v13, v0, Landroid/media/CamcorderProfile;->audioChannels:I

    .line 396
    .line 397
    iget v8, v0, Landroid/media/CamcorderProfile;->audioCodec:I

    .line 398
    .line 399
    if-eq v8, v5, :cond_9

    .line 400
    .line 401
    const/4 v5, 0x4

    .line 402
    const/4 v14, 0x5

    .line 403
    if-eq v8, v5, :cond_a

    .line 404
    .line 405
    if-eq v8, v14, :cond_8

    .line 406
    .line 407
    const/4 v14, -0x1

    .line 408
    goto :goto_5

    .line 409
    :cond_8
    const/16 v14, 0x27

    .line 410
    .line 411
    goto :goto_5

    .line 412
    :cond_9
    const/4 v14, 0x2

    .line 413
    :cond_a
    :goto_5
    new-instance v8, Larf;

    .line 414
    .line 415
    invoke-direct/range {v8 .. v14}, Larf;-><init>(ILjava/lang/String;IIII)V

    .line 416
    .line 417
    .line 418
    invoke-interface {v7, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 419
    .line 420
    .line 421
    new-instance v5, Ljava/util/ArrayList;

    .line 422
    .line 423
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 424
    .line 425
    .line 426
    iget v9, v0, Landroid/media/CamcorderProfile;->videoCodec:I

    .line 427
    .line 428
    iget v8, v0, Landroid/media/CamcorderProfile;->videoCodec:I

    .line 429
    .line 430
    packed-switch v8, :pswitch_data_1

    .line 431
    .line 432
    .line 433
    const-string v8, "video/none"

    .line 434
    .line 435
    goto :goto_6

    .line 436
    :pswitch_5
    const-string v8, "video/apv"

    .line 437
    .line 438
    goto :goto_6

    .line 439
    :pswitch_6
    const-string v8, "video/av01"

    .line 440
    .line 441
    goto :goto_6

    .line 442
    :pswitch_7
    const-string v8, "video/dolby-vision"

    .line 443
    .line 444
    goto :goto_6

    .line 445
    :pswitch_8
    const-string v8, "video/x-vnd.on2.vp9"

    .line 446
    .line 447
    goto :goto_6

    .line 448
    :pswitch_9
    const-string v8, "video/hevc"

    .line 449
    .line 450
    goto :goto_6

    .line 451
    :pswitch_a
    const-string v8, "video/x-vnd.on2.vp8"

    .line 452
    .line 453
    goto :goto_6

    .line 454
    :pswitch_b
    const-string v8, "video/mp4v-es"

    .line 455
    .line 456
    goto :goto_6

    .line 457
    :pswitch_c
    const-string v8, "video/avc"

    .line 458
    .line 459
    goto :goto_6

    .line 460
    :pswitch_d
    const-string v8, "video/3gpp"

    .line 461
    .line 462
    :goto_6
    move-object v10, v8

    .line 463
    iget v11, v0, Landroid/media/CamcorderProfile;->videoBitRate:I

    .line 464
    .line 465
    iget v12, v0, Landroid/media/CamcorderProfile;->videoFrameRate:I

    .line 466
    .line 467
    iget v13, v0, Landroid/media/CamcorderProfile;->videoFrameWidth:I

    .line 468
    .line 469
    iget v14, v0, Landroid/media/CamcorderProfile;->videoFrameHeight:I

    .line 470
    .line 471
    new-instance v8, Larh;

    .line 472
    .line 473
    const/16 v17, 0x0

    .line 474
    .line 475
    const/16 v18, 0x0

    .line 476
    .line 477
    const/4 v15, -0x1

    .line 478
    const/16 v16, 0x8

    .line 479
    .line 480
    invoke-direct/range {v8 .. v18}, Larh;-><init>(ILjava/lang/String;IIIIIIII)V

    .line 481
    .line 482
    .line 483
    invoke-interface {v5, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 484
    .line 485
    .line 486
    invoke-static {v3, v6, v7, v5}, Larg;->a(IILjava/util/List;Ljava/util/List;)Larg;

    .line 487
    .line 488
    .line 489
    move-result-object v0

    .line 490
    goto :goto_7

    .line 491
    :cond_b
    move-object v0, v4

    .line 492
    :goto_7
    if-eqz v0, :cond_f

    .line 493
    .line 494
    iget-object v3, v1, Lpz;->f:Lya;

    .line 495
    .line 496
    const-class v5, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;

    .line 497
    .line 498
    invoke-virtual {v3, v5}, Lya;->k(Ljava/lang/Class;)Lase;

    .line 499
    .line 500
    .line 501
    move-result-object v3

    .line 502
    check-cast v3, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;

    .line 503
    .line 504
    if-eqz v3, :cond_f

    .line 505
    .line 506
    iget-object v5, v0, Larg;->a:Ljava/util/List;

    .line 507
    .line 508
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 509
    .line 510
    .line 511
    move-result v6

    .line 512
    if-nez v6, :cond_f

    .line 513
    .line 514
    const/4 v6, 0x0

    .line 515
    invoke-interface {v5, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object v5

    .line 519
    check-cast v5, Larh;

    .line 520
    .line 521
    iget-object v3, v3, Landroidx/camera/camera2/compat/quirk/CamcorderProfileResolutionQuirk;->a:Lacth;

    .line 522
    .line 523
    invoke-interface {v3}, Lacth;->a()Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    move-result-object v3

    .line 527
    check-cast v3, Ljava/util/List;

    .line 528
    .line 529
    invoke-static {v3}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 530
    .line 531
    .line 532
    move-result-object v3

    .line 533
    invoke-virtual {v5}, Larh;->a()Landroid/util/Size;

    .line 534
    .line 535
    .line 536
    move-result-object v5

    .line 537
    invoke-interface {v3, v5}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 538
    .line 539
    .line 540
    move-result v3

    .line 541
    if-nez v3, :cond_f

    .line 542
    .line 543
    if-eqz v2, :cond_d

    .line 544
    .line 545
    const/4 v0, 0x1

    .line 546
    if-ne v2, v0, :cond_10

    .line 547
    .line 548
    sget-object v0, Lare;->a:Ljava/util/List;

    .line 549
    .line 550
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 551
    .line 552
    .line 553
    move-result-object v0

    .line 554
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 555
    .line 556
    .line 557
    move-result v3

    .line 558
    if-eqz v3, :cond_10

    .line 559
    .line 560
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 561
    .line 562
    .line 563
    move-result-object v3

    .line 564
    check-cast v3, Ljava/lang/Integer;

    .line 565
    .line 566
    invoke-static {v3}, Lacyo;->c(Ljava/lang/Object;)V

    .line 567
    .line 568
    .line 569
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 570
    .line 571
    .line 572
    move-result v3

    .line 573
    invoke-virtual {v1, v3}, Lpz;->b(I)Larg;

    .line 574
    .line 575
    .line 576
    move-result-object v3

    .line 577
    if-eqz v3, :cond_c

    .line 578
    .line 579
    move-object v4, v3

    .line 580
    goto :goto_a

    .line 581
    :cond_c
    goto :goto_8

    .line 582
    :cond_d
    sget-object v0, Lare;->a:Ljava/util/List;

    .line 583
    .line 584
    const-string v3, "QUALITY_HIGH_TO_LOW"

    .line 585
    .line 586
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 587
    .line 588
    .line 589
    invoke-static {v0}, Lzws;->ak(Ljava/util/List;)I

    .line 590
    .line 591
    .line 592
    move-result v3

    .line 593
    :goto_9
    if-ltz v3, :cond_10

    .line 594
    .line 595
    invoke-interface {v0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 596
    .line 597
    .line 598
    move-result-object v5

    .line 599
    const-string v6, "get(...)"

    .line 600
    .line 601
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 602
    .line 603
    .line 604
    check-cast v5, Ljava/lang/Number;

    .line 605
    .line 606
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 607
    .line 608
    .line 609
    move-result v5

    .line 610
    invoke-virtual {v1, v5}, Lpz;->b(I)Larg;

    .line 611
    .line 612
    .line 613
    move-result-object v5

    .line 614
    if-eqz v5, :cond_e

    .line 615
    .line 616
    move-object v4, v5

    .line 617
    goto :goto_a

    .line 618
    :cond_e
    add-int/lit8 v3, v3, -0x1

    .line 619
    .line 620
    goto :goto_9

    .line 621
    :cond_f
    move-object v4, v0

    .line 622
    :cond_10
    :goto_a
    iget-object v0, v1, Lpz;->e:Ljava/util/Map;

    .line 623
    .line 624
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 625
    .line 626
    .line 627
    move-result-object v1

    .line 628
    invoke-interface {v0, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 629
    .line 630
    .line 631
    :cond_11
    return-object v4

    .line 632
    nop

    .line 633
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch

    .line 634
    .line 635
    .line 636
    .line 637
    .line 638
    .line 639
    .line 640
    .line 641
    .line 642
    .line 643
    .line 644
    .line 645
    .line 646
    .line 647
    .line 648
    .line 649
    .line 650
    .line 651
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
    .end packed-switch
.end method
