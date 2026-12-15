.class public final synthetic Lssq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/concurrent/Callable;


# instance fields
.field public final synthetic a:Lssr;

.field public final synthetic b:Ljava/util/Locale;

.field public final synthetic c:Z

.field public final synthetic d:Lycb;

.field public final synthetic e:Lycb;

.field public final synthetic f:Lycb;

.field public final synthetic g:Lycb;

.field public final synthetic h:Lycb;

.field public final synthetic i:Lycb;

.field public final synthetic j:Lycb;

.field public final synthetic k:Lycb;


# direct methods
.method public synthetic constructor <init>(Lssr;Ljava/util/Locale;ZLycb;Lycb;Lycb;Lycb;Lycb;Lycb;Lycb;Lycb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lssq;->a:Lssr;

    iput-object p2, p0, Lssq;->b:Ljava/util/Locale;

    iput-boolean p3, p0, Lssq;->c:Z

    iput-object p4, p0, Lssq;->d:Lycb;

    iput-object p5, p0, Lssq;->e:Lycb;

    iput-object p6, p0, Lssq;->f:Lycb;

    iput-object p7, p0, Lssq;->g:Lycb;

    iput-object p8, p0, Lssq;->h:Lycb;

    iput-object p9, p0, Lssq;->i:Lycb;

    iput-object p10, p0, Lssq;->j:Lycb;

    iput-object p11, p0, Lssq;->k:Lycb;

    return-void
.end method


# virtual methods
.method public final call()Ljava/lang/Object;
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lssq;->d:Lycb;

    .line 4
    .line 5
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    move-object v5, v1

    .line 10
    check-cast v5, Landroid/net/Uri;

    .line 11
    .line 12
    iget-object v1, v0, Lssq;->e:Lycb;

    .line 13
    .line 14
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    move-object v6, v1

    .line 19
    check-cast v6, Lj$/util/Optional;

    .line 20
    .line 21
    iget-object v1, v0, Lssq;->f:Lycb;

    .line 22
    .line 23
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    move-object v7, v1

    .line 28
    check-cast v7, Lj$/util/Optional;

    .line 29
    .line 30
    iget-object v1, v0, Lssq;->g:Lycb;

    .line 31
    .line 32
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    move-object v8, v1

    .line 37
    check-cast v8, Lj$/util/Optional;

    .line 38
    .line 39
    iget-object v1, v0, Lssq;->h:Lycb;

    .line 40
    .line 41
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    move-object v9, v1

    .line 46
    check-cast v9, Lj$/util/Optional;

    .line 47
    .line 48
    iget-object v1, v0, Lssq;->i:Lycb;

    .line 49
    .line 50
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    move-object v10, v1

    .line 55
    check-cast v10, Lj$/util/Optional;

    .line 56
    .line 57
    iget-object v1, v0, Lssq;->j:Lycb;

    .line 58
    .line 59
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    move-object v11, v1

    .line 64
    check-cast v11, Lj$/util/Optional;

    .line 65
    .line 66
    iget-object v1, v0, Lssq;->k:Lycb;

    .line 67
    .line 68
    invoke-static {v1}, Lxku;->as(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v1

    .line 72
    move-object v12, v1

    .line 73
    check-cast v12, Lj$/util/Optional;

    .line 74
    .line 75
    sget-object v1, Lssr;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    check-cast v1, Lxhd;

    .line 82
    .line 83
    const/16 v2, 0x8d

    .line 84
    .line 85
    const-string v3, "NativeFormatterLoader.java"

    .line 86
    .line 87
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterLoader"

    .line 88
    .line 89
    const-string v13, "createFromModelUri"

    .line 90
    .line 91
    invoke-interface {v1, v4, v13, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, Lxhd;

    .line 96
    .line 97
    iget-object v3, v0, Lssq;->b:Ljava/util/Locale;

    .line 98
    .line 99
    const-string v4, "dictation_jni"

    .line 100
    .line 101
    const-string v2, "Creating NativeFormatterImpl for locale [%s] library [%s], unspoken punctuation model [%s], capitalization model [%s], capitalization vocab [%s], spoken punctuation model [%s], spoken punctuation config [%s], spoken emoji patterns [%s], suffix command model [%s], suffix command config [%s] [SD]"

    .line 102
    .line 103
    invoke-interface/range {v1 .. v12}, Lxhd;->V(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    new-instance v1, Lvnv;

    .line 107
    .line 108
    const/4 v2, 0x0

    .line 109
    invoke-direct {v1, v2}, Lvnv;-><init>(I)V

    .line 110
    .line 111
    .line 112
    iget-object v4, v0, Lssq;->a:Lssr;

    .line 113
    .line 114
    iget-object v4, v4, Lssr;->d:Lysr;

    .line 115
    .line 116
    invoke-virtual {v4, v5, v1}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    move-object v14, v1

    .line 121
    check-cast v14, Ljava/nio/MappedByteBuffer;

    .line 122
    .line 123
    invoke-virtual {v6}, Lj$/util/Optional;->isPresent()Z

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    const/4 v5, 0x0

    .line 128
    if-eqz v1, :cond_0

    .line 129
    .line 130
    invoke-virtual {v6}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    check-cast v1, Landroid/net/Uri;

    .line 135
    .line 136
    new-instance v6, Lvnv;

    .line 137
    .line 138
    invoke-direct {v6, v2}, Lvnv;-><init>(I)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v4, v1, v6}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v1

    .line 145
    check-cast v1, Ljava/nio/MappedByteBuffer;

    .line 146
    .line 147
    move-object v15, v1

    .line 148
    goto :goto_0

    .line 149
    :cond_0
    move-object v15, v5

    .line 150
    :goto_0
    invoke-virtual {v7}, Lj$/util/Optional;->isPresent()Z

    .line 151
    .line 152
    .line 153
    move-result v1

    .line 154
    const/4 v6, 0x3

    .line 155
    if-eqz v1, :cond_1

    .line 156
    .line 157
    invoke-virtual {v7}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v1

    .line 161
    check-cast v1, Landroid/net/Uri;

    .line 162
    .line 163
    new-instance v7, Lvnv;

    .line 164
    .line 165
    invoke-direct {v7, v6}, Lvnv;-><init>(I)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v4, v1, v7}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v1

    .line 172
    check-cast v1, [B

    .line 173
    .line 174
    move-object/from16 v16, v1

    .line 175
    .line 176
    goto :goto_1

    .line 177
    :cond_1
    move-object/from16 v16, v5

    .line 178
    .line 179
    :goto_1
    invoke-virtual {v8}, Lj$/util/Optional;->isPresent()Z

    .line 180
    .line 181
    .line 182
    move-result v1

    .line 183
    if-eqz v1, :cond_2

    .line 184
    .line 185
    invoke-virtual {v8}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v1

    .line 189
    check-cast v1, Landroid/net/Uri;

    .line 190
    .line 191
    new-instance v7, Lvnv;

    .line 192
    .line 193
    invoke-direct {v7, v2}, Lvnv;-><init>(I)V

    .line 194
    .line 195
    .line 196
    invoke-virtual {v4, v1, v7}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    check-cast v1, Ljava/nio/MappedByteBuffer;

    .line 201
    .line 202
    move-object/from16 v17, v1

    .line 203
    .line 204
    goto :goto_2

    .line 205
    :cond_2
    move-object/from16 v17, v5

    .line 206
    .line 207
    :goto_2
    invoke-virtual {v9}, Lj$/util/Optional;->isPresent()Z

    .line 208
    .line 209
    .line 210
    move-result v1

    .line 211
    if-eqz v1, :cond_3

    .line 212
    .line 213
    invoke-virtual {v9}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    check-cast v1, Landroid/net/Uri;

    .line 218
    .line 219
    new-instance v7, Lvnv;

    .line 220
    .line 221
    invoke-direct {v7, v6}, Lvnv;-><init>(I)V

    .line 222
    .line 223
    .line 224
    invoke-virtual {v4, v1, v7}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v1

    .line 228
    check-cast v1, [B

    .line 229
    .line 230
    move-object/from16 v18, v1

    .line 231
    .line 232
    goto :goto_3

    .line 233
    :cond_3
    move-object/from16 v18, v5

    .line 234
    .line 235
    :goto_3
    invoke-virtual {v10}, Lj$/util/Optional;->isPresent()Z

    .line 236
    .line 237
    .line 238
    move-result v1

    .line 239
    if-eqz v1, :cond_4

    .line 240
    .line 241
    invoke-virtual {v10}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v1

    .line 245
    check-cast v1, Landroid/net/Uri;

    .line 246
    .line 247
    new-instance v7, Lvnv;

    .line 248
    .line 249
    invoke-direct {v7, v6}, Lvnv;-><init>(I)V

    .line 250
    .line 251
    .line 252
    invoke-virtual {v4, v1, v7}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v1

    .line 256
    check-cast v1, [B

    .line 257
    .line 258
    move-object/from16 v19, v1

    .line 259
    .line 260
    goto :goto_4

    .line 261
    :cond_4
    move-object/from16 v19, v5

    .line 262
    .line 263
    :goto_4
    invoke-virtual {v11}, Lj$/util/Optional;->isPresent()Z

    .line 264
    .line 265
    .line 266
    move-result v1

    .line 267
    if-eqz v1, :cond_5

    .line 268
    .line 269
    invoke-virtual {v11}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 270
    .line 271
    .line 272
    move-result-object v1

    .line 273
    check-cast v1, Landroid/net/Uri;

    .line 274
    .line 275
    new-instance v7, Lvnv;

    .line 276
    .line 277
    invoke-direct {v7, v2}, Lvnv;-><init>(I)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v4, v1, v7}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v1

    .line 284
    check-cast v1, Ljava/nio/MappedByteBuffer;

    .line 285
    .line 286
    move-object/from16 v20, v1

    .line 287
    .line 288
    goto :goto_5

    .line 289
    :cond_5
    move-object/from16 v20, v5

    .line 290
    .line 291
    :goto_5
    invoke-virtual {v12}, Lj$/util/Optional;->isPresent()Z

    .line 292
    .line 293
    .line 294
    move-result v1

    .line 295
    if-eqz v1, :cond_6

    .line 296
    .line 297
    invoke-virtual {v12}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v1

    .line 301
    check-cast v1, Landroid/net/Uri;

    .line 302
    .line 303
    new-instance v2, Lvnv;

    .line 304
    .line 305
    invoke-direct {v2, v6}, Lvnv;-><init>(I)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v4, v1, v2}, Lysr;->i(Landroid/net/Uri;Lvmj;)Ljava/lang/Object;

    .line 309
    .line 310
    .line 311
    move-result-object v1

    .line 312
    move-object v5, v1

    .line 313
    check-cast v5, [B

    .line 314
    .line 315
    :cond_6
    move-object/from16 v21, v5

    .line 316
    .line 317
    iget-boolean v0, v0, Lssq;->c:Z

    .line 318
    .line 319
    invoke-static {v3}, Lvki;->aS(Ljava/util/Locale;)Ljava/lang/String;

    .line 320
    .line 321
    .line 322
    move-result-object v13

    .line 323
    sget-object v1, Lsnk;->am:Lomh;

    .line 324
    .line 325
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 326
    .line 327
    .line 328
    move-result-object v1

    .line 329
    check-cast v1, Ljava/lang/Boolean;

    .line 330
    .line 331
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 332
    .line 333
    .line 334
    move-result v25

    .line 335
    const/16 v22, 0x1

    .line 336
    .line 337
    const/high16 v24, 0x400000

    .line 338
    .line 339
    move/from16 v23, v0

    .line 340
    .line 341
    invoke-static/range {v13 .. v25}, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterImpl;->initJniWithByteBuffer(Ljava/lang/String;Ljava/nio/MappedByteBuffer;Ljava/nio/MappedByteBuffer;[BLjava/nio/MappedByteBuffer;[B[BLjava/nio/MappedByteBuffer;[BZZIZ)J

    .line 342
    .line 343
    .line 344
    move-result-wide v18

    .line 345
    move-object/from16 v16, v17

    .line 346
    .line 347
    move-object/from16 v17, v20

    .line 348
    .line 349
    new-instance v13, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterImpl;

    .line 350
    .line 351
    invoke-direct/range {v13 .. v19}, Lcom/google/android/libraries/inputmethod/voice/smartdictation/service/formatter/NativeFormatterImpl;-><init>(Ljava/nio/MappedByteBuffer;Ljava/nio/MappedByteBuffer;Ljava/nio/MappedByteBuffer;Ljava/nio/MappedByteBuffer;J)V

    .line 352
    .line 353
    .line 354
    return-object v13
.end method
