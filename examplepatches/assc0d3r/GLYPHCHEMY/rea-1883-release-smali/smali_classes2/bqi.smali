.class public Lbqi;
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

.method static a(I)I
    .locals 5

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    move v2, v0

    .line 4
    :goto_0
    const/16 v3, 0x200

    .line 5
    .line 6
    if-gt v2, v3, :cond_9

    .line 7
    .line 8
    and-int v4, p0, v2

    .line 9
    .line 10
    if-eqz v4, :cond_8

    .line 11
    .line 12
    if-eq v2, v0, :cond_7

    .line 13
    .line 14
    const/4 v4, 0x2

    .line 15
    if-eq v2, v4, :cond_6

    .line 16
    .line 17
    const/4 v4, 0x4

    .line 18
    if-eq v2, v4, :cond_5

    .line 19
    .line 20
    const/16 v4, 0x8

    .line 21
    .line 22
    if-eq v2, v4, :cond_4

    .line 23
    .line 24
    const/16 v4, 0x10

    .line 25
    .line 26
    if-eq v2, v4, :cond_3

    .line 27
    .line 28
    const/16 v4, 0x20

    .line 29
    .line 30
    if-eq v2, v4, :cond_2

    .line 31
    .line 32
    const/16 v4, 0x40

    .line 33
    .line 34
    if-eq v2, v4, :cond_1

    .line 35
    .line 36
    const/16 v4, 0x80

    .line 37
    .line 38
    if-eq v2, v4, :cond_0

    .line 39
    .line 40
    if-ne v2, v3, :cond_8

    .line 41
    .line 42
    invoke-static {}, Laov$$ExternalSyntheticApiModelOutline0;->m()I

    .line 43
    .line 44
    .line 45
    move-result v3

    .line 46
    goto :goto_1

    .line 47
    :cond_0
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$1()I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    goto :goto_1

    .line 52
    :cond_1
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$2()I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    goto :goto_1

    .line 57
    :cond_2
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$3()I

    .line 58
    .line 59
    .line 60
    move-result v3

    .line 61
    goto :goto_1

    .line 62
    :cond_3
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$4()I

    .line 63
    .line 64
    .line 65
    move-result v3

    .line 66
    goto :goto_1

    .line 67
    :cond_4
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$5()I

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    goto :goto_1

    .line 72
    :cond_5
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$6()I

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    goto :goto_1

    .line 77
    :cond_6
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m$7()I

    .line 78
    .line 79
    .line 80
    move-result v3

    .line 81
    goto :goto_1

    .line 82
    :cond_7
    invoke-static {}, La$$ExternalSyntheticApiModelOutline0;->m()I

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    :goto_1
    or-int/2addr v1, v3

    .line 87
    :cond_8
    shl-int/lit8 v2, v2, 0x1

    .line 88
    .line 89
    goto :goto_0

    .line 90
    :cond_9
    return v1
.end method

.method public static b(Landroid/view/View;F)V
    .locals 0

    .line 1
    :try_start_0
    invoke-static {p0, p1}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;F)V
    :try_end_0
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    :catch_0
    return-void
.end method

.method public static c(FFFF)Lcas;
    .locals 16

    .line 1
    sget v0, Lcbf;->a:F

    .line 2
    .line 3
    const v0, 0x3eaaaaaa

    .line 4
    .line 5
    .line 6
    mul-float v1, p1, v0

    .line 7
    .line 8
    const v2, 0x3f2aaaab

    .line 9
    .line 10
    .line 11
    mul-float v3, p3, v2

    .line 12
    .line 13
    mul-float v0, v0, p0

    .line 14
    .line 15
    mul-float v2, v2, p2

    .line 16
    .line 17
    const v4, 0x3f2aaaaa

    .line 18
    .line 19
    .line 20
    mul-float v5, p1, v4

    .line 21
    .line 22
    const v6, 0x3eaaaaab

    .line 23
    .line 24
    .line 25
    mul-float v7, p3, v6

    .line 26
    .line 27
    mul-float v4, v4, p0

    .line 28
    .line 29
    mul-float v6, v6, p2

    .line 30
    .line 31
    add-float v10, v4, v6

    .line 32
    .line 33
    add-float v11, v5, v7

    .line 34
    .line 35
    add-float v12, v0, v2

    .line 36
    .line 37
    add-float v13, v1, v3

    .line 38
    .line 39
    move/from16 v8, p0

    .line 40
    .line 41
    move/from16 v9, p1

    .line 42
    .line 43
    move/from16 v14, p2

    .line 44
    .line 45
    move/from16 v15, p3

    .line 46
    .line 47
    invoke-static/range {v8 .. v15}, Lbrq;->n(FFFFFFFF)Lcas;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    return-object v0
.end method

.method public static d(J)F
    .locals 1

    .line 1
    const/16 v0, 0x20

    .line 2
    .line 3
    shr-long/2addr p0, v0

    .line 4
    long-to-int p0, p0

    .line 5
    invoke-static {p0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static e(J)F
    .locals 2

    .line 1
    const-wide v0, 0xffffffffL

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    and-long/2addr p0, v0

    .line 7
    long-to-int p0, p0

    .line 8
    invoke-static {p0}, Ljava/lang/Float;->intBitsToFloat(I)F

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public static f(JJ)J
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lbqi;->d(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p2, p3}, Lbqi;->d(J)F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    add-float/2addr v0, v1

    .line 10
    invoke-static {p0, p1}, Lbqi;->e(J)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p2, p3}, Lbqi;->e(J)F

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    add-float/2addr p0, p1

    .line 19
    invoke-static {v0, p0}, Lazs;->a(FF)J

    .line 20
    .line 21
    .line 22
    move-result-wide p0

    .line 23
    return-wide p0
.end method

.method public static g(JJ)J
    .locals 2

    .line 1
    invoke-static {p0, p1}, Lbqi;->d(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p2, p3}, Lbqi;->d(J)F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    mul-float/2addr v0, v1

    .line 10
    invoke-static {p0, p1}, Lbqi;->e(J)F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-static {p2, p3}, Lbqi;->e(J)F

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    mul-float/2addr p0, p1

    .line 19
    invoke-static {v0, p0}, Lazs;->a(FF)J

    .line 20
    .line 21
    .line 22
    move-result-wide p0

    .line 23
    return-wide p0
.end method

.method public static h(Ljava/util/ArrayList;J)V
    .locals 1

    .line 1
    invoke-static {p1, p2}, Lbqi;->d(J)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    invoke-static {p1, p2}, Lbqi;->e(J)F

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public static i(Lvbh;Ljava/util/ArrayList;I)V
    .locals 33

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const/4 v2, 0x2

    .line 6
    const/4 v3, 0x1

    .line 7
    if-eqz p2, :cond_6

    .line 8
    .line 9
    iget v4, v0, Lvbh;->a:F

    .line 10
    .line 11
    const/high16 v5, 0x3f800000    # 1.0f

    .line 12
    .line 13
    add-float v6, v4, v5

    .line 14
    .line 15
    div-float/2addr v5, v6

    .line 16
    invoke-static {v5, v5}, Lazs;->a(FF)J

    .line 17
    .line 18
    .line 19
    move-result-wide v5

    .line 20
    const/high16 v7, 0x3f000000    # 0.5f

    .line 21
    .line 22
    mul-float v8, v4, v7

    .line 23
    .line 24
    add-float/2addr v8, v7

    .line 25
    float-to-double v8, v8

    .line 26
    invoke-static {v8, v9}, Ljava/lang/Math;->sqrt(D)D

    .line 27
    .line 28
    .line 29
    move-result-wide v8

    .line 30
    double-to-float v8, v8

    .line 31
    iget-object v0, v0, Lvbh;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast v0, [Lazs;

    .line 34
    .line 35
    const/4 v9, 0x0

    .line 36
    aget-object v10, v0, v9

    .line 37
    .line 38
    iget-wide v10, v10, Lazs;->a:J

    .line 39
    .line 40
    aget-object v12, v0, v3

    .line 41
    .line 42
    iget-wide v12, v12, Lazs;->a:J

    .line 43
    .line 44
    aget-object v14, v0, v2

    .line 45
    .line 46
    iget-wide v14, v14, Lazs;->a:J

    .line 47
    .line 48
    move/from16 v16, v2

    .line 49
    .line 50
    move/from16 v17, v3

    .line 51
    .line 52
    invoke-static {v4, v4}, Lazs;->a(FF)J

    .line 53
    .line 54
    .line 55
    move-result-wide v2

    .line 56
    invoke-static {v2, v3, v12, v13}, Lbqi;->g(JJ)J

    .line 57
    .line 58
    .line 59
    move-result-wide v2

    .line 60
    move/from16 v18, v8

    .line 61
    .line 62
    invoke-static {v10, v11, v2, v3}, Lbqi;->f(JJ)J

    .line 63
    .line 64
    .line 65
    move-result-wide v7

    .line 66
    invoke-static {v7, v8, v2, v3}, Lbqi;->f(JJ)J

    .line 67
    .line 68
    .line 69
    move-result-wide v7

    .line 70
    invoke-static {v7, v8, v14, v15}, Lbqi;->f(JJ)J

    .line 71
    .line 72
    .line 73
    move-result-wide v7

    .line 74
    invoke-static {v7, v8, v5, v6}, Lbqi;->g(JJ)J

    .line 75
    .line 76
    .line 77
    move-result-wide v7

    .line 78
    move/from16 p0, v9

    .line 79
    .line 80
    move-wide/from16 v19, v12

    .line 81
    .line 82
    const/high16 v9, 0x3f000000    # 0.5f

    .line 83
    .line 84
    invoke-static {v9, v9}, Lazs;->a(FF)J

    .line 85
    .line 86
    .line 87
    move-result-wide v12

    .line 88
    invoke-static {v7, v8, v12, v13}, Lbqi;->g(JJ)J

    .line 89
    .line 90
    .line 91
    move-result-wide v7

    .line 92
    invoke-static {v7, v8}, Lbqi;->d(J)F

    .line 93
    .line 94
    .line 95
    move-result v9

    .line 96
    invoke-static {v9}, Ljava/lang/Math;->abs(F)F

    .line 97
    .line 98
    .line 99
    move-result v9

    .line 100
    const v12, 0x7f7fffff    # Float.MAX_VALUE

    .line 101
    .line 102
    .line 103
    cmpg-float v9, v9, v12

    .line 104
    .line 105
    if-gtz v9, :cond_0

    .line 106
    .line 107
    invoke-static {v7, v8}, Lbqi;->e(J)F

    .line 108
    .line 109
    .line 110
    move-result v9

    .line 111
    invoke-static {v9}, Ljava/lang/Math;->abs(F)F

    .line 112
    .line 113
    .line 114
    move-result v9

    .line 115
    cmpg-float v9, v9, v12

    .line 116
    .line 117
    if-lez v9, :cond_1

    .line 118
    .line 119
    :cond_0
    float-to-double v7, v4

    .line 120
    invoke-static {v10, v11}, Lbqi;->d(J)F

    .line 121
    .line 122
    .line 123
    move-result v4

    .line 124
    float-to-double v12, v4

    .line 125
    invoke-static/range {v19 .. v20}, Lbqi;->d(J)F

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    move-wide/from16 v21, v7

    .line 130
    .line 131
    float-to-double v7, v4

    .line 132
    invoke-static {v14, v15}, Lbqi;->d(J)F

    .line 133
    .line 134
    .line 135
    move-result v4

    .line 136
    move-wide/from16 v23, v7

    .line 137
    .line 138
    float-to-double v7, v4

    .line 139
    invoke-static {v10, v11}, Lbqi;->e(J)F

    .line 140
    .line 141
    .line 142
    move-result v4

    .line 143
    move-wide/from16 v25, v7

    .line 144
    .line 145
    float-to-double v7, v4

    .line 146
    invoke-static/range {v19 .. v20}, Lbqi;->e(J)F

    .line 147
    .line 148
    .line 149
    move-result v4

    .line 150
    move-wide/from16 v19, v7

    .line 151
    .line 152
    float-to-double v7, v4

    .line 153
    invoke-static {v14, v15}, Lbqi;->e(J)F

    .line 154
    .line 155
    .line 156
    move-result v4

    .line 157
    move-wide/from16 v27, v7

    .line 158
    .line 159
    float-to-double v7, v4

    .line 160
    const-wide/high16 v29, 0x3ff0000000000000L    # 1.0

    .line 161
    .line 162
    add-double v31, v21, v29

    .line 163
    .line 164
    div-double v29, v29, v31

    .line 165
    .line 166
    add-double v21, v21, v21

    .line 167
    .line 168
    mul-double v27, v27, v21

    .line 169
    .line 170
    add-double v19, v19, v27

    .line 171
    .line 172
    add-double v19, v19, v7

    .line 173
    .line 174
    const-wide/high16 v7, 0x3fe0000000000000L    # 0.5

    .line 175
    .line 176
    mul-double v29, v29, v7

    .line 177
    .line 178
    mul-double v7, v19, v29

    .line 179
    .line 180
    mul-double v21, v21, v23

    .line 181
    .line 182
    add-double v12, v12, v21

    .line 183
    .line 184
    add-double v12, v12, v25

    .line 185
    .line 186
    mul-double v12, v12, v29

    .line 187
    .line 188
    double-to-float v4, v12

    .line 189
    double-to-float v7, v7

    .line 190
    invoke-static {v4, v7}, Lazs;->a(FF)J

    .line 191
    .line 192
    .line 193
    move-result-wide v7

    .line 194
    :cond_1
    new-instance v4, Lvbh;

    .line 195
    .line 196
    const/4 v9, 0x3

    .line 197
    new-array v12, v9, [Lazs;

    .line 198
    .line 199
    new-instance v13, Lazs;

    .line 200
    .line 201
    invoke-direct {v13, v10, v11}, Lazs;-><init>(J)V

    .line 202
    .line 203
    .line 204
    aput-object v13, v12, p0

    .line 205
    .line 206
    invoke-static {v10, v11, v2, v3}, Lbqi;->f(JJ)J

    .line 207
    .line 208
    .line 209
    move-result-wide v10

    .line 210
    invoke-static {v10, v11, v5, v6}, Lbqi;->g(JJ)J

    .line 211
    .line 212
    .line 213
    move-result-wide v10

    .line 214
    new-instance v13, Lazs;

    .line 215
    .line 216
    invoke-direct {v13, v10, v11}, Lazs;-><init>(J)V

    .line 217
    .line 218
    .line 219
    aput-object v13, v12, v17

    .line 220
    .line 221
    new-instance v10, Lazs;

    .line 222
    .line 223
    invoke-direct {v10, v7, v8}, Lazs;-><init>(J)V

    .line 224
    .line 225
    .line 226
    aput-object v10, v12, v16

    .line 227
    .line 228
    move/from16 v10, v18

    .line 229
    .line 230
    invoke-direct {v4, v12, v10}, Lvbh;-><init>([Lazs;F)V

    .line 231
    .line 232
    .line 233
    new-instance v11, Lvbh;

    .line 234
    .line 235
    new-array v9, v9, [Lazs;

    .line 236
    .line 237
    new-instance v12, Lazs;

    .line 238
    .line 239
    invoke-direct {v12, v7, v8}, Lazs;-><init>(J)V

    .line 240
    .line 241
    .line 242
    aput-object v12, v9, p0

    .line 243
    .line 244
    invoke-static {v2, v3, v14, v15}, Lbqi;->f(JJ)J

    .line 245
    .line 246
    .line 247
    move-result-wide v2

    .line 248
    invoke-static {v2, v3, v5, v6}, Lbqi;->g(JJ)J

    .line 249
    .line 250
    .line 251
    move-result-wide v2

    .line 252
    new-instance v5, Lazs;

    .line 253
    .line 254
    invoke-direct {v5, v2, v3}, Lazs;-><init>(J)V

    .line 255
    .line 256
    .line 257
    aput-object v5, v9, v17

    .line 258
    .line 259
    new-instance v2, Lazs;

    .line 260
    .line 261
    invoke-direct {v2, v14, v15}, Lazs;-><init>(J)V

    .line 262
    .line 263
    .line 264
    aput-object v2, v9, v16

    .line 265
    .line 266
    invoke-direct {v11, v9, v10}, Lvbh;-><init>([Lazs;F)V

    .line 267
    .line 268
    .line 269
    aget-object v2, v0, p0

    .line 270
    .line 271
    iget-wide v2, v2, Lazs;->a:J

    .line 272
    .line 273
    invoke-static {v2, v3}, Lbqi;->e(J)F

    .line 274
    .line 275
    .line 276
    move-result v2

    .line 277
    aget-object v3, v0, v16

    .line 278
    .line 279
    iget-wide v5, v3, Lazs;->a:J

    .line 280
    .line 281
    invoke-static {v5, v6}, Lbqi;->e(J)F

    .line 282
    .line 283
    .line 284
    move-result v3

    .line 285
    aget-object v0, v0, v17

    .line 286
    .line 287
    iget-wide v5, v0, Lazs;->a:J

    .line 288
    .line 289
    invoke-static {v5, v6}, Lbqi;->e(J)F

    .line 290
    .line 291
    .line 292
    move-result v0

    .line 293
    invoke-static {v2, v0, v3}, Lbqi;->l(FFF)Z

    .line 294
    .line 295
    .line 296
    move-result v0

    .line 297
    if-eqz v0, :cond_5

    .line 298
    .line 299
    iget-object v0, v4, Lvbh;->b:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v0, [Lazs;

    .line 302
    .line 303
    aget-object v5, v0, v16

    .line 304
    .line 305
    iget-wide v5, v5, Lazs;->a:J

    .line 306
    .line 307
    invoke-static {v5, v6}, Lbqi;->e(J)F

    .line 308
    .line 309
    .line 310
    move-result v5

    .line 311
    invoke-static {v2, v5, v3}, Lbqi;->l(FFF)Z

    .line 312
    .line 313
    .line 314
    move-result v6

    .line 315
    if-nez v6, :cond_3

    .line 316
    .line 317
    sub-float v6, v5, v2

    .line 318
    .line 319
    sub-float/2addr v5, v3

    .line 320
    invoke-static {v6}, Ljava/lang/Math;->abs(F)F

    .line 321
    .line 322
    .line 323
    move-result v6

    .line 324
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 325
    .line 326
    .line 327
    move-result v5

    .line 328
    cmpg-float v5, v6, v5

    .line 329
    .line 330
    if-gez v5, :cond_2

    .line 331
    .line 332
    move v5, v2

    .line 333
    goto :goto_0

    .line 334
    :cond_2
    move v5, v3

    .line 335
    :goto_0
    aget-object v6, v0, v16

    .line 336
    .line 337
    iget-wide v6, v6, Lazs;->a:J

    .line 338
    .line 339
    invoke-static {v6, v7}, Lbqi;->d(J)F

    .line 340
    .line 341
    .line 342
    move-result v6

    .line 343
    invoke-static {v6, v5}, Lazs;->a(FF)J

    .line 344
    .line 345
    .line 346
    move-result-wide v6

    .line 347
    new-instance v8, Lazs;

    .line 348
    .line 349
    invoke-direct {v8, v6, v7}, Lazs;-><init>(J)V

    .line 350
    .line 351
    .line 352
    aput-object v8, v0, v16

    .line 353
    .line 354
    iget-object v6, v11, Lvbh;->b:Ljava/lang/Object;

    .line 355
    .line 356
    check-cast v6, [Lazs;

    .line 357
    .line 358
    aget-object v7, v6, p0

    .line 359
    .line 360
    iget-wide v7, v7, Lazs;->a:J

    .line 361
    .line 362
    invoke-static {v7, v8}, Lbqi;->d(J)F

    .line 363
    .line 364
    .line 365
    move-result v7

    .line 366
    invoke-static {v7, v5}, Lazs;->a(FF)J

    .line 367
    .line 368
    .line 369
    move-result-wide v7

    .line 370
    new-instance v5, Lazs;

    .line 371
    .line 372
    invoke-direct {v5, v7, v8}, Lazs;-><init>(J)V

    .line 373
    .line 374
    .line 375
    aput-object v5, v6, p0

    .line 376
    .line 377
    :cond_3
    aget-object v5, v0, v17

    .line 378
    .line 379
    iget-wide v5, v5, Lazs;->a:J

    .line 380
    .line 381
    invoke-static {v5, v6}, Lbqi;->e(J)F

    .line 382
    .line 383
    .line 384
    move-result v5

    .line 385
    aget-object v6, v0, v16

    .line 386
    .line 387
    iget-wide v6, v6, Lazs;->a:J

    .line 388
    .line 389
    invoke-static {v6, v7}, Lbqi;->e(J)F

    .line 390
    .line 391
    .line 392
    move-result v6

    .line 393
    invoke-static {v2, v5, v6}, Lbqi;->l(FFF)Z

    .line 394
    .line 395
    .line 396
    move-result v5

    .line 397
    if-nez v5, :cond_4

    .line 398
    .line 399
    aget-object v5, v0, v17

    .line 400
    .line 401
    iget-wide v5, v5, Lazs;->a:J

    .line 402
    .line 403
    invoke-static {v5, v6}, Lbqi;->d(J)F

    .line 404
    .line 405
    .line 406
    move-result v5

    .line 407
    invoke-static {v5, v2}, Lazs;->a(FF)J

    .line 408
    .line 409
    .line 410
    move-result-wide v5

    .line 411
    new-instance v2, Lazs;

    .line 412
    .line 413
    invoke-direct {v2, v5, v6}, Lazs;-><init>(J)V

    .line 414
    .line 415
    .line 416
    aput-object v2, v0, v17

    .line 417
    .line 418
    :cond_4
    iget-object v0, v11, Lvbh;->b:Ljava/lang/Object;

    .line 419
    .line 420
    check-cast v0, [Lazs;

    .line 421
    .line 422
    aget-object v2, v0, p0

    .line 423
    .line 424
    iget-wide v5, v2, Lazs;->a:J

    .line 425
    .line 426
    invoke-static {v5, v6}, Lbqi;->e(J)F

    .line 427
    .line 428
    .line 429
    move-result v2

    .line 430
    aget-object v5, v0, v17

    .line 431
    .line 432
    iget-wide v5, v5, Lazs;->a:J

    .line 433
    .line 434
    invoke-static {v5, v6}, Lbqi;->e(J)F

    .line 435
    .line 436
    .line 437
    move-result v5

    .line 438
    invoke-static {v2, v5, v3}, Lbqi;->l(FFF)Z

    .line 439
    .line 440
    .line 441
    move-result v2

    .line 442
    if-nez v2, :cond_5

    .line 443
    .line 444
    aget-object v2, v0, v17

    .line 445
    .line 446
    iget-wide v5, v2, Lazs;->a:J

    .line 447
    .line 448
    invoke-static {v5, v6}, Lbqi;->d(J)F

    .line 449
    .line 450
    .line 451
    move-result v2

    .line 452
    invoke-static {v2, v3}, Lazs;->a(FF)J

    .line 453
    .line 454
    .line 455
    move-result-wide v2

    .line 456
    new-instance v5, Lazs;

    .line 457
    .line 458
    invoke-direct {v5, v2, v3}, Lazs;-><init>(J)V

    .line 459
    .line 460
    .line 461
    aput-object v5, v0, v17

    .line 462
    .line 463
    :cond_5
    add-int/lit8 v0, p2, -0x1

    .line 464
    .line 465
    invoke-static {v4, v1, v0}, Lbqi;->i(Lvbh;Ljava/util/ArrayList;I)V

    .line 466
    .line 467
    .line 468
    invoke-static {v11, v1, v0}, Lbqi;->i(Lvbh;Ljava/util/ArrayList;I)V

    .line 469
    .line 470
    .line 471
    goto :goto_1

    .line 472
    :cond_6
    move/from16 v16, v2

    .line 473
    .line 474
    move/from16 v17, v3

    .line 475
    .line 476
    iget-object v0, v0, Lvbh;->b:Ljava/lang/Object;

    .line 477
    .line 478
    check-cast v0, [Lazs;

    .line 479
    .line 480
    aget-object v2, v0, v17

    .line 481
    .line 482
    iget-wide v2, v2, Lazs;->a:J

    .line 483
    .line 484
    invoke-static {v1, v2, v3}, Lbqi;->h(Ljava/util/ArrayList;J)V

    .line 485
    .line 486
    .line 487
    aget-object v0, v0, v16

    .line 488
    .line 489
    iget-wide v2, v0, Lazs;->a:J

    .line 490
    .line 491
    invoke-static {v1, v2, v3}, Lbqi;->h(Ljava/util/ArrayList;J)V

    .line 492
    .line 493
    .line 494
    :goto_1
    return-void
.end method

.method public static j(FFFF)Landroid/graphics/Path;
    .locals 1

    .line 1
    new-instance v0, Landroid/graphics/Path;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Path;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p0, p1}, Landroid/graphics/Path;->moveTo(FF)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0, p2, p3}, Landroid/graphics/Path;->lineTo(FF)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public static k(Lcnk;Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    iget-object p0, p0, Lcnk;->d:Lcng;

    .line 2
    .line 3
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ljava/lang/Thread;->getId()J

    .line 8
    .line 9
    .line 10
    move-result-wide v1

    .line 11
    iget-object v3, p0, Lcng;->a:Lcni;

    .line 12
    .line 13
    iget-object v4, p0, Lcng;->b:Lcni;

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    iget-wide v5, v3, Lcni;->a:J

    .line 18
    .line 19
    cmp-long v5, v5, v1

    .line 20
    .line 21
    if-eqz v5, :cond_2

    .line 22
    .line 23
    :cond_0
    if-eqz v4, :cond_1

    .line 24
    .line 25
    iget-wide v5, v4, Lcni;->a:J

    .line 26
    .line 27
    cmp-long v3, v5, v1

    .line 28
    .line 29
    if-nez v3, :cond_1

    .line 30
    .line 31
    move-object v3, v4

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    invoke-static {}, Landroid/system/Os;->gettid()I

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Ljava/lang/Thread;->getName()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    invoke-virtual {p0, v1, v2}, Lcng;->a(J)Lcni;

    .line 40
    .line 41
    .line 42
    move-result-object v3

    .line 43
    iget-object v0, p0, Lcng;->a:Lcni;

    .line 44
    .line 45
    iput-object v0, p0, Lcng;->b:Lcni;

    .line 46
    .line 47
    iput-object v3, p0, Lcng;->a:Lcni;

    .line 48
    .line 49
    :cond_2
    :goto_0
    iget-object p0, v3, Lcnh;->c:Lcnj;

    .line 50
    .line 51
    iget-boolean p0, p0, Lcnj;->e:Z

    .line 52
    .line 53
    invoke-virtual {p1}, Ljava/lang/Throwable;->getStackTrace()[Ljava/lang/StackTraceElement;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    array-length v0, p0

    .line 58
    const/4 v1, 0x0

    .line 59
    :goto_1
    if-ge v1, v0, :cond_3

    .line 60
    .line 61
    aget-object v2, p0, v1

    .line 62
    .line 63
    invoke-virtual {v2}, Ljava/lang/StackTraceElement;->getClassName()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2}, Ljava/lang/StackTraceElement;->getMethodName()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    invoke-virtual {v2}, Ljava/lang/StackTraceElement;->getFileName()Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    invoke-virtual {v2}, Ljava/lang/StackTraceElement;->getLineNumber()I

    .line 73
    .line 74
    .line 75
    add-int/lit8 v1, v1, 0x1

    .line 76
    .line 77
    goto :goto_1

    .line 78
    :cond_3
    throw p1
.end method

.method private static l(FFF)Z
    .locals 0

    .line 1
    sub-float/2addr p0, p1

    .line 2
    sub-float/2addr p2, p1

    .line 3
    mul-float/2addr p0, p2

    .line 4
    const/4 p1, 0x0

    .line 5
    cmpg-float p0, p0, p1

    .line 6
    .line 7
    if-gtz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method
