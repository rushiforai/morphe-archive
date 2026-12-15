.class public final Lizb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvx;


# instance fields
.field final synthetic a:Lizc;


# direct methods
.method public constructor <init>(Lizc;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lizb;->a:Lizc;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 5

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "keyboardType"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-nez p2, :cond_1

    .line 9
    .line 10
    const-string p1, "keyboardViewType"

    .line 11
    .line 12
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    const-string p1, "keyboardView"

    .line 16
    .line 17
    if-nez p3, :cond_2

    .line 18
    .line 19
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    move-object v0, p3

    .line 23
    check-cast v0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 24
    .line 25
    const v1, 0x7f0b057c

    .line 26
    .line 27
    .line 28
    const/4 v2, 0x0

    .line 29
    invoke-virtual {v0, v1, v2}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B(IZ)Landroid/view/View;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    if-eqz v0, :cond_5

    .line 34
    .line 35
    check-cast v0, Liyr;

    .line 36
    .line 37
    const v3, 0x7f0b057d

    .line 38
    .line 39
    .line 40
    invoke-virtual {p3, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v4

    .line 44
    if-eqz v4, :cond_3

    .line 45
    .line 46
    move-object v1, v0

    .line 47
    check-cast v1, Landroid/view/View;

    .line 48
    .line 49
    invoke-virtual {v1, v2}, Landroid/view/View;->setVisibility(I)V

    .line 50
    .line 51
    .line 52
    move v1, v3

    .line 53
    :cond_3
    iget-object p0, p0, Lizb;->a:Lizc;

    .line 54
    .line 55
    new-instance v2, Ldan;

    .line 56
    .line 57
    const/16 v3, 0x11

    .line 58
    .line 59
    invoke-direct {v2, p0, p2, v3}, Ldan;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 60
    .line 61
    .line 62
    new-instance v3, Lgfm;

    .line 63
    .line 64
    const/4 v4, 0x5

    .line 65
    invoke-direct {v3, v2, v4}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    iget-object p0, p0, Lizc;->d:Ljava/util/EnumMap;

    .line 69
    .line 70
    invoke-static {p0, p2, v3}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Liyx;

    .line 75
    .line 76
    if-nez p3, :cond_4

    .line 77
    .line 78
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    :cond_4
    iget-object p1, p0, Liyx;->s:Loki;

    .line 82
    .line 83
    invoke-interface {v0, p1}, Liyr;->g(Loki;)V

    .line 84
    .line 85
    .line 86
    iput-object v0, p0, Liyx;->h:Liyr;

    .line 87
    .line 88
    iput v1, p0, Liyx;->i:I

    .line 89
    .line 90
    iput-object p3, p0, Liyx;->e:Landroid/view/View;

    .line 91
    .line 92
    const p2, 0x7f0b2916

    .line 93
    .line 94
    .line 95
    invoke-virtual {p3, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 96
    .line 97
    .line 98
    move-result-object p2

    .line 99
    iput-object p2, p0, Liyx;->g:Landroid/view/View;

    .line 100
    .line 101
    invoke-virtual {p1}, Loki;->A()Lpvz;

    .line 102
    .line 103
    .line 104
    move-result-object p1

    .line 105
    iget-object p2, p0, Liyx;->c:Lqgi;

    .line 106
    .line 107
    iget-object p3, p0, Liyx;->r:Lpvv;

    .line 108
    .line 109
    check-cast p1, Lpwo;

    .line 110
    .line 111
    const/4 v0, 0x0

    .line 112
    invoke-virtual {p1, v0, p2, v1, p3}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 113
    .line 114
    .line 115
    sget-object p1, Lqgi;->c:Lqgi;

    .line 116
    .line 117
    if-ne p2, p1, :cond_5

    .line 118
    .line 119
    const/4 p1, 0x1

    .line 120
    iput-boolean p1, p0, Liyx;->j:Z

    .line 121
    .line 122
    :cond_5
    return-void
.end method

.method public final d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 1

    .line 1
    const-string v0, "viewToAttach"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lizb;->a:Lizc;

    .line 7
    .line 8
    const/4 p2, 0x0

    .line 9
    invoke-virtual {p0, p1, p3, p2}, Lizc;->d(Lqgi;Landroid/view/View;Z)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0, p1, p3}, Lizc;->c(Lqgi;Landroid/view/View;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0, p1, p3}, Lizc;->b(Lqgi;Landroid/view/View;)V

    .line 16
    .line 17
    .line 18
    return-void
.end method

.method public final e(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "keyboardView"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lizb;->a:Lizc;

    .line 9
    .line 10
    invoke-virtual {p0, p1, p2}, Lizc;->b(Lqgi;Landroid/view/View;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final f(Lqgi;Landroid/view/View;Z)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "keyboardView"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lizb;->a:Lizc;

    .line 9
    .line 10
    invoke-virtual {p0, p1, p2, p3}, Lizc;->d(Lqgi;Landroid/view/View;Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final g(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "keyboardView"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lizb;->a:Lizc;

    .line 9
    .line 10
    invoke-virtual {p0, p1, p2}, Lizc;->c(Lqgi;Landroid/view/View;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 5

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "keyboardType"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string p1, "keyboardViewType"

    .line 9
    .line 10
    if-nez p2, :cond_1

    .line 11
    .line 12
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    iget-object p0, p0, Lizb;->a:Lizc;

    .line 16
    .line 17
    if-nez p2, :cond_2

    .line 18
    .line 19
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-virtual {p0, p2}, Lizc;->a(Lqgi;)Liyx;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    if-eqz p1, :cond_c

    .line 27
    .line 28
    iget-object v0, p1, Liyx;->e:Landroid/view/View;

    .line 29
    .line 30
    if-ne v0, p3, :cond_c

    .line 31
    .line 32
    const/4 p3, 0x1

    .line 33
    iput-boolean p3, p1, Liyx;->j:Z

    .line 34
    .line 35
    iget-object p3, p0, Lizc;->f:Ljava/util/EnumMap;

    .line 36
    .line 37
    invoke-virtual {p3}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 38
    .line 39
    .line 40
    move-result-object p3

    .line 41
    new-instance v0, Ldbo;

    .line 42
    .line 43
    const/4 v1, 0x2

    .line 44
    invoke-direct {v0, p0, p2, p1, v1}, Ldbo;-><init>(Lizc;Lqgi;Liyx;I)V

    .line 45
    .line 46
    .line 47
    new-instance v1, Lglg;

    .line 48
    .line 49
    const/4 v2, 0x6

    .line 50
    invoke-direct {v1, v0, v2}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 51
    .line 52
    .line 53
    invoke-static {p3, v1}, Lj$/util/Collection$-EL;->removeIf(Ljava/util/Collection;Ljava/util/function/Predicate;)Z

    .line 54
    .line 55
    .line 56
    iget-object p3, p0, Lizc;->e:Ljava/util/EnumMap;

    .line 57
    .line 58
    invoke-virtual {p3, p2}, Ljava/util/EnumMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p3

    .line 62
    check-cast p3, Ljava/util/EnumMap;

    .line 63
    .line 64
    const-string v0, "next(...)"

    .line 65
    .line 66
    if-eqz p3, :cond_4

    .line 67
    .line 68
    invoke-virtual {p3}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 69
    .line 70
    .line 71
    move-result-object p3

    .line 72
    invoke-interface {p3}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 73
    .line 74
    .line 75
    move-result-object p3

    .line 76
    :goto_0
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 77
    .line 78
    .line 79
    move-result v1

    .line 80
    if-eqz v1, :cond_4

    .line 81
    .line 82
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    invoke-static {v1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 87
    .line 88
    .line 89
    check-cast v1, Lizg;

    .line 90
    .line 91
    iget-object v2, p0, Lizc;->b:Landroid/content/Context;

    .line 92
    .line 93
    invoke-virtual {v1}, Lizg;->a()Lrbl;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    invoke-static {v2, v3, p2}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 98
    .line 99
    .line 100
    move-result v2

    .line 101
    if-eqz v2, :cond_3

    .line 102
    .line 103
    iget-object v2, p1, Liyx;->n:Ljava/util/EnumMap;

    .line 104
    .line 105
    invoke-virtual {v1}, Lizg;->a()Lrbl;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    invoke-interface {v2, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    :cond_3
    goto :goto_0

    .line 113
    :cond_4
    iget-object p3, p0, Lizc;->d:Ljava/util/EnumMap;

    .line 114
    .line 115
    invoke-virtual {p3}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 116
    .line 117
    .line 118
    move-result-object p3

    .line 119
    invoke-interface {p3}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 120
    .line 121
    .line 122
    move-result-object p3

    .line 123
    :goto_1
    invoke-interface {p3}, Ljava/util/Iterator;->hasNext()Z

    .line 124
    .line 125
    .line 126
    move-result v1

    .line 127
    if-eqz v1, :cond_b

    .line 128
    .line 129
    invoke-interface {p3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 130
    .line 131
    .line 132
    move-result-object v1

    .line 133
    invoke-static {v1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 134
    .line 135
    .line 136
    check-cast v1, Liyx;

    .line 137
    .line 138
    if-eq v1, p1, :cond_a

    .line 139
    .line 140
    iget-object v2, v1, Liyx;->m:Ljava/util/EnumMap;

    .line 141
    .line 142
    invoke-virtual {v2}, Ljava/util/EnumMap;->keySet()Ljava/util/Set;

    .line 143
    .line 144
    .line 145
    move-result-object v2

    .line 146
    const-string v3, "<get-keys>(...)"

    .line 147
    .line 148
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    instance-of v3, v2, Ljava/util/Collection;

    .line 152
    .line 153
    if-eqz v3, :cond_5

    .line 154
    .line 155
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 156
    .line 157
    .line 158
    move-result v3

    .line 159
    if-nez v3, :cond_8

    .line 160
    .line 161
    :cond_5
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 162
    .line 163
    .line 164
    move-result-object v2

    .line 165
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 166
    .line 167
    .line 168
    move-result v3

    .line 169
    if-eqz v3, :cond_8

    .line 170
    .line 171
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v3

    .line 175
    check-cast v3, Lrbl;

    .line 176
    .line 177
    if-nez v3, :cond_6

    .line 178
    .line 179
    invoke-static {}, Lacyo;->g()V

    .line 180
    .line 181
    .line 182
    :cond_6
    invoke-static {v3}, Lrfl;->e(Lrbl;)Z

    .line 183
    .line 184
    .line 185
    move-result v3

    .line 186
    if-eqz v3, :cond_7

    .line 187
    .line 188
    invoke-virtual {v1}, Liyx;->d()V

    .line 189
    .line 190
    .line 191
    goto :goto_3

    .line 192
    :cond_7
    goto :goto_2

    .line 193
    :cond_8
    :goto_3
    iget-object v1, v1, Liyx;->n:Ljava/util/EnumMap;

    .line 194
    .line 195
    invoke-virtual {v1}, Ljava/util/EnumMap;->entrySet()Ljava/util/Set;

    .line 196
    .line 197
    .line 198
    move-result-object v1

    .line 199
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 200
    .line 201
    .line 202
    move-result-object v1

    .line 203
    :goto_4
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 204
    .line 205
    .line 206
    move-result v2

    .line 207
    if-eqz v2, :cond_a

    .line 208
    .line 209
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 210
    .line 211
    .line 212
    move-result-object v2

    .line 213
    invoke-static {v2, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    check-cast v2, Ljava/util/Map$Entry;

    .line 217
    .line 218
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v3

    .line 222
    const-string v4, "component1(...)"

    .line 223
    .line 224
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    check-cast v3, Lrbl;

    .line 228
    .line 229
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v2

    .line 233
    const-string v4, "component2(...)"

    .line 234
    .line 235
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 236
    .line 237
    .line 238
    check-cast v2, Lizg;

    .line 239
    .line 240
    invoke-static {v3}, Lrfl;->e(Lrbl;)Z

    .line 241
    .line 242
    .line 243
    move-result v4

    .line 244
    if-eqz v4, :cond_9

    .line 245
    .line 246
    iget-object v4, p0, Lizc;->b:Landroid/content/Context;

    .line 247
    .line 248
    invoke-static {v4, v3, p2}, Lkii;->f(Landroid/content/Context;Lrbl;Lqgi;)Z

    .line 249
    .line 250
    .line 251
    move-result v4

    .line 252
    if-eqz v4, :cond_9

    .line 253
    .line 254
    invoke-virtual {v2}, Lizg;->e()Z

    .line 255
    .line 256
    .line 257
    move-result v4

    .line 258
    if-eqz v4, :cond_9

    .line 259
    .line 260
    iget-object v4, p1, Liyx;->n:Ljava/util/EnumMap;

    .line 261
    .line 262
    invoke-static {v4, v3, v2}, Lj$/util/Map$-EL;->putIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 263
    .line 264
    .line 265
    invoke-interface {v1}, Ljava/util/Iterator;->remove()V

    .line 266
    .line 267
    .line 268
    :cond_9
    goto :goto_4

    .line 269
    :cond_a
    goto/16 :goto_1

    .line 270
    .line 271
    :cond_b
    invoke-virtual {p1}, Liyx;->i()Z

    .line 272
    .line 273
    .line 274
    move-result p2

    .line 275
    if-eqz p2, :cond_c

    .line 276
    .line 277
    iget-object p2, p1, Liyx;->c:Lqgi;

    .line 278
    .line 279
    sget-object p3, Lqgi;->d:Lqgi;

    .line 280
    .line 281
    if-ne p2, p3, :cond_c

    .line 282
    .line 283
    iget-object p1, p1, Liyx;->m:Ljava/util/EnumMap;

    .line 284
    .line 285
    sget-object p2, Lrbl;->c:Lrbl;

    .line 286
    .line 287
    invoke-interface {p1, p2}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 288
    .line 289
    .line 290
    move-result p1

    .line 291
    if-eqz p1, :cond_c

    .line 292
    .line 293
    sget-object p1, Lqgi;->c:Lqgi;

    .line 294
    .line 295
    invoke-virtual {p0, p1}, Lizc;->a(Lqgi;)Liyx;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    if-eqz p0, :cond_c

    .line 300
    .line 301
    iget-object p1, p0, Liyx;->h:Liyr;

    .line 302
    .line 303
    if-eqz p1, :cond_c

    .line 304
    .line 305
    const/4 p1, 0x0

    .line 306
    invoke-virtual {p0, p2, p1}, Liyx;->c(Lrbl;Z)V

    .line 307
    .line 308
    .line 309
    :cond_c
    return-void
.end method

.method public final gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "keyboardType"

    .line 4
    .line 5
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const-string p1, "keyboardViewType"

    .line 9
    .line 10
    if-nez p2, :cond_1

    .line 11
    .line 12
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_1
    iget-object p0, p0, Lizb;->a:Lizc;

    .line 16
    .line 17
    if-nez p2, :cond_2

    .line 18
    .line 19
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :cond_2
    invoke-virtual {p0, p2}, Lizc;->a(Lqgi;)Liyx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    if-eqz p0, :cond_5

    .line 27
    .line 28
    iget-object p2, p0, Liyx;->e:Landroid/view/View;

    .line 29
    .line 30
    if-ne p2, p3, :cond_5

    .line 31
    .line 32
    const/4 p2, 0x1

    .line 33
    iput-boolean p2, p0, Liyx;->j:Z

    .line 34
    .line 35
    iput-boolean p2, p0, Liyx;->k:Z

    .line 36
    .line 37
    iget-object p2, p0, Liyx;->m:Ljava/util/EnumMap;

    .line 38
    .line 39
    invoke-virtual {p2}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    invoke-interface {p2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result p3

    .line 51
    if-eqz p3, :cond_5

    .line 52
    .line 53
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p3

    .line 57
    const-string v0, "next(...)"

    .line 58
    .line 59
    invoke-static {p3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    check-cast p3, Lizg;

    .line 63
    .line 64
    iget-object v0, p0, Liyx;->c:Lqgi;

    .line 65
    .line 66
    if-nez v0, :cond_3

    .line 67
    .line 68
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 69
    .line 70
    .line 71
    :cond_3
    invoke-virtual {p3}, Lizg;->c()Z

    .line 72
    .line 73
    .line 74
    move-result v1

    .line 75
    if-eqz v1, :cond_4

    .line 76
    .line 77
    invoke-virtual {p3, v0}, Lizg;->b(Lqgi;)V

    .line 78
    .line 79
    .line 80
    :cond_4
    goto :goto_0

    .line 81
    :cond_5
    return-void
.end method
