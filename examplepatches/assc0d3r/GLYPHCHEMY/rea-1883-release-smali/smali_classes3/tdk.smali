.class public final Ltdk;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field private static final m:Lsxc;


# instance fields
.field public final b:Ladci;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/util/LinkedHashMap;

.field public e:Lrjg;

.field private final f:Landroid/content/Context;

.field private final g:Ltdf;

.field private final h:Ltds;

.field private final i:Ljava/util/Set;

.field private final j:Ltjc;

.field private final k:Landroid/net/ConnectivityManager;

.field private final l:Lacth;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lsxc;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltdk;->m:Lsxc;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadQueue"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ltdk;->a:Lxhg;

    .line 15
    .line 16
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ltdf;Ltds;Ljava/util/Set;Ltjc;Ladci;)V
    .locals 1

    .line 1
    const-string v0, "supportedLocales"

    .line 2
    .line 3
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "asrProviderChoice"

    .line 7
    .line 8
    invoke-static {p5, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "backgroundScope"

    .line 12
    .line 13
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Ltdk;->f:Landroid/content/Context;

    .line 20
    .line 21
    iput-object p2, p0, Ltdk;->g:Ltdf;

    .line 22
    .line 23
    iput-object p3, p0, Ltdk;->h:Ltds;

    .line 24
    .line 25
    iput-object p4, p0, Ltdk;->i:Ljava/util/Set;

    .line 26
    .line 27
    iput-object p5, p0, Ltdk;->j:Ltjc;

    .line 28
    .line 29
    iput-object p6, p0, Ltdk;->b:Ladci;

    .line 30
    .line 31
    const-string p2, "connectivity"

    .line 32
    .line 33
    invoke-virtual {p1, p2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    const-string p2, "null cannot be cast to non-null type android.net.ConnectivityManager"

    .line 38
    .line 39
    invoke-static {p1, p2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    check-cast p1, Landroid/net/ConnectivityManager;

    .line 43
    .line 44
    iput-object p1, p0, Ltdk;->k:Landroid/net/ConnectivityManager;

    .line 45
    .line 46
    new-instance p1, Lkmv;

    .line 47
    .line 48
    const/16 p2, 0x14

    .line 49
    .line 50
    invoke-direct {p1, p0, p2}, Lkmv;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    new-instance p2, Lacto;

    .line 54
    .line 55
    invoke-direct {p2, p1}, Lacto;-><init>(Lacxh;)V

    .line 56
    .line 57
    .line 58
    iput-object p2, p0, Ltdk;->l:Lacth;

    .line 59
    .line 60
    new-instance p1, Ljava/lang/Object;

    .line 61
    .line 62
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 63
    .line 64
    .line 65
    iput-object p1, p0, Ltdk;->c:Ljava/lang/Object;

    .line 66
    .line 67
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 68
    .line 69
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 70
    .line 71
    .line 72
    iput-object p1, p0, Ltdk;->d:Ljava/util/LinkedHashMap;

    .line 73
    .line 74
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Ltee;Lj$/time/Instant;Ljava/util/function/Consumer;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p5, Ltdj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p5

    .line 6
    check-cast v0, Ltdj;

    .line 7
    .line 8
    iget v1, v0, Ltdj;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ltdj;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltdj;

    .line 21
    .line 22
    invoke-direct {v0, p0, p5}, Ltdj;-><init>(Ltdk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p5, v0, Ltdj;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ltdj;->c:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    const-string v5, "performLanguageDownload"

    .line 34
    .line 35
    const-string v6, "com/google/android/libraries/inputmethod/voice/smartdictation/service/languagedownload/LanguageDownloadQueue"

    .line 36
    .line 37
    const-string v7, "LanguageDownloadQueue.kt"

    .line 38
    .line 39
    if-eqz v2, :cond_3

    .line 40
    .line 41
    if-eq v2, v4, :cond_2

    .line 42
    .line 43
    if-ne v2, v3, :cond_1

    .line 44
    .line 45
    iget-object p0, v0, Ltdj;->d:Ljava/lang/String;

    .line 46
    .line 47
    invoke-static {p5}, Lacsp;->P(Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    goto/16 :goto_4

    .line 51
    .line 52
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 53
    .line 54
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 55
    .line 56
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    throw p0

    .line 60
    :cond_2
    iget-object p4, v0, Ltdj;->g:Lrvg;

    .line 61
    .line 62
    iget-object p3, v0, Ltdj;->f:Lj$/time/Instant;

    .line 63
    .line 64
    iget-object p2, v0, Ltdj;->e:Ltee;

    .line 65
    .line 66
    iget-object p1, v0, Ltdj;->d:Ljava/lang/String;

    .line 67
    .line 68
    invoke-static {p5}, Lacsp;->P(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    goto/16 :goto_3

    .line 72
    .line 73
    :cond_3
    invoke-static {p5}, Lacsp;->P(Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    sget-object p5, Ltdk;->a:Lxhg;

    .line 77
    .line 78
    invoke-virtual {p5}, Lxgw;->b()Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object v2

    .line 82
    const/16 v8, 0x8e

    .line 83
    .line 84
    invoke-interface {v2, v6, v5, v8, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    check-cast v2, Lxhd;

    .line 89
    .line 90
    const-string v8, "Starting language download job for %s [SD]"

    .line 91
    .line 92
    invoke-interface {v2, v8, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    iget-object v2, p0, Ltdk;->i:Ljava/util/Set;

    .line 96
    .line 97
    new-instance v8, Ljava/util/ArrayList;

    .line 98
    .line 99
    const/16 v9, 0xa

    .line 100
    .line 101
    invoke-static {v2, v9}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 102
    .line 103
    .line 104
    move-result v9

    .line 105
    invoke-direct {v8, v9}, Ljava/util/ArrayList;-><init>(I)V

    .line 106
    .line 107
    .line 108
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 109
    .line 110
    .line 111
    move-result-object v2

    .line 112
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 113
    .line 114
    .line 115
    move-result v9

    .line 116
    if-eqz v9, :cond_4

    .line 117
    .line 118
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v9

    .line 122
    check-cast v9, Ljava/util/Locale;

    .line 123
    .line 124
    invoke-virtual {v9}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v9

    .line 128
    invoke-interface {v8, v9}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_4
    invoke-interface {v8, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    if-nez v2, :cond_5

    .line 137
    .line 138
    invoke-virtual {p5}, Lxgw;->b()Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    const/16 p2, 0x92

    .line 143
    .line 144
    invoke-interface {p0, v6, v5, p2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    check-cast p0, Lxhd;

    .line 149
    .line 150
    const-string p2, "Skip download for %s because locale is not supported [SD]"

    .line 151
    .line 152
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    sget-object v1, Lactx;->a:Lactx;

    .line 156
    .line 157
    return-object v1

    .line 158
    :cond_5
    iget-object v2, p0, Ltdk;->k:Landroid/net/ConnectivityManager;

    .line 159
    .line 160
    invoke-virtual {v2}, Landroid/net/ConnectivityManager;->isActiveNetworkMetered()Z

    .line 161
    .line 162
    .line 163
    move-result v2

    .line 164
    if-eqz v2, :cond_7

    .line 165
    .line 166
    sget-object v2, Lsnk;->e:Lomh;

    .line 167
    .line 168
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    check-cast v2, Ljava/lang/Boolean;

    .line 173
    .line 174
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 175
    .line 176
    .line 177
    move-result v2

    .line 178
    if-eqz v2, :cond_6

    .line 179
    .line 180
    invoke-virtual {p5}, Lxgw;->b()Lxhu;

    .line 181
    .line 182
    .line 183
    move-result-object p5

    .line 184
    const/16 v2, 0x99

    .line 185
    .line 186
    invoke-interface {p5, v6, v5, v2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 187
    .line 188
    .line 189
    move-result-object p5

    .line 190
    check-cast p5, Lxhd;

    .line 191
    .line 192
    const-string v2, "Download was triggered on metered connection because flag is set [SD]"

    .line 193
    .line 194
    invoke-interface {p5, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 195
    .line 196
    .line 197
    goto :goto_2

    .line 198
    :cond_6
    invoke-virtual {p5}, Lxgw;->b()Lxhu;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    const/16 p2, 0x9b

    .line 203
    .line 204
    invoke-interface {p0, v6, v5, p2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    check-cast p0, Lxhd;

    .line 209
    .line 210
    const-string p2, "Skip download for %s due to metered connection [SD]"

    .line 211
    .line 212
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 213
    .line 214
    .line 215
    sget-object v1, Lactx;->a:Lactx;

    .line 216
    .line 217
    goto :goto_5

    .line 218
    :cond_7
    :goto_2
    iget-object p5, p0, Ltdk;->h:Ltds;

    .line 219
    .line 220
    iput-object p1, v0, Ltdj;->d:Ljava/lang/String;

    .line 221
    .line 222
    iput-object p2, v0, Ltdj;->e:Ltee;

    .line 223
    .line 224
    iput-object p3, v0, Ltdj;->f:Lj$/time/Instant;

    .line 225
    .line 226
    move-object v2, p4

    .line 227
    check-cast v2, Lrvg;

    .line 228
    .line 229
    iput-object v2, v0, Ltdj;->g:Lrvg;

    .line 230
    .line 231
    iput v4, v0, Ltdj;->c:I

    .line 232
    .line 233
    invoke-virtual {p5, p1, v0}, Ltds;->b(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 234
    .line 235
    .line 236
    move-result-object p5

    .line 237
    if-eq p5, v1, :cond_a

    .line 238
    .line 239
    :goto_3
    check-cast p5, Ljava/lang/Boolean;

    .line 240
    .line 241
    invoke-virtual {p5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 242
    .line 243
    .line 244
    move-result p5

    .line 245
    if-eqz p5, :cond_8

    .line 246
    .line 247
    sget-object p0, Ltdk;->a:Lxhg;

    .line 248
    .line 249
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    const/16 p2, 0xa2

    .line 254
    .line 255
    invoke-interface {p0, v6, v5, p2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    check-cast p0, Lxhd;

    .line 260
    .line 261
    const-string p2, "Skip download for %s due to another recent attempt [SD]"

    .line 262
    .line 263
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    sget-object v1, Lactx;->a:Lactx;

    .line 267
    .line 268
    goto :goto_5

    .line 269
    :cond_8
    if-eqz p4, :cond_9

    .line 270
    .line 271
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 272
    .line 273
    .line 274
    move-result-object p5

    .line 275
    invoke-static {p3, p5}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 276
    .line 277
    .line 278
    move-result-object p3

    .line 279
    invoke-static {p4, p3}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    :cond_9
    iget-object p0, p0, Ltdk;->g:Ltdf;

    .line 283
    .line 284
    iput-object p1, v0, Ltdj;->d:Ljava/lang/String;

    .line 285
    .line 286
    const/4 p3, 0x0

    .line 287
    iput-object p3, v0, Ltdj;->e:Ltee;

    .line 288
    .line 289
    iput-object p3, v0, Ltdj;->f:Lj$/time/Instant;

    .line 290
    .line 291
    iput-object p3, v0, Ltdj;->g:Lrvg;

    .line 292
    .line 293
    iput v3, v0, Ltdj;->c:I

    .line 294
    .line 295
    invoke-virtual {p0, p1, p2, v4, v0}, Ltdf;->c(Ljava/lang/String;Ltee;ZLacvx;)Ljava/lang/Object;

    .line 296
    .line 297
    .line 298
    move-result-object p5

    .line 299
    if-eq p5, v1, :cond_a

    .line 300
    .line 301
    move-object p0, p1

    .line 302
    :goto_4
    check-cast p5, Ljava/lang/Boolean;

    .line 303
    .line 304
    invoke-virtual {p5}, Ljava/lang/Boolean;->booleanValue()Z

    .line 305
    .line 306
    .line 307
    sget-object p1, Ltdk;->a:Lxhg;

    .line 308
    .line 309
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 310
    .line 311
    .line 312
    move-result-object p1

    .line 313
    const/16 p2, 0xae

    .line 314
    .line 315
    invoke-interface {p1, v6, v5, p2, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 316
    .line 317
    .line 318
    move-result-object p1

    .line 319
    check-cast p1, Lxhd;

    .line 320
    .line 321
    const-string p2, "Finished language download job for %s [SD]"

    .line 322
    .line 323
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 324
    .line 325
    .line 326
    sget-object v1, Lactx;->a:Lactx;

    .line 327
    .line 328
    :cond_a
    :goto_5
    return-object v1
.end method

.method public final b()Ladgf;
    .locals 0

    .line 1
    iget-object p0, p0, Ltdk;->l:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ladgf;

    .line 8
    .line 9
    return-object p0
.end method

.method public final c(Ljava/lang/String;Ltee;Ljava/util/function/Consumer;)V
    .locals 7

    .line 1
    const-string v0, "languageTag"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "source"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 12
    .line 13
    .line 14
    move-result-object v4

    .line 15
    const-string v0, "instant(...)"

    .line 16
    .line 17
    invoke-static {v4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    new-instance v0, Ltdh;

    .line 21
    .line 22
    const/4 v6, 0x0

    .line 23
    move-object v1, p0

    .line 24
    move-object v2, p1

    .line 25
    move-object v3, p2

    .line 26
    move-object v5, p3

    .line 27
    invoke-direct/range {v0 .. v6}, Ltdh;-><init>(Ltdk;Ljava/lang/String;Ltee;Lj$/time/Instant;Ljava/util/function/Consumer;Lacvx;)V

    .line 28
    .line 29
    .line 30
    iget-object p0, v1, Ltdk;->b:Ladci;

    .line 31
    .line 32
    const/4 p1, 0x2

    .line 33
    const/4 p2, 0x1

    .line 34
    const/4 p3, 0x0

    .line 35
    invoke-static {p0, p3, p1, v0, p2}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-virtual {v1}, Ltdk;->b()Ladgf;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    invoke-interface {p1, p0}, Ladgf;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    return-void
.end method
