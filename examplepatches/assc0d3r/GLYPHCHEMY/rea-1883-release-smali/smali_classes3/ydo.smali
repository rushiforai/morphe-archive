.class public final Lydo;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Ljava/util/Map;

.field private final c:Lydo;


# direct methods
.method public constructor <init>(Ljava/util/List;Ljava/util/Map;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lydo;->a:Ljava/util/List;

    .line 5
    .line 6
    iput-object p2, p0, Lydo;->b:Ljava/util/Map;

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-object p1, p0, Lydo;->c:Lydo;

    .line 10
    .line 11
    return-void
.end method

.method private constructor <init>(Ljava/util/List;Ljava/util/Map;Lydo;)V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lydo;->a:Ljava/util/List;

    iput-object p2, p0, Lydo;->b:Ljava/util/Map;

    iput-object p3, p0, Lydo;->c:Lydo;

    return-void
.end method

.method public static e(Lydo;)Lydo;
    .locals 9

    .line 1
    const-class v0, Lykk;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lydo;->b(Ljava/lang/Class;)Lyda;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lykk;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    new-instance v6, Lydl;

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    invoke-direct {v6, v0}, Lydl;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lydo;->a:Ljava/util/List;

    .line 18
    .line 19
    new-instance v7, Ljava/util/ArrayList;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    invoke-direct {v7, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 26
    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 29
    .line 30
    .line 31
    move-result-object v8

    .line 32
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lydn;

    .line 43
    .line 44
    move-object v1, v0

    .line 45
    new-instance v0, Lydn;

    .line 46
    .line 47
    move-object v2, v1

    .line 48
    iget-object v1, v2, Lydn;->b:Lydf;

    .line 49
    .line 50
    move-object v3, v2

    .line 51
    iget v2, v3, Lydn;->g:I

    .line 52
    .line 53
    move-object v4, v3

    .line 54
    iget v3, v4, Lydn;->d:I

    .line 55
    .line 56
    move-object v5, v4

    .line 57
    iget-boolean v4, v5, Lydn;->e:Z

    .line 58
    .line 59
    iget-boolean v5, v5, Lydn;->f:Z

    .line 60
    .line 61
    invoke-direct/range {v0 .. v6}, Lydn;-><init>(Lydf;IIZZLydm;)V

    .line 62
    .line 63
    .line 64
    invoke-interface {v7, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    iget-object v0, p0, Lydo;->b:Ljava/util/Map;

    .line 69
    .line 70
    new-instance v1, Lydo;

    .line 71
    .line 72
    invoke-direct {v1, v7, v0, p0}, Lydo;-><init>(Ljava/util/List;Ljava/util/Map;Lydo;)V

    .line 73
    .line 74
    .line 75
    move-object p0, v1

    .line 76
    :cond_1
    return-object p0
.end method

.method public static final f(Lyol;Lydb;)Lydo;
    .locals 6

    .line 1
    invoke-static {p0}, Lydo;->j(Lyol;)V

    .line 2
    .line 3
    .line 4
    invoke-static {p0, p1}, Lydo;->m(Lyol;Lydb;)Ljava/util/List;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    invoke-static {p1}, Lydo;->n(Lydb;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_2

    .line 13
    .line 14
    new-instance p1, Ljava/util/HashSet;

    .line 15
    .line 16
    invoke-direct {p1}, Ljava/util/HashSet;-><init>()V

    .line 17
    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    const/4 v1, 0x0

    .line 24
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_1

    .line 29
    .line 30
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    check-cast v2, Lydn;

    .line 35
    .line 36
    iget v3, v2, Lydn;->d:I

    .line 37
    .line 38
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    invoke-interface {p1, v4}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result v5

    .line 46
    if-nez v5, :cond_0

    .line 47
    .line 48
    invoke-interface {p1, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    iget-boolean v2, v2, Lydn;->e:Z

    .line 52
    .line 53
    or-int/2addr v1, v2

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 56
    .line 57
    const-string p1, "KeyID "

    .line 58
    .line 59
    const-string v0, " is duplicated in the keyset, and Tink is configured to reject such keysets with the flag validateKeysetsOnParsing."

    .line 60
    .line 61
    invoke-static {v3, p1, v0}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    throw p0

    .line 69
    :cond_1
    if-nez v1, :cond_2

    .line 70
    .line 71
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 72
    .line 73
    const-string p1, "Primary key id not found in keyset, and Tink is configured to reject such keysets with the flag validateKeysetsOnParsing."

    .line 74
    .line 75
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    throw p0

    .line 79
    :cond_2
    new-instance p1, Lydo;

    .line 80
    .line 81
    new-instance v0, Ljava/util/HashMap;

    .line 82
    .line 83
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 84
    .line 85
    .line 86
    invoke-direct {p1, p0, v0}, Lydo;-><init>(Ljava/util/List;Ljava/util/Map;)V

    .line 87
    .line 88
    .line 89
    return-object p1
.end method

.method public static final g(Lyds;Lydb;)Lydo;
    .locals 21

    .line 1
    new-instance v0, Lydk;

    .line 2
    .line 3
    invoke-direct {v0}, Lydk;-><init>()V

    .line 4
    .line 5
    .line 6
    move-object/from16 v1, p1

    .line 7
    .line 8
    iput-object v1, v0, Lydk;->b:Lydb;

    .line 9
    .line 10
    new-instance v1, Lydi;

    .line 11
    .line 12
    move-object/from16 v2, p0

    .line 13
    .line 14
    invoke-direct {v1, v2}, Lydi;-><init>(Lyds;)V

    .line 15
    .line 16
    .line 17
    sget-object v2, Lydj;->a:Lydj;

    .line 18
    .line 19
    iput-object v2, v1, Lydi;->e:Lydj;

    .line 20
    .line 21
    iget-object v3, v1, Lydi;->f:Lydk;

    .line 22
    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    invoke-virtual {v3}, Lydk;->a()V

    .line 26
    .line 27
    .line 28
    :cond_0
    const/4 v3, 0x1

    .line 29
    iput-boolean v3, v1, Lydi;->a:Z

    .line 30
    .line 31
    iget-object v4, v1, Lydi;->f:Lydk;

    .line 32
    .line 33
    if-nez v4, :cond_13

    .line 34
    .line 35
    invoke-virtual {v0}, Lydk;->a()V

    .line 36
    .line 37
    .line 38
    iput-object v0, v1, Lydi;->f:Lydk;

    .line 39
    .line 40
    iget-object v4, v0, Lydk;->a:Ljava/util/List;

    .line 41
    .line 42
    invoke-interface {v4, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    iget-boolean v1, v0, Lydk;->d:Z

    .line 46
    .line 47
    if-nez v1, :cond_12

    .line 48
    .line 49
    iput-boolean v3, v0, Lydk;->d:Z

    .line 50
    .line 51
    new-instance v1, Ljava/util/ArrayList;

    .line 52
    .line 53
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    invoke-direct {v1, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 58
    .line 59
    .line 60
    const/4 v5, 0x0

    .line 61
    move v6, v5

    .line 62
    :goto_0
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 63
    .line 64
    .line 65
    move-result v7

    .line 66
    add-int/lit8 v7, v7, -0x1

    .line 67
    .line 68
    if-ge v6, v7, :cond_2

    .line 69
    .line 70
    add-int/lit8 v7, v6, 0x1

    .line 71
    .line 72
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v6

    .line 76
    check-cast v6, Lydi;

    .line 77
    .line 78
    iget-object v6, v6, Lydi;->e:Lydj;

    .line 79
    .line 80
    if-ne v6, v2, :cond_1

    .line 81
    .line 82
    invoke-interface {v4, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v6

    .line 86
    check-cast v6, Lydi;

    .line 87
    .line 88
    iget-object v6, v6, Lydi;->e:Lydj;

    .line 89
    .line 90
    if-eq v6, v2, :cond_1

    .line 91
    .line 92
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 93
    .line 94
    const-string v1, "Entries with \'withRandomId()\' may only be followed by other entries with \'withRandomId()\'."

    .line 95
    .line 96
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    throw v0

    .line 100
    :cond_1
    move v6, v7

    .line 101
    goto :goto_0

    .line 102
    :cond_2
    new-instance v6, Ljava/util/HashSet;

    .line 103
    .line 104
    invoke-direct {v6}, Ljava/util/HashSet;-><init>()V

    .line 105
    .line 106
    .line 107
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 108
    .line 109
    .line 110
    move-result-object v4

    .line 111
    const/4 v7, 0x0

    .line 112
    move-object v8, v7

    .line 113
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 114
    .line 115
    .line 116
    move-result v9

    .line 117
    if-eqz v9, :cond_10

    .line 118
    .line 119
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v9

    .line 123
    check-cast v9, Lydi;

    .line 124
    .line 125
    iget-object v10, v9, Lydi;->b:Lydh;

    .line 126
    .line 127
    iget-object v11, v9, Lydi;->e:Lydj;

    .line 128
    .line 129
    if-eqz v11, :cond_f

    .line 130
    .line 131
    const/4 v12, 0x3

    .line 132
    const/4 v13, 0x4

    .line 133
    if-ne v11, v2, :cond_5

    .line 134
    .line 135
    move v11, v5

    .line 136
    :goto_2
    if-eqz v11, :cond_3

    .line 137
    .line 138
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 139
    .line 140
    .line 141
    move-result-object v14

    .line 142
    invoke-interface {v6, v14}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 143
    .line 144
    .line 145
    move-result v14

    .line 146
    if-nez v14, :cond_3

    .line 147
    .line 148
    move/from16 v17, v11

    .line 149
    .line 150
    goto :goto_4

    .line 151
    :cond_3
    sget-object v11, Lyls;->a:Ljava/nio/charset/Charset;

    .line 152
    .line 153
    move v11, v5

    .line 154
    :goto_3
    if-nez v11, :cond_4

    .line 155
    .line 156
    invoke-static {v13}, Lyln;->b(I)[B

    .line 157
    .line 158
    .line 159
    move-result-object v11

    .line 160
    aget-byte v14, v11, v5

    .line 161
    .line 162
    and-int/lit16 v14, v14, 0xff

    .line 163
    .line 164
    aget-byte v15, v11, v3

    .line 165
    .line 166
    and-int/lit16 v15, v15, 0xff

    .line 167
    .line 168
    const/16 v16, 0x2

    .line 169
    .line 170
    aget-byte v5, v11, v16

    .line 171
    .line 172
    and-int/lit16 v5, v5, 0xff

    .line 173
    .line 174
    aget-byte v11, v11, v12

    .line 175
    .line 176
    and-int/lit16 v11, v11, 0xff

    .line 177
    .line 178
    shl-int/lit8 v14, v14, 0x18

    .line 179
    .line 180
    shl-int/lit8 v15, v15, 0x10

    .line 181
    .line 182
    or-int/2addr v14, v15

    .line 183
    shl-int/lit8 v5, v5, 0x8

    .line 184
    .line 185
    or-int/2addr v14, v5

    .line 186
    or-int/2addr v11, v14

    .line 187
    const/4 v5, 0x0

    .line 188
    goto :goto_3

    .line 189
    :cond_4
    goto :goto_2

    .line 190
    :cond_5
    const/16 v17, 0x0

    .line 191
    .line 192
    :goto_4
    invoke-static/range {v17 .. v17}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 193
    .line 194
    .line 195
    move-result-object v5

    .line 196
    invoke-interface {v6, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 197
    .line 198
    .line 199
    move-result v11

    .line 200
    if-nez v11, :cond_e

    .line 201
    .line 202
    invoke-interface {v6, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    iget-object v11, v9, Lydi;->c:Lydf;

    .line 206
    .line 207
    iget-object v11, v0, Lydk;->b:Lydb;

    .line 208
    .line 209
    if-eqz v11, :cond_d

    .line 210
    .line 211
    iget-object v11, v9, Lydi;->d:Lyds;

    .line 212
    .line 213
    invoke-virtual {v11}, Lyds;->a()Z

    .line 214
    .line 215
    .line 216
    move-result v14

    .line 217
    if-eq v3, v14, :cond_6

    .line 218
    .line 219
    move-object v14, v7

    .line 220
    goto :goto_5

    .line 221
    :cond_6
    move-object v14, v5

    .line 222
    :goto_5
    sget-object v15, Lykl;->a:Lykl;

    .line 223
    .line 224
    invoke-virtual {v15, v11, v14}, Lykl;->a(Lyds;Ljava/lang/Integer;)Lydf;

    .line 225
    .line 226
    .line 227
    move-result-object v15

    .line 228
    new-instance v14, Lydn;

    .line 229
    .line 230
    sget-object v11, Lydh;->a:Lydh;

    .line 231
    .line 232
    invoke-virtual {v11, v10}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    move-result v16

    .line 236
    if-nez v16, :cond_8

    .line 237
    .line 238
    sget-object v12, Lydh;->b:Lydh;

    .line 239
    .line 240
    invoke-virtual {v12, v10}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 241
    .line 242
    .line 243
    move-result v12

    .line 244
    if-eqz v12, :cond_7

    .line 245
    .line 246
    move/from16 v16, v13

    .line 247
    .line 248
    goto :goto_6

    .line 249
    :cond_7
    sget-object v12, Lydh;->c:Lydh;

    .line 250
    .line 251
    invoke-virtual {v12, v10}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 252
    .line 253
    .line 254
    move-result v12

    .line 255
    if-eqz v12, :cond_c

    .line 256
    .line 257
    const/4 v12, 0x5

    .line 258
    :cond_8
    move/from16 v16, v12

    .line 259
    .line 260
    :goto_6
    iget-boolean v9, v9, Lydi;->a:Z

    .line 261
    .line 262
    const/16 v19, 0x0

    .line 263
    .line 264
    sget-object v20, Lydn;->a:Lydm;

    .line 265
    .line 266
    move/from16 v18, v9

    .line 267
    .line 268
    invoke-direct/range {v14 .. v20}, Lydn;-><init>(Lydf;IIZZLydm;)V

    .line 269
    .line 270
    .line 271
    if-eqz v18, :cond_b

    .line 272
    .line 273
    if-nez v8, :cond_a

    .line 274
    .line 275
    if-ne v10, v11, :cond_9

    .line 276
    .line 277
    move-object v8, v5

    .line 278
    goto :goto_7

    .line 279
    :cond_9
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 280
    .line 281
    const-string v1, "Primary key is not enabled"

    .line 282
    .line 283
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    throw v0

    .line 287
    :cond_a
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 288
    .line 289
    const-string v1, "Two primaries were set"

    .line 290
    .line 291
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 292
    .line 293
    .line 294
    throw v0

    .line 295
    :cond_b
    :goto_7
    invoke-interface {v1, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 296
    .line 297
    .line 298
    const/4 v5, 0x0

    .line 299
    goto/16 :goto_1

    .line 300
    .line 301
    :cond_c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 302
    .line 303
    const-string v1, "Unknown key status"

    .line 304
    .line 305
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    throw v0

    .line 309
    :cond_d
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 310
    .line 311
    const-string v1, "Cannot build keyset: a target Configuration is required to generate a key from Parameters. Use Builder#setConfiguration."

    .line 312
    .line 313
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    throw v0

    .line 317
    :cond_e
    move/from16 v11, v17

    .line 318
    .line 319
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 320
    .line 321
    const-string v1, "Id "

    .line 322
    .line 323
    const-string v2, " is used twice in the keyset"

    .line 324
    .line 325
    invoke-static {v11, v1, v2}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v1

    .line 329
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    throw v0

    .line 333
    :cond_f
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 334
    .line 335
    const-string v1, "No ID was set (with withFixedId or withRandomId)"

    .line 336
    .line 337
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    throw v0

    .line 341
    :cond_10
    if-eqz v8, :cond_11

    .line 342
    .line 343
    iget-object v0, v0, Lydk;->c:Ljava/util/Map;

    .line 344
    .line 345
    new-instance v2, Lydo;

    .line 346
    .line 347
    invoke-direct {v2, v1, v0}, Lydo;-><init>(Ljava/util/List;Ljava/util/Map;)V

    .line 348
    .line 349
    .line 350
    invoke-static {v2}, Lydo;->e(Lydo;)Lydo;

    .line 351
    .line 352
    .line 353
    move-result-object v0

    .line 354
    return-object v0

    .line 355
    :cond_11
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 356
    .line 357
    const-string v1, "No primary was set"

    .line 358
    .line 359
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 360
    .line 361
    .line 362
    throw v0

    .line 363
    :cond_12
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 364
    .line 365
    const-string v1, "KeysetHandle.Builder#build must only be called once"

    .line 366
    .line 367
    invoke-direct {v0, v1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 368
    .line 369
    .line 370
    throw v0

    .line 371
    :cond_13
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 372
    .line 373
    const-string v1, "Entry has already been added to a KeysetHandle.Builder"

    .line 374
    .line 375
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 376
    .line 377
    .line 378
    throw v0
.end method

.method public static j(Lyol;)V
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    iget-object p0, p0, Lyol;->c:Laaxu;

    .line 4
    .line 5
    invoke-interface {p0}, Laaxu;->size()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-lez p0, :cond_0

    .line 10
    .line 11
    return-void

    .line 12
    :cond_0
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 13
    .line 14
    const-string v0, "empty keyset"

    .line 15
    .line 16
    invoke-direct {p0, v0}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public static k(Lydf;I)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lydf;->b()Ljava/lang/Integer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eq p0, p1, :cond_0

    .line 12
    .line 13
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 14
    .line 15
    const-string p1, "Wrong ID set for key with ID requirement"

    .line 16
    .line 17
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_0
    return-void
.end method

.method public static l(I)Z
    .locals 2

    .line 1
    add-int/lit8 p0, p0, -0x2

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_0

    .line 5
    .line 6
    const/4 v1, 0x2

    .line 7
    if-eq p0, v1, :cond_0

    .line 8
    .line 9
    const/4 v1, 0x3

    .line 10
    if-eq p0, v1, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    :cond_0
    return v0
.end method

.method private static m(Lyol;Lydb;)Ljava/util/List;
    .locals 11

    .line 1
    new-instance v1, Ljava/util/ArrayList;

    .line 2
    .line 3
    iget-object v0, p0, Lyol;->c:Laaxu;

    .line 4
    .line 5
    invoke-interface {v0}, Laaxu;->size()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-direct {v1, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lyol;->c:Laaxu;

    .line 13
    .line 14
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    if-eqz v0, :cond_6

    .line 23
    .line 24
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    move-object v3, v0

    .line 29
    check-cast v3, Lyok;

    .line 30
    .line 31
    iget v7, v3, Lyok;->e:I

    .line 32
    .line 33
    const/4 v4, 0x0

    .line 34
    const/4 v5, 0x1

    .line 35
    :try_start_0
    invoke-static {v3}, Lydo;->o(Lyok;)Laalr;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    const-class v6, Lydw;

    .line 40
    .line 41
    invoke-interface {p1, v6}, Lydb;->a(Ljava/lang/Class;)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    check-cast v6, Lydw;

    .line 46
    .line 47
    if-eqz v6, :cond_0

    .line 48
    .line 49
    sget-object v8, Lyeb;->a:Lyeb;

    .line 50
    .line 51
    invoke-interface {v6, v0, v8}, Lydw;->c(Laalr;Lyeb;)Lydf;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    move v9, v4

    .line 56
    goto :goto_1

    .line 57
    :cond_0
    new-instance v0, Ljava/security/GeneralSecurityException;

    .line 58
    .line 59
    const-string v6, "Passed in configuration cannot be used to serialize into proto keyset format."

    .line 60
    .line 61
    invoke-direct {v0, v6}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw v0
    :try_end_0
    .catch Ljava/security/GeneralSecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    :catch_0
    move-exception v0

    .line 66
    invoke-static {p1}, Lydo;->n(Lydb;)Z

    .line 67
    .line 68
    .line 69
    move-result v6

    .line 70
    if-nez v6, :cond_5

    .line 71
    .line 72
    new-instance v0, Lyki;

    .line 73
    .line 74
    invoke-static {v3}, Lydo;->o(Lyok;)Laalr;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    sget-object v8, Lyeb;->a:Lyeb;

    .line 79
    .line 80
    invoke-direct {v0, v6, v8}, Lyki;-><init>(Laalr;Lyeb;)V

    .line 81
    .line 82
    .line 83
    move v9, v5

    .line 84
    :goto_1
    invoke-static {p1}, Lydo;->n(Lydb;)Z

    .line 85
    .line 86
    .line 87
    move-result v6

    .line 88
    if-eqz v6, :cond_2

    .line 89
    .line 90
    iget v6, v3, Lyok;->d:I

    .line 91
    .line 92
    invoke-static {v6}, La;->aw(I)I

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    if-nez v6, :cond_1

    .line 97
    .line 98
    move v6, v5

    .line 99
    :cond_1
    invoke-static {v6}, Lydo;->l(I)Z

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    if-nez v6, :cond_2

    .line 104
    .line 105
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 106
    .line 107
    const-string p1, "Parsing of a single key failed (wrong status) and Tink is configured via validateKeysetsOnParsing to reject such keysets."

    .line 108
    .line 109
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0

    .line 113
    :cond_2
    move v6, v4

    .line 114
    new-instance v4, Lydn;

    .line 115
    .line 116
    iget v3, v3, Lyok;->d:I

    .line 117
    .line 118
    invoke-static {v3}, La;->aw(I)I

    .line 119
    .line 120
    .line 121
    move-result v3

    .line 122
    if-nez v3, :cond_3

    .line 123
    .line 124
    move v3, v5

    .line 125
    :cond_3
    iget v8, p0, Lyol;->b:I

    .line 126
    .line 127
    if-ne v7, v8, :cond_4

    .line 128
    .line 129
    move v8, v5

    .line 130
    goto :goto_2

    .line 131
    :cond_4
    move v8, v6

    .line 132
    :goto_2
    sget-object v10, Lydn;->a:Lydm;

    .line 133
    .line 134
    move-object v5, v0

    .line 135
    move v6, v3

    .line 136
    invoke-direct/range {v4 .. v10}, Lydn;-><init>(Lydf;IIZZLydm;)V

    .line 137
    .line 138
    .line 139
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 140
    .line 141
    .line 142
    goto :goto_0

    .line 143
    :cond_5
    throw v0

    .line 144
    :cond_6
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    return-object p0
.end method

.method private static n(Lydb;)Z
    .locals 1

    .line 1
    const-class v0, Lylp;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lydb;->a(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method private static o(Lyok;)Laalr;
    .locals 5

    .line 1
    iget v0, p0, Lyok;->e:I

    .line 2
    .line 3
    iget v1, p0, Lyok;->f:I

    .line 4
    .line 5
    invoke-static {v1}, La;->aA(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    const/4 v2, 0x5

    .line 12
    if-ne v1, v2, :cond_0

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    :goto_0
    iget-object v1, p0, Lyok;->c:Lyoi;

    .line 21
    .line 22
    if-nez v1, :cond_1

    .line 23
    .line 24
    sget-object v1, Lyoi;->a:Lyoi;

    .line 25
    .line 26
    :cond_1
    iget-object v1, v1, Lyoi;->b:Ljava/lang/String;

    .line 27
    .line 28
    iget-object v2, p0, Lyok;->c:Lyoi;

    .line 29
    .line 30
    if-nez v2, :cond_2

    .line 31
    .line 32
    sget-object v3, Lyoi;->a:Lyoi;

    .line 33
    .line 34
    goto :goto_1

    .line 35
    :cond_2
    move-object v3, v2

    .line 36
    :goto_1
    iget-object v3, v3, Lyoi;->c:Laawg;

    .line 37
    .line 38
    if-nez v2, :cond_3

    .line 39
    .line 40
    sget-object v2, Lyoi;->a:Lyoi;

    .line 41
    .line 42
    :cond_3
    iget v2, v2, Lyoi;->d:I

    .line 43
    .line 44
    invoke-static {v2}, La;->aD(I)I

    .line 45
    .line 46
    .line 47
    move-result v2

    .line 48
    const/4 v4, 0x1

    .line 49
    if-nez v2, :cond_4

    .line 50
    .line 51
    move v2, v4

    .line 52
    :cond_4
    invoke-static {v2}, Ltre;->p(I)Lydu;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    iget p0, p0, Lyok;->f:I

    .line 57
    .line 58
    invoke-static {p0}, La;->aA(I)I

    .line 59
    .line 60
    .line 61
    move-result p0

    .line 62
    if-eqz p0, :cond_5

    .line 63
    .line 64
    move v4, p0

    .line 65
    :cond_5
    invoke-static {v4}, Ltre;->q(I)Lydv;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    invoke-static {v1, v3, v2, p0, v0}, Laalr;->k(Ljava/lang/String;Laawg;Lydu;Lydv;Ljava/lang/Integer;)Laalr;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    return-object p0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lydo;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final b(Ljava/lang/Class;)Lyda;
    .locals 0

    .line 1
    iget-object p0, p0, Lydo;->b:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lyda;

    .line 8
    .line 9
    return-object p0
.end method

.method public final c(I)Lydn;
    .locals 3

    .line 1
    if-ltz p1, :cond_2

    .line 2
    .line 3
    invoke-virtual {p0}, Lydo;->a()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-ge p1, v0, :cond_2

    .line 8
    .line 9
    iget-object p0, p0, Lydo;->a:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lydn;

    .line 16
    .line 17
    iget v1, v0, Lydn;->g:I

    .line 18
    .line 19
    invoke-static {v1}, Lydo;->l(I)Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    const-string v2, "Keyset-Entry at position "

    .line 24
    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    iget-boolean v0, v0, Lydn;->f:Z

    .line 28
    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lydn;

    .line 36
    .line 37
    return-object p0

    .line 38
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 39
    .line 40
    const-string v0, " didn\'t parse correctly"

    .line 41
    .line 42
    invoke-static {p1, v2, v0}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 51
    .line 52
    const-string v0, " has wrong status"

    .line 53
    .line 54
    invoke-static {p1, v2, v0}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p0

    .line 62
    :cond_2
    new-instance v0, Ljava/lang/IndexOutOfBoundsException;

    .line 63
    .line 64
    invoke-virtual {p0}, Lydo;->a()I

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    new-instance v1, Ljava/lang/StringBuilder;

    .line 69
    .line 70
    const-string v2, "Invalid index "

    .line 71
    .line 72
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    const-string p1, " for keyset of size "

    .line 79
    .line 80
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    invoke-direct {v0, p0}, Ljava/lang/IndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    throw v0
.end method

.method public final d()Lydn;
    .locals 2

    .line 1
    iget-object p0, p0, Lydo;->a:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_2

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lydn;

    .line 18
    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    iget-boolean v1, v0, Lydn;->e:Z

    .line 22
    .line 23
    if-eqz v1, :cond_1

    .line 24
    .line 25
    iget-object p0, v0, Lydn;->c:Lydh;

    .line 26
    .line 27
    sget-object v1, Lydh;->a:Lydh;

    .line 28
    .line 29
    if-ne p0, v1, :cond_0

    .line 30
    .line 31
    return-object v0

    .line 32
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 33
    .line 34
    const-string v0, "Keyset has primary which isn\'t enabled"

    .line 35
    .line 36
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    throw p0

    .line 40
    :cond_1
    goto :goto_0

    .line 41
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string v0, "Keyset has no valid primary"

    .line 44
    .line 45
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0
.end method

.method public final h()Lydo;
    .locals 1

    .line 1
    iget-object v0, p0, Lydo;->c:Lydo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object p0, v0

    .line 6
    :cond_0
    return-object p0
.end method

.method public final i(Lydb;)Lyol;
    .locals 9

    .line 1
    sget-object v0, Lyol;->a:Lyol;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lydo;->a:Ljava/util/List;

    .line 8
    .line 9
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_3

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lydn;

    .line 24
    .line 25
    invoke-virtual {v1}, Lydn;->a()Lydf;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    iget v3, v1, Lydn;->g:I

    .line 30
    .line 31
    iget v4, v1, Lydn;->d:I

    .line 32
    .line 33
    const-class v5, Lydw;

    .line 34
    .line 35
    invoke-interface {p1, v5}, Lydb;->a(Ljava/lang/Class;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    check-cast v5, Lydw;

    .line 40
    .line 41
    if-eqz v5, :cond_2

    .line 42
    .line 43
    sget-object v6, Lyeb;->a:Lyeb;

    .line 44
    .line 45
    invoke-interface {v5, v2, v6}, Lydw;->d(Lydf;Lyeb;)Laalr;

    .line 46
    .line 47
    .line 48
    move-result-object v5

    .line 49
    invoke-static {v2, v4}, Lydo;->k(Lydf;I)V

    .line 50
    .line 51
    .line 52
    sget-object v2, Lyok;->a:Lyok;

    .line 53
    .line 54
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    sget-object v6, Lyoi;->a:Lyoi;

    .line 59
    .line 60
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 61
    .line 62
    .line 63
    move-result-object v6

    .line 64
    iget-object v7, v5, Laalr;->c:Ljava/lang/Object;

    .line 65
    .line 66
    invoke-virtual {v6}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast v8, Lyoi;

    .line 72
    .line 73
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    check-cast v7, Ljava/lang/String;

    .line 77
    .line 78
    iput-object v7, v8, Lyoi;->b:Ljava/lang/String;

    .line 79
    .line 80
    iget-object v7, v5, Laalr;->e:Ljava/lang/Object;

    .line 81
    .line 82
    invoke-virtual {v6}, Laawz;->O()V

    .line 83
    .line 84
    .line 85
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 86
    .line 87
    check-cast v8, Lyoi;

    .line 88
    .line 89
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    check-cast v7, Laawg;

    .line 93
    .line 94
    iput-object v7, v8, Lyoi;->c:Laawg;

    .line 95
    .line 96
    iget-object v7, v5, Laalr;->d:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast v7, Lydu;

    .line 99
    .line 100
    invoke-static {v7}, Ltre;->r(Lydu;)I

    .line 101
    .line 102
    .line 103
    move-result v7

    .line 104
    invoke-virtual {v6}, Laawz;->O()V

    .line 105
    .line 106
    .line 107
    iget-object v8, v6, Laawz;->b:Laaxe;

    .line 108
    .line 109
    check-cast v8, Lyoi;

    .line 110
    .line 111
    invoke-static {v7}, La;->aq(I)I

    .line 112
    .line 113
    .line 114
    move-result v7

    .line 115
    iput v7, v8, Lyoi;->d:I

    .line 116
    .line 117
    invoke-virtual {v2}, Laawz;->O()V

    .line 118
    .line 119
    .line 120
    iget-object v7, v2, Laawz;->b:Laaxe;

    .line 121
    .line 122
    check-cast v7, Lyok;

    .line 123
    .line 124
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 125
    .line 126
    .line 127
    move-result-object v6

    .line 128
    check-cast v6, Lyoi;

    .line 129
    .line 130
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    iput-object v6, v7, Lyok;->c:Lyoi;

    .line 134
    .line 135
    iget v6, v7, Lyok;->b:I

    .line 136
    .line 137
    or-int/lit8 v6, v6, 0x1

    .line 138
    .line 139
    iput v6, v7, Lyok;->b:I

    .line 140
    .line 141
    invoke-virtual {v2}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v6, v2, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v6, Lyok;

    .line 147
    .line 148
    invoke-static {v3}, La;->am(I)I

    .line 149
    .line 150
    .line 151
    move-result v3

    .line 152
    iput v3, v6, Lyok;->d:I

    .line 153
    .line 154
    invoke-virtual {v2}, Laawz;->O()V

    .line 155
    .line 156
    .line 157
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 158
    .line 159
    check-cast v3, Lyok;

    .line 160
    .line 161
    iput v4, v3, Lyok;->e:I

    .line 162
    .line 163
    iget-object v3, v5, Laalr;->a:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast v3, Lydv;

    .line 166
    .line 167
    invoke-static {v3}, Ltre;->s(Lydv;)I

    .line 168
    .line 169
    .line 170
    move-result v3

    .line 171
    invoke-virtual {v2}, Laawz;->O()V

    .line 172
    .line 173
    .line 174
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 175
    .line 176
    check-cast v5, Lyok;

    .line 177
    .line 178
    invoke-static {v3}, La;->an(I)I

    .line 179
    .line 180
    .line 181
    move-result v3

    .line 182
    iput v3, v5, Lyok;->f:I

    .line 183
    .line 184
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    check-cast v2, Lyok;

    .line 189
    .line 190
    invoke-virtual {v0}, Laawz;->O()V

    .line 191
    .line 192
    .line 193
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 194
    .line 195
    check-cast v3, Lyol;

    .line 196
    .line 197
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    iget-object v5, v3, Lyol;->c:Laaxu;

    .line 201
    .line 202
    invoke-interface {v5}, Laaxu;->c()Z

    .line 203
    .line 204
    .line 205
    move-result v6

    .line 206
    if-nez v6, :cond_0

    .line 207
    .line 208
    invoke-static {v5}, Laaxe;->E(Laaxu;)Laaxu;

    .line 209
    .line 210
    .line 211
    move-result-object v5

    .line 212
    iput-object v5, v3, Lyol;->c:Laaxu;

    .line 213
    .line 214
    :cond_0
    iget-object v3, v3, Lyol;->c:Laaxu;

    .line 215
    .line 216
    invoke-interface {v3, v2}, Laaxu;->add(Ljava/lang/Object;)Z

    .line 217
    .line 218
    .line 219
    iget-boolean v1, v1, Lydn;->e:Z

    .line 220
    .line 221
    if-eqz v1, :cond_1

    .line 222
    .line 223
    invoke-virtual {v0}, Laawz;->O()V

    .line 224
    .line 225
    .line 226
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 227
    .line 228
    check-cast v1, Lyol;

    .line 229
    .line 230
    iput v4, v1, Lyol;->b:I

    .line 231
    .line 232
    :cond_1
    goto/16 :goto_0

    .line 233
    .line 234
    :cond_2
    new-instance p0, Ljava/security/GeneralSecurityException;

    .line 235
    .line 236
    const-string p1, "Passed in configuration cannot be used to parse and serialize proto keysets."

    .line 237
    .line 238
    invoke-direct {p0, p1}, Ljava/security/GeneralSecurityException;-><init>(Ljava/lang/String;)V

    .line 239
    .line 240
    .line 241
    throw p0

    .line 242
    :cond_3
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    check-cast p0, Lyol;

    .line 247
    .line 248
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    const-string v1, "KeysetHandle{entries=["

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    :goto_0
    iget-object v2, p0, Lydo;->a:Ljava/util/List;

    .line 10
    .line 11
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-ge v1, v3, :cond_1

    .line 16
    .line 17
    if-lez v1, :cond_0

    .line 18
    .line 19
    const-string v3, ", "

    .line 20
    .line 21
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    :cond_0
    invoke-interface {v2, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Lydn;

    .line 29
    .line 30
    const-string v3, "Entry{status="

    .line 31
    .line 32
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    iget-object v3, v2, Lydn;->c:Lydh;

    .line 36
    .line 37
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const-string v3, ", keyId="

    .line 41
    .line 42
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    iget v3, v2, Lydn;->d:I

    .line 46
    .line 47
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 48
    .line 49
    .line 50
    const-string v3, ", parameters=\'"

    .line 51
    .line 52
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    iget-object v3, v2, Lydn;->b:Lydf;

    .line 56
    .line 57
    invoke-virtual {v3}, Lydf;->a()Lyds;

    .line 58
    .line 59
    .line 60
    move-result-object v3

    .line 61
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 62
    .line 63
    .line 64
    const-string v3, "\', isPrimary="

    .line 65
    .line 66
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 67
    .line 68
    .line 69
    iget-boolean v2, v2, Lydn;->e:Z

    .line 70
    .line 71
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    const/16 v2, 0x7d

    .line 75
    .line 76
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    add-int/lit8 v1, v1, 0x1

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_1
    const-string p0, "]}"

    .line 83
    .line 84
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    return-object p0
.end method
