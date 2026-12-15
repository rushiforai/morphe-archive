.class public final Laci;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Laez;


# instance fields
.field private final a:Lzb;

.field private final b:Laih;

.field private final c:Lzpm;


# direct methods
.method public constructor <init>(Lzpm;Lzb;Laih;)V
    .locals 1

    .line 1
    const-string v0, "threads"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Laci;->c:Lzpm;

    .line 10
    .line 11
    iput-object p2, p0, Laci;->a:Lzb;

    .line 12
    .line 13
    iput-object p3, p0, Laci;->b:Laih;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Laek;Ljava/util/Map;Laff;)Laey;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    const-string v3, "cameraDevice"

    .line 8
    .line 9
    invoke-static {v1, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    const-string v3, "surfaces"

    .line 13
    .line 14
    invoke-static {v2, v3}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    iget-object v3, v0, Laci;->a:Lzb;

    .line 18
    .line 19
    iget v4, v3, Lzb;->h:I

    .line 20
    .line 21
    const/4 v5, 0x0

    .line 22
    invoke-static {v4, v5}, Lrfl;->T(II)Z

    .line 23
    .line 24
    .line 25
    move-result v6

    .line 26
    if-eqz v6, :cond_0

    .line 27
    .line 28
    move v7, v5

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v6, 0x1

    .line 31
    invoke-static {v4, v6}, Lrfl;->T(II)Z

    .line 32
    .line 33
    .line 34
    move-result v7

    .line 35
    if-eqz v7, :cond_1

    .line 36
    .line 37
    move v7, v6

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    const/4 v6, 0x2

    .line 40
    invoke-static {v4, v6}, Lrfl;->T(II)Z

    .line 41
    .line 42
    .line 43
    move-result v6

    .line 44
    if-nez v6, :cond_8

    .line 45
    .line 46
    move v7, v4

    .line 47
    :goto_0
    iget-object v4, v0, Laci;->b:Laih;

    .line 48
    .line 49
    invoke-static {v3, v4, v2}, Lagq;->n(Lzb;Laih;Ljava/util/Map;)Lafn;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    iget-object v9, v2, Lafn;->a:Ljava/util/List;

    .line 54
    .line 55
    invoke-interface {v9}, Ljava/util/List;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    const-string v15, "CXCP"

    .line 60
    .line 61
    if-eqz v4, :cond_2

    .line 62
    .line 63
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    const-string v1, "Failed to create OutputConfigurations for "

    .line 71
    .line 72
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    invoke-static {v15, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 77
    .line 78
    .line 79
    invoke-virtual/range {p3 .. p3}, Laff;->h()V

    .line 80
    .line 81
    .line 82
    sget-object v0, Laew;->a:Laew;

    .line 83
    .line 84
    return-object v0

    .line 85
    :cond_2
    iget-object v4, v3, Lzb;->d:Ljava/util/List;

    .line 86
    .line 87
    if-eqz v4, :cond_3

    .line 88
    .line 89
    new-instance v6, Ljava/util/ArrayList;

    .line 90
    .line 91
    const/16 v8, 0xa

    .line 92
    .line 93
    invoke-static {v4, v8}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 94
    .line 95
    .line 96
    move-result v8

    .line 97
    invoke-direct {v6, v8}, Ljava/util/ArrayList;-><init>(I)V

    .line 98
    .line 99
    .line 100
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 101
    .line 102
    .line 103
    move-result-object v4

    .line 104
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 105
    .line 106
    .line 107
    move-result v8

    .line 108
    if-eqz v8, :cond_4

    .line 109
    .line 110
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v8

    .line 114
    check-cast v8, Laekn;

    .line 115
    .line 116
    iget-object v8, v8, Laekn;->b:Ljava/lang/Object;

    .line 117
    .line 118
    check-cast v8, Lzs;

    .line 119
    .line 120
    iget-object v8, v8, Lzs;->a:Ljava/util/List;

    .line 121
    .line 122
    invoke-static {v8}, Lzws;->aT(Ljava/util/List;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v8

    .line 126
    check-cast v8, Laat;

    .line 127
    .line 128
    iget-object v10, v8, Laat;->b:Landroid/util/Size;

    .line 129
    .line 130
    new-instance v11, Lafk;

    .line 131
    .line 132
    invoke-virtual {v10}, Landroid/util/Size;->getWidth()I

    .line 133
    .line 134
    .line 135
    move-result v12

    .line 136
    invoke-virtual {v10}, Landroid/util/Size;->getHeight()I

    .line 137
    .line 138
    .line 139
    move-result v10

    .line 140
    iget v8, v8, Laat;->c:I

    .line 141
    .line 142
    invoke-direct {v11, v12, v10, v8}, Lafk;-><init>(III)V

    .line 143
    .line 144
    .line 145
    invoke-interface {v6, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 146
    .line 147
    .line 148
    goto :goto_1

    .line 149
    :cond_3
    const/4 v6, 0x0

    .line 150
    :cond_4
    move-object v8, v6

    .line 151
    if-eqz v8, :cond_6

    .line 152
    .line 153
    invoke-interface {v8}, Ljava/util/Collection;->isEmpty()Z

    .line 154
    .line 155
    .line 156
    move-result v4

    .line 157
    if-nez v4, :cond_6

    .line 158
    .line 159
    invoke-interface {v8}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 160
    .line 161
    .line 162
    move-result-object v4

    .line 163
    :goto_2
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 164
    .line 165
    .line 166
    move-result v6

    .line 167
    if-eqz v6, :cond_6

    .line 168
    .line 169
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 170
    .line 171
    .line 172
    move-result-object v6

    .line 173
    check-cast v6, Lafk;

    .line 174
    .line 175
    iget v6, v6, Lafk;->c:I

    .line 176
    .line 177
    invoke-interface {v8, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v10

    .line 181
    check-cast v10, Lafk;

    .line 182
    .line 183
    iget v10, v10, Lafk;->c:I

    .line 184
    .line 185
    if-ne v6, v10, :cond_5

    .line 186
    .line 187
    goto :goto_2

    .line 188
    :cond_5
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 189
    .line 190
    const-string v1, "All InputStream.Config objects must have the same format for multi resolution"

    .line 191
    .line 192
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    throw v0

    .line 196
    :cond_6
    iget-object v0, v0, Laci;->c:Lzpm;

    .line 197
    .line 198
    iget v12, v3, Lzb;->f:I

    .line 199
    .line 200
    iget-object v13, v3, Lzb;->g:Ljava/util/Map;

    .line 201
    .line 202
    iget-object v14, v3, Lzb;->o:Ljava/lang/String;

    .line 203
    .line 204
    new-instance v6, Lafw;

    .line 205
    .line 206
    invoke-virtual {v0}, Lzpm;->d()Ljava/util/concurrent/Executor;

    .line 207
    .line 208
    .line 209
    move-result-object v10

    .line 210
    move-object/from16 v11, p3

    .line 211
    .line 212
    invoke-direct/range {v6 .. v14}, Lafw;-><init>(ILjava/util/List;Ljava/util/List;Ljava/util/concurrent/Executor;Laei;ILjava/util/Map;Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    invoke-interface {v1, v6}, Laek;->g(Lafw;)Z

    .line 216
    .line 217
    .line 218
    move-result v0

    .line 219
    if-nez v0, :cond_7

    .line 220
    .line 221
    const-string v0, "Failed to create capture session from "

    .line 222
    .line 223
    const-string v2, " for "

    .line 224
    .line 225
    const/16 v3, 0x21

    .line 226
    .line 227
    move-object/from16 v11, p3

    .line 228
    .line 229
    invoke-static {v3, v11, v1, v0, v2}, La;->cr(BLjava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-static {v15, v0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 234
    .line 235
    .line 236
    invoke-virtual {v11}, Laff;->h()V

    .line 237
    .line 238
    .line 239
    sget-object v0, Laew;->a:Laew;

    .line 240
    .line 241
    goto :goto_3

    .line 242
    :cond_7
    iget-object v0, v2, Lafn;->b:Ljava/util/Map;

    .line 243
    .line 244
    iget-object v1, v2, Lafn;->c:Ljava/util/Map;

    .line 245
    .line 246
    new-instance v2, Laex;

    .line 247
    .line 248
    invoke-direct {v2, v0, v1}, Laex;-><init>(Ljava/util/Map;Ljava/util/Map;)V

    .line 249
    .line 250
    .line 251
    move-object v0, v2

    .line 252
    :goto_3
    return-object v0

    .line 253
    :cond_8
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 254
    .line 255
    invoke-static {v4}, Lze;->a(I)Ljava/lang/String;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    const-string v2, "Unsupported session mode: "

    .line 260
    .line 261
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 262
    .line 263
    .line 264
    move-result-object v1

    .line 265
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    throw v0
.end method
