.class public final Lddi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Cloneable;


# instance fields
.field public final a:Lddl;


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lddl;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1, v1, v1}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lddi;->a:Lddl;

    .line 11
    .line 12
    return-void
.end method

.method public constructor <init>(Lddl;)V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lddi;->a:Lddl;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/Object;
    .locals 5

    .line 1
    invoke-static {p1}, Lfhf;->aG(Ljava/lang/String;)V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lddi;->a:Lddl;

    .line 5
    .line 6
    invoke-static {p1, p2}, Lfhf;->av(Ljava/lang/String;Ljava/lang/String;)Lddp;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const/4 p2, 0x0

    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-static {p0, p1, p2, v0}, Lfhf;->ay(Lddl;Lddp;ZLddu;)Lddl;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    if-eqz p0, :cond_e

    .line 17
    .line 18
    if-eqz p3, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-virtual {p1}, Lddu;->c()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    new-instance p0, Ldda;

    .line 31
    .line 32
    const-string p1, "Property must be simple when a value type is requested"

    .line 33
    .line 34
    const/16 p2, 0x66

    .line 35
    .line 36
    invoke-direct {p0, p1, p2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 37
    .line 38
    .line 39
    throw p0

    .line 40
    :cond_0
    iget-object v0, p0, Lddl;->b:Ljava/lang/String;

    .line 41
    .line 42
    const-string p1, "Empty convert-string"

    .line 43
    .line 44
    const/4 v1, 0x1

    .line 45
    const/4 v2, 0x5

    .line 46
    if-eq p3, v1, :cond_a

    .line 47
    .line 48
    const/16 p2, 0x10

    .line 49
    .line 50
    const-string v1, "0x"

    .line 51
    .line 52
    const/4 v3, 0x2

    .line 53
    if-eq p3, v3, :cond_7

    .line 54
    .line 55
    const/4 v4, 0x3

    .line 56
    if-eq p3, v4, :cond_4

    .line 57
    .line 58
    const/4 p2, 0x4

    .line 59
    if-eq p3, p2, :cond_2

    .line 60
    .line 61
    if-eq p3, v2, :cond_1

    .line 62
    .line 63
    if-nez v0, :cond_e

    .line 64
    .line 65
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    invoke-virtual {p0}, Lddu;->c()Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    if-nez p0, :cond_e

    .line 74
    .line 75
    const-string v0, ""

    .line 76
    .line 77
    return-object v0

    .line 78
    :cond_1
    invoke-static {v0}, Lfhf;->aJ(Ljava/lang/String;)Lddh;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    return-object v0

    .line 83
    :cond_2
    new-instance p0, Ljava/lang/Double;

    .line 84
    .line 85
    if-eqz v0, :cond_3

    .line 86
    .line 87
    :try_start_0
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 88
    .line 89
    .line 90
    move-result p2

    .line 91
    if-eqz p2, :cond_3

    .line 92
    .line 93
    invoke-static {v0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    .line 94
    .line 95
    .line 96
    move-result-wide p1
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 97
    invoke-direct {p0, p1, p2}, Ljava/lang/Double;-><init>(D)V

    .line 98
    .line 99
    .line 100
    goto/16 :goto_3

    .line 101
    .line 102
    :cond_3
    :try_start_1
    new-instance p0, Ldda;

    .line 103
    .line 104
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 105
    .line 106
    .line 107
    throw p0
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0

    .line 108
    :catch_0
    new-instance p0, Ldda;

    .line 109
    .line 110
    const-string p1, "Invalid double string"

    .line 111
    .line 112
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 113
    .line 114
    .line 115
    throw p0

    .line 116
    :cond_4
    new-instance p0, Ljava/lang/Long;

    .line 117
    .line 118
    if-eqz v0, :cond_6

    .line 119
    .line 120
    :try_start_2
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 121
    .line 122
    .line 123
    move-result p3

    .line 124
    if-eqz p3, :cond_6

    .line 125
    .line 126
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 127
    .line 128
    .line 129
    move-result p1

    .line 130
    if-eqz p1, :cond_5

    .line 131
    .line 132
    invoke-virtual {v0, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-static {p1, p2}, Ljava/lang/Long;->parseLong(Ljava/lang/String;I)J

    .line 137
    .line 138
    .line 139
    move-result-wide p1

    .line 140
    goto :goto_0

    .line 141
    :cond_5
    invoke-static {v0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 142
    .line 143
    .line 144
    move-result-wide p1
    :try_end_2
    .catch Ljava/lang/NumberFormatException; {:try_start_2 .. :try_end_2} :catch_1

    .line 145
    :goto_0
    invoke-direct {p0, p1, p2}, Ljava/lang/Long;-><init>(J)V

    .line 146
    .line 147
    .line 148
    goto/16 :goto_3

    .line 149
    .line 150
    :cond_6
    :try_start_3
    new-instance p0, Ldda;

    .line 151
    .line 152
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 153
    .line 154
    .line 155
    throw p0
    :try_end_3
    .catch Ljava/lang/NumberFormatException; {:try_start_3 .. :try_end_3} :catch_1

    .line 156
    :catch_1
    new-instance p0, Ldda;

    .line 157
    .line 158
    const-string p1, "Invalid long string"

    .line 159
    .line 160
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 161
    .line 162
    .line 163
    throw p0

    .line 164
    :cond_7
    new-instance p0, Ljava/lang/Integer;

    .line 165
    .line 166
    if-eqz v0, :cond_9

    .line 167
    .line 168
    :try_start_4
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 169
    .line 170
    .line 171
    move-result p3

    .line 172
    if-eqz p3, :cond_9

    .line 173
    .line 174
    invoke-virtual {v0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 175
    .line 176
    .line 177
    move-result p1

    .line 178
    if-eqz p1, :cond_8

    .line 179
    .line 180
    invoke-virtual {v0, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    invoke-static {p1, p2}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;I)I

    .line 185
    .line 186
    .line 187
    move-result p1

    .line 188
    goto :goto_1

    .line 189
    :cond_8
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 190
    .line 191
    .line 192
    move-result p1
    :try_end_4
    .catch Ljava/lang/NumberFormatException; {:try_start_4 .. :try_end_4} :catch_2

    .line 193
    :goto_1
    invoke-direct {p0, p1}, Ljava/lang/Integer;-><init>(I)V

    .line 194
    .line 195
    .line 196
    goto :goto_3

    .line 197
    :cond_9
    :try_start_5
    new-instance p0, Ldda;

    .line 198
    .line 199
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 200
    .line 201
    .line 202
    throw p0
    :try_end_5
    .catch Ljava/lang/NumberFormatException; {:try_start_5 .. :try_end_5} :catch_2

    .line 203
    :catch_2
    new-instance p0, Ldda;

    .line 204
    .line 205
    const-string p1, "Invalid integer string"

    .line 206
    .line 207
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 208
    .line 209
    .line 210
    throw p0

    .line 211
    :cond_a
    new-instance p0, Ljava/lang/Boolean;

    .line 212
    .line 213
    if-eqz v0, :cond_d

    .line 214
    .line 215
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 216
    .line 217
    .line 218
    move-result p3

    .line 219
    if-eqz p3, :cond_d

    .line 220
    .line 221
    invoke-virtual {v0}, Ljava/lang/String;->toLowerCase()Ljava/lang/String;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    :try_start_6
    invoke-static {p1}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 226
    .line 227
    .line 228
    move-result p1
    :try_end_6
    .catch Ljava/lang/NumberFormatException; {:try_start_6 .. :try_end_6} :catch_3

    .line 229
    if-eqz p1, :cond_c

    .line 230
    .line 231
    goto :goto_2

    .line 232
    :catch_3
    const-string p3, "true"

    .line 233
    .line 234
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 235
    .line 236
    .line 237
    move-result p3

    .line 238
    if-nez p3, :cond_b

    .line 239
    .line 240
    const-string p3, "t"

    .line 241
    .line 242
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 243
    .line 244
    .line 245
    move-result p3

    .line 246
    if-nez p3, :cond_b

    .line 247
    .line 248
    const-string p3, "on"

    .line 249
    .line 250
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 251
    .line 252
    .line 253
    move-result p3

    .line 254
    if-nez p3, :cond_b

    .line 255
    .line 256
    const-string p3, "yes"

    .line 257
    .line 258
    invoke-virtual {p3, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    move-result p1

    .line 262
    if-eqz p1, :cond_c

    .line 263
    .line 264
    :cond_b
    :goto_2
    move p2, v1

    .line 265
    :cond_c
    invoke-direct {p0, p2}, Ljava/lang/Boolean;-><init>(Z)V

    .line 266
    .line 267
    .line 268
    :goto_3
    move-object v0, p0

    .line 269
    goto :goto_4

    .line 270
    :cond_d
    new-instance p0, Ldda;

    .line 271
    .line 272
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 273
    .line 274
    .line 275
    throw p0

    .line 276
    :cond_e
    :goto_4
    return-object v0
.end method

.method public final b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, p2, v0}, Lddi;->a(Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/Object;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    check-cast p0, Ljava/lang/String;

    .line 7
    .line 8
    return-object p0
.end method

.method public final c(Ljava/lang/String;)V
    .locals 21

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    const-string v1, "http://purl.org/dc/elements/1.1/"

    .line 4
    .line 5
    invoke-static {v1}, Lfhf;->aG(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v2, ""

    .line 9
    .line 10
    invoke-static {v2}, Lddg;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    const-string v3, "x-default"

    .line 15
    .line 16
    invoke-static {v3}, Lddg;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    const-string v5, "rights"

    .line 21
    .line 22
    invoke-static {v1, v5}, Lfhf;->av(Ljava/lang/String;Ljava/lang/String;)Lddp;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    new-instance v5, Lddu;

    .line 27
    .line 28
    const/16 v6, 0x1e00

    .line 29
    .line 30
    invoke-direct {v5, v6}, Lddu;-><init>(I)V

    .line 31
    .line 32
    .line 33
    move-object/from16 v6, p0

    .line 34
    .line 35
    iget-object v6, v6, Lddi;->a:Lddl;

    .line 36
    .line 37
    const/4 v7, 0x1

    .line 38
    invoke-static {v6, v1, v7, v5}, Lfhf;->ay(Lddl;Lddp;ZLddu;)Lddl;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    const/16 v5, 0x66

    .line 43
    .line 44
    if-eqz v1, :cond_23

    .line 45
    .line 46
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 47
    .line 48
    .line 49
    move-result-object v6

    .line 50
    const/16 v8, 0x1000

    .line 51
    .line 52
    invoke-virtual {v6, v8}, Ldds;->g(I)Z

    .line 53
    .line 54
    .line 55
    move-result v6

    .line 56
    if-nez v6, :cond_1

    .line 57
    .line 58
    invoke-virtual {v1}, Lddl;->s()Z

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-nez v6, :cond_0

    .line 63
    .line 64
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 65
    .line 66
    .line 67
    move-result-object v6

    .line 68
    const/16 v9, 0x800

    .line 69
    .line 70
    invoke-virtual {v6, v9}, Ldds;->g(I)Z

    .line 71
    .line 72
    .line 73
    move-result v6

    .line 74
    if-eqz v6, :cond_0

    .line 75
    .line 76
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 77
    .line 78
    .line 79
    move-result-object v6

    .line 80
    invoke-virtual {v6, v8, v7}, Ldds;->e(IZ)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_0
    new-instance v0, Ldda;

    .line 85
    .line 86
    const-string v1, "Specified property is no alt-text array"

    .line 87
    .line 88
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 89
    .line 90
    .line 91
    throw v0

    .line 92
    :cond_1
    :goto_0
    invoke-virtual {v1}, Lddl;->h()Ljava/util/Iterator;

    .line 93
    .line 94
    .line 95
    move-result-object v6

    .line 96
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 97
    .line 98
    .line 99
    move-result v9

    .line 100
    const-string v10, "xml:lang"

    .line 101
    .line 102
    const/4 v12, 0x0

    .line 103
    if-eqz v9, :cond_4

    .line 104
    .line 105
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v9

    .line 109
    check-cast v9, Lddl;

    .line 110
    .line 111
    invoke-virtual {v9}, Lddl;->t()Z

    .line 112
    .line 113
    .line 114
    move-result v13

    .line 115
    if-eqz v13, :cond_3

    .line 116
    .line 117
    invoke-virtual {v9, v7}, Lddl;->f(I)Lddl;

    .line 118
    .line 119
    .line 120
    move-result-object v13

    .line 121
    iget-object v13, v13, Lddl;->a:Ljava/lang/String;

    .line 122
    .line 123
    invoke-virtual {v10, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v13

    .line 127
    if-eqz v13, :cond_3

    .line 128
    .line 129
    invoke-virtual {v9, v7}, Lddl;->f(I)Lddl;

    .line 130
    .line 131
    .line 132
    move-result-object v13

    .line 133
    iget-object v13, v13, Lddl;->b:Ljava/lang/String;

    .line 134
    .line 135
    invoke-virtual {v3, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v13

    .line 139
    if-eqz v13, :cond_2

    .line 140
    .line 141
    move v6, v7

    .line 142
    goto :goto_2

    .line 143
    :cond_2
    goto :goto_1

    .line 144
    :cond_3
    new-instance v0, Ldda;

    .line 145
    .line 146
    const-string v1, "Language qualifier must be first"

    .line 147
    .line 148
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 149
    .line 150
    .line 151
    throw v0

    .line 152
    :cond_4
    move v6, v12

    .line 153
    const/4 v9, 0x0

    .line 154
    :goto_2
    if-eqz v9, :cond_5

    .line 155
    .line 156
    invoke-virtual {v1}, Lddl;->a()I

    .line 157
    .line 158
    .line 159
    move-result v13

    .line 160
    if-le v13, v7, :cond_5

    .line 161
    .line 162
    invoke-virtual {v1, v9}, Lddl;->n(Lddl;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v1, v9}, Lddl;->u(Lddl;)V

    .line 166
    .line 167
    .line 168
    :cond_5
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 169
    .line 170
    .line 171
    move-result-object v13

    .line 172
    invoke-virtual {v13, v8}, Ldds;->g(I)Z

    .line 173
    .line 174
    .line 175
    move-result v8

    .line 176
    if-eqz v8, :cond_22

    .line 177
    .line 178
    invoke-virtual {v1}, Lddl;->s()Z

    .line 179
    .line 180
    .line 181
    move-result v8

    .line 182
    const/4 v15, 0x3

    .line 183
    const/16 p0, 0x0

    .line 184
    .line 185
    const/4 v11, 0x2

    .line 186
    if-nez v8, :cond_6

    .line 187
    .line 188
    new-array v2, v11, [Ljava/lang/Object;

    .line 189
    .line 190
    new-instance v5, Ljava/lang/Integer;

    .line 191
    .line 192
    invoke-direct {v5, v12}, Ljava/lang/Integer;-><init>(I)V

    .line 193
    .line 194
    .line 195
    aput-object v5, v2, v12

    .line 196
    .line 197
    aput-object p0, v2, v7

    .line 198
    .line 199
    move/from16 v16, v12

    .line 200
    .line 201
    goto/16 :goto_5

    .line 202
    .line 203
    :cond_6
    invoke-virtual {v1}, Lddl;->h()Ljava/util/Iterator;

    .line 204
    .line 205
    .line 206
    move-result-object v8

    .line 207
    move-object/from16 v17, p0

    .line 208
    .line 209
    move-object/from16 v18, v17

    .line 210
    .line 211
    move/from16 v16, v12

    .line 212
    .line 213
    :goto_3
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 214
    .line 215
    .line 216
    move-result v19

    .line 217
    if-eqz v19, :cond_d

    .line 218
    .line 219
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 220
    .line 221
    .line 222
    move-result-object v19

    .line 223
    move-object/from16 v13, v19

    .line 224
    .line 225
    check-cast v13, Lddl;

    .line 226
    .line 227
    invoke-virtual {v13}, Lddl;->g()Lddu;

    .line 228
    .line 229
    .line 230
    move-result-object v19

    .line 231
    invoke-virtual/range {v19 .. v19}, Lddu;->c()Z

    .line 232
    .line 233
    .line 234
    move-result v19

    .line 235
    if-nez v19, :cond_c

    .line 236
    .line 237
    invoke-virtual {v13}, Lddl;->t()Z

    .line 238
    .line 239
    .line 240
    move-result v19

    .line 241
    if-eqz v19, :cond_b

    .line 242
    .line 243
    invoke-virtual {v13, v7}, Lddl;->f(I)Lddl;

    .line 244
    .line 245
    .line 246
    move-result-object v14

    .line 247
    iget-object v14, v14, Lddl;->a:Ljava/lang/String;

    .line 248
    .line 249
    invoke-virtual {v10, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    move-result v14

    .line 253
    if-eqz v14, :cond_b

    .line 254
    .line 255
    invoke-virtual {v13, v7}, Lddl;->f(I)Lddl;

    .line 256
    .line 257
    .line 258
    move-result-object v14

    .line 259
    iget-object v14, v14, Lddl;->b:Ljava/lang/String;

    .line 260
    .line 261
    invoke-virtual {v4, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 262
    .line 263
    .line 264
    move-result v20

    .line 265
    if-eqz v20, :cond_7

    .line 266
    .line 267
    new-array v2, v11, [Ljava/lang/Object;

    .line 268
    .line 269
    new-instance v5, Ljava/lang/Integer;

    .line 270
    .line 271
    invoke-direct {v5, v7}, Ljava/lang/Integer;-><init>(I)V

    .line 272
    .line 273
    .line 274
    aput-object v5, v2, v16

    .line 275
    .line 276
    aput-object v13, v2, v7

    .line 277
    .line 278
    goto :goto_5

    .line 279
    :cond_7
    if-eqz v2, :cond_9

    .line 280
    .line 281
    invoke-virtual {v14, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 282
    .line 283
    .line 284
    move-result v20

    .line 285
    if-eqz v20, :cond_9

    .line 286
    .line 287
    if-nez v17, :cond_8

    .line 288
    .line 289
    move-object/from16 v17, v13

    .line 290
    .line 291
    :cond_8
    add-int/lit8 v12, v12, 0x1

    .line 292
    .line 293
    goto :goto_4

    .line 294
    :cond_9
    invoke-virtual {v3, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 295
    .line 296
    .line 297
    move-result v14

    .line 298
    if-eqz v14, :cond_a

    .line 299
    .line 300
    move-object/from16 v18, v13

    .line 301
    .line 302
    :cond_a
    :goto_4
    goto :goto_3

    .line 303
    :cond_b
    new-instance v0, Ldda;

    .line 304
    .line 305
    const-string v1, "Alt-text array item has no language qualifier"

    .line 306
    .line 307
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 308
    .line 309
    .line 310
    throw v0

    .line 311
    :cond_c
    new-instance v0, Ldda;

    .line 312
    .line 313
    const-string v1, "Alt-text array item is not simple"

    .line 314
    .line 315
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 316
    .line 317
    .line 318
    throw v0

    .line 319
    :cond_d
    if-ne v12, v7, :cond_e

    .line 320
    .line 321
    new-array v2, v11, [Ljava/lang/Object;

    .line 322
    .line 323
    new-instance v5, Ljava/lang/Integer;

    .line 324
    .line 325
    invoke-direct {v5, v11}, Ljava/lang/Integer;-><init>(I)V

    .line 326
    .line 327
    .line 328
    aput-object v5, v2, v16

    .line 329
    .line 330
    aput-object v17, v2, v7

    .line 331
    .line 332
    goto :goto_5

    .line 333
    :cond_e
    if-le v12, v7, :cond_f

    .line 334
    .line 335
    new-array v2, v11, [Ljava/lang/Object;

    .line 336
    .line 337
    new-instance v5, Ljava/lang/Integer;

    .line 338
    .line 339
    invoke-direct {v5, v15}, Ljava/lang/Integer;-><init>(I)V

    .line 340
    .line 341
    .line 342
    aput-object v5, v2, v16

    .line 343
    .line 344
    aput-object v17, v2, v7

    .line 345
    .line 346
    goto :goto_5

    .line 347
    :cond_f
    if-eqz v18, :cond_10

    .line 348
    .line 349
    new-array v2, v11, [Ljava/lang/Object;

    .line 350
    .line 351
    new-instance v5, Ljava/lang/Integer;

    .line 352
    .line 353
    const/4 v8, 0x4

    .line 354
    invoke-direct {v5, v8}, Ljava/lang/Integer;-><init>(I)V

    .line 355
    .line 356
    .line 357
    aput-object v5, v2, v16

    .line 358
    .line 359
    aput-object v18, v2, v7

    .line 360
    .line 361
    goto :goto_5

    .line 362
    :cond_10
    new-array v2, v11, [Ljava/lang/Object;

    .line 363
    .line 364
    new-instance v5, Ljava/lang/Integer;

    .line 365
    .line 366
    const/4 v8, 0x5

    .line 367
    invoke-direct {v5, v8}, Ljava/lang/Integer;-><init>(I)V

    .line 368
    .line 369
    .line 370
    aput-object v5, v2, v16

    .line 371
    .line 372
    invoke-virtual {v1, v7}, Lddl;->e(I)Lddl;

    .line 373
    .line 374
    .line 375
    move-result-object v5

    .line 376
    aput-object v5, v2, v7

    .line 377
    .line 378
    :goto_5
    aget-object v5, v2, v16

    .line 379
    .line 380
    check-cast v5, Ljava/lang/Integer;

    .line 381
    .line 382
    invoke-virtual {v5}, Ljava/lang/Integer;->intValue()I

    .line 383
    .line 384
    .line 385
    move-result v5

    .line 386
    aget-object v2, v2, v7

    .line 387
    .line 388
    check-cast v2, Lddl;

    .line 389
    .line 390
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 391
    .line 392
    .line 393
    move-result v8

    .line 394
    if-eqz v5, :cond_20

    .line 395
    .line 396
    if-eq v5, v7, :cond_18

    .line 397
    .line 398
    if-eq v5, v11, :cond_15

    .line 399
    .line 400
    if-eq v5, v15, :cond_14

    .line 401
    .line 402
    const/4 v2, 0x4

    .line 403
    if-eq v5, v2, :cond_12

    .line 404
    .line 405
    const/4 v2, 0x5

    .line 406
    if-ne v5, v2, :cond_11

    .line 407
    .line 408
    invoke-static {v1, v4, v0}, Lfhf;->aB(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 409
    .line 410
    .line 411
    if-nez v8, :cond_21

    .line 412
    .line 413
    goto/16 :goto_b

    .line 414
    .line 415
    :cond_11
    new-instance v0, Ldda;

    .line 416
    .line 417
    const-string v1, "Unexpected result from ChooseLocalizedText"

    .line 418
    .line 419
    const/16 v2, 0x9

    .line 420
    .line 421
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 422
    .line 423
    .line 424
    throw v0

    .line 425
    :cond_12
    if-eqz v9, :cond_13

    .line 426
    .line 427
    invoke-virtual {v1}, Lddl;->a()I

    .line 428
    .line 429
    .line 430
    move-result v2

    .line 431
    if-ne v2, v7, :cond_13

    .line 432
    .line 433
    iput-object v0, v9, Lddl;->b:Ljava/lang/String;

    .line 434
    .line 435
    :cond_13
    invoke-static {v1, v4, v0}, Lfhf;->aB(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    goto/16 :goto_b

    .line 439
    .line 440
    :cond_14
    invoke-static {v1, v4, v0}, Lfhf;->aB(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 441
    .line 442
    .line 443
    if-eqz v8, :cond_1f

    .line 444
    .line 445
    goto :goto_c

    .line 446
    :cond_15
    if-eqz v6, :cond_17

    .line 447
    .line 448
    if-eq v9, v2, :cond_16

    .line 449
    .line 450
    if-eqz v9, :cond_16

    .line 451
    .line 452
    iget-object v4, v9, Lddl;->b:Ljava/lang/String;

    .line 453
    .line 454
    iget-object v5, v2, Lddl;->b:Ljava/lang/String;

    .line 455
    .line 456
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 457
    .line 458
    .line 459
    move-result v4

    .line 460
    if-eqz v4, :cond_16

    .line 461
    .line 462
    iput-object v0, v9, Lddl;->b:Ljava/lang/String;

    .line 463
    .line 464
    :cond_16
    move v12, v7

    .line 465
    goto :goto_6

    .line 466
    :cond_17
    move/from16 v12, v16

    .line 467
    .line 468
    :goto_6
    iput-object v0, v2, Lddl;->b:Ljava/lang/String;

    .line 469
    .line 470
    goto :goto_8

    .line 471
    :cond_18
    if-nez v8, :cond_1b

    .line 472
    .line 473
    if-eqz v6, :cond_1a

    .line 474
    .line 475
    if-eq v9, v2, :cond_19

    .line 476
    .line 477
    if-eqz v9, :cond_19

    .line 478
    .line 479
    iget-object v4, v9, Lddl;->b:Ljava/lang/String;

    .line 480
    .line 481
    iget-object v5, v2, Lddl;->b:Ljava/lang/String;

    .line 482
    .line 483
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 484
    .line 485
    .line 486
    move-result v4

    .line 487
    if-eqz v4, :cond_19

    .line 488
    .line 489
    iput-object v0, v9, Lddl;->b:Ljava/lang/String;

    .line 490
    .line 491
    :cond_19
    move v12, v7

    .line 492
    goto :goto_7

    .line 493
    :cond_1a
    move/from16 v12, v16

    .line 494
    .line 495
    :goto_7
    iput-object v0, v2, Lddl;->b:Ljava/lang/String;

    .line 496
    .line 497
    :goto_8
    move v6, v12

    .line 498
    goto :goto_b

    .line 499
    :cond_1b
    invoke-virtual {v1}, Lddl;->h()Ljava/util/Iterator;

    .line 500
    .line 501
    .line 502
    move-result-object v2

    .line 503
    :goto_9
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 504
    .line 505
    .line 506
    move-result v4

    .line 507
    if-eqz v4, :cond_1e

    .line 508
    .line 509
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 510
    .line 511
    .line 512
    move-result-object v4

    .line 513
    check-cast v4, Lddl;

    .line 514
    .line 515
    if-eq v4, v9, :cond_1d

    .line 516
    .line 517
    iget-object v5, v4, Lddl;->b:Ljava/lang/String;

    .line 518
    .line 519
    if-eqz v9, :cond_1c

    .line 520
    .line 521
    iget-object v8, v9, Lddl;->b:Ljava/lang/String;

    .line 522
    .line 523
    goto :goto_a

    .line 524
    :cond_1c
    move-object/from16 v8, p0

    .line 525
    .line 526
    :goto_a
    invoke-virtual {v5, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 527
    .line 528
    .line 529
    move-result v5

    .line 530
    if-eqz v5, :cond_1d

    .line 531
    .line 532
    iput-object v0, v4, Lddl;->b:Ljava/lang/String;

    .line 533
    .line 534
    :cond_1d
    goto :goto_9

    .line 535
    :cond_1e
    if-eqz v9, :cond_1f

    .line 536
    .line 537
    iput-object v0, v9, Lddl;->b:Ljava/lang/String;

    .line 538
    .line 539
    :cond_1f
    :goto_b
    if-nez v6, :cond_21

    .line 540
    .line 541
    invoke-virtual {v1}, Lddl;->a()I

    .line 542
    .line 543
    .line 544
    move-result v2

    .line 545
    if-ne v2, v7, :cond_21

    .line 546
    .line 547
    invoke-static {v1, v3, v0}, Lfhf;->aB(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 548
    .line 549
    .line 550
    goto :goto_c

    .line 551
    :cond_20
    invoke-static {v1, v3, v0}, Lfhf;->aB(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 552
    .line 553
    .line 554
    if-nez v8, :cond_21

    .line 555
    .line 556
    invoke-static {v1, v4, v0}, Lfhf;->aB(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 557
    .line 558
    .line 559
    :cond_21
    :goto_c
    return-void

    .line 560
    :cond_22
    new-instance v0, Ldda;

    .line 561
    .line 562
    const-string v1, "Localized text array is not alt-text"

    .line 563
    .line 564
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 565
    .line 566
    .line 567
    throw v0

    .line 568
    :cond_23
    new-instance v0, Ldda;

    .line 569
    .line 570
    const-string v1, "Failed to find or create array node"

    .line 571
    .line 572
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 573
    .line 574
    .line 575
    throw v0
.end method

.method public final clone()Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object p0, p0, Lddi;->a:Lddl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lddl;->v()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Lddi;

    .line 8
    .line 9
    check-cast p0, Lddl;

    .line 10
    .line 11
    invoke-direct {v0, p0}, Lddi;-><init>(Lddl;)V

    .line 12
    .line 13
    .line 14
    return-object v0
.end method

.method public final d(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lfhf;->aG(Ljava/lang/String;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    invoke-static {v0, p3}, Lfhf;->aA(Lddu;Ljava/lang/Object;)Lddu;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    iget-object p0, p0, Lddi;->a:Lddl;

    .line 10
    .line 11
    invoke-static {p1, p2}, Lfhf;->av(Ljava/lang/String;Ljava/lang/String;)Lddp;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    const/4 p2, 0x1

    .line 16
    invoke-static {p0, p1, p2, v1}, Lfhf;->ay(Lddl;Lddp;ZLddu;)Lddl;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    const/16 p1, 0x66

    .line 21
    .line 22
    if-eqz p0, :cond_8

    .line 23
    .line 24
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-virtual {p2, v1}, Lddu;->b(Lddu;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    iget p2, p2, Ldds;->a:I

    .line 36
    .line 37
    and-int/lit16 p2, p2, 0x1f00

    .line 38
    .line 39
    if-nez p2, :cond_5

    .line 40
    .line 41
    if-nez p3, :cond_0

    .line 42
    .line 43
    move-object p3, v0

    .line 44
    :cond_0
    const/16 p1, 0x20

    .line 45
    .line 46
    if-eqz p3, :cond_3

    .line 47
    .line 48
    sget p2, Lddg;->a:I

    .line 49
    .line 50
    new-instance p2, Ljava/lang/StringBuffer;

    .line 51
    .line 52
    check-cast p3, Ljava/lang/String;

    .line 53
    .line 54
    invoke-direct {p2, p3}, Ljava/lang/StringBuffer;-><init>(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    const/4 p3, 0x0

    .line 58
    :goto_0
    invoke-virtual {p2}, Ljava/lang/StringBuffer;->length()I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-ge p3, v0, :cond_2

    .line 63
    .line 64
    invoke-virtual {p2, p3}, Ljava/lang/StringBuffer;->charAt(I)C

    .line 65
    .line 66
    .line 67
    move-result v0

    .line 68
    invoke-static {v0}, Lddg;->b(C)Z

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-eqz v0, :cond_1

    .line 73
    .line 74
    invoke-virtual {p2, p3, p1}, Ljava/lang/StringBuffer;->setCharAt(IC)V

    .line 75
    .line 76
    .line 77
    :cond_1
    add-int/lit8 p3, p3, 0x1

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_2
    invoke-virtual {p2}, Ljava/lang/StringBuffer;->toString()Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    :cond_3
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 85
    .line 86
    .line 87
    move-result-object p2

    .line 88
    invoke-virtual {p2, p1}, Ldds;->g(I)Z

    .line 89
    .line 90
    .line 91
    move-result p1

    .line 92
    if-eqz p1, :cond_4

    .line 93
    .line 94
    iget-object p1, p0, Lddl;->a:Ljava/lang/String;

    .line 95
    .line 96
    const-string p2, "xml:lang"

    .line 97
    .line 98
    invoke-virtual {p2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result p1

    .line 102
    if-eqz p1, :cond_4

    .line 103
    .line 104
    invoke-static {v0}, Lddg;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    iput-object p1, p0, Lddl;->b:Ljava/lang/String;

    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_4
    iput-object v0, p0, Lddl;->b:Ljava/lang/String;

    .line 112
    .line 113
    goto :goto_1

    .line 114
    :cond_5
    if-eqz p3, :cond_6

    .line 115
    .line 116
    check-cast p3, Ljava/lang/String;

    .line 117
    .line 118
    invoke-virtual {p3}, Ljava/lang/String;->length()I

    .line 119
    .line 120
    .line 121
    move-result p2

    .line 122
    if-lez p2, :cond_6

    .line 123
    .line 124
    new-instance p0, Ldda;

    .line 125
    .line 126
    const-string p2, "Composite nodes can\'t have values"

    .line 127
    .line 128
    invoke-direct {p0, p2, p1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 129
    .line 130
    .line 131
    throw p0

    .line 132
    :cond_6
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 133
    .line 134
    .line 135
    move-result-object p2

    .line 136
    iget p2, p2, Ldds;->a:I

    .line 137
    .line 138
    and-int/lit16 p2, p2, 0x1f00

    .line 139
    .line 140
    if-eqz p2, :cond_7

    .line 141
    .line 142
    iget p2, v1, Ldds;->a:I

    .line 143
    .line 144
    and-int/lit16 p2, p2, 0x1f00

    .line 145
    .line 146
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 147
    .line 148
    .line 149
    move-result-object p3

    .line 150
    iget p3, p3, Ldds;->a:I

    .line 151
    .line 152
    and-int/lit16 p3, p3, 0x1f00

    .line 153
    .line 154
    if-eq p2, p3, :cond_7

    .line 155
    .line 156
    new-instance p0, Ldda;

    .line 157
    .line 158
    const-string p2, "Requested and existing composite form mismatch"

    .line 159
    .line 160
    invoke-direct {p0, p2, p1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 161
    .line 162
    .line 163
    throw p0

    .line 164
    :cond_7
    invoke-virtual {p0}, Lddl;->o()V

    .line 165
    .line 166
    .line 167
    :goto_1
    return-void

    .line 168
    :cond_8
    new-instance p0, Ldda;

    .line 169
    .line 170
    const-string p2, "Specified property does not exist"

    .line 171
    .line 172
    invoke-direct {p0, p2, p1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 173
    .line 174
    .line 175
    throw p0
.end method
