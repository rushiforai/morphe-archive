.class final Lior;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/news3/recognition/WindowPhoneticArbitrator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lior;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public static a(Ljava/util/List;IILjava/util/List;III)I
    .locals 6

    .line 1
    sub-int v0, p2, p1

    .line 2
    .line 3
    sub-int v1, p5, p4

    .line 4
    .line 5
    const v2, 0x7fffffff

    .line 6
    .line 7
    .line 8
    if-ne v0, v1, :cond_2

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    move v3, v1

    .line 12
    :goto_0
    if-ge v1, v0, :cond_1

    .line 13
    .line 14
    add-int v4, p1, v1

    .line 15
    .line 16
    invoke-interface {p0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    check-cast v4, Lioc;

    .line 21
    .line 22
    iget-object v4, v4, Lioc;->a:Ljava/lang/String;

    .line 23
    .line 24
    add-int v5, p4, v1

    .line 25
    .line 26
    invoke-interface {p3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v5

    .line 30
    check-cast v5, Lioc;

    .line 31
    .line 32
    iget-object v5, v5, Lioc;->a:Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {v4, v5}, Liod;->a(Ljava/lang/String;Ljava/lang/String;)I

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    if-eq v4, v2, :cond_0

    .line 39
    .line 40
    if-gt v4, p6, :cond_0

    .line 41
    .line 42
    add-int/2addr v3, v4

    .line 43
    add-int/lit8 v1, v1, 0x1

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    move v3, v2

    .line 47
    :cond_1
    if-eq v3, v2, :cond_2

    .line 48
    .line 49
    move v2, v3

    .line 50
    goto :goto_1

    .line 51
    :cond_2
    invoke-static {p0, p1, p2}, Lior;->e(Ljava/util/List;II)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-static {p3, p4, p5}, Lior;->e(Ljava/util/List;II)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    invoke-static {p0, p1}, Liod;->a(Ljava/lang/String;Ljava/lang/String;)I

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    if-eq p0, v2, :cond_3

    .line 64
    .line 65
    mul-int/2addr p6, v0

    .line 66
    if-gt p0, p6, :cond_3

    .line 67
    .line 68
    move v2, p0

    .line 69
    :cond_3
    :goto_1
    return v2
.end method

.method public static b(Ljava/util/List;)[Ljava/lang/String;
    .locals 3

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    new-array v0, v0, [Ljava/lang/String;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-ge v1, v2, :cond_0

    .line 13
    .line 14
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    check-cast v2, Lioc;

    .line 19
    .line 20
    iget-object v2, v2, Lioc;->a:Ljava/lang/String;

    .line 21
    .line 22
    invoke-static {v2}, Liod;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    aput-object v2, v0, v1

    .line 27
    .line 28
    add-int/lit8 v1, v1, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    return-object v0
.end method

.method public static c(Lmbk;ZIIIZ)I
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move/from16 v6, p2

    .line 6
    .line 7
    move/from16 v7, p3

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    if-lez p4, :cond_e

    .line 11
    .line 12
    iget-object v3, v0, Lmbk;->b:Ljava/lang/Object;

    .line 13
    .line 14
    move-object v8, v3

    .line 15
    check-cast v8, [Ljava/lang/String;

    .line 16
    .line 17
    array-length v9, v8

    .line 18
    invoke-static {v6, v9}, Lior;->h(II)Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-eqz v3, :cond_e

    .line 23
    .line 24
    iget-object v3, v0, Lmbk;->c:Ljava/lang/Object;

    .line 25
    .line 26
    move-object v10, v3

    .line 27
    check-cast v10, [Ljava/lang/String;

    .line 28
    .line 29
    array-length v11, v10

    .line 30
    invoke-static {v7, v11}, Lior;->h(II)Z

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    const/4 v12, -0x1

    .line 35
    if-nez v3, :cond_0

    .line 36
    .line 37
    if-nez p5, :cond_e

    .line 38
    .line 39
    move v2, v12

    .line 40
    return v2

    .line 41
    :cond_0
    iget-object v2, v0, Lmbk;->a:Ljava/lang/Object;

    .line 42
    .line 43
    move-object v13, v2

    .line 44
    check-cast v13, [Z

    .line 45
    .line 46
    aget-boolean v2, v13, v6

    .line 47
    .line 48
    const/4 v14, 0x3

    .line 49
    const/4 v15, 0x1

    .line 50
    if-eqz v2, :cond_3

    .line 51
    .line 52
    move v8, v12

    .line 53
    move v9, v15

    .line 54
    :goto_0
    if-gt v9, v14, :cond_2

    .line 55
    .line 56
    invoke-static {v1, v7, v9, v11}, Lior;->g(ZIII)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-eqz v2, :cond_2

    .line 61
    .line 62
    add-int/lit8 v4, p4, -0x1

    .line 63
    .line 64
    invoke-static {v1, v6, v15}, Lior;->d(ZII)I

    .line 65
    .line 66
    .line 67
    move-result v2

    .line 68
    invoke-static {v1, v7, v9}, Lior;->d(ZII)I

    .line 69
    .line 70
    .line 71
    move-result v3

    .line 72
    move/from16 v5, p5

    .line 73
    .line 74
    invoke-static/range {v0 .. v5}, Lior;->c(Lmbk;ZIIIZ)I

    .line 75
    .line 76
    .line 77
    move-result v2

    .line 78
    if-eq v2, v12, :cond_1

    .line 79
    .line 80
    invoke-static {v8, v2}, Ljava/lang/Math;->max(II)I

    .line 81
    .line 82
    .line 83
    move-result v8

    .line 84
    :cond_1
    add-int/lit8 v9, v9, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_2
    move v2, v8

    .line 88
    return v2

    .line 89
    :cond_3
    move v3, v12

    .line 90
    move v2, v15

    .line 91
    :goto_1
    const/4 v4, 0x2

    .line 92
    if-gt v2, v14, :cond_8

    .line 93
    .line 94
    invoke-static {v1, v7, v2, v11}, Lior;->g(ZIII)Z

    .line 95
    .line 96
    .line 97
    move-result v5

    .line 98
    if-nez v5, :cond_4

    .line 99
    .line 100
    move v8, v4

    .line 101
    move/from16 v18, v15

    .line 102
    .line 103
    move v15, v3

    .line 104
    goto :goto_4

    .line 105
    :cond_4
    if-ne v2, v15, :cond_5

    .line 106
    .line 107
    aget-object v4, v10, v7

    .line 108
    .line 109
    goto :goto_2

    .line 110
    :cond_5
    iget-object v4, v0, Lmbk;->e:Ljava/lang/Object;

    .line 111
    .line 112
    invoke-static {v4, v1, v7, v2}, Lior;->f(Ljava/util/List;ZII)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v4

    .line 116
    invoke-static {v4}, Liod;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    :goto_2
    aget-object v5, v8, v6

    .line 121
    .line 122
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    if-eqz v4, :cond_6

    .line 127
    .line 128
    add-int/lit8 v4, p4, -0x1

    .line 129
    .line 130
    invoke-static {v1, v6, v15}, Lior;->d(ZII)I

    .line 131
    .line 132
    .line 133
    move-result v5

    .line 134
    move/from16 v16, v3

    .line 135
    .line 136
    invoke-static {v1, v7, v2}, Lior;->d(ZII)I

    .line 137
    .line 138
    .line 139
    move-result v3

    .line 140
    move/from16 v17, v2

    .line 141
    .line 142
    move v2, v5

    .line 143
    const/4 v5, 0x1

    .line 144
    move/from16 v18, v15

    .line 145
    .line 146
    move/from16 v15, v16

    .line 147
    .line 148
    invoke-static/range {v0 .. v5}, Lior;->c(Lmbk;ZIIIZ)I

    .line 149
    .line 150
    .line 151
    move-result v2

    .line 152
    if-eq v2, v12, :cond_7

    .line 153
    .line 154
    add-int/lit8 v2, v2, 0x1

    .line 155
    .line 156
    invoke-static {v15, v2}, Ljava/lang/Math;->max(II)I

    .line 157
    .line 158
    .line 159
    move-result v3

    .line 160
    goto :goto_3

    .line 161
    :cond_6
    move/from16 v17, v2

    .line 162
    .line 163
    move/from16 v18, v15

    .line 164
    .line 165
    move v15, v3

    .line 166
    :cond_7
    move v3, v15

    .line 167
    :goto_3
    add-int/lit8 v2, v17, 0x1

    .line 168
    .line 169
    move/from16 v15, v18

    .line 170
    .line 171
    goto :goto_1

    .line 172
    :cond_8
    move/from16 v18, v15

    .line 173
    .line 174
    move v15, v3

    .line 175
    move v8, v4

    .line 176
    :goto_4
    if-gt v8, v14, :cond_d

    .line 177
    .line 178
    invoke-static {v1, v6, v8, v9}, Lior;->g(ZIII)Z

    .line 179
    .line 180
    .line 181
    move-result v2

    .line 182
    if-eqz v2, :cond_d

    .line 183
    .line 184
    if-eqz v1, :cond_9

    .line 185
    .line 186
    sub-int v2, v6, v8

    .line 187
    .line 188
    add-int/lit8 v2, v2, 0x1

    .line 189
    .line 190
    goto :goto_5

    .line 191
    :cond_9
    move v2, v6

    .line 192
    :goto_5
    move v3, v2

    .line 193
    :goto_6
    add-int v4, v2, v8

    .line 194
    .line 195
    if-ge v3, v4, :cond_a

    .line 196
    .line 197
    aget-boolean v4, v13, v3

    .line 198
    .line 199
    if-nez v4, :cond_d

    .line 200
    .line 201
    add-int/lit8 v3, v3, 0x1

    .line 202
    .line 203
    goto :goto_6

    .line 204
    :cond_a
    iget-object v2, v0, Lmbk;->d:Ljava/lang/Object;

    .line 205
    .line 206
    invoke-static {v2, v1, v6, v8}, Lior;->f(Ljava/util/List;ZII)Ljava/lang/String;

    .line 207
    .line 208
    .line 209
    move-result-object v2

    .line 210
    invoke-static {v2}, Liod;->f(Ljava/lang/String;)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v2

    .line 214
    aget-object v3, v10, v7

    .line 215
    .line 216
    invoke-virtual {v2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 217
    .line 218
    .line 219
    move-result v2

    .line 220
    if-eqz v2, :cond_b

    .line 221
    .line 222
    invoke-static {v1, v6, v8}, Lior;->d(ZII)I

    .line 223
    .line 224
    .line 225
    move-result v2

    .line 226
    move/from16 v11, v18

    .line 227
    .line 228
    invoke-static {v1, v7, v11}, Lior;->d(ZII)I

    .line 229
    .line 230
    .line 231
    move-result v3

    .line 232
    sub-int v4, p4, v8

    .line 233
    .line 234
    const/4 v5, 0x1

    .line 235
    invoke-static/range {v0 .. v5}, Lior;->c(Lmbk;ZIIIZ)I

    .line 236
    .line 237
    .line 238
    move-result v2

    .line 239
    if-eq v2, v12, :cond_c

    .line 240
    .line 241
    add-int/2addr v2, v8

    .line 242
    invoke-static {v15, v2}, Ljava/lang/Math;->max(II)I

    .line 243
    .line 244
    .line 245
    move-result v15

    .line 246
    goto :goto_7

    .line 247
    :cond_b
    move/from16 v11, v18

    .line 248
    .line 249
    :cond_c
    :goto_7
    add-int/lit8 v8, v8, 0x1

    .line 250
    .line 251
    move-object/from16 v0, p0

    .line 252
    .line 253
    move/from16 v1, p1

    .line 254
    .line 255
    move/from16 v18, v11

    .line 256
    .line 257
    goto :goto_4

    .line 258
    :cond_d
    move v2, v15

    .line 259
    :cond_e
    return v2
.end method

.method private static d(ZII)I
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    sub-int/2addr p1, p2

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    add-int/2addr p1, p2

    .line 6
    :goto_0
    return p1
.end method

.method private static e(Ljava/util/List;II)Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    :goto_0
    if-ge p1, p2, :cond_0

    .line 7
    .line 8
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Lioc;

    .line 13
    .line 14
    iget-object v1, v1, Lioc;->a:Ljava/lang/String;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    add-int/lit8 p1, p1, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method private static f(Ljava/util/List;ZII)Ljava/lang/String;
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    sub-int/2addr p2, p3

    .line 4
    add-int/lit8 p2, p2, 0x1

    .line 5
    .line 6
    :cond_0
    add-int/2addr p3, p2

    .line 7
    invoke-static {p0, p2, p3}, Lior;->e(Ljava/util/List;II)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method private static g(ZIII)Z
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    sub-int/2addr p1, p2

    .line 5
    add-int/2addr p1, v0

    .line 6
    if-ltz p1, :cond_1

    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    add-int/2addr p1, p2

    .line 10
    if-le p1, p3, :cond_2

    .line 11
    .line 12
    :cond_1
    const/4 v0, 0x0

    .line 13
    :cond_2
    :goto_0
    return v0
.end method

.method private static h(II)Z
    .locals 0

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    if-ge p0, p1, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method
