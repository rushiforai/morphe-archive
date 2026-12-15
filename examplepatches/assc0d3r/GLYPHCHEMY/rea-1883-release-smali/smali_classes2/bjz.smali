.class public final Lbjz;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Ljava/util/ArrayList;

.field public final c:Ljava/util/ArrayList;

.field final d:Ljava/util/ArrayList;

.field e:Ljava/lang/CharSequence;

.field f:Ljava/lang/CharSequence;

.field public g:Landroid/app/PendingIntent;

.field public h:I

.field i:Lbka;

.field j:I

.field k:I

.field l:Z

.field public m:Z

.field n:Landroid/os/Bundle;

.field public o:Ljava/lang/String;

.field public final p:Landroid/app/Notification;

.field public final q:Ljava/util/ArrayList;
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation
.end field


# direct methods
.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lbjz;->b:Ljava/util/ArrayList;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lbjz;->c:Ljava/util/ArrayList;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lbjz;->d:Ljava/util/ArrayList;

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    iput-boolean v0, p0, Lbjz;->m:Z

    .line 27
    .line 28
    new-instance v1, Landroid/app/Notification;

    .line 29
    .line 30
    invoke-direct {v1}, Landroid/app/Notification;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Lbjz;->p:Landroid/app/Notification;

    .line 34
    .line 35
    iput-object p1, p0, Lbjz;->a:Landroid/content/Context;

    .line 36
    .line 37
    iput-object p2, p0, Lbjz;->o:Ljava/lang/String;

    .line 38
    .line 39
    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    .line 40
    .line 41
    .line 42
    move-result-wide p1

    .line 43
    iput-wide p1, v1, Landroid/app/Notification;->when:J

    .line 44
    .line 45
    const/4 p1, -0x1

    .line 46
    iput p1, v1, Landroid/app/Notification;->audioStreamType:I

    .line 47
    .line 48
    iput v0, p0, Lbjz;->h:I

    .line 49
    .line 50
    new-instance p1, Ljava/util/ArrayList;

    .line 51
    .line 52
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 53
    .line 54
    .line 55
    iput-object p1, p0, Lbjz;->q:Ljava/util/ArrayList;

    .line 56
    .line 57
    return-void
.end method

.method public static c(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x0

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/16 v1, 0x1400

    .line 10
    .line 11
    if-le v0, v1, :cond_1

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    invoke-interface {p0, v0, v1}, Ljava/lang/CharSequence;->subSequence(II)Ljava/lang/CharSequence;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :cond_1
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()Landroid/app/Notification;
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "Unable to get icon package"

    .line 4
    .line 5
    const-string v3, "IconCompat"

    .line 6
    .line 7
    new-instance v4, Landroid/os/Bundle;

    .line 8
    .line 9
    invoke-direct {v4}, Landroid/os/Bundle;-><init>()V

    .line 10
    .line 11
    .line 12
    iget-object v0, v1, Lbjz;->o:Ljava/lang/String;

    .line 13
    .line 14
    new-instance v5, Landroid/app/Notification$Builder;

    .line 15
    .line 16
    iget-object v6, v1, Lbjz;->a:Landroid/content/Context;

    .line 17
    .line 18
    invoke-direct {v5, v6, v0}, Landroid/app/Notification$Builder;-><init>(Landroid/content/Context;Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget-object v6, v1, Lbjz;->p:Landroid/app/Notification;

    .line 22
    .line 23
    iget-wide v7, v6, Landroid/app/Notification;->when:J

    .line 24
    .line 25
    invoke-virtual {v5, v7, v8}, Landroid/app/Notification$Builder;->setWhen(J)Landroid/app/Notification$Builder;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    iget v7, v6, Landroid/app/Notification;->icon:I

    .line 30
    .line 31
    iget v8, v6, Landroid/app/Notification;->iconLevel:I

    .line 32
    .line 33
    invoke-virtual {v0, v7, v8}, Landroid/app/Notification$Builder;->setSmallIcon(II)Landroid/app/Notification$Builder;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iget-object v7, v6, Landroid/app/Notification;->contentView:Landroid/widget/RemoteViews;

    .line 38
    .line 39
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setContent(Landroid/widget/RemoteViews;)Landroid/app/Notification$Builder;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    iget-object v7, v6, Landroid/app/Notification;->tickerText:Ljava/lang/CharSequence;

    .line 44
    .line 45
    const/4 v8, 0x0

    .line 46
    invoke-virtual {v0, v7, v8}, Landroid/app/Notification$Builder;->setTicker(Ljava/lang/CharSequence;Landroid/widget/RemoteViews;)Landroid/app/Notification$Builder;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    iget-object v7, v6, Landroid/app/Notification;->vibrate:[J

    .line 51
    .line 52
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setVibrate([J)Landroid/app/Notification$Builder;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    iget v7, v6, Landroid/app/Notification;->ledARGB:I

    .line 57
    .line 58
    iget v9, v6, Landroid/app/Notification;->ledOnMS:I

    .line 59
    .line 60
    iget v10, v6, Landroid/app/Notification;->ledOffMS:I

    .line 61
    .line 62
    invoke-virtual {v0, v7, v9, v10}, Landroid/app/Notification$Builder;->setLights(III)Landroid/app/Notification$Builder;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    iget v7, v6, Landroid/app/Notification;->flags:I

    .line 67
    .line 68
    const/4 v9, 0x2

    .line 69
    and-int/2addr v7, v9

    .line 70
    const/4 v11, 0x0

    .line 71
    if-eqz v7, :cond_0

    .line 72
    .line 73
    const/4 v7, 0x1

    .line 74
    goto :goto_0

    .line 75
    :cond_0
    move v7, v11

    .line 76
    :goto_0
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setOngoing(Z)Landroid/app/Notification$Builder;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    iget v7, v6, Landroid/app/Notification;->flags:I

    .line 81
    .line 82
    and-int/lit8 v7, v7, 0x8

    .line 83
    .line 84
    if-eqz v7, :cond_1

    .line 85
    .line 86
    const/4 v7, 0x1

    .line 87
    goto :goto_1

    .line 88
    :cond_1
    move v7, v11

    .line 89
    :goto_1
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setOnlyAlertOnce(Z)Landroid/app/Notification$Builder;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    iget v7, v6, Landroid/app/Notification;->flags:I

    .line 94
    .line 95
    and-int/lit8 v7, v7, 0x10

    .line 96
    .line 97
    if-eqz v7, :cond_2

    .line 98
    .line 99
    const/4 v7, 0x1

    .line 100
    goto :goto_2

    .line 101
    :cond_2
    move v7, v11

    .line 102
    :goto_2
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setAutoCancel(Z)Landroid/app/Notification$Builder;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    iget v7, v6, Landroid/app/Notification;->defaults:I

    .line 107
    .line 108
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setDefaults(I)Landroid/app/Notification$Builder;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    iget-object v7, v1, Lbjz;->e:Ljava/lang/CharSequence;

    .line 113
    .line 114
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 115
    .line 116
    .line 117
    move-result-object v0

    .line 118
    iget-object v7, v1, Lbjz;->f:Ljava/lang/CharSequence;

    .line 119
    .line 120
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setContentText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    invoke-virtual {v0, v8}, Landroid/app/Notification$Builder;->setContentInfo(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    iget-object v7, v1, Lbjz;->g:Landroid/app/PendingIntent;

    .line 129
    .line 130
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setContentIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    iget-object v7, v6, Landroid/app/Notification;->deleteIntent:Landroid/app/PendingIntent;

    .line 135
    .line 136
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setDeleteIntent(Landroid/app/PendingIntent;)Landroid/app/Notification$Builder;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    iget v7, v6, Landroid/app/Notification;->flags:I

    .line 141
    .line 142
    and-int/lit16 v7, v7, 0x80

    .line 143
    .line 144
    if-eqz v7, :cond_3

    .line 145
    .line 146
    const/4 v7, 0x1

    .line 147
    goto :goto_3

    .line 148
    :cond_3
    move v7, v11

    .line 149
    :goto_3
    invoke-virtual {v0, v8, v7}, Landroid/app/Notification$Builder;->setFullScreenIntent(Landroid/app/PendingIntent;Z)Landroid/app/Notification$Builder;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-virtual {v0, v11}, Landroid/app/Notification$Builder;->setNumber(I)Landroid/app/Notification$Builder;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    iget v7, v1, Lbjz;->j:I

    .line 158
    .line 159
    iget v12, v1, Lbjz;->k:I

    .line 160
    .line 161
    iget-boolean v13, v1, Lbjz;->l:Z

    .line 162
    .line 163
    invoke-virtual {v0, v7, v12, v13}, Landroid/app/Notification$Builder;->setProgress(IIZ)Landroid/app/Notification$Builder;

    .line 164
    .line 165
    .line 166
    invoke-virtual {v5, v8}, Landroid/app/Notification$Builder;->setLargeIcon(Landroid/graphics/drawable/Icon;)Landroid/app/Notification$Builder;

    .line 167
    .line 168
    .line 169
    invoke-virtual {v5, v8}, Landroid/app/Notification$Builder;->setSubText(Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 170
    .line 171
    .line 172
    move-result-object v0

    .line 173
    invoke-virtual {v0, v11}, Landroid/app/Notification$Builder;->setUsesChronometer(Z)Landroid/app/Notification$Builder;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    iget v7, v1, Lbjz;->h:I

    .line 178
    .line 179
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setPriority(I)Landroid/app/Notification$Builder;

    .line 180
    .line 181
    .line 182
    iget-object v7, v1, Lbjz;->b:Ljava/util/ArrayList;

    .line 183
    .line 184
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 185
    .line 186
    .line 187
    move-result v12

    .line 188
    move v13, v11

    .line 189
    :goto_4
    const-string v15, "android.support.allowGeneratedReplies"

    .line 190
    .line 191
    if-ge v13, v12, :cond_10

    .line 192
    .line 193
    invoke-interface {v7, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v0

    .line 197
    move/from16 v16, v11

    .line 198
    .line 199
    move-object v11, v0

    .line 200
    check-cast v11, Lbjx;

    .line 201
    .line 202
    invoke-virtual {v11}, Lbjx;->a()Landroidx/core/graphics/drawable/IconCompat;

    .line 203
    .line 204
    .line 205
    move-result-object v10

    .line 206
    new-instance v9, Landroid/app/Notification$Action$Builder;

    .line 207
    .line 208
    if-eqz v10, :cond_a

    .line 209
    .line 210
    iget v0, v10, Landroidx/core/graphics/drawable/IconCompat;->b:I

    .line 211
    .line 212
    packed-switch v0, :pswitch_data_0

    .line 213
    .line 214
    .line 215
    :pswitch_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 216
    .line 217
    const-string v1, "Unknown type"

    .line 218
    .line 219
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    throw v0

    .line 223
    :pswitch_1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 224
    .line 225
    const/16 v8, 0x1e

    .line 226
    .line 227
    if-lt v0, v8, :cond_4

    .line 228
    .line 229
    invoke-virtual {v10}, Landroidx/core/graphics/drawable/IconCompat;->b()Landroid/net/Uri;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline0;->m(Landroid/net/Uri;)Landroid/graphics/drawable/Icon;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    goto :goto_5

    .line 238
    :cond_4
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 239
    .line 240
    invoke-virtual {v10}, Landroidx/core/graphics/drawable/IconCompat;->b()Landroid/net/Uri;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 245
    .line 246
    .line 247
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v1

    .line 251
    const-string v2, "Context is required to resolve the file uri of the icon: "

    .line 252
    .line 253
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    throw v0

    .line 261
    :pswitch_2
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->c:Ljava/lang/Object;

    .line 262
    .line 263
    check-cast v0, Landroid/graphics/Bitmap;

    .line 264
    .line 265
    invoke-static {v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/Bitmap;)Landroid/graphics/drawable/Icon;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    goto :goto_5

    .line 270
    :pswitch_3
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->c:Ljava/lang/Object;

    .line 271
    .line 272
    check-cast v0, Ljava/lang/String;

    .line 273
    .line 274
    invoke-static {v0}, Landroid/graphics/drawable/Icon;->createWithContentUri(Ljava/lang/String;)Landroid/graphics/drawable/Icon;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    goto :goto_5

    .line 279
    :pswitch_4
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->c:Ljava/lang/Object;

    .line 280
    .line 281
    check-cast v0, [B

    .line 282
    .line 283
    iget v8, v10, Landroidx/core/graphics/drawable/IconCompat;->f:I

    .line 284
    .line 285
    iget v14, v10, Landroidx/core/graphics/drawable/IconCompat;->g:I

    .line 286
    .line 287
    invoke-static {v0, v8, v14}, Landroid/graphics/drawable/Icon;->createWithData([BII)Landroid/graphics/drawable/Icon;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    :goto_5
    move-object/from16 v18, v7

    .line 292
    .line 293
    goto/16 :goto_b

    .line 294
    .line 295
    :pswitch_5
    const/4 v8, -0x1

    .line 296
    if-ne v0, v8, :cond_6

    .line 297
    .line 298
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->c:Ljava/lang/Object;

    .line 299
    .line 300
    sget v8, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 301
    .line 302
    const/16 v14, 0x1c

    .line 303
    .line 304
    if-lt v8, v14, :cond_5

    .line 305
    .line 306
    check-cast v0, Landroid/graphics/drawable/Icon;

    .line 307
    .line 308
    invoke-static {v0}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/drawable/Icon;)Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v0

    .line 312
    move-object/from16 v18, v7

    .line 313
    .line 314
    goto :goto_a

    .line 315
    :cond_5
    :try_start_0
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 316
    .line 317
    .line 318
    move-result-object v8

    .line 319
    const-string v14, "getResPackage"
    :try_end_0
    .catch Ljava/lang/IllegalAccessException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_3

    .line 320
    .line 321
    move-object/from16 v18, v7

    .line 322
    .line 323
    const/4 v7, 0x0

    .line 324
    :try_start_1
    invoke-virtual {v8, v14, v7}, Ljava/lang/Class;->getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;

    .line 325
    .line 326
    .line 327
    move-result-object v8

    .line 328
    invoke-virtual {v8, v0, v7}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    check-cast v0, Ljava/lang/String;
    :try_end_1
    .catch Ljava/lang/IllegalAccessException; {:try_start_1 .. :try_end_1} :catch_2
    .catch Ljava/lang/reflect/InvocationTargetException; {:try_start_1 .. :try_end_1} :catch_1
    .catch Ljava/lang/NoSuchMethodException; {:try_start_1 .. :try_end_1} :catch_0

    .line 333
    .line 334
    goto :goto_a

    .line 335
    :catch_0
    move-exception v0

    .line 336
    goto :goto_6

    .line 337
    :catch_1
    move-exception v0

    .line 338
    goto :goto_7

    .line 339
    :catch_2
    move-exception v0

    .line 340
    goto :goto_8

    .line 341
    :catch_3
    move-exception v0

    .line 342
    move-object/from16 v18, v7

    .line 343
    .line 344
    :goto_6
    invoke-static {v3, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 345
    .line 346
    .line 347
    goto :goto_9

    .line 348
    :catch_4
    move-exception v0

    .line 349
    move-object/from16 v18, v7

    .line 350
    .line 351
    :goto_7
    invoke-static {v3, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 352
    .line 353
    .line 354
    goto :goto_9

    .line 355
    :catch_5
    move-exception v0

    .line 356
    move-object/from16 v18, v7

    .line 357
    .line 358
    :goto_8
    invoke-static {v3, v2, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 359
    .line 360
    .line 361
    :goto_9
    const/4 v0, 0x0

    .line 362
    goto :goto_a

    .line 363
    :cond_6
    move-object/from16 v18, v7

    .line 364
    .line 365
    const/4 v7, 0x2

    .line 366
    if-ne v0, v7, :cond_8

    .line 367
    .line 368
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->k:Ljava/lang/String;

    .line 369
    .line 370
    if-eqz v0, :cond_7

    .line 371
    .line 372
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 373
    .line 374
    .line 375
    move-result v0

    .line 376
    if-nez v0, :cond_7

    .line 377
    .line 378
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->k:Ljava/lang/String;

    .line 379
    .line 380
    goto :goto_a

    .line 381
    :cond_7
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->c:Ljava/lang/Object;

    .line 382
    .line 383
    check-cast v0, Ljava/lang/String;

    .line 384
    .line 385
    const-string v14, ":"

    .line 386
    .line 387
    invoke-virtual {v0, v14, v8}, Ljava/lang/String;->split(Ljava/lang/String;I)[Ljava/lang/String;

    .line 388
    .line 389
    .line 390
    move-result-object v0

    .line 391
    aget-object v0, v0, v16

    .line 392
    .line 393
    :goto_a
    iget v8, v10, Landroidx/core/graphics/drawable/IconCompat;->f:I

    .line 394
    .line 395
    invoke-static {v0, v8}, Landroid/graphics/drawable/Icon;->createWithResource(Ljava/lang/String;I)Landroid/graphics/drawable/Icon;

    .line 396
    .line 397
    .line 398
    move-result-object v0

    .line 399
    goto :goto_b

    .line 400
    :cond_8
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 401
    .line 402
    invoke-static {v10}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    invoke-virtual {v10}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 406
    .line 407
    .line 408
    move-result-object v1

    .line 409
    const-string v2, "called getResPackage() on "

    .line 410
    .line 411
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 412
    .line 413
    .line 414
    move-result-object v1

    .line 415
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 416
    .line 417
    .line 418
    throw v0

    .line 419
    :pswitch_6
    move-object/from16 v18, v7

    .line 420
    .line 421
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->c:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast v0, Landroid/graphics/Bitmap;

    .line 424
    .line 425
    invoke-static {v0}, Landroid/graphics/drawable/Icon;->createWithBitmap(Landroid/graphics/Bitmap;)Landroid/graphics/drawable/Icon;

    .line 426
    .line 427
    .line 428
    move-result-object v0

    .line 429
    :goto_b
    iget-object v8, v10, Landroidx/core/graphics/drawable/IconCompat;->h:Landroid/content/res/ColorStateList;

    .line 430
    .line 431
    if-eqz v8, :cond_9

    .line 432
    .line 433
    invoke-virtual {v0, v8}, Landroid/graphics/drawable/Icon;->setTintList(Landroid/content/res/ColorStateList;)Landroid/graphics/drawable/Icon;

    .line 434
    .line 435
    .line 436
    :cond_9
    iget-object v8, v10, Landroidx/core/graphics/drawable/IconCompat;->i:Landroid/graphics/PorterDuff$Mode;

    .line 437
    .line 438
    sget-object v10, Landroidx/core/graphics/drawable/IconCompat;->a:Landroid/graphics/PorterDuff$Mode;

    .line 439
    .line 440
    if-eq v8, v10, :cond_b

    .line 441
    .line 442
    invoke-virtual {v0, v8}, Landroid/graphics/drawable/Icon;->setTintMode(Landroid/graphics/PorterDuff$Mode;)Landroid/graphics/drawable/Icon;

    .line 443
    .line 444
    .line 445
    goto :goto_c

    .line 446
    :pswitch_7
    move-object/from16 v18, v7

    .line 447
    .line 448
    iget-object v0, v10, Landroidx/core/graphics/drawable/IconCompat;->c:Ljava/lang/Object;

    .line 449
    .line 450
    check-cast v0, Landroid/graphics/drawable/Icon;

    .line 451
    .line 452
    goto :goto_c

    .line 453
    :cond_a
    move-object/from16 v18, v7

    .line 454
    .line 455
    const/4 v0, 0x0

    .line 456
    :cond_b
    :goto_c
    iget-object v8, v11, Lbjx;->e:Ljava/lang/CharSequence;

    .line 457
    .line 458
    iget-object v10, v11, Lbjx;->f:Landroid/app/PendingIntent;

    .line 459
    .line 460
    invoke-direct {v9, v0, v8, v10}, Landroid/app/Notification$Action$Builder;-><init>(Landroid/graphics/drawable/Icon;Ljava/lang/CharSequence;Landroid/app/PendingIntent;)V

    .line 461
    .line 462
    .line 463
    iget-object v0, v11, Lbjx;->g:[Lbjl;

    .line 464
    .line 465
    iget-object v0, v11, Lbjx;->a:Landroid/os/Bundle;

    .line 466
    .line 467
    new-instance v8, Landroid/os/Bundle;

    .line 468
    .line 469
    invoke-direct {v8, v0}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V

    .line 470
    .line 471
    .line 472
    iget-boolean v0, v11, Lbjx;->b:Z

    .line 473
    .line 474
    const/4 v10, 0x1

    .line 475
    invoke-virtual {v8, v15, v10}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 476
    .line 477
    .line 478
    iget-boolean v0, v11, Lbjx;->b:Z

    .line 479
    .line 480
    invoke-static {v9, v10}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/Notification$Action$Builder;Z)Landroid/app/Notification$Action$Builder;

    .line 481
    .line 482
    .line 483
    const-string v0, "android.support.action.semanticAction"

    .line 484
    .line 485
    move/from16 v10, v16

    .line 486
    .line 487
    invoke-virtual {v8, v0, v10}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 488
    .line 489
    .line 490
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 491
    .line 492
    const/16 v14, 0x1c

    .line 493
    .line 494
    if-lt v0, v14, :cond_c

    .line 495
    .line 496
    invoke-static {v9, v10}, Lfe$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/Notification$Action$Builder;I)Landroid/app/Notification$Action$Builder;

    .line 497
    .line 498
    .line 499
    :cond_c
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 500
    .line 501
    const/16 v14, 0x1d

    .line 502
    .line 503
    if-lt v0, v14, :cond_d

    .line 504
    .line 505
    invoke-static {v9, v10}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/Notification$Action$Builder;Z)Landroid/app/Notification$Action$Builder;

    .line 506
    .line 507
    .line 508
    :cond_d
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 509
    .line 510
    const/16 v14, 0x1f

    .line 511
    .line 512
    if-lt v0, v14, :cond_e

    .line 513
    .line 514
    invoke-static {v9, v10}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/Notification$Action$Builder;Z)Landroid/app/Notification$Action$Builder;

    .line 515
    .line 516
    .line 517
    :cond_e
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 518
    .line 519
    const/16 v14, 0x25

    .line 520
    .line 521
    if-lt v0, v14, :cond_f

    .line 522
    .line 523
    invoke-static {v9, v10}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/Notification$Action$Builder;I)Landroid/app/Notification$Action$Builder;

    .line 524
    .line 525
    .line 526
    invoke-static {v9, v10}, Lvj$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/app/Notification$Action$Builder;I)Landroid/app/Notification$Action$Builder;

    .line 527
    .line 528
    .line 529
    :cond_f
    iget-boolean v0, v11, Lbjx;->c:Z

    .line 530
    .line 531
    const-string v10, "android.support.action.showsUserInterface"

    .line 532
    .line 533
    invoke-virtual {v8, v10, v0}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 534
    .line 535
    .line 536
    invoke-virtual {v9, v8}, Landroid/app/Notification$Action$Builder;->addExtras(Landroid/os/Bundle;)Landroid/app/Notification$Action$Builder;

    .line 537
    .line 538
    .line 539
    invoke-virtual {v9}, Landroid/app/Notification$Action$Builder;->build()Landroid/app/Notification$Action;

    .line 540
    .line 541
    .line 542
    move-result-object v0

    .line 543
    invoke-virtual {v5, v0}, Landroid/app/Notification$Builder;->addAction(Landroid/app/Notification$Action;)Landroid/app/Notification$Builder;

    .line 544
    .line 545
    .line 546
    add-int/lit8 v13, v13, 0x1

    .line 547
    .line 548
    move-object/from16 v7, v18

    .line 549
    .line 550
    const/4 v11, 0x0

    .line 551
    goto/16 :goto_4

    .line 552
    .line 553
    :cond_10
    iget-object v0, v1, Lbjz;->n:Landroid/os/Bundle;

    .line 554
    .line 555
    if-eqz v0, :cond_11

    .line 556
    .line 557
    invoke-virtual {v4, v0}, Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V

    .line 558
    .line 559
    .line 560
    :cond_11
    const/4 v10, 0x1

    .line 561
    invoke-virtual {v5, v10}, Landroid/app/Notification$Builder;->setShowWhen(Z)Landroid/app/Notification$Builder;

    .line 562
    .line 563
    .line 564
    iget-boolean v0, v1, Lbjz;->m:Z

    .line 565
    .line 566
    invoke-virtual {v5, v0}, Landroid/app/Notification$Builder;->setLocalOnly(Z)Landroid/app/Notification$Builder;

    .line 567
    .line 568
    .line 569
    const/4 v7, 0x0

    .line 570
    invoke-virtual {v5, v7}, Landroid/app/Notification$Builder;->setGroup(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 571
    .line 572
    .line 573
    invoke-virtual {v5, v7}, Landroid/app/Notification$Builder;->setSortKey(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 574
    .line 575
    .line 576
    const/4 v10, 0x0

    .line 577
    invoke-virtual {v5, v10}, Landroid/app/Notification$Builder;->setGroupSummary(Z)Landroid/app/Notification$Builder;

    .line 578
    .line 579
    .line 580
    invoke-virtual {v5, v7}, Landroid/app/Notification$Builder;->setCategory(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 581
    .line 582
    .line 583
    invoke-virtual {v5, v10}, Landroid/app/Notification$Builder;->setColor(I)Landroid/app/Notification$Builder;

    .line 584
    .line 585
    .line 586
    invoke-virtual {v5, v10}, Landroid/app/Notification$Builder;->setVisibility(I)Landroid/app/Notification$Builder;

    .line 587
    .line 588
    .line 589
    invoke-virtual {v5, v7}, Landroid/app/Notification$Builder;->setPublicVersion(Landroid/app/Notification;)Landroid/app/Notification$Builder;

    .line 590
    .line 591
    .line 592
    iget-object v0, v6, Landroid/app/Notification;->sound:Landroid/net/Uri;

    .line 593
    .line 594
    iget-object v2, v6, Landroid/app/Notification;->audioAttributes:Landroid/media/AudioAttributes;

    .line 595
    .line 596
    invoke-virtual {v5, v0, v2}, Landroid/app/Notification$Builder;->setSound(Landroid/net/Uri;Landroid/media/AudioAttributes;)Landroid/app/Notification$Builder;

    .line 597
    .line 598
    .line 599
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 600
    .line 601
    const/16 v14, 0x1c

    .line 602
    .line 603
    if-ge v0, v14, :cond_13

    .line 604
    .line 605
    iget-object v0, v1, Lbjz;->c:Ljava/util/ArrayList;

    .line 606
    .line 607
    new-instance v2, Ljava/util/ArrayList;

    .line 608
    .line 609
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 610
    .line 611
    .line 612
    move-result v3

    .line 613
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 614
    .line 615
    .line 616
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 617
    .line 618
    .line 619
    move-result-object v0

    .line 620
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 621
    .line 622
    .line 623
    move-result v3

    .line 624
    if-nez v3, :cond_12

    .line 625
    .line 626
    iget-object v0, v1, Lbjz;->q:Ljava/util/ArrayList;

    .line 627
    .line 628
    new-instance v3, Lazq;

    .line 629
    .line 630
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 631
    .line 632
    .line 633
    move-result v6

    .line 634
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 635
    .line 636
    .line 637
    move-result v7

    .line 638
    add-int/2addr v6, v7

    .line 639
    invoke-direct {v3, v6}, Lazq;-><init>(I)V

    .line 640
    .line 641
    .line 642
    invoke-virtual {v3, v2}, Lazq;->addAll(Ljava/util/Collection;)Z

    .line 643
    .line 644
    .line 645
    invoke-virtual {v3, v0}, Lazq;->addAll(Ljava/util/Collection;)Z

    .line 646
    .line 647
    .line 648
    new-instance v0, Ljava/util/ArrayList;

    .line 649
    .line 650
    invoke-direct {v0, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 651
    .line 652
    .line 653
    goto :goto_d

    .line 654
    :cond_12
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 655
    .line 656
    .line 657
    move-result-object v0

    .line 658
    check-cast v0, Lbkh;

    .line 659
    .line 660
    const/16 v17, 0x0

    .line 661
    .line 662
    throw v17

    .line 663
    :cond_13
    iget-object v0, v1, Lbjz;->q:Ljava/util/ArrayList;

    .line 664
    .line 665
    :goto_d
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 666
    .line 667
    .line 668
    move-result v2

    .line 669
    if-nez v2, :cond_14

    .line 670
    .line 671
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 672
    .line 673
    .line 674
    move-result-object v0

    .line 675
    :goto_e
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 676
    .line 677
    .line 678
    move-result v2

    .line 679
    if-eqz v2, :cond_14

    .line 680
    .line 681
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 682
    .line 683
    .line 684
    move-result-object v2

    .line 685
    check-cast v2, Ljava/lang/String;

    .line 686
    .line 687
    invoke-virtual {v5, v2}, Landroid/app/Notification$Builder;->addPerson(Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 688
    .line 689
    .line 690
    goto :goto_e

    .line 691
    :cond_14
    iget-object v0, v1, Lbjz;->d:Ljava/util/ArrayList;

    .line 692
    .line 693
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 694
    .line 695
    .line 696
    move-result v0

    .line 697
    if-lez v0, :cond_18

    .line 698
    .line 699
    invoke-virtual {v1}, Lbjz;->b()Landroid/os/Bundle;

    .line 700
    .line 701
    .line 702
    move-result-object v0

    .line 703
    const-string v2, "android.car.EXTENSIONS"

    .line 704
    .line 705
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 706
    .line 707
    .line 708
    move-result-object v0

    .line 709
    if-nez v0, :cond_15

    .line 710
    .line 711
    new-instance v0, Landroid/os/Bundle;

    .line 712
    .line 713
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 714
    .line 715
    .line 716
    :cond_15
    new-instance v3, Landroid/os/Bundle;

    .line 717
    .line 718
    invoke-direct {v3, v0}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V

    .line 719
    .line 720
    .line 721
    new-instance v6, Landroid/os/Bundle;

    .line 722
    .line 723
    invoke-direct {v6}, Landroid/os/Bundle;-><init>()V

    .line 724
    .line 725
    .line 726
    const/4 v10, 0x0

    .line 727
    :goto_f
    iget-object v7, v1, Lbjz;->d:Ljava/util/ArrayList;

    .line 728
    .line 729
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 730
    .line 731
    .line 732
    move-result v7

    .line 733
    if-ge v10, v7, :cond_17

    .line 734
    .line 735
    iget-object v7, v1, Lbjz;->d:Ljava/util/ArrayList;

    .line 736
    .line 737
    invoke-static {v10}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 738
    .line 739
    .line 740
    move-result-object v8

    .line 741
    invoke-virtual {v7, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 742
    .line 743
    .line 744
    move-result-object v7

    .line 745
    check-cast v7, Lbjx;

    .line 746
    .line 747
    new-instance v9, Landroid/os/Bundle;

    .line 748
    .line 749
    invoke-direct {v9}, Landroid/os/Bundle;-><init>()V

    .line 750
    .line 751
    .line 752
    invoke-virtual {v7}, Lbjx;->a()Landroidx/core/graphics/drawable/IconCompat;

    .line 753
    .line 754
    .line 755
    move-result-object v11

    .line 756
    if-eqz v11, :cond_16

    .line 757
    .line 758
    invoke-virtual {v11}, Landroidx/core/graphics/drawable/IconCompat;->a()I

    .line 759
    .line 760
    .line 761
    move-result v11

    .line 762
    goto :goto_10

    .line 763
    :cond_16
    const/4 v11, 0x0

    .line 764
    :goto_10
    const-string v12, "icon"

    .line 765
    .line 766
    invoke-virtual {v9, v12, v11}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 767
    .line 768
    .line 769
    iget-object v11, v7, Lbjx;->e:Ljava/lang/CharSequence;

    .line 770
    .line 771
    const-string v12, "title"

    .line 772
    .line 773
    invoke-virtual {v9, v12, v11}, Landroid/os/Bundle;->putCharSequence(Ljava/lang/String;Ljava/lang/CharSequence;)V

    .line 774
    .line 775
    .line 776
    iget-object v11, v7, Lbjx;->f:Landroid/app/PendingIntent;

    .line 777
    .line 778
    const-string v12, "actionIntent"

    .line 779
    .line 780
    invoke-virtual {v9, v12, v11}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 781
    .line 782
    .line 783
    iget-object v11, v7, Lbjx;->a:Landroid/os/Bundle;

    .line 784
    .line 785
    new-instance v12, Landroid/os/Bundle;

    .line 786
    .line 787
    invoke-direct {v12, v11}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V

    .line 788
    .line 789
    .line 790
    iget-boolean v11, v7, Lbjx;->b:Z

    .line 791
    .line 792
    const/4 v11, 0x1

    .line 793
    invoke-virtual {v12, v15, v11}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 794
    .line 795
    .line 796
    const-string v11, "extras"

    .line 797
    .line 798
    invoke-virtual {v9, v11, v12}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 799
    .line 800
    .line 801
    iget-object v11, v7, Lbjx;->g:[Lbjl;

    .line 802
    .line 803
    const-string v11, "remoteInputs"

    .line 804
    .line 805
    const/4 v12, 0x0

    .line 806
    invoke-virtual {v9, v11, v12}, Landroid/os/Bundle;->putParcelableArray(Ljava/lang/String;[Landroid/os/Parcelable;)V

    .line 807
    .line 808
    .line 809
    iget-boolean v7, v7, Lbjx;->c:Z

    .line 810
    .line 811
    const-string v11, "showsUserInterface"

    .line 812
    .line 813
    invoke-virtual {v9, v11, v7}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 814
    .line 815
    .line 816
    const-string v7, "semanticAction"

    .line 817
    .line 818
    const/4 v11, 0x0

    .line 819
    invoke-virtual {v9, v7, v11}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 820
    .line 821
    .line 822
    invoke-virtual {v6, v8, v9}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 823
    .line 824
    .line 825
    add-int/lit8 v10, v10, 0x1

    .line 826
    .line 827
    goto :goto_f

    .line 828
    :cond_17
    const-string v7, "invisible_actions"

    .line 829
    .line 830
    invoke-virtual {v0, v7, v6}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 831
    .line 832
    .line 833
    invoke-virtual {v3, v7, v6}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 834
    .line 835
    .line 836
    invoke-virtual {v1}, Lbjz;->b()Landroid/os/Bundle;

    .line 837
    .line 838
    .line 839
    move-result-object v6

    .line 840
    invoke-virtual {v6, v2, v0}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 841
    .line 842
    .line 843
    invoke-virtual {v4, v2, v3}, Landroid/os/Bundle;->putBundle(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 844
    .line 845
    .line 846
    :cond_18
    iget-object v0, v1, Lbjz;->n:Landroid/os/Bundle;

    .line 847
    .line 848
    invoke-virtual {v5, v0}, Landroid/app/Notification$Builder;->setExtras(Landroid/os/Bundle;)Landroid/app/Notification$Builder;

    .line 849
    .line 850
    .line 851
    const/4 v7, 0x0

    .line 852
    invoke-static {v5, v7}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/Notification$Builder;[Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 853
    .line 854
    .line 855
    const/4 v10, 0x0

    .line 856
    invoke-static {v5, v10}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/app/Notification$Builder;I)Landroid/app/Notification$Builder;

    .line 857
    .line 858
    .line 859
    invoke-static {v5, v7}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/Notification$Builder;Ljava/lang/CharSequence;)Landroid/app/Notification$Builder;

    .line 860
    .line 861
    .line 862
    invoke-static {v5, v7}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/Notification$Builder;Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 863
    .line 864
    .line 865
    const-wide/16 v2, 0x0

    .line 866
    .line 867
    invoke-static {v5, v2, v3}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/Notification$Builder;J)Landroid/app/Notification$Builder;

    .line 868
    .line 869
    .line 870
    invoke-static {v5, v10}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/app/Notification$Builder;I)Landroid/app/Notification$Builder;

    .line 871
    .line 872
    .line 873
    iget-object v0, v1, Lbjz;->o:Ljava/lang/String;

    .line 874
    .line 875
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 876
    .line 877
    .line 878
    move-result v0

    .line 879
    if-nez v0, :cond_19

    .line 880
    .line 881
    invoke-virtual {v5, v7}, Landroid/app/Notification$Builder;->setSound(Landroid/net/Uri;)Landroid/app/Notification$Builder;

    .line 882
    .line 883
    .line 884
    move-result-object v0

    .line 885
    invoke-virtual {v0, v10}, Landroid/app/Notification$Builder;->setDefaults(I)Landroid/app/Notification$Builder;

    .line 886
    .line 887
    .line 888
    move-result-object v0

    .line 889
    invoke-virtual {v0, v10, v10, v10}, Landroid/app/Notification$Builder;->setLights(III)Landroid/app/Notification$Builder;

    .line 890
    .line 891
    .line 892
    move-result-object v0

    .line 893
    invoke-virtual {v0, v7}, Landroid/app/Notification$Builder;->setVibrate([J)Landroid/app/Notification$Builder;

    .line 894
    .line 895
    .line 896
    :cond_19
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 897
    .line 898
    const/16 v14, 0x1c

    .line 899
    .line 900
    if-lt v0, v14, :cond_1a

    .line 901
    .line 902
    iget-object v0, v1, Lbjz;->c:Ljava/util/ArrayList;

    .line 903
    .line 904
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 905
    .line 906
    .line 907
    move-result v2

    .line 908
    if-lez v2, :cond_1a

    .line 909
    .line 910
    invoke-interface {v0, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 911
    .line 912
    .line 913
    move-result-object v0

    .line 914
    check-cast v0, Lbkh;

    .line 915
    .line 916
    throw v7

    .line 917
    :cond_1a
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 918
    .line 919
    const/16 v14, 0x1d

    .line 920
    .line 921
    if-lt v0, v14, :cond_1b

    .line 922
    .line 923
    const/4 v10, 0x1

    .line 924
    invoke-static {v5, v10}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/Notification$Builder;Z)Landroid/app/Notification$Builder;

    .line 925
    .line 926
    .line 927
    invoke-static {v5, v7}, Lck$$ExternalSyntheticApiModelOutline0;->m(Landroid/app/Notification$Builder;Landroid/app/Notification$BubbleMetadata;)Landroid/app/Notification$Builder;

    .line 928
    .line 929
    .line 930
    :cond_1b
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 931
    .line 932
    const/16 v2, 0x24

    .line 933
    .line 934
    if-lt v0, v2, :cond_1c

    .line 935
    .line 936
    invoke-static {v5, v7}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/app/Notification$Builder;Ljava/lang/String;)Landroid/app/Notification$Builder;

    .line 937
    .line 938
    .line 939
    :cond_1c
    iget-object v0, v1, Lbjz;->i:Lbka;

    .line 940
    .line 941
    if-eqz v0, :cond_1d

    .line 942
    .line 943
    new-instance v1, Landroid/app/Notification$BigTextStyle;

    .line 944
    .line 945
    invoke-direct {v1, v5}, Landroid/app/Notification$BigTextStyle;-><init>(Landroid/app/Notification$Builder;)V

    .line 946
    .line 947
    .line 948
    invoke-virtual {v1, v7}, Landroid/app/Notification$BigTextStyle;->setBigContentTitle(Ljava/lang/CharSequence;)Landroid/app/Notification$BigTextStyle;

    .line 949
    .line 950
    .line 951
    move-result-object v1

    .line 952
    move-object v2, v0

    .line 953
    check-cast v2, Lbjy;

    .line 954
    .line 955
    iget-object v2, v2, Lbjy;->a:Ljava/lang/CharSequence;

    .line 956
    .line 957
    invoke-virtual {v1, v2}, Landroid/app/Notification$BigTextStyle;->bigText(Ljava/lang/CharSequence;)Landroid/app/Notification$BigTextStyle;

    .line 958
    .line 959
    .line 960
    :cond_1d
    invoke-virtual {v5}, Landroid/app/Notification$Builder;->build()Landroid/app/Notification;

    .line 961
    .line 962
    .line 963
    move-result-object v1

    .line 964
    if-eqz v0, :cond_1e

    .line 965
    .line 966
    iget-object v0, v1, Landroid/app/Notification;->extras:Landroid/os/Bundle;

    .line 967
    .line 968
    if-eqz v0, :cond_1e

    .line 969
    .line 970
    const-string v2, "androidx.core.app.extra.COMPAT_TEMPLATE"

    .line 971
    .line 972
    const-string v3, "androidx.core.app.NotificationCompat$BigTextStyle"

    .line 973
    .line 974
    invoke-virtual {v0, v2, v3}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 975
    .line 976
    .line 977
    :cond_1e
    return-object v1

    .line 978
    nop

    .line 979
    :pswitch_data_0
    .packed-switch -0x1
        :pswitch_7
        :pswitch_0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
    .end packed-switch
.end method

.method public final b()Landroid/os/Bundle;
    .locals 1

    .line 1
    iget-object v0, p0, Lbjz;->n:Landroid/os/Bundle;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/os/Bundle;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lbjz;->n:Landroid/os/Bundle;

    .line 11
    .line 12
    :cond_0
    return-object v0
.end method

.method public final d(ILjava/lang/CharSequence;Landroid/app/PendingIntent;)V
    .locals 2

    .line 1
    new-instance v0, Lbjx;

    .line 2
    .line 3
    invoke-static {p1}, Landroidx/core/graphics/drawable/IconCompat;->c(I)Landroidx/core/graphics/drawable/IconCompat;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance v1, Landroid/os/Bundle;

    .line 8
    .line 9
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-direct {v0, p1, p2, p3, v1}, Lbjx;-><init>(Landroidx/core/graphics/drawable/IconCompat;Ljava/lang/CharSequence;Landroid/app/PendingIntent;Landroid/os/Bundle;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lbjz;->b:Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final e(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lbjz;->c(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lbjz;->f:Ljava/lang/CharSequence;

    .line 6
    .line 7
    return-void
.end method

.method public final f(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lbjz;->c(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    iput-object p1, p0, Lbjz;->e:Ljava/lang/CharSequence;

    .line 6
    .line 7
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    iget-object p0, p0, Lbjz;->p:Landroid/app/Notification;

    .line 2
    .line 3
    iget v0, p0, Landroid/app/Notification;->flags:I

    .line 4
    .line 5
    or-int/lit8 v0, v0, 0x10

    .line 6
    .line 7
    iput v0, p0, Landroid/app/Notification;->flags:I

    .line 8
    .line 9
    return-void
.end method

.method public final h(IIZ)V
    .locals 0

    .line 1
    iput p1, p0, Lbjz;->j:I

    .line 2
    .line 3
    iput p2, p0, Lbjz;->k:I

    .line 4
    .line 5
    iput-boolean p3, p0, Lbjz;->l:Z

    .line 6
    .line 7
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    iget-object p0, p0, Lbjz;->p:Landroid/app/Notification;

    .line 2
    .line 3
    iput p1, p0, Landroid/app/Notification;->icon:I

    .line 4
    .line 5
    return-void
.end method

.method public final j(Lbka;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lbjz;->i:Lbka;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput-object p1, p0, Lbjz;->i:Lbka;

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object v0, p1, Lbka;->b:Lbjz;

    .line 10
    .line 11
    if-eq v0, p0, :cond_0

    .line 12
    .line 13
    iput-object p0, p1, Lbka;->b:Lbjz;

    .line 14
    .line 15
    iget-object p0, p1, Lbka;->b:Lbjz;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0, p1}, Lbjz;->j(Lbka;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method
