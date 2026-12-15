.class public final synthetic Ljfr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final synthetic a:Ljfs;

.field public final synthetic b:Ljava/util/Locale;

.field public final synthetic c:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Ljfs;Ljava/util/Locale;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljfr;->a:Ljfs;

    .line 5
    .line 6
    iput-object p2, p0, Ljfr;->b:Ljava/util/Locale;

    .line 7
    .line 8
    iput-object p3, p0, Ljfr;->c:Ljava/lang/String;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 13

    .line 1
    check-cast p1, Lqnx;

    .line 2
    .line 3
    iget-boolean v0, p1, Lqnx;->c:Z

    .line 4
    .line 5
    iget-object v1, p0, Ljfr;->b:Ljava/util/Locale;

    .line 6
    .line 7
    iget-object v2, p0, Ljfr;->a:Ljfs;

    .line 8
    .line 9
    iget-object p0, p0, Ljfr;->c:Ljava/lang/String;

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    const/4 v4, 0x1

    .line 13
    if-eqz v0, :cond_5

    .line 14
    .line 15
    iget-object v0, p1, Lqnx;->d:Ljava/lang/Exception;

    .line 16
    .line 17
    if-nez v0, :cond_5

    .line 18
    .line 19
    iget-object p1, p1, Lqnx;->e:Laawg;

    .line 20
    .line 21
    invoke-virtual {p1}, Laawg;->A()[B

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    :try_start_0
    sget-object v0, Lyww;->a:Lyww;

    .line 26
    .line 27
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-static {}, Laawt;->a()Laawt;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    invoke-virtual {v0, p1, v5}, Laavo;->z([BLaawt;)Laavo;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    check-cast p1, Laawz;

    .line 40
    .line 41
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Lyww;

    .line 46
    .line 47
    iget-object v0, p1, Lyww;->b:Lywy;

    .line 48
    .line 49
    if-nez v0, :cond_0

    .line 50
    .line 51
    sget-object v0, Lywy;->a:Lywy;

    .line 52
    .line 53
    :cond_0
    iget-object v0, v0, Lywy;->b:Laaxu;

    .line 54
    .line 55
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 56
    .line 57
    .line 58
    iget-object v0, v2, Ljfs;->c:Landroid/content/Context;

    .line 59
    .line 60
    invoke-static {v0}, Ljfs;->h(Landroid/content/Context;)Ljeo;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    if-eqz v0, :cond_1

    .line 65
    .line 66
    sget-object v5, Ljqu;->b:Ljqu;

    .line 67
    .line 68
    invoke-interface {v0, v1, p0, v5}, Ljeo;->c(Ljava/util/Locale;Ljava/lang/String;Ljqu;)Lwrk;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    goto :goto_0

    .line 73
    :cond_1
    sget-object p0, Lwpr;->a:Lwpr;

    .line 74
    .line 75
    :goto_0
    invoke-virtual {p0}, Lwrk;->f()Z

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_2

    .line 80
    .line 81
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_1

    .line 86
    :cond_2
    sget-object p0, Lxej;->a:Lxej;

    .line 87
    .line 88
    :goto_1
    iget-object p1, p1, Lyww;->b:Lywy;

    .line 89
    .line 90
    if-nez p1, :cond_3

    .line 91
    .line 92
    sget-object p1, Lywy;->a:Lywy;

    .line 93
    .line 94
    :cond_3
    iget-object p1, p1, Lywy;->b:Laaxu;

    .line 95
    .line 96
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 97
    .line 98
    .line 99
    move-result-object p1

    .line 100
    new-instance v0, Ljae;

    .line 101
    .line 102
    const/16 v1, 0x13

    .line 103
    .line 104
    invoke-direct {v0, v1}, Ljae;-><init>(I)V

    .line 105
    .line 106
    .line 107
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->flatMap(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    new-instance v0, Lima;

    .line 112
    .line 113
    const/16 v1, 0x12

    .line 114
    .line 115
    invoke-direct {v0, p0, v1}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 116
    .line 117
    .line 118
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 123
    .line 124
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    check-cast p0, Lwyx;

    .line 129
    .line 130
    iget-object p1, v2, Ljfs;->f:Lqhw;

    .line 131
    .line 132
    sget-object v0, Lgyq;->o:Lgyq;

    .line 133
    .line 134
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 135
    .line 136
    .line 137
    move-result v1

    .line 138
    if-eqz v1, :cond_4

    .line 139
    .line 140
    sget-object v1, Lgyj;->d:Lgyj;

    .line 141
    .line 142
    goto :goto_2

    .line 143
    :cond_4
    sget-object v1, Lgyj;->e:Lgyj;

    .line 144
    .line 145
    :goto_2
    new-array v5, v4, [Ljava/lang/Object;

    .line 146
    .line 147
    aput-object v1, v5, v3

    .line 148
    .line 149
    invoke-interface {p1, v0, v5}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 150
    .line 151
    .line 152
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    return-object p0

    .line 157
    :catch_0
    move-exception v0

    .line 158
    move-object p0, v0

    .line 159
    move-object v11, p0

    .line 160
    iget-object p0, v2, Ljfs;->f:Lqhw;

    .line 161
    .line 162
    sget-object p1, Lgyq;->o:Lgyq;

    .line 163
    .line 164
    new-array v0, v4, [Ljava/lang/Object;

    .line 165
    .line 166
    sget-object v1, Lgyj;->c:Lgyj;

    .line 167
    .line 168
    aput-object v1, v0, v3

    .line 169
    .line 170
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    sget-object p0, Ljfs;->b:Lxhg;

    .line 174
    .line 175
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 176
    .line 177
    .line 178
    move-result-object v5

    .line 179
    const/16 v9, 0x157

    .line 180
    .line 181
    const-string v10, "EmojiSearchServerEngine.java"

    .line 182
    .line 183
    const-string v6, "failed to parse http response for emoji search request."

    .line 184
    .line 185
    const-string v7, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchServerEngine"

    .line 186
    .line 187
    const-string v8, "parseEmojiSearchResponse"

    .line 188
    .line 189
    invoke-static/range {v5 .. v11}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 190
    .line 191
    .line 192
    new-instance p0, Ljey;

    .line 193
    .line 194
    sget-object p1, Ljez;->d:Ljez;

    .line 195
    .line 196
    invoke-direct {p0, p1, v11}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 197
    .line 198
    .line 199
    throw p0

    .line 200
    :cond_5
    sget-object p0, Ljfs;->b:Lxhg;

    .line 201
    .line 202
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 203
    .line 204
    .line 205
    move-result-object v5

    .line 206
    iget-object v12, p1, Lqnx;->d:Ljava/lang/Exception;

    .line 207
    .line 208
    iget-boolean p0, p1, Lqnx;->c:Z

    .line 209
    .line 210
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 211
    .line 212
    .line 213
    move-result-object v7

    .line 214
    const/16 v10, 0xfd

    .line 215
    .line 216
    const-string v11, "EmojiSearchServerEngine.java"

    .line 217
    .line 218
    const-string v6, "Didn\'t get a success http response for emoji search request. :%b"

    .line 219
    .line 220
    const-string v8, "com/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchServerEngine"

    .line 221
    .line 222
    const-string v9, "searchEmojiAsyncInternal"

    .line 223
    .line 224
    invoke-static/range {v5 .. v12}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 225
    .line 226
    .line 227
    const/4 v0, 0x4

    .line 228
    if-eqz p0, :cond_6

    .line 229
    .line 230
    if-eqz v12, :cond_9

    .line 231
    .line 232
    :cond_6
    invoke-virtual {p1}, Lqnx;->r()I

    .line 233
    .line 234
    .line 235
    move-result v1

    .line 236
    add-int/lit8 v1, v1, -0x1

    .line 237
    .line 238
    if-eqz v1, :cond_8

    .line 239
    .line 240
    if-eq v1, v0, :cond_7

    .line 241
    .line 242
    sget-object v1, Lgyj;->b:Lgyj;

    .line 243
    .line 244
    goto :goto_3

    .line 245
    :cond_7
    sget-object v1, Lgyj;->g:Lgyj;

    .line 246
    .line 247
    goto :goto_3

    .line 248
    :cond_8
    sget-object v1, Lgyj;->f:Lgyj;

    .line 249
    .line 250
    :goto_3
    iget-object v2, v2, Ljfs;->f:Lqhw;

    .line 251
    .line 252
    sget-object v5, Lgyq;->o:Lgyq;

    .line 253
    .line 254
    new-array v4, v4, [Ljava/lang/Object;

    .line 255
    .line 256
    aput-object v1, v4, v3

    .line 257
    .line 258
    invoke-interface {v2, v5, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 259
    .line 260
    .line 261
    :cond_9
    const/4 v1, 0x0

    .line 262
    if-eqz p0, :cond_a

    .line 263
    .line 264
    if-eqz v12, :cond_d

    .line 265
    .line 266
    :cond_a
    invoke-virtual {p1}, Lqnx;->r()I

    .line 267
    .line 268
    .line 269
    move-result p0

    .line 270
    add-int/lit8 p0, p0, -0x1

    .line 271
    .line 272
    if-eqz p0, :cond_c

    .line 273
    .line 274
    if-eq p0, v0, :cond_b

    .line 275
    .line 276
    sget-object p0, Ljez;->d:Ljez;

    .line 277
    .line 278
    goto :goto_4

    .line 279
    :cond_b
    sget-object p0, Ljez;->e:Ljez;

    .line 280
    .line 281
    goto :goto_4

    .line 282
    :cond_c
    sget-object p0, Ljez;->f:Ljez;

    .line 283
    .line 284
    :goto_4
    new-instance p1, Ljey;

    .line 285
    .line 286
    invoke-direct {p1, p0, v1}, Ljey;-><init>(Ljez;Ljava/lang/Throwable;)V

    .line 287
    .line 288
    .line 289
    move-object v1, p1

    .line 290
    :cond_d
    if-nez v1, :cond_e

    .line 291
    .line 292
    sget-object p0, Lxed;->a:Lwyx;

    .line 293
    .line 294
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    goto :goto_5

    .line 299
    :cond_e
    invoke-static {v1}, Lorm;->k(Ljava/lang/Throwable;)Lorm;

    .line 300
    .line 301
    .line 302
    move-result-object p0

    .line 303
    :goto_5
    return-object p0
.end method
