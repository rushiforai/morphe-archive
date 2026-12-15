.class public final Ldrp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldoo;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Ldrp;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/os/Bundle;)Ldop;
    .locals 13

    .line 1
    iget p0, p0, Ldrp;->$cid:I

    .line 2
    .line 3
    const-string v0, "bundle"

    .line 4
    .line 5
    if-eqz p0, :cond_f

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    const/4 v2, 0x0

    .line 9
    if-eq p0, v1, :cond_b

    .line 10
    .line 11
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string p0, "client_session_id"

    .line 15
    .line 16
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {p0}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    const-string v1, "toString(...)"

    .line 31
    .line 32
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    :cond_0
    move-object v9, p0

    .line 36
    const-string p0, "account_email"

    .line 37
    .line 38
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    if-nez p0, :cond_1

    .line 43
    .line 44
    const-string p0, ""

    .line 45
    .line 46
    :cond_1
    move-object v4, p0

    .line 47
    sget-object p0, Ldrt;->a:Ldrt;

    .line 48
    .line 49
    const-string p0, "suggestion_type"

    .line 50
    .line 51
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    sget-object v1, Ldrt;->c:Lacwt;

    .line 56
    .line 57
    new-instance v3, Lacub;

    .line 58
    .line 59
    check-cast v1, Lacue;

    .line 60
    .line 61
    invoke-direct {v3, v1}, Lacub;-><init>(Lacue;)V

    .line 62
    .line 63
    .line 64
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_2

    .line 69
    .line 70
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    move-object v5, v1

    .line 75
    check-cast v5, Ldrt;

    .line 76
    .line 77
    iget v5, v5, Ldrt;->d:I

    .line 78
    .line 79
    if-eq v5, p0, :cond_3

    .line 80
    .line 81
    goto :goto_0

    .line 82
    :cond_2
    move-object v1, v2

    .line 83
    :cond_3
    check-cast v1, Ldrt;

    .line 84
    .line 85
    if-nez v1, :cond_4

    .line 86
    .line 87
    sget-object v1, Ldrt;->a:Ldrt;

    .line 88
    .line 89
    :cond_4
    move-object v5, v1

    .line 90
    const-string p0, "same_location_threshold_meters"

    .line 91
    .line 92
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 93
    .line 94
    .line 95
    move-result v6

    .line 96
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    const-string p0, "location_names"

    .line 100
    .line 101
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    if-nez p0, :cond_5

    .line 106
    .line 107
    sget-object p0, Lacuo;->a:Lacuo;

    .line 108
    .line 109
    goto :goto_2

    .line 110
    :cond_5
    const-string v0, "location_lats"

    .line 111
    .line 112
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    instance-of v1, v0, Ljava/util/ArrayList;

    .line 117
    .line 118
    if-eqz v1, :cond_6

    .line 119
    .line 120
    check-cast v0, Ljava/util/ArrayList;

    .line 121
    .line 122
    goto :goto_1

    .line 123
    :cond_6
    move-object v0, v2

    .line 124
    :goto_1
    if-nez v0, :cond_7

    .line 125
    .line 126
    sget-object p0, Lacuo;->a:Lacuo;

    .line 127
    .line 128
    goto :goto_2

    .line 129
    :cond_7
    const-string v1, "location_longs"

    .line 130
    .line 131
    invoke-virtual {p1, v1}, Landroid/os/Bundle;->getSerializable(Ljava/lang/String;)Ljava/io/Serializable;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    instance-of v3, v1, Ljava/util/ArrayList;

    .line 136
    .line 137
    if-eqz v3, :cond_8

    .line 138
    .line 139
    move-object v2, v1

    .line 140
    check-cast v2, Ljava/util/ArrayList;

    .line 141
    .line 142
    :cond_8
    if-nez v2, :cond_9

    .line 143
    .line 144
    sget-object p0, Lacuo;->a:Lacuo;

    .line 145
    .line 146
    :goto_2
    move-object v7, p0

    .line 147
    goto :goto_4

    .line 148
    :cond_9
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 149
    .line 150
    .line 151
    move-result v1

    .line 152
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 153
    .line 154
    .line 155
    move-result v3

    .line 156
    invoke-virtual {v2}, Ljava/util/ArrayList;->size()I

    .line 157
    .line 158
    .line 159
    move-result v7

    .line 160
    invoke-static {v3, v7}, Ljava/lang/Math;->min(II)I

    .line 161
    .line 162
    .line 163
    move-result v3

    .line 164
    invoke-static {v1, v3}, Ljava/lang/Math;->min(II)I

    .line 165
    .line 166
    .line 167
    move-result v1

    .line 168
    new-instance v3, Ljava/util/ArrayList;

    .line 169
    .line 170
    invoke-direct {v3, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 171
    .line 172
    .line 173
    const/4 v7, 0x0

    .line 174
    :goto_3
    if-ge v7, v1, :cond_a

    .line 175
    .line 176
    new-instance v8, Ldrs;

    .line 177
    .line 178
    invoke-virtual {p0, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 179
    .line 180
    .line 181
    move-result-object v10

    .line 182
    check-cast v10, Ljava/lang/String;

    .line 183
    .line 184
    invoke-virtual {v0, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 185
    .line 186
    .line 187
    move-result-object v11

    .line 188
    check-cast v11, Ljava/lang/Double;

    .line 189
    .line 190
    invoke-virtual {v2, v7}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 191
    .line 192
    .line 193
    move-result-object v12

    .line 194
    check-cast v12, Ljava/lang/Double;

    .line 195
    .line 196
    invoke-direct {v8, v10, v11, v12}, Ldrs;-><init>(Ljava/lang/String;Ljava/lang/Double;Ljava/lang/Double;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {v3, v8}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 200
    .line 201
    .line 202
    add-int/lit8 v7, v7, 0x1

    .line 203
    .line 204
    goto :goto_3

    .line 205
    :cond_a
    move-object v7, v3

    .line 206
    :goto_4
    const-string p0, "weather_description"

    .line 207
    .line 208
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v8

    .line 212
    new-instance v3, Ldru;

    .line 213
    .line 214
    invoke-direct/range {v3 .. v9}, Ldru;-><init>(Ljava/lang/String;Ldrt;ILjava/util/List;Ljava/lang/String;Ljava/lang/String;)V

    .line 215
    .line 216
    .line 217
    goto :goto_6

    .line 218
    :cond_b
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    const-string p0, "UUID_KEY"

    .line 222
    .line 223
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    if-eqz p0, :cond_d

    .line 228
    .line 229
    :try_start_0
    invoke-static {p0}, Ljava/util/UUID;->fromString(Ljava/lang/String;)Ljava/util/UUID;

    .line 230
    .line 231
    .line 232
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 233
    goto :goto_5

    .line 234
    :catchall_0
    move-exception v0

    .line 235
    move-object p0, v0

    .line 236
    invoke-static {p0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    :goto_5
    instance-of p1, p0, Lactl;

    .line 241
    .line 242
    if-eq v1, p1, :cond_c

    .line 243
    .line 244
    move-object v2, p0

    .line 245
    :cond_c
    check-cast v2, Ljava/util/UUID;

    .line 246
    .line 247
    if-nez v2, :cond_e

    .line 248
    .line 249
    :cond_d
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 250
    .line 251
    .line 252
    move-result-object v2

    .line 253
    :cond_e
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 254
    .line 255
    .line 256
    new-instance v3, Ldro;

    .line 257
    .line 258
    invoke-direct {v3, v2}, Ldro;-><init>(Ljava/util/UUID;)V

    .line 259
    .line 260
    .line 261
    goto :goto_6

    .line 262
    :cond_f
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    new-instance v3, Ldrq;

    .line 266
    .line 267
    sget-object p0, Ldrr;->d:Lacwt;

    .line 268
    .line 269
    const-string v0, "TYPE_KEY"

    .line 270
    .line 271
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 272
    .line 273
    .line 274
    move-result v0

    .line 275
    invoke-interface {p0, v0}, Lacwt;->get(I)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object p0

    .line 279
    check-cast p0, Ldrr;

    .line 280
    .line 281
    const-string v0, "DATA_KEY"

    .line 282
    .line 283
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getBoolean(Ljava/lang/String;)Z

    .line 284
    .line 285
    .line 286
    move-result p1

    .line 287
    invoke-direct {v3, p0, p1}, Ldrq;-><init>(Ldrr;Z)V

    .line 288
    .line 289
    .line 290
    :goto_6
    return-object v3
.end method
