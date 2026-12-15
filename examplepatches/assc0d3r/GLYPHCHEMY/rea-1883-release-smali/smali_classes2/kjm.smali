.class public final synthetic Lkjm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lkjo;

.field public final synthetic b:Llue;

.field public final synthetic c:Z


# direct methods
.method public synthetic constructor <init>(Lkjo;Llue;Z)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkjm;->a:Lkjo;

    .line 5
    .line 6
    iput-object p2, p0, Lkjm;->b:Llue;

    .line 7
    .line 8
    iput-boolean p3, p0, Lkjm;->c:Z

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 7

    .line 1
    iget-object v0, p0, Lkjm;->a:Lkjo;

    .line 2
    .line 3
    iget-boolean v1, p0, Lkjm;->c:Z

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "parseCheckpoint"

    .line 7
    .line 8
    const-string v4, "com/google/android/apps/inputmethod/libs/trainingcache/resulthandler/ConvoLanguagesLcResultHandler"

    .line 9
    .line 10
    const-string v5, "ConvoLanguagesLcResultHandler.java"

    .line 11
    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    sget-object p0, Lkjo;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lxhd;

    .line 21
    .line 22
    const/16 v1, 0xac

    .line 23
    .line 24
    invoke-interface {p0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string v1, "[ConvoLanguages] The task did not complete successfully."

    .line 31
    .line 32
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    goto/16 :goto_0

    .line 36
    .line 37
    :cond_0
    iget-object p0, p0, Lkjm;->b:Llue;

    .line 38
    .line 39
    iget-object p0, p0, Llue;->j:Landroid/net/Uri;

    .line 40
    .line 41
    if-nez p0, :cond_1

    .line 42
    .line 43
    sget-object p0, Lkjo;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    check-cast p0, Lxhd;

    .line 50
    .line 51
    const/16 v1, 0xb1

    .line 52
    .line 53
    invoke-interface {p0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    check-cast p0, Lxhd;

    .line 58
    .line 59
    const-string v1, "[ConvoLanguages] Output directory uri is null."

    .line 60
    .line 61
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    goto/16 :goto_0

    .line 65
    .line 66
    :cond_1
    iget-object v1, v0, Lkjo;->b:Landroid/content/Context;

    .line 67
    .line 68
    invoke-static {v1, p0}, Lnrp;->ah(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/File;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    new-instance v1, Ljava/io/File;

    .line 73
    .line 74
    const-string v6, "convo_languages.ckpt"

    .line 75
    .line 76
    invoke-direct {v1, p0, v6}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    if-nez p0, :cond_2

    .line 84
    .line 85
    sget-object p0, Lkjo;->a:Lxhg;

    .line 86
    .line 87
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    check-cast p0, Lxhd;

    .line 92
    .line 93
    const/16 v1, 0xb7

    .line 94
    .line 95
    invoke-interface {p0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    check-cast p0, Lxhd;

    .line 100
    .line 101
    const-string v1, "[ConvoLanguages] Checkpoint file not found: %s"

    .line 102
    .line 103
    invoke-interface {p0, v1, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    goto :goto_0

    .line 107
    :cond_2
    invoke-static {v1}, Lskp;->n(Ljava/io/File;)[B

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    if-nez p0, :cond_3

    .line 112
    .line 113
    sget-object p0, Lkjo;->a:Lxhg;

    .line 114
    .line 115
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Lxhd;

    .line 120
    .line 121
    const/16 v1, 0xbd

    .line 122
    .line 123
    invoke-interface {p0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    check-cast p0, Lxhd;

    .line 128
    .line 129
    const-string v1, "[ConvoLanguages] Failed to read serialized bytes from %s"

    .line 130
    .line 131
    invoke-interface {p0, v1, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_3
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    sget-object v6, Lzpb;->a:Lzpb;

    .line 140
    .line 141
    invoke-static {v6, p0, v1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    check-cast p0, Lzpb;

    .line 146
    .line 147
    if-nez p0, :cond_4

    .line 148
    .line 149
    sget-object p0, Lkjo;->a:Lxhg;

    .line 150
    .line 151
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    check-cast p0, Lxhd;

    .line 156
    .line 157
    const/16 v1, 0xc6

    .line 158
    .line 159
    invoke-interface {p0, v4, v3, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    check-cast p0, Lxhd;

    .line 164
    .line 165
    const-string v1, "[ConvoLanguages] Failed to parse checkpoint PB."

    .line 166
    .line 167
    invoke-interface {p0, v1}, Lxhd;->t(Ljava/lang/String;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 168
    .line 169
    .line 170
    goto :goto_0

    .line 171
    :cond_4
    move-object v2, p0

    .line 172
    goto :goto_0

    .line 173
    :catch_0
    move-exception p0

    .line 174
    sget-object v1, Lkjo;->a:Lxhg;

    .line 175
    .line 176
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 177
    .line 178
    .line 179
    move-result-object v1

    .line 180
    check-cast v1, Lxhd;

    .line 181
    .line 182
    const/16 v6, 0xca

    .line 183
    .line 184
    invoke-interface {v1, v4, v3, v6, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    check-cast v1, Lxhd;

    .line 189
    .line 190
    const-string v3, "[ConvoLanguages] Failed to parse checkpoint: %s"

    .line 191
    .line 192
    invoke-virtual {p0}, Laaya;->getMessage()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    invoke-interface {v1, v3, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 197
    .line 198
    .line 199
    :goto_0
    const-string p0, "handleResult"

    .line 200
    .line 201
    if-nez v2, :cond_5

    .line 202
    .line 203
    sget-object v0, Lkjo;->a:Lxhg;

    .line 204
    .line 205
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    check-cast v0, Lxhd;

    .line 210
    .line 211
    const/16 v1, 0x46

    .line 212
    .line 213
    invoke-interface {v0, v4, p0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    check-cast p0, Lxhd;

    .line 218
    .line 219
    const-string v0, "[ConvoLanguages] Checkpoint parsing failed."

    .line 220
    .line 221
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    sget-object p0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 225
    .line 226
    return-object p0

    .line 227
    :cond_5
    const-string v1, "conversation_ids"

    .line 228
    .line 229
    invoke-static {v2, v1}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    const-string v3, "convo_languages"

    .line 234
    .line 235
    invoke-static {v2, v3}, Lkvl;->E(Lzpb;Ljava/lang/String;)Ljava/util/List;

    .line 236
    .line 237
    .line 238
    move-result-object v2

    .line 239
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 240
    .line 241
    .line 242
    move-result v3

    .line 243
    if-nez v3, :cond_8

    .line 244
    .line 245
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 246
    .line 247
    .line 248
    move-result v3

    .line 249
    if-nez v3, :cond_8

    .line 250
    .line 251
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 252
    .line 253
    .line 254
    move-result v3

    .line 255
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 256
    .line 257
    .line 258
    move-result v6

    .line 259
    if-eq v3, v6, :cond_6

    .line 260
    .line 261
    sget-object v0, Lkjo;->a:Lxhg;

    .line 262
    .line 263
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    check-cast v0, Lxhd;

    .line 268
    .line 269
    const/16 v1, 0x53

    .line 270
    .line 271
    invoke-interface {v0, v4, p0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    check-cast p0, Lxhd;

    .line 276
    .line 277
    const-string v0, "[ConvoLanguages] List sizes mismatch."

    .line 278
    .line 279
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    sget-object p0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 283
    .line 284
    goto :goto_1

    .line 285
    :cond_6
    iget-object v0, v0, Lkjo;->b:Landroid/content/Context;

    .line 286
    .line 287
    invoke-static {v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    const-class v3, Lsjz;

    .line 292
    .line 293
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 294
    .line 295
    .line 296
    move-result-object v0

    .line 297
    check-cast v0, Lsjz;

    .line 298
    .line 299
    if-nez v0, :cond_7

    .line 300
    .line 301
    sget-object v0, Lkjo;->a:Lxhg;

    .line 302
    .line 303
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 304
    .line 305
    .line 306
    move-result-object v0

    .line 307
    check-cast v0, Lxhd;

    .line 308
    .line 309
    const/16 v1, 0x5e

    .line 310
    .line 311
    invoke-interface {v0, v4, p0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 312
    .line 313
    .line 314
    move-result-object p0

    .line 315
    check-cast p0, Lxhd;

    .line 316
    .line 317
    const-string v0, "[ConvoLanguages] IUserFeatureCache not available."

    .line 318
    .line 319
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 320
    .line 321
    .line 322
    sget-object p0, Lcom/google/android/gms/common/api/Status;->c:Lcom/google/android/gms/common/api/Status;

    .line 323
    .line 324
    goto :goto_1

    .line 325
    :cond_7
    sget-object p0, Lsji;->v:Lsji;

    .line 326
    .line 327
    new-instance v3, Lkjn;

    .line 328
    .line 329
    invoke-direct {v3, v1, v2}, Lkjn;-><init>(Ljava/util/List;Ljava/util/List;)V

    .line 330
    .line 331
    .line 332
    const-class v1, Lsgz;

    .line 333
    .line 334
    invoke-interface {v0, p0, v1, v3}, Lsjz;->t(Lsji;Ljava/lang/Class;Lwqz;)V

    .line 335
    .line 336
    .line 337
    sget-object p0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 338
    .line 339
    goto :goto_1

    .line 340
    :cond_8
    sget-object v0, Lkjo;->a:Lxhg;

    .line 341
    .line 342
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 343
    .line 344
    .line 345
    move-result-object v0

    .line 346
    check-cast v0, Lxhd;

    .line 347
    .line 348
    const/16 v1, 0x4e

    .line 349
    .line 350
    invoke-interface {v0, v4, p0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 351
    .line 352
    .line 353
    move-result-object p0

    .line 354
    check-cast p0, Lxhd;

    .line 355
    .line 356
    const-string v0, "[ConvoLanguages] Extracted list is empty."

    .line 357
    .line 358
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 359
    .line 360
    .line 361
    sget-object p0, Lcom/google/android/gms/common/api/Status;->a:Lcom/google/android/gms/common/api/Status;

    .line 362
    .line 363
    :goto_1
    return-object p0
.end method
