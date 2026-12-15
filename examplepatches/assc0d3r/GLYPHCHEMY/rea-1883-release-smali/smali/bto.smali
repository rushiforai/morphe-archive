.class final Lbto;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:I

.field e:I

.field final synthetic f:Z

.field final synthetic g:Lbua;

.field final synthetic h:Lacxw;


# direct methods
.method public constructor <init>(ZLbua;Lacxw;Lacvx;)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lbto;->f:Z

    .line 2
    .line 3
    iput-object p2, p0, Lbto;->g:Lbua;

    .line 4
    .line 5
    iput-object p3, p0, Lbto;->h:Lacxw;

    .line 6
    .line 7
    const/4 p1, 0x1

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lacwm;->d(Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lbto;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lbto;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 17

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    sget-object v2, Lacwf;->a:Lacwf;

    .line 4
    .line 5
    iget v0, v1, Lbto;->e:I

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x4

    .line 9
    const/4 v5, 0x2

    .line 10
    const/4 v6, 0x1

    .line 11
    const/4 v7, 0x0

    .line 12
    const/4 v8, 0x3

    .line 13
    if-eqz v0, :cond_4

    .line 14
    .line 15
    if-eq v0, v6, :cond_3

    .line 16
    .line 17
    if-eq v0, v5, :cond_2

    .line 18
    .line 19
    if-eq v0, v8, :cond_1

    .line 20
    .line 21
    iget-object v5, v1, Lbto;->c:Ljava/lang/Object;

    .line 22
    .line 23
    if-eq v0, v4, :cond_0

    .line 24
    .line 25
    check-cast v5, Lacyv;

    .line 26
    .line 27
    iget-object v0, v1, Lbto;->b:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v0, Lacyx;

    .line 30
    .line 31
    iget-object v1, v1, Lbto;->a:Ljava/lang/Object;

    .line 32
    .line 33
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 34
    .line 35
    .line 36
    goto/16 :goto_6

    .line 37
    .line 38
    :catchall_0
    move-exception v0

    .line 39
    goto/16 :goto_7

    .line 40
    .line 41
    :cond_0
    check-cast v5, Lacyx;

    .line 42
    .line 43
    iget-object v0, v1, Lbto;->b:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast v0, Lacyx;

    .line 46
    .line 47
    iget-object v4, v1, Lbto;->a:Ljava/lang/Object;

    .line 48
    .line 49
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    move-object v10, v0

    .line 53
    move-object v0, v5

    .line 54
    move-object v5, v4

    .line 55
    move-object/from16 v4, p1

    .line 56
    .line 57
    goto/16 :goto_4

    .line 58
    .line 59
    :cond_1
    :try_start_1
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Lbsg; {:try_start_1 .. :try_end_1} :catch_0

    .line 60
    .line 61
    .line 62
    move-object/from16 v0, p1

    .line 63
    .line 64
    goto/16 :goto_3

    .line 65
    .line 66
    :cond_2
    iget v0, v1, Lbto;->d:I

    .line 67
    .line 68
    iget-object v5, v1, Lbto;->b:Ljava/lang/Object;

    .line 69
    .line 70
    :try_start_2
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    move-object v6, v5

    .line 74
    move-object/from16 v5, p1

    .line 75
    .line 76
    goto :goto_2

    .line 77
    :cond_3
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Lbsg; {:try_start_2 .. :try_end_2} :catch_0

    .line 78
    .line 79
    .line 80
    move-object/from16 v0, p1

    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_4
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    :try_start_3
    iget-boolean v0, v1, Lbto;->f:Z

    .line 87
    .line 88
    iget-object v9, v1, Lbto;->g:Lbua;

    .line 89
    .line 90
    if-eqz v0, :cond_6

    .line 91
    .line 92
    iput v6, v1, Lbto;->e:I

    .line 93
    .line 94
    invoke-virtual {v9, v1}, Lbua;->e(Lacvx;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    if-eq v0, v2, :cond_9

    .line 99
    .line 100
    :goto_0
    if-eqz v0, :cond_5

    .line 101
    .line 102
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 103
    .line 104
    .line 105
    move-result v6

    .line 106
    goto :goto_1

    .line 107
    :cond_5
    move v6, v3

    .line 108
    :goto_1
    iget-object v9, v1, Lbto;->h:Lacxw;

    .line 109
    .line 110
    iget-boolean v10, v1, Lbto;->f:Z

    .line 111
    .line 112
    invoke-static {v10}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 113
    .line 114
    .line 115
    move-result-object v10

    .line 116
    iput-object v7, v1, Lbto;->a:Ljava/lang/Object;

    .line 117
    .line 118
    iput-object v0, v1, Lbto;->b:Ljava/lang/Object;

    .line 119
    .line 120
    iput v6, v1, Lbto;->d:I

    .line 121
    .line 122
    iput v5, v1, Lbto;->e:I

    .line 123
    .line 124
    invoke-interface {v9, v10, v1}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    if-eq v5, v2, :cond_9

    .line 129
    .line 130
    move/from16 v16, v6

    .line 131
    .line 132
    move-object v6, v0

    .line 133
    move/from16 v0, v16

    .line 134
    .line 135
    :goto_2
    check-cast v5, Ljava/lang/Number;

    .line 136
    .line 137
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 138
    .line 139
    .line 140
    move-result v5

    .line 141
    new-instance v9, Lbsi;

    .line 142
    .line 143
    invoke-direct {v9, v6, v0, v5}, Lbsi;-><init>(Ljava/lang/Object;II)V

    .line 144
    .line 145
    .line 146
    move-object v2, v9

    .line 147
    goto :goto_8

    .line 148
    :cond_6
    invoke-virtual {v9}, Lbua;->m()Lluk;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    new-instance v5, Lbtm;

    .line 153
    .line 154
    iget-object v6, v1, Lbto;->h:Lacxw;

    .line 155
    .line 156
    invoke-direct {v5, v9, v6, v7}, Lbtm;-><init>(Lbua;Lacxw;Lacvx;)V

    .line 157
    .line 158
    .line 159
    iput v8, v1, Lbto;->e:I

    .line 160
    .line 161
    invoke-virtual {v0, v5, v1}, Lluk;->k(Lacxw;Lacvx;)Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    if-eq v0, v2, :cond_9

    .line 166
    .line 167
    :goto_3
    check-cast v0, Lbsi;
    :try_end_3
    .catch Lbsg; {:try_start_3 .. :try_end_3} :catch_0

    .line 168
    .line 169
    move-object v2, v0

    .line 170
    goto :goto_8

    .line 171
    :catch_0
    move-exception v0

    .line 172
    new-instance v5, Lacyx;

    .line 173
    .line 174
    invoke-direct {v5}, Ljava/lang/Object;-><init>()V

    .line 175
    .line 176
    .line 177
    iget-object v6, v1, Lbto;->g:Lbua;

    .line 178
    .line 179
    iput-object v0, v1, Lbto;->a:Ljava/lang/Object;

    .line 180
    .line 181
    iput-object v5, v1, Lbto;->b:Ljava/lang/Object;

    .line 182
    .line 183
    iput-object v5, v1, Lbto;->c:Ljava/lang/Object;

    .line 184
    .line 185
    iput v4, v1, Lbto;->e:I

    .line 186
    .line 187
    iget-object v4, v6, Lbua;->b:Lbsh;

    .line 188
    .line 189
    invoke-interface {v4, v0}, Lbsh;->a(Lbsg;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object v4

    .line 193
    if-eq v4, v2, :cond_9

    .line 194
    .line 195
    move-object v10, v5

    .line 196
    move-object v5, v0

    .line 197
    move-object v0, v10

    .line 198
    :goto_4
    iput-object v4, v0, Lacyx;->a:Ljava/lang/Object;

    .line 199
    .line 200
    new-instance v12, Lacyv;

    .line 201
    .line 202
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 203
    .line 204
    .line 205
    :try_start_4
    iget-object v11, v1, Lbto;->g:Lbua;

    .line 206
    .line 207
    iget-boolean v14, v1, Lbto;->f:Z

    .line 208
    .line 209
    new-instance v9, Lbtn;

    .line 210
    .line 211
    iget-object v13, v1, Lbto;->h:Lacxw;

    .line 212
    .line 213
    const/4 v15, 0x0

    .line 214
    invoke-direct/range {v9 .. v15}, Lbtn;-><init>(Lacyx;Lbua;Lacyv;Lacxw;ZLacvx;)V

    .line 215
    .line 216
    .line 217
    iput-object v5, v1, Lbto;->a:Ljava/lang/Object;

    .line 218
    .line 219
    iput-object v10, v1, Lbto;->b:Ljava/lang/Object;

    .line 220
    .line 221
    iput-object v12, v1, Lbto;->c:Ljava/lang/Object;

    .line 222
    .line 223
    const/4 v0, 0x5

    .line 224
    iput v0, v1, Lbto;->e:I

    .line 225
    .line 226
    if-eqz v14, :cond_7

    .line 227
    .line 228
    invoke-interface {v9, v1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object v0

    .line 232
    goto :goto_5

    .line 233
    :cond_7
    invoke-virtual {v11}, Lbua;->m()Lluk;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    new-instance v4, Ladd;

    .line 238
    .line 239
    invoke-direct {v4, v9, v7, v8}, Ladd;-><init>(Lacxs;Lacvx;I)V

    .line 240
    .line 241
    .line 242
    invoke-virtual {v0, v4, v1}, Lluk;->j(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 243
    .line 244
    .line 245
    move-result-object v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 246
    :goto_5
    if-eq v0, v2, :cond_9

    .line 247
    .line 248
    move-object v0, v10

    .line 249
    move-object v5, v12

    .line 250
    :goto_6
    new-instance v2, Lbsi;

    .line 251
    .line 252
    iget-object v0, v0, Lacyx;->a:Ljava/lang/Object;

    .line 253
    .line 254
    if-eqz v0, :cond_8

    .line 255
    .line 256
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 257
    .line 258
    .line 259
    move-result v3

    .line 260
    :cond_8
    iget v1, v5, Lacyv;->a:I

    .line 261
    .line 262
    invoke-direct {v2, v0, v3, v1}, Lbsi;-><init>(Ljava/lang/Object;II)V

    .line 263
    .line 264
    .line 265
    goto :goto_8

    .line 266
    :catchall_1
    move-exception v0

    .line 267
    move-object v1, v5

    .line 268
    :goto_7
    check-cast v1, Ljava/lang/Throwable;

    .line 269
    .line 270
    invoke-static {v1, v0}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 271
    .line 272
    .line 273
    throw v1

    .line 274
    :cond_9
    :goto_8
    return-object v2
.end method

.method public final d(Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lbto;

    .line 2
    .line 3
    iget-boolean v1, p0, Lbto;->f:Z

    .line 4
    .line 5
    iget-object v2, p0, Lbto;->g:Lbua;

    .line 6
    .line 7
    iget-object p0, p0, Lbto;->h:Lacxw;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p1}, Lbto;-><init>(ZLbua;Lacxw;Lacvx;)V

    .line 10
    .line 11
    .line 12
    return-object v0
.end method
