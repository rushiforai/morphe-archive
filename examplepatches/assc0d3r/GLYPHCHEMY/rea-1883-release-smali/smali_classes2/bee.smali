.class final Lbee;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field a:Lbej;

.field b:[F

.field c:[D

.field d:[F

.field e:[F

.field f:[F

.field g:Lbeb;

.field h:[D


# direct methods
.method public constructor <init>(ILjava/lang/String;I)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v3, Lbej;

    .line 11
    .line 12
    invoke-direct {v3}, Lbej;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object v3, v0, Lbee;->a:Lbej;

    .line 16
    .line 17
    move/from16 v4, p1

    .line 18
    .line 19
    iput v4, v3, Lbej;->f:I

    .line 20
    .line 21
    iput-object v1, v3, Lbej;->d:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v4, v3, Lbej;->d:Ljava/lang/String;

    .line 24
    .line 25
    if-eqz v4, :cond_3

    .line 26
    .line 27
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 28
    .line 29
    .line 30
    move-result v4

    .line 31
    const/4 v5, 0x1

    .line 32
    shr-int/2addr v4, v5

    .line 33
    new-array v4, v4, [D

    .line 34
    .line 35
    const/16 v6, 0x28

    .line 36
    .line 37
    invoke-virtual {v1, v6}, Ljava/lang/String;->indexOf(I)I

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    add-int/2addr v6, v5

    .line 42
    const/16 v7, 0x2c

    .line 43
    .line 44
    invoke-virtual {v1, v7, v6}, Ljava/lang/String;->indexOf(II)I

    .line 45
    .line 46
    .line 47
    move-result v8

    .line 48
    const/4 v9, 0x0

    .line 49
    move v10, v9

    .line 50
    :goto_0
    add-int/lit8 v11, v10, 0x1

    .line 51
    .line 52
    const/4 v12, -0x1

    .line 53
    if-eq v8, v12, :cond_0

    .line 54
    .line 55
    invoke-virtual {v1, v6, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v6

    .line 59
    invoke-virtual {v6}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v6

    .line 63
    invoke-static {v6}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 64
    .line 65
    .line 66
    move-result-wide v12

    .line 67
    aput-wide v12, v4, v10

    .line 68
    .line 69
    add-int/lit8 v6, v8, 0x1

    .line 70
    .line 71
    invoke-virtual {v1, v7, v6}, Ljava/lang/String;->indexOf(II)I

    .line 72
    .line 73
    .line 74
    move-result v8

    .line 75
    move v10, v11

    .line 76
    goto :goto_0

    .line 77
    :cond_0
    const/16 v7, 0x29

    .line 78
    .line 79
    invoke-virtual {v1, v7, v6}, Ljava/lang/String;->indexOf(II)I

    .line 80
    .line 81
    .line 82
    move-result v7

    .line 83
    invoke-virtual {v1, v6, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v1

    .line 91
    invoke-static {v1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 92
    .line 93
    .line 94
    move-result-wide v6

    .line 95
    aput-wide v6, v4, v10

    .line 96
    .line 97
    invoke-static {v4, v11}, Ljava/util/Arrays;->copyOf([DI)[D

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    array-length v4, v1

    .line 102
    mul-int/lit8 v6, v4, 0x3

    .line 103
    .line 104
    add-int/lit8 v7, v4, -0x1

    .line 105
    .line 106
    add-int/lit8 v6, v6, -0x2

    .line 107
    .line 108
    const/4 v8, 0x2

    .line 109
    new-array v8, v8, [I

    .line 110
    .line 111
    aput v5, v8, v5

    .line 112
    .line 113
    aput v6, v8, v9

    .line 114
    .line 115
    sget-object v5, Ljava/lang/Double;->TYPE:Ljava/lang/Class;

    .line 116
    .line 117
    invoke-static {v5, v8}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v5

    .line 121
    check-cast v5, [[D

    .line 122
    .line 123
    new-array v6, v6, [D

    .line 124
    .line 125
    move v8, v9

    .line 126
    :goto_1
    if-ge v8, v4, :cond_2

    .line 127
    .line 128
    int-to-double v10, v7

    .line 129
    aget-wide v12, v1, v8

    .line 130
    .line 131
    add-int v14, v8, v7

    .line 132
    .line 133
    aget-object v15, v5, v14

    .line 134
    .line 135
    aput-wide v12, v15, v9

    .line 136
    .line 137
    move/from16 p1, v9

    .line 138
    .line 139
    move-wide/from16 v16, v10

    .line 140
    .line 141
    int-to-double v9, v8

    .line 142
    const-wide/high16 v18, 0x3ff0000000000000L    # 1.0

    .line 143
    .line 144
    div-double v15, v18, v16

    .line 145
    .line 146
    mul-double/2addr v9, v15

    .line 147
    aput-wide v9, v6, v14

    .line 148
    .line 149
    if-lez v8, :cond_1

    .line 150
    .line 151
    shl-int/lit8 v11, v7, 0x1

    .line 152
    .line 153
    add-int/2addr v11, v8

    .line 154
    aget-object v14, v5, v11

    .line 155
    .line 156
    add-double v20, v12, v18

    .line 157
    .line 158
    aput-wide v20, v14, p1

    .line 159
    .line 160
    add-double v18, v9, v18

    .line 161
    .line 162
    aput-wide v18, v6, v11

    .line 163
    .line 164
    add-int/lit8 v11, v8, -0x1

    .line 165
    .line 166
    aget-object v14, v5, v11

    .line 167
    .line 168
    const-wide/high16 v17, -0x4010000000000000L    # -1.0

    .line 169
    .line 170
    add-double v12, v12, v17

    .line 171
    .line 172
    sub-double/2addr v12, v15

    .line 173
    aput-wide v12, v14, p1

    .line 174
    .line 175
    add-double v9, v9, v17

    .line 176
    .line 177
    sub-double/2addr v9, v15

    .line 178
    aput-wide v9, v6, v11

    .line 179
    .line 180
    :cond_1
    add-int/lit8 v8, v8, 0x1

    .line 181
    .line 182
    move/from16 v9, p1

    .line 183
    .line 184
    goto :goto_1

    .line 185
    :cond_2
    new-instance v1, Lbei;

    .line 186
    .line 187
    invoke-direct {v1, v6, v5}, Lbei;-><init>([D[[D)V

    .line 188
    .line 189
    .line 190
    iput-object v1, v3, Lbej;->e:Lbei;

    .line 191
    .line 192
    :cond_3
    new-array v1, v2, [F

    .line 193
    .line 194
    iput-object v1, v0, Lbee;->b:[F

    .line 195
    .line 196
    new-array v1, v2, [D

    .line 197
    .line 198
    iput-object v1, v0, Lbee;->c:[D

    .line 199
    .line 200
    new-array v1, v2, [F

    .line 201
    .line 202
    iput-object v1, v0, Lbee;->d:[F

    .line 203
    .line 204
    new-array v1, v2, [F

    .line 205
    .line 206
    iput-object v1, v0, Lbee;->e:[F

    .line 207
    .line 208
    new-array v1, v2, [F

    .line 209
    .line 210
    iput-object v1, v0, Lbee;->f:[F

    .line 211
    .line 212
    new-array v0, v2, [F

    .line 213
    .line 214
    return-void
.end method
