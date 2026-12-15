.class public final Ldde;
.super Ljava/io/PushbackReader;
.source "PG"


# instance fields
.field private a:I

.field private b:I

.field private c:I


# direct methods
.method public constructor <init>(Ljava/io/Reader;)V
    .locals 1

    .line 1
    const/16 v0, 0x8

    .line 2
    .line 3
    invoke-direct {p0, p1, v0}, Ljava/io/PushbackReader;-><init>(Ljava/io/Reader;I)V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput p1, p0, Ldde;->a:I

    .line 8
    .line 9
    iput p1, p0, Ldde;->b:I

    .line 10
    .line 11
    iput p1, p0, Ldde;->c:I

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final read([CII)I
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    new-array v1, v1, [C

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    move/from16 v4, p2

    .line 10
    .line 11
    move v5, v2

    .line 12
    move v6, v3

    .line 13
    move v7, v6

    .line 14
    :goto_0
    if-eqz v5, :cond_19

    .line 15
    .line 16
    move/from16 v8, p3

    .line 17
    .line 18
    if-ge v6, v8, :cond_19

    .line 19
    .line 20
    invoke-super {v0, v1, v7, v2}, Ljava/io/PushbackReader;->read([CII)I

    .line 21
    .line 22
    .line 23
    move-result v5

    .line 24
    if-ne v5, v2, :cond_0

    .line 25
    .line 26
    move v5, v2

    .line 27
    goto :goto_1

    .line 28
    :cond_0
    move v5, v3

    .line 29
    :goto_1
    if-eqz v5, :cond_17

    .line 30
    .line 31
    aget-char v10, v1, v7

    .line 32
    .line 33
    iget v11, v0, Ldde;->a:I

    .line 34
    .line 35
    if-eqz v11, :cond_13

    .line 36
    .line 37
    const/4 v12, 0x2

    .line 38
    if-eq v11, v2, :cond_11

    .line 39
    .line 40
    const/16 v13, 0xa

    .line 41
    .line 42
    const/16 v14, 0x39

    .line 43
    .line 44
    const/16 v15, 0x30

    .line 45
    .line 46
    move/from16 v16, v2

    .line 47
    .line 48
    const/4 v2, 0x3

    .line 49
    const/4 v9, 0x4

    .line 50
    if-eq v11, v12, :cond_e

    .line 51
    .line 52
    const/16 v12, 0x3b

    .line 53
    .line 54
    if-eq v11, v2, :cond_6

    .line 55
    .line 56
    if-eq v11, v9, :cond_1

    .line 57
    .line 58
    iput v3, v0, Ldde;->a:I

    .line 59
    .line 60
    goto/16 :goto_3

    .line 61
    .line 62
    :cond_1
    if-lt v10, v15, :cond_3

    .line 63
    .line 64
    if-gt v10, v14, :cond_3

    .line 65
    .line 66
    iget v2, v0, Ldde;->b:I

    .line 67
    .line 68
    mul-int/2addr v2, v13

    .line 69
    invoke-static {v10, v13}, Ljava/lang/Character;->digit(CI)I

    .line 70
    .line 71
    .line 72
    move-result v11

    .line 73
    add-int/2addr v2, v11

    .line 74
    iput v2, v0, Ldde;->b:I

    .line 75
    .line 76
    iget v2, v0, Ldde;->c:I

    .line 77
    .line 78
    add-int/lit8 v2, v2, 0x1

    .line 79
    .line 80
    iput v2, v0, Ldde;->c:I

    .line 81
    .line 82
    const/4 v11, 0x5

    .line 83
    if-gt v2, v11, :cond_2

    .line 84
    .line 85
    iput v9, v0, Ldde;->a:I

    .line 86
    .line 87
    move v11, v9

    .line 88
    goto/16 :goto_6

    .line 89
    .line 90
    :cond_2
    iput v11, v0, Ldde;->a:I

    .line 91
    .line 92
    goto :goto_4

    .line 93
    :cond_3
    if-ne v10, v12, :cond_5

    .line 94
    .line 95
    iget v2, v0, Ldde;->b:I

    .line 96
    .line 97
    int-to-char v2, v2

    .line 98
    invoke-static {v2}, Lddg;->b(C)Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    if-eqz v2, :cond_4

    .line 103
    .line 104
    iput v3, v0, Ldde;->a:I

    .line 105
    .line 106
    iget v2, v0, Ldde;->b:I

    .line 107
    .line 108
    goto :goto_2

    .line 109
    :cond_4
    move v10, v12

    .line 110
    :cond_5
    const/4 v11, 0x5

    .line 111
    iput v11, v0, Ldde;->a:I

    .line 112
    .line 113
    goto :goto_4

    .line 114
    :cond_6
    if-lt v10, v15, :cond_7

    .line 115
    .line 116
    if-le v10, v14, :cond_9

    .line 117
    .line 118
    :cond_7
    const/16 v11, 0x61

    .line 119
    .line 120
    if-lt v10, v11, :cond_8

    .line 121
    .line 122
    const/16 v11, 0x66

    .line 123
    .line 124
    if-le v10, v11, :cond_9

    .line 125
    .line 126
    :cond_8
    const/16 v11, 0x41

    .line 127
    .line 128
    if-lt v10, v11, :cond_b

    .line 129
    .line 130
    const/16 v11, 0x46

    .line 131
    .line 132
    if-gt v10, v11, :cond_b

    .line 133
    .line 134
    :cond_9
    iget v11, v0, Ldde;->b:I

    .line 135
    .line 136
    shl-int/2addr v11, v9

    .line 137
    const/16 v12, 0x10

    .line 138
    .line 139
    invoke-static {v10, v12}, Ljava/lang/Character;->digit(CI)I

    .line 140
    .line 141
    .line 142
    move-result v12

    .line 143
    add-int/2addr v11, v12

    .line 144
    iput v11, v0, Ldde;->b:I

    .line 145
    .line 146
    iget v11, v0, Ldde;->c:I

    .line 147
    .line 148
    add-int/lit8 v11, v11, 0x1

    .line 149
    .line 150
    iput v11, v0, Ldde;->c:I

    .line 151
    .line 152
    if-gt v11, v9, :cond_a

    .line 153
    .line 154
    iput v2, v0, Ldde;->a:I

    .line 155
    .line 156
    goto :goto_5

    .line 157
    :cond_a
    const/4 v11, 0x5

    .line 158
    iput v11, v0, Ldde;->a:I

    .line 159
    .line 160
    goto :goto_4

    .line 161
    :cond_b
    if-ne v10, v12, :cond_d

    .line 162
    .line 163
    iget v2, v0, Ldde;->b:I

    .line 164
    .line 165
    int-to-char v2, v2

    .line 166
    invoke-static {v2}, Lddg;->b(C)Z

    .line 167
    .line 168
    .line 169
    move-result v2

    .line 170
    if-eqz v2, :cond_c

    .line 171
    .line 172
    iput v3, v0, Ldde;->a:I

    .line 173
    .line 174
    iget v2, v0, Ldde;->b:I

    .line 175
    .line 176
    :goto_2
    int-to-char v10, v2

    .line 177
    :goto_3
    move v11, v3

    .line 178
    goto :goto_6

    .line 179
    :cond_c
    move v10, v12

    .line 180
    :cond_d
    const/4 v11, 0x5

    .line 181
    iput v11, v0, Ldde;->a:I

    .line 182
    .line 183
    :goto_4
    move/from16 v9, v16

    .line 184
    .line 185
    goto :goto_8

    .line 186
    :cond_e
    const/16 v11, 0x78

    .line 187
    .line 188
    if-ne v10, v11, :cond_f

    .line 189
    .line 190
    iput v3, v0, Ldde;->b:I

    .line 191
    .line 192
    iput v3, v0, Ldde;->c:I

    .line 193
    .line 194
    iput v2, v0, Ldde;->a:I

    .line 195
    .line 196
    :goto_5
    move v11, v2

    .line 197
    :goto_6
    move/from16 v9, v16

    .line 198
    .line 199
    goto :goto_9

    .line 200
    :cond_f
    if-lt v10, v15, :cond_10

    .line 201
    .line 202
    if-gt v10, v14, :cond_10

    .line 203
    .line 204
    invoke-static {v10, v13}, Ljava/lang/Character;->digit(CI)I

    .line 205
    .line 206
    .line 207
    move-result v2

    .line 208
    iput v2, v0, Ldde;->b:I

    .line 209
    .line 210
    move/from16 v2, v16

    .line 211
    .line 212
    iput v2, v0, Ldde;->c:I

    .line 213
    .line 214
    iput v9, v0, Ldde;->a:I

    .line 215
    .line 216
    move v11, v9

    .line 217
    goto :goto_7

    .line 218
    :cond_10
    const/4 v11, 0x5

    .line 219
    iput v11, v0, Ldde;->a:I

    .line 220
    .line 221
    goto :goto_7

    .line 222
    :cond_11
    const/4 v11, 0x5

    .line 223
    const/16 v2, 0x23

    .line 224
    .line 225
    if-ne v10, v2, :cond_12

    .line 226
    .line 227
    iput v12, v0, Ldde;->a:I

    .line 228
    .line 229
    move v11, v12

    .line 230
    :goto_7
    const/4 v9, 0x1

    .line 231
    goto :goto_9

    .line 232
    :cond_12
    iput v11, v0, Ldde;->a:I

    .line 233
    .line 234
    const/4 v9, 0x1

    .line 235
    :goto_8
    const/4 v11, 0x5

    .line 236
    goto :goto_9

    .line 237
    :cond_13
    const/16 v2, 0x26

    .line 238
    .line 239
    const/4 v9, 0x1

    .line 240
    if-ne v10, v2, :cond_14

    .line 241
    .line 242
    iput v9, v0, Ldde;->a:I

    .line 243
    .line 244
    move v10, v2

    .line 245
    move v11, v9

    .line 246
    :cond_14
    :goto_9
    if-nez v11, :cond_16

    .line 247
    .line 248
    invoke-static {v10}, Lddg;->b(C)Z

    .line 249
    .line 250
    .line 251
    move-result v2

    .line 252
    if-ne v9, v2, :cond_15

    .line 253
    .line 254
    const/16 v10, 0x20

    .line 255
    .line 256
    :cond_15
    add-int/lit8 v2, v4, 0x1

    .line 257
    .line 258
    aput-char v10, p1, v4

    .line 259
    .line 260
    add-int/lit8 v6, v6, 0x1

    .line 261
    .line 262
    move v4, v2

    .line 263
    goto :goto_a

    .line 264
    :cond_16
    add-int/lit8 v7, v7, 0x1

    .line 265
    .line 266
    const/4 v2, 0x5

    .line 267
    if-ne v11, v2, :cond_18

    .line 268
    .line 269
    invoke-virtual {v0, v1, v3, v7}, Ldde;->unread([CII)V

    .line 270
    .line 271
    .line 272
    :goto_a
    move v7, v3

    .line 273
    goto :goto_b

    .line 274
    :cond_17
    move v9, v2

    .line 275
    const/4 v2, 0x5

    .line 276
    if-lez v7, :cond_18

    .line 277
    .line 278
    invoke-virtual {v0, v1, v3, v7}, Ldde;->unread([CII)V

    .line 279
    .line 280
    .line 281
    iput v2, v0, Ldde;->a:I

    .line 282
    .line 283
    move v7, v3

    .line 284
    move v5, v9

    .line 285
    :cond_18
    :goto_b
    move v2, v9

    .line 286
    goto/16 :goto_0

    .line 287
    .line 288
    :cond_19
    if-gtz v6, :cond_1a

    .line 289
    .line 290
    if-nez v5, :cond_1a

    .line 291
    .line 292
    const/4 v6, -0x1

    .line 293
    :cond_1a
    return v6
.end method
