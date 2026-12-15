.class public final Ljyx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:I

.field public b:I

.field public c:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 83
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x0

    iput v0, p0, Ljyx;->a:I

    iput v0, p0, Ljyx;->b:I

    const/4 v0, 0x0

    iput-object v0, p0, Ljyx;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;II)V
    .locals 0

    .line 84
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    invoke-virtual {p0, p1, p2, p3}, Ljyx;->d(Landroid/content/Context;II)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lorg/xmlpull/v1/XmlPullParser;)V
    .locals 5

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
    iput-object v0, p0, Ljyx;->c:Ljava/lang/Object;

    .line 10
    .line 11
    const/4 v0, -0x1

    .line 12
    iput v0, p0, Ljyx;->b:I

    .line 13
    .line 14
    invoke-static {p2}, Landroid/util/Xml;->asAttributeSet(Lorg/xmlpull/v1/XmlPullParser;)Landroid/util/AttributeSet;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    sget-object v0, Lbjh;->q:[I

    .line 19
    .line 20
    invoke-virtual {p1, p2, v0}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    invoke-virtual {p2}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    const/4 v1, 0x0

    .line 29
    move v2, v1

    .line 30
    :goto_0
    if-ge v2, v0, :cond_2

    .line 31
    .line 32
    invoke-virtual {p2, v2}, Landroid/content/res/TypedArray;->getIndex(I)I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-nez v3, :cond_0

    .line 37
    .line 38
    iget v3, p0, Ljyx;->a:I

    .line 39
    .line 40
    invoke-virtual {p2, v1, v3}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    iput v3, p0, Ljyx;->a:I

    .line 45
    .line 46
    goto :goto_1

    .line 47
    :cond_0
    const/4 v4, 0x1

    .line 48
    if-ne v3, v4, :cond_1

    .line 49
    .line 50
    iget v3, p0, Ljyx;->b:I

    .line 51
    .line 52
    invoke-virtual {p2, v4, v3}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 53
    .line 54
    .line 55
    move-result v3

    .line 56
    iput v3, p0, Ljyx;->b:I

    .line 57
    .line 58
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 59
    .line 60
    .line 61
    move-result-object v3

    .line 62
    iget v4, p0, Ljyx;->b:I

    .line 63
    .line 64
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getResourceTypeName(I)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    iget v4, p0, Ljyx;->b:I

    .line 72
    .line 73
    invoke-virtual {v3, v4}, Landroid/content/res/Resources;->getResourceName(I)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    :cond_1
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_2
    invoke-virtual {p2}, Landroid/content/res/TypedArray;->recycle()V

    .line 80
    .line 81
    .line 82
    return-void
.end method

.method private final i(ILjava/lang/String;)Ljava/lang/String;
    .locals 18

    .line 1
    invoke-virtual/range {p0 .. p0}, Ljyx;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    move-object/from16 v0, p2

    .line 8
    .line 9
    return-object v0

    .line 10
    :cond_0
    move-object/from16 v0, p0

    .line 11
    .line 12
    iget-object v0, v0, Ljyx;->c:Ljava/lang/Object;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    const/4 v3, 0x1

    .line 16
    move/from16 v4, p1

    .line 17
    .line 18
    if-ne v4, v3, :cond_8

    .line 19
    .line 20
    new-instance v4, Ljava/lang/StringBuilder;

    .line 21
    .line 22
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-virtual/range {p2 .. p2}, Ljava/lang/String;->toCharArray()[C

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    move v6, v2

    .line 30
    :goto_0
    array-length v7, v5

    .line 31
    add-int/lit8 v8, v7, -0x1

    .line 32
    .line 33
    if-ge v6, v8, :cond_7

    .line 34
    .line 35
    move-object v7, v0

    .line 36
    check-cast v7, Lfpx;

    .line 37
    .line 38
    iget-object v8, v7, Lfpx;->a:Lgna;

    .line 39
    .line 40
    aget-char v9, v5, v6

    .line 41
    .line 42
    add-int/lit8 v10, v6, 0x1

    .line 43
    .line 44
    aget-char v11, v5, v10

    .line 45
    .line 46
    invoke-virtual {v8}, Lgna;->a()I

    .line 47
    .line 48
    .line 49
    move-result v12

    .line 50
    add-int/lit8 v12, v12, -0x1

    .line 51
    .line 52
    move v13, v2

    .line 53
    :goto_1
    if-gt v13, v12, :cond_5

    .line 54
    .line 55
    add-int v14, v13, v12

    .line 56
    .line 57
    shr-int/2addr v14, v3

    .line 58
    iget-object v15, v8, Lgna;->b:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast v15, [S

    .line 61
    .line 62
    aget-short v15, v15, v14

    .line 63
    .line 64
    invoke-virtual {v8, v15}, Lgna;->c(I)[C

    .line 65
    .line 66
    .line 67
    move-result-object v16

    .line 68
    aget-char v1, v16, v2

    .line 69
    .line 70
    move/from16 v17, v2

    .line 71
    .line 72
    if-lt v1, v9, :cond_4

    .line 73
    .line 74
    if-ne v1, v9, :cond_1

    .line 75
    .line 76
    aget-char v2, v16, v3

    .line 77
    .line 78
    if-lt v2, v11, :cond_4

    .line 79
    .line 80
    :cond_1
    if-gt v1, v9, :cond_3

    .line 81
    .line 82
    if-ne v1, v9, :cond_2

    .line 83
    .line 84
    aget-char v1, v16, v3

    .line 85
    .line 86
    if-gt v1, v11, :cond_3

    .line 87
    .line 88
    :cond_2
    invoke-virtual {v8, v15}, Lgna;->b(I)[C

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    goto :goto_3

    .line 93
    :cond_3
    add-int/lit8 v14, v14, -0x1

    .line 94
    .line 95
    move v12, v14

    .line 96
    goto :goto_2

    .line 97
    :cond_4
    add-int/lit8 v13, v14, 0x1

    .line 98
    .line 99
    :goto_2
    move/from16 v2, v17

    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_5
    move/from16 v17, v2

    .line 103
    .line 104
    const/4 v1, 0x0

    .line 105
    :goto_3
    if-eqz v1, :cond_6

    .line 106
    .line 107
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append([C)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    add-int/lit8 v6, v6, 0x2

    .line 111
    .line 112
    goto :goto_4

    .line 113
    :cond_6
    iget-object v1, v7, Lfpx;->b:Lnyp;

    .line 114
    .line 115
    aget-char v2, v5, v6

    .line 116
    .line 117
    invoke-virtual {v1, v2}, Lnyp;->B(C)C

    .line 118
    .line 119
    .line 120
    move-result v1

    .line 121
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 122
    .line 123
    .line 124
    move v6, v10

    .line 125
    :goto_4
    move/from16 v2, v17

    .line 126
    .line 127
    goto :goto_0

    .line 128
    :cond_7
    if-ge v6, v7, :cond_10

    .line 129
    .line 130
    check-cast v0, Lfpx;

    .line 131
    .line 132
    iget-object v0, v0, Lfpx;->b:Lnyp;

    .line 133
    .line 134
    aget-char v1, v5, v6

    .line 135
    .line 136
    invoke-virtual {v0, v1}, Lnyp;->B(C)C

    .line 137
    .line 138
    .line 139
    move-result v0

    .line 140
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    goto/16 :goto_a

    .line 144
    .line 145
    :cond_8
    move/from16 v17, v2

    .line 146
    .line 147
    new-instance v4, Ljava/lang/StringBuilder;

    .line 148
    .line 149
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 150
    .line 151
    .line 152
    invoke-virtual/range {p2 .. p2}, Ljava/lang/String;->toCharArray()[C

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    :goto_5
    array-length v5, v1

    .line 157
    add-int/lit8 v6, v5, -0x1

    .line 158
    .line 159
    if-ge v2, v6, :cond_f

    .line 160
    .line 161
    move-object v5, v0

    .line 162
    check-cast v5, Lfpx;

    .line 163
    .line 164
    iget-object v6, v5, Lfpx;->a:Lgna;

    .line 165
    .line 166
    aget-char v7, v1, v2

    .line 167
    .line 168
    add-int/lit8 v8, v2, 0x1

    .line 169
    .line 170
    aget-char v9, v1, v8

    .line 171
    .line 172
    invoke-virtual {v6}, Lgna;->a()I

    .line 173
    .line 174
    .line 175
    move-result v10

    .line 176
    add-int/lit8 v10, v10, -0x1

    .line 177
    .line 178
    move/from16 v11, v17

    .line 179
    .line 180
    :goto_6
    if-gt v11, v10, :cond_d

    .line 181
    .line 182
    add-int v12, v11, v10

    .line 183
    .line 184
    shr-int/2addr v12, v3

    .line 185
    invoke-virtual {v6, v12}, Lgna;->b(I)[C

    .line 186
    .line 187
    .line 188
    move-result-object v13

    .line 189
    aget-char v14, v13, v17

    .line 190
    .line 191
    if-lt v14, v7, :cond_c

    .line 192
    .line 193
    if-ne v14, v7, :cond_9

    .line 194
    .line 195
    aget-char v15, v13, v3

    .line 196
    .line 197
    if-lt v15, v9, :cond_c

    .line 198
    .line 199
    :cond_9
    if-gt v14, v7, :cond_b

    .line 200
    .line 201
    if-ne v14, v7, :cond_a

    .line 202
    .line 203
    aget-char v10, v13, v3

    .line 204
    .line 205
    if-gt v10, v9, :cond_b

    .line 206
    .line 207
    :cond_a
    invoke-virtual {v6, v12}, Lgna;->c(I)[C

    .line 208
    .line 209
    .line 210
    move-result-object v6

    .line 211
    goto :goto_8

    .line 212
    :cond_b
    add-int/lit8 v12, v12, -0x1

    .line 213
    .line 214
    move v10, v12

    .line 215
    goto :goto_7

    .line 216
    :cond_c
    add-int/lit8 v11, v12, 0x1

    .line 217
    .line 218
    :goto_7
    goto :goto_6

    .line 219
    :cond_d
    const/4 v6, 0x0

    .line 220
    :goto_8
    if-eqz v6, :cond_e

    .line 221
    .line 222
    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->append([C)Ljava/lang/StringBuilder;

    .line 223
    .line 224
    .line 225
    add-int/lit8 v2, v2, 0x2

    .line 226
    .line 227
    goto :goto_9

    .line 228
    :cond_e
    iget-object v5, v5, Lfpx;->b:Lnyp;

    .line 229
    .line 230
    aget-char v2, v1, v2

    .line 231
    .line 232
    invoke-virtual {v5, v2}, Lnyp;->A(C)C

    .line 233
    .line 234
    .line 235
    move-result v2

    .line 236
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 237
    .line 238
    .line 239
    move v2, v8

    .line 240
    :goto_9
    goto :goto_5

    .line 241
    :cond_f
    if-ge v2, v5, :cond_10

    .line 242
    .line 243
    check-cast v0, Lfpx;

    .line 244
    .line 245
    iget-object v0, v0, Lfpx;->b:Lnyp;

    .line 246
    .line 247
    aget-char v1, v1, v2

    .line 248
    .line 249
    invoke-virtual {v0, v1}, Lnyp;->A(C)C

    .line 250
    .line 251
    .line 252
    move-result v0

    .line 253
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    :cond_10
    :goto_a
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v0

    .line 260
    return-object v0
.end method


# virtual methods
.method public final a(I)V
    .locals 2

    .line 1
    iget v0, p0, Ljyx;->a:I

    .line 2
    .line 3
    add-int/2addr v0, p1

    .line 4
    iput v0, p0, Ljyx;->a:I

    .line 5
    .line 6
    iget v1, p0, Ljyx;->b:I

    .line 7
    .line 8
    add-int/2addr v1, p1

    .line 9
    iput v1, p0, Ljyx;->b:I

    .line 10
    .line 11
    if-gez v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput v0, p0, Ljyx;->a:I

    .line 15
    .line 16
    :cond_0
    if-ge v1, v0, :cond_1

    .line 17
    .line 18
    iput v0, p0, Ljyx;->b:I

    .line 19
    .line 20
    :cond_1
    return-void
.end method

.method public final b(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    iget v0, p0, Ljyx;->b:I

    .line 2
    .line 3
    invoke-direct {p0, v0, p1}, Ljyx;->i(ILjava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final c(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    iget v0, p0, Ljyx;->a:I

    .line 2
    .line 3
    invoke-direct {p0, v0, p1}, Ljyx;->i(ILjava/lang/String;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final d(Landroid/content/Context;II)V
    .locals 0

    .line 1
    iput p2, p0, Ljyx;->a:I

    .line 2
    .line 3
    iput p3, p0, Ljyx;->b:I

    .line 4
    .line 5
    invoke-virtual {p0}, Ljyx;->e()Z

    .line 6
    .line 7
    .line 8
    move-result p2

    .line 9
    if-eqz p2, :cond_0

    .line 10
    .line 11
    iget-object p2, p0, Ljyx;->c:Ljava/lang/Object;

    .line 12
    .line 13
    if-nez p2, :cond_0

    .line 14
    .line 15
    new-instance p2, Lfpx;

    .line 16
    .line 17
    invoke-direct {p2, p1}, Lfpx;-><init>(Landroid/content/Context;)V

    .line 18
    .line 19
    .line 20
    iput-object p2, p0, Ljyx;->c:Ljava/lang/Object;

    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final e()Z
    .locals 1

    .line 1
    iget v0, p0, Ljyx;->a:I

    .line 2
    .line 3
    iget p0, p0, Ljyx;->b:I

    .line 4
    .line 5
    if-eq v0, p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public final f()I
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    :goto_0
    iget-object v1, p0, Ljyx;->c:Ljava/lang/Object;

    .line 3
    .line 4
    check-cast v1, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-ge v0, v1, :cond_4

    .line 11
    .line 12
    iget-object v1, p0, Ljyx;->c:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v1, Ljava/util/ArrayList;

    .line 15
    .line 16
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lwlf;

    .line 21
    .line 22
    iget v2, v1, Lwlf;->a:F

    .line 23
    .line 24
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    const/high16 v3, -0x40800000    # -1.0f

    .line 29
    .line 30
    if-nez v2, :cond_0

    .line 31
    .line 32
    iget v2, v1, Lwlf;->a:F

    .line 33
    .line 34
    cmpg-float v2, v2, v3

    .line 35
    .line 36
    if-gtz v2, :cond_3

    .line 37
    .line 38
    :cond_0
    iget v2, v1, Lwlf;->e:F

    .line 39
    .line 40
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-nez v2, :cond_1

    .line 45
    .line 46
    iget v2, v1, Lwlf;->e:F

    .line 47
    .line 48
    cmpg-float v2, v2, v3

    .line 49
    .line 50
    if-gtz v2, :cond_3

    .line 51
    .line 52
    :cond_1
    iget v2, v1, Lwlf;->b:F

    .line 53
    .line 54
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    if-nez v2, :cond_2

    .line 59
    .line 60
    iget v2, v1, Lwlf;->b:F

    .line 61
    .line 62
    cmpl-float v2, v2, v3

    .line 63
    .line 64
    if-ltz v2, :cond_3

    .line 65
    .line 66
    :cond_2
    iget v2, v1, Lwlf;->d:F

    .line 67
    .line 68
    invoke-static {v2}, Ljava/lang/Float;->isNaN(F)Z

    .line 69
    .line 70
    .line 71
    move-result v2

    .line 72
    if-nez v2, :cond_5

    .line 73
    .line 74
    iget v1, v1, Lwlf;->d:F

    .line 75
    .line 76
    cmpl-float v1, v1, v3

    .line 77
    .line 78
    if-gez v1, :cond_5

    .line 79
    .line 80
    :cond_3
    add-int/lit8 v0, v0, 0x1

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_4
    const/4 v0, -0x1

    .line 84
    :cond_5
    return v0
.end method

.method public final g()Lni;
    .locals 3

    .line 1
    new-instance v0, Lni;

    .line 2
    .line 3
    iget v1, p0, Ljyx;->a:I

    .line 4
    .line 5
    iget v2, p0, Ljyx;->b:I

    .line 6
    .line 7
    iget-object p0, p0, Ljyx;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0}, Lni;-><init>(IILjava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method

.method public final h(Lni;)V
    .locals 1

    .line 1
    iget v0, p1, Lni;->a:I

    .line 2
    .line 3
    iput v0, p0, Ljyx;->a:I

    .line 4
    .line 5
    iget v0, p1, Lni;->b:I

    .line 6
    .line 7
    iput v0, p0, Ljyx;->b:I

    .line 8
    .line 9
    iget-object p1, p1, Lni;->c:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p1, p0, Ljyx;->c:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method
