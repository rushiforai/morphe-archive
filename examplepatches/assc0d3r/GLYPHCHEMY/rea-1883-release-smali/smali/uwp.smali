.class public final synthetic Luwp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Luwp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luwp;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 9

    .line 1
    iget v0, p0, Luwp;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_e

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_d

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_c

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    if-eq v0, v2, :cond_b

    .line 13
    .line 14
    const/4 v2, 0x4

    .line 15
    if-eq v0, v2, :cond_a

    .line 16
    .line 17
    const/4 v2, 0x5

    .line 18
    if-eq v0, v2, :cond_0

    .line 19
    .line 20
    sget-wide v0, Lvrk;->a:J

    .line 21
    .line 22
    iget-object p0, p0, Luwp;->a:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Landroid/content/Context;

    .line 25
    .line 26
    const-string v0, "uimode"

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Landroid/app/UiModeManager;

    .line 33
    .line 34
    return-object p0

    .line 35
    :cond_0
    new-instance v0, Landroid/content/Intent;

    .line 36
    .line 37
    const-string v2, "com.google.android.libraries.phenotype.registration.PhenotypeMetadataHolderService"

    .line 38
    .line 39
    invoke-direct {v0, v2}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Luwp;->a:Ljava/lang/Object;

    .line 43
    .line 44
    check-cast p0, Lvgc;

    .line 45
    .line 46
    iget-object v3, p0, Lvgc;->a:Ljava/lang/String;

    .line 47
    .line 48
    invoke-virtual {v0, v3}, Landroid/content/Intent;->setPackage(Ljava/lang/String;)Landroid/content/Intent;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    iget-object v4, p0, Lvgc;->f:Lywd;

    .line 53
    .line 54
    iget-object v4, v4, Lywd;->a:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast v4, Landroid/content/pm/PackageManager;

    .line 57
    .line 58
    const v5, 0xc0280

    .line 59
    .line 60
    .line 61
    invoke-virtual {v4, v0, v5}, Landroid/content/pm/PackageManager;->queryIntentServices(Landroid/content/Intent;I)Ljava/util/List;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    const/4 v4, 0x0

    .line 70
    move-object v5, v4

    .line 71
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v6

    .line 75
    if-eqz v6, :cond_3

    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v6

    .line 81
    check-cast v6, Landroid/content/pm/ResolveInfo;

    .line 82
    .line 83
    if-nez v5, :cond_2

    .line 84
    .line 85
    iget-object v5, v6, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 86
    .line 87
    if-eqz v5, :cond_1

    .line 88
    .line 89
    iget-object v5, v6, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 90
    .line 91
    iget-object v5, v5, Landroid/content/pm/ServiceInfo;->metaData:Landroid/os/Bundle;

    .line 92
    .line 93
    if-eqz v5, :cond_1

    .line 94
    .line 95
    iget-object v5, v6, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 96
    .line 97
    iget-object v5, v5, Landroid/content/pm/ServiceInfo;->name:Ljava/lang/String;

    .line 98
    .line 99
    invoke-virtual {v2, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    move-result v5

    .line 103
    if-eqz v5, :cond_1

    .line 104
    .line 105
    iget-object v5, v6, Landroid/content/pm/ResolveInfo;->serviceInfo:Landroid/content/pm/ServiceInfo;

    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_1
    move-object v5, v4

    .line 109
    :cond_2
    :goto_1
    goto :goto_0

    .line 110
    :cond_3
    if-nez v5, :cond_4

    .line 111
    .line 112
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    const-string v0, "PhenotypeResourceReader"

    .line 117
    .line 118
    const-string v1, "unable to find any Phenotype resource metadata for "

    .line 119
    .line 120
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    invoke-static {v0, p0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 125
    .line 126
    .line 127
    sget-object p0, Lxei;->b:Lwze;

    .line 128
    .line 129
    return-object p0

    .line 130
    :cond_4
    new-instance v0, Lazo;

    .line 131
    .line 132
    invoke-direct {v0}, Lazo;-><init>()V

    .line 133
    .line 134
    .line 135
    new-instance v2, Lazo;

    .line 136
    .line 137
    invoke-direct {v2}, Lazo;-><init>()V

    .line 138
    .line 139
    .line 140
    iget-object v3, v5, Landroid/content/pm/ServiceInfo;->metaData:Landroid/os/Bundle;

    .line 141
    .line 142
    invoke-virtual {v3}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 143
    .line 144
    .line 145
    move-result-object v4

    .line 146
    invoke-interface {v4}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 147
    .line 148
    .line 149
    move-result-object v4

    .line 150
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 151
    .line 152
    .line 153
    move-result v5

    .line 154
    const/4 v6, 0x0

    .line 155
    if-eqz v5, :cond_8

    .line 156
    .line 157
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object v5

    .line 161
    check-cast v5, Ljava/lang/String;

    .line 162
    .line 163
    const-string v7, "com.google.android.gms.phenotype.registration.binarypb:"

    .line 164
    .line 165
    invoke-virtual {v5, v7}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 166
    .line 167
    .line 168
    move-result v7

    .line 169
    const-string v8, "com.google.android.gms.phenotype.heterodyne_info.binarypb:"

    .line 170
    .line 171
    invoke-virtual {v5, v8}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 172
    .line 173
    .line 174
    move-result v8

    .line 175
    if-nez v7, :cond_5

    .line 176
    .line 177
    if-eqz v8, :cond_7

    .line 178
    .line 179
    :cond_5
    invoke-virtual {v3, v5, v6}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 180
    .line 181
    .line 182
    move-result v6

    .line 183
    if-eqz v6, :cond_7

    .line 184
    .line 185
    const/16 v8, 0x3a

    .line 186
    .line 187
    invoke-static {v8}, Lwsg;->b(C)Lwsg;

    .line 188
    .line 189
    .line 190
    move-result-object v8

    .line 191
    invoke-virtual {v8, v5}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 192
    .line 193
    .line 194
    move-result-object v5

    .line 195
    invoke-static {v5, v1}, Lwcs;->ax(Ljava/lang/Iterable;I)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v5

    .line 199
    check-cast v5, Ljava/lang/String;

    .line 200
    .line 201
    if-eqz v7, :cond_6

    .line 202
    .line 203
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 204
    .line 205
    .line 206
    move-result-object v6

    .line 207
    invoke-virtual {v0, v5, v6}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 208
    .line 209
    .line 210
    goto :goto_3

    .line 211
    :cond_6
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 212
    .line 213
    .line 214
    move-result-object v6

    .line 215
    invoke-virtual {v2, v5, v6}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    :cond_7
    :goto_3
    goto :goto_2

    .line 219
    :cond_8
    iget v1, v0, Lbar;->d:I

    .line 220
    .line 221
    invoke-static {v1}, Lwze;->g(I)Lwza;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    invoke-virtual {v0}, Lazo;->entrySet()Ljava/util/Set;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 234
    .line 235
    .line 236
    move-result v3

    .line 237
    if-eqz v3, :cond_9

    .line 238
    .line 239
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v3

    .line 243
    check-cast v3, Ljava/util/Map$Entry;

    .line 244
    .line 245
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 246
    .line 247
    .line 248
    move-result-object v4

    .line 249
    check-cast v4, Ljava/lang/String;

    .line 250
    .line 251
    new-instance v5, Lvgb;

    .line 252
    .line 253
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 254
    .line 255
    .line 256
    move-result-object v3

    .line 257
    check-cast v3, Ljava/lang/Integer;

    .line 258
    .line 259
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 260
    .line 261
    .line 262
    move-result v3

    .line 263
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 264
    .line 265
    .line 266
    move-result-object v7

    .line 267
    invoke-virtual {v2, v4, v7}, Lbar;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 268
    .line 269
    .line 270
    move-result-object v7

    .line 271
    check-cast v7, Ljava/lang/Integer;

    .line 272
    .line 273
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 274
    .line 275
    .line 276
    move-result v7

    .line 277
    invoke-direct {v5, p0, v4, v3, v7}, Lvgb;-><init>(Lvgc;Ljava/lang/String;II)V

    .line 278
    .line 279
    .line 280
    invoke-virtual {v1, v4, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 281
    .line 282
    .line 283
    goto :goto_4

    .line 284
    :cond_9
    invoke-virtual {v1, v6}, Lwza;->f(Z)Lwze;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    goto :goto_5

    .line 289
    :cond_a
    sget-object v0, Lvcz;->a:Ljava/util/concurrent/atomic/AtomicReference;

    .line 290
    .line 291
    iget-object p0, p0, Luwp;->a:Ljava/lang/Object;

    .line 292
    .line 293
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 294
    .line 295
    .line 296
    move-result-object p0

    .line 297
    check-cast p0, Lwrt;

    .line 298
    .line 299
    iget-object p0, p0, Lwrt;->a:Ljava/lang/Object;

    .line 300
    .line 301
    check-cast p0, Lvfk;

    .line 302
    .line 303
    goto :goto_5

    .line 304
    :cond_b
    sget-object v0, Labwq;->a:Labwq;

    .line 305
    .line 306
    iget-object v0, v0, Labwq;->b:Labwr;

    .line 307
    .line 308
    iget-object p0, p0, Luwp;->a:Ljava/lang/Object;

    .line 309
    .line 310
    sget-object v0, Labwr;->b:Lveg;

    .line 311
    .line 312
    check-cast p0, Landroid/content/Context;

    .line 313
    .line 314
    invoke-virtual {v0, p0}, Lveg;->k(Landroid/content/Context;)Z

    .line 315
    .line 316
    .line 317
    move-result p0

    .line 318
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 319
    .line 320
    .line 321
    move-result-object p0

    .line 322
    goto :goto_5

    .line 323
    :cond_c
    iget-object p0, p0, Luwp;->a:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast p0, Lwrk;

    .line 326
    .line 327
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    check-cast p0, Landroid/content/SharedPreferences;

    .line 332
    .line 333
    goto :goto_5

    .line 334
    :cond_d
    iget-object p0, p0, Luwp;->a:Ljava/lang/Object;

    .line 335
    .line 336
    check-cast p0, Luwj;

    .line 337
    .line 338
    iget-object p0, p0, Luwj;->k:Lvlw;

    .line 339
    .line 340
    invoke-virtual {p0}, Lvlw;->d()Ljava/io/File;

    .line 341
    .line 342
    .line 343
    move-result-object p0

    .line 344
    invoke-virtual {p0}, Ljava/io/File;->getTotalSpace()J

    .line 345
    .line 346
    .line 347
    move-result-wide v0

    .line 348
    const-wide/16 v2, 0x400

    .line 349
    .line 350
    div-long/2addr v0, v2

    .line 351
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    goto :goto_5

    .line 356
    :cond_e
    iget-object p0, p0, Luwp;->a:Ljava/lang/Object;

    .line 357
    .line 358
    check-cast p0, Luws;

    .line 359
    .line 360
    invoke-virtual {p0}, Luws;->a()Luwr;

    .line 361
    .line 362
    .line 363
    move-result-object p0

    .line 364
    :goto_5
    return-object p0
.end method
