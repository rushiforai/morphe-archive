.class public final Lclq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Lckz;


# direct methods
.method public constructor <init>(Lckz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lclq;->a:Lckz;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)Lckx;
    .locals 10

    .line 1
    const-string v0, "sql"

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lclq;->a:Lckz;

    .line 9
    .line 10
    invoke-interface {p0}, Lckz;->l()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_13

    .line 15
    .line 16
    if-nez p1, :cond_1

    .line 17
    .line 18
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    :cond_1
    invoke-static {p1}, Lacyo;->ac(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    if-nez v1, :cond_2

    .line 30
    .line 31
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_2
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 35
    .line 36
    .line 37
    move-result v0

    .line 38
    add-int/lit8 v0, v0, -0x2

    .line 39
    .line 40
    const/4 v2, -0x1

    .line 41
    const/4 v3, 0x0

    .line 42
    const/4 v4, 0x1

    .line 43
    if-ltz v0, :cond_7

    .line 44
    .line 45
    move v5, v3

    .line 46
    :goto_0
    if-ge v5, v0, :cond_7

    .line 47
    .line 48
    invoke-virtual {v1, v5}, Ljava/lang/String;->charAt(I)C

    .line 49
    .line 50
    .line 51
    move-result v6

    .line 52
    const/16 v7, 0x20

    .line 53
    .line 54
    if-le v6, v7, :cond_3

    .line 55
    .line 56
    const/16 v7, 0x2d

    .line 57
    .line 58
    if-ne v6, v7, :cond_4

    .line 59
    .line 60
    add-int/lit8 v6, v5, 0x1

    .line 61
    .line 62
    invoke-virtual {v1, v6}, Ljava/lang/String;->charAt(I)C

    .line 63
    .line 64
    .line 65
    move-result v6

    .line 66
    if-ne v6, v7, :cond_6

    .line 67
    .line 68
    add-int/lit8 v5, v5, 0x2

    .line 69
    .line 70
    const/16 v6, 0xa

    .line 71
    .line 72
    invoke-static {v1, v6, v5}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 73
    .line 74
    .line 75
    move-result v5

    .line 76
    if-ltz v5, :cond_7

    .line 77
    .line 78
    :cond_3
    add-int/lit8 v5, v5, 0x1

    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_4
    const/16 v7, 0x2f

    .line 82
    .line 83
    if-ne v6, v7, :cond_6

    .line 84
    .line 85
    add-int/lit8 v6, v5, 0x1

    .line 86
    .line 87
    invoke-virtual {v1, v6}, Ljava/lang/String;->charAt(I)C

    .line 88
    .line 89
    .line 90
    move-result v8

    .line 91
    const/16 v9, 0x2a

    .line 92
    .line 93
    if-ne v8, v9, :cond_6

    .line 94
    .line 95
    :goto_1
    add-int/2addr v6, v4

    .line 96
    invoke-static {v1, v9, v6}, Lacyo;->as(Ljava/lang/CharSequence;CI)I

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    if-ltz v6, :cond_7

    .line 101
    .line 102
    add-int/lit8 v5, v6, 0x1

    .line 103
    .line 104
    if-ge v5, v0, :cond_5

    .line 105
    .line 106
    invoke-virtual {v1, v5}, Ljava/lang/String;->charAt(I)C

    .line 107
    .line 108
    .line 109
    move-result v5

    .line 110
    if-eq v5, v7, :cond_5

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_5
    add-int/lit8 v6, v6, 0x2

    .line 114
    .line 115
    move v5, v6

    .line 116
    :goto_2
    goto :goto_0

    .line 117
    :cond_6
    move v2, v5

    .line 118
    :cond_7
    const/4 v0, 0x0

    .line 119
    if-ltz v2, :cond_8

    .line 120
    .line 121
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 122
    .line 123
    .line 124
    move-result v5

    .line 125
    if-gt v2, v5, :cond_8

    .line 126
    .line 127
    add-int/lit8 v5, v2, 0x3

    .line 128
    .line 129
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 130
    .line 131
    .line 132
    move-result v6

    .line 133
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 134
    .line 135
    .line 136
    move-result v5

    .line 137
    invoke-virtual {v1, v2, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    const-string v5, "substring(...)"

    .line 142
    .line 143
    invoke-static {v2, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    goto :goto_3

    .line 147
    :cond_8
    move-object v2, v0

    .line 148
    :goto_3
    if-nez v2, :cond_9

    .line 149
    .line 150
    new-instance v0, Lclt;

    .line 151
    .line 152
    invoke-direct {v0, p0, p1}, Lclt;-><init>(Lckz;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    return-object v0

    .line 156
    :cond_9
    const-string v5, "END"

    .line 157
    .line 158
    invoke-virtual {v5, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 159
    .line 160
    .line 161
    move-result v5

    .line 162
    if-nez v5, :cond_e

    .line 163
    .line 164
    const-string v5, "COM"

    .line 165
    .line 166
    invoke-virtual {v5, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    if-nez v5, :cond_e

    .line 171
    .line 172
    const-string v5, "ROL"

    .line 173
    .line 174
    invoke-virtual {v5, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 175
    .line 176
    .line 177
    move-result v5

    .line 178
    if-eqz v5, :cond_a

    .line 179
    .line 180
    const-string v5, " TO "

    .line 181
    .line 182
    invoke-static {v1, v5, v4}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 183
    .line 184
    .line 185
    move-result v4

    .line 186
    if-nez v4, :cond_d

    .line 187
    .line 188
    const/4 v4, 0x2

    .line 189
    goto :goto_4

    .line 190
    :cond_a
    const-string v5, "BEG"

    .line 191
    .line 192
    invoke-virtual {v5, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 193
    .line 194
    .line 195
    move-result v5

    .line 196
    if-eqz v5, :cond_d

    .line 197
    .line 198
    const-string v5, "EXCLUSIVE"

    .line 199
    .line 200
    invoke-static {v1, v5, v4}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 201
    .line 202
    .line 203
    move-result v5

    .line 204
    if-eqz v5, :cond_b

    .line 205
    .line 206
    const/4 v4, 0x3

    .line 207
    goto :goto_4

    .line 208
    :cond_b
    const-string v5, "IMMEDIATE"

    .line 209
    .line 210
    invoke-static {v1, v5, v4}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 211
    .line 212
    .line 213
    move-result v4

    .line 214
    if-eqz v4, :cond_c

    .line 215
    .line 216
    const/4 v4, 0x4

    .line 217
    goto :goto_4

    .line 218
    :cond_c
    const/4 v4, 0x5

    .line 219
    goto :goto_4

    .line 220
    :cond_d
    move v4, v3

    .line 221
    :cond_e
    :goto_4
    if-eqz v4, :cond_f

    .line 222
    .line 223
    new-instance v0, Lclw;

    .line 224
    .line 225
    invoke-direct {v0, p0, p1, v4}, Lclw;-><init>(Lckz;Ljava/lang/String;I)V

    .line 226
    .line 227
    .line 228
    goto :goto_5

    .line 229
    :cond_f
    const-string v4, "PRA"

    .line 230
    .line 231
    invoke-virtual {v4, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 232
    .line 233
    .line 234
    move-result v5

    .line 235
    if-eqz v5, :cond_10

    .line 236
    .line 237
    sget-object v5, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 238
    .line 239
    invoke-virtual {v1, v5}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 240
    .line 241
    .line 242
    move-result-object v1

    .line 243
    const-string v5, "toLowerCase(...)"

    .line 244
    .line 245
    invoke-static {v1, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    const-string v5, "journal_mode"

    .line 249
    .line 250
    const-string v6, ""

    .line 251
    .line 252
    invoke-static {v1, v5, v6}, Lacyo;->ag(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 253
    .line 254
    .line 255
    move-result-object v1

    .line 256
    const-string v5, "="

    .line 257
    .line 258
    invoke-static {v1, v5, v3}, Lacyo;->ak(Ljava/lang/CharSequence;Ljava/lang/CharSequence;Z)Z

    .line 259
    .line 260
    .line 261
    move-result v1

    .line 262
    if-eqz v1, :cond_10

    .line 263
    .line 264
    sget-object v0, Lclr;->a:Lclr;

    .line 265
    .line 266
    :cond_10
    instance-of v0, v0, Lclr;

    .line 267
    .line 268
    if-eqz v0, :cond_11

    .line 269
    .line 270
    new-instance v0, Lcls;

    .line 271
    .line 272
    new-instance v1, Lclv;

    .line 273
    .line 274
    invoke-direct {v1, p0, p1}, Lclv;-><init>(Lckz;Ljava/lang/String;)V

    .line 275
    .line 276
    .line 277
    invoke-direct {v0, p0, p1, v1}, Lcls;-><init>(Lckz;Ljava/lang/String;Lclx;)V

    .line 278
    .line 279
    .line 280
    goto :goto_5

    .line 281
    :cond_11
    const-string v0, "SEL"

    .line 282
    .line 283
    invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 284
    .line 285
    .line 286
    move-result v0

    .line 287
    if-nez v0, :cond_12

    .line 288
    .line 289
    invoke-virtual {v4, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 290
    .line 291
    .line 292
    move-result v0

    .line 293
    if-nez v0, :cond_12

    .line 294
    .line 295
    const-string v0, "WIT"

    .line 296
    .line 297
    invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 298
    .line 299
    .line 300
    move-result v0

    .line 301
    if-nez v0, :cond_12

    .line 302
    .line 303
    new-instance v0, Lclt;

    .line 304
    .line 305
    invoke-direct {v0, p0, p1}, Lclt;-><init>(Lckz;Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    goto :goto_5

    .line 309
    :cond_12
    new-instance v0, Lclv;

    .line 310
    .line 311
    invoke-direct {v0, p0, p1}, Lclv;-><init>(Lckz;Ljava/lang/String;)V

    .line 312
    .line 313
    .line 314
    :goto_5
    return-object v0

    .line 315
    :cond_13
    const/16 p0, 0x15

    .line 316
    .line 317
    const-string p1, "connection is closed"

    .line 318
    .line 319
    invoke-static {p0, p1}, Lbqh;->i(ILjava/lang/String;)V

    .line 320
    .line 321
    .line 322
    new-instance p0, Lactg;

    .line 323
    .line 324
    invoke-direct {p0}, Lactg;-><init>()V

    .line 325
    .line 326
    .line 327
    throw p0
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Lclq;->a:Lckz;

    .line 2
    .line 3
    invoke-interface {p0}, Lckz;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method
