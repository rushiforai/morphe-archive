.class public final Liyz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqpl;


# instance fields
.field final synthetic a:Lizc;


# direct methods
.method public constructor <init>(Lizc;)V
    .locals 0

    .line 1
    iput-object p1, p0, Liyz;->a:Lizc;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    const-string p0, "ProactiveSuggestionsHolderManager$displaySuggestionsListener$1.onClear"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic ej(Lqph;)V
    .locals 12

    .line 1
    const-string v0, "display"

    .line 2
    .line 3
    const-string v1, "display$<anonymous>"

    .line 4
    .line 5
    const-string v2, "ProactiveSuggestionsHolderManager$displaySuggestionsListener$1.onReceive"

    .line 6
    .line 7
    invoke-static {v2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    check-cast p1, Lrbg;

    .line 11
    .line 12
    iget-object v2, p1, Lrbg;->c:Ljava/util/Map;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    .line 14
    const-string v3, "priority"

    .line 15
    .line 16
    const-string v4, "ProactiveSuggestionsHolderManager.kt"

    .line 17
    .line 18
    const-string v5, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolderManager$displaySuggestionsListener$<anonymous>"

    .line 19
    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    :try_start_1
    iget-object p1, p1, Lrbg;->d:Lpvy;

    .line 23
    .line 24
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-interface {v2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    if-eqz v2, :cond_b

    .line 40
    .line 41
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Ljava/util/Map$Entry;

    .line 46
    .line 47
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    check-cast v3, Lqgi;

    .line 52
    .line 53
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    check-cast v2, Lrbk;

    .line 58
    .line 59
    iget-object v6, p0, Liyz;->a:Lizc;

    .line 60
    .line 61
    iget-object v7, v6, Lizc;->d:Ljava/util/EnumMap;

    .line 62
    .line 63
    invoke-virtual {v7, v3}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v7

    .line 67
    check-cast v7, Liyx;

    .line 68
    .line 69
    new-instance v8, Lizg;

    .line 70
    .line 71
    iget-object v9, v6, Lizc;->c:Lqhw;

    .line 72
    .line 73
    invoke-direct {v8, v9, v2, p1}, Lizg;-><init>(Lqhw;Lrbk;Lpvy;)V

    .line 74
    .line 75
    .line 76
    sget-object v9, Lizc;->a:Lxhg;

    .line 77
    .line 78
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object v10

    .line 82
    const/16 v11, 0xf9

    .line 83
    .line 84
    invoke-interface {v10, v5, v0, v11, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v10

    .line 88
    check-cast v10, Lxhd;

    .line 89
    .line 90
    const-string v11, "Requesting to show proactive suggestions: %s in %s"

    .line 91
    .line 92
    invoke-interface {v10, v11, v8, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    if-eqz v7, :cond_0

    .line 96
    .line 97
    iget-object v10, v7, Liyx;->h:Liyr;

    .line 98
    .line 99
    if-eqz v10, :cond_0

    .line 100
    .line 101
    iget-object v10, v6, Lizc;->b:Landroid/content/Context;

    .line 102
    .line 103
    iget-object v2, v2, Lrbk;->d:Lrbl;

    .line 104
    .line 105
    iget-object v11, v7, Liyx;->c:Lqgi;

    .line 106
    .line 107
    invoke-static {v10, v2, v11}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    if-eqz v2, :cond_0

    .line 112
    .line 113
    invoke-static {v7, v8}, Lkii;->e(Liyx;Lizg;)V

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_0
    iget-object v2, v6, Lizc;->e:Ljava/util/EnumMap;

    .line 118
    .line 119
    new-instance v6, Lext;

    .line 120
    .line 121
    const/16 v7, 0x12

    .line 122
    .line 123
    invoke-direct {v6, v7}, Lext;-><init>(I)V

    .line 124
    .line 125
    .line 126
    new-instance v7, Livj;

    .line 127
    .line 128
    const/4 v10, 0x4

    .line 129
    invoke-direct {v7, v6, v10}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 130
    .line 131
    .line 132
    invoke-static {v2, v3, v7}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    const-string v6, "computeIfAbsent(...)"

    .line 137
    .line 138
    invoke-static {v2, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    check-cast v2, Ljava/util/Map;

    .line 142
    .line 143
    invoke-virtual {v8}, Lizg;->a()Lrbl;

    .line 144
    .line 145
    .line 146
    move-result-object v6

    .line 147
    invoke-interface {v2, v6, v8}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 148
    .line 149
    .line 150
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    const/16 v6, 0x10e

    .line 155
    .line 156
    invoke-interface {v2, v5, v0, v6, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    check-cast v2, Lxhd;

    .line 161
    .line 162
    const-string v6, "suggestions %s are pending to show on %s"

    .line 163
    .line 164
    invoke-virtual {v8}, Lizg;->a()Lrbl;

    .line 165
    .line 166
    .line 167
    move-result-object v7

    .line 168
    invoke-interface {v2, v6, v7, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 169
    .line 170
    .line 171
    :goto_1
    goto/16 :goto_0

    .line 172
    .line 173
    :cond_1
    iget-object v0, p1, Lrbg;->b:Lrbk;

    .line 174
    .line 175
    if-eqz v0, :cond_b

    .line 176
    .line 177
    iget-object p1, p1, Lrbg;->d:Lpvy;

    .line 178
    .line 179
    invoke-static {p1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    new-instance v2, Lizg;

    .line 183
    .line 184
    iget-object p0, p0, Liyz;->a:Lizc;

    .line 185
    .line 186
    iget-object v3, p0, Lizc;->c:Lqhw;

    .line 187
    .line 188
    invoke-direct {v2, v3, v0, p1}, Lizg;-><init>(Lqhw;Lrbk;Lpvy;)V

    .line 189
    .line 190
    .line 191
    sget-object p1, Lizc;->a:Lxhg;

    .line 192
    .line 193
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 194
    .line 195
    .line 196
    move-result-object v3

    .line 197
    const/16 v6, 0xde

    .line 198
    .line 199
    invoke-interface {v3, v5, v1, v6, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v3

    .line 203
    check-cast v3, Lxhd;

    .line 204
    .line 205
    const-string v6, "Requesting to show proactive suggestions: %s"

    .line 206
    .line 207
    invoke-interface {v3, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 208
    .line 209
    .line 210
    iget-object v0, v0, Lrbk;->d:Lrbl;

    .line 211
    .line 212
    sget-object v3, Lqgi;->a:Lqgi;

    .line 213
    .line 214
    invoke-virtual {p0, v3}, Lizc;->a(Lqgi;)Liyx;

    .line 215
    .line 216
    .line 217
    move-result-object v3

    .line 218
    const/4 v6, 0x0

    .line 219
    if-eqz v3, :cond_4

    .line 220
    .line 221
    iget-boolean v7, v3, Liyx;->k:Z

    .line 222
    .line 223
    if-eqz v7, :cond_2

    .line 224
    .line 225
    iget-object v7, p0, Lizc;->b:Landroid/content/Context;

    .line 226
    .line 227
    iget-object v8, v3, Liyx;->c:Lqgi;

    .line 228
    .line 229
    invoke-static {v7, v0, v8}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 230
    .line 231
    .line 232
    move-result v7

    .line 233
    if-nez v7, :cond_3

    .line 234
    .line 235
    :cond_2
    move-object v3, v6

    .line 236
    :cond_3
    if-nez v3, :cond_9

    .line 237
    .line 238
    :cond_4
    sget-object v3, Lqgi;->d:Lqgi;

    .line 239
    .line 240
    invoke-virtual {p0, v3}, Lizc;->a(Lqgi;)Liyx;

    .line 241
    .line 242
    .line 243
    move-result-object v3

    .line 244
    if-eqz v3, :cond_6

    .line 245
    .line 246
    iget-object v7, p0, Lizc;->b:Landroid/content/Context;

    .line 247
    .line 248
    iget-object v8, v3, Liyx;->c:Lqgi;

    .line 249
    .line 250
    invoke-static {v7, v0, v8}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 251
    .line 252
    .line 253
    move-result v7

    .line 254
    const/4 v8, 0x1

    .line 255
    if-eq v8, v7, :cond_5

    .line 256
    .line 257
    move-object v3, v6

    .line 258
    :cond_5
    if-nez v3, :cond_9

    .line 259
    .line 260
    :cond_6
    iget-object v3, p0, Lizc;->d:Ljava/util/EnumMap;

    .line 261
    .line 262
    invoke-virtual {v3}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 263
    .line 264
    .line 265
    move-result-object v3

    .line 266
    const-string v7, "<get-values>(...)"

    .line 267
    .line 268
    invoke-static {v3, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 272
    .line 273
    .line 274
    move-result-object v3

    .line 275
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 276
    .line 277
    .line 278
    move-result v7

    .line 279
    if-eqz v7, :cond_8

    .line 280
    .line 281
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 282
    .line 283
    .line 284
    move-result-object v7

    .line 285
    move-object v8, v7

    .line 286
    check-cast v8, Liyx;

    .line 287
    .line 288
    iget-object v9, v8, Liyx;->h:Liyr;

    .line 289
    .line 290
    if-eqz v9, :cond_7

    .line 291
    .line 292
    iget-object v9, p0, Lizc;->b:Landroid/content/Context;

    .line 293
    .line 294
    iget-object v8, v8, Liyx;->c:Lqgi;

    .line 295
    .line 296
    invoke-static {v9, v0, v8}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 297
    .line 298
    .line 299
    move-result v8

    .line 300
    if-eqz v8, :cond_7

    .line 301
    .line 302
    move-object v6, v7

    .line 303
    goto :goto_3

    .line 304
    :cond_7
    goto :goto_2

    .line 305
    :cond_8
    :goto_3
    move-object v3, v6

    .line 306
    check-cast v3, Liyx;

    .line 307
    .line 308
    :cond_9
    if-eqz v3, :cond_a

    .line 309
    .line 310
    invoke-static {v3, v2}, Lkii;->e(Liyx;Lizg;)V

    .line 311
    .line 312
    .line 313
    goto :goto_4

    .line 314
    :cond_a
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 315
    .line 316
    .line 317
    move-result-object p1

    .line 318
    const/16 v0, 0xe5

    .line 319
    .line 320
    invoke-interface {p1, v5, v1, v0, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 321
    .line 322
    .line 323
    move-result-object p1

    .line 324
    check-cast p1, Lxhd;

    .line 325
    .line 326
    const-string v0, "a request is received while there is no suitable holder, suggestions are pending to show."

    .line 327
    .line 328
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 329
    .line 330
    .line 331
    iget-object p0, p0, Lizc;->f:Ljava/util/EnumMap;

    .line 332
    .line 333
    invoke-virtual {v2}, Lizg;->a()Lrbl;

    .line 334
    .line 335
    .line 336
    move-result-object p1

    .line 337
    invoke-interface {p0, p1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 338
    .line 339
    .line 340
    :cond_b
    :goto_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 341
    .line 342
    .line 343
    return-void

    .line 344
    :catchall_0
    move-exception p0

    .line 345
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 346
    .line 347
    .line 348
    throw p0
.end method
