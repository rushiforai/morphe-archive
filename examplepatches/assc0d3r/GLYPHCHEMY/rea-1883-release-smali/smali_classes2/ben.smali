.class public final Lben;
.super Lbed;
.source "PG"


# instance fields
.field a:Lbei;


# direct methods
.method public constructor <init>(Ljava/lang/String;)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-direct {v0}, Lbed;-><init>()V

    .line 6
    .line 7
    .line 8
    iput-object v1, v0, Lben;->g:Ljava/lang/String;

    .line 9
    .line 10
    iget-object v2, v0, Lben;->g:Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    const/4 v3, 0x1

    .line 17
    shr-int/2addr v2, v3

    .line 18
    new-array v2, v2, [D

    .line 19
    .line 20
    const/16 v4, 0x28

    .line 21
    .line 22
    invoke-virtual {v1, v4}, Ljava/lang/String;->indexOf(I)I

    .line 23
    .line 24
    .line 25
    move-result v4

    .line 26
    add-int/2addr v4, v3

    .line 27
    const/16 v5, 0x2c

    .line 28
    .line 29
    invoke-virtual {v1, v5, v4}, Ljava/lang/String;->indexOf(II)I

    .line 30
    .line 31
    .line 32
    move-result v6

    .line 33
    const/4 v7, 0x0

    .line 34
    move v8, v7

    .line 35
    :goto_0
    add-int/lit8 v9, v8, 0x1

    .line 36
    .line 37
    const/4 v10, -0x1

    .line 38
    if-eq v6, v10, :cond_0

    .line 39
    .line 40
    invoke-virtual {v1, v4, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    invoke-static {v4}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 49
    .line 50
    .line 51
    move-result-wide v10

    .line 52
    aput-wide v10, v2, v8

    .line 53
    .line 54
    add-int/lit8 v4, v6, 0x1

    .line 55
    .line 56
    invoke-virtual {v1, v5, v4}, Ljava/lang/String;->indexOf(II)I

    .line 57
    .line 58
    .line 59
    move-result v6

    .line 60
    move v8, v9

    .line 61
    goto :goto_0

    .line 62
    :cond_0
    const/16 v5, 0x29

    .line 63
    .line 64
    invoke-virtual {v1, v5, v4}, Ljava/lang/String;->indexOf(II)I

    .line 65
    .line 66
    .line 67
    move-result v5

    .line 68
    invoke-virtual {v1, v4, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    invoke-virtual {v1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    invoke-static {v1}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 77
    .line 78
    .line 79
    move-result-wide v4

    .line 80
    aput-wide v4, v2, v8

    .line 81
    .line 82
    invoke-static {v2, v9}, Ljava/util/Arrays;->copyOf([DI)[D

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    array-length v2, v1

    .line 87
    mul-int/lit8 v4, v2, 0x3

    .line 88
    .line 89
    add-int/lit8 v5, v2, -0x1

    .line 90
    .line 91
    add-int/lit8 v4, v4, -0x2

    .line 92
    .line 93
    const/4 v6, 0x2

    .line 94
    new-array v6, v6, [I

    .line 95
    .line 96
    aput v3, v6, v3

    .line 97
    .line 98
    aput v4, v6, v7

    .line 99
    .line 100
    sget-object v3, Ljava/lang/Double;->TYPE:Ljava/lang/Class;

    .line 101
    .line 102
    invoke-static {v3, v6}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;[I)Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    check-cast v3, [[D

    .line 107
    .line 108
    new-array v4, v4, [D

    .line 109
    .line 110
    move v6, v7

    .line 111
    :goto_1
    const-wide/high16 v8, 0x3ff0000000000000L    # 1.0

    .line 112
    .line 113
    if-ge v6, v2, :cond_2

    .line 114
    .line 115
    int-to-double v10, v5

    .line 116
    div-double v10, v8, v10

    .line 117
    .line 118
    aget-wide v12, v1, v6

    .line 119
    .line 120
    add-int v14, v6, v5

    .line 121
    .line 122
    aget-object v15, v3, v14

    .line 123
    .line 124
    aput-wide v12, v15, v7

    .line 125
    .line 126
    move v15, v7

    .line 127
    move-wide/from16 v16, v8

    .line 128
    .line 129
    int-to-double v7, v6

    .line 130
    mul-double/2addr v7, v10

    .line 131
    aput-wide v7, v4, v14

    .line 132
    .line 133
    if-lez v6, :cond_1

    .line 134
    .line 135
    shl-int/lit8 v9, v5, 0x1

    .line 136
    .line 137
    add-int/2addr v9, v6

    .line 138
    aget-object v14, v3, v9

    .line 139
    .line 140
    add-double v18, v12, v16

    .line 141
    .line 142
    aput-wide v18, v14, v15

    .line 143
    .line 144
    add-double v16, v7, v16

    .line 145
    .line 146
    aput-wide v16, v4, v9

    .line 147
    .line 148
    add-int/lit8 v9, v6, -0x1

    .line 149
    .line 150
    aget-object v14, v3, v9

    .line 151
    .line 152
    const-wide/high16 v16, -0x4010000000000000L    # -1.0

    .line 153
    .line 154
    add-double v12, v12, v16

    .line 155
    .line 156
    sub-double/2addr v12, v10

    .line 157
    aput-wide v12, v14, v15

    .line 158
    .line 159
    add-double v7, v7, v16

    .line 160
    .line 161
    sub-double/2addr v7, v10

    .line 162
    aput-wide v7, v4, v9

    .line 163
    .line 164
    :cond_1
    add-int/lit8 v6, v6, 0x1

    .line 165
    .line 166
    move v7, v15

    .line 167
    goto :goto_1

    .line 168
    :cond_2
    move-wide/from16 v16, v8

    .line 169
    .line 170
    new-instance v1, Lbei;

    .line 171
    .line 172
    invoke-direct {v1, v4, v3}, Lbei;-><init>([D[[D)V

    .line 173
    .line 174
    .line 175
    sget-object v2, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 176
    .line 177
    const-wide/16 v3, 0x0

    .line 178
    .line 179
    invoke-virtual {v1, v3, v4}, Lbei;->e(D)D

    .line 180
    .line 181
    .line 182
    move-result-wide v3

    .line 183
    new-instance v5, Ljava/lang/StringBuilder;

    .line 184
    .line 185
    const-string v6, " 0 "

    .line 186
    .line 187
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v5, v3, v4}, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;

    .line 191
    .line 192
    .line 193
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v3

    .line 197
    invoke-virtual {v2, v3}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    sget-object v2, Ljava/lang/System;->out:Ljava/io/PrintStream;

    .line 201
    .line 202
    move-wide/from16 v3, v16

    .line 203
    .line 204
    invoke-virtual {v1, v3, v4}, Lbei;->e(D)D

    .line 205
    .line 206
    .line 207
    move-result-wide v3

    .line 208
    new-instance v5, Ljava/lang/StringBuilder;

    .line 209
    .line 210
    const-string v6, " 1 "

    .line 211
    .line 212
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    invoke-virtual {v5, v3, v4}, Ljava/lang/StringBuilder;->append(D)Ljava/lang/StringBuilder;

    .line 216
    .line 217
    .line 218
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v3

    .line 222
    invoke-virtual {v2, v3}, Ljava/io/PrintStream;->println(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    iput-object v1, v0, Lben;->a:Lbei;

    .line 226
    .line 227
    return-void
.end method


# virtual methods
.method public final a(D)D
    .locals 0

    .line 1
    iget-object p0, p0, Lben;->a:Lbei;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lbei;->e(D)D

    .line 4
    .line 5
    .line 6
    move-result-wide p0

    .line 7
    return-wide p0
.end method

.method public final b(D)D
    .locals 0

    .line 1
    iget-object p0, p0, Lben;->a:Lbei;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lbei;->g(D)D

    .line 4
    .line 5
    .line 6
    move-result-wide p0

    .line 7
    return-wide p0
.end method
