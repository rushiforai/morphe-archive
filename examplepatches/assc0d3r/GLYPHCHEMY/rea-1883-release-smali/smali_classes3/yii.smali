.class public final synthetic Lyii;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyll;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyii;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lydo;Lyld;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget p0, p0, Lyii;->$cid:I

    .line 2
    .line 3
    const-string v0, " with parameters "

    .line 4
    .line 5
    const-string v1, "Cannot get output prefix for key of class "

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    const/4 v3, 0x0

    .line 9
    const-string v4, "keyset doesn\'t contain a valid primary key"

    .line 10
    .line 11
    if-eqz p0, :cond_9

    .line 12
    .line 13
    const/4 v5, 0x1

    .line 14
    if-eq p0, v5, :cond_2

    .line 15
    .line 16
    invoke-static {p1}, Lyls;->b(Lydo;)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-eqz p0, :cond_1

    .line 21
    .line 22
    const-class p0, Lykk;

    .line 23
    .line 24
    invoke-virtual {p1, p0}, Lydo;->b(Ljava/lang/Class;)Lyda;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lykk;

    .line 29
    .line 30
    if-nez p0, :cond_0

    .line 31
    .line 32
    invoke-virtual {p1}, Lydo;->d()Lydn;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    new-instance p1, Lyjg;

    .line 37
    .line 38
    invoke-virtual {p2, p0}, Lyld;->a(Lydn;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Lyde;

    .line 43
    .line 44
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 45
    .line 46
    .line 47
    return-object p1

    .line 48
    :cond_0
    throw v2

    .line 49
    :cond_1
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 50
    .line 51
    invoke-direct {p0, v4}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_2
    invoke-static {p1}, Lyls;->b(Lydo;)Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_8

    .line 60
    .line 61
    new-instance p0, Ljava/util/HashMap;

    .line 62
    .line 63
    invoke-direct {p0}, Ljava/util/HashMap;-><init>()V

    .line 64
    .line 65
    .line 66
    move v4, v3

    .line 67
    :goto_0
    invoke-virtual {p1}, Lydo;->a()I

    .line 68
    .line 69
    .line 70
    move-result v5

    .line 71
    if-ge v4, v5, :cond_6

    .line 72
    .line 73
    invoke-virtual {p1, v4}, Lydo;->c(I)Lydn;

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    iget-object v6, v5, Lydn;->c:Lydh;

    .line 78
    .line 79
    sget-object v7, Lydh;->a:Lydh;

    .line 80
    .line 81
    invoke-virtual {v6, v7}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v6

    .line 85
    if-eqz v6, :cond_5

    .line 86
    .line 87
    invoke-virtual {v5}, Lydn;->a()Lydf;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    instance-of v7, v6, Lyel;

    .line 92
    .line 93
    if-eqz v7, :cond_3

    .line 94
    .line 95
    check-cast v6, Lyel;

    .line 96
    .line 97
    invoke-virtual {v6}, Lyel;->c()Lypt;

    .line 98
    .line 99
    .line 100
    move-result-object v6

    .line 101
    goto :goto_1

    .line 102
    :cond_3
    instance-of v7, v6, Lyki;

    .line 103
    .line 104
    if-eqz v7, :cond_4

    .line 105
    .line 106
    check-cast v6, Lyki;

    .line 107
    .line 108
    invoke-virtual {v6}, Lyki;->c()Lypt;

    .line 109
    .line 110
    .line 111
    move-result-object v6

    .line 112
    :goto_1
    new-instance v7, Lsxc;

    .line 113
    .line 114
    invoke-virtual {p2, v5}, Lyld;->a(Lydn;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v8

    .line 118
    check-cast v8, Lycz;

    .line 119
    .line 120
    iget v5, v5, Lydn;->d:I

    .line 121
    .line 122
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 123
    .line 124
    .line 125
    invoke-static {v6, v7, p0}, Ltre;->C(Lypt;Ljava/lang/Object;Ljava/util/Map;)V

    .line 126
    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_4
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 134
    .line 135
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 136
    .line 137
    .line 138
    move-result-object p0

    .line 139
    invoke-virtual {v6}, Lydf;->a()Lyds;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object p2

    .line 147
    new-instance v2, Ljava/lang/StringBuilder;

    .line 148
    .line 149
    invoke-direct {v2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 153
    .line 154
    .line 155
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 159
    .line 160
    .line 161
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    throw p1

    .line 169
    :cond_5
    :goto_2
    add-int/lit8 v4, v4, 0x1

    .line 170
    .line 171
    goto :goto_0

    .line 172
    :cond_6
    const-class v0, Lykk;

    .line 173
    .line 174
    invoke-virtual {p1, v0}, Lydo;->b(Ljava/lang/Class;)Lyda;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    check-cast v0, Lykk;

    .line 179
    .line 180
    if-nez v0, :cond_7

    .line 181
    .line 182
    new-instance v0, Lygz;

    .line 183
    .line 184
    invoke-virtual {p1}, Lydo;->d()Lydn;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    invoke-virtual {p2, v1}, Lyld;->a(Lydn;)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object p2

    .line 192
    check-cast p2, Lycz;

    .line 193
    .line 194
    invoke-virtual {p1}, Lydo;->d()Lydn;

    .line 195
    .line 196
    .line 197
    invoke-static {p0}, Ltre;->B(Ljava/util/Map;)Lykx;

    .line 198
    .line 199
    .line 200
    invoke-direct {v0, v3}, Lygz;-><init>(I)V

    .line 201
    .line 202
    .line 203
    move-object p1, v0

    .line 204
    return-object p1

    .line 205
    :cond_7
    throw v2

    .line 206
    :cond_8
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 207
    .line 208
    invoke-direct {p0, v4}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 209
    .line 210
    .line 211
    throw p0

    .line 212
    :cond_9
    invoke-static {p1}, Lyls;->b(Lydo;)Z

    .line 213
    .line 214
    .line 215
    move-result p0

    .line 216
    if-eqz p0, :cond_f

    .line 217
    .line 218
    new-instance p0, Ljava/util/HashMap;

    .line 219
    .line 220
    invoke-direct {p0}, Ljava/util/HashMap;-><init>()V

    .line 221
    .line 222
    .line 223
    :goto_3
    invoke-virtual {p1}, Lydo;->a()I

    .line 224
    .line 225
    .line 226
    move-result v4

    .line 227
    if-ge v3, v4, :cond_d

    .line 228
    .line 229
    invoke-virtual {p1, v3}, Lydo;->c(I)Lydn;

    .line 230
    .line 231
    .line 232
    move-result-object v4

    .line 233
    iget-object v5, v4, Lydn;->c:Lydh;

    .line 234
    .line 235
    sget-object v6, Lydh;->a:Lydh;

    .line 236
    .line 237
    invoke-virtual {v5, v6}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 238
    .line 239
    .line 240
    move-result v5

    .line 241
    if-eqz v5, :cond_c

    .line 242
    .line 243
    invoke-virtual {p2, v4}, Lyld;->a(Lydn;)Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v5

    .line 247
    check-cast v5, Lydd;

    .line 248
    .line 249
    invoke-virtual {v4}, Lydn;->a()Lydf;

    .line 250
    .line 251
    .line 252
    move-result-object v6

    .line 253
    instance-of v7, v6, Lyip;

    .line 254
    .line 255
    if-eqz v7, :cond_a

    .line 256
    .line 257
    check-cast v6, Lyip;

    .line 258
    .line 259
    invoke-virtual {v6}, Lyip;->g()Lypt;

    .line 260
    .line 261
    .line 262
    move-result-object v6

    .line 263
    goto :goto_4

    .line 264
    :cond_a
    instance-of v7, v6, Lyki;

    .line 265
    .line 266
    if-eqz v7, :cond_b

    .line 267
    .line 268
    check-cast v6, Lyki;

    .line 269
    .line 270
    invoke-virtual {v6}, Lyki;->c()Lypt;

    .line 271
    .line 272
    .line 273
    move-result-object v6

    .line 274
    :goto_4
    iget v4, v4, Lydn;->d:I

    .line 275
    .line 276
    new-instance v7, Laekn;

    .line 277
    .line 278
    invoke-direct {v7, v5, v4}, Laekn;-><init>(Ljava/lang/Object;I)V

    .line 279
    .line 280
    .line 281
    invoke-static {v6, v7, p0}, Ltre;->C(Lypt;Ljava/lang/Object;Ljava/util/Map;)V

    .line 282
    .line 283
    .line 284
    goto :goto_5

    .line 285
    :cond_b
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    new-instance p1, Ljava/security/GeneralSecurityException;

    .line 290
    .line 291
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 292
    .line 293
    .line 294
    move-result-object p0

    .line 295
    invoke-virtual {v6}, Lydf;->a()Lyds;

    .line 296
    .line 297
    .line 298
    move-result-object p2

    .line 299
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 300
    .line 301
    .line 302
    move-result-object p2

    .line 303
    new-instance v2, Ljava/lang/StringBuilder;

    .line 304
    .line 305
    invoke-direct {v2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 309
    .line 310
    .line 311
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 312
    .line 313
    .line 314
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 315
    .line 316
    .line 317
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 318
    .line 319
    .line 320
    move-result-object p0

    .line 321
    invoke-direct {p1, p0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 322
    .line 323
    .line 324
    throw p1

    .line 325
    :cond_c
    :goto_5
    add-int/lit8 v3, v3, 0x1

    .line 326
    .line 327
    goto :goto_3

    .line 328
    :cond_d
    const-class p2, Lykk;

    .line 329
    .line 330
    invoke-virtual {p1, p2}, Lydo;->b(Ljava/lang/Class;)Lyda;

    .line 331
    .line 332
    .line 333
    move-result-object p1

    .line 334
    check-cast p1, Lykk;

    .line 335
    .line 336
    if-nez p1, :cond_e

    .line 337
    .line 338
    new-instance p1, Lyjh;

    .line 339
    .line 340
    invoke-static {p0}, Ltre;->B(Ljava/util/Map;)Lykx;

    .line 341
    .line 342
    .line 343
    move-result-object p0

    .line 344
    invoke-direct {p1, p0}, Lyjh;-><init>(Lykx;)V

    .line 345
    .line 346
    .line 347
    return-object p1

    .line 348
    :cond_e
    throw v2

    .line 349
    :cond_f
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 350
    .line 351
    invoke-direct {p0, v4}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 352
    .line 353
    .line 354
    throw p0
.end method
