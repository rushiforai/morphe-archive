.class public final Liyy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrbe;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lfqx;I)V
    .locals 0

    .line 1
    iput p2, p0, Liyy;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liyy;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Liyy;->$cid:I

    iput-object p1, p0, Liyy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Lrhx;I)V
    .locals 0

    .line 13
    iput p2, p0, Liyy;->$cid:I

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Liyy;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final synthetic ei(Ljava/lang/Class;)V
    .locals 0

    .line 1
    iget p0, p0, Liyy;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_2

    .line 4
    .line 5
    const/4 p1, 0x1

    .line 6
    if-eq p0, p1, :cond_1

    .line 7
    .line 8
    const/4 p1, 0x2

    .line 9
    if-eq p0, p1, :cond_0

    .line 10
    .line 11
    const-string p0, "SpellCheckerExtension$2.onClear"

    .line 12
    .line 13
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const-string p0, "UndoUiExtension$clearProactiveSuggestionsListener$1.onClear"

    .line 21
    .line 22
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const-string p0, "AutoPasteSuggestionHelper$2.onClear"

    .line 30
    .line 31
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_2
    const-string p0, "ProactiveSuggestionsHolderManager$clearSuggestionsListener$1.onClear"

    .line 39
    .line 40
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 44
    .line 45
    .line 46
    :goto_0
    return-void
.end method

.method public final synthetic ej(Lqph;)V
    .locals 5

    .line 1
    iget v0, p0, Liyy;->$cid:I

    .line 2
    .line 3
    const-string v1, "suggestionsCategory"

    .line 4
    .line 5
    if-eqz v0, :cond_6

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_4

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    if-eq v0, v2, :cond_1

    .line 12
    .line 13
    const-string v0, "SpellCheckerExtension$2.onReceive"

    .line 14
    .line 15
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    :try_start_0
    check-cast p1, Lrbf;

    .line 19
    .line 20
    iget-object p1, p1, Lrbf;->a:Lrbl;

    .line 21
    .line 22
    iget-object p0, p0, Liyy;->a:Ljava/lang/Object;

    .line 23
    .line 24
    move-object v0, p0

    .line 25
    check-cast v0, Lrhx;

    .line 26
    .line 27
    iget-boolean v0, v0, Lrhx;->g:Z

    .line 28
    .line 29
    if-nez v0, :cond_0

    .line 30
    .line 31
    sget-object v0, Lrhx;->b:Lrbl;

    .line 32
    .line 33
    if-ne p1, v0, :cond_0

    .line 34
    .line 35
    move-object p1, p0

    .line 36
    check-cast p1, Lrhx;

    .line 37
    .line 38
    iget-object p1, p1, Lrhx;->e:Lria;

    .line 39
    .line 40
    move-object v0, p0

    .line 41
    check-cast v0, Lrhx;

    .line 42
    .line 43
    iput-object p1, v0, Lrhx;->f:Lria;

    .line 44
    .line 45
    move-object p1, p0

    .line 46
    check-cast p1, Lrhx;

    .line 47
    .line 48
    invoke-virtual {p1}, Lrhx;->w()V

    .line 49
    .line 50
    .line 51
    move-object p1, p0

    .line 52
    check-cast p1, Lrhx;

    .line 53
    .line 54
    iget-object p1, p1, Lrhx;->c:Ljava/util/Map;

    .line 55
    .line 56
    invoke-interface {p1}, Ljava/util/Map;->clear()V

    .line 57
    .line 58
    .line 59
    move-object p1, p0

    .line 60
    check-cast p1, Lrhx;

    .line 61
    .line 62
    const/4 v0, 0x0

    .line 63
    iput-object v0, p1, Lrhx;->d:Lrbk;

    .line 64
    .line 65
    check-cast p0, Lrhx;

    .line 66
    .line 67
    iput-object v0, p0, Lrhx;->e:Lria;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 68
    .line 69
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 70
    .line 71
    .line 72
    return-void

    .line 73
    :catchall_0
    move-exception p0

    .line 74
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 75
    .line 76
    .line 77
    throw p0

    .line 78
    :cond_1
    const-string v0, "UndoUiExtension$clearProactiveSuggestionsListener$1.onReceive"

    .line 79
    .line 80
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    :try_start_1
    check-cast p1, Lrbf;

    .line 84
    .line 85
    iget-object p1, p1, Lrbf;->a:Lrbl;

    .line 86
    .line 87
    if-nez p1, :cond_2

    .line 88
    .line 89
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    :cond_2
    sget-object v0, Lrbl;->q:Lrbl;

    .line 93
    .line 94
    if-ne p1, v0, :cond_3

    .line 95
    .line 96
    iget-object p0, p0, Liyy;->a:Ljava/lang/Object;

    .line 97
    .line 98
    move-object p1, p0

    .line 99
    check-cast p1, Lkng;

    .line 100
    .line 101
    iget-object p1, p1, Lkng;->j:Lrbk;

    .line 102
    .line 103
    if-eqz p1, :cond_3

    .line 104
    .line 105
    move-object p1, p0

    .line 106
    check-cast p1, Lkng;

    .line 107
    .line 108
    iget-object p1, p1, Lkng;->t:Lktq;

    .line 109
    .line 110
    sget-object v0, Lkna;->a:Lkna;

    .line 111
    .line 112
    move-object v1, p0

    .line 113
    check-cast v1, Lkng;

    .line 114
    .line 115
    iput-object v0, v1, Lkng;->t:Lktq;

    .line 116
    .line 117
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 118
    .line 119
    .line 120
    move-result p1

    .line 121
    if-nez p1, :cond_3

    .line 122
    .line 123
    check-cast p0, Lkng;

    .line 124
    .line 125
    invoke-virtual {p0}, Lkng;->e()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 126
    .line 127
    .line 128
    :cond_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 129
    .line 130
    .line 131
    return-void

    .line 132
    :catchall_1
    move-exception p0

    .line 133
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 134
    .line 135
    .line 136
    throw p0

    .line 137
    :cond_4
    const-string v0, "AutoPasteSuggestionHelper$2.onReceive"

    .line 138
    .line 139
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 140
    .line 141
    .line 142
    :try_start_2
    check-cast p1, Lrbf;

    .line 143
    .line 144
    iget-object v0, p1, Lrbf;->a:Lrbl;

    .line 145
    .line 146
    iget-object p1, p1, Lrbf;->c:Lqgi;

    .line 147
    .line 148
    iget-object p0, p0, Liyy;->a:Ljava/lang/Object;

    .line 149
    .line 150
    move-object v1, p0

    .line 151
    check-cast v1, Lfqx;

    .line 152
    .line 153
    iget-boolean v1, v1, Lfqx;->g:Z

    .line 154
    .line 155
    if-nez v1, :cond_5

    .line 156
    .line 157
    sget-object v1, Lrbl;->c:Lrbl;

    .line 158
    .line 159
    if-ne v0, v1, :cond_5

    .line 160
    .line 161
    if-nez p1, :cond_5

    .line 162
    .line 163
    check-cast p0, Lfqx;

    .line 164
    .line 165
    const/4 p1, 0x7

    .line 166
    invoke-virtual {p0, p1}, Lfqx;->d(I)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 167
    .line 168
    .line 169
    :cond_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :catchall_2
    move-exception p0

    .line 174
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 175
    .line 176
    .line 177
    throw p0

    .line 178
    :cond_6
    const-string v0, "ProactiveSuggestionsHolderManager$clearSuggestionsListener$1.onReceive"

    .line 179
    .line 180
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    :try_start_3
    check-cast p1, Lrbf;

    .line 184
    .line 185
    iget-object v0, p1, Lrbf;->a:Lrbl;

    .line 186
    .line 187
    iget-object v2, p1, Lrbf;->c:Lqgi;

    .line 188
    .line 189
    iget-boolean p1, p1, Lrbf;->b:Z

    .line 190
    .line 191
    if-nez v0, :cond_7

    .line 192
    .line 193
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    :cond_7
    iget-object p0, p0, Liyy;->a:Ljava/lang/Object;

    .line 197
    .line 198
    if-nez v2, :cond_8

    .line 199
    .line 200
    move-object v1, p0

    .line 201
    check-cast v1, Lizc;

    .line 202
    .line 203
    iget-object v1, v1, Lizc;->f:Ljava/util/EnumMap;

    .line 204
    .line 205
    invoke-virtual {v1, v0}, Ljava/util/EnumMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 206
    .line 207
    .line 208
    move-object v1, p0

    .line 209
    check-cast v1, Lizc;

    .line 210
    .line 211
    iget-object v1, v1, Lizc;->e:Ljava/util/EnumMap;

    .line 212
    .line 213
    invoke-virtual {v1}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    new-instance v2, Lhqt;

    .line 218
    .line 219
    const/16 v3, 0xa

    .line 220
    .line 221
    invoke-direct {v2, v0, v3}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 222
    .line 223
    .line 224
    new-instance v3, Lima;

    .line 225
    .line 226
    const/16 v4, 0x9

    .line 227
    .line 228
    invoke-direct {v3, v2, v4}, Lima;-><init>(Ljava/lang/Object;I)V

    .line 229
    .line 230
    .line 231
    invoke-static {v1, v3}, Lj$/util/Collection$-EL;->removeIf(Ljava/util/Collection;Ljava/util/function/Predicate;)Z

    .line 232
    .line 233
    .line 234
    check-cast p0, Lizc;

    .line 235
    .line 236
    iget-object p0, p0, Lizc;->d:Ljava/util/EnumMap;

    .line 237
    .line 238
    invoke-virtual {p0}, Ljava/util/EnumMap;->values()Ljava/util/Collection;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 243
    .line 244
    .line 245
    move-result-object p0

    .line 246
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 247
    .line 248
    .line 249
    move-result v1

    .line 250
    if-eqz v1, :cond_a

    .line 251
    .line 252
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v1

    .line 256
    const-string v2, "next(...)"

    .line 257
    .line 258
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 259
    .line 260
    .line 261
    check-cast v1, Liyx;

    .line 262
    .line 263
    invoke-virtual {v1, v0, p1}, Liyx;->c(Lrbl;Z)V

    .line 264
    .line 265
    .line 266
    goto :goto_0

    .line 267
    :cond_8
    move-object v1, p0

    .line 268
    check-cast v1, Lizc;

    .line 269
    .line 270
    iget-object v1, v1, Lizc;->e:Ljava/util/EnumMap;

    .line 271
    .line 272
    invoke-virtual {v1, v2}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 273
    .line 274
    .line 275
    move-result-object v1

    .line 276
    check-cast v1, Ljava/util/EnumMap;

    .line 277
    .line 278
    if-eqz v1, :cond_9

    .line 279
    .line 280
    invoke-virtual {v1, v0}, Ljava/util/EnumMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v1

    .line 284
    check-cast v1, Lizg;

    .line 285
    .line 286
    :cond_9
    check-cast p0, Lizc;

    .line 287
    .line 288
    iget-object p0, p0, Lizc;->d:Ljava/util/EnumMap;

    .line 289
    .line 290
    invoke-virtual {p0, v2}, Ljava/util/EnumMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    check-cast p0, Liyx;

    .line 295
    .line 296
    if-eqz p0, :cond_a

    .line 297
    .line 298
    invoke-virtual {p0, v0, p1}, Liyx;->c(Lrbl;Z)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 299
    .line 300
    .line 301
    :cond_a
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 302
    .line 303
    .line 304
    return-void

    .line 305
    :catchall_3
    move-exception p0

    .line 306
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 307
    .line 308
    .line 309
    throw p0
.end method
