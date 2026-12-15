.class public final Ljtg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgxl;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljtg;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljtg;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic c(Landroid/content/Context;Lpnq;Lgzw;Lgxq;)Lgzv;
    .locals 13

    .line 1
    iget v0, p0, Ljtg;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Ljtg;->a:Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v1, 0x2

    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    check-cast p0, Luww;

    .line 14
    .line 15
    iget-object v0, p0, Luww;->c:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v0, Lqzt;

    .line 18
    .line 19
    invoke-virtual {v0}, Lqzt;->a()Lqzm;

    .line 20
    .line 21
    .line 22
    move-result-object v5

    .line 23
    iget-object v0, p0, Luww;->b:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v0, Lhay;

    .line 26
    .line 27
    invoke-virtual {v0}, Lhay;->a()Lhax;

    .line 28
    .line 29
    .line 30
    move-result-object v6

    .line 31
    iget-object v0, p0, Luww;->f:Ljava/lang/Object;

    .line 32
    .line 33
    new-instance v7, Lhba;

    .line 34
    .line 35
    invoke-direct {v7}, Lhba;-><init>()V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Luww;->d:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v0, Lhaz;

    .line 41
    .line 42
    invoke-virtual {v0}, Lhaz;->a()Ldis;

    .line 43
    .line 44
    .line 45
    move-result-object v8

    .line 46
    iget-object v0, p0, Luww;->g:Ljava/lang/Object;

    .line 47
    .line 48
    check-cast v0, Labuc;

    .line 49
    .line 50
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 51
    .line 52
    iget-object v1, p0, Luww;->e:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-static {}, Lppx;->a()Lqhw;

    .line 55
    .line 56
    .line 57
    move-result-object v10

    .line 58
    iget-object p0, p0, Luww;->a:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p0, Ljru;

    .line 61
    .line 62
    invoke-virtual {p0}, Ljru;->a()Ljrt;

    .line 63
    .line 64
    .line 65
    move-result-object v11

    .line 66
    move-object p0, v0

    .line 67
    new-instance v0, Ljty;

    .line 68
    .line 69
    move-object v9, p0

    .line 70
    check-cast v9, Llhc;

    .line 71
    .line 72
    move-object v1, p1

    .line 73
    move-object v2, p2

    .line 74
    move-object/from16 v3, p3

    .line 75
    .line 76
    move-object/from16 v4, p4

    .line 77
    .line 78
    invoke-direct/range {v0 .. v11}, Ljty;-><init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lhax;Lhba;Ldis;Llhc;Lqhw;Ljrt;)V

    .line 79
    .line 80
    .line 81
    return-object v0

    .line 82
    :cond_0
    check-cast p0, Lvet;

    .line 83
    .line 84
    iget-object v0, p0, Lvet;->c:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast v0, Lqzt;

    .line 87
    .line 88
    invoke-virtual {v0}, Lqzt;->a()Lqzm;

    .line 89
    .line 90
    .line 91
    move-result-object v5

    .line 92
    iget-object v0, p0, Lvet;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast v0, Lhay;

    .line 95
    .line 96
    invoke-virtual {v0}, Lhay;->a()Lhax;

    .line 97
    .line 98
    .line 99
    move-result-object v6

    .line 100
    iget-object v0, p0, Lvet;->b:Ljava/lang/Object;

    .line 101
    .line 102
    check-cast v0, Lhaz;

    .line 103
    .line 104
    invoke-virtual {v0}, Lhaz;->a()Ldis;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    iget-object v0, p0, Lvet;->e:Ljava/lang/Object;

    .line 109
    .line 110
    check-cast v0, Labuc;

    .line 111
    .line 112
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 113
    .line 114
    iget-object p0, p0, Lvet;->d:Ljava/lang/Object;

    .line 115
    .line 116
    invoke-static {}, Lppx;->a()Lqhw;

    .line 117
    .line 118
    .line 119
    move-result-object v9

    .line 120
    move-object p0, v0

    .line 121
    new-instance v0, Ljtx;

    .line 122
    .line 123
    move-object v8, p0

    .line 124
    check-cast v8, Llhc;

    .line 125
    .line 126
    move-object v1, p1

    .line 127
    move-object v2, p2

    .line 128
    move-object/from16 v3, p3

    .line 129
    .line 130
    move-object/from16 v4, p4

    .line 131
    .line 132
    invoke-direct/range {v0 .. v9}, Ljtx;-><init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lhax;Ldis;Llhc;Lqhw;)V

    .line 133
    .line 134
    .line 135
    return-object v0

    .line 136
    :cond_1
    iget-object p0, p0, Ljtg;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p0, Luww;

    .line 139
    .line 140
    iget-object v0, p0, Luww;->a:Ljava/lang/Object;

    .line 141
    .line 142
    check-cast v0, Ljmp;

    .line 143
    .line 144
    invoke-virtual {v0}, Ljmp;->a()Lgqt;

    .line 145
    .line 146
    .line 147
    move-result-object v5

    .line 148
    iget-object v0, p0, Luww;->f:Ljava/lang/Object;

    .line 149
    .line 150
    check-cast v0, Ljmq;

    .line 151
    .line 152
    invoke-virtual {v0}, Ljmq;->a()Llxg;

    .line 153
    .line 154
    .line 155
    move-result-object v6

    .line 156
    iget-object v0, p0, Luww;->e:Ljava/lang/Object;

    .line 157
    .line 158
    check-cast v0, Lgtp;

    .line 159
    .line 160
    invoke-virtual {v0}, Lgtp;->a()Lgto;

    .line 161
    .line 162
    .line 163
    move-result-object v7

    .line 164
    iget-object v0, p0, Luww;->d:Ljava/lang/Object;

    .line 165
    .line 166
    invoke-static {}, Lnqo;->a()Lycf;

    .line 167
    .line 168
    .line 169
    move-result-object v8

    .line 170
    iget-object v0, p0, Luww;->c:Ljava/lang/Object;

    .line 171
    .line 172
    invoke-static {}, Lppx;->a()Lqhw;

    .line 173
    .line 174
    .line 175
    move-result-object v9

    .line 176
    iget-object v0, p0, Luww;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast v0, Lqzt;

    .line 179
    .line 180
    invoke-virtual {v0}, Lqzt;->a()Lqzm;

    .line 181
    .line 182
    .line 183
    move-result-object v10

    .line 184
    iget-object p0, p0, Luww;->g:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p0, Lgtu;

    .line 187
    .line 188
    invoke-virtual {p0}, Lgtu;->a()Lgtt;

    .line 189
    .line 190
    .line 191
    move-result-object v11

    .line 192
    new-instance v0, Ljmo;

    .line 193
    .line 194
    move-object v1, p1

    .line 195
    move-object v2, p2

    .line 196
    move-object/from16 v3, p3

    .line 197
    .line 198
    move-object/from16 v4, p4

    .line 199
    .line 200
    invoke-direct/range {v0 .. v11}, Ljmo;-><init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lgqt;Llxg;Lgto;Ljava/util/concurrent/Executor;Lqhw;Lqzm;Lgtt;)V

    .line 201
    .line 202
    .line 203
    goto :goto_0

    .line 204
    :cond_2
    iget-object p0, p0, Ljtg;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast p0, Ljtf;

    .line 207
    .line 208
    iget-object v0, p0, Ljtf;->a:Labug;

    .line 209
    .line 210
    check-cast v0, Lqzt;

    .line 211
    .line 212
    invoke-virtual {v0}, Lqzt;->a()Lqzm;

    .line 213
    .line 214
    .line 215
    move-result-object v5

    .line 216
    iget-object v0, p0, Ljtf;->b:Labug;

    .line 217
    .line 218
    check-cast v0, Lhay;

    .line 219
    .line 220
    invoke-virtual {v0}, Lhay;->a()Lhax;

    .line 221
    .line 222
    .line 223
    move-result-object v6

    .line 224
    iget-object v0, p0, Ljtf;->c:Labug;

    .line 225
    .line 226
    new-instance v7, Lhba;

    .line 227
    .line 228
    invoke-direct {v7}, Lhba;-><init>()V

    .line 229
    .line 230
    .line 231
    iget-object v0, p0, Ljtf;->d:Labug;

    .line 232
    .line 233
    check-cast v0, Lhaz;

    .line 234
    .line 235
    invoke-virtual {v0}, Lhaz;->a()Ldis;

    .line 236
    .line 237
    .line 238
    move-result-object v8

    .line 239
    iget-object v0, p0, Ljtf;->e:Labug;

    .line 240
    .line 241
    check-cast v0, Labuc;

    .line 242
    .line 243
    iget-object v0, v0, Labuc;->a:Ljava/lang/Object;

    .line 244
    .line 245
    iget-object v1, p0, Ljtf;->f:Labug;

    .line 246
    .line 247
    check-cast v1, Labuc;

    .line 248
    .line 249
    iget-object v1, v1, Labuc;->a:Ljava/lang/Object;

    .line 250
    .line 251
    iget-object v2, p0, Ljtf;->g:Labug;

    .line 252
    .line 253
    invoke-static {}, Lppx;->a()Lqhw;

    .line 254
    .line 255
    .line 256
    move-result-object v11

    .line 257
    iget-object p0, p0, Ljtf;->h:Labug;

    .line 258
    .line 259
    check-cast p0, Ljru;

    .line 260
    .line 261
    invoke-virtual {p0}, Ljru;->a()Ljrt;

    .line 262
    .line 263
    .line 264
    move-result-object v12

    .line 265
    move-object p0, v0

    .line 266
    new-instance v0, Ljte;

    .line 267
    .line 268
    move-object v9, p0

    .line 269
    check-cast v9, Llhc;

    .line 270
    .line 271
    move-object v10, v1

    .line 272
    check-cast v10, Llhc;

    .line 273
    .line 274
    move-object v1, p1

    .line 275
    move-object v2, p2

    .line 276
    move-object/from16 v3, p3

    .line 277
    .line 278
    move-object/from16 v4, p4

    .line 279
    .line 280
    invoke-direct/range {v0 .. v12}, Ljte;-><init>(Landroid/content/Context;Lpnq;Lgzw;Lgxq;Lqzm;Lhax;Lhba;Ldis;Llhc;Llhc;Lqhw;Ljrt;)V

    .line 281
    .line 282
    .line 283
    :goto_0
    return-object v0
.end method

.method public final synthetic t()Lxaf;
    .locals 1

    .line 1
    iget p0, p0, Ljtg;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p0, v0, :cond_0

    .line 10
    .line 11
    sget-object p0, Lgxp;->b:Lgxp;

    .line 12
    .line 13
    new-instance v0, Lxev;

    .line 14
    .line 15
    invoke-direct {v0, p0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-static {}, Lgqi;->M()Lxaf;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-static {}, Lgqi;->M()Lxaf;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    invoke-static {}, Lgqi;->M()Lxaf;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    :goto_0
    return-object v0
.end method
