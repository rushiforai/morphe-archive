.class public final synthetic Ljnk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljnk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljnk;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 6

    .line 1
    iget v0, p0, Ljnk;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x0

    .line 5
    const-string v3, ""

    .line 6
    .line 7
    const/4 v4, 0x1

    .line 8
    packed-switch v0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 12
    .line 13
    sget-object v0, Ljzw;->e:Ljzw;

    .line 14
    .line 15
    new-array v1, v2, [Ljava/lang/Object;

    .line 16
    .line 17
    check-cast p0, Ljzv;

    .line 18
    .line 19
    iget-object p0, p0, Ljzv;->c:Lqhw;

    .line 20
    .line 21
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    return-void

    .line 25
    :pswitch_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 30
    .line 31
    .line 32
    move-result-wide v0

    .line 33
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast p0, Ljzu;

    .line 36
    .line 37
    iput-wide v0, p0, Ljzu;->d:J

    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_1
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast p0, Ljyv;

    .line 43
    .line 44
    iget-object p0, p0, Ljyv;->a:Ljyw;

    .line 45
    .line 46
    invoke-virtual {p0}, Ljyw;->c()V

    .line 47
    .line 48
    .line 49
    return-void

    .line 50
    :pswitch_2
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast p0, Ljye;

    .line 53
    .line 54
    iget-boolean v0, p0, Ljye;->b:Z

    .line 55
    .line 56
    if-nez v0, :cond_0

    .line 57
    .line 58
    invoke-virtual {p0}, Ljye;->a()V

    .line 59
    .line 60
    .line 61
    return-void

    .line 62
    :pswitch_3
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Ljuf;

    .line 65
    .line 66
    invoke-virtual {p0}, Ljuf;->l()V

    .line 67
    .line 68
    .line 69
    return-void

    .line 70
    :pswitch_4
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast p0, Ljuf;

    .line 73
    .line 74
    iget-object v0, p0, Ljuf;->p:Lhbm;

    .line 75
    .line 76
    new-instance v1, Lhbl;

    .line 77
    .line 78
    invoke-direct {v1, v0}, Lhbl;-><init>(Lhbm;)V

    .line 79
    .line 80
    .line 81
    iget-object v0, v0, Lhbm;->b:Lwyx;

    .line 82
    .line 83
    iget-object v3, p0, Ljuf;->G:Ldis;

    .line 84
    .line 85
    invoke-virtual {v1, v0, v3}, Lhbl;->i(Ljava/util/List;Ldis;)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v1}, Lhbl;->a()Lhbm;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    invoke-virtual {p0, v0, v2, v4, v2}, Ljuf;->s(Lhbm;IZZ)V

    .line 93
    .line 94
    .line 95
    return-void

    .line 96
    :pswitch_5
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast p0, Ljty;

    .line 99
    .line 100
    invoke-virtual {p0, v3}, Ljty;->b(Ljava/lang/String;)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {p0, v3}, Ljty;->e(Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    iget-object p0, p0, Ljty;->c:Ljuf;

    .line 107
    .line 108
    invoke-virtual {p0}, Ljuf;->n()V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_6
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p0, Ljty;

    .line 115
    .line 116
    iget-object v0, p0, Ljty;->c:Ljuf;

    .line 117
    .line 118
    iget-object v0, v0, Ljuf;->t:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {p0, v0}, Ljty;->b(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    :pswitch_7
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Ljtx;

    .line 127
    .line 128
    invoke-virtual {p0}, Ljtx;->c()V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :pswitch_8
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 133
    .line 134
    check-cast p0, Ljtx;

    .line 135
    .line 136
    iput-boolean v4, p0, Ljtx;->g:Z

    .line 137
    .line 138
    invoke-virtual {p0, v3}, Ljtx;->b(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {p0, v3}, Ljtx;->e(Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    sget-object v0, Lgyn;->D:Lgyn;

    .line 145
    .line 146
    sget-object v3, Lxqp;->a:Lxqp;

    .line 147
    .line 148
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 149
    .line 150
    .line 151
    move-result-object v3

    .line 152
    invoke-virtual {v3}, Laawz;->O()V

    .line 153
    .line 154
    .line 155
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 156
    .line 157
    check-cast v5, Lxqp;

    .line 158
    .line 159
    iput v1, v5, Lxqp;->c:I

    .line 160
    .line 161
    iget v1, v5, Lxqp;->b:I

    .line 162
    .line 163
    or-int/2addr v1, v4

    .line 164
    iput v1, v5, Lxqp;->b:I

    .line 165
    .line 166
    sget-object v1, Lxqo;->c:Lxqo;

    .line 167
    .line 168
    invoke-virtual {v3}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast v5, Lxqp;

    .line 174
    .line 175
    iget v1, v1, Lxqo;->w:I

    .line 176
    .line 177
    iput v1, v5, Lxqp;->d:I

    .line 178
    .line 179
    iget v1, v5, Lxqp;->b:I

    .line 180
    .line 181
    or-int/lit8 v1, v1, 0x2

    .line 182
    .line 183
    iput v1, v5, Lxqp;->b:I

    .line 184
    .line 185
    sget-object v1, Lxqm;->N:Lxqm;

    .line 186
    .line 187
    invoke-virtual {v3}, Laawz;->O()V

    .line 188
    .line 189
    .line 190
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 191
    .line 192
    check-cast v5, Lxqp;

    .line 193
    .line 194
    iget v1, v1, Lxqm;->T:I

    .line 195
    .line 196
    iput v1, v5, Lxqp;->g:I

    .line 197
    .line 198
    iget v1, v5, Lxqp;->b:I

    .line 199
    .line 200
    or-int/lit8 v1, v1, 0x20

    .line 201
    .line 202
    iput v1, v5, Lxqp;->b:I

    .line 203
    .line 204
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 205
    .line 206
    .line 207
    move-result-object v1

    .line 208
    new-array v3, v4, [Ljava/lang/Object;

    .line 209
    .line 210
    aput-object v1, v3, v2

    .line 211
    .line 212
    iget-object p0, p0, Ljtx;->d:Lqhw;

    .line 213
    .line 214
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 215
    .line 216
    .line 217
    return-void

    .line 218
    :pswitch_9
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 219
    .line 220
    sget-object v0, Lnev;->a:Lnev;

    .line 221
    .line 222
    check-cast p0, Ljto;

    .line 223
    .line 224
    invoke-virtual {p0, v0}, Ljto;->h(Lnev;)V

    .line 225
    .line 226
    .line 227
    sget-object v0, Lxqm;->M:Lxqm;

    .line 228
    .line 229
    sget-object v1, Lxqo;->c:Lxqo;

    .line 230
    .line 231
    invoke-virtual {p0, v0, v1}, Ljto;->g(Lxqm;Lxqo;)V

    .line 232
    .line 233
    .line 234
    goto :goto_0

    .line 235
    :pswitch_a
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 236
    .line 237
    check-cast p0, Ljto;

    .line 238
    .line 239
    invoke-virtual {p0, v1}, Ljto;->p(I)V

    .line 240
    .line 241
    .line 242
    goto :goto_0

    .line 243
    :pswitch_b
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 244
    .line 245
    check-cast p0, Ljte;

    .line 246
    .line 247
    invoke-virtual {p0}, Ljte;->d()V

    .line 248
    .line 249
    .line 250
    goto :goto_0

    .line 251
    :pswitch_c
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 252
    .line 253
    check-cast p0, Ljte;

    .line 254
    .line 255
    invoke-virtual {p0, v3}, Ljte;->b(Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {p0, v3}, Ljte;->f(Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    goto :goto_0

    .line 262
    :pswitch_d
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p0, Ljso;

    .line 265
    .line 266
    iget-object v0, p0, Ljso;->q:Lhbm;

    .line 267
    .line 268
    new-instance v1, Lhbl;

    .line 269
    .line 270
    invoke-direct {v1, v0}, Lhbl;-><init>(Lhbm;)V

    .line 271
    .line 272
    .line 273
    iget-object v0, v0, Lhbm;->b:Lwyx;

    .line 274
    .line 275
    iget-object v2, p0, Ljso;->y:Ldis;

    .line 276
    .line 277
    invoke-virtual {v1, v0, v2}, Lhbl;->i(Ljava/util/List;Ldis;)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v1}, Lhbl;->a()Lhbm;

    .line 281
    .line 282
    .line 283
    move-result-object v0

    .line 284
    invoke-virtual {p0, v0, v4, v4}, Ljso;->l(Lhbm;IZ)V

    .line 285
    .line 286
    .line 287
    goto :goto_0

    .line 288
    :pswitch_e
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast p0, Ljrv;

    .line 291
    .line 292
    iget-object p0, p0, Ljrv;->a:Ljrx;

    .line 293
    .line 294
    invoke-virtual {p0}, Ljrx;->ag()V

    .line 295
    .line 296
    .line 297
    goto :goto_0

    .line 298
    :pswitch_f
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 299
    .line 300
    check-cast p0, Ljrx;

    .line 301
    .line 302
    invoke-virtual {p0}, Ljrx;->ag()V

    .line 303
    .line 304
    .line 305
    goto :goto_0

    .line 306
    :pswitch_10
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 307
    .line 308
    check-cast p0, Ljrp;

    .line 309
    .line 310
    iget-object v0, p0, Ljrp;->b:Lwyx;

    .line 311
    .line 312
    iget-object v1, p0, Ljrp;->a:Lreh;

    .line 313
    .line 314
    invoke-virtual {v1, v0}, Lreh;->S(Ljava/lang/Iterable;)V

    .line 315
    .line 316
    .line 317
    iput-boolean v4, p0, Ljrp;->c:Z

    .line 318
    .line 319
    goto :goto_0

    .line 320
    :pswitch_11
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 321
    .line 322
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;

    .line 323
    .line 324
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/EditableKeyboard;->V()V

    .line 325
    .line 326
    .line 327
    goto :goto_0

    .line 328
    :pswitch_12
    iget-object p0, p0, Ljnk;->a:Ljava/lang/Object;

    .line 329
    .line 330
    move-object v0, p0

    .line 331
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 332
    .line 333
    iget-boolean v0, v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 334
    .line 335
    if-eqz v0, :cond_0

    .line 336
    .line 337
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;

    .line 338
    .line 339
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->j:Lpqu;

    .line 340
    .line 341
    if-eqz v0, :cond_0

    .line 342
    .line 343
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/keyboard/SearchKeyboard;->z:Lpnq;

    .line 344
    .line 345
    invoke-interface {p0}, Lpnq;->f()I

    .line 346
    .line 347
    .line 348
    move-result p0

    .line 349
    invoke-virtual {v0, p0}, Lpqu;->s(I)V

    .line 350
    .line 351
    .line 352
    :cond_0
    :goto_0
    return-void

    .line 353
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
