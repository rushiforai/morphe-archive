.class public final Lize;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lize;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 2

    .line 1
    iget p0, p0, Lize;->$cid:I

    .line 2
    .line 3
    const-string v0, "getMetrics(...)"

    .line 4
    .line 5
    const-string v1, "getApplicationContext(...)"

    .line 6
    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    new-instance p0, Lseg;

    .line 11
    .line 12
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    invoke-direct {p0, p1}, Lseg;-><init>(Lqhw;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :pswitch_0
    new-instance p0, Lsdu;

    .line 24
    .line 25
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :pswitch_1
    new-instance p0, Lroo;

    .line 30
    .line 31
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 32
    .line 33
    .line 34
    move-result-object p1

    .line 35
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-direct {p0, p1}, Lroo;-><init>(Landroid/content/Context;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :pswitch_2
    new-instance p0, Lrko;

    .line 43
    .line 44
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    invoke-direct {p0, p1}, Lrko;-><init>(Landroid/content/Context;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :pswitch_3
    new-instance p0, Lrau;

    .line 56
    .line 57
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :pswitch_4
    new-instance p0, Lqtg;

    .line 62
    .line 63
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    invoke-direct {p0, p1}, Lqtg;-><init>(Landroid/content/Context;)V

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :pswitch_5
    new-instance p0, Lopi;

    .line 75
    .line 76
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    invoke-direct {p0, p1}, Lopi;-><init>(Lqhw;)V

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :pswitch_6
    new-instance p0, Lkmr;

    .line 88
    .line 89
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-virtual {v0}, Llut;->s()Ljava/util/concurrent/Executor;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    invoke-static {p1}, Lnql;->a(Landroid/content/Context;)Llut;

    .line 105
    .line 106
    .line 107
    move-result-object v1

    .line 108
    invoke-virtual {v1}, Llut;->r()Lycf;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    invoke-direct {p0, p1, v0, v1}, Lkmr;-><init>(Landroid/content/Context;Ljava/util/concurrent/Executor;Lycf;)V

    .line 113
    .line 114
    .line 115
    goto :goto_0

    .line 116
    :pswitch_7
    new-instance p0, Lkme;

    .line 117
    .line 118
    invoke-direct {p0}, Lkme;-><init>()V

    .line 119
    .line 120
    .line 121
    goto :goto_0

    .line 122
    :pswitch_8
    new-instance p0, Lfhr;

    .line 123
    .line 124
    invoke-direct {p0}, Lfhr;-><init>()V

    .line 125
    .line 126
    .line 127
    goto :goto_0

    .line 128
    :pswitch_9
    new-instance p0, Lizd;

    .line 129
    .line 130
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 135
    .line 136
    .line 137
    invoke-direct {p0, p1}, Lizd;-><init>(Lqhw;)V

    .line 138
    .line 139
    .line 140
    :goto_0
    return-object p0

    .line 141
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 6

    .line 1
    iget p0, p0, Lize;->$cid:I

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    const-string v1, "applicationContext"

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x1

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    if-nez p1, :cond_b

    .line 13
    .line 14
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    goto/16 :goto_0

    .line 18
    .line 19
    :pswitch_0
    if-nez p1, :cond_0

    .line 20
    .line 21
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    :cond_0
    const-class p0, Lsdu;

    .line 25
    .line 26
    sget-object v0, Lqku;->b:Lqku;

    .line 27
    .line 28
    new-instance v1, Lqkt;

    .line 29
    .line 30
    const/16 v4, 0xe1

    .line 31
    .line 32
    invoke-direct {v1, v4, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 33
    .line 34
    .line 35
    sget-object p0, Lqkq;->a:Lxhg;

    .line 36
    .line 37
    new-instance p0, Lqkn;

    .line 38
    .line 39
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 40
    .line 41
    .line 42
    new-array v0, v3, [Lqpc;

    .line 43
    .line 44
    sget-object v3, Lpmd;->a:Lqpc;

    .line 45
    .line 46
    aput-object v3, v0, v2

    .line 47
    .line 48
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 49
    .line 50
    .line 51
    sget-object v0, Lsdq;->a:Lomd;

    .line 52
    .line 53
    invoke-virtual {v0, p1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 58
    .line 59
    .line 60
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 61
    .line 62
    new-instance p0, Lqkv;

    .line 63
    .line 64
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 65
    .line 66
    .line 67
    return-object p0

    .line 68
    :pswitch_1
    if-nez p1, :cond_1

    .line 69
    .line 70
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :cond_1
    const-class p0, Lroo;

    .line 74
    .line 75
    sget-object p1, Lqku;->c:Lqku;

    .line 76
    .line 77
    new-instance v0, Lqkt;

    .line 78
    .line 79
    const/16 v1, 0x182

    .line 80
    .line 81
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 82
    .line 83
    .line 84
    sget-object p0, Lqkq;->a:Lxhg;

    .line 85
    .line 86
    new-instance p0, Lqkn;

    .line 87
    .line 88
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 89
    .line 90
    .line 91
    new-array p1, v3, [Lqpc;

    .line 92
    .line 93
    sget-object v1, Lpmd;->b:Lqpc;

    .line 94
    .line 95
    aput-object v1, p1, v2

    .line 96
    .line 97
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 98
    .line 99
    .line 100
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 101
    .line 102
    new-instance p0, Lqkv;

    .line 103
    .line 104
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 105
    .line 106
    .line 107
    return-object p0

    .line 108
    :pswitch_2
    if-nez p1, :cond_2

    .line 109
    .line 110
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 111
    .line 112
    .line 113
    :cond_2
    const-class p0, Lrli;

    .line 114
    .line 115
    const-class p1, Lrko;

    .line 116
    .line 117
    sget-object v0, Lqku;->a:Lqku;

    .line 118
    .line 119
    new-instance v1, Lqkt;

    .line 120
    .line 121
    const/16 v4, 0xcc

    .line 122
    .line 123
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 124
    .line 125
    .line 126
    sget-object p0, Lqkq;->a:Lxhg;

    .line 127
    .line 128
    new-instance p0, Lqkn;

    .line 129
    .line 130
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 131
    .line 132
    .line 133
    new-array p1, v3, [Lqpc;

    .line 134
    .line 135
    sget-object v0, Lpmd;->a:Lqpc;

    .line 136
    .line 137
    aput-object v0, p1, v2

    .line 138
    .line 139
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 140
    .line 141
    .line 142
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 143
    .line 144
    new-instance p0, Lqkv;

    .line 145
    .line 146
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 147
    .line 148
    .line 149
    return-object p0

    .line 150
    :pswitch_3
    if-nez p1, :cond_3

    .line 151
    .line 152
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    :cond_3
    const-class p0, Lrau;

    .line 156
    .line 157
    sget-object v0, Lqku;->b:Lqku;

    .line 158
    .line 159
    new-instance v1, Lqkt;

    .line 160
    .line 161
    const/16 v4, 0xad

    .line 162
    .line 163
    invoke-direct {v1, v4, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 164
    .line 165
    .line 166
    sget-object p0, Lqkq;->a:Lxhg;

    .line 167
    .line 168
    new-instance p0, Lqkn;

    .line 169
    .line 170
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 171
    .line 172
    .line 173
    const v0, 0x7f140976

    .line 174
    .line 175
    .line 176
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    new-array p1, v3, [Lqpc;

    .line 184
    .line 185
    sget-object v0, Lnfk;->b:Lnfj;

    .line 186
    .line 187
    aput-object v0, p1, v2

    .line 188
    .line 189
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 190
    .line 191
    .line 192
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 193
    .line 194
    new-instance p0, Lqkv;

    .line 195
    .line 196
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 197
    .line 198
    .line 199
    return-object p0

    .line 200
    :pswitch_4
    if-nez p1, :cond_4

    .line 201
    .line 202
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    :cond_4
    const-class p0, Lqtg;

    .line 206
    .line 207
    sget-object p1, Lqku;->b:Lqku;

    .line 208
    .line 209
    new-instance v0, Lqkt;

    .line 210
    .line 211
    const/16 v1, 0xa2

    .line 212
    .line 213
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 214
    .line 215
    .line 216
    new-instance p0, Lqkv;

    .line 217
    .line 218
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 219
    .line 220
    .line 221
    return-object p0

    .line 222
    :pswitch_5
    if-nez p1, :cond_5

    .line 223
    .line 224
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    :cond_5
    const-class p0, Lopi;

    .line 228
    .line 229
    sget-object p1, Lqku;->b:Lqku;

    .line 230
    .line 231
    new-instance v0, Lqkt;

    .line 232
    .line 233
    const/16 v1, 0x52

    .line 234
    .line 235
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 236
    .line 237
    .line 238
    sget-object p0, Lopj;->a:Lqge;

    .line 239
    .line 240
    invoke-virtual {v0, p0}, Lqkt;->a(Lqge;)V

    .line 241
    .line 242
    .line 243
    sget-object p0, Lqkq;->a:Lxhg;

    .line 244
    .line 245
    new-instance p0, Lqkn;

    .line 246
    .line 247
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 248
    .line 249
    .line 250
    sget-object p1, Loou;->a:Lomh;

    .line 251
    .line 252
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 253
    .line 254
    .line 255
    new-array p1, v3, [Lqpc;

    .line 256
    .line 257
    sget-object v1, Lpmd;->b:Lqpc;

    .line 258
    .line 259
    aput-object v1, p1, v2

    .line 260
    .line 261
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 262
    .line 263
    .line 264
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 265
    .line 266
    new-instance p0, Lqkv;

    .line 267
    .line 268
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 269
    .line 270
    .line 271
    return-object p0

    .line 272
    :pswitch_6
    if-nez p1, :cond_6

    .line 273
    .line 274
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    :cond_6
    const-class p0, Lkmr;

    .line 278
    .line 279
    sget-object p1, Lqku;->b:Lqku;

    .line 280
    .line 281
    new-instance v0, Lqkt;

    .line 282
    .line 283
    const/16 v1, 0xaf

    .line 284
    .line 285
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 286
    .line 287
    .line 288
    sget-object p0, Lqkq;->a:Lxhg;

    .line 289
    .line 290
    new-instance p0, Lqkn;

    .line 291
    .line 292
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 293
    .line 294
    .line 295
    new-array p1, v3, [Ljava/lang/Class;

    .line 296
    .line 297
    const-class v1, Lkng;

    .line 298
    .line 299
    aput-object v1, p1, v2

    .line 300
    .line 301
    invoke-virtual {p0, p1}, Lqkn;->g([Ljava/lang/Class;)V

    .line 302
    .line 303
    .line 304
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 305
    .line 306
    new-instance p0, Lqkv;

    .line 307
    .line 308
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 309
    .line 310
    .line 311
    return-object p0

    .line 312
    :pswitch_7
    if-nez p1, :cond_7

    .line 313
    .line 314
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    :cond_7
    const-class p0, Lkme;

    .line 318
    .line 319
    sget-object p1, Lqku;->b:Lqku;

    .line 320
    .line 321
    new-instance v0, Lqkt;

    .line 322
    .line 323
    const/16 v1, 0xe5

    .line 324
    .line 325
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 326
    .line 327
    .line 328
    sget-object p0, Lqkq;->a:Lxhg;

    .line 329
    .line 330
    new-instance p0, Lqkn;

    .line 331
    .line 332
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 333
    .line 334
    .line 335
    const/4 p1, 0x2

    .line 336
    new-array p1, p1, [Lqpc;

    .line 337
    .line 338
    sget-object v1, Lmvj;->a:Lqpc;

    .line 339
    .line 340
    aput-object v1, p1, v2

    .line 341
    .line 342
    sget-object v1, Lpmd;->b:Lqpc;

    .line 343
    .line 344
    aput-object v1, p1, v3

    .line 345
    .line 346
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 347
    .line 348
    .line 349
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 350
    .line 351
    new-instance p0, Lqkv;

    .line 352
    .line 353
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 354
    .line 355
    .line 356
    return-object p0

    .line 357
    :pswitch_8
    if-nez p1, :cond_8

    .line 358
    .line 359
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    :cond_8
    const-class p0, Lfhr;

    .line 363
    .line 364
    sget-object v1, Lqku;->b:Lqku;

    .line 365
    .line 366
    new-instance v4, Lqkt;

    .line 367
    .line 368
    const/16 v5, 0x19a

    .line 369
    .line 370
    invoke-direct {v4, v5, p0, p0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 371
    .line 372
    .line 373
    sget-object p0, Lqkq;->a:Lxhg;

    .line 374
    .line 375
    new-instance p0, Lqkn;

    .line 376
    .line 377
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 378
    .line 379
    .line 380
    sget-object v1, Lfhs;->a:Lfhs;

    .line 381
    .line 382
    if-nez p1, :cond_9

    .line 383
    .line 384
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 385
    .line 386
    .line 387
    :cond_9
    const v0, 0x7f140359

    .line 388
    .line 389
    .line 390
    invoke-static {p1, v0}, Lomk;->o(Landroid/content/Context;I)Lomh;

    .line 391
    .line 392
    .line 393
    move-result-object p1

    .line 394
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 395
    .line 396
    .line 397
    new-array p1, v3, [Lqpc;

    .line 398
    .line 399
    sget-object v0, Lpmd;->c:Lqpc;

    .line 400
    .line 401
    aput-object v0, p1, v2

    .line 402
    .line 403
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 404
    .line 405
    .line 406
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 407
    .line 408
    new-instance p0, Lqkv;

    .line 409
    .line 410
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 411
    .line 412
    .line 413
    goto :goto_1

    .line 414
    :pswitch_9
    if-nez p1, :cond_a

    .line 415
    .line 416
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    :cond_a
    const-class p0, Liys;

    .line 420
    .line 421
    const-class p1, Lizd;

    .line 422
    .line 423
    sget-object v0, Lqku;->b:Lqku;

    .line 424
    .line 425
    new-instance v1, Lqkt;

    .line 426
    .line 427
    const/16 v4, 0xae

    .line 428
    .line 429
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 430
    .line 431
    .line 432
    sget-object p0, Lqkq;->a:Lxhg;

    .line 433
    .line 434
    new-instance p0, Lqkn;

    .line 435
    .line 436
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 437
    .line 438
    .line 439
    new-array p1, v3, [Lqpc;

    .line 440
    .line 441
    sget-object v0, Lpmd;->b:Lqpc;

    .line 442
    .line 443
    aput-object v0, p1, v2

    .line 444
    .line 445
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 446
    .line 447
    .line 448
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 449
    .line 450
    new-instance p0, Lqkv;

    .line 451
    .line 452
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 453
    .line 454
    .line 455
    goto :goto_1

    .line 456
    :cond_b
    :goto_0
    const-class p0, Lseb;

    .line 457
    .line 458
    const-class p1, Lseg;

    .line 459
    .line 460
    sget-object v0, Lqku;->b:Lqku;

    .line 461
    .line 462
    new-instance v1, Lqkt;

    .line 463
    .line 464
    const/16 v4, 0xe6

    .line 465
    .line 466
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 467
    .line 468
    .line 469
    sget-object p0, Lqkq;->a:Lxhg;

    .line 470
    .line 471
    new-instance p0, Lqkn;

    .line 472
    .line 473
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 474
    .line 475
    .line 476
    new-array p1, v3, [Lqpc;

    .line 477
    .line 478
    sget-object v0, Lpmd;->b:Lqpc;

    .line 479
    .line 480
    aput-object v0, p1, v2

    .line 481
    .line 482
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 483
    .line 484
    .line 485
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 486
    .line 487
    new-instance p0, Lqkv;

    .line 488
    .line 489
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 490
    .line 491
    .line 492
    :goto_1
    return-object p0

    .line 493
    :pswitch_data_0
    .packed-switch 0x0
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
