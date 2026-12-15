.class public final Lucb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lubx;


# instance fields
.field private final a:Landroid/content/Context;

.field private final b:Lwrk;

.field private final c:Ltxg;

.field private final d:Lvki;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lvki;Lwrk;Ltxg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lucb;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lucb;->d:Lvki;

    .line 7
    .line 8
    iput-object p3, p0, Lucb;->b:Lwrk;

    .line 9
    .line 10
    iput-object p4, p0, Lucb;->c:Ltxg;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Lucb;->a:Landroid/content/Context;

    .line 2
    .line 3
    const-string v1, "gms_icing_mdd_shared_files"

    .line 4
    .line 5
    iget-object p0, p0, Lucb;->b:Lwrk;

    .line 6
    .line 7
    invoke-static {v1, p0}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {v0, p0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->clear()Landroid/content/SharedPreferences$Editor;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 25
    .line 26
    .line 27
    sget-object p0, Lybx;->a:Lycb;

    .line 28
    .line 29
    return-object p0
.end method

.method public final c()Lycb;
    .locals 8

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lucb;->a:Landroid/content/Context;

    .line 7
    .line 8
    const-string v2, "gms_icing_mdd_shared_files"

    .line 9
    .line 10
    iget-object p0, p0, Lucb;->b:Lwrk;

    .line 11
    .line 12
    invoke-static {v1, v2, p0}, Lvki;->K(Landroid/content/Context;Ljava/lang/String;Lwrk;)Landroid/content/SharedPreferences;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-interface {p0}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    const/4 v3, 0x0

    .line 29
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    if-eqz v4, :cond_1

    .line 34
    .line 35
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    check-cast v4, Ljava/lang/String;

    .line 40
    .line 41
    :try_start_0
    invoke-static {v4, v1}, Lvki;->R(Ljava/lang/String;Landroid/content/Context;)Ltya;

    .line 42
    .line 43
    .line 44
    move-result-object v5

    .line 45
    invoke-interface {v0, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ludj; {:try_start_0 .. :try_end_0} :catch_0

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :catch_0
    move-exception v5

    .line 50
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    const-string v7, "Failed to deserialize newFileKey:"

    .line 55
    .line 56
    invoke-virtual {v7, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v6

    .line 60
    invoke-static {v5, v6}, Lucy;->e(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    const-string v5, "|"

    .line 64
    .line 65
    invoke-static {v5}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 66
    .line 67
    .line 68
    move-result-object v5

    .line 69
    invoke-virtual {v5, v4}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 70
    .line 71
    .line 72
    move-result-object v5

    .line 73
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 74
    .line 75
    .line 76
    if-nez v3, :cond_0

    .line 77
    .line 78
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 79
    .line 80
    .line 81
    move-result-object v3

    .line 82
    :cond_0
    invoke-interface {v3, v4}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 83
    .line 84
    .line 85
    :goto_1
    goto :goto_0

    .line 86
    :cond_1
    if-eqz v3, :cond_2

    .line 87
    .line 88
    invoke-interface {v3}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 89
    .line 90
    .line 91
    :cond_2
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    return-object p0
.end method

.method public final d()Lycb;
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v0, v1, Lucb;->a:Landroid/content/Context;

    .line 4
    .line 5
    invoke-static {v0}, Lvki;->ap(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-eqz v2, :cond_10

    .line 10
    .line 11
    iget-object v2, v1, Lucb;->c:Ltxg;

    .line 12
    .line 13
    invoke-interface {v2}, Ltxg;->z()V

    .line 14
    .line 15
    .line 16
    sget-object v2, Lubd;->c:Lubd;

    .line 17
    .line 18
    invoke-static {v0}, Lvki;->as(Landroid/content/Context;)Lubd;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    iget v4, v2, Lubd;->d:I

    .line 23
    .line 24
    iget v5, v3, Lubd;->d:I

    .line 25
    .line 26
    const/4 v6, 0x1

    .line 27
    if-eq v4, v5, :cond_f

    .line 28
    .line 29
    const/4 v7, 0x2

    .line 30
    const-string v8, "SharedFilesMetadata"

    .line 31
    .line 32
    const/16 v9, 0x2e

    .line 33
    .line 34
    const/4 v10, 0x0

    .line 35
    if-ge v4, v5, :cond_0

    .line 36
    .line 37
    const/4 v1, 0x3

    .line 38
    new-array v1, v1, [Ljava/lang/Object;

    .line 39
    .line 40
    aput-object v8, v1, v10

    .line 41
    .line 42
    aput-object v3, v1, v6

    .line 43
    .line 44
    aput-object v2, v1, v7

    .line 45
    .line 46
    const-string v4, "%s Cannot migrate back from value %s to %s. Clear everything!"

    .line 47
    .line 48
    invoke-static {v4, v1}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    new-instance v1, Ljava/lang/Exception;

    .line 52
    .line 53
    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v3

    .line 57
    invoke-virtual {v2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v4

    .line 61
    new-instance v5, Ljava/lang/StringBuilder;

    .line 62
    .line 63
    const-string v6, "Downgraded file key from "

    .line 64
    .line 65
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    const-string v3, " to "

    .line 72
    .line 73
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    invoke-virtual {v5, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 80
    .line 81
    .line 82
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    invoke-direct {v1, v3}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    invoke-static {v0, v2}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 90
    .line 91
    .line 92
    move v6, v10

    .line 93
    goto/16 :goto_9

    .line 94
    .line 95
    :cond_0
    add-int/2addr v5, v6

    .line 96
    :goto_0
    const-string v3, "Fail to set target version "

    .line 97
    .line 98
    const-string v11, "Failed to commit migration version to disk. Fail to set target version to "

    .line 99
    .line 100
    if-gt v5, v4, :cond_d

    .line 101
    .line 102
    :try_start_0
    invoke-static {v5}, Lubd;->a(I)Lubd;

    .line 103
    .line 104
    .line 105
    move-result-object v12

    .line 106
    invoke-virtual {v12}, Lubd;->ordinal()I

    .line 107
    .line 108
    .line 109
    move-result v13
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 110
    const-string v14, "%s: Unable to read sharedFile from shared preferences."

    .line 111
    .line 112
    const-string v15, "%s Failed to deserialize file key %s, remove and continue."

    .line 113
    .line 114
    const-string v16, "Failed to commit migration metadata to disk"

    .line 115
    .line 116
    const-string v9, "gms_icing_mdd_shared_files"

    .line 117
    .line 118
    const/4 v10, 0x0

    .line 119
    if-eq v13, v6, :cond_6

    .line 120
    .line 121
    if-ne v13, v7, :cond_5

    .line 122
    .line 123
    :try_start_1
    sget v12, Lucy;->a:I

    .line 124
    .line 125
    iget-object v12, v1, Lucb;->a:Landroid/content/Context;

    .line 126
    .line 127
    iget-object v13, v1, Lucb;->b:Lwrk;

    .line 128
    .line 129
    invoke-static {v9, v13}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v9

    .line 133
    const/4 v13, 0x0

    .line 134
    invoke-virtual {v12, v9, v13}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 135
    .line 136
    .line 137
    move-result-object v9

    .line 138
    invoke-interface {v9}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 139
    .line 140
    .line 141
    move-result-object v13

    .line 142
    invoke-interface {v9}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 143
    .line 144
    .line 145
    move-result-object v18

    .line 146
    invoke-interface/range {v18 .. v18}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 147
    .line 148
    .line 149
    move-result-object v18

    .line 150
    invoke-interface/range {v18 .. v18}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 151
    .line 152
    .line 153
    move-result-object v18

    .line 154
    :goto_1
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->hasNext()Z

    .line 155
    .line 156
    .line 157
    move-result v19

    .line 158
    if-eqz v19, :cond_3

    .line 159
    .line 160
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 161
    .line 162
    .line 163
    move-result-object v19

    .line 164
    move-object/from16 v6, v19

    .line 165
    .line 166
    check-cast v6, Ljava/lang/String;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 167
    .line 168
    :try_start_2
    invoke-static {v6, v12}, Lvki;->R(Ljava/lang/String;Landroid/content/Context;)Ltya;

    .line 169
    .line 170
    .line 171
    move-result-object v19
    :try_end_2
    .catch Ludj; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 172
    :try_start_3
    sget-object v20, Ltyb;->a:Ltyb;

    .line 173
    .line 174
    const-class v20, Ltyb;

    .line 175
    .line 176
    invoke-static/range {v20 .. v20}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 177
    .line 178
    .line 179
    move-result-object v7

    .line 180
    move/from16 v20, v4

    .line 181
    .line 182
    invoke-interface {v9, v6, v10}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 186
    if-eqz v4, :cond_1

    .line 187
    .line 188
    :try_start_4
    invoke-static {v4, v7}, Lvki;->L(Ljava/lang/String;Laayo;)Laayi;

    .line 189
    .line 190
    .line 191
    move-result-object v4
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 192
    goto :goto_2

    .line 193
    :catch_0
    :cond_1
    move-object v4, v10

    .line 194
    :goto_2
    :try_start_5
    check-cast v4, Ltyb;

    .line 195
    .line 196
    if-nez v4, :cond_2

    .line 197
    .line 198
    invoke-static {v14, v8}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 199
    .line 200
    .line 201
    invoke-interface {v13, v6}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 202
    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_2
    invoke-interface {v13, v6}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 206
    .line 207
    .line 208
    invoke-static/range {v19 .. v19}, Lvki;->P(Ltya;)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v6

    .line 212
    invoke-static {v13, v6, v4}, Lvki;->O(Landroid/content/SharedPreferences$Editor;Ljava/lang/String;Laayi;)V

    .line 213
    .line 214
    .line 215
    goto :goto_3

    .line 216
    :catch_1
    move/from16 v20, v4

    .line 217
    .line 218
    invoke-static {v15, v8, v6}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    invoke-interface {v13, v6}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 222
    .line 223
    .line 224
    :goto_3
    move/from16 v4, v20

    .line 225
    .line 226
    goto :goto_1

    .line 227
    :cond_3
    move/from16 v20, v4

    .line 228
    .line 229
    invoke-interface {v13}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 230
    .line 231
    .line 232
    move-result v4

    .line 233
    if-nez v4, :cond_4

    .line 234
    .line 235
    invoke-static/range {v16 .. v16}, Lucy;->a(Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    new-instance v0, Ljava/lang/Exception;

    .line 239
    .line 240
    const-string v4, "Migrate to ChecksumOnly failed."

    .line 241
    .line 242
    invoke-direct {v0, v4}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    goto/16 :goto_7

    .line 246
    .line 247
    :cond_4
    move-object/from16 v17, v0

    .line 248
    .line 249
    goto/16 :goto_8

    .line 250
    .line 251
    :cond_5
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 252
    .line 253
    invoke-virtual {v12}, Lubd;->name()Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v4

    .line 257
    new-instance v5, Ljava/lang/StringBuilder;

    .line 258
    .line 259
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 260
    .line 261
    .line 262
    const-string v6, "Upgrade to version "

    .line 263
    .line 264
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 265
    .line 266
    .line 267
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 268
    .line 269
    .line 270
    const-string v4, "not supported!"

    .line 271
    .line 272
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 273
    .line 274
    .line 275
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v4

    .line 279
    invoke-direct {v0, v4}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    throw v0

    .line 283
    :cond_6
    move/from16 v20, v4

    .line 284
    .line 285
    sget v4, Lucy;->a:I

    .line 286
    .line 287
    iget-object v4, v1, Lucb;->b:Lwrk;

    .line 288
    .line 289
    invoke-static {v9, v4}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 290
    .line 291
    .line 292
    move-result-object v4

    .line 293
    const/4 v13, 0x0

    .line 294
    invoke-virtual {v0, v4, v13}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 295
    .line 296
    .line 297
    move-result-object v4

    .line 298
    invoke-interface {v4}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 299
    .line 300
    .line 301
    move-result-object v6

    .line 302
    invoke-interface {v4}, Landroid/content/SharedPreferences;->getAll()Ljava/util/Map;

    .line 303
    .line 304
    .line 305
    move-result-object v7

    .line 306
    invoke-interface {v7}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 307
    .line 308
    .line 309
    move-result-object v7

    .line 310
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 311
    .line 312
    .line 313
    move-result-object v7

    .line 314
    :goto_4
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 315
    .line 316
    .line 317
    move-result v9

    .line 318
    if-eqz v9, :cond_9

    .line 319
    .line 320
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 321
    .line 322
    .line 323
    move-result-object v9

    .line 324
    check-cast v9, Ljava/lang/String;
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 325
    .line 326
    :try_start_6
    invoke-static {v9, v0}, Lvki;->R(Ljava/lang/String;Landroid/content/Context;)Ltya;

    .line 327
    .line 328
    .line 329
    move-result-object v12
    :try_end_6
    .catch Ludj; {:try_start_6 .. :try_end_6} :catch_3
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 330
    :try_start_7
    sget-object v17, Ltyb;->a:Ltyb;

    .line 331
    .line 332
    const-class v17, Ltyb;

    .line 333
    .line 334
    invoke-static/range {v17 .. v17}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 335
    .line 336
    .line 337
    move-result-object v13

    .line 338
    move-object/from16 v17, v0

    .line 339
    .line 340
    invoke-interface {v4, v9, v10}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 341
    .line 342
    .line 343
    move-result-object v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 344
    if-eqz v0, :cond_7

    .line 345
    .line 346
    :try_start_8
    invoke-static {v0, v13}, Lvki;->L(Ljava/lang/String;Laayo;)Laayi;

    .line 347
    .line 348
    .line 349
    move-result-object v0
    :try_end_8
    .catch Laaya; {:try_start_8 .. :try_end_8} :catch_2
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 350
    goto :goto_5

    .line 351
    :catch_2
    :cond_7
    move-object v0, v10

    .line 352
    :goto_5
    :try_start_9
    check-cast v0, Ltyb;

    .line 353
    .line 354
    if-nez v0, :cond_8

    .line 355
    .line 356
    invoke-static {v14, v8}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 357
    .line 358
    .line 359
    invoke-interface {v6, v9}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 360
    .line 361
    .line 362
    goto :goto_6

    .line 363
    :cond_8
    invoke-interface {v6, v9}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 364
    .line 365
    .line 366
    invoke-static {v12}, Lvki;->Q(Ltya;)Ljava/lang/String;

    .line 367
    .line 368
    .line 369
    move-result-object v9

    .line 370
    invoke-static {v6, v9, v0}, Lvki;->O(Landroid/content/SharedPreferences$Editor;Ljava/lang/String;Laayi;)V

    .line 371
    .line 372
    .line 373
    goto :goto_6

    .line 374
    :catch_3
    move-object/from16 v17, v0

    .line 375
    .line 376
    invoke-static {v15, v8, v9}, Lucy;->c(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 377
    .line 378
    .line 379
    invoke-interface {v6, v9}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 380
    .line 381
    .line 382
    :goto_6
    move-object/from16 v0, v17

    .line 383
    .line 384
    goto :goto_4

    .line 385
    :cond_9
    move-object/from16 v17, v0

    .line 386
    .line 387
    invoke-interface {v6}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 388
    .line 389
    .line 390
    move-result v0

    .line 391
    if-nez v0, :cond_b

    .line 392
    .line 393
    invoke-static/range {v16 .. v16}, Lucy;->a(Ljava/lang/String;)V

    .line 394
    .line 395
    .line 396
    new-instance v0, Ljava/lang/Exception;

    .line 397
    .line 398
    const-string v4, "Migrate to DownloadTransform failed."

    .line 399
    .line 400
    invoke-direct {v0, v4}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 401
    .line 402
    .line 403
    :goto_7
    iget-object v0, v1, Lucb;->a:Landroid/content/Context;

    .line 404
    .line 405
    invoke-static {v0}, Lvki;->as(Landroid/content/Context;)Lubd;

    .line 406
    .line 407
    .line 408
    move-result-object v1

    .line 409
    iget v1, v1, Lubd;->d:I

    .line 410
    .line 411
    iget v4, v2, Lubd;->d:I

    .line 412
    .line 413
    if-eq v1, v4, :cond_a

    .line 414
    .line 415
    invoke-static {v0, v2}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 416
    .line 417
    .line 418
    move-result v0

    .line 419
    if-nez v0, :cond_a

    .line 420
    .line 421
    const/16 v1, 0x2e

    .line 422
    .line 423
    invoke-static {v1, v2, v11}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 424
    .line 425
    .line 426
    move-result-object v0

    .line 427
    invoke-static {v0}, Lucy;->a(Ljava/lang/String;)V

    .line 428
    .line 429
    .line 430
    new-instance v0, Ljava/lang/Exception;

    .line 431
    .line 432
    invoke-static {v1, v2, v3}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 433
    .line 434
    .line 435
    move-result-object v1

    .line 436
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 437
    .line 438
    .line 439
    :cond_a
    const/4 v6, 0x0

    .line 440
    goto :goto_9

    .line 441
    :cond_b
    :goto_8
    :try_start_a
    iget-object v0, v1, Lucb;->a:Landroid/content/Context;

    .line 442
    .line 443
    invoke-static {v5}, Lubd;->a(I)Lubd;

    .line 444
    .line 445
    .line 446
    move-result-object v4

    .line 447
    invoke-static {v0, v4}, Lvki;->aq(Landroid/content/Context;Lubd;)Z
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 448
    .line 449
    .line 450
    add-int/lit8 v5, v5, 0x1

    .line 451
    .line 452
    move-object/from16 v0, v17

    .line 453
    .line 454
    move/from16 v4, v20

    .line 455
    .line 456
    const/4 v6, 0x1

    .line 457
    const/4 v7, 0x2

    .line 458
    goto/16 :goto_0

    .line 459
    .line 460
    :catchall_0
    move-exception v0

    .line 461
    iget-object v1, v1, Lucb;->a:Landroid/content/Context;

    .line 462
    .line 463
    invoke-static {v1}, Lvki;->as(Landroid/content/Context;)Lubd;

    .line 464
    .line 465
    .line 466
    move-result-object v4

    .line 467
    iget v4, v4, Lubd;->d:I

    .line 468
    .line 469
    iget v5, v2, Lubd;->d:I

    .line 470
    .line 471
    if-eq v4, v5, :cond_c

    .line 472
    .line 473
    invoke-static {v1, v2}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 474
    .line 475
    .line 476
    move-result v1

    .line 477
    if-nez v1, :cond_c

    .line 478
    .line 479
    const/16 v1, 0x2e

    .line 480
    .line 481
    invoke-static {v1, v2, v11}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 482
    .line 483
    .line 484
    move-result-object v4

    .line 485
    invoke-static {v4}, Lucy;->a(Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    new-instance v4, Ljava/lang/Exception;

    .line 489
    .line 490
    invoke-static {v1, v2, v3}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object v1

    .line 494
    invoke-direct {v4, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 495
    .line 496
    .line 497
    :cond_c
    throw v0

    .line 498
    :cond_d
    iget-object v0, v1, Lucb;->a:Landroid/content/Context;

    .line 499
    .line 500
    invoke-static {v0}, Lvki;->as(Landroid/content/Context;)Lubd;

    .line 501
    .line 502
    .line 503
    move-result-object v1

    .line 504
    iget v1, v1, Lubd;->d:I

    .line 505
    .line 506
    iget v4, v2, Lubd;->d:I

    .line 507
    .line 508
    if-eq v1, v4, :cond_e

    .line 509
    .line 510
    invoke-static {v0, v2}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 511
    .line 512
    .line 513
    move-result v0

    .line 514
    if-nez v0, :cond_e

    .line 515
    .line 516
    const/16 v1, 0x2e

    .line 517
    .line 518
    invoke-static {v1, v2, v11}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 519
    .line 520
    .line 521
    move-result-object v0

    .line 522
    invoke-static {v0}, Lucy;->a(Ljava/lang/String;)V

    .line 523
    .line 524
    .line 525
    new-instance v0, Ljava/lang/Exception;

    .line 526
    .line 527
    invoke-static {v1, v2, v3}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 528
    .line 529
    .line 530
    move-result-object v1

    .line 531
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 532
    .line 533
    .line 534
    :cond_e
    const/4 v6, 0x1

    .line 535
    :cond_f
    :goto_9
    invoke-static {v6}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 536
    .line 537
    .line 538
    move-result-object v0

    .line 539
    new-instance v1, Lybx;

    .line 540
    .line 541
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 542
    .line 543
    .line 544
    goto :goto_a

    .line 545
    :cond_10
    sget v0, Lucy;->a:I

    .line 546
    .line 547
    iget-object v0, v1, Lucb;->a:Landroid/content/Context;

    .line 548
    .line 549
    invoke-static {v0}, Lvki;->ar(Landroid/content/Context;)V

    .line 550
    .line 551
    .line 552
    iget-object v1, v1, Lucb;->c:Ltxg;

    .line 553
    .line 554
    invoke-interface {v1}, Ltxg;->z()V

    .line 555
    .line 556
    .line 557
    sget-object v1, Lubd;->c:Lubd;

    .line 558
    .line 559
    invoke-static {v0, v1}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 560
    .line 561
    .line 562
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 563
    .line 564
    new-instance v1, Lybx;

    .line 565
    .line 566
    invoke-direct {v1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 567
    .line 568
    .line 569
    :goto_a
    return-object v1
.end method

.method public final e(Ltya;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lxev;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lucb;->f(Lxaf;)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    new-instance v0, Lqfv;

    .line 11
    .line 12
    const/16 v1, 0xd

    .line 13
    .line 14
    invoke-direct {v0, p1, v1}, Lqfv;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    sget-object p1, Lyav;->a:Lyav;

    .line 18
    .line 19
    sget v1, Lwnx;->a:I

    .line 20
    .line 21
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    new-instance v2, Lwnv;

    .line 26
    .line 27
    invoke-direct {v2, v1, v0}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 28
    .line 29
    .line 30
    sget v0, Lyab;->c:I

    .line 31
    .line 32
    new-instance v0, Lyaa;

    .line 33
    .line 34
    invoke-direct {v0, p0, v2}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 35
    .line 36
    .line 37
    invoke-static {p1, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    invoke-interface {p0, v0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    return-object v0
.end method

.method public final f(Lxaf;)Lycb;
    .locals 7

    .line 1
    iget-object v0, p0, Lucb;->a:Landroid/content/Context;

    .line 2
    .line 3
    const-string v1, "gms_icing_mdd_shared_files"

    .line 4
    .line 5
    iget-object p0, p0, Lucb;->b:Lwrk;

    .line 6
    .line 7
    invoke-static {v1, p0}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {v0, p0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v2, Lwza;

    .line 17
    .line 18
    const/4 v3, 0x4

    .line 19
    invoke-direct {v2, v3}, Lwza;-><init>(I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p1}, Lxaf;->k()Lxfo;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v3

    .line 30
    if-eqz v3, :cond_2

    .line 31
    .line 32
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Ltya;

    .line 37
    .line 38
    invoke-static {v3, v0}, Lvki;->S(Ltya;Landroid/content/Context;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    sget-object v5, Ltyb;->a:Ltyb;

    .line 43
    .line 44
    const-class v5, Ltyb;

    .line 45
    .line 46
    invoke-static {v5}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 47
    .line 48
    .line 49
    move-result-object v5

    .line 50
    const/4 v6, 0x0

    .line 51
    invoke-interface {p0, v4, v6}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    if-eqz v4, :cond_0

    .line 56
    .line 57
    :try_start_0
    invoke-static {v4, v5}, Lvki;->L(Ljava/lang/String;Laayo;)Laayi;

    .line 58
    .line 59
    .line 60
    move-result-object v6
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 61
    :catch_0
    :cond_0
    check-cast v6, Ltyb;

    .line 62
    .line 63
    if-eqz v6, :cond_1

    .line 64
    .line 65
    invoke-virtual {v2, v3, v6}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    :cond_1
    goto :goto_0

    .line 69
    :cond_2
    invoke-virtual {v2, v1}, Lwza;->f(Z)Lwze;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    new-instance p1, Lybx;

    .line 74
    .line 75
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    return-object p1
.end method

.method public final g(Ltya;)Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Lucb;->a:Landroid/content/Context;

    .line 2
    .line 3
    iget-object p0, p0, Lucb;->b:Lwrk;

    .line 4
    .line 5
    invoke-static {p1, v0}, Lvki;->S(Ltya;Landroid/content/Context;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    const-string v1, "gms_icing_mdd_shared_files"

    .line 10
    .line 11
    invoke-static {v0, v1, p0}, Lvki;->K(Landroid/content/Context;Ljava/lang/String;Lwrk;)Landroid/content/SharedPreferences;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-interface {p0, p1}, Landroid/content/SharedPreferences$Editor;->remove(Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public final h(Ltya;Ltyb;)Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Lucb;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lvki;->S(Ltya;Landroid/content/Context;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const-string v1, "gms_icing_mdd_shared_files"

    .line 8
    .line 9
    iget-object p0, p0, Lucb;->b:Lwrk;

    .line 10
    .line 11
    invoke-static {v1, p0}, Lvki;->M(Ljava/lang/String;Lwrk;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-virtual {v0, p0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-interface {p2}, Laayi;->j()[B

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    const/4 v0, 0x3

    .line 29
    invoke-static {p2, v0}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    invoke-interface {p0, p1, p2}, Landroid/content/SharedPreferences$Editor;->putString(Ljava/lang/String;Ljava/lang/String;)Landroid/content/SharedPreferences$Editor;

    .line 34
    .line 35
    .line 36
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->commit()Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    new-instance p1, Lybx;

    .line 45
    .line 46
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    return-object p1
.end method
