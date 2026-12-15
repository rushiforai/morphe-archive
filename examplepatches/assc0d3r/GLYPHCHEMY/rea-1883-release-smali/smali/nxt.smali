.class public final synthetic Lnxt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lnxt;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lnxt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lnxt;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V
    .locals 0

    .line 11
    iput p3, p0, Lnxt;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lnxt;->b:Ljava/lang/Object;

    iput-object p2, p0, Lnxt;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lnxt;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast v0, Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {v0}, Lvcw;->b(Landroid/content/Context;)Ljava/io/File;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    sget-object v1, Ljava/io/File;->separator:Ljava/lang/String;

    .line 19
    .line 20
    sget-object v2, Ljava/io/File;->separator:Ljava/lang/String;

    .line 21
    .line 22
    sget-object v3, Ljava/io/File;->separator:Ljava/lang/String;

    .line 23
    .line 24
    new-instance v4, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const-string v0, "phenotype_storage_info"

    .line 36
    .line 37
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v0, "shared"

    .line 44
    .line 45
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 49
    .line 50
    .line 51
    iget-object p0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast p0, Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 56
    .line 57
    .line 58
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    return-object p0

    .line 63
    :pswitch_0
    iget-object v0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 64
    .line 65
    check-cast v0, Llfx;

    .line 66
    .line 67
    iget-object v0, v0, Llfx;->h:Ljava/lang/String;

    .line 68
    .line 69
    iget-object p0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 70
    .line 71
    check-cast p0, Lzww;

    .line 72
    .line 73
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast p0, Lvet;

    .line 76
    .line 77
    iget-object p0, p0, Lvet;->e:Ljava/lang/Object;

    .line 78
    .line 79
    invoke-interface {p0, v0}, Ljava/util/concurrent/ConcurrentMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 84
    .line 85
    const-string v0, ""

    .line 86
    .line 87
    invoke-static {v0, p0}, Lvet;->c(Ljava/lang/String;Ljava/util/concurrent/atomic/AtomicReference;)Lxaf;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    return-object p0

    .line 92
    :pswitch_1
    iget-object v0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 93
    .line 94
    check-cast v0, Llfx;

    .line 95
    .line 96
    iget-object v1, v0, Llfx;->h:Ljava/lang/String;

    .line 97
    .line 98
    iget-object v0, v0, Llfx;->g:Ljava/lang/String;

    .line 99
    .line 100
    new-instance v2, Lwrl;

    .line 101
    .line 102
    invoke-direct {v2, v1, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    iget-object p0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 106
    .line 107
    check-cast p0, Lzww;

    .line 108
    .line 109
    iget-object p0, p0, Lzww;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast p0, Lvet;

    .line 112
    .line 113
    iget-object p0, p0, Lvet;->d:Ljava/lang/Object;

    .line 114
    .line 115
    invoke-interface {p0, v2}, Ljava/util/concurrent/ConcurrentMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 120
    .line 121
    invoke-static {v0, p0}, Lvet;->c(Ljava/lang/String;Ljava/util/concurrent/atomic/AtomicReference;)Lxaf;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    return-object p0

    .line 126
    :pswitch_2
    sget-object v0, Lvdu;->a:Lxnn;

    .line 127
    .line 128
    sget v1, Lxmf;->a:I

    .line 129
    .line 130
    sget-object v1, Lxmp;->a:Lxmc;

    .line 131
    .line 132
    new-instance v1, Lxmo;

    .line 133
    .line 134
    invoke-direct {v1}, Lxmo;-><init>()V

    .line 135
    .line 136
    .line 137
    iget-object v2, p0, Lnxt;->a:Ljava/lang/Object;

    .line 138
    .line 139
    check-cast v2, Ljava/lang/String;

    .line 140
    .line 141
    invoke-virtual {v2}, Ljava/lang/String;->getBytes()[B

    .line 142
    .line 143
    .line 144
    move-result-object v2

    .line 145
    invoke-interface {v1, v2}, Lxmd;->k([B)V

    .line 146
    .line 147
    .line 148
    const/4 v2, 0x0

    .line 149
    invoke-interface {v1, v2}, Lxmd;->d(B)V

    .line 150
    .line 151
    .line 152
    iget-object p0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 153
    .line 154
    check-cast p0, Ljava/lang/String;

    .line 155
    .line 156
    invoke-virtual {p0}, Ljava/lang/String;->getBytes()[B

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    invoke-interface {v1, p0}, Lxmd;->k([B)V

    .line 161
    .line 162
    .line 163
    invoke-interface {v1}, Lxmd;->p()Lxmb;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    invoke-virtual {p0}, Lxmb;->e()[B

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    invoke-virtual {v0, p0}, Lxnn;->j([B)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    return-object p0

    .line 176
    :pswitch_3
    iget-object v0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 177
    .line 178
    invoke-interface {v0}, Labso;->get()Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    check-cast v0, Lvaq;

    .line 183
    .line 184
    iget v0, v0, Lvaq;->a:F

    .line 185
    .line 186
    iget-object p0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast p0, Lucg;

    .line 189
    .line 190
    invoke-virtual {p0, v0}, Lucg;->o(F)Lvbh;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    return-object p0

    .line 195
    :pswitch_4
    iget-object v0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 196
    .line 197
    iget-object p0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 198
    .line 199
    invoke-interface {p0, v0}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    return-object p0

    .line 204
    :pswitch_5
    iget-object v0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 205
    .line 206
    iget-object p0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 207
    .line 208
    new-instance v1, Lqon;

    .line 209
    .line 210
    check-cast p0, Landroid/content/Context;

    .line 211
    .line 212
    check-cast v0, Lqnq;

    .line 213
    .line 214
    invoke-direct {v1, p0, v0}, Lqon;-><init>(Landroid/content/Context;Lqnq;)V

    .line 215
    .line 216
    .line 217
    goto :goto_0

    .line 218
    :pswitch_6
    iget-object v0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 219
    .line 220
    check-cast v0, Lqbj;

    .line 221
    .line 222
    invoke-virtual {v0}, Lqbj;->a()Ltzg;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    iget-object p0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 227
    .line 228
    new-instance v1, Lqcg;

    .line 229
    .line 230
    check-cast p0, Lqbo;

    .line 231
    .line 232
    iget-object p0, p0, Lqbo;->g:Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 233
    .line 234
    invoke-direct {v1, p0, v0}, Lqcg;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager;Ltzg;)V

    .line 235
    .line 236
    .line 237
    const-string p0, "https"

    .line 238
    .line 239
    invoke-virtual {v1, p0, v0}, Lqcg;->b(Ljava/lang/String;Ltzg;)V

    .line 240
    .line 241
    .line 242
    const-string p0, "http"

    .line 243
    .line 244
    invoke-virtual {v1, p0, v0}, Lqcg;->b(Ljava/lang/String;Ltzg;)V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v1}, Lqcg;->c()V

    .line 248
    .line 249
    .line 250
    goto :goto_0

    .line 251
    :pswitch_7
    sget-object v0, Lqbj;->a:Lxhg;

    .line 252
    .line 253
    iget-object v0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 254
    .line 255
    :try_start_0
    invoke-interface {v0}, Lwsj;->get()Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    check-cast v0, Ltzg;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 260
    .line 261
    move-object p0, v0

    .line 262
    goto :goto_1

    .line 263
    :catch_0
    move-exception v0

    .line 264
    move-object v6, v0

    .line 265
    iget-object p0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 266
    .line 267
    sget-object v0, Lqbj;->a:Lxhg;

    .line 268
    .line 269
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    const/16 v4, 0x5c

    .line 274
    .line 275
    const-string v5, "CronetWithOkhttpFallbackFileDownloaderSupplier.java"

    .line 276
    .line 277
    const-string v1, "Failed to create GMS Cronet FileDownloader "

    .line 278
    .line 279
    const-string v2, "com/google/android/libraries/inputmethod/mdd/CronetWithOkhttpFallbackFileDownloaderSupplier"

    .line 280
    .line 281
    const-string v3, "<init>"

    .line 282
    .line 283
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 284
    .line 285
    .line 286
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    check-cast p0, Ltzg;

    .line 291
    .line 292
    goto :goto_1

    .line 293
    :pswitch_8
    iget-object v0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 294
    .line 295
    iget-object p0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 296
    .line 297
    check-cast p0, Landroid/content/Context;

    .line 298
    .line 299
    check-cast v0, Lqge;

    .line 300
    .line 301
    invoke-static {p0, v0}, Lppr;->a(Landroid/content/Context;Lqge;)Lppr;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    goto :goto_1

    .line 306
    :pswitch_9
    iget-object v0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 307
    .line 308
    iget-object p0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 309
    .line 310
    new-instance v1, Llgp;

    .line 311
    .line 312
    check-cast p0, Llgt;

    .line 313
    .line 314
    check-cast v0, Ljava/lang/String;

    .line 315
    .line 316
    invoke-direct {v1, p0, v0}, Llgp;-><init>(Llgt;Ljava/lang/String;)V

    .line 317
    .line 318
    .line 319
    :goto_0
    move-object p0, v1

    .line 320
    goto :goto_1

    .line 321
    :pswitch_a
    iget-object v0, p0, Lnxt;->b:Ljava/lang/Object;

    .line 322
    .line 323
    iget-object p0, p0, Lnxt;->a:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast p0, Landroid/content/ContextWrapper;

    .line 326
    .line 327
    invoke-interface {v0, p0}, Lnxx;->a(Landroid/content/ContextWrapper;)Landroid/view/LayoutInflater;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    :goto_1
    return-object p0

    .line 332
    nop

    .line 333
    :pswitch_data_0
    .packed-switch 0x0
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
