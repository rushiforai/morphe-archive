.class public final synthetic Lhdr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhdr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhdr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 11

    .line 1
    iget v0, p0, Lhdr;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Lnsb;

    .line 9
    .line 10
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lnsa;

    .line 13
    .line 14
    invoke-static {p0, p1}, Lnrp;->c(Lnsa;Lnsb;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    return v1

    .line 19
    :pswitch_0
    check-cast p1, Lnsb;

    .line 20
    .line 21
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lnsa;

    .line 24
    .line 25
    invoke-static {p0, p1}, Lnrp;->c(Lnsa;Lnsb;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    return v1

    .line 30
    :pswitch_1
    check-cast p1, Lnsb;

    .line 31
    .line 32
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Lnsa;

    .line 35
    .line 36
    invoke-static {p0, p1}, Lnrp;->c(Lnsa;Lnsb;)Z

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    return v1

    .line 41
    :pswitch_2
    check-cast p1, Lnsb;

    .line 42
    .line 43
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 44
    .line 45
    check-cast p0, Lnsa;

    .line 46
    .line 47
    invoke-static {p0, p1}, Lnrp;->c(Lnsa;Lnsb;)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    return v1

    .line 52
    :pswitch_3
    check-cast p1, Lnsb;

    .line 53
    .line 54
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Lnsa;

    .line 57
    .line 58
    invoke-static {p0, p1}, Lnrp;->c(Lnsa;Lnsb;)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    return v1

    .line 63
    :pswitch_4
    check-cast p1, Landroid/view/View;

    .line 64
    .line 65
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 66
    .line 67
    if-eq p1, p0, :cond_1

    .line 68
    .line 69
    return v1

    .line 70
    :pswitch_5
    check-cast p1, Landroid/view/View;

    .line 71
    .line 72
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 73
    .line 74
    if-eq p1, p0, :cond_1

    .line 75
    .line 76
    return v1

    .line 77
    :pswitch_6
    check-cast p1, Landroid/view/View;

    .line 78
    .line 79
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 80
    .line 81
    if-eq p1, p0, :cond_1

    .line 82
    .line 83
    return v1

    .line 84
    :pswitch_7
    check-cast p1, Lufm;

    .line 85
    .line 86
    iget-object p1, p1, Lufm;->f:Ljava/lang/String;

    .line 87
    .line 88
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 89
    .line 90
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 91
    .line 92
    .line 93
    move-result v1

    .line 94
    return v1

    .line 95
    :pswitch_8
    check-cast p1, Lufm;

    .line 96
    .line 97
    iget v0, p1, Lufm;->c:I

    .line 98
    .line 99
    const/16 v1, 0xd

    .line 100
    .line 101
    if-ne v0, v1, :cond_0

    .line 102
    .line 103
    iget-object p1, p1, Lufm;->d:Ljava/lang/Object;

    .line 104
    .line 105
    check-cast p1, Lufi;

    .line 106
    .line 107
    goto :goto_0

    .line 108
    :cond_0
    sget-object p1, Lufi;->a:Lufi;

    .line 109
    .line 110
    :goto_0
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 111
    .line 112
    iget-object p1, p1, Lufi;->e:Ljava/lang/String;

    .line 113
    .line 114
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v1

    .line 118
    return v1

    .line 119
    :pswitch_9
    check-cast p1, Lhbk;

    .line 120
    .line 121
    iget-object p1, p1, Lhbk;->b:Ljava/lang/String;

    .line 122
    .line 123
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 124
    .line 125
    check-cast p0, Lhdw;

    .line 126
    .line 127
    iget-object p0, p0, Lhdw;->b:Ljava/lang/String;

    .line 128
    .line 129
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    move-result v1

    .line 133
    return v1

    .line 134
    :pswitch_a
    check-cast p1, Lhbk;

    .line 135
    .line 136
    iget-object p1, p1, Lhbk;->b:Ljava/lang/String;

    .line 137
    .line 138
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Lhdw;

    .line 141
    .line 142
    iget-object p0, p0, Lhdw;->b:Ljava/lang/String;

    .line 143
    .line 144
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 145
    .line 146
    .line 147
    move-result v1

    .line 148
    return v1

    .line 149
    :pswitch_b
    check-cast p1, Lhbk;

    .line 150
    .line 151
    iget-object p1, p1, Lhbk;->b:Ljava/lang/String;

    .line 152
    .line 153
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Lhdw;

    .line 156
    .line 157
    iget-object p0, p0, Lhdw;->b:Ljava/lang/String;

    .line 158
    .line 159
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    move-result v1

    .line 163
    return v1

    .line 164
    :pswitch_c
    check-cast p1, Lnpb;

    .line 165
    .line 166
    iget-object p1, p1, Lnpb;->d:Ljava/lang/Object;

    .line 167
    .line 168
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p1, Ljava/lang/String;

    .line 171
    .line 172
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    return v1

    .line 177
    :pswitch_d
    check-cast p1, Lnpb;

    .line 178
    .line 179
    iget-object p1, p1, Lnpb;->d:Ljava/lang/Object;

    .line 180
    .line 181
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 182
    .line 183
    check-cast p1, Ljava/lang/String;

    .line 184
    .line 185
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 186
    .line 187
    .line 188
    move-result v1

    .line 189
    return v1

    .line 190
    :pswitch_e
    check-cast p1, Lgqs;

    .line 191
    .line 192
    iget-object p1, p1, Lgqs;->a:Ljava/lang/String;

    .line 193
    .line 194
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 195
    .line 196
    check-cast p0, Lgrc;

    .line 197
    .line 198
    iget-object p0, p0, Lgrc;->b:Ljava/lang/String;

    .line 199
    .line 200
    invoke-virtual {p1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 201
    .line 202
    .line 203
    move-result v1

    .line 204
    return v1

    .line 205
    :pswitch_f
    check-cast p1, Lozm;

    .line 206
    .line 207
    iget-object p1, p1, Lozm;->a:Ljava/lang/CharSequence;

    .line 208
    .line 209
    if-eqz p1, :cond_1

    .line 210
    .line 211
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 212
    .line 213
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object p1

    .line 217
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object p1

    .line 221
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 222
    .line 223
    .line 224
    move-result p0

    .line 225
    if-nez p0, :cond_1

    .line 226
    .line 227
    return v1

    .line 228
    :pswitch_10
    check-cast p1, Limy;

    .line 229
    .line 230
    iget-object v0, p1, Limy;->c:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast v0, Lhjh;

    .line 233
    .line 234
    iget-object v0, v0, Lhjh;->b:Ljava/lang/String;

    .line 235
    .line 236
    const-string v3, "-x-gesture"

    .line 237
    .line 238
    invoke-virtual {v0, v3}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 239
    .line 240
    .line 241
    move-result v0

    .line 242
    if-eqz v0, :cond_1

    .line 243
    .line 244
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 245
    .line 246
    invoke-interface {p0, p1}, Lwrm;->a(Ljava/lang/Object;)Z

    .line 247
    .line 248
    .line 249
    move-result p0

    .line 250
    if-eqz p0, :cond_1

    .line 251
    .line 252
    goto :goto_2

    .line 253
    :pswitch_11
    check-cast p1, Limy;

    .line 254
    .line 255
    iget-object v0, p1, Limy;->a:Ljava/lang/Object;

    .line 256
    .line 257
    iget-object p1, p1, Limy;->c:Ljava/lang/Object;

    .line 258
    .line 259
    new-instance v3, Ljava/util/HashSet;

    .line 260
    .line 261
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 262
    .line 263
    .line 264
    new-instance v4, Ljava/util/HashSet;

    .line 265
    .line 266
    invoke-direct {v4}, Ljava/util/HashSet;-><init>()V

    .line 267
    .line 268
    .line 269
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 270
    .line 271
    check-cast p0, Lhhc;

    .line 272
    .line 273
    iget-object p0, p0, Lhhc;->h:Lhin;

    .line 274
    .line 275
    check-cast p1, Lhjh;

    .line 276
    .line 277
    invoke-virtual {p0, p1, v3, v4}, Lhin;->a(Lhjh;Ljava/util/Set;Ljava/util/Set;)V

    .line 278
    .line 279
    .line 280
    check-cast v0, Lfyv;

    .line 281
    .line 282
    invoke-virtual {v0}, Lfyv;->h()Ljava/util/Set;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 287
    .line 288
    .line 289
    move-result-object p1

    .line 290
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 291
    .line 292
    .line 293
    move-result v0

    .line 294
    if-eqz v0, :cond_3

    .line 295
    .line 296
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    check-cast v0, Ljava/lang/String;

    .line 301
    .line 302
    invoke-interface {p0, v0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 303
    .line 304
    .line 305
    move-result v0

    .line 306
    if-eqz v0, :cond_1

    .line 307
    .line 308
    goto :goto_1

    .line 309
    :pswitch_12
    check-cast p1, Ljava/io/File;

    .line 310
    .line 311
    sget-object v0, Lgtt;->a:Lxhg;

    .line 312
    .line 313
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 314
    .line 315
    :try_start_0
    move-object v0, p0

    .line 316
    check-cast v0, Ljava/io/File;

    .line 317
    .line 318
    invoke-virtual {v0}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 319
    .line 320
    .line 321
    move-result-object v0

    .line 322
    invoke-virtual {p1}, Ljava/io/File;->getCanonicalPath()Ljava/lang/String;

    .line 323
    .line 324
    .line 325
    move-result-object p1

    .line 326
    invoke-virtual {v0, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 327
    .line 328
    .line 329
    move-result p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 330
    if-nez p0, :cond_1

    .line 331
    .line 332
    goto :goto_2

    .line 333
    :catch_0
    move-exception v0

    .line 334
    move-object p1, v0

    .line 335
    move-object v10, p1

    .line 336
    sget-object p1, Lgtt;->a:Lxhg;

    .line 337
    .line 338
    invoke-virtual {p1}, Lxgw;->c()Lxhu;

    .line 339
    .line 340
    .line 341
    move-result-object v3

    .line 342
    check-cast p0, Ljava/io/File;

    .line 343
    .line 344
    invoke-virtual {p0}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 345
    .line 346
    .line 347
    move-result-object v5

    .line 348
    const/16 v8, 0x1f0

    .line 349
    .line 350
    const-string v9, "RecentImages.java"

    .line 351
    .line 352
    const-string v4, "Failed to find canonical path for file %s"

    .line 353
    .line 354
    const-string v6, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 355
    .line 356
    const-string v7, "deleteFileIfNotDescendant"

    .line 357
    .line 358
    invoke-static/range {v3 .. v10}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 359
    .line 360
    .line 361
    :cond_1
    move v1, v2

    .line 362
    goto :goto_2

    .line 363
    :pswitch_13
    check-cast p1, Lhdl;

    .line 364
    .line 365
    sget v0, Lhdt;->b:I

    .line 366
    .line 367
    iget-object p1, p1, Lhdl;->c:Lhdn;

    .line 368
    .line 369
    if-nez p1, :cond_2

    .line 370
    .line 371
    sget-object p1, Lhdn;->a:Lhdn;

    .line 372
    .line 373
    :cond_2
    iget-object p0, p0, Lhdr;->a:Ljava/lang/Object;

    .line 374
    .line 375
    invoke-virtual {p1, p0}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 376
    .line 377
    .line 378
    move-result v1

    .line 379
    :cond_3
    :goto_2
    return v1

    .line 380
    nop

    .line 381
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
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
