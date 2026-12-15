.class public final Lblz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final synthetic a:I

.field private static final b:Lbaj;

.field private static final c:Ljava/util/Comparator;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lbaj;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, v1}, Lbaj;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lblz;->b:Lbaj;

    .line 8
    .line 9
    new-instance v0, Lagm;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    invoke-direct {v0, v1}, Lagm;-><init>(I)V

    .line 13
    .line 14
    .line 15
    sput-object v0, Lblz;->c:Ljava/util/Comparator;

    .line 16
    .line 17
    return-void
.end method

.method public static a(Ljava/util/List;)I
    .locals 8

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_3

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    move v2, v0

    .line 6
    move v3, v1

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v4

    .line 11
    if-ge v2, v4, :cond_2

    .line 12
    .line 13
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    check-cast v4, Ljava/util/List;

    .line 18
    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    move v5, v0

    .line 22
    move v6, v1

    .line 23
    :goto_1
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 24
    .line 25
    .line 26
    move-result v7

    .line 27
    if-ge v5, v7, :cond_1

    .line 28
    .line 29
    mul-int/lit8 v6, v6, 0x1f

    .line 30
    .line 31
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    check-cast v7, [B

    .line 36
    .line 37
    invoke-static {v7}, Ljava/util/Arrays;->hashCode([B)I

    .line 38
    .line 39
    .line 40
    move-result v7

    .line 41
    add-int/2addr v6, v7

    .line 42
    add-int/lit8 v5, v5, 0x1

    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_0
    move v6, v1

    .line 46
    :cond_1
    mul-int/lit8 v3, v3, 0x1f

    .line 47
    .line 48
    add-int/2addr v3, v6

    .line 49
    add-int/lit8 v2, v2, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_2
    move v0, v3

    .line 53
    :cond_3
    return v0
.end method

.method public static b(Ljava/util/List;Ljava/util/List;)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-ne v2, v3, :cond_0

    .line 18
    .line 19
    move v2, v1

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-ge v2, v3, :cond_1

    .line 25
    .line 26
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    check-cast v3, Ljava/util/List;

    .line 31
    .line 32
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    check-cast v4, Ljava/util/List;

    .line 37
    .line 38
    invoke-static {v3, v4}, Lblz;->d(Ljava/util/List;Ljava/util/List;)Z

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    if-eqz v3, :cond_0

    .line 43
    .line 44
    add-int/lit8 v2, v2, 0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    move v0, v1

    .line 48
    :cond_1
    return v0
.end method

.method public static c(Landroid/content/Context;Ljava/util/List;)Lbmf;
    .locals 27

    .line 1
    const-string v1, "content"

    .line 2
    .line 3
    const-string v0, "FontProvider.getFontFamilyResult"

    .line 4
    .line 5
    invoke-static {v0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    :try_start_0
    new-instance v2, Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 15
    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    move v4, v3

    .line 19
    :goto_0
    invoke-interface/range {p1 .. p1}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-ge v4, v0, :cond_19

    .line 24
    .line 25
    move-object/from16 v5, p1

    .line 26
    .line 27
    invoke-interface {v5, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    move-object v6, v0

    .line 32
    check-cast v6, Lbma;

    .line 33
    .line 34
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 35
    .line 36
    const/16 v7, 0x1f

    .line 37
    .line 38
    const/4 v8, 0x1

    .line 39
    if-lt v0, v7, :cond_0

    .line 40
    .line 41
    iget-object v0, v6, Lbma;->g:Ljava/lang/String;

    .line 42
    .line 43
    invoke-static {v0}, Lblc;->b(Ljava/lang/String;)Landroid/graphics/Typeface;

    .line 44
    .line 45
    .line 46
    move-result-object v7

    .line 47
    if-eqz v7, :cond_0

    .line 48
    .line 49
    invoke-static {v7}, Lblc;->c(Landroid/graphics/Typeface;)Landroid/graphics/fonts/Font;

    .line 50
    .line 51
    .line 52
    move-result-object v7

    .line 53
    if-eqz v7, :cond_0

    .line 54
    .line 55
    new-array v7, v8, [Lbmg;

    .line 56
    .line 57
    new-instance v8, Lbmg;

    .line 58
    .line 59
    iget-object v6, v6, Lbma;->h:Ljava/lang/String;

    .line 60
    .line 61
    invoke-direct {v8, v0, v6}, Lbmg;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    aput-object v8, v7, v3

    .line 65
    .line 66
    invoke-virtual {v2, v7}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    move-object/from16 v18, v1

    .line 70
    .line 71
    move v1, v3

    .line 72
    goto/16 :goto_10

    .line 73
    .line 74
    :cond_0
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 79
    .line 80
    .line 81
    move-result-object v7

    .line 82
    const-string v9, "FontProvider.getProvider"

    .line 83
    .line 84
    invoke-static {v9}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v9

    .line 88
    invoke-static {v9}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_5

    .line 89
    .line 90
    .line 91
    :try_start_1
    iget v12, v6, Lbma;->e:I

    .line 92
    .line 93
    if-nez v12, :cond_1

    .line 94
    .line 95
    iget-object v9, v6, Lbma;->d:Ljava/util/List;

    .line 96
    .line 97
    move-object v13, v9

    .line 98
    goto :goto_1

    .line 99
    :cond_1
    const/4 v13, 0x0

    .line 100
    :goto_1
    iget-object v14, v6, Lbma;->f:Ljava/util/List;

    .line 101
    .line 102
    new-instance v9, Lbly;

    .line 103
    .line 104
    iget-object v10, v6, Lbma;->a:Ljava/lang/String;

    .line 105
    .line 106
    iget-object v11, v6, Lbma;->b:Ljava/lang/String;

    .line 107
    .line 108
    invoke-direct/range {v9 .. v14}, Lbly;-><init>(Ljava/lang/String;Ljava/lang/String;ILjava/util/List;Ljava/util/List;)V

    .line 109
    .line 110
    .line 111
    sget-object v15, Lblz;->b:Lbaj;

    .line 112
    .line 113
    invoke-virtual {v15, v9}, Lbaj;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v17

    .line 117
    check-cast v17, Landroid/content/pm/ProviderInfo;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_4

    .line 118
    .line 119
    if-eqz v17, :cond_2

    .line 120
    .line 121
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 122
    .line 123
    .line 124
    move-object/from16 v7, v17

    .line 125
    .line 126
    goto/16 :goto_7

    .line 127
    .line 128
    :cond_2
    if-eqz v12, :cond_3

    .line 129
    .line 130
    :try_start_3
    iget-object v13, v6, Lbma;->d:Ljava/util/List;

    .line 131
    .line 132
    if-nez v13, :cond_3

    .line 133
    .line 134
    invoke-static {v7, v12}, Lbou;->x(Landroid/content/res/Resources;I)Ljava/util/List;

    .line 135
    .line 136
    .line 137
    move-result-object v13

    .line 138
    :cond_3
    invoke-virtual {v0, v10, v3}, Landroid/content/pm/PackageManager;->resolveContentProvider(Ljava/lang/String;I)Landroid/content/pm/ProviderInfo;

    .line 139
    .line 140
    .line 141
    move-result-object v7

    .line 142
    if-eqz v7, :cond_18

    .line 143
    .line 144
    iget-object v12, v7, Landroid/content/pm/ProviderInfo;->packageName:Ljava/lang/String;

    .line 145
    .line 146
    invoke-virtual {v12, v11}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result v11

    .line 150
    if-eqz v11, :cond_17

    .line 151
    .line 152
    iget-object v10, v7, Landroid/content/pm/ProviderInfo;->packageName:Ljava/lang/String;

    .line 153
    .line 154
    const/16 v11, 0x40

    .line 155
    .line 156
    invoke-virtual {v0, v10, v11}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;

    .line 157
    .line 158
    .line 159
    move-result-object v0

    .line 160
    iget-object v10, v0, Landroid/content/pm/PackageInfo;->signatures:[Landroid/content/pm/Signature;

    .line 161
    .line 162
    new-instance v11, Ljava/util/ArrayList;

    .line 163
    .line 164
    invoke-direct {v11}, Ljava/util/ArrayList;-><init>()V

    .line 165
    .line 166
    .line 167
    array-length v12, v10

    .line 168
    :goto_2
    if-ge v3, v12, :cond_4

    .line 169
    .line 170
    aget-object v18, v10, v3

    .line 171
    .line 172
    invoke-virtual/range {v18 .. v18}, Landroid/content/pm/Signature;->toByteArray()[B

    .line 173
    .line 174
    .line 175
    move-result-object v8

    .line 176
    invoke-interface {v11, v8}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    add-int/lit8 v3, v3, 0x1

    .line 180
    .line 181
    goto :goto_2

    .line 182
    :cond_4
    sget-object v3, Lblz;->c:Ljava/util/Comparator;

    .line 183
    .line 184
    invoke-static {v11, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 185
    .line 186
    .line 187
    if-eqz v13, :cond_6

    .line 188
    .line 189
    const/4 v8, 0x0

    .line 190
    :goto_3
    invoke-interface {v13}, Ljava/util/List;->size()I

    .line 191
    .line 192
    .line 193
    move-result v10

    .line 194
    if-ge v8, v10, :cond_6

    .line 195
    .line 196
    new-instance v10, Ljava/util/ArrayList;

    .line 197
    .line 198
    invoke-interface {v13, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v12

    .line 202
    check-cast v12, Ljava/util/Collection;

    .line 203
    .line 204
    invoke-direct {v10, v12}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 205
    .line 206
    .line 207
    invoke-static {v10, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 208
    .line 209
    .line 210
    invoke-static {v11, v10}, Lblz;->d(Ljava/util/List;Ljava/util/List;)Z

    .line 211
    .line 212
    .line 213
    move-result v10

    .line 214
    if-eqz v10, :cond_5

    .line 215
    .line 216
    invoke-virtual {v15, v9, v7}, Lbaj;->c(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    goto :goto_6

    .line 220
    :cond_5
    add-int/lit8 v8, v8, 0x1

    .line 221
    .line 222
    goto :goto_3

    .line 223
    :cond_6
    if-eqz v14, :cond_9

    .line 224
    .line 225
    invoke-interface {v14}, Ljava/util/List;->isEmpty()Z

    .line 226
    .line 227
    .line 228
    move-result v8

    .line 229
    if-nez v8, :cond_9

    .line 230
    .line 231
    iget-object v8, v7, Landroid/content/pm/ProviderInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 232
    .line 233
    if-eqz v8, :cond_7

    .line 234
    .line 235
    iget-object v0, v7, Landroid/content/pm/ProviderInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 236
    .line 237
    goto :goto_4

    .line 238
    :cond_7
    iget-object v0, v0, Landroid/content/pm/PackageInfo;->applicationInfo:Landroid/content/pm/ApplicationInfo;

    .line 239
    .line 240
    :goto_4
    if-eqz v0, :cond_9

    .line 241
    .line 242
    iget v0, v0, Landroid/content/pm/ApplicationInfo;->flags:I

    .line 243
    .line 244
    and-int/lit16 v0, v0, 0x81

    .line 245
    .line 246
    if-eqz v0, :cond_9

    .line 247
    .line 248
    const/4 v0, 0x0

    .line 249
    :goto_5
    invoke-interface {v14}, Ljava/util/List;->size()I

    .line 250
    .line 251
    .line 252
    move-result v8

    .line 253
    if-ge v0, v8, :cond_9

    .line 254
    .line 255
    new-instance v8, Ljava/util/ArrayList;

    .line 256
    .line 257
    invoke-interface {v14, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 258
    .line 259
    .line 260
    move-result-object v10

    .line 261
    check-cast v10, Ljava/util/Collection;

    .line 262
    .line 263
    invoke-direct {v8, v10}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 264
    .line 265
    .line 266
    invoke-static {v8, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 267
    .line 268
    .line 269
    invoke-static {v11, v8}, Lblz;->d(Ljava/util/List;Ljava/util/List;)Z

    .line 270
    .line 271
    .line 272
    move-result v8

    .line 273
    if-eqz v8, :cond_8

    .line 274
    .line 275
    invoke-virtual {v15, v9, v7}, Lbaj;->c(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 276
    .line 277
    .line 278
    :goto_6
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 279
    .line 280
    .line 281
    goto :goto_7

    .line 282
    :cond_8
    add-int/lit8 v0, v0, 0x1

    .line 283
    .line 284
    goto :goto_5

    .line 285
    :cond_9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 286
    .line 287
    .line 288
    const/4 v7, 0x0

    .line 289
    :goto_7
    if-nez v7, :cond_a

    .line 290
    .line 291
    new-instance v0, Lbmf;

    .line 292
    .line 293
    invoke-direct {v0}, Lbmf;-><init>()V

    .line 294
    .line 295
    .line 296
    goto/16 :goto_12

    .line 297
    .line 298
    :cond_a
    iget-object v0, v7, Landroid/content/pm/ProviderInfo;->authority:Ljava/lang/String;

    .line 299
    .line 300
    const-string v3, "FontProvider.query"

    .line 301
    .line 302
    invoke-static {v3}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 303
    .line 304
    .line 305
    move-result-object v3

    .line 306
    invoke-static {v3}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 307
    .line 308
    .line 309
    :try_start_5
    new-instance v3, Ljava/util/ArrayList;

    .line 310
    .line 311
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 312
    .line 313
    .line 314
    new-instance v7, Landroid/net/Uri$Builder;

    .line 315
    .line 316
    invoke-direct {v7}, Landroid/net/Uri$Builder;-><init>()V

    .line 317
    .line 318
    .line 319
    invoke-virtual {v7, v1}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 320
    .line 321
    .line 322
    move-result-object v7

    .line 323
    invoke-virtual {v7, v0}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 324
    .line 325
    .line 326
    move-result-object v7

    .line 327
    invoke-virtual {v7}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 328
    .line 329
    .line 330
    move-result-object v8

    .line 331
    new-instance v7, Landroid/net/Uri$Builder;

    .line 332
    .line 333
    invoke-direct {v7}, Landroid/net/Uri$Builder;-><init>()V

    .line 334
    .line 335
    .line 336
    invoke-virtual {v7, v1}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 337
    .line 338
    .line 339
    move-result-object v7

    .line 340
    invoke-virtual {v7, v0}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 341
    .line 342
    .line 343
    move-result-object v0

    .line 344
    const-string v7, "file"

    .line 345
    .line 346
    invoke-virtual {v0, v7}, Landroid/net/Uri$Builder;->appendPath(Ljava/lang/String;)Landroid/net/Uri$Builder;

    .line 347
    .line 348
    .line 349
    move-result-object v0

    .line 350
    invoke-virtual {v0}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    .line 351
    .line 352
    .line 353
    move-result-object v14

    .line 354
    invoke-virtual/range {p0 .. p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 355
    .line 356
    .line 357
    move-result-object v0

    .line 358
    invoke-virtual {v0, v8}, Landroid/content/ContentResolver;->acquireUnstableContentProviderClient(Landroid/net/Uri;)Landroid/content/ContentProviderClient;

    .line 359
    .line 360
    .line 361
    move-result-object v7
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 362
    :try_start_6
    const-string v19, "_id"

    .line 363
    .line 364
    const-string v20, "file_id"

    .line 365
    .line 366
    const-string v21, "font_ttc_index"

    .line 367
    .line 368
    const-string v22, "font_variation_settings"

    .line 369
    .line 370
    const-string v23, "font_weight"

    .line 371
    .line 372
    const-string v24, "font_italic"

    .line 373
    .line 374
    const-string v25, "result_code"

    .line 375
    .line 376
    filled-new-array/range {v19 .. v25}, [Ljava/lang/String;

    .line 377
    .line 378
    .line 379
    move-result-object v9

    .line 380
    const-string v0, "ContentQueryWrapper.query"

    .line 381
    .line 382
    invoke-static {v0}, Lcii;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 383
    .line 384
    .line 385
    move-result-object v0

    .line 386
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 387
    .line 388
    .line 389
    :try_start_7
    iget-object v0, v6, Lbma;->h:Ljava/lang/String;

    .line 390
    .line 391
    if-eqz v0, :cond_b

    .line 392
    .line 393
    invoke-static {v0}, La;->Z(Ljava/lang/String;)Z

    .line 394
    .line 395
    .line 396
    move-result v0

    .line 397
    if-nez v0, :cond_b

    .line 398
    .line 399
    iget-object v0, v6, Lbma;->c:Ljava/lang/String;

    .line 400
    .line 401
    const-string v10, "VF"

    .line 402
    .line 403
    filled-new-array {v0, v10}, [Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v0

    .line 407
    goto :goto_8

    .line 408
    :cond_b
    iget-object v0, v6, Lbma;->c:Ljava/lang/String;

    .line 409
    .line 410
    filled-new-array {v0}, [Ljava/lang/String;

    .line 411
    .line 412
    .line 413
    move-result-object v0

    .line 414
    :goto_8
    move-object v11, v0

    .line 415
    const-string v10, "query = ?"
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 416
    .line 417
    if-eqz v7, :cond_c

    .line 418
    .line 419
    const/4 v12, 0x0

    .line 420
    const/4 v13, 0x0

    .line 421
    :try_start_8
    invoke-virtual/range {v7 .. v13}, Landroid/content/ContentProviderClient;->query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/database/Cursor;

    .line 422
    .line 423
    .line 424
    move-result-object v0
    :try_end_8
    .catch Landroid/os/RemoteException; {:try_start_8 .. :try_end_8} :catch_0
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 425
    move-object v15, v0

    .line 426
    goto :goto_9

    .line 427
    :catch_0
    move-exception v0

    .line 428
    :try_start_9
    const-string v9, "FontsProvider"

    .line 429
    .line 430
    const-string v10, "Unable to query the content provider"

    .line 431
    .line 432
    invoke-static {v9, v10, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 433
    .line 434
    .line 435
    :cond_c
    const/4 v15, 0x0

    .line 436
    :goto_9
    :try_start_a
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 437
    .line 438
    .line 439
    if-eqz v15, :cond_12

    .line 440
    .line 441
    invoke-interface {v15}, Landroid/database/Cursor;->getCount()I

    .line 442
    .line 443
    .line 444
    move-result v0

    .line 445
    if-lez v0, :cond_12

    .line 446
    .line 447
    const-string v0, "result_code"

    .line 448
    .line 449
    invoke-interface {v15, v0}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 450
    .line 451
    .line 452
    move-result v0

    .line 453
    new-instance v3, Ljava/util/ArrayList;

    .line 454
    .line 455
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 456
    .line 457
    .line 458
    const-string v9, "_id"

    .line 459
    .line 460
    invoke-interface {v15, v9}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 461
    .line 462
    .line 463
    move-result v9

    .line 464
    const-string v10, "file_id"

    .line 465
    .line 466
    invoke-interface {v15, v10}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 467
    .line 468
    .line 469
    move-result v10

    .line 470
    const-string v11, "font_ttc_index"

    .line 471
    .line 472
    invoke-interface {v15, v11}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 473
    .line 474
    .line 475
    move-result v11

    .line 476
    const-string v12, "font_weight"

    .line 477
    .line 478
    invoke-interface {v15, v12}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 479
    .line 480
    .line 481
    move-result v12

    .line 482
    const-string v13, "font_italic"

    .line 483
    .line 484
    invoke-interface {v15, v13}, Landroid/database/Cursor;->getColumnIndex(Ljava/lang/String;)I

    .line 485
    .line 486
    .line 487
    move-result v13

    .line 488
    :goto_a
    invoke-interface {v15}, Landroid/database/Cursor;->moveToNext()Z

    .line 489
    .line 490
    .line 491
    move-result v16

    .line 492
    if-eqz v16, :cond_12

    .line 493
    .line 494
    move-object/from16 v18, v1

    .line 495
    .line 496
    const/4 v1, -0x1

    .line 497
    if-eq v0, v1, :cond_d

    .line 498
    .line 499
    invoke-interface {v15, v0}, Landroid/database/Cursor;->getInt(I)I

    .line 500
    .line 501
    .line 502
    move-result v16

    .line 503
    move/from16 v25, v16

    .line 504
    .line 505
    goto :goto_b

    .line 506
    :cond_d
    const/16 v25, 0x0

    .line 507
    .line 508
    :goto_b
    if-eq v11, v1, :cond_e

    .line 509
    .line 510
    invoke-interface {v15, v11}, Landroid/database/Cursor;->getInt(I)I

    .line 511
    .line 512
    .line 513
    move-result v16

    .line 514
    move/from16 v21, v16

    .line 515
    .line 516
    goto :goto_c

    .line 517
    :cond_e
    const/16 v21, 0x0

    .line 518
    .line 519
    :goto_c
    move-object/from16 v26, v2

    .line 520
    .line 521
    if-ne v10, v1, :cond_f

    .line 522
    .line 523
    invoke-interface {v15, v9}, Landroid/database/Cursor;->getLong(I)J

    .line 524
    .line 525
    .line 526
    move-result-wide v1

    .line 527
    invoke-static {v8, v1, v2}, Landroid/content/ContentUris;->withAppendedId(Landroid/net/Uri;J)Landroid/net/Uri;

    .line 528
    .line 529
    .line 530
    move-result-object v1

    .line 531
    goto :goto_d

    .line 532
    :cond_f
    invoke-interface {v15, v10}, Landroid/database/Cursor;->getLong(I)J

    .line 533
    .line 534
    .line 535
    move-result-wide v1

    .line 536
    invoke-static {v14, v1, v2}, Landroid/content/ContentUris;->withAppendedId(Landroid/net/Uri;J)Landroid/net/Uri;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    :goto_d
    move-object/from16 v20, v1

    .line 541
    .line 542
    const/4 v1, -0x1

    .line 543
    if-eq v12, v1, :cond_10

    .line 544
    .line 545
    invoke-interface {v15, v12}, Landroid/database/Cursor;->getInt(I)I

    .line 546
    .line 547
    .line 548
    move-result v2

    .line 549
    goto :goto_e

    .line 550
    :cond_10
    const/16 v2, 0x190

    .line 551
    .line 552
    :goto_e
    move/from16 v22, v2

    .line 553
    .line 554
    if-eq v13, v1, :cond_11

    .line 555
    .line 556
    invoke-interface {v15, v13}, Landroid/database/Cursor;->getInt(I)I

    .line 557
    .line 558
    .line 559
    move-result v1

    .line 560
    const/4 v2, 0x1

    .line 561
    if-ne v1, v2, :cond_11

    .line 562
    .line 563
    move/from16 v23, v2

    .line 564
    .line 565
    goto :goto_f

    .line 566
    :cond_11
    const/16 v23, 0x0

    .line 567
    .line 568
    :goto_f
    iget-object v1, v6, Lbma;->h:Ljava/lang/String;

    .line 569
    .line 570
    new-instance v19, Lbmg;

    .line 571
    .line 572
    move-object/from16 v24, v1

    .line 573
    .line 574
    invoke-direct/range {v19 .. v25}, Lbmg;-><init>(Landroid/net/Uri;IIZLjava/lang/String;I)V

    .line 575
    .line 576
    .line 577
    move-object/from16 v1, v19

    .line 578
    .line 579
    invoke-virtual {v3, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 580
    .line 581
    .line 582
    move-object/from16 v1, v18

    .line 583
    .line 584
    move-object/from16 v2, v26

    .line 585
    .line 586
    goto :goto_a

    .line 587
    :cond_12
    move-object/from16 v18, v1

    .line 588
    .line 589
    move-object/from16 v26, v2

    .line 590
    .line 591
    if-eqz v15, :cond_13

    .line 592
    .line 593
    :try_start_b
    invoke-interface {v15}, Landroid/database/Cursor;->close()V

    .line 594
    .line 595
    .line 596
    :cond_13
    if-eqz v7, :cond_14

    .line 597
    .line 598
    invoke-interface {v7}, Ljava/lang/AutoCloseable;->close()V

    .line 599
    .line 600
    .line 601
    :cond_14
    const/4 v1, 0x0

    .line 602
    new-array v0, v1, [Lbmg;

    .line 603
    .line 604
    invoke-virtual {v3, v0}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 605
    .line 606
    .line 607
    move-result-object v0

    .line 608
    check-cast v0, [Lbmg;
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 609
    .line 610
    :try_start_c
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 611
    .line 612
    .line 613
    move-object/from16 v2, v26

    .line 614
    .line 615
    invoke-virtual {v2, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_5

    .line 616
    .line 617
    .line 618
    :goto_10
    add-int/lit8 v4, v4, 0x1

    .line 619
    .line 620
    move v3, v1

    .line 621
    move-object/from16 v1, v18

    .line 622
    .line 623
    goto/16 :goto_0

    .line 624
    .line 625
    :catchall_0
    move-exception v0

    .line 626
    goto :goto_11

    .line 627
    :catchall_1
    move-exception v0

    .line 628
    :try_start_d
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 629
    .line 630
    .line 631
    throw v0
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_2

    .line 632
    :catchall_2
    move-exception v0

    .line 633
    const/4 v15, 0x0

    .line 634
    :goto_11
    if-eqz v15, :cond_15

    .line 635
    .line 636
    :try_start_e
    invoke-interface {v15}, Landroid/database/Cursor;->close()V

    .line 637
    .line 638
    .line 639
    :cond_15
    if-eqz v7, :cond_16

    .line 640
    .line 641
    invoke-interface {v7}, Ljava/lang/AutoCloseable;->close()V

    .line 642
    .line 643
    .line 644
    :cond_16
    throw v0
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_3

    .line 645
    :catchall_3
    move-exception v0

    .line 646
    :try_start_f
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 647
    .line 648
    .line 649
    throw v0
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_5

    .line 650
    :cond_17
    :try_start_10
    new-instance v0, Landroid/content/pm/PackageManager$NameNotFoundException;

    .line 651
    .line 652
    new-instance v1, Ljava/lang/StringBuilder;

    .line 653
    .line 654
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 655
    .line 656
    .line 657
    const-string v2, "Found content provider "

    .line 658
    .line 659
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 660
    .line 661
    .line 662
    invoke-virtual {v1, v10}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 663
    .line 664
    .line 665
    const-string v2, ", but package was not "

    .line 666
    .line 667
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 668
    .line 669
    .line 670
    iget-object v2, v6, Lbma;->b:Ljava/lang/String;

    .line 671
    .line 672
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 673
    .line 674
    .line 675
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 676
    .line 677
    .line 678
    move-result-object v1

    .line 679
    invoke-direct {v0, v1}, Landroid/content/pm/PackageManager$NameNotFoundException;-><init>(Ljava/lang/String;)V

    .line 680
    .line 681
    .line 682
    throw v0

    .line 683
    :cond_18
    new-instance v0, Landroid/content/pm/PackageManager$NameNotFoundException;

    .line 684
    .line 685
    const-string v1, "No package found for authority: "

    .line 686
    .line 687
    invoke-static {v10, v1}, La;->cn(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 688
    .line 689
    .line 690
    move-result-object v1

    .line 691
    invoke-direct {v0, v1}, Landroid/content/pm/PackageManager$NameNotFoundException;-><init>(Ljava/lang/String;)V

    .line 692
    .line 693
    .line 694
    throw v0
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_4

    .line 695
    :catchall_4
    move-exception v0

    .line 696
    :try_start_11
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 697
    .line 698
    .line 699
    throw v0

    .line 700
    :cond_19
    new-instance v0, Lbmf;

    .line 701
    .line 702
    invoke-direct {v0, v2}, Lbmf;-><init>(Ljava/util/List;)V
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    .line 703
    .line 704
    .line 705
    :goto_12
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 706
    .line 707
    .line 708
    return-object v0

    .line 709
    :catchall_5
    move-exception v0

    .line 710
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 711
    .line 712
    .line 713
    throw v0
.end method

.method private static d(Ljava/util/List;Ljava/util/List;)Z
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    if-ne v2, v3, :cond_0

    .line 18
    .line 19
    move v2, v1

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-ge v2, v3, :cond_1

    .line 25
    .line 26
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    check-cast v3, [B

    .line 31
    .line 32
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    check-cast v4, [B

    .line 37
    .line 38
    invoke-static {v3, v4}, Ljava/util/Arrays;->equals([B[B)Z

    .line 39
    .line 40
    .line 41
    move-result v3

    .line 42
    if-eqz v3, :cond_0

    .line 43
    .line 44
    add-int/lit8 v2, v2, 0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    move v0, v1

    .line 48
    :cond_1
    return v0
.end method
