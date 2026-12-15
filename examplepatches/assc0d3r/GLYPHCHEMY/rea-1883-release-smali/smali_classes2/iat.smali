.class public final synthetic Liat;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/UnaryOperator;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Liat;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liat;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Liat;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    :goto_0
    return-object p0

    .line 66
    nop

    .line 67
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Liat;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    check-cast p1, Ltaq;

    .line 7
    .line 8
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {p0, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Ltaq;

    .line 15
    .line 16
    return-object p0

    .line 17
    :pswitch_0
    check-cast p1, Lwyx;

    .line 18
    .line 19
    sget-object v0, Lszy;->a:Lxhg;

    .line 20
    .line 21
    new-instance v0, Ljava/util/ArrayDeque;

    .line 22
    .line 23
    invoke-direct {v0, p1}, Ljava/util/ArrayDeque;-><init>(Ljava/util/Collection;)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v0, p0}, Ljava/util/ArrayDeque;->addFirst(Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->size()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    const/4 p1, 0x2

    .line 36
    if-le p0, p1, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->removeLast()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0

    .line 47
    :pswitch_1
    check-cast p1, Lszc;

    .line 48
    .line 49
    new-instance v0, Lszc;

    .line 50
    .line 51
    iget-boolean p1, p1, Lszc;->b:Z

    .line 52
    .line 53
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lesx;

    .line 56
    .line 57
    invoke-direct {v0, p1, p0}, Lszc;-><init>(ZLesx;)V

    .line 58
    .line 59
    .line 60
    goto/16 :goto_4

    .line 61
    .line 62
    :pswitch_2
    check-cast p1, Lwyx;

    .line 63
    .line 64
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Lwyx;

    .line 67
    .line 68
    invoke-static {p1, p0}, Lsoy;->f(Lwyx;Lwyx;)Lwyx;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0

    .line 73
    :pswitch_3
    check-cast p1, Lwyx;

    .line 74
    .line 75
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p0, Lwyx;

    .line 78
    .line 79
    invoke-static {p0, p1}, Lsoy;->f(Lwyx;Lwyx;)Lwyx;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    return-object p0

    .line 84
    :pswitch_4
    move-object v0, p1

    .line 85
    check-cast v0, Lilu;

    .line 86
    .line 87
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 88
    .line 89
    sget-object p1, Lilw;->a:Ljava/util/regex/Pattern;

    .line 90
    .line 91
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    move-object v1, p0

    .line 95
    check-cast v1, Ljava/io/File;

    .line 96
    .line 97
    const/4 v4, 0x0

    .line 98
    const/16 v5, 0xe

    .line 99
    .line 100
    const/4 v2, 0x0

    .line 101
    const/4 v3, 0x0

    .line 102
    invoke-static/range {v0 .. v5}, Lilu;->a(Lilu;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;I)Lilu;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    return-object p0

    .line 107
    :pswitch_5
    move-object v0, p1

    .line 108
    check-cast v0, Lilu;

    .line 109
    .line 110
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 111
    .line 112
    sget-object p1, Lilw;->a:Ljava/util/regex/Pattern;

    .line 113
    .line 114
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    move-object v4, p0

    .line 118
    check-cast v4, Ljava/io/File;

    .line 119
    .line 120
    const/4 v5, 0x7

    .line 121
    const/4 v1, 0x0

    .line 122
    const/4 v2, 0x0

    .line 123
    const/4 v3, 0x0

    .line 124
    invoke-static/range {v0 .. v5}, Lilu;->a(Lilu;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;I)Lilu;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    return-object p0

    .line 129
    :pswitch_6
    move-object v0, p1

    .line 130
    check-cast v0, Lilu;

    .line 131
    .line 132
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 133
    .line 134
    sget-object p1, Lilw;->a:Ljava/util/regex/Pattern;

    .line 135
    .line 136
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    move-object v3, p0

    .line 140
    check-cast v3, Ljava/io/File;

    .line 141
    .line 142
    const/4 v4, 0x0

    .line 143
    const/16 v5, 0xb

    .line 144
    .line 145
    const/4 v1, 0x0

    .line 146
    const/4 v2, 0x0

    .line 147
    invoke-static/range {v0 .. v5}, Lilu;->a(Lilu;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;I)Lilu;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    return-object p0

    .line 152
    :pswitch_7
    move-object v0, p1

    .line 153
    check-cast v0, Lilu;

    .line 154
    .line 155
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 156
    .line 157
    sget-object p1, Lilw;->a:Ljava/util/regex/Pattern;

    .line 158
    .line 159
    invoke-static {v0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    move-object v2, p0

    .line 163
    check-cast v2, Ljava/io/File;

    .line 164
    .line 165
    const/4 v4, 0x0

    .line 166
    const/16 v5, 0xd

    .line 167
    .line 168
    const/4 v1, 0x0

    .line 169
    const/4 v3, 0x0

    .line 170
    invoke-static/range {v0 .. v5}, Lilu;->a(Lilu;Ljava/io/File;Ljava/io/File;Ljava/io/File;Ljava/io/File;I)Lilu;

    .line 171
    .line 172
    .line 173
    move-result-object p0

    .line 174
    goto :goto_6

    .line 175
    :pswitch_8
    check-cast p1, Lrco;

    .line 176
    .line 177
    sget-object v0, Liax;->a:Lxhg;

    .line 178
    .line 179
    if-eqz p1, :cond_1

    .line 180
    .line 181
    invoke-static {p1}, Lrco;->r(Lrco;)Lrcm;

    .line 182
    .line 183
    .line 184
    move-result-object p1

    .line 185
    goto :goto_1

    .line 186
    :cond_1
    invoke-static {}, Lrco;->a()Lrcm;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    :goto_1
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 191
    .line 192
    check-cast p0, Lwyx;

    .line 193
    .line 194
    invoke-virtual {p1, p0}, Lrcm;->b(Lwyx;)V

    .line 195
    .line 196
    .line 197
    invoke-virtual {p1}, Lrcm;->a()Lrco;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    goto :goto_6

    .line 202
    :pswitch_9
    check-cast p1, Lant;

    .line 203
    .line 204
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 205
    .line 206
    invoke-interface {p0}, Lant;->a()F

    .line 207
    .line 208
    .line 209
    move-result v0

    .line 210
    const/high16 v1, 0x3f800000    # 1.0f

    .line 211
    .line 212
    cmpg-float v0, v0, v1

    .line 213
    .line 214
    if-nez v0, :cond_2

    .line 215
    .line 216
    invoke-interface {p1}, Lant;->a()F

    .line 217
    .line 218
    .line 219
    move-result p1

    .line 220
    goto :goto_2

    .line 221
    :cond_2
    invoke-interface {p0}, Lant;->a()F

    .line 222
    .line 223
    .line 224
    move-result p1

    .line 225
    :goto_2
    instance-of v0, p0, Lqt;

    .line 226
    .line 227
    if-eqz v0, :cond_3

    .line 228
    .line 229
    move-object v0, p0

    .line 230
    check-cast v0, Lqt;

    .line 231
    .line 232
    goto :goto_3

    .line 233
    :cond_3
    const/4 v0, 0x0

    .line 234
    :goto_3
    if-eqz v0, :cond_4

    .line 235
    .line 236
    invoke-static {v0, p1}, Lqt;->e(Lqt;F)Lqt;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    goto :goto_6

    .line 241
    :cond_4
    new-instance v0, Lqt;

    .line 242
    .line 243
    invoke-interface {p0}, Lant;->d()F

    .line 244
    .line 245
    .line 246
    move-result v1

    .line 247
    invoke-interface {p0}, Lant;->c()F

    .line 248
    .line 249
    .line 250
    move-result v2

    .line 251
    invoke-interface {p0}, Lant;->b()F

    .line 252
    .line 253
    .line 254
    move-result p0

    .line 255
    invoke-direct {v0, v1, v2, p0, p1}, Lqt;-><init>(FFFF)V

    .line 256
    .line 257
    .line 258
    :goto_4
    move-object p0, v0

    .line 259
    goto :goto_6

    .line 260
    :pswitch_a
    check-cast p1, Lrco;

    .line 261
    .line 262
    sget-object v0, Liax;->a:Lxhg;

    .line 263
    .line 264
    if-eqz p1, :cond_5

    .line 265
    .line 266
    invoke-static {p1}, Lrco;->r(Lrco;)Lrcm;

    .line 267
    .line 268
    .line 269
    move-result-object p1

    .line 270
    goto :goto_5

    .line 271
    :cond_5
    invoke-static {}, Lrco;->a()Lrcm;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    :goto_5
    iget-object p0, p0, Liat;->a:Ljava/lang/Object;

    .line 276
    .line 277
    check-cast p0, Lj$/util/Optional;

    .line 278
    .line 279
    invoke-virtual {p1, p0}, Lrcm;->c(Lj$/util/Optional;)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {p1}, Lrcm;->a()Lrco;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    :goto_6
    return-object p0

    .line 287
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Liat;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    :goto_0
    return-object p0

    .line 66
    nop

    .line 67
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
