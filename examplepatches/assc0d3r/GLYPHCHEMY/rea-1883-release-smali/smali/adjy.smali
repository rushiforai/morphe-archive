.class public final Ladjy;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field d:I

.field e:I

.field final synthetic f:[Ladhd;

.field final synthetic g:Lacxh;

.field final synthetic h:Lacxx;

.field final synthetic i:Ladhe;

.field private synthetic j:Ljava/lang/Object;


# direct methods
.method public constructor <init>([Ladhd;Lacxh;Lacxx;Ladhe;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ladjy;->f:[Ladhd;

    .line 2
    .line 3
    iput-object p2, p0, Ladjy;->g:Lacxh;

    .line 4
    .line 5
    iput-object p3, p0, Ladjy;->h:Lacxx;

    .line 6
    .line 7
    iput-object p4, p0, Ladjy;->i:Ladhe;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p5}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Ladjy;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ladjy;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    sget-object v1, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v2, v0, Ladjy;->e:I

    .line 6
    .line 7
    const/4 v3, 0x3

    .line 8
    const/4 v4, 0x2

    .line 9
    const/4 v5, 0x0

    .line 10
    const/4 v6, 0x1

    .line 11
    const/4 v7, 0x0

    .line 12
    if-eqz v2, :cond_1

    .line 13
    .line 14
    if-eq v2, v6, :cond_0

    .line 15
    .line 16
    iget v8, v0, Ladjy;->d:I

    .line 17
    .line 18
    iget v2, v0, Ladjy;->c:I

    .line 19
    .line 20
    iget-object v9, v0, Ladjy;->b:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v10, v0, Ladjy;->a:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v11, v0, Ladjy;->j:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v11, [Ljava/lang/Object;

    .line 27
    .line 28
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    iget v2, v0, Ladjy;->d:I

    .line 33
    .line 34
    iget v8, v0, Ladjy;->c:I

    .line 35
    .line 36
    iget-object v9, v0, Ladjy;->b:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v10, v0, Ladjy;->a:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object v11, v0, Ladjy;->j:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v11, [Ljava/lang/Object;

    .line 43
    .line 44
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    move-object/from16 v12, p1

    .line 48
    .line 49
    check-cast v12, Ladgj;

    .line 50
    .line 51
    iget-object v12, v12, Ladgj;->b:Ljava/lang/Object;

    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    iget-object v2, v0, Ladjy;->j:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v2, Ladci;

    .line 60
    .line 61
    iget-object v9, v0, Ladjy;->f:[Ladhd;

    .line 62
    .line 63
    array-length v14, v9

    .line 64
    if-eqz v14, :cond_9

    .line 65
    .line 66
    new-array v15, v14, [Ljava/lang/Object;

    .line 67
    .line 68
    sget-object v8, Ladke;->b:Ladme;

    .line 69
    .line 70
    invoke-static {v15, v7, v14, v8}, Ljava/util/Arrays;->fill([Ljava/lang/Object;IILjava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    const/4 v8, 0x6

    .line 74
    invoke-static {v14, v7, v5, v8}, Lacyz;->x(IILacxs;I)Ladgf;

    .line 75
    .line 76
    .line 77
    move-result-object v12

    .line 78
    new-instance v11, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 79
    .line 80
    invoke-direct {v11, v14}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 81
    .line 82
    .line 83
    move v10, v7

    .line 84
    :goto_0
    if-ge v10, v14, :cond_2

    .line 85
    .line 86
    new-instance v8, Ladjx;

    .line 87
    .line 88
    const/4 v13, 0x0

    .line 89
    invoke-direct/range {v8 .. v13}, Ladjx;-><init>([Ladhd;ILjava/util/concurrent/atomic/AtomicInteger;Ladgf;Lacvx;)V

    .line 90
    .line 91
    .line 92
    invoke-static {v2, v5, v7, v8, v3}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 93
    .line 94
    .line 95
    add-int/lit8 v10, v10, 0x1

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_2
    new-array v9, v14, [B

    .line 99
    .line 100
    move v8, v7

    .line 101
    move-object v10, v12

    .line 102
    move v2, v14

    .line 103
    move-object v11, v15

    .line 104
    :goto_1
    add-int/2addr v8, v6

    .line 105
    iput-object v11, v0, Ladjy;->j:Ljava/lang/Object;

    .line 106
    .line 107
    iput-object v10, v0, Ladjy;->a:Ljava/lang/Object;

    .line 108
    .line 109
    iput-object v9, v0, Ladjy;->b:Ljava/lang/Object;

    .line 110
    .line 111
    iput v2, v0, Ladjy;->c:I

    .line 112
    .line 113
    int-to-byte v8, v8

    .line 114
    iput v8, v0, Ladjy;->d:I

    .line 115
    .line 116
    iput v6, v0, Ladjy;->e:I

    .line 117
    .line 118
    invoke-interface {v10, v0}, Ladgf;->e(Lacvx;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v12

    .line 122
    if-eq v12, v1, :cond_a

    .line 123
    .line 124
    move/from16 v17, v8

    .line 125
    .line 126
    move v8, v2

    .line 127
    move/from16 v2, v17

    .line 128
    .line 129
    :goto_2
    instance-of v13, v12, Ladgi;

    .line 130
    .line 131
    if-ne v6, v13, :cond_3

    .line 132
    .line 133
    move-object v12, v5

    .line 134
    :cond_3
    check-cast v12, Lacur;

    .line 135
    .line 136
    if-eqz v12, :cond_9

    .line 137
    .line 138
    :goto_3
    iget v13, v12, Lacur;->a:I

    .line 139
    .line 140
    aget-object v14, v11, v13

    .line 141
    .line 142
    iget-object v12, v12, Lacur;->b:Ljava/lang/Object;

    .line 143
    .line 144
    aput-object v12, v11, v13

    .line 145
    .line 146
    sget-object v12, Ladke;->b:Ladme;

    .line 147
    .line 148
    if-ne v14, v12, :cond_4

    .line 149
    .line 150
    add-int/lit8 v8, v8, -0x1

    .line 151
    .line 152
    :cond_4
    move-object v12, v9

    .line 153
    check-cast v12, [B

    .line 154
    .line 155
    aget-byte v14, v12, v13

    .line 156
    .line 157
    if-eq v14, v2, :cond_6

    .line 158
    .line 159
    int-to-byte v14, v2

    .line 160
    aput-byte v14, v12, v13

    .line 161
    .line 162
    invoke-interface {v10}, Ladgf;->i()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v12

    .line 166
    instance-of v13, v12, Ladgi;

    .line 167
    .line 168
    if-ne v6, v13, :cond_5

    .line 169
    .line 170
    move-object v12, v5

    .line 171
    :cond_5
    check-cast v12, Lacur;

    .line 172
    .line 173
    if-eqz v12, :cond_6

    .line 174
    .line 175
    goto :goto_3

    .line 176
    :cond_6
    if-nez v8, :cond_8

    .line 177
    .line 178
    iget-object v12, v0, Ladjy;->g:Lacxh;

    .line 179
    .line 180
    invoke-interface {v12}, Lacxh;->a()Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v12

    .line 184
    check-cast v12, [Ljava/lang/Object;

    .line 185
    .line 186
    if-nez v12, :cond_7

    .line 187
    .line 188
    iget-object v12, v0, Ladjy;->h:Lacxx;

    .line 189
    .line 190
    iget-object v13, v0, Ladjy;->i:Ladhe;

    .line 191
    .line 192
    iput-object v11, v0, Ladjy;->j:Ljava/lang/Object;

    .line 193
    .line 194
    iput-object v10, v0, Ladjy;->a:Ljava/lang/Object;

    .line 195
    .line 196
    iput-object v9, v0, Ladjy;->b:Ljava/lang/Object;

    .line 197
    .line 198
    iput v7, v0, Ladjy;->c:I

    .line 199
    .line 200
    iput v2, v0, Ladjy;->d:I

    .line 201
    .line 202
    iput v4, v0, Ladjy;->e:I

    .line 203
    .line 204
    invoke-interface {v12, v13, v11, v0}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object v12

    .line 208
    if-ne v12, v1, :cond_8

    .line 209
    .line 210
    goto :goto_4

    .line 211
    :cond_7
    const/4 v15, 0x0

    .line 212
    const/16 v16, 0xe

    .line 213
    .line 214
    const/4 v13, 0x0

    .line 215
    const/4 v14, 0x0

    .line 216
    invoke-static/range {v11 .. v16}, Lacsp;->D([Ljava/lang/Object;[Ljava/lang/Object;IIII)V

    .line 217
    .line 218
    .line 219
    iget-object v13, v0, Ladjy;->h:Lacxx;

    .line 220
    .line 221
    iget-object v14, v0, Ladjy;->i:Ladhe;

    .line 222
    .line 223
    iput-object v11, v0, Ladjy;->j:Ljava/lang/Object;

    .line 224
    .line 225
    iput-object v10, v0, Ladjy;->a:Ljava/lang/Object;

    .line 226
    .line 227
    iput-object v9, v0, Ladjy;->b:Ljava/lang/Object;

    .line 228
    .line 229
    iput v7, v0, Ladjy;->c:I

    .line 230
    .line 231
    iput v2, v0, Ladjy;->d:I

    .line 232
    .line 233
    iput v3, v0, Ladjy;->e:I

    .line 234
    .line 235
    invoke-interface {v13, v14, v12, v0}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 236
    .line 237
    .line 238
    move-result-object v12

    .line 239
    if-eq v12, v1, :cond_a

    .line 240
    .line 241
    :cond_8
    move/from16 v17, v8

    .line 242
    .line 243
    move v8, v2

    .line 244
    move/from16 v2, v17

    .line 245
    .line 246
    goto/16 :goto_1

    .line 247
    .line 248
    :cond_9
    sget-object v1, Lactx;->a:Lactx;

    .line 249
    .line 250
    :cond_a
    :goto_4
    return-object v1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    new-instance v0, Ladjy;

    .line 2
    .line 3
    iget-object v1, p0, Ladjy;->f:[Ladhd;

    .line 4
    .line 5
    iget-object v2, p0, Ladjy;->g:Lacxh;

    .line 6
    .line 7
    iget-object v3, p0, Ladjy;->h:Lacxx;

    .line 8
    .line 9
    iget-object v4, p0, Ladjy;->i:Ladhe;

    .line 10
    .line 11
    move-object v5, p2

    .line 12
    invoke-direct/range {v0 .. v5}, Ladjy;-><init>([Ladhd;Lacxh;Lacxx;Ladhe;Lacvx;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, v0, Ladjy;->j:Ljava/lang/Object;

    .line 16
    .line 17
    return-object v0
.end method
