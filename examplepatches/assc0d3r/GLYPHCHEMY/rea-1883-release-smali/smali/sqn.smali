.class public final synthetic Lsqn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lsqn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsqn;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lsqn;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lsqo;Lsql;I)V
    .locals 0

    .line 11
    iput p3, p0, Lsqn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lsqn;->a:Ljava/lang/Object;

    iput-object p2, p0, Lsqn;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 2

    .line 1
    iget v0, p0, Lsqn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lsqn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    check-cast p1, Landroid/net/Uri;

    .line 9
    .line 10
    iget-object p1, p0, Lsqn;->a:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object p0, p0, Lsqn;->b:Ljava/lang/Object;

    .line 13
    .line 14
    new-instance v0, Lvco;

    .line 15
    .line 16
    check-cast p0, Landroid/content/ContentResolver;

    .line 17
    .line 18
    check-cast p1, Landroid/net/Uri;

    .line 19
    .line 20
    invoke-direct {v0, p0, p1}, Lvco;-><init>(Landroid/content/ContentResolver;Landroid/net/Uri;)V

    .line 21
    .line 22
    .line 23
    return-object v0

    .line 24
    :cond_0
    check-cast p1, Lidh;

    .line 25
    .line 26
    new-instance v0, Lgfm;

    .line 27
    .line 28
    iget-object v1, p0, Lsqn;->b:Ljava/lang/Object;

    .line 29
    .line 30
    const/4 v2, 0x3

    .line 31
    invoke-direct {v0, v1, v2}, Lgfm;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lsqn;->a:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-static {p0, p1, v0}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    return-object v0

    .line 41
    :cond_1
    check-cast p1, Ljava/util/Map$Entry;

    .line 42
    .line 43
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Ljava/util/Locale;

    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    invoke-interface {p1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lkxh;

    .line 58
    .line 59
    iget-object p0, p0, Lsqn;->b:Ljava/lang/Object;

    .line 60
    .line 61
    check-cast p0, Lsql;

    .line 62
    .line 63
    iget-object p0, p0, Lsql;->e:Lsqk;

    .line 64
    .line 65
    if-nez p0, :cond_2

    .line 66
    .line 67
    sget-object p0, Lsqk;->a:Lsqk;

    .line 68
    .line 69
    :cond_2
    sget-object v2, Lsqj;->a:Lsqj;

    .line 70
    .line 71
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    iget-object v3, p0, Lsqk;->c:Laaxu;

    .line 76
    .line 77
    invoke-static {v3}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    new-instance v4, Lref;

    .line 82
    .line 83
    const/16 v5, 0x9

    .line 84
    .line 85
    invoke-direct {v4, v0, v5}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 89
    .line 90
    .line 91
    move-result-object v3

    .line 92
    new-instance v4, Lref;

    .line 93
    .line 94
    const/16 v5, 0x8

    .line 95
    .line 96
    invoke-direct {v4, p1, v5}, Lref;-><init>(Ljava/lang/Object;I)V

    .line 97
    .line 98
    .line 99
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    new-instance v4, Lsqm;

    .line 104
    .line 105
    const/4 v5, 0x0

    .line 106
    invoke-direct {v4, v5}, Lsqm;-><init>(I)V

    .line 107
    .line 108
    .line 109
    invoke-interface {v3, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    invoke-interface {v3}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 114
    .line 115
    .line 116
    move-result-object v3

    .line 117
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 118
    .line 119
    .line 120
    move-result-object v4

    .line 121
    invoke-virtual {v4}, Lj$/time/Instant;->getEpochSecond()J

    .line 122
    .line 123
    .line 124
    move-result-wide v5

    .line 125
    invoke-virtual {v4}, Lj$/time/Instant;->getNano()I

    .line 126
    .line 127
    .line 128
    move-result v4

    .line 129
    invoke-static {v5, v6, v4}, Labak;->c(JI)Laazg;

    .line 130
    .line 131
    .line 132
    move-result-object v4

    .line 133
    invoke-virtual {v3, v4}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    check-cast v3, Laazg;

    .line 138
    .line 139
    invoke-virtual {v2}, Laawz;->O()V

    .line 140
    .line 141
    .line 142
    iget-object v4, v2, Laawz;->b:Laaxe;

    .line 143
    .line 144
    check-cast v4, Lsqj;

    .line 145
    .line 146
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    iput-object v3, v4, Lsqj;->c:Laazg;

    .line 150
    .line 151
    iget v3, v4, Lsqj;->b:I

    .line 152
    .line 153
    or-int/2addr v3, v1

    .line 154
    iput v3, v4, Lsqj;->b:I

    .line 155
    .line 156
    invoke-virtual {v2}, Laawz;->O()V

    .line 157
    .line 158
    .line 159
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 160
    .line 161
    check-cast v1, Lsqj;

    .line 162
    .line 163
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    iput-object v0, v1, Lsqj;->e:Ljava/lang/String;

    .line 167
    .line 168
    invoke-virtual {v2}, Laawz;->O()V

    .line 169
    .line 170
    .line 171
    iget-object v1, v2, Laawz;->b:Laaxe;

    .line 172
    .line 173
    check-cast v1, Lsqj;

    .line 174
    .line 175
    invoke-virtual {p1}, Lkxh;->a()I

    .line 176
    .line 177
    .line 178
    move-result v3

    .line 179
    iput v3, v1, Lsqj;->f:I

    .line 180
    .line 181
    iget-object p0, p0, Lsqk;->c:Laaxu;

    .line 182
    .line 183
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    new-instance v1, Lglg;

    .line 188
    .line 189
    const/16 v3, 0x12

    .line 190
    .line 191
    invoke-direct {v1, v0, v3}, Lglg;-><init>(Ljava/lang/Object;I)V

    .line 192
    .line 193
    .line 194
    invoke-interface {p0, v1}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    invoke-interface {p0}, Lj$/util/stream/Stream;->findFirst()Lj$/util/Optional;

    .line 199
    .line 200
    .line 201
    move-result-object p0

    .line 202
    invoke-virtual {p0}, Lj$/util/Optional;->isEmpty()Z

    .line 203
    .line 204
    .line 205
    move-result v0

    .line 206
    if-eqz v0, :cond_3

    .line 207
    .line 208
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 209
    .line 210
    .line 211
    move-result-object p0

    .line 212
    invoke-virtual {p0}, Lj$/time/Instant;->getEpochSecond()J

    .line 213
    .line 214
    .line 215
    move-result-wide v0

    .line 216
    invoke-virtual {p0}, Lj$/time/Instant;->getNano()I

    .line 217
    .line 218
    .line 219
    move-result p0

    .line 220
    invoke-static {v0, v1, p0}, Labak;->c(JI)Laazg;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    goto :goto_0

    .line 225
    :cond_3
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    check-cast v0, Lsqj;

    .line 230
    .line 231
    iget v0, v0, Lsqj;->f:I

    .line 232
    .line 233
    invoke-static {v0}, Lkxh;->b(I)Lkxh;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    if-nez v0, :cond_4

    .line 238
    .line 239
    sget-object v0, Lkxh;->T:Lkxh;

    .line 240
    .line 241
    :cond_4
    invoke-virtual {p1, v0}, Lkxh;->equals(Ljava/lang/Object;)Z

    .line 242
    .line 243
    .line 244
    move-result v1

    .line 245
    if-nez v1, :cond_6

    .line 246
    .line 247
    sget-object v1, Lkxh;->b:Lkxh;

    .line 248
    .line 249
    invoke-virtual {p1, v1}, Lkxh;->equals(Ljava/lang/Object;)Z

    .line 250
    .line 251
    .line 252
    move-result p1

    .line 253
    if-nez p1, :cond_5

    .line 254
    .line 255
    invoke-virtual {v0, v1}, Lkxh;->equals(Ljava/lang/Object;)Z

    .line 256
    .line 257
    .line 258
    move-result p1

    .line 259
    if-eqz p1, :cond_6

    .line 260
    .line 261
    :cond_5
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    invoke-virtual {p0}, Lj$/time/Instant;->getEpochSecond()J

    .line 266
    .line 267
    .line 268
    move-result-wide v0

    .line 269
    invoke-virtual {p0}, Lj$/time/Instant;->getNano()I

    .line 270
    .line 271
    .line 272
    move-result p0

    .line 273
    invoke-static {v0, v1, p0}, Labak;->c(JI)Laazg;

    .line 274
    .line 275
    .line 276
    move-result-object p0

    .line 277
    goto :goto_0

    .line 278
    :cond_6
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    check-cast p0, Lsqj;

    .line 283
    .line 284
    iget-object p0, p0, Lsqj;->d:Laazg;

    .line 285
    .line 286
    if-nez p0, :cond_7

    .line 287
    .line 288
    sget-object p0, Laazg;->a:Laazg;

    .line 289
    .line 290
    :cond_7
    :goto_0
    invoke-virtual {v2}, Laawz;->O()V

    .line 291
    .line 292
    .line 293
    iget-object p1, v2, Laawz;->b:Laaxe;

    .line 294
    .line 295
    check-cast p1, Lsqj;

    .line 296
    .line 297
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    iput-object p0, p1, Lsqj;->d:Laazg;

    .line 301
    .line 302
    iget p0, p1, Lsqj;->b:I

    .line 303
    .line 304
    or-int/lit8 p0, p0, 0x2

    .line 305
    .line 306
    iput p0, p1, Lsqj;->b:I

    .line 307
    .line 308
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 309
    .line 310
    .line 311
    move-result-object p0

    .line 312
    move-object v0, p0

    .line 313
    check-cast v0, Lsqj;

    .line 314
    .line 315
    return-object v0
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 2

    .line 1
    iget v0, p0, Lsqn;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_0

    .line 7
    .line 8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    goto :goto_0

    .line 18
    :cond_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    :goto_0
    return-object p0
.end method
