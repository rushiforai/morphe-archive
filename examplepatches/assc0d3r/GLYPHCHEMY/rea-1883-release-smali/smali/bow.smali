.class public Lbow;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(Landroid/view/View;Lbni;)Lbni;
    .locals 1

    .line 1
    iget-object v0, p1, Lbni;->a:Lbng;

    .line 2
    .line 3
    invoke-interface {v0}, Lbng;->d()Landroid/view/ContentInfo;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-static {v0}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/view/ContentInfo;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-static {p0, v0}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;Landroid/view/ContentInfo;)Landroid/view/ContentInfo;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const/4 p1, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    if-eq p0, v0, :cond_1

    .line 24
    .line 25
    new-instance p1, Lbni;

    .line 26
    .line 27
    new-instance v0, Lbnf;

    .line 28
    .line 29
    invoke-direct {v0, p0}, Lbnf;-><init>(Landroid/view/ContentInfo;)V

    .line 30
    .line 31
    .line 32
    invoke-direct {p1, v0}, Lbni;-><init>(Lbng;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    :goto_0
    return-object p1
.end method

.method public static b(Landroid/view/View;)[Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)[Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public static c(Ljava/lang/String;I)I
    .locals 7

    .line 1
    const-string v0, "orientation"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x7

    .line 11
    const/4 v2, 0x4

    .line 12
    const/4 v3, 0x0

    .line 13
    const/4 v4, 0x2

    .line 14
    const/4 v5, 0x1

    .line 15
    const/4 v6, 0x3

    .line 16
    sparse-switch v0, :sswitch_data_0

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :sswitch_0
    const-string v0, "ORIENTATION_270"

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_3

    .line 27
    .line 28
    if-eqz p1, :cond_4

    .line 29
    .line 30
    if-eq p1, v5, :cond_2

    .line 31
    .line 32
    if-eq p1, v4, :cond_1

    .line 33
    .line 34
    if-eq p1, v6, :cond_0

    .line 35
    .line 36
    goto :goto_1

    .line 37
    :sswitch_1
    const-string v0, "ORIENTATION_180"

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    if-eqz v0, :cond_3

    .line 44
    .line 45
    if-eqz p1, :cond_0

    .line 46
    .line 47
    if-eq p1, v5, :cond_4

    .line 48
    .line 49
    if-eq p1, v4, :cond_2

    .line 50
    .line 51
    if-eq p1, v6, :cond_1

    .line 52
    .line 53
    goto :goto_1

    .line 54
    :sswitch_2
    const-string v0, "ORIENTATION_90"

    .line 55
    .line 56
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result v0

    .line 60
    if-eqz v0, :cond_3

    .line 61
    .line 62
    if-eqz p1, :cond_1

    .line 63
    .line 64
    if-eq p1, v5, :cond_0

    .line 65
    .line 66
    if-eq p1, v4, :cond_4

    .line 67
    .line 68
    if-eq p1, v6, :cond_2

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :sswitch_3
    const-string v0, "ORIENTATION_0"

    .line 72
    .line 73
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    move-result v0

    .line 77
    if-eqz v0, :cond_3

    .line 78
    .line 79
    if-eqz p1, :cond_2

    .line 80
    .line 81
    if-eq p1, v5, :cond_1

    .line 82
    .line 83
    if-eq p1, v4, :cond_0

    .line 84
    .line 85
    if-eq p1, v6, :cond_4

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_0
    move v1, v6

    .line 89
    goto :goto_2

    .line 90
    :cond_1
    move v1, v2

    .line 91
    goto :goto_2

    .line 92
    :cond_2
    move v1, v3

    .line 93
    goto :goto_2

    .line 94
    :cond_3
    :goto_0
    const/16 p1, 0x22

    .line 95
    .line 96
    const-string v0, "Unknown orientation \""

    .line 97
    .line 98
    invoke-static {p1, p0, v0}, La;->ci(BLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    const-string p1, "TRANSFORM_HINT_RESOLVER"

    .line 103
    .line 104
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 105
    .line 106
    .line 107
    :goto_1
    const/4 v1, -0x1

    .line 108
    :cond_4
    :goto_2
    return v1

    .line 109
    :sswitch_data_0
    .sparse-switch
        -0x5cf5169f -> :sswitch_3
        -0x41adbbfa -> :sswitch_2
        0xbf61fda -> :sswitch_1
        0xbf6237c -> :sswitch_0
    .end sparse-switch
.end method

.method public static d([B[B)Z
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    array-length v1, p0

    .line 5
    array-length v2, p1

    .line 6
    if-lt v1, v2, :cond_1

    .line 7
    .line 8
    move v1, v0

    .line 9
    :goto_0
    if-ge v1, v2, :cond_0

    .line 10
    .line 11
    aget-byte v3, p0, v1

    .line 12
    .line 13
    aget-byte v4, p1, v1

    .line 14
    .line 15
    if-ne v3, v4, :cond_1

    .line 16
    .line 17
    add-int/lit8 v1, v1, 0x1

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const/4 v0, 0x1

    .line 21
    :cond_1
    return v0
.end method

.method public static e(Ljava/lang/Object;)[J
    .locals 5

    .line 1
    instance-of v0, p0, [I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p0, [I

    .line 6
    .line 7
    array-length v0, p0

    .line 8
    new-array v1, v0, [J

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    :goto_0
    if-ge v2, v0, :cond_0

    .line 12
    .line 13
    aget v3, p0, v2

    .line 14
    .line 15
    int-to-long v3, v3

    .line 16
    aput-wide v3, v1, v2

    .line 17
    .line 18
    add-int/lit8 v2, v2, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    return-object v1

    .line 22
    :cond_1
    instance-of v0, p0, [J

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    check-cast p0, [J

    .line 27
    .line 28
    return-object p0

    .line 29
    :cond_2
    const/4 p0, 0x0

    .line 30
    return-object p0
.end method

.method public static f(Lclq;Ljava/lang/String;)Lckj;
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "seq"

    .line 6
    .line 7
    const-string v3, "id"

    .line 8
    .line 9
    const-string v4, "PRAGMA table_info(`"

    .line 10
    .line 11
    const-string v5, "`)"

    .line 12
    .line 13
    invoke-static {v1, v4, v5}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v4

    .line 17
    invoke-virtual {v0, v4}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    :try_start_0
    invoke-interface {v4}, Lckx;->m()Z

    .line 22
    .line 23
    .line 24
    move-result v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_b

    .line 25
    const-string v11, "name"

    .line 26
    .line 27
    if-nez v6, :cond_0

    .line 28
    .line 29
    :try_start_1
    sget-object v6, Lacup;->a:Lacup;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_b

    .line 30
    .line 31
    invoke-interface {v4}, Ljava/lang/AutoCloseable;->close()V

    .line 32
    .line 33
    .line 34
    const-wide/16 v16, 0x0

    .line 35
    .line 36
    goto :goto_3

    .line 37
    :cond_0
    :try_start_2
    invoke-static {v4, v11}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    const-string v13, "type"

    .line 42
    .line 43
    invoke-static {v4, v13}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 44
    .line 45
    .line 46
    move-result v13

    .line 47
    const-string v14, "notnull"

    .line 48
    .line 49
    invoke-static {v4, v14}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 50
    .line 51
    .line 52
    move-result v14

    .line 53
    const-string v15, "pk"

    .line 54
    .line 55
    invoke-static {v4, v15}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 56
    .line 57
    .line 58
    move-result v15

    .line 59
    const-string v7, "dflt_value"

    .line 60
    .line 61
    invoke-static {v4, v7}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 62
    .line 63
    .line 64
    move-result v7

    .line 65
    new-instance v8, Lacvj;

    .line 66
    .line 67
    const-wide/16 v16, 0x0

    .line 68
    .line 69
    const/16 v9, 0x8

    .line 70
    .line 71
    invoke-direct {v8, v9}, Lacvj;-><init>(I)V

    .line 72
    .line 73
    .line 74
    :goto_0
    invoke-interface {v4, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v19

    .line 78
    invoke-interface {v4, v13}, Lckx;->e(I)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object v20

    .line 82
    invoke-interface {v4, v14}, Lckx;->c(I)J

    .line 83
    .line 84
    .line 85
    move-result-wide v9

    .line 86
    cmp-long v9, v9, v16

    .line 87
    .line 88
    if-eqz v9, :cond_1

    .line 89
    .line 90
    const/16 v21, 0x1

    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_1
    const/16 v21, 0x0

    .line 94
    .line 95
    :goto_1
    invoke-interface {v4, v15}, Lckx;->c(I)J

    .line 96
    .line 97
    .line 98
    move-result-wide v9

    .line 99
    long-to-int v9, v9

    .line 100
    invoke-interface {v4, v7}, Lckx;->l(I)Z

    .line 101
    .line 102
    .line 103
    move-result v10

    .line 104
    if-eqz v10, :cond_2

    .line 105
    .line 106
    const/16 v23, 0x0

    .line 107
    .line 108
    goto :goto_2

    .line 109
    :cond_2
    invoke-interface {v4, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v10

    .line 113
    move-object/from16 v23, v10

    .line 114
    .line 115
    :goto_2
    new-instance v18, Lckg;

    .line 116
    .line 117
    const/16 v24, 0x2

    .line 118
    .line 119
    move/from16 v22, v9

    .line 120
    .line 121
    invoke-direct/range {v18 .. v24}, Lckg;-><init>(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/String;I)V

    .line 122
    .line 123
    .line 124
    move-object/from16 v10, v18

    .line 125
    .line 126
    move-object/from16 v9, v19

    .line 127
    .line 128
    invoke-interface {v8, v9, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    invoke-interface {v4}, Lckx;->m()Z

    .line 132
    .line 133
    .line 134
    move-result v9

    .line 135
    if-nez v9, :cond_14

    .line 136
    .line 137
    invoke-virtual {v8}, Lacvj;->e()Ljava/util/Map;

    .line 138
    .line 139
    .line 140
    move-result-object v6
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_b

    .line 141
    invoke-interface {v4}, Ljava/lang/AutoCloseable;->close()V

    .line 142
    .line 143
    .line 144
    :goto_3
    const-string v4, "PRAGMA foreign_key_list(`"

    .line 145
    .line 146
    invoke-static {v1, v4, v5}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v4

    .line 150
    invoke-virtual {v0, v4}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 151
    .line 152
    .line 153
    move-result-object v4

    .line 154
    :try_start_3
    invoke-static {v4, v3}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 155
    .line 156
    .line 157
    move-result v7

    .line 158
    invoke-static {v4, v2}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 159
    .line 160
    .line 161
    move-result v8

    .line 162
    const-string v9, "table"

    .line 163
    .line 164
    invoke-static {v4, v9}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 165
    .line 166
    .line 167
    move-result v9

    .line 168
    const-string v10, "on_delete"

    .line 169
    .line 170
    invoke-static {v4, v10}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 171
    .line 172
    .line 173
    move-result v10

    .line 174
    const-string v13, "on_update"

    .line 175
    .line 176
    invoke-static {v4, v13}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 177
    .line 178
    .line 179
    move-result v13

    .line 180
    invoke-static {v4, v3}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 181
    .line 182
    .line 183
    move-result v3

    .line 184
    invoke-static {v4, v2}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 185
    .line 186
    .line 187
    move-result v2

    .line 188
    const-string v14, "from"

    .line 189
    .line 190
    invoke-static {v4, v14}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 191
    .line 192
    .line 193
    move-result v14

    .line 194
    const-string v15, "to"

    .line 195
    .line 196
    invoke-static {v4, v15}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 197
    .line 198
    .line 199
    move-result v15

    .line 200
    new-instance v12, Lacvd;

    .line 201
    .line 202
    move-object/from16 v19, v6

    .line 203
    .line 204
    const/16 v6, 0xa

    .line 205
    .line 206
    invoke-direct {v12, v6}, Lacvd;-><init>(I)V

    .line 207
    .line 208
    .line 209
    :goto_4
    invoke-interface {v4}, Lckx;->m()Z

    .line 210
    .line 211
    .line 212
    move-result v20

    .line 213
    if-eqz v20, :cond_3

    .line 214
    .line 215
    new-instance v6, Lckf;

    .line 216
    .line 217
    invoke-interface {v4, v3}, Lckx;->c(I)J

    .line 218
    .line 219
    .line 220
    move-result-wide v0

    .line 221
    long-to-int v0, v0

    .line 222
    move/from16 v21, v10

    .line 223
    .line 224
    move-object v1, v11

    .line 225
    invoke-interface {v4, v2}, Lckx;->c(I)J

    .line 226
    .line 227
    .line 228
    move-result-wide v10

    .line 229
    long-to-int v10, v10

    .line 230
    invoke-interface {v4, v14}, Lckx;->e(I)Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v11

    .line 234
    move-object/from16 v22, v1

    .line 235
    .line 236
    invoke-interface {v4, v15}, Lckx;->e(I)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v1

    .line 240
    invoke-direct {v6, v0, v10, v11, v1}, Lckf;-><init>(IILjava/lang/String;Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    invoke-interface {v12, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 244
    .line 245
    .line 246
    move/from16 v10, v21

    .line 247
    .line 248
    move-object/from16 v11, v22

    .line 249
    .line 250
    goto :goto_4

    .line 251
    :cond_3
    move/from16 v21, v10

    .line 252
    .line 253
    move-object/from16 v22, v11

    .line 254
    .line 255
    invoke-virtual {v12}, Lacvd;->f()Ljava/util/List;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    invoke-static {v0}, Lzws;->aZ(Ljava/lang/Iterable;)Ljava/util/List;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    invoke-interface {v4}, Lckx;->k()V

    .line 264
    .line 265
    .line 266
    new-instance v1, Lacvo;

    .line 267
    .line 268
    invoke-direct {v1}, Lacvo;-><init>()V

    .line 269
    .line 270
    .line 271
    :goto_5
    invoke-interface {v4}, Lckx;->m()Z

    .line 272
    .line 273
    .line 274
    move-result v2

    .line 275
    if-eqz v2, :cond_8

    .line 276
    .line 277
    invoke-interface {v4, v8}, Lckx;->c(I)J

    .line 278
    .line 279
    .line 280
    move-result-wide v2

    .line 281
    cmp-long v2, v2, v16

    .line 282
    .line 283
    if-nez v2, :cond_7

    .line 284
    .line 285
    invoke-interface {v4, v7}, Lckx;->c(I)J

    .line 286
    .line 287
    .line 288
    move-result-wide v2

    .line 289
    long-to-int v2, v2

    .line 290
    new-instance v3, Ljava/util/ArrayList;

    .line 291
    .line 292
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 293
    .line 294
    .line 295
    new-instance v6, Ljava/util/ArrayList;

    .line 296
    .line 297
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 298
    .line 299
    .line 300
    new-instance v10, Ljava/util/ArrayList;

    .line 301
    .line 302
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 303
    .line 304
    .line 305
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 306
    .line 307
    .line 308
    move-result-object v11

    .line 309
    :goto_6
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 310
    .line 311
    .line 312
    move-result v12

    .line 313
    if-eqz v12, :cond_5

    .line 314
    .line 315
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 316
    .line 317
    .line 318
    move-result-object v12

    .line 319
    move-object v14, v12

    .line 320
    check-cast v14, Lckf;

    .line 321
    .line 322
    iget v14, v14, Lckf;->a:I

    .line 323
    .line 324
    if-ne v14, v2, :cond_4

    .line 325
    .line 326
    invoke-interface {v10, v12}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 327
    .line 328
    .line 329
    :cond_4
    goto :goto_6

    .line 330
    :cond_5
    invoke-interface {v10}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 331
    .line 332
    .line 333
    move-result-object v2

    .line 334
    :goto_7
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 335
    .line 336
    .line 337
    move-result v10

    .line 338
    if-eqz v10, :cond_6

    .line 339
    .line 340
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 341
    .line 342
    .line 343
    move-result-object v10

    .line 344
    check-cast v10, Lckf;

    .line 345
    .line 346
    iget-object v11, v10, Lckf;->b:Ljava/lang/String;

    .line 347
    .line 348
    invoke-interface {v3, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 349
    .line 350
    .line 351
    iget-object v10, v10, Lckf;->c:Ljava/lang/String;

    .line 352
    .line 353
    invoke-interface {v6, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 354
    .line 355
    .line 356
    goto :goto_7

    .line 357
    :cond_6
    new-instance v23, Lckh;

    .line 358
    .line 359
    invoke-interface {v4, v9}, Lckx;->e(I)Ljava/lang/String;

    .line 360
    .line 361
    .line 362
    move-result-object v24

    .line 363
    move/from16 v2, v21

    .line 364
    .line 365
    invoke-interface {v4, v2}, Lckx;->e(I)Ljava/lang/String;

    .line 366
    .line 367
    .line 368
    move-result-object v25

    .line 369
    invoke-interface {v4, v13}, Lckx;->e(I)Ljava/lang/String;

    .line 370
    .line 371
    .line 372
    move-result-object v26

    .line 373
    move-object/from16 v27, v3

    .line 374
    .line 375
    move-object/from16 v28, v6

    .line 376
    .line 377
    invoke-direct/range {v23 .. v28}, Lckh;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/List;Ljava/util/List;)V

    .line 378
    .line 379
    .line 380
    move-object/from16 v3, v23

    .line 381
    .line 382
    invoke-interface {v1, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 383
    .line 384
    .line 385
    goto :goto_8

    .line 386
    :cond_7
    move/from16 v2, v21

    .line 387
    .line 388
    :goto_8
    move/from16 v21, v2

    .line 389
    .line 390
    goto :goto_5

    .line 391
    :cond_8
    invoke-virtual {v1}, Lacvo;->b()Ljava/util/Set;

    .line 392
    .line 393
    .line 394
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_8

    .line 395
    invoke-interface {v4}, Ljava/lang/AutoCloseable;->close()V

    .line 396
    .line 397
    .line 398
    const-string v1, "PRAGMA index_list(`"

    .line 399
    .line 400
    move-object/from16 v9, p1

    .line 401
    .line 402
    invoke-static {v9, v1, v5}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 403
    .line 404
    .line 405
    move-result-object v1

    .line 406
    move-object/from16 v10, p0

    .line 407
    .line 408
    invoke-virtual {v10, v1}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 409
    .line 410
    .line 411
    move-result-object v1

    .line 412
    move-object/from16 v11, v22

    .line 413
    .line 414
    :try_start_4
    invoke-static {v1, v11}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 415
    .line 416
    .line 417
    move-result v2

    .line 418
    const-string v3, "origin"

    .line 419
    .line 420
    invoke-static {v1, v3}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 421
    .line 422
    .line 423
    move-result v3

    .line 424
    const-string v4, "unique"

    .line 425
    .line 426
    invoke-static {v1, v4}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 427
    .line 428
    .line 429
    move-result v4

    .line 430
    const/4 v6, -0x1

    .line 431
    if-eq v2, v6, :cond_13

    .line 432
    .line 433
    if-eq v3, v6, :cond_13

    .line 434
    .line 435
    if-eq v4, v6, :cond_13

    .line 436
    .line 437
    new-instance v7, Lacvo;

    .line 438
    .line 439
    invoke-direct {v7}, Lacvo;-><init>()V

    .line 440
    .line 441
    .line 442
    :goto_9
    invoke-interface {v1}, Lckx;->m()Z

    .line 443
    .line 444
    .line 445
    move-result v8

    .line 446
    if-eqz v8, :cond_12

    .line 447
    .line 448
    invoke-interface {v1, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 449
    .line 450
    .line 451
    move-result-object v8

    .line 452
    const-string v12, "c"

    .line 453
    .line 454
    invoke-static {v12, v8}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 455
    .line 456
    .line 457
    move-result v8

    .line 458
    if-eqz v8, :cond_11

    .line 459
    .line 460
    invoke-interface {v1, v2}, Lckx;->e(I)Ljava/lang/String;

    .line 461
    .line 462
    .line 463
    move-result-object v8

    .line 464
    invoke-interface {v1, v4}, Lckx;->c(I)J

    .line 465
    .line 466
    .line 467
    move-result-wide v12

    .line 468
    const-wide/16 v14, 0x1

    .line 469
    .line 470
    cmp-long v12, v12, v14

    .line 471
    .line 472
    if-nez v12, :cond_9

    .line 473
    .line 474
    const/4 v12, 0x1

    .line 475
    goto :goto_a

    .line 476
    :cond_9
    const/4 v12, 0x0

    .line 477
    :goto_a
    const-string v13, "PRAGMA index_xinfo(`"

    .line 478
    .line 479
    invoke-static {v8, v13, v5}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 480
    .line 481
    .line 482
    move-result-object v13

    .line 483
    invoke-virtual {v10, v13}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 484
    .line 485
    .line 486
    move-result-object v13
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_5

    .line 487
    :try_start_5
    const-string v14, "seqno"

    .line 488
    .line 489
    invoke-static {v13, v14}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 490
    .line 491
    .line 492
    move-result v14

    .line 493
    const-string v15, "cid"

    .line 494
    .line 495
    invoke-static {v13, v15}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 496
    .line 497
    .line 498
    move-result v15

    .line 499
    invoke-static {v13, v11}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 500
    .line 501
    .line 502
    move-result v6
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 503
    move-object/from16 v22, v1

    .line 504
    .line 505
    :try_start_6
    const-string v1, "desc"

    .line 506
    .line 507
    invoke-static {v13, v1}, Lccz;->o(Lckx;Ljava/lang/String;)I

    .line 508
    .line 509
    .line 510
    move-result v1

    .line 511
    move/from16 v23, v2

    .line 512
    .line 513
    const/4 v2, -0x1

    .line 514
    if-eq v14, v2, :cond_f

    .line 515
    .line 516
    if-eq v15, v2, :cond_f

    .line 517
    .line 518
    if-eq v6, v2, :cond_f

    .line 519
    .line 520
    if-eq v1, v2, :cond_f

    .line 521
    .line 522
    new-instance v2, Ljava/util/LinkedHashMap;

    .line 523
    .line 524
    invoke-direct {v2}, Ljava/util/LinkedHashMap;-><init>()V

    .line 525
    .line 526
    .line 527
    move/from16 v24, v3

    .line 528
    .line 529
    new-instance v3, Ljava/util/LinkedHashMap;

    .line 530
    .line 531
    invoke-direct {v3}, Ljava/util/LinkedHashMap;-><init>()V

    .line 532
    .line 533
    .line 534
    :goto_b
    invoke-interface {v13}, Lckx;->m()Z

    .line 535
    .line 536
    .line 537
    move-result v25

    .line 538
    move/from16 v26, v4

    .line 539
    .line 540
    if-eqz v25, :cond_c

    .line 541
    .line 542
    move-object/from16 v25, v5

    .line 543
    .line 544
    invoke-interface {v13, v15}, Lckx;->c(I)J

    .line 545
    .line 546
    .line 547
    move-result-wide v4

    .line 548
    long-to-int v4, v4

    .line 549
    if-ltz v4, :cond_b

    .line 550
    .line 551
    invoke-interface {v13, v14}, Lckx;->c(I)J

    .line 552
    .line 553
    .line 554
    move-result-wide v4

    .line 555
    long-to-int v4, v4

    .line 556
    invoke-interface {v13, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 557
    .line 558
    .line 559
    move-result-object v5

    .line 560
    invoke-interface {v13, v1}, Lckx;->c(I)J

    .line 561
    .line 562
    .line 563
    move-result-wide v27

    .line 564
    cmp-long v27, v27, v16

    .line 565
    .line 566
    if-lez v27, :cond_a

    .line 567
    .line 568
    const-string v27, "DESC"

    .line 569
    .line 570
    goto :goto_c

    .line 571
    :cond_a
    const-string v27, "ASC"

    .line 572
    .line 573
    :goto_c
    move/from16 v28, v1

    .line 574
    .line 575
    move-object/from16 v1, v27

    .line 576
    .line 577
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 578
    .line 579
    .line 580
    move-result-object v4

    .line 581
    invoke-interface {v2, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 582
    .line 583
    .line 584
    invoke-interface {v3, v4, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    goto :goto_d

    .line 588
    :cond_b
    move/from16 v28, v1

    .line 589
    .line 590
    :goto_d
    move-object/from16 v5, v25

    .line 591
    .line 592
    move/from16 v4, v26

    .line 593
    .line 594
    move/from16 v1, v28

    .line 595
    .line 596
    goto :goto_b

    .line 597
    :cond_c
    move-object/from16 v25, v5

    .line 598
    .line 599
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 600
    .line 601
    .line 602
    move-result-object v1

    .line 603
    new-instance v2, Lagm;

    .line 604
    .line 605
    const/16 v4, 0xa

    .line 606
    .line 607
    invoke-direct {v2, v4}, Lagm;-><init>(I)V

    .line 608
    .line 609
    .line 610
    invoke-static {v1, v2}, Lzws;->ba(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    .line 611
    .line 612
    .line 613
    move-result-object v1

    .line 614
    new-instance v2, Ljava/util/ArrayList;

    .line 615
    .line 616
    invoke-static {v1, v4}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 617
    .line 618
    .line 619
    move-result v5

    .line 620
    invoke-direct {v2, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 621
    .line 622
    .line 623
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 624
    .line 625
    .line 626
    move-result-object v1

    .line 627
    :goto_e
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 628
    .line 629
    .line 630
    move-result v4

    .line 631
    if-eqz v4, :cond_d

    .line 632
    .line 633
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 634
    .line 635
    .line 636
    move-result-object v4

    .line 637
    check-cast v4, Ljava/util/Map$Entry;

    .line 638
    .line 639
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 640
    .line 641
    .line 642
    move-result-object v4

    .line 643
    check-cast v4, Ljava/lang/String;

    .line 644
    .line 645
    invoke-interface {v2, v4}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 646
    .line 647
    .line 648
    goto :goto_e

    .line 649
    :cond_d
    invoke-static {v2}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 650
    .line 651
    .line 652
    move-result-object v1

    .line 653
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 654
    .line 655
    .line 656
    move-result-object v2

    .line 657
    new-instance v3, Lagm;

    .line 658
    .line 659
    const/16 v4, 0xb

    .line 660
    .line 661
    invoke-direct {v3, v4}, Lagm;-><init>(I)V

    .line 662
    .line 663
    .line 664
    invoke-static {v2, v3}, Lzws;->ba(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    .line 665
    .line 666
    .line 667
    move-result-object v2

    .line 668
    new-instance v3, Ljava/util/ArrayList;

    .line 669
    .line 670
    const/16 v4, 0xa

    .line 671
    .line 672
    invoke-static {v2, v4}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 673
    .line 674
    .line 675
    move-result v5

    .line 676
    invoke-direct {v3, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 677
    .line 678
    .line 679
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 680
    .line 681
    .line 682
    move-result-object v2

    .line 683
    :goto_f
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 684
    .line 685
    .line 686
    move-result v5

    .line 687
    if-eqz v5, :cond_e

    .line 688
    .line 689
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 690
    .line 691
    .line 692
    move-result-object v5

    .line 693
    check-cast v5, Ljava/util/Map$Entry;

    .line 694
    .line 695
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 696
    .line 697
    .line 698
    move-result-object v5

    .line 699
    check-cast v5, Ljava/lang/String;

    .line 700
    .line 701
    invoke-interface {v3, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 702
    .line 703
    .line 704
    goto :goto_f

    .line 705
    :cond_e
    invoke-static {v3}, Lzws;->bd(Ljava/lang/Iterable;)Ljava/util/List;

    .line 706
    .line 707
    .line 708
    move-result-object v2

    .line 709
    new-instance v3, Lcki;

    .line 710
    .line 711
    invoke-direct {v3, v8, v12, v1, v2}, Lcki;-><init>(Ljava/lang/String;ZLjava/util/List;Ljava/util/List;)V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 712
    .line 713
    .line 714
    :try_start_7
    invoke-interface {v13}, Ljava/lang/AutoCloseable;->close()V

    .line 715
    .line 716
    .line 717
    goto :goto_10

    .line 718
    :cond_f
    move/from16 v24, v3

    .line 719
    .line 720
    move/from16 v26, v4

    .line 721
    .line 722
    move-object/from16 v25, v5

    .line 723
    .line 724
    invoke-interface {v13}, Ljava/lang/AutoCloseable;->close()V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_4

    .line 725
    .line 726
    .line 727
    const/4 v3, 0x0

    .line 728
    :goto_10
    if-nez v3, :cond_10

    .line 729
    .line 730
    invoke-interface/range {v22 .. v22}, Ljava/lang/AutoCloseable;->close()V

    .line 731
    .line 732
    .line 733
    goto :goto_14

    .line 734
    :cond_10
    :try_start_8
    invoke-interface {v7, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_4

    .line 735
    .line 736
    .line 737
    goto :goto_13

    .line 738
    :catchall_0
    move-exception v0

    .line 739
    goto :goto_11

    .line 740
    :catchall_1
    move-exception v0

    .line 741
    move-object/from16 v22, v1

    .line 742
    .line 743
    :goto_11
    move-object v1, v0

    .line 744
    :try_start_9
    throw v1
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 745
    :catchall_2
    move-exception v0

    .line 746
    move-object v2, v0

    .line 747
    :try_start_a
    invoke-interface {v13}, Ljava/lang/AutoCloseable;->close()V
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 748
    .line 749
    .line 750
    goto :goto_12

    .line 751
    :catchall_3
    move-exception v0

    .line 752
    :try_start_b
    invoke-static {v1, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 753
    .line 754
    .line 755
    :goto_12
    throw v2

    .line 756
    :cond_11
    move-object/from16 v22, v1

    .line 757
    .line 758
    move/from16 v23, v2

    .line 759
    .line 760
    move/from16 v24, v3

    .line 761
    .line 762
    move/from16 v26, v4

    .line 763
    .line 764
    move-object/from16 v25, v5

    .line 765
    .line 766
    :goto_13
    move-object/from16 v1, v22

    .line 767
    .line 768
    move/from16 v2, v23

    .line 769
    .line 770
    move/from16 v3, v24

    .line 771
    .line 772
    move-object/from16 v5, v25

    .line 773
    .line 774
    move/from16 v4, v26

    .line 775
    .line 776
    goto/16 :goto_9

    .line 777
    .line 778
    :cond_12
    move-object/from16 v22, v1

    .line 779
    .line 780
    invoke-virtual {v7}, Lacvo;->b()Ljava/util/Set;

    .line 781
    .line 782
    .line 783
    move-result-object v12
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_4

    .line 784
    invoke-interface/range {v22 .. v22}, Ljava/lang/AutoCloseable;->close()V

    .line 785
    .line 786
    .line 787
    goto :goto_15

    .line 788
    :catchall_4
    move-exception v0

    .line 789
    goto :goto_16

    .line 790
    :cond_13
    move-object/from16 v22, v1

    .line 791
    .line 792
    invoke-interface/range {v22 .. v22}, Ljava/lang/AutoCloseable;->close()V

    .line 793
    .line 794
    .line 795
    :goto_14
    const/4 v12, 0x0

    .line 796
    :goto_15
    new-instance v1, Lckj;

    .line 797
    .line 798
    move-object/from16 v6, v19

    .line 799
    .line 800
    invoke-direct {v1, v9, v6, v0, v12}, Lckj;-><init>(Ljava/lang/String;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)V

    .line 801
    .line 802
    .line 803
    return-object v1

    .line 804
    :catchall_5
    move-exception v0

    .line 805
    move-object/from16 v22, v1

    .line 806
    .line 807
    :goto_16
    move-object v1, v0

    .line 808
    :try_start_c
    throw v1
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_6

    .line 809
    :catchall_6
    move-exception v0

    .line 810
    move-object v2, v0

    .line 811
    :try_start_d
    invoke-interface/range {v22 .. v22}, Ljava/lang/AutoCloseable;->close()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_7

    .line 812
    .line 813
    .line 814
    goto :goto_17

    .line 815
    :catchall_7
    move-exception v0

    .line 816
    invoke-static {v1, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 817
    .line 818
    .line 819
    :goto_17
    throw v2

    .line 820
    :catchall_8
    move-exception v0

    .line 821
    move-object v1, v0

    .line 822
    :try_start_e
    throw v1
    :try_end_e
    .catchall {:try_start_e .. :try_end_e} :catchall_9

    .line 823
    :catchall_9
    move-exception v0

    .line 824
    move-object v2, v0

    .line 825
    :try_start_f
    invoke-interface {v4}, Ljava/lang/AutoCloseable;->close()V
    :try_end_f
    .catchall {:try_start_f .. :try_end_f} :catchall_a

    .line 826
    .line 827
    .line 828
    goto :goto_18

    .line 829
    :catchall_a
    move-exception v0

    .line 830
    invoke-static {v1, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 831
    .line 832
    .line 833
    :goto_18
    throw v2

    .line 834
    :cond_14
    goto/16 :goto_0

    .line 835
    .line 836
    :catchall_b
    move-exception v0

    .line 837
    move-object v1, v0

    .line 838
    :try_start_10
    throw v1
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_c

    .line 839
    :catchall_c
    move-exception v0

    .line 840
    move-object v2, v0

    .line 841
    :try_start_11
    invoke-interface {v4}, Ljava/lang/AutoCloseable;->close()V
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_d

    .line 842
    .line 843
    .line 844
    goto :goto_19

    .line 845
    :catchall_d
    move-exception v0

    .line 846
    invoke-static {v1, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 847
    .line 848
    .line 849
    :goto_19
    throw v2
.end method

.method public static g(Ljava/lang/StringBuilder;I)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    if-ge v0, p1, :cond_1

    .line 3
    .line 4
    const/16 v1, 0x3f

    .line 5
    .line 6
    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 7
    .line 8
    .line 9
    add-int/lit8 v1, p1, -0x1

    .line 10
    .line 11
    if-ge v0, v1, :cond_0

    .line 12
    .line 13
    const/16 v1, 0x2c

    .line 14
    .line 15
    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    return-void
.end method

.method public static h(Ljava/util/HashMap;Lacxs;)V
    .locals 7

    .line 1
    const-string v0, "map"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/util/HashMap;

    .line 7
    .line 8
    const/16 v1, 0x3e7

    .line 9
    .line 10
    invoke-direct {v0, v1}, Ljava/util/HashMap;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    const/4 v3, 0x0

    .line 22
    move v4, v3

    .line 23
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    if-eqz v5, :cond_1

    .line 28
    .line 29
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    const-string v6, "next(...)"

    .line 34
    .line 35
    invoke-static {v5, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, v5}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    invoke-interface {v0, v5, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    add-int/lit8 v4, v4, 0x1

    .line 46
    .line 47
    if-ne v4, v1, :cond_0

    .line 48
    .line 49
    invoke-interface {p1, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0}, Ljava/util/HashMap;->clear()V

    .line 53
    .line 54
    .line 55
    move v4, v3

    .line 56
    :cond_0
    goto :goto_0

    .line 57
    :cond_1
    if-lez v4, :cond_2

    .line 58
    .line 59
    invoke-interface {p1, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    :cond_2
    return-void
.end method

.method public static i(Lclq;)V
    .locals 4

    .line 1
    new-instance v0, Lacvd;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lacvd;-><init>(I)V

    .line 6
    .line 7
    .line 8
    const-string v1, "SELECT name FROM sqlite_master WHERE type = \'trigger\'"

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    :goto_0
    :try_start_0
    invoke-interface {v1}, Lckx;->m()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    const/4 v3, 0x0

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    invoke-interface {v1, v3}, Lckx;->e(I)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 v2, 0x0

    .line 30
    invoke-static {v1, v2}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v0}, Lacvd;->f()Ljava/util/List;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lacvd;

    .line 38
    .line 39
    invoke-virtual {v0, v3}, Lacvd;->listIterator(I)Ljava/util/ListIterator;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_2

    .line 48
    .line 49
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    check-cast v1, Ljava/lang/String;

    .line 54
    .line 55
    const-string v2, "room_fts_content_sync_"

    .line 56
    .line 57
    invoke-static {v1, v2, v3}, Lacyo;->Y(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eqz v2, :cond_1

    .line 62
    .line 63
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    const-string v2, "DROP TRIGGER IF EXISTS "

    .line 68
    .line 69
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    invoke-static {p0, v1}, Lccz;->n(Lclq;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    :cond_1
    goto :goto_1

    .line 77
    :cond_2
    return-void

    .line 78
    :catchall_0
    move-exception p0

    .line 79
    :try_start_1
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 80
    :catchall_1
    move-exception v0

    .line 81
    invoke-static {v1, p0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 82
    .line 83
    .line 84
    throw v0
.end method

.method public static j(Lclq;)V
    .locals 8

    .line 1
    const-string v0, "PRAGMA foreign_key_check(`image_files`)"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lclq;->a(Ljava/lang/String;)Lckx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :try_start_0
    invoke-interface {p0}, Lckx;->m()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_4

    .line 12
    .line 13
    const-string v0, "\nNumber of rows in violation: "

    .line 14
    .line 15
    const-string v1, "\nViolation(s) detected in the following constraint(s):\n"

    .line 16
    .line 17
    new-instance v2, Ljava/lang/StringBuilder;

    .line 18
    .line 19
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 20
    .line 21
    .line 22
    new-instance v3, Ljava/util/LinkedHashMap;

    .line 23
    .line 24
    invoke-direct {v3}, Ljava/util/LinkedHashMap;-><init>()V

    .line 25
    .line 26
    .line 27
    const/4 v4, 0x0

    .line 28
    move v5, v4

    .line 29
    :goto_0
    if-nez v5, :cond_0

    .line 30
    .line 31
    const-string v5, "Foreign key violation(s) detected in \'"

    .line 32
    .line 33
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-interface {p0, v4}, Lckx;->e(I)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v5, "\'.\n"

    .line 44
    .line 45
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    move v5, v4

    .line 49
    :cond_0
    const/4 v6, 0x3

    .line 50
    invoke-interface {p0, v6}, Lckx;->e(I)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object v6

    .line 54
    invoke-interface {v3, v6}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v7

    .line 58
    if-nez v7, :cond_1

    .line 59
    .line 60
    const/4 v7, 0x2

    .line 61
    invoke-interface {p0, v7}, Lckx;->e(I)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v7

    .line 65
    invoke-interface {v3, v6, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    :cond_1
    add-int/lit8 v5, v5, 0x1

    .line 69
    .line 70
    invoke-interface {p0}, Lckx;->m()Z

    .line 71
    .line 72
    .line 73
    move-result v6

    .line 74
    if-nez v6, :cond_3

    .line 75
    .line 76
    const-string v4, "Number of different violations discovered: "

    .line 77
    .line 78
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-interface {v3}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 82
    .line 83
    .line 84
    move-result-object v4

    .line 85
    invoke-interface {v4}, Ljava/util/Set;->size()I

    .line 86
    .line 87
    .line 88
    move-result v4

    .line 89
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v2, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 110
    .line 111
    .line 112
    move-result v1

    .line 113
    if-eqz v1, :cond_2

    .line 114
    .line 115
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    check-cast v1, Ljava/util/Map$Entry;

    .line 120
    .line 121
    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v3

    .line 125
    check-cast v3, Ljava/lang/String;

    .line 126
    .line 127
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v1

    .line 131
    check-cast v1, Ljava/lang/String;

    .line 132
    .line 133
    const-string v4, "\tParent Table = "

    .line 134
    .line 135
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    const-string v1, ", Foreign Key Constraint Index = "

    .line 142
    .line 143
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 144
    .line 145
    .line 146
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 147
    .line 148
    .line 149
    const/16 v1, 0xa

    .line 150
    .line 151
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 152
    .line 153
    .line 154
    goto :goto_1

    .line 155
    :cond_2
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    new-instance v1, Landroid/database/SQLException;

    .line 160
    .line 161
    invoke-direct {v1, v0}, Landroid/database/SQLException;-><init>(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    throw v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 165
    :cond_3
    goto/16 :goto_0

    .line 166
    .line 167
    :cond_4
    const/4 v0, 0x0

    .line 168
    invoke-static {p0, v0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 169
    .line 170
    .line 171
    return-void

    .line 172
    :catchall_0
    move-exception v0

    .line 173
    :try_start_1
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 174
    :catchall_1
    move-exception v1

    .line 175
    invoke-static {p0, v0}, Lzws;->w(Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V

    .line 176
    .line 177
    .line 178
    throw v1
.end method
