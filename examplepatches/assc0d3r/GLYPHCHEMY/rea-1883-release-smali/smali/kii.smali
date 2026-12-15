.class public final Lkii;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static a:Lwze;


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static a(Landroid/content/Context;Lrrp;)Lrvt;
    .locals 4

    .line 1
    const-class v0, Lkii;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lkii;->a:Lwze;

    .line 5
    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    new-instance v1, Lwza;

    .line 9
    .line 10
    const/4 v2, 0x4

    .line 11
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 12
    .line 13
    .line 14
    const v2, 0x7f1408d9

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    sget-object v3, Lrvt;->c:Lrvt;

    .line 22
    .line 23
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    const v2, 0x7f1408d8

    .line 27
    .line 28
    .line 29
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    sget-object v3, Lrvt;->b:Lrvt;

    .line 34
    .line 35
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    const v2, 0x7f1408d3

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    sget-object v3, Lrvt;->d:Lrvt;

    .line 46
    .line 47
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    const v2, 0x7f1408d2

    .line 51
    .line 52
    .line 53
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v2

    .line 57
    sget-object v3, Lrvt;->e:Lrvt;

    .line 58
    .line 59
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    const v2, 0x7f1408cf

    .line 63
    .line 64
    .line 65
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    sget-object v3, Lrvt;->f:Lrvt;

    .line 70
    .line 71
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    const v2, 0x7f1408d1

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    const v2, 0x7f1408d0

    .line 85
    .line 86
    .line 87
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    const v2, 0x7f1408d7

    .line 95
    .line 96
    .line 97
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    sget-object v3, Lrvt;->g:Lrvt;

    .line 102
    .line 103
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    const v2, 0x7f1408d6

    .line 107
    .line 108
    .line 109
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    sget-object v3, Lrvt;->h:Lrvt;

    .line 114
    .line 115
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    const v2, 0x7f1408cc

    .line 119
    .line 120
    .line 121
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v2

    .line 125
    sget-object v3, Lrvt;->i:Lrvt;

    .line 126
    .line 127
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    const v2, 0x7f1408c9

    .line 131
    .line 132
    .line 133
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 134
    .line 135
    .line 136
    move-result-object v2

    .line 137
    sget-object v3, Lrvt;->j:Lrvt;

    .line 138
    .line 139
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    const v2, 0x7f1408ce

    .line 143
    .line 144
    .line 145
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v2

    .line 149
    sget-object v3, Lrvt;->k:Lrvt;

    .line 150
    .line 151
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 152
    .line 153
    .line 154
    const v2, 0x7f1408c4

    .line 155
    .line 156
    .line 157
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object v2

    .line 161
    sget-object v3, Lrvt;->l:Lrvt;

    .line 162
    .line 163
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    const v2, 0x7f1408c7

    .line 167
    .line 168
    .line 169
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 170
    .line 171
    .line 172
    move-result-object v2

    .line 173
    sget-object v3, Lrvt;->m:Lrvt;

    .line 174
    .line 175
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 176
    .line 177
    .line 178
    const v2, 0x7f1408c8

    .line 179
    .line 180
    .line 181
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 182
    .line 183
    .line 184
    move-result-object v2

    .line 185
    sget-object v3, Lrvt;->n:Lrvt;

    .line 186
    .line 187
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 188
    .line 189
    .line 190
    const v2, 0x7f1408cb

    .line 191
    .line 192
    .line 193
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v2

    .line 197
    sget-object v3, Lrvt;->o:Lrvt;

    .line 198
    .line 199
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    const v2, 0x7f1408ca

    .line 203
    .line 204
    .line 205
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object v2

    .line 209
    sget-object v3, Lrvt;->p:Lrvt;

    .line 210
    .line 211
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 212
    .line 213
    .line 214
    const v2, 0x7f1408cd

    .line 215
    .line 216
    .line 217
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v2

    .line 221
    sget-object v3, Lrvt;->q:Lrvt;

    .line 222
    .line 223
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 224
    .line 225
    .line 226
    const v2, 0x7f1408c6

    .line 227
    .line 228
    .line 229
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 230
    .line 231
    .line 232
    move-result-object v2

    .line 233
    sget-object v3, Lrvt;->r:Lrvt;

    .line 234
    .line 235
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    const v2, 0x7f1408c5

    .line 239
    .line 240
    .line 241
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 242
    .line 243
    .line 244
    move-result-object v2

    .line 245
    sget-object v3, Lrvt;->s:Lrvt;

    .line 246
    .line 247
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 248
    .line 249
    .line 250
    const v2, 0x7f1408c3

    .line 251
    .line 252
    .line 253
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 254
    .line 255
    .line 256
    move-result-object v2

    .line 257
    sget-object v3, Lrvt;->t:Lrvt;

    .line 258
    .line 259
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    const v2, 0x7f1408d4

    .line 263
    .line 264
    .line 265
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object v2

    .line 269
    sget-object v3, Lrvt;->u:Lrvt;

    .line 270
    .line 271
    invoke-virtual {v1, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 272
    .line 273
    .line 274
    const v2, 0x7f1408d5

    .line 275
    .line 276
    .line 277
    invoke-virtual {p0, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    sget-object v2, Lrvt;->v:Lrvt;

    .line 282
    .line 283
    invoke-virtual {v1, p0, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 284
    .line 285
    .line 286
    const/4 p0, 0x1

    .line 287
    invoke-virtual {v1, p0}, Lwza;->f(Z)Lwze;

    .line 288
    .line 289
    .line 290
    move-result-object v1

    .line 291
    sput-object v1, Lkii;->a:Lwze;

    .line 292
    .line 293
    :cond_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 294
    iget-object p0, p1, Lrrp;->a:Ljava/lang/String;

    .line 295
    .line 296
    invoke-virtual {v1, p0}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 297
    .line 298
    .line 299
    move-result-object p1

    .line 300
    check-cast p1, Lrvt;

    .line 301
    .line 302
    if-nez p1, :cond_4

    .line 303
    .line 304
    const-string p1, "files:user_theme_"

    .line 305
    .line 306
    invoke-virtual {p0, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 307
    .line 308
    .line 309
    move-result p1

    .line 310
    if-nez p1, :cond_3

    .line 311
    .line 312
    const-string p1, "files:downloaded_theme_"

    .line 313
    .line 314
    invoke-virtual {p0, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 315
    .line 316
    .line 317
    move-result p1

    .line 318
    if-nez p1, :cond_2

    .line 319
    .line 320
    const-string p1, "system:"

    .line 321
    .line 322
    invoke-virtual {p0, p1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 323
    .line 324
    .line 325
    move-result p0

    .line 326
    if-eqz p0, :cond_1

    .line 327
    .line 328
    sget-object p1, Lrvt;->x:Lrvt;

    .line 329
    .line 330
    goto :goto_0

    .line 331
    :cond_1
    sget-object p1, Lrvt;->a:Lrvt;

    .line 332
    .line 333
    goto :goto_0

    .line 334
    :cond_2
    sget-object p1, Lrvt;->y:Lrvt;

    .line 335
    .line 336
    goto :goto_0

    .line 337
    :cond_3
    sget-object p1, Lrvt;->w:Lrvt;

    .line 338
    .line 339
    :cond_4
    :goto_0
    return-object p1

    .line 340
    :goto_1
    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 341
    throw p0

    .line 342
    :catchall_0
    move-exception p0

    .line 343
    goto :goto_1
.end method

.method public static final b(ZLpgo;II[Ljava/lang/String;III)Ljzg;
    .locals 9

    .line 1
    new-instance v0, Ljzg;

    .line 2
    .line 3
    if-nez p4, :cond_0

    .line 4
    .line 5
    const/4 p4, 0x0

    .line 6
    new-array p4, p4, [Ljava/lang/String;

    .line 7
    .line 8
    :cond_0
    move v1, p0

    .line 9
    move-object v2, p1

    .line 10
    move v3, p2

    .line 11
    move v4, p3

    .line 12
    move-object v5, p4

    .line 13
    move v7, p5

    .line 14
    move v8, p6

    .line 15
    move/from16 v6, p7

    .line 16
    .line 17
    invoke-direct/range {v0 .. v8}, Ljzg;-><init>(ZLpgo;II[Ljava/lang/String;III)V

    .line 18
    .line 19
    .line 20
    return-object v0
.end method

.method public static c(Lqzm;)Z
    .locals 3

    .line 1
    const-string v0, "enable_fast_access_bar"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lqzm;->al(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, v0, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const-string v0, "PREF_FAST_ACCESS_BAR_SHOWN"

    .line 16
    .line 17
    invoke-virtual {p0, v0, v2, v2}, Lqzm;->am(Ljava/lang/String;ZZ)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    :goto_0
    return p0
.end method

.method public static d(Ljava/util/Collection;Lwyx;)Lj$/util/stream/Stream;
    .locals 7

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_2

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lulo;

    .line 22
    .line 23
    sget-object v2, Lhbo;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v1}, Lulo;->n()Lukc;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    const-string v3, "locales"

    .line 30
    .line 31
    const-string v4, ""

    .line 32
    .line 33
    invoke-virtual {v2, v3, v4}, Lukc;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    if-eqz v3, :cond_0

    .line 42
    .line 43
    sget-object v2, Lhbo;->a:Lxhg;

    .line 44
    .line 45
    sget-object v3, Lood;->a:Lood;

    .line 46
    .line 47
    invoke-virtual {v2, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    const/16 v3, 0xde

    .line 52
    .line 53
    const-string v4, "ExpressionSuperpacksUtils.java"

    .line 54
    .line 55
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/superpackscommon/ExpressionSuperpacksUtils"

    .line 56
    .line 57
    const-string v6, "getSupportedLanguageTags"

    .line 58
    .line 59
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    check-cast v2, Lxhd;

    .line 64
    .line 65
    const-string v3, "getSupportedLocalesList() : Could not get supported language tags from manifest."

    .line 66
    .line 67
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sget-object v2, Lxed;->a:Lwyx;

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :cond_0
    sget-object v3, Lskw;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 74
    .line 75
    new-instance v3, Lsku;

    .line 76
    .line 77
    invoke-direct {v3}, Lsku;-><init>()V

    .line 78
    .line 79
    .line 80
    sget-object v4, Lhbo;->b:Lwsg;

    .line 81
    .line 82
    invoke-virtual {v4, v2}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    invoke-static {v2}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    new-instance v4, Lgfm;

    .line 94
    .line 95
    const/4 v5, 0x2

    .line 96
    invoke-direct {v4, v3, v5}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v2, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    sget-object v3, Lwwd;->a:Lj$/util/stream/Collector;

    .line 104
    .line 105
    invoke-interface {v2, v3}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    check-cast v2, Lwyx;

    .line 110
    .line 111
    :goto_1
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 112
    .line 113
    .line 114
    move-result v3

    .line 115
    const/4 v4, 0x0

    .line 116
    :goto_2
    if-ge v4, v3, :cond_1

    .line 117
    .line 118
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v5

    .line 122
    check-cast v5, Lskw;

    .line 123
    .line 124
    invoke-virtual {v0, v5, v1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    add-int/lit8 v4, v4, 0x1

    .line 128
    .line 129
    goto :goto_2

    .line 130
    :cond_1
    goto :goto_0

    .line 131
    :cond_2
    const/4 p0, 0x1

    .line 132
    invoke-virtual {v0, p0}, Lwza;->f(Z)Lwze;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-virtual {p0}, Lwze;->f()Lxaf;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    new-instance v1, Lgfm;

    .line 145
    .line 146
    const/16 v2, 0x8

    .line 147
    .line 148
    invoke-direct {v1, v0, v2}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 149
    .line 150
    .line 151
    invoke-interface {p1, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    new-instance v0, Lgfm;

    .line 159
    .line 160
    const/16 v1, 0x9

    .line 161
    .line 162
    invoke-direct {v0, p0, v1}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 163
    .line 164
    .line 165
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    new-instance p1, Lidn;

    .line 170
    .line 171
    const/16 v0, 0x10

    .line 172
    .line 173
    invoke-direct {p1, v0}, Lidn;-><init>(I)V

    .line 174
    .line 175
    .line 176
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    return-object p0
.end method

.method public static final e(Liyx;Lizg;)V
    .locals 12

    .line 1
    iget-boolean v0, p0, Liyx;->j:Z

    .line 2
    .line 3
    if-eqz v0, :cond_d

    .line 4
    .line 5
    invoke-virtual {p1}, Lizg;->a()Lrbl;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    sget-object v1, Lrbl;->a:Lrbl;

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    const/4 v3, 0x1

    .line 13
    if-eq v0, v1, :cond_5

    .line 14
    .line 15
    sget-object v0, Lrbg;->a:Lomh;

    .line 16
    .line 17
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Ljava/lang/Boolean;

    .line 22
    .line 23
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    iget-object v0, p0, Liyx;->c:Lqgi;

    .line 30
    .line 31
    sget-object v1, Lqgi;->c:Lqgi;

    .line 32
    .line 33
    if-eq v0, v1, :cond_0

    .line 34
    .line 35
    move v5, v2

    .line 36
    goto/16 :goto_2

    .line 37
    .line 38
    :cond_0
    iget-object v0, p0, Liyx;->h:Liyr;

    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    check-cast v0, Landroid/view/View;

    .line 44
    .line 45
    invoke-virtual {v0}, Landroid/view/View;->isShown()Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-eqz v0, :cond_1

    .line 50
    .line 51
    move v1, v3

    .line 52
    :cond_1
    iget-object v0, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    const-string v4, "<get-values>(...)"

    .line 59
    .line 60
    invoke-static {v0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 64
    .line 65
    .line 66
    move-result v4

    .line 67
    const/4 v5, 0x2

    .line 68
    if-nez v4, :cond_7

    .line 69
    .line 70
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    if-eqz v4, :cond_7

    .line 79
    .line 80
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    check-cast v4, Lizg;

    .line 85
    .line 86
    iget-object v6, p1, Lizg;->b:Lrbk;

    .line 87
    .line 88
    const-string v7, "newSuggestions"

    .line 89
    .line 90
    invoke-static {v6, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v4}, Lizg;->c()Z

    .line 94
    .line 95
    .line 96
    move-result v7

    .line 97
    const-string v8, "canShowNewSuggestions"

    .line 98
    .line 99
    const-string v9, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsWrapper"

    .line 100
    .line 101
    const-string v10, "ProactiveSuggestionsWrapper.kt"

    .line 102
    .line 103
    if-nez v7, :cond_2

    .line 104
    .line 105
    invoke-virtual {v4}, Lizg;->d()Z

    .line 106
    .line 107
    .line 108
    move-result v7

    .line 109
    if-eqz v7, :cond_3

    .line 110
    .line 111
    :cond_2
    iget-object v7, v4, Lizg;->b:Lrbk;

    .line 112
    .line 113
    iget-object v7, v7, Lrbk;->d:Lrbl;

    .line 114
    .line 115
    iget v7, v7, Lrbl;->w:I

    .line 116
    .line 117
    iget-object v11, v6, Lrbk;->d:Lrbl;

    .line 118
    .line 119
    iget v11, v11, Lrbl;->w:I

    .line 120
    .line 121
    if-ge v7, v11, :cond_3

    .line 122
    .line 123
    sget-object v0, Lizg;->a:Lxhg;

    .line 124
    .line 125
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    const/16 v1, 0x56

    .line 130
    .line 131
    invoke-interface {v0, v9, v8, v1, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    check-cast v0, Lxhd;

    .line 136
    .line 137
    const-string v1, "fails to show %s because there is a list of suggestion is showing with higher priority %s"

    .line 138
    .line 139
    invoke-interface {v0, v1, p1, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 140
    .line 141
    .line 142
    invoke-static {v6}, Lfhf;->ba(Lrbk;)V

    .line 143
    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_3
    if-eqz v1, :cond_6

    .line 147
    .line 148
    iget-object v7, v4, Lizg;->b:Lrbk;

    .line 149
    .line 150
    if-ne v7, v6, :cond_6

    .line 151
    .line 152
    iget-object v6, v4, Lizg;->c:Lpvy;

    .line 153
    .line 154
    iget-object v7, p1, Lizg;->c:Lpvy;

    .line 155
    .line 156
    if-ne v6, v7, :cond_6

    .line 157
    .line 158
    invoke-virtual {v4}, Lizg;->d()Z

    .line 159
    .line 160
    .line 161
    move-result v6

    .line 162
    if-nez v6, :cond_4

    .line 163
    .line 164
    invoke-virtual {v4}, Lizg;->c()Z

    .line 165
    .line 166
    .line 167
    move-result v4

    .line 168
    if-eqz v4, :cond_6

    .line 169
    .line 170
    :cond_4
    sget-object v0, Lizg;->a:Lxhg;

    .line 171
    .line 172
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    const/16 v1, 0x62

    .line 177
    .line 178
    invoke-interface {v0, v9, v8, v1, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 179
    .line 180
    .line 181
    move-result-object v0

    .line 182
    check-cast v0, Lxhd;

    .line 183
    .line 184
    const-string v1, "fails to show because the same suggestions is shown with the same priority %s"

    .line 185
    .line 186
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    :cond_5
    :goto_1
    move v5, v3

    .line 190
    goto :goto_2

    .line 191
    :cond_6
    goto :goto_0

    .line 192
    :cond_7
    :goto_2
    if-ne v5, v3, :cond_8

    .line 193
    .line 194
    sget-object v0, Liyx;->a:Lxhg;

    .line 195
    .line 196
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    const/16 v1, 0x27f

    .line 201
    .line 202
    const-string v2, "ProactiveSuggestionsHolder.kt"

    .line 203
    .line 204
    const-string v3, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolder"

    .line 205
    .line 206
    const-string v4, "maybeDisplaySuggestions"

    .line 207
    .line 208
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    check-cast v0, Lxhd;

    .line 213
    .line 214
    iget-object p0, p0, Liyx;->c:Lqgi;

    .line 215
    .line 216
    const-string v1, "not able to show new suggestions: %s in %s"

    .line 217
    .line 218
    invoke-interface {v0, v1, p1, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 219
    .line 220
    .line 221
    return-void

    .line 222
    :cond_8
    iget-object v0, p0, Liyx;->c:Lqgi;

    .line 223
    .line 224
    iget-object v1, p0, Liyx;->s:Loki;

    .line 225
    .line 226
    new-instance v3, Lqey;

    .line 227
    .line 228
    const/4 v4, 0x0

    .line 229
    const v6, 0x7fffffff

    .line 230
    .line 231
    .line 232
    const/16 v7, -0x278f

    .line 233
    .line 234
    invoke-direct {v3, v7, v4, v0, v6}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 235
    .line 236
    .line 237
    invoke-static {v3}, Lojj;->d(Lqey;)Lojj;

    .line 238
    .line 239
    .line 240
    move-result-object v0

    .line 241
    invoke-virtual {v1, v0}, Loki;->O(Lojj;)V

    .line 242
    .line 243
    .line 244
    new-instance v0, Ljava/util/EnumMap;

    .line 245
    .line 246
    const-class v1, Lrbl;

    .line 247
    .line 248
    invoke-direct {v0, v1}, Ljava/util/EnumMap;-><init>(Ljava/lang/Class;)V

    .line 249
    .line 250
    .line 251
    if-ne v5, v2, :cond_a

    .line 252
    .line 253
    iget-object v1, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 254
    .line 255
    invoke-virtual {v0, v1}, Ljava/util/EnumMap;->putAll(Ljava/util/Map;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {p1}, Lizg;->a()Lrbl;

    .line 259
    .line 260
    .line 261
    move-result-object v1

    .line 262
    invoke-virtual {v0, v1}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    check-cast v1, Lizg;

    .line 267
    .line 268
    if-eqz v1, :cond_9

    .line 269
    .line 270
    iget-object v2, p1, Lizg;->b:Lrbk;

    .line 271
    .line 272
    invoke-virtual {v1, v2}, Lizg;->f(Lrbk;)V

    .line 273
    .line 274
    .line 275
    :cond_9
    invoke-virtual {p1}, Lizg;->a()Lrbl;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    invoke-interface {v0, v1, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 280
    .line 281
    .line 282
    goto :goto_5

    .line 283
    :cond_a
    iget-object v1, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 284
    .line 285
    invoke-virtual {v1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 286
    .line 287
    .line 288
    move-result-object v2

    .line 289
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    :goto_3
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 294
    .line 295
    .line 296
    move-result v3

    .line 297
    if-eqz v3, :cond_c

    .line 298
    .line 299
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    move-result-object v3

    .line 303
    const-string v4, "next(...)"

    .line 304
    .line 305
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 306
    .line 307
    .line 308
    check-cast v3, Lizg;

    .line 309
    .line 310
    invoke-virtual {v3}, Lizg;->a()Lrbl;

    .line 311
    .line 312
    .line 313
    move-result-object v4

    .line 314
    invoke-virtual {p1}, Lizg;->a()Lrbl;

    .line 315
    .line 316
    .line 317
    move-result-object v5

    .line 318
    if-ne v4, v5, :cond_b

    .line 319
    .line 320
    iget-object v4, p1, Lizg;->b:Lrbk;

    .line 321
    .line 322
    invoke-virtual {v3, v4}, Lizg;->f(Lrbk;)V

    .line 323
    .line 324
    .line 325
    goto :goto_4

    .line 326
    :cond_b
    invoke-virtual {v3}, Lizg;->g()V

    .line 327
    .line 328
    .line 329
    :goto_4
    goto :goto_3

    .line 330
    :cond_c
    invoke-virtual {v1}, Ljava/util/EnumMap;->clear()V

    .line 331
    .line 332
    .line 333
    invoke-virtual {p1}, Lizg;->a()Lrbl;

    .line 334
    .line 335
    .line 336
    move-result-object v1

    .line 337
    invoke-interface {v0, v1, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    :goto_5
    invoke-virtual {p0, v0}, Liyx;->j(Ljava/util/EnumMap;)Z

    .line 341
    .line 342
    .line 343
    goto :goto_6

    .line 344
    :cond_d
    sget-object v0, Lizc;->a:Lxhg;

    .line 345
    .line 346
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 347
    .line 348
    .line 349
    move-result-object v0

    .line 350
    const/16 v1, 0x25e

    .line 351
    .line 352
    const-string v2, "ProactiveSuggestionsHolderManager.kt"

    .line 353
    .line 354
    const-string v3, "com/google/android/apps/inputmethod/libs/proactivesuggestion/ProactiveSuggestionsHolderManager$Companion"

    .line 355
    .line 356
    const-string v4, "displayOrCacheSuggestionsInHolder"

    .line 357
    .line 358
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    check-cast v0, Lxhd;

    .line 363
    .line 364
    iget-object v1, p0, Liyx;->c:Lqgi;

    .line 365
    .line 366
    const-string v2, "keyboard view %s is not showing, suggestions are pending to show"

    .line 367
    .line 368
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 369
    .line 370
    .line 371
    iget-object p0, p0, Liyx;->n:Ljava/util/EnumMap;

    .line 372
    .line 373
    invoke-virtual {p1}, Lizg;->a()Lrbl;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    invoke-interface {p0, v0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 378
    .line 379
    .line 380
    :goto_6
    return-void
.end method

.method public static final f(Landroid/content/Context;Lrbl;Lqgi;)Z
    .locals 3

    .line 1
    const-string v0, "applicationContext"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "category"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "keyboardViewType"

    .line 12
    .line 13
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-static {p1}, Lrfl;->e(Lrbl;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    const/4 v1, 0x1

    .line 21
    const/4 v2, 0x0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    invoke-static {p2}, Lkii;->l(Lqgi;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-nez p0, :cond_7

    .line 29
    .line 30
    sget-object p0, Lrbm;->a:Lomh;

    .line 31
    .line 32
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Ljava/lang/Boolean;

    .line 37
    .line 38
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-eqz p0, :cond_6

    .line 43
    .line 44
    sget-object p0, Lqgi;->c:Lqgi;

    .line 45
    .line 46
    if-eq p2, p0, :cond_7

    .line 47
    .line 48
    goto/16 :goto_0

    .line 49
    .line 50
    :cond_0
    invoke-virtual {p1}, Lrbl;->ordinal()I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    if-eqz p1, :cond_6

    .line 55
    .line 56
    if-eq p1, v1, :cond_4

    .line 57
    .line 58
    const/4 v0, 0x2

    .line 59
    if-eq p1, v0, :cond_1

    .line 60
    .line 61
    invoke-static {p2}, Lkii;->l(Lqgi;)Z

    .line 62
    .line 63
    .line 64
    move-result v1

    .line 65
    goto :goto_1

    .line 66
    :cond_1
    sget-object p1, Lqgi;->d:Lqgi;

    .line 67
    .line 68
    if-ne p2, p1, :cond_2

    .line 69
    .line 70
    invoke-static {}, Lmtq;->u()Z

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    if-eqz p1, :cond_2

    .line 75
    .line 76
    sget-object p1, Lmsb;->n:Lomh;

    .line 77
    .line 78
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Ljava/lang/Boolean;

    .line 83
    .line 84
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 85
    .line 86
    .line 87
    move-result p1

    .line 88
    if-nez p1, :cond_6

    .line 89
    .line 90
    :cond_2
    sget-object p1, Lqgi;->c:Lqgi;

    .line 91
    .line 92
    if-ne p2, p1, :cond_3

    .line 93
    .line 94
    invoke-static {}, Lmtq;->x()Z

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    if-nez p1, :cond_7

    .line 99
    .line 100
    sget-object p1, Lrbm;->c:Lomh;

    .line 101
    .line 102
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    check-cast p1, Ljava/lang/Boolean;

    .line 107
    .line 108
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 109
    .line 110
    .line 111
    move-result p1

    .line 112
    if-eqz p1, :cond_6

    .line 113
    .line 114
    invoke-static {}, Lmtq;->t()Z

    .line 115
    .line 116
    .line 117
    move-result p1

    .line 118
    if-eqz p1, :cond_6

    .line 119
    .line 120
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    const-string p2, "getPublic(...)"

    .line 125
    .line 126
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    const p2, 0x7f140a85

    .line 130
    .line 131
    .line 132
    invoke-virtual {p1, p2, v2}, Lcgm;->x(IZ)Z

    .line 133
    .line 134
    .line 135
    move-result p2

    .line 136
    if-eqz p2, :cond_7

    .line 137
    .line 138
    sget-object p2, Lmsa;->b:Lmsa;

    .line 139
    .line 140
    invoke-static {p0, p1, p2}, Lpjh;->as(Landroid/content/Context;Lqzm;Lmsa;)Z

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-eqz p0, :cond_6

    .line 145
    .line 146
    goto :goto_1

    .line 147
    :cond_3
    invoke-static {p2}, Lkii;->l(Lqgi;)Z

    .line 148
    .line 149
    .line 150
    move-result v1

    .line 151
    goto :goto_1

    .line 152
    :cond_4
    sget-object p1, Lqgi;->c:Lqgi;

    .line 153
    .line 154
    if-ne p2, p1, :cond_5

    .line 155
    .line 156
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    const p1, 0x7f140922

    .line 161
    .line 162
    .line 163
    invoke-virtual {p0, p1, v2}, Lcgm;->x(IZ)Z

    .line 164
    .line 165
    .line 166
    move-result p0

    .line 167
    if-nez p0, :cond_7

    .line 168
    .line 169
    invoke-static {}, Lmtq;->t()Z

    .line 170
    .line 171
    .line 172
    move-result p0

    .line 173
    if-nez p0, :cond_6

    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_5
    invoke-static {p2}, Lkii;->l(Lqgi;)Z

    .line 177
    .line 178
    .line 179
    move-result v1

    .line 180
    goto :goto_1

    .line 181
    :cond_6
    :goto_0
    move v1, v2

    .line 182
    :cond_7
    :goto_1
    return v1
.end method

.method public static g()Z
    .locals 1

    .line 1
    sget-object v0, Liyp;->b:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    return v0
.end method

.method public static h()Z
    .locals 1

    .line 1
    sget-object v0, Liyp;->c:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    return v0
.end method

.method public static i()Laawz;
    .locals 7

    .line 1
    sget-object v0, Lkyo;->a:Lkyo;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 8
    .line 9
    .line 10
    move-result-wide v1

    .line 11
    const-wide/32 v3, 0x3b9aca00

    .line 12
    .line 13
    .line 14
    div-long v5, v1, v3

    .line 15
    .line 16
    rem-long/2addr v1, v3

    .line 17
    long-to-int v1, v1

    .line 18
    invoke-static {v5, v6, v1}, Labai;->c(JI)Laawq;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-virtual {v0}, Laawz;->O()V

    .line 23
    .line 24
    .line 25
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 26
    .line 27
    check-cast v2, Lkyo;

    .line 28
    .line 29
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iput-object v1, v2, Lkyo;->e:Laawq;

    .line 33
    .line 34
    iget v1, v2, Lkyo;->b:I

    .line 35
    .line 36
    or-int/lit8 v1, v1, 0x1

    .line 37
    .line 38
    iput v1, v2, Lkyo;->b:I

    .line 39
    .line 40
    return-object v0
.end method

.method public static j(Landroid/content/Context;)Lqkn;
    .locals 4

    .line 1
    sget-object v0, Lqkq;->a:Lxhg;

    .line 2
    .line 3
    new-instance v0, Lqkn;

    .line 4
    .line 5
    invoke-direct {v0}, Lqkn;-><init>()V

    .line 6
    .line 7
    .line 8
    const/4 v1, 0x3

    .line 9
    new-array v1, v1, [Lqpc;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    sget-object v3, Lsmx;->a:Lqpc;

    .line 13
    .line 14
    aput-object v3, v1, v2

    .line 15
    .line 16
    const/4 v2, 0x1

    .line 17
    sget-object v3, Lpmd;->c:Lqpc;

    .line 18
    .line 19
    aput-object v3, v1, v2

    .line 20
    .line 21
    const/4 v2, 0x2

    .line 22
    sget-object v3, Lpiy;->a:Lpiy;

    .line 23
    .line 24
    aput-object v3, v1, v2

    .line 25
    .line 26
    invoke-virtual {v0, v1}, Lqkn;->h([Lqpc;)V

    .line 27
    .line 28
    .line 29
    sget-object v1, Lipj;->a:Lomh;

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Lqkn;->k(Lomh;)V

    .line 32
    .line 33
    .line 34
    const v1, 0x7f140979

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-virtual {v0, p0}, Lqkn;->f(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    return-object v0
.end method

.method public static k(Landroid/content/Context;)Lvon;
    .locals 2

    .line 1
    new-instance v0, Lvon;

    .line 2
    .line 3
    new-instance v1, Liud;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, p0, v1}, Lvon;-><init>(Landroid/content/Context;Ltjg;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method private static final l(Lqgi;)Z
    .locals 3

    .line 1
    sget-object v0, Lqgi;->a:Lqgi;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eq p0, v0, :cond_1

    .line 5
    .line 6
    sget-object v0, Lqgi;->d:Lqgi;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-ne p0, v0, :cond_0

    .line 10
    .line 11
    invoke-static {}, Lmtq;->x()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_1

    .line 16
    .line 17
    :cond_0
    move v1, v2

    .line 18
    :cond_1
    return v1
.end method
