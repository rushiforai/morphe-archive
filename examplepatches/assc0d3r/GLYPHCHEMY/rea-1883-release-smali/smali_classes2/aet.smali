.class final Laet;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:Ljava/lang/Object;

.field e:I

.field final synthetic f:Laeu;

.field final synthetic g:Ljava/lang/String;

.field final synthetic h:Laby;

.field private synthetic i:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laeu;Ljava/lang/String;Laby;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Laet;->f:Laeu;

    .line 2
    .line 3
    iput-object p2, p0, Laet;->g:Ljava/lang/String;

    .line 4
    .line 5
    iput-object p3, p0, Laet;->h:Laby;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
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
    check-cast p0, Laet;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Laet;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Laet;->i:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast v1, Ladci;

    .line 6
    .line 7
    sget-object v2, Lacwf;->a:Lacwf;

    .line 8
    .line 9
    iget v3, v0, Laet;->e:I

    .line 10
    .line 11
    const-string v4, "CXCP"

    .line 12
    .line 13
    const/4 v5, 0x1

    .line 14
    const/4 v6, 0x0

    .line 15
    const/4 v7, 0x0

    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    iget-object v3, v0, Laet;->d:Ljava/lang/Object;

    .line 19
    .line 20
    iget-object v8, v0, Laet;->c:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v9, v0, Laet;->b:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v10, v0, Laet;->a:Ljava/lang/Object;

    .line 25
    .line 26
    :try_start_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    .line 29
    move-object/from16 v6, p1

    .line 30
    .line 31
    goto/16 :goto_1

    .line 32
    .line 33
    :cond_0
    invoke-static/range {p1 .. p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    new-instance v3, Lacyx;

    .line 37
    .line 38
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 39
    .line 40
    .line 41
    iget-object v9, v0, Laet;->f:Laeu;

    .line 42
    .line 43
    iget-object v10, v0, Laet;->g:Ljava/lang/String;

    .line 44
    .line 45
    iget-object v11, v0, Laet;->h:Laby;

    .line 46
    .line 47
    new-instance v8, Laeq;

    .line 48
    .line 49
    const/4 v12, 0x0

    .line 50
    const/4 v13, 0x0

    .line 51
    invoke-direct/range {v8 .. v13}, Laeq;-><init>(Laeu;Ljava/lang/String;Laby;Lacvx;I)V

    .line 52
    .line 53
    .line 54
    const/4 v10, 0x3

    .line 55
    invoke-static {v1, v7, v6, v8, v10}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 56
    .line 57
    .line 58
    move-result-object v8

    .line 59
    iput-object v8, v3, Lacyx;->a:Ljava/lang/Object;

    .line 60
    .line 61
    new-instance v8, Lacyx;

    .line 62
    .line 63
    invoke-direct {v8}, Ljava/lang/Object;-><init>()V

    .line 64
    .line 65
    .line 66
    new-instance v12, Lpi;

    .line 67
    .line 68
    const/16 v13, 0xf

    .line 69
    .line 70
    invoke-direct {v12, v11, v7, v13}, Lpi;-><init>(Laby;Lacvx;I)V

    .line 71
    .line 72
    .line 73
    invoke-static {v1, v7, v6, v12, v10}, Lacyz;->m(Ladci;Lacwc;ILacxw;I)Ladco;

    .line 74
    .line 75
    .line 76
    move-result-object v11

    .line 77
    iput-object v11, v8, Lacyx;->a:Ljava/lang/Object;

    .line 78
    .line 79
    new-instance v11, Lacyx;

    .line 80
    .line 81
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 82
    .line 83
    .line 84
    new-instance v12, Lsfb;

    .line 85
    .line 86
    invoke-direct {v12, v7, v5, v7}, Lsfb;-><init>(Lacvx;I[B)V

    .line 87
    .line 88
    .line 89
    invoke-static {v1, v7, v6, v12, v10}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 90
    .line 91
    .line 92
    move-result-object v12

    .line 93
    iput-object v12, v11, Lacyx;->a:Ljava/lang/Object;

    .line 94
    .line 95
    new-instance v12, Lacyx;

    .line 96
    .line 97
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 98
    .line 99
    .line 100
    new-instance v13, Lpi;

    .line 101
    .line 102
    const/16 v14, 0xe

    .line 103
    .line 104
    invoke-direct {v13, v9, v7, v14}, Lpi;-><init>(Laeu;Lacvx;I)V

    .line 105
    .line 106
    .line 107
    invoke-static {v1, v7, v6, v13, v10}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 108
    .line 109
    .line 110
    move-result-object v9

    .line 111
    iput-object v9, v12, Lacyx;->a:Ljava/lang/Object;

    .line 112
    .line 113
    move-object v10, v3

    .line 114
    move-object v9, v8

    .line 115
    move-object v8, v11

    .line 116
    move-object v3, v12

    .line 117
    :goto_0
    invoke-static {v1}, Ladcl;->l(Ladci;)Z

    .line 118
    .line 119
    .line 120
    move-result v11

    .line 121
    if-eqz v11, :cond_a

    .line 122
    .line 123
    :try_start_1
    iget-object v11, v0, Laet;->h:Laby;

    .line 124
    .line 125
    new-instance v12, Ladnk;

    .line 126
    .line 127
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 128
    .line 129
    .line 130
    move-result-object v13

    .line 131
    invoke-direct {v12, v13}, Ladnk;-><init>(Lacwc;)V

    .line 132
    .line 133
    .line 134
    move-object v13, v10

    .line 135
    check-cast v13, Lacyx;

    .line 136
    .line 137
    iget-object v13, v13, Lacyx;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast v13, Ladco;

    .line 140
    .line 141
    if-eqz v13, :cond_1

    .line 142
    .line 143
    invoke-interface {v13}, Ladco;->g()Ladng;

    .line 144
    .line 145
    .line 146
    move-result-object v13

    .line 147
    new-instance v14, Laer;

    .line 148
    .line 149
    move-object v15, v10

    .line 150
    check-cast v15, Lacyx;

    .line 151
    .line 152
    invoke-direct {v14, v15, v7, v5, v7}, Laer;-><init>(Lacyx;Lacvx;I[B)V

    .line 153
    .line 154
    .line 155
    invoke-virtual {v12, v13, v14}, Ladnk;->h(Ladng;Lacxw;)V

    .line 156
    .line 157
    .line 158
    :cond_1
    move-object v13, v9

    .line 159
    check-cast v13, Lacyx;

    .line 160
    .line 161
    iget-object v13, v13, Lacyx;->a:Ljava/lang/Object;

    .line 162
    .line 163
    check-cast v13, Ladco;

    .line 164
    .line 165
    if-eqz v13, :cond_2

    .line 166
    .line 167
    invoke-interface {v13}, Ladco;->g()Ladng;

    .line 168
    .line 169
    .line 170
    move-result-object v13

    .line 171
    new-instance v14, Laer;

    .line 172
    .line 173
    move-object v15, v9

    .line 174
    check-cast v15, Lacyx;

    .line 175
    .line 176
    invoke-direct {v14, v15, v7, v6}, Laer;-><init>(Lacyx;Lacvx;I)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v12, v13, v14}, Ladnk;->h(Ladng;Lacxw;)V

    .line 180
    .line 181
    .line 182
    :cond_2
    move-object v13, v8

    .line 183
    check-cast v13, Lacyx;

    .line 184
    .line 185
    iget-object v13, v13, Lacyx;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast v13, Ladds;

    .line 188
    .line 189
    if-eqz v13, :cond_3

    .line 190
    .line 191
    invoke-interface {v13}, Ladds;->jQ()Lzzx;

    .line 192
    .line 193
    .line 194
    move-result-object v13

    .line 195
    new-instance v14, Laes;

    .line 196
    .line 197
    move-object v15, v10

    .line 198
    check-cast v15, Lacyx;

    .line 199
    .line 200
    move-object v6, v8

    .line 201
    check-cast v6, Lacyx;

    .line 202
    .line 203
    invoke-direct {v14, v6, v15, v11, v7}, Laes;-><init>(Lacyx;Lacyx;Laby;Lacvx;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v12, v13, v14}, Ladnk;->i(Lzzx;Lacxs;)V

    .line 207
    .line 208
    .line 209
    :cond_3
    move-object v6, v3

    .line 210
    check-cast v6, Lacyx;

    .line 211
    .line 212
    iget-object v6, v6, Lacyx;->a:Ljava/lang/Object;

    .line 213
    .line 214
    check-cast v6, Ladds;

    .line 215
    .line 216
    if-eqz v6, :cond_4

    .line 217
    .line 218
    invoke-interface {v6}, Ladds;->jQ()Lzzx;

    .line 219
    .line 220
    .line 221
    move-result-object v6

    .line 222
    new-instance v11, Lafc;

    .line 223
    .line 224
    move-object v13, v3

    .line 225
    check-cast v13, Lacyx;

    .line 226
    .line 227
    invoke-direct {v11, v13, v7, v5}, Lafc;-><init>(Lacyx;Lacvx;I)V

    .line 228
    .line 229
    .line 230
    invoke-virtual {v12, v6, v11}, Ladnk;->i(Lzzx;Lacxs;)V

    .line 231
    .line 232
    .line 233
    :cond_4
    iput-object v1, v0, Laet;->i:Ljava/lang/Object;

    .line 234
    .line 235
    iput-object v10, v0, Laet;->a:Ljava/lang/Object;

    .line 236
    .line 237
    iput-object v9, v0, Laet;->b:Ljava/lang/Object;

    .line 238
    .line 239
    iput-object v8, v0, Laet;->c:Ljava/lang/Object;

    .line 240
    .line 241
    iput-object v3, v0, Laet;->d:Ljava/lang/Object;

    .line 242
    .line 243
    iput v5, v0, Laet;->e:I

    .line 244
    .line 245
    invoke-static {v12, v0}, Ladnk;->c(Ladnk;Lacvx;)Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v6

    .line 249
    if-eq v6, v2, :cond_b

    .line 250
    .line 251
    :goto_1
    check-cast v6, Lafm;

    .line 252
    .line 253
    if-eqz v6, :cond_9

    .line 254
    .line 255
    new-instance v0, Ljava/lang/StringBuilder;

    .line 256
    .line 257
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 258
    .line 259
    .line 260
    const-string v1, "Camera open completed: "

    .line 261
    .line 262
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 263
    .line 264
    .line 265
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 266
    .line 267
    .line 268
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    invoke-static {v4, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 273
    .line 274
    .line 275
    check-cast v10, Lacyx;

    .line 276
    .line 277
    iget-object v0, v10, Lacyx;->a:Ljava/lang/Object;

    .line 278
    .line 279
    check-cast v0, Ladco;

    .line 280
    .line 281
    if-eqz v0, :cond_5

    .line 282
    .line 283
    invoke-interface {v0, v7}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 284
    .line 285
    .line 286
    :cond_5
    check-cast v9, Lacyx;

    .line 287
    .line 288
    iget-object v0, v9, Lacyx;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast v0, Ladco;

    .line 291
    .line 292
    if-eqz v0, :cond_6

    .line 293
    .line 294
    invoke-interface {v0, v7}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 295
    .line 296
    .line 297
    :cond_6
    check-cast v8, Lacyx;

    .line 298
    .line 299
    iget-object v0, v8, Lacyx;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast v0, Ladds;

    .line 302
    .line 303
    if-eqz v0, :cond_7

    .line 304
    .line 305
    invoke-interface {v0, v7}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 306
    .line 307
    .line 308
    :cond_7
    check-cast v3, Lacyx;

    .line 309
    .line 310
    iget-object v0, v3, Lacyx;->a:Ljava/lang/Object;

    .line 311
    .line 312
    check-cast v0, Ladds;

    .line 313
    .line 314
    if-eqz v0, :cond_8

    .line 315
    .line 316
    invoke-interface {v0, v7}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 317
    .line 318
    .line 319
    :cond_8
    move-object v2, v6

    .line 320
    goto :goto_2

    .line 321
    :cond_9
    const/4 v6, 0x0

    .line 322
    goto/16 :goto_0

    .line 323
    .line 324
    :catchall_0
    move-exception v0

    .line 325
    const-string v1, "Unexpected throwable during camera opening!"

    .line 326
    .line 327
    invoke-static {v4, v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 328
    .line 329
    .line 330
    throw v0

    .line 331
    :cond_a
    new-instance v2, Lafm;

    .line 332
    .line 333
    new-instance v0, Lza;

    .line 334
    .line 335
    const/16 v1, 0xc

    .line 336
    .line 337
    invoke-direct {v0, v1}, Lza;-><init>(I)V

    .line 338
    .line 339
    .line 340
    invoke-direct {v2, v7, v0}, Lafm;-><init>(Laby;Lza;)V

    .line 341
    .line 342
    .line 343
    :cond_b
    :goto_2
    return-object v2
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Laet;

    .line 2
    .line 3
    iget-object v1, p0, Laet;->f:Laeu;

    .line 4
    .line 5
    iget-object v2, p0, Laet;->g:Ljava/lang/String;

    .line 6
    .line 7
    iget-object p0, p0, Laet;->h:Laby;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Laet;-><init>(Laeu;Ljava/lang/String;Laby;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Laet;->i:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
