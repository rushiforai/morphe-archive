.class public abstract Lbeg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/String;

.field public b:I

.field public c:Ljava/lang/String;

.field public d:I

.field public final e:Ljava/util/ArrayList;

.field private f:Lbee;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lbeg;->b:I

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    iput-object v1, p0, Lbeg;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput v0, p0, Lbeg;->d:I

    .line 11
    .line 12
    new-instance v0, Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lbeg;->e:Ljava/util/ArrayList;

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a(F)F
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v0, v0, Lbeg;->f:Lbee;

    .line 4
    .line 5
    iget-object v1, v0, Lbee;->g:Lbeb;

    .line 6
    .line 7
    move/from16 v2, p1

    .line 8
    .line 9
    float-to-double v2, v2

    .line 10
    const/4 v4, 0x2

    .line 11
    const/4 v5, 0x1

    .line 12
    const/4 v6, 0x0

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object v7, v0, Lbee;->h:[D

    .line 16
    .line 17
    invoke-virtual {v1, v2, v3, v7}, Lbeb;->a(D[D)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object v1, v0, Lbee;->h:[D

    .line 22
    .line 23
    iget-object v7, v0, Lbee;->e:[F

    .line 24
    .line 25
    aget v7, v7, v6

    .line 26
    .line 27
    float-to-double v7, v7

    .line 28
    aput-wide v7, v1, v6

    .line 29
    .line 30
    iget-object v7, v0, Lbee;->f:[F

    .line 31
    .line 32
    aget v7, v7, v6

    .line 33
    .line 34
    float-to-double v7, v7

    .line 35
    aput-wide v7, v1, v5

    .line 36
    .line 37
    iget-object v7, v0, Lbee;->b:[F

    .line 38
    .line 39
    aget v7, v7, v6

    .line 40
    .line 41
    float-to-double v7, v7

    .line 42
    aput-wide v7, v1, v4

    .line 43
    .line 44
    :goto_0
    iget-object v1, v0, Lbee;->h:[D

    .line 45
    .line 46
    aget-wide v6, v1, v6

    .line 47
    .line 48
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    aget-wide v8, v1, v5

    .line 52
    .line 53
    iget-object v1, v0, Lbee;->a:Lbej;

    .line 54
    .line 55
    const-wide/16 v10, 0x0

    .line 56
    .line 57
    cmpg-double v5, v2, v10

    .line 58
    .line 59
    const-wide/high16 v12, 0x4000000000000000L    # 2.0

    .line 60
    .line 61
    const-wide/high16 v14, 0x3ff0000000000000L    # 1.0

    .line 62
    .line 63
    if-gtz v5, :cond_1

    .line 64
    .line 65
    move/from16 p0, v4

    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_1
    cmpl-double v5, v2, v14

    .line 69
    .line 70
    if-ltz v5, :cond_2

    .line 71
    .line 72
    move/from16 p0, v4

    .line 73
    .line 74
    move-wide v10, v14

    .line 75
    goto :goto_1

    .line 76
    :cond_2
    iget-object v5, v1, Lbej;->b:[D

    .line 77
    .line 78
    invoke-static {v5, v2, v3}, Ljava/util/Arrays;->binarySearch([DD)I

    .line 79
    .line 80
    .line 81
    move-result v5

    .line 82
    if-gez v5, :cond_3

    .line 83
    .line 84
    neg-int v5, v5

    .line 85
    add-int/lit8 v5, v5, -0x1

    .line 86
    .line 87
    :cond_3
    iget-object v10, v1, Lbej;->a:[F

    .line 88
    .line 89
    aget v11, v10, v5

    .line 90
    .line 91
    add-int/lit8 v16, v5, -0x1

    .line 92
    .line 93
    aget v10, v10, v16

    .line 94
    .line 95
    sub-float/2addr v11, v10

    .line 96
    move/from16 p0, v4

    .line 97
    .line 98
    iget-object v4, v1, Lbej;->b:[D

    .line 99
    .line 100
    aget-wide v17, v4, v5

    .line 101
    .line 102
    aget-wide v19, v4, v16

    .line 103
    .line 104
    sub-double v17, v17, v19

    .line 105
    .line 106
    iget-object v4, v1, Lbej;->c:[D

    .line 107
    .line 108
    aget-wide v21, v4, v16

    .line 109
    .line 110
    float-to-double v4, v10

    .line 111
    float-to-double v10, v11

    .line 112
    div-double v10, v10, v17

    .line 113
    .line 114
    mul-double v16, v10, v19

    .line 115
    .line 116
    sub-double v23, v2, v19

    .line 117
    .line 118
    sub-double v4, v4, v16

    .line 119
    .line 120
    mul-double v4, v4, v23

    .line 121
    .line 122
    add-double v21, v21, v4

    .line 123
    .line 124
    mul-double/2addr v2, v2

    .line 125
    mul-double v19, v19, v19

    .line 126
    .line 127
    sub-double v2, v2, v19

    .line 128
    .line 129
    mul-double/2addr v10, v2

    .line 130
    div-double/2addr v10, v12

    .line 131
    add-double v10, v21, v10

    .line 132
    .line 133
    :goto_1
    add-double/2addr v10, v8

    .line 134
    iget v2, v1, Lbej;->f:I

    .line 135
    .line 136
    const-wide v3, 0x401921fb54442d18L    # 6.283185307179586

    .line 137
    .line 138
    .line 139
    .line 140
    .line 141
    const-wide/high16 v16, -0x4000000000000000L    # -2.0

    .line 142
    .line 143
    const-wide/high16 v18, 0x4010000000000000L    # 4.0

    .line 144
    .line 145
    packed-switch v2, :pswitch_data_0

    .line 146
    .line 147
    .line 148
    iget-wide v1, v1, Lbej;->g:D

    .line 149
    .line 150
    mul-double/2addr v10, v3

    .line 151
    invoke-static {v10, v11}, Ljava/lang/Math;->sin(D)D

    .line 152
    .line 153
    .line 154
    move-result-wide v1

    .line 155
    goto :goto_3

    .line 156
    :pswitch_0
    iget-object v1, v1, Lbej;->e:Lbei;

    .line 157
    .line 158
    rem-double/2addr v10, v14

    .line 159
    invoke-virtual {v1, v10, v11}, Lbei;->e(D)D

    .line 160
    .line 161
    .line 162
    move-result-wide v1

    .line 163
    goto :goto_3

    .line 164
    :pswitch_1
    mul-double v10, v10, v18

    .line 165
    .line 166
    rem-double v10, v10, v18

    .line 167
    .line 168
    add-double v10, v10, v16

    .line 169
    .line 170
    invoke-static {v10, v11}, Ljava/lang/Math;->abs(D)D

    .line 171
    .line 172
    .line 173
    move-result-wide v1

    .line 174
    sub-double v1, v14, v1

    .line 175
    .line 176
    mul-double/2addr v1, v1

    .line 177
    goto :goto_2

    .line 178
    :pswitch_2
    iget-wide v1, v1, Lbej;->g:D

    .line 179
    .line 180
    add-double/2addr v8, v10

    .line 181
    mul-double/2addr v8, v3

    .line 182
    invoke-static {v8, v9}, Ljava/lang/Math;->cos(D)D

    .line 183
    .line 184
    .line 185
    move-result-wide v1

    .line 186
    goto :goto_3

    .line 187
    :pswitch_3
    add-double/2addr v10, v10

    .line 188
    add-double/2addr v10, v14

    .line 189
    rem-double/2addr v10, v12

    .line 190
    sub-double v1, v14, v10

    .line 191
    .line 192
    goto :goto_3

    .line 193
    :pswitch_4
    add-double/2addr v10, v10

    .line 194
    add-double/2addr v10, v14

    .line 195
    rem-double/2addr v10, v12

    .line 196
    const-wide/high16 v1, -0x4010000000000000L    # -1.0

    .line 197
    .line 198
    add-double/2addr v1, v10

    .line 199
    goto :goto_3

    .line 200
    :pswitch_5
    mul-double v10, v10, v18

    .line 201
    .line 202
    add-double/2addr v10, v14

    .line 203
    rem-double v10, v10, v18

    .line 204
    .line 205
    add-double v10, v10, v16

    .line 206
    .line 207
    invoke-static {v10, v11}, Ljava/lang/Math;->abs(D)D

    .line 208
    .line 209
    .line 210
    move-result-wide v1

    .line 211
    :goto_2
    sub-double v1, v14, v1

    .line 212
    .line 213
    goto :goto_3

    .line 214
    :pswitch_6
    const-wide/high16 v1, 0x3fe0000000000000L    # 0.5

    .line 215
    .line 216
    rem-double/2addr v10, v14

    .line 217
    sub-double/2addr v1, v10

    .line 218
    invoke-static {v1, v2}, Ljava/lang/Math;->signum(D)D

    .line 219
    .line 220
    .line 221
    move-result-wide v1

    .line 222
    :goto_3
    iget-object v0, v0, Lbee;->h:[D

    .line 223
    .line 224
    aget-wide v3, v0, p0

    .line 225
    .line 226
    mul-double/2addr v1, v3

    .line 227
    add-double/2addr v6, v1

    .line 228
    double-to-float v0, v6

    .line 229
    return v0

    .line 230
    nop

    .line 231
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public b(Ljava/lang/Object;)V
    .locals 0

    .line 1
    return-void
.end method

.method public abstract c(Landroid/view/View;F)V
.end method

.method public final d()V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lbeg;->e:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-virtual {v1}, Ljava/util/ArrayList;->size()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_9

    .line 10
    .line 11
    iget-object v2, v0, Lbeg;->e:Ljava/util/ArrayList;

    .line 12
    .line 13
    new-instance v3, Lix;

    .line 14
    .line 15
    const/4 v4, 0x3

    .line 16
    invoke-direct {v3, v4}, Lix;-><init>(I)V

    .line 17
    .line 18
    .line 19
    invoke-static {v2, v3}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 20
    .line 21
    .line 22
    new-array v2, v1, [D

    .line 23
    .line 24
    const/4 v3, 0x2

    .line 25
    new-array v5, v3, [I

    .line 26
    .line 27
    const/4 v6, 0x1

    .line 28
    aput v4, v5, v6

    .line 29
    .line 30
    const/4 v7, 0x0

    .line 31
    aput v1, v5, v7

    .line 32
    .line 33
    sget-object v8, Ljava/lang/Double;->TYPE:Ljava/lang/Class;

    .line 34
    .line 35
    invoke-static {v8, v5}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    check-cast v5, [[D

    .line 40
    .line 41
    new-instance v8, Lbee;

    .line 42
    .line 43
    iget v9, v0, Lbeg;->b:I

    .line 44
    .line 45
    iget-object v10, v0, Lbeg;->c:Ljava/lang/String;

    .line 46
    .line 47
    invoke-direct {v8, v9, v10, v1}, Lbee;-><init>(ILjava/lang/String;I)V

    .line 48
    .line 49
    .line 50
    iput-object v8, v0, Lbeg;->f:Lbee;

    .line 51
    .line 52
    iget-object v1, v0, Lbeg;->e:Ljava/util/ArrayList;

    .line 53
    .line 54
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 55
    .line 56
    .line 57
    move-result v8

    .line 58
    move v9, v7

    .line 59
    move v10, v9

    .line 60
    :goto_0
    if-ge v9, v8, :cond_0

    .line 61
    .line 62
    invoke-interface {v1, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v11

    .line 66
    check-cast v11, Lbef;

    .line 67
    .line 68
    iget v12, v11, Lbef;->d:F

    .line 69
    .line 70
    float-to-double v13, v12

    .line 71
    const-wide v15, 0x3f847ae147ae147bL    # 0.01

    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    mul-double/2addr v13, v15

    .line 77
    aput-wide v13, v2, v10

    .line 78
    .line 79
    aget-object v13, v5, v10

    .line 80
    .line 81
    iget v14, v11, Lbef;->b:F

    .line 82
    .line 83
    move v15, v4

    .line 84
    move-object/from16 v16, v5

    .line 85
    .line 86
    float-to-double v4, v14

    .line 87
    aput-wide v4, v13, v7

    .line 88
    .line 89
    iget v4, v11, Lbef;->c:F

    .line 90
    .line 91
    move v5, v7

    .line 92
    move/from16 v17, v8

    .line 93
    .line 94
    float-to-double v7, v4

    .line 95
    aput-wide v7, v13, v6

    .line 96
    .line 97
    iget v7, v11, Lbef;->e:F

    .line 98
    .line 99
    move/from16 v18, v5

    .line 100
    .line 101
    move v8, v6

    .line 102
    float-to-double v5, v7

    .line 103
    aput-wide v5, v13, v3

    .line 104
    .line 105
    iget-object v5, v0, Lbeg;->f:Lbee;

    .line 106
    .line 107
    iget v6, v11, Lbef;->a:I

    .line 108
    .line 109
    iget-object v11, v5, Lbee;->c:[D

    .line 110
    .line 111
    move/from16 v19, v8

    .line 112
    .line 113
    move v13, v9

    .line 114
    int-to-double v8, v6

    .line 115
    const-wide/high16 v20, 0x4059000000000000L    # 100.0

    .line 116
    .line 117
    div-double v8, v8, v20

    .line 118
    .line 119
    aput-wide v8, v11, v10

    .line 120
    .line 121
    iget-object v6, v5, Lbee;->d:[F

    .line 122
    .line 123
    aput v12, v6, v10

    .line 124
    .line 125
    iget-object v6, v5, Lbee;->e:[F

    .line 126
    .line 127
    aput v4, v6, v10

    .line 128
    .line 129
    iget-object v4, v5, Lbee;->f:[F

    .line 130
    .line 131
    aput v7, v4, v10

    .line 132
    .line 133
    iget-object v4, v5, Lbee;->b:[F

    .line 134
    .line 135
    aput v14, v4, v10

    .line 136
    .line 137
    add-int/lit8 v9, v13, 0x1

    .line 138
    .line 139
    add-int/lit8 v10, v10, 0x1

    .line 140
    .line 141
    move v4, v15

    .line 142
    move-object/from16 v5, v16

    .line 143
    .line 144
    move/from16 v8, v17

    .line 145
    .line 146
    move/from16 v7, v18

    .line 147
    .line 148
    move/from16 v6, v19

    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_0
    move v15, v4

    .line 152
    move-object/from16 v16, v5

    .line 153
    .line 154
    move/from16 v19, v6

    .line 155
    .line 156
    move/from16 v18, v7

    .line 157
    .line 158
    iget-object v0, v0, Lbeg;->f:Lbee;

    .line 159
    .line 160
    iget-object v1, v0, Lbee;->c:[D

    .line 161
    .line 162
    array-length v4, v1

    .line 163
    new-array v5, v3, [I

    .line 164
    .line 165
    aput v15, v5, v19

    .line 166
    .line 167
    aput v4, v5, v18

    .line 168
    .line 169
    sget-object v4, Ljava/lang/Double;->TYPE:Ljava/lang/Class;

    .line 170
    .line 171
    invoke-static {v4, v5}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v4

    .line 175
    check-cast v4, [[D

    .line 176
    .line 177
    iget-object v5, v0, Lbee;->b:[F

    .line 178
    .line 179
    array-length v5, v5

    .line 180
    add-int/2addr v5, v3

    .line 181
    new-array v6, v5, [D

    .line 182
    .line 183
    iput-object v6, v0, Lbee;->h:[D

    .line 184
    .line 185
    new-array v5, v5, [D

    .line 186
    .line 187
    aget-wide v5, v1, v18

    .line 188
    .line 189
    const-wide/16 v7, 0x0

    .line 190
    .line 191
    cmpl-double v1, v5, v7

    .line 192
    .line 193
    if-lez v1, :cond_1

    .line 194
    .line 195
    iget-object v1, v0, Lbee;->a:Lbej;

    .line 196
    .line 197
    iget-object v5, v0, Lbee;->d:[F

    .line 198
    .line 199
    aget v5, v5, v18

    .line 200
    .line 201
    invoke-virtual {v1, v7, v8, v5}, Lbej;->a(DF)V

    .line 202
    .line 203
    .line 204
    :cond_1
    iget-object v1, v0, Lbee;->c:[D

    .line 205
    .line 206
    array-length v5, v1

    .line 207
    add-int/lit8 v5, v5, -0x1

    .line 208
    .line 209
    aget-wide v9, v1, v5

    .line 210
    .line 211
    const-wide/high16 v11, 0x3ff0000000000000L    # 1.0

    .line 212
    .line 213
    cmpg-double v1, v9, v11

    .line 214
    .line 215
    if-gez v1, :cond_2

    .line 216
    .line 217
    iget-object v1, v0, Lbee;->a:Lbej;

    .line 218
    .line 219
    iget-object v6, v0, Lbee;->d:[F

    .line 220
    .line 221
    aget v5, v6, v5

    .line 222
    .line 223
    invoke-virtual {v1, v11, v12, v5}, Lbej;->a(DF)V

    .line 224
    .line 225
    .line 226
    :cond_2
    move/from16 v1, v18

    .line 227
    .line 228
    :goto_1
    array-length v5, v4

    .line 229
    if-ge v1, v5, :cond_3

    .line 230
    .line 231
    aget-object v5, v4, v1

    .line 232
    .line 233
    iget-object v6, v0, Lbee;->e:[F

    .line 234
    .line 235
    aget v6, v6, v1

    .line 236
    .line 237
    float-to-double v9, v6

    .line 238
    aput-wide v9, v5, v18

    .line 239
    .line 240
    iget-object v6, v0, Lbee;->f:[F

    .line 241
    .line 242
    aget v6, v6, v1

    .line 243
    .line 244
    float-to-double v9, v6

    .line 245
    aput-wide v9, v5, v19

    .line 246
    .line 247
    iget-object v6, v0, Lbee;->b:[F

    .line 248
    .line 249
    aget v6, v6, v1

    .line 250
    .line 251
    float-to-double v9, v6

    .line 252
    aput-wide v9, v5, v3

    .line 253
    .line 254
    iget-object v5, v0, Lbee;->a:Lbej;

    .line 255
    .line 256
    iget-object v6, v0, Lbee;->c:[D

    .line 257
    .line 258
    aget-wide v9, v6, v1

    .line 259
    .line 260
    iget-object v6, v0, Lbee;->d:[F

    .line 261
    .line 262
    aget v6, v6, v1

    .line 263
    .line 264
    invoke-virtual {v5, v9, v10, v6}, Lbej;->a(DF)V

    .line 265
    .line 266
    .line 267
    add-int/lit8 v1, v1, 0x1

    .line 268
    .line 269
    goto :goto_1

    .line 270
    :cond_3
    iget-object v1, v0, Lbee;->a:Lbej;

    .line 271
    .line 272
    move-wide v5, v7

    .line 273
    move/from16 v3, v18

    .line 274
    .line 275
    :goto_2
    iget-object v9, v1, Lbej;->a:[F

    .line 276
    .line 277
    array-length v10, v9

    .line 278
    if-ge v3, v10, :cond_4

    .line 279
    .line 280
    aget v9, v9, v3

    .line 281
    .line 282
    float-to-double v9, v9

    .line 283
    add-double/2addr v5, v9

    .line 284
    add-int/lit8 v3, v3, 0x1

    .line 285
    .line 286
    goto :goto_2

    .line 287
    :cond_4
    move-wide v9, v7

    .line 288
    move/from16 v3, v19

    .line 289
    .line 290
    :goto_3
    iget-object v11, v1, Lbej;->a:[F

    .line 291
    .line 292
    array-length v12, v11

    .line 293
    const/high16 v13, 0x40000000    # 2.0f

    .line 294
    .line 295
    if-ge v3, v12, :cond_5

    .line 296
    .line 297
    add-int/lit8 v12, v3, -0x1

    .line 298
    .line 299
    aget v14, v11, v12

    .line 300
    .line 301
    aget v11, v11, v3

    .line 302
    .line 303
    add-float/2addr v14, v11

    .line 304
    div-float/2addr v14, v13

    .line 305
    iget-object v11, v1, Lbej;->b:[D

    .line 306
    .line 307
    aget-wide v20, v11, v3

    .line 308
    .line 309
    aget-wide v12, v11, v12

    .line 310
    .line 311
    sub-double v20, v20, v12

    .line 312
    .line 313
    float-to-double v11, v14

    .line 314
    mul-double v20, v20, v11

    .line 315
    .line 316
    add-double v9, v9, v20

    .line 317
    .line 318
    add-int/lit8 v3, v3, 0x1

    .line 319
    .line 320
    goto :goto_3

    .line 321
    :cond_5
    move/from16 v3, v18

    .line 322
    .line 323
    :goto_4
    iget-object v11, v1, Lbej;->a:[F

    .line 324
    .line 325
    array-length v12, v11

    .line 326
    if-ge v3, v12, :cond_6

    .line 327
    .line 328
    aget v12, v11, v3

    .line 329
    .line 330
    div-double v14, v5, v9

    .line 331
    .line 332
    double-to-float v14, v14

    .line 333
    mul-float/2addr v12, v14

    .line 334
    aput v12, v11, v3

    .line 335
    .line 336
    add-int/lit8 v3, v3, 0x1

    .line 337
    .line 338
    goto :goto_4

    .line 339
    :cond_6
    iget-object v3, v1, Lbej;->c:[D

    .line 340
    .line 341
    aput-wide v7, v3, v18

    .line 342
    .line 343
    move/from16 v3, v19

    .line 344
    .line 345
    :goto_5
    iget-object v5, v1, Lbej;->a:[F

    .line 346
    .line 347
    array-length v6, v5

    .line 348
    if-ge v3, v6, :cond_7

    .line 349
    .line 350
    add-int/lit8 v6, v3, -0x1

    .line 351
    .line 352
    aget v7, v5, v6

    .line 353
    .line 354
    aget v5, v5, v3

    .line 355
    .line 356
    add-float/2addr v7, v5

    .line 357
    div-float/2addr v7, v13

    .line 358
    iget-object v5, v1, Lbej;->b:[D

    .line 359
    .line 360
    aget-wide v8, v5, v3

    .line 361
    .line 362
    aget-wide v10, v5, v6

    .line 363
    .line 364
    sub-double/2addr v8, v10

    .line 365
    iget-object v5, v1, Lbej;->c:[D

    .line 366
    .line 367
    aget-wide v10, v5, v6

    .line 368
    .line 369
    float-to-double v6, v7

    .line 370
    mul-double/2addr v8, v6

    .line 371
    add-double/2addr v10, v8

    .line 372
    aput-wide v10, v5, v3

    .line 373
    .line 374
    add-int/lit8 v3, v3, 0x1

    .line 375
    .line 376
    goto :goto_5

    .line 377
    :cond_7
    iget-object v1, v0, Lbee;->c:[D

    .line 378
    .line 379
    array-length v3, v1

    .line 380
    move/from16 v8, v19

    .line 381
    .line 382
    move/from16 v5, v18

    .line 383
    .line 384
    if-le v3, v8, :cond_8

    .line 385
    .line 386
    invoke-static {v5, v1, v4}, Lbeb;->f(I[D[[D)Lbeb;

    .line 387
    .line 388
    .line 389
    move-result-object v1

    .line 390
    iput-object v1, v0, Lbee;->g:Lbeb;

    .line 391
    .line 392
    goto :goto_6

    .line 393
    :cond_8
    const/4 v1, 0x0

    .line 394
    iput-object v1, v0, Lbee;->g:Lbeb;

    .line 395
    .line 396
    :goto_6
    move-object/from16 v0, v16

    .line 397
    .line 398
    invoke-static {v5, v2, v0}, Lbeb;->f(I[D[[D)Lbeb;

    .line 399
    .line 400
    .line 401
    :cond_9
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 8

    .line 1
    iget-object v0, p0, Lbeg;->a:Ljava/lang/String;

    .line 2
    .line 3
    new-instance v1, Ljava/text/DecimalFormat;

    .line 4
    .line 5
    const-string v2, "##.##"

    .line 6
    .line 7
    invoke-direct {v1, v2}, Ljava/text/DecimalFormat;-><init>(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Lbeg;->e:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v3, 0x0

    .line 17
    :goto_0
    if-ge v3, v2, :cond_0

    .line 18
    .line 19
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    check-cast v4, Lbef;

    .line 24
    .line 25
    iget v5, v4, Lbef;->a:I

    .line 26
    .line 27
    iget v4, v4, Lbef;->b:F

    .line 28
    .line 29
    float-to-double v6, v4

    .line 30
    invoke-virtual {v1, v6, v7}, Ljava/text/DecimalFormat;->format(D)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    new-instance v6, Ljava/lang/StringBuilder;

    .line 35
    .line 36
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    const/16 v0, 0x5b

    .line 43
    .line 44
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 45
    .line 46
    .line 47
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    const-string v0, " , "

    .line 51
    .line 52
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    const-string v0, "] "

    .line 59
    .line 60
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    add-int/lit8 v3, v3, 0x1

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_0
    return-object v0
.end method
