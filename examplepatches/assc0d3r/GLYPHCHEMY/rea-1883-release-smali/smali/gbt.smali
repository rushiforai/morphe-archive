.class public abstract Lgbt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/delight5/DynamicLanguageModelOperation"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgbt;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method protected abstract a(Lzin;Lcom/google/android/keyboard/client/delight5/DynamicLm;)V
.end method

.method public final b(Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Lzin;)Z
    .locals 16

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v2, p2

    .line 4
    .line 5
    invoke-virtual/range {p0 .. p0}, Lgbt;->c()Z

    .line 6
    .line 7
    .line 8
    move-result v3

    .line 9
    :try_start_0
    const-string v5, "Delight5Facilitator.java"

    .line 10
    .line 11
    const/4 v6, 0x0

    .line 12
    const/4 v7, 0x1

    .line 13
    if-nez v3, :cond_0

    .line 14
    .line 15
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->l:Lcom/google/android/keyboard/client/delight5/DynamicLm;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object v0, Lzil;->a:Lzil;

    .line 19
    .line 20
    invoke-virtual {v1, v2, v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->A(Lzin;Lzil;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    iget v0, v2, Lzin;->e:I

    .line 27
    .line 28
    sget-object v0, Lzil;->c:Lzil;

    .line 29
    .line 30
    invoke-virtual {v1, v2, v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->y(Lzin;Lzil;)V

    .line 31
    .line 32
    .line 33
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->l:Lcom/google/android/keyboard/client/delight5/DynamicLm;

    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_1
    sget-object v0, Lzil;->b:Lzil;

    .line 37
    .line 38
    invoke-virtual {v1, v2, v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->A(Lzin;Lzil;)Z

    .line 39
    .line 40
    .line 41
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 42
    const-string v8, "requestLanguageModelResource"

    .line 43
    .line 44
    const-string v9, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator"

    .line 45
    .line 46
    if-eqz v0, :cond_3

    .line 47
    .line 48
    :try_start_1
    iget v0, v2, Lzin;->e:I

    .line 49
    .line 50
    iget-object v10, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 51
    .line 52
    const-string v11, "Delight5DecoderWrapper.java"

    .line 53
    .line 54
    iget-object v12, v10, Lgba;->g:Lgct;

    .line 55
    .line 56
    invoke-virtual {v10, v2}, Lgba;->e(Lzin;)Lycb;

    .line 57
    .line 58
    .line 59
    move-result-object v13
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 60
    :try_start_2
    const-class v0, Ljava/lang/Exception;

    .line 61
    .line 62
    sget-object v14, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 63
    .line 64
    invoke-static {v13, v0, v14}, Lybu;->b(Ljava/util/concurrent/Future;Ljava/lang/Class;Ljava/util/concurrent/TimeUnit;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 65
    .line 66
    .line 67
    :try_start_3
    sget-object v0, Lzil;->c:Lzil;

    .line 68
    .line 69
    invoke-virtual {v1, v2, v0}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->y(Lzin;Lzil;)V

    .line 70
    .line 71
    .line 72
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->w()V

    .line 73
    .line 74
    .line 75
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->l:Lcom/google/android/keyboard/client/delight5/DynamicLm;

    .line 76
    .line 77
    :goto_0
    move-object v4, v0

    .line 78
    goto/16 :goto_2

    .line 79
    .line 80
    :catch_0
    move-exception v0

    .line 81
    sget-object v14, Lgba;->a:Lxin;

    .line 82
    .line 83
    invoke-virtual {v14}, Lxgw;->d()Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object v14

    .line 87
    check-cast v14, Lxij;

    .line 88
    .line 89
    invoke-interface {v14, v0}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    check-cast v0, Lxij;

    .line 94
    .line 95
    const-string v14, "com/google/android/apps/inputmethod/libs/delight5/Delight5DecoderWrapper"

    .line 96
    .line 97
    const-string v15, "blockingUnloadLanguageModel"

    .line 98
    .line 99
    const/16 v4, 0x504

    .line 100
    .line 101
    invoke-interface {v0, v14, v15, v4, v11}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    check-cast v0, Lxij;

    .line 106
    .line 107
    const-string v4, "blockingUnloadLanguageModel: got exception"

    .line 108
    .line 109
    invoke-interface {v0, v4}, Lxij;->t(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    new-instance v0, Lnis;

    .line 113
    .line 114
    invoke-direct {v0, v10, v12, v2, v7}, Lnis;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 115
    .line 116
    .line 117
    sget-object v4, Lyav;->a:Lyav;

    .line 118
    .line 119
    sget v10, Lyab;->c:I

    .line 120
    .line 121
    new-instance v10, Lyaa;

    .line 122
    .line 123
    invoke-direct {v10, v13, v0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 124
    .line 125
    .line 126
    invoke-static {v4, v10}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    invoke-interface {v13, v10, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 131
    .line 132
    .line 133
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 134
    .line 135
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Lxhd;

    .line 140
    .line 141
    const/16 v4, 0x589

    .line 142
    .line 143
    invoke-interface {v0, v9, v8, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    check-cast v0, Lxhd;

    .line 148
    .line 149
    const-string v4, "requestLanguageModelResource() : %s : Timed out"

    .line 150
    .line 151
    iget v5, v2, Lzin;->e:I

    .line 152
    .line 153
    invoke-static {v5}, Lzim;->b(I)Lzim;

    .line 154
    .line 155
    .line 156
    move-result-object v5

    .line 157
    if-nez v5, :cond_2

    .line 158
    .line 159
    sget-object v5, Lzim;->a:Lzim;

    .line 160
    .line 161
    :cond_2
    invoke-virtual {v5}, Lzim;->name()Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v5

    .line 165
    invoke-interface {v0, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->n:Lqhw;

    .line 169
    .line 170
    sget-object v4, Lgbi;->D:Lgbi;

    .line 171
    .line 172
    new-array v5, v7, [Ljava/lang/Object;

    .line 173
    .line 174
    sget-object v8, Lzib;->i:Lzib;

    .line 175
    .line 176
    aput-object v8, v5, v6

    .line 177
    .line 178
    invoke-interface {v0, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    goto :goto_1

    .line 182
    :cond_3
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 183
    .line 184
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object v0

    .line 188
    check-cast v0, Lxhd;

    .line 189
    .line 190
    const/16 v4, 0x590

    .line 191
    .line 192
    invoke-interface {v0, v9, v8, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 193
    .line 194
    .line 195
    move-result-object v0

    .line 196
    check-cast v0, Lxhd;

    .line 197
    .line 198
    const-string v4, "requestLanguageModelResource() : %s : UPDATING"

    .line 199
    .line 200
    iget v5, v2, Lzin;->e:I

    .line 201
    .line 202
    invoke-static {v5}, Lzim;->b(I)Lzim;

    .line 203
    .line 204
    .line 205
    move-result-object v5

    .line 206
    if-nez v5, :cond_4

    .line 207
    .line 208
    sget-object v5, Lzim;->a:Lzim;

    .line 209
    .line 210
    :cond_4
    invoke-virtual {v5}, Lzim;->name()Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v5

    .line 214
    invoke-interface {v0, v4, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->n:Lqhw;

    .line 218
    .line 219
    sget-object v4, Lgbi;->D:Lgbi;

    .line 220
    .line 221
    new-array v5, v7, [Ljava/lang/Object;

    .line 222
    .line 223
    sget-object v8, Lzib;->j:Lzib;

    .line 224
    .line 225
    aput-object v8, v5, v6

    .line 226
    .line 227
    invoke-interface {v0, v4, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 228
    .line 229
    .line 230
    :goto_1
    const/4 v4, 0x0

    .line 231
    :goto_2
    const-string v0, "perform"

    .line 232
    .line 233
    const-string v5, "com/google/android/apps/inputmethod/libs/delight5/DynamicLanguageModelOperation"

    .line 234
    .line 235
    const-string v8, "DynamicLanguageModelOperation.java"

    .line 236
    .line 237
    if-nez v4, :cond_6

    .line 238
    .line 239
    :try_start_4
    sget-object v7, Lgbt;->a:Lxhg;

    .line 240
    .line 241
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 242
    .line 243
    .line 244
    move-result-object v7

    .line 245
    check-cast v7, Lxhd;

    .line 246
    .line 247
    const/16 v9, 0x25

    .line 248
    .line 249
    invoke-interface {v7, v5, v0, v9, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    check-cast v0, Lxhd;

    .line 254
    .line 255
    const-string v5, "perform() : %s : %s : Failed to acquire LM"

    .line 256
    .line 257
    iget v7, v2, Lzin;->e:I

    .line 258
    .line 259
    invoke-static {v7}, Lzim;->b(I)Lzim;

    .line 260
    .line 261
    .line 262
    move-result-object v7

    .line 263
    if-nez v7, :cond_5

    .line 264
    .line 265
    sget-object v7, Lzim;->a:Lzim;

    .line 266
    .line 267
    :cond_5
    invoke-virtual/range {p0 .. p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 268
    .line 269
    .line 270
    move-result-object v8

    .line 271
    invoke-virtual {v8}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v8

    .line 275
    invoke-interface {v0, v5, v7, v8}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 276
    .line 277
    .line 278
    goto :goto_3

    .line 279
    :cond_6
    move-object/from16 v6, p0

    .line 280
    .line 281
    invoke-virtual {v6, v2, v4}, Lgbt;->a(Lzin;Lcom/google/android/keyboard/client/delight5/DynamicLm;)V

    .line 282
    .line 283
    .line 284
    sget-object v9, Lgbt;->a:Lxhg;

    .line 285
    .line 286
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 287
    .line 288
    .line 289
    move-result-object v9

    .line 290
    check-cast v9, Lxhd;

    .line 291
    .line 292
    const/16 v10, 0x2b

    .line 293
    .line 294
    invoke-interface {v9, v5, v0, v10, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    check-cast v0, Lxhd;

    .line 299
    .line 300
    const-string v5, "perform() : %s : %s : Completed"

    .line 301
    .line 302
    iget v8, v2, Lzin;->e:I

    .line 303
    .line 304
    invoke-static {v8}, Lzim;->b(I)Lzim;

    .line 305
    .line 306
    .line 307
    move-result-object v8

    .line 308
    if-nez v8, :cond_7

    .line 309
    .line 310
    sget-object v8, Lzim;->a:Lzim;

    .line 311
    .line 312
    :cond_7
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 313
    .line 314
    .line 315
    move-result-object v6

    .line 316
    invoke-virtual {v6}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v6

    .line 320
    invoke-interface {v0, v5, v8, v6}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 321
    .line 322
    .line 323
    if-eqz v3, :cond_8

    .line 324
    .line 325
    invoke-virtual/range {p1 .. p2}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->H(Lzin;)V

    .line 326
    .line 327
    .line 328
    :cond_8
    move v6, v7

    .line 329
    :goto_3
    return v6

    .line 330
    :catchall_0
    move-exception v0

    .line 331
    goto :goto_4

    .line 332
    :catchall_1
    move-exception v0

    .line 333
    const/4 v4, 0x0

    .line 334
    :goto_4
    if-eqz v4, :cond_9

    .line 335
    .line 336
    if-eqz v3, :cond_9

    .line 337
    .line 338
    invoke-virtual/range {p1 .. p2}, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->H(Lzin;)V

    .line 339
    .line 340
    .line 341
    :cond_9
    throw v0
.end method

.method protected c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
