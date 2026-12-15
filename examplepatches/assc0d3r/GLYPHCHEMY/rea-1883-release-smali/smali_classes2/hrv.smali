.class public final Lhrv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;

.field final synthetic e:Ljava/lang/Object;

.field final synthetic f:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lhsa;Lycb;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lovu;Lqib;I)V
    .locals 0

    .line 1
    iput p7, p0, Lhrv;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lhrv;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lhrv;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p4, p0, Lhrv;->c:Ljava/lang/Object;

    .line 8
    .line 9
    iput-object p5, p0, Lhrv;->d:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p6, p0, Lhrv;->e:Ljava/lang/Object;

    .line 12
    .line 13
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lhrv;->f:Ljava/lang/Object;

    .line 17
    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public constructor <init>(Liqx;Lycb;Lrco;Ljava/lang/String;Ljava/lang/Runnable;Lj$/time/Instant;I)V
    .locals 0

    .line 23
    iput p7, p0, Lhrv;->$cid:I

    iput-object p2, p0, Lhrv;->e:Ljava/lang/Object;

    iput-object p3, p0, Lhrv;->d:Ljava/lang/Object;

    iput-object p4, p0, Lhrv;->b:Ljava/lang/Object;

    iput-object p5, p0, Lhrv;->c:Ljava/lang/Object;

    iput-object p6, p0, Lhrv;->a:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lhrv;->f:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Ljava/util/concurrent/atomic/AtomicBoolean;Lbdi;Lpgo;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)V
    .locals 0

    .line 22
    iput p7, p0, Lhrv;->$cid:I

    iput-object p1, p0, Lhrv;->b:Ljava/lang/Object;

    iput-object p2, p0, Lhrv;->f:Ljava/lang/Object;

    iput-object p3, p0, Lhrv;->d:Ljava/lang/Object;

    iput-object p4, p0, Lhrv;->c:Ljava/lang/Object;

    iput-object p5, p0, Lhrv;->a:Ljava/lang/Object;

    iput-object p6, p0, Lhrv;->e:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 13

    .line 1
    iget v1, p0, Lhrv;->$cid:I

    .line 2
    .line 3
    const/4 v2, 0x0

    .line 4
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v3

    .line 8
    if-eqz v1, :cond_9

    .line 9
    .line 10
    const/4 v4, 0x1

    .line 11
    if-eq v1, v4, :cond_7

    .line 12
    .line 13
    iget-object v1, p0, Lhrv;->a:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    invoke-static {v1, v5}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    iget-object v5, p0, Lhrv;->e:Ljava/lang/Object;

    .line 24
    .line 25
    iget-object v6, p0, Lhrv;->f:Ljava/lang/Object;

    .line 26
    .line 27
    move-object v9, v6

    .line 28
    check-cast v9, Liqx;

    .line 29
    .line 30
    iget-object v6, v9, Liqx;->p:Lycb;

    .line 31
    .line 32
    const/4 v8, 0x3

    .line 33
    const/4 v10, 0x2

    .line 34
    const/4 v11, 0x4

    .line 35
    if-eq v6, v5, :cond_0

    .line 36
    .line 37
    iget-object v0, v9, Liqx;->i:Lqhw;

    .line 38
    .line 39
    sget-object v5, Lisg;->f:Lisg;

    .line 40
    .line 41
    new-array v6, v11, [Ljava/lang/Object;

    .line 42
    .line 43
    sget-object v7, Lovw;->d:Lovw;

    .line 44
    .line 45
    aput-object v7, v6, v2

    .line 46
    .line 47
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 48
    .line 49
    aput-object v2, v6, v4

    .line 50
    .line 51
    aput-object v3, v6, v10

    .line 52
    .line 53
    aput-object v1, v6, v8

    .line 54
    .line 55
    invoke-interface {v0, v5, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    return-void

    .line 59
    :cond_0
    invoke-static {v9}, Liqx;->H(Liqx;)V

    .line 60
    .line 61
    .line 62
    instance-of v5, p1, Lacdj;

    .line 63
    .line 64
    if-eqz v5, :cond_5

    .line 65
    .line 66
    move-object v5, p1

    .line 67
    check-cast v5, Lacdj;

    .line 68
    .line 69
    sget-object v6, Lacdd;->a:Lacdd;

    .line 70
    .line 71
    iget-object v5, v5, Lacdj;->a:Lacdg;

    .line 72
    .line 73
    iget-object v5, v5, Lacdg;->o:Lacdd;

    .line 74
    .line 75
    invoke-virtual {v5}, Lacdd;->ordinal()I

    .line 76
    .line 77
    .line 78
    move-result v5

    .line 79
    if-eqz v5, :cond_4

    .line 80
    .line 81
    if-eq v5, v4, :cond_3

    .line 82
    .line 83
    if-eq v5, v10, :cond_2

    .line 84
    .line 85
    if-eq v5, v11, :cond_1

    .line 86
    .line 87
    const/16 v6, 0xe

    .line 88
    .line 89
    if-ne v5, v6, :cond_6

    .line 90
    .line 91
    :cond_1
    sget-object v5, Lovw;->e:Lovw;

    .line 92
    .line 93
    goto :goto_0

    .line 94
    :cond_2
    sget-object v5, Lovw;->f:Lovw;

    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_3
    sget-object v5, Lovw;->d:Lovw;

    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_4
    sget-object v5, Lovw;->a:Lovw;

    .line 101
    .line 102
    goto :goto_0

    .line 103
    :cond_5
    instance-of v5, p1, Ljava/util/concurrent/CancellationException;

    .line 104
    .line 105
    if-eqz v5, :cond_6

    .line 106
    .line 107
    sget-object v5, Lovw;->d:Lovw;

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_6
    sget-object v5, Lovw;->f:Lovw;

    .line 111
    .line 112
    :goto_0
    iget-object v6, v9, Liqx;->i:Lqhw;

    .line 113
    .line 114
    sget-object v12, Lisg;->f:Lisg;

    .line 115
    .line 116
    new-array v11, v11, [Ljava/lang/Object;

    .line 117
    .line 118
    aput-object v5, v11, v2

    .line 119
    .line 120
    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 121
    .line 122
    aput-object v2, v11, v4

    .line 123
    .line 124
    aput-object v3, v11, v10

    .line 125
    .line 126
    aput-object v1, v11, v8

    .line 127
    .line 128
    invoke-interface {v6, v12, v11}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 129
    .line 130
    .line 131
    sget-object v1, Liqx;->a:Lxhg;

    .line 132
    .line 133
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object v1

    .line 137
    const/16 v6, 0x4c2

    .line 138
    .line 139
    const-string v7, "GenAiVoiceEditManagerImpl.java"

    .line 140
    .line 141
    const-string v2, "SmartEdit: Failed to get result from SmartEdit llm: %s [SDG]"

    .line 142
    .line 143
    const-string v4, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl$2"

    .line 144
    .line 145
    move-object v3, v5

    .line 146
    const-string v5, "onFailure"

    .line 147
    .line 148
    move-object v8, p1

    .line 149
    invoke-static/range {v1 .. v8}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 150
    .line 151
    .line 152
    iget-object v1, p0, Lhrv;->d:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast v1, Lrco;

    .line 155
    .line 156
    iget-object v2, v1, Lrco;->a:Lxtw;

    .line 157
    .line 158
    invoke-virtual {v9, v3, v2}, Liqx;->u(Lovw;Lxtw;)V

    .line 159
    .line 160
    .line 161
    iget-object v2, p0, Lhrv;->b:Ljava/lang/Object;

    .line 162
    .line 163
    iget-object v1, v1, Lrco;->c:Lpgo;

    .line 164
    .line 165
    check-cast v2, Ljava/lang/String;

    .line 166
    .line 167
    invoke-virtual {v9, v1, v2}, Liqx;->y(Lpgo;Ljava/lang/String;)V

    .line 168
    .line 169
    .line 170
    iget-object v0, p0, Lhrv;->c:Ljava/lang/Object;

    .line 171
    .line 172
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :cond_7
    iget-object v1, p0, Lhrv;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 179
    .line 180
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 181
    .line 182
    .line 183
    move-result v1

    .line 184
    if-eqz v1, :cond_8

    .line 185
    .line 186
    iget-object v0, p0, Lhrv;->f:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast v0, Lbdi;

    .line 189
    .line 190
    invoke-virtual {v0}, Lbdi;->c()Z

    .line 191
    .line 192
    .line 193
    return-void

    .line 194
    :cond_8
    sget-object v1, Lfkd;->a:Lxhg;

    .line 195
    .line 196
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    const/16 v5, 0x282

    .line 201
    .line 202
    const-string v6, "JetsonLiteHandler.java"

    .line 203
    .line 204
    const-string v2, "LlmService failed. Falling back to raw text."

    .line 205
    .line 206
    const-string v3, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteHandler$4"

    .line 207
    .line 208
    const-string v4, "onFailure"

    .line 209
    .line 210
    move-object v7, p1

    .line 211
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 212
    .line 213
    .line 214
    iget-object v1, p0, Lhrv;->f:Ljava/lang/Object;

    .line 215
    .line 216
    iget-object v2, p0, Lhrv;->d:Ljava/lang/Object;

    .line 217
    .line 218
    iget-object v0, p0, Lhrv;->c:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v0, Ljava/lang/String;

    .line 221
    .line 222
    check-cast v2, Lpgo;

    .line 223
    .line 224
    invoke-static {v2, v0}, Lfkd;->h(Lpgo;Ljava/lang/String;)Ldir;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    check-cast v1, Lbdi;

    .line 229
    .line 230
    invoke-virtual {v1, v0}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    return-void

    .line 234
    :cond_9
    iget-object v1, p0, Lhrv;->a:Ljava/lang/Object;

    .line 235
    .line 236
    invoke-interface {v1, v2}, Lycb;->cancel(Z)Z

    .line 237
    .line 238
    .line 239
    new-instance v1, Lhro;

    .line 240
    .line 241
    const/4 v2, 0x7

    .line 242
    invoke-direct {v1, v2}, Lhro;-><init>(I)V

    .line 243
    .line 244
    .line 245
    invoke-static {v1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 246
    .line 247
    .line 248
    sget-object v1, Lhsa;->a:Lxhg;

    .line 249
    .line 250
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 251
    .line 252
    .line 253
    move-result-object v1

    .line 254
    const/16 v5, 0x40f

    .line 255
    .line 256
    const-string v6, "WritingToolsPanelInnerController.java"

    .line 257
    .line 258
    const-string v2, "Failed to get result from llm."

    .line 259
    .line 260
    const-string v3, "com/google/android/apps/inputmethod/libs/jarvis/WritingToolsPanelInnerController$7"

    .line 261
    .line 262
    const-string v4, "onFailure"

    .line 263
    .line 264
    move-object v7, p1

    .line 265
    invoke-static/range {v1 .. v7}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 266
    .line 267
    .line 268
    instance-of v1, p1, Ljava/util/concurrent/TimeoutException;

    .line 269
    .line 270
    if-eqz v1, :cond_a

    .line 271
    .line 272
    iget-object v1, p0, Lhrv;->f:Ljava/lang/Object;

    .line 273
    .line 274
    sget-object v2, Lovw;->e:Lovw;

    .line 275
    .line 276
    check-cast v1, Lhsa;

    .line 277
    .line 278
    invoke-virtual {v1, v2}, Lhsa;->f(Lovw;)V

    .line 279
    .line 280
    .line 281
    goto :goto_2

    .line 282
    :cond_a
    instance-of v1, p1, Ljava/util/concurrent/CancellationException;

    .line 283
    .line 284
    iget-object v2, p0, Lhrv;->f:Ljava/lang/Object;

    .line 285
    .line 286
    if-eqz v1, :cond_e

    .line 287
    .line 288
    check-cast v2, Lhsa;

    .line 289
    .line 290
    iget-object v1, v2, Lhsa;->d:Lhrf;

    .line 291
    .line 292
    invoke-virtual {v2}, Lhsa;->o()Z

    .line 293
    .line 294
    .line 295
    move-result v3

    .line 296
    if-eqz v3, :cond_b

    .line 297
    .line 298
    sget-object v1, Lovw;->u:Lovw;

    .line 299
    .line 300
    iput-object v1, v2, Lhsa;->o:Lovw;

    .line 301
    .line 302
    goto :goto_2

    .line 303
    :cond_b
    iget-object v3, v2, Lhsa;->F:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 304
    .line 305
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 306
    .line 307
    .line 308
    move-result v3

    .line 309
    if-nez v3, :cond_c

    .line 310
    .line 311
    iget-object v1, p0, Lhrv;->e:Ljava/lang/Object;

    .line 312
    .line 313
    sget-object v3, Lhxk;->b:Lhxk;

    .line 314
    .line 315
    invoke-interface {v1, v3}, Lqib;->c(Lqif;)V

    .line 316
    .line 317
    .line 318
    goto :goto_1

    .line 319
    :cond_c
    if-eqz v1, :cond_d

    .line 320
    .line 321
    iget-object v1, v1, Lhrf;->t:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 322
    .line 323
    invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 324
    .line 325
    .line 326
    move-result v1

    .line 327
    if-nez v1, :cond_d

    .line 328
    .line 329
    iget-object v1, p0, Lhrv;->e:Ljava/lang/Object;

    .line 330
    .line 331
    sget-object v3, Lhxk;->c:Lhxk;

    .line 332
    .line 333
    invoke-interface {v1, v3}, Lqib;->c(Lqif;)V

    .line 334
    .line 335
    .line 336
    goto :goto_1

    .line 337
    :cond_d
    iget-object v1, p0, Lhrv;->e:Ljava/lang/Object;

    .line 338
    .line 339
    invoke-interface {v1}, Lqib;->b()V

    .line 340
    .line 341
    .line 342
    :goto_1
    sget-object v1, Lovw;->d:Lovw;

    .line 343
    .line 344
    iput-object v1, v2, Lhsa;->o:Lovw;

    .line 345
    .line 346
    goto :goto_2

    .line 347
    :cond_e
    sget-object v1, Lovw;->f:Lovw;

    .line 348
    .line 349
    check-cast v2, Lhsa;

    .line 350
    .line 351
    invoke-virtual {v2, v1}, Lhsa;->f(Lovw;)V

    .line 352
    .line 353
    .line 354
    :goto_2
    iget-object v1, p0, Lhrv;->f:Ljava/lang/Object;

    .line 355
    .line 356
    check-cast v1, Lhsa;

    .line 357
    .line 358
    iget-object v2, v1, Lhsa;->t:Lrco;

    .line 359
    .line 360
    iget-object v2, v2, Lrco;->a:Lxtw;

    .line 361
    .line 362
    iget-object v0, p0, Lhrv;->d:Ljava/lang/Object;

    .line 363
    .line 364
    iget-object v3, v1, Lhsa;->o:Lovw;

    .line 365
    .line 366
    iget-object v1, v1, Lhsa;->p:Lqhw;

    .line 367
    .line 368
    check-cast v0, Lovu;

    .line 369
    .line 370
    invoke-static {v1, v2, v3, v0}, Lhsu;->a(Lqhw;Lxtw;Lovw;Lovu;)V

    .line 371
    .line 372
    .line 373
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 12

    .line 1
    iget v0, p0, Lhrv;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    const/4 v3, 0x0

    .line 6
    if-eqz v0, :cond_6

    .line 7
    .line 8
    const-string v4, "onSuccess"

    .line 9
    .line 10
    if-eq v0, v2, :cond_2

    .line 11
    .line 12
    iget-object v0, p0, Lhrv;->e:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v1, p0, Lhrv;->f:Ljava/lang/Object;

    .line 15
    .line 16
    check-cast p1, Lovv;

    .line 17
    .line 18
    check-cast v1, Liqx;

    .line 19
    .line 20
    iget-object v3, v1, Liqx;->p:Lycb;

    .line 21
    .line 22
    if-ne v3, v0, :cond_11

    .line 23
    .line 24
    invoke-static {v1}, Liqx;->H(Liqx;)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p1, Lovv;->h:Lovw;

    .line 28
    .line 29
    sget-object v3, Lovw;->a:Lovw;

    .line 30
    .line 31
    const-string v5, "GenAiVoiceEditManagerImpl.java"

    .line 32
    .line 33
    if-eq v0, v3, :cond_0

    .line 34
    .line 35
    sget-object p1, Liqx;->a:Lxhg;

    .line 36
    .line 37
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    check-cast p1, Lxhd;

    .line 42
    .line 43
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl$2"

    .line 44
    .line 45
    const/16 v3, 0x49d

    .line 46
    .line 47
    invoke-interface {p1, v2, v4, v3, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    check-cast p1, Lxhd;

    .line 52
    .line 53
    const-string v2, "SmartEdit: success but has error code: %s [SDG]"

    .line 54
    .line 55
    invoke-interface {p1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    iget-object p1, p0, Lhrv;->d:Ljava/lang/Object;

    .line 59
    .line 60
    check-cast p1, Lrco;

    .line 61
    .line 62
    iget-object v2, p1, Lrco;->a:Lxtw;

    .line 63
    .line 64
    invoke-virtual {v1, v0, v2}, Liqx;->u(Lovw;Lxtw;)V

    .line 65
    .line 66
    .line 67
    iget-object v0, p0, Lhrv;->b:Ljava/lang/Object;

    .line 68
    .line 69
    iget-object p1, p1, Lrco;->c:Lpgo;

    .line 70
    .line 71
    check-cast v0, Ljava/lang/String;

    .line 72
    .line 73
    invoke-virtual {v1, p1, v0}, Liqx;->y(Lpgo;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_0
    iget-object v0, p0, Lhrv;->d:Ljava/lang/Object;

    .line 78
    .line 79
    iget-object v7, p0, Lhrv;->b:Ljava/lang/Object;

    .line 80
    .line 81
    iget-object v8, p1, Lovv;->b:Ljava/lang/String;

    .line 82
    .line 83
    iget-object p1, p1, Lovv;->g:Ljava/lang/String;

    .line 84
    .line 85
    iget-object v6, v1, Liqx;->f:Lhem;

    .line 86
    .line 87
    if-eqz v6, :cond_1

    .line 88
    .line 89
    check-cast v0, Lrco;

    .line 90
    .line 91
    iget-object v0, v0, Lrco;->c:Lpgo;

    .line 92
    .line 93
    new-instance v9, Lfcm;

    .line 94
    .line 95
    const/16 v3, 0xa

    .line 96
    .line 97
    invoke-direct {v9, v3}, Lfcm;-><init>(I)V

    .line 98
    .line 99
    .line 100
    iget-object v1, v1, Liqx;->e:Lhwf;

    .line 101
    .line 102
    invoke-interface {v1}, Lhwf;->e()I

    .line 103
    .line 104
    .line 105
    move-result v10

    .line 106
    invoke-static {}, Lphf;->d()Lskw;

    .line 107
    .line 108
    .line 109
    move-result-object v11

    .line 110
    invoke-interface/range {v6 .. v11}, Lhem;->e(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/util/function/Supplier;ILskw;)Landroid/text/Spannable;

    .line 111
    .line 112
    .line 113
    move-result-object v1

    .line 114
    invoke-interface {v6, v0, v7, v1, p1}, Lhem;->E(Lpgo;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    new-instance p1, Liqs;

    .line 118
    .line 119
    const/4 v0, 0x7

    .line 120
    invoke-direct {p1, v0}, Liqs;-><init>(I)V

    .line 121
    .line 122
    .line 123
    invoke-static {p1}, Lipw;->c(Ljava/util/function/Function;)V

    .line 124
    .line 125
    .line 126
    goto :goto_0

    .line 127
    :cond_1
    sget-object p1, Liqx;->a:Lxhg;

    .line 128
    .line 129
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 130
    .line 131
    .line 132
    move-result-object p1

    .line 133
    check-cast p1, Lxhd;

    .line 134
    .line 135
    const-string v0, "setResultText"

    .line 136
    .line 137
    const/16 v1, 0x5d8

    .line 138
    .line 139
    const-string v3, "com/google/android/apps/inputmethod/libs/nga/impl/input/GenAiVoiceEditManagerImpl"

    .line 140
    .line 141
    invoke-interface {p1, v3, v0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    check-cast p1, Lxhd;

    .line 146
    .line 147
    const-string v0, "GenAiEdit is unavailable to apply smart edit changes. [SDG]"

    .line 148
    .line 149
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    :goto_0
    invoke-static {v2}, Liqx;->J(I)V

    .line 153
    .line 154
    .line 155
    :goto_1
    iget-object p0, p0, Lhrv;->c:Ljava/lang/Object;

    .line 156
    .line 157
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 158
    .line 159
    .line 160
    return-void

    .line 161
    :cond_2
    check-cast p1, Leqs;

    .line 162
    .line 163
    iget-object v0, p0, Lhrv;->b:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 166
    .line 167
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 168
    .line 169
    .line 170
    move-result v0

    .line 171
    if-nez v0, :cond_5

    .line 172
    .line 173
    iget-object p1, p1, Leqs;->a:Lwyx;

    .line 174
    .line 175
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 176
    .line 177
    .line 178
    move-result v0

    .line 179
    const-string v2, "com/google/android/apps/inputmethod/libs/agenticdictation/lite/JetsonLiteHandler$4"

    .line 180
    .line 181
    const-string v5, "JetsonLiteHandler.java"

    .line 182
    .line 183
    if-nez v0, :cond_4

    .line 184
    .line 185
    invoke-virtual {p1, v3}, Lwyx;->get(I)Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p1

    .line 189
    check-cast p1, Leqp;

    .line 190
    .line 191
    iget v0, p1, Leqp;->c:I

    .line 192
    .line 193
    if-eqz v0, :cond_3

    .line 194
    .line 195
    sget-object p1, Lfkd;->a:Lxhg;

    .line 196
    .line 197
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p1

    .line 201
    check-cast p1, Lxhd;

    .line 202
    .line 203
    const/16 v1, 0x26b

    .line 204
    .line 205
    invoke-interface {p1, v2, v4, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object p1

    .line 209
    check-cast p1, Lxhd;

    .line 210
    .line 211
    const-string v1, "LlmService stopped with non-finish reason: %d. Falling back to raw text."

    .line 212
    .line 213
    invoke-interface {p1, v1, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 214
    .line 215
    .line 216
    iget-object p1, p0, Lhrv;->f:Ljava/lang/Object;

    .line 217
    .line 218
    iget-object v0, p0, Lhrv;->d:Ljava/lang/Object;

    .line 219
    .line 220
    iget-object p0, p0, Lhrv;->c:Ljava/lang/Object;

    .line 221
    .line 222
    check-cast p0, Ljava/lang/String;

    .line 223
    .line 224
    check-cast v0, Lpgo;

    .line 225
    .line 226
    invoke-static {v0, p0}, Lfkd;->h(Lpgo;Ljava/lang/String;)Ldir;

    .line 227
    .line 228
    .line 229
    move-result-object p0

    .line 230
    check-cast p1, Lbdi;

    .line 231
    .line 232
    invoke-virtual {p1, p0}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    return-void

    .line 236
    :cond_3
    iget-object p1, p1, Leqp;->a:Ljava/lang/String;

    .line 237
    .line 238
    iget-object v0, p0, Lhrv;->f:Ljava/lang/Object;

    .line 239
    .line 240
    iget-object v2, p0, Lhrv;->a:Ljava/lang/Object;

    .line 241
    .line 242
    iget-object p0, p0, Lhrv;->e:Ljava/lang/Object;

    .line 243
    .line 244
    new-instance v3, Ljava/lang/StringBuilder;

    .line 245
    .line 246
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 247
    .line 248
    .line 249
    check-cast v2, Ljava/lang/String;

    .line 250
    .line 251
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 252
    .line 253
    .line 254
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 255
    .line 256
    .line 257
    check-cast p0, Ljava/lang/String;

    .line 258
    .line 259
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 260
    .line 261
    .line 262
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    new-instance p1, Ldir;

    .line 267
    .line 268
    invoke-direct {p1, p0, v1}, Ldir;-><init>(Ljava/lang/Object;[B)V

    .line 269
    .line 270
    .line 271
    check-cast v0, Lbdi;

    .line 272
    .line 273
    invoke-virtual {v0, p1}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 274
    .line 275
    .line 276
    return-void

    .line 277
    :cond_4
    sget-object p1, Lfkd;->a:Lxhg;

    .line 278
    .line 279
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 280
    .line 281
    .line 282
    move-result-object p1

    .line 283
    check-cast p1, Lxhd;

    .line 284
    .line 285
    const/16 v0, 0x277

    .line 286
    .line 287
    invoke-interface {p1, v2, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 288
    .line 289
    .line 290
    move-result-object p1

    .line 291
    check-cast p1, Lxhd;

    .line 292
    .line 293
    const-string v0, "LlmService returned no responses. Falling back to raw text."

    .line 294
    .line 295
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    iget-object p1, p0, Lhrv;->f:Ljava/lang/Object;

    .line 299
    .line 300
    iget-object v0, p0, Lhrv;->d:Ljava/lang/Object;

    .line 301
    .line 302
    iget-object p0, p0, Lhrv;->c:Ljava/lang/Object;

    .line 303
    .line 304
    check-cast p0, Ljava/lang/String;

    .line 305
    .line 306
    check-cast v0, Lpgo;

    .line 307
    .line 308
    invoke-static {v0, p0}, Lfkd;->h(Lpgo;Ljava/lang/String;)Ldir;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    check-cast p1, Lbdi;

    .line 313
    .line 314
    invoke-virtual {p1, p0}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 315
    .line 316
    .line 317
    return-void

    .line 318
    :cond_5
    iget-object p0, p0, Lhrv;->f:Ljava/lang/Object;

    .line 319
    .line 320
    check-cast p0, Lbdi;

    .line 321
    .line 322
    invoke-virtual {p0}, Lbdi;->c()Z

    .line 323
    .line 324
    .line 325
    return-void

    .line 326
    :cond_6
    iget-object v0, p0, Lhrv;->a:Ljava/lang/Object;

    .line 327
    .line 328
    check-cast p1, Lwyx;

    .line 329
    .line 330
    invoke-interface {v0, v3}, Lycb;->cancel(Z)Z

    .line 331
    .line 332
    .line 333
    new-instance v0, Labs;

    .line 334
    .line 335
    const/16 v4, 0xe

    .line 336
    .line 337
    invoke-direct {v0, p1, v4}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 338
    .line 339
    .line 340
    invoke-static {v0}, Lipw;->c(Ljava/util/function/Function;)V

    .line 341
    .line 342
    .line 343
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 344
    .line 345
    .line 346
    move-result v0

    .line 347
    iget-object v4, p0, Lhrv;->f:Ljava/lang/Object;

    .line 348
    .line 349
    if-eqz v0, :cond_7

    .line 350
    .line 351
    sget-object p0, Lovw;->b:Lovw;

    .line 352
    .line 353
    check-cast v4, Lhsa;

    .line 354
    .line 355
    invoke-virtual {v4, p0}, Lhsa;->f(Lovw;)V

    .line 356
    .line 357
    .line 358
    invoke-virtual {v4}, Lhsa;->b()Lovu;

    .line 359
    .line 360
    .line 361
    move-result-object p0

    .line 362
    iput-object p0, v4, Lhsa;->m:Lovu;

    .line 363
    .line 364
    return-void

    .line 365
    :cond_7
    iget-object v0, p0, Lhrv;->b:Ljava/lang/Object;

    .line 366
    .line 367
    iget-object v5, p0, Lhrv;->c:Ljava/lang/Object;

    .line 368
    .line 369
    check-cast v4, Lhsa;

    .line 370
    .line 371
    iget v6, v4, Lhsa;->G:I

    .line 372
    .line 373
    const/4 v7, 0x3

    .line 374
    if-eq v6, v7, :cond_10

    .line 375
    .line 376
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 377
    .line 378
    .line 379
    move-result v6

    .line 380
    if-eqz v6, :cond_8

    .line 381
    .line 382
    sget-object v6, Lovw;->b:Lovw;

    .line 383
    .line 384
    invoke-virtual {v4, v6}, Lhsa;->f(Lovw;)V

    .line 385
    .line 386
    .line 387
    :cond_8
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 388
    .line 389
    .line 390
    move-result v6

    .line 391
    if-ne v6, v2, :cond_9

    .line 392
    .line 393
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object v2

    .line 397
    check-cast v2, Lovv;

    .line 398
    .line 399
    iget-object v2, v2, Lovv;->h:Lovw;

    .line 400
    .line 401
    sget-object v6, Lovw;->a:Lovw;

    .line 402
    .line 403
    if-eq v2, v6, :cond_9

    .line 404
    .line 405
    invoke-interface {p1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object v0

    .line 409
    check-cast v0, Lovv;

    .line 410
    .line 411
    iget-object v0, v0, Lovv;->h:Lovw;

    .line 412
    .line 413
    invoke-virtual {v4, v0}, Lhsa;->f(Lovw;)V

    .line 414
    .line 415
    .line 416
    goto/16 :goto_6

    .line 417
    .line 418
    :cond_9
    sget-object v2, Lovw;->a:Lovw;

    .line 419
    .line 420
    iput-object v2, v4, Lhsa;->o:Lovw;

    .line 421
    .line 422
    iget v2, v4, Lhsa;->G:I

    .line 423
    .line 424
    sget-object v6, Lhrz;->c:Lhrz;

    .line 425
    .line 426
    invoke-virtual {v4, v2, v6}, Lhsa;->w(ILhrz;)V

    .line 427
    .line 428
    .line 429
    iget-object v2, v4, Lhsa;->d:Lhrf;

    .line 430
    .line 431
    if-eqz v2, :cond_10

    .line 432
    .line 433
    iput-boolean v3, v2, Lhrf;->q:Z

    .line 434
    .line 435
    invoke-virtual {v2}, Lhrf;->B()V

    .line 436
    .line 437
    .line 438
    if-eqz v0, :cond_a

    .line 439
    .line 440
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    :cond_a
    iput-object v1, v2, Lhrf;->l:Ljava/lang/String;

    .line 445
    .line 446
    invoke-virtual {v2}, Lhrf;->C()V

    .line 447
    .line 448
    .line 449
    iget-object v0, v2, Lhrf;->f:Ljava/util/List;

    .line 450
    .line 451
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 452
    .line 453
    .line 454
    move-result v1

    .line 455
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 456
    .line 457
    .line 458
    move-result v6

    .line 459
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 460
    .line 461
    .line 462
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 463
    .line 464
    .line 465
    move-result-object v7

    .line 466
    new-instance v8, Lhfo;

    .line 467
    .line 468
    const/16 v9, 0x14

    .line 469
    .line 470
    invoke-direct {v8, v9}, Lhfo;-><init>(I)V

    .line 471
    .line 472
    .line 473
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 474
    .line 475
    .line 476
    move-result-object v7

    .line 477
    sget-object v8, Lwwd;->a:Lj$/util/stream/Collector;

    .line 478
    .line 479
    invoke-interface {v7, v8}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 480
    .line 481
    .line 482
    move-result-object v7

    .line 483
    check-cast v7, Ljava/util/Collection;

    .line 484
    .line 485
    invoke-interface {v0, v7}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 486
    .line 487
    .line 488
    invoke-static {v1, v6}, Ljava/lang/Math;->min(II)I

    .line 489
    .line 490
    .line 491
    move-result v0

    .line 492
    invoke-virtual {v2, v3, v0}, Ljx;->gT(II)V

    .line 493
    .line 494
    .line 495
    if-le v1, v6, :cond_b

    .line 496
    .line 497
    sub-int/2addr v1, v6

    .line 498
    invoke-virtual {v2, v6, v1}, Ljx;->gW(II)V

    .line 499
    .line 500
    .line 501
    goto :goto_2

    .line 502
    :cond_b
    if-ge v1, v6, :cond_c

    .line 503
    .line 504
    sub-int/2addr v6, v1

    .line 505
    invoke-virtual {v2, v1, v6}, Ljx;->gV(II)V

    .line 506
    .line 507
    .line 508
    :cond_c
    :goto_2
    iget-object v0, v2, Lhrf;->u:Lhsa;

    .line 509
    .line 510
    iget-object v1, v0, Lhsa;->d:Lhrf;

    .line 511
    .line 512
    if-eqz v1, :cond_d

    .line 513
    .line 514
    invoke-virtual {v1}, Lhrf;->gJ()I

    .line 515
    .line 516
    .line 517
    move-result v1

    .line 518
    goto :goto_3

    .line 519
    :cond_d
    move v1, v3

    .line 520
    :goto_3
    iget-object v6, v0, Lhsa;->v:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 521
    .line 522
    invoke-virtual {v6, v3}, Ljava/util/concurrent/atomic/AtomicInteger;->set(I)V

    .line 523
    .line 524
    .line 525
    iget-object v6, v0, Lhsa;->c:Landroid/support/v7/widget/RecyclerView;

    .line 526
    .line 527
    iget-object v6, v6, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 528
    .line 529
    invoke-virtual {v6, v3}, Lkd;->aj(I)V

    .line 530
    .line 531
    .line 532
    new-instance v6, Lhrp;

    .line 533
    .line 534
    invoke-direct {v6, v0, v1, v3}, Lhrp;-><init>(Ljava/lang/Object;II)V

    .line 535
    .line 536
    .line 537
    invoke-static {v6}, Lipw;->c(Ljava/util/function/Function;)V

    .line 538
    .line 539
    .line 540
    iput-boolean v3, v2, Lhrf;->k:Z

    .line 541
    .line 542
    if-nez v5, :cond_e

    .line 543
    .line 544
    const-string v0, ""

    .line 545
    .line 546
    goto :goto_4

    .line 547
    :cond_e
    invoke-interface {v5}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 548
    .line 549
    .line 550
    move-result-object v0

    .line 551
    :goto_4
    iput-object v0, v2, Lhrf;->m:Ljava/lang/String;

    .line 552
    .line 553
    iget-object v0, v2, Lhrf;->h:Lhye;

    .line 554
    .line 555
    invoke-virtual {v0}, Lhye;->a()V

    .line 556
    .line 557
    .line 558
    iget-object v0, v4, Lhsa;->d:Lhrf;

    .line 559
    .line 560
    iget v1, v4, Lhsa;->G:I

    .line 561
    .line 562
    const/4 v2, 0x2

    .line 563
    if-ne v1, v2, :cond_f

    .line 564
    .line 565
    sget-object v1, Lhpp;->c:Lhpp;

    .line 566
    .line 567
    goto :goto_5

    .line 568
    :cond_f
    sget-object v1, Lhpp;->a:Lhpp;

    .line 569
    .line 570
    :goto_5
    invoke-virtual {v0, v1}, Lhrf;->E(Lhpp;)V

    .line 571
    .line 572
    .line 573
    :cond_10
    :goto_6
    invoke-virtual {v4}, Lhsa;->b()Lovu;

    .line 574
    .line 575
    .line 576
    move-result-object v0

    .line 577
    iput-object v0, v4, Lhsa;->m:Lovu;

    .line 578
    .line 579
    iget-object v0, v4, Lhsa;->p:Lqhw;

    .line 580
    .line 581
    iget-object v1, v4, Lhsa;->t:Lrco;

    .line 582
    .line 583
    iget-object v1, v1, Lrco;->a:Lxtw;

    .line 584
    .line 585
    iget-object v2, v4, Lhsa;->o:Lovw;

    .line 586
    .line 587
    iget-object p0, p0, Lhrv;->d:Ljava/lang/Object;

    .line 588
    .line 589
    check-cast p0, Lovu;

    .line 590
    .line 591
    invoke-static {v0, v1, v2, p0, p1}, Lhsu;->b(Lqhw;Lxtw;Lovw;Lovu;Ljava/util/List;)V

    .line 592
    .line 593
    .line 594
    :cond_11
    return-void
.end method
