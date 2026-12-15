.class public final synthetic Lsfu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lsfu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsfu;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 8

    .line 1
    iget v0, p0, Lsfu;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    const-string v2, "getDefaultInstance(...)"

    .line 5
    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 10
    .line 11
    return-object p0

    .line 12
    :pswitch_0
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-static {p0}, Ladsp;->b(Lacxh;)Ljava/util/List;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0

    .line 19
    :pswitch_1
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 20
    .line 21
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0

    .line 26
    :pswitch_2
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 27
    .line 28
    new-instance v0, Ljava/io/File;

    .line 29
    .line 30
    check-cast p0, Landroid/content/Context;

    .line 31
    .line 32
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    const-string v1, "protodatastore/shared/multilang_dictation_usage_history.pb"

    .line 37
    .line 38
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    goto/16 :goto_0

    .line 42
    .line 43
    :pswitch_3
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance v0, Lsgf;

    .line 46
    .line 47
    check-cast p0, Lsfv;

    .line 48
    .line 49
    iget-object v1, p0, Lsfv;->i:Lacth;

    .line 50
    .line 51
    invoke-interface {v1}, Lacth;->a()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    move-object v2, v1

    .line 56
    check-cast v2, Lbua;

    .line 57
    .line 58
    iget-object v1, p0, Lsfv;->j:Lacth;

    .line 59
    .line 60
    invoke-interface {v1}, Lacth;->a()Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    move-object v3, v1

    .line 65
    check-cast v3, Lbua;

    .line 66
    .line 67
    iget-object v7, p0, Lsfv;->e:Ladci;

    .line 68
    .line 69
    iget-object v6, p0, Lsfv;->c:Lmph;

    .line 70
    .line 71
    iget-object p0, p0, Lsfv;->b:Landroid/content/Context;

    .line 72
    .line 73
    invoke-static {p0}, Lskm;->c(Landroid/content/Context;)J

    .line 74
    .line 75
    .line 76
    move-result-wide v4

    .line 77
    const-string v1, "Private (NOT to be backed up)"

    .line 78
    .line 79
    invoke-direct/range {v0 .. v7}, Lsgf;-><init>(Ljava/lang/String;Lbua;Lbua;JLmph;Ladci;)V

    .line 80
    .line 81
    .line 82
    goto/16 :goto_0

    .line 83
    .line 84
    :pswitch_4
    new-instance v0, Ljcv;

    .line 85
    .line 86
    sget-object v3, Lsgp;->a:Lsgp;

    .line 87
    .line 88
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    invoke-direct {v0, v3}, Ljcv;-><init>(Laayi;)V

    .line 92
    .line 93
    .line 94
    new-instance v2, Liza;

    .line 95
    .line 96
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 97
    .line 98
    const/16 v3, 0x13

    .line 99
    .line 100
    invoke-direct {v2, p0, v3}, Liza;-><init>(Ljava/lang/Object;I)V

    .line 101
    .line 102
    .line 103
    check-cast p0, Lsfv;

    .line 104
    .line 105
    iget-object v3, p0, Lsfv;->e:Ladci;

    .line 106
    .line 107
    iget-object p0, p0, Lsfv;->f:Lbva;

    .line 108
    .line 109
    invoke-static {v0, p0, v3, v2, v1}, Lbou;->F(Ljcv;Lbva;Ladci;Lacxh;I)Lbua;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    return-object p0

    .line 114
    :pswitch_5
    new-instance v0, Ljcv;

    .line 115
    .line 116
    sget-object v3, Lsgp;->a:Lsgp;

    .line 117
    .line 118
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    invoke-direct {v0, v3}, Ljcv;-><init>(Laayi;)V

    .line 122
    .line 123
    .line 124
    new-instance v2, Liza;

    .line 125
    .line 126
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 127
    .line 128
    const/16 v3, 0x14

    .line 129
    .line 130
    invoke-direct {v2, p0, v3}, Liza;-><init>(Ljava/lang/Object;I)V

    .line 131
    .line 132
    .line 133
    check-cast p0, Lsfv;

    .line 134
    .line 135
    iget-object v3, p0, Lsfv;->e:Ladci;

    .line 136
    .line 137
    iget-object p0, p0, Lsfv;->f:Lbva;

    .line 138
    .line 139
    invoke-static {v0, p0, v3, v2, v1}, Lbou;->F(Ljcv;Lbva;Ladci;Lacxh;I)Lbua;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    return-object p0

    .line 144
    :pswitch_6
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 145
    .line 146
    new-instance v0, Lsgf;

    .line 147
    .line 148
    check-cast p0, Lsfv;

    .line 149
    .line 150
    iget-object v1, p0, Lsfv;->g:Lacth;

    .line 151
    .line 152
    invoke-interface {v1}, Lacth;->a()Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    move-result-object v1

    .line 156
    move-object v2, v1

    .line 157
    check-cast v2, Lbua;

    .line 158
    .line 159
    iget-object v1, p0, Lsfv;->h:Lacth;

    .line 160
    .line 161
    invoke-interface {v1}, Lacth;->a()Ljava/lang/Object;

    .line 162
    .line 163
    .line 164
    move-result-object v1

    .line 165
    move-object v3, v1

    .line 166
    check-cast v3, Lbua;

    .line 167
    .line 168
    iget-object v7, p0, Lsfv;->e:Ladci;

    .line 169
    .line 170
    iget-object v6, p0, Lsfv;->c:Lmph;

    .line 171
    .line 172
    iget-object p0, p0, Lsfv;->b:Landroid/content/Context;

    .line 173
    .line 174
    invoke-static {p0}, Lskm;->c(Landroid/content/Context;)J

    .line 175
    .line 176
    .line 177
    move-result-wide v4

    .line 178
    const-string v1, "Public (to be backed up)"

    .line 179
    .line 180
    invoke-direct/range {v0 .. v7}, Lsgf;-><init>(Ljava/lang/String;Lbua;Lbua;JLmph;Ladci;)V

    .line 181
    .line 182
    .line 183
    goto/16 :goto_0

    .line 184
    .line 185
    :pswitch_7
    new-instance v0, Ljcv;

    .line 186
    .line 187
    sget-object v3, Lsgp;->a:Lsgp;

    .line 188
    .line 189
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 190
    .line 191
    .line 192
    invoke-direct {v0, v3}, Ljcv;-><init>(Laayi;)V

    .line 193
    .line 194
    .line 195
    new-instance v2, Lsfu;

    .line 196
    .line 197
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 198
    .line 199
    const/4 v3, 0x0

    .line 200
    invoke-direct {v2, p0, v3}, Lsfu;-><init>(Ljava/lang/Object;I)V

    .line 201
    .line 202
    .line 203
    check-cast p0, Lsfv;

    .line 204
    .line 205
    iget-object v3, p0, Lsfv;->e:Ladci;

    .line 206
    .line 207
    iget-object p0, p0, Lsfv;->f:Lbva;

    .line 208
    .line 209
    invoke-static {v0, p0, v3, v2, v1}, Lbou;->F(Ljcv;Lbva;Ladci;Lacxh;I)Lbua;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    return-object p0

    .line 214
    :pswitch_8
    new-instance v0, Ljcv;

    .line 215
    .line 216
    sget-object v1, Lsgp;->a:Lsgp;

    .line 217
    .line 218
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    invoke-direct {v0, v1}, Ljcv;-><init>(Laayi;)V

    .line 222
    .line 223
    .line 224
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 225
    .line 226
    move-object v1, p0

    .line 227
    check-cast v1, Lsfv;

    .line 228
    .line 229
    iget-object v2, v1, Lsfv;->b:Landroid/content/Context;

    .line 230
    .line 231
    new-instance v3, Lsgl;

    .line 232
    .line 233
    invoke-static {v2}, Lskm;->c(Landroid/content/Context;)J

    .line 234
    .line 235
    .line 236
    move-result-wide v4

    .line 237
    iget-object v2, v1, Lsfv;->c:Lmph;

    .line 238
    .line 239
    iget-object v6, v1, Lsfv;->d:Lqzm;

    .line 240
    .line 241
    invoke-direct {v3, v6, v2, v4, v5}, Lsgl;-><init>(Lqzm;Lmph;J)V

    .line 242
    .line 243
    .line 244
    invoke-static {v3}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 245
    .line 246
    .line 247
    move-result-object v2

    .line 248
    const-string v3, "singletonList(...)"

    .line 249
    .line 250
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    new-instance v3, Lsfu;

    .line 254
    .line 255
    const/4 v4, 0x1

    .line 256
    invoke-direct {v3, p0, v4}, Lsfu;-><init>(Ljava/lang/Object;I)V

    .line 257
    .line 258
    .line 259
    const-string p0, "migrations"

    .line 260
    .line 261
    if-nez v2, :cond_0

    .line 262
    .line 263
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    :cond_0
    new-instance v4, Lbuf;

    .line 267
    .line 268
    invoke-direct {v4, v0, v3}, Lbuf;-><init>(Ljcv;Lacxh;)V

    .line 269
    .line 270
    .line 271
    if-nez v2, :cond_1

    .line 272
    .line 273
    invoke-static {p0}, Lacyo;->i(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    :cond_1
    iget-object p0, v1, Lsfv;->e:Ladci;

    .line 277
    .line 278
    new-instance v0, Lbsn;

    .line 279
    .line 280
    sget-object v3, Ladds;->d:Lcin;

    .line 281
    .line 282
    check-cast p0, Ladlb;

    .line 283
    .line 284
    iget-object p0, p0, Ladlb;->a:Lacwc;

    .line 285
    .line 286
    invoke-interface {p0, v3}, Lacwc;->get(Lacwb;)Lacwa;

    .line 287
    .line 288
    .line 289
    move-result-object v3

    .line 290
    if-nez v3, :cond_2

    .line 291
    .line 292
    new-instance v3, Laddu;

    .line 293
    .line 294
    const/4 v5, 0x0

    .line 295
    invoke-direct {v3, v5}, Laddu;-><init>(Ladds;)V

    .line 296
    .line 297
    .line 298
    invoke-interface {p0, v3}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 299
    .line 300
    .line 301
    move-result-object p0

    .line 302
    :cond_2
    iget-object v1, v1, Lsfv;->f:Lbva;

    .line 303
    .line 304
    invoke-direct {v0, v4, p0}, Lbsn;-><init>(Lbuu;Lacwc;)V

    .line 305
    .line 306
    .line 307
    iput-object v1, v0, Lbsn;->a:Lbsh;

    .line 308
    .line 309
    invoke-virtual {v0, v2}, Lbsn;->b(Ljava/util/List;)V

    .line 310
    .line 311
    .line 312
    invoke-virtual {v0}, Lbsn;->a()Lbua;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    goto :goto_1

    .line 317
    :pswitch_9
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 318
    .line 319
    new-instance v0, Ljava/io/File;

    .line 320
    .line 321
    check-cast p0, Lsfv;

    .line 322
    .line 323
    iget-object p0, p0, Lsfv;->b:Landroid/content/Context;

    .line 324
    .line 325
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 326
    .line 327
    .line 328
    move-result-object p0

    .line 329
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    const-string v1, "usage_store/shared/usage_store_public.pb"

    .line 334
    .line 335
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 336
    .line 337
    .line 338
    goto :goto_0

    .line 339
    :pswitch_a
    iget-object p0, p0, Lsfu;->a:Ljava/lang/Object;

    .line 340
    .line 341
    new-instance v0, Ljava/io/File;

    .line 342
    .line 343
    check-cast p0, Lsfv;

    .line 344
    .line 345
    iget-object p0, p0, Lsfv;->b:Landroid/content/Context;

    .line 346
    .line 347
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 348
    .line 349
    .line 350
    move-result-object p0

    .line 351
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    const-string v1, "usage_store/shared/usage_store_public_peer_profile_cache.pb"

    .line 356
    .line 357
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 358
    .line 359
    .line 360
    :goto_0
    move-object p0, v0

    .line 361
    :goto_1
    return-object p0

    .line 362
    nop

    .line 363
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
