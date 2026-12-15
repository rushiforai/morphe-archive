.class public final synthetic Ltzo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ltzp;Ltzf;Ljava/io/File;Ljava/lang/String;Lusa;I)V
    .locals 0

    .line 1
    iput p6, p0, Ltzo;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltzo;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ltzo;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ltzo;->c:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Ltzo;->d:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Ltzo;->e:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Lysr;Lqnq;Luhj;Lqnu;Ljava/util/concurrent/Executor;I)V
    .locals 0

    .line 17
    iput p6, p0, Ltzo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltzo;->c:Ljava/lang/Object;

    iput-object p2, p0, Ltzo;->b:Ljava/lang/Object;

    iput-object p3, p0, Ltzo;->e:Ljava/lang/Object;

    iput-object p4, p0, Ltzo;->a:Ljava/lang/Object;

    iput-object p5, p0, Ltzo;->d:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget v0, p0, Ltzo;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Ltzo;->e:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v1, p0, Ltzo;->b:Ljava/lang/Object;

    .line 8
    .line 9
    new-instance v2, Lqod;

    .line 10
    .line 11
    check-cast v1, Lqnq;

    .line 12
    .line 13
    check-cast v0, Luhj;

    .line 14
    .line 15
    invoke-direct {v2, p1, v1, v0}, Lqod;-><init>(Lbdi;Lqnq;Luhj;)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Ltzo;->a:Ljava/lang/Object;

    .line 19
    .line 20
    check-cast v0, Lqnu;

    .line 21
    .line 22
    iget-object v3, v0, Lqnu;->g:Landroid/net/Uri;

    .line 23
    .line 24
    iget-object v4, p0, Ltzo;->c:Ljava/lang/Object;

    .line 25
    .line 26
    invoke-virtual {v3}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    check-cast v4, Lysr;

    .line 31
    .line 32
    iget-object v4, v4, Lysr;->c:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object p0, p0, Ltzo;->d:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v4, Lorg/chromium/net/CronetEngine;

    .line 37
    .line 38
    invoke-virtual {v4, v3, v2, p0}, Lorg/chromium/net/CronetEngine;->newUrlRequestBuilder(Ljava/lang/String;Lorg/chromium/net/UrlRequest$Callback;Ljava/util/concurrent/Executor;)Lorg/chromium/net/UrlRequest$Builder;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    iget-object v3, v0, Lqnu;->f:Lqns;

    .line 43
    .line 44
    invoke-virtual {v3}, Lqns;->toString()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v3

    .line 48
    invoke-virtual {p0, v3}, Lorg/chromium/net/UrlRequest$Builder;->setHttpMethod(Ljava/lang/String;)Lorg/chromium/net/UrlRequest$Builder;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    iget-object v3, v0, Lqnu;->i:Lqnt;

    .line 53
    .line 54
    iget v3, v3, Lqnt;->f:I

    .line 55
    .line 56
    invoke-virtual {p0, v3}, Lorg/chromium/net/UrlRequest$Builder;->setPriority(I)Lorg/chromium/net/UrlRequest$Builder;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    iget v3, v1, Lqnq;->b:I

    .line 61
    .line 62
    if-eqz v3, :cond_0

    .line 63
    .line 64
    invoke-virtual {p0, v3}, Lorg/chromium/net/UrlRequest$Builder;->setTrafficStatsTag(I)Lorg/chromium/net/UrlRequest$Builder;

    .line 65
    .line 66
    .line 67
    :cond_0
    iget-object v0, v0, Lqnu;->d:Lxan;

    .line 68
    .line 69
    invoke-virtual {v0}, Lxan;->js()Lxaf;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    invoke-virtual {v3}, Lxaf;->k()Lxfo;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v4

    .line 81
    if-eqz v4, :cond_1

    .line 82
    .line 83
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v4

    .line 87
    check-cast v4, Ljava/util/Map$Entry;

    .line 88
    .line 89
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v5

    .line 93
    check-cast v5, Ljava/lang/String;

    .line 94
    .line 95
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object v4

    .line 99
    check-cast v4, Ljava/lang/String;

    .line 100
    .line 101
    invoke-virtual {p0, v5, v4}, Lorg/chromium/net/UrlRequest$Builder;->addHeader(Ljava/lang/String;Ljava/lang/String;)Lorg/chromium/net/UrlRequest$Builder;

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_1
    const-string v3, "Cache-Control"

    .line 106
    .line 107
    invoke-virtual {v0, v3}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 108
    .line 109
    .line 110
    move-result v0

    .line 111
    if-nez v0, :cond_2

    .line 112
    .line 113
    iget-object v0, v1, Lqnq;->a:Lj$/time/Duration;

    .line 114
    .line 115
    invoke-static {v0}, Lqnu;->r(Lj$/time/Duration;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    invoke-virtual {p0, v3, v0}, Lorg/chromium/net/UrlRequest$Builder;->addHeader(Ljava/lang/String;Ljava/lang/String;)Lorg/chromium/net/UrlRequest$Builder;

    .line 120
    .line 121
    .line 122
    :cond_2
    invoke-virtual {p0}, Lorg/chromium/net/UrlRequest$Builder;->build()Lorg/chromium/net/UrlRequest;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    new-instance v0, Lptg;

    .line 130
    .line 131
    const/16 v1, 0x12

    .line 132
    .line 133
    invoke-direct {v0, p0, v1}, Lptg;-><init>(Ljava/lang/Object;I)V

    .line 134
    .line 135
    .line 136
    sget-object v1, Lyav;->a:Lyav;

    .line 137
    .line 138
    invoke-virtual {p1, v0, v1}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {p0}, Lorg/chromium/net/UrlRequest;->start()V

    .line 142
    .line 143
    .line 144
    return-object v2

    .line 145
    :cond_3
    new-instance v5, Ltzi;

    .line 146
    .line 147
    invoke-direct {v5, p1}, Ltzi;-><init>(Lbdi;)V

    .line 148
    .line 149
    .line 150
    iget-object v8, p0, Ltzo;->c:Ljava/lang/Object;

    .line 151
    .line 152
    iget-object v9, p0, Ltzo;->d:Ljava/lang/Object;

    .line 153
    .line 154
    iget-object v6, p0, Ltzo;->e:Ljava/lang/Object;

    .line 155
    .line 156
    iget-object v7, p0, Ltzo;->a:Ljava/lang/Object;

    .line 157
    .line 158
    move-object v0, v7

    .line 159
    check-cast v0, Ltzp;

    .line 160
    .line 161
    iget-object v1, v0, Ltzp;->a:Lurx;

    .line 162
    .line 163
    iget-object p0, p0, Ltzo;->b:Ljava/lang/Object;

    .line 164
    .line 165
    check-cast p0, Ltzf;

    .line 166
    .line 167
    iget-object v2, p0, Ltzf;->b:Ljava/lang/String;

    .line 168
    .line 169
    new-instance v0, Lurp;

    .line 170
    .line 171
    move-object v4, v9

    .line 172
    check-cast v4, Ljava/lang/String;

    .line 173
    .line 174
    move-object v3, v8

    .line 175
    check-cast v3, Ljava/io/File;

    .line 176
    .line 177
    invoke-direct/range {v0 .. v6}, Lurp;-><init>(Lurx;Ljava/lang/String;Ljava/io/File;Ljava/lang/String;Lurm;Lusa;)V

    .line 178
    .line 179
    .line 180
    const/4 v1, 0x0

    .line 181
    iput-object v1, v0, Lurp;->j:Lurn;

    .line 182
    .line 183
    iget-object v1, p0, Ltzf;->c:Ltze;

    .line 184
    .line 185
    sget-object v3, Ltze;->c:Ltze;

    .line 186
    .line 187
    if-ne v3, v1, :cond_4

    .line 188
    .line 189
    sget-object v1, Luro;->b:Luro;

    .line 190
    .line 191
    invoke-virtual {v0, v1}, Lurp;->g(Luro;)V

    .line 192
    .line 193
    .line 194
    goto :goto_1

    .line 195
    :cond_4
    sget-object v1, Luro;->a:Luro;

    .line 196
    .line 197
    invoke-virtual {v0, v1}, Lurp;->g(Luro;)V

    .line 198
    .line 199
    .line 200
    :goto_1
    iget v1, p0, Ltzf;->d:I

    .line 201
    .line 202
    if-lez v1, :cond_5

    .line 203
    .line 204
    iput v1, v0, Lurp;->k:I

    .line 205
    .line 206
    :cond_5
    iget-object p0, p0, Ltzf;->e:Lwyx;

    .line 207
    .line 208
    const/4 v1, 0x0

    .line 209
    :goto_2
    move-object v3, p0

    .line 210
    check-cast v3, Lxed;

    .line 211
    .line 212
    iget v3, v3, Lxed;->d:I

    .line 213
    .line 214
    if-ge v1, v3, :cond_6

    .line 215
    .line 216
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 217
    .line 218
    .line 219
    move-result-object v3

    .line 220
    check-cast v3, Landroid/util/Pair;

    .line 221
    .line 222
    iget-object v4, v3, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 223
    .line 224
    check-cast v4, Ljava/lang/String;

    .line 225
    .line 226
    iget-object v3, v3, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 227
    .line 228
    check-cast v3, Ljava/lang/String;

    .line 229
    .line 230
    iget-object v5, v0, Lurp;->f:Lxbh;

    .line 231
    .line 232
    invoke-interface {v5, v4, v3}, Lxbh;->l(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 233
    .line 234
    .line 235
    add-int/lit8 v1, v1, 0x1

    .line 236
    .line 237
    goto :goto_2

    .line 238
    :cond_6
    new-instance v6, Lcyc;

    .line 239
    .line 240
    const/16 v10, 0x11

    .line 241
    .line 242
    const/4 v11, 0x0

    .line 243
    invoke-direct/range {v6 .. v11}, Lcyc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 244
    .line 245
    .line 246
    sget-object p0, Lyav;->a:Lyav;

    .line 247
    .line 248
    invoke-virtual {p1, v6, p0}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v0}, Lurp;->e()Z

    .line 252
    .line 253
    .line 254
    move-result p0

    .line 255
    sget v0, Lucy;->a:I

    .line 256
    .line 257
    if-nez p0, :cond_7

    .line 258
    .line 259
    new-instance p0, Ltxc;

    .line 260
    .line 261
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 262
    .line 263
    .line 264
    const/4 v0, 0x2

    .line 265
    iput v0, p0, Ltxc;->d:I

    .line 266
    .line 267
    sget-object v0, Ltxd;->u:Ltxd;

    .line 268
    .line 269
    iput-object v0, p0, Ltxc;->a:Ltxd;

    .line 270
    .line 271
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    const-string v1, "Duplicate request for: "

    .line 276
    .line 277
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    iput-object v0, p0, Ltxc;->b:Ljava/lang/String;

    .line 282
    .line 283
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 284
    .line 285
    .line 286
    move-result-object p0

    .line 287
    invoke-virtual {p1, p0}, Lbdi;->d(Ljava/lang/Throwable;)Z

    .line 288
    .line 289
    .line 290
    :cond_7
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    const-string p1, "Data download scheduled for file "

    .line 295
    .line 296
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    move-result-object v2

    .line 300
    return-object v2
.end method
