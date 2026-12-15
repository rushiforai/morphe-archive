.class public final Luhi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luho;


# static fields
.field public static final a:Luhh;


# instance fields
.field private final b:Luhh;

.field private final c:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Luhf;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Luhf;-><init>(I)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Luhi;->a:Luhh;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 0

    .line 9
    const/4 p0, 0x0

    throw p0
.end method

.method public constructor <init>(Luhh;Lwyx;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luhi;->b:Luhh;

    .line 5
    .line 6
    iput-object p2, p0, Luhi;->c:Lwyx;

    .line 7
    .line 8
    return-void
.end method

.method private static b(Lyxx;Luln;Luld;)V
    .locals 3

    .line 1
    invoke-virtual {p0}, Lyxx;->k()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :try_start_0
    new-instance v0, Ljava/text/SimpleDateFormat;

    .line 6
    .line 7
    const-string v1, "yyyy-MM-dd\'T\'HH:mm:ssX"

    .line 8
    .line 9
    sget-object v2, Luha;->a:Ljava/util/Locale;

    .line 10
    .line 11
    invoke-direct {v0, v1, v2}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0}, Ljava/text/SimpleDateFormat;->parse(Ljava/lang/String;)Ljava/util/Date;

    .line 15
    .line 16
    .line 17
    move-result-object p0
    :try_end_0
    .catch Ljava/text/ParseException; {:try_start_0 .. :try_end_0} :catch_0

    .line 18
    invoke-virtual {p1, p0}, Luln;->j(Ljava/util/Date;)V

    .line 19
    .line 20
    .line 21
    return-void

    .line 22
    :catch_0
    move-exception p1

    .line 23
    new-instance v0, Luhn;

    .line 24
    .line 25
    const/4 v1, 0x2

    .line 26
    new-array v1, v1, [Ljava/lang/Object;

    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    aput-object p0, v1, v2

    .line 30
    .line 31
    const/4 p0, 0x1

    .line 32
    aput-object p2, v1, p0

    .line 33
    .line 34
    const-string p0, "Error parsing expiry date %s for superpack %s"

    .line 35
    .line 36
    invoke-static {p0, v1}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-direct {v0, p0, p1}, Luhn;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 41
    .line 42
    .line 43
    throw v0
.end method

.method private static c(Lyxx;Luhd;)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lyxx;->m()V

    .line 2
    .line 3
    .line 4
    :goto_0
    invoke-virtual {p0}, Lyxx;->q()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Lyxx;->k()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-interface {p1, v0}, Luhd;->a(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p0}, Lyxx;->o()V

    .line 19
    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final d()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "JsonManifestParser"

    .line 2
    .line 3
    return-object p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p1, p0, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Luhi;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Luhi;

    .line 10
    .line 11
    iget-object v1, p0, Luhi;->b:Luhh;

    .line 12
    .line 13
    iget-object v3, p1, Luhi;->b:Luhh;

    .line 14
    .line 15
    invoke-virtual {v1, v3}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Luhi;->c:Lwyx;

    .line 22
    .line 23
    iget-object p1, p1, Luhi;->c:Lwyx;

    .line 24
    .line 25
    invoke-static {p0, p1}, Lwcs;->ae(Ljava/util/List;Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result p0

    .line 29
    if-nez p0, :cond_1

    .line 30
    .line 31
    :cond_0
    move v0, v2

    .line 32
    :cond_1
    return v0
.end method

.method public final hashCode()I
    .locals 2

    .line 1
    iget-object v0, p0, Luhi;->b:Luhh;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0xf4243

    .line 8
    .line 9
    .line 10
    xor-int/2addr v0, v1

    .line 11
    iget-object p0, p0, Luhi;->c:Lwyx;

    .line 12
    .line 13
    mul-int/2addr v0, v1

    .line 14
    invoke-virtual {p0}, Lwyx;->hashCode()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    xor-int/2addr v0, p0

    .line 19
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Luhi;->c:Lwyx;

    .line 2
    .line 3
    iget-object p0, p0, Luhi;->b:Luhh;

    .line 4
    .line 5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    new-instance v1, Ljava/lang/StringBuilder;

    .line 14
    .line 15
    const-string v2, "JsonManifestParser{extraHandler="

    .line 16
    .line 17
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    const-string p0, ", indexSpecs="

    .line 24
    .line 25
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    const/16 p0, 0x7d

    .line 32
    .line 33
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method

.method public final w(Ljava/io/InputStream;Ljava/lang/String;I)Luhz;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    const-string v3, "version"

    .line 8
    .line 9
    new-instance v4, Lxnu;

    .line 10
    .line 11
    invoke-direct {v4}, Lxnu;-><init>()V

    .line 12
    .line 13
    .line 14
    :try_start_0
    new-instance v5, Ljava/io/InputStreamReader;
    :try_end_0
    .catch Ljava/lang/IllegalStateException; {:try_start_0 .. :try_end_0} :catch_5
    .catch Lyxt; {:try_start_0 .. :try_end_0} :catch_4
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 15
    .line 16
    move-object/from16 v6, p1

    .line 17
    .line 18
    :try_start_1
    invoke-direct {v5, v6}, Ljava/io/InputStreamReader;-><init>(Ljava/io/InputStream;)V

    .line 19
    .line 20
    .line 21
    invoke-virtual {v4, v5}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 22
    .line 23
    .line 24
    new-instance v6, Lyxx;

    .line 25
    .line 26
    invoke-direct {v6, v5}, Lyxx;-><init>(Ljava/io/Reader;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v4, v6}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 30
    .line 31
    .line 32
    sget-object v5, Lyxu;->a:Lyxu;

    .line 33
    .line 34
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iput-object v5, v6, Lyxx;->b:Lyxu;

    .line 38
    .line 39
    invoke-virtual {v6}, Lyxx;->n()V

    .line 40
    .line 41
    .line 42
    invoke-static {}, Luhz;->f()Luhy;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    int-to-long v7, v2

    .line 47
    invoke-static {v3, v7, v8}, Lulc;->n(Ljava/lang/String;J)V

    .line 48
    .line 49
    .line 50
    new-instance v7, Lujd;

    .line 51
    .line 52
    invoke-direct {v7, v1, v2}, Lujd;-><init>(Ljava/lang/String;I)V

    .line 53
    .line 54
    .line 55
    new-instance v8, Ljava/util/ArrayList;

    .line 56
    .line 57
    invoke-direct {v8}, Ljava/util/ArrayList;-><init>()V

    .line 58
    .line 59
    .line 60
    new-instance v9, Ljava/util/HashMap;

    .line 61
    .line 62
    invoke-direct {v9}, Ljava/util/HashMap;-><init>()V

    .line 63
    .line 64
    .line 65
    const/4 v11, 0x0

    .line 66
    const/4 v12, 0x0

    .line 67
    :goto_0
    invoke-virtual {v6}, Lyxx;->q()Z

    .line 68
    .line 69
    .line 70
    move-result v13

    .line 71
    if-eqz v13, :cond_a

    .line 72
    .line 73
    invoke-virtual {v6}, Lyxx;->i()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v13

    .line 77
    invoke-virtual {v13}, Ljava/lang/String;->hashCode()I

    .line 78
    .line 79
    .line 80
    move-result v15
    :try_end_1
    .catch Ljava/lang/IllegalStateException; {:try_start_1 .. :try_end_1} :catch_3
    .catch Lyxt; {:try_start_1 .. :try_end_1} :catch_2
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 81
    const-string v10, "download_packing_scheme"

    .line 82
    .line 83
    const-string v14, "name"

    .line 84
    .line 85
    move/from16 v16, v15

    .line 86
    .line 87
    sparse-switch v16, :sswitch_data_0

    .line 88
    .line 89
    .line 90
    goto/16 :goto_8

    .line 91
    .line 92
    :sswitch_0
    invoke-virtual {v13, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result v10

    .line 96
    if-eqz v10, :cond_6

    .line 97
    .line 98
    :try_start_2
    invoke-virtual {v6}, Lyxx;->k()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object v12
    :try_end_2
    .catch Ljava/lang/IllegalStateException; {:try_start_2 .. :try_end_2} :catch_5
    .catch Lyxt; {:try_start_2 .. :try_end_2} :catch_4
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 102
    move-object/from16 v22, v3

    .line 103
    .line 104
    move-object/from16 v23, v4

    .line 105
    .line 106
    goto/16 :goto_c

    .line 107
    .line 108
    :sswitch_1
    invoke-virtual {v13, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result v10

    .line 112
    if-eqz v10, :cond_6

    .line 113
    .line 114
    move-object/from16 v22, v3

    .line 115
    .line 116
    move-object/from16 v23, v4

    .line 117
    .line 118
    goto/16 :goto_9

    .line 119
    .line 120
    :sswitch_2
    const-string v15, "packs"

    .line 121
    .line 122
    invoke-virtual {v13, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    move-result v15

    .line 126
    if-eqz v15, :cond_6

    .line 127
    .line 128
    :try_start_3
    invoke-virtual {v6}, Lyxx;->m()V

    .line 129
    .line 130
    .line 131
    :goto_1
    invoke-virtual {v6}, Lyxx;->q()Z

    .line 132
    .line 133
    .line 134
    move-result v13

    .line 135
    if-eqz v13, :cond_5

    .line 136
    .line 137
    invoke-virtual {v6}, Lyxx;->n()V

    .line 138
    .line 139
    .line 140
    invoke-static {}, Lulo;->p()Luln;

    .line 141
    .line 142
    .line 143
    move-result-object v13

    .line 144
    const/16 v17, 0x1

    .line 145
    .line 146
    const/16 v18, 0x0

    .line 147
    .line 148
    const/16 v19, 0x0

    .line 149
    .line 150
    const/16 v20, 0x0

    .line 151
    .line 152
    :goto_2
    invoke-virtual {v6}, Lyxx;->q()Z

    .line 153
    .line 154
    .line 155
    move-result v21

    .line 156
    if-eqz v21, :cond_2

    .line 157
    .line 158
    invoke-virtual {v6}, Lyxx;->i()Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v15

    .line 162
    invoke-virtual {v15}, Ljava/lang/String;->hashCode()I

    .line 163
    .line 164
    .line 165
    move-result v22
    :try_end_3
    .catch Ljava/lang/IllegalStateException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Lyxt; {:try_start_3 .. :try_end_3} :catch_2
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 166
    sparse-switch v22, :sswitch_data_1

    .line 167
    .line 168
    .line 169
    move-object/from16 v22, v3

    .line 170
    .line 171
    goto :goto_4

    .line 172
    :sswitch_3
    move-object/from16 v22, v3

    .line 173
    .line 174
    const-string v3, "namespace"

    .line 175
    .line 176
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 177
    .line 178
    .line 179
    move-result v3

    .line 180
    if-eqz v3, :cond_0

    .line 181
    .line 182
    :try_start_4
    invoke-virtual {v6}, Lyxx;->k()Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v3

    .line 186
    invoke-virtual {v13, v3}, Luln;->m(Ljava/lang/String;)V
    :try_end_4
    .catch Ljava/lang/IllegalStateException; {:try_start_4 .. :try_end_4} :catch_5
    .catch Lyxt; {:try_start_4 .. :try_end_4} :catch_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 187
    .line 188
    .line 189
    move-object/from16 v23, v4

    .line 190
    .line 191
    const/16 v17, 0x0

    .line 192
    .line 193
    goto/16 :goto_6

    .line 194
    .line 195
    :sswitch_4
    move-object/from16 v22, v3

    .line 196
    .line 197
    invoke-virtual {v15, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 198
    .line 199
    .line 200
    move-result v3

    .line 201
    if-eqz v3, :cond_0

    .line 202
    .line 203
    :try_start_5
    invoke-virtual {v6}, Lyxx;->k()Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v20
    :try_end_5
    .catch Ljava/lang/IllegalStateException; {:try_start_5 .. :try_end_5} :catch_5
    .catch Lyxt; {:try_start_5 .. :try_end_5} :catch_4
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 207
    goto :goto_3

    .line 208
    :sswitch_5
    move-object/from16 v22, v3

    .line 209
    .line 210
    const-string v3, "gc_priority"

    .line 211
    .line 212
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 213
    .line 214
    .line 215
    move-result v3

    .line 216
    if-eqz v3, :cond_0

    .line 217
    .line 218
    :try_start_6
    invoke-virtual {v6}, Lyxx;->d()I

    .line 219
    .line 220
    .line 221
    move-result v3

    .line 222
    invoke-virtual {v13, v3}, Luln;->k(I)V
    :try_end_6
    .catch Ljava/lang/IllegalStateException; {:try_start_6 .. :try_end_6} :catch_5
    .catch Lyxt; {:try_start_6 .. :try_end_6} :catch_4
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 223
    .line 224
    .line 225
    :goto_3
    move-object/from16 v23, v4

    .line 226
    .line 227
    goto/16 :goto_6

    .line 228
    .line 229
    :sswitch_6
    move-object/from16 v22, v3

    .line 230
    .line 231
    const-string v3, "compressed_size"

    .line 232
    .line 233
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 234
    .line 235
    .line 236
    move-result v3

    .line 237
    if-eqz v3, :cond_0

    .line 238
    .line 239
    move-object/from16 v23, v4

    .line 240
    .line 241
    :try_start_7
    invoke-virtual {v6}, Lyxx;->e()J

    .line 242
    .line 243
    .line 244
    move-result-wide v3

    .line 245
    invoke-virtual {v13, v3, v4}, Luln;->h(J)V
    :try_end_7
    .catch Ljava/lang/IllegalStateException; {:try_start_7 .. :try_end_7} :catch_1
    .catch Lyxt; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 246
    .line 247
    .line 248
    goto/16 :goto_6

    .line 249
    .line 250
    :cond_0
    :goto_4
    move-object/from16 v23, v4

    .line 251
    .line 252
    goto/16 :goto_5

    .line 253
    .line 254
    :sswitch_7
    move-object/from16 v22, v3

    .line 255
    .line 256
    move-object/from16 v23, v4

    .line 257
    .line 258
    const-string v3, "expiry_date"

    .line 259
    .line 260
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 261
    .line 262
    .line 263
    move-result v3

    .line 264
    if-eqz v3, :cond_1

    .line 265
    .line 266
    :try_start_8
    invoke-static {v6, v13, v7}, Luhi;->b(Lyxx;Luln;Luld;)V
    :try_end_8
    .catch Ljava/lang/IllegalStateException; {:try_start_8 .. :try_end_8} :catch_1
    .catch Lyxt; {:try_start_8 .. :try_end_8} :catch_0
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 267
    .line 268
    .line 269
    goto/16 :goto_6

    .line 270
    .line 271
    :sswitch_8
    move-object/from16 v22, v3

    .line 272
    .line 273
    move-object/from16 v23, v4

    .line 274
    .line 275
    const-string v3, "download_urls"

    .line 276
    .line 277
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 278
    .line 279
    .line 280
    move-result v3

    .line 281
    if-eqz v3, :cond_1

    .line 282
    .line 283
    :try_start_9
    new-instance v3, Lwys;

    .line 284
    .line 285
    const/4 v4, 0x4

    .line 286
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 287
    .line 288
    .line 289
    new-instance v4, Luhb;

    .line 290
    .line 291
    const/4 v15, 0x1

    .line 292
    invoke-direct {v4, v3, v15}, Luhb;-><init>(Ljava/lang/Object;I)V

    .line 293
    .line 294
    .line 295
    invoke-static {v6, v4}, Luhi;->c(Lyxx;Luhd;)V

    .line 296
    .line 297
    .line 298
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 299
    .line 300
    .line 301
    move-result-object v19
    :try_end_9
    .catch Ljava/lang/IllegalStateException; {:try_start_9 .. :try_end_9} :catch_1
    .catch Lyxt; {:try_start_9 .. :try_end_9} :catch_0
    .catchall {:try_start_9 .. :try_end_9} :catchall_0

    .line 302
    goto/16 :goto_6

    .line 303
    .line 304
    :sswitch_9
    move-object/from16 v22, v3

    .line 305
    .line 306
    move-object/from16 v23, v4

    .line 307
    .line 308
    const-string v3, "size"

    .line 309
    .line 310
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 311
    .line 312
    .line 313
    move-result v3

    .line 314
    if-eqz v3, :cond_1

    .line 315
    .line 316
    :try_start_a
    invoke-virtual {v6}, Lyxx;->e()J

    .line 317
    .line 318
    .line 319
    move-result-wide v3

    .line 320
    invoke-virtual {v13, v3, v4}, Luln;->n(J)V
    :try_end_a
    .catch Ljava/lang/IllegalStateException; {:try_start_a .. :try_end_a} :catch_1
    .catch Lyxt; {:try_start_a .. :try_end_a} :catch_0
    .catchall {:try_start_a .. :try_end_a} :catchall_0

    .line 321
    .line 322
    .line 323
    goto :goto_6

    .line 324
    :sswitch_a
    move-object/from16 v22, v3

    .line 325
    .line 326
    move-object/from16 v23, v4

    .line 327
    .line 328
    invoke-virtual {v15, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 329
    .line 330
    .line 331
    move-result v3

    .line 332
    if-eqz v3, :cond_1

    .line 333
    .line 334
    :try_start_b
    invoke-virtual {v6}, Lyxx;->k()Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v3

    .line 338
    invoke-virtual {v13, v3}, Luln;->l(Ljava/lang/String;)V
    :try_end_b
    .catch Ljava/lang/IllegalStateException; {:try_start_b .. :try_end_b} :catch_1
    .catch Lyxt; {:try_start_b .. :try_end_b} :catch_0
    .catchall {:try_start_b .. :try_end_b} :catchall_0

    .line 339
    .line 340
    .line 341
    move-object/from16 v18, v3

    .line 342
    .line 343
    goto :goto_6

    .line 344
    :sswitch_b
    move-object/from16 v22, v3

    .line 345
    .line 346
    move-object/from16 v23, v4

    .line 347
    .line 348
    const-string v3, "validation_schemes"

    .line 349
    .line 350
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 351
    .line 352
    .line 353
    move-result v3

    .line 354
    if-eqz v3, :cond_1

    .line 355
    .line 356
    :try_start_c
    new-instance v3, Luhb;

    .line 357
    .line 358
    const/4 v4, 0x0

    .line 359
    invoke-direct {v3, v13, v4}, Luhb;-><init>(Ljava/lang/Object;I)V

    .line 360
    .line 361
    .line 362
    invoke-static {v6, v3}, Luhi;->c(Lyxx;Luhd;)V
    :try_end_c
    .catch Ljava/lang/IllegalStateException; {:try_start_c .. :try_end_c} :catch_1
    .catch Lyxt; {:try_start_c .. :try_end_c} :catch_0
    .catchall {:try_start_c .. :try_end_c} :catchall_0

    .line 363
    .line 364
    .line 365
    goto :goto_6

    .line 366
    :sswitch_c
    move-object/from16 v22, v3

    .line 367
    .line 368
    move-object/from16 v23, v4

    .line 369
    .line 370
    const-string v3, "verify_sizes"

    .line 371
    .line 372
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 373
    .line 374
    .line 375
    move-result v3

    .line 376
    if-eqz v3, :cond_1

    .line 377
    .line 378
    :try_start_d
    invoke-virtual {v6}, Lyxx;->r()Z

    .line 379
    .line 380
    .line 381
    move-result v3

    .line 382
    invoke-virtual {v13, v3}, Luln;->o(Z)V
    :try_end_d
    .catch Ljava/lang/IllegalStateException; {:try_start_d .. :try_end_d} :catch_1
    .catch Lyxt; {:try_start_d .. :try_end_d} :catch_0
    .catchall {:try_start_d .. :try_end_d} :catchall_0

    .line 383
    .line 384
    .line 385
    goto :goto_6

    .line 386
    :sswitch_d
    move-object/from16 v22, v3

    .line 387
    .line 388
    move-object/from16 v23, v4

    .line 389
    .line 390
    const-string v3, "download_priority"

    .line 391
    .line 392
    invoke-virtual {v15, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 393
    .line 394
    .line 395
    move-result v3

    .line 396
    if-eqz v3, :cond_1

    .line 397
    .line 398
    :try_start_e
    invoke-virtual {v6}, Lyxx;->d()I

    .line 399
    .line 400
    .line 401
    move-result v3

    .line 402
    invoke-virtual {v13, v3}, Luln;->i(I)V

    .line 403
    .line 404
    .line 405
    goto :goto_6

    .line 406
    :cond_1
    :goto_5
    iget-object v3, v0, Luhi;->b:Luhh;

    .line 407
    .line 408
    invoke-interface {v3, v15, v6}, Luhh;->a(Ljava/lang/String;Lyxx;)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v3

    .line 412
    invoke-virtual {v13, v15, v3}, Luln;->e(Ljava/lang/String;Ljava/lang/Object;)V

    .line 413
    .line 414
    .line 415
    :goto_6
    move-object/from16 v3, v22

    .line 416
    .line 417
    move-object/from16 v4, v23

    .line 418
    .line 419
    goto/16 :goto_2

    .line 420
    .line 421
    :cond_2
    move-object/from16 v22, v3

    .line 422
    .line 423
    move-object/from16 v23, v4

    .line 424
    .line 425
    invoke-virtual {v6}, Lyxx;->p()V

    .line 426
    .line 427
    .line 428
    if-eqz v17, :cond_3

    .line 429
    .line 430
    invoke-virtual {v13, v1}, Luln;->m(Ljava/lang/String;)V

    .line 431
    .line 432
    .line 433
    :cond_3
    move-object/from16 v3, v18

    .line 434
    .line 435
    if-eqz v3, :cond_4

    .line 436
    .line 437
    new-instance v15, Luhe;

    .line 438
    .line 439
    move-object/from16 v17, v10

    .line 440
    .line 441
    move-object/from16 v4, v19

    .line 442
    .line 443
    move-object/from16 v10, v20

    .line 444
    .line 445
    invoke-direct {v15, v4, v10}, Luhe;-><init>(Lwyx;Ljava/lang/String;)V

    .line 446
    .line 447
    .line 448
    invoke-interface {v9, v3, v15}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 449
    .line 450
    .line 451
    goto :goto_7

    .line 452
    :cond_4
    move-object/from16 v17, v10

    .line 453
    .line 454
    :goto_7
    iput-object v7, v13, Luln;->a:Luld;

    .line 455
    .line 456
    invoke-interface {v8, v13}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 457
    .line 458
    .line 459
    move-object/from16 v10, v17

    .line 460
    .line 461
    move-object/from16 v3, v22

    .line 462
    .line 463
    move-object/from16 v4, v23

    .line 464
    .line 465
    goto/16 :goto_1

    .line 466
    .line 467
    :cond_5
    move-object/from16 v22, v3

    .line 468
    .line 469
    move-object/from16 v23, v4

    .line 470
    .line 471
    invoke-virtual {v6}, Lyxx;->o()V
    :try_end_e
    .catch Ljava/lang/IllegalStateException; {:try_start_e .. :try_end_e} :catch_1
    .catch Lyxt; {:try_start_e .. :try_end_e} :catch_0
    .catchall {:try_start_e .. :try_end_e} :catchall_0

    .line 472
    .line 473
    .line 474
    goto :goto_c

    .line 475
    :cond_6
    :goto_8
    move-object/from16 v22, v3

    .line 476
    .line 477
    move-object/from16 v23, v4

    .line 478
    .line 479
    goto :goto_a

    .line 480
    :sswitch_e
    move-object/from16 v22, v3

    .line 481
    .line 482
    move-object/from16 v23, v4

    .line 483
    .line 484
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 485
    .line 486
    .line 487
    move-result v3

    .line 488
    if-eqz v3, :cond_7

    .line 489
    .line 490
    :goto_9
    :try_start_f
    sget-object v3, Lujt;->a:Lxin;

    .line 491
    .line 492
    invoke-virtual {v6}, Lyxx;->k()Ljava/lang/String;
    :try_end_f
    .catch Ljava/lang/IllegalStateException; {:try_start_f .. :try_end_f} :catch_1
    .catch Lyxt; {:try_start_f .. :try_end_f} :catch_0
    .catchall {:try_start_f .. :try_end_f} :catchall_0

    .line 493
    .line 494
    .line 495
    goto :goto_c

    .line 496
    :sswitch_f
    move-object/from16 v22, v3

    .line 497
    .line 498
    move-object/from16 v23, v4

    .line 499
    .line 500
    const-string v3, "base_download_url"

    .line 501
    .line 502
    invoke-virtual {v13, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 503
    .line 504
    .line 505
    move-result v3

    .line 506
    if-eqz v3, :cond_7

    .line 507
    .line 508
    :try_start_10
    invoke-virtual {v6}, Lyxx;->k()Ljava/lang/String;

    .line 509
    .line 510
    .line 511
    move-result-object v11

    .line 512
    goto :goto_c

    .line 513
    :cond_7
    :goto_a
    iget-object v3, v0, Luhi;->b:Luhh;

    .line 514
    .line 515
    invoke-interface {v3, v13, v6}, Luhh;->a(Ljava/lang/String;Lyxx;)Ljava/lang/Object;

    .line 516
    .line 517
    .line 518
    move-result-object v3

    .line 519
    iget-object v4, v5, Luhy;->a:Ljava/lang/Object;

    .line 520
    .line 521
    if-nez v4, :cond_9

    .line 522
    .line 523
    iget-object v4, v5, Luhy;->b:Ljava/lang/Object;

    .line 524
    .line 525
    if-nez v4, :cond_8

    .line 526
    .line 527
    new-instance v4, Lwza;

    .line 528
    .line 529
    const/4 v10, 0x4

    .line 530
    invoke-direct {v4, v10}, Lwza;-><init>(I)V

    .line 531
    .line 532
    .line 533
    iput-object v4, v5, Luhy;->a:Ljava/lang/Object;

    .line 534
    .line 535
    goto :goto_b

    .line 536
    :cond_8
    new-instance v4, Lwza;

    .line 537
    .line 538
    const/4 v10, 0x4

    .line 539
    invoke-direct {v4, v10}, Lwza;-><init>(I)V

    .line 540
    .line 541
    .line 542
    iput-object v4, v5, Luhy;->a:Ljava/lang/Object;

    .line 543
    .line 544
    iget-object v4, v5, Luhy;->a:Ljava/lang/Object;

    .line 545
    .line 546
    iget-object v10, v5, Luhy;->b:Ljava/lang/Object;

    .line 547
    .line 548
    check-cast v4, Lwza;

    .line 549
    .line 550
    invoke-virtual {v4, v10}, Lwza;->j(Ljava/util/Map;)V

    .line 551
    .line 552
    .line 553
    const/4 v4, 0x0

    .line 554
    iput-object v4, v5, Luhy;->b:Ljava/lang/Object;

    .line 555
    .line 556
    :cond_9
    :goto_b
    iget-object v10, v5, Luhy;->a:Ljava/lang/Object;

    .line 557
    .line 558
    check-cast v10, Lwza;

    .line 559
    .line 560
    invoke-virtual {v10, v13, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 561
    .line 562
    .line 563
    :goto_c
    move-object/from16 v3, v22

    .line 564
    .line 565
    move-object/from16 v4, v23

    .line 566
    .line 567
    goto/16 :goto_0

    .line 568
    .line 569
    :cond_a
    move-object/from16 v23, v4

    .line 570
    .line 571
    invoke-virtual {v6}, Lyxx;->p()V

    .line 572
    .line 573
    .line 574
    new-instance v3, Luhc;

    .line 575
    .line 576
    invoke-direct {v3, v11, v12}, Luhc;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 577
    .line 578
    .line 579
    iget-object v4, v3, Luhc;->b:Ljava/lang/String;

    .line 580
    .line 581
    iget-object v3, v3, Luhc;->a:Ljava/lang/String;

    .line 582
    .line 583
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 584
    .line 585
    .line 586
    move-result-object v6

    .line 587
    :goto_d
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 588
    .line 589
    .line 590
    move-result v7

    .line 591
    if-eqz v7, :cond_f

    .line 592
    .line 593
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 594
    .line 595
    .line 596
    move-result-object v7

    .line 597
    check-cast v7, Luln;

    .line 598
    .line 599
    iget-object v10, v7, Luln;->b:Ljava/lang/String;

    .line 600
    .line 601
    if-eqz v10, :cond_e

    .line 602
    .line 603
    invoke-interface {v9, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 604
    .line 605
    .line 606
    move-result-object v10

    .line 607
    check-cast v10, Luhe;

    .line 608
    .line 609
    if-eqz v10, :cond_d

    .line 610
    .line 611
    iget-object v11, v10, Luhe;->b:Ljava/lang/String;

    .line 612
    .line 613
    if-nez v11, :cond_b

    .line 614
    .line 615
    move-object v11, v4

    .line 616
    :cond_b
    iput-object v11, v7, Luln;->c:Ljava/lang/String;

    .line 617
    .line 618
    iget-object v10, v10, Luhe;->a:Lwyx;

    .line 619
    .line 620
    if-eqz v10, :cond_d

    .line 621
    .line 622
    move-object v11, v10

    .line 623
    check-cast v11, Lxed;

    .line 624
    .line 625
    iget v11, v11, Lxed;->d:I

    .line 626
    .line 627
    const/4 v12, 0x0

    .line 628
    :goto_e
    if-ge v12, v11, :cond_d

    .line 629
    .line 630
    invoke-interface {v10, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 631
    .line 632
    .line 633
    move-result-object v13

    .line 634
    check-cast v13, Ljava/lang/String;

    .line 635
    .line 636
    if-eqz v3, :cond_c

    .line 637
    .line 638
    new-instance v14, Ljava/net/URL;

    .line 639
    .line 640
    new-instance v15, Ljava/net/URL;

    .line 641
    .line 642
    invoke-direct {v15, v3}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    .line 643
    .line 644
    .line 645
    invoke-direct {v14, v15, v13}, Ljava/net/URL;-><init>(Ljava/net/URL;Ljava/lang/String;)V

    .line 646
    .line 647
    .line 648
    invoke-virtual {v14}, Ljava/net/URL;->toString()Ljava/lang/String;

    .line 649
    .line 650
    .line 651
    move-result-object v13

    .line 652
    :cond_c
    invoke-virtual {v7, v13}, Luln;->d(Ljava/lang/String;)V

    .line 653
    .line 654
    .line 655
    add-int/lit8 v12, v12, 0x1

    .line 656
    .line 657
    goto :goto_e

    .line 658
    :cond_d
    goto :goto_d

    .line 659
    :cond_e
    const-string v0, "Property \"name\" has not been set"

    .line 660
    .line 661
    new-instance v3, Ljava/lang/IllegalStateException;

    .line 662
    .line 663
    invoke-direct {v3, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 664
    .line 665
    .line 666
    throw v3

    .line 667
    :cond_f
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 668
    .line 669
    .line 670
    move-result-object v3

    .line 671
    :goto_f
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 672
    .line 673
    .line 674
    move-result v4

    .line 675
    if-eqz v4, :cond_10

    .line 676
    .line 677
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 678
    .line 679
    .line 680
    move-result-object v4

    .line 681
    check-cast v4, Luln;

    .line 682
    .line 683
    invoke-virtual {v4}, Luln;->a()Lulo;

    .line 684
    .line 685
    .line 686
    move-result-object v4

    .line 687
    invoke-virtual {v5, v4}, Luhy;->b(Lulo;)V

    .line 688
    .line 689
    .line 690
    goto :goto_f

    .line 691
    :cond_10
    invoke-virtual {v5, v1}, Luhy;->e(Ljava/lang/String;)V

    .line 692
    .line 693
    .line 694
    invoke-virtual {v5, v2}, Luhy;->f(I)V

    .line 695
    .line 696
    .line 697
    iget-object v0, v0, Luhi;->c:Lwyx;

    .line 698
    .line 699
    invoke-virtual {v5, v0}, Luhy;->d(Lwyx;)V

    .line 700
    .line 701
    .line 702
    invoke-virtual {v5}, Luhy;->a()Luhz;

    .line 703
    .line 704
    .line 705
    move-result-object v0
    :try_end_10
    .catch Ljava/lang/IllegalStateException; {:try_start_10 .. :try_end_10} :catch_1
    .catch Lyxt; {:try_start_10 .. :try_end_10} :catch_0
    .catchall {:try_start_10 .. :try_end_10} :catchall_0

    .line 706
    invoke-virtual/range {v23 .. v23}, Lxnu;->close()V

    .line 707
    .line 708
    .line 709
    return-object v0

    .line 710
    :catchall_0
    move-exception v0

    .line 711
    goto :goto_12

    .line 712
    :catch_0
    move-exception v0

    .line 713
    goto :goto_11

    .line 714
    :catch_1
    move-exception v0

    .line 715
    goto :goto_11

    .line 716
    :catch_2
    move-exception v0

    .line 717
    goto :goto_10

    .line 718
    :catch_3
    move-exception v0

    .line 719
    :goto_10
    move-object/from16 v23, v4

    .line 720
    .line 721
    :goto_11
    move-object/from16 v3, v23

    .line 722
    .line 723
    goto :goto_14

    .line 724
    :catchall_1
    move-exception v0

    .line 725
    move-object/from16 v23, v4

    .line 726
    .line 727
    :goto_12
    :try_start_11
    const-class v1, Luhn;
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_2

    .line 728
    .line 729
    move-object/from16 v3, v23

    .line 730
    .line 731
    :try_start_12
    invoke-virtual {v3, v0, v1}, Lxnu;->b(Ljava/lang/Throwable;Ljava/lang/Class;)Ljava/lang/RuntimeException;

    .line 732
    .line 733
    .line 734
    move-result-object v0

    .line 735
    throw v0

    .line 736
    :catchall_2
    move-exception v0

    .line 737
    move-object/from16 v3, v23

    .line 738
    .line 739
    goto :goto_15

    .line 740
    :catch_4
    move-exception v0

    .line 741
    goto :goto_13

    .line 742
    :catch_5
    move-exception v0

    .line 743
    :goto_13
    move-object v3, v4

    .line 744
    :goto_14
    new-instance v4, Luhn;

    .line 745
    .line 746
    const-string v5, "Failed to parse manifest for "

    .line 747
    .line 748
    const-string v6, ", version: "

    .line 749
    .line 750
    invoke-static {v2, v1, v5, v6}, Ldkc;->i(ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 751
    .line 752
    .line 753
    move-result-object v1

    .line 754
    invoke-direct {v4, v1, v0}, Luhn;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 755
    .line 756
    .line 757
    throw v4
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_3

    .line 758
    :catchall_3
    move-exception v0

    .line 759
    :goto_15
    invoke-virtual {v3}, Lxnu;->close()V

    .line 760
    .line 761
    .line 762
    throw v0

    .line 763
    :sswitch_data_0
    .sparse-switch
        -0x67e3081a -> :sswitch_f
        0x337a8b -> :sswitch_e
        0x657e17a -> :sswitch_2
        0x14f51cd8 -> :sswitch_1
        0x3b4f3412 -> :sswitch_0
    .end sparse-switch

    .line 764
    .line 765
    .line 766
    .line 767
    .line 768
    .line 769
    .line 770
    .line 771
    .line 772
    .line 773
    .line 774
    .line 775
    .line 776
    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    .line 782
    .line 783
    .line 784
    .line 785
    :sswitch_data_1
    .sparse-switch
        -0x50880485 -> :sswitch_d
        -0xff0f2b4 -> :sswitch_c
        -0x7331a58 -> :sswitch_b
        0x337a8b -> :sswitch_a
        0x35e001 -> :sswitch_9
        0x1e6ee3b -> :sswitch_8
        0x1c5df33a -> :sswitch_7
        0x1d2779ff -> :sswitch_6
        0x205855a7 -> :sswitch_5
        0x3b4f3412 -> :sswitch_4
        0x4aa3555b -> :sswitch_3
    .end sparse-switch
.end method
